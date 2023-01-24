#include "replayer.hpp"
//#include "ThinLaunch.h"
//#include "ThinLaunch_i.c"

static DWORD WINAPI LaunchSessionThreadProc(LPVOID lpParameter);
static DWORD WINAPI MonitorSessionThreadProc(LPVOID lpParameter);

static HANDLE hShare = NULL;
static int *pShare = NULL;
static char shmemName[128];

//static IUnknown *pUnk = NULL;
//static IThinLaunch *pLaunch = NULL;

BOOL COMInitialised = FALSE;
BOOL shmemInitialised = FALSE;

static CRITICAL_SECTION connectToClientCS;

int GetRDPVersion(char *methodDesc, SE_HANDLE *handle, Logger* logger, LoggerUser* logData);

int Replayer::StartSession(char *callingMethod, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	char* methodDesc = callingMethod;
	char* debugMethodDesc = NULL;
	LONGLONG timeSessionStart = Message::ClockMillis();

	resolvedConnectionFile = (char*)realloc(resolvedConnectionFile, sizeof(char));
	memset(resolvedConnectionFile, 0, 1);
	deleteResolvedConnectionFile = FALSE;

	if (logData->logLevel > LOG_VERBOSE)
	{
		debugMethodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
		sprintf(debugMethodDesc, "%s::StartSession\0", callingMethod);
		methodDesc = debugMethodDesc;
	}

	if (SessionClientPreLaunch(methodDesc, handle))
	{
		if (ValidateConnectionFile(methodDesc, handle))
		{
			int sleep = 0;

			if (SessionClientLaunch(methodDesc, handle, &sleep))
			{
				LONGLONG ts = Message::ClockMillis();
				int sessionConnectSleep = 0;

				if (timeSessionStartUp > 1)
					Timer(methodDesc, handle, "SessionLogin", "Time taken to launch SessionClient", (int)(ts - timeSessionStart), sleep);

				SendExtraKeyStrokes(methodDesc, handle, &sleep);
				
				ts = Message::ClockMillis();

				hSessionClientWindowHandle = hWnd;

				if ((sts = SessionConnect(methodDesc, handle, headless ? NULL : startupKey)) == REPLAYER_SUCCESS)
				{
					setStppdbTimer(handle, "Username", logData->username, TRUE);
					setStppdbTimer(handle, "ScapaServer", logData->metagentHost, TRUE);

					if (timeSessionStartUp > 1)
						Timer(methodDesc, handle, "SessionConnect", "Time taken to connect to Scapa Server", (int)(Message::ClockMillis() - ts), 0);

					if ((sts = SetServerLogging(methodDesc, handle)) == REPLAYER_SUCCESS)
					{
						ts = Message::ClockMillis();

						if ((reconnectCount == 0 || sessionType == SESSIONTYPE_TCP) && (postAppProgDelay > 0 || isValid(serverStartupProgram)))
						{
							if ((sts = SetInitialProg(methodDesc, isValid(serverStartupProgram) ? serverStartupProgram : "", connectionType, postAppProgDelay, handle)) == REPLAYER_SUCCESS)
							{
								if (timeSessionStartUp > 1)
								{
									int timerValue = (int)(Message::ClockMillis() - ts);
									char *timerDesc = NULL;
									int timerSleep = postAppProgDelay >= 0 ? postAppProgDelay : 0;

									sleep += timerSleep;
									
									if (isValid(serverStartupProgram) && connectionType == 0)
									{
										timerDesc = (char*)malloc(sizeof(char) * (strlen(serverStartupProgram) + 128));

										if (postAppProgDelay < 0)
											sprintf(timerDesc, "Time taken to run initial program (Application: '%s'), to completion.\0", serverStartupProgram);
										else if (postAppProgDelay == 0)
											sprintf(timerDesc, "Time taken to launch initial program (Application: '%s')\0", serverStartupProgram);
										else if (postAppProgDelay > 0)
											sprintf(timerDesc, "Time taken to launch initial program (Application: '%s'), and then sleep for Post-Connection Delay: %d ms\0", serverStartupProgram, postAppProgDelay);
									}
									else if (postAppProgDelay > 0)
									{
										timerDesc = (char*)malloc(sizeof(char) * 64);

										sprintf(timerDesc, "Time taken to sleep for Post-Connection Delay: %d ms\0", postAppProgDelay);
									}

									if (timerDesc != NULL)
										Timer(methodDesc, handle, "InitProgram", timerDesc, timerValue, timerSleep);

									free(timerDesc);
								}
							}
						}

						if (sts == REPLAYER_SUCCESS)
						{
							if ((sts = ValidateSession(methodDesc, handle)) == REPLAYER_SUCCESS)
							{
								if (timeSessionStartUp)
								{
									char timerDesc[48];
									sprintf(timerDesc, "Total time taken to establish %sSession\0", (doSessionValidation() ? "valid " : ""));
									Timer(methodDesc, handle, "SessionStartUp", timerDesc, (int)(Message::ClockMillis() - timeSessionStart), sleep);
								}

								if ((sts = SetScript(methodDesc, handle)) == REPLAYER_SUCCESS)
								{
									if (reconnectCount == 0 || sessionType == SESSIONTYPE_TCP)
										sts = SessionInitialise(methodDesc, handle);

									if (sts == REPLAYER_SUCCESS)
										sts = SessionInitialised(methodDesc, handle);
								}
							}
						}
					}
				}
			}
		}
	}

	if (deleteResolvedConnectionFile && logData->logLevel < LOG_INFO && isValid(resolvedConnectionFile))
		if (DeleteFile(resolvedConnectionFile) == 0)
			logger->Log(handle, LOG_WARNING, GetLastError(), methodDesc, logData, "Failed to delete temp connection file:[%s]", resolvedConnectionFile);

	if (sts != REPLAYER_SUCCESS)
		AbandonSession(methodDesc, handle, "Session startup failed", REPLAYER_WARNING);

	free(debugMethodDesc);

	return sts;
}

DWORD WINAPI RunTCPChannelProc(LPVOID lpParameter)
{
	return ((Replayer*)lpParameter)->TCPChannel();
}

