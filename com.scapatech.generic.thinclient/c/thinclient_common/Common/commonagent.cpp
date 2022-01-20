#include <windows.h>
#include <stdio.h>
#include <tchar.h>
#include "commonagent.hpp"
#include "ICAChannel.h"

// Connection-Finder thread procedure
static DWORD WINAPI VCTestThreadProc(LPVOID lpParameter);

// timeval struct for Scapa TCP virtual channel
static struct timeval sockTimeoutSessionStruct;

// Citrix api function pointers
static char aWFVirtualChannelOpen[] = "WFVirtualChannelOpen";
static char aWFVirtualChannelRead[] = "WFVirtualChannelRead";
static char aWFVirtualChannelWrite[] = "WFVirtualChannelWrite";
static char aWFVirtualChannelClose[] = "WFVirtualChannelClose";
#ifdef UNICODE
typedef PWFQUERYSESSIONINFORMATIONW PWFQUERYSESSIONINFORMATION;
static char aWFQuerySessionInformation[] = "WFQuerySessionInformationW";
#else
typedef PWFQUERYSESSIONINFORMATIONA PWFQUERYSESSIONINFORMATION;
static char aWFQuerySessionInformation[] = "WFQuerySessionInformationA";
#endif
static char aWFFreeMemory[] = "WFFreeMemory";

PWFVIRTUALCHANNELOPEN pWFVirtualChannelOpen = NULL;  
PWFVIRTUALCHANNELREAD pWFVirtualChannelRead = NULL;    
PWFVIRTUALCHANNELWRITE pWFVirtualChannelWrite = NULL;    
PWFVIRTUALCHANNELCLOSE pWFVirtualChannelClose = NULL;    
PWFQUERYSESSIONINFORMATION pWFQuerySessionInformation = NULL;
PWFFREEMEMORY pWFFreeMemory = NULL;    


// Terminal Services api function pointers
/*
static char aWTSVirtualChannelOpen[] = "WTSVirtualChannelOpen";
static char aWTSVirtualChannelRead[] = "WTSVirtualChannelRead";
static char aWTSVirtualChannelWrite[] = "WTSVirtualChannelWrite";
static char aWTSVirtualChannelQuery[] = "WTSVirtualChannelQuery";
static char aWTSVirtualChannelClose[] = "WTSVirtualChannelClose";
*/
#ifdef UNICODE
typedef PWTSQUERYSESSIONINFORMATIONW PWTSQUERYSESSIONINFORMATION;
char aWTSQuerySessionInformation[] = "WTSQuerySessionInformationW";
#else
//typedef PWTSQUERYSESSIONINFORMATIONA PWTSQUERYSESSIONINFORMATION;
//char aWTSQuerySessionInformation[] = "WTSQuerySessionInformationA";
#endif
//static char aWTSFreeMemory[] = "WTSFreeMemory";

/*
PWTSVIRTUALCHANNELOPEN pWTSVirtualChannelOpen = NULL;  
PWTSVIRTUALCHANNELREAD pWTSVirtualChannelRead = NULL;    
PWTSVIRTUALCHANNELWRITE pWTSVirtualChannelWrite = NULL;
PWTSVIRTUALCHANNELQUERY pWTSVirtualChannelQuery = NULL;
PWTSVIRTUALCHANNELCLOSE pWTSVirtualChannelClose = NULL;
*/
//PWTSQUERYSESSIONINFORMATION pWTSQuerySessionInformation = NULL;
//PWTSFREEMEMORY pWTSFreeMemory = NULL;    

CommonAgent::CommonAgent(void)
{
	WSADATA sock_data;
	WSAStartup(MAKEWORD(1, 1), &sock_data);

	InitializeCriticalSection(&wcs);
	InitializeCriticalSection(&rcs);

	rqReadBuffer.last = 0;
	rqReadBuffer.next = 0;
	rsReadBuffer.last = 0;
	rsReadBuffer.next = 0;

	sessionIdleTimeout	= SESSION_IDLE_TIMEOUT_DEFAULT;

	testTimeout	= TEST_TIMEOUT_DEFAULT;
	testTimeoutRemains = testTimeout;
	
	reconnectable = FALSE;

	channelTimeout = CHANNEL_TIMEOUT_DEFAULT;

	establishedConnectionType = -1;

	stcpListenerSocket = 0;

	hControlICAChannel = NULL;

	hControlRDPChannel = NULL;

	rdpChannel = new MessageChannel;
	rdpChannel->handle = NULL;
	rdpChannel->readCS = &rcs;
	rdpChannel->writeCS = &wcs;
	rdpChannel->remoteName = CLIENT_DESC;

	tcpChannel = new MessageChannel;
	tcpChannel->handle = NULL;
	tcpChannel->readCS = &rcs;
	tcpChannel->writeCS = &wcs;
	tcpChannel->remoteName = CLIENT_DESC;
}

CommonAgent::~CommonAgent(void)
{
	WSACleanup();

	DeleteCriticalSection(&wcs);
	DeleteCriticalSection(&rcs);

	delete rdpChannel;
	delete tcpChannel;
}


int CommonAgent::Initialise(char* callingMethod, Logger *log, LoggerUser *data, int timeOut, int tcpPort, char* protocol)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	sprintf(methodDesc, "%s::VirtualChannel::Initialise\0", callingMethod);

	logger = log;
	logData = data;

	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Session-Timeout:[%d], TCP-Port:[%d], Enforced-Protocol:[%s]", timeOut, tcpPort, protocol?protocol:"none"); 

	tcpConnectionPort = tcpPort;

	establishedConnectionType = -1;

	sockTimeoutSessionStruct.tv_sec = sessionIdleTimeout;
	sockTimeoutSessionStruct.tv_usec = 0;

	if (timeOut <= 1)
		sessionIdleTimeout = INFINITE;
	else
	{
		sockTimeoutSessionStruct.tv_sec = timeOut;
		sessionIdleTimeout = timeOut;
	}

	WTSAPILoaded = FALSE;
	WFAPILoaded = FALSE;
	STCPLoaded = FALSE;

	if (protocol == NULL || _strnicmp(protocol, CONNECTION_TYPE_RDP_STR, 3) == 0)
		LoadWTSAPI(methodDesc);

	if (protocol == NULL || _strnicmp(protocol, CONNECTION_TYPE_ICA_STR, 3) == 0)
		LoadWFAPI(methodDesc);

	if (protocol == NULL || _strnicmp(protocol, CONNECTION_TYPE_TCP_STR, 3) == 0)
		LoadSTCP(methodDesc);

	free(methodDesc);

	return WTSAPILoaded == FALSE && WFAPILoaded == FALSE && STCPLoaded == FALSE ? MESSAGE_ERROR : MESSAGE_SUCCESS;
}

