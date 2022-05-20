#include "scapaapi.hpp"

// Scapa API - Set Log Level
int SetLogLevel(ScapaAPIClient *client, int level)
{
	int errId = 0;
	int errMsgLen = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SET_LOG_LEVEL, "%d", level);

	logger->SetLogLevel(level);			// Set the general logging level
	
	if (client)
		client->logLevel = level;		// Set the engine-user logging level

	logger->Log(client, LOG_INFO, 0, 0, &errId, &errMsgLen, myMethodDesc, SUCCESS_DESC);

	if (freeMethod)
		free(myMethodDesc);

	return SUCCESS;
}
extern "C" __declspec(dllexport) int __cdecl SetLogLevel(int level)
{
	return SetLogLevel(NULL, level);
}
extern "C" __declspec(dllexport) int __stdcall StdSetLogLevel(int level)
{
	return SetLogLevel(NULL, level);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapi_jniSetLogLevel(JNIEnv* env, jobject caller, jint jLevel)
{
	return SetLogLevel(NULL, (int)jLevel);
}

// Scapa API - Get Log Level
int GetLogLevel(ScapaAPIClient *client, unsigned int* level)
{
	int errId = 0;
	int errMsgLen = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__GET_LOG_LEVEL, "");

	logger->Log(client, LOG_INFO, 0, 0, &errId, &errMsgLen, myMethodDesc, "%s - %s:[%d]", SUCCESS_DESC, LOG_LEVEL_DESC, (*level = client ? client->logLevel : logger->GetLogLevel()));

	if (freeMethod)
		free(myMethodDesc);

	return SUCCESS;
}
extern "C" __declspec(dllexport) int __cdecl GetLogLevel(unsigned int* level)
{
	return GetLogLevel(NULL, level);
}
extern "C" __declspec(dllexport) int __stdcall StdGetLogLevel(unsigned int* level)
{
	return GetLogLevel(NULL, level);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapi_jniGetLogLevel(JNIEnv* env, jobject caller)
{
	unsigned int level = 1;

	GetLogLevel(NULL, &level);
	return (jint)level;
}




// Scapa API - Set Log Arg Max Len
int SetLogArgMaxLen(ScapaAPIClient *client, int maxLen)
{
	int errId = 0;
	int errMsgLen = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SET_LOG_ARG_MAX_LEN, "%d", maxLen);

	logger->SetLogArgMaxLen(maxLen);			// Set the general value

	if (client)
		client->logArgMaxLen = maxLen;		// Set the engine-user value

	logger->Log(client, LOG_INFO, 0, 0, &errId, &errMsgLen, myMethodDesc, SUCCESS_DESC);

	if (freeMethod)
		free(myMethodDesc);

	return SUCCESS;
}
extern "C" __declspec(dllexport) int __cdecl SetLogArgMaxLen(int maxLen)
{
	return SetLogArgMaxLen(NULL, maxLen);
}
extern "C" __declspec(dllexport) int __stdcall StdSetLogArgMaxLen(int maxLen)
{
	return SetLogArgMaxLen(NULL, maxLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapi_jniSetLogArgMaxLen(JNIEnv* env, jobject caller, jint jMaxLen)
{
	return SetLogArgMaxLen(NULL, (int)jMaxLen);
}

// Scapa API - Get Log Arg Max Len
int GetLogArgMaxLen(ScapaAPIClient *client, unsigned int* maxLen)
{
	int errId = 0;
	int errMsgLen = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__GET_LOG_ARG_MAX_LEN, "");

	logger->Log(client, LOG_INFO, 0, 0, &errId, &errMsgLen, myMethodDesc, "%s - %s:[%d]", SUCCESS_DESC, LOG_ARG_MAX_LEN_DESC, (*maxLen = client ? client->logArgMaxLen : logger->GetLogArgMaxLen()));

	if (freeMethod)
		free(myMethodDesc);

	return SUCCESS;
}
extern "C" __declspec(dllexport) int __cdecl GetLogArgMaxLen(unsigned int* maxLen)
{
	return GetLogArgMaxLen(NULL, maxLen);
}
extern "C" __declspec(dllexport) int __stdcall StdGetLogArgMaxLen(unsigned int* maxLen)
{
	return GetLogArgMaxLen(NULL, maxLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapi_jniGetLogArgMaxLen(JNIEnv* env, jobject caller)
{
	unsigned int maxLen = 1;

	GetLogArgMaxLen(NULL, &maxLen);
	return (jint)maxLen;
}




// Scapa API - Log
int LogMessage(ScapaAPIClient *client, char* msg, int type)
{
	int errId = 0;
	int errMsgLen = 0;

	logger->Log(client, type >= LOG_ERROR ? type : LOG_LOG, 0, 0, &errId, &errMsgLen, NULL, msg);

	return SUCCESS;
}
extern "C" __declspec(dllexport) int __cdecl Log(char* msg, int type)
{
	return LogMessage(NULL, msg, type);
}
extern "C" __declspec(dllexport) int __stdcall StdLog(char* msg, int type)
{
	return LogMessage(NULL, msg, type);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapi_jniLog(JNIEnv* env, jobject caller, jstring jMsg, jint jType)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	char* msg = NULL;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__LOG, "");

	if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jMsg, &msg)) == SUCCESS)
	{
		rtn = LogMessage(NULL, msg, (int)jType);

		free(msg);// env->ReleaseStringUTFChars(jMsg, msg);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}


// Scapa API - Set ConnectBack Port
int SetConnectBackPort(ScapaAPIClient *client, int port)
{
	int errId = 0;
	int errMsgLen = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SET_CONNECT_BACK_PORT, "%d", port);

	connectBackPort = port;

	logger->Log(client, LOG_INFO, 0, 0, &errId, &errMsgLen, myMethodDesc, SUCCESS_DESC);

	if (freeMethod)
		free(myMethodDesc);

	return SUCCESS;
}
extern "C" __declspec(dllexport) int __cdecl SetConnectBackPort(int port)
{
	return SetConnectBackPort(NULL, port);
}
extern "C" __declspec(dllexport) int __stdcall StdSetConnectBackPort(int port)
{
	return SetConnectBackPort(NULL, port);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapi_jniSetConnectBackPort(JNIEnv* env, jobject caller, jint jPort)
{
	return SetConnectBackPort(NULL, (int)jPort);
}


// Scapa API - Sleep
int Sleep(ScapaAPIClient *client, int millis)
{
	int errId = 0;
	int errMsgLen = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SLEEP, "%d", millis);

	logger->Log(client, LOG_INFO, 0, 0, &errId, &errMsgLen, myMethodDesc, "Sleeping for %d ms...", millis);
	Sleep(millis);
	logger->Log(client, LOG_INFO, 0, 0, &errId, &errMsgLen, myMethodDesc, SUCCESS_DESC);

	if (freeMethod)
		free(myMethodDesc);

	return SUCCESS;
}

extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapi_jniGetMethodName(JNIEnv* env, jobject caller, jshort jMethodId)
{
	int errId = 0;
	int errMsgLen = 0;
	jstring jResultString = NULL;

	Native2JavaString(&errId, &errMsgLen, "GetMethodName", env, GetMethodName((short)jMethodId), &jResultString);

	return jResultString;
}