BOOL Replayer::SessionClientLaunch(char *callingMethod, SE_HANDLE *handle, int* sleep)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	BOOL sts = FALSE;
	BOOL manualClient = FALSE;
	BOOL clientLaunched = FALSE;
	BOOL clientConnected = FALSE;
	char* timeoutDesc = NULL;
	DWORD startTime = GetTickCount();
	BOOL inExclusionZone = FALSE;

	//named_mutex sessionClientLaunchMutex{ open_or_create, GLOBAL_SESSIONCLIENTLAUNCH_MUTEX_NAME };	// For inter-process exclusion (turned-off for now).

	sprintf(methodDesc, "%s::SessionClientLaunch\0", callingMethod);

	if (preConnectionDelay > 0)
	{
		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Pause for %s:[%d ms]", SESSION_CLIENT_PRELAUNCH_DELAY_DESC, preConnectionDelay);
		Sleep(preConnectionDelay);
		*sleep += preConnectionDelay;
	}

	InitialiseStartupData(methodDesc, handle);

	manualClient = AnalyzeSessionClientLaunchCommand(methodDesc, handle);

	if (manualClient && (thickClient || CreateNamedPipes(methodDesc, handle)))
	{
		Logger::logTimeout(sessionClientStartupTimeout, SESSION_CLIENT_STARTUP_TIMEOUT_DESC, &timeoutDesc);
		logger->Log(handle, sessionClientStartupTimeout>0 ? LOG_INFO : LOG_WARNING, 0, methodDesc, logData, "Launch %s - %s", SESSION_CLIENT_DESC, timeoutDesc);

		if (clientLaunchSynchMode > CLIENT_LAUNCH_SYNCH_NONE)
		{
			logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Entering ClientLaunch exclusion zone...");
			EnterCriticalSection(&connectToClientCS);	// In-Process Exclusion
			//sessionClientLaunchMutex.lock();			// Inter-Process Exclusion
			inExclusionZone = TRUE;
		}

		if (sessionType != SESSIONTYPE_TCP)
		{
			if (thickClient)
				clientLaunched = TRUE;
			else if (clientLaunchSynchMode <= CLIENT_LAUNCH_SYNCH_MIN)	// Login Storm
			{
				clientLaunched = RegisterGlobalClient(methodDesc, handle, logger, logData, shmemName, controlRqPipeName);

				if (inExclusionZone)
				{
					//sessionClientLaunchMutex.unlock();
					LeaveCriticalSection(&connectToClientCS);
					logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Exited ClientLaunch exclusion zone.");
					inExclusionZone = FALSE;
				}
			}
			else
				clientLaunched = SetPipeName(methodDesc, handle, logger, logData, shmemName, controlRqPipeName, clientLaunchSynchMode == CLIENT_LAUNCH_SYNCH_LAUNCH);

			if (clientLaunched)
			{
				clientLaunched = LaunchManualSession(methodDesc, handle, &sessionClientPID);

				if (clientLaunchSynchMode == CLIENT_LAUNCH_SYNCH_LAUNCH)	// VC Driver is guaranteed to pick up client pipe-name from its environment.  
				{
					SetPipeName(methodDesc, handle, logger, logData, NULL, NULL, TRUE);

					if (inExclusionZone)
					{
						//sessionClientLaunchMutex.unlock();
						LeaveCriticalSection(&connectToClientCS);
						logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Exited ClientLaunch exclusion zone.");
						inExclusionZone = FALSE;
					}
				}
			}
		}

		if (thickClient)
		{	//
			// In thickclient mode we connect directly to metagent, completely bypassing
			// any need for a vcd at all. TCPChannel is never needed or started.
			//

			if (sessionType == SESSIONTYPE_TCP)
			{
				size_t len = strlen(logData->address);
				tcpHost = (char*)realloc(tcpHost, len + 1);
				memcpy(tcpHost, logData->address, len);
				memset(tcpHost + len, 0, 1);
				
				tcpPort = metagentPort;

				if ((clientConnected = ConnectToMetagent(methodDesc, handle, logger, logData, (SOCKET*)&writeChannel->handle, tcpPort, tcpHost)))
					readChannel->handle = writeChannel->handle;	// There is really only one pipe now, its just that a lot of source code still refers to two different pipes
			}
			else
			{
				tcpHost = (char*)realloc(tcpHost, sizeof(char) * 10);
				sprintf(tcpHost, "127.0.0.1\0");

				if ((tcpPort = NetstatForLocalMetagentPort(methodDesc, handle, logger, logData)))
					if ((clientConnected = ConnectToMetagent(methodDesc, handle, logger, logData, (SOCKET*)&writeChannel->handle, tcpPort, tcpHost)))
						readChannel->handle = writeChannel->handle;	// There is really only one pipe now, its just that a lot of source code still refers to two different pipes
			}
		}
		else
		{
			if (clientLaunched)
			{
				char* protDesc = getProtTypeAsString(protocol);

				logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "%s process launched successfully after %lu ms - Await connection from its %s%svirtual channel driver - %s", SESSION_CLIENT_DESC, GetTickCount() - startTime, protDesc, isValid(protDesc)?" ":"", timeoutDesc);

				if (protocol == PROTOCOL_TCP)
				{
					if (localScript)
					{
						tcpHost = (char*)realloc(tcpHost, sizeof(char) * 10);
						sprintf(tcpHost, "127.0.0.1\0");

						clientConnected = (tcpPort = NetstatForLocalMetagentPort(methodDesc, handle, logger, logData)) > 0;
					}
					else
					{
						tcpPort = metagentPort;
						clientConnected = NetstatForMetagentHost(methodDesc, handle, logger, logData, &tcpHost);
					}
					
					if (clientConnected)
					{
						DWORD tid = 0;

						if(!(clientConnected = (tcpChannel_Thread = CreateThread(NULL, 0, &RunTCPChannelProc, this, 0, &tid)) != NULL))
							logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to create TCP virtual channel driver's primary thread. System call CreateThread() failed.");
					}
				}
				else
					clientConnected = TRUE;

				if (clientConnected)
					clientConnected = ConnectSessionClient(methodDesc, handle);
			}

			if (!thickClient && sessionType != SESSIONTYPE_TCP)
			{
				if (clientLaunchSynchMode <= CLIENT_LAUNCH_SYNCH_MIN)
				{
					if (!clientConnected)
						RemoveGlobalClient(methodDesc, handle, logger, logData, shmemName, controlRqPipeName);
				}
				else
					SetPipeName(methodDesc, handle, logger, logData, NULL, NULL, clientLaunchSynchMode == CLIENT_LAUNCH_SYNCH_LAUNCH);
			}
		}

		if (inExclusionZone)
		{
			//sessionClientLaunchMutex.unlock();
			LeaveCriticalSection(&connectToClientCS);
			logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Exited ClientLaunch exclusion zone.");
			inExclusionZone = FALSE;
		}
	}
	
	if (clientConnected)
		sts = FindSessionClientWindow(methodDesc, handle);

	if (sts)
		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Success - %s launched successfully (with Scapa %s %s initialised) after %lu ms", SESSION_CLIENT_DESC, getProtTypeAsString(protocol), localScript?"local connection":"virtual channel driver", GetTickCount() - startTime);
	else
		logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Failure - %s launch failed after %lu ms - %s failure", SESSION_CLIENT_DESC, GetTickCount() - startTime, sessionType == SESSIONTYPE_TCP ? "Scapa-Server connection" : (clientConnected?"Session-Client window identification":(clientLaunched?"Scapa virtual-channel driver":"Session-Client launch/command")));

	free(timeoutDesc);
	free(methodDesc);

	return sts;
}

/**
 * Periodically times-out waiting for a response from metagent and attempts to deal with 
 * unexpected dialogs by sending a user-defined keystroke to the session client window
 */
