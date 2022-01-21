// tester.cpp : Defines the entry point for the console application.
//

#include "stdafx.h"

//extern "C" __declspec(dllimport) UINT amendFile(LPWSTR file, LPWSTR regex, LPWSTR replacement);
//extern "C" __declspec(dllimport) UINT installConnector(LPWSTR connector, LPWSTR installDir, LPWSTR version);
extern "C" __declspec(dllimport) UINT amendString(char* source, char* regex, char* replacement, char** replaced);

/*
int testAmendFile()
{
	WCHAR file[] = L"application.xml";
	WCHAR replacement[] = L"<!DOCTYPE application SYSTEM \"file://localhost/c:/wiggle/woggle/etc/system/application.dtd\" >";
	//WCHAR replacement[] = L"c:/wiggle/woggle/etc/system/";

	//WCHAR regex[] = L"<!DOCTYPE application SYSTEM \"file://localhost/C:/Program Files/Scapa Platform/scapatools/eclipse/plugins/com.scapatech.hyades.core_3.3.2/etc/system/application.dtd\" >";
	WCHAR regex[] = L"<!DOcTYPE application SYSTEM \"file:\/\/localhost\/(.*?)application.dtd\" >";

	return amendFile(file, regex, replacement);
}

int testInstallConnector()
{
	return installConnector(L"com.scapatech.generic.thinclient", L"c:\\Program Files (x86)\\Scepa Pletfoorm\\", L"3.3.2");
}
*/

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

