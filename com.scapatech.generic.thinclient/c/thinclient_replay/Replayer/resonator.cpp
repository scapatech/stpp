#include "replayer.hpp"

static DWORD WINAPI ResonatorProc(LPVOID lpParameter);

BOOL Replayer::LaunchResonatorClient(char *methodDesc, SE_HANDLE *handle)
{
	BOOL success = TRUE;

	if (FALSE) // NS - Autoresonation should be disabled
	{
		HANDLE resonatorLauncherThread = NULL;
		DWORD tid = 0;

		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Starting Scapa Auto-Resonation client...");

		success = (resonatorLauncherThread = CreateThread(NULL, 0, &ResonatorProc, this, 0, &tid)) != NULL;

		CloseHandle(resonatorLauncherThread);
	}

	return success;
}

DWORD WINAPI ResonatorProc(LPVOID lpParameter)
{
	Replayer *pReplayer;

	pReplayer = (Replayer *)lpParameter;

	if(pReplayer->ServiceResonator() != REPLAYER_SUCCESS)
	{
		return REPLAYER_ERROR;
	}

	return REPLAYER_SUCCESS;
}

int Replayer::ServiceResonator()
{
	/*
	if(ConnectNamedPipe(hResonatorPipe, NULL) == 0)
	{
		if(GetLastError() == ERROR_PIPE_CONNECTED)
		{
			// OK Already Connected
		}
		else
		{
			return REPLAYER_ERROR_RESONATE;
		}
	}

	resonating = TRUE;
	
	while(resonating)
	{
		if(ProcessPing() != REPLAYER_SUCCESS)
		{
			return REPLAYER_ERROR_RESONATE;
		}
	}
	*/

	return REPLAYER_SUCCESS;
}

int Replayer::ProcessPing()
{
	/*
	int data;
	DWORD read, written;

	if(ReadFile(hResonatorPipe, (LPVOID)&data, sizeof(data), &read, NULL) == 0)
		return REPLAYER_ERROR_RESONATE;

	if(WriteFile(hResonatorPipe, (LPCVOID)&data, sizeof(data), &written, NULL) == 0)
		return REPLAYER_ERROR_RESONATE;
	*/

	return REPLAYER_SUCCESS;
}
