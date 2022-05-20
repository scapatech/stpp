#include "scapaapi.hpp"

int GetDatabaseQueryIndexById(ScapaAPIClient *client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index)
{
	int rtn = FAILURE;

	*index = 0;

	if (id > 0)
	{
		while (*index < databaseQueriesCount && databaseQueries[*index].id != id)
			(*index)++;

		if (*index < databaseQueriesCount)
		{
			rtn = SUCCESS;

			if (log)
				logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Found %s%d at %ss[%d]", DATABASE_QUERY_RESULT_PREFIX, id, DATABASE_QUERY_RESULT_DESC, *index);
		}
		else
			rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %s%d not found in %ss[]", FAILURE_DESC, DATABASE_QUERY_RESULT_PREFIX, id, DATABASE_QUERY_RESULT_DESC) : FAILURE;
	}
	else
		rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %d is not a valid %s id", FAILURE_DESC, id, DATABASE_QUERY_RESULT_DESC) : FAILURE;

	return rtn;
}

void clearDatabaseQuery(DatabaseQueryResult* query)
{
	query->id = 0;
	query->realQueryId = 0;
	query->databaseConnectionId = 0;
}

int NewDatabaseQuery(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int databaseConnectionId, int* index)
{
	int rtn = FAILURE;
	int id, tmp;
	DatabaseQueryResult* query = NULL;

	*index = 0;

	while (*index < databaseQueriesCount && databaseQueries[*index].id > 0)
		(*index)++;

	if (*index == databaseQueriesCount)
		databaseQueries = (DatabaseQueryResult*)realloc(databaseQueries, sizeof(DatabaseQueryResult) * (++databaseQueriesCount));

	query = &databaseQueries[*index];

	id = logger->NewID();
	while (GetDatabaseQueryIndexById(client, FALSE, errId, errMsgLen, methodDesc, id, &tmp) == SUCCESS)
		id = logger->NewID();

	clearDatabaseQuery(query);

	query->id = id;
	query->databaseConnectionId = databaseConnectionId;

	logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, methodDesc, "Created new %s '%s%d' at %ss[%d]", DATABASE_QUERY_RESULT_DESC, DATABASE_QUERY_RESULT_PREFIX, id, DATABASE_QUERY_RESULT_DESC, *index);

	return SUCCESS;
}

int CreateDatabaseQueryResult(ScapaAPIClient *client, int* errId, int* errMsgLen, char *methodDesc, int databaseConnectionId, int* queryId, char* sql, BOOL readOnly)
{
	int rtn = FAILURE;
	int index = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_CONNECTION, databaseConnectionId, DATABASE_QUERY_RESULT__CREATE, "Update:[%s]", readOnly?"false":"true");

	EnterCriticalSection(&databaseQueryMngmntSerialiser);

	if ((rtn = GetDatabaseConnectionIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, databaseConnectionId, &index)) == SUCCESS)
	{
		DatabaseConnection db = databaseConnections[index];
		
		if ((rtn = NewDatabaseQuery(client, errId, errMsgLen, myMethodDesc, databaseConnectionId, &index)) == SUCCESS) // Create the ScapaAPI management object
		{
			DatabaseQueryResult* query = &databaseQueries[index];
			int urlLen = strlen(db.url);

			rtn = FAILURE;

			switch (db.type)
			{

			case DATABASE_CONNECTION__STC_CREATE:
				// Note: a TestController's database connection is inherently updateable (writeable).
				rtn = IntTransaction(client, errId, errMsgLen, myMethodDesc, db.objectType, db.objectId, STC_QUERY__CREATE, "RemoteQueryId", (unsigned int*)&query->realQueryId, "Z", SQL_STATEMENT_DESC, sql);
			break;
			
			case DATABASE_CONNECTION__SC_STPPDB_CREATE:
			case DATABASE_CONNECTION__SC_SNP_CREATE:
			case DATABASE_CONNECTION__SC_TDB_CREATE:
			case DATABASE_CONNECTION__SC_RDB_CREATE:
			{
				char* prj = NULL;
				char* snp = NULL;

				if ((rtn = GetProjectNameAndSnapshotIdFromDatabaseConnection(client, errId, errMsgLen, myMethodDesc, &db, &prj, &snp)) == SUCCESS)
					rtn = IntTransaction(client, errId, errMsgLen, myMethodDesc, db.objectType, db.objectId, readOnly ? SNP_QUERY__CREATE : SNP_QUERY__CREATE_UPDATING, "RemoteQueryId", (unsigned int*)&query->realQueryId, "ZZZ", PROJECT_NAME_DESC, prj, SNAPSHOT_ID_DESC, snp, SQL_STATEMENT_DESC, sql);

				free(prj);
				free(snp);
			}
			break;

			case DATABASE_CONNECTION__SC_PRJ_CREATE:
			{
				char* prj = NULL;
				char* snp = NULL;

				if ((rtn = GetProjectNameAndSnapshotIdFromDatabaseConnection(client, errId, errMsgLen, myMethodDesc, &db, &prj, &snp)) == SUCCESS)
					rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - %s-Driver:[%s] not yet supported", FAILURE_DESC, DATABASE_CONNECTION_DESC, db.driver);
					
				free(prj);
				free(snp);
			}
			break;
			
			default:
				rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - Unknown %s-Type:[%d]", FAILURE_DESC, DATABASE_CONNECTION_DESC, db.type);
				break;
			}

			if (rtn == SUCCESS)
				*queryId = query->id;
			else
				clearDatabaseQuery(query);
		}
	}

	LeaveCriticalSection(&databaseQueryMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JCreateDatabaseQueryResult(JNIEnv* env, jobject caller, char *methodDesc)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int connectionId = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_CONNECTION, connectionId, DATABASE_QUERY_RESULT__CREATE, "");

	if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getConnectionID", &connectionId)) == SUCCESS)
	{
		char* sql = NULL;

		if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getQuery", &sql)) == SUCCESS)
		{
			int update = 0;

			if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "isUpdate", &update)) == SUCCESS)
			{
				int queryId = 0;

				freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_CONNECTION, connectionId, DATABASE_QUERY_RESULT__CREATE, "Update:[%s]", update==0 ? "false" : "true");

				if ((rtn = CreateDatabaseQueryResult(NULL, &errId, &errMsgLen, myMethodDesc, connectionId, &queryId, sql, update==0)) == SUCCESS)
					rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, queryId);
			}
		}
		free(sql);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);		// Throw a ScapaAPIException (if rtn is non-zero)

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int DestroyDatabaseQueryResult(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId)
{
	int rtn = FAILURE;
	int index;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryId, DATABASE_QUERY_RESULT__DESTROY, "");

	EnterCriticalSection(&databaseQueryMngmntSerialiser);

	if ((rtn = GetDatabaseQueryIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, queryId, &index)) == SUCCESS)
	{
		DatabaseQueryResult* query = &databaseQueries[index];

		if (query->databaseConnectionId != 0)
		{
			if ((rtn = GetDatabaseConnectionIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, query->databaseConnectionId, &index)) == SUCCESS)
			{
				DatabaseConnection db = databaseConnections[index];

				switch (db.type)
				{
				case DATABASE_CONNECTION__STC_CREATE:
					rtn = VoidTransaction(client, errId, errMsgLen, myMethodDesc, DATABASE_QUERY, query->id, STC_QUERY__DESTROY, "");
					break;
				case DATABASE_CONNECTION__SC_STPPDB_CREATE:
				case DATABASE_CONNECTION__SC_SNP_CREATE:
				case DATABASE_CONNECTION__SC_TDB_CREATE:
				case DATABASE_CONNECTION__SC_RDB_CREATE:
					rtn = VoidTransaction(client, errId, errMsgLen, myMethodDesc, DATABASE_QUERY, query->id, SNP_QUERY__DESTROY, "");
					break;
				case DATABASE_CONNECTION__SC_PRJ_CREATE:
					rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - %s-Driver:[%s] not yet supported", FAILURE_DESC, DATABASE_CONNECTION_DESC, db.driver);
					break;
				default:
					rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - Unknown %s-Type:[%d]", FAILURE_DESC, DATABASE_CONNECTION_DESC, db.type);
					break;
				}
			}
			else
				logger->Log(client, LOG_WARNING, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "No %s found for %s '%s%d'", DATABASE_CONNECTION_DESC, DATABASE_QUERY_RESULT_DESC, DATABASE_QUERY_RESULT_PREFIX, query->id);
		}
		
		clearDatabaseQuery(query);

		if (rtn == SUCCESS)
			logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "Destroyed %s '%s%d' at %ss[%d]", DATABASE_QUERY_RESULT_DESC, DATABASE_QUERY_RESULT_PREFIX, queryId, DATABASE_QUERY_RESULT_DESC, index);
	}

	LeaveCriticalSection(&databaseQueryMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JDestroyDatabaseQueryResult(JNIEnv* env, jobject caller, char *methodDesc)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int queryID = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryID, DATABASE_QUERY_RESULT__DESTROY, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryID)) == SUCCESS)
	{
		freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryID, DATABASE_QUERY_RESULT__DESTROY, "");

		if ((rtn = DestroyDatabaseQueryResult(NULL, &errId, &errMsgLen, myMethodDesc, queryID)) == SUCCESS)
			rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, 0);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int getDatabaseQueryAndConnection(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId, DatabaseQueryResult** query, DatabaseConnection** db)
{
	int rtn = FAILURE;
	int index = 0;

	if ((rtn = GetDatabaseQueryIndexById(client, TRUE, errId, errMsgLen, methodDesc, queryId, &index)) == SUCCESS)
	{
		*query = &databaseQueries[index];

		if ((*query)->databaseConnectionId != 0)
		{
			if ((rtn = GetDatabaseConnectionIndexById(client, TRUE, errId, errMsgLen, methodDesc, (*query)->databaseConnectionId, &index)) == SUCCESS)
				*db = &databaseConnections[index];
		}
		else
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - %s '%s%d' has no associated %s", FAILURE_DESC, DATABASE_QUERY_RESULT_DESC, DATABASE_QUERY_RESULT_PREFIX, queryId, DATABASE_CONNECTION_DESC);
	}

	return rtn;
}

