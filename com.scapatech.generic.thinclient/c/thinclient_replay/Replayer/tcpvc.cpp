#include "replayer.hpp"
#include "shared.hpp"
#include <Tlhelp32.h>
#define TCPVC "TCPChannel"

static DWORD WINAPI TCPChannelPollMetagentProc(LPVOID lpParameter);

const struct timeval tcpClientTimeout = {10,0};

typedef struct tagTCPClientServerPollData
{
	Replayer* replayer;
	HANDLE clientPipe;
	SOCKET serverSock;
} TCPClientServerPollData;

DWORD Replayer::TCPChannel()
{
	char methodDesc [] = TCPVC;
	HANDLE	hTCPClientControlRqPipe = NULL;
	int _shmem = 0;
	int* shmem = &_shmem;

	tcpvcLogger = new Logger();
	tcpvcLogData = new LoggerUser;
	tcpvcLogger->initialise(tcpvcLogData, "Scapa_TCPChannel", Logger::GetEnvironmentLogLevel("SCAPA_VCD_LOGLEVEL", DEFAULT_LOG_LEVEL));

	if ((tcpChannelConnected = ConnectClient(methodDesc, NULL, tcpvcLogger, tcpvcLogData, &hTCPClientControlRqPipe, &shmem, PROTOCOL_TCP)))
	{
		if ((tcpChannelConnected = SendInt(methodDesc, NULL, tcpvcLogger, tcpvcLogData, hTCPClientControlRqPipe, "client", 0, "VCInitErr")))
		{
			SOCKET socketToMetagent = NULL;

			tcpvcLogger->Log(NULL, tcpChannelConnected?LOG_INFO:LOG_ERROR, 0, methodDesc, tcpvcLogData, "%s connected to Scapa Client (engine/myself).", tcpChannelConnected?"Successfully":"Not");
		
			tcpChannelConnected = ConnectToMetagent(methodDesc, NULL, tcpvcLogger, tcpvcLogData, &socketToMetagent, tcpPort, tcpHost);

			tcpvcLogger->Log(NULL, tcpChannelConnected?LOG_INFO:LOG_ERROR, 0, methodDesc, tcpvcLogData, "%s connected to Scapa Server (metagent) on %s:%d", tcpChannelConnected?"Successfully":"Not", tcpHost, tcpPort);

			if (tcpChannelConnected)
			{
				BOOL myConnected = TRUE;

				HANDLE	metagentPoller = NULL;
				DWORD	metagentPollerTID = 0;
				TCPClientServerPollData pollData;

				pollData.replayer = this;
				pollData.clientPipe = hTCPClientControlRqPipe;
				pollData.serverSock = socketToMetagent;

				if ((metagentPoller = CreateThread(NULL, 0, &TCPChannelPollMetagentProc, &pollData, 0, &metagentPollerTID)))
				{
					char shutdownTimeoutValDesc[24];

					while (tcpChannelConnected && myConnected)
					{
						if ((myConnected = (shmem == NULL || *shmem != 0)))
						{
							if (tcpChannelConnected)
								myConnected = Client2Server(tcpvcLogger, tcpvcLogData, CHANNEL_NAME, hTCPClientControlRqPipe, socketToMetagent, TRUE);
						}
						else
							tcpvcLogger->Log(NULL, LOG_ERROR, 0, methodDesc, tcpvcLogData, "Shared memory value indicates Engine death!!!");

						if (tcpChannelConnected && myConnected)
							myConnected = WaitForSingleObject(metagentPoller, 0) != WAIT_OBJECT_0;	// Make sure the metagent poller thread is still running

						if (tcpChannelConnected && myConnected)
							Sleep(10);
					}

					if (sessionClientShutdownTimeout > 0)
						sprintf(shutdownTimeoutValDesc, "%d ms\0", sessionClientShutdownTimeout);
					else
						sprintf(shutdownTimeoutValDesc, "INFINITE\0");

					tcpvcLogger->Log(NULL, LOG_VERBOSE, 0, methodDesc, tcpvcLogData, "Self-Terminating - Waiting for server connection polling thread to terminate - Timeout:[%s (%s)]", shutdownTimeoutValDesc, SESSION_CLIENT_SHUTDOWN_TIMEOUT_DESC);

					if (WaitForSingleObject(metagentPoller, sessionClientShutdownTimeout > 0 ? sessionClientShutdownTimeout : INFINITE) == WAIT_OBJECT_0)
						tcpvcLogger->Log(NULL, LOG_VERBOSE, 0, methodDesc, tcpvcLogData, "Self-Terminating - Server connection polling thread self-terminated cleanly");
					else
					{
						tcpvcLogger->Log(NULL, LOG_WARNING, 0, methodDesc, tcpvcLogData, "Self-Terminating - Server connection polling thread is still running after Timeout:[%s (%s)] - It will be forcibly terminated.", shutdownTimeoutValDesc, SESSION_CLIENT_SHUTDOWN_TIMEOUT_DESC);
						TerminateThread(metagentPoller, THREAD_TERMINATE);
					}

					CloseHandle(metagentPoller);
					metagentPoller = NULL;
				}
				else
					tcpvcLogger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, tcpvcLogData, "Failed to create server connection polling thread. System call CreateThread() failed.");

				closesocket(socketToMetagent);
			}
		}

		UnmapSharedMemory(shmem);
	}

	CloseHandle(hTCPClientControlRqPipe);
	hTCPClientControlRqPipe = NULL;

	tcpChannelConnected = FALSE;

	tcpvcLogger->finalise(tcpvcLogData);
	delete(tcpvcLogData);
	delete(tcpvcLogger);

	return REPLAYER_SUCCESS;
}

