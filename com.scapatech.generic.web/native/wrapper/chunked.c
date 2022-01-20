#include "web.h"

BOOL isResponseChunked(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpRequest* pHttpRequest)
{
	BOOL isChunked = FALSE;
	char* transferEncoding = NULL;

	if (getHeaderValue(handle, methodDesc, logData, pHttpRequest, FALSE, "Transfer-Encoding", &transferEncoding, 0))
	{
		// There are 4 or 5 possible values for Transfer-Encoding, and they can be combined in a comma-separated list (e.g. 'gzip, chunked').
		// If there is a list, it's based on the order in which the encodings were applied, so we'll call it chunked if its the last in the list.

		char* chunked = stristr(transferEncoding, "chunked");
		if (chunked && strstr(chunked, ",") == NULL)	// If chunked is the last encoding in the list it won't have any commas following it.
			isChunked = TRUE;
	}

	free(transferEncoding);

	return isChunked;
}

/**
* Handles the receiving of data for a chunked connection
*
* @param		handle				Pointer to the Scapa engine handle
* @param		pHttpRequest		Pointer to the HttpRequest being run
* @param		pConnectionHolder	Pointer to the ConnectionHolder being used for the socket
*
* @return		SUCCESS if all the data is read correctly (doesn't matter if the return is an Http error code).  FAILURE otherwise.
*/
SE_INT receiveChunkedBody(SE_HANDLE *handle, char *callingMethod, LogData logData, HttpRequest *pHttpRequest, ConnectionHolder *pConnectionHolder, char** customErr)
{
	SE_INT		result = SUCCESS;
	char*		methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	int			chunkIndex = 0;
	long long	chunkSize = 0L;
	char*		dechunked = NULL;
	int			dechunkedLen = 0L;

	sprintf(methodDesc, "%s%s::receiveChunkedBody()\0", isTransactionBased(callingMethod) ? "_" : "", callingMethod);

	while (result == SUCCESS)
	{
		result = waitForChunk(handle, methodDesc, logData, pHttpRequest->responseBody, chunkIndex, &chunkSize, customErr, &dechunked, &dechunkedLen);

		if (result == SUCCESS)	// We have successfully received the current chunk
		{
			if (chunkSize == 0L)	// Its the last chunk
			{
				int originalSize = pHttpRequest->responseBody->used;

				Log(handle, LOG_VERBOSE, 0, 0, methodDesc, logData, "Received response body (%d bytes in %d chunks)", pHttpRequest->responseBody->used, chunkIndex + 1);

				while (dechunkedLen > (pHttpRequest->responseBody->size - 1))
					expandHolder(handle, pHttpRequest->responseBody);	// Its unusual, but not impossible, that the dechunked length could be greater than the chunked length (because of chunk-extensions and post-last-chunk-headers).

				memcpy(pHttpRequest->responseBody->data, dechunked, dechunkedLen);
				pHttpRequest->responseBody->used = dechunkedLen;
				pHttpRequest->responseBody->data[dechunkedLen] = '\0';

				Log(handle, LOG_VERBOSE, 0, 0, methodDesc, logData, "De-chunked response body. Original size:[%d], new size:[%d] bytes", originalSize, pHttpRequest->responseBody->used);

				break;
			}
			else
				chunkIndex++;
		}
		else if (result == FAILURE)	// Failure here, just means we haven't received all the data for the current chunk yet. We just need to receive more data...
		{
			int bytesRead = 0;
			result = receiveData(handle, methodDesc, logData, pHttpRequest->pHttpClient, pHttpRequest->responseBody, pConnectionHolder, &bytesRead);

			if (result != SUCCESS)
			{
				*customErr = realloc(*customErr, 128);
				sprintf(*customErr, "Connection %s while receiving chunk %d of chunked response body\0", result == CONNECTION_CLOSED_BY_SERVER ? "closed by server" : "failed", chunkIndex + 1);
				Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, *customErr);
			}
		}
		else
			result = FAILURE;	// Some fatal problem has occurred in waitForChunk()
	}

	free(dechunked);
	free(methodDesc);

	return result;
}

