#pragma once

#include <stdio.h>
#include <windows.h>

#include "main.h"
#include "logging.h"
#include "servicefile.h"
#include "service.h"
#include "installer.h"
#include "registry.h"

void createUseage(char ** useage)
{
	*useage = (char*)realloc(*useage, sizeof(char) * 2048);

	sprintf(*useage, "%s will install or uninstall a Windows service from a configuration file.", NAME);
	sprintf(*useage, "%s\n\nUseage:\n\n  %s <-installservice|-removeservice> <configuration-file>", *useage, NAME);
	sprintf(*useage, "%s\n\nThe configuration file is a text file containing a list of properties that define the service.", *useage);
	sprintf(*useage, "%s Properties are separated by newlines, each consisting of a name and value, separated by a colon.", *useage);
	sprintf(*useage, "%s\n\nExample:", *useage);
	sprintf(*useage, "%s\n\n  NAME:My Service", *useage);
	sprintf(*useage, "%s\n  DISPLAYNAME:My Service Name", *useage);
	sprintf(*useage, "%s\n  DESCRIPTION:My Service Description", *useage);
	sprintf(*useage, "%s\n  WORKINGDIR:C:\\My Service\\bin", *useage);
	sprintf(*useage, "%s\n  CMDLINE:C:\\My Service\\bin\\myservice.exe arg1 arg2", *useage);
	sprintf(*useage, "%s\n  AUTORESTART:no", *useage);
	sprintf(*useage, "%s\n  INTERACTIVE:yes", *useage);
	sprintf(*useage, "%s\n\nOnly the NAME and CMDLINE properties are actually required to install the service.", *useage);
	sprintf(*useage, "%s\nIf AUTORESTART is true then %s will repeatedly re-try the CMDLINE, if it fails.", *useage, NAME);
	sprintf(*useage, "%s\nIf INTERACTIVE is true then the service will be allowed to interact with the desktop.", *useage);
}

