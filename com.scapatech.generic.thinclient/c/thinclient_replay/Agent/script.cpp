#include "repagent.hpp"

char* bytesToHex(char* bytesdata, int fsize);
char* hexToBytes(char* hexdata, int hexsize);

void MetaFrameAgent::RunScript()
{
	char methodDesc[] = SCRIPT_DESC;
	char *errMsg = (char*)malloc(sizeof(char));

	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Started - Test:[%s]", finalising?"finalising":(testStopped?"stopped":"running"));

	sprintf(errMsg, "\0");

	ResetEvent(scriptFailedEvent);
	
	scriptStoppedItself = FALSE;

	if(executeCommand && strlen(executeCommand))
	{
		//
		//	The script command list is not empty
		//
	
		GetScriptForIndex(executeCommand, &currentScriptCmd);	// Choose a single script command from the (potential) list of script commands

		if (currentScriptCmd)
		{
			//
			//	We have an individual script command
			//
		
			BOOL ok = FALSE;
			const size_t usernameSize = (executeUserName ? strlen(executeUserName) : 0) + 1;
			char* scriptPipeMutexName = "Global\\STPPThinClientScriptPipeMutex";
			HANDLE scriptPipeMutex = NULL;
			BOOL gotMutex = FALSE;

			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Extracted script command index:%d:[%s] from command list:[%s]", scriptCmdIndex, currentScriptCmd, executeCommand);

			if (usernameSize > 1)
			{
				//
				// We want to run the Script as the specified user (by using CreateProcessWithLogonW)
				//

				const size_t domainSize = (executeUserDomain ? strlen(executeUserDomain) : 0) + 1;
				const size_t pwdSize = (executeUserPassword ? strlen(executeUserPassword) : 0) + 1;

				if (pwdSize > 1)
				{
					if (unModScript)
						ok = TRUE;
					else
					{
						// Script contains Scapa functions.
						// We're about to launch the Script as another user, and so we can't rely on passing the pipe-name to ScapaStart in bbexternal via the Script's environment variables.
						// Instead we pass the pipe-name via a special, global, Scapa text file protected by a host-level mutex.

						if (scriptPipeMutex = CreateHostLevelMutex(methodDesc, NULL, logger, logData, scriptPipeMutexName))
							if (gotMutex = AwaitMutex(methodDesc, NULL, logger, logData, scriptPipeMutex, scriptScapaStartTimeout, scriptPipeMutexName))
								ok = SetScriptPipeName(methodDesc, NULL, logger, logData, scriptPipeName);

						if (!ok)
							sprintf(errMsg = (char*)realloc(errMsg, strlen(scriptPipeName) + 48), "Failed to 'publish' Script pipe-name '%s'\0", scriptPipeName);
					}

					if (ok)
					{
						STARTUPINFOW si;
						const size_t cmdSize = strlen(currentScriptCmd) + 1;
						wchar_t* w_username = new wchar_t[usernameSize];
						wchar_t* w_domain = domainSize > 1 ? new wchar_t[domainSize] : NULL;
						wchar_t* w_password = new wchar_t[pwdSize];
						wchar_t* w_cmd = new wchar_t[cmdSize];

						mbstowcs(w_username, executeUserName, usernameSize);
						if (w_domain)
							mbstowcs(w_domain, executeUserDomain, domainSize);
						mbstowcs(w_password, executeUserPassword, pwdSize);
						mbstowcs(w_cmd, currentScriptCmd, cmdSize);

						memset(&si, 0, sizeof(si));
						si.cb = sizeof(si);

						if (ok = CreateProcessWithLogonW(w_username, w_domain, w_password, LOGON_WITH_PROFILE, NULL, w_cmd, CREATE_DEFAULT_ERROR_MODE, NULL, NULL, &si, &scriptCmdProcess))
							logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Launched Script - CreateProcessWithLogonW(%s), as User:[%s] of Domain:[%s], succeeded. New Process-ID:[%d]", currentScriptCmd, executeUserName, executeUserDomain, scriptCmdProcess.dwProcessId);
						else
						{
							char* sysErr = logger->GetSystemErrorMessage(GetLastError());

							errMsg = (char*)realloc(errMsg, cmdSize + usernameSize + domainSize + strlen(sysErr) + 128);
							sprintf(errMsg, "Script startup failed - System.CreateProcessWithLogonW(%s), as User:[%s] of Domain:[%s], failed - %s\0", currentScriptCmd, executeUserName, executeUserDomain, sysErr);

							free(sysErr);
						}

						delete[] w_username;
						if (w_domain)
							delete[] w_domain;
						delete[] w_password;
						delete[] w_cmd;
					}
				}
				else
				{
					errMsg = (char*)realloc(errMsg, usernameSize + domainSize + 96);
					sprintf(errMsg, "Cannot launch Script as User:[%s] of Domain:[%s] - No password specified.\0", executeUserName, executeUserDomain);
				}
			}
			else
			{
				//
				// We want to run the Script as the current user (by using CreateProcess)
				//
					
				STARTUPINFO si;

				memset(&si, 0, sizeof(si));
				si.cb = sizeof(si);

				if (ok = CreateProcess(NULL, currentScriptCmd, NULL, NULL, TRUE, CREATE_DEFAULT_ERROR_MODE, NULL, NULL, &si, &scriptCmdProcess))
					logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Launched Script - CreateProcess(%s) succeeded. New Process-ID:[%d]", currentScriptCmd, scriptCmdProcess.dwProcessId);
				else
				{
					char* sysErr = logger->GetSystemErrorMessage(GetLastError());

					errMsg = (char*)realloc(errMsg, strlen(currentScriptCmd) + strlen(sysErr) + 96);
					sprintf(errMsg, "Script startup failed - System.CreateProcess(%s) failed - %s\0", currentScriptCmd, sysErr);

					free(sysErr);
				}
			}

			if (ok)
			{
				//
				//	We've successfully launched the script process
				//

				StartTestStopDetector(methodDesc);

				if (unModScript)
				{	//
					//	For an unmodified script (no Scapa functions), our work here is basically done, we just need to tell the client that we've started the script
					//
					vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_STARTSCRIPT, "SZ", CMD_SUCCESS, "");
				}
				else
				{	//
					//	For a script with Scapa functions, we first need to wait for the script to connect back to us (to call ScapaStart)
					//
					int timeout = scriptScapaStartTimeout;
					char* timeoutDesc = SCRIPT_STARTUP_TIMEOUT_DESC;

					if ((scriptPipeConnected = AwaitPipeClientConnection(methodDesc, NULL, logger, logData, scriptChannel->handle, SCRIPT_DESC, &timeout, timeoutDesc, scriptFailedEvent, LOG_ERROR)))
					{	//
						//	Once the script has connected, we next wait for it (still in ScapaStart) to send us a start request
						//
						int sts = MESSAGE_ERROR;
						char* scriptErrMsg = NULL;

						if (scriptPipeMutex && gotMutex)
						{
							ReleaseMutex(methodDesc, NULL, logger, logData, scriptPipeMutex, scriptPipeMutexName);
							gotMutex = FALSE;
						}

						if ((sts = AwaitScriptMessage(methodDesc, BBEXTERN_RQ_START, timeout, timeoutDesc, LOG_ERROR, &scriptErrMsg, FALSE)) == MESSAGE_SUCCESS)
						{	//
							//	What happens after ScapaStart depends on whether or not the script contains a Scapa loop...
							//
							if (loopyScript)
							{	//
								// For a loopy script we need to enter our own loop, now synched with the script's loop
								//
								finalising = FALSE;
								while (!finalising && sts == MESSAGE_SUCCESS)
								{	//
									//	With a loopy script we must now wait for the script to 'initialise' (to call ScapaAutoBeginLoop) or to 're-initialise',
									//	i.e to call ScapaAutoBeginLoop again, having already been round the loop (called ScapaAutoEndLoop) at least once
									//
									if ((sts = AwaitScriptMessage(methodDesc, BBEXTERN_RQ_AUTOBEGINLOOP, timeout = scriptScapaAutoBeginLoopTimeout, timeoutDesc = SCRIPT_INITIALISATION_TIMEOUT_DESC, LOG_ERROR, &scriptErrMsg, FALSE)) == MESSAGE_SUCCESS)
									{	//
										//	When the script reaches ScapaAutoBeginLoop it is essentially stopping to ask the client (the test)
										//	whether to enter the Scapa loop or to skip it. It will wait forever (or at least the session idle timeout)
										//	to get an answer from the client.
										//
										if ((sts = AwaitClientResponse(methodDesc, METAFRAME_CLIENT_RQ_BEGINLOOP, clientBeginLoopRespondedEvent, timeout = sessionIdleTimeout, timeoutDesc = SESSION_IDLE_TIMEOUT_DESC)) == MESSAGE_SUCCESS)
										{	//
											//	We may be instructed to either enter the Scapa loop, or to skip it (if the test has been stopped)
											//
											if (!finalising)
											{	//
												//	Enter the Scapa loop and wait for ScapaAutoEndLoop
												//
												sts = AwaitScriptMessage(methodDesc, BBEXTERN_RQ_AUTOENDLOOP, timeout = scriptScapaMainLoopTimeout, timeoutDesc = SCRIPT_EXECUTION_TIMEOUT_DESC, LOG_ERROR, &scriptErrMsg, TRUE);
											}
											else
											{	//
												//	Skip over the Scapa loop and wait for ScapaFinish
												//
												sts = AwaitScriptMessage(methodDesc, BBEXTERN_RQ_FINISH, timeout = scriptScapaFinishTimeout, timeoutDesc = SCRIPT_FINALISATION_TIMEOUT_DESC, LOG_ERROR, &scriptErrMsg, FALSE);
											}
										}
									}
								}
							}
							else
							{	//
								// With a non-loopy script, the script has now essentially started and so we're just waiting for it to finish (to call ScapaFinish)
								//
								sts = AwaitScriptMessage(methodDesc, BBEXTERN_RQ_FINISH, timeout = scriptScapaMainLoopTimeout, timeoutDesc = SCRIPT_EXECUTION_TIMEOUT_DESC, LOG_ERROR, &scriptErrMsg, TRUE);
							}
						}

						if (winperfAgentRegistered)
						{
							vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_TRACE_STATS, "ZIZI", "deregister", -99, "WINPERF", -1);

							winperfAgentRegistered = FALSE;
						}

						if (sts != MESSAGE_SUCCESS)
						{
							char* stopScriptErrMsg = NULL;
							BOOL scriptStopped = FALSE;

							stopAllActiveTimers(methodDesc, FALSE);

							scriptStopped = StopScriptProcess(methodDesc, FALSE, &stopScriptErrMsg);

							if (notEmpty(scriptErrMsg))
							{
								errMsg = (char*)realloc(errMsg, sizeof(char) * (strlen(scriptErrMsg) + 1));
								sprintf(errMsg, "%s\0", scriptErrMsg);
							}
							else
							{
								if (sts == MESSAGE_ERROR)
								{
									errMsg = (char*)realloc(errMsg, sizeof(char) * 48);
									sprintf(errMsg, "%s\0", scriptStoppedItself ? "Script self-terminated with ScapaStopScript" : (testStopDetected ? "Test-Stop detected" : "Script connection broken unexpectedly"));
								}
								else if (sts == MESSAGE_TIMEOUT)
								{
									errMsg = (char*)realloc(errMsg, sizeof(char) * (strlen(timeoutDesc) + 48));
									sprintf(errMsg, "%s (%d ms) triggered\0", timeoutDesc, timeout);

									if (doScreenDumpOnTimeout)
									{
										char* fileName = (char*)malloc(sizeof(char) * MAX_PATH);
										FileUtil::captureBitmap(NULL, logger, methodDesc, logData, fileName, timeoutDesc, TRUE);
										free(fileName);
									}
								}
							}

							if (!scriptStopped)
							{
								errMsg = (char*)realloc(errMsg, sizeof(char) * (strlen(errMsg) + 64));
								sprintf(errMsg + (sizeof(char) * strlen(errMsg)), " - Warning: failed to terminate script process\0");

								if (notEmpty(stopScriptErrMsg))
								{
									errMsg = (char*)realloc(errMsg, sizeof(char) * (strlen(errMsg) + strlen(stopScriptErrMsg) + 16));
									sprintf(errMsg + (sizeof(char) * strlen(errMsg)), " (%s)\0", stopScriptErrMsg);
								}
							}

							free(stopScriptErrMsg);
						}

						DisconnectScriptPipe(methodDesc);

						free(scriptErrMsg);
					}
					else
					{
						if (ClaimScriptFailure(methodDesc))
						{
							char* stopScriptErrMsg = NULL;

							StopScriptProcess(methodDesc, FALSE, &stopScriptErrMsg);

							if (timeout == 0)
							{
								errMsg = (char*)realloc(errMsg, sizeof(char) * (strlen(SCRIPT_STARTUP_TIMEOUT_DESC) + 48));
								sprintf(errMsg, "%s (%d ms) triggered\0", SCRIPT_STARTUP_TIMEOUT_DESC, scriptScapaStartTimeout);
							}
							else
							{
								errMsg = (char*)realloc(errMsg, sizeof(char) * (strlen(logger->GetLogFilePath()) + 96));
								sprintf(errMsg, "Script startup failed unexpectedly after %d ms - See server log (%s)\0", scriptScapaStartTimeout - timeout, logger->GetLogFilePath());
							}

							free(stopScriptErrMsg);
						}
					}
				}

				StopTestStopDetector(methodDesc);
			}

			if (scriptPipeMutex)
			{
				if (gotMutex)
					ReleaseMutex(methodDesc, NULL, logger, logData, scriptPipeMutex, scriptPipeMutexName);

				CloseHandle(scriptPipeMutex);
			}
		}
		else
		{
			errMsg = (char*)realloc(errMsg, sizeof(char) * (strlen(executeCommand) + 96));
			sprintf(errMsg, "Unexpected error extracting script commmand index:[%d] from command list:[%s]\0", scriptCmdIndex, executeCommand);
		}
	}
	else
	{
		errMsg = (char*)realloc(errMsg, sizeof(char) * 32);
		sprintf(errMsg, "No script command specified\0");
	}

	if (strlen(errMsg))
		ScriptFailedByServer(methodDesc, errMsg);

	logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Completed - Test:[%s] - Script:[%s]", finalising?"finalising":(testStopped?"stopped":"running"), strlen(errMsg)?"failed":"finished");

	free(errMsg);
}