DWORD WINAPI TCPChannelPollMetagentProc(LPVOID lpParameter)
{
	TCPClientServerPollData *pollData = (TCPClientServerPollData*)lpParameter;

	pollData->replayer->PollMetagent(pollData->serverSock, pollData->clientPipe);

	return 0;
}

void Replayer::PollMetagent(SOCKET serverSock, HANDLE clientPipe)
{
	while (tcpChannelConnected && Server2Client(tcpvcLogger, tcpvcLogData, CHANNEL_NAME, serverSock, clientPipe));
}

BOOL Replayer::ConnectToMetagent(char* callingMethod, SE_HANDLE *handle, Logger* logger, LoggerUser *logData, SOCKET *sock, int port, char* host)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	BOOL myConnected = FALSE;
	struct hostent* hostInfo = gethostbyname(host && strcmp(host, "") ? host : "localhost");

	sprintf(methodDesc, "%s::ConnectToMetagent\0", callingMethod);

	if (hostInfo != NULL)
	{
		struct in_addr* addr = (in_addr *)hostInfo->h_addr;
		char* ipaddr = inet_ntoa(*addr);

		if (ipaddr != NULL)
		{
			char* ipAddress = (char*)malloc(strlen(ipaddr) + 1);
			char* hostDesc = NULL;
			char timeoutValDesc[24];

			sprintf(ipAddress, "%s\0", ipaddr);	// We need to copy the ipaddress into our own buffer (we can't rely on it to persist in the static buffer provided by inet_ntoa).

			hostDesc = (char*)malloc((host ? strlen(host) : 0) + strlen(ipAddress) + 4);

			if (host && strcmp(host, "") && strcmp(host, ipAddress))
				sprintf(hostDesc, "%s (%s)\0", host, ipAddress);
			else
				sprintf(hostDesc, "%s\0", host ? host : ipAddress);

			if (sessionClientStartupTimeout > 0)
				sprintf(timeoutValDesc, "%d ms\0", sessionClientStartupTimeout);
			else
				sprintf(timeoutValDesc, "INFINITE\0");

			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Metagent Host:[%s], Port:[%d], Timeout:[%s (%s)]", hostDesc, port, timeoutValDesc, SESSION_CLIENT_STARTUP_TIMEOUT_DESC);

			if ((*sock = socket(AF_INET, SOCK_STREAM, 0)) != INVALID_SOCKET)
			{
				SOCKADDR_IN server;
				unsigned long iMode = 1;

				memset(&server, 0, sizeof(SOCKADDR_IN));
				server.sin_family = PF_INET;
				server.sin_addr.s_addr = inet_addr(ipAddress);
				server.sin_port = htons((unsigned short)port);

				if (ioctlsocket(*sock, FIONBIO, &iMode) == 0) // put socket in non-blocking state
				{
					int i = 0;
					struct timeval timer = { 2, 0 };
					LONGLONG start = Message::ClockMillis();
					LONGLONG elapsed = 0;
					BOOL timedOut = FALSE;

					// try to connect every 2 seconds for timeout period
					while (!myConnected && !timedOut)
					{
						logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Connecting to metagent at %s:%d (attempt %lu)...", ipAddress, port, ++i);

						if (connect(*sock, (struct sockaddr *)&server, sizeof(SOCKADDR_IN)) == SOCKET_ERROR)
						{
							if (WSAGetLastError() == WSAEWOULDBLOCK)
							{
								int ret = 0;
								fd_set fd;

								FD_ZERO(&fd);
								FD_SET(*sock, &fd);

								ret = select(0, NULL, &fd, NULL, &timer);

								if (ret == 0)
									logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "WinSock::select() function timed out");
								else if (ret == SOCKET_ERROR)
									logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "WinSock::select() function failed - WSA Error: %d", WSAGetLastError());
								else
								{
									if (FD_ISSET(*sock, &fd))
									{
										logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Connected to metagent at %s:%d. Socket:%d", ipAddress, port, *sock);

										myConnected = TRUE;
									}
									else
										logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "WinSock::FD_ISSET() function failed - WSA Error: %d", WSAGetLastError());
								}
							}
							else
								logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "WinSock::connect() function failed - WSA Error: %d", WSAGetLastError());
						}
						else
							logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "WinSock::connect() function failed - WSA Error: %d", WSAGetLastError());


						elapsed = Message::ClockMillis() - start;

						if (myConnected)
							logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Succeeded - Connected to metagent at %s:%d on attempt %d (after %d ms)", ipAddress, port, i, (int)elapsed);
						else
						{
							timedOut = sessionClientStartupTimeout > 0 && elapsed > sessionClientStartupTimeout;

							logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Attempt %d failed to connect to metagent at %s:%d after %d ms", i, ipAddress, port, (int)elapsed);

							if (timedOut)
								logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "%s (%s) triggered after %d ms", SESSION_CLIENT_STARTUP_TIMEOUT_DESC, timeoutValDesc, (int)elapsed);
							else
								Sleep(1000);
						}
					}
				}
				else
					logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "WinSock::ioctlsocket() function failed - WSA Error: %d", WSAGetLastError());
			}
			else
				logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "WinSock::socket() function failed - WSA Error: %d", WSAGetLastError());

			free(ipAddress);
			free(hostDesc);
		}
		else
			logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Unexpected error getting ip address for host '%s'", host);
	}
	else
		logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Cannot find host '%s'", host);

	free(methodDesc);

	return myConnected;
}

