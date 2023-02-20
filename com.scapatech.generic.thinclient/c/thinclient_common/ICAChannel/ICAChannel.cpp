#ifdef DOS32
#define CITRIX 1
#include <sys/types.h>
#include "wfc32.h"
#endif

#include <windows.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <Lmcons.h>
#include "citrix.h"
#include "clib.h"

/* from src/shared/inc/citrix */
#include "ica.h"
#include "ica-c2h.h"
#include "ICAChannel.h"

/* from src/inc */
#include "icaconst.h"
#include "clterr.h"
#include "wdapi.h"
#include "vdapi.h"
extern "C"
{
#include "vd.h"
}
#include "ctxdebug.h"
#include "logapi.h"
#include "miapi.h"
#include "message.h"
#include "logger.hpp"
#include "shared.hpp"
#include "fileutil.hpp"

/* Scapatons NOTE /Gz compiler option to get this sucker to work in VStudio */

/*=============================================================================
==   Functions Defined
=============================================================================*/
/*
 *   These are the required driver functions (exported)
 */
extern "C"
{
	int DriverOpen(PVD, PVDOPEN, PUINT16);
	int DriverClose(PVD, PDLLCLOSE, PUINT16);
	int DriverInfo(PVD, PDLLINFO, PUINT16);
	int DriverPoll(PVD, PDLLPOLL, PUINT16);
	int DriverQueryInformation(PVD, PVDQUERYINFORMATION, PUINT16);
	int DriverSetInformation(PVD, PVDSETINFORMATION, PUINT16);
	int DriverGetLastError(PVD, PVDLASTERROR);
}

static void WFCAPI Channel_ICADataArrival(PVOID, USHORT, LPBYTE, USHORT);

/*=============================================================================
==   Data
=============================================================================*/
/*
 *  These are returned when we register our hook
 */
typedef struct _VCInfo
{
	PVOID pWd;
	POUTBUFRESERVEPROC  pOutBufReserve;
	POUTBUFAPPENDPROC   pOutBufAppend;
	POUTBUFWRITEPROC    pOutBufWrite;
	PAPPENDVDHEADERPROC pAppendVdHeader;
	USHORT gusVirtualChannelNum;
	PQUEUEVIRTUALWRITEPROC pQueueVirtualWriteProc;
} VCInfo;

void Server2Client(char* channelDesc, HANDLE pipe, PVOID pVd, USHORT uChan, LPBYTE pBuf, USHORT len);
int Client2Server(char* channelDesc, HANDLE pipe, VCInfo vcInfo);
DWORD WINAPI ClientPoller(LPVOID lpParameter);

Logger *logger;
LoggerUser *logData;
int* shmem = NULL;
HANDLE clientPipe = NULL;
VCInfo channelInfo;
USHORT gusMaxDataSize;
MEMORY_SECTION memorySection;
BOOL connected = FALSE;
HANDLE clientPollerThread = NULL;
PVOID g_pWd = NULL;					// returned when we register our hook
BOOL g_fIsHpc = FALSE;
PSENDDATAPROC g_pSendData = NULL;	// pointer to the HPC engine SendData function
ULONG g_ulUserData = 0xCAACCAAC;	// sample user data for HPC
BOOL gResetPoller = FALSE;
BYTE *gData = NULL;
DWORD gDataLen = 0;
int gRetryCount = 0;

/*******************************************************************************
 *
 *  DriverOpen
 *
 *    Called once to set up things.
 *
 * ENTRY:
 *    pVd (input)
 *       pointer to virtual driver data structure
 *    pVdOpen (input/output)
 *       pointer to the structure VDOPEN
 *
 * EXIT:
 *    CLIENT_STATUS_SUCCESS - no error
 *    CLIENT_ERROR_NO_MEMORY - could not allocate data buffer
 *    On other errors, an error code is returned from lower level functions.
 *
 ******************************************************************************/
