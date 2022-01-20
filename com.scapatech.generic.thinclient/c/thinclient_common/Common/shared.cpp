#include "shared.hpp"
#include <Lmcons.h>
#include "message.h"

int GetRegistryValue(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, HKEY key, char*keyDesc, char* path, char *name, char val[])
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int retval = FALSE;
	HKEY hkScapa = NULL;
	LONG result;

	sprintf(methodDesc, "%s::GetRegistryValue\0", callingMethod);

	if ((result = RegOpenKeyEx(key, path, 0, KEY_READ, &hkScapa)) == ERROR_SUCCESS)
	{
		DWORD sz = PIPE_NAME_SIZE;

		if ((result = RegQueryValueEx(hkScapa, name, NULL, NULL, (LPBYTE)val, &sz)) == ERROR_SUCCESS)
		{
			retval = val && strlen(val);
			logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Get registry value succeeded - Key:[%s\\%s\\%s] - Value:[%s]", keyDesc, path, name, retval?val:"<empty>");
		}
		else
			logger->Log(se, LOG_VERBOSE, result, methodDesc, logData, "Get registry value failed - System.RegQueryValueEx(%s\\%s\\%s) failed", keyDesc, path, name);

		RegCloseKey(hkScapa);
	}
	else
		logger->Log(se, LOG_VERBOSE, result, methodDesc, logData, "Get registry value failed - System.RegOpenKeyEx(%s\\%s) failed", keyDesc, path);

	free(methodDesc);
	
	return retval;
}

int SetRegistryValue(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, HKEY key, char*keyDesc, char* path, char *name, char val[])
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	HKEY hkScapa = NULL;
	LONG result;

	sprintf(methodDesc, "%s::SetRegistryValue\0", callingMethod);

	if ((result = RegCreateKeyEx(key, path, 0, NULL, REG_OPTION_VOLATILE, KEY_WRITE, NULL, &hkScapa, NULL)) == ERROR_SUCCESS)
	{
		if ((result = RegSetValueEx(hkScapa, name, 0, REG_SZ, (const unsigned char *)val, val ? (strlen((const char *)val) + 1) : 0)) == ERROR_SUCCESS)
			logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Set registry value succeeded - Key:[%s\\%s\\%s] - Value:[%s]", keyDesc, path, name, val&&strlen(val)?val:"<empty>");
		else
			logger->Log(se, LOG_VERBOSE, result, methodDesc, logData, "Set registry value failed - System.RegSetValueEx(%s\\%s\\%s, %s) failed", keyDesc, path, name, val&&strlen(val)?val:"<empty>");

		RegCloseKey(hkScapa);
	}
	else
		logger->Log(se, LOG_VERBOSE, result, methodDesc, logData, "Set registry value failed - System.RegCreateKeyEx(%s\\%s) failed", keyDesc, path);

	free(methodDesc);
	
	return result==ERROR_SUCCESS;
}

int GetEnvarSharedValue(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char *name, char val[])
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int retval = FALSE;
	DWORD sz = PIPE_NAME_SIZE;

	sprintf(methodDesc, "%s::GetEnvarSharedValue\0", callingMethod);
	
	if((retval = GetEnvironmentVariable(name, val, sz)))
	{
		retval = val && strlen(val);
		logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "EnvironmentVariable - Name:[%s] - Value:[%s]", name, retval?val:"<empty>");
	}
	else
		logger->Log(se, LOG_VERBOSE, GetLastError(), methodDesc, logData, "Cannot read environment variable - Name:[%s]", name);

	free(methodDesc);
	
	return retval;
}

int SetSharedValue(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char *name, char val[])
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int success = FALSE;

	sprintf(methodDesc, "%s::%sSharedValue\0", callingMethod, val&&strlen(val)?"Set":"Clear");

	success = SetEnvironmentVariable(name, val);

	success = SetRegistryValue(methodDesc, se, logger, logData, HKEY_CURRENT_USER, "HKCU", SCAPA_REGKEY, name, val) || success;

	success = SetRegistryValue(methodDesc, se, logger, logData, HKEY_LOCAL_MACHINE, "HKLM", SCAPA_REGKEY, name, val) || success;

	free(methodDesc);
	
	return success;
}

