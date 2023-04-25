#include "ThinClient.hpp"
#include "replayer.hpp"
#include "system.h"

Logger *logger;
LoggerUser nullData;

//CommandLine connector
static SE_XLibrary commandlinelib;
static BOOL commandlinelib_loaded = FALSE;
static wrapperEntryPoint_t pfCommandLineWrapper_SE_ComponentExecuteProcedure;
static wrapperEntryPoint_t pfCommandLineWrapper_SE_ComponentInitialiseProcedure;
static wrapperEntryPoint_t pfCommandLineWrapper_SE_ComponentFinaliseProcedure;

//Web connector.
static SE_XLibrary web_lib;
static BOOL web_lib_loaded = FALSE;
static wrapperEntryPoint_t pfWeb_Wrapper_SE_ComponentExecuteProcedure;
static wrapperEntryPoint_t pfWeb_Wrapper_SE_ComponentInitialiseProcedure;
static wrapperEntryPoint_t pfWeb_Wrapper_SE_ComponentFinaliseProcedure;

//engine utils dll
SE_XLibrary engineutils;
BOOL engineUtilsLoaded = FALSE;

/*
SE_TRACE_VERDICT SE_TraceVerdict;
SE_TRACE_IS_BROKEN SE_TraceIsBroken;
SE_TRACE_SST SE_TraceSSTimer;
SE_TRACE_SST_DS SE_TraceSSTimerDS;
SE_TRACE_SLEEP_TIME SE_TraceSleepTime;
SE_GET_PICKER_INDEX SE_GetPickerIndex;
SE_GET_PICKER_UNIFORM SE_GetPickerUniform;
SE_GET_PICKER_SEQUENTIAL SE_GetPickerSequential;
*/

// scapahelper dll
static HMODULE scapaHelper = NULL;
static BOOL scapaHelperLoaded = FALSE;

static BOOL bHttpTask = FALSE;

// Static type arrays for validating pseudo api argument types.
static int stdHandleTypes[] =		{SE_OPAQUE_T};
static int stdHandleTypesVars[] =	{SE_OPAQUE_T,SE_INT_T,SE_INT_T,SE_INT_T,SE_VARIABLE_T};
static int stdStringDataTypes[] =	{SE_OPAQUE_T,SE_STRING_T}; 
static int std2StringDataTypes[] =	{SE_OPAQUE_T,SE_STRING_T,SE_STRING_T};
static int std3StringDataTypes[] =	{SE_OPAQUE_T,SE_STRING_T,SE_STRING_T,SE_STRING_T};
static int tcStartupTypes[] =		{SE_OPAQUE_T,SE_STRING_T,SE_STRING_T,SE_STRING_T,SE_STRING_T,SE_INT_T,SE_STRING_T,SE_INT_T,SE_INT_T,SE_STRING_T,SE_STRING_T,SE_STRING_T,SE_INT_T};
static int tcLoggingTypes[] =		{SE_OPAQUE_T,SE_INT_T,SE_STRING_T,SE_INT_T,SE_INT_T,SE_INT_T,SE_INT_T,SE_INT_T,SE_INT_T,SE_INT_T,SE_INT_T,SE_INT_T};
static int tcStartupExTypes[] =		{SE_OPAQUE_T,SE_STRING_T,SE_STRING_T,SE_STRING_T,SE_STRING_T,SE_INT_T,SE_STRING_T,SE_STRING_T,SE_INT_T,SE_INT_T,SE_INT_T,SE_STRING_T,SE_STRING_T,SE_STRING_T,SE_INT_T};
static int tcSetPreconnectTypes[] =	{SE_OPAQUE_T,SE_STRING_T,SE_INT_T};
static int tcSetScriptTypes[] =		{SE_OPAQUE_T,SE_STRING_T,SE_STRING_T,SE_STRING_T,SE_STRING_T,SE_INT_T};
static int tcSetScriptListTypes[] =	{SE_OPAQUE_T,SE_STRING_T,SE_STRING_T,SE_INT_T,SE_INT_T};
static int tcResetScriptTypes[] =	{SE_OPAQUE_T,SE_STRING_T,SE_STRING_T,SE_STRING_T,SE_INT_T};
static int stringX1[] =				{SE_STRING_T};
static int stringX2[] =				{SE_STRING_T,SE_STRING_T};

extern "C" SE_INT __declspec(dllexport) SE_ComponentInitialiseProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{
	int status = REPLAYER_ERROR;
	char methodDesc[128];
	
	if (method > 0)
	{
		char pseudoApiCall[64];
		GetMethodName(method, pseudoApiCall);
		sprintf(methodDesc, "SE_ComponentInitialiseProcedure(%d-%s)\0", method, pseudoApiCall);
	}
	else
		sprintf(methodDesc, "SE_ComponentInitialiseProcedure()\0");

	logger = new Logger();
	logger->initialise(methodDesc, &nullData, "Scapa_ThinClient", "SCAPA_THINCLIENT_LOGLEVEL", LOG_ERROR);

	logger->Log(NULL, LOG_INFO, 0, methodDesc, &nullData, "Started");

	testStartTime = Message::ClockMillis();

	InitializeCriticalSection(&sendKeyCS);
	InitializeCriticalSection(&keystrokesCS);

	if(initialiseSessionClientStaticData(methodDesc, NULL))
	{
		loadLibraries(methodDesc);

		if (web_lib_loaded)
			if ((status = (*pfWeb_Wrapper_SE_ComponentInitialiseProcedure)(handle, (method - 300), special, n_argument, arguments)) != REPLAYER_SUCCESS)
				logger->Log(NULL, LOG_ERROR, 0, methodDesc, &nullData, "Failed. Failed to call SE_ComponentInitialiseProcedure in Scapa Web Library. Return Code:%d", status);

		if (status == REPLAYER_SUCCESS)
			if (commandlinelib_loaded)
				if ((status = (*pfCommandLineWrapper_SE_ComponentInitialiseProcedure)(handle, (method - 200), special, n_argument, arguments)) != REPLAYER_SUCCESS)
					logger->Log(NULL, LOG_ERROR, 0, methodDesc, &nullData, "Failed. Failed to call SE_ComponentInitialiseProcedure in Scapa Command-Line Library. Return Code:%d", status);
	}

	logger->Log(NULL, status==REPLAYER_SUCCESS?LOG_INFO:LOG_ERROR, 0, methodDesc, &nullData, "%s", status==REPLAYER_SUCCESS?"Succeeded.":"Failed!");

	return status;
}

