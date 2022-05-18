/***********************************************************************
 * Copyright (C) Scapa Technologies Limited 1998-2003
 *
 * Component: ThinClient wrapper
 * Authors:   Ben Younger
 * Revisions: Feb 2003, Aileen Rankin
 *
 ***********************************************************************/
#define WIN32_LEAN_AND_MEAN

#include "windows.h"
#include "message.hpp"
#include "com_scapatech_bbexternal_BBexternal.h"
#include "logger.hpp"
#include <stdio.h>
#include <Lmcons.h>

#define BBEXTERN_SUCCESS 0
#define BBEXTERN_FAILURE -1

#define BBEXTERN_FRMWRK_TIMEOUT_DESC "BBExternal-Framework-Timeout"
#define METAGENT_READ_RETRIES 1

typedef struct
{
	int counter;
	int instance;
	double value;
	BOOL updated;
} WinPerfValue;

static MessageChannel *metagentChannel = new MessageChannel;

static BOOL frameworked = FALSE;
static BOOL looped = FALSE;

static const BOOL USE_NAMED_PIPES = TRUE;

static Logger *logger;
static LoggerUser *logData;

static CRITICAL_SECTION serialisedGatewayCS;
static CRITICAL_SECTION metagentChannelReadCS;
static CRITICAL_SECTION metagentChannelWriteCS;

static int frameworkTimeout = 60000;
static BOOL autoTerminate = TRUE;

char *runCmd;

static int AutoTerminate(char *methodDesc, int sts);
static void logStart(char *methodDesc);
static int logSuccess(char *methodDesc, BOOL connected);
static char* bytesToHex(char* bytesdata, int fsize);
static char* hexToBytes(char* hexdata, int hexsize);

static BOOL winperfHostRegistered = FALSE;

// For counters we keep...
static char** winperfCounters = NULL;				// A hash of unique counter paths (each of the form object\counter) 
static int winperfCountersCount = 0;				// A count of those counter paths
static DWORD* winperfCounterTypes = NULL;			// A hash of data-types for the counter paths
static BOOL* winperfCounterRegistereds = NULL;		// A hash of booleans to keep track of whether the counters have been registered
static BOOL unregisteredCounterExist = FALSE;		// A boolean to keep track of whether or not there are any unregistered counters (for efficiency)

// For instances we keep...
static char** winperfInstances = NULL;				// A hash of unique instance names
static int winperfInstancesCount = 0;				// A count of those instance names
static BOOL* winperfInstanceRegistereds = NULL;		// A hash of booleans to keep track of whether the instances have been registered
static BOOL unregisteredInstancesExist = FALSE;		// A boolean to keep track of whether or not there are any unregistered instances (for efficiency)

// For values we keep...
static WinPerfValue** winperfValues = NULL;			// A hash of unique WinPerfValue objects (each a unique combination of counter and instance)
static int winperfValuesCount = 0;					// A count of those objects

int samplesCount = 0;
long lastSampleTime = 0L;

BOOL WINAPI DllMain(HINSTANCE hinstDLL, DWORD fdwReason, LPVOID lpvReserved)
{
	char methodDesc[] = "BBExternal.DllMain";

	switch (fdwReason)
	{
		case DLL_PROCESS_ATTACH:
		{
			DWORD sz = 256;

			logData = new LoggerUser;
			logger = new Logger();
			logger->initialise(methodDesc, logData, "Scapa_BBExternal", "SCAPA_BBEXTERNAL_LOGLEVEL", LOG_ERROR);

			if((logData->metagentHost = (char *)realloc(logData->metagentHost, sizeof(char) * ((int)sz + 1))) != NULL)
				GetComputerName(logData->metagentHost, &sz);

			InitializeCriticalSection(&serialisedGatewayCS);
			InitializeCriticalSection(&metagentChannelReadCS);
			InitializeCriticalSection(&metagentChannelWriteCS);

			metagentChannel = new MessageChannel;
			metagentChannel->handle = NULL;
			metagentChannel->readCS = &metagentChannelReadCS;
			metagentChannel->writeCS = &metagentChannelWriteCS;
			metagentChannel->remoteName = METAGENT_DESC;

			frameworked = FALSE;
			looped = FALSE;
			runCmd = NULL;

			logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Loaded");
		}
		break;

		case DLL_PROCESS_DETACH:
		{
			DeleteCriticalSection(&serialisedGatewayCS);
			DeleteCriticalSection(&metagentChannelReadCS);
			DeleteCriticalSection(&metagentChannelWriteCS);

			if (runCmd != NULL)
				free(runCmd);

			delete metagentChannel;

			logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Unloaded");

			logger->finalise(logData);

			delete logData;
			delete(logger);
		}
		break;

		default:
		{
		}
		break;
	}

	return TRUE;
}

static int Start(char *methodDesc)
{
	int sts = BBEXTERN_FAILURE;

	logStart(methodDesc);

	if (!frameworked)
	{
		char envarName[] = "hWATWrite";
		char pipeName[128];

		if(GetEnvironmentVariable(envarName, pipeName, sizeof(pipeName)))
		{
			if (WaitNamedPipe(pipeName, 0))	// 0 timeout value means default set by named-pipe server in CreateNamedPipe
			{
				if((metagentChannel->handle = CreateFile(pipeName, GENERIC_READ | GENERIC_WRITE, FILE_SHARE_DELETE | FILE_SHARE_READ | FILE_SHARE_WRITE, NULL, CREATE_NEW, FILE_FLAG_OVERLAPPED, NULL)) != NULL)
				{
					logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Created named-pipe connection to Metagent (%s)", pipeName);

					if (Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_START, "I", GetCurrentProcessId()) == MESSAGE_SUCCESS)
					{
						if (Message::Read(metagentChannel, NULL, logger, logData, methodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, METAFRAME_AGENT_RS_STARTSCRIPT, "I", &logData->user) == MESSAGE_SUCCESS)
						{
							frameworked = TRUE;

							sts = logSuccess(methodDesc, frameworked);
						}
					}
				}
				else
					logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to create named pipe connection (write channel) to Metagent. CreateFile(%s) failed.", pipeName);
			}
			else
				logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to connect named-pipe - System.WaitNamedPipe(%s) returned FALSE - Named pipe invalid or doesn't exist", pipeName);
		}
		else
			logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to read pipe name (write channel) from environment. GetEnvironmentVariable(%s) failed.", envarName);
	}
	else
		sts = logSuccess(methodDesc, frameworked);

	return sts;	//AutoTerminate(methodDesc, sts); - we don't autoterminate on ScapaStart failure, by design.
}

static int BeginLoop(char *methodDesc, int loopTypeCode)
{
	int sts = BBEXTERN_FAILURE;

	logStart(methodDesc);

	if(frameworked)
	{
		EnterCriticalSection(&serialisedGatewayCS);

		if (Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, loopTypeCode, "") == MESSAGE_SUCCESS)
		{
			int retries = 0;
			short go = 0;

			// Keep reading the next message till we get the expected type BBEXTERN_RS_BEGINLOOP.
			// Any other types at this stage will be responses from the client pertaining to a script execution that timed-out.

			while (sts == BBEXTERN_FAILURE && retries <= METAGENT_READ_RETRIES)
			{
				// Infinite (0) timeout used here because at this point the Script should just wait forever for the next 'user-scheduled' event from the engine program, which releases the Script to enter its Scapa loop.
				if (Message::Read(metagentChannel, NULL, logger, logData, methodDesc, 0, "Infinite (waiting to be scheduled)", LOG_ERROR, BBEXTERN_RS_BEGINLOOP, "S", &go) == MESSAGE_SUCCESS)
					sts = go;

				if (sts == BBEXTERN_FAILURE)
				{
					if (retries < METAGENT_READ_RETRIES)
						logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Retrying reading BeginLoop response from Metagent (attempt %d of %d). Previous invalid response could be left-over from an earlier failed Script process.", retries+1, METAGENT_READ_RETRIES);

					retries++;
				}
			}
		}

		LeaveCriticalSection(&serialisedGatewayCS);
	}
	else
	{
		sts = BBEXTERN_SUCCESS;

		if(!looped)	
		{
			looped = TRUE;
			sts = 1;
		}
	}

	logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Completed successfully. LoopControl:%d (%s)", sts, sts?"True - enter the loop":"False - skip over the loop");

	return AutoTerminate(methodDesc, sts);
}

static int AutoEndLoop(char *methodDesc, int retVal)
{
	int sts = BBEXTERN_FAILURE;
	char* myMethodDesc = NULL;

	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 48));
	sprintf(myMethodDesc, "%s(%s Code: %d%s)\0", methodDesc, retVal?"Error":"Return", retVal, retVal?"":" (success)");

	logStart(myMethodDesc);

	if(frameworked)
	{
		if (Message::Write(metagentChannel, NULL, logger, logData, myMethodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_AUTOENDLOOP, "I", retVal) == MESSAGE_SUCCESS)
			sts = logSuccess(myMethodDesc, frameworked);
	}
	else
		sts = logSuccess(myMethodDesc, frameworked);

	sts = AutoTerminate(myMethodDesc, sts);

	free(myMethodDesc);

	return sts;
}

static int EndLoop(char *methodDesc)
{
	int sts = BBEXTERN_FAILURE;

	logStart(methodDesc);

	if(frameworked)
	{
		EnterCriticalSection(&serialisedGatewayCS);

		if (Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_ENDLOOP, "") == MESSAGE_SUCCESS)
			if (Message::Read(metagentChannel, NULL, logger, logData, methodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RS_ENDLOOP, "") == MESSAGE_SUCCESS)
				sts = logSuccess(methodDesc, frameworked);

		LeaveCriticalSection(&serialisedGatewayCS);
	}
	else
		sts = logSuccess(methodDesc, frameworked);

	return AutoTerminate(methodDesc, sts);
}

static int GetString(char *methodDesc, char *sample, char *group, char *param, char *buffer, int bufsize, BOOL local)
{
	int sts = BBEXTERN_FAILURE;
	BOOL useSampled = FALSE;
	char *inputBuffer = NULL;

	if (logData->logLevel >= LOG_INFO)
		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Started - Sample:'%s', Group:'%s', Param:'%s', ResultBuffer:'%s', BufferSize:%d", sample, group, param, buffer, bufsize);

	inputBuffer = (char*)malloc(sizeof(char) * (strlen(buffer) + 1));
	sprintf(inputBuffer, "%s\0", buffer);

	if (strlen(buffer) < ((unsigned)bufsize - 1))
	{
		logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Buffer size is specified as %d, but only the first %d characters of the buffer can be safely used, i.e. the string length of the buffer input value: '%s'.", bufsize, strlen(inputBuffer), inputBuffer);
		bufsize = strlen(buffer);
	}

	_strset(buffer, ' ');

	if (frameworked)
	{
		BOOL okSoFar = TRUE;

		EnterCriticalSection(&serialisedGatewayCS);

		if (local)
			okSoFar = Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_GETLOCALSTRING, "ZZI", group, param, bufsize) == MESSAGE_SUCCESS;
		else
			okSoFar = Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_GETSTRING, "Z", sample) == MESSAGE_SUCCESS;

		if (okSoFar)
		{
			char *result = NULL;
			char *stars = NULL;

			if (local)
			{
				Message response;
				BOOL validResponse = FALSE;
				int retries = 0;

				okSoFar = FALSE;

				while (!validResponse && retries <= METAGENT_READ_RETRIES)
				{
					if (Message::ReadMessage(metagentChannel, NULL, logger, logData, methodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, &response) == MESSAGE_SUCCESS)
					{
						short msgType = response.GetType();

						if(msgType == BBEXTERN_RS_GETLOCALSTRING || msgType == BBEXTERN_RS_GETLOCALSTRING_DECRYPTED)
						{
							int len = response.GetLength();
							validResponse = TRUE;

							if ((result = (char *)malloc(len + 1)) != NULL)
							{
								okSoFar = response.Unpack("Z", result) == MESSAGE_SUCCESS;

								if (msgType == BBEXTERN_RS_GETLOCALSTRING_DECRYPTED)
								{
									stars = (char*)malloc(len + 1);
									memset(stars, '*', len);
									memset(stars + len, 0, 1);
								}
							}
							else
								logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "System memory allocation failure. malloc() failed.");
						}
						else
							Message::LogUnexpectedMessageType(logger, logData, methodDesc, response.GetType(), BBEXTERN_RS_GETLOCALSTRING);

						if(response.GetType() == BBEXTERN_RS_GETLOCALSTRING_ERR)
						{
							validResponse = TRUE;
							useSampled = TRUE;
						}
					}

					if (!validResponse)
					{
						if (retries < METAGENT_READ_RETRIES)
							logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Retrying reading GetLocalString response from Metagent (attempt %d of %d). Previous invalid response could be left-over from an earlier failed Script process.", retries+1, METAGENT_READ_RETRIES);

						retries++;
					}
				}
			}
			else
			{
				int retries = 0;
				okSoFar = FALSE;
				
				while (!okSoFar && retries <= METAGENT_READ_RETRIES)
				{
					okSoFar = Message::Read(metagentChannel, NULL, logger, logData, methodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RS_GETSTRING, "Z", &result) == MESSAGE_SUCCESS;

					if (!okSoFar)
					{
						if (retries < METAGENT_READ_RETRIES)
							logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Retrying reading GetString response from Metagent (attempt %d of %d). Previous invalid response could be left-over from an earlier failed Script process.", retries+1, METAGENT_READ_RETRIES);

						retries++;
					}
				}
			}

			if (okSoFar && !useSampled && result != NULL)
			{
				if(((int)strlen(result)) <= (bufsize))
					strcpy(buffer, result);
				else
				{
					logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "The length of the returned value ('%s') is greater than the length of the buffer that can be safely used, which is %d, i.e. the string length of the buffer input value: '%s'. It will be truncated.", stars == NULL ? result : stars, bufsize, inputBuffer);
					strncpy(buffer, result, bufsize );
				}

				sts = strlen(buffer);

				useSampled = FALSE;

				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Completed successfully. Result string set to '%s'. Returning string length: %d", stars == NULL ? buffer : stars, sts);
			}

			if (result != NULL)
				free(result);

			if (stars != NULL)
				free(stars);
		}

		LeaveCriticalSection(&serialisedGatewayCS);
	}
	else
		useSampled = TRUE;

	if (useSampled)
	{
		logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Using sampled value: \"%s\"", sample);

		if(((int)strlen(sample) + 1) <= (bufsize + 1))
			strcpy(buffer, sample);
		else
		{
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "The length of the sampled value ('%s') is greater than the length of the buffer that can be safely used, which is %d, i.e. the string length of the buffer input value: '%s'. It will be truncated.", sample, bufsize, inputBuffer);
			strncpy(buffer, sample, bufsize);
		}
		
		sts = strlen(buffer);

		if (frameworked)
			logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Failed. Result string set to '%s'. Returning string length: %d", buffer, sts);
		else if (logData->logLevel >= LOG_VERBOSE)
			logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Completed successfully (not connected). Result string set to '%s'. Returning string length: %d", buffer, sts);
	}

	free(inputBuffer);

	return AutoTerminate(methodDesc, sts);
}

