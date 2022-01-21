#include "StdAfx.h"

#define NAME						"TestLauncher"
#define DEFAULT_CONTROLLER_PORT		10232
#define DEFAULT_CLIENT_PORT			10000

Logger *logger = NULL;							// Logger

// Configuration
char* project = NULL;							// The Project that contains the Test
char* test = NULL;								// The Test
char* controllerHost = NULL;					// Scapa Controller host name
int controllerPort = DEFAULT_CONTROLLER_PORT;	// Scapa Controller port number
int scapaApiLogLevel = LOG_WARNING;				// Scapa API log level

void createUseage(char ** useage)
{
	*useage = (char*)realloc(*useage, sizeof(char) * 2048);

	sprintf(*useage, "%s will connect to a Scapa Controller service and trigger the single execution of a named Scapa Test, as defined in a Project database file stored on the Scapa Controller host.\0", NAME);
	sprintf(*useage, "%s\nA new, or existing, Snapshot will be automatically identified where the executed test data will be stored as a new Run. On success, the ProjectName, SnapshotId, and RunGuid will be written to stdout.\0", *useage);
	sprintf(*useage, "%s\n\nCommand line arguments:\0", *useage);

	sprintf(*useage, "%s\n\nRequired:\0", *useage);
	sprintf(*useage, "%s\n\n    -project XXX\t\tThe name of the Project containing the Test to execute.\0", *useage);
	sprintf(*useage, "%s\n\n    -test XXX\t\tThe id of the Test to execute.\0", *useage);

	sprintf(*useage, "%s\n\nOptional:\0", *useage);
	sprintf(*useage, "%s\n\n    -controller XXX:N\t\tScapa Controller specified in format 'hostname:port' (port optional). Default is localhost:%d.\0", *useage, DEFAULT_CONTROLLER_PORT);
	sprintf(*useage, "%s\n\n    -loglevel N\t\tControls log level for Scapa %s (0=error, 1=warning, 2=info, 3=verbose, 4=debug). Default is 1.\0", *useage, NAME);
	sprintf(*useage, "%s\n\n    -scapaApiLoglevel N\tControls log level for Scapa API (0=error, 1=warning, 2=info, 3=verbose, 4=debug). Default is 1.\0", *useage);
	sprintf(*useage, "%s\n\n    -?\t\t\tShow this help.\0", *useage);

	sprintf(*useage, "%s\n\nArguments can be in any order.\0", *useage);
	sprintf(*useage, "%s\nArgument names are not case-sensitive.\0", *useage);
	sprintf(*useage, "%s\nArgument values containing spaces must be enclosed in quotes.\0", *useage);

	sprintf(*useage, "%s\n\nExamples:\0", *useage);
	sprintf(*useage, "%s\n\n%s.exe -project \"My Project 1\" -test TST1485366317694\0", *useage, NAME);
}

void displayConfig(char* callingMethod)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	int logLevel = logger->GetLogLevel();

	sprintf(methodDesc, "%s::displayConfig\0", callingMethod);

	logger->Log(LOG_INFO, 0, methodDesc, "Project:[%s]", project);
	logger->Log(LOG_INFO, 0, methodDesc, "Test:[%s]", test);
	logger->Log(LOG_INFO, 0, methodDesc, "Controller:[%s:%d]", controllerHost, controllerPort);
	logger->Log(LOG_INFO, 0, methodDesc, "Log Level:[%d(%s)]", logLevel, logLevel == 0 ? "error" : (logLevel == 1 ? "warning" : (logLevel == 2 ? "info" : (logLevel == 3 ? "verbose" : "debug"))));
	logger->Log(LOG_INFO, 0, methodDesc, "Scapa API Log Level:[%d(%s)]", scapaApiLogLevel, scapaApiLogLevel == 0 ? "error" : (scapaApiLogLevel == 1 ? "warning" : (scapaApiLogLevel == 2 ? "info" : (scapaApiLogLevel == 3 ? "verbose" : "debug"))));

	free(methodDesc);
}