extern "C" SE_INT __declspec(dllexport) SE_ComponentExecuteProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{	
	char *methodDesc = (char*)malloc(sizeof(char) * 64);
	int sts = REPLAYER_ERROR;
	
	GetMethodName(method, methodDesc);

	switch (method)
	{
		case 10101:	
		{	//
			// Engine special - Always called before any other calls in the main loop.
			// Compilation option controlled by 'auto-resonate' property in Application.java
			// If return code is 0 (FALSE) no other calls in the main loop will be invoked, i.e. the user is 'blocked'.
			// Provides a way to effectively remove users from the running test.
			//
			if (validateArgs(methodDesc, handle, &nullData, 1, n_argument, arguments, stdHandleTypes) == REPLAYER_SUCCESS)
			{
				Replayer* replayer = *(Replayer **)arguments[0].pvalue;

				if (replayer)
					sts = replayer->StartIteration(methodDesc, handle);
				else
				{
					gTransientSession = TRUE;
					sts = TRUE;
				}
			}
			else
				sts = FALSE;
		}
		break;
		case REPLAYER_METHOD_STARTUP:
		{	
			if ((sts = validateArgs(methodDesc, handle, &nullData, 13, n_argument, arguments, tcStartupTypes)) == REPLAYER_SUCCESS)
			{
				*(Replayer **)arguments[0].pvalue = new Replayer(n_argument - 13);

				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientStartup(	methodDesc,
																				handle,
																				(char*)SE_STRING_CHARS(arguments[1].pvalue),	// protocol
																				(char*)SE_STRING_CHARS(arguments[2].pvalue),	// username
																				(char*)SE_STRING_CHARS(arguments[3].pvalue),	// password
																				(char*)SE_STRING_CHARS(arguments[4].pvalue),	// address
																				*(SE_INT *)(arguments[5].pvalue),				// type
																				(char*)SE_STRING_CHARS(arguments[6].pvalue),	// domain,
																				"",												// keystrokes
																				0,												// keystrokes delay
																				*(SE_INT *)(arguments[7].pvalue),				// hres,
																				*(SE_INT *)(arguments[8].pvalue),				// vres,
																				(char*)SE_STRING_CHARS(arguments[9].pvalue),	// workdir,
																				(char*)SE_STRING_CHARS(arguments[10].pvalue),	// objectini,
																				(char*)SE_STRING_CHARS(arguments[11].pvalue),	// appprog, 
																				*(SE_INT *)(arguments[12].pvalue),				// delay,
																				&engineutils);
			}
		}
		break;
		case REPLAYER_METHOD_STARTUPEX:
		{
			if ((sts = validateArgs(methodDesc, handle, &nullData, 15, n_argument, arguments, tcStartupExTypes)) == REPLAYER_SUCCESS)
			{
				*(Replayer **)arguments[0].pvalue = new Replayer(n_argument - 15);

				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientStartup(	methodDesc,
																				handle,
																				(char*)SE_STRING_CHARS(arguments[1].pvalue),	// protocol
																				(char*)SE_STRING_CHARS(arguments[2].pvalue),	// username
																				(char*)SE_STRING_CHARS(arguments[3].pvalue),	// password
																				(char*)SE_STRING_CHARS(arguments[4].pvalue),	// address
																				*(SE_INT *)(arguments[5].pvalue),				// type
																				(char*)SE_STRING_CHARS(arguments[6].pvalue),	// domain,
																				(char*)SE_STRING_CHARS(arguments[7].pvalue),	// keystrokes
																				*(SE_INT *)(arguments[8].pvalue),				// keystrokes delay
																				*(SE_INT *)(arguments[9].pvalue),				// hres,
																				*(SE_INT *)(arguments[10].pvalue),				// vres,
																				(char*)SE_STRING_CHARS(arguments[11].pvalue),	// workdir,
																				(char*)SE_STRING_CHARS(arguments[12].pvalue),	// objectini,
																				(char*)SE_STRING_CHARS(arguments[13].pvalue),	// appprog, 
																				*(SE_INT *)(arguments[14].pvalue),				// delay,
																				&engineutils);
			}
		}
		break;
		case REPLAYER_METHOD_SETWEBSERVER:
		{
			if ((sts = validateArgs(methodDesc, handle, &nullData, 2, n_argument, arguments, stdStringDataTypes)) == REPLAYER_SUCCESS)
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientSetWebServer(	methodDesc,
																					handle,
																					(char*)SE_STRING_CHARS(arguments[1].pvalue));
		}
		break;
		case REPLAYER_METHOD_SETWEBHOME:
		{
			if ((sts = validateArgs(methodDesc, handle, &nullData, 2, n_argument, arguments, stdStringDataTypes)) == REPLAYER_SUCCESS)
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientSetWebServerHomeDir(	methodDesc,
																							handle,
																							(char*)SE_STRING_CHARS(arguments[1].pvalue));
		}
		break;
		case REPLAYER_METHOD_RECOVERYCONFIG:
		{
			if ((sts = validateArgs(methodDesc, handle, &nullData, 2, n_argument, arguments, stdStringDataTypes)) == REPLAYER_SUCCESS)
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientSetRecoveryConfig(	methodDesc,
																						handle,
																						(char*)SE_STRING_CHARS(arguments[1].pvalue));
		}
		break;
		case REPLAYER_METHOD_SET_PRECONNECTION_CMD:
		{
			if ((sts = validateArgs(methodDesc, handle, &nullData, 3, n_argument, arguments, tcSetPreconnectTypes)) == REPLAYER_SUCCESS)
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientSetPreConnectionCommand(	methodDesc,
																								handle,
																								(char*)SE_STRING_CHARS(arguments[1].pvalue),
																								*(SE_INT *)(arguments[2].pvalue));
		}
		break;
		case REPLAYER_METHOD_SETMANUALCLIENT:
		{
			if ((sts = validateArgs(methodDesc, handle, &nullData, 2, n_argument, arguments, stdStringDataTypes)) == REPLAYER_SUCCESS)
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientSetManualClient(	methodDesc,
																						handle,
																						(char*)SE_STRING_CHARS(arguments[1].pvalue));
		}
		break;
		case REPLAYER_METHOD_SCRIPT:
		{
			if ((sts = validateArgs(methodDesc, handle, &nullData, 6, n_argument, arguments, tcSetScriptTypes)) == REPLAYER_SUCCESS)
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientSetScript(	methodDesc,
																				handle,
																				(char*)SE_STRING_CHARS(arguments[1].pvalue),	// execute
																				(char*)SE_STRING_CHARS(arguments[2].pvalue),	// script
																				(char*)SE_STRING_CHARS(arguments[3].pvalue),	// initialise
																				(char*)SE_STRING_CHARS(arguments[4].pvalue),	// genfiles
																				*(SE_INT *)(arguments[5].pvalue),				// type
																				FALSE,											// is script list
																				0);												// script list start index
		}
		break;
		case REPLAYER_METHOD_SCRIPTLIST:
		{
			if ((sts = validateArgs(methodDesc, handle, &nullData, 5, n_argument, arguments, tcSetScriptListTypes)) == REPLAYER_SUCCESS)
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientSetScript(	methodDesc,
																				handle,
																				(char*)SE_STRING_CHARS(arguments[1].pvalue),	// execute
																				"",												// script
																				NULL,											// initialise
																				(char*)SE_STRING_CHARS(arguments[2].pvalue),	// genfiles
																				*(SE_INT *)(arguments[4].pvalue),				// type
																				TRUE,											// is script list
																				*(SE_INT *)(arguments[3].pvalue));				// script list start index
		}
		break;
		case REPLAYER_METHOD_RESET_SCRIPT:
		{			
			if ((sts = validateArgs(methodDesc, handle, &nullData, 5, n_argument, arguments, tcResetScriptTypes)) == REPLAYER_SUCCESS)
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientSetScript(	methodDesc,
																				handle,
																				(char*)SE_STRING_CHARS(arguments[1].pvalue),	// execute
																				(char*)SE_STRING_CHARS(arguments[2].pvalue),	// script
																				NULL,											// initialise
																				(char*)SE_STRING_CHARS(arguments[3].pvalue),	// genFiles
																				*(SE_INT *)(arguments[4].pvalue),				// type
																				FALSE,											// is script list
																				0);												// script list start index
		}
		break;		
		case REPLAYER_METHOD_SCRIPTNAMES:
		{
			if ((sts = validateArgs(methodDesc, handle, &nullData, 2, n_argument, arguments, stdStringDataTypes)) == REPLAYER_SUCCESS)
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientSetScriptNames(methodDesc,
																					handle,
																					(char*)SE_STRING_CHARS(arguments[1].pvalue));
		}
		break;
		case REPLAYER_METHOD_SCRIPT_KEYS:
		{
			if ((sts = validateArgs(methodDesc, handle, &nullData, 1, n_argument, arguments, stdHandleTypes)) == REPLAYER_SUCCESS)
			{
				Replayer* rep = *(Replayer **)arguments[0].pvalue;

				sts = (rep->ThinClientSetScriptCryptKeys(	methodDesc,
															handle,
															n_argument - rep->GetExtrargs(), arguments));
			}
		}
		break;
		case REPLAYER_METHOD_SCRIPT_USER:
		{
			if ((sts = validateArgs(methodDesc, handle, &nullData, 4, n_argument, arguments, std3StringDataTypes)) == REPLAYER_SUCCESS)
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientSetScriptUser(	methodDesc,
																					handle,
																					(char*)SE_STRING_CHARS(arguments[1].pvalue),	// username
																					(char*)SE_STRING_CHARS(arguments[2].pvalue),	// domain
																					(char*)SE_STRING_CHARS(arguments[3].pvalue));	// password
		}
		break;
		case REPLAYER_METHOD_INITIALIZE:
		{	
			if ((sts = validateArgs(methodDesc, handle, &nullData, 1, n_argument, arguments, stdHandleTypes)) == REPLAYER_SUCCESS)
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientStartSession(	methodDesc,
																					handle,
																					NULL,
																					NULL);
		}
		break;
		case REPLAYER_METHOD_SESSION_START:
		{	
			if ((sts = validateArgs(methodDesc, handle, &nullData, 3, n_argument, arguments, std2StringDataTypes)) == REPLAYER_SUCCESS)
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientStartSession(	methodDesc,
																					handle,
																					(char*)SE_STRING_CHARS(arguments[1].pvalue),	// session initialisation command
																					(char*)SE_STRING_CHARS(arguments[2].pvalue));	// session finalisation command
		}
		break;
		case REPLAYER_METHOD_SESSION_FINISH:
		{
			if ((sts = validateArgs(methodDesc, handle, &nullData, 1, n_argument, arguments, stdHandleTypes)) == REPLAYER_SUCCESS)
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientFinishSession(	methodDesc,
																					handle);
		}
		break;
		case REPLAYER_METHOD_START:
		{
			if ((sts = validateArgs(methodDesc, handle, &nullData, 5, n_argument, arguments, stdHandleTypesVars)) == REPLAYER_SUCCESS)
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientStartScript(	methodDesc,
																					handle,
																					*(SE_INT *)arguments[1].pvalue,		// autores
																					*(SE_INT *)arguments[2].pvalue,		// bandwidth
																					*(SE_INT *)arguments[3].pvalue,		// wait
																					*(SE_INT *)arguments[4].pvalue);	// picker
		}
		break;
		case REPLAYER_METHOD_LISTENER:
		{
			if ((sts = validateArgs(methodDesc, handle, &nullData, 5, n_argument, arguments, stdHandleTypesVars)) == REPLAYER_SUCCESS)
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientListener(	methodDesc,
																				handle,
																				*(SE_INT *)arguments[1].pvalue,		// autores
																				*(SE_INT *)arguments[2].pvalue,		// bandwidth
																				*(SE_INT *)arguments[3].pvalue,		// wait
																				*(SE_INT *)arguments[4].pvalue);	// picker
		}
		break;
		case REPLAYER_METHOD_FINISH:
		{			
			if ((sts = validateArgs(methodDesc, handle, &nullData, 1, n_argument, arguments, stdHandleTypes)) == REPLAYER_SUCCESS)
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientFinishScript(	methodDesc,
																					handle);
		}
		break;
		case REPLAYER_METHOD_GETSYSINFO:
		{	
			if ((sts = validateArgs(methodDesc, handle, &nullData, 2, n_argument, arguments, stdStringDataTypes)) == REPLAYER_SUCCESS)
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientGetSysInfo(methodDesc,
																				handle,
																				(char*)SE_STRING_CHARS(arguments[1].pvalue));
		}
		break;
		case REPLAYER_METHOD_PULLFILE:
		{
			if ((sts = validateArgs(methodDesc, handle, &nullData, 3, n_argument, arguments, std2StringDataTypes)) == REPLAYER_SUCCESS)
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientPullFile(methodDesc,
																	handle,
																	(char*)SE_STRING_CHARS(arguments[1].pvalue),	// source
																	(char*)SE_STRING_CHARS(arguments[2].pvalue));	// destination
		}
		break;
		case REPLAYER_METHOD_PUSHFILE:
		{			
			if ((sts = validateArgs(methodDesc, handle, &nullData, 3, n_argument, arguments, std2StringDataTypes)) == REPLAYER_SUCCESS)
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientPushFile(methodDesc,
																	handle,
																	(char*)SE_STRING_CHARS(arguments[1].pvalue),	// source
																	(char*)SE_STRING_CHARS(arguments[2].pvalue));	// destination
		}
		break;
		case REPLAYER_METHOD_LOGGING:
		{
			if ((sts = validateArgs(methodDesc, handle, &nullData, 12, n_argument, arguments, tcLoggingTypes)) == REPLAYER_SUCCESS)
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientLogging(	methodDesc,
																				handle,
																				*(SE_INT *)(arguments[1].pvalue),				// level
																				(char*)SE_STRING_CHARS(arguments[2].pvalue),	// userIDs
																				*(SE_INT *)(arguments[3].pvalue),				// filePerUser
																				*(SE_INT *)(arguments[4].pvalue),				// logUserId
																				*(SE_INT *)(arguments[5].pvalue),				// logUserName
																				*(SE_INT *)(arguments[6].pvalue),				// logProtocol
																				*(SE_INT *)(arguments[7].pvalue),				// logDomain
																				*(SE_INT *)(arguments[8].pvalue),				// logServer
																				*(SE_INT *)(arguments[9].pvalue),				// logBroker
																				*(SE_INT *)(arguments[10].pvalue),				// logClient
																				*(SE_INT *)(arguments[11].pvalue));				// logScapaServer
		}
		break;
		case REPLAYER_METHOD_CLEANUP:
		{	
			if ((sts = validateArgs(methodDesc, handle, &nullData, 1, n_argument, arguments, stdHandleTypes)) == REPLAYER_SUCCESS)
			{
				sts = (*(Replayer **)arguments[0].pvalue)->ThinClientCleanup(	methodDesc,
																				handle);

				delete(*(Replayer **)arguments[0].pvalue);
				*(Replayer **)arguments[0].pvalue = NULL;
			}
		}
		break;
		case REPLAYER_METHOD_HTTP_1_1_CREATE_CLIENT:
		case REPLAYER_METHOD_HTTP_1_1_DESTROY_CLIENT:
		case REPLAYER_METHOD_HTTP_1_1_CREATE_REQUEST:
		case REPLAYER_METHOD_HTTP_1_1_DESTROY_REQUEST:
		case REPLAYER_METHOD_HTTP_1_1_RUN_REQUEST:
		case REPLAYER_METHOD_HTTP_1_1_GET:
		case REPLAYER_METHOD_HTTP_1_1_POST:
		case REPLAYER_METHOD_HTTP_1_1_ADD_SUCCESS:
		case REPLAYER_METHOD_HTTP_1_1_ADD_FAILURE:
		case REPLAYER_METHOD_HTTP_1_1_PRINT_RESPONSE:
		case REPLAYER_METHOD_HTTP_1_1_PRINT_REQUEST:
		case REPLAYER_METHOD_HTTP_1_1_SET_PROXY:
		case REPLAYER_METHOD_HTTP_1_1_PARSE_RESPONSE:
		case REPLAYER_METHOD_HTTP_1_1_PARSE_LAST_RESPONSE:
		case REPLAYER_METHOD_HTTP_1_1_EMPTY_COOKIE_JAR:
		case REPLAYER_METHOD_HTTP_1_1_ADD_MANUAL_COOKIE:
		case REPLAYER_METHOD_HTTP_1_1_PRINT_ALL_REQUESTS:
		case REPLAYER_METHOD_HTTP_1_1_PRINT_ALL_RESPONSES:
		case REPLAYER_METHOD_HTTP_1_1_SET_RETRIES:
		case REPLAYER_METHOD_HTTP_1_1_SET_TIMEOUT:
		case REPLAYER_METHOD_HTTP_1_1_CLOSE_KEEP_ALIVE_SOCKETS:
		case REPLAYER_METHOD_HTTP_1_1_CREATE_BROWSER:
		case REPLAYER_METHOD_HTTP_1_1_RUN_BROWSER:
		case REPLAYER_METHOD_HTTP_1_1_DESTROY_BROWSER:
		case REPLAYER_METHOD_HTTP_1_1_ADD_REQUEST_TO_BROWSER:
		case REPLAYER_METHOD_HTTP_1_1_EMPTY_BROWSER:
		case REPLAYER_METHOD_HTTP_1_1_SET_NAGLE_ALGORITHM:
		case REPLAYER_METHOD_HTTP_1_1_MINI_PRINT_ALL_REQUESTS:
		case REPLAYER_METHOD_HTTP_1_1_MINI_PRINT_ALL_RESPONSES:
		case REPLAYER_METHOD_HTTP_1_1_MINI_PRINT_REQUEST:
		case REPLAYER_METHOD_HTTP_1_1_MINI_PRINT_RESPONSE:
		case REPLAYER_METHOD_HTTP_1_1_SET_ERROR_REPORTING_LEVEL:
		case REPLAYER_METHOD_HTTP_1_1_SET_ERROR_REPORTING_DETAIL:
		case REPLAYER_METHOD_HTTP_1_1_WRITE_ALL_REQUESTS_RESPONSES_TO_FILE:
		case REPLAYER_METHOD_HTTP_1_1_WRITE_ALL_REQUESTS_TO_FILE:
		case REPLAYER_METHOD_HTTP_1_1_WRITE_ALL_RESPONSES_TO_FILE:
		case REPLAYER_METHOD_HTTP_1_1_GET_RESPONSE_BODY:
		case REPLAYER_METHOD_HTTP_1_1_PARSE_STRING:
		case REPLAYER_METHOD_HTTP_1_1_GET_WHOLE_RESPONSE_BODY:
		case REPLAYER_METHOD_HTTP_1_1_SET_CLIENT_IP_ADDRESS:
		case REPLAYER_METHOD_HTTP_1_1_CLEANUP:
		case REPLAYER_METHOD_HTTP_1_1_SET_COOKIE:
		case REPLAYER_METHOD_HTTP_1_1_GET_LAST_RESPONSE:
		{
			logger->Log(handle, LOG_ERROR, 0, methodDesc, &nullData, "Procedure (id: %d) is no longer supported. HTTP_1_1 support has been removed from the ThinClient Connector.", method);
		}
		break;
		case REPLAYER_METHOD_HTTP_1_1_JAVA_STARTUP:
		case REPLAYER_METHOD_HTTP_1_1_JAVA_STARTLOOP:
		case REPLAYER_METHOD_HTTP_1_1_JAVA_MEMORY_SAVING_OFF:
		case REPLAYER_METHOD_HTTP_1_1_JAVA_MEMORY_SAVING_ON:
		case REPLAYER_METHOD_HTTP_1_1_JAVA_GARBAGE_COLLECTION:
		case REPLAYER_METHOD_HTTP_1_1_JAVA_CLEANUP:
		case REPLAYER_METHOD_HTTP_1_1_JAVA_CALL_STATIC_OBJECT_FUNCTION:
		case REPLAYER_METHOD_HTTP_1_1_JAVA_END_MAIN_LOOP_ON_FIRST_FAIL:
		case REPLAYER_METHOD_HTTP_1_1_JAVA_CONVERT_JAVA_STRING_TO_STRING:
		{
			logger->Log(handle, LOG_ERROR, 0, methodDesc, &nullData, "Procedure (id: %d) is no longer supported. Java support has been removed from the ThinClient Connector.", method);
		}
		break;
		case REPLAYER_METHOD_PRINT_STRING:
		{
			if ((sts = validateArgs(methodDesc, handle, &nullData, 1, n_argument, arguments, stringX1)) == REPLAYER_SUCCESS)
			{
				int sz = strlen((char*)SE_STRING_CHARS(arguments[0].pvalue));
				char *percentEncodedString = logger->escapePercent((char*)SE_STRING_CHARS(arguments[0].pvalue), &sz);
				logger->Log(handle, LOG_LOG_SE, 0, methodDesc, &nullData, percentEncodedString);
				free(percentEncodedString);
			}
		}
		break;
		case REPLAYER_METHOD_SET_STRING:
		{
			if ((sts = validateArgs(methodDesc, handle, &nullData, 2, n_argument, arguments, stringX2)) == REPLAYER_SUCCESS)
				sts = setString(handle,
								methodDesc,
								(SE_STRING*)arguments[0].pvalue,
								(char*)SE_STRING_CHARS(arguments[1].pvalue));
		}
		break;
		case SCAPA_HELPER_STRING_REMOVESTRING:
		{
			logger->Log(handle, LOG_ERROR, 0, methodDesc, &nullData, "Procedure (id: %d) is no longer supported.", method);
		}
		break;
		case SCAPA_HELPER_STRING_REPLACE:
		case SCAPA_HELPER_STRING_CHARAT:
		case SCAPA_HELPER_STRING_PARSESTRING:
		case SCAPA_HELPER_STRING_PARSESTRING2:
		case SCAPA_HELPER_STRING_REPLACE2:
		case SCAPA_HELPER_SET_STPPDB_PROPERTY:
		case SCAPA_HELPER_GENERATE_GUID:
		case SCAPA_HELPER_GET_CURRENT_TIME:
		case SCAPA_HELPER_GET_CURRENT_UNIX_TIME:
		case SCAPA_HELPER_GET_CURRENT_UNIX_TIME_MILLIS:
		case SCAPA_HELPER_CREATE_FILE:
		case SCAPA_HELPER_DELETE_FILE:
		{
			// Scapa Web library

			bHttpTask = TRUE;	//tmp fix for thinclient Blocking

			logger->Log(handle, LOG_DEBUG, 0, methodDesc, &nullData, "Web library call - Calling method id %d in Scapa Web Library.", method - 300);

			if(web_lib_loaded)
				sts = (*pfWeb_Wrapper_SE_ComponentExecuteProcedure)(handle, (method - 300), special, n_argument, arguments);
			else
				logger->Log(handle, LOG_WARNING, 0, methodDesc, &nullData, "Failed - Scapa Web Library is not loaded.");

			sts =  REPLAYER_SUCCESS; // We always return success (apparently)
		}
		break;
		case REPLAYER_METHOD_COMMANDLINE_STARTUP:
		case REPLAYER_METHOD_COMMANDLINE_CALLCOMMAND:
		case REPLAYER_METHOD_COMMANDLINE_CLEANUP:
		case REPLAYER_METHOD_COMMANDLINE_SLEEP:
		{
			// Scapa CommandLine library

			logger->Log(handle, LOG_DEBUG, 0, methodDesc, &nullData, "Command-Line library call - Calling method id %d in Scapa Command-Line Library.", method - 200);
			
			if(commandlinelib_loaded)
				sts = (*pfCommandLineWrapper_SE_ComponentExecuteProcedure)(handle, method -  200, special, n_argument, arguments);
			else
			{
				logger->Log(handle, LOG_ERROR, 0, methodDesc, &nullData, "Failed - Scapa CommandLine Library is not loaded.");
				sts = REPLAYER_ERROR;
			}
		}
		break;
		default:
		{
			logger->Log(handle, LOG_ERROR, 0, methodDesc, &nullData, "Failed - ThinClient method id %d not found.", method);
			sts = REPLAYER_ERROR;
		}
	}

	free(methodDesc);

	return sts;
}