int waitForChunk(SE_HANDLE* handle, char *callingMethod, LogData logData, Holder* pHolder, int chunkIndex, long long* chunkSize, char** customError, char** dechunked, int* dechunkedLen)
{
	char*	failurePrefix = "Invalid or unsupported chunk structure in response body";
	int		result = UNEXPECTED_CHUNK_STRUCTURE;	// We return SUCCESS when we've received the complete chunk, FAILURE when we haven't yet, and UNEXPECTED_CHUNK_STRUCTURE when something has gone fatally wrong.
	char*	methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	char*	delimPos = NULL;
	char*	delimiter = NULL;
	char	*chunkSizeData = NULL;
	int		chunkSizeDataLen = 0;

	sprintf(methodDesc, "%s%s::waitForChunk#%d\0", isTransactionBased(callingMethod) ? "_" : "", callingMethod, chunkIndex + 1);
	//Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Lug:[%s]", pHolder->data + pHolder->cursor);

	// We're basically looking for the chunk size first of all. It should be a hex number.
	// It should already be at the pHolder->cursor and should consist of everything up to the next CRLF (for a well behaved server), but we try to be a bit tolerant.

	while (pHolder->cursor < pHolder->used && isWhitespace((pHolder->data + pHolder->cursor)[0], TRUE))	// First, skip past any whitespace preceding the chunk size (though there really shoudn't be any).
		pHolder->cursor++;

	delimPos = memmem(pHolder->data + pHolder->cursor, delimiter = "\r\n", pHolder->used - pHolder->cursor);	// CRLF is the official delimiter within chunked data...

	/*
	if (delimPos == NULL)																						// ...but we'll tolerate just CR or LF at this point as we're just looking for the chunk size (maybe the last chunk isn't finished correctly).
	{
		delimPos = memmem(pHolder->data + pHolder->cursor, delimiter = "\r", pHolder->used - pHolder->cursor);

		if (delimPos == NULL)
			delimPos = memmem(pHolder->data + pHolder->cursor, delimiter = "\n", pHolder->used - pHolder->cursor);
	}
	*/

	if (delimPos)
	{
		char* parseError = NULL;
		//chunkSizeDataLen = delimPos == NULL ? pHolder->used - pHolder->cursor : (delimPos - (pHolder->data + pHolder->cursor));	// Length of the string that specifies the chunk size.
		chunkSizeDataLen = delimPos - (pHolder->data + pHolder->cursor);	// Length of the string that specifies the chunk size.

		chunkSizeData = malloc(chunkSizeDataLen + 1);

		memcpy(chunkSizeData, pHolder->data + pHolder->cursor, chunkSizeDataLen);
		memset(chunkSizeData + chunkSizeDataLen, 0, 1);

		//Trim any chunk extensions
		for (int i = 0; i < chunkSizeDataLen; i++)
			if (chunkSizeData[i] == ';')
			{
				Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Chunk Extension:[%s]", chunkSizeData);
				memset(chunkSizeData + i, 0, chunkSizeDataLen - i);
				break;
			}

		// Trim any trailing whitespace
		//for (int i=chunkSizeDataLen-1; i >= 0 && isWhitespace(chunkSizeData[i], FALSE); i--)
		//	memset(chunkSizeData + i, 0, 1);

		if (string2Int(chunkSizeData, 16, chunkSize, &parseError))
		{
			if (*chunkSize >= 0L)	// Negative chunk sizes are not allowed
			{
				if (*chunkSize < INT_MAX)	// INT_MAX is the max chunk size that Scapa supports.
				{
					// We should now have a valid, numeric chunk size (*chunkSize).

					if (*chunkSize == 0L || delimiter == NULL || strcmp(delimiter, "\r\n") == 0)	// Double-check we've used the right delimiter (CRLF) to identify the chunk-size, or that its the last chunk (in which case we're a bit less fussy)
					{
						// Get the total length of the chunk, including its size-string, data, and delimiters (or, if its the last chunk, just whatever data's there - there could be trailers after the last chunk).
						int chunkLen = *chunkSize > 0 && delimiter != NULL ? chunkSizeDataLen + (int)(*chunkSize) + (strlen(delimiter) * 2) : pHolder->used - pHolder->cursor;

						if (pHolder->cursor + chunkLen <= pHolder->used)
						{
							Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Chunk#%d - Chunk-Size:['%s' = %lld] - Required:[%d], Received:[%d] - Complete", chunkIndex + 1, chunkSizeData, *chunkSize, chunkLen, pHolder->used - pHolder->cursor);

							if (*chunkSize == 0L) // Last chunk, see if there's any extra data following it...
							{
								int extraDataStart = pHolder->cursor + chunkSizeDataLen;

								while (extraDataStart <= pHolder->used && isWhitespace(pHolder->data[extraDataStart], TRUE))
									extraDataStart++;

								int extraDataLen = pHolder->used - extraDataStart;

								if (extraDataLen > 0)
								{
									*dechunked = realloc(*dechunked, *dechunkedLen + extraDataLen + 3);
									memcpy(*dechunked + *dechunkedLen, "\r\n", 2);
									*dechunkedLen += 2;
									memcpy(*dechunked + *dechunkedLen, pHolder->data + extraDataStart, extraDataLen);
									*dechunkedLen += extraDataLen;
									memset(*dechunked + *dechunkedLen, 0, 1);

									Log(handle, LOG_INFO, 0, 0, methodDesc, logData, "Chunk#%d - Received %d bytes of 'trailers' data after the last chunk - Trailers:[%s]", chunkIndex + 1, extraDataLen, pHolder->data + pHolder->cursor + chunkSizeDataLen + strlen(delimiter));
								}
							}
							else
							{
								*dechunked = realloc(*dechunked, *dechunkedLen + (int)(*chunkSize) + 1);
								memcpy(*dechunked + *dechunkedLen, pHolder->data + pHolder->cursor + chunkSizeDataLen + strlen(delimiter), (int)*chunkSize);
								*dechunkedLen += (int)*chunkSize;
								memset(*dechunked + *dechunkedLen, 0, 1);
							}

							pHolder->cursor += chunkLen;
							result = SUCCESS;
						}
						else
						{
							Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Chunk#%d - Chunk-Size:['%s' = %lld] - Required:[%d], Received:[%d] - Waiting for data...", chunkIndex + 1, chunkSizeData, *chunkSize, chunkLen, pHolder->used - pHolder->cursor);
							result = FAILURE;
						}
					}
					else
					{
						*customError = realloc(*customError, strlen(failurePrefix) + 128);
						sprintf(*customError, "%s - Chunk#%d - Invalid chunk delimiter '%s' detected. Chunks and their sizes must be delimited by 'CRLF'", failurePrefix, chunkIndex + 1, strcmp(delimiter, "\r") == 0 ? "CR" : "LF");
						Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, *customError);
					}
				}
				else
				{
					*customError = realloc(*customError, strlen(failurePrefix) + 128);
					sprintf(*customError, "%s - Chunk#%d - Chunk-Size:[%lld] exceeds max supported (%d)", failurePrefix, chunkIndex + 1, *chunkSize, INT_MAX);
					Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, *customError);
				}
			}
			else
			{
				*customError = realloc(*customError, strlen(failurePrefix) + 96);
				sprintf(*customError, "%s - Chunk#%d - Chunk-Size:[%lld] is negative", failurePrefix, chunkIndex + 1, *chunkSize);
				Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, *customError);
			}
		}
		else
		{
			if (chunkSizeDataLen > 64)
				sprintf(chunkSizeData + 48, "...(truncated)\0");

			*customError = realloc(*customError, strlen(failurePrefix) + strlen(chunkSizeData) + strlen(parseError) + 64);
			sprintf(*customError, "%s - Chunk#%d - Chunk-Size:[%s] is invalid - %s", failurePrefix, chunkIndex + 1, chunkSizeData, parseError);
			Log(handle, LOG_WARNING, GetLastError(), 0, methodDesc, logData, *customError);
		}

		free(parseError);
	}
	else
	{
		Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Chunk#%d - Chunk-Size:[unknown] - Waiting for %s...", chunkIndex + 1, strcmp(pHolder->data + pHolder->cursor, "") ? "CRLF" : "data");
		result = FAILURE;
	}

	free(chunkSizeData);
	free(methodDesc);

	return result;
}