int RefreshDatabaseQueryResult(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId)
{
	int rtn = FAILURE;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryId, DATABASE_QUERY_RESULT__REFRESH, "");

	DatabaseQueryResult* query = NULL;
	DatabaseConnection* db = NULL;

	if ((rtn = getDatabaseQueryAndConnection(client, errId, errMsgLen, myMethodDesc, queryId, &query, &db)) == SUCCESS)
	{
		switch (db->type)
		{
		case DATABASE_CONNECTION__STC_CREATE:
			rtn = VoidTransaction(client, errId, errMsgLen, myMethodDesc, DATABASE_QUERY, query->id, STC_QUERY__REFRESH, NULL);
			break;
		case DATABASE_CONNECTION__SC_STPPDB_CREATE:
		case DATABASE_CONNECTION__SC_SNP_CREATE:
		case DATABASE_CONNECTION__SC_TDB_CREATE:
		case DATABASE_CONNECTION__SC_RDB_CREATE:
			rtn = VoidTransaction(client, errId, errMsgLen, myMethodDesc, DATABASE_QUERY, query->id, SNP_QUERY__REFRESH, NULL);
			break;
		case DATABASE_CONNECTION__SC_PRJ_CREATE:
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - %s-Driver:[%s] not yet supported", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->driver);
			break;
		default:
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - Unknown %s-Type:[%d]", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->type);
			break;
		}
	}

	if (rtn == SUCCESS)
		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "%s '%s%d' - Refreshed", DATABASE_QUERY_RESULT_DESC, DATABASE_QUERY_RESULT_PREFIX, queryId);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JRefreshDatabaseQueryResult(JNIEnv* env, jobject caller, char *methodDesc)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int queryID = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryID, DATABASE_QUERY_RESULT__REFRESH, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryID)) == SUCCESS)
	{
		freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryID, DATABASE_QUERY_RESULT__REFRESH, "");
		rtn = RefreshDatabaseQueryResult(NULL, &errId, &errMsgLen, myMethodDesc, queryID);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int GetDatabaseQueryResultRowCount(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId, unsigned int* rowCount)
{
	int rtn = FAILURE;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryId, DATABASE_QUERY_RESULT__GET_ROW_COUNT, "");

	DatabaseQueryResult* query = NULL;
	DatabaseConnection* db = NULL;

	if ((rtn = getDatabaseQueryAndConnection(client, errId, errMsgLen, myMethodDesc, queryId, &query, &db)) == SUCCESS)
	{
		switch (db->type)
		{
		case DATABASE_CONNECTION__STC_CREATE:
			rtn = IntTransaction(client, errId, errMsgLen, myMethodDesc, DATABASE_QUERY, query->id, STC_QUERY__GET_ROW_COUNT, ROW_COUNT_DESC, rowCount, NULL);
			break;
		case DATABASE_CONNECTION__SC_STPPDB_CREATE:
		case DATABASE_CONNECTION__SC_SNP_CREATE:
		case DATABASE_CONNECTION__SC_TDB_CREATE:
		case DATABASE_CONNECTION__SC_RDB_CREATE:
			rtn = IntTransaction(client, errId, errMsgLen, myMethodDesc, DATABASE_QUERY, query->id, SNP_QUERY__GET_ROW_COUNT, ROW_COUNT_DESC, rowCount, NULL);
			break;
		case DATABASE_CONNECTION__SC_PRJ_CREATE:
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - %s-Driver:[%s] not yet supported", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->driver);
			break;
		default:
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - Unknown %s-Type:[%d]", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->type);
			break;
		}
	}

	if (rtn == SUCCESS)
		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "%s '%s%d' - Row-Count:[%d]", DATABASE_QUERY_RESULT_DESC, DATABASE_QUERY_RESULT_PREFIX, queryId, *rowCount);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

jint JGetDatabaseQueryResultRowCount(JNIEnv* env, jobject caller, char *methodDesc)
{
	int rtn = FAILURE;
	unsigned int rowCount = 0;
	int errId = 0;
	int errMsgLen = 0;
	int queryID = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryID, DATABASE_QUERY_RESULT__GET_ROW_COUNT, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryID)) == SUCCESS)
	{
		freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryID, DATABASE_QUERY_RESULT__GET_ROW_COUNT, "");
		rtn = GetDatabaseQueryResultRowCount(NULL, &errId, &errMsgLen, myMethodDesc, queryID, &rowCount);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return (jint)rowCount;
}