int DriverOpen(PVD pVd, PVDOPEN pVdOpen, PUINT16 puiSize)
{
	char methodDesc[] = "DriverOpen";
	int sts = CLIENT_STATUS_SUCCESS;
	BOOL clientDisconnected = FALSE;
	WDQUERYINFORMATION	wdQueryInfo;
	OPENVIRTUALCHANNEL	openVirtualChannel;
	UINT16				uiSize;

	logData = new LoggerUser;
	logger = new Logger();
	logger->initialise(methodDesc, logData, "Scapa_ICAChannel", "SCAPA_VCD_LOGLEVEL", LOG_ERROR);

	connected = ConnectClient(methodDesc, NULL, logger, logData, &clientPipe, &shmem, PROTOCOL_ICA);
	logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "%sScapa client (test engine) detected.", connected ? "" : "No ");

	*puiSize = sizeof(VDOPEN);

	memset(&channelInfo, 0, sizeof(VCInfo));

	//
	// Get a virtual channel
	//
	wdQueryInfo.WdInformationClass = WdOpenVirtualChannel;
	wdQueryInfo.pWdInformation = &openVirtualChannel;
	wdQueryInfo.WdInformationLength = sizeof(OPENVIRTUALCHANNEL);
	openVirtualChannel.pVCName = ICA_CHANNEL_NAME;
	uiSize = sizeof(wdQueryInfo);
	if ((sts = VdCallWd(pVd, WDxQUERYINFORMATION, &wdQueryInfo, &uiSize)) == CLIENT_STATUS_SUCCESS)
	{
		WDSETINFORMATION	wdSetInfo;
		VDWRITEHOOK			vdWriteHook;

		channelInfo.gusVirtualChannelNum = openVirtualChannel.Channel;

		pVdOpen->ChannelMask = (1L << channelInfo.gusVirtualChannelNum);

		pVd->pPrivate = NULL; // pointer to private data, if needed

		//
		// Register our write hook (Channel_ICADataArrival)
		//
		vdWriteHook.Type = channelInfo.gusVirtualChannelNum;
		vdWriteHook.pVdData = pVd;
		vdWriteHook.pProc = (PVDWRITEPROCEDURE)Channel_ICADataArrival;
		wdSetInfo.WdInformationClass = WdVirtualWriteHook;
		wdSetInfo.pWdInformation = &vdWriteHook;
		wdSetInfo.WdInformationLength = sizeof(VDWRITEHOOK);
		uiSize = sizeof(wdSetInfo);
		if ((sts = VdCallWd(pVd, WDxSETINFORMATION, &wdSetInfo, &uiSize)) == CLIENT_STATUS_SUCCESS)
		{
			VDWRITEHOOKEX vdwhex;	// struct for getting more engine information, used by HPC

			// Grab pointers to (legacy) functions to use to send data to the host
			channelInfo.pWd = vdWriteHook.pWdData;
			channelInfo.pQueueVirtualWriteProc = vdWriteHook.pQueueVirtualWriteProc;
			// We don't actually use these ones anymore
			channelInfo.pOutBufReserve = vdWriteHook.pOutBufReserveProc;
			channelInfo.pOutBufAppend = vdWriteHook.pOutBufAppendProc;
			channelInfo.pOutBufWrite = vdWriteHook.pOutBufWriteProc;
			channelInfo.pAppendVdHeader = vdWriteHook.pAppendVdHeaderProc;

			gusMaxDataSize = vdWriteHook.MaximumWriteSize - 1;	//  Subtract one because the first byte is used internally by the WD for the channel number. We are given a pointer to the second byte.
			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "WinStationDriver MaximumWriteSize: %hu bytes", gusMaxDataSize);

			//
			// Determine if we are talking to an HPC client
			//
			wdSetInfo.WdInformationClass = WdVirtualWriteHookEx;
			wdSetInfo.pWdInformation = &vdwhex;
			wdSetInfo.WdInformationLength = sizeof(VDWRITEHOOKEX);
			vdwhex.usVersion = HPC_VD_API_VERSION_LEGACY; // Set version to 0; older clients will do nothing
			uiSize = sizeof(wdSetInfo);
			if ((sts = VdCallWd(pVd, WDxQUERYINFORMATION, &wdSetInfo, &uiSize)) == CLIENT_STATUS_SUCCESS)
			{
				g_pSendData = vdwhex.pSendDataProc;	// A pointer to HPC's SendData function (the modern way to send data to the server).

				if (g_fIsHpc = (vdwhex.usVersion != HPC_VD_API_VERSION_LEGACY))
				{
					WDSET_HPC_PROPERITES hpcProperties;

					logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "WinStationDriver HPC_VD_API_VERSION_V1 (or later) detected - Using HPC_VD_OPTIONS_NO_POLLING mode");

					//
					// Set HPC client options
					//
					hpcProperties.usVersion = HPC_VD_API_VERSION_V1;
					hpcProperties.pWdData = channelInfo.pWd;
					hpcProperties.ulVdOptions = HPC_VD_OPTIONS_NO_POLLING;
					wdSetInfo.WdInformationClass = WdHpcProperties;
					wdSetInfo.pWdInformation = &hpcProperties;
					wdSetInfo.WdInformationLength = sizeof(WDSET_HPC_PROPERITES);
					uiSize = sizeof(wdSetInfo);
					if ((sts = VdCallWd(pVd, WDxSETINFORMATION, &wdSetInfo, &uiSize)) == CLIENT_STATUS_SUCCESS)
					{
						if (connected)
						{	
							//
							// Having Declared HPC_VD_OPTIONS_NO_POLLING mode, we have to start our own bespoke ClientPoller thread
							//
							DWORD tid = 0;
							if ((clientPollerThread = CreateThread(NULL, 0, &ClientPoller, NULL, 0, &tid)) == NULL)
							{
								sts = CLIENT_ERROR_VCDRIVER;

								logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Scapa ICA virtual channel '%s' - ClientPoller thread initialisation failed - System.CreateThread() failed", CHANNEL_NAME);
							}
						}
					}
					else
						logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Scapa ICA virtual channel initialisation failed - Failed to set HPC properties - WinStationDriver.VdCallWd(WDSETINFORMATION) failed - ErrCode:[%d]", sts);
				}
				else
					logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "WinStationDriver HPC_VD_API_VERSION_LEGACY (pre HPC) detected - Using legacy DriverPoll mode");

				if (sts == CLIENT_STATUS_SUCCESS)
				{
					// Get tunable parameters from the Ping section of the MODULE.INI file. */
					//gusPingCount = (USHORT)miGetPrivateProfileInt(INI_PING_VDSECTION, INI_PING_PINGCOUNT, DEF_PING_PINGCOUNT);

					logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Scapa ICA virtual channel '%s' intialised successfully", openVirtualChannel.pVCName);
				}
			}
			else
				logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Scapa ICA virtual channel initialisation - Failed to detect HPC version - WinStationDriver.VdCallWd(WDQUERYINFORMATION) failed - ErrCode:[%d]", sts);
		}
		else
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Scapa ICA virtual channel initialisation failed - Failed to register write hook - WinStationDriver.VdCallWd(WDSETINFORMATION) failed - ErrCode:[%d]", sts);
	}
	else
		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Scapa ICA virtual channel initialisation failed - Failed to get/open a virtual channel - WinStationDriver.VdCallWd(WDQUERYINFORMATION) failed - ErrCode:[%d]", sts);

	if (connected)
		if (!(connected = SendInt(methodDesc, NULL, logger, logData, clientPipe, "client", sts, "VCInitErr")))	// Confirm VC init to client (test engine)
			clientDisconnected = TRUE;	// We don't expect this ever to happen really

	if (clientDisconnected)
	{
		if (sts == CLIENT_STATUS_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Failure - Scapa ICA virtual channel driver intialised successfully, but connection to client (test engine) failed unexpectedly.");
		else
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Failure - Scapa ICA virtual channel driver initialisation failed, and also connection to client (test engine) failed unexpectedly.");

		sts = CLIENT_ERROR_VCDRIVER;
	}
	else
	{
		if (sts == CLIENT_STATUS_SUCCESS)
			logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Success - Scapa ICA virtual channel driver intialised successfully - %sScapa test engine detected%s", connected ? "" : "No ", connected ? " and informed" : "");
		else
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Failure - Scapa ICA virtual channel driver initialisation failed - %sScapa test engine detected%s", connected ? "" : "No ", connected ? " and informed" : "");
	}

	return sts;
}

