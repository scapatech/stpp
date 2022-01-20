#include "scapaapi.hpp"

int SendShort(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, unsigned short data)
{
	int rtn = FAILURE;
	unsigned short networkOrder = htons(data);

	if ((rtn = SE_XChannelSend(channel, &networkOrder, sizeof(unsigned short))) != SUCCESS)
		rtn = logger->Log(client, LOG_ERROR, GetLastError(), ERRTYPE_CONNECTIVITY, errId, errMsgLen, methodDesc, "Failed to send short data (value:%d) - SE_XChannelSend() failed.", data);

	return rtn;
}

int SendInt(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, unsigned int data)
{
	int rtn = FAILURE;
	unsigned int networkOrder = htonl(data);

	if ((rtn = SE_XChannelSend(channel, &networkOrder, sizeof(unsigned int))) != SUCCESS)
		rtn = logger->Log(client, LOG_ERROR, GetLastError(), ERRTYPE_CONNECTIVITY, errId, errMsgLen, methodDesc, "Failed to send integer data (value:%d) - SE_XChannelSend() failed.", data);

	return rtn;
}

int SendLong(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, long long data)
{
	char longStr[16];
	sprintf(longStr, "%lld\0", data);

	return SendString(client, errId, errMsgLen, methodDesc, channel, longStr);
}

int SendFloat(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, float data)
{
	char floatStr[32];
	sprintf(floatStr, "%f\0", data);

	return SendString(client, errId, errMsgLen, methodDesc, channel, floatStr);
}

int SendString(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, char* data)
{
	int rtn = FAILURE;
	int size = data ? strlen(data) : 0;

	if ((rtn = SendInt(client, errId, errMsgLen, methodDesc, channel, size)) == SUCCESS)	// Send the size of the string
		if ((rtn = SE_XChannelSend(channel, (void*)(data ? data : ""), size)) != SUCCESS)	// Send the string itself
			rtn = logger->Log(client, LOG_ERROR, GetLastError(), ERRTYPE_CONNECTIVITY, errId, errMsgLen, methodDesc, "Failed to send char data (len:%d) - SE_XChannelSend() failed.", size);

	return rtn;
}

int RecvResult(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel)
{
	int rtn = FAILURE;
	unsigned int len = 0;
	unsigned int type = 0;

	if ((rtn = RecvInt(client, errId, errMsgLen, methodDesc, channel, &type)) == SUCCESS)
	{
		if (type > 0)
		{
			if ((rtn = RecvInt(client, errId, errMsgLen, methodDesc, channel, &len)) == SUCCESS)
			{
				if (len > 0)
				{
					char* errorMsg = (char*)malloc(sizeof(char) * (len + 1));
					memset(errorMsg, 0, len+1);

					if (SE_XChannelRecv(channel, (void*)errorMsg, len) == SUCCESS)
						rtn = logger->Log(client, LOG_ERROR, 0, type, errId, errMsgLen, methodDesc, errorMsg);
					else
						rtn = logger->Log(client, LOG_ERROR, GetLastError(), ERRTYPE_CONNECTIVITY, errId, errMsgLen, methodDesc, "No further details available - SE_XChannelRecv failed while trying to receive error message");

					free(errorMsg);
				}
				else
				{
					rtn = logger->Log(client, LOG_ERROR, 0, type, errId, errMsgLen, methodDesc, "No error message provided");
				}
			}
		}
		else
			rtn = SUCCESS;
	}

	return rtn;
}

int RecvChars(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, char** data)
{
	int rtn = FAILURE;
	unsigned int len = 0;

	if ((rtn = RecvInt(client, errId, errMsgLen, methodDesc, channel, &len)) == SUCCESS)
	{
		//logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "About to read %d characters...", len);

		*data = (char*)realloc(*data, sizeof(char) * (len + 1));
		memset(*data, 0, len+1);

		if (len > 0)
		{
			if (SE_XChannelRecv(channel, (void*)*data, len) == SUCCESS)
				rtn = SUCCESS;
			else
				rtn = logger->Log(client, LOG_ERROR, GetLastError(), ERRTYPE_CONNECTIVITY, errId, errMsgLen, methodDesc, "Failed to read character data from channel. SE_XChannelRecv failed while trying to receive data");
		}
		else
			rtn = SUCCESS;
	}

	return rtn;
}

int RecvString(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, char* data, unsigned int* capacity, BOOL logCapacityError)
{
	int rtn = FAILURE;
	unsigned int len = 0;

	memset(data, 0, *capacity);

	if ((rtn = RecvInt(client, errId, errMsgLen, methodDesc, channel, &len)) == SUCCESS)
	{
		unsigned int required = len + 1;

		if (len > 0)
		{
			if (required <= *capacity)
			{
				if ((rtn = SE_XChannelRecv(channel, (void*)data, len)) != SUCCESS)
					rtn = logger->Log(client, LOG_ERROR, GetLastError(), ERRTYPE_CONNECTIVITY, errId, errMsgLen, methodDesc, "Failed to receive character data (len:%d) - SE_XChannelRecv() failed.", len);
			}
			else
			{
				void* drain = malloc(sizeof(char) * required);

				rtn = logger->Log(client, (logCapacityError?LOG_ERROR:LOG_DEBUG), 0, ERRTYPE_CAPACITY, errId, errMsgLen, methodDesc, "Failed to receive character data (len:%d) - Data's capacity requirement is %d characters (including terminating null character) which exceeds the stated, supplied capacity of %d characters.", len, required, *capacity);
				rtn = ERRTYPE_CAPACITY;

				if (SE_XChannelRecv(channel, drain, len) == SUCCESS)	// We may not be able to fit the data into the supplied buffer, but we still need to drain the data off the stream.
				{
					if (*capacity > 0)
						memcpy(data, drain, *capacity - 1);
				}
				else
					rtn = logger->Log(client, LOG_ERROR, GetLastError(), ERRTYPE_CONNECTIVITY, errId, errMsgLen, methodDesc, "Failed to receive character data (len:%d) - SE_XChannelRecv() failed.", len);

				free(drain);
			}
		}
		else
			rtn = SUCCESS;

		*capacity = required;
	}

	return rtn;
}

