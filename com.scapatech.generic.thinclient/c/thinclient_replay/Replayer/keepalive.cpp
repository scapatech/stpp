#include "replayer.hpp"

void Replayer::KeepAlive()
{
	char methodDesc[] = "KeepAlive";
	DWORD bigTimeout = 2500;	//(DWORD)(KEEP_ALIVE_PERIOD * 0.25);
	DWORD smallTimeout = 250;
	DWORD timeout = bigTimeout;
	DWORD lastKeepAliveTS = GetTickCount();
	int elapsedTimeSinceLastKeepAlive = 0;
	BOOL clientSideTimeout = FALSE;
	char* timeoutDesc = NULL;
	BOOL initialised = FALSE;

	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Started");

	// If the script is initialising, then KeepAlive must always wait for the script to reach ScapaAutoBeginLoop

	if (loopyScript && GetScriptState(methodDesc, NULL) == SCRIPT_INITIALISING)
		initialised = AwaitMessage(methodDesc, METAFRAME_AGENT_RS_AUTOBEGINLOOP, NULL) == REPLAYER_SUCCESS;

	// Thereafter the point of KeepAlive is to accomplish two mutually-exclusive things...
	//
	// 1. It should be highly responsive to interruption (so it can be stopped quickly). For this reason it needs to spend as much time as possible in WaitForSingleObject.
	// 2. But it should also handle any and all outstanding messges on the channel as quickly as possible, but also still stop as soon as possible after KeepAlive interruption is requested.

	logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Await interruption by test user - Timeout:[%d ms] - Initialised:[%s]", timeout, presentBoolean(initialised));

	lastKeepAliveTS = GetTickCount();
	Logger::logTimeout(KEEPALIVE_TIMEOUT(channelTimeout), KEEP_ALIVE_TIMEOUT_DESC, &timeoutDesc);

	//while (serverConnected && WaitForSingleObject(hKeepAliveEvent, timeout) == WAIT_TIMEOUT)
	while (!clientSideTimeout && IsConnected(methodDesc, NULL, LOG_ERROR) && WaitForSingleObject(hKeepAliveEvent, timeout) == WAIT_TIMEOUT)
	{
		Message message;// = new Message();

		if (HandleMessageCode(methodDesc, NULL, TRUE, Message::ReadMessage(readChannel, NULL, logger, logData, methodDesc, smallTimeout, "KeepAlive-QuickCheck-Timeout", LOG_VERBOSE, &message)) == REPLAYER_SUCCESS)
		{
			ProcessMessage(methodDesc, &message, NULL, TRUE);

			if (message.GetType() == METAFRAME_AGENT_RQ_KEEP_ALIVE)
				lastKeepAliveTS = GetTickCount();

			timeout = smallTimeout;
		}
		else
			timeout = bigTimeout;

		//delete(message);
		message.FreeData();

		elapsedTimeSinceLastKeepAlive = (int)(GetTickCount() - lastKeepAliveTS);

		logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Time elapsed since last KeepAlive - %lu ms - %s", elapsedTimeSinceLastKeepAlive, timeoutDesc);

		if ((clientSideTimeout = elapsedTimeSinceLastKeepAlive > KEEPALIVE_TIMEOUT(channelTimeout)))
		{
			char* reason = NULL;
			
			reason = (char*)malloc(sizeof(char) * (strlen(timeoutDesc) + 64));

			sprintf(reason, "Client-side %s triggered after %d ms\0", timeoutDesc, elapsedTimeSinceLastKeepAlive);

			AbandonSession(methodDesc, NULL, reason, REPLAYER_ERROR);

			free(reason);
		}
		else
			logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Waiting up to %lu ms for interruption by test user...", timeout);
	}

	logger->Log(NULL, serverConnected?LOG_DEBUG:LOG_WARNING, 0, methodDesc, logData, "Stopped (%s)", clientSideTimeout?"Keep-Alive timed-out on client":(serverConnected?"interrupted":"server connection broken"));

	free(timeoutDesc);
}

DWORD WINAPI MyKeepAliveThreadProc(LPVOID lpParameter)
{
	((Replayer*)lpParameter)->KeepAlive();
	return 0;
}

