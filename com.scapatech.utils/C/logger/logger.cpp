#include "logger.hpp"

static CRITICAL_SECTION criticalSection;

Logger::Logger(void)
{
	DWORD  computerNameCharCount = MAX_COMPUTERNAME_LENGTH + 1;
	TCHAR computerName[MAX_COMPUTERNAME_LENGTH + 1];
	unsigned long userNameLen = UNLEN;
	char userName[UNLEN + 1];

	file = NULL;
	level = LOG_WARNING;

	user = NULL;
	if (GetUserName(userName, &userNameLen) != 0)
	{
		user = (char *)malloc(sizeof(char) * (userNameLen + 1));
		sprintf(user, "%s\0", userName);
	}
	else
	{
		user = (char*)malloc(sizeof(char) * 10);
		sprintf(user, "Unknown\0");
	}

	if (GetComputerName(computerName, &computerNameCharCount) > 0)
	{
		host = (char*)malloc(sizeof(char) * (strlen(computerName) + 1));
		sprintf(host, "%s\0", computerName);
	}
	else
	{
		host = (char*)malloc(sizeof(char) * 10);
		sprintf(host, "Unknown\0");
	}

	InitializeCriticalSection(&criticalSection);

	srand((unsigned)time(0)); // used for generating random error codes, for testing the Logger.
}

Logger::~Logger(void)
{
	free(file);
	free(user);
	free(host);

	DeleteCriticalSection(&criticalSection);
}

void Logger::Initialise(char* fileName, int logLevel)
{
	char loggerFileName[128];
	SYSTEMTIME localTime;

	GetLocalTime(&localTime);
	sprintf(loggerFileName, "%s_%04d-%02d-%02d_%02d-%02d-%02d-%03d_P%d.log\0", fileName, localTime.wYear, localTime.wMonth, localTime.wDay, localTime.wHour, localTime.wMinute, localTime.wSecond, localTime.wMilliseconds, GetCurrentProcessId());

	SetLogFile(loggerFileName, TRUE);
	SetLogLevel(logLevel);
}

int Logger::GetEnvironmentLogLevel(char* envarname, int logLevelIn)
{
	int logLevel = logLevelIn;
	char envLogLevel[16];
	DWORD result = 0;

	memset(envLogLevel, 0, 16);

	result = GetEnvironmentVariable(envarname, envLogLevel, 16);

	if (result > 0 && result < 16)
	{
		if (strstr(envLogLevel, "DEBUG") || strstr(envLogLevel, "debug") || atoi(envLogLevel) >= LOG_DEBUG)
			logLevel = LOG_DEBUG;
		else if (strstr(envLogLevel, "VERBOSE") || strstr(envLogLevel, "verbose") || atoi(envLogLevel) == LOG_VERBOSE)
			logLevel = LOG_VERBOSE;
		else if (strstr(envLogLevel, "INFO") || strstr(envLogLevel, "info") || atoi(envLogLevel) == LOG_INFO)
			logLevel = LOG_INFO;
		else if (strstr(envLogLevel, "WARNING") || strstr(envLogLevel, "warning") || atoi(envLogLevel) == LOG_WARNING)
			logLevel = LOG_WARNING;
		else if (strstr(envLogLevel, "ERROR") || strstr(envLogLevel, "error") || atoi(envLogLevel) == LOG_ERROR)
			logLevel = LOG_ERROR;
	}

	return logLevel;
}

void Logger::SetLogLevel(int logLevel)
{
	level = logLevel;
}

int Logger::GetLogLevel()
{
	return level;
}

