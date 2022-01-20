#include "scapaapi.hpp"

extern "C" __declspec(dllexport) int __cdecl DumpToFile(char* filePath, char* fileContent, int overwrite, int* errId, int* errMsgLen)
{
	return dumpToFile(NULL, errId, errMsgLen, NULL, filePath, fileContent, overwrite != 0);
}
extern "C" __declspec(dllexport) int __stdcall StdDumpToFile(char* filePath, char* fileContent, int overwrite, int* errId, int* errMsgLen)
{
	return DumpToFile(filePath, fileContent, overwrite, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiFileSystem_jniDumpToFile(JNIEnv* env, jobject caller, jstring jPath, jstring jContent, jboolean overwrite)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, NULL, NULL, SCAPAAPI__FILE_DUMP, "");
	char* path = NULL;
	
	if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jPath, &path)) == SUCCESS)
	{
		char* content = NULL;

		if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jContent, &content)) == SUCCESS)
		{
			rtn = dumpToFile(NULL, &errId, &errMsgLen, myMethodDesc, path, content, overwrite != 0);
		}

		free(content);
	}
	
	free(path);

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);									// Throw a ScapaAPIException (if rtn is non-zero)

	if (freeMethod)
		free(myMethodDesc);

	return rtn;

}