int MetaFrameAgent::AwaitScriptMessage(char* callingMethod, int messageType, int timeout, char* timeoutDesc, int onFail, char** errMsg, BOOL useScriptIdleTimeout)
{
	char *methodDesc = NULL;
	int sts = MESSAGE_SUCCESS;
	Message *message;
	BOOL receivedRequiredMessage = FALSE;
	char msgTypeName[64];
	char timeoutValueDesc[16];
	int readTimeout = timeout;
	char *readTimeoutDesc = NULL;
	LONGLONG start, remains;
	int elapsed = 0;
	int i=0;
	BOOL usingScriptIdleTimeout = FALSE;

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
			methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(msgTypeName) + strlen(timeoutValueDesc) + 48));
			sprintf(methodDesc, "%s::AwaitScriptMessage(%s, Timeout:%s)\0", callingMethod, msgTypeName, timeoutValueDesc);
		}
		else
		{
			methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(timeoutValueDesc) + 48));
			sprintf(methodDesc, "%s::AwaitScriptMessage(Timeout:%s)\0", callingMethod, timeoutValueDesc);
		}
	}
	else
	{
		methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 1));
		sprintf(methodDesc, "%s\0", callingMethod);
	}
		
	logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Waiting to receive %s - Timeout:[%s (%s)]", msgTypeName, timeoutValueDesc, timeoutDesc);

	if ((timeout > 0 && (DWORD)timeout <= scriptIdleTimeout) || !useScriptIdleTimeout)
	{
		readTimeout = timeout;
		readTimeoutDesc = (char*)realloc(readTimeoutDesc, sizeof(char) * (strlen(timeoutDesc) + 1));
		sprintf(readTimeoutDesc, "%s\0", timeoutDesc);
		usingScriptIdleTimeout = FALSE;
	}
	else
	{
		readTimeout = scriptIdleTimeout;
		readTimeoutDesc = (char*)realloc(readTimeoutDesc, sizeof(char) * (strlen(SCRIPT_IDLE_TIMEOUT_DESC) + 1));
		sprintf(readTimeoutDesc, "%s\0", SCRIPT_IDLE_TIMEOUT_DESC);
		usingScriptIdleTimeout = TRUE;
	}
	
	start = Message::ClockMillis();

	while (!receivedRequiredMessage && sts == MESSAGE_SUCCESS && !testStopped && !scriptStoppedItself)
	{
		if (timeout > 0)
		{
			remains = timeout - (Message::ClockMillis() - start);

			if (logData->logLevel > LOG_VERBOSE)
			{
				if (messageType)
				{
					methodDesc = (char*)realloc(methodDesc, sizeof(char) * (strlen(callingMethod) + strlen(msgTypeName) + strlen(timeoutValueDesc) + 48));
					sprintf(methodDesc, "%s::AwaitScriptMessage(%s, Timeout:%d/%s)\0", callingMethod, msgTypeName, (int)remains, timeoutValueDesc);
				}
				else
				{
					methodDesc = (char*)realloc(methodDesc, sizeof(char) * (strlen(callingMethod) + strlen(timeoutValueDesc) + 48));
					sprintf(methodDesc, "%s::AwaitScriptMessage(Timeout:%d/%s)\0", callingMethod, (int)remains, timeoutValueDesc);
				}
			}

			if (i > 0)
			{
				if (remains > 0)
				{
					if (remains <= scriptIdleTimeout || !useScriptIdleTimeout)
					{
						readTimeout = (int)remains;
						readTimeoutDesc = (char*)realloc(readTimeoutDesc, sizeof(char) * (strlen(msgTypeName) + strlen(timeoutDesc) + 64));
						sprintf(readTimeoutDesc, "Remains of main timeout waiting for %s - %d ms (%s)\0", msgTypeName, timeout, timeoutDesc);
						usingScriptIdleTimeout = FALSE;
					}
					else
					{
						readTimeout = scriptIdleTimeout;
						readTimeoutDesc = (char*)realloc(readTimeoutDesc, sizeof(char) * (strlen(SCRIPT_IDLE_TIMEOUT_DESC) + 1));
						sprintf(readTimeoutDesc, "%s\0", SCRIPT_IDLE_TIMEOUT_DESC);
						usingScriptIdleTimeout = TRUE;
					}
				}
				else
					sts = MESSAGE_TIMEOUT;
			}
		}

		if (sts == MESSAGE_SUCCESS)
		{
			message = new Message();

			if ((sts = Message::ReadMessage(scriptChannel, NULL, logger, logData, methodDesc, readTimeout, readTimeoutDesc, onFail, message)) == MESSAGE_SUCCESS)
			{
				if (message->GetType() == BBEXTERN_RQ_FINISH && messageType != BBEXTERN_RQ_FINISH)
				{
					sts = MESSAGE_ERROR;

					*errMsg = (char*)realloc(*errMsg, sizeof(char) * 48);
					sprintf(*errMsg, "Script called ScapaFinish prematurely\0");
				}
				else
				{
					receivedRequiredMessage = message->GetType() == messageType;

					sts = ProcessScriptMessage(methodDesc, message);
				}
			}

			delete(message);
		}

		if (sts == MESSAGE_TIMEOUT && usingScriptIdleTimeout)
		{
			*errMsg = (char*)realloc(*errMsg, sizeof(char) * (strlen(SCRIPT_IDLE_TIMEOUT_DESC) + 48));
			sprintf(*errMsg, "%s (%d ms) triggered\0", SCRIPT_IDLE_TIMEOUT_DESC, scriptIdleTimeout);
		}

		i++;
	}

	free(readTimeoutDesc);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ProcessScriptMessage(char *methodDesc, Message *req)
{
	switch(req->GetType())
	{
		case BBEXTERN_RQ_START:
			return ScapaStart(methodDesc, req);

		case BBEXTERN_RQ_FINISH:
			return ScapaFinish(methodDesc, req);

		case BBEXTERN_RQ_BEGINLOOP:
		case BBEXTERN_RQ_AUTOBEGINLOOP:
			return ScapaAutoBeginLoop(methodDesc);

		case BBEXTERN_RQ_AUTOENDLOOP:
			return ScapaAutoEndLoop(methodDesc, req);

		case BBEXTERN_RQ_RENDEZVOUS:
			return ScapaRendezvous(methodDesc, req);

		case BBEXTERN_RQ_WAIT:
			return ScapaWait(methodDesc, req);

		case BBEXTERN_RQ_GETLOCALSTRING:
			return ScapaGetLocalString(methodDesc, req);

		case BBEXTERN_RQ_WAITMULTI:
			return ScapaGetWaitMulti(methodDesc);

		case BBEXTERN_RQ_SCRIPTMSG:
			return ScapaMessage(methodDesc, req);

		case BBEXTERN_RQ_VERDICT:
			return ScapaSetVerdict(methodDesc, req);

		case BBEXTERN_RQ_TIMER_START:
			return ScapaTimer_Start(methodDesc, req);

		case BBEXTERN_RQ_TIMER_START_DS:
			return ScapaTimer_StartDS(methodDesc, req);

		case BBEXTERN_RQ_TIMER_ABORT:
			return ScapaTimer_Abort(methodDesc, req);

		case BBEXTERN_RQ_TIMER_FINISH:
			return ScapaTimer_Finish(methodDesc, req);

		case BBEXTERN_RQ_TIMER_FAIL:
			return ScapaTimer_Fail(methodDesc, req);
		
		case BBEXTERN_RQ_TIMER_PAUSE:
			return ScapaTimer_Pause(methodDesc, req);

		case BBEXTERN_RQ_TIMER_RESUME:
			return ScapaTimer_Resume(methodDesc, req);

		case BBEXTERN_RQ_TIMER_SET:
			return ScapaSetTimer(methodDesc, req);

		case BBEXTERN_RQ_TIMER_SET_DS:
			return ScapaSetTimerDS(methodDesc, req);

		case BBEXTERN_RQ_TIMER_CLIENT:
			return ScapaTimerClient(methodDesc, req);

		case BBEXTERN_RQ_GETCLIENTHOSTNAME:
			return ScapaGetClientHostName(methodDesc);

		case BBEXTERN_RQ_GETCLIENTPID:
			return ScapaGetClientPID(methodDesc);

		case BBEXTERN_RQ_RUNCLIENTCOMMAND:
			return ScapaRunClientCommand(methodDesc, req);

		case BBEXTERN_RQ_GETSTATE:
			return ScapaGetState(methodDesc);

		case BBEXTERN_RQ_SETSTATE:
			return ScapaSetState(methodDesc, req);

		case BBEXTERN_RQ_GET_NAMED_STATE_INT:
			return ScapaGetNamedStateInt(methodDesc, req);

		case BBEXTERN_RQ_SET_NAMED_STATE_INT:
			return ScapaSetNamedStateInt(methodDesc, req);

		case BBEXTERN_RQ_GET_NAMED_STATE_STR:
			return ScapaGetNamedStateStr(methodDesc, req);

		case BBEXTERN_RQ_SET_NAMED_STATE_STR:
			return ScapaSetNamedStateStr(methodDesc, req);

		case BBEXTERN_RQ_STILL_RUNNING:
			return ScapaStillRunning(methodDesc);

		case BBEXTERN_RQ_SCREENDUMP:
			return ScapaScreenDump(methodDesc, req);

		case BBEXTERN_RQ_STOP_SCRIPT:
			return ScapaStopScript(methodDesc, req);

		case BBEXTERN_RQ_STOP_TEST:
			return ScapaStopTest(methodDesc, req);

		case BBEXTERN_RQ_TRACE_STATS:
			return ScapaTraceStats(methodDesc, req);

		case BBEXTERN_RQ_CREATE_TRANSPORT_AGENT:
			return ScapaCreateTransportAgent(methodDesc, req);

		case BBEXTERN_RQ_TRANSPORT_AGENT_SET_PROPERTY:
			return ScapaTransportAgentSetProperty(methodDesc, req);

		case BBEXTERN_RQ_START_TRANSPORT_LISTENER:
			return ScapaStartTransportAgent(methodDesc, req);

		case BBEXTERN_RQ_STOP_TRANSPORT_LISTENER:
			return ScapaStopTransportAgent(methodDesc, req);

		case BBEXTERN_RQ_GETCLIENTAGENTID:
			return ScapaGetClientAgentID(methodDesc);

		case BBEXTERN_RQ_DECRYPT:
			return ScapaDecrypt(methodDesc, req);

		default:
			Message::LogUnexpectedMessageType(logger, logData, methodDesc, req->GetType());
			return MESSAGE_SUCCESS;
	}
}

