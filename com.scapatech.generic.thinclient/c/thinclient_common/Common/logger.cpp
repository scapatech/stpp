#include "logger.hpp"
#include <Lmcons.h>
#include <sys/stat.h>

BOOL fileExists(const char* filePath);
int GetRegistryLogLevel(HKEY key, char* path, char *name, BOOL x64);
int parseLogLevel(char *logLevelStr);
void ctxAppend(char** ctx, size_t* ctxLen, char* name, char* data);

Logger::Logger(void)
{
	DWORD len = MAX_COMPUTERNAME_LENGTH + 1;
	TCHAR tmp[MAX_COMPUTERNAME_LENGTH + 1];
	
	logFile = NULL;
	host = NULL;
	interactive = FALSE;

	if (GetComputerName(tmp, &len) > 0)
	{
		host = (char*)malloc(sizeof(char) * (strlen(tmp) + 1));
		sprintf(host, "%s\0", tmp);
	}
	else
	{
		host = (char*)malloc(sizeof(char) * 10);
		sprintf(host, "Unknown\0");
	}

	InitializeCriticalSection(&criticalSection);
}

Logger::~Logger(void)
{
	free(logFile);
	free(host);
	DeleteCriticalSection(&criticalSection);
}

void Logger::initialise(char* methodDesc, LoggerUser *logData, char* fileName, char* logLevelControlName, int defaultLogLevel)
{
	char loggerFileName[128];
	SYSTEMTIME localTime;

	GetLocalTime(&localTime);
	sprintf(loggerFileName, "%s_%04d-%02d-%02d_%02d-%02d-%02d-%03d_P%d.log\0", fileName, localTime.wYear, localTime.wMonth, localTime.wDay, localTime.wHour, localTime.wMinute, localTime.wSecond, localTime.wMilliseconds, GetCurrentProcessId());
	SetLogFile(loggerFileName, TRUE);

	if (logData)
	{
		unsigned long userNameLen = UNLEN;
		char userName[UNLEN + 1];
		char logLevelSourceDesc[256];

		initialise(logData);

		if (GetUserName(userName, &userNameLen) != 0)
		{
			logData->username = (char *)malloc(sizeof(char) * (userNameLen + 1));
			sprintf(logData->username, "%s\0", userName);
		}

		logData->logLevel = -1;

		logData->sli = -1;

		if ((logData->logLevel = GetRegistryLogLevel(HKEY_CURRENT_USER, SCAPA_LOGGING_REGKEY, logLevelControlName, TRUE)) < 0)	// HKCU 64bit
		{
			if ((logData->logLevel = GetRegistryLogLevel(HKEY_CURRENT_USER, SCAPA_LOGGING_REGKEY, logLevelControlName, FALSE)) < 0)	// HKCU 32bit
			{
				if ((logData->logLevel = GetRegistryLogLevel(HKEY_LOCAL_MACHINE, SCAPA_LOGGING_REGKEY, logLevelControlName, TRUE)) < 0)	// HKLM 64bit
				{
					if ((logData->logLevel = GetRegistryLogLevel(HKEY_LOCAL_MACHINE, SCAPA_LOGGING_REGKEY, logLevelControlName, FALSE)) < 0)	// HKLM 32bit
					{
						DWORD result = 0;
						char envLogLevel[16];

						memset(envLogLevel, 0, 16);

						result = GetEnvironmentVariable(logLevelControlName, envLogLevel, 16);

						if (result > 0 && result < 16)
						{
							logData->logLevel = parseLogLevel(envLogLevel);
							sprintf(logLevelSourceDesc, "from environment variable '%s'", logLevelControlName);
						}
						else
						{
							logData->logLevel = defaultLogLevel;
							sprintf(logLevelSourceDesc, "default");
						}
					}
					else
						sprintf(logLevelSourceDesc, "from 32bit registry value '%s\\%s\\%s'", "HKEY_LOCAL_MACHINE", SCAPA_LOGGING_REGKEY, logLevelControlName);
				}
				else
					sprintf(logLevelSourceDesc, "from 64bit registry value '%s\\%s\\%s'", "HKEY_LOCAL_MACHINE", SCAPA_LOGGING_REGKEY, logLevelControlName);
			}
			else
				sprintf(logLevelSourceDesc, "from 32bit registry value '%s\\%s\\%s'", "HKEY_CURRENT_USER", SCAPA_LOGGING_REGKEY, logLevelControlName);
		}
		else
			sprintf(logLevelSourceDesc, "from 64bit registry value '%s\\%s\\%s'", "HKEY_CURRENT_USER", SCAPA_LOGGING_REGKEY, logLevelControlName);

		if (logData->logLevel < 0)
			logData->logLevel = defaultLogLevel;

		if (logData->logLevel >= LOG_INFO)
		{
			int errId = 0;
			int errMsgLen = 0;

			Log(NULL, LOG_INFO, 0, methodDesc, logData, "Startup-LogLevel: %d '%s' (%s)", logData->logLevel, GetLogLevelDesc(logData->logLevel), logLevelSourceDesc);
		}
	}
}

