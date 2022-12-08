// sniffservice.cpp : Defines the entry point for the console application.
//

#include "stdafx.h"
#include "logger.hpp"

#define EVMSG_CONNECTOR                  ((DWORD)0xC000000EL)

#define TERMINATE 0
#define TEST 1
#define START_CAPTURE_PROXY 2
#define STOP_CAPTURE_PROXY 3
#define LOG_TIMER 4
#define GET_WEB_PROXY_PORT 5
#define GET_WEB_PROXY_CAPTURE_LOG_DIR 6
#define ENABLE_INTERNET_PROXY 7
#define DISABLE_INTERNET_PROXY 8

int serve(char *, char *);
char* getRequestType(short request);
BOOL startWebProxyServer(char* callingMethod, SOCKET sock);
BOOL stopWebProxyServer(char* callingMethod, SOCKET sock);
BOOL test(char* callingMethod, SOCKET sock);
BOOL getWebProxyServerPort(char* callingMethod, SOCKET sock);
BOOL getWebProxyServerCaptureLogDir(char* callingMethod, SOCKET sock);
BOOL createJavaCommand(char* callingMethod, SOCKET sock, char ** command, int controlListenerPort, char* componentName, char* removees, char* configuration);
BOOL launchProcess(char* callingMethod, SOCKET sock, char* cmd);
BOOL logTimer(char* callingMethod, SOCKET sock);
BOOL enableInternetProxy(char* callingMethod, SOCKET sock, BOOL enable);
BOOL SendData(char* callingMethod, SOCKET socket, void *buf, int nob);
BOOL RecvData(char* callingMethod, SOCKET socket, void *buf, int nob, const struct timeval *timeout);
BOOL RecvString(char* callingMethod, char* stringDesc, SOCKET socket, char** str, const struct timeval *timeout);
BOOL SendString(char* callingMethod, char* stringDesc, SOCKET socket, char* str);
BOOL handleError(char* callingMethod, SOCKET sock, char *msg, int lastErr);

char* serviceName = "Scapa Web Capture Service";

const struct timeval timeout5 = { 5, 0 };
const struct timeval timeout10 = { 10, 0 };
const struct timeval timeout20 = { 20, 0 };
const struct timeval timeout30 = { 30, 0 };

SOCKET webCaptureProxyControlSocket = INVALID_SOCKET;

short zero = 0;
short ack = 0;
short err = -99;

Logger* logger;

int main(int argc, char *argv[]) 
{
	return serve(argv[1], argv[2]);
}