void Replayer::StartKeepAlive(char *callingMethod, SE_HANDLE *handle)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	
	sprintf(methodDesc, "%s::StartKeepAlive\0", callingMethod);

	if (handle)
	{
		DWORD tId = 0;

		StopKeepAlive(methodDesc, handle);

		if ((hKeepAliveThread = CreateThread(NULL, 0, &MyKeepAliveThreadProc, this, 0, &tId)) == NULL)
			logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to start KeepAlive - System.CreateThread() failed");
		else
			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "KeepAlive started!");
	}
	else
		logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Unexpected problem - KeepAlive called StartKeepAlive - Invalid operation - KeepAlive has not been started");

	free(methodDesc);
}

BOOL Replayer::StopKeepAlive(char *callingMethod, SE_HANDLE *handle)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	BOOL success = TRUE;

	sprintf(methodDesc, "%s::StopKeepAlive\0", callingMethod);

	if (handle)
	{
		if (IsKeepAliveRunning(0))
		{
			DWORD timeout = STD_SMALL_TIMEOUT;
			
			SetEvent(hKeepAliveEvent);	// Signal the KeepAlive thread to end

			if (IsKeepAliveRunning(100)) // Quick check to see if it finished immediately
			{
				if (loopyScript && GetScriptState(methodDesc, handle) == SCRIPT_INITIALISING)
				{	//
					// We have to assume the worst-case scenario in terms of a timeout when it comes to
					// waiting for the KeepAlive thread to complete script initialisation
					//
					// Thing is, the script could fail/timeout before initialising, but then the KeepAlive thread
					// will run the script cleanup command, and it could even abandon the session (if max script
					// recoveries is breached), so we have to accomodate the possibility of waiting for the session
					// to cleanup entirely
					//
					// There are various timeouts potentially involved here, and if any one of them is infinite, then really
					// the whole thing has to be infinite, but if they're all not infinite then we basicaly have to add
					// them all up and also add a transaction timeout for each
					//
					// There's an argument for just bypassing all this complexity and just using an infinite timeout since
					// we really do need to trust the KeepAlive thread to finish at some point anyway, but we just don't
					// like infinite timeouts. We like timeouts to be as short as possible
					//
					// So, the code in this scope is all just about calculating (and describing) the minimum
					// worst-case-scenario timeout
					//
					char* timeoutDesc1 = NULL;
					char* timeoutDesc2 = NULL;
					int transactionTimeoutCount = 1;

					timeout = INFINITE;
					
					timeoutDesc1 = (char*)realloc(timeoutDesc1, sizeof(char) * (strlen(SCRIPT_INITIALISATION_TIMEOUT_DESC) + 1));
					sprintf(timeoutDesc1, "%s\0", SCRIPT_INITIALISATION_TIMEOUT_DESC);

					if (scriptInitialisationTimeout > 0)
					{
						timeout = scriptInitialisationTimeout;

						if (isValid(scriptCleanupCommand))
						{
							if (scriptCleanupCommandTimeout > 0)
							{
								timeout += scriptCleanupCommandTimeout;

								timeoutDesc1 = (char*)realloc(timeoutDesc1, sizeof(char) * (strlen(timeoutDesc1) + strlen(SCRIPT_CLEANUP_CMD_TIMEOUT_DESC) + 4));
								sprintf(timeoutDesc1 + (sizeof(char) * strlen(timeoutDesc1)), " + %s\0", SCRIPT_CLEANUP_CMD_TIMEOUT_DESC);

								transactionTimeoutCount++;
							}
							else
							{
								timeout = INFINITE;

								timeoutDesc1 = (char*)realloc(timeoutDesc1, sizeof(char) * (strlen(SCRIPT_CLEANUP_CMD_TIMEOUT_DESC) + 1));
								sprintf(timeoutDesc1, "%s\0", SCRIPT_CLEANUP_CMD_TIMEOUT_DESC);
							}
						}

						if (timeout != INFINITE)
						{					
							if (isValid(sessionFinalisationCommand))
							{
								if (sessionFinalisationCommandTimeout > 0)
								{
									timeout += sessionFinalisationCommandTimeout;

									timeoutDesc1 = (char*)realloc(timeoutDesc1, sizeof(char) * (strlen(timeoutDesc1) + strlen(SESSION_FINALISATION_CMD_TIMEOUT_DESC) + 4));
									sprintf(timeoutDesc1 + (sizeof(char) * strlen(timeoutDesc1)), " + %s\0", SESSION_FINALISATION_CMD_TIMEOUT_DESC);

									transactionTimeoutCount++;
								}
								else
								{
									timeout = INFINITE;

									timeoutDesc1 = (char*)realloc(timeoutDesc1, sizeof(char) * (strlen(SESSION_FINALISATION_CMD_TIMEOUT_DESC) + 1));
									sprintf(timeoutDesc1, "%s\0", SESSION_FINALISATION_CMD_TIMEOUT_DESC);
								}
							}
						}

						if (timeout != INFINITE)
						{					
							if (sessionClientShutdownTimeout > 0)
							{
								timeout += sessionClientShutdownTimeout;

								timeoutDesc1 = (char*)realloc(timeoutDesc1, sizeof(char) * (strlen(timeoutDesc1) + strlen(SESSION_CLIENT_SHUTDOWN_TIMEOUT_DESC) + 4));
								sprintf(timeoutDesc1 + (sizeof(char) * strlen(timeoutDesc1)), " + %s\0", SESSION_CLIENT_SHUTDOWN_TIMEOUT_DESC);

								transactionTimeoutCount++;
							}
							else
							{
								timeout = INFINITE;

								timeoutDesc1 = (char*)realloc(timeoutDesc1, sizeof(char) * (strlen(SESSION_CLIENT_SHUTDOWN_TIMEOUT_DESC) + 1));
								sprintf(timeoutDesc1, "%s\0", SESSION_CLIENT_SHUTDOWN_TIMEOUT_DESC);
							}
						}

						if (timeout != INFINITE)
						{
							char* transDesc = (char*)malloc(sizeof(char) * (strlen(TRANSACTION_TIMEOUT_DESC) + 16));

							if (transactionTimeoutCount > 1)
								sprintf(transDesc, "(%s X %d)\0", TRANSACTION_TIMEOUT_DESC, transactionTimeoutCount);
							else
								sprintf(transDesc, "%s\0", TRANSACTION_TIMEOUT_DESC);

							timeoutDesc1 = (char*)realloc(timeoutDesc1, sizeof(char) * (strlen(timeoutDesc1) + strlen(transDesc) + 4));
							sprintf(timeoutDesc1 + (sizeof(char) * strlen(timeoutDesc1)), " + %s\0", transDesc);

							timeout += (TRANSACTION_TIMEOUT(channelTimeout) * transactionTimeoutCount);

							free(transDesc);
						}
					}

					if (timeout != INFINITE && logData->logLevel < LOG_VERBOSE)
					{
						timeoutDesc1 = (char*)realloc(timeoutDesc1, sizeof(char) * (strlen(SCRIPT_INITIALISATION_TIMEOUT_DESC) + 96));
						sprintf(timeoutDesc1, "%s plus extra for possibility of script failure and session finalisation\0", SCRIPT_INITIALISATION_TIMEOUT_DESC);
					}

					Logger::logTimeout(timeout, timeoutDesc1, &timeoutDesc2);
					logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "KeepAlive is waiting for Script initialisation - %s", timeoutDesc2);

					free(timeoutDesc1);
					free(timeoutDesc2);
				}
				else
				{
					char* timeoutDesc = NULL;
					timeout = STD_SMALL_TIMEOUT;

					Logger::logTimeout(timeout, SMALL_TIMEOUT_DESC, &timeoutDesc);
					logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Waiting for KeepAlive to stop - %s", timeoutDesc);

					free(timeoutDesc);
				}

				if (!IsKeepAliveRunning(timeout))
					logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "KeepAlive stopped");
				else
				{
					logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Unexpected problem - KeepAlive could not be interrupted - KeepAlive has not been stopped");
					//TerminateThread(hKeepAliveThread, THREAD_TERMINATE);
					success = FALSE;
				}
			}
		}
	}
	else
	{
		logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Unexpected problem - KeepAlive called StopKeepAlive - Invalid operation - KeepAlive has not been stopped");
		success = FALSE;
	}

	if (!IsKeepAliveRunning(0) && hKeepAliveThread)
	{
		CloseHandle(hKeepAliveThread);
		hKeepAliveThread = NULL;
	}

	free(methodDesc);

	return success;
}

BOOL Replayer::IsKeepAliveRunning(DWORD timeout)
{
	return hKeepAliveThread && WaitForSingleObject(hKeepAliveThread, timeout) == WAIT_TIMEOUT;
}