int CommonAgent::ConnectClient(char* callingMethod, char **protType, int connectCount)
{    
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	int sts = MESSAGE_ERROR;
	HANDLE vcTestThreads[VC_TYPES];
	VCTest vcTestObjects[VC_TYPES];
	DWORD tid = 0;
	DWORD threadExitCode;
	int i = 0;
	int runningThreads = 0;
	char* tmp = NULL;

	if (connectCount==0)
		sprintf(methodDesc, "%s::VirtualChannel::Connect\0", callingMethod);
	else
		sprintf(methodDesc, "%s::VirtualChannel::Reconnect#%d\0", callingMethod, connectCount);
	
	logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Check for Scapa virtual channel - Started"); 

	establishedConnectionType = -1;

	// Start the 3 connection-tester objects (and threads).
	// We always create the 3 objects, but we may not create and run all 3 threads, depending on whether we managed to initialise the required libraries
	// as well as whether the connection-tester is required, i.e. subject to any 'enforcedProtocol' restraint specified by the user. 
	for (i=0; i<VC_TYPES; i++)
	{
		vcTestObjects[i].agent = this;
		vcTestObjects[i].type = i == 0 ? CONNECTION_TYPE_RDP : (i == 1 ? CONNECTION_TYPE_ICA : CONNECTION_TYPE_TCP);
		vcTestObjects[i].methodDesc = methodDesc;
		vcTestObjects[i].running = i == 0 ? WTSAPILoaded : (i == 1 ? WFAPILoaded : STCPLoaded);
		vcTestObjects[i].connectCount = connectCount;

		if (vcTestObjects[i].running)
		{
			vcTestThreads[i] = CreateThread(NULL, 0, &VCTestThreadProc, &vcTestObjects[i], 0, &tid);
			runningThreads++;
		}
		else
			vcTestThreads[i] = NULL;
	}

	if (runningThreads > 0)
	{
		while (runningThreads > 0)
		{
			Sleep(234);

			for (i = 0; i < VC_TYPES; i++)
			{
				char *protDesc = ConnectionTypeToString(vcTestObjects[i].type);

				if (vcTestObjects[i].running)
				{
					if (GetExitCodeThread(vcTestThreads[i], &threadExitCode))
					{
						switch (threadExitCode)
						{
						case STILL_ACTIVE:
							logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "%s-Connection-Finder still running", protDesc);
							break;
						case TRUE:
							logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "CheckFor%s - Completed - Discovered active Scapa %s virtual channels.", protDesc, protDesc);
							vcTestObjects[i].running = FALSE;
							if (establishedConnectionType == -1)
								establishedConnectionType = vcTestObjects[i].type;
							runningThreads--;
							break;
						case FALSE:
							logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "CheckFor%s - Completed - No active Scapa %s virtual channels discovered.", protDesc, protDesc);
							vcTestObjects[i].running = FALSE;
							runningThreads--;
							break;
						}
					}
					else
					{
						logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "CheckFor%s - Failed unexpectedly. System.GetExitCodeThread() failed.", protDesc);
						vcTestObjects[i].running = FALSE;
						runningThreads--;
					}
				}
			}
		}
	}
	else
		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Failed unexpectedly. No valid connection discovery threads were created.");

	for (i=0; i<VC_TYPES; i++)
		if (vcTestThreads[i])
			CloseHandle(vcTestThreads[i]);

	tmp = ConnectionTypeToString(establishedConnectionType);

	*protType = (char*)realloc(*protType, sizeof(char) * (strlen(tmp) + 1));
	sprintf(*protType, "%s\0", tmp);

	switch (establishedConnectionType)
	{
		case CONNECTION_TYPE_ICA:
		case CONNECTION_TYPE_RDP:
		case CONNECTION_TYPE_TCP:
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Check for Scapa virtual channel succeeded - Connected Scapa %s virtual-channel", *protType);
			sts = MESSAGE_SUCCESS;
			break;
		
		default:
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Check for Scapa virtual channel failed - No Scapa virtual channels found (RDP, ICA, or TCP)");
	}

	free(methodDesc);

	return sts;
}

DWORD WINAPI VCTestThreadProc(LPVOID lpParameter)
{
	char *methodDesc = NULL;
	VCTest test = *(VCTest*)lpParameter;
	BOOL foundScapaVCs = FALSE;

	methodDesc = (char*)malloc(sizeof(char) * (strlen(test.methodDesc) + 16));
	sprintf(methodDesc, "%s::CheckFor%s\0", test.methodDesc, test.agent->ConnectionTypeToString(test.type));

	switch (test.type)
	{
		case CONNECTION_TYPE_RDP:
			foundScapaVCs = test.agent->CheckForRDP(methodDesc);
			break;
		case CONNECTION_TYPE_ICA:
			foundScapaVCs = test.agent->CheckForICA(methodDesc);
			break;
		case CONNECTION_TYPE_TCP:
			foundScapaVCs = test.agent->CheckForTCP(methodDesc);
			break;
	}

	if (foundScapaVCs)
		foundScapaVCs = test.agent->SendBeginResponse(methodDesc, test.type, test.connectCount, LOG_INFO);

	if (!foundScapaVCs)
	{
		switch (test.type)
		{
			case CONNECTION_TYPE_RDP:
				test.agent->CleanupRDP(methodDesc);
				break;
			case CONNECTION_TYPE_ICA:
				test.agent->CleanupICA(methodDesc);
				break;
			case CONNECTION_TYPE_TCP:
				test.agent->CleanupTCP(methodDesc);
				break;
		}
	}

	free(methodDesc);

	return foundScapaVCs;
}

BOOL CommonAgent::CheckForRDP(char *methodDesc)
{
	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Checking for RDP virtual-channel connection from Scapa Client"); 

	//if (hControlRDPChannel = (*pWTSVirtualChannelOpen)(WTS_CURRENT_SERVER_HANDLE, WTS_CURRENT_SESSION, VC_NAME))
	//if (hControlRDPChannel = WTSVirtualChannelOpenEx(WTS_CURRENT_SESSION, VC_NAME, 0))	// Won't work on XP
	if (hControlRDPChannel = WTSVirtualChannelOpen(WTS_CURRENT_SERVER_HANDLE, WTS_CURRENT_SESSION, VC_NAME))
	{
		PVOID vcFileHandlePtr = NULL;
		DWORD len = 0;

		logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Successfully opened Scapa RDP virtual-channel %s", VC_NAME);
		
		if (WTSVirtualChannelQuery(hControlRDPChannel, WTSVirtualFileHandle, &vcFileHandlePtr, &len)) 
		//if (WTSVirtualChannelQuery(hControlRDPChannel, WTSVirtualFileHandle, &rdpChannel->handle, &len))
		{
			memcpy(&rdpChannel->handle, vcFileHandlePtr, sizeof(rdpChannel->handle));

			logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Successfully retrieved file handle for Scapa RDP virtual-channel %s", VC_NAME);

			return TRUE;
		}
		else
			logger->Log(NULL, LOG_VERBOSE, GetLastError(), methodDesc, logData, "Failed to retrieve file handle for Scapa RDP virtual-channel %s", VC_NAME);

		WTSFreeMemory(vcFileHandlePtr);
	}
	else
		logger->Log(NULL, LOG_VERBOSE, GetLastError(), methodDesc, logData, "Failed to open Scapa RDP virtual-channel %s", VC_NAME);

	return FALSE;
}

