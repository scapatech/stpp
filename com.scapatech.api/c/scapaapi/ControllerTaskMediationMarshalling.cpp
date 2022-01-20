#include "scapaapi.hpp"

int GetMediationIndexById(ScapaAPIClient *client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index)
{
	int rtn = FAILURE;

	*index = 0;

	if (id > 0)
	{
		while (*index < MAX_MEDIATIONS && mediations[*index].id != id)
			(*index)++;

		if (*index < MAX_MEDIATIONS)
		{
			rtn = SUCCESS;

			if (log)
				logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Found '%s%d' (RemoteId:%d) at %ss[%d]", MEDIATION_PREFIX, id, mediations[*index].mediationID, MEDIATION_DESC, *index);
		}
		else
			rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %s%d not found in %ss[]", FAILURE_DESC, MEDIATION_PREFIX, id, MEDIATION_DESC) : FAILURE;
	}
	else
		rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %d is not a valid %s id.", FAILURE_DESC, id, MEDIATION_DESC) : FAILURE;

	return rtn;
}

int NewMediation(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int taskId, int* index)
{
	int rtn = FAILURE;
	
	*index = 0;

	while (*index < MAX_MEDIATIONS && mediations[*index].id > 0)
		(*index)++;

	if (*index < MAX_MEDIATIONS)
	{
		int tmp, newId = logger->NewID();
		
		while (GetMediationIndexById(client, FALSE, errId, errMsgLen, methodDesc, newId, &tmp) == SUCCESS)
			newId = logger->NewID();

		mediations[*index].id = newId;
		mediations[*index].taskID = taskId;
		mediations[*index].mediationID = 0;

		rtn = SUCCESS;

		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, methodDesc, "Created new %s '%s%d' at %ss[%d]", MEDIATION_DESC, MEDIATION_PREFIX, mediations[*index].id, MEDIATION_DESC, *index);
	}
	else
	{
		*index = -1;
		rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - Exceeded max concurrent %ss (%d)", FAILURE_DESC, MEDIATION_DESC, MAX_MEDIATIONS);
	}

	return rtn;
}

void clearMediationSlot(int index)
{
	mediations[index].id = 0;
	mediations[index].mediationID = 0;
	mediations[index].taskID = 0;
}

int CreateAndStartMediation(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int taskID, char* mediatorId, int *mediationId)
{
	int rtn = FAILURE;
	int mediationIndex = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, TASK, taskID, MED__CREATE_START, "");

	EnterCriticalSection(&mediationMngmntSerialiser);

	if ((rtn = NewMediation(client, errId, errMsgLen, myMethodDesc, taskID, &mediationIndex)) == SUCCESS)
	{
		if ((rtn = IntTransaction(	client, errId, errMsgLen, myMethodDesc, TASK, taskID, MED__CREATE_START,
									"RemoteMediationId", (unsigned int*)&mediations[mediationIndex].mediationID,
									"Z",
									MEDIATOR_DESC, mediatorId)) == SUCCESS)
			*mediationId = mediations[mediationIndex].id;
		else
			clearMediationSlot(mediationIndex);
	}

	LeaveCriticalSection(&mediationMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JCreateAndStartMediation(JNIEnv* env, jobject caller, char *methodDesc, jstring jMediatorId)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int taskID = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, TASK, taskID, MED__CREATE_START, "");

	if ((rtn = GetTaskID(&errId, &errMsgLen, myMethodDesc, env, caller, &taskID)) == SUCCESS) // Get the Task ID from the calling class
	{
		char* mediatorId = NULL;

		if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jMediatorId, &mediatorId)) == SUCCESS)
		{
			int mediationId = 0;

			if ((rtn = CreateAndStartMediation(NULL, &errId, &errMsgLen, myMethodDesc, taskID, mediatorId, &mediationId)) == SUCCESS)
				rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, mediationId);

			free(mediatorId);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);	// Throw a ScapaAPIException (if rtn is non-zero)

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int DestroyMediation(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int mediationId)
{
	int rtn = FAILURE;
	int mediationIndex;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, MEDIATION, mediationId, MED__DESTROY, "");

	EnterCriticalSection(&mediationMngmntSerialiser);

	if ((rtn = GetMediationIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, mediationId, &mediationIndex)) == SUCCESS)
		if ((rtn = VoidTransaction(client, errId, errMsgLen, myMethodDesc, MEDIATION, mediationId, MED__DESTROY, NULL)) == SUCCESS)
			clearMediationSlot(mediationIndex);

	LeaveCriticalSection(&mediationMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JDestroyMediation(JNIEnv* env, jobject caller, char *methodDesc)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int mediationId = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, MEDIATION, mediationId, MED__DESTROY, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &mediationId)) == SUCCESS)
	{
		freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, MEDIATION, mediationId, MED__DESTROY, "");

		if ((rtn = DestroyMediation(NULL, &errId, &errMsgLen, myMethodDesc, mediationId)) == SUCCESS)
			rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, 0);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}