int MetaFrameAgent::ScapaStart(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	int scapaStartPID = 0;

	sprintf(methodDesc, "%s::ScapaStart\0", callingMethod);

	ResetScriptIterationData();

	if((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "I", &scapaStartPID)) == MESSAGE_SUCCESS)
	{
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Received Script PID:[%d]", scapaStartPID);

		if (scapaStartPID != scriptCmdProcess.dwProcessId)
		{
			if ((scriptProcess = OpenProcess(PROCESS_ALL_ACCESS, TRUE, scapaStartPID)))
				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Received Script process PID:[%d] which does not match launched command process PID:[%d]. Both processes will be explicitly terminated in the event of a script failure detection.", scapaStartPID, scriptCmdProcess.dwProcessId);
			else
				logger->Log(NULL, LOG_WARNING, GetLastError(), methodDesc, logData, "Received Script process PID:[%d] which does not match launched command process PID:[%d], however System.OpenProcess(%d) failed which means process %d cannot be explicitly terminated in the event of a script failure detection", scapaStartPID, scriptCmdProcess.dwProcessId, scapaStartPID, scapaStartPID);
		}

		if ((sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_STARTSCRIPT, "SZ", CMD_SUCCESS, "")) == MESSAGE_SUCCESS)
			if ((sts = Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, METAFRAME_AGENT_RS_STARTSCRIPT, "I", logData->user)) == MESSAGE_SUCCESS)
				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - ScriptPID:[%d]", scapaStartPID);
	}

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaFinish(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	int retval = 0;

	sprintf(methodDesc, "%s::ScapaFinish\0", callingMethod);

	if (GetScriptState(scriptCmdIndex) == 1) // ScriptState value of 1 here means that script has timed out and recovered, otherwise user has set ScriptState, so leave well alone.
		SetScriptState(methodDesc, scriptCmdIndex, 0);

	if ((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "I", &retval)) == MESSAGE_SUCCESS)
	{
		stopAllActiveTimers(methodDesc, FALSE);	// Auto-terminated script timers are always marked as failures
		//stopAllActiveTimers(methodDesc, retval == 0);

		if ((sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_FINISH, "III", retval, totalTaskWait, totalRVTaskWait)) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - ReturnCode:[%d], TotalWait:[%d ms], TotalRendezvousWait:[%d ms]", retval, totalTaskWait, totalRVTaskWait);
	}

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaAutoBeginLoop(char* callingMethod)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));

	sprintf(methodDesc, "%s::ScapaAutoBeginLoop\0", callingMethod);

	ResetScriptIterationData();

	sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_AUTOBEGINLOOP, "");

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaAutoEndLoop(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int retval = 0;

	sprintf(methodDesc, "%s::ScapaAutoEndLoop\0", callingMethod);

	if (GetScriptState(scriptCmdIndex) == 1) // ScriptState value of 1 here means that script has timed out and recovered, otherwise user has set ScriptState, so leave well alone.
		SetScriptState(methodDesc, scriptCmdIndex, 0);

	if ((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "I", &retval)) == MESSAGE_SUCCESS)
	{
		stopAllActiveTimers(methodDesc, FALSE);	// Auto-terminated script timers are always marked as failures
		//stopAllActiveTimers(methodDesc, retval == 0);

		if ((sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_AUTOENDLOOP, "III", retval, totalTaskWait, totalRVTaskWait)) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - ReturnCode:[%d], TotalWait:[%d ms], TotalRendezvousWait:[%d ms]", retval, totalTaskWait, totalRVTaskWait);
	}

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaRendezvous(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	short rvid = 0;
	int appWait = 0;

	sprintf(methodDesc, "%s::ScapaRendezvous\0", callingMethod);

	if((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "SI", &rvid, &appWait)) == MESSAGE_SUCCESS)
	{
		char* timeoutDesc = NULL;
		char payloadDesc[64];
		int actualWait = 0;

		if (appWait && scapaWaitMulti) // Only applicable for v2.0 style task (v1.5 won't perform the sleep or get the wait time response)
		{
			actualWait = (scapaWaitMulti*appWait)/1000;

			if (actualWait)
			{
				totalRVTaskWait += actualWait; // Total static wait for each run

				timers->ExtendWaits(actualWait);
			}

			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Requested Wait:%d, Actual Wait (after applying wait multiplier):%d.", appWait, actualWait);
		}

		if (appWait)
		{
			timeoutDesc = (char*)malloc(sizeof(char) * (strlen(TRANSACTION_TIMEOUT_DESC) + 76));
			sprintf(timeoutDesc, "Rendezvous-Wait-Time (%d ms) + %s (%d ms)\0", actualWait, TRANSACTION_TIMEOUT_DESC, TRANSACTION_TIMEOUT(vChannel.channelTimeout));
		}
		else
		{
			timeoutDesc = (char*)malloc(sizeof(char) * (strlen(TRANSACTION_TIMEOUT_DESC) + 1));
			sprintf(timeoutDesc, "%s\0", TRANSACTION_TIMEOUT_DESC);
		}

		sprintf(payloadDesc, "RendezvousID:[%d], ClientWait:[%d ms]\0", rvid, actualWait);

		sts = ClientTransact(methodDesc, METAFRAME_CLIENT_RS_RV, clientRendezvousRespondedEvent, actualWait+TRANSACTION_TIMEOUT(vChannel.channelTimeout), timeoutDesc, payloadDesc, METAFRAME_AGENT_RQ_RV, "SI", rvid, actualWait);

		free(timeoutDesc);
	}

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaWait(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	int appWait;

	sprintf(methodDesc, "%s::ScapaWait\0", callingMethod);

	if ((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "I", &appWait)) == MESSAGE_SUCCESS)
	{
		int actualWait = appWait;
		BOOL interrupted = FALSE;

		if (actualWait && scapaWaitMulti)
		{
			actualWait = (actualWait*scapaWaitMulti)/1000;

			if (actualWait)
			{
				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Started - Wait:[%d ms]", actualWait);

				if (WaitForSingleObject(scapaSleepInterruptedEvent, actualWait) == WAIT_TIMEOUT)
				{
					totalTaskWait += actualWait; // Total static wait for each run

					timers->ExtendWaits(actualWait);
				}
				else
					interrupted = TRUE;
			}
		}

		if (!interrupted && (sts = Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_WAIT, "")) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Finished - Waited:[%d ms]", actualWait);
	}

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaTimer_Start(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char* name = NULL;
	int timerIndex = MAX_TIMER;

	sprintf(methodDesc, "%s::ScapaTimer_Start\0", callingMethod);
	
	if((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "Z", &name)) == MESSAGE_SUCCESS)
		if ((timerIndex = timers->StartTimer(methodDesc, logger, logData, NULL, name, "")) < MAX_TIMER)
			if ((sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_SCAPATIMER, "ZIIIZ", name, -1, 0, 0, "")) == MESSAGE_SUCCESS)
				timers->LogTimerAction(methodDesc, logger, logData, NULL, timerIndex, req->GetType());

	free(name);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaTimer_StartDS(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char *name = NULL;
	char *ds = NULL;
	int timerIndex = MAX_TIMER;

	sprintf(methodDesc, "%s::ScapaTimer_StartDS\0", callingMethod);

	if((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "ZZ", &name, &ds)) == MESSAGE_SUCCESS)
		if ((timerIndex = timers->StartTimer(methodDesc, logger, logData, NULL, name, ds)) < MAX_TIMER)
			if ((sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_SCAPATIMER, "ZIIIZ", name, -1, 0, 0, ds)) == MESSAGE_SUCCESS)
				timers->LogTimerAction(methodDesc, logger, logData, NULL, timerIndex, req->GetType());

	free(name);
	free(ds);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaTimer_Abort(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char *name = NULL;
	int timerIndex = MAX_TIMER;

	sprintf(methodDesc, "%s::ScapaTimer_Abort\0", callingMethod);

	if((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "Z", &name)) == MESSAGE_SUCCESS)
		if ((timerIndex = timers->DeleteTimer(methodDesc, logger, logData, NULL, name)) < MAX_TIMER)
			timers->LogTimer(methodDesc, logger, logData, NULL, req->GetType(), name, NULL, -1, -1);

	free(name);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaTimer_Finish(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char *name = NULL;

	sprintf(methodDesc, "%s::ScapaTimer_Finish\0", callingMethod);

	if((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "Z", &name)) == MESSAGE_SUCCESS)
	{
		int timerIndex = MAX_TIMER;
		int time = 0;

		if ((timerIndex = timers->FinishTimer(methodDesc, logger, logData, NULL, name, TRUE)) < MAX_TIMER)
		{
			time = (int)timers->GetTimerTime(timerIndex);

			if ((sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_SCAPATIMER, "ZIIIZ", name, time, (int)timers->GetTimerWait(timerIndex), 0, timers->GetTimerDS(timerIndex))) == MESSAGE_SUCCESS)
				timers->LogTimerAction(methodDesc, logger, logData, NULL, timerIndex, req->GetType());

			timers->Initialise(timerIndex);
		}

		sts = Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RQ_TIMER_FINISH, "I", time);
	}

	free(name);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaTimer_Fail(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char *name = NULL;

	sprintf(methodDesc, "%s::ScapaTimer_Fail\0", callingMethod);

	if ((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "Z", &name)) == MESSAGE_SUCCESS)
	{
		int timerIndex = MAX_TIMER;
		int time = 0;

		if ((timerIndex = timers->FinishTimer(methodDesc, logger, logData, NULL, name, FALSE)) < MAX_TIMER)
		{
			time = (int)timers->GetTimerTime(timerIndex);

			if ((sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_SCAPATIMER, "ZIIIZ", name, time, (int)timers->GetTimerWait(timerIndex), 1, timers->GetTimerDS(timerIndex))) == MESSAGE_SUCCESS)
				timers->LogTimerAction(methodDesc, logger, logData, NULL, timerIndex, req->GetType());

			timers->Initialise(timerIndex);
		}

		sts = Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RQ_TIMER_FAIL, "I", time);
	}

	free(name);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaTimer_Pause(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char *name = NULL;
	int timerIndex = MAX_TIMER;
	
	sprintf(methodDesc, "%s::ScapaTimer_Pause\0", callingMethod);

	if((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "Z", &name)) == MESSAGE_SUCCESS)
		if ((timerIndex = timers->PauseTimer(methodDesc, logger, logData, NULL, name)) < MAX_TIMER)
			timers->LogTimerAction(methodDesc, logger, logData, NULL, timerIndex, req->GetType());

	free(name);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaTimer_Resume(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char *name = NULL;
	int timerIndex = MAX_TIMER;

	sprintf(methodDesc, "%s::ScapaTimer_Resume\0", callingMethod);

	if((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "Z", &name)) == MESSAGE_SUCCESS)
		if ((timerIndex = timers->ResumeTimer(methodDesc, logger, logData, NULL, name)) < MAX_TIMER)
			timers->LogTimerAction(methodDesc, logger, logData, NULL, timerIndex, req->GetType());

	free(name);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaSetTimer(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char *name = NULL;
	int wait = 0;
	int time = 0;

	sprintf(methodDesc, "%s::ScapaSetTimer\0", callingMethod);

	if((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "ZII", &name, &time, &wait)) == MESSAGE_SUCCESS)
		if ((sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_SCAPASETTIMER, "ZIIZ", name, time, wait, "")) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - Timer:[%s], Time:[%d ms], Wait:[%d ms]", name, time, wait);

	free(name);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaSetTimerDS(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char *name = NULL;
	char *ds = NULL;
	int wait = 0;
	int time = 0;

	sprintf(methodDesc, "%s::ScapaSetTimerDS\0", callingMethod);

	if((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "ZIIZ", &name, &time, &wait, &ds)) == MESSAGE_SUCCESS)
		if ((sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_SCAPASETTIMERDS, "ZIIZ", name, time, wait, ds)) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - Timer:[%s], Time:[%d ms], Wait:[%d ms], DS:[%s]", name, time, wait, ds);

	free(name);
	free(ds);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaTimerClient(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char *name = NULL;
	char *type = NULL;

	sprintf(methodDesc, "%s::ScapaTimerClient\0", callingMethod);

	if((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "ZZ", &name, &type)) == MESSAGE_SUCCESS)
		if ((sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_TIMER_CLIENT, "ZZ", name, type)) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - Timer:[%s], Action:[%s]", name, type);

	free(name);
	free(type);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaGetLocalString(char *callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char *groupString = NULL;
	char *paramString = NULL;
	int paramSize = 0;
	char* errMsg = NULL;

	sprintf(methodDesc, "%s::ScapaGetLocalString", callingMethod);

	if ((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "ZZI", &groupString, &paramString, &paramSize)) == MESSAGE_SUCCESS)
	{
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Group:[%s] - Param:[%s] - Capacity:[%d]", groupString, paramString, paramSize);

		if (groupPickerIndices != NULL) // Check generalisation data was correctly loaded from the generalisation/support files 
		{
			int groupIndex;

			if ((groupIndex = GetGeneralisationGroupIndex(groupString)) != -1)
			{
				int maxVariants = -1;

				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Found Group:[%s] - GroupIndex:[%d]", groupString, groupIndex);

				if ((maxVariants = GetGeneralisationMaxVariants(groupIndex)) > 0)
				{
					char* pickerType = (char*)malloc(32);

					GetGeneralisationPickerType(groupIndex, &pickerType);

					// Check if picker value has been cached (for this Script iteration)

					if (groupPickerIndices[groupIndex] < 0)
					{
						if (_stricmp(pickerType, "test_sequential") == 0 && testSeqPickerIndexIterationCache >= 0)
							groupPickerIndices[groupIndex] = testSeqPickerIndexIterationCache;
						else if (_stricmp(pickerType, "task_sequential") == 0 && taskSeqPickerIndexIterationCache >= 0)
							groupPickerIndices[groupIndex] = taskSeqPickerIndexIterationCache;
					}

					if (groupPickerIndices[groupIndex] >= 0)
					{
						// Picker value has been cached

						sts = GeneraliseLocalString(methodDesc, groupString, paramString, groupPickerIndices[groupIndex], &errMsg);
					}
					else
					{
						// Picker value has not been cached, so we need to ask the client for it...

						char* payloadDesc = (char*)malloc(sizeof(char) * (strlen(groupString) + strlen(paramString) + strlen(pickerType) + 64));
						sprintf(payloadDesc, "Group:[%s], Parameter:[%s], Picker:[%s], MaxVariants:[%d]\0", groupString, paramString, pickerType, maxVariants);
						sts = ClientTransact(methodDesc, METAFRAME_CLIENT_RQ_SETPICKER, clientGetPickerRespondedEvent, TRANSACTION_TIMEOUT(vChannel.channelTimeout), TRANSACTION_TIMEOUT_DESC, payloadDesc, METAFRAME_AGENT_RS_GETPICKER, "ZZZI", groupString, paramString, pickerType, maxVariants);
						free(payloadDesc);
					}

					free(pickerType);
				}
				else
				{
					errMsg = (char*)malloc(strlen(groupString) + 64);
					sprintf(errMsg, "Generalisation error: No Variants exist in Group: '%s'", groupString);
				}
			}
			else
			{
				errMsg = (char*)malloc(strlen(groupString) + 48);
				sprintf(errMsg, "Generalisation error: No such Group: '%s'", groupString);
			}
		}
		else
		{
			errMsg = (char*)malloc(64);
			sprintf(errMsg, "Generalisation error: No generalisation data is loaded");
		}
	}

	if (errMsg != NULL)
	{
		if ((sts = Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_GETLOCALSTRING_ERR, "")) == MESSAGE_SUCCESS)
		{
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Responded - %s", errMsg);
			sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_SCRIPTMSG, "SZI", CMD_FAIL, errMsg, 0);
		}

		free(errMsg);
	}


	free(groupString);
	free(paramString);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaGetWaitMulti(char *callingMethod)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));

	sprintf(methodDesc, "%s::ScapaGetWaitMulti\0", callingMethod);

	if ((sts = Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_WAITMULTI, "I", scapaWaitMulti)) == MESSAGE_SUCCESS)
		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - WaitMultiplier:[%d]", scapaWaitMulti);

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaMessage(char * callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	char *text = NULL;
	int statVal;
	short isStatus;

	sprintf(methodDesc, "%s::ScapaMsg\0", callingMethod);

	if((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "ZIS", &text, &statVal, &isStatus)) == MESSAGE_SUCCESS)
	{
		if (statVal >= 100)
			sprintf(methodDesc, "%s::Script_ScapaMsg2%s\0", callingMethod, isStatus?"Status":"");
		else if (isStatus)
			sprintf(methodDesc, "%s::%s\0", callingMethod, "Script__ScapaMsgStatus");

		if ((sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_SCRIPTMSG, "SZIS", CMD_SUCCESS, text, statVal, isStatus)) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - Msg:[%s]", text);
	}

	free(text);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaGetState(char *callingMethod)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int stateVal = GetScriptState(scriptCmdIndex);

	sprintf(methodDesc, "%s::ScapaGetState\0", callingMethod);

	if ((sts = Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_GETSTATE, "I", stateVal)) == MESSAGE_SUCCESS)
		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - ScriptIndex:[%d], State:[%d]", scriptCmdIndex, stateVal);

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaSetState(char *callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int state;

	sprintf(methodDesc, "%s::ScapaSetState\0", callingMethod);
			
	if((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "I", &state)) == MESSAGE_SUCCESS)
	{
		SetScriptState(methodDesc, scriptCmdIndex, state);

		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - ScriptIndex:[%d], State:[%d]", scriptCmdIndex, state);
	}

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaSetVerdict(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	char *verdict = NULL;
	char *description = NULL;
	char *options = NULL;

	sprintf(methodDesc, "%s::ScapaVerdict\0", callingMethod);

	if((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "ZZZ", &verdict, &description, &options)) == MESSAGE_SUCCESS)
	{
		char* fileName = (char*)malloc(sizeof(char) * (_MAX_PATH+1));
		char* modifiedDescription = (char*)malloc(sizeof(char) * (strlen(description) + 1));
		char* payloadDesc = NULL;
		
		sprintf(modifiedDescription, "\0");
		sprintf(fileName, "\0");

		if (options)
		{
			if (strstr(_strupr(options), "SERVER"))
			{
				TCHAR  serverName[256];
				DWORD  bufCharCount = 256;
				GetComputerName(serverName, &bufCharCount);

				modifiedDescription = (char*)realloc(modifiedDescription, sizeof(char) * (strlen(modifiedDescription) + strlen(serverName) + 16));

				sprintf(modifiedDescription + (sizeof(char) * strlen(modifiedDescription)), "%sServer[%s]\0", strlen(modifiedDescription) > 0 ? ", ":"", serverName);
			}

			if (strstr(_strupr(options), "USER"))
			{
				TCHAR  userName[256];
				DWORD  bufCharCount = 256;
				GetUserName(userName, &bufCharCount);

				modifiedDescription = (char*)realloc(modifiedDescription, sizeof(char) * (strlen(modifiedDescription) + strlen(userName) + 16));

				sprintf(modifiedDescription + (sizeof(char) * strlen(modifiedDescription)), "%sUser[%s]\0", strlen(modifiedDescription) > 0 ? ", ":"", userName);
			}

			if (strstr(_strupr(options), "TIMESTAMP"))
			{
				SYSTEMTIME sysTime;
				GetLocalTime(&sysTime);

				modifiedDescription = (char*)realloc(modifiedDescription, sizeof(char) * (strlen(modifiedDescription) + 24));

				sprintf(modifiedDescription + (sizeof(char) * strlen(modifiedDescription)), "%s%02d:%02d:%02d:%03d\0", strlen(modifiedDescription) > 0 ? ", ":"", sysTime.wHour, sysTime.wMinute, sysTime.wSecond, sysTime.wMilliseconds);
			}

			if (strstr(_strupr(options), "SCREENDUMP"))
				FileUtil::captureBitmap(NULL, logger, methodDesc, logData, fileName, "verdict", TRUE);
		}

		sprintf(modifiedDescription + (sizeof(char) * strlen(modifiedDescription)), "%s%s\0", strlen(modifiedDescription) > 0 ? " ":"", description);

		payloadDesc = (char*)malloc(sizeof(char) * (strlen(verdict) + strlen(fileName) + strlen(modifiedDescription) + 64));

		sprintf(payloadDesc, "Verdict:[%s], ScreenDump:[%s], Description:[%s]\0", verdict, fileName, modifiedDescription);

		sts = ClientTransact(methodDesc, METAFRAME_CLIENT_RS_VERDICT, clientSetVerdictRespondedEvent, TRANSACTION_TIMEOUT(vChannel.channelTimeout), TRANSACTION_TIMEOUT_DESC, payloadDesc, METAFRAME_AGENT_RQ_VERDICT, "ZZZZ", verdict, modifiedDescription, options, fileName);

		free(fileName);
		free(modifiedDescription);
		free(payloadDesc);
	}

	free(options);
	free(description);
	free(verdict);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaGetClientHostName(char* callingMethod)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));

	sprintf(methodDesc, "%s::ScapaGetClientHostName\0", callingMethod);

	sts = ClientTransact(methodDesc, METAFRAME_CLIENT_RS_GETCLIENTHOSTNAME, clientGetClientHostNameRespondedEvent, TRANSACTION_TIMEOUT(vChannel.channelTimeout), TRANSACTION_TIMEOUT_DESC, NULL, METAFRAME_AGENT_RQ_GETCLIENTHOSTNAME, "");

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaGetClientPID(char* callingMethod)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));

	sprintf(methodDesc, "%s::ScapaGetClientPID\0", callingMethod);

	sts = ClientTransact(methodDesc, METAFRAME_CLIENT_RS_GETCLIENTPID, clientGetClientPIDRespondedEvent, TRANSACTION_TIMEOUT(vChannel.channelTimeout), TRANSACTION_TIMEOUT_DESC, NULL, METAFRAME_AGENT_RQ_GETCLIENTPID, "");

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaGetClientAgentID(char* callingMethod)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));

	sprintf(methodDesc, "%s::ScapaGetClientAgentID\0", callingMethod);

	sts = ClientTransact(methodDesc, METAFRAME_CLIENT_RS_GETCLIENTAGENTID, clientGetClientAgentIDRespondedEvent, TRANSACTION_TIMEOUT(vChannel.channelTimeout), TRANSACTION_TIMEOUT_DESC, NULL, METAFRAME_AGENT_RQ_GETCLIENTAGENTID, "");

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaRunClientCommand(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	char *cmd = NULL;
	short wait = 0;
	int timeout = 0;

	sprintf(methodDesc, "%s::ScapaRunClientCommand\0", callingMethod);

	if((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "ZSI", &cmd, &wait, &timeout)) == MESSAGE_SUCCESS)
	{
		int transactTimeout = TRANSACTION_TIMEOUT(vChannel.channelTimeout);
		char* transactTimeoutDesc = NULL;
		char* payloadDesc = NULL;

		if (wait != 0 && timeout > 0)
		{
			transactTimeoutDesc = (char*)malloc(sizeof(char) * (strlen(TRANSACTION_TIMEOUT_DESC) + 64));
			sprintf(transactTimeoutDesc, "Command-Timeout (%d ms) + %s (%d ms)\0", timeout, TRANSACTION_TIMEOUT_DESC, TRANSACTION_TIMEOUT(vChannel.channelTimeout));

			transactTimeout += timeout;
		}
		else
		{
			transactTimeoutDesc = (char*)malloc(sizeof(char) * (strlen(TRANSACTION_TIMEOUT_DESC) + 1));
			sprintf(transactTimeoutDesc, "%s\0", TRANSACTION_TIMEOUT_DESC);
		}

		payloadDesc = (char*)malloc(sizeof(char) * (strlen(cmd) + 64));

		sprintf(payloadDesc, "Cmd:[%s], Wait:[%s], Timeout:[%d ms]\0", present(cmd), presentBoolean(wait!=0), timeout);  

		sts = ClientTransact(methodDesc, METAFRAME_CLIENT_RS_RUNCLIENTCOMMAND, clientRunClientCommandRespondedEvent, transactTimeout, transactTimeoutDesc, payloadDesc, METAFRAME_AGENT_RQ_RUNCLIENTCOMMAND, "ZSI", cmd, wait, timeout);

		free(transactTimeoutDesc);
		free(payloadDesc);
	}

	free(cmd);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaGetNamedStateInt(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	char* name = NULL;

	sprintf(methodDesc, "%s::ScapaGetNamedStateInt\0", callingMethod);
			
	if ((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "Z", &name)) == MESSAGE_SUCCESS)
	{
		int stateVal = GetScriptNamedStateInt(methodDesc, scriptCmdIndex, name);

		if ((sts = Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_GET_NAMED_STATE_INT, "I", stateVal)) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - State:[%s], Value:[%d]", name, stateVal);
	}
			
	free(name);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaSetNamedStateInt(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	char* name = NULL;
	int value = 0;

	sprintf(methodDesc, "%s::ScapaSetNamedStateInt\0", callingMethod);

	if((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "ZI", &name, &value)) == MESSAGE_SUCCESS)
	{
		SetScriptNamedStateInt(methodDesc, scriptCmdIndex, name, value);

		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - State:[%s], Value:[%d]", name, value);
	}

	free(name);
	free(methodDesc);
	
	return sts;
}

