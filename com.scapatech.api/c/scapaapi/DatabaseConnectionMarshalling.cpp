#include "scapaapi.hpp"

int GetDatabaseConnectionIndexById(ScapaAPIClient *client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index)
{
	int rtn = FAILURE;

	*index = 0;

	if (id > 0)
	{
		while (*index < databaseConnectionsCount && databaseConnections[*index].id != id)
			(*index)++;

		if (*index < databaseConnectionsCount)
		{
			rtn = SUCCESS;

			if (log)
				logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Found %s%d at %ss[%d]", DATABASE_CONNECTION_PREFIX, id, DATABASE_CONNECTION_DESC, *index);
		}
		else
			rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %s%d not found in %ss[]", FAILURE_DESC, DATABASE_CONNECTION_PREFIX, id, DATABASE_CONNECTION_DESC) : FAILURE;
	}
	else
		rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %d is not a valid %s id", FAILURE_DESC, id, DATABASE_CONNECTION_DESC) : FAILURE;

	return rtn;
}

void clearDatabaseConnectionSlot(int index)
{
	databaseConnections[index].id = 0;
	databaseConnections[index].type = 0;
	databaseConnections[index].objectType = 0;
	databaseConnections[index].objectId = 0;
	databaseConnections[index].driver = NULL;
	databaseConnections[index].url = NULL;
}

int NewDatabaseConnection(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int* index)
{
	int rtn = FAILURE;
	int id, tmp;

	*index = 0;

	while (*index < databaseConnectionsCount && databaseConnections[*index].id > 0)
		(*index)++;

	if (*index == databaseConnectionsCount)
		databaseConnections = (DatabaseConnection*)realloc(databaseConnections, sizeof(DatabaseConnection) * (++databaseConnectionsCount));

	id = logger->NewID();

	while (GetDatabaseConnectionIndexById(client, FALSE, errId, errMsgLen, methodDesc, id, &tmp) == SUCCESS)
		id = logger->NewID();

	clearDatabaseConnectionSlot(*index);

	databaseConnections[*index].id = id;

	logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, methodDesc, "Created new %s '%s%d' at %ss[%d]", DATABASE_CONNECTION_DESC, DATABASE_CONNECTION_PREFIX, id, DATABASE_CONNECTION_DESC, *index);

	return SUCCESS;
}

