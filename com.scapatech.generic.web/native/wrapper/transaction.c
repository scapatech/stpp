#include "web.h"

SE_INT webRunRequest(SE_HANDLE* handle, char* methodDesc, LogData logData, char useSsl, HttpRequest* pHttpRequest)
{
	SE_INT sts = FAILURE;
	PRErrorCode nsprerr = 0;
	char* customErr = NULL;
	char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 24));

	if ((sts = runRequest(handle, methodDesc, logData, useSsl, pHttpRequest, &nsprerr, &customErr)) != SUCCESS)
	{
		if (isUnauthorized(handle, methodDesc, logData, pHttpRequest, NULL, NULL, 0))
		{
			int providersCount = 0;
			char** providers = (char**)malloc(sizeof(char*));
			char** tokens = (char**)malloc(sizeof(char*));

			sprintf(myMethodDesc, "%s%s::Authenticate\0", isTransactionBased(methodDesc) ? "_" : "", methodDesc);

			providers[0] = NULL;
			tokens[0] = NULL;

			// Mark the transaction as not logged
			pHttpRequest->transactionLogged = realloc(pHttpRequest->transactionLogged, 1);
			memset(pHttpRequest->transactionLogged, 0, 1);

			// First loop through the response headers looking for WWW-Authenticate headers, of which there may be 
			// several at this initial stage, i.e. one for each authentication provider supported by the server.
			// We cache the various providers, and their tokens.
			while (isUnauthorized(handle, myMethodDesc, logData, pHttpRequest, &providers[providersCount], &tokens[providersCount], providersCount))
			{
				providersCount++;

				providers = (char**)realloc(providers, (providersCount + 1) * sizeof(char*));
				tokens = (char**)realloc(tokens, (providersCount + 1) * sizeof(char*));

				providers[providersCount] = NULL;
				tokens[providersCount] = NULL;

				// Mark the transaction as not logged
				pHttpRequest->transactionLogged = realloc(pHttpRequest->transactionLogged, 1);
				memset(pHttpRequest->transactionLogged, 0, 1);
			}

			if (providersCount > 0)
			{
				char* userDesc = getAuthUserDesc(pHttpRequest->pHttpClient);
				char* spn = getServicePrincipalName(pHttpRequest, useSsl);
				int i = 0;

				// Next loop through the cached providers, trying each in turn till we either authenticate or run out of providers.
				for (i = 0; i < providersCount && sts != SUCCESS; i++)
					if (authenticate(handle, myMethodDesc, logData, useSsl, pHttpRequest, providers[i], tokens[i], &nsprerr, &customErr))
						sts = SUCCESS;

				if (sts == SUCCESS)
					Log(handle, LOG_INFO, 0, 0, myMethodDesc, logData, "Authentication(%s) of User:[%s] for Service:[%s] succeeded", providers[i - 1], userDesc, spn);
				else
					Log(handle, LOG_ERROR, 0, 0, myMethodDesc, logData, "Authentication of User:[%s] for Service:[%s] failed", userDesc, spn);

				// Free the memory for each of the cached providers and tokens we found.
				for (i = 0; i < providersCount; i++)
				{
					free(providers[i]);
					free(tokens[i]);
				}

				free(userDesc);
				free(spn);
			}

			// Finally free the containers of the cached providers and tokens
			free(providers);
			free(tokens);
		}

		sprintf(myMethodDesc, "%s%s\0", isTransactionBased(methodDesc) ? "_" : "", methodDesc);

		if (sts != SUCCESS)
		{
			decodeResponse(handle, myMethodDesc, logData, pHttpRequest);

			if (pHttpRequest->responseCode != 0)
			{
				if (pHttpRequest->responseCode >= 200 && pHttpRequest->responseCode < 300) // HTTP Success
				{
					if ((customErr != NULL))
						Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Failed - Response:[%s] - %s", pHttpRequest->responseStatus, customErr);
					else
						Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Failed - Response:[%s] - Unexpected error or connection failure processing the response", pHttpRequest->responseStatus);
				}
				else
					Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Failed - Response:[%s]", pHttpRequest->responseStatus);
			}
			else
			{
				if ((customErr != NULL))
					Log(handle, LOG_ERROR, 0, nsprerr, methodDesc, logData, "Failed - %s", customErr);
				else
					Log(handle, LOG_ERROR, 0, nsprerr, methodDesc, logData, "Failed - Unexpected connection or transaction failure");
			}
		}
	}

	free(customErr);
	free(myMethodDesc);

	return sts;
}

