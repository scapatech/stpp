/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1999
 *
 * File: sniffshare.c
 * Component: API Sniffer DLL  Share
 * Overview: 
 * Author:
 * Revisions: 
 *
 ***********************************************************************/

#include "sniffconfig.h"

#include <stdio.h>
#include <windows.h>
#include <time.h>
#include <sys/timeb.h>
#include <process.h>
 
typedef struct /* anon */
{
	BOOL  enabled;
	char  host[100];
	char  port[100];
    char  test[100];
} SHDATA, *LPSHDATA;

typedef struct /* anon */
{
	DWORD counter;
	SHDATA data;
} SHMEM, *LPSHMEM;

#define MUTEX_NAME "Global\\ScapaSnifferMutexObject"
#define SHMEM_NAME "Global\\ScapaSnifferShMemObject"

typedef struct
{
  BOOL enabled;

  HANDLE hMutex;
  HKEY hFileMapping;
  LPSHMEM lpShMem;

  int pid;
  char ethernetAddress[12];
  SHDATA  shData;

} CONFIGURATION;


static BOOL shmem_startup(void);
static BOOL shmem_cleanup(void);
static BOOL setEthernetAddress(void);
void logError(char *func, char *msg);

static CONFIGURATION configuration;

char errorFile[128] = "c:\\temp\\scapa_interceptor.log";

typedef struct _ASTAT_
{

  ADAPTER_STATUS adapt;
  NAME_BUFFER    NameBuff [30];

}ASTAT, * PASTAT;

ASTAT Adapter;

/*
typedef struct _FNBUF_
{
	FIND_NAME_HEADER header;
	FIND_NAME_BUFFER buffer [30];
}FNBUF, * PFNBUF;

FNBUF FindNameBuffer;
*/

