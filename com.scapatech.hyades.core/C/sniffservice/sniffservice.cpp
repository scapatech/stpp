#include <windows.h>
#include <stdio.h>
#include <stdlib.h>
#include <aclapi.h>
#include "sniffservice.h"

SniffService* SniffService::pThis = NULL;
const struct timeval timeout = {3,0};

/**
 * main
 */
int main(int argc, char* argv[])
{
	HKEY hkScapa;

    SniffService service;

    if (argc > 1)
	{	
		if (_stricmp(argv[1], "-i") == 0) // Request to install.
		{
			char port[6];
			
			memset(port, 0, 6);

			if (argc == 3)
			{
				memcpy(port, argv[2], strlen(argv[2]));
			}
			else
			{
				memcpy(port, PORT, strlen(PORT));
			}

			if (RegOpenKeyEx(HKEY_LOCAL_MACHINE, "SOFTWARE\\Scapa Express", 0, KEY_WRITE, &hkScapa) != ERROR_SUCCESS)
			{
				printf("%s could not open registry key HKLM\\Software\\Scapa Express\n", NAME);
				return FALSE;
			}
			
			if (RegSetValueEx(hkScapa, "CapturePort", 0, REG_SZ, (const unsigned char *)port, strlen(port) + 1) != ERROR_SUCCESS)
			{
				printf("%s could not set registry value HKLM\\Software\\Scapa Express\\CapturePort\n", NAME);
				return FALSE;
			}		

			if (service.IsInstalled()) 
			{
				printf("%s is already installed\n", NAME);
			}
			else
			{
				if (service.Install()) 
				{
					printf("%s installed\n", NAME);
				}
				else 
				{
					printf("%s failed to install. Error %d\n", NAME, GetLastError());
				}
			}
		}
		else if (_stricmp(argv[1], "-u") == 0) // Request to uninstall.
		{
			if (!service.IsInstalled()) 
			{
				printf("%s is not installed\n", NAME);
			}
			else 
			{
				if (service.Uninstall()) 
				{
					printf("%s removed.\n", NAME);
				}
				else 
				{
					printf("Could not remove %s. Error %d\n", NAME, GetLastError());
				}
			}
		}
	}
	else // Request to Run
	{
        service.StartService();
    }

    return service.status.dwWin32ExitCode;
}

/**
 * Constructor
 */
SniffService::SniffService()
{
    pThis = this;
    
	strncpy(name, NAME, sizeof(name)-1);

	eventSource = NULL;

    // set up the initial service status 
    serviceStatus = NULL;
    status.dwServiceType = SERVICE_WIN32_OWN_PROCESS;
    status.dwCurrentState = SERVICE_STOPPED;
    status.dwControlsAccepted = SERVICE_ACCEPT_STOP;
    status.dwWin32ExitCode = 0;
    status.dwServiceSpecificExitCode = 0;
    status.dwCheckPoint = 0;
    status.dwWaitHint = 0;
    running = FALSE;
}

/**
 * DeConstructor
 */
SniffService::~SniffService()
{
    if (eventSource) 
	{
        ::DeregisterEventSource(eventSource);
    }
}

/**
 * Test if the service is currently installed
 */
BOOL SniffService::IsInstalled()
{
    BOOL bResult = FALSE;
    SC_HANDLE hSCM, hService;
    
	if (hSCM = ::OpenSCManager(NULL, NULL, SC_MANAGER_ALL_ACCESS))
	{
        if (hService = ::OpenService(hSCM, name, SERVICE_QUERY_CONFIG)) 
		{
            bResult = TRUE;
            ::CloseServiceHandle(hService);
        }

        ::CloseServiceHandle(hSCM);
    }
    
    return bResult;
}

/**
 * Install the service
 */
