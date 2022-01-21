#ifndef __LOGGER__
#define __LOGGER__

#include "windows.h"
#include "stdio.h"
#include <io.h>
#include <direct.h>
#include "logger.h"
#include <cstdlib>
#include <ctime>
#include <Lmcons.h>

class Logger
{
	private:
		
		int		level;
		void*	file;
		char*	host;
		char*	user;

	public:

		Logger(void);
		~Logger(void);

		void	Initialise(char* fileName, int logLevel);
		int		GetEnvironmentLogLevel(char* envarname, int logLevelIn);
		void	SetLogLevel(int level);
		void	SetLogFile(const char *logFile, BOOL deleteFile);
		char*	GetLogFile();
		int		CheckFilePath(char* file);
		int		GetLogLevel();
		char*	GetHostName();
		void	Log(int type, int error, const char *component, char *msg, ...);
		void	Trim(char *str, char **trm);
};
#endif