BOOL CommonAgent::CheckForICA(char *methodDesc)
{
	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Checking for ICA virtual-channel connection from Scapa Client");

	if (hControlICAChannel = (*pWFVirtualChannelOpen)(WF_CURRENT_SERVER, WF_CURRENT_SESSION, ICA_CHANNEL_NAME))
		return TRUE;
	else
		logger->Log(NULL, LOG_VERBOSE, GetLastError(), methodDesc, logData, "Failed to open Scapa ICA virtual-channel %s", ICA_CHANNEL_NAME);

	return FALSE;
}

BOOL CommonAgent::CheckForTCP(char *methodDesc)
{
	int ready = 0;
	int attempt = 0;
	struct timeval timeout_struct = {1, 234000};	// 1234 ms is the socket select timeout - the listener socket will accept an incoming connection request within a time window of 1234 ms
	BOOL found = FALSE;
	
	LONGLONG startTime, finishTime, nowTime;

	ClockMillis(&nowTime);
		
	startTime = nowTime;
	finishTime = startTime + clientConnectTimeout;	// The overall timeout to accept an incoming connection request. It is only broken down into smaller 'socket select' timeouts so it can be interrupted cleanly

	while (ready == 0)
	{
		ready = -1;

		if (establishedConnectionType != -1)
		{
			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Abandoning while waiting for socket connection. %s connection has been established.", ConnectionTypeToString(establishedConnectionType));
		}
		else if (nowTime >= finishTime)
		{
			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Timed-out after %d ms.", (int)(nowTime-startTime));
		}
		else
		{
			fd_set fd;

			FD_ZERO(&fd);
			FD_SET(stcpListenerSocket, &fd);

			if ((ready = select(0, &fd, NULL, NULL, &timeout_struct)) == 1)
			{
				int enable = 1;
				
				//worker = accept(stcpListenerSocket, NULL, NULL);
				tcpChannel->handle = (void*)accept(stcpListenerSocket, NULL, NULL);

				if (setsockopt((SOCKET)tcpChannel->handle, IPPROTO_TCP, TCP_NODELAY, (char *)&enable, sizeof(int)) != SOCKET_ERROR) // enable Nagle algorithm
				{
					logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Connection established."); 

					found = TRUE;
				}
				else
					logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Got connection, but failed to enable nagle with setsockopt() function, which returned error code: %d", WSAGetLastError());
			}
			else if (ready == SOCKET_ERROR)
			{
				logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "select() function returned error code: %d", WSAGetLastError());
			}
			else if (ready == 0)
			{
				LONGLONG tmp = nowTime;

				ClockMillis(&nowTime);

				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "select() attempt %d timed-out after %d ms", ++attempt, (int)(nowTime - tmp));
			}
		}
	}

	return found;
}

BOOL CommonAgent::SendBeginResponse(char *callingMethod, int connType, int connCount, int onFail)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	BOOL sts = FALSE;

	sprintf(methodDesc, "%s::ExchangeBeginMessages\0", callingMethod);

	if (establishedConnectionType == -1)
	{
		if (IsSessionConnected(methodDesc, connType, onFail))
		{
			unsigned long len = 256;
			char *userName = (char *)malloc(sizeof(char) * 256);
			LPHOSTENT hostent;
			struct in_addr addr;
			char * hostBuffer;
			char* logFilePath = logger->GetLogFilePath();

			GetUserName(userName, &len);

			hostBuffer = (char*)malloc(sizeof(char) * (strlen(logger->GetHostName()) + strlen(userName) + 8));

			sprintf(hostBuffer, "%s:%s\0", userName, logger->GetHostName());

			free(userName);

			if ((hostent = gethostbyname(logger->GetHostName())) != NULL)
			{
				if (hostent->h_addrtype == AF_INET) 
				{
					int i=0;
					BOOL ipFound = FALSE;

					while (hostent->h_addr_list[i] != 0) 
					{
						addr.s_addr = *(u_long *) hostent->h_addr_list[i];

						hostBuffer = (char*)realloc(hostBuffer, sizeof(char) * (strlen(hostBuffer) + strlen(inet_ntoa(addr)) + 4));

						logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "localhost IP %d = %s", i, inet_ntoa(addr));

						if (i == 0)
							sprintf(hostBuffer + (sizeof(char) * strlen(hostBuffer)), " (%s\0", inet_ntoa(addr));
						else
							sprintf(hostBuffer + (sizeof(char) * strlen(hostBuffer)), ", %s\0", inet_ntoa(addr));

						ipFound = TRUE;
						
						i++;
					}

					if (ipFound == TRUE)
					{
						char bracket[] = ")";

						hostBuffer = (char*)realloc(hostBuffer, sizeof(char) * (strlen(hostBuffer) + 2));
						sprintf(hostBuffer + (sizeof(char) * strlen(hostBuffer)), "%s\0", bracket);
					}
				}
				else
				{
					char msg[] = "(Non-IPv4 Address)";

					hostBuffer = (char*)realloc(hostBuffer, sizeof(char) * (strlen(hostBuffer) + strlen(msg) + 2));
					sprintf(hostBuffer + (sizeof(char) * strlen(hostBuffer)), "%s\0", msg);
				}
			}

			// Add the log file path onto the end of the message
			hostBuffer = (char*)realloc(hostBuffer, sizeof(char) * (strlen(hostBuffer) + (logFilePath?strlen(logFilePath):0) + 4));
			sprintf(hostBuffer + (sizeof(char) * strlen(hostBuffer)), ":::%s\0", logFilePath?logFilePath:"");

			if (establishedConnectionType == -1)
			{
				logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Sending METAFRAME_AGENT_RQ_BEGIN Message to client (Message: \"%s\")...", hostBuffer);

				if (SendToClient(methodDesc, connType, onFail, METAFRAME_AGENT_RQ_BEGIN, "SZI", CMD_SUCCESS, hostBuffer, connCount) == MESSAGE_SUCCESS)
				{
					Message ack;

					if(RecvMsgFromClient(methodDesc, connType, clientConnectTimeout, CLIENT_CONNECT_TIMEOUT_DESC, onFail, &ack) == MESSAGE_SUCCESS)
					{
						if (ack.GetType() == METAFRAME_CLIENT_RS_BEGIN)
						{
							if (ack.UnpackMessage(NULL, logger, logData, methodDesc, ack.GetType(), "IISII", &sessionIdleTimeout, &channelTimeout, &reconnectable, &testTimeout, &testTimeoutRemains) == MESSAGE_SUCCESS)
							{
								sts = TRUE;
							}
						}
						else
						{
							char msgTypeName[64];

							Message::GetMessageTypeName(ack.GetType(), msgTypeName);

							logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Unexpected message type [%s] received in response to METAFRAME_AGENT_RQ_BEGIN (expected METAFRAME_CLIENT_RS_BEGIN)", msgTypeName);
						}
					}
				}
			}
			else
				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Abandoning before sending METAFRAME_AGENT_RQ_BEGIN message. %s connection has been established.", ConnectionTypeToString(establishedConnectionType));

			free(hostBuffer);
		}
	}
	else
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Abandoning before creating METAFRAME_AGENT_RQ_BEGIN message. %s connection has been established.", ConnectionTypeToString(establishedConnectionType));

	free(methodDesc);

	return sts;
}

