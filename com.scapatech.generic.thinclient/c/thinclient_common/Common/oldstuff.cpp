#include "repagent.hpp"

void MetaFrameAgent::RunScript()
{
	char methodDesc[] = "RunScript";
	char *errMsg = (char*)malloc(sizeof(char) * 48);

	sprintf(errMsg, "\0");

	if(executeCommand && strlen(executeCommand))
	{
		GetScriptForIndex(executeCommand, &currentScriptCmd);

		if (currentScriptCmd)
		{
			STARTUPINFO si;

			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Extracted script command index:%d:[%s] from command list:[%s]", scriptCmdIndex, currentScriptCmd, executeCommand);

			memset(&si, 0, sizeof(si));
			si.cb = sizeof(si);

			if (CreateProcess(NULL, currentScriptCmd, NULL, NULL, TRUE, CREATE_DEFAULT_ERROR_MODE, NULL, NULL, &si, &scriptCmdProcess))
			{
				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Launched Script - CreateProcess(%s) succeeded. New process PID:[%d]", currentScriptCmd, scriptCmdProcess.dwProcessId);

				if(unModScript)
				{
					channelConnected = commonAgent.SendToClient(methodDesc, commonAgent.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_STARTSCRIPT, "SZ", CMD_SUCCESS, "") == COMMON_AGENT_SUCCESS;
				}
				else
				{
					int timeoutRemains = scriptScapaStartTimeout;

					if ((scriptPipeConnected = AwaitPipeClientConnection(methodDesc, NULL, logger, logData, scriptChannel->handle, SCRIPT_DESC, &timeoutRemains, "Script Startup Timeout")))
					{
						/*
						if ((scriptConnected = AwaitScriptMessage(methodDesc, BBEXTERN_RQ_START, scriptScapaStartTimeout, "Script Startup Timeout") == COMMON_AGENT_SUCCESS))
						{
							if (loopyScript)
							{
								while (scriptConnected && (scriptConnected = AwaitScriptMessage(methodDesc, BBEXTERN_RQ_AUTOBEGINLOOP, scriptScapaAutoBeginLoopTimeout, "Script Initialisation Timeout") == COMMON_AGENT_SUCCESS))
								{
									if ((scriptConnected = AwaitScriptMessage(methodDesc, BBEXTERN_RQ_AUTOENDLOOP, scriptScapaMainLoopTimeout, "Script Execution Timeout") == COMMON_AGENT_SUCCESS))
									{
									}
								}
							}
							else
							{
								if ((scriptConnected = AwaitScriptMessage(methodDesc, BBEXTERN_RQ_FINISH, scriptScapaMainLoopTimeout, "Script Execution Timeout") == COMMON_AGENT_SUCCESS))
								{
								}
							}
						}
						*/
						
							
							
						/*	
						int realScriptProcessID = 0;

						if ((scriptConnected = Message::Read(scriptChannel, NULL, logger, logData, methodDesc, scriptScapaStartTimeout, timeoutDesc, LOG_ERROR, METAFRAME_AGENT_RS_PID, "I", &realScriptProcessID) == MESSAGE_SUCCESS))
						{
							logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Received Script PID:[%d]", realScriptProcessID);

							if (realScriptProcessID != scriptCmdProcess.dwProcessId)
							{
								if ((scriptProcess = OpenProcess(PROCESS_ALL_ACCESS, TRUE, realScriptProcessID)))
									logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Received Script process PID:[%d] which does not match launched command process PID:[%d]. Both processes will be explicitly terminated in the event of a script failure detection.", realScriptProcessID, scriptCmdProcess.dwProcessId);
								else
									logger->Log(NULL, LOG_WARNING, GetLastError(), methodDesc, logData, "Received Script process PID:[%d] which does not match launched command process PID:[%d], however System.OpenProcess(%d) failed which means process %d cannot be explicitly terminated in the event of a script failure detection.", realScriptProcessID, scriptCmdProcess.dwProcessId, realScriptProcessID, realScriptProcessID);
							}

							if ((channelConnected = (commonAgent.SendToClient(methodDesc, commonAgent.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_STARTSCRIPT, "SZ", CMD_SUCCESS, "") == COMMON_AGENT_SUCCESS)))
							{
								if ((scriptConnected = (Message::Write(scriptChannel, NULL, logger, logData, methodDesc, frameworkTimeout, FRMWRK_TIMEOUT_DESC, LOG_WARNING, METAFRAME_AGENT_RS_STARTSCRIPT, "I", logData->user) == MESSAGE_SUCCESS)))
								{
									DWORD tid;
								
									if((scriptConnected = ((serviceScriptThread = CreateThread(NULL, 0, &ServiceScriptThreadProc, this, 0, &tid)) != NULL)))	// Create a thread to listen to messages coming from the Script
									{
										scriptTerminationEnforced = FALSE;

										logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Succeeded.");

										sts = COMMON_AGENT_SUCCESS;
									}
									else
										sprintf(errorMessage, "Unexpected failure after successfully starting and connecting to script. CreateThread() failed. Windows Error: %d\0", GetLastError());
								}
								else
									sprintf(errorMessage, "Script connected (called ScapaStart), but metagent failed to then send user ID (for logging) to bbexternal. Possible Scapa components versions mismatch.\0");
							}
							else
								sprintf(errorMessage, "Script connected (called ScapaStart), but metagent failed to then send response message (METAFRAME_AGENT_RS_START) back to client.\0");
						}
						else
							sprintf(errorMessage, "Script connected (called ScapaStart), but bbexternal failed to then send its process ID. Possible Scapa components versions mismatch.\0");
						*/
					}
					else if (timeoutRemains == 0)
						sprintf(errMsg, "Script Startup Timeout (%d ms) triggered", scriptScapaStartTimeout);
					else
						sprintf(errMsg, "Script Startup failed unexpectedly after %d ms - See server log (%s)", scriptScapaStartTimeout - timeoutRemains, logger->GetLogFilePath());
				}
			}
			else
				sprintf(errMsg, "No script command specified\0");
		}
		else
		{
			errMsg = (char*)realloc(errMsg, sizeof(char) * (strlen(executeCommand) + 96));
			sprintf(errMsg, "Unexpected error extracting script commmand index:[%d] from command list:[%s]\0", scriptCmdIndex, executeCommand);
		}
	}
	else
		sprintf(errMsg, "No script command specified\0");

	if (errMsg && strlen(errMsg))
		ScriptFailed(methodDesc, errMsg);

	free(errMsg);
}

