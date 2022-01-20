#include "repagent.hpp"

int MetaFrameAgent::KeepAlive()
{
	int sts = MESSAGE_SUCCESS;
	char methodDesc[] = "KeepAlive";
	DWORD elapsedTime = 0;
	DWORD LITTLE_SLEEP = 500;
	
	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Started - KeepAlive:[%s] - Test:[%s])", presentBoolean(doKeepAlive), finalising?"finalising":(testStopped?"stopped":"running"));

	while(doKeepAlive && !testStopped && sts == MESSAGE_SUCCESS)
	{
		Sleep(LITTLE_SLEEP);
		elapsedTime += LITTLE_SLEEP;

		if(doKeepAlive && !testStopped && elapsedTime >= KEEP_ALIVE_PERIOD)
		{
			elapsedTime = 0;
			if ((sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_KEEP_ALIVE, "")) == MESSAGE_SUCCESS)
				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "KeepAlive Requested");
		}
	}

	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Completed - KeepAlive:[%s] - Test:[%s] - VC:[%s])", presentBoolean(doKeepAlive), finalising?"finalising":(testStopped?"stopped":"running"), presentCode(sts));
	
	return sts;
}

DWORD WINAPI KeepAliveThreadProc(LPVOID lpParameter)
{
	return ((MetaFrameAgent*)lpParameter)->KeepAlive();
}

BOOL MetaFrameAgent::StartKeepAlive(char* callingMethod)
{
	BOOL result = TRUE;
	DWORD tid;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	sprintf(methodDesc, "%s::StartKeepAlive\0", callingMethod);

	doKeepAlive = TRUE;

	if((keepAliveThread = CreateThread(NULL, 0, &KeepAliveThreadProc, this, 0, &tid)))	// Create a thread to periodically send KEEP_ALIVE requests to client (engine)
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Keep-Alive thread started");
	else
	{
		logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Unexpected failure creating KeepAlive thread - CreateThread() failed");
		result = FALSE;
	}

	free(methodDesc);

	return result;
}

void MetaFrameAgent::StopKeepAlive(char* callingMethod)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	sprintf(methodDesc, "%s::StopKeepAlive\0", callingMethod);

	doKeepAlive = FALSE;

	if (keepAliveThread != NULL)
	{
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Waiting (up to 2 seconds) for KeepAlive thread to end...");

		if (WaitForSingleObject(keepAliveThread, 2000) != WAIT_OBJECT_0)
		{
			TerminateThread(keepAliveThread, 0);

			logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "KeepAlive thread has been terminated forcibly.");
		}
		else
			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "KeepAlive thread self-terminated cleanly.");

		CloseHandle(keepAliveThread);
		keepAliveThread = NULL;
	}
	else
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "KeepAlive thread is already stopped.");

	free(methodDesc);
}