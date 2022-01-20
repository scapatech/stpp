#include "web.h"

ConnectionHolder* createConnectionHolder(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* pHttpClient, char* destination, char* port, char useSsl)
{
	ConnectionHolder* pConnectionHolder = malloc(sizeof(ConnectionHolder));

	pConnectionHolder->destination = destination;
	pConnectionHolder->port = port;

	pConnectionHolder->useSsl = useSsl;

	pConnectionHolder->connected = FALSE;
	pConnectionHolder->connectionSocket.sslSocket = NULL;

	pConnectionHolder->inUse = TRUE;

	pConnectionHolder->transactionCount = 0;
	pConnectionHolder->connectionTime = 0;

	pConnectionHolder->maxTransactions = pHttpClient->keepAliveMaxTransactions;
	pConnectionHolder->maxConnectionTime = pHttpClient->keepAliveTimeout;

	pConnectionHolder->enableNagleAlgorithm = TRUE;

	if (addConnectionHolder(handle, methodDesc, logData, pHttpClient, pConnectionHolder) != SUCCESS)
	{
		free(pConnectionHolder);
		pConnectionHolder = NULL;
	}

	return pConnectionHolder;
}

int addConnectionHolder(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* pHttpClient, ConnectionHolder* pConnectionHolder)
{
	int added = FAILURE;

	// Look for an empty slot
	for (int i = 0; i < pHttpClient->connectionHolderSize && added == FAILURE; i++)
		if (pHttpClient->connectionHolders[i] == NULL)
		{
			pHttpClient->connectionHolders[i] = pConnectionHolder;
			added = SUCCESS;
		}

	if (added != SUCCESS)
	{
		//
		// No empty slot -> we need to increase the ConnectionHolders size
		//

		ConnectionHolder**	pOriginalConnectionHolders = pHttpClient->connectionHolders;

		pHttpClient->connectionHolders = malloc(sizeof(char *) * (pHttpClient->connectionHolderSize + DEFAULT_CONNECTION_HOLDER_SIZE));

		if (pHttpClient->connectionHolders != NULL)
		{
			for (int i = 0; i < pHttpClient->connectionHolderSize + DEFAULT_CONNECTION_HOLDER_SIZE; i++)
			{
				//
				// If within the original range, then copy the pointer straight over, otherwise
				// set the value to NULL
				//
				pHttpClient->connectionHolders[i] = i < (pHttpClient->connectionHolderSize - DEFAULT_CONNECTION_HOLDER_SIZE) ? pOriginalConnectionHolders[i] : NULL;
			}

			pHttpClient->connectionHolders[pHttpClient->connectionHolderSize] = pConnectionHolder;
			pHttpClient->connectionHolderSize += DEFAULT_CONNECTION_HOLDER_SIZE;

			free(pOriginalConnectionHolders);

			added = SUCCESS;
		}
		else
		{
			pHttpClient->connectionHolders = pOriginalConnectionHolders;	// Reset

			Log(handle, LOG_ERROR, GetLastError(), 0, methodDesc, logData, "System.malloc() call failed while trying to increase ConnectionHolders size");
		}
	}

	return added;
}

/**
 *	Makes sure that the socket held by the connection holder is ready for action.
 *
 *	@param handle					The Scapa engine handle.
 *	@param pConnectionHolder		Pointer to a ConnectionHolder.
 *	@return SUCCESS / FAILURE		SUCCESS if success, FAILURE if failure.
 */
SE_INT connectConnectionHolder(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpClient* pHttpClient, ConnectionHolder* pConnectionHolder, HttpRequest* pHttpRequest, int failureLevel, char** customErr)
{
	SE_INT rtn = SUCCESS;

	if (pConnectionHolder->connected && isExpired(handle, methodDesc, logData, pConnectionHolder))
	{
		closeConnection(handle, methodDesc, logData, pConnectionHolder);
		pConnectionHolder->inUse = TRUE;
	}

	EnterCriticalSection(&m_critical_section);

	pConnectionHolder->nsprerr = 0;

	// See if the connection holder already has an open socket connection.
	if ((pConnectionHolder->connectionSocket.sslSocket == NULL))
	{
		// If not, create a new NSPR socket.		
		if ((rtn = createNSPRSocket(handle, methodDesc, logData, pHttpClient, pConnectionHolder, pHttpRequest, failureLevel, customErr)) == SUCCESS)
		{
			pConnectionHolder->connected = TRUE;
			pConnectionHolder->connectionTime = time(NULL);

			pConnectionHolder->transactionCount = 1;

			pConnectionHolder->maxTransactions = pHttpClient->keepAliveMaxTransactions;

			pConnectionHolder->maxConnectionTime = pHttpClient->keepAliveTimeout;
		}
		else
			freeupCloseConnectionHolder(handle, pConnectionHolder);
	}

	LeaveCriticalSection(&m_critical_section);

	return rtn;
}

