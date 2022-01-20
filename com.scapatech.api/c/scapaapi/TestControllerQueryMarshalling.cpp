#include "scapaapi.hpp"

int GetQueryIndexById(ScapaAPIClient* client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index)
{
	int rtn = FAILURE;

	*index = 0;

	if (id > 0)
	{
		while (*index < MAX_QUERIES && queries[*index].id != id)
			(*index)++;

		if (*index < MAX_QUERIES)
		{
			rtn = SUCCESS;

			if (log)
				logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Found %s%d (remoteId:%d) at %ss[%d]", TEST_CONTROLLER_QUERY_PREFIX, id, queries[*index].queryID, QUERY_DESC, *index);
		}
		else
			rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %s%d not found in %ss[]", FAILURE_DESC, TEST_CONTROLLER_QUERY_PREFIX, id, QUERY_DESC) : FAILURE;
	}
	else
		rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %d is not a valid %s id.", FAILURE_DESC, id, QUERY_DESC) : FAILURE;

	return rtn;
}

int NewQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, int testControllerId, int* index)
{
	int rtn = FAILURE;
	*index = 0;

	// Find first empty slot
	while (*index < MAX_QUERIES && queries[*index].id > 0)
		(*index)++;

	if (*index < MAX_QUERIES)
	{
		int tmp, newQueryId = logger->NewID();		// Generate a new public id for the new query

		// Double check the generated id isn't already being used
		while (GetQueryIndexById(client, FALSE, errId, errMsgLen, methodDesc, newQueryId, &tmp) == SUCCESS)
			newQueryId = logger->NewID();

		// Fill the empty slot with data for the new query
		queries[*index].id = newQueryId;
		queries[*index].testControllerID = testControllerId;
		queries[*index].queryID = 0;

		rtn = SUCCESS;

		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, methodDesc, "Created new %s '%s%d' at %ss[%d]", QUERY_DESC, TEST_CONTROLLER_QUERY_PREFIX, newQueryId, QUERY_DESC, *index);
	}
	else
	{
		*index = -1;
		rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - Exceeded max concurrent %ss (%d)", FAILURE_DESC, QUERY_DESC, MAX_QUERIES);
	}

	return rtn;
}

void ClearTestControllerQuerySlot(int index)
{
	queries[index].id = 0;
	queries[index].queryID = 0;
	queries[index].testControllerID = 0;
}

int CreateTestControllerQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int testControllerID, int *queryID, char* sql)
{
	int rtn = FAILURE;
	int queryIndex = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, TEST_CONTROLLER, testControllerID, STC_QUERY__CREATE, "");

	EnterCriticalSection(&queryMngmntSerialiser);

	if ((rtn = NewQuery(client, errId, errMsgLen, myMethodDesc, testControllerID, &queryIndex)) == SUCCESS)
	{
		if ((rtn = IntTransaction(	client, errId, errMsgLen, myMethodDesc, TEST_CONTROLLER, testControllerID, STC_QUERY__CREATE,
									"RemoteQueryId", (unsigned int*)&queries[queryIndex].queryID,
									"Z",
									SQL_STATEMENT_DESC, sql)) == SUCCESS)
			*queryID = queries[queryIndex].id;
		else
			ClearTestControllerQuerySlot(queryIndex);
	}
		
	LeaveCriticalSection(&queryMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JCreateTestControllerQuery(JNIEnv* env, jobject caller, char *methodDesc)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int testControllerID = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, TEST_CONTROLLER, testControllerID, STC_QUERY__CREATE, "");

	if ((rtn = GetTestControllerID(&errId, &errMsgLen, myMethodDesc, env, caller, &testControllerID)) == SUCCESS)
	{
		char* query = NULL;

		if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getQuery", &query)) == SUCCESS)
		{
			int queryID = 0;

			freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, TEST_CONTROLLER, testControllerID, STC_QUERY__CREATE, "");

			if ((rtn = CreateTestControllerQuery(NULL, &errId, &errMsgLen, myMethodDesc, testControllerID, &queryID, query)) == SUCCESS)
				rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, queryID);
		}
		free(query);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int DestroyTestControllerQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryID)
{
	int rtn = FAILURE;
	int queryIndex;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, QUERY, queryID, STC_QUERY__DESTROY, "");

	EnterCriticalSection(&queryMngmntSerialiser);

	if ((rtn = GetQueryIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, queryID, &queryIndex)) == SUCCESS)
		if ((rtn = VoidTransaction(client, errId, errMsgLen, myMethodDesc, QUERY, queryID, STC_QUERY__DESTROY, NULL)) == SUCCESS)
			ClearTestControllerQuerySlot(queryIndex);

	LeaveCriticalSection(&queryMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JDestroyTestControllerQuery(JNIEnv* env, jobject caller, char *methodDesc)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int queryID = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, QUERY, queryID, STC_QUERY__DESTROY, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryID)) == SUCCESS)
	{
		freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, QUERY, queryID, STC_QUERY__DESTROY, "");

		rtn = DestroyTestControllerQuery(NULL, &errId, &errMsgLen, myMethodDesc, queryID);
		rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, 0);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