BOOL Replayer::NetstatForMetagentHost(char* callingMethod, SE_HANDLE *handle, Logger* logger, LoggerUser *logData, char** host)
{
	char netstat[] = "netstat -on";
	BOOL found = FALSE;
	int loopCount = 0;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	DWORD start = 0;
	int elapsed = 0;
	BOOL timedOut = FALSE;
	char* timeoutDesc = NULL;
	
	sprintf(methodDesc, "%s::NetstatForMetagentHost\0", callingMethod);

	Logger::logTimeout(sessionClientStartupTimeout, SESSION_CLIENT_STARTUP_TIMEOUT_DESC, &timeoutDesc);

	if (pcoipPort)
		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Started - Command:[%s] - SessionClientPID:[%d] - PCoIPPort:[%d] - %s", netstat, sessionClientPID, pcoipPort, timeoutDesc);
	else
		logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Started - Command:[%s] - SessionClientPID:[%d] - PCoIPPort:[<unspecified>] - %s", netstat, sessionClientPID, timeoutDesc);

	start = GetTickCount();

	while(!found && !timedOut)
	{
		char* netstatOutput = NULL;
		int rslt = FALSE;

		rslt = RunCommand(methodDesc, handle, logger, logData, netstat, &netstatOutput);

		if (rslt)
		{
			if (netstatOutput && strlen(netstatOutput))
			{
				int len = strlen(netstatOutput);
				int netstatOutputIndex=0;
				char ch=0;
				char line[256];
				int lineIndex = 0;

				char prot[5];
				char local[64];
				char foreign[64];
				char state[32];
				int pid;

				logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Command:[%s] - Stdout:[%s]", netstat, netstatOutput);

				memset(line, 0, 256);

				processesSnapshot = CreateToolhelp32Snapshot(TH32CS_SNAPPROCESS, 0);

				for (netstatOutputIndex=0; netstatOutputIndex<len && !found; netstatOutputIndex++)
				{
					ch = netstatOutput[netstatOutputIndex];

					if (ch == '\n')
					{
						line[lineIndex] = '\0';

						if (sscanf(line, "%s %s %s %s %d", prot, local, foreign, state, &pid) == 5)
						{
							int i=0;
							char protocolPort[7];
							int pcoipPorts = pcoipPort ? 1 : 4;

							for (i=0; i<pcoipPorts && !found; i++)
							{
								if (pcoipPorts == 1)
									sprintf(protocolPort, ":%d\0", pcoipPort);
								else
								{
									if (i==0)
										sprintf(protocolPort, ":50002\0");	// PCOIP Port for VMWare View 4
									else if (i==1)
										sprintf(protocolPort, ":4172\0");	// PCOIP Port for later version of VMWare View
									else if (i==2)
										sprintf(protocolPort, ":32111\0");	// PCOIP USB Port for later version of VMWare View
									else if (i==3)
										sprintf(protocolPort, ":3389\0");	// RDP PORT FOR HARDCODED USE OF TCP CHANNEL
								}

								if (strstr(foreign, protocolPort))
								{
									if (isAncestor(sessionClientPID, pid, processesSnapshot))
									{
										char *colon = strstr(foreign, ":");
										int position = colon - foreign;

										*host = (char*)realloc(*host, sizeof(char) * (position+1));
										memset(*host, 0, sizeof(char) * (position+1));
										memcpy(*host, foreign, position);

										found = TRUE;

										logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Matched line:[%s] on PCOIP port:[%s] and PID:[%d] - Metagent host:[%s]", line, protocolPort, pid, *host);
									}
									else
										logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Scanned line:[%s]. Matched on PCOIP port:[%s], but PID:[%d] is not related to SessionClientPID:[%d] - No match", line, protocolPort, pid, sessionClientPID);
								}
								else
									logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Scanned line:[%s] but found no match for PCOIP port:[%s] - No match", line, protocolPort);
							}
						}
						else
							logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Scan failed on line:[%s]", line);

						memset(line, 0, 256);
						lineIndex = 0;
					}
					else
						line[lineIndex++] = ch;
				}

				CloseHandle(processesSnapshot);
			}
		}

		free(netstatOutput);

		elapsed = (int)(GetTickCount() - start);

		if (found)
			logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Succeeded - Found metagent host:[%s] on attempt %d, after %d ms", *host, loopCount+1, elapsed);
		else
		{
			timedOut = sessionClientStartupTimeout > 0 && elapsed > sessionClientStartupTimeout;

			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Attempt %d failed to find metagent host, after %d ms - %s", loopCount+1, elapsed, timeoutDesc);

			if (timedOut)
				logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "%s (%d) triggered after %d ms",  SESSION_CLIENT_STARTUP_TIMEOUT_DESC, sessionClientStartupTimeout, elapsed);
			else
				Sleep(1000);
		}

		loopCount++;
	}

	free(timeoutDesc);
	free(methodDesc);

	return found;
}

