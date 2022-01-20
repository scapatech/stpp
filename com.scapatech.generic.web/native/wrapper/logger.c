#include "web.h"

//char* describeRequonse(HttpRequest lastRequest, BOOL isRequest, BOOL includeHeader, BOOL includeBody, int truncationLimit);

void Log(SE_HANDLE *engine, int type, int lastError, PRErrorCode nsprError, char * component, LogData logData, char *msg, ...)
{
	char* method = component;
	int methodLen = 0;
	int loop = 0;
	int tmpLen = 0;
	BOOL cachedMethodDesc = FALSE;
	BOOL logTransactionContent = isTransactionBased(component) && logData.client && (logData.client->logRequest || logData.client->logRequestHeaders || logData.client->logResponseHeaders || logData.client->logResponse);
	HttpRequest* lastRequest = logTransactionContent ? getLastRequest(logData.client) : NULL;
	BOOL transactionContentAlreadyLogged = lastRequest && lastRequest->transactionLogged != NULL && strcmp(lastRequest->transactionLogged, "") != 0;

	if (method)
	{
		methodLen = strlen(method);

		if (strstr(method, "%"))
			method = escapePercent(component, &methodLen);
	}

	for (loop = 0; loop < 2; loop++)
	{
		if (logData.client == NULL || ((type <= logData.client->logLevel || type > LOG_DEBUG) && (logData.client->loggingUser == -1 || logData.client->loggingUser == logData.user) && ((loop == 1 && logData.client->logToFile) || (loop == 0 && logData.client->logToCBE))))
		{
			char* modifiedMsg = malloc(16);	// We have to build this main message string separately for logToCBE and logToFile, because they support different sets of log-record types and typically have different truncation limits.
			int msgLen = 0;

			va_list list;

			// Append the log-record-type to modifiedMsg

			if (loop == 0)	// logToCBE currently only supports 3 types
			{
				if (type == LOG_ERROR)
					sprintf(modifiedMsg, "[error]\t\0");
				else if (type == LOG_WARNING)
					sprintf(modifiedMsg, "[warning]\t\0");
				else
					sprintf(modifiedMsg, "[info]\t\0");
			}
			else
			{
				if (type == LOG_ERROR)
					sprintf(modifiedMsg, "[error]\t\0");
				else if (type == LOG_WARNING)
					sprintf(modifiedMsg, "[warn]\t\0");
				else if (type == LOG_VERBOSE)
					sprintf(modifiedMsg, "[verb]\t\0");
				else if (type == LOG_DEBUG)
					sprintf(modifiedMsg, "[debug]\t\0");
				else
					sprintf(modifiedMsg, "[info]\t\0");
			}
			msgLen = strlen(modifiedMsg);

			if (logData.client && type != LOG_STPPDB)
			{
				// Append the log-user-data to modifiedMsg

				int hostLen = host ? strlen(host) : 0;
				if (logData.client->logUser || (logData.client->logClient && hostLen))
				{
					modifiedMsg = realloc(modifiedMsg, msgLen + hostLen + 64);

					memset(modifiedMsg + msgLen, '[', 1);
					msgLen++;

					if (logData.client->logUser)
					{
						sprintf(modifiedMsg + msgLen, "User:%d\0", logData.user);
						msgLen += strlen(modifiedMsg + msgLen);
					}

					if (logData.client->logClient && hostLen)
					{
						sprintf(modifiedMsg + msgLen, "%sClient:%s\0", logData.client->logUser ? ", " : "", host);
						msgLen += strlen(modifiedMsg + msgLen);
					}

					memcpy(modifiedMsg + msgLen, "] \0", 3);
					msgLen += 2;
				}
			}

			if (methodLen)
			{
				// Append the calling method to modifiedMsg

				modifiedMsg = realloc(modifiedMsg, msgLen + methodLen + 8);

				memcpy(modifiedMsg + msgLen, method, methodLen);
				msgLen += methodLen;

				memcpy(modifiedMsg + msgLen, " - \0", 4);
				msgLen += 3;
			}

			if ((tmpLen = (msg != NULL ? strlen(msg) : 0)) > 0)
			{
				// Append the caller-specified message itself to modifiedMsg

				modifiedMsg = realloc(modifiedMsg, msgLen + tmpLen + 1);
				memcpy(modifiedMsg + msgLen, msg, tmpLen);
				msgLen += tmpLen;
				memset(modifiedMsg + msgLen, 0, 1);
			}

			if (lastError != 0)
			{
				// Append last system error msg to modifiedMsg

				LPTSTR lpMsgBuf;
				int errMsgLen = FormatMessage(FORMAT_MESSAGE_ALLOCATE_BUFFER | FORMAT_MESSAGE_FROM_SYSTEM | FORMAT_MESSAGE_IGNORE_INSERTS, NULL, lastError, MAKELANGID(LANG_NEUTRAL, SUBLANG_DEFAULT), (LPTSTR)&lpMsgBuf, 0, NULL);

				if (errMsgLen > 0)
				{
					char* errMsg = escapePercent(lpMsgBuf, &errMsgLen);

					while (errMsgLen > 0 && (errMsg[errMsgLen - 1] == '\r' || errMsg[errMsgLen - 1] == '\n'))	// Effectively trim any trailing newlines.
						errMsgLen--;

					modifiedMsg = realloc(modifiedMsg, msgLen + errMsgLen + 64);

					memcpy(modifiedMsg + msgLen, " [Last System Error: ", 21);
					msgLen += 21;

					sprintf(modifiedMsg + msgLen, "%d (\0", lastError);
					msgLen += strlen(modifiedMsg + msgLen);

					memcpy(modifiedMsg + msgLen, errMsg, errMsgLen);
					msgLen += errMsgLen;

					memcpy(modifiedMsg + msgLen, ")]\0", 3);
					msgLen += 2;

					free(errMsg);
					LocalFree(lpMsgBuf);
				}
				else
				{
					modifiedMsg = realloc(modifiedMsg, msgLen + 96);

					sprintf(modifiedMsg + msgLen, " [Last System Error: %d (No system error message available)]\0", lastError);
					msgLen += strlen(modifiedMsg + msgLen);
				}

				SetLastError(0);
			}

			if (nsprError != 0)
			{
				// Append last NSPR error msg to modifiedMsg

				const char* name = PR_ErrorToName(nsprError);
				int nameLen = strlen(name);
				PRInt32 errMsgLen = PR_GetErrorTextLength();

				if (errMsgLen > 0)
				{
					char *buf = malloc(errMsgLen + 1);

					if ((errMsgLen = PR_GetErrorText(buf)) > 0)
					{
						char* errMsg = escapePercent(buf, &errMsgLen);

						while (errMsgLen > 0 && (errMsg[errMsgLen - 1] == '\r' || errMsg[errMsgLen - 1] == '\n'))	// Effectively trim any trailing newlines.
							errMsgLen--;

						modifiedMsg = realloc(modifiedMsg, msgLen + nameLen + errMsgLen + 64);

						memcpy(modifiedMsg + msgLen, " [NSPR Error: ", 14);
						msgLen += 14;

						sprintf(modifiedMsg + msgLen, "%d (\0", nsprError);
						msgLen += strlen(modifiedMsg + msgLen);

						memcpy(modifiedMsg + msgLen, name, nameLen);
						msgLen += nameLen;

						memcpy(modifiedMsg + msgLen, ") - ", 4);
						msgLen += 4;

						memcpy(modifiedMsg + msgLen, errMsg, errMsgLen);
						msgLen += errMsgLen;

						memcpy(modifiedMsg + msgLen, "]\0", 2);
						msgLen += 1;

						free(errMsg);
					}

					free(buf);
				}
				else
				{
					modifiedMsg = realloc(modifiedMsg, msgLen + nameLen + 48);

					memcpy(modifiedMsg + msgLen, " [NSPR Error: ", 14);
					msgLen += 14;

					sprintf(modifiedMsg + msgLen, "%d (\0", nsprError);
					msgLen += strlen(modifiedMsg + msgLen);

					memcpy(modifiedMsg + msgLen, name, nameLen);
					msgLen += nameLen;

					memcpy(modifiedMsg + msgLen, ")]\0", 3);
					msgLen += 2;
				}
			}

			if (lastRequest != NULL) // Should only be non-null if we're supposed to include the last request and response content in the log record.
			{
				// Append last Web Request and Response to modifiedMsg

				if (transactionContentAlreadyLogged)
				{
					// Last Request and Response have already been logged - append an appropriate message to modifiedMsg

					tmpLen = strlen(lastRequest->transactionLogged);

					modifiedMsg = realloc(modifiedMsg, msgLen + tmpLen + 50);

					memcpy(modifiedMsg + msgLen, "\r\n[Request / Response already logged - See: ", 44);
					msgLen += 44;

					memcpy(modifiedMsg + msgLen, lastRequest->transactionLogged, tmpLen);
					msgLen += tmpLen;

					memcpy(modifiedMsg + msgLen, "]\0", 2);
					msgLen += 1;
				}
				else
				{
					int truncationLimit = logData.client ? (loop == 0 ? logData.client->logTruncationCBE : logData.client->logTruncationFile) : 0;

					if (logData.client->logRequest)
					{
						// Append last Request to modifiedMsg

						BOOL truncated = FALSE;
						int hostLen = strlen(lastRequest->host);
						int resourceLen = strlen(lastRequest->resource);
						char* requestResource = escapePercent(lastRequest->resource, &resourceLen);

						tmpLen = resourceLen;

						if ((truncated = truncationLimit > 0 && tmpLen > truncationLimit))
							tmpLen = truncationLimit + 16;

						tmpLen += hostLen;

						modifiedMsg = realloc(modifiedMsg, msgLen + tmpLen + 70);

						memcpy(modifiedMsg + msgLen, "\r\n[Request: http", tmpLen = 16);
						msgLen += tmpLen;

						if (lastRequest->m_use_ssl == 00000001)
						{
							memcpy(modifiedMsg + msgLen, "s", 1);
							msgLen++;
						}

						memcpy(modifiedMsg + msgLen, "://", tmpLen = 3);
						msgLen += tmpLen;

						memcpy(modifiedMsg + msgLen, lastRequest->host, hostLen);
						msgLen += hostLen;

						memcpy(modifiedMsg + msgLen, requestResource, tmpLen = (truncated ? truncationLimit : resourceLen));
						msgLen += tmpLen;

						if (truncated)
						{
							memcpy(modifiedMsg + msgLen, "...(truncated)", tmpLen = 14);
							msgLen += tmpLen;
						}

						memcpy(modifiedMsg + msgLen, "]\0", 2);
						msgLen++;

						free(requestResource);
					}

					if (logData.client->logRequestHeaders)
					{
						// Append last Request's headers to modifiedMsg

						int headersLen = lastRequest->headers ? strlen(lastRequest->headers) : 0;
						int cookiesLen = lastRequest->cookies ? strlen(lastRequest->cookies) : 0;
						char* requestHeaders = escapePercent(lastRequest->headers, &headersLen);
						char* requestCookies = escapePercent(lastRequest->cookies, &cookiesLen);

						tmpLen = headersLen + cookiesLen;

						modifiedMsg = (char*)realloc(modifiedMsg, sizeof(char) * (msgLen + tmpLen + 40));

						memcpy(modifiedMsg + msgLen, "\r\n[Request Headers: ", tmpLen = 20);
						msgLen += tmpLen;

						if (headersLen || cookiesLen)
						{
							memcpy(modifiedMsg + (msgLen * sizeof(char)), "\r\n", tmpLen = 2);
							msgLen += tmpLen;

							if (headersLen)
							{
								memcpy(modifiedMsg + msgLen, requestHeaders, headersLen);
								msgLen += headersLen;
							}

							if (cookiesLen)
							{
								memcpy(modifiedMsg + msgLen, requestCookies, cookiesLen);
								msgLen += cookiesLen;
							}
						}
						else
						{
							memcpy(modifiedMsg + msgLen, "None", tmpLen = 4);
							msgLen += tmpLen;
						}

						memcpy(modifiedMsg + msgLen, "]\0", 2);
						msgLen++;

						free(requestHeaders);
						free(requestCookies);
					}

					if (logData.client->logRequest && isPOSTLike(lastRequest->method))
					{
						// Append last Request's body to modifiedMsg (if its a POST-like call)

						BOOL truncated = FALSE;
						char unknownTypeMsg[] = "unspecified type";
						char* requestBody = NULL;
						int bodyLen = 0;
						char* escapedBody = NULL;
						int len = 70;
						BOOL isPrintable = TRUE;// lastRequest->responseContentType && stristr(lastRequest->responseContentType, "text") == lastRequest->responseContentType;
						BOOL typeKnown = lastRequest->contentType != NULL && strcmp(lastRequest->contentType, "") != 0;

						if (typeKnown)
							len += strlen(lastRequest->contentType);
						else
							len += strlen(unknownTypeMsg);

						if ((lastRequest->content != NULL && lastRequest->contentLen > 0 && isPrintable) || lastRequest->loggableContent != NULL)
						{
							char* requestContent = lastRequest->content;
							int requestContentLen = lastRequest->contentLen;
							
							if (lastRequest->loggableContent != NULL)
							{
								requestContent = lastRequest->loggableContent;
								requestContentLen = strlen(requestContent);
							}

							if ((truncated = truncationLimit > 0 && requestContentLen > truncationLimit))
							{
								requestBody = malloc(truncationLimit + 16);
								memcpy(requestBody, requestContent, truncationLimit);
								sprintf(requestBody + truncationLimit, "...(truncated)\0");
								bodyLen = truncationLimit + strlen(requestBody + truncationLimit);
							}
							else
							{
								requestBody = malloc(requestContentLen + 1);
								memcpy(requestBody, requestContent, requestContentLen);
								memset(requestBody + requestContentLen, 0, 1);
								bodyLen = requestContentLen;
							}

							escapedBody = escapePercent(requestBody, &bodyLen);
							free(requestBody);
							requestBody = escapedBody;

							len += bodyLen;
						}

						modifiedMsg = realloc(modifiedMsg, msgLen + len);

						memcpy(modifiedMsg + msgLen, "\r\n[Request Body", len = 15);
						msgLen += len;

						if (bodyLen)
						{
							char bytes[32];
							BOOL plural = TRUE;
							if (lastRequest->contentLen > 0)
							{
								sprintf(bytes, "%d\0", lastRequest->contentLen);
								plural = lastRequest->contentLen > 1;
							}
							else
								sprintf(bytes, "?\0");

							sprintf(modifiedMsg + msgLen, " (%s byte%s - %s)\0", bytes, plural ? "s" : "", typeKnown ? lastRequest->contentType : unknownTypeMsg);
							msgLen += strlen(modifiedMsg + msgLen);

							if (requestBody && isPrintable)
							{
								memcpy(modifiedMsg + msgLen, ":\r\n", len = 3);
								msgLen += len;

								memcpy(modifiedMsg + msgLen, requestBody, len = bodyLen);
								msgLen += len;

								memcpy(modifiedMsg + msgLen, "\r\n", len = 2);
								msgLen += len;
							}

							memcpy(modifiedMsg + msgLen, "]\0", 2);
							msgLen += 1;
						}
						else
						{
							memcpy(modifiedMsg + msgLen, ": None]\0", 8);
							msgLen += 7;
						}

						free(requestBody);

						if (lastRequest->loggableContentNote != NULL)
						{
							len = strlen(lastRequest->loggableContentNote);
							modifiedMsg = realloc(modifiedMsg, msgLen + len + 8);

							sprintf(modifiedMsg + msgLen, "\r\n[%s]\0", lastRequest->loggableContentNote);
							msgLen += strlen(modifiedMsg + msgLen);
						}
					}

					if (lastRequest->headersParsed)
					{
						int statusLen = strlen(lastRequest->responseStatus);

						modifiedMsg = (char*)realloc(modifiedMsg, (msgLen + statusLen + 20));

						memcpy(modifiedMsg + msgLen, "\r\n[Response: ", tmpLen = 13);
						msgLen += tmpLen;

						memcpy(modifiedMsg + msgLen, lastRequest->responseStatus, statusLen);
						msgLen += statusLen;

						memcpy(modifiedMsg + msgLen, "]\0", 2);
						msgLen++;

						if (logData.client->logResponseHeaders)
						{
							// Append last Response's headers to modifiedMsg
							char* responseHeaders = NULL;
							int headersLen = 0;
							char* tmp = lastRequest->responseHeader ? lastRequest->responseHeader->data : NULL;

							if (tmp != NULL)
							{
								if ((tmp = strstr(tmp, "\r\n")) != NULL)	// Miss out the first 'header' line in our buffer, its actually the http status line.
								{
									while (statusLen < lastRequest->responseHeader->used && isWhitespace(tmp[0], FALSE))
									{
										statusLen++;
										tmp++;
									}

									if (tmp != NULL)
									{
										headersLen = lastRequest->responseHeader->used - statusLen;
										responseHeaders = escapePercent(tmp, &headersLen);
									}
								}
							}

							modifiedMsg = (char*)realloc(modifiedMsg, sizeof(char) * (msgLen + headersLen + 50));

							memcpy(modifiedMsg + msgLen, "\r\n[Response Headers: ", tmpLen = 21);
							msgLen += tmpLen;

							if (headersLen > 0)
							{
								memcpy(modifiedMsg + (msgLen * sizeof(char)), "\r\n", tmpLen = 2);
								msgLen += tmpLen;

								memcpy(modifiedMsg + msgLen, responseHeaders, headersLen);
								msgLen += headersLen;
							}
							else
							{
								memcpy(modifiedMsg + msgLen, "None", tmpLen = 4);
								msgLen += tmpLen;
							}

							memcpy(modifiedMsg + msgLen, "]\0", 2);
							msgLen++;

							free(responseHeaders);
						}
					}

					if (logData.client->logResponse)
					{
						// Append last Response's body to modifiedMsg

						BOOL truncated = FALSE;
						char unknownTypeMsg[] = "unspecified type";
						char* responseBody = NULL;
						int bodyLen = 0;
						char* escapedBody = NULL;
						int len = 70;
						BOOL isPrintable = TRUE;// lastRequest->responseContentType && stristr(lastRequest->responseContentType, "text") == lastRequest->responseContentType;
						BOOL typeKnown = lastRequest->headersParsed == TRUE && lastRequest->responseContentType != NULL && strcmp(lastRequest->responseContentType, "") != 0;

						if (typeKnown)
							len += strlen(lastRequest->responseContentType);
						else
						{
							if (!lastRequest->headersParsed)
								sprintf(unknownTypeMsg, "unparsed");

							len += strlen(unknownTypeMsg);
						}

						if (lastRequest->responseBody && lastRequest->responseBody->data && (bodyLen = lastRequest->responseBody->used) && isPrintable)
						{
							if ((truncated = truncationLimit > 0 && lastRequest->responseBody->used > truncationLimit))
							{
								responseBody = malloc(truncationLimit + 16);
								memcpy(responseBody, lastRequest->responseBody->data, truncationLimit);
								sprintf(responseBody + truncationLimit, "...(truncated)\0");
								bodyLen = truncationLimit + strlen(responseBody + truncationLimit);
							}
							else
							{
								responseBody = malloc(lastRequest->responseBody->used + 1);
								memcpy(responseBody, lastRequest->responseBody->data, lastRequest->responseBody->used);
								memset(responseBody + lastRequest->responseBody->used, 0, 1);
								bodyLen = lastRequest->responseBody->used;
							}

							escapedBody = escapePercent(responseBody, &bodyLen);
							free(responseBody);
							responseBody = escapedBody;

							len += bodyLen;
						}

						modifiedMsg = realloc(modifiedMsg, msgLen + len);

						memcpy(modifiedMsg + msgLen, "\r\n[Response", len = 11);
						msgLen += len;

						if (lastRequest->headersParsed)
						{
							memcpy(modifiedMsg + msgLen, " Body", len = 5);
							msgLen += len;
						}

						if (bodyLen)
						{
							sprintf(modifiedMsg + msgLen, " (%d byte%s - %s)\0", lastRequest->responseBody->used, lastRequest->responseBody->used > 1 ? "s" : "", typeKnown ? lastRequest->responseContentType : unknownTypeMsg);
							msgLen += strlen(modifiedMsg + msgLen);

							if (responseBody && isPrintable)
							{
								memcpy(modifiedMsg + msgLen, ":\r\n", len = 3);
								msgLen += len;

								memcpy(modifiedMsg + msgLen, responseBody, len = bodyLen);
								msgLen += len;

								memcpy(modifiedMsg + msgLen, "\r\n", len = 2);
								msgLen += len;
							}

							memcpy(modifiedMsg + msgLen, "]\0", 2);
							msgLen += 1;
						}
						else
						{
							memcpy(modifiedMsg + msgLen, ": None]\0", 8);
							msgLen += 7;
						}

						free(responseBody);
					}

					if (!cachedMethodDesc && methodLen > 0)
					{
						// Set a flag in the request so we know it's been logged - the flag is a string describing the method (api call) that logged it.

						lastRequest->transactionLogged = realloc(lastRequest->transactionLogged, methodLen + 1);
						memcpy(lastRequest->transactionLogged, method, methodLen);
						memset(lastRequest->transactionLogged + methodLen, 0, 1);

						cachedMethodDesc = TRUE;
					}
				}
			}

			EnterCriticalSection(&loggingCriticalSection);

			if (loop == 0 && engine != NULL && (!logData.client || logData.client->logToCBE))
			{
				va_start(list, msg);
				//printf("\n");
				//vprintf(modifiedMsg, list);
				SE_VPrintf(engine, modifiedMsg, list);
				va_end(list);
			}

			if (loop == 1 && type != LOG_LOG_SE && (logData.client == NULL || (logData.client->logToFile && logData.client->logFile)))
			{
				FILE *logStream = NULL;
				BOOL closeFile = FALSE;

				if (logData.client)
				{
					if (logData.client->logStream == NULL)
					{
						if (logData.client->logFilePerUser)
						{
							int len = strlen(logData.client->logFile) + 10;
							char *extension = strstr(logData.client->logFile, ".");
							char *buf = (char*)malloc(sizeof(char) * len);

							memset(buf, 0, len);

							strncpy(buf, logData.client->logFile, extension - logData.client->logFile);
							sprintf(buf + strlen(buf), "_User[%d]%s\0", logData.user, extension);

							logData.client->logStream = fopen((char*)buf, "ab");

							free(buf);
						}
						else
							logData.client->logStream = fopen(logData.client->logFile, "ab");
					}

					logStream = logData.client->logStream;
				}
				else
				{
					logStream = fopen(wrapperLogFile, "ab");	// Normally it's essentially simulated users (web-clients) who are logging, but the web wrapper itself could also log (during startup say)
					closeFile = TRUE;
				}

				if (logStream != NULL)
				{
					char buf[64];
					SYSTEMTIME localTime;

					GetLocalTime(&localTime);
					sprintf(buf, "[%04d:%04d]  %04d-%02d-%02d %02d:%02d:%02d-%03d  \0", GetCurrentProcessId(), GetCurrentThreadId(), localTime.wYear, localTime.wMonth, localTime.wDay, localTime.wHour, localTime.wMinute, localTime.wSecond, localTime.wMilliseconds);
					fputs(buf, logStream);

					va_start(list, msg);
					vfprintf(logStream, modifiedMsg, list);
					va_end(list);

					fputs("\r\n", logStream);

					fflush(logStream);

					if (closeFile)
						fclose(logStream);
				}
			}

			LeaveCriticalSection(&loggingCriticalSection);

			free(modifiedMsg);
		}
	}

	if (method != component)
		free(method);
}

