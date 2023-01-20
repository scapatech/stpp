#include "replayer.hpp"

int Replayer::AwaitMessage(char* callingMethod, int messageType, SE_HANDLE *handle)
{
	char *methodDesc = callingMethod;
	char *stMethodDesc = NULL;
	int sts = REPLAYER_SUCCESS;
	Message *message;
	BOOL receivedRequiredMessage = FALSE;
	char msgTypeName[64];
	int timeout = 0;
	char* timeoutDesc = NULL;
	char* fullTimeoutDesc = NULL;
	DWORD readTimeout = 0;
	char *readTimeoutDesc = NULL;
	DWORD start, remains;
	int elapsed = 0;
	int i=0;
	char timeoutValueDesc[16];
	int keepAliveTimeout = KEEPALIVE_TIMEOUT(channelTimeout);
	BOOL scriptStoppedItself = FALSE;
	BOOL clientSideTimeout = FALSE;

	Message::GetMessageTypeName(messageType, msgTypeName);

	GetTimeoutForMessage(callingMethod, messageType, &timeout, &timeoutDesc, handle);
	Logger::logTimeout(timeout, timeoutDesc, &fullTimeoutDesc);

	if (timeout > 0)
		sprintf(timeoutValueDesc, "%d ms\0", timeout);
	else
		sprintf(timeoutValueDesc, "INFINITE\0");

	if (logData->logLevel > LOG_VERBOSE)
	{
		stMethodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(msgTypeName) + 64));
		sprintf(stMethodDesc, "%s::AwaitMessage(%s, Timeout:%s)\0", callingMethod, msgTypeName, timeoutValueDesc);
		methodDesc = stMethodDesc;
	}
		
	logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Waiting to receive %s - %s", msgTypeName, fullTimeoutDesc);
	
	if (messageType == METAFRAME_AGENT_RQ_BEGIN || (timeout > 0 && timeout <= keepAliveTimeout))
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

	start = GetTickCount();

	while (!receivedRequiredMessage && sts != REPLAYER_ERROR && !scriptStoppedItself && !sessionAbandoned)
	{
		if (timeout > 0)
		{
			remains = (DWORD)timeout - (GetTickCount() - start);

			if (logData->logLevel > LOG_VERBOSE)
				sprintf(methodDesc, "%s::AwaitMessage(%s, Timeout:%lu/%s)\0", callingMethod, msgTypeName, remains, timeoutValueDesc);

			if (messageType!=METAFRAME_AGENT_RQ_BEGIN && i>0)
			{
				if ((clientSideTimeout = remains <= 0))
					sts = REPLAYER_ERROR;
				else
				{
					if (remains <= (DWORD)keepAliveTimeout)
					{
						readTimeout = (int)remains;
						readTimeoutDesc = (char*)realloc(readTimeoutDesc, sizeof(char) * (strlen(fullTimeoutDesc) + 16));
						sprintf(readTimeoutDesc, "Remains of %s\0", fullTimeoutDesc);
					}
				}
			}
		}
		
		if (sts != REPLAYER_ERROR)
		{
			int readResult;
			
			message = new Message();

			readResult = Message::ReadMessage(readChannel, handle, logger, logData, methodDesc, readTimeout, readTimeoutDesc, messageType==METAFRAME_AGENT_RQ_BEGIN?LOG_WARNING:LOG_ERROR, message);

			if ((clientSideTimeout = readResult == MESSAGE_TIMEOUT))
				sts = REPLAYER_ERROR;
			else if ((sts = HandleMessageCode(methodDesc, handle, FALSE, readResult)) == REPLAYER_SUCCESS)
				if ((sts = ProcessMessage(methodDesc, message, handle, messageType!=METAFRAME_AGENT_RQ_SCRIPT_FAILED)) != REPLAYER_ERROR)
					if (!(receivedRequiredMessage = message->GetType() == messageType))
					{
						if (messageType == METAFRAME_AGENT_RQ_BEGIN)
						{	//
							// If we're waiting for METAFRAME_AGENT_RQ_BEGIN, then we shouldn't
							// really receive any other message type, unless metagent has earlier failed
							// to notice a virtual channel failure, which we've then re-establised
							// (as part of a session recovery) and so we reconnect to find metagent
							// still in the middle of whatever it was doing before the virtual channel failed.
							//
							// We could, in theory, allow it, but then we break the 1-to-1 relationship
							// between test user iterations (driven by the engine) and script executions.
							//
							char receivedMsgTypeName[64];
							char reason[256];

							Message::GetMessageTypeName(message->GetType(), receivedMsgTypeName);
							
							sprintf(reason, "Received %s while waiting to receive %s - Test/Script synchronisation is compromised\0", receivedMsgTypeName, msgTypeName);

							AbandonSession(methodDesc, handle, reason, REPLAYER_ERROR);

							sts = REPLAYER_ERROR;
						}
						else
						{
							if (message->GetType() == METAFRAME_AGENT_RQ_SCRIPT_FAILED)
								sts = REPLAYER_ERROR;
							else if (message->GetType() == METAFRAME_AGENT_RQ_STOP_SCRIPT)
								scriptStoppedItself = TRUE;
						}
					}

					
			delete(message);
		}

		i++;
	}

	if (clientSideTimeout)
	{
		if (messageType != METAFRAME_AGENT_RS_FINALIZE)	// Avoid recursive calls to AbandonSession
		{
			if (messageType != METAFRAME_AGENT_RQ_BEGIN) // Don't abandon the session before we've even got it started
			{
				char* reason = (char*)malloc(sizeof(char) * (strlen(readTimeoutDesc) + 64));

				sprintf(reason, "Client-side %s triggered after %lu ms\0", fullTimeoutDesc, GetTickCount() - start);

				AbandonSession(methodDesc, handle, reason, REPLAYER_ERROR);

				free(reason);
			}
		}
	}

	free(timeoutDesc);
	free(fullTimeoutDesc);
	free(readTimeoutDesc);
	free(stMethodDesc);

	return sts;
}

