#include "pch.h"
#include <iostream>
#include <windows.h>
#include <time.h>
#include "logger.hpp"
#include <scapaapi.h>

#define NAME	"ScapaAPITester"

DWORD WINAPI ThreadProc(LPVOID lpParameter);
void logError(char* methodDesc, int err, int errId, int errMsgLen);
int randy(int span, int min);
void createUseage(char ** useage);

Logger *logger = NULL;

char* name = NULL;
int threadCount = 1;
int loopCount = 1;

char* project = NULL;
char* test = NULL;

char* controllerHost = NULL;
int controllerPort = 10232;
int scapaApiLogLevel = LOG_WARNING;

int controllerId = 0;

CRITICAL_SECTION randomizerCS;

int main(int argc, char* argv[])
{
	char methodDesc[] = "main";
	int errId = 0, errMsgLen = 0;
	int err = 0;
	int myLogLevel = LOG_WARNING;
	int controllerLogLevel = LOG_WARNING;
	BOOL valid = TRUE;
	BOOL help = FALSE;
	BOOL pureHelp = FALSE;	// pureHelp means -h is the ONLY argument

	for (int i = 1; i < __argc && valid; i++)
	{
		if ((_stricmp(__argv[i], "-n") == 0 || _stricmp(__argv[i], "-name") == 0) && i < __argc)
		{
			i++;

			name = (char*)realloc(name, sizeof(char) * (strlen(__argv[i]) + 1));
			sprintf(name, "%s\0", __argv[i]);
		}
		else if ((_stricmp(__argv[i], "-t") == 0 || _stricmp(__argv[i], "-threads") == 0) && i < __argc)
		{
			i++;

			threadCount = atoi(__argv[i]);
		}
		else if ((_stricmp(__argv[i], "-i") == 0 || _stricmp(__argv[i], "-iterations") == 0) && i < __argc)
		{
			i++;

			loopCount = atoi(__argv[i]);
		}
		else if ((_stricmp(__argv[i], "-prj") == 0 || _stricmp(__argv[i], "-project") == 0) && i < __argc)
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
		else if ((_stricmp(__argv[i], "-controller") == 0) && i < __argc)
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
		else if (_stricmp(__argv[i], "-logLevel") == 0 && i < __argc)
		{
			i++;

			myLogLevel = atoi(__argv[i]);
		}
		else if (_stricmp(__argv[i], "-scapaApiLogLevel") == 0 && i < __argc)
		{
			i++;

			scapaApiLogLevel = atoi(__argv[i]);
		}
		else if (_stricmp(__argv[i], "-controllerLogLevel") == 0 && i < __argc)
		{
			i++;

			controllerLogLevel = atoi(__argv[i]);
		}
		else if (_stricmp(__argv[i], "-h") == 0 || _stricmp(__argv[i], "-help") == 0 || _stricmp(__argv[i], "-?") == 0 || _stricmp(__argv[i], "/h") == 0 || _stricmp(__argv[i], "/?") == 0)
		{
			help = TRUE;
			pureHelp = __argc == 2; // Its only pure help if the help switch is the only argument.
		}
		else
		{
			valid = FALSE;
			std::cerr << "Invalid Argument #" << i << ":[" << argv[i] << "]";
		}
	}

	if (name == NULL || !strlen(name))
	{
		name = (char*)realloc(controllerHost, sizeof(char) * (strlen(NAME) + 1));
		sprintf(name, "%s\0", NAME);
	}

	if (controllerHost == NULL || !strlen(controllerHost))
	{
		controllerHost = (char*)realloc(controllerHost, sizeof(char) * 10);
		sprintf(controllerHost, "localhost\0");
	}

	if (controllerPort <= 0)
		controllerPort = 10232;

	logger = new Logger();
	logger->Initialise(name, myLogLevel);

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
			logger->Log(LOG_LOG, 0, methodDesc, (char*)"Usage:\n\n%s\n", useage);

		free(useage);
	}

	if (valid && !pureHelp)
	{
		unsigned int controllerOriginalLogLevel = LOG_WARNING;
		InitializeCriticalSection(&randomizerCS);

		SetLogLevel(scapaApiLogLevel);

		std::cout << "C";
		if (!(err = ControllerConnect(&controllerId, controllerHost, controllerPort, &errId, &errMsgLen)))
		{
			logger->Log(LOG_INFO, 0, methodDesc, (char*)"Connected to Controller(%s:%d) - ConnectionId:[%d]", controllerHost, controllerPort, controllerId);

			std::cout << "L";
			if (!(err = ControllerGetLogLevel(controllerId, &controllerOriginalLogLevel, &errId, &errMsgLen)))
			{
				logger->Log(LOG_INFO, 0, methodDesc, (char*)"Controller(%s:%d) Log Level is %d", controllerHost, controllerPort, controllerOriginalLogLevel);

				if (controllerOriginalLogLevel != controllerLogLevel)
				{
					if (!(err = ControllerSetLogLevel(controllerId, controllerLogLevel, &errId, &errMsgLen)))
					{
						std::cout << "_";
						logger->Log(LOG_INFO, 0, methodDesc, (char*)"Controller(%s:%d) Log Level changed to %d", controllerHost, controllerPort, controllerLogLevel);
					}
				}

				if (!err)
				{
					HANDLE * threads = (HANDLE*)malloc(sizeof(HANDLE) * threadCount);
					DWORD threadId = 0;
					int threadIndex;
					BOOL aThreadIsRunning = FALSE;

					logger->Log(LOG_INFO, 0, methodDesc, (char*)"Starting %d threads, each running %d iterations...", threadCount, loopCount);

					for (threadIndex = 0; threadIndex < threadCount; threadIndex++)
					{
						std::cout << "T";
						threads[threadIndex] = CreateThread(NULL, 0, &ThreadProc, (void*)threadIndex, 0, &threadId);
					}

					aThreadIsRunning = TRUE;
					while (aThreadIsRunning)
					{
						std::cout << "W";
						aThreadIsRunning = FALSE;
						for (threadIndex = 0; threadIndex < threadCount && !aThreadIsRunning; threadIndex++)
							aThreadIsRunning = WaitForSingleObject(threads[threadIndex], 500) == WAIT_TIMEOUT;
					}

					free(threads);

					std::cout << "F";
					logger->Log(LOG_INFO, 0, methodDesc, (char*)"All %d threads finished.", threadCount);

					std::cout << "L";
					if (controllerOriginalLogLevel != controllerLogLevel)
					{
						if (!(err = ControllerSetLogLevel(controllerId, controllerOriginalLogLevel, &errId, &errMsgLen)))
						{
							logger->Log(LOG_INFO, 0, methodDesc, (char*)"Controller(%s:%d) Log Level changed back to %d", controllerHost, controllerPort, controllerOriginalLogLevel);
						}
					}
				}
			}

			std::cout << "D";
			if (!(err = ControllerDisconnect(controllerId, &errId, &errMsgLen)))
			{
				logger->Log(LOG_INFO, 0, methodDesc, (char*)"Disconnected from Controller(%s:%d) - ConnectionId:[%d]", controllerHost, controllerPort, controllerId);
			}
		}

		logError(methodDesc, err, errId, errMsgLen);

		DeleteCriticalSection(&randomizerCS);

		std::cout << "!";
		logger->Log(LOG_INFO, 0, methodDesc, (char*)"Finished");
	}
}

