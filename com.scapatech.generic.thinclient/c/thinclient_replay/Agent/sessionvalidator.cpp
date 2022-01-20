#include "repagent.hpp"

DWORD WINAPI SesionValidatorThreadProc(LPVOID lpParameter)
{
	return ((MetaFrameAgent*)lpParameter)->SessionValidator();
}

int MetaFrameAgent::ValidateSession(char* callingMethod, Message* message)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));

	sprintf(methodDesc, "%s::ValidateSession\0", callingMethod);

	if ((sts = message->UnpackMessage(NULL, logger, logData, methodDesc, message->GetType(), "ZZZI", &windowTitleValidator, &windowClassValidator, &windowProcessNameValidator, &sessionValidationTimeout)) == MESSAGE_SUCCESS)
	{
		if (!IsSessionValidatorThreadRunning(0))
		{
			DWORD tid;

			doSessionValidation = TRUE;

			if ((sessionValidatorThread = CreateThread(NULL, 0, &SesionValidatorThreadProc, this, 0, &tid)))	// Create a thread to scan for the session validation window/process
				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "SessionValidator thread started");
			else
			{
				char errMsg[96];
				sprintf(errMsg, "Unexpected failure creating SessionValidator thread - CreateThread() failed\0");
				logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, errMsg);
				sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_VALIDATE_SESSION, "SZ", CMD_FAIL, errMsg);
			}
		}
		else
		{
			char errMsg[96];
			sprintf(errMsg, "Unexpected failure creating SessionValidator thread - Thread is already running\0");
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, errMsg);
			sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_VALIDATE_SESSION, "SZ", CMD_FAIL, errMsg);
		}
	}

	free(methodDesc);

	return sts;
}

BOOL CALLBACK EnumWindowsProc(HWND hwnd, LPARAM param)
{
	return ((MetaFrameAgent*)param)->CheckWindow(hwnd);
}

int MetaFrameAgent::SessionValidator()
{
	int sts = MESSAGE_SUCCESS;
	char methodDesc[] = "SessionValidator";

	if (sessionValidated = (windowProcessNameValidator == NULL || strcmp(windowProcessNameValidator, "") == 0)
		&& (windowTitleValidator == NULL || strcmp(windowTitleValidator, "") == 0)
		&& (windowClassValidator == NULL || strcmp(windowClassValidator, "") == 0))
		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Session is valid (No validation performed - No validation strings specified for SessionValidationWindowTitle, SessionValidationWindowClass, or SessionValidationWindowProcess).");
	else
	{
		int sweepCount = 0;
		BOOL timedOut = FALSE;
		char timeoutValDesc[24];
		DWORD startTime = GetTickCount();
		int elapsedTime = 0;
		char type[16];

		if (sessionValidationTimeout > 0)
			sprintf(timeoutValDesc, "%d ms\0", sessionValidationTimeout);
		else
			sprintf(timeoutValDesc, "INFINITE\0");

		if ((windowTitleValidator == NULL || strcmp(windowTitleValidator, "") == 0) && (windowClassValidator == NULL || strcmp(windowClassValidator, "") == 0))
			sprintf(type, "Process\0");
		else
			sprintf(type, "Window\0");

		while (!sessionValidated && !timedOut && doSessionValidation)
		{
			sessionValidationPIDCandidate = -1;

			if (windowProcessNameValidator && strcmp(windowProcessNameValidator, ""))
				ScanProcesses();
			else
				EnumDesktopWindows(NULL, &EnumWindowsProc, (LPARAM)this);

			sweepCount++;

			elapsedTime = (int)(GetTickCount() - startTime);

			if (doSessionValidation)
			{
				if (sessionValidated)
					logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - Found Session Validation %s after %d sweep%s, over %d ms", type, sweepCount, sweepCount == 1 ? "" : "s", elapsedTime);
				else
				{
					logger->Log(NULL, sweepCount <= 1 || sweepCount % 5 == 0 ? LOG_INFO : LOG_VERBOSE, 0, methodDesc, logData, "Failed to find Session Validation %s after %d sweep%s, over %d ms", type, sweepCount, sweepCount == 1 ? "" : "s", elapsedTime);

					if (!(timedOut = sessionValidationTimeout > 0 && elapsedTime > sessionValidationTimeout))
					{
						// Wee (interruptable) sleep before next sweep
						int i = 0;
						while (doSessionValidation && i++ < 10)
							Sleep(123);
					}
					else
					{	// Timed out
						char* timeoutErrMsg = (char*)malloc(sizeof(char) * (strlen(SESSION_VALIDATION_TIMEOUT_DESC) + strlen(timeoutValDesc) + 48));
						sprintf(timeoutErrMsg, "%s (%s) triggered after %d ms\0", SESSION_VALIDATION_TIMEOUT_DESC, timeoutValDesc, elapsedTime);
						logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, timeoutErrMsg);
						sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_VALIDATE_SESSION, "SZ", CMD_FAIL, timeoutErrMsg);
						free(timeoutErrMsg);
					}
				}
			}
		}
	}

	if (sessionValidated && doSessionValidation)
		sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_VALIDATE_SESSION, "SZ", CMD_SUCCESS, "");

	return sts;
}