static int ScriptMsg(char* methodDesc, char* msg, int statVal, int time, BOOL status)
{
	int sts = BBEXTERN_FAILURE;

	logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Started - Msg:'%s', Status:%d", msg, statVal);

	if (frameworked)
	{
		if (time)
		{
			char* msgTime = NULL;

			int usernameLen = 0;
			int metagentHostLen = 0;

			if (logData->username)
				usernameLen = strlen(logData->username);
			else
				logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Current User Name is unknown");

			if (logData->metagentHost)
				metagentHostLen = strlen(logData->metagentHost);
			else
				logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Current Computer Name is unknown");

			if((msgTime = (char*)malloc(sizeof(char) * (strlen(msg) + strlen("Server[] User[] Time[99:99:99-999] - ") + usernameLen + metagentHostLen + 32))) != NULL)
			{
				SYSTEMTIME sysTime;

				GetLocalTime(&sysTime);

				if (logData->metagentHost == NULL && logData->username == NULL)
					sprintf(msgTime, "Server[unknown] User[unknown] Time[%02d:%02d:%02d-%03d] - %s\0", sysTime.wHour, sysTime.wMinute, sysTime.wSecond, sysTime.wMilliseconds, msg);
				else if (logData->metagentHost != NULL && logData->username != NULL)
					sprintf(msgTime, "Server[%s] User[%s] Time[%02d:%02d:%02d-%03d] - %s\0", logData->metagentHost, logData->username, sysTime.wHour, sysTime.wMinute, sysTime.wSecond, sysTime.wMilliseconds, msg);
				else if (logData->metagentHost == NULL)
					sprintf(msgTime, "Server[unknown] User[%s] Time[%02d:%02d:%02d-%03d] - %s\0", logData->username, sysTime.wHour, sysTime.wMinute, sysTime.wSecond, sysTime.wMilliseconds, msg);
				else
					sprintf(msgTime, "Server[%s] User[unknown] Time[%02d:%02d:%02d-%03d] - %s\0", logData->metagentHost, sysTime.wHour, sysTime.wMinute, sysTime.wSecond, sysTime.wMilliseconds, msg);

				if (Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_SCRIPTMSG, "ZIS", msgTime, statVal, status) == MESSAGE_SUCCESS)
					sts = BBEXTERN_SUCCESS;
			}
			else
				logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Memory Allocation Failure. malloc() failed.");

			free(msgTime);
		}
		else
		{
			if (Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_SCRIPTMSG, "ZIS", msg, statVal, status) == MESSAGE_SUCCESS)
				sts = BBEXTERN_SUCCESS;
		}
	}
	else
		sts = BBEXTERN_SUCCESS;

	if (sts == BBEXTERN_SUCCESS)
	{
		if (!frameworked && logData->logLevel >= LOG_INFO)
			logger->Log(NULL, LOG_LOG, 0, methodDesc, logData, msg);

		sts = logSuccess(methodDesc, frameworked);
	}

	return AutoTerminate(methodDesc, sts);
}

static int SetVerdict(char *methodDesc, char *verdict, char *desc, char *options)
{
	int sts = BBEXTERN_FAILURE;

	logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Started - Verdict:'%s', Desc:'%s', Options:'%s'", verdict, desc, options);	
	
	if (frameworked)
	{
		EnterCriticalSection(&serialisedGatewayCS);

		if (Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_VERDICT, "ZZZ", verdict, desc, options) == MESSAGE_SUCCESS)
		{
			int retries = 0;

			while(sts != BBEXTERN_SUCCESS && retries <= METAGENT_READ_RETRIES)
			{
				if (Message::Read(metagentChannel, NULL, logger, logData, methodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RS_VERDICT, "") == MESSAGE_SUCCESS)
					sts = logSuccess(methodDesc, frameworked);

				if (sts != BBEXTERN_SUCCESS)
				{
					if (retries < METAGENT_READ_RETRIES)
						logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Retrying reading SetVerdict response from Metagent (attempt %d of %d). Previous invalid response could be left-over from an earlier failed Script process.", retries+1, METAGENT_READ_RETRIES);

					retries++;
				}
			}
		}

		LeaveCriticalSection(&serialisedGatewayCS);
	}
	else
		sts = logSuccess(methodDesc, frameworked);

	return AutoTerminate(methodDesc, sts);
}

static int Timer(char *methodDesc, char* name, char* type)
{
	int sts = BBEXTERN_FAILURE;
	char* myMethodDesc = NULL;

	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(name) + strlen(type) + 16));
	sprintf(myMethodDesc, "%s('%s', '%s')\0", methodDesc, name, type);

	logStart(myMethodDesc);

	if (frameworked)
	{
		int typeCode = 0;
		char *trimmedCode = NULL;

		logger->trim(type, &trimmedCode);

		if (_stricmp(trimmedCode, "start") == 0)
			typeCode = BBEXTERN_RQ_TIMER_START;
		else if (_stricmp(trimmedCode, "abort") == 0)
			typeCode = BBEXTERN_RQ_TIMER_ABORT;
		else if (_stricmp(trimmedCode, "finish") == 0)
			typeCode = BBEXTERN_RQ_TIMER_FINISH;
		else if (_stricmp(trimmedCode, "fail") == 0)
			typeCode = BBEXTERN_RQ_TIMER_FAIL;
		else if (_stricmp(trimmedCode, "pause") == 0)
			typeCode = BBEXTERN_RQ_TIMER_PAUSE;
		else if (_stricmp(trimmedCode, "resume") == 0)
			typeCode = BBEXTERN_RQ_TIMER_RESUME;
		else if (_strnicmp(trimmedCode, "start", strlen("start")) == 0)
			typeCode = BBEXTERN_RQ_TIMER_START_DS;

		if (typeCode) 
		{
			BOOL wroteMessage = FALSE;

			if (typeCode == BBEXTERN_RQ_TIMER_FINISH || typeCode == BBEXTERN_RQ_TIMER_FAIL)
				EnterCriticalSection(&serialisedGatewayCS);

			if (typeCode == BBEXTERN_RQ_TIMER_START_DS)
				wroteMessage = Message::Write(metagentChannel, NULL, logger,logData, myMethodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, typeCode, "ZZ", name, trimmedCode + strlen("start")) == MESSAGE_SUCCESS;
			else
				wroteMessage = Message::Write(metagentChannel, NULL, logger,logData, myMethodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, typeCode, "Z", name) == MESSAGE_SUCCESS;

			if (wroteMessage)
			{
				if (typeCode == BBEXTERN_RQ_TIMER_FINISH || typeCode == BBEXTERN_RQ_TIMER_FAIL)
				{
					int timerValue;

					if (Message::Read(metagentChannel, NULL, logger, logData, myMethodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, typeCode, "I", &timerValue) == MESSAGE_SUCCESS)
					{
						sts = timerValue;

						if (logData->logLevel >= LOG_VERBOSE)
							logger->Log(NULL, LOG_VERBOSE, 0, myMethodDesc, logData, "Succeeded. Timer:'%s' %s. Returning Time:%d", name, typeCode == BBEXTERN_RQ_TIMER_FINISH ? "finished" : "failed", sts);
					}
				}
				else
					sts = logSuccess(myMethodDesc, frameworked);
			}

			if (typeCode == BBEXTERN_RQ_TIMER_FINISH || typeCode == BBEXTERN_RQ_TIMER_FAIL)
				LeaveCriticalSection(&serialisedGatewayCS);
		}
		else
			logger->Log(NULL, LOG_ERROR, 0, myMethodDesc, logData, "Unrecognised Scapa Timer type: \"%s\".", trimmedCode);

		free(trimmedCode);
	}
	else
		sts = logSuccess(myMethodDesc, frameworked);

	sts = AutoTerminate(myMethodDesc, sts);

	free(myMethodDesc);

	return sts;
}

static int SetTimerTime(char *methodDesc, char* name, int time, int wait)
{
	int sts = BBEXTERN_FAILURE;
	char *myMethodDesc = NULL;

	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(name) + 48));
	sprintf(myMethodDesc, "%s('%s', %d ms (Wait:%d ms))\0", methodDesc, name, time, wait);

	logStart(myMethodDesc);

	if(frameworked)
	{
		if (Message::Write(metagentChannel, NULL, logger, logData, myMethodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_TIMER_SET, "ZII", name, time, wait) == MESSAGE_SUCCESS)
			sts = logSuccess(myMethodDesc, frameworked);
	}
	else
		sts = logSuccess(myMethodDesc, frameworked);

	sts = AutoTerminate(myMethodDesc, sts);

	free(myMethodDesc);

	return sts;
}

static int SetTimerTimeDS(char *methodDesc, char* name, int time, int wait, char* ds)
{
	int sts = BBEXTERN_FAILURE;
	char *myMethodDesc = NULL;

	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(name) + strlen(ds) + 64));
	sprintf(myMethodDesc, "%s('%s', %d ms (Wait:%d ms), DS:['%s'])\0", methodDesc, name, time, wait, ds);

	logStart(myMethodDesc);

	if(frameworked)
	{
		if (Message::Write(metagentChannel, NULL, logger, logData, myMethodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_TIMER_SET_DS, "ZIIZ", name, time, wait, ds) == MESSAGE_SUCCESS)
			sts = logSuccess(myMethodDesc, frameworked);
	}
	else
		sts = logSuccess(myMethodDesc, frameworked);

	sts = AutoTerminate(myMethodDesc, sts);

	free(myMethodDesc);

	return sts;
}

static int SetTimerClient(char *methodDesc, char* name, char* type)
{
	int sts = BBEXTERN_FAILURE;
	char *myMethodDesc = NULL;

	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(name) + strlen(type) + 16));
	sprintf(myMethodDesc, "%s('%s', '%s')\0", methodDesc, name, type);

	logStart(myMethodDesc);

	if(frameworked)
	{
		if (Message::Write(metagentChannel, NULL, logger, logData, myMethodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_TIMER_CLIENT, "ZZ", name, type) == MESSAGE_SUCCESS)
			sts = logSuccess(myMethodDesc, frameworked);
	}
	else
		sts = logSuccess(myMethodDesc, frameworked);

	sts = AutoTerminate(myMethodDesc, sts);

	free(myMethodDesc);

	return sts;
}

static int Rendezvous(char *methodDesc, short id, int sleep)
{
	int sts = BBEXTERN_FAILURE;
	char *myMethodDesc = NULL;

	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 48));
	sprintf(myMethodDesc, "%s(id:%d, sleep:%dms)\0", methodDesc, id, sleep);

	logStart(myMethodDesc);

	if (frameworked)
	{
		EnterCriticalSection(&serialisedGatewayCS);

		if (Message::Write(metagentChannel, NULL, logger, logData, myMethodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_RENDEZVOUS, "SI", id, sleep) == MESSAGE_SUCCESS)
		{
			int retries = 0;

			while (sts != BBEXTERN_SUCCESS && retries <= METAGENT_READ_RETRIES)
			{
				short returnId = 0;
				char timeout [128];

				sprintf(timeout, "%s (%d ms) + ScapaRendezvous sleep time (%d ms)\0", BBEXTERN_FRMWRK_TIMEOUT_DESC, frameworkTimeout, sleep);

				if (Message::Read(metagentChannel, NULL, logger, logData, myMethodDesc, frameworkTimeout + sleep, timeout, LOG_ERROR, BBEXTERN_RS_RENDEZVOUS, "S", &returnId) == MESSAGE_SUCCESS)
				{
					if (id == returnId)
						sts = logSuccess(myMethodDesc, frameworked);
					else
						logger->Log(NULL, LOG_ERROR, 0, myMethodDesc, logData, "Rendezvous id: %d, returned from Metagent, does not match submitted id: %d.", returnId, id);
				}

				if (sts != BBEXTERN_SUCCESS)
				{
					if (retries < METAGENT_READ_RETRIES)
						logger->Log(NULL, LOG_WARNING, 0, myMethodDesc, logData, "Retrying reading Rendezvous response from Metagent (attempt %d of %d). Previous invalid response could be left-over from an earlier failed Script process.", retries+1, METAGENT_READ_RETRIES);

					retries++;
				}
			}
		}

		LeaveCriticalSection(&serialisedGatewayCS);
	}
	else
	{
		if (sleep)
			Sleep(sleep);
		
		sts = logSuccess(myMethodDesc, frameworked);
	}
	
	sts = AutoTerminate(myMethodDesc, sts);

	free(myMethodDesc);

	return sts;
}