int main(int argc, char* argv[])
{
	char* methodDesc = "main";
	int result = -1;
	BOOL valid = TRUE;
	BOOL help = FALSE;
	BOOL pureHelp = FALSE;	// pureHelp means there are no arguments (or -h is the ONLY argument) - We pop-up a dialog
	
	short mode = MODE_NOOP;

	setLogFile(NAME);

	serviceExe = (char*)realloc(serviceExe, strlen(argv[0]) + 1);
	sprintf(serviceExe, "%s\0", argv[0]);

	if (argc == 1)	// argc should never be less than 1 (first arg is always the executable itself)
	{
		help = TRUE;
		pureHelp = TRUE;
	}
	else
	{
		for (int i = 1; i < argc && valid; i++)
		{
			if (_stricmp(argv[i], "-installservice") == 0 || _stricmp(argv[i], "-startservice") == 0 || _stricmp(argv[i], "-uninstallservice") == 0 || _stricmp(argv[i], "-removeservice") == 0)
			{
				if ((_stricmp(argv[1], "-installservice") == 0))
					mode = MODE_INSTALL_SERVICE;
				else if ((_stricmp(argv[1], "-startservice") == 0))
					mode = MODE_START_SERVICE;
				else if ((_stricmp(argv[1], "-removeservice") == 0) || (_stricmp(argv[1], "-uninstallservice") == 0))
					mode = MODE_UNINSTALL_SERVICE;

				if (valid = ++i < argc)
				{
					serviceFile = (char*)realloc(serviceFile, sizeof(char) * (strlen(argv[i]) + 1));
					sprintf(serviceFile, "%s\0", argv[i]);
				}
				else
					Log(LOG_ERROR, 0, methodDesc, "No service-configuration-file specified.");

			}
			else if (_stricmp(argv[i], "-start") == 0 || _stricmp(argv[i], "-uninstall") == 0 || _stricmp(argv[i], "-remove") == 0)
			{
				if ((_stricmp(argv[1], "-start") == 0))
					mode = MODE_SELF_START;
				else if ((_stricmp(argv[1], "-remove") == 0) || (_stricmp(argv[1], "-uninstall") == 0))
					mode = MODE_UNINSTALL_SERVICE;

				if (valid = ++i < argc)
				{
					serviceName = (char*)realloc(serviceName, sizeof(char) * (strlen(argv[i]) + 1));
					sprintf(serviceName, "%s\0", argv[i]);
				}
				else
					Log(LOG_ERROR, 0, methodDesc, "No service-name specified.");
			}
			else if (_stricmp(argv[i], "-logLevel") == 0)
			{
				if (valid = ++i < argc)
					logLevel = atoi(argv[i]);
				else
					Log(LOG_ERROR, 0, methodDesc, "No -loglevel value specified.");

			}
			else if (_stricmp(argv[i], "-h") == 0 || _stricmp(argv[i], "-help") == 0 || _stricmp(argv[i], "-?") == 0 || _stricmp(argv[i], "/h") == 0 || _stricmp(argv[i], "/?") == 0)
			{
				help = TRUE;
				pureHelp = argc == 2; // Its only pure help if the help switch is the only argument.
			}
			else if (i == 1)
			{
				serviceName = (char*)realloc(serviceName, sizeof(char) * (strlen(argv[i]) + 1));
				sprintf(serviceName, "%s\0", argv[i]);
			}
			else
			{
				Log(LOG_ERROR, 0, methodDesc, "Invalid Argument #%d:[%s]", i, argv[i]);
				valid = FALSE;
			}
		}
	}

	logArgs(methodDesc, argc, argv);	// Delay this line till now, to wait 'til the log level has been set.

	if (valid)
	{
		char * useage = NULL;
		
		if (help)
			createUseage(&useage);

		if (pureHelp)
		{
			if (useage)
			{
				char title[64];
				sprintf(title, "%s Useage\0", NAME);
				MessageBox(NULL, useage, title, MB_OK);
			}

			result = 0;
		}
		else
		{
			if (logLevel >= LOG_INFO)
			{
				Log(LOG_INFO, 0, methodDesc, "Executable:[%s]", serviceExe);
				Log(LOG_INFO, 0, methodDesc, "Operation:[%s]", mode == MODE_INSTALL_SERVICE ? "install-service" : (mode == MODE_START_SERVICE ? "start-service" : (mode == MODE_SELF_START ? "start" : (mode == MODE_UNINSTALL_SERVICE ? "uninstall" : "unspecified"))));
				if (serviceFile)
					Log(LOG_INFO, 0, methodDesc, "ServiceFile:[%s]", serviceFile);
				else if (serviceName)
					Log(LOG_INFO, 0, methodDesc, "ServiceName:[%s]", serviceName);
				Log(LOG_VERBOSE, 0, methodDesc, "Log Level:[%d %s]", logLevel, logLevel == 0 ? "error" : (logLevel == 1 ? "warning" : (logLevel == 2 ? "info" : (logLevel == 3 ? "verbose" : "debug"))));
			}

			if (useage)
				Log(LOG_LOG, 0, methodDesc, "Usage:\n\n%s\n", useage);

			if (serviceFile != NULL)
				getServiceConfigFromFile(methodDesc);

			switch (mode)
			{
				case MODE_INSTALL_SERVICE:
	
					result = installService(methodDesc) ? 0 : result;
					break;

				case MODE_START_SERVICE:

					if (storeServiceConfigInRegistry(methodDesc))
						result = runService(methodDesc) ? 0 : result;
					break;

				case MODE_SELF_START:

					result = runService(methodDesc) ? 0 : result;
					break;

				case MODE_UNINSTALL_SERVICE:

					result = removeService(methodDesc) ? 0 : result;
					break;

				default:
					Log(LOG_ERROR, 0, methodDesc, "Nothing to do");
					break;
			}
		}

		free(useage);
	}
	else
		Log(LOG_ERROR, 0, methodDesc, "Invalid or incomplete arguments");

	free(serviceExe);
	free(serviceFile);
	free(serviceName);
	free(serviceTitle);
	free(serviceDesc);
	free(serviceCmd);
	free(serviceWrkDir);
	free(logFile);
	free(methodDesc);

	return result;
}
