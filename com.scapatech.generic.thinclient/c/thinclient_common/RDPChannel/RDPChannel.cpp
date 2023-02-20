#ifdef DOS32
#include <sys/types.h>
#endif

#include <windows.h>     
#include <stdio.h>
#include <stdlib.h>
#include <Lmcons.h>
#include "Cchannel.h"
#include "message.h"
#include "logger.hpp"
#include "shared.hpp"
#include "RDPChannel.h"
#include "fileutil.hpp"

#define KEY_HIVE HKEY_CURRENT_USER
#define KEY_NAME_32BIT "Software\\Microsoft\\Terminal Server Client\\Default\\AddIns\\STPP_VC_32"
#define KEY_NAME_64BIT "Software\\Microsoft\\Terminal Server Client\\Default\\AddIns\\STPP_VC_64"
#define DLL_NAME "RDPChannel.dll"
#define REG_ERR_VAL ((HRESULT)0x80040200)

Logger *logger;
LoggerUser *logData;
int *shmem = NULL;
HANDLE clientPipe = NULL;
DWORD serverChannel = NULL;	// Channel open handle initialised for usage
BOOL connected = FALSE;
HANDLE serverChannelEvent = NULL;
int channelIndicator = 1;
HANDLE hThread = NULL;
BOOL gResetPoller = FALSE;

// Stores pointers to functions requires for the channel
PVIRTUALCHANNELINIT  My_pVirtualChannelInit = NULL;
PVIRTUALCHANNELOPEN  My_pVirtualChannelOpen = NULL;
PVIRTUALCHANNELCLOSE My_pVirtualChannelClose = NULL;
PVIRTUALCHANNELWRITE My_pVirtualChannelWrite = NULL;

// Channel init handle
LPVOID pInitHandle = NULL;
CHANNEL_DEF channelDef[1];

void cleanup(char* methodDesc);

static VOID VCAPITYPE MyVirtualChannelInitEvent (LPVOID pInitHandle, UINT event, LPVOID pData, UINT dataLength);
static BOOL OpenVirtualChannels(char *callingMethod);

static VOID VCAPITYPE ControlChannelRqOpenEventProc(DWORD openHandle, UINT event, LPVOID pData, UINT32 dataLength, UINT32 totalLength, UINT32 dataFlags);

static void Server2Client(char* channelDesc, HANDLE pipe, HANDLE setEvent, DWORD openHandle, UINT event, LPVOID pData, UINT32 dataLength);

static DWORD WINAPI ClientPoller(LPVOID lpParameter);
static BOOL CheckChannelStatus(char *func, UINT ChannelOpenVal, BOOL log);

BOOL VCAPITYPE VirtualChannelEntry(PCHANNEL_ENTRY_POINTS pEntryPoints)
{
	char methodDesc [] = "VirtualChannelEntry";

	logData = new LoggerUser;
	logger = new Logger();
	logger->initialise(methodDesc, logData, "Scapa_RDPChannel", "SCAPA_VCD_LOGLEVEL", LOG_ERROR);

#ifdef X64
	logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Started (64bit)");
#else
	logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Started (32bit)");
#endif

	if ((connected = ConnectClient(methodDesc, NULL, logger, logData, &clientPipe, &shmem, PROTOCOL_RDP)))
	{
		int vcInitErr = -1;

		if ((connected = (serverChannelEvent = CreateEvent(NULL, FALSE, FALSE, NULL)) != NULL))
		{
			My_pVirtualChannelInit = pEntryPoints->pVirtualChannelInit;
			My_pVirtualChannelOpen = pEntryPoints->pVirtualChannelOpen;
			My_pVirtualChannelClose = pEntryPoints->pVirtualChannelClose;
			My_pVirtualChannelWrite = pEntryPoints->pVirtualChannelWrite;

			strcpy(channelDef[0].name, CHANNEL_NAME /*"ScCtlRq"*/);
			channelDef[0].options = 0;

			if ((connected = CheckChannelStatus(methodDesc, (UINT)(vcInitErr = (*My_pVirtualChannelInit)(&pInitHandle, channelDef, 1, VIRTUAL_CHANNEL_VERSION_WIN2000, &MyVirtualChannelInitEvent)), TRUE)))
			{
				DWORD tid = 0;

				logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Scapa RDP virtual channel '%s' intialised successfully", CHANNEL_NAME);

				if (!(connected = (hThread = CreateThread(NULL, 0, &ClientPoller, NULL, 0, &tid)) != NULL))
					logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Scapa RDP virtual channel '%s' - initialisation failed - System.CreateThread() failed", CHANNEL_NAME);
			}
			else
				logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Scapa RDP virtual channel '%s' - initialisation failed - VirtualChannelInit() failed - ErrCode:[%d]", CHANNEL_NAME, vcInitErr);
		}
		else
			logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Scapa RDP virtual channel initialisaion failed - System.CreateEvent() failed");

		connected = SendInt(methodDesc, NULL, logger, logData, clientPipe, "client", vcInitErr, "VCInitErr");

		if (connected && (connected = (vcInitErr == CHANNEL_RC_OK)))
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Success - Scapa RDP virtual channel driver intialised successfully - Virtual Channel Name:[%s]", CHANNEL_NAME);
		else
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Failure - Scapa RDP virtual channel driver initialisation failed");
	}
	else
	{
		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "No client detected - No Scapa RDP virtual channel created");
		cleanup(methodDesc);
	}

	return connected;
}

