#include "scapaapi.hpp"
#include "winerror.h"

static CRITICAL_SECTION criticalSection;

#define SCAPA_LOGGING_REGKEY	"SOFTWARE\\Scapa\\Logging"

HMODULE ntdlllib = NULL;

Logger::Logger(void)
{
	DWORD  computerNameCharCount = MAX_COMPUTERNAME_LENGTH + 1;
	TCHAR computerName[MAX_COMPUTERNAME_LENGTH + 1];
	unsigned long userNameLen = UNLEN;
	char userName[UNLEN + 1];
	int i=0;

	file = NULL;
	level = LOG_WARNING;
	logArgMaxLen = DEFAULT_LOGGER_MAX_ARG_LEN;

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

	for (i=0; i<MAX_ERRORS; i++)
	{
		errors[i].id = 0;
		errors[i].msg = NULL;
	}

	errorIndex = 0;

	ntdlllib = LoadLibrary("NTDLL.DLL");
}

Logger::~Logger(void)
{
	int i=0;

	free(file);
	free(user);
	free(host);

	for (i=0; i<MAX_ERRORS; i++)
		free(errors[i].msg);

	DeleteCriticalSection(&criticalSection);
}

void Logger::SetLogLevel(int logLevel)
{
	level = logLevel;
}

int Logger::GetLogLevel()
{
	return level;
}

void Logger::SetLogArgMaxLen(int maxLen)
{
	logArgMaxLen = maxLen;
}

int Logger::GetLogArgMaxLen()
{
	return logArgMaxLen;
}

