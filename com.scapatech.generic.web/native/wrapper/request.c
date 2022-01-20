#include "web.h"

HttpRequest* createHttpRequest(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* pHttpClient)
{
	HttpRequest* pHttpRequest = (HttpRequest*)malloc(sizeof(HttpRequest));

	if (pHttpRequest != NULL)
	{
		BOOL ok = FALSE;
		char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 24));

		sprintf(myMethodDesc, "%s.createHttpRequest\0", methodDesc);

		pHttpRequest->m_run_ok = HTTP_RUN_NOT_USED;

		pHttpRequest->version = NULL;
		pHttpRequest->resource = NULL;
		pHttpRequest->port = NULL;
		pHttpRequest->method = NULL;
		pHttpRequest->pseudoApiDesc = NULL;
		pHttpRequest->host = NULL;
		pHttpRequest->headers = NULL;
		pHttpRequest->cookies = NULL;
		pHttpRequest->content = NULL;
		pHttpRequest->contentType = NULL;
		pHttpRequest->loggableContent = NULL;
		pHttpRequest->loggableContentNote = NULL;

		pHttpRequest->contentLen = 0;

		pHttpRequest->used = 1;

		pHttpRequest->m_using_redirect = FALSE;

		pHttpRequest->transactionLogged = NULL;

		pHttpRequest->requiredBytes = 0;

		pHttpRequest->banking = pHttpClient->banking;

		if ((pHttpRequest->request = createHolder(handle, REQUEST_BUFFER_SIZE)) != NULL)
			if ((pHttpRequest->responseHeader = createHolder(handle, RESPONSE_BUFFER_SIZE)) != NULL)
				if ((pHttpRequest->responseBody = createHolder(handle, RESPONSE_BUFFER_SIZE)) != NULL)
					ok = TRUE;

		pHttpRequest->responseStatus = NULL;
		pHttpRequest->responseContentType = NULL;
		pHttpRequest->responseCode = 0;

		if (!ok)
		{
			Log(handle, LOG_ERROR, GetLastError(), 0, myMethodDesc, logData, "Failed to allocate memory for new HttpRequest's data-buffers, abandoning...");

			destroyRequest(pHttpRequest);
			pHttpRequest = NULL;
		}

		free(myMethodDesc);
	}

	return pHttpRequest;
}