int MetaFrameAgent::ScapaGetNamedStateStr(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	char* name = NULL;

	sprintf(methodDesc, "%s::ScapaGetNamedStateStr\0", callingMethod);
	
	if (req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "Z", &name) == MESSAGE_SUCCESS)
	{
		char* value = NULL;

		GetScriptNamedStateStr(methodDesc, scriptCmdIndex, name, &value);

		if ((sts = Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_GET_NAMED_STATE_STR, "Z", value)) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - State:[%s], Value:[%s]", name, value);

		free(value);
	}
	
	free(name);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaSetNamedStateStr(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	char* name = NULL;
	char* value = NULL;

	sprintf(methodDesc, "%s::ScapaSetNamedStateStr\0", callingMethod);

	if((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "ZZ", &name, &value)) == MESSAGE_SUCCESS)
	{
		SetScriptNamedStateStr(methodDesc, scriptCmdIndex, name, value);

		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - State:[%s], Value:[%s]", name, value);
	}
			
	free(name);
	free(value);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaStillRunning(char* callingMethod)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));

	sprintf(methodDesc, "%s::ScapaStillRunning\0", callingMethod);

	sts = ClientTransact(methodDesc, METAFRAME_CLIENT_SCRIPT_RS_STILL_RUNNING, clientScriptStillRunningRespondedEvent, TRANSACTION_TIMEOUT(vChannel.channelTimeout), TRANSACTION_TIMEOUT_DESC, NULL, METAFRAME_AGENT_SCRIPT_RQ_STILL_RUNNING, "");
	
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaScreenDump(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	char *location = NULL;
	char *name = NULL;
	char *msg = NULL;

	sprintf(methodDesc, "%s::ScapaSetNamedStateStr\0", callingMethod);

	if((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "ZZZ", &location, &name, &msg)) == MESSAGE_SUCCESS)
	{
		FileUtil::captureBitmap(NULL, logger, methodDesc, logData, location, name, FALSE);

		if ((sts = Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_SCREENDUMP, "")) == MESSAGE_SUCCESS)
			sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_SCRIPTMSG, "SZI", CMD_SUCCESS, msg, 99);
	}

	free(location);
	free(name);
	free(msg);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaStopScript(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char *msg = NULL;
	int retval = 0;

	sprintf(methodDesc, "%s::ScapaStopScript\0", callingMethod);

	if((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "ZI", &msg, &retval)) == MESSAGE_SUCCESS)
		if ((sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_STOP_SCRIPT, "ZIII", msg, retval, totalTaskWait, totalRVTaskWait)) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - ReturnCode:[%d], TotalWait:[%d ms], TotalRendezvousWait:[%d ms]", retval, totalTaskWait, totalRVTaskWait);

	scriptStoppedItself = TRUE;

	free(msg);
	free(methodDesc);
	
	return sts;
}