int SetPipeName(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char shmem[], char pipeName[])
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int retval = FALSE;

	sprintf(methodDesc, "%s::SetPipeName\0", callingMethod);

	if ((retval = SetSharedValue(methodDesc, se, logger, logData, SHMEM_REGKEY, shmem)))
	{
		char srvPID[PIPE_NAME_SIZE];

		if (pipeName && strlen(pipeName))
			sprintf(srvPID, "%lu\0", GetCurrentProcessId());
		else
			sprintf(srvPID, "\0");

		if ((retval = SetSharedValue(methodDesc, se, logger, logData, SRVPID_REGKEY, srvPID)))
			retval = SetSharedValue(methodDesc, se, logger, logData, PIPENAME_REGKEY, pipeName);
	}

	free(methodDesc);

	return retval;
}

int* MapSharedMemory(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char* shmemName)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int* shmem = NULL;
	HANDLE shmemHandle;

	sprintf(methodDesc, "%s::MapSharedMemory\0", callingMethod);

	if((shmemHandle = OpenFileMapping(FILE_MAP_READ, FALSE, shmemName)))
	{
		if (!(shmem = (int*)MapViewOfFile(shmemHandle, FILE_MAP_READ, 0, 0, sizeof(int))))
			logger->Log(se, LOG_VERBOSE, GetLastError(), methodDesc, logData, "Failed to read shared memory - System.MapViewOfFile(FILE_MAP_READ, '%s') failed.", shmemName);
	}
	else
		logger->Log(se, LOG_VERBOSE, GetLastError(), methodDesc, logData, "Failed to read shared memory - System.OpenFileMapping(FILE_MAP_READ, '%s') failed.", shmemName);

	CloseHandle(shmemHandle);

	free(methodDesc);

	return shmem;
}

int TryPipeName(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char* pipeName, int serverPID, HANDLE *pipe)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(pipeName) + 24));
	int retval = FALSE;

	sprintf(methodDesc, "%s::TryPipeName(%s)\0", callingMethod, pipeName);

	if (serverPID)
	{
		if (WaitNamedPipe(pipeName, 0))
		{
			if((*pipe = CreateFile(pipeName, GENERIC_READ | GENERIC_WRITE, 0, NULL, CREATE_ALWAYS, FILE_ATTRIBUTE_NORMAL, NULL)))
			{	
				if ((retval = SendInt(methodDesc, NULL, logger, logData, *pipe, "client", GetCurrentProcessId(), "PID")))
				{
					int pid = 0;

					if ((retval = RecvInt(methodDesc, NULL, logger, logData, *pipe, "client", &pid, "ClientPID")))
					{	//
						// For now, we don't validate or check the received named-pipe server pid
						// The new handshake is not quite fully working yet or even really finished
						// Currently, in particuar, use of Launcher messes it up
						//
						logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Success - Connected to client");

						if (pid != serverPID)
							logger->Log(se, LOG_DEBUG, 0, methodDesc, logData, "Received engine PID:[%d] does not match named-pipe server PID:[%d] retrieved from environment - Not (yet) critical", pid, serverPID);
					}
				}

				if (!retval && *pipe)
				{
					CloseHandle(*pipe);
					*pipe = NULL;
				}
			}
			else
				logger->Log(se, LOG_VERBOSE, GetLastError(), methodDesc, logData, "Failed to connect named-pipe - System.CreateFile(%s) failed", pipeName);
		}
		else
			logger->Log(se, LOG_VERBOSE, GetLastError(), methodDesc, logData, "Failed to connect named-pipe - System.WaitNamedPipe(%s) returned FALSE - Named pipe invalid or doesn't exist", pipeName);
	}
	else
		logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Failed to connect named-pipe - Invalid named-pipe server PID:[%d]", serverPID);

	free(methodDesc);

	return retval;
}

