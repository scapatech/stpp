/***********************************************************************
 * Copyright (C) Scapa Technologies Limited 1998-2004
 *
 * Component: ThinClient server agent
 * Authors:   Ben Younger
 * Revisions: Feb 2003 Aileen Rankin
 *			  Sept 2010 Neil Sanderson
 *
 ***********************************************************************/
#include "repagent.hpp"

int APIENTRY WinMain(HINSTANCE hInstance, HINSTANCE hPrevInstance, LPSTR lpCmdLine, int nCmdShow)
{		
	int result = MESSAGE_ERROR;
	char methodDesc [] = "Main";
	MetaFrameAgent* agent = new MetaFrameAgent(methodDesc);

	result = agent->Serve(methodDesc, lpCmdLine);

	delete(agent);

	return result;
}

MetaFrameAgent::MetaFrameAgent(char* methodDesc)
{	
	int i = 0;
	DWORD currentPID = GetCurrentProcessId();
	char tmp[64];

	logger = new Logger();
	logData = new LoggerUser;
	logger->initialise(logData, "Scapa_Metagent", Logger::GetEnvironmentLogLevel("SCAPA_METAGENT_LOGLEVEL", LOG_ERROR));
	logData->protocol = (char*)realloc(logData->protocol, sizeof(char) * (strlen(CONNECTION_TYPE_UNK_STR) + 1));
	sprintf(logData->protocol, "%s\0", CONNECTION_TYPE_UNK_STR);

	pureHelp = FALSE;

	metagentPersist = TRUE;
	multiTest = FALSE;
	sessionLogoff = TRUE;
	sessionForceLogoff = FALSE;
	
	enforcedProtocol = NULL;

	scapaWaitMulti = 1000;

	sessionIdleTimeout				= SESSION_IDLE_TIMEOUT_DEFAULT;

	sessionValidationTimeout		= SESSION_VALIDATION_TIMEOUT_DEFAULT;

	scriptIdleTimeout				= SCRIPT_IDLE_TIMEOUT_DEFAULT;
	scriptScapaStartTimeout			= SCRIPT_STARTUP_TIMEOUT_DEFAULT;
	scriptScapaAutoBeginLoopTimeout = SCRIPT_INITIALISATION_TIMEOUT_DEFAULT;
	scriptScapaMainLoopTimeout		= SCRIPT_EXECUTION_TIMEOUT_DEFAULT;
	scriptScapaFinishTimeout		= SCRIPT_FINALISATION_TIMEOUT_DEFAULT;
	scriptShutdownTimeout			= SCRIPT_SHUTDOWN_TIMEOUT_DEFAULT;
	recoveryCommandTimeout			= SCRIPT_CLEANUP_CMD_TIMEOUT_DEFAULT;

	scriptMaxRecoveries = MAX_SCRIPT_RECOVERIES_DEFAULT;
	scriptRecoveryCount = 0;
	
	testStopMonitorPollingPeriod	= AUTO_TESTSTOP_DETECTION_PERIOD_DEFAULT;

	serviceScriptThread = NULL;
	serviceClientThread = NULL;

	testStopDetectorThread = NULL;
	keepAliveThread = NULL;
	sessionValidatorThread = NULL;
	initialProgramRunnerThread = NULL;
	sessionInitialisationCmdRunnerThread = NULL;
	sessionFinalisationCmdRunnerThread = NULL;

	transportListenerAgents = NULL;
	transportListenerAgentsCount = 0;

	tcpPort = DEFAULT_TCPVC_PORT;

	scriptChannel = new MessageChannel;
	scriptChannel->handle = NULL;
	scriptChannel->readCS = NULL;
	scriptChannel->writeCS = NULL;
	scriptChannel->remoteName = SCRIPT_DESC;
	
	scriptCmdProcess.hProcess = NULL;
	scriptProcess = NULL;
	
	scriptPipeConnected = FALSE;
	
	doScreenDumpOnTimeout = FALSE;
	
	totalTaskWait = 0;
	totalRVTaskWait = 0;
	unModScript = FALSE;
	loopyScript = FALSE;
	maxGenGroup = 0;

	finalising = FALSE;
	testStopped = FALSE;
	testStopDetected = FALSE;
	scriptStoppedItself = FALSE;

	initialProgram = NULL;
	initialProgramType = FALSE;
	postConnectionDelay = 0;

	executeCommand = NULL;
	initializeCommand = NULL;
	finalizeCommand = NULL;
	recoveryCommand = NULL;

	currentScriptCmd = NULL;

	sessionValidated = FALSE;
	windowTitleValidator = NULL;
	windowClassValidator = NULL;
	windowProcessNameValidator = NULL;

	timers = new Timers();

	scriptCmdIndex = 0;

	groupPickerVal = NULL;

	for (i=0; i<MAX_SCRIPTS; i++)
	{
		scriptNamedStateInts[i].count = 0;
		scriptNamedStateInts[i].names = NULL;
		scriptNamedStateInts[i].values = NULL;

		scriptNamedStateStrs[i].count = 0;
		scriptNamedStateStrs[i].names = NULL;
		scriptNamedStateStrs[i].values = NULL;

		scriptStates[i] = 0;
	}

	winperfAgentRegistered = FALSE;
	
	sprintf(tmp, "Local\\ScriptControlEvent_%4d\0", currentPID);
	hScriptControlEvent = CreateEvent(NULL, FALSE, FALSE, tmp);

	sprintf(tmp, "Local\\ServiceClientStartedEvent_%4d\0", currentPID);
	hServiceClientStartedEvent = CreateEvent(NULL, FALSE, FALSE, tmp);

	sprintf(tmp, "Local\\ScriptFailedEvent_%4d\0", currentPID);
	scriptFailedEvent = CreateEvent(NULL, TRUE, FALSE, tmp);

	sprintf(tmp, "Local\\ClientBeginLoopRespondedEvent_%4d\0", currentPID);
	clientBeginLoopRespondedEvent = CreateEvent(NULL, FALSE, FALSE, tmp);

	sprintf(tmp, "Local\\ClientRendezvousRespondedEvent_%4d\0", currentPID);
	clientRendezvousRespondedEvent = CreateEvent(NULL, FALSE, FALSE, tmp);

	sprintf(tmp, "Local\\ClientGetPickerRespondedEvent_%4d\0", currentPID);
	clientGetPickerRespondedEvent = CreateEvent(NULL, FALSE, FALSE, tmp);

	sprintf(tmp, "Local\\ClientSetVerdictRespondedEvent_%4d\0", currentPID);
	clientSetVerdictRespondedEvent = CreateEvent(NULL, FALSE, FALSE, tmp);

	sprintf(tmp, "Local\\ClientDecryptRespondedEvent_%4d\0", currentPID);
	clientDecryptRespondedEvent = CreateEvent(NULL, FALSE, FALSE, tmp);

	sprintf(tmp, "Local\\ClientGetClientHostNameRespondedEvent_%4d\0", currentPID);
	clientGetClientHostNameRespondedEvent = CreateEvent(NULL, FALSE, FALSE, tmp);

	sprintf(tmp, "Local\\ClientGetClientPIDRespondedEvent_%4d\0", currentPID);
	clientGetClientPIDRespondedEvent = CreateEvent(NULL, FALSE, FALSE, tmp);
	
	sprintf(tmp, "Local\\ClientGetClientAgentIDRespondedEvent_%4d\0", currentPID);
	clientGetClientAgentIDRespondedEvent = CreateEvent(NULL, FALSE, FALSE, tmp);

	sprintf(tmp, "Local\\ClientRunClientCommandRespondedEvent_%4d\0", currentPID);
	clientRunClientCommandRespondedEvent = CreateEvent(NULL, FALSE, FALSE, tmp);

	sprintf(tmp, "Local\\ClientScriptStillRunningRespondedEvent_%4d\0", currentPID);
	clientScriptStillRunningRespondedEvent = CreateEvent(NULL, FALSE, FALSE, tmp);

	sprintf(tmp, "Local\\ScapaSleepInterruptedEvent_%4d\0", currentPID);
	scapaSleepInterruptedEvent = CreateEvent(NULL, FALSE, FALSE, tmp);

	InitializeCriticalSection(&scriptTerminationCS);

	InitializeCriticalSection(&scriptFailureCS);

	if ((hGenLib = LoadLibrary(GENERALISATION_DLL)))
	{
		pfLoadGenFiles = (LoadGenFiles)GetProcAddress(hGenLib, "LoadGenFiles");
		pfGetPickerType = (GetPickerType)GetProcAddress(hGenLib, "GetPickerType");
		pfGetMaxVariants = (GetMaxVariants)GetProcAddress(hGenLib, "GetMaxVariants");
		pfGetParamValue = (GetParamValue)GetProcAddress(hGenLib, "GetParamValue");
		pfGetGroupIndex = (GetGroupIndex)GetProcAddress(hGenLib, "GetGroupIndex");
	}

	logger->Log(NULL, hGenLib?LOG_DEBUG:LOG_ERROR, hGenLib?0:GetLastError(), methodDesc, logData, "LoadLibrary(%s) %s", GENERALISATION_DLL, hGenLib?"succeeded":"failed");
}

