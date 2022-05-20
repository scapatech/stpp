#include "scapaapi.hpp"

// TestControllerQuery - Create
extern "C" __declspec(dllexport) int __cdecl TestControllerQueryCreate(int testControllerID, int* queryID, char* query, int* errId, int* errMsgLen)
{
	return CreateTestControllerQuery(NULL, errId, errMsgLen, NULL, testControllerID, queryID, query);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerQueryCreate(int testControllerID, int* queryID, char* query, int* errId, int* errMsgLen)
{
	return TestControllerQueryCreate(testControllerID, queryID, query, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerQuery_jniTestControllerQueryCreate(JNIEnv* env, jobject caller)
{
	return JCreateTestControllerQuery(env, caller, NULL);
}

// TestControllerQuery - Destroy
extern "C" __declspec(dllexport) int __cdecl TestControllerQueryDestroy(int queryID, int* errId, int* errMsgLen)
{
	return DestroyTestControllerQuery(NULL, errId, errMsgLen, NULL, queryID);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerQueryDestroy(int queryID, int* errId, int* errMsgLen)
{
	return TestControllerQueryDestroy(queryID, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerQuery_jniTestControllerQueryDestroy(JNIEnv* env, jobject caller)
{
	return JDestroyTestControllerQuery(env, caller, NULL);
}

// TestControllerQuery - GetRowCount
extern "C" __declspec(dllexport) int __cdecl TestControllerQueryGetRowCount(int queryID, unsigned int* count, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, QUERY, queryID, STC_QUERY__GET_ROW_COUNT, ROW_COUNT_DESC, count, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerQueryGetRowCount(int queryID, unsigned int* count, int* errId, int* errMsgLen)
{
	return TestControllerQueryGetRowCount(queryID, count, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerQuery_jniTestControllerQueryGetRowCount(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, QUERY, STC_QUERY__GET_ROW_COUNT, ROW_COUNT_DESC, NULL);
}

// TestControllerQuery - GetColumnCount
extern "C" __declspec(dllexport) int __cdecl TestControllerQueryGetColumnCount(int queryID, unsigned int* count, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, QUERY, queryID, STC_QUERY__GET_COL_COUNT, COL_COUNT_DESC, count, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerQueryGetColumnCount(int queryID, unsigned int* count, int* errId, int* errMsgLen)
{
	return TestControllerQueryGetColumnCount(queryID, count, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerQuery_jniTestControllerQueryGetColumnCount(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, QUERY, STC_QUERY__GET_COL_COUNT, COL_COUNT_DESC, NULL);
}

// TestControllerQuery - GetColumnName
extern "C" __declspec(dllexport) int __cdecl TestControllerQueryGetColumnName(int queryId, int col, char* columnName, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, QUERY, queryId, STC_QUERY__GET_COL_NAME, COL_NAME_DESC, columnName, capacity, "I", COL_DESC, col);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerQueryGetColumnName(int queryId, int col, char* columnName, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return TestControllerQueryGetColumnName(queryId, col, columnName, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerQuery_jniTestControllerQueryGetColumnName(JNIEnv* env, jobject caller, jint col)
{
	return JStringTransaction(env, caller, NULL, QUERY, STC_QUERY__GET_COL_NAME, COL_NAME_DESC, 128, "I", COL_DESC, col);
}

// TestControllerQuery - GetCellAsInt
extern "C" __declspec(dllexport) int __cdecl TestControllerQueryGetCellAsInt(int queryId, int row, int col, int* cellValue, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, QUERY, queryId, STC_QUERY__GET_CELL_AS_INT, INT_VALUE_DESC, (unsigned int*)cellValue, "II", ROW_DESC, row, COL_DESC, col);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerQueryGetCellAsInt(int queryId, int row, int col, int* cellValue, int* errId, int* errMsgLen)
{
	return TestControllerQueryGetCellAsInt(queryId, row, col, cellValue, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerQuery_jniTestControllerQueryGetCellAsInt(JNIEnv* env, jobject caller, jint row, jint col)
{
	return JIntTransaction(env, caller, NULL, QUERY, STC_QUERY__GET_CELL_AS_INT, INT_VALUE_DESC, "II", ROW_DESC, row, COL_DESC, col);
}

// TestControllerQuery - GetCellAsIntWithDefault
extern "C" __declspec(dllexport) int __cdecl TestControllerQueryGetCellAsIntWithDefault(int queryId, int row, int col, int defaultValue, int* cellValue, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, QUERY, queryId, STC_QUERY__GET_CELL_AS_INT_WITH_DEFAULT, INT_VALUE_DESC, (unsigned int*)cellValue, "III", ROW_DESC, row, COL_DESC, col, DEFAULT_CELL_VALUE_DESC, defaultValue);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerQueryGetCellAsIntWithDefault(int queryId, int row, int col, int defaultValue, int* cellValue, int* errId, int* errMsgLen)
{
	return TestControllerQueryGetCellAsIntWithDefault(queryId, row, col, defaultValue, cellValue, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerQuery_jniTestControllerQueryGetCellAsIntWithDefault(JNIEnv* env, jobject caller, jint row, jint col, jint defaultValue)
{
	return JIntTransaction(env, caller, NULL, QUERY, STC_QUERY__GET_CELL_AS_INT_WITH_DEFAULT, INT_VALUE_DESC, "III", ROW_DESC, row, COL_DESC, col, DEFAULT_CELL_VALUE_DESC, defaultValue);
}

// TestControllerQuery - GetCellAsString
extern "C" __declspec(dllexport) int __cdecl TestControllerQueryGetCellAsString(int queryId, int row, int col, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, QUERY, queryId, STC_QUERY__GET_CELL_AS_STRING, STRING_VALUE_DESC, cellValue, capacity, "II", ROW_DESC, row, COL_DESC, col);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerQueryGetCellAsString(int queryId, int row, int col, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return TestControllerQueryGetCellAsString(queryId, row, col, cellValue, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerQuery_jniTestControllerQueryGetCellAsString(JNIEnv* env, jobject caller, jint row, jint col)
{
	return JStringTransaction(env, caller, NULL, QUERY, STC_QUERY__GET_CELL_AS_STRING, STRING_VALUE_DESC, 64, "II", ROW_DESC, row, COL_DESC, col);
}

// TestControllerQuery - GetCellAsStringWithDefault
extern "C" __declspec(dllexport) int __cdecl TestControllerQueryGetCellAsStringWithDefault(int queryId, int row, int col, char* defaultValue, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, QUERY, queryId, STC_QUERY__GET_CELL_AS_STRING_WITH_DEFAULT, STRING_VALUE_DESC, cellValue, capacity, "IIIZ", ROW_DESC, row, COL_DESC, col, TOLERATE_INDEX_OUT_OF_BOUNDS_DESC, 0, DEFAULT_CELL_VALUE_DESC, defaultValue);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerQueryGetCellAsStringWithDefault(int queryId, int row, int col, char* defaultValue, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return TestControllerQueryGetCellAsStringWithDefault(queryId, row, col, cellValue, defaultValue, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerQuery_jniTestControllerQueryGetCellAsStringWithDefault(JNIEnv* env, jobject caller, jint row, jint col, jstring jDefaultValue)
{
	return JStringTransaction(env, caller, NULL, QUERY, STC_QUERY__GET_CELL_AS_STRING_WITH_DEFAULT, STRING_VALUE_DESC, 64, "IIIZ", ROW_DESC, row, COL_DESC, col, TOLERATE_INDEX_OUT_OF_BOUNDS_DESC, 0, DEFAULT_CELL_VALUE_DESC, jDefaultValue);
}

// TestControllerQuery - GetCellAsFloat
extern "C" __declspec(dllexport) int __cdecl TestControllerQueryGetCellAsFloat(int queryId, int row, int col, float* cellValue, int* errId, int* errMsgLen)
{
	return FloatTransaction(NULL, errId, errMsgLen, NULL, QUERY, queryId, STC_QUERY__GET_CELL_AS_FLOAT, FLOAT_VALUE_DESC, cellValue, "II", ROW_DESC, row, COL_DESC, col);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerQueryGetCellAsFloat(int queryId, int row, int col, float* cellValue, int* errId, int* errMsgLen)
{
	return TestControllerQueryGetCellAsFloat(queryId, row, col, cellValue, errId, errMsgLen);
}
extern "C" JNIEXPORT jfloat JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerQuery_jniTestControllerQueryGetCellAsFloat(JNIEnv* env, jobject caller, jint row, jint col)
{
	return JFloatTransaction(env, caller, NULL, QUERY, STC_QUERY__GET_CELL_AS_FLOAT, FLOAT_VALUE_DESC, "II", ROW_DESC, row, COL_DESC, col);
}

// TestControllerQuery - GetCellAsFloatWithDefault
extern "C" __declspec(dllexport) int __cdecl TestControllerQueryGetCellAsFloatWithDefault(int queryId, int row, int col, float defaultValue, float* cellValue, int* errId, int* errMsgLen)
{
	return FloatTransaction(NULL, errId, errMsgLen, NULL, QUERY, queryId, STC_QUERY__GET_CELL_AS_FLOAT_WITH_DEFAULT, FLOAT_VALUE_DESC, cellValue, "IIF", ROW_DESC, row, COL_DESC, col, DEFAULT_CELL_VALUE_DESC, defaultValue);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerQueryGetCellAsFloatWithDefault(int queryId, int row, int col, float defaultValue, float* cellValue, int* errId, int* errMsgLen)
{
	return TestControllerQueryGetCellAsFloatWithDefault(queryId, row, col, defaultValue, cellValue, errId, errMsgLen);
}
extern "C" JNIEXPORT jfloat JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerQuery_jniTestControllerQueryGetCellAsFloatWithDefault(JNIEnv* env, jobject caller, jint row, jint col, jfloat defaultValue)
{
	return JFloatTransaction(env, caller, NULL, QUERY, STC_QUERY__GET_CELL_AS_FLOAT_WITH_DEFAULT, FLOAT_VALUE_DESC, "IIF", ROW_DESC, row, COL_DESC, col, DEFAULT_CELL_VALUE_DESC, defaultValue);
}

// TestControllerQuery - GetSerialisedResultSetSize
extern "C" __declspec(dllexport) int __cdecl TestControllerQueryGetSerialisedResultSetSize(int queryID, unsigned int* serialisedResultSetSize, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, QUERY, queryID, STC_QUERY__GET_SERIALISED_RESULTSET_SIZE, SERIALISED_QUERY_RESULTSET_SIZE_DESC, serialisedResultSetSize, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerQueryGetSerialisedResultSetSize(int queryID, unsigned int* serialisedResultSetSize, int* errId, int* errMsgLen)
{
	return TestControllerQueryGetSerialisedResultSetSize(queryID, serialisedResultSetSize, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerQuery_jniTestControllerQueryGetSerialisedResultSetSize(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, QUERY, STC_QUERY__GET_SERIALISED_RESULTSET_SIZE, SERIALISED_QUERY_RESULTSET_SIZE_DESC, NULL);
}

// TestControllerQuery - GetSerialisedResultSet
extern "C" __declspec(dllexport) int __cdecl TestControllerQueryGetSerialisedResultSet(int queryId, char* serialisedResultSet, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, QUERY, queryId, STC_QUERY__GET_SERIALISED_RESULTSET, SERIALISED_QUERY_RESULTSET_DESC, serialisedResultSet, capacity, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerQueryGetSerialisedResultSet(int queryId, char* serialisedResultSet, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return TestControllerQueryGetSerialisedResultSet(queryId, serialisedResultSet, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerQuery_jniTestControllerQueryGetSerialisedResultSet(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int queryId = 0;
	int errId = 0;
	int errMsgLen = 0;
	jstring jResultString = NULL;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, QUERY, queryId, STC_QUERY__GET_SERIALISED_RESULTSET, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryId)) == SUCCESS)
	{
		unsigned int size = 0;

		if ((rtn = TestControllerQueryGetSerialisedResultSetSize(queryId, &size, &errId, &errMsgLen)) == SUCCESS)
		{
			char* resultSet = (char*)malloc(sizeof(char) * (size = size + 1));

			logger->Log(NULL, LOG_DEBUG, 0, 0, &errId, &errMsgLen, myMethodDesc, "%s:[%d characters]", SERIALISED_QUERY_RESULTSET_SIZE_DESC, size - 1);

			if ((rtn = TestControllerQueryGetSerialisedResultSet(queryId, resultSet, &size, &errId, &errMsgLen)) == SUCCESS)
				rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, resultSet, &jResultString);

			free(resultSet);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jResultString;
}

// TestControllerQuery - GetJSONResultSetSize
extern "C" __declspec(dllexport) int __cdecl TestControllerQueryGetJSONResultSetSize(int queryID, unsigned int* jsonResultSetSize, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, QUERY, queryID, STC_QUERY__GET_JSON_RESULTSET_SIZE, JSON_QUERY_RESULTSET_SIZE_DESC, jsonResultSetSize, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerQueryGetJSONResultSetSize(int queryID, unsigned int* jsonResultSetSize, int* errId, int* errMsgLen)
{
	return TestControllerQueryGetJSONResultSetSize(queryID, jsonResultSetSize, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerQuery_jniTestControllerQueryGetJSONResultSetSize(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, QUERY, STC_QUERY__GET_JSON_RESULTSET_SIZE, JSON_QUERY_RESULTSET_SIZE_DESC, NULL);
}

// TestControllerQuery - GetJSONResultSet
extern "C" __declspec(dllexport) int __cdecl TestControllerQueryGetJSONResultSet(int queryId, char* jsonResultSet, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, QUERY, queryId, STC_QUERY__GET_JSON_RESULTSET, JSON_QUERY_RESULTSET_DESC, jsonResultSet, capacity, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerQueryGetJSONResultSet(int queryId, char* jsonResultSet, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return TestControllerQueryGetJSONResultSet(queryId, jsonResultSet, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerQuery_jniTestControllerQueryGetJSONResultSet(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int queryId = 0;
	int errId = 0;
	int errMsgLen = 0;
	jstring jResultString = NULL;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, QUERY, queryId, STC_QUERY__GET_JSON_RESULTSET, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryId)) == SUCCESS)
	{
		unsigned int size = 0;

		if ((rtn = TestControllerQueryGetJSONResultSetSize(queryId, &size, &errId, &errMsgLen)) == SUCCESS)
		{
			char* resultSet = (char*)malloc(sizeof(char) * (size = size + 1));

			logger->Log(NULL, LOG_DEBUG, 0, 0, &errId, &errMsgLen, myMethodDesc, "%s:[%d characters]", JSON_QUERY_RESULTSET_SIZE_DESC, size - 1);

			if ((rtn = TestControllerQueryGetJSONResultSet(queryId, resultSet, &size, &errId, &errMsgLen)) == SUCCESS)
				rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, resultSet, &jResultString);

			free(resultSet);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jResultString;
}

// TestControllerQuery - GetJSONGridResultSetSize
extern "C" __declspec(dllexport) int __cdecl TestControllerQueryGetJSONGridResultSetSize(int queryID, int includeTitles, int includeTypes, int includeData, unsigned int* jsonGridResultSetSize, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, QUERY, queryID, STC_QUERY__GET_JSON_GRID_RESULTSET_SIZE, JSON_QUERY_RESULTSET_SIZE_DESC, jsonGridResultSetSize, "III", INCLUDE_TITLES_DESC, includeTitles, INCLUDE_TYPES_DESC, includeTypes, INCLUDE_DATA_DESC, includeData);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerQueryGetJSONGridResultSetSize(int queryID, int includeTitles, int includeTypes, int includeData, unsigned int* jsonGridResultSetSize, int* errId, int* errMsgLen)
{
	return TestControllerQueryGetJSONGridResultSetSize(queryID, includeTitles, includeTypes, includeData, jsonGridResultSetSize, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerQuery_jniTestControllerQueryGetJSONGridResultSetSize(JNIEnv* env, jobject caller, jboolean includeTitles, jboolean includeTypes, jboolean includeData)
{
	return JIntTransaction(env, caller, NULL, QUERY, STC_QUERY__GET_JSON_GRID_RESULTSET_SIZE, JSON_QUERY_RESULTSET_SIZE_DESC, "III", INCLUDE_TITLES_DESC, includeTitles, INCLUDE_TYPES_DESC, includeTypes, INCLUDE_DATA_DESC, includeData);
}

// TestControllerQuery - GetJSONGridResultSet
extern "C" __declspec(dllexport) int __cdecl TestControllerQueryGetJSONGridResultSet(int queryId, int includeTitles, int includeTypes, int includeData, char* jsonGridResultSet, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, QUERY, queryId, STC_QUERY__GET_JSON_GRID_RESULTSET, JSON_QUERY_RESULTSET_DESC, jsonGridResultSet, capacity, "III", INCLUDE_TITLES_DESC, includeTitles, INCLUDE_TYPES_DESC, includeTypes, INCLUDE_DATA_DESC, includeData);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerQueryGetJSONGridResultSet(int queryId, int includeTitles, int includeTypes, int includeData, char* jsonGridResultSet, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return TestControllerQueryGetJSONGridResultSet(queryId, includeTitles, includeTypes, includeData, jsonGridResultSet, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerQuery_jniTestControllerQueryGetJSONGridResultSet(JNIEnv* env, jobject caller, jboolean includeTitles, jboolean includeTypes, jboolean includeData)
{
	int rtn = FAILURE;
	int queryId = 0;
	int errId = 0;
	int errMsgLen = 0;
	jstring jResultString = NULL;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, QUERY, queryId, STC_QUERY__GET_JSON_GRID_RESULTSET, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryId)) == SUCCESS)
	{
		unsigned int size = 0;

		if ((rtn = TestControllerQueryGetJSONGridResultSetSize(queryId, includeTitles, includeTypes, includeData, &size, &errId, &errMsgLen)) == SUCCESS)
		{
			char* resultSet = (char*)malloc(sizeof(char) * (size = size + 1));

			logger->Log(NULL, LOG_DEBUG, 0, 0, &errId, &errMsgLen, myMethodDesc, "%s:[%d characters]", JSON_QUERY_RESULTSET_SIZE_DESC, size - 1);

			if ((rtn = TestControllerQueryGetJSONGridResultSet(queryId, includeTitles, includeTypes, includeData, resultSet, &size, &errId, &errMsgLen)) == SUCCESS)
				rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, resultSet, &jResultString);

			free(resultSet);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jResultString;
}

// We don't need to make these 'FormattedResultSet' calls public at all in TestControllerQuery. They're exclusive to the new DatabaseQuery abstraction. 
/*
// TestControllerQuery - GetFormattedResultSetSize
extern "C" __declspec(dllexport) int __cdecl TestControllerQueryGetFormattedResultSetSize(int queryId, char* format, unsigned int* formattedResultSetSize, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, QUERY, queryId, STC_QUERY__GET_FORMATTED_RESULTSET_SIZE, FORMATTED_QUERY_RESULTSET_SIZE_DESC, formattedResultSetSize, "Z", FORMAT_DESC, format);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerQueryGetFormattedResultSetSize(int queryId, char* format, unsigned int* formattedResultSetSize, int* errId, int* errMsgLen)
{
	return TestControllerQueryGetFormattedResultSetSize(queryId, format, formattedResultSetSize, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerQuery_jniTestControllerQueryGetFormattedResultSetSize(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, QUERY, STC_QUERY__GET_FORMATTED_RESULTSET_SIZE, FORMATTED_QUERY_RESULTSET_SIZE_DESC, NULL);
}

// TestControllerQuery - GetFormattedResultSet
extern "C" __declspec(dllexport) int __cdecl TestControllerQueryGetFormattedResultSet(int queryId, char* format, char* formattedResultSet, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, QUERY, queryId, STC_QUERY__GET_FORMATTED_RESULTSET, FORMATTED_QUERY_RESULTSET_DESC, formattedResultSet, capacity, "Z", FORMAT_DESC, format);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerQueryGetFormattedResultSet(int queryId, char* format, char* formattedResultSet, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return TestControllerQueryGetFormattedResultSet(queryId, format, formattedResultSet, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerQuery_jniTestControllerQueryGetFormattedResultSet(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int queryId = 0;
	int errId = 0;
	int errMsgLen = 0;
	jstring jResultString = NULL;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, QUERY, queryId, STC_QUERY__GET_FORMATTED_RESULTSET, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &queryId)) == SUCCESS)
	{
		unsigned int size = 0;

		if ((rtn = TestControllerQueryGetFormattedResultSetSize(queryId, "json", &size, &errId, &errMsgLen)) == SUCCESS)
		{
			char* resultSet = (char*)malloc(sizeof(char) * (size = size + 1));

			logger->Log(NULL, LOG_DEBUG, 0, 0, &errId, &errMsgLen, myMethodDesc, "%s:[%d characters]", FORMATTED_QUERY_RESULTSET_SIZE_DESC, size - 1);

			if ((rtn = TestControllerQueryGetFormattedResultSet(queryId, "json", resultSet, &size, &errId, &errMsgLen)) == SUCCESS)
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
