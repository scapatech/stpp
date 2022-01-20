#include "replayer.hpp"

int Replayer::ThinClientLogging(char *methodDesc, SE_HANDLE *handle, int level, char *userIds, int filePerUser, int logUserId, int logUserName, int logProtocol, int logDomain, int logServer, int logBroker, int logClient, int logScapaServer)
{
	int status = REPLAYER_SUCCESS;
	int userId = -1;
	char summary[32];

	logData->logLevel = level;

	logData->dedicatedLogFile = filePerUser;

	logData->logUserId = logUserId;
	logData->logUserName = logUserName;
	logData->logProtocol = logProtocol;
	logData->logDomain = logDomain;
	logData->logServer = logServer;
	logData->logBroker = logBroker;
	logData->logClient = logClient;
	logData->logMetagent = logScapaServer;

	if (strlen(userIds) > 0)
		if (sscanf(userIds, "%d", &userId) != 1)
			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Unable to parse 'User IDs' as integer. Setting to default value (-1 = all users)");
	logData->loggingUserId = userId;

	sprintf(summary, "Log Level:[%d - %s]\0", logData->logLevel, Logger::GetLogLevelDesc(logData->logLevel));
	if (logData->logLevel >= LOG_VERBOSE)
	{
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, summary);
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Logging User:[%s%s]", present(userIds), logData->loggingUserId==-1?" (all users)":"");
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "File Per User:[%s]", presentBoolean(logData->dedicatedLogFile));
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Log User ID:[%s]", presentBoolean(logData->logUserId));
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Log Protocol:[%s]", presentBoolean(logData->logProtocol));
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Log Client:[%s]", presentBoolean(logData->logClient));
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Log Server:[%s]", presentBoolean(logData->logServer));
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Log Domain:[%s]", presentBoolean(logData->logDomain));
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Log User Name:[%s]", presentBoolean(logData->logUserName));
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Log Broker:[%s]", presentBoolean(logData->logBroker));
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Log Scapa Server:[%s]", presentBoolean(logData->logMetagent));
	}

	if (IsConnected(methodDesc, handle, LOG_VERBOSE))
	{
		BOOL restartKeepAlive = IsKeepAliveRunning(0);

		if (StopKeepAlive(methodDesc, handle))
		{
			status = SetServerLogging(methodDesc, handle);

			if (restartKeepAlive)
				StartKeepAlive(methodDesc, handle);
		}
	}

	return LogStatus(methodDesc, handle, status, logData->logLevel>=LOG_VERBOSE?NULL:summary);
}

int Replayer::SetServerLogging(char *callingMethod, SE_HANDLE *handle)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int status = REPLAYER_ERROR;
	short logLevel = logData->logLevel;

	sprintf(methodDesc, "%s::SetServerLogging\0", callingMethod);

	if (!Logger::LogUserById(logData))
		logLevel = DEFAULT_LOG_LEVEL;

	if ((status = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(	writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR,
																				METAFRAME_CLIENT_RQ_CONFIGURELOGGING,
																				"SIISSSSSSSSS",
																				logData->logLevel,
																				logData->user,
																				logData->loggingUserId,
																				logData->dedicatedLogFile,
																				logData->logUserId,
																				logData->logUserName,
																				logData->logProtocol,
																				logData->logDomain,
																				logData->logServer,
																				logData->logBroker,
																				logData->logClient,
																				logData->logMetagent))) == REPLAYER_SUCCESS)
		status = AwaitMessage(methodDesc, METAFRAME_AGENT_RS_CONFIGURELOGGING, handle);
	
	free(methodDesc);

	return status;
}

LoggerUser* Replayer::GetLogData()
{
	return logData;
}