void Replayer::GetTimeoutForMessage(char* methodDesc, int messageType, int* timeout, char** timeoutDesc, SE_HANDLE *handle)
{
	int sts = REPLAYER_SUCCESS;

	*timeout = 0;

	if (messageType == METAFRAME_AGENT_RQ_BEGIN)
	{
		*timeout = sessionConnectTimeout;
		*timeoutDesc = (char*)realloc(*timeoutDesc, sizeof(char) * (strlen(SESSION_CONNECT_TIMEOUT_DESC) + 1));
		sprintf(*timeoutDesc, "%s\0", SESSION_CONNECT_TIMEOUT_DESC);
	}
	else if (messageType == METAFRAME_AGENT_RS_EXTERN)
	{
		if (postAppProgDelay > 0)
		{
			*timeout = postAppProgDelay + TRANSACTION_TIMEOUT(channelTimeout);
			*timeoutDesc = (char*)realloc(*timeoutDesc, (sizeof(char) * (strlen(TRANSACTION_TIMEOUT_DESC) + 32)));
			sprintf(*timeoutDesc, "Post-Connection-Delay + %s\0", TRANSACTION_TIMEOUT_DESC);
		}
		else if (postAppProgDelay == -1)
		{
			*timeout = sessionIdleTimeout;
			*timeoutDesc = (char*)realloc(*timeoutDesc, (sizeof(char) * (strlen(SESSION_IDLE_TIMEOUT_DESC) + 1)));
			sprintf(*timeoutDesc, "%s\0", SESSION_IDLE_TIMEOUT_DESC);
		}
		else
		{
			*timeout = TRANSACTION_TIMEOUT(channelTimeout);
			*timeoutDesc = (char*)realloc(*timeoutDesc, (sizeof(char) * (strlen(TRANSACTION_TIMEOUT_DESC) + 1)));
			sprintf(*timeoutDesc, "%s\0", TRANSACTION_TIMEOUT_DESC);
		}
	}
	else if (	messageType == METAFRAME_AGENT_RS_SETSCRIPT
			||	messageType == METAFRAME_AGENT_RS_CONFIGURELOGGING
			||	messageType == METAFRAME_AGENT_RS_PULLFILE
			||	messageType == METAFRAME_AGENT_RS_PUSHFILE
			||	messageType == METAFRAME_AGENT_RS_SESSION_INITIALIZED)
	{
		*timeout = TRANSACTION_TIMEOUT(channelTimeout);
		*timeoutDesc = (char*)realloc(*timeoutDesc, (sizeof(char) * (strlen(TRANSACTION_TIMEOUT_DESC) + 1)));
		sprintf(*timeoutDesc, "%s\0", TRANSACTION_TIMEOUT_DESC);
	}
	else
	{
		char* desc = NULL;
		char* logOperationDesc = NULL;
		char* logTimeoutDesc = NULL;
		BOOL useSessionIdle = FALSE;

		switch (messageType)
		{
			case METAFRAME_AGENT_RS_VALIDATE_SESSION:
				*timeout = sessionValidationTimeout;
				desc = SESSION_VALIDATION_TIMEOUT_DESC;

				logOperationDesc = (char*)malloc(sizeof(char) * 48);
				sprintf(logOperationDesc, "Await SessionValidation\0");

				break;

			case METAFRAME_AGENT_RS_INITIALIZE:
				*timeout = sessionInitialisationCommandTimeout;
				desc = SESSION_INITIALISATION_CMD_TIMEOUT_DESC;
				
				if (isValid(sessionInitialisationCommand))
				{
					logOperationDesc = (char*)malloc(sizeof(char) * (strlen(SESSION_INITIALISATION_CMD_DESC) + strlen(sessionInitialisationCommand) + 32));
					sprintf(logOperationDesc, "Server run %s:[%s]\0", SESSION_INITIALISATION_CMD_DESC, sessionInitialisationCommand);
				}
				break;

			case METAFRAME_AGENT_RS_STARTSCRIPT:
				*timeout = scriptStartupTimeout;
				desc = SCRIPT_STARTUP_TIMEOUT_DESC;

				logOperationDesc = (char*)malloc(sizeof(char) * 48);
				sprintf(logOperationDesc, "Await Script__ScapaStart\0");

				break;

			case METAFRAME_AGENT_RS_AUTOBEGINLOOP:
				*timeout = scriptInitialisationTimeout;
				desc = SCRIPT_INITIALISATION_TIMEOUT_DESC;

				logOperationDesc = (char*)malloc(sizeof(char) * 48);
				sprintf(logOperationDesc, "Await Script__ScapaAutoBeginLoop\0");

				break;

			case METAFRAME_AGENT_RS_AUTOENDLOOP:
				*timeout = scriptExecutionTimeout;
				desc = SCRIPT_EXECUTION_TIMEOUT_DESC;

				logOperationDesc = (char*)malloc(sizeof(char) * 48);
				sprintf(logOperationDesc, "Await Script__ScapaAutoEndLoop\0");

				break;

			case METAFRAME_AGENT_RQ_FINISH:
				*timeout = loopyScript ? scriptFinalisationTimeout : scriptExecutionTimeout;
				desc = loopyScript ? SCRIPT_FINALISATION_TIMEOUT_DESC : SCRIPT_EXECUTION_TIMEOUT_DESC;

				logOperationDesc = (char*)malloc(sizeof(char) * 48);
				sprintf(logOperationDesc, "Await Script__ScapaFinish\0");

				break;

			case METAFRAME_AGENT_RS_STOPSCRIPT:
				*timeout = unmodifiedScript ? scriptExecutionTimeout : scriptShutdownTimeout;
				desc = unmodifiedScript ? SCRIPT_EXECUTION_TIMEOUT_DESC : SCRIPT_SHUTDOWN_TIMEOUT_DESC;

				logOperationDesc = (char*)malloc(sizeof(char) * 48);
				sprintf(logOperationDesc, "Await script process completion\0");

				break;

			case METAFRAME_AGENT_RS_SCRIPTCLEANUP:
				*timeout = scriptCleanupCommandTimeout;
				desc = SCRIPT_CLEANUP_CMD_TIMEOUT_DESC;

				if (isValid(scriptCleanupCommand))
				{
					logOperationDesc = (char*)malloc(sizeof(char) * (strlen(SCRIPT_CLEANUP_CMD_DESC) + strlen(scriptCleanupCommand) + 32));
					sprintf(logOperationDesc, "Server run %s:[%s]\0", SCRIPT_CLEANUP_CMD_DESC, scriptCleanupCommand);
				}

				break;

			case METAFRAME_AGENT_RS_FINALIZE:
				*timeout = sessionFinalisationCommandTimeout;
				desc = SESSION_FINALISATION_CMD_TIMEOUT_DESC;

				if (isValid(sessionFinalisationCommand))
				{
					logOperationDesc = (char*)malloc(sizeof(char) * (strlen(SESSION_FINALISATION_CMD_DESC) + strlen(sessionFinalisationCommand) + 32));
					sprintf(logOperationDesc, "Server run %s:[%s]\0", SESSION_FINALISATION_CMD_DESC, sessionFinalisationCommand);
				}

				break;

			default:
				// This should really never happen
				*timeout = sessionIdleTimeout;
				desc = SESSION_IDLE_TIMEOUT_DESC;
				useSessionIdle = TRUE;
		}

		Logger::logTimeout(*timeout, desc, &logTimeoutDesc);
		logger->Log(handle, *timeout>0?LOG_INFO:LOG_WARNING, 0, methodDesc, logData, "%s - %s", isValid(logOperationDesc)?logOperationDesc:"Operational Timeout", logTimeoutDesc);

		if (*timeout > 0 && !useSessionIdle && channelTimeout > 0)
		{
			*timeout += TRANSACTION_TIMEOUT(channelTimeout);

			*timeoutDesc = (char*)realloc(*timeoutDesc, (sizeof(char) * (strlen(desc) + strlen(TRANSACTION_TIMEOUT_DESC) + 8)));
			sprintf(*timeoutDesc, "%s + %s\0", desc, TRANSACTION_TIMEOUT_DESC);
		}
		else
		{
			*timeoutDesc = (char*)realloc(*timeoutDesc, (sizeof(char) * (strlen(desc) + 1)));
			sprintf(*timeoutDesc, "%s\0", desc);
		}

		free(logOperationDesc);
		free(logTimeoutDesc);
	}
}

int Replayer::ProcessMessage(char* callingMethod, Message* msg, SE_HANDLE *handle, BOOL honour)
{
	char *methodDesc = NULL;
	int status = REPLAYER_SUCCESS;
	char msgTypeName[64];

	Message::GetMessageTypeName(msg->GetType(), msgTypeName);

	if (logData->logLevel > LOG_VERBOSE)
	{
		methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(msgTypeName) + 24));
		sprintf(methodDesc, "%s::ProcessMessage(%s)\0", callingMethod, msgTypeName);
	}
	else
	{
		methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 1));
		sprintf(methodDesc, "%s\0", callingMethod);
	}

	switch(msg->GetType())
	{
		case METAFRAME_AGENT_RQ_BEGIN:
			status = ServerStarted(methodDesc, msg, handle);
			break;

		case METAFRAME_AGENT_RQ_SCRIPT_FAILED:
			status = ScriptFailedByServer(methodDesc, msg, handle);
			break;

		case METAFRAME_AGENT_RQ_KEEP_ALIVE:
			status = ServerKeepAlive(methodDesc, handle);
			break;

		case METAFRAME_AGENT_RQ_SCRIPTMSG:
			status = ScapaMsg(methodDesc, msg, handle);
			break;

		case METAFRAME_AGENT_RQ_VERDICT:
			status = ScapaSetVerdict(methodDesc, msg, handle);
			break;

		case METAFRAME_AGENT_RQ_SCAPATIMER:
			status = ScapaTimer(methodDesc, msg, handle);
			break;

		case METAFRAME_AGENT_RQ_SCAPASETTIMER:
			status = ScapaSetTimer(methodDesc, msg, handle);
			break;

		case METAFRAME_AGENT_RQ_SCAPASETTIMERDS:
			status = ScapaSetTimerDS(methodDesc, msg, handle);
			break;

		case METAFRAME_AGENT_RQ_TIMER_CLIENT:
			status = ScapaSetTimerClient(methodDesc, msg, handle);
			break;

		case METAFRAME_AGENT_RQ_RV:
			status = ScapaRendezvous(methodDesc, msg, handle, honour);
			break;

		case METAFRAME_AGENT_SCRIPT_RQ_STILL_RUNNING:
			status = StillRunning(methodDesc, TRUE, handle);
			break;

		case METAFRAME_AGENT_RQ_STILL_RUNNING:
			status = StillRunning(methodDesc, FALSE, handle);
			break;

		case METAFRAME_AGENT_RQ_GETCLIENTHOSTNAME:
			status = ScapaGetClientHostName(methodDesc, handle);
			break;

		case METAFRAME_AGENT_RQ_GETCLIENTPID:
			status = ScapaGetClientPID(methodDesc, handle);
			break;

		case METAFRAME_AGENT_RQ_RUNCLIENTCOMMAND:
			status = ScapaRunClientCommand(methodDesc, msg, handle, honour);
			break;

		case METAFRAME_AGENT_RS_GETPICKER:
			status = ScapaGetLocalString(methodDesc, msg, handle);
			break;

		case METAFRAME_AGENT_RS_VALIDATE_SESSION:
		case METAFRAME_AGENT_RS_SESSION_INITIALIZED:
		case METAFRAME_AGENT_RS_EXTERN:
		case METAFRAME_AGENT_RS_SETSCRIPT:
		case METAFRAME_AGENT_RS_INITIALIZE:
		case METAFRAME_AGENT_RS_FINALIZE:
		case METAFRAME_AGENT_RS_CONFIGURELOGGING:
		case METAFRAME_AGENT_RS_SCRIPTCLEANUP:
		case METAFRAME_AGENT_RS_SETWAIT:
		case METAFRAME_AGENT_RS_SETRESONATE:
		case METAFRAME_AGENT_RS_SET_THROTTLE:
		case METAFRAME_AGENT_RS_PUSHFILE:
			status = StandardResponse(methodDesc, msg, handle, FALSE);
			break;

		case METAFRAME_AGENT_RS_PULLFILE:
			status = ScapaPullFile(methodDesc, msg, handle);
			break;

		case METAFRAME_AGENT_RS_STARTSCRIPT:
			status = ScapaStart(methodDesc, msg, handle);
			break;

		case METAFRAME_AGENT_RS_SYSINFO:
			status = StandardResponse(methodDesc, msg, handle, TRUE);
			break;

		case METAFRAME_AGENT_RS_AUTOBEGINLOOP:
			status = ScapaAutoBeginLoop(methodDesc, msg, handle);
			break;

		case METAFRAME_AGENT_RS_AUTOENDLOOP:
			status = ScapaAutoEndLoop(methodDesc, msg, handle);
			break;

		case METAFRAME_AGENT_RQ_FINISH:
			status = ScapaFinish(methodDesc, msg, handle);
			break;

		case METAFRAME_AGENT_RQ_STOP_SCRIPT:
			status = ScapaStopScript(methodDesc, msg, handle);
			break;

		case METAFRAME_AGENT_RS_STOPSCRIPT:
			status = ScriptStopped(methodDesc, msg, handle);
			break;

		case METAFRAME_AGENT_RQ_STOP_TEST:
			status = ScapaStopTest(methodDesc, msg, handle);
			break;

		case METAFRAME_AGENT_RQ_TRACE_STATS:
			status = ScapaTraceStats(methodDesc, msg, handle);
			break;

		case METAFRAME_AGENT_RQ_MANAGE_AGENT:
			status = ManageAgent(methodDesc, msg, handle);
			break;

		case METAFRAME_AGENT_RQ_TRANSPORT:
			status = TransportData(methodDesc, msg, handle);
			break;

		case METAFRAME_AGENT_RQ_GETCLIENTAGENTID:
			status = ScapaGetClientAgentID(methodDesc, handle);
			break;

		case METAFRAME_AGENT_RQ_DECRYPT:
		case METAFRAME_AGENT_RQ_DECRYPT_LOCALSTRING:
			status = ScapaDecrypt(methodDesc, msg, handle);
			break;

		default: 
			logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Unrecognised or unsupported message type:[%d]", msg->GetType());
			status = REPLAYER_ERROR;
	}

	if(status == REPLAYER_ERROR)
		AbandonSession(methodDesc, handle, "General connection error", REPLAYER_ERROR);

	free(methodDesc);

	return status;
}

