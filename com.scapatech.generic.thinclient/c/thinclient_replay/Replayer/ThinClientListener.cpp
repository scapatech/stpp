#include "replayer.hpp"

int Replayer::ThinClientListener(char *methodDesc, SE_HANDLE *handle, int autoresonate, int bandwidth, int waitMultiplier, int picker)
{
	int sts = REPLAYER_ERROR;

	timerFailCount = 0;

	if (IsConnected(methodDesc, handle, LOG_INFO) || (inMainLoop && loopyScript && RecoverSession(methodDesc, handle) == REPLAYER_SUCCESS))
	{
		if (unmodifiedScript)
		{
			logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Nothing to do - Script contains no Scapa functions");
			sts = REPLAYER_SUCCESS;
		}
		else
		{
			if (StopKeepAlive(methodDesc, handle))
			{
				if ((sts = CheckScript(methodDesc, handle)) == REPLAYER_SUCCESS)
				{
					if ((sts = SetRuntimeVars(methodDesc, handle, autoresonate, bandwidth, waitMultiplier, picker)) == REPLAYER_SUCCESS)
					{
						if (GetScriptState(methodDesc, handle) == SCRIPT_INITIALISED)	// Must be a loopy script and BeginLoop request from script must've been received in KeepAlive thread. Respond now
							sts = StartLoop(methodDesc, handle, TRUE, autoresonate, bandwidth, waitMultiplier, picker);

						if (sts == REPLAYER_SUCCESS)
							sts = AwaitMessage(methodDesc, loopyScript ? METAFRAME_AGENT_RS_AUTOENDLOOP : METAFRAME_AGENT_RQ_FINISH, handle);
					}
				}

				StartKeepAlive(methodDesc, handle);
			}
		}
	}

	if (sts == REPLAYER_SUCCESS && (timerFailCount > 0 || scriptReturnCode != 0))
		sts = REPLAYER_ERROR;

	return LogStatus(methodDesc, handle, sts, NULL);

	/*
	if (sts == REPLAYER_SUCCESS && (timerFailCount > 0 || scriptReturnCode != 0))
	{
		char msg[256];
		int msgLen = 0;

		sprintf(msg, "\0");
		
		if (timerFailCount > 0)
		{
			sprintf(msg, "%d Script-Timer%s failed\0", timerFailCount, timerFailCount > 1 ? "s" : "");
			msgLen = strlen(msg);
		}

		if (scriptReturnCode != 0)
		{ 
			char *scriptRetcodeMsg = NULL;

			GetScriptReturnMessage(methodDesc, handle, scriptReturnCode, &scriptRetcodeMsg);

			sprintf(msg + (sizeof(char) * msgLen), "%script iteration failed - %s\0", msgLen > 0 ? ", and also s" : "S", scriptRetcodeMsg);
			msgLen = strlen(msg);

			free(scriptRetcodeMsg);
		}

		sts = LogStatus(methodDesc, handle, REPLAYER_ERROR, msgLen ? msg : NULL);
	}
	else
		sts = LogStatus(methodDesc, handle, sts, NULL);

	return sts;
	*/
}

