#include "scapaapi.hpp"

int GetTaskIndexById(ScapaAPIClient *client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index)
{
	int rtn = FAILURE;

	*index = 0;

	if (id > 0)
	{
		while (*index < MAX_TASKS && tasks[*index].id != id)
			(*index)++;

		if (*index < MAX_TASKS)
		{
			rtn = SUCCESS;

			if (log)
				logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Found '%s%d' (remoteId:%d) at %ss[%d]", TASK_PREFIX, id, tasks[*index].taskID, TASK_DESC, *index);
		}
		else
			rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %s%d not found in %ss[]", FAILURE_DESC, TASK_PREFIX, id, TASK_DESC) : FAILURE;
	}
	else
		rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %d is not a valid %s id.", FAILURE_DESC, id, TASK_DESC) : FAILURE;

	return rtn;
}

int NewTask(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int controllerId, int* index)
{
	int rtn = FAILURE;
	
	*index = 0;

	while (*index < MAX_TASKS && tasks[*index].id > 0)
		(*index)++;

	if (*index < MAX_TASKS)
	{
		int tmp, newId = logger->NewID();

		while (GetTaskIndexById(client, FALSE, errId, errMsgLen, methodDesc, newId, &tmp) == SUCCESS)
			newId = logger->NewID();

		tasks[*index].id = newId;
		tasks[*index].controllerID = controllerId;
		tasks[*index].taskID = 0;

		rtn = SUCCESS;

		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, methodDesc, "Created new %s '%s%d' at %ss[%d]", TASK_DESC, TASK_PREFIX, tasks[*index].id, TASK_DESC, *index);
	}
	else
	{
		*index = -1;
		rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - Exceeded max concurrent %ss (%d)", FAILURE_DESC, TASK_DESC, MAX_TASKS);
	}

	return rtn;
}

void clearTaskSlot(int index)
{
	tasks[index].id = 0;
	tasks[index].taskID = 0;
	tasks[index].controllerID = 0;
}

int CreateTask(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int controllerID, int *taskID, char* seed, BOOL empty)
{
	int rtn = FAILURE;
	int taskIndex = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, CONTROLLER, controllerID, empty ? TSK__CREATE_EMPTY : TSK__CREATE, "");

	EnterCriticalSection(&taskMngmntSerialiser);

	if ((rtn = NewTask(client, errId, errMsgLen, myMethodDesc, controllerID, &taskIndex)) == SUCCESS)
	{
		if ((rtn = IntTransaction(	client, errId, errMsgLen, myMethodDesc, CONTROLLER, controllerID, empty ? TSK__CREATE_EMPTY : TSK__CREATE,
									"RemoteTaskId", (unsigned int*)&tasks[taskIndex].taskID,
									"Z",
									BEHAVIOUR_DESC, seed)) == SUCCESS)
			*taskID = tasks[taskIndex].id;
		else
			clearTaskSlot(taskIndex);
	}

	LeaveCriticalSection(&taskMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JCreateTask(JNIEnv* env, jobject caller, char *methodDesc, BOOL empty)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int controllerID = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, CONTROLLER, controllerID, empty ? TSK__CREATE_EMPTY : TSK__CREATE, "");

	if ((rtn = GetControllerID(&errId, &errMsgLen, myMethodDesc, env, caller, &controllerID)) == SUCCESS) // Get the Controller ID from the calling class
	{
		char* seed = NULL;
		if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getSeed", &seed)) == SUCCESS)
		{
			int taskID = 0;

			if ((rtn = CreateTask(NULL, &errId, &errMsgLen, myMethodDesc, controllerID, &taskID, seed, empty)) == SUCCESS)
				rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, taskID);
		}
		free(seed);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);		// Throw a ScapaAPIException (if rtn is non-zero)

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int DestroyTask(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int taskID)
{
	int rtn = FAILURE;
	int taskIndex = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, TASK, taskID, TSK__DESTROY, "");

	EnterCriticalSection(&taskMngmntSerialiser);

	if ((rtn = GetTaskIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, taskID, &taskIndex)) == SUCCESS)
		if ((rtn = VoidTransaction(client, errId, errMsgLen, myMethodDesc, TASK, taskID, TSK__DESTROY, NULL)) == SUCCESS)
			clearTaskSlot(taskIndex);

	LeaveCriticalSection(&taskMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JDestroyTask(JNIEnv* env, jobject caller, char *methodDesc)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int taskID = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, TASK, taskID, TSK__DESTROY, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &taskID)) == SUCCESS)
	{
		freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, TASK, taskID, TSK__DESTROY, "");

		if ((rtn = DestroyTask(NULL, &errId, &errMsgLen, myMethodDesc, taskID)) == SUCCESS)
			rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, 0);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}