int serve(char *port, char *host)
{
	char* methodDesc = "Web_SniffService";

	WSADATA sock_data;
	WORD version = MAKEWORD(1, 1);
	SOCKADDR_IN sin;

	short requestType;
	int rtrn;

	logger = new Logger();
	logger->Initialise("Scapa_Web_SniffService", logger->GetEnvironmentLogLevel("SCAPA_SNIFFSERVICE_LOGLEVEL", LOG_WARNING));
		
	logger->Log(LOG_DEBUG, 0, methodDesc, "Started");

	if ((rtrn = WSAStartup(version, &sock_data)) == 0)
	{
		SOCKET sock;

		if ((sock = socket(PF_INET, SOCK_STREAM, 0)) != INVALID_SOCKET)
		{
			memset(&sin, 0, sizeof(SOCKADDR_IN));
			sin.sin_port = htons((u_short)atoi(port));
			sin.sin_family = PF_INET;

			//sin.sin_addr.s_addr = inet_addr(host);
			InetPton(PF_INET, host, &sin.sin_addr.s_addr);

			if (connect(sock, (PSOCKADDR)&sin, sizeof(SOCKADDR_IN)) != SOCKET_ERROR)
			{
				BOOL running = TRUE;

				char requestMethodDesc[64];

				while (running)
				{
					logger->Log(LOG_DEBUG, 0, methodDesc, "Waiting for next request...");

					if (RecvData(methodDesc, sock, &requestType, sizeof(short), NULL))
					{
						char* requestTypeName = getRequestType(requestType);
						
						sprintf(requestMethodDesc, "%s[%d:%s]\0", methodDesc, requestType, requestTypeName);

						logger->Log(LOG_DEBUG, 0, requestMethodDesc, "Received request");

						switch (requestType)
						{
							case TERMINATE:
								running = FALSE;
								break;

							case TEST:
								running = test(requestMethodDesc, sock);
								break;

							case START_CAPTURE_PROXY:
								running = startWebProxyServer(requestMethodDesc, sock);
								break;

							case STOP_CAPTURE_PROXY:
								running = stopWebProxyServer(requestMethodDesc, sock);
								break;

							case LOG_TIMER:
								running = logTimer(requestMethodDesc, sock);
								break;

							case GET_WEB_PROXY_PORT:
								running = getWebProxyServerPort(requestMethodDesc, sock);
								break;

							case GET_WEB_PROXY_CAPTURE_LOG_DIR:
								running = getWebProxyServerCaptureLogDir(requestMethodDesc, sock);
								break;

							case ENABLE_INTERNET_PROXY:
								running = enableInternetProxy(requestMethodDesc, sock, TRUE);
								break;

							case DISABLE_INTERNET_PROXY:
								running = enableInternetProxy(requestMethodDesc, sock, FALSE);
								break;

							default:
								logger->Log(LOG_ERROR, 0, requestMethodDesc, "Unrecognised request id: %d", (int)requestType);
								running = FALSE;
						}

						logger->Log(LOG_DEBUG, 0, requestMethodDesc, "Completed request");
					}
					else
					{
						// timed out
						logger->Log(LOG_ERROR, 0, methodDesc, "Timed-out waiting for next request");
						running = FALSE;
					}
				}

				if (webCaptureProxyControlSocket != INVALID_SOCKET)
					stopWebProxyServer(methodDesc, sock);
			}
			else
				logger->Log(LOG_ERROR, WSAGetLastError(), methodDesc, "Failed to connect-back to Collator - socket connect() call failed.");

			closesocket(sock);
		}
		else
			logger->Log(LOG_ERROR, WSAGetLastError(), methodDesc, "Failed to create socket to connect-back to Collator - socket create() call failed.");
	}
	else
		logger->Log(LOG_ERROR, rtrn, methodDesc, "Failed to create socket to connect-back to Collator - WSAStartup() call failed.");

	logger->Log(LOG_DEBUG, 0, methodDesc, "Finished");

	return TRUE;
}

char* getRequestType(short request)
{
	switch (request)
	{
		case TERMINATE:
			return "TERMINATE";

		case TEST:
			return "TEST";

		case START_CAPTURE_PROXY:
			return "START_CAPTURE_PROXY";

		case STOP_CAPTURE_PROXY:
			return "STOP_CAPTURE_PROXY";

		case LOG_TIMER:
			return "LOG_TIMER";

		case GET_WEB_PROXY_PORT:
			return "GET_CAPTURE_PROXY_PORT";
		
		case GET_WEB_PROXY_CAPTURE_LOG_DIR:
			return "GET_CAPTURE_PROXY_CAPTURE_LOG_DIR";

		default:
			return "UNKNOWN";
	}
}

BOOL enableInternetProxy(char* callingMethod, SOCKET sock, BOOL enable)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	BOOL success = TRUE;

	sprintf(methodDesc, "%s.enableInternetProxy(%s)\0", callingMethod, enable?"true":"false");

	// We have to modify registry keys HKEY_CURRENT_USER\Software\Microsoft\Windows\CurrentVersion\Internet Settings\  ProxyEnable and ProxyServer
	// But we are the local system service, so first we have to impersonate the currently active user...

	DWORD sesh = WTSGetActiveConsoleSessionId();	// We probably need to use the Windows toolhelp api 

	// And so on, something like this guy's trying to do...
	// https://social.msdn.microsoft.com/Forums/vstudio/en-US/cef6584d-d05e-4510-a7c2-7ab529c303f9/setting-user-registry-keys-hkcu-from-a-local-system-account-service?forum=vcgeneral

	logger->Log(LOG_DEBUG, 0, methodDesc, "Changing Internet-Settings not yet implemented.");

	free(methodDesc);

	return success;
}