int Replayer::RecoverSession(char *callingMethod, SE_HANDLE *handle)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int sts = REPLAYER_ERROR;

	sprintf(methodDesc, "%s::RecoverSession\0", callingMethod);

	if (persistentSession)
	{
		BOOL firstConnect = FALSE;

		if (sessionOnDemand && !sessionDemanded)
		{
			sprintf(methodDesc, "%s::SessionOnDemand\0", callingMethod);
			firstConnect = TRUE;
			sessionDemanded = TRUE;
		}
		else
			sessionRecoveryCount++;

		if (maxSessionRecoveries >= 0 && sessionRecoveryCount > maxSessionRecoveries && !firstConnect)
		{
			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Exceeded Max Session Recoveries (%d) - User will be blocked", maxSessionRecoveries);
		}
		else
		{
			char connectionDesc[32];

			if (reconnectDelay > 0 && !firstConnect)
			{
				if (maxSessionRecoveries < 0)
					logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Waiting %d ms (Session Reconnect Delay) before attempting session recovery %d (of unlimited)", reconnectDelay, sessionRecoveryCount);
				else
					logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Waiting %d ms (Session Reconnect Delay) before attempting session recovery %d (of %d)", reconnectDelay, sessionRecoveryCount, maxSessionRecoveries);
				
				Sleep(reconnectDelay);
			}

			if (!firstConnect)
			{
				if (maxSessionRecoveries < 0)
					logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Restarting Session - Session recovery %d of unlimited...", sessionRecoveryCount);
				else
					logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Restarting Session - Session recovery %d of %d...", sessionRecoveryCount, maxSessionRecoveries);
			}

			if ((sts = StartSession(methodDesc, handle)) == REPLAYER_SUCCESS)
			{
				if (reconnectCount>0)
					sprintf(connectionDesc, " - Session reconnect %d\0", reconnectCount);
				else
					sprintf(connectionDesc, " - New session login\0");
			}
			else
				sprintf(connectionDesc, "\0");

			if (firstConnect)
				logger->Log(handle, sts==REPLAYER_SUCCESS?LOG_INFO:LOG_ERROR, 0, methodDesc, logData, "Create session on-demand %s%s", sts==REPLAYER_SUCCESS?"Succeeded":"Failed", connectionDesc);
			else
			{
				if (maxSessionRecoveries < 0)
					logger->Log(handle, sts==REPLAYER_SUCCESS?LOG_INFO:LOG_ERROR, 0, methodDesc, logData, "Session recovery %d (of unlimited) %s%s", sessionRecoveryCount, sts==REPLAYER_SUCCESS?"Succeeded":"Failed", connectionDesc);
				else
					logger->Log(handle, sts==REPLAYER_SUCCESS?LOG_INFO:LOG_ERROR, 0, methodDesc, logData, "Session recovery %d (of %d) %s%s", sessionRecoveryCount, maxSessionRecoveries, sts==REPLAYER_SUCCESS?"Succeeded":"Failed", connectionDesc);
			}

			StartKeepAlive(methodDesc, handle);
		}
	}

	free(methodDesc);

	return sts;
}

int Replayer::CheckScript(char *callingMethod, SE_HANDLE *handle)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	int sts = REPLAYER_ERROR;

	if (logData->logLevel > LOG_INFO)
		sprintf(methodDesc, "%s::CheckScript\0", callingMethod);
	else
		sprintf(methodDesc, "%s\0", callingMethod);

	if (loopyScript)
	{	//
		// Only loopy scripts get 'recovered' (restarted)
		//
		if (ValidateScriptState(methodDesc, handle, SCRIPT_NOT_RUNNING, LOG_VERBOSE))
		{	//
			// A script recovery is actually required
			//
			if (maxScriptRecoveries >= 0 && scriptFailureCount > maxScriptRecoveries)
			{	//
				// But we've run out of script recoveries, so abandon the session
				//
				char* reason = (char*)malloc(sizeof(char) * 64);

				sprintf(reason, "Max-Script-Recoveries (%d) reached\0", maxScriptRecoveries);

				AbandonSession(methodDesc, handle, reason, REPLAYER_ERROR);

				free(reason);

				sts = REPLAYER_ERROR;
			}
			else
			{	//
				// Do a script recovery
				//
				sts = RecoverScript(methodDesc, handle);
			}
		}
		else
		{	//
			// A loopy script, at this stage, could legitimately be either initialised, or still initialising
			//
			if ((sts = ValidateScriptState(methodDesc, handle, SCRIPT_INITIALISING, LOG_VERBOSE) ? REPLAYER_SUCCESS : sts) != REPLAYER_SUCCESS)
				sts = ValidateScriptState(methodDesc, handle, SCRIPT_INITIALISED, LOG_ERROR) ? REPLAYER_SUCCESS : sts;
		}
	}
	else
		//
		// No such thing as a 'recovery' for a non-loopy script - the script is executed afresh with each test-user iteration anyway.
		//
		sts = ValidateScriptState(methodDesc, handle, SCRIPT_RUNNING, LOG_ERROR) ? REPLAYER_SUCCESS : sts;	

	free(methodDesc);

	return sts;
}

int Replayer::RecoverScript(char *callingMethod, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));

	sprintf(methodDesc, "%s::RecoverScript\0", callingMethod);

	if (loopyScript && sessionOnDemand && !scriptDemanded)
	{
		sprintf(methodDesc, "%s::ScriptOnDemand\0", callingMethod);
		scriptDemanded = TRUE;
	}

	if ((sts = StartScript(methodDesc, handle)) == REPLAYER_SUCCESS)
		if ((sts = (ValidateScriptState(methodDesc, handle, SCRIPT_INITIALISING, LOG_ERROR) ? sts : REPLAYER_ERROR)) == REPLAYER_SUCCESS)
			sts = AwaitMessage(methodDesc, METAFRAME_AGENT_RS_AUTOBEGINLOOP, handle);

	free(methodDesc);

	return sts;
}
