#include "web.h"

SE_INT getLastResponse(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpClient* client, BOOL includeHeaders, char** result)
{
	SE_INT rtn = FAILURE;

	HttpRequest* lastRequest = getLastRequest(client);

	if (decodeResponse(handle, methodDesc, logData, lastRequest))
	{
		int headersSize = includeHeaders ? lastRequest->responseHeader->used : 0;
		int bodySize = lastRequest->responseBody->used;

		//Log(handle, LOG_INFO, 0, 0, methodDesc, logData, "Concatenating Headers (size:%d) and Body (size:%d)", headersSize, bodySize);
		//Log(handle, LOG_INFO, 0, 0, methodDesc, logData, "Concatenating Headers (size:%d, strlen:%d) and Body (size:%d, strlen:%d)", headersSize, strlen(lastRequest->responseHeader->data), bodySize, strlen(lastRequest->responseBody->data));

		*result = (char*)realloc(*result, sizeof(char) * (headersSize + bodySize + 1));

		memset(*result, '\0', sizeof(char));

		if (headersSize)
			memcpy(*result, lastRequest->responseHeader->data, headersSize);

		if (bodySize)
			memcpy((*result) + headersSize, lastRequest->responseBody->data, bodySize);

		memset((*result) + headersSize + bodySize, '\0', sizeof(char));

		rtn = SUCCESS;
	}

	return rtn;
}

BOOL decodeResponse(SE_HANDLE*	handle, char * methodDesc, LogData logData, HttpRequest *request)
{
	BOOL rtn = FALSE;
	char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 32));

	sprintf(myMethodDesc, "%s%s::decodeResponse\0", isTransactionBased(methodDesc) ? "_" : "", methodDesc);

	if (request && request->responseBody && request->responseBody->data && request->responseHeader && request->responseHeader->data)
	{
		if (request->m_run_ok == HTTP_RUN_GOOD)
		{
			if (request->responseBody->used > 0)
			{
				if (!(request->dechunked && request->gunzipped))
				{
					if (!request->dechunked && isResponseChunked(handle, myMethodDesc, logData, request))
						dechunkResponse(handle, myMethodDesc, logData, request);

					if (!request->gunzipped && isResponseGZipped(handle, myMethodDesc, logData, request))
						gunzipResponse(handle, myMethodDesc, logData, request);
				}
			}

			rtn = TRUE;
		}
		else if (request->m_run_ok == HTTP_RUN_BAD)
			Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "Last request failed");
		else if (request->m_run_ok == HTTP_RUN_NOT_USED)
			Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "No request has yet been made");
	}
	else
		Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "Last request has not been initialised");

	free(myMethodDesc);

	return rtn;
}

BOOL validateHttpResponseCode(SE_HANDLE* handle, char* callingMethod, LogData logData, HttpClient* pHttpClient, int httpResponseCode)
{
	BOOL valid = FALSE;
	char* code = pHttpClient->validHttpResponseCodes;	// should be a comma-separated list of integer values
	BOOL customCode = FALSE;
	int loggingThreshhold = LOG_DEBUG;

	while (code && strlen(code) && !valid)
	{
		int iCode = atoi(code); // we can use atoi directly on the list string because it will automatically ignore any whitespace before any number, and any commas, or whatever, after it.

		if (iCode)	// atoi returns zero if it fails, but we can probably/hopefully ignore zero anyway because it should never really be a valid http response code.
		{
			if (httpResponseCode == iCode)
			{
				valid = TRUE;
				customCode = TRUE;
			}
		}

		if (!valid)
		{
			code = strstr(code, ",");

			if (code)
			{
				if (strlen(code) > 1)
					code += sizeof(char);	// skip past the comma
				else
					code = NULL;			// the commma must be the last char on the string
			}
		}
	}

	if (!valid)
		valid = !(httpResponseCode < 100 || (httpResponseCode > 399 && httpResponseCode < 600));	// this is the default http response code validation

	if ((!valid || logData.client->logLevel >= loggingThreshhold) && !(pHttpClient->autoAuthenticate && (httpResponseCode == 401 || httpResponseCode == 407)))
	{
		char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 48));

		sprintf(methodDesc, "%s%s::validateHttpResponseCode(%d)\0", callingMethod[0] == '_' ? "" : "_", callingMethod, httpResponseCode);

		Log(handle, valid || !customCode ? loggingThreshhold : LOG_WARNING, 0, 0, methodDesc, logData, "Http response code %d means %s (%s validation)", httpResponseCode, valid ? "success" : "failure", customCode ? "user-defined" : "default");

		free(methodDesc);
	}

	return valid;
}