int Replayer::ServerStarted(char *callingMethod, Message *message, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	short result;
	char* text = NULL;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));

	sprintf(methodDesc, "%s::ServerStarted\0", callingMethod);

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, message->UnpackMessage(handle, logger, logData, methodDesc, message->GetType(), "SZI", &result, &text, &reconnectCount))) == REPLAYER_SUCCESS)
	{
		if((sts = result == CMD_SUCCESS ? REPLAYER_SUCCESS : REPLAYER_ERROR) == REPLAYER_SUCCESS)
		{
			if ((sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RS_BEGIN, "IISII", sessionType == SESSIONTYPE_TCP?0:sessionIdleTimeout, channelTimeout, sessionType==SESSIONTYPE_TCP||sessionReconnectable?1:0, testTimeout, testTimeout<1?testTimeout:(testTimeout - (int)(Message::ClockMillis() - testStartTime))))) == REPLAYER_SUCCESS)
			{
				if (text && strlen(text))
				{
					char *colonSeparator = strstr(text, ":");

					logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Connected to Scapa Server - Server agent info:[\"%s\", Connection-Count:%d]", text, reconnectCount);

					if (colonSeparator != NULL)
					{
						char* tmpBuffer = NULL;
						char* tripleColonSeparator = NULL;

						BOOL identitySwitched = FALSE;
						char* oldUserName = NULL;
						char* oldMetagentHost = NULL;
						
						if (logData->username != NULL && strcmp(logData->username, ""))
						{
							size_t len = strlen(logData->username);
							oldUserName = (char *)realloc(oldUserName, len + 1);
							strncpy(oldUserName, logData->username, len);
							sprintf(oldUserName + len, "\0");
						}

						logData->username = (char *)realloc(logData->username, (colonSeparator - text) + 1);
						strncpy(logData->username, text, colonSeparator - text);
						sprintf(logData->username + (colonSeparator - text), "\0");

						identitySwitched = oldUserName && strcmp(logData->username, oldUserName);

						tmpBuffer = (char *)realloc(tmpBuffer, ((text + strlen(text)) - colonSeparator) + 1);
						sprintf(tmpBuffer, "%s\0", colonSeparator + 1);

						tripleColonSeparator = strstr(tmpBuffer, ":::");

						if (tripleColonSeparator != NULL)
						{
							char *metagentLogFilePath = NULL;

							if (logData->metagentHost != NULL && strcmp(logData->metagentHost, ""))
							{
								size_t len = strlen(logData->metagentHost);
								oldMetagentHost = (char *)realloc(oldMetagentHost, len + 1);
								strncpy(oldMetagentHost, logData->metagentHost, len);
								sprintf(oldMetagentHost + len, "\0");
							}

							logData->metagentHost = (char *)realloc(logData->metagentHost, (tripleColonSeparator - tmpBuffer) + 1);
							strncpy(logData->metagentHost, tmpBuffer, tripleColonSeparator - tmpBuffer);
							sprintf(logData->metagentHost + (tripleColonSeparator - tmpBuffer), "\0");

							if (!identitySwitched)
								identitySwitched = oldMetagentHost != NULL && strcmp(logData->metagentHost, oldMetagentHost);

							if (identitySwitched)
							{
								// During a login storm, its possible for a different Session-Client to connect-back than the one launched by this user.
								// Basically, its possible, we could've just changed identity.

								logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Session swap detected - From '%s' on %s to '%s' on %s", oldUserName ? oldUserName : logData->username, oldMetagentHost ? oldMetagentHost : logData->metagentHost, logData->username, logData->metagentHost);
							}

							metagentLogFilePath = (char *)malloc(((tmpBuffer + strlen(tmpBuffer)) - tripleColonSeparator));
							sprintf(metagentLogFilePath, "%s\0", tripleColonSeparator + 3);

							if (strlen(metagentLogFilePath))
							{
								if (logData->logLevel > LOG_INFO)
									logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Server host:[%s], log file:[%s]", logData->metagentHost, metagentLogFilePath);
								else
									logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Server host:[%s]", logData->metagentHost);
							}
							else
								logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Server host:[%s] - no metagent log file path received. Metagent has not been able to discover a valid logging location. Its behaviour is now undefined.", logData->metagentHost);

							free(metagentLogFilePath);
						}
						else
						{
							logData->metagentHost = (char *)realloc(logData->metagentHost, sizeof(char) * (strlen(tmpBuffer) + 1));
							sprintf(logData->metagentHost, "%s\0", tmpBuffer);
						}

						free(oldUserName);
						free(oldMetagentHost);
						free(tmpBuffer);
					}
					else
					{
						logData->metagentHost = (char *)realloc(logData->metagentHost, strlen(text) + 1);
						sprintf(logData->metagentHost, "%s\0", text);
					}
				}
			}
		}
		else
		{
			if (result == CMD_FAIL)
				logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Server connection request failed. %s", text);
			else if (result == 99)
				logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Server connection request failed. Virtual Channel died unexpectedly.");
			else
				logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Server connection request failed. Unexpected Failure Code:[%d]", result);
		}
	}

	free(text);
	free(methodDesc);

	return sts;
}

int Replayer::ServerKeepAlive(char *callingMethod, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));

	sprintf(methodDesc, "%s::ServerKeepAliveRequest\0", callingMethod);
	
	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RS_KEEP_ALIVE, ""))) == REPLAYER_SUCCESS)
		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Responded");

	free(methodDesc);

	return sts;
}
				
int Replayer::ScapaStart(char *callingMethod, Message *message, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));

	sprintf(methodDesc, "%s::Script%s\0", callingMethod, unmodifiedScript?"Started":"_ScapaStart");

	if ((sts = StandardResponse(methodDesc, message, handle, FALSE)) == REPLAYER_SUCCESS)
	{
		SetScriptState(methodDesc, handle, loopyScript?SCRIPT_INITIALISING:SCRIPT_RUNNING);

		timers->Initialise();
		
		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Script %s%s", loopyScript?"initialising...":"iteration started", unmodifiedScript?" (unmodified)":"");
	}

	free(methodDesc);

	return sts;
}

int Replayer::ScapaAutoBeginLoop(char *callingMethod, Message *message, SE_HANDLE *handle)
{
	int sts = REPLAYER_SUCCESS;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));

	sprintf(methodDesc, "%s::Script__ScapaAutoBeginLoop\0", callingMethod);

	if (loopyScript)
	{
		SetScriptState(methodDesc, handle, SCRIPT_INITIALISED);
		
		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Script initialised");
	}
	else
	{
		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Received illicit ScapaAutoBeginLoop - As its%s the first one received, in this iteration, the Script will be instructed to %s its Scapa loop immediately (TestComponent is configured for a non-looping Script)", illicitScapaLoopHandled?" not":"", illicitScapaLoopHandled?"skip":"enter");
		
		sts = StartLoop(methodDesc, handle, !illicitScapaLoopHandled);

		illicitScapaLoopHandled = TRUE;
	}

	free(methodDesc);

	return sts;
}

int Replayer::StartLoop(char* callingMethod, SE_HANDLE *handle, BOOL enterLoop)
{
	return StartLoop(callingMethod, handle, enterLoop, autoResValue, bandValue, waitValue, pickerValue);
}

int Replayer::StartLoop(char* callingMethod, SE_HANDLE *handle, BOOL enterLoop, int autores, int bandwidth, int wait, int picker)
{
	int sts = REPLAYER_SUCCESS;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));

	sprintf(methodDesc, "%s::StartLoop(%s_LOOP)\0", callingMethod, enterLoop?"ENTER":"SKIP");

	if (loopyScript)
	{
		timers->Initialise();

		if (enterLoop)
			sts = SetRuntimeVars(methodDesc, handle, autores, bandwidth, wait, picker);
	}

	if (sts == REPLAYER_SUCCESS)
	{
		if ((sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RQ_BEGINLOOP, "S", enterLoop))) == REPLAYER_SUCCESS)
		{
			if (loopyScript)
			{
				SetScriptState(methodDesc, handle, (!loopyScript || enterLoop) ? SCRIPT_RUNNING : SCRIPT_FINALISING);

				logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Script %s", enterLoop?"iteration started":"finalising");
			}
			else
				logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Script iteration already started");
		}
	}

	free(methodDesc);

	return sts;
}

