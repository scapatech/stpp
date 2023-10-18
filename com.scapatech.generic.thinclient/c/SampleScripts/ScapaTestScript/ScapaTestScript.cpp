#include "stdafx.h"
#include "logger.hpp"

typedef int (*funcPtrCharPtr)(char*);

#define MAX_RANDOM_SLEEP (1)
#define MAX_FAILY	(10)
#define MAX_CONCURRENCY	(255)

#define STUFF_COUNT		(10)
#define	PRE_START		(0)
#define	PRE_FINISH		(1)
#define	POST_FINISH		(2)
#define	PRE_BEGINLOOP	(3)
#define	POST_BEGINLOOP	(4)
#define	PRE_ENDLOOP		(5)
#define	POST_ENDLOOP	(6)
#define	ITER_START		(7)
#define	ITER_MIDDLE		(8)
#define	ITER_END		(9)

static char *stuffs[STUFF_COUNT][2] =
{
	{"Pre-ScapaStart",			"100"},
	{"Pre-ScapaFinish",			"120"},
	{"Post-ScapaFinish",		"130"},
	{"Pre-ScapaAutoBeginLoop",	"200"},
	{"Post-ScapaAutoBeginLoop",	"210"},
	{"Pre-ScapaAutoEndLoop",	"220"},
	{"Post-ScapaAutoEndLoop",	"230"},
	{"Iteration-Start",			"300"},
	{"Iteration-Middle",		"310"},
	{"Iteration-End",			"320"}
};

static int failSpans[11] = {100000, 500, 250, 125, 90, 70, 55, 40, 30, 25, 20}; 

const char g_szClassName[] = "ScapaTestScriptWindowClass";

HWND window;
HMODULE bbexternal = NULL;
HMODULE installer_utils = NULL;

HDC desktop;

funcPtrCharPtr SetReadWriteExecutePermissionsForAllUsers;	// Function in installer_utils

static DWORD WINAPI IterationProc(LPVOID lpParameter);

LRESULT CALLBACK WndProc(HWND hwnd, UINT msg, WPARAM wParam, LPARAM lParam);

static DWORD WINAPI WindowHandlerThreadProc(LPVOID lpParameter);

CRITICAL_SECTION randomizerCS;
int speed = 1;

static Logger *logger;
static LoggerUser *logData;

static int LOG_LEVEL = LOG_ERROR;

char* title = NULL;

BOOL doTimers = FALSE;
BOOL failable = TRUE;

BOOL loopy = TRUE;

BOOL misbehave = FALSE;

int faily = 5;

int concurrency = 1;

BOOL scapaFunctions = TRUE;

int scapaLogLevel = LOG_ERROR;

BOOL interactive = FALSE;

BOOL confirmStuff = FALSE;

BOOL doStuff = TRUE;

int startupTime = 0;
int initialisationTime = 0;
int executionTime = 0;
int finalisationTime = 0;

LONGLONG ts;

void message(char *msg, int logLevel);
int randy(int span, int min);
void rSleep(BOOL scapa);
int stuff(int stuff, BOOL scapa, char* threadDesc);
int fail(BOOL scapa, char* name);
int getStuffIndex(int state);
void createWindow(HINSTANCE hInstance, int nCmdShow, char* title);
LRESULT CALLBACK WndProc(HWND hwnd, UINT msg, WPARAM wParam, LPARAM lParam);
BOOL loadInstallerUtils();
void run();
int iteration();
void timers();
LONGLONG Now();