void Logger::initialise(LoggerUser *logData)
{
	if (logData)
	{
		logData->logLevel = DEFAULT_LOG_LEVEL;
		logData->user = 0;
		logData->loggingUserId = -1;

		logData->username = NULL;
		logData->protocol = NULL;
		logData->address = NULL;
		logData->domain = NULL;
		logData->broker = NULL;
		logData->metagentHost = NULL;

		logData->dedicatedLogFile = FALSE;

		logData->logUserId = FALSE;
		logData->logUserName = FALSE;
		logData->logProtocol = FALSE;
		logData->logDomain = FALSE;
		logData->logServer = FALSE;
		logData->logBroker = FALSE;
		logData->logClient = FALSE;
		logData->logMetagent = FALSE;

		logData->logStream = NULL;
	}
}

void Logger::finalise(LoggerUser *logData)
{
	if (logData)
	{
		if (logData->logStream)
		{
			fclose(logData->logStream);
			logData->logStream = NULL;
		}

		free(logData->username);
		free(logData->protocol);
		free(logData->address);
		free(logData->domain);
		free(logData->broker);
		free(logData->metagentHost);

		logData->username = NULL;
		logData->protocol = NULL;
		logData->address = NULL;
		logData->domain = NULL;
		logData->broker = NULL;
		logData->metagentHost = NULL;
	}
}

int parseLogLevel(char *logLevelStr)
{
	int logLevel = -1;

	if (logLevelStr && strcmp(logLevelStr, ""))
	{
		if (strcmp(logLevelStr, "0") == 0)	// Zero is a special case because we can't rely on atoi() to parse zero (atoi returns 0 for any string it can't parse as a number).
			logLevel = LOG_ERROR;
		else
		{
			if (strstr(logLevelStr, "DEBUG_PLUS") || strstr(logLevelStr, "debug_plus") || atoi(logLevelStr) >= LOG_DEBUG_PLUS)
				logLevel = LOG_DEBUG_PLUS;
			else if (strstr(logLevelStr, "DEBUG") || strstr(logLevelStr, "debug") || atoi(logLevelStr) >= LOG_DEBUG)
				logLevel = LOG_DEBUG;
			else if (strstr(logLevelStr, "VERBOSE") || strstr(logLevelStr, "verbose") || atoi(logLevelStr) == LOG_VERBOSE)
				logLevel = LOG_VERBOSE;
			else if (strstr(logLevelStr, "INFO") || strstr(logLevelStr, "info") || atoi(logLevelStr) == LOG_INFO)
				logLevel = LOG_INFO;
			else if (strstr(logLevelStr, "WARNING") || strstr(logLevelStr, "warning") || atoi(logLevelStr) == LOG_WARNING)
				logLevel = LOG_WARNING;
			else if (strstr(logLevelStr, "ERROR") || strstr(logLevelStr, "error"))
				logLevel = LOG_ERROR;
		}
	}

	return logLevel;
}