extern "C" SE_INT __declspec(dllexport) SE_ComponentFinaliseProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{
	int status = REPLAYER_SUCCESS;
	char methodDesc[128];
	int errId = 0;
	int errMsgLen = 0;
	
	if (method > 0)
	{
		char pseudoApiCall[64];
		GetMethodName(method, pseudoApiCall);
		sprintf(methodDesc, "SE_ComponentFinaliseProcedure(%d-%s)\0", method, pseudoApiCall);
	}
	else
		sprintf(methodDesc, "SE_ComponentFinaliseProcedure()\0");

	logger->Log(NULL, LOG_INFO, 0, methodDesc, &nullData, "Started");

	if(web_lib_loaded)
		if((status = (*pfWeb_Wrapper_SE_ComponentFinaliseProcedure)(handle, (method - 300), special, n_argument, arguments)) != REPLAYER_SUCCESS)
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, &nullData, "Failed. Failed to call SE_ComponentFinaliseProcedure in Scapa Web Library. Return Code:%d", status);
		
	if (status == REPLAYER_SUCCESS)
		if (commandlinelib_loaded)
			if ((status = (*pfCommandLineWrapper_SE_ComponentFinaliseProcedure)(handle, (method - 200), special, n_argument, arguments)) != REPLAYER_SUCCESS)
				logger->Log(NULL, LOG_ERROR, 0, methodDesc, &nullData, "Failed. Failed to call SE_ComponentFinaliseProcedure in Scapa Command-Line Library. Return Code:%d", status);

	finaliseSessionClientStaticData();

	DeleteCriticalSection(&sendKeyCS);
	DeleteCriticalSection(&keystrokesCS);

	if(engineUtilsLoaded)
		SE_XLibraryDelete(&engineutils);

	if(commandlinelib_loaded)
		SE_XLibraryDelete(&commandlinelib);

	if(web_lib_loaded)
		SE_XLibraryDelete(&web_lib);

	if(scapaHelperLoaded)
		FreeLibrary(scapaHelper);

	_rmtmp();	//remove any temp files

	logger->Log(NULL, status==REPLAYER_SUCCESS?LOG_INFO:LOG_ERROR, 0, methodDesc, &nullData, "%s", status==REPLAYER_SUCCESS?"Succeeded.":"Failed!");

	logger->finalise(&nullData);

	return status;
}

