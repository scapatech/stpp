/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1999
 *
 * File: sniffshare.c
 * Component: API Sniffer DLL  Share
 * Overview: 
 * Author: B. Younger (BY), L. J. Clarke (LJC)
 * Revisions: 
 *
 * Modification History
 * ---------------------------------------------------------------------
 * Date      Author         Project      Brief Description
 *
 * 30Apr02   M.Tolentino    Remedy       Added SniffServiceRequestedTS,
 *                                       SniffServiceRequestedExtendedTS,
 *                                       SniffServiceRespondedTS.
 *
 ***********************************************************************/

#include "sniffshare.h"

#include <stdio.h>
#include <stdarg.h>
#include <stdlib.h>
#include <windows.h>
#include <winbase.h>
#include <winsock.h>
#include <time.h>
#include <sys/timeb.h>
#include <process.h>
#include <wincon.h>

#define SNIFF_ERROR_NONE          (0X00000000)
#define SNIFF_ERROR_CONNECTED     (0X80000000)
#define SNIFF_ERROR_UNCONNECTED   (0X80000001)
#define SNIFF_ERROR_DISCONNECTED  (0X80000002)
#define SNIFF_ERROR_BADKIND       (0X80000003)
#define SNIFF_ERROR_BADPORT       (0X80000004)
#define SNIFF_ERROR_NOTINIT       (0X80000005)
#define SNIFF_ERROR_STARTUP       (0X80000006)
#define SNIFF_ERROR_CLEANUP       (0X80000007)
#define SNIFF_ERROR_ALLOC         (0X80000008)
#define SNIFF_ERROR_VARARGT       (0X80000009)
#define SNIFF_ERROR_UNKNOWN       (0X80000010)
#define SNIFF_ERROR_TRANSMIT      (0X80000011)

typedef struct /* anon */
{
	BOOL  enabled;
	char  host[100];
	char  port[100];
    char  test[100];
} SHDATA, *LPSHDATA;

typedef struct /* anon */
{
	int counter;
	int ident;
} SHMEM_INDENT, *LPSHMEM_IDENT;

typedef struct /* anon */
{
	DWORD counter;
	SHDATA data;
} SHMEM, *LPSHMEM;

#define MUTEX_NAME "Global\\ScapaSnifferMutexObject"
#define SHMEM_NAME "Global\\ScapaSnifferShMemObject"

typedef struct
{
  BOOL   server;
  char   host[256];
  char   port[7];
  SOCKET s;
  SOCKET a;
} SOCK;

typedef struct
{
  BYTE *data;
  int length;
  int offset;
} DataBuffer;

typedef struct
{
  SOCK SnifferSock;
  BOOL enabled;

  HANDLE hMutex;
  HKEY hFileMapping;
  LPSHMEM lpShMem;
  DWORD   counter;
  SHDATA  shData;

  int nextIdent;
  int pid;
  char ethernetAddress[12];
} ARRSHARE;

typedef struct
{
	DWORD threadID;
	int nestLevel;
	SNIFFIDENT ident;
	DataBuffer dataBuffer;
	BOOL snifferEnabled;
} ConcurrentThreads;

#define MAX_THREADS 1000
static ConcurrentThreads concurrentThreads[MAX_THREADS];

static BOOL shmem_startup(void);
static void shmem_cleanup(void);

static BOOL setEthernetAddress(void);

int sock_startup(void);
int sock_cleanup(void);
int sock_create(SOCK *sock, char *host, char *port);
int sock_connect(SOCK *sock);
int sock_disconnect(SOCK *sock);
int sock_delete(SOCK *sock);
int sock_send(SOCK *sock, void *buf, int nob);
int sock_recv(SOCK *sock, void *buf, int nob);

void packMethod(DataBuffer *, int, int);
void packTimestamp(DataBuffer *);
void packSystemTimestamp(DataBuffer *);
LONGLONG getCurrentTimeMillis(void);
void packString(DataBuffer *, char*);
void packShort(DataBuffer *, short);
void packInt(DataBuffer *, int);
void packFloat(DataBuffer *, float);
void packDouble(DataBuffer *, double);
void packLong(DataBuffer *, LONGLONG);
void packPointer(DataBuffer *, void *);
void packByte(DataBuffer *, unsigned char);

static int transmitEvent(short eventType, DataBuffer *pDataBuffer) ;
void initialiseBuffer(DataBuffer *pDataBuffer);

static ARRSHARE arrshare;

CRITICAL_SECTION critsec1, critsec2, critsec3, critsec4;

char errorFile[1024] = "c:\\temp\\scapa_interceptor.log";

typedef struct _ASTAT_
{

  ADAPTER_STATUS adapt;
  NAME_BUFFER    NameBuff [30];

}ASTAT, * PASTAT;

ASTAT Adapter;

// Static constant to remove time skew between FILETIME and POSIX
// time. POSIX and Win32 use different epochs (Jan. 1, 1970 v.s. Jan. 1, 1601). 
const FILETIME FILETIME_to_timval_skew = {0xd53e8000, 0x19db1de};


