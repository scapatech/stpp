#ifndef __LOGGER__
#define __LOGGER__

#define WIN32_LEAN_AND_MEAN

#include "windows.h"
#include "stdio.h"
#include <io.h>
#include <errno.h>
#include <direct.h>
#include "logger.h"
#include <cstdlib>
#include <ctime>

#ifndef SE_LOGGER_STANDALONE
extern "C"
{
	#include "component.h"
}
#endif

class Logger
{
	private:
		
		void *logFile;
		char * host;

		BOOL interactive;

		CRITICAL_SECTION criticalSection;

	public:

		Logger(void);
		~Logger(void);

		void initialise(LoggerUser *logData, char* fileName, int logLevel);
		void initialise(LoggerUser *logData);
		void finalise(LoggerUser *logData);
		static int GetEnvironmentLogLevel(char* envarname, int logLevelIn);
		void SetInteractive(BOOL interactive);
		char *GetLogFilePath();
		void SetLogFilePath(char *file);
		void SetLogFile(const char *logFile, BOOL deleteFile);
		
		void CopyLogData(LoggerUser *logData, LoggerUser *logDataCopy);
		BOOL CheckLogFilePath(char* file);
		
		char *GetHostName();
		void Log(void *engine, int type, int error, const char *component, LoggerUser *logData, char *msg, ...);
		BOOL MalloChar(char *methodDesc, void *engine, LoggerUser *logData, char **str, int len);
		BOOL RealloChar(char *methodDesc, void *engine, LoggerUser *logData, char **str, int len);
		static void trim(char *str, char **trm);
		static char* GetLogLevelDesc(int logLevel);
		static BOOL LogUserById(LoggerUser *loggerUser);
		static void logTimeout(DWORD val, char* desc, char** timeoutDesc);
};
#endif