int GetRegistryLogLevel(HKEY key, char* path, char *name, BOOL x64)
{
	int logLevel = -1;
	HKEY hkScapa = NULL;
	DWORD result = ERROR_SUCCESS;

	if (x64)
		result = RegOpenKeyEx(key, path, 0, KEY_READ | KEY_WOW64_64KEY, &hkScapa);
	else
		result = RegOpenKeyEx(key, path, 0, KEY_READ | KEY_WOW64_32KEY, &hkScapa);

	if (result == ERROR_SUCCESS)
	{
		DWORD sz = 16;
		char val[16];

		memset(val, 0, sz);

		if (RegQueryValueEx(hkScapa, name, NULL, NULL, (LPBYTE)val, &sz) == ERROR_SUCCESS)
			logLevel = parseLogLevel(val);

		RegCloseKey(hkScapa);
	}

	return logLevel;
}

void Logger::SetInteractive(BOOL bInteractive)
{
	interactive = bInteractive;
}

char * Logger::GetHostName()
{
	return host;
}

char * Logger::GetLogFilePath()
{
	if (logFile)
		return (char*)logFile;
	return NULL;
}

void Logger::SetLogFilePath(char *file)
{
	logFile = (char*)realloc(logFile, sizeof(char) * (strlen(file) + 1));
	sprintf((char*)logFile, "%s\0", file);

	CheckLogFilePath((char*)logFile);
}

void Logger::SetLogFile(const char *file, BOOL deleteFile)
{
    const char* env[] = {"SCAPA_LOGGING", "ALLUSERSPROFILE", "USERPROFILE", "TEMP", "TMP", "HOMEDRIVE"};
	TCHAR lpLogPathBuffer[MAX_PATH];
	size_t len;
	char standardDirs [16] = "";
	BOOL foundValidLocation = FALSE;
	int envCount = 6;
	int i=0;

	for (i=0; i<envCount && !foundValidLocation; i++)
	{
		if (i==1)
			sprintf(standardDirs, "Scapa\\Logs\0"); // We only want to add the standard dirs (Scapa/Logs) to the path if that path is NOT based on envar %SCAPA_LOGGING%

		if (foundValidLocation = i < envCount ? GetEnvironmentVariable(env[i], lpLogPathBuffer, sizeof(lpLogPathBuffer)) : GetTempPath(MAX_PATH, lpLogPathBuffer))
		{
			char lastChar = lpLogPathBuffer[strlen(lpLogPathBuffer - 1)];

			len = strlen(file) + strlen(standardDirs) + strlen(lpLogPathBuffer);

			logFile = (char*)realloc(logFile, sizeof(char) * (len + 10));

			sprintf((char*)logFile, "%s%s%s\\%s\0", lpLogPathBuffer, (lastChar == '\\' || lastChar == '/') ? "" : "\\", standardDirs, file);

			if ((foundValidLocation = CheckLogFilePath((char*)logFile)))
				if (deleteFile)
					DeleteFile((char*)logFile);
		}
	}
}

char* Logger::GetSystemErrorMessage(int errCode)
{
	LPTSTR lpMsgBuf = NULL;
	char* sysErrMsg = NULL;

	if (FormatMessage(FORMAT_MESSAGE_ALLOCATE_BUFFER | FORMAT_MESSAGE_FROM_SYSTEM | FORMAT_MESSAGE_IGNORE_INSERTS, NULL, errCode, MAKELANGID(LANG_NEUTRAL, SUBLANG_DEFAULT), (LPTSTR)&lpMsgBuf, 0, NULL))
		trim(lpMsgBuf, &sysErrMsg);
	else
		sprintf(sysErrMsg = (char*)malloc(56), "No message found for system errcode: %d", errCode);

	LocalFree(lpMsgBuf);

	return sysErrMsg;
}

