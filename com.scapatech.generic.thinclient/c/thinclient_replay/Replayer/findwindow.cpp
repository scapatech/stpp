#include "Replayer.hpp"
#include <Tlhelp32.h>

BOOL CALLBACK EnumWindowsProc(HWND hwnd, LPARAM lParam);
BOOL CALLBACK EnumChildWindowsProc(HWND hwnd, LPARAM lParam);

DWORD lastPid;
DWORD lastPPid;

BOOL Replayer::FindSessionClientWindow(char *callingMethod, SE_HANDLE *handle)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	BOOL found = FALSE;
	DWORD startTime = GetTickCount();
	char cliwindesc[] = "Session-Client-Window";

	sprintf(methodDesc, "%s::FindSessionClientWindow\0", callingMethod);

	if (headless)
	{
		found = TRUE;

		if (localScript)
			logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "ThickClient Mode - Script is local to Scapa Client. There is no %s handle to corresponsing to PID:[%d].", cliwindesc, sessionClientPID);
		else
			logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Headless Mode - No client-side keystrokes are specified, therefore the %s handle corresponding to PID:[%d] is not required, and will not be identified.", cliwindesc, sessionClientPID);
	}
	else
	{
		int sweepCount = 0;
		BOOL timedOut = FALSE;
		char timeoutValDesc[24];

		if (isValid(extraKeystrokes))
			logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Extra-KeyStrokes Mode - Client-side extra-keystrokes are specified, therefore the %s handle corresponding to PID:[%d] must be identified.", cliwindesc, sessionClientPID);
		else if (isValid(retryKeystrokes) && _stricmp(retryKeystrokes, RETRY_KEY_NONE) && _stricmp(retryKeystrokes, RETRY_KEY_EXTRA))//else if (startupKey)
			logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Retry-KeyStroke Mode - Cient-side retry-keystrokes are specified, therefore the %s handle corresponding to PID:[%d] must be identified.", cliwindesc, sessionClientPID);
		else if (rdp8)
			logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "RDP 8 Mode - With RDP 8 there is the possibility of a security nag dialog associated with the session client, therefore the %s handle corresponding to PID:[%d] will be identified, as part of identifying and dismissing the dialog.", cliwindesc, sessionClientPID);
		else
			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Unexpected Mode - Identification of the %s handle corresponsing to PID:[%d] has been invoked despite there being no client-side keystrokes specified and the protocol not being RDP8.", cliwindesc, sessionClientPID);

		if (sessionClientStartupTimeout > 0)
			sprintf(timeoutValDesc, "%d ms\0", sessionClientStartupTimeout);
		else
			sprintf(timeoutValDesc, "INFINITE\0");

		ResolveTokens(methodDesc, handle, sessionClientWindowTitle, &sessionClientWindowTitleDetok, FALSE, FALSE, FALSE);

		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Searching for %s handle using PID:[%d] - Timeout:[%s (%s)]", cliwindesc, sessionClientPID, timeoutValDesc, SESSION_CLIENT_STARTUP_TIMEOUT_DESC);

		if (rdp8)
		{
			/**
			 * We use special looping logic to find the RDP8 security nag dialog, which might, or might not, be there.
			 */

			int foundWindowSweep = 0;

			while(!foundWindow && !timedOut)
			{
				findWindowSweepCount = sweepCount + 1;
				findWindowWindowCount = 1;

				processesSnapshot = CreateToolhelp32Snapshot(TH32CS_SNAPPROCESS, 0);
				EnumDesktopWindows(NULL, &EnumWindowsProc, (LPARAM)this);
				CloseHandle(processesSnapshot);

				sweepCount++;

				if (!foundWindow)
				{
					int sweepTime = (int)(GetTickCount() - startTime);

					logger->Log(handle, sweepCount == 1 || sweepCount % 5 ? LOG_VERBOSE:LOG_WARNING, 0, methodDesc, logData, "Failed to find %s for PID:[%d] after %d sweeps, over %d ms", cliwindesc, sessionClientPID, sweepCount, sweepTime);
				}
				else
				{
					if (foundWindowSweep == 0)
						foundWindowSweep = sweepCount;

					if (rdp8NagWnd != nullptr)
					{
						int sleep = 0;

						logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Found MS RDP8 security nag dialog - sending keystroke 'n' to dismiss it...");
						
						SendKeystrokes(methodDesc, handle, rdp8NagWnd, "n", &sleep);
					}
					else
					{
						if (sweepCount <= foundWindowSweep + 2)
						{
							logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Found %s, but failed to find any RDP8 security nag dialog. Performing another sweep to confirm its absence...", cliwindesc);

							foundWindow = FALSE;
						}
						else
							logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Found %s, but failed to find any RDP8 security nag dialog. Assuming the nag dialog has been deactivated in the environment!", cliwindesc);
					}
				}

				if (!foundWindow)
					if ((timedOut = sessionClientStartupTimeout > 0 && (int)(GetTickCount() - startTime) > sessionClientStartupTimeout))
						logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "%s (%s) triggered after %d ms", SESSION_CLIENT_STARTUP_TIMEOUT_DESC, timeoutValDesc, (int)(GetTickCount() - startTime));
					else
						Sleep(1000); // Little sleep before next sweep
			}
		}
		else
		{
			/**
			 * Otherwise, just use the normal logic
			 */

			DWORD sweepStartTime = GetTickCount();

			while(!foundWindow && !timedOut)
			{
				findWindowSweepCount = sweepCount+1;
				findWindowWindowCount = 1;

				sweepStartTime = GetTickCount();

				processesSnapshot = CreateToolhelp32Snapshot(TH32CS_SNAPPROCESS, 0);
				EnumDesktopWindows(NULL, &EnumWindowsProc, (LPARAM)this);
				CloseHandle(processesSnapshot);

				if (findWindowWindowCount > 0)
				{
					int sweepTime = (int)(GetTickCount() - sweepStartTime);
					logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Windows-Checked:[%d] - Sweep-Time:[%d ms] - Average-Window-Time:[%f ms]", findWindowWindowCount, sweepTime, (float)sweepTime / findWindowWindowCount);
				}

				sweepCount++;

				if (!foundWindow)
				{
					logger->Log(handle, sweepCount == 1 || sweepCount % 5 ? LOG_VERBOSE:LOG_WARNING, 0, methodDesc, logData, "Failed to find %s (PID:[%d]) after %d sweeps, over %d ms", cliwindesc, sessionClientPID, sweepCount, (int)(GetTickCount() - startTime));

					if ((timedOut = sessionClientStartupTimeout > 0 && (int)(GetTickCount() - startTime) > sessionClientStartupTimeout))
						logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "%s (%s) triggered after %d ms", SESSION_CLIENT_STARTUP_TIMEOUT_DESC, timeoutValDesc, (int)(GetTickCount() - startTime));
					else
						Sleep(1000); // Wee sleep before next sweep
				}
			}
		}

		

		if (foundWindow)
		{
			found = TRUE;

			if (logData->logLevel >= LOG_INFO)
			{
				int windowTitlelength;
				char windowClassName[512];
				char* windowTitle = NULL;

				windowTitlelength = GetWindowTextLength(hWnd) + 1;
				windowTitle = (char*)malloc(sizeof(char) * windowTitlelength);
				memset(windowTitle, 0, windowTitlelength);
				GetWindowText(hWnd, windowTitle, windowTitlelength);

				GetClassName(hWnd, windowClassName, 512);

				if (logData->logLevel >= LOG_VERBOSE)
					logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Found %s after %d sweeps, over %d ms - Process ID:[%d], Window Handle:[%d], Class:[%s], Title:[%s]", cliwindesc, sweepCount, (int)(GetTickCount() - startTime), sessionClientPID, hWnd, windowClassName, windowTitle);
				else
					logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Found %s after %d sweeps, over %d ms - Title:[%s]", cliwindesc, sweepCount, (int)(GetTickCount() - startTime), windowTitle);

				free(windowTitle);
			}
		}
		else if (!timedOut)
			logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Unexpected error (after %d sweeps, over %d ms) trying to find %s for PID:[%d] - Timeout:[%s (%s)]", sweepCount, (int)(GetTickCount() - startTime), cliwindesc, sessionClientPID, timeoutValDesc, SESSION_CLIENT_STARTUP_TIMEOUT_DESC);
	}

	free(methodDesc);

	return found;
}