static int Wait(char *methodDesc, int delay)
{
	int sts = BBEXTERN_FAILURE;
	char* myMethodDesc = NULL;

	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 16));
	sprintf(myMethodDesc, "%s(%d ms)\0", methodDesc, delay);

	logStart(myMethodDesc);

	if (frameworked)
	{
		EnterCriticalSection(&serialisedGatewayCS);

		if (Message::Write(metagentChannel, NULL, logger, logData, myMethodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_WAIT, "I", delay) == MESSAGE_SUCCESS)
		{
			char timeoutDesc[128];

			sprintf(timeoutDesc, "%s (%d ms) + ScapaSleep sleep time (%d ms)\0", BBEXTERN_FRMWRK_TIMEOUT_DESC, frameworkTimeout, delay);

			if (Message::Read(metagentChannel, NULL, logger, logData, myMethodDesc, frameworkTimeout + delay, timeoutDesc, LOG_ERROR, BBEXTERN_RS_WAIT, "") == MESSAGE_SUCCESS)
				sts = logSuccess(myMethodDesc, frameworked);
		}

		LeaveCriticalSection(&serialisedGatewayCS);
	}
	else
	{
		if(delay)
			Sleep(delay);

		sts = logSuccess(myMethodDesc, frameworked);
	}

	sts = AutoTerminate(myMethodDesc, sts);

	free(myMethodDesc);

	return sts;
}


static int GetWaitMulti(char *methodDesc)
{
	int sts = 1000;

	logStart(methodDesc);

	if (frameworked)
	{
		EnterCriticalSection(&serialisedGatewayCS);

		if (Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_WAITMULTI, "") == MESSAGE_SUCCESS)
			if (Message::Read(metagentChannel, NULL, logger, logData, methodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RS_WAITMULTI, "I", &sts) == MESSAGE_SUCCESS)
				if (logData->logLevel >= LOG_VERBOSE)
					logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Completed successfully. WaitMultiplier:[%d]", sts);

		LeaveCriticalSection(&serialisedGatewayCS);
	}
	else
		logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Completed successfully (not connected). WaitMultiplier:[%d]", sts);
	
	return AutoTerminate(methodDesc, sts);
}


static int ScreenDump(char *methodDesc, char* fileLocation, char* fileName, char* message)
{
	int sts = BBEXTERN_FAILURE;

	logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Started. Location:'%s', Name:'%s', Msg:'%s'", fileLocation, fileName, message);

	if (frameworked)
	{
		EnterCriticalSection(&serialisedGatewayCS);

		if (Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_SCREENDUMP, "ZZZ", fileLocation, fileName, message) == MESSAGE_SUCCESS)
			if (Message::Read(metagentChannel, NULL, logger, logData, methodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RS_SCREENDUMP, "") == MESSAGE_SUCCESS)
				sts = logSuccess(methodDesc, frameworked);

		LeaveCriticalSection(&serialisedGatewayCS);
	}
	else
		sts = logSuccess(methodDesc, frameworked);

	return AutoTerminate(methodDesc, sts);
}


static int GetState(char *methodDesc)
{
	int sts = BBEXTERN_FAILURE;

	logStart(methodDesc);

	if (frameworked)
	{
		EnterCriticalSection(&serialisedGatewayCS);

		if (Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_GETSTATE, "") == MESSAGE_SUCCESS)
			if (Message::Read(metagentChannel, NULL, logger, logData, methodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RS_GETSTATE, "I", &sts) == MESSAGE_SUCCESS)
				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Completed successfully. State:[%d]", sts);
		
		LeaveCriticalSection(&serialisedGatewayCS);
	}
	else
	{
		sts = BBEXTERN_SUCCESS;
		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Completed successfully (not connected). State:[%d]", sts);
	}
	
	return AutoTerminate(methodDesc, sts);
}


static int SetState(char *methodDesc, int state)
{
	int sts = BBEXTERN_FAILURE;
	char* myMethodDesc = NULL;

	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 16));
	sprintf(myMethodDesc, "%s(%d)\0", methodDesc, state);

	logStart(myMethodDesc);

	if(frameworked)
	{
		if (Message::Write(metagentChannel, NULL, logger, logData, myMethodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_SETSTATE, "I", state) == MESSAGE_SUCCESS)
			sts = logSuccess(myMethodDesc, frameworked);
	}
	else
		sts = logSuccess(myMethodDesc, frameworked);

	sts = AutoTerminate(myMethodDesc, sts);

	free(myMethodDesc);

	return sts;
}

static int GetNamedStateInt(char *methodDesc, char* stateName)
{
	int sts = BBEXTERN_FAILURE;
	char* myMethodDesc = NULL;

	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(stateName) + 8));
	sprintf(myMethodDesc, "%s('%s')\0", methodDesc, stateName);

	logStart(methodDesc);

	if (frameworked)
	{
		EnterCriticalSection(&serialisedGatewayCS);

		if (Message::Write(metagentChannel, NULL, logger, logData, myMethodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_GET_NAMED_STATE_INT, "Z", stateName) == MESSAGE_SUCCESS)
			if (Message::Read(metagentChannel, NULL, logger, logData, myMethodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RS_GET_NAMED_STATE_INT, "I", &sts) == MESSAGE_SUCCESS)
				logger->Log(NULL, LOG_INFO, 0, myMethodDesc, logData, "Completed successfully. Named-State:['%s'=%d]", stateName, sts);
		
		LeaveCriticalSection(&serialisedGatewayCS);
	}
	else
	{
		sts = BBEXTERN_SUCCESS;
		logger->Log(NULL, LOG_INFO, 0, myMethodDesc, logData, "Completed successfully (not connected). Named-State:['%s'=%d]", stateName, sts);
	}

	sts = AutoTerminate(myMethodDesc, sts);

	free(myMethodDesc);
	
	return sts;
}

static int SetNamedStateInt(char *methodDesc, char* stateName, int stateValue)
{
	int sts = BBEXTERN_FAILURE;
	char* myMethodDesc = NULL;

	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(stateName) + 16));
	sprintf(myMethodDesc, "%s('%s'=%d)\0", methodDesc, stateName, stateValue);

	logStart(myMethodDesc);

	if(frameworked)
	{
		if (Message::Write(metagentChannel, NULL, logger, logData, myMethodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_SET_NAMED_STATE_INT, "ZI", stateName, stateValue) == MESSAGE_SUCCESS)
			sts = logSuccess(myMethodDesc, frameworked);
	}
	else
		sts = logSuccess(myMethodDesc, frameworked);

	sts = AutoTerminate(myMethodDesc, sts);

	free(myMethodDesc);

	return sts;
}

static int GetNamedStateStr(char *methodDesc, char* stateName, char* stateValue, int size)
{
	int sts = BBEXTERN_FAILURE;
	char* myMethodDesc = NULL;
	int actualSize = size;

	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(stateName) + 8));
	sprintf(myMethodDesc, "%s('%s')\0", methodDesc, stateName);

	logStart(methodDesc);

	if (frameworked)
	{
		EnterCriticalSection(&serialisedGatewayCS);

		if (Message::Write(metagentChannel, NULL, logger, logData, myMethodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_GET_NAMED_STATE_STR, "Z", stateName) == MESSAGE_SUCCESS)
		{
			char *value = NULL;

			if (Message::Read(metagentChannel, NULL, logger, logData, myMethodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RS_GET_NAMED_STATE_STR, "Z", &value) == MESSAGE_SUCCESS)
			{
				sts = BBEXTERN_SUCCESS;

				memset(stateValue, 0, size);

				actualSize = strlen(value);

				if (actualSize > size)
				{
					memcpy(stateValue, value, size);

					logger->Log(NULL, LOG_WARNING, 0, myMethodDesc, logData, "Completed, but truncated result from actual size:[%d] to specified buffer size:[%d]. Returning value:[%s]", actualSize, size, stateValue);
				}
				else
				{
					memcpy(stateValue, value, actualSize);
					
					logger->Log(NULL, LOG_INFO, 0, myMethodDesc, logData, "Completed Successfully. Returning value:[%s]", stateValue);
				}
			}

			free(value);
		}
		
		LeaveCriticalSection(&serialisedGatewayCS);
	}
	else
	{
		sts = BBEXTERN_SUCCESS;
		
		logger->Log(NULL, LOG_INFO, 0, myMethodDesc, logData, "Completed successfully (not connected). Returning input value:[%s]", stateName);
	}

	sts = AutoTerminate(myMethodDesc, sts);

	free(myMethodDesc);
	
	return actualSize;
}

static int SetNamedStateStr(char *methodDesc, char* stateName, char* stateValue)
{
	int sts = BBEXTERN_FAILURE;
	char* myMethodDesc = NULL;

	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(stateName) + strlen(stateValue) + 16));
	sprintf(myMethodDesc, "%s('%s'='%s')\0", methodDesc, stateName, stateValue);

	logStart(myMethodDesc);

	if(frameworked)
	{
		if (Message::Write(metagentChannel, NULL, logger, logData, myMethodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_SET_NAMED_STATE_STR, "ZZ", stateName, stateValue) == MESSAGE_SUCCESS)
			sts = logSuccess(myMethodDesc, frameworked);
	}
	else
		sts = logSuccess(myMethodDesc, frameworked);

	sts = AutoTerminate(myMethodDesc, sts);

	free(myMethodDesc);

	return sts;
}

static int GetClientHostName(char *methodDesc, char *buffer)
{
	int sts = BBEXTERN_FAILURE;

	if (buffer)
	{
		int bufsize = strlen(buffer);

		if (bufsize > 0)
		{
			char *tmp = NULL;	

			sprintf(buffer, "\0");

			if (logData->logLevel >= LOG_INFO)
				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Started - Result Buffer:'%s' (capacity:%d)", buffer, bufsize);

			if (frameworked)
			{
				EnterCriticalSection(&serialisedGatewayCS);

				if (Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_GETCLIENTHOSTNAME, "") == MESSAGE_SUCCESS)
				{
					Message response;
					BOOL validResponse = FALSE;
					int retries = 0;

					while (!validResponse && retries <= METAGENT_READ_RETRIES)
					{
						if (Message::ReadMessage(metagentChannel, NULL, logger, logData, methodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, &response) == MESSAGE_SUCCESS)
						{
							if(response.GetType() == BBEXTERN_RS_GETCLIENTHOSTNAME)
							{
								validResponse = TRUE;

								if((tmp = (char *)malloc(sizeof(char) * (response.GetLength() + 1))) != NULL)
								{
									sprintf(tmp, "\0");

									response.Unpack("Z", tmp);
								}
								else
									logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "System memory allocation failure. malloc() failed.");
							}
							else
								Message::LogUnexpectedMessageType(logger, logData, methodDesc, response.GetType(), BBEXTERN_RS_GETCLIENTHOSTNAME);
						}

						if (!validResponse)
						{
							if (retries < METAGENT_READ_RETRIES)
								logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Retrying reading GetClientHostName response from Metagent (attempt %d of %d). Previous invalid response could be left-over from an earlier failed Script process.", retries+1, METAGENT_READ_RETRIES);

							retries++;
						}
					}
				}

				LeaveCriticalSection(&serialisedGatewayCS);
			}
			else
			{
				DWORD size = 256;

				if((tmp = (char *)malloc(sizeof(char) * (int)size)) != NULL)
					GetComputerName(tmp, &size);
				else
					logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "System memory allocation failure. malloc() failed.");
			}


			if (tmp && strlen(tmp))
			{
				if(((int)strlen(tmp)) <= (bufsize))
					strcpy(buffer, tmp);
				else
				{
					logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "The length of the returned client host name ('%s') is greater than the length of the buffer that can be safely used, which is %d (the string length of the buffer input value). It will be truncated.", tmp, bufsize);
					strncpy(buffer, tmp, bufsize);
				}

				sts = strlen(buffer);

				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Completed successfully. Set string buffer argument to:\"%s\" and returning string length:[%d]", buffer, sts);
			}

			free(tmp);
		}
		else
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Output buffer argument has length (capacity) zero");
	}
	else
		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Output buffer argument is NULL");

	return AutoTerminate(methodDesc, sts);
}

static int GetClientPID(char *methodDesc)
{
	int sts = BBEXTERN_FAILURE;
	int pid = BBEXTERN_FAILURE;

	logStart(methodDesc);

	if (frameworked)
	{
		EnterCriticalSection(&serialisedGatewayCS);

		if (Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_GETCLIENTPID, "") == MESSAGE_SUCCESS)
			if (Message::Read(metagentChannel, NULL, logger, logData, methodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RS_GETCLIENTPID, "I", &pid) == MESSAGE_SUCCESS)
			{
				sts = BBEXTERN_SUCCESS;
				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Completed successfully. Client PID:[%d]", pid);
			}
		
		LeaveCriticalSection(&serialisedGatewayCS);
	}
	else
	{
		sts = BBEXTERN_SUCCESS;
		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Completed successfully (not connected).");
	}
	
	return sts == BBEXTERN_SUCCESS ? pid : AutoTerminate(methodDesc, sts);
}

