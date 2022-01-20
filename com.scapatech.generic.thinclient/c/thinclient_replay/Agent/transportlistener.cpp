#include "repagent.hpp"

int MetaFrameAgent::ScapaCreateTransportAgent(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(strlen(callingMethod) + 32);
	int id = 0;

	sprintf(methodDesc, "%s::CreateTransportAgent\0", callingMethod);

	for (id = 0; id < transportListenerAgentsCount; id++)
		if (!transportListenerAgents[id].inUse)
			break;

	if (id == transportListenerAgentsCount)
	{
		transportListenerAgents = (TransportAgent*)realloc(transportListenerAgents, sizeof(TransportAgent) * (id + 1));
		transportListenerAgentsCount++;
	}

	transportListenerAgents[id].metagent = this;
	transportListenerAgents[id].id = id;
	transportListenerAgents[id].inUse = TRUE;
	transportListenerAgents[id].registered = FALSE;
	transportListenerAgents[id].running = FALSE;
	transportListenerAgents[id].port = 0;
	transportListenerAgents[id].socket = NULL;
	transportListenerAgents[id].thread = NULL;
	transportListenerAgents[id].binaryData = FALSE;

	if ((sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_MANAGE_AGENT, "IIZ", id, 1, "")) == MESSAGE_SUCCESS)	// Create (register) the 'agent' in the TestController
	{
		transportListenerAgents[id].registered = TRUE;

		if ((sts = Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_CREATE_TRANSPORT_AGENT, "I", id)) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - TransportAgent#%d created.", id);
	}

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::ScapaTransportAgentSetProperty(char* callingMethod, Message* req)
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(strlen(callingMethod) + 64);
	int id = 0;
	char* propName = NULL;
	char* propValue = NULL;
	BOOL found = FALSE;

	sprintf(methodDesc, "%s::TransportAgentSetProperty\0", callingMethod);

	if ((sts = req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "IZZ", &id, &propName, &propValue)) == MESSAGE_SUCCESS)
	{
		if (id >= 0 && id < transportListenerAgentsCount)
		{
			char* nvp = (char*)malloc(strlen(propName) + strlen(propValue) + 2);
			sprintf(nvp, "%s=%s", propName, propValue);

			sprintf(methodDesc, "%s::TransportAgentSetProperty(TransportAgent#%d)\0", callingMethod, id);

			if ((sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_MANAGE_AGENT, "IIZ", id, 2, nvp)) == MESSAGE_SUCCESS)	// Set a configuration property in the 'agent' in the TestController
			{
				found = TRUE;
				transportListenerAgents[id].binaryData = _stricmp(propName, "content_encoding") == 0 && _stricmp(propValue, "gzip") == 0;
			}

			free(nvp);
		}
		else
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "TransportAgent ID: %d not %s", id, id >= 0 ? "found" : "valid");

		if ((sts = Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_TRANSPORT_AGENT_SET_PROPERTY, "I", found)) == MESSAGE_SUCCESS)
			if (found)
				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - %s = %s", propName, propValue);
	}

	free(propName);
	free(propValue);
	free(methodDesc);

	return sts;
}

DWORD WINAPI TransportListenerThreadProc(LPVOID lpParameter)
{
	TransportAgent* agent = (TransportAgent*)lpParameter;
	((MetaFrameAgent*)agent->metagent)->TransportListener(agent);
	return 0;
}

