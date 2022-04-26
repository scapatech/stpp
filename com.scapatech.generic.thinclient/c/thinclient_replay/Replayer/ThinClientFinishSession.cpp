#include "replayer.hpp"

int Replayer::ThinClientFinishSession(char *methodDesc, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;

	BOOL sessionNeverDemanded = persistentSession && sessionOnDemand && !sessionDemanded;

	if (IsConnected(methodDesc, handle, sessionNeverDemanded?LOG_INFO:LOG_WARNING))
	{
		if (StopKeepAlive(methodDesc, handle))
			sts = FinishSession(methodDesc, handle, sts);
	}
	else if (sessionNeverDemanded)
		sts = REPLAYER_SUCCESS;

	if (hKeepAliveThread && !IsKeepAlive(methodDesc, handle, LOG_WARNING, FALSE))
	{
		if (WaitForSingleObject(hKeepAliveThread, 0) == WAIT_TIMEOUT)
		{
			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "KeepAlive thread unexpectedly still active - It will be force-terminated");
			TerminateThread(hKeepAliveThread, THREAD_TERMINATE);
		}
		CloseHandle(hKeepAliveThread);
		hKeepAliveThread = NULL;
	}

	return LogStatus(methodDesc, handle, sts, logData->logLevel==LOG_INFO && sts==REPLAYER_SUCCESS?"Session finished":NULL);
}

int Replayer::FinishSession(char* methodDesc, SE_HANDLE *handle, int onNotConnected)
{
	int sts = onNotConnected;
	DWORD ts = 0;
	BOOL cleanupRequested = FALSE;

	SetScriptState(methodDesc, handle, SCRIPT_NOT_RUNNING);
	sessionClientPID = 0;

	if ((sts = SessionFinalise(methodDesc, handle)) != REPLAYER_ERROR)
	{
		ts = GetTickCount();

		if (IsConnected(methodDesc, handle, LOG_VERBOSE) && (sts = TranslateMessageCode(Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RQ_CLEANUP, ""))) == REPLAYER_SUCCESS)
		{
			logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Session %s requested", localScript ? "client termination" : "logoff");

			sts = REPLAYER_ERROR;

			cleanupRequested = TRUE;
		}
	}

	if (sessionType == SESSIONTYPE_TCP)
		sts = REPLAYER_SUCCESS;
	else if (GetSessionClient()) 
	{
		if (cleanupRequested)
		{
			char* timeoutDesc = NULL;
		
			Logger::logTimeout(sessionClientShutdownTimeout, SESSION_CLIENT_SHUTDOWN_TIMEOUT_DESC, &timeoutDesc);
			
			logger->Log(handle, sessionClientShutdownTimeout>0?LOG_INFO:LOG_WARNING, 0, methodDesc, logData, "Await %s process completion - %s", SESSION_CLIENT_DESC, timeoutDesc);
			
			if (WaitForSingleObject(GetSessionClient(), sessionClientShutdownTimeout>0?sessionClientShutdownTimeout:INFINITE) == WAIT_OBJECT_0)	// wait for the session client to terminate
			{
				if (timeSessionStartUp)
					Timer(methodDesc, handle, "SessionShutdown", "Time taken for Session log-off", (int)(GetTickCount() - ts), 0);
				else
					logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Session client has terminated cleanly%s", localScript?"":" - User logoff in progress (should be at, or near, completion)");

				SetSessionClient(NULL);

				sts = REPLAYER_SUCCESS;
			}
			else
			{
				if (killClientOnDisconnectFail)
				{
					logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "%s triggered after %lu ms - %s process will be force-terminated - User login may need to be reset manually on the server", timeoutDesc, GetTickCount() - ts, SESSION_CLIENT_DESC);

					TerminateSessionClient(methodDesc, handle);

					if (timeSessionStartUp)
					{
						char *desc = (char*)malloc(sizeof(char) * (strlen(timeoutDesc) + 64));

						sprintf(desc, "Time taken for %s to be force-terminated, including %s\0", SESSION_CLIENT_DESC, timeoutDesc);

						Timer(methodDesc, handle, "SessionShutdown", desc, (int)(GetTickCount() - ts), 0);
						
						free(desc);
					}

				}
				else
					logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "%s triggered after %lu ms - %s process will NOT be force-terminated, in accordance with TestComponent configuration option Kill-Session-Client-On-DisconnectFail:[FALSE]", timeoutDesc, GetTickCount() - ts, SESSION_CLIENT_DESC);
			}

			free(timeoutDesc);
		}
		else
		{
			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "%s process status unknown - It will be force-terminated", SESSION_CLIENT_DESC);
			TerminateSessionClient(methodDesc, handle);
		}
	}
	else
		logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Unexpected error - %s process handle is null", SESSION_CLIENT_DESC);

	tcpChannelConnected = FALSE;

	if (tcpChannel_Thread)
	{
		char tcpvcdDesc [] = "TCP virtual channel driver";
		char *timeoutDesc = NULL;

		ts = GetTickCount();

		Logger::logTimeout(STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, &timeoutDesc);

		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Await %s completion - %s", tcpvcdDesc, timeoutDesc);

		if (WaitForSingleObject(tcpChannel_Thread, STD_SMALL_TIMEOUT) == WAIT_OBJECT_0)
		{
			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "%s self-terminated cleanly on request after %lu ms", tcpvcdDesc, GetTickCount() - ts);

			DestroyNamedPipes(methodDesc, handle);
		}
		else
		{
			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "%s still active %lu ms after being requested to stop - Disconnecting", tcpvcdDesc, GetTickCount() - ts);

			DestroyNamedPipes(methodDesc, handle);

			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Await %s completion - %s", tcpvcdDesc, timeoutDesc);

			if (WaitForSingleObject(tcpChannel_Thread, STD_SMALL_TIMEOUT) == WAIT_OBJECT_0)
			{
				logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "%s self-terminated cleanly on disconnect after %lu ms", tcpvcdDesc, GetTickCount() - ts);
			}
			else
			{
				logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "%s still active %lu ms after being disconnected - It will be force-terminated", tcpvcdDesc, GetTickCount() - ts);
				
				TerminateThread(tcpChannel_Thread, THREAD_TERMINATE);
			}
		}

		CloseHandle(tcpChannel_Thread);
		tcpChannel_Thread = NULL;

		free(timeoutDesc);
	}
	else
		DestroyNamedPipes(methodDesc, handle);


	// Flush any data-collection agents in the TestController
	for (int i = 0; i < dataCollectorTypesCount; i++)
	{
		if (dataCollectorTypeRegistereds[i])
		{
			SE_TraceStats(handle, "deregister", -99, dataCollectorTypes[i], -1);	// Deregister with the TestController - only the -99 value for duration is important, but we can't send an empty string for the report (hence the 'deregister' string).

			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "De-registered dangling data-collector-type '%s' in slot %d", dataCollectorTypes[i], i);

			free(dataCollectorTypes[i]);
			dataCollectorTypes[i] = NULL;
		}
	}
	free(dataCollectorTypes);
	dataCollectorTypes = NULL;
	free(dataCollectorTypeRegistereds);
	dataCollectorTypeRegistereds = NULL;
	dataCollectorTypesCount = 0;

	// Flush any TransportAgents in the TestController
	for (int i = 0; i < transportAgentsCount; i++)
	{
		if (transportAgentRegistereds[i])
		{
			SE_ManageAgent(handle, transportAgents[i], 0, "");	// Deregister with the TestController.

			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "De-registered dangling TransportAgent#%d in slot %d", transportAgents[i], i);
		}
	}
	free(transportAgents);
	transportAgents = NULL;
	free(transportAgentRegistereds);
	transportAgentRegistereds = NULL;
	transportAgentsCount = 0;

	for (int i = 0; i < keysCount; i++)
		if (keys[i])
			free(keys[i]);
	free(keys);
	keys = NULL;
	keysCount = 0;

	return sts;
}