// This function is currently not used - chunked data is now de-chunked as it is received.
BOOL handleChunk(SE_HANDLE* handle, char * methodDesc, LogData logData, int iChunk, char* data, int size, char** buffer, int* bufferSize)
{
	BOOL result = FALSE;
	char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 24));
	char* chunk;
	int chunkSize;

	sprintf(myMethodDesc, "%s::handleChunk#%d\0", methodDesc, iChunk + 1);

	//Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "Data:[%s], Size:[%d]", data, size);

	chunkSize = (int)strtol(data, &chunk, 16);

	Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "Chunk size:[%d]%s", chunkSize, chunkSize ? "" : " (end of chunked data)");

	if (chunkSize == 0)
	{
		if (*bufferSize == 0)
		{
			Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "First chunk size is 0 - Chunked data is empty");

			*buffer = (char*)realloc(*buffer, sizeof(char));
			memset(*buffer, 0, 1);
		}

		result = TRUE;
	}
	else
	{
		int chunkDataStartIndex = 0;

		size = size - (chunk - data);

		//Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "Remaining Size:[%d]", size);

		while (chunk[chunkDataStartIndex] != '\r' && chunkDataStartIndex < size)	// skip past any characters after the size, but before the CR
			chunkDataStartIndex++;

		if (chunk[chunkDataStartIndex] == '\r')
		{
			chunkDataStartIndex++;	// skip past the CR character

			if (chunk[chunkDataStartIndex] == '\n' && chunkDataStartIndex < size)
			{
				int chunkDataEndIndex = 0;

				chunkDataStartIndex++;	// skip past the LF character

				chunkDataEndIndex = chunkDataStartIndex + chunkSize;

				//Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "ChunkDataStartIndex:[%d], ChunkDataEndIndex:[%d]", chunkDataStartIndex, chunkDataEndIndex);

				*buffer = (char*)realloc(*buffer, sizeof(char) * (*bufferSize + chunkSize + 1));

				memset(*buffer + (sizeof(char) * *bufferSize), 0, chunkSize + 1);
				memcpy(*buffer + (sizeof(char) * *bufferSize), chunk + (sizeof(char) * chunkDataStartIndex), chunkSize);

				*bufferSize += chunkSize;

				if ((chunkDataEndIndex + 1) < size)
				{
					chunk += (chunkDataEndIndex + 1);

					result = handleChunk(handle, methodDesc, logData, iChunk + 1, chunk, size - (chunkDataEndIndex + 1), buffer, bufferSize);
				}
				else
					Log(handle, LOG_ERROR, 0, 0, myMethodDesc, logData, "Over-ran data buffer while seeking next chunk");
			}
			else
				Log(handle, LOG_ERROR, 0, 0, myMethodDesc, logData, "CR character not followed by LF character (following chunk size:[%d])", chunkSize);
		}
		else
			Log(handle, LOG_ERROR, 0, 0, myMethodDesc, logData, "Over-ran data buffer while seeking CR character (following chunk size:[%d])", chunkSize);
	}

	free(myMethodDesc);

	return result;
}