void Logger::SetLogFile(const char *logFile, BOOL deleteFile)
{
    TCHAR lpLogPathBuffer[MAX_PATH];
	size_t len;

	char scapaLogDir[] = "Scapa\\Logs";

	BOOL foundValidLocation = FALSE;
	int envCount = 5;
	int i=0;

	const char* env[] = {"SCAPA_LOGGING", "ALLUSERSPROFILE", "USERPROFILE", "SCAPA_INST", "HOMEDRIVE"};

	for (i=0; i<=envCount && !foundValidLocation; i++)
	{
		if (foundValidLocation = i < envCount ? GetEnvironmentVariable(env[i], lpLogPathBuffer, sizeof(lpLogPathBuffer)) : GetTempPath(MAX_PATH, lpLogPathBuffer))
		{
			len = strlen(logFile) + strlen(scapaLogDir) + strlen(lpLogPathBuffer);

			file = (char*)realloc(file, sizeof(char) * (len + 10));

			char lastChar = lpLogPathBuffer[strlen(lpLogPathBuffer - 1)];

			sprintf((char*)file, "%s%s%s\\%s\0", lpLogPathBuffer, (lastChar == '\\' || lastChar == '/') ? "" : "\\", scapaLogDir, logFile);

			if (foundValidLocation = (CheckFilePath((char*)file) == 0))
			{
				if (deleteFile)
					DeleteFile((char*)file);
			}
		}
	}
}

char * Logger::GetLogFile()
{
	return (char*)file;
}