void initialiseLogFile(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* pHttpClient)
{
	int envCount = 6;
	const char* env[] = { "SCAPA_LOGGING", "ALLUSERSPROFILE", "USERPROFILE", "TEMP", "TMP", "HOMEDRIVE" };
	const char scapaLogDir[] = "Scapa\\Logs";
	TCHAR lpLogPathBuffer[MAX_PATH];
	BOOL foundValidLocation = FALSE;
	int i = 0;

	for (i = 0; i < envCount && !foundValidLocation; i++)
	{
		if (foundValidLocation = i < envCount ? GetEnvironmentVariable(env[i], lpLogPathBuffer, sizeof(lpLogPathBuffer)) : GetTempPath(MAX_PATH, lpLogPathBuffer))
		{
			if (i > 0)
			{
				char lastChar = lpLogPathBuffer[strlen(lpLogPathBuffer - 1)];
				sprintf((char*)lpLogPathBuffer, "%s%s%s\0", lpLogPathBuffer, (lastChar == '\\' || lastChar == '/') ? "" : "\\", scapaLogDir);
			}

			if (foundValidLocation = checkDir(lpLogPathBuffer) == SUCCESS)
				setLogFolder(handle, methodDesc, logData, pHttpClient, lpLogPathBuffer);
		}
	}
}