int APIENTRY WinMain(HINSTANCE hInstance, HINSTANCE hPrevInstance, LPSTR lpCmdLine, int nCmdShow)
{
	char methodDesc[] = "ScapaTestScript.WinMain";
	int i = 0;

	ts = Now();

	logData = new LoggerUser;

	logger = new Logger();
	logger->initialise(methodDesc, logData, "ScapaTestScript", "SCAPATESTSCRIPT_LOGLEVEL", LOG_ERROR);

	for (i=1; i<__argc; i++)
	{
		if (__argv[i] != NULL)
		{
			int scant = 0;

			char *p = __argv[i];

			char argName[32];
			char argValue[256];

			memset(argName, 0, 32);
			memset(argValue, 0, 256);

			if (p[0] == '/' || p[0] == '-')
			{
				char *sep = NULL;
				
				p += sizeof(char);

				if ((sep = strstr(p, ":")))
				{
					memcpy(argName, p, sep-p);
					sprintf((char*)argValue, sep+1);
				}

				if (_stricmp(argName, "title") == 0)
				{
					title = (char*)realloc(title, sizeof(char) * (strlen(argValue) + 1));
					sprintf(title, "%s\0", argValue);
				}
				else if (_stricmp(argName, "loop") == 0 || _stricmp(argName, "loopy") == 0)
				{
					loopy = _stricmp(argValue, "true") == 0 || _stricmp(argValue, "t") == 0 || _stricmp(argValue, "yes") == 0 || _stricmp(argValue, "y") == 0 || atoi(argValue);
				}
				else if (_stricmp(argName, "logging") == 0 || _stricmp(argName, "log") == 0)
				{
					LOG_LEVEL = atoi(argValue);
					logData->logLevel = LOG_LEVEL;
				}
				else if (_stricmp(argName, "interactive") == 0)
				{
					//logger->SetInteractive(stricmp(argValue, "true") == 0 || stricmp(argValue, "t") == 0 || stricmp(argValue, "yes") == 0 || stricmp(argValue, "y") == 0 || atoi(argValue));
					interactive = _stricmp(argValue, "true") == 0 || _stricmp(argValue, "t") == 0 || _stricmp(argValue, "yes") == 0 || _stricmp(argValue, "y") == 0 || atoi(argValue);
				}
				else if (_stricmp(argName, "scapafunc") == 0 || _stricmp(argName, "scapafunctions") == 0 || _stricmp(argName, "sf") == 0)
				{
					scapaFunctions = _stricmp(argValue, "true") == 0 || _stricmp(argValue, "t") == 0 || _stricmp(argValue, "yes") == 0 || _stricmp(argValue, "y") == 0 || atoi(argValue);
				}
				else if (_stricmp(argName, "scapa_logging") == 0 || _stricmp(argName, "scapa_log") == 0)
				{
					scapaLogLevel = atoi(argValue);
				}
				else if (_stricmp(argName, "fail") == 0 || _stricmp(argName, "faily") == 0 || _stricmp(argName, "failyness") == 0)
				{
					faily = atoi(argValue);

					if (faily > MAX_FAILY)
						faily = MAX_FAILY;
				}
				else if (_stricmp(argName, "threads") == 0 || _stricmp(argName, "concurrency") == 0)
				{
					concurrency = atoi(argValue);

					if (concurrency > MAX_CONCURRENCY)
						concurrency = MAX_CONCURRENCY;
				}
				else if (_stricmp(argName, "misbehave") == 0)
				{
					misbehave = _stricmp(argValue, "true") == 0 || _stricmp(argValue, "t") == 0 || _stricmp(argValue, "yes") == 0 || _stricmp(argValue, "y") == 0 || atoi(argValue);
				}
				else
				{
					logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Unrecognised Command Line Arg:[%s]", argName);
				}
			}
		}
	}

	//logData->logLevel = LOG_INFO;

	if (title == NULL || strlen(title) == 0)
	{
		title = (char*)realloc(title, sizeof(char) * (strlen("Untitled") + 1));
		sprintf(title, "Untitled\0");
	}

	logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "title:[%s], loopy:[%s], log:[%d], scapa_log:[%d], failyness:[%d], misbehave:[%s], concurrency:[%d], scapafunctions:[%s], interactive:[%s]", title, loopy?"true":"false", LOG_LEVEL, scapaLogLevel, faily, misbehave?"true":"false", concurrency, scapaFunctions?"true":"false", interactive?"true":"false");

	//if (!scapaFunctions || loadBBExternal())
	{
		//HWND desktopWindow = GetDesktopWindow();

		//desktop = GetDC(desktopWindow);

		if (interactive)
			createWindow(hInstance, nCmdShow, title);

		InitializeCriticalSection(&randomizerCS);

		srand((unsigned)time(0) - GetCurrentProcessId()); // seed random number generator
		speed = 1;

		run();

		DeleteCriticalSection(&randomizerCS);

		if (interactive && window)
			DestroyWindow(window);

		FreeLibrary(bbexternal);
	}

	free(title);
	logger->finalise(logData);

	delete logData;
	delete(logger);

	return 0;
}