static int validateArgs(char* methodDesc, SE_HANDLE *handle, LoggerUser *logData, int nArgsRequired, int nArgsActual, SE_REFER* args, int* types)
{
	BOOL valid = FALSE;

	if (nArgsActual >= nArgsRequired || nArgsActual >= (nArgsRequired + 4)) // there may be 4 'extra-args' for some reason (jni???)
	{
		int i=0;
		valid = TRUE;

		for (i=0; i<nArgsRequired && valid; i++)
			if (!(valid = args[i].type == types[i]))
				logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Argument %d is not of the correct data type", i+1);
	}

	return valid ? REPLAYER_SUCCESS : REPLAYER_ERROR;
}

// Load required libraries (engineutils.dll, scapa_helper.dll, http.dll and commandline.dll)
static BOOL loadLibraries(char* methodDesc)
{
	BOOL loaded = FALSE;

	SE_XEnvironment runtimeDirectory;

	if (SE_XEnvironmentDir(&runtimeDirectory) != SE_XLIBRARY_ERROR)
	{
		if(runtimeDirectory.exists)
		{
			char* libraryPath = (char*)malloc(sizeof(char) * (strlen(runtimeDirectory.string) + 128));

			sprintf(libraryPath, "%s\\runtime\\engineutils.dll\0", runtimeDirectory.string);
			engineUtilsLoaded = loadEngineUtils(methodDesc, libraryPath);

			sprintf(libraryPath, "%s\\runtime\\scapa_helper.dll\0", runtimeDirectory.string);
			scapaHelperLoaded = loadScapaHelper(methodDesc, libraryPath);

			sprintf(libraryPath, "%s\\applications\\com.scapatech.generic.web\\web.dll\0", runtimeDirectory.string);
			web_lib_loaded = loadWrapper(methodDesc, libraryPath, &web_lib, (void **)&pfWeb_Wrapper_SE_ComponentExecuteProcedure, (void **)&pfWeb_Wrapper_SE_ComponentInitialiseProcedure, (void **)&pfWeb_Wrapper_SE_ComponentFinaliseProcedure);

			sprintf(libraryPath, "%s\\applications\\com.scapatech.microsoft.commandline\\commandline.dll\0", runtimeDirectory.string);
			commandlinelib_loaded = loadWrapper(methodDesc, libraryPath, &commandlinelib, (void **)&pfCommandLineWrapper_SE_ComponentExecuteProcedure, (void **)&pfCommandLineWrapper_SE_ComponentInitialiseProcedure, (void **)&pfCommandLineWrapper_SE_ComponentFinaliseProcedure);

			loaded = TRUE;

			free(libraryPath);
		}
		else
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, &nullData, "Fatal error loading libraries - Scapa runtime directory [%s] does not exist.", runtimeDirectory.string); 
	}
	else
		logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, &nullData, "Fatal error loading libraries - Failed to get Scapa runtime directory from Scapa engine."); 

	return loaded;
}