static int GetClientAgentID(char *methodDesc)
{
	int sts = BBEXTERN_FAILURE;
	int agentId = BBEXTERN_FAILURE;

	logStart(methodDesc);

	if (frameworked)
	{
		EnterCriticalSection(&serialisedGatewayCS);

		if (Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_GETCLIENTAGENTID, "") == MESSAGE_SUCCESS)
			if (Message::Read(metagentChannel, NULL, logger, logData, methodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RS_GETCLIENTAGENTID, "I", &agentId) == MESSAGE_SUCCESS)
			{
				sts = BBEXTERN_SUCCESS;
				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Completed successfully. Client Agent ID:[%d]", agentId);
			}

		LeaveCriticalSection(&serialisedGatewayCS);
	}
	else
	{
		sts = BBEXTERN_SUCCESS;
		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Completed successfully (not connected).");
	}

	return sts == BBEXTERN_SUCCESS ? agentId : AutoTerminate(methodDesc, sts);
}

static int RunClientCommand(char* methodDesc, char* cmd, BOOL wait, int timeout)
{
	int sts = BBEXTERN_FAILURE;

	logStart(methodDesc);

	if (frameworked)
	{
		EnterCriticalSection(&serialisedGatewayCS);

		if (Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_RUNCLIENTCOMMAND, "ZSI", cmd, wait, timeout) == MESSAGE_SUCCESS)
		{
			char *msg = NULL;
			
			if (Message::Read(metagentChannel, NULL, logger, logData, methodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RS_RUNCLIENTCOMMAND, "Z", &msg) == MESSAGE_SUCCESS)
			{
				if (strlen(msg) == 0)
					sts = logSuccess(methodDesc, frameworked);
				else
					logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "RunClientCommand failed. %s", msg);
			}
			else
				AutoTerminate(methodDesc, sts);

			free(msg);
		}
		else
			AutoTerminate(methodDesc, sts);
		
		LeaveCriticalSection(&serialisedGatewayCS);
	}
	else
		sts = logSuccess(methodDesc, frameworked);
	
	return sts;
}


static int Finish(char *methodDesc, int retVal)
{
	int sts = BBEXTERN_FAILURE;
	char* myMethodDesc = NULL;

	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 48));
	sprintf(myMethodDesc, "%s(%s Code: %d%s)\0", methodDesc, retVal?"Error":"Return", retVal, retVal?"":" (success)");

	logStart(myMethodDesc);

	if(frameworked)
	{
		if (Message::Write(metagentChannel, NULL, logger, logData, myMethodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_FINISH, "I", retVal) == MESSAGE_SUCCESS)
			sts = logSuccess(myMethodDesc, frameworked);

		Sleep(200);

		if (metagentChannel->handle)
		{
			if (CloseHandle(metagentChannel->handle))
				metagentChannel->handle = NULL;
			else
				logger->Log(NULL, LOG_WARNING, GetLastError(), myMethodDesc, logData, "Failed to close handle to Metagent request pipe. System.CloseHandle() failed.");
		}
	}
	else
		sts = logSuccess(myMethodDesc, frameworked);

	sts = AutoTerminate(myMethodDesc, sts);

	free(myMethodDesc);

	return sts;
}

static int Stop(char *methodDesc, int type, char* msg, int retVal)
{
	int sts = BBEXTERN_FAILURE;
	char* myMethodDesc = NULL;

	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 16));
	sprintf(myMethodDesc, "%s(%s Code: %d%s)\0", methodDesc, retVal?"Error":"Return", retVal, retVal?"":" (success)");

	logger->Log(NULL, LOG_INFO, 0, myMethodDesc, logData, "Started - Message:'%s'", msg);

	if(frameworked)
	{
		if (Message::Write(metagentChannel, NULL, logger, logData, myMethodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, type, "ZI", msg, retVal) == MESSAGE_SUCCESS)
			sts = logSuccess(myMethodDesc, frameworked);
	}
	else
		sts = logSuccess(myMethodDesc, frameworked);

	sts = AutoTerminate(myMethodDesc, sts);

	free(myMethodDesc);

	return sts;
}

static int StillRunning(char *methodDesc)
{
	int sts = BBEXTERN_FAILURE; // default value BBEXTERN_FAILURE is non-zero, and should therefore be interpreted as TRUE by calling function

	logStart(methodDesc);

	if(frameworked)
	{
		BOOL connectionOK = TRUE;

		EnterCriticalSection(&serialisedGatewayCS);

		if ((connectionOK = (Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_STILL_RUNNING, "") == MESSAGE_SUCCESS)))
		{
			short stillRunning = 0;
			
			if ((connectionOK = (Message::Read(metagentChannel, NULL, logger, logData, methodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RS_STILL_RUNNING, "S", &stillRunning) == MESSAGE_SUCCESS)))
			{
				sts = stillRunning;
				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Completed successfully. Test Still Running = %d (%s)", sts, sts?"True":"False");
			}
		}

		LeaveCriticalSection(&serialisedGatewayCS);

		if (!connectionOK)
			sts = AutoTerminate(methodDesc, BBEXTERN_FAILURE);
	}
	else
		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Completed successfully (not connected)");

	return sts;
}


static char* scAcceptCmd(char *methodDesc)
{
	logStart(methodDesc);

	if (frameworked)
	{
		EnterCriticalSection(&serialisedGatewayCS);

		if (Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_RUNCMD, "") == MESSAGE_SUCCESS)
			if (Message::Read(metagentChannel, NULL, logger, logData, methodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RS_RUNCMD, "Z", &runCmd) == MESSAGE_SUCCESS)
			{
				LeaveCriticalSection(&serialisedGatewayCS);

				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Completed successfully. Returning Cmd:'%s'", runCmd);

				return runCmd;
			}

		LeaveCriticalSection(&serialisedGatewayCS);
	}
	else
		logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Completed successfully (not connected). Returning Cmd:NULL");

	return NULL;
}

static int scFinishCmd(char *methodDesc, char* finCmd)
{
	int sts = BBEXTERN_FAILURE;

	logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Started - Cmd:'%s'", finCmd);

	if (runCmd)
	{
		free(runCmd);
		runCmd = NULL;
	}

	if(frameworked)
	{
		if (Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_FINCMD, "Z", finCmd) == MESSAGE_SUCCESS)
			sts = logSuccess(methodDesc, frameworked);
	}
	else
		sts = logSuccess(methodDesc, frameworked);

	return AutoTerminate(methodDesc, sts);
}

static int SetScapaLoggingLevel(char *methodDesc, int level)
{
	int sts = BBEXTERN_SUCCESS;
	char* myMethodDesc = NULL;

	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 24));
	sprintf(myMethodDesc, "%s(level: %d)\0", methodDesc, level);

	logStart(myMethodDesc);

	logData->logLevel = level;

	sts = logSuccess(myMethodDesc, frameworked);

	free(myMethodDesc);

	return sts;
}

static int SetFrameworkTimeout(char *methodDesc, int timeout)
{
	int sts = BBEXTERN_SUCCESS;
	char* myMethodDesc = NULL;

	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 16));
	sprintf(myMethodDesc, "%s(%d ms)\0", methodDesc, timeout);

	logStart(myMethodDesc);

	frameworkTimeout = timeout;

	sts = logSuccess(myMethodDesc, frameworked);

	free(myMethodDesc);

	return sts;
}

static int SetAutoTerminate(char *methodDesc, BOOL at)
{
	int sts = BBEXTERN_SUCCESS;
	char* myMethodDesc = NULL;

	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 16));
	sprintf(myMethodDesc, "%s(%s)\0", methodDesc, at?"True":"False");

	logStart(myMethodDesc);

	autoTerminate = at;

	sts = logSuccess(myMethodDesc, frameworked);

	free(myMethodDesc);

	return sts;
}

static int AutoTerminate(char *methodDesc, int sts)
{
	if (sts == BBEXTERN_FAILURE && autoTerminate)
	{
		if (metagentChannel->handle)
		{
			CloseHandle(metagentChannel->handle);
			metagentChannel->handle = NULL;
		}

		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "A Scapa framework error has occured, and bbexternal is configured to auto-terminate. Calling system exit(1).");
		
		exit(1);
	}

	return sts;
}

static int TraceStats(char *methodDesc, char* report, int duration, char* dcType, int sampleIndex)
{
	int sts = BBEXTERN_FAILURE;
	char* myMethodDesc = NULL;

	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(dcType) + 4));
	sprintf(myMethodDesc, "%s(%s)\0", methodDesc, dcType);

	logStart(myMethodDesc);

	if (!frameworked || Message::Write(metagentChannel, NULL, logger, logData, myMethodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_TRACE_STATS, "ZIZI", report, duration, dcType, sampleIndex) == MESSAGE_SUCCESS)
		sts = logSuccess(myMethodDesc, frameworked);

	sts = AutoTerminate(myMethodDesc, sts);

	free(myMethodDesc);

	return sts;

}

static int RegisterCounters(char *methodDesc, char* name, char* instanceReport)
{
	return TraceStats(methodDesc, instanceReport, 0, name, -1);
}

static int RegisterInstances(char *methodDesc, char* name, char* instanceReport)
{
	return TraceStats(methodDesc, instanceReport, -1, name, -1);
}

static int sampleIndex = 0;

static int Sample(char *methodDesc, char* name, char* instanceReport)
{
	return TraceStats(methodDesc, instanceReport, 1000, name, sampleIndex++);
}

static int WinPerfCreateCounter(char *methodDesc, char* perfobj, char* counter, int type)
{
	int sts = BBEXTERN_FAILURE;
	int counterId = BBEXTERN_FAILURE;

	logStart(methodDesc);

	if (frameworked)
	{
		// bbexternal as cache...
		BOOL found = FALSE;
		int objectLen = strlen(perfobj);
		int counterLen = strlen(counter);
		int len = 0;
		char* counterIdPath = (char*)malloc(sizeof(char) * (objectLen + counterLen + 4));

		// Construct our candidate unique counter name from just the specified perfobj and counter value
		memset(counterIdPath, '\\', sizeof(char));
		len++;
		memcpy(counterIdPath + (sizeof(char) * len), perfobj, objectLen * sizeof(char));
		len += objectLen;
		memset(counterIdPath + (sizeof(char) * len), '\\', sizeof(char));
		len++;
		memcpy(counterIdPath + (sizeof(char) * len), counter, counterLen * sizeof(char));
		len += counterLen;
		memset(counterIdPath + (sizeof(char) * len), NULL, sizeof(char));

		counterId = 0;

		// See if the counter is already in our list
		while (!found && counterId < winperfCountersCount)
			if (!(found = (strcmp(counterIdPath, (winperfCounters)[counterId]) == 0)))
				counterId++;

		if (found)
			free(counterIdPath);
		else
		{
			// If the counter name is not found, we add it to our list

			unregisteredCounterExist = TRUE;

			winperfCountersCount = counterId + 1;
			winperfCounters = (char**)realloc(winperfCounters, sizeof(char*) * (winperfCountersCount));	// Extend our list size by one (add a new char* slot)
			(winperfCounters)[counterId] = counterIdPath;										// Set the slot to point to the unique counter name we created earlier

			winperfCounterTypes = (DWORD*)realloc(winperfCounterTypes, (sizeof(DWORD) * (winperfCountersCount)));	// Extend our types list size by one (add a new DWORD slot) 
			(winperfCounterTypes)[counterId] = type;													// Initialise the type to 0

			winperfCounterRegistereds = (BOOL*)realloc(winperfCounterRegistereds, (sizeof(BOOL) * (winperfCountersCount)));	// Extend our registereds list size by one (add a new BOOL slot) 
			(winperfCounterRegistereds)[counterId] = FALSE;													// Initialise the registered to false (not registered)

			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Created new WinPerf Counter:[%s, Type:%d] - ID:[%d]", (winperfCounters)[counterId], (winperfCounterTypes)[counterId], counterId);
		}

		sts = logSuccess(methodDesc, frameworked);
	}
	else
		sts = logSuccess(methodDesc, frameworked);

	return sts == BBEXTERN_SUCCESS ? counterId : AutoTerminate(methodDesc, sts);
}

static int WinPerfCreateInstance(char *methodDesc, char* instance)
{
	int sts = BBEXTERN_FAILURE;
	int instanceId = BBEXTERN_FAILURE;

	logStart(methodDesc);

	if (frameworked)
	{
		// bbexternal as cache...
		BOOL found = FALSE;
		int instanceLen = strlen(instance);
		int len = 0;

		instanceId = 0;

		// See if the counter is already in our list
		while (!found && instanceId < winperfInstancesCount)
			if (!(found = (strcmp(instance, (winperfInstances)[instanceId]) == 0)))
				instanceId++;

		if (!found)
		{
			char* myInstance = (char*)malloc(sizeof(char) * (instanceLen + 1));

			memcpy(myInstance, instance, instanceLen);
			memset(myInstance + instanceLen, 0, 1);

			// If the counter name is not found, we add it to our list

			unregisteredInstancesExist = TRUE;

			winperfInstancesCount = instanceId + 1;
			winperfInstances = (char**)realloc(winperfInstances, sizeof(char*) * (winperfInstancesCount));	// Extend our list size by one (add a new char* slot)
			(winperfInstances)[instanceId] = myInstance;										// Set the slot to point to the unique counter name we created earlier

			winperfInstanceRegistereds = (BOOL*)realloc(winperfInstanceRegistereds, (sizeof(BOOL) * (winperfInstancesCount)));	// Extend our registereds list size by one (add a new BOOL slot) 
			(winperfInstanceRegistereds)[instanceId] = FALSE;													// Initialise the registered to false (not registered)

			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Created new WinPerf Instance:[%s] - ID:[%d]", (winperfInstances)[instanceId], instanceId);
		}

		sts = logSuccess(methodDesc, frameworked);
	}
	else
		sts = logSuccess(methodDesc, frameworked);

	return sts == BBEXTERN_SUCCESS ? instanceId : AutoTerminate(methodDesc, sts);
}