BOOL startWebProxyServer(char* callingMethod, SOCKET sock)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	BOOL success = FALSE;
	SOCKET listener = INVALID_SOCKET;

	char* componentName = NULL;
	char* removees = NULL;
	char* configuration = NULL;

	sprintf(methodDesc, "%s.startWebProxyServer()\0", callingMethod);

	logger->Log(LOG_DEBUG, 0, methodDesc, "Started");

	// 1st - receive the component Name from the Collator
	if (RecvString(methodDesc, "ComponentName", sock, &componentName, &timeout5))
	{
		// 2nd - receive the (hex-encoded) removees list from the Collator
		if (RecvString(methodDesc, "RemoveesList", sock, &removees, &timeout5))
		{
			// 3rd - receive the (hex-encoded xml) configuration string from the Collator
			if (RecvString(methodDesc, "Configuration", sock, &configuration, &timeout5))
			{
				if (webCaptureProxyControlSocket == INVALID_SOCKET)	// Check we don't already have a running Web Capture Proxy
				{
					// 4th - create a server socket
					if ((listener = socket(PF_INET, SOCK_STREAM, 0)) != INVALID_SOCKET)
					{
						SOCKADDR_IN socketAddress;

						logger->Log(LOG_DEBUG, 0, methodDesc, "Listener socket created");

						memset(&socketAddress, 0, sizeof(SOCKADDR_IN));
						socketAddress.sin_port = htons((u_short)0);	// Note the server socket is allowed to bind to any available port number on the OS. We're not imposing any hardcoded port numbers here.
						socketAddress.sin_family = PF_INET;

						if (bind(listener, (PSOCKADDR)&socketAddress, sizeof(SOCKADDR_IN)) != SOCKET_ERROR)
						{
							// 5th - once bound, get the allocated port number of the server socket
							int sockNameLen = sizeof(SOCKADDR_IN);

							if (getsockname(listener, (PSOCKADDR)&socketAddress, &sockNameLen) != SOCKET_ERROR)
							{
								int listenerPort = (int)ntohs(socketAddress.sin_port);

								logger->Log(LOG_DEBUG, 0, methodDesc, "Listener Socket Port = %d\0", listenerPort);

								// 6th - start the server socket listening
								if (listen(listener, 1) != SOCKET_ERROR)
								{
									char* captureProxyLaunchCommand = NULL;

									// 7th - launch the WebProxyServer jvm
									if (createJavaCommand(methodDesc, sock, &captureProxyLaunchCommand, listenerPort, componentName, removees, configuration))
									{
										if (launchProcess(methodDesc, sock, captureProxyLaunchCommand))
										{
											fd_set fd;
											int ready = 0;

											FD_ZERO(&fd);
											FD_SET(listener, &fd);

											logger->Log(LOG_DEBUG, 0, methodDesc, "Web Capture Proxy Launched - Waiting (up to 20 seconds) for it to connect-back to port %d...", listenerPort);

											// 8th - wait for the WebProxyServer to connect-back to the server socket
											if ((ready = select(0, &fd, NULL, NULL, &timeout20)) == 1)
											{
												if ((webCaptureProxyControlSocket = accept(listener, NULL, NULL)) != INVALID_SOCKET)
												{
													//if (setsockopt(webCaptureProxyControlSocket, IPPROTO_TCP, TCP_NODELAY, (char *)&enable, sizeof(int)) != SOCKET_ERROR) // enable Nagle algorithm

													logger->Log(LOG_DEBUG, 0, methodDesc, "Succeeded - WebProxyServer connected-back - WebProxyServer is up and harnessed");

													success = SendData(methodDesc, sock, &ack, sizeof(short)); // Send the ack
												}
												else
													handleError(methodDesc, sock, "Socket connection to WebProxyServer failed - WSA accept() failed", WSAGetLastError());
											}
											else if (ready == 0)
												handleError(methodDesc, sock, "Timed-out waiting for WebProxyServer to connect-back", 0);
											else
												handleError(methodDesc, sock, "Socket connection to WebProxyServer failed - WSA select() failed", WSAGetLastError());
										}
									}
									free(captureProxyLaunchCommand);
								}
								else
									handleError(methodDesc, sock, "Failed to listen on WebProxyServer control socket - WSA listen() failed", WSAGetLastError());
							}
							else
								handleError(methodDesc, sock, "Failed to query port number of WebProxyServer control socket - WSA getsockname() failed", WSAGetLastError());

							closesocket(listener);
						}
						else
							handleError(methodDesc, sock, "Failed to bind WebProxyServer control socket - WSA bind() failed", WSAGetLastError());
					}
					else
						handleError(methodDesc, sock, "Failed to create WebProxyServer control socket - WSA socket() failed", WSAGetLastError());
				}
				else
					handleError(methodDesc, sock, "Failed to create WebProxyServer control socket - WebProxyServer control socket already exists", 0);

				free(configuration);
			}
			free(removees);
		}
		free(componentName);
	}

	free(methodDesc);

	return success;
}