/**
 * Quickly determine if log messages of a particular type/level will actually be logged at all under the current logging config
 */
BOOL willLog(int type, LogData logData)
{
	return 	logData.client == NULL
		||
		(
		(logData.client->logToFile || logData.client->logToCBE)
			&&
			(type <= logData.client->logLevel || type > LOG_DEBUG)
			&&
			(logData.client->loggingUser == -1 || logData.client->loggingUser == logData.user)
			);
}

void setLogFolder(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient*	pHttpClient, char* logFolder)
{
	if (logFolder && strlen(logFolder) > 0)
	{
		if (checkDir(logFolder) == SUCCESS)
		{
			int len;
			char loggerFileName[64];

			char** logFileHolder = pHttpClient == NULL ? &wrapperLogFile : &pHttpClient->logFile;

			sprintf(loggerFileName, "%s_%04d-%02d-%02d_%02d-%02d-%02d-%03d_P%d.log\0", "Scapa_Web", startupTime.wYear, startupTime.wMonth, startupTime.wDay, startupTime.wHour, startupTime.wMinute, startupTime.wSecond, startupTime.wMilliseconds, GetCurrentProcessId());

			len = strlen(loggerFileName) + strlen(logFolder);

			*logFileHolder = realloc(*logFileHolder, len + 8);

			sprintf(*logFileHolder, "%s%s%s\0", logFolder, strchr("\\/", logFolder[strlen(logFolder) - 1]) ? "" : "\\", loggerFileName);
		}
		else
			Log(handle, LOG_WARNING, GetLastError(), 0, methodDesc, logData, "Failed to create specified Log Folder: \"%s\"", logFolder);
	}
}