DWORD WINAPI ThreadProcWee(LPVOID lpParameter)
{
	char methodDesc[16];
	char threadDesc[8];

	int index = (int)lpParameter;
	DWORD rtn = 0;
	int err = 0, errId = 0, errMsgLen = 0;
	int terr = 0, terrId = 0, terrMsgLen = 0;

	int testControllerPort = 1234;
	int testControllerId = 0;
	
	sprintf(methodDesc, "Thread %d\0", index + 1);	// For proper logging
	sprintf(threadDesc, "~%d\0", index + 1);		// For minimal stdout

	for (int i = 0; i < loopCount && !err; i++)
	{
		std::cout << "t";
		if (!(err = TestControllerConnect(controllerId, testControllerPort, &testControllerId, &errId, &errMsgLen)))
		{
			logger->Log(LOG_INFO, 0, methodDesc, (char*)"Connected to TestController on Port:[%d] - TestControllerId:[%d]", testControllerPort, testControllerId);
			
			std::cout << "d";
			if (!(terr = TestControllerDisconnect(testControllerId, &terrId, &terrMsgLen)))
				logger->Log(LOG_INFO, 0, methodDesc, (char*)"Disconnected from TestController on Port:[%d] - TestControllerId:[%d]", testControllerPort, testControllerId);
			else
				logError(methodDesc, terr, terrId, terrMsgLen);
		}
		else
			std::cout << "#";
	}
	
	logError(methodDesc, err, errId, errMsgLen);

	std::cout << threadDesc << "|";

	return rtn;

}

