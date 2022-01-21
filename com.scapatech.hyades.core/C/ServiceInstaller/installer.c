#pragma once

#include <windows.h>
#include <stdio.h>
#include "logging.h"
#include "servicefile.h"
#include "service.h"
#include "registry.h"

char* constructServiceCommand(char* methodDesc);

BOOL installService(char* callingMethod)
{
	char* methodDesc = (char*)malloc(strlen(callingMethod) + strlen(serviceName) + 24);
	BOOL result = FALSE;
	HANDLE schSCManager = NULL;

	sprintf(methodDesc, "%s.installService(%s)", callingMethod, serviceName);

	Log(LOG_DEBUG, 0, methodDesc, "Started");

	if ((schSCManager = OpenSCManager(NULL, NULL, SC_MANAGER_ALL_ACCESS)))
	{
		HANDLE service = OpenService(schSCManager, serviceName, SERVICE_ALL_ACCESS);
		
		if (service == NULL && GetLastError() == ERROR_SERVICE_DOES_NOT_EXIST)
		{
			char* cmd = constructServiceCommand(methodDesc);

			service = CreateService(schSCManager,
									serviceName,
									serviceTitle == NULL ? serviceName : serviceTitle,
									SERVICE_ALL_ACCESS,
									SERVICE_WIN32_OWN_PROCESS | (serviceInteractive ? SERVICE_INTERACTIVE_PROCESS : 0),
									SERVICE_AUTO_START,
									SERVICE_ERROR_IGNORE,
									cmd,
									NULL, NULL, NULL, NULL, NULL);
			free(cmd);
		}
		else
			Log(LOG_WARNING, 0, methodDesc, "Service is already installed");

		if (service != NULL)
		{
			SERVICE_STATUS serviceStatus;
			char* serviceStateDesc = NULL;

			if (QueryServiceStatus(service, &serviceStatus) && serviceStatus.dwCurrentState == SERVICE_STOPPED)
			{
				char strLogLevel[8];

				sprintf(strLogLevel, "%d", logLevel);

				if (serviceDesc)
				{
					SERVICE_DESCRIPTION description;
					description.lpDescription = serviceDesc;
					ChangeServiceConfig2(service, SERVICE_CONFIG_DESCRIPTION, &description);
				}

				if (storeServiceConfigInRegistry(methodDesc))
				{
					const char *args[] = { strLogLevel };
					if (StartService(service, 1, args))	// StartService will spawn a new process - we'll pass our loglevel to it as its one argument
					{
						int i = 0;

						// We've started the service, now we wait for it to initialise...
						while (++i < 10 && QueryServiceStatus(service, &serviceStatus) && serviceStatus.dwCurrentState == SERVICE_START_PENDING)
							Sleep(500);

						// Finally, log the result
						getServiceStateDesc(serviceStatus.dwCurrentState, &serviceStateDesc);
						if (result = serviceStatus.dwCurrentState == SERVICE_RUNNING)
							Log(LOG_INFO, 0, methodDesc, "Service installation succeeded - Service-State:[%s]", serviceStateDesc);
						else
							Log(LOG_ERROR, serviceStatus.dwServiceSpecificExitCode == NO_ERROR ? 0 : serviceStatus.dwServiceSpecificExitCode, methodDesc, "Service installation %s - Service-State:[%s]", serviceStatus.dwCurrentState == SERVICE_STOPPED ? "failed" : "did not fully succeed", serviceStateDesc);
					}
					else
						Log(LOG_ERROR, GetLastError(), methodDesc, "winsvc.StartService() failed");
				}
			}
			else
			{
				getServiceStateDesc(serviceStatus.dwCurrentState, &serviceStateDesc);
				Log(LOG_ERROR, 0, methodDesc, "Service is already installed and started - Service-State:[%s]", serviceStateDesc);
				result = FALSE;
			}

			free(serviceStateDesc);

			CloseServiceHandle(service);
		}
		else
			Log(LOG_ERROR, GetLastError(), methodDesc, "winsvc.CreateService() failed");

		CloseServiceHandle(schSCManager);
	}
	else
		Log(LOG_ERROR, GetLastError(), methodDesc, "winsvc.OpenSCManager() failed");

	Log(LOG_DEBUG, 0, methodDesc, "Completed");

	free(methodDesc);

	return result;
}