VOID VCAPITYPE MyVirtualChannelInitEvent (LPVOID pInitHandle, UINT event, LPVOID pData, UINT dataLength)
{
	char myMethodDesc[] = "MyVirtualChannelInitEvent";
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(myMethodDesc) + 48));
	
	switch (event)
	{
		case CHANNEL_EVENT_INITIALIZED:
			sprintf(methodDesc, "%s(CHANNEL_EVENT_INITIALIZED)\0", myMethodDesc);
			logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Do nothing");
			break;

		case CHANNEL_EVENT_CONNECTED:
			sprintf(methodDesc, "%s(CHANNEL_EVENT_CONNECTED)\0", myMethodDesc);
			logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Open virtual channel");
			if (!(connected = OpenVirtualChannels(methodDesc)))
				cleanup(methodDesc);
			break;

		case CHANNEL_EVENT_DISCONNECTED: 
			sprintf(methodDesc, "%s(CHANNEL_EVENT_DISCONNECTED)\0", myMethodDesc);
			logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Do nothing");
			break;

		case CHANNEL_EVENT_TERMINATED:
			sprintf(methodDesc, "%s(CHANNEL_EVENT_TERMINATED)\0", myMethodDesc);
			logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, connected ? "Close virtual channel and cleanup" : "Do nothing (not connected)");
			if (connected)
				cleanup(methodDesc);
			break;

		case CHANNEL_EVENT_V1_CONNECTED: 
			sprintf(methodDesc, "%s(CHANNEL_EVENT_V1_CONNECTED)\0", myMethodDesc);
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "The terminal server does not support virtual channels - %s", connected ? "Close virtual channel and cleanup" : "Do nothing (not connected)");
			if (connected)
				cleanup(methodDesc);
			break;

		default:
			sprintf(methodDesc, "%s(%u)\0", myMethodDesc, event);
			logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Unrecognised Event Code: %u", event);
			break;
	}

	free(methodDesc);
}

BOOL OpenVirtualChannels(char* callingMethod)
{
	char myMethodDesc[] = "OpenVirtualChannels";
	char *methodDesc = NULL;
	BOOL opened = FALSE;

	methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(myMethodDesc) + strlen(CHANNEL_NAME) + 16));
	sprintf(methodDesc, "%s::%s(%s)\0", callingMethod, myMethodDesc, CHANNEL_NAME);

	opened = CheckChannelStatus(methodDesc, (*My_pVirtualChannelOpen)(pInitHandle, &serverChannel, channelDef[0].name, &ControlChannelRqOpenEventProc), TRUE);

	free(methodDesc);

	return opened;
}

void CloseVirtualChannels(char* callingMethod)
{
	char myMethodDesc[] = "CloseVirtualChannels";
	char *methodDesc = NULL;

	methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(myMethodDesc) + strlen(CHANNEL_NAME) + 16));
	sprintf(methodDesc, "%s::%s(%s)\0", callingMethod, myMethodDesc, CHANNEL_NAME);
	CheckChannelStatus(methodDesc, (*My_pVirtualChannelClose)(serverChannel), TRUE);

	free(methodDesc);
}

VOID VCAPITYPE ControlChannelRqOpenEventProc(DWORD openHandle, UINT event, LPVOID pData, UINT32 dataLength, UINT32 totalLength, UINT32 dataFlags)
{
	if (connected)
		Server2Client(CHANNEL_NAME, clientPipe, serverChannelEvent, openHandle, event, pData, dataLength);
}

