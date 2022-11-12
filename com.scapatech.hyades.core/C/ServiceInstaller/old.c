#pragma once

#include <windows.h>
#include <stdio.h>
#include "logging.h"
#include "servicefile.h"
#include "registry.h"

BOOL InstallService(char* methodDesc, char* service_name, char* display_name, char* exe_name, char* description, char* run_workingdir, char* run_cmdline, char* auto_restart, char* has_gui);
BOOL startService(char* methodDesc, char* service_name);
BOOL removeService(char* methodDesc, char* service_name);

int main_old(int argc, char* argv[])
{
	char* methodDesc = "main";
	int result = -1;

	logArgs(methodDesc, argc, argv);

	if (argc > 1)
	{
		if (argc > 2 && _stricmp(argv[1], "-installservice") == 0)
		{
			char* serviceFile = argv[2];
			char* serviceName = NULL;

			if ((serviceName = readServiceFileParam(methodDesc, serviceFile, "NAME")) != NULL)
			{
				char* cmdline = NULL;

				if ((cmdline = readServiceFileParam(methodDesc, serviceFile, "CMDLINE")) != NULL)
				{
					char* exePath = NULL;
					char* serviceDisp = readServiceFileParam(methodDesc, serviceFile, "DISPLAYNAME");
					char* serviceDesc = readServiceFileParam(methodDesc, serviceFile, "DESCRIPTION");
					char* wrkngdir = readServiceFileParam(methodDesc, serviceFile, "WORKINGDIR");
					char* autoRestart = readServiceFileParam(methodDesc, serviceFile, "AUTORESTART");
					char* interactive = readServiceFileParam(methodDesc, serviceFile, "INTERACTIVE");

					BOOL exePathOK = TRUE;

					if ((argv[0][0] == '\\' && argv[0][1] == '\\') || strstr(argv[0], ":"))	// Absolute path - either starts with double backslash (UNC path) or contains a colon (Volume label)
					{
						exePath = (char*)malloc(sizeof(char) * (strlen(argv[0]) + 1));
						sprintf(exePath, "%s\0", argv[0]);
					}
					else
					{
						//Looks like a relative path, append it to the current directory

						int exeLen = MAX_PATH;
						int cdirLen = 0;

						exePath = (char*)malloc(sizeof(char) * exeLen);

						cdirLen = GetCurrentDirectory(exeLen, exePath);

						if (cdirLen > 0)
						{
							if (cdirLen > exeLen)
							{
								exePath = (char*)realloc(exePath, sizeof(char) * cdirLen);
								cdirLen = GetCurrentDirectory(cdirLen, exePath);
							}

							exeLen = cdirLen + strlen(argv[0]) + 4;
							exePath = (char*)realloc(exePath, sizeof(char) * exeLen);

							printf("CURRENTDIR: %s\n", exePath);

							if (exePath[cdirLen - 1] != '\\')
								strcat(exePath, "\\");

							strcat(exePath, argv[0]);
						}
						else
						{
							printf("GetCurrentDirectory() failed - Windows Error Code:%d", GetLastError());
							exePathOK = FALSE;
						}
					}

					if (exePathOK)
					{
						result = InstallService(methodDesc,
							serviceName,
							serviceDisp != NULL ? serviceDisp : serviceName,
							exePath,
							serviceDesc != NULL ? serviceDesc : (serviceDisp != NULL ? serviceDisp : serviceName),
							wrkngdir,
							cmdline,
							autoRestart != NULL && (_stricmp(autoRestart, "yes") == 0 || _stricmp(autoRestart, "on") == 0 || _stricmp(autoRestart, "true") == 0) ? "yes" : "no",
							interactive != NULL && (_stricmp(interactive, "yes") == 0 || _stricmp(interactive, "on") == 0 || _stricmp(interactive, "true") == 0) ? "yes" : "no") ? 0 : result;
					}

					free(exePath);
					free(serviceDisp);
					free(serviceDesc);
					free(wrkngdir);
					free(autoRestart);
					free(interactive);
				}
				else
					printf("Config file must contain a CMDLINE entry\n");

				free(cmdline);
			}
			else
				printf("Config file must contain a NAME entry\n");

			free(serviceName);
		}
		else if (argc > 4 && _stricmp(argv[1], "-controller") == 0)
		{
			char* service = argv[2];
			char* installDir = argv[3];
			char* version = argv[4];
			char* wrkngdir = NULL;
			char* cmdln = NULL;

			wrkngdir = (char*)malloc(sizeof(char) * (strlen(installDir) + 128));
			sprintf(wrkngdir, "%sscapatools\\eclipse\\plugins\\com.scapatech.hyades.core_%s\\runtime\0", installDir, version);

			cmdln = (char*)malloc(sizeof(char) * (strlen(installDir) + (strlen(version) * 7) + 1024));
			sprintf(cmdln, "\"%sscapatools\\eclipse\\plugins\\com.scapatech.hyades.core_%s\\applications\\com.scapatech.java\\jre\\bin\\java.exe\" -cp \"..\\..\\com.scapatech.controller_%s\\runtime\\controller.jar;..\\..\\com.scapatech.utils_%s\\runtime\\utils.jar;..\\..\\com.scapatech.utils_%s\\runtime\\scapajapi.jar;..\\..\\com.scapatech.utils_%s\\runtime\\sqlite-jdbc-3.39.4.0.jar;..\\..\\com.scapatech.sdom_%s\\runtime\\sdom.jar;..\\..\\com.scapatech.sdom_%s\\runtime\\comsunxml.jar;..\\..\\com.scapatech.engine_%s\\runtime\\engine.jar;..\\..\\com.scapatech.testeditor_%s\\applications\\com.scapatech.generic.web\\web.jar\" com.scapatech.controller.SCController Null Null Null Null\0", installDir, version, version, version, version, version, version, version, version, version);

			if (StoreServiceConfigInRegistry(methodDesc, service, wrkngdir, cmdln, "yes"))
				result = startService(methodDesc, service) ? 0 : result;

			free(wrkngdir);
			free(cmdln);
		}
		else if (argc > 4 && _stricmp(argv[1], "-startservice") == 0)
		{
			if (StoreServiceConfigInRegistry(methodDesc, argv[2], argv[3], argv[4], "yes"))
				result = startService(methodDesc, argv[2]) ? 0 : result;
		}
		else if (argc > 2 && _stricmp(argv[1], "-startservice") == 0)
		{
			char* serviceFile = argv[2];
			char* serviceName = NULL;

			Log(LOG_DEBUG, 0, methodDesc, "Start service from configuration file '%s'", serviceFile);

			if ((serviceName = readServiceFileParam(methodDesc, serviceFile, "NAME")))
			{
				char* cmdline = NULL;

				if ((cmdline = readServiceFileParam(methodDesc, serviceFile, "CMDLINE")))
				{
					char* wrkngdir = readServiceFileParam(methodDesc, serviceFile, "WORKINGDIR");

					if (StoreServiceConfigInRegistry(methodDesc, serviceName, wrkngdir, cmdline, "yes"))
						result = startService(methodDesc, serviceName) ? 0 : result;

					free(wrkngdir);
				}
				free(cmdline);
			}
			free(serviceName);
		}
		else if (argc > 2 && (_stricmp(argv[1], "-removeservice") == 0 || _stricmp(argv[1], "-uninstallservice") == 0))
		{
			result = removeService(methodDesc, readServiceFileParam(methodDesc, argv[2], "NAME")) ? 0 : result;
		}
		else
			printf("Usage: ServiceInstaller <-installservice|-removeservice> <config file>");
	}
	else
		printf("Usage: ServiceInstaller <-installservice|-removeservice> <config file>");

	return result;
}