int Replayer::ScapaAutoEndLoop(char *callingMethod, Message *message, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	int totalWaitTime, totalRVWaitTime;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));

	sprintf(methodDesc, "%s::Script__ScapaAutoEndLoop\0", callingMethod);

	scriptReturnCode = 0;

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, message->UnpackMessage(handle, logger, logData, methodDesc, message->GetType(), "III", &scriptReturnCode, &totalWaitTime, &totalRVWaitTime))) == REPLAYER_SUCCESS)
	{
		if (loopyScript)
		{
			if (ValidateScriptState(methodDesc, handle, SCRIPT_RUNNING, scriptReturnCode==0?LOG_INFO:LOG_WARNING))
			{
				ScriptIterationCompleted(methodDesc, handle, scriptReturnCode, totalWaitTime, totalRVWaitTime);

				stopAllActiveTimers(methodDesc, handle, FALSE);	// Auto-terminated script timers are always marked as failures
				//stopAllActiveTimers(methodDesc, handle, scriptReturnCode == 0);

				SetScriptState(methodDesc, handle, SCRIPT_INITIALISING);
			}
		}
		else
		{
			char* msg = NULL;
			
			GetScriptReturnMessage(methodDesc, handle, scriptReturnCode, &msg);
			
			logger->Log(handle, scriptReturnCode==0?LOG_INFO:LOG_WARNING, 0, methodDesc, logData, "Received illicit ScapaAutoEndLoop (%s) - Ignored (TestComponent is configured for a non-looping Script)", msg);

			free(msg);
		}
	}

	free(methodDesc);

	return sts;
}

int Replayer::ScapaFinish(char *callingMethod, Message *message, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	int totalWaitTime, totalRVWaitTime;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));

	sprintf(methodDesc, "%s::Script__ScapaFinish\0", callingMethod);

	scriptReturnCode = 0;

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, message->UnpackMessage(handle, logger, logData, methodDesc, message->GetType(), "III", &scriptReturnCode, &totalWaitTime, &totalRVWaitTime))) == REPLAYER_SUCCESS)
	{
		if (loopyScript)
		{
			if ((sts = ValidateScriptState(methodDesc, handle, SCRIPT_FINALISING, LOG_ERROR) ? REPLAYER_SUCCESS : REPLAYER_ERROR) == REPLAYER_SUCCESS)
			{
				char* msg = NULL;
				GetScriptReturnMessage(methodDesc, handle, scriptReturnCode, &msg);
				logger->Log(handle, scriptReturnCode ? LOG_ERROR : LOG_INFO, 0, methodDesc, logData, "Script finalisation %s - %s", scriptReturnCode ? "failed" : "completed", msg);
				free(msg);
			}
			else
			{
				char *msg = NULL;
				char *desc = NULL;

				GetScriptReturnMessage(methodDesc, handle, scriptReturnCode, &msg);
				
				desc = (char*)malloc(sizeof(char) * (strlen(msg) + 256));
				sprintf(desc, "Received illicit ScapaFinish before %s (TestComponent is configured to expect a Script with a Scapa loop) (ScapaFinish %s)\0", GetScriptState(methodDesc, handle) == SCRIPT_INITIALISING ? "ScapaAutoBeginLoop" : "ScapaAutoEndLoop", msg);

				logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, desc);

				free(msg);
				free(desc);
			}
		}
		else
		{
			ScriptIterationCompleted(methodDesc, handle, scriptReturnCode, totalWaitTime, totalRVWaitTime);

			stopAllActiveTimers(methodDesc, handle, FALSE);	// Auto-terminated script timers are always marked as failures
			//stopAllActiveTimers(methodDesc, handle, scriptReturnCode == 0);
		}
	}

	SetScriptState(methodDesc, handle, SCRIPT_FINALISED);

	free(methodDesc);

	return sts;
}

int Replayer::ScapaStopScript(char *callingMethod, Message *message, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	int retVal, totalWaitTime, totalRVWaitTime;
	char *msg = NULL;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));

	sprintf(methodDesc, "%s::Script__ScapaStopScript\0", callingMethod);

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, message->UnpackMessage(handle, logger, logData, methodDesc, message->GetType(), "ZIII", &msg, &retVal, &totalWaitTime, &totalRVWaitTime))) == REPLAYER_SUCCESS)
	{
		char *rtnMsg = NULL;

		GetScriptReturnMessage(methodDesc, handle, retVal, &rtnMsg);

		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Script has requested its own termination - ScapaStopScript %s (%s)\0", rtnMsg, msg);

		if (!IsKeepAlive(methodDesc, handle, LOG_WARNING, TRUE))
		{
			sts = StopScript(methodDesc, handle, FALSE);

			ScriptIterationCompleted(methodDesc, handle, retVal, totalWaitTime, totalRVWaitTime);
		}

		free(rtnMsg);
	}

	SetScriptState(methodDesc, handle, SCRIPT_NOT_RUNNING);

	free(msg);
	free(methodDesc);

	return sts;

}

int Replayer::ScriptStopped(char *callingMethod, Message *message, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	int retVal;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));

	sprintf(methodDesc, "%s::ScriptStopped\0", callingMethod);

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, message->UnpackMessage(handle, logger, logData, methodDesc, message->GetType(), "I", &retVal))) == REPLAYER_SUCCESS)
	{
		if (!unmodifiedScript)
		{
			char *msg = NULL;

			GetScriptReturnMessage(methodDesc, handle, retVal, &msg);

			logger->Log(handle, retVal?LOG_ERROR:LOG_INFO, 0, methodDesc, logData, msg);

			free(msg);
		}
		else
			ScriptIterationCompleted(methodDesc, handle, retVal, 0, 0);
	}

	SetScriptState(methodDesc, handle, SCRIPT_NOT_RUNNING);

	free(methodDesc);

	return sts;
}

int Replayer::ScriptFailedByServer(char *callingMethod, Message *response, SE_HANDLE *handle)
{
	char *methodDesc = callingMethod;
	char *stMethodDesc = NULL;
	int sts = REPLAYER_ERROR;
	char* msg = NULL;

	if (logData->logLevel > LOG_VERBOSE)
	{
		stMethodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));	
		sprintf(stMethodDesc, "%s::ScriptFailedByServer\0", callingMethod);
		methodDesc = stMethodDesc;
	}

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, response->UnpackMessage(handle, logger, logData, methodDesc, response->GetType(), "Z", &msg))) == REPLAYER_SUCCESS)
		sts = ScriptFailure(methodDesc, handle, msg);

	free(msg);
	free(stMethodDesc);

	return sts;
}

int Replayer::ScriptFailure(char *methodDesc, SE_HANDLE *handle, char* msg)
{
	int sts = REPLAYER_SUCCESS;

	if (scriptFailureCount > 0)
	{
		if (maxScriptRecoveries < 0)
			logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "%s (Script recovery %d of INFINITE)\0", isValid(msg)?msg:"Script failure - No further information available", scriptFailureCount);
		else
			logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "%s (Script recovery %d of %d)\0", isValid(msg)?msg:"Script failure - No further information available", scriptFailureCount, maxScriptRecoveries);
	}
	else
		logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "%s\0", isValid(msg)?msg:"Script failure - No further information available");

	scriptFailureCount++;

	stopAllActiveTimers(methodDesc, handle, FALSE);

	if (isValid(scriptCleanupCommand))
		if ((sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RQ_SCRIPTCLEANUP, ""))) == REPLAYER_SUCCESS)
			sts = AwaitMessage(methodDesc, METAFRAME_AGENT_RS_SCRIPTCLEANUP, handle);

	SetScriptState(methodDesc, handle, SCRIPT_NOT_RUNNING);

	if (maxScriptRecoveries >= 0 && scriptFailureCount-1 >= maxScriptRecoveries)
	{
		char* reason = (char*)malloc(sizeof(char) * 64);

		sprintf(reason, "Max-Script-Recoveries (%d) reached\0", maxScriptRecoveries);

		AbandonSession(methodDesc, handle, reason, REPLAYER_ERROR);

		free(reason);
	}

	return sts;
}

/******************************************
 *	StillRunning
 *
 *	Queries the engine's 'sample' variable
 *	value, which should become zero only
 *	after the user initiates a test stop 
 ******************************************/
int Replayer::StillRunning(char *callingMethod, BOOL fromScript, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	int stillRunning = -1;
	int variableID = 9; // Hard-coded, but should be safe enough (until someone changes the lassie template !!!)
	SE_REFER result;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));

	sprintf(methodDesc, "%s::%s\0", callingMethod, fromScript ? "Script__ScapaStillRunning":"ServerAutoTestStopDetection");

	if (!IsKeepAlive(methodDesc, handle, fromScript?LOG_WARNING:LOG_VERBOSE, fromScript))
	{
		result.type = SE_INT_T;
		result.pvalue = &stillRunning;

		SE_VariableFetch(handle, *(SE_VARIABLE *)&variableID, &result);

		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sample Variable (id:%d) has value %d (%s)", variableID, stillRunning, stillRunning?"test is still running":"test-stop has been initiated");
	}

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, fromScript?METAFRAME_CLIENT_SCRIPT_RS_STILL_RUNNING:METAFRAME_CLIENT_RS_STILL_RUNNING, "S", stillRunning))) == REPLAYER_SUCCESS)
		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Test %s", stillRunning ? "is still running" : "has been stopped");

	free(methodDesc);

	return sts;
}

