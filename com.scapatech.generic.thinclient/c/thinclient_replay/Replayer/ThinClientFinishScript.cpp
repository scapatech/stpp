#include "replayer.hpp"

int Replayer::ThinClientFinishScript(char *methodDesc, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;

	BOOL scriptNeverDemanded = persistentSession && sessionOnDemand && loopyScript && !scriptDemanded;

	if (IsConnected(methodDesc, handle, scriptNeverDemanded?LOG_INFO:LOG_ERROR))
	{
		BOOL restartKeepAlive = IsKeepAliveRunning(0) || !loopyScript;

		if (StopKeepAlive(methodDesc, handle))
		{
			sts = REPLAYER_SUCCESS;

			if (loopyScript && ValidateScriptState(methodDesc, handle, SCRIPT_INITIALISED, LOG_WARNING))
				if ((sts = StartLoop(methodDesc, handle, FALSE)) == REPLAYER_SUCCESS)
					sts = AwaitMessage(methodDesc, METAFRAME_AGENT_RQ_FINISH, handle);
	
			if (sts != REPLAYER_ERROR)
				sts = StopScript(methodDesc, handle, TRUE);

			if (restartKeepAlive)
				StartKeepAlive(methodDesc, handle);
		}
	}
	else if (scriptNeverDemanded)
		sts = REPLAYER_SUCCESS;

	if (sts == REPLAYER_SUCCESS && scriptReturnCode != 0)
		sts = REPLAYER_ERROR;

	return LogStatus(methodDesc, handle, sts, NULL);
}

int Replayer::StopScript(char *methodDesc, SE_HANDLE *handle, BOOL wait)
{
	int sts = REPLAYER_ERROR;

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RQ_STOPSCRIPT, "S", wait))) == REPLAYER_SUCCESS)
		sts = AwaitMessage(methodDesc, METAFRAME_AGENT_RS_STOPSCRIPT, handle);

	return sts;
}