/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of validator entity
 * Authors:   Neil Sanderson (NS)
 * Revisions: 2012/01/24 NS initial implementation,
 *
 ***********************************************************************/

#include "engine.h"

#define AGGREGATE_RESTRICTED_USERDEFINED

#define MAX_HOSTS (100)
#define VALIDATOR_TIMEOUT (10000)

static DWORD WINAPI MachineValidationThreadProc(HostValidator *validator);

struct hostent *entry;

/***********************************************************************
 * Function: ValidatorFunction
 * Purpose:  Proxy program entry of validator process
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/
int ValidatorFunction(Engine *engine, int argc, char *argv[])
{
	int       okay;
	Validator	self;
	
	char context[] = "ValidatorFunction";
	
	self.engine = engine;

	if ((okay = ValidatorInitialise(&self, argc, argv)) == SUCCESS)
	{
		if ((okay = ValidatorExecute(&self)) != SUCCESS)
			ValidatorFailure(&self, okay, context, "ValidatorExecute() failed");

		if ((okay = ValidatorFinalise(&self)) != SUCCESS)
			ValidatorFailure(&self, okay, context, "ValidatorFinalise() failed");
	}
	else
		ValidatorFailure(&self, okay, context, "ValidatorInitialise() failed");

	return okay;
}

/***********************************************************************
 * Function: ValidatorInitialise
 * Purpose:  Initialise this instance of validator
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/
int ValidatorInitialise(Validator *self, int argc, char *argv[])
{
	int okay;
	char context[] = "ValidatorInitialise";

	if (argc == 4)
	{
		self->listenerPort = argv[1];
		self->kind = argv[2];
		self->port = argv[3];

		DEBUGF(("%s - kind:%s, port:%s", context, self->kind, self->port));

		self->ident = IDENT_NULL;
		self->queryBytes  = (char *)NULL;
		self->queryByteCount = 0;

		if ((okay = SE_XChannelStartup()) == SUCCESS)
		{
			if ((okay = ListenerBecome(self->kind, self->port, &self->channel)) != SUCCESS)
				ValidatorFailure(self, okay, context, "ListenerBecome() failed");
		}
		else
			ValidatorFailure(self, okay, context, "ChannelStartup() failed");
	}
	else
	{
		char msg[256];
		sprintf(msg, "Incorrect number of arguments for validator : %d\0", argc);
		okay = ValidatorFailure(self, SE_ERROR_VALIDATOR_ARGUMENTS, context, msg);
	}

	return okay;
}

int ValidatorExecute(Validator *self)
{
	char methodDesc[] = "ValidatorExecute";
	int okay = FAILURE;
	char* result = (char*)malloc(sizeof(char));

	sprintf(result, "\0");

	if ((okay = QueryAccept(self)) == SUCCESS)
	{
		if (strlen(self->query) > 0)
		{
			char* host = strtok(self->query, "|");
			int count=0, i=0;

			HostValidator validators[MAX_HOSTS]; // Can't check more than MAX_HOSTS machines at a time
				
			while (host != NULL && count < MAX_HOSTS)
			{
				DWORD threadId = 0;

				validators[count].host = (char*)malloc(sizeof(char) * (strlen(host) + 1));
				sprintf(validators[count].host, "%s\0", host);
				validators[count].lastError = 0;
				validators[count].self = self;

				validators[count].threadHandle = CreateThread(NULL, 0, &MachineValidationThreadProc, &validators[count], 0, &threadId);

				host = strtok(NULL, "|");

				count++;
			}

			for (i=0; i<count; i++)
			{
				char hostMsg[16];

				DWORD threadReturn = WaitForSingleObject(validators[i].threadHandle, VALIDATOR_TIMEOUT);

				if (threadReturn == WAIT_TIMEOUT)
				{
					DWORD exitCode = 0;
					TerminateThread(validators[i].threadHandle, exitCode);
					validators[i].lastError = HOST_VALIDATION_TIMED_OUT;
				}

				sprintf(hostMsg, "%s%d %d\0", i==0?"":":", validators[i].index, validators[i].lastError);

				result = (char*)realloc(result, (sizeof(char) * strlen(result) + strlen(hostMsg) + 1));

				sprintf(result + (sizeof(char) * strlen(result)), "%s%d %d\0", i==0?"":":", validators[i].index, validators[i].lastError);

				CloseHandle(validators[i].threadHandle);
				free(validators[i].host);
			}
		}

		DEBUGF(("%s- Validation Result:[%s]\n", methodDesc, result));

		if ((okay = SE_XChannelSend(&self->channel, (void *)result, SE_XARGUMENT_LIMIT)) != SUCCESS)
		{
			DEBUGF(("%s - ChannelSend [validator] failed [%X]\n", methodDesc, okay));
		}

		free(result);

		DEBUGF(("%s - Sent response\n", methodDesc));

		okay = SUCCESS;
	}
	else
		DEBUGF(("%s: QueryAccept failed [%X]\n", methodDesc, okay));
	
	return okay;
}


/***********************************************************************
 * Function: ValidatorFinalise
 * Purpose:  Finalise this instance of validator
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ValidatorFinalise(Validator *self)
{
	int okay;
	char context[] = "ValidatorFinalise";

	if ((okay = SE_XChannelDisconnect(&self->channel)) == SUCCESS)
	{
		if ((okay = SE_XChannelDelete(&self->channel)) == SUCCESS)
		{
			if ((okay = SE_XChannelCleanup()) != SUCCESS)
				ValidatorFailure(self, okay, context, "ChannelCleanup() failed");
		}
		else
			ValidatorFailure(self, okay, context, "ChannelDelete() failed");
	}
	else
		ValidatorFailure(self, okay, context, "ChannelDisconnect() failed");

	if (self->queryByteCount > 0)
		(void)SE_XMemoryFree((void*)(&self->queryBytes));

	self->queryByteCount = 0;

	return okay;
}

/***********************************************************************
 * Function: ValidatorFailure
 * Purpose:  Prints a failure message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ValidatorFailure(Validator *self, int code, char* context, char* msg)
{
	PRINTF(("VALIDATOR FAILURE - %s - %s (CODE: 0X%08X)", context, msg, code));
	return code;
}

/***********************************************************************
 * Function: QueryAccept
 * Purpose:  Accept validation query on channel
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/
int QueryAccept(Validator *self)
{
	char methodDesc[] = "QueryAccept";
	int okay = FAILURE;

	if ((okay = SE_XChannelRecv(&self->channel, &self->queryByteCount, sizeof(SE_INT))) == SUCCESS)
	{
		SE_XDTIntToNative(&self->queryByteCount);

		self->query = (char*)malloc(sizeof(char) * (self->queryByteCount + 1));
		memset(self->query, 0, self->queryByteCount + 1);

		if (self->queryByteCount > 0)
		{
			//if ((okay = SE_XMemoryAlloc(self->queryByteCount, (void*)(&self->queryBytes))) == SUCCESS)
			{
				DEBUGF(("%s: QueryByteCount:[%d]\n", methodDesc, self->queryByteCount));

				if ((okay = SE_XChannelRecv(&self->channel, (void*)self->query, self->queryByteCount)) == SUCCESS)
				{
					sprintf(self->query + (sizeof(char) * self->queryByteCount), "\0");

					DEBUGF(("%s: QueryByteCount:[%d], Query:[%s]\n", methodDesc, self->queryByteCount, self->query));

					okay = SUCCESS;
				}
				else
					DEBUGF(("%s: ChannelRecv failed [%X]\n", methodDesc, okay));
			}
			/*
			else
			{
				DEBUGF(("%s: Out of memory\n",methodDesc));
				okay = SE_ERROR_PROGRAM_EXHAUSTED_MEMORY;
			}
			*/
		}
		else
		{
			DEBUGF(("%s: Empty Validation Query\n", methodDesc));
			okay = SUCCESS;
		}
	}
	else
		DEBUGF(("%s: ChannelRecv failed [%X]\n", methodDesc, okay));

	return okay;
}