int Replayer::ScapaMsg(char *callingMethod, Message *response, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	short type;
	char *msg = NULL;
	int statVal;
	short isStatus;
	BOOL includeMethodDesc = logData->logLevel > LOG_INFO;

	sprintf(methodDesc, "\0");
	if (includeMethodDesc)
		sprintf(methodDesc, "%s::%s\0", callingMethod, "Script__ScapaMsg");

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, response->UnpackMessage(handle, logger, logData, methodDesc, response->GetType(), "SZIS", &type, &msg, &statVal, &isStatus))) == REPLAYER_SUCCESS)
	{
		if (statVal >= 100)
		{
			TCHAR  clientN[256];
			DWORD  bufCharCount = 256;

			if (includeMethodDesc)
				sprintf(methodDesc, "%s::Script__ScapaMsg2%s\0", callingMethod, isStatus?"Status":"");

			GetComputerName(clientN, &bufCharCount);

			statVal = statVal-100;

			if ((msg = (char*)realloc(msg, sizeof(char) * (strlen(msg) + strlen(clientN) + 32))))
			{
				char *clientString = (char*)malloc(sizeof(char) * (strlen(msg) + strlen(clientN) + 32));

				sprintf(clientString,"Client[%s] %s\0", clientN, msg);
				strcpy(msg, clientString);
				
				free(clientString);
			}
		}
		else if (isStatus && includeMethodDesc)
			sprintf(methodDesc, "%s::%s\0", callingMethod, "Script__ScapaMsgStatus");

		if (scriptListIndex > 0)
			logData->sli = scriptListIndex - 1;

		if(type == CMD_SUCCESS)
		{
			if (statVal >= 0 && statVal <= 3)
			{
				if (statVal == 1)
					logger->Log(handle, LOG_LOG_ERROR, 0, methodDesc, logData, "%s", msg);
				else if (statVal == 2)
					logger->Log(handle, LOG_LOG_WARNING, 0, methodDesc, logData, "%s", msg);
				else
					logger->Log(handle, LOG_LOG_INFO, 0, methodDesc, logData, "%s", msg);
			}
			else if (statVal == 99)
				logger->Log(handle, LOG_LOG, 0, methodDesc, logData, "ScreenDump - %s", msg);
			else
				logger->Log(handle, LOG_LOG, 0, methodDesc, logData, "StatusCode:[%d] - %s", statVal, msg);
		}
		else
			logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "%s", msg);

		logData->sli = -1;
	}

	free(msg);
	free(methodDesc);

	return sts;
}

int Replayer::ScapaTimer(char *callingMethod, Message *response, SE_HANDLE *handle)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	int sts = REPLAYER_ERROR;
	char* name = NULL;
	char* ds = NULL;
	int time;
	int wait;
	int failed;

	sprintf(methodDesc, "%s::Script__ScapaTimer\0", callingMethod);

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, response->UnpackMessage(handle, logger, logData, methodDesc, response->GetType(), "ZIIIZ", &name, &time, &wait, &failed, &ds))) == REPLAYER_SUCCESS)
	{
		sprintf(methodDesc, "%s::Script__ScapaTimer(%s)\0", callingMethod, time>=0 ? (failed?"FAIL":"FINISH"):"START");
		
		TraceTimer(methodDesc, name, time, wait, failed, 1, 1, ds, handle);

		timerFailCount += failed ? 1 : 0;
	}

	free(name);
	free(ds);
	free(methodDesc);

	return sts;
}

int Replayer::ScapaSetTimer(char *callingMethod, Message *response, SE_HANDLE *handle)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	int sts = REPLAYER_ERROR;
	char* name = NULL;
	char* ds = NULL;
	int time;
	int wait;

	sprintf(methodDesc, "%s::Script__ScapaSetTimer\0", callingMethod);

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, response->UnpackMessage(handle, logger, logData, methodDesc, response->GetType(), "ZIIZ", &name, &time, &wait, &ds))) == REPLAYER_SUCCESS)
	{
		int failed = time >= 0 ? 0 : 1;
		TraceTimer(methodDesc, name, abs(time), abs(wait), failed, 1, 0, ds, handle);
		timerFailCount += failed;
	}

	free(name);
	free(ds);
	free(methodDesc);

	return sts;
}

int Replayer::ScapaSetTimerDS(char *callingMethod, Message *response, SE_HANDLE *handle)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	int sts = REPLAYER_ERROR;
	char* name = NULL;
	char* ds = NULL;
	int time;
	int wait;

	sprintf(methodDesc, "%s::Script__ScapaSetTimerDS\0", callingMethod);

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, response->UnpackMessage(handle, logger, logData, methodDesc, response->GetType(), "ZIIZ", &name, &time, &wait, &ds))) == REPLAYER_SUCCESS)
	{
		int failed = time >= 0 ? 0 : 1;
		TraceTimer(methodDesc, name, abs(time), abs(wait), failed, 1, 0, ds, handle);
		timerFailCount += failed;
	}

	free(name);
	free(ds);
	free(methodDesc);

	return sts;
}

int Replayer::ScapaSetTimerClient(char *callingMethod, Message *response, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 48));
	char *timerName = NULL;
	char *actionString = NULL;
	
	sprintf(methodDesc, "%s::Script__ScapaTimerClient\0", callingMethod);

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, response->UnpackMessage(handle, logger, logData, methodDesc, response->GetType(), "ZZ", &timerName, &actionString))) == REPLAYER_SUCCESS)
	{
		if (!IsKeepAlive(methodDesc, handle, LOG_WARNING, TRUE))
		{
			int action = 0;
			char* actionDesc = NULL;
			char* ds = NULL;

			if (Timers::ParseActionString(actionString, &action, &actionDesc, &ds))
			{
				int timerIndex = MAX_TIMER;

				sprintf(methodDesc, "%s::Script__ScapaTimerClient(%s)\0", callingMethod, actionDesc);

				if (action == BBEXTERN_RQ_TIMER_START || action == BBEXTERN_RQ_TIMER_START_DS)
				{
					if ((timerIndex = timers->StartTimer(methodDesc, logger, logData, handle, timerName, ds)) < MAX_TIMER)
						TraceTimer(methodDesc, timerName, -1, 0, 0, 1, 1, ds, handle);
				}
				else if (action == BBEXTERN_RQ_TIMER_FINISH)
				{
					if ((timerIndex = timers->FinishTimer(methodDesc, logger, logData, handle, timerName, TRUE)) < MAX_TIMER)
					{
						TraceTimer(methodDesc, timerName, (int)timers->GetTimerTime(timerIndex), (int)timers->GetTimerWait(timerIndex), 0, 1, 1, timers->GetTimerDS(timerIndex), handle);
						timers->Initialise(timerIndex);
					}
				}
				else if (action == BBEXTERN_RQ_TIMER_FAIL)
				{
					if ((timerIndex = timers->FinishTimer(methodDesc, logger, logData, handle, timerName, FALSE)) < MAX_TIMER)
					{
						TraceTimer(methodDesc, timerName, (int)timers->GetTimerTime(timerIndex), (int)timers->GetTimerWait(timerIndex), 1, 1, 1, timers->GetTimerDS(timerIndex), handle);
						timers->Initialise(timerIndex);

						timerFailCount += 1;
					}
				}
				else if (action == BBEXTERN_RQ_TIMER_ABORT)
				{
					if ((timerIndex = timers->DeleteTimer(methodDesc, logger, logData, handle, timerName)) < MAX_TIMER)
						timers->LogTimer(methodDesc, logger, logData, handle, action, timerName, NULL, -1, -1);
				}
				else if (action == BBEXTERN_RQ_TIMER_PAUSE)
				{
					if ((timerIndex = timers->PauseTimer(methodDesc, logger, logData, handle, timerName)) < MAX_TIMER)
						timers->LogTimerAction(methodDesc, logger, logData, handle, timerIndex, action);
				}
				else if (action == BBEXTERN_RQ_TIMER_RESUME)
				{
					if ((timerIndex = timers->ResumeTimer(methodDesc, logger, logData, handle, timerName)) < MAX_TIMER)
						timers->LogTimerAction(methodDesc, logger, logData, handle, timerIndex, action);
				}
				else
					logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Timer:[%s] - Invalid timer action string:[%s]", timerName, actionString);
			}
			else
				logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Timer:[%s] - Invalid timer action string:[%s]", timerName, actionString);

			free(actionDesc);
			free(ds);
		}
	}

	free(timerName);
	free(actionString);
	free(methodDesc);

	return sts;
}

void Replayer::TraceTimer(char *methodDesc, char *name, int time, int wait, int failed, int scriptBased, int eventBased, char *ds, SE_HANDLE *handle)
{
	if (wait >= 0)
	{
		Timers::LogTimer(methodDesc, logger, logData, handle, (time>=0?(failed?BBEXTERN_RQ_TIMER_FAIL:0):BBEXTERN_RQ_TIMER_START), name, ds, time, wait);

		if (!IsKeepAlive(methodDesc, handle, LOG_WARNING, TRUE))
		{
			if (IsEngineUtilsLoaded(methodDesc, handle, LOG_WARNING))
			{
				if (isValid(ds))
					SE_TraceSSTimerDS(handle, name, time, wait, failed, eventBased, scriptBased ? scriptListIndex - 1 : -99, ds);
				else
					SE_TraceSSTimer(handle, name, time, wait, failed, eventBased, scriptBased ? scriptListIndex - 1 : -99);

				logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Trace succeeded");
			}
		}
	}
	else
		Timers::LogTimer(methodDesc, logger, logData, handle, BBEXTERN_RQ_TIMER_ABORT, name, ds, time, wait);
}

int Replayer::ScapaRendezvous(char *callingMethod, Message *response, SE_HANDLE *handle, BOOL honour)
{
	int sts = REPLAYER_ERROR;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	short id;
	int sleep;
	
	sprintf(methodDesc, "%s::Script__ScapaRendezvous\0", callingMethod);

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, response->UnpackMessage(handle, logger, logData, methodDesc, response->GetType(), "SI", &id, &sleep))) == REPLAYER_SUCCESS)
	{
		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "ID:[%d], Sleep:[%d ms]", id, sleep);
		
		if (sleep > 0)
		{
			if (honour)
			{
				logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Sleeping for %d ms", sleep);
				Sleep(sleep);
			}
			else
				logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Sleep:[%d ms] ignored - Script has been timed-out by client", sleep);
		}

		sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RS_RV, "S", id));
	}

	free(methodDesc);

	return sts;
}