void run_minimal()
{
	if (scapaFunctions)
	{
		//MessageBox(NULL, "Script Initialisation", "ScapaTestScript", MB_OK);

		ScapaStart();

		ScapaLogging(scapaLogLevel);

		while (ScapaAutoBeginLoop())
		{
			//MessageBox(NULL, "Script MainLoop", "ScapaTestScript", MB_OK);
			ScapaTimer("Picard", "start");
			ScapaSleep(100);
			ScapaTimer("Riker", "start");
			ScapaSleep(125);
			ScapaTimer("Data", "start");
			ScapaSleep(85);
			ScapaTimer("Picard", "finish");
			ScapaSleep(55);
			ScapaTimer("Data", "finish");
			ScapaSleep(125);
			ScapaTimer("Riker", "finish");

			ScapaAutoEndLoop(0);
		}

		//MessageBox(NULL, "Script Finalisation", "ScapaTestScript", MB_OK);

		ScapaFinish(0);
	}
	//else
	//	MessageBox(NULL, "Running...", "ScapaTestScript", MB_OK);
}

void run()
{
	int rtn = 0;
	char methodDesc [] = "ScapaTestScript.run()";

	if (scapaFunctions)
	{
		ScapaLogging(scapaLogLevel);
		ScapaSetTimeout(30000);
		ScapaSetAutoTerminate(TRUE);
	}

	speed = randy(10, 1);

	if ((randy(3,0) != 1) || (rtn = stuff(PRE_START, FALSE, NULL)) == 0)
	{
		if (scapaFunctions)
		{
			int state = 0;
			BOOL enterLoop = loopy;
			int scriptTimerTime = 0;

			scriptTimerTime = (int)(Now() - ts);

			ScapaStart();

			ts = Now();

			ScapaSetTimer("Script Startup", scriptTimerTime, 0);

			state = ScapaGetState();

			if (state != 0)
			{
				char stateMsg[256];

				if (state == 1)
					sprintf(stateMsg, "Previous Script Iteration Failed. Start State:[%d] (Script failed while test-user was idle)\0", state);
				else
				{
					int stuffIndex = getStuffIndex(state);

					if (stuffIndex < STUFF_COUNT)
						sprintf(stateMsg, "Previous Script Iteration Failed. Start State:[%d] (Script failed while performing %s)\0", state, stuffs[stuffIndex][0]);
					else
						sprintf(stateMsg, "Previous Script Iteration Failed. Start State:[%d] (Unrecognised state value)\0", state);
				}
			
				ScapaMsgStatus(stateMsg, 2);
				logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, stateMsg);
			}

			if (faily > 0 && misbehave)
			{
				int failSpan = failSpans[faily];

				if (randy(failSpan, 0) == 13)
					enterLoop = !enterLoop;
			}

			if (enterLoop)
			{
				if ((randy(3,0) != 1) || (rtn = stuff(PRE_BEGINLOOP, FALSE, NULL)) == 0)
				{
					ScapaSetTimer("Script Initialisation", (int)(Now() - ts), 0);

					while (ScapaAutoBeginLoop())
					{
						int tmp = 0;

						ts = Now();

						if ((randy(3,0) != 1) || (rtn = stuff(POST_BEGINLOOP, TRUE, NULL)) == 0)
							rtn = iteration();

						if ((randy(3,0) != 1) || (tmp = stuff(PRE_ENDLOOP, TRUE, NULL)) != 0 && rtn == 0)
							rtn = tmp;

						ScapaSetTimer("Script Execution", (int)(Now() - ts), 0);

						ScapaAutoEndLoop(rtn);

						stuff(POST_ENDLOOP, randy(20,0) == 13, NULL);
					}

					ts = Now();

					if ((randy(3,0) != 1))
						rtn = stuff(PRE_FINISH, !loopy, NULL);

					ScapaSetTimer("Script Finalisation", (int)(Now() - ts), 0);
				}
			}
			else
			{
				rtn = iteration();

				if ((randy(3,0) != 1))
					rtn = stuff(PRE_FINISH, !loopy, NULL);

				ScapaSetTimer("Script Execution", (int)(Now() - ts), 0);
			}

			ScapaFinish(rtn);
		}

		if ((randy(3,0) != 1))
			stuff(POST_FINISH, FALSE, NULL);
	}
}