int GetProjectNameAndSnapshotIdFromDatabaseConnection(ScapaAPIClient *client, int* errId, int* errMsgLen, char *methodDesc, DatabaseConnection* db, char** projectName, char** snapshotId)
{
	int rtn = SUCCESS;
	int urlLen = strlen(db->url);

	*projectName = (char*)realloc(*projectName, 1);
	*snapshotId = (char*)realloc(*snapshotId, 1);

	memset(*projectName, 0, 1);
	memset(*snapshotId, 0, 1);

	switch (db->type)
	{
	case DATABASE_CONNECTION__SC_STPPDB_CREATE:
	{
		*snapshotId = (char*)realloc(*snapshotId, urlLen);

		memset(*snapshotId, 0, urlLen);

		if (strstr(db->url, "stpp:stppdb:\"") == db->url)
		{
			memcpy(*snapshotId, db->url + 13, urlLen - 14);

			logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "File:[%s]", *snapshotId);
		}
		else
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - Unable to parse stppdb-file-path from %s-URL:[%s]", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->url);
	}
	break;

	case DATABASE_CONNECTION__SC_SNP_CREATE:
	{
		*projectName = (char*)realloc(*projectName, urlLen);
		*snapshotId = (char*)realloc(*snapshotId, urlLen);

		memset(*projectName, 0, urlLen);
		memset(*snapshotId, 0, urlLen);

		rtn = FAILURE;

		if (strstr(db->url, "stpp:snp:\"") == db->url)
		{
			char* sep = strstr(db->url + 10, "\":\"");

			if (sep)
			{
				memcpy(*projectName, db->url + 10, (sep - db->url) - 10);

				sep += 3;

				memcpy(*snapshotId, sep, (urlLen - (sep - db->url)) - 1);

				logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Project:[%s], Snapshot:[%s]", *projectName, *snapshotId);

				rtn = SUCCESS;
			}
		}

		if (rtn != SUCCESS)
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - Unable to parse project-name and snapshot-id from %s-URL:[%s]", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->url);
	}
	break;

	case DATABASE_CONNECTION__SC_TDB_CREATE:
	{
		char* testId = (char*)malloc(urlLen);
		*projectName = (char*)realloc(*projectName, urlLen);

		memset(*projectName, 0, urlLen);
		memset(testId, 0, urlLen);

		rtn = FAILURE;

		if (strstr(db->url, "stpp:tdb:\"") == db->url)
		{
			char* sep = strstr(db->url + 10, "\":\"");

			if (sep)
			{
				memcpy(*projectName, db->url + 10, (sep - db->url) - 10);

				sep += 3;

				memcpy(testId, sep, (urlLen - (sep - db->url)) - 1);

				sprintf(*projectName + strlen(*projectName), "\\%s\0", testId);

				logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Project\\Test:[%s], Snapshot:[]", *projectName);

				rtn = SUCCESS;
			}
		}

		if (rtn != SUCCESS)
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - Unable to parse project-name and test-id from %s-URL:[%s]", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->url);

		free(testId);
	}
	break;

	case DATABASE_CONNECTION__SC_RDB_CREATE:
	{
		char* resultsDbId = (char*)malloc(urlLen);
		*projectName = (char*)realloc(*projectName, urlLen);

		memset(*projectName, 0, urlLen);
		memset(resultsDbId, 0, urlLen);

		rtn = FAILURE;

		if (strstr(db->url, "stpp:rdb:\"") == db->url)
		{
			char* sep = strstr(db->url + 10, "\":\"");

			if (sep)
			{
				memcpy(*projectName, db->url + 10, (sep - db->url) - 10);

				sep += 3;

				memcpy(resultsDbId, sep, (urlLen - (sep - db->url)) - 1);

				sprintf(*projectName + strlen(*projectName), "\\%s\0", resultsDbId);

				logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Project\\ResultsDb:[%s], Snapshot:[]", *projectName);

				rtn = SUCCESS;
			}
		}

		if (rtn != SUCCESS)
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - Unable to parse project-name and resultsDb-id from %s-URL:[%s]", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->url);

		free(resultsDbId);
	}
	break;

	case DATABASE_CONNECTION__SC_PRJ_CREATE:
	{
		*projectName = (char*)realloc(*projectName, urlLen);

		memset(*projectName, 0, urlLen);

		if (strstr(db->url, "stpp:prj:\"") == db->url)
		{
			memcpy(*projectName, db->url + 10, urlLen - 11);

			logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Project:[%s]", *projectName);

			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - %s-Driver:[%s] not yet supported", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->driver);
		}
		else
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - Unable to parse project-name from %s-URL:[%s]", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->url);
	}
	break;

	default:
		rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - Unknown %s-Type:[%d]", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->type);
		break;
	}

	return rtn;
}

int CreateDatabaseConnection(ScapaAPIClient *client, int* errId, int* errMsgLen, int objectType, int objectId, short connectionType, int* connectionId, char* driver, char* url)	
{
	int rtn = FAILURE;
	int index = 0;
	char *myMethodDesc = NULL;
	
	constructMethodDesc(&myMethodDesc, NULL, objectType, objectId, connectionType, "URL:[%s]", url);

	EnterCriticalSection(&databaseConnectionMngmntSerialiser);

	if ((rtn = NewDatabaseConnection(client, errId, errMsgLen, myMethodDesc, &index)) == SUCCESS) // Create the ScapaAPI managment object
	{
		databaseConnections[index].type = connectionType;
		databaseConnections[index].objectType = objectType;
		databaseConnections[index].objectId = objectId;
		databaseConnections[index].driver = (char*)realloc(databaseConnections[index].driver, strlen(driver) + 1);
		sprintf(databaseConnections[index].driver, "%s\0", driver);
		databaseConnections[index].url = (char*)realloc(databaseConnections[index].url, strlen(url) + 1);
		sprintf(databaseConnections[index].url, "%s\0", url);

		*connectionId = databaseConnections[index].id;
	}

	LeaveCriticalSection(&databaseConnectionMngmntSerialiser);

	free(myMethodDesc);

	return rtn;
}

