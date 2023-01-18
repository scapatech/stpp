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

DWORD WINAPI ClientPoller(LPVOID lpParameter);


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

Logger *logger;
LoggerUser *logData;
int* shmem = NULL;
HANDLE clientPipe = NULL;
VCInfo channelInfo;
USHORT gusMaxDataSize;
BOOL connected = FALSE;
int sleepTime = 10;
BOOL throttle = FALSE;
HANDLE hThread = NULL;

void Server2Client(char* channelDesc, HANDLE pipe, PVOID pVd, USHORT uChan, LPBYTE pBuf, USHORT len);
int Client2Server(char* channelDesc, HANDLE pipe, VCInfo vcInfo, BOOL checkThrottle);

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
	logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "%sScapa client (test engine) detected.", connected?"":"No ");

	*puiSize = sizeof(VDOPEN);

	memset(&channelInfo, 0, sizeof(VCInfo));
		
	wdQueryInfo.WdInformationClass = WdOpenVirtualChannel;
	wdQueryInfo.pWdInformation = &openVirtualChannel;
	wdQueryInfo.WdInformationLength = sizeof(OPENVIRTUALCHANNEL);
    		
	openVirtualChannel.pVCName = ICA_CHANNEL_NAME;

	uiSize = sizeof(WDQUERYINFORMATION);

	if ((sts = VdCallWd(pVd, WDxQUERYINFORMATION, &wdQueryInfo, &uiSize)) == CLIENT_STATUS_SUCCESS)
	{
		WDSETINFORMATION	wdSetInfo;
		VDWRITEHOOK			vdWriteHook;

		channelInfo.gusVirtualChannelNum = openVirtualChannel.Channel;

		pVdOpen->ChannelMask = (1L << channelInfo.gusVirtualChannelNum);
			
		pVd->pPrivate = NULL; // pointer to private data, if needed

		//
		//	Register write hooks for our virtual channel
		//

		vdWriteHook.Type  = channelInfo.gusVirtualChannelNum;
		vdWriteHook.pVdData = pVd;
		vdWriteHook.pProc = (PVDWRITEPROCEDURE) Channel_ICADataArrival;
			
		wdSetInfo.WdInformationClass  = WdVirtualWriteHook;
		wdSetInfo.pWdInformation      = &vdWriteHook;
		wdSetInfo.WdInformationLength = sizeof(VDWRITEHOOK);
    
		uiSize = sizeof(WDSETINFORMATION);

		if ((sts = VdCallWd(pVd, WDxSETINFORMATION, &wdSetInfo, &uiSize)) == CLIENT_STATUS_SUCCESS)
		{
			VDWRITEHOOKEX      vdwhex;					// struct for getting more engine information, used by HPC

			// Grab pointers to functions to use to send data to the host

			channelInfo.pWd						= vdWriteHook.pWdData;
			channelInfo.pQueueVirtualWriteProc	= vdWriteHook.pQueueVirtualWriteProc;
			channelInfo.pOutBufReserve			= vdWriteHook.pOutBufReserveProc;
			channelInfo.pOutBufAppend			= vdWriteHook.pOutBufAppendProc;
			channelInfo.pOutBufWrite			= vdWriteHook.pOutBufWriteProc;
			channelInfo.pAppendVdHeader			= vdWriteHook.pAppendVdHeaderProc;

			//
			//  ALL MEMORY MUST BE ALLOCATED DURING INITIALIZATION.
			//  Allocate a single buffer to respond to the ping request.
			//  This example shows use of the MaximumWriteSize returned via
			//  the previous call.
			//  Subtract one because the first byte is used internally by the
			//  WD for the channel number.  We are given a pointer to the
			//  second byte.
			//
			gusMaxDataSize = vdWriteHook.MaximumWriteSize - 1;

			// Do extra initialization to determine if we are talking to an HPC client

			wdSetInfo.WdInformationClass = WdVirtualWriteHookEx;
			wdSetInfo.pWdInformation = &vdwhex;
			wdSetInfo.WdInformationLength = sizeof(VDWRITEHOOKEX);
			vdwhex.usVersion = HPC_VD_API_VERSION_LEGACY;				// Set version to 0; older clients will do nothing

			if ((sts = VdCallWd(pVd, WDxQUERYINFORMATION, &wdSetInfo, &uiSize)) == CLIENT_STATUS_SUCCESS)
			{
				if (HPC_VD_API_VERSION_LEGACY != vdwhex.usVersion)
				{
					WDSET_HPC_PROPERITES hpcProperties;

					logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "HPC (or later) Virtual Driver detected");

					// If the client is not the legacy version then we'll set HPC_VD_OPTIONS_NO_POLLING, and start our own client-polling thread (ClientPoller)

					hpcProperties.usVersion = HPC_VD_API_VERSION_V1; // HPC_VD_API_VERSION_LEGACY
					hpcProperties.pWdData = channelInfo.pWd;
					hpcProperties.ulVdOptions = HPC_VD_OPTIONS_NO_POLLING;
					wdSetInfo.WdInformationClass = WdHpcProperties;
					wdSetInfo.pWdInformation = &hpcProperties;
					wdSetInfo.WdInformationLength = sizeof(WDSET_HPC_PROPERITES);

					if ((sts = VdCallWd(pVd, WDxSETINFORMATION, &wdSetInfo, &uiSize)) == CLIENT_STATUS_SUCCESS)
					{
						if (connected)
						{	
							DWORD tid = 0;

							// Start ClientPoller thread
							if (!(connected = (hThread = CreateThread(NULL, 0, &ClientPoller, NULL, 0, &tid)) != NULL))
								logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Scapa ICA virtual channel '%s' - ClientPoller initialisation failed - System.CreateThread() failed", CHANNEL_NAME);
						}
					}
					else
						logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Scapa ICA virtual channel initialisation (hpc detection) failed - Virtual driver call VdCallWd(WDSETINFORMATION) failed - ErrCode:[%d]", sts);
				}
				else
					logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Legacy (pre HPC) Virtual Driver detected");

				if (sts == CLIENT_STATUS_SUCCESS)
				{
					// Get tunable parameters from the Ping section of the MODULE.INI file. */
					//gusPingCount = (USHORT)miGetPrivateProfileInt(INI_PING_VDSECTION, INI_PING_PINGCOUNT, DEF_PING_PINGCOUNT);

					logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Scapa ICA virtual channel '%s' intialised successfully", openVirtualChannel.pVCName);
				}
			}
			else
				logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Scapa ICA virtual channel initialisation (hpc detection) failed - Virtual driver call VdCallWd(WDQUERYINFORMATION) failed - ErrCode:[%d]", sts);
		}
		else
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Scapa ICA virtual channel initialisation failed - Virtual driver call VdCallWd(WDSETINFORMATION) failed - ErrCode:[%d]", sts);
	}
	else
		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Scapa ICA virtual channel initialisation failed - Virtual driver call VdCallWd(WDQUERYINFORMATION) failed - ErrCode:[%d]", sts);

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
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Failure - Scapa ICA virtual channel driver initialisation failed - %sScapa test engine detected%s", connected?"":"No ", connected?" and informed":"");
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
	if(connected)
		Server2Client(CHANNEL_NAME, clientPipe, pVd, uChan, pBuf, Length);
	else if ((logData->logLevel >= LOG_DEBUG))
		logger->Log(NULL, LOG_DEBUG, 0, "Channel_ICADataArrival", logData, "Scapa client (test engine) is not connected.");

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

	logger->Log(NULL, LOG_DEBUG, 0, "DriverPoll", logData, "Started.");

	if(connected)
	{
		logger->Log(NULL, LOG_DEBUG, 0, "DriverPoll", logData, "Sleeping for %d ms...", sleepTime ? sleepTime : 10);

		Sleep(sleepTime?sleepTime:10);

		if ((connected = (shmem == NULL || *shmem != 0)))
			result = Client2Server(CHANNEL_NAME, clientPipe, channelInfo, TRUE);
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
		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Cleaning up Client connection (connected = %s)", connected?"true":"false");

	connected = FALSE;

	if (hThread && WaitForSingleObject(hThread, 1000) != WAIT_OBJECT_0)
	{
		TerminateThread(hThread, 0);
		hThread = NULL;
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
    if ( pVdInfo->ByteCount < ByteCount ) 
	{
        pVdInfo->ByteCount = ByteCount;

		logger->Log(NULL, LOG_DEBUG, 0, "DriverInfo", logData, "Buffer too small (caller is probably trying to determine size).");

        return( CLIENT_ERROR_BUFFER_TOO_SMALL );
    }

    /* Initialize default data */
    pVdInfo->ByteCount = ByteCount;
    pVdData = (PClientInfo) pVdInfo->pBuffer;
    memset( pVdData, 0, ByteCount );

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

void Server2Client(char* channelDesc, HANDLE pipe, PVOID pVd, USHORT uChan, LPBYTE pBuf, USHORT len)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(channelDesc) + 16));
	DWORD written = 0;

	sprintf(methodDesc, "Server2Client(%s)\0", channelDesc);

	if (IO(FALSE, pipe, NULL, logger, logData, methodDesc, pBuf, len, &written, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR) == MESSAGE_SUCCESS)
		logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Transferred %d bytes from server to client", len);

	free(methodDesc);
}