/**
 * To be used where a "Content-length:" has been found in the response header.  We just keep
 * reading until we have read enough bytes
 *
 * @param			handle				The Scapa engine handle
 * @param			pHttpRequest		Pointer to an HttpRequest
 * @param			pConnectionHolder	Pointer to a ConnectionHolder
 *
 * @return			SUCCESS, unless there was an error during the receive, in which case FAILURE
 */
SE_INT handleContentLength(SE_HANDLE *handle, char *callingMethod, LogData logData, HttpRequest *pHttpRequest, ConnectionHolder *pConnectionHolder, char** customErr)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 48));
	SE_INT result = SUCCESS;
	int bytesRead = 0;

	sprintf(methodDesc, "%s::receiveBody(Content-Length: %d)\0", callingMethod, pHttpRequest->requiredBytes);

	if (pHttpRequest->requiredBytes > 0)
	{
		// Keep reading bytes until we have read the required number
		while (result == SUCCESS && pHttpRequest->responseBody->used < pHttpRequest->requiredBytes)
		{
			//Log(handle, LOG_LOG, 0, 0, methodDesc, logData, "handleContentLength() - Used:%d < Required:%d", pHttpRequest->responseBody->used, pHttpRequest->requiredBytes);
			result = receiveData(handle, methodDesc, logData, pHttpRequest->pHttpClient, pHttpRequest->responseBody, pConnectionHolder, &bytesRead);
		}

		if (result == SUCCESS)
			Log(handle, LOG_VERBOSE, 0, 0, methodDesc, logData, "Received Response-Body (%d bytes)", pHttpRequest->responseBody->used);
		else
		{
			*customErr = realloc(*customErr, 148);
			sprintf(*customErr, "Connection %s after receiving only %d of expected %d bytes of response body\0", result == CONNECTION_CLOSED_BY_SERVER ? "closed by server" : "failed", pHttpRequest->responseBody->used, pHttpRequest->requiredBytes);
			Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, *customErr);
		}
	}
	else
		Log(handle, LOG_VERBOSE, 0, 0, methodDesc, logData, "Response does not have a body");


	free(methodDesc);

	return result;
}


/**
 * Called when the header has given no indication of what sort of connection is being used.  Our
 * default behaviour is to keep reading from the socket until the server closes it
 *
 * @param		handle				The Scapa engine handle
 * @param		pHttpRequest		Pointer to an Http Request
 * @param		pConnectionHolder	Pointer to the connection holder to be used
 * @param		callingFunction		The name of the connector function which called this
 *
 * @return		SUCCESS always
 */
SE_INT handleUnknownConnection(SE_HANDLE *handle, char *callingMethod, LogData logData, HttpRequest *pHttpRequest, ConnectionHolder *pConnectionHolder, char** customErr)
{
	char* methodDesc = malloc(strlen(callingMethod) + 36);
	int bytesRead = 0;
	SE_INT result = FAILURE;
	BOOL finished = FALSE;

	sprintf(methodDesc, "%s::receiveBodyUnknownLength\0", callingMethod);

	while (!finished)
	{
		bytesRead = 0;

		result = receiveData(handle, methodDesc, logData, pHttpRequest->pHttpClient, pHttpRequest->responseBody, pConnectionHolder, &bytesRead);

		finished = bytesRead == 0 || result != SUCCESS;
	}

	Log(handle, LOG_VERBOSE, 0, 0, methodDesc, logData, "Received response body (%d bytes) - connection %s by server", pHttpRequest->responseBody->used, result == FAILURE ? "terminated" : "closed");

	free(methodDesc);

	return SUCCESS;
}