int iteration()
{
	int threadIndex = 0;
	int rtn = 0;

	if (concurrency < 2)
	{
		rtn = IterationProc(&threadIndex);
	}
	else
	{
		HANDLE threads[MAX_CONCURRENCY];
		DWORD threadId = 0;

		// Start all the threads
		for (threadIndex=0; threadIndex<concurrency; threadIndex++)
		{
			threads[threadIndex] = CreateThread(NULL, 0, &IterationProc, &threadIndex, 0, &threadId);
			Sleep(500);
		}

		// Wait for all threads to return
		for (threadIndex=0; threadIndex<concurrency; threadIndex++)
		{
			int tmp = 0;

			if ((tmp = WaitForSingleObject(threads[threadIndex], INFINITE)) != 0 && rtn == 0)
				rtn = tmp;
		}
	}

	return rtn;
}

DWORD WINAPI IterationProc(LPVOID lpParameter)
{
	char methodDesc[] = "IterationProc";

	int index = *((int*)lpParameter);
	int rtn = 0;
	char *threadDesc = NULL;
	char *iterationStartMsg = NULL;

	char iterationName[32];

	if (concurrency > 1)
	{
		threadDesc = (char*)malloc(sizeof(char) * 16);
		sprintf(threadDesc, "Thread %d\0", index + 1);
		sprintf(iterationName, "%s - Iteration\0", threadDesc);
	}
	else
		sprintf(iterationName, "Iteration\0");

	ScapaTimer(iterationName, "start");

	iterationStartMsg = (char*)malloc(sizeof(char) * (((title && strlen(title))?strlen(title):8) + 64));
	sprintf(iterationStartMsg, "ScapaTestScript <%s> - Iteration Started - Speed:[%d]\0", (title && strlen(title))?title:"untitled", speed);
	
	ScapaMsg2Status(iterationStartMsg, 4);

	if (ScapaStillRunning())
	{
		if ((randy(3,0) == 1) || (rtn = stuff(ITER_START, TRUE, threadDesc)) == 0)
		{
			char buffy[128];
			int clientPID = ScapaGetClientPID();

			memset(buffy, 0, 128);
			sprintf(buffy, "Client PID = %d\0", clientPID);
			ScapaMsg(buffy);

			ScapaTimerClient("Glenda", "start");

			ScapaRendezvous(23, 400);

			if (ScapaStillRunning())
			{
				if ((randy(3,0) == 1) || (rtn = stuff(ITER_MIDDLE, TRUE, threadDesc)) == 0)
				{
					if (ScapaStillRunning())
					{
						char defaultThing[] = "Thing Generalisation Failed!";
						char defaultCharac[] = "Characteristic Generalisation Failed!";
						char defaultColour[] = "Colour Generalisation Failed!";

						char *thing = (char*)malloc(sizeof(char) * (strlen(defaultThing) + 1));
						char *charac = (char*)malloc(sizeof(char) * (strlen(defaultCharac) + 1));
						char *colour = (char*)malloc(sizeof(char) * (strlen(defaultColour) + 1));
						
						char glsTimerName[] = "Generalisation";
						char *glsMsg = (char*)malloc(sizeof(char) * (strlen(defaultColour) + strlen(defaultThing) + strlen(defaultCharac) + 8));

						ScapaTimerClient("Glenda", "pause");

						sprintf(thing, "%s\0", defaultThing);
						sprintf(charac, "%s\0", defaultCharac);
						sprintf(colour, "%s\0", defaultColour);

						ScapaTimer(glsTimerName, "Start");
						ScapaGetLocalString(defaultThing, "Thing", "Thing", thing, strlen(thing));
						ScapaGetLocalString(defaultCharac, "Charac", "Charac", charac, strlen(charac));
						ScapaGetLocalString(defaultColour, "Colours", "Choice", colour, strlen(colour));
						ScapaTimer(glsTimerName, "Finish");

						sprintf(glsMsg, "%s %s %s\0", charac, colour, thing);
						ScapaMsg(glsMsg);

						free(thing);
						free(charac);
						free(colour);
						free(glsMsg);

						ScapaSleep(1000);

						ScapaTimerClient("Glenda", "resume");

						if ((rtn = fail(TRUE, iterationName)) != 13)
						{
							if (doTimers)
								timers();

							if (ScapaStillRunning())
							{
								memset(buffy, 0, 128);

								switch (randy(23, 0))
								{
									case 0:
										sprintf(buffy, "calc.exe\0");
										break;
									case 1:
										sprintf(buffy, "notepad.exe\0");
										break;
									case 2:
										sprintf(buffy, "netstat.exe\0");
										break;
									case 3:
										sprintf(buffy, "ipconfig.exe\0");
										break;
									case 4:
									case 5:
									case 6:
									case 7:
									{
										char hostname[128];
										memset(hostname, ' ', 127);
										memset(hostname + (sizeof(char) * 127), 0, 1);
										ScapaGetClientHostName(hostname);
										sprintf(buffy, "ping %s\0", hostname);
									}
								}

								if (strlen(buffy))							
									ScapaRunClientCommand(buffy, TRUE, 5000);

								ScapaTimerClient("Glenda", "finish");

								if (ScapaStillRunning() && (randy(3,0) != 1))
									rtn = stuff(ITER_END, TRUE, threadDesc);
							}
						}
					}
				}
			}
		}
	}

	//ScapaSetVerdict("wibble", "wobble", "screendump");

	ScapaTimer(iterationName, rtn == 0 ? "Finish": "Abort");

	free(threadDesc);
	free(iterationStartMsg);

	return rtn;
}

