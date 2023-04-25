#include "repagent.hpp"

int MetaFrameAgent::AwaitClientMessage(char* callingMethod, int connType, int messageType, int timeout, char* timeoutDesc, int onFail)
{
	char *methodDesc = nullptr;
	int sts = MESSAGE_SUCCESS;
	BOOL receivedRequiredMessage = FALSE;
	char msgTypeName[64];
	char timeoutValueDesc[16];
	int readTimeout = timeout;
	char *readTimeoutDesc = nullptr;
	LONGLONG start, remains;
	int elapsed = 0;
	int i=0;
	int keepAliveTimeout = KEEP_ALIVE_PERIOD + (vChannel.channelTimeout * 2);

	if (messageType)
		Message::GetMessageTypeName(messageType, msgTypeName);
	else
		sprintf(msgTypeName, "next message\0");

	if (timeout > 0)
		sprintf(timeoutValueDesc, "%d ms\0", timeout);
	else
		sprintf(timeoutValueDesc, "INFINITE\0");

	if (logData->logLevel > LOG_VERBOSE)
	{
		if (messageType)
		{
			methodDesc = (char*)realloc(methodDesc, sizeof(char) * (strlen(callingMethod) + strlen(msgTypeName) + strlen(timeoutValueDesc) + 32));
			sprintf(methodDesc, "%s::AwaitMessage(%s, Timeout:%s)\0", callingMethod, msgTypeName, timeoutValueDesc);
		}
		else
		{
			methodDesc = (char*)realloc(methodDesc, sizeof(char) * (strlen(callingMethod) + strlen(timeoutValueDesc) + 32));
			sprintf(methodDesc, "%s::AwaitMessage(Timeout:%s)\0", callingMethod, timeoutValueDesc);
		}
	}
	else
	{
		methodDesc = (char*)realloc(methodDesc, sizeof(char) * (strlen(callingMethod) + 1));
		sprintf(methodDesc, "%s\0", callingMethod);
	}
		
	logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Waiting to receive %s - Timeout:[%s (%s)]", msgTypeName, timeoutValueDesc, timeoutDesc);

	if (timeout > 0 && timeout <= keepAliveTimeout)
	{
		readTimeout = timeout;
		readTimeoutDesc = (char*)realloc(readTimeoutDesc, sizeof(char) * (strlen(timeoutDesc) + 1));
		sprintf(readTimeoutDesc, "%s\0", timeoutDesc);
	}
	else
	{
		readTimeout = keepAliveTimeout;
		readTimeoutDesc = (char*)realloc(readTimeoutDesc, sizeof(char) * (strlen(KEEP_ALIVE_TIMEOUT_DESC) + 1));
		sprintf(readTimeoutDesc, "%s\0", KEEP_ALIVE_TIMEOUT_DESC);
	}
	
	start = Message::ClockMillis();

	while (!receivedRequiredMessage && sts == MESSAGE_SUCCESS && !testStopped)
	{
		if (timeout > 0)
		{
			remains = timeout - (Message::ClockMillis() - start);

			if (logData->logLevel > LOG_VERBOSE)
			{
				if (messageType)
				{
					methodDesc = (char*)realloc(methodDesc, sizeof(char) * (strlen(callingMethod) + strlen(msgTypeName) + strlen(timeoutValueDesc) + 48));
					sprintf(methodDesc, "%s::AwaitMessage(%s, Timeout:%d/%s)\0", callingMethod, msgTypeName, (int)remains, timeoutValueDesc);
				}
				else
				{
					methodDesc = (char*)realloc(methodDesc, sizeof(char) * (strlen(callingMethod) + strlen(timeoutValueDesc) + 48));
					sprintf(methodDesc, "%s::AwaitMessage(Timeout:%d/%s)\0", callingMethod, (int)remains, timeoutValueDesc);
				}
			}

			if (i > 0)
			{
				if (remains > 0)
				{
					if (remains <= keepAliveTimeout)
					{
						readTimeout = (int)remains;
						readTimeoutDesc = (char*)realloc(readTimeoutDesc, sizeof(char) * (strlen(msgTypeName) + strlen(timeoutDesc) + 64));
						sprintf(readTimeoutDesc, "Remains of main timeout waiting for %s - %d ms (%s)\0", msgTypeName, timeout, timeoutDesc);
					}
					else
					{
						readTimeout = keepAliveTimeout;
						readTimeoutDesc = (char*)realloc(readTimeoutDesc, sizeof(char) * (strlen(KEEP_ALIVE_TIMEOUT_DESC) + 1));
						sprintf(readTimeoutDesc, "%s\0", KEEP_ALIVE_TIMEOUT_DESC);
					}
				}
				else
					sts = MESSAGE_TIMEOUT;
			}
		}

		if (sts == MESSAGE_SUCCESS)
		{
			Message message;

			if ((sts = vChannel.RecvMsgFromClient(methodDesc, connType, readTimeout, readTimeoutDesc, onFail, &message)) == MESSAGE_SUCCESS)
			{
				sts = ProcessClientMessage(methodDesc, connType, &message);

				receivedRequiredMessage = message.GetType() == messageType;
			}

			message.FreeData();
		}

		i++;
	}

	free(readTimeoutDesc);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ProcessClientMessage(char*methodDesc, int connType, Message *message)
{
	switch(message->GetType())
	{
		case METAFRAME_CLIENT_RQ_CONFIGURELOGGING:
			return ThinClientLogging(methodDesc, message);
		
		case METAFRAME_CLIENT_RQ_EXTERN:
			return StartInitialProgram(methodDesc, message);

		case METAFRAME_CLIENT_RQ_VALIDATE_SESSION:
			return ValidateSession(methodDesc, message);

		case METAFRAME_CLIENT_RQ_SETSCRIPT:
			return ThinClientSetScript(methodDesc, message);

		case METAFRAME_CLIENT_RQ_INITIALIZE:
			return RunSessionInitialisationCommand(methodDesc, message);

		case METAFRAME_CLIENT_RQ_SESSION_INITIALIZED:
			return SessionInitialised(methodDesc, message);

		case METAFRAME_CLIENT_RQ_FINALIZE:
			return RunSessionFinalisationCommand(methodDesc, message);

		case METAFRAME_CLIENT_RQ_SETWAIT:
			return SetWaitMultiplier(methodDesc, message);

		case METAFRAME_CLIENT_RQ_SET_THROTTLE:
			return SetBandwidthThrottle(methodDesc, message);

		case METAFRAME_CLIENT_RQ_SETRESONATE:
			return SetResonate(methodDesc, message);

		case METAFRAME_CLIENT_RS_STILL_RUNNING:	// StillRunning as asked by metagent
			return AutoDetectTestStop(methodDesc, message);

		case METAFRAME_CLIENT_RQ_GETSCRIPT:		// Used at import time to launch a dialog in which the user can identify which script they wants to import (old style, pre Scapa version 1.5)
			return ThinClientGetScript(methodDesc, message);

		case METAFRAME_CLIENT_RQ_SYSINFO:
			return ThinClientGetSysInfo(methodDesc, message);

		case METAFRAME_CLIENT_RQ_PULLFILE:
			return ThinClientPullFile(methodDesc, message);

		case METAFRAME_CLIENT_RQ_PUSHFILE:
			return ThinClientPushFile(methodDesc, message);

		case METAFRAME_CLIENT_RS_KEEP_ALIVE:
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "KeepAlive Responded");
			return MESSAGE_SUCCESS;

		case METAFRAME_CLIENT_RQ_CLEANUP:
			return ThinClientCleanup(methodDesc);

		case METAFRAME_CLIENT_RQ_ABORT:
			return Abort(methodDesc);

		case METAFRAME_CLIENT_RQ_STARTSCRIPT:
			return ThinClientStart(methodDesc, message);

		case METAFRAME_CLIENT_RQ_BEGINLOOP:
			return BeginLoop(methodDesc, message);

		case METAFRAME_CLIENT_RS_RV:
			return Rendezvous(methodDesc, message);

		case METAFRAME_CLIENT_SCRIPT_RS_STILL_RUNNING:	// StillRunning as asked by the script
			return StillRunning(methodDesc, message);

		case METAFRAME_CLIENT_RQ_SETPICKER:
			return GetLocalString(methodDesc, message);

		case METAFRAME_CLIENT_RS_VERDICT:
			return SetVerdict(methodDesc, message);

		case METAFRAME_CLIENT_RS_GETCLIENTHOSTNAME:
			return GetClientHostName(methodDesc, message);

		case METAFRAME_CLIENT_RS_GETCLIENTPID:
			return GetClientPID(methodDesc, message);

		case METAFRAME_CLIENT_RS_RUNCLIENTCOMMAND:
			return RunClientCommand(methodDesc, message);

		case METAFRAME_CLIENT_RQ_STOPSCRIPT:
			return ClientStopScript(methodDesc, message);

		case METAFRAME_CLIENT_RQ_SCRIPTCLEANUP:
			return CleanupScript(methodDesc);

		case METAFRAME_CLIENT_RS_GETCLIENTAGENTID:
			return GetClientAgentID(methodDesc, message);

		case METAFRAME_CLIENT_RS_DECRYPT:
			return Decrypt(methodDesc, message);

		case METAFRAME_CLIENT_RS_DECRYPT_LOCALSTRING:
			return DecryptLocalString(methodDesc, message);

		default:
			Message::LogUnexpectedMessageType(logger, logData, methodDesc, message->GetType());
			return MESSAGE_ERROR;
	}
}

