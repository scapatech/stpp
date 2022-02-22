#include "web.h"

SYSTEMTIME	startupTime;
LogData		nullData;
BOOL		criticalSectionsInitialised = FALSE;
char*		wrapperLogFile = NULL;

char*	host = NULL;
char*	sslDirectory = NULL;

HMODULE hSecDll = NULL;
PSecurityFunctionTable pSFT = NULL;

SE_XLibrary engineutils;
BOOL engineUtilsLoaded = FALSE;
SE_TRACE_HOST SE_TraceHost;


int	loadJavaConnector(SE_HANDLE* engine, char* methodDesc, LogData logData);
void decorateLastResponseFunction(char** pseudoApiCall, HttpRequest* lastRequest, char* argName, char* argVal);

#ifdef WIN32
	
	BOOL APIENTRY DllMain( HANDLE hModule, DWORD dwReason, LPVOID lpReserved )
	{		
		switch(dwReason)
		{
			case DLL_PROCESS_ATTACH:
			{
				TCHAR computerName[MAX_COMPUTERNAME_LENGTH + 1];
				DWORD size = MAX_COMPUTERNAME_LENGTH + 1;
				
				GetLocalTime(&startupTime);

				InitializeCriticalSection(&loggingCriticalSection);

				if (GetComputerName(computerName, &size) > 0)
				{
					host = (char*)malloc(sizeof(char) * (strlen(computerName) + 1));
					sprintf(host, "%s\0", computerName);
				}
				else
				{
					host = (char*)malloc(sizeof(char) * 10);
					sprintf(host, "Unknown\0");
				}

				nullData.user = -1;
				nullData.client = NULL;

				initialiseLogFile(NULL, "DllMain", nullData, NULL); 

				break;
			}
			case DLL_THREAD_ATTACH:
				break;

			case DLL_THREAD_DETACH:
				break;

			case DLL_PROCESS_DETACH:
			{
				DeleteCriticalSection(&loggingCriticalSection);
				free(wrapperLogFile);
				break;
			}
			default:
				break;
		}		

		return TRUE;
	}
	
#endif

SE_INT __declspec(dllexport) SE_ComponentInitialiseProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{
	SE_INT sts = FAILURE;
	BOOL nssInitialised = FALSE;
	char methodDesc[] = "SE_ComponentInitialiseProcedure";

	InitializeCriticalSection(&m_critical_section);
	InitializeCriticalSection(&m_print_critical_section);
	InitializeCriticalSection(&m_helper_critical_section);
	InitializeCriticalSection(&m_time_critical_section);

	criticalSectionsInitialised = TRUE;

	//Log(handle, LOG_DEBUG, 0, 0, methodDesc, nullData, "NSSSSL_Version(\"%s\")", NSSSSL_GetVersion());

	setSslDirectory();

	//sslDirectory = realloc(sslDirectory, 100);
	//sprintf(sslDirectory, "sql:C:\\scapa\\temp\\runtime_certificates\0");
	
	//setupErrors();

	//Log(NULL, LOG_DEBUG, 0, 0, methodDesc, nullData, "SSL Certificates Directory:[%s]", sslDirectory);

	if(sslDirectory != NULL)
	{
		PR_Init(PR_USER_THREAD, PR_PRIORITY_NORMAL, 1);	
 		
		PR_SetConcurrency(2);				

		if(NSS_InitReadWrite(sslDirectory) == SECSuccess) 
		{
			//Log(NULL, LOG_DEBUG, 0, 0, methodDesc, nullData, "NSS_InitReadWrite Succeeded");

			PK11_SetPasswordFunc(_sslPassword);	

			if(NSS_SetDomesticPolicy() == SECSuccess)
			{
				if (SSL_CipherPrefSetDefault(SSL_RSA_WITH_NULL_MD5, PR_TRUE) == SECSuccess)
				{
					SE_XEnvironment runtimeDirectory;

					nssInitialised = TRUE;

					if (SE_XEnvironmentDir(&runtimeDirectory) != SE_XLIBRARY_ERROR)
					{
						if (runtimeDirectory.exists)
						{
							char* path = (char*)malloc(sizeof(char) * (strlen(runtimeDirectory.string) + 32));

							sprintf(path, "%s\\runtime\\engineutils.dll\0", runtimeDirectory.string);

							if (SE_XLibraryCreate(&engineutils, path) != SE_XLIBRARY_ERROR)
							{
								if (SE_XLibrarySymbol(&engineutils, "SE_TraceHost", (void**)&SE_TraceHost) != SE_XLIBRARY_ERROR)
								{
									engineUtilsLoaded = TRUE;
									sts = SUCCESS;
								}
							}

							free(path);
						}
					}
				}
				else
					Log(NULL, LOG_ERROR, 0, 0, methodDesc, nullData, "NSPR::SSL_CipherPrefSetDefault() failed");
			}
			else
				Log(NULL, LOG_ERROR, 0, 0, methodDesc, nullData, "NSPR::NSS_SetDomesticPolicy() failed");

			if (sts != SUCCESS)
				NSS_Shutdown();
		}
		else
			Log(NULL, LOG_ERROR, 0, 0, methodDesc, nullData, "NSPR::NSS_Init(\"%s\") failed", sslDirectory);
	
		if (sts != SUCCESS)
		{
			PR_Cleanup();
			free((void*)sslDirectory);
			sslDirectory = NULL;
		}
	}
	else
		Log(NULL, LOG_ERROR, 0, 0, methodDesc, nullData, "SSL certificates directory is NULL");

	if (sts == SUCCESS)
	{
		sts = FAILURE;

		if ((hSecDll = LoadLibrary("security.dll")) != NULL)
		{
			INIT_SECURITY_INTERFACE initSecurityInterface = (INIT_SECURITY_INTERFACE)GetProcAddress(hSecDll, SECURITY_ENTRYPOINT);

			if (initSecurityInterface != NULL)
			{
				if ((pSFT = (initSecurityInterface)()) != NULL)
				{
					sts = SUCCESS;
				}
				else
					Log(handle, LOG_ERROR, GetLastError(), 0, methodDesc, nullData, "Unable to obtain Security Function Table");
			}
			else
				Log(handle, LOG_ERROR, GetLastError(), 0, methodDesc, nullData, "Unable to obtain security interface - GetProcAddress() failed on security.dll");
		}
		else
			Log(handle, LOG_ERROR, GetLastError(), 0, methodDesc, nullData, "Unable to load security.dll");
	}

	if (sts != SUCCESS && nssInitialised)
	{
		NSS_Shutdown();
		PR_Cleanup();
		free((void*)sslDirectory);
		sslDirectory = NULL;
	}

	if (sts != SUCCESS && criticalSectionsInitialised)
	{
		DeleteCriticalSection(&m_print_critical_section);
		DeleteCriticalSection(&m_critical_section);
		DeleteCriticalSection(&m_helper_critical_section);
		DeleteCriticalSection(&m_time_critical_section);

		criticalSectionsInitialised = FALSE;
	}

	return sts;
}

SE_INT __declspec(dllexport) SE_ComponentFinaliseProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{		
	if(sslDirectory != NULL)
	{			
		NSS_Shutdown();
		PR_Cleanup();
		free((void*)sslDirectory);
	}	
	
	if(m_java_connector_lib_loaded)
		SE_XLibraryDelete(&m_java_connector_lib);

	if (criticalSectionsInitialised)
	{
		DeleteCriticalSection(&m_print_critical_section);
		DeleteCriticalSection(&m_critical_section);
		DeleteCriticalSection(&m_helper_critical_section);
		//DeleteCriticalSection(&loggingCriticalSection);

		criticalSectionsInitialised = FALSE;
	}

	return SUCCESS;
}