int stuff(int stuff, BOOL scapa, char* threadDesc)
{
	int result = 0;

	if (doStuff)
	{
		char *stuffName = stuffs[stuff][0];
		int stuffState = atoi(stuffs[stuff][1]);
		char *name = NULL;

		if (threadDesc)
		{
			name = (char*)malloc(sizeof(char) * (strlen(threadDesc) + strlen(stuffName) + 4));
			sprintf(name, "%s - %s\0", threadDesc, stuffName);
		}
		else
		{
			name = (char*)malloc(sizeof(char) * (strlen(stuffName) + 1));
			sprintf(name, "%s\0", stuffName);
		}

		if (confirmStuff)
			MessageBox(NULL, name, title, MB_OK);

		//ScapaMsgStatus(name, 2);

		if (scapa)
		{
			ScapaTimer(name, "Start");
		}

		logger->Log(NULL, LOG_VERBOSE, 0, name, logData, "Started");

		if (scapa && ScapaStillRunning())
		{
			char buffy[128];

			ScapaSetState(stuffState);

			ScapaSetNamedStateInt(name, strlen(name));

			ScapaSetNamedStateStr(name, name);

			ScapaGetNamedStateInt(name);

			ScapaGetNamedStateStr(name, buffy, 128);
		}


		rSleep(scapa);

		if (scapa && ScapaStillRunning())
		{
			char timerAction[10];

			ScapaSetTimerDS("Debbie", randy(5000, 500), 500, "stppdb");

			ScapaRendezvous(17, speed * randy(50, 0));

			ScapaSetTimer("Glenda", randy(3000, 1000), randy(1000, 0));

			ScapaTimerClient("Roger", "start");

			ScapaTimer("Colin", "start");

			for (int i=0; i<randy(6,0) && ScapaStillRunning(); i++)
			{
				switch (randy(6, 0))
				{
					case 0:
						sprintf(timerAction, "start\0");
						break;
					case 1:
						sprintf(timerAction, "finish\0");
						break;
					case 2:
						sprintf(timerAction, "pause\0");
						break;
					case 3:
						sprintf(timerAction, "resume\0");
						break;
					case 4:
						sprintf(timerAction, "abort\0");
						break;
					default:
						sprintf(timerAction, "start\0");
				}

				ScapaTimer("Mr Confused", timerAction);
				
				ScapaTimerClient("Boris", timerAction);
				
				rSleep(scapa);
			}

			ScapaTimerClient("Roger", "finish");

			ScapaTimer("Colin", "finish");
		}

		rSleep(FALSE);

		result = fail(scapa, name);

		rSleep(scapa);

		if (scapa)
		{
			ScapaTimer(name, result==0?"Finish":"Abort");
		}

		rSleep(FALSE);

		if (result == 0)
		{
			if (scapa)
			{
				//char* msg = (char*)malloc(sizeof(char) * (strlen(name) + 32));
				//sprintf(msg, "%s - Set State:%d\0", name, 0);
				ScapaSetState(0);
				//ScapaMsg(msg);
				//free(msg);
			}

			logger->Log(NULL, LOG_VERBOSE, 0, name, logData, "Completed Successfully!");
		}
		else
			logger->Log(NULL, LOG_WARNING, 0, name, logData, "Failed!");

		free(name);
	}

	return result;
}

