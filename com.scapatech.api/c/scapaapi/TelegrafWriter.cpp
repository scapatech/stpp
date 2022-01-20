#include "scapaapi.hpp"

// TelegrafWriterCreate
extern "C" __declspec(dllexport) int __cdecl TelegrafWriterCreate(int testControllerId, int* writerId, char* config, int period, int* errId, int* errMsgLen)
{
	return CreateTelegrafWriter(NULL, errId, errMsgLen, NULL, testControllerId, writerId, config, period);
}
extern "C" __declspec(dllexport) int __stdcall StdTelegrafWriterCreate(int testControllerId, int* writerId, char* config, int period, int* errId, int* errMsgLen)
{
	return TelegrafWriterCreate(testControllerId, writerId, config, period, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTelegrafWriter_jniTelegrafWriterCreate(JNIEnv* env, jobject caller)
{
	return JCreateTelegrafWriter(env, caller, NULL);
}

// TelegrafWriterDestroy
extern "C" __declspec(dllexport) int __cdecl TelegrafWriterDestroy(int writerId, int* errId, int* errMsgLen)
{
	return DestroyTelegrafWriter(NULL, errId, errMsgLen, NULL, writerId);
}
extern "C" __declspec(dllexport) int __stdcall StdTelegrafWriterDestroy(int writerId, int* errId, int* errMsgLen)
{
	return TelegrafWriterDestroy(writerId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTelegrafWriter_jniTelegrafWriterDestroy(JNIEnv* env, jobject caller)
{
	return JDestroyTelegrafWriter(env, caller, NULL);
}

// TelegrafWriterExcludeTestComponent
extern "C" __declspec(dllexport) int __cdecl TelegrafWriterExcludeTestComponent(int writerId, int testComponentId, int* errId, int* errMsgLen)
{
	return ExcludeComponentFromTelegrafWriter(NULL, errId, errMsgLen, NULL, writerId, testComponentId, TRUE);
}
extern "C" __declspec(dllexport) int __stdcall StdTelegrafWriterExcludeTestComponent(int writerId, int testComponentId, int* errId, int* errMsgLen)
{
	return TelegrafWriterExcludeTestComponent(writerId, testComponentId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTelegrafWriter_jniTelegrafWriterExcludeTestComponent(JNIEnv* env, jobject caller, jint jTestComponentId)
{
	return JExcludeComponentFromTelegrafWriter(env, caller, NULL, jTestComponentId, TRUE);
}

// TelegrafWriterIncludeTestComponent
extern "C" __declspec(dllexport) int __cdecl TelegrafWriterIncludeTestComponent(int writerId, int testComponentId, int* errId, int* errMsgLen)
{
	return ExcludeComponentFromTelegrafWriter(NULL, errId, errMsgLen, NULL, writerId, testComponentId, FALSE);
}
extern "C" __declspec(dllexport) int __stdcall StdTelegrafWriterIncludeTestComponent(int writerId, int testComponentId, int* errId, int* errMsgLen)
{
	return TelegrafWriterIncludeTestComponent(writerId, testComponentId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTelegrafWriter_jniTelegrafWriterIncludeTestComponent(JNIEnv* env, jobject caller, jint jTestComponentId)
{
	return JExcludeComponentFromTelegrafWriter(env, caller, NULL, jTestComponentId, FALSE);
}

// TelegrafWriterOn
extern "C" __declspec(dllexport) int __cdecl TelegrafWriterOn(int writerId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TELEGRAF_WRITER, writerId, STC_TELEGRAF_WRITER__ON, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTelegrafWriterOn(int writerId, int* errId, int* errMsgLen)
{
	return TelegrafWriterOn(writerId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTelegrafWriter_jniTelegrafWriterOn(JNIEnv* env, jobject caller)
{
	return JVoidTransaction(env, caller, NULL, TELEGRAF_WRITER, STC_TELEGRAF_WRITER__ON, NULL);
}

// TelegrafWriterOff
extern "C" __declspec(dllexport) int __cdecl TelegrafWriterOff(int writerId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TELEGRAF_WRITER, writerId, STC_TELEGRAF_WRITER__OFF, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdTelegrafWriterOff(int writerId, int* errId, int* errMsgLen)
{
	return TelegrafWriterOff(writerId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTelegrafWriter_jniTelegrafWriterOff(JNIEnv* env, jobject caller)
{
	return JVoidTransaction(env, caller, NULL, TELEGRAF_WRITER, STC_TELEGRAF_WRITER__OFF, NULL);
}

// TelegrafWriterSetTag
extern "C" __declspec(dllexport) int __cdecl TelegrafWriterSetTag(int writerId, char* tagName, char* tagValue, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TELEGRAF_WRITER, writerId, STC_TELEGRAF_WRITER__SET_TAG, "ZZ",	TAG_NAME_DESC, tagName, TAG_VALUE_DESC, tagValue);
}
extern "C" __declspec(dllexport) int __stdcall StdTelegrafWriterSetTag(int writerId, char* tagName, char* tagValue, int* errId, int* errMsgLen)
{
	return TelegrafWriterSetTag(writerId, tagName, tagValue, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTelegrafWriter_jniTelegrafWriterSetTag(JNIEnv* env, jobject caller, jstring jTagName, jstring jTagValue)
{
	return JVoidTransaction(env, caller, NULL, TELEGRAF_WRITER, STC_TELEGRAF_WRITER__SET_TAG, "ZZ", TAG_NAME_DESC, jTagName, TAG_VALUE_DESC, jTagValue);
}

// TelegrafWriterIncludeTag
extern "C" __declspec(dllexport) int __cdecl TelegrafWriterIncludeTag(int writerId, char* tagName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TELEGRAF_WRITER, writerId, STC_TELEGRAF_WRITER__INCLUDE_TAG, "Z", TAG_NAME_DESC, tagName);
}
extern "C" __declspec(dllexport) int __stdcall StdTelegrafWriterIncludeTag(int writerId, char* tagName, int* errId, int* errMsgLen)
{
	return TelegrafWriterIncludeTag(writerId, tagName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTelegrafWriter_jniTelegrafWriterIncludeTag(JNIEnv* env, jobject caller, jstring jTagName)
{
	return JVoidTransaction(env, caller, NULL, TELEGRAF_WRITER, STC_TELEGRAF_WRITER__INCLUDE_TAG, "Z", TAG_NAME_DESC, jTagName);
}

// TelegrafWriterExcludeTag
extern "C" __declspec(dllexport) int __cdecl TelegrafWriterExcludeTag(int writerId, char* tagName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, TELEGRAF_WRITER, writerId, STC_TELEGRAF_WRITER__EXCLUDE_TAG, "Z", TAG_NAME_DESC, tagName);
}
extern "C" __declspec(dllexport) int __stdcall StdTelegrafWriterExcludeTag(int writerId, char* tagName, int* errId, int* errMsgLen)
{
	return TelegrafWriterExcludeTag(writerId, tagName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTelegrafWriter_jniTelegrafWriterExcludeTag(JNIEnv* env, jobject caller, jstring jTagName)
{
	return JVoidTransaction(env, caller, NULL, TELEGRAF_WRITER, STC_TELEGRAF_WRITER__EXCLUDE_TAG, "Z", TAG_NAME_DESC, jTagName);
}