BOOL APIENTRY DllMain( HANDLE hModule, DWORD dwReason, LPVOID lpReserved)
{
	switch (dwReason)
	{
		case DLL_PROCESS_ATTACH:
		{
			HKEY hkScapa;
			DWORD sz;
			char rootDir[1024];

			struct _timeb timebuffer;

			if (RegOpenKeyEx(HKEY_LOCAL_MACHINE, "SOFTWARE\\Scapa Express", 0, KEY_READ, &hkScapa) == ERROR_SUCCESS)
			{
				if (RegQueryValueEx(hkScapa, "RootDir", NULL, NULL, (LPBYTE)rootDir, &sz) == ERROR_SUCCESS)
				{
					sprintf(rootDir + (int)strlen(rootDir), "\\interceptor.log");

					memset(errorFile, 0, 1024);
					
					sprintf(errorFile, rootDir);
				}
			}

		    arrshare.counter = (DWORD)(-1);
		    arrshare.enabled = FALSE;

			/* This process is identified to the collator by a combination of 
			 * the processId and the millisecond at which it started. This is 
			 * not guaranteed to be unique across all processes started on this
			 * machine during one capture session, but clashes are fairly unlikely
			 * so it will have to do for now - THIS SHOULD BE FIXED */
			_ftime( &timebuffer );
			arrshare.pid = _getpid() + timebuffer.millitm;

			setEthernetAddress();

			shmem_startup();

			InitializeCriticalSection(&critsec1);
			InitializeCriticalSection(&critsec2);
			InitializeCriticalSection(&critsec3);
			InitializeCriticalSection(&critsec4);

			arrshare.nextIdent = 1;

			{
				int i;

				for (i=0; i<MAX_THREADS; i++)
				{
					concurrentThreads[i].threadID = 0;
					concurrentThreads[i].nestLevel = 0;
					initialiseBuffer(&(concurrentThreads[i].dataBuffer));
					concurrentThreads[i].ident = 0;
					concurrentThreads[i].snifferEnabled = FALSE;
				}
			}

			break;
		}

		case DLL_PROCESS_DETACH:
		{
			DeleteCriticalSection(&critsec1);
			DeleteCriticalSection(&critsec2);
			DeleteCriticalSection(&critsec3);
			DeleteCriticalSection(&critsec4);
			
			{
				int i;

				for (i = 0; i < MAX_THREADS; i++)
				{
					if(concurrentThreads[i].dataBuffer.data != NULL)
					{
						free(concurrentThreads[i].dataBuffer.data);
					}
				}
			}

			shmem_cleanup();
			
		    arrshare.counter = (DWORD)(-1);
		    arrshare.enabled = FALSE;

			break;
		}

		/* only interested in process attachment */
		case DLL_THREAD_ATTACH:
            /* fall through */
		case DLL_THREAD_DETACH:
			break;

		default:
			return FALSE;
			break;
	}

	return TRUE;
}

static BOOL setEthernetAddress()
{
	NCB Ncb;
	UCHAR uRetCode;
	LANA_ENUM   lenum;

	memset( &Ncb, 0, sizeof(Ncb) );
	Ncb.ncb_command = NCBENUM;
	Ncb.ncb_buffer = (UCHAR *)&lenum;
	Ncb.ncb_length = sizeof(lenum);
	
	if ((uRetCode = Netbios( &Ncb )) != 0)
	{
		char msg[256];
		sprintf(msg, "The NCBENUM return code is: 0x%x", uRetCode);
		logError("setEthernetAddress", msg);
		
		return FALSE;
	}		

	memset( &Ncb, 0, sizeof(Ncb) );
	Ncb.ncb_command = NCBRESET;
	Ncb.ncb_lana_num = lenum.lana[0];

	if ((uRetCode = Netbios( &Ncb )) !=0)
	{
		char msg[256];
		sprintf(msg, "The NCBRESET return code is: 0x%x", uRetCode);
		logError("setEthernetAddress", msg);
		return FALSE;
	}

	memset( &Ncb, 0, sizeof (Ncb) );
	Ncb.ncb_command = NCBASTAT;
	Ncb.ncb_lana_num = lenum.lana[0];

	strcpy( Ncb.ncb_callname,  "*               " );
	Ncb.ncb_buffer = (char *) &Adapter;
	Ncb.ncb_length = sizeof(Adapter);

	if ((uRetCode = Netbios( &Ncb )) != 0)
	{
		char msg[256];
		sprintf(msg, "The NCBASTAT return code is: 0x%x", uRetCode);
		logError("setEthernetAddress", msg);
		return FALSE;
	}
	
	sprintf(arrshare.ethernetAddress, "%02x%02x%02x%02x%02x%02x\n", Adapter.adapt.adapter_address[0], Adapter.adapt.adapter_address[1], Adapter.adapt.adapter_address[2], Adapter.adapt.adapter_address[3], Adapter.adapt.adapter_address[4], Adapter.adapt.adapter_address[5]);

	return TRUE;
}