void MetaFrameAgent::ScanProcesses()
{
	char* methodDesc = "SessionValidator::ScanProcesses";
	char* taskListCmd = "tasklist /NH";
	char* taskListOutput = NULL;
	int rslt = RunCommand(methodDesc, NULL, logger, logData, taskListCmd, &taskListOutput);

	if (rslt && taskListOutput && strlen(taskListOutput) && doSessionValidation)
	{
		const int MAX_LINE_LEN = 256;
		int len = strlen(taskListOutput);
		int taskListOutputIndex = 0;
		char ch = 0;
		char line[MAX_LINE_LEN];
		int lineIndex = 0;
		char processName[128];

		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Command:[%s] - stdout:[%s]", taskListCmd, taskListOutput);

		memset(line, 0, MAX_LINE_LEN);

		for (taskListOutputIndex = 0; taskListOutputIndex < len && !sessionValidated && doSessionValidation; taskListOutputIndex++)
		{
			ch = taskListOutput[taskListOutputIndex];

			if (ch == '\n')
			{
				line[lineIndex] = '\0';

				if (sscanf(line, "%s %d", processName, &sessionValidationPIDCandidate) == 2)
				{
					if (strstr(processName, windowProcessNameValidator) == NULL)
						logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Process:[%s], PID:[%d] - Match failed - SessionValidationWindowProcess:[%s] not found in process name", processName, sessionValidationPIDCandidate, windowProcessNameValidator);
					else
					{
						sessionValidated = (windowTitleValidator == NULL || strcmp(windowTitleValidator, "") == 0) && (windowClassValidator == NULL || strcmp(windowClassValidator, "") == 0);

						logger->Log(NULL, sessionValidated ? LOG_INFO : LOG_VERBOSE, 0, methodDesc, logData, "Process:[%s], PID:[%d] - Match succeeded - SessionValidationWindowProcess:[%s] found in Process name", processName, sessionValidationPIDCandidate, windowProcessNameValidator);

						if (!sessionValidated && doSessionValidation)
						{
							logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Process:[%s], PID:[%d] - Searching for Window based on PID", processName, sessionValidationPIDCandidate);

							EnumDesktopWindows(NULL, &EnumWindowsProc, (LPARAM)this);
						}
					}
				}
				else
					logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Unable to parse process name and PID from line:[%s]", line);

				memset(line, 0, MAX_LINE_LEN);
				lineIndex = 0;
			}
			else
				line[lineIndex++] = ch;
		}
	}
	else
		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Windows process listing command:[%s] failed unexpectedly", taskListCmd);

	free(taskListOutput);
}