SOCKET CommonAgent::GetSocket()
{
	return (SOCKET)tcpChannel->handle;
}

int CommonAgent::GetConnectionType()
{
	return establishedConnectionType;
}

int CommonAgent::RecvMsgFromClient(char* callingMethod, int connType, int timeout, char* timeoutDesc, int onFail, Message *message)
{
	int sts = MESSAGE_ERROR;

	if (connType == CONNECTION_TYPE_TCP)
	{
		sts = Message::ReadMessage(tcpChannel, NULL, logger, logData, callingMethod, timeout, timeoutDesc, onFail, message);
	}
	else if (connType == CONNECTION_TYPE_RDP)
	{
		sts = Message::ReadMessage(rdpChannel, NULL, logger, logData, callingMethod, timeout, timeoutDesc, onFail, message);
	}
	else
	{
		SZMsgInfo szMsgInfo;
		int read = 0;
		char *methodDesc = NULL;
		char *subMethodDesc = NULL;
		char msgTypeName[64];
		int msglen = 0;

		msglen = strlen(callingMethod) + strlen(CLIENT_DESC) + 64;

		methodDesc = (char*)malloc(sizeof(char) * msglen);
		sprintf(methodDesc, "%s - RecvMessageFrom_%s(Timeout:%d)\0", callingMethod, CLIENT_DESC, timeout);

		subMethodDesc = (char*)realloc(subMethodDesc, sizeof(char) * msglen);
		sprintf(subMethodDesc, "%s - RecvMsgHeadFrom_%s(Timeout:%d ms)\0", callingMethod, CLIENT_DESC, timeout);

		logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Waiting to receive next message from %s...", CLIENT_DESC);

		EnterCriticalSection(&rcs);
		
		// Read the message header
		if(ICAReadFromClient(subMethodDesc, connType, CONTROL_CHANNEL_REQUEST, (BYTE *)&szMsgInfo, sizeof(SZMsgInfo), timeout, timeoutDesc, onFail) == MESSAGE_SUCCESS)
		{
			Message::GetMessageTypeName(szMsgInfo.type, msgTypeName);

			if(message->SetType(szMsgInfo.type) == MESSAGE_SUCCESS)
			{
				if (message->SetCheckSum(szMsgInfo.checksum) == MESSAGE_SUCCESS)
				{
					logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Received message header - Type:[%s], BodyLen:[%d], CheckSum:[%d]", msgTypeName, szMsgInfo.length, szMsgInfo.checksum);

					sts = MESSAGE_SUCCESS;

					if (szMsgInfo.length)
					{
						// Read the message body
						int packetCount = 0;
						BOOL multiPack = szMsgInfo.length > MAX_PACKET_SIZE;

						subMethodDesc = (char*)realloc(subMethodDesc, sizeof(char) * (msglen + strlen(msgTypeName)));

						if (!multiPack)
							sprintf(subMethodDesc, "%s - RecvMsgBodyFrom_%s(%s, Timeout:%d ms)\0", callingMethod, CLIENT_DESC, msgTypeName, timeout);

						while(read < szMsgInfo.length && sts == MESSAGE_SUCCESS)
						{
							int packsize = szMsgInfo.length - read;
							BYTE packet[MAX_PACKET_SIZE];
							
							if(packsize > MAX_PACKET_SIZE)
								packsize = MAX_PACKET_SIZE;

							if (multiPack)
								sprintf(subMethodDesc, "%s - RecvMsgBodyFrom_%s(%s__##%d, Timeout:%d ms)\0", callingMethod, CLIENT_DESC, msgTypeName, ++packetCount, timeout);

							if((sts = ICAReadFromClient(subMethodDesc, connType, CONTROL_CHANNEL_REQUEST, (unsigned char *)packet, packsize, timeout, timeoutDesc, onFail)) == MESSAGE_SUCCESS)
							{
								read += packsize;

								if(message->AddPacket(packet, packsize) != MESSAGE_SUCCESS)
								{
									logger->Log(NULL, onFail, 0, methodDesc, logData, "Failed. Message.AddPacket() failed.");
									sts = MESSAGE_ERROR;
								}
							}
							else
								logger->Log(NULL, onFail, 0, methodDesc, logData, "Failed. CommonAgent.ReadFromClient() failed.");
						}
					}
					else
						logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Message body is empty");
				}
				else
					logger->Log(NULL, onFail, GetLastError(), methodDesc, logData, "Failed. Message.SetCheckSum(%d) failed.", szMsgInfo.checksum);
			}
			else
				logger->Log(NULL, onFail, 0, methodDesc, logData, "Failed. Message.SetType(%d) failed.", szMsgInfo.type);
		}

		LeaveCriticalSection(&rcs);

		if (sts == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, logData->logLevel>LOG_INFO?methodDesc:callingMethod, logData, "Received %s message from %s.", msgTypeName, CLIENT_DESC);

		free(methodDesc);
		free(subMethodDesc);
	}

	if (sts == MESSAGE_ERROR)
		CloseVirtualChannels(callingMethod, &logData->protocol);

	return sts;
}

int CommonAgent::ICAReadFromClient(char* callingMethod, int connType, short channel, BYTE data[], int length, int timeout, char* timeoutDesc, int onFail)
{
	int sts = MESSAGE_ERROR;
	ReadBuffer *buf = NULL;

	if ((buf = channel == CONTROL_CHANNEL_REQUEST ? &rqReadBuffer : (channel == CONTROL_CHANNEL_RESPONSE ? &rsReadBuffer : NULL)))
	{
		long required = length;
		long available = 0;

		sts = MESSAGE_SUCCESS;

		logger->Log(NULL, LOG_VERBOSE, 0, callingMethod, logData, "Receive started. Receive:[%d bytes], Timeout:[%d ms (%s)]", length, timeout, timeoutDesc);

		while (required > 0 && sts == MESSAGE_SUCCESS)
		{
			available = buf->last - buf->next;

			if (available)
				logger->Log(NULL, LOG_DEBUG, 0, callingMethod, logData, "Received:[%d bytes]", available);

			if(available < required) 
			{
				memcpy(data + (length - required), buf->next, available); 
				required -= available;

				sts = ICAChannelRead(callingMethod, connType, channel, buf, timeout, timeoutDesc, onFail);
			}
			else
			{
				memcpy(data + (length - required), buf->next, required);
				buf->next += required;
				required = 0;
			}
		}

		if (sts == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_DEBUG, 0, callingMethod, logData, "Receive completed. Received:[%d bytes]", length);
	}

	return sts;
}