void serialiseArguments(va_list marker, char *format, DataBuffer *dataBuffer)
{
	int i;

	for (i = 0; format[i]; i++)
	{
		switch (format[i])
		{
			case 'B':
			{
				signed char val = va_arg(marker, signed char);	
				packByte(dataBuffer, val);
				break;
			}
			case 'S':
			{
				signed short val = va_arg(marker, signed short);
				packShort(dataBuffer, val);
				break;
			}
			case 'I':
			{
				signed int val = va_arg(marker, signed int);
				packInt(dataBuffer, val);
				break;
			}
			case 'P':
			{
				void *val = va_arg(marker, void *);
				packPointer(dataBuffer, val);
				break;
			}
			case 'Z':
			{
				char *val = va_arg(marker, char *);
				packString(dataBuffer, val);
				break;
			}
			case 'L':
			{
				LONGLONG val = va_arg(marker, LONGLONG);
				packLong(dataBuffer, val);
				break;
			}
			case 'F':
			{
				float val = va_arg(marker, float);
				packFloat(dataBuffer, val);
				break;
			}
			case 'D':
			{
				double val = va_arg(marker, double);
				packDouble(dataBuffer, val);
				break;
			}
			default:
			{
				char buf[256];
				_snprintf(buf, 256, "unexpected format character '%c'",  format[i]);
				logError( "serialiseArguments", buf );
				break;
			}
		}
	}
}

SNIFFIDENT nextIdent()
{
	SNIFFIDENT ident;

	EnterCriticalSection(&critsec1);

	ident = arrshare.nextIdent++;
		
	LeaveCriticalSection(&critsec1);	

	return ident;
}	

int findConcurrentThread()
{
	int i;
	DWORD threadID = GetCurrentThreadId();

	EnterCriticalSection(&critsec1);

	for (i=0; i<MAX_THREADS; i++)
	{
		if (concurrentThreads[i].threadID == threadID)
		{
			break;
		}
	}
	
	LeaveCriticalSection(&critsec1);

	return i;
}

int threadStartsTransaction()
{
	int i = findConcurrentThread();

	EnterCriticalSection(&critsec1);

	if (i<MAX_THREADS)
	{
		concurrentThreads[i].nestLevel++;
	}
	else
	{
		for (i=0; i<MAX_THREADS; i++)
		{
			if (concurrentThreads[i].threadID == 0)
			{
				concurrentThreads[i].threadID = GetCurrentThreadId();
				concurrentThreads[i].nestLevel = 0;
				concurrentThreads[i].ident = nextIdent();
				concurrentThreads[i].dataBuffer.offset = 0;
				if (arrshare.enabled)
				{
					concurrentThreads[i].snifferEnabled = TRUE;
				}

				break;
			}
		}

		if (i==MAX_THREADS)
		{
			/* HANDLE ERROR */
			char buf[256];
			_snprintf(buf, 256, "SniffShare encountered too many concurrent service requests. Only %d allowed", MAX_THREADS );
			logError( "threadStartsTransaction", buf );
		}
	}
	
	LeaveCriticalSection(&critsec1);

	return i;
}

void threadCompletesTransaction()
{
	int i;
	DWORD threadID = GetCurrentThreadId();

	EnterCriticalSection(&critsec1);
	
	for (i=0; i<MAX_THREADS; i++)
	{
		if (concurrentThreads[i].threadID == threadID)
		{
			concurrentThreads[i].nestLevel--;

			if (concurrentThreads[i].nestLevel < 0)
			{
				concurrentThreads[i].threadID = 0;
				concurrentThreads[i].snifferEnabled = FALSE;
			}

	        /*LJC*/LeaveCriticalSection(&critsec1);
			return;
		}
	}
    
	LeaveCriticalSection(&critsec1);
}

int getNestLevel(void)
{
	int i;
	DWORD threadID = GetCurrentThreadId();

	EnterCriticalSection(&critsec1);
	
	for (i=0; i<MAX_THREADS; i++)
	{
		if (concurrentThreads[i].threadID == threadID)
		{
	        /*LJC*/LeaveCriticalSection(&critsec1);
			return concurrentThreads[i].nestLevel;
		}
	}

	LeaveCriticalSection(&critsec1);
	
	return 0;
}

static BOOL shmem_startup(void)
{
	arrshare.hMutex = OpenMutex(SYNCHRONIZE, FALSE, MUTEX_NAME);

	if (arrshare.hMutex == NULL) 
	{ 
		char msg[128];
		sprintf(msg, "DLL failed to load - Cannot open mutex [%d]", GetLastError());
		logError( "shmem_startup", msg );
		return FALSE;
	} 

	arrshare.hFileMapping = OpenFileMapping(FILE_MAP_ALL_ACCESS, FALSE, SHMEM_NAME);	

	if (arrshare.hFileMapping == NULL) 
	{ 
		char msg[128];
		sprintf(msg, "DLL failed to load - Cannot open file mapping [%d]", GetLastError());
		logError( "shmem_startup", msg );
		return FALSE;
	} 
 
	arrshare.lpShMem = MapViewOfFile(arrshare.hFileMapping, FILE_MAP_ALL_ACCESS, 0, 0, 0);
 
    if (arrshare.lpShMem == NULL) 
	{ 
		logError( "shmem_startup", "DLL failed to load - Cannot map view of file" );
		return FALSE;
	}
	
	return TRUE;
}

