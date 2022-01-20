#include "scapaapi.hpp"

int TestControllerConfigureAddTestComponent(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, int testControllerId, char* name, char* task, int* testComponentId)
{
	int rtn = FAILURE;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, TEST_CONTROLLER, testControllerId, STC__CONFIGURE_ADD_TASK, "Name:[%s]", name);

	*testComponentId = 0;

	EnterCriticalSection(&testComponentMngmntSerialiser);

	if (task && strlen(task))
	{
		int testComponentIndex = 0;
		char* tmp = NULL;
		char* taskContents = NULL;
		FILE* taskFile = fopen(task, "r");

		if (taskFile)
		{
			int contentsLength = 0;

			// Get file contents length
			fseek(taskFile, 0, SEEK_END);
			contentsLength = (int)ftell(taskFile);
			rewind(taskFile);

			// Allocate memory
			taskContents = (char*)malloc(sizeof(char) * (contentsLength + 1));
			memset(taskContents, 0, (contentsLength + 1));

			// Read file contents into memory
			fread(taskContents, sizeof(char), contentsLength, taskFile);

			tmp = taskContents;

			fclose(taskFile);
		}
		else
			tmp = task;

		if ((rtn = NewTestComponent(client, errId, errMsgLen, myMethodDesc, testControllerId, name, &testComponentIndex)) == SUCCESS)
		{
			if ((rtn = VoidTransaction(	client, errId, errMsgLen, myMethodDesc, TEST_CONTROLLER, testControllerId, STC__CONFIGURE_ADD_TASK,
										"ZZ",
										TESTCOMPONENT_NAME_DESC, name, TESTCOMPONENT_BEHAVIOUR_DESC, tmp)) == SUCCESS)
				*testComponentId = testComponents[testComponentIndex].id;
			else
				clearTestComponentSlot(testComponentIndex);
		}

		free(taskContents);
	}
	else
		rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, myMethodDesc, "%s - Task File argument is ", FAILURE_DESC, (task ? "Empty" : "Null"));

	LeaveCriticalSection(&testComponentMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

extern "C" __declspec(dllexport) int __cdecl TestControllerConfigureAddTestComponent(int testControllerID, int* testComponentID, char* name, char* task, int* errId, int* errMsgLen)
{
	return TestControllerConfigureAddTestComponent(NULL, errId, errMsgLen, NULL, testControllerID, name, task, testComponentID);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerConfigureAddTestComponent(int testControllerID, int* testComponentID, char* name, char* task, int* errId, int* errMsgLen)
{
	return TestControllerConfigureAddTestComponent(testControllerID, testComponentID, name, task, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerConfigureAddTestComponent(JNIEnv* env, jobject caller, jstring jName, jstring jTask)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int testControllerId = 0;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, TEST_CONTROLLER, 0, STC__CONFIGURE_ADD_TASK, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &testControllerId)) == SUCCESS)	// Get the TestController ID from the calling class
	{
		char* name = NULL;
		if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jName, &name)) == SUCCESS)
		{
			char* task = NULL;
			if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jTask, &task)) == SUCCESS)
			{
				int testComponentId = 0;

				freeMethod = constructMethodDesc(&myMethodDesc, NULL, TEST_CONTROLLER, testControllerId, STC__CONFIGURE_ADD_TASK, "Name:[%s]", name);

				rtn = TestControllerConfigureAddTestComponent(NULL, &errId, &errMsgLen, myMethodDesc, testControllerId, name, task, &testComponentId);	// Configure the running TestController from the task file

				// We don't need to do anything with the resulting new testComponentId here. 
				// The ScapaJAPI gets it by bundling this call with a subsequent call to TestControllerGetTestComponent.

				free(task);// env->ReleaseStringUTFChars(jTask, task);
			}
			free(name);// env->ReleaseStringUTFChars(jName, name);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);		// Throw a ScapaAPIException (if result is non-zero)

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