int CommonAgent::ICAChannelRead(char* callingMethod, int connType, short channel, ReadBuffer *buf, int timeout, char* timeoutDesc, int onFail)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int sts = MESSAGE_SUCCESS;
	unsigned long read = 0;
	char channelDesc[16];
	LONGLONG startTime, finishTime, nowTime;

	sprintf(methodDesc, "%s - ChannelRead()\0", callingMethod);

	sprintf(channelDesc, "%s\0", channel == CONTROL_CHANNEL_REQUEST ? "Request" : (channel == CONTROL_CHANNEL_RESPONSE ? "Response" : "Unknown"));

	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Receive started. Timeout:[%d ms (%s)]", timeout, timeoutDesc);

	ClockMillis(&nowTime);
		
	startTime = nowTime;
	finishTime = nowTime + timeout;

	if(connType == CONNECTION_TYPE_ICA)
	{
		while (read == 0 && sts == MESSAGE_SUCCESS && buf && (sts=IsSessionConnected(methodDesc, connType, LOG_ERROR)?MESSAGE_SUCCESS:MESSAGE_ERROR)==MESSAGE_SUCCESS)
		{
			int retryTimeout = 1000;
			int lastError = 0;
			
			SetLastError(lastError);

			if(connType == CONNECTION_TYPE_ICA)
				sts = (*pWFVirtualChannelRead)(hControlICAChannel, retryTimeout, (char *)buf->data, CITRIX_MAX_PACKET_SIZE, &read) ? MESSAGE_SUCCESS : MESSAGE_ERROR;
			else
			{
				//sts = (*pWTSVirtualChannelRead)(hControlRDPChannel, retryTimeout, (char *)buf->data, CITRIX_MAX_PACKET_SIZE, &read) ? MESSAGE_SUCCESS : MESSAGE_ERROR;
				sts = WTSVirtualChannelRead(hControlRDPChannel, retryTimeout, (char *)buf->data, CITRIX_MAX_PACKET_SIZE, &read) ? MESSAGE_SUCCESS : MESSAGE_ERROR;
			}

			if (sts == MESSAGE_ERROR)
			{
				lastError = GetLastError();
				
				ClockMillis(&nowTime);

				logger->Log(NULL, LOG_DEBUG, lastError, methodDesc, logData, "WTSVirtualChannelRead failed with error code: %d after %d ms", lastError, (int)(nowTime-startTime));

				if ((sts = (lastError == WAIT_TIMEOUT || lastError == ERROR_IO_INCOMPLETE || lastError == ERROR_IO_PENDING) ? MESSAGE_SUCCESS : MESSAGE_ERROR) == MESSAGE_SUCCESS)
				{
					if ((sts = (nowTime < finishTime) ? MESSAGE_SUCCESS : MESSAGE_TIMEOUT) == MESSAGE_SUCCESS)
						logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Receive incomplete after %d ms (received %d bytes). Retrying...", (int)(nowTime - startTime), read);
					else
						logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Receive timed-out after %d ms. Timeout:[%d ms (%s)]", (int)(nowTime - startTime), timeout, timeoutDesc);
				}
				else
					logger->Log(NULL, onFail, lastError, methodDesc, logData, "Receive failed after %d ms. %sVirtualChannelRead() function failed.", (int)(nowTime - startTime), ConnectionTypeToString(connType));
			}
		}
	}
	else
	{
		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Unsupported connection type:[%d]", connType);
		sts = MESSAGE_ERROR;
	}

	if (sts == MESSAGE_SUCCESS)
	{
		if (read > 0)
		{
			buf->last = buf->data + read;
			buf->next = buf->data;	
		}

		ClockMillis(&nowTime);

		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Receive completed successfully after %d ms (received %d bytes).", (int)(nowTime - startTime), read);
	}

	free(methodDesc);

	return sts;
}

int CommonAgent::SendToClient(char *callingMethod, int connType, int onFail, int type, char* fmt,...)
{
	Message msg;
	int sts = MESSAGE_ERROR;

	va_list list;
	va_start(list, fmt);

	if((sts = msg.PackMessage(NULL, logger, logData, callingMethod, type, fmt, list)) == MESSAGE_SUCCESS)
		sts = SendMsgToClient(callingMethod, connType, onFail, &msg);

	va_end(list);

	msg.FreeData();

	return sts;
}

int CommonAgent::SendMsgToClient(char* callingMethod, int connType, int onFail, Message *message)
{
	int sts = MESSAGE_ERROR;

	if (connType == CONNECTION_TYPE_TCP)
	{
		sts = Message::WriteMessage(tcpChannel, NULL, logger, logData, callingMethod, channelTimeout, CHANNEL_TIMEOUT_DESC, onFail, message);
	}
	else if (connType == CONNECTION_TYPE_RDP)
	{
		sts = Message::WriteMessage(rdpChannel, NULL, logger, logData, callingMethod, channelTimeout, CHANNEL_TIMEOUT_DESC, onFail, message);
	}
	else
	{
		char *methodDesc = NULL;
		char *subMethodDesc = NULL; 
		char msgTypeName[64];
		SZMsgInfo szMsgInfo;
		int msglen = 0;
		
		Message::GetMessageTypeName(message->GetType(), msgTypeName);

		msglen = strlen(callingMethod) + strlen(msgTypeName) + 64;

		methodDesc = (char*)malloc(sizeof(char) * msglen);
		sprintf(methodDesc, "%s - SendMessageTo_%s(%s)\0", callingMethod, CLIENT_DESC, msgTypeName);

		logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Sending %s message to %s...", msgTypeName, CLIENT_DESC);

		subMethodDesc = (char*)malloc(sizeof(char) * msglen);
		sprintf(subMethodDesc, "%s - SendMsgHeadTo_Client(%s)\0", callingMethod, msgTypeName);

		message->GetInfo(&szMsgInfo);

		// Send the message header to the client

		EnterCriticalSection(&wcs);

		if((sts = ICAWriteToClient(subMethodDesc, connType, onFail, CONTROL_CHANNEL_RESPONSE, (unsigned char *)&szMsgInfo, sizeof(SZMsgInfo))) == MESSAGE_SUCCESS)
		{
			if (message->GetLength() > 0)
			{
				// Send the message body to the client

				int written = 0;
				BYTE *data = message->GetData(); // Get the serialized data from the message
				int packetCount = 0;
				BOOL multiPack = message->GetLength() > MAX_PACKET_SIZE;

				if (!multiPack)
					sprintf(subMethodDesc, "%s - SendMsgBodyTo_Client(%s)\0", callingMethod, msgTypeName);
				
				// write until all message has been sent
				while(written < message->GetLength() && sts == MESSAGE_SUCCESS)
				{
					int packsize = message->GetLength() - written;

					if(packsize > MAX_PACKET_SIZE)
						packsize = MAX_PACKET_SIZE;

					if (multiPack)
						sprintf(subMethodDesc, "%s - SendMsgBodyTo_Client(%s__#%d)\0", callingMethod, msgTypeName, ++packetCount);

					// Write the data
					if((sts = ICAWriteToClient(subMethodDesc, connType, onFail, CONTROL_CHANNEL_RESPONSE, (unsigned char *)&data[written], packsize)) == MESSAGE_SUCCESS)
						written += packsize;
				}
			}
		}

		LeaveCriticalSection(&wcs);

		free(methodDesc);
		free(subMethodDesc);
	}

	if (sts == MESSAGE_ERROR)
		CloseVirtualChannels(callingMethod, &logData->protocol);

	return sts;
}