static void shmem_cleanup(void)
{
	//MessageBox(NULL, "shmem_cleanup", "sniffshare", MB_OK);

	if (! UnmapViewOfFile((LPVOID)(arrshare.lpShMem))) 
	{ 
		/* HANDLE ERROR */
		logError( "shmem_cleanup", "failed to unmap view of file" );
	}

	if (! CloseHandle(arrshare.hFileMapping))
	{
		/* HANDLE ERROR */
		logError( "shmem_cleanup", "failed to close fileMapping handle" );
	}

	if (! CloseHandle(arrshare.hMutex))
	{
		/* HANDLE ERROR */
		logError( "shmem_cleanup", "failed to close Mutex handle" );
	}
}

BOOL isCaptureEnabled(void)
{
	int i = findConcurrentThread();

	if (i < MAX_THREADS)
	{		
		return concurrentThreads[i].snifferEnabled;
	}
	else
	{
		return FALSE;
	}
}

BOOL getCaptureEnabled(void)
{
	BOOL change = FALSE;

	EnterCriticalSection(&critsec4);

	if (WaitForSingleObject(arrshare.hMutex, INFINITE) != WAIT_OBJECT_0)
	{
		logError( "getCaptureEnabled", "Cannot wait mutex" );
		goto finish;
	}

    if (arrshare.counter != arrshare.lpShMem->counter)
	{
		change = TRUE;
		arrshare.counter = arrshare.lpShMem->counter;
		memcpy(&arrshare.shData, &arrshare.lpShMem->data, sizeof(SHDATA));
	}

	if (! ReleaseMutex(arrshare.hMutex))
	{
		/* something to report really nasty error somewhere */
		logError( "getCaptureEnabled", "Cannot release mutex" );
	}

	if (change)
	{
		/* Display debug info in a dialog box
		{
			char buf[1024];

			_snprintf(buf, 1024, "$enabled = %d\n$host = = %s\n$port = %s\n$test = %s\n", arrshare.shData.enabled, arrshare.shData.host, arrshare.shData.port, arrshare.shData.test); 

			MessageBox(NULL, buf, "SNIFFSHARE", MB_OK);
		}
		*/

		if (arrshare.enabled)
		{
			/* drop broken connection  - HANDLE ERRORS */
			sock_disconnect(&arrshare.SnifferSock);
			sock_delete(&arrshare.SnifferSock);
			sock_cleanup();

			arrshare.enabled = FALSE;
		}

		if (arrshare.shData.enabled)
		{
			BOOL testPositive = FALSE;

			//MessageBox(NULL, GetCommandLine(), "SNIFFSHARE COMMANDLINE", MB_OK);

			if (strstr(GetCommandLine(), arrshare.shData.test) != NULL)
			{
				testPositive = TRUE;
			}

			if (testPositive || TRUE)
			{
				int error;

				//MessageBox(NULL, "Starting connection", "SNIFFSHARE", MB_OK);

				/* start the connection  - HANDLE ERRORS */
				error = sock_startup();
				if (error != SNIFF_ERROR_NONE)
				{
					logError( "getCaptureEnabled", "sock_startup fails" );
				}
				error = sock_create(&arrshare.SnifferSock, arrshare.shData.host, arrshare.shData.port);
				if (error != SNIFF_ERROR_NONE)
				{
					logError( "getCaptureEnabled", "sock_create fails" );
				}
				error = sock_connect(&arrshare.SnifferSock);
				if (error != SNIFF_ERROR_NONE)
				{
					logError( "getCaptureEnabled", "sock_connect fails" );
				}

				arrshare.enabled = TRUE;
				//MessageBox(NULL, "Enabled", "SNIFFSHARE", MB_OK);
			}
			else
			{
				//MessageBox(NULL, "Not Starting connection", "SNIFFSHARE", MB_OK);
			}

		}

		arrshare.counter = arrshare.lpShMem->counter;
	}

	finish:

	LeaveCriticalSection(&critsec4);
	
	return arrshare.enabled;
}

SNIFFIDENT SniffServiceRequested(char *method, char *format, ...)
{
    if (getCaptureEnabled())
	{
		int i = threadStartsTransaction();

		if (i < MAX_THREADS)
		{
			if (concurrentThreads[i].nestLevel == 0)
			{
				va_list marker;
				
				int err;

				packString(&(concurrentThreads[i].dataBuffer), arrshare.ethernetAddress);
				packInt(&(concurrentThreads[i].dataBuffer), arrshare.pid);
				packTimestamp(&(concurrentThreads[i].dataBuffer));
				packInt(&(concurrentThreads[i].dataBuffer), concurrentThreads[i].ident);
				packString(&(concurrentThreads[i].dataBuffer), method);

				va_start(marker, format);
				serialiseArguments(marker, format, &(concurrentThreads[i].dataBuffer));
				va_end(marker);

				if((err = transmitEvent(SERVICE_REQUESTED_INTERCEPT_EVENT, &(concurrentThreads[i].dataBuffer))) != SNIFF_ERROR_NONE)
				{
					/* HANDLE ERROR */
					logError( "SniffServiceRequested", "TransmitEvent failed" );
				}

				return concurrentThreads[i].ident;
			}

			return nextIdent();
		}

		return SNIFF_FAIL;
	}

	return 0;
}