/*******************************************************************************
 *
 *  ICADataArrival
 *
 *   A data PDU arrived over our channel.
 *
 * ENTRY:
 *    pVd (input)
 *       pointer to virtual driver data structure
 *
 *    uChan (input)
 *       ICA channel the data is for.
 *
 *    pBuf (input)
 *       Buffer with arriving data packet
 *
 *    Length (input)
 *       Length of the data packet
 *
 * EXIT:
 *       void
 *
 ******************************************************************************/
void WFCAPI Channel_ICADataArrival(PVOID pVd, USHORT uChan, LPBYTE pBuf, USHORT Length)
{
	if (connected)
		Server2Client(CHANNEL_NAME, clientPipe, pVd, uChan, pBuf, Length);
	else if ((logData->logLevel >= LOG_DEBUG))
		logger->Log(NULL, LOG_DEBUG, 0, "Channel_ICADataArrival", logData, "Scapa client (test engine) is not connected.");
}

void Server2Client(char* channelDesc, HANDLE pipe, PVOID pVd, USHORT uChan, LPBYTE pBuf, USHORT len)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(channelDesc) + 16));
	DWORD written = 0;

	sprintf(methodDesc, "Server2Client(%s)\0", channelDesc);

	if (IO(FALSE, pipe, NULL, logger, logData, methodDesc, pBuf, len, &written, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR) == MESSAGE_SUCCESS)
	{
		if (written)
			gResetPoller = TRUE;	// Reset the sleeptime in the ClientPoller thread

		logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Transferred %d bytes from server to client", len);
	}

	free(methodDesc);
}

