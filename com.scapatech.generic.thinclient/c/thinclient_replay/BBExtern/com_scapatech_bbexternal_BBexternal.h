#include "jni.h"

#ifndef _Included_com_scapatech_bbexternal_BBexternal
#define _Included_com_scapatech_bbexternal_BBexternal
#ifdef __cplusplus
extern "C" {
#endif

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_Start(JNIEnv *, jclass);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_AutoBeginLoop(JNIEnv *, jclass);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_AutoEndLoop(JNIEnv *, jclass, jint);

JNIEXPORT jstring JNICALL Java_com_scapatech_bbexternal_BBexternal_GetLocalString(JNIEnv *, jclass, jstring, jstring, jstring, jstring, jint);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_ScriptMsg(JNIEnv *, jclass, jstring, jint, jint);
  
JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_SetVerdict(JNIEnv *, jclass, jstring, jstring, jstring);
  
JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_SetTimer(JNIEnv *, jclass, jstring, jstring); 

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_SetTimerClient(JNIEnv * env, jclass, jstring jName, jstring jType);
  
JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_SetTimerTime(JNIEnv *, jclass, jstring, jint, jint);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_SetTimerTimeDS(JNIEnv *, jclass, jstring, jint, jint, jstring);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_Rendezvous(JNIEnv *, jclass, jshort, jint);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_Wait(JNIEnv *, jclass, jint);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_GetWaitMulti(JNIEnv *, jclass);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_ScreenDump(JNIEnv *, jclass, jstring, jstring, jstring);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_GetState(JNIEnv *, jclass);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_SetState(JNIEnv *, jclass, jint);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_Finish(JNIEnv *, jclass, jint);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_StopScript(JNIEnv *, jclass, jstring, jint);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_StopTest(JNIEnv *, jclass, jstring, jint);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_Logging(JNIEnv *, jclass, jint);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_StillRunning(JNIEnv *, jclass);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_SetAutoTerminate(JNIEnv * env, jclass, jboolean);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_SetTimeout(JNIEnv * env, jclass, jint jTimeout);

JNIEXPORT jstring JNICALL Java_com_scapatech_bbexternal_BBexternal_GetClientHostName(JNIEnv * env, jclass);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_GetClientPID(JNIEnv * env, jclass);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_GetClientAgentID(JNIEnv * env, jclass);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_RunClientCommand(JNIEnv * env, jclass, jstring jCmd, jboolean jWait, jint jTimeout);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_GetNamedStateInt(JNIEnv * env, jclass, jstring jName);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_SetNamedStateInt(JNIEnv * env, jclass, jstring jName, jint jValue);

JNIEXPORT jstring JNICALL Java_com_scapatech_bbexternal_BBexternal_GetNamedStateStr(JNIEnv * env, jclass, jstring jName);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_SetNamedStateStr(JNIEnv * env, jclass, jstring jName, jstring jValue);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_CreateTransportAgent(JNIEnv * env, jclass);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_TransportAgentSetProperty(JNIEnv * env, jclass, jint agentId, jstring jPropName, jstring jPropValue);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_StartTransportAgent(JNIEnv * env, jclass, jint agentId, jint port);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_StopTransportAgent(JNIEnv * env, jclass, jint agentId);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_WinPerfCreateCounter(JNIEnv * env, jclass, jstring jPerfobj, jstring jCounter, jint type);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_WinPerfCreateInstance(JNIEnv * env, jclass, jstring jInstance);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_WinPerfSampleValues(JNIEnv * env, jclass);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_WinPerfUpdateCounters(JNIEnv * env, jclass);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_WinPerfSetCounterValue(JNIEnv * env, jclass, jint counterId, jdouble value);

JNIEXPORT jint JNICALL Java_com_scapatech_bbexternal_BBexternal_WinPerfSetInstanceValue(JNIEnv * env, jclass, jint counterId, jint instanceId, jdouble value);

JNIEXPORT jstring JNICALL Java_com_scapatech_bbexternal_BBexternal_Decrypt(JNIEnv * env, jclass, jstring jEncrypted);

#ifdef __cplusplus
}
#endif
#endif