int Replayer::SessionConnect(char *callingMethod, SE_HANDLE *handle, WORD key)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int sts = REPLAYER_ERROR;
	DWORD attempt = 0;
	DWORD attempts = 1 + (serverConnectMaxRetries > 0 ? serverConnectMaxRetries : 0);
	char* attemptDesc = NULL;
	char* timeoutDesc = NULL;
	DWORD startTime = GetTickCount();

	serverConnected = FALSE;
	sessionAbandoned = FALSE;

	sprintf(methodDesc, "%s::SessionConnect\0", callingMethod);

	Logger::logTimeout(sessionConnectTimeout, SESSION_CONNECT_TIMEOUT_DESC, &timeoutDesc);

	attemptDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 64));
	sprintf(attemptDesc, "%s\0", methodDesc);

	for(attempt=0; (serverConnectMaxRetries<0 || attempt<attempts) && !serverConnected && !sessionAbandoned; attempt++)
	{
		if (attempt > 0)
		{
			if (serverConnectMaxRetries > 0)
				sprintf(attemptDesc, "%s(retry %d of %d)\0", methodDesc, attempt, serverConnectMaxRetries);
			else
				sprintf(attemptDesc, "%s(retry %d of INFINITE)\0", methodDesc, attempt);
		}

		logger->Log(handle, sessionConnectTimeout>0&&(attempt==0||serverConnectMaxRetries>0)?LOG_INFO:LOG_WARNING, 0, attemptDesc, logData, "Await connection from Scapa server agent%s - %s", logData->logLevel>LOG_INFO?" (metagent)":"", timeoutDesc);

		if ((sts = AwaitMessage(attemptDesc, METAFRAME_AGENT_RQ_BEGIN, handle)) != REPLAYER_SUCCESS)
		{
			if (!sessionAbandoned)
			{
				if (isValid(retryKeystrokes) && _stricmp(retryKeystrokes, RETRY_KEY_NONE))
				{
					if (serverConnectMaxRetries<0 || (attempt+1)<attempts) // No point sending the retry keystrokes if its the last attempt
					{
						SendRetryKeyStrokes(attemptDesc, handle);
					}
					else
						logger->Log(handle, LOG_DEBUG, 0, attemptDesc, logData, "Not sending Retry-Keystrokes to clear session dialogs - No more attempts");
				}
				else
					logger->Log(handle, LOG_DEBUG, 0, attemptDesc, logData, "Not sending Retry-Keystrokes to clear session dialogs - No Retry-Keystrokes are specified");
			}
		}
		else
			serverConnected = !sessionAbandoned;
	}

	if (serverConnected)
	{
		char connectionDesc[32];

		if (reconnectCount>0)
			sprintf(connectionDesc, "Session reconnect %d\0", reconnectCount);
		else
			sprintf(connectionDesc, "New session login\0");

		logger->Log(handle, LOG_INFO, 0, attemptDesc, logData, "Success - %sonnected to Scapa server agent%s after %lu ms - %s", reconnectCount>0?"Rec":"C", logData->logLevel>LOG_INFO?" (metagent)":"", GetTickCount() - startTime, connectionDesc);
	}
	else
	{
		DWORD elapsed = GetTickCount() - startTime;

		if (sessionAbandoned)
		{
			logger->Log(handle, LOG_ERROR, 0, attemptDesc, logData, "Failure - Failed to connect to Scapa server agent%s after %lu ms", logData->logLevel>LOG_INFO?" (metagent)":"", elapsed);
		}
		else
		{
			char reason[96];

			if (serverConnectMaxRetries != 0)
			{
				timeoutDesc = (char*)realloc(timeoutDesc, sizeof(char) * (strlen(timeoutDesc) + 48	));

				if (serverConnectMaxRetries > 0)
					sprintf(timeoutDesc + (sizeof(char) * strlen(timeoutDesc)), " X %d attempts\0", serverConnectMaxRetries + 1);
				else if (serverConnectMaxRetries < 0)
					sprintf(timeoutDesc + (sizeof(char) * strlen(timeoutDesc)), " X INFINITE attempts\0"); // This should, of course, never happen
			}

			logger->Log(handle, LOG_ERROR, 0, attemptDesc, logData, "Failure - Failed to connect to Scapa server agent%s after %lu ms - %s", logData->logLevel>LOG_INFO?" (metagent)":"", elapsed, timeoutDesc);

			sprintf(reason, "Failed to connect to Scapa server agent after %lu ms\0", elapsed);

			AbandonSession(methodDesc, handle, reason, REPLAYER_ERROR);
		}
	}

	free(attemptDesc);
	free(timeoutDesc);
	free(methodDesc);
	
	return sts;
}

BOOL Replayer::ShPwd(char* methodDesc, SE_HANDLE *handle, BOOL hide)
{
	BOOL success = FALSE;
	unsigned int len = strlen(password);
	unsigned int cap = len;
	char* tmp = (char*)malloc(len + 1);
	int errId = 0;
	int errMsgLen = 0;

	memcpy(tmp, password, len);
	memset(tmp + len, 0, 1);

	if (hide)
	{
		if (ShCap(len, &cap, &errId, &errMsgLen) == 0)
		{
			password = (char*)realloc(password, cap);
			ShInIntrnl(5, tmp, password, &cap, &errId, &errMsgLen);
		}
	}
	else
		ShOutIntrnl(5, tmp, password, &cap, &errId, &errMsgLen);

	if (success = (errId == 0))
	{
		// logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "%scrypted '%s' as '%s'", hide?"En":"De", tmp, password);
	}
	else
	{
		if (errMsgLen > 0)
		{
			unsigned int errMsgCap = errMsgLen + 1;
			char* msg = (char*)malloc(errMsgCap);

			GetErrorMessage(errId, msg, &errMsgCap);

			logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Unexpected internal %scryption failure - %s.", hide ? "En" : "De", msg);

			free(msg);
		}
		else
			logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Unexpected internal %scryption failure.", hide ? "En" : "De");
	}

	free(tmp);

	return success;
}

BOOL Replayer::SessionClientPreLaunch(char* callingMethod, SE_HANDLE *handle)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	BOOL preconnected = TRUE;
	DWORD startTime = GetTickCount();

	sprintf(methodDesc, "%s::SessionClientPreLaunch\0", callingMethod);

	if (isValid(preConnectionCommand))
	{
		char* envResolved = NULL;
		char* commandLine = NULL;
		BOOL isScapaXenTool = FALSE;
		BOOL hiddenPwd = FALSE;

		FileUtil::replaceEnvironmentVars((const char *)preConnectionCommand, &envResolved);

		isScapaXenTool = (strstr(envResolved, " com.scapatech.utils.xentool.ScapaXenTool ") != NULL);

		if (isScapaXenTool)	// ScapaXenTool expects an internally encrypted password
			if (!(hiddenPwd = ShPwd(methodDesc, handle, TRUE)))
				preconnected = FALSE;

		if (preconnected && ResolveTokens(methodDesc, handle, envResolved, &commandLine, TRUE, FALSE, FALSE))
		{
			char* cmdLog = NULL;
			char* cmdDesc = (char*)malloc(sizeof(char) * (strlen(SESSION_CLIENT_PRELAUNCH_CMD_DESC) + 24));
			char* errorMsg = NULL;
			char* timeoutDesc = NULL;
			DWORD exitCode = 0;
			
			Logger::logTimeout(preConnectionTimeout, SESSION_CLIENT_PRELAUNCH_CMD_TIMEOUT_DESC, &timeoutDesc);

			sprintf(cmdDesc, "%s%s\0", SESSION_CLIENT_PRELAUNCH_CMD_DESC, isScapaXenTool?" (ScapaXenTool)":"");

			ResolveTokens(methodDesc, handle, envResolved, &cmdLog, TRUE, FALSE, TRUE);	// Create version of cmd with any <PWD> value hidden (for logging). 

			logger->Log(handle, preConnectionTimeout>0?LOG_INFO:LOG_WARNING, 0, methodDesc, logData, "Run %s:[%s] - %s", cmdDesc, cmdLog, timeoutDesc);

			CmdUtil::RunWaitKillCommand(handle, logger, logData, methodDesc, commandLine, cmdLog, cmdDesc, TRUE, preConnectionTimeout, SESSION_CLIENT_PRELAUNCH_CMD_TIMEOUT_DESC, &errorMsg, &exitCode);

			if (errorMsg)
				preconnected = FALSE;
			else if (isScapaXenTool)
				if (stristr(preConnectionCommand, "<ConnectionFile>") || stristr(preConnectionCommand, "<Connection File>") || stristr(preConnectionCommand, "<CF>"))
					if (exitCode != 0)
					{
						logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "ScapaXenTool failed with exit code:[%lu] - No ICA connection file retrieved", exitCode);
						preconnected = FALSE;
					}

			free(cmdLog);
			free(errorMsg);
			free(cmdDesc);
			free(timeoutDesc);
		}
		else
			preconnected = FALSE;

		if (hiddenPwd)
			ShPwd(methodDesc, handle, FALSE); // Reset password back the way it was

		free(envResolved);
		free(commandLine);

		logger->Log(handle, preconnected ? LOG_INFO : LOG_ERROR, 0, methodDesc, logData, "%s after %lu ms", preconnected ? "Succeeded" : "Failed", GetTickCount() - startTime);
	}
	else
		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Succeeded after %lu ms (no %s specified)", GetTickCount() - startTime, SESSION_CLIENT_PRELAUNCH_CMD_DESC);

	free(methodDesc);

	return preconnected;
}

