#ifndef __CMDUTIL__
#define __CMDUTIL__

#include "logger.hpp"

class CmdUtil
{
	private:

	public:

		CmdUtil(void);
		~CmdUtil(void);

		static void RunWaitKillCommand(void* handle, Logger* logger, LoggerUser *logData, char* callingMethod, char* cmd, char* cmdLog, char* cmdDesc, BOOL wait, DWORD timeout, char* timeoutDesc, char **errorMsg, LPDWORD exitCode);
};

#endif