/**
 * A ConnectionHolder is a struct containing two pointers, PRNetAddr and PRHostEnt which
 * are (relatively) high cost to create.  They only need to be created once per web
 * address, rather than for every call.  HttpClients cache these information for reuse.  This
 * function returns a ConnectionHolder for the given destination and port, either creating
 * a new one or return one from cache as appropriate
 *
 * @param		handle			The Scapa engine handle
 * @param		pHttpClient		Pointer to an HttpClient
 * @param		destination		A URL
 * @param		port			A port number (as a string)
 * @param		useSsl			Window Socket if 0, Ssl if 1
 *
 * @return		Pointer to a ConnectionHolder for this destination and port
 */
ConnectionHolder* getConnectionHolder(SE_HANDLE* handle, char *callingMethod, LogData logData, HttpClient* pHttpClient, char* destination, char* port, char useSsl)
{
	ConnectionHolder* pConnectionHolder = NULL;

	EnterCriticalSection(&m_critical_section);

	if ((pConnectionHolder = getExistingConnectionHolder(pHttpClient, destination, port, useSsl)) == NULL)
		pConnectionHolder = createConnectionHolder(handle, callingMethod, logData, pHttpClient, destination, port, useSsl);

	LeaveCriticalSection(&m_critical_section);

	return pConnectionHolder;
}

/**
 * Goes through an HttpClient's connection holders to see if there is one which has the
 * same destination and port.  If so, return it
 *
 * @param		pHttpClient				Pointer to an HttpClient
 * @param		destination				A URL.  For these purposes, any char * will do
 * @param		port					A machine port.  Ditto
 *
 * @return		Pointer to an already existing ConnectionHolder, if there is one.  Otherwise NULL
 */
ConnectionHolder* getExistingConnectionHolder(HttpClient* pHttpClient, char* destination, char* port, char useSsl)
{
	ConnectionHolder* pConnectionHolder = NULL;

	for (int i = 0; pConnectionHolder == NULL && i < pHttpClient->connectionHolderSize && pHttpClient->connectionHolders[i] != NULL; i++)
	{
		if (!pHttpClient->connectionHolders[i]->inUse && pHttpClient->connectionHolders[i]->useSsl == useSsl && !strcmp(destination, pHttpClient->connectionHolders[i]->destination) && !strcmp(port, pHttpClient->connectionHolders[i]->port))
		{
			if (!(pHttpClient->connectionHolders[i]->connected && pHttpClient->connectionHolders[i]->enableNagleAlgorithm != pHttpClient->enableNagleAlgorithm))
			{
				// Found one.
				pConnectionHolder = pHttpClient->connectionHolders[i];
				pConnectionHolder->transactionCount++;
				pConnectionHolder->inUse = TRUE;
			}
		}
	}

	return pConnectionHolder;
}

SE_INT freeupCloseConnectionHolder(SE_HANDLE* handle, ConnectionHolder* pConnectionHolder)
{
	EnterCriticalSection(&m_critical_section);

	pConnectionHolder->connectionSocket.sslSocket = NULL;

	pConnectionHolder->connected = FALSE;

	pConnectionHolder->inUse = FALSE;

	pConnectionHolder->enableNagleAlgorithm = TRUE;

	LeaveCriticalSection(&m_critical_section);

	return SUCCESS;
}