int Replayer::NetstatForLocalMetagentPort(char* callingMethod, SE_HANDLE *handle, Logger* logger, LoggerUser *logData)
{
	int port = 0;
	char netstat[] = "netstat -aon -p TCP";
	int loopCount = 0;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 48));
	DWORD start = 0;
	int elapsed = 0;
	BOOL timedOut = FALSE;
	char* timeoutDesc = NULL;
	
	sprintf(methodDesc, "%s::NetstatForLocalMetagentPort\0", callingMethod);

	Logger::logTimeout(sessionClientStartupTimeout, SESSION_CLIENT_STARTUP_TIMEOUT_DESC, &timeoutDesc);
	
	logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Started - Command:[%s] - SessionClientPID:[%d] - %s", netstat, sessionClientPID, timeoutDesc);

	start = GetTickCount();

	while(!port && !timedOut)
	{
		char* netstatOutput = NULL;
		int rslt = FALSE;

		rslt = RunCommand(methodDesc, handle, logger, logData, netstat, &netstatOutput);

		if (rslt)
		{
			if (netstatOutput && strlen(netstatOutput))
			{
				int len = strlen(netstatOutput);
				int netstatOutputIndex=0;
				char ch=0;
				char line[256];
				int lineIndex = 0;

				char prot[5];
				char local[64];
				char foreign[64];
				char state[32];
				int pid;

				logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Command:[%s] - stdout:[%s]", netstat, netstatOutput);

				memset(line, 0, 256);

				for (netstatOutputIndex=0; netstatOutputIndex<len && !port; netstatOutputIndex++)
				{
					ch = netstatOutput[netstatOutputIndex];

					if (ch == '\n')
					{
						line[lineIndex] = '\0';

						if (sscanf(line, "%s %s %s %s %d", prot, local, foreign, state, &pid) == 5)
						{
							if (pid == sessionClientPID)
							{
								if ((strncmp(local, "0.0.0.0", 7) == 0 || strncmp(local, "127.0.0.1", 9) == 0))
								{
									char* portStr = strstr(local, ":") + sizeof(char);

									port = atoi(portStr);

									if (port)
										logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Matched line:[%s] on PID:%d - Local Scapa server agent (metagent) is listening on port %d", line, pid, port);
									else
										logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Scanned and matched line:[%s] on PID:%d, but failed to parse port number from local address:[%s]", line, pid, local);
								}
								else
									logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Scanned line:[%s] - Match on PID:%d failed - Not a local process", line, pid);
							}
							else
								logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Scanned line:[%s] - Match failed on PID:[%d] not equals SessionClientPID:[%d]", line, pid, sessionClientPID);
						}
						else
							logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Scan failed on line:[%s]", line);

						memset(line, 0, 256);
						lineIndex = 0;
					}
					else
						line[lineIndex++] = ch;
				}
			}
		}

		free(netstatOutput);

		elapsed = (int)(GetTickCount() - start);

		if (port)
			logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Succeeded - Found local metagent port:[%d] on attempt %d, after %d ms", port, loopCount+1, elapsed);
		else
		{
			timedOut = sessionClientStartupTimeout > 0 && elapsed > sessionClientStartupTimeout;

			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Attempt %d failed to find local metagent port after %d ms - %s", loopCount+1, elapsed, timeoutDesc);

			if (timedOut)
				logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "%s (%d) triggered after %d ms", SESSION_CLIENT_STARTUP_TIMEOUT_DESC, sessionClientStartupTimeout, elapsed);
			else
				Sleep(1000);
		}

		loopCount++;
	}

	free(timeoutDesc);
	free(methodDesc);

	return port;
}