static int WinPerfUpdateCounters(char *methodDesc)
{
	int sts = BBEXTERN_FAILURE;

	logStart(methodDesc);

	if (frameworked)
	{
		// We create up to 2 reports; the counters (and host) report and the instances report, depending on if there's anything new to report, and send them to metagent.

		char* dcType = "WINPERF";
		char* countersReport = NULL;
		int countersReportLen = 0;
		char* instancesReport = NULL;
		int instancesReportLen = 0;

		int len = 0;

		char* logMsg = NULL;
		int logMsgLen = 0;

		BOOL registeredHost = FALSE;
		int registeredCountersCount = 0;
		int registeredInstancesCount = 0;
		int updatedValuesCount = 0;

		logMsg = (char*)realloc(logMsg, (logMsgLen = 11) + 1);
		sprintf(logMsg, "Registered \0");


		// First deal with this host name (it only ever needs to be registered once).
		if (!winperfHostRegistered)
		{
			char* hexHost = NULL;
			DWORD len = MAX_COMPUTERNAME_LENGTH + 1;
			TCHAR tmp[MAX_COMPUTERNAME_LENGTH + 1];

			if (GetComputerName(tmp, &len))
				hexHost = bytesToHex(tmp, len);
			else
				hexHost = bytesToHex("Unknown", 7);

			len = strlen(hexHost);

			countersReport = (char*)realloc(countersReport, (sizeof(char) * (len + 3)));

			sprintf(countersReport, "%s 0\0", hexHost);

			countersReportLen = len + 2;

			free(hexHost);

			winperfHostRegistered = TRUE;

			len = strlen(tmp);
			logMsg = (char*)realloc(logMsg, logMsgLen + len + 16);
			sprintf(logMsg + logMsgLen, "host (%s), \0", tmp);
			logMsgLen += strlen(logMsg + logMsgLen);

			registeredHost = TRUE;
		}


		// Next deal with any unregistered counters (each counter only ever needs to registered once)
		if (unregisteredCounterExist)
		{
			unregisteredCounterExist = FALSE;

			for (int i = 0; i < winperfCountersCount; i++)
			{
				if (!winperfCounterRegistereds[i])
				{
					char* hexCounter = bytesToHex(winperfCounters[i], strlen(winperfCounters[i]));

					len = strlen(hexCounter);

					countersReport = (char*)realloc(countersReport, (sizeof(char) * (countersReportLen + len + 24)));

					if (countersReportLen > 0)
					{
						memset(countersReport + (sizeof(char) * countersReportLen), ';', sizeof(char));
						countersReportLen++;
					}

					memcpy(countersReport + (sizeof(char) * countersReportLen), hexCounter, len);
					countersReportLen += len;

					sprintf(countersReport + (sizeof(char) * countersReportLen), " %lu %d\0", winperfCounterTypes[i], i);

					countersReportLen += strlen(countersReport + (countersReportLen * sizeof(char)));

					free(hexCounter);

					winperfCounterRegistereds[i] = TRUE;
					registeredCountersCount++;
				}
			}
		}
		logMsg = (char*)realloc(logMsg, logMsgLen + 32);
		sprintf(logMsg + logMsgLen, "%d counters, \0", registeredCountersCount);
		logMsgLen += strlen(logMsg + logMsgLen);


		// Next deal with any unregistered instances (each instance only ever needs to registered once)
		if (unregisteredInstancesExist)
		{
			unregisteredInstancesExist = FALSE;

			for (int i = 0; i < winperfInstancesCount; i++)
			{
				if (!winperfInstanceRegistereds[i])
				{
					char* hexInstance = bytesToHex(winperfInstances[i], strlen(winperfInstances[i]));

					len = strlen(hexInstance);

					instancesReport = (char*)realloc(instancesReport, (sizeof(char) * (instancesReportLen + len + 24)));

					if (instancesReportLen > 0)
					{
						memset(instancesReport + (sizeof(char) * instancesReportLen), ';', sizeof(char));
						instancesReportLen++;
					}

					memcpy(instancesReport + (sizeof(char) * instancesReportLen), hexInstance, len);
					instancesReportLen += len;

					sprintf(instancesReport + (sizeof(char) * instancesReportLen), " %d\0", i);

					instancesReportLen += strlen(instancesReport + (instancesReportLen * sizeof(char)));

					free(hexInstance);

					winperfInstanceRegistereds[i] = TRUE;
					registeredInstancesCount++;
				}
			}
		}
		logMsg = (char*)realloc(logMsg, logMsgLen + 32);
		sprintf(logMsg + logMsgLen, "%d instances. \0", registeredInstancesCount);
		logMsgLen += strlen(logMsg + logMsgLen);


		// Finally send our two reports to Metagent, which will send them to the engine, which will send them to the TestController
		if (countersReportLen == 0 || Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_TRACE_STATS, "ZIZI", countersReport, 0, dcType, -1) == MESSAGE_SUCCESS)
		{
			if (countersReportLen > 0)
				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Sent Counters-Report:[%s]", countersReport);

			if (instancesReportLen == 0 || Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_TRACE_STATS, "ZIZI", instancesReport, -1, dcType, -1) == MESSAGE_SUCCESS)
			{
				if (instancesReportLen > 0)
					logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Sent Instances-Report:[%s]", instancesReport);

				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - %s", logMsg);
				sts = BBEXTERN_SUCCESS;
			}
		}

		free(logMsg);
		free(countersReport);
		free(instancesReport);
	}
	else
		sts = logSuccess(methodDesc, frameworked);

	return AutoTerminate(methodDesc, sts);
}

static int WinPerfSetCounterValue(char *methodDesc, int counter, double value)
{
	int sts = BBEXTERN_FAILURE;

	logStart(methodDesc);

	if (frameworked)
	{
		int valueId = 0;

		if (counter < winperfCountersCount)
		{
			BOOL found = FALSE;

			// See if the value is already in our list
			while (!found && valueId < winperfValuesCount)
				if (!(found = (counter == winperfValues[valueId]->counter) && winperfValues[valueId]->instance == -1))
					valueId++;

			if (found)
			{
				// Value is already in our list, so just update it.

				winperfValues[valueId]->value = value;
				winperfValues[valueId]->updated = FALSE;
			}
			else
			{
				// Value not found, we need to create a new one and add it to our list

				WinPerfValue* newVal = (WinPerfValue*)malloc(sizeof(WinPerfValue));
				newVal->counter = counter;
				newVal->instance = -1;
				newVal->value = value;
				newVal->updated = FALSE;

				winperfValuesCount = valueId + 1;
				winperfValues = (WinPerfValue**)realloc(winperfValues, sizeof(WinPerfValue*) * (winperfValuesCount));	// Extend our list size by one (add a new WinPerfValue* slot)
				winperfValues[valueId] = newVal;										// Set the slot to point to the WinPerfValue struct

				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Created new WinPerf Value:[Counter:%d, Instance:%d, Value:%lf] - ID:[%d] - ValuesCount:[%d]", (winperfValues)[valueId]->counter, (winperfValues)[valueId]->instance, (winperfValues)[valueId]->value, valueId, winperfValuesCount);
			}

			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - Value:[Id:%d=%lf] - ID:[%d]", (winperfValues)[valueId]->counter, (winperfValues)[valueId]->value, valueId);
			
			sts = BBEXTERN_SUCCESS;
		}
		else
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Failed - Counter ID:[%d] does not exist", counter);
	}
	else
		sts = logSuccess(methodDesc, frameworked);

	return AutoTerminate(methodDesc, sts);
}

static int WinPerfSetInstanceValue(char *methodDesc, int counter, int instance, double value)
{
	int sts = BBEXTERN_FAILURE;

	logStart(methodDesc);

	if (frameworked)
	{
		int valueId = 0;
		BOOL validCounter = counter < winperfCountersCount && instance < winperfInstancesCount;

		if (validCounter)
		{
			BOOL found = FALSE;

			// See if the value is already in our list
			while (!found && valueId < winperfValuesCount)
				if (!(found = (counter == winperfValues[valueId]->counter) && instance == winperfValues[valueId]->instance))
					valueId++;

			if (found)
			{
				// Value is already in our list, so just update it.

				winperfValues[valueId]->value = value;
				winperfValues[valueId]->updated = FALSE;
			}
			else
			{
				// Value not found, we need to create a new one and add it to our list

				WinPerfValue* newVal = (WinPerfValue*)malloc(sizeof(WinPerfValue));
				newVal->counter = counter;
				newVal->instance = instance;
				newVal->value = value;
				newVal->updated = FALSE;

				winperfValuesCount = valueId + 1;
				winperfValues = (WinPerfValue**)realloc(winperfValues, sizeof(WinPerfValue*) * (winperfValuesCount));	// Extend our list size by one (add a new WinPerfValue* slot)
				winperfValues[valueId] = newVal;										// Set the slot to point to the WinPerfValue struct

				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Created new WinPerf Value:[Counter:%d, Instance:%d, Value:%lf] - ID:[%d] - ValuesCount:[%d]", (winperfValues)[valueId]->counter, (winperfValues)[valueId]->instance, (winperfValues)[valueId]->value, valueId, winperfValuesCount);
			}

			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - Value:[Id:%d(%d)=%lf] - ID:[%d]", (winperfValues)[valueId]->counter, (winperfValues)[valueId]->instance, (winperfValues)[valueId]->value, valueId);
			sts = BBEXTERN_SUCCESS;
		}
		else if (counter < winperfCountersCount)
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Failed - Counter ID:[%d] does not exist", counter);
		else
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Failed - Instance ID:[%d] does not exist", instance);
	}
	else
		sts = logSuccess(methodDesc, frameworked);

	return AutoTerminate(methodDesc, sts);
}

static int WinPerfSampleValues(char *methodDesc)
{
	int sts = BBEXTERN_FAILURE;

	logStart(methodDesc);

	if (frameworked)
	{
		char* dcType = "WINPERF";
		char* report = NULL;
		int reportLen = 0;
		int sampledValuesCount = 0;
		long duration = 1;
		char valueString[64];
		double value = 0;

		for (int i = 0; i < winperfValuesCount; i++)
		{
			//logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Value#%d - CounterId:[%d] InstanceId:[%d] Value:[%lf] Updated:[%s]", i, (winperfValues)[i]->counter, (winperfValues)[i]->instance, (winperfValues)[i]->value, (winperfValues)[i]->updated ? "true" : "false");

			if (!winperfValues[i]->updated)
			{
				// First create a string version of the value and remove any unnecessary zeros after the decimal point (caused by using sprintf(%lf))

				int valueLen = 0;

				value = winperfValues[i]->value;

				if (value == (long)value)
				{
					sprintf(valueString, "%ld\0", (long)value);
					valueLen = strlen(valueString);
				}
				else
				{
					sprintf(valueString, "%lf\0", value);
					valueLen = strlen(valueString);

					while (valueLen > 2 && valueString[valueLen - 1] == '0' && valueString[valueLen - 2] != '.' && valueString[valueLen - 2] != ',')
					{
						valueString[valueLen - 1] = 0;
						valueLen--;
					}
				}

				report = (char*)realloc(report, reportLen + valueLen + 16);

				if (reportLen > 0)
				{
					memset(report + reportLen, ';', 1);
					reportLen++;
				}

				if (winperfValues[i]->instance < 0)
					sprintf(report + reportLen, "%d %s\0", winperfValues[i]->counter, valueString);
				else
					sprintf(report + reportLen, "%d(%d) %s\0", winperfValues[i]->counter, winperfValues[i]->instance, valueString);

				reportLen += strlen(report + reportLen);

				winperfValues[i]->updated = TRUE;
				sampledValuesCount++;
			}
		}

		if (reportLen == 0 || Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_TRACE_STATS, "ZIZI", report, (int)duration, dcType, samplesCount++) == MESSAGE_SUCCESS)
		{
			if (reportLen > 0)
				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Sent Values-Report:[%s]", report);

			sts = logSuccess(methodDesc, frameworked);
		}

		free(report);
	}
	else
		sts = logSuccess(methodDesc, frameworked);

	return AutoTerminate(methodDesc, sts);
}

static int CreateTransportAgent(char* methodDesc)
{
	int sts = BBEXTERN_FAILURE;
	int transportAgentId = BBEXTERN_FAILURE;

	logStart(methodDesc);

	if (frameworked)
	{
		EnterCriticalSection(&serialisedGatewayCS);

		if (Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_CREATE_TRANSPORT_AGENT, "") == MESSAGE_SUCCESS)
			if (Message::Read(metagentChannel, NULL, logger, logData, methodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RS_CREATE_TRANSPORT_AGENT, "I", &transportAgentId) == MESSAGE_SUCCESS)
			{
				if (transportAgentId >= 0)
				{
					logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Completed successfully - TransportAgent#%d created.", transportAgentId);
					sts = BBEXTERN_SUCCESS;
				}
			}

		LeaveCriticalSection(&serialisedGatewayCS);
	}
	else
		sts = logSuccess(methodDesc, frameworked);

	return sts == BBEXTERN_SUCCESS ? transportAgentId : AutoTerminate(methodDesc, sts);
}

static int TransportAgentSetProperty(char* methodDesc, int id, char* propName, char* propValue)
{
	int sts = BBEXTERN_FAILURE;

	logStart(methodDesc);

	if (frameworked)
	{
		BOOL success = FALSE;

		EnterCriticalSection(&serialisedGatewayCS);

		if (Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_TRANSPORT_AGENT_SET_PROPERTY, "IZZ", id, propName, propValue) == MESSAGE_SUCCESS)
			if (Message::Read(metagentChannel, NULL, logger, logData, methodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RS_TRANSPORT_AGENT_SET_PROPERTY, "I", &success) == MESSAGE_SUCCESS)
			{
				if (success)
				{
					logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Completed successfully - TransportAgent#%d - '%s'='%s'.", id, propName, propValue);
					sts = BBEXTERN_SUCCESS;
				}
				else
					logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Failed.");
			}

		LeaveCriticalSection(&serialisedGatewayCS);
	}
	else
		sts = logSuccess(methodDesc, frameworked);

	return AutoTerminate(methodDesc, sts);
}