BOOL MetaFrameAgent::CheckWindow(HWND hwnd)
{
	char methodDesc[64];
	BOOL windowInvalid = FALSE;
	DWORD windowPID;

	GetWindowThreadProcessId(hwnd, &windowPID);

	if (sessionValidationPIDCandidate >= 0)
	{
		sprintf(methodDesc, "SessionValidator::ScanWindows(CandidatePID:%d)\0", sessionValidationPIDCandidate);

		if ((windowInvalid = windowPID != (DWORD)sessionValidationPIDCandidate))
			logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Window:[%d], PID:[%d] - Match failed - Window PID does not match candidate PID identified from SessionValidationWindowProcess:[%s]", (int)hwnd, windowPID, windowProcessNameValidator);
	}
	else
		sprintf(methodDesc, "SessionValidator::ScanWindows\0");

	if (!windowInvalid)
	{
		char windowTitle[512];

		GetWindowText(hwnd, windowTitle, sizeof(windowTitle));

		if (windowTitleValidator && strcmp(windowTitleValidator, "") != 0)
			if ((windowInvalid = strstr(windowTitle, windowTitleValidator) == NULL))
				logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Window:[%d], PID:[%d], Title:[%s] - Match failed - SessionValidationWindowTitle:[%s] not found in Window Title", (int)hwnd, windowPID, windowTitle, windowTitleValidator);

		if (!windowInvalid)
		{
			char windowClassName[256];

			GetClassName(hwnd, windowClassName, sizeof(windowClassName));

			if (windowClassValidator && strcmp(windowClassValidator, "") != 0)
				if ((windowInvalid = strstr(windowClassName, windowClassValidator) == NULL))
					logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Window:[%d], PID:[%d], Title:[%s], Class:[%s] - Match failed - SessionValidationWindowClass:[%s] not found in Window Class name", (int)hwnd, windowPID, windowTitle, windowClassName, windowClassValidator);

			if (!windowInvalid)
			{
				char* winDesc = (char*)malloc(sizeof(char) * (strlen(windowTitle) + strlen(windowClassName) + 96));
				sprintf(winDesc, "Window:[%d], PID:[%d], Title:[%s], Class:[%s]\0", (int)hwnd, windowPID, windowTitle, windowClassName);

				if (TRUE || IsWindowEnabled(hwnd))	// Don't care if the window is enabled yet!?
				{
					if (TRUE || IsWindowVisible(hwnd))	// Don't care if the window is visible yet!?
					{
						sessionValidated = TRUE;

						logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "%s - Match succeeded", winDesc);
					}
					else
						logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "%s - Match succeeded, but window is not visible", winDesc);
				}
				else
					logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "%s - Match succeeded, but window is not enabled", winDesc);

				free(winDesc);
			}
		}
	}

	return !sessionValidated && doSessionValidation;
}

BOOL MetaFrameAgent::IsSessionValidatorThreadRunning(DWORD timeout)
{
	return sessionValidatorThread && WaitForSingleObject(sessionValidatorThread, timeout) == WAIT_TIMEOUT;
}

void MetaFrameAgent::StopSessionValidatorThread(char* callingMethod)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	sprintf(methodDesc, "%s::StopSessionValidator\0", callingMethod);

	doSessionValidation = FALSE;

	if (sessionValidatorThread != NULL)
	{
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Waiting (up to 2 seconds) for SessionValidator thread to end...");

		if (WaitForSingleObject(sessionValidatorThread, 2000) != WAIT_OBJECT_0)
		{
			TerminateThread(sessionValidatorThread, 0);

			logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "SessionValidator thread has been terminated forcibly.");
		}
		else
			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "SessionValidator thread self-terminated cleanly.");

		CloseHandle(sessionValidatorThread);
		sessionValidatorThread = NULL;
	}
	else
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "SessionValidator thread is already stopped.");

	free(methodDesc);
}