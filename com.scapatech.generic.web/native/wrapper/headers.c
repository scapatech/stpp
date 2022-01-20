#include "web.h"

/**
 * Reads enough information from the connection in order to have all the response headers, which is
 * stored in the request's response header.  Any extra data read is stored in the request's
 * response body
 *
 * @param		handle				The Scapa engine handle
 * @param		pHttpRequest		Pointer to an HttpRequest
 * @param		pConnectionHolder	Pointer to the connection holder being used to do the read
 *
 * @return		FAILURE if a receive failed, or there was a memory allocation error
 *				SUCCESS otherwise
 */
SE_INT receiveHeaders(SE_HANDLE *handle, char *methodDesc, LogData logData, HttpRequest *pHttpRequest, ConnectionHolder *pConnectionHolder, int* headersCount)
{
	int		received = 0;
	int		MAX_HEADERS = 10000;
	int		lineCount = 0;	// Count of non-empty lines in data-received so far
	SE_INT	result = FAILURE;

	//
	// Response and headers data is initially read into our response body buffer, but
	// when we find the blank line marking the end of the headers, we remove the headers data
	// from the body buffer and store it in our headers buffer.
	//

	pHttpRequest->responseBody->cursor = 0;
	pHttpRequest->responseBody->used = 0;
	pHttpRequest->responseHeader->cursor = 0;
	pHttpRequest->responseHeader->used = 0;

	*headersCount = 0;

	result = receiveData(handle, methodDesc, logData, pHttpRequest->pHttpClient, pHttpRequest->responseBody, pConnectionHolder, &received);

	if (result == SUCCESS)
	{
		result = CONSUMPTION_ONGOING;

		while (result == CONSUMPTION_ONGOING && *headersCount < MAX_HEADERS)	// Keep looping as long as there are more header lines
		{
			if ((result = consumeHeaderLine(handle, methodDesc, logData, pHttpRequest, pConnectionHolder, &lineCount)) == CONSUMPTION_END_OF_HEADERS)	// Read a header line
			{
				if (lineCount > 0)
					result = storeHeaders(handle, methodDesc, logData, pHttpRequest);	// Copy all headers data from body buffer to headers buffer
				else
					result = CONSUMPTION_ONGOING;	// There must've been an empty line before the http status line
			}
			else if (result == CONSUMPTION_END_OF_FILE)
			{
				Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, "Received null character (EOF) before end of headers");
				result = FAILURE;
			}
		}

		if (*headersCount >= MAX_HEADERS)
		{
			Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, "Exceeded max response headers (%d)", MAX_HEADERS);
			result = FAILURE;
		}
	}
	else if (result == CONNECTION_CLOSED_BY_SERVER && pConnectionHolder->transactionCount > 1)
	{
		result = CONNECTION_STALE;
	}

	if (lineCount > 0)
		*headersCount = lineCount - 1;

	return result;
}

/**
 * Goes through the httpRequest header looking for the next header line, reading more data if necessary
 *
 * @param		handle				The Scapa engine handle
 * @param		pHttpRequest		Pointer to an HttpRequest
 * @param		pConnectionHolder	Pointer to an active ConnectionHolder
 *
 * @return		CONSUMPTION_END_OF_FILE		if an unexpected end of file marker is encountered
 *				CONSUMPTION_ONGOING			if a header line was successfully parsed, but not the final line
 *				CONSUMPTION_END_OF_HEADERS	if the final (empty) line of the header was parsed
 *				CONSUMPTION_FAILURE			if more data was needed, but the read failed
 */
