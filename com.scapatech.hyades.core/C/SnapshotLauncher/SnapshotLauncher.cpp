#include "StdAfx.h"

#define NAME						"SnapshotLauncher"
#define DEFAULT_CONTROLLER_PORT		10232
#define DEFAULT_CLIENT_PORT			10000

Logger *logger = NULL;							// Logger

// Configuration
char* legacySnapshotDb	= NULL;
char* resultsDb			= NULL;
char* snapshotId		= NULL;
char* controllerHost	= NULL;
int controllerPort		= DEFAULT_CONTROLLER_PORT;
int scapaApiLogLevel	= LOG_WARNING;

void createUseage(char ** useage)
{
	*useage = (char*)realloc(*useage, sizeof(char) * 2048);

	sprintf(*useage, "%s will connect to a Scapa Controller service and trigger the single execution of a Scapa test, as defined by a test-definition 'Snapshot' within a 'Results-Database' file held somewhere in the Controller's filesystem.\0", NAME);
	sprintf(*useage, "%s\n\nCommand line arguments:\0", *useage);

	sprintf(*useage, "%s\n\nRequired:\0", *useage);
	sprintf(*useage, "%s\n\n    -rdb XXX\t\tThe Results-Database containing the Snapshot to execute.\0", *useage);

	sprintf(*useage, "%s\n\nThe Results-Database may be specified either as a combination of Project name and Results-Database id (separated by a backslash character), or as a full, file-system path to the Results-Database file.\0", *useage);
	sprintf(*useage, "%s\n\nNote: the '-rdb' argument replaces the deprecated '-snapshot' argument. Both are used to identify a Results-Database. The recommended way to run a specific Snapshot is to fully specify it using both the '-rdb' and '-snapshotId' arguments.\0", *useage);

	sprintf(*useage, "%s\n\nOptional:\0", *useage);
	sprintf(*useage, "%s\n\n    -snapshotId XXX\t\tThe id of the Snapshot to execute. If unspecified success will require that there be only 1 Snapshot in the Results-Database\0", *useage);
	sprintf(*useage, "%s\n\n    -controller XXX:N\t\tScapa Controller specified in format 'hostname:port' (port optional). Default is localhost:%d.\0", *useage, DEFAULT_CONTROLLER_PORT);
	sprintf(*useage, "%s\n\n    -loglevel N\t\tControls log level for Scapa %s (0=error, 1=warning, 2=info, 3=verbose, 4=debug). Default is 1.\0", *useage, NAME);
	sprintf(*useage, "%s\n\n    -scapaApiLoglevel N\tControls log level for Scapa API (0=error, 1=warning, 2=info, 3=verbose, 4=debug). Default is 1.\0", *useage);
	sprintf(*useage, "%s\n\n    -?\t\t\tShow this help.\0", *useage);

	sprintf(*useage, "%s\n\nArguments can be in any order.\0", *useage);
	sprintf(*useage, "%s\nArgument names are not case-sensitive.\0", *useage);
	sprintf(*useage, "%s\nArgument values containing spaces must be enclosed in quotes.\0", *useage);

	sprintf(*useage, "%s\n\nExamples:\0", *useage);
	sprintf(*useage, "%s\n\n%s.exe -rdb \"My Project 1\"\\RDB1485365317695.rdb -snapshotId SNP1677533478281\0", *useage, NAME);
	sprintf(*useage, "%s\n\n%s.exe -rdb \"C:\\my_scapa_snapshots\\My Snapshot 1.rdb\" -snapshotId SNP1597032569127 -controller my_host:12345 -logLevel 2\0", *useage, NAME);
}

void displayConfig(char* callingMethod)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	int logLevel = logger->GetLogLevel();

	sprintf(methodDesc, "%s::displayConfig\0", callingMethod);

	if (resultsDb != NULL)
		logger->Log(LOG_INFO, 0, methodDesc, "ResultsDb:[%s]", resultsDb);
	else
		logger->Log(LOG_INFO, 0, methodDesc, "SnapshotDb:[%s] (deprecated)", legacySnapshotDb);

	logger->Log(LOG_INFO, 0, methodDesc, "SnapshotId:[%s]", snapshotId);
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
			if ((_stricmp(__argv[i], "-snp") == 0 || _stricmp(__argv[i], "-snapshot") == 0) && i<__argc)
			{
				i++;

				legacySnapshotDb = (char*)realloc(legacySnapshotDb, sizeof(char) * (strlen(__argv[i]) + 1));
				sprintf(legacySnapshotDb, "%s\0", __argv[i]);
			}
			else if (_stricmp(__argv[i], "-rdb") == 0 && i < __argc)
			{
				i++;

				resultsDb = (char*)realloc(resultsDb, sizeof(char) * (strlen(__argv[i]) + 1));
				sprintf(resultsDb, "%s\0", __argv[i]);
			}
			else if (_stricmp(__argv[i], "-snapshotId") == 0 && i < __argc)
			{
				i++;

				snapshotId = (char*)realloc(snapshotId, sizeof(char) * (strlen(__argv[i]) + 1));
				sprintf(snapshotId, "%s\0", __argv[i]);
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
		if (!(valid = legacySnapshotDb != NULL || resultsDb != NULL))
			logger->Log(LOG_ERROR, 0, methodDesc, "No Results-Database specified.");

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

		// Run Snapshot
		if (resultsDb != NULL)
		{
			if ((err = ControllerRunResultsDbSnapshot(controller, resultsDb, snapshotId == NULL ? "" : snapshotId, runId, &capacity, &errCode, &errLen)) == 0)
				logger->Log(LOG_INFO, 0, methodDesc, "'ControllerRunResultsDbSnapshot' Succeeded - ResultsDb:[%s]-Snapshot:[%s] - Launched Successfully - RunGuid:[%s]", resultsDb, snapshotId, runId);
		}
		else if (legacySnapshotDb != NULL)
		{
			if ((err = ControllerRunSnapshot(controller, legacySnapshotDb, runId, &capacity, &errCode, &errLen)) == 0)
				logger->Log(LOG_INFO, 0, methodDesc, "'ControllerRunSnapshot' Succeeded - ResultsDb:[%s]-Snapshot:[%s] - Launched Successfully - RunGuid:[%s]", resultsDb, snapshotId, runId);
		}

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

	if (fetchArgs(methodDesc, lpCmdLine) && (legacySnapshotDb != NULL || resultsDb != NULL))
		err = runScapaAPISequence(methodDesc);

	if(err == 0)
		logger->Log(LOG_INFO, 0, methodDesc, "Completed - Success");
	else
		logger->Log(LOG_ERROR, 0, methodDesc, "Completed - Failure - ErrorCode:[%d]", err);

	free(legacySnapshotDb);
	free(resultsDb);
	free(snapshotId);
	free(controllerHost);

	return err;
}