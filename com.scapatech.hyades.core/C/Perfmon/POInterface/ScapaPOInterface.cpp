#include <Windows.h>
#include <tchar.h>
#include "stdafx.h"
#include "CmnHdr.h"
#include "PrfData.h"
#include "PerformanceDataMap.h"
#include "com_scapatech_stresser_ModalityPOInstance.h"
#include "com_scapatech_stresser_TimerPOInstance.h"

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
	}//end if
	if (RegOpenKeyEx(system,"CurrentControlSet",0,KEY_WRITE,&currcontrol) != ERROR_SUCCESS) {
		printf("error opening CurrentControlSet registry key\n");
	}//end if
	if (RegOpenKeyEx(currcontrol,"Services",0,KEY_WRITE,&services) != ERROR_SUCCESS) {
		printf("error opening Services registry key\n");
	}//end if
	if (RegOpenKeyEx(services,"Scapa Performance Object",0,KEY_WRITE,&scapa) != ERROR_SUCCESS) {
		printf("error opening Scapa Performance Object registry key\n");
	}//end if
	if (RegOpenKeyEx(scapa,"Performance",0,KEY_WRITE,&performance) != ERROR_SUCCESS) {
		printf("error opening Performance registry key\n");
	}//end if

	if (RegSetValueEx(performance,"Disable Performance Counters",NULL,key_type,key_buf,key_size) != ERROR_SUCCESS) {
		printf("error setting Disable Performance Counters key value\n");
	}//end if

	wprintf(L"Disable Performance Counters = %d\n",key_value);

}//end func



//
// Windows can sometimes disable counters, this checks for that and enables them again
//
void checkForDisabledCounters() {

//	wprintf(L"Checking for disabled counters...\n");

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
	}//end if
	if (RegOpenKeyEx(system,"CurrentControlSet",0,KEY_READ,&currcontrol) != ERROR_SUCCESS) {
		printf("error opening CurrentControlSet registry key\n");
	}//end if
	if (RegOpenKeyEx(currcontrol,"Services",0,KEY_READ,&services) != ERROR_SUCCESS) {
		printf("error opening Services registry key\n");
	}//end if
	if (RegOpenKeyEx(services,"Scapa Performance Object",0,KEY_READ,&scapa) != ERROR_SUCCESS) {
		printf("error opening Scapa Performance Object registry key\n");
	}//end if
	if (RegOpenKeyEx(scapa,"Performance",0,KEY_READ,&performance) != ERROR_SUCCESS) {
		printf("error opening Performance registry key\n");
	}//end if

	if (RegQueryValueEx(performance,"Disable Performance Counters",NULL,&key_type,key_buf,&key_size) != ERROR_SUCCESS) {
//		printf("error getting Disable Performance Counters key value, assuming it doesn't exist (OK)\n");
	}//end if

//	wprintf(L"Disable Performance Counters = %d\n",key_value);

	if (key_value != 0) {
		resetDisabledPerformanceCounters();
	}//end if

}//end func


//
// The global performance object data that allows us to create instances etc
//
CPrfData* global_perf_data;

/*
 * Class:     com_scapatech_hyades_core_statcon_testbench_ModalityPOInstance
 * Method:    startup
 * Signature: ()V
 */
JNIEXPORT void JNICALL Java_com_scapatech_hyades_core_statcon_testbench_ModalityPOInstance_startup
(JNIEnv *, jclass) {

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
	global_perf_data = &g_PrfData;

}


/////////////////////////////////////////////////////////////////////////////
//				MODALITY PO INSTANCE NATIVE METHODS
/////////////////////////////////////////////////////////////////////////////