BOOL APIENTRY DllMain( HANDLE hModule, DWORD dwReason, LPVOID lpReserved)
{
	switch (dwReason)
	{
		case DLL_PROCESS_ATTACH:
		{
			char methodDesc [] = "DllMain(DLL_PROCESS_ATTACH)";

			struct _timeb timebuffer;

			logError(methodDesc, "Started");

			/* This process is identified to the collator by a combination of 
			 * the processId and the millisecond at which it started. This is 
			 * not guaranteed to be unique across all processes started on this
			 * machine during one capture session, but clashes are fairly unlikely
			 * so it will have to do for now - THIS SHOULD BE FIXED */
			_ftime( &timebuffer );
			configuration.pid = _getpid() + timebuffer.millitm;

			setEthernetAddress();

			//shmem_startup();

			logError(methodDesc, "Completed");

			break;
		}

		case DLL_PROCESS_DETACH:
		{		
			char methodDesc [] = "DllMain(DLL_PROCESS_DETACH)";

			logError(methodDesc, "Started");

			//shmem_cleanup();			

			logError(methodDesc, "Completed");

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
	BOOL result = FALSE;

	char methodDesc [] = "setEthernetAddress()";

	char msg[128];

	char ncbCommandName[24];

	NCB Ncb;
	UCHAR uRetCode;
	LANA_ENUM   lenum;

	logError(methodDesc, "Started");

	sprintf(ncbCommandName, "NCBENUM\0");
	memset(&Ncb, 0, sizeof(Ncb));
	Ncb.ncb_command = NCBENUM;
	Ncb.ncb_buffer = (UCHAR *)&lenum;
	Ncb.ncb_length = sizeof(lenum);
	
	if ((uRetCode = Netbios( &Ncb )) == 0)
	{
		int i=0, selectedAdapterIndex=0;

		sprintf(msg, "NetBios(%s) succeeded. Found %d network adapters\0", ncbCommandName, lenum.length);
		logError(methodDesc, msg);

		//sprintf(msg, "NCB Name:[%s], CallName:[%s]\0", Ncb.ncb_name, Ncb.ncb_callname);
		//logError(methodDesc, msg);

		for (i=0; i<lenum.length; i++)
		{
			sprintf(ncbCommandName, "NCBRESET\0");
			memset(&Ncb, 0, sizeof(Ncb));
			Ncb.ncb_command = NCBRESET;
			Ncb.ncb_lana_num = lenum.lana[i];

			if ((uRetCode = Netbios( &Ncb )) == 0)
			{
				sprintf(msg, "Adapter[%d] - NetBios(%s) succeeded.", i, ncbCommandName);
				logError(methodDesc, msg);

				sprintf(ncbCommandName, "NCBASTAT\0");
				memset(&Ncb, 0, sizeof (Ncb));
				Ncb.ncb_command = NCBASTAT;
				Ncb.ncb_lana_num = lenum.lana[i];

				strcpy( Ncb.ncb_callname,  "*               " );
				Ncb.ncb_buffer = (char *)&Adapter;
				Ncb.ncb_length = sizeof(Adapter);

				if ((uRetCode = Netbios( &Ncb )) == 0)
				{
					sprintf(msg, "Adapter[%d] - NetBios(%s) succeeded.", i, ncbCommandName);
					logError(methodDesc, msg);

					sprintf(msg, "Adapter[%d] - Ethernet Address:[%02x-%02x-%02x-%02x-%02x-%02x], NameCount:[%d]\0", i, Adapter.adapt.adapter_address[0], Adapter.adapt.adapter_address[1], Adapter.adapt.adapter_address[2], Adapter.adapt.adapter_address[3], Adapter.adapt.adapter_address[4], Adapter.adapt.adapter_address[5], Adapter.adapt.name_count);
					logError(methodDesc, msg);

					if (result)
					{
						sprintf(msg, "Adapter[%d] - Rejecting this adapter. Adapter[%d] has already been selected.", i, selectedAdapterIndex);
						logError(methodDesc, msg);
					}
					else
					{
						sprintf(msg, "Adapter[%d] - Selecting this adapter.", i);
						logError(methodDesc, msg);

						sprintf(configuration.ethernetAddress, "%02x%02x%02x%02x%02x%02x\0", Adapter.adapt.adapter_address[0], Adapter.adapt.adapter_address[1], Adapter.adapt.adapter_address[2], Adapter.adapt.adapter_address[3], Adapter.adapt.adapter_address[4], Adapter.adapt.adapter_address[5]);
						result = TRUE;
						selectedAdapterIndex = i;
					}

					/*
					// Experimented to see if NetBios(NCBFINDNAME) might be a useful test to help identify the 'right' network adapter,
					// but not at all sure yet if this is the case, also might be risky at this stage, so removed it for now.
					//
					sprintf(ncbCommandName, "NCBFINDNAME\0");
					memset(&Ncb, 0, sizeof (Ncb));
					Ncb.ncb_command = NCBFINDNAME;
					Ncb.ncb_lana_num = lenum.lana[i];

					strcpy( Ncb.ncb_callname,  "*               " );
					Ncb.ncb_buffer = (char *)&FindNameBuffer;
					Ncb.ncb_length = sizeof(FindNameBuffer);

					if ((uRetCode = Netbios( &Ncb )) == 0)
					{
						sprintf(msg, "Adapter[%d] - NetBios(%s) succeeded.", i, ncbCommandName);
						logError(methodDesc, msg);

						sprintf(msg, "Adapter[%d] - Len:[%d], DestAddr:[%s], SrcAddr:[%s], RouteInfo:[%s]\0", i, FindNameBuffer.buffer[0].length, FindNameBuffer.buffer[0].destination_addr, FindNameBuffer.buffer[0].source_addr, FindNameBuffer.buffer[0].routing_info);
						logError(methodDesc, msg);

						if (result)
						{
							sprintf(msg, "Adapter[%d] - Rejecting this adapter. Adapter[%d] has already been selected.", i, selectedAdapterIndex);
							logError(methodDesc, msg);
						}
						else
						{
							sprintf(msg, "Adapter[%d] - Selecting this adapter.", i);
							logError(methodDesc, msg);

							sprintf(configuration.ethernetAddress, "%02x%02x%02x%02x%02x%02x\0", Adapter.adapt.adapter_address[0], Adapter.adapt.adapter_address[1], Adapter.adapt.adapter_address[2], Adapter.adapt.adapter_address[3], Adapter.adapt.adapter_address[4], Adapter.adapt.adapter_address[5]);
							result = TRUE;
							selectedAdapterIndex = i;
						}
					}
					else
					{
						sprintf(msg, "Adapter[%d] - NetBios(%s) failed, with return code: 0x%x. Rejecting this adapter!\0", i, ncbCommandName, uRetCode);
						logError(methodDesc, msg);
					}
					*/
				}
				else
				{
					sprintf(msg, "Failed. Adapter[%d] - Netbios(%s) failed, with return code: 0x%x\0", i, ncbCommandName, uRetCode);
					logError(methodDesc, msg);
				}
			}
			else
			{
				sprintf(msg, "Failed. Adapter[%d] - Netbios(%s) failed, with return code: 0x%x\0", i, ncbCommandName, uRetCode);
				logError(methodDesc, msg);
			}
		}
	}
	else
	{
		sprintf(msg, "Failed. Netbios(%s) failed, with return code: 0x%x\0", ncbCommandName, uRetCode);
		logError(methodDesc, msg);
	}


	if (result)
		logError(methodDesc, "Completed Successfully");
	else
		logError(methodDesc, "Failed");

	return result;
}


static BOOL shmem_startup(void)
{
	char methodDesc[] = "shmem_startup()";

	BOOL result = FALSE;

	logError(methodDesc, "Started");

	configuration.hMutex = OpenMutex(SYNCHRONIZE, FALSE, MUTEX_NAME);

	if (configuration.hMutex != NULL)
	{
		configuration.hFileMapping = OpenFileMapping(FILE_MAP_ALL_ACCESS, FALSE, SHMEM_NAME);	

		if (configuration.hFileMapping != NULL) 
		{
			configuration.lpShMem = MapViewOfFile(configuration.hFileMapping, FILE_MAP_ALL_ACCESS, 0, 0, 0);
 
			if (configuration.lpShMem != NULL) 
			{
				logError(methodDesc, "Completed Successfully");
				result = TRUE;
			}
			else
			{
				char msg[64];
				sprintf(msg, "Failed. MapViewOfFile() failed. LastSystemError:%d", GetLastError());
				logError(methodDesc, msg);
			}
		}
		else
		{ 
			char msg[64];
			sprintf(msg, "Failed. OpenFileMapping() failed. LastSystemError:%d", GetLastError());
			logError(methodDesc, msg);
		} 
 
	}
	else
	{ 
		char msg[64];
		sprintf(msg, "Failed. OpenMutex() failed. LastSystemError:%d", GetLastError());
		logError(methodDesc, msg);
	} 

	return result;
}

static BOOL shmem_cleanup(void)
{
	if (! UnmapViewOfFile((LPVOID)(configuration.lpShMem))) 
	{ 
		/* HANDLE ERROR */
		logError( "shmem_cleanup", "failed to unmap view of file" );
		return FALSE;
	}

	if (! CloseHandle(configuration.hFileMapping))
	{
		/* HANDLE ERROR */
		logError( "shmem_cleanup", "failed to close fileMapping handle" );
		return FALSE;
	}

	if (! CloseHandle(configuration.hMutex))
	{
		/* HANDLE ERROR */
		logError( "shmem_cleanup", "failed to close Mutex handle" );
		return FALSE;
	}

	return TRUE;
}

BOOL getConfig(void)
{
	BOOL change = FALSE;

	if (WaitForSingleObject(configuration.hMutex, INFINITE) != WAIT_OBJECT_0)
	{
		logError( "getCaptureEnabled", "Cannot wait mutex" );
		return FALSE;
	}

	memcpy(&configuration.shData, &configuration.lpShMem->data, sizeof(SHDATA));

	if (! ReleaseMutex(configuration.hMutex))
	{
		/* something to report really nasty error somewhere */
		logError( "getCaptureEnabled", "Cannot release mutex" );
		return FALSE;
	}
	
	return TRUE;
}

void logError(char *func, char *msg)
{
	FILE *stream;
	int i = 0;

	while((stream = fopen(errorFile, "a")) == NULL) 
		if (i++>10) // Failed to open error log. Attempt a few trys
			break;

	if(stream != NULL)
	{
		char* buf = NULL;

		if((buf = (char *)malloc(sizeof(char) * 64)) != NULL)
		{
			SYSTEMTIME localTime;
			GetLocalTime(&localTime);

			sprintf(buf, "[%04d:%04d]  %04d-%02d-%02d %02d:%02d:%02d-%03d  \0", GetCurrentProcessId(), GetCurrentThreadId(), localTime.wYear, localTime.wMonth, localTime.wDay, localTime.wHour, localTime.wMinute, localTime.wSecond, localTime.wMilliseconds);
						
			fputs(buf, stream);
		}
		free(buf);

		fputs( func, stream );
		fputs( " - ", stream );
		fputs( msg, stream );
		fputs( "\n", stream );

		fclose(stream);
	}
}

JNIEXPORT int JNICALL Java_com_scapatech_controller_mediator_collator_SniffShare_nativeSetCollatorData(JNIEnv * env, jobject thingy, jobject collatorData )
{
	char methodDesc [] = "nativeSetCollatorData()";

	char msg[128];

	jmethodID mid = NULL;
	jclass localClass = NULL;
	jstring host;
	jint port;
	jint pid;
	jstring ethernetAddress;
	int i;

	logError(methodDesc, "Started");
	
	if (shmem_startup() == FALSE)
	{
		logError(methodDesc, "Error in shared memory startup");
		return 1;
	}

	if (getConfig() == FALSE)
	{
		logError(methodDesc, "Error in getConfig()");
		return 1;
	}

	//
	// HOST section
	//

	sprintf(msg, "Host:[%s], Overriding with hardcoded hostname:[127.0.0.1]\0", configuration.shData.host);
	logError(methodDesc, msg);

	//
	// Create the jstring
	//
	//host = (*env)->NewStringUTF( env, configuration.shData.host );
	host = (*env)->NewStringUTF( env, "127.0.0.1");

	if ( (*env)->ExceptionOccurred( env ) )
	{
		printf( "Exception occurred getting object class in function setHost()" );
		return 1;
	}

	//
	// Get the object class so we can find the method we need
	//
	localClass = (*env)-> GetObjectClass( env, collatorData );
	if ( (*env)->ExceptionOccurred( env ) )
	{
		printf( "Exception occurred getting object class in function setHost()" );
		return 1;
	}

	//
	// Get the method id of the call
	//
	mid = (*env)->GetMethodID( env, localClass , "setHost", "(Ljava/lang/String;)V");
	if ( (*env)->ExceptionOccurred( env ) )
	{
		printf( "Exception occurred getting method id in function setHost()" );
		return 2;

	}

	//
	// Now call the function
	//
	(*env)->CallVoidMethod( env, collatorData, mid, host );
	if ( (*env)->ExceptionOccurred( env ) )
	{
		printf( "Exception occurred calling function setHost()" );
		return 3;
	}

	//
	// ETHERNETADDRESS section
	//

	sprintf(msg, "EthernetAddress:[%s]\0", configuration.ethernetAddress);
	logError(methodDesc, msg);


	//
	// Create the jstring
	//
	ethernetAddress = (*env)->NewStringUTF( env, configuration.ethernetAddress );
	if ( (*env)->ExceptionOccurred( env ) )
	{
		printf( "Exception occurred getting object class in function setEthernetAddress()" );
		return 1;
	}

	//
	// Get the method id of the call
	//
	mid = (*env)->GetMethodID( env, localClass , "setEthernetAddress", "(Ljava/lang/String;)V");
	if ( (*env)->ExceptionOccurred( env ) )
	{
		printf( "Exception occurred getting method id in function setEthernetAddress()" );
		return 2;

	}

	//
	// Now call the function
	//

	(*env)->CallVoidMethod( env, collatorData, mid, ethernetAddress );
	if ( (*env)->ExceptionOccurred( env ) )
	{
		printf( "Exception occurred calling function setEthernetAddress()" );
		return 3;
	}


	//
	// PORT section
	//

	sprintf(msg, "Port:[%s]\0", configuration.shData.port);
	logError(methodDesc, msg);

	i = atoi( configuration.shData.port );
	port = (jint) i;
	//
	// Get the method id of the call
	//
	mid = (*env)->GetMethodID( env, localClass , "setPort", "(I)V");
	if ( (*env)->ExceptionOccurred( env ) )
	{
		printf( "Exception occurred getting method id in function setPort()" );
		return 2;

	}

	//
	// Now call the function
	//
	(*env)->CallVoidMethod( env, collatorData, mid, port );
	if ( (*env)->ExceptionOccurred( env ) )
	{
		printf( "Exception occurred calling function setPort()" );
		return 3;
	}

	//
	// PID section
	//

	sprintf(msg, "PID:[%d]\0", configuration.pid);
	logError(methodDesc, msg);
	
	pid = (jint) configuration.pid;

	//
	// Get the method id of the call
	//
	mid = (*env)->GetMethodID( env, localClass , "setProcessID", "(I)V");
	if ( (*env)->ExceptionOccurred( env ) )
	{
		printf( "Exception occurred getting method id in function setProcessID()" );
		return 2;

	}

	//
	// Now call the function
	//
	(*env)->CallVoidMethod( env, collatorData, mid, pid );
	if ( (*env)->ExceptionOccurred( env ) )
	{
		printf( "Exception occurred calling function setProcessID()" );
		return 3;
	}

	shmem_cleanup();

	logError(methodDesc, "Completed Successfully");

	return 0;
}