BOOL SniffService::Install()
{
	BOOL installed = FALSE;
	SC_HANDLE hSCM, hService;
	char szFilePath[_MAX_PATH];	
	char szKey[256];
	HKEY hKey;
	char errMsg[1024];
	LONG rtrn;
	
	// Open Service Control Manager
    if (hSCM = ::OpenSCManager(NULL, NULL, SC_MANAGER_ALL_ACCESS))
	{
		// Get path to executable
		::GetModuleFileName(NULL, szFilePath, sizeof(szFilePath));

		if (strlen(szFilePath) > 0)
		{
			// Create the service
			if (hService = ::CreateService(hSCM, name, name, SERVICE_ALL_ACCESS, SERVICE_WIN32_OWN_PROCESS, SERVICE_AUTO_START, SERVICE_ERROR_NORMAL, szFilePath, NULL, NULL, NULL, NULL, NULL)) 
			{
				// Specify registry log file name
				sprintf(szKey, "SYSTEM\\CurrentControlSet\\Services\\EventLog\\Application\\%s", name);

				// Create log file name in registry
				if ((rtrn = ::RegCreateKey(HKEY_LOCAL_MACHINE, szKey, &hKey)) == ERROR_SUCCESS) 
				{
					// Write full message resource file path to registry as EventMessageFile for the service
					if ((rtrn = ::RegSetValueEx(hKey, "EventMessageFile", 0, REG_EXPAND_SZ, (CONST BYTE*)szFilePath, strlen(szFilePath) + 1)) == ERROR_SUCCESS)
					{	
						// Specify supported event types
						DWORD dwData = EVENTLOG_ERROR_TYPE | EVENTLOG_WARNING_TYPE | EVENTLOG_INFORMATION_TYPE;
						
						// Write supported event types to registry
						if ((rtrn = ::RegSetValueEx(hKey, "TypesSupported", 0, REG_DWORD, (CONST BYTE*)&dwData, sizeof(DWORD))) == ERROR_SUCCESS)
						{
							// Create event in application event log to record successfull installation
							LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_INSTALLED, name);

							installed = true;

							::StartService(hService, 0, NULL);
						}
						else
						{
							sprintf(errMsg, "%s failed to install. Could not set supported event typed in registry. Call RegSetValueEx failed with return code [%d]", name, rtrn);
						}
					}
					else
					{
						sprintf(errMsg, "%s failed to install. Could not set EventMessageFile in registry. Call RegSetValueEx failed with return code [%d]", name, rtrn);
					}
					::RegCloseKey(hKey);
				}
				else
				{
					sprintf(errMsg, "%s failed to install. Could not create log-file key in registry. Call RegCreateKey failed with return code [%d]", name, rtrn);
				}

				::CloseServiceHandle(hService);
			}
			else
			{
				sprintf(errMsg, "%s failed to install. Could not create service. Call CreateService failed with return code [%d]", name, GetLastError());
			}
		}
		else
		{
			sprintf(errMsg, "%s failed to install. Could not get path to executable. Call GetModuleFileName failed with return code [%d]", name, GetLastError());
		}

		::CloseServiceHandle(hSCM);
	}
	else
	{
		sprintf(errMsg, "%s failed to install. Could not open Service Control Manager. Call OpenSCManager failed with return code [%d]", name, GetLastError());
	}

	if (!installed)
	{
		// tidy up after ourselves
		::DeleteService(hService);

		printf(errMsg);
	}

    return installed;
}