static int StartTransportAgent(char* methodDesc, int id, int port)
{
	int sts = BBEXTERN_FAILURE;

	logStart(methodDesc);

	if (frameworked)
	{
		EnterCriticalSection(&serialisedGatewayCS);

		if (Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_START_TRANSPORT_LISTENER, "II", id, port) == MESSAGE_SUCCESS)
			if (Message::Read(metagentChannel, NULL, logger, logData, methodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RS_START_TRANSPORT_LISTENER, "I", &port) == MESSAGE_SUCCESS)
			{
				if (port)
				{
					logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Completed successfully - TransportAgent#%d started (listening on port %d).", id, port);
					sts = BBEXTERN_SUCCESS;
				}
				else
					logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Failed.");
			}

		LeaveCriticalSection(&serialisedGatewayCS);
	}
	else
		sts = logSuccess(methodDesc, frameworked);

	AutoTerminate(methodDesc, sts);

	return sts == BBEXTERN_SUCCESS ? port : BBEXTERN_FAILURE;
}

static int StopTransportAgent(char* methodDesc, int id)
{
	int sts = BBEXTERN_FAILURE;

	logStart(methodDesc);

	if (frameworked)
	{
		EnterCriticalSection(&serialisedGatewayCS);

		if (Message::Write(metagentChannel, NULL, logger, logData, methodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_STOP_TRANSPORT_LISTENER, "I", id) == MESSAGE_SUCCESS)
			if (Message::Read(metagentChannel, NULL, logger, logData, methodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RS_STOP_TRANSPORT_LISTENER, "") == MESSAGE_SUCCESS)
			{
				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Completed successfully - TransportAgent#%d stopped (and destroyed).", id);
				sts = BBEXTERN_SUCCESS;
			}

		LeaveCriticalSection(&serialisedGatewayCS);
	}
	else
		sts = logSuccess(methodDesc, frameworked);

	return AutoTerminate(methodDesc, sts);
}

static int Decrypt(char *methodDesc, char* key, char* encrypted, char* decrypted, int size)
{
	int sts = BBEXTERN_FAILURE;
	char* myMethodDesc = NULL;
	int actualSize = size;

	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(encrypted) + 8));
	sprintf(myMethodDesc, "%s('%s')\0", methodDesc, encrypted);

	logStart(methodDesc);

	memset(decrypted, 0, size);

	if (frameworked)
	{
		EnterCriticalSection(&serialisedGatewayCS);

		if (Message::Write(metagentChannel, NULL, logger, logData, myMethodDesc, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RQ_DECRYPT, "ZZ", key, encrypted) == MESSAGE_SUCCESS)
		{
			char *value = NULL;
			char *errMsg = NULL;

			if (Message::Read(metagentChannel, NULL, logger, logData, myMethodDesc, frameworkTimeout, BBEXTERN_FRMWRK_TIMEOUT_DESC, LOG_ERROR, BBEXTERN_RS_DECRYPT, "ZZ", &value, &errMsg) == MESSAGE_SUCCESS)
			{
				if (errMsg == NULL || strcmp(errMsg, "") == 0)
				{
					sts = BBEXTERN_SUCCESS;

					actualSize = strlen(value);

					if (actualSize > size)
					{
						memcpy(decrypted, value, size);

						logger->Log(NULL, LOG_WARNING, 0, myMethodDesc, logData, "Completed, but truncated result from actual size:[%d] to specified buffer size:[%d]. Returning truncated decrypted value", actualSize, size);
					}
					else
					{
						memcpy(decrypted, value, actualSize);

						logger->Log(NULL, LOG_INFO, 0, myMethodDesc, logData, "Completed Successfully. Returning decrypted value");
					}
				}
				else
					logger->Log(NULL, LOG_ERROR, 0, myMethodDesc, logData, "Decryption Failed - %s", errMsg);
			}

			free(value);
		}

		LeaveCriticalSection(&serialisedGatewayCS);
	}
	else
	{
		sts = BBEXTERN_SUCCESS;

		memcpy(decrypted, encrypted, size);

		logger->Log(NULL, LOG_INFO, 0, myMethodDesc, logData, "Completed successfully (not connected). Returning input value:[%s]", decrypted);
	}

	sts = AutoTerminate(myMethodDesc, sts);

	free(myMethodDesc);

	return actualSize;
}

static void logStart(char *methodDesc)
{
	logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Started");
}

static int logSuccess(char *methodDesc, BOOL connected)
{
	logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Completed successfully%s.", connected?"":" (not connected)");

	return BBEXTERN_SUCCESS;
}

extern "C" __declspec(dllexport) int __cdecl ScapaStart(void)
{
	return Start("ScapaStart");
}

extern "C" __declspec(dllexport) int __stdcall StdScapaStart(void)
{
	return Start("StdScapaStart");
}

