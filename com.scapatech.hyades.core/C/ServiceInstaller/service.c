#pragma once

#include <stdio.h>
#include <stdlib.h>
#include <windows.h>
#include <winbase.h>
#include <process.h>
#include <winsvc.h>

#include "logging.h"
#include "registry.h"
#include "service.h"
#include "servicefile.h"

SERVICE_STATUS serviceStatus;
SERVICE_STATUS_HANDLE serviceStatusHandle;

BOOL running = TRUE;

char* serviceExe = NULL;

void WINAPI ServiceMain(DWORD argc, LPTSTR *argv)
{
	char* serviceName = argv[0];
	char* methodDesc = (char*)malloc(strlen(serviceName) + 24);

	sprintf(methodDesc, "ServiceMain('%s')", serviceName);

	if (argc > 1)
	{
		logLevel = atoi(argv[1]);
		Log(LOG_DEBUG, 0, methodDesc, "Started");
		logArgs(methodDesc, argc, argv);
	}

	if ((serviceStatusHandle = RegisterServiceCtrlHandler(serviceName, ServiceCtrlHandler)) != (SERVICE_STATUS_HANDLE)0)
	{
		DWORD serviceError = NO_ERROR;

		serviceStatus.dwServiceType = SERVICE_WIN32_OWN_PROCESS;
		serviceStatus.dwCurrentState = SERVICE_START_PENDING;
		serviceStatus.dwControlsAccepted = 0;				//  SERVICE_ACCEPT_STOP | SERVICE_ACCEPT_PAUSE_CONTINUE;
		serviceStatus.dwWin32ExitCode = 0;					// ERROR_SERVICE_SPECIFIC_ERROR;
		serviceStatus.dwServiceSpecificExitCode = NO_ERROR;	// serviceError;
		serviceStatus.dwCheckPoint = 0;
		serviceStatus.dwWaitHint = 2000;

		if (SetServiceStatus(serviceStatusHandle, &serviceStatus))
		{
			char* serviceStateDesc = NULL;

			if (getServiceConfigFromRegistry(methodDesc))
			{
				STARTUPINFO startupInfo;
				PROCESS_INFORMATION processInfo;
				char* absolutePath = NULL;
				int wrkDrLen = serviceWrkDir ? strlen(serviceWrkDir) : 0;

				if (wrkDrLen > 0)
				{
					BOOL wrkDrEndsWithSlash = serviceWrkDir[wrkDrLen - 1] == '/' || serviceWrkDir[wrkDrLen - 1] == '\\';

					if (serviceCmd[0] == '.')
					{
						absolutePath = (char*)malloc(strlen(serviceWrkDir) + strlen(serviceCmd) + 4);
						sprintf(absolutePath, "%s%s%s", serviceWrkDir, wrkDrEndsWithSlash ? "" : "\\", serviceCmd);
					}
					else if (serviceCmd[0] == '/' || serviceCmd[0] == '\\')
					{
						absolutePath = (char*)malloc(strlen(serviceWrkDir) + strlen(serviceCmd) + 4);
						sprintf(absolutePath, "%s%s", serviceWrkDir, serviceCmd + (wrkDrEndsWithSlash ? 1 : 0));
					}
				}

				if (absolutePath == NULL)
				{
					absolutePath = (char*)malloc(strlen(serviceCmd) + 1);
					sprintf(absolutePath, "%s", serviceCmd);
				}

				startupInfo.lpReserved = NULL;
				startupInfo.lpDesktop = NULL;
				startupInfo.lpTitle = serviceName;
				startupInfo.dwFlags = 0;
				startupInfo.cbReserved2 = 0;
				startupInfo.lpReserved2 = NULL;

				memset(&startupInfo, 0, sizeof(startupInfo));
				memset(&processInfo, 0, sizeof(processInfo));

				running = TRUE;

				while (running)	// Main service loop
				{
					if (processInfo.hProcess == NULL && (serviceStatus.dwCurrentState == SERVICE_RUNNING || serviceStatus.dwCurrentState == SERVICE_START_PENDING || serviceStatus.dwCurrentState == SERVICE_CONTINUE_PENDING))
					{
						if (CreateProcess(NULL, absolutePath, NULL, NULL, TRUE, CREATE_NO_WINDOW, NULL, serviceWrkDir, &startupInfo, &processInfo))
						{
							Log(LOG_INFO, 0, methodDesc, "Command-Process launched - CreateProcess(%s) succeeded", absolutePath);

							serviceStatus.dwCurrentState = SERVICE_RUNNING;
							serviceStatus.dwControlsAccepted = SERVICE_ACCEPT_STOP | SERVICE_ACCEPT_PAUSE_CONTINUE;
							serviceStatus.dwWaitHint = 0;

							getServiceStateDesc(serviceStatus.dwCurrentState, &serviceStateDesc);

							if (running = SetServiceStatus(serviceStatusHandle, &serviceStatus))
								Log(LOG_INFO, 0, methodDesc, "Service started - Service-State:[%s]", serviceStateDesc);
							else
								Log(LOG_ERROR, GetLastError(), methodDesc, "winsvc.SetServiceStatus(%s) failed", serviceStateDesc);
						}
						else
						{
							serviceError = GetLastError();
							Log(LOG_ERROR, serviceError, methodDesc, "Command-Process launch failed - CreateProcess(%s) failed", absolutePath);
							running = FALSE;
						}
					}

					if (running)
					{
						if (processInfo.hProcess != NULL)
						{
							BOOL terminated = FALSE;

							if ((terminated = (WaitForSingleObject(processInfo.hProcess, 500) != WAIT_TIMEOUT)))
							{
								if (serviceAutoRestart)
									Log(LOG_WARNING, 0, methodDesc, "Command-Process termination detected - AutoRestart is ON - Command-Process will be re-launched");
								else
								{
									Log(LOG_WARNING, 0, methodDesc, "Command-Process termination detected - AutoRestart is OFF - Service will stop");
									running = FALSE;
								}
							}
							else
							{
								if (serviceStatus.dwCurrentState == SERVICE_STOP_PENDING || serviceStatus.dwCurrentState == SERVICE_PAUSE_PENDING ||
									serviceStatus.dwCurrentState == SERVICE_STOPPED || serviceStatus.dwCurrentState == SERVICE_PAUSED)
								{
									TerminateProcess(processInfo.hProcess, PROCESS_TERMINATE);
									terminated = TRUE;

									getServiceStateDesc(serviceStatus.dwCurrentState, &serviceStateDesc);
									Log(LOG_INFO, 0, methodDesc, "Command-Process terminated - Service-State:[%s]", serviceStateDesc);

									if (serviceStatus.dwCurrentState == SERVICE_STOP_PENDING || serviceStatus.dwCurrentState == SERVICE_STOPPED)
										running = FALSE;
									else if (serviceStatus.dwCurrentState == SERVICE_PAUSE_PENDING)
									{
										serviceStatus.dwCurrentState = SERVICE_PAUSED;
										
										getServiceStateDesc(serviceStatus.dwCurrentState, &serviceStateDesc);

										if (running = SetServiceStatus(serviceStatusHandle, &serviceStatus))
											Log(LOG_INFO, 0, methodDesc, "Service paused - Service-State:[%s]", serviceStateDesc);
										else
											Log(LOG_ERROR, GetLastError(), methodDesc, "winsvc.SetServiceStatus(%s)) failed", serviceStateDesc);
									}
								}
							}

							if (terminated)
							{
								CloseHandle(processInfo.hProcess);
								CloseHandle(processInfo.hThread);

								processInfo.hProcess = NULL;
								processInfo.hThread = NULL;

								memset(&startupInfo, 0, sizeof(startupInfo));
								memset(&processInfo, 0, sizeof(processInfo));
							}

							if (serviceStatus.dwCurrentState == SERVICE_PAUSED)
							{
								Log(LOG_INFO, 0, methodDesc, "Service is paused - Waiting for un-pause...");

								while (running && serviceStatus.dwCurrentState == SERVICE_PAUSED)
									Sleep(500);

								getServiceStateDesc(serviceStatus.dwCurrentState, &serviceStateDesc);
								Log(LOG_INFO, 0, methodDesc, "Service un-paused - Service-State:[%s]", serviceStateDesc);
							}
						}
					}

					if (serviceStatus.dwCurrentState == SERVICE_STOPPED || serviceStatus.dwCurrentState == SERVICE_STOP_PENDING)
						running = FALSE;
				}

				free(absolutePath);
			}

			serviceStatus.dwCurrentState = SERVICE_STOPPED;
			if (serviceError != NO_ERROR)
			{
				serviceStatus.dwWin32ExitCode = ERROR_SERVICE_SPECIFIC_ERROR;
				serviceStatus.dwServiceSpecificExitCode = serviceError;
			}
			serviceStatus.dwControlsAccepted = 0;
			serviceStatus.dwWaitHint = 0;

			getServiceStateDesc(serviceStatus.dwCurrentState, &serviceStateDesc);

			if (SetServiceStatus(serviceStatusHandle, &serviceStatus))
				Log(LOG_INFO, 0, methodDesc, "Service stopped - Service-State:[%s]", serviceStateDesc);
			else
				Log(LOG_ERROR, GetLastError(), methodDesc, "winsvc.SetServiceStatus(%s) failed", serviceStateDesc);

			free(serviceStateDesc);
		}
		else
			Log(LOG_ERROR, GetLastError(), methodDesc, "winsvc.SetServiceStatus(SERVICE_START_PENDING) failed");
	}
	else
		Log(LOG_ERROR, GetLastError(), methodDesc, "winsvc.RegisterServiceCtrlHandler() failed");

	Log(LOG_DEBUG, 0, methodDesc, "Completed");
	
	free(methodDesc);
}