int ConnectClient(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, HANDLE *pipe, int** shmem, int protocol)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int retval = FALSE;
	char pipeName[PIPE_NAME_SIZE];
	char shmemName[PIPE_NAME_SIZE];
	char pipeServerPID[PIPE_NAME_SIZE];

	sprintf(methodDesc, "%s::ConnectClient\0", callingMethod);

	memset(pipeName, 0, PIPE_NAME_SIZE);

	if ((retval = GetEnvarSharedValue(methodDesc, se, logger, logData, PIPENAME_REGKEY, pipeName)))
		if ((retval = GetEnvarSharedValue(methodDesc, se, logger, logData, SHMEM_REGKEY, shmemName)))
			if ((retval = GetEnvarSharedValue(methodDesc, se, logger, logData, SRVPID_REGKEY, pipeServerPID)))
				retval = TryPipeName(methodDesc, se, logger, logData, pipeName, atoi(pipeServerPID), pipe);

	if (!retval && (retval = GetRegistryValue(methodDesc, se, logger, logData, HKEY_CURRENT_USER, "HKCU", SCAPA_REGKEY, PIPENAME_REGKEY, pipeName)))
		if ((retval = GetRegistryValue(methodDesc, se, logger, logData, HKEY_CURRENT_USER, "HKCU", SCAPA_REGKEY, SHMEM_REGKEY, shmemName)))
			if ((retval = GetRegistryValue(methodDesc, se, logger, logData, HKEY_CURRENT_USER, "HKCU", SCAPA_REGKEY, SRVPID_REGKEY, pipeServerPID)))
				retval = TryPipeName(methodDesc, se, logger, logData, pipeName, atoi(pipeServerPID), pipe);

	if (!retval && (retval = GetRegistryValue(methodDesc, se, logger, logData, HKEY_LOCAL_MACHINE, "HKLM", SCAPA_REGKEY, PIPENAME_REGKEY, pipeName)))
		if ((retval = GetRegistryValue(methodDesc, se, logger, logData, HKEY_LOCAL_MACHINE, "HKLM", SCAPA_REGKEY, SHMEM_REGKEY, shmemName)))
			if ((retval = GetRegistryValue(methodDesc, se, logger, logData, HKEY_LOCAL_MACHINE, "HKLM", SCAPA_REGKEY, SRVPID_REGKEY, pipeServerPID)))
				retval = TryPipeName(methodDesc, se, logger, logData, pipeName, atoi(pipeServerPID), pipe);

	if (retval && (retval = SendInt(methodDesc, NULL, logger, logData, *pipe, "client", protocol, "Protocol")))
		retval = (*shmem = MapSharedMemory(methodDesc, NULL, logger, logData, shmemName)) != NULL;

	free(methodDesc);

	return retval;
}

void UnmapSharedMemory(int *shmem)
{
	if (shmem)
		UnmapViewOfFile(shmem);
}

void CheckThrottle(DWORD size, BYTE *data, BOOL *throttle, int *sleepTime)
{
	if (*throttle)
	{
		int i = 0;

		memcpy(&i, data, sizeof(i));

		*sleepTime = i;

		*throttle = FALSE;
	}
	else 
	{
		if (size >= sizeof(SZMsgInfo))
		{
			SZMsgInfo szMsgInfo;

			szMsgInfo.type = 0;
			szMsgInfo.length = 0;
			szMsgInfo.available = 0;

			memcpy(&szMsgInfo, data, sizeof(SZMsgInfo));

			if (szMsgInfo.type == METAFRAME_CLIENT_RQ_SET_THROTTLE)
				*throttle = TRUE;
		}
	}
}

