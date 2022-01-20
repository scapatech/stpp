#include "Timers.hpp"

Timers::Timers(void)
{
	Initialise();
}

Timers::~Timers(void)
{
}

LONGLONG ClockMillis()
{
	LONGLONG d = 0;

	GetSystemTimeAsFileTime((LPFILETIME)&d);
	d = ((d + 5000)/10000);

	return d;
}

BOOL Timers::ParseActionString(char* actionString, int* action, char** actionDesc, char** ds)
{
	BOOL valid = TRUE;
	char *trimmedAction = NULL;

	*actionDesc = (char*)realloc(*actionDesc, sizeof(char) * 8);
	*ds = (char*)realloc(*ds, sizeof(char));
	sprintf(*ds, "\0");
	
	Logger::trim(actionString, &trimmedAction);

	if (_stricmp(trimmedAction, "start") == 0)
	{
		*action = BBEXTERN_RQ_TIMER_START;
		sprintf(*actionDesc, "START\0");
	}
	else if (_stricmp(trimmedAction, "abort") == 0)
	{
		*action = BBEXTERN_RQ_TIMER_ABORT;
		sprintf(*actionDesc, "ABORT\0");
	}
	else if (_stricmp(trimmedAction, "finish") == 0)
	{
		*action = BBEXTERN_RQ_TIMER_FINISH;
		sprintf(*actionDesc, "FINISH\0");
	}
	else if (_stricmp(trimmedAction, "fail") == 0)
	{
		*action = BBEXTERN_RQ_TIMER_FAIL;
		sprintf(*actionDesc, "FAIL\0");
	}
	else if (_stricmp(trimmedAction, "pause") == 0)
	{
		*action = BBEXTERN_RQ_TIMER_PAUSE;
		sprintf(*actionDesc, "PAUSE\0");
	}
	else if (_stricmp(trimmedAction, "resume") == 0)
	{
		*action = BBEXTERN_RQ_TIMER_RESUME;
		sprintf(*actionDesc, "RESUME\0");
	}
	else if (_strnicmp(trimmedAction, "start", strlen("start")) == 0)
	{
		*action = BBEXTERN_RQ_TIMER_START_DS;
		sprintf(*actionDesc, "START\0");

		*ds = (char*)realloc(*ds, sizeof(char) * ((strlen(trimmedAction) - strlen("start")) + 1));

		if (_strnicmp(trimmedAction, "start_", strlen("start_")) == 0)
			sprintf(*ds, "%s\0", trimmedAction + (sizeof(char) * strlen("start_")));
		else
			sprintf(*ds, "%s\0", trimmedAction + (sizeof(char) * strlen("start")));
	}
	else
		valid = FALSE;

	free(trimmedAction);

	return valid;
}

void Timers::Initialise()
{
	for (int i=0; i<MAX_TIMER; i++)
		Initialise(i);
}

void Timers::Initialise(int i)
{
	SStimerNameArray[i][0]		= NULL;
	SStimerDSArray[i][0]		= NULL;
	SStimerTimeArray[i]			= 0;
	SStimerWaitArray[i]			= 0;
	SStimerPauseArray[i]		= 0;
	SStimerPauseTimeArray[i]	= 0;
	SStimerSuccessArray[i]		= TRUE;
}

void Timers::ExtendWaits(int wait)
{
	for (int i=0; i<MAX_TIMER; i++)
		if (SStimerNameArray[i][0])
			SStimerWaitArray[i]	+= wait;
}

int Timers::GetTimer(char* name)
{
	int index = MAX_TIMER;
	
	for (int i=0; i<MAX_TIMER && index==MAX_TIMER; i++)
		index = _stricmp(SStimerNameArray[i], name) == 0 ? i : index;

	return index;
}

int Timers::EmptySlot()
{
	int index = MAX_TIMER;
	
	for (int i=0; i<MAX_TIMER && index==MAX_TIMER; i++)
		index = SStimerNameArray[i][0] == NULL ? i : index;

	return index;
}

char* Timers::GetTimerName(int index)
{
	return SStimerNameArray[index];
}

char* Timers::GetTimerDS(int index)
{
	return SStimerDSArray[index];
}

LONGLONG Timers::GetTimerTime(int index)
{
	return SStimerTimeArray[index];
}

LONGLONG Timers::GetTimerWait(int index)
{
	return SStimerWaitArray[index];
}

BOOL Timers::GetTimerSuccess(int index)
{
	return SStimerSuccessArray[index];
}

void Timers::StartTimer(int index, char* name, char* ds)
{
	Initialise(index);
	
	strcpy(SStimerNameArray[index], name);
	strcpy(SStimerDSArray[index], ds);
	SStimerTimeArray[index] = ClockMillis();
}

