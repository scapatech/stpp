#include "replayer.hpp"

int Replayer::ThinClientStartScript(char *methodDesc, SE_HANDLE *handle, int autoresonate, int bandwidth, int waitMultiplier, int picker)
{
	int status = REPLAYER_ERROR;
	char* summary = NULL;
	BOOL demandSession = persistentSession && sessionOnDemand && !sessionDemanded;
	
	loopyScript = !unmodifiedScript && !inMainLoop;
	
	if (!inMainLoop && demandSession)
	{
		summary = (char*)realloc(summary, sizeof(char) * 256);

		sprintf(summary, "SessionOnDemand mode is active - No script started during test initialisation - Persistent Session/Script will be created/started on-demand\0");
		
		status = REPLAYER_SUCCESS;
	}
	else
	{
		if (IsConnected(methodDesc, handle, demandSession?LOG_INFO:LOG_ERROR) || (inMainLoop && RecoverSession(methodDesc, handle) == REPLAYER_SUCCESS))
		{
			if (ValidateScriptState(methodDesc, handle, SCRIPT_NOT_RUNNING, LOG_ERROR))
			{
				BOOL restartKeepAlive = IsKeepAliveRunning(0) && loopyScript;		

				if (StopKeepAlive(methodDesc, handle))
				{
					if (!loopyScript)
						SetRuntimeVars(methodDesc, handle, autoresonate, bandwidth, waitMultiplier, picker);

					status = StartScript(methodDesc, handle);

					if (restartKeepAlive)
						StartKeepAlive(methodDesc, handle);
				}
			}
		}

		if (status != REPLAYER_SUCCESS && !inMainLoop && (maxScriptRecoveries != 0 || maxSessionRecoveries != 0))
		{
			// Now, we've failed, but there are still potential script recoveries left,
			// so if ThinClientStart is in the initialisation section then we don't want to 
			// return failure here because that would cause the user to fail initialisation
			// (and to be excluded from the test), which we don't really want.

			summary = (char*)realloc(summary, sizeof(char) * 256);

			sprintf(summary, "ThinClientStart always succeeds during test initialisation if there are script or session recoveries available\0");
			
			status = REPLAYER_SUCCESS;
		}
	}

	status = LogStatus(methodDesc, handle, status, summary);

	free(summary);

	return status;
}

int Replayer::StartScript(char *methodDesc, SE_HANDLE *handle)
{
	int status = REPLAYER_ERROR;

	illicitScapaLoopHandled = FALSE;
	timerFailCount = 0;
	scriptReturnCode = 0;

	if (scriptFailureCount)
	{
		if (maxScriptRecoveries < 0)
			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Restart Script - Script recovery %d of INFINITE", scriptFailureCount);
		else
			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Restart Script - Script recovery %d of %d", scriptFailureCount, maxScriptRecoveries);
	}
	else
		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Start Script");

	if (scriptListIndex >= scriptListCount)
		scriptListIndex = 0;

	if ((status = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RQ_STARTSCRIPT, "SI", loopyScript, scriptListIndex))) == REPLAYER_SUCCESS)
		if ((status = AwaitMessage(methodDesc, METAFRAME_AGENT_RS_STARTSCRIPT, handle)) == REPLAYER_SUCCESS)
		{
			scriptListIndex++;

			/*
			char tmp[24];

			sprintf(tmp, "ScriptListIndex:%d", scriptListIndex);
			setStppdbTimer(handle, "Script", tmp, TRUE);

			if (scriptListIndex >= scriptListCount)
				scriptListIndex = 0;
			else
				scriptListIndex++;
			*/
		}

	return status;
}