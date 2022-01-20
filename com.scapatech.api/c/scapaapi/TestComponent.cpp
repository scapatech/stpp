#include "scapaapi.hpp"

//////////////////////////////// TestComponent Configuration ////////////////////////////////

// TestComponent Configure - Set DriveByConcurrency
extern "C" __declspec(dllexport) int __cdecl TestComponentConfigureDriveByConcurrency(int testComponentId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__CONFIGURE_DRIVE_BY_CONCURRENCY, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentConfigureDriveByConcurrency(int testComponentId, int* errId, int* errMsgLen)
{
	return TestComponentConfigureDriveByConcurrency(testComponentId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentConfigureDriveByConcurrency(JNIEnv* env, jobject caller)
{
	return JVoidTransaction(env, caller, NULL, TEST_COMPONENT, CMP__CONFIGURE_DRIVE_BY_CONCURRENCY, NULL);
}

// TestComponent Configure - Set DriveByThroughput
extern "C" __declspec(dllexport) int __cdecl TestComponentConfigureDriveByThroughput(int testComponentId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__CONFIGURE_DRIVE_BY_THROUGHPUT, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentConfigureDriveByThroughput(int testComponentId, int* errId, int* errMsgLen)
{
	return TestComponentConfigureDriveByThroughput(testComponentId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentConfigureDriveByThroughput(JNIEnv* env, jobject caller)
{
	return JVoidTransaction(env, caller, NULL, TEST_COMPONENT, CMP__CONFIGURE_DRIVE_BY_THROUGHPUT, NULL);
}

// TestComponent Configuration - Get PopulationSize
extern "C" __declspec(dllexport) int __cdecl TestComponentConfigurationGetPopulationSize(int testComponentId, unsigned int* populationSize, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__CONFIG_GET_POPULATION_SIZE, POPULATION_DESC, populationSize, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentConfigurationGetPopulationSize(int testComponentId, unsigned int* populationSize, int* errId, int* errMsgLen)
{
	return TestComponentConfigurationGetPopulationSize(testComponentId, populationSize, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentConfigurationGetPopulationSize(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, TEST_COMPONENT, CMP__CONFIG_GET_POPULATION_SIZE, POPULATION_DESC, NULL);
}

// TestComponent Configuration - Get PopulationExtra
extern "C" __declspec(dllexport) int __cdecl TestComponentConfigurationGetPopulationExtra(int testComponentId, unsigned int* populationExtra, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__CONFIG_GET_POPULATION_EXTRA, ADDITIONAL_USERS_DESC, populationExtra, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentConfigurationGetPopulationExtra(int testComponentId, unsigned int* populationExtra, int* errId, int* errMsgLen)
{
	return TestComponentConfigurationGetPopulationExtra(testComponentId, populationExtra, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentConfigurationGetPopulationExtra(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, TEST_COMPONENT, CMP__CONFIG_GET_POPULATION_EXTRA, ADDITIONAL_USERS_DESC, NULL);
}

// TestComponent Configuration - Get SimulatedWaitTime
extern "C" __declspec(dllexport) int __cdecl TestComponentConfigurationGetSimulatedWaitTime(int testComponentId, unsigned int* simulatedWaitTime, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__CONFIG_GET_SIMULATED_WAIT_TIME, SIMULATED_WAIT_TIME_DESC, simulatedWaitTime, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentConfigurationGetSimulatedWaitTime(int testComponentId, unsigned int* simulatedWaitTime, int* errId, int* errMsgLen)
{
	return TestComponentConfigurationGetSimulatedWaitTime(testComponentId, simulatedWaitTime, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentConfigurationGetSimulatedWaitTime(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, TEST_COMPONENT, CMP__CONFIG_GET_SIMULATED_WAIT_TIME, SIMULATED_WAIT_TIME_DESC, NULL);
}

// TestComponent Configuration - Get IsAutoRamp
extern "C" __declspec(dllexport) int __cdecl TestComponentConfigurationGetIsAutoRamp(int testComponentId, unsigned int* IsAutoRamp, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__CONFIG_GET_IS_AUTO_RAMP, AUTORAMP_DESC, IsAutoRamp, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentConfigurationGetIsAutoRamp(int testComponentId, unsigned int* IsAutoRamp, int* errId, int* errMsgLen)
{
	return TestComponentConfigurationGetIsAutoRamp(testComponentId, IsAutoRamp, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentConfigurationGetIsAutoRamp(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, TEST_COMPONENT, CMP__CONFIG_GET_IS_AUTO_RAMP, AUTORAMP_DESC, NULL);
}

// TestComponent Configuration - Get UserRampWait
extern "C" __declspec(dllexport) int __cdecl TestComponentConfigurationGetUserRampWait(int testComponentId, unsigned int* userRampWait, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__CONFIG_GET_USER_RAMP_WAIT, USERRAMP_PERIOD_DESC, userRampWait, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentConfigurationGetUserRampWait(int testComponentId, unsigned int* userRampWait, int* errId, int* errMsgLen)
{
	return TestComponentConfigurationGetUserRampWait(testComponentId, userRampWait, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentConfigurationGetUserRampWait(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, TEST_COMPONENT, CMP__CONFIG_GET_USER_RAMP_WAIT, USERRAMP_PERIOD_DESC, NULL);
}

// TestComponent Configuration - Get AutoRampMultiplier
extern "C" __declspec(dllexport) int __cdecl TestComponentConfigurationGetAutoRampMultiplier(int testComponentId, unsigned int* autoRampMultiplier, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__CONFIG_GET_AUTO_RAMP_MULTIPLIER, AUTORAMP_MULTIPLER_DESC, autoRampMultiplier, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentConfigurationGetAutoRampMultiplier(int testComponentId, unsigned int* autoRampMultiplier, int* errId, int* errMsgLen)
{
	return TestComponentConfigurationGetAutoRampMultiplier(testComponentId, autoRampMultiplier, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentConfigurationGetAutoRampMultiplier(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, TEST_COMPONENT, CMP__CONFIG_GET_AUTO_RAMP_MULTIPLIER, AUTORAMP_MULTIPLER_DESC, NULL);
}

// TestComponent Configuration - Get TaskSequentialPicker
extern "C" __declspec(dllexport) int __cdecl TestComponentConfigurationGetTaskSequentialPickerStartIndex(int testComponentId, unsigned int* taskSequentialPickerStartIndex, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__CONFIG_GET_TASK_SEQ_PICKER, TASK_SEQPICK_STARTINDEX_DESC, taskSequentialPickerStartIndex, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentConfigurationGetTaskSequentialPickerStartIndex(int testComponentId, unsigned int* taskSequentialPickerStartIndex, int* errId, int* errMsgLen)
{
	return TestComponentConfigurationGetTaskSequentialPickerStartIndex(testComponentId, taskSequentialPickerStartIndex, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentConfigurationGetTaskSequentialPickerStartIndex(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, TEST_COMPONENT, CMP__CONFIG_GET_TASK_SEQ_PICKER, TASK_SEQPICK_STARTINDEX_DESC, NULL);
}

// TestComponent Configure - TaskEdit - Set Variants
extern "C" __declspec(dllexport) int __cdecl TestComponentConfigureTaskEditSetVariants(int testComponentId, char* parameterName, char* variantsList, char* listSeparator, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__CONFIG_TASKEDIT_SET_VARIANTS, "ZZZ", PARAMETER_DESC, parameterName, VARIANTS_DESC, variantsList, LIST_SEPARATOR_DESC, listSeparator);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentConfigureTaskEditSetVariants(int testComponentId, char* parameterName, char* variantsList, char* listSeparator, int* errId, int* errMsgLen)
{
	return TestComponentConfigureTaskEditSetVariants(testComponentId, parameterName, variantsList, listSeparator, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentConfigureTaskEditSetVariants(JNIEnv* env, jobject caller, jstring jParameterName, jstring jVariantsList, jstring jListSeparator)
{
	return JVoidTransaction(env, caller, NULL, TEST_COMPONENT, CMP__CONFIG_TASKEDIT_SET_VARIANTS, "ZZZ", PARAMETER_DESC, jParameterName, VARIANTS_DESC, jVariantsList, LIST_SEPARATOR_DESC, jListSeparator);
}

// TestComponent Configure - Set PopulationSize
extern "C" __declspec(dllexport) int __cdecl TestComponentConfigurePopulationSize(int testComponentId, int populationSize, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__CONFIGURE_POPULATION_SIZE, "I", POPULATION_DESC, populationSize);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentConfigurePopulationSize(int testComponentId, int populationSize, int* errId, int* errMsgLen)
{
	return TestComponentConfigurePopulationSize(testComponentId, populationSize, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentConfigurePopulationSize(JNIEnv* env, jobject caller, jint populationSize)
{
	return JVoidTransaction(env, caller, NULL, TEST_COMPONENT, CMP__CONFIGURE_POPULATION_SIZE, "I", POPULATION_DESC, populationSize);
}

// TestComponent Configure - Set PopulationExtra
extern "C" __declspec(dllexport) int __cdecl TestComponentConfigurePopulationExtra(int testComponentId, int populationExtra, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__CONFIGURE_POPULATION_EXTRA, "I", ADDITIONAL_USERS_DESC, populationExtra);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentConfigurePopulationExtra(int testComponentId, int populationExtra, int* errId, int* errMsgLen)
{
	return TestComponentConfigurePopulationExtra(testComponentId, populationExtra, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentConfigurePopulationExtra(JNIEnv* env, jobject caller, jint populationExtra)
{
	return JVoidTransaction(env, caller, NULL, TEST_COMPONENT, CMP__CONFIGURE_POPULATION_EXTRA, "I", ADDITIONAL_USERS_DESC, populationExtra);
}

// TestComponent Configure - Set SimulatedWaitTime
extern "C" __declspec(dllexport) int __cdecl TestComponentConfigureSimulatedWaitTime(int testComponentId, int wait, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__CONFIGURE_SIMULATED_WAIT_TIME, "I", SIMULATED_WAIT_TIME_DESC, wait);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentConfigureSimulatedWaitTime(int testComponentId, int wait, int* errId, int* errMsgLen)
{
	return TestComponentConfigureSimulatedWaitTime(testComponentId, wait, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentConfigureSimulatedWaitTime(JNIEnv* env, jobject caller, jint wait)
{
	return JVoidTransaction(env, caller, NULL, TEST_COMPONENT, CMP__CONFIGURE_SIMULATED_WAIT_TIME, "I", SIMULATED_WAIT_TIME_DESC, wait);
}

// TestComponent Configure - Set UserRamp
extern "C" __declspec(dllexport) int __cdecl TestComponentConfigureUserRamp(int testComponentId, int userRampPeriod, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__CONFIGURE_USER_RAMP, "I", USERRAMP_PERIOD_DESC, userRampPeriod);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentConfigureUserRamp(int testComponentId, int userRampPeriod, int* errId, int* errMsgLen)
{
	return TestComponentConfigureUserRamp(testComponentId, userRampPeriod, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentConfigureUserRamp(JNIEnv* env, jobject caller, jint userRampPeriod)
{
	return JVoidTransaction(env, caller, NULL, TEST_COMPONENT, CMP__CONFIGURE_USER_RAMP, "I", USERRAMP_PERIOD_DESC, userRampPeriod);
}

// TestComponent Configure - Set AutoRamp
extern "C" __declspec(dllexport) int __cdecl TestComponentConfigureAutoRamp(int testComponentId, float autoRampMultiplier, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__CONFIGURE_AUTO_RAMP, "I", AUTORAMP_MULTIPLER_DESC, (int)(1000 * autoRampMultiplier));
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentConfigureAutoRamp(int testComponentId, float autoRampMultiplier, int* errId, int* errMsgLen)
{
	return TestComponentConfigureAutoRamp(testComponentId, autoRampMultiplier, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentConfigureAutoRamp(JNIEnv* env, jobject caller, jfloat autoRampMultiplier)
{
	return JVoidTransaction(env, caller, NULL, TEST_COMPONENT, CMP__CONFIGURE_AUTO_RAMP, "I", AUTORAMP_MULTIPLER_DESC, (jint)(1000 * autoRampMultiplier));
}

// TestComponent Configure - Set TaskSequentialPickerStartIndex
extern "C" __declspec(dllexport) int __cdecl TestComponentConfigureTaskSequentialPickerStartIndex(int testComponentId, int taskSequentialPickerStartIndex, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__CONFIGURE_TASK_SEQ_PICKER, "I", TASK_SEQPICK_STARTINDEX_DESC, taskSequentialPickerStartIndex);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentConfigureTaskSequentialPickerStartIndex(int testComponentId, int taskSequentialPickerStartIndex, int* errId, int* errMsgLen)
{
	return TestComponentConfigureTaskSequentialPickerStartIndex(testComponentId, taskSequentialPickerStartIndex, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentConfigureTaskSequentialPickerStartIndex(JNIEnv* env, jobject caller, jint taskSequentialPickerStartIndex)
{
	return JVoidTransaction(env, caller, NULL, TEST_COMPONENT, CMP__CONFIGURE_TASK_SEQ_PICKER, "I", TASK_SEQPICK_STARTINDEX_DESC, taskSequentialPickerStartIndex);
}

//////////////////////////////// TestComponent Runtime ////////////////////////////////

// TestComponent Runtime - Set DrivingConcurrency
extern "C" __declspec(dllexport) int __cdecl TestComponentSetDrivingConcurrency(int testComponentId, int concurrency, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__SET_DRIVING_CONCURRENCY, "I", DRIVING_CONCURRENCY_DESC, concurrency);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentSetDrivingConcurrency(int testComponentId, int concurrency, int* errId, int* errMsgLen)
{
	return TestComponentSetDrivingConcurrency(testComponentId, concurrency, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentSetDrivingConcurrency(JNIEnv* env, jobject caller, jint concurrency)
{
	return JVoidTransaction(env, caller, NULL, TEST_COMPONENT, CMP__SET_DRIVING_CONCURRENCY, "I", DRIVING_CONCURRENCY_DESC, concurrency);
}

// TestComponent Runtime - Set DrivingPeriod
extern "C" __declspec(dllexport) int __cdecl TestComponentSetDrivingPeriod(int testComponentId, int period, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__SET_DRIVING_PERIOD, "I", DRIVING_PERIOD_DESC, period);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentSetDrivingPeriod(int testComponentId, int period, int* errId, int* errMsgLen)
{
	return TestComponentSetDrivingPeriod(testComponentId, period, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentSetDrivingPeriod(JNIEnv* env, jobject caller, jint period)
{
	return JVoidTransaction(env, caller, NULL, TEST_COMPONENT, CMP__SET_DRIVING_PERIOD, "I", DRIVING_PERIOD_DESC, period);
}

// TestComponent Runtime - Set SimulatedWaitTime
extern "C" __declspec(dllexport) int __cdecl TestComponentSetSimulatedWaitTime(int testComponentId, int wait, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__SET_SIMULATED_WAIT_TIME, "I", SIMULATED_WAIT_TIME_DESC, wait);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentSetSimulatedWaitTime(int testComponentId, int wait, int* errId, int* errMsgLen)
{
	return TestComponentSetSimulatedWaitTime(testComponentId, wait, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentSetSimulatedWaitTime(JNIEnv* env, jobject caller, jint wait)
{
	return JVoidTransaction(env, caller, NULL, TEST_COMPONENT, CMP__SET_SIMULATED_WAIT_TIME, "I", SIMULATED_WAIT_TIME_DESC, wait);
}

// TestComponent Runtime - Set AutoRampMultiplier
extern "C" __declspec(dllexport) int __cdecl TestComponentSetConcurrencyAutoRampMultiplier(int testComponentId, float multiplier, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__SET_CONCURRENCY_RAMP_MULTIPLIER, "F", AUTORAMP_MULTIPLER_DESC, multiplier);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentSetConcurrencyAutoRampMultiplier(int testComponentId, float multiplier, int* errId, int* errMsgLen)
{
	return TestComponentSetConcurrencyAutoRampMultiplier(testComponentId, multiplier, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentSetConcurrencyAutoRampMultiplier(JNIEnv* env, jobject caller, jfloat multiplier)
{
	return JVoidTransaction(env, caller, NULL, TEST_COMPONENT, CMP__SET_CONCURRENCY_RAMP_MULTIPLIER, "F", AUTORAMP_MULTIPLER_DESC, multiplier);
}

// TestComponent Runtime - Set UserRampPeriod
extern "C" __declspec(dllexport) int __cdecl TestComponentSetConcurrencyUserRampPeriod(int testComponentId, int period, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__SET_CONCURRENCY_RAMP_PERIOD, "I", USERRAMP_PERIOD_DESC, period);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentSetConcurrencyUserRampPeriod(int testComponentId, int period, int* errId, int* errMsgLen)
{
	return TestComponentSetConcurrencyUserRampPeriod(testComponentId, period, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentSetConcurrencyUserRampPeriod(JNIEnv* env, jobject caller, jint period)
{
	return JVoidTransaction(env, caller, NULL, TEST_COMPONENT, CMP__SET_CONCURRENCY_RAMP_PERIOD, "I", USERRAMP_PERIOD_DESC, period);
}

// TestComponent Runtime - Set ScriptWaitMultiplier
extern "C" __declspec(dllexport) int __cdecl TestComponentSetScriptWaitMultiplier(int testComponentId, float multiplier, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__SET_SCRIPT_WAIT_MULTIPLIER, "F", SCRIPT_WAIT_MULTIPLIER_DESC, multiplier);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentSetScriptWaitMultiplier(int testComponentId, float multiplier, int* errId, int* errMsgLen)
{
	return TestComponentSetScriptWaitMultiplier(testComponentId, multiplier, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentSetScriptWaitMultiplier(JNIEnv* env, jobject caller, jfloat multiplier)
{
	return JVoidTransaction(env, caller, NULL, TEST_COMPONENT, CMP__SET_SCRIPT_WAIT_MULTIPLIER, "F", SCRIPT_WAIT_MULTIPLIER_DESC, multiplier);
}

// TestComponent Runtime - Set Drive-By-Concurrency (set drive mode)
extern "C" __declspec(dllexport) int __cdecl TestComponentSetDriveByConcurrency(int testComponentId, int driveByConcurrency, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__SET_DRIVE_BY_CONCURRENCY, "I", DRIVING_MODE_DESC, driveByConcurrency);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentSetDriveByConcurrency(int testComponentId, int driveByConcurrency, int* errId, int* errMsgLen)
{
	return  TestComponentSetDriveByConcurrency(testComponentId, driveByConcurrency, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentSetDriveByConcurrency(JNIEnv* env, jobject caller, jboolean driveByConcurrency)
{
	return JVoidTransaction(env, caller, NULL, TEST_COMPONENT, CMP__SET_DRIVE_BY_CONCURRENCY, "I", DRIVING_MODE_DESC, driveByConcurrency);
}

// TestComponent Runtime - Set AutoRamp (set auto-ramping on/off)
extern "C" __declspec(dllexport) int __cdecl TestComponentSetAutoRamp(int testComponentId, int autoRamp, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__SET_AUTO_RAMP, "I", AUTORAMP_DESC, autoRamp);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentSetAutoRamp(int testComponentId, int autoRamp, int* errId, int* errMsgLen)
{
	return TestComponentSetAutoRamp(testComponentId, autoRamp, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentSetAutoRamp(JNIEnv* env, jobject caller, jboolean autoRamp)
{
	return JVoidTransaction(env, caller, NULL, TEST_COMPONENT, CMP__SET_AUTO_RAMP, "I", AUTORAMP_DESC, autoRamp);
}

// TestComponent Runtime - Start Segment
extern "C" __declspec(dllexport) int __cdecl TestComponentSegmentStart(int testComponentId, char* segmentName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__START_SEGMENT, "Z", SEGMENT_NAME_DESC, segmentName);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentSegmentStart(int testComponentId, char* segmentName, int* errId, int* errMsgLen)
{
	return TestComponentSegmentStart(testComponentId, segmentName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniSegmentStart(JNIEnv* env, jobject caller, jstring jSegmentName)
{
	return JVoidTransaction(env, caller, NULL, TEST_COMPONENT, CMP__START_SEGMENT, "Z", SEGMENT_NAME_DESC, jSegmentName);
}

// TestComponent Runtime - Finish Segment
extern "C" __declspec(dllexport) int __cdecl TestComponentSegmentFinish(int testComponentId, char* segmentName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__FINISH_SEGMENT, "Z", SEGMENT_NAME_DESC, segmentName);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentSegmentFinish(int testComponentId, char* segmentName, int* errId, int* errMsgLen)
{
	return TestComponentSegmentFinish(testComponentId, segmentName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniSegmentFinish(JNIEnv* env, jobject caller, jstring jSegmentName)
{
	return JVoidTransaction(env, caller, NULL, TEST_COMPONENT, CMP__FINISH_SEGMENT, "Z", SEGMENT_NAME_DESC, jSegmentName);
}

// TestComponent Runtime - Get DrivingConcurrency
extern "C" __declspec(dllexport) int __cdecl TestComponentGetDrivingConcurrency(int testComponentId, unsigned int* concurrency, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__GET_DRIVING_CONCURRENCY, DRIVING_CONCURRENCY_DESC, concurrency, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentGetDrivingConcurrency(int testComponentId, unsigned int* concurrency, int* errId, int* errMsgLen)
{
	return TestComponentGetDrivingConcurrency(testComponentId, concurrency, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentGetDrivingConcurrency(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, TEST_COMPONENT, CMP__GET_DRIVING_CONCURRENCY, DRIVING_CONCURRENCY_DESC, NULL);
}

// TestComponent Runtime - Get DrivingPeriod
extern "C" __declspec(dllexport) int __cdecl TestComponentGetDrivingPeriod(int testComponentId, unsigned int* period, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__GET_DRIVING_PERIOD, DRIVING_PERIOD_DESC, period, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentGetDrivingPeriod(int testComponentId, unsigned int* period, int* errId, int* errMsgLen)
{
	return TestComponentGetDrivingPeriod(testComponentId, period, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentGetDrivingPeriod(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, TEST_COMPONENT, CMP__GET_DRIVING_PERIOD, DRIVING_PERIOD_DESC, NULL);
}

// TestComponent Runtime - Get SimulatedWaitTime
extern "C" __declspec(dllexport) int __cdecl TestComponentGetSimulatedWaitTime(int testComponentId, unsigned int* wait, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__GET_SIMULATED_WAIT_TIME, SIMULATED_WAIT_TIME_DESC, wait, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentGetSimulatedWaitTime(int testComponentId, unsigned int* wait, int* errId, int* errMsgLen)
{
	return TestComponentGetSimulatedWaitTime(testComponentId, wait, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentGetSimulatedWaitTime(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, TEST_COMPONENT, CMP__GET_SIMULATED_WAIT_TIME, SIMULATED_WAIT_TIME_DESC, NULL);
}

// TestComponent Runtime - Get AutoRampMultiplier
extern "C" __declspec(dllexport) int __cdecl TestComponentGetConcurrencyAutoRampMultiplier(int testComponentId, float* multiplier, int* errId, int* errMsgLen)
{
	return FloatTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__GET_CONCURRENCY_RAMP_MULTIPLIER, AUTORAMP_MULTIPLER_DESC, multiplier, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentGetConcurrencyAutoRampMultiplier(int testComponentId, float* multiplier, int* errId, int* errMsgLen)
{
	return TestComponentGetConcurrencyAutoRampMultiplier(testComponentId, multiplier, errId, errMsgLen);
}
extern "C" JNIEXPORT jfloat JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentGetConcurrencyAutoRampMultiplier(JNIEnv* env, jobject caller)
{
	return JFloatTransaction(env, caller, NULL, TEST_COMPONENT, CMP__GET_CONCURRENCY_RAMP_MULTIPLIER, AUTORAMP_MULTIPLER_DESC, NULL);
}

// TestComponent Runtime - Get UserRampPeriod
extern "C" __declspec(dllexport) int __cdecl TestComponentGetConcurrencyUserRampPeriod(int testComponentId, unsigned int* period, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__GET_CONCURRENCY_RAMP_PERIOD, USERRAMP_PERIOD_DESC, period, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentGetConcurrencyUserRampPeriod(int testComponentId, unsigned int* period, int* errId, int* errMsgLen)
{
	return TestComponentGetConcurrencyUserRampPeriod(testComponentId, period, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentGetConcurrencyUserRampPeriod(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, TEST_COMPONENT, CMP__GET_CONCURRENCY_RAMP_PERIOD, USERRAMP_PERIOD_DESC, NULL);
}

// TestComponent Runtime - Get ScriptWaitMultiplier
extern "C" __declspec(dllexport) int __cdecl TestComponentGetScriptWaitMultiplier(int testComponentId, float* multiplier, int* errId, int* errMsgLen)
{
	return FloatTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__GET_SCRIPT_WAIT_MULTIPLIER, SCRIPT_WAIT_MULTIPLIER_DESC, multiplier, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentGetScriptWaitMultiplier(int testComponentId, float* multiplier, int* errId, int* errMsgLen)
{
	return TestComponentGetScriptWaitMultiplier(testComponentId, multiplier, errId, errMsgLen);
}
extern "C" JNIEXPORT jfloat JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentGetScriptWaitMultiplier(JNIEnv* env, jobject caller)
{
	return JFloatTransaction(env, caller, NULL, TEST_COMPONENT, CMP__GET_SCRIPT_WAIT_MULTIPLIER, SCRIPT_WAIT_MULTIPLIER_DESC, NULL);
}

// TestComponent Runtime - Get Drive-By-Concurrency (get drive mode)
extern "C" __declspec(dllexport) int __cdecl TestComponentGetDriveByConcurrency(int testComponentId, unsigned int* driveByConcurrency, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__GET_DRIVE_BY_CONCURRENCY, DRIVING_MODE_DESC, driveByConcurrency, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentGetDriveByConcurrency(int testComponentId, unsigned int* driveByConcurrency, int* errId, int* errMsgLen)
{
	return TestComponentGetDriveByConcurrency(testComponentId, driveByConcurrency, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentGetDriveByConcurrency(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, TEST_COMPONENT, CMP__GET_DRIVE_BY_CONCURRENCY, DRIVING_MODE_DESC, NULL);
}

// TestComponent Runtime - Get AutoRamp (is auto-ramping on)
extern "C" __declspec(dllexport) int __cdecl TestComponentGetAutoRamp(int testComponentId, unsigned int* autoRamp, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__GET_AUTO_RAMP, AUTORAMP_DESC, autoRamp, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentGetAutoRamp(int testComponentId, unsigned int* autoRamp, int* errId, int* errMsgLen)
{
	return TestComponentGetAutoRamp(testComponentId, autoRamp, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentGetAutoRamp(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, TEST_COMPONENT, CMP__GET_AUTO_RAMP, AUTORAMP_DESC, NULL);
}

// TestComponent Runtime - Get Initialise-Success-Count
extern "C" __declspec(dllexport) int __cdecl TestComponentGetInitialiseSuccessCount(int testComponentId, unsigned int* initialiseSuccessCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__GET_INITIALISE_SUCCESS_COUNT, INITIALISE_SUCCESS_COUNT_DESC, initialiseSuccessCount, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentGetInitialiseSuccessCount(int testComponentId, unsigned int* initialiseSuccessCount, int* errId, int* errMsgLen)
{
	return TestComponentGetInitialiseSuccessCount(testComponentId, initialiseSuccessCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentGetInitialiseSuccessCount(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, TEST_COMPONENT, CMP__GET_INITIALISE_SUCCESS_COUNT, INITIALISE_SUCCESS_COUNT_DESC, NULL);
}

// TestComponent Runtime - Get Finalise-Success-Count
extern "C" __declspec(dllexport) int __cdecl TestComponentGetFinaliseSuccessCount(int testComponentId, unsigned int* finaliseSuccessCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, testComponentId, CMP__GET_FINALISE_SUCCESS_COUNT, FINALISE_SUCCESS_COUNT_DESC, finaliseSuccessCount, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentGetFinaliseSuccessCount(int testComponentId, unsigned int* finaliseSuccessCount, int* errId, int* errMsgLen)
{
	return TestComponentGetFinaliseSuccessCount(testComponentId, finaliseSuccessCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentGetFinaliseSuccessCount(JNIEnv* env, jobject caller)
{
	return JIntTransaction(env, caller, NULL, TEST_COMPONENT, CMP__GET_FINALISE_SUCCESS_COUNT, FINALISE_SUCCESS_COUNT_DESC, NULL);
}

// Get Connector
extern "C" __declspec(dllexport) int __cdecl TestComponentGetConnector(int id, char* connector, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, id, CMP__GET_CONNECTOR, CONNECTOR_DESC, connector, capacity, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentGetConnector(int id, char* connector, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return TestComponentGetConnector(id, connector, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentGetConnector(JNIEnv* env, jobject caller)
{
	return JStringTransaction(env, caller, NULL, TEST_COMPONENT, CMP__GET_CONNECTOR, CONNECTOR_DESC, 64, NULL);
}

// Component - GetLatestConcurrency
extern "C" __declspec(dllexport) int __cdecl TestComponentGetLatestConcurrency(int id, char* timerName, unsigned int* concurrency, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, id, CMP__GET_LATEST_CONCURRENCY, CONCURRENCY_DESC, concurrency, "Z", TIMER_NAME_DESC, timerName);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentGetLatestConcurrency(int id, char* timerName, unsigned int* concurrency, int* errId, int* errMsgLen)
{
	return TestComponentGetLatestConcurrency(id, timerName, concurrency, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentGetLatestConcurrency(JNIEnv* env, jobject caller, jstring timerName)
{
	return JIntTransaction(env, caller, NULL, TEST_COMPONENT, CMP__GET_LATEST_CONCURRENCY, CONCURRENCY_DESC, "Z", TIMER_NAME_DESC, timerName);
}

// Component - GetLatestIterations
extern "C" __declspec(dllexport) int __cdecl TestComponentGetLatestIterations(int id, char* timerName, unsigned int* iterations, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, id, CMP__GET_LATEST_ITERATIONS, ITERATIONS_DESC, iterations, "Z", TIMER_NAME_DESC, timerName);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentGetLatestIterations(int id, char* timerName, unsigned int* iterations, int* errId, int* errMsgLen)
{
	return TestComponentGetLatestIterations(id, timerName, iterations, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentGetLatestIterations(JNIEnv* env, jobject caller, jstring timerName)
{
	return JIntTransaction(env, caller, NULL, TEST_COMPONENT, CMP__GET_LATEST_ITERATIONS, ITERATIONS_DESC, "Z", TIMER_NAME_DESC, timerName);
}

// Component - GetLatestResponseTimeStamp
extern "C" __declspec(dllexport) int __cdecl TestComponentGetLatestResponseTimeStamp(int id, char* timerName, long long* timeStamp, int* errId, int* errMsgLen)
{
	return LongTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, id, CMP__GET_LATEST_RESPONSE_TIMESTAMP, TIMESTAMP_DESC, timeStamp, "Z", TIMER_NAME_DESC, timerName);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentGetLatestResponseTimeStamp(int id, char* timerName, long long* timeStamp, int* errId, int* errMsgLen)
{
	return TestComponentGetLatestResponseTimeStamp(id, timerName, timeStamp, errId, errMsgLen);
}
extern "C" JNIEXPORT jlong JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentGetLatestResponseTimeStamp(JNIEnv* env, jobject caller, jstring timerName)
{
	return JLongTransaction(env, caller, NULL, TEST_COMPONENT, CMP__GET_LATEST_RESPONSE_TIMESTAMP, TIMESTAMP_DESC, "Z", TIMER_NAME_DESC, timerName);
}


// Component - GetLatestResponseTime
extern "C" __declspec(dllexport) int __cdecl TestComponentGetLatestResponseTime(int id, char* timerName, unsigned int* responseTime, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, id, CMP__GET_LATEST_RESPONSE_TIME, RESPONSE_TIME_DESC, responseTime, "Z", TIMER_NAME_DESC, timerName);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentGetLatestResponseTime(int id, char* timerName, unsigned int* responseTime, int* errId, int* errMsgLen)
{
	return TestComponentGetLatestResponseTime(id, timerName, responseTime, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentGetLatestResponseTime(JNIEnv* env, jobject caller, jstring timerName)
{
	return JIntTransaction(env, caller, NULL, TEST_COMPONENT, CMP__GET_LATEST_RESPONSE_TIME, RESPONSE_TIME_DESC, "Z", TIMER_NAME_DESC, timerName);
}

// Component - GetLatestWaitTime
extern "C" __declspec(dllexport) int __cdecl TestComponentGetLatestResponseWait(int id, char* timerName, unsigned int* waitTime, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, id, CMP__GET_LATEST_RESPONSE_WAIT, WAIT_TIME_DESC, waitTime, "Z", TIMER_NAME_DESC, timerName);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentGetLatestResponseWait(int id, char* timerName, unsigned int* waitTime, int* errId, int* errMsgLen)
{
	return TestComponentGetLatestResponseWait(id, timerName, waitTime, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentGetLatestResponseWait(JNIEnv* env, jobject caller, jstring timerName)
{
	return JIntTransaction(env, caller, NULL, TEST_COMPONENT, CMP__GET_LATEST_RESPONSE_WAIT, WAIT_TIME_DESC, "Z", TIMER_NAME_DESC, timerName);
}

// Component - GetLatestApiFailsCount
extern "C" __declspec(dllexport) int __cdecl TestComponentGetLatestResponseFails(int id, char* timerName, unsigned int* apiFailsCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, id, CMP__GET_LATEST_RESPONSE_FAILS, API_FAILS_COUNT_DESC, apiFailsCount, "Z", TIMER_NAME_DESC, timerName);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentGetLatestResponseFails(int id, char* timerName, unsigned int* apiFailsCount, int* errId, int* errMsgLen)
{
	return TestComponentGetLatestResponseFails(id, timerName, apiFailsCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentGetLatestResponseFails(JNIEnv* env, jobject caller, jstring timerName)
{
	return JIntTransaction(env, caller, NULL, TEST_COMPONENT, CMP__GET_LATEST_RESPONSE_FAILS, API_FAILS_COUNT_DESC, "Z", TIMER_NAME_DESC, timerName);
}

// Component - TakeMeasurement
extern "C" __declspec(dllexport) int __cdecl TestComponentTakeMeasurement(int id, char* timerName, char* metric, char* aggregation, char* windowType, int windowSize, int enforceFullWindow, float* measurement, int* errId, int* errMsgLen)
{
	return FloatTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, id, CMP__TAKE_MEASUREMENT, FLOAT_VALUE_DESC, measurement, "ZZZZII", TIMER_NAME_DESC, timerName, METRIC_DESC, metric, AGGREGATION_DESC, aggregation, WINDOW_TYPE_DESC, windowType, WINDOW_SIZE_DESC, windowSize, ENFORCE_FULL_WINDOW_DESC, enforceFullWindow);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentTakeMeasurement(int id, char* timerName, char* metric, char* aggregation, char* windowType, int windowSize, int enforceFullWindow, float* measurement, int* errId, int* errMsgLen)
{
	return TestComponentTakeMeasurement(id, timerName, metric, aggregation, windowType, windowSize, enforceFullWindow, measurement, errId, errMsgLen);
}
extern "C" JNIEXPORT jfloat JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentTakeMeasurement(JNIEnv* env, jobject caller, jstring timerName, jstring metric, jstring aggregation, jstring windowType, jint windowSize, jint enforceFullWindow)
{
	return JFloatTransaction(env, caller, NULL, TEST_COMPONENT, CMP__TAKE_MEASUREMENT, FLOAT_VALUE_DESC, "ZZZZII", TIMER_NAME_DESC, timerName, METRIC_DESC, metric, AGGREGATION_DESC, aggregation, WINDOW_TYPE_DESC, windowType, WINDOW_SIZE_DESC, windowSize, ENFORCE_FULL_WINDOW_DESC, enforceFullWindow);
}

// Component - AwaitMeasurement
extern "C" __declspec(dllexport) int __cdecl TestComponentAwaitMeasurement(int id, char* timerName, char* metric, char* aggregation, char* windowType, int windowSize, int enforceFullWindow, float threshold, int isUpperLimit, int timeout, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TEST_COMPONENT, id, CMP__AWAIT_MEASUREMENT, "ZZZZIIFII", TIMER_NAME_DESC, timerName, METRIC_DESC, metric, AGGREGATION_DESC, aggregation, WINDOW_TYPE_DESC, windowType, WINDOW_SIZE_DESC, windowSize, ENFORCE_FULL_WINDOW_DESC, enforceFullWindow, THRESHOLD_DESC, threshold, IS_UPPER_DESC, isUpperLimit, TIMEOUT_DESC, timeout);
}
extern "C" __declspec(dllexport) int __stdcall StdTestComponentAwaitMeasurement(int id, char* timerName, char* metric, char* aggregation, char* windowType, int windowSize, int enforceFullWindow, float threshold, int isUpperLimit, int timeout, int* errId, int* errMsgLen)
{
	return TestComponentAwaitMeasurement(id, timerName, metric, aggregation, windowType, windowSize, enforceFullWindow, threshold, isUpperLimit, timeout, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentAwaitMeasurement(JNIEnv* env, jobject caller, jstring timerName, jstring metric, jstring aggregation, jstring windowType, jint windowSize, jint enforceFullWindow, jfloat threshold, jint isUpperLimit, jint timeout)
{
	return JVoidTransaction(env, caller, NULL, TEST_COMPONENT, CMP__AWAIT_MEASUREMENT, "ZZZZIIFII", TIMER_NAME_DESC, timerName, METRIC_DESC, metric, AGGREGATION_DESC, aggregation, WINDOW_TYPE_DESC, windowType, WINDOW_SIZE_DESC, windowSize, ENFORCE_FULL_WINDOW_DESC, enforceFullWindow, THRESHOLD_DESC, threshold, IS_UPPER_DESC, isUpperLimit, TIMEOUT_DESC, timeout);
}