static BOOL loadWrapper(char* methodDesc, char *path, SE_XLibrary *library, void** executeProc, void** initialiseProc, void** finaliseProc)
{
	BOOL loaded = FALSE;
	
	if(SE_XLibraryCreate(library, path) != SE_XLIBRARY_ERROR)
	{
		char executeProcName []		= "SE_ComponentExecuteProcedure";
		char initialiseProcName []	= "SE_ComponentInitialiseProcedure";
		char finaliseProcName []	= "SE_ComponentFinaliseProcedure";

		if(SE_XLibrarySymbol(library, executeProcName, executeProc) != SE_XLIBRARY_ERROR)
		{
			if(SE_XLibrarySymbol(library, initialiseProcName, initialiseProc) != SE_XLIBRARY_ERROR)
			{
				if(SE_XLibrarySymbol(library, finaliseProcName, finaliseProc) != SE_XLIBRARY_ERROR)
				{
					loaded = TRUE;

					logger->Log(NULL, LOG_INFO, 0, methodDesc, &nullData, "Loaded library: [%s]", path);
				}
				else
					logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, &nullData, "Failed to load entry point '%s' in library: [%s].", finaliseProcName, path); 
			}
			else
				logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, &nullData, "Failed to load entry point '%s' in library: [%s].", initialiseProcName, path); 
		}
		else
			logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, &nullData, "Failed to load entry point '%s' in library: [%s].", executeProcName, path); 
	}
	else
		logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, &nullData, "Failed to load library: [%s].", path); 

	return loaded;
}