BOOL SniffService::Uninstall()
{
    SC_HANDLE hSCM, hService;
	BOOL result = FALSE;

	//LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "Uninstall");

    // Open the Service Control Manager
	if (hSCM = ::OpenSCManager(NULL, NULL, SC_MANAGER_ALL_ACCESS))
	{
		if (hService = ::OpenService(hSCM, name, SERVICE_ALL_ACCESS)) 
		{
			BOOL serviceStopped = ::ControlService(hService, SERVICE_CONTROL_STOP, &status);

			if (!serviceStopped)
			{
				DWORD errCode = GetLastError();

				if (errCode == ERROR_SERVICE_NOT_ACTIVE)
				{
					serviceStopped = TRUE;
				}
				else
				{
					switch (errCode)
					{
						case ERROR_ACCESS_DENIED:
							printf("The specified handle was not opened with the necessary access.\n");
							break;
						case ERROR_DEPENDENT_SERVICES_RUNNING:
							printf("The service cannot be stopped because other running services are dependent on it.\n");
							break;
						case ERROR_INVALID_HANDLE:
							printf("The specified handle was not obtained using CreateService or OpenService, or the handle is no longer valid.\n");
							break;
						case ERROR_INVALID_PARAMETER:
							printf("The requested control code is undefined.\n");
							break;
						case ERROR_INVALID_SERVICE_CONTROL:
							printf("The requested control code is not valid, or it is unacceptable to the service.\n");
							break;
						case ERROR_SERVICE_CANNOT_ACCEPT_CTRL:
							printf("The requested control code cannot be sent to the service because the state of the service is SERVICE_STOPPED, SERVICE_START_PENDING, or SERVICE_STOP_PENDING.\n");
							break;
						case ERROR_SERVICE_REQUEST_TIMEOUT:
							printf("The process for the service was started, but it did not call StartServiceCtrlDispatcher, or the thread that called StartServiceCtrlDispatcher may be blocked in a control handler function.\n");
							break;
						case ERROR_SHUTDOWN_IN_PROGRESS:
							printf("SHUTDOWN_IN_PROGRESS\n");
							break;
						default:
							printf("Oh dear");
					}		
				}
			}

			if (serviceStopped)
			{
				if (::DeleteService(hService)) 
				{
					LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_REMOVED, name);
					
					result = TRUE;
				}
				else 
				{
					LogEvent(EVENTLOG_ERROR_TYPE, EVMSG_NOTREMOVED, name);
				}
			}
			::CloseServiceHandle(hService);
		}
		::CloseServiceHandle(hSCM);
	}

	return result;
}

/**
 * This function makes an entry into the application event log
 */
void SniffService::LogEvent(WORD wType, DWORD dwID, const char* pszS1, const char* pszS2, const char* pszS3)
{
    const char* ps[3];
    ps[0] = pszS1;
    ps[1] = pszS2;
    ps[2] = pszS3;

    int iStr = 0;
    for (int i = 0; i < 3; i++) 
	{
        if (ps[i] != NULL) iStr++;
    }
        
    if (!eventSource) 
	{
        eventSource = ::RegisterEventSource(NULL, name);
    }

    if (eventSource)
	{
		::ReportEvent(eventSource, wType, 0, dwID, NULL, iStr, 0, ps, NULL);
    }
}

/**
 * Start Service
 */
BOOL SniffService::StartService()
{
    SERVICE_TABLE_ENTRY st[] = {{name, ServiceMain}, {NULL, NULL}};

	//LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "StartService");

    return ::StartServiceCtrlDispatcher(st);
}

/**
 * Static member function (callback)
 */
void SniffService::ServiceMain(DWORD dwArgc, LPTSTR* lpszArgv)
{
    // Get a pointer to the C++ object
    SniffService* pService = pThis;

	//pService->LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "ServiceMain");

	// Register the control request handler
    pService->status.dwCurrentState = SERVICE_START_PENDING;
    pService->serviceStatus = RegisterServiceCtrlHandler(pService->name, Handler);
    
	if (pService->serviceStatus == NULL) 
	{
        pService->LogEvent(EVENTLOG_ERROR_TYPE, EVMSG_CTRLHANDLERNOTINSTALLED);
        return;
    }

    // Start the initialisation
    if (pService->Initialize()) 
	{
        // Do the real work. 
        // When the Run function returns, the service has stopped.
        pService->running = TRUE;
        pService->status.dwWin32ExitCode = 0;
        pService->status.dwCheckPoint = 0;
        pService->status.dwWaitHint = 0;
        pService->Run();
    }

    // Tell the service manager we are stopped
    pService->SetStatus(SERVICE_STOPPED);
}