SE_INT  __declspec(dllexport) SE_ComponentExecuteProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{
	int	status = FAILURE;
	int iArg = 0;
	BOOL argsValid = TRUE;
	LogData logData;
	SE_INT id = 0;
	char *pseudoApiCall = malloc(64);

	SetLastError(0);

	memset(pseudoApiCall, 0, 64);
	GetMethodName(method, pseudoApiCall);

	SE_Identifier(handle, &logData.user);
	logData.client = NULL;

	switch(method)
	{
		case 10101:
			
			//
			// Engine special - Always called before any other calls in the main loop.
			// If return code is 0 (FALSE) no other calls in the main loop will be invoked, i.e. the user is 'blocked'.
			// Provides a way to effectively remove users from the running test.
			//
			// Actually, I don't think this is being called ??? Perhaps it only works for the ThinClient connector ???
			//

			for (iArg = 0; iArg < 1 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;

			if (argsValid)
			{
				HttpClient* pHttpClient = *(HttpClient **)arguments[0].pvalue;

				if (pHttpClient)
				{
					HttpRequest* lastRequest = getLastRequest(pHttpClient);
					if (lastRequest)
					{
						lastRequest->m_run_ok = HTTP_RUN_NOT_USED;

						logData.client = pHttpClient;

						Log(handle, LOG_LOG, 0, 0, "10101", logData, "Reset last request");
					}
				}

				status = TRUE;
			}
			break;

		case WEB_CREATE_CLIENT:

			for (iArg=0; iArg<1 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;

			if (argsValid)
				status = webCreateClient(handle, pseudoApiCall, logData, (HttpClient**)arguments[0].pvalue);

			break;

		case WEB_DESTROY_CLIENT:

			for (iArg=0; iArg<1 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;

			if (argsValid)
				status = webDestroyClient(handle, *(HttpClient**)arguments[0].pvalue);

			break;

		case WEB_LOGGING:

			for (iArg=0; iArg<14 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg == 3 || iArg == 4 || (iArg >= 6 && iArg <= 12))
					argsValid = arguments[iArg].type == SE_BYTE_T;
				else if (iArg == 1 || iArg == 13)
					argsValid = arguments[iArg].type == SE_INT_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				HttpClient*	pHttpClient;

				pHttpClient	= *(HttpClient**)arguments[0].pvalue;

				// Close the existing log file (if any) - it will be re-opened next time a log record is created, with the new settings in effect.
				if (pHttpClient->logStream != NULL)
				{
					fclose(pHttpClient->logStream);
					pHttpClient->logStream = NULL;
				}

				pHttpClient->logLevel			= *((unsigned int*)arguments[1].pvalue);
				pHttpClient->loggingUser		= atoi((char*)SE_STRING_CHARS(arguments[2].pvalue));
				pHttpClient->logToCBE			= *(char*)arguments[3].pvalue == 00000001 ? TRUE : FALSE;
				pHttpClient->logToFile			= *(char*)arguments[4].pvalue == 00000001 ? TRUE : FALSE;
				setLogFolder(handle, pseudoApiCall, logData, pHttpClient, (char*)SE_STRING_CHARS(arguments[5].pvalue));
				pHttpClient->logFilePerUser		= *(char*)arguments[6].pvalue == 00000001 ? TRUE : FALSE;
				pHttpClient->logUser			= *(char*)arguments[7].pvalue == 00000001 ? TRUE : FALSE;
				pHttpClient->logClient			= *(char*)arguments[8].pvalue == 00000001 ? TRUE : FALSE;
				pHttpClient->logRequest			= *(char*)arguments[9].pvalue == 00000001 ? TRUE : FALSE;
				pHttpClient->logRequestHeaders	= *(char*)arguments[10].pvalue == 00000001 ? TRUE : FALSE;
				pHttpClient->logResponse		= *(char*)arguments[11].pvalue == 00000001 ? TRUE : FALSE;
				pHttpClient->logResponseHeaders	= *(char*)arguments[12].pvalue == 00000001 ? TRUE : FALSE;
				pHttpClient->logTruncationCBE	= *((unsigned int*)arguments[13].pvalue);
				pHttpClient->logTruncationFile	= *((unsigned int*)arguments[14].pvalue);

				status = SUCCESS;
			}

			break;

		case WEB_GET:

			for (iArg=0; iArg<8 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg==5)
					argsValid = arguments[iArg].type == SE_BYTE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				HttpRequest*	pHttpRequest;
				HttpClient*		pHttpClient = *(HttpClient**)arguments[0].pvalue;
				char*			description = (char*)SE_STRING_CHARS(arguments[1].pvalue);
				char*			host = (char*)SE_STRING_CHARS(arguments[2].pvalue);
				char*			port = (char*)SE_STRING_CHARS(arguments[3].pvalue);
				char*			version = (char*)SE_STRING_CHARS(arguments[4].pvalue);
				char*			useSsl = (char*)arguments[5].pvalue;
				char*			headers = (char*)SE_STRING_CHARS(arguments[6].pvalue);
				char*			resource = (char*)SE_STRING_CHARS(arguments[7].pvalue);	
				char*			queryString = (char*)SE_STRING_CHARS(arguments[8].pvalue);
			
				pseudoApiCall = (char*)realloc(pseudoApiCall, sizeof(char) * (strlen(description) + strlen(pseudoApiCall) + 16));
				sprintf(pseudoApiCall, "%s '%s'\0", pseudoApiCall, description);

				//clearLastRequest(handle, pseudoApiCall, logData, pHttpClient);
				logData.client = pHttpClient;

				if ((status = webConfigureRequest(handle, pseudoApiCall, logData, pHttpClient, host, port, "GET", resource, headers, queryString, version, &pHttpRequest)) == SUCCESS)
					status = webRunRequest(handle, pseudoApiCall, logData, *useSsl, pHttpRequest);
			}
			break;

		case WEB_POST:

			for (iArg=0; iArg<9 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg==5)
					argsValid = arguments[iArg].type == SE_BYTE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				HttpRequest*	pHttpRequest;
				HttpClient*		pHttpClient = *(HttpClient**)arguments[0].pvalue;
				char*			description = (char*)SE_STRING_CHARS(arguments[1].pvalue);
				char*			host = (char*)SE_STRING_CHARS(arguments[2].pvalue);
				char*			port = (char*)SE_STRING_CHARS(arguments[3].pvalue);
				char*			version = (char*)SE_STRING_CHARS(arguments[4].pvalue);
				char*			useSsl = (char*)arguments[5].pvalue;
				char*			headers = (char*)SE_STRING_CHARS(arguments[6].pvalue);
				char*			resource = (char*)SE_STRING_CHARS(arguments[7].pvalue);	
				char*			body = (char*)SE_STRING_CHARS(arguments[8].pvalue);
				
				pseudoApiCall = (char*)realloc(pseudoApiCall, sizeof(char) * (strlen(description) + strlen(pseudoApiCall) + 16));
				sprintf(pseudoApiCall, "%s '%s'\0", pseudoApiCall, description);

				//clearLastRequest(handle, pseudoApiCall, logData, pHttpClient);
				logData.client = pHttpClient;

				if ((status = webConfigureRequest(handle, pseudoApiCall, logData, pHttpClient, host, port, "POST", resource, headers, body, version, &pHttpRequest)) == SUCCESS)
					status = webRunRequest(handle, pseudoApiCall, logData, *useSsl , pHttpRequest);
			}
			break;

		case WEB_DELETE:

			for (iArg = 0; iArg<8 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg == 5)
					argsValid = arguments[iArg].type == SE_BYTE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

				if (argsValid)
				{
					HttpRequest*	pHttpRequest;
					HttpClient*		pHttpClient = *(HttpClient**)arguments[0].pvalue;
					char*			description = (char*)SE_STRING_CHARS(arguments[1].pvalue);
					char*			host = (char*)SE_STRING_CHARS(arguments[2].pvalue);
					char*			port = (char*)SE_STRING_CHARS(arguments[3].pvalue);
					char*			version = (char*)SE_STRING_CHARS(arguments[4].pvalue);
					char*			useSsl = (char*)arguments[5].pvalue;
					char*			headers = (char*)SE_STRING_CHARS(arguments[6].pvalue);
					char*			resource = (char*)SE_STRING_CHARS(arguments[7].pvalue);
					char*			queryString = (char*)SE_STRING_CHARS(arguments[8].pvalue);

					pseudoApiCall = (char*)realloc(pseudoApiCall, sizeof(char) * (strlen(description) + strlen(pseudoApiCall) + 16));
					sprintf(pseudoApiCall, "%s '%s'\0", pseudoApiCall, description);

					//clearLastRequest(handle, pseudoApiCall, logData, pHttpClient);
					logData.client = pHttpClient;

					if ((status = webConfigureRequest(handle, pseudoApiCall, logData, pHttpClient, host, port, "DELETE", resource, headers, queryString, version, &pHttpRequest)) == SUCCESS)
						status = webRunRequest(handle, pseudoApiCall, logData, *useSsl, pHttpRequest);
				}
				break;

		case WEB_PUT:

			for (iArg = 0; iArg<9 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg == 5)
					argsValid = arguments[iArg].type == SE_BYTE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

				if (argsValid)
				{
					HttpRequest*	pHttpRequest;
					HttpClient*		pHttpClient = *(HttpClient**)arguments[0].pvalue;
					char*			description = (char*)SE_STRING_CHARS(arguments[1].pvalue);
					char*			host = (char*)SE_STRING_CHARS(arguments[2].pvalue);
					char*			port = (char*)SE_STRING_CHARS(arguments[3].pvalue);
					char*			version = (char*)SE_STRING_CHARS(arguments[4].pvalue);
					char*			useSsl = (char*)arguments[5].pvalue;
					char*			headers = (char*)SE_STRING_CHARS(arguments[6].pvalue);
					char*			resource = (char*)SE_STRING_CHARS(arguments[7].pvalue);
					char*			body = (char*)SE_STRING_CHARS(arguments[8].pvalue);

					pseudoApiCall = (char*)realloc(pseudoApiCall, sizeof(char) * (strlen(description) + strlen(pseudoApiCall) + 16));
					sprintf(pseudoApiCall, "%s '%s'\0", pseudoApiCall, description);

					//clearLastRequest(handle, pseudoApiCall, logData, pHttpClient);
					logData.client = pHttpClient;

					if ((status = webConfigureRequest(handle, pseudoApiCall, logData, pHttpClient, host, port, "PUT", resource, headers, body, version, &pHttpRequest)) == SUCCESS)
						status = webRunRequest(handle, pseudoApiCall, logData, *useSsl, pHttpRequest);
				}
				break;

		case WEB_PATCH:

			for (iArg = 0; iArg < 9 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg == 5)
					argsValid = arguments[iArg].type == SE_BYTE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				HttpRequest*	pHttpRequest;
				HttpClient*		pHttpClient = *(HttpClient**)arguments[0].pvalue;
				char*			description = (char*)SE_STRING_CHARS(arguments[1].pvalue);
				char*			host = (char*)SE_STRING_CHARS(arguments[2].pvalue);
				char*			port = (char*)SE_STRING_CHARS(arguments[3].pvalue);
				char*			version = (char*)SE_STRING_CHARS(arguments[4].pvalue);
				char*			useSsl = (char*)arguments[5].pvalue;
				char*			headers = (char*)SE_STRING_CHARS(arguments[6].pvalue);
				char*			resource = (char*)SE_STRING_CHARS(arguments[7].pvalue);
				char*			body = (char*)SE_STRING_CHARS(arguments[8].pvalue);

				pseudoApiCall = (char*)realloc(pseudoApiCall, sizeof(char) * (strlen(description) + strlen(pseudoApiCall) + 16));
				sprintf(pseudoApiCall, "%s '%s'\0", pseudoApiCall, description);

				//clearLastRequest(handle, pseudoApiCall, logData, pHttpClient);
				logData.client = pHttpClient;

				if ((status = webConfigureRequest(handle, pseudoApiCall, logData, pHttpClient, host, port, "PATCH", resource, headers, body, version, &pHttpRequest)) == SUCCESS)
					status = webRunRequest(handle, pseudoApiCall, logData, *useSsl, pHttpRequest);
			}
			break;

		case ITSM_BACKCHANNEL_GET:

			for (iArg=0; iArg<9 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg==5)
					argsValid = arguments[iArg].type == SE_BYTE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				HttpRequest*	pHttpRequest;

				HttpClient*		pHttpClient = *(HttpClient**)arguments[0].pvalue;
				char*			description = (char*)SE_STRING_CHARS(arguments[1].pvalue);
				char*			host = (char*)SE_STRING_CHARS(arguments[2].pvalue);
				char*			port = (char*)SE_STRING_CHARS(arguments[3].pvalue);
				char*			version = (char*)SE_STRING_CHARS(arguments[4].pvalue);
				char*			useSsl = (char*)arguments[5].pvalue;
				char*			headers = (char*)SE_STRING_CHARS(arguments[6].pvalue);
				char*			resource = (char*)SE_STRING_CHARS(arguments[7].pvalue);	
				char*			backChannelApiName = (char*)SE_STRING_CHARS(arguments[8].pvalue);
				char*			backChannelResource = NULL;

				pseudoApiCall = (char*)realloc(pseudoApiCall, sizeof(char) * (strlen(description) + strlen(pseudoApiCall) + 16));
				sprintf(pseudoApiCall, "%s '%s'\0", pseudoApiCall, description);

				backChannelResource = buildBackChannelResource(handle, pseudoApiCall, logData, resource, backChannelApiName, n_argument, arguments, 9, NULL);
				
				//clearLastRequest(handle, pseudoApiCall, logData, pHttpClient);
				logData.client = pHttpClient;

				if ((status = webConfigureRequest(handle, pseudoApiCall, logData, pHttpClient, host, port, "GET", backChannelResource, headers, NULL, version, &pHttpRequest)) == SUCCESS)
					if ((status = webRunRequest(handle, pseudoApiCall, logData, *useSsl , pHttpRequest)) == SUCCESS)
						if(pHttpClient->itsmValidationMode)
							status = validateBackChannelResponse(handle, pseudoApiCall, logData, pHttpClient);

				free(backChannelResource);
			}
			break;

		case ITSM_BACKCHANNEL_GET_EXTRA_PARAMS:

			for (iArg=0; iArg<10 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg==5)
					argsValid = arguments[iArg].type == SE_BYTE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				HttpRequest*	pHttpRequest;

				HttpClient*		pHttpClient = *(HttpClient**)arguments[0].pvalue;
				char*			description = (char*)SE_STRING_CHARS(arguments[1].pvalue);
				char*			host = (char*)SE_STRING_CHARS(arguments[2].pvalue);
				char*			port = (char*)SE_STRING_CHARS(arguments[3].pvalue);
				char*			version = (char*)SE_STRING_CHARS(arguments[4].pvalue);
				char*			useSsl = (char*)arguments[5].pvalue;
				char*			headers = (char*)SE_STRING_CHARS(arguments[6].pvalue);
				char*			resource = (char*)SE_STRING_CHARS(arguments[7].pvalue);	
				char*			extraParams = (char*)SE_STRING_CHARS(arguments[8].pvalue);
				char*			backChannelApiName = (char*)SE_STRING_CHARS(arguments[9].pvalue);
				char*			backChannelResource = NULL;

				pseudoApiCall = (char*)realloc(pseudoApiCall, sizeof(char) * (strlen(description) + strlen(pseudoApiCall) + 16));
				sprintf(pseudoApiCall, "%s '%s'\0", pseudoApiCall, description);

				backChannelResource = buildBackChannelResource(handle, pseudoApiCall, logData, resource, backChannelApiName, n_argument, arguments, 10, extraParams);
				
				//clearLastRequest(handle, pseudoApiCall, logData, pHttpClient);
				logData.client = pHttpClient;

				if ((status = webConfigureRequest(handle, pseudoApiCall, logData, pHttpClient, host, port, "GET", backChannelResource, headers, NULL, version, &pHttpRequest)) == SUCCESS)
					if ((status = webRunRequest(handle, pseudoApiCall, logData, *useSsl , pHttpRequest)) == SUCCESS)
						if(pHttpClient->itsmValidationMode)
							status = validateBackChannelResponse(handle, pseudoApiCall, logData, pHttpClient);

				free(backChannelResource);
			}
			break;

		case ITSM_BACKCHANNEL_POST:

			for (iArg=0; iArg<9 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg==5)
					argsValid = arguments[iArg].type == SE_BYTE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				HttpRequest*	pHttpRequest;

				HttpClient*		pHttpClient = *(HttpClient**)arguments[0].pvalue;
				char*			description = (char*)SE_STRING_CHARS(arguments[1].pvalue);
				char*			host = (char*)SE_STRING_CHARS(arguments[2].pvalue);
				char*			port = (char*)SE_STRING_CHARS(arguments[3].pvalue);
				char*			version = (char*)SE_STRING_CHARS(arguments[4].pvalue);
				char*			useSsl = (char*)arguments[5].pvalue;
				char*			headers = (char*)SE_STRING_CHARS(arguments[6].pvalue);
				char*			resource = (char*)SE_STRING_CHARS(arguments[7].pvalue);
				char*			backChannelApiName = (char*)SE_STRING_CHARS(arguments[8].pvalue);
				char*			body = NULL;

				pseudoApiCall = (char*)realloc(pseudoApiCall, sizeof(char) * (strlen(description) + strlen(pseudoApiCall) + 16));
				sprintf(pseudoApiCall, "%s '%s'\0", pseudoApiCall, description);

				body = buildBackChannelContent(handle, pseudoApiCall, logData, backChannelApiName, n_argument, arguments, 9, NULL);
				
				//clearLastRequest(handle, pseudoApiCall, logData, pHttpClient);
				logData.client = pHttpClient;

				if ((status = webConfigureRequest(handle, pseudoApiCall, logData, pHttpClient, host, port, "POST", resource, headers, body, version, &pHttpRequest)) == SUCCESS)
					if ((status = webRunRequest(handle, pseudoApiCall, logData, *useSsl , pHttpRequest)) == SUCCESS)
						if(pHttpClient->itsmValidationMode)
							status = validateBackChannelResponse(handle, pseudoApiCall, logData, pHttpClient);

				free(body);
			}
			break;

		case ITSM_BACKCHANNEL_POST_EXTRA_PARAMS:

			for (iArg=0; iArg<10 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg==5)
					argsValid = arguments[iArg].type == SE_BYTE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				HttpRequest*	pHttpRequest;

				HttpClient*		pHttpClient = *(HttpClient**)arguments[0].pvalue;
				char*			description = (char*)SE_STRING_CHARS(arguments[1].pvalue);
				char*			host = (char*)SE_STRING_CHARS(arguments[2].pvalue);
				char*			port = (char*)SE_STRING_CHARS(arguments[3].pvalue);
				char*			version = (char*)SE_STRING_CHARS(arguments[4].pvalue);
				char*			useSsl = (char*)arguments[5].pvalue;
				char*			headers = (char*)SE_STRING_CHARS(arguments[6].pvalue);
				char*			resource = (char*)SE_STRING_CHARS(arguments[7].pvalue);	
				char*			extraParams = (char*)SE_STRING_CHARS(arguments[8].pvalue);
				char*			backChannelApiName = (char*)SE_STRING_CHARS(arguments[9].pvalue);
				char*			body = NULL;

				pseudoApiCall = (char*)realloc(pseudoApiCall, sizeof(char) * (strlen(description) + strlen(pseudoApiCall) + 16));
				sprintf(pseudoApiCall, "%s '%s'\0", pseudoApiCall, description);

				body = buildBackChannelContent(handle, pseudoApiCall, logData, backChannelApiName, n_argument, arguments, 10, extraParams);
				
				//clearLastRequest(handle, pseudoApiCall, logData, pHttpClient);
				logData.client = pHttpClient;

				if ((status = webConfigureRequest(handle, pseudoApiCall, logData, pHttpClient, host, port, "POST", resource, headers, body, version, &pHttpRequest)) == SUCCESS)
					if ((status = webRunRequest(handle, pseudoApiCall, logData, *useSsl , pHttpRequest)) == SUCCESS)
						if(pHttpClient->itsmValidationMode)
							status = validateBackChannelResponse(handle, pseudoApiCall, logData, pHttpClient);

				free(body);
			}
			break;


		case WEB_REDIRECT:
			
			status = SUCCESS; // no-op
			break;

		case WEB_SET_USER:

			for (iArg = 0; iArg < 4 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				HttpClient* pHttpClient = *(HttpClient**)arguments[0].pvalue;

				char* dom = (char*)SE_STRING_CHARS(arguments[1].pvalue);
				char* usr = (char*)SE_STRING_CHARS(arguments[2].pvalue);
				char* pwd = (char*)SE_STRING_CHARS(arguments[3].pvalue);

				pHttpClient->userDomain = (char*)realloc(pHttpClient->userDomain, sizeof(char) * (strlen(dom) + 1));
				sprintf(pHttpClient->userDomain, "%s\0", dom);

				pHttpClient->userName = (char*)realloc(pHttpClient->userName, sizeof(char) * (strlen(usr) + 1));
				sprintf(pHttpClient->userName, "%s\0", usr);

				pHttpClient->userPassword = (char*)realloc(pHttpClient->userPassword, sizeof(char) * (strlen(pwd) + 1));
				sprintf(pHttpClient->userPassword, "%s\0", pwd);

				status = SUCCESS;
			}
			break;


		case WEB_CONFIGURE_KEEPALIVE:

			for (iArg = 0; iArg < 3 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else
					argsValid = arguments[iArg].type == SE_INT_T;

			if (argsValid)
			{
				HttpClient* pHttpClient = *(HttpClient**)arguments[0].pvalue;

				pHttpClient->keepAliveTimeout = (long long)*((int *)arguments[1].pvalue);
				pHttpClient->keepAliveMaxTransactions = *((int *)arguments[2].pvalue);
				
				status = SUCCESS;
			}
			break;

		case WEB_SET_CERTS_NICKNAME:

			for (iArg = 0; iArg < 2 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				HttpClient* pHttpClient = *(HttpClient**)arguments[0].pvalue;

				char* nickname = (char*)SE_STRING_CHARS(arguments[1].pvalue);
				
				int len = nickname != NULL ? strlen(nickname) : 0;
				
				if (len == 0)
				{
					free(pHttpClient->sslNickname);
					pHttpClient->sslNickname = NULL;
				}
				else
				{
					pHttpClient->sslNickname = realloc(pHttpClient->sslNickname, len + 1);
					memcpy(pHttpClient->sslNickname, nickname, len);
					memset(pHttpClient->sslNickname + len, 0, 1);
				}

				status = SUCCESS;
			}
			break;

		case ITSM_VALIDATION_MODE:

			for (iArg=0; iArg<2 && argsValid; iArg++)
				if(iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg==1)
					argsValid = arguments[iArg].type == SE_BYTE_T;

			if (argsValid)
			{
				HttpClient*		pHttpClient = *(HttpClient**)arguments[0].pvalue;
				char*			itsmValidationMode = (char*)arguments[1].pvalue;
				pHttpClient->itsmValidationMode = *itsmValidationMode == 1 ? TRUE : FALSE;
				status = SUCCESS;
			}
			break;

		case WEB_PARSE_RESPONSE:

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

				decorateLastResponseFunction(&pseudoApiCall, getLastRequest(pHttpClient), NULL, NULL);

				logData.client = pHttpClient;

				status = httpParseLastResponse( handle,
												pseudoApiCall,
												logData,
												pHttpClient,
												(char*)SE_STRING_CHARS(arguments[1].pvalue),
												(char*)SE_STRING_CHARS(arguments[2].pvalue),
												*((int *) arguments[3].pvalue),
												(SE_STRING*)(arguments[4].pvalue));

			}
			break;

		case WEB_PARSE_RESPONSE_REGEX:

			for (iArg=0; iArg<n_argument && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg == 2)
					argsValid = arguments[iArg].type == SE_INT_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				HttpClient*	pHttpClient = *(HttpClient**)arguments[0].pvalue;
				char* regex = (char*)SE_STRING_CHARS(arguments[1].pvalue);
				int occurrence = *((int *)arguments[2].pvalue);
				int groupCount = n_argument - 3;
				int* resultBufferSizes = (int*)malloc(sizeof(int) * groupCount);
				char** resultBuffers = (char**)malloc(sizeof(char*) * groupCount);
				int i=0;				

				decorateLastResponseFunction(&pseudoApiCall, getLastRequest(pHttpClient), "Regex", regex);

				for (i=0; i<groupCount; i++)
				{
					resultBufferSizes[i] = (((SE_STRING *)arguments[i+3].pvalue)->size - 2);
					resultBuffers[i] = (char*)SE_STRING_CHARS(arguments[i+3].pvalue);
				}

				logData.client = pHttpClient;

				status = httpParseLastResponseRegex(handle,
													pseudoApiCall,
													logData,
													pHttpClient,
													regex,
													occurrence,
													resultBuffers,
													resultBufferSizes,
													groupCount);

				free(resultBufferSizes);
				free(resultBuffers);
			}

			break;

		case WEB_PARSE_RESPONSE_JSON:

			for (iArg = 0; iArg<n_argument && argsValid; iArg++)
				argsValid = iArg == 0 ? arguments[iArg].type == SE_OPAQUE_T : arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				HttpClient*	pHttpClient = *(HttpClient**)arguments[0].pvalue;
				char* query = (char*)SE_STRING_CHARS(arguments[1].pvalue);

				decorateLastResponseFunction(&pseudoApiCall, getLastRequest(pHttpClient), "Query", query);

				logData.client = pHttpClient;

				status = httpParseLastResponseJSON(handle, pseudoApiCall, logData, pHttpClient, query, (SE_STRING*)(arguments[2].pvalue));
			}

			break;

		case WEB_GET_RESPONSE:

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

				decorateLastResponseFunction(&pseudoApiCall, getLastRequest(pHttpClient), NULL, NULL);

				logData.client = pHttpClient;

				status = httpGetLastResponse(	handle,
												pseudoApiCall,
												logData,
												pHttpClient,
												*(char*)arguments[1].pvalue == 00000001 ? TRUE : FALSE,
												(SE_STRING*)(arguments[2].pvalue));
			}
			break;

		case WEB_VALIDATE_RESPONSE:

			for (iArg=0; iArg<3 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg == 2)
					argsValid = arguments[iArg].type == SE_BYTE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				HttpClient*	pHttpClient = *(HttpClient**)arguments[0].pvalue;

				decorateLastResponseFunction(&pseudoApiCall, getLastRequest(pHttpClient), NULL, NULL);

				logData.client = pHttpClient;

				status = httpValidateLastResponse(	handle,
													pseudoApiCall,
													logData,
													pHttpClient,
													(char*)SE_STRING_CHARS(arguments[1].pvalue),
													*(char*)arguments[2].pvalue == 00000001 ? TRUE : FALSE);
			}
			break;

		case WEB_SET_PROXY:

			for (iArg=0; iArg<3 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				logData.client = *(HttpClient**)arguments[0].pvalue;

				status = httpSetProxy(	handle,
										logData.client,
										(char*)SE_STRING_CHARS(arguments[1].pvalue),
										(char*)SE_STRING_CHARS(arguments[2].pvalue));
			}
			break;

		case WEB_EMPTY_COOKIE_JAR:

			for (iArg=0; iArg<1 && argsValid; iArg++)
				argsValid = arguments[iArg].type == SE_OPAQUE_T;

			if (argsValid)
			{
				logData.client = *(HttpClient**)arguments[0].pvalue;

				status = httpEmptyCookieJar(handle,	logData.client);
			}
			break;

		case WEB_SET_COOKIE:

			for (iArg=0; iArg<6 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg == 5)
					argsValid = arguments[iArg].type == SE_BYTE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				Cookie* cookie = createCookie((char*)SE_STRING_CHARS(arguments[1].pvalue));
				char* path = (char*)SE_STRING_CHARS(arguments[2].pvalue);
				char* name = (char*)SE_STRING_CHARS(arguments[3].pvalue);
				char* rawValue = (char*)SE_STRING_CHARS(arguments[4].pvalue);
				char* value = NULL;

				cookie->name = (char*)malloc(((sizeof(char))*(strlen(name)))+1);
				strncpy(cookie->name, name, (strlen(name)+1));

				cookie->path = (char*)malloc(((sizeof(char))*(strlen(path))) + 1);
				strncpy(cookie->path, path, (strlen(path) + 1));

				if (*(char*)arguments[5].pvalue == 00000001)
					value = urlEncode(rawValue, FALSE);
				else
				{
					value = (char*)malloc(sizeof(char) * (strlen(rawValue) + 1));
					sprintf(value, "%s\0", rawValue);
				}

				cookie->value = (char*)malloc(((sizeof(char))*(strlen(value)))+1);
				strncpy(cookie->value, value, (strlen(value)+1));

				logData.client = *(HttpClient**)arguments[0].pvalue;

				status = addCookieToJar(handle, pseudoApiCall, logData, logData.client, cookie);

				free(value);
			}
			break;

		case WEB_SET_RETRIES:

			for (iArg=0; iArg<2 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else
					argsValid = arguments[iArg].type == SE_INT_T;

			if (argsValid)
			{
				logData.client = *(HttpClient**)arguments[0].pvalue;
				
				status = httpSetRetries(handle, 
										logData.client,
										*((int*)arguments[1].pvalue));
			}
			break;

		case WEB_SET_TIMEOUT:

			for (iArg=0; iArg<2 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else
					argsValid = arguments[iArg].type == SE_INT_T;

			if (argsValid)
			{
				logData.client = *(HttpClient**)arguments[0].pvalue;

				status = httpSetTimeout(handle, 
										logData.client,
										*((int*)arguments[1].pvalue));
			}
			break;

		case WEB_SET_VALID_RESPONSE_CODES:

			for (iArg=0; iArg<2 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				char *codes = (char*)SE_STRING_CHARS(arguments[1].pvalue);
				int len = strlen(pseudoApiCall) + strlen(codes) + 8;
				char *temp = (char*)malloc(sizeof(char) * (strlen(pseudoApiCall) + 1));
				sprintf(temp, "%s\0", pseudoApiCall);

				pseudoApiCall = (char*)realloc(pseudoApiCall, sizeof(char) * len);
				
				sprintf(pseudoApiCall, "%s(%s)\0", temp, codes);

				free(temp);

				logData.client = *(HttpClient**)arguments[0].pvalue;

				status = httpSetValidResponseCodes(	handle,
													*(HttpClient**)arguments[0].pvalue,
													codes);
			}
			break;

		case WEB_CLOSE_KEEP_ALIVE_SOCKETS:

			for (iArg=0; iArg<1 && argsValid; iArg++)
				argsValid = arguments[iArg].type == SE_OPAQUE_T;

			if (argsValid)
			{
				logData.client = *(HttpClient**)arguments[0].pvalue;

				status = closeKeepAliveSockets(	handle,	pseudoApiCall, logData,	logData.client);
			}
			break;

		case WEB_SET_NAGLE_ALGORITHM:

			for (iArg=0; iArg<2 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else
					argsValid = arguments[iArg].type == SE_BYTE_T;

			if (argsValid)
			{
				logData.client = *(HttpClient**)arguments[0].pvalue;

				status = httpSetNagleAlgorithm(handle, logData.client, *(char*)arguments[1].pvalue != 0);
			}
			break;

		case WEB_SET_CLIENT_IP_ADDRESS:

			for (iArg=0; iArg<2 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				logData.client = *(HttpClient**)arguments[0].pvalue;

				logData.client->clientIPAddress = (char*)SE_STRING_CHARS(arguments[1].pvalue);

				status = SUCCESS;
			}

			break;

		case STRING_URL_ENCODE:

			for (iArg=0; iArg<3 && argsValid; iArg++)
				if (iArg == 1)
					argsValid = arguments[iArg].type == SE_BYTE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				status = httpURLEncode(	handle,
										pseudoApiCall,
										logData,
										(char*)SE_STRING_CHARS(arguments[0].pvalue),
										*(char*)arguments[1].pvalue == 00000001 ? TRUE : FALSE,
										(SE_STRING*)(arguments[2].pvalue));
			break;

		case STRING_URL_DECODE:

			for (iArg=0; iArg<2 && argsValid; iArg++)
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				status = httpURLDecode(	handle,
										pseudoApiCall,
										logData,
										(char*)SE_STRING_CHARS(arguments[0].pvalue),
										(SE_STRING*)(arguments[1].pvalue));
			break;


		case STRING_BASE64_ENCODE:

			for (iArg = 0; iArg<2 && argsValid; iArg++)
				argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				status = httpBase64Encode(	handle,
											pseudoApiCall,
											logData,
											(char*)SE_STRING_CHARS(arguments[0].pvalue),
											(SE_STRING*)(arguments[1].pvalue));
			break;

		case STRING_BASE64_DECODE:

			for (iArg = 0; iArg<2 && argsValid; iArg++)
				argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				status = httpBase64Decode(handle,
				pseudoApiCall,
				logData,
				(char*)SE_STRING_CHARS(arguments[0].pvalue),
				(SE_STRING*)(arguments[1].pvalue));
			break;

		case STRING_JSON_QUERY:

			for (iArg = 0; iArg<3 && argsValid; iArg++)
				argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				status = httpJSONQuery(handle,
				pseudoApiCall,
				logData,
				(char*)SE_STRING_CHARS(arguments[0].pvalue),
				(char*)SE_STRING_CHARS(arguments[1].pvalue),
				(SE_STRING*)(arguments[2].pvalue));
			break;

		case STRING_GET_LENGTH:

			for (iArg=0; iArg<2 && argsValid; iArg++)
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				status = getStringLength(	handle,
											logData,
											(char*)SE_STRING_CHARS(arguments[0].pvalue),
											(SE_STRING*)(arguments[1].pvalue));
			break;

		case STRING_ADD_NUMERICS:

			for (iArg=0; iArg<3 && argsValid; iArg++)
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				status = addNumericStrings(	handle,
											logData,
											(char*)SE_STRING_CHARS(arguments[0].pvalue),
											(char*)SE_STRING_CHARS(arguments[1].pvalue),
											(SE_STRING*)(arguments[2].pvalue));
			break;

		case STRING_REPLACE_CHAR:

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

		case STRING_GET_CHAR:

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

		case STRING_PARSE_REGEX:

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

		case STRING_EXTRACT:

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

		case STRING_REPLACE:
			{
				unsigned int capacity = 0;

				for (iArg=0; iArg<4 && argsValid; iArg++)
					if (iArg == 3)
						argsValid = arguments[iArg].type == SE_LONG_T;
					else
						argsValid = arguments[iArg].type == SE_STRING_T;

				capacity = (((SE_STRING *)arguments[0].pvalue)->size - 2);

				if (argsValid)
					if (StringReplace3	(handle,
										(signed char*)SE_STRING_CHARS(arguments[0].pvalue),
										&capacity,
										(signed char*)SE_STRING_CHARS(arguments[1].pvalue),
										(signed char*)SE_STRING_CHARS(arguments[2].pvalue),
										*((long*)arguments[3].pvalue) > 0))
						status = SUCCESS;
					else
					{
						if (capacity > (unsigned int)(((SE_STRING *)arguments[0].pvalue)->size - 2))
							Log(handle, LOG_ERROR, 0, 0, pseudoApiCall, logData, "Cannot store result string in arg 0 - Result string length is %d characters, but arg capacity is only %d", capacity, ((SE_STRING *)arguments[0].pvalue)->size - 2); 
						else
							Log(handle, LOG_ERROR, 0, 0, pseudoApiCall, logData, "StringReplace3() failed unexpectedly (result string length %d, capacity %d)", capacity, ((SE_STRING *)arguments[0].pvalue)->size - 2); 
					}

			}
			break;

		case STRING_PRINT:

			// This is the original printString. It doesn't have a client handle, so cannot access logging settings.
			// So, it should never log directly to file, only to the engine (and thus to the CBE log).

			for (iArg=0; iArg<1 && argsValid; iArg++)
				argsValid = arguments[iArg].type == SE_STRING_T;

			//printf("STRING_PRINT: [%s]\n", (unsigned char*)SE_STRING_CHARS(arguments[0].pvalue));

			if (argsValid)
			{
				int sz = SE_STRING_SIZE(arguments[0].pvalue);
				char *percentEncodedString = escapePercent((char*)SE_STRING_CHARS(arguments[0].pvalue), &sz);
				
				// Log type LOG_LOG_SE means always log, but only to the engine, not to file.
				
				Log(handle, LOG_LOG_SE, 0, 0, pseudoApiCall, logData, percentEncodedString);
				
				free(percentEncodedString);
				
				status = SUCCESS;
			}

			break;

		case WEB_LOG:

			for (iArg=0; iArg<2 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				/*{
					stepThruMBCS((char*)SE_STRING_CHARS(arguments[1].pvalue));
				}*/

				int sz = SE_STRING_SIZE(arguments[1].pvalue);
				char *percentEncodedString = escapePercent((char*)SE_STRING_CHARS(arguments[1].pvalue), &sz);

				logData.client = *(HttpClient**)arguments[0].pvalue;

				Log(handle, LOG_LOG, 0, 0, pseudoApiCall, logData, percentEncodedString);
				
				free(percentEncodedString);
				
				status = SUCCESS;
			}

			break;

		case WEB_TLOG:

			for (iArg = 0; iArg<3 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else if (iArg == 1)
					argsValid = arguments[iArg].type == SE_INT_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
			{
				int sz = SE_STRING_SIZE(arguments[2].pvalue);
				char *percentEncodedString = escapePercent((char*)SE_STRING_CHARS(arguments[2].pvalue), &sz);

				logData.client = *(HttpClient**)arguments[0].pvalue;

				Log(handle, *((int*)arguments[1].pvalue), 0, 0, pseudoApiCall, logData, percentEncodedString);

				free(percentEncodedString);

				status = SUCCESS;
			}

			break;

		case STRING_SET:

			for (iArg=0; iArg<2 && argsValid; iArg++)
				argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				status = setString(	handle,
									pseudoApiCall,
									logData,
									arguments[1].pvalue,
									(char*)SE_STRING_CHARS(arguments[0].pvalue));
			break;

		case STRING_PARSE:

			for (iArg=0; iArg<5 && argsValid; iArg++)
				if (iArg == 3)
					argsValid = arguments[iArg].type == SE_INT_T;
				else
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				
				status = parseString(	handle,
										pseudoApiCall,
										logData,
										(char*)SE_STRING_CHARS(arguments[0].pvalue),
										(char*)SE_STRING_CHARS(arguments[1].pvalue),
										(char*)SE_STRING_CHARS(arguments[2].pvalue),
										*((int*)arguments[3].pvalue),
										(SE_STRING*)(arguments[4].pvalue));		   
			break;

		case STRING_GENERATE_GUID:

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
					Log(handle, LOG_ERROR, 0, 0, pseudoApiCall, logData, "Result string argument is too small for result:\"%s\". Required:%d, Capacity:%d (assuming the argument is parameterised)", result, strlen(result), ((SE_STRING *)arguments[2].pvalue)->size - 2);
					
				free(result);
			}

			break;

		case STPPDB_SET_PROPERTY:

			for (iArg=0; iArg<2 && argsValid; iArg++)
					argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				status = SetStppdbProperty(	handle,
											(signed char*)SE_STRING_CHARS(arguments[0].pvalue),
											(signed char*)SE_STRING_CHARS(arguments[1].pvalue),
											FALSE);
			break;

		case TIME_GET_CURRENT:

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
						Log(handle, LOG_ERROR, 0, 0, pseudoApiCall, logData, "Result string argument is too small for result:\"%s\". Required:%d, Capacity:%d (assuming the argument is parameterised)", result, strlen(result), ((SE_STRING *)arguments[1].pvalue)->size - 2);
				}
				free(result);
			}
			break;

		case TIME_GET_CURRENT_UNIX:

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
						Log(handle, LOG_ERROR, 0, 0, pseudoApiCall, logData, "Result string argument is too small for result:\"%s\". Required:%d, Capacity:%d (assuming the argument is parameterised)", result, strlen(result), ((SE_STRING *)arguments[0].pvalue)->size - 2);
				}
				free(result);
			}
			break;

		case TIME_GET_CURRENT_UNIX_MILLIS:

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
						Log(handle, LOG_ERROR, 0, 0, pseudoApiCall, logData, "Result string argument is too small for result:\"%s\". Required:%d, Capacity:%d (assuming the argument is parameterised)", result, strlen(result), ((SE_STRING *)arguments[0].pvalue)->size - 2);
				}
				else
					Log(handle, LOG_ERROR, GetLastError(), 0, pseudoApiCall, logData, "Cannot store \"%s\" in Parameter for Arg 0. CurrentUnixTimeMillis() failed", result); 
	
				free(result);
			}
			break;

		case FILE_CREATE:

			for (iArg=0; iArg<2 && argsValid; iArg++)
				argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				if ((status = createFile((const char*)SE_STRING_CHARS(arguments[0].pvalue), (const char*)SE_STRING_CHARS(arguments[1].pvalue))) == FAILURE)
					Log(handle, LOG_ERROR, GetLastError(), 0, pseudoApiCall, logData, "createFile(\"%s\") failed", (const char*)SE_STRING_CHARS(arguments[0].pvalue)); 
	
			break;

		case FILE_DELETE:

			for (iArg=0; iArg<1 && argsValid; iArg++)
				argsValid = arguments[iArg].type == SE_STRING_T;

			if (argsValid)
				if ((status = deleteFile((const char*)SE_STRING_CHARS(arguments[0].pvalue))) == FAILURE)
					Log(handle, LOG_ERROR, GetLastError(), 0, pseudoApiCall, logData, "deleteFile(\"%s\") failed", (const char*)SE_STRING_CHARS(arguments[0].pvalue)); 
	
			break;

		case SLEEP:

			for (iArg=0; iArg<2 && argsValid; iArg++)
				if (iArg == 0)
					argsValid = arguments[iArg].type == SE_OPAQUE_T;
				else
					argsValid = arguments[iArg].type == SE_INT_T;

			if (argsValid)
			{
				int sleepTime = *((int *)arguments[1].pvalue);
				char *temp = (char*)malloc(sizeof(char) * (strlen(pseudoApiCall) + 1));
				
				sprintf(temp, "%s\0", pseudoApiCall);

				pseudoApiCall = (char*)realloc(pseudoApiCall, sizeof(char) * (strlen(temp) + 24));
				
				sprintf(pseudoApiCall, "%s(%d ms)\0", temp, sleepTime);

				free(temp);

				if (sleepTime > 0)
					Sleep(sleepTime);
				
				logData.client = *(HttpClient**)arguments[0].pvalue;

				status = SUCCESS;
			}

			break;

		case JAVA_STARTUP:
		case JAVA_START_LOOP:		
		case JAVA_END_MAIN_LOOP_ON_FIRST_FAIL:
		case JAVA_CONVERT_STRING_JAVA2SCAPA:
		case JAVA_CONVERT_STRING_SCAPA2JAVA:		
		case JAVA_CALL_STATIC_OBJECT_FUNCTION:		
		case JAVA_MEMORY_SAVING_OFF:
		case JAVA_MEMORY_SAVING_ON:
		case JAVA_GARBAGE_COLLECTION:
		case JAVA_CLEANUP:

			if(loadJavaConnector(handle, pseudoApiCall, logData) == SUCCESS)
				status = (*m_pf_java_connector_SE_ComponentExecuteProcedure)(handle, method, special, n_argument, arguments);

			break;

		default:

			Log(handle, LOG_ERROR, 0, 0, pseudoApiCall, logData, "SE_ComponentExecuteProcedure received unknown procedure id: %d", method);

			break;
	}

	if (status == SUCCESS)
	{
		if (logData.client)
			Log(handle, method==WEB_LOG || method==WEB_TLOG ? LOG_DEBUG : LOG_INFO, 0, 0, pseudoApiCall, logData, "Succeeded");

	}
	else if (!argsValid)
		Log(handle, LOG_INFO, 0, 0, pseudoApiCall, logData, "There was an unexpected problem matching the actual pseudo-api call arguments in the TestComponent with those specified in the corresponding Connector");

	free(pseudoApiCall);

	return status;
}

