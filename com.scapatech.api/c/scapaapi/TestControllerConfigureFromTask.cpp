#include "scapaapi.hpp"

int TestControllerConfigureFromTask(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, int testControllerId, char* task)
{
	int rtn = FAILURE;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, TEST_CONTROLLER, testControllerId, STC__CONFIGURE_FROM_TASK, "TaskFile:[%s]", task);

	if (task && strlen(task))
	{
		FILE* taskFile = fopen(task, "r");

		if (taskFile)
		{
			char* baseName = NULL;
			char* segment;
			char* taskContents = NULL;
			int contentsLength = 0;

			// Get the last segment of the file path (file base name)
			segment = strtok(task, "\\/");
			while (segment)
			{
				baseName = (char*)realloc(baseName, sizeof(char) * (strlen(segment) + 1));
				sprintf(baseName, "%s\0", segment);

				segment = strtok(NULL, "\\/");
			}

			if (baseName && strlen(baseName))
			{
				// Strip the file extension off the file base name
				int dotIndex = strlen(baseName) - 1;
				while(dotIndex > 0 && baseName[dotIndex] != '.')
					dotIndex--;
				if (dotIndex > 0)
					sprintf(baseName + (sizeof(char) * dotIndex), "\0");

				logger->Log(client, LOG_VERBOSE, 0, 0, errId, errMsgLen, myMethodDesc, "TaskFile basename:[%s] will be used as new TestComponent name", baseName);

				// Get file contents length
				fseek(taskFile, 0, SEEK_END);
				contentsLength = (int)ftell(taskFile);
				rewind(taskFile);

				// Allocate memory
				taskContents = (char*)malloc(sizeof(char) * (contentsLength + 1));
				memset(taskContents, 0, (contentsLength + 1));

				// Read file contents into memory
				fread(taskContents, sizeof(char), contentsLength, taskFile);

				fclose(taskFile);

				rtn = VoidTransaction(client, errId, errMsgLen, myMethodDesc, TEST_CONTROLLER, testControllerId, STC__CONFIGURE_FROM_TASK, "ZZ", TESTCOMPONENT_NAME_DESC, baseName, TESTCOMPONENT_BEHAVIOUR_DESC, taskContents);
			}
			else
				rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, myMethodDesc, "%s - Unable to determine file base name from TaskFile path:[%s]", FAILURE_DESC, task);

			free(baseName);
			free(taskContents);
		}
		else
			rtn = logger->Log(client, LOG_ERROR, GetLastError(), ERRTYPE_USEAGE, errId, errMsgLen, myMethodDesc, "%s - Unable to open TaskFile:[%s]", FAILURE_DESC, task);
	}
	else
		rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, myMethodDesc, "%s - TaskFile argument is %s", FAILURE_DESC, (task ? "Empty" : "Null"));

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

extern "C" __declspec(dllexport) int __cdecl TestControllerConfigureFromTask(int testControllerID, char* task, int* errId, int* errMsgLen)
{
	return TestControllerConfigureFromTask(NULL, errId, errMsgLen, NULL, testControllerID, task);
}
extern "C" __declspec(dllexport) int __stdcall StdTestControllerConfigureFromTask(int testControllerID, char* task, int* errId, int* errMsgLen)
{
	return TestControllerConfigureFromTask(testControllerID, task, errId, errMsgLen);
}

extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiTestController_jniTestControllerConfigureFromTask(JNIEnv* env, jobject caller, jstring jTaskFilePath)
{
	int result = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	char* taskFilePath = NULL;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, TEST_CONTROLLER, 0, STC__CONFIGURE_FROM_TASK, "");

	if ((result = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jTaskFilePath, &taskFilePath)) == SUCCESS)
	{
		int testControllerID = 0;

		if ((result = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &testControllerID)) == SUCCESS)
		{
			freeMethod = constructMethodDesc(&myMethodDesc, NULL, TEST_CONTROLLER, testControllerID, STC__CONFIGURE_FROM_TASK, "TaskFile:[%s]", taskFilePath);

			result = TestControllerConfigureFromTask(NULL, &errId, &errMsgLen, myMethodDesc, testControllerID, taskFilePath);
		}

		free(taskFilePath);// env->ReleaseStringUTFChars(jTaskFilePath, taskFilePath);
	}

	ThrowException(myMethodDesc, env, result, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return result;
}

