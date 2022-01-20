#include "repagent.hpp"

int MetaFrameAgent::DetectTestStop()
{
	int sts = MESSAGE_SUCCESS;

	if (doTimeout(testStopMonitorPollingPeriod))
	{
		char methodDesc[] = "TestStopDetector";
		DWORD elapsedTime = 0;

		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Started - Detect:[%s] - Period:[%d] - Test:[%s])", presentBoolean(detectTestStop), testStopMonitorPollingPeriod, finalising?"finalising":(testStopped?"stopped":"running"));

		while(detectTestStop && sts == MESSAGE_SUCCESS && !testStopped && !finalising)
		{
			Sleep(1000);
			elapsedTime += 1000;

			if(elapsedTime >= testStopMonitorPollingPeriod && detectTestStop && !testStopped && !finalising)
			{
				elapsedTime = 0;
				sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_STILL_RUNNING, "");
			}
		}

		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Completed - Detect:[%s] - Period:[%d] - Test:[%s] - VC:[%s])", presentBoolean(detectTestStop), testStopMonitorPollingPeriod, finalising?"finalising":(testStopped?"stopped":"running"), presentCode(sts));
	}
	
	return sts;
}

DWORD WINAPI TestStopDetectorThreadProc(LPVOID lpParameter)
{
	return ((MetaFrameAgent*)lpParameter)->DetectTestStop();
}

BOOL MetaFrameAgent::StartTestStopDetector(char* callingMethod)
{
	BOOL result = TRUE;
	DWORD tid;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));

	sprintf(methodDesc, "%s::StartTestStopDetector\0", callingMethod);

	if (doTimeout(testStopMonitorPollingPeriod))
	{
		detectTestStop = TRUE;

		if((testStopDetectorThread = CreateThread(NULL, 0, &TestStopDetectorThreadProc, this, 0, &tid)))	// Create a thread to periodically sent IS_TEST_STILL_RUNNING requests to client (engine)
			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Succeeded.");
		else
		{
			logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Unexpected failure creating automatic test-stop detection thread - CreateThread() failed.");
			result = FALSE;
		}
	}
	else
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Succeeded. Automatic Test-Stop detection is turned off.");

	free(methodDesc);

	return result;
}

void MetaFrameAgent::StopTestStopDetector(char* callingMethod)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	sprintf(methodDesc, "%s::StopTestStopDetector\0", callingMethod);
	char tsdDesc[] = "Test-Stop-Detection thread";

	detectTestStop = FALSE;

	if (testStopDetectorThread)
	{
		char* timeoutDesc = NULL;

		Logger::logTimeout(STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, &timeoutDesc);

		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Await %s completion - %s", tsdDesc,  timeoutDesc);

		if (testStopDetectorThread)
		{
			DWORD res = WaitForSingleObject(testStopDetectorThread, STD_SMALL_TIMEOUT);

			if (res == WAIT_TIMEOUT)
			{
				logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Force-terminate %s", tsdDesc);
				TerminateThread(testStopDetectorThread, THREAD_TERMINATE);
			}
			else if (res == WAIT_OBJECT_0)
				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "%s self-terminated cleanly", tsdDesc);
			else
				logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "%s in unknown state", tsdDesc);

			if (testStopDetectorThread)
			{
				CloseHandle(testStopDetectorThread);
				testStopDetectorThread = NULL;
			}
		}

		free(timeoutDesc);
	}
	else
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "%s is already stopped", tsdDesc);

	free(methodDesc);
}