/**
 * Modifies the pseudoApiCall string (which will be one that uses the last response)
 * so that it includes a reference to the request (webGet, or whatever) that
 * received that response
 */
void decorateLastResponseFunction(char** pseudoApiCall, HttpRequest* lastRequest, char* argName, char* argVal)
{
	if (lastRequest && lastRequest->m_run_ok != HTTP_RUN_NOT_USED)
	{
		if (lastRequest->pseudoApiDesc && strlen(lastRequest->pseudoApiDesc))
		{
			char *originalPseudoApi = (char*)malloc(sizeof(char) * (strlen(*pseudoApiCall) + 1));
			sprintf(originalPseudoApi, "%s\0", *pseudoApiCall);

			if (argName && strlen(argName) && argVal)
			{
				*pseudoApiCall = (char*)realloc(*pseudoApiCall, sizeof(char) * (strlen(lastRequest->pseudoApiDesc) + strlen(originalPseudoApi) + strlen(argName) + strlen(argVal) + 16));
				sprintf(*pseudoApiCall, "%s (%s) (%s:[%s])\0", originalPseudoApi, lastRequest->pseudoApiDesc, argName, argVal);
			}
			else
			{
				*pseudoApiCall = (char*)realloc(*pseudoApiCall, sizeof(char) * (strlen(lastRequest->pseudoApiDesc) + strlen(originalPseudoApi) + 4));
				sprintf(*pseudoApiCall, "%s (%s)\0", originalPseudoApi, lastRequest->pseudoApiDesc);
			}

			free(originalPseudoApi);
		}
	}
}