SE_INT runRequest(SE_HANDLE* handle, char* methodDesc, LogData logData, char useSsl, HttpRequest* pHttpRequest, PRErrorCode* nsprerr, char** customErr)
{
	SE_INT sts = FAILURE;
	char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 32));

	sprintf(myMethodDesc, "%s%s::runRequest\0", isTransactionBased(methodDesc) ? "_" : "", methodDesc);

	pHttpRequest->m_run_ok = HTTP_RUN_BAD;

	if (UseRedirect(handle, pHttpRequest, &useSsl) == SUCCESS)
	{
		HttpClient*			client = pHttpRequest->pHttpClient;
		ConnectionHolder*	pConnectionHolder;
		char*				destination = pHttpRequest->host;
		char*				port = pHttpRequest->port;
		int					i = 0;
		BOOL				stale = TRUE;	// We don't know yet if the connection really is stale (probably isn't), but we initialise this variable to TRUE for our own logic reasons. 

		pHttpRequest->m_use_ssl = useSsl;

		formulateRequest(handle, myMethodDesc, logData, pHttpRequest);

		if (client->proxyName != NULL && client->proxyPort != NULL && strcmp(client->proxyName, "") != 0 && strcmp(client->proxyPort, "") != 0)
		{
			destination = client->proxyName;
			port = client->proxyPort;
		}

		while (stale)
		{
			stale = FALSE;

			if ((pConnectionHolder = getConnectionHolder(handle, myMethodDesc, logData, client, destination, port, useSsl)) != NULL)
			{
				int i = 0;
				BOOL connected = FALSE;
				char* retryMessage = (char*)malloc(sizeof(char) * (strlen(myMethodDesc) + 64));

				connected = connectConnectionHolder(handle, myMethodDesc, logData, client, pConnectionHolder, pHttpRequest, LOG_WARNING, customErr) == SUCCESS;
				while (!connected && i < client->retries)
				{// Connection-Retries
					i++;
					sprintf(retryMessage, "%s--Retry:[%d of %d]\0", myMethodDesc, i, client->retries);
					connected = connectConnectionHolder(handle, retryMessage, logData, client, pConnectionHolder, pHttpRequest, LOG_WARNING, customErr) == SUCCESS;
				}

				free(retryMessage);

				if (connected)
				{
					int result = runTransaction(handle, myMethodDesc, logData, client, pHttpRequest, pConnectionHolder, customErr);

					if (result == SUCCESS)
					{
						if (pHttpRequest->banking == BANKING_ON && logData.client->logResponse && willLog(LOG_INFO, logData))
							decodeResponse(handle, myMethodDesc, logData, pHttpRequest);

						if (validateHttpResponseCode(handle, myMethodDesc, logData, client, pHttpRequest->responseCode))
							sts = SUCCESS;
					}
					else if (result == CONNECTION_STALE && i == 0)
					{
						stale = TRUE;

						// Mark the transaction as not logged
						pHttpRequest->transactionLogged = realloc(pHttpRequest->transactionLogged, 1);
						memset(pHttpRequest->transactionLogged, 0, 1);
					}
				}
				else
				{
					*nsprerr = pConnectionHolder->nsprerr;
					freeupCloseConnectionHolder(handle, pConnectionHolder);
				}
			}
			i++;
		}
	}

	free(myMethodDesc);

	return sts;
}

/**
 * Determines the entity type of the returned header contained by an HttpRequest
 *
 * @param		handle			Pointer to the Scapa engine handle
 * @param		pHttpRequest	Pointer to an HttpRequest
 *
 * @return		FAILURE if there has been an unexpected problem with the HttpRequest's fields not
 *				being set properly, the type of entity.  Possibilities are
 *
 *				ENTITY_NO_BODY - there is no body at all
 *				ENTITY_CONTENT_LENGTH - a content length is specified in the header
 *				ENTITY_CHUNKED - the return will use chunked encoding
 *				ENTITY_UNKNOWN - unable to determine what the entity type was
 */