char* Logger::GetHostName()
{
	return host;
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
			char lastChar;
			int errId = 0, errMsgLen = 0;

			len = strlen(logFile) + strlen(scapaLogDir) + strlen(lpLogPathBuffer);

			file = (char*)realloc(file, sizeof(char) * (len + 10));

			lastChar = lpLogPathBuffer[strlen(lpLogPathBuffer - 1)];

			sprintf((char*)file, "%s%s%s\\%s\0", lpLogPathBuffer, (lastChar == '\\' || lastChar == '/') ? "" : "\\", scapaLogDir, logFile);

			if (foundValidLocation = (checkFilePath(NULL, &errId, &errMsgLen, "SetLogFile", (char*)file) == 0))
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

int parseLogLevel(char *logLevelStr)
{
	int logLevel = -1;

	if (logLevelStr && strcmp(logLevelStr, ""))
	{
		if (strcmp(logLevelStr, "0") == 0)	// Zero is a special case because we can't rely on atoi() to parse zero (atoi returns 0 for any string it can't parse as a number).
			logLevel = LOG_ERROR;
		else
		{
			if (strstr(logLevelStr, "DEBUG") || strstr(logLevelStr, "debug") || atoi(logLevelStr) >= LOG_DEBUG)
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

char* GetLogLevelDesc(int logLevel)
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

		if ((result = RegQueryValueEx(hkScapa, name, NULL, NULL, (LPBYTE)val, &sz)) == ERROR_SUCCESS)
			logLevel = parseLogLevel(val);

		RegCloseKey(hkScapa);
	}

	return logLevel;
}

void Logger::InitLogLevel(char* methodDesc)
{
	char* name = "SCAPA_API_LOGLEVEL";
	char logLevelSourceDesc[256];
	
	level = -1;

	// We check 4 different registry locations in total.
	// All 4 have the same key-path and name, but we look in both the HKEY_CURRENT_USER and HKEY_LOCAL_MACHINE hives for each. Plus we check both the 64bit and 32bit hive for each. 
	
	if ((level = GetRegistryLogLevel(HKEY_CURRENT_USER, SCAPA_LOGGING_REGKEY, name, TRUE)) < 0)
	{
		if ((level = GetRegistryLogLevel(HKEY_CURRENT_USER, SCAPA_LOGGING_REGKEY, name, FALSE)) < 0)
		{
			if ((level = GetRegistryLogLevel(HKEY_LOCAL_MACHINE, SCAPA_LOGGING_REGKEY, name, TRUE)) < 0)
			{
				if ((level = GetRegistryLogLevel(HKEY_LOCAL_MACHINE, SCAPA_LOGGING_REGKEY, name, TRUE)) < 0)
				{
					// Nothing valid found in any of the 4 registry locations, so finally we check the environment

					DWORD result = 0;
					char envLogLevel[16];
					int errId = 0;
					int errMsgLen = 0;

					memset(envLogLevel, 0, 16);

					result = GetEnvironmentVariable(name, envLogLevel, 16);

					if (result > 0 && result < 16 && (level = parseLogLevel(envLogLevel)) >= 0)
						sprintf(logLevelSourceDesc, "from environment variable '%s'", name);
					else
					{
						level = LOG_WARNING;
						sprintf(logLevelSourceDesc, "default");
					}
				}
				else
					sprintf(logLevelSourceDesc, "from 32bit registry value '%s\\%s\\%s'", "HKEY_LOCAL_MACHINE", SCAPA_LOGGING_REGKEY, name);
			}
			else
				sprintf(logLevelSourceDesc, "from 64bit registry value '%s\\%s\\%s'", "HKEY_LOCAL_MACHINE", SCAPA_LOGGING_REGKEY, name);
		}
		else
			sprintf(logLevelSourceDesc, "from 32bit registry value '%s\\%s\\%s'", "HKEY_CURRENT_USER", SCAPA_LOGGING_REGKEY, name);
	}
	else
		sprintf(logLevelSourceDesc, "from 64bit registry value '%s\\%s\\%s'", "HKEY_CURRENT_USER", SCAPA_LOGGING_REGKEY, name);

	if (level >= LOG_INFO)
	{
		int errId = 0;
		int errMsgLen = 0;

		Log(NULL, LOG_INFO, 0, 0, &errId, &errMsgLen, methodDesc, "Startup-LogLevel: %d '%s', (%s)", level, GetLogLevelDesc(level), logLevelSourceDesc);
	}
}

char *escapePercent(char *nocoded)
{
	int i = 0;
	int nocodedLen = strlen(nocoded);
	int encodedLen = nocodedLen;
	char * encoded = NULL;

	for (i = 0; i < nocodedLen; i++)
		if (nocoded[i] == '%')
			encodedLen += 1;

	encoded = (char *)malloc(sizeof(char) * (encodedLen + 1));
	memset(encoded, 0, sizeof(char) * (encodedLen + 1));

	encodedLen = 0;

	for (i = 0; i < nocodedLen; i++)
	{
		if (nocoded[i] == '%')
		{
			sprintf(encoded + (sizeof(char) * encodedLen++), "%%%c", nocoded[i]);
			encodedLen += 1;
		}
		else
			sprintf(encoded + (sizeof(char) * encodedLen++), "%c", nocoded[i]);
	}

	return encoded;
}

BOOL Logger::doLog(ScapaAPIClient *client, int type, short mode)
{
	// mode 0 = either
	// mode 1 = log to engine
	// mode 2 = log to file
	
	boolean forced = type == LOG_ERROR || type >= LOG_LOG;

	if (client == NULL)
		return mode == 1 ? FALSE : (forced || type <= level);
	else if (forced || type <= client->logLevel)
		return mode == 0 ? (client->logToCBE || client->logToFile) : (mode == 1 ? client->logToCBE : client->logToFile);
	
	return false;
}

int Logger::Log(ScapaAPIClient* client, int type, int lastError, int errType, int* errId, int* errMsgLen, const char * component, char *msg, ...)
{
	int rtn = 0;

	if (doLog(client, type, 0))
	{
		char *modifiedMsg = NULL;	// The modifiedMsg is the msg argument, modified to include the system error text, if any.
		size_t msgLen = strlen(msg);
		char *componentString = NULL;	// The componentString is the component argument, modified to either place a delimiter sequence (' - ') on the end, or handle its being null
		size_t componentStringLen = 0;

		va_list list;

		if (lastError > 0)
		{
			LPTSTR lpMsgBuf;
			size_t sysErrMsgLen = 0;

			if ((sysErrMsgLen = FormatMessage(FORMAT_MESSAGE_ALLOCATE_BUFFER | FORMAT_MESSAGE_FROM_SYSTEM | FORMAT_MESSAGE_IGNORE_INSERTS, NULL, lastError, MAKELANGID(LANG_NEUTRAL, SUBLANG_DEFAULT), (LPTSTR)&lpMsgBuf, 0, NULL)) > 0)
			{
				char sysErrIntro[48];
				char *trimmedErrorMsg = NULL;
				size_t modLen = 0;
				size_t sysErrIntroLen = 0;

				Trim(lpMsgBuf, &trimmedErrorMsg);

				sysErrMsgLen = strlen(trimmedErrorMsg);

				sprintf(sysErrIntro, " [Last System Error:%d - \0", lastError);
				sysErrIntroLen = strlen(sysErrIntro);

				modifiedMsg = (char*)malloc(sizeof(char) * (msgLen + sysErrIntroLen + sysErrMsgLen + 2));

				memcpy(modifiedMsg, msg, sizeof(char) * msgLen);
				modLen += msgLen;

				memcpy(modifiedMsg + (sizeof(char) * modLen), sysErrIntro, sizeof(char) * sysErrIntroLen);
				modLen += sysErrIntroLen;

				memcpy(modifiedMsg + (sizeof(char) * modLen), trimmedErrorMsg, sizeof(char) * sysErrMsgLen);
				modLen += sysErrMsgLen;

				memcpy(modifiedMsg + (sizeof(char) * modLen), "]\0", sizeof(char) * 2);
				modLen += 1;

				msgLen = modLen;

				free(trimmedErrorMsg);
				LocalFree(lpMsgBuf);
			}
			else
			{
				char sysErr[96];
				size_t sysErrLen = 0;

				sprintf(sysErr, " [Last System Error:%d (No system error message available)]\0", lastError);
				sysErrLen = strlen(sysErr);

				modifiedMsg = (char*)malloc(sizeof(char) * (msgLen + sysErrLen + 1));

				memcpy(modifiedMsg, msg, sizeof(char) * msgLen);
				memcpy(modifiedMsg + (sizeof(char) * msgLen), sysErr, sizeof(char) * sysErrLen + 1);

				msgLen += sysErrLen;
			}

			SetLastError(0);
		}
		else
		{
			modifiedMsg = (char*)malloc(sizeof(char) * (msgLen + 1));
			memcpy(modifiedMsg, msg, msgLen);
			memset(modifiedMsg + (sizeof(char) * msgLen), 0, 1);
		}

		// The component string provides context to the message, and so, if present, it should
		// precede the message (separated by a dash),  but it could be null or empty
		if (component != NULL && strlen(component) > 0)
		{
			componentStringLen = strlen(component) + 3;
			componentString = (char*)malloc(sizeof(char) * (componentStringLen + 1));
			sprintf(componentString, "%s - \0", component);
		}
		else
		{
			componentStringLen = 0;
			componentString = (char*)malloc(sizeof(char));
			memset(componentString, 0, 1);
		}

		EnterCriticalSection(&criticalSection);

		if (type == LOG_ERROR)
		{
			// This is where we store the error message in an errors table, so it can be retrieved later.
			// The table has a limited size and a FILO interface so errors in the table will be overwritten with new Errors after a period of time.

			Error* error = &errors[errorIndex];

			FILE* tmpFile = tmpfile();

			*errMsgLen = strlen(componentString);

			if (tmpFile)	// Ideally, we'll write the message (with va_args processing) to a new tmp file, so we can easily get the full message string, and its length.
			{
				// Write to file
				va_start(list, msg);
				vfprintf(tmpFile, modifiedMsg, list);
				va_end(list);

				// Get file length
				fseek(tmpFile, 0, SEEK_END);
				*errMsgLen += (int)ftell(tmpFile);
				rewind(tmpFile);

				// Reallocate memory
				error->msg = (char*)realloc(error->msg, sizeof(char) * (*errMsgLen + 1));
				memset(error->msg, 0, (*errMsgLen + 1));

				sprintf(error->msg, "%s\0", componentString);

				// Read file contents into memory
				fread(error->msg + (sizeof(char) * strlen(error->msg)), sizeof(char), *errMsgLen, tmpFile);

				fclose(tmpFile);
			}
			else	// Otherwise, will just have to ignore any va_args
			{
				*errMsgLen += strlen(modifiedMsg);

				error->msg = (char*)realloc(error->msg, sizeof(char) * (*errMsgLen + 1));

				sprintf(error->msg, "%s%s\0", componentString, modifiedMsg);
			}

			error->id = NewErrorID();	// Generate a unique ID for the error message

			*errId = error->id;

			// Increment the errorIndex, wrapping around if necessary
			if (++errorIndex == MAX_ERRORS)
				errorIndex = 0;

			rtn = errType;	// It is important to return the error type
		}

		//if (doLog(client, type, 0))
		{
			// Further message context is provided by the Logger's user and host, which could also be null,
			// or the logger could be configured not to display them.
			
			char* logDataMsg = (char*)malloc(sizeof(char));	// The logDataMsg is basically a list of logged properties. Username and/or hostname in fact.
			size_t logDataMsgLen = 0;
			char* typedMsg = NULL;	// The typedMsg is the string ultimately passed into the variable args interface of the logging implementation (engine and/or file). It is constructed from the other strings.
			size_t len = 0;
			size_t typeLen = 0;

			memset(logDataMsg, 0, sizeof(char));

			if (user && strcmp(user, "") && (client == NULL || client->showUserId))
			{
				logDataMsgLen = strlen(user) + 6;
				logDataMsg = (char*)malloc(sizeof(char) * (logDataMsgLen + 1));
				sprintf(logDataMsg, "[User:%s\0", user);
			}
			if (host != NULL && strcmp(host, "") && (client == NULL || client->showClient))
			{
				size_t tmp = (logDataMsgLen > 0 ? 2 : 1) + strlen(host) + 5;
				logDataMsg = (char*)realloc(logDataMsg, sizeof(char) * (logDataMsgLen + tmp + 1));
				sprintf(logDataMsg + (logDataMsgLen * sizeof(char)), "%sHost:%s\0", logDataMsgLen > 0 ? ", " : "[", host);
				logDataMsgLen += tmp;
			}
			if (logDataMsgLen > 0)
			{
				sprintf(logDataMsg + (logDataMsgLen * sizeof(char)), "] \0");
				logDataMsgLen += 2;
			}

			// Now we can know how big the overall log message will be, and allocate memory accordingly
			typedMsg = (char*)malloc(sizeof(char) * (strlen("[warning]") + componentStringLen + logDataMsgLen + msgLen + 4));

			switch (type)
			{
				case LOG_WARNING:
				case LOG_LOG_WARNING:
					memcpy(typedMsg, "[warning] ", (typeLen = 10));
					break;
				case LOG_ERROR:
				case LOG_LOG_ERROR:
					memcpy(typedMsg, "[error] ", (typeLen = 8));
					break;
				default:
					memcpy(typedMsg, "[info] ", (typeLen = 7));
					break;
			}
			
			len = typeLen;

			if (logDataMsgLen > 0)
			{
				memcpy(typedMsg + (sizeof(char) * len), logDataMsg, (sizeof(char) * logDataMsgLen));
				len += logDataMsgLen;
			}

			if (componentStringLen > 0)
			{
				memcpy(typedMsg + (sizeof(char) * len), componentString, (sizeof(char) * componentStringLen));
				len += componentStringLen;
			}

			if (msgLen > 0)
			{
				memcpy(typedMsg + (sizeof(char) * len), modifiedMsg, (sizeof(char) * msgLen));
				len += msgLen;
			}

			memset(typedMsg + (sizeof(char) * len), 0, sizeof(char));

			// Log to Scapa Engine
			if (doLog(client, type, 1) && client->scapaEngineHandle != NULL)
			{
				va_start(list, msg);
				SE_VPrintf(client->scapaEngineHandle, typedMsg, list);
				va_end(list);
			}

			// Log to File
			if (doLog(client, type, 2) && file != NULL)
			{
				FILE* logStream = fopen((char*)file, "a");

				if (logStream != NULL)
				{
					char buf[64];
					SYSTEMTIME localTime;

					GetLocalTime(&localTime);
					sprintf(buf, "[%04d:%04d]  %04d-%02d-%02d %02d:%02d:%02d-%03d  \0", GetCurrentProcessId(), GetCurrentThreadId(), localTime.wYear, localTime.wMonth, localTime.wDay, localTime.wHour, localTime.wMinute, localTime.wSecond, localTime.wMilliseconds);
					fputs(buf, logStream);

					memset(typedMsg + (sizeof(char) * (typeLen-1)), '\t', 1);	// Replace the space after the log-type, with a tab

					va_start(list, msg);
					vfprintf(logStream, typedMsg, list);
					va_end(list);
					fputs("\n", logStream);
					fclose(logStream);
				}
			}

			free(logDataMsg);
			free(typedMsg);
		}

		LeaveCriticalSection(&criticalSection);

		free(componentString);
		free(modifiedMsg);
	}

	return rtn;
}

char* Logger::GetNTStatusMsg(ULONG ntStatus)
{
	char* msg = NULL;

	LPTSTR lpMsgBuf = NULL;
	size_t sysErrMsgLen = 0;

	if (ntdlllib && (sysErrMsgLen = FormatMessage(FORMAT_MESSAGE_ALLOCATE_BUFFER | FORMAT_MESSAGE_FROM_SYSTEM | FORMAT_MESSAGE_IGNORE_INSERTS | FORMAT_MESSAGE_FROM_HMODULE, ntdlllib, ntStatus, MAKELANGID(LANG_NEUTRAL, SUBLANG_DEFAULT), (LPTSTR)&lpMsgBuf, 0, NULL)) > 0)
	{
		char sysErrIntro[48];
		char *trimmedErrorMsg = NULL;
		size_t msgLen = 0;
		size_t sysErrIntroLen = 0;

		Trim(lpMsgBuf, &trimmedErrorMsg);

		sysErrMsgLen = strlen(trimmedErrorMsg);

		sprintf(sysErrIntro, "System Error:0x%x - \0", ntStatus);
		sysErrIntroLen = strlen(sysErrIntro);

		msg = (char*)malloc(sysErrIntroLen + sysErrMsgLen + 1);

		memcpy(msg + msgLen, sysErrIntro, sysErrIntroLen);
		msgLen += sysErrIntroLen;

		memcpy(msg + msgLen, trimmedErrorMsg, sysErrMsgLen);
		msgLen += sysErrMsgLen;

		memcpy(msg + msgLen, "\0", 1);

		free(trimmedErrorMsg);
		LocalFree(lpMsgBuf);
	}
	else
	{
		msg = (char*)malloc(64);
		sprintf(msg, "System Error:0x%x - No error message found", ntStatus);
	}
	
	return msg;
}


void Logger::Trim(char *str, char **trm)
{
	char* c = str;
	int trimmedFromStart = 0;
	size_t trimmedLength;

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
	trimmedLength = sizeof(char) * ((c - str) + 2 - trimmedFromStart);
	*trm = (char*)malloc(trimmedLength);
	
	// Move the trimmed string into the output argument
	memset(*trm, 0, trimmedLength);
	memmove(*trm, str + (sizeof(char) * trimmedFromStart), trimmedLength-1);
}

/*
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
*/

int Logger::GetErrorIndex(int id)
{
	int index = 0;

	while (index < MAX_ERRORS && errors[index].id != id)
		index++;

	return index;
}

int Logger::NewErrorID()
{
	int id = NewID();

	while (GetErrorIndex(id) < MAX_ERRORS)
		id = NewID();

	return id;
}

int Logger::NewID()
{
	int id = 0;
	
	while (!id)
		id = GetTickCount();

	if (id < 0)
		id *= -1;

	return id;
}

int Logger::GetErrorMessage(int id, char* msg, unsigned int* capacity)
{
	int rtn = 0;
	char* myMethodDesc = (char*)malloc(sizeof(char) * 64);
	int errId = 0;
	int errMsgLen = 0;
	char* myMsg = NULL;
	BOOL msgFound = FALSE;

	sprintf(myMethodDesc, "GetErrorMessage(ERR%d, Capacity:%d)", id, *capacity);

	if (id > 0)
	{
		if (*capacity > 0)
		{
			int len = 0, size = 0;

			if (*capacity > 1)	
			{
				int errorIndex = GetErrorIndex(id);

				if (errorIndex >= 0 && errorIndex < MAX_ERRORS)
				{
					Error err = errors[errorIndex];

					Log(NULL, LOG_DEBUG, 0, 0, &errId, &errMsgLen, myMethodDesc, "Found ERR%d at Errors[%d], Len:[%d], Msg:[%s]", id, errorIndex, (err.msg ? strlen(err.msg) : 0), (err.msg ? err.msg : ""));

					if (err.msg)
					{
						len = strlen(err.msg);

						if (len)
						{
							myMsg = err.msg;
							msgFound = TRUE;
						}
						else
						{
							myMsg = (char*)malloc(sizeof(char) * 48);
							sprintf(myMsg, "Empty message found for Error ID: %d\0", id);
						}
					}
					else
					{
						myMsg = (char*)malloc(sizeof(char) * 48);
						sprintf(myMsg, "Null message found for Error ID: %d\0", id);
					}
				}
				else
				{
					myMsg = (char*)malloc(sizeof(char) * 48);
					sprintf(myMsg, "No message found for Error ID: %d\0", id);
				}
			}
			else
			{
				Log(NULL, LOG_ERROR, 0, ERRTYPE_USEAGE, &errId, &errMsgLen, myMethodDesc, "Capacity cannot be less than 2");

				myMsg = (char*)malloc(sizeof(char));
				sprintf(myMsg, "\0");
			}

			len = strlen(myMsg);

			size = len > ((int)*capacity - 1) ? *capacity : (len+1);

			memcpy((void*)msg, (const void*)myMsg, size);

			*capacity = len + 1;
		}
		else
			Log(NULL, LOG_ERROR, 0, ERRTYPE_USEAGE, &errId, &errMsgLen, myMethodDesc, "Capacity cannot be less than 2");
	}
	else
		Log(NULL, LOG_ERROR, 0, ERRTYPE_USEAGE, &errId, &errMsgLen, myMethodDesc, "Error ID must be greater than zero");

	if (!msgFound)
	{
		free(myMsg); // Only free myMsg if its not been found in the table, in which case its just a temporary buffer (which should be free'd)

		rtn = 1;
	}

	free(myMethodDesc);

	return rtn;
}

void Logger::GetErrTypeName(int errType, char* name, unsigned int* capacity)
{
	char result[MAX_ERRTYPE_NAME_LEN];

	memset(result, NULL, MAX_ERRTYPE_NAME_LEN);
	memset(name, NULL, *capacity);

	if (errType == NULL)
		sprintf(result, "No\0");
	else if (errType == ERRTYPE_INTERNAL)
		sprintf(result, "Internal\0");
	else if (errType == ERRTYPE_USEAGE)
		sprintf(result, "Useage\0");
	else if (errType == ERRTYPE_CONNECTIVITY)
		sprintf(result, "Connectivity\0");
	else if (errType == ERRTYPE_ENVIRONMENT)
		sprintf(result, "Environmental\0");
	else if (errType == ERRTYPE_VERSION)
		sprintf(result, "Versioning\0");
	else if (errType == ERRTYPE_CAPACITY)
		sprintf(result, "Capacity\0");
	else if (errType == ERRTYPE_USERDEF)
		sprintf(result, "User Defined\0");
	else if (errType == ERRTYPE_NULL)
		sprintf(result, "Null-Data\0");
	else if (errType == ERRTYPE_BOUNDS)
		sprintf(result, "Out-Of-Bounds\0");
	else if (errType == ERRTYPE_TYPE)
		sprintf(result, "Data-Type\0");
	else if (errType == ERRTYPE_TIMEOUT)
		sprintf(result, "Timeout\0");
	else if (errType == ERRTYPE_DATA)
		sprintf(result, "Data\0");

	else if (errType == ERRTYPE_TESTCONFIG)
		sprintf(result, "Test Configuration\0");
	else if (errType == ERRTYPE_TESTCOMPILE)
		sprintf(result, "Test Compilation\0");
	else if (errType == ERRTYPE_TESTDISTRIB)
		sprintf(result, "Test Distribution\0");
	else if (errType == ERRTYPE_TESTINI)
		sprintf(result, "Test Initialisation\0");
	else if (errType == ERRTYPE_TESTEXE)
		sprintf(result, "Test Execution\0");
	else if (errType == ERRTYPE_TESTFIN)
		sprintf(result, "Test Finalisation\0");
	else
		sprintf(result, "Unrecognised\0");
	
	sprintf(result, "%s Error\0", result);

	if (*capacity > 1)
	{
		int size = strlen(result) + 1;
		
		size = size > ((int)*capacity) ? *capacity : size;

		memcpy((void*)name, (const void*)result, size-1);
	}

	*capacity = strlen(result) + 1;
}


