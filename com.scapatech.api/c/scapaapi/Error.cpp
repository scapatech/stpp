#include "scapaapi.hpp"

// Get Error Message
int GetErrorMessageImpl(char* methodDesc, int id, char* msg, unsigned int* capacity)
{
	return logger->GetErrorMessage(id, msg, capacity);
}
extern "C" __declspec(dllexport) int __cdecl GetErrorMessage(int errorID, char* msg, unsigned int* capacity)
{
	return GetErrorMessageImpl("GetErrorMessage", errorID, msg, capacity);
}
extern "C" __declspec(dllexport) int __stdcall StdGetErrorMessage(int errorID, char* msg, unsigned int* capacity)
{
	return GetErrorMessageImpl("StdGetErrorMessage", errorID, msg, capacity);
}

// Get Error Type Name
int GetErrTypeNameImpl(char* methodDesc, int errType, char* name, unsigned int* capacity)
{
	logger->GetErrTypeName(errType, name, capacity);
	return SUCCESS;
}
extern "C" __declspec(dllexport) int __cdecl GetErrTypeName(int errType, char* name, unsigned int* capacity)
{
	return GetErrTypeNameImpl("GetErrTypeName", errType, name, capacity);
}
extern "C" __declspec(dllexport) int __stdcall StdGetErrTypeName(int errType, char* name, unsigned int* capacity)
{
	return GetErrTypeNameImpl("StdGetErrTypeName", errType, name, capacity);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiException_jniGetErrTypeName(JNIEnv* env, jobject caller)
{
	char methodDesc[] = "jniGetErrTypeName";
	int result = FAILURE;

	int errType;
	int errId = 0;
	int errMsgLen = 0;

	unsigned int capacity = MAX_ERRTYPE_NAME_LEN;
	char* errTypeName = (char*)malloc(sizeof(char) * capacity);
	memset(errTypeName, NULL, capacity);

	if ((result = GetIntFromJObject(&errId, &errMsgLen, methodDesc, env, caller, "getType", &errType)) == SUCCESS)		// Get the error type id from the calling class (ScapaJapiException)
		result = GetErrTypeNameImpl(methodDesc, errType, errTypeName, &capacity);										// Lookup the corresponding error type name

	if (result != SUCCESS)
		sprintf(errTypeName, "Unknown Error Type\0");

	result = SetStringOnJObject(&errId, &errMsgLen, methodDesc, env, caller, "setTypeName", errTypeName);

	free(errTypeName);

	return result;
}