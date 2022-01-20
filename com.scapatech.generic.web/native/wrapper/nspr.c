#include "web.h"

/**
 * Creates an NSPR socket from the fields of a ConnectionHolder
 *
 * @param		handle				The Scapa engine handle
 * @param		pHttpClient			Pointer to an HttpClient
 * @param		pConnectionHolder	Pointer to a ConnectionHolder
 *
 * @return		SUCCESS if the socket creation works
 *				FAILURE otherwise
 */
SE_INT createNSPRSocket(SE_HANDLE *handle, char *methodDesc, LogData logData, HttpClient *pHttpClient, ConnectionHolder *pConnectionHolder, HttpRequest *pHttpRequest, int failureLevel, char** customErr)
{
	SE_INT		sts = FAILURE;
	PRHostEnt	hostEntry;
	char		buffer[256];
	char*		failedFunctionName = NULL;
	char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(pConnectionHolder->destination) + strlen(pConnectionHolder->port) + 24));

	sprintf(myMethodDesc, "%s::createNSPRSocket(%s:%s)\0", methodDesc, pConnectionHolder->destination, pConnectionHolder->port);

	if (PR_GetHostByName(pConnectionHolder->destination, buffer, 256, &hostEntry) == PR_SUCCESS)
	{
		PRNetAddr addr;

		if (PR_EnumerateHostEnt(0, &hostEntry, (unsigned short)atoi(pConnectionHolder->port), &addr) >= 0)
		{
			if ((pConnectionHolder->connectionSocket.sslSocket = setupSSLSocket(handle, myMethodDesc, logData, pHttpClient, pConnectionHolder, &addr, pHttpRequest, failureLevel)))
			{
				BOOL connected = TRUE;

				if (pConnectionHolder->useSsl == 00000000 || (pConnectionHolder->useSsl == 00000001 && pHttpClient->proxyName == NULL))
					connected = PR_Connect(pConnectionHolder->connectionSocket.sslSocket, &addr, PR_SecondsToInterval(pHttpClient->timeout)) == PR_SUCCESS;

				if (connected)
				{
					if (pConnectionHolder->useSsl == 00000001)
					{
						//if (!(connected = SSL_SetURL(pConnectionHolder->connectionSocket.sslSocket, pConnectionHolder->destination) == SECSuccess))
						//	Log(handle, failureLevel, 0, PR_GetError(), methodDesc, logData, "NSPR SSL_SetURL() failed");

						connected = FALSE;

						if ((SSL_ResetHandshake(pConnectionHolder->connectionSocket.sslSocket, PR_FALSE)) == SECSuccess)
						{
							if (SSL_SetURL(pConnectionHolder->connectionSocket.sslSocket, pConnectionHolder->destination) == SECSuccess)
							{
								if ((SSL_ForceHandshake(pConnectionHolder->connectionSocket.sslSocket)) == SECSuccess)
									connected = TRUE;
								else
									failedFunctionName = "SSL_ForceHandshake";
							}
							else
								failedFunctionName = "SSL_SetURL";
						}
						else
							failedFunctionName = "SSL_ResetHandshake";
					}

					if (connected)
					{
						Log(handle, LOG_VERBOSE, 0, 0, myMethodDesc, logData, "Connected to %s", pConnectionHolder->destination);
						sts = SUCCESS;
					}
					else
						closeConnection(handle, myMethodDesc, logData, pConnectionHolder);
				}
				else
					failedFunctionName = "PR_Connect";
			}
		}
		else
			failedFunctionName = "PR_EnumerateHostEnt";
	}
	else
		failedFunctionName = "PR_GetHostByName";

	if (sts != SUCCESS)
	{
		if (failedFunctionName)
		{
			*customErr = realloc(*customErr, strlen(pConnectionHolder->destination) + strlen(pConnectionHolder->port) + strlen(failedFunctionName) + 48);
			sprintf(*customErr, "Failed to connect to %s:%s - NSPR::%s() failed\0", pConnectionHolder->destination, pConnectionHolder->port, failedFunctionName);
			Log(handle, LOG_WARNING, 0, pConnectionHolder->nsprerr = PR_GetError(), methodDesc, logData, *customErr);
		}
		else
		{
			*customErr = realloc(*customErr, strlen(pConnectionHolder->destination) + strlen(pConnectionHolder->port) + 48);
			sprintf(*customErr, "Failed to connect to %s:%s - Unexpected error\0", pConnectionHolder->destination, pConnectionHolder->port);
			Log(handle, LOG_WARNING, GetLastError(), 0, methodDesc, logData, *customErr);
		}
	}

	free(myMethodDesc);

	return sts;
}

