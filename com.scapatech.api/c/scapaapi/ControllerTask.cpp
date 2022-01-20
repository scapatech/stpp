#include "scapaapi.hpp"

// ControllerTask - Create
extern "C" __declspec(dllexport) int __cdecl ControllerTaskCreate(int controllerID, int* taskId, char* behaviour, int* errId, int* errMsgLen)
{
	return CreateTask(NULL, errId, errMsgLen, NULL, controllerID, taskId, behaviour, FALSE);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskCreate(int controllerID, int* taskId, char* behaviour, int* errId, int* errMsgLen)
{
	return ControllerTaskCreate(controllerID, taskId, behaviour, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTask_jniControllerTaskCreate(JNIEnv* env, jobject caller)
{
	return JCreateTask(env, caller, NULL, FALSE);
}

// ControllerTask - Create
extern "C" __declspec(dllexport) int __cdecl ControllerTaskCreateEmpty(int controllerID, int* taskId, char* connector, int* errId, int* errMsgLen)
{
	return CreateTask(NULL, errId, errMsgLen, NULL, controllerID, taskId, connector, TRUE);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskCreateEmpty(int controllerID, int* taskId, char* connector, int* errId, int* errMsgLen)
{
	return ControllerTaskCreateEmpty(controllerID, taskId, connector, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTask_jniControllerTaskCreateEmpty(JNIEnv* env, jobject caller)
{
	return JCreateTask(env, caller, NULL, TRUE);
}

// ControllerTask - Destroy
extern "C" __declspec(dllexport) int __cdecl ControllerTaskDestroy(int taskId, int* errId, int* errMsgLen)
{
	return DestroyTask(NULL, errId, errMsgLen, NULL, taskId);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskDestroy(int taskId, int* errId, int* errMsgLen)
{
	return ControllerTaskDestroy(taskId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTask_jniControllerTaskDestroy(JNIEnv* env, jobject caller)
{
	return JDestroyTask(env, caller, NULL);
}

// ControllerTask - GetConnector
extern "C" __declspec(dllexport) int __cdecl ControllerTaskGetConnector(int taskId, char* connector, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, TASK, taskId, TSK__GET_CONNECTOR, CONNECTOR_DESC, connector, capacity, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskGetConnector(int taskId, char* connector, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return ControllerTaskGetConnector(taskId, connector, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiControllerTask_jniControllerTaskGetConnector(JNIEnv* env, jobject caller)
{
	return JStringTransaction(env, caller, NULL, TASK, TSK__GET_CONNECTOR, CONNECTOR_DESC, 128, NULL);
}

// ControllerTask - GetBehaviour
extern "C" __declspec(dllexport) int __cdecl ControllerTaskGetBehaviour(int taskId, char* behaviour, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, TASK, taskId, TSK__GET_BEHAVIOUR, BEHAVIOUR_DESC, behaviour, capacity, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskGetBehaviour(int taskId, char* behaviour, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return ControllerTaskGetBehaviour(taskId, behaviour, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiControllerTask_jniControllerTaskGetBehaviour(JNIEnv* env, jobject caller)
{
	return JStringTransaction(env, caller, NULL, TASK, TSK__GET_BEHAVIOUR, BEHAVIOUR_DESC, 4096, NULL);
}

// ControllerTask - InvokeMediator
extern "C" __declspec(dllexport) int __cdecl ControllerTaskMediate(int taskId, char* mediator, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TASK, taskId, TSK__MEDIATE, "Z", MEDIATOR_DESC, mediator);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskMediate(int taskId, char* mediator, int* errId, int* errMsgLen)
{
	return ControllerTaskMediate(taskId, mediator, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTask_jniControllerTaskMediate(JNIEnv* env, jobject caller, jstring jMediator)
{
	return JVoidTransaction(env, caller, NULL, TASK, TSK__MEDIATE, "Z", MEDIATOR_DESC, jMediator);
}

// ControllerTask - AddMediatorParameter
extern "C" __declspec(dllexport) int __cdecl ControllerTaskAddMediatorParameter(int taskId, char* mediator, char* parameter, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TASK, taskId, TSK__MEDIATOR_PARAM_ADD, "ZZ", MEDIATOR_DESC, mediator, PARAMETER_DESC, parameter);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskAddMediatorParameter(int taskId, char* mediator, char* parameter, int* errId, int* errMsgLen)
{
	return ControllerTaskAddMediatorParameter(taskId, mediator, parameter, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTask_jniControllerTaskAddMediatorParameter(JNIEnv* env, jobject caller, jstring jMediator, jstring jParameter)
{
	return JVoidTransaction(env, caller, NULL, TASK, TSK__MEDIATOR_PARAM_ADD, "ZZ", MEDIATOR_DESC, jMediator, PARAMETER_DESC, jParameter);
}

// ControllerTask - ReplaceMediatorParameter
extern "C" __declspec(dllexport) int __cdecl ControllerTaskReplaceMediatorParameter(int taskId, char* mediator, char* parameter, char* replacement, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TASK, taskId, TSK__MEDIATOR_PARAM_REPLACE, "ZZZ", MEDIATOR_DESC, mediator, PARAMETER_DESC, parameter, REPLACEMENT_PARAMETER_DESC, replacement);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskReplaceMediatorParameter(int taskId, char* mediator, char* parameter, char* replacement, int* errId, int* errMsgLen)
{
	return ControllerTaskReplaceMediatorParameter(taskId, mediator, parameter, replacement, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTask_jniControllerTaskReplaceMediatorParameter(JNIEnv* env, jobject caller, jstring jMediator, jstring jParameter, jstring jReplacement)
{
	return JVoidTransaction(env, caller, NULL, TASK, TSK__MEDIATOR_PARAM_REPLACE, "ZZZ", MEDIATOR_DESC, jMediator, PARAMETER_DESC, jParameter, REPLACEMENT_PARAMETER_DESC, jReplacement);
}

// ControllerTask - RemoveMediatorParameter
extern "C" __declspec(dllexport) int __cdecl ControllerTaskRemoveMediatorParameter(int taskId, char* mediator, char* parameter, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TASK, taskId, TSK__MEDIATOR_PARAM_REMOVE, "ZZ", MEDIATOR_DESC, mediator, PARAMETER_DESC, parameter);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskRemoveMediatorParameter(int taskId, char* mediator, char* parameter, int* errId, int* errMsgLen)
{
	return ControllerTaskRemoveMediatorParameter(taskId, mediator, parameter, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTask_jniControllerTaskRemoveMediatorParameter(JNIEnv* env, jobject caller, jstring jMediator, jstring jParameter)
{
	return JVoidTransaction(env, caller, NULL, TASK, TSK__MEDIATOR_PARAM_REMOVE, "ZZ", MEDIATOR_DESC, jMediator, PARAMETER_DESC, jParameter);
}

// ControllerTask - RemoveAllMediatorParameters
extern "C" __declspec(dllexport) int __cdecl ControllerTaskRemoveAllMediatorParameters(int taskId, char* mediator, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TASK, taskId, TSK__MEDIATOR_PARAM_REMOVE_ALL, "Z", MEDIATOR_DESC, mediator);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskRemoveAllMediatorParameters(int taskId, char* mediator, int* errId, int* errMsgLen)
{
	return ControllerTaskRemoveAllMediatorParameters(taskId, mediator, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTask_jniControllerTaskRemoveAllMediatorParameters(JNIEnv* env, jobject caller, jstring jMediator)
{
	return JVoidTransaction(env, caller, NULL, TASK, TSK__MEDIATOR_PARAM_REMOVE_ALL, "Z", MEDIATOR_DESC, jMediator);
}

// ControllerTask - ResetMediatorParameters
extern "C" __declspec(dllexport) int __cdecl ControllerTaskResetMediatorParameters(int taskId, char* mediator, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TASK, taskId, TSK__MEDIATOR_PARAMS_RESET, "Z", MEDIATOR_DESC, mediator);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskResetMediatorParameters(int taskId, char* mediator, int* errId, int* errMsgLen)
{
	return ControllerTaskResetMediatorParameters(taskId, mediator, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTask_jniControllerTaskResetMediatorParameters(JNIEnv* env, jobject caller, jstring jMediator)
{
	return JVoidTransaction(env, caller, NULL, TASK, TSK__MEDIATOR_PARAMS_RESET, "Z", MEDIATOR_DESC, jMediator);
}

// ControllerTask - GetMediatorParametersIsDefault
extern "C" __declspec(dllexport) int __cdecl ControllerTaskUsingDefaultMediatorParameters(int taskId, char* mediator, int* usingDefaultParameters, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TASK, taskId, TSK__MEDIATOR_PARAMS_IS_DEFAULT, USING_DEFAULT_PARAMETERS_DESC, (unsigned int*)usingDefaultParameters, "Z", MEDIATOR_DESC, mediator);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskUsingDefaultMediatorParameters(int taskId, char* mediator, int* usingDefaultParameters, int* errId, int* errMsgLen)
{
	return ControllerTaskUsingDefaultMediatorParameters(taskId, mediator, usingDefaultParameters, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTask_jniControllerTaskUsingDefaultMediatorParameters(JNIEnv* env, jobject caller, jstring jMediator)
{
	return JIntTransaction(env, caller, NULL, TASK, TSK__MEDIATOR_PARAMS_IS_DEFAULT, USING_DEFAULT_PARAMETERS_DESC, "Z", MEDIATOR_DESC, jMediator);
}

// ControllerTask - GetMediatorParametersCount
extern "C" __declspec(dllexport) int __cdecl ControllerTaskGetMediatorParametersCount(int taskId, char* mediator, int* parametersCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TASK, taskId, TSK__MEDIATOR_PARAMS_GET_COUNT, PARAMETERS_COUNT_DESC, (unsigned int*)parametersCount, "Z", MEDIATOR_DESC, mediator);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskGetMediatorParametersCount(int taskId, char* mediator, int* parametersCount, int* errId, int* errMsgLen)
{
	return ControllerTaskGetMediatorParametersCount(taskId, mediator, parametersCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerTask_jniControllerTaskGetMediatorParametersCount(JNIEnv* env, jobject caller, jstring jMediator)
{
	return JIntTransaction(env, caller, NULL, TASK, TSK__MEDIATOR_PARAMS_GET_COUNT, PARAMETERS_COUNT_DESC, "Z", MEDIATOR_DESC, jMediator);
}

// ControllerTask - GetMediatorParameter (by index)
extern "C" __declspec(dllexport) int __cdecl ControllerTaskGetMediatorParameter(int taskId, char* mediator, int index, char* parameterValue, unsigned int* parameterValueCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, TASK, taskId, TSK__MEDIATOR_PARAMS_GET_INDEX, PARAMETER_DESC, parameterValue, parameterValueCapacity, "ZI", MEDIATOR_DESC, mediator, INDEX_DESC, index);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerTaskGetMediatorParameter(int taskId, char* mediator, int index, char* parameterValue, unsigned int* parameterValueCapacity, int* errId, int* errMsgLen)
{
	return ControllerTaskGetMediatorParameter(taskId, mediator, index, parameterValue, parameterValueCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiControllerTask_jniControllerTaskGetMediatorParameter(JNIEnv* env, jobject caller, jstring jMediator, jint jIndex)
{
	return JStringTransaction(env, caller, NULL, TASK, TSK__MEDIATOR_PARAMS_GET_INDEX, PARAMETER_DESC, 1024, "ZI", MEDIATOR_DESC, jMediator, INDEX_DESC, jIndex);
}