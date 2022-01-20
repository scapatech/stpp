#include "repagent.hpp"

int MetaFrameAgent::GetSysInfo(char **pSysInfo, char *params)
{
	char methodDesc[] = "MetaFrameAgent::GetSysInfo";
	int sts = MESSAGE_ERROR;

	const char *cmdPrefix = "winmsd /report SysInfo.txt /categories";
	char *defaultOptions = "\"System Summary\"";
	char *cmd = NULL;
	char *cmdOptions = NULL;

	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Started");
	
	if (params != NULL && strlen(params) > 0)
		cmdOptions = params;
	else
		cmdOptions = defaultOptions;

	if((cmd = (char*)malloc(strlen(cmdPrefix) + strlen(cmdOptions) + 4)) != NULL)
	{
		int strSize = 0;

		sprintf(cmd, "%s %s\0", cmdPrefix, cmdOptions);

		if (GetInfoFromCmdLine(pSysInfo, &strSize, cmd, "Processor", TRUE)) 
		{
			sts = MESSAGE_SUCCESS;
		}
		else
		{
			//WinMsd failed get SysInfo directly
			char* userName = (char*) malloc(sizeof(char)*256+1);
			unsigned long num = 256+1;
			TCHAR  compName[256];
			DWORD  bufCharCount = 256;
			char buf[1024];

			GetUserName(userName, &num);
			sprintf(buf, "User: %s\0", userName);
			SetInfo(pSysInfo, buf, &strSize);

			GetComputerName(compName, &bufCharCount);
			sprintf(buf, "Server: %s\0", compName);
  			SetInfo(pSysInfo, buf, &strSize);
 
			SYSTEM_INFO siSysInfo;
			GetSystemInfo(&siSysInfo);

			sprintf(buf, "Number of processors: %u\0", siSysInfo.dwNumberOfProcessors);
			SetInfo(pSysInfo, buf, &strSize);
			sprintf(buf, "Page size: %u\0", siSysInfo.dwPageSize);
			SetInfo(pSysInfo, buf, &strSize);
			sprintf(buf, "Processor type: %u\0", siSysInfo.dwProcessorType);
			SetInfo(pSysInfo, buf, &strSize);

			if (!GetInfoFromCmdLine(pSysInfo, &strSize, "VER >SysInfo.txt", NULL, FALSE)) 
				SetOSVersion(pSysInfo, &strSize);

			GetInfoFromCmdLine(pSysInfo, &strSize, "MEM >SysInfo.txt", NULL, FALSE);

			sts = MESSAGE_SUCCESS;

			free(userName);
		}

		free(cmd);

		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Succeeded (SysInfo: [%s])", *pSysInfo);
	}
	else
		logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. Memory Allocation failure.");

	return sts;
}

BOOL MetaFrameAgent::GetInfoFromCmdLine(char **pSysInfo, int *strSize, char *cmdLine, char *tag, BOOL isUnicode)
{
	char methodDesc[] = "MetaFrameAgent::GetInfoFromCmdLine";
	BOOL sts = FALSE;
	PROCESS_INFORMATION cmdProcInfo;
	STARTUPINFO si;

	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Started");

	memset(&si, 0, sizeof(si));
	si.cb = sizeof(si);

	if (CreateProcess (NULL, cmdLine, NULL, NULL, TRUE, CREATE_DEFAULT_ERROR_MODE, NULL, NULL, &si, &cmdProcInfo))
	{
		const char *filePath = "SysInfo.txt";
		char *fileContent = NULL;

		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Waiting for process (\"%s\") to end...", cmdLine);

		WaitForSingleObject(cmdProcInfo.hProcess, 120000);

		Sleep(500);

		if (isUnicode)
			fileContent = ConvertUnicodeFile(filePath);
		else
			fileContent = ConvertAnsiFile(filePath);

		if (fileContent != NULL)
		{
			sts = TRUE;

			if (tag != NULL && strstr(fileContent, tag) == NULL)
			{
				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Failed. Tag: \"%s\" not found in SysInfo file", tag);
				sts = FALSE;
			}

			if (sts)
				SetInfo(pSysInfo, fileContent, strSize);

			free(fileContent);

			if (sts)
				logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Succeeded");
		}
		else
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Failed. SysInfo file is empty");

		DeleteFile(filePath);
	}
	else
		logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. CreateProcess(\"%s\") failed.", cmdLine);

	return sts;
}

