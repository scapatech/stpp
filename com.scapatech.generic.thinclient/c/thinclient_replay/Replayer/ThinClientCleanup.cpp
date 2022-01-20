#include "replayer.hpp"

int Replayer::ThinClientCleanup(char *methodDesc, SE_HANDLE *handle)
{
	int sts = REPLAYER_ERROR;

	if (IsConnected(methodDesc, handle, LOG_VERBOSE))
	{
		if (StopKeepAlive(methodDesc, handle))
			sts = FinishSession(methodDesc, handle, sts);
		else
			sts = LogStatus(methodDesc, handle, REPLAYER_ERROR, "Failed to stop KeepAlive");
	}
	else
		sts = LogStatus(methodDesc, handle, REPLAYER_SUCCESS, NULL);

	if (hKeepAliveThread && !IsKeepAlive(methodDesc, handle, LOG_WARNING, FALSE))
	{
		if (WaitForSingleObject(hKeepAliveThread, 0) == WAIT_TIMEOUT)
		{
			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "KeepAlive thread unexpectedly still active - It will be force-terminated");
			TerminateThread(hKeepAliveThread, THREAD_TERMINATE);
		}
		CloseHandle(hKeepAliveThread);
		hKeepAliveThread = NULL;
	}

	return sts;
}