void Server2Client(char* channelDesc, HANDLE pipe, HANDLE setEvent, DWORD openHandle, UINT event, LPVOID pData, UINT32 dataLength)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(channelDesc) + 16));

	sprintf(methodDesc, "Server2Client(%s)\0", channelDesc);

	SetLastError(0);

	switch (event)
	{   
		case CHANNEL_EVENT_DATA_RECEIVED:

			if(connected)
			{
				DWORD written = 0;

				if (IO(FALSE, pipe, NULL, logger, logData, methodDesc, (BYTE*)pData, dataLength, &written, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR) == MESSAGE_SUCCESS)
				{
					if (written)
						gResetPoller = TRUE;	// Reset the sleeptime in the ClientPoller thread

					logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Transferred %lu bytes from server to client", dataLength);
				}
			}
			break;

		case CHANNEL_EVENT_WRITE_CANCELLED:

			SetEvent(setEvent);	
			logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "A write operation started by a VirtualChannelWrite call has been cancelled");
			break;

		case CHANNEL_EVENT_WRITE_COMPLETE:
			
			SetEvent(setEvent);				
			break;

		default:

			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Unknown message");
			break;
	}

	free(methodDesc);
}

int Client2Server(char* channelDesc, HANDLE pipe, DWORD vc, HANDLE event, int* indicator, LPDWORD available)
{
	int result = RDPCHANNEL_ERROR;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(channelDesc) + 16));
	BYTE *data = NULL;

	sprintf(methodDesc, "Client2Server(%s)\0", channelDesc);

	SetLastError(0);
	*available = 0;

	if (ReadFromPipe(methodDesc, NULL, logger, logData, pipe, available, &data, 0))
	{
		if (*available)
		{
			if(CheckChannelStatus(methodDesc, (*My_pVirtualChannelWrite)(vc, data, *available, indicator), FALSE))
			{
				WaitForSingleObject(event, INFINITE);

				logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Transferred %lu bytes from client to server", *available);

				result = RDPCHANNEL_SUCCESS;
			}
		}
		else
			result = RDPCHANNEL_SUCCESS;
	}

	free(data);
	free(methodDesc);
	
	return result;
}

DWORD WINAPI ClientPoller(LPVOID lpParameter)
{
	char methodDesc[] = "ClientPoller";

	if (connected)
	{
		DWORD transferred = 0;
		int sleepMin = 40;		// Min milliseconds between attempts to read data from client (poller's responsiveness to being reset). 
		int sleepMax = 500;		// Max milliseconds between attempts to read data from client.
		int maxSleepCount = sleepMax / sleepMin;
		int sleepCount = 0;
		int i = 0;
		int result = RDPCHANNEL_SUCCESS;
		BOOL clientConnected = FALSE;
		int quietPollsCount = 0;
		
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Started");

		while (connected)
		{
			if ((clientConnected = (shmem == NULL || *shmem != 0)))	// Any problem accessing shared memory here is taken as indication that engine has died.
			{
				result = Client2Server(CHANNEL_NAME, clientPipe, serverChannel, serverChannelEvent, &channelIndicator, &transferred);

				if (connected)
				{
					// We gradually increase the polling period (up to sleepMax) as long as no data is available from the client.
					// The poller can be reset anytime, causing it to almost immediately revert, temporarily, to its highest polling frequency.
					// The maximum possible uninterruptible sleep is sleepMin milliseconds, i.e the poller will always respond to being reset within that time.
					// It is reset automatically after every time data is transferred.
					// It can also be reset anytime, manually, by other threads - using global boolean variable: gResetPoller .

					if (clientConnected = (result == RDPCHANNEL_SUCCESS))
					{
						if (gResetPoller)
						{
							gResetPoller = FALSE;
							quietPollsCount = 0;
						}
						else if (transferred)
							quietPollsCount = 0;
						else
						{
							quietPollsCount++;

							sleepCount = 1 + (quietPollsCount / 10);	// For the first 10 quiet polls we poll the client every 25ms, for the second 10; every 50ms, for the third 10 ; every 75ms, and so on...

							if (sleepCount > maxSleepCount)
								sleepCount = maxSleepCount;

							//logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Sleeping for %d ms", sleepCount * sleepMin);

							// The polling period sleep is implemented as a calculated number of tiny sleeps (so it is responsively interruptable).
							for (i = 0; i < sleepCount && connected && !gResetPoller; i++)
								Sleep(sleepMin);
						}
					}
				}
			}

			if (!clientConnected)
			{
				logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Connection to client (Scapa engine) has failed unexpectedly. Closing Scapa RDP virtual channel");
				CloseVirtualChannels(methodDesc);

				connected = clientConnected;
			}
		}

		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Finished!");
	}
	else
		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Started, but not connected to client - so finished immediately!");

	return 0;
}