BOOL fetchArgs(char* callingMethod, LPSTR cmdline)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	BOOL valid = TRUE;
	BOOL help = FALSE;
	BOOL pureHelp = FALSE;	// pureHelp means -h is the ONLY argument

	sprintf(methodDesc, "%s::fetchArgs\0", callingMethod);

	if (__argc == 1)
	{
		help = TRUE;

		pureHelp = TRUE;
	}
	else
	{
		for (int i=1; i<__argc && valid; i++)
		{
			if ((_stricmp(__argv[i], "-prj") == 0 || _stricmp(__argv[i], "-project") == 0) && i<__argc)
			{
				i++;

				project = (char*)realloc(project, sizeof(char) * (strlen(__argv[i]) + 1));
				sprintf(project, "%s\0", __argv[i]);
			}
			else if ((_stricmp(__argv[i], "-tst") == 0 || _stricmp(__argv[i], "-test") == 0) && i < __argc)
			{
				i++;

				test = (char*)realloc(test, sizeof(char) * (strlen(__argv[i]) + 1));
				sprintf(test, "%s\0", __argv[i]);
			}
			else if ((_stricmp(__argv[i], "-controller") == 0) && i<__argc)
			{
				char* colon = NULL;
				char* tmp = NULL;
				int bufsize = 0;

				i++;

				bufsize = strlen(__argv[i]) + 1;

				tmp = (char*)malloc(sizeof(char) * bufsize);
				sprintf(tmp, "%s\0", __argv[i]);

				controllerHost = (char*)realloc(controllerHost, sizeof(char) * bufsize);
				memset(controllerHost, 0, bufsize);

				colon = strstr(tmp, ":");

				if (colon)
				{
					memcpy(controllerHost, tmp, sizeof(char) * (colon - tmp));

					if ((colon - tmp) < (bufsize - 2))
						controllerPort = atoi(colon + sizeof(char));
				}
				else
					sprintf(controllerHost, "%s\0", tmp);

				free(tmp);
			}
			else if (_stricmp(__argv[i], "-logLevel") == 0 && i<__argc)
			{
				i++;

				logger->SetLogLevel(atoi(__argv[i]));
			}
			else if (_stricmp(__argv[i], "-scapaApiLogLevel") == 0 && i<__argc)
			{
				i++;

				scapaApiLogLevel = atoi(__argv[i]);
			}
			else if (_stricmp(__argv[i], "-h") == 0 || _stricmp(__argv[i], "-help") == 0 || _stricmp(__argv[i], "-?") == 0 || _stricmp(__argv[i], "/h") == 0 || _stricmp(__argv[i], "/?") == 0)
			{
				help = TRUE;
				pureHelp = __argc == 2; // Its only pure help if the help switch is the only argument.
			}
			else
			{
				logger->Log(LOG_ERROR, 0, methodDesc, "Invalid Argument #%d:[%s]", i, __argv[i]);

				valid = FALSE;
			}
		}

		if (controllerHost == NULL || !strlen(controllerHost))
		{
			controllerHost = (char*)realloc(controllerHost, sizeof(char) * 10);
			sprintf(controllerHost, "localhost\0");
		}

		if (controllerPort <= 0)
			controllerPort = DEFAULT_CONTROLLER_PORT;
	}

	logger->Log(LOG_INFO, 0, methodDesc, "Args:[%s]", cmdline);	// Delay this line till now, to wait 'til the log level has been set.

	if (valid && !pureHelp)
	{
		if (!(valid = project != NULL))
			logger->Log(LOG_ERROR, 0, methodDesc, "No Scapa Project specified.");
		else if (!(valid = test != NULL))
			logger->Log(LOG_ERROR, 0, methodDesc, "No Scapa Test specified.");
	}

	if (valid)
		displayConfig(methodDesc);
	else
		logger->Log(LOG_ERROR, 0, methodDesc, "Invalid Args:[%s]", cmdline);

	if (help)
	{
		char * useage = NULL;

		createUseage(&useage);

		if (pureHelp)
		{
			char title[64];
			sprintf(title, "Scapa %s Useage\0", NAME);
			MessageBox(NULL, useage, title, MB_OK);
		}
		else
			logger->Log(LOG_LOG, 0, methodDesc, "Usage:\n\n%s\n", useage);

		free(useage);
	}

	free(methodDesc);

	return valid;
}

void logScapiError(int errorType, int error, int errlen, char* methodDesc, int logLevel, char* msg)
{
	char errorTypeName[128];
	char* errorMsg = (char*)malloc(sizeof(char) * (errlen + 1));
	unsigned int len = 128;

	GetErrTypeName(errorType, errorTypeName, &len);

	len = errlen + 1;
	
	GetErrorMessage(error, errorMsg, &len);

	logger->Log(logLevel, 0, methodDesc, "%s - %s - %s", msg, errorTypeName, errorMsg);

	free(errorMsg);
}