SNIFFIDENT SniffServiceRequestedTS(char *method, LONGLONG t, char *format, ...)
/**
 This function is the same as SniffServiceRequested except that it allows the calling component
 to supply the timestamp, rather than letting sniffshare create its own timestamp. 
 These timestamps are the mechanism by which Scapa calculates connector call durations and, more
 importantly, the wait times between connector calls.
*/
{
    if (getCaptureEnabled())
	{
		int i = threadStartsTransaction();

		if (i < MAX_THREADS)
		{
			if (concurrentThreads[i].nestLevel == 0)
			{
				va_list marker;
				
				int err;

				packString(&(concurrentThreads[i].dataBuffer), arrshare.ethernetAddress);
				packInt(&(concurrentThreads[i].dataBuffer), arrshare.pid);
				packLong(&(concurrentThreads[i].dataBuffer), t);
				packInt(&(concurrentThreads[i].dataBuffer), concurrentThreads[i].ident);
				packString(&(concurrentThreads[i].dataBuffer), method);

				va_start(marker, format);
				serialiseArguments(marker, format, &(concurrentThreads[i].dataBuffer));
				va_end(marker);

				if((err = transmitEvent(SERVICE_REQUESTED_INTERCEPT_EVENT, &(concurrentThreads[i].dataBuffer))) != SNIFF_ERROR_NONE)
				{
					/* HANDLE ERROR */
					logError( "SniffServiceRequested", "TransmitEvent failed" );
				}

				return concurrentThreads[i].ident;
			}

			return nextIdent();
		}

		return SNIFF_FAIL;
	}

	return 0;
}

SNIFFIDENT SniffServiceRequestedExtended(char *method, char *format, ...)
{
    if (getCaptureEnabled())
	{
		int i = threadStartsTransaction();

		if (i < MAX_THREADS)
		{
			if (concurrentThreads[i].nestLevel == 0)
			{
				va_list marker;
				
				packString(&(concurrentThreads[i].dataBuffer), arrshare.ethernetAddress);
				packInt(&(concurrentThreads[i].dataBuffer), arrshare.pid);
				packTimestamp(&(concurrentThreads[i].dataBuffer));
				packInt(&(concurrentThreads[i].dataBuffer), concurrentThreads[i].ident);
				packString(&(concurrentThreads[i].dataBuffer), method);

				va_start(marker, format);
				serialiseArguments(marker, format, &(concurrentThreads[i].dataBuffer));
				va_end(marker);

				return concurrentThreads[i].ident;
			}

			return nextIdent();
		}

		return SNIFF_FAIL;
	}

	return 0;
}

SNIFFIDENT SniffServiceRequestedExtendedTS(char *method, LONGLONG t, char *format, ...)
{
    if (getCaptureEnabled())
	{
		int i = threadStartsTransaction();

		if (i < MAX_THREADS)
		{
			if (concurrentThreads[i].nestLevel == 0)
			{
				va_list marker;
				
				packString(&(concurrentThreads[i].dataBuffer), arrshare.ethernetAddress);
				packInt(&(concurrentThreads[i].dataBuffer), arrshare.pid);
				packLong(&(concurrentThreads[i].dataBuffer), t);
				packInt(&(concurrentThreads[i].dataBuffer), concurrentThreads[i].ident);
				packString(&(concurrentThreads[i].dataBuffer), method);

				va_start(marker, format);
				serialiseArguments(marker, format, &(concurrentThreads[i].dataBuffer));
				va_end(marker);

				return concurrentThreads[i].ident;
			}

			return nextIdent();
		}

		return SNIFF_FAIL;
	}

	return 0;
}

void SniffServiceRequestedAppend(SNIFFIDENT sniffIdent, char *format, ...)
{
	if (sniffIdent != SNIFF_FAIL)
	{
		int i = findConcurrentThread();

		if (concurrentThreads[i].snifferEnabled)
		{
			if (concurrentThreads[i].nestLevel == 0)
			{
				va_list marker;

				va_start(marker, format);
				serialiseArguments(marker, format, &(concurrentThreads[i].dataBuffer));	
				va_end(marker);		
			}
		}
	}
}

void SniffServiceRequestedFinal(SNIFFIDENT sniffIdent)
{
	if (sniffIdent != SNIFF_FAIL)
	{
		int i = findConcurrentThread();

		if (concurrentThreads[i].snifferEnabled)
		{
			if (concurrentThreads[i].nestLevel == 0)
			{
				int err;

				if ((err = transmitEvent(SERVICE_REQUESTED_INTERCEPT_EVENT, &(concurrentThreads[i].dataBuffer))) != SNIFF_ERROR_NONE)
				{
					/* HANDLE ERROR */
					logError( "SniffServiceRequestedFinal", "transmit failed" );
				}
			}
		}
	}
}