char* MetaFrameAgent::ConvertUnicodeFile(const char *filePath) 
{
	char methodDesc[] = "MetaFrameAgent::ConvertUnicodeFile";
	char* buf = NULL;
	FILE* infile;

	if((infile = _wfopen(L"SysInfo.txt", L"r")) != NULL)
	{
		BOOL broken = FALSE;
		int i=0;

		// Wait until file is finished (can't use WaitForSingleObject as control has passed to another process)
		while (fgetwc(infile) == WEOF && i++ < 300 && !broken)
		{
			fclose(infile);
			Sleep(1000);

			if((infile = _wfopen(L"SysInfo.txt", L"r")) == NULL)
			{
				broken = TRUE;
				logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. _wfopen(\"SysInfo.txt\") failed.");
			}
		}

		if (!broken)
		{
			wint_t read;

			// Bypass dodgy chars at start of file
			fgetwc(infile);
			read = fgetwc(infile);

			if (read != WEOF)
			{
				int bufsiz = 1024;

				if ((buf = (char*)malloc(sizeof(char) * bufsiz)) != NULL)
				{
					int bufptr = 0;

					memset(buf, '\0', bufsiz);

					while (read != WEOF) 
					{
						sprintf(buf, "%s%Lc\0", buf, read);
						bufptr++;

						if (bufptr == bufsiz)
						{
							// Grow buffer
							bufsiz += 1024;
							buf = (char*)realloc(buf, bufsiz);
						}
						
						read = fgetwc(infile);
					}

					buf[bufptr++] = '\0';
				}
				else
					logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. Memory Allocation failure.");
			}
			else
				logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Failed. File: \"SysInfo.txt\" is empty.");

			fclose(infile);
		}
	}
	else
		logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. _wfopen(\"SysInfo.txt\") failed.");

	return buf;
}


char* MetaFrameAgent::ConvertAnsiFile(const char *filePath) 
{
	char methodDesc[] = "MetaFrameAgent::ConvertAnsiFile";
	char* buf = NULL;
	FILE* infile;

	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Started");

	if((infile = fopen(filePath, "r")) != NULL)
	{
		BOOL broken = FALSE;
		char read;
		int i = 0;

		while ((read = fgetc(infile)) == EOF && i++ < 120 && !broken)
		{
			fclose(infile);
			Sleep(1000);

			if((infile = fopen(filePath, "r")) == NULL)
			{
				broken = TRUE;
				logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. fopen(\"%s\") failed.", filePath);
			}
		}

		if (!broken)
		{
			if (read != EOF)
			{
				int bufsiz = 1024;

				if ((buf = (char*)malloc(sizeof(char) * bufsiz)) != NULL)
				{
					int bufptr = 0;

					memset(buf, '\0', bufsiz);

					while (read != EOF) 
					{
						buf[bufptr++] = read;

						if (bufptr == bufsiz-1) 
						{
							// Grow buffer
							bufsiz += 1024;
							buf = (char*)realloc(buf, bufsiz);
						}
						
						read = fgetc(infile);
					}

					buf[bufptr++] = '\0';
				}
				else
					logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. Memory Allocation failure.");
			}
			else
				logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Failed. File: \"%s\" is empty.", filePath);
			
			fclose(infile);
		}
	}
	else
		logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. fopen(\"%s\") failed.", filePath);

	return buf;
}


void MetaFrameAgent::SetInfo(char **pSysInfo, char *buf, int *strSize)
{
	if (buf != NULL)
	{
		char methodDesc[] = "MetaFrameAgent::SetInfo";

		char *sysInfo = *pSysInfo;
		int newSize = 1024;
		int bufSize = strlen(buf);
		BOOL broken = FALSE;

		if (*strSize == 0)
		{
			if ((*pSysInfo = (char*)malloc(newSize)) != NULL)
			{
				memset(*pSysInfo, '\0', newSize);
				*strSize = newSize;

				strcpy(*pSysInfo, "");
			}
			else
			{
				broken = TRUE;
				logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. Memory Allocation failure.");
			}
		}

		while ((int)sizeof(*pSysInfo) + bufSize + 2 > *strSize && !broken)
			if ((*pSysInfo = (char*)realloc(*pSysInfo, *strSize + newSize)) != NULL)
				*strSize += newSize;
			else
			{
				broken = TRUE;
				logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. Memory Allocation failure.");
			}

		if (!broken)
		{
			strcat(*pSysInfo, "\n");
			strcat(*pSysInfo, buf);
		}
	}
}