/*
 * Class:     com_scapatech_hyades_core_statcon_testbench_ModalityPOInstance
 * Method:    addInstance
 * Signature: ()I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_hyades_core_statcon_testbench_ModalityPOInstance_addInstance
(JNIEnv* env, jobject obj, jstring iname) {

	wchar_t tmp;
	int count = 0;
	int padadd = 1;

	//
	// Get the char* from the jstring
	//
    const char *str = env->GetStringUTFChars(iname, 0);

	//
	// Check its right
	//
	wchar_t u_iname[1024];
	MultiByteToWideChar(CP_ACP,MB_PRECOMPOSED,(char*)str,-1,u_iname,1024);

	tmp = u_iname[count];
	while (tmp != '\0') {
       count++;
	   padadd--;
	   if (padadd == -1) padadd = 3;
       tmp = u_iname[count];
	}//end while

	count = count+1;  //have to include the \0 character

	if (padadd > 0) {
        wprintf(L"instance name \"%s\" %d long needs %d bytes of padding\n",u_iname,count,padadd);
	}//end if

	while (padadd > 0) {
		u_iname[count-1] = ' ';
		u_iname[count] = '\0';

		count++;

		padadd = padadd - 1;
	}//end while

    wprintf(L"instance name now \"%s\" %d long\n",u_iname,count);

	//
	// Garbage collect the jstring
	//
    env->ReleaseStringUTFChars(iname, str);

	//
	// Create a new instance
	//
	CPrfData::INSTID__* instidA = global_perf_data->AddInstance(SCAPA_TASK,u_iname,0,0);

	if (( (int) instidA ) == -1) {
		fwprintf(stdout,L"instance creation failed\n");
	}//end if

	//
	// return its instance ID
	//
	return (jint)instidA;
}//end native method

/*
 * Class:     com_scapatech_hyades_core_statcon_testbench_ModalityPOInstance
 * Method:    removeInstance
 * Signature: (I)V
 */
JNIEXPORT void JNICALL Java_com_scapatech_hyades_core_statcon_testbench_ModalityPOInstance_removeInstance
(JNIEnv *, jobject, jint instid) {

	global_perf_data->RemoveInstance(SCAPA_TASK,(CPrfData::INSTID__*)instid);

}//end native method

/*
 * Class:     com_scapatech_hyades_core_statcon_testbench_ModalityPOInstance
 * Method:    setFailRate
 * Signature: (I)V
 */
JNIEXPORT void JNICALL Java_com_scapatech_hyades_core_statcon_testbench_ModalityPOInstance_setFailRate
(JNIEnv *, jobject, jint id, jint val) {

	LONG& counter = global_perf_data->GetCtr32(FAIL_RATE,(CPrfData::INSTID__*)id);
	counter = val;

}//end native method

/*
 * Class:     com_scapatech_hyades_core_statcon_testbench_ModalityPOInstance
 * Method:    setTaskTime
 * Signature: (I)V
 */
JNIEXPORT void JNICALL Java_com_scapatech_hyades_core_statcon_testbench_ModalityPOInstance_setTaskTime
(JNIEnv *, jobject, jint id, jint val) {

	LONG& counter = global_perf_data->GetCtr32(TASK_TIME,(CPrfData::INSTID__*)id);
	counter = val;

}//end native method

/*
 * Class:     com_scapatech_hyades_core_statcon_testbench_ModalityPOInstance
 * Method:    setThroughput
 * Signature: (I)V
 */
JNIEXPORT void JNICALL Java_com_scapatech_hyades_core_statcon_testbench_ModalityPOInstance_setThroughput
(JNIEnv *, jobject, jint id, jint val) {

	LONG& counter = global_perf_data->GetCtr32(THROUGHPUT,(CPrfData::INSTID__*)id);
	counter = val;

}//end native method

/*
 * Class:     com_scapatech_hyades_core_statcon_testbench_ModalityPOInstance
 * Method:    setUsercount
 * Signature: (I)V
 */
JNIEXPORT void JNICALL Java_com_scapatech_hyades_core_statcon_testbench_ModalityPOInstance_setUsercount
(JNIEnv *, jobject, jint id, jint val) {

	LONG& counter = global_perf_data->GetCtr32(USERCOUNT,(CPrfData::INSTID__*)id);
	counter = val;

}//end native method

/*
 * Class:     com_scapatech_hyades_core_statcon_testbench_ModalityPOInstance
 * Method:    setWaitTime
 * Signature: (I)V
 */