BOOL isExpired(SE_HANDLE* handle, char *callingMethod, LogData logData, ConnectionHolder* pConnectionHolder)
{
	BOOL expired = FALSE;

	if (expired = pConnectionHolder->maxTransactions > 0 && pConnectionHolder->transactionCount > pConnectionHolder->maxTransactions)
		Log(handle, LOG_DEBUG, 0, 0, callingMethod, logData, "Connection to %s:%s has reached its maximum allowed transactions (%d) - Connection will be closed", pConnectionHolder->destination, pConnectionHolder->port, pConnectionHolder->maxTransactions);
	else if (expired = pConnectionHolder->maxConnectionTime > 0 && time(NULL) - pConnectionHolder->connectionTime > pConnectionHolder->maxConnectionTime)
		Log(handle, LOG_DEBUG, 0, 0, callingMethod, logData, "Connection to %s:%s has reached its maximum allowed connection-time (%lld seconds) - Connection will be closed", pConnectionHolder->destination, pConnectionHolder->port, pConnectionHolder->maxConnectionTime);

	return expired;
}

BOOL configureKeepAlive(SE_HANDLE* handle, char *callingMethod, LogData logData, ConnectionHolder* pConnectionHolder, char* configuration)
{
	// The configuration string should contain either 1 or 2 name-value-pairs (nvps).
	// Their two possible names are 'timeout' and 'max'. Both values are numeric.
	// Each nvp uses the '=' character to separate it's name and value.
	SE_INT rtn = SUCCESS;

	if (configuration != NULL && strcmp(configuration, "") != 0)
	{
		char* start = configuration;
		char* end = NULL;
		int len = 0;
		int i = 0;
		char* name = NULL;		// We re-use this name and 
		char* value = NULL;		// value for each nvp
		int nameLen = 0;
		int valueLen = 0;

		while (isWhitespace(start[0], FALSE))	// Skip any whitespace at the start of the configuration (there shouldn't really be any).
			start++;

		end = strstr(start, ",");
		len = end ? end - start : strlen(start);

		while (len)	// This is our main loop where we cycle through the list of nvps in the configuration (there should be no more that 2 in the list)
		{
			char* split = memmem(start, "=", len);

			nameLen = 0;
			valueLen = 0;

			if (split != NULL)	// We're dealing with a nvp with both a name and a value, e.g. 'max=100'.
			{
				nameLen = split - start;
				valueLen = (len - nameLen) - 1;

				name = realloc(name, nameLen + 1);
				value = realloc(value, valueLen + 1);

				memcpy(name, start, nameLen);
				memset(name + nameLen, 0, 1);

				while (isWhitespace(name[nameLen - 1], FALSE))	// Trim any whitespace from the end of the name
				{
					nameLen--;
					memset(name + nameLen, 0, 1);
				}

				start = split + 1;	// Move to the first character after the '=', i.e. the start of the value

				while (isWhitespace(start[0], FALSE))	// Skip any whitespace from the start of the value
				{
					start++;
					valueLen--;
				}

				memcpy(value, start, valueLen);
				memset(value + valueLen, 0, 1);

				while (isWhitespace(name[nameLen - 1], FALSE))	// Trim any whitespace from the end of the value
				{
					valueLen--;
					memset(value + valueLen, 0, 1);
				}

				convertToLower(name);

				if (strcmp(name, "timeout") == 0)
				{
					pConnectionHolder->maxConnectionTime = atol(value);
					Log(handle, LOG_DEBUG, 0, 0, callingMethod, logData, "Keep-Alive timeout set to %lld second%s for connection to %s:%s", pConnectionHolder->maxConnectionTime, pConnectionHolder->maxConnectionTime==1L?"":"s", pConnectionHolder->destination, pConnectionHolder->port);
				}
				else if (strcmp(name, "max") == 0)
				{
					pConnectionHolder->maxTransactions = atoi(value);
					Log(handle, LOG_DEBUG, 0, 0, callingMethod, logData, "Keep-Alive max set to %d transaction%s for connection to %s:%s - ", pConnectionHolder->maxTransactions, pConnectionHolder->maxTransactions == 1 ? "" : "s", pConnectionHolder->destination, pConnectionHolder->port);
				}
			}

			// Reset for the next iteration/nvp

			len = 0;

			if (end)
			{
				start = end + 1;

				while (isWhitespace(start[0], FALSE))	// Skip any whitespace at the start of the attribute (there shouldn't really be any).
					start++;

				end = strstr(start, ",");
				len = end ? end - start : strlen(start);
			}

			i++;
		}

		free(name);
		free(value);
	}

	return !isExpired(handle, callingMethod, logData, pConnectionHolder);
}