int MetaFrameAgent::ThinClientLogging(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));

	sprintf(methodDesc, "%s::ThinClientLogging\0", callingMethod);

	if ((sts = message->UnpackMessage(	NULL, logger, logData, methodDesc, message->GetType(),
										"SIISSSSSSSSS",
										&logData->logLevel,
										&logData->user,
										&logData->loggingUserId,
										&logData->dedicatedLogFile,
										&logData->logUserId,
										&logData->logUserName,
										&logData->logProtocol,
										&logData->logDomain,
										&logData->logServer,
										&logData->logBroker,
										&logData->logClient,
										&logData->logMetagent)) == MESSAGE_SUCCESS)
	{ 
		if ((sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_CONFIGURELOGGING, "SZ", CMD_SUCCESS, "")) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - Set LogLevel:[%d], UserID:[%d]", logData->logLevel, logData->user);
	}

	free(methodDesc);

	return sts;
}

/*
int MetaFrameAgent::StartInitialProgram(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char *initprog = NULL;
	int type, delay;

	sprintf(methodDesc, "%s::StartInitialProgram\0", callingMethod);

	if((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "ZII", &initprog, &type, &delay)) == MESSAGE_SUCCESS)
	{
		char* error = NULL;

		//if(FALSE) // auto-resonation is switched off
		//	if (delay == -1)//this is doing a specify files
		//		resonatorController.SetResonate(-2147483648);//turn off autoresonate

		if(type && StartInitialProgram(methodDesc, initprog, delay) != MESSAGE_SUCCESS) // start the published app
		{
			error = (char*)malloc(sizeof(char) * (strlen(initprog) + 48));
			sprintf(error, "Could not start initial program:[%s]\0", initprog);
		}

		if (error)
			sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_EXTERN, "SZ", CMD_FAIL, error);
		else
		{
			if (delay > 0)
			{
				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Sleeping for %d ms (Post-Connection Delay)", delay);
				Sleep(delay);
			}

			sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_EXTERN, "SZ", CMD_SUCCESS, "");
		}

		if (sts == MESSAGE_SUCCESS)
			logger->Log(NULL, error?LOG_WARNING:LOG_INFO, 0, methodDesc, logData, "%s - InitialProgram:[%s]", error?"Failed to run initial program":"Succeeded", present(initprog));

		free(error);
	}

	free(initprog);
	free(methodDesc);

	return sts;
}
*/

