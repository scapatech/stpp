#include "StdAfx.h"

#define NAME						"TaskRunner"
#define DEFAULT_CONTROLLER_PORT		10232
#define DEFAULT_CLIENT_PORT			10000

HMODULE scapaapi = NULL;	// Scapa API Library

// Scapa API Function Pointer Types
typedef int (*funcPtrInt)(int);
typedef int (*funcErrorHandler)(int, char*, unsigned int*);
typedef int (*funcPtrIntErr)(int, int*, int*);
typedef int (*funcPtrIntIntErr)(int, int, int*, int*);
typedef int (*funcPtrIntFloatErr)(int, float, int*, int*);
typedef int (*funcPtrControllerConnect)(int*, char*, int, int*, int*);
typedef int (*funcPtrTestControllerCreate)(int, int*, int*, int*);
typedef int (*funcPtrTestControllerConfigureAddTestComponent)(int, int*, char*, char*, int*, int*);

// Scapa API Function Pointers
funcPtrInt SetLogLevel;
funcErrorHandler GetErrorMessage, GetErrTypeName;
funcPtrIntErr ControllerDisconnect, TestControllerDestroy, TestControllerStartTest, TestControllerWaitForInitialisation, TestControllerStopTest, TestControllerWaitForFinalisation, TestControllerAbortTest;
funcPtrIntIntErr TestComponentConfigurePopulationSize, TestComponentConfigureSimulatedWaitTime, TestComponentConfigureUserRamp, TestComponentSetDrivingConcurrency, TestComponentSetDrivingPeriod;
funcPtrIntFloatErr TestComponentSetScriptWaitMultiplier;
funcPtrControllerConnect ControllerConnect;
funcPtrTestControllerCreate TestControllerCreate;
funcPtrTestControllerConfigureAddTestComponent TestControllerConfigureAddTestComponent;

Logger *logger = NULL;							// Logger

char* taskFile = NULL;							// The path to the task file
char* name = NULL;								// The name of the task/test
char* controllerHost = NULL;					// Scapa Controller host name
int controllerPort = DEFAULT_CONTROLLER_PORT;	// Scapa Controller port number
char* engineHost = NULL;						// Scapa Client host name
int enginePort = DEFAULT_CLIENT_PORT;			// Scapa Client port number
int scapaApiLogLevel = LOG_WARNING;				// Scapa API log level
int simulatedWaitTime = -1;						// Task wait time
float scriptWaitMultiplier = 1.0;				// Task script wait multiplier
int timeout = 0;								// Test execution timeout

HANDLE hTestInitialisedEvent = NULL;			// Event triggered when test initialisation completes.
HANDLE hUserLaunchedEvent = NULL;				// Event triggered when test user has been launched.
HANDLE hTestFinalisedEvent = NULL;				// Event triggered when test finalisation completes.
HANDLE hTestAbortedEvent = NULL;				// Event triggered when the timeout thread aborts the test
HANDLE hTimeoutEvent = NULL;					// Event triggered when timeout expires.