BOOL CALLBACK EnumWindowsProc(HWND hwnd, LPARAM param)
{
	return ((Replayer*)param)->CheckWindow(hwnd);
}

BOOL Replayer::CheckWindow(HWND hwnd)
{
	char methodDesc[64];
	BOOL matched = TRUE;
	char windowClassName[512];
	char windowTitle[512];
	int windowClassNameLen = 0;
	int windowTitleLen = 0;
	DWORD windowTID, windowPID, windowPPID;
	char* windowDesc = NULL;

	sprintf(methodDesc, "CheckWindow(Sweep#%d, Window#%d - %d)\0", findWindowSweepCount, findWindowWindowCount++, (int)hwnd);

	windowClassNameLen = GetClassName(hwnd, windowClassName, sizeof(windowClassName));
	windowTitleLen = GetWindowText(hwnd, windowTitle, sizeof(windowTitle));

	windowTID = GetWindowThreadProcessId(hwnd, &windowPID);
	windowPPID = getParentProcessId(windowPID, processesSnapshot);

	windowDesc = (char*)malloc(sizeof(char) * (64 + windowClassNameLen + windowTitleLen));
	sprintf(windowDesc, "Title[%s], Class[%s], Pid[%d], PPid[%d]\0", windowTitle, windowClassName, windowPID, windowPPID);

	// First, check the window title

	if (isValid(sessionClientWindowTitleDetok) && (windowTitleLen == 0 || strstr(windowTitle, sessionClientWindowTitleDetok) == NULL))
	{
		matched = FALSE;
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "%s - match failed on Session-Client-Window-Title-Validator:[%s]", windowDesc, sessionClientWindowTitleDetok);
	}
	
	if (matched)
	{
		// Next check the window is of the appropriate class

		if (isValid(sessionClientWindowClass))
		{
			if (strstr(windowClassName, sessionClientWindowClass) == NULL)
			{
				matched = FALSE;
				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "%s - match failed on Session-Client-Window-Class-Validator:[%s]", windowDesc, sessionClientWindowClass);
			}
		}
		else
		{
			if (windowClassNameLen < 6 || !(stristr(windowClassName, "TscShellContainerClass") != NULL || stristr(windowClassName, "wMFService") != NULL || stristr(windowClassName, "WFIcaClient") != NULL || _stricmp(windowClassName, "#32770") == 0 || _stricmp(windowClassName, "TSSHELLWND") == 0 || stristr(windowClassName, "WindowsForms10") != NULL))
			{
				matched = FALSE;
				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "%s - match failed on default window class name constraint ('TscShellContainerClass', 'wMFService', 'WFIcaClient', '#32770', 'TSSHELLWND', or 'WindowsForms10')", windowDesc);
			}
		}

		if (matched)
		{
			// Next check the process relationship

			DWORD sessionPID, sessionPPID;

			int processRelationship = 0;

			matched = FALSE;

			sessionPID = sessionClientPID;
			sessionPPID = getParentProcessId(sessionPID, processesSnapshot);

			if (sessionPID == windowPID)				// Process ID's match
				processRelationship = 1;
			else if (sessionPPID == windowPID)			// Window is the parent of our Virtual Channel Process
				processRelationship = 2;
			else if (sessionPPID == windowPPID)			// Window is a sibling of our Virtual Channel Process
				processRelationship = 3;
			else if (isAncestor(sessionPID, windowPID, processesSnapshot))	// Window is a descendant of our Virtual Channel Process
				processRelationship = 4;
			else if (isAncestor(windowPID, sessionPID, processesSnapshot))	// Window is an ancestor of our Virtual Channel Process
				processRelationship = 5;

			if (processRelationship)
			{
				char prDesc[128];

				switch (processRelationship)
				{
					case 1:
						sprintf(prDesc, "window process is the Session Client process (Pid[%d])\0", sessionPID);
						break;
					case 2:
						sprintf(prDesc, "window process is the parent of the Session Client process (Pid[%d])\0", sessionPID);
						break;
					case 3:
						sprintf(prDesc, "window process is a sibling of the Session Client process (Pid[%d])\0", sessionPID);
						break;
					case 4:
						sprintf(prDesc, "window process is a descendant of the Session Client process (Pid[%d])\0", sessionPID);
						break;
					case 5:
						sprintf(prDesc, "window process is an ancestor of the Session Client process (Pid[%d])\0", sessionPID);
						break;
				}

				if (processRelationship == 3) // Special case for Citrix XenApp/XenDesktop
				{
					processRelationship = 0;

					if (IsWindowEnabled(hwnd))
					{
						if (IsWindowVisible(hwnd))
						{
							char citrixClientTitle[] = "Desktop Viewer";

							if(isValid(sessionClientWindowTitleDetok) || stristr(windowTitle, citrixClientTitle))
								processRelationship = 3;
							else
								logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "%s - match failed on special Citrix constraint - %s and window title does not contain text \"%s\"", windowDesc, prDesc, citrixClientTitle);
						}
						else
							logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "%s - match failed on special Citrix constraint - %s and window is not visible", windowDesc, prDesc);
					}
					else
						logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "%s - match failed on special Citrix constraint - %s and window is not enabled", windowDesc, prDesc);
				}

				if (processRelationship)
				{
					if (rdp8 && strcmp(windowTitle, "Remote Desktop Connection") == 0 && _stricmp(windowClassName, "#32770") == 0)
					{
						// Special case for RDP8 - there may be a security nag dialog that we need to dismiss

						logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "%s - found RDP8 security nag dialog (%s)", windowDesc, prDesc);

						rdp8NagWnd = hwnd;	// Store the nag dialog's window handle
					}
					else
					{
						if (IsWindowEnabled(hwnd))
						{
							if(IsWindowVisible(hwnd))
							{
								foundWindow = TRUE;
								hWnd = hwnd;
								sessionClientTID = windowTID;

								matched = TRUE;

								logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "%s - match succeeded (%s)", windowDesc, prDesc);
							}
							else
								logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "%s - %s but window is not visible", windowDesc, prDesc);
						}
						else
							logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "%s - %s but window is not enabled", windowDesc, prDesc);
					}
				}
			}
			else
				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "%s - match failed, no process relationship with the Session Client process (Pid[%d])", windowDesc, sessionPID);
		}
	}

	free(windowDesc);

	return !matched;
}

