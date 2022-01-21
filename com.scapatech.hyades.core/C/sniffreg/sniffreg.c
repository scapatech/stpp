/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 2000
 *
 * File: sniffreg.c
 * Component: Registry writer for sniffer port and host settings  
 * Overview: 
 * Author: B. Younger (BY)
 * Revisions: 
 *
 ***********************************************************************/

#include <windows.h>
#include <stdio.h>

#define SN_REG_ERROR_NONE		0
#define SN_REG_ERROR_BADKEY		1
#define SN_REG_ERROR_SET		2
#define SN_REG_ERROR_USAGE		3

#define PRINTF(x)(printf##x)
#ifdef _DEBUG
#define DEBUGF(x) PRINTF(x)
#else
#define DEBUGF(x)
#endif
	
int main(int argc, char **argv);

int APIENTRY WinMain(HINSTANCE hInstance,
                     HINSTANCE hPrevInstance,
                     LPSTR     lpCmdLine,
                     int       nCmdShow)
{
    return main(__argc, __argv);
}



int main(int argc, char **argv)
{   
    HKEY hkScapa;
    DWORD sz, err;
	char *collatorHost, *collatorPort;

	if(argc != 3)
	{
		DEBUGF(("Usage: %s host port", argv[0]));
		return SN_REG_ERROR_USAGE;		
	}

	collatorHost = argv[1];
	collatorPort = argv[2];
    
	if ((err = RegOpenKeyEx(HKEY_LOCAL_MACHINE, "SOFTWARE\\Scapa Express", 0, KEY_READ | KEY_WRITE, &hkScapa)) != ERROR_SUCCESS)
    {
         DEBUGF(("Cannot open registry key HKLM\\SOFTWARE\\Scapa Express"));
         return SN_REG_ERROR_BADKEY;
    }

    sz = 1 + strlen(collatorHost);

    if ((err = RegSetValueEx(hkScapa, "CollatorHost", 0, REG_SZ, (CONST BYTE *) collatorHost, sz)) != ERROR_SUCCESS)
    {
         DEBUGF(("Cannot set registry value HKLM\\SOFTWARE\\Scapa Express\\CollatorHost\n"));
         return SN_REG_ERROR_SET;
    }

    sz = 1 + strlen(collatorPort);

    if ((err = RegSetValueEx(hkScapa, "CollatorPort", 0, REG_SZ, (CONST BYTE *) collatorPort, sz)) != ERROR_SUCCESS)
    {
         DEBUGF(("Cannot set registry value HKLM\\SOFTWARE\\Scapa Express\\CollatorPort\n"));
		 return SN_REG_ERROR_SET;
    }

    (void) RegCloseKey(hkScapa);

	return SN_REG_ERROR_NONE;
}