int fail(BOOL scapa, char* name)
{
	int result = 0;

	if (faily > 0 && (!scapa || ScapaStillRunning()))
	{
		int failSpan = failSpans[faily];

		if (randy(failSpan, 0) == 13)
		{
			int i=1;
			BOOL noisyLoop = FALSE;	// A noisy infinite loop just means it calls Scapa functions (so Script Idle timeout will likely not catch it)

			logger->Log(NULL, LOG_WARNING, 0, name, logData, "Entering Infinite Loop...");

			if (scapa)
			{
				char* msg = (char*)malloc(sizeof(char) * (strlen(name) + 32));
				sprintf(msg, "%s - Entering Infinite Loop...\0", name);
				ScapaMsgStatus(msg, 2);
				free(msg);
			}

			if (randy(failSpan, 0) == 13)
				noisyLoop = scapa;

			while (TRUE)
			{
				if (noisyLoop)
				{
					char* msg = (char*)malloc(sizeof(char) * (strlen(name) + 64));
					sprintf(msg, "%s - Infinite Noisy Loop - Iteration %d\0", name, i++);
					ScapaMsg(msg);
					free(msg);
				}

				rSleep(noisyLoop);
			}
		}
		else
		{
			if (randy(failSpan, 0) == 13)
			{
				char st[] = "Self Terminating...";

				logger->Log(NULL, LOG_WARNING, 0, name, logData, st);

				if (scapa)
				{
					char* msg = (char*)malloc(sizeof(char) * (strlen(name) + strlen(st) + 8));
					sprintf(msg, "%s - %s\0", name, st);
					ScapaMsgStatus(msg, 2);
					free(msg);
				}

				exit(1);
			}
			else
			{
				if (randy(failSpan, 0) == 13)
				{
					char sff[] = "Simulated Function Fail!";

					result = 13;

					logger->Log(NULL, LOG_WARNING, 0, name, logData, sff);
					
					if (scapa)
					{
						char* msg = (char*)malloc(sizeof(char) * (strlen(name) + 32));
						sprintf(msg, "%s - %s\0", name, sff);
						ScapaMsgStatus(msg, 1);
						free(msg);
					}
				}
				else
				{
					if (scapa && randy(failSpan, 0) == 13)
					{
						ScapaStopScript("Please kill me now!", 13);
					}
					else if (randy(failSpan, 0) == 13)
					{
						char wfui[] = "Waiting for user interation...";
						char* msg = (char*)malloc(sizeof(char) * (strlen(name) + strlen(wfui) + 16));

						if (scapa)
						{
							sprintf(msg, "%s - Waiting for user interation...\0", name);
							ScapaMsgStatus(msg, 1);
						}
						sprintf(msg, "%s\n\nPress OK to continue\0", name);
						MessageBox(NULL, msg, title, MB_OK);
						free(msg);
					}
				}
			}
		}
	}

	return result;
}