void Logger::Log(void *engine, int type, int lastError, const char * component, LoggerUser *loggingUser, char *msg, ...)
{
	if ((type <= loggingUser->logLevel || type > LOG_DEBUG_PLUS) && LogUserById(loggingUser))
	{
		va_list list;
		int errCode = lastError;
		
		// The contextStr will contain optional contextual data (username, protocol, host, etc)
		size_t contextLen = 0;
		char *contextStr = (char*)malloc(contextLen + 1);
		
		// The prefixStr will be the supplied component plus a separator (" - ") or the empty string if no component value is supplied.
		size_t prefixLen = component ? strlen(component) : 0;
		char *prefixStr = NULL;

		// The msgStr will be the supplied msg plus system error message info if the supplied lastError != 0
		size_t msgLen = msg ? strlen(msg) : 0;
		char *msgStr = NULL;			
		
		// Build the contextStr first
		memset(contextStr + contextLen, 0, 1);
		if (type != LOG_STPPDB)
		{
			if (loggingUser->logUserId)
			{
				char data[16];
				sprintf(data, "%d", loggingUser->user);
				ctxAppend(&contextStr, &contextLen, "User", data);
			}

			if (loggingUser->logUserName)
				ctxAppend(&contextStr, &contextLen, NULL, loggingUser->username);

			if (loggingUser->logProtocol)
			{
				if (loggingUser->protocol && strcmp(loggingUser->protocol, "none") == 0)
					ctxAppend(&contextStr, &contextLen, NULL, "ThickClient");
				else
					ctxAppend(&contextStr, &contextLen, NULL, loggingUser->protocol);
			}

			if (loggingUser->logDomain)
				ctxAppend(&contextStr, &contextLen, NULL, loggingUser->domain);

			if (loggingUser->logServer)
				ctxAppend(&contextStr, &contextLen, NULL, loggingUser->address);

			if (loggingUser->logBroker)
				ctxAppend(&contextStr, &contextLen, "Broker", loggingUser->broker);

			if (loggingUser->logClient)
				ctxAppend(&contextStr, &contextLen, "Client", host);

			if (loggingUser->logMetagent)
				ctxAppend(&contextStr, &contextLen, "Server", loggingUser->metagentHost);
		}
	
		// Build the prefixStr
		if (prefixLen)
		{
			sprintf(prefixStr = (char*)malloc(prefixLen + 4), "%s - ", component);
			prefixLen += strlen(prefixStr + prefixLen);
		}
		else
			memset(prefixStr = (char*)malloc(1), 0, 1);

		// Build the msgStr
		if (errCode == 0)
		{
			// No Windows Error code supplied, so supplied msg is used as-is

			msgStr = (char*)malloc(msgLen + 1);
			memcpy(msgStr, msg, msgLen);
			memset(msgStr + msgLen, 0, 1);
		}
		else
		{
			// Window Error code supplied, so msg is appended with system error message.

			LPTSTR lpMsgBuf = NULL;
			char* sysErrMsg = NULL;
			size_t sysErrMsgLen = 0;
			
			SetLastError(0);	// Once we've logged a system error code, we can clear it.

			if (sysErrMsgLen = FormatMessage(FORMAT_MESSAGE_ALLOCATE_BUFFER | FORMAT_MESSAGE_FROM_SYSTEM | FORMAT_MESSAGE_IGNORE_INSERTS, NULL, errCode, MAKELANGID(LANG_NEUTRAL, SUBLANG_DEFAULT), (LPTSTR)&lpMsgBuf, 0, NULL))
				trim(lpMsgBuf, &sysErrMsg);
			else
				sprintf(sysErrMsg = (char*)malloc(48), "No corresponding system error message found");

			sysErrMsgLen = strlen(sysErrMsg);

			msgStr = (char*)malloc(msgLen + sysErrMsgLen + 48);
			memcpy(msgStr, msg, msgLen);

			sprintf(msgStr + msgLen, " [Last System Error: %d - ", errCode);
			msgLen += strlen(msgStr + msgLen);

			memcpy(msgStr + msgLen, sysErrMsg, sysErrMsgLen);
			msgLen += sysErrMsgLen;

			memcpy(msgStr + msgLen, "]\0", 2);
			msgLen += strlen(msgStr + msgLen);

			free(sysErrMsg);
			LocalFree(lpMsgBuf);
		}

		#ifndef SE_LOGGER_STANDALONE
		if (engine != NULL)
		{
			// Log to engine

			size_t engineMsgLen = contextLen + prefixLen + msgLen + 48;
			char* engineMsg = (char*)malloc(engineMsgLen);

			switch (type)
			{	// Engine can only handle 3 types of log message (warning, error, or info)
			case LOG_WARNING:
			case LOG_LOG_WARNING:
				sprintf(engineMsg, "[warning] ");
				break;
			case LOG_ERROR:
			case LOG_LOG_ERROR:
				sprintf(engineMsg, "[error] ");
				break;
			default:
				sprintf(engineMsg, "[info] ");
				break;
			}
			
			engineMsgLen = strlen(engineMsg);

			if (loggingUser->sli >= 0)
			{
				sprintf(engineMsg + engineMsgLen, "[SLI:%d] ", loggingUser->sli);
				engineMsgLen += strlen(engineMsg + engineMsgLen);
			}

			if (contextLen)
			{
				sprintf(engineMsg + engineMsgLen, "[");
				engineMsgLen++;
				memcpy(engineMsg + engineMsgLen, contextStr, contextLen);
				engineMsgLen += contextLen;
				sprintf(engineMsg + engineMsgLen, "] ");
				engineMsgLen +=2;
			}

			if (prefixLen)
			{
				memcpy(engineMsg + engineMsgLen, prefixStr, prefixLen);
				engineMsgLen += prefixLen;
			}

			if (msgLen)
			{
				memcpy(engineMsg + engineMsgLen, msgStr, msgLen);
				engineMsgLen += msgLen;
			}

			memset(engineMsg + engineMsgLen, 0, 1);

			va_start(list, msg);
			SE_VPrintf((SE_HANDLE*)engine, engineMsg, list);
			va_end(list);

			free(engineMsg);
		}
		#endif	//SE_LOGGER_STANDALONE

		if (logFile != NULL && type != LOG_LOG_SE)
		{
			// Log to file

			size_t fileMsgLen = contextLen + prefixLen + msgLen + 48;
			char* fileMsg = (char*)malloc(fileMsgLen);
			SYSTEMTIME localTime;
			char idAndTimestamp[64];
			BOOL clean = TRUE;

			GetLocalTime(&localTime);

			sprintf(idAndTimestamp, "[%04d:%04d]  %04d-%02d-%02d %02d:%02d:%02d-%03d  ", GetCurrentProcessId(), GetCurrentThreadId(), localTime.wYear, localTime.wMonth, localTime.wDay, localTime.wHour, localTime.wMinute, localTime.wSecond, localTime.wMilliseconds);

			switch (type)
			{
			case LOG_ERROR:
			case LOG_LOG_ERROR:
				sprintf(fileMsg, "[error]\t");
				break;
			case LOG_WARNING:
			case LOG_LOG_WARNING:
				sprintf(fileMsg, "[warn]\t");
				break;
			case LOG_VERBOSE:
			case LOG_LOG_VERBOSE:
				sprintf(fileMsg, "[verb]\t");
				break;
			case LOG_DEBUG:
			case LOG_LOG_DEBUG:
				sprintf(fileMsg, "[debug]\t");
				break;
			default:
				sprintf(fileMsg, "[info]\t");
				break;
			}

			fileMsgLen = strlen(fileMsg);

			if (contextLen)
			{
				sprintf(fileMsg + fileMsgLen, "[");
				fileMsgLen++;
				memcpy(fileMsg + fileMsgLen, contextStr, contextLen);
				fileMsgLen += contextLen;
				sprintf(fileMsg + fileMsgLen, "] ");
				fileMsgLen += 2;
			}

			if (prefixLen)
			{
				memcpy(fileMsg + fileMsgLen, prefixStr, prefixLen);
				fileMsgLen += prefixLen;
			}

			if (msgLen)
			{
				memcpy(fileMsg + fileMsgLen, msgStr, msgLen);
				fileMsgLen += msgLen;
			}

			memset(fileMsg + fileMsgLen, 0, 1);

			clean = GetLastError() == 0;

			EnterCriticalSection(&criticalSection);

			if (loggingUser->logStream == NULL)
			{
				char *file2Open = NULL;

				if (loggingUser->dedicatedLogFile)
				{
					size_t len = strlen((char*)logFile) + 24;
					char *extension = strstr((char*)logFile, ".");

					file2Open = (char*)malloc(sizeof(char) * len);

					memset(file2Open, 0, len);

					sprintf(file2Open, "%s\0", (char*)logFile);
					sprintf(file2Open + (extension - (char*)logFile), "_User[%d]%s\0", loggingUser->user, extension);
				}
				else
				{
					file2Open = (char*)malloc(sizeof(char) * (strlen((char*)logFile) + 1));
					sprintf(file2Open, "%s\0", (char*)logFile);
				}

				if (!(loggingUser->logStream = fopen(file2Open, "r")))
				{
					if ((loggingUser->logStream = fopen(file2Open, "a")))
					{
						fputs(idAndTimestamp, loggingUser->logStream);
						fputs(SCAPA_VERSION, loggingUser->logStream);
						fputc('\n', loggingUser->logStream);
					}
				}
				else
					freopen(file2Open, "a", loggingUser->logStream);

				free(file2Open);
			}

			if (loggingUser->logStream)
			{
				fputs(idAndTimestamp, loggingUser->logStream);

				va_start(list, msg);
				vfprintf(loggingUser->logStream, fileMsg, list);
				va_end(list);

				fputs("\n", loggingUser->logStream);

				fflush(loggingUser->logStream);
			}

			LeaveCriticalSection(&criticalSection);

			if (clean && GetLastError() == ERROR_ALREADY_EXISTS)
				SetLastError(0);

			free(fileMsg);
		}

		if (interactive)
		{
			// Log to dialog

			FILE *tmpFile = tmpfile();
			char* caption = (char*)malloc(strlen(prefixStr) + 16);
			char* text = NULL;
			size_t textSize = 0;

			switch (type)
			{
				case LOG_ERROR:
				case LOG_LOG_ERROR:
					sprintf(caption, "%sError", prefixStr);
					break;
				case LOG_WARNING:
				case LOG_LOG_WARNING:
					sprintf(caption, "%sWarning", prefixStr);
					break;
				case LOG_VERBOSE:
				case LOG_LOG_VERBOSE:
					sprintf(caption, "%sVerbose", prefixStr);
					break;
				case LOG_DEBUG:
				case LOG_LOG_DEBUG:
					sprintf(caption, "%sDebug", prefixStr);
					break;
				default:
					sprintf(caption, "%sInfo", prefixStr);
					break;
			}

			va_start(list, msg);
			vfprintf(tmpFile, msgStr, list);
			va_end(list);	

			textSize = ftell(tmpFile);

			text = (char*)malloc(textSize * 2);

			rewind(tmpFile);

			fgets(text, textSize * 2, tmpFile);

			fclose(tmpFile);

			MessageBox(NULL, text, caption, MB_OK);

			free(caption);
			free(text);
		}

		free(contextStr);
		free(prefixStr);
		free(msgStr);	
	}
}