BOOL stopWebProxyServer(char* callingMethod, SOCKET sock)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	BOOL success = TRUE;

	sprintf(methodDesc, "%s.stopWebProxyServer()\0", callingMethod);

	if (webCaptureProxyControlSocket != INVALID_SOCKET)
	{
		short stop = 0;
		
		if ((success = SendData(methodDesc, webCaptureProxyControlSocket, &stop, sizeof(short))))
		{
			short ack = 0;

			logger->Log(LOG_DEBUG, 0, methodDesc, "Sent WebProxyServer termination request - Waiting for response...");

			if ((success = RecvData(methodDesc, webCaptureProxyControlSocket, &ack, sizeof(short), &timeout30)))
			{
				logger->Log(LOG_DEBUG, 0, methodDesc, "Received termination confirmation response from WebProxyServer");

				if ((success = SendData(methodDesc, sock, &ack, sizeof(short))))
					logger->Log(LOG_DEBUG, 0, methodDesc, "Sent WebProxyServer terminated ack to Collator");
			}
		}

		//closesocket(webCaptureProxyControlSocket);
		webCaptureProxyControlSocket = INVALID_SOCKET;
	}
	else
		logger->Log(LOG_INFO, 0, methodDesc, "Nothing to do - WebProxyServer is not running/harnessed!");

	free(methodDesc);

	return success;
}

BOOL test(char* callingMethod, SOCKET sock)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	BOOL success = FALSE;
	sprintf(methodDesc, "%s.test()\0", callingMethod);
	success = SendData(methodDesc, sock, &ack, sizeof(short));
	logger->Log(LOG_DEBUG, 0, methodDesc, "Sent ack");
	free(methodDesc);
	return success;
}

BOOL getWebProxyServerPort(char* callingMethod, SOCKET sock)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));

	BOOL success = false;

	sprintf(methodDesc, "%s.getWebProxyServerPort()\0", callingMethod);

	if (webCaptureProxyControlSocket != INVALID_SOCKET)
	{
		short getPort = 2;
		int port = 0;

		if (SendData(methodDesc, webCaptureProxyControlSocket, &getPort, sizeof(short)))
		{
			logger->Log(LOG_DEBUG, 0, methodDesc, "Sent WebProxyServer getPort request - Waiting for response...");

			if (RecvData(methodDesc, webCaptureProxyControlSocket, &port, sizeof(int), &timeout5))
			{
				logger->Log(LOG_DEBUG, 0, methodDesc, "Received getPort response from WebProxyServer - Port:%d", port);

				if (SendData(methodDesc, sock, &port, sizeof(int)))
				{
					logger->Log(LOG_DEBUG, 0, methodDesc, "Sent WebProxyServer Port (%d) to Collator", port);

					success = TRUE;
				}
			}
		}
	}
	else
		logger->Log(LOG_DEBUG, 0, methodDesc, "Nothing to do - WebProxyServer is not running/harnessed!");

	free(methodDesc);

	return success;
}

BOOL getWebProxyServerCaptureLogDir(char* callingMethod, SOCKET sock)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 48));
	BOOL success = FALSE;

	sprintf(methodDesc, "%s.getWebProxyServerCaptureLogDir()\0", callingMethod);

	if (webCaptureProxyControlSocket != INVALID_SOCKET)
	{
		short getLogDir = 3;

		if (SendData(methodDesc, webCaptureProxyControlSocket, &getLogDir, sizeof(short)))
		{
			char* logDir = NULL;

			logger->Log(LOG_DEBUG, 0, methodDesc, "Sent WebProxyServer getCaptureLogDir request - Waiting for response...");

			if (RecvString(methodDesc, "CaptureLogDir", webCaptureProxyControlSocket, &logDir, &timeout5))
			{
				short len = (short)(strlen(logDir) + 1);

				SendData(methodDesc, sock, &len, sizeof(short));

				if (len > 0)
					SendData(methodDesc, sock, logDir, len - 1);

				logger->Log(LOG_DEBUG, 0, methodDesc, "Sent WebProxyServer capture log dir (%s) to Collator", logDir);

				success = TRUE;
			}

			free(logDir);
		}
	}
	else
		logger->Log(LOG_DEBUG, 0, methodDesc, "Nothing to do - WebProxyServer is not running/harnessed!");

	free(methodDesc);

	return success;
}

