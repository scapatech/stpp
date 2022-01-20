#include "scapaapi.hpp"

int TestControllerConfigureFromPTD(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, int testControllerId, char* ptd)
{
	int rtn = FAILURE;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, TEST_CONTROLLER, testControllerId, STC__CONFIGURE_FROM_PTD, "PTD:[%s]", ptd);

	if (ptd && strlen(ptd))
	{
		FILE* ptdFile = fopen(ptd, "r");

		if (ptdFile)
		{
			char* ptdContents = NULL;
			int contentsLength = 0;

			fseek(ptdFile, 0, SEEK_END);
			contentsLength = (int)ftell(ptdFile);
			rewind(ptdFile);

			// Reallocate memory
			ptdContents = (char*)malloc(sizeof(char) * (contentsLength + 1));
			memset(ptdContents, 0, (contentsLength + 1));

			// Read file contents into memory
			fread(ptdContents, sizeof(char), contentsLength, ptdFile);

			fclose(ptdFile);

			rtn = VoidTransaction(client, errId, errMsgLen, myMethodDesc, TEST_CONTROLLER, testControllerId, STC__CONFIGURE_FROM_PTD, "Z", PTD_DESC, ptdContents);

			free(ptdContents);
		}
		else
			rtn = logger->Log(client, LOG_ERROR, GetLastError(), ERRTYPE_USEAGE, errId, errMsgLen, myMethodDesc, "%s - Unable to open PTD File:[%s]", FAILURE_DESC, ptd);
	}
	else
		rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, myMethodDesc, "%s - PTD argument is ", FAILURE_DESC, (ptd ? "Empty" : "Null"));

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

extern "C" __declspec(dllexport) int __cdecl TestControllerConfigureFromPTD(int testControllerID, char* ptd, int* errId, int* errMsgLen)
{
	return TestControllerConfigureFromPTD(NULL, errId, errMsgLen, NULL, testControllerID, ptd);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerConfigureFromPTD(int testControllerID, char* ptd, int* errId, int* errMsgLen)
{
	return TestControllerConfigureFromPTD(testControllerID, ptd, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerConfigureFromPTD(JNIEnv* env, jobject caller, jstring jPtdFilePath)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int testControllerID = 0;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, TEST_CONTROLLER, 0, STC__CONFIGURE_FROM_PTD, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &testControllerID)) == SUCCESS)
	{
		char* ptdFilePath = NULL;

		if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jPtdFilePath, &ptdFilePath)) == SUCCESS)
		{
			freeMethod = constructMethodDesc(&myMethodDesc, NULL, TEST_CONTROLLER, testControllerID, STC__CONFIGURE_FROM_PTD, "PTD:[%s]", ptdFilePath);

			rtn = TestControllerConfigureFromPTD(NULL, &errId, &errMsgLen, myMethodDesc, testControllerID, ptdFilePath);	// Configure the running TestController from the PTD file

			free(ptdFilePath);// env->ReleaseStringUTFChars(jPtdFilePath, ptdFilePath);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);	// Throw a ScapaAPIException (if result is non-zero)

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