int CommonAgent::ICAWriteToClient(char* methodDesc, int connType, int onFail, short channel, BYTE data[], int length)
{
	int sts = MESSAGE_ERROR;

	logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Send started. Send:[%d bytes]", length);

	SetLastError(0);

	if(connType == CONNECTION_TYPE_ICA)
	{
		unsigned long written;
		
		if ((*pWFVirtualChannelWrite)(hControlICAChannel, (PCHAR)data, length, &written)) 
			if ((int)written == length)
				sts = MESSAGE_SUCCESS;

		if (sts == MESSAGE_SUCCESS)
			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Send completed successfully (sent %d bytes).", length);
		else
			logger->Log(NULL, onFail, GetLastError(), methodDesc, logData, "Send failed. Virtual channel is broken.");
	}
	else
		logger->Log(NULL, onFail, 0, methodDesc, logData, "Send failed. Unsupported connection type:[%d]", connType);

	return sts;
}

BOOL CommonAgent::IsChannelConnected(char* callingMethod, int connType, int failLog)
{
	char* methodDesc = NULL;
	HANDLE tmp = NULL;
	BOOL connected = FALSE;

	methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 48));
	sprintf(methodDesc, "%s - IsChannelConnected(%s)\0", callingMethod, ConnectionTypeToString(connType));

	SetLastError(0);

	if (connType == CONNECTION_TYPE_TCP)
	{
		// TODO we don't have a test for this yet
		connected = TRUE;
	}
	else
	{
		if(connType == CONNECTION_TYPE_ICA)
		{
			connected = TRUE;
		}
		else if (connType == CONNECTION_TYPE_RDP)
		{
			connected = TRUE;
		
			/*
			(*pWTSVirtualChannelClose)(hRqControlRDPChannel);

			if((hRqControlRDPChannel = (*pWTSVirtualChannelOpen)(WTS_CURRENT_SERVER_HANDLE, WTS_CURRENT_SESSION, RDP_CLIENT_TO_SERVER_CHANNEL_NAME)))
			{				connected = TRUE;
			}
			*/
		}
		else 
			logger->Log(NULL, failLog, 0, methodDesc, logData, "Invalid or unsupported connection type: %d", connType);
	}

	logger->Log(NULL, connected?LOG_DEBUG:failLog, 0, methodDesc, logData, "Virtual Channel is %sconnected.", connected?"":"not "); 

	free(methodDesc);

	return connected;
}

BOOL CommonAgent::IsSessionConnected(char* callingMethod, int connType, int failLog)
{
	char* methodDesc = NULL;
	BOOL connected = FALSE;
	char state[24];

	methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 48));
	sprintf(methodDesc, "%s - IsSessionConnected(%s)\0", callingMethod, ConnectionTypeToString(connType));

	sprintf(state, "UNKNOWN\0");

	SetLastError(0);

	if (connType == CONNECTION_TYPE_TCP)
	{
		// TODO we don't have a test for this yet
		connected = TRUE;
		sprintf(state, "STCPUntested\0");
	}
	else
	{
		LPSTR connectState = NULL;
		DWORD count;

		if(connType == CONNECTION_TYPE_ICA)
		{
			if ((*pWFQuerySessionInformation)(WF_CURRENT_SERVER, WF_CURRENT_SESSION, WFConnectState, &connectState, &count))
			{
				connected = *(DWORD*)connectState != WFDisconnected;

				switch(*(DWORD*)connectState)
				{
					case WFActive:
						sprintf(state, "WFActive\0");
						break;
					case WFConnected:
						sprintf(state, "WFConnected\0");
						break;
					case WFConnectQuery:
						sprintf(state, "WFConnectQuery\0");
						break;
					case WFShadow:
						sprintf(state, "WFShadow\0");
						break;
					case WFDisconnected:
						sprintf(state, "WFDisconnected\0");
						break;
					case WFIdle:
						sprintf(state, "WFIdle\0");
						break;
					case WFListen:
						sprintf(state, "WFListen\0");
						break;
					case WFReset:
						sprintf(state, "WFReset\0");
						break;
					case WFDown:
						sprintf(state, "WFDown\0");
						break;
					case WFInit:
						sprintf(state, "WFInit\0");
						break;
					default:
						sprintf(state, "WF_UNKNOWN\0");
						break;
				}

				(*pWFFreeMemory)(connectState);
			}
			else
			{
				logger->Log(NULL, failLog, GetLastError(), methodDesc, logData, "WFQuerySessionInformation() Failed.");
				sprintf(state, "WF_FAILURE\0");
			}
		}
		else if (connType == CONNECTION_TYPE_RDP)
		{
			//if ((*pWTSQuerySessionInformation)(WTS_CURRENT_SERVER_HANDLE, WTS_CURRENT_SESSION, WTSConnectState, &connectState, &count))
			if (WTSQuerySessionInformation(WTS_CURRENT_SERVER_HANDLE, WTS_CURRENT_SESSION, WTSConnectState, &connectState, &count))
			{
				connected = *(DWORD*)connectState != WTSDisconnected;

				switch(*(DWORD*)connectState)
				{
					case WTSActive:
						sprintf(state, "WTSActive\0");
						break;
					case WTSConnected:
						sprintf(state, "WTSConnected\0");
						break;
					case WTSConnectQuery:
						sprintf(state, "WTSConnectQuery\0");
						break;
					case WTSShadow:
						sprintf(state, "WTSShadow\0");
						break;
					case WTSDisconnected:
						sprintf(state, "WTSDisconnected\0");
						break;
					case WTSIdle:
						sprintf(state, "WTSIdle\0");
						break;
					case WTSListen:
						sprintf(state, "WTSListen\0");
						break;
					case WTSReset:
						sprintf(state, "WTSReset\0");
						break;
					case WTSDown:
						sprintf(state, "WTSDown\0");
						break;
					case WTSInit:
						sprintf(state, "WTSInit\0");
						break;
					default:
						sprintf(state, "WTS_UNKNOWN\0");
						break;
				}

				//(*pWTSFreeMemory)(connectState);
				WTSFreeMemory(connectState);
			}
			else
			{
				logger->Log(NULL, failLog, GetLastError(), methodDesc, logData, "WTSQuerySessionInformation() Failed.");
				sprintf(state, "WTS_FAILURE\0");
			}
		}
		else 
		{
			logger->Log(NULL, failLog, 0, methodDesc, logData, "Invalid or unsupported connection type: %d", connType);
			sprintf(state, "INVALID\0");
		}
	}

	logger->Log(NULL, connected?LOG_DEBUG:failLog, 0, methodDesc, logData, "ConnectionStatus:[%s] - session client is %sconnected.", state, connected?"":"not "); 

	free(methodDesc);

	return connected;
}