SE_INT determineEntityType(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpRequest* pHttpRequest, char** customError)
{
	SE_INT entityType = FAILURE;

	entityType = ENTITY_NO_BODY;

	if (strcmp(pHttpRequest->method, "HEAD") != 0)	 // The response to a HEAD request never has a body
	{
		int httpStatusCode = pHttpRequest->responseCode;

		if (!(httpStatusCode>=100 && httpStatusCode<200) && httpStatusCode != 204 && httpStatusCode != 304) // 1xx, 204 or 304 means there is no content/body
		{
			if (isResponseChunked(handle, methodDesc, logData, pHttpRequest))
			{
				entityType = ENTITY_CHUNKED;
			}
			else
			{
				char* contentLength = NULL;

				if (getHeaderValue(handle, methodDesc, logData, pHttpRequest, FALSE, "Content-Length", &contentLength, 0))
				{
					long long len = 0L;
					char* parseError = NULL;

					entityType = FAILURE;

					if (string2Int(contentLength, 10, &len, &parseError))
					{
						if (len >= 0L)
						{
							if (len < INT_MAX)
							{
								pHttpRequest->requiredBytes = (int)len;
								entityType = ENTITY_CONTENT_LENGTH;
							}
							else
							{
								*customError = realloc(*customError, 128);
								sprintf(*customError, "Invalid Content-Length:[%lld] - Value exceeds maximum supported value %d", len, INT_MAX);
								Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, *customError);
							}
						}
						else
						{
							*customError = realloc(*customError, 96);
							sprintf(*customError, "Invalid Content-Length:[%lld] - Value is negative", len);
							Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, *customError);
						}
					}
					else
					{
						*customError = realloc(*customError, strlen(contentLength) + strlen(parseError) + 48);
						sprintf(*customError, "Invalid Content-Length:[%s] - %s", contentLength, parseError);
						Log(handle, LOG_WARNING, GetLastError(), 0, methodDesc, logData, *customError);
					}

					free(parseError);
				}
				else if (httpStatusCode < 300 || httpStatusCode > 399)
					entityType = ENTITY_UNKNOWN;

				free(contentLength);
			}
		}
	}

	return entityType;
}


void formulateRequest(SE_HANDLE* handle, char *callingMethod, LogData logData, HttpRequest* request)
{
	SE_INT rtn = SUCCESS;
	int len = 0;
	int methodLen = strlen(request->method);
	int resourceLen = strlen(request->resource);
	int versionLen = strlen(request->version);
	int hostLen = strlen(request->host);
	int headersLen = 0;
	int cookiesLen = 0;
	int cookiesCount = 0;
	char* cookies = NULL;
	//char* connection = NULL;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));

	sprintf(methodDesc, "%s%s::formulateRequest\0", isTransactionBased(callingMethod) ? "_" : "", callingMethod);

	/*
	if (getHeaderValue(handle, methodDesc, logData, request, TRUE, "Connection", &connection, 0))
	{
		if (stristr(connection, "Upgrade") == connection)
		{
			Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, "Request header 'Connection: %s' detected. Connection upgrades are not supported by Scapa Web runtime client. Header will be removed", connection);
			setRequestHeader(handle, methodDesc, logData, request, "Connection", NULL, TRUE, LOG_DEBUG);
		}
	}
	*/

	cookies = getRequestCookies(handle, methodDesc, logData, request, &cookiesLen, &cookiesCount);
	if (cookiesCount > 0)
		setRequestHeader(handle, methodDesc, logData, request, "Cookie", cookies, FALSE, LOG_DEBUG);

	if (isPOSTLike(request->method))
	{
		char lenStr[32];
		sprintf(lenStr, "%d\0", request->contentLen);
		setRequestHeader(handle, methodDesc, logData, request, "Content-Length", lenStr, TRUE, LOG_DEBUG);
	}

	headersLen = strlen(request->headers);

	len = methodLen + resourceLen + versionLen + hostLen + headersLen + cookiesLen + request->contentLen + 128;
	while (len > request->request->size + 1)
		expandHolder(handle, request->request);

	len = 0;

	memcpy(request->request->data + len, request->method, methodLen);
	len += methodLen;
	memset(request->request->data + len, ' ', 1);
	len++;
	memcpy(request->request->data + len, request->resource, resourceLen);
	len += resourceLen;
	memset(request->request->data + len, ' ', 1);
	len++;
	memcpy(request->request->data + len, request->version, versionLen);
	len += versionLen;
	memcpy(request->request->data + len, "\r\n", 2);
	len += 2;

	memcpy(request->request->data + len, "Host: ", 6);
	len += 6;
	memcpy(request->request->data + len, request->host, hostLen);
	len += hostLen;
	memcpy(request->request->data + len, "\r\n", 2);
	len += 2;

	memcpy(request->request->data + len, request->headers, headersLen);
	len += headersLen;

	memcpy(request->request->data + len, "\r\n", 2);
	len += 2;

	memcpy(request->request->data + len, request->content, request->contentLen);
	len += request->contentLen;

	request->request->used = len;

	memset(request->request->data + len, 0, request->request->size - request->request->used);

	Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Formulated %s %s request (%d cookie%s added) for %s:%s", request->version, request->method, cookiesCount, cookiesCount == 1 ? "" : "s", request->host, request->port);

	//free(connection);
	free(cookies);
	free(methodDesc);
}

