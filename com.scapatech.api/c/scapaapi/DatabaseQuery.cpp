#include "scapaapi.hpp"

// DatabaseQueryResult - Create
extern "C" __declspec(dllexport) int __cdecl DatabaseQuery(int connectionId, int* queryId, char* sql, int update, int* errId, int* errMsgLen)
{
	return CreateDatabaseQueryResult(NULL, errId, errMsgLen, NULL, connectionId, queryId, sql, update==0);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseQuery(int connectionId, int* queryId, char* sql, int update, int* errId, int* errMsgLen)
{
	return DatabaseQuery(connectionId, queryId, sql, update, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseQueryResultSql_jniDatabaseQuery(JNIEnv* env, jobject caller)
{
	return JCreateDatabaseQueryResult(env, caller, NULL);
}

// DatabaseQueryResult - Refresh
extern "C" __declspec(dllexport) int __cdecl DatabaseQueryResultRefresh(int queryId, int* errId, int* errMsgLen)
{
	return RefreshDatabaseQueryResult(NULL, errId, errMsgLen, NULL, queryId);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseQueryResultRefresh(int queryId, int* errId, int* errMsgLen)
{
	return DatabaseQueryResultRefresh(queryId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseQueryResult_jniDatabaseQueryResultRefresh(JNIEnv* env, jobject caller)
{
	return JRefreshDatabaseQueryResult(env, caller, NULL);
}

// DatabaseQueryResult - Destroy
extern "C" __declspec(dllexport) int __cdecl DatabaseQueryResultDestroy(int queryId, int* errId, int* errMsgLen)
{
	return DestroyDatabaseQueryResult(NULL, errId, errMsgLen, NULL, queryId);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseQueryResultDestroy(int queryId, int* errId, int* errMsgLen)
{
	return DatabaseQueryResultDestroy(queryId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseQueryResult_jniDatabaseQueryResultDestroy(JNIEnv* env, jobject caller)
{
	return JDestroyDatabaseQueryResult(env, caller, NULL);
}

// DatabaseQueryResult - GetRowCount
extern "C" __declspec(dllexport) int __cdecl DatabaseQueryResultGetRowCount(int queryId, unsigned int* count, int* errId, int* errMsgLen)
{
	return GetDatabaseQueryResultRowCount(NULL, errId, errMsgLen, NULL, queryId, count);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseQueryResultGetRowCount(int queryId, unsigned int* count, int* errId, int* errMsgLen)
{
	return DatabaseQueryResultGetRowCount(queryId, count, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseQueryResult_jniDatabaseQueryResultGetRowCount(JNIEnv* env, jobject caller)
{
	return JGetDatabaseQueryResultRowCount(env, caller, NULL);
}

// DatabaseQueryResult - GetColumnCount
extern "C" __declspec(dllexport) int __cdecl DatabaseQueryResultGetColumnCount(int queryId, unsigned int* count, int* errId, int* errMsgLen)
{
	return GetDatabaseQueryResultColumnCount(NULL, errId, errMsgLen, NULL, queryId, count);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseQueryResultGetColumnCount(int queryId, unsigned int* count, int* errId, int* errMsgLen)
{
	return DatabaseQueryResultGetColumnCount(queryId, count, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseQueryResult_jniDatabaseQueryResultGetColumnCount(JNIEnv* env, jobject caller)
{
	return JGetDatabaseQueryResultColumnCount(env, caller, NULL);
}

// DatabaseQueryResult - GetColumnName
extern "C" __declspec(dllexport) int __cdecl DatabaseQueryResultGetColumnName(int queryId, int col, char* columnName, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return GetDatabaseQueryResultColumnName(NULL, errId, errMsgLen, NULL, queryId, col, columnName, capacity);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseQueryResultGetColumnName(int queryId, int col, char* columnName, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return DatabaseQueryResultGetColumnName(queryId, col, columnName, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseQueryResult_jniDatabaseQueryResultGetColumnName(JNIEnv* env, jobject caller, jint col)
{
	return JGetDatabaseQueryResultColumnName(env, caller, NULL, (int)col);
}

// DatabaseQuery - GetCellValue
extern "C" __declspec(dllexport) int __cdecl DatabaseQueryResultGetCellValue(int queryId, int row, int col, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return GetDatabaseQueryResultCellValue(NULL, errId, errMsgLen, NULL, queryId, row, col, cellValue, capacity);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseQueryResultGetCellValue(int queryId, int row, int col, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return DatabaseQueryResultGetCellValue(queryId, row, col, cellValue, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseQueryResult_jniDatabaseQueryResultGetCellValue(JNIEnv* env, jobject caller, jint row, jint col)
{
	return JGetDatabaseQueryResultCellValue(env, caller, NULL, (int)row, (int)col);
}

// DatabaseQuery - GetCellValueWithDefault
extern "C" __declspec(dllexport) int __cdecl DatabaseQueryResultGetCellValueWithDefault(int queryId, int row, int col, int indexOutOfBoundsTolerance, char* defaultValue, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return GetDatabaseQueryResultCellValueWithDefault(NULL, errId, errMsgLen, NULL, queryId, row, col, indexOutOfBoundsTolerance, defaultValue, cellValue, capacity);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseQueryResultGetCellValueWithDefault(int queryId, int row, int col, int indexOutOfBoundsTolerance, char* defaultValue, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return DatabaseQueryResultGetCellValueWithDefault(queryId, row, col, indexOutOfBoundsTolerance, defaultValue, cellValue, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseQueryResult_jniDatabaseQueryResultGetCellValueWithDefault(JNIEnv* env, jobject caller, jint row, jint col, jint indexOutOfBoundsTolerance, jstring jDefaultValue)
{
	return JGetDatabaseQueryResultCellValueWithDefault(env, caller, NULL, (int)row, (int)col, (int)indexOutOfBoundsTolerance, jDefaultValue);
}

// DatabaseQuery - GetResultSet
extern "C" __declspec(dllexport) int __cdecl DatabaseQueryResultGetFormatted(int queryId, char* format, char* resultSet, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return GetDatabaseQueryResultFormatted(NULL, errId, errMsgLen, NULL, queryId, format, resultSet, capacity);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseQueryResultGetFormatted(int queryId, char* format, char* resultSet, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return DatabaseQueryResultGetFormatted(queryId, format, resultSet, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseQueryResult_jniDatabaseQueryResultGetFormatted(JNIEnv* env, jobject caller, jstring jFormat)
{
	return JGetDatabaseQueryResultFormatted(env, caller, NULL, jFormat);
}

// DatabaseQuery - GetResultSetSize
extern "C" __declspec(dllexport) int __cdecl DatabaseQueryResultGetFormattedSize(int queryId, char* format, unsigned int* resultSetSize, int* errId, int* errMsgLen)
{
	return GetDatabaseQueryResultFormattedSize(NULL, errId, errMsgLen, NULL, queryId, format, resultSetSize);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseQueryResultGetFormattedSize(int queryId, char* format, unsigned int* resultSetSize, int* errId, int* errMsgLen)
{
	return DatabaseQueryResultGetFormattedSize(queryId, format, resultSetSize, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseQueryResult_jniDatabaseQueryResultGetFormattedSize(JNIEnv* env, jobject caller, jstring jFormat)
{
	return JGetDatabaseQueryResultFormattedSize(env, caller, NULL, jFormat);
}

// DatabaseQueryResult - GetUpdateCount
extern "C" __declspec(dllexport) int __cdecl DatabaseQueryResultGetUpdateCount(int queryId, unsigned int* count, int* errId, int* errMsgLen)
{
	return GetDatabaseQueryResultUpdateCount(NULL, errId, errMsgLen, NULL, queryId, count);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseQueryResultGetUpdateCount(int queryId, unsigned int* count, int* errId, int* errMsgLen)
{
	return DatabaseQueryResultGetUpdateCount(queryId, count, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseQueryResult_jniDatabaseQueryResultGetUpdateCount(JNIEnv* env, jobject caller)
{
	return JGetDatabaseQueryResultUpdateCount(env, caller, NULL);
}

// StppdbSegmentedTimingsQuery
extern "C" __declspec(dllexport) int __cdecl DatabaseQueryStppdbSegmentedTimings(int connectionId, int* queryId, char* runGuid, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames, int* errId, int* errMsgLen)
{
	return CreateStppdbSegmentedTimingsQuery(NULL, errId, errMsgLen, NULL, connectionId, queryId, runGuid, metrics, sectionsFilter, componentsFilter, timersFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmpties, showNames);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseQueryStppdbSegmentedTimings(int connectionId, int* queryId, char* runGuid, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames, int* errId, int* errMsgLen)
{
	return DatabaseQueryStppdbSegmentedTimings(connectionId, queryId, runGuid, metrics, sectionsFilter, componentsFilter, timersFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmpties, showNames, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseQueryResultStppdbSegmentedTimings_jniDatabaseQuery(JNIEnv* env, jobject caller)
{
	return JCreateStppdbSegmentedTimingsQuery(env, caller);
}

// StppdbPeriodicTimingsQuery
extern "C" __declspec(dllexport) int __cdecl DatabaseQueryStppdbPeriodicTimings(int connectionId, int* queryId, char* runGuid, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, int periodSize, int periodCount, long long maxTime, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames, int* errId, int* errMsgLen)
{
	return CreateStppdbPeriodicTimingsQuery(NULL, errId, errMsgLen, NULL, connectionId, queryId, runGuid, metrics, sectionsFilter, componentsFilter, timersFilter, periodSize, periodCount, maxTime, agentsFilter, iterationsFilter, showEmpties, showNames);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseQueryStppdbPeriodicTimings(int connectionId, int* queryId, char* runGuid, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, int periodSize, int periodCount, long long maxTime, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames, int* errId, int* errMsgLen)
{
	return DatabaseQueryStppdbPeriodicTimings(connectionId, queryId, runGuid, metrics, sectionsFilter, componentsFilter, timersFilter, periodSize, periodCount, maxTime, agentsFilter, iterationsFilter, showEmpties, showNames, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseQueryResultStppdbPeriodicTimings_jniDatabaseQuery(JNIEnv* env, jobject caller)
{
	return JCreateStppdbPeriodicTimingsQuery(env, caller);
}

// StppdbSegmentedSamplesQuery
extern "C" __declspec(dllexport) int __cdecl DatabaseQueryStppdbSegmentedSamples(int connectionId, int* queryId, char* runGuid, char* metricsFilter, char* sectionsFilter, char* componentsFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames, int* errId, int* errMsgLen)
{
	return CreateStppdbSegmentedSamplesQuery(NULL, errId, errMsgLen, NULL, connectionId, queryId, runGuid, metricsFilter, sectionsFilter, componentsFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmpties, showNames);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseQueryStppdbSegmentedSamples(int connectionId, int* queryId, char* runGuid, char* metricsFilter, char* sectionsFilter, char* componentsFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames, int* errId, int* errMsgLen)
{
	return DatabaseQueryStppdbSegmentedSamples(connectionId, queryId, runGuid, metricsFilter, sectionsFilter, componentsFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmpties, showNames, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseQueryResultStppdbSegmentedSamples_jniDatabaseQuery(JNIEnv* env, jobject caller)
{
	return JCreateStppdbSegmentedSamplesQuery(env, caller);
}

// StppdbPeriodicSamplesQuery
extern "C" __declspec(dllexport) int __cdecl DatabaseQueryStppdbPeriodicSamples(int connectionId, int* queryId, char* runGuid, char* metricsFilter, char* sectionsFilter, char* componentsFilter, int periodSize, int periodCount, long long maxTime, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames, int* errId, int* errMsgLen)
{
	return CreateStppdbPeriodicSamplesQuery(NULL, errId, errMsgLen, NULL, connectionId, queryId, runGuid, metricsFilter, sectionsFilter, componentsFilter, periodSize, periodCount, maxTime, agentsFilter, iterationsFilter, showEmpties, showNames);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseQueryStppdbPeriodicSamples(int connectionId, int* queryId, char* runGuid, char* metricsFilter, char* sectionsFilter, char* componentsFilter, int periodSize, int periodCount, long long maxTime, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames, int* errId, int* errMsgLen)
{
	return DatabaseQueryStppdbPeriodicSamples(connectionId, queryId, runGuid, metricsFilter, sectionsFilter, componentsFilter, periodSize, periodCount, maxTime, agentsFilter, iterationsFilter, showEmpties, showNames, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseQueryResultStppdbPeriodicSamples_jniDatabaseQuery(JNIEnv* env, jobject caller)
{
	return JCreateStppdbPeriodicSamplesQuery(env, caller);
}