int GetDatabaseQueryResultColumnCount(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId, unsigned int* colCount)
{
	int rtn = FAILURE;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryId, DATABASE_QUERY_RESULT__GET_COLUMN_COUNT, "");

	DatabaseQueryResult* query = NULL;
	DatabaseConnection* db = NULL;

	if ((rtn = getDatabaseQueryAndConnection(client, errId, errMsgLen, myMethodDesc, queryId, &query, &db)) == SUCCESS)
	{
		switch (db->type)
		{
		case DATABASE_CONNECTION__STC_CREATE:
			rtn = IntTransaction(client, errId, errMsgLen, myMethodDesc, DATABASE_QUERY, query->id, STC_QUERY__GET_COL_COUNT, COL_COUNT_DESC, colCount, NULL);
			break;
		case DATABASE_CONNECTION__SC_STPPDB_CREATE:
		case DATABASE_CONNECTION__SC_SNP_CREATE:
		case DATABASE_CONNECTION__SC_TDB_CREATE:
		case DATABASE_CONNECTION__SC_RDB_CREATE:
			rtn = IntTransaction(client, errId, errMsgLen, myMethodDesc, DATABASE_QUERY, query->id, SNP_QUERY__GET_COLUMN_COUNT, COL_COUNT_DESC, colCount, NULL);
			break;
		case DATABASE_CONNECTION__SC_PRJ_CREATE:
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - %s-Driver:[%s] not yet supported", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->driver);
			break;
		default:
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - Unknown %s-Type:[%d]", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->type);
			break;
		}
	}

	if (rtn == SUCCESS)
		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "%s '%s%d' - Column-Count:[%d]", DATABASE_QUERY_RESULT_DESC, DATABASE_QUERY_RESULT_PREFIX, queryId, *colCount);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

jint JGetDatabaseQueryResultColumnCount(JNIEnv* env, jobject caller, char *methodDesc)
{
	int rtn = FAILURE;
	unsigned int colCount = 0;
	int errId = 0;
	int errMsgLen = 0;
	int queryID = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryID, DATABASE_QUERY_RESULT__GET_COLUMN_COUNT, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryID)) == SUCCESS)
	{
		freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryID, DATABASE_QUERY_RESULT__GET_COLUMN_COUNT, "");
		rtn = GetDatabaseQueryResultColumnCount(NULL, &errId, &errMsgLen, myMethodDesc, queryID, &colCount);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return (jint)colCount;
}

int	GetDatabaseQueryResultColumnName(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId, int columnIndex, char* columnName, unsigned int* capacity)
{
	int rtn = FAILURE;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryId, DATABASE_QUERY_RESULT__GET_COLUMN_NAME, "");

	DatabaseQueryResult* query = NULL;
	DatabaseConnection* db = NULL;

	if ((rtn = getDatabaseQueryAndConnection(client, errId, errMsgLen, myMethodDesc, queryId, &query, &db)) == SUCCESS)
	{
		switch (db->type)
		{
		case DATABASE_CONNECTION__STC_CREATE:
			rtn = StringTransaction(client, errId, errMsgLen, myMethodDesc, DATABASE_QUERY, queryId, STC_QUERY__GET_COL_NAME, COL_NAME_DESC, columnName, capacity, "I", COL_DESC, columnIndex);
			break;
		case DATABASE_CONNECTION__SC_STPPDB_CREATE:
		case DATABASE_CONNECTION__SC_SNP_CREATE:
		case DATABASE_CONNECTION__SC_TDB_CREATE:
		case DATABASE_CONNECTION__SC_RDB_CREATE:
			rtn = StringTransaction(client, errId, errMsgLen, myMethodDesc, DATABASE_QUERY, queryId, SNP_QUERY__GET_COLUMN_NAME, COL_NAME_DESC, columnName, capacity, "I", COL_DESC, columnIndex);
			break;
		case DATABASE_CONNECTION__SC_PRJ_CREATE:
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - %s-Driver:[%s] not yet supported", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->driver);
			break;
		default:
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - Unknown %s-Type:[%d]", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->type);
			break;
		}
	}

	if (rtn == SUCCESS)
		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "%s '%s%d' - Column-Name:[%s]", DATABASE_QUERY_RESULT_DESC, DATABASE_QUERY_RESULT_PREFIX, queryId, columnName);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

jstring JGetDatabaseQueryResultColumnName(JNIEnv* env, jobject caller, char *methodDesc, int columnIndex)
{
	int rtn = FAILURE;
	jstring jColumnName = NULL;
	int errId = 0;
	int errMsgLen = 0;
	int queryID = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryID, DATABASE_QUERY_RESULT__GET_COLUMN_NAME, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryID)) == SUCCESS)
	{
		unsigned int capacity = 128;
		char* columnName = (char*)malloc(capacity);
		
		freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryID, DATABASE_QUERY_RESULT__GET_COLUMN_NAME, "");
		
		if ((rtn = GetDatabaseQueryResultColumnName(NULL, &errId, &errMsgLen, myMethodDesc, queryID, columnIndex, columnName, &capacity)) == ERRTYPE_CAPACITY)
		{
			columnName = (char*)realloc(columnName, capacity);

			rtn = GetDatabaseQueryResultColumnName(NULL, &errId, &errMsgLen, myMethodDesc, queryID, columnIndex, columnName, &capacity);
		}

		if (rtn == SUCCESS)
			rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, columnName, &jColumnName);

		free(columnName);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jColumnName;
}


int	GetDatabaseQueryResultCellValue(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId, int rowIndex, int columnIndex, char* cellValue, unsigned int* capacity)
{
	int rtn = FAILURE;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryId, DATABASE_QUERY_RESULT__GET_CELL_VALUE, "");

	DatabaseQueryResult* query = NULL;
	DatabaseConnection* db = NULL;

	if ((rtn = getDatabaseQueryAndConnection(client, errId, errMsgLen, myMethodDesc, queryId, &query, &db)) == SUCCESS)
	{
		switch (db->type)
		{
		case DATABASE_CONNECTION__STC_CREATE:
			rtn = StringTransaction(client, errId, errMsgLen, myMethodDesc, DATABASE_QUERY, queryId, STC_QUERY__GET_CELL_AS_STRING, COL_NAME_DESC, cellValue, capacity, "II", ROW_DESC, rowIndex, COL_DESC, columnIndex);
			break;
		case DATABASE_CONNECTION__SC_STPPDB_CREATE:
		case DATABASE_CONNECTION__SC_SNP_CREATE:
		case DATABASE_CONNECTION__SC_TDB_CREATE:
		case DATABASE_CONNECTION__SC_RDB_CREATE:
			rtn = StringTransaction(client, errId, errMsgLen, myMethodDesc, DATABASE_QUERY, queryId, SNP_QUERY__GET_CELL_AS_STRING, COL_NAME_DESC, cellValue, capacity, "II", ROW_DESC, rowIndex, COL_DESC, columnIndex);
			break;
		case DATABASE_CONNECTION__SC_PRJ_CREATE:
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - %s-Driver:[%s] not yet supported", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->driver);
			break;
		default:
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - Unknown %s-Type:[%d]", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->type);
			break;
		}
	}

	if (rtn == SUCCESS)
		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "%s '%s%d' - Cell(%d,%d)-Value:[%s]", DATABASE_QUERY_RESULT_DESC, DATABASE_QUERY_RESULT_PREFIX, queryId, rowIndex, columnIndex, cellValue);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