int Timers::StartTimer(char* methodDesc, Logger *logger, LoggerUser *logData, void* handle, char* name, char*ds)
{
	int i = GetTimer(name);

	if (i<MAX_TIMER)
		logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Timer:[%s] is already started - It will be re-started.", name);
	else
		i = EmptySlot();

	if (i<MAX_TIMER)
		StartTimer(i, name, ds);
	else
		logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Timer:[%s] could not be started  - Exceeded max concurrent timers (%d)", name, MAX_TIMER);

	return i;
}

int Timers::FinishTimer(char* methodDesc, Logger *logger, LoggerUser *logData, void* handle, char* name, BOOL success)
{
	int i = GetTimer(name);

	if (i<MAX_TIMER)
	{
		LONGLONG mills = ClockMillis();

		if (SStimerPauseTimeArray[i]) // if timer is currently paused
			SStimerPauseArray[i] += (int)(mills - SStimerPauseTimeArray[i]);

		SStimerTimeArray[i] = (mills - SStimerTimeArray[i]) - SStimerPauseArray[i];
		SStimerSuccessArray[i] = success;
	}
	else
		logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Timer:[%s] - Could not %s timer - It is not started", name, success ? "finish" : "fail");

	return i;
}

int Timers::PauseTimer(char* methodDesc, Logger *logger, LoggerUser *logData, void* handle, char* name)
{
	int i = GetTimer(name);

	if (i<MAX_TIMER)
	{
		if (SStimerPauseTimeArray[i])
			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Timer:[%s] - Could not pause timer - It is already paused", name);
		else
			SStimerPauseTimeArray[i] = ClockMillis();
	}
	else
		logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Timer:[%s] - Could not pause timer - It is not started", name);

	return i;
}

int Timers::ResumeTimer(char* methodDesc, Logger *logger, LoggerUser *logData, void* handle, char* name)
{
	int i = GetTimer(name);

	if (i<MAX_TIMER)
	{
		if (!SStimerPauseTimeArray[i])
			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Timer:[%s] - Could not resume timer - It is not paused", name);
		else
		{
			SStimerPauseArray[i] += (int)(ClockMillis() - SStimerPauseTimeArray[i]);
			SStimerPauseTimeArray[i] = 0;
		}
	}
	else
		logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Timer:[%s] - Could not resume timer - It is not started", name);

	return i;
}

int Timers::DeleteTimer(char* methodDesc, Logger *logger, LoggerUser *logData, void* handle, char *name)
{
	int i = GetTimer(name);

	if (i<MAX_TIMER)
		Initialise(i);
	else
		logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Timer:[%s] - Could not delete timer - It does not exist", name);

	return i;
}

void Timers::LogTimerAction(char* methodDesc, Logger *logger, LoggerUser *logData, void* handle, int index, int action)
{
	LogTimer(methodDesc, logger, logData, handle, action, GetTimerName(index), GetTimerDS(index), (int)GetTimerTime(index), (int)GetTimerWait(index));
}

void Timers::LogTimer(char* methodDesc, Logger *logger, LoggerUser *logData, void* handle, int action, char* name, char* ds, int time, int wait)
{
	char* dsDesc = NULL;
	char actionDesc[64];

	if (ds && strlen(ds))
	{
		dsDesc = (char*)malloc(sizeof(char) * (strlen(ds) + 8));
		sprintf(dsDesc, ", DS:[%s]\0", ds);
	}
	else
	{
		dsDesc = (char*)malloc(sizeof(char));
		sprintf(dsDesc, "\0");
	}

	switch (action)
	{
		case BBEXTERN_RQ_TIMER_START:
		case BBEXTERN_RQ_TIMER_START_DS:
			sprintf(actionDesc, " - Started");
			break;
		case BBEXTERN_RQ_TIMER_PAUSE:
			sprintf(actionDesc, " - Paused");
			break;
		case BBEXTERN_RQ_TIMER_RESUME:
			sprintf(actionDesc, " - Resumed");
			break;
		case BBEXTERN_RQ_TIMER_FINISH:
			sprintf(actionDesc, " - Finished - Time:[%d ms], Wait:[%d ms]", time, wait);
			break;
		case BBEXTERN_RQ_TIMER_FAIL:
			sprintf(actionDesc, " - Failed - Time:[%d ms], Wait:[%d ms]", time, wait);
			break;
		case BBEXTERN_RQ_TIMER_ABORT:
			sprintf(actionDesc, " - Aborted");
			break;
		default:
			sprintf(actionDesc, ", Time:[%d ms], Wait:[%d ms]", time, wait);
	}

	logger->Log(handle, action == BBEXTERN_RQ_TIMER_FAIL ? LOG_ERROR : LOG_INFO, 0, methodDesc, logData, "Timer:[%s]%s%s", name, dsDesc, actionDesc);

	free(dsDesc);
}