static BOOL loadEngineUtils(char* methodDesc, char *path)
{
	BOOL loaded = FALSE;
	
	if(SE_XLibraryCreate(&engineutils, path) != SE_XLIBRARY_ERROR)
	{
		/*
		if(SE_XLibrarySymbol(&engineutils, "SE_TraceIsBroken", (void**)&SE_TraceIsBroken) != SE_XLIBRARY_ERROR)
		{
			if(SE_XLibrarySymbol(&engineutils, "SE_TraceSSTimer", (void**)&SE_TraceSSTimer) != SE_XLIBRARY_ERROR)
			{
				if(SE_XLibrarySymbol(&engineutils, "SE_TraceSSTimerDS", (void**)&SE_TraceSSTimerDS) != SE_XLIBRARY_ERROR)
				{
					if(SE_XLibrarySymbol(&engineutils, "SE_TraceSleepTime", (void**)&SE_TraceSleepTime) != SE_XLIBRARY_ERROR)
					{
						if(SE_XLibrarySymbol(&engineutils, "SE_GetPickerIndex", (void**)&SE_GetPickerIndex) != SE_XLIBRARY_ERROR)
						{
							if(SE_XLibrarySymbol(&engineutils, "SE_GetPickerUniform", (void**)&SE_GetPickerUniform) != SE_XLIBRARY_ERROR)
							{
								if(SE_XLibrarySymbol(&engineutils, "SE_GetPickerSequential", (void**)&SE_GetPickerSequential) != SE_XLIBRARY_ERROR)
								{
									if(SE_XLibrarySymbol(&engineutils, "SE_TraceVerdict", (void**)&SE_TraceVerdict) != SE_XLIBRARY_ERROR)
									{*/
										loaded = TRUE;
										
									/*	logger->Log(NULL, LOG_INFO, 0, methodDesc, &nullData, "Loaded library: [%s]", path);
									}
									else
										logger->Log(NULL, LOG_WARNING, 0, methodDesc, &nullData, "Failed to load 'SE_TraceVerdict' in library: [%s]", path);
								}
								else
									logger->Log(NULL, LOG_WARNING, 0, methodDesc, &nullData, "Failed to load 'SE_GetPickerSequential' in library: [%s]", path);
							}
							else
								logger->Log(NULL, LOG_WARNING, 0, methodDesc, &nullData, "Failed to load 'SE_GetPickerUniform' in library: [%s]", path);
						}
						else
							logger->Log(NULL, LOG_WARNING, 0, methodDesc, &nullData, "Failed to load 'SE_GetPickerIndex' in library: [%s]", path);
					}
					else
						logger->Log(NULL, LOG_WARNING, 0, methodDesc, &nullData, "Failed to load 'SE_TraceSleepTime' in library: [%s]", path);
				}
				else
					logger->Log(NULL, LOG_WARNING, 0, methodDesc, &nullData, "Failed to load 'SE_TraceSSTimerDS' in library: [%s]", path);
			}
			else
				logger->Log(NULL, LOG_WARNING, 0, methodDesc, &nullData, "Failed to load 'SE_TraceSSTimer' in library: [%s]", path);
		}
		else
			logger->Log(NULL, LOG_WARNING, 0, methodDesc, &nullData, "Failed to load 'SE_TraceIsBroken' in library: [%s]", path);*/
	}
	else
		logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, &nullData, "Failed to load library: [%s].", path); 


	return loaded;
}

