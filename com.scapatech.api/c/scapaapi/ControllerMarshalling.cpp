#include "scapaapi.hpp"

int GetControllerIndexById(ScapaAPIClient *client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index)
{
	int rtn = FAILURE;

	*index = 0;

	if (id > 0)
	{
		while (*index < MAX_CONTROLLERS && controllers[*index].id != id)
			(*index)++;

		if (*index < MAX_CONTROLLERS)
		{
			rtn = SUCCESS;

			if (log)
				logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Found %s%d at %ss[%d]", SCAPA_CONTROLLER_PREFIX, id, CONTROLLER_DESC, *index);
		}
		else
			rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %s%d not found in %ss[]", FAILURE_DESC, SCAPA_CONTROLLER_PREFIX, id, CONTROLLER_DESC) : FAILURE;
	}
	else
		rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %d is not a valid %s connection id", FAILURE_DESC, id, CONTROLLER_DESC) : FAILURE;

	return rtn;
}

int NewController(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int* index)
{
	int rtn = FAILURE;

	*index = 0;

	while (*index < MAX_CONTROLLERS && controllers[*index].id > 0)
		(*index)++;

	if (*index < MAX_CONTROLLERS)
	{
		int id, tmp;

		id = logger->NewID();

		while (GetControllerIndexById(client, FALSE, errId, errMsgLen, methodDesc, id, &tmp) == SUCCESS)
			id = logger->NewID();

		controllers[*index].id = id;

		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, methodDesc, "Created new %s '%s%d' at %ss[%d]", CONTROLLER_DESC, SCAPA_CONTROLLER_PREFIX, id, CONTROLLER_DESC, *index);

		InitializeCriticalSection(&controllers[*index].cs);
		logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Initialized CritSec:[%p] for %s%d", &controllers[*index].cs, SCAPA_CONTROLLER_PREFIX, id);

		rtn = SUCCESS;
	}
	else
		rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - Exceeded max concurrent %s connections (%d)", FAILURE_DESC, CONTROLLER_DESC, MAX_CONTROLLERS);

	return rtn;
}