int MetaFrameAgent::AwaitScriptMessage(char* callingMethod, int messageType, int timeout, char* timeoutDesc)
{
	char *methodDesc = NULL;
	int sts = COMMON_AGENT_SUCCESS;
	Message *message;
	BOOL receivedRequiredMessage = FALSE;
	char msgTypeName[64];
	char timeoutValueDesc[16];
	int readTimeout = timeout;
	char *readTimeoutDesc = NULL;
	LONGLONG start, remains;
	int elapsed = 0;
	int i=0;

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
			methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(msgTypeName) + 64));
			sprintf(methodDesc, "%s::AwaitMessage(%s, Timeout:%s)\0", callingMethod, msgTypeName, timeoutValueDesc);
		}
		else
		{
			methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 64));
			sprintf(methodDesc, "%s::AwaitMessage(Timeout:%s)\0", callingMethod, timeoutValueDesc);
		}
	}
	else
	{
		methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 1));
		sprintf(methodDesc, "%s\0", callingMethod);
	}
		
	logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Waiting to receive %s - Timeout:[%s (%s)]", msgTypeName, timeoutValueDesc, timeoutDesc);

	start = Message::ClockMillis();

	readTimeout = timeout;
	readTimeoutDesc = (char*)realloc(readTimeoutDesc, sizeof(char) * (strlen(timeoutDesc) + 1));
	sprintf(readTimeoutDesc, "%s\0", timeoutDesc);
	
	while (!receivedRequiredMessage && sts == COMMON_AGENT_SUCCESS && channelConnected && !testStopped)
	{
		if (timeout > 0 && i > 0)
		{
			remains = timeout - (Message::ClockMillis() - start);

			if (logData->logLevel > LOG_VERBOSE)
			{
				if (messageType)
					sprintf(methodDesc, "%s::AwaitMessage(%s, Timeout:%d/%s)\0", callingMethod, msgTypeName, (int)remains, timeoutValueDesc);
				else
					sprintf(methodDesc, "%s::AwaitMessage(Timeout:%d/%s)\0", callingMethod, (int)remains, timeoutValueDesc);
			}

			if (remains > 0)
			{
				readTimeout = (int)remains;
				readTimeoutDesc = (char*)realloc(readTimeoutDesc, sizeof(char) * (strlen(msgTypeName) + strlen(timeoutDesc) + 64));
				sprintf(readTimeoutDesc, "Remains of main timeout waiting for %s - %d ms (%s)\0", msgTypeName, timeout, timeoutDesc);
			}
			else
				sts = COMMON_AGENT_ERROR;
		}

		if (sts == COMMON_AGENT_SUCCESS)
		{
			message = new Message();

			/*
			if((channelConnected = (commonAgent.RecvMsgFromClient(methodDesc, connType, readTimeout, readTimeoutDesc, LOG_ERROR, message) == COMMON_AGENT_SUCCESS)))
			{
				ProcessScriptMessage(methodDesc, connType, message);

				receivedRequiredMessage = message->GetType() == messageType;
			}
			*/
					
			delete(message);
		}

		i++;
	}

	free(readTimeoutDesc);
	free(methodDesc);

	return sts;
}