BOOL Logger::LogUserById(LoggerUser *loggerUser)
{
	BOOL log = TRUE;

	if (loggerUser->loggingUserId >= 0)
		log = loggerUser->user == loggerUser->loggingUserId;

	return log;
}

BOOL Logger::MalloChar(char *methodDesc, void *engine,  LoggerUser *logData, char **str, int len)
{
	if((*str = (char *)malloc(sizeof(char) * len)) == NULL)
	{
		Log(engine, LOG_ERROR, GetLastError(), methodDesc, logData, "System Memory Allocation Failure - malloc() failed.");
		return FALSE;
	}
	
	return TRUE;
}

BOOL Logger::RealloChar(char *methodDesc, void *engine,  LoggerUser *logData, char **str, int len)
{
	if((*str = (char *)realloc(*str, sizeof(char) * len)) == NULL)
	{
		Log(engine, LOG_ERROR, GetLastError(), methodDesc, logData, "System Memory Allocation Failure - realloc() failed.");
		return FALSE;
	}

	return TRUE;
}

void Logger::trim(char *str, char **trm)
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

char* Logger::escapePercent(char *nocoded, int *len)
{
	char* encoded = NULL;

	if (nocoded && *len)
	{
		int nocodedLen = *len;
		int encodedLen = nocodedLen;

		for (int i = 0; i < nocodedLen; i++)
			if (nocoded[i] == '%')
				encodedLen += 1;

		encoded = (char*)malloc(encodedLen + 1);

		encodedLen = 0;

		for (int i = 0; i < nocodedLen; i++)
		{
			if (nocoded[i] == 0)
			{
				memset(encoded + (encodedLen++), '_', 1);
			}
			else
			{
				if (nocoded[i] == '%')
					memset(encoded + (encodedLen++), '%', 1);
				memset(encoded + (encodedLen++), nocoded[i], 1);
			}
		}
		memset(encoded + encodedLen, 0, 1);

		*len = encodedLen;
	}
	else
		*len = 0;

	return encoded;
}