BOOL isLocalHost(Validator* self, char* host, char* port, char* kind)
{
	BOOL localName = FALSE;

	if(strcasecmp(port, self->listenerPort) == 0)
	{
		if (strcasecmp(host, "127.0.0.1") == 0 || strcasecmp(host, "localhost") == 0)
		{
			localName = TRUE;
		}
		else
		{
			if (entry == NULL)
			{
				char hostName[255];
				
				gethostname(hostName, 255);

				if (entry = gethostbyname(hostName))
				{
					char **pAlias;
					int i=0;
					struct in_addr addr;

					DEBUGF(("localhost name: %s\n", entry->h_name));

					for (pAlias = entry->h_aliases; *pAlias; pAlias++) 
						DEBUGF(("%s - alternate name #%d: %s\n", entry->h_name, ++i, *pAlias));

					while (entry->h_addr_list[i]) 
					{
						addr.s_addr = *(u_long *)entry->h_addr_list[i++];
						DEBUGF(("%s - ipv4 address #%d: %s\n", entry->h_name, i, inet_ntoa(addr)));
					}
				}
			}

			if (entry != NULL)
			{
				localName = strcasecmp(host, entry->h_name) == 0;
				
				if (!localName)
				{
					char **pAlias;

					for (pAlias = entry->h_aliases; *pAlias && !localName; pAlias++) 
						localName = strcasecmp(host, *pAlias) == 0;

					if (!localName)
					{
						int i=0;
						struct in_addr addr;

						while (entry->h_addr_list[i] && !localName) 
						{
							addr.s_addr = *(u_long *) entry->h_addr_list[i++];
							localName = strcasecmp(host, inet_ntoa(addr)) == 0;
						}
					}
				}
			}
		}
	}

	return localName;
}