int RecvShort(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, unsigned short* data)
{
	int rtn = FAILURE;
	unsigned short networkOrder = htons(0);

	if ((rtn = SE_XChannelRecv(channel, &networkOrder, sizeof(unsigned short))) == SUCCESS)
		*data = ntohs(networkOrder);
	else
		rtn = logger->Log(client, LOG_ERROR, GetLastError(), ERRTYPE_CONNECTIVITY, errId, errMsgLen, methodDesc, "Failed to receive short data. SE_XChannelRecv() failed.");

	return rtn;
}

int RecvInt(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, unsigned int* data)
{
	int rtn = FAILURE;
	unsigned int networkOrder = htonl(0);

	if ((rtn = SE_XChannelRecv(channel, &networkOrder, sizeof(unsigned int))) == SUCCESS)
		*data = ntohl(networkOrder);
	else
		rtn = logger->Log(client, LOG_ERROR, GetLastError(), ERRTYPE_CONNECTIVITY, errId, errMsgLen, methodDesc, "Failed to receive integer data. SE_XChannelRecv() failed.");

	return rtn;
}

int RecvLong(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, long long* data)
{
	int rtn = FAILURE;
	unsigned int capacity = 32;
	char longStr[32];

	memset(longStr, 0, capacity);

	rtn = RecvString(client, errId, errMsgLen, methodDesc, channel, longStr, &capacity, TRUE);

	if (rtn == SUCCESS && sscanf(longStr, "%lld", data) != 1)
		rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Failed to receive long data. Received string (\"%s\") cannot be parsed as a long data type.", longStr);

	return rtn;
}

int RecvFloat(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, float* data)
{
	int rtn = FAILURE;
	unsigned int capacity = 32;
	char floatStr[48];

	memset(floatStr, 0, capacity);

	rtn = RecvString(client, errId, errMsgLen, methodDesc, channel, floatStr, &capacity, TRUE);

	if (rtn == SUCCESS && sscanf(floatStr, "%f", data) != 1)
		rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Failed to receive float data. Received string (\"%s\") cannot be parsed as a float data type.", floatStr);

	return rtn;
}

BOOL isLocalHost(ScapaAPIClient* client, char* methodDesc, const char* host)
{
	BOOL localName = FALSE;
	int errId = 0;
	int errMsgLen = 0;
	char* myMethodDesc = NULL;
	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + (host?strlen(host):0) + 32));
	sprintf(myMethodDesc, "%s - isLocalHost(%s)", methodDesc, host?host:"NULL");
	
	if (host)
	{
		if (strcasecmp(host, "127.0.0.1") == 0 || strcasecmp(host, "localhost") == 0)
		{
			localName = TRUE;
		}
		else
		{
			struct hostent *entry;

			char hostName[255];
				
			gethostname(hostName, 255);

			if (entry = gethostbyname(hostName))
			{
				logger->Log(client, LOG_DEBUG, 0, 0, &errId, &errMsgLen, myMethodDesc, "Localhost name : %s", entry->h_name);

				if ((localName = strcasecmp(host, entry->h_name) == 0))
				{
					logger->Log(client, LOG_DEBUG, 0, 0, &errId, &errMsgLen, myMethodDesc, "Matched on localhost name: %s", entry->h_name);
				}
				else
				{
					int i=0;
					char **pAlias;

					for (pAlias = entry->h_aliases; *pAlias && !localName; pAlias++)
					{
						logger->Log(client, LOG_DEBUG, 0, 0, &errId, &errMsgLen, myMethodDesc, "Localhost alias #%d: %s", i, *pAlias);

						if ((localName = strcasecmp(host, *pAlias) == 0))
							logger->Log(client, LOG_DEBUG, 0, 0, &errId, &errMsgLen, myMethodDesc, "Matched on alias #%d: %s", i, *pAlias);

						i++;
					}

					if (!localName)
					{
						struct in_addr addr;
						char ip[24];
						
						i=0;

						while (entry->h_addr_list[i] && !localName) 
						{
							addr.s_addr = *(u_long *)entry->h_addr_list[i];

							sprintf(ip, "%s\0", inet_ntoa(addr));

							logger->Log(client, LOG_DEBUG, 0, 0, &errId, &errMsgLen, myMethodDesc, "Localhost ip #%d: %s", i, ip);

							if ((localName = strcasecmp(host, ip) == 0))
								logger->Log(client, LOG_DEBUG, 0, 0, &errId, &errMsgLen, myMethodDesc, "Matched on ip #%d: %s", i, ip);

							i++;
						}
					}
				}
			}
		}
	}
	else
		localName = TRUE;

	logger->Log(client, LOG_VERBOSE, 0, 0, &errId, &errMsgLen, myMethodDesc, "Result - %s", localName?"TRUE":"FALSE");

	free(myMethodDesc);

	return localName;
}