MetaFrameAgent::~MetaFrameAgent(void)
{
	if (hGenLib)
		FreeLibrary(hGenLib);

	free(enforcedProtocol);

	free(initialProgram);

	free(executeCommand);
	free(initializeCommand);
	free(finalizeCommand);
	free(recoveryCommand);
	free(currentScriptCmd);

	free(windowTitleValidator);
	free(windowClassValidator);
	free(windowProcessNameValidator);

	delete[] groupPickerVal;

	for (int i=0; i<MAX_SCRIPTS; i++)
	{
		free(scriptNamedStateInts[i].names);
		free(scriptNamedStateInts[i].values);

		free(scriptNamedStateStrs[i].names);
		free(scriptNamedStateStrs[i].values);
	}

	for (int i = 0; i < transportListenerAgentsCount; i++)
	{
		transportListenerAgents[i];
		free(transportListenerAgents);
	}

	CloseHandle(hScriptControlEvent);
	CloseHandle(hServiceClientStartedEvent);

	CloseHandle(scapaSleepInterruptedEvent);
	CloseHandle(clientBeginLoopRespondedEvent);
	CloseHandle(clientRendezvousRespondedEvent);
	CloseHandle(clientGetPickerRespondedEvent);
	CloseHandle(clientSetVerdictRespondedEvent);
	CloseHandle(clientDecryptRespondedEvent);
	CloseHandle(clientGetClientHostNameRespondedEvent);
	CloseHandle(clientGetClientPIDRespondedEvent);
	CloseHandle(clientGetClientAgentIDRespondedEvent);
	CloseHandle(clientRunClientCommandRespondedEvent);
	CloseHandle(clientScriptStillRunningRespondedEvent);
	
	
	DeleteCriticalSection(&scriptTerminationCS);
	DeleteCriticalSection(&scriptFailureCS);

	delete scriptChannel;
	delete(timers);

	logger->finalise(logData);
	delete logData;
	delete logger;
}