void WINAPI ServiceCtrlHandler(DWORD Opcode)
{
	char* methodDesc = "ServiceCtrlHandler";

	switch (Opcode)
	{
	case SERVICE_CONTROL_PAUSE:

		Log(LOG_DEBUG, 0, methodDesc, "SERVICE_CONTROL_PAUSE");
		serviceStatus.dwCurrentState = SERVICE_PAUSE_PENDING;
		SetServiceStatus(serviceStatusHandle, &serviceStatus);
		break;

	case SERVICE_CONTROL_CONTINUE:

		Log(LOG_DEBUG, 0, methodDesc, "SERVICE_CONTROL_CONTINUE");
		serviceStatus.dwCurrentState = SERVICE_CONTINUE_PENDING;
		SetServiceStatus(serviceStatusHandle, &serviceStatus);
		break;

	case SERVICE_CONTROL_STOP:

		Log(LOG_DEBUG, 0, methodDesc, "SERVICE_CONTROL_STOP");
		serviceStatus.dwCurrentState = SERVICE_STOP_PENDING;
		SetServiceStatus(serviceStatusHandle, &serviceStatus);
		break;

	case SERVICE_CONTROL_INTERROGATE:

		Log(LOG_DEBUG, 0, methodDesc, "SERVICE_CONTROL_INTERROGATE");
		break;
	}
}

void getServiceStateDesc(DWORD status, char** desc)
{
	*desc = (char*)realloc(*desc, 32);

	switch (status)
	{
	case SERVICE_STOPPED:
		sprintf(*desc, "SERVICE_STOPPED");
		break;
	case SERVICE_START_PENDING:
		sprintf(*desc, "SERVICE_START_PENDING");
		break;
	case SERVICE_STOP_PENDING:
		sprintf(*desc, "SERVICE_STOP_PENDING");
		break;
	case SERVICE_RUNNING:
		sprintf(*desc, "SERVICE_RUNNING");
		break;
	case SERVICE_CONTINUE_PENDING:
		sprintf(*desc, "SERVICE_CONTINUE_PENDING");
		break;
	case SERVICE_PAUSE_PENDING:
		sprintf(*desc, "SERVICE_PAUSE_PENDING");
		break;
	case SERVICE_PAUSED:
		sprintf(*desc, "SERVICE_PAUSED");
		break;
	default:
		sprintf(*desc, "%lu (UNKNOWN)", status);
		break;
	}
}