int ConnectController(ScapaAPIClient *client, int* errId, int* errMsgLen, short method, char *host, int port, int* newControllerId)
{
	int rtn = FAILURE;
	int controllerIndex;
	char kindStr[] = "sock";
	char portStr[10];
	char* hostStr = NULL;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, 0, method, "");

	int tmpErrId = 0, tmpErrMsgLen = 0;

	*newControllerId = 0;

	if (host && strlen(host))
		sprintf((hostStr = (char*)malloc(sizeof(char) * (strlen(host) + 1))), "%s\0", host);
	else
	{
		hostStr = (char*)malloc(sizeof(char) * 16);
		sprintf(hostStr, "%s\0", LOCALHOST);

		logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, myMethodDesc, "Host argument is %s - using default host (%s)", host ? "empty" : "null", hostStr);
	}

	if (port > 0)
		sprintf(portStr, "%d\0", port);
	else
	{
		sprintf(portStr, "%d\0", CONTROLLER_DEFAULT_PORT);
		logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, myMethodDesc, "Port argument is %d - using default port (%s)", port, portStr);
	}

	freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, 0, method, "%s:%s", hostStr, portStr);

	EnterCriticalSection(&controllerMngmntSerialiser);

	if ((rtn = NewController(client, errId, errMsgLen, myMethodDesc, &controllerIndex)) == SUCCESS)
	{
		if (SE_XChannelCreate(hostStr, portStr, kindStr, &controllers[controllerIndex].channel) == SUCCESS)
		{
			// Set timeout for connect-back
			//struct timeval timeout;
			//timeout.tv_sec = 30;
			//timeout.tv_usec = 0;
			//setsockopt(controller->channel.impl.sock.s, SOL_SOCKET, SO_RCVTIMEO, (char *)&timeout, sizeof(struct timeval));

			logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, myMethodDesc, "Created SE_XChannel:[%p]", &controllers[controllerIndex].channel);

			if (SE_XChannelConnect(&controllers[controllerIndex].channel) == SUCCESS)
			{
				// Set timeout for receiving data
				//setsockopt(controller->channel.impl.sock.a, SOL_SOCKET, SO_RCVTIMEO, (char *)&timeout, sizeof(struct timeval));

				// Do a ping to make sure it really is a Scapa Controller
				if ((rtn = VoidTransaction(client, errId, errMsgLen, myMethodDesc, CONTROLLER, controllers[controllerIndex].id, SC__PING, NULL)) == SUCCESS)
				{
					*newControllerId = controllers[controllerIndex].id;
					logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "%s - %s:[%s%d]", SUCCESS_DESC, CONTROLLER_DESC, SCAPA_CONTROLLER_PREFIX, *newControllerId);
				}
				else
					SE_XChannelDisconnect(&controllers[controllerIndex].channel);
			}
			else
				rtn = logger->Log(client, LOG_ERROR, GetLastError(), ERRTYPE_CONNECTIVITY, errId, errMsgLen, myMethodDesc, "%s - SE_XChannelConnect() failed", FAILURE_DESC);

			//if (rtn != SUCCESS)
			//	SE_XChannelDelete(&controller->channel);
		}
		else
			rtn = logger->Log(client, LOG_ERROR, GetLastError(), ERRTYPE_CONNECTIVITY, errId, errMsgLen, myMethodDesc, "%s - SE_XChannelCreate() failed", FAILURE_DESC);

		if (rtn != SUCCESS)
		{
			int tmpErrId = 0, tmpErrMsgLen = 0;

			DeleteCriticalSection(&controllers[controllerIndex].cs);
			logger->Log(client, LOG_DEBUG, 0, 0, &tmpErrId, &tmpErrMsgLen, myMethodDesc, "Deleted CritSec:[%p] for %s%d - Connection Failed", &controllers[controllerIndex].cs, SCAPA_CONTROLLER_PREFIX, controllers[controllerIndex].id);

			controllers[controllerIndex].id = 0;
		}
	}

	LeaveCriticalSection(&controllerMngmntSerialiser);

	free(hostStr);
	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JConnectController(JNIEnv* env, jobject caller, jstring jHost, jint jPort)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	char* host = NULL;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, 0, SC__CONNECT, "");

	if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jHost, &host)) == SUCCESS)
	{
		int controllerId = 0;

		freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, 0, SC__CONNECT, "%s:%d", host, (int)jPort);

		if ((rtn = ConnectController(NULL, &errId, &errMsgLen, SC__CONNECT, host, (int)jPort, &controllerId)) == SUCCESS)
			rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, controllerId);

		free(host);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int DisconnectController(ScapaAPIClient *client, int* errId, int* errMsgLen, int controllerId)
{
	int rtn = FAILURE;
	int controllerIndex;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, controllerId, SC__DISCONNECT, "");

	EnterCriticalSection(&controllerMngmntSerialiser);

	if ((rtn = GetControllerIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, controllerId, &controllerIndex)) == SUCCESS)
	{
		// Note: we can't use the appropriate generic transaction method here because SC__DISCONNECT doesn't return a result.

		CRITICAL_SECTION *cs;
		
		startSerialTransaction(client, myMethodDesc, &controllers[controllerIndex].cs, &cs);

		if ((rtn = SendShort(client, errId, errMsgLen, myMethodDesc, &controllers[controllerIndex].channel, SC__DISCONNECT)) == SUCCESS)
		{
			SE_XChannelDisconnect(&controllers[controllerIndex].channel);
			//SE_XChannelDelete(&testController->channel);
			logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, myMethodDesc, "Disconnected SE_XChannel:[%p]", &controllers[controllerIndex].channel);

			finishSerialTransaction(client, myMethodDesc, &cs, TRUE);

			DeleteCriticalSection(cs);
			logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, myMethodDesc, "Deleted CritSec:[%p] for %s%d", &controllers[controllerIndex].cs, SCAPA_CONTROLLER_PREFIX, controllers[controllerIndex].id);

			controllers[controllerIndex].id = 0;

			logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, SUCCESS_DESC);
		}
		else
			finishSerialTransaction(client, myMethodDesc, &cs, FALSE);
	}

	LeaveCriticalSection(&controllerMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JDisconnectController(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int controllerId = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, controllerId, SC__DISCONNECT, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &controllerId)) == SUCCESS)
	{
		freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, controllerId, SC__DISCONNECT, "");

		if ((rtn = DisconnectController(NULL, &errId, &errMsgLen, controllerId)) == SUCCESS)
			rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, 0);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	return rtn;
}

int IsControllerLocal(ScapaAPIClient *client, int* errId, int* errMsgLen, int controllerId, unsigned int* isLocal)
{
	int rtn = FAILURE;
	int controllerIndex;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, controllerId, SC__IS_LOCAL, "");

	if ((rtn = GetControllerIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, controllerId, &controllerIndex)) == SUCCESS)
	{
		//*isLocal = controllers[controllerIndex].channel.impl.sock.islocal;

		*isLocal = isLocalHost(client, myMethodDesc, controllers[controllerIndex].channel.impl.sock.host);

		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "%s - %s:[%s%d] - Host:[%s] - IsLocal:[%s]", SUCCESS_DESC, CONTROLLER_DESC, SCAPA_CONTROLLER_PREFIX, controllerId, controllers[controllerIndex].channel.impl.sock.host, *isLocal ? "true" : "false");
	}

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

jint JIsControllerLocal(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int controllerId = 0;
	char *myMethodDesc = NULL;
	unsigned int isLocal = 0;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, controllerId, SC__IS_LOCAL, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &controllerId)) == SUCCESS)
	{
		freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, controllerId, SC__IS_LOCAL, "");

		rtn = IsControllerLocal(NULL, &errId, &errMsgLen, controllerId, &isLocal);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return (jint)isLocal;
}