void SniffServiceResponded(int sniffIdent, int status, char *format, ...)
{
	if (sniffIdent != SNIFF_FAIL)
	{
		int i = findConcurrentThread();

		if (concurrentThreads[i].snifferEnabled)
		{
			if (concurrentThreads[i].nestLevel == 0)
			{
				va_list marker;
				int err;

				concurrentThreads[i].dataBuffer.offset = 0;

				packString(&(concurrentThreads[i].dataBuffer), arrshare.ethernetAddress);
				packInt(&(concurrentThreads[i].dataBuffer), arrshare.pid);
				packTimestamp(&(concurrentThreads[i].dataBuffer));
				packInt(&(concurrentThreads[i].dataBuffer), sniffIdent);
				packInt(&(concurrentThreads[i].dataBuffer), status);

				va_start(marker, format);
				serialiseArguments(marker, format, &(concurrentThreads[i].dataBuffer));
				va_end(marker);

				if ((err = transmitEvent(SERVICE_RESPONDED_INTERCEPT_EVENT, &(concurrentThreads[i].dataBuffer))) != SNIFF_ERROR_NONE)
				{
					/* HANDLE ERROR */
					logError( "SniffServiceResponded", "transmitEvent failed" );
				}	
			}

			threadCompletesTransaction();
		}
	}
}

void SniffServiceRespondedTS(int sniffIdent, LONGLONG t, int status, char *format, ...)
{
	if (sniffIdent != SNIFF_FAIL)
	{
		int i = findConcurrentThread();

		if (concurrentThreads[i].snifferEnabled)
		{
			if (concurrentThreads[i].nestLevel == 0)
			{
				va_list marker;
				int err;

				concurrentThreads[i].dataBuffer.offset = 0;

				packString(&(concurrentThreads[i].dataBuffer), arrshare.ethernetAddress);
				packInt(&(concurrentThreads[i].dataBuffer), arrshare.pid);
				packLong(&(concurrentThreads[i].dataBuffer), t);
				packInt(&(concurrentThreads[i].dataBuffer), sniffIdent);
				packInt(&(concurrentThreads[i].dataBuffer), status);

				va_start(marker, format);
				serialiseArguments(marker, format, &(concurrentThreads[i].dataBuffer));
				va_end(marker);

				if ((err = transmitEvent(SERVICE_RESPONDED_INTERCEPT_EVENT, &(concurrentThreads[i].dataBuffer))) != SNIFF_ERROR_NONE)
				{
					/* HANDLE ERROR */
					logError( "SniffServiceResponded", "transmitEvent failed" );
				}	
			}

			threadCompletesTransaction();
		}
	}
}


/* ARRGGH - this was supposed to be called if sniffer dlls are in terminal trouble
 * but now with mid tier we cant really be allowed to be in terminal trouble ...
 */
void SniffServiceTerminated(char *message)
{
	int err;

	DataBuffer buffer;

	initialiseBuffer(&buffer);

	buffer.offset = 0;

	packString(&buffer, arrshare.ethernetAddress);
	packInt(&buffer, arrshare.pid);
	packTimestamp(&buffer);
	packString(&buffer, message);

	if ((err = transmitEvent(INTERCEPTOR_TERMINATED_INTERCEPT_EVENT, &buffer)) != SNIFF_ERROR_NONE)
	{
		/* HANDLE ERROR */
		logError( "SniffServiceTerminated", "transmitEvent failed" );
	}	

	free(buffer.data);
}

int updateBufferSize(DataBuffer *dataBuffer, int required)
{
	while(dataBuffer->offset + required > dataBuffer->length)
	{
		dataBuffer->length *= 2;

        if((dataBuffer->data = realloc(dataBuffer->data, dataBuffer->length)) == NULL)
		{
			/* HANDLE ERROR */
			logError( "updateBufferSize", "out of memory, realloc failed" );
		}
	}

	return SNIFF_ERROR_NONE;
}

void packTimestamp(DataBuffer *dataBuffer)
{
	packSystemTimestamp(dataBuffer);

	/*
	LONGLONG ts;

	ts = (LONGLONG)GetTickCount();
	updateBufferSize(dataBuffer, sizeof(ts));
	memcpy((void*)&dataBuffer->data[dataBuffer->offset], (void*)&ts, sizeof(ts));
	dataBuffer->offset += sizeof(ts);		
	*/
}

void packSystemTimestamp(DataBuffer *dataBuffer)
{
	LONGLONG ts;

	ts = getCurrentTimeMillis();
	updateBufferSize(dataBuffer, sizeof(ts));
	memcpy((void*)&dataBuffer->data[dataBuffer->offset], (void*)&ts, sizeof(ts));
	dataBuffer->offset += sizeof(ts);		
}




LONGLONG getCurrentTimeMillis() 
{
	FILETIME file_time;
	ULARGE_INTEGER ularge_time;
	ULARGE_INTEGER uskew_time;
	__int64 i100nstime;
	__int64 ims;
	//char msg[1024];

	GetSystemTimeAsFileTime(&file_time);

	// Copy the resulting FILETIME structure to a ULARGE_INTEGER structure.
	ularge_time = *(ULARGE_INTEGER*)&file_time;
	uskew_time = *(ULARGE_INTEGER*)&FILETIME_to_timval_skew;

	ularge_time.QuadPart -= uskew_time.QuadPart;

	// Use normal 64-bit arithmetic on the ULARGE_INTEGER value 
	i100nstime = *(__int64 *)&ularge_time;
	
	// in 100 nano seconds 
	ims = i100nstime/10/1000;

	// in milli seconds

	/*
	// for your reference only 
	struct timeval tv; 
	
	// Convert 100ns units to seconds;
	tv.tv_sec = (long) (i100nstime / ((double) (10000 * 1000)));
	
	// Convert remainder to microseconds;
	tv.tv_usec = (long)((i100nstime % (10000 * 1000)) / 10);

	return ( 1000.0 * tv.tv_sec + 0.001 * tv.tv_usec ); 
	*/



	//sprintf(msg, "CurrentTimeMillis = %f", (LONGLONG)ims);
	//MessageBox(NULL, msg, "NewBoy", MB_OK);

	return((LONGLONG)ims); 
}