BOOL Replayer::ValidateConnectionFile(char* callingMethod, SE_HANDLE *handle)
{
	BOOLEAN valid = TRUE;

	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));

	sprintf(methodDesc, "%s::ValidateConnectionFile\0", callingMethod);

	if (isValid(connectionFileValidator))
	{
		valid = FALSE;

		if (isValid(resolvedConnectionFile) || isValid(connectionFile))
		{
			char* content = NULL;

			if (GetContentFromPathOrContent(methodDesc, handle, isValid(resolvedConnectionFile) ? resolvedConnectionFile : connectionFile, "Connection File", &content))
			{
				if (isValid(content))
				{
					if (strstr(content, connectionFileValidator) != NULL)
					{
						logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Found Connection File Validator:'%s' in Connection File - Connection File is Valid", connectionFileValidator);
						valid = TRUE;
					}
					else
						logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Connection File does not contain specified Connection File Validator:'%s'", connectionFileValidator);
				}
				else
					logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Connection File content is %s", isValid(content) ? "empty" : "null");
			}

			free(content);
		}
		else
			logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "No Connection File value found (specified or generated)");
	}
	else
		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "No Connection File Validator specified (no validation performed)");

	free(methodDesc);

	return valid;
}

BOOL Replayer::AnalyzeSessionClientLaunchCommand(char* callingMethod, SE_HANDLE *handle)
{
	char* methodDesc = callingMethod;
	char* stMethodDesc = NULL;
	BOOL isManualClient = FALSE;

	if (logData->logLevel > LOG_VERBOSE)
	{
		stMethodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 48));
		sprintf(stMethodDesc, "%s::AnalyzeSessionClientLaunchCommand\0", callingMethod);
		methodDesc = stMethodDesc;
	}

	if (thickClient && sessionType == SESSIONTYPE_FAT)
	{
		// Installed version of metagent
		char tmp [] = "\"%SCAPA_INST%applications\\com.scapatech.generic.thinclient\\server\\bin\\metagent.exe\" -protocol TCP -timeout <SessionTimeout> -port 0";

		// Development version of metagent
		//char tmp[] = "\"%SCAPA_DEV%\\com.scapatech.hyades.core\\applications\\com.scapatech.generic.thinclient\\server\\bin\\metagent.exe\" -protocol TCP -timeout <SessionTimeout> -port 0";

		if (logger->RealloChar(methodDesc, handle, logData, &sessionClientLaunchCommand, (int)strlen(tmp) + 1))
			sprintf(sessionClientLaunchCommand, "%s\0", tmp);
	}

	if(isValid(sessionClientLaunchCommand))
	{
		char* envResolved = NULL;
		char *commandLine = NULL;

		FileUtil::replaceEnvironmentVars((const char *)sessionClientLaunchCommand, &envResolved);

		if (ResolveTokens(methodDesc, handle, envResolved, &commandLine, FALSE, TRUE, TRUE))
		{
			if (sessionType == SESSIONTYPE_STM || sessionType == SESSIONTYPE_FAT)
			{
				if (stristr(commandLine, "metagent") != NULL)
				{
					logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "%s content includes 'metagent', confirming %s mode", SESSION_CLIENT_LAUNCH_CMD_DESC, sessionType == SESSIONTYPE_STM ? "Self-Test" : "ThickClient");

					localScript = TRUE;
					protocol = PROTOCOL_TCP;
					headless = TRUE;
				}
				else
					logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "%s content does not include 'metagent' - %s mode is not confirmed - Mode is ambiguous", SESSION_CLIENT_LAUNCH_CMD_DESC, sessionType == SESSIONTYPE_STM ? "Self-Test" : "ThickClient");
			}
			else if (stristr(commandLine, "wswc") || stristr(commandLine, "vmware-view")) // Test for VMWare View Client App
			{
				char * tmp;
				int count = 0;
				char buf[1024];
				char wswcDesc[] = "VMWare-View-Client";
				
				sprintf(buf, "\0");

				logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "%s is %s (Found string 'wswc' or 'vmware-view' in command)", SESSION_CLIENT_LAUNCH_CMD_DESC, wswcDesc);

				if((tmp = stristr(commandLine, "-desktopProtocol")))
				{
					if ((count = sscanf(tmp, "%*s %s", buf)) == 1)
					{
						logData->protocol = (char *)realloc(logData->protocol, strlen(buf) + 1);
						sprintf(logData->protocol, "%s\0", buf);

						setStppdbTimer(handle, "Protocol", logData->protocol, TRUE);

						if (stristr(buf, "PCOIP") != NULL)
						{
							if (sessionType == SESSIONTYPE_HZN)
							{
								logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "%s is %s and -desktopProtocol switch is 'PCOIP' and Session Type is 'HZN' - Scapa RDP (PCoIP Bridged) Virtual Channel will be used", SESSION_CLIENT_LAUNCH_CMD_DESC, wswcDesc);
								protocol = PROTOCOL_RDP;
							}
							else
							{
								logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "%s is %s and -desktopProtocol switch is 'PCOIP' and Session Type is 'VWV' - Scapa TCP Virtual Channel will be used", SESSION_CLIENT_LAUNCH_CMD_DESC, wswcDesc);
								protocol = PROTOCOL_TCP;
							}
						}
						else
						{
							if (stristr(buf, "RDP") != NULL)
							{
								logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "%s is %s and -desktopProtocol switch is 'RDP' - Scapa RDP Virtual Channel will be used", SESSION_CLIENT_LAUNCH_CMD_DESC, wswcDesc);
								protocol = PROTOCOL_RDP;
							}
							else
								logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "%s is %s but -desktopProtocol switch is '%s' - Scapa TCP Virtual Channel will NOT be used", SESSION_CLIENT_LAUNCH_CMD_DESC, wswcDesc, buf);
						}
					}
					else
						logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "%s is %s, but '-desktopProtocol' switch not found in command line - Scapa TCP Virtual Channel will NOT be used", SESSION_CLIENT_LAUNCH_CMD_DESC, wswcDesc);
				}


				/*
				 * We were trying to override a few logData settings here (username, domain, etc) 
				 * with the corresponding values from the vmware view client launch command,
				 * primarily and originally for improved logging.
				 * 
				 * This has now been turned-off, primarily because the implementation wasn't good
				 * enough to handle quoted values, or values containing spaces, and thus introduced 
				 * a risk of quietly overriding crucial properties with wrong values which is very
				 * bad because the logData values are not just for logging but do hold part of the
				 * Replayer's actual state.
				 */
				/*
				if((tmp = stristr(commandLine, "-userName")) != NULL)
				{
					if ((count = sscanf(tmp, "%*s %s", buf)) == 1)
					{
						logData->username = (char *)realloc(logData->username, strlen(buf) + 1);
						sprintf(logData->username, "%s\0", buf);

						setStppdbTimer(handle, "Username", logData->username, TRUE);
					}
				}

				if((tmp = stristr(commandLine, "-domainName")) != NULL)
				{
					if ((count = sscanf(tmp, "%*s %s", buf)) == 1)
					{
						logData->domain = (char *)realloc(logData->domain, strlen(buf) + 1);
						sprintf(logData->domain, "%s\0", buf);

						setStppdbTimer(handle, "Domain", logData->domain, TRUE);
					}
				}

				if((tmp = stristr(commandLine, "-serverURL")) != NULL)
				{
					if ((count = sscanf(tmp, "%*s %s", buf)) == 1)
					{
						logData->broker = (char *)realloc(logData->broker, strlen(buf) + 1);
						sprintf(logData->broker, "%s\0", buf);

						setStppdbTimer(handle, "Broker", logData->broker, TRUE);
					}
				}

				if((tmp = stristr(commandLine, "-desktopName")) != NULL)
				{
					if ((count = sscanf(tmp, "%*s %s", buf)) == 1)
					{
						logData->address = (char *)realloc(logData->address, strlen(buf) + 1);
						sprintf(logData->address, "%s\0", buf);

						setStppdbTimer(handle, "ScapaServer", logData->address, TRUE);
					}
				}
				*/
			}
			/*
			// Commented out because we longer expect expect any particular structure from the session client launch command (except that it contain 'metagent').
			// We rely on the Session-Type more now.
			else if (stristr(commandLine, "metagent") != NULL) // Test for Scapa self-test mode
			{
				int port = 0;
				int count = 0;
				char *args = NULL;

				if ((args = stristr(commandLine, "TCP")))
				{
					if ((count = sscanf(args, "TCP %*lu %d", &port)) == 1)
					{
						if (port == 0)
						{
							logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "%s content indicates Self-Test or ThickClient mode", SESSION_CLIENT_LAUNCH_CMD_DESC);

							localScript = TRUE;
							protocol = PROTOCOL_TCP;
							headless = TRUE;
						}
						else
							logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "%s almost matches the general structure necessary identifying Self-Test-Mode except that the 3rd argument (metagent port number) is not 0", SESSION_CLIENT_LAUNCH_CMD_DESC);
					}
					else
						logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "%s contains the string 'metagent' but the command line structure does not otherwise conform to the general structure indentifying Self-Test-Mode", SESSION_CLIENT_LAUNCH_CMD_DESC);
				}
				else
					logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "%s contains the string 'metagent', but not the string 'TCP' necessary to identify Self-Test-Mode", SESSION_CLIENT_LAUNCH_CMD_DESC);
			}
			*/

			free(commandLine);
			free(envResolved);
		}

		isManualClient = TRUE;
	}
	else if ((isManualClient = _stricmp(logData->protocol, "MAN") == 0))
		logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Session-Type is 'MAN', but %s is empty", SESSION_CLIENT_LAUNCH_CMD_DESC);

	free(stMethodDesc);

	return isManualClient;
}