int MetaFrameAgent::ScapaStartTransportAgent(char* callingMethod, Message* req)
{
	// This functions creates a new server socket and launches the TransportAgent's main thread (which waits for, and then processes, a connection on that socket).

	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(strlen(callingMethod) + 64);
	DWORD tid;
	int id = -1;
	int port = 0;

	sprintf(methodDesc, "%s::StartTransportAgent\0", callingMethod);

	if (req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "II", &id, &port) == MESSAGE_SUCCESS)
	{
		sprintf(methodDesc, "%s::StartTransportAgent(TransportAgent#%d, Port:%d)\0", callingMethod, id, port);

		if (id >= 0 && id < transportListenerAgentsCount)
		{
			if ((transportListenerAgents[id].socket = socket(PF_INET, SOCK_STREAM, 0)) != INVALID_SOCKET)
			{
				BOOL success = FALSE;
				int enable = 1;

				if (setsockopt(transportListenerAgents[id].socket, SOL_SOCKET, SO_REUSEADDR, (char *)&enable, sizeof(int)) != SOCKET_ERROR) // allow address re-use - means we can re-bind to same port, without having to wait for OS to clean up socket properly.
				{
					SOCKADDR_IN sin;
					BOOL boundToPort = FALSE;

					memset(&sin, 0, sizeof(SOCKADDR_IN));
					sin.sin_port = htons((u_short)port);
					sin.sin_family = PF_INET;

					if (bind(transportListenerAgents[id].socket, (PSOCKADDR)&sin, sizeof(SOCKADDR_IN)) == SOCKET_ERROR)
					{
						if (port > 0)
						{
							logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Failed to bind preferred port (%d) - It may already be in use - Attempting to use first available free port instead.", port);

							port = 0;
							sin.sin_port = htons((u_short)port);

							boundToPort = bind(transportListenerAgents[id].socket, (PSOCKADDR)&sin, sizeof(SOCKADDR_IN)) != SOCKET_ERROR;
						}
					}
					else
						boundToPort = TRUE;

					if (boundToPort)
					{
						if (listen(transportListenerAgents[id].socket, 1) != SOCKET_ERROR)
						{
							int len = sizeof(sin);

							if (getsockname(transportListenerAgents[id].socket, (PSOCKADDR)&sin, &len) != SOCKET_ERROR)
							{
								port = ntohs(sin.sin_port);

								transportListenerAgents[id].port = port;
								transportListenerAgents[id].thread = CreateThread(NULL, 0, &TransportListenerThreadProc, &transportListenerAgents[id], 0, &tid);

								success = TRUE;
							}
							else
								logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "getsockname() function returned error code: %d", WSAGetLastError());
						}
						else
							logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "listen() function returned error code: %d", WSAGetLastError());
					}
					else
						logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "bind() function returned error code: %d", WSAGetLastError());
				}
				else
					logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Created listener socket, but failed to allow address reuse with setsockopt() function, which returned error code: %d", WSAGetLastError());

				if (!success)
				{
					port = 0;
					closesocket(transportListenerAgents[id].socket);
					transportListenerAgents[id].socket = NULL;
				}
			}
			else
				logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "socket() function returned error code: %d", WSAGetLastError());
		}
		else
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "TransportAgent ID: %d not %s", id, id >= 0 ? "found" : "valid");

		if ((sts = Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_START_TRANSPORT_LISTENER, "I", port)) == MESSAGE_SUCCESS)
			if (port)
				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - Listening for a connection on port %d", port);
	}

	free(methodDesc);

	return sts;
}

void ClockMillis(LONGLONG *d)
{
	GetSystemTimeAsFileTime((LPFILETIME)d);
	(*d) = (((*d) + 5000) / 10000);
}

void MetaFrameAgent::TransportListener(TransportAgent* agent)
{
	char methodDesc[32];

	agent->running = TRUE;

	sprintf(methodDesc, "TransportAgent#%d\0", agent->id);

	if (agent->registered || vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_MANAGE_AGENT, "IIZ", agent->id, 1, "") == MESSAGE_SUCCESS)	// Create (register) the 'agent' in the TestController
	{
		BOOL broken = FALSE;
		BOOL clientConnected = TRUE;
		int attempt = 0;
		struct timeval timeout_struct = { 1, 234000 };	// 1234 ms is the socket select timeout - the listener socket will accept an incoming connection request within a time window of 1234 ms
		LONGLONG nowTime;

		agent->registered = TRUE;
		
		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Started - Waiting for a single connection on port %d...", agent->port);

		ClockMillis(&nowTime);

		while (agent->running && !broken)	// This is the main server-socket listening loop - we remain in this loop until we either accept and process a connection, something goes wrong, or we are instructed to stop.
		{
			fd_set fd;
			int readySockets = 0;

			FD_ZERO(&fd);
			FD_SET(agent->socket, &fd);

			if ((readySockets = select(0, &fd, NULL, NULL, &timeout_struct)) == 1)
			{
				int enable = 1;
				SOCKET dataSourceSocket = accept(agent->socket, NULL, NULL);

				if (dataSourceSocket != INVALID_SOCKET)
				{
					logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Connection accepted - TransportAgent#%d is now synonymous with this connection.", agent->id);

					closesocket(agent->socket); // Once we've accepted a connection, we no longer need the server-socket
					agent->socket = NULL;
					logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Closed server socket");

					if (setsockopt(dataSourceSocket, IPPROTO_TCP, TCP_NODELAY, (char *)&enable, sizeof(int)) != SOCKET_ERROR) // enable Nagle algorithm
					{
						ConnectionLoop(methodDesc, logger, logData, agent, &broken, (HANDLE)dataSourceSocket, &clientConnected);
					}
					else
					{
						broken = TRUE;
						logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Got connection, but failed to enable nagle with setsockopt() function, which returned error code: %d", WSAGetLastError());
					}

					closesocket(dataSourceSocket);
					dataSourceSocket = NULL;
					logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Closed data-source socket");
				}
				else
				{
					broken = TRUE;
					logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "accept() function returned error code %d", WSAGetLastError());
				}
			}
			else if (readySockets == SOCKET_ERROR)
			{
				broken = TRUE;
				logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "select() function returned error code: %d", WSAGetLastError());
			}
			else if (readySockets > 1)
			{
				broken = TRUE;
				logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "select() function returned multiple ready sockets, but only 1 can be handled");
			}
			else if (readySockets == 0)
			{
				LONGLONG tmp = nowTime;
				ClockMillis(&nowTime);
				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "select() attempt %d timed-out after %d ms", ++attempt, (int)(nowTime - tmp));
			}
		}

		if (clientConnected)
			vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_MANAGE_AGENT, "IIZ", agent->id, 0, "");	// Destroy (deregister) the 'agent' in the TestController

		agent->registered = FALSE;

		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Finished!");
	}

	agent->running = FALSE;
}