void CommonAgent::ClockMillis(LONGLONG *d)
{
	GetSystemTimeAsFileTime((LPFILETIME)d);

	(*d) = (((*d) + 5000) / 10000);
}

int CommonAgent::PingResonator()
{
	/*
	char methodDesc[] = "CommonAgent::PingResonator";
	unsigned long written;
	unsigned long read;
	int data = 999;

	if(establishedConnectionType == CONNECTION_TYPE_ICA)
	{
		if (!(*pWFVirtualChannelWrite)(hResonatorICAChannel, (char *)&data, sizeof(data), &written)) 
		{
			logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "ICA channel write  function failed");
			return MESSAGE_ERROR;
		}

		if ((int)written != sizeof(data) ) 
		{
			logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "ICA channel write function sent only %d of %d bytes", written, sizeof(data));
			return MESSAGE_ERROR;
		}
	}
	else if (establishedConnectionType == CONNECTION_TYPE_RDP)
	{
		if (!(*pWTSVirtualChannelWrite)(hResonatorRDPChannel, (char *)&data, sizeof(data), &written))
		{
			logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "RDP channel write function failed");
			return MESSAGE_ERROR;
		}
	}
	else if (establishedConnectionType == CONNECTION_TYPE_TCP)
	{
		if (!SendData(worker, (char *)data, sizeof(data)))
		{
			logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "TCP channel write function failed to send %d bytes", sizeof(data));
			return MESSAGE_ERROR;
		}
	}

	data = 0;
	
	if(establishedConnectionType == CONNECTION_TYPE_ICA)
	{
		if (!(*pWFVirtualChannelRead)(hResonatorICAChannel, timeOutSession, (char *)&data, sizeof(data), &read)) 
		{
			logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "ICA channel read function failed");
			return MESSAGE_ERROR;
		}		
	}
	else if (establishedConnectionType == CONNECTION_TYPE_RDP)
	{
		if (!(*pWTSVirtualChannelRead)(hResonatorRDPChannel, timeOutSession, (char *)&data, sizeof(data), &read))
		{
			logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "RDP channel read function failed");
			return MESSAGE_ERROR;
		}
	}
	else if (establishedConnectionType == CONNECTION_TYPE_TCP)
	{
		if (RecvData(worker, (char *)&data) <= 0)
		{
			logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "TCP channel read function failed");
			return MESSAGE_ERROR;
		}
	}

	if(data != 999)
		return MESSAGE_ERROR;
	*/

	return MESSAGE_SUCCESS;
}

void CommonAgent::LoadWFAPI(char *methodDesc)
{
    if (!WFAPILoaded)
	{
		HMODULE hWFAPI = NULL;

		if (hWFAPI = LoadLibrary(TEXT("WFAPI")))
		{
			if (pWFVirtualChannelOpen = (PWFVIRTUALCHANNELOPEN)GetProcAddress(hWFAPI, aWFVirtualChannelOpen))
			{
				if (pWFVirtualChannelRead = (PWFVIRTUALCHANNELREAD)GetProcAddress(hWFAPI, aWFVirtualChannelRead))
				{
					if (pWFVirtualChannelWrite = (PWFVIRTUALCHANNELWRITE)GetProcAddress(hWFAPI, aWFVirtualChannelWrite))
					{
						if (pWFVirtualChannelClose = (PWFVIRTUALCHANNELCLOSE)GetProcAddress(hWFAPI, aWFVirtualChannelClose))
						{
							if (pWFQuerySessionInformation = (PWFQUERYSESSIONINFORMATION)GetProcAddress(hWFAPI, aWFQuerySessionInformation))
							{
								if (pWFFreeMemory = (PWFFREEMEMORY)GetProcAddress(hWFAPI, aWFFreeMemory))
								{
									WFAPILoaded = TRUE;
								}
								else
									logger->Log(NULL, LOG_DEBUG, GetLastError(), methodDesc, logData, "GetProcAddress(WFAPI, %s) failed.", aWFFreeMemory); 
							}
							else
								logger->Log(NULL, LOG_DEBUG, GetLastError(), methodDesc, logData, "GetProcAddress(WFAPI, %s) failed.", aWFQuerySessionInformation);
						}
						else
							logger->Log(NULL, LOG_DEBUG, GetLastError(), methodDesc, logData, "GetProcAddress(WFAPI, %s) failed.", aWFVirtualChannelClose);
					}
					else
						logger->Log(NULL, LOG_DEBUG, GetLastError(), methodDesc, logData, "GetProcAddress(WFAPI, %s) failed.", aWFVirtualChannelWrite);
				}
				else
					logger->Log(NULL, LOG_DEBUG, GetLastError(), methodDesc, logData, "GetProcAddress(WFAPI, %s) failed.", aWFVirtualChannelRead);
			}
			else
				logger->Log(NULL, LOG_DEBUG, GetLastError(), methodDesc, logData, "GetProcAddress(WFAPI, %s) failed.", aWFVirtualChannelOpen);
		}
		else
			logger->Log(NULL, LOG_DEBUG, GetLastError(), methodDesc, logData, "LoadLibrary(\"WFAPI\") failed."); 
	}
}