void SniffService::SetStatus(DWORD dwState)
{
    status.dwCurrentState = dwState;
    ::SetServiceStatus(serviceStatus, &status);
}

/**
 * Service initialization
 */
BOOL SniffService::Initialize()
{
    // Start the initialization
    SetStatus(SERVICE_START_PENDING);
    
    // Perform the actual initialization
    BOOL result = OnInit(); 
    
    // Set final state
    status.dwWin32ExitCode = GetLastError();
    status.dwCheckPoint = 0;
    status.dwWaitHint = 0;
    
	if (!result) 
	{
        LogEvent(EVENTLOG_ERROR_TYPE, EVMSG_FAILEDINIT);
        SetStatus(SERVICE_STOPPED);
        return FALSE;    
    }
    
    //LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "Initialize");
    SetStatus(SERVICE_RUNNING);

    return TRUE;
}

BOOL SniffService::CreateSecurityThing(PSECURITY security)
{
	SID_IDENTIFIER_AUTHORITY SIDAuthWorld = SECURITY_WORLD_SID_AUTHORITY;
	char errCode[16];

	// Create a well-known SID for the Everyone group.
	if(AllocateAndInitializeSid(&SIDAuthWorld, 1, SECURITY_WORLD_RID, 0, 0, 0, 0, 0, 0, 0, &security->pEveryoneSID))
	{
		if ((security->pSD = (PSECURITY_DESCRIPTOR) LocalAlloc(LPTR, SECURITY_DESCRIPTOR_MIN_LENGTH)) != NULL) 
		{
			// Initialize a security descriptor.  
			if (InitializeSecurityDescriptor(security->pSD, SECURITY_DESCRIPTOR_REVISION))
			{
				// Add a null DACL to the security descriptor (i.e. allow everyone access)
				if (SetSecurityDescriptorDacl(security->pSD, TRUE, (PACL)NULL, FALSE))
				{
					// Initialize a security attributes structure.
					security->sa.nLength = sizeof(SECURITY_ATTRIBUTES);
					security->sa.lpSecurityDescriptor = security->pSD;
					security->sa.bInheritHandle = TRUE;

					return TRUE;
				}
				else
				{
					sprintf(errCode, "%d", GetLastError());
					LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_SECURITY, "SetSecurityDescriptionDacl", errCode);
				}
			}
			else
			{
				sprintf(errCode, "%d", GetLastError());
				LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_SECURITY, "InitializeSecurityDescriptor", errCode);
			}
			
			LocalFree(security->pSD);
		}
		else
		{
			sprintf(errCode, "%d", GetLastError());
			LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_SECURITY, "LocalAlloc", errCode);
		}

		FreeSid(security->pEveryoneSID);
	}
	else
	{
		sprintf(errCode, "%d", GetLastError());
		LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_SECURITY, "AllocateAndInitializeSid", errCode);
	}

	return FALSE;
}

void SniffService::FreeSecurityThing(PSECURITY security)
{
	if (security->pSD)
	{
		LocalFree(security->pSD);
		security->pSD = NULL;
	}

	if (security->pEveryoneSID)
	{
		FreeSid(security->pEveryoneSID);
		security->pEveryoneSID = NULL;
	}
}