int Client2Server(char* channelDesc, HANDLE pipe, VCInfo vcInfo, BOOL checkThrottle)
{
	int result = CLIENT_ERROR_VCDRIVER;
	DWORD available = 0;
	BYTE *data = NULL;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(channelDesc) + 16));

	sprintf(methodDesc, "Client2Server(%s)\0", channelDesc);

	SetLastError(0);

	// Read data off pipe from client (test engine)
	if (ReadFromPipe(methodDesc, NULL, logger, logData, pipe, &available, &data, gusMaxDataSize - 4))
	{
		if (available)
		{
			if (checkThrottle)
				CheckThrottle(available, data, &throttle, &sleepTime);

			// Send data across ICA virtual channel to server (metagent)
			if (vcInfo.pOutBufReserve(vcInfo.pWd, (USHORT)(available + 4)))
			{
				logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Read %lu bytes from client, but failed to send them to server. ICA_VC.pOutBufReserve() failed", available);
				result = CLIENT_STATUS_ERROR_RETRY;
			}
			else
			{
				// Append ICA Virtual write header
				if ((result = vcInfo.pAppendVdHeader(vcInfo.pWd, vcInfo.gusVirtualChannelNum, (USHORT)available)) == CLIENT_STATUS_SUCCESS)
				{
					// Append the ping packet
					if ((result = vcInfo.pOutBufAppend(vcInfo.pWd, (LPBYTE)data, (USHORT)available)) == CLIENT_STATUS_SUCCESS)
					{
						// Write the buffer
						if ((result = vcInfo.pOutBufWrite(vcInfo.pWd)) == CLIENT_STATUS_SUCCESS)
							logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Transferred %lu bytes from client to server", available);
						else
							logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Read %lu bytes from client, but failed to send them to server. ICA_VC.pOutBufWrite() failed", available);
					}
					else
						logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Read %lu bytes from client, but failed to send them to server. ICA_VC.pOutBufAppend() failed", available);
				}
				else
					logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Read %lu bytes from client, but failed to send them to server. ICA_VC.pAppendVdHeader() failed", available);
			}
		}
		else
			result = CLIENT_STATUS_SUCCESS;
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
		DWORD available = 0;
		int pollsSinceLastData = 0;
		BOOL clientConnected = FALSE;

		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Started");

		while (connected)
		{
			clientConnected = FALSE;

			if ((clientConnected = (shmem == NULL || *shmem != 0)))	// Any problem accessing shared memory here is taken as indication that engine has died.
			{
				available = 0;

				// Failure while reading from named-pipe connection to engine is taken as indication that engine has died.

				if ((clientConnected = (Client2Server(CHANNEL_NAME, clientPipe, channelInfo, TRUE) == CLIENT_STATUS_SUCCESS)))
					if ((pollsSinceLastData = available ? 0 : (pollsSinceLastData >= 10 ? 10 : (pollsSinceLastData + 1))))
						Sleep(10 * pollsSinceLastData); // Sleep for between 0 and 100 ms
			}

			if (!clientConnected)
			{
				logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Connection to client (Scapa engine) has failed unexpectedly.");

				//logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Connection to client (Scapa engine) has failed unexpectedly. Closing Scapa ICA virtual channel");
				//CloseVirtualChannels(methodDesc);

				connected = clientConnected;
			}
		}

		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Finished!");
	}
	else
		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Started, but not connected to client - so finished immediately!");

	return 0;
}