SE_INT runTransaction(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* pHttpClient, HttpRequest* pHttpRequest, ConnectionHolder* pConnectionHolder, char** customErr)
{
	int result = FAILURE;
	BOOL keepAlive = FALSE;
	BOOL unknownBodyLen = FALSE;

	if (PR_Send(pConnectionHolder->connectionSocket.sslSocket, pHttpRequest->request->data, pHttpRequest->request->used, 0, PR_SecondsToInterval(pHttpClient->timeout)) > 0)
	{
		int headersCount = 0;
		int cookiesCount = 0;

		if (willLog(LOG_DEBUG, logData))
			Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "NSPR::PR_Send() - Sent %d bytes to %s", pHttpRequest->request->used, pConnectionHolder->destination);

		logRequestHeaders(handle, methodDesc, logData, pHttpRequest, &headersCount);

		if (willLog(LOG_INFO, logData))
		{
			char* contentMsg = malloc(64);

			memset(contentMsg, 0, 64);

			if (isPOSTLike(pHttpRequest->method))
			{
				if (pHttpRequest->contentLen <= 0)
					sprintf(contentMsg, ", and no content\0");
				else
				{
					char* requestContentType = NULL;

					getHeaderValue(handle, methodDesc, logData, pHttpRequest, TRUE, "Content-Type", &requestContentType, 0);

					if (requestContentType != NULL)
					{
						contentMsg = realloc(contentMsg, strlen(requestContentType) + 64);
						sprintf(contentMsg, ", and %d bytes of content (%s)\0", pHttpRequest->contentLen, requestContentType);
					}
					else
						sprintf(contentMsg, ", and %d bytes of content (unknown type)\0", pHttpRequest->contentLen);

					free(requestContentType);
				}
			}

			cookiesCount = countRequestCookies(handle, methodDesc, logData, pHttpRequest);

			Log(handle, LOG_VERBOSE, 0, 0, methodDesc, logData, "Sent Request:[%s %s %s://%s%s] with %d header%s, %d cookie%s%s", pHttpRequest->version, pHttpRequest->method, pHttpRequest->m_use_ssl == 00000001 ? "https" : "http", pHttpRequest->host, pHttpRequest->resource, headersCount, headersCount == 1 ? "" : "s", cookiesCount, cookiesCount == 1 ? "" : "s", contentMsg);

			free(contentMsg);
		}

		headersCount = 0;
		cookiesCount = 0;

		if ((pHttpRequest->headersParsed = (result = receiveHeaders(handle, methodDesc, logData, pHttpRequest, pConnectionHolder, &headersCount)) == SUCCESS))
		{
			getResponseCookies(handle, methodDesc, logData, pHttpClient, pHttpRequest, &cookiesCount);

			getHeaderValue(handle, methodDesc, logData, pHttpRequest, FALSE, "Content-Type", &(pHttpRequest->responseContentType), 0);	// Cache the response content-type 

			// Receive the response body
			switch ((result = determineEntityType(handle, methodDesc, logData, pHttpRequest, customErr)))
			{
			case ENTITY_CONTENT_LENGTH:	// Response body length is provided in headers.
				result = handleContentLength(handle, methodDesc, logData, pHttpRequest, pConnectionHolder, customErr);
				break;
			case ENTITY_CHUNKED:		// Response body is chunked.
				result = receiveChunkedBody(handle, methodDesc, logData, pHttpRequest, pConnectionHolder, customErr);
				pHttpRequest->dechunked = TRUE;	// We'll mark it de-chunked, even though receiveChunkedBody() may have failed. If its broken there's no point in trying to dechunk it later.
				break;
			case ENTITY_NO_BODY:		// Response body is empty.
				result = SUCCESS;
				Log(handle, LOG_VERBOSE, 0, 0, methodDesc, logData, "Response does not have a body");
				break;
			case ENTITY_UNKNOWN:		// Standard HTTP 1.0 behaviour (basically; we assume everything we receive is part of the body, until a new request is made on the same connection, or the connection closes).
				unknownBodyLen = TRUE;
				result = handleUnknownConnection(handle, methodDesc, logData, pHttpRequest, pConnectionHolder, customErr);
				break;
			default:					// The only other possibility is FAILURE.
				result = FAILURE;		// The result value should already've been set as such, but we'll just make sure.
			}

			if (result == SUCCESS)
			{
				pHttpRequest->m_run_ok = HTTP_RUN_GOOD;

				if (willLog(LOG_INFO, logData))
				{
					char* bodyDesc = NULL;
					int contentLen = pHttpRequest->responseBody->used;

					if (contentLen > 0)
					{
						if (pHttpRequest->responseContentType && strcmp(pHttpRequest->responseContentType, ""))
						{
							bodyDesc = malloc(strlen(pHttpRequest->responseContentType) + 64);
							sprintf(bodyDesc, "%d bytes of content (%s)\0", contentLen, pHttpRequest->responseContentType);
						}
						else
						{
							bodyDesc = malloc(64);
							sprintf(bodyDesc, "%d bytes of content (unknown type)\0", contentLen);
						}
					}
					else
					{
						bodyDesc = malloc(16);
						sprintf(bodyDesc, "no content\0");
					}

					Log(handle, LOG_VERBOSE, 0, 0, methodDesc, logData, "Received Response:[%s] from %s with %d header%s, %d cookie%s, and %s", pHttpRequest->responseStatus, pHttpRequest->host, headersCount, headersCount == 1 ? "" : "s", cookiesCount, cookiesCount == 1 ? "" : "s", bodyDesc);

					free(bodyDesc);
				}

				if (!unknownBodyLen)
				{
					if (keepAlive = stristr(pHttpRequest->responseStatus, "HTTP/1.1 ") == pHttpRequest->responseStatus)
					{
						char* connectionHeader = NULL;
						char* connectionValue = NULL;

						if (getHeaderValue(handle, methodDesc, logData, pHttpRequest, FALSE, connectionHeader = "Connection", &connectionValue, 0)
							|| getHeaderValue(handle, methodDesc, logData, pHttpRequest, FALSE, connectionHeader = "Proxy-Connection", &connectionValue, 0))
						{
							if (!(keepAlive = (stristr(connectionValue, "keep-alive") == connectionValue)))
							{
								if (stristr(connectionValue, "close") == connectionValue)
									Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Connection to %s:%s is transient - Connection will be closed", pHttpRequest->host, pHttpRequest->port);
								else if (stristr(connectionValue, "upgrade") == connectionValue)
									Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, "Connection to %s:%s cannot be upgraded (not supported) - Connection will be closed", pHttpRequest->host, pHttpRequest->port);
								else
									Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, "Connection to %s:%s is of unknown status - Header:[%s] - Value:[%s] - Connection will be closed", pHttpRequest->host, pHttpRequest->port, connectionHeader, connectionValue);
							}
						}

						free(connectionValue);
					}
					else
						Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Response's HTTP version is not 1.1 - Connection to %s:%s will be closed", pHttpRequest->host, pHttpRequest->port);

					if (keepAlive)
					{
						char* keepAliveConfig = NULL;
						getHeaderValue(handle, methodDesc, logData, pHttpRequest, FALSE, "Keep-Alive", &keepAliveConfig, 0);
						keepAlive = configureKeepAlive(handle, methodDesc, logData, pConnectionHolder, keepAliveConfig);
						free(keepAliveConfig);
					}
				}
				else
					Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Response's body length was not specified (HTTP version 1.0 style) - Connection to %s:%s will be closed", pHttpRequest->host, pHttpRequest->port);
			}
		}
		else if (result == CONNECTION_STALE)
		{
			Log(handle, LOG_VERBOSE, 0, 0, methodDesc, logData, "Keep-Alive connection has gone stale - Connection to %s:%s will be re-established and request re-issued", pHttpRequest->host, pHttpRequest->port);
		}
		else
		{
			*customErr = realloc(*customErr, 96);
			sprintf(*customErr, "Connection %s before receiving %s\0", result == CONNECTION_CLOSED_BY_SERVER ? "closed by server" : "failed", pHttpRequest->responseBody->used > 0 ? "end of response headers" : "any response data" );
			Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, *customErr);
		}
	}
	else
	{
		*customErr = realloc(*customErr, strlen(pConnectionHolder->destination) + 96);
		sprintf(*customErr, "Failed to send request to server (%s) - NSPR::PR_Send() failed", pConnectionHolder->destination);
		Log(handle, LOG_WARNING, 0, pConnectionHolder->nsprerr = PR_GetError(), methodDesc, logData, *customErr);
	}

	if (keepAlive)
	{
		pConnectionHolder->inUse = FALSE;
		Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Connection to %s:%s is persistent - Keep-Alive", pHttpRequest->host, pHttpRequest->port);
	}
	else
		closeConnection(handle, methodDesc, logData, pConnectionHolder);

	return result;
}