SE_INT webConfigureRequest(SE_HANDLE* handle, char* methodDesc, LogData logData, struct HttpClient* pHttpClient, char* host, char* port, char* method, char* resource, char* headers, char* content, char* version, HttpRequest** ppHttpRequest)
{
	SE_INT sts = SUCCESS;
	char* myMethodDesc = malloc(strlen(methodDesc) + 32);
	HttpRequest* request;
	char* failMsg = NULL;

	sprintf(myMethodDesc, "%s%s::webCreateRequest\0", isTransactionBased(methodDesc) ? "_" : "", methodDesc);

	if ((request = getLastRequest(pHttpClient)) != NULL)	// There is only one, re-useable request.
	{
		int len = 0;

		Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "Using HttpRequest:[%p]", request);

		request->pHttpClient = pHttpClient;

		request->m_run_ok = HTTP_RUN_NOT_USED;

		request->host = host;
		request->port = port;
		request->method = method;
		request->version = version;
		request->banking = pHttpClient->banking;

		request->headersParsed = FALSE;
		request->gunzipped = FALSE;
		request->dechunked = FALSE;

		request->contentLen = 0;

		request->transactionLogged = realloc(request->transactionLogged, 1);
		memset(request->transactionLogged, 0, 1);

		clearBuffers(request);

		request->headers = realloc(request->headers, (len = strlen(headers)) + 1);
		memcpy(request->headers, headers, len);
		memset(request->headers + len, 0, 1);

		request->cookies = realloc(request->cookies, 1);
		memset(request->cookies, 0, 1);

		request->pseudoApiDesc = realloc(request->pseudoApiDesc, (len = strlen(methodDesc)) + 1);
		memcpy(request->pseudoApiDesc, methodDesc, len);
		memset(request->pseudoApiDesc + len, 0, 1);

		request->responseContentType = realloc(request->responseContentType, 1);
		memset(request->responseContentType, 0, 1);

		request->responseStatus = realloc(request->responseStatus, 1);
		memset(request->responseStatus, 0, 1);

		free(request->loggableContent);
		request->loggableContent = NULL;

		free(request->loggableContentNote);
		request->loggableContentNote = NULL;

		request->responseCode = 0;

		if (isPOSTLike(method))
		{
			if (resource == NULL || strlen(resource) == 0)
			{
				request->resource = realloc(request->resource, 1);
				memset(request->resource, 0, 1);
			}
			else if (strstr(resource, "?") != NULL)
			{
				char* encodedResourceString = scapaUrlEncode(handle, myMethodDesc, logData, resource);

				request->resource = realloc(request->resource, (len = strlen(encodedResourceString)) + 1);
				memcpy(request->resource, encodedResourceString, len);
				memset(request->resource + len, 0, 1);

				free(encodedResourceString);
			}
			else
			{
				request->resource = realloc(request->resource, (len = strlen(resource)) + 1);
				memcpy(request->resource, resource, len);
				memset(request->resource + len, 0, 1);
			}
		}
		else
		{
			if (resource == NULL || strlen(resource) == 0)
			{
				if (content == NULL || strlen(content) == 0)
				{
					request->resource = realloc(request->resource, 1);
					memset(request->resource, 0, 1);
				}
				else
				{
					char* encodedQueryString = scapaUrlEncode(handle, myMethodDesc, logData, content);

					request->resource = realloc(request->resource, (len = strlen(encodedQueryString)) + 1);
					memcpy(request->resource, encodedQueryString, len);
					memset(request->resource + len, 0, 1);

					free(encodedQueryString);
				}
			}
			else
			{
				request->resource = realloc(request->resource, (len = strlen(resource)) + 1);
				memcpy(request->resource, resource, len);
				memset(request->resource + len, 0, 1);

				if (content && strcmp(content, ""))
				{
					char* encodedQueryString = scapaUrlEncode(handle, myMethodDesc, logData, content);
					int contentLen = strlen(encodedQueryString);

					request->resource = realloc(request->resource, len + contentLen + 2);
					memset(request->resource + len, '?', 1);
					len++;
					memcpy(request->resource + len, encodedQueryString, contentLen);
					len += contentLen;
					memset(request->resource + len, 0, 1);

					free(encodedQueryString);
				}
			}
		}

		if (isGETLike(method))
		{
			request->content = realloc(request->content, 1);
			memset(request->content, 0, 1);
		}
		else
		{
			getHeaderValue(handle, myMethodDesc, logData, request, TRUE, "Content-Type", &request->contentType, 0);

			if (content == NULL || strcmp(content, "") == 0)
			{
				request->content = realloc(request->content, 1);
				memset(request->content, 0, 1);
			}
			else
			{
				BOOL done = FALSE;

				if (request->contentType != NULL);
				{
					if (stristr(request->contentType, "multipart/form-data") || stristr(request->contentType, "application/octet-stream")/* || strstr(request->contentType, "[SCAPA_BASE64]") != NULL*/)
					{
						char* base64Decoded = NULL;
						size_t unprocessedSize = strlen(content);
						char* note = NULL;
						
						// Create a 'copy' of the unprocessed (and therefore printable) request-content, for use later in logging.
						request->loggableContent = realloc(request->loggableContent, unprocessedSize + 1);
						memcpy(request->loggableContent, content, unprocessedSize);
						memset(request->loggableContent + unprocessedSize, 0, 1);

						// Now we can process the request->content into its binary (non-printable) form, as expected by the server.
						if ((sts = scapaBase64Decode(handle, myMethodDesc, logData, content, &base64Decoded, &len)) == SUCCESS)
						{
							if (len != unprocessedSize)
								note = "Request Body Note: [SCAPA_BASE64] tags, and their undecoded content, are shown for logging purposes only. The Tags were removed and data was successfully decoded before being sent to the server.";
						}
						else
						{
							note = "Request Body Note: Base64-decoding of data between [SCAPA_BASE64] tags failed.";

							failMsg = (char*)malloc(128);
							sprintf(failMsg, " - Failed to decode data between [SCAPA_BASE64] tags - Check Engine Console for more details.");
						}

						if (note != NULL)
						{
							request->loggableContentNote = realloc(request->loggableContentNote, strlen(note) + 1);
							sprintf(request->loggableContentNote, note);
						}

						request->content = realloc(request->content, len + 1);
						memcpy(request->content, base64Decoded, len);
						memset(request->content + len, 0, 1);

						free(base64Decoded);
						done = TRUE;
					}
					else if (stristr(request->contentType, "application/x-www-form-urlencoded"))
					{
						char *urlEncodedContent = scapaUrlEncode(handle, myMethodDesc, logData, content);

						request->content = realloc(request->content, (len = strlen(urlEncodedContent)) + 1);
						memcpy(request->content, urlEncodedContent, len);
						memset(request->content + len, 0, 1);

						free(urlEncodedContent);
						done = TRUE;
					}
				}

				if (!done)
				{
					request->content = realloc(request->content, (len = strlen(content)) + 1);
					memcpy(request->content, content, len);
					memset(request->content + len, 0, 1);
				}

				request->contentLen = len;

				decodeSCAPAEncodedCharacters(request);
			}
		}

		*ppHttpRequest = request;
	}
	else
	{
		failMsg = (char*)malloc(64);
		sprintf(failMsg, " - Client's Request object not found (internal error).");

		sts = FAILURE;
	}

	free(myMethodDesc);

	if (sts != SUCCESS)
		Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Failed - Unable to construct valid Web request%s", failMsg ? failMsg : "");

	if (failMsg != NULL)
		free(failMsg);

	return sts;
}

