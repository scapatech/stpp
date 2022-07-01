// tester.cpp : Defines the entry point for the console application.
//

#include "stdafx.h"

//extern "C" __declspec(dllimport) UINT amendFile(LPWSTR file, LPWSTR regex, LPWSTR replacement);
//extern "C" __declspec(dllimport) UINT installConnector(LPWSTR connector, LPWSTR installDir, LPWSTR version);
extern "C" __declspec(dllimport) UINT amendString(char* source, char* regex, char* replacement, char** replaced);

int testAmendString()
{
	char* replaced = NULL;
	int result = 0;//amendString("wibblewobbleweeble", "wobble", "waggle", &replaced);
	MessageBox(NULL, replaced, "testAmendString", MB_OK);
	free(replaced);
	return result;
}

int _tmain(int argc, _TCHAR* argv[])
{
	return testAmendString();
}