void MetaFrameAgent::ConnectionLoop(char* methodDesc, Logger* logger, LoggerUser* logData, TransportAgent* agent, BOOL* broken, HANDLE dataSourceSocket, BOOL* clientConnected)
{
	const int READ_BUFSZ = 10000;
	byte readBuffer[READ_BUFSZ];			// The buffer we read into, i.e. each time we do a read operation we read up to READ_BUFSZ bytes at a time into this buffer.
	DWORD bytesRead = 0;					// The actual number of bytes read in a single read operation
	const int MAX_CHUNKSIZE = 100000;		// We flush what we have so far to the client if the size of the data from contiguous reads (without timeout) would accumulate to exceed MAX_CHUNKSIZE.  
	DWORD chunkBufSz = 0;					// Keep track of the size of our chunk buffer so we can expand it as necessary (up to MAX_CHUNKSIZE). 						
	byte* chunk = NULL;						// The buffer in which we grow our chunks of data to transport. After sending each chunk this buffer is overwritten by the next.
	DWORD chunkLen = 0;						// The actual size of each chunk 
	int packetSize = 0;						// 'Packets' are logical units of data (delimited by read timeouts). A packet will be sent as multiple chunks if it's size exceeds MAX_CHUNKSIZE.
	int i = 0;

	while (agent->running && !*broken)	// This is the data transport loop for a given connection - we remain in this loop until either the connection breaks, or we're instructed to stop
	{
		bytesRead = 0;

		switch (IO(TRUE, (HANDLE)dataSourceSocket, NULL, logger, logData, methodDesc, readBuffer, READ_BUFSZ, &bytesRead, 1000, "TransportAgentTimeout", LOG_DEBUG))	// Read some data off the socket
		{

		case IO_SUCCESS:	
			if (bytesRead > 0)
			{
				if (packetSize == 0 && bytesRead > 1) // First 2 bytes of a new packet - Lets check if the Agent's content_encoding setting matches the actual data.
				{
					BOOL agentContentEncodingChanged = FALSE;

					// First 2 bytes are signature bytes within gunzip compressed byte arrays. Its not guaranteed, but we can be fairly certain its not plain text.
					if ((int)(byte)readBuffer[0] == 31 && (int)(byte)readBuffer[1] == 139)
						agentContentEncodingChanged = !agent->binaryData;
					else
						agentContentEncodingChanged = agent->binaryData;

					if (agentContentEncodingChanged)
					{
						agent->binaryData = !agent->binaryData;

						if (*clientConnected = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_MANAGE_AGENT, "IIZ", agent->id, 2, agent->binaryData?"content_encoding=gzip": "content_encoding=identity") != MESSAGE_SUCCESS)	// Set a configuration property in the 'agent' in the TestController
							*broken = TRUE;
						else
							logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "TransportAgent's content_encoding was '%s' but received data %s to be gzipped. TransportAgent's content_encoding changed to '%s'", agent->binaryData ? "identity" : "gzip", agent->binaryData ? "appears" : "does not appear", agent->binaryData ? "gzip" : "identity");
					}
				}

				if (!*broken)
				{
					logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Received %d bytes (%s).", bytesRead, agent->binaryData?"binary":"text");

					packetSize += bytesRead;

					if ((chunkLen + bytesRead) > MAX_CHUNKSIZE)
					{
						if (*clientConnected = SendDataToClient(methodDesc, agent, chunkLen, chunk, -1, agent->binaryData))
							chunkLen = 0;
						else
							*broken = TRUE;
					}

					if (!*broken)
					{
						if (chunkLen + bytesRead > chunkBufSz)
						{
							chunkBufSz = chunkLen + bytesRead;
							chunk = (unsigned char*)realloc(chunk, chunkBufSz + 1);

							logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Expanded transport buffer to %d bytes.", chunkBufSz);
						}

						memcpy(chunk + chunkLen, readBuffer, bytesRead);
						chunkLen += bytesRead;
					}
				}
			}
			break;

		case IO_TIMEOUT:	// A read timeout is interpreted as a meaningful break in the data, i.e. the end of a logical data 'packet'.

			if (chunkLen > 0)
			{
				if (*clientConnected = SendDataToClient(methodDesc, agent, chunkLen, chunk, packetSize, agent->binaryData))
				{
					chunkLen = 0;
					packetSize = 0;
				}
				else
					*broken = TRUE;
			}
			break;

		default:
			*broken = TRUE;
			break;
		}
	}

	if (*broken)
		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Terminating due to unexpected failure/termination of %s connection", *clientConnected?"data-source":"transport");

	free(chunk);
}