BOOL Replayer::LaunchManualSession(char *callingMethod, SE_HANDLE *handle, int *launchedPid)
{
	char* methodDesc = callingMethod;
	char* stMethodDesc = NULL;
	BOOL launched = FALSE;
	char *envResolved = NULL;
	char *commandLine = NULL;

	if (logData->logLevel > LOG_VERBOSE)
	{
		stMethodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
		sprintf(stMethodDesc, "%s::ManualClient\0", callingMethod);
		methodDesc = stMethodDesc;
	}

	if (isValid(sessionClientLaunchCommand))
	{
		FileUtil::replaceEnvironmentVars((const char *)sessionClientLaunchCommand, &envResolved);

		if (ResolveTokens(methodDesc, handle, envResolved, &commandLine, FALSE, FALSE, FALSE))
		{
			STARTUPINFO si;
			PROCESS_INFORMATION pi;
			DWORD startTime = GetTickCount();
			
			memset( &si, 0, sizeof(si) );
			si.cb = sizeof(si);
			si.wShowWindow = SW_SHOW;

			if (!headless)
				EnterCriticalSection(&keystrokesCS);

			if ((launched = CreateProcess(NULL, commandLine, NULL, NULL, TRUE, CREATE_DEFAULT_ERROR_MODE, NULL, NULL, &si, &pi)))
			{
				SetSessionClient(pi.hProcess);

				*launchedPid = pi.dwProcessId;

				if (logData->logLevel >= LOG_INFO)
				{
					ResolveTokens(methodDesc, handle, envResolved, &commandLine, FALSE, FALSE, TRUE); // Hide any <PWD> token values
					logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Launched %s:[%s] after %lu ms - Process ID:[%d]", SESSION_CLIENT_LAUNCH_CMD_DESC, commandLine, GetTickCount() - startTime, *launchedPid);
				}

				CloseHandle(pi.hThread);
			}
			else
			{
				ResolveTokens(methodDesc, handle, envResolved, &commandLine, FALSE, FALSE, TRUE); // Hide any <PWD> token values
				logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "%s - CreateProcess(%s) failed.", SESSION_CLIENT_LAUNCH_CMD_DESC, commandLine);
			}

			if (!headless)
				LeaveCriticalSection(&keystrokesCS);
		}
		else
			logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Invalid Scapa token values in %s:[%s]", SESSION_CLIENT_LAUNCH_CMD_DESC, sessionClientLaunchCommand);	
	}
	else
		logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "%s is empty", SESSION_CLIENT_LAUNCH_CMD_DESC);	

	free(commandLine);
	free(envResolved);
	free(stMethodDesc);

	return launched;
}