int RunCommand(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char *cmd, char **out)
{
	int success = FALSE;
	char *methodDesc = NULL;
	SECURITY_ATTRIBUTES saAttr;
	HANDLE g_hChildStd_OUT_Rd = NULL;
	HANDLE g_hChildStd_OUT_Wr = NULL;

	methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(cmd) + 16));
	sprintf(methodDesc, "%s::RunCommand(%s)\0", callingMethod, cmd);

	SetLastError(0);

	// Set the bInheritHandle flag so pipe handles are inherited. 
	saAttr.nLength = sizeof(SECURITY_ATTRIBUTES); 
	saAttr.bInheritHandle = TRUE; 
	saAttr.lpSecurityDescriptor = NULL;

	*out = (char*)realloc(*out, sizeof(char));
	sprintf(*out, "\0");

	if (CreatePipe(&g_hChildStd_OUT_Rd, &g_hChildStd_OUT_Wr, &saAttr, 0))
	{
		if (SetHandleInformation(g_hChildStd_OUT_Rd, HANDLE_FLAG_INHERIT, 0))
		{
			STARTUPINFO siStartInfo;
			PROCESS_INFORMATION piProcInfo;

			ZeroMemory(&piProcInfo, sizeof(PROCESS_INFORMATION));
			ZeroMemory(&siStartInfo, sizeof(STARTUPINFO));
			siStartInfo.cb = sizeof(STARTUPINFO); 
			siStartInfo.hStdOutput = g_hChildStd_OUT_Wr;
			siStartInfo.dwFlags |= STARTF_USESTDHANDLES;

			if (CreateProcess(NULL, cmd, NULL, NULL, TRUE, CREATE_DEFAULT_ERROR_MODE | CREATE_NO_WINDOW, NULL, NULL, &siStartInfo, &piProcInfo))
			{
				const int BUFSIZE = 4096;
				DWORD dwRead; 
				CHAR chBuf[BUFSIZE]; 
				BOOL bReading = TRUE;
				int len = 0;

				CloseHandle(g_hChildStd_OUT_Wr);

				while (bReading) 
				{ 
					bReading = ReadFile(g_hChildStd_OUT_Rd, chBuf, BUFSIZE, &dwRead, NULL);

					if (bReading)
					{
						//logger->Log(se, LOG_DEBUG, 0, methodDesc, logData, "ReadFile() read %d characters", dwRead);

						if (dwRead)
						{
							int i = 0;

							*out = (char*)realloc(*out, sizeof(char) * (len + (int)dwRead + 1));

							for (i=0; i<(int)dwRead; i++)
								sprintf(*out + (sizeof(char) * len++), "%c\0", chBuf[i]);
						}
						else
							logger->Log(se, LOG_WARNING, GetLastError(), methodDesc, logData, "ReadFile() succeeded but read 0 chars!");

						success = TRUE;

					}
					else if (strlen(*out) == 0)
						logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "ReadFile() failed!");
				}

				CloseHandle(g_hChildStd_OUT_Rd);

				CloseHandle(piProcInfo.hProcess);
				CloseHandle(piProcInfo.hThread);

				logger->Log(se, LOG_DEBUG, 0, methodDesc, logData, "Process:[%s] stdout capture complete!", cmd);
			}
			else
				logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "CreateProcess(\"%s\") failed.", cmd);
		}
		else
			logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "SetHandleInformation() failed.");
	}
	else
		logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "CreatePipe() failed.");

	free(methodDesc);

	return success;
}