char* Logger::GetLogLevelDesc(int logLevel)
{
	switch (logLevel)
	{
		case LOG_ERROR:
			return "error";
		case LOG_WARNING:
			return "warning";
		case LOG_INFO:
			return "info";
		case LOG_VERBOSE:
			return "verbose";
		default:
			return "debug";
	}
}

void Logger::logTimeout(DWORD val, char* desc, char** timeoutDesc)
{
	char* myDesc = NULL;

	if (desc && strlen(desc))
	{
		myDesc = (char*)malloc(sizeof(char) * (strlen(desc) + 1));
		sprintf(myDesc, "%s\0", desc);
	}
	else
	{
		myDesc = (char*)malloc(sizeof(char) * 24);
		sprintf(myDesc, "Unspecified-Timeout\0");
	}

	if (val > 0 && val < INFINITE)
	{
		*timeoutDesc = (char*)realloc(*timeoutDesc, sizeof(char) * (strlen(myDesc) + 48)); // you never know how long that timeout value might be - 48 characters seems pretty safe though
		sprintf(*timeoutDesc, "Timeout:[%lu ms (%s)]\0", val, myDesc);
	}
	else
	{
		*timeoutDesc = (char*)realloc(*timeoutDesc, sizeof(char) * (strlen(myDesc) + 24));
		sprintf(*timeoutDesc, "Timeout:[INFINITE (%s)]\0", myDesc);
	}

	free(myDesc);
}

