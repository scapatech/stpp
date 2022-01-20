#include "replayer.hpp"

int Replayer::ThinClientGetSysInfo(char *methodDesc, SE_HANDLE *handle, char *params)
{
	int sts = REPLAYER_ERROR;

	if (IsConnected(methodDesc, handle, LOG_ERROR))
	{
		BOOL restartKeepAlive = IsKeepAliveRunning(0);

		if (StopKeepAlive(methodDesc, handle))
		{
			if ((sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RQ_SYSINFO, "Z", denull(params)))) == REPLAYER_SUCCESS)
				sts = AwaitMessage(methodDesc, METAFRAME_AGENT_RS_SYSINFO, handle);

			if (restartKeepAlive)
				StartKeepAlive(methodDesc, handle);
		}
	}

	return LogStatus(methodDesc, handle, sts, NULL);
}