/***********************************************************************
 * Copyright (C) Scapa Technologies Limited 1998-2022
 *
 * Component:	Scapa API
 * Author:		Neil Sanderson
 *
 ***********************************************************************/
#include "scapaapi.hpp"

int connectBackPort = CONTROLLER_DEFAULT_CONNECTBACK_PORT;

Logger* logger;

Controller			controllers[MAX_CONTROLLERS];
TestController		testControllers[MAX_TEST_CONTROLLERS];
TestComponent		testComponents[MAX_TEST_COMPONENTS];
Query				queries[MAX_QUERIES];
SnapshotQuery		snapshotQueries[MAX_SNAPSHOT_QUERIES];
Task				tasks[MAX_TASKS];
Mediation			mediations[MAX_MEDIATIONS];
PdhQuery			pdhQueries[MAX_PDH_QUERIES];

DatabaseConnection*	databaseConnections = NULL;
int databaseConnectionsCount = 0;

DatabaseQueryResult* databaseQueries = NULL;
int databaseQueriesCount = 0;

TelegrafWriter* telegrafWriters = NULL;
int telegrafWritersCount = 0;

CRITICAL_SECTION testStartSerialiser;

CRITICAL_SECTION controllerMngmntSerialiser;
CRITICAL_SECTION testControllerMngmntSerialiser;
CRITICAL_SECTION testComponentMngmntSerialiser;
CRITICAL_SECTION queryMngmntSerialiser;
CRITICAL_SECTION snapshotQueryMngmntSerialiser;
CRITICAL_SECTION taskMngmntSerialiser;
CRITICAL_SECTION mediationMngmntSerialiser;
CRITICAL_SECTION pdhQueryMngmntSerialiser;
CRITICAL_SECTION databaseConnectionMngmntSerialiser;
CRITICAL_SECTION databaseQueryMngmntSerialiser;
CRITICAL_SECTION telegrafWriterMngmntSerialiser;
CRITICAL_SECTION shSerialiser;

SE_XLibrary engineutils;
BOOL engineUtilsLoaded = FALSE;
SE_TRACE_SST SE_TraceSSTimer;
SE_TRACE_STATS SE_TraceStats;
SE_TRACE_HOST SE_TraceHost;
HANDLE pdhLibrary = NULL;

int iProtocolKey = 0;

BOOL WINAPI DllMain(HINSTANCE hinstDLL, DWORD fdwReason, LPVOID lpvReserved)
{
	char methodDesc[] = "DllMain";
	int errId = 0;
	int errMsgLen = 0;
	BOOL success = TRUE;

	switch (fdwReason)
	{
		case DLL_PROCESS_ATTACH:
		{
			int i;
			char loggerFileName[128];
			SYSTEMTIME localTime;

			GetLocalTime(&localTime);
			sprintf(loggerFileName, "%s_%d_%04d-%02d-%02d_%02d-%02d-%02d-%03d.log\0", "ScapaAPI", GetCurrentProcessId(), localTime.wYear, localTime.wMonth, localTime.wDay, localTime.wHour, localTime.wMinute, localTime.wSecond, localTime.wMilliseconds);

			logger = new Logger();
			logger->SetLogFile(loggerFileName, TRUE);
			logger->InitLogLevel(methodDesc);

			InitializeCriticalSection(&testStartSerialiser);
			
			InitializeCriticalSection(&controllerMngmntSerialiser);
			InitializeCriticalSection(&testControllerMngmntSerialiser);
			InitializeCriticalSection(&testComponentMngmntSerialiser);
			InitializeCriticalSection(&queryMngmntSerialiser);
			InitializeCriticalSection(&snapshotQueryMngmntSerialiser);
			InitializeCriticalSection(&taskMngmntSerialiser);
			InitializeCriticalSection(&mediationMngmntSerialiser);
			InitializeCriticalSection(&pdhQueryMngmntSerialiser);
			InitializeCriticalSection(&databaseConnectionMngmntSerialiser);
			InitializeCriticalSection(&databaseQueryMngmntSerialiser);
			InitializeCriticalSection(&telegrafWriterMngmntSerialiser);
			InitializeCriticalSection(&shSerialiser);

			for (i = 0; i < MAX_CONTROLLERS; i++)
			{
				controllers[i].id = 0;
			}

			for (i = 0; i < MAX_TEST_CONTROLLERS; i++)
			{
				testControllers[i].id = 0;
				testControllers[i].controllerID = 0;
			}

			for (i=0; i<MAX_TEST_COMPONENTS; i++)
			{
				testComponents[i].id = 0;
				testComponents[i].testControllerID = 0;
				testComponents[i].name = NULL;
			}

			for (i=0; i<MAX_QUERIES; i++)
			{
				queries[i].id = 0;
				queries[i].queryID = 0;
				queries[i].testControllerID = 0;
			}

			for (i=0; i<MAX_SNAPSHOT_QUERIES; i++)
			{
				snapshotQueries[i].id = 0;
				snapshotQueries[i].queryID = 0;
				snapshotQueries[i].controllerID = 0;
			}

			for (i=0; i<MAX_TASKS; i++)
			{
				tasks[i].id = 0;
				tasks[i].taskID = 0;
				tasks[i].controllerID = 0;
			}

			for (i = 0; i< MAX_MEDIATIONS; i++)
			{
				mediations[i].id = 0;
				mediations[i].mediationID = 0;
				mediations[i].taskID = 0;
			}

			for (i = 0; i < MAX_PDH_QUERIES; i++)
			{
				pdhQueries[i].id = 0;
				pdhQueries[i].query = NULL;
				pdhQueries[i].queryCounters = NULL;
				pdhQueries[i].countersCount = 0;
				pdhQueries[i].lastSample = 0;
				pdhQueries[i].samplesCount = 0;

				pdhQueries[i].instances = NULL;
				pdhQueries[i].instanceCounts = NULL;
				pdhQueries[i].instancesCount = 0;
			}


			//databaseConnections = NULL;

			/*
			for (i = 0; i < MAX_DATABASE_CONNECTIONS; i++)
			{
				databaseConnections[i].id = 0;
				databaseConnections[i].controllerQueryID = 0;
				databaseConnections[i].driver = NULL;
				databaseConnections[i].url = NULL;
			}
			*/

			SE_XChannelStartup();

			if (success = (shIni(methodDesc, &errId, &errMsgLen) == 0))
			{
				unsigned int protocolKeySize = 1024;
				char* protocolKey = (char*)malloc(protocolKeySize);

				if (success = (shNewKey(methodDesc, "Scapa-Protocol", protocolKey, &protocolKeySize, &errId, &errMsgLen) == 0))
					if (success = (shCacheKey(methodDesc, &errId, &errMsgLen, "%%SCAPAPRO%%", protocolKey, &iProtocolKey) == 0))
					{
						//logger->Log(NULL, LOG_DEBUG, 0, 0, &errId, &errMsgLen, methodDesc, "Protocol key index = %d", iProtocolKey);
					}

				free(protocolKey);
			}

			logger->Log(NULL, success?LOG_VERBOSE:LOG_ERROR, 0, 0, &errId, &errMsgLen, methodDesc, success?"Loaded":"Load Failed");
		}
		break;

		case DLL_PROCESS_DETACH:
		{
			int i;

			SE_XChannelCleanup();

			shFin(methodDesc, &errId, &errMsgLen);

			for (i=0; i<MAX_TEST_COMPONENTS; i++)
				free(testComponents[i].name);

			/*
			if (databaseConnections != NULL)
			{
				for (i = 0; i < databaseConnectionsCount; i++)
				{
					if (databaseConnections[i].driver)
					{
						free(databaseConnections[i].driver);
						databaseConnections[i].driver = NULL;
					}
					if (databaseConnections[i].url)
					{
						free(databaseConnections[i].url);
						databaseConnections[i].url = NULL;
					}
				}

				free(databaseConnections);
				databaseConnections = NULL;
			}

			if (databaseQueries != NULL)
			{
				for (i = 0; i<databaseQueriesCount; i++)
					if (databaseQueries[i].sql)
					{
						free(databaseQueries[i].sql);
						databaseQueries[i].sql = NULL;
					}

				free(databaseQueries);
				databaseQueries = NULL;
			}
			*/

			DeleteCriticalSection(&testStartSerialiser);

			DeleteCriticalSection(&controllerMngmntSerialiser);
			DeleteCriticalSection(&testControllerMngmntSerialiser);
			DeleteCriticalSection(&testComponentMngmntSerialiser);
			DeleteCriticalSection(&queryMngmntSerialiser);
			DeleteCriticalSection(&snapshotQueryMngmntSerialiser);
			DeleteCriticalSection(&taskMngmntSerialiser);
			DeleteCriticalSection(&mediationMngmntSerialiser);
			DeleteCriticalSection(&pdhQueryMngmntSerialiser);
			DeleteCriticalSection(&databaseConnectionMngmntSerialiser);
			DeleteCriticalSection(&databaseQueryMngmntSerialiser);
			DeleteCriticalSection(&telegrafWriterMngmntSerialiser);
			DeleteCriticalSection(&shSerialiser);

			logger->Log(NULL, LOG_VERBOSE, 0, 0, &errId, &errMsgLen, methodDesc, "Unloaded");
		}
		break;

		default:
		{
		}
		break;
	}

	return success;
}

