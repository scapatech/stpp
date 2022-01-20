#include "ResonatorController.hpp"

DWORD WINAPI ThreadProc(LPVOID lpParameter);

//#define LOGGING		//use this for debugging info

#ifdef LOGGING
	#include <stdio.h>
#endif

ResonatorController::ResonatorController()
{
	stopped = TRUE;
}


ResonatorController::~ResonatorController()
{
}


int ResonatorController::Startup(CommonAgent* commonAgentPtr, LPPROCESS_INFORMATION pProcInfo)
{
	resonate = TRUE;
	delay = 0;

	pCommonAgent = commonAgentPtr;
	pAutotoolProcInfo = pProcInfo;

	log("ResonatorController::Startup()", 1);

	if((hUpdatingEvent = CreateEvent(NULL, FALSE, FALSE, "ThinResonatorUpdatingEvent")) == NULL)
	{
		log("ResonatorController: Startup: CreateMutex failed...ThinResonatorUpdatingEvent", 0);
		return CONTROLLER_ERROR;
	}

	if((hUpdatedEvent = CreateEvent(NULL, FALSE, FALSE, "ThinResonatorUpdatedEvent")) == NULL)
	{
		log("ResonatorController: Startup: CreateMutex failed...ThinResonatorUpdatedEvent", 0);
		return CONTROLLER_ERROR;
	}

	if((hInputEvent = CreateEvent(NULL, FALSE, FALSE, "ThinResonatorInputEvent")) == NULL)
	{
		log("ResonatorController: Startup: CreateEvent failed...ThinResonatorInputEvent", 0);
		return CONTROLLER_ERROR;
	}

	if((hPingMutex = CreateMutex(NULL, FALSE, "ThinResonatorPingMutex")) == NULL)
	{
		log("ResonatorController: Startup: CreateMutex failed...ThinResonatorPingMutex", 0);
		return CONTROLLER_ERROR;
	}

	// load our hook library to detect io events
	if((hHookLibrary = LoadLibrary("ThinResonator.dll")) == NULL)
	{			
		log("ResonatorController: Startup: LoadLibrary failed...ThinResonator.dll", 0);
		return CONTROLLER_ERROR;
	}

	log("ResonatorController::Startup()... done", 1);

	return CONTROLLER_SUCCESS;
}


int ResonatorController::Start()
{
	DWORD tid;
	
	log("ResonatorController::Start()", 1);

	// install system wide hooks 
	// install hooks in specific apps?  pAutotoolProcInfo->dwThreadId  ### TODO ???

	// for kb	
	if((hKeyboardHook = SetWindowsHookEx(WH_KEYBOARD, (HOOKPROC)GetProcAddress(hHookLibrary, "KeyboardHook"), hHookLibrary, 0)) == NULL)
	{			
		log("ResonatorController: Startup: SetWindowsHookEx failed...kb", 0);
		return CONTROLLER_ERROR;
	}

	// mouse
	if((hMouseHook = SetWindowsHookEx(WH_MOUSE, (HOOKPROC)GetProcAddress(hHookLibrary, "MouseHook"), hHookLibrary, 0)) == NULL)
	{			
		log("ResonatorController: Startup: SetWindowsHookEx failed...mouse", 0);
		return CONTROLLER_ERROR;
	}

	// windows
	if((hWindowHook = SetWindowsHookEx(WH_CBT, (HOOKPROC)GetProcAddress(hHookLibrary, "WindowHook"), hHookLibrary, 0)) == NULL)
	{			
		log("ResonatorController: Startup: SetWindowsHookEx failed...windows", 0);
		return CONTROLLER_ERROR;
	}
	
	stopped = FALSE;

	// create the thread to listen to  whether an application has
	// detected the requirement to ping the client
	if((hThread = CreateThread(NULL, 0, ThreadProc, (LPVOID)this, 0, &tid)) == NULL)
	{		
		log("ResonatorController: Start: CreateThread...ThreadProc", 0);
		return CONTROLLER_ERROR;
	}

	return CONTROLLER_SUCCESS;
}


int ResonatorController::Run()
{
	log("ResonatorController::Run()", 3);

	while(!stopped)
	{
		// waits for an app to indicate a resonation
		WaitForSingleObject(hUpdatingEvent, INFINITE);

		if(delay || resonate)
		{
			log("Suspend threads...", 3);

			if (!SuspendAppsThreads())
			{
				//TODO not so critical
			}

			//Beep(500, 50);

			log("Resonate...", 3);

			if (delay)
			{
				Sleep(delay);
			}

			if (resonate)
			{
				// ping up to the client (waiting for response)
				pCommonAgent->PingResonator();
			}

			log("Resume threads...", 3);

			//Beep(700, 50);

			if(!ResumeAppsThreads())
			{
				//TODO  could be bad if suspend succeeded
			}
		}

		// tell the app that we have processed the resonate request 
		SetEvent(hUpdatedEvent);

	} // end while(!stopped)

	log("ResonatorController::Run()... end", 3);
	
	return CONTROLLER_SUCCESS;
}