/*******************************************************************************
 *
 *  DriverPoll
 *
 *  The Winstation driver calls DriverPoll
 *
 * ENTRY:
 *    pVd (input)
 *       pointer to virtual driver data structure
 *    pVdPoll (input)
 *       pointer to the structure DLLPOLL  (not used)
 *
 * EXIT:
 *    CLIENT_STATUS_SUCCESS - OK so far.  We will be polled again.
 *    CLIENT_STATUS_NO_DATA - No more data to send.
 *    CLIENT_STATUS_ERROR_RETRY - Could not get an output buffer.
 *                            Hopefully, one will be available next time.
 *    Otherwise, a fatal error code is returned from lower level functions.
 *
 *    NOTE:  CLIENT_STATUS_NO_DATA signals the WD that it is OK to stop
 *           polling until another host to client packet comes through.
 ******************************************************************************/
int DriverPoll(PVD pVd, PDLLPOLL pVdPoll, PUINT16 puiSize)
{
	int result = CLIENT_STATUS_NO_DATA;

	/*
	if (g_fIsHpc)
	{
		PDLL_HPC_POLL pVdPollHpc = (PDLL_HPC_POLL)pVdPoll;	// DLL_HPC_POLL structure pointer
		logger->Log(NULL, LOG_DEBUG, 0, "DriverPoll", logData, "HPC Poll information: ulCurrentTime: %u, nFunction: %d, nSubFunction: %d, pUserData: %x.", pVdPollHpc->ulCurrentTime, pVdPollHpc->nFunction, pVdPollHpc->nSubFunction, pVdPollHpc->pUserData);
	}
	else
	{
		PDLLPOLL pVdPollLegacy = (PDLLPOLL)pVdPoll;	// legacy DLLPOLL structure pointer
		logger->Log(NULL, LOG_DEBUG, 0, "DriverPoll", logData, "Legacy Poll information: ulCurrentTime: %u", pVdPollLegacy->CurrentTime);
	}
	*/

	if (connected)
	{
		if ((connected = (shmem == NULL || *shmem != 0)))
			result = Client2Server(CHANNEL_NAME, clientPipe, channelInfo);
		else
		{
			logger->Log(NULL, LOG_ERROR, 0, "DriverPoll", logData, "Scapa client (test engine) termination detected in Scapa shared memory - Session will be disconnected.");
			result = CLIENT_ERROR_VCDRIVER;
		}
	}
	else if ((logData->logLevel >= LOG_DEBUG))
		logger->Log(NULL, LOG_DEBUG, 0, "DriverPoll", logData, "Scapa client (test engine) is not connected.");

	return result;
}

