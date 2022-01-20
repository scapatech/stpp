#include "scapaapi.hpp"

// ControllerTaskMediation - Create and Start
extern "C" __declspec(dllexport) int __cdecl ControllerTaskMediationCreateAndStart(int taskID, char* mediatorId, int* mediationId, int* errId, int* errMsgLen)
{
	return CreateAndStartMediation(NULL, errId, errMsgLen, NULL, taskID, mediatorId, mediationId);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskMediationCreateAndStart(int taskID, char* mediatorId, int* mediationId, int* errId, int* errMsgLen)
{
	return ControllerTaskMediationCreateAndStart(taskID, mediatorId, mediationId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTaskMediation_jniControllerTaskMediationCreateAndStart(JNIEnv* env, jobject caller, jstring jCollatorID)
{
	return JCreateAndStartMediation(env, caller, NULL, jCollatorID);
}

// ControllerTaskMediation - Destroy
extern "C" __declspec(dllexport) int __cdecl ControllerTaskMediationDestroy(int mediationId, int* errId, int* errMsgLen)
{
	return DestroyMediation(NULL, errId, errMsgLen, NULL, mediationId);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskMediationDestroy(int mediationId, int* errId, int* errMsgLen)
{
	return ControllerTaskMediationDestroy(mediationId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTaskMediation_jniControllerTaskMediationDestroy(JNIEnv* env, jobject caller)
{
	return JDestroyMediation(env, caller, NULL);
}

// ControllerTaskMediation - Stop
extern "C" __declspec(dllexport) int __cdecl ControllerTaskMediationStop(int mediationId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, MEDIATION, mediationId, MED__STOP, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskMediationStop(int mediationId, int* errId, int* errMsgLen)
{
	return ControllerTaskMediationStop(mediationId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTaskMediation_jniControllerTaskMediationStop(JNIEnv* env, jobject caller)
{
	return JVoidTransaction(env, caller, NULL, MEDIATION, MED__STOP, NULL);
}

// ControllerTaskMediation - Abort
extern "C" __declspec(dllexport) int __cdecl ControllerTaskMediationAbort(int mediationId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, MEDIATION, mediationId, MED__ABORT, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskMediationAbort(int mediationId, int* errId, int* errMsgLen)
{
	return ControllerTaskMediationAbort(mediationId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTaskMediation_jniControllerTaskMediationAbort(JNIEnv* env, jobject caller)
{
	return JVoidTransaction(env, caller, NULL, MEDIATION, MED__ABORT, NULL);
}

// ControllerTaskMediation - IsRunning
extern "C" __declspec(dllexport) int __cdecl ControllerTaskMediationIsRunning(int mediationId, unsigned int* isRunning, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, MEDIATION, mediationId, MED__IS_RUNNING, MEDIATION_IS_RUNNING_DESC, isRunning, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskMediationIsRunning(int mediationId, unsigned int* isRunning, int* errId, int* errMsgLen)
{
	return ControllerTaskMediationIsRunning(mediationId, isRunning, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTaskMediation_jniControllerTaskMediationIsRunning(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, MEDIATION, MED__IS_RUNNING, MEDIATION_IS_RUNNING_DESC, NULL);
}

// ControllerTaskMediation - IsCompleted
extern "C" __declspec(dllexport) int __cdecl ControllerTaskMediationIsCompleted(int mediationId, unsigned int* isCompleted, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, MEDIATION, mediationId, MED__IS_COMPLETED, MEDIATION_IS_COMPLETED_DESC, isCompleted, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskMediationIsCompleted(int mediationId, unsigned int* isCompleted, int* errId, int* errMsgLen)
{
	return ControllerTaskMediationIsCompleted(mediationId, isCompleted, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTaskMediation_jniControllerTaskMediationIsCompleted(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, MEDIATION, MED__IS_COMPLETED, MEDIATION_IS_COMPLETED_DESC, NULL);
}

// ControllerTaskMediation - IsSuccess
extern "C" __declspec(dllexport) int __cdecl ControllerTaskMediationIsSuccess(int mediationId, unsigned int* isSuccess, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, MEDIATION, mediationId, MED__IS_SUCCESS, MEDIATION_IS_SUCCESS_DESC, isSuccess, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskMediationIsSuccess(int mediationId, unsigned int* isSuccess, int* errId, int* errMsgLen)
{
	return ControllerTaskMediationIsSuccess(mediationId, isSuccess, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTaskMediation_jniControllerTaskMediationIsSuccess(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, MEDIATION, MED__IS_SUCCESS, MEDIATION_IS_SUCCESS_DESC, NULL);
}

// ControllerTaskMediation - IsEffective
extern "C" __declspec(dllexport) int __cdecl ControllerTaskMediationIsEffective(int mediationId, unsigned int* isEffective, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, MEDIATION, mediationId, MED__IS_EFFECTIVE, MEDIATION_IS_EFFECTIVE_DESC, isEffective, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskMediationIsEffective(int mediationId, unsigned int* isEffective, int* errId, int* errMsgLen)
{
	return ControllerTaskMediationIsEffective(mediationId, isEffective, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTaskMediation_jniControllerTaskMediationIsEffective(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, MEDIATION, MED__IS_EFFECTIVE, MEDIATION_IS_EFFECTIVE_DESC, NULL);
}

// ControllerTaskMediation - GetStatusMessageCount
extern "C" __declspec(dllexport) int __cdecl ControllerTaskMediationGetStatusMessageCount(int mediationId, unsigned int* statusMessageCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, MEDIATION, mediationId, MED__GET_STATUS_MESSAGE_COUNT, MEDIATION_STATUS_MSG_COUNT_DESC, statusMessageCount, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskMediationGetStatusMessageCount(int mediationId, unsigned int* statusMessageCount, int* errId, int* errMsgLen)
{
	return ControllerTaskMediationGetStatusMessageCount(mediationId, statusMessageCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTaskMediation_jniControllerTaskMediationGetStatusMessageCount(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, MEDIATION, MED__GET_STATUS_MESSAGE_COUNT, MEDIATION_STATUS_MSG_COUNT_DESC, NULL);
}

// ControllerTaskMediation - GetStatusMessages
extern "C" __declspec(dllexport) int __cdecl ControllerTaskMediationGetStatusMessages(int mediationId, int startIndex, int count, char* statusMessages, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, MEDIATION, mediationId, MED__GET_STATUS_MESSAGES, MEDIATION_STATUS_MSG_DESC, statusMessages, capacity, "II", START_INDEX_DESC, startIndex, COUNT_DESC, count);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskMediationGetStatusMessages(int mediationId, int startIndex, int count, char* statusMessages, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return ControllerTaskMediationGetStatusMessages(mediationId, startIndex, count, statusMessages, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiControllerTaskMediation_jniControllerTaskMediationGetStatusMessages(JNIEnv* env, jobject caller, jint startIndex, jint count)
{
	return JStringTransaction(env, caller, NULL, MEDIATION, MED__GET_STATUS_MESSAGES, MEDIATION_STATUS_MSG_DESC, 128 * (count + 1), "II", START_INDEX_DESC, startIndex, COUNT_DESC, count);
}

// ControllerTaskMediation - StartTimer
extern "C" __declspec(dllexport) int __cdecl ControllerTaskMediationTimerStart(int mediationId, char* timerName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, MEDIATION, mediationId, MED__TIMER_START, "Z", TIMER_NAME_DESC, timerName);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskMediationTimerStart(int mediationId, char* timerName, int* errId, int* errMsgLen)
{
	return ControllerTaskMediationTimerStart(mediationId, timerName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTaskMediation_jniControllerTaskMediationTimerStart(JNIEnv* env, jobject caller, jstring jTimerName)
{
	return JVoidTransaction(env, caller, NULL, MEDIATION, MED__TIMER_START, "Z", TIMER_NAME_DESC, jTimerName);
}

// ControllerTaskMediation - StopTimer
extern "C" __declspec(dllexport) int __cdecl ControllerTaskMediationTimerStop(int mediationId, char* timerName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, MEDIATION, mediationId, MED__TIMER_STOP, "Z", TIMER_NAME_DESC, timerName);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskMediationTimerStop(int mediationId, char* timerName, int* errId, int* errMsgLen)
{
	return ControllerTaskMediationTimerStop(mediationId, timerName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTaskMediation_jniControllerTaskMediationTimerStop(JNIEnv* env, jobject caller, jstring jTimerName)
{
	return JVoidTransaction(env, caller, NULL, MEDIATION, MED__TIMER_STOP, "Z", TIMER_NAME_DESC, jTimerName);
}