BOOL CheckChannelStatus(char *func, UINT ChannelOpenVal, BOOL log)
{
	BOOL retVal = FALSE;

	char errorMsg[64];

	switch (ChannelOpenVal)
	{
		case CHANNEL_RC_OK:
			retVal = TRUE;
			break;
		case CHANNEL_RC_ALREADY_OPEN:
			sprintf(errorMsg, "CHANNEL_RC_ALREADY_OPEN\0");
			break;
		case CHANNEL_RC_BAD_CHANNEL_HANDLE: 
			sprintf(errorMsg, "CHANNEL_RC_BAD_CHANNEL_HANDLE\0");
			break;
		case CHANNEL_RC_BAD_INIT_HANDLE:
			sprintf(errorMsg, "CHANNEL_RC_BAD_INIT_HANDLE\0");
			break;
		case CHANNEL_RC_BAD_PROC:    
			sprintf(errorMsg, "CHANNEL_RC_BAD_PROC\0");
			break;
		case CHANNEL_RC_NOT_CONNECTED:
			sprintf(errorMsg, "CHANNEL_RC_NOT_CONNECTED\0");
			break;
		case CHANNEL_RC_UNKNOWN_CHANNEL_NAME:
			sprintf(errorMsg, "CHANNEL_RC_UNKNOWN_CHANNEL_NAME\0");
			break;
		case CHANNEL_RC_ALREADY_CONNECTED:
			sprintf(errorMsg, "CHANNEL_RC_ALREADY_CONNECTED\0");
			break;
		case CHANNEL_RC_BAD_CHANNEL:
			sprintf(errorMsg, "CHANNEL_RC_BAD_CHANNEL\0");
			break;
		case CHANNEL_RC_NOT_IN_VIRTUALCHANNELENTRY: 
			sprintf(errorMsg, "CHANNEL_RC_NOT_IN_VIRTUALCHANNELENTRY\0");
			break;
		case CHANNEL_RC_TOO_MANY_CHANNELS:
			sprintf(errorMsg, "CHANNEL_RC_TOO_MANY_CHANNELS\0");
			break;
		case CHANNEL_RC_NO_MEMORY:
			sprintf(errorMsg, "CHANNEL_RC_NO_MEMORY\0");
			break;
		case CHANNEL_RC_NULL_DATA:
			sprintf(errorMsg, "CHANNEL_RC_NULL_DATA\0");
			break;
		case CHANNEL_RC_ZERO_LENGTH:
			sprintf(errorMsg, "CHANNEL_RC_ZERO_LENGTH\0");
			break;
		default:
			sprintf(errorMsg, "UNKNOWN\0");
			break;
	}

	if (retVal)
	{
		if (log)
			logger->Log(NULL, LOG_DEBUG, 0, func, logData, "Scapa RDP virtual channel - OK");
	}
	else
		logger->Log(NULL, LOG_ERROR, 0, func, logData, "Scapa RDP virtual channel error - %s", errorMsg);

	return retVal;
}

void cleanup(char *methodDesc)
{
	connected = FALSE;

	if (hThread && WaitForSingleObject(hThread, 1000) != WAIT_OBJECT_0)
		TerminateThread(hThread, 0);

	if (shmem)
	{
		UnmapSharedMemory(shmem);
		shmem = NULL;
	}

	if (clientPipe)
	{
		CloseHandle(clientPipe);
		clientPipe = NULL;
	}

	if (serverChannelEvent)
	{
		CloseHandle(serverChannelEvent);
		serverChannelEvent = NULL;
	}

	if (logger && logData)
	{
		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Scapa RDP virtual channel driver finished");

		logger->finalise(logData);
		delete logData;
		delete(logger);
	}
}

/*
BOOL IsFirstLoad(char* callingMethod)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	BOOL firstLoad = TRUE;
	int retval = FALSE;
	DWORD sz = 32;
	char* name = "Scapa_32Bit_RDPChannel_FirstLoad";
	char value[32];

	sprintf(methodDesc, "%s::IsFirstLoad\0", callingMethod);

	if ((retval = GetEnvironmentVariable(name, value, sz)))
	{
		logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "EnvironmentVariable - Name:[%s] - Value:[%s]", name, retval ? value : "<empty>");

		if (atol(value) == GetCurrentProcessId())
		{
			firstLoad = FALSE;
			SetEnvironmentVariable(name, NULL);
		}
	}
	else
		logger->Log(NULL, LOG_VERBOSE, GetLastError(), methodDesc, logData, "Cannot read environment variable - Name:[%s]", name);

	if (firstLoad)
	{
		sprintf(value, "%lu\0", GetCurrentProcessId());
		SetEnvironmentVariable(name, value);
	}

	logger->Log(NULL, LOG_INFO, GetLastError(), methodDesc, logData, "This is the %s load of 32bit RDPChannel.dll by process %lu and, as such, it will be %s", firstLoad ? "1st" : "2nd", GetCurrentProcessId(), firstLoad ? "ignored - a 2nd load is expected...":"honoured as part of the creation of Scapa virtual channels");

	free(methodDesc);

	return firstLoad;
}
*/

