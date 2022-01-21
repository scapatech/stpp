#include <Windows.h>
#include <tchar.h>
#include "stdafx.h"
#include "CmnHdr.h"
#include "PrfData.h"
#include "PerformanceDataMap.h"

//
// Windows can sometimes disable counters, this enables them again
//
void resetDisabledPerformanceCounters() {

	wprintf(L"Resetting disabled performance counters...\n");

	HKEY lmachine = HKEY HKEY_LOCAL_MACHINE;
	HKEY system;
	HKEY currcontrol;
	HKEY services;
	HKEY scapa;
	HKEY performance;

	DWORD key_value = 0;
	unsigned char * key_buf = (unsigned char*) &key_value;
	unsigned long key_type = REG_DWORD;
	unsigned long key_size = sizeof(DWORD);

	if (RegOpenKeyEx(lmachine,"SYSTEM",0,KEY_WRITE,&system) != ERROR_SUCCESS) {
		printf("error opening SYSTEM registry key\n");
		exit(0);
	}//end if
	if (RegOpenKeyEx(system,"CurrentControlSet",0,KEY_WRITE,&currcontrol) != ERROR_SUCCESS) {
		printf("error opening CurrentControlSet registry key\n");
		exit(0);
	}//end if
	if (RegOpenKeyEx(currcontrol,"Services",0,KEY_WRITE,&services) != ERROR_SUCCESS) {
		printf("error opening Services registry key\n");
		exit(0);
	}//end if
	if (RegOpenKeyEx(services,"Scapa Performance Object",0,KEY_WRITE,&scapa) != ERROR_SUCCESS) {
		printf("error opening Scapa Performance Object registry key\n");
		exit(0);
	}//end if
	if (RegOpenKeyEx(scapa,"Performance",0,KEY_WRITE,&performance) != ERROR_SUCCESS) {
		printf("error opening Performance registry key\n");
		exit(0);
	}//end if

	if (RegSetValueEx(performance,"Disable Performance Counters",NULL,key_type,key_buf,key_size) != ERROR_SUCCESS) {
		printf("error setting Disable Performance Counters key value\n");
		exit(0);
	}//end if

	wprintf(L"Disable Performance Counters = %d\n",key_value);

}//end func



//
// Windows can sometimes disable counters, this checks for that and enables them again
//
void checkForDisabledCounters() {

	wprintf(L"Checking for disabled counters...\n");

	HKEY lmachine = HKEY HKEY_LOCAL_MACHINE;
	HKEY system;
	HKEY currcontrol;
	HKEY services;
	HKEY scapa;
	HKEY performance;

	DWORD key_value = 0;
	unsigned char * key_buf = (unsigned char*) &key_value;
	unsigned long key_type = REG_DWORD;
	unsigned long key_size = sizeof(DWORD);

	if (RegOpenKeyEx(lmachine,"SYSTEM",0,KEY_READ,&system) != ERROR_SUCCESS) {
		printf("error opening SYSTEM registry key\n");
		exit(0);
	}//end if
	if (RegOpenKeyEx(system,"CurrentControlSet",0,KEY_READ,&currcontrol) != ERROR_SUCCESS) {
		printf("error opening CurrentControlSet registry key\n");
		exit(0);
	}//end if
	if (RegOpenKeyEx(currcontrol,"Services",0,KEY_READ,&services) != ERROR_SUCCESS) {
		printf("error opening Services registry key\n");
		exit(0);
	}//end if
	if (RegOpenKeyEx(services,"Scapa Performance Object",0,KEY_READ,&scapa) != ERROR_SUCCESS) {
		printf("error opening Scapa Performance Object registry key\n");
		exit(0);
	}//end if
	if (RegOpenKeyEx(scapa,"Performance",0,KEY_READ,&performance) != ERROR_SUCCESS) {
		printf("error opening Performance registry key\n");
		exit(0);
	}//end if

	if (RegQueryValueEx(performance,"Disable Performance Counters",NULL,&key_type,key_buf,&key_size) != ERROR_SUCCESS) {
		printf("error getting Disable Performance Counters key value, assuming it doesn't exist (OK)\n");
	}//end if

	wprintf(L"Disable Performance Counters = %d\n",key_value);

	if (key_value != 0) {
		resetDisabledPerformanceCounters();
	}//end if

}//end func