int getStuffIndex(int state)
{
	int i = 0;
	
	for (i=0; i<STUFF_COUNT; i++)
		if (state == atoi(stuffs[i][1]))
			return i;

	return i;
}

void message(char *msg, int logLevel)
{
	if (interactive)
	{
		BOOL handled = FALSE;

		HDC hdc = GetDC(window);

		if (hdc)
		{
			//SetTextAlign(hdc, TA_UPDATECP);

			if (TextOut(hdc, 20, 20, msg, strlen(msg)))
				handled = TRUE;

			//InvalidateRect(window, NULL, TRUE);

			UpdateWindow(window);

			ReleaseDC(window, hdc);
		}

		if (!handled)
			MessageBox(window, msg, title, MB_OK);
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

void rSleep(BOOL scapa)
{
	// generate sleep as a random integer between 0 and (MAX_RANDOM_SLEEP x 1000) with 100 increments
	int sleep = speed * randy(100, 1) * (MAX_RANDOM_SLEEP * 10);

	if (scapa)
		ScapaSleep(sleep);
	else
		Sleep(sleep);
}

void timers()
{
	int i=0,j=0,k=0;
	char timerName[32];
	BOOL scapa = TRUE;

	ScapaTimer("T0_AllTimers", "Start");

	rSleep(scapa);

	ScapaSetTimerDS("T1_ScapaSetTimerDS(1000)_stppdb", 1000, 500, "stppdb");

	ScapaTimerClient("T2_ScapaTimerClient_stppdb", "Start_stppdb");

	rSleep(scapa);
	
	ScapaTimer("T3_ScapaTimer_statagg", "Start_statagg");

	ScapaTimer("T4_ScapaTimer_stppdb", "Start_stppdb");

	ScapaTimerClient("T5_ScapaTimerClient", "Start");
	
	rSleep(scapa);

	ScapaTimerClient("T5_ScapaTimerClient", "Start");

	ScapaTimer("T3_ScapaTimer_statagg", "Finish");

	ScapaTimer("T6_ScapaTimer_statcon", "Start_statcon");

	ScapaTimer("T4_ScapaTimer_stppdb", "Finish");

	ScapaTimerClient("T5_ScapaTimerClient", "Pause");
	
	ScapaTimerClient("T5_ScapaTimerClient", "Pause");

	ScapaTimerClient("T2_ScapaTimerClient_stppdb", "Finish");

	rSleep(scapa);

	ScapaTimer("T7_ScapaTimer_exchist", "Start_exchist");

	rSleep(scapa);

	ScapaTimer("T8_ScapaTimer_statexh", "Start_statexh");

	rSleep(scapa);

	ScapaTimer("T8_ScapaTimer_statexh", "Finish");

	ScapaTimer("T7_ScapaTimer_exchist", "Finish");

	ScapaTimerClient("T5_ScapaTimerClient", "Resume");

	rSleep(scapa);

	ScapaTimerClient("T5_ScapaTimerClient", "Finish");

	rSleep(scapa);

	ScapaSetTimerDS("T9_ScapaSetTimerDS_statagg", 1200, 750, "statagg");

	ScapaTimer("T6_ScapaTimer_statcon", "Finish");

	ScapaTimerClient("T5_ScapaTimerClient", "Finish");

	ScapaTimer("T0_AllTimers", "Finish");

	for(i=0; i<5; i++)
	{
		sprintf(timerName, "T10_%d_ScapaTimer\0", i);
		ScapaTimer(timerName, "Start");

		for (j=0; j<5; j++)
		{
			sprintf(timerName, "T10_%d_%d_ScapaTimer\0", i, j);
			ScapaTimer(timerName, "Start");
			rSleep(TRUE);
			ScapaTimer(timerName, "Finish");
		}

		sprintf(timerName, "T10_%d_ScapaTimer\0", i);
		ScapaTimer(timerName, "Finish");
	}
}

LONGLONG Now()
{
	LONGLONG d = 0;

	GetSystemTimeAsFileTime((LPFILETIME)&d);
	d = ((d + 5000)/10000);

	return d;
}

BOOL loadInstallerUtils()
{
	char methodDesc[] = "loadInstallerUtils";
	BOOL loaded = FALSE;

	if ((installer_utils = LoadLibrary(TEXT("installer_utils.dll"))) != NULL) 
	{
		if ((SetReadWriteExecutePermissionsForAllUsers = (funcPtrCharPtr)GetProcAddress(installer_utils, "SetReadWriteExecutePermissionsForAllUsers")) != NULL)
			loaded = TRUE;
		else
			logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to load entry point AddAceToObjectsSecurityDescriptor in installer_utils.dll");
	}
	else
		logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to load installer_utils.dll");

	return loaded;
}

LRESULT CALLBACK WndProc(HWND hwnd, UINT msg, WPARAM wParam, LPARAM lParam)
{
    switch(msg)
    {
        case WM_CLOSE:
            DestroyWindow(hwnd);
			exit(1);
        break;
        case WM_DESTROY:
            PostQuitMessage(0);
        break;
        default:
            return DefWindowProc(hwnd, msg, wParam, lParam);
    }
    return 0;
}

DWORD WINAPI WindowHandlerThreadProc(LPVOID lpParameter)
{
    MSG Msg;

	while(GetMessage(&Msg, NULL, 0, 0) > 0)
    {
        TranslateMessage(&Msg);
        DispatchMessage(&Msg);
    }

	return Msg.wParam;
}

void createWindow(HINSTANCE hInstance, int nCmdShow, char* title)
{
	WNDCLASSEX wc;
    
    //Step 1: Registering the Window Class
    wc.cbSize        = sizeof(WNDCLASSEX);
    wc.style         = 0;
    wc.lpfnWndProc   = WndProc;
    wc.cbClsExtra    = 0;
    wc.cbWndExtra    = 0;
    wc.hInstance     = hInstance;
    wc.hIcon         = LoadIcon(NULL, IDI_APPLICATION);
    wc.hCursor       = LoadCursor(NULL, IDC_ARROW);
    wc.hbrBackground = (HBRUSH)(COLOR_WINDOW+1);
    wc.lpszMenuName  = NULL;
    wc.lpszClassName = g_szClassName;
    wc.hIconSm       = LoadIcon(NULL, IDI_APPLICATION);

    if(RegisterClassEx(&wc))
    {
	    if (window = CreateWindowEx(WS_EX_CLIENTEDGE, g_szClassName, title, WS_OVERLAPPEDWINDOW, CW_USEDEFAULT, CW_USEDEFAULT, 240, 120, NULL, NULL, hInstance, NULL))
		{
			ShowWindow(window, nCmdShow);
			UpdateWindow(window);

			//CreateThread(NULL, 0, &WindowHandlerThreadProc, NULL, 0, &threadId);
		}
		else
			MessageBox(NULL, "Window Creation Failed!", "Error!", MB_ICONEXCLAMATION | MB_OK);
    }
	else
		MessageBox(NULL, "Window Registration Failed!", "Error!", MB_ICONEXCLAMATION | MB_OK);
}