int MetaFrameAgent::Serve(char* methodDesc, LPSTR lpCmdLine)
{
	int sts = MESSAGE_ERROR;

	if ((sts = FetchArgs(methodDesc, lpCmdLine)) == MESSAGE_SUCCESS && !pureHelp)
	{
		if ((sts = vChannel.Initialise(methodDesc, logger, logData, sessionIdleTimeout, tcpPort, enforcedProtocol)) == MESSAGE_SUCCESS)
		{
			if ((sts = CreateScriptPipe(methodDesc)) == MESSAGE_SUCCESS)
			{
				int connectionCount = 0;
				int connectionAttemptCount = 0;
				BOOL logoff = FALSE;
				BOOL stop = FALSE;
				LONGLONG startTime = Message::ClockMillis();
				LONGLONG lastContactTime = startTime;
				LONGLONG now = startTime;

				//StartLineProtocolListener(methodDesc);

				while (!testStopped && !stop)
				{
					now = Message::ClockMillis();

					logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Awaiting client %sconnection - ReconnectionSupport:[%s], SessionIdleTime:[%d/%lu], TestTimeoutRemains:[%d/%d]", connectionCount==0?"":"re-", presentBoolean(vChannel.reconnectable), (int)(now-lastContactTime), sessionIdleTimeout,  vChannel.testTimeout, vChannel.testTimeoutRemains);

					if (connectionCount == 0 || !(stop = !vChannel.reconnectable))
					{
						if (connectionAttemptCount == 0 || !(stop = doTimeout(sessionIdleTimeout) && (now - lastContactTime) >= sessionIdleTimeout))
						{
							if (connectionCount == 0 || !(stop = doTimeout(vChannel.testTimeout) && (now - lastContactTime) >= vChannel.testTimeoutRemains))
							{
								if (vChannel.ConnectClient(methodDesc, &logData->protocol, connectionCount) == MESSAGE_SUCCESS)
								{
									sts = MESSAGE_SUCCESS;

									sessionIdleTimeout = vChannel.sessionIdleTimeout;

									logoff = !vChannel.IsSelfTestMode() && sessionLogoff && !(NEVER_KILL_WINDOWS);

									StartKeepAlive(methodDesc);

									while(!testStopped && sts==MESSAGE_SUCCESS)
										sts = AwaitClientMessage(CLIENT_DESC, vChannel.GetConnectionType(), IsScriptRunning(0)?METAFRAME_CLIENT_RQ_STOPSCRIPT:METAFRAME_CLIENT_RQ_STARTSCRIPT, sessionIdleTimeout, SESSION_IDLE_TIMEOUT_DESC, LOG_ERROR);

									logger->Log(NULL, sts==MESSAGE_SUCCESS?LOG_INFO:LOG_ERROR, 0, methodDesc, logData, "Client connection %s", sts==MESSAGE_SUCCESS?"finished":"lost unexpectedly");
									
									lastContactTime = Message::ClockMillis();

									StopKeepAlive(methodDesc);
									
									StopScriptAndServiceThread(methodDesc, FALSE);

									StopSessionValidatorThread(methodDesc);	// Belt'n'braces
									StopInitialProgramRunnerThread(methodDesc);	// Belt'n'braces
									StopSessionInitialisationCmdRunnerThread(methodDesc); // Belt'n'braces
									StopSessionFinalisationCmdRunnerThread(methodDesc);	// Belt'n'braces

									vChannel.CloseVirtualChannels(methodDesc, &logData->protocol);

									connectionCount++;
								}
								else
								{
									if (connectionCount == 0)
									{
										if (!metagentPersist)
											stop = TRUE;
										else if (sessionForceLogoff)
											logoff = TRUE;
									}
								}

								connectionAttemptCount++;
							}
							else
							{
								logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "%s (%d) triggered %d ms after %s startup", TEST_TIMEOUT_DESC, vChannel.testTimeout, (int)(now - startTime), ME);

								if (multiTest)
								{
									stop = FALSE;
									vChannel.testTimeout = 0;
								}
							}
						}
						else
							logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "%s (%lu) triggered %d ms after %s startup", SESSION_IDLE_TIMEOUT_DESC, sessionIdleTimeout, (int)(now - startTime), ME);
					}
					else
						logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Session-Reconnect-Supported is switched off");

					if (testStopped && multiTest)
						testStopped = FALSE;
				}

				//StopLineProtocolListener(methodDesc);

				if (logoff)
					WindowsLogoff(methodDesc);
			}
		}
	}

	return sts;
}