int Replayer::ScapaGetLocalString(char *callingMethod, Message *response, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));

	sprintf(methodDesc, "%s::Script__ScapaGetLocalString\0", callingMethod);

	if (!IsKeepAlive(methodDesc, handle, LOG_WARNING, TRUE))
	{
		if (IsEngineUtilsLoaded(methodDesc, handle, LOG_WARNING))
		{
			char *group = NULL;
			char *param = NULL;
			char *type = NULL;
			int maxVar;

			if ((sts = HandleMessageCode(methodDesc, handle, FALSE, response->UnpackMessage(handle, logger, logData, methodDesc, response->GetType(), "ZZZI", &group, &param, &type, &maxVar))) == REPLAYER_SUCCESS)
			{
				int val;

				if (_stricmp(type, "index") == 0)
				{	
					SE_GetPickerIndex(handle, &val);
				}
				else if (_stricmp(type, "uniform") == 0)
				{	
					SE_GetPickerUniform(handle, &val, maxVar);
				}
				else if (_stricmp(type, "task_sequential") == 0)
				{	
					SE_GetPickerSequential(handle, &val, pickerValue);
				}
				else if (_stricmp(type, "test_sequential") == 0)
				{
					SE_GetPickerSequential(handle, &val, PICKER_TEST_SEQUENTIAL);
				}
				else
				{
					logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Unknown Picker type [%s]. Index Picker used instead.", type);
					SE_GetPickerIndex(handle, &val);
				}

				if ((sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RQ_SETPICKER, "ZZI", group, param, val))) == REPLAYER_SUCCESS)
					logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "GroupName:[%s], ParameterName:[%s], PickerType:[%s], PickerValue:[%d]", group, param, type, val);
			}

			free(group);
			free(param);
			free(type);
		}
		else
			sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RQ_SETPICKER, "ZZI", "", "", -1));
	}
	else
		sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RQ_SETPICKER, "ZZI", "", "", -1));

	free(methodDesc);

	return sts;
}

int Replayer::ScapaGetClientHostName(char *callingMethod, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 48));
	TCHAR name[256];
	DWORD size = 256;
	
	sprintf(methodDesc, "%s::Script__ScapaGetClientHostName\0", callingMethod);

	GetComputerName(name, &size);

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RS_GETCLIENTHOSTNAME, "Z", name))) == REPLAYER_SUCCESS)
		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "HostName:[%s]", name);

	free(methodDesc);

	return sts;
}

int Replayer::ScapaGetClientPID(char *callingMethod, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));

	sprintf(methodDesc, "%s::Script__ScapaGetClientPID\0", callingMethod);

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RS_GETCLIENTPID, "I", sessionClientPID))) == REPLAYER_SUCCESS)
		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "ClientPID:[%d]", sessionClientPID);

	free(methodDesc);

	return sts;
}

int Replayer::ScapaGetClientAgentID(char *callingMethod, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 48));

	sprintf(methodDesc, "%s::Script__ScapaGetClientAgentID\0", callingMethod);

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RS_GETCLIENTAGENTID, "I", logData->user))) == REPLAYER_SUCCESS)
		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "ClientAgentID:[%d]", logData->user);

	free(methodDesc);

	return sts;
}

int Replayer::ScapaRunClientCommand(char *callingMethod, Message *response, SE_HANDLE *handle, BOOL honour)
{
	int sts = REPLAYER_ERROR;
	char* cmd = NULL;
	short wait = 0;
	int timeout = 0;
	char* errorMsg = NULL;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 48));

	sprintf(methodDesc, "%s::Script__ScapaRunClientCommand\0", callingMethod);

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, response->UnpackMessage(handle, logger, logData, methodDesc, response->GetType(), "ZSI", &cmd, &wait, &timeout))) == REPLAYER_SUCCESS)
	{
		char timeoutValDesc[16];

		if (timeout > 0 && timeout < INFINITE)
			sprintf(timeoutValDesc, "%d ms\0", timeout);
		else
			sprintf(timeoutValDesc, "INFINITE\0");

		logger->Log(handle, honour?LOG_INFO:LOG_WARNING, 0, methodDesc, logData, "Command %s %s - Cmd:[%s], Wait:[%s], Timeout:[%s]%s", wait?"execution":"launch", honour?"started":"ignored", cmd, wait?"TRUE":"FALSE", timeoutValDesc, honour?"":" - Script has been timed-out by client");
		
		if (honour)
		{
			DWORD exitCode = 0;

			CmdUtil::RunWaitKillCommand(handle, logger, logData, methodDesc, cmd, cmd, "command", wait!=0, timeout, "Script-Defined-Timeout", &errorMsg, &exitCode);

			if (isValid(errorMsg))
				logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Command %s failed - Cmd:[%s], Wait:[%s], Timeout:[%s] - %s", wait?"execution":"launch", cmd, wait?"TRUE":"FALSE", timeoutValDesc, errorMsg);
			else
				logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Command %s succeeded - Cmd:[%s], Wait:[%s], Timeout:[%s]", wait?"execution":"launch", cmd, wait?"TRUE":"FALSE", timeoutValDesc);
		}
		else
		{
			errorMsg = (char*)malloc(sizeof(char) * 64);
			sprintf(errorMsg, "Function abandoned - Script has been timed-out by client\0");
		}

		sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RS_RUNCLIENTCOMMAND, "Z", denull(errorMsg)));
	}

	free(cmd);
	free(errorMsg);
	free(methodDesc);

	return sts;
}

int Replayer::ScapaSetVerdict(char *callingMethod, Message *response, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	char *verdict = NULL;
	char *desc = NULL;
	char *options = NULL;
	char *fileName = NULL;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));

	sprintf(methodDesc, "%s::Script__ScapaSetVerdict\0", callingMethod);

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, response->UnpackMessage(handle, logger, logData, methodDesc, response->GetType(), "ZZZZ", &verdict, &desc, &options, &fileName))) == REPLAYER_SUCCESS)
	{
		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Verdict:[%s], Description:[%s], Options:[%s], Screendump:[%s] - NB Scapa scripting api function; ScapaSetVerdict is not currently fully functioning - (TPP no longer creates TPTP .execution results files in which to store verdicts)", verdict, desc, options, fileName);

		if (!IsKeepAlive(methodDesc, handle, LOG_WARNING, TRUE))
		{
			char *bmpFile = NULL;

			if (strstr(_strupr(options), "SCREENDUMP"))
			{
				char* f = fileName;

				if (!localScript)
				{
					f = "temp.bmp";

					if (PullFile(methodDesc, handle, fileName, f) == REPLAYER_SUCCESS)
						f = NULL;
				}

				if (f)
				{
					int len;

					if ((bmpFile = FileUtil::readFile(f, &len)) == NULL)
						logger->Log(handle, LOG_WARNING, GetLastError(), methodDesc, logData, "Failed to read screendump data from file:[%s]).", f);

					if (!localScript)
						DeleteFile(f);
				}
			}

			if (!bmpFile)
			{
				bmpFile = (char*)malloc(sizeof(char));
				sprintf(bmpFile, "\0");
			}

			SE_TraceVerdict(handle, verdict, desc, bmpFile, 0);

			sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, 0, NULL, LOG_ERROR, METAFRAME_CLIENT_RS_VERDICT, "Z", fileName));

			free(bmpFile);
		}
	}

	free(verdict);
	free(desc);
	free(options);
	free(fileName);
	free(methodDesc);

	return sts;
}

int Replayer::ScapaPullFile(char *callingMethod, Message *response, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char *content = NULL;
	char *destFile = NULL;
	short result;

	sprintf(methodDesc, "%s::ScapaPullFile\0", callingMethod);

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, response->UnpackMessage(handle, logger, logData, methodDesc, response->GetType(), "SZZ", &result, &content, &destFile))) == REPLAYER_SUCCESS)
	{
		if(result == CMD_SUCCESS)
		{
			sts = REPLAYER_WARNING;

			if (isValid(destFile))
			{
				if (FileUtil::checkFilePath(destFile) == 0)
				{
					if (FileUtil::hexToFile(content, destFile) == 0)
						sts = REPLAYER_SUCCESS;
					else
						logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Pulled file contents is not valid hex-encoded data");
				}
				else
					logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Local 'destination' file (%s) is not a valid or accessible file path", destFile);
			}
			else
				logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "No local 'destination' file specified");
		}
		else
			logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Server error message:[%s]", content);
	}
	
	free(content);
	free(destFile);
	free(methodDesc);

	return sts;
}

int Replayer::ScapaStopTest(char *callingMethod, Message *response, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	char* msg = NULL;
	int retval = 0;

	sprintf(methodDesc, "%s::Script__ScapaStopTest\0", callingMethod);

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, response->UnpackMessage(handle, logger, logData, methodDesc, response->GetType(), "ZI", &msg, &retval))) == REPLAYER_SUCCESS)
	{
		char *rtnMsg = NULL;

		GetScriptReturnMessage(methodDesc, handle, retval, &rtnMsg);

		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Stop test requested by script - ScapaStopTest %s", rtnMsg);

		if (!IsKeepAlive(methodDesc, handle, LOG_WARNING, TRUE))
			StopTest(methodDesc, handle);

		free(rtnMsg);
	}

	free(msg);

	free(methodDesc);

	return sts;
}