void Logger::CopyLogData(LoggerUser *logData, LoggerUser *logDataCopy)
{
	initialise(logDataCopy);

	logDataCopy->logLevel = logData->logLevel;

	logDataCopy->user = logData->user;
	logDataCopy->loggingUserId = logData->loggingUserId;

	logDataCopy->dedicatedLogFile = logData->dedicatedLogFile;
	logDataCopy->logUserId = logData->logUserId;
	logDataCopy->logUserName = logData->logUserName;
	logDataCopy->logProtocol = logData->logProtocol;
	logDataCopy->logDomain = logData->logDomain;
	logDataCopy->logServer = logData->logServer;
	logDataCopy->logBroker = logData->logBroker;
	logDataCopy->logClient = logData->logClient;
	logDataCopy->logMetagent = logData->logMetagent;

	logDataCopy->protocol = (char *)realloc(logDataCopy->protocol, (int)strlen(logData->protocol) + 2);
	sprintf(logDataCopy->protocol, "%s\0", logData->protocol);

	logDataCopy->username = (char *)realloc(logDataCopy->username, (int)strlen(logData->username) + 1);
	sprintf(logDataCopy->username, "%s\0", logData->username);

	logDataCopy->address = (char *)realloc(logDataCopy->address, (int)strlen(logData->address) + 1);
	sprintf(logDataCopy->address, "%s\0", logData->address);

	logDataCopy->domain = (char *)realloc(logDataCopy->domain, (int)strlen(logData->domain) + 1);
	sprintf(logDataCopy->domain, "%s\0", logData->domain);

	logDataCopy->broker = (char *)realloc(logDataCopy->broker, (int)strlen(logData->broker) + 1);
	sprintf(logDataCopy->broker, "%s\0", logData->broker);

	logDataCopy->metagentHost = (char *)realloc(logDataCopy->metagentHost, (int)strlen(logData->metagentHost) + 1);
	sprintf(logDataCopy->metagentHost, "%s\0", logData->metagentHost);
}