BOOL logTimer(char* callingMethod, SOCKET socket)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	BOOL success = FALSE;
	char* methodName = NULL;
	
	sprintf(methodDesc, "%s.logTimer()\0", callingMethod);

	if (RecvString(methodDesc, "TimerMethod", socket, &methodName, &timeout5))
	{
		char* timerName = NULL;

		if (RecvString(methodDesc, "TimerName", socket, &timerName, &timeout5))
		{
			logger->Log(LOG_DEBUG, 0, methodDesc, "%s '%s'", methodName, timerName);

			if (webCaptureProxyControlSocket != INVALID_SOCKET)
			{
				short timer = 1;

				if (SendData(methodDesc, webCaptureProxyControlSocket, &timer, sizeof(short)))
				{
					if (SendString(methodDesc, "TimerMethod", webCaptureProxyControlSocket, methodName))
					{
						if (SendString(methodDesc, "TimerName", webCaptureProxyControlSocket, timerName))
						{
							short tmp;

							logger->Log(LOG_DEBUG, 0, methodDesc, "Sent WebProxyServer %s '%s' request - Waiting (up to 10 seconds) for ack...", methodName, timerName);

							if (RecvData(methodDesc, webCaptureProxyControlSocket, &tmp, sizeof(short), &timeout10))
							{
								logger->Log(LOG_DEBUG, 0, methodDesc, "Received timer request ack from WebProxyServer");

								success = SendData(methodDesc, socket, &ack, sizeof(short));
							}
						}
					}
				}
			}
			else
			{
				logger->Log(LOG_DEBUG, 0, methodDesc, "Nothing to do - WebProxyServer is not running/harnessed!");

				success = SendData(methodDesc, socket, &ack, sizeof(short));
			}
		}

		free(timerName);
	}

	free(methodName);

	free(methodDesc);
	
	return success;
}

