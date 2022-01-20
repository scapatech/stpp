#include "replayer.hpp"

int Replayer::ThinClientPullFile(char *methodDesc, SE_HANDLE *handle, char *source, char *destination)
{
	int sts = REPLAYER_ERROR;

	if (IsConnected(methodDesc, handle, LOG_ERROR))
	{
		BOOL restartKeepAlive = IsKeepAliveRunning(0);

		if (StopKeepAlive(methodDesc, handle))
		{
			sts = PullFile(methodDesc, handle, source, destination);

			if (restartKeepAlive)
				StartKeepAlive(methodDesc, handle);
		}
	}

	return LogStatus(methodDesc, handle, sts, NULL);
}

int Replayer::ThinClientPushFile(char *methodDesc, SE_HANDLE *handle, char *source, char *destination)
{
	int sts = REPLAYER_ERROR;

	if (IsConnected(methodDesc, handle, LOG_ERROR))
	{
		BOOL restartKeepAlive = IsKeepAliveRunning(0);

		if (StopKeepAlive(methodDesc, handle))
		{
			sts = PushFile(methodDesc, handle, source, destination);

			if (restartKeepAlive)
				StartKeepAlive(methodDesc, handle);
		}
	}

	return LogStatus(methodDesc, handle, sts, NULL);
}

int Replayer::PullFile(char *methodDesc, SE_HANDLE *handle, char *source, char *destination)
{
	int sts = REPLAYER_ERROR;

	if (isValid(source))
	{
		if (isValid(destination))
		{
			if ((sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RQ_PULLFILE, "ZZ", source, destination))) == REPLAYER_SUCCESS)
				sts = AwaitMessage(methodDesc, METAFRAME_AGENT_RS_PULLFILE, handle);
		}
		else
			logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "No local 'destination' file specified");
	}
	else
		logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "No remote 'source' file specified");

	return sts;
}

int Replayer::PushFile(char *methodDesc, SE_HANDLE *handle, char *source, char *destination)
{
	int sts = REPLAYER_ERROR;

	if (isValid(source))
	{
		if (isValid(destination))
		{
			char *hexContent = NULL;

			if (FileUtil::fileToHex(&hexContent, source) == 0)
			{
				if ((sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RQ_PULLFILE, "ZZ", destination, hexContent))) == REPLAYER_SUCCESS)
					sts = AwaitMessage(methodDesc, METAFRAME_AGENT_RS_PUSHFILE, handle);
			}
			else
				logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "File content hex-encoding failed");

			free(hexContent);
		}
		else
			logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "No remote 'destination' file specified");
	}
	else
		logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "No local 'source' file specified");

	return sts;
}