int MetaFrameAgent::ScapaStopTest(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char *msg = NULL;
	int retval = 0;

	sprintf(methodDesc, "%s::ScapaStopTest\0", callingMethod);

	if((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "ZI", &msg, &retval)) == MESSAGE_SUCCESS)
		sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_STOP_TEST, "ZI", msg, retval);

	free(msg);
	free(methodDesc);
	
	return sts;
}

int MetaFrameAgent::ScapaTraceStats(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char* report = NULL;
	int duration;
	char* dcType = NULL;
	int sampleIndex;

	sprintf(methodDesc, "%s::ScapaTraceStats\0", callingMethod);

	if ((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "ZIZI", &report, &duration, &dcType, &sampleIndex)) == MESSAGE_SUCCESS)
		if ((sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_TRACE_STATS, "ZIZI", report, duration, dcType, sampleIndex)) == MESSAGE_SUCCESS)
			if (!winperfAgentRegistered && strcmp(dcType, "WINPERF") == 0)
				winperfAgentRegistered = TRUE;

	free(report);
	free(dcType);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaDecrypt(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	char* key = NULL;
	char* encrypted = NULL;

	sprintf(methodDesc, "%s::ScapaDecrypt\0", callingMethod);

	if ((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "ZZ", &key, &encrypted)) == MESSAGE_SUCCESS)
		sts = ClientTransact(methodDesc, METAFRAME_CLIENT_RS_DECRYPT, clientDecryptRespondedEvent, TRANSACTION_TIMEOUT(vChannel.channelTimeout), TRANSACTION_TIMEOUT_DESC, NULL, METAFRAME_AGENT_RQ_DECRYPT, "ZZ", key, encrypted);

	free(encrypted);
	free(key);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ClientTransact(char* methodDesc, int responseType, HANDLE synchEvent, int timeout, char* timeoutDesc, char* payloadDesc, int requestType, char* fmt, ...)
{
	int sts = MESSAGE_ERROR;
	Message msg;

	va_list list;
	va_start(list, fmt);

	if((sts = msg.PackMessage(NULL, logger, logData, methodDesc, requestType, fmt, list)) == MESSAGE_SUCCESS)
	{
		if ((sts = vChannel.SendMsgToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, &msg)) == MESSAGE_SUCCESS)
		{
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Requested%s%s", notEmpty(payloadDesc)?" - ":"", notEmpty(payloadDesc)?payloadDesc:"");

			sts = AwaitClientResponse(methodDesc, responseType, synchEvent, timeout, timeoutDesc);
		}
	}

	va_end(list);
	
	msg.FreeData();

	return sts;
}