int MetaFrameAgent::FetchArgs(char* callingMethod, LPSTR lpCmdLine)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	int sts = MESSAGE_SUCCESS;

	sprintf(methodDesc, "%s::FetchArgs\0", callingMethod);

	if (__argv[1] != NULL)
	{
		if (_strnicmp(__argv[1], "ICA", 3) == 0 || _strnicmp(__argv[1], "RDP", 3) == 0 || _strnicmp(__argv[1], "TCP", 3) == 0)
		{
			int myTCPPort = tcpPort;

			if (__argv[2] != NULL)
			{
				sessionIdleTimeout = atoi(__argv[2]);
				
				if (sessionIdleTimeout < 0)
					sessionIdleTimeout *= -1; // a negative value for session timeout was used to disable auto-resonation

				if (__argv[3] != NULL)
					myTCPPort = atoi(__argv[3]);
			}

			if (myTCPPort > 65535)
			{
				logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Arg 3 - Invalid (out of range) port number:[%d] - Useage: %s", myTCPPort, ORIGINAL_USEAGE);
				sts = MESSAGE_ERROR;
			}
			else
				tcpPort = myTCPPort;
		}
		else
			sts = NewFetchArgs(methodDesc, lpCmdLine);
	}
	else
		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Command line arguments empty - defaults will be used.");

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::NewFetchArgs(char* methodDesc, LPSTR lpCmdLine)
{
	int sts = MESSAGE_SUCCESS;
	BOOL help = FALSE;
	pureHelp = FALSE;	// pureHelp means -h is the ONLY argument
	char* argName = NULL;

	for (int i=1; i<__argc && sts == MESSAGE_SUCCESS; i++)
	{
		argName = __argv[i];

		if ((_stricmp(argName, "-sessionIdleTimeout") == 0 || _stricmp(argName, "-sit") == 0 || _stricmp(argName, "-timeout") == 0))
		{
			sts = ParseDWORD(methodDesc, argName, __argv[++i], &sessionIdleTimeout);
		}
		else if (_stricmp(argName, "-tcpPort") == 0 || _stricmp(argName, "-port") == 0)
		{
			int tmp = 0;

			if ((sts = ParseInteger(methodDesc, argName, __argv[++i], &tmp)) == MESSAGE_SUCCESS)
			{
				if (tmp > 65535 || tmp < 0)
				{
					logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Invalid port number:[%d] - Out of range - Valid range 0 to 65535 inclusive", tmp);
					sts = MESSAGE_ERROR;
				}
				else
					tcpPort = tmp;
			}
		}
		else if (_stricmp(argName, "-protocol") == 0)
		{
			int len = 0;
			
			i++;

			if (__argv[i] && (len = strlen(__argv[i])) > 0)
			{
				enforcedProtocol = (char*)realloc(enforcedProtocol, len + 1);
				memcpy(enforcedProtocol, __argv[i], len);
				memset(enforcedProtocol + len, 0, 1);

				if (!(_strnicmp(enforcedProtocol, CONNECTION_TYPE_RDP_STR, 3) == 0 || _strnicmp(enforcedProtocol, CONNECTION_TYPE_ICA_STR, 3) == 0 || _strnicmp(enforcedProtocol, CONNECTION_TYPE_TCP_STR, 3) == 0))
				{
					logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Invalid protocol:[%s] - Valid values are RDP, ICA or TCP", __argv[i]);
					sts = MESSAGE_ERROR;
				}
			}
			else
			{
				logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Command line switch '%s' must be followed by a string value (Valid values are RDP, ICA or TCP)", argName);
				sts = MESSAGE_ERROR;
			}
		}
		else if (_stricmp(argName, "-persist") == 0)
		{
			sts = ParseBoolean(methodDesc, argName, __argv[++i], &metagentPersist);
		}
		else if (_stricmp(argName, "-multitest") == 0)
		{
			sts = ParseBoolean(methodDesc, argName, __argv[++i], &multiTest);
		}
		else if (_stricmp(argName, "-logoff") == 0)
		{
			sts = ParseBoolean(methodDesc, argName, __argv[++i], &sessionLogoff);
		}
		else if (_stricmp(argName, "-flogoff") == 0)
		{
			sts = ParseBoolean(methodDesc, argName, __argv[++i], &sessionForceLogoff);
		}
		else if (_stricmp(argName, "-logLevel") == 0)
		{
			sts = ParseInteger(methodDesc, argName, __argv[++i], &(logData->logLevel));
		}
		else if (_stricmp(argName, "-h") == 0 || _stricmp(argName, "-help") == 0 || _stricmp(argName, "-?") == 0 || _stricmp(argName, "/h") == 0 || _stricmp(argName, "/?") == 0)
		{
			help = TRUE;
			pureHelp = __argc == 2; // Its only 'pure' help if the help switch is the only argument.
		}
		else
		{
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Unrecognised or invalid command-line argument #%d:[%s]", i, argName);
			sts = MESSAGE_ERROR;
		}
	}

	if (sts != MESSAGE_SUCCESS)
		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Invalid command arguments: [%s]", lpCmdLine);

	if (help || sts != MESSAGE_SUCCESS)
	{
		char * useage = NULL;

		CreateUseage(&useage);

		if (pureHelp)
		{
			char title[64];
			sprintf(title, "%s Useage\0", ME);
			MessageBox(NULL, useage, title, MB_OK);
		}
		else
			logger->Log(NULL, LOG_LOG, 0, methodDesc, logData, "Usage:\n\n%s\n", useage);

		free(useage);
	}

	return sts;
}

int MetaFrameAgent::ParseBoolean(char* methodDesc, char* argName, char* boolStr, BOOL* result)
{
	int sts = MESSAGE_SUCCESS;
	char* subMsg = NULL;

	if (boolStr && strlen(boolStr))
	{
		if (_stricmp(boolStr, "true") == 0 || _stricmp(boolStr, "t") == 0 || _stricmp(boolStr, "yes") == 0 || _stricmp(boolStr, "y") == 0 || _stricmp(boolStr, "1") == 0)
			*result = TRUE;
		else if (_stricmp(boolStr, "false") == 0 || _stricmp(boolStr, "f") == 0 || _stricmp(boolStr, "no") == 0 || _stricmp(boolStr, "n") == 0 || _stricmp(boolStr, "0") == 0)
			*result = FALSE;
		else
		{
			subMsg = (char*)malloc(sizeof(char) * (strlen(boolStr) + 64));
			sprintf(subMsg, " - Value '%s' is not a valid boolean string\0", boolStr);

			sts = MESSAGE_ERROR;
		}
	}
	else
		sts = MESSAGE_ERROR;
		
	if (sts != MESSAGE_SUCCESS)
		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Command line switch '%s' must be followed by a boolean string indicating true or false%s", argName, subMsg?subMsg:"");

	free(subMsg);

	return sts;
}