BOOL createJavaCommand(char* callingMethod, SOCKET sock, char ** command, int listenerPort, char* componentName, char* removees, char* configuration)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	BOOL valid = FALSE;
	char installDir[MAX_PATH];		//"C:\\Program Files (x86)\\Scapa Platform\\";
	char rootDir[MAX_PATH];
	char jvmPath[MAX_PATH];

	sprintf(methodDesc, "%s.createJavaCommand()\0", callingMethod);

	memset(installDir, 0, MAX_PATH);
	memset(jvmPath, 0, MAX_PATH);

	if (GetEnvironmentVariable("SCAPA_INST", installDir, sizeof(installDir)))
	{
		if (GetEnvironmentVariable("SCAPA_ROOT", rootDir, sizeof(rootDir)))
		{
			if (GetEnvironmentVariable("SCAPA_JRE_7_HOME", jvmPath, sizeof(jvmPath)))
			{
				const int scapaPluginsCount = 12;

				char encoding[] = "-Dfile.encoding=Cp1252";

				char eclipsePluginsDir[] = "eclipse\\plugins\\";

				char scapatoolsDir[] = "scapatools\\";

				char mainClass[] = "com.scapatech.web.collator.proxy.WebProxyServerController";

				char* classpathPlugins[scapaPluginsCount];	

				BOOL classpathOK = TRUE;

				int size = 0;
				int i = 0;

				BOOL dev = FALSE;	// Set to TRUE to put the SCAPA_DEV workspace plugins on the WebProxyServer classpath, as opposed to the installed plugins.
				char *devWorkspace = NULL;

				if (dev)
				{
					devWorkspace = (char*)malloc(sizeof(char) * MAX_PATH);
					memset(devWorkspace, 0, MAX_PATH);

					if (!GetEnvironmentVariable("SCAPA_DEV", devWorkspace, MAX_PATH))
						sprintf(devWorkspace, "C:\\Users\\NeilS_000\\Desktop\\TPP\\Workspace\0");
				}

				*command = (char*)realloc(*command, sizeof(char) * 16);

				for (i=0; i<scapaPluginsCount; i++)
					classpathPlugins[i] = (char*)malloc(sizeof(char) * 96);

				if (devWorkspace)
				{
					sprintf(classpathPlugins[0], "com.scapatech.utils\\runtime\\utils.jar\0");
					sprintf(classpathPlugins[1], "com.scapatech.sdom\\runtime\\sdom.jar\0");
					sprintf(classpathPlugins[2], "com.scapatech.sdom\\runtime\\comsunxml.jar\0");
					sprintf(classpathPlugins[3], "com.scapatech.ui\\scapaui.jar\0");
					sprintf(classpathPlugins[4], "com.scapatech.testeditor\\runtime\\testeditor.jar\0");
					sprintf(classpathPlugins[5], "com.scapatech.testeditor\\applications\\com.scapatech.generic.web\\web.jar\0");
					sprintf(classpathPlugins[6], "com.scapatech.controller\\runtime\\controller.jar\0");	
					sprintf(classpathPlugins[7], "com.scapatech.hyades.core\\runtime\\bcpkix-jdk18on-172.jar\0");
					sprintf(classpathPlugins[8], "com.scapatech.hyades.core\\runtime\\bcprov-jdk18on-172.jar\0"); 
					sprintf(classpathPlugins[9], "com.scapatech.hyades.core\\runtime\\bcprov-ext-jdk18on-172.jar\0");
					sprintf(classpathPlugins[10], "com.scapatech.hyades.core\\runtime\\bctls-jdk18on-172.jar\0");
					sprintf(classpathPlugins[11], "com.scapatech.hyades.core\\runtime\\bcutil-jdk18on-172.jar\0");
				}
				else
				{
					char* core = strstr(rootDir, "com.scapatech.hyades.core");
					int ver1, ver2, ver3;

					if ((classpathOK = core && (sscanf(core, "com.scapatech.hyades.core_%d.%d.%d\\", &ver1, &ver2, &ver3) == 3)))
					{
						sprintf(classpathPlugins[0], "com.scapatech.utils_%d.%d.%d\\runtime\\utils.jar\0", ver1, ver2, ver3);
						sprintf(classpathPlugins[1], "com.scapatech.sdom_%d.%d.%d\\runtime\\sdom.jar\0", ver1, ver2, ver3);
						sprintf(classpathPlugins[2], "com.scapatech.sdom_%d.%d.%d\\runtime\\comsunxml.jar\0", ver1, ver2, ver3);
						sprintf(classpathPlugins[3], "com.scapatech.ui_%d.%d.%d\\scapaui.jar\0", ver1, ver2, ver3);
						sprintf(classpathPlugins[4], "com.scapatech.testeditor_%d.%d.%d\\runtime\\testeditor.jar\0", ver1, ver2, ver3);
						sprintf(classpathPlugins[5], "com.scapatech.testeditor_%d.%d.%d\\applications\\com.scapatech.generic.web\\web.jar\0", ver1, ver2, ver3);
						sprintf(classpathPlugins[6], "com.scapatech.controller_%d.%d.%d\\runtime\\controller.jar\0", ver1, ver2, ver3);
						sprintf(classpathPlugins[7], "com.scapatech.hyades.core_%d.%d.%d\\runtime\\bcpkix-jdk18on-172.jar\0", ver1, ver2, ver3);
						sprintf(classpathPlugins[8], "com.scapatech.hyades.core_%d.%d.%d\\runtime\\bcprov-jdk18on-172.jar\0", ver1, ver2, ver3);
						sprintf(classpathPlugins[9], "com.scapatech.hyades.core_%d.%d.%d\\runtime\\bcprov-ext-jdk18on-172.jar\0", ver1, ver2, ver3);
						sprintf(classpathPlugins[10], "com.scapatech.hyades.core_%d.%d.%d\\runtime\\bctls-jdk18on-172.jar\0", ver1, ver2, ver3);
						sprintf(classpathPlugins[11], "com.scapatech.hyades.core_%d.%d.%d\\runtime\\bcutil-jdk18on-172.jar\0", ver1, ver2, ver3);
					}
				}

				if (classpathOK)
				{
					// Work out the size of the command line
					size = strlen(installDir) + strlen(jvmPath) + strlen(encoding) + strlen("-classpath") + strlen(mainClass) + strlen(componentName) + strlen(removees) + strlen(configuration) + 128;

					for (i = 0; i < scapaPluginsCount; i++)
						if (devWorkspace)
							size += strlen(devWorkspace) + strlen(classpathPlugins[i]) + 2;
						else
							size += strlen(installDir) + strlen(scapatoolsDir) + strlen(eclipsePluginsDir) + strlen(classpathPlugins[i]) + 1;

					// Create the command line		
					*command = (char*)realloc(*command, sizeof(char) * size);
					sprintf(*command, "\"%s\\bin\\javaw.exe\" %s -classpath \"\0", jvmPath, encoding);

					for (i = 0; i < scapaPluginsCount; i++)
						if (devWorkspace)
							sprintf(*command, "%s%s%s\\%s\0", *command, i == 0 ? "" : ";", devWorkspace, classpathPlugins[i]);
						else
							sprintf(*command, "%s%s%s%s%s%s\0", *command, i == 0 ? "" : ";", installDir, scapatoolsDir, eclipsePluginsDir, classpathPlugins[i]);

					sprintf(*command, "%s\" %s %d \"%s\" %s %s\0", *command, mainClass, listenerPort, componentName, removees, configuration);

					if (dev)
						free(devWorkspace);

					valid = TRUE;
				}
				else
					handleError(methodDesc, sock, "Unable to construct JVM classpath (failed to parse Scapa version number from SCAPA_ROOT environment variable).", 0);

				for (i = 0; i < scapaPluginsCount; i++)
					free(classpathPlugins[i]);
			}
			else
				handleError(methodDesc, sock, "Scapa java 7 directory not found (environment variable: 'SCAPA_JRE_7_HOME' not found).", 0);
		}
		else
			handleError(methodDesc, sock, "Scapa root directory not found (environment variable: 'SCAPA_ROOT' not found).", 0);
	}
	else
		handleError(methodDesc, sock, "Scapa install directory not found (environment variable: 'SCAPA_INST' not found).", 0);

	free(methodDesc);

	return valid;
}

