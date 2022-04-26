#include "ThinClient.hpp"
#include "replayer.hpp"

static HashTable* replayerHash;

Replayer* getReplayer(int id)
{
	char idstring[128];
	sprintf(idstring, "%d",id);
	return (Replayer*) tableGet(replayerHash, idstring);
}

void putReplayer(int id, Replayer* replayer)
{
	char idstring[128];
	sprintf(idstring, "%d",id);
	tablePut(replayerHash, idstring, (SE_XINT64) replayer);
}

/*
 * Class:     ThinClientWrapper
 * Method:    Startup
 * Signature: (ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_mediator_ThinClient_ThinClientWrapper_Startup
  (JNIEnv *env, jclass jcls, jint jid, jstring jprotocol, jstring jusername, jstring jpassword, 
  jstring jaddress, jstring jtype, jstring jdomain, jstring jkeystrokes, jstring jkeystrokesdelay, 
  jstring jhres, jstring jvres, jstring jworkdir, jstring jobjectini, jstring japprog, jstring jdelay)
{
	SE_HANDLE *handle = NULL;
	Replayer *gReplayer;
	jint sts;

	if (replayerHash == NULL)
		replayerHash = tableCreate();

	char* protocol = (char*)env->GetStringUTFChars(jprotocol, 0);
	char* username = (char*)env->GetStringUTFChars(jusername, 0);
	char* password = (char*)env->GetStringUTFChars(jpassword, 0);
	char* address = (char*)env->GetStringUTFChars(jaddress, 0);
	char* type = (char*)env->GetStringUTFChars(jtype, 0);
	char* domain = (char*)env->GetStringUTFChars(jdomain, 0);
	char* keystrokes = (char*)env->GetStringUTFChars(jkeystrokes, 0);
	char* keystrokesdelay = (char*)env->GetStringUTFChars(jkeystrokesdelay, 0);
	char* hres = (char*)env->GetStringUTFChars(jhres, 0);
	char* vres = (char*)env->GetStringUTFChars(jvres, 0);
	char* workdir = (char*)env->GetStringUTFChars(jworkdir, 0);
	char* objectini = (char*)env->GetStringUTFChars(jobjectini, 0);
	char* approg = (char*)env->GetStringUTFChars(japprog, 0);
	char* delay = (char*)env->GetStringUTFChars(jdelay, 0);

	int id = jid;
	int ntype = atoi(type);
	int nkeystrokesdelay = atoi(keystrokesdelay);
	int nhres = atoi(hres);
	int nvres = atoi(vres);
	int ndelay = atoi(delay);

	gReplayer = new Replayer(0);	// NB - not sure what value to pass in here - what are those 4 extra args all about???

	sts = gReplayer->ThinClientStartup("JThinClientStartup", handle, protocol, username, password, address, ntype, domain, keystrokes, nkeystrokesdelay, nhres, nvres, workdir, objectini, approg, ndelay, &engineutils);
	
	if (sts == 0)
		putReplayer(id, gReplayer);	
	
	env->ReleaseStringUTFChars(jprotocol, protocol);
	env->ReleaseStringUTFChars(jusername, username);
	env->ReleaseStringUTFChars(jpassword, password);
	env->ReleaseStringUTFChars(jaddress, address);
	env->ReleaseStringUTFChars(jtype, type);
	env->ReleaseStringUTFChars(jdomain, domain);
	env->ReleaseStringUTFChars(jkeystrokes, keystrokes);
	env->ReleaseStringUTFChars(jkeystrokesdelay, keystrokesdelay);
	env->ReleaseStringUTFChars(jhres, hres);
	env->ReleaseStringUTFChars(jvres, vres);
	env->ReleaseStringUTFChars(jworkdir, workdir);
	env->ReleaseStringUTFChars(jobjectini, objectini);
	env->ReleaseStringUTFChars(japprog, approg);
	env->ReleaseStringUTFChars(jdelay, delay);

	return sts;
}

/*
 * Class:     ThinClientWrapper
 * Method:    SetRecoveryConfigFile
 * Signature: (ILjava/lang/String;)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_mediator_ThinClient_ThinClientWrapper_SetRecoveryConfigFile
  (JNIEnv *env, jclass jcls, jint jid, jstring jrecoveryfile)
{
	SE_HANDLE *handle = NULL;

	int id = jid;
	char* recoveryfile = (char*)env->GetStringUTFChars(jrecoveryfile, 0);

	Replayer *gReplayer = getReplayer(id);

	jint sts;
	sts = (jint)gReplayer->ThinClientSetRecoveryConfig("SetRecoveryConfigFile", handle, recoveryfile);

	env->ReleaseStringUTFChars(jrecoveryfile, recoveryfile);

	return sts;
}

/*
 * Class:     ThinClientWrapper
 * Method:    SetScript
 * Signature: (ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)I
 */                    
JNIEXPORT jint JNICALL Java_com_scapatech_mediator_ThinClient_ThinClientWrapper_SetScript
  (JNIEnv *env, jclass jcls, jint jid, jstring jexecute, jstring jscript, jstring jinitialize, jstring jgenFiles, jint jtype)
{
	SE_HANDLE *handle = NULL;
	jint sts;
	int id = jid;

	char* execute = (char*)env->GetStringUTFChars(jexecute, 0);
	char* script = (char*)env->GetStringUTFChars(jscript, 0);
	char* initialize = (char*)env->GetStringUTFChars(jinitialize, 0);
	char* genFiles = (char*)env->GetStringUTFChars(jgenFiles, 0);
	int type = jtype;

	Replayer* gReplayer = getReplayer(id);

	sts = (jint) gReplayer->ThinClientSetScript("SetScript", handle, execute, script, initialize, genFiles, type, FALSE, 0);

	env->ReleaseStringUTFChars(jexecute, execute);
	env->ReleaseStringUTFChars(jscript, script);
	env->ReleaseStringUTFChars(jinitialize, initialize);
	env->ReleaseStringUTFChars(jgenFiles, genFiles);

	return sts;
}