SE_INT consumeHeaderLine(SE_HANDLE *handle, char *methodDesc, LogData logData, HttpRequest *pHttpRequest, ConnectionHolder *pConnectionHolder, int* lineCount)
{
	int lineLen = 0;
	int	gotNL = 0;
	int tempCount = 0;
	int cursorCache = pHttpRequest->responseBody->cursor;	// We'll keep track of where the cursor is at the start, so we can log each header line when we've finished reading it
	int bytesRead = 0;
	Holder* body = pHttpRequest->responseBody;
	int sts = SUCCESS;

	//
	// we have a response header in the httpRequest which may or may not be complete.  The
	// cursor field will tell how far along the request we have got so far, and the used field
	// will tell us how much of the responseHeader data field has been used.  If we encounter
	// a CR_LF or LF before falling off the used data, then we return happily.  Otherwise we
	// have to do another read, which may involve mallocing more space for the header field
	//
	for (; body->cursor < body->used; (body->cursor)++)
	{
		if (body->data[body->cursor] == 0)
			return CONSUMPTION_END_OF_FILE;
		else
		{
			if ((body->data[body->cursor] != '\r') && (body->data[body->cursor] != '\n'))
				lineLen++;
			//else if (body->cursor > 0 && body->data[body->cursor-1] == '\r' && body->data[body->cursor] == '\n')
			else if (body->data[body->cursor] == '\n')
			{
				gotNL = 1;
				break;
			}
		}
	}

	if (gotNL)
	{
		if (lineLen == 0)	// Received an empty line
		{
			body->cursor++;

			if (*lineCount > 0)
				Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Received end of response headers (%d header%s received)", (*lineCount) - 1, ((*lineCount) - 1) == 1 ? "" : "s");
			else
				Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Received unexpected empty line at start of response (ignoring)");

			return CONSUMPTION_END_OF_HEADERS;
		}
		else
		{
			if (*lineCount == 0)	// The first line should be the HTTP response status line. E.g. 'HTTP/1.1 200 ok'. We'll cache it.
			{
				char* space = NULL;
				BOOL handledHttpStatus = FALSE;
				int start = 0;
				
				// Trim any preliminary whitespace (shouldn't happen, but...)
				while (start < body->used && isWhitespace(body->data[start], FALSE))
				{
					start++;
					lineLen--;
				}

				pHttpRequest->responseStatus = realloc(pHttpRequest->responseStatus, lineLen + 1);
				memcpy(pHttpRequest->responseStatus, body->data + start, lineLen);
				memset(pHttpRequest->responseStatus + lineLen, 0, 1);

				Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Received Response:[%s]", pHttpRequest->responseStatus);

				// Parse out and cache the numeric status code too. 
				if ((space = strstr(pHttpRequest->responseStatus, " ")) != NULL)
				{
					int len = 0;
					char* code = space + 1;
					space = code != NULL ? strstr(code, " ") : NULL;
					len = space == NULL ? strlen(code) : space - code;

					if (len > 0)
					{
						char* customErr = NULL;
						char* str = malloc(len + 1);
						long long httpStatus = 0;
						memcpy(str, code, len);
						memset(str + len, 0, 1);

						if (string2Int(str, 10, &httpStatus, &customErr))
						{
							if (httpStatus > INT_MIN && httpStatus < INT_MAX)
							{
								pHttpRequest->responseCode = (int)httpStatus;
								handledHttpStatus = TRUE;
							}
						}
						else
						{
							Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, "Failed to parse valid HTTP numeric status code from first line of response - Line:[%s] - %s", pHttpRequest->responseStatus, customErr);
							handledHttpStatus = TRUE;
						}

						free(str);
						free(customErr);
					}
				}

				if (!handledHttpStatus)
					Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, "Failed to parse valid HTTP numeric status code from first line of response - Line:[%s]", pHttpRequest->responseStatus);
			}
			else // All lines after the first (and until an empty line) should be response headers
			{
				char* tmp = malloc(lineLen + 1);

				memcpy(tmp, body->data + cursorCache, lineLen);
				memset(tmp + lineLen, 0, 1);

				Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Received Response-Header#%d:[%s]", *lineCount, tmp);

				free(tmp);
			}

			body->cursor++;

			(*lineCount)++;

			return CONSUMPTION_ONGOING;
		}
	}

	// If we got here, then we didn't get to the end of a header line and didn't find an EOF, so we must need to read some more data

	sts = receiveData(handle, methodDesc, logData, pHttpRequest->pHttpClient, body, pConnectionHolder, &bytesRead);

	return sts == SUCCESS ? CONSUMPTION_ONGOING : sts;
}

/**
 * Should only be called immediately after an HttpRequest header has been read.  The initial
 * receive which gets the header is put into the request response body.  The cursor gives the end
 * of the header.  This function takes anything before that cursor and puts it in the
 * request response header, and removes it from the response body
 *
 * @param		handle				The Scapa engine handle
 * @param		pHttpRequest		Pointer to an HttpRequest
 *
 * @return		FAILURE if there was a memory problem during the store, or if unexpectedly passed
 *				a responseBody with a zero cursor, SUCCESS otherwise
 */