int Client2Server(char* channelDesc, HANDLE pipe, VCInfo vcInfo)
{
	int result = CLIENT_ERROR_VCDRIVER;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(channelDesc) + 32));

	sprintf(methodDesc, "Client2Server(%s)\0", channelDesc);

	SetLastError(0);

	if (gDataLen == 0)																					// If there is no cached data waiting to be sent 
		ReadFromPipe(methodDesc, NULL, logger, logData, pipe, &gDataLen, &gData, gusMaxDataSize - 4);	// Read fresh data off pipe from client (engine)
	else
		sprintf(methodDesc, "Client2Server(%s) - Retry#%d", channelDesc, ++gRetryCount);
	
	if (gDataLen > 0)
	{
		// Send data across ICA virtual channel to server (metagent)
		
		if (g_fIsHpc && g_pSendData)
		{// HPC_VD_API_VERSION_V1
			result = g_pSendData((DWORD)vcInfo.pWd, vcInfo.gusVirtualChannelNum, gData, (USHORT)gDataLen, &g_ulUserData, SENDDATA_NOTIFY);
		}
		else
		{// HPC_VD_API_VERSION_LEGACY
			memorySection.pSection = gData;
			memorySection.length = gDataLen;

			result = vcInfo.pQueueVirtualWriteProc(vcInfo.pWd, vcInfo.gusVirtualChannelNum, &memorySection, 1, FLUSH_IMMEDIATELY);

			/*
			if (vcInfo.pOutBufReserve(vcInfo.pWd, (USHORT)(dataLen + 4)))
			{
				logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Read %lu bytes from client, but failed to send them to server. WinStationDriver.pOutBufReserve() failed", dataLen);
				result = CLIENT_STATUS_ERROR_RETRY;
			}
			else
			{
				// Append ICA Virtual write header
				if ((result = vcInfo.pAppendVdHeader(vcInfo.pWd, vcInfo.gusVirtualChannelNum, (USHORT)(dataLen))) == CLIENT_STATUS_SUCCESS)
				{
					// Append the ping packet
					if ((result = vcInfo.pOutBufAppend(vcInfo.pWd, (LPBYTE)data, (USHORT)(dataLen))) == CLIENT_STATUS_SUCCESS)
					{
						// Write the buffer
						if ((result = vcInfo.pOutBufWrite(vcInfo.pWd)) != CLIENT_STATUS_SUCCESS)
							logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Read %lu bytes from client, but failed to send them to server. WinStationDriver.pOutBufWrite() failed", dataLen);
					}
					else
						logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Read %lu bytes from client, but failed to send them to server. WinStationDriver.pOutBufAppend() failed", dataLen);
				}
				else
					logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Read %lu bytes from client, but failed to send them to server. WinStationDriver.pAppendVdHeader() failed", dataLen);
			}
			*/
		}

		if (result == CLIENT_STATUS_SUCCESS)
		{
			logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Transferred %lu bytes from client to server", gDataLen);

			gDataLen = 0;		// Mark that there is now no cached data waiting to be sent.
			gRetryCount = 0;	// Reset retry count
 		}
		else
		{
			if (result == CLIENT_ERROR_NO_OUTBUF)
			{
				logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Failed to send %lu bytes to server - WinStationDriver.CLIENT_ERROR_NO_OUTBUF - Retrying...", gDataLen);
				result = CLIENT_STATUS_ERROR_RETRY;

			}
			else if (result == CLIENT_ERROR_BUFFER_STILL_BUSY)
			{
				logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "Failed to send %lu bytes to server - WinStationDriver.CLIENT_ERROR_BUFFER_STILL_BUSY - Retrying...", gDataLen);
				result = CLIENT_STATUS_ERROR_RETRY;
			}
			else
				logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to send %lu bytes to server - WinStationDriver.%s() failed - Fatal Error!", gDataLen, g_fIsHpc && g_pSendData ? "SendData" : "QueueVirtualWrite");
		}
	}
	else
		result = CLIENT_STATUS_NO_DATA;

	free(methodDesc);

	return result;
}