// This function is currently not used - chunked data is now de-chunked as it is received.
void dechunkResponse(SE_HANDLE* handle, char * methodDesc, LogData logData, HttpRequest* request)
{
	char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 32));

	sprintf(myMethodDesc, "%s%s::dechunkResponse\0", isTransactionBased(methodDesc) ? "_" : "", methodDesc);

	if (!request->dechunked)
	{
		request->dechunked = TRUE;

		if (isResponseChunked(handle, myMethodDesc, logData, request))
		{
			if (request->responseBody->data != NULL && request->responseBody->used > 0)
			{
				char* dechunked = NULL;
				int buffSize = 0;

				Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "Started de-chunking response body. Original size:[%d]", request->responseBody->used);

				//Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "Response-Body:[%s]", request->responseBody->data);

				if (handleChunk(handle, myMethodDesc, logData, 0, request->responseBody->data, request->responseBody->used, &dechunked, &buffSize))
				{
					int originalSize = request->responseBody->used;

					// Note: buffSize from handleChunk does not include terminating null character

					while ((buffSize + 1) > request->responseBody->size)
						expandHolder(handle, request->responseBody);	// This should never be needed since dechunked string should always be smaller than original

					memcpy(request->responseBody->data, dechunked, buffSize);
					request->responseBody->used = buffSize;
					request->responseBody->data[buffSize] = '\0';

					Log(handle, LOG_VERBOSE, 0, 0, myMethodDesc, logData, "Successfully de-chunked response body. Original size:[%d], new size:[%d]", originalSize, request->responseBody->used);
				}

				free(dechunked);
			}
			else
				Log(handle, LOG_VERBOSE, 0, 0, myMethodDesc, logData, "Response body is %s", request->responseBody->data ? "empty" : "null");
		}
		else
			Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "Response body is not chunked ('Transfer-Encoding: chunked' not found in response headers)");
	}
	else
		Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "De-chunking has already been applied to this response body");

	free(myMethodDesc);
}

