#pragma once

#include "logging.h"
#include <windows.h>
#include <corecrt_io.h>
#include <direct.h>
#include <stdio.h>

int logLevel = LOG_WARNING;
char* logFile = NULL;

void Trim(char *str, char **trm);
BOOL checkFilePath(char* methodDesc, char *filepath);

void Log(int type, int lastError, const char * component, char *msg, ...)
{
	if (type <= logLevel || type > LOG_DEBUG)
	{
		va_list list;
		char *modifiedMsg = NULL;
		int errCode = lastError;
		char *logDataMsg = NULL;
		char *componentString = NULL;

		if (errCode > 0)
		{
			// Get Windows error message from errCode
			LPTSTR lpMsgBuf;
			size_t len;

			if (FormatMessage(FORMAT_MESSAGE_ALLOCATE_BUFFER | FORMAT_MESSAGE_FROM_SYSTEM | FORMAT_MESSAGE_IGNORE_INSERTS, NULL, errCode, MAKELANGID(LANG_NEUTRAL, SUBLANG_DEFAULT), (LPTSTR)&lpMsgBuf, 0, NULL))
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

		if (type == LOG_ERROR)
		{
			printf(componentString);

			va_start(list, msg);
			vprintf(modifiedMsg, list);
			va_end(list);
			
			printf("\n");
		}

		logDataMsg = (char*)malloc(sizeof(char) * 256);
		sprintf(logDataMsg, "\0");

		if (strlen(logDataMsg) > 0)
			sprintf(logDataMsg + (strlen(logDataMsg) * sizeof(char)), "] \0");

		//EnterCriticalSection(&criticalSection);

		if (logFile != NULL)
		{
			FILE* f = fopen((char*)logFile, "a");

			if (f != NULL)
			{
				char *buf;
				char * typedMsg = (char*)malloc(sizeof(char) * (strlen(modifiedMsg) + strlen("[warning]") + strlen(componentString) + strlen(logDataMsg) + 16));

				switch (type)
				{
				case LOG_ERROR:
					sprintf(typedMsg, "%s\t%s%s%s\0", "[error]", logDataMsg, componentString, modifiedMsg);
					break;
				case LOG_WARNING:
					sprintf(typedMsg, "%s\t%s%s%s\0", "[warn]", logDataMsg, componentString, modifiedMsg);
					break;
				case LOG_INFO:
					sprintf(typedMsg, "%s\t%s%s%s\0", "[info]", logDataMsg, componentString, modifiedMsg);
					break;
				case LOG_VERBOSE:
					sprintf(typedMsg, "%s\t%s%s%s\0", "[verb]", logDataMsg, componentString, modifiedMsg);
					break;
				case LOG_DEBUG:
					sprintf(typedMsg, "%s\t%s%s%s\0", "[debug]", logDataMsg, componentString, modifiedMsg);
					break;
				default:
					sprintf(typedMsg, "%s\t%s%s%s\0", "[info]", logDataMsg, componentString, modifiedMsg);
					break;
				}

				if ((buf = (char *)malloc(sizeof(char) * 64)) != NULL)
				{
					SYSTEMTIME localTime;
					GetLocalTime(&localTime);

					sprintf(buf, "[%04d:%04d]  %04d-%02d-%02d %02d:%02d:%02d-%03d  \0", GetCurrentProcessId(), GetCurrentThreadId(), localTime.wYear, localTime.wMonth, localTime.wDay, localTime.wHour, localTime.wMinute, localTime.wSecond, localTime.wMilliseconds);

					fputs(buf, f);
					free(buf);
				}

				va_start(list, msg);
				vfprintf(f, typedMsg, list);
				va_end(list);

				fputs("\n", f);

				fclose(f);

				free(typedMsg);
			}
		}

		//LeaveCriticalSection(&criticalSection);

		free(componentString);
		free(logDataMsg);
		free(modifiedMsg);
	}
}

void Trim(char *str, char **trm)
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
	memmove(*trm, str + (sizeof(char) * trimmedFromStart), trimmedLength - 1);
}