DWORD WINAPI MachineValidationThreadProc(HostValidator *validator)
{
	char name[128];
	char port[8];
	char kind[5];
	char index[4];

	SetLastError(0);
	
	validator->lastError = HOST_VALIDATION_FAILED;
	
	if (sscanf(validator->host, "%s %s %s %s", index, name, port, kind) == 4)
	{
		validator->index = atoi(index);

		if (validator->index > 0)
		{
			if (isLocalHost(validator->self, name, port, kind))
			{
				validator->lastError = 0;
			}
			else
			{
				SE_XChannel listener;

				DEBUGF(("Calling SE_XChannelCreate(%s, %s, %s)\n", name, port, kind));

				if (SE_XChannelCreate(name, port, kind, &listener) == SUCCESS)
				{
					DEBUGF(("Calling SE_XChannelConnect()\n"));

					if (SE_XChannelConnect(&listener) == SUCCESS)
					{
						char message_in[SE_XARGUMENT_ALLOC];
						char message_out[SE_XARGUMENT_ALLOC];

						sprintf(message_out, "SE_PING\0");

						DEBUGF(("Calling SE_XChannelSend()\n"));

						if (SE_XChannelSend(&listener, (void *)message_out, SE_XARGUMENT_LIMIT) == SUCCESS)
						{
							if (SE_XChannelRecv(&listener, (void *)message_in, SE_XARGUMENT_LIMIT) == SUCCESS)
							{
								validator->lastError = strcasecmp(message_in, "SUCCESS") == 0 ? 0 : HOST_VALIDATION_PING_FAILED;
							}
							else
								validator->lastError = HOST_VALIDATION_RECVPING_FAILED;
						}
						else
							validator->lastError = HOST_VALIDATION_SENDPING_FAILED;

						SE_XChannelDisconnect(&listener);
					}
					else
					{
						validator->lastError = GetLastError();
						if (validator->lastError == 0)
							validator->lastError = HOST_VALIDATION_CONNECTION_FAILED_MYSTERIOUSLY;
					}

					SE_XChannelDelete(&listener);
				}
				else
				{
					validator->lastError = GetLastError();
					if (validator->lastError == 0)
							validator->lastError = HOST_VALIDATION_CONNECTION_FAILED_MYSTERIOUSLY;

				}
			}
		}
	}

	return 0;
}