BOOL isTransactionBased(const char* method)
{
	BOOL result = FALSE;
	int i = 0;
	int transactionMethods[14] = { WEB_GET, WEB_POST, WEB_DELETE, WEB_PUT, WEB_PATCH, WEB_GET_RESPONSE, WEB_PARSE_RESPONSE, WEB_PARSE_RESPONSE_REGEX, WEB_PARSE_RESPONSE_JSON, WEB_VALIDATE_RESPONSE, ITSM_BACKCHANNEL_GET, ITSM_BACKCHANNEL_POST, ITSM_BACKCHANNEL_POST_EXTRA_PARAMS, ITSM_BACKCHANNEL_GET_EXTRA_PARAMS };
	char* methodDesc = (char*)malloc(sizeof(char) * 128);

	for (i = 0; i < 14 && !result; i++)
	{
		GetMethodName(transactionMethods[i], methodDesc);

		result = strstr(method, methodDesc) == method;
	}

	free(methodDesc);

	return result;
}

char *escapePercent(char *nocoded, int *len)
{
	char* encoded = NULL;

	if (nocoded && *len)
	{
		int nocodedLen = *len;
		int encodedLen = nocodedLen;

		for (int i = 0; i < nocodedLen; i++)
			if (nocoded[i] == '%')
				encodedLen += 1;

		encoded = malloc(encodedLen + 1);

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