SE_INT parseString(SE_HANDLE* engine, char* methodDesc, LogData logData, char* source, char* startDelim, char* endDelim, int occurrence, SE_STRING* result)
{
	SE_INT	rtn = FAILURE;
	int		tmpOccurrence = occurrence;
	int		required = -1;

	if (tmpOccurrence < 1)
	{
		Log(engine, LOG_ERROR, 0, 0, methodDesc, logData, "'Occurence' argument value must be greater than zero");
	}
	else
	{
		tmpOccurrence -= 1;	// In presentation 1 means first, but in implementation, 0 means first.

		rtn = parse(engine, startDelim, endDelim, &tmpOccurrence, result, source, &required);

		switch (rtn)
		{
		case PARSE_STRING_FOUND:

			rtn = SUCCESS;
			break;

		case PARSE_STRING_NOT_FOUND:

			Log(engine, LOG_ERROR, 0, 0, methodDesc, logData, "No match");
			break;

		case PARSE_STRING_RESULT_STRING_TOO_SMALL:

			Log(engine, LOG_ERROR, 0, 0, methodDesc, logData, "Result string argument too small. Required:%d, Capacity:%d (assuming the argument is parameterised)", required, result->size - 2);
			break;

		default:
			Log(engine, LOG_ERROR, 0, 0, methodDesc, logData, "Unexpected parse() failure (return code:%d)", rtn);
			break;
		}
	}

	return rtn;
}