char* GetMethodName(unsigned short method)
{
	if (method >= MED__CREATE_START)
	{
		switch (method)
		{
		case MED__CREATE_START:
			return "ControllerTaskMediation_CreateAndStart";
		case MED__DESTROY:
			return "ControllerTaskMediation_Destroy";
		case MED__STOP:
			return "ControllerTaskMediation_Stop";
		case MED__ABORT:
			return "ControllerTaskMediation_Abort";
		case MED__IS_RUNNING:
			return "ControllerTaskMediation_IsRunning";
		case MED__IS_COMPLETED:
			return "ControllerTaskMediation_IsCompleted";
		case MED__IS_SUCCESS:
			return "ControllerTaskMediation_IsSuccess";
		case MED__IS_EFFECTIVE:
			return "ControllerTaskMediation_IsEffective";
		case MED__GET_STATUS_MESSAGE_COUNT:
			return "ControllerTaskMediation_GetStatusMessageCount";
		case MED__GET_STATUS_MESSAGES:
			return "ControllerTaskMediation_GetStatusMessages";
		case MED__TIMER_START:
			return "ControllerTaskMediation_StartTimer";
		case MED__TIMER_STOP:
			return "ControllerTaskMediation_StopTimer";
		}
	}
	else if (method >= TSK__MEDIATE)
	{
		switch (method)
		{
		case TSK__MEDIATE:
			return "ControllerTask_Mediate";
		case TSK__MEDIATOR_PARAM_ADD:
			return "ControllerTask_AddMediatorParameter";
		case TSK__MEDIATOR_PARAM_REPLACE:
			return "ControllerTask_ReplaceMediatorParameter";
		case TSK__MEDIATOR_PARAM_REMOVE:
			return "ControllerTask_RemoveMediatorParameter";
		case TSK__MEDIATOR_PARAM_REMOVE_ALL:
			return "ControllerTask_RemoveAllMediatorParameters";
		case TSK__MEDIATOR_PARAMS_RESET:
			return "ControllerTask_ResetMediatorParameters";
		case TSK__MEDIATOR_PARAMS_IS_DEFAULT:
			return "ControllerTask_IsMediatorUsingDefaultParameters";
		case TSK__MEDIATOR_PARAMS_GET_COUNT:
			return "ControllerTask_GetMediatorParametersCount";
		case TSK__MEDIATOR_PARAMS_GET_INDEX:
			return "ControllerTask_GetMediatorParameter";
		}
	}
	else if (method >= TSK__CREATE)
	{
		switch (method)
		{
		case TSK__CREATE:
			return "ControllerTask_Create";
		case TSK__CREATE_EMPTY:
			return "ControllerTask_CreateEmpty";
		case TSK__DESTROY:
			return "ControllerTask_Destroy";
		case TSK__GET_CONNECTOR:
			return "ControllerTask_GetConnector";
		case TSK__GET_BEHAVIOUR:
			return "ControllerTask_GetBehaviour";
		}
	}
	else if (method >= SNP__QUERY_CREATE)
	{
		switch (method)
		{
		case SNP__QUERY_CREATE:
			return "TestControllerSnapshotProxy_QueryCreate";
		case SNP__QUERY_DESTROY:
			return "TestControllerSnapshotProxy_QueryDestroy";
		case SNP__QUERY__REFRESH:
			return "TestControllerSnapshotProxy_QueryRefresh";
		case SNP__QUERY_GET_ROW_COUNT:
			return "TestControllerSnapshotProxy_QueryGetRowCount";
		case SNP__QUERY_GET_COLUMN_COUNT:
			return "TestControllerSnapshotProxy_QueryGetColumnCount";
		case SNP__QUERY_GET_COLUMN_NAME:
			return "TestControllerSnapshotProxy_QueryGetColumnName";
		case SNP__QUERY_GET_CELL_AS_INT:
			return "TestControllerSnapshotProxy_QueryGetCellAsInt";
		case SNP__QUERY_GET_CELL_AS_STRING:
			return "TestControllerSnapshotProxy_QueryGetCellAsString";
		case SNP__QUERY_GET_CELL_AS_FLOAT:
			return "TestControllerSnapshotProxy_QueryGetCellAsFloat";
		case SNP__QUERY_GET_CELL_AS_INT_WITH_DEFAULT:
			return "TestControllerSnapshotProxy_QueryGetCellAsIntWithDefault";
		case SNP__QUERY_GET_CELL_AS_STRING_WITH_DEFAULT:
			return "TestControllerSnapshotProxy_QueryGetCellAsStringWithDefault";
		case SNP__QUERY_GET_CELL_AS_FLOAT_WITH_DEFAULT:
			return "TestControllerSnapshotProxy_QueryGetCellAsFloatWithDefault";
		case SNP__QUERY_GET_SERIALISED_RESULTSET_SIZE:
			return "TestControllerSnapshotProxy_QueryGetSerialisedResultSetSize";
		case SNP__QUERY_GET_SERIALISED_RESULTSET:
			return "TestControllerSnapshotProxy_QueryGetSerialisedResultSet";
		case SNP__UPDATE:
			return "TestControllerSnapshotProxy_Update";
		case SNP__GET_TESTDEFINITION:
			return "TestControllerSnapshotProxy_GetTestDefinition";
		case SNP__SET_TESTDEFINITION:
			return "TestControllerSnapshotProxy_SetTestDefinition";
		case SNP__GET_TESTDEFINITION_DIGEST:
			return "TestControllerSnapshotProxy_GetTestDefinitionDigest";
		case SNP__GET_RUNCOUNT:
			return "TestControllerSnapshotProxy_GetRunCount";
		case SNP__QUERY_GET_JSON_RESULTSET_SIZE:
			return "TestControllerSnapshotProxy_QueryGetJSONResultSetSize";
		case SNP__QUERY_GET_JSON_RESULTSET:
			return "TestControllerSnapshotProxy_QueryGetJSONResultSet";
		case SNP__QUERY_GET_JSON_GRID_RESULTSET_SIZE:
			return "TestControllerSnapshotProxy_QueryGetJSONGridResultSetSize";
		case SNP__QUERY_GET_JSON_GRID_RESULTSET:
			return "TestControllerSnapshotProxy_QueryGetJSONGridResultSet";
		case SNP__QUERY_GET_FORMATTED_RESULTSET_SIZE:
			return "TestControllerSnapshotProxy_QueryGetFormattedResultSetSize";
		case SNP__QUERY_GET_FORMATTED_RESULTSET:
			return "TestControllerSnapshotProxy_QueryGetFormattedResultSet";

		case SNP__SEGMENTED_TIMINGS_QUERY__CREATE:
			return "TestControllerSnapshotProxy_SegmentedTimingsQueryCreate";
		case SNP__PERIODIC_TIMINGS_QUERY__CREATE:
			return "TestControllerSnapshotProxy_PeriodicTimingsQueryCreate";
		case SNP__SEGMENTED_SAMPLES_QUERY__CREATE:
			return "TestControllerSnapshotProxy_SegmentedSamplesQueryCreate";
		case SNP__PERIODIC_SAMPLES_QUERY__CREATE:
			return "TestControllerSnapshotProxy_PeriodicSamplesQueryCreate";
		}
	}
	else if (method >= SNP__CONNECT)
	{
		switch (method)
		{
		case SNP__CONNECT:
			return "TestControllerSnapshotProxy_Connect";
		case SNP__DISCONNECT:
			return "TestControllerSnapshotProxy_Disconnect";
		case SNP__CREATE_RUN_ID:
			return "TestControllerSnapshotProxy_CreateRunId";
		case SNP__GET_COMPONENT_ID:
			return "TestControllerSnapshotProxy_GetComponentId";
		case SNP__GET_CONNECTOR_ID:
			return "TestControllerSnapshotProxy_GetConnectorId";
		case SNP__GET_LOG_LEVEL_ID:
			return "TestControllerSnapshotProxy_GetLogLevelId";
		case SNP__GET_SECTION_TYPE_ID:
			return "TestControllerSnapshotProxy_GetSectionTypeId";
		case SNP__GET_SECTION_ID:
			return "TestControllerSnapshotProxy_GetSectionId";
		case SNP__GET_TIMER_ID:
			return "TestControllerSnapshotProxy_GetTimerId";
		case SNP__GET_STD_TIMER_PROPERTY_ID:
			return "TestControllerSnapshotProxy_GetStdTimerPropertyId";
		case SNP__GET_CONTROL_ID:
			return "TestControllerSnapshotProxy_GetControlId";
		case SNP__GET_SEGMENT_TYPE_ID:
			return "TestControllerSnapshotProxy_GetSegmentTypeId";
		case SNP__IS_SEGMENT_STARTED:
			return "TestControllerSnapshotProxy_IsSegmentStarted";
		case SNP__IS_SEGMENT_TYPE_STARTED:
			return "TestControllerSnapshotProxy_IsSegmentTypeStarted";
		case SNP__GET_SEGMENT_ID:
			return "TestControllerSnapshotProxy_GetSegmentId";
		case SNP__TEST_STARTED:
			return "TestControllerSnapshotProxy_TestStarted";
		case SNP__INITIALISATION_STARTED:
			return "TestControllerSnapshotProxy_TestInitialisationStarted";
		case SNP__INITIALISATION_FINISHED:
			return "TestControllerSnapshotProxy_TestInitialistaionFinished";
		case SNP__TEST_STOPPED:
			return "TestControllerSnapshotProxy_TestStopped";
		case SNP__TEST_ABORTED:
			return "TestControllerSnapshotProxy_TestAborted";
		case SNP__FINALISATION_STARTED:
			return "TestControllerSnapshotProxy_TestFinalisationStarted";
		case SNP__FINALISATION_FINISHED:
			return "TestControllerSnapshotProxy_TestFinalisationFinished";
		case SNP__COMPONENT_INITIALISATION_STARTED:
			return "TestControllerSnapshotProxy_ComponentInitialisationStarted";
		case SNP__COMPONENT_INITIALISATION_FINISHED:
			return "TestControllerSnapshotProxy_ComponentInitialisationFinished";
		case SNP__COMPONENT_FINALISATION_STARTED:
			return "TestControllerSnapshotProxy_ComponentFinalisationStarted";
		case SNP__COMPONENT_FINALISATION_FINISHED:
			return "TestControllerSnapshotProxy_ComponentFinalisationFinished";
		case SNP__FINISH_SEGMENT:
			return "TestControllerSnapshotProxy_FinishSegment";
		case SNP__TIMING:
			return "TestControllerSnapshotProxy_Timing";
		case SNP__LOG:
			return "TestControllerSnapshotProxy_Log";
		case SNP__TIMER_PROPERTY:
			return "TestControllerSnapshotProxy_TimerProperty";
		case SNP__STD_TIMER_PROPERTY:
			return "TestControllerSnapshotProxy_StdTimerProperty";
		case SNP__CONTROL_CHANGE:
			return "TestControllerSnapshotProxy_ControlChange";
		case SNP__GET_RUNGUID:
			return "TestControllerSnapshotProxy_GetRunGuid";
		case SNP__GET_PARENT_RUNGUID:
			return "TestControllerSnapshotProxy_GetParentRunGuid";
		case SNP__SAMPLES:
			return "TestControllerSnapshotProxy_Samples";
		case SNP__HOST:
			return "TestControllerSnapshotProxy_Host";
		case SNP__GET_CONTROL_CHANGE_ID:
			return "TestControllerSnapshotProxy_GetControlChangeId";
		}
	}
	else if (method >= SNP_QUERY__CREATE)
	{
		switch (method)
		{
		case SNP_QUERY__CREATE:
			return "ControllerSnapshotQueryCreate";
		case SNP_QUERY__DESTROY:
			return "ControllerSnapshotQueryDestroy";
		case SNP_QUERY__REFRESH:
			return "ControllerSnapshotQueryRefresh";
		case SNP_QUERY__GET_ROW_COUNT:
			return "ControllerSnapshotQueryGetRowCount";
		case SNP_QUERY__GET_COLUMN_COUNT:
			return "ControllerSnapshotQueryGetColumnCount";
		case SNP_QUERY__GET_COLUMN_NAME:
			return "ControllerSnapshotQueryGetColumnName";
		case SNP_QUERY__GET_CELL_AS_INT:
			return "ControllerSnapshotQueryGetCellAsInt";
		case SNP_QUERY__GET_CELL_AS_STRING:
			return "ControllerSnapshotQueryGetCellAsString";
		case SNP_QUERY__GET_CELL_AS_FLOAT:
			return "ControllerSnapshotQueryGetCellAsFloat";
		case SNP_QUERY__GET_CELL_AS_INT_WITH_DEFAULT:
			return "ControllerSnapshotQueryGetCellAsIntWithDefault";
		case SNP_QUERY__GET_CELL_AS_STRING_WITH_DEFAULT:
			return "ControllerSnapshotQueryGetCellAsStringWithDefault";
		case SNP_QUERY__GET_CELL_AS_FLOAT_WITH_DEFAULT:
			return "ControllerSnapshotQueryGetCellAsFloatWithDefault";
		case SNP_QUERY__GET_SERIALISED_RESULTSET_SIZE:
			return "ControllerSnapshotQueryGetSerialisedResultSetSize";
		case SNP_QUERY__GET_SERIALISED_RESULTSET:
			return "ControllerSnapshotQueryGetSerialisedResultSet";
		case SNP_UPDATE:
			return "ControllerSnapshotUpdate";
		case SNP_QUERY__GET_JSON_RESULTSET_SIZE:
			return "ControllerSnapshotQueryGetJSONResultSetSize";
		case SNP_QUERY__GET_JSON_RESULTSET:
			return "ControllerSnapshotQueryGetJSONResultSet";
		case SNP_QUERY__GET_JSON_GRID_RESULTSET_SIZE:
			return "ControllerSnapshotQueryGetJSONGridResultSetSize";
		case SNP_QUERY__GET_JSON_GRID_RESULTSET:
			return "ControllerSnapshotQueryGetJSONGridResultSet";
		case SNP_QUERY__GET_SQL_SIZE:
			return "ControllerSnapshotQueryGetSQLSize";
		case SNP_QUERY__GET_SQL:
			return "ControllerSnapshotQueryGetSQL";
		case SNP_QUERY__GET_FORMATTED_RESULTSET_SIZE:
			return "ControllerSnapshotQueryGetFormattedResultSetSize";
		case SNP_QUERY__GET_FORMATTED_RESULTSET:
			return "ControllerSnapshotQueryGetFormattedResultSet";

		case SNP_QUERY__CREATE_UPDATING:
			return "ControllerSnapshotUpdatingQueryCreate";
		case SNP_QUERY__GET_UPDATE_COUNT:
			return "ControllerSnapshotQueryGetUpdateCount";

		case SNP_SEGMENTED_TIMINGS_REPORT__CREATE:
			return "ControllerSnapshotNamedSegmentsTimingsReportCreate";
		case SNP_PERIODIC_TIMINGS_REPORT__CREATE:
			return "ControllerSnapshotPeriodicTimingsReportCreate";
		case SNP_SEGMENTED_SAMPLES_REPORT__CREATE:
			return "ControllerSnapshotNamedSegmentsSamplesReportCreate";
		case SNP_PERIODIC_SAMPLES_REPORT__CREATE:
			return "ControllerSnapshotPeriodicSamplesReportCreate";
		}
	}
	else if (method >= PRJ__VACUUM)
	{
		switch (method)
		{
		case PRJ__VACUUM:
			return "ProjectVacuum";

		case PRJ__CREATE_COMPONENTS_FOLDER:
			return "ProjectCreateComponentsFolder";
		case PRJ__COMPONENTS_FOLDER_DELETE:
			return "ProjectComponentsFolderDelete";
		case PRJ__GET_COMPONENTS_FOLDERS_COUNT:
			return "ProjectGetComponentsFoldersCount";
		case PRJ__GET_COMPONENTS_FOLDERS:
			return "ProjectGetComponentsFolders";
		case PRJ__GET_COMPONENTS_FOLDER_NAME:
			return "ProjectGetComponentsFolderName";
		case PRJ__SET_COMPONENTS_FOLDER_NAME:
			return "ProjectSetComponentsFolderName";
		case PRJ__GET_COMPONENTS_FOLDER_DESCRIPTION:
			return "ProjectGetComponentsFolderDescription";
		case PRJ__SET_COMPONENTS_FOLDER_DESCRIPTION:
			return "ProjectSetComponentsFolderDescription";
		case PRJ__GET_COMPONENTS_FOLDER_FOLDER:
			return "ProjectGetComponentsFolderFolder";
		case PRJ__SET_COMPONENTS_FOLDER_FOLDER:
			return "ProjectSetComponentsFolderFolder";
		case PRJ__GET_COMPONENT_FOLDER:
			return "ProjectGetComponentFolder";
		case PRJ__SET_COMPONENT_FOLDER:
			return "ProjectSetComponentFolder";

		case PRJ__CREATE_RESULTS_FOLDER:
			return "ProjectCreateResultsFolder";
		case PRJ__RESULTS_FOLDER_DELETE:
			return "ProjectResultsFolderDelete";
		case PRJ__GET_RESULTS_FOLDERS_COUNT:
			return "ProjectGetResultsFoldersCount";
		case PRJ__GET_RESULTS_FOLDERS:
			return "ProjectGetResultsFolders";
		case PRJ__GET_RESULTS_FOLDER_NAME:
			return "ProjectGetResultsFolderName";
		case PRJ__SET_RESULTS_FOLDER_NAME:
			return "ProjectSetResultsFolderName";
		case PRJ__GET_RESULTS_FOLDER_DESCRIPTION:
			return "ProjectGetResultsFolderDescription";
		case PRJ__SET_RESULTS_FOLDER_DESCRIPTION:
			return "ProjectSetResultsFolderDescription";
		case PRJ__GET_RESULTS_FOLDER_FOLDER:
			return "ProjectGetResultsFolderFolder";
		case PRJ__SET_RESULTS_FOLDER_FOLDER:
			return "ProjectSetResultsFolderFolder";
		case PRJ__GET_RESULTSDB_FOLDER:
			return "ProjectGetResultsDbFolder";
		case PRJ__SET_RESULTSDB_FOLDER:
			return "ProjectSetResultsDbFolder";

		case PRJ__CREATE_TESTS_FOLDER:
			return "ProjectCreateTestsFolder";
		case PRJ__TESTS_FOLDER_DELETE:
			return "ProjectTestsFolderDelete";
		case PRJ__GET_TESTS_FOLDERS_COUNT:
			return "ProjectGetTestsFoldersCount";
		case PRJ__GET_TESTS_FOLDERS:
			return "ProjectGetTestsFolders";
		case PRJ__GET_TESTS_FOLDER_NAME:
			return "ProjectGetTestsFolderName";
		case PRJ__SET_TESTS_FOLDER_NAME:
			return "ProjectSetTestsFolderName";
		case PRJ__GET_TESTS_FOLDER_DESCRIPTION:
			return "ProjectGetTestsFolderDescription";
		case PRJ__SET_TESTS_FOLDER_DESCRIPTION:
			return "ProjectSetTestsFolderDescription";
		case PRJ__GET_TESTS_FOLDER_FOLDER:
			return "ProjectGetTestsFolderFolder";
		case PRJ__SET_TESTS_FOLDER_FOLDER:
			return "ProjectSetTestsFolderFolder";
		case PRJ__GET_TEST_FOLDER:
			return "ProjectGetTestFolder";
		case PRJ__SET_TEST_FOLDER:
			return "ProjectSetTestFolder";
		case PRJ_FLD__CREATE_TEST:
			return "ProjectFolderCreateTest";
		case PRJ_FLD__GET_TESTS_COUNT:
			return "ProjectFolderGetTestsCount";
		case PRJ_FLD__GET_TESTS:
			return "ProjectFolderGetTests";

		case PRJ__CREATE_WORKFLOW:
			return "ProjectCreateWorkflow";
		case PRJ__GET_WORKFLOWS:
			return "ProjectGetWorkflows";
		case PRJ__GET_WORKFLOWS_COUNT:
			return "ProjectGetWorkflowsCount";
		case PRJ__CREATE_SCENARIO:
			return "ProjectCreateScenario";
		case PRJ__GET_SCENARIOS:
			return "ProjectGetScenarios";
		case PRJ__GET_SCENARIOS_COUNT:
			return "ProjectGetScenariosCount";

		case PRJ_FLD__CREATE_COMPONENT:
			return "ProjectFolderCreateComponent";
		case PRJ_FLD__GET_COMPONENTS_COUNT:
			return "ProjectFolderGetComponentsCount";
		case PRJ_FLD__GET_COMPONENTS:
			return "ProjectFolderGetComponents";

		case PRJ__GET_COMPONENTS:
			return "ProjectGetComponents";
		case PRJ__DELETE_COMPONENT:
			return "ProjectDeleteComponent";
		case PRJ__GET_COMPONENT_TYPE:
			return "ProjectGetComponentType";
		case PRJ__GET_COMPONENT_NAME:
			return "ProjectGetComponentName";
		case PRJ__SET_COMPONENT_NAME:
			return "ProjectSetComponentName";
		case PRJ__GET_COMPONENT_DESCRIPTION:
			return "ProjectGetComponentDescription";
		case PRJ__SET_COMPONENT_DESCRIPTION:
			return "ProjectSetComponentDescription";
		case PRJ__GET_COMPONENT_BEHAVIOUR:
			return "ProjectGetComponentBehaviour";
		case PRJ__SET_COMPONENT_BEHAVIOUR:
			return "ProjectSetComponentBehaviour";
		case PRJ__GET_COMPONENT_BEHAVIOUR_DIGEST:
			return "ProjectGetComponentBehaviourDigest";
		case PRJ__GET_COMPONENT_TYPES:
			return "ProjectGetComponentTypes";
		case PRJ__SET_COMPONENT_TYPE:
			return "ProjectSetComponentType";
		case PRJ__GET_COMPONENT_HINT:
			return "ProjectGetComponentHint";
		case PRJ__SET_COMPONENT_HINT:
			return "ProjectSetComponentHint";
		case PRJ__GET_COMPONENT_DEPRECATED:
			return "ProjectGetComponentDeprecated";
		case PRJ__GET_COMPONENT_BEHAVIOUR_SIZE:
			return "ProjectGetComponentBehaviourSize";

		case PRJ__CREATE_CUSTOM_TEMPLATE:
			return "ProjectCreateCustomTemplate";

		case PRJ__CREATE_TEST:
			return "ProjectCreateTest";
		case PRJ__GET_TESTS:
			return "ProjectGetTests";
		case PRJ__GET_TESTS_COUNT:
			return "ProjectGetTestsCount";
		case PRJ__DELETE_TEST:
			return "ProjectDeleteTest";
		case PRJ__GET_TEST_NAME:
			return "ProjectGetTestName";
		case PRJ__SET_TEST_NAME:
			return "ProjectSetTestName";
		case PRJ__GET_TEST_DESCRIPTION:
			return "ProjectGetTestDescription";
		case PRJ__SET_TEST_DESCRIPTION:
			return "ProjectSetTestDescription";
		case PRJ__TAKE_TEST_SNAPSHOT:
			return "ProjectTakeTestSnapshot";
		case PRJ__GET_TEST_ENGINE_HOST:
			return "ProjectGetTestEngineHost";
		case PRJ__SET_TEST_ENGINE_HOST:
			return "ProjectSetTestEngineHost";
		case PRJ__GET_TEST_ENGINE_PORT:
			return "ProjectGetTestEnginePort";
		case PRJ__SET_TEST_ENGINE_PORT:
			return "ProjectSetTestEnginePort";
		case PRJ__GET_TEST_LOG_LEVEL:
			return "ProjectGetTestLogLevel";
		case PRJ__SET_TEST_LOG_LEVEL:
			return "ProjectSetTestLogLevel";
		case PRJ__GET_TEST_WAIT_TIME:
			return "ProjectGetTestWaitTime";
		case PRJ__SET_TEST_WAIT_TIME:
			return "ProjectSetTestWaitTime";
		case PRJ__GET_TEST_COMPONENT_WAIT_TIME:
			return "ProjectGetTestComponentWaitTime";
		case PRJ__RUN_TEST:
			return "ProjectRunTest";
		case PRJ__GET_TEST_RUNS:
			return "ProjectGetTestRuns";
		case PRJ__GET_TEST_RUNS_COUNT:
			return "ProjectGetTestRunsCount";
		case PRJ__DELETE_TEST_RUN:
			return "ProjectDeleteTestRun";
		case PRJ__GET_TEST_RUN_NAME:
			return "ProjectGetTestRunName";
		case PRJ__SET_TEST_RUN_NAME:
			return "ProjectSetTestRunName";
		case PRJ__GET_TEST_RUN_DESCRIPTION:
			return "ProjectGetTestRunDescription";
		case PRJ__SET_TEST_RUN_DESCRIPTION:
			return "ProjectSetTestRunDescription";
		case PRJ__GET_TEST_CHILD_RUNS:
			return "ProjectGetTestChildRuns";
		case PRJ__GET_TEST_CHILD_RUNS_COUNT:
			return "ProjectGetTestChildRunsCount";

		case PRJ__GET_TEST_RESULTS_MODE:
			return "ProjectGetTestResultsMode";
		case PRJ__SET_TEST_RESULTS_MODE:
			return "ProjectSetTestResultsMode";

		case PRJ__GET_TEST_RESULTSDB:
			return "ProjectGetTestResultsDb";
		case PRJ__SET_TEST_RESULTSDB:
			return "ProjectSetTestResultsDb";

		case PRJ_FLD__CREATE_RESULTSDB:
			return "ProjectFolderCreateResultsDb";
		case PRJ_FLD__GET_RESULTSDBS_COUNT:
			return "ProjectFolderGetResultsDbsCount";
		case PRJ_FLD__GET_RESULTSDBS:
			return "ProjectFolderGetResultsDbs";

		case RESULTSDB__GET_NAME:
			return "ProjectGetResultsDbName";
		case RESULTSDB__SET_NAME:
			return "ProjectSetResultsDbName";
		case RESULTSDB__GET_DESCRIPTION:
			return "ProjectGetResultsDbDescription";
		case RESULTSDB__SET_DESCRIPTION:
			return "ProjectSetResultsDbDescription";

		case RESULTSDB__GET_SNAPSHOTS_COUNT:
			return "ProjectGetResultsDbSnapshotsCount";
		case RESULTSDB__GET_SNAPSHOTS:
			return "ProjectGetResultsDbSnapshots";

		case RESULTSDB__GET_SNAPSHOT_MAPPING:
			return "ProjectGetResultsDbSnapshotMapping";
		case RESULTSDB__GET_MAPPED_BEHAVIOUR:
			return "ProjectGetResultsDbMappedBehaviour";
		case RESULTSDB__GET_BEHAVIOUR:
			return "ProjectGetResultsDbBehaviour";
		case RESULTSDB__GET_BEHAVIOUR_NAME:
			return "ProjectGetResultsDbBehaviourName";
		case RESULTSDB__GET_BEHAVIOUR_DESCRIPTION:
			return "ProjectGetResultsDbBehaviourDescription";
		case RESULTSDB__GET_BEHAVIOUR_HINT:
			return "ProjectGetResultsDbBehaviourHint";
		case RESULTSDB__GET_BEHAVIOUR_DEPRECATED:
			return "ProjectGetResultsDbBehaviourDeprecated";
		case RESULTSDB__GET_BEHAVIOUR_SIZE:
			return "ProjectGetResultsDbBehaviourSize";
		case RESULTSDB__GET_BEHAVIOUR_WAIT_TIME:
			return "ProjectGetResultsDbBehaviourWaitTime";
		case RESULTSDB__GET_BEHAVIOUR_PLACEHOLDERS:
			return "ProjectGetResultsDbBehaviourPlaceholders";
		case RESULTSDB__GET_MAPPING_PLACEHOLDERS:
			return "ProjectGetResultsDbMappingPlaceholders";
		case RESULTSDB__GET_PLACEHOLDER_MAPPING:
			return "ProjectGetResultsDbPlaceholderMapping";

		/*
		case PRJ_RESULTS__GET_BEHAVIOUR:
			return "ProjectResultsDatabaseGetBehaviour";
		case PRJ_RESULTS__SET_BEHAVIOUR:
			return "ProjectResultsDatabaseSetBehaviour";
		case PRJ_RESULTS__GET_BEHAVIOUR_DIGEST:
			return "ProjectResultsDatabaseGetBehaviourDigest";
		*/
		case RDB_SNP__GET_NAME:
			return "ProjectGetResultsDbSnapshotName";
		case RDB_SNP__SET_NAME:
			return "ProjectGetResultsDbSnapshotName";
		case RDB_SNP__GET_DESCRIPTION:
			return "ProjectGetResultsDbSnapshotDescription";
		case RDB_SNP__SET_DESCRIPTION:
			return "ProjectGetResultsDbSnapshotDescription";
		case RDB_SNP__GET_ENGINE_HOST:
			return "ProjectGetResultsDbSnapshotEngineHost";
		case RDB_SNP__SET_ENGINE_HOST:
			return "ProjectGetResultsDbSnapshotEngineHost";
		case RDB_SNP__GET_ENGINE_PORT:
			return "ProjectGetResultsDbSnapshotEnginePort";
		case RDB_SNP__SET_ENGINE_PORT:
			return "ProjectSetResultsDbSnapshotEnginePort";
		case RDB_SNP__GET_LOG_LEVEL:
			return "ProjectGetResultsDbSnapshotLogLevel";
		case RDB_SNP__SET_LOG_LEVEL:
			return "ProjectSetResultsDbSnapshotLogLevel";
		case RDB_SNP__GET_WAIT_TIME:
			return "ProjectGetResultsDbSnapshotWaitTime";
		case RDB_SNP__SET_WAIT_TIME:
			return "ProjectSetResultsDbSnapshotWaitTime";
		case RDB_SNP__RUN:
			return "ProjectResultsDbSnapshotRun";
		case RDB_SNP__GET_RUNS:
			return "ProjectGetResultsDbSnapshotRuns";
		case RDB_SNP__GET_RUNS_COUNT:
			return "ProjectGetResultsDbSnapshotRunsCount";
		case RDB_SNP__DELETE:
			return "ProjectDeleteResultsDbSnapshot";


		//case PRJ_RESULTS__GET_COMPONENT_WAIT_TIME:
		//	return "ProjectResultsDatabaseGetComponentWaitTime";

		case RESULTSDB__RUN:
			return "ProjectResultsDbRun";
		case RESULTSDB__GET_RUNS:
			return "ProjectResultsDbGetRuns";
		case RESULTSDB__GET_RUNS_COUNT:
			return "ProjectResultsDbGetRunsCount";
		case RESULTSDB__DELETE_RUN:
			return "ProjectResultsDbDeleteRun";
		case RESULTSDB__GET_RUN_NAME:
			return "ProjectResultsDbGetRunName";
		case RESULTSDB__SET_RUN_NAME:
			return "ProjectResultsDbSetRunName";
		case RESULTSDB__GET_RUN_DESCRIPTION:
			return "ProjectResultsDbGetRunDescription";
		case RESULTSDB__SET_RUN_DESCRIPTION:
			return "ProjectResultsDbSetRunDescription";
		case RESULTSDB__GET_CHILD_RUNS:
			return "ProjectResultsDbGetChildRuns";
		case RESULTSDB__GET_CHILD_RUNS_COUNT:
			return "ProjectResultsDbGetChildRunsCount";
		case RESULTSDB__DELETE:
			return "ProjectDeleteResultsDb";
		case RESULTSDB__VACUUM:
			return "ProjectVacuumResultsDb";
		case RESULTSDB__GET_RUN_PARENT_RUN:
			return "ProjectResultsDbGetRunParentRun";
		case RESULTSDB__GET_RUN_SNAPSHOT:
			return "ProjectResultsDbGetRunSnapshot";


		/*
		case RESULTSDB__GET_MAPPED_BEHAVIOUR_DESCRIPTION:
			return "ProjectResultsDbGetMappedBehaviourDescription";
		case RESULTSDB__GET_MAPPED_BEHAVIOUR_HINT:
			return "ProjectResultsDbGetMappedBehaviourHint";
		*/

		case PRJ__GET_WORKFLOW_PLACEHOLDER_NAMES:
			return "ProjectGetWorkflowPlaceholderNames";
		case PRJ__GET_TEST_COMPONENT_MAPPING:
			return "ProjectGetTestComponentMapping";
		case PRJ__MAP_TEST_COMPONENT:
			return "ProjectMapTestComponent";
		case PRJ__GET_PLACEHOLDER_COMPONENT_MAPPING:
			return "ProjectGetPlaceholderComponentMapping";
		case PRJ__MAP_PLACEHOLDER_COMPONENT:
			return "ProjectMapPlaceholderComponent";
		case PRJ__GET_COMPONENT_FOR_MAPPING:
			return "ProjectGetComponentForMapping";
		case PRJ__GET_COMPONENT_MAPPING_COUNT:
			return "ProjectGetComponentMappingCount";
		case PRJ__GET_COMPONENT_MAPPING_TESTS:
			return "ProjectGetComponentMappingTests";

		case PRJ__GET_BEHAVIOUR_MAPPING_WORKFLOW_PLACEHOLDER_NAMES:
			return "ProjectGetBehaviourMappingWorkflowPlaceholderNames";
		case PRJ__GET_SNAPSHOT_BEHAVIOUR_MAPPING:
			return "ProjectGetSnapshotBehaviourMapping";
		case PRJ__GET_PLACEHOLDER_BEHAVIOUR_MAPPING:
			return "ProjectGetPlaceholderBehaviourMapping";
		case PRJ__GET_BEHAVIOUR_MAPPING_TYPE:
			return "ProjectGetBehaviourMappingType";
		case PRJ__GET_BEHAVIOUR_MAPPING_NAME:
			return "ProjectGetBehaviourMappingName";
		case PRJ__GET_BEHAVIOUR_FOR_MAPPING:
			return "ProjectGetBehaviourForMapping";
		case PRJ__GET_BEHAVIOUR_BEHAVIOUR:
			return "ProjectGetBehaviourBehaviour";

		case PRJ__GET_TEST_SNAPSHOTS:
			return "ProjectGetTestSnapshots";
		case PRJ__GET_TEST_SNAPSHOTS_COUNT:
			return "ProjectGetTestSnapshotsCount";
		case PRJ__DELETE_SNAPSHOT:
			return "ProjectDeleteSnapshot";
		case PRJ__GET_SNAPSHOT_NAME:
			return "ProjectGetSnapshotName";
		case PRJ__SET_SNAPSHOT_NAME:
			return "ProjectSetSnapshotName";
		case PRJ__GET_SNAPSHOT_DESCRIPTION:
			return "ProjectGetSnapshotDescription";
		case PRJ__SET_SNAPSHOT_DESCRIPTION:
			return "ProjectSetSnapshotDescription";
		case PRJ__GET_SNAPSHOT_ENGINE_HOST:
			return "ProjectGetSnapshotEngineHost";
		case PRJ__GET_SNAPSHOT_ENGINE_PORT:
			return "ProjectGetSnapshotEnginePort";
		case PRJ__GET_SNAPSHOT_LOG_LEVEL:
			return "ProjectGetSnapshotLogLevel";
		case PRJ__GET_SNAPSHOT_WAIT_TIME:
			return "ProjectGetSnapshotWaitTime";
		case PRJ__GET_SNAPSHOT_COMPONENT_WAIT_TIME:
			return "ProjectGetSnapshotComponentWaitTime";

		case PRJ__RUN_SNAPSHOT:
			return "ProjectRunSnapshot";
		case PRJ__GET_SNAPSHOT_RUNS:
			return "ProjectGetSnapshotRuns";
		case PRJ__GET_SNAPSHOT_RUNS_COUNT:
			return "ProjectGetSnapshotRunsCount";
		case PRJ__DELETE_SNAPSHOT_RUN:
			return "ProjectDeleteSnapshotRun";
		case PRJ__GET_SNAPSHOT_RUN_NAME:
			return "ProjectGetSnapshotRunName";
		case PRJ__SET_SNAPSHOT_RUN_NAME:
			return "ProjectSetSnapshotRunName";
		case PRJ__GET_SNAPSHOT_RUN_DESCRIPTION:
			return "ProjectGetSnapshotRunDescription";
		case PRJ__SET_SNAPSHOT_RUN_DESCRIPTION:
			return "ProjectSetSnapshotRunDescription";
		case PRJ__GET_SNAPSHOT_CHILD_RUNS:
			return "ProjectGetSnapshotChildRuns";
		case PRJ__GET_SNAPSHOT_CHILD_RUNS_COUNT:
			return "ProjectGetSnapshotChildRunsCount";
		}
	}
	else if (method >= SC_WS__CREATE_FOLDER)
	{
		switch (method)
		{
		case SC_WS__CREATE_FOLDER:
			return "ControllerCreateFolder";
		case SC_WS__DELETE_FOLDER:
			return "ControllerDeleteFolder";
		case SC_WS__GET_FOLDERS:
			return "ControllerGetFolders";
		case SC_WS__GET_PROJECT_FOLDERS:
			return "ControllerGetProjectFolders";
		case SC_WS__GET_PROJECT_FILES:
			return "ControllerGetProjectFiles";
		case SC_WS__GET_TASK_FOLDERS:
			return "ControllerGetTaskFolders";
		case SC_WS__GET_TASK_FILES:
			return "ControllerGetTaskFiles";
		case SC_WS__GET_TASK:
			return "ControllerGetTask";
		case SC_WS__GET_TASK_TEMPLATISED:
			return "ControllerGetTaskTemplatised";
		case SC_WS__GET_TASK_APPLICATION:
			return "ControllerGetTaskApplication";
		case SC_WS__DELETE_TASK_FILE:
			return "SC_WS__DELETE_TASK_FILE";
		case SC_WS__GET_RUNNINGTEST_FOLDERS:
			return "ControllerGetRunningTestFolders";
		case SC_WS__GET_RUNNINGTEST_FILES:
			return "ControllerGetRunningTestFiles";
		case SC_WS__GET_RESULTS_FOLDERS:
			return "ControllerGetResultsFolders";
		case SC_WS__GET_RESULTS_FILES:
			return "ControllerGetResultsFiles";
		case SC_WS__DELETE_RESULTS_FILE:
			return "ControllerDeleteResultsFile";
		case SC_WS__GET_FILE_LAST_MODIFIED_TIME:
			return "ControllerGetFileLastModifiedTime";
		case SC_WS__CREATE_PROJECT:
			return "ControllerCreateProject";
		case SC_WS__DELETE_PROJECT:
			return "ControllerDeleteProject";
		case SC_WS__RENAME_PROJECT:
			return "ControllerRenameProject";
		case SC_WS__IMPORT_LEGACY_PROJECT:
			return "ControllerImportLegacyProject";
		}
	}
	else if (method >= STC_QUERY__CREATE)
	{
		switch (method)
		{
		case STC_QUERY__CREATE:
			return "TestControllerQueryCreate";
		case STC_QUERY__DESTROY:
			return "TestControllerQueryDestroy";
		case STC_QUERY__GET_ROW_COUNT:
			return "TestControllerQueryGetRowCount";
		case STC_QUERY__GET_COL_COUNT:
			return "TestControllerQueryGetColumnCount";
		case STC_QUERY__GET_COL_NAME:
			return "TestControllerQueryGetColumnName";
		case STC_QUERY__GET_CELL_AS_STRING:
			return "TestControllerQueryGetCellAsString";
		case STC_QUERY__GET_CELL_AS_INT:
			return "TestControllerQueryGetCellAsInt";
		case STC_QUERY__GET_CELL_AS_FLOAT:
			return "TestControllerQueryGetCellAsFloat";
		case STC_QUERY__GET_CELL_AS_STRING_WITH_DEFAULT:
			return "TestControllerQueryGetCellAsStringWithDefault";
		case STC_QUERY__GET_CELL_AS_INT_WITH_DEFAULT:
			return "TestControllerQueryGetCellAsIntWithDefault";
		case STC_QUERY__GET_CELL_AS_FLOAT_WITH_DEFAULT:
			return "TestControllerQueryGetCellAsFloatWithDefault";
		case STC_QUERY__GET_SERIALISED_RESULTSET_SIZE:
			return "TestControllerQueryGetSerialisedResultSetSize";
		case STC_QUERY__GET_SERIALISED_RESULTSET:
			return "TestControllerQueryGetSerialisedResultSet";
		case STC_QUERY__GET_JSON_RESULTSET_SIZE:
			return "TestControllerQueryGetJSONResultSetSize";
		case STC_QUERY__GET_JSON_RESULTSET:
			return "TestControllerQueryGetJSONResultSet";
		case STC_QUERY__GET_JSON_GRID_RESULTSET_SIZE:
			return "TestControllerQueryGetJSONGridResultSetSize";
		case STC_QUERY__GET_JSON_GRID_RESULTSET:
			return "TestControllerQueryGetJSONGridResultSet";
		case STC_QUERY__GET_FORMATTED_RESULTSET_SIZE:
			return "TestControllerQueryGetFormattedResultSetSize";
		case STC_QUERY__GET_FORMATTED_RESULTSET:
			return "TestControllerQueryGetFormattedResultSet";
		case STC_QUERY__REFRESH:
			return "TestControllerQueryRefresh";
		case STC_QUERY__GET_UPDATE_COUNT:
			return "TestControllerQueryGetUpdateCount";

		case STC_STPPDB__UPDATE:
			return "TestControllerUpdateResultsDatabase";

		case STC_SEGMENTED_TIMINGS_REPORT__CREATE:
			return "TestControllerSegmentedTimingsReportCreate";
		case STC_PERIODIC_TIMINGS_REPORT__CREATE:
			return "TestControllerPeriodicTimingsReportCreate";
		case STC_SEGMENTED_SAMPLES_REPORT__CREATE:
			return "TestControllerSegmentedSamplesReportCreate";
		case STC_PERIODIC_SAMPLES_REPORT__CREATE:
			return "TestControllerPeriodicSamplesReportCreate";
		}
	}
	else if (method >= CMP__SET_DRIVING_PERIOD)
	{
		switch (method)
		{
		case CMP__SET_DRIVING_PERIOD:
			return "TestComponentSetDrivingPeriod";
		case CMP__SET_DRIVING_CONCURRENCY:
			return "TestComponentSetDrivingConcurrency";
		case CMP__SET_SIMULATED_WAIT_TIME:
			return "TestComponentSetSimulatedWaitTime";
		case CMP__SET_CONCURRENCY_RAMP_PERIOD:
			return "TestComponentSetConcurrencyRampPeriod";
		case CMP__SET_CONCURRENCY_RAMP_MULTIPLIER:
			return "TestComponentSetConcurrencyRampMultiplier";
		case CMP__SET_SCRIPT_WAIT_MULTIPLIER:
			return "TestComponentSetScriptWaitTimeMultiplier";
		case CMP__SET_DRIVE_BY_CONCURRENCY:
			return "TestComponentSetDriveByConcurrency";
		case CMP__SET_AUTO_RAMP:
			return "TestComponentSetAutoRamp";
		case CMP__START_SEGMENT:
			return "TestComponentSegmentStart";
		case CMP__FINISH_SEGMENT:
			return "TestComponentSegmentFinish";

		case CMP__GET_DRIVING_PERIOD:
			return "TestComponentGetDrivingPeriod";
		case CMP__GET_DRIVING_CONCURRENCY:
			return "TestComponentGetDrivingConcurrency";
		case CMP__GET_SIMULATED_WAIT_TIME:
			return "TestComponentGetSimulatedWaitTime";
		case CMP__GET_CONCURRENCY_RAMP_PERIOD:
			return "TestComponentGetConcurrencyRampPeriod";
		case CMP__GET_CONCURRENCY_RAMP_MULTIPLIER:
			return "TestComponentGetConcurrencyRampMultiplier";
		case CMP__GET_SCRIPT_WAIT_MULTIPLIER:
			return "TestComponentGetScriptWaitTimeMultiplier";
		case CMP__GET_DRIVE_BY_CONCURRENCY:
			return "TestComponentGetDriveByConcurrency";
		case CMP__GET_AUTO_RAMP:
			return "TestComponentGetAutoRamp";

		case CMP__GET_INITIALISE_SUCCESS_COUNT:
			return "TestComponentGetInitialiseSuccessCount";
		case CMP__GET_FINALISE_SUCCESS_COUNT:
			return "TestComponentGetFinaliseSuccessCount";
		case CMP__GET_CONNECTOR:
			return "TestComponentGetConnector";

		case CMP__CONFIG_TASKEDIT_SET_VARIANTS:
			return "TestComponentConfigureTaskEditSetVariants";

		case CMP__CONFIGURE_POPULATION_SIZE:
			return "TestComponentConfigurePopulationSize";
		case CMP__CONFIGURE_POPULATION_EXTRA:
			return "TestComponentConfigurePopulationExtra";
		case CMP__CONFIGURE_DRIVE_BY_CONCURRENCY:
			return "TestComponentConfigureDriveByConcurrency";
		case CMP__CONFIGURE_DRIVE_BY_THROUGHPUT:
			return "TestComponentConfigureDriveByThroughput";
		case CMP__CONFIGURE_SIMULATED_WAIT_TIME:
			return "TestComponentConfigureSimulatedWaitTime";
		case CMP__CONFIGURE_USER_RAMP:
			return "TestComponentConfigureUserRamp";
		case CMP__CONFIGURE_AUTO_RAMP:
			return "TestComponentConfigureAutoRamp";
		case CMP__CONFIGURE_TASK_SEQ_PICKER:
			return "TestComponentConfigureTaskSequentialPickerStartIndex";

		case CMP__CONFIG_GET_POPULATION_SIZE:
			return "TestComponentConfigurationGetPopulationSize";
		case CMP__CONFIG_GET_POPULATION_EXTRA:
			return "TestComponentConfigurationGetPopulationExtra";
		case CMP__CONFIG_GET_SIMULATED_WAIT_TIME:
			return "TestComponentConfigurationGetSimulatedWaitTime";
		case CMP__CONFIG_GET_IS_AUTO_RAMP:
			return "TestComponentConfigurationGetIsAutoRamp";
		case CMP__CONFIG_GET_USER_RAMP_WAIT:
			return "TestComponentConfigurationGetUserRampWait";
		case CMP__CONFIG_GET_AUTO_RAMP_MULTIPLIER:
			return "TestComponentConfigurationGetAutoRampMultiplier";
		case CMP__CONFIG_GET_TASK_SEQ_PICKER:
			return "TestComponentConfigurationGetTaskSequentialPickerStartIndex";

		case CMP__GET_LATEST_CONCURRENCY:
			return "TestComponentGetLatestConcurrency";
		case CMP__GET_LATEST_ITERATIONS:
			return "TestComponentGetLatestIterations";
		case CMP__GET_LATEST_RESPONSE_TIMESTAMP:
			return "TestComponentGetLatestResponseTimeStamp";
		case CMP__GET_LATEST_RESPONSE_TIME:
			return "TestComponentGetLatestResponseTime";
		case CMP__GET_LATEST_RESPONSE_WAIT:
			return "TestComponentGetLatestResponseWait";
		case CMP__GET_LATEST_RESPONSE_FAILS:
			return "TestComponentGetLatestResponseFails";

		case CMP__TAKE_MEASUREMENT:
			return "TestComponentTakeMeasurement";
		case CMP__AWAIT_MEASUREMENT:
			return "TestComponentAwaitMeasurement";
		}
	}
	else if (method >= STC__SET_LOG_LEVEL)
	{
		switch(method)
		{
		case STC__SET_LOG_LEVEL:
			return "TestControllerSetLogLevel";
		case STC__GET_LOG_LEVEL:
			return "TestControllerGetLogLevel";
		case STC__DESTROY:
			return "TestControllerDestroy";
		case STC__ABORT:
			return "TestControllerAbortTest";
		case STC__DISCONNECT:
			return "TestControllerDisconnect";
		case STC__LOG:
			return "TestControllerLog";

		case STC__PING:
			return "STC__PING";
		case STC__SET_ENGINE_DISTRIBUTION:
			return "TestControllerConfigureEngineDistribution";
		case STC__CONFIGURE_FROM_PTD:
			return "TestControllerConfigureFromPTD";
		case STC__CONFIGURE_FROM_TASK:
			return "TestControllerConfigureFromTask";
		case STC__CONFIGURE_ADD_TASK:
			return "TestControllerConfigureAddTestComponent";
		case STC__GET_TESTCOMPONENT:
			return "TestControllerGetTestComponent";
		case STC__SET_INITIALISATION_CONCURRENCY:
			return "TestControllerConfigureSetInitialisationConcurrency";
		case STC__SET_FINALISATION_CONCURRENCY:
			return "TestControllerConfigureSetFinalisationConcurrency";
		case STC__GET_NAME:
			return "TestControllerGetTestName";
		case STC__SET_NAME:
			return "TestControllerConfigureSetTestName";
		case STC__GET_RESULTS_DATABASE_PATH:
			return "TestControllerGetResultsDatabasePath";
		case STC__SET_RESULTS_DATABASE_PATH:
			return "TestControllerConfigureSetResultsDatabasePath";
		case STC__SET_RESULTS_DATABASE_SNAPSHOT:
			return "TestControllerConfigureSetProjectSnapshotId";
		case STC__CONFIGURE_FROM_STPPDB:
			return "TestControllerConfigureFromSTPPDB";
		case STC__CONFIGURE_FROM_STPPDB_READONLY:
			return "TestControllerConfigureFromSTPPDB_ReadOnly";
		case STC__SET_TEST_DEFINITION:
			return "TestControllerSetTestDefinition";
		case STC__GET_TEST_DEFINITION:
			return "TestControllerGetTestDefinition";
		case STC__SET_ENGINE_INSTANCE_HOST:
			return "TestControllerConfigureEngineSetInstanceHost";
		case STC__ADD_ENGINE_MACHINE_HOST:
			return "TestControllerConfigureEngineAddAgentHost";
		case STC__CLEAR_ENGINE_MACHINE_HOSTS:
			return "TestControllerConfigureEngineClearAgentHosts";
		case STC__SET_ENGINE_MULTIPROCESS:
			return "TestControllerConfigureEngineSetMultiProcess";
		case STC__GET_TESTCOMPONENT_NAMES:
			return "TestControllerGetTestComponentNames";
		case STC__SET_RESULTS_DATABASE_TEST:
			return "TestControllerConfigureSetProjectTestId";
		case STC__GET_RESULTS_DATABASE_PROJECT:
			return "TestControllerGetProjectName";
		case STC__GET_RESULTS_DATABASE_ID:
			return "TestControllerGetProjectResultsDatabaseId";
		case STC__GET_RESULTS_DATABASE_TEST:
			return "TestControllerGetProjectTestId";
		case STC__SET_PROJECT_INFO:
			return "TestControllerSetProjectInfo";

		case STC__GET_RUNGUID:
			return "TestControllerGetRunGuid";
		case STC__SET_RUNGUID:
			return "TestControllerConfigureSetRunGuid";
		case STC__GET_PARENT_RUNGUID:
			return "TestControllerGetParentRunGuid";
		case STC__SET_PARENT_RUNGUID:
			return "TestControllerConfigureSetParentRunGuid";

		case STC__START_TEST:
			return "TestControllerStartTest";
		case STC__STOP_TEST:
			return "TestControllerStopTest";
		case STC__WAIT_INITIALISATION:
			return "TestControllerWaitForInitialisation";
		case STC__WAIT_FINALISATION:
			return "TestControllerWaitForFinalisation";
		case STC__RUN_CONTROLSEQUENCE:
			return "TestControllerRunControlSequence";
		case STC__START_SEGMENT:
			return "TestControllerSegmentStart";
		case STC__FINISH_SEGMENT:
			return "TestControllerSegmentFinish";
		case STC__STOP_AND_DESTROY:
			return "TestControllerStopAndDestroy";
		case STC__WAIT_STOP_REQUESTED:
			return "TestControllerWaitForStopRequested";
		case STC__WAIT_STOP_COMPLETED:
			return "TestControllerWaitForStopCompleted";

		case STC__START_PERFMON_TESTCONTROLLER:
			return "PerfmonTestControllerStart";

		case STC_TELEGRAF_WRITER__CREATE:
			return "TelegrafWriterCreate";
		case STC_TELEGRAF_WRITER__DESTROY:
			return "TelegrafWriterDestroy";
		case STC_TELEGRAF_WRITER__EXCLUDE_CMP:
			return "TelegrafWriterExcludeTestComponent";
		case STC_TELEGRAF_WRITER__INCLUDE_CMP:
			return "TelegrafWriterIncludeTestComponent";
		case STC_TELEGRAF_WRITER__ON:
			return "TelegrafWriterOn";
		case STC_TELEGRAF_WRITER__OFF:
			return "TelegrafWriterOff";
		case STC_TELEGRAF_WRITER__SET_TAG:
			return "TelegrafWriterSetTag";
		case STC_TELEGRAF_WRITER__INCLUDE_TAG:
			return "TelegrafWriterIncludeTag";
		case STC_TELEGRAF_WRITER__EXCLUDE_TAG:
			return "TelegrafWriterExcludeTag";

		case STC_SE__SET_PROJECT:
			return "STC_SE__SET_PROJECT";
		case STC_SE__SET_LASSIE:
			return "STC_SE__SET_LASSIE";
		case STC_SE__SET_HOST:
			return "STC_SE__SET_HOST";
		case STC_SE__SET_PORT:
			return "STC_SE__SET_PORT";
		case STC_SE__ADD_NOTIFICATION_LISTENER:
			return "STC_SE__ADD_NOTIFICATION_LISTENER";
		case STC_SE__CREATE_APPLICATION_CHANNEL:
			return "STC_SE__CREATE_APPLICATION_CHANNEL";
		case STC_SE__CREATE_ENGINE_INSTANCE:
			return "TestControllerCreateEngineInstance";
		case STC_SE__CONFIGURE_ENGINE:
			return "TestControllerConfigureEngine";
		case STC_SE__PROGRAM_START:
			return "STC_SE__PROGRAM_START";
		case STC_SE__PROGRAM_ABORT:
			return "STC_SE__PROGRAM_ABORT";
		case STC_SE__PROGRAM_EXITS:
			return "STC_SE__PROGRAM_EXITS";
		case STC_SE__PROGRAM_FINISH:
			return "STC_SE__PROGRAM_FINISH";
		case STC_SE__DESTROY_ENGINE_INSTANCE:
			return "STC_SE__DESTROY_ENGINE_INSTANCE";
		case STC_SE__SPAWN_ATTACH:
			return "STC_SE__SPAWN_ATTACH";
		case STC_SE__SPAWN_DETACH:
			return "STC_SE__SPAWN_DETACH";
		case STC_SE__AGENT_ATTACH:
			return "STC_SE__AGENT_ATTACH";
		case STC_SE__AGENT_DETACH:
			return "STC_SE__AGENT_DETACH";
		case STC_SE__VARIABLE_ATTACH:
			return "STC_SE__VARIABLE_ATTACH";
		case STC_SE__VARIABLE_DETACH:
			return "STC_SE__VARIABLE_DETACH";
		case STC_SE__SEMAPHORE_ATTACH:
			return "STC_SE__SEMAPHORE_ATTACH";
		case STC_SE__SEMAPHORE_DETACH:
			return "STC_SE__SEMAPHORE_DETACH";
		case STC_SE__VARIABLE_STORE_BYTE:
			return "STC_SE__VARIABLE_STORE_BYTE";
		case STC_SE__VARIABLE_STORE_SHORT:
			return "STC_SE__VARIABLE_STORE_SHORT";
		case STC_SE__VARIABLE_STORE_INT:
			return "STC_SE__VARIABLE_STORE_INT";
		case STC_SE__VARIABLE_STORE_LONG:
			return "STC_SE__VARIABLE_STORE_LONG";
		case STC_SE__VARIABLE_STORE_FLOAT:
			return "STC_SE__VARIABLE_STORE_FLOAT";
		case STC_SE__VARIABLE_STORE_DOUBLE:
			return "STC_SE__VARIABLE_STORE_DOUBLE";
		case STC_SE__VARIABLE_STORE_STRING:
			return "STC_SE__VARIABLE_STORE_STRING";
		case STC_SE__SET_RAMP_TARGET:
			return "STC_SE__SET_RAMP_TARGET";
		case STC_SE__GET_PROJECT:
			return "STC_SE__GET_PROJECT";
		case STC_SE__RECONNECT:
			return "STC_SE__RECONNECT";
		case STC_SE__SELF_TERMINATE:
			return "STC__SELF_TERMINATE";
		}
	}
	else
	{
		switch (method)
		{
		case SCAPAAPI__SET_LOG_LEVEL:
			return "SetLogLevel";
		case SCAPAAPI__SET_CONNECT_BACK_PORT:
			return "SetConnectBackPort";
		case SCAPAAPI__GET_ERROR_MESSAGE:
			return "GetErrorMessage";
		case SCAPAAPI__GET_ERRTYPE_NAME:
			return "GetErrTypeName";
		case SCAPAAPI__GET_LOG_LEVEL:
			return "GetLogLevel";
		case SCAPAAPI__LOG:
			return "Log";
		case SCAPAAPI__SET_LOG_ARG_MAX_LEN:
			return "SetLogArgMaxLen";
		case SCAPAAPI__GET_LOG_ARG_MAX_LEN:
			return "GetLogArgMaxLen";
		case SCAPAAPI__SLEEP:
			return "Sleep";
		case SCAPAAPI__SHINI:
			return "SecStartup";
		case SCAPAAPI__SHFIN:
			return "SecShutdown";
		case SCAPAAPI__SHIN:
			return "SecEnc";
		case SCAPAAPI__SHOUT:
			return "SecDec";
		case SCAPAAPI__SHNEWKEY:
			return "SecNew";
		case SCAPAAPI__SHCACHEKEY:
			return "SecCache";
		case SCAPAAPI__SHSAVE:
			return "SecSave";

		case SCAPAAPI__INT_TO_STRING:
			return "IntegerToString";
		case SCAPAAPI__STRING_TO_INT:
			return "StringToInteger";
		case SCAPAAPI__LONG_TO_STRING:
			return "LongToString";
		case SCAPAAPI__STRING_TO_LONG:
			return "StringToLong";
		case SCAPAAPI__FLOAT_TO_STRING:
			return "FloatToString";
		case SCAPAAPI__STRING_TO_FLOAT:
			return "StringToFloat";
		case SCAPAAPI__DOUBLE_TO_STRING:
			return "DoubleToString";
		case SCAPAAPI__STRING_TO_DOUBLE:
			return "StringToDouble";

		case SCAPAAPI__FILE_DUMP:
			return "DumpToFile";

		case PDH__BROWSE:	// Not complete !
			return "PerfmonCountersBrowse";

		case PDH_QUERY__CREATE:
			return "PerfmonQueryCreate";
		case PDH_QUERY__DESTROY:
			return "PerfmonQueryDestroy";
		case PDH_QUERY__SAMPLE:
			return "PerfmonQuerySample";

		//case DATABASE_CONNECTION__STC_AUTO_CREATE:
		//	return "TestControllerDatabaseAutoConnect";
		case DATABASE_CONNECTION__STC_CREATE:
			return "DatabaseConnectTestController";
		case DATABASE_CONNECTION__SC_STPPDB_CREATE:
			return "DatabaseConnectStppdbFile";
		case DATABASE_CONNECTION__SC_SNP_CREATE:
			return "DatabaseConnectProjectSnapshot";
		case DATABASE_CONNECTION__SC_TDB_CREATE:
			return "DatabaseConnectProjectTest";
		case DATABASE_CONNECTION__SC_PRJ_CREATE:
			return "DatabaseConnectProject";
		case DATABASE_CONNECTION__SC_RDB_CREATE:
			return "DatabaseConnectProjectResultsDb";

		case DATABASE_CONNECTION__DESTROY:
			return "DatabaseDisconnect";

		case DATABASE_CONNECTION__UPDATE:
			return "DatabaseUpdate";

		case DATABASE_CONNECTION__STPPDB_SEGMENTED_TIMINGS_QUERY_CREATE:
			return "DatabaseQueryStppdbSegmentedTimings";
		case DATABASE_CONNECTION__STPPDB_PERIODIC_TIMINGS_QUERY_CREATE:
			return "DatabaseQueryStppdbPeriodicTimings";
		case DATABASE_CONNECTION__STPPDB_SEGMENTED_SAMPLES_QUERY_CREATE:
			return "DatabaseQueryStppdbSegmentedSamples";
		case DATABASE_CONNECTION__STPPDB_PERIODIC_SAMPLES_QUERY_CREATE:
			return "DatabaseQueryStppdbPeriodicSamples";

		case DATABASE_QUERY_RESULT__CREATE:
			return "DatabaseQuery";
		case DATABASE_QUERY_RESULT__REFRESH:
			return "DatabaseQueryResultRefresh";
		case DATABASE_QUERY_RESULT__DESTROY:
			return "DatabaseQueryResultDestroy";
		case DATABASE_QUERY_RESULT__GET_ROW_COUNT:
			return "DatabaseQueryResultGetRowCount";
		case DATABASE_QUERY_RESULT__GET_COLUMN_COUNT:
			return "DatabaseQueryResultGetColumnCount";
		case DATABASE_QUERY_RESULT__GET_COLUMN_NAME:
			return "DatabaseQueryResultGetColumnName";
		case DATABASE_QUERY_RESULT__GET_CELL_VALUE:
			return "DatabaseQueryResultGetCellValue";
		case DATABASE_QUERY_RESULT__GET_CELL_VALUE_WITH_DEFAULT:
			return "DatabaseQueryResultGetCellValueWithDefault";
		case DATABASE_QUERY_RESULT__GET_FORMATTED:
			return "DatabaseQueryResultGetFormatted";
		case DATABASE_QUERY_RESULT__GET_FORMATTED_SIZE:
			return "DatabaseQueryResultGetFormattedSize";
		case DATABASE_QUERY_RESULT__GET_UPDATE_COUNT:
			return "DatabaseQueryResultGetUpdateCount";

		case SE_CLIENT__CREATE:
			return "ScapaAPIClientCreate";
		case SE_CLIENT__DESTROY:
			return "ScapaAPIClientDestroy";
		case SE_CLIENT__LOGGING:
			return "ScapaAPIClientLogging";

		case SC__AUTO_CONNECT:
			return "ControllerAutoConnect";
		case SC__CONNECT:
			return "ControllerConnect";
		case SC__DISCONNECT:
			return "ControllerDisconnect";
		case SC__PING:
			return "ControllerPing";
		case SC__GET_WORKSPACE:
			return "ControllerGetWorkspace";
		case SC__SYNCH_EXEC_COMMAND:
			return "ControllerSynchExecCommand";
		case SC__CONNECT_TESTCONTROLLER_USING_PORT:
			return "TestControllerConnect";
		case SC__CONNECT_TESTCONTROLLER_USING_ID:
			return "TestControllerConnectUsingId";
		case SC__VALIDATE_ENGINE_DISTRIBUTION:
			return "ControllerValidateEngineDistribution";
		case SC__CREATE_TESTCONTROLLER:
			return "TestControllerCreate";
		case SC__CREATE_TESTCONTROLLER_INPROC:
			return "TestControllerCreateInProc";
		case SC__SET_LOG_LEVEL:
			return "ControllerSetLogLevel";
		case SC__GET_LOG_LEVEL:
			return "ControllerGetLogLevel";
		case SC__RUN_SNAPSHOT:
			return "ControllerRunSnapshot";
		case SC__LOG:
			return "ControllerLog";
		case SC__RUN_RESULTSDB_SNAPSHOT:
			return "ControllerRunResultsDbSnapshot";
		case SC__UPGRADE:
			return "ControllerUpgrade";
		case SC__NEEDS_UPGRADE:
			return "ControllerNeedsUpgrade";
		case SC__GET_TESTCONTROLLER_PORTS:
			return "ControllerGetTestControllerPorts";

		case SC__GET_SECURITY_STATUS:
			return "ControllerGetSecurityStatus";
		case SC__CHANGE_PWD:
			return "ControllerChangePwd";
		case SC__GET_PWD_FILE_STATUS:
			return "ControllerGetPwdFileStatus";
		case SC__SET_PWD_FILE_STATUS:
			return "ControllerSetPwdFileStatus";
		case SC__UNLOCK:
			return "ControllerUnlock";
		case SC__LOCK:
			return "ControllerLock";
		case SC__UNLOCK_LOCAL:
			return "ControllerUnlockLocal";
		case SC__LOCK_LOCAL:
			return "ControllerLockLocal";
		case SC__CREATE_KEY:
			return "ControllerCreateKey";
		case SC__GET_KEYS:
			return "ControllerGetKeys";
		case SC__GET_KEY_VALUE:
			return "ControllerGetKeyValue";
		case SC__SET_KEY_DESCRIPTION:
			return "ControllerSetKeyDescription";
		case SC__GET_KEY_DESCRIPTION:
			return "ControllerGetKeyDescription";
		case SC__DELETE_KEY:
			return "ControllerDeleteKey";
		case SC__EXPORT_KEY:
			return "ControllerExportKey";
		case SC__IMPORT_KEY:
			return "ControllerImportKey";
		case SC__ENCRYPT:
			return "ControllerEncrypt";
		case SC__DECRYPT:
			return "ControllerDecrypt";

		case SC__GET_CONNECTORS:
			return "ControllerGetConnectors";
		case SC__GET_COLLATORS:
			return "ControllerGetCollators";
		case SC__GET_MEDIATORS:
			return "ControllerGetMediators";
		case SC__GET_MEDIATOR_NAME:
			return "ControllerGetMediatorName";
		case SC__GET_MEDIATOR_DESCRIPTION:
			return "ControllerGetMediatorDescription";
		case SC__GET_MEDIATOR_IS_COLLATOR:
			return "ControllerGetMediatorIsCollator";
		case SC__GET_MEDIATOR_IS_STOPPABLE:
			return "ControllerGetMediatorIsStoppable";
		case SC__GET_MEDIATOR_IS_TIMEABLE:
			return "ControllerGetMediatorIsTimeable";
		}
	}

	return "!UnnamedAPI!";
}