BOOL isAncestor(int ancestor, int pid, HANDLE snapshot)
{
	int i = 0;
	int MAX_GENERATIONS = 6;

	int parent = getParentProcessId(pid, snapshot);

	while (i++ < MAX_GENERATIONS && parent > 0 && parent != pid && parent != ancestor)
		parent = getParentProcessId(parent, snapshot);

	return parent == ancestor;
}

DWORD getParentProcessId(DWORD pid, HANDLE snapshot)
{
	DWORD result = -1;

	if (lastPid == pid && lastPPid != -1 && lastPPid != 0) 
	{
		result = lastPPid;
	}
	else
	{
		PROCESSENTRY32 entry;

		entry.dwSize = sizeof(PROCESSENTRY32);

		if (Process32First(snapshot, &entry)) 
		{
			do
			{
				if (entry.th32ProcessID == pid) 
				{
					lastPid = pid;
					lastPPid = entry.th32ParentProcessID;

					result = entry.th32ParentProcessID;
				}
			}
			while (result == -1 && Process32Next(snapshot,&entry));
		}
	}

	return result;
}

BOOL CALLBACK EnumChildWindowsProc(HWND hwnd, LPARAM lParam)
{
	return TRUE;

	/*
	DWORD windowPid = 0;
	DWORD tid;
	StartupData *pData;

	pData = (StartupData *)lParam;
	tid = GetWindowThreadProcessId(hwnd, &windowPid);

	if(pData->pid == windowPid)
	{
		char szClassName[512];

		GetClassName(hwnd, szClassName, sizeof(szClassName));

		//ICA
		if(stricmp(szClassName, "CtxICADisp") == 0)
			pData->foundWindow = TRUE;

		//RDP (pre 6)
		if(stricmp(szClassName, "IHWindowClass") == 0)
			pData->foundWindow = TRUE;

		//RDP (pre 6) manual client
		if(stricmp(szClassName, "TSSHELLWND") == 0)
			pData->foundWindow = TRUE;

		if(pData->foundWindow == TRUE)
		{
			pData->hWnd = hwnd;
			pData->tid = tid;
			return FALSE;
		}
	}

	return TRUE;
	*/
}