SE_INT httpEmptyCookieJar(SE_HANDLE* handle, HttpClient* pHttpClient)
{
	Cookie** ppCookie = pHttpClient->cookieJar.cookies;

	for (int i = 0; i < pHttpClient->cookieJar.size; i++)
		if (ppCookie[i] != NULL)
		{
			//destroyCookie(*ppCookie);
			destroyCookie(ppCookie[i]);
			ppCookie[i] = NULL;
		}

	return SUCCESS;
}

SE_INT httpParseLastResponse(SE_HANDLE*	handle, char *methodDesc, LogData logData, HttpClient* client, char* start, char* finish, int occurrence, SE_STRING* result)
{
	SE_INT	rtn = FAILURE;
	int		skip = occurrence;
	int		size = -1;

	if (skip > 0)
	{
		HttpRequest* lastRequest = getLastRequest(client);

		if (decodeResponse(handle, methodDesc, logData, lastRequest))
		{
			skip -= 1;

			if ((rtn = parse(handle, start, finish, &skip, result, lastRequest->responseHeader->data, &size)) == PARSE_STRING_NOT_FOUND)
				rtn = parse(handle, start, finish, &skip, result, lastRequest->responseBody->data, &size);

			switch (rtn)
			{
			case PARSE_STRING_FOUND:

				rtn = SUCCESS;
				break;

			case PARSE_STRING_RESULT_STRING_TOO_SMALL:
				Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Unable to get string from last response. Criteria:[Start:\"%s\", Finish:\"%s\", Skip:%d] - Result string argument is too small. Required:%d, Capacity:%d (assuming the argument is parameterised)", start, finish, occurrence, size, result->size - 2);
				break;

			case PARSE_STRING_NOT_FOUND:

				Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Unable to find string in last response. Criteria:[Start:\"%s\", Finish:\"%s\", Skip:%d]", start, finish, occurrence);
				break;

			default:
				Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Unexpected return code (%d) from parseResponse() function", rtn);
			}
		}
	}
	else
		Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "'Occurence' argument value must be greater than zero");

	return rtn;
}