int MetaFrameAgent::ParseInteger(char* methodDesc, char* argName, char* intStr, int* result)
{
	int sts = MESSAGE_SUCCESS;
	char* subMsg = NULL;

	if (intStr && strlen(intStr))
	{
		int tmp = atoi(intStr);

		if (tmp == 0 && _stricmp(intStr, "0") != 0)
		{
			subMsg = (char*)malloc(sizeof(char) * (strlen(intStr) + 64));
			sprintf(subMsg, " - Value '%s' is not a valid integer value\0", intStr);

			sts = MESSAGE_ERROR;
		}
		else
			*result = tmp;
	}
	else
		sts = MESSAGE_ERROR;
		
	if (sts != MESSAGE_SUCCESS)
		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Command line switch '%s' must be followed by an integer value%s", argName, subMsg?subMsg:"");

	free(subMsg);

	return sts;
}

int MetaFrameAgent::ParseDWORD(char* methodDesc, char* argName, char* longStr, DWORD* result)
{
	int sts = MESSAGE_SUCCESS;
	char* subMsg = NULL;

	if (longStr && strlen(longStr))
	{
		DWORD tmp = atol(longStr);

		if (tmp == 0 && _stricmp(longStr, "0") != 0)
		{
			subMsg = (char*)malloc(sizeof(char) * (strlen(longStr) + 64));
			sprintf(subMsg, " - Value '%s' is not a valid long integer value\0", longStr);

			sts = MESSAGE_ERROR;
		}
		else
			*result = tmp;
	}
	else
		sts = MESSAGE_ERROR;
		
	if (sts != MESSAGE_SUCCESS)
		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Command line switch '%s' must be followed by a long integer value%s", argName, subMsg?subMsg:"");

	free(subMsg);

	return sts;
}

void MetaFrameAgent::CreateUseage(char ** useage)
{
	*useage = (char*)realloc(*useage, sizeof(char) * 6000);

	sprintf(*useage, "%s is the Scapa ThinClient Server Agent.\0", ME);
	
	sprintf(*useage, "%s\n\nA metagent process runs on the Scapa Server for each user in a Scapa ThinClient test. It mediates between the\0", *useage);
	sprintf(*useage, "%s\nScapa engine test user running on the Scapa Client, and an associated test script running on the Scapa Server.\0", *useage);
	
	sprintf(*useage, "%s\n\nCommand line arguments:\0", *useage);
	sprintf(*useage, "%s\n\n    -protocol ICA|RDP|TCP\tAccept connections on specific protocol only. Default all.\0", *useage);
	sprintf(*useage, "%s\n    -timeout N\t\tSessionIdleTimeout - Max time (ms) to sit idle (without connection) before terminating. Default 36000000.\0", *useage);
	sprintf(*useage, "%s\n    -tcpport N\t\tPort number on which to listen for Scapa TCP connections. Default 53135.\0", *useage);
	sprintf(*useage, "%s\n    -persist true|false\t\tRemain in connection-service loop if initial connection fails. Default true.\0", *useage);
	sprintf(*useage, "%s\n    -multitest true|false\t\tRemain in connection-service loop when (each) test ends. Default false.\0", *useage);
	sprintf(*useage, "%s\n    -logoff true|false\t\tLogoff Windows on disconnected termination. Default true.\0", *useage);
	sprintf(*useage, "%s\n    -flogoff true|false\tLogoff Windows on never-connected termination (use advisedly). Default false.\0", *useage);
	sprintf(*useage, "%s\n    -loglevel N\t\tLogging level (0=error, 1=warning, 2=info, 3=verbose, 4=debug). Default 1.\0", *useage);
	sprintf(*useage, "%s\n    -?\t\t\tShow this help.\0", *useage);

	sprintf(*useage, "%s\n\nArguments can be in any order.\0", *useage);
	sprintf(*useage, "%s\nArgument names are not case-sensitive.\0", *useage);
	sprintf(*useage, "%s\nArgument values containing spaces must be enclosed in quotes.\0", *useage);

	sprintf(*useage, "%s\n\n    Example Useage:\t\tmetagent.exe -persist true -timeout 600000 -loglevel 2 -tcpport 12345\0", *useage);

	sprintf(*useage, "%s\n\nNote: the above describes %s's current (flexible, extensible) command-line interface. For backwards\0", *useage, ME);
	sprintf(*useage, "%s\ncompatibility however its original (more rigid) interface is still supported, though the two cannot be mixed.\0", *useage);
	
	sprintf(*useage, "%s\n\n    Original Useage:\t\t%s\0", *useage, ORIGINAL_USEAGE);
}

