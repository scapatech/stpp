#include "scapaapi.hpp"

int TestControllerGetTestComponent(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int testControllerID, char* testComponentName, int* testComponentId)
{
	int rtn = FAILURE;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, TEST_CONTROLLER, testControllerID, STC__GET_TESTCOMPONENT, "Name:[%s]", testComponentName);

	*testComponentId = 0; 

	if ((rtn = VoidTransaction(client, errId, errMsgLen, myMethodDesc, TEST_CONTROLLER, testControllerID, STC__GET_TESTCOMPONENT, "Z", TESTCOMPONENT_NAME_DESC, testComponentName)) == SUCCESS)
	{
		int testComponentIndex;

		EnterCriticalSection(&testComponentMngmntSerialiser);

		if ((rtn = GetTestComponentIndexByName(client, TRUE, errId, errMsgLen, myMethodDesc, testControllerID, testComponentName, &testComponentIndex)) != SUCCESS)
			rtn = NewTestComponent(client, errId, errMsgLen, myMethodDesc, testControllerID, testComponentName, &testComponentIndex);

		LeaveCriticalSection(&testComponentMngmntSerialiser);

		if (rtn == SUCCESS)
			*testComponentId = testComponents[testComponentIndex].id;
	}

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

extern "C" __declspec(dllexport) int __cdecl TestControllerGetTestComponent(int testControllerId, int* componentId, char* name, int* errId, int* errMsgLen)
{
	return TestControllerGetTestComponent(NULL, errId, errMsgLen, NULL, testControllerId, name, componentId);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerGetTestComponent(int testControllerId, int* componentId, char* name, int* errId, int* errMsgLen)
{
	return TestControllerGetTestComponent(testControllerId, componentId, name, errId, errMsgLen);
}

extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestControllerComponent_jniTestComponentGet(JNIEnv* env, jobject caller, jstring jName)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int testControllerID = 0;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, TEST_CONTROLLER, 0, STC__GET_TESTCOMPONENT, "");

	if ((rtn = GetTestControllerID(&errId, &errMsgLen, myMethodDesc, env, caller, &testControllerID)) == SUCCESS)		// Get the TestController ID from the calling class (TestComponent)
	{
		char* testComponentName = NULL;

		if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jName, &testComponentName)) == SUCCESS)
		{
			int testComponentId = 0;

			freeMethod = constructMethodDesc(&myMethodDesc, NULL, TEST_CONTROLLER, testControllerID, STC__GET_TESTCOMPONENT, "Name:[%s]", testComponentName);

			if ((rtn = TestControllerGetTestComponent(NULL, &errId, &errMsgLen, myMethodDesc, testControllerID, testComponentName, &testComponentId)) == SUCCESS)	// Get the TestComponent
				rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, testComponentId);	// Store the newly generated ID in the calling class

			free(testComponentName);// env->ReleaseStringUTFChars(jName, testComponentName);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);	// Throw a ScapaAPIException (if rtn is non-zero)

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}