SE_INT httpParseLastResponseRegex(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpClient* client, char* regex, int occurrence, char** resultBuffers, int* resultBufferSizes, int groupCount)
{
	SE_INT	rtn = FAILURE;

	if (occurrence > 0)
	{
		char* fullResponse = NULL;

		if (getLastResponse(handle, methodDesc, logData, client, TRUE, &fullResponse) == SUCCESS)
			rtn = parseStringRegex2(handle, methodDesc, logData, client, fullResponse, regex, occurrence, resultBuffers, resultBufferSizes, groupCount);

		free(fullResponse);
	}
	else
		Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "'Occurrence' argument value must be greater than zero");

	return rtn;
}

SE_INT httpParseLastResponseJSON(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpClient* client, char* query, SE_STRING* result)
{
	SE_INT	rtn = FAILURE;

	char* fullResponse = NULL;

	if (getLastResponse(handle, methodDesc, logData, client, FALSE, &fullResponse) == SUCCESS)
		rtn = httpJSONQuery(handle, methodDesc, logData, fullResponse, query, result);

	free(fullResponse);

	return rtn;
}

SE_INT parseStringRegex2(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpClient* client, char* searchString, char* regex, int occurrence, char** resultBuffers, int* resultBufferSizes, int groupCount)
{
	SE_INT rtn = FAILURE;
	int matches = occurrence;
	int groups = groupCount;
	int* bufferSizesCache = (int*)malloc(sizeof(int) * groupCount);
	int i = 0;

	for (i = 0; i < groupCount; i++)
		bufferSizesCache[i] = resultBufferSizes[i];

	if (StringParse4(handle, searchString, regex, &matches, resultBuffers, resultBufferSizes, &groups))
	{
		rtn = SUCCESS;
	}
	else
	{
		if (matches > 0)
		{
			if (matches >= occurrence)
			{
				if (groups >= groupCount)
				{
					BOOL errorLogged = FALSE;

					for (i = 0; i < groupCount && !errorLogged; i++)
					{
						if (resultBufferSizes[i] > bufferSizesCache[i])
						{
							errorLogged = TRUE;
							Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Results buffer capacity too small for result, in matching group %d. Required:%d, Capacity:%d (assuming the argument is parameterised). Regex:[%s]", i, resultBufferSizes[i], bufferSizesCache[i], regex);
						}
					}

					if (!errorLogged)
						Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Unexpected error. Regex:[%s]", regex);

				}
				else
					Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "To few matching groups. %d matching group%s required, but only %d found. Regex:[%s]", groupCount, groups > 1 ? "s" : "", groups, regex);
			}
			else
				Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Too few matches. %d matches required but only %d found. Regex:[%s], Occurrence:[%d]", occurrence, matches, regex, occurrence);
		}
		else
			Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "No match found. Regex:[%s]", regex);
	}

	free(bufferSizesCache);

	return rtn;
}