void Logger::Log(int type, int lastError, const char * component, char *msg, ...)
{
	//printf("\n\nLogger: msg:\"%s\"\n", msg);
	//printf("Type: %d, Level:%d\n", type, logLevel);

	if (type <= level || type > LOG_DEBUG)
	{
		//printf("Logger: OK 1");

		va_list list;
		char *modifiedMsg = NULL;
		int errCode = lastError;
		char *logDataMsg = NULL;
		char *componentString = NULL;

		//printf("Logger: msg:\"%s\"\n", msg);

		//Generate random system error codes (for testing the Logger).
		/*
		errCode = rand() % 300;
		
		while (errCode <= 0 || errCode > 300)
			errCode = rand() % 300;
		*/
		//printf("Logger::Log - random error code:%d\n", errCode);
		
		if (errCode > 0)
		{
			LPTSTR lpMsgBuf;
			size_t len;

			if (FormatMessage(FORMAT_MESSAGE_ALLOCATE_BUFFER | FORMAT_MESSAGE_FROM_SYSTEM | FORMAT_MESSAGE_IGNORE_INSERTS, NULL, errCode, MAKELANGID(LANG_NEUTRAL, SUBLANG_DEFAULT), (LPTSTR) &lpMsgBuf, 0, NULL))
			{
				char errMsgFmt[] = "%s [Last System Error:%d - %s]";
				char *trimmedErrorMsg;

				Trim(lpMsgBuf, &trimmedErrorMsg);
				
				LocalFree(lpMsgBuf);
				
				len = strlen(errMsgFmt) + strlen(msg) + strlen(trimmedErrorMsg) + 16;
				modifiedMsg = (char*)malloc(sizeof(char) * len);
				memset(modifiedMsg, 0, len);
				sprintf(modifiedMsg, errMsgFmt, msg, errCode, trimmedErrorMsg);

				free(trimmedErrorMsg);
			}
			else
			{
				char errMsgFmt[] = "%s [Last System Error:%d (No system error message available)]";

				len = strlen(errMsgFmt) + strlen(msg) + 16;
				modifiedMsg = (char*)malloc(sizeof(char) * len);
				memset(modifiedMsg, 0, len);

				sprintf(modifiedMsg, errMsgFmt, msg, errCode);
			}
		}
		else
		{
			modifiedMsg = (char*)malloc(sizeof(char) * (strlen(msg) + 1));
			sprintf(modifiedMsg, "%s\0", msg);
		}
		//printf("Logger: modMsg: \"%s\"\n", modifiedMsg);


		// The component string provides context to the message, and so, if present, it should
		// precede the message (separated by a dash),  but it could be null or empty
		if (component != NULL && strlen(component) > 0)
		{
			componentString = (char*)malloc((strlen(component) + 16) * sizeof(char));
			sprintf(componentString, "%s - \0", component);
		}
		else
		{
			componentString = (char*)malloc(sizeof(char));
			memset(componentString, 0, 1);
		}

		logDataMsg = (char*)malloc(sizeof(char) * 256);
		sprintf(logDataMsg, "\0");

		if (user != NULL)
		{
			if (strlen(user) > 0)
			{
				if (strlen(logDataMsg) > 0)
					sprintf(logDataMsg + (strlen(logDataMsg) * sizeof(char)), ", \0");
				else
					sprintf(logDataMsg + (strlen(logDataMsg) * sizeof(char)), "[\0");

				sprintf(logDataMsg + (strlen(logDataMsg) * sizeof(char)), "User:%s\0", user);
			}
		}

		if (host != NULL)
		{
			if (strlen(host) > 0)
			{
				if (strlen(logDataMsg) > 0)
					sprintf(logDataMsg + (strlen(logDataMsg) * sizeof(char)), ", \0");
				else
					sprintf(logDataMsg + (strlen(logDataMsg) * sizeof(char)), "[\0");

				sprintf(logDataMsg + (strlen(logDataMsg) * sizeof(char)), "Host:%s\0", host);
			}
		}


		if (strlen(logDataMsg) > 0)
			sprintf(logDataMsg + (strlen(logDataMsg) * sizeof(char)), "] \0");

		EnterCriticalSection(&criticalSection);

		if (file != NULL)
		{
			FILE* logStream = fopen((char*)file, "a");

			if (logStream != NULL)
			{
				char *buf;
				char * typedMsg = (char*)malloc(sizeof(char) * (strlen(modifiedMsg) + strlen("[warning]") + strlen(componentString) + strlen(logDataMsg) + 16));

				switch (type)
				{
					case LOG_ERROR:
					case LOG_LOG_ERROR:
						sprintf(typedMsg, "%s\t%s%s%s\0", "[error]", logDataMsg, componentString, modifiedMsg);
						break;
					case LOG_WARNING:
					case LOG_LOG_WARNING:
						sprintf(typedMsg, "%s\t%s%s%s\0", "[warning]", logDataMsg, componentString, modifiedMsg);
						break;
					default:
						sprintf(typedMsg, "%s\t%s%s%s\0", "[info]", logDataMsg, componentString, modifiedMsg);
						break;
				}

				if((buf = (char *)malloc(sizeof(char) * 64)) != NULL)
				{
					SYSTEMTIME localTime;
					GetLocalTime(&localTime);

					sprintf(buf, "[%04d:%04d]  %04d-%02d-%02d %02d:%02d:%02d-%03d  \0", GetCurrentProcessId(), GetCurrentThreadId(), localTime.wYear, localTime.wMonth, localTime.wDay, localTime.wHour, localTime.wMinute, localTime.wSecond, localTime.wMilliseconds);
					
					fputs(buf, logStream);
					free(buf);
				}

				va_start(list, msg);
				vfprintf(logStream, typedMsg, list);
				va_end(list);	

				fputs("\n", logStream);
				
				fclose(logStream);

				free(typedMsg);
			}
		}

		LeaveCriticalSection(&criticalSection);

		free(componentString);
		free(logDataMsg);
		free(modifiedMsg);
	}
}

void Logger::Trim(char *str, char **trm)
{
	char* c = str;
	int trimmedFromStart = 0;

	// Move char pointer to first non-space character
	while (c < str + (sizeof(char) * strlen(str)) && (*c == '\t' || *c == '\n' || *c == '\v' || *c == '\f' || *c == '\r' || *c == ' '))
		c += sizeof(char);
	
	// Calculate the number of space characters at start of string
	trimmedFromStart = sizeof(char) * (c - str);
	
	// Move char pointer to last non-space character
	c = str + (sizeof(char) * (strlen(str) - 1));
	while (c > str + (sizeof(char) * trimmedFromStart) && (*c == '\t' || *c == '\n' || *c == '\v' || *c == '\f' || *c == '\r' || *c == ' '))
		c -= sizeof(char);

	// Calculate and allocate the trimmed string length
	size_t trimmedLength = sizeof(char) * ((c - str) + 2 - trimmedFromStart);
	*trm = (char*)malloc(trimmedLength);
	
	// Move the trimmed string into the output argument
	memset(*trm, 0, trimmedLength);
	memmove(*trm, str + (sizeof(char) * trimmedFromStart), trimmedLength-1);
}

