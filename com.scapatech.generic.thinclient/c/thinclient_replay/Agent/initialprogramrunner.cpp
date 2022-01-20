#include "repagent.hpp"

DWORD WINAPI InitialProgramRunnerThreadProc(LPVOID lpParameter)
{
	return ((MetaFrameAgent*)lpParameter)->InitialProgramRunner();
}

int MetaFrameAgent::StartInitialProgram(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));

	sprintf(methodDesc, "%s::StartInitialProgram\0", callingMethod);

	if ((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "ZII", &initialProgram, &initialProgramType, &postConnectionDelay)) == MESSAGE_SUCCESS)
	{
		if (!IsInitialProgramRunnerThreadRunning(0))
		{
			DWORD tid;

			doInitialProgramRunner = TRUE;

			if ((initialProgramRunnerThread = CreateThread(NULL, 0, &InitialProgramRunnerThreadProc, this, 0, &tid)))	// Create a thread to launch and await the initial program
				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "InitialProgramRunner thread started");
			else
			{
				char errMsg[96];
				sprintf(errMsg, "Unexpected failure creating InitialProgramRunner thread - CreateThread() failed\0");
				logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, errMsg);
				sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_EXTERN, "SZ", CMD_FAIL, errMsg);
			}
		}
		else
		{
			char errMsg[96];
			sprintf(errMsg, "Unexpected failure creating InitialProgramRunner thread - Thread is already running\0");
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, errMsg);
			sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_EXTERN, "SZ", CMD_FAIL, errMsg);
		}
	}

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::InitialProgramRunner()
{
	int sts = MESSAGE_SUCCESS;
	char* methodDesc = "InitialProgramRunner";
	char* errMsg = NULL;

	if (initialProgramType == 0)	// Desktop (as opposed to Published Application)
	{
		if (initialProgram == NULL || strcmp(initialProgram, "") == 0)
			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "No Initial-Program specified");
		else
		{
			STARTUPINFO si;
			PROCESS_INFORMATION pi;

			memset(&si, 0, sizeof(si));
			si.cb = sizeof(si);

			if (CreateProcess(NULL, initialProgram, NULL, NULL, TRUE, CREATE_DEFAULT_ERROR_MODE, NULL, NULL, &si, &pi))
			{
				BOOL processIdle = FALSE;
				BOOL processTimedOut = FALSE;
				DWORD processStatus = WAIT_TIMEOUT;
				DWORD startTime = GetTickCount();

				while (doInitialProgramRunner && processStatus == WAIT_TIMEOUT && !processTimedOut)
				{
					if (processIdle || (processStatus = WaitForInputIdle(pi.hProcess, 500)) == 0)
					{
						processIdle = TRUE;

						if (postConnectionDelay < 0)
							processStatus = WaitForSingleObject(pi.hProcess, 500);
					}

					if (doInitialProgramRunner)
					{
						if (processStatus == 0)
						{
							logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Successfully %s Initial-Program (%s)", (postConnectionDelay < 0 ? "executed" : "launched"), present(initialProgram));
						}
						else if (processStatus == WAIT_TIMEOUT)
						{
							if ((processTimedOut = postConnectionDelay < 0 && GetTickCount() - startTime >(DWORD)abs(postConnectionDelay)))
							{
								sts = MESSAGE_ERROR;
								errMsg = (char*)realloc(errMsg, sizeof(char) * (strlen(present(initialProgram)) + 256));
								sprintf(errMsg, "Initial-Program (%s) did not complete within (Post-Connection Delay) timeout of %d ms.\0", present(initialProgram), abs(postConnectionDelay));
							}
						}
						else
						{
							LPTSTR lpMsgBuf = NULL;

							sts = MESSAGE_ERROR;

							FormatMessage(FORMAT_MESSAGE_ALLOCATE_BUFFER | FORMAT_MESSAGE_FROM_SYSTEM | FORMAT_MESSAGE_IGNORE_INSERTS, NULL, GetLastError(), MAKELANGID(LANG_NEUTRAL, SUBLANG_DEFAULT), (LPTSTR)&lpMsgBuf, 0, NULL);

							if (lpMsgBuf == NULL || strcmp(lpMsgBuf, "") == 0)
							{
								errMsg = (char*)realloc(errMsg, sizeof(char) * (strlen(present(initialProgram)) + 96));
								sprintf(errMsg, "Initial-Program (%s) failed - System.%s(...) failed\0", present(initialProgram), processIdle ? "WaitForSingleObject" : "WaitForInputIdle");
							}
							else
							{
								char *trimmedErrorMsg = NULL;

								logger->trim(lpMsgBuf, &trimmedErrorMsg);

								errMsg = (char*)realloc(errMsg, sizeof(char) * (strlen(present(initialProgram)) + strlen(trimmedErrorMsg) + 48));
								sprintf(errMsg, "Initial-Program (%s) failed - %s\0", present(initialProgram), trimmedErrorMsg);

								free(trimmedErrorMsg);
							}

							LocalFree(lpMsgBuf);
						}
					}
				}

				if (!doInitialProgramRunner || processTimedOut)
					TerminateProcess(pi.hProcess, 0);

				CloseHandle(pi.hProcess);
				CloseHandle(pi.hThread);
			}
			else
			{
				LPTSTR lpMsgBuf = NULL;

				sts = MESSAGE_ERROR;

				FormatMessage(FORMAT_MESSAGE_ALLOCATE_BUFFER | FORMAT_MESSAGE_FROM_SYSTEM | FORMAT_MESSAGE_IGNORE_INSERTS, NULL, GetLastError(), MAKELANGID(LANG_NEUTRAL, SUBLANG_DEFAULT), (LPTSTR)&lpMsgBuf, 0, NULL);

				if (lpMsgBuf == NULL || strcmp(lpMsgBuf, "") == 0)
				{
					errMsg = (char*)realloc(errMsg, sizeof(char) * (strlen(present(initialProgram)) + strlen(lpMsgBuf) + 96));
					sprintf(errMsg, "Initial-Program (%s) launch failed -System.CreateProcess() failed\0", present(initialProgram));
				}
				else
				{
					char *trimmedErrorMsg = NULL;

					logger->trim(lpMsgBuf, &trimmedErrorMsg);

					errMsg = (char*)realloc(errMsg, sizeof(char) * (strlen(present(initialProgram)) + strlen(trimmedErrorMsg) + 64));
					sprintf(errMsg, "Initial-Program (%s) launch failed - %s\0", present(initialProgram), trimmedErrorMsg);

					free(trimmedErrorMsg);
				}

				LocalFree(lpMsgBuf);
			}
		}
	}
	else
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Connection Type is 1 (Published Application) - Application:[%s] is intepreted as the name of the Published Application, not an Initial-Program command.", present(initialProgram));

	if (doInitialProgramRunner)
	{
		if (sts == MESSAGE_ERROR)
		{
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, errMsg);
			sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_EXTERN, "SZ", CMD_FAIL, errMsg);
		}
		else
		{
			if (postConnectionDelay > 0)
			{
				DWORD startTime = GetTickCount();

				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Sleeping for %d ms (Post-Connection Delay)", postConnectionDelay);

				while (doInitialProgramRunner && GetTickCount() - startTime < (DWORD)postConnectionDelay)
					Sleep(250);
			}

			if (doInitialProgramRunner)
				sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_EXTERN, "SZ", CMD_SUCCESS, "");
		}
	}

	free(errMsg);

	return sts;
}

BOOL MetaFrameAgent::IsInitialProgramRunnerThreadRunning(DWORD timeout)
{
	return initialProgramRunnerThread && WaitForSingleObject(initialProgramRunnerThread, timeout) == WAIT_TIMEOUT;
}

void MetaFrameAgent::StopInitialProgramRunnerThread(char* callingMethod)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	
	sprintf(methodDesc, "%s::StopInitialProgramRunner\0", callingMethod);

	doInitialProgramRunner = FALSE;

	if (initialProgramRunnerThread != NULL)
	{
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Waiting (up to 3 seconds) for InitialProgramRunner thread to end...");

		if (WaitForSingleObject(initialProgramRunnerThread, 3000) != WAIT_OBJECT_0)
		{
			TerminateThread(initialProgramRunnerThread, 0);

			logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "InitialProgramRunner thread has been terminated forcibly.");
		}
		else
			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "InitialProgramRunner thread self-terminated cleanly.");

		CloseHandle(initialProgramRunnerThread);
		initialProgramRunnerThread = NULL;
	}
	else
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "InitialProgramRunner thread is already stopped.");

	free(methodDesc);
}