HttpRequest* getLastRequest(HttpClient* client)
{
	return client->rqust;
}

BOOL isPOSTLike(char* method)
{
	return stristr(method, "POST") == method || stristr(method, "PUT") == method || stristr(method, "PATCH") == method;
}

BOOL isGETLike(char* method)
{
	return stristr(method, "GET") == method || stristr(method, "DELETE") == method;
}

/**
 * Fills the request, response header and response body data fields with '\0', and sets used
 * to zero ie it gets rid of everything
 *
 * @param		pHttpRequest		Pointer to an HttpRequest
 */
void clearBuffers(HttpRequest* pHttpRequest)
{
	EnterCriticalSection(&m_critical_section);

	memset(pHttpRequest->request->data, '\0', pHttpRequest->request->size);
	pHttpRequest->request->used = 0;

	memset(pHttpRequest->responseHeader->data, '\0', pHttpRequest->responseHeader->size);
	pHttpRequest->responseHeader->used = 0;

	memset(pHttpRequest->responseBody->data, '\0', pHttpRequest->responseBody->size);
	pHttpRequest->responseBody->used = 0;

	LeaveCriticalSection(&m_critical_section);
}

/**
 *	Frees the memory owned by an HttpRequest, and then frees the request itself. This function
 *	should only be called by httpFreeClient.
 *
 *	@param handle			The Scapa engine handle.
 *	@param pHttpRequest		Pointer to the HttpRequest to be freed.
 *	@return	SUCCESS			Should be returned.
 */
SE_INT destroyRequest(HttpRequest* pHttpRequest)
{
	if (pHttpRequest->request != NULL)
	{
		free((void*)pHttpRequest->request->data);
		free((void*)pHttpRequest->request);
		pHttpRequest->request = NULL;
	}

	if (pHttpRequest->responseHeader != NULL)
	{
		free((void*)pHttpRequest->responseHeader->data);
		free((void*)pHttpRequest->responseHeader);
		pHttpRequest->responseHeader = NULL;
	}

	if (pHttpRequest->responseBody != NULL)
	{
		free((void*)pHttpRequest->responseBody->data);
		free((void*)pHttpRequest->responseBody);
		pHttpRequest->responseBody = NULL;
	}

	if (pHttpRequest->cookies != NULL)
	{
		free(pHttpRequest->cookies);
		pHttpRequest->cookies = NULL;
	}

	if (pHttpRequest->pseudoApiDesc != NULL)
	{
		free(pHttpRequest->pseudoApiDesc);
		pHttpRequest->pseudoApiDesc = NULL;
	}

	if (pHttpRequest->resource != NULL)
	{
		free(pHttpRequest->resource);
		pHttpRequest->resource = NULL;
	}

	if (pHttpRequest->content != NULL)
	{
		free(pHttpRequest->content);
		pHttpRequest->content = NULL;
	}

	if (pHttpRequest->contentType != NULL)
	{
		free(pHttpRequest->contentType);
		pHttpRequest->contentType = NULL;
	}

	if (pHttpRequest->headers != NULL)
	{
		free(pHttpRequest->headers);
		pHttpRequest->headers = NULL;
	}

	if (pHttpRequest->transactionLogged != NULL)
	{
		free(pHttpRequest->transactionLogged);
		pHttpRequest->transactionLogged = NULL;
	}

	if (pHttpRequest->responseContentType != NULL)
	{
		free(pHttpRequest->responseContentType);
		pHttpRequest->responseContentType = NULL;
	}

	if (pHttpRequest->responseStatus != NULL)
	{
		free(pHttpRequest->responseStatus);
		pHttpRequest->responseStatus = NULL;
	}

	free((void*)pHttpRequest);

	return (SUCCESS);
}
