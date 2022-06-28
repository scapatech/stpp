#include "scapaapi.hpp"

// Controller - Connect
extern "C" __declspec(dllexport) int __cdecl ControllerConnect(int* id, char* host, int port, int* errId, int* errMsgLen)
{
	return ConnectController(NULL, errId, errMsgLen, SC__CONNECT, host, port, id);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerConnect(int* id, char* host, int port, int* errId, int* errMsgLen)
{
	return ControllerConnect(id, host, port, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerConnect(JNIEnv* env, jobject caller, jstring jHost, jint jPort)
{
	return JConnectController(env, caller, jHost, jPort);
}

// Controller - Disconnect
extern "C" __declspec(dllexport) int __cdecl ControllerDisconnect(int id, int* errId, int* errMsgLen)
{
	return DisconnectController(NULL, errId, errMsgLen, id);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerDisconnect(int id, int* errId, int* errMsgLen)
{
	return ControllerDisconnect(id, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerDisconnect(JNIEnv* env, jobject caller)
{
	return JDisconnectController(env, caller);
}

// Controller - Ping
extern "C" __declspec(dllexport) int __cdecl ControllerPing(int id, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__PING, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerPing(int id, int* errId, int* errMsgLen)
{
	return ControllerPing(id, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerPing(JNIEnv* env, jobject caller)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, SC__PING, NULL);
}

// Controller - Validate Engine Distribution
extern "C" __declspec(dllexport) int __cdecl ControllerValidateEngineDistribution(int id, char* engineDistribution, char* engineDistributionReport, unsigned int* engineDistributionReportCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__VALIDATE_ENGINE_DISTRIBUTION, ENGINE_DISTRIBUTION_REPORT_DESC, engineDistributionReport, engineDistributionReportCapacity, "Z", ENGINE_DISTRIBUTION_DESC, engineDistribution);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerValidateEngineDistribution(int id, char* engineDistribution, char* engineDistributionReport, unsigned int* engineDistributionReportCapacity, int* errId, int* errMsgLen)
{
	return ControllerValidateEngineDistribution(id, engineDistribution, engineDistributionReport, engineDistributionReportCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerValidateEngineDistribution(JNIEnv* env, jobject caller, jstring jEngineDistribution)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC__VALIDATE_ENGINE_DISTRIBUTION, ENGINE_DISTRIBUTION_REPORT_DESC, 1024, "Z", ENGINE_DISTRIBUTION_DESC, jEngineDistribution);
}

// Controller - Log
extern "C" __declspec(dllexport) int __cdecl ControllerLog(int id, char* msg, int type, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__LOG, "ZI", LOG_MSG_DESC, msg, LOG_TYPE_DESC, type);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerLog(int id, char* msg, int type, int* errId, int* errMsgLen)
{
	return ControllerLog(id, msg, type, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerLog(JNIEnv* env, jobject caller, jstring jMsg, jint jType)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, SC__LOG, "ZI", LOG_MSG_DESC, jMsg, LOG_TYPE_DESC, jType);
}


// Controller - GetLogLevel
extern "C" __declspec(dllexport) int __cdecl ControllerGetLogLevel(int id, unsigned int* logLevel, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__GET_LOG_LEVEL, LOG_LEVEL_DESC, logLevel, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetLogLevel(int id, unsigned int* logLevel, int* errId, int* errMsgLen)
{
	return ControllerGetLogLevel(id, logLevel, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetLogLevel(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, SC__GET_LOG_LEVEL, LOG_LEVEL_DESC, NULL);
}

// Controller - SetLogLevel
extern "C" __declspec(dllexport) int __cdecl ControllerSetLogLevel(int id, int logLevel, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__SET_LOG_LEVEL, "I", LOG_LEVEL_DESC, logLevel);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSetLogLevel(int id, int logLevel, int* errId, int* errMsgLen)
{
	return ControllerSetLogLevel(id, logLevel, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerSetLogLevel(JNIEnv* env, jobject caller, jint jLogLevel)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, SC__SET_LOG_LEVEL, "I", LOG_LEVEL_DESC, jLogLevel);
}

// ControllerRunSnapshot (deprecated)
extern "C" __declspec(dllexport) int __cdecl ControllerRunSnapshot(int id, char* snapshotPath, char* runId, unsigned int* runIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__RUN_SNAPSHOT, RUN_ID_DESC, runId, runIdCapacity, "Z", SNAPSHOT_PATH_DESC, snapshotPath);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerRunSnapshot(int id, char* snapshotPath, char* runId, unsigned int* runIdCapacity, int* errId, int* errMsgLen)
{
	return ControllerRunSnapshot(id, snapshotPath, runId, runIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerRunSnapshot(JNIEnv* env, jobject caller, jstring jSnapshotPath)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC__RUN_SNAPSHOT, RUN_ID_DESC, 33, "Z", SNAPSHOT_PATH_DESC, jSnapshotPath);
}

// ControllerRunResultsDbSnapshot
extern "C" __declspec(dllexport) int __cdecl ControllerRunResultsDbSnapshot(int id, char* resultsDbPath, char* snapshotId, char* runId, unsigned int* runIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__RUN_RESULTSDB_SNAPSHOT, RUN_ID_DESC, runId, runIdCapacity, "ZZ", RESULTS_PATH_DESC, resultsDbPath, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerRunResultsDbSnapshot(int id, char* resultsDbPath, char* snapshotId, char* runId, unsigned int* runIdCapacity, int* errId, int* errMsgLen)
{
	return ControllerRunResultsDbSnapshot(id, resultsDbPath, snapshotId, runId, runIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerRunResultsDbSnapshot(JNIEnv* env, jobject caller, jstring jResultsDbPath, jstring jSnapshotId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC__RUN_RESULTSDB_SNAPSHOT, RUN_ID_DESC, 33, "ZZ", RESULTS_PATH_DESC, jResultsDbPath, SNAPSHOT_ID_DESC, jSnapshotId);
}

// ControllerUpgrade
extern "C" __declspec(dllexport) int __cdecl ControllerUpgrade(int id, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__UPGRADE, "");
}
extern "C" __declspec(dllexport) int __stdcall StdControllerUpgrade(int id, int* errId, int* errMsgLen)
{
	return ControllerUpgrade(id, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerUpgrade(JNIEnv* env, jobject caller)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, SC__UPGRADE, "");
}

// ControllerNeedsUpgrade
extern "C" __declspec(dllexport) int __cdecl ControllerNeedsUpgrade(int id, int* needsUpgrade, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__NEEDS_UPGRADE, NEEDS_UPGRADE_DESC, (unsigned int*)needsUpgrade, "");
}
extern "C" __declspec(dllexport) int __stdcall StdControllerNeedsUpgrade(int id, int* needsUpgrade, int* errId, int* errMsgLen)
{
	return ControllerNeedsUpgrade(id, needsUpgrade, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerNeedsUpgrade(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, SC__NEEDS_UPGRADE, NEEDS_UPGRADE_DESC, "");
}

// ControllerIsLocal
extern "C" __declspec(dllexport) int __cdecl ControllerIsLocal(int id, unsigned int* isLocal, int* errId, int* errMsgLen)
{
	return IsControllerLocal(NULL, errId, errMsgLen, id, isLocal);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerIsLocal(int id, unsigned int* isLocal, int* errId, int* errMsgLen)
{
	return ControllerIsLocal(id, isLocal, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerIsLocal(JNIEnv* env, jobject caller)
{
	return JIsControllerLocal(env, caller);
}

// ControllerGetSecurityStatus
extern "C" __declspec(dllexport) int __cdecl ControllerGetSecurityStatus(int id, int local, int* securityStatus, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__GET_SECURITY_STATUS, SECURITY_STATUS_DESC, (unsigned int*)securityStatus, "I", LOCAL_DESC, local);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetSecurityStatus(int id, int local, int* securityStatus, int* errId, int* errMsgLen)
{
	return ControllerGetSecurityStatus(id, local, securityStatus, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetSecurityStatus(JNIEnv* env, jobject caller, jboolean jLocal)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, SC__GET_SECURITY_STATUS, SECURITY_STATUS_DESC, "I", LOCAL_DESC, jLocal);
}

// ControllerChangePwd
extern "C" __declspec(dllexport) int __cdecl ControllerChangePwd(int id, char* pwd, char* newPwd, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__CHANGE_PWD, "ZZ", SECRET_DESC, pwd, SECRET_DESC, newPwd);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerChangePwd(int id, char* pwd, char* newPwd, int* errId, int* errMsgLen)
{
	return ControllerChangePwd(id, pwd, newPwd, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerChangePwd(JNIEnv* env, jobject caller, jstring jPwd, jstring jNewPwd)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, SC__CHANGE_PWD, "ZZ", SECRET_DESC, jPwd, SECRET_DESC, jNewPwd);
}

// ControllerGetPwdFileStatus
extern "C" __declspec(dllexport) int __cdecl ControllerGetPwdFileStatus(int id, int* pwdFileStatus, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__GET_PWD_FILE_STATUS, PWD_FILE_STATUS_DESC, (unsigned int*)pwdFileStatus, "");
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetPwdFileStatus(int id, int* pwdFileStatus, int* errId, int* errMsgLen)
{
	return ControllerGetPwdFileStatus(id, pwdFileStatus, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetPwdFileStatus(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, SC__GET_PWD_FILE_STATUS, PWD_FILE_STATUS_DESC, "");
}

// ControllerSetPwdFileStatus
extern "C" __declspec(dllexport) int __cdecl ControllerSetPwdFileStatus(int id, char* pwd, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__SET_PWD_FILE_STATUS, "Z", SECRET_DESC, pwd);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSetPwdFileStatus(int id, char* pwd, int* errId, int* errMsgLen)
{
	return ControllerSetPwdFileStatus(id, pwd, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerSetPwdFileStatus(JNIEnv* env, jobject caller, jstring jPassword)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, SC__SET_PWD_FILE_STATUS, "Z", SECRET_DESC, jPassword);
}

// ControllerUnlock
extern "C" __declspec(dllexport) int __cdecl ControllerUnlock(int id, int local, char* pwd, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__UNLOCK, "IZ", LOCAL_DESC, local, SECRET_DESC, pwd);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerUnlock(int id, int local, char* pwd, int* errId, int* errMsgLen)
{
	return ControllerUnlock(id, local, pwd, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerUnlock(JNIEnv* env, jobject caller, jboolean jLocal, jstring jPassword)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, SC__UNLOCK, "IZ", LOCAL_DESC, jLocal, SECRET_DESC, jPassword);
}

// ControllerLock
extern "C" __declspec(dllexport) int __cdecl ControllerLock(int id, int local, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__LOCK, "I", LOCAL_DESC, local);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerLock(int id, int local, int* errId, int* errMsgLen)
{
	return ControllerLock(id, local, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerLock(JNIEnv* env, jobject caller, jboolean jLocal)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, SC__LOCK, "I", LOCAL_DESC, jLocal);
}

// ControllerAutoUnlock
extern "C" __declspec(dllexport) int __cdecl ControllerAutoUnlock(int id, char* token, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__AUTO_UNLOCK, "Z", SECRET_DESC, token);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerAutoUnlock(int id, char* token, int* errId, int* errMsgLen)
{
	return ControllerAutoUnlock(id, token, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerAutoUnlock(JNIEnv* env, jobject caller, jstring jToken)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, SC__AUTO_UNLOCK, "Z", SECRET_DESC, jToken);
}

// ControllerAutoLock
extern "C" __declspec(dllexport) int __cdecl ControllerAutoLock(int id, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__AUTO_LOCK, "");
}
extern "C" __declspec(dllexport) int __stdcall StdControllerAutoLock(int id, int* errId, int* errMsgLen)
{
	return ControllerAutoLock(id, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerAutoLock(JNIEnv* env, jobject caller)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, SC__AUTO_LOCK, "");
}

// ControllerCreateKey
extern "C" __declspec(dllexport) int __cdecl ControllerCreateKey(int id, char* desc, char* key, unsigned int* keyCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__CREATE_KEY, KEY_DESC, key, keyCapacity, "Z", DESC_DESC, desc);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerCreateKey(int id, char* desc, char* key, unsigned int* keyCapacity, int* errId, int* errMsgLen)
{
	return ControllerCreateKey(id, desc, key, keyCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerCreateKey(JNIEnv* env, jobject caller, jstring jDesc)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC__CREATE_KEY, KEY_DESC, 48, "Z", DESC_DESC, jDesc);
}

// ControllerGetKeys
extern "C" __declspec(dllexport) int __cdecl ControllerGetKeys(int id, char* keysList, unsigned int* keysListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__GET_KEYS, KEYS_DESC, keysList, keysListCapacity, "");
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetKeys(int id, char* keysList, unsigned int* keysListCapacity, int* errId, int* errMsgLen)
{
	return ControllerGetKeys(id, keysList, keysListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetKeys(JNIEnv* env, jobject caller)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC__GET_KEYS, KEYS_DESC, 1024, "");
}

// ControllerGetKeyValue
extern "C" __declspec(dllexport) int __cdecl ControllerGetKeyValue(int id, char* key, char* desc, unsigned int* descCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__GET_KEY_VALUE, SECRET_DESC, desc, descCapacity, "Z", KEY_DESC, key);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetKeyValue(int id, char* key, char* desc, unsigned int* descCapacity, int* errId, int* errMsgLen)
{
	return ControllerGetKeyValue(id, key, desc, descCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetKeyValue(JNIEnv* env, jobject caller, jstring jKey)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC__GET_KEY_VALUE, SECRET_DESC, 1024, "Z", KEY_DESC, jKey);
}

// ControllerSetKeyDescription
extern "C" __declspec(dllexport) int __cdecl ControllerSetKeyDescription(int id, char* key, char* desc, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__SET_KEY_DESCRIPTION, "ZZ", KEY_DESC, key, DESC_DESC, desc);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSetKeyDescription(int id, char* key, char* desc, int* errId, int* errMsgLen)
{
	return ControllerSetKeyDescription(id, key, desc, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerSetKeyDescription(JNIEnv* env, jobject caller, jstring jKey, jstring jDesc)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, SC__SET_KEY_DESCRIPTION, "ZZ", KEY_DESC, jKey, DESC_DESC, jDesc);
}

// ControllerGetKeyDescription
extern "C" __declspec(dllexport) int __cdecl ControllerGetKeyDescription(int id, char* key, char* desc, unsigned int* descCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__GET_KEY_DESCRIPTION, DESC_DESC, desc, descCapacity, "Z", KEY_DESC, key);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetKeyDescription(int id, char* key, char* desc, unsigned int* descCapacity, int* errId, int* errMsgLen)
{
	return ControllerGetKeyDescription(id, key, desc, descCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetKeyDescription(JNIEnv* env, jobject caller, jstring jKey)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC__GET_KEY_DESCRIPTION, DESC_DESC, 256, "Z", KEY_DESC, jKey);
}

// ControllerDeleteKey
extern "C" __declspec(dllexport) int __cdecl ControllerDeleteKey(int id, char* key, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__DELETE_KEY, "Z", KEY_DESC, key);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerDeleteKey(int id, char* key, int* errId, int* errMsgLen)
{
	return ControllerDeleteKey(id, key, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerDeleteKey(JNIEnv* env, jobject caller, jstring jKey)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, SC__DELETE_KEY, "Z", KEY_DESC, jKey);
}

// ControllerExportKey
extern "C" __declspec(dllexport) int __cdecl ControllerExportKey(int id, char* key, char* pwd, char* keyData, unsigned int* keyDataCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__EXPORT_KEY, KEY_DATA_DESC, keyData, keyDataCapacity, "ZZ", KEY_DESC, key, SECRET_DESC, pwd);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerExportKey(int id, char* key, char* pwd, char* keyData, unsigned int* keyDataCapacity, int* errId, int* errMsgLen)
{
	return ControllerExportKey(id, key, pwd, keyData, keyDataCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerExportKey(JNIEnv* env, jobject caller, jstring jKey, jstring jPwd)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC__EXPORT_KEY, KEY_DATA_DESC, 1024, "ZZ", KEY_DESC, jKey, SECRET_DESC, jPwd);
}

// ControllerImportKey
extern "C" __declspec(dllexport) int __cdecl ControllerImportKey(int id, char* keyData, char* desc, char* pwd, char* key, unsigned int* keyCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__IMPORT_KEY, KEY_DESC, key, keyCapacity, "ZZZ", KEY_DATA_DESC, key, DESC_DESC, desc, SECRET_DESC, pwd);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerImportKey(int id, char* keyData, char* desc, char* pwd, char* key, unsigned int* keyCapacity, int* errId, int* errMsgLen)
{
	return ControllerImportKey(id, keyData, desc, pwd, key, keyCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerImportKey(JNIEnv* env, jobject caller, jstring jKeyData, jstring jDesc, jstring jPwd)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC__IMPORT_KEY, KEY_DESC, 48, "ZZZ", KEY_DATA_DESC, jKeyData, DESC_DESC, jDesc, SECRET_DESC, jPwd);
}

// ControllerEncrypt
extern "C" __declspec(dllexport) int __cdecl ControllerEncrypt(int id, char* key, char* plainText, char* encrypted, unsigned int* encryptedCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__ENCRYPT, ENCRYPTED_DESC, encrypted, encryptedCapacity, "ZZ", KEY_DESC, key, SECRET_DESC, plainText);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerEncrypt(int id, char* key, char* plainText, char* encrypted, unsigned int* encryptedCapacity, int* errId, int* errMsgLen)
{
	return ControllerEncrypt(id, key, plainText, encrypted, encryptedCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerEncrypt(JNIEnv* env, jobject caller, jstring jKey, jstring jPlainText)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC__ENCRYPT, ENCRYPTED_DESC, shCap(env->GetStringLength(jPlainText)), "ZZ", KEY_DESC, jKey, SECRET_DESC, jPlainText);
}

// ControllerDecrypt
extern "C" __declspec(dllexport) int __cdecl ControllerDecrypt(int id, char* key, char* encrypted, char* decrypted, unsigned int* decryptedCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__DECRYPT, SECRET_DESC, decrypted, decryptedCapacity, "ZZ", KEY_DESC, key, ENCRYPTED_DESC, encrypted);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerDecrypt(int id, char* key, char* encrypted, char* decrypted, unsigned int* decryptedCapacity, int* errId, int* errMsgLen)
{
	return ControllerDecrypt(id, key, encrypted, decrypted, decryptedCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerDecrypt(JNIEnv* env, jobject caller, jstring jKey, jstring jEncrypted)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC__DECRYPT, SECRET_DESC, 256, "ZZ", KEY_DESC, jKey, ENCRYPTED_DESC, jEncrypted);
}

// ControllerGetTestControllerPorts
extern "C" __declspec(dllexport) int __cdecl ControllerGetTestControllerPorts(int id, char* testControllerPortsList, unsigned int* testControllerPortsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__GET_TESTCONTROLLER_PORTS, PORTS_DESC, testControllerPortsList, testControllerPortsListCapacity, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetTestControllerPorts(int id, char* testControllerPortsList, unsigned int* testControllerPortsListCapacity, int* errId, int* errMsgLen)
{
	return ControllerGetTestControllerPorts(id, testControllerPortsList, testControllerPortsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetTestControllerPorts(JNIEnv* env, jobject caller)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC__GET_TESTCONTROLLER_PORTS, PORTS_DESC, 64, NULL);
}

// ControllerRegTestTestController
extern "C" __declspec(dllexport) int __cdecl ControllerRegTestController(int id, char* token, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__REG_TESTCONTROLLER, "Z", SECRET_DESC, token);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerRegTestController(int id, char* token, int* errId, int* errMsgLen)
{
	return ControllerRegTestController(id, token, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerRegTestController(JNIEnv* env, jobject caller, jstring jToken)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, SC__REG_TESTCONTROLLER, "Z", SECRET_DESC, jToken);
}

// ControllerGetConnectors
extern "C" __declspec(dllexport) int __cdecl ControllerGetConnectors(int id, char* connectorIdsList, unsigned int* connectorIdsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__GET_CONNECTORS, CONNECTORS_DESC, connectorIdsList, connectorIdsListCapacity, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetConnectors(int id, char* connectorIdsList, unsigned int* connectorIdsListCapacity, int* errId, int* errMsgLen)
{
	return ControllerGetConnectors(id, connectorIdsList, connectorIdsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetConnectors(JNIEnv* env, jobject caller)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC__GET_CONNECTORS, CONNECTORS_DESC, 512, NULL);
}

// Controller - Get Collators
extern "C" __declspec(dllexport) int __cdecl ControllerGetCollators(int id, char* connectorId, char* collatorIdsList, unsigned int* collatorIdsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__GET_COLLATORS, COLLATORS_DESC, collatorIdsList, collatorIdsListCapacity, "Z", CONNECTOR_DESC, connectorId);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetCollators(int id, char* connectorId, char* collatorIdsList, unsigned int* collatorIdsListCapacity, int* errId, int* errMsgLen)
{
	return ControllerGetCollators(id, connectorId, collatorIdsList, collatorIdsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetCollators(JNIEnv* env, jobject caller, jstring jConnectorId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC__GET_COLLATORS, COLLATORS_DESC, 512, "Z", CONNECTOR_DESC, jConnectorId);
}

// Controller - Get Mediators
extern "C" __declspec(dllexport) int __cdecl ControllerGetMediators(int id, char* connectorId, char* mediatorIdsList, unsigned int* mediatorIdsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__GET_MEDIATORS, MEDIATORS_DESC, mediatorIdsList, mediatorIdsListCapacity, "Z", CONNECTOR_DESC, connectorId);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetMediators(int id, char* connectorId, char* mediatorIdsList, unsigned int* mediatorIdsListCapacity, int* errId, int* errMsgLen)
{
	return ControllerGetMediators(id, connectorId, mediatorIdsList, mediatorIdsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetMediators(JNIEnv* env, jobject caller, jstring jConnectorId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC__GET_MEDIATORS, MEDIATORS_DESC, 512, "Z", CONNECTOR_DESC, jConnectorId);
}

// Controller - Get Mediator Name
extern "C" __declspec(dllexport) int __cdecl ControllerGetMediatorName(int id, char* connectorId, char* mediatorId, char* mediatorName, unsigned int* mediatorNameCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__GET_MEDIATOR_NAME, MEDIATOR_NAME_DESC, mediatorName, mediatorNameCapacity, "ZZ", CONNECTOR_DESC, connectorId, MEDIATOR_DESC, mediatorId);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetMediatorName(int id, char* connectorId, char* mediatorId, char* mediatorName, unsigned int* mediatorNameCapacity, int* errId, int* errMsgLen)
{
	return ControllerGetMediatorName(id, connectorId, mediatorId, mediatorName, mediatorNameCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetMediatorName(JNIEnv* env, jobject caller, jstring jConnectorId, jstring jMediatorId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC__GET_MEDIATOR_NAME, MEDIATOR_NAME_DESC, 128, "ZZ", CONNECTOR_DESC, jConnectorId, MEDIATOR_DESC, jMediatorId);
}

// Controller - Get Mediator Description
extern "C" __declspec(dllexport) int __cdecl ControllerGetMediatorDescription(int id, char* connectorId, char* mediatorId, char* mediatorDescription, unsigned int* mediatorDescriptionCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__GET_MEDIATOR_DESCRIPTION, MEDIATOR_DESC_DESC, mediatorDescription, mediatorDescriptionCapacity, "ZZ", CONNECTOR_DESC, connectorId, MEDIATOR_DESC, mediatorId);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetMediatorDescription(int id, char* connectorId, char* mediatorId, char* mediatorDescription, unsigned int* mediatorDescriptionCapacity, int* errId, int* errMsgLen)
{
	return ControllerGetMediatorDescription(id, connectorId, mediatorId, mediatorDescription, mediatorDescriptionCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetMediatorDescription(JNIEnv* env, jobject caller, jstring jConnectorId, jstring jMediatorId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC__GET_MEDIATOR_DESCRIPTION, MEDIATOR_DESC_DESC, 1024, "ZZ", CONNECTOR_DESC, jConnectorId, MEDIATOR_DESC, jMediatorId);
}

// Controller - Get Mediator is Collator?
extern "C" __declspec(dllexport) int __cdecl ControllerGetMediatorIsCollator(int id, char* connectorId, char* mediatorId, int* isCollator, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__GET_MEDIATOR_IS_COLLATOR, MEDIATOR_IS_COLLATOR_DESC, (unsigned int*)isCollator, "ZZ", CONNECTOR_DESC, connectorId, MEDIATOR_DESC, mediatorId);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetMediatorIsCollator(int id, char* connectorId, char* mediatorId, int* isCollator, int* errId, int* errMsgLen)
{
	return ControllerGetMediatorIsCollator(id, connectorId, mediatorId, isCollator, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetMediatorIsCollator(JNIEnv* env, jobject caller, jstring jConnectorId, jstring jMediatorId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, SC__GET_MEDIATOR_IS_COLLATOR, MEDIATOR_IS_COLLATOR_DESC, "ZZ", CONNECTOR_DESC, jConnectorId, MEDIATOR_DESC, jMediatorId);
}

// Controller - Get Mediator is Stoppable?
extern "C" __declspec(dllexport) int __cdecl ControllerGetMediatorIsStoppable(int id, char* connectorId, char* mediatorId, int* isStoppable, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__GET_MEDIATOR_IS_STOPPABLE, MEDIATOR_IS_STOPPABLE_DESC, (unsigned int*)isStoppable, "ZZ", CONNECTOR_DESC, connectorId, MEDIATOR_DESC, mediatorId);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetMediatorIsStoppable(int id, char* connectorId, char* mediatorId, int* isStoppable, int* errId, int* errMsgLen)
{
	return ControllerGetMediatorIsStoppable(id, connectorId, mediatorId, isStoppable, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetMediatorIsStoppable(JNIEnv* env, jobject caller, jstring jConnectorId, jstring jMediatorId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, SC__GET_MEDIATOR_IS_STOPPABLE, MEDIATOR_IS_STOPPABLE_DESC, "ZZ", CONNECTOR_DESC, jConnectorId, MEDIATOR_DESC, jMediatorId);
}

// Controller - Get Mediator is Timeable?
extern "C" __declspec(dllexport) int __cdecl ControllerGetMediatorIsTimeable(int id, char* connectorId, char* mediatorId, int* isTimeable, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__GET_MEDIATOR_IS_TIMEABLE, MEDIATOR_IS_TIMEABLE_DESC, (unsigned int*)isTimeable, "ZZ", CONNECTOR_DESC, connectorId, MEDIATOR_DESC, mediatorId);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetMediatorIsTimeable(int id, char* connectorId, char* mediatorId, int* isTimeable, int* errId, int* errMsgLen)
{
	return ControllerGetMediatorIsTimeable(id, connectorId, mediatorId, isTimeable, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetMediatorIsTimeable(JNIEnv* env, jobject caller, jstring jConnectorId, jstring jMediatorId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, SC__GET_MEDIATOR_IS_TIMEABLE, MEDIATOR_IS_TIMEABLE_DESC, "ZZ", CONNECTOR_DESC, jConnectorId, MEDIATOR_DESC, jMediatorId);
}
