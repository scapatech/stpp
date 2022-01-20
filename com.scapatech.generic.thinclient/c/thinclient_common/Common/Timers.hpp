#ifndef __TIMERS__
#define __TIMERS__

#include <stdio.h>
#include <tchar.h>
#include "Logger.hpp"
#include "message.h"

#define MAX_TIMER		30	//max concurrent timers
#define MAX_TIMER_CHAR	256	//max char array for timer name
#define MAX_DS_CHAR		32	//max char array for ds string

class Timers
{
	private:

		char		SStimerNameArray[MAX_TIMER][MAX_TIMER_CHAR];
		char		SStimerDSArray[MAX_TIMER][MAX_DS_CHAR];
		LONGLONG	SStimerTimeArray[MAX_TIMER];
		LONGLONG	SStimerWaitArray[MAX_TIMER];
		LONGLONG	SStimerPauseArray[MAX_TIMER];
		LONGLONG	SStimerPauseTimeArray[MAX_TIMER];
		BOOL		SStimerSuccessArray[MAX_TIMER];

		int GetTimer(char* name);
		void StartTimer(int i, char* name, char* ds);
		int EmptySlot(void);

	public: 

		Timers(void);
		~Timers(void);

		static BOOL ParseActionString(char* actionString, int* action, char** actionDesc, char** ds);

		void LogTimerAction(char* methodDesc, Logger *logger, LoggerUser *logData, void* handle, int index, int action);
		static void LogTimer(char* methodDesc, Logger *logger, LoggerUser *logData, void* handle, int action, char* name, char* ds, int time, int wait);

		void Initialise();
		void Initialise(int index);

		int StartTimer(char* methodDesc, Logger *logger, LoggerUser *logData, void* handle, char* name, char*ds);
		int FinishTimer(char* methodDesc, Logger *logger, LoggerUser *logData, void* handle, char* name, BOOL success);
		int PauseTimer(char* methodDesc, Logger *logger, LoggerUser *logData, void* handle, char* name);
		int ResumeTimer(char* methodDesc, Logger *logger, LoggerUser *logData, void* handle, char* name);
		int DeleteTimer(char* methodDesc, Logger *logger, LoggerUser *logData, void* handle, char *name);

		void ExtendWaits(int wait);

		char* GetTimerName(int index);
		char* GetTimerDS(int index);
		LONGLONG GetTimerTime(int index);
		LONGLONG GetTimerWait(int index);
		BOOL GetTimerSuccess(int index);
};

#endif /* __TIMER__ */