BOOL InstallService(char* callingMethod, char* name, char* disp, char* exe, char* desc, char* wrkngdr, char* cmdln, char* rstrt, char* ui)
{
	char* methodDesc = (char*)malloc(strlen(callingMethod) + strlen(name) + 24);
	BOOL result = FALSE;
	HANDLE schSCManager = NULL;

	sprintf(methodDesc, "%s.InstallService('%s')", callingMethod, name);

	if ((schSCManager = OpenSCManager(NULL, NULL, SC_MANAGER_ALL_ACCESS)))
	{
		DWORD interactive = 0;
		HANDLE schService = NULL;

		if (_stricmp(ui, "yes") == 0)
		{
			printf("Service CAN interact with the desktop (can have a GUI)\n");
			interactive = SERVICE_INTERACTIVE_PROCESS;
		}
		else
			printf("Service CANNOT interact with the desktop (cannot have a GUI)\n");

		if (_stricmp(rstrt, "yes") == 0)
			printf("Service WILL be restarted upon termination\n");
		else
			printf("Service WILL NOT be restarted upon termination\n");

		if ((schService = CreateService(schSCManager, name, disp, SERVICE_ALL_ACCESS, SERVICE_WIN32_OWN_PROCESS | interactive, SERVICE_AUTO_START, SERVICE_ERROR_IGNORE, exe, NULL, NULL, NULL, NULL, NULL)))
		{
			SERVICE_DESCRIPTION description;

			description.lpDescription = desc;
			ChangeServiceConfig2(schService, SERVICE_CONFIG_DESCRIPTION, &description);

			if (StoreServiceConfigInRegistry(methodDesc, name, wrkngdr, cmdln, rstrt))
				if (!(result = StartService(schService, 0, NULL)))
					Log(LOG_ERROR, GetLastError(), methodDesc, "winsvc.StartService() failed");

			CloseServiceHandle(schService);
		}
		else
			Log(LOG_ERROR, GetLastError(), methodDesc, "winsvc.CreateService() failed");

		CloseServiceHandle(schSCManager);
	}
	else
		Log(LOG_ERROR, GetLastError(), methodDesc, "winsvc.OpenSCManager() failed");

	free(methodDesc);

	return result;
}