BOOL Replayer::Client2Server(Logger* logger, LoggerUser *logData, char* channelDesc, HANDLE clientPipe, SOCKET serverSock, BOOL checkThrottle)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(channelDesc) + 32));
	BOOL result = FALSE;
	DWORD available = 0;
	BYTE *data = NULL;

	sprintf(methodDesc, "%s::Client2Server(%s)\0", TCPVC, channelDesc);

	SetLastError(0);

	// Read data off named-pipe from client (test engine)
	if (ReadFromPipe(methodDesc, NULL, logger, logData, clientPipe, &available, &data, 0))
	{
		if (available)
		{
			BOOL myConnected = TRUE;
			unsigned int totalSent = 0;
			fd_set fd;

			//if (checkThrottle)
			//	CheckThrottle(available, data, &throttle, &sleepTime);

			while(myConnected && totalSent < available)
			{
				FD_ZERO(&fd);
				FD_SET(serverSock, &fd);

				if ((myConnected = (select(0, NULL, &fd, NULL, &tcpClientTimeout) == 1)))
				{
					int sent = 0;

					if ((myConnected = ((sent = send(serverSock, (char *)(data + (sizeof(char) * totalSent)), (available - totalSent), 0)) > 0)))
						totalSent += sent;
					else
						logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "%s - SendData(%d bytes) failed. WinSock::send() failed - WSA Error:%d", channelDesc, available, WSAGetLastError());
				}
				else
					logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "%s - SendData(%d bytes) failed. WinSock::select() failed - WSA Error:%d", channelDesc, available, WSAGetLastError());

				FD_CLR(serverSock, &fd);
			}

			result = myConnected;

			if (result)
				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Transferred %lu bytes from client to server", available);
		}
		else
			result = TRUE;	// no data
	}

	free(data);
	free(methodDesc);
	
	return result;
}