jstring JGetDatabaseQueryResultCellValue(JNIEnv* env, jobject caller, char *methodDesc, int rowIndex, int columnIndex)
{
	int rtn = FAILURE;
	jstring jCellValue = NULL;
	int errId = 0;
	int errMsgLen = 0;
	int queryID = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryID, DATABASE_QUERY_RESULT__GET_CELL_VALUE, "Col%d,Row%d", columnIndex, rowIndex);

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryID)) == SUCCESS)
	{
		unsigned int capacity = 128;
		char* cellValue = (char*)malloc(capacity);

		freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryID, DATABASE_QUERY_RESULT__GET_CELL_VALUE, "Col%d,Row%d", columnIndex, rowIndex);

		if ((rtn = GetDatabaseQueryResultCellValue(NULL, &errId, &errMsgLen, myMethodDesc, queryID, rowIndex, columnIndex, cellValue, &capacity)) == ERRTYPE_CAPACITY)
		{
			cellValue = (char*)realloc(cellValue, capacity);

			rtn = GetDatabaseQueryResultCellValue(NULL, &errId, &errMsgLen, myMethodDesc, queryID, rowIndex, columnIndex, cellValue, &capacity);
		}

		if (rtn == SUCCESS)
			rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, cellValue, &jCellValue);

		free(cellValue);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jCellValue;
}

int	GetDatabaseQueryResultCellValueWithDefault(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId, int rowIndex, int columnIndex, int tolerateIndexOutOfBounds, char* defaultValue, char* cellValue, unsigned int* capacity)
{
	int rtn = FAILURE;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryId, DATABASE_QUERY_RESULT__GET_CELL_VALUE_WITH_DEFAULT, "");

	DatabaseQueryResult* query = NULL;
	DatabaseConnection* db = NULL;

	if ((rtn = getDatabaseQueryAndConnection(client, errId, errMsgLen, myMethodDesc, queryId, &query, &db)) == SUCCESS)
	{
		switch (db->type)
		{
		case DATABASE_CONNECTION__STC_CREATE:
			rtn = StringTransaction(client, errId, errMsgLen, myMethodDesc, DATABASE_QUERY, queryId, STC_QUERY__GET_CELL_AS_STRING_WITH_DEFAULT, STRING_VALUE_DESC, cellValue, capacity, "IIIZ", ROW_DESC, rowIndex, COL_DESC, columnIndex, TOLERATE_INDEX_OUT_OF_BOUNDS_DESC, tolerateIndexOutOfBounds, DEFAULT_CELL_VALUE_DESC, defaultValue);
			break;
		case DATABASE_CONNECTION__SC_STPPDB_CREATE:
		case DATABASE_CONNECTION__SC_SNP_CREATE:
		case DATABASE_CONNECTION__SC_TDB_CREATE:
		case DATABASE_CONNECTION__SC_RDB_CREATE:
			rtn = StringTransaction(client, errId, errMsgLen, myMethodDesc, DATABASE_QUERY, queryId, SNP_QUERY__GET_CELL_AS_STRING_WITH_DEFAULT, STRING_VALUE_DESC, cellValue, capacity, "IIIZ", ROW_DESC, rowIndex, COL_DESC, columnIndex, TOLERATE_INDEX_OUT_OF_BOUNDS_DESC, tolerateIndexOutOfBounds, DEFAULT_CELL_VALUE_DESC, defaultValue);
			break;
		case DATABASE_CONNECTION__SC_PRJ_CREATE:
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - %s-Driver:[%s] not yet supported", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->driver);
			break;
		default:
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - Unknown %s-Type:[%d]", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->type);
			break;
		}
	}

	if (rtn == SUCCESS)
		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "%s '%s%d' - Cell(%d,%d)-Value:[%s]", DATABASE_QUERY_RESULT_DESC, DATABASE_QUERY_RESULT_PREFIX, queryId, rowIndex, columnIndex, cellValue);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

jstring JGetDatabaseQueryResultCellValueWithDefault(JNIEnv* env, jobject caller, char *methodDesc, int rowIndex, int columnIndex, int indexOutOfBoundsTolerance, jstring jDefaultValue)
{
	int rtn = FAILURE;
	jstring jCellValue = NULL;
	int errId = 0;
	int errMsgLen = 0;
	int queryID = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryID, DATABASE_QUERY_RESULT__GET_CELL_VALUE_WITH_DEFAULT, "Col%d,Row%d", columnIndex, rowIndex);

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryID)) == SUCCESS)
	{
		char* defaultValue = NULL;

		if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jDefaultValue, &defaultValue)) == SUCCESS)
		{
			unsigned int capacity = 128;
			char* cellValue = (char*)malloc(capacity);

			freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryID, DATABASE_QUERY_RESULT__GET_CELL_VALUE_WITH_DEFAULT, "Col%d,Row%d", columnIndex, rowIndex);

			if ((rtn = GetDatabaseQueryResultCellValueWithDefault(NULL, &errId, &errMsgLen, myMethodDesc, queryID, rowIndex, columnIndex, indexOutOfBoundsTolerance, defaultValue, cellValue, &capacity)) == ERRTYPE_CAPACITY)
			{
				cellValue = (char*)realloc(cellValue, capacity);

				rtn = GetDatabaseQueryResultCellValueWithDefault(NULL, &errId, &errMsgLen, myMethodDesc, queryID, rowIndex, columnIndex, indexOutOfBoundsTolerance, defaultValue, cellValue, &capacity);
			}

			if (rtn == SUCCESS)
				rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, cellValue, &jCellValue);

			free(cellValue);
			free(defaultValue);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jCellValue;
}

int	GetDatabaseQueryResultFormatted(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId, char* format, char* resultSet, unsigned int* capacity)
{
	int rtn = FAILURE;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryId, DATABASE_QUERY_RESULT__GET_FORMATTED, "");

	DatabaseQueryResult* query = NULL;
	DatabaseConnection* db = NULL;

	if ((rtn = getDatabaseQueryAndConnection(client, errId, errMsgLen, myMethodDesc, queryId, &query, &db)) == SUCCESS)
	{
		switch (db->type)
		{
		case DATABASE_CONNECTION__STC_CREATE:
			rtn = StringTransaction(client, errId, errMsgLen, myMethodDesc, DATABASE_QUERY, queryId, STC_QUERY__GET_FORMATTED_RESULTSET, FORMATTED_QUERY_RESULTSET_DESC, resultSet, capacity, "Z", FORMAT_DESC, format);
			break;
		case DATABASE_CONNECTION__SC_STPPDB_CREATE:
		case DATABASE_CONNECTION__SC_SNP_CREATE:
		case DATABASE_CONNECTION__SC_TDB_CREATE:
		case DATABASE_CONNECTION__SC_RDB_CREATE:
			rtn = StringTransaction(client, errId, errMsgLen, myMethodDesc, DATABASE_QUERY, queryId, SNP_QUERY__GET_FORMATTED_RESULTSET, FORMATTED_QUERY_RESULTSET_DESC, resultSet, capacity, "Z", FORMAT_DESC, format);
			break;
		case DATABASE_CONNECTION__SC_PRJ_CREATE:
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - %s-Driver:[%s] not yet supported", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->driver);
			break;
		default:
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - Unknown %s-Type:[%d]", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->type);
			break;
		}
	}

	if (rtn == SUCCESS)
		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "%s '%s%d' - Format:[%s] - Succeeded (size %d).", DATABASE_QUERY_RESULT_DESC, DATABASE_QUERY_RESULT_PREFIX, queryId, format, strlen(resultSet));

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