/**
 * Used to receive data from the Windows socket, storing the data in the Holder, expanding the Holder's
 * size if necessary
 *
 * @param		handle				The Scapa engine handle
 * @param		pHttpClient			Pointer to the HttpClient
 * @param		pHolder				Pointer to a Holder.  Typically, this would be pHttpRequest->responseBody
 * @param		pConnectionHolder	Pointer to an active ConnectionHolder
 *
 * @return		The number of bytes read if the read succeeds
 *				Error codes (all are defined as negative)
 *				RECEIVE_IOCTL_SOCKET_ERROR - unable to determine the amount of data that could be read
 *				RECEIVE_MALLOC_ERROR - memory allocation failure during the reading process
 *				RECEIVE_SOCKET_ERROR - there was a socket read failure
 *				RECEIVE_TIMEOUT - there was a timeout during the read process
 */
SE_INT receiveData(SE_HANDLE *handle, char *methodDesc, LogData logData, HttpClient *pHttpClient, Holder *pHolder, ConnectionHolder *pConnectionHolder, int* bytesRead)
{
	SE_INT sts = FAILURE;

	*bytesRead = 0;

	// If there is only a small amount of room left in the Holder, we double its size
	while (pHolder->size - pHolder->used < 1028)
		expandHolder(handle, pHolder);

	*bytesRead = PR_Recv(pConnectionHolder->connectionSocket.sslSocket, pHolder->data + pHolder->used, pHolder->size - pHolder->used - 1, 0, PR_SecondsToInterval(pHttpClient->timeout));

	if (*bytesRead > 0)	// Success - we received some data
	{
		pHolder->used += *bytesRead;
		pHolder->data[pHolder->used] = '\0';

		sts = SUCCESS;

		if (willLog(LOG_DEBUG, logData))
			Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "NSPR::PR_Recv() - Received %d bytes from %s", *bytesRead, pConnectionHolder->destination);
	}
	else if (*bytesRead == 0)	// Connection closed by server
	{
		sts = CONNECTION_CLOSED_BY_SERVER;
	}
	else    // Connection failure or reset
	{
		pConnectionHolder->nsprerr = PR_GetError();

		if (pConnectionHolder->nsprerr == PR_CONNECT_RESET_ERROR)
			sts = CONNECTION_CLOSED_BY_SERVER;
	}

	return sts;
}


/**
 * Manually closes the connection on the socket held by the HttpRequest
 *
 * @param		handle			The Scapa engine handle
 * @param		pHttpRequest	Pointer to an HttpRequest
 */
SE_INT closeConnection(SE_HANDLE *handle, char *callingMethod, LogData logData, ConnectionHolder *pConnectionHolder)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));

	sprintf(methodDesc, "%s%s::closeConnection()\0", isTransactionBased(callingMethod) ? "_" : "", callingMethod);

	EnterCriticalSection(&m_critical_section);

	if (pConnectionHolder->connectionSocket.sslSocket != NULL)
	{
		if (PR_Close(pConnectionHolder->connectionSocket.sslSocket) == PR_SUCCESS)
			Log(handle, LOG_VERBOSE, 0, 0, methodDesc, logData, "Disconnected from %s", pConnectionHolder->destination);
		else
			Log(handle, LOG_ERROR, 0, pConnectionHolder->nsprerr = PR_GetError(), methodDesc, logData, "NSPR::PR_Close() failed");

		pConnectionHolder->connectionSocket.sslSocket = NULL;
	}
	else
		Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Already disconnected from %s", pConnectionHolder->destination);

	pConnectionHolder->connected = FALSE;
	pConnectionHolder->connectionTime = 0;
	pConnectionHolder->inUse = FALSE;
	pConnectionHolder->enableNagleAlgorithm = TRUE;
	pConnectionHolder->transactionCount = 0;
	pConnectionHolder->maxTransactions = 0;
	pConnectionHolder->maxConnectionTime = 0;

	LeaveCriticalSection(&m_critical_section);

	free(methodDesc);

	return (SUCCESS);
}

SE_INT closeKeepAliveSockets(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpClient* pHttpClient)
{
	if (pHttpClient->connectionHolderSize > 0)
	{
		if (pHttpClient->connectionHolders != NULL)
		{
			if (pHttpClient->connectionHolders[0] != NULL)
			{
				ConnectionHolder* pConnectionHolder;

				for (int i = 0; i < pHttpClient->connectionHolderSize; ++i)
				{
					pConnectionHolder = pHttpClient->connectionHolders[i];

					if (pConnectionHolder != NULL)
					{
						if (pConnectionHolder->connected)
							closeConnection(handle, methodDesc, logData, pConnectionHolder);
					}
					else
						break;
				}
			}
		}
	}

	return SUCCESS;
}

