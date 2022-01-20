#include "scapaapi.hpp"

int GetTestControllerIndexById(ScapaAPIClient *client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index)
{
	int rtn = FAILURE;

	*index = 0;

	if (id > 0)
	{
		while (*index < MAX_TEST_CONTROLLERS && testControllers[*index].id != id)
			(*index)++;

		if (*index < MAX_TEST_CONTROLLERS)
		{
			rtn = SUCCESS;

			if (log)
				logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Found %s%d at %ss[%d]", TEST_CONTROLLER_PREFIX, id, TESTCONTROLLER_DESC, *index);
		}
		else
			rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %s%d not found in %ss[]", FAILURE_DESC, TEST_CONTROLLER_PREFIX, id, TESTCONTROLLER_DESC) : FAILURE;
	}
	else
		rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %d is not a valid %s connection id", FAILURE_DESC, id, TESTCONTROLLER_DESC) : FAILURE;

	return rtn;
}

int NewTestController(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int controllerId, int* index)
{
	int rtn = FAILURE;

	*index = 0;

	while (*index < MAX_TEST_CONTROLLERS && testControllers[*index].id > 0)
		(*index)++;

	if (*index < MAX_TEST_CONTROLLERS)
	{
		int id, tmp;

		id = logger->NewID();

		while (GetTestControllerIndexById(client, FALSE, errId, errMsgLen, methodDesc, id, &tmp) == SUCCESS)
			id = logger->NewID();

		testControllers[*index].id = id;
		testControllers[*index].controllerID = controllerId;

		InitializeCriticalSection(&testControllers[*index].cs);
		logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Initialized CritSec:[%p] for %s%d", &testControllers[*index].cs, TEST_CONTROLLER_PREFIX, id);

		rtn = SUCCESS;

		if (logger)
			logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, methodDesc, "Created new %s '%s%d' at %ss[%d]", TESTCONTROLLER_DESC, TEST_CONTROLLER_PREFIX, id, TESTCONTROLLER_DESC, *index);
	}
	else
		if (logger)
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - Exceeded max concurrent %s connections (%d)", FAILURE_DESC, TESTCONTROLLER_DESC, MAX_TEST_CONTROLLERS);

	return rtn;
}