int MetaFrameAgent::LoadGeneralisationData(char* callingMethod, char* genFiles)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	int sts = MESSAGE_SUCCESS;
	char *genFilesEnv = NULL;

	sprintf(methodDesc, "%s::LoadGeneralisationData\0", callingMethod);

	FileUtil::replaceEnvironmentVars((const char *)genFiles, &genFilesEnv);

	logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "GeneralisationFiles:[%s]", genFilesEnv);

	if (hGenLib)
	{
		if (groupPickerVal)
			delete[] groupPickerVal;

		groupPickerVal = NULL;

		if ((maxGenGroup = pfLoadGenFiles(genFilesEnv)) != -1)
		{
			groupPickerVal = new int[maxGenGroup];
			for(int i=0; i<maxGenGroup; i++)
				groupPickerVal[i] = -1;

			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Succeeded.");
		}
		else
		{
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Failed - No generalisation data found.");
			sts = MESSAGE_ERROR;
		}
	}

	free(genFilesEnv);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::CreateScriptPipe(char* callingMethod)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	SECURITY_ATTRIBUTES sa;
	char scriptPipeName[128];

	sprintf(methodDesc, "%s::CreateScriptPipe\0", callingMethod);
	
	sa.nLength = sizeof(sa);
	sa.bInheritHandle = TRUE;
	sa.lpSecurityDescriptor = NULL;
	
	sprintf(scriptPipeName, "\\\\.\\pipe\\%08x%08xCNTRL\0", GetCurrentProcessId(), GetCurrentThreadId());

	if((scriptChannel->handle = CreateNamedPipe(scriptPipeName, PIPE_ACCESS_DUPLEX | FILE_FLAG_OVERLAPPED, PIPE_WAIT, PIPE_UNLIMITED_INSTANCES, 0, 4096, NMPWAIT_USE_DEFAULT_WAIT, &sa)) != NULL)
	{
		if(SetEnvironmentVariable("hWATWrite", scriptPipeName))
		{
			logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Created named pipe - Name:[%s]", scriptPipeName);

			sts = MESSAGE_SUCCESS;
		}
		else
			logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed - System.SetEnvironmentVariable(\"hWATWrite\") failed.");
	}
	else
		logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed - System.CreateNamedPipe(%s) failed.", scriptPipeName);

	free(methodDesc);

	return sts;					
}

void MetaFrameAgent::DisconnectScriptPipe(char* callingMethod)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));

	sprintf(methodDesc, "%s::DisconnectScriptPipe\0", callingMethod);

	if (scriptPipeConnected)
	{
		scriptPipeConnected = FALSE;
		
		DisconnectNamedPipe(scriptChannel->handle);

		logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Disconnected named-pipe to script");
	}

	free(methodDesc);
}

void MetaFrameAgent::GetScriptForIndex(char* cmdList, char** cmd)
{
	int i = 0;
	char* start = cmdList;
	char* delimiter = NULL;

	while (i<=scriptCmdIndex && start && strlen(start))
	{
		delimiter = strstr(start, SCAPA_CMDLIST_DELIM);

		if (i++ == scriptCmdIndex)
		{
			int len = (int)(delimiter ? delimiter - start : strlen(start));

			*cmd = (char*)realloc(*cmd, sizeof(char) * (len + 1));

			memset(*cmd, 0, len + 1);
			memcpy(*cmd, start, sizeof(char) * len);
		}
		else
			start = delimiter ? delimiter + (sizeof(char) * strlen(SCAPA_CMDLIST_DELIM)) : NULL;
	}
}

void MetaFrameAgent::ResetScriptIterationData()
{
	InitialisePickers();
	InitialiseTimers();
}

void MetaFrameAgent::InitialisePickers(void)
{
	int i;

	for(i=0; i<maxGenGroup; i++)
		groupPickerVal[i] = -1;
	
	testSeqPickerValue = -1;
	taskSeqPickerValue = -1;
}

void MetaFrameAgent::InitialiseTimers(void)
{
	timers->Initialise();

	totalTaskWait = 0;
	totalRVTaskWait = 0;
}

int MetaFrameAgent::ParseScript(char* callingMethod, char *execute, char *script, char *initialize, char *finalize, char *recover, char** errMsg)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	
	int sts = MESSAGE_ERROR;

	char *envInitialise = NULL;
	char *envFinalise = NULL;
	char *envExecute = NULL;
	char *envScript = NULL;
	char *envRecover = NULL;
	char *tmpIni = NULL;

	sprintf(methodDesc, "%s::ParseScript\0", callingMethod);

	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Started");

	FileUtil::replaceEnvironmentVars((const char *)initialize, &envInitialise);
	FileUtil::replaceEnvironmentVars((const char *)finalize, &envFinalise);
	FileUtil::replaceEnvironmentVars((const char *)execute, &envExecute);
	FileUtil::replaceEnvironmentVars((const char *)script, &envScript);
	FileUtil::replaceEnvironmentVars((const char *)recover, &envRecover);

	if((tmpIni = (char *)realloc(initializeCommand, sizeof(char) * (strlen(envInitialise) + 3))) != NULL)
	{
		char *tmpFin = NULL;

		initializeCommand = tmpIni;

		if((tmpFin = (char *)realloc(finalizeCommand, sizeof(char) * (strlen(envFinalise) + 3))) != NULL)
		{
			char *tmpExe = NULL;

			finalizeCommand = tmpFin;

			if((tmpExe = (char *)realloc(executeCommand, sizeof(char) * (strlen(envExecute) + strlen(envScript) + 4))) != NULL)
			{
				char *tmpRec = NULL;

				executeCommand = tmpExe;

				if((tmpRec = (char*)realloc(recoveryCommand, sizeof(char) * (strlen(envRecover) + 3))) != NULL)
				{
					recoveryCommand = tmpRec;

					strcpy(initializeCommand, "");
					if (envInitialise && strlen(envInitialise))
						sprintf(initializeCommand, "%s\0", envInitialise);

					strcpy(finalizeCommand, "");
					if (envFinalise && strlen(envFinalise))
						sprintf(finalizeCommand, "%s\0", envFinalise);

					strcpy(executeCommand, "");
					if (envExecute && strlen(envExecute))
					{
						if (envScript && strlen(envScript))
						{
							sprintf(executeCommand, "%s %s\0", envExecute, envScript);
							scriptStates[0] = 0;
						}
						else
						{
							sprintf(executeCommand, "%s\0", envExecute);
							if (!InitialiseScriptStatesVector(methodDesc, executeCommand, errMsg))
							{

							}
						}
					}

					strcpy(recoveryCommand, "");
					if (envRecover && strlen(envRecover))
						sprintf(recoveryCommand, "%s\0", envRecover);

					logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Succeeded");

					sts = MESSAGE_SUCCESS;
				}
				else
					logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. Memory Allocation failure.");
			}
			else
				logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. Memory Allocation failure.");
		}
		else
			logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. Memory Allocation failure.");
	}
	else
		logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. Memory Allocation failure.");

	free(envInitialise);
	free(envFinalise);
	free(envExecute);
	free(envScript);
	free(envRecover);

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ProcessScriptSettings(char* callingMethod, char *script, char *initialize, char *finalize, char *recovery, char** errMsg)
{
	int sts = MESSAGE_SUCCESS;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));

	sprintf(methodDesc, "%s::ProcessScriptSettings\0", callingMethod);

	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Process Execute Command:[%s]", present(script));
	ProcessScriptComponent(script, &executeCommand);
	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Processed Execute Command:[%s]", present(executeCommand));

	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Process Initialisation Command:[%s]", present(initialize));
	ProcessScriptComponent(initialize, &initializeCommand);
	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Processed Initialisation Command:[%s]", present(initializeCommand));
	
	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Process Finalisation Command:[%s]", present(finalize));
	ProcessScriptComponent(finalize, &finalizeCommand);
	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Processed Finalisation Command:[%s]", present(finalizeCommand));

	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Process Recovery Command:[%s]", present(recovery));
	ProcessScriptComponent(recovery, &recoveryCommand);
	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Processed Recovery Command:[%s]", present(recoveryCommand));

	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "InitialiseScriptStatesVector:[%s]", present(executeCommand));
	sts = InitialiseScriptStatesVector(methodDesc, executeCommand, errMsg) ? sts : MESSAGE_ERROR;

	free(methodDesc);

	return sts;
}