int MetaFrameAgent::AwaitClientResponse(char* methodDesc, int responseType, HANDLE synchEvent, int timeout, char* timeoutDesc)
{
	int sts = MESSAGE_ERROR;
	DWORD waitResult;
	char msgTypeName[64];

	Message::GetMessageTypeName(responseType, msgTypeName);

	logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Waiting for %s response message from %s - %s (%d ms)", msgTypeName, CLIENT_DESC, timeoutDesc, timeout);

	if ((waitResult = WaitForSingleObject(synchEvent, timeout)) != WAIT_OBJECT_0)
	{
		char* errMsg = NULL;

		if (waitResult == MESSAGE_TIMEOUT)
		{
			errMsg = (char*)malloc(sizeof(char) * (strlen(CLIENT_DESC) + strlen(timeoutDesc) + 76));
			sprintf(errMsg, "Timed-out waiting for response from %s - Timeout:%d ms (%s)\0", CLIENT_DESC, timeout, timeoutDesc);

			sts = MESSAGE_TIMEOUT;
		}
		else
		{
			errMsg = (char*)malloc(sizeof(char) * (strlen(CLIENT_DESC) + 48));
			sprintf(errMsg, "Connection to %s lost unexpectedly\0", CLIENT_DESC);
		}

		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, errMsg);

		ScriptFailedByServer(methodDesc, errMsg);
		
		free(errMsg);
	}
	else
		sts = MESSAGE_SUCCESS;

	return sts;
}

