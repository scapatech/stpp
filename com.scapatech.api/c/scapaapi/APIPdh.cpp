#include "scapaapi.hpp"

// None of this code is currently used because these Pdh functions are only accessible through the Scapa PAPI (via Tasks in other words).
// Currently the Pdh functions are very specific to the STPPDB; the PdhQuerySample function sends its data exclusively to the STPPDB (via the engine utils/callback mechanism).
// Thus there is no point in making them available to the more public Scapa API and Scapa JAPI, since those interfaces are not inherently backed by the STPPDB.
// We may want to open up this functionality one day, but for now its probably best to hide it completely.

/*

// PdhQuery - Create
extern "C" __declspec(dllexport) int __cdecl PdhQueryCreate(int* id, char* host, char* counters, int* errId, int* errMsgLen)
{
	return CreatePdhQuery(NULL, errId, errMsgLen, NULL, id, host, counters);
}
extern "C" __declspec(dllexport) int __stdcall StdPdhQueryCreate(int* id, char* host, char* counters, int* errId, int* errMsgLen)
{
	return PdhQueryCreate(id, host, counters, errId, errMsgLen);
}

// PdhQuery - Destroy
extern "C" __declspec(dllexport) int __cdecl PdhQueryDestroy(int id, int* errId, int* errMsgLen)
{
	return DestroyPdhQuery(NULL, errId, errMsgLen, NULL, id);
}
extern "C" __declspec(dllexport) int __stdcall StdPdhQueryDestroy(int id, int* errId, int* errMsgLen)
{
	return PdhQueryDestroy(id, errId, errMsgLen);
}

// PdhQuery - Sample
extern "C" __declspec(dllexport) int __cdecl PdhQuerySample(int id, int* errId, int* errMsgLen)
{
	return SamplePdhQuery(NULL, errId, errMsgLen, NULL, id);
}
extern "C" __declspec(dllexport) int __stdcall StdPdhQuerySample(int id, int* errId, int* errMsgLen)
{
	return PdhQuerySample(id, errId, errMsgLen);
}

// PdhBrowse - not complete !
extern "C" __declspec(dllexport) int __cdecl BrowseCountersPDH(char* counters, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return browsePdhCounters(NULL, errId, errMsgLen, NULL, counters);
}
extern "C" __declspec(dllexport) int __stdcall StdBrowseCountersPDH(char* counters, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return BrowseCountersPDH(counters, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiDataCollection_jniBrowseCountersPDH(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, NULL, NULL, PDH__BROWSE, "");
	jstring jCounters = NULL;
	char* counters = NULL;

	if (rtn = browsePdhCounters(NULL, &errId, &errMsgLen, myMethodDesc, counters) == SUCCESS)
		rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, counters, &jCounters);

	free(counters);

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jCounters;
}

*/