int CreateTestController(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int controllerID, short functionId, int testControllerPort, int *newTestControllerId)
{
	int rtn = FAILURE;
	int controllerIndex;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, CONTROLLER, controllerID, functionId, "");

	*newTestControllerId = 0;

	if ((rtn = GetControllerIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, controllerID, &controllerIndex)) == SUCCESS)
	{
		char connectBackPortStr[16];
		int testControllerConnectBackPort = connectBackPort;
		BOOL carryOn = TRUE;

		if (testControllerConnectBackPort)	// If the connect back port is non-zero, find out if the Scapa Controller is local...
		{
			struct sockaddr_in sa;
			int sa_len = sizeof(struct sockaddr);

			int socket = *(&controllers[controllerIndex].channel.impl.sock.a);		// Get the Scapa Controller connection socket

			if (carryOn = (getpeername(socket, (struct sockaddr *)&sa, &sa_len) == 0))	// Get the address of the Scapa Controller from the socket
			{
				char controllerIP[24];

				sprintf(controllerIP, "%s\0", inet_ntoa(sa.sin_addr));			// Get the address of the Scapa Controller as an ip string

				if (isLocalHost(client, myMethodDesc, controllerIP))			// Check if the ip string is local
					testControllerConnectBackPort = 0;							// If it is, we can safely use zero as the connect back port
			}
			else
				rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_CONNECTIVITY, errId, errMsgLen, myMethodDesc, "%s - Unable to determine if ScapaController is local - System.getpeername() failed - WSAGetLastError() returns:[%d]", FAILURE_DESC, WSAGetLastError());
		}

		if (carryOn)
		{
			int testControllerIndex = 0;

			logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, myMethodDesc, "Using %s Connect-Back Port:[%d]", testControllerConnectBackPort ? "static" : "dynamic", testControllerConnectBackPort);

			sprintf(connectBackPortStr, "%d\0", testControllerConnectBackPort);		// Write the connect back port into a string

			EnterCriticalSection(&testControllerMngmntSerialiser);

			if ((rtn = NewTestController(client, errId, errMsgLen, myMethodDesc, controllerID, &testControllerIndex)) == SUCCESS)
			{
				if (SE_XChannelCreate(NULL, connectBackPortStr, "sock", &testControllers[testControllerIndex].channel) == SUCCESS)	// Create a server socket to accept the connect-back
				{
					int connectBackServerSock = *(&testControllers[testControllerIndex].channel.impl.sock.s);	// This is the connect-back server socket

					logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, myMethodDesc, "Created SE_XChannel:[%d]", &testControllers[testControllerIndex].channel);

					if (!testControllerConnectBackPort)		// If we're using dynamic port selection, we now have to find out which port was actually selected when creating the server socket
					{
						struct sockaddr_in sa;
						int sa_len = sizeof(struct sockaddr);

						if (getsockname(connectBackServerSock, (struct sockaddr *)&sa, &sa_len) == 0)	// Get the address of the server socket
						{
							testControllerConnectBackPort = (int)ntohs(sa.sin_port);	// Get the port number of the server socket

							logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, myMethodDesc, "Dynamic Connect-Back Port:[%d]", testControllerConnectBackPort);
						}
						else
						{
							rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_CONNECTIVITY, errId, errMsgLen, myMethodDesc, "%s - Unable to determine dynamic connect-back port - System.getsockname() failed - WSAGetLastError() returns:[%d]", FAILURE_DESC, WSAGetLastError());
							carryOn = FALSE;
						}
					}

					if (carryOn)
					{
						CRITICAL_SECTION *pcs;
						
						startSerialTransaction(client, myMethodDesc, &controllers[controllerIndex].cs, &pcs);
						
						if ((rtn = SendShort(client, errId, errMsgLen, myMethodDesc, &controllers[controllerIndex].channel, functionId)) == SUCCESS)	// Instruct Scapa Controller to prepare to create a new Test Controller
						{
							if ((rtn = SendInt(client, errId, errMsgLen, myMethodDesc, &controllers[controllerIndex].channel, testControllerConnectBackPort)) == SUCCESS)	// Configure the new Test Controller with the 'Connect-Back' port
							{
								if (functionId != SC__CONNECT_TESTCONTROLLER_USING_PORT || (rtn = SendInt(client, errId, errMsgLen, myMethodDesc, &controllers[controllerIndex].channel, testControllerPort)) == SUCCESS)
								{
									if ((rtn = RecvResult(client, errId, errMsgLen, myMethodDesc, &controllers[controllerIndex].channel)) == SUCCESS)
									{
										if (SE_XChannelConnect(&testControllers[testControllerIndex].channel) == SUCCESS)	// Accept (wait-for) the connect-back
										{
											rtn = SUCCESS;	// Connect-Back succeeded!

											*newTestControllerId = testControllers[testControllerIndex].id;

											logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "%s - %s:[%s%d]", SUCCESS_DESC, TESTCONTROLLER_DESC, TEST_CONTROLLER_PREFIX, *newTestControllerId);
										}
										else
											rtn = logger->Log(client, LOG_ERROR, GetLastError(), ERRTYPE_CONNECTIVITY, errId, errMsgLen, myMethodDesc, "%s - Unable to receive 'Connect-Back' connection request from %s - SE_XChannelConnect() failed", FAILURE_DESC, TESTCONTROLLER_DESC);
									}
								}
							}
						}
						
						finishSerialTransaction(client, myMethodDesc, &pcs, rtn == SUCCESS);
					}

					closesocket(connectBackServerSock);	// Close the server socket
				}
				else
					rtn = logger->Log(client, LOG_ERROR, GetLastError(), ERRTYPE_CONNECTIVITY, errId, errMsgLen, myMethodDesc, "%s - Unable to create 'Connect-Back' server socket - SE_XChannelCreate() failed", FAILURE_DESC);

				if (rtn != SUCCESS)
				{
					int tmpErrId = 0, tmpErrMsgLen = 0;

					//	SE_XChannelDelete(&testControllers[testControllerIndex].channel);

					DeleteCriticalSection(&testControllers[testControllerIndex].cs);
					logger->Log(client, LOG_DEBUG, 0, 0, &tmpErrId, &tmpErrMsgLen, myMethodDesc, "Deleted CritSec:[%p] for %s%d - Connection Failed", &testControllers[controllerIndex].cs, TEST_CONTROLLER_PREFIX, testControllers[testControllerIndex].id);

					testControllers[testControllerIndex].id = 0;
					testControllers[testControllerIndex].controllerID = 0;
				}
			}

			LeaveCriticalSection(&testControllerMngmntSerialiser);
		}
	}

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int DestroyTestController(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int testControllerId, short functionId)
{
	int rtn = FAILURE;
	SE_XChannel channel;
	CRITICAL_SECTION *cs;
	int testControllerIndex;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, TEST_CONTROLLER, testControllerId, functionId, "");

	if ((rtn = SendInstruction(client, errId, errMsgLen, myMethodDesc, TEST_CONTROLLER, testControllerId, functionId, &channel, &cs)) == SUCCESS)
	{
		if (functionId == STC__DISCONNECT || functionId == STC__STOP_AND_DESTROY)
			rtn = RecvResult(client, errId, errMsgLen, myMethodDesc, &channel);

		finishSerialTransaction(client, myMethodDesc, &cs, TRUE);

		if (rtn == SUCCESS)
		{
			if ((rtn = GetTestControllerIndexById(client, FALSE, errId, errMsgLen, myMethodDesc, testControllerId, &testControllerIndex)) == SUCCESS)
			{
				EnterCriticalSection(&testControllerMngmntSerialiser);

				SE_XChannelDisconnect(&testControllers[testControllerIndex].channel);
				//SE_XChannelDelete(&testController->channel);
				// Note: SE_XChannelDelete is commented-out here because there seemed to be thread-safety issues (the wrong TestController channel was disconnected).
				// We're still not sure why this was, but stopping using SE_XChannelDelete seemed to fix it, and seems to do no harm (after lots of testing), so here we are...
				// Note: For consistency SE_XChannelDelete has been removed throughout the project, including for Controller connections.

				logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, myMethodDesc, "Disconnected SE_XChannel:[%p]", &testControllers[testControllerIndex].channel);

				DestroyTestComponents(client, errId, errMsgLen, myMethodDesc, testControllers[testControllerIndex].id);
				DestroyTelegrafWriters(client, errId, errMsgLen, myMethodDesc, testControllers[testControllerIndex].id);

				DeleteCriticalSection(&testControllers[testControllerIndex].cs);
				logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, myMethodDesc, "Deleted CritSec:[%p] for %s%d", &testControllers[testControllerIndex].cs, TEST_CONTROLLER_PREFIX, testControllers[testControllerIndex].id);

				testControllers[testControllerIndex].id = 0;
				testControllers[testControllerIndex].controllerID = 0;

				LeaveCriticalSection(&testControllerMngmntSerialiser);

				logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, SUCCESS_DESC);
			}
		}
	}

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JCreateTestController(JNIEnv* env, jobject caller, short functionId, int testControllerPort)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int testControllerID = 0;
	int controllerID = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, controllerID, functionId, "");

	if ((rtn = GetControllerID(&errId, &errMsgLen, myMethodDesc, env, caller, &controllerID)) == SUCCESS)
	{
		freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, controllerID, functionId, "");

		if ((rtn = CreateTestController(NULL, &errId, &errMsgLen, myMethodDesc, controllerID, functionId, testControllerPort, &testControllerID)) == SUCCESS)
			rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, testControllerID);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JDestroyTestController(JNIEnv* env, jobject caller, short functionId)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int testControllerId = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, TEST_CONTROLLER, testControllerId, functionId, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &testControllerId)) == SUCCESS)
	{
		freeMethod = constructMethodDesc(&myMethodDesc, NULL, TEST_CONTROLLER, testControllerId, functionId, "");

		rtn = DestroyTestController(NULL, &errId, &errMsgLen, myMethodDesc, testControllerId, functionId);
		rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, 0);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