BOOL loadScapaApi()
{
	char methodDesc[] = "loadScapaApi()";
	BOOL ok = FALSE;

	if ((ok = (scapaapi = LoadLibrary(TEXT("scapaapi.dll"))) != NULL))
	{
		char apiName[128];

		sprintf(apiName, "SetLogLevel\0");
		ok = (SetLogLevel = (funcPtrInt)GetProcAddress(scapaapi, apiName)) != NULL;

		if (ok)
		{
			sprintf(apiName, "ControllerConnect\0");
			ok = (ControllerConnect = (funcPtrControllerConnect)GetProcAddress(scapaapi, apiName)) != NULL;
		}

		if (ok)
		{
			sprintf(apiName, "TestControllerCreate\0");
			ok = (TestControllerCreate = (funcPtrTestControllerCreate)GetProcAddress(scapaapi, apiName)) != NULL;
		}

		if (ok)
		{
			sprintf(apiName, "TestControllerConfigureAddTestComponent\0");
			ok = (TestControllerConfigureAddTestComponent = (funcPtrTestControllerConfigureAddTestComponent)GetProcAddress(scapaapi, apiName)) != NULL;
		}

		if (ok)
		{
			sprintf(apiName, "TestComponentConfigurePopulationSize\0");
			ok = (TestComponentConfigurePopulationSize = (funcPtrIntIntErr)GetProcAddress(scapaapi, apiName)) != NULL;
		}

		if (ok)
		{
			sprintf(apiName, "TestComponentConfigureSimulatedWaitTime\0");
			ok = (TestComponentConfigureSimulatedWaitTime = (funcPtrIntIntErr)GetProcAddress(scapaapi, apiName)) != NULL;
		}

		if (ok)
		{
			sprintf(apiName, "TestComponentConfigureUserRamp\0");
			ok = (TestComponentConfigureUserRamp = (funcPtrIntIntErr)GetProcAddress(scapaapi, apiName)) != NULL;
		}

		if (ok)
		{
			sprintf(apiName, "TestComponentSetScriptWaitMultiplier\0");
			ok = (TestComponentSetScriptWaitMultiplier = (funcPtrIntFloatErr)GetProcAddress(scapaapi, apiName)) != NULL;
		}

		if (ok)
		{
			sprintf(apiName, "TestControllerStartTest\0");
			ok = (TestControllerStartTest = (funcPtrIntErr)GetProcAddress(scapaapi, apiName)) != NULL;
		}

		if (ok)
		{
			sprintf(apiName, "TestControllerWaitForInitialisation\0");
			ok = (TestControllerWaitForInitialisation = (funcPtrIntErr)GetProcAddress(scapaapi, apiName)) != NULL;
		}

		if (ok)
		{
			sprintf(apiName, "TestComponentSetDrivingPeriod\0");
			ok = (TestComponentSetDrivingPeriod = (funcPtrIntIntErr)GetProcAddress(scapaapi, apiName)) != NULL;
		}

		if (ok)
		{
			sprintf(apiName, "TestComponentSetDrivingConcurrency\0");
			ok = (TestComponentSetDrivingConcurrency = (funcPtrIntIntErr)GetProcAddress(scapaapi, apiName)) != NULL;
		}

		if (ok)
		{
			sprintf(apiName, "TestControllerStopTest\0");
			ok = (TestControllerStopTest = (funcPtrIntErr)GetProcAddress(scapaapi, apiName)) != NULL;
		}

		if (ok)
		{
			sprintf(apiName, "TestControllerWaitForFinalisation\0");
			ok = (TestControllerWaitForFinalisation = (funcPtrIntErr)GetProcAddress(scapaapi, apiName)) != NULL;
		}

		if (ok)
		{
			sprintf(apiName, "TestControllerAbortTest\0");
			ok = (TestControllerAbortTest = (funcPtrIntErr)GetProcAddress(scapaapi, apiName)) != NULL;
		}

		if (ok)
		{
			sprintf(apiName, "TestControllerDestroy\0");
			ok = (TestControllerDestroy = (funcPtrIntErr)GetProcAddress(scapaapi, apiName)) != NULL;
		}
		
		if (ok)
		{
			sprintf(apiName, "ControllerDisconnect\0");
			ok = (ControllerDisconnect = (funcPtrIntErr)GetProcAddress(scapaapi, apiName)) != NULL;
		}

		if (ok)
		{
			sprintf(apiName, "GetErrorMessage\0");
			ok = (GetErrorMessage = (funcErrorHandler)GetProcAddress(scapaapi, apiName)) != NULL;
		}

		if (ok)
		{
			sprintf(apiName, "GetErrTypeName\0");
			ok = (GetErrTypeName = (funcErrorHandler)GetProcAddress(scapaapi, apiName)) != NULL;
		}

		if (!ok)
			logger->Log(LOG_ERROR, 0, methodDesc, "Failed to load entry point %s in scapaapi.dll", apiName);
	}
	else
		logger->Log(LOG_ERROR, 0, methodDesc, "Failed to load Scapa API library - scapaapi.dll");

	return ok;
}