int MetaFrameAgent::ThinClientSetScript(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));

	char *script = (char*)malloc(sizeof(char)); //NULL;
	char *initialize = (char*)malloc(sizeof(char)); // NULL;
	char *finalize = (char*)malloc(sizeof(char)); //NULL;
	char *recover = (char*)malloc(sizeof(char)); //NULL;
	char *genFiles = (char*)malloc(sizeof(char)); //NULL;

	int type; 
	int sTimeout;
	int sScapaStartTimeout;
	int sScapaAutoBeginLoopTimeout;
	int sScapaFinishTimeout;
	int sScapaMainLoopTimeout;
	int sScriptShutdownTimeout;
	int sMaxTry;
	int sCheckTestStoppedPeriod;
	int sRecoveryCommandTimeout;

	sprintf(methodDesc, "%s::ThinClientSetScript\0", callingMethod);

	memset(script, 0, 1);
	memset(initialize, 0, 1);
	memset(finalize, 0, 1);
	memset(recover, 0, 1);
	memset(genFiles, 0, 1);

	scriptRecoveryCount = 0;

	if((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "ZZIZZIIIIIIIIIIIZIZZX", &script, &initialize, &initScriptTimeout, &recover, &genFiles, &type, &sTimeout, &sScapaStartTimeout, &sScapaAutoBeginLoopTimeout, &sScapaFinishTimeout, &sScapaMainLoopTimeout, &sScriptShutdownTimeout, &sMaxTry, &doScreenDumpOnTimeout, &sCheckTestStoppedPeriod, &sRecoveryCommandTimeout, &finalize, &finiScriptTimeout, &executeUserName, &executeUserDomain, &executeUserPassword)) == MESSAGE_SUCCESS)
	{
		char *errorMsg = NULL;

		if(ProcessScriptSettings(methodDesc, script, initialize, finalize, recover, &errorMsg) == MESSAGE_SUCCESS)
		{
			unModScript = type;

			scriptMaxRecoveries				= sMaxTry;
			scriptIdleTimeout				= sTimeout > 0 ? sTimeout : INFINITE;
			scriptScapaStartTimeout			= sScapaStartTimeout > 0 ? sScapaStartTimeout : INFINITE;
			scriptScapaAutoBeginLoopTimeout = sScapaAutoBeginLoopTimeout > 0 ? sScapaAutoBeginLoopTimeout : INFINITE;
			scriptScapaMainLoopTimeout		= sScapaMainLoopTimeout > 0 ? sScapaMainLoopTimeout : INFINITE;
			scriptScapaFinishTimeout		= sScapaFinishTimeout > 0 ? sScapaFinishTimeout : INFINITE;
			scriptShutdownTimeout			= sScriptShutdownTimeout > 0 ? sScriptShutdownTimeout : INFINITE;
			testStopMonitorPollingPeriod	= sCheckTestStoppedPeriod > 0 ? sCheckTestStoppedPeriod : INFINITE;
			recoveryCommandTimeout			= sRecoveryCommandTimeout > 0 ? sRecoveryCommandTimeout : INFINITE;

			if (!unModScript && genFiles != NULL && strcmp(genFiles, "") != 0)
				if (LoadGeneralisationFiles(methodDesc, genFiles) != MESSAGE_SUCCESS)
				{
					errorMsg = (char*)realloc(errorMsg, sizeof(char) * (strlen(genFiles) + 64));
					sprintf(errorMsg, "Could not load generalisation data from file(s):[%s]\0", genFiles);
				}
		}
		else
		{
			if (errorMsg == NULL || strlen(errorMsg) == 0)
			{
				errorMsg = (char*)realloc(errorMsg, sizeof(char) * 64);
				sprintf(errorMsg, "Unexpected problem setting script command data\0");
			}
		}

		sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_SETSCRIPT, "SZ", errorMsg?CMD_FAIL:CMD_SUCCESS, errorMsg?errorMsg:"");

		if (sts == MESSAGE_SUCCESS)
			logger->Log(NULL, errorMsg?LOG_WARNING:LOG_INFO, 0, methodDesc, logData, "%s - Script Command:[%s]", errorMsg?"Failed to set script command (and associated support data)":"Succeeded", present(script));

		free(errorMsg);
	}

	free(script);
	free(initialize);
	free(finalize);
	free(recover);
	free(genFiles);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::SessionInitialised(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 48));

	sprintf(methodDesc, "%s::SessionInitialised\0", callingMethod);

	// These threads should've already stopped naturally - this just cleans up their associated handles and effectively re-initialises their states.
	StopSessionValidatorThread(methodDesc);
	StopInitialProgramRunnerThread(methodDesc);
	StopSessionInitialisationCmdRunnerThread(methodDesc);
	StopSessionFinalisationCmdRunnerThread(methodDesc);

	sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_SESSION_INITIALIZED, "SZ", CMD_SUCCESS, "");

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::SetWaitMultiplier(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));

	sprintf(methodDesc, "%s::SetWaitMultiplier\0", callingMethod);

	if((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "I", &scapaWaitMulti)) == MESSAGE_SUCCESS)
		if ((sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_SETWAIT, "SZ", CMD_SUCCESS, "")) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - Script Wait Multiplier:[%d]", scapaWaitMulti);

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::SetBandwidthThrottle(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	int i;

	sprintf(methodDesc, "%s::SetBandwidthThrottle\0", callingMethod);

	// Basically, ignore this. We now  handle throttling in the virtual channel driver
	if((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "I", &i)) == MESSAGE_SUCCESS)
		if ((sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_SET_THROTTLE, "SZ", CMD_SUCCESS, "")) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Succeeded - BandwidthThrottle:[%d] - Ignored/Unsupported", i);

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::SetResonate(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	int resVal;

	sprintf(methodDesc, "%s::SetResonate\0", callingMethod);

	// Basically, ignore this. AutoResonate is unsupported and disabled
	if((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "I", &resVal)) == MESSAGE_SUCCESS)
	{
		//if (FALSE)
		//	resonatorController.SetResonate(resVal);

		if ((sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_SETRESONATE, "SZ", CMD_SUCCESS, "")) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Succeeded - Autoresonate:[%d] - Ignored/Unsupported", resVal);
	}

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::AutoDetectTestStop(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	short stillRunning;

	sprintf(methodDesc, "%s::AutoDetectTestStop\0", callingMethod);

	if ((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "S", &stillRunning)) == MESSAGE_SUCCESS)
	{
		testStopDetected = !stillRunning;

		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - Test has %sbeen stopped", testStopDetected?"":"not ");

		if (testStopDetected)
		{
			char* errMsg = NULL;
			logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Test-Stop detected - Forcibly terminating the Script process...");
			StopScriptProcess(methodDesc, FALSE, &errMsg);
			free(errMsg);
		}
	}

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ThinClientGetScript(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char *execute = NULL;
	char *script = NULL;
	char *init = NULL;

	sprintf(methodDesc, "%s::ThinClientGetScript\0", callingMethod);

	if(BuildScript(methodDesc, &execute, &script, &init) == MESSAGE_SUCCESS)
		sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_GETSCRIPT, "SZZZ", CMD_SUCCESS, execute, script, init);
	else
		sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_GETSCRIPT, "SZ", CMD_FAIL, "Could not get script");

	free(execute);
	free(script);
	free(init);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ThinClientGetSysInfo(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char *params = NULL;

	sprintf(methodDesc, "%s::ThinClientGetSysInfo\0", callingMethod);

	if((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "Z", &params)) == MESSAGE_SUCCESS)
	{
		if (TRUE)
			sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_SYSINFO, "SZ", CMD_SUCCESS, "System data retrieval is currently deactivated");
		else
		{
			if (FALSE/*bGetSysInfo*/)
			{
				char *sysInfo = NULL;

				if (GetSysInfo(&sysInfo, params) == MESSAGE_SUCCESS)
					sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_SYSINFO, "SZ", CMD_SUCCESS, sysInfo);
				else
					sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_SYSINFO, "SZ", CMD_FAIL, "Unable to retrieve system data");

				if (sysInfo)
					free(sysInfo);
			}
			else
				sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_SYSINFO, "SZ", CMD_SUCCESS, "Unable to retrieve system data - Not first user.");
		}
	}

	free(params);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ThinClientPullFile(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char *fileName = NULL;
	char *destFile = NULL;

	sprintf(methodDesc, "%s::ThinClientPullFile\0", callingMethod);

	if ((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "ZZ", &fileName, &destFile)) == MESSAGE_SUCCESS)
	{
		if(strcmp(fileName, "CALLBACK_FILE") == 0)
		{
			char *tmpDir = getenv("TEMP");
			sprintf(fileName, "%s/itsacallback_timers.txt\0", tmpDir);
		}

		if (fileName && strlen(fileName))
		{
			char *hexfile = NULL;

			if (FileUtil::fileToHex(&hexfile, fileName) == 0)
				sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_PULLFILE, "SZZ", CMD_SUCCESS, hexfile, destFile);
			else
				sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_PULLFILE, "SZZ", CMD_FAIL, "File content hex-encoding failed", "");

			free(hexfile);
		}
		else
			sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_PULLFILE, "SZZ", CMD_FAIL, "No source file specified", "");
	}

	free(destFile);
	free(fileName);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ThinClientPushFile(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char* destination = NULL;
	char* hexContent = NULL;

	sprintf(methodDesc, "%s::ThinClientPushFile\0", callingMethod);

	if((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "ZZ", &destination, &hexContent)) == MESSAGE_SUCCESS)
	{
		if (destination && strlen(destination))
		{
			if (FileUtil::checkFilePath(destination) == 0)
			{
				if (FileUtil::hexToFile(hexContent, destination) == 0)
					sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_PUSHFILE, "SZ", CMD_SUCCESS, "Success");
				else
					sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_PUSHFILE, "SZ", CMD_FAIL, "Hex-decode to file failed");
			}
			else
			{
				char *msg = (char*)malloc(sizeof(char) * (strlen(destination) + 64));

				sprintf(msg, "Destination file (%s) is not a valid or accessible file path\0", destination);

				sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_PUSHFILE, "SZ", CMD_FAIL, msg);

				free(msg);
			}
		}
		else
			sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_PUSHFILE, "SZ", CMD_FAIL, "No destination file specified");
	}
			
	free(hexContent);
	free(destination);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ThinClientCleanup(char* callingMethod)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));

	sprintf(methodDesc, "%s::ThinClientCleanup\0", callingMethod);

	testStopped = TRUE;

	StopScriptAndServiceThread(methodDesc, TRUE);
	
	StopSessionValidatorThread(methodDesc);	// Belt'n'braces
	StopInitialProgramRunnerThread(methodDesc);	// Belt'n'braces
	StopSessionInitialisationCmdRunnerThread(methodDesc);	// Belt'n'braces
	StopSessionFinalisationCmdRunnerThread(methodDesc);	// Belt'n'braces

	sts = MESSAGE_SUCCESS;

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::Abort(char* callingMethod)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));

	sprintf(methodDesc, "%s::Abort\0", callingMethod);

	testStopped = TRUE;

	sts = MESSAGE_SUCCESS;

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ThinClientStart(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	short sLooping;

	sprintf(methodDesc, "%s::ThinClientStart\0", callingMethod);

	if((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "SI", &sLooping, &scriptCmdIndex)) == MESSAGE_SUCCESS)
	{
		loopyScript = sLooping;

		if ((StartScript(methodDesc)) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - ScapaLoop:[%s] - ScriptIndex:[%d]", presentBoolean(loopyScript), scriptCmdIndex);
	}

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::BeginLoop(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	short enterLoop;

	sprintf(methodDesc, "%s%s\0", callingMethod, strstr(callingMethod, "ScapaAutoBeginLoop")?"":"::ScapaAutoBeginLoop");

	if((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "S", &enterLoop)) == MESSAGE_SUCCESS)
	{
		finalising = (enterLoop == 0);
		
		if (Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_BEGINLOOP, "S", enterLoop) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Responded - EnterLoop:[%s]", presentBoolean(!finalising));
	}

	SetEvent(clientBeginLoopRespondedEvent);

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::Rendezvous(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	short id;

	sprintf(methodDesc, "%s%s\0", callingMethod, strstr(callingMethod, "ScapaRendezvous")?"":"::ScapaRendezvous");

	if((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "S", &id)) == MESSAGE_SUCCESS)
		if (Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_RENDEZVOUS, "S", id) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Responded - RendevousID:[%d]", id);

	SetEvent(clientRendezvousRespondedEvent);

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::StillRunning(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	short stillRunning;

	sprintf(methodDesc, "%s%s\0", callingMethod, strstr(callingMethod, "ScapaStillRunning")?"":"::ScapaStillRunning");

	if((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "S", &stillRunning)) == MESSAGE_SUCCESS)
		if (Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_STILL_RUNNING, "S", stillRunning) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Responded - Test has %sbeen stopped", stillRunning==0?"":"not ");

	SetEvent(clientScriptStillRunningRespondedEvent);

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::GetLocalString(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char *group = NULL;
	char *param = NULL;
	int pickerVal;

	sprintf(methodDesc, "%s%s\0", callingMethod, strstr(callingMethod, "ScapaGetLocalString") ? "" : "::ScapaGetLocalString");

	if ((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "ZZI", &group, &param, &pickerVal)) == MESSAGE_SUCCESS)
	{
		char* errMsg = NULL;

		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Group:[%s] - Param:[%s] - PickedIndex:[%d]", group, param, pickerVal);

		if (pickerVal >= 0)
		{
			int groupId = GetGeneralisationGroupIndex(group);

			if (groupId >= 0)
			{
				char *pickerType = (char*)malloc(32);

				groupPickerIndices[groupId] = pickerVal;

				GetGeneralisationPickerType(groupId, &pickerType);

				// We cache these for each script iteration so that multiple calls to ScapaGetLocalString in the script all get the same sequential picker index (for that iteration).
				if (_stricmp(pickerType, "test_sequential") == 0)
					testSeqPickerIndexIterationCache = groupPickerIndices[groupId];
				else if (_stricmp(pickerType, "task_sequential") == 0)
					taskSeqPickerIndexIterationCache = groupPickerIndices[groupId];

				free(pickerType);

				sts = GeneraliseLocalString(methodDesc, group, param, groupPickerIndices[groupId], &errMsg);
			}
			else
			{
				errMsg = (char*)malloc(strlen(group) + 48);
				sprintf(errMsg, "Generalisation error: No such Group '%s'", group);
			}
		}
		else
		{
			errMsg = (char*)malloc(96);
			sprintf(errMsg, "Generalisation error:  Client returned invalid picker index (%d)", pickerVal);
		}

		if (errMsg != NULL)
		{
			if (pickerVal != -1)
				sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_SCRIPTMSG, "SZI", CMD_FAIL, errMsg, 0);

			if (Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_GETLOCALSTRING_ERR, "") == MESSAGE_SUCCESS)
				logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Responded - %s", errMsg);

			free(errMsg);
		}
	}

	SetEvent(clientGetPickerRespondedEvent);

	free(param);
	free(group);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::SetVerdict(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	char *fileName = NULL;

	sprintf(methodDesc, "%s%s\0", callingMethod, strstr(callingMethod, "ScapaSetVerdict")?"":"::ScapaSetVerdict");
		
	if((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "Z", &fileName)) == MESSAGE_SUCCESS)
	{
		DeleteFile(fileName);
		
		if (Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_VERDICT, "") == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Responded - FileName:[%s]", fileName);

	}

	SetEvent(clientSetVerdictRespondedEvent);

	free(fileName);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::GetClientHostName(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	char *name = NULL;

	sprintf(methodDesc, "%s%s\0", callingMethod, strstr(callingMethod, "ScapaGetClientHostName")?"":"::ScapaGetClientHostName");

	if((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "Z", &name)) == MESSAGE_SUCCESS)
		if (Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_GETCLIENTHOSTNAME, "Z", name) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Responded - ClientHostName:[%s]", name);

	SetEvent(clientGetClientHostNameRespondedEvent);

	free(name);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::GetClientPID(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int pid = 0;

	sprintf(methodDesc, "%s%s\0", callingMethod, strstr(callingMethod, "ScapaGetClientPID")?"":"::ScapaGetClientPID");

	if((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "I", &pid)) == MESSAGE_SUCCESS)
		if (Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_GETCLIENTPID, "I", pid) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Responded - ClientPID:[%d]", pid);

	SetEvent(clientGetClientPIDRespondedEvent);
		
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::GetClientAgentID(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	int agentId = 0;

	sprintf(methodDesc, "%s%s\0", callingMethod, strstr(callingMethod, "ScapaGetClientAgentID") ? "" : "::ScapaGetClientAgentID");

	if ((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "I", &agentId)) == MESSAGE_SUCCESS)
		if (Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_GETCLIENTAGENTID, "I", agentId) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Responded - ClientAgentID:[%d]", agentId);

	SetEvent(clientGetClientAgentIDRespondedEvent);

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::Decrypt(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	char* decrypted = NULL;
	char* errorMsg = NULL;

	sprintf(methodDesc, "%s%s\0", callingMethod, strstr(callingMethod, "ScapaDecrypt") ? "" : "::ScapaDecrypt");

	if ((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "ZZ", &decrypted, &errorMsg)) == MESSAGE_SUCCESS)
		if (Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_DECRYPT, "ZZ", decrypted, errorMsg) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Responded");

	SetEvent(clientDecryptRespondedEvent);

	free(errorMsg);
	free(decrypted);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::DecryptLocalString(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	char* decrypted = NULL;
	char* errorMsg = NULL;

	sprintf(methodDesc, "%s%s\0", callingMethod, strstr(callingMethod, "ScapaDecryptLocalString") ? "" : "::ScapaDecryptLocalString");

	if ((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "ZZ", &decrypted, &errorMsg)) == MESSAGE_SUCCESS)
	{
		if (errorMsg == NULL || strcmp(errorMsg, "") == 0)
		{
			if (Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_GETLOCALSTRING_DECRYPTED, "Z", decrypted) == MESSAGE_SUCCESS)
				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Responded");
		}
		else if (Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_GETLOCALSTRING_ERR, "") == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Responded - %s", errorMsg);
	}

	free(errorMsg);
	free(decrypted);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::RunClientCommand(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	char* msg = NULL;

	sprintf(methodDesc, "%s%s\0", callingMethod, strstr(callingMethod, "ScapaRunClientCommand")?"":"::ScapaRunClientCommand");

	if((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "Z", &msg)) == MESSAGE_SUCCESS)
		if (Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_RUNCLIENTCOMMAND, "Z", msg) == MESSAGE_SUCCESS)
			logger->Log(NULL, notEmpty(msg)?LOG_WARNING:LOG_INFO, 0, methodDesc, logData, "Responded - Msg:[%s]", present(msg));


	SetEvent(clientRunClientCommandRespondedEvent);

	free(msg);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ClientStopScript(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	short waitForScript = 1;

	sprintf(methodDesc, "%s::ClientStopScript\0", callingMethod);

	if (message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "S", &waitForScript) == MESSAGE_SUCCESS)
	{
		char* errMsg = NULL;

		if (StopScriptProcess(methodDesc, waitForScript!=0, &errMsg))
			sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_STOPSCRIPT, "I", 0);
		else
			sts = ScriptFailedByServer(methodDesc, errMsg);

		free(errMsg);
	}

	free(methodDesc);

	return sts;
}