BOOL runService(char* callingMethod)
{
	char* methodDesc = (char*)malloc(strlen(callingMethod) + strlen(serviceName) + 24);
	BOOL result = FALSE;
	SERVICE_TABLE_ENTRY ste[] = { {serviceName, ServiceMain}, {NULL, NULL} };

	sprintf(methodDesc, "%s.runService(%s)", callingMethod, serviceName);

	Log(LOG_INFO, 0, methodDesc, "Started - Awaiting completion of ServiceMain ...");

	if ((result = StartServiceCtrlDispatcher(ste)))
		Log(LOG_INFO, 0, methodDesc, "ServiceMain completed (service stopped)");
	else
		Log(LOG_ERROR, GetLastError(), methodDesc, "winsvc.StartServiceCtrlDispatcher() failed");

	Log(LOG_DEBUG, 0, methodDesc, "Completed");

	free(methodDesc);

	return result;
}

BOOL removeService(char* callingMethod)
{
	char* methodDesc = (char*)malloc(strlen(callingMethod) + strlen(serviceName) + 24);
	BOOL result = FALSE;
	HANDLE schSCManager = NULL;

	sprintf(methodDesc, "%s.removeService(%s)", callingMethod, serviceName);

	Log(LOG_DEBUG, 0, methodDesc, "Started");

	if ((schSCManager = OpenSCManager(NULL, NULL, SC_MANAGER_ALL_ACCESS)))
	{
		HANDLE hService = NULL;

		if ((hService = OpenService(schSCManager, serviceName, SERVICE_ALL_ACCESS)))
		{
			SERVICE_STATUS ret;
			
			ControlService(hService, SERVICE_CONTROL_STOP, &ret);

			removeServiceConfigFromRegistry(methodDesc);

			if ((result = DeleteService(hService)))
				Log(LOG_INFO, 0, methodDesc, "Service removal (uninstallation) succeeded");
			else
				Log(LOG_ERROR, GetLastError(), methodDesc, "winreg.DeleteService() failed");

			CloseServiceHandle(hService);
		}
		else
			Log(LOG_ERROR, GetLastError(), methodDesc, "winreg.OpenService() failed");

		CloseServiceHandle(schSCManager);
	}
	else
		Log(LOG_ERROR, GetLastError(), methodDesc, "winreg.OpenSCManager() failed");

	Log(LOG_DEBUG, 0, methodDesc, "Completed");

	free(methodDesc);

	return result;
}

char* constructServiceCommand(char *methodDesc)
{
	// We need to convert the serviceExe to an absolute path (if its not already), wrap it in quotes, and add the -start switch and serviceName (also quoted) as arguments
	char* cmd = NULL;

	if (!(serviceExe[0] == '\\' && serviceExe[1] == '\\') && !strstr(serviceExe, ":"))
	{
		// Looks like a relative path, so append it to the current directory
		int sz = GetCurrentDirectory(0, NULL);
		int len = sz;

		if (sz > 0)
		{
			sz += strlen(serviceExe) + strlen(serviceName) + 16;
			cmd = (char*)malloc(sz);
			sprintf(cmd, "\"");
			
			GetCurrentDirectory(sz, cmd+1);

			len = strlen(cmd);

			if (cmd[len - 1] != '\\' && cmd[len - 1] != '/')
				strcat(cmd, "\\");

			strcat(cmd, serviceExe);
			strcat(cmd, "\"");

			len = strlen(cmd);

			sprintf(cmd + len, " -start \"%s\"", serviceName);
		}
	}

	if (cmd == NULL)
	{
		cmd = (char*)malloc(strlen(serviceExe) + strlen(serviceName) + 16);
		sprintf(cmd, "\"%s\" -start \"%s\"\0", serviceExe, serviceName);
	}

	Log(LOG_DEBUG, 0, methodDesc, "ServiceCommand:[%s]", cmd);

	return cmd;
}