void MetaFrameAgent::stopAllActiveTimers(char* callingMethod, BOOL success)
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
							if (vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_SCAPATIMER, "ZIIIZ", name, (int)time, (int)wait, success ? 0 : 1, timers->GetTimerDS(timerIndex)) == MESSAGE_SUCCESS)
								timers->LogTimerAction(methodDesc, logger, logData, NULL, timerIndex, success ? BBEXTERN_RQ_TIMER_FINISH : BBEXTERN_RQ_TIMER_FAIL);
						}
						else
							logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Cannot %s invalid Timer:[%s] - Time:[%ll] cannot be less than Wait:[%ll]", success ? "finish" : "fail", name, time, wait);

					}
					else
						logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Cannot %s invalid Timer:[%s] - Invalid Wait:[%ll]", success ? "finish" : "fail", name, wait);
				}
				else
					logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Cannot %s invalid Timer:[%s] - Invalid Time:[%ll]", success ? "finish" : "fail", name, time);
			}

			timers->Initialise(timerIndex);
		}
	}

	free(methodDesc);
}

BOOL MetaFrameAgent::ClaimScriptFailure(char* callingMethod)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	boolean granted = FALSE;

	EnterCriticalSection(&scriptFailureCS);

	sprintf(methodDesc, "%s::ClaimScriptFailure\0", callingMethod);

	if ((granted = WaitForSingleObject(scriptFailedEvent, 0) == WAIT_TIMEOUT))
		SetEvent(scriptFailedEvent);

	logger->Log(NULL, granted?LOG_DEBUG:LOG_VERBOSE, 0, methodDesc, logData, "%s", granted?"Granted":"Denied - Script failure is already being handled");

	LeaveCriticalSection(&scriptFailureCS);

	return granted;
}

DWORD WINAPI RunScriptThreadProc(LPVOID lpParameter)
{
	((MetaFrameAgent*)lpParameter)->RunScript();
	return 0;
}

int MetaFrameAgent::StartScript(char* callingMethod)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	int sts = MESSAGE_ERROR;
	DWORD tid = 0;

	sprintf(methodDesc, "%s::StartScript\0", callingMethod);

	if (serviceScriptThread)
	{
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Internal - Script thread handle already open - Closing now");
		
		CloseHandle(serviceScriptThread);
		serviceScriptThread = NULL;
	}
	
	if ((serviceScriptThread = CreateThread(NULL, 0, &RunScriptThreadProc, this, 0, &tid)))
		sts = MESSAGE_SUCCESS;
	else
		logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "System.CreateThread() failed");

	free(methodDesc);

	return sts;
}

BOOL MetaFrameAgent::IsScriptRunning(int timeout)
{
	return serviceScriptThread && WaitForSingleObject(serviceScriptThread, timeout) == WAIT_TIMEOUT;
}

BOOL MetaFrameAgent::StopScriptProcess(char* callingMethod, BOOL waitForScript, char** errMsg)
{
	BOOL cleanStop = FALSE;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 48));
	
	sprintf(methodDesc, "%s::StopScript(Wait:[%s])\0", callingMethod, presentBoolean(waitForScript));

	EnterCriticalSection(&scriptTerminationCS);

	if (scriptCmdProcess.hProcess == NULL && scriptProcess == NULL)
	{
		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Script is already terminated.");
		cleanStop = TRUE;
	}
	else
	{
		if (waitForScript)
		{
			DWORD timeout = unModScript?scriptScapaMainLoopTimeout:scriptShutdownTimeout;
			char* timeoutDesc = NULL;

			Logger::logTimeout(timeout, unModScript?SCRIPT_EXECUTION_TIMEOUT_DESC:SCRIPT_SHUTDOWN_TIMEOUT_DESC, &timeoutDesc);

			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Await script command process completion - %s", timeoutDesc);

			if (WaitForSingleObject(scriptProcess?scriptProcess:scriptCmdProcess.hProcess, timeout) != WAIT_TIMEOUT)
			{
				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Script command process completed successfully");
				cleanStop = TRUE;
			}
			else
			{
				*errMsg = (char*)realloc(*errMsg, sizeof(char) * (strlen(timeoutDesc) + 48));
				sprintf(*errMsg, "%s (%d ms) triggered\0", timeoutDesc, timeout);

				logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, *errMsg);

				if (doScreenDumpOnTimeout)
				{
					char* fileName = (char*)malloc(sizeof(char) * MAX_PATH);
					FileUtil::captureBitmap(NULL, logger, methodDesc, logData, fileName, unModScript ? SCRIPT_EXECUTION_TIMEOUT_DESC : SCRIPT_SHUTDOWN_TIMEOUT_DESC, TRUE);
					free(fileName);
				}
			}

			free(timeoutDesc);
		}

		DisconnectScriptPipe(methodDesc);	// Seems best to disconnect the named pipes before terminating the script process. Metagent crashes were observed on Win 2003 R2 when this was not the case.

		if (!cleanStop)
		{
			BOOL terminationProblems = FALSE;

			if (scriptCmdProcess.hProcess && WaitForSingleObject(scriptCmdProcess.hProcess, 0) == WAIT_TIMEOUT)
			{
				if (TerminateProcess(scriptCmdProcess.hProcess, PROCESS_TERMINATE))
					logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Successfully force-terminated the script %sprocess.", scriptProcess?"launch command ":"");
				else
				{
					logger->Log(NULL, LOG_WARNING, GetLastError(), methodDesc, logData, "Failed to force-terminate the script %sprocess", scriptProcess?"launch command ":"");
					terminationProblems = TRUE;
				}
			}
				
			if (scriptProcess && WaitForSingleObject(scriptProcess, 0) == WAIT_TIMEOUT)
			{
				if (TerminateProcess(scriptProcess, PROCESS_TERMINATE))
					logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Successfully force-terminated the script process.");
				else
				{
					logger->Log(NULL, LOG_WARNING, GetLastError(), methodDesc, logData, "Failed to force-terminate the script process");
					terminationProblems = TRUE;
				}
			}

			if (terminationProblems)
			{
				char terminationProblemDesc[] = "Failed to force-terminate the script process";

				if (notEmpty(*errMsg))
				{
					*errMsg = (char*)realloc(*errMsg, sizeof(char) * (strlen(*errMsg) + strlen(terminationProblemDesc) + 16));
					sprintf(*errMsg + (sizeof(char) * strlen(*errMsg)), " (Warning: %s)\0", terminationProblemDesc);
				}
				else
				{
					*errMsg = (char*)realloc(*errMsg, sizeof(char) * (strlen(terminationProblemDesc) + 1));
					sprintf(*errMsg, "%s\0", terminationProblemDesc);
				}
			}
			else
				cleanStop = !waitForScript;
		}

		if (scriptCmdProcess.hProcess)
		{
			CloseHandle(scriptCmdProcess.hProcess);
			scriptCmdProcess.hProcess = NULL;
		}

		if (scriptCmdProcess.hThread)
		{
			CloseHandle(scriptCmdProcess.hThread);
			scriptCmdProcess.hThread = NULL;
		}

		if (scriptProcess)
		{
			CloseHandle(scriptProcess);
			scriptProcess = NULL;
		}
	}

	LeaveCriticalSection(&scriptTerminationCS);

	free(methodDesc);

	return cleanStop;
}

