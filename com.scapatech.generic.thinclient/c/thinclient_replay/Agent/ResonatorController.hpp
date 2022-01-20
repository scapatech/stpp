#ifndef __RESONATOR_CONTROLLER__
#define __RESONATOR_CONTROLLER__

#define CONTROLLER_SUCCESS		0x00000000
#define CONTROLLER_ERROR		0x00000001

#include <windows.h>
#include "ThinResonator.hpp"
#include "CommonAgent.hpp"

class ResonatorController
{
	private:
		HMODULE hHookLibrary;
		HANDLE hThread;

		HANDLE hUpdatingEvent;
		HANDLE hUpdatedEvent;
		HANDLE hInputEvent;
		HANDLE hPingMutex;

		HHOOK hWindowHook;
		HHOOK hMouseHook;
		HHOOK hKeyboardHook;

		BOOL stopped;

		BOOL resonate;
		int delay;

		CommonAgent *pCommonAgent;
		LPPROCESS_INFORMATION pAutotoolProcInfo;

		BOOL SuspendAppsThreads();
		BOOL ResumeAppsThreads();
		void log(char *msg, int type);

	public:
		ResonatorController();
		~ResonatorController();

		int Startup(CommonAgent *pCommonAgent, LPPROCESS_INFORMATION pProcInfo);
		int Start();
		int Run();
		int SetResonate(int res);
		int Stop();
		int Cleanup();
};


#endif /*__RESONATOR_CONTROLLER__*/