SE_INT storeHeaders(SE_HANDLE * handle, char* methodDesc, LogData logData, HttpRequest* pHttpRequest)
{
	SE_INT sts = FAILURE;

	if (pHttpRequest->responseBody->cursor > 0)
	{
		// Increase the size of the response headers buffer if necessary.
		while (pHttpRequest->responseHeader->size < pHttpRequest->responseBody->cursor - 1)
			expandHolder(handle, pHttpRequest->responseHeader);

		//
		// Copy up to the cursor from responseBody into responseHeader
		//
		memcpy(pHttpRequest->responseHeader->data, pHttpRequest->responseBody->data, pHttpRequest->responseBody->cursor);

		//
		// And put a \0 in so we can read the header as a string (string functions should always 
		// work on headers, though not necessarily on bodies
		//
		pHttpRequest->responseHeader->data[pHttpRequest->responseBody->cursor] = '\0';

		//
		// Now to dispose of the header information from the body
		//
		memmove(pHttpRequest->responseBody->data, pHttpRequest->responseBody->data + pHttpRequest->responseBody->cursor, pHttpRequest->responseBody->used - pHttpRequest->responseBody->cursor + 1);

		//
		// And cut down the used size of the body to reflect that the header has been removed
		//
		pHttpRequest->responseBody->used = pHttpRequest->responseBody->used - pHttpRequest->responseBody->cursor;
		pHttpRequest->responseHeader->used = pHttpRequest->responseBody->cursor;
		pHttpRequest->responseBody->cursor = 0;

		sts = SUCCESS;
	}
	else
		Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, "No data received");

	return sts;
}

void logRequestHeaders(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpRequest* pHttpRequest, int* headersCount)
{
	char* header = NULL;
	int headerSize = 0;
	char* headers = pHttpRequest->headers;
	char* lineEnd = strstr(headers, "\r");

	*headersCount = 0;

	if (lineEnd == NULL)
		lineEnd = strstr(headers, "\n");

	while (lineEnd != NULL)
	{
		(*headersCount)++;

		if (willLog(LOG_DEBUG, logData))
		{
			headerSize = (1 + (lineEnd - headers)) * sizeof(char);
			header = (char*)realloc(header, headerSize);
			memset(header, 0, headerSize);
			memcpy(header, headers, headerSize - sizeof(char));

			Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Sent Request-Header#%d:[%s]", *headersCount, header);
		}

		headers = lineEnd + sizeof(char);
		while (headers[0] == '\r' || headers[0] == '\n')
			headers += sizeof(char);

		lineEnd = strstr(headers, "\r");
		if (lineEnd == NULL)
			lineEnd = strstr(headers, "\n");
	}

	free(header);
}

BOOL getHeaderValue(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpRequest* request, BOOL fromRequestHeaders, char* headerName, char** headerValue, int occurrence)
{
	BOOL found = FALSE;
	char* headers = NULL;

	if (fromRequestHeaders && request->headers)
		headers = request->headers;
	else if (!fromRequestHeaders && request->responseHeader && request->responseHeader->used)
		headers = request->responseHeader->data;

	if (headers && strcmp(headers, "") && headerName && strcmp(headerName, ""))
	{
		char* lineStart = headers;

		if (lineStart)
		{
			int headerCount = 0;
			char* lineEnd;
			int lineLen = 0;
			char* line = NULL;
			int termLen = strlen(headerName) + 1;
			char* headerTerm = malloc(termLen + 4);
			int hitCount = 0;

			sprintf(headerTerm, "%s:\0", headerName);

			lineEnd = strstr(lineStart, "\r");
			if (lineEnd == NULL)
				lineEnd = strstr(lineStart, "\n");

			while (!found && lineEnd != NULL)
			{
				lineLen = lineEnd - lineStart;
				line = realloc(line, lineLen + 1);

				memcpy(line, lineStart, lineLen);
				memset(line + lineLen, 0, 1);

				//Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Looking for Header:[%s] value - Checking %s-Header#%d:[%s]", headerName, fromRequestHeaders?"Request":"Response", ++headerCount, line);

				if (stristr(line, headerTerm) == line && hitCount++ == occurrence)
				{
					char* valueStart = line + termLen;
					int valueLen = lineLen - termLen;

					while (valueLen > 0 && isWhitespace(valueStart[0], FALSE))
					{
						valueStart++;
						valueLen--;
					}

					*headerValue = (char*)realloc(*headerValue, valueLen + 1);
					memcpy(*headerValue, valueStart, valueLen);
					memset((*headerValue) + valueLen, 0, 1);

					Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Found %s-Header:[%s]#%d - Value:[%s]", fromRequestHeaders ? "Request" : "Response", headerName, occurrence + 1, *headerValue);

					found = TRUE;
				}
				else
				{
					lineStart = lineEnd + sizeof(char);
					while (lineStart[0] == '\r' || lineStart[0] == '\n')
						lineStart += sizeof(char);

					lineEnd = strstr(lineStart, "\r");
					if (lineEnd == NULL)
						lineEnd = strstr(lineStart, "\n");
				}
			}

			free(line);
			free(headerTerm);
		}
	}

	return found;
}