int Logger::CheckFilePath(char *filename)
{
	char methodDesc[] = "Logger::CheckFilePath";
	int sts = 1;

	if((_access(filename, 0)) != -1)
	{
		sts = 0; // File exists (SUCCESS)
	}
	else
	{
		char sep = '\\';
		char *lastSeparator = strrchr(filename, sep);

		if (lastSeparator == NULL)
		{
			sep = '/';
			lastSeparator = strrchr(filename, sep);
		}

		if (lastSeparator == NULL)
		{
			sts = 0; // No directory separator characters in path (file is at root of drive)
		}
		else
		{
			char desiredPath[MAX_PATH];
			char existingPath[MAX_PATH];
			int len = lastSeparator - filename;

			memset(existingPath, '\0', MAX_PATH);
			memset(desiredPath, '\0', MAX_PATH);

			strncpy(existingPath, filename, len);
			strcpy(desiredPath, existingPath);

			if((_access(existingPath, 0)) != -1)
			{
				sts = 0; // Path exists
			}
			else
			{
				BOOL broken = FALSE;
				int dirCount = 0;
				
				while((_access(existingPath, 0)) == -1 && !broken)
				{
					char tmp[MAX_PATH];
					_strset(tmp, '\0');

					if (dirCount <= 20)
					{
						if ((lastSeparator = strrchr(existingPath, sep)) != NULL)
						{
							len = lastSeparator - existingPath;

							strncpy(tmp, existingPath, len);
							strcpy(existingPath, tmp);
							dirCount++;
						}
						else
						{
							//logger->Log(se_handle, LOG_ERROR, 0, methodDesc, *logData, "Failed. Unexpectedly failed to find character '%c' in file path \"%s\"", sep, existingPath);
							broken = TRUE;
						}
					}
					else
					{
						//logger->Log(se_handle, LOG_ERROR, 0, methodDesc, *logData, "Failed. Max directory depth (20) exceeded.");
						broken = TRUE;
					}
				}

				if (!broken)
				{
					int i, len2;
					
					len++;

					for (i=0; i<dirCount && !broken; i++)
					{
						char dir[MAX_PATH];
						_strset(dir, '\0');

						if ((lastSeparator = strchr(desiredPath + len, sep)) == NULL)
						{
							strcpy(dir, desiredPath + len);
						}
						else
						{
							len2 = lastSeparator - desiredPath;
							strncpy(dir, desiredPath + len, len2-len);
						}
						
						strcat(existingPath, "\\");
						strcat(existingPath, dir);

						if(_mkdir( existingPath ) != 0)
						{
							//if(errno == EEXIST)
							//	logger->Log(se_handle, LOG_ERROR, 0, methodDesc, *logData, "Failed. _mkdir(\"%s\") failed - Directory was not created because dirname is the name of an existing file, directory, or device.");
							//else if (errno == ENOENT)
							//	logger->Log(se_handle, LOG_ERROR, 0, methodDesc, *logData, "Failed. _mkdir(\"%s\") failed - Path was not found.");
							//else
							//	logger->Log(se_handle, LOG_ERROR, 0, methodDesc, *logData, "Failed. _mkdir(\"%s\") failed.");

								
							broken = TRUE;
						}

						len = len2 + 1;
					}

					if (!broken)
						sts = 0;
				}
			}
		}
	}

	return sts;
}