int Replayer::ScapaTraceStats(char *callingMethod, Message *response, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	char* report = NULL;
	int duration;
	char* dcType = NULL;
	int sampleIndex;
	
	sprintf(methodDesc, "%s::Script__ScapaTraceStats\0", callingMethod);

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, response->UnpackMessage(handle, logger, logData, methodDesc, response->GetType(), "ZIZI", &report, &duration, &dcType, &sampleIndex))) == REPLAYER_SUCCESS)
	{
		if (!IsKeepAlive(methodDesc, handle, LOG_WARNING, TRUE))
		{
			if (IsEngineUtilsLoaded(methodDesc, handle, LOG_WARNING))
			{
				if (isValid(dcType))
				{
					if (isValid(report))
					{
						int i = 0;
						BOOL found = FALSE;

						SE_TraceStats(handle, report, duration, dcType, sampleIndex, scriptListIndex - 1);	// Send the stats report back through the engine (to the TestController).

						// Next, we keep our own little cache of all unique dcTypes we encounter, so, if the session/metagent fails, we can destroy their corresponding objects in the TestController.

						while (!found && i < dataCollectorTypesCount)
							if (!(found = (strcmp(dcType, dataCollectorTypes[i]) == 0)))
								i++;

						if (found)
						{
							if (duration == -99)
							{
								// Script/Metagent has cleanly de-registered (deactivated) a dcType (and so destroyed the agent's counterpart in the TestController), as it should.
								
								dataCollectorTypeRegistereds[i] = FALSE;
								
								logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "De-registered existing data-collector-type '%s' in slot %d", dataCollectorTypes[i], i);
							}
							else if (!dataCollectorTypeRegistereds[i])
							{
								// Script/Metagent has re-registered (reactivated) a known dcType (as part of a script recovery).

								dataCollectorTypeRegistereds[i] = TRUE;
								
								logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Re-registered existing data-collector-type '%s' in slot %d", dataCollectorTypes[i], i);
							}
						}
						else
						{
							// Script has registered a new dcType, so add it to our cache 

							dataCollectorTypesCount = i + 1;
							dataCollectorTypes = (char**)realloc(dataCollectorTypes, sizeof(char*) * dataCollectorTypesCount);	// Extend our agents list size by one (add a new char* slot)
							dataCollectorTypes[i] = (char*)malloc(strlen(dcType) + 1);											// Allocate memory to the slot
							sprintf(dataCollectorTypes[i], "%s\0", dcType);														// Write the dcType into the slot

							// Agents can be registered/deregistered over time, so keep track of the state for each in a matching array of booleans. 
							dataCollectorTypeRegistereds = (BOOL*)realloc(dataCollectorTypeRegistereds, sizeof(BOOL) * dataCollectorTypesCount);
							dataCollectorTypeRegistereds[i] = TRUE;

							logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Registered new data-collector-type '%s' in slot %d", dataCollectorTypes[i], i);
						}

						logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Data-Collector-Type:[%s], SampleIndex:[%d], Duration:[%d], Report:[%s]", dcType, sampleIndex, duration, report);
					}
					else
						logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Data-collection report is empty. No data sent.");
				}
				else
					logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Data-Collector-Type is invalid (empty string)");
			}
		}
	}

	free(report);
	free(dcType);

	free(methodDesc);

	return sts;
}

void Replayer::gunzip(SE_HANDLE* handle, char* methodDesc, Logger* logger, LoggerUser* logData, unsigned char* body, int size)
{
	int probablyGZipped = (int)(unsigned char)body[0] == 31 && (int)(unsigned char)body[1] == 139; // These are signature bytes within gunzip compressed byte arrays. Its not guaranteed, but we can be fairly certain its not plain text.
	unsigned int buffSize = size * 5;	// Guess the initial size of uncompressed data buffer as 5 x compressed data size. 
	char* unzipped = NULL;
	BOOL done = FALSE;
	unsigned int originalBuffSize = buffSize;

	unzipped = (char*)realloc(unzipped, sizeof(char) * buffSize);
	memset(unzipped, 0, buffSize);

	if (Gunzip((const char*)body, unzipped, size, &buffSize))
	{
		done = TRUE;	// Worked first time.
	}
	else if (buffSize > originalBuffSize)
	{
		// We need to expand the buffer and try again.

		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Function Gunzip() failed with 'buffer too small' error. Expanding buffer from %d to %d and retrying...", originalBuffSize, buffSize);

		unzipped = (char*)realloc(unzipped, sizeof(char) * buffSize);
		memset(unzipped, 0, buffSize);

		done = Gunzip((const char*)body, unzipped, size, &buffSize);
	}

	if (done)
	{
		// Note: buffSize from Gunzip includes the terminating null character
		logger->Log(handle, LOG_LOG, 0, methodDesc, logData, "Successfully gunzipped response body. Original size:[%d], new size:[%d]", size, buffSize);
		logger->Log(handle, LOG_LOG, 0, methodDesc, logData, unzipped);

	}
	else
	{
		if (probablyGZipped)
			logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Failed to gunzip response body, length:[%d]. Function: Gunzip() failed unexpectedly. Required capacity: %d", size, buffSize);
		else
			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to gunzip response body, length:[%d]. Function: Gunzip() failed, although since first two bytes of body content (%X,%X) do not match gzip signature bytes (1f, 8b), it probably never was gzipped, or has been somehow gunzipped already", size, (unsigned char)body[0], (unsigned char)body[1]);
	}
}

void Replayer::SynchTransportAgentRegistry(char* methodDesc, SE_HANDLE* handle, int transportAgentId, int mode)
{
	int i = 0;
	BOOL found = FALSE;

	// Next, we keep our own little cache of all unique dcTypes we encounter, so, if the session/metagent fails, we can destroy their corresponding objects in the TestController.

	while (!found && i < transportAgentsCount)
		if (!(found = (transportAgentId == transportAgents[i])))
			i++;

	if (found)
	{
		if (mode == 0) // Destroy (de-register)
		{
			// Script/Metagent has cleanly de-registered (deactivated) a TransportAgent (and so destroyed the agent's counterpart in the TestController), as it should.

			transportAgentRegistereds[i] = FALSE;

			logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "De-registered TransportAgent#%d in slot %d", transportAgents[i], i);
		}
		else if (!transportAgentRegistereds[i])
		{
			// Script/Metagent has re-registered (reactivated) a known TransportAgent (as part of a script recovery).

			transportAgentRegistereds[i] = TRUE;

			logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Re-registered TransportAgent#%d in slot %d", transportAgents[i], i);
		}
	}
	else if (mode == 1) // Create (register)
	{
		// Script has registered a new TransportAgent, so add it to our cache of TransportAgent ids 

		transportAgentsCount = i + 1;
		transportAgents = (int*)realloc(transportAgents, sizeof(int) * transportAgentsCount);	// Extend our agents list size by one (add a new int slot)
		transportAgents[i] = transportAgentId;													// Write the transport agent id into the slot

		// Agents can be registered/deregistered over time, so keep track of the state for each in a matching array of booleans. 
		transportAgentRegistereds = (BOOL*)realloc(transportAgentRegistereds, sizeof(BOOL) * transportAgentsCount);
		transportAgentRegistereds[i] = TRUE;

		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Registered TransportAgent#%d in slot %d", transportAgents[i], i);
	}
}

int Replayer::ManageAgent(char *callingMethod, Message *response, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 56));
	int transportAgentId;
	int mode;
	char* config = NULL;

	sprintf(methodDesc, "%s::TransportAgent#?__ManageAgent\0", callingMethod);

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, response->UnpackMessage(handle, logger, logData, methodDesc, response->GetType(), "IIZ", &transportAgentId, &mode, &config))) == REPLAYER_SUCCESS)
	{
		sprintf(methodDesc, "%s::TransportAgent#%d__ManageAgent\0", callingMethod, transportAgentId);

		if (!IsKeepAlive(methodDesc, handle, LOG_WARNING, TRUE))
			if (IsEngineUtilsLoaded(methodDesc, handle, LOG_WARNING))
			{
				SE_ManageAgent(handle, transportAgentId, mode, config);						// Send the agent management request through the engine (to the TestController).

				SynchTransportAgentRegistry(methodDesc, handle, transportAgentId, mode);	// Keep our own little cache of TransportAgent ids up to date.

				if (mode == 0)
					logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Sent 'Transport-Agent-Destroy' request to TestController");
				else if (mode == 1)
					logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Sent 'Transport-Agent-Create' request to TestController - Config:[%s]", config);
				else if (mode == 2)
					logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Sent 'Transport-Agent-Set-Property' request to TestController - Config:[%s]", config);
				else
					logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Sent 'Transport-Agent-SetMode=%d' (unknown mode) request to TestController - Config:[%s]", mode, config);
			}
	}

	free(config);
	free(methodDesc);

	return sts;
}

int Replayer::TransportData(char *callingMethod, Message *response, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 56));
	int transportAgentId;
	unsigned char* report = NULL;
	int size = 0;
	int lastChunk = FALSE;
	int binary = FALSE;

	sprintf(methodDesc, "%s::TransportAgent#?__TransportData\0", callingMethod);

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, response->UnpackMessage(handle, logger, logData, methodDesc, response->GetType(), "IBII", &transportAgentId, &size, &report, &lastChunk, &binary))) == REPLAYER_SUCCESS)
	{
		sprintf(methodDesc, "%s::TransportAgent#%d__TransportData\0", callingMethod, transportAgentId);

		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Received %d bytes%s", size, binary ? " (binary data)" : " (string data)");

		if (!IsKeepAlive(methodDesc, handle, LOG_WARNING, TRUE))
		{
			if (IsEngineUtilsLoaded(methodDesc, handle, LOG_WARNING))
			{
				if (size)
				{
					SE_Transport(handle, transportAgentId, size, report, lastChunk, binary);		// Send the stats report through the engine (to the TestController).

					SynchTransportAgentRegistry(methodDesc, handle, transportAgentId, 1);	// Keep our own little cache of TransportAgent ids up to date.

					logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Transported %d bytes to TestController", size);
				}
				else
					logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "No data to transport.");
			}
		}
	}

	free(report);

	free(methodDesc);

	return sts;
}