/*
int MetaFrameAgent::ClientFailScript(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char *msg = NULL;

	sprintf(methodDesc, "%s::ClientFailScript\0", callingMethod);

	if((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "Z", &msg)) == MESSAGE_SUCCESS)
	{
		BOOL doit = ClaimScriptFailure(methodDesc);

		if (doit)
		{
			char* errMsg = NULL;
			StopScriptProcess(methodDesc, FALSE, &errMsg);
			free(errMsg);
		}

		sts = ScriptFailedByClient(methodDesc, msg, doit);
	}

	free(msg);
	free(methodDesc);

	return sts;
}
*/

int MetaFrameAgent::CleanupScript(char* callingMethod)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));

	sprintf(methodDesc, "%s::CleanupScript\0", callingMethod);

	if (recoveryCommand && strlen(recoveryCommand))
	{
		char *recoveryCmdErrorMsg = NULL;
		DWORD exitCode = 0;

		CmdUtil::RunWaitKillCommand(NULL, logger, logData, methodDesc, recoveryCommand, recoveryCommand, SCRIPT_CLEANUP_CMD_DESC, TRUE, recoveryCommandTimeout, SCRIPT_CLEANUP_CMD_TIMEOUT_DESC, &recoveryCmdErrorMsg, &exitCode);

		if (recoveryCmdErrorMsg)
		{
			char* tmp = NULL;

			if (recoveryCmdErrorMsg && strlen(recoveryCmdErrorMsg))
			{
				tmp = (char*)malloc(sizeof(char) * (strlen(recoveryCmdErrorMsg) + 1));
				sprintf(tmp, "%s\0", recoveryCmdErrorMsg);
			}
			else
			{
				tmp = (char*)malloc(sizeof(char) * (strlen(SCRIPT_CLEANUP_CMD_DESC) + strlen(recoveryCommand) + 64));
				sprintf(tmp, "%s:[%s] failed - no further error information available\0", SCRIPT_CLEANUP_CMD_DESC, recoveryCommand);
			}

			sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_SCRIPTCLEANUP, "SZ", CMD_FAIL, tmp);

			free(tmp);
		}
		else
			sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_SCRIPTCLEANUP, "SZ", CMD_SUCCESS, "");

		free(recoveryCmdErrorMsg);
	}
	else
		sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_SCRIPTCLEANUP, "SZ", CMD_SUCCESS, "No Script Failure Cleanup Command specified");

	free(methodDesc);

	return sts;
}