void createUseage(char ** useage)
{
	*useage = (char*)realloc(*useage, sizeof(char) * 2048);

	sprintf(*useage, "From a given a Scapa .task file, %s will create and execute a fully-automatic Scapa test in which one test-user will run that task once.\0", NAME);
	sprintf(*useage, "%s\n\nCommand line arguments:\0", *useage);

	sprintf(*useage, "%s\n\nRequired:\0", *useage);
	sprintf(*useage, "%s\n    -task XXX\t\tFull path to a Scapa .task file.\0", *useage);

	sprintf(*useage, "%s\n\nOptional:\0", *useage);
	sprintf(*useage, "%s\n    -name XXX\t\tPresentation name for the resulting test. Default is task file base name.\0", *useage);
	sprintf(*useage, "%s\n    -wait N\t\t\tSimulated task wait time (ms). Default is to use the actual wait time specified in the task.\0", *useage);
	sprintf(*useage, "%s\n    -scriptWaitMultiplier N\tScript wait time multiplier (only applies to ThinClient tasks). Default is 1.0.\0", *useage);
	sprintf(*useage, "%s\n    -controller XXX:N\t\tScapa Controller specified in format 'hostname:port' (port optional). Default is localhost:%d.\0", *useage, DEFAULT_CONTROLLER_PORT);
	sprintf(*useage, "%s\n    -client XXX:N\t\tScapa Client specified in format 'hostname:port' (port optional). Default is localhost:%d.\0", *useage, DEFAULT_CLIENT_PORT);
	sprintf(*useage, "%s\n    -timeout N\t\tMaximum time, in ms, allowed for complete test execution. Test is aborted on expiry. Default is 0 (no timeout).\0", *useage);
	sprintf(*useage, "%s\n    -loglevel N\t\tControls log level for Scapa %s (0=error, 1=warning, 2=info, 3=verbose, 4=debug). Default is 1.\0", *useage, NAME);
	sprintf(*useage, "%s\n    -scapaApiLoglevel N\tControls log level for Scapa API (0=error, 1=warning, 2=info, 3=verbose, 4=debug). Default is 1.\0", *useage);
	sprintf(*useage, "%s\n    -?\t\t\tShow this help.\0", *useage);

	sprintf(*useage, "%s\n\nArguments can be in any order.\0", *useage);
	sprintf(*useage, "%s\nArgument names are not case-sensitive.\0", *useage);
	sprintf(*useage, "%s\nArgument values containing spaces must be enclosed in quotes.\0", *useage);

	sprintf(*useage, "%s\n\nExamples:\0", *useage);
	sprintf(*useage, "%s\n\n%s.exe -task \"C:\\my_scapa_testcomponents\\tc1.task\" -client my_host -name \"My Test 1\" -wait 10000 -timeout 60000\0", *useage, NAME);
	sprintf(*useage, "%s\n\n%s.exe -task \"C:\\my_scapa_testcomponents\\tc2.task\" -controller my_host2:12345 -scriptWaitMultiplier 0.25 -logLevel 2\0", *useage, NAME);
}