JNIEXPORT void JNICALL Java_com_scapatech_hyades_core_statcon_testbench_ModalityPOInstance_setWaitTime
(JNIEnv *, jobject, jint id, jint val) {

	LONG& counter = global_perf_data->GetCtr32(WAIT_TIME,(CPrfData::INSTID__*)id);
	counter = val;

}//end native method




/////////////////////////////////////////////////////////////////////////////
//				SUB SEQUENCE TIMER PO INSTANCE NATIVE METHODS
/////////////////////////////////////////////////////////////////////////////


/*
 * Class:     com_scapatech_hyades_core_statcon_testbench_TimerPOInstance
 * Method:    addInstance
 * Signature: (Ljava/lang/String;)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_hyades_core_statcon_testbench_TimerPOInstance_addInstance
(JNIEnv* env, jobject obj, jstring iname) {

	//
	// Get the char* from the jstring
	//
    const char *str = env->GetStringUTFChars(iname, 0);

	//
	// get the unicode from the char*
	//
	wchar_t u_iname[1024];
	MultiByteToWideChar(CP_ACP,MB_PRECOMPOSED,(char*)str,-1,u_iname,1024);


	//
	// Garbage collect the jstring
	//
    env->ReleaseStringUTFChars(iname, str);

	//
	// Create a new instance
	//
	CPrfData::INSTID__* instidA = global_perf_data->AddInstance(SCAPA_TIMER,u_iname,0,0);

	if (( (int) instidA ) == -1) {
		fwprintf(stdout,L"instance creation failed\n");
	}//end if

	//
	// return its instance ID
	//
	return (jint)instidA;
}//end native method


/*
 * Class:     com_scapatech_hyades_core_statcon_testbench_TimerPOInstance
 * Method:    removeInstance
 * Signature: (I)V
 */
JNIEXPORT void JNICALL Java_com_scapatech_hyades_core_statcon_testbench_TimerPOInstance_removeInstance
(JNIEnv *, jobject, jint instid) {

	global_perf_data->RemoveInstance(SCAPA_TIMER,(CPrfData::INSTID__*)instid);

}//end native method

/*
 * Class:     com_scapatech_hyades_core_statcon_testbench_TimerPOInstance
 * Method:    setFailRate
 * Signature: (II)V
 */
JNIEXPORT void JNICALL Java_com_scapatech_hyades_core_statcon_testbench_TimerPOInstance_setFailRate
(JNIEnv *, jobject, jint id, jint val) {

	LONG& counter = global_perf_data->GetCtr32(SSFAIL_RATE,(CPrfData::INSTID__*)id);
	counter = val;

}//end native method

/*
 * Class:     com_scapatech_hyades_core_statcon_testbench_TimerPOInstance
 * Method:    setTaskTime
 * Signature: (II)V
 */
JNIEXPORT void JNICALL Java_com_scapatech_hyades_core_statcon_testbench_TimerPOInstance_setTaskTime
(JNIEnv *, jobject, jint id, jint val) {

	LONG& counter = global_perf_data->GetCtr32(SSTASK_TIME,(CPrfData::INSTID__*)id);
	counter = val;

}//end native method

/*
 * Class:     com_scapatech_hyades_core_statcon_testbench_TimerPOInstance
 * Method:    setWaitTime
 * Signature: (II)V
 */
JNIEXPORT void JNICALL Java_com_scapatech_hyades_core_statcon_testbench_TimerPOInstance_setWaitTime
(JNIEnv *, jobject, jint id, jint val) {

	LONG& counter = global_perf_data->GetCtr32(SSWAIT_TIME,(CPrfData::INSTID__*)id);
	counter = val;

}//end native method

/*
 * Class:     com_scapatech_hyades_core_statcon_testbench_TimerPOInstance
 * Method:    startup
 * Signature: ()V
 */
JNIEXPORT void JNICALL Java_com_scapatech_hyades_core_statcon_testbench_TimerPOInstance_startup
(JNIEnv *env, jclass c) {
	Java_com_scapatech_hyades_core_statcon_testbench_ModalityPOInstance_startup(env,c);
}//end native method