HRESULT __stdcall DllRegisterServer()
{
	HRESULT result = REG_ERR_VAL;
	HMODULE hMod = ::GetModuleHandle(DLL_NAME);

	// First,  get the full path to installed RDPChannel.dll

	if (hMod)
	{
		char RDPChannelDllFullPath[MAX_PATH];

		if (::GetModuleFileName(hMod, RDPChannelDllFullPath, ARRAYSIZE(RDPChannelDllFullPath)))
		{
			// Second, create a registry key for our 32bit RDPChannel.dll - set 'Name' to full path of installed 32bit RDPChannel.dll, and set 'PCoIP Enabled' to true (1) (for WMWare's PCoIP/RDP Bridge)

			HKEY hRegKey32Bit;
			if (::RegCreateKeyEx(KEY_HIVE, KEY_NAME_32BIT, 0, NULL, REG_OPTION_NON_VOLATILE, KEY_ALL_ACCESS, NULL, &hRegKey32Bit, NULL) == ERROR_SUCCESS)
			{
				if (::RegSetValueEx(hRegKey32Bit, "Name", 0, REG_SZ, (const BYTE*)RDPChannelDllFullPath, (DWORD)::strlen(RDPChannelDllFullPath) + 1) == ERROR_SUCCESS)
				{
					DWORD PCoIP_Enabled = 1;
					if (::RegSetValueEx(hRegKey32Bit, "PCoIP Enabled", 0, REG_DWORD, (const BYTE*)&PCoIP_Enabled, sizeof PCoIP_Enabled) == ERROR_SUCCESS)
					{
						// Third, alter the path string so it refers to the 64bit version of RDPChannel.dll, and check that file exists

						sprintf(strstr(RDPChannelDllFullPath, DLL_NAME), "x64\\%s\0", DLL_NAME);

						if (_access(RDPChannelDllFullPath, 0) != -1 || errno == EACCES)
						{
							// Fourth, create a registry key for our 64bit RDPChannel.dll, if it exists, i.e. if we're on a 64bit system.

							HKEY hRegKey64Bit;
							if (::RegCreateKeyEx(KEY_HIVE, KEY_NAME_64BIT, 0, NULL, REG_OPTION_NON_VOLATILE, KEY_ALL_ACCESS, NULL, &hRegKey64Bit, NULL) == ERROR_SUCCESS)
							{
								if (::RegSetValueEx(hRegKey64Bit, "Name", 0, REG_SZ, (const BYTE*)RDPChannelDllFullPath, (DWORD)::strlen(RDPChannelDllFullPath) + 1) == ERROR_SUCCESS)
									result = S_OK;

								::RegCloseKey(hRegKey64Bit);
							}
						}
						else
							result = S_OK;
					}
				}
				::RegCloseKey(hRegKey32Bit);
			}
		}
	}

	return result;
}

HRESULT __stdcall DllUnregisterServer()
{
	HRESULT result = S_OK;
	HKEY hRegKey;
	LONG winErr;
	BOOL deleteKey = FALSE;

	winErr = ::RegOpenKeyEx(KEY_HIVE, KEY_NAME_32BIT, 0, NULL, &hRegKey);
	if (winErr == ERROR_SUCCESS || winErr != ERROR_FILE_NOT_FOUND)
	{
		if (winErr == ERROR_SUCCESS)
			::RegCloseKey(hRegKey);
		
		deleteKey = TRUE;
	}
	if (deleteKey && ::RegDeleteKey(KEY_HIVE, KEY_NAME_32BIT) != ERROR_SUCCESS)
		result = REG_ERR_VAL;

	deleteKey = FALSE;

	winErr = ::RegOpenKeyEx(KEY_HIVE, KEY_NAME_64BIT, 0, NULL, &hRegKey);
	if (winErr == ERROR_SUCCESS || winErr != ERROR_FILE_NOT_FOUND)
	{
		if (winErr == ERROR_SUCCESS)
			::RegCloseKey(hRegKey);

		deleteKey = TRUE;
	}
	if (deleteKey && ::RegDeleteKey(KEY_HIVE, KEY_NAME_64BIT) != ERROR_SUCCESS)
		result = REG_ERR_VAL;

	return result;
}