BOOL fetchArgs(LPSTR cmdline)
{
	char methodDesc[] = "fetchArgs()";

	BOOL valid = TRUE;
	BOOL help = FALSE;
	BOOL pureHelp = FALSE;	// pureHelp means -h is the ONLY argument

	if (__argc == 1)
	{
		help = TRUE;

		pureHelp = TRUE;
	}
	else
	{
		for (int i=1; i<__argc && valid; i++)
		{
			if ((_stricmp(__argv[i], "-tc") == 0 || _stricmp(__argv[i], "-testcomponent") == 0 || _stricmp(__argv[i], "-task") == 0 || _stricmp(__argv[i], "-taskFile") == 0) && i<__argc)
			{
				DWORD fileAtt;
				i++;

				taskFile = (char*)realloc(taskFile, sizeof(char) * (strlen(__argv[i]) + 1));
				sprintf(taskFile, "%s\0", __argv[i]);

				//This will get the file attributes bitlist of the file
				fileAtt = GetFileAttributesA(taskFile);

				if(fileAtt != -1)
				{
					if (!(fileAtt & FILE_ATTRIBUTE_DIRECTORY))
					{
						if (name == NULL)
						{
							// Set the taskName as the base name of the task file.

							int len = strlen(taskFile);
							int nameLen = 0;
							int sepIndex = 0;
							int dotIndex = 0;

							for (int i=0; i<len; i++)
								if (taskFile[i] == '\\' || taskFile[i] == '/')
									sepIndex = i;
								else if (taskFile[i] == '.')
									dotIndex = i;

							if (dotIndex==0)
								dotIndex = len;

							nameLen = (dotIndex - sepIndex) - 1;

							name = (char*)realloc(name, sizeof(char) * nameLen + 1);
							memset(name, 0, nameLen + 1);
							memcpy(name, &taskFile[sepIndex + 1], nameLen);
						}
					}
					else
					{
						logger->Log(LOG_ERROR, 0, methodDesc, "'%s' is a directory, not a valid task file path.", taskFile);
						valid = FALSE;
					}
				}
				else
				{
					logger->Log(LOG_ERROR, 0, methodDesc, "'%s' is not a valid task file path.", taskFile);
					valid = FALSE;
				}
			}
			else if ((_stricmp(__argv[i], "-name") == 0) && i<__argc)
			{
				i++;

				name = (char*)realloc(name, sizeof(char) * (strlen(__argv[i]) + 1));
				sprintf(name, "%s\0", __argv[i]);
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
			else if ((_stricmp(__argv[i], "-client") == 0) && i<__argc)
			{
				char* colon = NULL;
				char* tmp = NULL;
				int bufsize = 0;
				
				i++;

				bufsize = strlen(__argv[i]) + 1;

				tmp = (char*)malloc(sizeof(char) * bufsize);
				sprintf(tmp, "%s\0", __argv[i]);

				engineHost = (char*)realloc(engineHost, sizeof(char) * bufsize);
				memset(engineHost, 0, bufsize);

				colon = strstr(tmp, ":");

				if (colon)
				{
					memcpy(engineHost, tmp, sizeof(char) * (colon - tmp));

					if ((colon - tmp) < (bufsize - 2))
						enginePort = atoi(colon + sizeof(char));
				}
				else
					sprintf(engineHost, "%s\0", tmp);

				free(tmp);
			}
			else if (_stricmp(__argv[i], "-wait") == 0 && i<__argc)
			{
				i++;

				simulatedWaitTime = atoi(__argv[i]);
			}
			else if (_stricmp(__argv[i], "-scriptWaitMultiplier") == 0 && i<__argc)
			{
				i++;

				scriptWaitMultiplier = (float)atof(__argv[i]);
			}
			else if (_stricmp(__argv[i], "-logLevel") == 0 && i<__argc)
			{
				i++;

				logger->SetLogLevel(atoi(__argv[i]));
			}
			else if (_stricmp(__argv[i], "-timeout") == 0 && i<__argc)
			{
				i++;

				timeout = atoi(__argv[i]);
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

		if (engineHost == NULL || !strlen(engineHost))
		{
			engineHost = (char*)realloc(engineHost, sizeof(char) * 10);
			sprintf(engineHost, "localhost\0");
		}

		if (enginePort <= 0)
			enginePort = DEFAULT_CLIENT_PORT;
	}

	if (valid && !pureHelp)
	{
		valid = taskFile != NULL;

		if (!valid)
			logger->Log(LOG_ERROR, 0, methodDesc, "No Scapa task file specified.", taskFile);
	}

	if (!valid)
		logger->Log(LOG_ERROR, 0, methodDesc, "Invalid command arguments: [%s]", cmdline);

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

	return valid;
}

void logError(int errorType, int error, int errlen, char* methodDesc, int logLevel, char* msg)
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

void trigger(HANDLE event)
{
	if (event)
		SetEvent(event);
}

BOOL triggered(HANDLE event)
{
	return event && WaitForSingleObject(event, 0) == WAIT_OBJECT_0;
}

DWORD WINAPI Timeout(LPVOID lpParameter)
{
	char methodDesc[32];

	int testController = *(int*)lpParameter;

	sprintf(methodDesc, "Timeout(%d ms)\0", timeout);

	logger->Log(LOG_INFO, 0, methodDesc, "Timeout started.", NAME, timeout);

	Sleep(timeout);

	trigger(hTimeoutEvent);

	// If the test has not yet completed, but the user has been launched, then we must abort the test here, otherwise the timeout event should be caught and handled by the calling function and the test stopped cleanly
	
	if (!triggered(hTestFinalisedEvent))
	{
		if (triggered(hUserLaunchedEvent))
		{
			int errType, err, len;

			logger->Log(LOG_ERROR, 0, methodDesc, "Timeout expired after the test initialisation has completed and the test user has been launched - Test will be aborted!");

			trigger(hTestAbortedEvent);

			if ((errType = TestControllerAbortTest(testController, &err, &len)) == 0)
				logger->Log(LOG_INFO, 0, methodDesc, "TestController[%d] - Aborted test!", testController);
			else
				logError(errType, err, len, methodDesc, LOG_WARNING, "Failed to abort test");
		}
		else
		{
			if (triggered(hTestInitialisedEvent))
				logger->Log(LOG_ERROR, 0, methodDesc, "Timeout expired after test initialisation completed, but before the test user has been launched. Test will be stopped.");
			else
				logger->Log(LOG_ERROR, 0, methodDesc, "Timeout expired before test initialisation could complete. Test initialisation will be allowed to complete, and then the test will be immediately stopped.");
		}
	}

	return 0;
}

int APIENTRY WinMain(HINSTANCE hInstance, HINSTANCE hPrevInstance, LPSTR lpCmdLine, int nCmdShow)
{
	char methodDesc[] = "WinMain()";
	BOOL commandLineArgsValid = FALSE;
	int success = -1;

	logger = new Logger();
	logger->Initialise(NAME, LOG_WARNING);

	if (fetchArgs(lpCmdLine) && taskFile != NULL)
	{
		int logLevel = logger->GetLogLevel();

		logger->Log(LOG_INFO, 0, methodDesc, "Command: %s", lpCmdLine);
		logger->Log(LOG_INFO, 0, methodDesc, "Task File: %s", taskFile);
		logger->Log(LOG_INFO, 0, methodDesc, "Name: %s", name);
		if (simulatedWaitTime >= 0)
			logger->Log(LOG_INFO, 0, methodDesc, "Simulated Task Wait Time: %d ms", simulatedWaitTime);
		else
			logger->Log(LOG_INFO, 0, methodDesc, "Simulated Task Wait Time: none specified (actual wait time, specified in task, will be used)");
		logger->Log(LOG_INFO, 0, methodDesc, "Script Wait Multiplier: %f (applies only to ThinClient tasks)", scriptWaitMultiplier);
		logger->Log(LOG_INFO, 0, methodDesc, "Controller: %s:%d", controllerHost, controllerPort);
		logger->Log(LOG_INFO, 0, methodDesc, "Client: %s:%d", engineHost, enginePort);
		logger->Log(LOG_INFO, 0, methodDesc, "Timeout: %d ms%s", timeout, timeout > 0 ? "":" (none/infinite)");
		logger->Log(LOG_INFO, 0, methodDesc, "Log Level: %d (%s)", logLevel, logLevel == 0 ? "error" : (logLevel == 1 ? "warning" : (logLevel == 2 ? "info" : (logLevel == 3 ? "verbose" : "debug"))));
		logger->Log(LOG_INFO, 0, methodDesc, "Scapa API Log Level: %d (%s)", scapaApiLogLevel, scapaApiLogLevel == 0 ? "error" : (scapaApiLogLevel == 1 ? "warning" : (scapaApiLogLevel == 2 ? "info" : (scapaApiLogLevel == 3 ? "verbose" : "debug"))));
		
		if (loadScapaApi())
		{
			int controller = 0;
			int errorType = 0;
			int error = 0;
			int errlen = 0;
			int tmpErrorType = 0;
			int tmpError = 0;
			int tmpErrlen = 0;

			char eventName[64];
			
			logger->Log(LOG_INFO, 0, methodDesc, "Scapa API Loaded");

			SetLogLevel(scapaApiLogLevel);

			sprintf(eventName, "TestInitialisedEvent_%4d\0", GetCurrentProcessId());
			hTestInitialisedEvent = CreateEvent(NULL, TRUE, FALSE, eventName);

			sprintf(eventName, "UserLaunchedEvent_%4d\0", GetCurrentProcessId());
			hUserLaunchedEvent = CreateEvent(NULL, TRUE, FALSE, eventName);

			sprintf(eventName, "TestFinalisedEvent_%4d\0", GetCurrentProcessId());
			hTestFinalisedEvent = CreateEvent(NULL, TRUE, FALSE, eventName);

			sprintf(eventName, "TestAbortedEvent_%4d\0", GetCurrentProcessId());
			hTestAbortedEvent = CreateEvent(NULL, TRUE, FALSE, eventName);

			sprintf(eventName, "TimeoutEvent_%4d\0", GetCurrentProcessId());
			hTimeoutEvent = CreateEvent(NULL, TRUE, FALSE, eventName);

			if ((errorType = ControllerConnect(&controller, controllerHost, controllerPort, &error, &errlen)) == 0)
			{
				int testController = 0;

				logger->Log(LOG_INFO, 0, methodDesc, "ScapaController[%d] - %s:%d - Connected!", controller, controllerHost, controllerPort);

				if ((errorType = TestControllerCreate(controller, &testController, &error, &errlen)) == 0)
				{
					int testComponent = 0;

					logger->Log(LOG_INFO, 0, methodDesc, "TestController[%d] - Created", testController);

					if ((errorType = TestControllerConfigureAddTestComponent(testController, &testComponent, name, taskFile, &error, &errlen)) == 0)
					{
						int populationSize = 1;

						logger->Log(LOG_INFO, 0, methodDesc, "TestComponent[%d] - Added", testComponent);

						if ((errorType = TestComponentConfigurePopulationSize(testComponent, populationSize, &error, &errlen)) == 0)
						{
							logger->Log(LOG_INFO, 0, methodDesc, "TestComponent[%d] - Configured - PopulationSize: %d virtual user%s", testComponent, populationSize, populationSize>1?"s":"");

							if (simulatedWaitTime >= 0)
								if ((errorType = TestComponentConfigureSimulatedWaitTime(testComponent, simulatedWaitTime, &error, &errlen)) == 0)
									logger->Log(LOG_INFO, 0, methodDesc, "TestComponent[%d] - Configured - SimulatedWaitTime: %d ms", testComponent, simulatedWaitTime);

							if (errorType == 0)
							{
								if ((errorType = TestControllerStartTest(testController, &error, &errlen)) == 0)
								{
									DWORD tid;
									HANDLE timeoutThread = NULL;

									logger->Log(LOG_INFO, 0, methodDesc, "TestController[%d] - Test created and started.", testController);

									if (timeout > 0)
										timeoutThread = CreateThread(NULL, 0, &Timeout, &testController, 0, &tid);
									else
										logger->Log(LOG_INFO, 0, methodDesc, "No timeout is specified.");

									if ((errorType = TestControllerWaitForInitialisation(testController, &error, &errlen)) == 0)
									{
										trigger(hTestInitialisedEvent);

										logger->Log(LOG_INFO, 0, methodDesc, "TestController[%d] - Test initialised successfully.", testController);

										if (!triggered(hTimeoutEvent))
										{
											if (scriptWaitMultiplier != 1.0)
												if ((errorType = TestComponentSetScriptWaitMultiplier(testComponent, scriptWaitMultiplier, &error, &errlen)) == 0)
													logger->Log(LOG_INFO, 0, methodDesc, "Configured TestComponent[%d] - Set ScriptWaitMultiplier: %f", testComponent, scriptWaitMultiplier);
											
											if (errorType == 0 && !triggered(hTimeoutEvent))
											{
												Sleep(500);

												if (!triggered(hTimeoutEvent))
												{
													trigger(hUserLaunchedEvent);

													if ((errorType = TestComponentSetDrivingPeriod(testComponent, 10000, &error, &errlen)) == 0)
														logger->Log(LOG_INFO, 0, methodDesc, "TestComponent[%d] - Launched 1 user.", testComponent);
												}
											}
										}

										if (!triggered(hTestAbortedEvent))
										{
											Sleep(500);

											if (!triggered(hTestAbortedEvent))
											{
												if ((errorType = TestControllerStopTest(testController, &error, &errlen)) == 0)
												{
													if (!triggered(hTestAbortedEvent))
													{
														logger->Log(LOG_INFO, 0, methodDesc, "TestController[%d] - Test stop initiated. Waiting for test finalisation to complete...", testController);

														if ((errorType = TestControllerWaitForFinalisation(testController, &error, &errlen)) == 0)
														{
															trigger(hTestFinalisedEvent);

															logger->Log(LOG_INFO, 0, methodDesc, "TestController[%d] - Test finalised successfully.", testController);

															success = 0;
														}
													}
												}
											}
										}
									}

									if (timeoutThread)
									{
										if (!triggered(hTimeoutEvent))
										{
											TerminateThread(timeoutThread, 0);
											logger->Log(LOG_INFO, 0, methodDesc, "Timeout (%d ms) was not triggered. Terminated timeout thread.", timeout);
										}

										CloseHandle(timeoutThread);
										timeoutThread = NULL;
									}
								}
							}
						}
					}

					if ((tmpErrorType = TestControllerDestroy(testController, &tmpError, &tmpErrlen)) == 0)
						logger->Log(LOG_INFO, 0, methodDesc, "TestController[%d] - Destroyed", testController);
					else
						logError(tmpErrorType, tmpError, tmpErrlen, methodDesc, LOG_WARNING, "Failed to destroy TestController");
				}

				if ((tmpErrorType = ControllerDisconnect(controller, &error, &errlen)) == 0)
					logger->Log(LOG_INFO, 0, methodDesc, "ScapaController[%d] - Disconnected", controller);
				else
					logError(tmpErrorType, tmpError, tmpErrlen, methodDesc, LOG_WARNING, "Failed to disconnect from ScapaController");
			}

			CloseHandle(hTestInitialisedEvent);
			CloseHandle(hUserLaunchedEvent);
			CloseHandle(hTestFinalisedEvent);
			CloseHandle(hTestAbortedEvent);
			CloseHandle(hTimeoutEvent);

			hTestInitialisedEvent = NULL;
			hUserLaunchedEvent = NULL;
			hTestFinalisedEvent = NULL;
			hTestAbortedEvent = NULL;
			hTimeoutEvent = NULL;
			
			if (success == 0)
				logger->Log(LOG_INFO, 0, methodDesc, "%s Succeeded!", NAME);
			else if (errorType == 0)
				logger->Log(LOG_ERROR, 0, methodDesc, "%s Failed!", NAME);
			else
			{
				char tmp[128];
				sprintf(tmp, "%s Failed! Scapa API Error\0", NAME);

				logError(errorType, error, errlen, methodDesc, LOG_ERROR, tmp);
			}
		}
		else
			logger->Log(LOG_ERROR, 0, methodDesc, "%s Failed! Failed to load Scapa API!", NAME);

		free(taskFile);
		free(name);
		free(controllerHost);
		free(engineHost);
	}

	return success;
}