BOOL Logger::CheckLogFilePath(char *filename)
{
	char methodDesc[] = "Logger::CheckLogFilePath";
	BOOL sts = FALSE;
	//char buf [1024];

	//sprintf(buf, "INPUT\naccess(%s, 2) = %d\0", filename, _access(filename, 2));
	//MessageBox(NULL, buf, methodDesc, MB_OK);

	if (_access(filename, 2) != -1)
	{
		sts = TRUE; // file already exists and is writeable
	}
	else
	{
		if (errno == ENOENT) // means path not found, as opposed to other possibilities access denied (EACCES), or invalid parameter (EINVAL)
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
				sts = TRUE; // No directory separator characters in path (file is at root of drive)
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

				//sprintf(buf, "1st Existing Path\naccess(%s, 0) = %d\0", existingPath, _access(existingPath, 0));
				//MessageBox(NULL, buf, methodDesc, MB_OK);

				if((_access(existingPath, 0)) != -1)
				{
					sts = TRUE; // Path exists
				}
				else
				{
					BOOL broken = FALSE;
					int dirCount = 0;
					
					while((_access(existingPath, 0)) == -1 && !broken)
					{
						char tmp[MAX_PATH];
						_strset(tmp, '\0');

						//sprintf(buf, "Dircount %d - Existing Path\naccess(%s, 0) = %d\0", dirCount, existingPath, _access(existingPath, 0));
						//MessageBox(NULL, buf, methodDesc, MB_OK);
						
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
							sts = TRUE;
					}
				}
			}

			if (sts)
			{
				// By this stage, all the directory structure should've been successfully created,
				// so we just need to check to see if we can actually write to the log file...

				BOOL fexists = fileExists(filename); // See if the file already exists
				
				FILE* f = fopen(filename, "a");		// If it doesn't already exist, this line will create it

				if (f != NULL)
					fclose(f);	// SUCCESS
				else
					sts = FALSE;

				if (!fexists)
					DeleteFile(filename);	// We want to delete any file created by fopen(), if it didn't already exist.
			}
		}
	}

	//sprintf(buf, "%s - Log file:[%s] %s be used\0", sts?"Success":"Failed", filename, sts?"can":"cannot");
	//MessageBox(NULL, buf, methodDesc, MB_OK);

	return sts;
}

BOOL fileExists(const char* filePath)
{
	struct stat buffer;

	return stat(filePath, &buffer) == 0;
}

void ctxAppend(char** ctx, size_t* ctxLen, char* name, char* data)
{
	if (data)
	{
		size_t dataLen = data ? strlen(data) : 0;

		if (dataLen)
		{
			size_t nameLen = name ? strlen(name) : 0;

			*ctx = (char*)realloc(*ctx, *ctxLen + nameLen + dataLen + 16);

			if (*ctxLen)
			{
				sprintf(*ctx + *ctxLen, ", ");
				*ctxLen += 2;
			}

			if (nameLen)
			{
				sprintf(*ctx + *ctxLen, "%s:", name);
				*ctxLen += nameLen + 1;

			}

			memcpy(*ctx + *ctxLen, data, dataLen);
			*ctxLen += dataLen;

			memset(*ctx + *ctxLen, 0, 1);
		}
	}
}