void CommonAgent::LoadWTSAPI(char *methodDesc)
{
	if (!WTSAPILoaded)
	{
		HMODULE hWTSAPI = NULL;

		if (hWTSAPI = LoadLibrary(TEXT("WTSAPI32")))
		{
			WTSAPILoaded = TRUE;

			logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "WTSAPI32 successfully loaded.");

			/*
			if (pWTSVirtualChannelOpen = (PWTSVIRTUALCHANNELOPEN)GetProcAddress(hWTSAPI, aWTSVirtualChannelOpen))
			{
				if (pWTSVirtualChannelRead = (PWTSVIRTUALCHANNELREAD)GetProcAddress(hWTSAPI, aWTSVirtualChannelRead))
				{
					if (pWTSVirtualChannelWrite = (PWTSVIRTUALCHANNELWRITE)GetProcAddress(hWTSAPI, aWTSVirtualChannelWrite))
					{
						if (pWTSVirtualChannelQuery = (PWTSVIRTUALCHANNELQUERY)GetProcAddress(hWTSAPI, aWTSVirtualChannelQuery))
						{
							if (pWTSVirtualChannelClose = (PWTSVIRTUALCHANNELCLOSE)GetProcAddress(hWTSAPI, aWTSVirtualChannelClose))
							{
								if (pWTSQuerySessionInformation = (PWTSQUERYSESSIONINFORMATION)GetProcAddress(hWTSAPI, aWTSQuerySessionInformation))
								{
									if (pWTSFreeMemory = (PWTSFREEMEMORY)GetProcAddress(hWTSAPI, aWTSFreeMemory))
									{
										WTSAPILoaded = TRUE;

										logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "WTSAPI32 successfully loaded."); 
									}
									else
										logger->Log(NULL, LOG_DEBUG, GetLastError(), methodDesc, logData, "GetProcAddress(WTSAPI32, %s) failed.", aWTSFreeMemory); 
								}
								else
									logger->Log(NULL, LOG_DEBUG, GetLastError(), methodDesc, logData, "GetProcAddress(WTSAPI32, %s) failed.", aWTSQuerySessionInformation);
							}
							else
								logger->Log(NULL, LOG_DEBUG, GetLastError(), methodDesc, logData, "GetProcAddress(WTSAPI32, %s) failed.", aWTSVirtualChannelClose);
						}
						else
							logger->Log(NULL, LOG_DEBUG, GetLastError(), methodDesc, logData, "GetProcAddress(WTSAPI32, %s) failed.", aWTSVirtualChannelQuery);
					}
					else
						logger->Log(NULL, LOG_DEBUG, GetLastError(), methodDesc, logData, "GetProcAddress(WTSAPI32, %s) failed.", aWTSVirtualChannelWrite);
				}
				else
					logger->Log(NULL, LOG_DEBUG, GetLastError(), methodDesc, logData, "GetProcAddress(WTSAPI32, %s) failed.", aWTSVirtualChannelRead);
			}
			else
				logger->Log(NULL, LOG_DEBUG, GetLastError(), methodDesc, logData, "GetProcAddress(WTSAPI32, %s) failed.", aWTSVirtualChannelOpen);
			*/
		}
		else
			logger->Log(NULL, LOG_DEBUG, GetLastError(), methodDesc, logData, "LoadLibrary(\"WTSAPI32\") failed.");
	}
}

void CommonAgent::LoadSTCP(char *methodDesc)
{
	if (!STCPLoaded)
	{
		if ((stcpListenerSocket = socket(PF_INET, SOCK_STREAM, 0)) != INVALID_SOCKET)
		{
			int enable = 1;

			if (setsockopt(stcpListenerSocket, SOL_SOCKET, SO_REUSEADDR, (char *)&enable, sizeof(int)) != SOCKET_ERROR) // allow address re-use - means we can re-bind to same port, without having to wait for OS to clean up socket properly.
			{
				SOCKADDR_IN sin;

				memset(&sin, 0, sizeof(SOCKADDR_IN));
				sin.sin_port = htons((u_short)tcpConnectionPort);
				sin.sin_family = PF_INET;

				if (bind(stcpListenerSocket, (PSOCKADDR)&sin, sizeof(SOCKADDR_IN)) != SOCKET_ERROR)
				{
					if (listen(stcpListenerSocket, 1) != SOCKET_ERROR)
					{
						STCPLoaded = TRUE;

						logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Scapa TCP Server is listening."); 
					}
					else
						logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "listen() function returned error code: %d", WSAGetLastError());
				}
				else
					logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "bind() function returned error code: %d", WSAGetLastError());
			}
			else
				logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Created listener socket, but failed to allow address reuse with setsockopt() function, which returned error code: %d", WSAGetLastError());
		}
		else
			logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "socket() function returned error code: %d", WSAGetLastError());
	}
}

BOOL CommonAgent::IsSelfTestMode(void)
{
	return tcpConnectionPort == 0 && establishedConnectionType == CONNECTION_TYPE_TCP;
}

char* CommonAgent::ConnectionTypeToString(int connType)
{
	switch (connType)
	{
		case CONNECTION_TYPE_ICA:
			return CONNECTION_TYPE_ICA_STR;
		
		case CONNECTION_TYPE_RDP:
			return CONNECTION_TYPE_RDP_STR;
		
		case CONNECTION_TYPE_TCP:
			return CONNECTION_TYPE_TCP_STR;
	}

	return CONNECTION_TYPE_NONE_STR;
}

int CommonAgent::ConnectionTypeFromString(char *connTypeStr)
{
	if (*connTypeStr)
	{
		if (_strnicmp(connTypeStr, CONNECTION_TYPE_ICA_STR, 3) == 0)
			return CONNECTION_TYPE_ICA;
		else if (_strnicmp(connTypeStr, CONNECTION_TYPE_RDP_STR, 3) == 0)
			return CONNECTION_TYPE_RDP;
		else if (_strnicmp(connTypeStr, CONNECTION_TYPE_TCP_STR, 3) == 0)
			return CONNECTION_TYPE_TCP;
	}
	return CONNECTION_TYPE_UNK;
}

void CommonAgent::CloseVirtualChannels(char *methodDesc, char** protType)
{    
	if (establishedConnectionType == CONNECTION_TYPE_ICA)
		CleanupICA(methodDesc);
	else if (establishedConnectionType == CONNECTION_TYPE_RDP)
		CleanupRDP(methodDesc);
	else if (establishedConnectionType == CONNECTION_TYPE_TCP)
		CleanupTCP(methodDesc);

	establishedConnectionType = -1;

	*protType = (char*)realloc(*protType, sizeof(char) * (strlen(CONNECTION_TYPE_NONE_STR) + 1));
	sprintf(*protType, "%s\0", CONNECTION_TYPE_NONE_STR);
}

void CommonAgent::CleanupRDP(char* callingMethod)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	sprintf(methodDesc, "%s::CleanupRDP\0", callingMethod);

	if (hControlRDPChannel)
	{
		WTSVirtualChannelPurgeInput(hControlRDPChannel);
		WTSVirtualChannelPurgeOutput(hControlRDPChannel);

		if (WTSVirtualChannelClose(hControlRDPChannel))
			logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Closed Scapa RDP virtual channel %s", VC_NAME);
		else
			logger->Log(NULL, LOG_WARNING, GetLastError(), methodDesc, logData, "Failed to close Scapa RDP virtual channel %s", VC_NAME);
		
		hControlRDPChannel = NULL;
		rdpChannel->handle = NULL;
	}
	else
		logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Scapa RDP virtual channel is null");

	free(methodDesc);
}

void CommonAgent::CleanupICA(char* callingMethod)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	sprintf(methodDesc, "%s::CleanupICA\0", callingMethod);

	if (hControlICAChannel)
	{
		if((*pWFVirtualChannelClose)(hControlICAChannel))
			logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Closed Scapa ICA virtual channel %s", VC_NAME);
		else
			logger->Log(NULL, LOG_WARNING, GetLastError(), methodDesc, logData, "Failed to close Scapa ICA virtual-channel %s", ICA_CHANNEL_NAME);
		
		hControlICAChannel = NULL;
	}
	else
		logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Scapa ICA virtual channel is null");

	free(methodDesc);
}

void CommonAgent::CleanupTCP(char* callingMethod)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	sprintf(methodDesc, "%s::CleanupTCP\0", callingMethod);

	logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Closed Scapa TCP virtual channel %s", VC_NAME);

	free(methodDesc);
}