void setRequestHeader(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpRequest* pHttpRequest, char* headerName, char* headerValue, BOOL replace, int logLevel)
{
	BOOL done = FALSE;
	int headerCount = 0;
	char* header = NULL;
	int headerSize = 0;
	int newHeadersSize = 1;
	char* lineStart;
	char* lineEnd;
	int currentPos;
	char* newHeaders = malloc(newHeadersSize);
	char* headerTerm = malloc(strlen(headerName) + 2);

	sprintf(headerTerm, "%s:\0", headerName);
	sprintf(newHeaders, "\0");

	lineStart = pHttpRequest->headers;
	lineEnd = strstr(lineStart, "\r");
	if (lineEnd == NULL)
		lineEnd = strstr(lineStart, "\n");

	while (lineEnd != NULL)
	{
		currentPos = newHeadersSize - 1;

		headerSize = lineEnd - lineStart;
		header = realloc(header, headerSize + 1);
		memcpy(header, lineStart, headerSize);
		memset(header + headerSize, 0, 1);

		//Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Checking Request-Header#%d:[%s]", ++headerCount, header);

		if (replace && stristr(header, headerTerm) == header)
		{
			if (headerValue != NULL && headerValue[0] != '\0')
			{
				newHeadersSize += 3 + strlen(headerTerm) + strlen(headerValue);
				newHeaders = realloc(newHeaders, newHeadersSize + 1);
				sprintf(newHeaders + currentPos, "%s %s\r\n\0", headerTerm, headerValue);

				Log(handle, logLevel, 0, 0, methodDesc, logData, "Modified Request-Header:[%s] - New-Value:[%s]", headerName, headerValue);
			}
			else
				Log(handle, logLevel, 0, 0, methodDesc, logData, "Removed Request-Header:[%s]", header);

			done = TRUE;
		}
		else
		{
			newHeadersSize += 2 + (lineEnd - lineStart);
			newHeaders = realloc(newHeaders, newHeadersSize + 1);
			sprintf(newHeaders + currentPos, "%s\r\n\0", header);
		}

		lineStart = lineEnd + 1;
		while (lineStart[0] == '\r' || lineStart[0] == '\n')
			lineStart++;

		lineEnd = strstr(lineStart, "\r");
		if (lineEnd == NULL)
			lineEnd = strstr(lineStart, "\n");
	}

	if (!done && headerValue != NULL && headerValue[0] != '\0')
	{
		currentPos = newHeadersSize - 1;
		newHeadersSize += (3 + strlen(headerTerm) + strlen(headerValue));
		newHeaders = realloc(newHeaders, newHeadersSize + 1);
		sprintf(newHeaders + currentPos, "%s %s\r\n\0", headerTerm, headerValue);

		Log(handle, logLevel, 0, 0, methodDesc, logData, "Added Request-Header:[%s %s]", headerTerm, headerValue);
	}

	if (newHeadersSize > (int)((strlen(pHttpRequest->headers) + 1) * sizeof(char)))
		pHttpRequest->headers = (char*)realloc(pHttpRequest->headers, newHeadersSize);

	memcpy(pHttpRequest->headers, newHeaders, newHeadersSize);

	//Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "New Request-Headers:[%s]", pHttpRequest->headers);

	free(header);
	free(headerTerm);
	free(newHeaders);
}