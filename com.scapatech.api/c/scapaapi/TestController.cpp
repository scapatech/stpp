#include "scapaapi.hpp"

// TestController Create
extern "C" __declspec(dllexport) int __cdecl TestControllerCreate(int controllerID, int* testID, int* errId, int* errMsgLen)
{
	return CreateTestController(NULL, errId, errMsgLen, NULL, controllerID, SC__CREATE_TESTCONTROLLER, 0, testID);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerCreate(int controllerID, int* testID, int* errId, int* errMsgLen)
{
	return TestControllerCreate(controllerID, testID, errId, errMsgLen);
}
extern "C" __declspec(dllexport) int __cdecl TestControllerCreateInProc(int controllerID, int* testID, int* errId, int* errMsgLen)
{
	return CreateTestController(NULL, errId, errMsgLen, NULL, controllerID, SC__CREATE_TESTCONTROLLER_INPROC, 0, testID);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerCreateInProc(int controllerID, int* testID, int* errId, int* errMsgLen)
{
	return TestControllerCreateInProc(controllerID, testID, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerCreate(JNIEnv* env, jobject caller, jboolean inproc)
{
	return JCreateTestController(env, caller, inproc ? SC__CREATE_TESTCONTROLLER_INPROC : SC__CREATE_TESTCONTROLLER, 0);
}

// TestController Connect
extern "C" __declspec(dllexport) int __cdecl TestControllerConnect(int controllerID, int testControllerPort, int* testID, int* errId, int* errMsgLen)
{
	return CreateTestController(NULL, errId, errMsgLen, NULL, controllerID, SC__CONNECT_TESTCONTROLLER_USING_PORT, testControllerPort, testID);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerConnect(int controllerID, int testControllerPort, int* testID, int* errId, int* errMsgLen)
{
	return TestControllerConnect(controllerID, testControllerPort, testID, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerConnect(JNIEnv* env, jobject caller, jint testControllerPort)
{
	return JCreateTestController(env, caller, SC__CONNECT_TESTCONTROLLER_USING_PORT, (int)testControllerPort);
}

// TestController Log
extern "C" __declspec(dllexport) int __cdecl TestControllerLog(int testControllerId, char* msg, int type, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__LOG, "ZI", LOG_MSG_DESC, msg, LOG_TYPE_DESC, type);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerLog(int testControllerId, char* msg, int type, int* errId, int* errMsgLen)
{
	return TestControllerLog(testControllerId, msg, type, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerLog(JNIEnv* env, jobject caller, jstring jMsg, jint jType)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__LOG, "ZI", LOG_MSG_DESC, jMsg, LOG_TYPE_DESC, jType);
}

// TestController Get TestDefinition
extern "C" __declspec(dllexport) int __cdecl TestControllerGetTestDefinition(int testControllerId, char* testDefinition, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__GET_TEST_DEFINITION, TEST_DEFINITION_DESC, testDefinition, capacity, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerGetTestDefinition(int testControllerId, char* testDefinition, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return TestControllerGetTestDefinition(testControllerId, testDefinition, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerGetTestDefinition(JNIEnv* env, jobject caller)
{
	return JStringTransaction(env, caller, NULL, TEST_CONTROLLER, STC__GET_TEST_DEFINITION, TEST_DEFINITION_DESC, 4098, NULL);
}

// TestController Set TestDefinition
extern "C" __declspec(dllexport) int __cdecl TestControllerSetTestDefinition(int testControllerId, char* testDefinition, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__SET_TEST_DEFINITION, "Z", TEST_DEFINITION_DESC, testDefinition);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerSetTestDefinition(int testControllerId, char* testDefinition, int* errId, int* errMsgLen)
{
	return TestControllerSetTestDefinition(testControllerId, testDefinition, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerSetTestDefinition(JNIEnv* env, jobject caller, jstring jTestDefinition)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__SET_TEST_DEFINITION, "Z", TEST_DEFINITION_DESC, jTestDefinition);
}

// TestController - Set Results Database (STPPDB) path
extern "C" __declspec(dllexport) int __cdecl TestControllerConfigureSetResultsDatabasePath(int testControllerId, char* path, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__SET_RESULTS_DATABASE_PATH, "Z", RESULT_PATH_DESC, path);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerConfigureSetResultsDatabasePath(int testControllerId, char* path, int* errId, int* errMsgLen)
{
	return TestControllerConfigureSetResultsDatabasePath(testControllerId, path, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerConfigureSetResultsDatabasePath(JNIEnv* env, jobject caller, jstring jPath)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__SET_RESULTS_DATABASE_PATH, "Z", RESULT_PATH_DESC, jPath);
}

// TestController Set Project-SnapshotId
extern "C" __declspec(dllexport) int __cdecl TestControllerConfigureSetProjectSnapshotId(int testControllerID, char* projectName, char* snapshotId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerID, STC__SET_RESULTS_DATABASE_SNAPSHOT, "ZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerConfigureSetProjectSnapshotId(int testControllerID, char* projectName, char* snapshotId, int* errId, int* errMsgLen)
{
	return TestControllerConfigureSetProjectSnapshotId(testControllerID, projectName, snapshotId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerConfigureSetProjectSnapshotId(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__SET_RESULTS_DATABASE_SNAPSHOT, "ZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId);
}

// TestController Set Project-TestId
extern "C" __declspec(dllexport) int __cdecl TestControllerConfigureSetProjectTestId(int testControllerID, char* projectName, char* testId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerID, STC__SET_RESULTS_DATABASE_TEST, "ZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerConfigureSetProjectTestId(int testControllerID, char* projectName, char* testId, int* errId, int* errMsgLen)
{
	return TestControllerConfigureSetProjectTestId(testControllerID, projectName, testId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerConfigureSetProjectTestId(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__SET_RESULTS_DATABASE_TEST, "ZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId);
}

// TestController Set Project-Info
extern "C" __declspec(dllexport) int __cdecl TestControllerConfigureSetProjectInfo(int testControllerID, char* projectName, char* snapshotId, char* snapshotName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerID, STC__SET_PROJECT_INFO, "ZZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId, SNAPSHOT_NAME_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerConfigureSetProjectInfo(int testControllerID, char* projectName, char* snapshotId, char* snapshotName, int* errId, int* errMsgLen)
{
	return TestControllerConfigureSetProjectInfo(testControllerID, projectName, snapshotId, snapshotName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerConfigureSetProjectInfo(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId, jstring jSnapshotName)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__SET_PROJECT_INFO, "ZZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId, SNAPSHOT_NAME_DESC, jSnapshotName);
}

// TestController Get ProjectName
extern "C" __declspec(dllexport) int __cdecl TestControllerGetProjectName(int testControllerId, char* project, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__GET_RESULTS_DATABASE_PROJECT, PROJECT_NAME_DESC, project, capacity, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerGetProjectName(int testControllerId, char* project, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return TestControllerGetProjectName(testControllerId, project, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerGetProjectName(JNIEnv* env, jobject caller)
{
	return JStringTransaction(env, caller, NULL, TEST_CONTROLLER, STC__GET_RESULTS_DATABASE_PROJECT, PROJECT_NAME_DESC, 128, NULL);
}

// TestController Get Project-TestId
extern "C" __declspec(dllexport) int __cdecl TestControllerGetProjectTestId(int testControllerId, char* test, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__GET_RESULTS_DATABASE_TEST, TEST_ID_DESC, test, capacity, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerGetProjectTestId(int testControllerId, char* test, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return TestControllerGetProjectTestId(testControllerId, test, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerGetProjectTestId(JNIEnv* env, jobject caller)
{
	return JStringTransaction(env, caller, NULL, TEST_CONTROLLER, STC__GET_RESULTS_DATABASE_TEST, TEST_ID_DESC, 128, NULL);
}

// TestController Get Project-ResultsDatabaseId
extern "C" __declspec(dllexport) int __cdecl TestControllerGetProjectResultsDatabaseId(int testControllerId, char* resultsDatabaseId, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__GET_RESULTS_DATABASE_ID, STPPDB_ID_DESC, resultsDatabaseId, capacity, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerGetProjectResultsDatabaseId(int testControllerId, char* resultsDatabaseId, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return TestControllerGetProjectResultsDatabaseId(testControllerId, resultsDatabaseId, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerGetProjectResultsDatabaseId(JNIEnv* env, jobject caller)
{
	return JStringTransaction(env, caller, NULL, TEST_CONTROLLER, STC__GET_RESULTS_DATABASE_ID, STPPDB_ID_DESC, 33, NULL);
}

// TestController Configure From STPPDB
extern "C" __declspec(dllexport) int __cdecl TestControllerConfigureFromSTPPDB(int testControllerId, char* stppdbPath, int readOnly, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, readOnly ? STC__CONFIGURE_FROM_STPPDB_READONLY : STC__CONFIGURE_FROM_STPPDB, "Z", RESULT_PATH_DESC, stppdbPath);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerConfigureFromSTPPDB(int testControllerId, char* stppdbPath, int readOnly, int* errId, int* errMsgLen)
{
	return TestControllerConfigureFromSTPPDB(testControllerId, stppdbPath, readOnly, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerConfigureFromSTPPDB(JNIEnv* env, jobject caller, jstring jStppdbFilePath, jboolean readOnly)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, readOnly ? STC__CONFIGURE_FROM_STPPDB_READONLY : STC__CONFIGURE_FROM_STPPDB, "Z", RESULT_PATH_DESC, jStppdbFilePath);
}

// TestController Get TestName
extern "C" __declspec(dllexport) int __cdecl TestControllerGetTestName(int testControllerId, char* testName, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__GET_NAME, TEST_NAME_DESC, testName, capacity, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerGetTestName(int testControllerId, char* testName, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return TestControllerGetTestName(testControllerId, testName, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerGetTestName(JNIEnv* env, jobject caller)
{
	return JStringTransaction(env, caller, NULL, TEST_CONTROLLER, STC__GET_NAME, TEST_NAME_DESC, 128, NULL);
}

// TestController Configure - Set TestName
extern "C" __declspec(dllexport) int __cdecl TestControllerConfigureSetTestName(int testControllerId, char* testName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__SET_NAME, "Z", TEST_NAME_DESC, testName);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerConfigureSetTestName(int testControllerId, char* testName, int* errId, int* errMsgLen)
{
	return TestControllerConfigureSetTestName(testControllerId, testName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerConfigureSetTestName(JNIEnv* env, jobject caller, jstring jTestName)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__SET_NAME, "Z", TEST_NAME_DESC, jTestName);
}

// TestController Configure - Set InitialisationConcurrency
extern "C" __declspec(dllexport) int __cdecl TestControllerConfigureSetInitialisationConcurrency(int testControllerId, int initialisationConcurrency, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__SET_INITIALISATION_CONCURRENCY, "I", INITIALISATION_CONCURRENCY_DESC, initialisationConcurrency);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerConfigureSetInitialisationConcurrency(int testControllerId, int initialisationConcurrency, int* errId, int* errMsgLen)
{
	return TestControllerConfigureSetInitialisationConcurrency(testControllerId, initialisationConcurrency, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerConfigureSetInitialisationConcurrency(JNIEnv* env, jobject caller, jint jInitialisationConcurrency)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__SET_INITIALISATION_CONCURRENCY, "I", INITIALISATION_CONCURRENCY_DESC, jInitialisationConcurrency);
}

// TestController Configure - Set FinalisationConcurrency
extern "C" __declspec(dllexport) int __cdecl TestControllerConfigureSetFinalisationConcurrency(int testControllerId, int finalisationConcurrency, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__SET_FINALISATION_CONCURRENCY, "I", FINALISATION_CONCURRENCY_DESC, finalisationConcurrency);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerConfigureSetFinalisationConcurrency(int testControllerId, int finalisationConcurrency, int* errId, int* errMsgLen)
{
	return TestControllerConfigureSetFinalisationConcurrency(testControllerId, finalisationConcurrency, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerConfigureSetFinalisationConcurrency(JNIEnv* env, jobject caller, jint jFinalisationConcurrency)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__SET_FINALISATION_CONCURRENCY, "I", FINALISATION_CONCURRENCY_DESC, jFinalisationConcurrency);
}


// TestController Configure - Set Engine Distribution
extern "C" __declspec(dllexport) int __cdecl TestControllerConfigureSetEngineDistribution(int testControllerID, char* distribution, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerID, STC__SET_ENGINE_DISTRIBUTION, "Z", ENGINE_DISTRIBUTION_DESC, distribution);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerConfigureSetEngineDistribution(int testControllerID, char* distribution, int* errId, int* errMsgLen)
{
	return TestControllerConfigureSetEngineDistribution(testControllerID, distribution, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerConfigureSetEngineDistribution(JNIEnv* env, jobject caller, jstring jEngineDistribution)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__SET_ENGINE_DISTRIBUTION, "Z", ENGINE_DISTRIBUTION_DESC, jEngineDistribution);
}


// TestController Configure - Set Instance Host
extern "C" __declspec(dllexport) int __cdecl TestControllerConfigureEngineSetInstanceHost(int testControllerId, char* hostname, char* protocol, int port, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__SET_ENGINE_INSTANCE_HOST, "ZZI", ENGINE_CONTROLLER_HOST_DESC, hostname, ENGINE_PROTOCOL_DESC, protocol, ENGINE_PORT_DESC, port);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerConfigureEngineSetInstanceHost(int testControllerId, char* hostname, char* protocol, int port, int* errId, int* errMsgLen)
{
	return TestControllerConfigureEngineSetInstanceHost(testControllerId, hostname, protocol, port, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerConfigureEngineSetInstanceHost(JNIEnv* env, jobject caller, jstring jHostname, jstring jProtocol, jint jPort)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__SET_ENGINE_INSTANCE_HOST, "ZZI", ENGINE_CONTROLLER_HOST_DESC, jHostname, ENGINE_PROTOCOL_DESC, jProtocol, ENGINE_PORT_DESC, jPort);
}


// TestController Configure - Add Agent Host
extern "C" __declspec(dllexport) int __cdecl TestControllerConfigureEngineAddAgentHost(int testControllerId, char* hostname, char* protocol, int port, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__ADD_ENGINE_MACHINE_HOST, "ZZI", ENGINE_AGENT_HOST_DESC, hostname, ENGINE_PROTOCOL_DESC, protocol, ENGINE_PORT_DESC, port);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerConfigureEngineAddAgentHost(int testControllerId, char* hostname, char* protocol, int port, int* errId, int* errMsgLen)
{
	return TestControllerConfigureEngineAddAgentHost(testControllerId, hostname, protocol, port, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerConfigureEngineAddAgentHost(JNIEnv* env, jobject caller, jstring jHostname, jstring jProtocol, jint jPort)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__ADD_ENGINE_MACHINE_HOST, "ZZI", ENGINE_AGENT_HOST_DESC, jHostname, ENGINE_PROTOCOL_DESC, jProtocol, ENGINE_PORT_DESC, jPort);
}

// TestController Configure - Set Multi-Process or Multi-Threaded
extern "C" __declspec(dllexport) int __cdecl TestControllerConfigureEngineSetMultiProcess(int testControllerId, int multiProcess, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__SET_ENGINE_MULTIPROCESS, "I", ENGINE_MULTPROCESS_DESC, multiProcess);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerConfigureEngineSetMultiProcess(int testControllerId, int multiProcess, int* errId, int* errMsgLen)
{
	return  TestControllerConfigureEngineSetMultiProcess(testControllerId, multiProcess, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerConfigureEngineSetMultiProcess(JNIEnv* env, jobject caller, jboolean multiProcess)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__SET_ENGINE_MULTIPROCESS, "I", ENGINE_MULTPROCESS_DESC, multiProcess);
}

// TestController Configure Engine - Clear Agent Hosts
extern "C" __declspec(dllexport) int __cdecl TestControllerConfigureEngineClearAgentHosts(int testControllerId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__CLEAR_ENGINE_MACHINE_HOSTS, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerConfigureEngineClearAgentHosts(int testControllerId, int* errId, int* errMsgLen)
{
	return TestControllerConfigureEngineClearAgentHosts(testControllerId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerConfigureEngineClearAgentHosts(JNIEnv* env, jobject caller)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__CLEAR_ENGINE_MACHINE_HOSTS, NULL);
}

// TestController - Get TestComponentNames
extern "C" __declspec(dllexport) int __cdecl TestControllerGetTestComponentNames(int testControllerId, char* testComponentNames, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__GET_TESTCOMPONENT_NAMES, TESTCOMPONENT_NAMES_DESC, testComponentNames, capacity, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerGetTestComponentNames(int testControllerId, char* testComponentNames, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return TestControllerGetTestComponentNames(testControllerId, testComponentNames, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerGetTestComponentNames(JNIEnv* env, jobject caller)
{
	return JStringTransaction(env, caller, NULL, TEST_CONTROLLER, STC__GET_TESTCOMPONENT_NAMES, TESTCOMPONENT_NAMES_DESC, 256, NULL);
}

// TestController Get RunGuid
extern "C" __declspec(dllexport) int __cdecl TestControllerGetRunGuid(int testControllerId, char* runGuid, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__GET_RUNGUID, RUN_GUID_DESC, runGuid, capacity, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerGetRunGuid(int testControllerId, char* runGuid, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return TestControllerGetRunGuid(testControllerId, runGuid, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerGetRunGuid(JNIEnv* env, jobject caller)
{
	return JStringTransaction(env, caller, NULL, TEST_CONTROLLER, STC__GET_RUNGUID, RUN_GUID_DESC, 16, NULL);
}

// TestController Configure - Set RunGuid
extern "C" __declspec(dllexport) int __cdecl TestControllerConfigureSetRunGuid(int testControllerId, char* runGuid, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__SET_RUNGUID, "Z", RUN_GUID_DESC, runGuid);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerConfigureSetRunGuid(int testControllerId, char* runGuid, int* errId, int* errMsgLen)
{
	return TestControllerConfigureSetRunGuid(testControllerId, runGuid, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerConfigureSetRunGuid(JNIEnv* env, jobject caller, jstring jRunGuid)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__SET_RUNGUID, "Z", RUN_GUID_DESC, jRunGuid);
}

// TestController Get Parent RunGuid
extern "C" __declspec(dllexport) int __cdecl TestControllerGetParentRunGuid(int testControllerId, char* parentRunGuid, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__GET_PARENT_RUNGUID, PARENT_RUN_GUID_DESC, parentRunGuid, capacity, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerGetParentRunGuid(int testControllerId, char* parentRunGuid, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return TestControllerGetParentRunGuid(testControllerId, parentRunGuid, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerGetParentRunGuid(JNIEnv* env, jobject caller)
{
	return JStringTransaction(env, caller, NULL, TEST_CONTROLLER, STC__GET_PARENT_RUNGUID, PARENT_RUN_GUID_DESC, 16, NULL);
}

// TestController Configure - Set Parent RunGuid
extern "C" __declspec(dllexport) int __cdecl TestControllerConfigureSetParentRunGuid(int testControllerId, char* parentRunGuid, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__SET_PARENT_RUNGUID, "Z", PARENT_RUN_GUID_DESC, parentRunGuid);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerConfigureSetParentRunGuid(int testControllerId, char* parentRunGuid, int* errId, int* errMsgLen)
{
	return TestControllerConfigureSetParentRunGuid(testControllerId, parentRunGuid, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerConfigureSetParentRunGuid(JNIEnv* env, jobject caller, jstring jParentRunGuid)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__SET_PARENT_RUNGUID, "Z", PARENT_RUN_GUID_DESC, jParentRunGuid);
}

// TestController Start Test
extern "C" __declspec(dllexport) int __cdecl TestControllerStartTest(int testControllerId, int* errId, int* errMsgLen)
{
	int result;
	EnterCriticalSection(&testStartSerialiser);
	result = VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__START_TEST, NULL);
	LeaveCriticalSection(&testStartSerialiser);
	return result;
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerStartTest(int testControllerId, int* errId, int* errMsgLen)
{
	return TestControllerStartTest(testControllerId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerStartTest(JNIEnv* env, jobject caller)
{
	jint result;
	EnterCriticalSection(&testStartSerialiser);
	result = JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__START_TEST, NULL);
	LeaveCriticalSection(&testStartSerialiser);
	return result;
}

// TestController Stop Test
extern "C" __declspec(dllexport) int __cdecl TestControllerStopTest(int testControllerId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__STOP_TEST, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerStopTest(int testControllerId, int* errId, int* errMsgLen)
{
	return TestControllerStopTest(testControllerId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerStopTest(JNIEnv* env, jobject caller)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__STOP_TEST, NULL);
}


// TestController Wait For Test Initialisation
extern "C" __declspec(dllexport) int __cdecl TestControllerWaitForInitialisation(int testControllerId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__WAIT_INITIALISATION, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerWaitForInitialisation(int testControllerId, int* errId, int* errMsgLen)
{
	return TestControllerWaitForInitialisation(testControllerId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerWaitForInitialisation(JNIEnv* env, jobject caller)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__WAIT_INITIALISATION, NULL);
}

// TestController Wait For TestStopRequested
extern "C" __declspec(dllexport) int __cdecl TestControllerWaitForStopRequested(int testControllerId, int timeout, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__WAIT_STOP_REQUESTED, "I", TIMEOUT_DESC, timeout);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerWaitForStopRequested(int testControllerId, int timeout, int* errId, int* errMsgLen)
{
	return TestControllerWaitForStopRequested(testControllerId, timeout, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerWaitForStopRequested(JNIEnv* env, jobject caller, jint jTimeout)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__WAIT_STOP_REQUESTED, "I", TIMEOUT_DESC, jTimeout);
}

// TestController Wait For TestStopCompleted
extern "C" __declspec(dllexport) int __cdecl TestControllerWaitForStopCompleted(int testControllerId, int timeout, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__WAIT_STOP_COMPLETED, "I", TIMEOUT_DESC, timeout);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerWaitForStopCompleted(int testControllerId, int timeout, int* errId, int* errMsgLen)
{
	return TestControllerWaitForStopCompleted(testControllerId, timeout, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerWaitForStopCompleted(JNIEnv* env, jobject caller, jint jTimeout)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__WAIT_STOP_COMPLETED, "I", TIMEOUT_DESC, jTimeout);
}

// TestController Wait For Test Finalisation
extern "C" __declspec(dllexport) int __cdecl TestControllerWaitForFinalisation(int testControllerId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__WAIT_FINALISATION, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerWaitForFinalisation(int testControllerId, int* errId, int* errMsgLen)
{
	return TestControllerWaitForFinalisation(testControllerId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerWaitForFinalisation(JNIEnv* env, jobject caller)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__WAIT_FINALISATION, NULL);
}

/*
// TestControllerConfigureTelegrafWriter
extern "C" __declspec(dllexport) int __cdecl TestControllerConfigureTelegrafWriter(int testControllerId, char* telegrafConfig, int period, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__CONFIGURE_TELEGRAF_WRITER, "ZI", TELEGRAF_CONFIG_DESC, telegrafConfig, PERIOD_DESC, period);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerConfigureTelegrafWriter(int testControllerId, char* telegrafConfig, int period, int* errId, int* errMsgLen)
{
	return TestControllerConfigureTelegrafWriter(testControllerId, telegrafConfig, period, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerConfigureTelegrafWriter(JNIEnv* env, jobject caller, jstring jTelegrafConfig, jint jPeriod)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__CONFIGURE_TELEGRAF_WRITER, "ZI", TELEGRAF_CONFIG_DESC, jTelegrafConfig, PERIOD_DESC, jPeriod);
}
*/

// TestController Run ControlSequence
extern "C" __declspec(dllexport) int __cdecl TestControllerRunControlSequence(int testControllerId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__RUN_CONTROLSEQUENCE, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerRunControlSequence(int testControllerId, int* errId, int* errMsgLen)
{
	return TestControllerRunControlSequence(testControllerId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerRunControlSequence(JNIEnv* env, jobject caller)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__RUN_CONTROLSEQUENCE, NULL);
}

// TestController SegmentStart
extern "C" __declspec(dllexport) int __cdecl TestControllerSegmentStart(int testControllerId, char* segmentName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__START_SEGMENT, "Z", SEGMENT_NAME_DESC, segmentName);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerSegmentStart(int testControllerId, char* segmentName, int* errId, int* errMsgLen)
{
	return TestControllerSegmentStart(testControllerId, segmentName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniSegmentStart(JNIEnv* env, jobject caller, jstring jSegmentName)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__START_SEGMENT, "Z", SEGMENT_NAME_DESC, jSegmentName);
}

// TestController SegmentFinish
extern "C" __declspec(dllexport) int __cdecl TestControllerSegmentFinish(int testControllerId, char* segmentName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__FINISH_SEGMENT, "Z", SEGMENT_NAME_DESC, segmentName);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerSegmentFinish(int testControllerId, char* segmentName, int* errId, int* errMsgLen)
{
	return TestControllerSegmentFinish(testControllerId, segmentName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniSegmentFinish(JNIEnv* env, jobject caller, jstring jSegmentName)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__FINISH_SEGMENT, "Z", SEGMENT_NAME_DESC, jSegmentName);
}

// TestController - Get Results Database (STPPDB) path
extern "C" __declspec(dllexport) int __cdecl TestControllerGetResultsDatabasePath(int testControllerId, char* path, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC__GET_RESULTS_DATABASE_PATH, RESULT_PATH_DESC, path, capacity, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerGetResultsDatabasePath(int testControllerId, char* path, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return TestControllerGetResultsDatabasePath(testControllerId, path, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerGetResultsDatabasePath(JNIEnv* env, jobject caller)
{
	return JStringTransaction(env, caller, NULL, TEST_CONTROLLER, STC__GET_RESULTS_DATABASE_PATH, RESULT_PATH_DESC, MAX_PATH, NULL);
}

// TestController - Run update sql against STPPDB
extern "C" __declspec(dllexport) int __cdecl TestControllerUpdateResultsDatabase(int testControllerId, char* sql, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC_STPPDB__UPDATE, "Z", SQL_STATEMENT_DESC, sql);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerUpdateResultsDatabase(int testControllerId, char* sql, int* errId, int* errMsgLen)
{
	return TestControllerUpdateResultsDatabase(testControllerId, sql, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerUpdateResultsDatabase(JNIEnv* env, jobject caller, jstring jSql)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC_STPPDB__UPDATE, "Z", SQL_STATEMENT_DESC, jSql);
}

// TestTestController - SetLogLevel
extern "C" __declspec(dllexport) int __cdecl TestControllerSetLogLevel(int id, int logLevel, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, id, STC__SET_LOG_LEVEL, "I", LOG_LEVEL_DESC, logLevel);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerSetLogLevel(int id, int logLevel, int* errId, int* errMsgLen)
{
	return TestControllerSetLogLevel(id, logLevel, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerSetLogLevel(JNIEnv* env, jobject caller, jint jLogLevel)
{
	return JVoidTransaction(env, caller, NULL, TEST_CONTROLLER, STC__SET_LOG_LEVEL, "I", LOG_LEVEL_DESC, jLogLevel);
}

// TestController - GetLogLevel
extern "C" __declspec(dllexport) int __cdecl TestControllerGetLogLevel(int id, unsigned int* logLevel, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, id, STC__GET_LOG_LEVEL, LOG_LEVEL_DESC, logLevel, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerGetLogLevel(int id, unsigned int* logLevel, int* errId, int* errMsgLen)
{
	return TestControllerGetLogLevel(id, logLevel, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerGetLogLevel(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, TEST_CONTROLLER, STC__GET_LOG_LEVEL, LOG_LEVEL_DESC, NULL);
}

// TestController AbortTest
extern "C" __declspec(dllexport) int __cdecl TestControllerAbortTest(int testControllerId, int* errId, int* errMsgLen)
{
	return DestroyTestController(NULL, errId, errMsgLen, NULL, testControllerId, STC__ABORT);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerAbortTest(int testControllerId, int* errId, int* errMsgLen)
{
	return TestControllerAbortTest(testControllerId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerAbortTest(JNIEnv* env, jobject caller)
{
	return JDestroyTestController(env, caller, STC__ABORT);
}

// TestController Destroy
extern "C" __declspec(dllexport) int __cdecl TestControllerDestroy(int testControllerId, int* errId, int* errMsgLen)
{
	return DestroyTestController(NULL, errId, errMsgLen, NULL, testControllerId, STC__DESTROY);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerDestroy(int testControllerId, int* errId, int* errMsgLen)
{
	return TestControllerDestroy(testControllerId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerDestroy(JNIEnv* env, jobject caller)
{
	return JDestroyTestController(env, caller, STC__DESTROY);
}

// TestController Disconnect
extern "C" __declspec(dllexport) int __cdecl TestControllerDisconnect(int testControllerId, int* errId, int* errMsgLen)
{
	return DestroyTestController(NULL, errId, errMsgLen, NULL, testControllerId, STC__DISCONNECT);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerDisconnect(int testControllerId, int* errId, int* errMsgLen)
{
	return TestControllerDisconnect(testControllerId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerDisconnect(JNIEnv* env, jobject caller)
{
	return JDestroyTestController(env, caller, STC__DISCONNECT);
}

// TestController Stop'n'Destroy
extern "C" __declspec(dllexport) int __cdecl TestControllerStopAndDestroy(int testControllerId, int* errId, int* errMsgLen)
{
	return DestroyTestController(NULL, errId, errMsgLen, NULL, testControllerId, STC__STOP_AND_DESTROY);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerStopAndDestroy(int testControllerId, int* errId, int* errMsgLen)
{
	return TestControllerStopAndDestroy(testControllerId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerStopAndDestroy(JNIEnv* env, jobject caller)
{
	return JDestroyTestController(env, caller, STC__STOP_AND_DESTROY);
}

// TestController Get Running?
extern "C" __declspec(dllexport) int __cdecl TestControllerGetRunning(int id, unsigned int interactive, unsigned int* running, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, id, STC__GET_RUNNING, RUNNING_DESC, running, "I", INTERACTIVE_DESC, interactive);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerGetRunning(int id, unsigned int interactive, unsigned int* running, int* errId, int* errMsgLen)
{
	return TestControllerGetRunning(id, interactive, running, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerGetRunning(JNIEnv* env, jobject caller, jint jInteractive)
{
	return JIntTransaction(env, caller, NULL, TEST_CONTROLLER, STC__GET_RUNNING, RUNNING_DESC, "I", INTERACTIVE_DESC, jInteractive);
}