DWORD WINAPI ThreadProc(LPVOID lpParameter)
{
	char methodDesc[16];
	char threadDesc[8];

	int index = (int)lpParameter;
	DWORD rtn = 0;
	int err = 0, errId = 0, errMsgLen = 0;
	int terr = 0, terrId = 0, terrMsgLen = 0;
	unsigned int capacity = 128;
	int mySleep = 100;

	sprintf(methodDesc, "Thread %d\0", index + 1);	// For proper logging
	sprintf(threadDesc, "~%d\0", index + 1);		// For minimal stdout
	
	srand((unsigned)time(0) + ((index + 1) * 1000)); // seed random number generator
	mySleep = randy(250, 50);

	logger->Log(LOG_INFO, 0, methodDesc, (char*)"Random Sleep:[%dms]", mySleep);

	for (int i = 0; i < loopCount && !err; i++)
	{
		std::cout << threadDesc;
		logger->Log(LOG_INFO, 0, methodDesc, (char*)"Started Iteration %d", i+1);

		Sleep(mySleep);

		std::cout << "p";
		if (!(err = ControllerPing(controllerId, &errId, &errMsgLen)))
		{
			capacity = 128;
			char ws[128];

			logger->Log(LOG_INFO, 0, methodDesc, (char*)"Controller Pung");

			Sleep(mySleep);

			std::cout << "w";
			if (!(err = ControllerGetWorkspace(controllerId, ws, &capacity, &errId, &errMsgLen)))
			{
				capacity = 1024;
				char projects[1024];
				char projectName[24];

				BOOL createProject = FALSE;
				
				logger->Log(LOG_INFO, 0, methodDesc, (char*)"Controller Workspace:[%s]", ws);

				sprintf_s(projectName, "Project_%d_%d\0", index, i + 1);

				Sleep(mySleep);

				std::cout << "g";
				if (!(err = ControllerGetProjectFolders(controllerId, (char*)"", projects, &capacity, &errId, &errMsgLen)))
				{
					logger->Log(LOG_INFO, 0, methodDesc, (char*)"Controller Projects:[%s]", projects);

					createProject = strstr(projects, projectName) == NULL;

					std::cout << "p";
					if (!createProject || !(err = ControllerCreateProject(controllerId, projectName, &errId, &errMsgLen)))
					{
						int taskId = 0;

						logger->Log(LOG_INFO, 0, methodDesc, (char*)"%s Project:[%s]", createProject?"Created":"Using", projectName);

						std::cout << "t";
						if (!(err = ControllerTaskCreateEmpty(controllerId, &taskId, (char*)"com.scapatech.microsoft.CommandLine", &errId, &errMsgLen)))
						{
							unsigned int behaviourSize = 1024;
							char behaviour[1024];

							logger->Log(LOG_INFO, 0, methodDesc, (char*)"Created new Task - TaskId:[%d]", taskId);

							Sleep(mySleep);

							std::cout << "b";
							if (!(err = ControllerTaskGetBehaviour(taskId, behaviour, &behaviourSize, &errId, &errMsgLen)))
							{
								capacity = 1024;
								char scenarios[1024];

								logger->Log(LOG_INFO, 0, methodDesc, (char*)"Got Task Behaviour (size %d) - %s", behaviourSize, behaviour);

								std::cout << "g";
								if (!(err = ProjectGetScenarios(controllerId, projectName, scenarios, &capacity, &errId, &errMsgLen)))
								{
									capacity = 32;
									char scenarioId[32];

									//BOOL createScenario = strstr(projects, projectName) == NULL;

									logger->Log(LOG_INFO, 0, methodDesc, (char*)"Project '%s' - Scenarios:[%s]", projectName, scenarios);

									std::cout << "c";
									if (!(err = ProjectCreateScenario(controllerId, projectName, (char*)"Wibble", behaviour, scenarioId, &capacity, &errId, &errMsgLen)))
									{
										capacity = 32;
										char testId[32];

										logger->Log(LOG_INFO, 0, methodDesc, (char*)"Created new Scenario 'Wibble' - ScenarioId:[%s]", scenarioId);

										Sleep(mySleep);

										std::cout << "t";
										if (!(err = ProjectCreateTest(controllerId, projectName, (char*)"Wobble", testId, &capacity, &errId, &errMsgLen)))
										{
											capacity = 32;
											char componentMappingId[32];

											logger->Log(LOG_INFO, 0, methodDesc, (char*)"Created new Test 'Wobble' - TestId:[%s]", testId);

											Sleep(mySleep);

											std::cout << "m";
											if (!(err = ProjectMapTestComponent(controllerId, projectName, testId, scenarioId, componentMappingId, &capacity, &errId, &errMsgLen)))
											{
												capacity = 32;
												char snapshotId[32];

												logger->Log(LOG_INFO, 0, methodDesc, (char*)"Mapped Scenario 'Wibble' to Test 'Wobble' - MappingId:[%s]", componentMappingId);

												std::cout << "s";
												if (!(err = ProjectTakeTestSnapshot(controllerId, projectName, testId, snapshotId, &capacity, &errId, &errMsgLen)))
												{
													capacity = 32;
													char runGuid[32];

													logger->Log(LOG_INFO, 0, methodDesc, (char*)"Created new Snapshot - SnapshotId:[%s]", snapshotId);

													Sleep(mySleep);

													std::cout << "r";
													if (!(err = ProjectRunSnapshot(controllerId, projectName, snapshotId, runGuid, &capacity, &errId, &errMsgLen)))
													{
														int testControllerPort = 0;
														int queryId = 0;
														char sql[128];

														logger->Log(LOG_INFO, 0, methodDesc, (char*)"Launched Snapshot - RunGuid:[%s]", runGuid);

														sprintf(sql, "SELECT TestControllerPort FROM Runs WHERE RunGuid=%s\0", runGuid);
														
														std::cout << "p";
														if (!(err = ControllerSnapshotQueryCreate(controllerId, &queryId, projectName, snapshotId, sql, &errId, &errMsgLen)))
														{
															logger->Log(LOG_INFO, 0, methodDesc, (char*)"Created ControllerSnapshotQuery - QueryId:[%d]", queryId);
															
															//std::cout << "c";
															if (!(err = ControllerSnapshotQueryGetCellAsInt(queryId, 0, 0, &testControllerPort, &errId, &errMsgLen)))
															{
																logger->Log(LOG_INFO, 0, methodDesc, (char*)"TestControllerPort:[%d]", testControllerPort);

																if (testControllerPort > 0)
																{
																	int testControllerId = 0;
																	
																	std::cout << "c";
																	if (!(terr = TestControllerConnect(controllerId, testControllerPort, &testControllerId, &terrId, &terrMsgLen)))
																	{
																		logger->Log(LOG_INFO, 0, methodDesc, (char*)"Connected to TestController on Port:[%d] - TestControllerId:[%d]", testControllerPort, testControllerId);
																		
																		std::cout << "i";
																		if (!(err = TestControllerWaitForInitialisation(testControllerId, &errId, &errMsgLen)))
																		{
																			int stopTimeQueryId = 0;
																			int stopTime = 0;
																			logger->Log(LOG_INFO, 0, methodDesc, (char*)"TestController %d is initialised. Waiting for test to stop...", testControllerId);
																			
																			sprintf(sql, "SELECT StopTime FROM Runs WHERE RunGuid=%s\0", runGuid);
																			
																			while (!stopTime && !err)
																			{
																				std::cout << "m";
																				if (!(err = ControllerSnapshotQueryCreate(controllerId, &stopTimeQueryId, projectName, snapshotId, sql, &errId, &errMsgLen)))
																				{
																					logger->Log(LOG_INFO, 0, methodDesc, (char*)"Created ControllerSnapshotQuery - QueryId:[%d]", stopTimeQueryId);
																					
																					//std::cout << "c";
																					if (!(err = ControllerSnapshotQueryGetCellAsIntWithDefault(stopTimeQueryId, 0, 0, 0, &stopTime, &errId, &errMsgLen)))
																					{
																						logger->Log(LOG_INFO, 0, methodDesc, (char*)"Test StopTime:[%d]", stopTime);
																					}
																					
																					//std::cout << "d";
																					if (!(terr = ControllerSnapshotQueryDestroy(stopTimeQueryId, &terrId, &terrMsgLen)))
																						logger->Log(LOG_INFO, 0, methodDesc, (char*)"Destroyed ControllerSnapshotQuery - QueryId:[%d]", stopTimeQueryId);
																					else
																						logError(methodDesc, terr, terrId, terrMsgLen);
																				}

																				Sleep(mySleep);
																				
																				/*
																				std::cout << ".";
																				if (!(err = TestControllerQueryCreate(controllerId, &stopTimeQueryId, sql, &errId, &errMsgLen)))
																				{
																					logger->Log(LOG_INFO, 0, methodDesc, (char*)"Created TestControllerQuery - QueryId:[%d]", stopTimeQueryId);
																					
																					std::cout << ".";
																					if (!(err = TestControllerQueryGetCellAsIntWithDefault(stopTimeQueryId, 0, 0, &stopTime, 0, &errId, &errMsgLen)))
																					{
																						logger->Log(LOG_INFO, 0, methodDesc, (char*)"Test StopTime:[%d]", stopTime);
																					}
																					
																					std::cout << ".";
																					if (!(terr = TestControllerQueryDestroy(stopTimeQueryId, &terrId, &terrMsgLen)))
																						logger->Log(LOG_INFO, 0, methodDesc, (char*)"Destroyed TestControllerQuery - QueryId:[%d]", stopTimeQueryId);
																					else
																						logError(methodDesc, terr, terrId, terrMsgLen);
																					
																					Sleep(mySleep);
																				}
																				*/
																			}

																			if (stopTime)
																			{
																				logger->Log(LOG_INFO, 0, methodDesc, (char*)"TestController %d is stopped. Waiting for test to finalise...", testControllerId);
																				
																				std::cout << "f";
																				if (!(err = TestControllerWaitForFinalisation(testControllerId, &errId, &errMsgLen)))
																				{
																					logger->Log(LOG_INFO, 0, methodDesc, (char*)"TestController %d is finalised.", testControllerId);
																				}
																			}
																		}
																		
																		Sleep(mySleep);
																		
																		std::cout << "d";
																		if (!(terr = TestControllerDisconnect(testControllerId, &terrId, &terrMsgLen)))
																			logger->Log(LOG_INFO, 0, methodDesc, (char*)"Disconnected from TestController on Port:[%d] - TestControllerId:[%d]", testControllerPort, testControllerId);
																		else
																			logError(methodDesc, terr, terrId, terrMsgLen);
																	}
																	else
																	{
																		logError(methodDesc, terr, terrId, terrMsgLen);
																		
																		Sleep(2000);
																	}
																}
															}

															std::cout << "d";
															if (!(terr = ControllerSnapshotQueryDestroy(queryId, &terrId, &terrMsgLen)))
																logger->Log(LOG_INFO, 0, methodDesc, (char*)"Destroyed ControllerSnapshotQuery - QueryId:[%d]", queryId);
															else
																logError(methodDesc, terr, terrId, terrMsgLen);
														}

														Sleep(2000); // Not sure this is necessary; giving the test run connection time to close before deleting the test.
													}
												}
											}
											
											std::cout << "d";
											if (!(terr = ProjectDeleteTest(controllerId, projectName, testId, &terrId, &terrMsgLen)))
												logger->Log(LOG_INFO, 0, methodDesc, (char*)"Deleted Test 'Wobble' - TestId:[%s]", testId);
											else
												logError(methodDesc, terr, terrId, terrMsgLen);
										}

										std::cout << "d";
										if (!(terr = ProjectDeleteComponent(controllerId, projectName, scenarioId, &terrId, &terrMsgLen)))
											logger->Log(LOG_INFO, 0, methodDesc, (char*)"Deleted Scenario 'Wibble' - ScenarioId:[%s]", scenarioId);
										else
											logError(methodDesc, terr, terrId, terrMsgLen);
									}
								}
							}

							std::cout << "d";
							if (!(terr = ControllerTaskDestroy(taskId, &terrId, &terrMsgLen)))
								logger->Log(LOG_INFO, 0, methodDesc, (char*)"Destroyed Task - TaskId:[%d]", taskId);
							else
								logError(methodDesc, terr, terrId, terrMsgLen);
						}

						/*
						int queryId = 0;
						std::cout << ".";
						if (!(err = ControllerSnapshotPeriodicTimingsReportCreate(
							controllerId, &queryId,
							(char*)"jinksy", (char*)"SNP1556007270023", (char*)"1560876586032",
							(char*)"Avg(response_time)", (char*)"", (char*)"", (char*)"",
							5000, 10, 0L,
							(char*)"", (char*)"", 1, 0,
							&errId, &errMsgLen)))
						{
							Sleep(randy(250, 50));

							std::cout << ".";
							if (!(err = ControllerSnapshotQueryDestroy(queryId, &errId, &errMsgLen)))
							{
							}
						}
						*/

						/*
						unsigned int capacity = 24;
						char runGuid[24];

						Sleep(randy(250, 50));

						if (!(err = ProjectRunSnapshot(controllerId, (char*)"jinksy", (char*)"SNP1560171992154", runGuid, &capacity, &errId, &errMsgLen)))
						{
							int queryId = 0;

							Sleep(randy(250, 50));
						}
						*/

						Sleep(mySleep);

						std::cout << "d";
						//if (createProject)
						{
							if (!(terr = ControllerDeleteProject(controllerId, projectName, &terrId, &terrMsgLen)))
								logger->Log(LOG_INFO, 0, methodDesc, (char*)"Deleted Project '%s'", projectName);
							else
								logError(methodDesc, terr, terrId, terrMsgLen);
						}
					}
				}
			}
		}

		logger->Log(LOG_INFO, 0, methodDesc, (char*)"Finished Iteration %d", i + 1);
	}

	logError(methodDesc, err, errId, errMsgLen);

	std::cout << threadDesc << "|";

	return rtn;
}