void DestroyTestComponents(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int testControllerID)
{
	if (testControllerID > 0)
	{
		int i = 0;

		EnterCriticalSection(&testComponentMngmntSerialiser);

		for (i = 0; i<MAX_TEST_COMPONENTS; i++)
			if (testComponents[i].testControllerID == testControllerID)
			{
				logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "DestroyTestComponents(%s%d) - Emptying slot Components[%d] containing %s%d", TEST_CONTROLLER_PREFIX, testControllerID, i, TEST_COMPONENT_PREFIX, testComponents[i].id);

				clearTestComponentSlot(i);
			}

		LeaveCriticalSection(&testComponentMngmntSerialiser);
	}
}

void DestroyTelegrafWriters(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int testControllerID)
{
	if (testControllerID > 0)
	{
		int i = 0;

		EnterCriticalSection(&telegrafWriterMngmntSerialiser);

		for (i = 0; i < telegrafWritersCount; i++)
			if (telegrafWriters[i].testControllerID == testControllerID)
			{
				logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "DestroyTelegrafWriters(%s%d) - Emptying slot TelegrafWriters[%d] containing %s%d", TEST_CONTROLLER_PREFIX, testControllerID, i, TELEGRAF_WRITER_PREFIX, telegrafWriters[i].id);

				clearTelegrafWriter(&telegrafWriters[i]);
			}

		LeaveCriticalSection(&telegrafWriterMngmntSerialiser);
	}
}