void SniffService::Run()
{
	HANDLE hMutex;
	HANDLE hMapFile;
	SECURITY security;	
	LPSHMEM lpShMem;
	
	WSADATA sock_data;
	WORD version = MAKEWORD(1, 1);
	SOCKET listener, worker;
	SOCKADDR_IN sin;	
	
	SHDATA shData;
	DWORD ack = 0;
	u_long mode = 1;
	int enable = 1;

	HKEY hkScapa;
	char appData[256];

	char errCode[16];

	short requestType;
	fd_set fd;
	int ready;

	char port[6] = PORT;
	DWORD sz = sizeof(port);

	if (CreateSecurityThing(&security))
	{
		// Create a mutex
		if ((hMutex = CreateMutex(&security.sa, TRUE, MUTEX_NAME)) != NULL)
		{
			// Create a file mapping using the SECURITY_ATTRIBUTES we've created
			if ((hMapFile = CreateFileMapping(INVALID_HANDLE_VALUE, &security.sa, PAGE_READWRITE, 0, sizeof(SHMEM), SHMEM_NAME)) != NULL)
			{ 
				// Map view of file
				if ((lpShMem = (SHMEM *)MapViewOfFile(hMapFile, FILE_MAP_ALL_ACCESS, 0, 0, 0)) != NULL)
				{
					shData.enabled = FALSE;
					strcpy(shData.host, "");
					strcpy(shData.port, "");
					strcpy(shData.test, "");

					lpShMem->counter = 0;
					memcpy(&lpShMem->data, &shData, sizeof(SHDATA));

					ReleaseMutex(hMutex);

					if (RegOpenKeyEx(HKEY_LOCAL_MACHINE, "SOFTWARE\\Scapa Express", 0, KEY_READ, &hkScapa) == ERROR_SUCCESS)
					{
						RegQueryValueEx(hkScapa, "CapturePort", 0, NULL, (unsigned char *)port, &sz);
					}

					if (WSAStartup(version, &sock_data) == 0)
					{
						if ((listener = socket(PF_INET, SOCK_STREAM, 0)) != INVALID_SOCKET)
						{
							memset(&sin, 0, sizeof(SOCKADDR_IN));
							sin.sin_port = htons((u_short)atoi(port));
							sin.sin_family = PF_INET;

							if (bind(listener, (PSOCKADDR)&sin, sizeof(SOCKADDR_IN)) != SOCKET_ERROR)
							{
								if (listen(listener, 1) != SOCKET_ERROR)
								{
									LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_LISTENING, port);

									while(running) // START OF MAIN LOOP
									{
										FD_ZERO(&fd);
										FD_SET(listener, &fd);

										ready = select(0, &fd, NULL, NULL, &timeout);

										if (ready == 1)
										{
											worker = accept(listener, NULL, NULL);

											if (setsockopt(worker, IPPROTO_TCP, TCP_NODELAY, (char *)&enable, sizeof(int)) != SOCKET_ERROR) // enable Nagle algorithm
											{
												if ((running = RecvData(worker, &requestType, sizeof(short))))
												{
													if (requestType == TOGGLE)
													{
														if (receiveSharedData(worker, &shData))
														{
															WaitForSingleObject(hMutex, INFINITE);
															
															lpShMem->counter++;

															memcpy(&lpShMem->data, &shData, sizeof(SHDATA));

															ReleaseMutex(hMutex);

															SendData(worker, &ack, sizeof(DWORD));
														}
													}
													/*
													if (requestType == TOGGLE)
													{
														// Request to toggle quiet/noisy mode in shared memory

														if (RecvData(worker, &shData, sizeof(SHDATA)))
														{
															WaitForSingleObject(hMutex, INFINITE);
															
															lpShMem->counter++;

															memcpy(&lpShMem->data, &shData, sizeof(SHDATA));

															ReleaseMutex(hMutex);

															SendData(worker, &ack, sizeof(DWORD));
														}
													}
													*/
													else 
													{
														// Request to lauch an application-specific sniffservice
														
														if (SendData(worker, &ack, sizeof(DWORD)))
														{
															memset(&appData, 0, sizeof(appData));

															if (RecvData(worker, &appData, requestType))
															{
																launchConnectorService(appData);
															}
														}
													}
												}

												if (closesocket(worker) == SOCKET_ERROR)
												{
													// closesocket call failed
													sprintf(errCode, "%d", WSAGetLastError());
													LogEvent(EVENTLOG_ERROR_TYPE, EVMSG_SOCKET, port, "closesocket", errCode);

													running = FALSE;
												}
											}
											else
											{
												// setsockopt call failed
												sprintf(errCode, "%d", WSAGetLastError());
												LogEvent(EVENTLOG_ERROR_TYPE, EVMSG_SOCKET, port, "setsockopt", errCode);

												running = FALSE;
											}
										}
										else if (ready == SOCKET_ERROR)
										{
											// select call failed
											sprintf(errCode, "%d", WSAGetLastError());
											LogEvent(EVENTLOG_ERROR_TYPE, EVMSG_SOCKET, port, "select", errCode);

											running = FALSE;
										}
									} // END OF MAIN LOOP
								}
								else
								{
									// listen call failed
									sprintf(errCode, "%d", WSAGetLastError());
									LogEvent(EVENTLOG_ERROR_TYPE, EVMSG_SOCKET, port, "listen", errCode);
								}
							}
							else
							{
								// bind call failed
								sprintf(errCode, "%d", WSAGetLastError());
								LogEvent(EVENTLOG_ERROR_TYPE, EVMSG_SOCKET, port, "bind", errCode);
							}
							
							closesocket(listener);
						}
						else
						{
							// socket call failed
							sprintf(errCode, "%d", WSAGetLastError());
							LogEvent(EVENTLOG_ERROR_TYPE, EVMSG_SOCKET, port, "socket", errCode);
						}
						
						WSACleanup();
					}
					else
					{
						// WSAStartup failed
						sprintf(errCode, "%d", WSAGetLastError());
						LogEvent(EVENTLOG_ERROR_TYPE, EVMSG_SOCKET, port, "WSAStartup", errCode);
					}

					WaitForSingleObject(hMutex, INFINITE);

					if (UnmapViewOfFile((LPVOID)(lpShMem))) 
					{ 
						if (CloseHandle(hMapFile))
						{
							if (!CloseHandle(hMutex))
							{
								// CloseHandle to mutex failed
								sprintf(errCode, "%d", GetLastError());
								LogEvent(EVENTLOG_ERROR_TYPE, EVMSG_SHARE, "CloseHandle", errCode);
							}
						}
						else
						{
							// CloseHandle to file mapping failed
							sprintf(errCode, "%d", GetLastError());
							LogEvent(EVENTLOG_ERROR_TYPE, EVMSG_SHARE, "CloseHandle", errCode);
						}
					}
					else
					{
						// UnmapViewOfFile failed
						sprintf(errCode, "%d", GetLastError());
						LogEvent(EVENTLOG_ERROR_TYPE, EVMSG_SHARE, "UnmapViewOfFile", errCode);
					}
				}
				else
				{
					// MapViewOfFile failed
					sprintf(errCode, "%d", GetLastError());
					LogEvent(EVENTLOG_ERROR_TYPE, EVMSG_SHARE, "MapViewOfFile", errCode);
				}
			}
			else
			{
				// CreateFileMapping failed
				sprintf(errCode, "%d", GetLastError());
				LogEvent(EVENTLOG_ERROR_TYPE, EVMSG_SHARE, "CreateFileMapping", errCode);
			}
		}
		else
		{
			// CreateMutex failed
			sprintf(errCode, "%d", GetLastError());
			LogEvent(EVENTLOG_ERROR_TYPE, EVMSG_SHARE, "CreateMutex", errCode);
		}

		FreeSecurityThing(&security);
	}

	//LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "Run Completed");
}