BOOL launchProcess(char* callingMethod, SOCKET sock, char* cmd)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	BOOL success = FALSE;
	PROCESS_INFORMATION processInfo;
	STARTUPINFO startupInfo;
	char *errMsg = NULL;

	sprintf(methodDesc, "%s.launchProcess()\0", callingMethod);

	memset(&startupInfo, 0, sizeof(startupInfo));
	startupInfo.cb = sizeof(startupInfo);

	if (CreateProcess(NULL, cmd, NULL, NULL, TRUE, CREATE_DEFAULT_ERROR_MODE, NULL, NULL, &startupInfo, &processInfo))
	{
		if (processInfo.hProcess != NULL)
		{
			success = TRUE;

			CloseHandle(processInfo.hProcess);
			CloseHandle(processInfo.hThread);

			logger->Log(LOG_DEBUG, GetLastError(), methodDesc, "Command process launched successfully - Command:[%s]", cmd);
		}
		else
		{
			errMsg = (char*)malloc(sizeof(char) * (strlen(cmd) + 96));
			sprintf(errMsg, "System CreateProcess() returned NULL process handle for Command:[%s]\0", cmd);
			handleError(methodDesc, sock, errMsg, 0);
		}
	}
	else
	{
		errMsg = (char*)malloc(sizeof(char) * (strlen(cmd) + 64));
		sprintf(errMsg, "System CreateProcess() failed for Command:[%s]\0", cmd);
		handleError(methodDesc, sock, errMsg, WSAGetLastError());
	}

	free(errMsg);

	free(methodDesc);

	return success;
}

/**
* Send data on a socket
*/
BOOL SendData(char* callingMethod, SOCKET socket, void *buf, int nob)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));

	BOOL success = TRUE;

	const struct timeval timeout = { 5, 0 };
	
	fd_set fd = { 1, socket };

	int total, sent, ready;

	sprintf(methodDesc, "%s.SendData()\0", callingMethod);

	for (total = 0, sent = 0; total < nob && success;)
	{
		if ((success = (ready = select(0, NULL, &fd, NULL, &timeout)) == 1))
		{
			if ((sent = send(socket, (const char *)buf + total, (nob - total), 0)) != SOCKET_ERROR)
			{
				if (sent > 0)
					total += sent;
			}
			else
			{
				logger->Log(LOG_ERROR, WSAGetLastError(), methodDesc, "SendData failed - socket send() call failed");

				success = FALSE;
			}
		}
		else
		{
			if (ready == SOCKET_ERROR)
				logger->Log(LOG_ERROR, WSAGetLastError(), methodDesc, "SendData failed - socket select() call failed");
			else
				logger->Log(LOG_ERROR, 0, methodDesc, "SendData failed - socket select() call returned %d. Only a value of 1 is valid", ready);
		}
	}

	free(methodDesc);

	return success;
}