DWORD WINAPI ClientPoller(LPVOID lpParameter)
{
	char methodDesc[] = "ClientPoller";

	if (connected)
	{
		int sleepMin = 40;		// Min milliseconds between attempts to read data from client (poller's responsiveness to being reset). 
		int sleepMax = 500;		// Max milliseconds between attempts to read data from client.
		int maxSleepCount = sleepMax / sleepMin;
		int sleepCount = 0;
		int i = 0;
		int quietPollsCount = 0;
		int result = CLIENT_STATUS_SUCCESS;

		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Started");

		while (connected)
		{
			if ((connected = (shmem == NULL || *shmem != 0)))	// Any problem accessing shared memory here is taken as indication that engine has died.
			{
				result = Client2Server(CHANNEL_NAME, clientPipe, channelInfo);

				if (connected)
				{
					// We gradually increase the polling period (up to sleepMax) as long as no data is available from the client.
					// The poller can be reset anytime, causing it to almost immediately revert, temporarily, to its highest polling frequency.
					// The maximum possible uninterruptible sleep is sleepMin milliseconds, i.e the poller will always respond to being reset within that time.
					// It is reset automatically after every time data is transferred.
					// It can also be reset anytime, manually, by other threads - using global variable: gSleepTimeMultiplier .

					if (gResetPoller)
					{
						gResetPoller = FALSE;
						quietPollsCount = 0;
					}
					else if (result == CLIENT_STATUS_SUCCESS)
					{
						quietPollsCount = 0;
					}
					else if (result == CLIENT_STATUS_NO_DATA || result == CLIENT_STATUS_ERROR_RETRY)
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
					else // Fatal Error
						connected = FALSE;
				}
			}
			else
				logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Connection to client (Scapa engine) has failed unexpectedly.");
		}

		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Finished!");
	}
	else
		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Started, but not connected to client - so finished immediately!");

	return 0;
}



/*******************************************************************************
 *
 *  DriverClose
 *
 *  The user interface calls VdClose to close a Vd before unloading it.
 *
 * ENTRY:
 *    pVd (input)
 *       pointer to procotol driver data structure
 *    pVdClose (input/output)
 *       pointer to the structure DLLCLOSE
 *
 * EXIT:
 *    CLIENT_STATUS_SUCCESS - no error
 *
 ******************************************************************************/
int DriverClose(PVD pVd, PDLLCLOSE pVdClose, PUINT16 puiSize)
{
	char methodDesc[] = "DriverClose";

	if (logger && logData)
		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Cleaning up Client connection (connected = %s)", connected ? "true" : "false");

	connected = FALSE;

	if (clientPollerThread && WaitForSingleObject(clientPollerThread, 1000) != WAIT_OBJECT_0)
	{
		TerminateThread(clientPollerThread, 0);
		clientPollerThread = NULL;
	}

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

	if (gData)
	{
		free(gData);
		gData = NULL;
	}

	if (logger && logData)
	{
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Closing ICAChannel log file.");

		logger->finalise(logData);
		delete logData;
		delete(logger);
	}

	return CLIENT_STATUS_SUCCESS;
}


/*******************************************************************************
 *
 *  DriverInfo
 *
 *    This routine is called to get module information
 *
 * ENTRY:
 *    pVd (input)
 *       pointer to virtual driver data structure
 *    pVdInfo (output)
 *       pointer to the structure DLLINFO
 *
 * EXIT:
 *    CLIENT_STATUS_SUCCESS - no error
 *
 ******************************************************************************/