int CreateTestControllerDatabaseConnection(ScapaAPIClient *client, int* errId, int* errMsgLen, int testControllerId, int* connectionId)
{
	return CreateDatabaseConnection(client, errId, errMsgLen, TEST_CONTROLLER, testControllerId, DATABASE_CONNECTION__STC_CREATE, connectionId, "com.scapatech.TestControllerDriver", "stpp:stc");
}
int JCreateTestControllerDatabaseConnection(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int testControllerId = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, TEST_CONTROLLER, testControllerId, DATABASE_CONNECTION__STC_CREATE, "");

	if ((rtn = GetTestControllerID(&errId, &errMsgLen, myMethodDesc, env, caller, &testControllerId)) == SUCCESS)
	{
		int connectionId = 0;

		freeMethod = constructMethodDesc(&myMethodDesc, NULL, TEST_CONTROLLER, testControllerId, DATABASE_CONNECTION__STC_CREATE, "");

		if ((rtn = CreateTestControllerDatabaseConnection(NULL, &errId, &errMsgLen, testControllerId, &connectionId)) == SUCCESS)
			rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, connectionId);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int CreateStppdbFileDatabaseConnection(ScapaAPIClient *client, int* errId, int* errMsgLen, int controllerId, int* connectionId, char* stppdbFilePath)
{
	int sts = FAILURE;
	char* url = (char*)malloc(strlen(stppdbFilePath) + 16);

	sprintf(url, "stpp:stppdb:\"%s\"\0", stppdbFilePath);

	sts = CreateDatabaseConnection(client, errId, errMsgLen, CONTROLLER, controllerId, DATABASE_CONNECTION__SC_STPPDB_CREATE, connectionId, "com.scapatech.StppdbFileDriver", url);

	free(url);

	return sts;
}
int JCreateStppdbFileDatabaseConnection(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int controllerId = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, controllerId, DATABASE_CONNECTION__SC_STPPDB_CREATE, "");

	if ((rtn = GetControllerID(&errId, &errMsgLen, myMethodDesc, env, caller, &controllerId)) == SUCCESS)
	{
		char* stppdbFilePath = NULL;

		if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getStppdbFilePath", &stppdbFilePath)) == SUCCESS)
		{
			int connectionId = 0;

			freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, controllerId, DATABASE_CONNECTION__SC_STPPDB_CREATE, "");

			if ((rtn = CreateStppdbFileDatabaseConnection(NULL, &errId, &errMsgLen, controllerId, &connectionId, stppdbFilePath)) == SUCCESS)
				rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, connectionId);

			free(stppdbFilePath);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int CreateProjectSnapshotDatabaseConnection(ScapaAPIClient *client, int* errId, int* errMsgLen, int controllerId, int* connectionId, char* projectName, char* snapshotId)
{
	int sts = FAILURE;
	char* url = (char*)malloc(strlen(projectName) + strlen(snapshotId) + 24);

	sprintf(url, "stpp:snp:\"%s\":\"%s\"\0", projectName, snapshotId);

	sts = CreateDatabaseConnection(client, errId, errMsgLen, CONTROLLER, controllerId, DATABASE_CONNECTION__SC_SNP_CREATE, connectionId, "com.scapatech.ProjectSnapshotDriver", url);

	free(url);

	return sts;
}
int JCreateProjectSnapshotDatabaseConnection(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int controllerId = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, controllerId, DATABASE_CONNECTION__SC_SNP_CREATE, "");

	if ((rtn = GetControllerID(&errId, &errMsgLen, myMethodDesc, env, caller, &controllerId)) == SUCCESS)
	{
		char* projectName = NULL;

		if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getProjectName", &projectName)) == SUCCESS)
		{
			char* snapshotId = NULL;

			if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getSnapshotId", &snapshotId)) == SUCCESS)
			{
				int connectionId = 0;

				freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, controllerId, DATABASE_CONNECTION__SC_SNP_CREATE, "");

				if ((rtn = CreateProjectSnapshotDatabaseConnection(NULL, &errId, &errMsgLen, controllerId, &connectionId, projectName, snapshotId)) == SUCCESS)
					rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, connectionId);

				free(snapshotId);
			}

			free(projectName);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int CreateProjectTestDatabaseConnection(ScapaAPIClient *client, int* errId, int* errMsgLen, int controllerId, int* connectionId, char* projectName, char* testId)
{
	int sts = FAILURE;
	char* url = (char*)malloc(strlen(projectName) + strlen(testId) + 24);

	sprintf(url, "stpp:tdb:\"%s\":\"%s\"\0", projectName, testId);

	sts = CreateDatabaseConnection(client, errId, errMsgLen, CONTROLLER, controllerId, DATABASE_CONNECTION__SC_TDB_CREATE, connectionId, "com.scapatech.ProjectTestDriver", url);

	free(url);

	return sts;
}
int JCreateProjectTestDatabaseConnection(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int controllerId = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, controllerId, DATABASE_CONNECTION__SC_SNP_CREATE, "");

	if ((rtn = GetControllerID(&errId, &errMsgLen, myMethodDesc, env, caller, &controllerId)) == SUCCESS)
	{
		char* projectName = NULL;

		if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getProjectName", &projectName)) == SUCCESS)
		{
			char* testId = NULL;

			if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getTestId", &testId)) == SUCCESS)
			{
				int connectionId = 0;

				freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, controllerId, DATABASE_CONNECTION__SC_SNP_CREATE, "");

				if ((rtn = CreateProjectTestDatabaseConnection(NULL, &errId, &errMsgLen, controllerId, &connectionId, projectName, testId)) == SUCCESS)
					rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, connectionId);

				free(testId);
			}

			free(projectName);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int CreateProjectResultsDatabaseConnection(ScapaAPIClient *client, int* errId, int* errMsgLen, int controllerId, int* connectionId, char* projectName, char* resultsDbId)
{
	int sts = FAILURE;
	char* url = (char*)malloc(strlen(projectName) + strlen(resultsDbId) + 24);

	sprintf(url, "stpp:rdb:\"%s\":\"%s\"\0", projectName, resultsDbId);

	sts = CreateDatabaseConnection(client, errId, errMsgLen, CONTROLLER, controllerId, DATABASE_CONNECTION__SC_RDB_CREATE, connectionId, "com.scapatech.ProjectResultsDbDriver", url);

	free(url);

	return sts;
}
int JCreateProjectResultsDatabaseConnection(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int controllerId = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, controllerId, DATABASE_CONNECTION__SC_RDB_CREATE, "");

	if ((rtn = GetControllerID(&errId, &errMsgLen, myMethodDesc, env, caller, &controllerId)) == SUCCESS)
	{
		char* projectName = NULL;

		if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getProjectName", &projectName)) == SUCCESS)
		{
			char* resultsDbId = NULL;

			if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getResultsDbId", &resultsDbId)) == SUCCESS)
			{
				int connectionId = 0;

				freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, controllerId, DATABASE_CONNECTION__SC_SNP_CREATE, "");

				if ((rtn = CreateProjectResultsDatabaseConnection(NULL, &errId, &errMsgLen, controllerId, &connectionId, projectName, resultsDbId)) == SUCCESS)
					rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, connectionId);

				free(resultsDbId);
			}

			free(projectName);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int CreateProjectDatabaseConnection(ScapaAPIClient *client, int* errId, int* errMsgLen, int controllerId, int* connectionId, char* projectName)
{
	int sts = FAILURE;
	char* url = (char*)malloc(strlen(projectName) + 32);

	sprintf(url, "stpp:prj:\"%s\"\0", projectName);

	sts = CreateDatabaseConnection(client, errId, errMsgLen, CONTROLLER, controllerId, DATABASE_CONNECTION__SC_PRJ_CREATE, connectionId, "com.scapatech.ProjectDriver", url);

	free(url);

	return sts;
}
int JCreateProjectDatabaseConnection(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int controllerId = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, controllerId, DATABASE_CONNECTION__SC_PRJ_CREATE, "");

	if ((rtn = GetControllerID(&errId, &errMsgLen, myMethodDesc, env, caller, &controllerId)) == SUCCESS)
	{
		char* projectName = NULL;

		freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, controllerId, DATABASE_CONNECTION__SC_PRJ_CREATE, "");

		if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getProjectName", &projectName)) == SUCCESS)
		{
			int connectionId = 0;

			if ((rtn = CreateProjectDatabaseConnection(NULL, &errId, &errMsgLen, controllerId, &connectionId, projectName)) == SUCCESS)
				rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, connectionId);

			free(projectName);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int DestroyDatabaseConnection(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int connectionId)
{
	int rtn = FAILURE;
	int index;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_CONNECTION, connectionId, DATABASE_CONNECTION__DESTROY, "");

	EnterCriticalSection(&databaseConnectionMngmntSerialiser);

	if ((rtn = GetDatabaseConnectionIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, connectionId, &index)) == SUCCESS)
	{
		if (databaseConnections[index].driver)
		{
			free(databaseConnections[index].driver);
			databaseConnections[index].driver = NULL;
		}

		if (databaseConnections[index].url)
		{
			free(databaseConnections[index].url);
			databaseConnections[index].url = NULL;
		}

		clearDatabaseConnectionSlot(index);

		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "Destroyed %s '%s%d' at %ss[%d]", DATABASE_CONNECTION_DESC, DATABASE_CONNECTION_PREFIX, connectionId, DATABASE_CONNECTION_DESC, index);

		rtn = SUCCESS;
	}

	LeaveCriticalSection(&databaseConnectionMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JDestroyDatabaseConnection(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int connectionId = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, DATABASE_CONNECTION, connectionId, DATABASE_CONNECTION__DESTROY, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &connectionId)) == SUCCESS)
	{
		freeMethod = constructMethodDesc(&myMethodDesc, NULL, DATABASE_CONNECTION, connectionId, DATABASE_CONNECTION__DESTROY, "");

		rtn = DestroyDatabaseConnection(NULL, &errId, &errMsgLen, myMethodDesc, connectionId);
		rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, 0);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int UpdateDatabase(ScapaAPIClient* client, int* errId, int* errMsgLen, char*methodDesc, int connectionId, char* sql)
{
	int rtn = FAILURE;
	int index;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_CONNECTION, connectionId, DATABASE_CONNECTION__UPDATE, "");

	EnterCriticalSection(&databaseConnectionMngmntSerialiser);

	if ((rtn = GetDatabaseConnectionIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, connectionId, &index)) == SUCCESS)
	{
		DatabaseConnection* db = &databaseConnections[index];

		switch (db->type)
		{
		case DATABASE_CONNECTION__STC_CREATE:
			rtn = VoidTransaction(client, errId, errMsgLen, myMethodDesc, db->objectType, db->objectId, STC_STPPDB__UPDATE, "Z", SQL_STATEMENT_DESC, sql);
			break;
		case DATABASE_CONNECTION__SC_STPPDB_CREATE:
		case DATABASE_CONNECTION__SC_SNP_CREATE:
		case DATABASE_CONNECTION__SC_TDB_CREATE:
		case DATABASE_CONNECTION__SC_RDB_CREATE:
		{
			char* prj = NULL;
			char* snp = NULL;
			if ((rtn = GetProjectNameAndSnapshotIdFromDatabaseConnection(client, errId, errMsgLen, myMethodDesc, db, &prj, &snp)) == SUCCESS)
				rtn = VoidTransaction(client, errId, errMsgLen, myMethodDesc, db->objectType, db->objectId, SNP_UPDATE, "ZZZ", PROJECT_NAME_DESC, prj, SNAPSHOT_ID_DESC, snp, SQL_STATEMENT_DESC, sql);
			free(prj);
			free(snp);
		}
		break;
		case DATABASE_CONNECTION__SC_PRJ_CREATE:
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - %s-Driver:[%s] not yet supported", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->driver);
			break;
		default:
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - Unknown %s-Type:[%d]", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->type);
			break;
		}

		if (rtn == SUCCESS)
			logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "%s '%s%d' update succeeded", DATABASE_CONNECTION_DESC, DATABASE_CONNECTION_PREFIX, connectionId);
	}

	LeaveCriticalSection(&databaseConnectionMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JUpdateDatabase(JNIEnv* env, jobject caller, jstring jSql)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int connectionId = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, DATABASE_CONNECTION, connectionId, DATABASE_CONNECTION__UPDATE, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &connectionId)) == SUCCESS)
	{
		char* sql = NULL;

		freeMethod = constructMethodDesc(&myMethodDesc, NULL, DATABASE_CONNECTION, connectionId, DATABASE_CONNECTION__UPDATE, "");

		if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jSql, &sql)) == SUCCESS)
		{
			rtn = UpdateDatabase(NULL, &errId, &errMsgLen, myMethodDesc, connectionId, sql);

			free(sql);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