int main(int argc, char* argv[]) {
	//printf("args = %d\n",argc);

	unsigned short *dllname = L"scperfmon.dll";
	unsigned short *nonrootpath = L"\\runtime\\";
	unsigned short *dllpath = (unsigned short *) malloc(sizeof(unsigned short) * 1064);

	HKEY lmachine = HKEY HKEY_LOCAL_MACHINE;
	HKEY software;
	HKEY scapa;

	//
	// check for an argument
	//
	if (argc < 2) {
		printf("No arguments\n");
		printf("usage: scapa_po_installer <install|uninstall>\n");
    	return 0;
	}//end if

	//
	// if we get "install" on the command line, install
	//
	if ( stricmp("install",argv[1]) == 0
		 || stricmp("-install",argv[1]) == 0) {

		//
		// Get the Scapa root directory from the Scapa registry key
		//
		DWORD dirlength = (DWORD)1024;
		unsigned char* rootdir = (unsigned char*) malloc(sizeof(char) * dirlength);
		unsigned long key_type = REG_SZ;

		if (RegOpenKeyEx(lmachine,"SOFTWARE",0,KEY_READ,&software) != ERROR_SUCCESS) {
			printf("error opening SOFTWARE registry key\n");
			exit(0);
		}//end if
		if (RegOpenKeyEx(software,"Scapa Express",0,KEY_READ,&scapa) != ERROR_SUCCESS) {
			printf("error opening Scapa registry key\n");
			exit(0);
		}//end if
		if (RegQueryValueEx(scapa,"RootDir",NULL,&key_type,rootdir,&dirlength) != ERROR_SUCCESS) {
			printf("error getting RootDir key value\n");
			exit(0);
		}//end if


		//
		// Convert the scapa root directory to unicode
		//
		wchar_t u_rootdir[1024];
		MultiByteToWideChar(CP_ACP,MB_PRECOMPOSED,(char*)rootdir,-1,u_rootdir,1024);

		//
		// Build up the DLL install path
		//
		//wprintf(L"trying wide char string cats...\n");

		memset(dllpath,'\0',sizeof(unsigned short) * 1064);
		wcscat(dllpath,u_rootdir);
		wcscat(dllpath,nonrootpath);
		wcscat(dllpath,dllname);

		free(rootdir);

		//wprintf(L"string cats ok, produced %s\n",dllpath);

		//
		// add to registry
		//
		fwprintf(stdout,L"installing to %s\n",dllpath);

		CPrfData::Install(dllpath);
		exit(0);
	}  else


	//
	// if we get "uninstall" on the command line, uninstall
	//
	if ( stricmp("uninstall",argv[1]) == 0
		|| stricmp("-uninstall",argv[1]) == 0) {
		HKEY lmachine = HKEY HKEY_LOCAL_MACHINE;
		HKEY system;
		HKEY currcontrol;
		HKEY services;
		HKEY scapa;

		DWORD key_value = 0;
		unsigned char * key_buf = (unsigned char*) &key_value;
		unsigned long key_type = REG_DWORD;
		unsigned long key_size = sizeof(DWORD);

		//
		// remove from registry
		//
		fwprintf(stdout,L"Uninstalling performance object...\n");

		CPrfData::Uninstall();

		wprintf(L"Removing Scapa Performance Object key from registry...\n");

		if (RegOpenKeyEx(lmachine,"SYSTEM",0,KEY_READ,&system) != ERROR_SUCCESS) {
			printf("error opening SYSTEM registry key\n");
			exit(0);
		}//end if
		if (RegOpenKeyEx(system,"CurrentControlSet",0,KEY_READ,&currcontrol) != ERROR_SUCCESS) {
			printf("error opening CurrentControlSet registry key\n");
			exit(0);
		}//end if
		if (RegOpenKeyEx(currcontrol,"Services",0,KEY_READ,&services) != ERROR_SUCCESS) {
			printf("error opening Services registry key\n");
			exit(0);
		}//end if
		if (RegDeleteKey(services,"Scapa Performance Object") != ERROR_SUCCESS) {
			if (RegOpenKeyEx(services,"Scapa Performance Object",0,KEY_READ,&scapa) != ERROR_SUCCESS) {
				printf("key not found\n");
			} else {
				printf("could not delete key\n");
			}//end if
			exit(0);
		}//end if

		exit(0);
	} else 


	//
	// DONT DO THE TEST STUFF ANY MORE - NOT REQUIRED
	//
	{
		printf("Arguments not recognised\n");
		printf("usage: scapa_po_installer <install|uninstall>\n");
		return 0;
	}//end if

	/////////////////////////////////////////////////////////
	//                                                     //
	// Test stuff from now on, this will eventually be JNI //
	//                                                     //
	/////////////////////////////////////////////////////////

	//
	// Check that windows hasnt disabled out counters
	//
	checkForDisabledCounters();

	//
	// Get the global PerfData g_PerfData created and stuff
	//
	CPrfData::Activate();

	//
	// Get a more readable reference to it
	//
	CPrfData* global_perf_data = &g_PrfData;

	fwprintf(stdout,L"trying to create instances\n");

	CPrfData::INSTID__* instidA = global_perf_data->AddInstance(SCAPA_TASK,L"MySpiffyTest - MyModality",0,0);

	if (( (int) instidA ) == -1) {
		fwprintf(stdout,L"instance creation failed\n");
		exit(0);
	}//end if

	fprintf(stdout,"MyModality instance created ok\n");

	CPrfData::INSTID__* instidB = global_perf_data->AddInstance(SCAPA_TASK,L"MySpiffyTest - MyOtherModality",0,0);

	if (( (int) instidB ) == -1) {
		fwprintf(stdout,L"instance creation failed\n");
		exit(0);
	}//end if

	fprintf(stdout,"MyOtherModality instance created ok\n");

	CPrfData::INSTID__* instidC = global_perf_data->AddInstance(SCAPA_TASK,L"MySpiffyTest - MyOtherModality",0,0);

	if (( (int) instidC ) == -1) {
		fwprintf(stdout,L"instance creation failed\n");
		exit(0);
	}//end if

	fprintf(stdout,"a second MyOtherModality instance created ok\n");

	LONG& counterA = global_perf_data->GetCtr32(USERCOUNT,instidA);
	LONG& counterB = global_perf_data->GetCtr32(USERCOUNT,instidB);
	LONG& counterC = global_perf_data->GetCtr32(USERCOUNT,instidC);

	counterA = atoi(argv[1]);
	counterB = counterA+10;
	counterC = counterB+10;

	Sleep(40000);


	fprintf(stdout,"trying to remove instance\n");

	global_perf_data->RemoveInstance(SCAPA_TASK,instidA);
	global_perf_data->RemoveInstance(SCAPA_TASK,instidB);
	global_perf_data->RemoveInstance(SCAPA_TASK,instidC);

	fprintf(stdout,"removing instance probably worked :\\\n");

	free(dllpath);
	return 0;

}//end main


