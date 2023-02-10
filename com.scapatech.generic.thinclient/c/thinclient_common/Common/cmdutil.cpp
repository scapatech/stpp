#include <stdio.h>
#include "cmdutil.hpp"

DWORD WINAPI ProcessTimeoutThreadProc(LPVOID lpParameter);

typedef struct
{
	HANDLE hProcess;
	HANDLE hThread;
	DWORD timeout;
} ProcessTimeout;

CmdUtil::CmdUtil(void)
{
}

CmdUtil::~CmdUtil(void)
{
}

void CmdUtil::RunWaitKillCommand(void* handle, Logger* logger, LoggerUser *logData, char* callingMethod, char* cmd, char* cmdLog, char* cmdDesc, BOOL wait, DWORD timeout, char* timeoutDesc, char **errorMsg, LPDWORD exitCode)
{
	char *methodDesc = callingMethod;
	char *stMethodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	
	if (logData->logLevel > LOG_INFO)
	{
		sprintf(stMethodDesc, "%s::RunWaitKillCommand\0", callingMethod);
		methodDesc = stMethodDesc;
	}

	if (cmd == NULL || strcmp(cmd, "") == 0 || strcmp(cmd, "\"\"") == 0 || strcmp(cmd, "\"\";") == 0)
	{
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Succeeded (%s is %s)", cmdDesc, cmd==NULL?"null":"empty");
	}
	else
	{
		STARTUPINFO si;
		PROCESS_INFORMATION pi;

		DWORD startTime = GetTickCount();

		memset(&si, 0, sizeof(STARTUPINFO));
		si.cb = sizeof(si);

		if (CreateProcess (NULL, cmd, NULL, NULL, TRUE, CREATE_DEFAULT_ERROR_MODE, NULL, NULL, &si, &pi))
		{
			char* tmpTimeoutDesc = NULL;

			Logger::logTimeout(timeout, timeoutDesc, &tmpTimeoutDesc);
			if (timeout <= 0)
				timeout = INFINITE;

			if (wait)
			{
				logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Launched %s:[%s] synchronously - Await process completion - %s", cmdDesc, cmdLog, tmpTimeoutDesc);
				
				if (WaitForSingleObject(pi.hProcess, timeout) != WAIT_TIMEOUT)
				{
					GetExitCodeProcess(pi.hProcess, exitCode);
					
					logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "%s:[%s] process completed after %lu ms - ExitCode:[%lu]", cmdDesc, cmdLog, GetTickCount() - startTime, *exitCode);
				}
				else
				{
					*errorMsg = (char*)realloc(*errorMsg, sizeof(char) * (strlen(tmpTimeoutDesc) + strlen(cmdLog) + strlen(cmdDesc) + 128));
					sprintf(*errorMsg, "%s triggered - Timed-out after %lu ms waiting for process completion - %s:[%s]\0", tmpTimeoutDesc, GetTickCount() - startTime, cmdDesc, cmdLog);
					logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, *errorMsg);

					if (TerminateProcess(pi.hProcess, PROCESS_TERMINATE))
						logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Successfully terminated the %s process", cmdDesc);
					else
						logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to terminate the %s process", cmdDesc);
				}

				CloseHandle(pi.hProcess);
				CloseHandle(pi.hThread);
			}
			else
			{
				if (timeout == INFINITE)
				{
					logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Launched %s:[%s] asynchronously, with no timeout - %s", cmdDesc, cmdLog, tmpTimeoutDesc);
				}
				else
				{
					DWORD tid;

					ProcessTimeout pt;
					
					pt.hProcess = pi.hProcess;
					pt.hThread = pi.hThread;
					pt.timeout = timeout;
				
					if(CreateThread(NULL, 0, &ProcessTimeoutThreadProc, &pt, 0, &tid))	// Create a thread to wait for the process to complete, and kill it if necessary.
					{
						Sleep(50);

						logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Launched %s:[%s] asynchronously, along with an associated timeout thread - %s", cmdDesc, cmdLog, tmpTimeoutDesc);
					}
					else
					{
						int lastError = GetLastError();

						*errorMsg = (char*)realloc(*errorMsg, sizeof(char) * (strlen(cmdLog) + strlen(cmdDesc) + 256));
						sprintf(*errorMsg, "Launched %s:[%s], but then failed to create an associated timeout thread - System.CreateThread() failed with error code:[%d]\0", cmdDesc, cmdLog, lastError);

						logger->Log(handle, LOG_ERROR, lastError, methodDesc, logData, *errorMsg);
					}
				}
			}

			free(tmpTimeoutDesc);
		}
		else
		{
			int lastError = GetLastError();

			*errorMsg = (char*)realloc(*errorMsg, sizeof(char) * (strlen(cmd) + strlen(cmdDesc) + 128));
			sprintf(*errorMsg, "Failed to launch %s:[%s]. System.CreateProcess() failed with error code:[%d]\0", cmdDesc, cmdLog, lastError);

			logger->Log(handle, LOG_ERROR, lastError, methodDesc, logData, *errorMsg);
		}
	}

	free(stMethodDesc);
}

DWORD WINAPI ProcessTimeoutThreadProc(LPVOID lpParameter)
{
 	ProcessTimeout *pt = (ProcessTimeout*)lpParameter;

	HANDLE hProcess = pt->hProcess;
	HANDLE hThread = pt->hThread;
	DWORD timeout = pt->timeout;

	if (WaitForSingleObject(hProcess, timeout) == WAIT_TIMEOUT)
		TerminateProcess(hProcess, PROCESS_TERMINATE);

	CloseHandle(hProcess);
	CloseHandle(hThread);

	return 0;
}