SE_INT httpGetLastResponse(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpClient* client, BOOL includeHeaders, SE_STRING* result)
{
	SE_INT rtn = FAILURE;

	HttpRequest* lastRequest = getLastRequest(client);

	if (decodeResponse(handle, methodDesc, logData, lastRequest))
	{
		int capacity = result->size - 2;
		int headersSize = includeHeaders ? lastRequest->responseHeader->used : 0;
		int bodySize = lastRequest->responseBody->used;
		int required = bodySize + headersSize + 1;

		if (required <= capacity)
		{
			if (includeHeaders)
			{
				memcpy(result->data, lastRequest->responseHeader->data, headersSize);
				memcpy(result->data + headersSize, lastRequest->responseBody->data, bodySize);
			}
			else
				memcpy(result->data, lastRequest->responseBody->data, bodySize);

			result->data[required] = '\0';

			rtn = SUCCESS;
		}
		else
			Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Unable to get last response as string (Include Headers = %s) - Result string argument too small. Required:%d (Headers:%d, Body:%d), Capacity:%d (assuming the argument is parameterised)", includeHeaders ? "true" : "false", required, headersSize, bodySize, capacity);
	}

	return rtn;
}

SE_INT httpValidateLastResponse(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpClient* client, char* validationString, BOOL matchMeansSuccess)
{
	SE_INT rtn = FAILURE;

	HttpRequest* lastRequest = getLastRequest(client);

	if (decodeResponse(handle, methodDesc, logData, lastRequest))
	{
		BOOL found = FALSE;

		if ((found = strstr(lastRequest->responseBody->data, validationString) != NULL))
			rtn = matchMeansSuccess ? SUCCESS : FAILURE;
		else
			rtn = !matchMeansSuccess ? SUCCESS : FAILURE;

		if (rtn != SUCCESS)
			Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "%s string in response. Criteria:[Validation String: \"%s\", Valid If Matched: %s]", found ? "Found" : "Unable to find", validationString, matchMeansSuccess ? "TRUE" : "FALSE");
	}

	return rtn;
}

SE_INT httpURLEncode(SE_HANDLE* handle, char* methodDesc, LogData logData, char* source, BOOL url, SE_STRING* result)
{
	SE_INT	rtn = FAILURE;

	char	*encoded = urlEncode(source, url);
	int		capacity = result->size - 2;
	int		required = sizeof(char) * (strlen(encoded) + 1);

	if (required <= capacity)
	{
		memcpy(result->data, encoded, required);

		result->data[required] = '\0';

		rtn = SUCCESS;
	}
	else
		Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Unable to get encoded string (URL=%s) - Result string argument too small. Required:%d, Capacity:%d (assuming the argument is parameterised)", url ? "true" : "false", required, capacity);

	free(encoded);

	return rtn;
}

SE_INT httpURLDecode(SE_HANDLE* handle, char* methodDesc, LogData logData, char* source, SE_STRING* result)
{
	SE_INT	rtn = FAILURE;

	char	*decoded = urlDecode(source);
	int		capacity = result->size - 2;
	int		required = sizeof(char) * (strlen(decoded) + 1);

	if (required <= capacity)
	{
		memcpy(result->data, decoded, required);

		result->data[required] = '\0';

		rtn = SUCCESS;
	}
	else
		Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Unable to get decoded string - Result string argument too small. Required:%d, Capacity:%d (assuming the argument is parameterised)", required, capacity);

	free(decoded);

	return rtn;
}

SE_INT httpBase64Encode(SE_HANDLE* handle, char* methodDesc, LogData logData, char* source, SE_STRING* result)
{
	SE_INT	rtn = FAILURE;
	unsigned int capacity = result->size - 2;

	if (EncodeBase64(source, result->data, &capacity))
		rtn = SUCCESS;
	else
		Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Unable to get base64 encoded string - Result string argument too small. Required:%d, Capacity:%d (assuming the argument is parameterised)", capacity, result->size - 2);

	return rtn;
}

SE_INT httpBase64Decode(SE_HANDLE* handle, char* methodDesc, LogData logData, char* source, SE_STRING* result)
{
	SE_INT	rtn = FAILURE;
	unsigned int capacity = result->size - 2;

	if (DecodeBase64(source, result->data, &capacity))
		rtn = SUCCESS;
	else
		Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Unable to get base64 decoded string - Result string argument too small. Required:%d, Capacity:%d (assuming the argument is parameterised)", capacity, result->size - 2);

	return rtn;
}

SE_INT httpJSONQuery(SE_HANDLE* handle, char* methodDesc, LogData logData, char* source, char* query, SE_STRING* result)
{
	SE_INT	rtn = FAILURE;
	unsigned int capacity = result->size - 2;
	char* err = NULL;
	BOOL debug = logData.client == NULL ? FALSE : logData.client->logLevel >= 4;

	if (debug)	// Debugging is serialised because the implementation uses std::cout to log its activities (when debug is true), and std::cout may have (seems to have, on certain platforms) process-killing thread-safety issues.
		EnterCriticalSection(&m_helper_critical_section);

	if (JSONQuery(source, query, result->data, &capacity, &err, debug))
		rtn = SUCCESS;
	else
		Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, err == NULL ? "No error message provided" : err);

	if (debug)
		LeaveCriticalSection(&m_helper_critical_section);

	if (err != NULL)
		free(err);

	return rtn;
}

SE_INT getStringLength(SE_HANDLE* handle, LogData logData, char* source, SE_STRING* result)
{
	SE_INT	rtn = FAILURE;
	char	buffer[128];
	char	*len = _itoa(strlen(source), buffer, 10);
	int		capacity = result->size - 2;
	int		required = sizeof(char) * (strlen(len) + 1);

	if (required <= capacity)
	{
		memcpy(result->data, len, required);

		result->data[required] = '\0';

		rtn = SUCCESS;
	}
	else
		Log(handle, LOG_ERROR, 0, 0, "getStringLength()", logData, "Unable to get string length - Result string argument too small for result:\"%s\". Required:%d, Capacity:%d (assuming the argument is parameterised)", len, required, capacity);

	return rtn;
}

SE_INT addNumericStrings(SE_HANDLE* handle, LogData logData, char* source1, char* source2, SE_STRING* result)
{
	SE_INT	rtn = FAILURE;
	char	buffer[128];
	char *	len = _itoa(atoi(source1) + atoi(source2), buffer, 10);
	int		capacity = result->size - 2;
	int		required = sizeof(char) * (strlen(len) + 1);

	if (required <= capacity)
	{
		memcpy(result->data, len, required);

		result->data[required] = '\0';

		rtn = SUCCESS;
	}
	else
		Log(handle, LOG_ERROR, 0, 0, "addNumericStrings()", logData, "Unable to get added strings length - Result string argument too small for result:\"%s\". Required:%d, Capacity:%d (assuming the argument is parameterised)", len, required, capacity);

	return rtn;
}

