#include "scapaapi.hpp"

// TestController Database Connection - Create
extern "C" __declspec(dllexport) int __cdecl DatabaseConnectTestController(int testControllerId, int* connectionId, int* errId, int* errMsgLen)
{
	return CreateTestControllerDatabaseConnection(NULL, errId, errMsgLen, testControllerId, connectionId);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseConnectTestController(int testControllerId, int* connectionId, int* errId, int* errMsgLen)
{
	return DatabaseConnectTestController(testControllerId, connectionId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseConnectionTestController_jniDatabaseConnect(JNIEnv* env, jobject caller)
{
	return JCreateTestControllerDatabaseConnection(env, caller);
}

// STPPDB Connection - Create
extern "C" __declspec(dllexport) int __cdecl DatabaseConnectStppdbFile(int controllerId, int* connectionId, char* stppdbFilePath, int* errId, int* errMsgLen)
{
	return CreateStppdbFileDatabaseConnection(NULL, errId, errMsgLen, controllerId, connectionId, stppdbFilePath);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseConnectStppdbFile(int controllerId, int* connectionId, char* stppdbFilePath, int* errId, int* errMsgLen)
{
	return DatabaseConnectStppdbFile(controllerId, connectionId, stppdbFilePath, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseConnectionStppdbFile_jniDatabaseConnect(JNIEnv* env, jobject caller)
{
	return JCreateStppdbFileDatabaseConnection(env, caller);
}

// Project/Snapshot Database Connection - Create
extern "C" __declspec(dllexport) int __cdecl DatabaseConnectProjectSnapshot(int controllerId, int* connectionId, char* projectName, char* snapshotId, int* errId, int* errMsgLen)
{
	return CreateProjectSnapshotDatabaseConnection(NULL, errId, errMsgLen, controllerId, connectionId, projectName, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseConnectProjectSnapshot(int controllerId, int* connectionId, char* projectName, char* snapshotId, int* errId, int* errMsgLen)
{
	return DatabaseConnectProjectSnapshot(controllerId, connectionId, projectName, snapshotId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseConnectionProjectSnapshot_jniDatabaseConnect(JNIEnv* env, jobject caller)
{
	return JCreateProjectSnapshotDatabaseConnection(env, caller);
}

// Project/Test Database Connection - Create
extern "C" __declspec(dllexport) int __cdecl DatabaseConnectProjectTest(int controllerId, int* connectionId, char* projectName, char* testId, int* errId, int* errMsgLen)
{
	return CreateProjectTestDatabaseConnection(NULL, errId, errMsgLen, controllerId, connectionId, projectName, testId);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseConnectProjectTest(int controllerId, int* connectionId, char* projectName, char* testId, int* errId, int* errMsgLen)
{
	return DatabaseConnectProjectTest(controllerId, connectionId, projectName, testId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseConnectionProjectTest_jniDatabaseConnect(JNIEnv* env, jobject caller)
{
	return JCreateProjectTestDatabaseConnection(env, caller);
}

// Project/Results-Database Connection - Create
extern "C" __declspec(dllexport) int __cdecl DatabaseConnectProjectResultsDb(int controllerId, int* connectionId, char* projectName, char* resultsDbId, int* errId, int* errMsgLen)
{
	return CreateProjectResultsDatabaseConnection(NULL, errId, errMsgLen, controllerId, connectionId, projectName, resultsDbId);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseConnectProjectResultsDb(int controllerId, int* connectionId, char* projectName, char* resultsDbId, int* errId, int* errMsgLen)
{
	return DatabaseConnectProjectResultsDb(controllerId, connectionId, projectName, resultsDbId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseConnectionProjectResultsDb_jniDatabaseConnect(JNIEnv* env, jobject caller)
{
	return JCreateProjectResultsDatabaseConnection(env, caller);
}

// Project Database Connection - Create
extern "C" __declspec(dllexport) int __cdecl DatabaseConnectProject(int controllerId, int* connectionId, char* projectName, int* errId, int* errMsgLen)
{
	return CreateProjectDatabaseConnection(NULL, errId, errMsgLen, controllerId, connectionId, projectName);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseConnectProject(int controllerId, int* connectionId, char* projectName, int* errId, int* errMsgLen)
{
	return DatabaseConnectProject(controllerId, connectionId, projectName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseConnectionProject_jniDatabaseConnect(JNIEnv* env, jobject caller)
{
	return JCreateProjectDatabaseConnection(env, caller);
}

// DatabaseConnection - Destroy
extern "C" __declspec(dllexport) int __cdecl DatabaseDisconnect(int connectionId, int* errId, int* errMsgLen)
{
	return DestroyDatabaseConnection(NULL, errId, errMsgLen, NULL, connectionId);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseDisconnect(int connectionId, int* errId, int* errMsgLen)
{
	return DatabaseDisconnect(connectionId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseConnection_jniDatabaseDisconnect(JNIEnv* env, jobject caller)
{
	return JDestroyDatabaseConnection(env, caller);
}

// DatabaseConnection - Update
extern "C" __declspec(dllexport) int __cdecl DatabaseUpdate(int connectionId, char* sql, int* errId, int* errMsgLen)
{
	return UpdateDatabase(NULL, errId, errMsgLen, NULL, connectionId, sql);
}
extern "C" __declspec(dllexport) int __stdcall StdDatabaseUpdate(int connectionId, char* sql, int* errId, int* errMsgLen)
{
	return DatabaseUpdate(connectionId, sql, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiDatabaseConnection_jniDatabaseUpdate(JNIEnv* env, jobject caller, jstring jSql)
{
	return JUpdateDatabase(env, caller, jSql);
}

