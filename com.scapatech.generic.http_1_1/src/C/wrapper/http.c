#include "http.h"

#define SE_STRING_CHARS(p) ((*(SE_STRING *)(p)).data)
#define SE_STRING_ALLOC(p) ((*(SE_STRING *)(p)).size)

char* urlEncode(char *nocoded, BOOL url);
char* urlDecode(char *encoded);
char* percentEncode(char *nocoded);
char* truncate(char* str, unsigned int limit);
void Log(SE_HANDLE *engine, int type, int lastError, int nsprError, const char * component, LogData logData, char *msg, ...);
void stradd(char *str, const char *astr, int pos);

SYSTEMTIME startupTime;

#ifdef WIN32
	
	BOOL APIENTRY DllMain( HANDLE hModule, DWORD dwReason, LPVOID lpReserved )
	{		
		switch(dwReason)
		{
			case (DLL_PROCESS_ATTACH):
				break;

			case (DLL_THREAD_ATTACH):
				break;

			case (DLL_THREAD_DETACH):
				break;

			case (DLL_PROCESS_DETACH):
				break;

			default:
				break;
		}		

		return TRUE;
	}
	
#endif

SE_INT __declspec(dllexport) SE_ComponentInitialiseProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{
	DWORD  computerNameCharCount = MAX_COMPUTERNAME_LENGTH + 1;
	TCHAR computerName[MAX_COMPUTERNAME_LENGTH + 1];

	GetLocalTime(&startupTime);

	InitializeCriticalSection(&m_critical_section);
	InitializeCriticalSection(&m_print_critical_section);
	InitializeCriticalSection(&loggingCriticalSection);

	if (GetComputerName(computerName, &computerNameCharCount) > 0)
	{
		host = (char*)malloc(sizeof(char) * (strlen(computerName) + 1));
		sprintf(host, "%s\0", computerName);
	}
	else
	{
		host = (char*)malloc(sizeof(char) * 10);
		sprintf(host, "Unknown\0");
	}

	sslDirectory = NULL;			

	m_scapa_http_root_debug_directory = NULL;

	setSslDirectory();
	
	setupErrors();

	if(sslDirectory != NULL)
	{
		SECStatus			init_sec_status;
		SECStatus			domestic_sec_status;				
		SECStatus			enabled_sec_status;

		PR_Init(PR_USER_THREAD, PR_PRIORITY_NORMAL, 1);	
 		
		PR_SetConcurrency(2);				

		init_sec_status = NSS_InitReadWrite(sslDirectory);

		if(init_sec_status != SECSuccess) 
		{
			printf("NSS_Init(%s) error\n", sslDirectory);

			PR_GetError();
			PR_Cleanup();
			free((void*)sslDirectory);

			DeleteCriticalSection(&m_print_critical_section);
			DeleteCriticalSection(&m_critical_section);
			DeleteCriticalSection(&loggingCriticalSection);

			return (FAILURE);
		}		
		
		PK11_SetPasswordFunc(_sslPassword);	

		domestic_sec_status = NSS_SetDomesticPolicy();

		if(domestic_sec_status != SECSuccess)
		{
			printf("NSS_SetDomesticPolicy() error\n");

			PR_GetError();
			NSS_Shutdown();
			PR_Cleanup();
			free((void*)sslDirectory);

			DeleteCriticalSection(&m_print_critical_section);
			DeleteCriticalSection(&m_critical_section);
			DeleteCriticalSection(&loggingCriticalSection);

			return (FAILURE);
		}
		
		enabled_sec_status = SSL_CipherPrefSetDefault(SSL_RSA_WITH_NULL_MD5,
													  PR_TRUE);

		if(enabled_sec_status != SECSuccess)
		{
			printf("SSL_CipherPrefSetDefault() error\n");

			PR_GetError();
			NSS_Shutdown();
			PR_Cleanup();
			free((void*)sslDirectory);

			DeleteCriticalSection(&m_print_critical_section);
			DeleteCriticalSection(&m_critical_section);
			DeleteCriticalSection(&loggingCriticalSection);

			return (FAILURE);
		}
	}
	else
	{
		printf("SSL certificates directory NULL error\n");

		DeleteCriticalSection(&m_print_critical_section);
		DeleteCriticalSection(&m_critical_section);
		DeleteCriticalSection(&loggingCriticalSection);

		return (FAILURE);
	}

	return SUCCESS;
}

SE_INT  __declspec(dllexport) SE_ComponentFinaliseProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{		
	if(sslDirectory != NULL)
	{			
		NSS_Shutdown();
		PR_Cleanup();
		free((void*)sslDirectory);
	}	
	
	if(m_scapa_http_root_debug_directory != NULL)
	{
		free((void*)m_scapa_http_root_debug_directory);
	}

	m_scapa_http_root_debug_directory = NULL;

	if(m_java_connector_lib_loaded)
	{			
		SE_XLibraryDelete(&m_java_connector_lib);
	}

	DeleteCriticalSection(&m_print_critical_section);
	DeleteCriticalSection(&m_critical_section);
	DeleteCriticalSection(&loggingCriticalSection);

	return SUCCESS;
}


// TODO
// When an HTTP call for '/arsys/BackChannel' is made, check that a JVM
// is up and running. If it is already up then don't do anything more, otherwise
// start one.

// TODO
// This will cleanup the JVM if started by the above.
// It will also call 'RemedyMidTierClient.cleanup()'.
// <procedure name="httpCleanup" method="44" detail="standard" prefer="rep">

// TODO
// This will allow various options to be set in the wrapper.
// It means that the Remedy Mid-Tier mode can be disabled.
// It also means future options can be set without the need to change the 'application.xml'.
// 	<procedure name="httpSetOptions" method="45" detail="standard" prefer="ini">

// TODO
// Make the Java calls to 'RemedyMidTierClient.addHTTPCall()', 'RemedyMidTierClient.getRemedyString()', and 'RemedyMidTierClient.getCookies()'.

SE_INT  __declspec(dllexport) SE_ComponentExecuteProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{
	int	status = FAILURE;
	int iArg = 0;
	BOOL argsValid = TRUE;

	LogData logData;
	SE_INT id = 0;

	/*
	char *pseudoApiCall = (char*)malloc(sizeof(char) * 64);
	char *methodDesc = (char*)malloc(sizeof(char) * 128);
	memset(pseudoApiCall, 0, 64);
	memset(methodDesc, 0, 64);
	GetMethodName(method, pseudoApiCall);
	sprintf(methodDesc, "SE_ComponentExecuteProcedure(%d:%s)", method, pseudoApiCall);
	*/

	SE_Identifier(handle, &logData.user);
	logData.client = NULL;

	//Log(handle, LOG_DEBUG, 0, 0, "SE_ComponentExecuteProcedure", logData, "Starting...%d", method);

	switch(method)
	{
		case HTTP_CREATE_CLIENT:

			for (iArg=0; iArg<1 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;

			if (argsValid)
				status = httpCreateClient(handle, "httpCreateClient", logData, (HttpClient**)arguments[0].pvalue);

			break;

		case HTTP_DESTROY_CLIENT:

			for (iArg=0; iArg<1 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;

			if (argsValid)
				status = httpDestroyClient(handle, *(HttpClient**)arguments[0].pvalue);

			break;

		case HTTP_CREATE_REQUEST:

			for (iArg=0; iArg<10 && argsValid; iArg++)
				if (iArg == 0 || iArg == 9)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				HttpClient*	pHttpClient = *(HttpClient**)arguments[0].pvalue;
				char methodDesc[] = "httpCreateRequest";

				clearLastRequest(handle, methodDesc, logData, pHttpClient);
				logData.client = pHttpClient;

				status = httpCreateRequest(	handle,
											methodDesc,
											logData,
											pHttpClient,
											(char*)SE_STRING_CHARS(arguments[1].pvalue),
											(char*)SE_STRING_CHARS(arguments[2].pvalue),
											(char*)SE_STRING_CHARS(arguments[3].pvalue),
											(char*)SE_STRING_CHARS(arguments[4].pvalue),
											(char*)SE_STRING_CHARS(arguments[5].pvalue),
											(char*)SE_STRING_CHARS(arguments[6].pvalue),
											(char*)SE_STRING_CHARS(arguments[7].pvalue),
											(SE_STRING*)(arguments[7].pvalue),
											(char*)SE_STRING_CHARS(arguments[8].pvalue),
											(HttpRequest**)arguments[9].pvalue);

				storeLastRequest(handle, methodDesc, logData, pHttpClient, (HttpRequest**)arguments[9].pvalue);
			}
			break;

		case HTTP_RUN_REQUEST:

			for (iArg=0; iArg<2 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg == 1)
					argsValid = arguments[iArg].type == SE_BYTE_T;

			if (argsValid)
			{
				HttpRequest* pHttpRequest = *(HttpRequest**)arguments[0].pvalue;
				logData.client = pHttpRequest->pHttpClient;

				status = httpRunRequest(handle,
										"httpRunRequest",
										logData,
										*(char*)arguments[1].pvalue,
										pHttpRequest);
			}
			break;

		case HTTP_DESTROY_REQUEST:

			for (iArg=0; iArg<1 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;

			if (argsValid)
			{
				HttpRequest* pHttpRequest = *(HttpRequest**)arguments[0].pvalue;
				logData.client = pHttpRequest->pHttpClient;

				status = httpDestroyRequest(handle, "httpDestroyRequest", logData, &pHttpRequest);

				logData.client->lastRequest = NULL;
				clearLastRequest(handle, "", logData, logData.client);
			}

			break;

		case HTTP_POST:

			for (iArg=0; iArg<9 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg==8)
					argsValid = arguments[iArg].type == SE_BYTE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				HttpClient*		pHttpClient = *(HttpClient**)arguments[0].pvalue;
				char*			description = (char*)SE_STRING_CHARS(arguments[1].pvalue);
				char*			host = (char*)SE_STRING_CHARS(arguments[2].pvalue);
				char*			port = (char*)SE_STRING_CHARS(arguments[3].pvalue);
				char*			resource = (char*)SE_STRING_CHARS(arguments[4].pvalue);
				char*			headers = (char*)SE_STRING_CHARS(arguments[5].pvalue);
				char*			body = (char*)SE_STRING_CHARS(arguments[6].pvalue);
				SE_STRING*		body_se_string = (SE_STRING*)(arguments[6].pvalue);
				char*			version = (char*)SE_STRING_CHARS(arguments[7].pvalue);
				char*			useSsl = (char*)arguments[8].pvalue;
				char *methodDesc = (char*)malloc(sizeof(char) * (strlen(description) + 32));
				HttpRequest*	pHttpRequest;
				char * cookies = (char *)malloc(sizeof(char));

				sprintf(methodDesc, "httpPOST '%s'\0", description);
				sprintf(cookies, "\0");

				clearLastRequest(handle, methodDesc, logData, pHttpClient);
				logData.client = pHttpClient;

				if ((status = httpCreateRequest(handle, methodDesc, logData, pHttpClient, host, port, "POST", resource, cookies, headers, body, body_se_string, version, &pHttpRequest)) == SUCCESS)
				{
					storeLastRequest(handle, methodDesc, logData, pHttpClient, &pHttpRequest);

					status = httpRunRequest(handle, methodDesc, logData, *useSsl , pHttpRequest);
				}

				free(methodDesc);
				free(cookies);
			}
			break;

		case HTTP_GET:
		{
			for (iArg=0; iArg<8 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg==7)
					argsValid = arguments[iArg].type == SE_BYTE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				HttpClient*		pHttpClient = *(HttpClient**)arguments[0].pvalue;
				char*			description = (char*)SE_STRING_CHARS(arguments[1].pvalue);
				char*			host = (char*)SE_STRING_CHARS(arguments[2].pvalue);
				char*			port = (char*)SE_STRING_CHARS(arguments[3].pvalue);
				char*			resource = (char*)SE_STRING_CHARS(arguments[4].pvalue);
				char*			headers = (char*)SE_STRING_CHARS(arguments[5].pvalue);
				char*			version = (char*)SE_STRING_CHARS(arguments[6].pvalue);
				char*			useSsl = (char*)arguments[7].pvalue;

				HttpRequest*	pHttpRequest;
				char * cookies = (char *)malloc(sizeof(char));
				char * body = (char *)malloc(sizeof(char));
				SE_STRING*	body_se_string;
				char *methodDesc = (char*)malloc(sizeof(char) * (strlen(description) + 32));

				sprintf(methodDesc, "httpGET '%s'\0", description);

				sprintf(cookies, "\0");
				sprintf(body, "\0");
				body_se_string = (SE_STRING*)body;

				clearLastRequest(handle, methodDesc, logData, pHttpClient);
				logData.client = pHttpClient;

				if ((status = httpCreateRequest(handle, methodDesc, logData, pHttpClient, host, port, "GET", resource, cookies, headers, body, body_se_string, version, &pHttpRequest)) == SUCCESS)
				{
					storeLastRequest(handle, methodDesc, logData, pHttpClient, &pHttpRequest);
					
					status = httpRunRequest(handle, methodDesc, logData, *useSsl, pHttpRequest);
				}
				free(methodDesc);
				free(cookies);
				free(body);
			}
			break;
		}

		case HTTP_PARSE_LAST_RESPONSE:

			for (iArg=0; iArg<5 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg == 3)
					argsValid = arguments[iArg].type == SE_INT_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				HttpClient*	pHttpClient = *(HttpClient**)arguments[0].pvalue;
				char *methodDesc;

				if (pHttpClient->lastRequestDescription)
				{
					methodDesc = (char*)malloc(sizeof(char) * (strlen(pHttpClient->lastRequestDescription) + 32));
					sprintf(methodDesc, "httpParseLastResponse (%s)\0", pHttpClient->lastRequestDescription);
				}
				else
				{
					methodDesc = (char*)malloc(sizeof(char) * 32);
					sprintf(methodDesc, "httpParseLastResponse\0");
				}

				logData.client = pHttpClient;

				status = httpParseLastResponse( handle,
												methodDesc,
												logData,
												pHttpClient,
												(char*)SE_STRING_CHARS(arguments[1].pvalue),
												(char*)SE_STRING_CHARS(arguments[2].pvalue),
												*((int *) arguments[3].pvalue),
												(SE_STRING*)(arguments[4].pvalue));

				free(methodDesc);
			}
			break;

		case HTTP_GET_LAST_RESPONSE:

			for (iArg=0; iArg<3 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg == 1)
					argsValid = arguments[iArg].type == SE_BYTE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				HttpClient*	pHttpClient = *(HttpClient**)arguments[0].pvalue;
				char *methodDesc;

				if (pHttpClient->lastRequestDescription)
				{
					methodDesc = (char*)malloc(sizeof(char) * (strlen(pHttpClient->lastRequestDescription) + 32));
					sprintf(methodDesc, "httpGetLastResponse (%s)\0", pHttpClient->lastRequestDescription);
				}
				else
				{
					methodDesc = (char*)malloc(sizeof(char) * 32);
					sprintf(methodDesc, "httpGetLastResponse\0");
				}

				logData.client = pHttpClient;

				status = httpGetLastResponse(	handle,
												methodDesc,
												logData,
												pHttpClient,
												*(char*)arguments[1].pvalue == 00000001 ? TRUE : FALSE,
												(SE_STRING*)(arguments[2].pvalue));

				free(methodDesc);
			}
			break;

		case HTTP_PARSE_RESPONSE:

			for (iArg=0; iArg<6 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg == 3)
					argsValid = arguments[iArg].type == SE_INT_T;
				else if (iArg == 5)
					argsValid = n_argument == 6 ? arguments[iArg].type == SE_BYTE_T : TRUE;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				HttpRequest* pHttpRequest = *(HttpRequest**)arguments[0].pvalue;
				HttpRequest* tempStore;

				logData.client = pHttpRequest->pHttpClient;
				tempStore = logData.client->lastRequest;
				logData.client->lastRequest = pHttpRequest;

				status = httpParseResponse( handle,
											"httpParseResponse",
											logData,
											pHttpRequest,
											(char*)SE_STRING_CHARS(arguments[1].pvalue),
											(char*)SE_STRING_CHARS(arguments[2].pvalue),
											*((int *) arguments[3].pvalue),
											(SE_STRING*)(arguments[4].pvalue),
											n_argument >= 6 ? (*(char*)arguments[5].pvalue == 00000001 ? TRUE : FALSE) : FALSE);

				logData.client->lastRequest = tempStore;
			}
			break;

		case HTTP_URL_ENCODE:

			for (iArg=0; iArg<3 && argsValid; iArg++)
				if (iArg == 1)
					argsValid = arguments[iArg].type == SE_BYTE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				status = httpURLEncode(	handle,
										logData,
										(char*)SE_STRING_CHARS(arguments[0].pvalue),
										*(char*)arguments[1].pvalue == 00000001 ? TRUE : FALSE,
										(SE_STRING*)(arguments[2].pvalue));
			break;

		case HTTP_URL_DECODE:

			for (iArg=0; iArg<2 && argsValid; iArg++)
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				status = httpURLDecode(	handle,
										logData,
										(char*)SE_STRING_CHARS(arguments[0].pvalue),
										(SE_STRING*)(arguments[1].pvalue));
			break;

		case GET_STRING_LENGTH:

			for (iArg=0; iArg<2 && argsValid; iArg++)
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				status = getStringLength(	handle,
											logData,
											(char*)SE_STRING_CHARS(arguments[0].pvalue),
											(SE_STRING*)(arguments[1].pvalue));
			break;

		case ADD_NUMERIC_STRINGS:

			for (iArg=0; iArg<3 && argsValid; iArg++)
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				status = addNumericStrings(	handle,
											logData,
											(char*)SE_STRING_CHARS(arguments[0].pvalue),
											(char*)SE_STRING_CHARS(arguments[1].pvalue),
											(SE_STRING*)(arguments[2].pvalue));
			break;

		case(SCAPA_HELPER_STRING_REPLACE):

			for (iArg=0; iArg<3 && argsValid; iArg++)
				if (iArg == 1 || iArg == 2)
					argsValid = arguments[iArg].type == SE_BYTE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				status = StringReplace(	handle,
										(signed char*)SE_STRING_CHARS(arguments[0].pvalue),
										*((signed char*)arguments[1].pvalue),
										*((signed char*)arguments[2].pvalue));
			break;

		case(SCAPA_HELPER_STRING_CHARAT):

			for (iArg=0; iArg<3 && argsValid; iArg++)
				if (iArg == 1)
					argsValid = arguments[iArg].type == SE_LONG_T;
				else if (iArg == 2)
					argsValid = arguments[iArg].type == SE_BYTE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				status = StringCharAt(	handle, 
										(signed char*)SE_STRING_CHARS(arguments[0].pvalue),
										*((long*)arguments[1].pvalue),
										(signed char*)arguments[2].pvalue);
			break;

		case(SCAPA_HELPER_STRING_REMOVESTRING):

			for (iArg=0; iArg<3 && argsValid; iArg++)
				if (iArg == 2)
					argsValid = arguments[iArg].type == SE_LONG_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				status = StringRemove(	handle,
										(signed char*)SE_STRING_CHARS(arguments[0].pvalue),
										(signed char*)SE_STRING_CHARS(arguments[1].pvalue),
										*((long*)arguments[2].pvalue));			
			break;

		case(SCAPA_HELPER_STRING_PARSESTRING):

			for (iArg=0; iArg<5 && argsValid; iArg++)
				if (iArg == 3 || iArg == 4)
					argsValid = arguments[iArg].type == SE_LONG_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				status = StringParse(	handle, 
										(signed char*)SE_STRING_CHARS(arguments[0].pvalue),
										(signed char*)SE_STRING_CHARS(arguments[1].pvalue),
										(signed char*)SE_STRING_CHARS(arguments[2].pvalue),
										*((long*)arguments[3].pvalue),
										*((long*)arguments[4].pvalue),
										n_argument, arguments);
			
			break;

		case(SCAPA_HELPER_STRING_PARSESTRING2):

			for (iArg=0; iArg<5 && argsValid; iArg++)
				if (iArg == 2 || iArg == 3 || iArg == 4)
					argsValid = arguments[iArg].type == SE_LONG_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				status = StringParse2(	handle,
										(signed char*)SE_STRING_CHARS(arguments[0].pvalue),
										(signed char*)SE_STRING_CHARS(arguments[1].pvalue),
										*((long*)arguments[2].pvalue),
										*((long*)arguments[3].pvalue),
										*((long*)arguments[4].pvalue),
										n_argument, arguments);
			break;

		case(SCAPA_HELPER_STRING_REPLACE2):
			{
				unsigned int capacity = 0;
				
				for (iArg=0; iArg<4 && argsValid; iArg++)
					if (iArg == 3)
						argsValid = arguments[iArg].type == SE_LONG_T;
					else
						argsValid = arguments[iArg].type == SE_STRING_T;

				capacity = (((SE_STRING *)arguments[0].pvalue)->size - 2);

				if (argsValid)
					if (StringReplace3(	handle,
										(signed char*)SE_STRING_CHARS(arguments[0].pvalue),
										&capacity,
										(signed char*)SE_STRING_CHARS(arguments[1].pvalue),
										(signed char*)SE_STRING_CHARS(arguments[2].pvalue),
										*((long*)arguments[3].pvalue)))
						status = SUCCESS;
					else
					{
						if (capacity > (unsigned int)(((SE_STRING *)arguments[0].pvalue)->size - 2))
							Log(handle, LOG_ERROR, 0, 0, "string.replace2()", logData, "Cannot store result string in arg 0 (Target String). Result string length is %d characters, but arg capacity is only %d", capacity, ((SE_STRING *)arguments[0].pvalue)->size - 2); 
						else
							Log(handle, LOG_ERROR, 0, 0, "string.replace2()", logData, "StringReplace3() failed unexpectedly (result string length %d, capacity %d)", capacity, ((SE_STRING *)arguments[0].pvalue)->size - 2); 
					}
			}
			break;

		case(SCAPA_HELPER_SET_STPPDB_PROPERTY):

			for (iArg=0; iArg<2 && argsValid; iArg++)
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				status = SetStppdbProperty(	handle,
											(signed char*)SE_STRING_CHARS(arguments[0].pvalue),
											(signed char*)SE_STRING_CHARS(arguments[1].pvalue),
											FALSE);
			break;

		case(SCAPA_HELPER_GENERATE_GUID):

			for (iArg=0; iArg<3 && argsValid; iArg++)
				if (iArg == 1)
					argsValid = arguments[iArg].type == SE_INT_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				signed char* prefix = (signed char*)SE_STRING_CHARS(arguments[0].pvalue);
				signed int length = *((int *)arguments[1].pvalue);

				char* result = (char *)malloc(length + 1);

				sprintf(result, "%s", prefix);
					
				if ((int)strlen(prefix) < length)
					GenerateRandomAlphanumericString(&result[strlen(prefix)], length - strlen(prefix));

				if ((((SE_STRING *)arguments[2].pvalue)->size - 2) >= (signed int)strlen(result))
				{
					strcpy (((SE_STRING *)arguments[2].pvalue)->data, result);
					status = SUCCESS;
				}
				else
					Log(handle, LOG_ERROR, 0, 0, "GenerateGUID()", logData, "Cannot store \"%s\" in Parameter for Arg 2. Capacity is only %d", result, ((SE_STRING *)arguments[2].pvalue)->size - 2); 

				free(result);
			}

			break;

		case (SCAPA_HELPER_GET_CURRENT_TIME):

			for (iArg=0; iArg<2 && argsValid; iArg++)
				argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				signed char *result = (signed char*)malloc(1024);

				if (CurrentTime(result, (const signed char*)SE_STRING_CHARS(arguments[0].pvalue)) == SUCCESS)
				{
					if ((((SE_STRING *)arguments[1].pvalue)->size - 2) >= (signed int)strlen(result))
					{
						strcpy (((SE_STRING *)arguments[1].pvalue)->data, result);
						status = SUCCESS;
					}
					else
						Log(handle, LOG_ERROR, 0, 0, "GetCurrentTime()", logData, "Cannot store \"%s\" in Parameter for Arg 1. Capacity is only %d", result, ((SE_STRING *)arguments[1].pvalue)->size - 2); 
				}
				free(result);
			}
			break;

		case (SCAPA_HELPER_GET_CURRENT_UNIX_TIME):

			for (iArg=0; iArg<1 && argsValid; iArg++)
				argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				signed char *result = (signed char*)malloc(24);

				if (CurrentUnixTime(result) == SUCCESS)
				{
					if ((((SE_STRING *)arguments[0].pvalue)->size - 2) >= (signed int)strlen(result))
					{
						strcpy (((SE_STRING *)arguments[0].pvalue)->data, result);
						status = SUCCESS;
					}
					else
						Log(handle, LOG_ERROR, 0, 0, "GetCurrentUnixTime()", logData, "Cannot store \"%s\" in Parameter for Arg 0. Capacity is only %d", result, ((SE_STRING *)arguments[0].pvalue)->size - 2); 
				}
				free(result);
			}
			break;

		case (SCAPA_HELPER_GET_CURRENT_UNIX_TIME_MILLIS):

			for (iArg=0; iArg<1 && argsValid; iArg++)
				argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				signed char *result = (signed char*)malloc(24);

				if (CurrentUnixTimeMillis(result) == SUCCESS)
				{
					if ((((SE_STRING *)arguments[0].pvalue)->size - 2) >= (signed int)strlen(result))
					{
						strcpy (((SE_STRING *)arguments[0].pvalue)->data, result);
						status = SUCCESS;
					}
					else
						Log(handle, LOG_ERROR, 0, 0, "GetCurrentUnixTimeMillis()", logData, "Cannot store \"%s\" in Parameter for Arg 0. Capacity is only %d", result, ((SE_STRING *)arguments[0].pvalue)->size - 2); 
				}
				else
					Log(handle, LOG_ERROR, GetLastError(), 0, "GetCurrentUnixTimeMillis()", logData, "Cannot store \"%s\" in Parameter for Arg 0. CurrentUnixTimeMillis() failed", result); 
	
				free(result);
			}
			break;

		case (SCAPA_HELPER_CREATE_FILE):

			for (iArg=0; iArg<2 && argsValid; iArg++)
				argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				if ((status = createFile((const char*)SE_STRING_CHARS(arguments[0].pvalue), (const char*)SE_STRING_CHARS(arguments[1].pvalue))) == FAILURE)
					Log(handle, LOG_ERROR, GetLastError(), 0, "CreateFile()", logData, "createFile(\"%s\") failed", (const char*)SE_STRING_CHARS(arguments[0].pvalue)); 
	
			break;

		case (SCAPA_HELPER_DELETE_FILE):

			for (iArg=0; iArg<1 && argsValid; iArg++)
				argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				if ((status = deleteFile((const char*)SE_STRING_CHARS(arguments[0].pvalue))) == FAILURE)
					Log(handle, LOG_ERROR, GetLastError(), 0, "DeleteFile()", logData, "deleteFile(\"%s\") failed", (const char*)SE_STRING_CHARS(arguments[0].pvalue)); 
	
			break;

		case HTTP_SET_ERROR_REPORTING_DETAIL:

			for (iArg=0; iArg<12 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg == 2 || (iArg >= 4 && iArg <= 10))
					argsValid = arguments[iArg].type == SE_BYTE_T;
				else if (iArg == 11)
					argsValid = arguments[iArg].type == SE_INT_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				HttpClient*	pHttpClient;

				pHttpClient						= *(HttpClient**)arguments[0].pvalue;
				pHttpClient->loggingUser		= atoi((char*)SE_STRING_CHARS(arguments[1].pvalue));
				pHttpClient->logToFile			= *(char*)arguments[2].pvalue == 00000001 ? TRUE : FALSE;
				setLogFolder(handle, "httpSetErrorReportingDetail", logData, pHttpClient, (char*)SE_STRING_CHARS(arguments[3].pvalue));
				pHttpClient->filePerUser		= *(char*)arguments[4].pvalue == 00000001 ? TRUE : FALSE;
				pHttpClient->logUser			= *(char*)arguments[5].pvalue == 00000001 ? TRUE : FALSE;
				pHttpClient->logClient			= *(char*)arguments[6].pvalue == 00000001 ? TRUE : FALSE;
				pHttpClient->logRequest			= *(char*)arguments[7].pvalue == 00000001 ? TRUE : FALSE;
				pHttpClient->logRequestHeaders	= *(char*)arguments[8].pvalue == 00000001 ? TRUE : FALSE;
				pHttpClient->logResponse		= *(char*)arguments[9].pvalue == 00000001 ? TRUE : FALSE;
				pHttpClient->logResponseHeaders	= *(char*)arguments[10].pvalue == 00000001 ? TRUE : FALSE;
				pHttpClient->truncation			= *((unsigned int*)arguments[11].pvalue);

				status = SUCCESS;
			}

			break;

		case (JAVA_CONNECTOR_CONVERT_JAVA_STRING_TO_STRING):
		case (JAVA_CONNECTOR_END_MAIN_LOOP_ON_FIRST_FAIL):
		case (JAVA_CONNECTOR_STARTUP):
		case (JAVA_CONNECTOR_START_LOOP):
		case (JAVA_CONNECTOR_MEMORY_SAVING_OFF):
		case (JAVA_CONNECTOR_MEMORY_SAVING_ON):
		case (JAVA_CONNECTOR_GARBAGE_COLLECTION):
		case (JAVA_CONNECTOR_CLEANUP):
		case (JAVA_CONNECTOR_CREATE_STRING):
		case (JAVA_CONNECTOR_CALL_STATIC_OBJECT_FUNCTION):

			if(loadJavaConnector(handle) == SUCCESS)
				status = (*m_pf_java_connector_SE_ComponentExecuteProcedure)(handle, method, special, n_argument, arguments);

			break;

		case HTTP_ADD_SUCCESS:
		{
			HttpRequest*	pHttpRequest;
			char*			success;

			//check the number of arguments is correct.						
			if((n_argument != 2) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+2)))
			{
				SE_Printf(handle, "httpAddSuccess - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_ADD_SUCCESS);
			}//if.
			
			//argument 0 is SE_OPAQUE (HttpRequest).			
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpAddSuccess - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_ADD_SUCCESS);
			}//if.
			
			pHttpRequest = *(HttpRequest**)arguments[0].pvalue;
			
			//argument 1 is SE_STRING (success).			
			if(arguments[1].type != SE_STRING_T)
			{
				SE_Printf(handle, "httpAddSuccess - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return (ERROR_HTTP_ADD_SUCCESS);
			}//if.
			
			success = (char*)SE_STRING_CHARS(arguments[1].pvalue);

			status = httpAddSuccess(handle, pHttpRequest, ((SE_STRING*)(arguments[1].pvalue)), success);

			break;

		}//case.


		case HTTP_ADD_FAILURE:
		{
			HttpRequest*	pHttpRequest;
			char*			failure;

			//check the number of arguments is correct.						
			if((n_argument != 2) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+2)))
			{
				SE_Printf(handle, "httpAddFailure - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_ADD_FAILURE);
			}//if.
			
			//argument 0 is SE_OPAQUE (HttpRequest).
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpAddFailure - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_HTTP_ADD_FAILURE;
			}//if.
			
			pHttpRequest = *(HttpRequest **) arguments[ 0 ].pvalue;
			
			//argument 1 is SE_STRING (failure string).
			if(arguments[1].type != SE_STRING_T)
			{
				SE_Printf( handle, "httpAddFailure - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_HTTP_ADD_FAILURE;
			}//if.
			
			failure = (char*)SE_STRING_CHARS(arguments[1].pvalue);

			status = httpAddFailure(handle, pHttpRequest, ((SE_STRING*)(arguments[1].pvalue)), failure);
									  
			break;

		}//case.


		case HTTP_PRINT_RESPONSE:
		{
			HttpRequest*	pHttpRequest;
			char*			printBody;
			
			//check the number of arguments is correct.						
			if((n_argument != 2) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+2)))
			{
				SE_Printf(handle, "httpPrintResponse - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_PRINT_RESPONSE);
			}//if.
						
			//argument 0 is SE_OPAQUE (HttpRequest).			
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpPrintResponse - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_PRINT_RESPONSE);
			}//if.
			
			pHttpRequest = *(HttpRequest**)arguments[0].pvalue;
			
			//argument 1 is SE_BYTE (boolean).			
			if(arguments[1].type != SE_BYTE_T)
			{
				SE_Printf( handle, "httpPrintResponse - argument 1 should be SE_BYTE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_PRINT_RESPONSE);
			}//if.
			
			printBody = (char*)arguments[1].pvalue;

			if(*printBody == 00000000)
			{
				//print headers only.
				status = httpPrintResponse(handle, pHttpRequest, 00000001);
			}
			else if(*printBody == 00000001)
			{
				//print headers and body.
				status = httpPrintResponse(handle, pHttpRequest, 00000002);

			}//if/else.			

			break;

		}//case.


		case HTTP_PRINT_REQUEST:
		{
			HttpRequest*	pHttpRequest;
			
			//check the number of arguments is correct.			
			if((n_argument != 1) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+1)))
			{
				SE_Printf(handle, "httpPrintRequest - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_PRINT_REQUEST);
			}//if.
						
			//argument 0 is SE_OPAQUE (HttpRequest).
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpPrintRequest - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_PRINT_REQUEST);
			}//if.
			
			pHttpRequest = *(HttpRequest**)arguments[0].pvalue;

			status = httpPrintRequest(handle, pHttpRequest);

			break;

		}//case.


		case HTTP_SET_PROXY:
		{
			HttpClient *	pHttpClient;
			char *			proxy;
			char *			port;

			//
			// Check the number of arguments is correct
			//			
			if((n_argument != 3) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+3)))
			{
				SE_Printf( handle, "httpSetProxy - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_HTTP_SET_PROXY;
			}
			
			//
			// Argument 0 is SE_OPAQUE (HTTP client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "httpSetProxy - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_HTTP_SET_PROXY;
			}
			
			pHttpClient = *(HttpClient **) arguments[ 0 ].pvalue;

			//
			// Argument 1 is SE_STRING (the proxy name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "httpSetProxy - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_HTTP_SET_PROXY;
			}
			
			proxy = (char *) SE_STRING_CHARS( arguments[ 1 ].pvalue );

			//
			// Argument 2 is SE_STRING (the port)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "httpSetProxy - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_HTTP_SET_PROXY;
			}
			
			port = (char *) SE_STRING_CHARS( arguments[ 2 ].pvalue );

			status = httpSetProxy( handle, pHttpClient, proxy, port );

			break;
		}

		case HTTP_EMPTY_COOKIE_JAR:
		{
			HttpClient *	pHttpClient;

			//
			// Check the number of arguments is correct
			//			
			if((n_argument != 1) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+1)))
			{
				SE_Printf( handle, "httpEmptyCookieJar - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_HTTP_EMPTY_COOKIE_JAR;
			}
			
			//
			// Argument 0 is SE_OPAQUE (HTTP client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "httpEmptyCookieJar - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_HTTP_EMPTY_COOKIE_JAR;
			}
			
			pHttpClient = *(HttpClient **) arguments[ 0 ].pvalue;


			status = httpEmptyCookieJar( handle, pHttpClient );

			break;
		}

		case HTTP_ADD_MANUAL_COOKIE:
		{
			HttpRequest *		pHttpRequest;			
			char*				name;
			char*				value;
			
			//check the number of arguments is correct.						
			if((n_argument != 3) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+3)))
			{
				SE_Printf(handle, 
						  "httpAddManualCookie - wrong number of arguments ([line %d])\n", 
						  __LINE__);
				return (ERROR_HTTP_ADD_MANUAL_COOKIE);
			}
						
			//argument 0 is SE_OPAQUE (HttpRequest).			
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, 
						  "httpAddManualCookie - argument 0 should be SE_OPAQUE ([line %d])\n", 
						  __LINE__);
				return (ERROR_HTTP_ADD_MANUAL_COOKIE);
			}
			
			pHttpRequest = *(HttpRequest**)arguments[0].pvalue;
			
			//argument 1 is SE_STRING (the cookie name).
			if(arguments[1].type != SE_STRING_T)
			{
				SE_Printf(handle, 
						  "httpAddMannualCookie - argument 1 should be SE_STRING ([line %d])\n", 
						  __LINE__);
				return (ERROR_HTTP_ADD_MANUAL_COOKIE);
			}
						
			name = (char*)SE_STRING_CHARS(arguments[1].pvalue);
			
			//argument 2 is SE_STRING (the cookie value).
			if(arguments[2].type != SE_STRING_T)
			{
				SE_Printf(handle, 
						  "httpAddMannualCookie - argument 2 should be SE_STRING ([line %d])\n", 
						  __LINE__);
				return (ERROR_HTTP_ADD_MANUAL_COOKIE);
			}
						
			value = (char*)SE_STRING_CHARS(arguments[2].pvalue);
			status = httpAddManualCookie(handle,
										 pHttpRequest,
										 name,
										 value);
			break;
		}

		case HTTP_CLIENT_SET_COOKIE:
		{
			HttpClient*		pHttpClient;
			Cookie *pCookie;
			char *name, *value;
			
			//check the number of arguments is correct.						
			if((n_argument != 4) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+4)))
			{
				SE_Printf(handle, "httpClientSetCookie - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_CLIENT_SET_COOKIE);
			}//if.
						
			//argument 0 is SE_OPAQUE (HttpClient).			
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpClientSetCookie - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_CLIENT_SET_COOKIE);
			}//if.
			
			pHttpClient = *(HttpClient**)arguments[0].pvalue;
			
			//argument 1 is SE_STRING (the cookie name).			
			if(arguments[1].type != SE_STRING_T)
			{
				SE_Printf(handle, "httpClientSetCookie - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return (ERROR_HTTP_CLIENT_SET_COOKIE);
			}//if.
			name = (char*)SE_STRING_CHARS(arguments[1].pvalue);
			
			//argument 2 is SE_STRING (the cookie value).			
			if(arguments[2].type != SE_STRING_T)
			{
				SE_Printf(handle, "httpClientSetCookie - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return (ERROR_HTTP_CLIENT_SET_COOKIE);
			}//if.
			value = (char*)SE_STRING_CHARS(arguments[2].pvalue);
			
			//argument 3 is SE_STRING (the cookie host).			
			if(arguments[3].type != SE_STRING_T)
			{
				SE_Printf(handle, "httpClientSetCookie - argument 3 should be SE_STRING ([line %d])\n", __LINE__);
				return (ERROR_HTTP_CLIENT_SET_COOKIE);
			}//if.

			pCookie = createCookie((char*)SE_STRING_CHARS(arguments[3].pvalue));

			pCookie->name = (char*)malloc(((sizeof(char))*(strlen(name)))+1);
			strncpy(pCookie->name, name, (strlen(name)+1));

			pCookie->value = (char*)malloc(((sizeof(char))*(strlen(value)))+1);
			strncpy(pCookie->value, value, (strlen(value)+1));

			status = addCookieToClient(handle, pHttpClient, pCookie);

			break;
		}//case.

		case HTTP_SET_COOKIE:
		{
			HttpClient*		pHttpClient;
			Cookie *pCookie;
			char *name, *value;
			
			//check the number of arguments is correct.						
			if((n_argument != 5) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+5)))
			{
				SE_Printf(handle, "httpSetCookie - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_SET_COOKIE);
			}//if.
						
			//argument 0 is SE_OPAQUE (HttpClient).			
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpSetCookie - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_SET_COOKIE);
			}//if.
			
			pHttpClient = *(HttpClient**)arguments[0].pvalue;

			//argument 1 is SE_STRING (the cookie host).			
			if(arguments[1].type != SE_STRING_T)
			{
				SE_Printf(handle, "httpSetCookie - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return (ERROR_HTTP_SET_COOKIE);
			}//if.

			pCookie = createCookie((char*)SE_STRING_CHARS(arguments[1].pvalue));

			//argument 2 is SE_STRING (the cookie path - currently ignored).			
			if(arguments[2].type != SE_STRING_T)
			{
				SE_Printf(handle, "httpSetCookie - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return (ERROR_HTTP_SET_COOKIE);
			}//if.
			
			//argument 3 is SE_STRING (the cookie name).			
			if(arguments[3].type != SE_STRING_T)
			{
				SE_Printf(handle, "httpSetCookie - argument 3 should be SE_STRING ([line %d])\n", __LINE__);
				return (ERROR_HTTP_SET_COOKIE);
			}//if.
			name = (char*)SE_STRING_CHARS(arguments[3].pvalue);
			pCookie->name = (char*)malloc(((sizeof(char))*(strlen(name)))+1);
			strncpy(pCookie->name, name, (strlen(name)+1));
			

			//argument 4 is SE_STRING (the cookie value).			
			if(arguments[4].type != SE_STRING_T)
			{
				SE_Printf(handle, "httpSetCookie - argument 4 should be SE_STRING ([line %d])\n", __LINE__);
				return (ERROR_HTTP_SET_COOKIE);
			}//if.
			value = (char*)SE_STRING_CHARS(arguments[4].pvalue);
			pCookie->value = (char*)malloc(((sizeof(char))*(strlen(value)))+1);
			strncpy(pCookie->value, value, (strlen(value)+1));

			status = addCookieToClient(handle, pHttpClient, pCookie);

			break;
		}//case.

		case HTTP_PRINT_ALL_REQUESTS:
		{
			HttpClient*	pHttpClient;
			
			//check the number of arguments is correct.						
			if((n_argument != 1) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+1)))
			{
				SE_Printf(handle, "httpPrintAllRequests - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_PRINT_ALL_REQUESTS);
			}//if.
						
			//argument 0 is SE_OPAQUE (HttpClient).		
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpPrintAllRequests - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_PRINT_ALL_REQUESTS);
			}//if.
			
			pHttpClient = *(HttpClient**)arguments[0].pvalue;

			status = httpPrintAllRequests( handle, 
										   pHttpClient);

			break;

		}//case.


		case HTTP_PRINT_ALL_RESPONSES:
		{
			HttpClient*		pHttpClient;
			char*			printBody;
			
			//check the number of arguments is correct.						
			if((n_argument != 2) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+2)))
			{
				SE_Printf(handle, "httpPrintAllResponses - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_PRINT_ALL_RESPONSES);
			}//if.
						
			//argument 0 is SE_OPAQUE (HttpClient).			
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpPrintAllResponses - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_PRINT_ALL_RESPONSES);
			}//if.
			
			pHttpClient = *(HttpClient**) arguments[0].pvalue;

			//argument 1 is SE_BYTE (boolean).			
			if(arguments[1].type != SE_BYTE_T)
			{
				SE_Printf(handle, "httpPrintAllResponses - argument 1 should be SE_BYTE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_PRINT_ALL_RESPONSES);
			}//if.
			
			printBody = (char*)arguments[1].pvalue;			

			status = httpPrintAllResponses( handle, 
										    pHttpClient,
											*printBody);

			break;

		}//case.


		case HTTP_SET_RETRIES:
		{
			HttpClient *	pHttpClient;
			int				retries;

			//check the number of arguments is correct.						
			if((n_argument != 2) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+2)))
			{
				SE_Printf(handle, "httpSetRetries - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_SET_RETRIES);
			}//if.

			//
			// Argument 0 is SE_OPAQUE (HTTP client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "httpSetRetries - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_HTTP_SET_RETRIES;
			}
			
			pHttpClient = *(HttpClient **) arguments[ 0 ].pvalue;

			//
			// Argument 1 is SE_INT (int)
			//
			if ( arguments[ 1 ].type != SE_INT_T )
			{
				SE_Printf( handle, "httpSetRetries - argument 1 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_HTTP_SET_RETRIES;
			}
			
			retries = *((int *) arguments[ 1 ].pvalue);

			status = httpSetRetries( handle, 
								     pHttpClient,
									 retries );

			break;
		}

		case HTTP_SET_TIMEOUT:
		{
			HttpClient *	pHttpClient;
			int				timeout;

			//check the number of arguments is correct.						
			if((n_argument != 2) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+2)))
			{
				SE_Printf(handle, "httpSetTimeout - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_SET_TIMEOUT);
			}//if.

			//
			// Argument 0 is SE_OPAQUE (HTTP client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "httpSetTimeout - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_HTTP_SET_TIMEOUT;
			}
			
			pHttpClient = *(HttpClient **) arguments[ 0 ].pvalue;

			//
			// Argument 1 is SE_INT (int)
			//
			if ( arguments[ 1 ].type != SE_INT_T )
			{
				SE_Printf( handle, "httpSetTimeout - argument 1 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_HTTP_SET_TIMEOUT;
			}
			
			timeout = *((int *) arguments[ 1 ].pvalue);

			status = httpSetTimeout( handle, 
								     pHttpClient,
									 timeout );

			break;
		}

		case PRINT_STRING:

			for (iArg=0; iArg<1 && argsValid; iArg++)
				argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				status = printString(	handle,
										(SE_STRING*)(arguments[0].pvalue));
			break;

		case SET_STRING:
		{
			SE_STRING *		target;
			char *			value;

			//check the number of arguments is correct.						
			if((n_argument != 2) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+2)))
			{
				SE_Printf(handle, "setString - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_SET_STRING);
			}//if.

			//
			// Argument 0 is SE_STRING (the target string)
			//
			if ( arguments[ 0 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setString - argument 0 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SET_STRING;
			}
			
			target = arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (the new value)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setString - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SET_STRING;
			}
			
			value = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			status = setString( handle, target, value );
			
			break;
		}
		
		case HTTP_CLOSE_KEEP_ALIVE_SOCKETS:
		{
			HttpClient*		pHttpClient;

			//check the number of arguments is correct.					
			if((n_argument != 1) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+1)))
			{
				SE_Printf(handle, "httpCloseKeepAliveSockets - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_CLOSE_KEEP_ALIVE_SOCKETS);
			}
			
			//argument 0 is SE_OPAQUE (HttpClient).
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpCloseKeepAliveSockets - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_CLOSE_KEEP_ALIVE_SOCKETS);
			}
			
			pHttpClient = *(HttpClient**)arguments[0].pvalue;

			status = httpCloseKeepAliveSockets(handle, "httpCloseKeepAliveSockets", logData, pHttpClient);

			break;
		}

		case (HTTP_CREATE_BROWSER):
		{
			HttpClient*		p_http_client;
			HttpBrowser**	pp_http_browser;

			//check the number of arguments is correct.						
			if((n_argument != 2) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+2)))
			{
				SE_Printf(handle, "httpCreateBrowser - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_CREATE_BROWSER);
			}

			//argument 0 is SE_OPAQUE (HttpClient).
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpCreateBrowser - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_CREATE_BROWSER);
			}

			p_http_client = *(HttpClient**)arguments[0].pvalue;

			//argument 1 is SE_OPAQUE (HttpBrowser).			
			if(arguments[1].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpCreateBrowser - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_CREATE_BROWSER);
			}

			pp_http_browser = (HttpBrowser**)arguments[1].pvalue;

			status = httpCreateBrowser(handle,
									   p_http_client,
									   pp_http_browser);

			break;
		}

		case (HTTP_RUN_BROWSER):
		{
			HttpBrowser*	p_http_browser;
			int				max_num_of_threads;			

			//check the number of arguments is correct.						
			if((n_argument != 2) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+2)))
			{
				SE_Printf(handle, "httpRunBrowser - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_RUN_BROWSER);
			}

			//argument 0 is SE_OPAQUE (HttpBrowser).
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpRunBrowser - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_RUN_BROWSER);
			}

			p_http_browser = *(HttpBrowser**)arguments[0].pvalue;

			//argument 1 is SE_INT (int).
			if(arguments[1].type != SE_INT_T)
			{
				SE_Printf(handle, "httpRunBrowser - argument 1 should be SE_INT ([line %d])\n", __LINE__);
				return (ERROR_HTTP_RUN_BROWSER);
			}
			
			max_num_of_threads = *((int*)arguments[1].pvalue);			

			status = httpRunBrowser(handle,
									"httpRunBrowser",
									logData,
									p_http_browser,
									max_num_of_threads);

			break;
		}

		case (HTTP_DESTROY_BROWSER):
		{
			HttpBrowser**	pp_http_browser;

			//check the number of arguments is correct.						
			if((n_argument != 1) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+1)))
			{
				SE_Printf(handle, "httpDestroyBrowser - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_DESTROY_BROWSER);
			}

			//argument 0 is SE_OPAQUE (HttpBrowser).
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpDestroyBrowser - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_DESTROY_BROWSER);
			}

			pp_http_browser = (HttpBrowser**)arguments[0].pvalue;

			status = httpDestroyBrowser(handle, "httpDestroyBrowser", logData, pp_http_browser);

			break;
		}

		case (HTTP_ADD_REQUEST_TO_BROWSER):
		{
			HttpBrowser*	p_http_browser;
			HttpRequest*	p_http_request;
			char*			use_ssl;

			//check the number of arguments is correct.						
			if((n_argument != 3) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+3)))
			{
				SE_Printf(handle, "httpAddRequestToBrowser - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_ADD_REQUEST_TO_BROWSER);
			}

			//argument 0 is SE_OPAQUE (HttpBrowser).
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpAddRequestToBrowser - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_ADD_REQUEST_TO_BROWSER);
			}
			
			p_http_browser = *(HttpBrowser**)arguments[0].pvalue;

			//argument 1 is SE_OPAQUE (HttpRequest).
			if(arguments[1].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpAddRequestToBrowser - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_ADD_REQUEST_TO_BROWSER);
			}

			//argument 2 is SE_BYTE (boolean - use SSL/TLS if true, not SSL/TLS if false).			
			if(arguments[2].type != SE_BYTE_T)
			{
				SE_Printf(handle, "httpAddRequestToBrowser - argument 2 should be SE_BYTE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_RUN_REQUEST);
			}//if.
			
			use_ssl = (char*)arguments[2].pvalue;

			p_http_request = *(HttpRequest**)arguments[1].pvalue;

			status = httpAddRequestToBrowser(handle,
											 p_http_browser,
											 p_http_request,
											 *use_ssl);

			break;
		}

		case (HTTP_EMPTY_BROWSER):
		{
			HttpBrowser*	p_http_browser;

			//check the number of arguments is correct.						
			if((n_argument != 1) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+1)))
			{
				SE_Printf(handle, "httpEmptyBrowser - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_DESTROY_BROWSER);
			}

			//argument 0 is SE_OPAQUE (HttpBrowser).
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpEmptyBrowser - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_DESTROY_BROWSER);
			}

			p_http_browser = *(HttpBrowser**)arguments[0].pvalue;

			status = httpEmptyBrowser(handle,
									  p_http_browser);

			break;
		}

		case (HTTP_SET_NAGLE_ALGORITHM):
		{
			HttpClient*		p_http_client;
			char*			enable;
							
			if((n_argument != 2) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+2)))
			{
				SE_Printf(handle, "httpSetNagleAlgorithm - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_SET_NAGLE_ALGORITHM);
			}
			
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpSetNagleAlgorithm - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_SET_NAGLE_ALGORITHM);
			}

			p_http_client = *(HttpClient**)arguments[0].pvalue;			
									
			if(arguments[1].type != SE_BYTE_T)
			{
				SE_Printf(handle, "httpSetNagleAlgorithm - argument 1 should be SE_BYTE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_SET_NAGLE_ALGORITHM);
			}
			
			enable = (char*)arguments[1].pvalue;

			status = httpSetNagleAlgorithm(handle,
										   p_http_client,
										   *enable);

			break;
		}

		case (HTTP_MINI_PRINT_ALL_REQUESTS):
		{
			HttpClient*		p_http_client;
			
			if((n_argument != 1) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+1)))
			{
				SE_Printf(handle, "httpMiniPrintAllRequests - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_MINI_PRINT_ALL_REQUESTS);
			}

			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpMiniPrintAllRequests - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_MINI_PRINT_ALL_REQUESTS);
			}

			p_http_client = *(HttpClient**)arguments[0].pvalue;

			status = httpMiniPrintAllRequests(handle,
											  p_http_client);

			break;
		}
		
		case (HTTP_MINI_PRINT_ALL_RESPONSES):
		{
			HttpClient*		p_http_client;
			
			if((n_argument != 1) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+1)))
			{
				SE_Printf(handle, "httpMiniPrintAllResponses - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_MINI_PRINT_ALL_RESPONSES);
			}

			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpMiniPrintAllResponses - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_MINI_PRINT_ALL_RESPONSES);
			}

			p_http_client = *(HttpClient**)arguments[0].pvalue;

			status = httpMiniPrintAllResponses(handle,
											   p_http_client);

			break;
		}

		case (HTTP_MINI_PRINT_REQUEST):
		{
			HttpRequest*	pHttpRequest;
									
			if((n_argument != 1) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+1)))
			{
				SE_Printf(handle, "httpMiniPrintRequest - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_MINI_PRINT_REQUEST);
			}
									
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpMiniPrintRequest - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_MINI_PRINT_REQUEST);
			}
			
			pHttpRequest = *(HttpRequest**)arguments[0].pvalue;

			status = httpMiniPrintRequest(handle,
										  pHttpRequest);

			break;
		}

		case (HTTP_MINI_PRINT_RESPONSE):
		{
			HttpRequest*	pHttpRequest;
									
			if((n_argument != 1) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+1)))
			{
				SE_Printf(handle, "httpMiniPrintResponse - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_MINI_PRINT_RESPONSE);
			}
									
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpMiniPrintResponse - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_MINI_PRINT_RESPONSE);
			}
			
			pHttpRequest = *(HttpRequest**)arguments[0].pvalue;

			status = httpMiniPrintResponse(handle,
										   pHttpRequest);

			break;
		}

		case (HTTP_SET_ERROR_REPORTING_LEVEL):
		{
			HttpClient*		p_http_client;
			int				level;
			
			if((n_argument != 2) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+2)))
			{
				SE_Printf(handle, "httpSetErrorReportingLevel - wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_HTTP_SET_ERROR_REPORTING_LEVEL);
			}

			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpSetErrorReportingLevel - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return (ERROR_HTTP_SET_ERROR_REPORTING_LEVEL);
			}

			p_http_client = *(HttpClient**)arguments[0].pvalue;

			if(arguments[1].type != SE_INT_T)
			{
				SE_Printf(handle, "httpSetErrorReportingLevel - argument 1 should be SE_INT ([line %d])\n", __LINE__);
				return (ERROR_HTTP_SET_ERROR_REPORTING_LEVEL);
			}
			
			level = *((int*)arguments[1].pvalue);

			status = httpSetErrorReportingLevel(handle,
												p_http_client,
												level);

			break;
		}

		case (HTTP_WRITE_ALL_HTTP_REQUESTS_RESPONSES_TO_FILE):
		{
			HttpClient*		p_http_client;			
			char*			file_uri;

			if((n_argument != 2) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+2)))
			{
				SE_Printf(handle, "httpWriteAllHTTPRequestsResponsesToFile - wrong number of arguments ([line %d]).\n", __LINE__);
				return (ERROR_HTTP_WRITE_ALL_HTTP_REQUESTS_RESPONSES_TO_FILE);
			}

			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpWriteAllHTTPRequestsResponsesToFile - argument 0 should be SE_OPAQUE ([line %d]).\n", __LINE__);
				return (ERROR_HTTP_WRITE_ALL_HTTP_REQUESTS_RESPONSES_TO_FILE);
			}

			p_http_client = *(HttpClient**)arguments[0].pvalue;

			if(arguments[1].type != SE_STRING_T)
			{
				SE_Printf(handle, "httpWriteAllHTTPRequestsResponsesToFile - argument 1 should be SE_STRING ([line %d]).\n", __LINE__);
				return (ERROR_HTTP_WRITE_ALL_HTTP_REQUESTS_RESPONSES_TO_FILE);
			}
			
			file_uri = (char*)SE_STRING_CHARS(arguments[1].pvalue);

			status = httpWriteAllHTTPRequestsResponsesToFile(handle,
															 p_http_client,
															 file_uri);

			break;
		}

		case (HTTP_WRITE_ALL_HTTP_REQUESTS_TO_FILE):
		{
			HttpClient*		p_http_client;			
			char*			file_uri;

			if((n_argument != 2) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+2)))
			{
				SE_Printf(handle, "httpWriteAllHTTPRequestsToFile - wrong number of arguments ([line %d]).\n", __LINE__);
				return (ERROR_HTTP_WRITE_ALL_HTTP_REQUESTS_TO_FILE);
			}

			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpWriteAllHTTPRequestsToFile - argument 0 should be SE_OPAQUE ([line %d]).\n", __LINE__);
				return (ERROR_HTTP_WRITE_ALL_HTTP_REQUESTS_TO_FILE);
			}

			p_http_client = *(HttpClient**)arguments[0].pvalue;

			if(arguments[1].type != SE_STRING_T)
			{
				SE_Printf(handle, "httpWriteAllHTTPRequestsToFile - argument 1 should be SE_STRING ([line %d]).\n", __LINE__);
				return (ERROR_HTTP_WRITE_ALL_HTTP_REQUESTS_TO_FILE);
			}
			
			file_uri = (char*)SE_STRING_CHARS(arguments[1].pvalue);

			status = httpWriteAllHTTPRequestsToFile(handle,
													p_http_client,
													file_uri);

			break;
		}

		case (HTTP_WRITE_ALL_HTTP_RESPONSES_TO_FILE):
		{
			HttpClient*		p_http_client;			
			char*			file_uri;

			if((n_argument != 2) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+2)))
			{
				SE_Printf(handle, "httpWriteAllHTTPResponsesToFile - wrong number of arguments ([line %d]).\n", __LINE__);
				return (ERROR_HTTP_WRITE_ALL_HTTP_RESPONSES_TO_FILE);
			}

			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "httpWriteAllHTTPResponsesToFile - argument 0 should be SE_OPAQUE ([line %d]).\n", __LINE__);
				return (ERROR_HTTP_WRITE_ALL_HTTP_RESPONSES_TO_FILE);
			}

			p_http_client = *(HttpClient**)arguments[0].pvalue;

			if(arguments[1].type != SE_STRING_T)
			{
				SE_Printf(handle, "httpWriteAllHTTPResponsesToFile - argument 1 should be SE_STRING ([line %d]).\n", __LINE__);
				return (ERROR_HTTP_WRITE_ALL_HTTP_RESPONSES_TO_FILE);
			}
			
			file_uri = (char*)SE_STRING_CHARS(arguments[1].pvalue);

			status = httpWriteAllHTTPResponsesToFile(handle,
													 p_http_client,
													 file_uri);

			break;
		}

		case HTTP_GET_RESPONSE_BODY:
		{
			HttpRequest*	p_http_request;			
			SE_STRING*		p_result_string;
		   						
			if((n_argument != 2) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+2)))
			{
				SE_Printf(handle,
						  "httpGetResponseBody(): Wrong number of arguments ([line %d])\n",
						  __LINE__);
				return (ERROR_HTTP_GET_RESPONSE_BODY);
			}
									
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle,
						  "httpGetResponseBody(): argument 0 should be SE_OPAQUE ([line %d])\n",
						  __LINE__);
				return (ERROR_HTTP_GET_RESPONSE_BODY);
			}
			
			p_http_request = *(HttpRequest**) arguments[0].pvalue;					

			if(arguments[1].type != SE_STRING_T)
			{
				SE_Printf(handle, "httpGetResponseBody(): argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return (ERROR_HTTP_GET_RESPONSE_BODY);
			}
			
			p_result_string = (SE_STRING*)(arguments[1].pvalue);

			status = httpGetResponseBody(handle,
										 p_http_request,
										 p_result_string);
		   
			break;

		}

		case HTTP_GET_WHOLE_RESPONSE_BODY:
		{
			HttpRequest*	p_http_request;			
			SE_STRING*		p_result_string;
		   						
			if((n_argument != 2) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+2)))
			{
				SE_Printf(handle,
						  "httpGetWholeResponseBody(): Wrong number of arguments ([line %d])\n",
						  __LINE__);
				return (ERROR_HTTP_GET_WHOLE_RESPONSE_BODY);
			}
									
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle,
						  "httpGetWholeResponseBody(): argument 0 should be SE_OPAQUE ([line %d])\n",
						  __LINE__);
				return (ERROR_HTTP_GET_WHOLE_RESPONSE_BODY);
			}
			
			p_http_request = *(HttpRequest**) arguments[0].pvalue;					

			if(arguments[1].type != SE_STRING_T)
			{
				SE_Printf(handle, "httpGetWholeResponseBody(): argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return (ERROR_HTTP_GET_WHOLE_RESPONSE_BODY);
			}
			
			p_result_string = (SE_STRING*)(arguments[1].pvalue);

			status = httpGetWholeResponseBody(handle,
											  p_http_request,
											  p_result_string);
		   
			break;

		}
		
		case HTTP_SET_CLIENT_IP_ADDRESS:
		{
			HttpClient*		p_http_client = NULL;			
			char*			p_ip_string = NULL;
		   						
			if(n_argument < 2)
			{
				SE_Printf(handle,
						  "httpSetClientIPAddress(): Wrong number of arguments. Expected 2 or more, got [%d]",						  
						  n_argument);
				return (ERROR_HTTP_SET_CLIENT_IP_ADDRESS);
			}
									
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle,"%s",
						  "httpSetClientIPAddress(): argument 0 should be of type [HttpClient]");
				return (ERROR_HTTP_SET_CLIENT_IP_ADDRESS);
			}
			
			p_http_client = *(HttpClient**) arguments[0].pvalue;					

			if(arguments[1].type != SE_STRING_T)
			{
				SE_Printf(handle,"%s",
						  "httpSetClientIPAddress(): argument 1 should be of type [string]");
				return (ERROR_HTTP_SET_CLIENT_IP_ADDRESS);
			}
			
			p_ip_string = (char*)SE_STRING_CHARS(arguments[1].pvalue);			

			p_http_client->m_client_ip_address = p_ip_string;

			status = SUCCESS;
		   
			break;
		}

		case HTTP_CLEANUP:
		{
			HttpClient* p_http_client = NULL;						
		   						
			if(n_argument < 1)
			{
				SE_Printf(handle,
						  "httpCleanup(): Wrong number of arguments. Expected 1, got [%d].",						  
						  n_argument);
				return ERROR_HTTP_CLEANUP;
			}
									
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle,"%s",
						  "httpCleanup(): argument 0 should be of type [HttpClient].");
				return ERROR_HTTP_CLEANUP;
			}
			
			p_http_client = *(HttpClient**)arguments[0].pvalue;											

			status = httpCleanup(handle,
								 p_http_client);

			break;
		}

		case PARSE_STRING:
		{
			char*			p_search_me;
			char*			p_start;
			char*			p_finish;
			int				occurrence;
			SE_STRING*		p_result;			
						
			if((n_argument != 5) && (n_argument != (THIN_CLIENT_EXTRA_ARGS+5)))
			{
				SE_Printf(handle, "parseString(): Wrong number of arguments ([line %d])\n", __LINE__);
				return (ERROR_PARSE_STRING);
			}
									
			if(arguments[0].type != SE_STRING_T)
			{
				SE_Printf(handle, "parseString(): Argument 0 should be SE_STRING_T ([line %d])\n", __LINE__);
				return (ERROR_PARSE_STRING);
			}
						
			p_search_me = (char*)SE_STRING_CHARS(arguments[0].pvalue);
						
			if(arguments[1].type != SE_STRING_T)
			{
				SE_Printf(handle, "parseString(): Argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return (ERROR_PARSE_STRING);
			}
			
			p_start = (char*)SE_STRING_CHARS(arguments[1].pvalue);
						
			if(arguments[2].type != SE_STRING_T)
			{
				SE_Printf(handle, "parseString(): Argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return (ERROR_PARSE_STRING);
			}
			
			p_finish = (char*)SE_STRING_CHARS(arguments[2].pvalue);
						
			if(arguments[3].type != SE_INT_T)
			{
				SE_Printf(handle, "parseString(): Argument 3 should be SE_INT ([line %d])\n", __LINE__);
				return (ERROR_PARSE_STRING);
			}
			
			occurrence = *((int*) arguments[3].pvalue);
			
			if(arguments[4].type != SE_STRING_T)
			{
				SE_Printf(handle, "parseString)(): Argument 4 should be SE_STRING ([line %d])\n", __LINE__);
				return (ERROR_PARSE_STRING);
			}
			
			p_result = (SE_STRING*)(arguments[4].pvalue);			
			
			status = parseString(handle,
							     p_search_me,
								 p_start,
								 p_finish,
								 occurrence,
								 p_result);		   
			break;
		}

		default:
		{
			SE_Printf( handle, 
					   "Http Error: execute procedure received unknown function number %d\n", 
					   method);
			return HTTP_ERROR;
		}
	}

	return status;
}

int loadJavaConnector(SE_HANDLE*	p_engine_handle)
{	
	if(!m_java_connector_lib_loaded)
	{
		SE_XEnvironment		java_connector_environment;
		char*				lib_location;				
		
		if(SE_XEnvironmentDir(&java_connector_environment) != SE_XLIBRARY_ERROR)
		{
			if(java_connector_environment.exists)
			{
				char* temp_str = "\\applications\\com.scapatech.java\\JavaConnector.dll";				

				lib_location = (char*)malloc((strlen(java_connector_environment.string) + strlen(temp_str) + 1) * sizeof(char));

				if(lib_location == NULL)
				{
					char*		p_err_msg = "loadJavaConnector(): Error creating Java Connector library path.";

					printf(p_err_msg);
					printf("\n");

					SE_Printf(p_engine_handle,
							  "%s",
							  p_err_msg);

					return (FAILURE);
				}

				sprintf(lib_location,
						"%s%s",
						java_connector_environment.string,
						temp_str);					

				if(SE_XLibraryCreate(&m_java_connector_lib, lib_location) != SE_XLIBRARY_ERROR)
				{					
					if(SE_XLibrarySymbol(&m_java_connector_lib, "SE_ComponentExecuteProcedure", (void **)&m_pf_java_connector_SE_ComponentExecuteProcedure) == SE_XLIBRARY_ERROR)
					{												
						char*		p_err_msg = "loadJavaConnector(): Error loading Java Connector library functions.";

						printf(p_err_msg);
						printf("\n");

						SE_Printf(p_engine_handle,"%s",
								  p_err_msg);

						free((void*)lib_location);

						return (FAILURE);						
					}

					if(SE_XLibrarySymbol(&m_java_connector_lib, "SE_ComponentInitialiseProcedure", (void **)&m_pf_java_connector_SE_ComponentInitialiseProcedure) == SE_XLIBRARY_ERROR)
					{						
						char*		p_err_msg = "loadJavaConnector(): Error loading Java Connector library functions.";

						printf(p_err_msg);
						printf("\n");

						SE_Printf(p_engine_handle,"%s",
								  p_err_msg);

						free((void*)lib_location);

						return (FAILURE);
					}

					if(SE_XLibrarySymbol(&m_java_connector_lib, "SE_ComponentFinaliseProcedure", (void **)&m_pf_java_connector_SE_ComponentFinaliseProcedure) == SE_XLIBRARY_ERROR)
					{						
						char*		p_err_msg = "loadJavaConnector(): Error loading Java Connector library functions.";

						printf(p_err_msg);
						printf("\n");

						SE_Printf(p_engine_handle,"%s",
								  p_err_msg);

						free((void*)lib_location);

						return (FAILURE);
					}					

					m_java_connector_lib_loaded = TRUE;					
				}

				free((void*)lib_location);
			}
		}
	}
	
	return (SUCCESS);
}



/****************************************************************************************
 *																						*
 *		Beginning of functions with directly corresponding connector equivalents		*
 *																						*
 ****************************************************************************************/
SE_INT writeHTTPResponseToFile(SE_HANDLE* handle, HttpRequest* p_http_request)
{
	return (writeHTTPRequestToFile(handle, p_http_request, TRUE));
}

SE_INT writeHTTPRequestToFile(SE_HANDLE* handle, HttpRequest* p_http_request, BOOL is_response)
{
	char* secure_mode = NULL;
	char* host = NULL;
	char* port = NULL;	
	DWORD		wait_rtn = 0;
	FILE*		p_request_file = NULL;	
	int			temp_size = 0;		
	char*		temp_buffer = NULL;
	char*		temp_buffer_2 = NULL;
	char*		temp_buffer_3 = NULL;
	int			a = 0;

	if(is_response == TRUE)
	{
		temp_size = strlen(m_scapa_http_root_debug_directory) + strlen("\\user__\\http_response_connection__transaction_.txt") + 30 + 8 + 1;
	}
	else
	{
		temp_size = strlen(m_scapa_http_root_debug_directory) + strlen("\\user__\\http_request_connection__transaction_.txt") + 30 + 8 + 1;
	}

	temp_buffer = (char*)malloc(temp_size * sizeof(char));

	memset(temp_buffer, '\0', temp_size);
	
	//check if the "...../debug/replay/run_0xAAAABBBB_4/user_0xHTTP_CLIENT_1" has been created yet for this client.
	if(sprintf(temp_buffer, "%s\\user_%X_%d", m_scapa_http_root_debug_directory, p_http_request->pHttpClient, p_http_request->pHttpClient->m_used_count) == -1)
	{
		SE_Printf(handle,
				  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. sprintf() failed creating \"user_\" directory string.",
				  p_http_request->pHttpClient);

		printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. sprintf() failed creating \"user_\" directory string.\n",
			   p_http_request->pHttpClient);

		free((void*)temp_buffer);
		return (ERROR_DEBUG_WRITE_NOT_OK);
	}

	if(_access(temp_buffer, 00) == -1)
	{
		//get lock and create the directory.
		p_http_request->pHttpClient->m_debug_semaphore_2 = CreateSemaphore(NULL,
																		   1,
																		   1,
																		   "SCAPA_HTTP_CONNECTOR_ROOT_DEBUG_DIRECTORY_SEMAPHORE_2");

		if(p_http_request->pHttpClient->m_debug_semaphore_2 == NULL)
		{
			SE_Printf(handle,
					  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Failed to create semaphore.",				  
					  p_http_request->pHttpClient,
					  GetLastError(),
					  temp_buffer);

			printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Failed to create semaphore.\n",				
				   p_http_request->pHttpClient,
				   GetLastError(),
				   temp_buffer);

			free((void*)temp_buffer);
			return (ERROR_DEBUG_WRITE_NOT_OK);
		}

		wait_rtn = WaitForSingleObject(p_http_request->pHttpClient->m_debug_semaphore_2,
									   INFINITE);

		switch(wait_rtn)
		{
			case(WAIT_ABANDONED):
				
				SE_Printf(handle,
						  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): Error creating debug file [%s] for HTTP request / response. Semaphore wait abandoned.",				  
						  p_http_request->pHttpClient,					  
						  temp_buffer);

				printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file [%s] for HTTP request / response. Semaphore wait abandoned.\n",				
					   p_http_request->pHttpClient,				   
					   temp_buffer);

				if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
							  p_http_request->pHttpClient,
							  GetLastError(),
							  temp_buffer);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
						   p_http_request->pHttpClient,
						   GetLastError(),
						   temp_buffer);

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}
				else
				{
					if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
					{
						SE_Printf(handle,
								  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
								  p_http_request->pHttpClient,					  
								  GetLastError(),
								  temp_buffer);

						printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
							   p_http_request->pHttpClient,
							   GetLastError(),
							   temp_buffer);					

						p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
					}

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}

				free((void*)temp_buffer);
				return (ERROR_DEBUG_WRITE_NOT_OK);

			case(WAIT_OBJECT_0):
				
				break;
			
			case(WAIT_TIMEOUT):
				
				SE_Printf(handle,
						  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file [%s] for HTTP request / response. Semaphore wait time-out.",
						  p_http_request->pHttpClient,					  
						  temp_buffer);

				printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file [%s] for HTTP request / response. Semaphore wait time-out.\n",				
					   p_http_request->pHttpClient,				   
					   temp_buffer);

				if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
							  p_http_request->pHttpClient,
							  GetLastError(),
							  temp_buffer);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
						   p_http_request->pHttpClient,
						   GetLastError(),
						   temp_buffer);

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}
				else
				{
					if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
					{
						SE_Printf(handle,
								  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
								  p_http_request->pHttpClient,					  
								  GetLastError(),
								  temp_buffer);

						printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
							   p_http_request->pHttpClient,
							   GetLastError(),
							   temp_buffer);					

						p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
					}

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}

				free((void*)temp_buffer);
				return (ERROR_DEBUG_WRITE_NOT_OK);

			case(WAIT_FAILED):
				
				SE_Printf(handle,
						  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Semaphore wait failed.",				  
						  p_http_request->pHttpClient,
						  GetLastError(),
						  temp_buffer);

				printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Semaphore wait failed.\n",				
					   p_http_request->pHttpClient,
					   GetLastError(),
					   temp_buffer);

				if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
							  p_http_request->pHttpClient,
							  GetLastError(),
							  temp_buffer);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
						   p_http_request->pHttpClient,
						   GetLastError(),
						   temp_buffer);

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}
				else
				{
					if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
					{
						SE_Printf(handle,
								  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
								  p_http_request->pHttpClient,					  
								  GetLastError(),
								  temp_buffer);

						printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
							   p_http_request->pHttpClient,
							   GetLastError(),
							   temp_buffer);					

						p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
					}

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}

				free((void*)temp_buffer);
				return (ERROR_DEBUG_WRITE_NOT_OK);

			default:
				SE_Printf(handle,
						  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file [%s] for HTTP request / response. Unknown error.",
						  p_http_request->pHttpClient,					  
						  temp_buffer);

				printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file [%s] for HTTP request / response. Unknown error.\n",				
					   p_http_request->pHttpClient,				   
					   temp_buffer);

				if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
							  p_http_request->pHttpClient,
							  GetLastError(),
							  temp_buffer);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
						   p_http_request->pHttpClient,
						   GetLastError(),
						   temp_buffer);

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}
				else
				{
					if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
					{
						SE_Printf(handle,
								  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
								  p_http_request->pHttpClient,					  
								  GetLastError(),
								  temp_buffer);

						printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
							   p_http_request->pHttpClient,
							   GetLastError(),
							   temp_buffer);					

						p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
					}

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}

				free((void*)temp_buffer);
				return (ERROR_DEBUG_WRITE_NOT_OK);
		}		

		if(_access(temp_buffer, 00) == 0)
		{
			if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
			{
				SE_Printf(handle,
						  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
						  p_http_request->pHttpClient,
						  GetLastError(),
						  temp_buffer);

				printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
					   p_http_request->pHttpClient,
					   GetLastError(),
					   temp_buffer);

				p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
			}
			else
			{
				if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
							  p_http_request->pHttpClient,					  
							  GetLastError(),
							  temp_buffer);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
						   p_http_request->pHttpClient,
						   GetLastError(),
						   temp_buffer);					

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}

				p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
			}

			free((void*)temp_buffer);
			return (DEBUG_WRITE_OK);
		}

		//create the directory.
		if(_mkdir(temp_buffer) != 0)
		{
			SE_Printf(handle,
					  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file [%s] for HTTP request / response. _mkdir() failed.",
					  p_http_request->pHttpClient,					  
					  temp_buffer);

			printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file [%s] for HTTP request / response. _mkdir() failed.\n",				
				   p_http_request->pHttpClient,				   
				   temp_buffer);

			if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
			{
				SE_Printf(handle,
						  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
						  p_http_request->pHttpClient,
						  GetLastError(),
						  temp_buffer);

				printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
					   p_http_request->pHttpClient,
					   GetLastError(),
					   temp_buffer);

				p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
			}
			else
			{
				if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
							  p_http_request->pHttpClient,					  
							  GetLastError(),
							  temp_buffer);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
						   p_http_request->pHttpClient,
						   GetLastError(),
						   temp_buffer);					

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}

				p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
			}

			free((void*)temp_buffer);
			return (ERROR_DEBUG_WRITE_NOT_OK);
		}		
	}

	//create the name of the file.
	//...../http_request_connection_1_transaction_1.txt OR //...../http_response_connection_1_transaction_1.txt
	temp_buffer_2 = (char*)malloc(temp_size * sizeof(char));

	if(is_response == TRUE)
	{
		temp_buffer_3 = "%s\\http_response_connection_%d_transaction_%d.txt";
	}
	else
	{
		temp_buffer_3 = "%s\\http_request_connection_%d_transaction_%d.txt";
	}

	if(sprintf(temp_buffer_2, temp_buffer_3, temp_buffer, p_http_request->m_connection_number, p_http_request->m_transaction_number) == -1)
	{
		SE_Printf(handle,
				  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. sprintf() failed creating file name string.",
				  p_http_request->pHttpClient);

		printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. sprintf() failed creating file name string.\n",
			   p_http_request->pHttpClient);

		if(p_http_request->pHttpClient->m_debug_semaphore_2 != NULL)
		{
			if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
			{
				SE_Printf(handle,
						  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
						  p_http_request->pHttpClient,
						  GetLastError(),
						  temp_buffer);

				printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
					   p_http_request->pHttpClient,
					   GetLastError(),
					   temp_buffer);

				p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
			}
			else
			{
				if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
							  p_http_request->pHttpClient,					  
							  GetLastError(),
							  temp_buffer);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
						   p_http_request->pHttpClient,
						   GetLastError(),
						   temp_buffer);					

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}

				p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
			}
		}

		free((void*)temp_buffer);
		free((void*)temp_buffer_2);
		return (ERROR_DEBUG_WRITE_NOT_OK);
	}	

	//create the file.
	p_request_file = fopen(temp_buffer_2,
						   "w");

	if(p_request_file == NULL)
	{
		SE_Printf(handle,
				  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. fopen() for file [%s] failed.",
				  p_http_request->pHttpClient,
				  temp_buffer_2);

		printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. fopen() for file [%s] failed.\n",
			   p_http_request->pHttpClient,
			   temp_buffer_2);

		if(p_http_request->pHttpClient->m_debug_semaphore_2 != NULL)
		{
			if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
			{
				SE_Printf(handle,
						  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
						  p_http_request->pHttpClient,
						  GetLastError(),
						  temp_buffer_2);

				printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
					   p_http_request->pHttpClient,
					   GetLastError(),
					   temp_buffer_2);

				p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
			}
			else
			{
				if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
							  p_http_request->pHttpClient,					  
							  GetLastError(),
							  temp_buffer_2);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
						   p_http_request->pHttpClient,
						   GetLastError(),
						   temp_buffer_2);					

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}

				p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
			}
		}

		free((void*)temp_buffer);
		free((void*)temp_buffer_2);
		return (ERROR_DEBUG_WRITE_NOT_OK);
	}	

	//write to file.	
	if(p_http_request->request == NULL)
	{	
		SE_Printf(handle,
				  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. HTTP request / response string is NULL.",
				  p_http_request->pHttpClient,
				  temp_buffer_2);

		printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. HTTP request / response string is NULL\n",
			   p_http_request->pHttpClient,
			   temp_buffer_2);

		if(p_http_request->pHttpClient->m_debug_semaphore_2 != NULL)
		{
			if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
			{
				SE_Printf(handle,
						  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
						  p_http_request->pHttpClient,
						  GetLastError(),
						  temp_buffer_2);

				printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
					   p_http_request->pHttpClient,
					   GetLastError(),
					   temp_buffer_2);

				p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
			}
			else
			{
				if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
							  p_http_request->pHttpClient,					  
							  GetLastError(),
							  temp_buffer_2);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
						   p_http_request->pHttpClient,
						   GetLastError(),
						   temp_buffer_2);					

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}

				p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
			}
		}

		free((void*)temp_buffer);
		free((void*)temp_buffer_2);
		return (ERROR_DEBUG_WRITE_NOT_OK);
	}

	if( (p_http_request->pHttpClient->proxyName != NULL) 
		&&
		(p_http_request->pHttpClient->proxyPort != NULL))
	{
		host = p_http_request->pHttpClient->proxyName;
		port = p_http_request->pHttpClient->proxyPort;
	}
	else
	{
		host = p_http_request->host;
		port = p_http_request->port;
	}

	if(p_http_request->m_use_ssl == 00000001)
	{
		secure_mode = "true";
	}
	else
	{
		secure_mode = "false";
	}
	
	if(is_response == TRUE)
	{
		if((fprintf(p_request_file,
				"<-- HTTP Response (Connection: %d, Transaction: %d) %d bytes. Server(%s:%s). Secure(%s) (HttpClient[0x%X] HttpRequest[0x%X])\n[",
				p_http_request->m_connection_number,
				p_http_request->m_transaction_number,
				(p_http_request->responseHeader->used+p_http_request->responseBody->used),
				host,
				port,
				secure_mode,
				p_http_request->pHttpClient,
				p_http_request)) < 0)
		{
			SE_Printf(handle,
					  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error writing HTTP request string to file.",
					  p_http_request->pHttpClient,
					  temp_buffer_2);

			printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error writing HTTP request string to file.\n",
				   p_http_request->pHttpClient,
				   temp_buffer_2);

			if(p_http_request->pHttpClient->m_debug_semaphore_2 != NULL)
			{
				if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
							  p_http_request->pHttpClient,
							  GetLastError(),
							  temp_buffer_2);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
						   p_http_request->pHttpClient,
						   GetLastError(),
						   temp_buffer_2);

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}
				else
				{
					if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
					{
						SE_Printf(handle,
								  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
								  p_http_request->pHttpClient,					  
								  GetLastError(),
								  temp_buffer_2);

						printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
							   p_http_request->pHttpClient,
							   GetLastError(),
							   temp_buffer_2);					

						p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
					}

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}
			}

			free((void*)temp_buffer);
			free((void*)temp_buffer_2);
			return (ERROR_DEBUG_WRITE_NOT_OK);
		}	
	}
	else
	{
		if((fprintf(p_request_file,
				"--> HTTP Request (Connection: %d, Transaction: %d) %d bytes. Server(%s:%s). Secure(%s) (HttpClient[0x%X] HttpRequest[0x%X])\n[",
				p_http_request->m_connection_number,
				p_http_request->m_transaction_number,
				p_http_request->request->used,
				host,
				port,
				secure_mode,
				p_http_request->pHttpClient,
				p_http_request)) < 0)
		{
			SE_Printf(handle,
					  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error writing HTTP request string to file.",
					  p_http_request->pHttpClient,
					  temp_buffer_2);

			printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error writing HTTP request string to file.\n",
				   p_http_request->pHttpClient,
				   temp_buffer_2);

			if(p_http_request->pHttpClient->m_debug_semaphore_2 != NULL)
			{
				if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
							  p_http_request->pHttpClient,
							  GetLastError(),
							  temp_buffer_2);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
						   p_http_request->pHttpClient,
						   GetLastError(),
						   temp_buffer_2);

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}
				else
				{
					if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
					{
						SE_Printf(handle,
								  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
								  p_http_request->pHttpClient,					  
								  GetLastError(),
								  temp_buffer_2);

						printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
							   p_http_request->pHttpClient,
							   GetLastError(),
							   temp_buffer_2);					

						p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
					}

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}
			}

			free((void*)temp_buffer);
			free((void*)temp_buffer_2);
			return (ERROR_DEBUG_WRITE_NOT_OK);
		}
	}

	if(fflush(p_request_file) == EOF)
	{
		SE_Printf(handle,
				  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error flushing stream to file.",
				  p_http_request->pHttpClient,
				  temp_buffer_2);

		printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error flushing stream to file.\n",
			   p_http_request->pHttpClient,
			   temp_buffer_2);

		if(p_http_request->pHttpClient->m_debug_semaphore_2 != NULL)
		{
			if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
			{
				SE_Printf(handle,
						  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
						  p_http_request->pHttpClient,
						  GetLastError(),
						  temp_buffer_2);

				printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
					   p_http_request->pHttpClient,
					   GetLastError(),
					   temp_buffer_2);

				p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
			}
			else
			{
				if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
							  p_http_request->pHttpClient,					  
							  GetLastError(),
							  temp_buffer_2);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
						   p_http_request->pHttpClient,
						   GetLastError(),
						   temp_buffer_2);					

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}

				p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
			}
		}

		free((void*)temp_buffer);
		free((void*)temp_buffer_2);
		return (ERROR_DEBUG_WRITE_NOT_OK);
	}

	if(is_response == TRUE)
	{
		for(a=0; a<p_http_request->responseHeader->used; ++a)
		{
			/////////
			/////////
			if( (( ((unsigned char)p_http_request->responseHeader->data[a]) < 32) 
				||
				( ((unsigned char)p_http_request->responseHeader->data[a]) > 126))
				&&
				( ((unsigned char)p_http_request->responseHeader->data[a]) != 10)				
				&&
				( ((unsigned char)p_http_request->responseHeader->data[a]) != 13)
			   )
			{
				//if((fprintf(p_request_file, "SCAPAXMLBAD[%u]", ((unsigned char)p_http_request->responseHeader->data[a]))) < 0)
				if((fprintf(p_request_file, "SCAPA[%u]", ((unsigned char)p_http_request->responseHeader->data[a]))) < 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error writing HTTP request string to file.",
							  p_http_request->pHttpClient,
							  temp_buffer_2);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error writing HTTP request string to file.\n",
						   p_http_request->pHttpClient,
						   temp_buffer_2);

					if(p_http_request->pHttpClient->m_debug_semaphore_2 != NULL)
					{
						if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
						{
							SE_Printf(handle,
									  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
									  p_http_request->pHttpClient,
									  GetLastError(),
									  temp_buffer_2);

							printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
								   p_http_request->pHttpClient,
								   GetLastError(),
								   temp_buffer_2);

							p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
						}
						else
						{
							if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
							{
								SE_Printf(handle,
										  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
										  p_http_request->pHttpClient,					  
										  GetLastError(),
										  temp_buffer_2);

								printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
									   p_http_request->pHttpClient,
									   GetLastError(),
									   temp_buffer_2);					

								p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
							}

							p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
						}
					}

					free((void*)temp_buffer);
					free((void*)temp_buffer_2);
					return (ERROR_DEBUG_WRITE_NOT_OK);
				}
			}
			else
			{
				if((fprintf(p_request_file, "%c", ((unsigned char)p_http_request->responseHeader->data[a]))) < 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error writing HTTP request string to file.",
							  p_http_request->pHttpClient,
							  temp_buffer_2);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error writing HTTP request string to file.\n",
						   p_http_request->pHttpClient,
						   temp_buffer_2);

					if(p_http_request->pHttpClient->m_debug_semaphore_2 != NULL)
					{
						if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
						{
							SE_Printf(handle,
									  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
									  p_http_request->pHttpClient,
									  GetLastError(),
									  temp_buffer_2);

							printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
								   p_http_request->pHttpClient,
								   GetLastError(),
								   temp_buffer_2);

							p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
						}
						else
						{
							if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
							{
								SE_Printf(handle,
										  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
										  p_http_request->pHttpClient,					  
										  GetLastError(),
										  temp_buffer_2);

								printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
									   p_http_request->pHttpClient,
									   GetLastError(),
									   temp_buffer_2);					

								p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
							}

							p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
						}
					}

					free((void*)temp_buffer);
					free((void*)temp_buffer_2);
					return (ERROR_DEBUG_WRITE_NOT_OK);
				}
			}
			/////////
			/////////
		}

		for(a=0; a<p_http_request->responseBody->used; ++a)
		{
			/////////
			/////////
			if( (( ((unsigned char)p_http_request->responseBody->data[a]) < 32) 
				||
				( ((unsigned char)p_http_request->responseBody->data[a]) > 126))
				&&
				( ((unsigned char)p_http_request->responseBody->data[a]) != 10)				
				&&
				( ((unsigned char)p_http_request->responseBody->data[a]) != 13)
			   )
			{
				//if((fprintf(p_request_file, "SCAPAXMLBAD[%u]", ((unsigned char)p_http_request->responseBody->data[a]))) < 0)
				if((fprintf(p_request_file, "SCAPA[%u]", ((unsigned char)p_http_request->responseBody->data[a]))) < 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error writing HTTP request string to file.",
							  p_http_request->pHttpClient,
							  temp_buffer_2);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error writing HTTP request string to file.\n",
						   p_http_request->pHttpClient,
						   temp_buffer_2);

					if(p_http_request->pHttpClient->m_debug_semaphore_2 != NULL)
					{
						if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
						{
							SE_Printf(handle,
									  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
									  p_http_request->pHttpClient,
									  GetLastError(),
									  temp_buffer_2);

							printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
								   p_http_request->pHttpClient,
								   GetLastError(),
								   temp_buffer_2);

							p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
						}
						else
						{
							if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
							{
								SE_Printf(handle,
										  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
										  p_http_request->pHttpClient,					  
										  GetLastError(),
										  temp_buffer_2);

								printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
									   p_http_request->pHttpClient,
									   GetLastError(),
									   temp_buffer_2);					

								p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
							}

							p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
						}
					}

					free((void*)temp_buffer);
					free((void*)temp_buffer_2);
					return (ERROR_DEBUG_WRITE_NOT_OK);
				}
			}
			else
			{
				if((fprintf(p_request_file, "%c", ((unsigned char)p_http_request->responseBody->data[a]))) < 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error writing HTTP request string to file.",
							  p_http_request->pHttpClient,
							  temp_buffer_2);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error writing HTTP request string to file.\n",
						   p_http_request->pHttpClient,
						   temp_buffer_2);

					if(p_http_request->pHttpClient->m_debug_semaphore_2 != NULL)
					{
						if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
						{
							SE_Printf(handle,
									  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
									  p_http_request->pHttpClient,
									  GetLastError(),
									  temp_buffer_2);

							printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
								   p_http_request->pHttpClient,
								   GetLastError(),
								   temp_buffer_2);

							p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
						}
						else
						{
							if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
							{
								SE_Printf(handle,
										  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
										  p_http_request->pHttpClient,					  
										  GetLastError(),
										  temp_buffer_2);

								printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
									   p_http_request->pHttpClient,
									   GetLastError(),
									   temp_buffer_2);					

								p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
							}

							p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
						}
					}

					free((void*)temp_buffer);
					free((void*)temp_buffer_2);
					return (ERROR_DEBUG_WRITE_NOT_OK);
				}
			}
			////////////
			////////////
		}

		if((fprintf(p_request_file, "%c", ']')) < 0)
		{
			SE_Printf(handle,
					  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error writing HTTP request string to file.",
					  p_http_request->pHttpClient,
					  temp_buffer_2);

			printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error writing HTTP request string to file.\n",
				   p_http_request->pHttpClient,
				   temp_buffer_2);

			if(p_http_request->pHttpClient->m_debug_semaphore_2 != NULL)
			{
				if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
							  p_http_request->pHttpClient,
							  GetLastError(),
							  temp_buffer_2);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
						   p_http_request->pHttpClient,
						   GetLastError(),
						   temp_buffer_2);

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}
				else
				{
					if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
					{
						SE_Printf(handle,
								  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
								  p_http_request->pHttpClient,					  
								  GetLastError(),
								  temp_buffer_2);

						printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
							   p_http_request->pHttpClient,
							   GetLastError(),
							   temp_buffer_2);					

						p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
					}

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}
			}

			free((void*)temp_buffer);
			free((void*)temp_buffer_2);
			return (ERROR_DEBUG_WRITE_NOT_OK);
		}		
	}
	else
	{
		for(a=0; a<p_http_request->request->used; ++a)
		{
			//////////////
			//////////////
			if( (( ((unsigned char)p_http_request->request->data[a]) < 32) 
				||
				( ((unsigned char)p_http_request->request->data[a]) > 126))
				&&
				( ((unsigned char)p_http_request->request->data[a]) != 10)				
				&&
				( ((unsigned char)p_http_request->request->data[a]) != 13)
			   )
			{
				//if((fprintf(p_request_file, "SCAPAXMLBAD[%u]", ((unsigned char)p_http_request->request->data[a]))) < 0)
				if((fprintf(p_request_file, "SCAPA[%u]", ((unsigned char)p_http_request->request->data[a]))) < 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error writing HTTP request string to file.",
							  p_http_request->pHttpClient,
							  temp_buffer_2);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error writing HTTP request string to file.\n",
						   p_http_request->pHttpClient,
						   temp_buffer_2);

					if(p_http_request->pHttpClient->m_debug_semaphore_2 != NULL)
					{
						if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
						{
							SE_Printf(handle,
									  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
									  p_http_request->pHttpClient,
									  GetLastError(),
									  temp_buffer_2);

							printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
								   p_http_request->pHttpClient,
								   GetLastError(),
								   temp_buffer_2);

							p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
						}
						else
						{
							if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
							{
								SE_Printf(handle,
										  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
										  p_http_request->pHttpClient,					  
										  GetLastError(),
										  temp_buffer_2);

								printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
									   p_http_request->pHttpClient,
									   GetLastError(),
									   temp_buffer_2);					

								p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
							}

							p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
						}
					}

					free((void*)temp_buffer);
					free((void*)temp_buffer_2);
					return (ERROR_DEBUG_WRITE_NOT_OK);
				}
			}
			else
			{
				if((fprintf(p_request_file, "%c", ((unsigned char)p_http_request->request->data[a]))) < 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error writing HTTP request string to file.",
							  p_http_request->pHttpClient,
							  temp_buffer_2);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error writing HTTP request string to file.\n",
						   p_http_request->pHttpClient,
						   temp_buffer_2);

					if(p_http_request->pHttpClient->m_debug_semaphore_2 != NULL)
					{
						if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
						{
							SE_Printf(handle,
									  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
									  p_http_request->pHttpClient,
									  GetLastError(),
									  temp_buffer_2);

							printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
								   p_http_request->pHttpClient,
								   GetLastError(),
								   temp_buffer_2);

							p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
						}
						else
						{
							if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
							{
								SE_Printf(handle,
										  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
										  p_http_request->pHttpClient,					  
										  GetLastError(),
										  temp_buffer_2);

								printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
									   p_http_request->pHttpClient,
									   GetLastError(),
									   temp_buffer_2);					

								p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
							}

							p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
						}
					}

					free((void*)temp_buffer);
					free((void*)temp_buffer_2);
					return (ERROR_DEBUG_WRITE_NOT_OK);
				}
			}
			//////////////
			//////////////
		}

		if((fprintf(p_request_file, "%c", ']')) < 0)
		{
			SE_Printf(handle,
					  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error writing HTTP request string to file.",
					  p_http_request->pHttpClient,
					  temp_buffer_2);

			printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error writing HTTP request string to file.\n",
				   p_http_request->pHttpClient,
				   temp_buffer_2);

			if(p_http_request->pHttpClient->m_debug_semaphore_2 != NULL)
			{
				if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
							  p_http_request->pHttpClient,
							  GetLastError(),
							  temp_buffer_2);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
						   p_http_request->pHttpClient,
						   GetLastError(),
						   temp_buffer_2);

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}
				else
				{
					if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
					{
						SE_Printf(handle,
								  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
								  p_http_request->pHttpClient,					  
								  GetLastError(),
								  temp_buffer_2);

						printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
							   p_http_request->pHttpClient,
							   GetLastError(),
							   temp_buffer_2);					

						p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
					}

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}
			}

			free((void*)temp_buffer);
			free((void*)temp_buffer_2);
			return (ERROR_DEBUG_WRITE_NOT_OK);
		}
	}

	if(fflush(p_request_file) == EOF)
	{
		SE_Printf(handle,
				  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error flushing stream to file.",
				  p_http_request->pHttpClient,
				  temp_buffer_2);

		printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error flushing stream to file.\n",
			   p_http_request->pHttpClient,
			   temp_buffer_2);

		if(p_http_request->pHttpClient->m_debug_semaphore_2 != NULL)
		{
			if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
			{
				SE_Printf(handle,
						  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
						  p_http_request->pHttpClient,
						  GetLastError(),
						  temp_buffer_2);

				printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
					   p_http_request->pHttpClient,
					   GetLastError(),
					   temp_buffer_2);

				p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
			}
			else
			{
				if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
							  p_http_request->pHttpClient,					  
							  GetLastError(),
							  temp_buffer_2);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
						   p_http_request->pHttpClient,
						   GetLastError(),
						   temp_buffer_2);					

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}

				p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
			}
		}

		free((void*)temp_buffer);
		free((void*)temp_buffer_2);
		return (ERROR_DEBUG_WRITE_NOT_OK);
	}

	//close the file.
	if(fclose(p_request_file) == EOF)
	{
		SE_Printf(handle,
				  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error closing file.",
				  p_http_request->pHttpClient,
				  temp_buffer_2);

		printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error creating debug file for HTTP request / response. Error closing file.\n",
			   p_http_request->pHttpClient,
			   temp_buffer_2);

		if(p_http_request->pHttpClient->m_debug_semaphore_2 != NULL)
		{
			if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
			{
				SE_Printf(handle,
						  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
						  p_http_request->pHttpClient,
						  GetLastError(),
						  temp_buffer_2);

				printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
					   p_http_request->pHttpClient,
					   GetLastError(),
					   temp_buffer_2);

				p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
			}
			else
			{
				if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
				{
					SE_Printf(handle,
							  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
							  p_http_request->pHttpClient,					  
							  GetLastError(),
							  temp_buffer_2);

					printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
						   p_http_request->pHttpClient,
						   GetLastError(),
						   temp_buffer_2);					

					p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
				}

				p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
			}
		}

		free((void*)temp_buffer);
		free((void*)temp_buffer_2);
		return (ERROR_DEBUG_WRITE_NOT_OK);
	}

	if(p_http_request->pHttpClient->m_debug_semaphore_2 != NULL)
	{
		if(ReleaseSemaphore(p_http_request->pHttpClient->m_debug_semaphore_2, 1, NULL) == 0)
		{	
			SE_Printf(handle,
					  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.",
					  p_http_request->pHttpClient,
					  GetLastError(),
					  temp_buffer_2);

			printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error releasing semaphore.\n",				
				   p_http_request->pHttpClient,
				   GetLastError(),
				   temp_buffer_2);

			p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
		}
		else
		{
			if(CloseHandle(p_http_request->pHttpClient->m_debug_semaphore_2) == 0)
			{
				SE_Printf(handle,
						  "writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.",
						  p_http_request->pHttpClient,					  
						  GetLastError(),
						  temp_buffer_2);

				printf("writeHTTPRequestToFile() / writeHTTPResponseToFile(): HttpClient[0x%X] Error [%d] creating debug file [%s] for HTTP request / response. Error closing semaphore.\n",				
					   p_http_request->pHttpClient,
					   GetLastError(),
					   temp_buffer_2);					

				p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
			}

			p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;
		}
	}

	p_http_request->pHttpClient->m_debug_semaphore_2 = NULL;

	free((void*)temp_buffer);
	free((void*)temp_buffer_2);
	return (DEBUG_WRITE_OK);
}

SE_INT httpWriteAllHTTPRequestsResponsesToFile(SE_HANDLE*		handle,
											   HttpClient*		p_http_client,
											   char*			file_uri)
{
	if(checkFileURI(handle, p_http_client, file_uri) != HTTP_DEBUG_FILE_URI_OK)
	{
		return (ERROR_HTTP_WRITE_ALL_HTTP_REQUESTS_RESPONSES_TO_FILE);
	}

	if(setRootDebugDirectory(handle, p_http_client, file_uri) != ROOT_DEBUG_DIRECTORY_SET_OK)
	{
		return (ERROR_HTTP_WRITE_ALL_HTTP_REQUESTS_RESPONSES_TO_FILE);
	}

	p_http_client->m_debug_request_to_file = TRUE;
	p_http_client->m_debug_response_to_file = TRUE;

	return (SUCCESS);
}

SE_INT httpWriteAllHTTPRequestsToFile(SE_HANDLE*		handle,
									  HttpClient*		p_http_client,
									  char*				file_uri)
{
	if(checkFileURI(handle, p_http_client, file_uri) != HTTP_DEBUG_FILE_URI_OK)
	{
		return (ERROR_HTTP_WRITE_ALL_HTTP_REQUESTS_TO_FILE);
	}

	if(setRootDebugDirectory(handle, p_http_client, file_uri) != ROOT_DEBUG_DIRECTORY_SET_OK)
	{
		return (ERROR_HTTP_WRITE_ALL_HTTP_REQUESTS_TO_FILE);
	}

	p_http_client->m_debug_request_to_file = TRUE;

	return (SUCCESS);
}

SE_INT httpWriteAllHTTPResponsesToFile(SE_HANDLE*		handle,
									   HttpClient*		p_http_client,
									   char*			file_uri)
{
	if(checkFileURI(handle, p_http_client, file_uri) != HTTP_DEBUG_FILE_URI_OK)
	{
		return (ERROR_HTTP_WRITE_ALL_HTTP_RESPONSES_TO_FILE);
	}

	if(setRootDebugDirectory(handle, p_http_client, file_uri) != ROOT_DEBUG_DIRECTORY_SET_OK)
	{
		return (ERROR_HTTP_WRITE_ALL_HTTP_RESPONSES_TO_FILE);
	}

	p_http_client->m_debug_response_to_file = TRUE;

	return (SUCCESS);
}

SE_INT setRootDebugDirectory(SE_HANDLE*			handle,
							 HttpClient*		p_http_client,
							 char*				file_uri)
{
	int			x = 1;	
	DWORD		wait_rtn = 0;
	int			temp_size = strlen(file_uri) + strlen("\\run__") + 8 + 10 + 1;
	char*		temp_buffer = (char*)malloc(temp_size * sizeof(char));

	if(temp_buffer == NULL)
	{
		char*		p_err_msg = "setRootDebugDirectory(): Error creating root debug directory.";

		printf(p_err_msg);
		printf("\n");

		SE_Printf(handle,"%s",
				  p_err_msg);										
		
		return (ERROR_ROOT_DEBUG_DIRECTORY_NOT_SET_OK);
	}

	memset(temp_buffer, '\0', temp_size);

	if(m_scapa_http_root_debug_directory != NULL)
	{
		free((void*)temp_buffer);
		return (ROOT_DEBUG_DIRECTORY_SET_OK);
	}

	p_http_client->m_debug_semaphore = CreateSemaphore(NULL,
													   1,
													   1,
													   "SCAPA_HTTP_CONNECTOR_ROOT_DEBUG_DIRECTORY_SEMAPHORE");

	if(p_http_client->m_debug_semaphore == NULL)
	{
		SE_Printf(handle,
				  "setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Failed to create semaphore.",				  
				  p_http_client,
				  GetLastError(),
				  file_uri);

		printf("setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Failed to create semaphore.\n",				
			   p_http_client,
			   GetLastError(),
			   file_uri);

		free((void*)temp_buffer);
		return (ERROR_ROOT_DEBUG_DIRECTORY_NOT_SET_OK);
	}

	wait_rtn = WaitForSingleObject(p_http_client->m_debug_semaphore,
								   INFINITE);
	
	switch(wait_rtn)
	{
		case(WAIT_ABANDONED):
			
			SE_Printf(handle,
					  "setRootDebugDirectory(): HttpClient[0x%X] Error creating root debug directory [%s]. Semaphore wait abandoned.",				  
					  p_http_client,					  
					  file_uri);

			printf("setRootDebugDirectory(): HttpClient[0x%X] Error creating root debug directory [%s]. Semaphore wait abandoned.\n",				
				   p_http_client,				   
				   file_uri);

			if(ReleaseSemaphore(p_http_client->m_debug_semaphore, 1, NULL) == 0)
			{
				SE_Printf(handle,
						  "setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error releasing semaphore.",
						  p_http_client,
						  GetLastError(),
						  file_uri);

				printf("setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error releasing semaphore.\n",				
					   p_http_client,
					   GetLastError(),
					   file_uri);

				p_http_client->m_debug_semaphore = NULL;
			}
			else
			{
				if(CloseHandle(p_http_client->m_debug_semaphore) == 0)
				{
					SE_Printf(handle,
							  "setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error closing semaphore.",
							  p_http_client,					  
							  GetLastError(),
							  file_uri);

					printf("setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error closing semaphore.\n",				
						   p_http_client,
						   GetLastError(),
						   file_uri);					

					p_http_client->m_debug_semaphore = NULL;
				}

				p_http_client->m_debug_semaphore = NULL;
			}

			free((void*)temp_buffer);
			return (ERROR_ROOT_DEBUG_DIRECTORY_NOT_SET_OK);

		case(WAIT_OBJECT_0):
			
			break;
		
		case(WAIT_TIMEOUT):
			
			SE_Printf(handle,
					  "setRootDebugDirectory(): HttpClient[0x%X] Error creating root debug directory [%s]. Semaphore wait time-out.",
					  p_http_client,					  
					  file_uri);

			printf("setRootDebugDirectory(): HttpClient[0x%X] Error creating root debug directory [%s]. Semaphore wait time-out.\n",				
				   p_http_client,				   
				   file_uri);

			if(ReleaseSemaphore(p_http_client->m_debug_semaphore, 1, NULL) == 0)
			{
				SE_Printf(handle,
						  "setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error releasing semaphore.",
						  p_http_client,
						  GetLastError(),
						  file_uri);

				printf("setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error releasing semaphore.\n",				
					   p_http_client,
					   GetLastError(),
					   file_uri);

				p_http_client->m_debug_semaphore = NULL;
			}
			else
			{
				if(CloseHandle(p_http_client->m_debug_semaphore) == 0)
				{
					SE_Printf(handle,
							  "setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error closing semaphore.",
							  p_http_client,					  
							  GetLastError(),
							  file_uri);

					printf("setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error closing semaphore.\n",				
						   p_http_client,
						   GetLastError(),
						   file_uri);					

					p_http_client->m_debug_semaphore = NULL;
				}

				p_http_client->m_debug_semaphore = NULL;
			}

			free((void*)temp_buffer);
			return (ERROR_ROOT_DEBUG_DIRECTORY_NOT_SET_OK);

		case(WAIT_FAILED):
			
			SE_Printf(handle,
					  "setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Semaphore wait failed.",				  
					  p_http_client,
					  GetLastError(),
					  file_uri);

			printf("setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Semaphore wait failed.\n",				
				   p_http_client,
				   GetLastError(),
				   file_uri);

			if(ReleaseSemaphore(p_http_client->m_debug_semaphore, 1, NULL) == 0)
			{
				SE_Printf(handle,
						  "setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error releasing semaphore.",
						  p_http_client,
						  GetLastError(),
						  file_uri);

				printf("setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error releasing semaphore.\n",				
					   p_http_client,
					   GetLastError(),
					   file_uri);

				p_http_client->m_debug_semaphore = NULL;
			}
			else
			{
				if(CloseHandle(p_http_client->m_debug_semaphore) == 0)
				{
					SE_Printf(handle,
							  "setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error closing semaphore.",
							  p_http_client,					  
							  GetLastError(),
							  file_uri);

					printf("setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error closing semaphore.\n",				
						   p_http_client,
						   GetLastError(),
						   file_uri);					

					p_http_client->m_debug_semaphore = NULL;
				}

				p_http_client->m_debug_semaphore = NULL;
			}

			free((void*)temp_buffer);
			return (ERROR_ROOT_DEBUG_DIRECTORY_NOT_SET_OK);

		default:
			SE_Printf(handle,
					  "setRootDebugDirectory(): HttpClient[0x%X] Error creating root debug directory [%s]. Unknown error.",
					  p_http_client,					  
					  file_uri);

			printf("setRootDebugDirectory(): HttpClient[0x%X] Error creating root debug directory [%s]. Unknown error.\n",				
				   p_http_client,				   
				   file_uri);

			if(ReleaseSemaphore(p_http_client->m_debug_semaphore, 1, NULL) == 0)
			{
				SE_Printf(handle,
						  "setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error releasing semaphore.",
						  p_http_client,
						  GetLastError(),
						  file_uri);

				printf("setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error releasing semaphore.\n",				
					   p_http_client,
					   GetLastError(),
					   file_uri);

				p_http_client->m_debug_semaphore = NULL;
			}
			else
			{
				if(CloseHandle(p_http_client->m_debug_semaphore) == 0)
				{
					SE_Printf(handle,
							  "setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error closing semaphore.",
							  p_http_client,					  
							  GetLastError(),
							  file_uri);

					printf("setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error closing semaphore.\n",				
						   p_http_client,
						   GetLastError(),
						   file_uri);					

					p_http_client->m_debug_semaphore = NULL;
				}

				p_http_client->m_debug_semaphore = NULL;
			}

			free((void*)temp_buffer);
			return (ERROR_ROOT_DEBUG_DIRECTORY_NOT_SET_OK);
	}

	if(m_scapa_http_root_debug_directory != NULL)
	{
		if(ReleaseSemaphore(p_http_client->m_debug_semaphore, 1, NULL) == 0)
		{
			SE_Printf(handle,
					  "setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error releasing semaphore.",
					  p_http_client,
					  GetLastError(),
					  file_uri);

			printf("setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error releasing semaphore.\n",				
				   p_http_client,
				   GetLastError(),
				   file_uri);

			p_http_client->m_debug_semaphore = NULL;

			free((void*)temp_buffer);
			return (ERROR_ROOT_DEBUG_DIRECTORY_NOT_SET_OK);
		}
		else
		{
			if(CloseHandle(p_http_client->m_debug_semaphore) == 0)
			{
				SE_Printf(handle,
						  "setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error closing semaphore.",
						  p_http_client,					  
						  GetLastError(),
						  file_uri);

				printf("setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error closing semaphore.\n",				
					   p_http_client,
					   GetLastError(),
					   file_uri);					

				p_http_client->m_debug_semaphore = NULL;

				free((void*)temp_buffer);
				return (ERROR_ROOT_DEBUG_DIRECTORY_NOT_SET_OK);
			}

			p_http_client->m_debug_semaphore = NULL;
		}

		free((void*)temp_buffer);
		return (ROOT_DEBUG_DIRECTORY_SET_OK);
	}

	//create the root directory.
	//generate a new root directory: e.g. "...../debug/replay/run_0xAAAABBBB_4"
	//then each virtual user will create a directory under this: e.g. "...../debug/replay/run_0xAAAABBBB_4/user_0xHTTP_CLIENT_1/....."

	do
	{
		if(sprintf(temp_buffer, "%s\\%s%X%s%d", file_uri, "run_", p_http_client->m_debug_semaphore, "_", x) == -1)
		{
			SE_Printf(handle,
					  "setRootDebugDirectory(): HttpClient[0x%X] Error creating root debug directory [%s]. sprintf() failed creating \"run_\" directory string.",
					  p_http_client,					  
					  file_uri);

			printf("setRootDebugDirectory(): HttpClient[0x%X] Error creating root debug directory [%s]. sprintf() failed creating \"run_\" directory string.\n",				
				   p_http_client,				   
				   file_uri);

			if(ReleaseSemaphore(p_http_client->m_debug_semaphore, 1, NULL) == 0)
			{
				SE_Printf(handle,
						  "setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error releasing semaphore.",
						  p_http_client,
						  GetLastError(),
						  file_uri);

				printf("setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error releasing semaphore.\n",				
					   p_http_client,
					   GetLastError(),
					   file_uri);

				p_http_client->m_debug_semaphore = NULL;
			}
			else
			{
				if(CloseHandle(p_http_client->m_debug_semaphore) == 0)
				{
					SE_Printf(handle,
							  "setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error closing semaphore.",
							  p_http_client,					  
							  GetLastError(),
							  file_uri);

					printf("setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error closing semaphore.\n",				
						   p_http_client,
						   GetLastError(),
						   file_uri);					

					p_http_client->m_debug_semaphore = NULL;
				}

				p_http_client->m_debug_semaphore = NULL;
			}

			free((void*)temp_buffer);
			return (ERROR_ROOT_DEBUG_DIRECTORY_NOT_SET_OK);
		}

		++x;
	}
	while(_access(temp_buffer, 00) == 0);	

	if(_mkdir(temp_buffer) != 0)
	{
		SE_Printf(handle,
				  "setRootDebugDirectory(): HttpClient[0x%X] Error creating root debug directory [%s]. _mkdir() failed.",
				  p_http_client,					  
				  temp_buffer);

		printf("setRootDebugDirectory(): HttpClient[0x%X] Error creating root debug directory [%s]. _mkdir() failed.\n",				
			   p_http_client,				   
			   temp_buffer);

		if(ReleaseSemaphore(p_http_client->m_debug_semaphore, 1, NULL) == 0)
		{
			SE_Printf(handle,
					  "setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error releasing semaphore.",
					  p_http_client,
					  GetLastError(),
					  temp_buffer);

			printf("setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error releasing semaphore.\n",				
				   p_http_client,
				   GetLastError(),
				   temp_buffer);

			p_http_client->m_debug_semaphore = NULL;
		}
		else
		{
			if(CloseHandle(p_http_client->m_debug_semaphore) == 0)
			{
				SE_Printf(handle,
						  "setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error closing semaphore.",
						  p_http_client,					  
						  GetLastError(),
						  temp_buffer);

				printf("setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error closing semaphore.\n",				
					   p_http_client,
					   GetLastError(),
					   temp_buffer);					

				p_http_client->m_debug_semaphore = NULL;
			}

			p_http_client->m_debug_semaphore = NULL;
		}

		free((void*)temp_buffer);
		return (ERROR_ROOT_DEBUG_DIRECTORY_NOT_SET_OK);
	}

	m_scapa_http_root_debug_directory = (char*)malloc((strlen(temp_buffer)+1) * sizeof(char));

	if(m_scapa_http_root_debug_directory == NULL)
	{
		SE_Printf(handle,
				  "setRootDebugDirectory(): HttpClient[0x%X] Error creating root debug directory [%s].",
				  p_http_client,					  
				  temp_buffer);

		printf("setRootDebugDirectory(): HttpClient[0x%X] Error creating root debug directory [%s].\n",				
			   p_http_client,				   
			   temp_buffer);

		free((void*)temp_buffer);
		return (ERROR_ROOT_DEBUG_DIRECTORY_NOT_SET_OK);
	}

	memset(m_scapa_http_root_debug_directory, '\0', (strlen(temp_buffer)+1));	

	if(sprintf(m_scapa_http_root_debug_directory, "%s\0", temp_buffer) == -1)
	{
		SE_Printf(handle,
				  "setRootDebugDirectory(): HttpClient[0x%X] Error creating root debug directory [%s]. sprintf() failed setting directory.",
				  p_http_client,					  
				  temp_buffer);

		printf("setRootDebugDirectory(): HttpClient[0x%X] Error creating root debug directory [%s]. sprintf() failed setting directory.\n",				
			   p_http_client,				   
			   temp_buffer);

		if(ReleaseSemaphore(p_http_client->m_debug_semaphore, 1, NULL) == 0)
		{
			SE_Printf(handle,
					  "setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error releasing semaphore.",
					  p_http_client,
					  GetLastError(),
					  temp_buffer);

			printf("setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error releasing semaphore.\n",				
				   p_http_client,
				   GetLastError(),
				   temp_buffer);

			p_http_client->m_debug_semaphore = NULL;
		}
		else
		{
			if(CloseHandle(p_http_client->m_debug_semaphore) == 0)
			{
				SE_Printf(handle,
						  "setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error closing semaphore.",
						  p_http_client,					  
						  GetLastError(),
						  temp_buffer);

				printf("setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error closing semaphore.\n",				
					   p_http_client,
					   GetLastError(),
					   temp_buffer);					

				p_http_client->m_debug_semaphore = NULL;
			}

			p_http_client->m_debug_semaphore = NULL;
		}

		free((void*)temp_buffer);
		return (ERROR_ROOT_DEBUG_DIRECTORY_NOT_SET_OK);
	}	

	if(ReleaseSemaphore(p_http_client->m_debug_semaphore, 1, NULL) == 0)
	{
		SE_Printf(handle,
				  "setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error releasing semaphore.",
				  p_http_client,					  
				  GetLastError(),
				  temp_buffer);

		printf("setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error releasing semaphore.\n",				
			   p_http_client,
			   GetLastError(),
			   temp_buffer);
		
		p_http_client->m_debug_semaphore = NULL;
	}
	else
	{
		if(CloseHandle(p_http_client->m_debug_semaphore) == 0)
		{
			SE_Printf(handle,
					  "setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error closing semaphore.",
					  p_http_client,					  
					  GetLastError(),
					  temp_buffer);

			printf("setRootDebugDirectory(): HttpClient[0x%X] Error [%d] creating root debug directory [%s]. Error closing semaphore.\n",				
				   p_http_client,
				   GetLastError(),
				   temp_buffer);

			p_http_client->m_debug_semaphore = NULL;			
		}

		p_http_client->m_debug_semaphore = NULL;
	}

	p_http_client->m_debug_semaphore = NULL;

	free((void*)temp_buffer);
	return (ROOT_DEBUG_DIRECTORY_SET_OK);
}

SE_INT checkFileURI(SE_HANDLE*		handle,
					HttpClient*		p_http_client,
					char*			file_uri)
{	
	if(file_uri == NULL)
	{
		SE_Printf(handle,
				  "checkFileURI(): HttpClient[0x%X] File URI is NULL.",
				  p_http_client);

		printf("checkFileURI(): HttpClient[0x%X] File URI is NULL.\n",
			   p_http_client);

		return (ERROR_CHECK_FILE_URI);
	}	

	if(_access(file_uri, 00) != 0)
	{
		SE_Printf(handle,
				  "checkFileURI(): HttpClient[0x%X] File URI doesn't exist [%s].",
				  p_http_client,
				  file_uri);

		printf("checkFileURI(): HttpClient[0x%X] File URI doesn't exist [%s].\n",
			   p_http_client,
			   file_uri);

		return (ERROR_HTTP_DEBUG_FILE_URI_DOES_NOT_EXISTS);
	}
	
	if(_access(file_uri, 02) != 0)
	{
		SE_Printf(handle,
				  "checkFileURI(): HttpClient[0x%X] File URI doesn't have write permission [%s].",
				  p_http_client,
				  file_uri);

		printf("checkFileURI(): HttpClient[0x%X] File URI doesn't have write permission [%s].\n",
			   p_http_client,
			   file_uri);

		return (ERROR_FILE_WRITE_ACCESS);
	}

	return (HTTP_DEBUG_FILE_URI_OK);
}

SE_INT httpGetResponseBody(SE_HANDLE*			handle,
						   HttpRequest*			p_http_request,
						   SE_STRING*			p_result_string)
{	
	int result_string_size = p_result_string->size - 2;
	int required_size = p_http_request->responseBody->used;

	if(required_size > result_string_size)
	{
		SE_Printf(handle,
				  "httpGetResponseBody(): HttpClient[0x%X]: Target string is too small. Target size [%d], HTTP response body size [%d].",
				  p_http_request->pHttpClient,
				  result_string_size,
				  (required_size+1));

		printf(handle,
			   "httpGetResponseBody(): HttpClient[0x%X]: Target string is too small. Target size [%d], HTTP response body size [%d].\n",
			   p_http_request->pHttpClient,
			   result_string_size,
			   (required_size+1));		

		return (ERROR_HTTP_GET_RESPONSE_BODY);
	}	

	memcpy(p_result_string->data,
		   p_http_request->responseBody->data,
		   required_size);
	p_result_string->data[required_size] = '\0';

	return (SUCCESS);
}

SE_INT httpGetWholeResponseBody(SE_HANDLE*			handle,
								HttpRequest*		p_http_request,
								SE_STRING*			p_result_string)
{	
	int result_string_size = p_result_string->size - 2;
	int required_size = p_http_request->responseBody->used + p_http_request->responseHeader->used;

	if(required_size > result_string_size)
	{
		SE_Printf(handle,
				  "httpGetWholeResponseBody(): HttpClient[0x%X]: Target string is too small. Target size [%d], HTTP response body size [%d].",
				  p_http_request->pHttpClient,
				  result_string_size,
				  (required_size+1));

		printf(handle,
			   "httpGetWholeResponseBody(): HttpClient[0x%X]: Target string is too small. Target size [%d], HTTP response body size [%d].\n",
			   p_http_request->pHttpClient,
			   result_string_size,
			   (required_size+1));		

		return (ERROR_HTTP_GET_RESPONSE_BODY);
	}

	memcpy(p_result_string->data,
		   p_http_request->responseHeader->data,
		   p_http_request->responseHeader->used);

	memcpy(&(p_result_string->data[p_http_request->responseHeader->used]),
		   p_http_request->responseBody->data,
		   p_http_request->responseBody->used);

	p_result_string->data[required_size] = '\0';

	return (SUCCESS);
}

SE_INT httpCleanup(SE_HANDLE* handle,
				   HttpClient* pHttpClient)
{
	EnterCriticalSection(&m_critical_section);

	if(pHttpClient->m_pp_redirects != NULL)
	{
		int j = 0;

		for(j=0; j<pHttpClient->m_redirects_count; j++)
		{
			if(pHttpClient->m_pp_redirects[j] != NULL)
			{
				free((void*)pHttpClient->m_pp_redirects[j]);			
				pHttpClient->m_pp_redirects[j] = NULL;
			}
			
			if(pHttpClient->m_pp_redirects_host[j] != NULL)
			{			
				free((void*)pHttpClient->m_pp_redirects_host[j]);			
				pHttpClient->m_pp_redirects_host[j] = NULL;
			}

			if(pHttpClient->m_pp_redirects_port[j] != NULL)
			{						
				free((void*)pHttpClient->m_pp_redirects_port[j]);
				pHttpClient->m_pp_redirects_port[j] = NULL;
			}
		}	

		free((void*)pHttpClient->m_pp_redirects);
		free((void*)pHttpClient->m_pp_redirects_host);
		free((void*)pHttpClient->m_pp_redirects_port);
		pHttpClient->m_pp_redirects = NULL;
		pHttpClient->m_pp_redirects_host = NULL;
		pHttpClient->m_pp_redirects_port = NULL;
		pHttpClient->m_redirects_capacity = 0;
		pHttpClient->m_redirects_count = 0;
	}

	LeaveCriticalSection(&m_critical_section);

	return SUCCESS;
}

SE_INT parseString(SE_HANDLE*		p_handle,
				   char*			p_search_me,
				   char*			p_start,
				   char*			p_finish,
				   int				occurrence,
				   SE_STRING*		p_result)
{
	SE_INT	rtn;
	int		temp_occurrence = occurrence;
	int		result_size_required = -1;
						
	rtn = parseResponse(p_handle, p_start, p_finish, (&temp_occurrence), p_result, p_search_me, &result_size_required);

	if(rtn == PARSE_STRING_NOT_FOUND)
	{				
		SE_Printf(p_handle, "%s", "parseString(): Unable to find string.");
		printf("parseString(): Unable to find string.\n");
		return (rtn);		
	}
	else if(rtn == PARSE_STRING_FOUND)
	{		
		rtn = SUCCESS;
		return (rtn);
	}
	else if(rtn == PARSE_STRING_RESULT_STRING_TOO_SMALL)
	{
		SE_Printf(p_handle, "parseString(): Result string too small. Size [%d], required [%d].",
				  (p_result->size-2),
				  result_size_required);
		printf("parseString(): Result string too small. Size [%d], required [%d].\n",
			   (p_result->size-2),
			   result_size_required);
		return (rtn);
	}
	else
	{		
		SE_Printf(p_handle, "%s", "parseString(): Error parsing string.");
		printf("parseString(): Error parsing string.\n");
		return (rtn);
	}

	return (rtn);
}

/**
 *	Each request stores a number of strings which are used to check for failure. If the
 *	response from the server contains one of these, failure will be returned from the 
 *	"httpRunRequest" functions. This function allows a particular string
 *	to be used to define failure for this request.
 *
 *	@param handle				The Scapa engine handle.
 *	@param pHttpRequest			Pointer to an HttpRequest.
 *	@param success				A string to be uses as a failure signifier.
 *	@return SUCCESS / ERROR_HTTP_ADD_FAILURE
 *								SUCCESS if no error occurred adding the failure string,
 *								ERROR_HTTP_SET_SUCCESS otherwise.
 */
SE_INT httpAddFailure(SE_HANDLE*		handle, 
					  HttpRequest*		pHttpRequest,
					  SE_STRING*		se_failure,
					  char*				failure)
{
	int			i;
	char**		temp;

	/////////
	BOOL t1 = pHttpRequest->decoded_bad_xml_chars;	
	unsigned char* t2 = pHttpRequest->decoded_content;	
	int t3 = pHttpRequest->total_content_string_size;

	BOOL boolie = FALSE;
	unsigned char* decoded = NULL;

	decodeBadXMLCharacters(handle,
						   failure,
						   se_failure,
						   pHttpRequest);

	pHttpRequest->decoded_bad_xml_chars_add_failure = pHttpRequest->decoded_bad_xml_chars;
	pHttpRequest->decoded_content_add_failure = pHttpRequest->decoded_content;
	
	boolie = pHttpRequest->decoded_bad_xml_chars;
	decoded = pHttpRequest->decoded_content;

	pHttpRequest->decoded_bad_xml_chars = t1;	
	pHttpRequest->decoded_content = t2;
	pHttpRequest->total_content_string_size = t3;
	/////////

	if(pHttpRequest->banking == BANKING_OFF)
	{
		SE_Printf( handle, "%s", "httpAddFailure - Attempted add a failure string with banking switched off");

		printf("httpAddFailure(): Attempted add a failure string with banking switched off\n");

		return (ERROR_HTTP_ADD_FAILURE);
	}//if.

	for(i=0; i<pHttpRequest->failures.size; i++)
	{
		if(pHttpRequest->failures.strings[i] == NULL)
		{
			if(boolie == TRUE)
			{
				pHttpRequest->failures.strings[i] = decoded;
			}
			else
			{
				pHttpRequest->failures.strings[i] = failure;
			}

			return (SUCCESS);
		}//if.

	}//for.
	
	//if we get here then we need to add some more memory to successes. We increase the
	//memory by DEFAULT_SUCCESS_FAILURE_SIZE.	
	temp = pHttpRequest->failures.strings;

	pHttpRequest->failures.strings = malloc(sizeof(char*) *(pHttpRequest->failures.size + DEFAULT_SUCCESS_FAILURE_SIZE));
	if(pHttpRequest->failures.strings == NULL)
	{
		pHttpRequest->failures.strings = temp;

		SE_Printf(handle, "%s", "httpAddFailure - Unable to increase memory allocation for failures" );

		printf("httpAddFailure(): Unable to increase memory allocation for failures\n");

		return (ERROR_HTTP_ADD_FAILURE);
	}//if.

	for(i=0; i<pHttpRequest->failures.size + DEFAULT_SUCCESS_FAILURE_SIZE; i++)
	{		
		//if within the original range, then copy the pointer straight over, otherwise
		//set the value to NULL.		
		if(i<pHttpRequest->failures.size - DEFAULT_SUCCESS_FAILURE_SIZE)
		{
			pHttpRequest->failures.strings[i] = temp[i];
		}
		else
		{
			pHttpRequest->failures.strings[i] = NULL;

		}//if/else.

	}//for.	
	
	if(boolie == TRUE)
	{
		//and finally remember to add the pointer.	
		pHttpRequest->failures.strings[pHttpRequest->failures.size] = decoded;
	}
	else
	{
		//and finally remember to add the pointer.	
		pHttpRequest->failures.strings[pHttpRequest->failures.size] = failure;
	}

	return (SUCCESS);
}//function.


/**
 * Adds cookie values to the given request.  
 *
 * @param		handle			The Scapa engine handle
 * @param		httpClient		Pointer to the HttpClient containing the cookie jar
 * @param		name			The name of the new cookie
 * @param		value			The value of the new cookie
 *
 * @return		SUCCESS, unless there is a memory allocation failure, in which case ERROR_HTTP_ADD_MANUAL_COOKIE
 */
SE_INT httpAddManualCookie(SE_HANDLE*		handle,
						   HttpRequest*		pHttpRequest,
						   char*			name,
						   char*			value)
{
	int i;

	for ( i=0; i<MANUAL_COOKIES_SIZE; i++ )
	{
		if(pHttpRequest->manualCookieHolders[i] == NULL)
		{			
			pHttpRequest->manualCookieHolders[i] = (ManualCookieHolder*)malloc(sizeof(ManualCookieHolder));						
			pHttpRequest->manualCookieHolders[i]->name = name;
			pHttpRequest->manualCookieHolders[i]->value = value;
			return (SUCCESS);
		}
		else
		{
			if( (pHttpRequest->manualCookieHolders[i]->name == NULL)
				&&
				(pHttpRequest->manualCookieHolders[i]->value == NULL))
			{
				pHttpRequest->manualCookieHolders[i]->name = name;
				pHttpRequest->manualCookieHolders[i]->value = value;
				return (SUCCESS);
			}
		}
	}

	SE_Printf(handle, "Only %d manually inserted cookies are allowed per HttpRequest", MANUAL_COOKIES_SIZE);
	printf("Only %d manually inserted cookies are allowed per HttpRequest\n", MANUAL_COOKIES_SIZE);
	return (FAILURE);
}

/**
 *	Each request stores a number of strings which are used to check for success. If the
 *	response from the server contains one of these, success will be returned from the 
 *	"httpRunRequest" functions. This function allows a particular string
 *	to be used to define success for this request.
 *
 *	@param handle				The Scapa engine handle.
 *	@param pHttpRequest			Pointer to an HttpRequest.
 *	@param success				A string to be uses as a success signifier.
 *	@return SUCCESS / ERROR_HTTP_ADD_SUCCESS
 *								SUCCESS if no error occurred adding the success string,
 *								ERROR_HTTP_ADD_SUCCESS otherwise.
 */
SE_INT httpAddSuccess(SE_HANDLE*		handle, 
					  HttpRequest*		pHttpRequest,
					  SE_STRING*		se_success,
					  char*				success)
{
	int			i;
	char**		temp;

	/////////
	BOOL t1 = pHttpRequest->decoded_bad_xml_chars;	
	unsigned char* t2 = pHttpRequest->decoded_content;	
	int t3 = pHttpRequest->total_content_string_size;

	BOOL boolie = FALSE;
	unsigned char* decoded = NULL;

	decodeBadXMLCharacters(handle,
						   success,
						   se_success,
						   pHttpRequest);
	
	pHttpRequest->decoded_bad_xml_chars_add_success = pHttpRequest->decoded_bad_xml_chars;
	pHttpRequest->decoded_content_add_success = pHttpRequest->decoded_content;

	boolie = pHttpRequest->decoded_bad_xml_chars;
	decoded = pHttpRequest->decoded_content;

	pHttpRequest->decoded_bad_xml_chars = t1;	
	pHttpRequest->decoded_content = t2;
	pHttpRequest->total_content_string_size = t3;
	/////////	

	if(pHttpRequest->banking == BANKING_OFF)
	{
		SE_Printf(handle, "%s", "httpAddSuccess - Attempted add a success string with banking switched off");

		printf("httpAddSuccess(): Attempted add a success string with banking switched off\n");

		return (ERROR_HTTP_ADD_SUCCESS);
	}//if.

	for(i=0; i<pHttpRequest->successes.size; i++)
	{
		if(pHttpRequest->successes.strings[i] == NULL)
		{
			if(boolie == TRUE)
			{
				pHttpRequest->successes.strings[i] = decoded;
			}
			else
			{
				pHttpRequest->successes.strings[i] = success;
			}

			return (SUCCESS);
		}//if.

	}//for.
	
	//if we get here then we need to add some more memory to successes. We increase the
	//memory by DEFAULT_SUCCESS_FAILURE_SIZE.	
	temp = pHttpRequest->successes.strings;

	pHttpRequest->successes.strings = malloc(sizeof(char*) *(pHttpRequest->successes.size + DEFAULT_SUCCESS_FAILURE_SIZE));
	if(pHttpRequest->successes.strings == NULL)
	{
		pHttpRequest->successes.strings = temp;

		SE_Printf( handle, "%s", "httpAddSuccess - Unable to increase memory allocation for successes" );

		printf("httpAddSuccess(): Unable to increase memory allocation for successes\n");

		return (ERROR_HTTP_ADD_SUCCESS);
	}//if.

	for(i=0; i<pHttpRequest->successes.size + DEFAULT_SUCCESS_FAILURE_SIZE; i++)
	{		
		//if within the original range, then copy the pointer straight over, otherwise
		//set the value to NULL.		
		if(i<pHttpRequest->successes.size - DEFAULT_SUCCESS_FAILURE_SIZE)
		{
			pHttpRequest->successes.strings[i] = temp[i];
		}
		else
		{
			pHttpRequest->successes.strings[i] = NULL;
		}//if/else.

	}//if.
	
	if(boolie == TRUE)
	{
		//and finally remember to add the pointer.
		pHttpRequest->successes.strings[pHttpRequest->successes.size] = decoded;
	}
	else
	{
		//and finally remember to add the pointer.
		pHttpRequest->successes.strings[pHttpRequest->successes.size] = success;
	}

	return (SUCCESS);

}//function.

SE_INT httpCloseKeepAliveSockets(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpClient* pHttpClient)
{
	SE_INT sts = ERROR_HTTP_CLOSE_KEEP_ALIVE_SOCKETS;

	if(pHttpClient != NULL)
	{
		if(closeKeepAliveSockets(handle, methodDesc, logData, pHttpClient))
			sts = SUCCESS;
		else
			Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Failed to close keep alive sockets");
	}
	else
		Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "HttpClient is NULL");

	return sts;
}

SE_INT httpCreateBrowser(SE_HANDLE*		handle,
						 HttpClient*	p_http_client,
						 HttpBrowser**	pp_http_browser)
{
	HttpBrowser*	p_http_browser;

	if(p_http_client == NULL)
	{
		SE_Printf(handle, "%s", "httpCreateBrowser: HttpClient is NULL");

		printf("httpCreateBrowser(): HttpClient is NULL\n");

		return (ERROR_HTTP_CREATE_BROWSER);
	}

	p_http_browser = getHttpBrowser(handle, p_http_client);
	if(p_http_browser == NULL)
	{
		SE_Printf(handle, "httpCreateBrowser: HttpClient[0x%X] Unable to get HttpBrowser", p_http_client);

		printf("httpCreateBrowser(): HttpClient[0x%X] Unable to get HttpBrowser\n", p_http_client);

		return (ERROR_HTTP_CREATE_BROWSER);
	}	

	p_http_browser->m_p_http_client = (struct HttpClient*)p_http_client;
	*pp_http_browser = p_http_browser;

	return (SUCCESS);
}

HttpBrowser* getHttpBrowser(SE_HANDLE*		handle,
							HttpClient*		p_http_client)
{
	HttpBrowser*	p_http_browser;

	if(p_http_client == NULL)
	{
		SE_Printf(handle, "%s", "getHttpBrowser: HttpClient is NULL");

		printf("getHttpBrowser(): HttpClient is NULL\n");

		return (NULL);
	}

	p_http_browser = getExistingHttpBrowser(handle,
										    p_http_client);

	if(p_http_browser == NULL)
	{
		p_http_browser = createHttpBrowser(handle);	

		if(p_http_browser == NULL)
		{
			SE_Printf(handle, "getHttpBrowser: HttpClient[0x%X] failed to create new browser", p_http_client);

			printf("getHttpBrowser(): HttpClient[0x%X] failed to create new browser\n", p_http_client);

			return (NULL);
		}

		addHttpBrowserToClient(handle,
							   p_http_browser,
							   p_http_client);
	}

	return (p_http_browser);
}

HttpBrowser* getExistingHttpBrowser(SE_HANDLE*		handle,
									HttpClient*		p_http_client)
{
	int				i;
	HttpBrowser*	p_http_browser;

	p_http_browser = NULL;

	if(p_http_client == NULL)
	{
		SE_Printf(handle, "%s", "getExistingHttpBrowser: HttpClient is NULL");

		printf("getExistingHttpBrowser(): HttpClient is NULL\n");

		return (NULL);
	}

	for(i=0; i<p_http_client->m_p_http_browser_sets->m_size; i++)
	{
		if(p_http_client->m_p_http_browser_sets->m_pp_http_browsers[i] == NULL)
		{		
			break;
		}
		
		if(p_http_client->m_p_http_browser_sets->m_pp_http_browsers[i]->m_used == 0)
		{			
			p_http_client->m_p_http_browser_sets->m_pp_http_browsers[i]->m_used = 1;
			return (p_http_client->m_p_http_browser_sets->m_pp_http_browsers[i]);
		}
	}

	return (NULL);
}

SE_INT addHttpBrowserToClient(SE_HANDLE*		handle,
							  HttpBrowser*		p_http_browser,
							  HttpClient*		p_http_client)
{
	int	i; 	
	HttpBrowser** new_http_browsers;

	if(p_http_client == NULL)
	{
		SE_Printf(handle, "%s", "addHttpBrowserToClient: HttpClient is NULL");

		printf("addHttpBrowserToClient(): HttpClient is NULL\n");

		return (ERROR_HTTP_ADD_BROWSER_TO_CLIENT);
	}

	if(p_http_browser == NULL)
	{
		SE_Printf(handle, "addHttpBrowserToClient: HttpClient[0x%X] HttpBrowser is NULL", p_http_client);

		printf("addHttpBrowserToClient(): HttpClient[0x%X] HttpBrowser is NULL\n", p_http_client);

		return (ERROR_HTTP_ADD_BROWSER_TO_CLIENT);
	}

	for(i=0; i<p_http_client->m_p_http_browser_sets->m_size; i++)
	{
		if(p_http_client->m_p_http_browser_sets->m_pp_http_browsers[i] == NULL)
		{
			p_http_client->m_p_http_browser_sets->m_pp_http_browsers[i] = p_http_browser;
			return (SUCCESS);
		}
	}		

	new_http_browsers = malloc(((DEFAULT_HTTP_BROWSER_SIZE+p_http_client->m_p_http_browser_sets->m_size) * sizeof(HttpBrowser*)));
	
	if(new_http_browsers == NULL)
	{
		SE_Printf(handle, "addHttpBrowserToClient: HttpClient[0x%X] memory allocation failure for new browser", p_http_client);

		printf("addHttpBrowserToClient(): HttpClient[0x%X] memory allocation failure for new browser\n", p_http_client);

		return (FAILURE);
	}

	for(i=0; i<(p_http_client->m_p_http_browser_sets->m_size + DEFAULT_HTTP_BROWSER_SIZE); i++)
	{
		if(i<p_http_client->m_p_http_browser_sets->m_size)
		{
			new_http_browsers[i] = p_http_client->m_p_http_browser_sets->m_pp_http_browsers[i];
		}
		else
		{
			new_http_browsers[i] = NULL;
		}
	}
	
	free((void*)p_http_client->m_p_http_browser_sets->m_pp_http_browsers);
	p_http_client->m_p_http_browser_sets->m_pp_http_browsers = new_http_browsers;

	p_http_client->m_p_http_browser_sets->m_pp_http_browsers[p_http_client->m_p_http_browser_sets->m_size] = p_http_browser;
	p_http_client->m_p_http_browser_sets->m_size += DEFAULT_HTTP_BROWSER_SIZE;

	return (SUCCESS);
}

HttpBrowser* createHttpBrowser(SE_HANDLE* handle)
{
	int a;
	HttpBrowser* p_http_browser;

	p_http_browser = NULL;
	p_http_browser = (HttpBrowser*)malloc(sizeof(HttpBrowser));	

	if(p_http_browser == NULL)
	{
		SE_Printf(handle, "%s", "createHttpBrowser: HttpBrowser create is NULL");

		printf("createHttpBrowser(): HttpBrowser create is NULL\n");

		return (NULL);
	}		

	p_http_browser->m_used = 1;
		
	p_http_browser->m_pp_http_requests = (HttpRequest**)malloc(DEFAULT_HTTP_BROWSER_SIZE * sizeof(HttpRequest*));	
	if(p_http_browser->m_pp_http_requests == NULL)
	{		
		return (NULL);
	}

	p_http_browser->m_size = DEFAULT_HTTP_BROWSER_SIZE;
		
	for(a=0; a<DEFAULT_HTTP_BROWSER_SIZE; a++)
	{
		p_http_browser->m_pp_http_requests[a] = NULL;
	}				

	return (p_http_browser);
}

SE_INT httpRunBrowser(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpBrowser* p_http_browser, int max_num_of_threads)
{
	int a = 0;
	int b = 0;
	int c = 0;
	int d = 0;	
	int h = 0;
	int i = 0;
	int j = 0;
	int k = 0;
	int l = 0;
	int mini_count = 0;
	int event_code = 0;	
	int active_threads = 0;
	int rtn = SUCCESS;
	HANDLE* handles;
	HANDLE* mini_handles;
	DWORD code;
	DWORD mini_code;
	HttpRequest**	pp_http_requests;

	if(p_http_browser == NULL)
	{
		SE_Printf(handle, "%s", "httpRunBrowser: HttpBrowser is NULL");

		printf("httpRunBrowser(): HttpBrowser is NULL\n");

		return (ERROR_HTTP_RUN_BROWSER);
	}
	
	if(!(max_num_of_threads > 0))
	{
		SE_Printf(handle, "%s", "httpRunBrowser: Number of threads must be > 0. Using default 50");

		printf("httpRunBrowser(): Number of threads must be > 0. Using default 50\n");

		max_num_of_threads = 50;		
	}	
	
	if(p_http_browser->m_size > 0)
	{
		for(b=0; b<p_http_browser->m_size; ++b)
		{
			if(p_http_browser->m_pp_http_requests[b] == NULL)
			{				
				break;
			}
		}

		if(b == 0)
		{
			SE_Printf(handle, "%s", "httpRunBrowser: HttpBrowser contains zero HttpRequests");

			printf("httpRunBrowser(): HttpBrowser contains zero HttpRequests\n");

			return (ERROR_HTTP_RUN_BROWSER);
		}

		handles = (HANDLE*)malloc((sizeof(HANDLE) * b));
		mini_handles = (HANDLE*)malloc((sizeof(HANDLE) * (max_num_of_threads+1)));

		if(handles == NULL)
		{
			SE_Printf(handle, "httpRunBrowser: HttpClient[0x%X] HttpBrowser[0x%X] failed to create handles (Error Code[%d])", p_http_browser->m_p_http_client, p_http_browser, GetLastError());

			printf("httpRunBrowser(): HttpClient[0x%X] HttpBrowser[0x%X] failed to create handles (Error Code[%d])\n", p_http_browser->m_p_http_client, p_http_browser, GetLastError());

			return (ERROR_HTTP_RUN_BROWSER);
		}

		for(c=0; c<b; ++c)
		{					
			handles[c] = CreateEvent(NULL,
									 TRUE,
									 FALSE,
									 NULL);

			if(handles[c] == NULL)
			{
				free((void*)handles);
				free((void*)mini_handles);

				SE_Printf(handle, "httpRunBrowser: HttpClient[0x%X] HttpBrowser[0x%X] failed to create browser thread (Error Code[%d])", p_http_browser->m_p_http_client, p_http_browser, GetLastError());

				printf("httpRunBrowser(): HttpClient[0x%X] HttpBrowser[0x%X] failed to create browser thread (Error Code[%d])\n", p_http_browser->m_p_http_client, p_http_browser, GetLastError());

				return (ERROR_HTTP_RUN_BROWSER);
			}
		}
	}
	else
	{
		SE_Printf(handle, "%s", "httpRunBrowser: HttpBrowser contains zero HttpRequests");

		printf("httpRunBrowser(): HttpBrowser contains zero HttpRequests\n");

		return (ERROR_HTTP_RUN_BROWSER);
	}

	if(b == 0)
	{
		SE_Printf(handle, "%s", "httpRunBrowser: HttpBrowser contains zero HttpRequests");

		printf("httpRunBrowser(): HttpBrowser contains zero HttpRequests\n");

		return (ERROR_HTTP_RUN_BROWSER);
	}

	pp_http_requests = (HttpRequest**)malloc(b * sizeof(HttpRequest*));	

	if(pp_http_requests == NULL)
	{
		SE_Printf(handle, "%s", "httpRunBrowser: Unable to create HttpRequest list for HttpBrowser");

		printf("httpRunBrowser(): Unable to create HttpRequest list for HttpBrowser\n");

		return (ERROR_HTTP_RUN_BROWSER);
	}

	for(h=0; h<b; ++h)
	{
		pp_http_requests[h] = p_http_browser->m_pp_http_requests[h];
	}

	for(a=0; a<b; ++a)
	{		
		if(p_http_browser->m_pp_http_requests[a] != NULL)
		{			
			for(j=0; j<b; ++j)
			{
				//check if this request been run already.

				if(pp_http_requests[j] != NULL)
				{
					if(p_http_browser->m_pp_http_requests[a] == pp_http_requests[j])
					{
						//no it hasn't.	run it.											

						i = httpRunRequest(handle, methodDesc, logData,
										   p_http_browser->m_pp_http_requests[a]->m_use_ssl,
										   p_http_browser->m_pp_http_requests[a]);												

						event_code = SetEvent(handles[a]);

						mini_count = 0;
						mini_handles[mini_count] = handles[a];
						mini_count = 1;

						if(event_code == 0)
						{
							free((void*)handles);
							free((void*)mini_handles);
							free((void*)pp_http_requests);							

							SE_Printf(handle, "httpRunBrowser: HttpClient[0x%X] HttpRequest[0x%X]: SetEvent() failed (error code[%d]) (line [%d])", p_http_browser->m_pp_http_requests[a]->pHttpClient, p_http_browser->m_pp_http_requests[a], GetLastError());

							printf("httpRunBrowser(): HttpClient[0x%X] HttpRequest[0x%X]: SetEvent() failed (error code[%d]) (line [%d])\n", p_http_browser->m_pp_http_requests[a]->pHttpClient, p_http_browser->m_pp_http_requests[a], GetLastError());

							return (ERROR_HTTP_RUN_BROWSER);
						}

						//"NULL" this from the list to indicate that it had been run.

						pp_http_requests[j] = NULL;

						if(p_http_browser->m_pp_http_requests[a]->m_run_ok == HTTP_RUN_GOOD)
						{
							//look for the request resources in the remaining requests and
							//start in a new thread if found in the response.

							for(k=0; k<b; ++k)
							{
								if(pp_http_requests[k] != NULL)
								{
									char* temp_str;
									temp_str = strstr(p_http_browser->m_pp_http_requests[a]->responseBody->data, 
													  pp_http_requests[k]->resource);

									if(temp_str == NULL)
									{
										//if the resource of the first request is in the resource
										//of the second request, chop it off and look again.																				

										char* temp_str2 = strstr(pp_http_requests[k]->resource, 
																 p_http_browser->m_pp_http_requests[a]->resource);

										if(temp_str2 != NULL)
										{
											int	res1 = strlen(p_http_browser->m_pp_http_requests[a]->resource);
											int	res2 = strlen(pp_http_requests[k]->resource);

											if((res1 > 0) && (res1 < res2))
											{
												temp_str2 += res1;

												if(strlen(temp_str2) > 0)
												{
													temp_str = strstr(p_http_browser->m_pp_http_requests[a]->responseBody->data,
																	  temp_str2);
													
													//if "temp_str" isn't "NULL" then the second request resource is in the
													//response of the first request.
												}
											}
										}
									}									

									if(temp_str == NULL)
									{
										//look, after adding or removing the host part of a
										//request resource (absolute or relative URL)
										//from the second request.

										char* temp_str3 = strstr(pp_http_requests[k]->resource, 
																 pp_http_requests[k]->host);

										if(temp_str3 != NULL)
										{
											//host found in the resource. drop it.

											int host_len = strlen(pp_http_requests[k]->host);

											temp_str3 += host_len;

											if(strlen(temp_str3) > 0)
											{
												if(temp_str3[0] == ':')
												{
													unsigned int port_len = strlen(pp_http_requests[k]->port);
													++port_len;

													if(strlen(temp_str3) > port_len)
													{
														temp_str3 += port_len;
													}
												}												

												if(strlen(temp_str3) > 0)
												{
													temp_str3 += 1;

													if(strlen(temp_str3) > 0)
													{
														temp_str = strstr(p_http_browser->m_pp_http_requests[a]->responseBody->data,
																		  temp_str3);

														//if "temp_str" isn't "NULL" then the second request resource is in the
														//response of the first request.
													}
												}
											}
										}
										else
										{
											//host not found in resource. add it.
											
											unsigned int temp_size = 0;

											if(pp_http_requests[k]->m_use_ssl == 00000001)
											{
												temp_size = strlen("https://");
											}
											else
											{
												temp_size = strlen("http://");
											}

											temp_size += strlen(pp_http_requests[k]->host);
											temp_size += strlen(":");
											temp_size += strlen(pp_http_requests[k]->port);
											temp_size += strlen(pp_http_requests[k]->resource);
											temp_size += 1;

											if(temp_size > 0)
											{
												char* temp_buffer = (char*)malloc(temp_size * sizeof(char));
												memset(temp_buffer,
													   '\0',
													   temp_size);

												if(pp_http_requests[k]->m_use_ssl == 00000001)
												{
													strcat(temp_buffer, "https://");
												}
												else
												{
													strcat(temp_buffer, "http://");
												}

												strcat(temp_buffer, pp_http_requests[k]->host);
												strcat(temp_buffer, ":");
												strcat(temp_buffer, pp_http_requests[k]->port);										
												strcat(temp_buffer, pp_http_requests[k]->resource);

												temp_str = strstr(p_http_browser->m_pp_http_requests[a]->responseBody->data,
																  temp_buffer);

												//if "temp_str" isn't "NULL" then the second request resource is in the
												//response of the first request.

												free((void*)temp_buffer);
											}											
										}
									}

									if(temp_str == NULL)
									{
										//look for the resource without any "/" (e.g. "banner.html" instead of "/banner.html")
										//from the second request.
										
										char* temp_str4 = pp_http_requests[k]->resource;

										while(strstr(temp_str4, "/") != NULL)
										{
											temp_str4 = strstr(temp_str4, 
															   "/");

											if(!(strlen(temp_str4) > 0))
											{
												break;
											}

											temp_str4 += 1;
										}

										if(strlen(temp_str4) > 0)
										{
											temp_str = strstr(p_http_browser->m_pp_http_requests[a]->responseBody->data,
															  temp_str4);

											//if "temp_str" isn't "NULL" then the second request resource is in the
											//response of the first request.
										}
									}

									if(temp_str != NULL)
									{
										//found this resource in the response data.
										//start this request in a new thread.																				

										pp_http_requests[k]->m_engine = handle;
										pp_http_requests[k]->m_handle = handles[k];
										pp_http_requests[k]->m_thread_num = k;			
										
										_beginthread(go_thread_crazy,
													 0,
													 ((void*)pp_http_requests[k]));						

										++active_threads;
										
										//"NULL" this from the list to indicate that it had been run.

										pp_http_requests[k] = NULL;

										mini_handles[mini_count] = handles[k];
										++mini_count;

										if(active_threads == max_num_of_threads)
										{												
											//this is OK as need to wait for all the requests to have been
											//started in a new thread to complete.

											mini_code = WaitForMultipleObjects(mini_count,
																			   mini_handles,
																			   TRUE,								  
																			   INFINITE);

											if(mini_code == WAIT_FAILED)
											{
												if(GetLastError() != ERROR_INVALID_PARAMETER)
												{
													free((void*)handles);
													free((void*)mini_handles);
													free((void*)pp_http_requests);

													if(	(p_http_browser->m_p_http_client->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS)
														||
														(p_http_browser->m_p_http_client->m_http_error_reporting_level == HTTP_ERROR_LEVEL_3))
													{
														SE_Printf(handle, "httpRunBrowser: HttpClient[0x%X] HttpBrowser[0x%X] browser threads WAIT_FAILED in mini loop (Error Code[%d])", p_http_browser->m_p_http_client, p_http_browser, GetLastError());

														printf("httpRunBrowser(): HttpClient[0x%X] HttpBrowser[0x%X] browser threads WAIT_FAILED in mini loop (Error Code[%d])\n", p_http_browser->m_p_http_client, p_http_browser, GetLastError());
													}

													return (ERROR_HTTP_RUN_BROWSER);
												}
											}
											else if(mini_code == WAIT_TIMEOUT)
											{
												if(GetLastError() != ERROR_INVALID_PARAMETER)
												{
													free((void*)handles);
													free((void*)mini_handles);
													free((void*)pp_http_requests);

													if(	(p_http_browser->m_p_http_client->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS)
														||
														(p_http_browser->m_p_http_client->m_http_error_reporting_level == HTTP_ERROR_LEVEL_3))
													{
														SE_Printf(handle, "httpRunBrowser: HttpClient[0x%X] HttpBrowser[0x%X] browser threads WAIT_TIMEOUT in mini loop (Error Code[%d])", p_http_browser->m_p_http_client, p_http_browser, GetLastError());

														printf("httpRunBrowser(): HttpClient[0x%X] HttpBrowser[0x%X] browser threads WAIT_TIMEOUT in mini loop (Error Code[%d])\n", p_http_browser->m_p_http_client, p_http_browser, GetLastError());
													}

													return (ERROR_HTTP_RUN_BROWSER);
												}
											}	
											else if(mini_code == WAIT_ABANDONED_0)
											{
												if(GetLastError() != ERROR_INVALID_PARAMETER)
												{
													free((void*)handles);
													free((void*)mini_handles);
													free((void*)pp_http_requests);

													if(	(p_http_browser->m_p_http_client->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS)
														||
														(p_http_browser->m_p_http_client->m_http_error_reporting_level == HTTP_ERROR_LEVEL_3))
													{
														SE_Printf(handle, "httpRunBrowser: HttpClient[0x%X] HttpBrowser[0x%X] browser threads WAIT_ABANDONED_0 in mini loop (Error Code[%d])", p_http_browser->m_p_http_client, p_http_browser, GetLastError());

														printf("httpRunBrowser(): HttpClient[0x%X] HttpBrowser[0x%X] browser threads WAIT_ABANDONED_0 in mini loop (Error Code[%d])\n", p_http_browser->m_p_http_client, p_http_browser, GetLastError());
													}

													return (ERROR_HTTP_RUN_BROWSER);
												}
											}
											else if(mini_code == WAIT_OBJECT_0)
											{
											}
											else
											{
											}			

											active_threads = 0;
											mini_count = 0;
										}
									}
								}
							}							
						}
						else
						{
							break;
						}											
					}
				}				
			}			
		}
		else
		{
			break;
		}		
	}		

	//this is OK as need to wait for all the requests to have been run.

	code = WaitForMultipleObjects(b,
								  handles,
								  TRUE,								  
								  INFINITE);

	if(code == WAIT_FAILED)
	{
		if(GetLastError() != ERROR_INVALID_PARAMETER)
		{
			free((void*)handles);
			free((void*)mini_handles);
			free((void*)pp_http_requests);

			if(	(p_http_browser->m_p_http_client->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS)
				||
				(p_http_browser->m_p_http_client->m_http_error_reporting_level == HTTP_ERROR_LEVEL_3))
			{
				SE_Printf(handle, "httpRunBrowser: HttpClient[0x%X] HttpBrowser[0x%X] browser threads WAIT_FAILED (Error Code[%d])", p_http_browser->m_p_http_client, p_http_browser, GetLastError());

				printf("httpRunBrowser(): HttpClient[0x%X] HttpBrowser[0x%X] browser threads WAIT_FAILED (Error Code[%d])\n", p_http_browser->m_p_http_client, p_http_browser, GetLastError());
			}

			return (ERROR_HTTP_RUN_BROWSER);
		}
	}
	else if(code == WAIT_TIMEOUT)
	{
		if(GetLastError() != ERROR_INVALID_PARAMETER)
		{
			free((void*)handles);
			free((void*)mini_handles);
			free((void*)pp_http_requests);
			
			if(	(p_http_browser->m_p_http_client->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS)
				||
				(p_http_browser->m_p_http_client->m_http_error_reporting_level == HTTP_ERROR_LEVEL_3))
			{
				SE_Printf(handle, "httpRunBrowser: HttpClient[0x%X] HttpBrowser[0x%X] browser threads WAIT_TIMEOUT (Error Code[%d])", p_http_browser->m_p_http_client, p_http_browser, GetLastError());

				printf("httpRunBrowser(): HttpClient[0x%X] HttpBrowser[0x%X] browser threads WAIT_TIMEOUT (Error Code[%d])\n", p_http_browser->m_p_http_client, p_http_browser, GetLastError());
			}

			return (ERROR_HTTP_RUN_BROWSER);
		}
	}	
	else if(code == WAIT_ABANDONED_0)
	{
		if(GetLastError() != ERROR_INVALID_PARAMETER)
		{
			free((void*)handles);
			free((void*)mini_handles);
			free((void*)pp_http_requests);

			if(	(p_http_browser->m_p_http_client->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS)
				||
				(p_http_browser->m_p_http_client->m_http_error_reporting_level == HTTP_ERROR_LEVEL_3))
			{
				SE_Printf(handle, "httpRunBrowser: HttpClient[0x%X] HttpBrowser[0x%X] browser threads WAIT_ABANDONED_0 (Error Code[%d])", p_http_browser->m_p_http_client, p_http_browser, GetLastError());

				printf("httpRunBrowser(): HttpClient[0x%X] HttpBrowser[0x%X] browser threads WAIT_ABANDONED_0 (Error Code[%d])\n", p_http_browser->m_p_http_client, p_http_browser, GetLastError());
			}

			return (ERROR_HTTP_RUN_BROWSER);
		}
	}
	else if(code == WAIT_OBJECT_0)
	{
	}
	else
	{
	}

	for(d=0; d<b; ++d)
	{
		if(p_http_browser->m_pp_http_requests[d]->m_run_ok != HTTP_RUN_GOOD)
		{	
			if(	(p_http_browser->m_p_http_client->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS)
				||
				(p_http_browser->m_p_http_client->m_http_error_reporting_level == HTTP_ERROR_LEVEL_3))
			{
				SE_Printf(handle, "httpRunBrowser: HttpClient[0x%X] HttpRequest[0x%X] browser thread [%d] failed", p_http_browser->m_p_http_client, p_http_browser->m_pp_http_requests[d], d);			

				printf("httpRunBrowser(): HttpClient[0x%X] HttpRequest[0x%X] browser thread [%d] failed\n", p_http_browser->m_p_http_client, p_http_browser->m_pp_http_requests[d], d);
			}

			rtn = ERROR_HTTP_RUN_BROWSER;
		}
	}

	for(l=0; l<b; ++l)
	{	
		if(CloseHandle(handles[l]) == 0)
		{
			if(	(p_http_browser->m_p_http_client->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS)
				||
				(p_http_browser->m_p_http_client->m_http_error_reporting_level == HTTP_ERROR_LEVEL_3))
			{
				SE_Printf(handle,
						  "httpRunBrowser(): HttpClient[0x%X]: Error doing CloseHandle() [%d]: error_code=[%d]",
						  p_http_browser->m_p_http_client,
						  l,
						  GetLastError());

				printf("httpRunBrowser(): HttpClient[0x%X]: Error doing CloseHandle() [%d]: error_code=[%d]\n",
					   p_http_browser->m_p_http_client,
					   l,
					   GetLastError());
			}
		}
	}

	free((void*)handles);
	free((void*)mini_handles);
	free((void*)pp_http_requests);

	return (rtn);
}

void go_thread_crazy(void* args)
{
	HttpRequest* p_http_request;		
	int a;
	int code;	

	LogData myLogData;

	p_http_request = (HttpRequest*)args;		

	SE_Identifier(p_http_request->m_engine, &myLogData.user);
	myLogData.client = p_http_request->pHttpClient;

	a = httpRunRequest(	p_http_request->m_engine,
						"go_thread_crazy",
						myLogData,
						p_http_request->m_use_ssl,
						p_http_request);

	if(a != SUCCESS)
	{
		if(	(p_http_request->pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS)
			||
			(p_http_request->pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_3))
		{
			SE_Printf(p_http_request->m_engine, "httpRunBrowser: HttpClient[0x%X] HttpRequest[0x%X] (in thread [%d]): httpRunRequest() failed (error code(%d))", p_http_request->pHttpClient, p_http_request, p_http_request->m_thread_num, a);

			printf("httpRunBrowser(): HttpClient[0x%X] HttpRequest[0x%X] (in thread [%d]): httpRunRequest() failed (error code(%d))\n", p_http_request->pHttpClient, p_http_request, p_http_request->m_thread_num, a);
		}
	}		

	code = SetEvent(p_http_request->m_handle);

	if(code == 0)
	{
		if(	(p_http_request->pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS)
			||
			(p_http_request->pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_3))
		{
			SE_Printf(p_http_request->m_engine, "httpRunBrowser: HttpClient[0x%X] HttpRequest[0x%X] (in thread [%d]): SetEvent() failed (error code[%d])", p_http_request->pHttpClient, p_http_request, p_http_request->m_thread_num, GetLastError());

			printf("httpRunBrowser(): HttpClient[0x%X] HttpRequest[0x%X] (in thread [%d]): SetEvent() failed (error code[%d])\n", p_http_request->pHttpClient, p_http_request, p_http_request->m_thread_num, GetLastError());
		}
	}	
	
	p_http_request->m_engine = NULL;

	_endthread();
}

SE_INT httpDestroyBrowser(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpBrowser** pp_http_browser)
{
	int a;
	int b;

	if((*pp_http_browser) == NULL)
	{
		SE_Printf(handle, "%s", "httpDestroyBrowser: HttpBrowser is NULL");

		printf("httpDestroyBrowser(): HttpBrowser is NULL\n");

		return (ERROR_HTTP_DESTROY_BROWSER);
	}

	for(a=0; a<(*pp_http_browser)->m_size; ++a)
	{
		if((*pp_http_browser)->m_pp_http_requests[a] != NULL)
		{
			b = httpDestroyRequest(handle, methodDesc, logData,
								   &((*pp_http_browser)->m_pp_http_requests[a]));
			if(b != SUCCESS)
			{
				SE_Printf(handle, "httpDestroyBrowser: HttpClient[0x%X] HttpBrowser[0x%X] error in httpDestroyRequest()", (*pp_http_browser)->m_p_http_client, (*pp_http_browser));

				printf("httpDestroyBrowser(): HttpClient[0x%X] HttpBrowser[0x%X] error in httpDestroyRequest()\n", (*pp_http_browser)->m_p_http_client, (*pp_http_browser));

				return (ERROR_HTTP_DESTROY_BROWSER);
			}
			else
			{
				(*pp_http_browser)->m_pp_http_requests[a] = NULL;
			}
		}
		else
		{
			break;
		}
	}

	(*pp_http_browser)->m_used = 0;

	return (SUCCESS);
}

SE_INT httpAddRequestToBrowser(SE_HANDLE*		handle,
							   HttpBrowser*		p_http_browser,
							   HttpRequest*		p_http_request,
							   char				use_ssl)
{	
	int	i;	
	HttpRequest** new_http_requests;

	p_http_request->m_use_ssl = use_ssl;

	for(i=0; i<p_http_browser->m_size; i++)
	{
		if(p_http_browser->m_pp_http_requests[i] == NULL)
		{
			p_http_browser->m_pp_http_requests[i] = p_http_request;
			return (SUCCESS);
		}
	}		

	new_http_requests = malloc(((DEFAULT_HTTP_BROWSER_SIZE+p_http_browser->m_size) * sizeof(HttpRequest*)));

	if(new_http_requests == NULL)
	{
		SE_Printf(handle, "httpAddRequestToBrowser: HttpClient[0x%X] HttpBrowser[0x%X] memory allocation failure for new browser request", p_http_request->pHttpClient, p_http_browser);

		printf("httpAddRequestToBrowser(): HttpClient[0x%X] HttpBrowser[0x%X] memory allocation failure for new browser request\n", p_http_request->pHttpClient, p_http_browser);

		return (FAILURE);
	}

	for(i=0; i<(p_http_browser->m_size + DEFAULT_HTTP_BROWSER_SIZE); i++)
	{
		if(i<p_http_browser->m_size)
		{
			new_http_requests[i] = p_http_browser->m_pp_http_requests[i];
		}
		else
		{
			new_http_requests[i] = NULL;
		}
	}	

	free((void*)p_http_browser->m_pp_http_requests);
	p_http_browser->m_pp_http_requests = new_http_requests;
	p_http_browser->m_pp_http_requests[p_http_browser->m_size] = p_http_request;
	p_http_browser->m_size += DEFAULT_HTTP_BROWSER_SIZE;

	return (SUCCESS);
}

SE_INT httpEmptyBrowser(SE_HANDLE*		handle,
						HttpBrowser*	p_http_browser)
{
	int a;

	if(p_http_browser == NULL)
	{
		SE_Printf(handle, "%s", "httpEmptyBrowser: HttpBrowser is NULL");

		printf("httpEmptyBrowser(): HttpBrowser is NULL\n");

		return (ERROR_HTTP_EMPTY_BROWSER);
	}

	for(a=0; a<p_http_browser->m_size; ++a)
	{
		if(p_http_browser->m_pp_http_requests[a] != NULL)
		{
			p_http_browser->m_pp_http_requests[a] = NULL;
		}
		else
		{
			break;
		}
	}	

	return (SUCCESS);
}

/**
 * Allocates the memory for an HttpClient object, and initialises fields appropriately.
 *
 *	@param	handle									A pointer to a Scapa Engine Handle (SE_HANDLE).
 *	@param	ppHttpClient							A pointer to the pointer to the HttpClient to be allocated.
 *	@return	SUCCESS/ERROR_HTTP_CREATE_CLIENT		0 for success, anything else is failure.
 */
SE_INT httpCreateClient(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient** ppHttpClient)

{
	HttpClient*		pHttpClient;

	pHttpClient = createHttpClient(handle, methodDesc, logData);
	if(pHttpClient == NULL)
	{
		return (ERROR_HTTP_CREATE_CLIENT);
	}
	else
	{
		*ppHttpClient = pHttpClient;
		(pHttpClient->m_used_count)++;
		pHttpClient->m_debug_semaphore = NULL;
		pHttpClient->m_debug_semaphore_2 = NULL;

	}//if/else.

	return (SUCCESS);

}//function.


SE_INT httpCreateRequest(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* pHttpClient, char* host, char* port, char* method, char* resource, char* fixedCookies, char* headers, char* content, SE_STRING* content_se_string, char* version, HttpRequest** ppHttpRequest)
{
	SE_INT sts = ERROR_HTTP_CREATE_REQUEST;
	HttpRequest*	pHttpRequest;

	if((pHttpRequest = getHttpRequest(handle, pHttpClient)) != NULL)
	{
		pHttpRequest->pHttpClient = (struct HttpClient*)pHttpClient;
		
		pHttpRequest->host = host;
		pHttpRequest->port = port;
		pHttpRequest->method = method;
		
		pHttpRequest->pseudoApiDesc = (char *)realloc(pHttpRequest->pseudoApiDesc, sizeof(char) * (strlen(methodDesc) + 1));
		sprintf(pHttpRequest->pseudoApiDesc, "%s\0", methodDesc);

		pHttpRequest->resource = resource;
		pHttpRequest->fixedCookies = fixedCookies;
		pHttpRequest->extraHeaders = headers;
		pHttpRequest->content = content;
		pHttpRequest->content_se_string = content_se_string;
		pHttpRequest->version = version;
		pHttpRequest->banking = pHttpClient->banking;
		*ppHttpRequest = pHttpRequest;		

		sts = SUCCESS;
	}
	else
		Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "httpCreateRequest() failed.");

	return sts;
}

SE_INT decodeBadXMLCharacters(SE_HANDLE*	handle,
							  char*			data,
							  SE_STRING*	data_se_string,
							  HttpRequest*	p_http_request)
{
	char* temp_start;	
	char* cursor = data;
	char* old_data = data;	
	int length = -1;
	int size = -1;
	int size2 = -1;
	int index = -1;	
	int a = 0;
	int b = 0;
	int temp_1 = 0;
	int temp_2 = 0;
	char* temp_chars_1;
	unsigned char decoded_char = 'X';
	int final_size = 0;

	if(data == NULL)
	{
		return (SUCCESS);
	}	

	//if(strstr(cursor,"SCAPAXMLBAD[") != NULL)
	if(strstr(cursor,"SCAPA[") != NULL)
	{
		p_http_request->decoded_bad_xml_chars = TRUE;
		length = strlen(data);
		size = (length*(sizeof(unsigned char)))+1;
		size2 = (50*(sizeof(char)))+1;
		p_http_request->decoded_content = (unsigned char*)malloc(size);
		temp_chars_1 = (char*)malloc(size2);

		if( (p_http_request->decoded_content == NULL)
			|| 
			(temp_chars_1 == NULL))
		{
			return (FAILURE);
		}

		memset(p_http_request->decoded_content,
			   '\0',
			   size);

		memset(temp_chars_1,
			   '\0',
			   size2);
	}
	else
	{
		return (SUCCESS);
	}

	for(;;)
	{
		temp_start = strstr(cursor,
							"SCAPA[");

		if(temp_start == NULL)
		{
			for(;b<length;++b, ++a)
			{
				p_http_request->decoded_content[a] = (unsigned char)data[b];
				++final_size;				
			}

			break;
		}
						
		cursor = temp_start;
		++cursor;
		index = strlen(temp_start);
		index = length-index;		

		for(; b<index; ++a,++b)
		{
			p_http_request->decoded_content[a] = (unsigned char)data[b];
			++final_size;			
		}		

		do
		{
			if(data[b] == '[')
			{
				temp_1 = b+1;
				temp_2 = 0;

				while(data[temp_1] != ']')
				{
					if(temp_2 == 5)
					{
						temp_2++;
					}

					temp_chars_1[temp_2] = data[temp_1];
					++temp_1;
					++temp_2;
				}
			}

			++b;			
		}
		while(data[b-1] != ']');

		if( (strlen(temp_chars_1) < 1)
			||
			(temp_2 == 6))
		{
			continue;
		}

		temp_1 = atoi(temp_chars_1);			
		decoded_char = (unsigned char)temp_1;

		memset(temp_chars_1,
			   '\0',
			   size2);

		p_http_request->decoded_content[a] = decoded_char;
		++a;
		++final_size;
	}
	
	p_http_request->total_content_string_size = final_size + 1;		

	/*p_http_request->decoded_content[final_size] = (unsigned char)'*';
	p_http_request->decoded_content[final_size+1] = (unsigned char)'*';
	p_http_request->decoded_content[final_size+2] = (unsigned char)'*';
	p_http_request->decoded_content[final_size+3] = (unsigned char)'S';
	p_http_request->decoded_content[final_size+4] = (unsigned char)'C';
	p_http_request->decoded_content[final_size+5] = (unsigned char)'A';
	p_http_request->decoded_content[final_size+6] = (unsigned char)'P';
	p_http_request->decoded_content[final_size+7] = (unsigned char)'A';
	p_http_request->decoded_content[final_size+8] = (unsigned char)'*';
	p_http_request->decoded_content[final_size+9] = (unsigned char)'*';
	p_http_request->decoded_content[final_size+10] = (unsigned char)'*';*/
	
	free((void*)temp_chars_1);

	return (SUCCESS);
}

/**
 *	Finalises the HttpClient object.
 *
 *	@param handle			A pointer to a Scapa Engine Handle (SE_HANDLE).
 *	@param pHttpClient		A pointer to the HttpClient to be freed.
 *	@return	SUCCESS			Should always return SUCCESS.
 */
SE_INT httpDestroyClient(SE_HANDLE*		handle,
						 HttpClient*	pHttpClient)
{
	int	i;
	signed int j = 0;

	//1
	free((void*)pHttpClient->connectionHolders);

	//2
	for(i=0; i<pHttpClient->m_p_http_browser_sets->m_size; ++i)
	{
		if(pHttpClient->m_p_http_browser_sets->m_pp_http_browsers[i] != NULL)
		{			
			free((void*)pHttpClient->m_p_http_browser_sets->m_pp_http_browsers[i]);
		}
		else
		{
			break;
		}
	}

	free((void*)pHttpClient->m_p_http_browser_sets->m_pp_http_browsers);

	//3
	free((void*)pHttpClient->m_p_http_browser_sets);

	//4.
	for(i=0; i<pHttpClient->requestSet->size; i++)
	{
		if(pHttpClient->requestSet->requests[i] != NULL)
		{
			destroyRequest( handle,
							pHttpClient->requestSet->requests[i]);
		}
	}
	
	free((void*)pHttpClient->requestSet->requests);

	//5
	free((void*)pHttpClient->requestSet);	

	//6
	for(i=0; i<pHttpClient->cookieJar.size; i++)
	{
		if(pHttpClient->cookieJar.cookies[i] != NULL)
		{
			destroyCookie(pHttpClient->cookieJar.cookies[i]);
		}
	}

	free((void*)pHttpClient->cookieJar.cookies);

	/*
	free(pHttpClient->lastResponse.body);
	pHttpClient->lastResponse.body = NULL;

	free(pHttpClient->lastResponse.headers);
	pHttpClient->lastResponse.headers = NULL;

	pHttpClient->lastResponseHeadersSize = 0;
	pHttpClient->lastResponseBodySize = 0;
	*/

	free(pHttpClient->lastRequestDescription);
	pHttpClient->lastRequestDescription = NULL;

	free(pHttpClient->logFile);
	pHttpClient->logFile = NULL;

	pHttpClient->m_debug_semaphore = NULL;
	pHttpClient->m_debug_semaphore_2 = NULL;

	pHttpClient->clientIPAddress = 0;
	pHttpClient->m_client_ip_address = NULL;

	if(pHttpClient->m_pp_redirects != NULL)
	{
		for(j=0; j<pHttpClient->m_redirects_count; j++)
		{
			if(pHttpClient->m_pp_redirects[j] != NULL)
			{
				free((void*)pHttpClient->m_pp_redirects[j]);			
				pHttpClient->m_pp_redirects[j] = NULL;
			}
			
			if(pHttpClient->m_pp_redirects_host[j] != NULL)
			{			
				free((void*)pHttpClient->m_pp_redirects_host[j]);			
				pHttpClient->m_pp_redirects_host[j] = NULL;
			}

			if(pHttpClient->m_pp_redirects_port[j] != NULL)
			{						
				free((void*)pHttpClient->m_pp_redirects_port[j]);
				pHttpClient->m_pp_redirects_port[j] = NULL;
			}
		}	

		free((void*)pHttpClient->m_pp_redirects);
		free((void*)pHttpClient->m_pp_redirects_host);
		free((void*)pHttpClient->m_pp_redirects_port);
		pHttpClient->m_pp_redirects = NULL;
		pHttpClient->m_pp_redirects_host = NULL;
		pHttpClient->m_pp_redirects_port = NULL;
		pHttpClient->m_redirects_capacity = 0;
		pHttpClient->m_redirects_count = 0;
	}

	/*if(pHttpClient->m_pp_js_dynamic_urls != NULL)
	{
		for(j=0; j<pHttpClient->m_js_dynamic_urls_count; j++)
		{
			if(pHttpClient->m_pp_js_dynamic_urls[j] != NULL)
			{
				free((void*)pHttpClient->m_pp_js_dynamic_urls[j]);
				pHttpClient->m_pp_js_dynamic_urls[j] = NULL;
			}		
		}

		free((void*)pHttpClient->m_pp_js_dynamic_urls);
		free((void*)pHttpClient->m_p_js_dynamic_urls_sizes);
		pHttpClient->m_pp_js_dynamic_urls = NULL;
		pHttpClient->m_js_dynamic_urls_count = 0;
		pHttpClient->m_js_dynamic_urls_capacity = 0;
	}*/

	//7
	free((void*)pHttpClient);

	return (SUCCESS);

}//function.


/**
 *	From an XML point of view, this function frees an HttpRequest, meaning that it can no longer
 *	be accessed.  Because we use request caching, this function does not actually free (in the
 *	"malloc" sense of the word the request, but rather marks the request as ready to be reused
 *	in any future httpCreateRequest call.  The function which actually destroys an HttpRequest
 *	is "destroyRequest", which is only called from "httpDestroyClient".
 *
 *	@see destroyRequest
 *	@see httpDestroyClient
 *
 *	@param handle			The Scapa engine handle.
 *	@param ppHttpRequest	Pointer to a pointer to an Http Request.  
 *	@return	SUCCESS			Always SUCCESS.
 */
SE_INT httpDestroyRequest(SE_HANDLE* handle, char * methodDesc, LogData logData, HttpRequest** ppHttpRequest)
{
	HttpRequest *	pHttpRequest;

	pHttpRequest = *ppHttpRequest;

	if(pHttpRequest->decoded_bad_xml_chars == TRUE)
	{
		if(pHttpRequest->decoded_content != NULL)
		{
			free((void*)pHttpRequest->decoded_content);		
		}
	}

	if(pHttpRequest->decoded_bad_xml_chars_add_success == TRUE)
	{
		if(pHttpRequest->decoded_content_add_success != NULL)
		{
			free((void*)pHttpRequest->decoded_content_add_success);		
		}
	}

	if(pHttpRequest->decoded_bad_xml_chars_add_failure == TRUE)
	{
		if(pHttpRequest->decoded_content_add_failure != NULL)
		{
			free((void*)pHttpRequest->decoded_content_add_failure);		
		}
	}

	pHttpRequest->decoded_content = NULL;
	pHttpRequest->decoded_content_add_success = NULL;
	pHttpRequest->decoded_content_add_failure = NULL;

	if (pHttpRequest->pseudoApiDesc)
		free(pHttpRequest->pseudoApiDesc);
	pHttpRequest->pseudoApiDesc = NULL;

	//if the client/request was set to bank the response then
	//clear the response now.
	//if the client/request wasn't set to bank the responses then
	//this will already have been called as part of "httpRunRequest".
	if(pHttpRequest->banking == BANKING_ON)
	{
		//remove whatever is currently stored in the HttpRequest request, response header, and response body fields.
		clearBuffers(pHttpRequest);
	}//if.

	clearManualCookies(pHttpRequest);

	if(pHttpRequest->m_using_redirect == TRUE)
	{
		free((void*)pHttpRequest->resource);
		free((void*)pHttpRequest->host);
		free((void*)pHttpRequest->port);
		pHttpRequest->m_using_redirect = FALSE;
	}

	/*if(pHttpRequest->m_using_js_redirect == TRUE)
	{
		free((void*)pHttpRequest->resource);
		pHttpRequest->m_using_js_redirect = FALSE;
	}*/

	pHttpRequest->m_run_ok = HTTP_RUN_NOT_USED;

	pHttpRequest->used = 0;
	
	pHttpRequest->pHttpClient = NULL;

	*ppHttpRequest =  NULL;

	return (SUCCESS);

}//function.


/**
 * Empties the HttpClient's cookie jar
 *
 * @param	handle			The Scapa engine handle
 * @param	pHttpClient		Pointer to the HttpClient
 *
 * @return	SUCCESS
 */
SE_INT			httpEmptyCookieJar( SE_HANDLE *		handle,
								    HttpClient *	pHttpClient )
{
	Cookie ** ppCookie;
	int i;

	ppCookie =	( pHttpClient->cookieJar.cookies );
	for ( i=0; i<pHttpClient->cookieJar.size; i++ )
	{
		if ( ppCookie[ i ] != NULL )
		{
			destroyCookie( *ppCookie );
			ppCookie[ i ] = NULL;
		}
	}

	return SUCCESS;
}

/**
 *	Parses a response in to an Http request to see if it contained a string delimited by
 *	the start and finish strings.  If it does, it copies that string into the result
 *	parameter, unless the memory allocated for the SE_STRING is insufficient to hold the
 *	resulting string, in which case no action will be taken and an error message returned.
 *
 *	EXAMPLE
 *
 *	If start = "AND table.value =" and finish = "\r\n", this function will search for any
 *	string in the response.  If it finds "...AND table.value ='fred'\r\n", then the value
 *	'fred' will be placed in the result SE_STRING, if this is big enough to take those 6 
 *	chars plus one for the '\0'. The occurrence refers to the number of times the given 
 *	string must have appeared in the response before it is taken as being the correct one.
 *	So, if occurrence = 2, then the first two times the start delimiter appears will be
 *	ignored, and the third used as the start delimiter.  A ERROR_HTTP_PARSE_RESPONSE will
 *	result if there are less than three occurrences of the start delimiter.
 *
 *	@param handle			The Scapa engine handle.
 *	@param start			The start delimiter.
 *	@param finish			The finish delimiter.
 *	@param occurrence		The nth appearance of the start delimiter.
 *	@param result			The place where the result will be stored.
 *	@result rtn				SUCCESS if checked for ok, 
 *							ERROR_HTTP_PARSE_RESPONSE: 
 *								if no result is found (this is taken to be malign),
 *								if the string between the delimiters is too big,
 *								if the httpRequest has banking switched off.
 */
SE_INT httpParseResponse(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpRequest* pHttpRequest, char* start, char* finish, int occurrence, SE_STRING* resultString, BOOL is_oracle_forms_mode)
{
	SE_INT	rtn;
	int		temp_occurrence = occurrence;
	int		result_size_required = -1;

	if(pHttpRequest->m_run_ok != HTTP_RUN_GOOD)
	{
		Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Attempted to search HttpRequest's response that is not good.");
		return (ERROR_HTTP_PARSE_RESPONSE);
	}

	if(pHttpRequest->banking == BANKING_OFF)
	{
		Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Attempted to search HttpRequest's response with banking switched off.");
		return (ERROR_HTTP_PARSE_RESPONSE);
	}
	else
	{	
		if(is_oracle_forms_mode == TRUE)
		{
			//oracle forms mode.

			if(strstr((resultString->data), m_EMPTY_SCAPA_STRING) == NULL)
			{
				//the string "__EMPTY_SCAPA_STRING__" was not found in the result string.
				//this means that it has already been set.
				return (SUCCESS);
			}
		}

		//check the headers in the response first.
		rtn = parseResponse(handle, start, finish, (&temp_occurrence), resultString, (pHttpRequest->responseHeader->data), &result_size_required);

		if (rtn == PARSE_STRING_NOT_FOUND)
		{
			//check the body of the response.
			rtn = parseResponse(handle, start, finish, (&temp_occurrence), resultString, (pHttpRequest->responseBody->data), &result_size_required);

			if(rtn == PARSE_STRING_FOUND)
			{
				rtn = SUCCESS;
				return (rtn);
			}			
			else if(rtn == PARSE_STRING_NOT_FOUND)
			{
				Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Unable to find string in response. Criteria:[Start:\"%s\", Finish:\"%s\", Skip:%d]", start, finish, temp_occurrence);
				return (rtn);

			}
			else if(rtn == PARSE_STRING_RESULT_STRING_TOO_SMALL)
			{
				Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Unable to get string from response. Criteria:[Start:\"%s\", Finish:\"%s\", Skip:%d] - Result string too small. Size:%d, Required:%d.", start, finish, temp_occurrence, resultString->size-2, result_size_required);
				return (rtn);
			}
			else
			{
				Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Unrecognised return code (%d) from parseResponse() function. Contact Scapa Technologies.", rtn);
				return (rtn);

			}
		}
		else if(rtn == PARSE_STRING_FOUND)
		{
			rtn = SUCCESS;
			return (rtn);
		}
		else if(rtn == PARSE_STRING_RESULT_STRING_TOO_SMALL)
		{
			Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Unable to get string from response. Criteria:[Start:\"%s\", Finish:\"%s\", Skip:%d] - Result string too small. Size:%d, Required:%d.", start, finish, temp_occurrence, resultString->size-2, result_size_required);
			return (rtn);
		}
		else
		{
			Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Unrecognised return code (%d) from parseResponse() function. Contact Scapa Technologies.", rtn);
			return (rtn);
		}
	}
	return (rtn);
}

SE_INT httpParseLastResponse(SE_HANDLE*	handle, char *methodDesc, LogData logData, HttpClient* client, char* start, char* finish, int occurrence, SE_STRING* result)
{
	SE_INT	rtn;
	int		skip = occurrence;
	int		size = -1;

	if (client->lastRequest)
	{
		if ((rtn = parseResponse(handle, start, finish, &skip, result, client->lastRequest->responseHeader->data, &size)) == PARSE_STRING_NOT_FOUND)
			rtn = parseResponse(handle, start, finish, &skip, result, client->lastRequest->responseBody->data, &size);

		switch(rtn)
		{
			case PARSE_STRING_FOUND:

				rtn = SUCCESS;
				break;

			case PARSE_STRING_RESULT_STRING_TOO_SMALL:
				Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Unable to get string from last response. Criteria:[Start:\"%s\", Finish:\"%s\", Skip:%d] - Result string too small. Size:%d, Required:%d.", start, finish, occurrence, result->size-2, size);
				break;

			case PARSE_STRING_NOT_FOUND:

				Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Unable to find string in last response. Criteria:[Start:\"%s\", Finish:\"%s\", Skip:%d]", start, finish, occurrence);
				break;

			default:
				Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Unrecognised return code (%d) from parseResponse() function. Contact Scapa Technologies.", rtn);
		}
	}
	else
		Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Last response has not been set.");

	return rtn;
}

SE_INT httpGetLastResponse(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpClient* client, BOOL includeHeaders, SE_STRING* result)
{
	SE_INT	rtn			= FAILURE;

	if (client->lastRequest)
	{
		if (client->lastRequest->m_run_ok)
		{
			if (client->lastRequest->responseBody && (!includeHeaders || client->lastRequest->responseHeader))
			{
				int	capacity	= result->size - 2;
				int	headersSize = includeHeaders ? strlen(client->lastRequest->responseHeader->data) : 0;
				int	bodySize	= strlen(client->lastRequest->responseBody->data);
				int	required	= bodySize + headersSize + 1;

				if (required <= capacity)
				{
					if (includeHeaders)
					{
						memcpy(result->data, client->lastRequest->responseHeader->data, headersSize);
						memcpy(result->data + headersSize, client->lastRequest->responseBody->data, bodySize);
					}
					else
						memcpy(result->data, client->lastRequest->responseBody->data, bodySize);

					result->data[required] = '\0';

					rtn = SUCCESS;
				}
				else
					Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Unable to get last response as string (Include Headers = %s) - Result string too small. Capacity:%d, Required:%d (Headers:%d, Body:%d)", includeHeaders ? "true" : "false", capacity, required, headersSize, bodySize);
			}
			else
				Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Last response, headers or body, is not set.");

		}
		else
			Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Last request failed. Last response is not set.");
	}
	else
		Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Last response has not been set.");

	return rtn;
}

SE_INT httpURLEncode(SE_HANDLE* handle, LogData logData, char* source, BOOL url, SE_STRING* result)
{
	SE_INT	rtn			= FAILURE;

	char	*encoded	= urlEncode(source, url);
	int		capacity	= result->size - 2;
	int		required	= sizeof(char) * (strlen(encoded) + 1);

	if (required <= capacity)
	{
		memcpy(result->data, encoded, required);

		result->data[required] = '\0';

		rtn = SUCCESS;
	}
	else
		Log(handle, LOG_ERROR, 0, 0, "httpURLEncode()", logData, "Unable to get encoded string (URL=%s) - Result string too small. Capacity:%d, Required:%d", url ? "true" : "false", capacity, required);

	free(encoded);
	
	return rtn;
}

SE_INT httpURLDecode(SE_HANDLE* handle, LogData logData, char* source, SE_STRING* result)
{
	SE_INT	rtn			= FAILURE;

	char	*decoded	= urlDecode(source);
	int		capacity	= result->size - 2;
	int		required	= sizeof(char) * (strlen(decoded) + 1);

	if (required <= capacity)
	{
		memcpy(result->data, decoded, required);

		result->data[required] = '\0';

		rtn = SUCCESS;
	}
	else
		Log(handle, LOG_ERROR, 0, 0, "httpURLDecode()", logData, "Unable to get decoded string - Result string too small. Capacity:%d, Required:%d", capacity, required);

	free(decoded);
	
	return rtn;
}

SE_INT getStringLength(SE_HANDLE* handle, LogData logData, char* source, SE_STRING* result)
{
	SE_INT	rtn			= FAILURE;
	char	buffer[128];
	char	*len		= _itoa(strlen(source), buffer, 10);
	int		capacity	= result->size - 2;
	int		required	= sizeof(char) * (strlen(len) + 1);

	if (required <= capacity)
	{
		memcpy(result->data, len, required);

		result->data[required] = '\0';

		rtn = SUCCESS;
	}
	else
		Log(handle, LOG_ERROR, 0, 0, "getStringLength()", logData, "Unable to get string length - Result string too small. Capacity:%d, Required:%d, for result:\"%s\"", capacity, required, len);
	
	return rtn;
}

SE_INT addNumericStrings(SE_HANDLE* handle, LogData logData, char* source1, char* source2, SE_STRING* result)
{
	SE_INT	rtn		= FAILURE;
	char	buffer[128];
	char *	len		= _itoa(atoi(source1) + atoi(source2), buffer, 10);
	int		capacity	= result->size - 2;
	int		required	= sizeof(char) * (strlen(len) + 1);

	if (required <= capacity)
	{
		memcpy(result->data, len, required);

		result->data[required] = '\0';

		rtn = SUCCESS;
	}
	else
		Log(handle, LOG_ERROR, 0, 0, "addNumericStrings()", logData, "Unable to get added strings length - Result string too small. Capacity:%d, Required:%d, for result:\"%s\"", capacity, required, len);
	
	return rtn;
}

/**
 *	Checks for the search string in the supplied string "search_this_string".
 *
 *	@see httpParseResponse
 *
 *	@param handle			The Scapa engine handle.
 *	@param start			The start delimiter.
 *	@param finish			The finish delimiter.
 *	@param occurrence		The nth appearance of the start delimiter.
 *	@param result			The place where the result will be stored.
 *	@result rtn				PARSE_STRING_FOUND is found,
 *							PARSE_STRING_NOT_FOUND is found,
 *							ERROR_HTTP_PARSE_RESPONSE: 
 *								if no result is found (this is taken to be malign),
 *								if the string between the delimiters is too big,
 *								if the httpRequest has banking switched off.
 */
SE_INT parseResponse(SE_HANDLE*			handle,					 
					 char*				start,
					 char*				finish,
					 int*				occurrence,
					 SE_STRING*			resultString,
					 char*				search_this_string,
					 int*				p_result_size_required)
{
	char*		result =		resultString->data;
	int			resultSize =	resultString->size - 2;
	int			i;
	int			temp_occurrence = (*occurrence);
	
	char*	tempStart = search_this_string;
	char*	tempEnd;	

	//we need to cycle through unwanted occurrences.
	for(i=0; i<temp_occurrence; i++)
	{
		tempStart = strstr(tempStart, start);		

		if(tempStart == NULL)
		{						
			//couldn't get even as far as the proper start.							
			return (PARSE_STRING_NOT_FOUND);
		}//if.

		tempStart += 1;
		(*occurrence) -= 1;

	}//if.

	if((tempStart = strstr(tempStart, start)) == NULL)
	{		
		//no sign of the start string, so finish.					
		return (PARSE_STRING_NOT_FOUND);
	}
	else
	{
		tempStart += strlen(start);

		if((tempEnd = strstr(tempStart, finish)) == NULL)
		{			
			//no sign of the end string, so finish.							
			return (PARSE_STRING_NOT_FOUND);
		}
		else
		{
			if(result == NULL)  
			{								
				//can't store result in NULL.				
				return (ERROR_HTTP_PARSE_RESPONSE);
			}
			else
			{
				if((tempEnd - tempStart) > resultSize)
				{										
					//there is not enough space available to copy the whole string.

					(*p_result_size_required) = (tempEnd-tempStart);

					return (PARSE_STRING_RESULT_STRING_TOO_SMALL);
				}
				else
				{						
					//everything is fine.						
					memcpy(result, tempStart, tempEnd - tempStart);
					result[tempEnd - tempStart] = '\0';						

					return (PARSE_STRING_FOUND);
				}//if/else.

			}//if/else.

		}//if/else.

	}//if/else.	

	return (ERROR_HTTP_PARSE_RESPONSE);

}//function.

/**
 *	Instructs the HttpClient to print all request headers once they are formulated.
 *
 *	@param handle			The Scapa engine handle.
 *	@param pHttpClient		Pointer to the HttpClient.
 *	@return	SUCCESS			Always SUCCESS.
 */
SE_INT httpPrintAllRequests(SE_HANDLE*		handle,
							HttpClient*		pHttpClient)
{
	pHttpClient->printRequests = 00000001;

	return (SUCCESS);

}//function.


/**
 *	Instructs the HttpClient to print all response headers once they are formulated.
 *
 *	@param handle			The Scapa engine handle.
 *	@param pHttpClient		Pointer to the HttpClient.
 *	@return SUCCESS			Always SUCCESS.
 */
SE_INT httpPrintAllResponses(SE_HANDLE*			handle,
							 HttpClient*		pHttpClient,
							 char				printBody)
{	
	//if printBody is 0, then we are saying that we want all response headers to be printed, but
	//no response bodies.  If it is 1, then we want the bodies as well.	
	if(printBody == 00000000)
	{
		pHttpClient->printResponses = 00000001;
	}
	else if(printBody == 00000001)
	{
		pHttpClient->printResponses = 00000002;

	}//if/else.

	return (SUCCESS);

}//function.


/**
 *	Prints the formulated request onto the black screen.
 *
 *	@param	handle			The Scapa engine handle.
 *	@param	pHttpRequest	Pointer to an Http request.
 *	@return	SUCCESS			Always SUCCESS.
 */
SE_INT httpPrintRequest(SE_HANDLE*		handle,
						HttpRequest*	pHttpRequest)
{
	char* secure_mode;
	char* host;
	char* port;			

	int a = 0;
	BOOL bad_char = FALSE;

	if(pHttpRequest->request == NULL)
	{	
		SE_Printf(handle, "%s", "httpPrintRequest: request is NULL");		

		printf("httpPrintRequest(): request is NULL\n");		

		return (ERROR_HTTP_PRINT_REQUEST);
	}

	if( (pHttpRequest->pHttpClient->proxyName != NULL) 
		&&
		(pHttpRequest->pHttpClient->proxyPort != NULL))
	{
		host = pHttpRequest->pHttpClient->proxyName;
		port = pHttpRequest->pHttpClient->proxyPort;
	}
	else
	{
		host = pHttpRequest->host;
		port = pHttpRequest->port;
	}

	if(pHttpRequest->m_use_ssl == 00000001)
	{
		secure_mode = "true";
	}
	else
	{
		secure_mode = "false";
	}

	EnterCriticalSection(&m_print_critical_section);

	printf("\n--> HTTP Request (Connection: %d, Transaction: %d) %d bytes sent, Server(%s:%s), Secure(%s), (HttpClient[0x%X] HttpRequest[0x%X]):\n[",
		   pHttpRequest->m_connection_number,
		   pHttpRequest->m_transaction_number,
		   pHttpRequest->total_request_string_size,
		   host,
		   port,
		   secure_mode,
		   pHttpRequest->pHttpClient,
		   pHttpRequest);				

	for(a=0; a<pHttpRequest->total_request_string_size; ++a)
	{			
		/*if( ((byte)pHttpRequest->request->data[a]) == 7)
		{
			printf("***BEL***");
			bad_char = TRUE;
		}
		else if( ((byte)pHttpRequest->request->data[a]) == 13)
		{
			printf("***CR***");
			bad_char = TRUE;
		}*/

		if( (( (((unsigned char)pHttpRequest->request->data[a])) < 32) 
			||
			( (((unsigned char)pHttpRequest->request->data[a])) > 126))
			&&
			( (((unsigned char)pHttpRequest->request->data[a])) != 10)
			&&
			( (((unsigned char)pHttpRequest->request->data[a])) != 13)
		   )
		{
			//printf("SCAPAXMLBAD[%u]", ((unsigned char)pHttpRequest->request->data[a]));
			bad_char = TRUE;
		}
		else
		{			
			printf("%c",
				   ((unsigned char)pHttpRequest->request->data[a]));
		}
	}

	printf("]\n");

	if(bad_char == TRUE)
	{
		printf("<<<<<The string shown above contains non-ASCII characters. ");
		printf("These have not been displayed.>>>>>");
		printf("\n");

		/*printf("<<<<<The HTTP request shown above contains BEL and/or CR characters. ");
		printf("These have been replaced by ***BEL*** and/or ***CR***>>>>>");
		printf("\n");*/
	}
	
	printf("\n");

	LeaveCriticalSection(&m_print_critical_section);

	return (SUCCESS);
}


/**
 *	Prints the response to the request to the black screen. Prints a suitable error message
 *	if no response has been received by this request (perhaps because it hasn't been sent yet).
 *
 *	@param	handle				The Scapa engine handle.
 *	@param	HttpRequest			Pointer to an http request.
 *	@return	SUCCESS				Always SUCCESS.
 */
SE_INT httpPrintResponse(SE_HANDLE*		handle,
						 HttpRequest*	pHttpRequest,
						 char			printBody)
{
	char* secure_mode;
	char* host;
	char* port;				

	int a = 0;
	BOOL bad_char = FALSE;

	if(pHttpRequest->responseHeader == NULL)
	{		
		SE_Printf(handle, "%s", "httpPrintResponse: response is NULL");		

		printf("httpPrintResponse(): response is NULL\n");		

		return (ERROR_HTTP_PRINT_RESPONSE);
	}

	if( (pHttpRequest->pHttpClient->proxyName != NULL) 
		&&
		(pHttpRequest->pHttpClient->proxyPort != NULL))
	{
		host = pHttpRequest->pHttpClient->proxyName;
		port = pHttpRequest->pHttpClient->proxyPort;
	}
	else
	{
		host = pHttpRequest->host;
		port = pHttpRequest->port;
	}

	if(pHttpRequest->m_use_ssl == 00000001)
	{
		secure_mode = "true";
	}
	else
	{
		secure_mode = "false";
	}

	if(printBody == 00000001)
	{
		EnterCriticalSection(&m_print_critical_section);

		printf("\n<-- HTTP Response (Connection: %d, Transaction: %d) %d bytes received, Server(%s:%s), Secure(%s), (HttpClient[0x%X] HttpRequest[0x%X]):\n[",
			   pHttpRequest->m_connection_number,
			   pHttpRequest->m_transaction_number,
			   (pHttpRequest->responseHeader->used+pHttpRequest->responseBody->used),
			   host,
			   port,
			   secure_mode,
			   pHttpRequest->pHttpClient,
			   pHttpRequest);		

		for(a=0; a<pHttpRequest->responseHeader->used; ++a)
		{
			printf("%c",
				   ((unsigned char)pHttpRequest->responseHeader->data[a]));
		}

		printf("]\n\n");

		LeaveCriticalSection(&m_print_critical_section);
	}
	else if(printBody == 00000002)
	{
		EnterCriticalSection(&m_print_critical_section);

		printf("\n<-- HTTP Response (Connection: %d, Transaction: %d) %d bytes received, Server(%s:%s), Secure(%s), (HttpClient[0x%X] HttpRequest[0x%X]):\n[",
			   pHttpRequest->m_connection_number,
			   pHttpRequest->m_transaction_number,
			   (pHttpRequest->responseHeader->used+pHttpRequest->responseBody->used),
			   host,
			   port,
			   secure_mode,
			   pHttpRequest->pHttpClient,
			   pHttpRequest);

		for(a=0; a<pHttpRequest->responseHeader->used; ++a)
		{			
			/*if( ((byte)pHttpRequest->responseHeader->data[a]) == 7)
			{
				printf("***BEL***");
				bad_char = TRUE;
			}
			else if( ((byte)pHttpRequest->responseHeader->data[a]) == 13)
			{
				printf("***CR***");
				bad_char = TRUE;
			}*/

			if( (( (((unsigned char)pHttpRequest->responseHeader->data[a])) < 32) 
				||
				( (((unsigned char)pHttpRequest->responseHeader->data[a])) > 126))
				&&
				( (((unsigned char)pHttpRequest->responseHeader->data[a])) != 10)
				&&
				( (((unsigned char)pHttpRequest->responseHeader->data[a])) != 13)
			   )
			{
				//printf("SCAPAXMLBAD[%u]", ((unsigned char)pHttpRequest->responseHeader->data[a]));
				bad_char = TRUE;
			}
			else
			{
				printf("%c",
					   ((unsigned char)pHttpRequest->responseHeader->data[a]));
			}
		}				

		for(a=0; a<pHttpRequest->responseBody->used; ++a)
		{
			/*if( ((byte)pHttpRequest->responseBody->data[a]) == 7)
			{
				printf("***BEL***");
				bad_char = TRUE;
			}
			else if( ((byte)pHttpRequest->responseBody->data[a]) == 13)
			{
				printf("***CR***");
				bad_char = TRUE;
			}*/

			if( (( (((unsigned char)pHttpRequest->responseBody->data[a])) < 32) 
				||
				( (((unsigned char)pHttpRequest->responseBody->data[a])) > 126))
				&&
				( (((unsigned char)pHttpRequest->responseBody->data[a])) != 10)
				&&
				( (((unsigned char)pHttpRequest->responseBody->data[a])) != 13)
			   )
			{
				//printf("SCAPAXMLBAD[%u]", ((unsigned char)pHttpRequest->responseBody->data[a]));
				bad_char = TRUE;
			}
			else
			{
				printf("%c",
					   ((unsigned char)pHttpRequest->responseBody->data[a]));
			}
		}

		printf("]\n");

		if(bad_char == TRUE)
		{
			printf("<<<<<The string shown above contains non-ASCII characters. ");
			printf("These have not been displayed.>>>>>");
			printf("\n");

			/*printf("<<<<<The body of the HTTP response shown above contains BEL and/or CR characters. ");
			printf("These have been replaced by ***BEL*** and/or ***CR***>>>>>");
			printf("\n");*/
		}
		
		printf("\n");

		LeaveCriticalSection(&m_print_critical_section);
	}				

	return (SUCCESS);
}


/**
 *	Transacts an HTTP request (SSL mode/non-SSL mode). This includes formulating the text, handling the socket
 *	connection, checking for error messages, setting cookies.
 *
 *	@param		handle				The Scapa engine handle.
 *	@param		useSsl				If true, handle using SSL. Otherwise, use normal HTTP.
 *	@param		pHttpRequest		Pointer to an HttpRequest
 *	@return		SUCCESS/FAILURE		SUCCESS if the request was formulated correctly, sent to the server, handled 
 *									properly and contained a return which was accepted as being a SUCCESS
 *									FAILURE if anything goes wrong, such as:
 *										failed reads,
 *										memory allocation problems,
 *										if useSsl was true, but sslEnableClient had not been called.
 */
SE_INT httpRunRequest(SE_HANDLE* handle, char *methodDesc, LogData logData, char useSsl, HttpRequest* pHttpRequest)
{
	SE_INT sts = ERROR_HTTP_RUN_REQUEST;

	if(UseRedirect(handle, pHttpRequest, &useSsl) == SUCCESS)
	{	
		int size = 0;

		decodeBadXMLCharacters(handle, pHttpRequest->content, pHttpRequest->content_se_string, pHttpRequest);		
		pHttpRequest->m_use_ssl = useSsl;

		if ((size = formulateRequest(handle, pHttpRequest, 0)) != -1)
		{
			if(formulateRequest(handle, pHttpRequest, 1) == SUCCESS)
			{
				pHttpRequest->request->used = size;

				if ((sts = runRequest(handle, methodDesc, logData, pHttpRequest->pHttpClient, pHttpRequest, useSsl)) != SUCCESS)
				{
					sts = ERROR_HTTP_RUN_REQUEST;

					/*
					if(pHttpRequest->pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpRequest->pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_1)
					{
						if (pHttpRequest->pHttpClient->proxyName != NULL && pHttpRequest->pHttpClient->proxyPort != NULL)

							Log(	handle, LOG_ERROR, 0, 0, methodDesc, logData,  
									"HttpClient[0x%X] HttpRequest[0x%X]: Server[%s], Resource[%s], Secure[%s], Proxy [%s:%s]. Call failed.",
									pHttpRequest->pHttpClient,
									pHttpRequest,
									pHttpRequest->host,
									pHttpRequest->resource,
									pHttpRequest->m_use_ssl == 00000001 ? "true" : "false",
									pHttpRequest->pHttpClient->proxyName,
									pHttpRequest->pHttpClient->proxyPort);		
						else

							Log(	handle, LOG_ERROR, 0, 0, methodDesc, logData,  
									"HttpClient[0x%X] HttpRequest[0x%X]: Server[%s], Resource[%s], Secure[%s]. Call failed.",
									pHttpRequest->pHttpClient,
									pHttpRequest,
									pHttpRequest->host,
									pHttpRequest->resource,
									pHttpRequest->m_use_ssl == 00000001 ? "true" : "false");

						
					}
					*/
				}

				if(pHttpRequest->pHttpClient->m_debug_request_to_file && writeHTTPRequestToFile(handle, pHttpRequest, FALSE) != DEBUG_WRITE_OK)
					sts = ERROR_HTTP_RUN_REQUEST;
				
				if(pHttpRequest->pHttpClient->m_debug_response_to_file && writeHTTPResponseToFile(handle, pHttpRequest) != DEBUG_WRITE_OK)
					sts = ERROR_HTTP_RUN_REQUEST;

				if(pHttpRequest->banking == BANKING_OFF)
					clearBuffers(pHttpRequest);
			}
			else
				Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "formulateRequest() failed to write request string");
		}
		else
			Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "formulateRequest() failed to allocate request string");
	}
	else
		pHttpRequest->m_run_ok = HTTP_RUN_BAD;

	return sts;
}

/**
 * Instructs the HttpClient to use a proxy address for all requests
 *
 * @param		handle			The Scapa engine handle
 * @param		pHttpClient		Pointer to the HttpClient
 * @param		proxy			The name of the proxy
 * @param		port			The port address of the proxy
 *
 * @return SUCCESS
 */ 
SE_INT			httpSetProxy( SE_HANDLE *		handle,
							  HttpClient *		pHttpClient,
							  char *			proxy,
							  char *			port )
{
	pHttpClient->proxyName = proxy;
	pHttpClient->proxyPort = port;
	return SUCCESS;
	
}

/**
 * Sets the number of times the client will attempt to retry a connection with for a request.
 * Default is 1, which means that one attempt plus one retry will be made.  This function
 * will have no effect if the number of retries is greater than 63, or less than 0
 *
 * @param		handle			The Scapa engine handle
 * @param		pHttpClient		Pointer to the HttpClient
 * @param		retries			The number of retries to be made
 *
 * @return		Always SUCCESS
 */
SE_INT			httpSetRetries( SE_HANDLE *		handle,
							    HttpClient *	pHttpClient,
							    int				retries )
{
	if ( ( retries >= 0 ) && ( retries < 64 ) )
	{
		pHttpClient->retries = retries;
	}

	return SUCCESS;
}

/**
 * Sets the number of seconds a connection will have before timing out
 *
 * @param		handle			The Scapa engine handle
 * @param		pHttpClient		Pointer to the HttpClient
 * @param		timeout			The number of seconds before timeout
 *
 */
SE_INT			httpSetTimeout( SE_HANDLE *		handle,
							    HttpClient *	pHttpClient,
							    int				timeout )
{
	pHttpClient->timeout = timeout;

	return SUCCESS;
}

					   
/**
 * Writes a new value into the given target string.  This function call is pointless unless the
 * string is parameterised
 *
 * @param		handle			The Scapa engine handle
 * @param		target			The SE_STRING to be written into
 * @param		value			The new value of the string
 *
 * @return		ERROR_SET
 */
SE_INT			setString(SE_HANDLE*	handle,
						  SE_STRING*	target,
						  char*			value)
{
	if((int)strlen(value) > (target->size-2))
	{
		SE_Printf(handle,
				  "setString(): Attempted to write [%s] size [%d] into a string that can only contain [%d] characters.",
				  value,
				  strlen(value),
				  (target->size-2));

		printf("setString(): Attempted to write [%s] size [%d] into a string that can only contain [%d] characters.\n",
			   value,
			   strlen(value),
			   (target->size-2));

		return (ERROR_SET_STRING);
	}

	strcpy(target->data,
		   value);

	return (SUCCESS);
}

/****************************************************************************************
 *																						*
 *								Start of additional SSL functions						*
 *																						*
 ****************************************************************************************/

/**************************************************************************
 * 
 * SSL callback routines.
 *
 *************************************************************************/

/**
 * Function: SECStatus _sslAuthCertificate()
 *
 * Purpose: This function is our custom certificate authentication handler.
 * 
 * Note: This implementation is essentially the same as the default 
 *       SSL_AuthCertificate().
 */
SECStatus		_sslAuthCertificate( void *			arg, 
									 PRFileDesc *	socket, 
									 PRBool			checksig, 
									 PRBool			isServer )
{
	//
	// As currently stands, we couldn't care less about client certificate 
	// authorisation.  We're happy to assume that the server is who it says it is
	//
	return SECSuccess;
}

/**
 * Function: SECStatus _sslBadCertHandler()
 *
 * Once again, we don't really care whether the incoming certificate is dodgy
 * or not.  So we'll just return success
 */
SECStatus		_sslBadCertHandler( void *			arg, 
									PRFileDesc *	socket )
{
	return SECSuccess;
}

/**
 * Function: SECStatus _sslHandshakeCallback()
 *
 * Purpose: Called by SSL to inform application that the handshake is
 * complete. This function is mostly used on the server side of an SSL
 * connection, although it is provided for a client as well.
 * Useful when a non-blocking SSL_ReHandshake or SSL_ResetHandshake 
 * is used to initiate a handshake.
 *
 * A typical scenario would be:
 *
 * 1. Server accepts an SSL connection from the client without client auth.
 * 2. Client sends a request.
 * 3. Server determines that to service request it needs to authenticate the
 * client and initiates another handshake requesting client auth.
 * 4. While handshake is in progress, server can do other work or spin waiting
 * for the handshake to complete.
 * 5. Server is notified that handshake has been successfully completed by
 * the custom handshake callback function and it can service the client's
 * request.
 *
 * Note: This function is not implemented in this sample, as we are using
 * blocking sockets.
 */
SECStatus		_sslHandshakeCallback( PRFileDesc *		socket, 
									   void *			arg )
{    
    return SECSuccess;
}

/**
 * Function: SECStatus _sslownGetClientAuthData()
 *
 * Purpose: This callback is used by SSL to pull client certificate 
 * information upon server request.
 */
SECStatus		_sslGetClientAuthData( void *							arg,
									   PRFileDesc *						socket,
									   struct CERTDistNamesStr *		caNames,
									   struct CERTCertificateStr **		pRetCert,
									   struct SECKEYPrivateKeyStr **	pRetKey )
{
    CERTCertificate *  cert;
    SECKEYPrivateKey * privKey;
    char *             chosenNickName = (char *)arg;
    void *             proto_win      = NULL;
    SECStatus          secStatus      = SECFailure;

     proto_win = SSL_RevealPinArg( socket );

    if ( chosenNickName ) 
	{
		cert = PK11_FindCertFromNickname( chosenNickName, proto_win );
		if ( cert ) 
		{
		    privKey = PK11_FindKeyByAnyCert( cert, proto_win );
		    if ( privKey ) 
			{
				secStatus = SECSuccess;
		    } 
			else 
			{
				CERT_DestroyCertificate( cert );
		    }
		}
    } 
	else 
	{ 
		//
		// no nickname given, automatically find the right cert
		//
		CERTCertNicknames *names;
		int                i;

		names = CERT_GetCertNicknames( CERT_GetDefaultCertDB(), 
									   SEC_CERT_NICKNAMES_USER, 
									   proto_win );

		if ( names != NULL ) 
		{
			for( i = 0; i<names->numnicknames; i++ ) 
			{
				cert = PK11_FindCertFromNickname( names->nicknames[ i ], 
										 		  proto_win);
				if (!cert) 
				{
					continue;
				}

				//
				// Only check unexpired certs
				//
				if ( CERT_CheckCertValidTimes( cert, PR_Now(), PR_FALSE )
											!= secCertTimeValid ) 
				{
				    CERT_DestroyCertificate( cert );
					continue;
				}

				secStatus = NSS_CmpCertChainWCANames( cert, caNames );
				if ( secStatus == SECSuccess ) 
				{
					privKey = PK11_FindKeyByAnyCert( cert, proto_win );
					if ( privKey ) 
					{
						break;
					}
					secStatus = SECFailure;
					break;
				}
				CERT_FreeNicknames( names );
			} // for loop
		}
    }

    if ( secStatus == SECSuccess ) 
	{
		*pRetCert = cert;
		*pRetKey  = privKey;
    }

    return secStatus;
}

/** 
 * Function: char * _sslPassword()
 * 
 * Purpose: This function is our custom password handler that is called by
 * SSL when retreiving private certs and keys from the database. Returns a
 * pointer to a string that with a password for the database. Password pointer
 * should point to dynamically allocated memory that will be freed later.
 */
char *			_sslPassword( PK11SlotInfo *		info, 
							  PRBool				retry, 
							  void *				arg )
{
	char * passwd = NULL;

	if ( ( !retry ) && arg ) 
	{
		passwd = PORT_Strdup((char *)arg);
	}

	return passwd;
}


/****************************************************************************************
 *																						*
 *								End of additional SSL functions							*
 *																						*
 ****************************************************************************************/

/****************************************************************************************
 *																						*
 *						Beginning of non-connector functions							*
 *																						*
 ****************************************************************************************/

/**
 * Adds the given ConnectionHolder to the HttpClient, expanding memory as necessary
 *
 * @param		handle				The Scapa engine handle
 * @param		pHttpClient			Pointer to an HttpClient
 * @param		pConnectionHolder	Pointer to a ConnectionHolder
 *
 * @return		SUCCESS if everything goes fine, FAILURE otherwise
 */
int					addConnectionHolder( SE_HANDLE *		handle,
										 HttpClient *		pHttpClient,
										 ConnectionHolder *	pConnectionHolder )
{
	ConnectionHolder **	temp;
	int i;

	

	for ( i=0; i<pHttpClient->connectionHolderSize; i++ )
	{
		if ( pHttpClient->connectionHolders[ i ] == NULL )
		{
			pHttpClient->connectionHolders[ i ] = pConnectionHolder;
			return SUCCESS;
		}
	}

	//
	// If we get here then we need to add some more memory to successes.  We increase the
	// memory by DEFAULT_CONNECTOR_HOLDER_SIZE
	//
	temp = pHttpClient->connectionHolders;
	pHttpClient->connectionHolders = malloc( sizeof( char *) * 
							( pHttpClient->connectionHolderSize + DEFAULT_CONNECTION_HOLDER_SIZE ) );
	

	if ( pHttpClient->connectionHolders == NULL )
	{
		pHttpClient->connectionHolders = temp;

		SE_Printf( handle, "%s", "addConnectionHolder - Unable to increase memory allocation for ConnectionHolders" );

		printf("addConnectionHolder(): Unable to increase memory allocation for ConnectionHolders\n");

		return FAILURE;
	}

	for ( i=0; i<pHttpClient->connectionHolderSize + DEFAULT_CONNECTION_HOLDER_SIZE; i++ )
	{
		//
		// If within the original range, then copy the pointer straight over, otherwise
		// set the value to NULL
		//
		if ( i<pHttpClient->connectionHolderSize - DEFAULT_CONNECTION_HOLDER_SIZE )
		{
			pHttpClient->connectionHolders[ i ] = temp[ i ];
		}
		else
		{
			pHttpClient->connectionHolders[ i ] = NULL;
		}
	}


	//free the original memory allocated.
	free((void*)temp);


	//
	// And remember to add the ConnectionHolder, and augment the connection holders size
	//
	pHttpClient->connectionHolders[ pHttpClient->connectionHolderSize ] = pConnectionHolder;
	pHttpClient->connectionHolderSize += DEFAULT_CONNECTION_HOLDER_SIZE;

	return SUCCESS;
}

/**
 * Adds a cookie to an HttpClient, allocating extra memory as necessary
 *
 * @param		handle			The Scapa engine handle
 * @param		pHttpClient		Pointer to an HttpClient
 * @param		pCookie			Pointer to a Cookie
 *
 * @return		SUCCESS, unless there is a memory allocation failure, in which case FAILURE
 */
SE_INT		addCookieToClient( SE_HANDLE *		handle,
							   HttpClient *		pHttpClient,
							   Cookie *			pCookie )
{
	int			i, newSize;
	Cookie **	newCookies;

	//
	// And now we have to add the cookie to the cookie jar
	//
	for ( i=0; i<pHttpClient->cookieJar.size; i++ )
	{
		if ( pHttpClient->cookieJar.cookies[ i ] == NULL )
		{
			pHttpClient->cookieJar.cookies[ i ] = pCookie;

			return SUCCESS;
		}
		else
		{
			int cookie_name_exists = strcmp(pHttpClient->cookieJar.cookies[i]->name, pCookie->name);

			if(cookie_name_exists == 0)
			{
				destroyCookie(pHttpClient->cookieJar.cookies[i]);
				pHttpClient->cookieJar.cookies[i] = pCookie;
				
				return (SUCCESS);
			}
		}
	}

	//
	// If we got to here, then we have to allocate more memory for cookies in the cookie jar
	//
	newSize = pHttpClient->cookieJar.size  + SIZE_OF_COOKIE_JAR;

	newCookies = malloc( sizeof( int ) * newSize );
	

	if ( newCookies == NULL )
	{
		SE_Printf( handle, "%s", "Expanding cookie jar - Memory allocation failure" );

		printf("addCookieToClient(): Expanding cookie jar - Memory allocation failure\n");

		return FAILURE;
	}

	for ( i=0; i<newSize; i++ )
	{
		newCookies[ i ] = NULL;
	}

	for ( i=0; i<pHttpClient->cookieJar.size + SIZE_OF_COOKIE_JAR; i++ )
	{
		if ( i < pHttpClient->cookieJar.size )
		{
			newCookies[ i ] = pHttpClient->cookieJar.cookies[ i ];
		}
		else if ( i == pHttpClient->cookieJar.size )
		{
			newCookies[ i ] = pCookie;
		}
		else
		{
			newCookies[ i ] = NULL;
		}
	}

	free((void*) pHttpClient->cookieJar.cookies );
	pHttpClient->cookieJar.cookies = newCookies;
	pHttpClient->cookieJar.size += SIZE_OF_COOKIE_JAR;

	return SUCCESS;
}

/**
 * 
 * Creates a new cookie based on the character input.  This function should only be called by 
 * lookForCookies.  What we expect to be passed here is a character array starting with 
 * "Set-Cookie:". If not, then this function will be a mess
 *
 * @param	pHttpClient			Pointer to an Http Client
 * @param	headersSoFar		A character array which should start with Set-Cookie, and
 * may run beyond the end of cookie data
 *
 * @return	SUCCESS.  Will only return FAILURE if there is a malloc problem.  If the input
 * doesn't match up to what we might expect from Set-Cookie, then we create no cookie object,
 * but still return SUCCESS
 */
SE_INT		addCookieToJar( SE_HANDLE *		handle,
						    HttpClient *	pHttpClient,
							char *			host,
						    char *			partHeader )
{
	Cookie *	pCookie;
	int	*		current;
	int			returnValue;

	//
	//	First, some memory allocation
	//
	current = malloc( sizeof( int ) );
	

	if ( current == NULL )
	{
		SE_Printf( handle, "%s", "Adding cookie to jar - Unable to allocate memory for a current int" );

		printf("addCookieToJar(): Adding cookie to jar - Unable to allocate memory for a current int\n");

		return FAILURE;
	}
	*current = 0;

	//
	// allocate cookie memory
	//
	pCookie = createCookie( host );
	if ( pCookie == NULL )
	{
		SE_Printf( handle, "%s", "Adding cookie to jar - Unable to allocate memory for a new cookie" );

		printf("addCookieToJar(): Adding cookie to jar - Unable to allocate memory for a new cookie\n");

		return FAILURE;
	}

	//
	// Consume the Set-cookie: part of the line
	//
	returnValue = consumeSetCookie( handle, 
									pCookie, 
									partHeader, 
									current );

	if ( returnValue == COOKIE_PARSE_FAILURE )
	{
		SE_Printf( handle, "%s", "Adding cookie to jar - cookie parsing failure at setCookie stage" );

		printf("addCookieToJar(): Adding cookie to jar - cookie parsing failure at setCookie stage\n");

		return FAILURE;
	}
	else if ( returnValue == COOKIE_MEMORY_ALLOCATION_FAILURE )
	{
		SE_Printf( handle, "%s", "Adding cookie to jar - cookie parsing memory allocation failure at setCookie stage" );

		printf("addCookieToJar(): Adding cookie to jar - cookie parsing memory allocation failure at setCookie stage\n");

		return FAILURE;
	}

	//
	// Consume the name and value
	//
	returnValue = consumeNameValue( handle, 
									pCookie, 
									partHeader, 
									current );
	if ( returnValue == COOKIE_PARSE_FAILURE )
	{
		SE_Printf( handle, "%s", "Adding cookie to jar - cookie parsing failure at name-value stage" );

		printf("addCookieToJar(): Adding cookie to jar - cookie parsing failure at name-value stage\n");

		return FAILURE;
	}
	else if ( returnValue == COOKIE_MEMORY_ALLOCATION_FAILURE )
	{
		SE_Printf( handle, "%s", "Adding cookie to jar - cookie parsing memory allocation failure at name-value stage" );

		printf("addCookieToJar(): Adding cookie to jar - cookie parsing memory allocation failure at name-value stage\n");

		return FAILURE;
	}

	for ( ; ; )
	{		
		//
		// Consume any other attributes
		//
		returnValue = consumeAttribute( handle, 
										pCookie, 
										partHeader, 
										current );
		if ( returnValue == COOKIE_PARSE_FAILURE )
		{
			SE_Printf( handle, "%s", "Adding cookie to jar - cookie parsing failure at attribute stage" );

			printf("addCookieToJar(): Adding cookie to jar - cookie parsing failure at attribute stage\n");

			return FAILURE;
		}
		else if ( returnValue == COOKIE_MEMORY_ALLOCATION_FAILURE )
		{
			SE_Printf( handle, "%s", "Adding cookie to jar - cookie parsing memory allocation failure at attribute stage" );
		
			printf("addCookieToJar(): Adding cookie to jar - cookie parsing memory allocation failure at attribute stage\n");

			return FAILURE;
		}
		else if ( ( returnValue == COOKIE_PARSER_REACHED_END ) ||
				  ( returnValue == COOKIE_NO_FURTHER_PAIRS ) )
		{
			break;
		}
		else if ( returnValue == COOKIE_PARSE_SUCCESS )
		{
			//
			// Just keep going
			// 
		}
	}

	//
	// And now we have to add the cookie to the cookie jar
	//
	if ( addCookieToClient( handle, pHttpClient, pCookie ) != SUCCESS )
	{
		return FAILURE;
	}

	return SUCCESS;
}

/** 
 * Adds an HttpRequest to an HttpClient, expanding the HttpClient's memory if necessary.  Once
 * httpDestroyRequest has been called, this httpRequest becomes part of the pool of requests 
 * available for recycling
 *
 * @param			handle			Pointer to the Scapa engine handle
 * @param			pHttpRequest	Pointer to the HttpRequest
 * @param			pHttpClient		Pointer to the HttpClient
 *
 * @return			FAILURE if there was a malloc problem, SUCCESS otherwise
 */
SE_INT	addRequestToClient( SE_HANDLE *		handle,
						    HttpRequest *	pHttpRequest, 
							HttpClient *	pHttpClient )
{
	int	i;
	HttpRequest ** newRequests;

	for ( i=0; i<pHttpClient->requestSet->size; i++ )
	{
		if ( pHttpClient->requestSet->requests[ i ] == NULL )
		{
			pHttpClient->requestSet->requests[ i ] = pHttpRequest;
			return SUCCESS;
		}
	}
	//
	// If we get here, then we have failed to find a free request in this client, so we
	// need to allocate some more memory
	//

	newRequests = malloc(((DEFAULT_REQUEST_SIZE+pHttpClient->requestSet->size) * sizeof(HttpRequest*)));	

	if ( newRequests == NULL )
	{
		SE_Printf( handle, "%s", "addRequestToClient - Memory allocation failure" );

		printf("addRequestToClient(): Memory allocation failure\n");

		return FAILURE;
	}

	for ( i=0; i<pHttpClient->requestSet->size + DEFAULT_REQUEST_SIZE; i++ )
	{
		if ( i<pHttpClient->requestSet->size )
		{
			newRequests[ i ] = pHttpClient->requestSet->requests[ i ];
		}
		else
		{
			newRequests[ i ] = NULL;
		}
	}
	
	free((void*) pHttpClient->requestSet->requests );
	pHttpClient->requestSet->requests = newRequests;
	pHttpClient->requestSet->requests[ pHttpClient->requestSet->size ] = pHttpRequest;
	pHttpClient->requestSet->size += DEFAULT_REQUEST_SIZE;

	return SUCCESS;
}

/**
 * Finds out if there are any cookies in the HttpClient which should be passed in the formulated request
 *
 * @param		pHttpClient			Pointer to an HttpClient (contains the Cookie jar)
 * @param		pHttpRequest		Pointer to an HttpRequest (has the request information)
 *
 * @return		1 if one or more cookies should be included in the request, 0 otherwise
 */
SE_INT				anyCookieMatches( SE_HANDLE *	handle,
									  HttpClient *	pHttpClient,
									  HttpRequest *	pHttpRequest )
{
	int		i;

	for ( i=0; i<pHttpClient->cookieJar.size; i++ )
	{
		if ( pHttpClient->cookieJar.cookies[ i ] == NULL )
		{
			return 0;
		}

		if ( shouldWeSendCookie( NULL, pHttpRequest, pHttpClient->cookieJar.cookies[ i ] ) )
		{
			return 1;
		}
	}

	return 0;
}

/**
 *	Checks if an HttpRequest response contained any of the strings set in its failure array.
 *
 *	@param	handle			The Scapa engine handle.
 *	@param	pHttpRequest	Pointer to an HttpRequest.
 *	@return rtn				CHECK_STRING_FOUND if the response contained one of the strings, 
 *							CHECK_STRING_NOT_FOUND if it did not,
 *							CHECK_STRING_UNDEFINED if the request had not banked
 *							its response, or if no failure strings had been set.
 */
SE_INT checkFailure(SE_HANDLE*		handle,
					HttpRequest*	pHttpRequest)
{
	SE_INT rtn;

	if(pHttpRequest->banking == BANKING_OFF)
	{		
		//if banking for this request was set off then the response string was not saved, so
		//we can't analyse it, and again we return CHECK_STRING_UNDEFINED.		
		return (CHECK_STRING_UNDEFINED);
	}//if.

	//need to check the response headers first. if CHECK_STRING_NOT_FOUND is returned
	//then check the body of the response.
	rtn = checkString(handle, pHttpRequest->responseHeader->data, pHttpRequest->failures);

	if(rtn == CHECK_STRING_NOT_FOUND)
	{
		//not found.
		//check the body of the response.
		rtn = checkString(handle, pHttpRequest->responseBody->data, pHttpRequest->failures);
	}//if.

	return (rtn);
}

/**
 * Get the response from a request to see if it contains a recognised Http error code
 * 
 * @param		handle			The Scapa engine handle
 * @param		pHttpRequest	Pointer to an HttpRequest
 * @param		displayError	Whether to display an error message or not
 *
 * @return		The Http status, whether success or failure
 */
SE_INT checkReturnState(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpRequest* pHttpRequest, int displayError)
{
	int n, i;

	for ( i=0; i<(int) strlen( pHttpRequest->responseHeader->data ); i++ ) // The Http response should be the second piece of information in the first line of the response
		if ( pHttpRequest->responseHeader->data[ i ] == ' ' )
			break;

	n = atoi( &( pHttpRequest->responseHeader->data[ i ] ) ); 	// Now we're at the start of the error code, hopefully

	if(n>399 && n<600)
	{
		char buffer[32];

		printHttpStatus( buffer, 32, n );

		if(displayError && (pHttpRequest->pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpRequest->pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_1))
			Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Received Http Error: %d (%s).", n, buffer);
	}

	return n;
}


/**
 *	Checks to see if the given StringHolder contains a string which is a string in a response.
 *
 *	@param response			A string to be checked.
 *	@param stringHolder		A StringHolder containing values to be checked against.
 *	@return i				CHECK_STRING_FOUND / CHECK_STRING_NOT_FOUND / CHECK_STRING_UNDEFINED.
 */
SE_INT checkString(HANDLE* handle,
				   char*			response, 
				   StringHolder		stringHolder)
{
	int	i;

	if(stringHolder.strings[0] == NULL)
	{		
		//if this is NULL then no success/failure strings have been set, so we return CHECK_STRING_UNDEFINED.	
		return (CHECK_STRING_UNDEFINED);
	}//if.
	
	//now we can start checking.	
	for(i=0; i<stringHolder.size; i++)
	{
		if(stringHolder.strings[i] == NULL)
		{			
			//we have reached the first NULL, so there are no more successes/failures to check.			
			break;
		}//if.
		
		//do a substring check, if it's not NULL, that means that the substring is part of the
		//response.		
		if(strstr(response, stringHolder.strings[i]) != NULL)
		{
			//the success/failure string was found in the response string.
			SE_Printf(handle, "Found [%s] in HTTP response.", stringHolder.strings[i]);
			printf("Found [%s] in HTTP response.\n", stringHolder.strings[i]);

			return (CHECK_STRING_FOUND);
		}
		else
		{
			//success/failure string not found.

		}//if/else.

	}//for.

	return (CHECK_STRING_NOT_FOUND);

}//function.


/**
 *	Checks if an HttpRequest response contained any of the strings set in its success array.
 *
 *	@param handle			The Scapa engine handle.
 *	@param pHttpRequest		Pointer to an HttpRequest.
 *	@return rtn				CHECK_STRING_FOUND if the response contained one of the strings,
 *							CHECK_STRING_NOT_FOUND if it did not,
 *							CHECK_STRING_UNDEFINED if the request had not banked
 *							its response, or if no success strings had been set.
 */
SE_INT checkSuccess(SE_HANDLE*		handle,
					HttpRequest*	pHttpRequest)
{
	SE_INT rtn;

	if(pHttpRequest->banking == BANKING_OFF)
	{		
		//if banking for this request was set off then the response string was not saved, so
		//we can't analyse it, and again we return CHECK_STRING_UNDEFINED.		
		return (CHECK_STRING_UNDEFINED);
	}//if.

	//need to check the response headers first. if CHECK_STRING_NOT_FOUND is returned
	//then check the body of the response.
	rtn = checkString(handle, pHttpRequest->responseHeader->data, pHttpRequest->successes);

	if(rtn == CHECK_STRING_NOT_FOUND)
	{
		//not found.
		//check the body of the response.
		rtn = checkString(handle, pHttpRequest->responseBody->data, pHttpRequest->successes);
	}//if.

	return (rtn);

}//function.


/**
 * Fills the request, response header and response body data fields with '\0', and sets used
 * to zero ie it gets rid of everything
 *
 * @param		pHttpRequest		Pointer to an HttpRequest
 */
void			clearBuffers( HttpRequest *		pHttpRequest )
{
	EnterCriticalSection(&m_critical_section);

	memset( pHttpRequest->request->data, '\0', pHttpRequest->request->size );
	pHttpRequest->request->used = 0;

	memset( pHttpRequest->responseHeader->data, '\0', pHttpRequest->responseHeader->size );
	pHttpRequest->responseHeader->used = 0;

	memset( pHttpRequest->responseBody->data, '\0', pHttpRequest->responseBody->size );
	pHttpRequest->responseBody->used = 0;

	LeaveCriticalSection(&m_critical_section);
}


/**
 *	Initialises the memory occupied by a manualCookiesHolder array.
 *
 *	@param pHttpRequest		The HttpRequest containing the manualCookiesHolder array.
 */
void clearManualCookies(HttpRequest* pHttpRequest)
{
	int i;

	for(i=0; i<MANUAL_COOKIES_SIZE; i++)
	{
		if(pHttpRequest->manualCookieHolders[i] != NULL)
		{
			pHttpRequest->manualCookieHolders[i]->name = NULL;
			pHttpRequest->manualCookieHolders[i]->value = NULL;
		}
		else
		{
			break;
		}
	}//for.

}//function.


/**
 * Manually closes the connection on the socket held by the HttpRequest
 *
 * @param		handle			The Scapa engine handle
 * @param		pHttpRequest	Pointer to an HttpRequest
 */
SE_INT closeConnection(SE_HANDLE *handle, char *methodDesc, LogData logData, ConnectionHolder *pConnectionHolder)
{
	EnterCriticalSection(&m_critical_section);
	
	if(pConnectionHolder->connectionSocket.sslSocket != NULL)
	{								
		if(PR_Close(pConnectionHolder->connectionSocket.sslSocket) != PR_SUCCESS)
		{
			if(pConnectionHolder->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pConnectionHolder->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
				Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");
		}

		pConnectionHolder->connectionSocket.sslSocket = NULL;
	}		
		
	pConnectionHolder->open = 0;
	pConnectionHolder->used = 0;
	pConnectionHolder->m_enable_nagle_algorithm = 00000001;
	pConnectionHolder->m_http_error_reporting_level = HTTP_ERROR_NONE;
	
	LeaveCriticalSection(&m_critical_section);
	
	return (SUCCESS);
}

SE_INT closeKeepAliveSockets(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpClient* pHttpClient)
{
	int a = 0;
	ConnectionHolder* pConnectionHolder;

	if(pHttpClient->connectionHolderSize > 0)
	{
		if(pHttpClient->connectionHolders != NULL)
		{
			if(pHttpClient->connectionHolders[0] != NULL)
			{
				for(a=0; a<pHttpClient->connectionHolderSize; ++a)
				{
					pConnectionHolder = pHttpClient->connectionHolders[a];

					if(pConnectionHolder != NULL)
					{
						if(pConnectionHolder->open == 1)
						{
							closeConnection(handle, methodDesc, logData, pConnectionHolder);
						}
					}
					else
					{
						break;
					}
				}
			}
		}
	}
	else
	{
		return (SUCCESS);
	}

	return (SUCCESS);
}

SE_INT freeupCloseConnectionHolder( SE_HANDLE*				handle,
									ConnectionHolder*		pConnectionHolder)
{
	EnterCriticalSection(&m_critical_section);
			
	pConnectionHolder->connectionSocket.sslSocket = NULL;	
		
	pConnectionHolder->open = 0;

	pConnectionHolder->used = 0;

	pConnectionHolder->m_enable_nagle_algorithm = 00000001;

	pConnectionHolder->m_http_error_reporting_level = HTTP_ERROR_NONE;

	LeaveCriticalSection(&m_critical_section);

	return (SUCCESS);

}//function.


/**
 * Parsing function.  Consumes a number between 0 and 256 in the input array, moving the cursor 
 * appropriately
 *
 * @param		destination		The character array being parsed
 * @param		cursor			Pointer to an int cursor
 *
 * @return		SUCCESS if a number between 0 and 256 was successfully parsed, FAILURE otherwise
 */
SE_INT		consume256( char * destination, int * cursor )
{
	char	number[ 4 ];
	int result;
	int digitCount;
	memset( number, '\0', 4 );

	//
	// Stage one - first digit
	//
	if ( !isdigit( destination[ *cursor ] ) )
	{
		return FAILURE;
	}
	else
	{
		(*cursor)++;
		number[ 0 ] = destination[ *cursor ];
	}
	
	digitCount = 0;
	while ( isdigit( destination[ *cursor ] ) )
	{
		digitCount++;
		(*cursor)++;
		if ( digitCount > 2 )
		{
			return FAILURE;
		}
		else
		{
			number[ digitCount ] = destination[ *cursor ];
		}
	}

	//
	// Should check if number is less than 256
	//
	result = atoi( number );
	if ( ( result > 255 ) || ( result < 0 ) )
	{
		return FAILURE;
	}

	return SUCCESS;
}

/**
 * Cookie parsing function - consumes any name-value pair in the cookie, except for the very
 * first
 *
 * @param		handle			The Scapa engine handle
 * @param		pCookie			Pointer to a cookie
 * @param		partHeader		The header containing the cookie information being parsed
 * @param		current			Pointer to an int containing the point in partHeader that the parsing
 *								has reached
 *
 * @return		COOKIE_PARSE_SUCCESS if the name-value were correctly parsed
 *				COOKIE_PARSE_FAILURE if unable to parse the name-value
 *				COOKIE_PARSER_REACHED_END if the name-value were parsed correctly, and this was
 *				the end of the header
 *				COOKIE_MEMORY_ALLOCATION_FAILURE if there was a memory allocation failure during
 *				the parsing process
 */
SE_INT			consumeAttribute( SE_HANDLE *		handle, 
								  Cookie *			pCookie, 
								  char *			partHeader, 
								  int *				current )
{
	int			returnValue;

	//
	// We should be sitting on the the start of an attribute
	//
	returnValue = consumePair( handle, 
							   pCookie, 
							   partHeader, 
							   current, 
							   0 );

	return returnValue;	 
}

/**
 * Parsing function.  Consumes a character of the input type
 *
 * @param			destination		The character array being parsed
 * @param			cursor			Pointer to an int cursor
 * @param			ch				The character expected to be next in the character stream
 *
 * @return			SUCCESS if the character pointed to by the cursor is of the correct value,
 *					FAILURE otherwise
 */
SE_INT		consumeChar( char * destination, int * cursor, char ch )
{
	if ( destination[ *cursor ] != ch )
	{
		return FAILURE;
	}
	else
	{
		(*cursor)++;
		return SUCCESS;
	}
}		

/**
 * String parse function - Consumes carriage returns or line fields
 *
 * @param			destination			The string to be parsed
 * @param			cursor				The cursor
 *
 * @return			Always SUCCESS
 */
SE_INT			consumeCRLF( char * destination, int * cursor )
{
	while ( ( destination[ *cursor ] == '\r' ) ||
			( destination[ *cursor ] == '\n' ) )
	{
		(*cursor)++;
	}

	return SUCCESS;
}

/**
 * Goes through the httpRequest header looking for the next header line, reading more data if necessary
 *
 * @param		handle				The Scapa engine handle
 * @param		pHttpRequest		Pointer to an HttpRequest
 * @param		pConnectionHolder	Pointer to an active ConnectionHolder
 *
 * @return		CONSUMPTION_END_OF_FILE		if an unexpected end of file marker is encountered
 *				CONSUMPTION_ONGOING			if a header line was successfully parsed, but not the final line
 *				CONSUMPTION_END_OF_HEADER	if the final (empty) line of the header was parsed
 *				CONSUMPTION_FAILURE			if more data was needed, but the read failed
 */
SE_INT consumeHeaderLine(SE_HANDLE *handle, char *methodDesc, LogData logData, HttpRequest *pHttpRequest, ConnectionHolder *pConnectionHolder)
{
	int count = 0;
	int	gotNL = 0;
	int tempCount = 0;

	//
	// we have a response header in the httpRequest which may or may not be complete.  The
	// cursor field will tell how far along the request we have got so far, and the used field
	// will tell us how much of the responseHeader data field has been used.  If we encounter
	// a CR_LF or LF before falling off the used data, then we return happily.  Otherwise we
	// have to do another read, which may involve mallocing more space for the header field
	//
	for ( ; pHttpRequest->responseBody->cursor < pHttpRequest->responseBody->used; (pHttpRequest->responseBody->cursor)++ )
	{
		if ( ( pHttpRequest->responseBody->data[ pHttpRequest->responseBody->cursor ] != '\r' ) &&
			 ( pHttpRequest->responseBody->data[ pHttpRequest->responseBody->cursor ] != '\n' ) )
		{
			count++;
		}

		if ( pHttpRequest->responseBody->data[ pHttpRequest->responseBody->cursor ] == '\n' )
		{
			gotNL = 1;
			break;
		}

		if ( pHttpRequest->responseBody->data[ pHttpRequest->responseBody->cursor ] == '\0' )
		{
			return CONSUMPTION_END_OF_FILE;
		}
	}

	if ( ( gotNL ) && ( !count ) )
	{
		pHttpRequest->responseBody->cursor++; 
		return CONSUMPTION_END_OF_HEADER;
	}
	else if ( ( gotNL ) && ( count ) )
	{
		pHttpRequest->responseBody->cursor++; 
		return CONSUMPTION_ONGOING;
	}

	//
	// If we got here, then we didn't get to the end of a header line and didn't find an EOF,
	// so we must need to read some more data
	//
 	if ( receiveData( handle, methodDesc, logData,
					  pHttpRequest->pHttpClient,
					  pHttpRequest->responseBody, 
					  pConnectionHolder,
					  0) < 0 )
	{
		return CONSUMPTION_FAILURE;
	}
	else
	{
		return CONSUMPTION_ONGOING;
	}
}

/**
 * Parsing function.  Keeps moving the cursor as long as the current value is hex
 *
 * @param			text				The character array being parsed
 * @param			cursor				The cursor
 *
 * @return			SUCCESS always
 */
void			consumeHex( char *		text,
							int *		cursor )
{
	//
	// Skip over whitespace
	//
	while ( isxdigit( text[ *cursor ] ) )
	{
		(*cursor)++;
	}

	return;
}

/**
 * Cookie parsing function - consumes the initial name-value pair  of the cookie, which are the 
 * name and value of the cookie
 *
 * @param		handle			The Scapa engine handle
 * @param		pCookie			Pointer to a cookie
 * @param		partHeader		The header containing the cookie information being parsed
 * @param		current			Pointer to an int containing the point in partHeader that the parsing
 *								has reached
 *
 * @return		COOKIE_PARSE_SUCCESS if the name-value were correctly parsed
 *				COOKIE_PARSE_FAILURE if unable to parse the name-value
 *				COOKIE_PARSER_REACHED_END if the name-value were parsed correctly, and this was
 *				the end of the header
 *				COOKIE_MEMORY_ALLOCATION_FAILURE if there was a memory allocation failure during
 *				the parsing process
 */
SE_INT			consumeNameValue( SE_HANDLE *		handle, 
								  Cookie *			pCookie, 
								  char *			partHeader, 
								  int *				current )
{
	int			returnValue;

	returnValue = consumePair( handle, 
							   pCookie, 
							   partHeader, 
							   current, 
							   1 );

	return returnValue;
}

/**
 * Consumes an attribute pair from the partHeader, where *current should be pointing to the
 * first character of the attribute name
 *
 * @param		handle			The Scapa engine handle
 * @param		pCookie			Pointer to a cookie
 * @param		partHeader		The header containing the cookie information being parsed
 * @param		current			Pointer to an int containing the point in partHeader that the parsing
 * has reached
 * @param		isCookieName	1 if this is the first name-value pair in the cookie (the cookie
 * name and value), 0 if it is a subsequent name-value pair
 *
 * @return		COOKIE_PARSE_SUCCESS if the name-value were correctly parsed
 *				COOKIE_PARSE_FAILURE if unable to parse the name-value
 *				COOKIE_PARSER_REACHED_END if the name-value were parsed correctly, and this was
 *				the end of the header
 *				COOKIE_MEMORY_ALLOCATION_FAILURE if there was a memory allocation failure during
 *				the parsing process
 *				COOKIE_NO_FURTHER_PAIRS if we have reached the last pair
 */
SE_INT			consumePair( SE_HANDLE *		handle, 
							 Cookie *			pCookie, 
							 char *				partHeader, 
							 int *				current,
							 int				isCookieName )
{
	char *			name;
	char *			value;
	int				i;
	int				inQuotes;
	int				lookahead;
	int				lastPair = FALSE;

	lookahead = 0;
	while ( partHeader[ (*current) + lookahead ] != '=' )
	{
		if ( ( partHeader[ (*current) + lookahead ] == '\r' ) ||
			 ( partHeader[ (*current) + lookahead ] == '\n' ) )
		{
			//
			// In this case, we have reached the end of the header line without finding a 
			// further attribute, so we return COOKIE_NO_FURTHER_PAIRS
			//
			return COOKIE_NO_FURTHER_PAIRS;
		}
		lookahead++;
	}
	if ( lookahead == 0 )
	{
		//
		// There was no name, warning message and abandon
		//
		SE_Printf( handle, "%s", "[warning]Cookie parser warning - badly formed cookie attribute found (no name)" );

		printf("[warning]consumePair(): Cookie parser warning - badly formed cookie attribute found (no name)\n");

		return COOKIE_PARSE_FAILURE;
	}

	//
	// allocate the name memory, put it in the cookie
	//
	name = (char *) malloc( sizeof( char ) * ( lookahead + 1 ) );

	

	if ( name == NULL )
	{
		SE_Printf( handle, "%s", "[warning]Cookie parser warning - Unable to allocate memory for attribute name in new cookie" );

		printf("[warning]consumePair(): Cookie parser warning - Unable to allocate memory for attribute name in new cookie\n");

		return COOKIE_MEMORY_ALLOCATION_FAILURE;
	}

	//
	// copy the name from the part header into the name
	//
	for ( i=0; i<lookahead; i++ )
	{
		name[ i ] = partHeader[ *current + i ];
	}
	name[ lookahead ] = '\0';

	//
	// Having copied the name, we can skip on
	//
	(*current) += lookahead;

	//
	// We're on the equals sign, which we ignore
	//
	(*current)++;

	//
	// We'll allow the server to put whitespace between the equals sign and the start of the
	// value
	//
	consumeWhitespace( partHeader, current );

	//
	// We're now at the start of the value, but it might be quoted
	//
	inQuotes = 0;
	if ( partHeader[ *current ] == '"' )
	{
		(*current)++;
		inQuotes = 1;
	}

	lookahead = 0;
	if ( inQuotes )
	{
		//
		// Just go through and look for the end quote.  That'll be the end of the value
		//
		while ( partHeader[ *current + lookahead ] != '"' )
		{
			if ( ( partHeader[ *current + lookahead ] == ';' ) ||
				 ( partHeader[ *current + lookahead ] == '\r' ) ||
				 ( partHeader[ *current + lookahead ] == '\n' ) ||
				 ( partHeader[ *current + lookahead ] == '\0' ) )
			{
				SE_Printf( handle, "%s", "[warning]Cookie parser warning - quoted cookie value had no end quote" );

				printf("[warning]consumePair(): Cookie parser warning - quoted cookie value had no end quote\n");

				return COOKIE_PARSE_FAILURE;
			}
			lookahead++;
		}

		//
		// If lookahead is still zero, then we have an empty string
		//
		if ( lookahead == 0 )
		{
			// NS - code below is commented out as fix for bug where cookies with
			// an empty string value (which is quite valid) would cause cookie parsing
			// failure, marking the httpRunRequest call as a failure, and possibly
			// causing other, later, cookies to be missed.
			//
			// Basically, the fix is simply to allow empty strings as cookie values.
			//
			// This means that these cookies will be stored in the http client's
			// cookie jar, but they will not be sent back in future requests because their
			// value is the empty string.

			/*
			SE_Printf( handle, "%s", "[warning]Cookie parser warning - empty quoted cookie value" );

			printf("[warning]consumePair(): Cookie parser warning - empty quoted cookie value\n");

			return COOKIE_PARSE_FAILURE;
			*/
		}
	}
	else
	{
		char c;

		for ( ; ; )
		{			
			c = partHeader[ (*current) + lookahead ];
			if ( c == ';' ) 
			{
				break;
			}
			if 	( ( c == '\r' ) ||
				  ( c == '\n' ) || 
				  ( c == '\0' ) )
			{
				lastPair = TRUE;
				break;
			}
			lookahead++;
		}

	}

	if ( ( !isCookieName ) && ( strcmp( name, "secure" ) == 0 ) )
	{
		pCookie->secure = 1;
		free((void*) name );
		return COOKIE_PARSE_SUCCESS;
	}

	//
	// allocate the value memory
	//
	value = (char *) malloc( sizeof( char ) * ( lookahead + 1 ) );

	

	if ( value == NULL )
	{
		SE_Printf( handle, "%s", "Cookie parser - Unable to allocate memory for value of new cookie" );

		printf("consumePair(): Cookie parser - Unable to allocate memory for value of new cookie\n");

		return COOKIE_MEMORY_ALLOCATION_FAILURE;
	}

	//
	// copy the value from the part header into the name
	//
	for ( i=0; i<lookahead; i++ )
	{
		value[ i ] = partHeader[ (*current) + i ];
	}
	value[ lookahead ] = '\0';
	
	(*current) += lookahead;

	//
	// We may need to skip past the next quote
	//
	if ( inQuotes )
	{
		(*current)++;
	}

	//
	// if isCookieName is true, then we can immediately put the name and value into the
	// appropriate parts of the cookie struct
	//
	if ( isCookieName )
	{
		if ( pCookie->name != NULL )
		{
			free((void*) pCookie->name );
		}

		pCookie->name = name;

		if ( pCookie->value != NULL )
		{
			free((void*) pCookie->value );
		}
		pCookie->value = value;

	}
	else
	{
		convertToLower( name );
		//
		// Otherwise, we need to find out if the name-value pair we have matches anything we can put
		// in our struct (given that Cookie v1.1 has attributes we intend simply to ignore
		//
		if ( strcmp( name, "date" ) == 0 )
		{
			pCookie->date = value;
		}
		else if ( strcmp( name, "domain" ) == 0 ) 
		{
			pCookie->domain = value;
		}
		else if ( strcmp( name, "expires" ) == 0 )
		{
			pCookie->expires = value;
		}
		else if ( strcmp( name, "path" ) == 0 )
		{
			pCookie->path = value;
		}
		else
		{
			//
			// If it is something other than the above then we can just leave it
			//
			free((void*) name );
			free((void*) value );
		}
	}

	consumeWhitespace( partHeader, current );

	//
	// At the end of this value, there are three different possibilities.  If CR or LF, we have
	// reached the end of the cookie information and can leave parsing happily.  If a semi-colon,
	// we are expecting a set of one or more name value pairs to follow.  Anything else, we don't
	// know how to deal with
	//
	if ( ( partHeader[ *current ] == '\r' ) ||
		 ( partHeader[ *current ] == '\n' ) ||
		 ( partHeader[ *current ] == '\0' ) )
	{
		return COOKIE_PARSER_REACHED_END;
	}
	else if ( partHeader[ *current ] == ';' )
	{
		(*current)++;
		consumeWhitespace( partHeader, current );
	
		return COOKIE_PARSE_SUCCESS;
	}
	else 
	{
		SE_Printf( handle, "[warning]Cookie parser warning - cookie name-value pair terminated with unrecognised character (%c)", partHeader[ *current ] );

		printf("[warning]consumePair(): Cookie parser warning - cookie name-value pair terminated with unrecognised character (%c)\n", partHeader[*current]);

		return COOKIE_PARSE_FAILURE;
	}
}

/**
 * Cookie parsing function - consumes the very first part of the cookie - the "Set-Cookie:" part
 *
 * @param		handle			The Scapa engine handle
 * @param		pCookie			Pointer to a cookie
 * @param		partHeader		The header containing the cookie information being parsed
 * @param		current			Pointer to an int containing the point in partHeader that the parsing
 * has reached
 *
 * @return		COOKIE_PARSE_SUCCESS if the name-value were correctly parsed
 *				COOKIE_PARSE_FAILURE if unable to parse the name-value
 */
SE_INT			consumeSetCookie( SE_HANDLE *		handle, 
								  Cookie *			pCookie, 
								  char *			partHeader, 
								  int *				current )
{
	//
	// What we expect to be passed here is a character array starting with "Set-Cookie:".
	// If not, then this function will return with COOKIE_PARSE_FAILURE
	//
	if ( strstr( partHeader, "Set-Cookie:" ) == NULL )
	{
		if ( strstr( partHeader, "Set-cookie" ) == NULL )
		{
			SE_Printf( handle, "%s", "[warning]Cookie parser warning -  unexpectedly found no Set-Cookie: in the partial header" );

			printf("[warning]consumeSetCookie(): Cookie parser warning -  unexpectedly found no Set-Cookie: in the partial header\n");

			return COOKIE_PARSE_FAILURE;
		}
	}

	//
	// We can skip over the part which says Set-Cookie:
	//
	*current += strlen( "Set-Cookie:" );

	consumeWhitespace( partHeader, current );

	//
	// If we are at the end of the header, then the spec is in pieces
	//
	if ( ( partHeader[ *current ] == '\r' ) || ( partHeader[ *current ] == '\n' ) )
	{
		SE_Printf( handle, "%s", "[warning]Cookie parser warning - unexpectedly found a cookie with no name or value" );

		printf("[warning]consumeSetCookie(): Cookie parser warning - unexpectedly found a cookie with no name or value\n");

		return COOKIE_PARSE_FAILURE;
	}

	//
	// And that's it
	//
	return COOKIE_PARSE_SUCCESS;
}

void			consumeWhitespace( char *		partHeader,
								   int *		current )
{
	//
	// Skip over whitespace
	//
	while ( ( partHeader[ *current ] == ' ' ) || 
			( partHeader[ *current ] == '\t' ) )
	{
		(*current)++;
	}

	return;
}

/**
 * Converts a string completely into lower case letters
 * 
 * @param	string		A string to be made into lower case
 */
void			convertToLower( char *			string )
{
	int i;

	if ( string == NULL )
	{
		return;
	}

	for ( i=0; i<(int) strlen( string ); i++ )
	{
		string[ i ] = tolower( string[ i ] );
	}
}

/**
 * Create a new ConnectionHolder with the given destination and port.
 *
 * @param		handle			The Scapa engine handle
 * @param		pHttpClient		Pointer to an HttpClient
 * @param		destination		A URL
 * @param		port			A port number (as a char *)
 * @param		useSsl			Whether this connection will use SSL
 *
 * @return		Pointer to a newly created ConnectionHolder if successful, NULL otherwise
 */
ConnectionHolder *	createConnectionHolder( SE_HANDLE *		handle,
											HttpClient *	pHttpClient,
											char *			destination,
											char *			port,
											char			useSsl )
{
	ConnectionHolder *	pConnectionHolder;

	//SE_Printf(handle, "createConnectionHolder(%s:%s)", destination, port);

	pConnectionHolder = malloc( sizeof( ConnectionHolder ) );
	if ( pConnectionHolder == NULL )
	{
		SE_Printf( handle, "%s", "Unable to create new connection holder, abandoning" );

		printf("createConnectionHolder(): Unable to create new connection holder, abandoning\n");

		return NULL;
	}

	pConnectionHolder->connectionSocket.sslSocket = NULL;

	pConnectionHolder->destination = destination;
	pConnectionHolder->port = port;
	pConnectionHolder->open = 0;
	pConnectionHolder->useSsl = useSsl;

	pConnectionHolder->used = 1;	

	pConnectionHolder->m_enable_nagle_algorithm = 00000001;

	pConnectionHolder->m_http_error_reporting_level = HTTP_ERROR_NONE;

	if ( addConnectionHolder( handle, pHttpClient, pConnectionHolder ) != SUCCESS )
	{
		free((void*) pConnectionHolder );
		return NULL;
	}			

	return pConnectionHolder;
}

/**
 * Creates and initialises as new cookie
 *
 * @return	A pointer to the created cookie if it was allocated successfully, NULL otherwise
 */
Cookie *		createCookie( char * host )
{
	Cookie *	cookie;

	cookie = (Cookie *) malloc( sizeof( Cookie ) );

	

	if ( cookie == NULL )
	{	
		return NULL;
	}

	cookie->domain = (char*)malloc(((sizeof(char))*(strlen(host)))+1);
	strncpy(cookie->domain, host, (strlen(host)+1));

	cookie->name = NULL;
	cookie->value = NULL;
	cookie->date = NULL;	
	cookie->expires = NULL;
	cookie->path = NULL;
	cookie->secure = -1;
	cookie->diff_time = -1;
	cookie->diff_time_set = FALSE;

	return cookie;
}

/**
 * Allocates memory and initialises a Holder with given data size
 *
 * @param		handle			The Scapa engine handle
 * @param		size			The size of data to be allocated
 *
 * @return		Pointer to a successfully created and initialised Holder if successful, NULL otherwise
 */
Holder*	createHolder(SE_HANDLE*		handle,
					 int			size)
{
	Holder *	pHolder = NULL;

	pHolder = malloc(sizeof(Holder));	

	if(pHolder == NULL)
	{
		return (NULL);
	}

	pHolder->data = (unsigned char*)malloc(size);

	if(pHolder->data == NULL)
	{
		free((void*)pHolder);

		return (NULL);
	}

	if(size > 0)
	{
		pHolder->data[0] = '\0';
	}

	pHolder->used = 0;
	pHolder->size = size;

	return (pHolder);
}


/**
 *	Allocates the memory for an HttpClient object, and initialises fields appropriately.
 *
 *	@param handle					A pointer to a Scapa Engine Handle (SE_HANDLE).
 *	@param ppHttpClient				A pointer to the pointer to the HttpClient to be allocated.
 *	@return pHttpClient/NULL		A pointer to a HttpClient object or NULL.
 */
HttpClient* createHttpClient(SE_HANDLE*	handle, char* methodDesc, LogData logData)
{
	HttpClient*		pHttpClient;
	int				i;
	int				j;	
	TCHAR lpLogPathBuffer[MAX_PATH];
	//int len;
	//SYSTEMTIME localTime;
	//char loggerFileName[64];

	//
	// XXX should really put in frees for the fail states.
	//
	
	//create an HttpClient in memory.	
	pHttpClient = (HttpClient*)malloc(sizeof(HttpClient));	
	if(pHttpClient == NULL)
	{
		printf("createHttpClient(): Unable to allocate memory for HttpClient, abandoning\n");
		SE_Printf(handle, "%s", "httpCreateClient - Unable to allocate memory for HttpClient, abandoning..." );		
		return (NULL);
	}//if.			

	//initialise the cookie jar, set its members to NULL and set the size.
	pHttpClient->cookieJar.cookies = malloc(sizeof(Cookie*)*SIZE_OF_COOKIE_JAR);	
	if(pHttpClient->cookieJar.cookies == NULL)
	{
		printf("createHttpClient(): Unable to allocate memory for Cookie Jar, abandoning\n");
		SE_Printf(handle, "%s", "httpCreateClient - Unable to allocate memory for Cookie Jar, abandoning..." );
		free((void*)pHttpClient);
		return (NULL);
	}//if.

	for(i=0; i<SIZE_OF_COOKIE_JAR; i++)
	{
		pHttpClient->cookieJar.cookies[i] = NULL;
	}//for.

	pHttpClient->cookieJar.size = SIZE_OF_COOKIE_JAR;

	pHttpClient->lastRequestDescription = NULL;

	pHttpClient->lastRequestDescription = (char*)realloc(pHttpClient->lastRequestDescription, sizeof(char));
	pHttpClient->lastRequestDescription[0] = 0;

	pHttpClient->lastRequest = NULL;

	pHttpClient->logLevel = LOG_WARNING;

	pHttpClient->loggingUser = -1;
	pHttpClient->logToFile = FALSE;
	pHttpClient->filePerUser = FALSE;
	pHttpClient->logUser = FALSE;
	pHttpClient->logClient = FALSE;
	pHttpClient->logRequest = TRUE;
	pHttpClient->logRequestHeaders = FALSE;
	pHttpClient->logResponse = TRUE;
	pHttpClient->logResponseHeaders = FALSE;

	pHttpClient->truncation = 50;

	if(!GetEnvironmentVariable("SCAPA_LOGGING", lpLogPathBuffer, sizeof(lpLogPathBuffer)))
		GetTempPath(MAX_PATH, lpLogPathBuffer);

	setLogFolder(handle, methodDesc, logData, pHttpClient, lpLogPathBuffer);

	//by default, neither request nor response headers will be printed to the blackscreen.
	pHttpClient->printRequests = 0;
	pHttpClient->printResponses = 0;
	
	//set banking.	
	//bank the response is defaulted to BANKING_ON.
	//this is done because the HttpRequests are re-used and the actual 'free'
	//of the memory used isn't done until "httpDestroyClient" is called.
	//the memory used can grow as the size of the response grows.
	pHttpClient->banking = BANKING_ON;	
	
	//create and initialise the RequestSet.
	pHttpClient->requestSet = malloc(sizeof(RequestSet));	
	if(pHttpClient->requestSet == NULL)
	{
		printf("createHttpClient(): Unable to allocate memory for HttpClient RequestSet, abandoning\n");
		SE_Printf(handle, "%s", "httpCreateClient - Unable to allocate memory for HttpClient RequestSet, abandoning..." );				
		free((void*)pHttpClient->cookieJar.cookies);
		free((void*)pHttpClient);
		return (NULL);
	}//if.
	
	//now create places for our RecordHolders to go.	
	pHttpClient->requestSet->requests = malloc(DEFAULT_REQUEST_SET_SIZE* sizeof(HttpRequest*));	
	if(pHttpClient->requestSet->requests == NULL)
	{
		printf("createHttpClient(): Unable to allocate memory for HttpClient RequestSet HttpRequests, abandoning\n");
		SE_Printf(handle, "%s", "httpCreateClient - Unable to allocate memory for HttpClient RequestSet HttpRequests, abandoning..." );				
		free((void*)pHttpClient->cookieJar.cookies);
		free((void*)pHttpClient->requestSet);
		free((void*)pHttpClient);
		return (NULL);
	}//if.

	pHttpClient->requestSet->size = DEFAULT_REQUEST_SET_SIZE;	

	//now make all the request null.
	for(i=0; i<DEFAULT_REQUEST_SET_SIZE; i++)
	{
		pHttpClient->requestSet->requests[i] = NULL;
	}//for.

	pHttpClient->m_p_http_browser_sets = malloc(sizeof(HttpBrowserSet));
	if(pHttpClient->m_p_http_browser_sets == NULL)
	{
		printf("createHttpClient(): Unable to allocate memory for HttpClient HttpBrowserSet, abandoning\n");
		SE_Printf(handle, "%s", "httpCreateClient - Unable to allocate memory for HttpClient HttpBrowserSet, abandoning..." );				
		free((void*)pHttpClient->cookieJar.cookies);
		free((void*)pHttpClient->requestSet->requests);
		free((void*)pHttpClient->requestSet);
		free((void*)pHttpClient);
		return (NULL);
	}	
		
	pHttpClient->m_p_http_browser_sets->m_pp_http_browsers = malloc(DEFAULT_HTTP_BROWSER_SIZE* sizeof(HttpBrowser*));	
	if(pHttpClient->m_p_http_browser_sets->m_pp_http_browsers == NULL)
	{
		printf("createHttpClient(): Unable to allocate memory for HttpClient HttpBrowserSet HttpBrowsers, abandoning\n");
		SE_Printf(handle, "%s", "httpCreateClient - Unable to allocate memory for HttpClient HttpBrowserSet HttpBrowsers, abandoning..." );				
		free((void*)pHttpClient->cookieJar.cookies);
		free((void*)pHttpClient->requestSet->requests);
		free((void*)pHttpClient->requestSet);
		free((void*)pHttpClient->m_p_http_browser_sets);
		free((void*)pHttpClient);
		return (NULL);
	}

	pHttpClient->m_p_http_browser_sets->m_size = DEFAULT_HTTP_BROWSER_SIZE;	
		
	for(j=0; j<DEFAULT_HTTP_BROWSER_SIZE; j++)
	{
		pHttpClient->m_p_http_browser_sets->m_pp_http_browsers[j] = NULL;
	}
	
	//initialise the proxy address and port.	
	pHttpClient->proxyName = NULL;
	pHttpClient->proxyPort = NULL;
	
	//initialise the connectionHolders.	
	pHttpClient->connectionHolders = malloc(DEFAULT_CONNECTION_HOLDER_SIZE * (sizeof(ConnectionHolder*)));
	if(pHttpClient->connectionHolders == NULL)
	{
		printf("createHttpClient(): Unable to allocate memory for HttpClient ConnectionHolders, abandoning\n");
		SE_Printf(handle, "%s", "httpCreateClient - Unable to allocate memory for HttpClient ConnectionHolders, abandoning..." );				
		free((void*)pHttpClient->cookieJar.cookies);
		free((void*)pHttpClient->requestSet->requests);
		free((void*)pHttpClient->requestSet);
		free((void*)pHttpClient->m_p_http_browser_sets->m_pp_http_browsers);
		free((void*)pHttpClient->m_p_http_browser_sets);
		free((void*)pHttpClient);
		return NULL;
	}//if.

	pHttpClient->connectionHolderSize = DEFAULT_CONNECTION_HOLDER_SIZE;

	for(i=0; i<pHttpClient->connectionHolderSize; i++)
	{
		pHttpClient->connectionHolders[i] = NULL;
	}//for.			
	
	//number of connection retries defaults to 1 (ie one try and one retry).	
	pHttpClient->retries = 1;		
	
	//default timeout is 60 seconds.
	pHttpClient->timeout = 60;	

	pHttpClient->m_client_connection_number = 0;

	pHttpClient->m_enable_nagle_algorithm = 00000001;
	pHttpClient->m_mini_print_all_requests = 00000000;
	pHttpClient->m_mini_print_all_responses = 00000000;
	pHttpClient->m_http_error_reporting_level = HTTP_ERROR_NONE;

	pHttpClient->m_used_count = 0;
	pHttpClient->m_debug_request_to_file = FALSE;
	pHttpClient->m_debug_response_to_file = FALSE;
	pHttpClient->m_debug_semaphore = NULL;
	pHttpClient->m_debug_semaphore_2 = NULL;

	pHttpClient->clientIPAddress = 0;
	pHttpClient->m_client_ip_address = NULL;
	
	pHttpClient->m_pp_redirects = NULL;
	pHttpClient->m_pp_redirects_host = NULL;
	pHttpClient->m_pp_redirects_port = NULL;
	pHttpClient->m_redirects_capacity = 0;
	pHttpClient->m_redirects_count = 0;

	//pHttpClient->m_pp_js_dynamic_urls = NULL;

	return (pHttpClient);

}//function.

/**
 *	Creates a new HttpRequest struct, and initialises its fields appropriately.
 *
 *	@param handle					Pointer to the Scapa engine handle.
 *	@return	pHttpRequest/NULL		If successful, pointer to a properly initialised HttpRequest. NULL if there
 *									was a memory allocation failure.
 */ 
HttpRequest* createHttpRequest(SE_HANDLE* handle)
{
	int x1 = 0;

	//
	// XXX should really put in frees for the fail states
	//

	HttpRequest* pHttpRequest;

	pHttpRequest = NULL;

	pHttpRequest = (HttpRequest*)malloc(sizeof(HttpRequest));	
	if(pHttpRequest == NULL)
	{
		return (NULL);
	}//if.
	

	//need to create the default success holder.	
	pHttpRequest->successes.strings = malloc(sizeof(char*)* DEFAULT_SUCCESS_FAILURE_SIZE);	
	if(pHttpRequest->successes.strings == NULL)
	{
		SE_Printf(handle, "%s", "createHttpRequest - unable to allocate memory for successes");

		printf("createHttpRequest(): unable to allocate memory for successes\n");

		return (NULL);
	}//if.


	pHttpRequest->successes.size = DEFAULT_SUCCESS_FAILURE_SIZE;

	pHttpRequest->sizeOfHeaders = 0;

	pHttpRequest->used = 1;
	
	//need to create the default failure holder.	
	pHttpRequest->failures.strings = malloc(sizeof(char*)* DEFAULT_SUCCESS_FAILURE_SIZE);	
	if(pHttpRequest->failures.strings == NULL)
	{
		SE_Printf(handle, "%s", "createHttpRequest - unable to allocate memory for failures");

		printf("createHttpRequest(): unable to allocate memory for failures\n");

		return (NULL);
	}//if.

	pHttpRequest->failures.size = DEFAULT_SUCCESS_FAILURE_SIZE;	

	pHttpRequest->responseHeader = createHolder(handle, RESPONSE_BUFFER_SIZE);
	if(pHttpRequest->responseHeader == NULL)
	{
		SE_Printf( handle, "%s", "createHttpRequest - Unable to allocate memory for response headers, abandoning...");

		printf("createHttpRequest(): Unable to allocate memory for response headers, abandoning\n");

		return (NULL);
	}//if.
	pHttpRequest->responseHeader->data[0] = '\0';	

	pHttpRequest->responseBody = createHolder(handle, RESPONSE_BUFFER_SIZE);
	if(pHttpRequest->responseBody == NULL)
	{
		SE_Printf(handle, "%s", "createHttpRequest - Unable to allocate memory for response body, abandoning...");

		printf("createHttpRequest(): Unable to allocate memory for response body, abandoning\n");

		return (NULL);
	}//if.
	pHttpRequest->responseBody->data[0] = '\0';	

	pHttpRequest->request = createHolder(handle, REQUEST_BUFFER_SIZE);
	if(pHttpRequest->request == NULL)
	{
		SE_Printf(handle, "%s", "createHttpRequest - Unable to allocate memory for request, abandoning..." );

		printf("createHttpRequest(): Unable to allocate memory for request, abandoning\n");

		return (NULL);
	}//if.
	pHttpRequest->request->data[0] = '\0';

	pHttpRequest->buffer = malloc(sizeof(char)* RESPONSE_BUFFER_SIZE);	
	if(pHttpRequest->buffer == NULL)
	{
		SE_Printf(handle, "%s", "createHttpRequest - Unable to allocate memory for response buffer, abandoning..." );

		printf("createHttpRequest(): Unable to allocate memory for response buffer, abandoning\n");

		return (NULL);
	}//if.		

	pHttpRequest->manualCookieHolders = (ManualCookieHolder**)malloc(MANUAL_COOKIES_SIZE * sizeof(ManualCookieHolder*));

	if(pHttpRequest->manualCookieHolders == NULL)
	{
		SE_Printf(handle, "%s", "createHttpRequest - Unable to allocate memory for HttpRequest ManualCookieHolders, abandoning...");

		printf("createHttpRequest(): Unable to allocate memory for HttpRequest ManualCookieHolders, abandoning\n");

		return (NULL);
	}

	for(x1=0; x1<MANUAL_COOKIES_SIZE; ++x1)
	{
		pHttpRequest->manualCookieHolders[x1] = NULL;
	}

	pHttpRequest->m_run_ok = HTTP_RUN_NOT_USED;
	
	pHttpRequest->total_request_string_size = 0;
	pHttpRequest->total_content_string_size = 1;
	pHttpRequest->decoded_bad_xml_chars = FALSE;
	pHttpRequest->decoded_content = NULL;
	pHttpRequest->decoded_bad_xml_chars_add_success = FALSE;
	pHttpRequest->decoded_content_add_success = NULL;
	pHttpRequest->decoded_bad_xml_chars_add_failure = FALSE;
	pHttpRequest->decoded_content_add_failure = NULL;

	pHttpRequest->m_using_redirect = FALSE;
	//pHttpRequest->m_using_js_redirect = FALSE;

	return (pHttpRequest);

}//function.


void clearLastRequest(SE_HANDLE *handle, char *methodDesc, LogData logData, HttpClient *client)
{
	int size = 0;

	if (client->lastRequest)
	{
		httpDestroyRequest(handle, methodDesc, logData, &client->lastRequest);
		client->lastRequest = NULL;
	}

	size = sizeof(char) * strlen(methodDesc);

	client->lastRequestDescription = (char*)realloc(client->lastRequestDescription, size + 1);

	sprintf(client->lastRequestDescription, "%s\0", methodDesc);
}

SE_INT storeLastRequest(SE_HANDLE *handle, char *methodDesc, LogData logData, HttpClient *client, HttpRequest **request)
{
	client->lastRequest = *request;

	return SUCCESS;
}

void setLogFolder(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient*	pHttpClient, char* logFolder)
{
	if (logFolder && strlen(logFolder) > 0)
	{
		if (checkDir(logFolder) == SUCCESS)
		{
			int len;
			char loggerFileName[64];

			sprintf(loggerFileName, "%s_%04d-%02d-%02d_%02d-%02d-%02d-%03d.log\0", "Scapa_HTTP", startupTime.wYear, startupTime.wMonth, startupTime.wDay, startupTime.wHour, startupTime.wMinute, startupTime.wSecond, startupTime.wMilliseconds);
			
			len = strlen(loggerFileName) + strlen(logFolder);

			pHttpClient->logFile = malloc(sizeof(char) * (len + 8));
			memset(pHttpClient->logFile, 0, len + 8);
			
			if (strchr("\\/", logFolder[strlen(logFolder) - 1]))
				sprintf((char*)pHttpClient->logFile, "%s%s\0", logFolder, loggerFileName);
			else
				sprintf((char*)pHttpClient->logFile, "%s\\%s\0", logFolder, loggerFileName);
		}
		else
			Log(handle, LOG_WARNING, GetLastError(), 0, methodDesc, logData, "Failed to create specified Log Folder: \"%s\"", logFolder);
	}
}




/**
 * Creates an NSPR socket from the fields of a ConnectionHolder
 *
 * @param		handle				The Scapa engine handle
 * @param		pHttpClient			Pointer to an HttpClient
 * @param		pConnectionHolder	Pointer to a ConnectionHolder
 *
 * @return		SUCCESS if the socket creation works
 *				FAILURE otherwise
 */
SE_INT createNsprSocket(SE_HANDLE *handle, char *methodDesc, LogData logData, HttpClient *pHttpClient, ConnectionHolder *pConnectionHolder, HttpRequest *pHttpRequest)
{
	SE_INT			sts = FAILURE;
	
	PRHostEnt		hostEntry;
	char			buffer[256];
	
	if (PR_GetHostByName(pConnectionHolder->destination, buffer, 256, &hostEntry) == PR_SUCCESS)
	{
		PRNetAddr addr;

		if (PR_EnumerateHostEnt(0, &hostEntry, (unsigned short)atoi(pConnectionHolder->port), &addr) >= 0)
		{
			if ((pConnectionHolder->connectionSocket.sslSocket = setupSSLSocket(handle, methodDesc, logData, pHttpClient, pConnectionHolder, &addr, pHttpRequest)))
			{
				BOOL connected = TRUE;

				if(pConnectionHolder->useSsl == 00000000 || (pConnectionHolder->useSsl == 00000001 && pHttpClient->proxyName == NULL))
					connected = PR_Connect(pConnectionHolder->connectionSocket.sslSocket, &addr, PR_SecondsToInterval(pHttpClient->timeout)) == PR_SUCCESS;

				if (connected)
				{
					if(pConnectionHolder->useSsl == (00000001))
					{
						connected = FALSE;

						if ((SSL_ResetHandshake( pConnectionHolder->connectionSocket.sslSocket, PR_FALSE)) == SECSuccess)
						{
							if((SSL_ForceHandshake(pConnectionHolder->connectionSocket.sslSocket)) == SECSuccess)
								connected = TRUE;
							else
								if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
									Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR SSL_ForceHandshake() failed.");
						}
						else
							if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
								Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR SSL_ResetHandshake() failed.");
					}

					if (connected)
					{
						pConnectionHolder->open = 1;
						sts = SUCCESS;
					}
					else
						closeConnection(handle, methodDesc, logData, pConnectionHolder);		
				}
				else
					if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
						Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Connect() failed.");
			}
		}
		else
			if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
				Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_EnumerateHostEnt() failed.");
	}
	else
		if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
			Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_GetHostByName() failed.");

	return sts;
}

SE_INT createTunnel(SE_HANDLE*			handle,
					char *				methodDesc,
					LogData				logData,
					HttpClient*			pHttpClient,
					ConnectionHolder*	pConnectionHolder,
					PRNetAddr*			pNetAddr,
					PRFileDesc*			pSocket,
					HttpRequest*		pHttpRequest)
{
	PRStatus connect_status = 0;

	char* connect_http_request;	
	char* connect_http_response;
	char* temp_str;
	char* id;
	
	int connect_http_request_length = 0;
	int num_bytes_sent = 0;
	int num_bytes_received = 0;
	int id_size = 0;

	if( (pHttpClient->proxyName != NULL) )
	{
		//http proxy tunnel required.

		if( (pHttpClient->proxyPort == NULL) )
		{	
			if(PR_Close(pSocket) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

			return (FAILURE);
		}//if.

		//disable security to send the plaintext tunnel request.
		if( SSL_OptionSet( pSocket, 
						   SSL_SECURITY, 
						   PR_FALSE) != SECSuccess)
		{
			if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
				Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR SSL_OptionSet() failed");

			if(PR_Close(pSocket) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

			return (FAILURE);
		}//if.	

		//connect the tcp/ip socket.
		connect_status = PR_Connect( pSocket,
									 pNetAddr,
									 PR_SecondsToInterval(pHttpClient->timeout));
		if(connect_status != PR_SUCCESS)
		{
			if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
				Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Connect() failed");

			if(PR_Close(pSocket) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

			return (FAILURE);
		}//if.

		//need to send a tunnel request to the HTTP Proxy.

		//formulate the HTTP tunnel request.
		connect_http_request_length = 1;
		connect_http_request_length += strlen("CONNECT : \r\nProxy-Connection: Keep-Alive\r\nConnection: Keep-Alive\r\n\r\n");
		connect_http_request_length += strlen(pHttpRequest->host);
		connect_http_request_length += strlen(pHttpRequest->port);
		connect_http_request_length += strlen(pHttpRequest->version);		

		connect_http_request = (char*)malloc(connect_http_request_length);
		connect_http_request[0] = '\0';

		temp_str = strcat(connect_http_request, "CONNECT ");
		temp_str = strcat(connect_http_request, (pHttpRequest->host));
		temp_str = strcat(connect_http_request, ":");
		temp_str = strcat(connect_http_request, (pHttpRequest->port));
		temp_str = strcat(connect_http_request, " ");
		temp_str = strcat(connect_http_request, (pHttpRequest->version));
		temp_str = strcat(connect_http_request, "\r\nProxy-Connection: Keep-Alive\r\nConnection: Keep-Alive\r\n\r\n");

		//now send the HTTP tunnel request.
		num_bytes_sent = PR_Send( pSocket,
								  connect_http_request,
								  (strlen(connect_http_request)),
								  0,
								  PR_SecondsToInterval(pHttpClient->timeout));

		if(num_bytes_sent <= 0) 
		{			
			if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
				Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Send() failed");

			if(PR_Shutdown(pSocket, PR_SHUTDOWN_BOTH) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Shutdown() failed");

			if(PR_Close(pSocket) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

			free((void*)connect_http_request);

			return (FAILURE);

		}//if.

		if( ((num_bytes_sent) != (connect_http_request_length-1)) 
			||
			((num_bytes_sent) != ((int)strlen(connect_http_request))) )
		{			
			if(PR_Shutdown(pSocket, PR_SHUTDOWN_BOTH) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Shutdown() failed");

			if(PR_Close(pSocket) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

			free((void*)connect_http_request);

			return (FAILURE);
		}//if.

		//now read the response.
		connect_http_response = (char*)malloc(8192);
		connect_http_response[0] = '\0';

		num_bytes_received = PR_Recv( pSocket,
									  connect_http_response,
									  8191,
									  0,
									  PR_SecondsToInterval(pHttpClient->timeout));

		if(num_bytes_received < 0)
		{
			if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
				Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Recv() failed");

			if(PR_Shutdown(pSocket, PR_SHUTDOWN_BOTH) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Shutdown() failed");

			if(PR_Close(pSocket) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

			free((void*)connect_http_request);
			free((void*)connect_http_response);

			return (FAILURE);
		}
		else if(num_bytes_received == 0)
		{
			if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
				Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "NSPR PR_Recv() got 0 bytes (connection closed by server)");

			if(PR_Shutdown(pSocket, PR_SHUTDOWN_BOTH) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Shutdown() failed");

			if(PR_Close(pSocket) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

			free((void*)connect_http_request);
			free((void*)connect_http_response);

			return (FAILURE);
		}//if.

		connect_http_response[num_bytes_received] = '\0';

		//check for "HTTP/X.X 200 Connnection established" in the response.
		if( (strstr(connect_http_response, " 200 ")) == NULL )
		{			
			if(PR_Shutdown(pSocket, PR_SHUTDOWN_BOTH) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Shutdown() failed");

			if(PR_Close(pSocket) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

			free((void*)connect_http_request);
			free((void*)connect_http_response);

			return (FAILURE);
		}//if.

		//set the socket peer ID.
		id_size = 2;
		id_size += strlen(pHttpRequest->host);
		id_size += strlen(pHttpRequest->port);
		id = (char*)malloc(id_size);
		id[0] = '\0';

		temp_str = strcat(id, (pHttpRequest->host));
		temp_str = strcat(id, ":");
		temp_str = strcat(id, (pHttpRequest->port));

		if(SSL_SetSockPeerID(pSocket, id) != SECSuccess)
		{
			if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
				Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR SSL_SetSockPeerID() failed");

			if(PR_Shutdown(pSocket, PR_SHUTDOWN_BOTH) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Shutdown() failed");

			if(PR_Close(pSocket) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

			free((void*)connect_http_request);
			free((void*)connect_http_response);
			free((void*)id);

			return (FAILURE);

		}//if.

		//enable security to send the ciphertext.
		if( SSL_OptionSet( pSocket, 
						   SSL_SECURITY, 
						   PR_TRUE) != SECSuccess)
		{
			if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
				Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR SSL_OptionSet() failed");

			if(PR_Shutdown(pSocket, PR_SHUTDOWN_BOTH) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Shutdown() failed");

			if(PR_Close(pSocket) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

			free((void*)connect_http_request);
			free((void*)connect_http_response);
			free((void*)id);

			return (FAILURE);
		}//if.

		free((void*)connect_http_request);
		free((void*)connect_http_response);
		free((void*)id);

	}//if.

	return (SUCCESS);

}//function.

/**
 * Destroys a cookie, and all its fields
 *
 * @param		A pointer to the cookie to be freed
 */
void		destroyCookie( Cookie * pCookie )
{
	if ( pCookie == NULL )
	{	
		return;
	}

	if ( pCookie->name != NULL )
	{
		free((void*) pCookie->name );
	}

	if ( pCookie->value != NULL )
	{
		free((void*) pCookie->value );
	}

	if ( pCookie->date != NULL )
	{
		free((void*) pCookie->date );
	}

	if ( pCookie->domain != NULL )
	{
		free((void*) pCookie->domain );
	}

	if ( pCookie->expires != NULL )
	{
		free((void*) pCookie->expires );
	}

	if ( pCookie->path != NULL )
	{
		free((void*) pCookie->path );
	}


	free((void*) pCookie );
}


/**
 *	Frees the memory owned by an HttpRequest, and then frees the request itself. This function
 *	should only be called by httpFreeClient.
 *
 *	@param handle			The Scapa engine handle.
 *	@param pHttpRequest		Pointer to the HttpRequest to be freed.
 *	@return	SUCCESS			Should be returned.
 */
SE_INT destroyRequest(SE_HANDLE*	handle,
					  HttpRequest*	pHttpRequest)
{
	int x1 = 0;

	//the following fields are always passed down by the Scapa engine and should never be
	//freed by the wrapper.
	//
	//	char *				host,
	//	char *				port,
	//	char *				method,
	//	char *				resource,
	//	char *				headers,
	//	SE_STRING*			body,
	//	char *				version,

	if(pHttpRequest->successes.strings != NULL)
	{
		free((void*)pHttpRequest->successes.strings);
	}//if.

	if(pHttpRequest->failures.strings != NULL)
	{
		free((void*)pHttpRequest->failures.strings);
	}//if.

	if(pHttpRequest->request != NULL)
	{
		free((void*)pHttpRequest->request->data);
		free((void*)pHttpRequest->request);
	}//if.

	if(pHttpRequest->responseHeader != NULL)
	{
		free((void*)pHttpRequest->responseHeader->data);
		free((void*)pHttpRequest->responseHeader);
	}//if.

	if(pHttpRequest->responseBody != NULL)
	{
		free((void*)pHttpRequest->responseBody->data);
		free((void*)pHttpRequest->responseBody);
	}//if.

	for(x1=0; x1<MANUAL_COOKIES_SIZE; ++x1)
	{
		if(pHttpRequest->manualCookieHolders[x1] != NULL)
		{
			free((void*)pHttpRequest->manualCookieHolders[x1]);
		}
		else
		{
			break;
		}
	}

	free((void*)pHttpRequest->manualCookieHolders);	

	free((void*)pHttpRequest);

	return (SUCCESS);

}//function.


/**
 * Determines the entity type of the returned header contained by an HttpRequest
 *
 * @param		handle			Pointer to the Scapa engine handle
 * @param		pHttpRequest	Pointer to an HttpRequest
 *
 * @return		FAILURE if there has been an unexpected problem with the HttpRequest's fields not
 *				being set properly, the type of entity.  Possibilities are
 *
 *				ENTITY_NO_BODY - there is no body at all
 *				ENTITY_CONTENT_LENGTH - a content length is specified in the header
 *				ENTITY_CHUNKED - the return will use chunked encoding
 *				ENTITY_UNKNOWN - unable to determine what the entity type was
 */
SE_INT	determineEntityType(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpRequest* pHttpRequest)
{
	int			returnValue = 0;
	char *		contentLength;
	char *		chunked;
	int			errorValue;

	if ( pHttpRequest->responseHeader == NULL )
	{
		return FAILURE;
	}

	if ( !strcmp( pHttpRequest->method, "HEAD" ) )
	{
		//
		// If this is so then there will be no body
		//
		return ENTITY_NO_BODY;
	}


	//
	// Check if the response is in the three hundreds, which means "no the call didn't succeed,
	// but it didn't exactly fail either" (such as "Multiple Choices, Moved Permanently)
	//
	errorValue = checkReturnState( handle, methodDesc, logData, pHttpRequest, 0);

	if((errorValue >= 300) && (errorValue <= 399))
	{
		return ENTITY_NO_BODY;
	}


	//
	// Find if there is an occurance of "Content-Length:" in the header.  We also do 
	// an extra check here as people at Google can't spell "Content-Length" properly
	//
	contentLength = strstr( pHttpRequest->responseHeader->data, "Content-Length:" );

	if ( contentLength == NULL )
	{
		contentLength = strstr( pHttpRequest->responseHeader->data, "Content-length:" );
	}

	if ( contentLength != NULL ) 
	{
		//
		// We can ignore the "Content-Length.  What we want is the number that follows it
		//
		int		current = strlen( "Content_Length:" );
		int		numStart;
		char	contentSize[ 20 ];
		char	buffer[ 2 ];
		int		foundNumber = FAILURE;

		//
		// Initialise our number strings
		//
		strcpy( contentSize, "" );
		buffer[ 1 ] = '\0';

		//
		// There is probably some whitespace after "Content_Length:"
		//
		while ( contentLength[ current ] == ' ' )
		{
			current++;
		}

		//
		// Hopefully we are now at the number point
		//
		numStart = current;

		//
		// Go through each character which is a number and put it in the contentSize array
		//
		for ( ; ; )
		{			
			if ( ( isdigit( contentLength[ current ] ) )  &&
				 ( contentLength[ current ] != '.' ) )
			{
				foundNumber = SUCCESS;
				buffer[ 0 ] = contentLength[ current ];
				strcat( contentSize, buffer );
				current++;
			}
			else
			{
				break;
			}
		}

		//
		// Now we should have a number in our contentSize array, which we want to set 
		//
		pHttpRequest->requiredBytes = atoi( contentSize );
		return ENTITY_CONTENT_LENGTH;
	}

	//
	// Check for chunked transfer encoding
	//
	chunked = strstr( pHttpRequest->responseHeader->data, "Transfer-Encoding: chunked" );
	if ( chunked != NULL )
	{
		return ENTITY_CHUNKED;
	}

	return ENTITY_UNKNOWN;
}

/**
 * Displays the contents of the cookie jar
 */
void			displayCookieJar( HttpClient *	pHttpClient )
{
	int	i;

	EnterCriticalSection(&m_print_critical_section);

	printf( "Start displaying cookieJar\n\n" );
	for ( i=0; i<pHttpClient->cookieJar.size; i++ )
	{
		if ( pHttpClient->cookieJar.cookies[ i ] == NULL )
		{
			return;
		}

		printCookie( pHttpClient->cookieJar.cookies[ i ] );
	}

	printf( "End displaying cookieJar\n\n" );

	LeaveCriticalSection(&m_print_critical_section);
}

/**
 * Doubles the size of memory held by the holder
 *
 * @param	handle		The Scapa engine handle
 * @param	pHolder		Pointer to a holder
 *
 * @return	FAILURE if unable to allocate the extra memory, SUCCESS otherwise
 */
SE_INT			expandHolder( SE_HANDLE * handle, Holder *	pHolder )
{
	char *	temp;
	int		i;
	int		newsize;

	temp = pHolder->data;
	newsize = sizeof( char ) * pHolder->size * 2;

	//
	// malloc double the current size of pHolder->data
	//
	pHolder->data = malloc( newsize );
	if ( pHolder->data == NULL )
	{
		SE_Printf( handle, "%s", "Unable to allocate new holder memory" );

		printf("expandHolder(): Unable to allocate new holder memory\n");

		return FAILURE;
	}

	//
	// Copy data over, and initialise the new area
	//
	for ( i=0; i<newsize; i++ )
	{
		if ( i<pHolder->size )
		{
			pHolder->data[ i ] = temp[ i ];
		}
		else
		{
			pHolder->data[ i ] = '\0';
		}
	}

	//
	// Now free the old memory and set the new size
	//
	free((void*) temp );
	pHolder->size = newsize;

	return SUCCESS;
}

/**
 * Formulates the content of the message, including Content: header if necessary
 *
 * If writing, the line is appended onto the request->data field of the HttpRequest.  If not, then 
 * the return value contains the number of bytes this will need
 *
 * @param		pHttpRequest			Pointer to an HttpRequest
 * @param		writing					Whether this function should actually write into the request
 *
 * @return		If writing - SUCCESS
 *				If not writing - the number of bytes needed
 *
 * @see			formulateRequest
 */
SE_INT			formulateContent( HttpRequest *		pHttpRequest,
								  int				writing )
{
	char			scratch[ 16 ];
	int				currentSize = 0;
	int				content_size = 0;

	BOOL	ispost = FALSE;

	if(strlen(pHttpRequest->method) >= 4)
	{
		if((strcmp(pHttpRequest->method, "POST") == 0) || (strcmp(pHttpRequest->method, "post") == 0))
		{
			ispost = TRUE;
		}
	}
	
	if(pHttpRequest->decoded_bad_xml_chars == TRUE)
	{
		content_size = pHttpRequest->total_content_string_size;
	}
	else
	{
		content_size = strlen(pHttpRequest->content) + 1;
	}

	//
	// If there is anything in the content argument, then we need to calculate a content
	// length and send it, as well as the content itself
	//	
	if(content_size >= 1)
	{
		//
		// Scratch is a fixed char array of size 16, surely enough to deal with any size.
		// We have to take one off the string size, since SE_STRING size included the terminating
		// '\0' at the end
		//		
		
		sprintf(scratch,
				"%d",				
				(content_size-1));

		if ( writing )
		{
			if(ispost == TRUE)
			{
				strcat(pHttpRequest->request->data, "Content-Length: ");
				strcat(pHttpRequest->request->data, scratch);
				strcat(pHttpRequest->request->data, "\r\n");
			}

			strcat( pHttpRequest->request->data, "\r\n" );

			pHttpRequest->total_request_string_size = strlen(pHttpRequest->request->data)
													  + (content_size-1);

			//
			// Have to use a memcpy here, since strlen won't work if the content contains a
			// '\0'.  We can use a strlen on the request so far, since it should never contain
			// a '\0', and would probably fail anyway
			//
			if(pHttpRequest->decoded_bad_xml_chars == TRUE)
			{
				memcpy( pHttpRequest->request->data + strlen( pHttpRequest->request->data ),					
						pHttpRequest->decoded_content,					
						(content_size-1));
			}
			else
			{
				memcpy( pHttpRequest->request->data + strlen( pHttpRequest->request->data ),					
						pHttpRequest->content,					
						(content_size-1));
			}

			return SUCCESS;
		}
		else
		{
			if(ispost == TRUE)
			{
				currentSize += strlen( "Content-Length: " );
				currentSize += strlen( scratch );
				currentSize += strlen( "\r\n" );
			}

			currentSize += strlen( "\r\n" );						
			currentSize += (content_size-1);

			return currentSize;
		}
	}	
	
	if ( writing )
	{
		return SUCCESS;
	}
	else
	{
		return (2);
	}		
}

/**
 * Formulates the Cookie: line as appropriate
 *
 * If writing, the line is appended onto the request->data field of the HttpRequest.  If not, then 
 * the return value contains the number of bytes this will need
 *
 * @param		pHttpRequest			Pointer to an HttpRequest
 * @param		writing					Whether this function should actually write into the request
 *
 * @return		If writing - SUCCESS
 *				If not writing - the number of bytes needed
 *
 * @see			formulateRequest
 */
SE_INT			formulateCookies( SE_HANDLE *			handle,
								  HttpRequest *			pHttpRequest,
								  int					writing )
{
	int		currentSize = 0;
	int		i;
	HttpClient * pHttpClient	= pHttpRequest->pHttpClient;

	//
	// We have two types of cookies.  The first are the fixed cookies passed in by the task, and
	// the second are those from the cookie jar
	//
	// Put in "Cookie: "
	//
	if ( writing )
	{
		strcat( pHttpRequest->request->data, "Cookie: " );
	}
	else
	{
		currentSize += strlen( "Cookie: " );
	}

	//
	// Do the fixed cookies
	//
	if ( strlen( pHttpRequest->fixedCookies ) > 0 )
	{
		//
		// fixedCookies should always end in a semi-colon.  If it doesn't we'll put one in
		//
		if ( writing )
		{
			strcat( pHttpRequest->request->data, pHttpRequest->fixedCookies );

			if ( pHttpRequest->fixedCookies[ strlen( pHttpRequest->fixedCookies ) - 1 ] != ';' )
			{
				BOOL done = FALSE;

				if(pHttpClient->cookieJar.size > 0)
				{
					if(pHttpClient->cookieJar.cookies[0] != NULL)
					{
						done = TRUE;
						strcat(pHttpRequest->request->data, "; ");
					}
				}

				if(done == FALSE)
				{
					if(MANUAL_COOKIES_SIZE > 0)
					{	
						if(pHttpRequest->manualCookieHolders[0] != NULL)
						{	
							strcat(pHttpRequest->request->data, "; ");
						}
					}
				}
			}
			else
			{
				BOOL done = FALSE;

				if(pHttpClient->cookieJar.size > 0)
				{
					if(pHttpClient->cookieJar.cookies[0] != NULL)
					{
						done = TRUE;
						strcat(pHttpRequest->request->data, " ");						
					}
				}

				if(done == FALSE)
				{
					if(MANUAL_COOKIES_SIZE > 0)
					{
						if(pHttpRequest->manualCookieHolders[0] != NULL)
						{
							strcat(pHttpRequest->request->data, " ");
						}
					}
				}
			}
		}
		else
		{
			currentSize += strlen( pHttpRequest->fixedCookies );

			if ( pHttpRequest->fixedCookies[ strlen( pHttpRequest->fixedCookies ) - 1 ] != ';' )
			{
				BOOL done = FALSE;

				if(pHttpClient->cookieJar.size > 0)
				{
					if(pHttpClient->cookieJar.cookies[0] != NULL)
					{
						done = TRUE;
						currentSize++;
						currentSize++;
					}
				}

				if(done == FALSE)
				{
					if(MANUAL_COOKIES_SIZE > 0)
					{
						if(pHttpRequest->manualCookieHolders[0] != NULL)
						{
							currentSize++;
							currentSize++;
						}
					}
				}
			}
			else
			{
				BOOL done = FALSE;

				if(pHttpClient->cookieJar.size > 0)
				{
					if(pHttpClient->cookieJar.cookies[0] != NULL)
					{
						done = TRUE;
						currentSize++;						
					}
				}

				if(done == FALSE)
				{
					if(MANUAL_COOKIES_SIZE > 0)
					{
						if(pHttpRequest->manualCookieHolders[0] != NULL)
						{
							currentSize++;						
						}
					}
				}
			}
		}
	}

	//
	// Now go through the cookie jar
	//
	for ( i=0; i<pHttpClient->cookieJar.size; i++ )
	{
		if ( pHttpClient->cookieJar.cookies[ i ] != NULL )
		{
			if ( shouldWeSendCookie( handle,
									 pHttpRequest, 
									 pHttpClient->cookieJar.cookies[ i ] ) == TRUE )

			{
				if ( writing )
				{
					BOOL done = FALSE;

					strcat( pHttpRequest->request->data, pHttpClient->cookieJar.cookies[ i ]->name );
					strcat( pHttpRequest->request->data, "=" );
					strcat( pHttpRequest->request->data, pHttpClient->cookieJar.cookies[ i ]->value );

					if((i+1) < pHttpClient->cookieJar.size)
					{					
						if(pHttpClient->cookieJar.cookies[i+1] != NULL)
						{
							done = TRUE;
							strcat(pHttpRequest->request->data, ";");
							strcat(pHttpRequest->request->data, " ");
						}
					}

					if(done == FALSE)
					{
						if(MANUAL_COOKIES_SIZE > 0)
						{
							if(pHttpRequest->manualCookieHolders[0] != NULL)
							{
								strcat(pHttpRequest->request->data, ";");
								strcat(pHttpRequest->request->data, " ");
							}
						}
					}
				}
				else
				{
					BOOL done = FALSE;

					currentSize += strlen( pHttpClient->cookieJar.cookies[ i ]->name );
					currentSize += strlen( "=" );
					currentSize += strlen( pHttpClient->cookieJar.cookies[ i ]->value );

					if((i+1) < pHttpClient->cookieJar.size)
					{
						if(pHttpClient->cookieJar.cookies[i+1] != NULL)
						{
							done = TRUE;
							currentSize += strlen(";");
							currentSize += strlen(" ");
						}
					}

					if(done == FALSE)
					{
						if(MANUAL_COOKIES_SIZE > 0)
						{
							if(pHttpRequest->manualCookieHolders[0] != NULL)
							{
								currentSize += strlen(";");
								currentSize += strlen(" ");
							}
						}					
					}
				}
			}
		}
	}
	
	//now do the manual cookies.	
	for(i=0; i<MANUAL_COOKIES_SIZE; i++)
	{
		if(pHttpRequest->manualCookieHolders[i] != NULL)
		{
			if(	(pHttpRequest->manualCookieHolders[i]->name  != NULL)
				&&
				(pHttpRequest->manualCookieHolders[i]->value != NULL))
			{
				if(writing)
				{
					strcat(pHttpRequest->request->data, pHttpRequest->manualCookieHolders[i]->name);
					strcat(pHttpRequest->request->data, "=");
					strcat(pHttpRequest->request->data, pHttpRequest->manualCookieHolders[i]->value);

					if((i+1) < MANUAL_COOKIES_SIZE)
					{
						if(pHttpRequest->manualCookieHolders[i+1] != NULL)
						{
							strcat(pHttpRequest->request->data, ";");
							strcat(pHttpRequest->request->data, " ");
						}
					}
				}
				else
				{
					currentSize += strlen(pHttpRequest->manualCookieHolders[i]->name);
					currentSize += strlen("=");
					currentSize += strlen(pHttpRequest->manualCookieHolders[i]->value);

					if((i+1) < MANUAL_COOKIES_SIZE)
					{
						if(pHttpRequest->manualCookieHolders[i+1] != NULL)
						{
							currentSize += strlen(";");
							currentSize += strlen(" ");
						}
					}
				}
			}
		}
		else
		{
			break;
		}
	}

	//
	// And put the end of header in
	//
	if ( writing )
	{
		strcat( pHttpRequest->request->data, "\r\n" );

		return SUCCESS;
	}
	else
	{
		currentSize += strlen( "\r\n" );

		return currentSize;
	}
}

/**
 * Formulates the extra headers stipulated in the httpCreateRequest headers field
 *
 * If writing, the line is appended onto the request->data field of the HttpRequest.  If not, then 
 * the return value contains the number of bytes this will need
 *
 * @param		pHttpRequest			Pointer to an HttpRequest
 * @param		writing					Whether this function should actually write into the request
 *
 * @return		If writing - SUCCESS
 *				If not writing - the number of bytes needed
 *
 * @see			formulateRequest
 */
SE_INT			formulateExtraHeaders( HttpRequest *		pHttpRequest,
									   int					writing )
{
	int		currentSize = 0;

	//
	// And the extra headers
	//
	if ( pHttpRequest->extraHeaders != 0 )
	{
		if ( writing )
		{
			strcat( pHttpRequest->request->data, pHttpRequest->extraHeaders );
			return SUCCESS;
		}
		else
		{
			currentSize += strlen( pHttpRequest->extraHeaders );
			return currentSize;
		}
	}
	
	if ( writing )
	{
		return SUCCESS;
	}
	else
	{
		return currentSize;
	}
}

/**
 * Formulates the line of the request containing Host information.  Only gets called if this request
 * is in Http 1.1
 *
 * If writing, the line is appended onto the request->data field of the HttpRequest.  If not, then 
 * the return value contains the number of bytes this will need
 *
 * @param		pHttpRequest			Pointer to an HttpRequest
 * @param		writing					Whether this function should actually write into the request
 *
 * @return		If writing - SUCCESS
 *				If not writing - the number of bytes needed
 *
 * @see			formulateRequest
 */ 
SE_INT			formulateHost( HttpRequest *		pHttpRequest,
							   int					writing )
{
	int		currentSize = 0;

	if ( writing )
	{
		strcat( pHttpRequest->request->data, "Host: " );
		strcat( pHttpRequest->request->data, pHttpRequest->host );
		strcat(pHttpRequest->request->data, ":");
		strcat(pHttpRequest->request->data, pHttpRequest->port);
		strcat( pHttpRequest->request->data, "\r\n" );

		return SUCCESS;
	}
	else
	{
		currentSize += strlen( "Host: " );
		currentSize += strlen( pHttpRequest->host );
		currentSize += strlen(":");
		currentSize += strlen(pHttpRequest->port);
		currentSize += strlen( "\r\n" );

		return currentSize;
	}
}

/**
 * This function has two purposes.  If the writing parameter is 0, it calculates the 
 * size of the request needs for the current parameters of the HttpRequest and also
 * frees any previously formulated request.  If it is 1, it creates the request string 
 * to be used.  It does not dynamically check memory before writing, so this function
 * should always be called twice in succession, one to allocate the memory and one to
 * write into it
 *
 * @return If writing, SUCCESS.  If not writing, the size of the allocated request, or
 * -1 if memory allocation failed
 */
SE_INT			formulateRequest( SE_HANDLE *		handle,
								  HttpRequest *	pHttpRequest,
								  int				writing )
{

	HttpClient *	pHttpClient;
 
	//
	// Start current size at 1, so we have space for the '\0' at the end of the string
	//
	int currentSize;	

	EnterCriticalSection(&m_critical_section);

	currentSize = 0;

	pHttpClient = pHttpRequest->pHttpClient;

	//
	// Create the start line
	//
	currentSize += formulateStartLine( pHttpRequest, writing );
	
	currentSize += formulateHost( pHttpRequest, writing );	

	if ( ( strlen( pHttpRequest->fixedCookies ) == 0 ) &&
		 ( anyCookieMatches( handle, pHttpClient, pHttpRequest ) == 0 ) && 
		 ( getManualCookiesSize( pHttpRequest ) == 0 ) )
	{
		//
		// Then we have no cookies at all
		//
	}
	else
	{
		currentSize += formulateCookies( handle, pHttpRequest, writing );
	}

	//
	// And formulateExtraHeaders deals with those headers just copied from the capture
	//
	currentSize += formulateExtraHeaders( pHttpRequest, writing );

	//
	//  Now add in any body content
	//
	currentSize += formulateContent( pHttpRequest, writing );
		
	//
	// An extra CR_LF brings our message to an end
	//		
	if ( writing )
	{			
		LeaveCriticalSection(&m_critical_section);

		return SUCCESS;
	}		

	//
	// We need to expand the request size if the current size is greater than the request size
	//
	if ( !writing )
	{	
		while ( currentSize > pHttpRequest->request->size + 1 )
		{
			expandHolder( handle, pHttpRequest->request );
		}
	}	

	LeaveCriticalSection(&m_critical_section);

	return currentSize;
}

/**
 * Formulates the start line of the request
 *
 * If writing, the line is appended onto the request->data field of the HttpRequest.  If not, then 
 * the return value contains the number of bytes this will need
 *
 * @param		pHttpRequest			Pointer to an HttpRequest
 * @param		writing					Whether this function should actually write into the request
 *
 * @return		If writing - SUCCESS
 *				If not writing - the number of bytes needed
 *
 * @see			formulateRequest
 */
SE_INT			formulateStartLine( HttpRequest	*	pHttpRequest,
									int				writing )
{
	int currentSize = 0;

	if ( writing )
	{
		strcpy( pHttpRequest->request->data, "" );
	}

	if ( writing )
	{
		strcat( pHttpRequest->request->data, pHttpRequest->method );
		strcat( pHttpRequest->request->data, " " );
		strcat( pHttpRequest->request->data, pHttpRequest->resource	);
		strcat( pHttpRequest->request->data, " " );
		strcat( pHttpRequest->request->data, pHttpRequest->version );
		strcat( pHttpRequest->request->data, "\r\n" );

		return SUCCESS;
	}
	else
	{
		currentSize += strlen( pHttpRequest->method );
		currentSize += strlen( " " );
		currentSize += strlen( pHttpRequest->resource );
		currentSize += strlen( " " );
		currentSize += strlen( pHttpRequest->version );
		currentSize += strlen( "\r\n" );

		return currentSize;
	}
}

SE_INT			freeConnectionHolder( ConnectionHolder *		pConnectionHolder )
{

	free((void*) pConnectionHolder );
	return SUCCESS;
}


/**
 * A ConnectionHolder is a struct containing two pointers, PRNetAddr and PRHostEnt which 
 * are (relatively) high cost to create.  They only need to be created once per web
 * address, rather than for every call.  HttpClients cache these information for reuse.  This
 * function returns a ConnectionHolder for the given destination and port, either creating
 * a new one or return one from cache as appropriate
 *
 * @param		handle			The Scapa engine handle
 * @param		pHttpClient		Pointer to an HttpClient
 * @param		destination		A URL
 * @param		port			A port number (as a string)
 * @param		useSsl			Window Socket if 0, Ssl if 1
 *
 * @return		Pointer to a ConnectionHolder for this destination and port
 */
ConnectionHolder* getConnectionHolder(SE_HANDLE*	handle,
									  HttpClient*	pHttpClient,
									  char*			destination,
									  char*			port,
									  char			useSsl)
{	
	ConnectionHolder*	pConnectionHolder;

	//SE_Printf(handle, "getConnectionHolder(%s:%s)", destination, port);

	EnterCriticalSection(&m_critical_section);

	pConnectionHolder = NULL;

	if((pConnectionHolder = getExistingConnectionHolder(pHttpClient, 
														destination, 
														port,
														useSsl)) != NULL)
	{
		pConnectionHolder->m_http_error_reporting_level = pHttpClient->m_http_error_reporting_level;

		LeaveCriticalSection(&m_critical_section);

		return (pConnectionHolder);
	}	

	pConnectionHolder = createConnectionHolder(handle, 
											   pHttpClient,
											   destination, 
											   port,
											   useSsl);

	pConnectionHolder->m_http_error_reporting_level = pHttpClient->m_http_error_reporting_level;	

	LeaveCriticalSection(&m_critical_section);

	return (pConnectionHolder);
}

/**
 * Gets the number of cookies currently stored by the HttpClient
 *
 * @param		pHttpClient		Pointer to the HttpClient
 *
 * @return		The number of cookies currently being stored by the HttpClient
 */
int				getCookiesSize( HttpClient *	pHttpClient )
{
	int		count = 0;
	int		i;

	for ( i=0; i<pHttpClient->cookieJar.size; i++ )
	{
		if ( pHttpClient->cookieJar.cookies[ i ] != NULL )
		{
			count++;
		}
	}

	return count;
}

/**
 * Goes through an HttpClient's connection holders to see if there is one which has the
 * same destination and port.  If so, return it
 *
 * @param		pHttpClient				Pointer to an HttpClient
 * @param		destination				A URL.  For these purposes, any char * will do
 * @param		port					A machine port.  Ditto
 *
 * @return		Pointer to an already existing ConnectionHolder, if there is one.  Otherwise NULL
 */
ConnectionHolder *	getExistingConnectionHolder( HttpClient *	pHttpClient,
												 char *			destination,
												 char *			port,
												 char			useSsl )
{
	int		i;

	//printf("%s\n", "getExistingConnectionHolder()");
	
	for ( i=0; i<pHttpClient->connectionHolderSize; i++ )
	{
		//printf("getExistingConnectionHolder() - iteration %d\n", i);

		if ( pHttpClient->connectionHolders[ i ] == NULL )
		{
			//
			// Couldn't find an existing connection holder, so return null
			//
			return NULL;
		}

		if ( ( !strcmp( destination, pHttpClient->connectionHolders[ i ]->destination ) ) && 
			 ( !strcmp( port, pHttpClient->connectionHolders[ i ]->port ) ) &&
			 ( pHttpClient->connectionHolders[ i ]->used == 0 ) &&
			 ( pHttpClient->connectionHolders[ i ]->useSsl == useSsl ))
		{
			if(	(pHttpClient->connectionHolders[i]->open == 1)
				&&
				(pHttpClient->connectionHolders[i]->m_enable_nagle_algorithm != pHttpClient->m_enable_nagle_algorithm))
			{
				continue;
			}

			//check if the connection is still open.
			if(pHttpClient->connectionHolders[i]->open == 1)
			{
				//add to the transaction number.
				pHttpClient->connectionHolders[i]->m_transaction_number++;
			}

			pHttpClient->connectionHolders[ i ]->used = 1;

			return pHttpClient->connectionHolders[ i ];
		}
		else
		{
			//
			// Keep on looking
			//
		}
	}

	return NULL;
}

/**
 * Tries to find a finished (ie had httpDestroyRequest run on it) HttpRequest, and returns a
 * pointer to it.  Sets used equal to 1 before returning, so indicating it's now being used
 * XXX this function is not thread-safe
 *
 * @param			handle			Pointer to the Scapa engine handle
 * @param			pHttpClient		Pointer to an HttpClient
 *
 * @return			Pointer to a newly available HttpRequest if one could be found, NULL otherwise
 */
HttpRequest *	getExistingHttpRequest( SE_HANDLE *		handle,
										HttpClient *	pHttpClient )
{
	int		i;
	HttpRequest *	pHttpRequest = NULL;


	for ( i=0; i<pHttpClient->requestSet->size; i++ )
	{


		if ( pHttpClient->requestSet->requests[ i ] == NULL )
		{


			//
			// There are no more possibilities
			//
			break;
		}



		if ( pHttpClient->requestSet->requests[ i ]->used == 0 )
		{


			//
			// We have found a request which is not currently being used, so claim it asap
			//
			pHttpClient->requestSet->requests[ i ]->used = 1;
			return pHttpClient->requestSet->requests[ i ];
		}
	}


	return NULL;
}

/**
 * Gets an HttpRequest (either by creating or reusing), and initialises its fields
 *
 * @param		handle			Pointer to the Scapa engine handle
 * @param		pHttpClient		Pointer to an HttpClient
 *
 * @return		Pointer to a ready-for-use HttpRequest.  NULL if allocation failed in anyway
 */
HttpRequest *	getHttpRequest( SE_HANDLE *	handle,
								HttpClient *	pHttpClient )
{
	HttpRequest *	pHttpRequest = NULL;
	int				i;

	pHttpRequest = getExistingHttpRequest( handle, pHttpClient );
	if ( pHttpRequest == NULL )
	{
		pHttpRequest = createHttpRequest( handle );	
		if ( pHttpRequest == NULL )
		{
			SE_Printf( handle, "%s", "getHttpRequest - failed to create new request, abandoning..." );

			printf("getHttpRequest(): failed to create new request, abandoning\n");

			return NULL;
		}

		addRequestToClient( handle, pHttpRequest, pHttpClient );
	}

	//
	// Make our pointers null
	//
	pHttpRequest->version = NULL;
	pHttpRequest->resource = NULL;
	pHttpRequest->port = NULL;
	pHttpRequest->method = NULL;
	pHttpRequest->pseudoApiDesc = NULL;
	pHttpRequest->host = NULL;
	pHttpRequest->fixedCookies = NULL;
	pHttpRequest->extraHeaders = NULL;
	pHttpRequest->content = NULL;
	pHttpRequest->content_se_string = NULL;

	pHttpRequest->total_request_string_size = 0;
	pHttpRequest->total_content_string_size = 1;
	pHttpRequest->decoded_bad_xml_chars = FALSE;
	pHttpRequest->decoded_content = NULL;
	pHttpRequest->decoded_bad_xml_chars_add_success = FALSE;
	pHttpRequest->decoded_content_add_success = NULL;
	pHttpRequest->decoded_bad_xml_chars_add_failure = FALSE;
	pHttpRequest->decoded_content_add_failure = NULL;

	pHttpRequest->bytesSoFar = 0;
	pHttpRequest->requiredBytes = 0;

	//
	// Get the default banking value from the http client
	//
	pHttpRequest->banking = pHttpClient->banking;

	pHttpRequest->bodyStarts = -1;
	pHttpRequest->content = NULL;

	//
	// Remove any success or failure strings (don't free them, as they are strings handled
	// by the Scapa engine
	//
	for ( i=0; i<pHttpRequest->successes.size; i++ )
	{
		pHttpRequest->successes.strings[ i ] = NULL;
	}

	for ( i=0; i<pHttpRequest->failures.size; i++ )
	{
		pHttpRequest->failures.strings[ i ] = NULL;
	}
	

	return pHttpRequest;
}

/**
 * Gets the number of manual cookies which have been added to this request
 *
 * @param		pHttpRequest			Pointer to the HttpRequest
 *
 * @return		The number of manual cookes which have been added to this request
 */
SE_INT getManualCookiesSize(HttpRequest* pHttpRequest)
{
	int i = 0;
	int count = 0;

	for(i=0; i<MANUAL_COOKIES_SIZE; i++)
	{
		if(pHttpRequest->manualCookieHolders[i] != NULL)
		{
			if(	(pHttpRequest->manualCookieHolders[i]->name != NULL)
				&&
				(pHttpRequest->manualCookieHolders[i]->value != NULL))
			{
				count++;
			}
		}
		else
		{
			break;
		}
	}	

	return (count);
}

/**
 * Handles the receiving of data for a chunked connection
 *
 * @param		handle				Pointer to the Scapa engine handle
 * @param		pHttpRequest		Pointer to the HttpRequest being run
 * @param		pConnectionHolder	Pointer to the ConnectionHolder being used for the socket
 *
 * @return		SUCCESS if all the data is read correctly (doesn't matter if the return is an Http
 *				error code.  FAILURE otherwise
 */
SE_INT handleChunkedConnection(SE_HANDLE *handle, char *methodDesc, LogData logData, HttpRequest *pHttpRequest, ConnectionHolder *pConnectionHolder)
{
	int		chunkSize = -1;
	BOOL	need_to_read_data = TRUE;

	//OK. let's do a check if anything has been read into the response body.

	if(strlen(pHttpRequest->responseBody->data) > 0)
	{
		//yup. there's something there.

		//look for "\n".

		if(strstr(pHttpRequest->responseBody->data, "\n") == NULL)
		{
			//nope, it's not there so we do need to read some more data.

			need_to_read_data = TRUE;
		}
		else
		{
			//yup. we have at least the chunk size in the response body.
			//don't try to read anymore data at this point.

			need_to_read_data = FALSE;
		}
	}

	//
	// The body may already have some data in it, but if it doesn't we need to do an initial
	// read.  We use 12 here because much less might mean we won't have got the whole of the chunk
	// number.  It's difficult to believe that the chunk number would have more than 11 digits.
	// And it's equally difficult to believe that a complete chunked message would have 
	// anything like as little as 12 characters
	//
	//if ( pHttpRequest->responseBody->used < 12 )
	//{

	if(need_to_read_data == TRUE)
	{
		while(need_to_read_data == TRUE)
		{
			if (receiveData(handle, methodDesc, logData,
							pHttpRequest->pHttpClient,
							pHttpRequest->responseBody, 
							pConnectionHolder,
							0) < 0)
			{
				return FAILURE;
			}

			//OK. let's do a check if anything has been read into the response body.

			if(strlen(pHttpRequest->responseBody->data) > 0)
			{
				//yup. there's something there.

				//look for "\n".

				if(strstr(pHttpRequest->responseBody->data, "\n") == NULL)
				{
					//nope, it's not there so we do need to read some more data.

					need_to_read_data = TRUE;
				}
				else
				{
					//yup. we have at least the chunk size in the response body.
					//don't try to read anymore data at this point.

					need_to_read_data = FALSE;
				}
			}
		}
	}

	//}


	//
	// Just make sure our cursor is at zero
	//
	pHttpRequest->responseBody->cursor = 0;

	//
	// We want to keep going through this loop until we come across a chunk with a size of zero,
	// which is our exit condition
	//
	for ( ; ; )
	{

		

		

		//
		// Find out how big our current chunk is.  This first byte of this chunk should be the
		// bytes in the response body data array pointed to by the cursor int
		//
		if ( readChunkSize( handle, pHttpRequest->responseBody, &chunkSize ) == FAILURE )
		{
			return FAILURE;
		}

		if ( chunkSize == 0 )
		{
			//
			// If we get here then we have come across the final 0 which indicates that no more
			// chunks are to come
			//
			return SUCCESS;
		}

		
	
		//
		// If here, our chunk is not zero and we have to scroll through our chunk
		//
		if ( scrollThroughChunk( handle, pHttpRequest->responseBody, chunkSize ) == FAILURE )
		{
			int retVal;

			

			//
			// If the amount of data we have received so far is less than the amount indicated
			// by the current chunk size, then we have to do another read
			//
			retVal = receiveData( handle, methodDesc, logData,
								  pHttpRequest->pHttpClient,
								  pHttpRequest->responseBody, 
								  pConnectionHolder,
								  0);

			if ( retVal < 0 )
			{
				return FAILURE;
			}
			else
			{
				//
				// this is fine
				//
			}
		
			
		}
	}

	return SUCCESS;	
}


/**
 *	Handles the complete connection between client and server, which includes the initial send,
 *	determination of correct connection type, closing of socket, printing of response.
 *
 *	@param handle					The Scapa engine handle.
 *	@param pHttpClient				Pointer to the HttpClient.
 *	@param pHttpRequest				Pointer to the HttpRequest to be sent (assumed to be already formulated).
 *	@param pConnectionHolder		Pointer an open ConnectionHolder (can be Winsock or SSL).
 *	@return SUCCESS / FAILURE		SUCCESS if everything works,
 *									FAILURE otherwise. Error messages may be SE_Printf'ed.
 */ 
SE_INT handleConnection(SE_HANDLE*			handle,
						char*				methodDesc,
						LogData	logData,
						HttpClient*			pHttpClient,
						HttpRequest*		pHttpRequest,
						ConnectionHolder*	pConnectionHolder)
{
	int		firstTime = 1;
	int		connectionType = -1;
	int		entityType = ENTITY_UNKNOWN;	
	int		numBytes = 0;	
	int		keep_alive_response = 0;
	int		close_response = 0;

	numBytes = PR_Send(pConnectionHolder->connectionSocket.sslSocket, pHttpRequest->request->data, pHttpRequest->total_request_string_size, 0, PR_SecondsToInterval(pHttpClient->timeout));

	if(numBytes <= 0)
	{
		if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
			Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Send() failed");

		closeConnection(handle, methodDesc, logData, pConnectionHolder);

		return (FAILURE);
	}

	if(receiveHeader(handle, methodDesc, logData, pHttpRequest, pConnectionHolder) != SUCCESS)
	{			
		closeConnection(handle,  methodDesc, logData, pConnectionHolder);

		return (FAILURE);
	}

	// We now have the header. we determine the entity type to find out how we should proceed from here.	
	entityType = determineEntityType(handle, methodDesc, logData, pHttpRequest);		

	if(entityType == ENTITY_CONTENT_LENGTH) //if the entityType is ENTITY_CONTENT_LENGTH, this means we know exactly how many bytes to expect from the server.		
	{		
		if(handleContentLength(handle, methodDesc, logData, pHttpRequest, pConnectionHolder) != SUCCESS)
		{
			closeConnection(handle, methodDesc, logData, pConnectionHolder);

			return (FAILURE);
		}
	}
	else if (entityType == ENTITY_CHUNKED)
	{		
		if(handleChunkedConnection( handle, methodDesc, logData, pHttpRequest, pConnectionHolder) != SUCCESS)
		{
			closeConnection(handle, methodDesc, logData, pConnectionHolder);

			return (FAILURE);
		}//if.		
	}		 
	else if(entityType == ENTITY_NO_BODY)
	{				
		//we are done here.		
	}
	else if(entityType == ENTITY_UNKNOWN)
	{				
		//it may sound like we are unlikely to get here, but this means that there was no indication
		//in the returned header of what type of connection to use.  If our capture uses http 1.0,
		//we will always be here. The standard behaviour is to keep reading until the server
		//closes the connection.		
		if(handleUnknownConnection(handle, methodDesc, logData, pHttpRequest, pConnectionHolder) != SUCCESS)
		{
			closeConnection(handle, methodDesc, logData, pConnectionHolder);

			return (FAILURE);
		}//if.
		
	}//if/else.

	//if there is a "Connection: Keep-Alive" or "Proxy-Connection: Keep-Alive"
	//header in the response then try to keep the connection alive.	
	keep_alive_response = keepConnectionAlive(handle, 
											  pHttpRequest->responseHeader->data);

	//if the response should keep alive then do so.
	if(keep_alive_response == 0)
	{
		close_response = keepConnectionClose(handle, 
											 pHttpRequest->responseHeader->data);

		if(close_response == 0)
		{
			if(	((((char)pHttpRequest->responseHeader->data[0]) == ((char)'H')) || (((char)pHttpRequest->responseHeader->data[0]) == ((char)'h')))
				&&
				((((char)pHttpRequest->responseHeader->data[1]) == ((char)'T')) || (((char)pHttpRequest->responseHeader->data[1]) == ((char)'t')))
				&&
				((((char)pHttpRequest->responseHeader->data[2]) == ((char)'T')) || (((char)pHttpRequest->responseHeader->data[2]) == ((char)'t')))
				&&
				((((char)pHttpRequest->responseHeader->data[3]) == ((char)'P')) || (((char)pHttpRequest->responseHeader->data[3]) == ((char)'p')))
				&&
				(((char)pHttpRequest->responseHeader->data[4]) == ((char)'/'))
				&&
				(((char)pHttpRequest->responseHeader->data[5]) == ((char)'1'))
				&&
				(((char)pHttpRequest->responseHeader->data[6]) == ((char)'.'))
				&&
				(((char)pHttpRequest->responseHeader->data[7]) == ((char)'1'))
				&&
				(((char)pHttpRequest->responseHeader->data[8]) == ((char)' '))
				)
			{
				close_response = 0;
			}
			else
			{
				close_response = 1;
			}
		}

		if(close_response == 1)
		{
			//close the connection.
			closeConnection(handle, methodDesc, logData, pConnectionHolder);

			return (KEEP_ALIVE_CLOSE);
		}
		else
		{
			//keep_alive the connection.
			pConnectionHolder->used = 0;
		}
	}
	else
	{
		//keep_alive the connection.
		pConnectionHolder->used = 0;
	}	

	return (SUCCESS); 

}//function.


/**
 * To be used where a "Content-length:" has been found in the response header.  We just keep
 * reading until we have read enough bytes
 *
 * @param			handle				The Scapa engine handle
 * @param			pHttpRequest		Pointer to an HttpRequest
 * @param			pConnectionHolder	Pointer to a ConnectionHolder
 *
 * @return			SUCCESS, unless there was an error during the receive, in which case FAILURE
 */
SE_INT handleContentLength(SE_HANDLE *handle, char *methodDesc, LogData logData, HttpRequest *pHttpRequest, ConnectionHolder *pConnectionHolder)
{
	// Keep reading bytes until we have read the required number
	while (pHttpRequest->responseBody->used < pHttpRequest->requiredBytes)
	{
		if (receiveData(handle, methodDesc, logData, pHttpRequest->pHttpClient, pHttpRequest->responseBody, pConnectionHolder, 0) < 0)
			return FAILURE;
	}

	return SUCCESS;
}

/**
 * Called when the header has given no indication of what sort of connection is being used.  Our 
 * default behaviour is to keep reading from the socket until the server closes it
 *
 * @param		handle				The Scapa engine handle
 * @param		pHttpRequest		Pointer to an Http Request
 * @param		pConnectionHolder	Pointer to the connection holder to be used
 * @param		callingFunction		The name of the connector function which called this
 *
 * @return		SUCCESS if everything goes to plan
 *				FAILURE if there was an error during the read process
 */
SE_INT handleUnknownConnection(SE_HANDLE *handle, char *methodDesc, LogData logData, HttpRequest *pHttpRequest, ConnectionHolder *pConnectionHolder)
{
	for ( ; ; )
	{
		int bytesRead;		

		//The NSPR function "PR_Recv" returns: 
		//0 for connection closed,
		//negative for failure,
		//positive for OK (number of bytes read).
		
		//The call below to "receiveData" will call "PR_Recv"
		//which will block until one of the above values is returned.		

		//The Winsock function "recv" is the same for non-secure HTTP.

		//If 0 is returned from the call to "receiveData"
		//below then just return "SUCCESS".
		//Close the "ConnectionHolder" as it cannot be reused even
		//though we are returning "SUCCESS".

		//This function ("handleUnknownConnection") will handle cases where the
		//server returns the HTTP header(s) "Connection: close" and/or
		//"Proxy-Connection: close" which is the server's way of telling the client
		//that it will not reuse this connection. Basically the client should
		//read all it can and close the connection. In these cases the server
		//tends not to bother including HTTP headers such as "Content-Length"
		//to indicate the size of the response body.

		bytesRead = receiveData( handle, methodDesc, logData,
								 pHttpRequest->pHttpClient,
								 pHttpRequest->responseBody, 
								 pConnectionHolder,
								 1);

		if ( bytesRead < 0 )
		{
			//Failure.			
			return (bytesRead);			
		}
		else if ( bytesRead == 0 )
		{
			//Connection closed.
			closeConnection(handle, methodDesc, logData,	pConnectionHolder);

			return (SUCCESS);
		}
		else
		{
			//
			// Keep going round, there should be more to come
			//
		}
	}

	return SUCCESS;
}

/**
 * Determines whether the input destination is in ip format (it could also be a web address)
 *
 * @param		destination		The address to be investigated
 *
 * @return		SUCCESS or FAILURE, appropriately
 */
SE_INT			isIPAddress( char * destination )
{
	//
	// The format of an ip address is 999.999.999.999(:99999).  
	//
	int * cursor;
	cursor = malloc( sizeof( int ) );


	*cursor = 0;

	for ( ; ; )
	{		

		if ( !consume256( destination, cursor ) )
		{
			free((void*) cursor );
			return FAILURE;
		}

		if ( !consumeChar( destination, cursor, '.' ) )
		{
			free((void*) cursor );
			return FAILURE;
		}
		
		if ( !consume256( destination, cursor ) )
		{
			free((void*) cursor );
			return FAILURE;
		}

		if ( !consumeChar( destination, cursor, '.' ) )
		{
			free((void*) cursor );
			return FAILURE;
		}
		
		if ( !consume256( destination, cursor ) )
		{
			free((void*) cursor );
			return FAILURE;
		}

		if ( !consumeChar( destination, cursor, '.' ) )
		{
			free((void*) cursor );
			return FAILURE;
		}
		
		if ( !consume256( destination, cursor ) )
		{
			free((void*) cursor );
			return FAILURE;
		}

		break;
	}

	free((void*) cursor );
	return SUCCESS;
}

/**
 * Looks for Set-Cookie responses in the request, and adds them to the httpClient
 * 
 * @param		handle			The Scapa engine handle
 * @param		pHttpClient		Pointer to an HttpClient
 * @param		pHttpRequest	Pointer to an HttpRequest
 *
 * @return		SUCCESS, unless there is a memory allocation failure or unexpectedly no
 * end to the header in the response, in which case FAILURE
 */ 
SE_INT			lookForCookies( SE_HANDLE *			handle,
							    HttpClient *		pHttpClient,
								HttpRequest *		pHttpRequest )
{
	char *	headerSoFar;
	char *	temp;
	
	
	//
	// Now we can look for occurances of Set-Cookie: in the header
	//
	headerSoFar = pHttpRequest->responseHeader->data;
	for ( ; ; )
	{

		

		

		temp = strstr( headerSoFar, "Set-Cookie:" );
		if ( temp == NULL )
		{
			temp = strstr( headerSoFar, "Set-cookie:" );
			if ( temp == NULL )
			{
				break;
			}
		}

		

		headerSoFar = temp;

		//
		// OK, we've found a cookie, now we have to process it.
		//
		if ( addCookieToJar( handle, 
							 pHttpClient, 
							 pHttpRequest->host,
							 headerSoFar ) != SUCCESS )
		{
			return FAILURE;
		}

		

		//
		// By adding one to headersSoFar, we will go beyond the current set cookie, ready
		// to look for another
		//
		headerSoFar++;
	}

	return SUCCESS;
}


/**
 *	Makes sure that the socket held by the connection holder is ready for action.
 *
 *	@param handle					The Scapa engine handle.
 *	@param pConnectionHolder		Pointer to a ConnectionHolder.
 *	@return SUCCESS / FAILURE		SUCCESS if success, FAILURE if failure.
 */
SE_INT prepareSocket(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpClient* pHttpClient, ConnectionHolder* pConnectionHolder, HttpRequest* pHttpRequest)
{
	EnterCriticalSection(&m_critical_section);
		
	//use NSPR and NSS.
	
	//if the connection holder has an open socket connection.
	if((pConnectionHolder->connectionSocket.sslSocket != NULL))
	{
		LeaveCriticalSection(&m_critical_section);

		//yes it does.
		return (SUCCESS);			
	}

	//create a new NSPR socket.		
	if(createNsprSocket( handle, methodDesc, logData, pHttpClient, pConnectionHolder, pHttpRequest) != SUCCESS)
	{		
		freeupCloseConnectionHolder(handle, pConnectionHolder);

		LeaveCriticalSection(&m_critical_section);

		return (FAILURE);
	}//if.			

	pHttpClient->m_client_connection_number++;
	pConnectionHolder->m_connection_number = pHttpClient->m_client_connection_number;
	pConnectionHolder->m_transaction_number = 1;

	LeaveCriticalSection(&m_critical_section);

	return (SUCCESS);

}//function.


/**
 * Debugging function.  Prints cookie information
 *
 * @param		pCookie		Pointer to a Cookie
 */
void			printCookie( Cookie * pCookie )
{
	EnterCriticalSection(&m_print_critical_section);

	printf( "********* Beginning printCookie ************\n" );
	printf( "Name -%s-\n", pCookie->name );
	printf( "Value -%s-\n", pCookie->value );
	printf( "Date -%s-\n", pCookie->date );
	printf( "Domain -%s-\n", pCookie->domain );
	printf( "Expires -%s-\n", pCookie->expires );
	printf( "Path -%s-\n", pCookie->path );
	printf( "Secure -%d-\n", pCookie->secure );
	printf( "*********** Finish printCookie *************\n" );

	LeaveCriticalSection(&m_print_critical_section);
}

/**
 * Prints a string description of an http error into a given char array.  To receive the full
 * text of any possible Http error, the char array size should be 32
 *
 * @param array		A char array
 * @param size		The size of the char array
 * @param httpError	The http error
 */
void			printHttpStatus( char * array, int size, int httpStatus )
{
	switch ( httpStatus )
	{
		case 100:
		{
			strncpy( array, "Continue", size - 1 );
			return;
		}
		case 101:
		{
			strncpy( array, "Switching Protocols", size - 1 );
			return;
		}
		case 200:
		{
			strncpy( array, "OK", size - 1 );
			return;
		}
		case 201:
		{
			strncpy( array, "Created", size - 1 );
			return;
		}
		case 202:
		{
			strncpy( array, "Accepted", size - 1 );
			return;
		}
		case 203:
		{
			strncpy( array, "Non-Authoritative Information", size - 1 );
			return;
		}
		case 204:
		{
			strncpy( array, "No Content", size - 1 );
			return;
		}
		case 205:
		{
			strncpy( array, "Reset Content", size - 1 );
			return;
		}
		case 206:
		{
			strncpy( array, "Partial Content", size - 1 );
			return;
		}
		case 300:
		{
			strncpy( array, "Multiple Choices", size - 1 );
			return;
		}
		case 301:
		{
			strncpy( array, "Moved Permanently", size - 1 );
			return;
		}
		case 302:
		{
			strncpy( array, "Found", size - 1 );
			return;
		}
		case 303:
		{
			strncpy( array, "See Other", size - 1 );
			return;
		}
		case 304:
		{
			strncpy( array, "Not Modified", size - 1 );
			return;
		}
		case 305:
		{
			strncpy( array, "Use Proxy", size - 1 );
			return;
		}
		case 307:
		{
			strncpy( array, "Temporary Redirect", size - 1 );
			return;
		}
		case 400:
		{
			strncpy( array, "Bad Request", size - 1 );
			return;
		}
		case 401:
		{
			strncpy( array, "Unauthorized", size - 1 );
			return;
		}
		case 402:
		{
			strncpy( array, "Payment Required", size - 1 );
			return;
		}
		case 403:
		{
			strncpy( array, "Forbidden", size - 1 );
			return;
		}
		case 404:
		{
			strncpy( array, "Not Found", size - 1 );
			return;
		}
		case 405:
		{
			strncpy( array, "Method Not Allowed", size - 1 );
			return;
		}
		case 406:
		{
			strncpy( array, "Not Acceptable", size - 1 );
			return;
		}
		case 407:
		{
			strncpy( array, "Proxy Authentication Required", size - 1 );
			return;
		}
		case 408:
		{
			strncpy( array, "Request Timeout", size - 1 );
			return;
		}
		case 409:
		{
			strncpy( array, "Conflict", size - 1 );
			return;
		}
		case 410:
		{
			strncpy( array, "Gone", size - 1 );
			return;
		}
		case 411:
		{
			strncpy( array, "Length Required", size - 1 );
			return;
		}
		case 412:
		{
			strncpy( array, "Precondition Failed", size - 1 );
			return;
		}
		case 413:
		{
			strncpy( array, "Request Entity Too Large", size - 1 );
			return;
		}
		case 414:
		{
			strncpy( array, "Request URI Too Long", size - 1 );
			return;
		}
		case 415:
		{
			strncpy( array, "Unsupported Media Type", size - 1 );
			return;
		}
		case 416:
		{
			strncpy( array, "Requested Range Not Satisfiable", size - 1 );
			return;
		}
		case 417:
		{
			strncpy( array, "Expectation FAiled", size - 1 );
			return;
		}
		case 500:
		{
			strncpy( array, "Internal Server Error", size - 1 );
			return;
		}
		case 501:
		{
			strncpy( array, "Not Implemented", size - 1 );
			return;
		}
		case 502:
		{
			strncpy( array, "Bad Gateway", size - 1 );
			return;
		}
		case 503:
		{
			strncpy( array, "Service Unavailable", size - 1 );
			return;
		}
		case 504:
		{
			strncpy( array, "Gateway Timeout", size - 1 );
			return;
		}
		case 505:
		{
			strncpy( array, "HTTP Version Not Supported", size - 1 );
			return;
		}
		default :
		{
			strncpy( array, "Unknown HTTP Error", size - 1 );
			return;
		}
	}
}

SE_INT printString(SE_HANDLE* handle,
				   SE_STRING* text)
{
	int a = 0;
	BOOL bad_char = FALSE;	
	
	if(strstr(text->data, "__SCAPA_STRING_TO_FILE__\r\n") != NULL)
	{
		int rtn = -1;

		if((rtn=writeStringToFile(handle, text->data)) != SUCCESS)
		{
			char* p_err_msg = "writeStringToFile(): Error.";
			printf("%s\n",
				   p_err_msg);
			SE_Printf(handle,
					  "%s", 
					  p_err_msg);						
			return (rtn);
		}
	}

	EnterCriticalSection(&m_print_critical_section);
	
	printf("\nprintString(): [");

	for(a=0; a<((text->size)-1); ++a)
	{				
		if( ((((unsigned char)text->data[a]) < 32) 
			 ||
			 (((unsigned char)text->data[a]) > 126))
			 &&
			 (((unsigned char)text->data[a]) != 10)
			 &&
			 (((unsigned char)text->data[a]) != 13)
			)
		{			
			bad_char = TRUE;			
		}		
		else
		{
			printf("%c", ((unsigned char)text->data[a]));			
		}				
	}	

	printf("]\n");		

	if(bad_char == TRUE)
	{
		printf("<<<<<The string shown above contains non-ASCII characters. ");
		printf("These have not been displayed.>>>>>");
		printf("\n");
	}	

	printf("\n");
	
	SE_Printf(handle,
			  "[info]%s",
			  text->data);

	LeaveCriticalSection(&m_print_critical_section);

	return (SUCCESS);
}

SE_INT writeStringToFile(SE_HANDLE*		handle,
						 char*			text)
{	
	char*			start = NULL;
	char*			end = NULL;
	char*			substring = NULL;
	char*			p_file_name = NULL;
	unsigned int	a = 0;
	BOOL			append = FALSE;
	FILE*			p_file = NULL;
	unsigned int	max_length = 0;

	if(text == NULL)
	{
		char* p_err_msg = "writeStringToFile(): \"text\" was NULL.";

		SE_Printf(handle,"%s", 
				  p_err_msg);

		printf(p_err_msg);
		printf("\n");

		return (ERROR_WRITE_STRING_TO_FILE);
	}
	
	max_length = strlen(text)+1;

	//The whole string looks like:
	//
	//	"__SCAPA_STRING_TO_FILE__\r\n"
	//	"[FILE_URI]\r\n"
	//	"[TRUE/FALSE]\r\n"
	//	"[STRING]\0"

	start = strstr(text, "__SCAPA_STRING_TO_FILE__\r\n");

	for(a=0; a<strlen("__SCAPA_STRING_TO_FILE__\r\n"); a++)
	{
		if(a == max_length)
		{
			char* p_err_msg = "writeStringToFile(): Error processing string. Max length reached.";

			SE_Printf(handle,"%s", 
					  p_err_msg);

			printf(p_err_msg);
			printf("\n");

			return (ERROR_WRITE_STRING_TO_FILE);
		}

		start++;
	}

	if(a == max_length)
	{
		char* p_err_msg = "writeStringToFile(): Error processing string. Max length reached.";

		SE_Printf(handle,"%s", 
				  p_err_msg);

		printf(p_err_msg);
		printf("\n");

		return (ERROR_WRITE_STRING_TO_FILE);
	}

	//This is the start of the file URI.
	substring = start;

	a = 0;

	while((strncmp(start, "\r\n", 2)) != 0)
	{
		if(a == max_length)
		{
			char* p_err_msg = "writeStringToFile(): Error processing string. Max length reached.";

			SE_Printf(handle,"%s", 
					  p_err_msg);

			printf(p_err_msg);
			printf("\n");			

			return (ERROR_WRITE_STRING_TO_FILE);
		}

		start++;
		a++;
	}

	if(a == max_length)
	{
		char* p_err_msg = "writeStringToFile(): Error processing string. Max length reached.";

		SE_Printf(handle,"%s", 
				  p_err_msg);

		printf(p_err_msg);
		printf("\n");					

		return (ERROR_WRITE_STRING_TO_FILE);
	}

	p_file_name = (char*)malloc((a * sizeof(char))+1);

	//This is the new string for the file name.
	strncpy(p_file_name, substring, a);
	p_file_name[a] = '\0';

	start++;

	if((a+1) == max_length)
	{
		char* p_err_msg = "writeStringToFile(): Error processing string. Max length reached.";

		SE_Printf(handle,"%s", 
				  p_err_msg);

		printf(p_err_msg);
		printf("\n");					

		return (ERROR_WRITE_STRING_TO_FILE);
	}

	start++;

	//This is the start of the TRUE/FALSE.
	substring = start;

	if((strstr(substring, "TRUE\r\n") != NULL) || (strstr(substring, "true\r\n") != NULL))
	{
		append = TRUE;
	}
	else
	{
		if((strstr(substring, "FALSE\r\n") == NULL) && (strstr(substring, "false\r\n") == NULL))
		{
			char* p_err_msg = "writeStringToFile(): Append option (TRUE/FALSE) not found in string.";

			SE_Printf(handle,"%s", 
					  p_err_msg);

			printf(p_err_msg);
			printf("\n");						

			return (ERROR_WRITE_STRING_TO_FILE);
		}

		append = FALSE;
	}

	a = 0;

	while((strncmp(start, "\r\n", 2)) != 0)
	{
		if(a == max_length)
		{
			char* p_err_msg = "writeStringToFile(): Error processing string. Max length reached.";

			SE_Printf(handle,"%s", 
					  p_err_msg);

			printf(p_err_msg);
			printf("\n");						

			return (ERROR_WRITE_STRING_TO_FILE);
		}

		start++;
		a++;
	}

	if(a == max_length)
	{
		char* p_err_msg = "writeStringToFile(): Error processing string. Max length reached.";

		SE_Printf(handle,"%s", 
				  p_err_msg);

		printf(p_err_msg);
		printf("\n");

		return (ERROR_WRITE_STRING_TO_FILE);
	}

	start++;

	if((a+1) == max_length)
	{
		char* p_err_msg = "writeStringToFile(): Error processing string. Max length reached.";

		SE_Printf(handle,"%s", 
				  p_err_msg);

		printf(p_err_msg);
		printf("\n");					

		return (ERROR_WRITE_STRING_TO_FILE);
	}

	start++;

	//This is the start of the string to write to file.
	substring = start;

	if(append != TRUE)	
	{
		//Check if file exists.
		if((_access(p_file_name, 00)) == 0)
		{
			char* p_err_msg = "writeStringToFile(): File [%s] already exists (don't append mode).";

			SE_Printf(handle,
					  p_err_msg,
					  p_file_name);

			printf(p_err_msg,
				   p_file_name);
			printf("\n");

			free((void*)p_file_name);
			return (ERROR_WRITE_STRING_TO_FILE);
		}
	}
	
	if(append == TRUE)
	{
		//Open file.
		if((p_file=fopen(p_file_name, "a+")) == NULL)
		{
			char* p_err_msg = "writeStringToFile(): Can't open file [%s] (append mode).";

			SE_Printf(handle,
					  p_err_msg,
					  p_file_name);

			printf(p_err_msg,
				   p_file_name);
			printf("\n");

			free((void*)p_file_name);
			return (ERROR_WRITE_STRING_TO_FILE);
		}
	}
	else
	{
		//Open file.
		if((p_file=fopen(p_file_name, "w")) == NULL)
		{
			char* p_err_msg = "writeStringToFile(): Can't open file [%s] (don't append mode).";

			SE_Printf(handle,
					  p_err_msg,
					  p_file_name);

			printf(p_err_msg,
				   p_file_name);
			printf("\n");

			free((void*)p_file_name);
			return (ERROR_WRITE_STRING_TO_FILE);
		}
	}

	//Write to file.
	if((fprintf(p_file, substring)) < 0)
	{
		char* p_err_msg = "writeStringToFile(): Error writing to file [%s].";

		SE_Printf(handle,
				  p_err_msg,
				  p_file_name);

		printf(p_err_msg,
			   p_file_name);
		printf("\n");

		free((void*)p_file_name);
		return (ERROR_WRITE_STRING_TO_FILE);
	}

	//Close file.
	if((fclose(p_file)) == EOF)
	{
		char* p_err_msg = "writeStringToFile(): Error closing file [%s].";

		SE_Printf(handle,
				  p_err_msg,
				  p_file_name);

		printf(p_err_msg,
			   p_file_name);
		printf("\n");

		free((void*)p_file_name);
		return (ERROR_WRITE_STRING_TO_FILE);
	}
	
	free((void*)p_file_name);

	return (SUCCESS);
}

/**
 * Reads the value of the current chunk, and stores it in size parameter.  This function 
 * presupposes that the pHolder->cursor is pointing to the first byte of the chunk value.  Having
 * read the chunk size, the cursor is advanced through to the first point of the data
 *
 * @param		handle				The Scapa engine handle
 * @param		pHolder				Pointer to the holder containing the data
 * @param		size				Pointer to an int, used for storing the chunk size
 *
 * @return		SUCCESS
 */
SE_INT			readChunkSize( SE_HANDLE *			handle,
							   Holder *				pHolder,
							   int *				size )
{
	char *		chunkString;
	long		chunkSizeLong;

	//
	// Create a char * pointing to the place where our chunk size starts
	//
	chunkString = pHolder->data + pHolder->cursor;

	if(strlen(chunkString) <= 0)
	{
		return (FAILURE);
	}	

	//
	// This should be a hex number, so use strtol with 16 and write the size into a long
	//
	chunkSizeLong = strtol( chunkString , NULL, 16 );

	*size = (int) chunkSizeLong;

	return SUCCESS;

}

/**
 * Standard data reception function.  Hives all work off to receiveSslData or receiveWindowsData,
 * as appropriate
 *
 * @see			receiveSslData
 * @see			receiveWindowsData
 *
 * @param		handle				The Scapa engine handle
 * @param		pHttpClient			Pointer to an HttpClient
 * @param		pHolder				Pointer to a Holder.  Typically, this would be pHttpRequest->responseBody
 * @param		pConnectionHolder	Pointer to an active ConnectionHolder
 *
 * @return		The number of bytes read if the read succeeds
 *				Error codes (all are defined as negative)
 *				RECEIVE_IOCTL_SOCKET_ERROR - unable to determine the amount of data that could be read
 *				RECEIVE_MALLOC_ERROR - memory allocation failure during the reading process
 *				RECEIVE_SOCKET_ERROR - there was a socket read failure
 *				RECEIVE_TIMEOUT - there was a timeout during the read process
 */
SE_INT receiveData( SE_HANDLE *handle, char *methodDesc, LogData logData, HttpClient *pHttpClient, Holder *pHolder, ConnectionHolder * pConnectionHolder, int unknown)
{
	return receiveSslData(handle, methodDesc, logData, pHttpClient, pHolder, pConnectionHolder, unknown);
}

/**
 * Reads enough information from the connection in order to have the entire header, which is
 * stored in the request's response header.  Any extra data read is stored in the request's
 * response body
 *
 * @param		handle				The Scapa engine handle
 * @param		pHttpRequest		Pointer to an HttpRequest
 * @param		pConnectionHolder	Pointer to the connection holder being used to do the read
 *
 * @return		FAILURE if a receive failed, or there was a memory allocation error
 *				SUCCESS otherwise
 */
SE_INT receiveHeader(SE_HANDLE *handle, char *methodDesc, LogData logData, HttpRequest *pHttpRequest, ConnectionHolder *pConnectionHolder)
{
	int		endOfHeader = 0;
	int		consumer = 0;
	int		tempCount = 0;
	int		received;
	int		LOOP_BREAKER = 100000;
	BOOL	continue_found = FALSE;

	//
	// A peculiarity we use here is that, even though this function is called receiveHeader, we
	// initially store the data in the response body.  This is because we may well read much 
	// more data in one read than just the header.  To keep the size of the header malloc small,
	// it is better to use the response body, likely to be much bigger, as the initial storage
	// point
	//
	// Do some initialisation.  Nothing in the response header or body needs to be saved
	//
	pHttpRequest->responseBody->cursor = 0;
	pHttpRequest->responseBody->used = 0;
	pHttpRequest->responseHeader->cursor = 0;
	pHttpRequest->responseHeader->used = 0;

	//
	// Do an initial call to get some data in
	//
	received = receiveData( handle, methodDesc, logData,
							pHttpRequest->pHttpClient,
							pHttpRequest->responseBody, 
							pConnectionHolder,
							0);

	if (  received < 0 )
	{
		return CONSUMPTION_FAILURE;
	}
	else if( received == 0 )
	{	
		return CONSUMPTION_FAILURE;
	}

	for ( ; ; )
	{				
		//
		// We have to have an exit just in case something goes wrong with the parsing logic.
		// LOOP_BREAKER is the total number of lines that we consider acceptable in an
		// HTTP header.  Currently, we're using 100000.  You're not really going to get a header
		// with more lines than that, are you?
		//
		if ( tempCount == LOOP_BREAKER )
		{
			break;
		}
		tempCount++;

		//
		// Keep on consuming more lines of headers until we come to an empty line.  This
		// marks the end of the header
		//
		consumer = consumeHeaderLine( handle, methodDesc, logData, pHttpRequest, pConnectionHolder );
		if ( consumer == CONSUMPTION_END_OF_HEADER )
		{			
			if(continue_found == FALSE)
			{
				if((strstr(pHttpRequest->responseBody->data, " 100 Continue") == NULL) && (strstr(pHttpRequest->responseBody->data, " 100 continue") == NULL))
				{
					storeHeader( handle, pHttpRequest );
					return SUCCESS;			
				}
				else
				{
					continue_found = TRUE;
				}
			}
			else
			{
				storeHeader( handle, pHttpRequest );
				return SUCCESS;			
			}
		}
		else if ( consumer == CONSUMPTION_FAILURE )
		{			
			return FAILURE;
		}
		else if ( consumer == CONSUMPTION_END_OF_FILE )
		{			
			return FAILURE;
		}
		else
		{
			//
			// only possible option is CONSUMPTION_ONGOING, in which case we, well, keep going
			//
		}
	}

	return SUCCESS;
}

/**
 * Used to receive data from the Windows socket, storing the data in the Holder, expanding the Holder's
 * size if necessary
 *
 * @param		handle				The Scapa engine handle
 * @param		pHttpClient			Pointer to the HttpClient
 * @param		pHolder				Pointer to a Holder.  Typically, this would be pHttpRequest->responseBody
 * @param		pConnectionHolder	Pointer to an active ConnectionHolder
 *
 * @return		The number of bytes read if the read succeeds
 *				Error codes (all are defined as negative)
 *				RECEIVE_MALLOC_ERROR - memory allocation failure during the reading process
 */
SE_INT receiveSslData(SE_HANDLE *handle, char *methodDesc, LogData logData, HttpClient *pHttpClient, Holder *pHolder, ConnectionHolder *pConnectionHolder, int unknown)
{
	SE_INT	sts = 0;
	int		SMALL_AMOUNT_OF_ROOM = 1028;
	int		bytesRead = 0;
	int		bufferLength = 0;
	char*	buffer = NULL;	
	
	// If there is only a small amount of room left in the Holder, we double its size
	while (pHolder->size - pHolder->used < SMALL_AMOUNT_OF_ROOM)
		if (expandHolder(handle, pHolder) != SUCCESS)
			return RECEIVE_MALLOC_ERROR;

	bufferLength = pHolder->size - pHolder->used - 1;
	buffer = pHolder->data + pHolder->used;

	bytesRead = PR_Recv(pConnectionHolder->connectionSocket.sslSocket, buffer, bufferLength, 0, PR_SecondsToInterval( pHttpClient->timeout));

	if (bytesRead >= 0)
	{
		if (bytesRead > 0)
		{
			pHolder->used += bytesRead;
			pHolder->data[pHolder->used] = '\0';
		}
		else
			if(unknown == 0 && (pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2))
				Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "NSPR PR_Recv() got 0 bytes (connection closed by server)");
	}
	else
		if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
			Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Recv() failed");

	return bytesRead >= 0 ? bytesRead : RECEIVE_NSPR_ERROR;
}

int	keepConnectionClose(SE_HANDLE*		handle,
						const char*		big_string)
{
	int		rtn = 0;
	char*	sub_str;		

	//check for the connection close header.
	sub_str = strstr(big_string, "Connection: close");
	if(sub_str == NULL)
	{		
		sub_str = strstr(big_string, "Connection: Close");
	}
	if(sub_str == NULL)
	{
		sub_str = strstr(big_string, "connection: close");
	}
	if(sub_str == NULL)
	{
		sub_str = strstr(big_string, "connection: Close");
	}

	//check for the proxy connection close header.
	if(sub_str == NULL)
	{		
		sub_str = strstr(big_string, "Proxy-Connection: close");
	}
	if(sub_str == NULL)
	{		
		sub_str = strstr(big_string, "Proxy-Connection: Close");
	}
	if(sub_str == NULL)
	{
		sub_str = strstr(big_string, "proxy-connection: close");
	}
	if(sub_str == NULL)
	{
		sub_str = strstr(big_string, "proxy-connection: Close");
	}

	if(sub_str != NULL)
	{
		//found a "close" header in the response.
		rtn = 1;
		return (rtn);
	}
	else
	{
		//no.
		rtn = 0;
		return (rtn);		
	}

	return (rtn);
}

int	keepConnectionAlive(SE_HANDLE*		handle,
						const char*		big_string)
{
	int		rtn = 0;
	char*	sub_str;		

	//check for the connection keep alive header.
	sub_str = strstr(big_string, "Connection: Keep-Alive");
	if(sub_str == NULL)
	{		
		sub_str = strstr(big_string, "Connection: keep-alive");
	}
	if(sub_str == NULL)
	{
		sub_str = strstr(big_string, "connection: Keep-Alive");
	}
	if(sub_str == NULL)
	{
		sub_str = strstr(big_string, "connection: keep-alive");
	}

	//check for the proxy connection keep alive header.
	if(sub_str == NULL)
	{		
		sub_str = strstr(big_string, "Proxy-Connection: Keep-Alive");
	}
	if(sub_str == NULL)
	{		
		sub_str = strstr(big_string, "Proxy-Connection: keep-alive");
	}
	if(sub_str == NULL)
	{
		sub_str = strstr(big_string, "proxy-connection: Keep-Alive");
	}
	if(sub_str == NULL)
	{
		sub_str = strstr(big_string, "proxy-connection: keep-alive");
	}

	if(sub_str != NULL)
	{
		//found a "keep alive" header in the response.
		rtn = 1;
		return (rtn);
	}
	else
	{
		//no. close connection.
		rtn = 0;
		return (rtn);		
	}

	return (rtn);
}

/**
 *	Runs the given HttpRequest on the input socket.
 *
 *	@param handle							The Scapa Engine handle.
 *	@param pHttpClient						Pointer to an HttpClient.
 *	@param pHttpRequest						Pointer to the HttpRequest to be run.
 *	@param useSsl							Whether this request will be using SSL.
 *	@return SUCCESS/FAILURE/errorValue		If everything goes fine, the value of errorValue otherwise.
 */
SE_INT runRequest(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpClient* pHttpClient, HttpRequest* pHttpRequest, char useSsl)
{
	SE_INT				sts	= FAILURE;
	ConnectionHolder*	pConnectionHolder;	
	char*				destination = pHttpRequest->host;
	char *				port = pHttpRequest->port;


	//Log(handle, LOG_LOG, 0, 0, methodDesc, logData, "runRequest");

	pHttpRequest->m_run_ok = HTTP_RUN_BAD;
	
	if(pHttpClient->proxyName != NULL && pHttpClient->proxyPort != NULL)
	{
		destination = pHttpClient->proxyName;
		port = pHttpClient->proxyPort;
	}

	if((pConnectionHolder = getConnectionHolder(handle, pHttpClient, destination, port, useSsl)) != NULL)
	{
		int i = 0;
		BOOL socketReady = prepareSocket(handle, methodDesc, logData, pHttpClient, pConnectionHolder, pHttpRequest) == SUCCESS;

		while (!socketReady && i++ < pHttpClient->retries)
			socketReady = prepareSocket(handle, methodDesc, logData, pHttpClient, pConnectionHolder, pHttpRequest) == SUCCESS;

		if (socketReady)
		{
			int result = 0;

			pHttpRequest->m_connection_number = pConnectionHolder->m_connection_number;
			pHttpRequest->m_transaction_number = pConnectionHolder->m_transaction_number;

			if(pHttpClient->printRequests)
				httpPrintRequest(handle, pHttpRequest);

			if(pHttpClient->m_mini_print_all_requests)
				httpMiniPrintRequest(handle, pHttpRequest);

			result = handleConnection(handle, methodDesc, logData, pHttpClient, pHttpRequest, pConnectionHolder);

			if (result == SUCCESS || result == KEEP_ALIVE_CLOSE)
			{
				if(pHttpClient->printResponses)
					httpPrintResponse(handle, pHttpRequest, pHttpClient->printResponses);		

				if(pHttpClient->m_mini_print_all_responses)
					httpMiniPrintResponse(handle, pHttpRequest);

				if(lookForCookies(handle, pHttpClient, pHttpRequest) == SUCCESS)
				{
					int success = checkSuccess(handle, pHttpRequest);
					int failure = checkFailure(handle, pHttpRequest);

					if(success == CHECK_STRING_FOUND && failure != CHECK_STRING_FOUND)
					{
						pHttpRequest->m_run_ok = HTTP_RUN_GOOD;
						sts = SUCCESS;
					}
					else
					{
						if(success != CHECK_STRING_FOUND && failure == CHECK_STRING_FOUND)
						{
							if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_1)
								Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "%s, %s - Found failure string in response", pHttpRequest->host, pHttpRequest->resource);
						}
						else if(success == CHECK_STRING_FOUND && failure == CHECK_STRING_FOUND)
						{
							if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_1)
								Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "%s, %s - Found both success and failure string in response", pHttpRequest->host, pHttpRequest->resource);
						}
						else
						{
							sts = checkReturnState(handle, methodDesc, logData, pHttpRequest, 1);

							if(!(sts > 399 && sts < 600)) // Any HTTP response code in the range 200 -> 399 is taken as a success.
							{
								pHttpRequest->m_run_ok = HTTP_RUN_GOOD;
								sts = SUCCESS;
							}
						}
					}
				}
			}
			if (sts != SUCCESS && result != KEEP_ALIVE_CLOSE)
				closeConnection(handle, methodDesc, logData, pConnectionHolder);									
		}
		else
		{
			//Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "HttpClient[0x%X] HttpRequest[0x%X] - prepareSocket() failed (Retries:%d).", pHttpClient, pHttpRequest, pHttpClient->retries);
			freeupCloseConnectionHolder(handle, pConnectionHolder);					
		}
	}
	return sts;
}

/**
 * Scrolls the Holder cursor through to the next chunk size, if the data contained by the Holder
 * is large enough
 *
 * @param		handle			The Scapa engine handle
 * @param		pHolder			Pointer to a Holder
 * @param		chunkSize		The size of the current chunk
 *
 * @return		FAILURE if we haven't read enough data to get to the next chunk, SUCCESS otherwise
 */
SE_INT			scrollThroughChunk( SE_HANDLE *		handle,
									Holder *		pHolder,
									int				chunkSize )
{
	int		cursorBackup = pHolder->cursor;
	int		i;

	//
	// At this point, we should be at the start byte of the chunk size, which should be delimited by
	// \r\n, or at least a \n
	//
	while ( pHolder->data[ pHolder->cursor ] != '\n' )
	{
		//
		// If the cursor is greater than "used", then we do not have enough data, and 
		// return failure
		//
		if ( pHolder->cursor > pHolder->used )
		{
			pHolder->cursor = cursorBackup;
			return FAILURE;
		}

		pHolder->cursor++;
	}

	//
	// So we're now pointing to the start newline, so one more
	//
	pHolder->cursor++;

	if ( pHolder->cursor > pHolder->used )
	{
		pHolder->cursor = cursorBackup;
		return FAILURE;
	}

	//
	// And here we are at the start of the data chunk
	//
	for ( i=0; i<chunkSize; i++ )
	{
		pHolder->cursor++;

		if ( pHolder->cursor > pHolder->used )
		{
			pHolder->cursor = cursorBackup;
			return FAILURE;
		}
	}

	//
	// We now should be at the first whitespace after the end of the chunk
	//
	while ( ( pHolder->data[ pHolder->cursor ] == '\r' ) ||
			( pHolder->data[ pHolder->cursor ] == '\n' ) )
	{
		pHolder->cursor++;
		if ( pHolder->cursor > pHolder->used )
		{
			pHolder->cursor = cursorBackup;
			return FAILURE;
		}
	}

	if(pHolder->cursor == pHolder->used)
	{
		return (FAILURE);
	}

	//
	// And now we should be at the start of the next chunk size
	//
	return SUCCESS;
}

/**
 * Attempts to set the SSL directory by reading from the http_1_1.properties file.  It looks for a
 * #REPLAY#SSL# property, and sets sslDirectory to the associated value if it finds it.  Otherwise
 * sslDirectory remains NULL, which means that SSL cannot be used in any connector functions
 */
void			setSslDirectory()
{
	FILE *		file;
	char		line[ 1024 ];
	char *		temp;

	file = fopen( "applications\\com.scapatech.generic.http_1_1\\http_1_1.properties",
				  "r");
	if ( file == NULL )
	{		
		printf( "Unable to open file applications\\com.scapatech.generic.http_1_1\\http_1_1.properties\nIt will not be possible to use SSL functions in this run\n" );		

		return;
	}

	for ( ; ; )
	{

		

		if ( fgets( line, sizeof( line ), file ) == NULL )
		{
			//
			// If we got here then we didn't find a line with #REPLAY#SSL# in it, so SSL cannot be used
			// in this run
			//			

			printf( "Unable to find a line starting REPLAY#SSL# in http_1_1.properties.  SSL will be disabled for this run\n" );			

			return;
		}

		//
		// See if we can find an occurance of "REPLAY#SSL#".  If yes, then we have the line which
		// will tell us where our SSL directory is
		//
		if ( ( temp = strstr( line, "REPLAY#SSL#" ) ) != NULL )
		{
			//
			// check that #REPLAY#SSL# is at the start of the line
			//
			if  ( temp == line )
			{
				int i;

				//
				// Trim its trailing whitespaces, if any
				//
				for ( i=strlen( temp ) - 1; i>=0; i-- )
				{
					if ( !isspace( temp[ i ] ) )
					{
						break;
					}
					else
					{
						temp [ i ] = '\0';
					}
				}

				temp += strlen( "REPLAY#SSL#" );

				//
				// If temp still has a length greater than zero, then we have what we presume is a working
				// path
				//
				if ( strlen( temp ) > 0 )
				{
					if (strstr(temp, "sql:") == temp) // check if 'sql:' has already been prepended
					{
						sslDirectory = (char*)malloc(sizeof(char) * (strlen(temp) + 1));
						sprintf(sslDirectory, "%s\0", temp);
					}
					else
					{
						sslDirectory = (char*)malloc(sizeof(char) * (strlen(temp) + 8));
						sprintf(sslDirectory, "sql:%s\0", temp);
					}

					/*
					sslDirectory = (char *) malloc( strlen( temp ) + 1 );
					if ( sslDirectory == NULL )
					{						
						printf( "Memory allocation failure when reading SSL directory\n" );						

						return;
					}
					strcpy( sslDirectory, temp );
					*/
				}

				return;
			}
		}
	}
}

/**
 * Creates and configures an SSL socket
 *
 * @param			handle				The Scapa engine handle
 * @param			pConnectionHolder	Pointer to a ConnectionHolder set up for NSPR sockets
 *
 * @return			A configured socket if successful, NULL otherwise
 */
PRFileDesc *	setupSSLSocket( SE_HANDLE *			handle,
							    char *				methodDesc,
								LogData				logData,
								HttpClient *		pHttpClient,
								ConnectionHolder *	pConnectionHolder,
								PRNetAddr*			pNetAddr,
								HttpRequest*		pHttpRequest)
{
	PRFileDesc *		tcpSocket;
	PRFileDesc *		sslSocket;
	SECStatus			secStatus;	

	//
	// Create a new TCP socket
	//
	tcpSocket = PR_NewTCPSocket();
	if(tcpSocket == NULL) 
	{
		if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
			Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_NewTCPSocket() failed");

		return (NULL);
	}

	if(pHttpClient->m_client_ip_address != NULL)
	{
		PRNetAddr			local_ip_address;

		if(PR_StringToNetAddr(pHttpClient->m_client_ip_address, &local_ip_address) != PR_SUCCESS)
		{
			if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
				Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_StringToNetAddr() failed");

			if(PR_Close(tcpSocket) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

			return NULL;
		}

		if(PR_InitializeNetAddr(PR_IpAddrNull, 0, &local_ip_address) != PR_SUCCESS)
		{
			if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
				Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_InitializeNetAddr() failed");

			if(PR_Close(tcpSocket) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

			return NULL;
		}
		
		if((PR_Bind(tcpSocket, &local_ip_address)) != PR_SUCCESS)
		{
			if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
				Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Bind() failed");

			if(PR_Close(tcpSocket) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

			return NULL;
		}
	}

	if(pConnectionHolder->useSsl == (00000001))
	{
		//
		// Import the socket into the SSL layer
		//
		sslSocket = SSL_ImportFD( NULL, tcpSocket );
		
		if (!sslSocket) 
		{
			if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
				Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR SSL_ImportFD() failed");

			if(PR_Close(tcpSocket) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

			return NULL;
		}
	}

	if(pHttpClient->m_enable_nagle_algorithm == 00000000)
	{
		PRSocketOptionData		sock_option_data;
		sock_option_data.option = PR_SockOpt_NoDelay;
		sock_option_data.value.no_delay = PR_TRUE;

		if(pConnectionHolder->useSsl == (00000001))
		{						
			if(PR_SetSocketOption(sslSocket, &sock_option_data) != PR_SUCCESS)
				Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_SetSocketOption() failed");
		}
		else
		{						
			if(PR_SetSocketOption(tcpSocket, &sock_option_data) != PR_SUCCESS)
				Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_SetSocketOption() failed");
		}
	}

	if(pConnectionHolder->useSsl == (00000000))
	{
		//the rest of the options are for secure sockets only.
		return (tcpSocket);
	}

	if(pConnectionHolder->useSsl == (00000001))
	{
		//is a tunnel required to get past a HTTP Proxy.

		if( (pHttpClient->proxyName) != NULL )
		{
			//yes, a tunnel is required.

			if( (pHttpClient->proxyPort) == NULL )
			{
				//proxy port is NULL!

				Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Proxy port is NULL");

				if(PR_Close(sslSocket) != PR_SUCCESS)
					if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
						Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

				return (NULL);
			}//if.

			if( createTunnel( handle, methodDesc, logData,
							  pHttpClient,
							  pConnectionHolder,
							  pNetAddr,
							  sslSocket,
							  pHttpRequest) != SUCCESS)
			{
				return (NULL);
			}//if.

		}//if.	

		//
		// Set configuration options
		//
		secStatus = SSL_OptionSet( sslSocket, 
								   SSL_SECURITY, 
								   PR_TRUE );
		if ( secStatus != SECSuccess ) 
		{
			if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
				Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR SSL_OptionSet() failed");

				if(PR_Close(sslSocket) != PR_SUCCESS)
					if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
						Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

			return NULL;
		}

		secStatus = SSL_OptionSet( sslSocket, 
								   SSL_HANDSHAKE_AS_CLIENT, 
								   PR_TRUE );
		if ( secStatus != SECSuccess ) 
		{
			if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
				Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR SSL_OptionSet() failed");

			if(PR_Close(sslSocket) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

			return NULL;
		}

		secStatus = SSL_AuthCertificateHook( sslSocket,
											(SSLAuthCertificate) _sslAuthCertificate,
											(void *) CERT_GetDefaultCertDB());
		if ( secStatus != SECSuccess ) 
		{
			if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
				Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR SSL_AuthCertificateHook() failed");

			if(PR_Close(sslSocket) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

			return NULL;
		}

		secStatus = SSL_BadCertHook( sslSocket, 
									(SSLBadCertHandler) _sslBadCertHandler, 
									 NULL);
		if ( secStatus != SECSuccess ) 
		{
			if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
				Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR SSL_BadCertHook() failed");

			if(PR_Close(sslSocket) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

			return NULL;
		}

		secStatus =  SSL_GetClientAuthDataHook(sslSocket,
											   (SSLGetClientAuthData)_sslGetClientAuthData,
											   NULL);
		if ( secStatus != SECSuccess ) 
		{
			if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
				Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR SSL_GetClientAuthDataHook() failed");

			if(PR_Close(sslSocket) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

			return (NULL);
		}	

		secStatus = SSL_HandshakeCallback( sslSocket, 
										  (SSLHandshakeCallback) _sslHandshakeCallback,
										   NULL);
		if ( secStatus != SECSuccess ) 
		{
			if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
				Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR SSL_HandshakeCallback() failed");

			if(PR_Close(sslSocket) != PR_SUCCESS)
				if(pHttpClient->m_http_error_reporting_level == HTTP_ERROR_ALL_LEVELS || pHttpClient->m_http_error_reporting_level == HTTP_ERROR_LEVEL_2)
					Log(handle, LOG_ERROR, 0, PR_GetError(), methodDesc, logData, "NSPR PR_Close() failed");

			return NULL;
		}
	}

	if(pConnectionHolder->useSsl == (00000000))
	{		
		return (tcpSocket);
	}
	else
	{
		return (sslSocket);
	}
}

/**
 *	This function decides whether the information in the cookie should be used with the given request
 *
 *	@param handle				The Scapa engine handle
 *	@param pHttpRequest			Pointer to an HttpRequest
 *	@param cookie				A Cookie
 *	@return TRUE / FALSE		TRUE if the cookie and request match,
 *								FALSE otherwise, or if an unexpected condition occurs.
 */
SE_INT shouldWeSendCookie(SE_HANDLE*			handle,
						  HttpRequest*			pHttpRequest,
						  Cookie*				pCookie)
{
	int	i = 0;
	int	j = 0;

	if(pCookie->name == NULL)
	{		
		return (FALSE);
	}//if.
		
	if(pCookie->value == NULL)
	{		
		return (FALSE);
	}//if.

	if(strlen(pCookie->name) == 0)
	{
		return (FALSE);
	}

	if(strlen(pCookie->value) == 0)
	{
		return (FALSE);
	}

	if(strlen(pCookie->domain) > strlen(pHttpRequest->host))
	{		
		//if this is so, then the cookie domain is longer than the host name, so there cannot be
		//a match.		
		return (FALSE);
	}
	else
	{
		j = strlen(pCookie->domain) - 1;
		if(j < 0)
		{
			return (FALSE);
		}//if.

		i= strlen(pHttpRequest->host) - 1;
		if(i < 0)
		{
			return (FALSE);
		}//if.

		for (; i>=0; i--)
		{
			if(tolower(pHttpRequest->host[i]) != tolower(pCookie->domain[j]))
			{
				return (FALSE);
			}//if.

			--j;
			if(j < 0)
			{
				break;
			}//if.

		}//for.

	}//if/else.

	if(pCookie->expires != NULL)
	{		
		time_t		current_time;
		struct tm*	current_gmt;			

		struct tm	cookie_tm;
		time_t		cookie_time;
		struct tm*	cookie_gmt;			

		char*	c1;
		char*	c2;
		char*	c3;		
		char*	current_position;
		char*	temp_c;
		int		temp_index = 0;

		char* day_txt;
		char* dmy_txt;
		char* time_txt;
		char* zone_txt;

		char* sec_txt = (char*)malloc((sizeof(char)*2)+1);
		char* min_txt = (char*)malloc((sizeof(char)*2)+1);
		char* hour_txt = (char*)malloc((sizeof(char)*2)+1);
		char* d_txt = (char*)malloc((sizeof(char)*2)+1);
		char* month_txt = (char*)malloc((sizeof(char)*3)+1);
		char* year_txt = (char*)malloc((sizeof(char)*4)+1);

		int a = 0;
		int len_of_zone = 0;

		double diff_time = 0;

		time(&current_time);
		current_gmt = gmtime(&current_time);			
		


		current_position = strstr(pCookie->expires, " ");
		if(current_position == NULL)
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			return (FALSE);
		}					
		temp_c = current_position;
		++temp_c;
		if(temp_c == '\0')
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			return (FALSE);
		}		
		c1 = current_position;
		++c1;								
		temp_index  = strcspn(pCookie->expires, " ");
		--temp_index;	
		if(temp_index <= 0)
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			return (FALSE);
		}		
		day_txt = (char*)malloc((sizeof(char)*temp_index)+1);
		for(a=0; a<temp_index; ++a)
		{
			day_txt[a] = pCookie->expires[a];
		}
		day_txt[temp_index] = '\0';		



		current_position = strstr(c1, " ");
		if(current_position == NULL)
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
		
			return (FALSE);
		}		
		temp_c = current_position;
		++temp_c;
		if(temp_c == '\0')
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);		

			return (FALSE);
		}		
		c2 = current_position;
		++c2;						
		temp_index  = strcspn(c1, " ");				
		if(temp_index <= 0)
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);		

			return (FALSE);
		}		
		dmy_txt = (char*)malloc((sizeof(char)*temp_index)+1);
		for(a=0; a<temp_index; ++a)
		{
			dmy_txt[a] = c1[a];
		}
		dmy_txt[temp_index] = '\0';
		


		current_position = strstr(c2, " ");
		if(current_position == NULL)
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);		

			return (FALSE);
		}		
		temp_c = current_position;
		++temp_c;
		if(temp_c == '\0')
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);		

			return (FALSE);
		}		
		c3 = current_position;
		++c3;						
		temp_index  = strcspn(c2, " ");				
		if(temp_index <= 0)
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);		

			return (FALSE);
		}		
		time_txt = (char*)malloc((sizeof(char)*temp_index)+1);
		for(a=0; a<temp_index; ++a)
		{
			time_txt[a] = c2[a];
		}
		time_txt[temp_index] = '\0';		

		
		
		len_of_zone = strlen(c3);
		if(len_of_zone <= 0)
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);		

			return (FALSE);
		}
		zone_txt = (char*)malloc((sizeof(char)*len_of_zone)+1);
		for(a=0; a<=len_of_zone; ++a)
		{
			zone_txt[a] = c3[a];
		}
		zone_txt[len_of_zone+1] = '\0';		



		//time_txt
		temp_c = strstr(time_txt, ":");
		if(temp_c == NULL)
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}
		--temp_c;
		if(temp_c == '\0')
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}
		hour_txt[0] = time_txt[0];
		hour_txt[1] = time_txt[1];
		hour_txt[2] = '\0';
		cookie_tm.tm_hour = atoi(hour_txt);
		


		++temp_c;
		++temp_c;
		if(temp_c == '\0')
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}
		temp_c = strstr(temp_c, ":");
		if(temp_c == NULL)
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}
		--temp_c;
		if(temp_c == '\0')
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}
		min_txt[0] = time_txt[3];
		min_txt[1] = time_txt[4];
		min_txt[2] = '\0';
		cookie_tm.tm_min = atoi(min_txt);		


		
		++temp_c;
		++temp_c;
		if(temp_c == '\0')
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}
		temp_c = strstr(temp_c, "\0");
		if(temp_c == NULL)
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}
		--temp_c;
		if(temp_c == '\0')
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}
		sec_txt[0] = time_txt[6];
		sec_txt[1] = time_txt[7];
		sec_txt[2] = '\0';
		cookie_tm.tm_sec = atoi(sec_txt);		



		//dmy_txt		
		temp_c = strstr(dmy_txt, "-");
		if(temp_c == NULL)
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}
		--temp_c;
		if(temp_c == '\0')
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}
		d_txt[0] = dmy_txt[0];
		d_txt[1] = dmy_txt[1];
		d_txt[2] = '\0';
		cookie_tm.tm_mday = atoi(d_txt);		


		
		++temp_c;
		++temp_c;
		if(temp_c == '\0')
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}
		temp_c = strstr(temp_c, "-");
		if(temp_c == NULL)
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}
		--temp_c;
		if(temp_c == '\0')
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}
		month_txt[0] = dmy_txt[3];
		month_txt[1] = dmy_txt[4];
		month_txt[2] = dmy_txt[5];
		month_txt[3] = '\0';

		//Jan, Feb, Mar, Apr, May, Jun, Jul, 
		//Aug, Sep, Oct, Nov, Dec
		if(strcmp("Jan", month_txt) == 0)
		{
			cookie_tm.tm_mon = 0;
		}
		else if(strcmp("Feb", month_txt) == 0)
		{
			cookie_tm.tm_mon = 1;
		}
		else if(strcmp("Mar", month_txt) == 0)
		{
			cookie_tm.tm_mon = 2;
		}
		else if(strcmp("Apr", month_txt) == 0)
		{
			cookie_tm.tm_mon = 3;
		}
		else if(strcmp("May", month_txt) == 0)
		{
			cookie_tm.tm_mon = 4;
		}
		else if(strcmp("Jun", month_txt) == 0)
		{
			cookie_tm.tm_mon = 5;
		}
		else if(strcmp("Jul", month_txt) == 0)
		{
			cookie_tm.tm_mon = 6;
		}
		else if(strcmp("Aug", month_txt) == 0)
		{
			cookie_tm.tm_mon = 7;
		}
		else if(strcmp("Sep", month_txt) == 0)
		{
			cookie_tm.tm_mon = 8;
		}
		else if(strcmp("Oct", month_txt) == 0)
		{
			cookie_tm.tm_mon = 9;
		}
		else if(strcmp("Nov", month_txt) == 0)
		{
			cookie_tm.tm_mon = 10;
		}
		else if(strcmp("Dec", month_txt) == 0)
		{
			cookie_tm.tm_mon = 11;
		}
		else
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}		



		++temp_c;
		++temp_c;
		if(temp_c == '\0')
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}
		temp_c = strstr(temp_c, "\0");
		if(temp_c == NULL)
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}
		--temp_c;
		if(temp_c == '\0')
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}
		year_txt[0] = dmy_txt[7];
		year_txt[1] = dmy_txt[8];
		year_txt[2] = dmy_txt[9];
		year_txt[3] = dmy_txt[10];
		year_txt[4] = '\0';		
		temp_index = atoi(year_txt);
		if(temp_index >= 1900)
		{			
			cookie_tm.tm_year = temp_index - 1900;
		}			
		else
		{
			cookie_tm.tm_year = temp_index + 100;
		}


		if((strcmp("Sun", day_txt) == 0) || (strcmp("Sunday", day_txt) == 0))
		{		
			cookie_tm.tm_wday = 0;
		}
		else if((strcmp("Mon", day_txt) == 0) || (strcmp("Monday", day_txt) == 0))
		{		
			cookie_tm.tm_wday = 1;
		}
		else if((strcmp("Tue", day_txt) == 0) || (strcmp("Tuesday", day_txt) == 0))
		{		
			cookie_tm.tm_wday = 2;
		}
		else if((strcmp("Wed", day_txt) == 0) || (strcmp("Wednesday", day_txt) == 0))
		{		
			cookie_tm.tm_wday = 3;
		}
		else if((strcmp("Thu", day_txt) == 0) || (strcmp("Thursday", day_txt) == 0))
		{		
			cookie_tm.tm_wday = 4;
		}
		else if((strcmp("Fri", day_txt) == 0) || (strcmp("Friday", day_txt) == 0))
		{		
			cookie_tm.tm_wday = 5;
		}
		else if((strcmp("Sat", day_txt) == 0) || (strcmp("Saturday", day_txt) == 0))
		{		
			cookie_tm.tm_wday = 6;
		}
		else
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}		



		cookie_tm.tm_yday = 0;			
		cookie_tm.tm_isdst = 0;			
		


		cookie_time = mktime(&cookie_tm);
		if(cookie_time == -1)
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}

		cookie_gmt = gmtime(&cookie_time);
		if(cookie_gmt == NULL)
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}					
		cookie_time = mktime(cookie_gmt);
		if(cookie_time == -1)
		{			
			free((void*)sec_txt);
			free((void*)min_txt);
			free((void*)hour_txt);
			free((void*)d_txt);
			free((void*)month_txt);
			free((void*)year_txt);

			free((void*)day_txt);
			free((void*)dmy_txt);
			free((void*)time_txt);
			free((void*)zone_txt);

			return (FALSE);
		}

		diff_time = difftime(current_time, cookie_time);		
		pCookie->diff_time = diff_time;
		pCookie->diff_time_set = TRUE;

		free((void*)sec_txt);
		free((void*)min_txt);
		free((void*)hour_txt);
		free((void*)d_txt);
		free((void*)month_txt);
		free((void*)year_txt);

		free((void*)day_txt);
		free((void*)dmy_txt);
		free((void*)time_txt);
		free((void*)zone_txt);		
		
		if(pCookie->diff_time <= 0)
		{
			return (TRUE);
		}
		else
		{
			return (FALSE);
		}				
	}		

	//if we got here, then it was true.	

	//printf("Sending Cookie: %s=%s;\n", pCookie->name, pCookie->value);

	return (TRUE);

}//function.


/**
 * Should only be called immediately after an HttpRequest header has been read.  The initial
 * receive which gets the header is put into the request response body.  The cursor gives the end
 * of the header.  This function takes anything before that cursor and puts it in the 
 * request response header, and removes it from the response body
 *
 * @param		handle				The Scapa engine handle
 * @param		pHttpRequest		Pointer to an HttpRequest
 *
 * @return		FAILURE if there was a memory problem during the store, or if unexpectedly passed
 *				a responseBody with a zero cursor, SUCCESS otherwise
 */
SE_INT			storeHeader( SE_HANDLE * handle,
							 HttpRequest *	pHttpRequest )
{
	//
	// Should never happen
	//
	if ( pHttpRequest->responseBody->cursor == 0 )
	{
		SE_Printf( handle, "%s", "Unexpectedly asked to store a zero length header" );

		printf("storeHeader(): Unexpectedly asked to store a zero length header\n");

		return FAILURE;
	}

	//
	// Increase the size of the response header, if necessary (shouldn't ever be, since headers
	// are generally pretty small)
	//
	while ( pHttpRequest->responseHeader->size < pHttpRequest->responseBody->cursor - 1 )
	{
		if ( expandHolder( handle, pHttpRequest->responseHeader ) != SUCCESS )
		{
			return FAILURE;
		}
	}

	//
	// Copy up to the cursor from responseBody into responseHeader
	//
	memcpy( pHttpRequest->responseHeader->data, pHttpRequest->responseBody->data, pHttpRequest->responseBody->cursor );

	//
	// And put a \0 in so we can read the header as a string (string functions should always 
	// work on headers, though not necessarily on bodies
	//
	pHttpRequest->responseHeader->data[ pHttpRequest->responseBody->cursor ] = '\0';

	//
	// Now to dispose of the header information from the body
	//
	memmove( pHttpRequest->responseBody->data, 
			 pHttpRequest->responseBody->data + pHttpRequest->responseBody->cursor,
			 pHttpRequest->responseBody->used - pHttpRequest->responseBody->cursor + 1 );

	//
	// And cut down the used size of the body to reflect that the header has been removed
	//
	pHttpRequest->responseBody->used = pHttpRequest->responseBody->used -
									   pHttpRequest->responseBody->cursor;
	pHttpRequest->responseHeader->used = pHttpRequest->responseBody->cursor;
	pHttpRequest->responseBody->cursor = 0;

	return SUCCESS;
}

SE_INT httpSetNagleAlgorithm(SE_HANDLE*		handle,
							 HttpClient*	p_http_client,
							 char			enable)
{
	p_http_client->m_enable_nagle_algorithm = enable;

	return (SUCCESS);
}

SE_INT httpMiniPrintAllRequests(SE_HANDLE*		handle,
								HttpClient*		p_http_client)
{
	p_http_client->m_mini_print_all_requests = 00000001;

	return (SUCCESS);
}

SE_INT httpMiniPrintAllResponses(SE_HANDLE*			handle,
								 HttpClient*		p_http_client)
{
	p_http_client->m_mini_print_all_responses = 00000001;

	return (SUCCESS);
}

SE_INT httpMiniPrintRequest(SE_HANDLE*		handle,
							HttpRequest*	pHttpRequest)
{
	char* secure_mode;
	char* host;
	char* port;			

	if(pHttpRequest->request == NULL)
	{	
		SE_Printf(handle, "%s", "httpMiniPrintRequest: request is NULL");		

		printf("httpMiniPrintRequest(): request is NULL\n");		

		return (ERROR_HTTP_MINI_PRINT_REQUEST);
	}

	if( (pHttpRequest->pHttpClient->proxyName != NULL) 
		&&
		(pHttpRequest->pHttpClient->proxyPort != NULL))
	{
		host = pHttpRequest->pHttpClient->proxyName;
		port = pHttpRequest->pHttpClient->proxyPort;
	}
	else
	{
		host = pHttpRequest->host;
		port = pHttpRequest->port;
	}

	if(pHttpRequest->m_use_ssl == 00000001)
	{
		secure_mode = "true";
	}
	else
	{
		secure_mode = "false";
	}

	printf("\n--> HTTP Request (Connection: %d, Transaction: %d) %d bytes sent, Server(%s:%s), Secure(%s), (HttpClient[0x%X] HttpRequest[0x%X]):\n[%s %s %s]\n\n",
		   pHttpRequest->m_connection_number,
		   pHttpRequest->m_transaction_number,
		   pHttpRequest->total_request_string_size,
		   host,
		   port,
		   secure_mode,
		   pHttpRequest->pHttpClient,
		   pHttpRequest,
		   pHttpRequest->method,
		   pHttpRequest->resource,
		   pHttpRequest->version);

	return (SUCCESS);
}

SE_INT httpMiniPrintResponse(SE_HANDLE*		handle,
							 HttpRequest*	pHttpRequest)
{
	char* secure_mode;
	char* host;
	char* port;

	char*	first_line;
	char*	temp1;
	char*	temp2;
	int		size_first_line = 0;	

	if(pHttpRequest->responseHeader == NULL)
	{		
		SE_Printf(handle, "%s", "httpMiniPrintResponse: response is NULL");		

		printf("httpMiniPrintResponse(): response is NULL\n");		

		return (ERROR_HTTP_MINI_PRINT_RESPONSE);
	}

	if( (pHttpRequest->pHttpClient->proxyName != NULL) 
		&&
		(pHttpRequest->pHttpClient->proxyPort != NULL))
	{
		host = pHttpRequest->pHttpClient->proxyName;
		port = pHttpRequest->pHttpClient->proxyPort;
	}
	else
	{
		host = pHttpRequest->host;
		port = pHttpRequest->port;
	}

	if(pHttpRequest->m_use_ssl == 00000001)
	{
		secure_mode = "true";
	}
	else
	{
		secure_mode = "false";
	}

	if(pHttpRequest->responseHeader->used <= 0)
	{
		SE_Printf(handle, "%s", "httpMiniPrintResponse: response is empty");

		printf("httpMiniPrintResponse(): response is empty\n");

		return (ERROR_HTTP_MINI_PRINT_RESPONSE);
	}

	temp1 = strstr(pHttpRequest->responseHeader->data,
				   "\r\n");

	temp2 = strstr(pHttpRequest->responseHeader->data,
				   "\n");

	if(	(temp1 == NULL)
		&&
		(temp2 == NULL))
	{
		SE_Printf(handle, "%s", "httpMiniPrintResponse: response is has no CR / LF");

		printf("httpMiniPrintResponse(): response no CR / LF\n");

		return (ERROR_HTTP_MINI_PRINT_RESPONSE);
	}

	if(temp1 != NULL)
	{
		size_first_line = strcspn(pHttpRequest->responseHeader->data,
								  "\r\n");		
	}
	else if(temp2 != NULL)
	{
		size_first_line = strcspn(pHttpRequest->responseHeader->data,
								  "\n");
	}
	else
	{
		SE_Printf(handle, "%s", "httpMiniPrintResponse: response is has no CR / LF");

		printf("httpMiniPrintResponse(): response no CR / LF\n");

		return (ERROR_HTTP_MINI_PRINT_RESPONSE);
	}

	first_line = (char*)malloc((sizeof(char)*size_first_line)+1);
	strncpy(first_line,
			pHttpRequest->responseHeader->data,
			size_first_line);
	first_line[size_first_line] = '\0';
		
	printf("\n<-- HTTP Response (Connection: %d, Transaction: %d) %d bytes received, Server(%s:%s), Secure(%s), (HttpClient[0x%X] HttpRequest[0x%X]):\n[%s]\n\n",
		   pHttpRequest->m_connection_number,
		   pHttpRequest->m_transaction_number,
		   (pHttpRequest->responseHeader->used+pHttpRequest->responseBody->used),
		   host,
		   port,
		   secure_mode,
		   pHttpRequest->pHttpClient,
		   pHttpRequest,
		   first_line);

	free((void*)first_line);

	return (SUCCESS);	
}

SE_INT httpSetErrorReportingLevel(SE_HANDLE*		handle,
								  HttpClient*		p_http_client,
								  int				level)
{
	p_http_client->m_http_error_reporting_level = level;

	return (SUCCESS);
}

BOOL CheckResponseForRedirect(	void*				p_engine,
								const HttpRequest*	p_http_request)
{		
	signed char*		p_location = NULL;
	signed char**		pp_args = NULL;
	signed int*			p_sizes = NULL;
	int					rtn = SUCCESS;
	const signed char*	p_reg_exp = "\\r?\\nLocation:\\s*([^\\r\\n]*)\\r?\\n";
	unsigned int size = -1;	
	BOOL free_me = FALSE;

	EnterCriticalSection(&m_critical_section);

	if(strstr(p_http_request->responseHeader->data, "Location:") == NULL)
	{
		LeaveCriticalSection(&m_critical_section);
		return (SUCCESS);
	}

	pp_args = (signed char**)malloc(1*sizeof(signed char*));

	if(pp_args == NULL)
	{
		char* p_err_msg = "http: CheckResponseForRedirect(). Error doing malloc() 1.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		LeaveCriticalSection(&m_critical_section);
		return (FAILURE);
	}

	p_sizes = (signed int*)malloc(1*sizeof(signed int));

	if(p_sizes == NULL)
	{
		char* p_err_msg = "http: CheckResponseForRedirect(). Error doing malloc() 2.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		free((void*)pp_args);
		LeaveCriticalSection(&m_critical_section);
		return (FAILURE);
	}
	
	p_sizes[0] = 0;
	
	do
	{
		p_sizes[0] += 1000;

		if(p_location != NULL)
		{
			free((void*)p_location);
		}
		
		p_location = (signed char*)malloc(p_sizes[0]*sizeof(signed char));

		if(p_location == NULL)
		{
			char* p_err_msg = "http: CheckResponseForRedirect(). Error doing malloc() 3.";
			printf("%s\n",
				   p_err_msg);
			SE_Printf(p_engine,
					  "%s",
					  p_err_msg);
			free((void*)pp_args);
			free((void*)p_sizes);
			LeaveCriticalSection(&m_critical_section);
			return (FAILURE);
		}

		pp_args[0] = p_location;		
		memset(p_location,
			   '\0',
			   p_sizes[0]);
		rtn = StringParse3(p_engine,
						   p_http_request->responseHeader->data,
						   p_reg_exp,
						   1,
						   1,
						   1,
						   (5+1),
						   pp_args,
						   p_sizes);		
	}
	while(rtn == NEW_STRING_TOO_SMALL);

	if(rtn != SUCCESS)
	{		
		free((void*)pp_args);
		free((void*)p_sizes);
		free((void*)p_location);
		LeaveCriticalSection(&m_critical_section);
		return (FAILURE);
	}

	if((size=strlen(pp_args[0])) > 0)
	{		
		if(p_http_request->pHttpClient->m_pp_redirects == NULL)
		{
			free_me = TRUE;
			p_http_request->pHttpClient->m_pp_redirects = (signed char**)malloc(REDIRECT_SIZE*sizeof(signed char*));	

			if(p_http_request->pHttpClient->m_pp_redirects == NULL)
			{
				char* p_err_msg = "http: Error in CheckResponseForRedirect(): Unable to allocate memory for m_pp_redirects.";
				printf("%s\n",
					   p_err_msg);
				SE_Printf(p_engine,
						  "%s",
						  p_err_msg);		
				free((void*)pp_args);
				free((void*)p_sizes);
				free((void*)p_location);
				p_http_request->pHttpClient->m_pp_redirects = NULL;
				LeaveCriticalSection(&m_critical_section);
				return (FAILURE);
			}

			p_http_request->pHttpClient->m_pp_redirects_host = (signed char**)malloc(REDIRECT_SIZE*sizeof(signed char*));

			if(p_http_request->pHttpClient->m_pp_redirects_host == NULL)
			{
				char* p_err_msg = "http: Error in CheckResponseForRedirect(): Unable to allocate memory for m_pp_redirects_host.";
				printf("%s\n",
					   p_err_msg);
				SE_Printf(p_engine,
						  "%s",
						  p_err_msg);		
				free((void*)pp_args);
				free((void*)p_sizes);
				free((void*)p_location);		
				free((void*)p_http_request->pHttpClient->m_pp_redirects);
				p_http_request->pHttpClient->m_pp_redirects = NULL;
				LeaveCriticalSection(&m_critical_section);
				return (FAILURE);
			}

			p_http_request->pHttpClient->m_pp_redirects_port = (signed char**)malloc(REDIRECT_SIZE*sizeof(signed char*));	

			if(p_http_request->pHttpClient->m_pp_redirects_port == NULL)
			{
				char* p_err_msg = "http: Error in CheckResponseForRedirect(): Unable to allocate memory for m_pp_redirects_port.";
				printf("%s\n",
					   p_err_msg);
				SE_Printf(p_engine,
						  "%s",
						  p_err_msg);		
				free((void*)pp_args);
				free((void*)p_sizes);
				free((void*)p_location);
				free((void*)p_http_request->pHttpClient->m_pp_redirects);
				free((void*)p_http_request->pHttpClient->m_pp_redirects_host);
				p_http_request->pHttpClient->m_pp_redirects = NULL;
				LeaveCriticalSection(&m_critical_section);
				return (FAILURE);
			}

			{
				signed int a = 0;

				for(a=0; a<REDIRECT_SIZE; a++)
				{
					p_http_request->pHttpClient->m_pp_redirects[a] = NULL;
					p_http_request->pHttpClient->m_pp_redirects_host[a] = NULL;
					p_http_request->pHttpClient->m_pp_redirects_port[a] = NULL;
				}
			}

			p_http_request->pHttpClient->m_redirects_capacity = REDIRECT_SIZE;	
			p_http_request->pHttpClient->m_redirects_count = 0;
		}		

		if(p_http_request->pHttpClient->m_redirects_count == p_http_request->pHttpClient->m_redirects_capacity)
		{
			signed int a = 0;
			signed char** pp_temp = p_http_request->pHttpClient->m_pp_redirects;
			signed char** pp_temp2 = p_http_request->pHttpClient->m_pp_redirects_host;
			signed char** pp_temp3 = p_http_request->pHttpClient->m_pp_redirects_port;
			p_http_request->pHttpClient->m_pp_redirects = (signed char**)malloc((p_http_request->pHttpClient->m_redirects_capacity+REDIRECT_SIZE) * sizeof(signed char*));			

			if(p_http_request->pHttpClient->m_pp_redirects == NULL)
			{
				char* p_err_msg = "http: CheckResponseForRedirect(). Error doing malloc() 4.";
				printf("%s\n",
					   p_err_msg);
				SE_Printf(p_engine,
						  "%s",
						  p_err_msg);								
				free((void*)pp_args);
				free((void*)p_sizes);
				free((void*)p_location);				
				p_http_request->pHttpClient->m_pp_redirects = pp_temp;

				if(free_me == TRUE)
				{
					free((void*)p_http_request->pHttpClient->m_pp_redirects);
					free((void*)p_http_request->pHttpClient->m_pp_redirects_host);
					free((void*)p_http_request->pHttpClient->m_pp_redirects_port);
					p_http_request->pHttpClient->m_redirects_capacity = 0;	
					p_http_request->pHttpClient->m_redirects_count = 0;					
				}

				LeaveCriticalSection(&m_critical_section);
				return (FAILURE);
			}

			p_http_request->pHttpClient->m_pp_redirects_host = (signed char**)malloc((p_http_request->pHttpClient->m_redirects_capacity+REDIRECT_SIZE) * sizeof(signed char*));

			if(p_http_request->pHttpClient->m_pp_redirects_host == NULL)
			{
				char* p_err_msg = "http: CheckResponseForRedirect(). Error doing malloc() 5.";
				printf("%s\n",
					   p_err_msg);
				SE_Printf(p_engine,
						  "%s",
						  p_err_msg);												
				free((void*)pp_args);
				free((void*)p_sizes);
				free((void*)p_location);
				free((void*)p_http_request->pHttpClient->m_pp_redirects);
				p_http_request->pHttpClient->m_pp_redirects = pp_temp;
				p_http_request->pHttpClient->m_pp_redirects_host = pp_temp2;
				
				if(free_me == TRUE)
				{
					free((void*)p_http_request->pHttpClient->m_pp_redirects);
					free((void*)p_http_request->pHttpClient->m_pp_redirects_host);
					free((void*)p_http_request->pHttpClient->m_pp_redirects_port);
					p_http_request->pHttpClient->m_redirects_capacity = 0;	
					p_http_request->pHttpClient->m_redirects_count = 0;
					p_http_request->pHttpClient->m_pp_redirects = NULL;
				}

				LeaveCriticalSection(&m_critical_section);
				return (FAILURE);
			}

			p_http_request->pHttpClient->m_pp_redirects_port = (signed char**)malloc((p_http_request->pHttpClient->m_redirects_capacity+REDIRECT_SIZE) * sizeof(signed char*));

			if(p_http_request->pHttpClient->m_pp_redirects_port == NULL)
			{
				char* p_err_msg = "http: CheckResponseForRedirect(). Error doing malloc() 6.";
				printf("%s\n",
					   p_err_msg);
				SE_Printf(p_engine,
						  "%s",
						  p_err_msg);												
				free((void*)pp_args);
				free((void*)p_sizes);
				free((void*)p_location);
				free((void*)p_http_request->pHttpClient->m_pp_redirects);
				free((void*)p_http_request->pHttpClient->m_pp_redirects_host);
				p_http_request->pHttpClient->m_pp_redirects = pp_temp;
				p_http_request->pHttpClient->m_pp_redirects_host = pp_temp2;
				p_http_request->pHttpClient->m_pp_redirects_port = pp_temp3;

				if(free_me == TRUE)
				{
					free((void*)p_http_request->pHttpClient->m_pp_redirects);
					free((void*)p_http_request->pHttpClient->m_pp_redirects_host);
					free((void*)p_http_request->pHttpClient->m_pp_redirects_port);
					p_http_request->pHttpClient->m_redirects_capacity = 0;	
					p_http_request->pHttpClient->m_redirects_count = 0;
					p_http_request->pHttpClient->m_pp_redirects = NULL;
				}

				LeaveCriticalSection(&m_critical_section);
				return (FAILURE);
			}

			for(a=0; a<p_http_request->pHttpClient->m_redirects_count; a++)
			{
				p_http_request->pHttpClient->m_pp_redirects[a] = pp_temp[a];
				p_http_request->pHttpClient->m_pp_redirects_host[a] = pp_temp2[a];
				p_http_request->pHttpClient->m_pp_redirects_port[a] = pp_temp3[a];
			}

			p_http_request->pHttpClient->m_redirects_capacity += REDIRECT_SIZE;
			free((void*)pp_temp);
			free((void*)pp_temp2);
			free((void*)pp_temp3);
		}		
				
		if(pp_args[0][0] != 'h')
		{			
			p_http_request->pHttpClient->m_pp_redirects_host[p_http_request->pHttpClient->m_redirects_count] = (signed char*)malloc((strlen(p_http_request->host)+1) * sizeof(signed char));

			if(p_http_request->pHttpClient->m_pp_redirects_host[p_http_request->pHttpClient->m_redirects_count] == NULL)
			{
				char* p_err_msg = "http: CheckResponseForRedirect(). Error doing malloc() 7.";
				printf("%s\n",
					   p_err_msg);
				SE_Printf(p_engine,
						  "%s",
						  p_err_msg);				
				free((void*)pp_args);
				free((void*)p_sizes);
				free((void*)p_location);

				if(free_me == TRUE)
				{
					free((void*)p_http_request->pHttpClient->m_pp_redirects);
					free((void*)p_http_request->pHttpClient->m_pp_redirects_host);
					free((void*)p_http_request->pHttpClient->m_pp_redirects_port);
					p_http_request->pHttpClient->m_redirects_capacity = 0;	
					p_http_request->pHttpClient->m_redirects_count = 0;
					p_http_request->pHttpClient->m_pp_redirects = NULL;
				}

				LeaveCriticalSection(&m_critical_section);
				return (FAILURE);
			}

			memcpy(p_http_request->pHttpClient->m_pp_redirects_host[p_http_request->pHttpClient->m_redirects_count],
				   p_http_request->host,
				   (strlen(p_http_request->host)+1));
			p_http_request->pHttpClient->m_pp_redirects_port[p_http_request->pHttpClient->m_redirects_count] = (signed char*)malloc((strlen(p_http_request->port)+1) * sizeof(signed char));

			if(p_http_request->pHttpClient->m_pp_redirects_port[p_http_request->pHttpClient->m_redirects_count] == NULL)
			{
				char* p_err_msg = "http: CheckResponseForRedirect(). Error doing malloc() 8.";
				printf("%s\n",
					   p_err_msg);
				SE_Printf(p_engine,
						  "%s",
						  p_err_msg);				
				free((void*)pp_args);
				free((void*)p_sizes);
				free((void*)p_location);
				free((void*)p_http_request->pHttpClient->m_pp_redirects_host[p_http_request->pHttpClient->m_redirects_count]);

				if(free_me == TRUE)
				{
					free((void*)p_http_request->pHttpClient->m_pp_redirects);
					free((void*)p_http_request->pHttpClient->m_pp_redirects_host);
					free((void*)p_http_request->pHttpClient->m_pp_redirects_port);
					p_http_request->pHttpClient->m_redirects_capacity = 0;	
					p_http_request->pHttpClient->m_redirects_count = 0;
					p_http_request->pHttpClient->m_pp_redirects = NULL;
				}

				LeaveCriticalSection(&m_critical_section);
				return (FAILURE);
			}

			memcpy(p_http_request->pHttpClient->m_pp_redirects_port[p_http_request->pHttpClient->m_redirects_count],
				   p_http_request->port,
				   (strlen(p_http_request->port)+1));
		}
		else
		{
			signed int host_size = 0;
			signed int port_size = 0;
						
			do
			{
				host_size += 100;				

				if(p_http_request->pHttpClient->m_pp_redirects_host[p_http_request->pHttpClient->m_redirects_count] != NULL)
				{
					free((void*)p_http_request->pHttpClient->m_pp_redirects_host[p_http_request->pHttpClient->m_redirects_count]);
				}
				
				p_http_request->pHttpClient->m_pp_redirects_host[p_http_request->pHttpClient->m_redirects_count] = (signed char*)malloc(host_size * sizeof(signed char));

				if(p_http_request->pHttpClient->m_pp_redirects_host[p_http_request->pHttpClient->m_redirects_count] == NULL)
				{
					char* p_err_msg = "http: CheckResponseForRedirect(). Error doing malloc() 9.";
					printf("%s\n",
						   p_err_msg);
					SE_Printf(p_engine,
							  "%s",
							  p_err_msg);
					free((void*)p_location);
					free((void*)pp_args);
					free((void*)p_sizes);

					if(free_me == TRUE)
					{
						free((void*)p_http_request->pHttpClient->m_pp_redirects);
						free((void*)p_http_request->pHttpClient->m_pp_redirects_host);
						free((void*)p_http_request->pHttpClient->m_pp_redirects_port);
						p_http_request->pHttpClient->m_redirects_capacity = 0;	
						p_http_request->pHttpClient->m_redirects_count = 0;
						p_http_request->pHttpClient->m_pp_redirects = NULL;
					}

					LeaveCriticalSection(&m_critical_section);
					return (FAILURE);
				}
				
				memset(p_http_request->pHttpClient->m_pp_redirects_host[p_http_request->pHttpClient->m_redirects_count],
					   '\0',
					   host_size);
				rtn = GetHost(p_engine,
							  pp_args[0],
							  p_http_request->pHttpClient->m_pp_redirects_host[p_http_request->pHttpClient->m_redirects_count],
							  host_size);
			}
			while(rtn == NEW_STRING_TOO_SMALL);

			do
			{
				port_size += 100;				

				if(p_http_request->pHttpClient->m_pp_redirects_port[p_http_request->pHttpClient->m_redirects_count] != NULL)
				{
					free((void*)p_http_request->pHttpClient->m_pp_redirects_port[p_http_request->pHttpClient->m_redirects_count]);
				}
				
				p_http_request->pHttpClient->m_pp_redirects_port[p_http_request->pHttpClient->m_redirects_count] = (signed char*)malloc(port_size * sizeof(signed char));

				if(p_http_request->pHttpClient->m_pp_redirects_port[p_http_request->pHttpClient->m_redirects_count] == NULL)
				{
					char* p_err_msg = "http: CheckResponseForRedirect(). Error doing malloc() 10.";
					printf("%s\n",
						   p_err_msg);
					SE_Printf(p_engine,
							  "%s",
							  p_err_msg);
					free((void*)p_location);
					free((void*)pp_args);
					free((void*)p_sizes);
					free((void*)p_http_request->pHttpClient->m_pp_redirects_host[p_http_request->pHttpClient->m_redirects_count]);

					if(free_me == TRUE)
					{
						free((void*)p_http_request->pHttpClient->m_pp_redirects);
						free((void*)p_http_request->pHttpClient->m_pp_redirects_host);
						free((void*)p_http_request->pHttpClient->m_pp_redirects_port);
						p_http_request->pHttpClient->m_redirects_capacity = 0;	
						p_http_request->pHttpClient->m_redirects_count = 0;
						p_http_request->pHttpClient->m_pp_redirects = NULL;
					}

					LeaveCriticalSection(&m_critical_section);
					return (FAILURE);
				}
				
				memset(p_http_request->pHttpClient->m_pp_redirects_port[p_http_request->pHttpClient->m_redirects_count],
					   '\0',
					   port_size);
				rtn = GetPort(p_engine,
							  pp_args[0],
							  p_http_request->pHttpClient->m_pp_redirects_port[p_http_request->pHttpClient->m_redirects_count],
							  port_size);
			}
			while(rtn == NEW_STRING_TOO_SMALL);			
		}

		p_http_request->pHttpClient->m_pp_redirects[p_http_request->pHttpClient->m_redirects_count] = pp_args[0];		
		p_http_request->pHttpClient->m_redirects_count++;
		free((void*)pp_args);
		free((void*)p_sizes);
		LeaveCriticalSection(&m_critical_section);
		return (SUCCESS);
	}
	
	free((void*)pp_args);
	free((void*)p_sizes);
	free((void*)p_location);
	LeaveCriticalSection(&m_critical_section);
	return (SUCCESS);
}

BOOL UseRedirect(void*				p_engine,
				 HttpRequest*		p_http_request,
				 char*				p_use_ssl)
{
	signed int a = 0;	

	EnterCriticalSection(&m_critical_section);

	for(a=0; a<p_http_request->pHttpClient->m_redirects_count; a++)
	{
		if(p_http_request->pHttpClient->m_pp_redirects[a] != NULL)
		{			
			if(CompareURLs(p_engine, p_http_request->resource, p_http_request->pHttpClient->m_pp_redirects[a]) == TRUE)
			{
				if((p_http_request->pHttpClient->m_pp_redirects[a][0] == 'h') && ((p_http_request->pHttpClient->proxyName == NULL) || (p_http_request->pHttpClient->proxyPort == NULL)))
				{					
					signed char* temp_res = p_http_request->pHttpClient->m_pp_redirects[a];										

					while(temp_res[0] != '/')
					{
						temp_res++;						
					}

					temp_res+=2;

					while(temp_res[0] != '/')
					{
						temp_res++;						
					}

					p_http_request->resource = temp_res;
				}
				else
				{
					p_http_request->resource = p_http_request->pHttpClient->m_pp_redirects[a];
				}

				p_http_request->host = p_http_request->pHttpClient->m_pp_redirects_host[a];
				p_http_request->port = p_http_request->pHttpClient->m_pp_redirects_port[a];				

				if(p_http_request->pHttpClient->m_pp_redirects[a][0] == 'h')
				{
					if(strlen(p_http_request->pHttpClient->m_pp_redirects[a]) >= 8)
					{
						if(strncmp("https://", p_http_request->pHttpClient->m_pp_redirects[a], 8) == 0)
						{
							*p_use_ssl = 1;							
						}
					}
				}

				p_http_request->pHttpClient->m_pp_redirects[a] = NULL;
				p_http_request->pHttpClient->m_pp_redirects_host[a] = NULL;
				p_http_request->pHttpClient->m_pp_redirects_port[a] = NULL;
				p_http_request->m_using_redirect = TRUE;
				break;				
			}			
		}
	}

	LeaveCriticalSection(&m_critical_section);

	return (SUCCESS);
}

char* trim(char *str)
{
	int trimmedLength;
	char* trimmed = NULL;
	char* c = str + (sizeof(char) * (strlen(str) - 1));

	while (c > str && (*c == '\t' || *c == '\n' || *c == '\v' || *c == '\f' || *c == '\r' || *c == ' '))
		c -= sizeof(char);

	trimmedLength = sizeof(char) * ((c - str) + 2);
	
	trimmed = (char*)malloc(trimmedLength);
	memset(trimmed, 0, trimmedLength);

	memmove(trimmed, str, trimmedLength-1);

	return trimmed;
}
void trim2(char *str, char **trm)
{
	int trimmedLength;
	char* c = str + (sizeof(char) * (strlen(str) - 1));

	while (c > str && (*c == '\t' || *c == '\n' || *c == '\v' || *c == '\f' || *c == '\r' || *c == ' '))
		c -= sizeof(char);

	trimmedLength = sizeof(char) * ((c - str) + 2);
	*trm = (char*)realloc(*trm, trimmedLength);
	memset(*trm, 0, trimmedLength);
	memmove(*trm, str, trimmedLength-1);
}

char* truncate(char* str, unsigned int limit)
{
	char* truncated = NULL;

	if (limit > 0 && strlen(str) > limit)
	{
		char *postfix = "...(truncated)\0";

		if (limit < (strlen(postfix) + 2))
			limit = strlen(postfix) + 2;

		truncated = (char *)malloc(sizeof(char) * limit);
		memcpy(truncated, str, limit);
		sprintf(truncated + (limit - (strlen(postfix) + 1)), postfix);
	}
	else
	{
		truncated = (char *)malloc(strlen(str) + 1);
		sprintf(truncated, "%s\0", str);
	}

	return truncated;
}

char *percentEncode(char *nocoded)
{
	int i = 0;
	int nocodedLen = strlen(nocoded);
	int encodedLen = nocodedLen;
	char * encoded = NULL;

	for (i=0; i<nocodedLen; i++)
		if (nocoded[i] == '%')
			encodedLen += 1;

	encoded = (char *)malloc(sizeof(char) * (encodedLen + 1));
	memset(encoded, 0, sizeof(char) * (encodedLen + 1));

	encodedLen = 0;

	for (i=0; i<nocodedLen; i++)
	{
		if (nocoded[i] == '%')
		{
			sprintf(encoded + (sizeof(char) * encodedLen++), "%%%c", nocoded[i]);
			encodedLen += 1;
		}
		else
			sprintf(encoded + (sizeof(char) * encodedLen++), "%c", nocoded[i]);
	}

	return encoded;
}

BOOL shouldEncode(char c, BOOL url)
{
	return	(c <= 31 || c >= 127)				// control characters and non-ascii characters
			||
			(strchr(" \"<>#%{}|\\^~[]`", c))	// unsafe characters
			||
			(!url && strchr("$&+,/:;=?@", c));	// url reserved characters
}

char *urlEncode(char *nocoded, BOOL url)
{
	int i = 0;
	int nocodedLen = strlen(nocoded);
	int encodedLen = nocodedLen;
	char * encoded = NULL;

	for (i=0; i<nocodedLen; i++)
		if (shouldEncode(nocoded[i], url))
			encodedLen += 2;

	encoded = (char *)malloc(sizeof(char) * (encodedLen + 1));
	memset(encoded, 0, sizeof(char) * (encodedLen + 1));

	encodedLen = 0;

	for (i=0; i<nocodedLen; i++)
	{
		if (shouldEncode(nocoded[i], url))
		{
			sprintf(encoded + (sizeof(char) * encodedLen++), "%%%02x", nocoded[i]);
			encodedLen += 2;
		}
		else
			sprintf(encoded + (sizeof(char) * encodedLen++), "%c", nocoded[i]);
	}

	return encoded;
}

char *urlDecode(char *encoded)
{
	int ascii;
	int encodedLen = strlen(encoded);
	int decodedLen = 0;
	int addition = 0;
	char *decoded = (char*)malloc(sizeof(char) * (encodedLen + 1));
	char *temp = NULL;
	
	memset(decoded, 0, sizeof(char) * (encodedLen + 1));

	while (temp = strstr(encoded, "%"))
	{
		addition = temp - encoded;

		if (addition)
			memcpy(decoded + (sizeof(char) * decodedLen), encoded, sizeof(char) * (addition));

		decodedLen += addition;

		encoded = strstr(encoded, "%");

		if (sscanf(encoded, "%%%02x%*s", &ascii))
		{
			sprintf(decoded + (sizeof(char) * decodedLen++), "%c", ascii);
			encoded += sizeof(char) * 3;
		}
		else
			encoded += sizeof(char);
	}

	sprintf(decoded + (sizeof(char) * decodedLen), encoded);

	return decoded;
}

void Log(SE_HANDLE *engine, int type, int lastError, int nsprError, const char * component, LogData logData, char *msg, ...)
{
	//printf("\n\nLogger: msg:\"%s\"\n", msg);
	//printf("Type: %d, Level:%d\n", type, logLevel);

	if (logData.client == NULL || ((type <= logData.client->logLevel || type > LOG_DEBUG) && (logData.client->loggingUser == -1 || logData.client->loggingUser == logData.user)))
	{
		//printf("Logger: OK 1");

		va_list list;
		char *modifiedMsg = NULL;
		int errCode = lastError;
		int nsprCode = nsprError;
		char *logDataMsg;

		//printf("Logger: msg:\"%s\"\n", msg);

		//Generate random system error codes (for testing the Logger).

		/*
		if (errCode == 0)
		{
			errCode = rand() % 300;
			while (errCode <= 0 || errCode > 300)
				errCode = rand() % 300;
		}

		if (nsprCode == 0)
		{
			nsprCode = rand() % 300;
			nsprCode -= 6000;
		}
		*/
		


		//printf("Logger::Log - random error code:%d\n", errCode);

		modifiedMsg = (char*)realloc(modifiedMsg, sizeof(char) * (strlen(msg) + 1));
		sprintf(modifiedMsg, "%s\0", msg);

		if (errCode > 0)
		{
			LPTSTR lpMsgBuf;
			int len;

			if (FormatMessage(FORMAT_MESSAGE_ALLOCATE_BUFFER | FORMAT_MESSAGE_FROM_SYSTEM | FORMAT_MESSAGE_IGNORE_INSERTS, NULL, errCode, MAKELANGID(LANG_NEUTRAL, SUBLANG_DEFAULT), (LPTSTR) &lpMsgBuf, 0, NULL))
			{
				char errMsgFmt[] = "%s [Last System Error: %d (%s)]\0";
				char *trimmedErrorMsg = trim(lpMsgBuf);
				char *percentEncodedMsg = percentEncode(trimmedErrorMsg);

				len = strlen(errMsgFmt) + strlen(modifiedMsg) + strlen(percentEncodedMsg) + 16;
				modifiedMsg = (char*)realloc(modifiedMsg, sizeof(char) * len);
				sprintf(modifiedMsg, errMsgFmt, modifiedMsg, errCode, percentEncodedMsg);

				free(trimmedErrorMsg);
				free(percentEncodedMsg);

				LocalFree(lpMsgBuf);
			}
			else
			{
				char errMsgFmt[] = "%s [Last System Error: %d (No system error message available)]\0";

				len = strlen(errMsgFmt) + strlen(modifiedMsg) + 16;
				modifiedMsg = (char*)realloc(modifiedMsg, sizeof(char) * len);

				sprintf(modifiedMsg, errMsgFmt, modifiedMsg, errCode);
			}
		}

		if (nsprCode != 0)
		{
			int len = 0;
			char *buf = getPRErrorMessage(nsprCode);

			if (buf)
			{
				char errMsgFmt[] = "%s [NSPR Error: %d (%s)]\0";
				char *trimmedErrorMsg = trim(buf);
				char *percentEncodedMsg = percentEncode(trimmedErrorMsg);

				len = strlen(errMsgFmt) + strlen(modifiedMsg) + strlen(percentEncodedMsg) + 16;
				modifiedMsg = (char*)realloc(modifiedMsg, sizeof(char) * len);
				sprintf(modifiedMsg, errMsgFmt, modifiedMsg, nsprCode, percentEncodedMsg);

				free(trimmedErrorMsg);
				free(percentEncodedMsg);
			}
			else
			{
				char errMsgFmt[] = "%s [NSPR Error: %d (No NSPR error message available)]\0";

				len = strlen(errMsgFmt) + strlen(modifiedMsg) + 16;
				modifiedMsg = (char*)realloc(modifiedMsg, sizeof(char) * len);

				sprintf(modifiedMsg, errMsgFmt, modifiedMsg, nsprCode);
			}
		}

		/*
		SE_Printf(engine, "LogData.client = %d", logData.client);
		if (logData.client)
			SE_Printf(engine, "Last Request = %d", logData.client->lastRequest);
		*/

		if (logData.client && logData.client->lastRequest)
		{
			if (logData.client->logRequest)
			{
				char *truncatedResource = truncate(logData.client->lastRequest->resource, logData.client->truncation);
				char *percentEncodedResource = percentEncode(truncatedResource);

				if((strcmp(logData.client->lastRequest->method, "POST") == 0) || (strcmp(logData.client->lastRequest->method, "post") == 0))
				{
					char requestFmt[] = "%s [Request: %s://%s%s %s]\0";
					char *percentEncodedContent = percentEncode(logData.client->lastRequest->content);

					int	len = strlen(requestFmt) + strlen(modifiedMsg) + strlen(logData.client->lastRequest->host) + strlen(percentEncodedResource) + strlen(percentEncodedContent) + 16;

					modifiedMsg = (char*)realloc(modifiedMsg, sizeof(char) * len);
					sprintf(modifiedMsg, requestFmt, modifiedMsg, logData.client->lastRequest->m_use_ssl == 00000001 ? "https" : "http", logData.client->lastRequest->host, percentEncodedResource, percentEncodedContent);

					free(percentEncodedContent);
				}
				else
				{
					char requestFmt[] = "%s [Request: %s://%s%s]\0";
					
					int len = strlen(requestFmt) + strlen(modifiedMsg) + strlen(logData.client->lastRequest->host) + strlen(percentEncodedResource) + 16;

					modifiedMsg = (char*)realloc(modifiedMsg, sizeof(char) * len);
					sprintf(modifiedMsg, requestFmt, modifiedMsg, logData.client->lastRequest->m_use_ssl == 00000001 ? "https" : "http", logData.client->lastRequest->host, percentEncodedResource);
				}

				free(percentEncodedResource);
				free(truncatedResource);
			}

			if (logData.client->logRequestHeaders)
			{
				char requestFmt[] = "%s [Request Headers: %s]\0";
				char* percentEncodedHeaders = NULL;
				int	len = 0;

				if (logData.client->lastRequest->extraHeaders)
				{
					char* truncatedHeaders = truncate(logData.client->lastRequest->extraHeaders, logData.client->truncation);
					percentEncodedHeaders = percentEncode(truncatedHeaders);
					free(truncatedHeaders);
				}
				else
				{
					percentEncodedHeaders = (char *)malloc(sizeof(char) * 5);
					sprintf(percentEncodedHeaders, "None\0");
				}

				len = strlen(requestFmt) + strlen(modifiedMsg) + strlen(percentEncodedHeaders) + 16;

				modifiedMsg = (char*)realloc(modifiedMsg, sizeof(char) * len);
				sprintf(modifiedMsg, requestFmt, modifiedMsg, percentEncodedHeaders);

				free(percentEncodedHeaders);
			}

			if (logData.client->lastRequest->m_run_ok == HTTP_RUN_GOOD)
			{
				if (logData.client->logResponse)
				{
					char responseFmt[] = "%s [Response: %s]\0";
					char* percentEncodedBody = NULL;
					int	len = 0;

					if (logData.client->lastRequest->responseBody)
					{
						if (strlen(logData.client->lastRequest->responseBody->data) > 0)
						{
							char *truncatedBody = truncate(logData.client->lastRequest->responseBody->data, logData.client->truncation);
							percentEncodedBody = percentEncode(truncatedBody);
							free(truncatedBody);
						}
						else
						{
							percentEncodedBody = (char *)malloc(sizeof(char) * 6);
							sprintf(percentEncodedBody, "Empty\0");
						}
					}
					else
					{
						percentEncodedBody = (char *)malloc(sizeof(char) * 5);
						sprintf(percentEncodedBody, "None\0");
					}

					len = strlen(responseFmt) + strlen(modifiedMsg) + strlen(percentEncodedBody) + 16;

					modifiedMsg = (char*)realloc(modifiedMsg, sizeof(char) * len);
					sprintf(modifiedMsg, responseFmt, modifiedMsg, percentEncodedBody);

					free(percentEncodedBody);
				}

				if (logData.client->logResponseHeaders)
				{
					char responseFmt[] = "%s [Response Headers: %s]\0";
					char* percentEncodedHeaders = NULL;
					int	len = 0;

					if (logData.client->lastRequest->responseHeader)
					{
						if (strlen(logData.client->lastRequest->responseHeader->data) > 0)
						{
							char *truncatedHeaders = truncate(logData.client->lastRequest->responseHeader->data, logData.client->truncation);
							percentEncodedHeaders = percentEncode(truncatedHeaders);
							free(truncatedHeaders);
						}
						else
						{
							percentEncodedHeaders = (char *)malloc(sizeof(char) * 6);
							sprintf(percentEncodedHeaders, "Empty\0");
						}
					}
					else
					{
						percentEncodedHeaders = (char *)malloc(sizeof(char) * 5);
						sprintf(percentEncodedHeaders, "None\0");
					}

					len = strlen(responseFmt) + strlen(modifiedMsg) + strlen(percentEncodedHeaders) + 16;

					modifiedMsg = (char*)realloc(modifiedMsg, sizeof(char) * len);
					sprintf(modifiedMsg, responseFmt, modifiedMsg, percentEncodedHeaders);

					free(percentEncodedHeaders);
				}
			}
			else if (logData.client->logResponse || logData.client->logResponseHeaders)
			{
				char responseFmt[] = "%s [Response: None]\0";

				int len = strlen(responseFmt) + strlen(modifiedMsg) + 16;

				modifiedMsg = (char*)realloc(modifiedMsg, sizeof(char) * len);
				sprintf(modifiedMsg, responseFmt, modifiedMsg);
			}
		}

		//printf("Logger: modMsg: \"%s\"\n", modifiedMsg);

		// Construct user data string e.g..."[User:7, Client:BADGER]"
		logDataMsg = (char*)malloc(sizeof(char) * 256);
		sprintf(logDataMsg, "\0");

		if (logData.client && type != LOG_STPPDB)
		{
			if (logData.client->logUser)
				sprintf(logDataMsg, "[User:%d\0", logData.user);

			if (logData.client->logClient && host != NULL)
			{
				if (strlen(host) > 0)
				{
					if (strlen(logDataMsg) > 0)
						sprintf(logDataMsg + (strlen(logDataMsg) * sizeof(char)), ", \0");
					else
						sprintf(logDataMsg + (strlen(logDataMsg) * sizeof(char)), "[\0");

					sprintf(logDataMsg + (strlen(logDataMsg) * sizeof(char)), "Client:%s\0", host);
				}
			}

			if (strlen(logDataMsg) > 0)
				sprintf(logDataMsg + (strlen(logDataMsg) * sizeof(char)), "] \0");
		}

		EnterCriticalSection(&loggingCriticalSection);

		if (engine != NULL)
		{
			char *componentString;
			char *typedMsg;

			if (component != NULL && strlen(component) > 0)
			{
				componentString = (char*)malloc((strlen(component) + 16) * sizeof(char));
				sprintf(componentString, "%s - \0", component);
			}
			else
			{
				componentString = (char*)malloc(sizeof(char));
				memset(componentString, 0, 1);
			}

			typedMsg = (char*)malloc(sizeof(char) * (strlen(modifiedMsg) + strlen("[warning]") + strlen(componentString) + strlen(logDataMsg) + 16));
			switch (type)
			{
				case LOG_WARNING:
					sprintf(typedMsg, "%s %s %s%s\0", "[warning]", logDataMsg, componentString, modifiedMsg);
					break;
				case LOG_ERROR:
					sprintf(typedMsg, "%s %s %s%s\0", "[error]", logDataMsg, componentString, modifiedMsg);
					break;
				default:
					sprintf(typedMsg, "%s %s %s%s\0", "[info]", logDataMsg, componentString, modifiedMsg);
					break;
			}

			free(componentString);

			va_start(list, msg);
			SE_VPrintf(engine, typedMsg, list);
			va_end(list);

			free(typedMsg);
		}

		if (logData.client && logData.client->logToFile && logData.client->logFile)
		{
			FILE *logStream;

			if (logData.client->filePerUser)
			{
				int len = strlen((char*)logData.client->logFile) + 10;
				char *extension = strstr((char*)logData.client->logFile, ".");
				char *buf = (char*)malloc(sizeof(char) * len);
				
				memset(buf,  0, len);

				strncpy(buf, (char*)logData.client->logFile, extension - (char*)logData.client->logFile);
				sprintf(buf + strlen(buf), "_User[%d]%s\0", logData.user, extension);

				//printf("logFile: [%s]\n", buf);

				logStream = fopen((char*)buf, "a");

				free(buf);
			}
			else
				logStream = fopen((char*)logData.client->logFile, "a");

			if (logStream != NULL)
			{
				char * typedMsg = (char*)malloc(sizeof(char) * (strlen(modifiedMsg) + strlen("[warning]") + strlen(component) + strlen(logDataMsg) + 16));
				char *buf;
				
				switch (type)
				{
					case LOG_ERROR:
						sprintf(typedMsg, "%s\t%s%s - %s\0", "[error]", logDataMsg, component, modifiedMsg);
						break;
					case LOG_WARNING:
						sprintf(typedMsg, "%s\t%s%s - %s\0", "[warning]", logDataMsg, component, modifiedMsg);
						break;
					default:
						sprintf(typedMsg, "%s\t%s%s - %s\0", "[info]", logDataMsg, component, modifiedMsg);
						break;
				}

				if((buf = (char *)malloc(sizeof(char) * 64)) != NULL)
				{
					SYSTEMTIME localTime;
					GetLocalTime(&localTime);

					sprintf(buf, "[%04d:%04d]  %04d-%02d-%02d %02d:%02d:%02d-%03d  \0", GetCurrentProcessId(), GetCurrentThreadId(), localTime.wYear, localTime.wMonth, localTime.wDay, localTime.wHour, localTime.wMinute, localTime.wSecond, localTime.wMilliseconds);
					
					fputs(buf, logStream);
					free(buf);
				}

				va_start(list, msg);
				vfprintf(logStream, typedMsg, list);
				va_end(list);	

				fputs("\n", logStream);
				
				fclose(logStream);

				free(typedMsg);
			}
		}

		LeaveCriticalSection(&loggingCriticalSection);

		free(logDataMsg);
		free(modifiedMsg);
	}
}


/*BOOL CheckResponseForDynamicJS(void*				p_engine,
							   HttpRequest*			p_http_request)
{	
	int					rtn = SUCCESS;
	const signed char*	p_reg_exp = "<script\\slanguage=['"][^'"]*['"]\\stype=['"]text/javascript['"]\\ssrc=['"]([^'"]*)['"]\\s>";
	signed char**		pp_strings = NULL;
	signed int*			p_sizes = NULL;
	signed int			capacity = 0;
	BOOL				free_me = FALSE;

	EnterCriticalSection(&m_critical_section);

	if((strstr(p_http_request->responseHeader->data, "<script") == NULL)
	   ||
	   (strstr(p_http_request->responseHeader->data, "text/javascript") == NULL)
	   ||
	   (strstr(p_http_request->responseHeader->data, "src=") == NULL))
	{
		LeaveCriticalSection(&m_critical_section);
		return (SUCCESS);
	}					

	pp_strings = (signed char**)malloc(JS_SIZE*sizeof(signed char*));
	
	if(pp_strings == NULL)
	{
		char* p_err_msg = "http: CheckResponseForDynamicJS(). Error doing malloc() for pp_strings.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		LeaveCriticalSection(&m_critical_section);
		return (FAILURE);
	}

	p_sizes = (signed int*)malloc(JS_SIZE*sizeof(signed int));

	if(p_sizes == NULL)
	{
		char* p_err_msg = "http: CheckResponseForDynamicJS(). Error doing malloc() for p_sizes.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		free((void*)pp_strings);
		LeaveCriticalSection(&m_critical_section);
		return (FAILURE);
	}
	
	{
		signed int a = 0;

		for(a=0; a<JS_SIZE; a++)
		{
			pp_strings[a] = (char*)malloc(JS_STRING_SIZE*sizeof(char));

			if(pp_strings[a] == NULL)
			{
				char* p_err_msg = "http: CheckResponseForDynamicJS(). Error doing malloc() 1.";
				printf("%s\n",
					   p_err_msg);
				SE_Printf(p_engine,
						  "%s",
						  p_err_msg);

				for(a--;a>=0;a--)
				{
					free((void*)pp_strings[a]);
				}

				free((void*)pp_strings);
				free((void*)p_sizes);
				LeaveCriticalSection(&m_critical_section);
				return (FAILURE);
			}

			memset(pp_strings[a],
				   '\0',
				   JS_STRING_SIZE);
			p_sizes[a] = JS_STRING_SIZE;
		}
	}

	capacity = JS_SIZE;

	do
	{
		if(rtn == NEW_STRING_TOO_SMALL)
		{
			signed int a = 0;

			for(a=0; a<capacity; a++)
			{
				free((void*)pp_strings[a]);
				pp_strings[a] = (char*)malloc((p_sizes[a]+JS_STRING_SIZE)*sizeof(char));

				if(pp_strings[a] == NULL)
				{
					char* p_err_msg = "http: CheckResponseForDynamicJS(). Error doing malloc() 2.";
					printf("%s\n",
						   p_err_msg);
					SE_Printf(p_engine,
							  "%s",
							  p_err_msg);

					for(a=0;a<capacity;a++)
					{
						if(pp_strings[a] != NULL)
						{
							free((void*)pp_strings[a]);
						}
					}

					free((void*)pp_strings);
					free((void*)p_sizes);
					LeaveCriticalSection(&m_critical_section);
					return (FAILURE);
				}

				memset(pp_strings[a],
					   '\0',
					   (p_sizes[a]+JS_STRING_SIZE));
				p_sizes[a] += JS_STRING_SIZE;
			}
		}
		else if(rtn == NEW_STRING_ARRAY_TOO_SMALL)
		{			
			signed int a = 0;
			signed int size = p_sizes[0];

			for(a=0;a<capacity;a++)
			{				
				free((void*)pp_strings[a]);				
			}

			free((void*)pp_strings);
			free((void*)p_sizes);
			pp_strings = (signed char**)malloc((capacity+JS_SIZE)*sizeof(signed char*));
	
			if(pp_strings == NULL)
			{
				char* p_err_msg = "http: CheckResponseForDynamicJS(). Error doing malloc() 3.";
				printf("%s\n",
					   p_err_msg);
				SE_Printf(p_engine,
						  "%s",
						  p_err_msg);
				LeaveCriticalSection(&m_critical_section);
				return (FAILURE);
			}

			for(a=0; a<(capacity+JS_SIZE); a++)
			{
				pp_strings[a] = NULL;
			}

			p_sizes = (signed int*)malloc(JS_SIZE*sizeof(signed int));

			if(p_sizes == NULL)
			{
				char* p_err_msg = "http: CheckResponseForDynamicJS(). Error doing malloc() 4.";
				printf("%s\n",
					   p_err_msg);
				SE_Printf(p_engine,
						  "%s",
						  p_err_msg);
				free((void*)pp_strings);
				LeaveCriticalSection(&m_critical_section);
				return (FAILURE);
			}

			for(a=0; a<(capacity+JS_SIZE); a++)
			{
				p_sizes[a] = size;
			}
			
			for(a=0; a<(capacity+JS_SIZE); a++)
			{				
				pp_strings[a] = (char*)malloc(p_sizes[a]*sizeof(char));

				if(pp_strings[a] == NULL)
				{
					char* p_err_msg = "http: CheckResponseForDynamicJS(). Error doing malloc() 5.";
					printf("%s\n",
						   p_err_msg);
					SE_Printf(p_engine,
							  "%s",
							  p_err_msg);

					for(a=0;a<capacity;a++)
					{
						if(pp_strings[a] != NULL)
						{
							free((void*)pp_strings[a]);
						}
					}

					free((void*)pp_strings);
					free((void*)p_sizes);
					LeaveCriticalSection(&m_critical_section);
					return (FAILURE);
				}

				memset(pp_strings[a],
					   '\0',
					   p_sizes[a]);
				capacity += JS_SIZE;
			}			
		}
		
		rtn = StringParse3(p_engine,
						   p_http_request->responseHeader->data,
						   p_reg_exp,
						   1,
						   0,
						   1,
						   (5+capacity),
						   pp_strings,
						   p_sizes);
	}
	while((rtn == NEW_STRING_TOO_SMALL) || (rtn == NEW_STRING_ARRAY_TOO_SMALL));

	if(pp_strings[0][0] != '\0')
	{
		signed int found_count = 0;
		signed int required_size = 0;

		if(p_http_request->pHttpClient->m_pp_js_dynamic_urls == NULL)
		{
			free_me = TRUE;
			p_http_request->pHttpClient->m_pp_js_dynamic_urls = (signed char**)malloc(JS_SIZE*sizeof(signed char*));

			if(p_http_request->pHttpClient->m_pp_js_dynamic_urls == NULL)
			{
				char* p_err_msg = "http: Error in CheckResponseForDynamicJS(): Unable to allocate memory for m_pp_js_dynamic_urls.";
				printf("%s\n",
					   p_err_msg);
				SE_Printf(p_engine,
						  "%s",
						  p_err_msg);

				{
					signed int a = 0;

					for(a=0;a<capacity;a++)
					{						
						free((void*)pp_strings[a]);						
					}
				}

				free((void*)pp_strings);
				free((void*)p_sizes);
				LeaveCriticalSection(&m_critical_section);
				return (FAILURE);
			}

			p_http_request->pHttpClient->m_p_js_dynamic_urls_sizes = (signed int*)malloc(JS_SIZE*sizeof(signed int));

			if(p_http_request->pHttpClient->m_p_js_dynamic_urls_sizes == NULL)
			{
				char* p_err_msg = "http: Error in CheckResponseForDynamicJS(): Unable to allocate memory for m_p_js_dynamic_urls_sizes.";
				printf("%s\n",
					   p_err_msg);
				SE_Printf(p_engine,
						  "%s",
						  p_err_msg);
				
				{
					signed int a = 0;

					for(a=0;a<capacity;a++)
					{						
						free((void*)pp_strings[a]);						
					}
				}
				
				free((void*)pp_strings);
				free((void*)p_sizes);
				free((void*)p_http_request->pHttpClient->m_pp_js_dynamic_urls);
				p_http_request->pHttpClient->m_pp_js_dynamic_urls = NULL;
				LeaveCriticalSection(&m_critical_section);
				return (FAILURE);
			}

			{
				signed int a = 0;

				for(a=0; a<JS_SIZE; a++)
				{
					p_http_request->pHttpClient->m_pp_js_dynamic_urls[a] = NULL;
					p_http_request->pHttpClient->m_p_js_dynamic_urls_sizes[a] = 0;
				}
			}

			p_http_request->pHttpClient->m_js_dynamic_urls_capacity = JS_SIZE;
			p_http_request->pHttpClient->m_js_dynamic_urls_count = 0;
		}		
		
		{
			signed int a = 0;

			for(a=0; a<capacity; a++)
			{
				if(strlen(pp_strings[a]) == 0)
				{
					break;
				}

				found_count++;
			}
		}
		
		if((required_size=found_count+p_http_request->pHttpClient->m_js_dynamic_urls_count) > p_http_request->pHttpClient->m_js_dynamic_urls_capacity)
		{			
			signed char** pp_temp = p_http_request->pHttpClient->m_pp_js_dynamic_urls;
			signed int* p_temp = p_http_request->pHttpClient->m_p_js_dynamic_urls_sizes;
			p_http_request->pHttpClient->m_pp_js_dynamic_urls = (signed char**)malloc(required_size*sizeof(signed char*));

			if(p_http_request->pHttpClient->m_pp_js_dynamic_urls == NULL)
			{
				char* p_err_msg = "http: Error in CheckResponseForDynamicJS(): Error doing malloc() 6.";
				printf("%s\n",
					   p_err_msg);
				SE_Printf(p_engine,
						  "%s",
						  p_err_msg);

				{
					signed int a = 0;

					for(a=0;a<capacity;a++)
					{						
						free((void*)pp_strings[a]);						
					}
				}

				free((void*)pp_strings);
				free((void*)p_sizes);
				p_http_request->pHttpClient->m_pp_js_dynamic_urls = pp_temp;
				LeaveCriticalSection(&m_critical_section);
				return (FAILURE);
			}

			p_http_request->pHttpClient->m_p_js_dynamic_urls_sizes = (signed int*)malloc(required_size*sizeof(signed int));

			if(p_http_request->pHttpClient->m_p_js_dynamic_urls_sizes == NULL)
			{
				char* p_err_msg = "http: Error in CheckResponseForDynamicJS(): Error doing malloc() 7.";
				printf("%s\n",
					   p_err_msg);
				SE_Printf(p_engine,
						  "%s",
						  p_err_msg);

				{
					signed int a = 0;

					for(a=0;a<capacity;a++)
					{						
						free((void*)pp_strings[a]);						
					}
				}

				free((void*)pp_strings);
				free((void*)p_sizes);
				free((void*)p_http_request->pHttpClient->m_pp_js_dynamic_urls);
				p_http_request->pHttpClient->m_pp_js_dynamic_urls = pp_temp;
				p_http_request->pHttpClient->m_p_js_dynamic_urls_sizes = p_temp;
				LeaveCriticalSection(&m_critical_section);
				return (FAILURE);
			}

			{
				signed int a = 0;

				for(a=0; a<p_http_request->pHttpClient->m_js_dynamic_urls_count; a++)
				{
					p_http_request->pHttpClient->m_pp_js_dynamic_urls[a] = pp_temp[a];
					p_http_request->pHttpClient->m_p_js_dynamic_urls_sizes[a] = p_temp[a];
				}
				
				p_http_request->pHttpClient->m_js_dynamic_urls_capacity = required_size;
				free((void*)pp_temp);
				free((void*)p_temp);
			}			
		}
		
		{
			signed int a = p_http_request->pHttpClient->m_js_dynamic_urls_count;
			
			for(;a<required_size; a++)
			{
				p_http_request->pHttpClient->m_pp_js_dynamic_urls[a+required_size] = pp_strings[a];
				p_http_request->pHttpClient->m_p_js_dynamic_urls_sizes[a+required_size] = p_sizes[a];
			}
		}
				
		p_http_request->pHttpClient->m_js_dynamic_urls_count += found_count;
		free((void*)pp_strings);
		free((void*)p_sizes);
		LeaveCriticalSection(&m_critical_section);
		return (SUCCESS);
	}

	if(rtn != SUCCESS)
	{		
		signed int a = 0;

		for(a=0;a<capacity;a++)
		{			
			free((void*)pp_strings[a]);			
		}		

		free((void*)pp_strings);
		free((void*)p_sizes);				

		if(free_me == TRUE)
		{
			free((void*)p_http_request->pHttpClient->m_pp_js_dynamic_urls);
			free((void*)p_http_request->pHttpClient->m_p_js_dynamic_urls_sizes);
			p_http_request->pHttpClient->m_js_dynamic_urls_capacity = 0;
			p_http_request->pHttpClient->m_js_dynamic_urls_count = 0;
			p_http_request->pHttpClient->m_pp_js_dynamic_urls = NULL;
		}

		LeaveCriticalSection(&m_critical_section);
		return (FAILURE);
	}

	{
		signed int a = 0;

		for(a=0;a<capacity;a++)
		{			
			free((void*)pp_strings[a]);			
		}
	}

	free((void*)pp_strings);
	free((void*)p_sizes);	
	LeaveCriticalSection(&m_critical_section);
	return (SUCCESS);
}*/