BOOL AwaitPipeClientConnection(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, HANDLE pipe, char* clientDesc, int* timeout, char* timeoutDesc, HANDLE interruptEvent, int onFail)
{
	BOOL connected = FALSE;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	OVERLAPPED ol = {0,0,0,0,NULL};
	DWORD startTime = 0;
	int elapsedTime = 0;
	char* myTimeoutDesc = NULL;
	char* myDesc = (char*)malloc(sizeof(char) * (strlen(clientDesc) + 48));

	sprintf(methodDesc, "%s::AwaitPipeClientConnection\0", callingMethod);
	Logger::logTimeout(*timeout, timeoutDesc, &myTimeoutDesc);

	sprintf(myDesc, "Await named-pipe connection request from %s\0", clientDesc);

	logger->Log(se, LOG_INFO, 0, methodDesc, logData, "%s - %s", clientDesc, myTimeoutDesc);

	ol.hEvent = CreateEvent(NULL, TRUE, FALSE, "Local\\ConnectNamedPipe_OverlappedIoEvent");

	startTime = GetTickCount();

	if (!(connected = ConnectNamedPipe(pipe, &ol)))
	{
		DWORD lastError = GetLastError();

		elapsedTime = (int)(GetTickCount() - startTime);

		switch (lastError)
		{
			case ERROR_IO_PENDING:
			{
				int loopCount = 0;
				int sleep = 0;
				int timeoutRemains = *timeout;
				BOOL timedOut = FALSE;
				BOOL interrupted = FALSE;

				while (!connected && !timedOut && !interrupted)
				{
					if ((connected = HasOverlappedIoCompleted(&ol)))
					{
						// SUCCESS
						logger->Log(se, LOG_INFO, 0, methodDesc, logData, "Received named-pipe connection request from %s after %d ms - Connection established!", clientDesc, elapsedTime);
						*timeout = timeoutRemains;	// We inform the calling function how much of the supplied timeout remains.
					}
					else
					{
						if (loopCount > 50)
							sleep = 1000;
						else if (loopCount > 20)
							sleep = 750;
						else if (loopCount > 10)
							sleep = 500;
						else if (loopCount > 5)
							sleep = 250;
						else if (loopCount > 3)
							sleep = 100;
						else if (loopCount > 2)
							sleep = 50;
						else if (loopCount > 1)
							sleep = 30;
						else if (loopCount > 0)
							sleep = 20;
						else 
							sleep = 10;

						loopCount++;
						
						if (*timeout > 0)
						{
							if (elapsedTime >= *timeout)
							{
								logger->Log(se, onFail, 0, methodDesc, logData, "%s timed-out after %d ms - %s", myDesc, elapsedTime, myTimeoutDesc);
								
								timedOut = TRUE;

								*timeout = 0;	// By setting the timeout remains to zero (and 'returning' it in the timeout pointer arg) we effectively inform the calling function that this function timed-out, as opposed to some other type of failure
							}
							else
							{
								timeoutRemains = *timeout - elapsedTime;

								if (timeoutRemains > 0 && sleep > timeoutRemains)
									sleep = timeoutRemains;
							}
						}

						if (!timedOut)
						{
							// We used to just do a wee sleep here, but now we check if the supplied interrupt event has been set, which allows us to abandon this function cleanly from another thread

							logger->Log(se, LOG_DEBUG, 0, methodDesc, logData, "%s - No connection request received after %d ms - Checking again in %d ms...", myDesc, elapsedTime, sleep);

							if (interruptEvent)
								interrupted = WaitForSingleObject(interruptEvent, sleep) != WAIT_TIMEOUT;
							else
								Sleep(sleep);

							elapsedTime = (int)(GetTickCount() - startTime);

							if (interrupted)
								logger->Log(se, LOG_INFO, 0, methodDesc, logData, "%s - Interrupted after %d ms", myDesc, elapsedTime);
						}
					}
				}
			}
			break;

			case ERROR_PIPE_CONNECTED:
				logger->Log(se, LOG_INFO, 0, methodDesc, logData, "Received named-pipe connection request from %s after %d ms (already connected) - Connection established!", clientDesc, elapsedTime);
				connected = TRUE;
				break;

			default:
				logger->Log(se, LOG_ERROR, lastError, methodDesc, logData, "%s failed after %d ms - System.ConnectNamedPipe() failed!", myDesc, elapsedTime);
				break;
		}

		if (!connected)
			DisconnectNamedPipe(pipe);	// We may not have successfully connected, but we did call ConnectNamedPipe, so we'd better call DisconnectNamedPipe
	}

	CloseHandle(ol.hEvent);

	free(myTimeoutDesc);
	free(myDesc);
	free(methodDesc);

	return connected;
}

LONGLONG Now()
{
	LONGLONG d = 0;

	GetSystemTimeAsFileTime((LPFILETIME)&d);
	d = ((d + 5000)/10000);

	return d;
}