int runScapaAPISequence(char* callingMethod)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	BOOL ok = FALSE;
	int controller = 0;
	int err;
	int errCode = 0;
	int errLen = 0;

	sprintf(methodDesc, "%s::runScapaAPISequence\0", callingMethod);

	SetLogLevel(scapaApiLogLevel);
	logger->Log(LOG_INFO, 0, methodDesc, "'SetLogLevel' Succeeded - Scapa API log level set to %d(%s)", scapaApiLogLevel, scapaApiLogLevel == 0 ? "error" : (scapaApiLogLevel == 1 ? "warning" : (scapaApiLogLevel == 2 ? "info" : (scapaApiLogLevel == 3 ? "verbose" : "debug"))));

	// Connect
	if ((err = ControllerConnect(&controller, controllerHost, controllerPort, &errCode, &errLen)) == 0)
	{
		char runId[33];
		unsigned int capacity = 33;

		logger->Log(LOG_INFO, 0, methodDesc, "'ControllerConnect' Succeeded - ScapaController:[%d] - %s:%d - Connected", controller, controllerHost, controllerPort);

		// Run Test
		if ((err = ProjectRunTest(controller, project, test, runId, &capacity, &errCode, &errLen)) == 0)
		{
			char resultsDbId[33];

			if ((err = ProjectGetTestResultsDb(controller, project, test, resultsDbId, &capacity, &errCode, &errLen)) == 0)
			{
				logger->Log(LOG_INFO, 0, methodDesc, "'ProjectRunTest' Succeeded - Project:[%s]-Test:[%s]  - Launched Successfully -> ResultsDb:[%s]-RunGuid:[%s]", project, test, resultsDbId, runId);
			}
		}
		

		/*
		if ((err = ProjectTakeTestSnapshot(controller, project, test, snapshotId, &capacity, &errCode, &errLen)) == 0)
		{
			char runId[33];

			logger->Log(LOG_INFO, 0, methodDesc, "'ProjectTakeTestSnapshot' Succeeded - Project:[%s], Test:[%s] -> Snapshot:[%s]", project, test, snapshotId);

			if ((err = ProjectRunSnapshot(controller, project, snapshotId, runId, &capacity, &errCode, &errLen)) == 0)
			{
				logger->Log(LOG_INFO, 0, methodDesc, "'ProjectRunSnapshot' Succeeded - Project:[%s], Snapshot:[%s]  - Launched Successfully -> RunGuid:[%s]", project, snapshotId, runId);
				std::cout << project << "\\" << snapshotId << "\\" << runId;
			}
		}
		*/

		{// Disconnect
			int tmpErrorType = 0;
			int tmpErrCode = 0;
			int tmpErrlen = 0;

			if ((tmpErrorType = ControllerDisconnect(controller, &tmpErrCode, &tmpErrlen)) == 0)
				logger->Log(LOG_INFO, 0, methodDesc, "'ControllerDisconnect' Succeeded - ScapaController:[%d] - Disconnected", controller);
			else
				logScapiError(tmpErrorType, tmpErrCode, tmpErrlen, methodDesc, LOG_WARNING, "Failed to disconnect from Controller");
		}
	}

	if (err == 0)
		logger->Log(LOG_INFO, 0, methodDesc, "Succeeded");
	else
	{
		char tmp[128];
		sprintf(tmp, "Failed - Scapa API Error\0");
		logScapiError(err, errCode, errLen, methodDesc, LOG_ERROR, tmp);
	}

	free(methodDesc);

	return err;
}

int APIENTRY WinMain(HINSTANCE hInstance, HINSTANCE hPrevInstance, LPSTR lpCmdLine, int nCmdShow)
{
	char methodDesc[] = "WinMain";
	int err = -1;

	logger = new Logger();
	logger->Initialise(NAME, LOG_WARNING);

	if (fetchArgs(methodDesc, lpCmdLine) && project != NULL && test != NULL)
		err = runScapaAPISequence(methodDesc);

	if(err == 0)
		logger->Log(LOG_INFO, 0, methodDesc, "Completed - Success");
	else
		logger->Log(LOG_ERROR, 0, methodDesc, "Completed - Failure - ErrorCode:[%d]", err);

	free(project);
	free(test);
	free(controllerHost);

	return err;
}