void MetaFrameAgent::ProcessScriptComponent(char *component, char **componentOut)
{
	BOOL done = FALSE;

	if (component)
		if (strlen(component))
			if (strcmp(component, "\"\""))
			{
				FileUtil::replaceEnvironmentVars(component, componentOut);
				done = TRUE;
			}
	
	if (!done)
	{
		*componentOut = (char *)realloc(*componentOut, sizeof(char));
		memset(*componentOut, 0, 1);
	}
}

int MetaFrameAgent::BuildScript(char* callingMethod, char **pExecute, char **pScript,  char **pInit)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	int sts = MESSAGE_ERROR;
	char *root;

	sprintf(methodDesc, "%s::BuildScript\0", callingMethod);

	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Started");

	if((GetStringValueFromReg(methodDesc, "SOFTWARE\\scapa Express\\com.scapatech.generic.thinclient\\Script Importer\\Server", "RootDir", &root)) == MESSAGE_SUCCESS)
	{
		char *configname;
		if ((configname = (char *)malloc(strlen(root) + strlen("\\applications\\com.scapatech.generic.ThinClient\\server\\bin\\config.exe _ SetScript") + 1)) != NULL)
		{
			PROCESS_INFORMATION pi;
			STARTUPINFO si;

			sprintf(configname, "%s\\applications\\com.scapatech.generic.ThinClient\\server\\bin\\config.exe _ SetScript\0", root);
	
			memset(&si, 0, sizeof(si));
			si.cb = sizeof(STARTUPINFO);
			
			if(CreateProcess(NULL, configname, NULL, NULL, TRUE, CREATE_DEFAULT_ERROR_MODE, NULL, NULL, &si, &pi)) 
			{
				DWORD exitCode;

				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Waiting for process (\"%s\") to end...", configname);

				WaitForSingleObject(pi.hThread, INFINITE);

				WaitForSingleObject(pi.hProcess, INFINITE);
				
				GetExitCodeProcess(pi.hProcess, &exitCode);

				if(exitCode == 0)
				{
					char *exename;
					if((GetStringValueFromReg(methodDesc, "SOFTWARE\\scapa Express\\com.scapatech.generic.ThinClient\\Script Importer\\Server", "ToolExePath", &exename)) == MESSAGE_SUCCESS)
					{
						char *initname;
						if((GetStringValueFromReg(methodDesc, "SOFTWARE\\scapa Express\\com.scapatech.generic.ThinClient\\Script Importer\\Server", "Initialize Path", &initname)) == MESSAGE_SUCCESS)
						{
							char *scriptname;
							if((GetStringValueFromReg(methodDesc, "SOFTWARE\\scapa Express\\com.scapatech.generic.ThinClient\\Script Importer\\Server", "Script Name", &scriptname)) == MESSAGE_SUCCESS)
							{
								*pExecute = (char *)malloc(strlen(exename) + 1);
								*pScript = (char *)malloc(strlen(scriptname) + 1);
								*pInit = (char *)malloc(strlen(initname) + 1);

								sprintf(*pExecute, "%s\0", exename);
								sprintf(*pScript, "%s\0", scriptname);
								sprintf(*pInit, "%s\0", initname);

								free(scriptname);

								sts = MESSAGE_SUCCESS;

								logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Succeeded");
							}
							else
								logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Failed. GetStringValueFromReg(\"Script Name\") failed.");

							free(initname);
						}
						else
							logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Failed. GetStringValueFromReg(\"Initialize Path\") failed.");

						free(exename);
					}
					else
						logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Failed. GetStringValueFromReg(\"ToolExePath\") failed.");
				}
				else
					logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Failed. Process: \"%s\" failed with exit code: %d.", configname, exitCode);

				free(configname);
			}
			else
				logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. CreateProcess(\"%s\") failed.", configname);
		}
		else
			logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. Memory Allocation failure.");

		free(root);
	}
	else
		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Failed. GetStringValueFromReg(\"RootDir\") failed.");

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::GetStringValueFromReg(char* callingMethod, char *path, char *name, char **pvalue)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	int sts = MESSAGE_ERROR;
    HKEY hAccessKey = NULL;

	sprintf(methodDesc, "%s::GetStringValueFromReg\0", callingMethod);

    if(RegOpenKeyEx(HKEY_LOCAL_MACHINE, path, 0, KEY_READ, &hAccessKey) == ERROR_SUCCESS)
	{
		DWORD dwType;
		DWORD dwSize;

		if (RegQueryValueEx(hAccessKey, name, NULL, &dwType, NULL,	&dwSize) == ERROR_SUCCESS)
		{
			*pvalue = (char *)malloc(dwSize);

			if (RegQueryValueEx(hAccessKey, name, NULL, &dwType, (unsigned char *)*pvalue,	&dwSize) == ERROR_SUCCESS)
				sts = MESSAGE_SUCCESS;
			else
				logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. RegQueryValueEx(\"%s\") failed.", name);
		}
		else
			logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. RegQueryValueEx(\"%s\") failed.", name);

		if (RegCloseKey(hAccessKey) != ERROR_SUCCESS)
		{
			sts = MESSAGE_ERROR;
			logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. RegCloseKey(\"%s\") failed.", path);
		}
	}
	else
		logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. RegOpenKeyEx(\"%s\") failed.", path);

	free(methodDesc);

	return sts;
}