SE_INT httpSetProxy(SE_HANDLE* handle, HttpClient* pHttpClient, char* proxy, char* port)
{
	pHttpClient->proxyName = proxy;
	pHttpClient->proxyPort = port;

	return SUCCESS;
}

SE_INT httpSetRetries(SE_HANDLE* handle, HttpClient* pHttpClient, int retries)
{
	if (retries >= 0 && retries < 64)
		pHttpClient->retries = retries;

	return SUCCESS;
}

SE_INT httpSetTimeout(SE_HANDLE* handle, HttpClient* pHttpClient, int timeout)
{
	pHttpClient->timeout = timeout;

	return SUCCESS;
}

SE_INT httpSetValidResponseCodes(SE_HANDLE* handle, HttpClient* pHttpClient, char* validCodes)
{
	pHttpClient->validHttpResponseCodes = (char*)realloc(pHttpClient->validHttpResponseCodes, sizeof(char) * ((validCodes ? strlen(validCodes) : 0) + 1));

	sprintf(pHttpClient->validHttpResponseCodes, "%s\0", (validCodes ? validCodes : ""));

	return SUCCESS;
}

SE_INT setString(SE_HANDLE*	handle, char* methodDesc, LogData logData, SE_STRING* target, char* value)
{
	SE_INT sts = FAILURE;

	int	capacity = target->size - 2;
	int	required = strlen(value);

	//Log(handle, LOG_LOG, 0, 0, methodDesc, logData, "Capacity:%d, Required:%d", capacity, required);

	if (required <= capacity)
	{
		strcpy(target->data, value);
		sts = SUCCESS;
	}
	else
		Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Result string argument is too small. Required:%d, Capacity:%d (assuming the argument is parameterised)", required, capacity);

	return sts;
}

SE_INT httpSetNagleAlgorithm(SE_HANDLE*	handle, HttpClient*	client, BOOL enable)
{
	client->enableNagleAlgorithm = enable;
	return SUCCESS;
}

void GetMethodName(int method, char *name)
{
	switch (method)
	{
	case WEB_CREATE_CLIENT:
		sprintf(name, "webCreateClient\0");
		break;

	case WEB_DESTROY_CLIENT:
		sprintf(name, "webDestroyClient\0");
		break;

	case WEB_SET_COOKIE:
		sprintf(name, "webSetCookie\0");
		break;

	case WEB_GET:
		sprintf(name, "webGET\0");
		break;

	case WEB_POST:
		sprintf(name, "webPOST\0");
		break;

	case WEB_PATCH:
		sprintf(name, "webPATCH\0");
		break;

	case WEB_DELETE:
		sprintf(name, "webDELETE\0");
		break;

	case WEB_PUT:
		sprintf(name, "webPUT\0");
		break;

	case WEB_SET_PROXY:
		sprintf(name, "webSetProxy\0");
		break;

	case WEB_SET_RETRIES:
		sprintf(name, "webSetRetries\0");
		break;

	case WEB_SET_TIMEOUT:
		sprintf(name, "webSetTimeout\0");
		break;

	case WEB_SET_CLIENT_IP_ADDRESS:
		sprintf(name, "webSetClientIPAddress\0");
		break;

	case WEB_SET_USER:
		sprintf(name, "webSetUser\0");
		break;

	case WEB_CONFIGURE_KEEPALIVE:
		sprintf(name, "webConfigureKeepAlive\0");
		break;

	case WEB_SET_CERTS_NICKNAME:
		sprintf(name, "webSetClientCertificatesNickname\0");
		break;

	case WEB_EMPTY_COOKIE_JAR:
		sprintf(name, "webEmptyCookieJar\0");
		break;

	case WEB_SET_NAGLE_ALGORITHM:
		sprintf(name, "webSetNagleAlgorithm\0");
		break;

	case WEB_SET_VALID_RESPONSE_CODES:
		sprintf(name, "webSetValidHttpResponseCodes\0");
		break;

	case WEB_CLOSE_KEEP_ALIVE_SOCKETS:
		sprintf(name, "webCloseKeepAliveSockets\0");
		break;

	case WEB_LOGGING:
		sprintf(name, "webLogging\0");
		break;

	case WEB_PARSE_RESPONSE:
		sprintf(name, "webParseResponse\0");
		break;

	case WEB_PARSE_RESPONSE_REGEX:
		sprintf(name, "webParseResponseRegex\0");
		break;

	case WEB_PARSE_RESPONSE_JSON:
		sprintf(name, "webParseResponseJSON\0");
		break;

	case WEB_VALIDATE_RESPONSE:
		sprintf(name, "webValidateResponse\0");
		break;

	case WEB_GET_RESPONSE:
		sprintf(name, "webGetResponse\0");
		break;

	case ITSM_BACKCHANNEL_GET:
		sprintf(name, "itsmBackChannelGET\0");
		break;

	case ITSM_BACKCHANNEL_GET_EXTRA_PARAMS:
		sprintf(name, "itsmBackChannelGET_ExtraParams\0");
		break;

	case ITSM_BACKCHANNEL_POST:
		sprintf(name, "itsmBackChannelPOST\0");
		break;

	case ITSM_BACKCHANNEL_POST_EXTRA_PARAMS:
		sprintf(name, "itsmBackChannelPOST_ExtraParams\0");
		break;

	case ITSM_VALIDATION_MODE:
		sprintf(name, "itsmValidationMode\0");

	case STRING_PARSE:
		sprintf(name, "stringParse\0");
		break;

	case STRING_URL_ENCODE:
		sprintf(name, "stringURLEncode\0");
		break;

	case STRING_URL_DECODE:
		sprintf(name, "stringURLDecode\0");
		break;

	case STRING_BASE64_ENCODE:
		sprintf(name, "stringBase64Encode\0");
		break;

	case STRING_BASE64_DECODE:
		sprintf(name, "stringBase64Decode\0");
		break;

	case STRING_REPLACE_CHAR:
		sprintf(name, "stringReplaceChar\0");
		break;

	case STRING_GET_CHAR:
		sprintf(name, "stringGetChar\0");
		break;

	case STRING_PARSE_REGEX:
		sprintf(name, "stringParseRegex\0");
		break;

	case STRING_JSON_QUERY:
		sprintf(name, "stringJSONQuery\0");
		break;

	case STRING_EXTRACT:
		sprintf(name, "stringExtract\0");
		break;

	case STRING_REPLACE:
		sprintf(name, "stringReplace\0");
		break;

	case STPPDB_SET_PROPERTY:
		sprintf(name, "stppdbSetProperty\0");
		break;

	case STRING_GENERATE_GUID:
		sprintf(name, "stringGenerateGUID\0");
		break;

	case TIME_GET_CURRENT:
		sprintf(name, "timeGetCurrent\0");
		break;

	case TIME_GET_CURRENT_UNIX:
		sprintf(name, "timeGetCurrentUnix\0");
		break;

	case TIME_GET_CURRENT_UNIX_MILLIS:
		sprintf(name, "timeGetCurrentUnixMillis\0");
		break;

	case FILE_CREATE:
		sprintf(name, "fileCreate\0");
		break;

	case FILE_DELETE:
		sprintf(name, "fileDelete\0");
		break;

	case SLEEP:
		sprintf(name, "sleep\0");
		break;

	case STRING_PRINT:
		sprintf(name, "stringPrint\0");
		break;

	case WEB_LOG:
		sprintf(name, "webLog\0");
		break;

	case WEB_TLOG:
		sprintf(name, "webTLog\0");
		break;

	case STRING_SET:
		sprintf(name, "stringSet\0");
		break;

	case STRING_GET_LENGTH:
		sprintf(name, "stringGetLength\0");
		break;

	case STRING_ADD_NUMERICS:
		sprintf(name, "stringAddNumerics\0");
		break;

	case JAVA_CONVERT_STRING_JAVA2SCAPA:
		sprintf(name, "javaConvertJavaStringToScapaString\0");
		break;

	case JAVA_CONVERT_STRING_SCAPA2JAVA:
		sprintf(name, "javaConvertScapaStringToJavaString\0");
		break;

	case JAVA_END_MAIN_LOOP_ON_FIRST_FAIL:
		sprintf(name, "javaEndMainLoopOnFirstFail\0");
		break;

	case JAVA_STARTUP:
		sprintf(name, "javaStartup\0");
		break;

	case JAVA_START_LOOP:
		sprintf(name, "javaStartLoop\0");
		break;

	case JAVA_MEMORY_SAVING_OFF:
		sprintf(name, "javaMemorySavingOff\0");
		break;

	case JAVA_MEMORY_SAVING_ON:
		sprintf(name, "javaMemorySavingOn\0");
		break;

	case JAVA_GARBAGE_COLLECTION:
		sprintf(name, "javaGarbageCollection\0");
		break;

	case JAVA_CLEANUP:
		sprintf(name, "javaCleanup\0");
		break;

	case JAVA_CALL_STATIC_OBJECT_FUNCTION:
		sprintf(name, "javaCallStaticObjectFunction\0");
		break;

	case NULL:
		sprintf(name, "ScapaEngineNullOperation\0");
		break;

	default:
		sprintf(name, "Unrecognised API (id:%d)\0", method);
	}
}