/*
 * Class:     ThinClientWrapper
 * Method:    Initialize
 * Signature: (I)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_mediator_ThinClient_ThinClientWrapper_Initialize
  (JNIEnv *env, jclass jcls, jint jid)
{
	SE_HANDLE *handle = NULL;
	jint sts;
	int id = jid;

	Replayer* gReplayer = getReplayer(id);

	sts = (jint) gReplayer->ThinClientStartSession("Initialize", handle, NULL, NULL);
	return sts;
}

/*
 * Class:     ThinClientWrapper
 * Method:    Start
 * Signature: (I)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_mediator_ThinClient_ThinClientWrapper_Start
  (JNIEnv *env, jclass jcls, jint jid)
{
	SE_HANDLE *handle = NULL;
	int id = jid;
	Replayer *gReplayer = getReplayer(id);
	jint sts;
	sts = (jint) gReplayer->ThinClientStartScript("Start", handle, 0, 0, 1000, 0);

	return sts;
}


/*
 * Class:     ThinClientWrapper
 * Method:    Listener
 * Signature: (I)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_mediator_ThinClient_ThinClientWrapper_Listener
  (JNIEnv *env, jclass jcls, jint jid)
{
	SE_HANDLE *handle = NULL;
	int id = jid;

	Replayer *gReplayer = getReplayer(id);
	jint sts;
	sts = (jint) gReplayer->ThinClientListener("Listener", handle, 0, 0, 1000, 0);

	return sts;
}

/*
 * Class:     ThinClientWrapper
 * Method:    SetRuntimeVar
 * Signature: (IIIII)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_mediator_ThinClient_ThinClientWrapper_SetRuntimeVar
  (JNIEnv *env, jclass jcls, jint jid, jint jautores, jint jband, jint jwait, jint jpickerVal)
{
	SE_HANDLE *handle = NULL;
	jint sts;
	int id = jid;
	int autores = jautores;
	int band = jband;
	int wait = jwait;
	int pickerVal = jpickerVal;

	Replayer* gReplayer = getReplayer(id);

	sts = (jint) gReplayer->SetRuntimeVars("SetRuntimeVar", handle, autores, band, wait, pickerVal);
	return sts;
}

/*
 * Class:     ThinClientWrapper
 * Method:    PullFile
 * Signature: (ILjava/lang/String;Ljava/lang/String;)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_mediator_ThinClient_ThinClientWrapper_PullFile
  (JNIEnv *env, jclass jcls, jint jid, jstring jsource, jstring jdestination)
{
	SE_HANDLE *handle = NULL;
	jint sts;
	int id = jid;

	char* source = (char*)env->GetStringUTFChars(jsource, 0);
	char* destination = (char*)env->GetStringUTFChars(jdestination, 0);

	Replayer* gReplayer = getReplayer(id);

	sts = (jint) gReplayer->ThinClientPullFile("PullFile", handle, source, destination);

	env->ReleaseStringUTFChars(jsource, source);
	env->ReleaseStringUTFChars(jdestination, destination);

	return sts;
}

/*
 * Class:     ThinClientWrapper
 * Method:    PushFile
 * Signature: (ILjava/lang/String;Ljava/lang/String;)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_mediator_ThinClient_ThinClientWrapper_PushFile
  (JNIEnv *env, jclass jcls, jint jid, jstring jsource, jstring jdestination)
{
	SE_HANDLE *handle = NULL;
	jint sts;
	int id = jid;

	char* source = (char*)env->GetStringUTFChars(jsource, 0);
	char* destination = (char*)env->GetStringUTFChars(jdestination, 0);

	Replayer* gReplayer = getReplayer(id);

	sts = (jint) gReplayer->ThinClientPushFile("PushFile", handle, source, destination);

	env->ReleaseStringUTFChars(jsource, source);
	env->ReleaseStringUTFChars(jdestination, destination);
	return sts;
}

/*
 * Class:     ThinClientWrapper
 * Method:    Finish
 * Signature: (I)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_mediator_ThinClient_ThinClientWrapper_Finish
  (JNIEnv *env, jclass jcls, jint jid)
{
	SE_HANDLE *handle = NULL;
	int id = jid;

	Replayer *gReplayer = getReplayer(id);
	jint sts;
	sts = (jint) gReplayer->ThinClientFinishScript("Finish", handle);

	return sts;
}

/*
 * Class:     ThinClientWrapper
 * Method:    Cleanup
 * Signature: (I)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_mediator_ThinClient_ThinClientWrapper_Cleanup
  (JNIEnv *env, jclass jcls, jint jid)
{
 	SE_HANDLE * handle = NULL;
	jint sts;
	int id = jid;
	Replayer* gReplayer = getReplayer(id);
	sts = (jint) gReplayer->ThinClientCleanup("Cleanup", handle);
	return sts;
}

/*
 * Class:     ThinClientWrapper
 * Method:    Blocking
 * Signature: (I)I
 */
JNIEXPORT jint JNICALL Java_com_scapatech_mediator_ThinClient_ThinClientWrapper_Blocking
  (JNIEnv *env, jclass jcls, jint jid)
{
	SE_HANDLE *handle = NULL;
	int id = jid;

	Replayer *gReplayer = getReplayer(id);
	jint sts;
	sts = (jint) gReplayer->StartIteration("Blocking", handle);

	return sts;
}