void packShort(DataBuffer *dataBuffer, short val)
{
	updateBufferSize(dataBuffer, sizeof(val));
	memcpy((void*)&dataBuffer->data[dataBuffer->offset], (void*)&val, sizeof(val));
	dataBuffer->offset += sizeof(val);
}

void packInt(DataBuffer *dataBuffer, int val)
{
	updateBufferSize(dataBuffer, sizeof(val));
	memcpy((void*)&dataBuffer->data[dataBuffer->offset], (void*)&val, sizeof(val));
	dataBuffer->offset += sizeof(val);
}

void packByte(DataBuffer *dataBuffer, unsigned char val)
{
	updateBufferSize(dataBuffer, sizeof(val));
	memcpy((void*)&dataBuffer->data[dataBuffer->offset], (void*)&val, sizeof(val));
	dataBuffer->offset += sizeof(val);
}

void packLong(DataBuffer *dataBuffer, LONGLONG val)
{
	updateBufferSize(dataBuffer, sizeof(val));
	memcpy((void*)&dataBuffer->data[dataBuffer->offset], (void*)&val, sizeof(val));
	dataBuffer->offset += sizeof(val);
}

void packFloat(DataBuffer *dataBuffer, float val)
{
	updateBufferSize(dataBuffer, sizeof(val));
	memcpy((void*)&dataBuffer->data[dataBuffer->offset], (void*)&val, sizeof(val));
	dataBuffer->offset += sizeof(val);
}

void packDouble(DataBuffer *dataBuffer, double val)
{
	updateBufferSize(dataBuffer, sizeof(val));
	memcpy((void*)&dataBuffer->data[dataBuffer->offset], (void*)&val, sizeof(val));
	dataBuffer->offset += sizeof(val);
}

void packString(DataBuffer *dataBuffer, char *val)
{
	if(val == NULL)
	{
		/* may mean empty string by specifying NULL pointer - aaaargh */
		strcpy((char*)&dataBuffer->data[dataBuffer->offset], "");
		dataBuffer->offset ++;
	}
	else
	{
		updateBufferSize(dataBuffer, strlen(val) + 1);
		strcpy((char*)&dataBuffer->data[dataBuffer->offset], val);
		dataBuffer->offset += strlen(val) + 1;
	}
}

void packPointer(DataBuffer *dataBuffer, void *val)
{
	char buffer[9];

	_snprintf(buffer, 9, "%08x", (unsigned int)val);
	updateBufferSize(dataBuffer, strlen(buffer) + 1);	
	strcpy((char*)&dataBuffer->data[dataBuffer->offset], (void*)buffer);
	dataBuffer->offset += strlen(buffer) + 1;
}

int sock_error(void)
{
        char buf[100];
		int error = WSAGetLastError();
		_itoa(error, buf, 10);

		//////MessageBox(NULL, buf, "WSAGetLastError", MB_OK);
		
        switch (error)
        {
        case (WSANOTINITIALISED):
                /* WSAStartup not called */
                return SNIFF_ERROR_NOTINIT;
                break;
        case (WSAECONNABORTED):
        case (WSAECONNRESET):
                /* virtual circuit aborted or reset */
                return SNIFF_ERROR_UNCONNECTED;
                break;
        case (WSAEISCONN):
        case (WSAEADDRINUSE):
                /* socket already connected */
                return SNIFF_ERROR_CONNECTED;
                break;
        case (WSAENOTCONN):
                /* socket not connected */
                return SNIFF_ERROR_DISCONNECTED;
                break;
        default:
            return SNIFF_ERROR_UNKNOWN;
        }
}

int sock_startup(void)
{
  WSADATA sock_data;
  WORD version = MAKEWORD(1, 1);

  if (WSAStartup(version, &sock_data) != 0)
  {
    return SNIFF_ERROR_STARTUP;
  }

  return SNIFF_ERROR_NONE;
}

int sock_cleanup(void)
{
  if (WSACleanup() == SOCKET_ERROR)
  {
    return SNIFF_ERROR_CLEANUP;
  }

  return SNIFF_ERROR_NONE;
}

int sock_create(SOCK *sock, char *host, char *port)
{
  SOCKADDR_IN sin;
  
  if (host == NULL) /* server */
  {
    int ip;

    sock->server = TRUE;
    strcpy(sock->host, "localhost");
    strcpy(sock->port, port);

    ip = atoi(sock->port);

    if ((sock->s = socket(PF_INET, SOCK_STREAM, 0)) == INVALID_SOCKET)
    {
      return sock_error();
    }

    memset(&sin, 0, sizeof(SOCKADDR_IN));
    sin.sin_port = htons((u_short) ip);
    sin.sin_family = PF_INET;

    if (bind(sock->s, (PSOCKADDR)&sin, sizeof(SOCKADDR_IN)) == SOCKET_ERROR)
    {
      return sock_error();
    }

    if (listen(sock->s, 1) == SOCKET_ERROR)
    {
      return sock_error();
    }

  }
  else /* client */
  {
    sock->server = FALSE;
    strcpy(sock->host, host);
    strcpy(sock->port, port);

    if ((sock->a = socket(PF_INET, SOCK_STREAM, 0)) == INVALID_SOCKET)
    {
      return sock_error();
    }
  }

  return SNIFF_ERROR_NONE;
}