BOOL MetaFrameAgent::StopScriptAndServiceThread(char* callingMethod, BOOL waitForScript)
{
	BOOL stopped = FALSE;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	char *errMsg = NULL;
	
	sprintf(methodDesc, "%s::StopScriptAndServiceThread\0", callingMethod);

	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "WaitForScript:[%s]", waitForScript?"TRUE":"FALSE");

	stopped = StopScriptProcess(methodDesc, waitForScript, &errMsg);

	// These two shouldn't really be necessary, since these threads should terminate naturally as a result of the script process termination...however, they shouldn't do any harm, so, just in case...
	StopServiceScriptThread(methodDesc);
	//StopTestStopDetector(methodDesc);

	free(errMsg);
	free(methodDesc);

	return stopped;
}

void MetaFrameAgent::StopServiceScriptThread(char* callingMethod)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	
	sprintf(methodDesc, "%s::StopServiceScriptThread\0", callingMethod);

	// The service script thread could be waiting on any one of these events
	SetEvent(scapaSleepInterruptedEvent);
	SetEvent(clientBeginLoopRespondedEvent);
	SetEvent(clientRendezvousRespondedEvent);
	SetEvent(clientGetPickerRespondedEvent);
	SetEvent(clientSetVerdictRespondedEvent);
	SetEvent(clientDecryptRespondedEvent);
	SetEvent(clientGetClientHostNameRespondedEvent);
	SetEvent(clientGetClientPIDRespondedEvent);
	SetEvent(clientGetClientAgentIDRespondedEvent);
	SetEvent(clientRunClientCommandRespondedEvent);
	SetEvent(clientScriptStillRunningRespondedEvent);

	if (IsScriptRunning(3000))
	{
		TerminateThread(serviceScriptThread, THREAD_TERMINATE);
		CloseHandle(serviceScriptThread);
		serviceScriptThread = NULL;

		logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Service-Script-Thread has been terminated forcibly.");
	}
	else
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Service-Script-Thread self-terminated cleanly.");

	free(methodDesc);
}

int MetaFrameAgent::ScriptFailedByServer(char* callingMethod, char* errorMsg)
{
	int sts = MESSAGE_ERROR;
	char *methodDesc = NULL;
	char *tmp = NULL;
		
	methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(METAGENT_DESC) + 24));
	sprintf(methodDesc, "%s::ScriptFailTrappedBy%s\0", callingMethod, METAGENT_DESC);

	if (GetScriptState(scriptCmdIndex) == 0)
		SetScriptState(methodDesc, scriptCmdIndex, 1);

	if (notEmpty(errorMsg))
	{
		tmp = (char*)realloc(tmp, sizeof(char) * (strlen(errorMsg) + 1));
		sprintf(tmp, "%s\0", errorMsg);
	}
	else
	{
		tmp = (char*)realloc(tmp, sizeof(char) * 48);
		sprintf(tmp, "No further information available\0");
	}

	if (notEmpty(currentScriptCmd) && !strstr(tmp, currentScriptCmd))
	{
		tmp = (char*)realloc(tmp, sizeof(char) * (strlen(tmp) + strlen(currentScriptCmd) + 16));
		sprintf(tmp + (sizeof(char) * strlen(tmp)), " - Script:[%s]\0", currentScriptCmd);
	}
	
	logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, tmp);

	sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_SCRIPT_FAILED, "Z", tmp);

	free(tmp);
	free(methodDesc);

	return sts;
}

/*
int MetaFrameAgent::ScriptFailedByClient(char* callingMethod, char* errorMsg, BOOL doit)
{
	int sts = MESSAGE_ERROR;
	char *methodDesc = NULL;
	char *tmp = NULL;

	methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(CLIENT_DESC) + 24));
	sprintf(methodDesc, "%s::ScriptFailTrappedBy%s\0", callingMethod, CLIENT_DESC);

	if (doit && GetScriptState(scriptCmdIndex) == 0)
		SetScriptState(methodDesc, scriptCmdIndex, 1);

	if (notEmpty(errorMsg))
	{
		tmp = (char*)realloc(tmp, sizeof(char) * (strlen(errorMsg) + 1));
		sprintf(tmp, "%s\0", errorMsg);
	}
	else
	{
		tmp = (char*)realloc(tmp, sizeof(char) * 48);
		sprintf(tmp, "No further information available\0");
	}

	if (notEmpty(currentScriptCmd) && !strstr(tmp, currentScriptCmd))
	{
		tmp = (char*)realloc(tmp, sizeof(char) * (strlen(tmp) + strlen(currentScriptCmd) + 16));
		sprintf(tmp + (sizeof(char) * strlen(tmp)), " - Script:[%s]\0", currentScriptCmd);
	}

	if (!doit)
	{
		tmp = (char*)realloc(tmp, sizeof(char) * (strlen(tmp) + strlen(METAGENT_DESC) + 24));
		sprintf(tmp + (sizeof(char) * strlen(tmp)), " - Already trapped by %s\0", METAGENT_DESC);
	}

	logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, tmp);

	sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_FAILSCRIPT, "SZ", doit, tmp);

	free(tmp);
	free(methodDesc);

	return sts;
}
*/

char* bytesToHex(char* bytesdata, int fsize)
{
	char a, b;
	char v;
	int hexsize;
	int hpointer, bpointer;
	char *hexfile;

	hexsize = fsize * 2;

	hexfile = (char*)malloc(hexsize + 1);
	memset(hexfile, '\0', (hexsize + 1));

	bpointer = 0;
	hpointer = 0;

	while (bpointer < fsize)
	{
		v = bytesdata[bpointer++];

		b = v & 0x0F;
		a = (v >> 4) & 0x0F;

		if (a < 10)
			a = 48 + a;
		else if (a >= 10)
			a = 65 + (a - 10);

		hexfile[hpointer++] = a;

		if (b < 10)
			b = 48 + b;
		else if (b >= 10)
			b = 65 + (b - 10);

		hexfile[hpointer++] = b;
	}

	return hexfile;
}

char* hexToBytes(char* hexdata, int hexsize)
{
	char *bytes;
	char a, b;
	char v;
	int bsize;
	int hpointer, bpointer;

	bsize = hexsize / 2;

	bytes = (char*)malloc(bsize + 1);
	memset(bytes, '\0', (bsize + 1));

	bpointer = 0;
	hpointer = 0;

	while (hpointer < hexsize)
	{
		a = hexdata[hpointer++];
		b = hexdata[hpointer++];

		if (a >= 65)
			a = a - 55;	//A-F
		else
			a = a - 48;	//0-9

		if (b >= 65)
			b = b - 55;	//A-F
		else
			b = b - 48;	//0-9

		v = ((0x0F & a) << 4) | (0x0F & b);

		bytes[bpointer++] = v;
	}

	return bytes;
}