extern "C" __declspec(dllexport) int __cdecl ScapaAutoBeginLoop(void)
{
	return BeginLoop("ScapaAutoBeginLoop", BBEXTERN_RQ_AUTOBEGINLOOP);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaAutoBeginLoop(void)
{
	return BeginLoop("StdScapaAutoBeginLoop", BBEXTERN_RQ_AUTOBEGINLOOP);
}

extern "C" __declspec(dllexport) int __cdecl ScapaAutoEndLoop(int retVal)
{
	return AutoEndLoop("ScapaAutoEndLoop", retVal);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaAutoEndLoop(int retVal)
{
	return AutoEndLoop("StdScapaAutoEndLoop", retVal);
}

extern "C" int __cdecl ScapaBeginLoop(void)
{
	return BeginLoop("ScapaBeginLoop", BBEXTERN_RQ_BEGINLOOP);
}

extern "C" int __stdcall StdScapaBeginLoop(void)
{
	return BeginLoop("StdScapaBeginLoop", BBEXTERN_RQ_BEGINLOOP);
}

extern "C" int __cdecl ScapaEndLoop(void)
{
	return EndLoop("ScapaEndLoop");
}

extern "C" int __stdcall StdScapaEndLoop()
{
	return EndLoop("StdScapaEndLoop");
}

extern "C" __declspec(dllexport) int __cdecl ScapaGetString(char *sample, char *string, int sz)
{
	return GetString("ScapaGetString", sample, NULL, NULL, string, sz, FALSE);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaGetString(char *sample, char *string, int sz)
{
	return GetString("StdScapaGetString", sample, NULL, NULL, string, sz, FALSE);
}

extern "C" __declspec(dllexport) int __cdecl ScapaGetLocalString(char *sample, char *group, char *param, char *string, int sz)
{
	return GetString("ScapaGetLocalString", sample, group, param, string, sz, TRUE);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaGetLocalString(char *sample, char *group, char *param, char *string, int sz)
{
	return GetString("StdScapaGetLocalString", sample, group, param, string, sz, TRUE);
}

extern "C" __declspec(dllexport) int __cdecl ScapaMsg(char* msg)
{
	return ScriptMsg("ScapaMsg", msg, 0, FALSE, FALSE);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaMsg(char* msg)
{
	return ScriptMsg ("StdScapaMsg", msg, 0, FALSE, FALSE);
}

extern "C" __declspec(dllexport) int __cdecl ScapaMsgStatus(char* msg, int statVal)
{
	return ScriptMsg ("ScapaMsgStatus", msg, statVal, FALSE, TRUE);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaMsgStatus(char* msg, int statVal)
{
	return ScriptMsg ("StdScapaMsgStatus", msg, statVal, FALSE, TRUE);
}

extern "C" __declspec(dllexport) int __cdecl ScapaMsg2(char* msg)
{
	return ScriptMsg("ScapaMsg2", msg, 100, TRUE, FALSE);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaMsg2(char* msg)
{
	return ScriptMsg ("StdScapaMsg2", msg, 100, TRUE, FALSE);
}

extern "C" __declspec(dllexport) int __cdecl ScapaMsg2Status(char* msg, int statVal)
{
	return ScriptMsg ("ScapaMsg2Status", msg, statVal+100, TRUE, TRUE);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaMsg2Status(char* msg, int statVal)
{
	return ScriptMsg ("StdScapaMsg2Status", msg, statVal+100, TRUE, TRUE);
}

extern "C" __declspec(dllexport) int __cdecl ScapaSetVerdict(char *verdict, char *desc, char *options)
{
	return SetVerdict ("ScapaSetVerdict", verdict, desc, options);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaSetVerdict(char *verdict, char *desc, char *options)
{
	return SetVerdict ("StdScapaSetVerdict", verdict, desc, options);
}

extern "C" __declspec(dllexport) int __cdecl ScapaTimer(char* name, char* type)
{
	return Timer("ScapaTimer", name, type);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaTimer(char* name, char* type)
{
	return Timer ("StdScapaTimer", name, type);
}

extern "C" __declspec(dllexport) int __cdecl ScapaTimerClient(char* name, char* type)
{
	return SetTimerClient("ScapaTimerClient", name, type);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaTimerClient(char* name, char* type)
{
	return SetTimerClient("StdScapaTimerClient", name, type);
}

extern "C" __declspec(dllexport) int __cdecl ScapaSetTimer(char* name, int time, int wait)
{
	return SetTimerTime("ScapaSetTimer", name, time, wait);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaSetTimer(char* name, int time, int wait)
{
	return SetTimerTime("StdScapaSetTimer", name, time, wait);
}

extern "C" __declspec(dllexport) int __cdecl ScapaSetTimerDS(char* name, int time, int wait, char* ds)
{
	return SetTimerTimeDS("ScapaSetTimerDS", name, time, wait, ds);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaSetTimerDS(char* name, int time, int wait, char* ds)
{
	return SetTimerTimeDS("StdScapaSetTimerDS", name, time, wait, ds);
}

extern "C" __declspec(dllexport) int __cdecl ScapaRendezvous(short id, int sleep)
{
	return Rendezvous("ScapaRendezvous", id, sleep);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaRendezvous(short id, int sleep)
{
	return Rendezvous("StdScapaRendezvous", id, sleep);
}

extern "C" __declspec(dllexport) int __cdecl ScapaSleep(int delay)
{
	return Wait ("ScapaSleep", delay);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaSleep(int delay)
{
	return Wait ("StdScapaSleep", delay);
}

extern "C" __declspec(dllexport) int __cdecl ScapaGetWaitMulti(void)
{
	return GetWaitMulti("ScapaGetWaitMulti");
}

extern "C" __declspec(dllexport) int __stdcall StdScapaGetWaitMulti(void)
{
	return GetWaitMulti("StdScapaGetWaitMulti");
}

extern "C" __declspec(dllexport) int __cdecl ScapaScreenDump(char* fileLocation, char* fileName, char* message)
{
	return ScreenDump("ScapaScreenDump", fileLocation, fileName, message);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaScreenDump(char* fileLocation, char* fileName, char* message)
{
	return ScreenDump("StdScapaScreenDump", fileLocation, fileName, message);
}

extern "C" __declspec(dllexport) int __cdecl ScapaGetState()
{
	return GetState("ScapaGetState");
}

extern "C" __declspec(dllexport) int __stdcall StdScapaGetState()
{
	return GetState("StdScapaGetState");
}

extern "C" __declspec(dllexport) int __cdecl ScapaSetState(int state)
{
	return SetState("ScapaSetState", state);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaSetState(int state)
{
	return SetState("StdScapaSetState", state);
}

extern "C" __declspec(dllexport) int __cdecl ScapaGetNamedStateInt(char* stateName)
{
	return GetNamedStateInt("ScapaGetNamedStateInt", stateName);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaGetNamedStateInt(char* stateName)
{
	return GetNamedStateInt("StdScapaGetNamedStateInt", stateName);
}

extern "C" __declspec(dllexport) int __cdecl ScapaSetNamedStateInt(char* stateName, int stateValue)
{
	return SetNamedStateInt("ScapaSetNamedStateInt", stateName, stateValue);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaSetNamedStateInt(char* stateName, int stateValue)
{
	return SetNamedStateInt("StdScapaSetNamedStateInt", stateName, stateValue);
}

extern "C" __declspec(dllexport) int __cdecl ScapaGetNamedStateStr(char* stateName, char* stateValue, int size)
{
	return GetNamedStateStr("ScapaGetNamedStateStr", stateName, stateValue, size);
}

extern "C" __declspec(dllexport) int __cdecl StdScapaGetNamedStateStr(char* stateName, char* stateValue, int size)
{
	return GetNamedStateStr("StdScapaGetNamedStateStr", stateName, stateValue, size);
}

extern "C" __declspec(dllexport) int __cdecl ScapaSetNamedStateStr(char* stateName, char* stateValue)
{
	return SetNamedStateStr("ScapaSetNamedStateStr", stateName, stateValue);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaSetNamedStateStr(char* stateName, char* stateValue)
{
	return SetNamedStateStr("StdScapaSetNamedStateStr", stateName, stateValue);
}

extern "C" __declspec(dllexport) int __cdecl ScapaGetClientHostName(char* string)
{
	return GetClientHostName("ScapaGetClientHostName", string);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaGetClientHostName(char* string)
{
	return GetClientHostName("StdScapaGetClientHostName", string);
}

extern "C" __declspec(dllexport) int __cdecl ScapaGetClientPID()
{
	return GetClientPID("ScapaGetClientPID");
}

extern "C" __declspec(dllexport) int __stdcall StdScapaGetClientPID()
{
	return GetClientPID("StdScapaGetClientPID");
}

extern "C" __declspec(dllexport) int __cdecl ScapaGetClientAgentID()
{
	return GetClientAgentID("ScapaGetClientAgentID");
}

extern "C" __declspec(dllexport) int __stdcall StdScapaGetClientAgentID()
{
	return GetClientAgentID("StdScapaGetClientAgentID");
}

extern "C" __declspec(dllexport) int __cdecl ScapaRunClientCommand(char* cmd, BOOL wait, int timeout)
{
	return RunClientCommand("ScapaRunClientCommand", cmd, wait, timeout);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaRunClientCommand(char* cmd, BOOL wait, int timeout)
{
	return RunClientCommand("StdScapaRunClientCommand", cmd, wait, timeout);
}

extern "C" __declspec(dllexport) int __cdecl ScapaFinish(int retVal)
{
	return Finish("ScapaFinish", retVal);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaFinish(int retVal)
{
	return Finish("StdScapaFinish", retVal);
}

extern "C" __declspec(dllexport) int __cdecl ScapaStopScript(char* msg, int retVal)
{
	return Stop("ScapaStopScript", BBEXTERN_RQ_STOP_SCRIPT, msg, retVal);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaStopScript(char* msg, int retVal)
{
	return Stop("StdScapaStopScript", BBEXTERN_RQ_STOP_SCRIPT, msg, retVal);
}

extern "C" __declspec(dllexport) int __cdecl ScapaStopTest(char* msg, int retVal)
{
	return Stop("ScapaStopTest", BBEXTERN_RQ_STOP_TEST, msg, retVal);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaStopTest(char* msg, int retVal)
{
	return Stop("StdScapaStopTest", BBEXTERN_RQ_STOP_TEST, msg, retVal);
}

extern "C" __declspec(dllexport) char* __cdecl AcceptCmd(void)
{
	return scAcceptCmd("AcceptCmd");
}

extern "C" __declspec(dllexport) char* __stdcall StdAcceptCmd(void)
{
	return scAcceptCmd("StdAcceptCmd");
}

extern "C" __declspec(dllexport) int __cdecl FinishCmd(char* finCmd)
{
	return scFinishCmd("FinishCmd", finCmd);
}

extern "C" __declspec(dllexport) int __stdcall StdFinishCmd(char* finCmd)
{
	return scFinishCmd("StdFinishCmd", finCmd);
}

extern "C" __declspec(dllexport) int __cdecl ScapaLogging(int level)
{
	return SetScapaLoggingLevel("ScapaLogging", level);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaLogging(int level)
{
	return SetScapaLoggingLevel("StdScapaLogging", level);
}

extern "C" __declspec(dllexport) int __cdecl ScapaStillRunning()
{
	return StillRunning("ScapaStillRunning");
}

extern "C" __declspec(dllexport) int __stdcall StdScapaStillRunning()
{
	return StillRunning("StdScapaStillRunning");
}

extern "C" __declspec(dllexport) int __cdecl ScapaSetAutoTerminate(BOOL autoTerminate)
{
	return SetAutoTerminate("ScapaSetAutoTerminate", autoTerminate);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaSetAutoTerminate(BOOL autoTerminate)
{
	return SetAutoTerminate("StdScapaSetAutoTerminate", autoTerminate);
}

extern "C" __declspec(dllexport) int __cdecl ScapaSetTimeout(int timeout)
{
	return SetFrameworkTimeout("ScapaSetTimeout", timeout);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaSetTimeout(int timeout)
{
	return SetFrameworkTimeout("StdScapaSetTimeout", timeout);
}


/*
These 'ScapaDC' functions allow direct winperf reporting to the TestController.
Our winperf reporting format is not public so these functions are not public.

extern "C" int __cdecl ScapaDCRegisterCounters(char* name, char* report)
{
	return RegisterCounters("ScapaDCRegisterCounters", name, report);
}

extern "C" int __stdcall StdScapaDCRegisterCounters(char* name, char* report)
{
	return RegisterCounters("StdScapaDCRegisterCounters", name, report);
}

extern "C" int __cdecl ScapaDCRegisterInstances(char* name, char* report)
{
	return RegisterInstances("ScapaDCRegisterInstances", name, report);
}

extern "C" int __stdcall StdScapaDCRegisterInstances(char* name, char* report)
{
	return RegisterInstances("StdScapaDCRegisterInstances", name, report);
}

extern "C" int __cdecl ScapaDCSample(char* name, char* report)
{
	return Sample("ScapaDCSmple", name, report);
}

extern "C" int __stdcall StdScapaDCSample(char* name, char* report)
{
	return Sample("StdScapaDCSample", name, report);
}
*/

/*
	'ScapaWinPerf' functions provide managed winperf reporting to the TestController
*/
extern "C" __declspec(dllexport) int __cdecl ScapaWinPerfCreateCounter(char* perfobj, char* counter, int type)
{
	return WinPerfCreateCounter("ScapaWinPerfCreateCounter", perfobj, counter, type);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaWinPerfCreateCounter(char* perfobj, char* counter, int type)
{
	return WinPerfCreateCounter("StdScapaWinPerfCreateCounter", perfobj, counter, type);
}

extern "C" __declspec(dllexport) int __cdecl ScapaWinPerfCreateInstance(char* instance)
{
	return WinPerfCreateInstance("ScapaWinPerfCreateInstance", instance);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaWinPerfCreateInstance(char* instance)
{
	return WinPerfCreateInstance("StdScapaWinPerfCreateInstance", instance);
}

extern "C" __declspec(dllexport) int __cdecl ScapaWinPerfUpdateCounters()
{
	return WinPerfUpdateCounters("ScapaWinPerfUpdateCounters");
}

extern "C" __declspec(dllexport) int __stdcall StdScapaWinPerfUpdateCounters()
{
	return WinPerfUpdateCounters("StdScapaWinPerfUpdateCounters");
}

extern "C" __declspec(dllexport) int __cdecl ScapaWinPerfSetCounterValue(int counter, double value)
{
	return WinPerfSetCounterValue("ScapaWinPerfSetCounterValue", counter, value);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaWinPerfSetCounterValue(int counter, double value)
{
	return WinPerfSetCounterValue("StdScapaWinPerfSetCounterValue", counter, value);
}

extern "C" __declspec(dllexport) int __cdecl ScapaWinPerfSetInstanceValue(int counter, int instance, double value)
{
	return WinPerfSetInstanceValue("ScapaWinPerfSetInstanceValue", counter, instance, value);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaWinPerfSetInstanceValue(int counter, int instance, double value)
{
	return WinPerfSetInstanceValue("StdScapaWinPerfSetInstanceValue", counter, instance, value);
}

extern "C" __declspec(dllexport) int __cdecl ScapaWinPerfSampleValues()
{
	return WinPerfSampleValues("ScapaWinPerfSampleValues");
}

extern "C" __declspec(dllexport) int __stdcall StdScapaWinPerfSampleValues()
{
	return WinPerfSampleValues("StdScapaWinPerfSampleValues");
}

/*
	'ScapaTransportAgent' function provide control over a data transport agent.
	The agent blindly 'transports' whatever data it reads off an arbitrary socket to the TestController
*/
extern "C" __declspec(dllexport) int __cdecl ScapaCreateTransportAgent()
{
	return CreateTransportAgent("ScapaCreateTransportAgent");
}

extern "C" __declspec(dllexport) int __stdcall StdScapaCreateTransportAgent()
{
	return CreateTransportAgent("StdScapaCreateTransportAgent");
}

extern "C" __declspec(dllexport) int __cdecl ScapaTransportAgentSetProperty(int id, char* propName, char* propValue)
{
	return TransportAgentSetProperty("ScapaTransportAgentSetProperty", id, propName, propValue);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaTransportAgentSetProperty(int id, char* propName, char* propValue)
{
	return TransportAgentSetProperty("StdScapaTransportAgentSetProperty", id, propName, propValue);
}

extern "C" __declspec(dllexport) int __cdecl ScapaStartTransportAgent(int id, int port)
{
	return StartTransportAgent("ScapaStartTransportAgent", id, port);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaStartTransportAgent(int id, int port)
{
	return StartTransportAgent("StdScapaStartTransportAgent", id, port);
}

extern "C" __declspec(dllexport) int __cdecl ScapaStopTransportAgent(int id)
{
	return StopTransportAgent("ScapaStopTransportAgent", id);
}

extern "C" __declspec(dllexport) int __stdcall StdScapaStopTransportAgent(int id)
{
	return StopTransportAgent("StdScapaStopTransportAgent", id);
}

extern "C" __declspec(dllexport) int __cdecl ScapaDecrypt(char* key, char* encrypted, char* decrypted, int size)
{
	return Decrypt("ScapaDecrypt", key, encrypted, decrypted, size);
}

extern "C" __declspec(dllexport) int __cdecl StdScapaDecrypt(char* key, char* encrypted, char* decrypted, int size)
{
	return Decrypt("StdScapaDecrypt", key, encrypted, decrypted, size);
}


//JNI functions
/*
 *
 * Class:     com_scapatech_bbexternal_BBexternal
 * Method:    Start
 * Signature: ()I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_Start(JNIEnv * env, jclass)
{ 
	return Start("JStart");
}

/*
 * Class:     com_scapatech_bbexternal_BBexternal
 * Method:    AutoBeginLoop
 * Signature: ()I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_AutoBeginLoop(JNIEnv * env, jclass)
{
	return BeginLoop("JAutoBeginLoop", BBEXTERN_RQ_AUTOBEGINLOOP);
}

/*
 * Class:     com_scapatech_bbexternal_BBexternal
 * Method:    AutoEndLoop
 * Signature: (I)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_AutoEndLoop(JNIEnv * env, jclass, jint jRetVal)
{
	int retVal = jRetVal;
	return AutoEndLoop("JAutoEndLoop", retVal);
}

/*
 * Class:     com_scapatech_bbexternal_BBexternal
 * Method:    GetLocalString
 * Signature: (Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)I
 */
JNIEXPORT jstring JNICALL Java_com_scapatech_bbexternal_BBexternal_GetLocalString(JNIEnv * env, jclass, jstring jSample, jstring jGroup, jstring jParam, jstring jString, jint jSz)
{
	char* sample = (char*)env->GetStringUTFChars(jSample, 0);
	char* group = (char*)env->GetStringUTFChars(jGroup, 0);
	char* param = (char*)env->GetStringUTFChars(jParam, 0);
	char* string = (char*)env->GetStringUTFChars(jString, 0);

	int sz= jSz;

	if (GetString ("JGetLocalString", sample, group, param, string, sz, TRUE) == -1)
	{
		jString = env->NewStringUTF("");
	}
	else
	{
		jString = env->NewStringUTF(string);
	}

	env->ReleaseStringUTFChars(jSample, sample);
	env->ReleaseStringUTFChars(jGroup, group);
	env->ReleaseStringUTFChars(jParam, param);
	env->ReleaseStringUTFChars(jString, string);

	return jString;
}

/*
 * Class:     com_scapatech_bbexternal_BBexternal
 * Method:    ScriptMsg
 * Signature: (Ljava/lang/String;II)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_ScriptMsg(JNIEnv * env, jclass, jstring jMsg, jint jStatVal, jint jTime)
{
	char* msg = (char*)env->GetStringUTFChars(jMsg, 0);
	int statVal = jStatVal;
	int time = jTime;

	int sm = ScriptMsg("JScriptMsg", msg, statVal, time, TRUE);
	
	env->ReleaseStringUTFChars(jMsg, msg);

	return sm;
}

/*
 * Class:     com_scapatech_bbexternal_BBexternal
 * Method:    SetVerdict
 * Signature: (I)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_SetVerdict(JNIEnv * env, jclass, jstring jVerdict, jstring jDesc, jstring jOptions)
{
	char* verdict = (char*)env->GetStringUTFChars(jVerdict, 0);
	char* desc = (char*)env->GetStringUTFChars(jDesc, 0);
	char* options = (char*)env->GetStringUTFChars(jOptions, 0);

	int sVerdict = SetVerdict("JSetVerdict", verdict, desc, options);

	env->ReleaseStringUTFChars(jVerdict, verdict);
	env->ReleaseStringUTFChars(jDesc, desc);
	env->ReleaseStringUTFChars(jOptions, options);

	return sVerdict;
}

/*
 * Class:     com_scapatech_bbexternal_BBexternal
 * Method:    SetTimer
 * Signature: (Ljava/lang/String;Ljava/lang/String;)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_SetTimer(JNIEnv * env, jclass, jstring jName, jstring jType)
{
	char* name = (char*)env->GetStringUTFChars(jName, 0);
	char* type = (char*)env->GetStringUTFChars(jType, 0);

	int st = Timer("JSetTimer", name, type);
	
	env->ReleaseStringUTFChars(jName, name);
	env->ReleaseStringUTFChars(jType, type);
	
	return st;
}

/*
 * Class:     com_scapatech_bbexternal_BBexternal
 * Method:    SetTimerClient
 * Signature: (Ljava/lang/String;Ljava/lang/String;)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_SetTimerClient(JNIEnv * env, jclass, jstring jName, jstring jType)
{
	char* name = (char*)env->GetStringUTFChars(jName, 0);
	char* type = (char*)env->GetStringUTFChars(jType, 0);

	int st = SetTimerClient("JSetTimerClient", name, type);
	
	env->ReleaseStringUTFChars(jName, name);
	env->ReleaseStringUTFChars(jType, type);
	
	return st;
}

/*
 * Class:     com_scapatech_bbexternal_BBexternal
 * Method:    SetTimerTime
 * Signature: (Ljava/lang/String;II)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_SetTimerTime(JNIEnv * env, jclass, jstring jName, jint jTime, jint jWait)
{
	char* name = (char*)env->GetStringUTFChars(jName, 0);
	int time = jTime;
	int wait = jWait;

	int stt =  SetTimerTime("JSetTimerTime", name, time, wait);

	env->ReleaseStringUTFChars(jName, name);

	return stt;
}

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_SetTimerTimeDS(JNIEnv * env, jclass, jstring jName, jint jTime, jint jWait, jstring jDS)
{
	char* name = (char*)env->GetStringUTFChars(jName, 0);
	int time = jTime;
	int wait = jWait;
	char* ds = (char*)env->GetStringUTFChars(jDS, 0);

	int stt =  SetTimerTimeDS("JSetTimerTimeDS", name, time, wait, ds);

	env->ReleaseStringUTFChars(jName, name);
	env->ReleaseStringUTFChars(jDS, ds);

	return stt;
}

/*
 * Class:     com_scapatech_bbexternal_BBexternal
 * Method:    Rendezvous
 * Signature: (SI)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_Rendezvous(JNIEnv * env, jclass, jshort jId, jint jSleep)
{
	short id = jId;
	int sleep = jSleep;
	return Rendezvous("JRendezvous", id, sleep);
}

/*
 * Class:     com_scapatech_bbexternal_BBexternal
 * Method:    Wait
 * Signature: (I)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_Wait(JNIEnv * env, jclass, jint jDelay)
{
	int delay = jDelay;

	return Wait ("JWait", delay);
}

/*
 * Class:     com_scapatech_bbexternal_BBexternal
 * Method:    GetWaitMulti
 * Signature: ()I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_GetWaitMulti(JNIEnv * env, jclass)
{
	return GetWaitMulti("JGetWaitMulti");
}

/*
 * Class:     com_scapatech_bbexternal_BBexternal
 * Method:    ScreenDump
 * Signature: (Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_ScreenDump(JNIEnv * env, jclass, jstring jFileLocation, jstring jFileName, jstring jMessage)
{
	char* fileLocation = (char*)env->GetStringUTFChars(jFileLocation, 0);
	char* fileName = (char*)env->GetStringUTFChars(jFileName, 0);
	char* message = (char*)env->GetStringUTFChars(jMessage, 0);

	int sd = ScreenDump("JScreenDump", fileLocation, fileName, message);

	env->ReleaseStringUTFChars(jFileLocation, fileLocation);
	env->ReleaseStringUTFChars(jFileName, fileName);
	env->ReleaseStringUTFChars(jMessage, message);

	return sd;
}

/*
 * Class:     com_scapatech_bbexternal_BBexternal
 * Method:    GetState
 * Signature: ()I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_GetState(JNIEnv * env, jclass)
{
	int state = GetState("JGetState");

	return state;
}

/*
 * Class:     com_scapatech_bbexternal_BBexternal
 * Method:    SetState
 * Signature: (I)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_SetState(JNIEnv * env, jclass, jint jState)
{
	int state = jState;

	int sState = SetState("JSetState", state);
	return sState;
}

/*
 * Class:     com_scapatech_bbexternal_BBexternal
 * Method:    Finish
 * Signature: (I)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_Finish(JNIEnv * env, jclass, jint jRetVal)
{
	int retVal = jRetVal;

	return Finish("JFinish", retVal);
}

/*
 * Class:     com_scapatech_bbexternal_BBexternal
 * Method:    StopScript
 * Signature: (Ljava/lang/String;II)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_StopScript(JNIEnv * env, jclass, jstring jMsg, jint jRetVal)
{
	char* msg = (char*)env->GetStringUTFChars(jMsg, 0);
	int retVal = jRetVal;

	int sm = Stop("JStopScript", BBEXTERN_RQ_STOP_SCRIPT, msg, retVal);
	
	env->ReleaseStringUTFChars(jMsg, msg);

	return sm;
}

/*
 * Class:     com_scapatech_bbexternal_BBexternal
 * Method:    StopTest
 * Signature: (Ljava/lang/String;II)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_StopTest(JNIEnv * env, jclass, jstring jMsg, jint jRetVal)
{
	char* msg = (char*)env->GetStringUTFChars(jMsg, 0);
	int retVal = jRetVal;

	int sm = Stop("JStopTest", BBEXTERN_RQ_STOP_TEST, msg, retVal);
	
	env->ReleaseStringUTFChars(jMsg, msg);

	return sm;
}

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_Logging(JNIEnv * env, jclass, jint jLogLevel)
{ 
	return SetScapaLoggingLevel("JScapaLogging", jLogLevel);
}

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_StillRunning(JNIEnv * env, jclass)
{ 
	return StillRunning("JScapaStillRunning");
}

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_SetAutoTerminate(JNIEnv * env, jclass, jboolean jAutoTerminate)
{ 
	return SetAutoTerminate("JScapaSetAutoTerminate", jAutoTerminate == JNI_TRUE);
}

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_SetTimeout(JNIEnv * env, jclass, jint jTimeout)
{ 
	return SetFrameworkTimeout("JScapaSetTimeout", jTimeout);
}

JNIEXPORT jstring JNICALL Java_com_scapatech_bbexternal_BBexternal_GetClientHostName(JNIEnv * env, jclass)
{
	char clientHostName[128];
	memset(clientHostName, 0, 128);
	memset(clientHostName, ' ', 127);

	if (GetClientHostName("JGetClientHostName", clientHostName) == BBEXTERN_FAILURE)
		return env->NewStringUTF("");
	else
		return env->NewStringUTF(clientHostName);
}

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_GetClientPID(JNIEnv * env, jclass)
{
	return GetClientPID("JGetClientPID");
}

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_GetClientAgentID(JNIEnv * env, jclass)
{
	return GetClientAgentID("JGetClientAgentID");
}

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_RunClientCommand(JNIEnv *env, jclass, jstring jCmd, jboolean jWait, jint jTimeout)
{
	char* cmd = (char*)env->GetStringUTFChars(jCmd, 0);

	int rtn = RunClientCommand("JRunClientCommand", cmd, jWait==JNI_TRUE, jTimeout);

	env->ReleaseStringUTFChars(jCmd, cmd);

	return rtn;
}

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_GetNamedStateInt(JNIEnv * env, jclass, jstring jName)
{
	char* stateName = (char*)env->GetStringUTFChars(jName, 0);

	int rtn = GetNamedStateInt("JGetNamedStateInt", stateName);

	env->ReleaseStringUTFChars(jName, stateName);

	return rtn;
}

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_SetNamedStateInt(JNIEnv * env, jclass, jstring jName, jint jValue)
{
	char* stateName = (char*)env->GetStringUTFChars(jName, 0);

	int rtn = SetNamedStateInt("JSetNamedStateInt", stateName, (int)jValue);

	env->ReleaseStringUTFChars(jName, stateName);

	return rtn;
}

JNIEXPORT jstring JNICALL Java_com_scapatech_bbexternal_BBexternal_GetNamedStateStr(JNIEnv * env, jclass, jstring jName)
{
	int bufsize = 128;
	char* stateName = (char*)env->GetStringUTFChars(jName, 0);
	char* stateValue = (char*)malloc(sizeof(char) * (bufsize + 1));
	int actualSize = 0;
	jstring result = NULL;

	memset(stateValue, 0, bufsize+1);

	while ((actualSize = GetNamedStateStr("JGetNamedStateStr", stateName, stateValue, bufsize)) > bufsize)
	{
		bufsize = actualSize;
		stateValue = (char*)realloc(stateValue, sizeof(char) * (bufsize + 1));
		memset(stateValue, 0, bufsize+1);
	}

	env->ReleaseStringUTFChars(jName, stateName);

	result = env->NewStringUTF(stateValue);
	
	free(stateValue);

	return result;
}

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_SetNamedStateStr(JNIEnv * env, jclass, jstring jName, jstring jValue)
{
	char* stateName = (char*)env->GetStringUTFChars(jName, 0);
	char* stateValue = (char*)env->GetStringUTFChars(jValue, 0);

	int rtn = SetNamedStateStr("JSetNamedStateStr", stateName, stateValue);

	env->ReleaseStringUTFChars(jName, stateName);
	env->ReleaseStringUTFChars(jValue, stateValue);

	return rtn;
}

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_WinPerfCreateCounter(JNIEnv * env, jclass, jstring jPerfobj, jstring jCounter, jint type)
{
	char* perfobj = (char*)env->GetStringUTFChars(jPerfobj, 0);
	char* counter = (char*)env->GetStringUTFChars(jCounter, 0);

	int rtn = WinPerfCreateCounter("JWinPerfCreateCounter", perfobj, counter, type);

	env->ReleaseStringUTFChars(jPerfobj, perfobj);
	env->ReleaseStringUTFChars(jCounter, counter);

	return rtn;
}

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_WinPerfCreateInstance(JNIEnv * env, jclass, jstring jInstance)
{
	char* instance = (char*)env->GetStringUTFChars(jInstance, 0);

	int rtn = WinPerfCreateInstance("JWinPerfCreateInstance", instance);

	env->ReleaseStringUTFChars(jInstance, instance);

	return rtn;
}

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_WinPerfUpdateCounters(JNIEnv * env, jclass)
{
	return WinPerfUpdateCounters("JWinPerfUpdateCounters");
}

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_WinPerfSetCounterValue(JNIEnv * env, jclass, jint counterId, jdouble value)
{
	return WinPerfSetCounterValue("JWinPerfSetCounterValue", counterId, value);
}

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_WinPerfSetInstanceValue(JNIEnv * env, jclass, jint counterId, jint instanceId, jdouble value)
{
	return WinPerfSetInstanceValue("JWinPerfSetInstanceValue", counterId, instanceId, value);
}

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_WinPerfSampleValues(JNIEnv * env, jclass)
{
	return WinPerfSampleValues("JWinPerfSampleValues");
}


JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_CreateTransportAgent(JNIEnv * env, jclass)
{
	return CreateTransportAgent("JCreateTransportAgent");
}

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_TransportAgentSetProperty(JNIEnv * env, jclass, jint agentId, jstring jPropName, jstring jPropValue)
{
	char* propName = (char*)env->GetStringUTFChars(jPropName, 0);
	char* propValue = (char*)env->GetStringUTFChars(jPropValue, 0);

	int rtn = TransportAgentSetProperty("JTransportAgentSetProperty", agentId, propName, propValue);

	env->ReleaseStringUTFChars(jPropName, propName);
	env->ReleaseStringUTFChars(jPropValue, propValue);

	return rtn;
}

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_StartTransportAgent(JNIEnv * env, jclass, jint agentId, jint port)
{
	return StartTransportAgent("JStartTransportAgent", agentId, port);
}

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_StopTransportAgent(JNIEnv * env, jclass, jint agentId)
{
	return StopTransportAgent("JStopTransportAgent", agentId);
}

JNIEXPORT jstring JNICALL Java_com_scapatech_bbexternal_BBexternal_Decrypt(JNIEnv * env, jclass, jstring jKey, jstring jEncrypted)
{
	int bufsize = 128;
	char* key = (char*)env->GetStringUTFChars(jKey, 0);
	char* encrypted = (char*)env->GetStringUTFChars(jEncrypted, 0);
	char* decrypted = (char*)malloc(sizeof(char) * (bufsize + 1));
	int actualSize = 0;
	jstring result = NULL;

	memset(decrypted, 0, bufsize + 1);

	while ((actualSize = Decrypt("JDecrypt", key, encrypted, decrypted, bufsize)) > bufsize)
	{
		bufsize = actualSize;
		decrypted = (char*)realloc(decrypted, bufsize + 1);
		memset(decrypted, 0, bufsize + 1);
	}

	env->ReleaseStringUTFChars(jEncrypted, encrypted);
	env->ReleaseStringUTFChars(jKey, key);

	result = env->NewStringUTF(decrypted);

	free(decrypted);

	return result;
}

static char* bytesToHex(char* bytesdata, int fsize)
{
	char a, b;
	char v;
	int hexsize;
	int hpointer, bpointer;
	char *hexfile;

	hexsize = fsize * 2;

	hexfile = (char*)malloc(hexsize + 1);
	memset(hexfile, '\0', (hexsize + 1));

	bpointer = 0;
	hpointer = 0;

	while (bpointer < fsize)
	{
		v = bytesdata[bpointer++];

		b = v & 0x0F;
		a = (v >> 4) & 0x0F;

		if (a < 10)
			a = 48 + a;
		else if (a >= 10)
			a = 65 + (a - 10);

		hexfile[hpointer++] = a;

		if (b < 10)
			b = 48 + b;
		else if (b >= 10)
			b = 65 + (b - 10);

		hexfile[hpointer++] = b;
	}

	return hexfile;
}

static char* hexToBytes(char* hexdata, int hexsize)
{
	char *bytes;
	char a, b;
	char v;
	int bsize;
	int hpointer, bpointer;

	bsize = hexsize / 2;

	bytes = (char*)malloc(bsize + 1);
	memset(bytes, '\0', (bsize + 1));

	bpointer = 0;
	hpointer = 0;

	while (hpointer < hexsize)
	{
		a = hexdata[hpointer++];
		b = hexdata[hpointer++];

		if (a >= 65)
			a = a - 55;	//A-F
		else
			a = a - 48;	//0-9

		if (b >= 65)
			b = b - 55;	//A-F
		else
			b = b - 48;	//0-9

		v = ((0x0F & a) << 4) | (0x0F & b);

		bytes[bpointer++] = v;
	}

	return bytes;
}