int sock_connect(SOCK *sock)
{
  LPHOSTENT hostent;
  SOCKADDR_IN sin;
  int enable = 1;
  
  if (sock->server)
  {
    if ((sock->a = accept(sock->s, NULL, NULL)) == INVALID_SOCKET)
    {
      return sock_error();
    }
  }
  else
  {
    int ip;

    ip = atoi(sock->port);
    
    if ((hostent = gethostbyname(sock->host)) == NULL)
    {
      return sock_error();
    }

    memset(&sin, 0, sizeof(SOCKADDR_IN));
    memcpy(&sin.sin_addr, hostent->h_addr, hostent->h_length);
    sin.sin_port = htons((u_short) ip);
    sin.sin_family = PF_INET;

    if (connect(sock->a, (PSOCKADDR)&sin, sizeof(SOCKADDR_IN)) == SOCKET_ERROR)
    {
      return sock_error();
    }
  }
  
  /* disable Nagle algorithm */
  if (setsockopt(sock->a, IPPROTO_TCP, TCP_NODELAY, (char *)&enable, sizeof(int)) == SOCKET_ERROR)
  {
    return sock_error();
  }

  return SNIFF_ERROR_NONE;
}

int sock_disconnect(SOCK *sock)
{
  if (closesocket(sock->a) == SOCKET_ERROR)
  {
    return sock_error();
  }

  return SNIFF_ERROR_NONE;
}

int sock_delete(SOCK *sock)
{
  if (sock->server)
  {
    if (closesocket(sock->s) == SOCKET_ERROR)
    {
      return sock_error();
    }
  }
  else
  {
    /**/
  }

  return SNIFF_ERROR_NONE;
}

int sock_send(SOCK *sock, void *buf, int nob)
{
  int total, sent;

  for (total = 0, sent = 0; total < nob; )
  {
    if ((sent = send(sock->a, (const char *)buf, (nob - total), 0)) == SOCKET_ERROR)
    {
		return sock_error();
    }
    if (sent > 0)
    {
      total += sent;
      ((char *)buf) += sent;
    }
  }

  return SNIFF_ERROR_NONE;
}

int sock_recv(SOCK *sock, void *buf, int nob)
{
  int total, read;

  for (total = 0, read = 0; total < nob; )
  {
    if ((read = recv(sock->a, (char *)buf, (nob - total), 0)) == SOCKET_ERROR)
    {
      return sock_error();
    }

    if (read > 0)
    {
      total += read;
      ((char *)buf) += read;
    }
    else
    {
      return SNIFF_ERROR_DISCONNECTED;
    }
  }       

  return SNIFF_ERROR_NONE;
}

static int transmitEvent(short eventType, DataBuffer *pDataBuffer) 
{
	int err;

	EnterCriticalSection(&critsec2);

	if(	(err = sock_send(&arrshare.SnifferSock, (void*)&eventType, sizeof(eventType))) != SNIFF_ERROR_NONE)
	{
		LeaveCriticalSection(&critsec2);

		return err;
	}

	if(	(err = sock_send(&arrshare.SnifferSock, (void*)&(pDataBuffer->offset), sizeof(pDataBuffer->offset))) != SNIFF_ERROR_NONE)
	{
		LeaveCriticalSection(&critsec2);

		return err;
	}
	
	if(	(err = sock_send(&arrshare.SnifferSock, (void*)pDataBuffer->data, pDataBuffer->offset)) != SNIFF_ERROR_NONE)
	{
		LeaveCriticalSection(&critsec2);

		return err;
	}

	LeaveCriticalSection(&critsec2);

	return SNIFF_ERROR_NONE;
}


void initialiseBuffer(DataBuffer *pDataBuffer)
{
	pDataBuffer->data = malloc(4096);

	if(pDataBuffer->data == NULL)
	{
		/* HANDLE ERROR */
		logError( "initialiseBuffer", "out of memory" );
	}

	pDataBuffer->length = 4096;
	pDataBuffer->offset = 0;	
}

void logError(char *func, char *msg)
{
	FILE *stream;
	int i = 0;
	struct _timeb timebuffer;
	char *timeline;
	char time[64];

	_ftime( &timebuffer );
	timeline = ctime( & ( timebuffer.time ) );


	while( (stream = fopen(errorFile, "a")) == NULL ) 
	{
		/* failed to open error log */
		if (i>10) //attempt a few trys
			break;
		i++;
	}

	if(stream != NULL)
	{
		fputs( func, stream );
		fputs( " - ", stream );
		fputs( msg, stream );
		
		sprintf(time,  " %.19s.%hu %s", timeline, timebuffer.millitm, &timeline[20]);
		fputs( time, stream );
		
		fputs( "\n", stream );

		fclose(stream);
	}
}