void logArgs(char* methodDesc, int argc, char* argv[])
{
	if (logLevel >= LOG_DEBUG)
	{
		char* buf;
		int bufSz = 64 + (argc * 16);
		int bufLen = 0;

		for (int i = 0; i < argc; i++)
			bufSz += strlen(argv[i]);

		buf = (char*)malloc(bufSz);

		sprintf(buf, "Args:%d - ", argc);

		bufLen = strlen(buf);

		for (int i = 0; i < argc; i++)
		{
			if (i > 0)
			{
				sprintf(buf + bufLen, ", ");
				bufLen += strlen(buf + bufLen);
			}

			sprintf(buf + bufLen, "Arg#%d:[%s]", i, argv[i]);
			bufLen += strlen(buf + bufLen);
		}

		Log(LOG_DEBUG, 0, methodDesc, buf);

		free(buf);
	}
}

void setLogFile(const char *baseName)
{
	TCHAR lpLogPathBuffer[MAX_PATH];
	size_t len;

	char scapaLogDir[] = "Scapa\\Logs";

	BOOL foundValidLocation = FALSE;
	int envCount = 5;
	int i = 0;

	const char* env[] = { "SCAPA_LOGGING", "ALLUSERSPROFILE", "USERPROFILE", "SCAPA_INST", "HOMEDRIVE" };

	for (i = 0; i <= envCount && !foundValidLocation; i++)
	{
		if (foundValidLocation = i < envCount ? GetEnvironmentVariable(env[i], lpLogPathBuffer, sizeof(lpLogPathBuffer)) : GetTempPath(MAX_PATH, lpLogPathBuffer))
		{
			char lastChar;
			int errId = 0, errMsgLen = 0;

			len = strlen(baseName) + 4 + strlen(scapaLogDir) + strlen(lpLogPathBuffer);

			logFile = (char*)realloc(logFile, sizeof(char) * (len + 10));

			lastChar = lpLogPathBuffer[strlen(lpLogPathBuffer - 1)];

			sprintf((char*)logFile, "%s%s%s\\%s.log\0", lpLogPathBuffer, (lastChar == '\\' || lastChar == '/') ? "" : "\\", scapaLogDir, baseName);

			if (foundValidLocation = checkFilePath("SetLogFileLocation", (char*)logFile))
			{
				//if (deleteFile)
				//	DeleteFile((char*)logFile);
			}
		}
	}
}

BOOL checkFilePath(char* methodDesc, char *filepath)
{
	// Here we create any intermediate folder structure in the specified filepath

	// Since _mkdir does not create intermediate directories recursively (only the last directory on its specified path), we have to call _mkdir on each directory in turn.
	// We do this by progressively copying our filepath into a temporary buffer (tmp) and calling _mkdir on our buffer just before we copy the next separator character ('/' or '\').

	BOOL rtn = TRUE;

	int len = strlen(filepath);

	//printf("\nCheckFilePath:[%s]", logFile);

	if (len > 0)
	{
		if (_access(filepath, 0) != 0)
		{
			char* tmp = (char*)malloc(len + 1);
			BOOL tmpStarted = FALSE;
			int i = 0;

			memset(tmp, 0, len + 1);

			if (len > 1 && filepath[0] == '\\' && filepath[1] == '\\')
			{
				// Special case of leading double backslash, meaning a mapped network drive, e.g. '\\host-name\share-name\folder1\file.txt'.
				// We basically have to copy everything up to (and including) the slash character between the host-name and share-name before we can rely on the _access and _mkdir functions wrt the rest of the path

				tmp[i++] = '\\';
				tmp[i++] = '\\';

				while (i < len && filepath[i] != '\\' && filepath[i] != '/')
				{
					tmp[i] = filepath[i];
					i++;
				}

				if (i < len)
				{
					tmp[i] = filepath[i];
					i++;
				}
			}

			for (; i < len && rtn; i++)
			{
				if ((filepath[i] == '\\' || filepath[i] == '/') && tmpStarted)
				{
					//logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Access:[%s]", tmp);

					if (_access(tmp, 0) != 0)
						if (_mkdir(tmp) != 0 && errno != EEXIST)
						{
							rtn = FALSE;
							Log(LOG_ERROR, errno, methodDesc, "Unable to create directory '%s'", tmp);
						}
				}

				if (rtn)
				{
					tmp[i] = filepath[i];
					tmpStarted = TRUE;
				}
			}
		}
	}
	else
	{
		rtn = FALSE;
		Log(LOG_ERROR, 0, methodDesc, "Supplied file-path is empty");
	}

	return rtn;
}