BOOL Replayer::LaunchLauncherSession(char* callingMethod, SE_HANDLE *handle)
{
	char* methodDesc = callingMethod;
	char* stMethodDesc = NULL;
	char LAUNCHER_DESC[] = "Scapa-Launcher-Dialog";
	BOOL result = FALSE;

	if (logData->logLevel > LOG_VERBOSE)
	{
		stMethodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
		sprintf(stMethodDesc, "%s::Launcher\0", callingMethod);
		methodDesc = stMethodDesc;
	}

	logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Launcher is no longer supported");

	/*
	if (pUnk == NULL)
	{
		HRESULT hr;

		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Constructing %s...", LAUNCHER_DESC);
		
		if((hr = CoCreateInstance(CLSID_CoThinLaunch, NULL, CLSCTX_SERVER, IID_IUnknown, reinterpret_cast<void**>(&pUnk))) == S_OK)
		{		
			if((hr = pUnk->QueryInterface(IID_IThinLaunch, reinterpret_cast<void**>(&pLaunch))) != S_OK)
				logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "COM call QueryInterface Failed - ReturnCode:[%d]", hr);
		}
		else
			logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "COM call CoCreateInstance Failed - ReturnCode:[%d]", hr);
	}

	if (pLaunch != NULL)
	{
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Instructing %s to launch Session-Client - Protocol:[%s], Username:[%s], Address:[%s], Domain:[%s], Connection Type:[%d], Application Prog:[%s])... ", LAUNCHER_DESC, present(logData->protocol), present(logData->username), present(logData->address), present(logData->domain), connectionType, present(serverStartupProgram));

		// Call Launcher's COM interface to launch session client
		pLaunch->LaunchClient((unsigned char *)logData->protocol, 
							  (unsigned char *)logData->username, 
							  (unsigned char *)password, 
							  (unsigned char *)logData->address, 
							  connectionType, 
							  (unsigned char *)logData->domain, 
							  (unsigned char *)resonatorPipeName, 
							  (unsigned char *)controlRqPipeName, 
							  (unsigned char *)controlRsPipeName, 
							  (unsigned char *)shmemName,
							  hres, 
							  vres, 
							  (unsigned char *)serverWorkingDirectory, 
							  (unsigned char *)connectionFile, 
							  (unsigned char *)"metagent.exe",//sd.applicationProg, 
							  sessionIdleTimeout, // * (sd.isResonateActive ? 1 : -1),	//set session timeout to negative to signal autores disabled
							  protocol == PROTOCOL_TCP,
							  &sessionClientPID);

		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "%s returned Session-Client PID:[%d]", LAUNCHER_DESC, sessionClientPID);

		SetSessionClient(OpenProcess(PROCESS_TERMINATE | SYNCHRONIZE, FALSE, sessionClientPID));

		if (strstr(logData->protocol, "RDP") != NULL)
			protocol = PROTOCOL_RDP;
		else if (strstr(logData->protocol, "ICA") != NULL)
			protocol = PROTOCOL_ICA;

		result = TRUE;
	}
	*/

	free(stMethodDesc);

	return result;
}

/**
 * Tell the server to start the initial program specified by the startup call
 * (ie the application or explorer)
 */
int Replayer::SetInitialProg(char *callingMethod, char *appprog, int type, int delay, SE_HANDLE *handle)
{
	int status = REPLAYER_ERROR;
	char* methodDesc = callingMethod;
	char* stMethodDesc = NULL;

	if (logData->logLevel > LOG_VERBOSE)
	{
		stMethodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
		sprintf(stMethodDesc, "%s::SetInitialProg\0", callingMethod);
		methodDesc = stMethodDesc;
	}

	if ((status = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RQ_EXTERN, "ZII", appprog, type, delay))) == REPLAYER_SUCCESS)
		status = AwaitMessage(methodDesc, METAFRAME_AGENT_RS_EXTERN, handle);

	free(stMethodDesc);

	return status;
}

BOOL Replayer::doSessionValidation()
{
	return isValid(sessionValidationWindowClass) || isValid(sessionValidationWindowTitle) || isValid(sessionValidationWindowProcess);
}

int Replayer::ValidateSession(char *callingMethod, SE_HANDLE* handle)
{
	int status = REPLAYER_ERROR;

	if ((status = doSessionValidation() ? status : REPLAYER_SUCCESS) != REPLAYER_SUCCESS)
	{
		char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
		char* sessionValidationWindowTitleDetok = NULL;
		LONGLONG startTime = Message::ClockMillis();

		sprintf(methodDesc, "%s::ValidateSession\0", callingMethod);

		ResolveTokens(methodDesc, handle, sessionValidationWindowTitle, &sessionValidationWindowTitleDetok, FALSE, FALSE, FALSE);

		if ((status = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RQ_VALIDATE_SESSION, "ZZZI", denull(sessionValidationWindowTitleDetok), denull(sessionValidationWindowClass), denull(sessionValidationWindowProcess), sessionValidationTimeout))) == REPLAYER_SUCCESS)
			if ((status = AwaitMessage(methodDesc, METAFRAME_AGENT_RS_VALIDATE_SESSION, handle)) == REPLAYER_SUCCESS)
				if (timeSessionStartUp > 1)
					Timer(methodDesc, handle, "SessionValidate", "Time taken for validating Window to appear in Session", (int)(Message::ClockMillis() - startTime), 0);

		free(sessionValidationWindowTitleDetok);
		free(methodDesc);
	}

	return status;
}

int Replayer::SessionInitialise(char *callingMethod, SE_HANDLE *handle)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int status = REPLAYER_SUCCESS;
	sprintf(methodDesc, "%s::SessionInitialise\0", callingMethod);

	if (isValid(sessionInitialisationCommand))
		if ((status = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RQ_INITIALIZE, ""))) == REPLAYER_SUCCESS)
			status = AwaitMessage(methodDesc, METAFRAME_AGENT_RS_INITIALIZE, handle);

	free(methodDesc);

	return status;
}

int Replayer::SessionInitialised(char *callingMethod, SE_HANDLE *handle)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int status = REPLAYER_SUCCESS;
	sprintf(methodDesc, "%s::SessionInitialised\0", callingMethod);

	if ((status = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RQ_SESSION_INITIALIZED, ""))) == REPLAYER_SUCCESS)
		status = AwaitMessage(methodDesc, METAFRAME_AGENT_RS_SESSION_INITIALIZED, handle);

	free(methodDesc);

	return status;
}

int Replayer::SessionFinalise(char *callingMethod, SE_HANDLE *handle)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int status = REPLAYER_SUCCESS;
	sprintf(methodDesc, "%s::SessionFinalise\0", callingMethod);

	if (isValid(sessionFinalisationCommand) && IsConnected(methodDesc, handle, LOG_VERBOSE))
		if ((status = TranslateMessageCode(Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RQ_FINALIZE, ""))) == REPLAYER_SUCCESS)
			status = AwaitMessage(methodDesc, METAFRAME_AGENT_RS_FINALIZE, handle);

	free(methodDesc);

	return status;
}