void logError(char* methodDesc, int err, int errId, int errMsgLen)
{
	if (err)
	{
		unsigned int capacity = 32;
		char* errTypeName = (char*)malloc(sizeof(char) * capacity);
		char* msg = (char*)malloc(sizeof(char) * ++errMsgLen);

		GetErrTypeName(err, errTypeName, &capacity);

		if (errId && errMsgLen)
			GetErrorMessage(errId, msg, (unsigned int*)&errMsgLen);
		else
			sprintf(msg, "No error message available\0");

		std::cout << "E";
		logger->Log(LOG_ERROR, 0, methodDesc, (char*)"Scapa API call failed - ErrorType:[%s], ErrorMsg:[%s]", errTypeName, msg);

		free(errTypeName);
		free(msg);
	}
}

int randy(int span, int min)
{
	int randy = 0;

	EnterCriticalSection(&randomizerCS);	//rand() is not thread-safe.

	randy = rand() % span + min;

	LeaveCriticalSection(&randomizerCS);

	return randy;
}

void createUseage(char ** useage)
{
	*useage = (char*)realloc(*useage, sizeof(char) * 2048);

	sprintf(*useage, "%s will connect to a Scapa Controller service and perform a series of tests against it.\0", NAME);
	sprintf(*useage, "%s\n\nCommand line arguments:\0", *useage);

	//sprintf(*useage, "%s\n\nRequired:\0", *useage);
	//sprintf(*useage, "%s\n\n    -project XXX\t\tThe name of the Project containing the Test to execute.\0", *useage);
	//sprintf(*useage, "%s\n\n    -test XXX\t\tThe id of the Test to execute.\0", *useage);

	sprintf(*useage, "%s\n\nOptional:\0", *useage);
	sprintf(*useage, "%s\n\n    -controller XXX:N\t\tThe target Scapa Controller specified in format 'hostname:port' (port optional). Default is localhost:%d.\0", *useage, 10232);
	sprintf(*useage, "%s\n\n	-name XXX\t\tA unique name for the overall test, used as a prefix when naming any test artefacts created in the controller's workspace. Default is %s\0", *useage, NAME);
	sprintf(*useage, "%s\n\n	-threads N\t\tThe number of concurrent threads performing the tests\0", *useage);
	sprintf(*useage, "%s\n\n	-iterations N\t\tThe number of times each thread will perform the tests\0", *useage);
	sprintf(*useage, "%s\n\n    -loglevel N\t\tControls log level for the %s Application (0=error, 1=warning, 2=info, 3=verbose, 4=debug). Default is 1.\0", *useage, NAME);
	sprintf(*useage, "%s\n\n    -scapaApiLoglevel N\tControls log level for the loaded Scapa API Library (0=error, 1=warning, 2=info, 3=verbose, 4=debug). Default is 1.\0", *useage);
	sprintf(*useage, "%s\n\n    -controllerLoglevel N\tControls log level for the target Scapa Controller Service (0=error, 1=warning, 2=info, 3=verbose, 4=debug). Default is 1.\0", *useage);
	sprintf(*useage, "%s\n\n    -?\t\t\tShow this help.\0", *useage);

	sprintf(*useage, "%s\n\nArguments can be in any order.\0", *useage);
	sprintf(*useage, "%s\nArgument names are not case-sensitive.\0", *useage);
	sprintf(*useage, "%s\nArgument values containing spaces must be enclosed in quotes.\0", *useage);

	sprintf(*useage, "%s\n\nExamples:\0", *useage);
	sprintf(*useage, "%s\n\n%s.exe -name \"My Test 1\" -threads 10 -iterations 13 -scapaApiLogLevel 3\0", *useage, NAME);
}