BOOL ResonatorController::SuspendAppsThreads()
{
	DWORD suspendCount = SuspendThread(pAutotoolProcInfo->hThread);

	if (suspendCount == 0xFFFFFFFF)
	{
		#ifdef LOGGING
			LPVOID lpMsgBuf;
			CHAR szBuf[160]; 
			DWORD dw = GetLastError(); 

			log("...SuspendThread error", 3);

			sprintf(szBuf, "ResonatorController: SuspendThread failed: GetLastError returned %u", dw); 
			log(szBuf, 0);

			FormatMessage( 
				FORMAT_MESSAGE_ALLOCATE_BUFFER | 
				FORMAT_MESSAGE_FROM_SYSTEM | 
				FORMAT_MESSAGE_IGNORE_INSERTS,
				NULL,
				dw,
				MAKELANGID(LANG_NEUTRAL, SUBLANG_DEFAULT), // Default language
				(LPTSTR) &lpMsgBuf,
				0,
				NULL );

			sprintf(szBuf, "%s", (LPCTSTR)lpMsgBuf); 
			log(szBuf, 0);

			// Free the buffer.
			LocalFree( lpMsgBuf );
		#endif

		return FALSE;
	}

	return TRUE;
}


BOOL ResonatorController::ResumeAppsThreads()
{
	DWORD suspendCount = ResumeThread(pAutotoolProcInfo->hThread);

	if (suspendCount == 0xFFFFFFFF)
	{
		#ifdef LOGGING
			LPVOID lpMsgBuf;
			CHAR szBuf[160]; 
			DWORD dw = GetLastError(); 

			log("...ResumeThread error", 3);

			sprintf(szBuf, "ResonatorController: ResumeThread failed: GetLastError returned %u", dw); 
			log(szBuf, 0);

			FormatMessage( 
				FORMAT_MESSAGE_ALLOCATE_BUFFER | 
				FORMAT_MESSAGE_FROM_SYSTEM | 
				FORMAT_MESSAGE_IGNORE_INSERTS,
				NULL,
				dw,
				MAKELANGID(LANG_NEUTRAL, SUBLANG_DEFAULT), // Default language
				(LPTSTR) &lpMsgBuf,
				0,
				NULL );

			sprintf(szBuf, "%s", (LPCTSTR)lpMsgBuf); 
			log(szBuf, 0);

			// Free the buffer.
			LocalFree( lpMsgBuf );
		#endif
		return FALSE;
	}

	return TRUE;
}


int ResonatorController::SetResonate(int res)
{
	log("ResonatorController::SetResonate()", 1);

	if (res >= 0)
	{
		// res >= zero means autoresonate on with sleeptime equal to res value
		delay = res;
		resonate = TRUE;
	}
	else if (res == -int(2147483648))
	{
		// res == MIN_INT means autoresonate off and no sleeptime
		delay = 0;
		resonate = FALSE;
	}
	else
	{
		// res between MIN_INT and zero means autoresonate off and a sleeptime equal to res value * -1;
		delay = res * -1;
		resonate = FALSE;
	}

	log("ResonatorController::SetResonate()...end", 1);

	return CONTROLLER_SUCCESS;
}


int ResonatorController::Stop()
{
	log("ResonatorController::Stop()", 1);

	// take the hooks
	UnhookWindowsHookEx(hWindowHook);
	UnhookWindowsHookEx(hKeyboardHook);
	UnhookWindowsHookEx(hMouseHook);

	stopped = TRUE;

	log("ResonatorController::Stop()...end", 1);

	return CONTROLLER_SUCCESS;
}


int ResonatorController::Cleanup()
{
	log("ResonatorController::Cleanup()", 1);
		
	CloseHandle(hUpdatingEvent);
	CloseHandle(hUpdatedEvent);
	CloseHandle(hInputEvent);
	CloseHandle(hPingMutex);

	TerminateThread(hThread, 0);

	FreeLibrary(hHookLibrary);

	log("ResonatorController::Cleanup()...end", 1);
	
	return CONTROLLER_SUCCESS;
}


void ResonatorController::log(char *msg, int type)
{
	#ifdef LOGGING
		FILE *logStream = NULL;

		if (type == 0)
		{
			logStream = fopen("..\\..\\..\\..\\resonatorController.log", "a");
		}

		if (type == 1)
		{
			logStream = fopen("..\\..\\..\\..\\resonatorController_gen.txt", "a");
		}
		else if (type == 2)
		{
			logStream = fopen("..\\..\\..\\..\\resonatorController_listen.txt", "a");
		}
		else if (type == 3)
		{
			logStream = fopen("..\\..\\..\\..\\resonatorController_run.txt", "a");
		}

		if (logStream == NULL)
		{
			return;
		}

		fputs(msg, logStream);
		fputs("\n", logStream);

		fclose(logStream);
	#endif
}


DWORD WINAPI ThreadProc(LPVOID lpParameter)
{
	ResonatorController *pResonatorController;
	pResonatorController = (ResonatorController *)lpParameter;
	pResonatorController->Run();

	return 0;
}

