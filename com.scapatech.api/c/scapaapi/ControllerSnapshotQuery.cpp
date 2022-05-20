#include "scapaapi.hpp"

// ControllerSnapshotQuery - Create
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryCreate(int controllerID, int* queryID, char* projectName, char* snapshotId, char* query, int* errId, int* errMsgLen)
{
	return CreateSnapshotQuery(NULL, errId, errMsgLen, NULL, controllerID, queryID, projectName, snapshotId, query);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryCreate(int controllerID, int* queryID, char* projectName, char* snapshotId, char* query, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryCreate(controllerID, queryID, projectName, snapshotId, query, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryCreate(JNIEnv* env, jobject caller)
{
	return JCreateSnapshotQuery(env, caller, NULL);
}

// ControllerSnapshotQuery - Destroy
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryDestroy(int queryID, int* errId, int* errMsgLen)
{
	return DestroySnapshotQuery(NULL, errId, errMsgLen, NULL, queryID);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryDestroy(int queryID, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryDestroy(queryID, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryDestroy(JNIEnv* env, jobject caller)
{
	return JDestroySnapshotQuery(env, caller, NULL);
}

// ControllerSnapshotQuery - GetRowCount
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryGetRowCount(int queryID, unsigned int* count, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, SNAPSHOT_QUERY, queryID, SNP_QUERY__GET_ROW_COUNT, ROW_COUNT_DESC, count, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryGetRowCount(int queryID, unsigned int* count, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryGetRowCount(queryID, count, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryGetRowCount(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, SNAPSHOT_QUERY, SNP_QUERY__GET_ROW_COUNT, ROW_COUNT_DESC, NULL);
}

// ControllerSnapshotQuery - GetColumnCount
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryGetColumnCount(int queryID, unsigned int* count, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, SNAPSHOT_QUERY, queryID, SNP_QUERY__GET_COLUMN_COUNT, COL_COUNT_DESC, count, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryGetColumnCount(int queryID, unsigned int* count, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryGetColumnCount(queryID, count, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryGetColumnCount(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, SNAPSHOT_QUERY, SNP_QUERY__GET_COLUMN_COUNT, COL_COUNT_DESC, NULL);
}

// ControllerSnapshotQuery - GetColumnName
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryGetColumnName(int queryId, int col, char* columnName, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, SNAPSHOT_QUERY, queryId, SNP_QUERY__GET_COLUMN_NAME, COL_NAME_DESC, columnName, capacity, "I", COL_DESC, col);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryGetColumnName(int queryId, int col, char* columnName, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryGetColumnName(queryId, col, columnName, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryGetColumnName(JNIEnv* env, jobject caller, jint col)
{
	return JStringTransaction(env, caller, NULL, SNAPSHOT_QUERY, SNP_QUERY__GET_COLUMN_NAME, COL_NAME_DESC, 128, "I", COL_DESC, col);
}

// ControllerSnapshotQuery - GetCellAsInt
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryGetCellAsInt(int queryId, int row, int col, int* cellValue, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, SNAPSHOT_QUERY, queryId, SNP_QUERY__GET_CELL_AS_INT, INT_VALUE_DESC, (unsigned int*)cellValue, "II", ROW_DESC, row, COL_DESC, col);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryGetCellAsInt(int queryId, int row, int col, int* cellValue, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryGetCellAsInt(queryId, row, col, cellValue, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryGetCellAsInt(JNIEnv* env, jobject caller, jint row, jint col)
{
	return JIntTransaction(env, caller, NULL, SNAPSHOT_QUERY, SNP_QUERY__GET_CELL_AS_INT, INT_VALUE_DESC, "II", ROW_DESC, row, COL_DESC, col);
}

// ControllerSnapshotQuery - GetCellAsIntWithDefault
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryGetCellAsIntWithDefault(int queryId, int row, int col, int defaultValue, int* cellValue, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, SNAPSHOT_QUERY, queryId, SNP_QUERY__GET_CELL_AS_INT_WITH_DEFAULT, INT_VALUE_DESC, (unsigned int*)cellValue, "III", ROW_DESC, row, COL_DESC, col, DEFAULT_CELL_VALUE_DESC, defaultValue);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryGetCellAsIntWithDefault(int queryId, int row, int col, int defaultValue, int* cellValue, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryGetCellAsIntWithDefault(queryId, row, col, defaultValue, cellValue, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryGetCellAsIntWithDefault(JNIEnv* env, jobject caller, jint row, jint col, jint defaultValue)
{
	return JIntTransaction(env, caller, NULL, SNAPSHOT_QUERY, SNP_QUERY__GET_CELL_AS_INT_WITH_DEFAULT, INT_VALUE_DESC, "III", ROW_DESC, row, COL_DESC, col, DEFAULT_CELL_VALUE_DESC, defaultValue);
}

// ControllerSnapshotQuery - GetCellAsString
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryGetCellAsString(int queryId, int row, int col, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, SNAPSHOT_QUERY, queryId, SNP_QUERY__GET_CELL_AS_STRING, STRING_VALUE_DESC, cellValue, capacity, "II", ROW_DESC, row, COL_DESC, col);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryGetCellAsString(int queryId, int row, int col, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryGetCellAsString(queryId, row, col, cellValue, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryGetCellAsString(JNIEnv* env, jobject caller, jint row, jint col)
{
	return JStringTransaction(env, caller, NULL, SNAPSHOT_QUERY, SNP_QUERY__GET_CELL_AS_STRING, STRING_VALUE_DESC, 64, "II", ROW_DESC, row, COL_DESC, col);
}

// ControllerSnapshotQuery - GetCellAsStringWithDefault
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryGetCellAsStringWithDefault(int queryId, int row, int col, char* defaultValue, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, SNAPSHOT_QUERY, queryId, SNP_QUERY__GET_CELL_AS_STRING_WITH_DEFAULT, STRING_VALUE_DESC, cellValue, capacity, "IIIZ", ROW_DESC, row, COL_DESC, col, TOLERATE_INDEX_OUT_OF_BOUNDS_DESC, 0, DEFAULT_CELL_VALUE_DESC, defaultValue);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryGetCellAsStringWithDefault(int queryId, int row, int col, char* defaultValue, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryGetCellAsStringWithDefault(queryId, row, col, defaultValue, cellValue, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryGetCellAsStringWithDefault(JNIEnv* env, jobject caller, jint row, jint col, jstring jDefaultValue)
{
	return JStringTransaction(env, caller, NULL, SNAPSHOT_QUERY, SNP_QUERY__GET_CELL_AS_STRING_WITH_DEFAULT, STRING_VALUE_DESC, 64, "IIIZ", ROW_DESC, row, COL_DESC, col, TOLERATE_INDEX_OUT_OF_BOUNDS_DESC, 0, DEFAULT_CELL_VALUE_DESC, jDefaultValue);
}

// ControllerSnapshotQuery - GetCellAsFloat
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryGetCellAsFloat(int queryId, int row, int col, float* cellValue, int* errId, int* errMsgLen)
{
	return FloatTransaction(NULL, errId, errMsgLen, NULL, SNAPSHOT_QUERY, queryId, SNP_QUERY__GET_CELL_AS_FLOAT, FLOAT_VALUE_DESC, cellValue, "II", ROW_DESC, row, COL_DESC, col);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryGetCellAsFloat(int queryId, int row, int col, float* cellValue, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryGetCellAsFloat(queryId, row, col, cellValue, errId, errMsgLen);
}
extern "C" JNIEXPORT jfloat JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryGetCellAsFloat(JNIEnv* env, jobject caller, jint row, jint col)
{
	return JFloatTransaction(env, caller, NULL, SNAPSHOT_QUERY, SNP_QUERY__GET_CELL_AS_FLOAT, FLOAT_VALUE_DESC, "II", ROW_DESC, row, COL_DESC, col);
}

// ControllerSnapshotQuery - GetCellAsFloatWithDefault
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryGetCellAsFloatWithDefault(int queryId, int row, int col, float defaultValue, float* cellValue, int* errId, int* errMsgLen)
{
	return FloatTransaction(NULL, errId, errMsgLen, NULL, SNAPSHOT_QUERY, queryId, SNP_QUERY__GET_CELL_AS_FLOAT_WITH_DEFAULT, FLOAT_VALUE_DESC, cellValue, "IIF", ROW_DESC, row, COL_DESC, col, DEFAULT_CELL_VALUE_DESC, defaultValue);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryGetCellAsFloatWithDefault(int queryId, int row, int col, float defaultValue, float* cellValue, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryGetCellAsFloatWithDefault(queryId, row, col, defaultValue, cellValue,  errId, errMsgLen);
}
extern "C" JNIEXPORT jfloat JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryGetCellAsFloatWithDefault(JNIEnv* env, jobject caller, jint row, jint col, jfloat defaultValue)
{
	return JFloatTransaction(env, caller, NULL, SNAPSHOT_QUERY, SNP_QUERY__GET_CELL_AS_FLOAT_WITH_DEFAULT, FLOAT_VALUE_DESC, "IIF", ROW_DESC, row, COL_DESC, col, DEFAULT_CELL_VALUE_DESC, defaultValue);
}

// ControllerSnapshotQuery - GetSerialisedResultSetSize
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryGetSerialisedResultSetSize(int queryID, unsigned int* serialisedResultSetSize, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, SNAPSHOT_QUERY, queryID, SNP_QUERY__GET_SERIALISED_RESULTSET_SIZE, SERIALISED_QUERY_RESULTSET_SIZE_DESC, serialisedResultSetSize, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryGetSerialisedResultSetSize(int queryID, unsigned int* serialisedResultSetSize, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryGetSerialisedResultSetSize(queryID, serialisedResultSetSize, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryGetSerialisedResultSetSize(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, SNAPSHOT_QUERY, SNP_QUERY__GET_SERIALISED_RESULTSET_SIZE, SERIALISED_QUERY_RESULTSET_SIZE_DESC, NULL);
}

// ControllerSnapshotQuery - GetSerialisedResultSet
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryGetSerialisedResultSet(int queryId, char* serialisedResultSet, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, SNAPSHOT_QUERY, queryId, SNP_QUERY__GET_SERIALISED_RESULTSET, SERIALISED_QUERY_RESULTSET_DESC, serialisedResultSet, capacity, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryGetSerialisedResultSet(int queryId, char* serialisedResultSet, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryGetSerialisedResultSet(queryId, serialisedResultSet, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryGetSerialisedResultSet(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int queryId = 0;
	int errId = 0;
	int errMsgLen = 0;
	jstring jResultString = NULL;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, SNAPSHOT_QUERY, queryId, SNP_QUERY__GET_SERIALISED_RESULTSET, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryId)) == SUCCESS)
	{
		unsigned int size = 0;

		if ((rtn = ControllerSnapshotQueryGetSerialisedResultSetSize(queryId, &size, &errId, &errMsgLen)) == SUCCESS)
		{
			char* resultSet = (char*)malloc(sizeof(char) * (size = size + 1));

			logger->Log(NULL, LOG_DEBUG, 0, 0, &errId, &errMsgLen, myMethodDesc, "%s:[%d characters]", SERIALISED_QUERY_RESULTSET_SIZE_DESC, size - 1);

			if ((rtn = ControllerSnapshotQueryGetSerialisedResultSet(queryId, resultSet, &size, &errId, &errMsgLen)) == SUCCESS)
				rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, resultSet, &jResultString);

			free(resultSet);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jResultString;
}

// ControllerSnapshotUpdate
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotUpdate(int controllerId, char* projectName, char* snapshotId, char* sql, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, controllerId, SNP_UPDATE, "ZZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId, SQL_STATEMENT_DESC, sql);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotUpdate(int controllerId, char* projectName, char* snapshotId, char* sql, int* errId, int* errMsgLen)
{
	return ControllerSnapshotUpdate(controllerId, projectName, snapshotId, sql, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerSnapshotUpdate(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId, jstring jSql)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, SNP_UPDATE, "ZZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId, SQL_STATEMENT_DESC, jSql);
}

// ControllerSnapshotQuery - GetJSONResultSetSize
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryGetJSONResultSetSize(int queryID, unsigned int* jsonResultSetSize, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, SNAPSHOT_QUERY, queryID, SNP_QUERY__GET_JSON_RESULTSET_SIZE, JSON_QUERY_RESULTSET_SIZE_DESC, jsonResultSetSize, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryGetJSONResultSetSize(int queryID, unsigned int* jsonResultSetSize, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryGetJSONResultSetSize(queryID, jsonResultSetSize, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryGetJSONResultSetSize(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, SNAPSHOT_QUERY, SNP_QUERY__GET_JSON_RESULTSET_SIZE, JSON_QUERY_RESULTSET_SIZE_DESC, NULL);
}

// ControllerSnapshotQuery - GetJSONResultSet
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryGetJSONResultSet(int queryId, char* jsonResultSet, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, SNAPSHOT_QUERY, queryId, SNP_QUERY__GET_JSON_RESULTSET, JSON_QUERY_RESULTSET_DESC, jsonResultSet, capacity, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryGetJSONResultSet(int queryId, char* jsonResultSet, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryGetJSONResultSet(queryId, jsonResultSet, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryGetJSONResultSet(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int queryId = 0;
	int errId = 0;
	int errMsgLen = 0;
	jstring jResultString = NULL;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, SNAPSHOT_QUERY, queryId, SNP_QUERY__GET_JSON_RESULTSET, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryId)) == SUCCESS)
	{
		unsigned int size = 0;

		if ((rtn = ControllerSnapshotQueryGetJSONResultSetSize(queryId, &size, &errId, &errMsgLen)) == SUCCESS)
		{
			char* resultSet = (char*)malloc(sizeof(char) * (size = size + 1));

			logger->Log(NULL, LOG_DEBUG, 0, 0, &errId, &errMsgLen, myMethodDesc, "%s:[%d characters]", JSON_QUERY_RESULTSET_SIZE_DESC, size - 1);

			if ((rtn = ControllerSnapshotQueryGetJSONResultSet(queryId, resultSet, &size, &errId, &errMsgLen)) == SUCCESS)
				rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, resultSet, &jResultString);

			free(resultSet);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jResultString;
}


// ControllerSnapshotQuery - GetJSONGridResultSetSize
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryGetJSONGridResultSetSize(int queryID, int includeTitles, int includeTypes, int includeData, unsigned int* jsonResultSetSize, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, SNAPSHOT_QUERY, queryID, SNP_QUERY__GET_JSON_GRID_RESULTSET_SIZE, JSON_QUERY_RESULTSET_SIZE_DESC, jsonResultSetSize, "III", INCLUDE_TITLES_DESC, includeTitles, INCLUDE_TYPES_DESC, includeTypes, INCLUDE_DATA_DESC, includeData);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryGetJSONGridResultSetSize(int queryID, int includeTitles, int includeTypes, int includeData, unsigned int* jsonResultSetSize, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryGetJSONGridResultSetSize(queryID, includeTitles, includeTypes, includeData, jsonResultSetSize, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryGetJSONGridResultSetSize(JNIEnv* env, jobject caller, jboolean includeTitles, jboolean includeTypes, jboolean includeData)
{
	return JIntTransaction(env, caller, NULL, SNAPSHOT_QUERY, SNP_QUERY__GET_JSON_GRID_RESULTSET_SIZE, JSON_QUERY_RESULTSET_SIZE_DESC, "III", INCLUDE_TITLES_DESC, includeTitles, INCLUDE_TYPES_DESC, includeTypes, INCLUDE_DATA_DESC, includeData);
}

// ControllerSnapshotQuery - GetJSONGridResultSet
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryGetJSONGridResultSet(int queryId, int includeTitles, int includeTypes, int includeData, char* jsonResultSet, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, SNAPSHOT_QUERY, queryId, SNP_QUERY__GET_JSON_GRID_RESULTSET, JSON_QUERY_RESULTSET_DESC, jsonResultSet, capacity, "III", INCLUDE_TITLES_DESC, includeTitles, INCLUDE_TYPES_DESC, includeTypes, INCLUDE_DATA_DESC, includeData);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryGetJSONGridResultSet(int queryId, int includeTitles, int includeTypes, int includeData, char* jsonResultSet, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryGetJSONGridResultSet(queryId, includeTitles, includeTypes, includeData, jsonResultSet, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryGetJSONGridResultSet(JNIEnv* env, jobject caller, jboolean includeTitles, jboolean includeTypes, jboolean includeData)
{
	int rtn = FAILURE;
	int queryId = 0;
	int errId = 0;
	int errMsgLen = 0;
	jstring jResultString = NULL;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, SNAPSHOT_QUERY, queryId, SNP_QUERY__GET_JSON_GRID_RESULTSET, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryId)) == SUCCESS)
	{
		unsigned int size = 0;

		if ((rtn = ControllerSnapshotQueryGetJSONGridResultSetSize(queryId, includeTitles, includeTypes, includeData, &size, &errId, &errMsgLen)) == SUCCESS)
		{
			char* resultSet = (char*)malloc(sizeof(char) * (size = size + 1));

			logger->Log(NULL, LOG_DEBUG, 0, 0, &errId, &errMsgLen, myMethodDesc, "%s:[%d characters]", JSON_QUERY_RESULTSET_SIZE_DESC, size - 1);

			if ((rtn = ControllerSnapshotQueryGetJSONGridResultSet(queryId, includeTitles, includeTypes, includeData, resultSet, &size, &errId, &errMsgLen)) == SUCCESS)
				rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, resultSet, &jResultString);

			free(resultSet);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jResultString;
}

// We don't need to make these 'FormattedResultSet' calls public at all in ControllerSnapshotQuery. They're exclusive to the new DatabaseQuery abstraction. 
/*
// ControllerSnapshotQuery - GetFormattedResultSetSize
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryGetFormattedResultSetSize(int queryId, char* format, unsigned int* formattedResultSetSize, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, SNAPSHOT_QUERY, queryId, SNP_QUERY__GET_FORMATTED_RESULTSET_SIZE, FORMATTED_QUERY_RESULTSET_SIZE_DESC, formattedResultSetSize, "Z", FORMAT_DESC, format);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryGetFormattedResultSetSize(int queryId, char* format, unsigned int* formattedResultSetSize, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryGetFormattedResultSetSize(queryId, format, formattedResultSetSize, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryGetFormattedResultSetSize(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, SNAPSHOT_QUERY, SNP_QUERY__GET_FORMATTED_RESULTSET_SIZE, FORMATTED_QUERY_RESULTSET_SIZE_DESC, NULL);
}

// ControllerSnapshotQuery - GetFormattedResultSet
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryGetFormattedResultSet(int queryId, char* format, char* formattedResultSet, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, SNAPSHOT_QUERY, queryId, SNP_QUERY__GET_FORMATTED_RESULTSET, FORMATTED_QUERY_RESULTSET_DESC, formattedResultSet, capacity, "Z", FORMAT_DESC, format);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryGetFormattedResultSet(int queryId, char* format, char* formattedResultSet, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryGetFormattedResultSet(queryId, format, formattedResultSet, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryGetFormattedResultSet(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int queryId = 0;
	int errId = 0;
	int errMsgLen = 0;
	jstring jResultString = NULL;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, SNAPSHOT_QUERY, queryId, SNP_QUERY__GET_FORMATTED_RESULTSET, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryId)) == SUCCESS)
	{
		unsigned int size = 0;

		if ((rtn = ControllerSnapshotQueryGetFormattedResultSetSize(queryId, "json", &size, &errId, &errMsgLen)) == SUCCESS)
		{
			char* resultSet = (char*)malloc(sizeof(char) * (size = size + 1));

			logger->Log(NULL, LOG_DEBUG, 0, 0, &errId, &errMsgLen, myMethodDesc, "%s:[%d characters]", FORMATTED_QUERY_RESULTSET_SIZE_DESC, size - 1);

			if ((rtn = ControllerSnapshotQueryGetFormattedResultSet(queryId, "json", resultSet, &size, &errId, &errMsgLen)) == SUCCESS)
				rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, resultSet, &jResultString);

			free(resultSet);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jResultString;
}
*/

// ControllerSnapshotQuery - GetSQLSize
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryGetSQLSize(int queryID, unsigned int* sqlSize, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, SNAPSHOT_QUERY, queryID, SNP_QUERY__GET_SQL_SIZE, SQL_STATEMENT_SIZE_DESC, sqlSize, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryGetSQLSize(int queryID, unsigned int* sqlSize, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryGetSQLSize(queryID, sqlSize, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryGetSQLSize(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, SNAPSHOT_QUERY, SNP_QUERY__GET_SQL_SIZE, SQL_STATEMENT_SIZE_DESC, NULL);
}

extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotQueryGetSQL(int queryId, char* sql, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, SNAPSHOT_QUERY, queryId, SNP_QUERY__GET_SQL, SQL_STATEMENT_DESC, sql, capacity, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotQueryGetSQL(int queryId, char* sql, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return ControllerSnapshotQueryGetSQL(queryId, sql, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotQuery_jniControllerSnapshotQueryGetSQL(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int queryId = 0;
	int errId = 0;
	int errMsgLen = 0;
	jstring jSQLString = NULL;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, SNAPSHOT_QUERY, queryId, SNP_QUERY__GET_SQL, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryId)) == SUCCESS)
	{
		unsigned int size = 0;

		if ((rtn = ControllerSnapshotQueryGetSQLSize(queryId, &size, &errId, &errMsgLen)) == SUCCESS)
		{
			char* sql = (char*)malloc(sizeof(char) * (size = size + 1));

			logger->Log(NULL, LOG_DEBUG, 0, 0, &errId, &errMsgLen, myMethodDesc, "%s:[%d characters]", SQL_STATEMENT_SIZE_DESC, size - 1);

			if ((rtn = ControllerSnapshotQueryGetSQL(queryId, sql, &size, &errId, &errMsgLen)) == SUCCESS)
				rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, sql, &jSQLString);

			free(sql);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jSQLString;
}

// ControllerSnapshotSegmentedTimingsReportQuery - Create
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotNamedSegmentsTimingsReportCreate(int controllerID, int* queryID, char* projectName, char* snapshotId, char* runId, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames, int* errId, int* errMsgLen)
{
	return CreateSnapshotNamedSegmentsTimingsReport(NULL, errId, errMsgLen, NULL, controllerID, queryID, projectName, snapshotId, runId, metrics, sectionsFilter, componentsFilter, timersFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotNamedSegmentsTimingsReportCreate(int controllerID, int* queryID, char* projectName, char* snapshotId, char* runId, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames, int* errId, int* errMsgLen)
{
	return CreateSnapshotNamedSegmentsTimingsReport(NULL, errId, errMsgLen, NULL, controllerID, queryID, projectName, snapshotId, runId, metrics, sectionsFilter, componentsFilter, timersFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotNamedSegmentsTimingsReport_jniControllerSnapshotNamedSegmentsTimingsReportCreate(JNIEnv* env, jobject caller)
{
	return JCreateSnapshotNamedSegmentsTimingsReport(env, caller, NULL);
}

// ControllerSnapshotPeriodicTimingsReportQuery - Create
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotPeriodicTimingsReportCreate(int controllerID, int* queryID, char* projectName, char* snapshotId, char* runId, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, int periodSize, int periodCount, long long periodMaxTime, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames, int* errId, int* errMsgLen)
{
	return CreateSnapshotPeriodicTimingsReport(NULL, errId, errMsgLen, NULL, controllerID, queryID, projectName, snapshotId, runId, metrics, sectionsFilter, componentsFilter, timersFilter, periodSize, periodCount, periodMaxTime, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotPeriodicTimingsReportCreate(int controllerID, int* queryID, char* projectName, char* snapshotId, char* runId, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, int periodSize, int periodCount, long long periodMaxTime, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames, int* errId, int* errMsgLen)
{
	return CreateSnapshotPeriodicTimingsReport(NULL, errId, errMsgLen, NULL, controllerID, queryID, projectName, snapshotId, runId, metrics, sectionsFilter, componentsFilter, timersFilter, periodSize, periodCount, periodMaxTime, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotPeriodicTimingsReport_jniControllerSnapshotPeriodicTimingsReportCreate(JNIEnv* env, jobject caller)
{
	return JCreateSnapshotPeriodicTimingsReport(env, caller, NULL);
}

// ControllerSnapshotSegmentedSamplesReportQuery - Create
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotNamedSegmentsSamplesReportCreate(int controllerID, int* queryID, char* projectName, char* snapshotId, char* runId, char* sampledMetricsFilter, char* sectionsFilter, char* componentsFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames, int* errId, int* errMsgLen)
{
	return CreateSnapshotNamedSegmentsSamplesReport(NULL, errId, errMsgLen, NULL, controllerID, queryID, projectName, snapshotId, runId, sampledMetricsFilter, sectionsFilter, componentsFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotNamedSegmentsSamplesReportCreate(int controllerID, int* queryID, char* projectName, char* snapshotId, char* runId, char* sampledMetricsFilter, char* sectionsFilter, char* componentsFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames, int* errId, int* errMsgLen)
{
	return CreateSnapshotNamedSegmentsSamplesReport(NULL, errId, errMsgLen, NULL, controllerID, queryID, projectName, snapshotId, runId, sampledMetricsFilter, sectionsFilter, componentsFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotNamedSegmentsSamplesReport_jniControllerSnapshotNamedSegmentsSamplesReportCreate(JNIEnv* env, jobject caller)
{
	return JCreateSnapshotNamedSegmentsSamplesReport(env, caller, NULL);
}

// ControllerSnapshotPeriodicSamplesReportQuery - Create
extern "C" __declspec(dllexport) int __cdecl ControllerSnapshotPeriodicSamplesReportCreate(int controllerID, int* queryID, char* projectName, char* snapshotId, char* runId, char* sampledMetricsFilter, char* sectionsFilter, char* componentsFilter, int periodSize, int periodCount, long long periodMaxTime, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames, int* errId, int* errMsgLen)
{
	return CreateSnapshotPeriodicSamplesReport(NULL, errId, errMsgLen, NULL, controllerID, queryID, projectName, snapshotId, runId, sampledMetricsFilter, sectionsFilter, componentsFilter, periodSize, periodCount, periodMaxTime, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSnapshotPeriodicSamplesReportCreate(int controllerID, int* queryID, char* projectName, char* snapshotId, char* runId, char* sampledMetricsFilter, char* sectionsFilter, char* componentsFilter, int periodSize, int periodCount, long long periodMaxTime, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames, int* errId, int* errMsgLen)
{
	return CreateSnapshotPeriodicSamplesReport(NULL, errId, errMsgLen, NULL, controllerID, queryID, projectName, snapshotId, runId, sampledMetricsFilter, sectionsFilter, componentsFilter, periodSize, periodCount, periodMaxTime, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerSnapshotPeriodicSamplesReport_jniControllerSnapshotPeriodicSamplesReportCreate(JNIEnv* env, jobject caller)
{
	return JCreateSnapshotPeriodicSamplesReport(env, caller, NULL);
}