/**
 * Send data on a socket
 */
BOOL SniffService::SendData(SOCKET socket, void *buf, int nob)
{
	int total, sent;

	fd_set fd;

	for (total = 0, sent = 0; total < nob; )
	{
		FD_ZERO(&fd);
		FD_SET(socket, &fd);

		if (select(0, NULL, &fd, NULL, &timeout) != 1)
		{
			return FALSE;
		}

		if ((sent = send(socket, (const char *)buf + total, (nob - total), 0)) == SOCKET_ERROR)
		{
			return FALSE;
		}

		if (sent > 0)
		{
			total += sent;
		}
	}

	return TRUE;
}

/**
 * Receive data on a socket
 */
BOOL SniffService::RecvData(SOCKET socket, void *buf, int nob)
{
	int total, read;

	fd_set fd;

	for (total = 0, read = 0; total < nob;)
	{
		FD_ZERO(&fd);
		FD_SET(socket, &fd);

		if (select(0, &fd, NULL, NULL, &timeout) != 1)
		{
			return FALSE;
		}

		if ((read = recv(socket, (char *)buf + total, (nob - total), 0)) == SOCKET_ERROR)
		{
			return FALSE;
		}

		if (read > 0)
		{
			total += read;
		}
		else
		{
			return FALSE;
		}
	}       

	return TRUE;
}

