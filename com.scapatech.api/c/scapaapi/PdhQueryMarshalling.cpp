#include "scapaapi.hpp"

int GetPdhQueryIndexById(ScapaAPIClient *client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index)
{
	int rtn = FAILURE;

	*index = 0;

	if (id > 0)
	{
		while (*index < MAX_PDH_QUERIES && pdhQueries[*index].id != id)
			(*index)++;

		if (*index < MAX_PDH_QUERIES)
		{
			rtn = SUCCESS;

			if (log)
				logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Found %s%d at %ss[%d]", PDH_QUERY_PREFIX, id, PDH_QUERY_DESC, *index);
		}
		else
			rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %s%d not found in %ss[]", FAILURE_DESC, PDH_QUERY_PREFIX, id, PDH_QUERY_DESC) : FAILURE;
	}
	else
		rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %d is not a valid %s connection id", FAILURE_DESC, id, PDH_QUERY_DESC) : FAILURE;

	return rtn;
}

int NewPdhQuery(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int* index)
{
	int rtn = FAILURE;

	*index = 0;

	while (*index < MAX_PDH_QUERIES && pdhQueries[*index].id > 0)
		(*index)++;

	if (*index < MAX_PDH_QUERIES)
	{
		int id, tmp;

		id = logger->NewID();

		while (GetPdhQueryIndexById(client, FALSE, errId, errMsgLen, methodDesc, id, &tmp) == SUCCESS)
			id = logger->NewID();

		pdhQueries[*index].id = id;
		pdhQueries[*index].query = NULL;
		pdhQueries[*index].queryCounters = NULL;
		pdhQueries[*index].countersCount = 0;
		pdhQueries[*index].lastSample = 0;
		pdhQueries[*index].samplesCount = 0;

		pdhQueries[*index].instances = NULL;
		pdhQueries[*index].instanceCounts = NULL;
		pdhQueries[*index].instancesCount = 0;

		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, methodDesc, "Created new %s '%s%d' at %ss[%d]", PDH_QUERY_DESC, PDH_QUERY_PREFIX, id, PDH_QUERY_DESC, *index);

		rtn = SUCCESS;
	}
	else
		rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - Exceeded max concurrent %ss (%d)", FAILURE_DESC, PDH_QUERY_DESC, MAX_PDH_QUERIES);

	return rtn;
}

void clearPdhQuerySlot(int index)
{
	pdhQueries[index].id = 0;
	pdhQueries[index].query = NULL;
	pdhQueries[index].queryCounters = NULL;
	pdhQueries[index].countersCount = 0;
	pdhQueries[index].lastSample = 0;
	pdhQueries[index].samplesCount = 0;

	pdhQueries[index].instances = NULL;
	pdhQueries[index].instanceCounts = NULL;
	pdhQueries[index].instancesCount = 0;
}

int CreatePdhQuery(ScapaAPIClient *client, int* errId, int* errMsgLen, char *methodDesc, int* queryId, char *host, char* counters)
{
	int rtn = FAILURE;
	int queryIndex = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, PDH_QUERY, 0, PDH_QUERY__CREATE, "");

	EnterCriticalSection(&pdhQueryMngmntSerialiser);

	if ((rtn = NewPdhQuery(client, errId, errMsgLen, myMethodDesc, &queryIndex)) == SUCCESS) // Create the ScapaAPI managment object
	{
		if ((rtn = createPdhQuery(client, errId, errMsgLen, myMethodDesc, host, counters, &pdhQueries[queryIndex])) == SUCCESS)	// Create the actual Pdh Query
			*queryId = pdhQueries[queryIndex].id;
		else
			clearPdhQuerySlot(queryIndex);
	}

	LeaveCriticalSection(&pdhQueryMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int DestroyPdhQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryID)
{
	int rtn = FAILURE;
	int queryIndex;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, PDH_QUERY, queryID, PDH_QUERY__DESTROY, "");

	EnterCriticalSection(&pdhQueryMngmntSerialiser);

	if ((rtn = GetPdhQueryIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, queryID, &queryIndex)) == SUCCESS)
	{
		rtn = destroyPdhQuery(client, errId, errMsgLen, myMethodDesc, &pdhQueries[queryIndex]);

		clearPdhQuerySlot(queryIndex);

		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "Destroyed %s '%s%d' at %ss[%d]", PDH_QUERY_DESC, PDH_QUERY_PREFIX, queryID, PDH_QUERY_DESC, queryIndex);
	}

	LeaveCriticalSection(&pdhQueryMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int SamplePdhQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryID)
{
	int rtn = FAILURE;
	int queryIndex;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, PDH_QUERY, queryID, PDH_QUERY__SAMPLE, "");

	if ((rtn = GetPdhQueryIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, queryID, &queryIndex)) == SUCCESS)
		rtn = samplePdhQuery(client, errId, errMsgLen, myMethodDesc, &pdhQueries[queryIndex]);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}