void MetaFrameAgent::KillProcessTree(char* methodDesc, DWORD rootPid)
{
	char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 48));
	HANDLE processHandle = NULL;

	sprintf(myMethodDesc, "%s::KillProcessTree(rootPid:%d)\0", methodDesc, rootPid);

	if ((processHandle = OpenProcess(PROCESS_ALL_ACCESS, TRUE, rootPid)))
	{
		const int maxCondemned = 64;
		DWORD condemned[maxCondemned];
		int condemnedCount = 1;
		int i = 0;
		HANDLE hProcessSnap = NULL;

		for (i=0; i<maxCondemned; i++)
			condemned[i] = i==0?rootPid:0;

		if ((hProcessSnap = CreateToolhelp32Snapshot(TH32CS_SNAPPROCESS, 0)) != INVALID_HANDLE_VALUE)
		{
			PROCESSENTRY32 pe32;
			
			pe32.dwSize = sizeof(PROCESSENTRY32);

			if (Process32First(hProcessSnap, &pe32))
			{
				do
				{
					for (i=0; i<maxCondemned; i++)
					{
						if (condemned[i] != 0)
						{
							if (pe32.th32ParentProcessID == condemned[i])
							{
								int j= 0;
								BOOL alreadyIn = FALSE;

								for (j=0; j<condemnedCount && !alreadyIn; j++)
									alreadyIn = pe32.th32ProcessID == condemned[j];

								if (!alreadyIn)
									condemned[condemnedCount++] = pe32.th32ProcessID;
							}
						}
						else
							break;
					}

				}
				while(Process32Next(hProcessSnap, &pe32));
			}
			else
				logger->Log(NULL, LOG_ERROR, GetLastError(), myMethodDesc, logData, "System.Process32First() failed");
		}
		else
			logger->Log(NULL, LOG_ERROR, GetLastError(), myMethodDesc, logData, "System.CreateToolhelp32Snapshot() failed");

		CloseHandle(hProcessSnap);

		for (i=0; i<condemnedCount; i++)
		{
			if (condemned[i])
			{
				HANDLE hP = OpenProcess(PROCESS_ALL_ACCESS, TRUE, condemned[i]);

				if (hP)
				{
					if (TerminateProcess(hP, PROCESS_TERMINATE))
						logger->Log(NULL, LOG_INFO, 0, myMethodDesc, logData, "Successfully terminated %s process (id:%lu).", i==0?"root":"descendent", condemned[i]);
					else
						logger->Log(NULL, LOG_WARNING, GetLastError(), myMethodDesc, logData, "Failed to terminate %s process (id:%lu). It may have already been terminated.", i==0?"root":"descendent", condemned[i]);
				}
				else
					logger->Log(NULL, LOG_INFO, GetLastError(), myMethodDesc, logData, "Failed to terminate %s process (id:%lu). It is not running (or not accessible). System call - System.OpenProcess(%lu) failed.", i==0?"root":"descendent", condemned[i], condemned[i]);

				//if (condemned[i] == realScriptProcessID)		// If we do happen to kill the 'real' script process while killing child processes of the launch command process (which we should really)...
				//	realScriptProcessID = 0;						//...then just keep track of the fact, so we can avoid trying to do it again later.

				CloseHandle(hP);
			}
			else
				break;
		}
	}
	else
		logger->Log(NULL, LOG_INFO, GetLastError(), myMethodDesc, logData, "Failed to terminate root process (id:%lu) is not running (or not accessible). System call - System.OpenProcess(%lu) failed", rootPid, rootPid);

	CloseHandle(processHandle);

	free(myMethodDesc);
}


int MetaFrameAgent::WindowsLogoff(char* callingMethod)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	int sts = MESSAGE_ERROR;

	sprintf(methodDesc, "%s::WindowsLogoff\0", callingMethod);

	detectTestStop = FALSE;

	if (NEVER_KILL_WINDOWS)
	{
		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "NEVER_KILL_WINDOWS flag is set. Windows logoff abandoned.");
	}
	else
	{
		if (ExitWindowsEx(EWX_LOGOFF | EWX_FORCE, NULL) != 0)
		{
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Windows logoff initiated.");
			
			sts = MESSAGE_SUCCESS;
		}
		else
			logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. Windows logoff failed. ExitWindowsEx() failed.");
	}

	free(methodDesc);

	return sts;
}