void Replayer::AbandonSession(char* callingMethod, SE_HANDLE *handle, char* reasonDesc, int onNotConnected)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char recoveryDesc [128];
	int sts = REPLAYER_SUCCESS;

	sprintf(methodDesc, "%s::AbandonSession\0", callingMethod);

	if (sessionAbandoned)
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Reason:[%s] - Session has already been abandoned", reasonDesc);
	else
	{
		logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Reason:[%s]", reasonDesc);

		sts = FinishSession(methodDesc, handle, onNotConnected);

		sessionAbandoned = TRUE;
		
		if (persistentSession)
		{
			if (sessionRecoveryCount < maxSessionRecoveries || maxSessionRecoveries < 0)
			{
				if (maxSessionRecoveries < 0)
					sprintf(recoveryDesc, " - Session will be restarted (Session recovery %d of INFINITE) on next iteration\0", sessionRecoveryCount+1);
				else
					sprintf(recoveryDesc, " - Session will be restarted (Session recovery %d of %d) on next iteration\0", sessionRecoveryCount+1, maxSessionRecoveries);
			}
			else
				sprintf(recoveryDesc, " - Exceeded Max-Session-Recoveries (%d) - User will be blocked for future iterations\0", maxSessionRecoveries);
		}
		else
			sprintf(recoveryDesc, "\0");

		logger->Log(handle, sts==REPLAYER_ERROR?LOG_ERROR:LOG_INFO, 0, methodDesc, logData, "Session shutdown/logoff %s%s", sts == REPLAYER_ERROR?"failed - Session client had to be forcibly terminated - Session may be in disconnected state":"succeeded", recoveryDesc);
	}

	free(methodDesc);
}