static BOOL loadScapaHelper(char* methodDesc, char *path)
{
	BOOL loaded = FALSE;

	if (scapaHelper = LoadLibrary(path))
	{
		if ((setStppdbTimer = (t_SetStppdbTimer)GetProcAddress(scapaHelper, "SetStppdbProperty")) != NULL)
		{
			if ((Gunzip = (t_Gunzip)GetProcAddress(scapaHelper, "Gunzip")) != NULL)
			{
				loaded = TRUE;

				logger->Log(NULL, LOG_INFO, 0, methodDesc, &nullData, "Loaded library: [%s]", path);
			}
			else
				logger->Log(NULL, LOG_WARNING, 0, methodDesc, &nullData, "Failed to load 'Gunzip' in library: [%s]", path);
		}
		else
			logger->Log(NULL, LOG_WARNING, 0, methodDesc, &nullData, "Failed to load 'SetStppdbProperty' in library: [%s]", path);
	}
	else
		logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, &nullData, "Failed to load library: [%s].", path); 

	return loaded;
}

char *getProtTypeAsString(int type)
{
	switch (type)
	{
		case PROTOCOL_NONE:
			return "";
		case PROTOCOL_RDP:
			return "RDP";
		case PROTOCOL_ICA:
			return "ICA";
		case PROTOCOL_TCP:
			return "TCP";
		default:
			return "Unknown";
	}
}

SE_INT setString(SE_HANDLE*	handle, char* methodDesc, SE_STRING* target, char* value)
{
	SE_INT sts = FAILURE;

	int	capacity = target->size - 2;
	int	required = strlen(value);

	//Log(handle, LOG_LOG, 0, 0, methodDesc, logData, "Capacity:%d, Required:%d", capacity, required);

	if (required <= capacity)
	{
		strcpy((char*)target->data, value);
		sts = SUCCESS;
	}
	else
		logger->Log(handle, LOG_ERROR, 0, methodDesc, &nullData, "Result string argument is too small. Required:%d, Capacity:%d (assuming the argument is parameterised)", required, capacity);

	return sts;
}