BOOL SniffService::receiveSharedData(SOCKET sock, SHDATA *shData)
{
	short size;

	memset(shData->host, 0, 100);
	memset(shData->port, 0, 100);
	memset(shData->test, 0, 100);

	if (!RecvData(sock, (short *)&shData->enabled, sizeof(short))) return FALSE;

	if (!RecvData(sock, &size, sizeof(short))) return FALSE;
	if (!RecvData(sock, &shData->host, size)) return FALSE;

	if (!RecvData(sock, &size, sizeof(short))) return FALSE;
	if (!RecvData(sock, &shData->port, size)) return FALSE;

	if (!RecvData(sock, &size, sizeof(short))) return FALSE;
	if (!RecvData(sock, &shData->test, size)) return FALSE;

	/*
	{
		char buf[100];
		memset(buf, 0, 100);
		sprintf(buf, "%d, %s, %s, %s\n", shData->enabled, shData->host, shData->port, shData->test);

		LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, buf);
	}
	*/

	return TRUE;
}


BOOL SniffService::launchConnectorService(char *info)
{
	char dir[1024], portNo[8], host[16];

	int i, wordIndex = 0, charIndex = 0;

	BOOL success = FALSE;

	//HKEY hkScapa;
	char szRootDir[MAX_PATH];
	//DWORD sz = sizeof(szRootDir);

	memset(szRootDir, 0, MAX_PATH);

	for (i=0; i < (int)strlen(info); i++)
	{
		if (info[i] == ' ')
		{
			if (wordIndex == 0)
				dir[charIndex] = '\0';
			else if (wordIndex == 1)
				portNo[charIndex] = '\0';

			wordIndex++;
			charIndex = 0;
		}
		else
		{		
			if (wordIndex == 0)
				dir[charIndex] = info[i];
			else if (wordIndex == 1)
				portNo[charIndex] = info[i];
			else
				host[charIndex] = info[i];

			charIndex++;
		}
	}

	host[charIndex] = '\0';

	//sprintf(msg, "execute = ...\\applications\\%s\\sniffservice.exe %s %s", dir, portNo, host);
	//LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, msg);

	GetEnvironmentVariable("SCAPA_ROOT", szRootDir, sizeof(szRootDir));

	if (szRootDir != NULL && strlen(szRootDir) > 0)
	{
		char executable[MAX_PATH];

		sprintf(executable, "\"%sapplications\\%s\\sniffservice\" %s %s", szRootDir, dir, portNo, host);

		LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, executable);

		if (system(executable))
		{
			LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "Executable succeeded");
			success = TRUE;
		}
		else
			LogEvent(EVENTLOG_ERROR_TYPE, EVMSG_DEBUG, "Executable failed");
	}
	else
		LogEvent(EVENTLOG_ERROR_TYPE, EVMSG_DEBUG, "Scapa working root directory not found (environment variable: 'SCAPA_ROOT' not found).");


	/*
	if (RegOpenKeyEx(HKEY_LOCAL_MACHINE, "SOFTWARE\\Scapa Express", 0, KEY_READ, &hkScapa) == ERROR_SUCCESS)
	{
		if (RegQueryValueEx(hkScapa, "RootDir", NULL, NULL, (LPBYTE) szRootDir, &sz) == ERROR_SUCCESS)
		{
			char executable[1024];

			sprintf(executable, "\"%s\\applications\\%s\\sniffservice\" %s %s", szRootDir, dir, portNo, host);

			LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, executable);

			if (system(executable))
			{	
				LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "Executable succeeded");
				success = TRUE;
			}
			else
			{
				LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "Executable failed");
			}	
		}
		else
		{
			LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "Cannot read registry key : HKEY_LOCAL_MACHINE\\Software\\Scapa Express\\RootDir");
		}

		(void) RegCloseKey(hkScapa);
	}
	else
	{
		LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "Cannot open registry key HKEY_LOCAL_MACHINE\\SOFTWARE\\Scapa Express");
	}
	*/
	
	return success;
}


