#include "scapaapi.hpp"

int GetSnapshotQueryIndexById(ScapaAPIClient *client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index)
{
	int rtn = FAILURE;

	*index = 0;

	if (id > 0)
	{
		while (*index < MAX_SNAPSHOT_QUERIES && snapshotQueries[*index].id != id)
			(*index)++;

		if (*index < MAX_SNAPSHOT_QUERIES)
		{
			rtn = SUCCESS;

			if (log)
				logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Found %s%d (remoteId:%d) at %ss[%d]", SNAPSHOT_QUERY_PREFIX, id, snapshotQueries[*index].queryID, SNAPSHOT_QUERY_DESC, *index);
		}
		else
			rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %s%d not found in %ss[]", FAILURE_DESC, SNAPSHOT_QUERY_PREFIX, id, SNAPSHOT_QUERY_DESC) : FAILURE;
	}
	else
		rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %d is not a valid %s id.", FAILURE_DESC, id, SNAPSHOT_QUERY_DESC) : FAILURE;

	return rtn;
}

int NewSnapshotQuery(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int controllerId, int* index)
{
	int rtn = FAILURE;
	
	*index = 0;

	// Find first empty slot
	while (*index < MAX_SNAPSHOT_QUERIES && snapshotQueries[*index].id > 0)
		(*index)++;

	if (*index < MAX_SNAPSHOT_QUERIES)
	{
		int tmp, newQueryId = 0;

		newQueryId = logger->NewID();	// Generate a new public id for the new query

		// Double check the generated id isn't already being used
		while (GetSnapshotQueryIndexById(client, FALSE, errId, errMsgLen, methodDesc, newQueryId, &tmp) == SUCCESS)
			newQueryId = logger->NewID();

		// Fill the empty slot with data for the new query
		snapshotQueries[*index].id = newQueryId;
		snapshotQueries[*index].controllerID = controllerId;
		snapshotQueries[*index].queryID = 0;

		rtn = SUCCESS;
		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, methodDesc, "Created new %s '%s%d' at %ss[%d]", SNAPSHOT_QUERY_DESC, SNAPSHOT_QUERY_PREFIX, newQueryId, SNAPSHOT_QUERY_DESC, *index);
	}
	else
	{
		*index = -1;
		rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - Exceeded max concurrent %ss (%d)", FAILURE_DESC, SNAPSHOT_QUERY_DESC, MAX_SNAPSHOT_QUERIES);
	}

	return rtn;
}

void clearSnapshotQuerySlot(int index)
{
	snapshotQueries[index].id = 0;
	snapshotQueries[index].queryID = 0;
	snapshotQueries[index].controllerID = 0;
}

int CreateSnapshotQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int controllerID, int *queryID, char* projectName, char* snapshotId, char* sql)
{
	int rtn = FAILURE;
	int queryIndex = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, CONTROLLER, controllerID, SNP_QUERY__CREATE, "");

	EnterCriticalSection(&snapshotQueryMngmntSerialiser);

	if ((rtn = NewSnapshotQuery(client, errId, errMsgLen, myMethodDesc, controllerID, &queryIndex)) == SUCCESS)
	{
		if ((rtn = IntTransaction(	client, errId, errMsgLen, myMethodDesc, CONTROLLER, controllerID, SNP_QUERY__CREATE,
									"RemoteQueryId", (unsigned int*)&snapshotQueries[queryIndex].queryID,
									"ZZZ",
									PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId, SQL_STATEMENT_DESC, sql)) == SUCCESS)
			*queryID = snapshotQueries[queryIndex].id;
		else
			clearSnapshotQuerySlot(queryIndex);
	}

	LeaveCriticalSection(&snapshotQueryMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JCreateSnapshotQuery(JNIEnv* env, jobject caller, char *methodDesc)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int controllerID = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, CONTROLLER, controllerID, SNP_QUERY__CREATE, "");

	if ((rtn = GetControllerID(&errId, &errMsgLen, myMethodDesc, env, caller, &controllerID)) == SUCCESS) // Get the Controller ID from the calling class
	{
		char* projectName = NULL;
		if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getProjectName", &projectName)) == SUCCESS)
		{
			char* snapshotId = NULL;
			if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getSnapshotId", &snapshotId)) == SUCCESS)
			{
				char* query = NULL;
				if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getQuery", &query)) == SUCCESS)
				{
					int queryID = 0;

					if ((rtn = CreateSnapshotQuery(NULL, &errId, &errMsgLen, myMethodDesc, controllerID, &queryID, projectName, snapshotId, query)) == SUCCESS)
						rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, queryID);
				}
				free(query);
			}
			free(snapshotId);
		}
		free(projectName);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);		// Throw a ScapaAPIException (if rtn is non-zero)

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int DestroySnapshotQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryID)
{
	int rtn = FAILURE;
	int queryIndex;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, SNAPSHOT_QUERY, queryID, SNP_QUERY__DESTROY, "");

	EnterCriticalSection(&snapshotQueryMngmntSerialiser);

	if ((rtn = GetSnapshotQueryIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, queryID, &queryIndex)) == SUCCESS)
		if ((rtn = VoidTransaction(client, errId, errMsgLen, myMethodDesc, SNAPSHOT_QUERY, queryID, SNP_QUERY__DESTROY, NULL)) == SUCCESS)
			clearSnapshotQuerySlot(queryIndex);

	LeaveCriticalSection(&snapshotQueryMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JDestroySnapshotQuery(JNIEnv* env, jobject caller, char *methodDesc)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int queryID = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, SNAPSHOT_QUERY, queryID, SNP_QUERY__DESTROY, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryID)) == SUCCESS)
	{
		freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, SNAPSHOT_QUERY, queryID, SNP_QUERY__DESTROY, "");

		if ((rtn = DestroySnapshotQuery(NULL, &errId, &errMsgLen, myMethodDesc, queryID)) == SUCCESS)
			rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, 0);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int CreateSnapshotNamedSegmentsTimingsReport(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int controllerID, int *queryID, char* projectName, char* snapshotId, char* runId, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames)
{
	int rtn = FAILURE;
	int queryIndex = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, CONTROLLER, controllerID, SNP_SEGMENTED_TIMINGS_REPORT__CREATE, "");

	EnterCriticalSection(&snapshotQueryMngmntSerialiser);

	if ((rtn = NewSnapshotQuery(client, errId, errMsgLen, myMethodDesc, controllerID, &queryIndex)) == SUCCESS)
	{
		if ((rtn = IntTransaction(	client, errId, errMsgLen, myMethodDesc, CONTROLLER, controllerID, SNP_SEGMENTED_TIMINGS_REPORT__CREATE,
									"RemoteQueryId", (unsigned int*)&snapshotQueries[queryIndex].queryID,
									"ZZZZZZZZZZII",
									PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId, RUN_GUID_DESC, runId, METRICS_DESC, metrics,
									SECTIONS_FILTER_DESC, sectionsFilter, COMPONENTS_FILTER_DESC, componentsFilter, TIMERS_FILTER_DESC, timersFilter,
									SEGMENTS_FILTER_DESC, segmentsFilter, AGENTS_FILTER_DESC, agentsFilter, ITERATIONS_FILTER_DESC, iterationsFilter,
									SHOW_EMPTIES_DESC, showEmptyTimers, SHOW_NAMES_DESC, showNames)) == SUCCESS)
			*queryID = snapshotQueries[queryIndex].id;
		else
			clearSnapshotQuerySlot(queryIndex);
	}

	LeaveCriticalSection(&snapshotQueryMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JCreateSnapshotNamedSegmentsTimingsReport(JNIEnv* env, jobject caller, char *methodDesc)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int controllerID = 0;
	char *myMethodDesc = NULL;

	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, CONTROLLER, controllerID, SNP_SEGMENTED_TIMINGS_REPORT__CREATE, "");

	if ((rtn = GetControllerID(&errId, &errMsgLen, myMethodDesc, env, caller, &controllerID)) == SUCCESS) // Get the Controller ID from the calling class
	{
		char* projectName = NULL;
		if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getProjectName", &projectName)) == SUCCESS)
		{
			char* snapshotId = NULL;
			if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getSnapshotId", &snapshotId)) == SUCCESS)
			{
				char* runId = NULL;
				if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getRunId", &runId)) == SUCCESS)
				{
					char* metrics = NULL;
					if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getMetrics", &metrics)) == SUCCESS)
					{
						char* sectionsFilter = NULL;
						if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getSectionsFilter", &sectionsFilter)) == SUCCESS)
						{
							char* componentsFilter = NULL;
							if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getComponentsFilter", &componentsFilter)) == SUCCESS)
							{
								char* timersFilter = NULL;
								if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getTimersFilter", &timersFilter)) == SUCCESS)
								{
									char* segmentsFilter = NULL;
									if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getSegmentsFilter", &segmentsFilter)) == SUCCESS)
									{
										char* agentsFilter = NULL;
										if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getAgentsFilter", &agentsFilter)) == SUCCESS)
										{
											char* iterationsFilter = NULL;
											if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getIterationsFilter", &iterationsFilter)) == SUCCESS)
											{
												int showEmptyTimers = 0;
												if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getShowEmptyTimers", &showEmptyTimers)) == SUCCESS)
												{
													int showNames = 0;
													if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getShowNames", &showNames)) == SUCCESS)
													{
														int queryID = 0;

														if ((rtn = CreateSnapshotNamedSegmentsTimingsReport(NULL, &errId, &errMsgLen, myMethodDesc, controllerID, &queryID, projectName, snapshotId, runId, metrics, sectionsFilter, componentsFilter, timersFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames)) == SUCCESS)
															rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, queryID);
													}
												}
											}
											free(iterationsFilter);
										}
										free(agentsFilter);
									}
									free(segmentsFilter);
								}
								free(timersFilter);
							}
							free(componentsFilter);
						}
						free(sectionsFilter);
					}
					free(metrics);
				}
				free(runId);
			}
			free(snapshotId);
		}
		free(projectName);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);									// Throw a ScapaAPIException (if rtn is non-zero)

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int CreateSnapshotPeriodicTimingsReport(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int controllerID, int *queryID, char* projectName, char* snapshotId, char* runId, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, int periodSize, int periodCount, long long periodMaxTime, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames)
{
	int rtn = FAILURE;
	int queryIndex = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, CONTROLLER, controllerID, SNP_PERIODIC_TIMINGS_REPORT__CREATE, "");

	EnterCriticalSection(&snapshotQueryMngmntSerialiser);

	if ((rtn = NewSnapshotQuery(client, errId, errMsgLen, myMethodDesc, controllerID, &queryIndex)) == SUCCESS)
	{
		if ((rtn = IntTransaction(	client, errId, errMsgLen, myMethodDesc, CONTROLLER, controllerID, SNP_PERIODIC_TIMINGS_REPORT__CREATE,
									"RemoteQueryId", (unsigned int*)&snapshotQueries[queryIndex].queryID,
									"ZZZZZZZIILZZII",
									PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId, RUN_GUID_DESC, runId, METRICS_DESC, metrics,
									SECTIONS_FILTER_DESC, sectionsFilter, COMPONENTS_FILTER_DESC, componentsFilter, TIMERS_FILTER_DESC, timersFilter,
									PERIOD_SIZE_DESC, periodSize, PERIOD_COUNT_DESC, periodCount, MAXTIME_DESC, periodMaxTime,
									AGENTS_FILTER_DESC, agentsFilter, ITERATIONS_FILTER_DESC, iterationsFilter,
									SHOW_EMPTIES_DESC, showEmptyTimers, SHOW_NAMES_DESC, showNames)) == SUCCESS)
			*queryID = snapshotQueries[queryIndex].id;
		else
			clearSnapshotQuerySlot(queryIndex);
	}

	LeaveCriticalSection(&snapshotQueryMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JCreateSnapshotPeriodicTimingsReport(JNIEnv* env, jobject caller, char *methodDesc)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int controllerID = 0;
	char *myMethodDesc = NULL;

	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, CONTROLLER, controllerID, SNP_PERIODIC_TIMINGS_REPORT__CREATE, "");

	if ((rtn = GetControllerID(&errId, &errMsgLen, myMethodDesc, env, caller, &controllerID)) == SUCCESS) // Get the Controller ID from the calling class
	{
		char* projectName = NULL;
		if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getProjectName", &projectName)) == SUCCESS)
		{
			char* snapshotId = NULL;
			if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getSnapshotId", &snapshotId)) == SUCCESS)
			{
				char* runId = NULL;
				if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getRunId", &runId)) == SUCCESS)
				{
					char* metrics = NULL;
					if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getMetrics", &metrics)) == SUCCESS)
					{
						char* sectionsFilter = NULL;
						if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getSectionsFilter", &sectionsFilter)) == SUCCESS)
						{
							char* componentsFilter = NULL;
							if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getComponentsFilter", &componentsFilter)) == SUCCESS)
							{
								char* timersFilter = NULL;
								if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getTimersFilter", &timersFilter)) == SUCCESS)
								{
									int periodSize = 0;
									if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getPeriodSize", &periodSize)) == SUCCESS)
									{
										int periodCount = 0;
										if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getPeriodCount", &periodCount)) == SUCCESS)
										{
											long long periodMaxTime = 0;
											if ((rtn = GetLongFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getPeriodMaxTime", &periodMaxTime)) == SUCCESS)
											{
												char* agentsFilter = NULL;
												if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getAgentsFilter", &agentsFilter)) == SUCCESS)
												{
													char* iterationsFilter = NULL;
													if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getIterationsFilter", &iterationsFilter)) == SUCCESS)
													{
														int showEmptyTimers = 0;
														if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getShowEmptyTimers", &showEmptyTimers)) == SUCCESS)
														{
															int showNames = 0;
															if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getShowNames", &showNames)) == SUCCESS)
															{
																int queryID = 0;

																if ((rtn = CreateSnapshotPeriodicTimingsReport(NULL, &errId, &errMsgLen, myMethodDesc, controllerID, &queryID, projectName, snapshotId, runId, metrics, sectionsFilter, componentsFilter, timersFilter, periodSize, periodCount, periodMaxTime, agentsFilter, iterationsFilter, showEmptyTimers, showNames)) == SUCCESS)
																	rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, queryID);
															}
														}
													}
													free(iterationsFilter);
												}
												free(agentsFilter);
											}
										}
									}
								}
								free(timersFilter);
							}
							free(componentsFilter);
						}
						free(sectionsFilter);
					}
					free(metrics);
				}
				free(runId);
			}
			free(snapshotId);
		}
		free(projectName);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);									// Throw a ScapaAPIException (if rtn is non-zero)

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int CreateSnapshotNamedSegmentsSamplesReport(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int controllerID, int *queryID, char* projectName, char* snapshotId, char* runId, char* sampledMetricsFilter, char* sectionsFilter, char* componentsFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames)
{
	int rtn = FAILURE;
	int queryIndex = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, CONTROLLER, controllerID, SNP_SEGMENTED_SAMPLES_REPORT__CREATE, "");

	EnterCriticalSection(&snapshotQueryMngmntSerialiser);

	if ((rtn = NewSnapshotQuery(client, errId, errMsgLen, myMethodDesc, controllerID, &queryIndex)) == SUCCESS)
	{
		if ((rtn = IntTransaction(	client, errId, errMsgLen, myMethodDesc, CONTROLLER, controllerID, SNP_SEGMENTED_SAMPLES_REPORT__CREATE,
									"RemoteQueryId", (unsigned int*)&snapshotQueries[queryIndex].queryID,
									"ZZZZZZZZZII",
									PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId, RUN_GUID_DESC, runId, SAMPLED_METRICS_FILTER_DESC, sampledMetricsFilter,
									SECTIONS_FILTER_DESC, sectionsFilter, COMPONENTS_FILTER_DESC, componentsFilter,
									SEGMENTS_FILTER_DESC, segmentsFilter, AGENTS_FILTER_DESC, agentsFilter, ITERATIONS_FILTER_DESC, iterationsFilter,
									SHOW_EMPTIES_DESC, showEmptyTimers, SHOW_NAMES_DESC, showNames)) == SUCCESS)
			*queryID = snapshotQueries[queryIndex].id;
		else
			clearSnapshotQuerySlot(queryIndex);
	}

	LeaveCriticalSection(&snapshotQueryMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JCreateSnapshotNamedSegmentsSamplesReport(JNIEnv* env, jobject caller, char *methodDesc)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int controllerID = 0;
	char *myMethodDesc = NULL;

	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, CONTROLLER, controllerID, SNP_SEGMENTED_SAMPLES_REPORT__CREATE, "");

	if ((rtn = GetControllerID(&errId, &errMsgLen, myMethodDesc, env, caller, &controllerID)) == SUCCESS) // Get the Controller ID from the calling class
	{
		char* projectName = NULL;
		if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getProjectName", &projectName)) == SUCCESS)
		{
			char* snapshotId = NULL;
			if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getSnapshotId", &snapshotId)) == SUCCESS)
			{
				char* runId = NULL;
				if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getRunId", &runId)) == SUCCESS)
				{
					char* sectionsFilter = NULL;
					if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getSectionsFilter", &sectionsFilter)) == SUCCESS)
					{
						char* componentsFilter = NULL;
						if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getComponentsFilter", &componentsFilter)) == SUCCESS)
						{
							char* sampledMetricsFilter = NULL;
							if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getSampledMetricsFilter", &sampledMetricsFilter)) == SUCCESS)
							{
								char* segmentsFilter = NULL;
								if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getSegmentsFilter", &segmentsFilter)) == SUCCESS)
								{
									char* agentsFilter = NULL;
									if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getAgentsFilter", &agentsFilter)) == SUCCESS)
									{
										char* iterationsFilter = NULL;
										if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getIterationsFilter", &iterationsFilter)) == SUCCESS)
										{
											int showEmptyTimers = 0;
											if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getShowEmptyTimers", &showEmptyTimers)) == SUCCESS)
											{
												int showNames = 0;
												if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getShowNames", &showNames)) == SUCCESS)
												{
													int queryID = 0;

													if ((rtn = CreateSnapshotNamedSegmentsSamplesReport(NULL, &errId, &errMsgLen, myMethodDesc, controllerID, &queryID, projectName, snapshotId, runId, sampledMetricsFilter, sectionsFilter, componentsFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames)) == SUCCESS)
														rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, queryID);
												}
											}
										}
										free(iterationsFilter);
									}
									free(agentsFilter);
								}
								free(segmentsFilter);
							}
							free(sampledMetricsFilter);
						}
						free(componentsFilter);
					}
					free(sectionsFilter);
				}
				free(runId);
			}
			free(snapshotId);
		}
		free(projectName);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);									// Throw a ScapaAPIException (if rtn is non-zero)

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int CreateSnapshotPeriodicSamplesReport(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int controllerID, int *queryID, char* projectName, char* snapshotId, char* runId, char* sampledMetricsFilter, char* sectionsFilter, char* componentsFilter, int periodSize, int periodCount, long long periodMaxTime, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames)
{
	int rtn = FAILURE;
	int queryIndex = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, CONTROLLER, controllerID, SNP_PERIODIC_SAMPLES_REPORT__CREATE, "");

	EnterCriticalSection(&snapshotQueryMngmntSerialiser);

	if ((rtn = NewSnapshotQuery(client, errId, errMsgLen, myMethodDesc, controllerID, &queryIndex)) == SUCCESS)
	{
		if ((rtn = IntTransaction(	client, errId, errMsgLen, myMethodDesc, CONTROLLER, controllerID, SNP_PERIODIC_SAMPLES_REPORT__CREATE,
									"RemoteQueryId", (unsigned int*)&snapshotQueries[queryIndex].queryID,
									"ZZZZZZIILZZII",
									PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId, RUN_GUID_DESC, runId, SAMPLED_METRICS_FILTER_DESC, sampledMetricsFilter,
									SECTIONS_FILTER_DESC, sectionsFilter, COMPONENTS_FILTER_DESC, componentsFilter,
									PERIOD_SIZE_DESC, periodSize, PERIOD_COUNT_DESC, periodCount, MAXTIME_DESC, periodMaxTime,
									AGENTS_FILTER_DESC, agentsFilter, ITERATIONS_FILTER_DESC, iterationsFilter,
									SHOW_EMPTIES_DESC, showEmptyTimers, SHOW_NAMES_DESC, showNames)) == SUCCESS)
			*queryID = snapshotQueries[queryIndex].id;
		else
			clearSnapshotQuerySlot(queryIndex);
	}

	LeaveCriticalSection(&snapshotQueryMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JCreateSnapshotPeriodicSamplesReport(JNIEnv* env, jobject caller, char *methodDesc)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int controllerID = 0;
	char *myMethodDesc = NULL;

	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, CONTROLLER, controllerID, SNP_PERIODIC_SAMPLES_REPORT__CREATE, "");

	if ((rtn = GetControllerID(&errId, &errMsgLen, myMethodDesc, env, caller, &controllerID)) == SUCCESS) // Get the Controller ID from the calling class
	{
		char* projectName = NULL;
		if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getProjectName", &projectName)) == SUCCESS)
		{
			char* snapshotId = NULL;
			if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getSnapshotId", &snapshotId)) == SUCCESS)
			{
				char* runId = NULL;
				if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getRunId", &runId)) == SUCCESS)
				{
					char* sectionsFilter = NULL;
					if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getSectionsFilter", &sectionsFilter)) == SUCCESS)
					{
						char* componentsFilter = NULL;
						if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getComponentsFilter", &componentsFilter)) == SUCCESS)
						{
							char* sampledMetricsFilter = NULL;
							if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getSampledMetricsFilter", &sampledMetricsFilter)) == SUCCESS)
							{
								int periodSize = 0;
								if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getPeriodSize", &periodSize)) == SUCCESS)
								{
									int periodCount = 0;
									if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getPeriodCount", &periodCount)) == SUCCESS)
									{
										long long periodMaxTime = 0;
										if ((rtn = GetLongFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getPeriodMaxTime", &periodMaxTime)) == SUCCESS)
										{
											char* agentsFilter = NULL;
											if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getAgentsFilter", &agentsFilter)) == SUCCESS)
											{
												char* iterationsFilter = NULL;
												if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getIterationsFilter", &iterationsFilter)) == SUCCESS)
												{
													int showEmptyTimers = 0;
													if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getShowEmptyTimers", &showEmptyTimers)) == SUCCESS)
													{
														int showNames = 0;
														if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getShowNames", &showNames)) == SUCCESS)
														{
															int queryID = 0;

															if ((rtn = CreateSnapshotPeriodicSamplesReport(NULL, &errId, &errMsgLen, myMethodDesc, controllerID, &queryID, projectName, snapshotId, runId, sampledMetricsFilter, sectionsFilter, componentsFilter, periodSize, periodCount, periodMaxTime, agentsFilter, iterationsFilter, showEmptyTimers, showNames)) == SUCCESS)
																rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, queryID);
														}
													}
												}
												free(iterationsFilter);
											}
											free(agentsFilter);
										}
									}
								}
							}
							free(sampledMetricsFilter);
						}
						free(componentsFilter);
					}
					free(sectionsFilter);
				}
				free(runId);
			}
			free(snapshotId);
		}
		free(projectName);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);									// Throw a ScapaAPIException (if rtn is non-zero)

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}