jstring JGetDatabaseQueryResultFormatted(JNIEnv* env, jobject caller, char *methodDesc, jstring jFormat)
{
	int rtn = FAILURE;
	jstring jResultSet = NULL;
	int errId = 0;
	int errMsgLen = 0;
	int queryID = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryID, DATABASE_QUERY_RESULT__GET_FORMATTED, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryID)) == SUCCESS)
	{
		char* format = NULL;

		freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryID, DATABASE_QUERY_RESULT__GET_FORMATTED, "");

		if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jFormat, &format)) == SUCCESS)
		{
			unsigned int size = 0;

			if ((rtn = GetDatabaseQueryResultFormattedSize(NULL, &errId, &errMsgLen, myMethodDesc, queryID, format, &size)) == SUCCESS)
			{
				unsigned int capacity = size + 1;
				char* resultSet = (char*)malloc(capacity);

				if ((rtn = GetDatabaseQueryResultFormatted(NULL, &errId, &errMsgLen, myMethodDesc, queryID, format, resultSet, &capacity)) == SUCCESS)
					rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, resultSet, &jResultSet);

				free(resultSet);
			}
			free(format);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jResultSet;
}


int	GetDatabaseQueryResultFormattedSize(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId, char* format, unsigned int* resultSetSize)
{
	int rtn = FAILURE;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryId, DATABASE_QUERY_RESULT__GET_FORMATTED_SIZE, "");

	DatabaseQueryResult* query = NULL;
	DatabaseConnection* db = NULL;

	if ((rtn = getDatabaseQueryAndConnection(client, errId, errMsgLen, myMethodDesc, queryId, &query, &db)) == SUCCESS)
	{
		switch (db->type)
		{
		case DATABASE_CONNECTION__STC_CREATE:
			rtn = IntTransaction(client, errId, errMsgLen, myMethodDesc, DATABASE_QUERY, queryId, STC_QUERY__GET_FORMATTED_RESULTSET_SIZE, FORMATTED_QUERY_RESULTSET_DESC, resultSetSize, "Z", FORMAT_DESC, format);
			break;
		case DATABASE_CONNECTION__SC_STPPDB_CREATE:
		case DATABASE_CONNECTION__SC_SNP_CREATE:
		case DATABASE_CONNECTION__SC_TDB_CREATE:
		case DATABASE_CONNECTION__SC_RDB_CREATE:
			rtn = IntTransaction(client, errId, errMsgLen, myMethodDesc, DATABASE_QUERY, queryId, SNP_QUERY__GET_FORMATTED_RESULTSET_SIZE, FORMATTED_QUERY_RESULTSET_DESC, resultSetSize, "Z", FORMAT_DESC, format);
			break;
		case DATABASE_CONNECTION__SC_PRJ_CREATE:
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - %s-Driver:[%s] not yet supported", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->driver);
			break;
		default:
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - Unknown %s-Type:[%d]", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->type);
			break;
		}
	}

	if (rtn == SUCCESS)
		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "%s '%s%d' - Format:[%s] - ResultSetSize:[%d]", DATABASE_QUERY_RESULT_DESC, DATABASE_QUERY_RESULT_PREFIX, queryId, format, *resultSetSize);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

jint JGetDatabaseQueryResultFormattedSize(JNIEnv* env, jobject caller, char *methodDesc, jstring jFormat)
{
	int rtn = FAILURE;
	unsigned int resultSetSize = 0;
	int errId = 0;
	int errMsgLen = 0;
	int queryID = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryID, DATABASE_QUERY_RESULT__GET_FORMATTED_SIZE, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryID)) == SUCCESS)
	{
		char* format = NULL;

		freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryID, DATABASE_QUERY_RESULT__GET_FORMATTED_SIZE, "");

		if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jFormat, &format)) == SUCCESS)
		{
			rtn = GetDatabaseQueryResultFormattedSize(NULL, &errId, &errMsgLen, myMethodDesc, queryID, format, &resultSetSize);

			free(format);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return (jint)resultSetSize;
}

int GetDatabaseQueryResultUpdateCount(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId, unsigned int* updateCount)
{
	int rtn = FAILURE;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryId, DATABASE_QUERY_RESULT__GET_UPDATE_COUNT, "");

	DatabaseQueryResult* query = NULL;
	DatabaseConnection* db = NULL;

	if ((rtn = getDatabaseQueryAndConnection(client, errId, errMsgLen, myMethodDesc, queryId, &query, &db)) == SUCCESS)
	{
		switch (db->type)
		{
		case DATABASE_CONNECTION__STC_CREATE:
			rtn = IntTransaction(client, errId, errMsgLen, myMethodDesc, DATABASE_QUERY, query->id, STC_QUERY__GET_UPDATE_COUNT, UPDATE_COUNT_DESC, updateCount, NULL);
			break;
		case DATABASE_CONNECTION__SC_STPPDB_CREATE:
		case DATABASE_CONNECTION__SC_SNP_CREATE:
		case DATABASE_CONNECTION__SC_TDB_CREATE:
		case DATABASE_CONNECTION__SC_RDB_CREATE:
			rtn = IntTransaction(client, errId, errMsgLen, myMethodDesc, DATABASE_QUERY, query->id, SNP_QUERY__GET_UPDATE_COUNT, UPDATE_COUNT_DESC, updateCount, NULL);
			break;
		case DATABASE_CONNECTION__SC_PRJ_CREATE:
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - %s-Driver:[%s] not yet supported", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->driver);
			break;
		default:
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "%s - Unknown %s-Type:[%d]", FAILURE_DESC, DATABASE_CONNECTION_DESC, db->type);
			break;
		}
	}

	if (rtn == SUCCESS)
		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "%s '%s%d' - Update-Count:[%d]", DATABASE_QUERY_RESULT_DESC, DATABASE_QUERY_RESULT_PREFIX, queryId, *updateCount);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

jint JGetDatabaseQueryResultUpdateCount(JNIEnv* env, jobject caller, char *methodDesc)
{
	int rtn = FAILURE;
	unsigned int updateCount = 0;
	int errId = 0;
	int errMsgLen = 0;
	int queryID = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryID, DATABASE_QUERY_RESULT__GET_UPDATE_COUNT, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryID)) == SUCCESS)
	{
		freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_QUERY, queryID, DATABASE_QUERY_RESULT__GET_UPDATE_COUNT, "");
		rtn = GetDatabaseQueryResultUpdateCount(NULL, &errId, &errMsgLen, myMethodDesc, queryID, &updateCount);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return (jint)updateCount;
}


int CreateStppdbSegmentedTimingsQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char*methodDesc, int connectionId, int* queryId, char* runGuid, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames)
{
	int rtn = FAILURE;
	int index;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_CONNECTION, connectionId, DATABASE_CONNECTION__STPPDB_SEGMENTED_TIMINGS_QUERY_CREATE, "");

	EnterCriticalSection(&databaseConnectionMngmntSerialiser);

	if ((rtn = GetDatabaseConnectionIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, connectionId, &index)) == SUCCESS)
	{
		DatabaseConnection* db = &databaseConnections[index];

		if ((rtn = NewDatabaseQuery(client, errId, errMsgLen, myMethodDesc, connectionId, &index)) == SUCCESS) // Create the ScapaAPI management object
		{
			DatabaseQueryResult* query = &databaseQueries[index];

			switch (db->type)
			{
			case DATABASE_CONNECTION__STC_CREATE:
				rtn = IntTransaction(	client, errId, errMsgLen, myMethodDesc, db->objectType, db->objectId, STC_SEGMENTED_TIMINGS_REPORT__CREATE,
										"RemoteQueryId", (unsigned int*)&query->realQueryId,
										"ZZZZZZZZII",
										RUN_GUID_DESC, runGuid, METRICS_DESC, metrics,
										SECTIONS_FILTER_DESC, sectionsFilter, COMPONENTS_FILTER_DESC, componentsFilter, TIMERS_FILTER_DESC, timersFilter,
										SEGMENTS_FILTER_DESC, segmentsFilter, AGENTS_FILTER_DESC, agentsFilter, ITERATIONS_FILTER_DESC, iterationsFilter,
										SHOW_EMPTIES_DESC, showEmpties, SHOW_NAMES_DESC, showNames);
				break;
			case DATABASE_CONNECTION__SC_STPPDB_CREATE:
			case DATABASE_CONNECTION__SC_SNP_CREATE:
			case DATABASE_CONNECTION__SC_TDB_CREATE:
			case DATABASE_CONNECTION__SC_RDB_CREATE:
			{
				char* prj = NULL;
				char* rdb = NULL;
				if ((rtn = GetProjectNameAndSnapshotIdFromDatabaseConnection(client, errId, errMsgLen, myMethodDesc, db, &prj, &rdb)) == SUCCESS)
					rtn = IntTransaction(	client, errId, errMsgLen, myMethodDesc, db->objectType, db->objectId, SNP_SEGMENTED_TIMINGS_REPORT__CREATE,
											"RemoteQueryId", (unsigned int*)&query->realQueryId,
											"ZZZZZZZZZZII",
											PROJECT_NAME_DESC, prj, SNAPSHOT_ID_DESC, rdb, RUN_GUID_DESC, runGuid, METRICS_DESC, metrics,
											SECTIONS_FILTER_DESC, sectionsFilter, COMPONENTS_FILTER_DESC, componentsFilter, TIMERS_FILTER_DESC, timersFilter,
											SEGMENTS_FILTER_DESC, segmentsFilter, AGENTS_FILTER_DESC, agentsFilter, ITERATIONS_FILTER_DESC, iterationsFilter,
											SHOW_EMPTIES_DESC, showEmpties, SHOW_NAMES_DESC, showNames);
				free(prj);
				free(rdb);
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
			{
				*queryId = query->id;

				logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "%s '%s%d' StppdbSegmentedTimingsQueryCreate succeeded", DATABASE_CONNECTION_DESC, DATABASE_CONNECTION_PREFIX, connectionId);
			}
			else
				clearDatabaseQuery(query);
		}
	}

	LeaveCriticalSection(&databaseConnectionMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JCreateStppdbSegmentedTimingsQuery(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int connectionID = 0;
	char *myMethodDesc = NULL;

	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, DATABASE_CONNECTION, connectionID, DATABASE_CONNECTION__STPPDB_SEGMENTED_TIMINGS_QUERY_CREATE, "");

	if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getConnectionID", &connectionID)) == SUCCESS)
	{
		char* runGuid = NULL;

		freeMethod = constructMethodDesc(&myMethodDesc, NULL, DATABASE_CONNECTION, connectionID, DATABASE_CONNECTION__STPPDB_SEGMENTED_TIMINGS_QUERY_CREATE, "");

		if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getRunGuid", &runGuid)) == SUCCESS)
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
										int showEmpties = 0;
										if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getShowEmpties", &showEmpties)) == SUCCESS)
										{
											int showNames = 0;
											if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getShowNames", &showNames)) == SUCCESS)
											{
												int queryID = 0;

												if ((rtn = CreateStppdbSegmentedTimingsQuery(NULL, &errId, &errMsgLen, myMethodDesc, connectionID, &queryID, runGuid, metrics, sectionsFilter, componentsFilter, timersFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmpties, showNames)) == SUCCESS)
													rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, queryID);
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
			free(runGuid);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);									// Throw a ScapaAPIException (if rtn is non-zero)

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int CreateStppdbPeriodicTimingsQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char*methodDesc, int connectionId, int* queryId, char* runGuid, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, int periodSize, int periodCount, long long maxTime, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames)
{
	int rtn = FAILURE;
	int index;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_CONNECTION, connectionId, DATABASE_CONNECTION__STPPDB_PERIODIC_TIMINGS_QUERY_CREATE, "");

	EnterCriticalSection(&databaseConnectionMngmntSerialiser);

	if ((rtn = GetDatabaseConnectionIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, connectionId, &index)) == SUCCESS)
	{
		DatabaseConnection* db = &databaseConnections[index];

		if ((rtn = NewDatabaseQuery(client, errId, errMsgLen, myMethodDesc, connectionId, &index)) == SUCCESS) // Create the ScapaAPI management object
		{
			DatabaseQueryResult* query = &databaseQueries[index];

			switch (db->type)
			{
			case DATABASE_CONNECTION__STC_CREATE:
				rtn = IntTransaction(	client, errId, errMsgLen, myMethodDesc, db->objectType, db->objectId, STC_PERIODIC_TIMINGS_REPORT__CREATE,
										"RemoteQueryId", (unsigned int*)&query->realQueryId,
										"ZZZZZIILZZII",
										RUN_GUID_DESC, runGuid, METRICS_DESC, metrics,
										SECTIONS_FILTER_DESC, sectionsFilter, COMPONENTS_FILTER_DESC, componentsFilter, TIMERS_FILTER_DESC, timersFilter,
										PERIOD_SIZE_DESC, periodSize, PERIOD_COUNT_DESC, periodCount, MAXTIME_DESC, maxTime,
										AGENTS_FILTER_DESC, agentsFilter, ITERATIONS_FILTER_DESC, iterationsFilter,
										SHOW_EMPTIES_DESC, showEmpties, SHOW_NAMES_DESC, showNames);
				break;
			case DATABASE_CONNECTION__SC_STPPDB_CREATE:
			case DATABASE_CONNECTION__SC_SNP_CREATE:
			case DATABASE_CONNECTION__SC_TDB_CREATE:
			case DATABASE_CONNECTION__SC_RDB_CREATE:
			{
				char* prj = NULL;
				char* rdb = NULL;
				if ((rtn = GetProjectNameAndSnapshotIdFromDatabaseConnection(client, errId, errMsgLen, myMethodDesc, db, &prj, &rdb)) == SUCCESS)
					rtn = IntTransaction(	client, errId, errMsgLen, myMethodDesc, db->objectType, db->objectId, SNP_PERIODIC_TIMINGS_REPORT__CREATE,
											"RemoteQueryId", (unsigned int*)&query->realQueryId,
											"ZZZZZZZIILZZII",
											PROJECT_NAME_DESC, prj, SNAPSHOT_ID_DESC, rdb, RUN_GUID_DESC, runGuid, METRICS_DESC, metrics,
											SECTIONS_FILTER_DESC, sectionsFilter, COMPONENTS_FILTER_DESC, componentsFilter, TIMERS_FILTER_DESC, timersFilter,
											PERIOD_SIZE_DESC, periodSize, PERIOD_COUNT_DESC, periodCount, MAXTIME_DESC, maxTime,
											AGENTS_FILTER_DESC, agentsFilter, ITERATIONS_FILTER_DESC, iterationsFilter,
											SHOW_EMPTIES_DESC, showEmpties, SHOW_NAMES_DESC, showNames);
				free(prj);
				free(rdb);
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
			{
				*queryId = query->id;

				logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "%s '%s%d' StppdbPeriodicTimingsQueryCreate succeeded", DATABASE_CONNECTION_DESC, DATABASE_CONNECTION_PREFIX, connectionId);
			}
			else
				clearDatabaseQuery(query);
		}
	}

	LeaveCriticalSection(&databaseConnectionMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JCreateStppdbPeriodicTimingsQuery(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int connectionID = 0;
	char *myMethodDesc = NULL;

	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, DATABASE_CONNECTION, connectionID, DATABASE_CONNECTION__STPPDB_PERIODIC_TIMINGS_QUERY_CREATE, "");

	if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getConnectionID", &connectionID)) == SUCCESS)
	{
		char* runGuid = NULL;

		freeMethod = constructMethodDesc(&myMethodDesc, NULL, DATABASE_CONNECTION, connectionID, DATABASE_CONNECTION__STPPDB_PERIODIC_TIMINGS_QUERY_CREATE, "");

		if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getRunGuid", &runGuid)) == SUCCESS)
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
									long long maxTime = 0;
									if ((rtn = GetLongFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getMaxTime", &maxTime)) == SUCCESS)
									{
										char* agentsFilter = NULL;
										if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getAgentsFilter", &agentsFilter)) == SUCCESS)
										{
											char* iterationsFilter = NULL;
											if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getIterationsFilter", &iterationsFilter)) == SUCCESS)
											{
												int showEmpties = 0;
												if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getShowEmpties", &showEmpties)) == SUCCESS)
												{
													int showNames = 0;
													if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getShowNames", &showNames)) == SUCCESS)
													{
														int queryID = 0;

														if ((rtn = CreateStppdbPeriodicTimingsQuery(NULL, &errId, &errMsgLen, myMethodDesc, connectionID, &queryID, runGuid, metrics, sectionsFilter, componentsFilter, timersFilter, periodSize, periodCount, maxTime, agentsFilter, iterationsFilter, showEmpties, showNames)) == SUCCESS)
															rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, queryID);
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
			free(runGuid);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);									// Throw a ScapaAPIException (if rtn is non-zero)

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int CreateStppdbSegmentedSamplesQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, int connectionId, int* queryId, char* runGuid, char* sampledMetricsFilter, char* sectionsFilter, char* componentsFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames)
{
	int rtn = FAILURE;
	int index;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_CONNECTION, connectionId, DATABASE_CONNECTION__STPPDB_SEGMENTED_SAMPLES_QUERY_CREATE, "");

	EnterCriticalSection(&databaseConnectionMngmntSerialiser);

	if ((rtn = GetDatabaseConnectionIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, connectionId, &index)) == SUCCESS)
	{
		DatabaseConnection* db = &databaseConnections[index];

		if ((rtn = NewDatabaseQuery(client, errId, errMsgLen, myMethodDesc, connectionId, &index)) == SUCCESS) // Create the ScapaAPI management object
		{
			DatabaseQueryResult* query = &databaseQueries[index];

			switch (db->type)
			{
			case DATABASE_CONNECTION__STC_CREATE:
				rtn = IntTransaction(	client, errId, errMsgLen, myMethodDesc, db->objectType, db->objectId, STC_SEGMENTED_SAMPLES_REPORT__CREATE,
										"RemoteQueryId", (unsigned int*)&query->realQueryId,
										"ZZZZZZZII",
										RUN_GUID_DESC, runGuid, SAMPLED_METRICS_FILTER_DESC, sampledMetricsFilter,
										SECTIONS_FILTER_DESC, sectionsFilter, COMPONENTS_FILTER_DESC, componentsFilter,
										SEGMENTS_FILTER_DESC, segmentsFilter, AGENTS_FILTER_DESC, agentsFilter, ITERATIONS_FILTER_DESC, iterationsFilter,
										SHOW_EMPTIES_DESC, showEmpties, SHOW_NAMES_DESC, showNames);
				break;
			case DATABASE_CONNECTION__SC_STPPDB_CREATE:
			case DATABASE_CONNECTION__SC_SNP_CREATE:
			case DATABASE_CONNECTION__SC_TDB_CREATE:
			case DATABASE_CONNECTION__SC_RDB_CREATE:
			{
				char* prj = NULL;
				char* rdb = NULL;
				if ((rtn = GetProjectNameAndSnapshotIdFromDatabaseConnection(client, errId, errMsgLen, myMethodDesc, db, &prj, &rdb)) == SUCCESS)
					rtn = IntTransaction(	client, errId, errMsgLen, myMethodDesc, db->objectType, db->objectId, SNP_SEGMENTED_SAMPLES_REPORT__CREATE,
											"RemoteQueryId", (unsigned int*)&query->realQueryId,
											"ZZZZZZZZZII",
											PROJECT_NAME_DESC, prj, RESULTS_ID_DESC, rdb, RUN_GUID_DESC, runGuid, SAMPLED_METRICS_FILTER_DESC, sampledMetricsFilter,
											SECTIONS_FILTER_DESC, sectionsFilter, COMPONENTS_FILTER_DESC, componentsFilter,
											SEGMENTS_FILTER_DESC, segmentsFilter, AGENTS_FILTER_DESC, agentsFilter, ITERATIONS_FILTER_DESC, iterationsFilter,
											SHOW_EMPTIES_DESC, showEmpties, SHOW_NAMES_DESC, showNames);
				free(prj);
				free(rdb);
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
			{
				*queryId = query->id;

				logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "%s '%s%d' StppdbSegmentedSamplesQueryCreate succeeded", DATABASE_CONNECTION_DESC, DATABASE_CONNECTION_PREFIX, connectionId);
			}
			else
				clearDatabaseQuery(query);
		}
	}

	LeaveCriticalSection(&databaseConnectionMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JCreateStppdbSegmentedSamplesQuery(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int connectionID = 0;
	char *myMethodDesc = NULL;

	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, DATABASE_CONNECTION, connectionID, DATABASE_CONNECTION__STPPDB_SEGMENTED_SAMPLES_QUERY_CREATE, "");

	if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getConnectionID", &connectionID)) == SUCCESS)
	{
		char* runGuid = NULL;

		freeMethod = constructMethodDesc(&myMethodDesc, NULL, DATABASE_CONNECTION, connectionID, DATABASE_CONNECTION__STPPDB_SEGMENTED_SAMPLES_QUERY_CREATE, "");

		if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getRunGuid", &runGuid)) == SUCCESS)
		{
			char* metricsFilter = NULL;
			if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getMetricsFilter", &metricsFilter)) == SUCCESS)
			{
				char* sectionsFilter = NULL;
				if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getSectionsFilter", &sectionsFilter)) == SUCCESS)
				{
					char* componentsFilter = NULL;
					if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getComponentsFilter", &componentsFilter)) == SUCCESS)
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
									int showEmpties = 0;
									if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getShowEmpties", &showEmpties)) == SUCCESS)
									{
										int showNames = 0;
										if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getShowNames", &showNames)) == SUCCESS)
										{
											int queryID = 0;

											if ((rtn = CreateStppdbSegmentedSamplesQuery(NULL, &errId, &errMsgLen, myMethodDesc, connectionID, &queryID, runGuid, metricsFilter, sectionsFilter, componentsFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmpties, showNames)) == SUCCESS)
												rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, queryID);
										}
									}
									free(iterationsFilter);
								}
								free(agentsFilter);
							}
							free(segmentsFilter);
						}
						free(componentsFilter);
					}
					free(sectionsFilter);
				}
				free(metricsFilter);
			}
			free(runGuid);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);									// Throw a ScapaAPIException (if rtn is non-zero)

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int CreateStppdbPeriodicSamplesQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char*methodDesc, int connectionId, int* queryId, char* runGuid, char* sampledMetricsFilter, char* sectionsFilter, char* componentsFilter, int periodSize, int periodCount, long long maxTime, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames)
{
	int rtn = FAILURE;
	int index;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, DATABASE_CONNECTION, connectionId, DATABASE_CONNECTION__STPPDB_PERIODIC_SAMPLES_QUERY_CREATE, "");

	EnterCriticalSection(&databaseConnectionMngmntSerialiser);

	if ((rtn = GetDatabaseConnectionIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, connectionId, &index)) == SUCCESS)
	{
		DatabaseConnection* db = &databaseConnections[index];

		if ((rtn = NewDatabaseQuery(client, errId, errMsgLen, myMethodDesc, connectionId, &index)) == SUCCESS) // Create the ScapaAPI management object
		{
			DatabaseQueryResult* query = &databaseQueries[index];

			switch (db->type)
			{
			case DATABASE_CONNECTION__STC_CREATE:
				rtn = IntTransaction(	client, errId, errMsgLen, myMethodDesc, db->objectType, db->objectId, STC_PERIODIC_SAMPLES_REPORT__CREATE,
										"RemoteQueryId", (unsigned int*)&query->realQueryId,
										"ZZZZIILZZII",
										RUN_GUID_DESC, runGuid, SAMPLED_METRICS_FILTER_DESC, sampledMetricsFilter,
										SECTIONS_FILTER_DESC, sectionsFilter, COMPONENTS_FILTER_DESC, componentsFilter,
										PERIOD_SIZE_DESC, periodSize, PERIOD_COUNT_DESC, periodCount, MAXTIME_DESC, maxTime,
										AGENTS_FILTER_DESC, agentsFilter, ITERATIONS_FILTER_DESC, iterationsFilter,
										SHOW_EMPTIES_DESC, showEmpties, SHOW_NAMES_DESC, showNames);
				break;
			case DATABASE_CONNECTION__SC_STPPDB_CREATE:
			case DATABASE_CONNECTION__SC_SNP_CREATE:
			case DATABASE_CONNECTION__SC_TDB_CREATE:
			case DATABASE_CONNECTION__SC_RDB_CREATE:
			{
				char* prj = NULL;
				char* rdb = NULL;
				if ((rtn = GetProjectNameAndSnapshotIdFromDatabaseConnection(client, errId, errMsgLen, myMethodDesc, db, &prj, &rdb)) == SUCCESS)
					rtn = IntTransaction(	client, errId, errMsgLen, myMethodDesc, db->objectType, db->objectId, SNP_PERIODIC_SAMPLES_REPORT__CREATE,
											"RemoteQueryId", (unsigned int*)&query->realQueryId,
											"ZZZZZZIILZZII",
											PROJECT_NAME_DESC, prj, RESULTS_ID_DESC, rdb, RUN_GUID_DESC, runGuid, SAMPLED_METRICS_FILTER_DESC, sampledMetricsFilter,
											SECTIONS_FILTER_DESC, sectionsFilter, COMPONENTS_FILTER_DESC, componentsFilter,
											PERIOD_SIZE_DESC, periodSize, PERIOD_COUNT_DESC, periodCount, MAXTIME_DESC, maxTime,
											AGENTS_FILTER_DESC, agentsFilter, ITERATIONS_FILTER_DESC, iterationsFilter,
											SHOW_EMPTIES_DESC, showEmpties, SHOW_NAMES_DESC, showNames);
				free(prj);
				free(rdb);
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
			{
				*queryId = query->id;

				logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "%s '%s%d' StppdbPeriodicSamplesQueryCreate succeeded", DATABASE_CONNECTION_DESC, DATABASE_CONNECTION_PREFIX, connectionId);
			}
			else
				clearDatabaseQuery(query);
		}
	}

	LeaveCriticalSection(&databaseConnectionMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JCreateStppdbPeriodicSamplesQuery(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int connectionID = 0;
	char *myMethodDesc = NULL;

	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, DATABASE_CONNECTION, connectionID, DATABASE_CONNECTION__STPPDB_PERIODIC_SAMPLES_QUERY_CREATE, "");

	if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getConnectionID", &connectionID)) == SUCCESS)
	{
		char* runGuid = NULL;

		freeMethod = constructMethodDesc(&myMethodDesc, NULL, DATABASE_CONNECTION, connectionID, DATABASE_CONNECTION__STPPDB_PERIODIC_SAMPLES_QUERY_CREATE, "");

		if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getRunGuid", &runGuid)) == SUCCESS)
		{
			char* metricsFilter = NULL;
			if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getMetricsFilter", &metricsFilter)) == SUCCESS)
			{
				char* sectionsFilter = NULL;
				if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getSectionsFilter", &sectionsFilter)) == SUCCESS)
				{
					char* componentsFilter = NULL;
					if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getComponentsFilter", &componentsFilter)) == SUCCESS)
					{
						int periodSize = 0;
						if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getPeriodSize", &periodSize)) == SUCCESS)
						{
							int periodCount = 0;
							if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getPeriodCount", &periodCount)) == SUCCESS)
							{
								long long maxTime = 0;
								if ((rtn = GetLongFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getMaxTime", &maxTime)) == SUCCESS)
								{
									char* agentsFilter = NULL;
									if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getAgentsFilter", &agentsFilter)) == SUCCESS)
									{
										char* iterationsFilter = NULL;
										if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getIterationsFilter", &iterationsFilter)) == SUCCESS)
										{
											int showEmpties = 0;
											if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getShowEmpties", &showEmpties)) == SUCCESS)
											{
												int showNames = 0;
												if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getShowNames", &showNames)) == SUCCESS)
												{
													int queryID = 0;

													if ((rtn = CreateStppdbPeriodicSamplesQuery(NULL, &errId, &errMsgLen, myMethodDesc, connectionID, &queryID, runGuid, metricsFilter, sectionsFilter, componentsFilter, periodSize, periodCount, maxTime, agentsFilter, iterationsFilter, showEmpties, showNames)) == SUCCESS)
														rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, queryID);
												}
											}
											free(iterationsFilter);
										}
										free(agentsFilter);
									}
								}
							}
						}
						free(componentsFilter);
					}
					free(sectionsFilter);
				}
				free(metricsFilter);
			}
			free(runGuid);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);									// Throw a ScapaAPIException (if rtn is non-zero)

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}