/**
* Receive data on a socket
*/
BOOL RecvData(char* callingMethod, SOCKET socket, void *buf, int nob, const struct timeval *timeout)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));

	BOOL success = TRUE;

	fd_set fd = { 1, socket };

	int total, read, ready;

	sprintf(methodDesc, "%s.RecvData()\0", callingMethod);

	for (total = 0, read = 0; total < nob && success;)
	{
		if ((success = (ready = select(0, &fd, NULL, NULL, timeout)) == 1))
		{
			if ((read = recv(socket, (char *)buf + total, (nob - total), 0)) != SOCKET_ERROR)
			{
				if (read > 0)
					total += read;
			}
			else
			{
				logger->Log(LOG_ERROR, WSAGetLastError(), methodDesc, "RecvData failed - socket recv() call failed");

				success = FALSE;
			}
		}
		else
		{
			if (ready == SOCKET_ERROR)
				logger->Log(LOG_ERROR, WSAGetLastError(), methodDesc, "RecvData failed - socket select() call failed");
			else
				logger->Log(LOG_ERROR, 0, methodDesc, "RecvData failed - socket select() call returned %d. Only a value of 1 is valid", ready);
		}
	}

	free(methodDesc);

	return success;
}

BOOL RecvString(char* callingMethod, char* stringDesc, SOCKET socket, char** str, const struct timeval *timeout)
{
	BOOL success = FALSE;
	short len;

	if ((success = RecvData(callingMethod, socket, &len, sizeof(short), timeout)))
	{
		logger->Log(LOG_DEBUG, 0, callingMethod, "Received %s Length: %d", stringDesc, (int)len);

		*str = (char*)realloc(*str, sizeof(char) * (len + 1));

		memset(*str, 0, len + 1);

		if ((success = RecvData(callingMethod, socket, *str, len, timeout)))
			logger->Log(LOG_DEBUG, 0, callingMethod, "Received %s: '%s'", stringDesc, *str);
	}

	return success;
}

BOOL SendString(char* callingMethod, char* stringDesc, SOCKET socket, char* str)
{
	BOOL success = FALSE;
	short len = (short)(strlen(str) + 1);

	if ((success = SendData(callingMethod, socket, &len, sizeof(short))))
	{
		logger->Log(LOG_DEBUG, 0, callingMethod, "Sent %s Length: %d", stringDesc, (int)len);

		if ((success = SendData(callingMethod, socket, str, len)))
			logger->Log(LOG_DEBUG, 0, callingMethod, "Sent %s: '%s'", stringDesc, str);
	}

	return success;

}

BOOL handleError(char* callingMethod, SOCKET sock, char *msg, int lastErr)
{
	BOOL success = FALSE;
	short ERR_CODE = -99;
	char* sentMsg = NULL;
	LPTSTR lpMsgBuf = NULL;

	logger->Log(LOG_ERROR, lastErr, callingMethod, msg);

	if (lastErr == 0)
	{
		sentMsg = (char*)malloc(sizeof(char) * (strlen(msg) + 1));

		sprintf(sentMsg, "%s\0", msg);
	}
	else
	{
		if (FormatMessage(FORMAT_MESSAGE_ALLOCATE_BUFFER | FORMAT_MESSAGE_FROM_SYSTEM | FORMAT_MESSAGE_IGNORE_INSERTS, NULL, lastErr, MAKELANGID(LANG_NEUTRAL, SUBLANG_DEFAULT), (LPTSTR)&lpMsgBuf, 0, NULL))
		{
			char* trimmedErrorMsg = NULL;

			logger->Trim(lpMsgBuf, &trimmedErrorMsg);

			LocalFree(lpMsgBuf);

			sentMsg = (char*)malloc(sizeof(char) * (strlen(msg) + strlen(trimmedErrorMsg) + 48));

			sprintf(sentMsg, "%s - Last Error: %d - %s\0", msg, lastErr, trimmedErrorMsg);

			free(trimmedErrorMsg);
		}
		else
		{
			sentMsg = (char*)malloc(sizeof(char) * (strlen(msg) + 96));

			sprintf(sentMsg, "%s - Last Error: %d - No further error message available\0", msg, lastErr);
		}
	}

	if (SendData(callingMethod, sock, &ERR_CODE, sizeof(short)))
	{
		short size = (short)strlen(sentMsg) + 1;

		if (SendData(callingMethod, sock, &size, sizeof(short)))
			success = SendData(callingMethod, sock, sentMsg, (int)size - 1);
	}

	free(sentMsg);

	return success;
}