int Replayer::SetRuntimeVars(char *callingMethod, SE_HANDLE *handle, int autores, int band, int wait, int picker)
{
	int sts = REPLAYER_SUCCESS;

	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));

	sprintf(methodDesc, "%s::SetRuntimeVars\0", callingMethod);

	pickerValue = picker;
	logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Picker:[%d]", pickerValue);

	if (wait != waitValue)
	{
		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Update Script-WaitTime-Multiplier from:[%d] to:[%d]", waitValue, wait);

		waitValue = wait;

		if ((sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RQ_SETWAIT, "I", waitValue))) == REPLAYER_SUCCESS)
			sts = AwaitMessage(methodDesc, METAFRAME_AGENT_RS_SETWAIT, handle);
	}
	else
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Script-WaitTime-Multiplier:[%d] - unchanged", waitValue);

	if (sts == REPLAYER_SUCCESS)	
	{
		if (band != bandValue)
		{
			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Update Simulated-Bandwidth-Throttle from:[%d] to:[%d] - Ignored - Simulated-Bandwidth-Throttle not supported", bandValue, band);
			
			bandValue = band;

			//if ((sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RQ_SET_THROTTLE, "I", bandValue))) == REPLAYER_SUCCESS)
			//	sts = AwaitMessage(methodDesc, METAFRAME_AGENT_RS_SET_THROTTLE, handle);
		}
		else
		{
			//logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Simulated-Bandwidth-Throttle:[%d] - unchanged", bandValue);
		}

		if (sts == REPLAYER_SUCCESS)
		{
			if ((blAutores = autores != autoResValue))
			{
				logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Update AutoResonate from:[%d] to:[%d] - Ignored - AutoResonate not supported", autoResValue, autores);
				
				autoResValue = autores;

				/*
				if(autoResValue == -int(2147483648))
					logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Changing AutoResonate to OFF, with 0 ms additional network latency");
				else if(autoResValue <0)
					logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Changing AutoResonate to OFF, with %d ms additional network latency", autoResValue*-1);
				else
					logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Changing AutoResonate to ON, with %d ms additional network latency", autoResValue);

				if ((sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RQ_SETRESONATE, "I", autoResValue))) == REPLAYER_SUCCESS)
					sts = AwaitMessage(methodDesc, METAFRAME_AGENT_RS_SETRESONATE, handle);
				*/
			}
			else
			{
				//logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "AutoResonate:[%d] - unchanged", autoResValue);
			}
		}
	}

	free(methodDesc);

	return sts;
}

int Replayer::ScapaDecrypt(char *callingMethod, Message *message, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;
	char* key = NULL;
	char* encrypted = NULL;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));

	sprintf(methodDesc, "%s::ScapaDecrypt\0", callingMethod);

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, message->UnpackMessage(handle, logger, logData, methodDesc, message->GetType(), "ZZ", &key, &encrypted))) == REPLAYER_SUCCESS)
	{
		unsigned int sz = strlen(encrypted) + 1;
		char* decrypted = (char*)malloc(sz);
		char* errMsg = NULL;
		int responseType = METAFRAME_CLIENT_RS_DECRYPT;
		
		if (message->GetType() == METAFRAME_AGENT_RQ_DECRYPT_LOCALSTRING)
			responseType = METAFRAME_CLIENT_RS_DECRYPT_LOCALSTRING;

		memset(decrypted, 0, sz);

		if (sz > 1)
		{
			int errId = 0;
			int errMsgLen = 0;
			int iKey = 0;

			if (ShCacheKey(key, NULL, &iKey, &errId, &errMsgLen) == 0)	// We expect/require the keys to be have already been cached (by ThinClientSetScriptCryptKeys)
			{
				if (iKey >= 0)
				{
					if (ShOut(iKey, encrypted, decrypted, &sz, &errId, &errMsgLen) == 0)
					{
						// Success
					}
					else
					{
						errMsg = (char*)malloc(errMsgLen + 1);
						GetErrorMessage(errId, errMsg, (unsigned int*)&errMsgLen);
					}
				}
				else
				{
					errMsg = (char*)malloc(strlen(key) + 24);
					sprintf(errMsg, "Key '%s' not found", key);
				}
			}
			else
			{
				errMsg = (char*)malloc(errMsgLen + 1);
				GetErrorMessage(errId, errMsg, (unsigned int*)&errMsgLen);
			}

			if (errMsg)
				logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Decryption Failed - %s", errMsg);
		}

		sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(writeChannel, handle, logger, logData, methodDesc, 0, NULL, LOG_ERROR, responseType, "ZZ", decrypted, errMsg==NULL?"": errMsg));

		free(decrypted);
		free(errMsg);
	}

	free(encrypted);
	free(key);
	free(methodDesc);
	
	return sts;
}

int Replayer::StandardResponse(char *methodDesc, Message *message, SE_HANDLE *handle, BOOL log)
{
	int sts = REPLAYER_ERROR;
	short result;
	char* text = NULL;

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, message->UnpackMessage(handle, logger, logData, methodDesc, message->GetType(), "SZ", &result, &text))) == REPLAYER_SUCCESS)
	{
		if((sts = result == CMD_SUCCESS ? REPLAYER_SUCCESS : REPLAYER_WARNING) == REPLAYER_SUCCESS)
		{
			if (log && text && strlen(text))
				logger->Log(handle, LOG_LOG, 0, methodDesc, logData, text);
		}
		else
			logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Server error message:[%s]", text);
	}

	free(text);

	return sts;
}

void Replayer::GetScriptReturnMessage(char *methodDesc, SE_HANDLE *handle, int returnCode, char **msg)
{
	char tmpDesc[32];

	if(returnCode == 0)
		sprintf(tmpDesc, "Success\0");
	else
		sprintf(tmpDesc, "Script-defined failure code\0");

	*msg = (char*)realloc(*msg, sizeof(char) * ((strlen(tmpDesc) + 48)));

	sprintf(*msg, "Script-Return-Code:[%d - %s]\0", returnCode, tmpDesc);
}

void Replayer::ScriptIterationCompleted(char*methodDesc, SE_HANDLE *handle, int returnCode, int totalWaitTime, int totalRVWaitTime)
{
	char *msg = NULL;

	scriptFailureCount = 0;

	GetScriptReturnMessage(methodDesc, handle, returnCode, &msg);

	logger->Log(handle, returnCode?LOG_ERROR:LOG_INFO, 0, methodDesc, logData, "Script iteration %s - %s", returnCode?"failed":"completed", msg);

	totalWaitTime += totalRVWaitTime;

	if (totalWaitTime)
	{
		if (!IsKeepAlive(methodDesc, handle, LOG_ERROR, FALSE))
		{
			if (IsEngineUtilsLoaded(methodDesc, handle, LOG_WARNING))
			{
				SE_TraceSleepTime(handle, totalWaitTime);
				
				logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Traced Task wait time: %d ms", totalWaitTime);
			}
		}
	}

	free(msg);
}

BOOL Replayer::IsKeepAlive(char* methodDesc, SE_HANDLE *handle, int onKeepAlive, BOOL fromScript)
{
	BOOL isKeepAlive = handle == NULL;

	if (isKeepAlive)
	{
		if (fromScript)
			logger->Log(handle, onKeepAlive, 0, methodDesc, logData, "Script function encountered outwith test-user-managed script execution (KeepAlive) - Script is 'initialising' (between ScapaStart and ScapaAutoBeginLoop) or 're-initialising' (between ScapaAutoEndLoop and ScapaAutoBeginLoop)");
		else
			logger->Log(handle, onKeepAlive, 0, methodDesc, logData, "Server function encountered outwith test-user-managed server interaction (KeepAlive)");
	}

	return isKeepAlive;
}

BOOL Replayer::IsEngineUtilsLoaded(char* methodDesc, SE_HANDLE *handle, int onNotLoaded)
{
	if (!replayerEngineUtilsLoaded)
		logger->Log(handle, onNotLoaded, 0, methodDesc, logData, "EngineUtils library not loaded");

	return replayerEngineUtilsLoaded;
}

void Replayer::stopAllActiveTimers(char* callingMethod, SE_HANDLE *handle, BOOL success)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 36));
	char *name = NULL;
	LONGLONG time = 0;
	LONGLONG wait = 0;

	sprintf(methodDesc, "%s::%sAllActiveTimers\0", callingMethod, success ? "Finish" : "Fail");

	for (int timerIndex = 0; timerIndex < MAX_TIMER; timerIndex++)
	{
		if ((name = timers->GetTimerName(timerIndex)) != NULL && strcmp(name, ""))
		{
			if (timers->FinishTimer(methodDesc, logger, logData, NULL, name, success) == timerIndex)
			{
				time = timers->GetTimerTime(timerIndex);

				if (time >= 0 && time <= MAXINT)
				{
					wait = timers->GetTimerWait(timerIndex);

					if (wait >= 0 && wait <= MAXINT)
					{
						if (time >= wait)
						{
							TraceTimer(methodDesc, name, (int)time, (int)wait, success ? 0 : 1, 1, 1, timers->GetTimerDS(timerIndex), handle);
						}
						else
							logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Cannot %s Timer:[%s] - Time:[%ll] cannot be less than Wait:[%ll]", success ? "finish" : "fail", name, time, wait);
					}
					else
						logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Cannot %s Timer:[%s] - Invalid Wait:[%ll]", success ? "finish" : "fail", name, wait);
				}
				else
					logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Cannot %s Timer:[%s] - Invalid Time:[%ll]", success ? "finish" : "fail", name, time);
			}

			timers->Initialise(timerIndex);
		}
	}

	free(methodDesc);
}

/*
void Replayer::TerminateScript(char *methodDesc, char* msg, SE_HANDLE *handle)
{
	SendFinishRequest(handle, methodDesc, FALSE);

	scriptDied = TRUE;
	
	scriptFailureCount++;

	if (scriptFailureCount > 1)
		logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Script terminated (Script recovery %d of %d) - %s\0", scriptFailureCount-1, maxScriptRetries, msg);
	else
		logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Script terminated - %s\0", msg);
}
*/