void MetaFrameAgent::SetOSVersion(char **pSysInfo, int *strSize)
{
	OSVERSIONINFOEX osvi;
	SYSTEM_INFO si;
	PGNSI pGNSI;
	BOOL bOsVersionInfoEx;
	char buf[1024];

	// Try calling GetVersionEx using the OSVERSIONINFOEX structure.
	// If that fails, try using the OSVERSIONINFO structure.
	ZeroMemory(&osvi, sizeof(OSVERSIONINFOEX));
	osvi.dwOSVersionInfoSize = sizeof(OSVERSIONINFOEX);

	#pragma warning(disable:4996) 
	if( !(bOsVersionInfoEx = GetVersionEx ((OSVERSIONINFO *) &osvi)) )
	{
		osvi.dwOSVersionInfoSize = sizeof (OSVERSIONINFO);
		if (! GetVersionEx ( (OSVERSIONINFO *) &osvi) ) 
			return;
	}
	#pragma warning(default:4996)

	sprintf(buf, "OS Version %d.%d.%d SP %d.%d\0", 
		osvi.dwMajorVersion,
		osvi.dwMinorVersion,
		osvi.dwBuildNumber,
		osvi.wServicePackMajor,
		osvi.wServicePackMinor);

	SetInfo(pSysInfo, buf, strSize);

	switch (osvi.dwPlatformId)
	{
		// Test for the Windows NT product family.
		case VER_PLATFORM_WIN32_NT:
		{
			// Test for the specific product.
			if ( osvi.dwMajorVersion == 6 && osvi.dwMinorVersion == 0 )
			{
				SetInfo(pSysInfo, "Microsoft Windows Vista OR Windows Server \"Longhorn\"", strSize);
				/*if( osvi.wProductType == VER_NT_WORKSTATION )
					printf ("Microsoft Windows Vista ");
				else printf ("Windows Server \"Longhorn\" " );*/
			}

			if ( osvi.dwMajorVersion == 5 && osvi.dwMinorVersion == 2 )
			{
				// Use GetProcAddress to avoid load issues on Windows 2000
				pGNSI = (PGNSI) GetProcAddress(	GetModuleHandle("kernel32.dll"), "GetNativeSystemInfo");
				if(NULL != pGNSI)
					pGNSI(&si);

				/*if( GetSystemMetrics(SM_SERVERR2) )
					SetInfo(pSysInfo, "Microsoft Windows Server 2003 \"R2\"", strSize);
				else*/
					SetInfo(pSysInfo, "Microsoft Windows XP Professional x64 Edition OR Microsoft Windows Server 2003", strSize);

/*				else if( osvi.wProductType == VER_NT_WORKSTATION &&	si.wProcessorArchitecture==PROCESSOR_ARCHITECTURE_AMD64)
					printf( "Microsoft Windows XP Professional x64 Edition ");
				else printf ("Microsoft Windows Server 2003, ");*/
			}

			if ( osvi.dwMajorVersion == 5 && osvi.dwMinorVersion == 1 )
				SetInfo(pSysInfo, "Microsoft Windows XP ", strSize);

			if ( osvi.dwMajorVersion == 5 && osvi.dwMinorVersion == 0 )
				SetInfo(pSysInfo, "Microsoft Windows 2000 ", strSize);

			if ( osvi.dwMajorVersion <= 4 )
				SetInfo(pSysInfo, "Microsoft Windows NT ", strSize);

			// Test for specific product on Windows NT 4.0 SP6 and later.
			if( bOsVersionInfoEx )
			{
				// Test for the server type.
				//if ( osvi.wProductType == VER_NT_SERVER || osvi.wProductType == VER_NT_DOMAIN_CONTROLLER )
				{
					if(osvi.dwMajorVersion==5 && osvi.dwMinorVersion==2)
					{
						if ( si.wProcessorArchitecture==PROCESSOR_ARCHITECTURE_IA64 )
						{
							SetInfo(pSysInfo, "Datacenter OR Enterprise Edition for Itanium-based Systems", strSize);
							/*if( osvi.wSuiteMask & VER_SUITE_DATACENTER )
								SetInfo(pSysInfo, "Datacenter Edition for Itanium-based Systems", strSize);
							else if( osvi.wSuiteMask & VER_SUITE_ENTERPRISE )
								SetInfo(pSysInfo, "Enterprise Edition for Itanium-based Systems", strSize);
								*/
						}
						/*else if ( si.wProcessorArchitecture==PROCESSOR_ARCHITECTURE_AMD64 )
						{
							if( osvi.wSuiteMask & VER_SUITE_DATACENTER )
								printf ( "Datacenter x64 Edition " );
							else if( osvi.wSuiteMask & VER_SUITE_ENTERPRISE )
								printf ( "Enterprise x64 Edition " );
							else printf( "Standard x64 Edition " );
						}
						else
						{
							if( osvi.wSuiteMask & VER_SUITE_DATACENTER )
								printf ( "Datacenter Edition " );
							else if( osvi.wSuiteMask & VER_SUITE_ENTERPRISE )
								printf ( "Enterprise Edition " );
							else if ( osvi.wSuiteMask == VER_SUITE_BLADE )
								printf ( "Web Edition " );
							else printf ( "Standard Edition " );
						}*/
					}
					/*else if(osvi.dwMajorVersion==5 && osvi.dwMinorVersion==0)
					{
						if( osvi.wSuiteMask & VER_SUITE_DATACENTER )
							printf ( "Datacenter Server " );
						else if( osvi.wSuiteMask & VER_SUITE_ENTERPRISE )
							printf ( "Advanced Server " );
						else printf ( "Server " );
					}
					else  // Windows NT 4.0 
					{
						if( osvi.wSuiteMask & VER_SUITE_ENTERPRISE )
							printf ("Server 4.0, Enterprise Edition " );
						else printf ( "Server 4.0 " );
					}*/
				}
			}
			// Test for specific product on Windows NT 4.0 SP5 and earlier
			else  
			{
				HKEY hKey;
				char szProductType[80];
				int BUFSIZE = 80;
				DWORD dwBufLen=BUFSIZE;
				LONG lRet;

				lRet = RegOpenKeyEx( HKEY_LOCAL_MACHINE,
					"SYSTEM\\CurrentControlSet\\Control\\ProductOptions",
					0, KEY_QUERY_VALUE, &hKey );
				if( lRet != ERROR_SUCCESS )
					return;

				lRet = RegQueryValueEx( hKey, "ProductType", NULL, NULL,
					(LPBYTE) szProductType, &dwBufLen);
				RegCloseKey( hKey );

				if( (lRet != ERROR_SUCCESS) || (dwBufLen > (DWORD)BUFSIZE) )
					return;

				if ( lstrcmpi( "WINNT", szProductType) == 0 )
					SetInfo(pSysInfo, "Workstation ", strSize);
				if ( lstrcmpi( "LANMANNT", szProductType) == 0 )
					SetInfo(pSysInfo, "Server " , strSize);
				if ( lstrcmpi( "SERVERNT", szProductType) == 0 )
					SetInfo(pSysInfo, "Advanced Server ", strSize);

				sprintf(buf, "%d.%d \0", osvi.dwMajorVersion, osvi.dwMinorVersion );
				SetInfo(pSysInfo, buf, strSize);
			}

			// Display service pack (if any) and build number.
			if( osvi.dwMajorVersion == 4 && lstrcmpi( osvi.szCSDVersion, "Service Pack 6" ) == 0 )
			{ 
				HKEY hKey;
				LONG lRet;

				// Test for SP6 versus SP6a.
				lRet = RegOpenKeyEx( HKEY_LOCAL_MACHINE,
					"SOFTWARE\\Microsoft\\Windows NT\\CurrentVersion\\Hotfix\\Q246009",
					0, KEY_QUERY_VALUE, &hKey );
				if( lRet == ERROR_SUCCESS )
				{
					sprintf(buf, "Service Pack 6a (Build %d)\n\0", osvi.dwBuildNumber & 0xFFFF );
					SetInfo(pSysInfo, buf, strSize);
				}
				else // Windows NT 4.0 prior to SP6a
				{
					sprintf(buf, "%s (Build %d)\n\0", osvi.szCSDVersion, osvi.dwBuildNumber & 0xFFFF);
					SetInfo(pSysInfo, buf, strSize);
				}

				RegCloseKey( hKey );
			}
			else // not Windows NT 4.0 
			{
				sprintf(buf, "%s (Build %d)\n\0",	osvi.szCSDVersion, osvi.dwBuildNumber & 0xFFFF);
				SetInfo(pSysInfo, buf, strSize);
			}
		}
		break;

		// Test for the Windows Me/98/95.
		case VER_PLATFORM_WIN32_WINDOWS:
		{
			if (osvi.dwMajorVersion == 4 && osvi.dwMinorVersion == 0)
			{
				SetInfo(pSysInfo, "Microsoft Windows 95 ", strSize);
				if (osvi.szCSDVersion[1]=='C' || osvi.szCSDVersion[1]=='B')
					SetInfo(pSysInfo, "OSR2 " , strSize);
			} 

			if (osvi.dwMajorVersion == 4 && osvi.dwMinorVersion == 10)
			{
				SetInfo(pSysInfo, "Microsoft Windows 98 ", strSize);;
				if ( osvi.szCSDVersion[1]=='A' || osvi.szCSDVersion[1]=='B')
					SetInfo(pSysInfo, "SE " , strSize);
			} 

			if (osvi.dwMajorVersion == 4 && osvi.dwMinorVersion == 90)
			{
				SetInfo(pSysInfo, "Microsoft Windows Millennium Edition", strSize);
			} 
		}
		break;

		case VER_PLATFORM_WIN32s:
		{
			SetInfo(pSysInfo, "Microsoft Win32s", strSize);
		}
		break;
	}
}