void Replayer::InitialiseStartupData(char *methodDesc, SE_HANDLE *handle)
{
	BOOL checkRDPVersion = FALSE;

	foundWindow = FALSE;
	headless = TRUE;
	sessionClientPID = 0;
	sessionClientTID = 0;
	rdp6 = FALSE;
	rdp8 = FALSE;
	rdp8NagWnd = nullptr;
	scriptFailureCount = 0;
	
	// RDP test for version 6 and 8
	if(isValid(sessionClientLaunchCommand))
		checkRDPVersion = stristr(sessionClientLaunchCommand, "mstsc.exe") != nullptr;
	else
		checkRDPVersion = stristr(logData->protocol, "RDP") == logData->protocol;

	if (checkRDPVersion)
	{
		int rdpVersion = GetRDPVersion(methodDesc, handle, logger, logData);

		rdp6 = rdpVersion == 6;
		rdp8 = rdpVersion == 8;

		logData->protocol = (char*)realloc(logData->protocol, sizeof(char) * 7);
		sprintf(logData->protocol, "RDP%d\0", rdpVersion);
	}

	logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Protocol:[%s]", logData->protocol);

	if (rdp8)
		headless = FALSE;
	else if (isValid(extraKeystrokes))
		headless = FALSE;
	else if (isValid(retryKeystrokes) && _stricmp(retryKeystrokes, RETRY_KEY_NONE) && _stricmp(retryKeystrokes, RETRY_KEY_EXTRA))
		headless = FALSE;
}

BOOL Replayer::CreateNamedPipes(char* callingMethod, SE_HANDLE *handle)
{
	char* methodDesc = NULL;
	BOOL success = FALSE;
	SECURITY_ATTRIBUTES sa;

	methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	sprintf(methodDesc, "%s::CreateNamedPipes\0", callingMethod);
	
	sa.nLength = sizeof(sa);
	sa.lpSecurityDescriptor = NULL;
	sa.bInheritHandle = TRUE;

	writeChannel->handle = NULL;
	readChannel->handle = NULL;
	hResonatorPipe = NULL;

	sprintf(controlRqPipeName, "\\\\.\\pipe\\%08x%08xCRLRQ\0", GetCurrentProcessId(), GetCurrentThreadId());

	// make the pipes
	if((writeChannel->handle = CreateNamedPipe(controlRqPipeName, PIPE_ACCESS_DUPLEX | FILE_FLAG_OVERLAPPED, PIPE_WAIT, PIPE_UNLIMITED_INSTANCES, 0, 4096, NMPWAIT_USE_DEFAULT_WAIT, &sa)))
	{
		readChannel->handle = writeChannel->handle;	// There is really only one pipe now, its just that a lot of source code still refers to two different pipes

		success = TRUE;
	}
	else
		logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to create named-pipe - PipeName:[%s])", controlRqPipeName);

	free(methodDesc);

	return success;
}

BOOL Replayer::ConnectSessionClient(char* callingMethod, SE_HANDLE *handle)
{
	char* methodDesc = callingMethod;
	char* stMethodDesc = NULL;
	BOOL result = FALSE;
	char vcdDesc[48];
	char* protDesc = getProtTypeAsString(protocol);
	int connectTimeout = sessionClientStartupTimeout;
	DWORD startTime = 0;

	sprintf(vcdDesc, "Scapa %s%svirtual channel driver\0", protDesc, strlen(protDesc)?" ":"");

	if (logData->logLevel > LOG_VERBOSE)
	{
		stMethodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(protDesc) + 24));
		sprintf(stMethodDesc, "%s::Connect%sSessionClient\0", callingMethod, protDesc);
		methodDesc = stMethodDesc;
	}

	startTime = GetTickCount();

	if (AwaitPipeClientConnection(methodDesc, handle, logger, logData, writeChannel->handle, vcdDesc, &connectTimeout, SESSION_CLIENT_STARTUP_TIMEOUT_DESC, NULL, LOG_ERROR))
	{
		DWORD read;
		char* initDataMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 48));
		int launchedPID = sessionClientPID;
		int vcdPID = 0;

		sprintf(initDataMethodDesc, "%s::AwaitSessionClientPID\0", methodDesc);

		if (IO(TRUE, writeChannel->handle, handle, logger, logData, initDataMethodDesc, &vcdPID, sizeof(vcdPID), &read, sessionClientStartupTimeout, SESSION_CLIENT_STARTUP_TIMEOUT_DESC, LOG_ERROR) == MESSAGE_SUCCESS)
		{
			sprintf(initDataMethodDesc, "%s::SendScapaEnginePID\0", methodDesc);

			if (SendInt(initDataMethodDesc, handle, logger, logData, writeChannel->handle, vcdDesc, (int)GetCurrentProcessId(), "PID"))
			{
				sprintf(initDataMethodDesc, "%s::AwaitSessionClientVCProtocol\0", methodDesc);

				if (IO(TRUE, writeChannel->handle, handle, logger, logData, initDataMethodDesc, &protocol, sizeof(protocol), &read, sessionClientStartupTimeout, SESSION_CLIENT_STARTUP_TIMEOUT_DESC, LOG_ERROR) == MESSAGE_SUCCESS)
				{
					sprintf(initDataMethodDesc, "%s::AwaitSessionClientVCInitErr\0", methodDesc);

					if (IO(TRUE, writeChannel->handle, NULL, logger, logData, initDataMethodDesc, &vcInitErr, sizeof(vcInitErr), &read, sessionClientStartupTimeout, SESSION_CLIENT_STARTUP_TIMEOUT_DESC, LOG_ERROR) == MESSAGE_SUCCESS)
					{
						protDesc = getProtTypeAsString(protocol);
						sprintf(vcdDesc, "Scapa %s%svirtual channel driver\0", protDesc, strlen(protDesc) ? " " : "");

						logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "%s sent its initialisation data after %d ms - PID:[%d], Protocol:[%d], VCInitErr:[%d]", vcdDesc, (int)(GetTickCount() - startTime), vcdPID, protocol, vcInitErr);

						if (vcdPID)
						{
							if ((unsigned)vcdPID == GetCurrentProcessId())
							{
								logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "%s PID:[%d] matches Scapa engine PID - Confirms use of Scapa TCP virtual channel - Using PID:[%d] from Session-Client-Launch-Command", vcdDesc, vcdPID, launchedPID);
								vcdPID = launchedPID;
							}

							sessionClientPID = vcdPID;

							SetSessionClient(OpenProcess(PROCESS_TERMINATE | SYNCHRONIZE, FALSE, sessionClientPID));

							if (vcInitErr != 0)
								logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "%s initialisation failed after %lu ms - VC Driver Error:[%d]", vcdDesc, GetTickCount() - startTime, vcInitErr);
							else if (GetSessionClient() != NULL)
							{
								logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Connected to %s after %lu ms - Session Client PID:[%d]", vcdDesc, GetTickCount() - startTime, sessionClientPID);
								result = TRUE;
							}
							else
								logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "%s initialisation failed after %lu ms - Failed to get process handle from PID:[%d]", vcdDesc, GetTickCount() - startTime, sessionClientPID);
						}
						else
						{
							logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "%s initialisation failed after %lu ms - Invalid PID:[%d]", vcdDesc, GetTickCount() - startTime, vcdPID);
							vcdPID = launchedPID;
							sessionClientPID = vcdPID;
						}
					}
				}
			}
		}

		free(initDataMethodDesc);
	}

	free(stMethodDesc);

	return result;
}

void Replayer::DestroyNamedPipes(char* methodDesc, SE_HANDLE *handle)
{
	serverConnected = FALSE;

	if (writeChannel->handle)
	{
		if (thickClient)
			closesocket((SOCKET)writeChannel->handle);
		else
		{
			//FlushFileBuffers(writeChannel->handle);
			DisconnectNamedPipe(writeChannel->handle);
			CloseHandle(writeChannel->handle);
		}
		
		writeChannel->handle = NULL;
	}
}