/**
 * static member function (callback) to handle commands from the service control manager
 */
void SniffService::Handler(DWORD dwOpcode)
{
    // Get a pointer to the object
    SniffService* pService = pThis;
    
    switch (dwOpcode) 
	{
		case SERVICE_CONTROL_STOP: // 1
			//pService->LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "Handler(SERVICE_CONTROL_STOP)");
			pService->SetStatus(SERVICE_STOP_PENDING);
			pService->OnStop();
			pService->running = FALSE;
			pService->LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_STOPPED);
			break;

		case SERVICE_CONTROL_PAUSE: // 2
			//pService->LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "Handler(SERVICE_CONTROL_PAUSE)");
			pService->OnPause();
			break;

		case SERVICE_CONTROL_CONTINUE: // 3
			//pService->LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "Handler(SERVICE_CONTROL_CONTINUE)");
			pService->OnContinue();
			break;

		case SERVICE_CONTROL_INTERROGATE: // 4
			//pService->LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "Handler(SERVICE_CONTROL_INTERROGATE)");
			pService->OnInterrogate();
			break;

		case SERVICE_CONTROL_SHUTDOWN: // 5
			//pService->LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "Handler(SERVICE_CONTROL_SHUTDOWN)");
			pService->OnShutdown();
			break;

		default:
			if (dwOpcode >= SERVICE_CONTROL_USER) 
			{
				if (!pService->OnUserControl(dwOpcode)) 
				{
					pService->LogEvent(EVENTLOG_ERROR_TYPE, EVMSG_BADREQUEST);
				}
			} 
			else 
			{
				pService->LogEvent(EVENTLOG_ERROR_TYPE, EVMSG_BADREQUEST);
			}
			break;
    }

    // Report current status
    ::SetServiceStatus(pService->serviceStatus, &pService->status);
}
        
/**
 * Called when the service is first initialized
 */
BOOL SniffService::OnInit()
{
	//LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "OnInit");
	return TRUE;
}

/**
 * Called when the service control manager wants to stop the service
 */
void SniffService::OnStop()
{
	//LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "OnStop");
}

/**
 * Called when the service is interrogated
 */
void SniffService::OnInterrogate()
{
	//LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "OnInterrogate");
}

/**
 * Called when the service is paused
 */
void SniffService::OnPause()
{
	//LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "OnPause");
}

/**
 * Called when the service is continued
 */
void SniffService::OnContinue()
{
	//LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "OnContinue");
}

/**
 * Called when the service is shut down
 */
void SniffService::OnShutdown()
{
	//LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "OnShutdown");
}

/**
 * Called when the service gets a user control message
 */
BOOL SniffService::OnUserControl(DWORD dwOpcode)
{
	//LogEvent(EVENTLOG_INFORMATION_TYPE, EVMSG_DEBUG, "OnUserControl");
    return FALSE;
}