void GetMethodName(int method, char *name)
{
	switch (method)
	{
		case 0:
			sprintf(name, "NullOperation\0");
			break;

		case 10101:
			sprintf(name, "StartIteration\0");
			break;

		case REPLAYER_METHOD_STARTUP:
			sprintf(name, "ThinClientStartup\0");
			break;
		
		case REPLAYER_METHOD_SCRIPT:
			sprintf(name, "ThinClientSetScript\0");
			break;

		case REPLAYER_METHOD_SCRIPTLIST:
			sprintf(name, "ThinClientSetScriptList\0");
			break;

		case REPLAYER_METHOD_SCRIPTNAMES:
			sprintf(name, "ThinClientSetScriptNames\0");
			break;
	
		case REPLAYER_METHOD_SCRIPT_KEYS:
			sprintf(name, "ThinClientSetScriptCryptKeys\0");
			break;

		case REPLAYER_METHOD_SCRIPT_USER:
			sprintf(name, "ThinClientSetScriptUser\0");
			break;

		case REPLAYER_METHOD_START:
			sprintf(name, "ThinClientStart\0");
			break;
		
		case REPLAYER_METHOD_INITIALIZE:
			sprintf(name, "ThinClientInitialize\0");
			break;
		
		case REPLAYER_METHOD_SESSION_START:
			sprintf(name, "ThinClientStartSession\0");
			break;

		case REPLAYER_METHOD_SESSION_FINISH:
			sprintf(name, "ThinClientFinishSession\0");
			break;

		case REPLAYER_METHOD_FINISH:
			sprintf(name, "ThinClientFinish\0");
			break;
		
		case REPLAYER_METHOD_CLEANUP:
			sprintf(name, "ThinClientCleanup\0");
			break;
		
		case REPLAYER_METHOD_STARTUPEX:
			sprintf(name, "ThinClientStartupEx\0");
			break;
		
		case REPLAYER_METHOD_LISTENER:
			sprintf(name, "ThinClientListener\0");
			break;
		
		case REPLAYER_METHOD_PULLFILE:
			sprintf(name, "ThinClientPullFile\0");
			break;

		case REPLAYER_METHOD_PUSHFILE:
			sprintf(name, "ThinClientPushFile\0");
			break;

		case REPLAYER_METHOD_RECOVERYCONFIG:
			sprintf(name, "ThinClientSetRecoveryConfig\0");
			break;

		case REPLAYER_METHOD_GETSYSINFO:
			sprintf(name, "ThinClientGetSysInfo\0");
			break;

		case REPLAYER_METHOD_SETMANUALCLIENT:
			sprintf(name, "ThinClientSetManualClient\0");
			break;

		case REPLAYER_METHOD_SET_PRECONNECTION_CMD:
			sprintf(name, "ThinClientSetPreConnectionCmd\0");
			break;

		case REPLAYER_METHOD_SETWEBSERVER:
			sprintf(name, "ThinClientSetWebServer\0");
			break;

		case REPLAYER_METHOD_SETWEBHOME:
			sprintf(name, "ThinClientSetWebHome\0");
			break;

		case REPLAYER_METHOD_RESET_SCRIPT:
			sprintf(name, "ThinClientResetScript\0");
			break;

		case REPLAYER_METHOD_LOGGING:
			sprintf(name, "ThinClientLogging\0");
			break;

		case REPLAYER_METHOD_HTTP_STARTUP:
			sprintf(name, "HttpStartup\0");
			break;

		case REPLAYER_METHOD_HTTP_GETCOOKIEVALUE:
			sprintf(name, "HttpGetCookieValue\0");
			break;

		case REPLAYER_METHOD_HTTP_TRANSACT:
			sprintf(name, "HttpTransact\0");
			break;

		case REPLAYER_METHOD_HTTP_CLEARCOOKIE:
			sprintf(name, "HttpClearCookie\0");
			break;

		case REPLAYER_METHOD_HTTP_PARSERESPONSE:
			sprintf(name, "HttpParseResponse\0");
			break;

		case REPLAYER_METHOD_HTTP_CLEANUP:
			sprintf(name, "HttpCleanup\0");
			break;

		case REPLAYER_METHOD_HTTP_SEARCHRESPONSE:
			sprintf(name, "HttpSearchResponse\0");
			break;

		case REPLAYER_METHOD_HTTP_SETCOOKIE:
			sprintf(name, "HttpSetCookie\0");
			break;

		case REPLAYER_METHOD_COMMANDLINE_STARTUP:
			sprintf(name, "CommandLineStartup\0");
			break;

		case REPLAYER_METHOD_COMMANDLINE_CALLCOMMAND:
			sprintf(name, "CommandLineCallCommand\0");
			break;

		case REPLAYER_METHOD_COMMANDLINE_CLEANUP:
			sprintf(name, "CommandLineCleanup\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_CREATE_CLIENT:
			sprintf(name, "httpCreateClient\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_DESTROY_CLIENT:
			sprintf(name, "httpDestroyClient\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_CREATE_REQUEST:
			sprintf(name, "httpCreateRequest\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_DESTROY_REQUEST:
			sprintf(name, "httpDestroyRequest\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_RUN_REQUEST:
			sprintf(name, "httpRunRequest\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_ADD_SUCCESS:
			sprintf(name, "httpAddSuccess\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_ADD_FAILURE:
			sprintf(name, "httpAddFailure\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_PRINT_RESPONSE:
			sprintf(name, "httpPrintResponse\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_PRINT_REQUEST:
			sprintf(name, "httpPrintRequest\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_SET_PROXY:
			sprintf(name, "httpSetProxy\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_PARSE_RESPONSE:
			sprintf(name, "httpParseResponse\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_EMPTY_COOKIE_JAR:
			sprintf(name, "httpEmptyCookieJar\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_ADD_MANUAL_COOKIE:
			sprintf(name, "httpAddManualCookie\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_PRINT_ALL_REQUESTS:
			sprintf(name, "httpPrintAllRequests\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_PRINT_ALL_RESPONSES:
			sprintf(name, "httpPrintAllResponses\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_SET_RETRIES:
			sprintf(name, "httpSetRetries\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_SET_TIMEOUT:
			sprintf(name, "httpSetTimeout\0");
			break;

		case REPLAYER_METHOD_PRINT_STRING:
			sprintf(name, "printString\0");
			break;

		case REPLAYER_METHOD_SET_STRING:
			sprintf(name, "setString\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_CLOSE_KEEP_ALIVE_SOCKETS:
			sprintf(name, "httpCloseKeepAliveSockets\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_CREATE_BROWSER:
			sprintf(name, "httpCreateBrowser\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_RUN_BROWSER:
			sprintf(name, "httpRunBrowser\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_DESTROY_BROWSER:
			sprintf(name, "httpDestroyBrowser\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_ADD_REQUEST_TO_BROWSER:
			sprintf(name, "httpAddRequestToBrowser\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_EMPTY_BROWSER:
			sprintf(name, "httpEmptyBrowser\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_SET_NAGLE_ALGORITHM:
			sprintf(name, "httpSetNagleAlgorithm\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_MINI_PRINT_ALL_REQUESTS:
			sprintf(name, "httpMiniPrintAllRequests\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_MINI_PRINT_ALL_RESPONSES:
			sprintf(name, "httpMiniPrintAllResponses\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_MINI_PRINT_REQUEST:
			sprintf(name, "httpMiniPrintRequest\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_MINI_PRINT_RESPONSE:
			sprintf(name, "httpMiniPrintResponse\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_SET_ERROR_REPORTING_LEVEL:
			sprintf(name, "httpSetErrorReportingLevel\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_WRITE_ALL_REQUESTS_RESPONSES_TO_FILE:
			sprintf(name, "httpWriteAllHTTPRequestsResponsesToFile\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_WRITE_ALL_REQUESTS_TO_FILE:
			sprintf(name, "httpWriteAllHTTPRequestsToFile\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_WRITE_ALL_RESPONSES_TO_FILE:
			sprintf(name, "httpWriteAllHTTPResponsesToFile\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_GET_RESPONSE_BODY:
			sprintf(name, "httpGetResponseBody\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_PARSE_STRING:
			sprintf(name, "parseString\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_GET_WHOLE_RESPONSE_BODY:
			sprintf(name, "httpGetWholeResponseBody\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_SET_CLIENT_IP_ADDRESS:
			sprintf(name, "httpSetClientIPAddress\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_CLEANUP:
			sprintf(name, "httpCleanup\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_JAVA_STARTUP:
			sprintf(name, "Java.startup\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_JAVA_STARTLOOP:
			sprintf(name, "Java.startLoop\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_JAVA_MEMORY_SAVING_OFF:
			sprintf(name, "Java.memorySavingOff\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_JAVA_MEMORY_SAVING_ON:
			sprintf(name, "Java.memorySavingOn\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_JAVA_GARBAGE_COLLECTION:
			sprintf(name, "Java.garbageCollection\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_JAVA_CLEANUP:
			sprintf(name, "Java.cleanup\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_JAVA_CALL_STATIC_OBJECT_FUNCTION:
			sprintf(name, "Java.callStaticObjectFunction\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_JAVA_END_MAIN_LOOP_ON_FIRST_FAIL:
			sprintf(name, "Java.endMainLoopOnFirstFail\0");
			break;

		case REPLAYER_METHOD_HTTP_1_1_JAVA_CONVERT_JAVA_STRING_TO_STRING:
			sprintf(name, "Java.convertJavaStringToString\0");
			break;

		case SCAPA_HELPER_STRING_REPLACE:
			sprintf(name, "String.replace\0");
			break;
		case SCAPA_HELPER_STRING_CHARAT:
			sprintf(name, "String.charAt\0");
			break;

		case SCAPA_HELPER_STRING_REMOVESTRING:
			sprintf(name, "String.removeString\0");
			break;

		case SCAPA_HELPER_STRING_PARSESTRING:
			sprintf(name, "String.parseString\0");
			break;

		case SCAPA_HELPER_STRING_PARSESTRING2:
			sprintf(name, "String.parseString2\0");
			break;

		case SCAPA_HELPER_STRING_REPLACE2:
			sprintf(name, "String.replace2\0");
			break;

		case SCAPA_HELPER_SET_STPPDB_PROPERTY:
			sprintf(name, "SetStppdbProperty");
			break;

		case SCAPA_HELPER_GENERATE_GUID:
			sprintf(name, "GenerateGUID");
			break;

		case SCAPA_HELPER_GET_CURRENT_TIME:
			sprintf(name, "GetCurrentTime");
			break;

		case SCAPA_HELPER_GET_CURRENT_UNIX_TIME:
			sprintf(name, "GetCurrentUnixTime");
			break;

		case SCAPA_HELPER_GET_CURRENT_UNIX_TIME_MILLIS:
			sprintf(name, "GetCurrentUnixTimeMillis");
			break;

		case SCAPA_HELPER_CREATE_FILE:
			sprintf(name, "CreateFile");
			break;

		case SCAPA_HELPER_DELETE_FILE:
			sprintf(name, "DeleteFile");
			break;

		default:
			sprintf(name, "UnknownMethodID_%d\0", method);
	}
}