int DriverInfo(PVD pVd, PDLLINFO pVdInfo, PUINT16 puiSize)
{
	USHORT ByteCount;
	PClientInfo pVdData;
	PMODULE_C2H pHeader;
	PVDFLOW pFlow;

	ByteCount = sizeof(ClientInfo);

	*puiSize = sizeof(DLLINFO);

	/*
	 *  Check if buffer is big enough
	 *  If not, the caller is probably trying to determine the required
	 *  buffer size, so return it in ByteCount.
	 */
	if (pVdInfo->ByteCount < ByteCount)
	{
		pVdInfo->ByteCount = ByteCount;

		logger->Log(NULL, LOG_DEBUG, 0, "DriverInfo", logData, "Buffer too small (caller is probably trying to determine size).");

		return(CLIENT_ERROR_BUFFER_TOO_SMALL);
	}

	/* Initialize default data */
	pVdInfo->ByteCount = ByteCount;
	pVdData = (PClientInfo)pVdInfo->pBuffer;
	memset(pVdData, 0, ByteCount);

	/* Initialize module header */
	pHeader = &pVdData->Header.Header;
	pHeader->ByteCount = ByteCount;
	pHeader->ModuleClass = Module_VirtualDriver;

	pHeader->VersionL = VCDRIVER_VER_LO;
	pHeader->VersionH = VCDRIVER_VER_HI;
	//strcpy((char*)(pHeader->HostModuleName), "ICA"); /* max 8 characters */	// unsafe
	strcpy_s((char*)(pHeader->HostModuleName), sizeof(pHeader->HostModuleName), "ICA"); // max 8 characters

	/* Initialize virtual driver header */
	pVdData->Header.ChannelMask = pVd->ChannelMask;

	pFlow = &pVdData->Header.Flow;
	pFlow->BandwidthQuota = 0;
	pFlow->Flow = VirtualFlow_None;

	/* add our own data */
	pVdData->usMaxDataSize = gusMaxDataSize;

	logger->Log(NULL, LOG_DEBUG, 0, "DriverInfo", logData, "Success.");

	return CLIENT_STATUS_SUCCESS;
}

/*******************************************************************************
 *
 *  DriverQueryInformation
 *
 *   Required vd function.
 *
 * ENTRY:
 *    pVd (input)
 *       pointer to virtual driver data structure
 *    pVdQueryInformation (input/output)
 *       pointer to the structure VDQUERYINFORMATION
 *
 * EXIT:
 *    CLIENT_STATUS_SUCCESS - no error
 *
 ******************************************************************************/
int DriverQueryInformation(PVD pVd, PVDQUERYINFORMATION pVdQueryInformation, PUINT16 puiSize)
{
	*puiSize = sizeof(VDQUERYINFORMATION);

	logger->Log(NULL, LOG_DEBUG, 0, "DriverQueryInformation", logData, "Success.");

	return CLIENT_STATUS_SUCCESS;
}

/*******************************************************************************
 *
 *  DriverSetInformation
 *
 *   Required vd function.
 *
 * ENTRY:
 *    pVd (input)
 *       pointer to virtual driver data structure
 *    pVdSetInformation (input/output)
 *       pointer to the structure VDSETINFORMATION
 *
 * EXIT:
 *    CLIENT_STATUS_SUCCESS - no error
 *
 ******************************************************************************/
int DriverSetInformation(PVD pVd, PVDSETINFORMATION pVdSetInformation, PUINT16 puiSize)
{
	if (logger && logData)
		logger->Log(NULL, LOG_DEBUG, 0, "DriverSetInformation", logData, "Success - VdInformationClass:%d%s", pVdSetInformation->VdInformationClass, pVdSetInformation->VdInformationClass == _VDINFOCLASS::VdDisableModule ? " (Connection Closing)" : "");

	return CLIENT_STATUS_SUCCESS;
}

/*******************************************************************************
 *
 *  DriverGetLastError
 *
 *   Queries error data.
 *   Required vd function.
 *
 * ENTRY:
 *    pVd (input)
 *       pointer to virtual driver data structure
 *    pLastError (output)
 *       pointer to the error structure to return (message is currently always
 *       NULL)
 *
 * EXIT:
 *    CLIENT_STATUS_SUCCESS - no error
 *
 ******************************************************************************/
int DriverGetLastError(PVD pVd, PVDLASTERROR pLastError)
{
	logger->Log(NULL, LOG_INFO, 0, "DriverGetLastError", logData, "DriverGetLastError:[%d]", pVd->LastError);

	/* Interpret last error and pass back code and string data */
	pLastError->Error = pVd->LastError;
	pLastError->Message[0] = '\0';

	return CLIENT_STATUS_SUCCESS;
}