BOOL MetaFrameAgent::SendDataToClient(char* methodDesc, TransportAgent* agent, int dataSize, byte* data, int packetSize, int binary)
{
	BOOL success = FALSE;

	if (vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_TRANSPORT, "IBII", agent->id, dataSize, data, packetSize >= 0, binary) == MESSAGE_SUCCESS)
	{
		if (logData->logLevel >= LOG_INFO)
		{
			char completePacketDesc[48];
			memset(completePacketDesc, 0, 1);
			if (packetSize >= 0)
				sprintf(completePacketDesc, " - Data packet (%d bytes) complete", packetSize);

			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Sent %d bytes (%s) to TestController%s.", dataSize, binary ? "binary" : "text", completePacketDesc);
		}

		success = TRUE;
	}

	return success;
}

int MetaFrameAgent::ScapaStopTransportAgent(char* callingMethod, Message* req)
{
	// This function tries to cleanly stop the TransportAgent's main thread (force-terminating it if necessary) and
	// then issues a request to the TestController to destroy it's corresponding 'agent'.

	int sts = MESSAGE_ERROR;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 64));
	int id = -1;

	sprintf(methodDesc, "%s::StopTransportAgent\0", callingMethod);

	if (req->UnpackMessage(NULL, logger, logData, methodDesc, req->GetType(), "I", &id) == MESSAGE_SUCCESS)
	{
		sprintf(methodDesc, "%s::StopTransportAgent(TransportAgent#%d)\0", callingMethod, id);

		if (id >= 0 && id < transportListenerAgentsCount)
		{
			char threadDesc[48];
			sprintf(threadDesc, "TransportAgent#%d thread\0", id);

			transportListenerAgents[id].running = FALSE;

			if (transportListenerAgents[id].thread)
			{
				char* timeoutDesc = NULL;
				DWORD res;
				
				Logger::logTimeout(STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, &timeoutDesc);
				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Await %s completion - %s", threadDesc, timeoutDesc);

				res = WaitForSingleObject(transportListenerAgents[id].thread, STD_SMALL_TIMEOUT);

				if (res == WAIT_TIMEOUT)
				{
					logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Force-terminate %s", threadDesc);
					TerminateThread(transportListenerAgents[id].thread, THREAD_TERMINATE);
				}
				else if (res == WAIT_OBJECT_0)
					logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "%s self-terminated cleanly", threadDesc);
				else
					logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "%s in unknown state", threadDesc);

				if (transportListenerAgents[id].thread)
				{
					CloseHandle(transportListenerAgents[id].thread);
					transportListenerAgents[id].thread = NULL;
				}

				free(timeoutDesc);
			}
			else
				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "%s is already stopped", threadDesc);

			if (transportListenerAgents[id].socket)
			{
				closesocket(transportListenerAgents[id].socket);
				transportListenerAgents[id].socket = NULL;

				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Closed server socket");
			}

			if (transportListenerAgents[id].registered)
			{
				vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_MANAGE_AGENT, "IIZ", id, 0, "");	// Destroy (deregister) the 'agent' in the TestController
				transportListenerAgents[id].registered = FALSE;
			}
			
			transportListenerAgents[id].inUse = FALSE;
		}
		else
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "TransportAgent ID: %d not %s", id, id>=0?"found":"valid");

		if ((sts = Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_STOP_TRANSPORT_LISTENER, "")) == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Succeeded - TransportAgent stopped (and destroyed)");
	}

	free(methodDesc);

	return sts;
}