void Replayer::Timer(char* methodDesc, SE_HANDLE *handle, char* name, char* desc, int value, int wait)
{
	logger->Log(handle, LOG_LOG, 0, "", logData, "%s - %d ms", desc, value);

	TraceTimer(methodDesc, name, value, wait, 0, 0, 0, NULL, handle);
}

void Replayer::SetSessionClient(HANDLE sessionClientHandle)
{
	if (sessionClient)
	{
		CloseHandle(sessionClient);
		sessionClient = NULL;
	}

	if (sessionClientHandle)
		sessionClient = sessionClientHandle;
}

HANDLE Replayer::GetSessionClient()
{
	return sessionClient;
}

void Replayer::TerminateSessionClient(char* methodDesc, SE_HANDLE* handle)
{
	if (GetSessionClient())
	{
		BOOL killed = TerminateProcess(GetSessionClient(), PROCESS_TERMINATE);

		logger->Log(handle, killed?LOG_VERBOSE:LOG_ERROR, killed?0:GetLastError(), methodDesc, logData, "%s force-termination - %s!", SESSION_CLIENT_DESC, killed?"Succeeded":"Failed");

		SetSessionClient(NULL);
	}
}

int GetRDPVersion(char *callingMethod, SE_HANDLE *se, Logger* logger, LoggerUser* logData)
{
	char* methodDesc = NULL;
	int result = NULL;
	char rdpFile[MAX_PATH];
	DWORD size = 0;

	methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	sprintf(methodDesc, "%s::GetRDPVersion\0", callingMethod);

	size = GetEnvironmentVariable("windir", rdpFile, MAX_PATH);	// Get the path to the Remote desktop executable

	if (size > 0 && size <= MAX_PATH)
	{
		char rdpPath[] = "\\system32\\mstsc.exe";

		if(strlen(rdpFile) + strlen(rdpPath) <= MAX_PATH)
		{
			DWORD dw;

			strcat(rdpFile, rdpPath);
			
			if ((size = GetFileVersionInfoSize(rdpFile, &dw)))
			{
				LPVOID lpData = NULL;

				if((lpData = malloc(size + 1)))
				{
					memset(lpData, 0, size+1);

					if(GetFileVersionInfo(rdpFile, NULL, size, lpData) != 0)
					{
						LPVOID lpBuffer;
						UINT uLen = 0;

						if(VerQueryValue(lpData, "\\", &lpBuffer, &uLen))
						{
							result = ((VS_FIXEDFILEINFO*)lpBuffer)->dwProductVersionMS >> 16;
							
							//logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "ProductVersion[%08x]", result);
							
							logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "File Version (mstsc.exe) - %i.%i.%i.%i, ", ((VS_FIXEDFILEINFO*)lpBuffer)->dwProductVersionMS >> 16, ((VS_FIXEDFILEINFO*)lpBuffer)->dwProductVersionMS & 0xFFFF, ((VS_FIXEDFILEINFO*)lpBuffer)->dwProductVersionLS >> 16, ((VS_FIXEDFILEINFO*)lpBuffer)->dwProductVersionLS & 0xFFFF);
						}
						else
							logger->Log(se, LOG_WARNING, GetLastError(), methodDesc, logData, "Failed. System.VerQueryValue() failed.");
					}
					else
						logger->Log(se, LOG_WARNING, GetLastError(), methodDesc, logData, "Failed. System.GetFileVersionInfo() failed.");
				}
				else
					logger->Log(se, LOG_WARNING, GetLastError(), methodDesc, logData, "Out of memory");

				free(lpData);
			}
			else
				logger->Log(se, LOG_WARNING, GetLastError(), methodDesc, logData, "Failed. System.GetFileVersionInfoSize() failed.");
		}
		else
			logger->Log(se, LOG_WARNING, GetLastError(), methodDesc, logData, "Failed. Full path to mstsc.exe is too long"); // This should really never happen
	}
	else
		logger->Log(se, LOG_WARNING, GetLastError(), methodDesc, logData, "Failed. \"windir\" path is too long"); // This should never really happen

	free(methodDesc);

	return result;
}

extern BOOL initialiseSessionClientStaticData(char* callingMethod, SE_HANDLE *handle)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 48));
	BOOL result = FALSE;
	//int initialiseCOMResult;

	sprintf(methodDesc, "%s - initialiseSessionClientStaticData\0", callingMethod);

	InitializeCriticalSection(&connectToClientCS);

	//initialiseCOMResult = CoInitializeEx(NULL, COINIT_MULTITHREADED);

	//if((COMInitialised = (initialiseCOMResult == S_OK || initialiseCOMResult == S_FALSE)))
	{
		//logger->Log(handle, LOG_VERBOSE, 0, methodDesc, &nullData, "Initialised COM");
		
		// Create little bit of shared memory so that drivers can detect if engine has terminated
		sprintf(shmemName, "EngineAbortSharedMemory%08x\0", GetCurrentProcessId());
		
		if((hShare = CreateFileMapping((HANDLE)0xFFFFFFFF, NULL, PAGE_READWRITE, 0, sizeof(int), shmemName)) != NULL)
		{
			if((pShare = (int*)MapViewOfFile(hShare, FILE_MAP_WRITE, 0, 0, 0)) != NULL)
			{
				*pShare = 1;

				logger->Log(handle, LOG_VERBOSE, 0, methodDesc, &nullData, "Created and initialised shared memory:[%s]", shmemName);

				shmemInitialised = TRUE;

				result = TRUE;
			}
			else
				logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, &nullData, "Fatal error mapping to Scapa shared memory - System.MapViewOfFile() failed.");
		}
		else
			logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, &nullData, "Fatal error creating Scapa shared memory - System.CreateFileMapping() failed.");
	}
	/*
	else
	{
		char errDesc[24];

		if (initialiseCOMResult ==  E_INVALIDARG)
			sprintf(errDesc, "E_INVALIDARG\0");
		else if (initialiseCOMResult == E_OUTOFMEMORY)
			sprintf(errDesc, "E_OUTOFMEMORY\0");
		else if (initialiseCOMResult == E_UNEXPECTED)
			sprintf(errDesc, "E_UNEXPECTED\0");
		else if (initialiseCOMResult == RPC_E_CHANGED_MODE)
			sprintf(errDesc, "RPC_E_CHANGED_MODE\0");
		else
			sprintf(errDesc, "code: %d\0", initialiseCOMResult);

		logger->Log(handle, LOG_ERROR, 0, methodDesc, &nullData, "Fatal Error - System.CoInitializeEx() failed with error %s", errDesc);
	}
	*/

	free(methodDesc);

	return result;
}

extern void finaliseSessionClientStaticData(void)
{
	DeleteCriticalSection(&connectToClientCS);

	/*
	if (pUnk)
		pUnk->Release();

	if (COMInitialised)
		CoUninitialize();
	*/

	if (shmemInitialised)
		*pShare = 0;	// set shared mem to zero to tell other processes (e.g. virtual-channel-drivers) that the test has finished

	CloseHandle(hShare);
}