BOOL Replayer::Server2Client(Logger* logger, LoggerUser *logData, char* channelDesc, SOCKET serverSock, HANDLE clientPipe)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(channelDesc) + 32));
	BOOL myConnected = TRUE;
	int read = 0;
	char data[2044];
	fd_set fd;

	sprintf(methodDesc, "%s::Server2Client(%s)\0", TCPVC, channelDesc);

	SetLastError(0);

	FD_ZERO(&fd);
	FD_SET(serverSock, &fd);

	if ((myConnected = (select(0, &fd, NULL, NULL, NULL) == 1)))
	{
		read = recv(serverSock, (char *)data, 2044, 0);

		myConnected = read > 0;
		
		if (myConnected)
		{
			DWORD written = 0;

			if ((myConnected = IO(FALSE, clientPipe, NULL, logger, logData, methodDesc, (BYTE*)data, read, &written, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR) == MESSAGE_SUCCESS))
				logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Transferred %d bytes from server to client", read);
		}
		else
		{
			if (read == 0)
				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Socket connection to Scapa Server has been closed by the server.");
			else
				logger->Log(NULL, tcpChannelConnected?LOG_DEBUG:LOG_ERROR, 0, methodDesc, logData, "Socket connection to Scapa Server is broken. WinSock::recv() failed - WSA Error:%d", WSAGetLastError());
		}
	}
	else
		logger->Log(NULL, tcpChannelConnected?LOG_DEBUG:LOG_ERROR, 0, methodDesc, logData, "Socket connection to Scapa Server is broken. WinSock::select() failed - WSA Error:%d", WSAGetLastError());

	FD_CLR(serverSock, &fd);

	free(methodDesc);

	return myConnected;
}