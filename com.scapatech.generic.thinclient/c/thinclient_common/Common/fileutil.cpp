#include <stdio.h>
#include "fileutil.hpp"

FileUtil::FileUtil(void)
{
}

FileUtil::~FileUtil(void)
{
}

int FileUtil::fgetlen(FILE* file) 
{
	int n = 0;
	
	rewind(file);

	while (fgetc(file) != EOF) 
		n++;

	if (feof(file) == 0) 
		return -1;

	if (ferror(file) != 0) 
		return -1;

	rewind(file);

	return n;
}

/**
 * Write a hexadecimal string to a file
 */
int FileUtil::hexToFile(char* hexfile, char* filepath) 
{
	char methodDesc[] = "FileUtil::hexToFile";
	int sts = -1;
	FILE* outfile;

	if ((outfile = fopen(filepath, "wb")) != NULL)
	{
		BOOL broken = FALSE;
		int i;
		char v, a, b;
		int hexlen = strlen(hexfile);

		for (i=0; i<hexlen && !broken; i+=2) 
		{
			if (hexfile[i] >= 65) 
				a = hexfile[i]-55;
			else 
				a = hexfile[i]-48;

			if (hexfile[i+1] >= 65) 
				b = hexfile[i+1]-55;
			else 
				b = hexfile[i+1]-48;

			v = (((b<<4) & 0xF0) | (a & 0x0F));

			if (fputc(v, outfile) == EOF) 
			{
				//logger->Log(se_handle, LOG_ERROR, GetLastError(), methodDesc, *logData, "Failed. Error writing character '%c' to file \"%s\"", v, outfile);
				broken = TRUE;
			}
		}

		fclose(outfile);
		
		if (!broken)
			sts = 0;
	}
	else
	{
		//logger->Log(se_handle, LOG_ERROR, GetLastError(), methodDesc, *logData, "Failed. fopen(\"%s\") failed.", filepath);
	}

	return sts;
}


/**
 * Read a file into a hexadecimal string
 */
int FileUtil::fileToHex(char** file, char* filepath) 
{
	char methodDesc[] = "ThinClient::fileToHex";
	int sts = -1;
	FILE* infile;

	if ((infile = fopen(filepath,"rb")) != NULL) 
	{
		int fsize;

		if ((fsize = fgetlen(infile)) >= 0)
		{
			char a,b,v;
			int vi;
			int hpointer = 0;
			int hexsize = fsize * 2;
			char *hexfile = (char*)malloc(hexsize + 1);
			
			memset(hexfile,'\0',(hexsize + 1));

			rewind(infile);
			vi = fgetc(infile);

			while (vi != EOF) 
			{
				v = (char)vi;
				
				a = v & 0x0F;
				b = (v>>4) & 0x0F;

				if (a < 10) 
					a = 48 + a;
				else if (a >= 10) 
					a = 65 + (a-10);

				hexfile[hpointer++] = a;

				if (b < 10) 
					b = 48 + b;
				else if (b >= 10) 
					b = 65 + (b-10);

				hexfile[hpointer++] = b;

				vi = fgetc(infile);
			}

			if (feof(infile) != 0)
			{
				if (ferror(infile) == 0)
				{
					*file = hexfile;
					sts = 0;
				}
				else
				{
					//logger->Log(se_handle, LOG_ERROR, GetLastError(), methodDesc, *logData, "Failed. Unexpected file error");
				}
			}
			else
			{
				//logger->Log(se_handle, LOG_ERROR, GetLastError(), methodDesc, *logData, "Failed. Unexpectedly failed to reach EOF");
			}
		}
		else
		{
			//logger->Log(se_handle, LOG_ERROR, GetLastError(), methodDesc, *logData, "Failed. fgetlen() failed.");
		}

		fclose(infile);
	}
	else
	{
		//logger->Log(se_handle, LOG_ERROR, GetLastError(), methodDesc, *logData, "Failed. fopen(\"%s\") failed.", filepath);
	}
	return sts;
}

void FileUtil::getDefaultScreenGrabPath(char** path, const char *fileName)
{
	const char* env[] = { "SCAPA_SCREENGRABS", "SCAPA_LOGGING", "ALLUSERSPROFILE", "USERPROFILE", "TEMP", "TMP", "HOMEDRIVE" };
	TCHAR lpLogPathBuffer[MAX_PATH];
	size_t len;
	char standardDirs[16] = "";
	BOOL foundValidLocation = FALSE;
	int envCount = 7;
	int i = 0;

	for (i = 0; i < envCount && !foundValidLocation; i++)
	{
		if (i == 2)
			sprintf(standardDirs, "Scapa\\Logs\0"); // We only want to add the standard dirs (Scapa/Logs) to the path if that path is NOT based on one of the user's custom envars %SCAPA_SCREENGRABS% or %SCAPA_LOGGING%

		if (foundValidLocation = i < envCount ? GetEnvironmentVariable(env[i], lpLogPathBuffer, sizeof(lpLogPathBuffer)) : GetTempPath(MAX_PATH, lpLogPathBuffer))
		{
			char lastChar = lpLogPathBuffer[strlen(lpLogPathBuffer - 1)];

			len = strlen(fileName) + strlen(standardDirs) + strlen(lpLogPathBuffer);

			*path = (char*)realloc(*path, sizeof(char) * (len + 10));

			sprintf(*path, "%s%s%s\\%s\0", lpLogPathBuffer, (lastChar == '\\' || lastChar == '/') ? "" : "\\", standardDirs, fileName);

			foundValidLocation = checkFilePath(*path) == 0;
		}
	}
}

/**
 * Verdict stuff
 * read a file into a file pointer 
 */
char* FileUtil::readFile(char* filepath, int* len) 
{
	char* buf = NULL;
	FILE* infile;
	
	if ((infile = fopen(filepath,"rb")) != NULL)
	{
		int bufsiz = 10000;

		if ((buf = (char*)malloc(sizeof(char) * bufsiz)) != NULL)
		{
			int bufptr = 0;
			int read = fgetc(infile);

			while (read != EOF) 
			{
				buf[bufptr++] = read;

				if (bufptr == bufsiz) 
				{
					bufsiz += 10000;
					buf = (char*)realloc(buf,bufsiz);
				}
				
				read = fgetc(infile);
			}

			sprintf(buf + (sizeof(char) * bufptr), "\0");
			*len = bufptr;
		}
		fclose(infile);
	}
	
	return buf;
}

/**
 * Get a pointer to the bit after the last directory separator in the path argument
 */
char* FileUtil::getShortPath(char* path)
{
	int len = strlen(path);
	int index = -1;

	for (int i=0; i<len; i++)
		if (path[i] == '\\' || path[i] == '/')
			index = i;

	return &path[index+1];
}

/**
 * Check that the given filename path exists, otherwise create it
 */
int FileUtil::checkFilePath(char *filename)
{
	char methodDesc[] = "ThinClient::checkFilePath";
	int sts = 1;

	if((_access(filename, 0)) != -1)
	{
		sts = 0; // File exists (SUCCESS)
	}
	else
	{
		char sep = '\\';
		char *lastSeparator = strrchr(filename, sep);

		if (lastSeparator == NULL)
		{
			sep = '/';
			lastSeparator = strrchr(filename, sep);
		}

		if (lastSeparator == NULL)
		{
			sts = 0; // No directory separator characters in path (file is at root of drive)
		}
		else
		{
			char desiredPath[MAX_PATH];
			char existingPath[MAX_PATH];
			int len = lastSeparator - filename;

			memset(existingPath, '\0', MAX_PATH);
			memset(desiredPath, '\0', MAX_PATH);

			strncpy(existingPath, filename, len);
			strcpy(desiredPath, existingPath);

			if((_access(existingPath, 0)) != -1)
			{
				sts = 0; // Path exists
			}
			else
			{
				BOOL broken = FALSE;
				int dirCount = 0;
				
				while((_access(existingPath, 0)) == -1 && !broken)
				{
					char tmp[MAX_PATH];
					_strset(tmp, '\0');

					if (dirCount <= 20)
					{
						if ((lastSeparator = strrchr(existingPath, sep)) != NULL)
						{
							len = lastSeparator - existingPath;

							strncpy(tmp, existingPath, len);
							strcpy(existingPath, tmp);
							dirCount++;
						}
						else
						{
							//logger->Log(se_handle, LOG_ERROR, 0, methodDesc, *logData, "Failed. Unexpectedly failed to find character '%c' in file path \"%s\"", sep, existingPath);
							broken = TRUE;
						}
					}
					else
					{
						//logger->Log(se_handle, LOG_ERROR, 0, methodDesc, *logData, "Failed. Max directory depth (20) exceeded.");
						broken = TRUE;
					}
				}

				if (!broken)
				{
					int i, len2;
					
					len++;

					for (i=0; i<dirCount && !broken; i++)
					{
						char dir[MAX_PATH];
						_strset(dir, '\0');

						if ((lastSeparator = strchr(desiredPath + len, sep)) == NULL)
						{
							strcpy(dir, desiredPath + len);
						}
						else
						{
							len2 = lastSeparator - desiredPath;
							strncpy(dir, desiredPath + len, len2-len);
						}
						
						strcat(existingPath, "\\");
						strcat(existingPath, dir);

						if(_mkdir( existingPath ) != 0)
						{
							//if(errno == EEXIST)
							//	logger->Log(se_handle, LOG_ERROR, 0, methodDesc, *logData, "Failed. _mkdir(\"%s\") failed - Directory was not created because dirname is the name of an existing file, directory, or device.");
							//else if (errno == ENOENT)
							//	logger->Log(se_handle, LOG_ERROR, 0, methodDesc, *logData, "Failed. _mkdir(\"%s\") failed - Path was not found.");
							//else
							//	logger->Log(se_handle, LOG_ERROR, 0, methodDesc, *logData, "Failed. _mkdir(\"%s\") failed.");

								
							broken = TRUE;
						}

						len = len2 + 1;
					}

					if (!broken)
						sts = 0;
				}
			}
		}
	}

	return sts;
}

BOOL FileUtil::writeToFile(char *fileName, char *content)
{
	FILE *f = NULL;

	if ((f = fopen(fileName, "wb")) != NULL)
	{
		fputs(content, f);
		fclose(f);

		return TRUE;
	}

	return FALSE;
}

/*
#ifdef SE_LOGGER_STANDALONE

BOOL FileUtil::CreateSecurityDescriptor(PSECURITY security, Logger *logger, LoggerUser logData, char *methodDesc)
{
	char *meDesc = "FileUtil::CreateSecurityDescriptor";

	SID_IDENTIFIER_AUTHORITY SIDAuthWorld = SECURITY_WORLD_SID_AUTHORITY;

	// Create a well-known SID for the Everyone group.
	if(AllocateAndInitializeSid(&SIDAuthWorld, 1, SECURITY_WORLD_RID, 0, 0, 0, 0, 0, 0, 0, &security->pEveryoneSID))
	{
		EXPLICIT_ACCESS ea[1];
		PACL pACL = NULL;
		DWORD dwRes;

		// Initialize an EXPLICIT_ACCESS structure for an ACE.
		// The ACE will allow Everyone full access
		ZeroMemory(&ea, 1 * sizeof(EXPLICIT_ACCESS));
		//ea[0].grfAccessPermissions = PROCESS_TERMINATE | SYNCHRONIZE | PROCESS_QUERY_INFORMATION;
		ea[0].grfAccessPermissions = PROCESS_ALL_ACCESS;
		ea[0].grfAccessMode = SET_ACCESS;
		ea[0].grfInheritance= NO_INHERITANCE;
		ea[0].Trustee.TrusteeForm = TRUSTEE_IS_SID;
		ea[0].Trustee.TrusteeType = TRUSTEE_IS_WELL_KNOWN_GROUP;
		ea[0].Trustee.ptstrName = (LPTSTR) &security->pEveryoneSID;

		// Create a new ACL that contains the new ACEs.
		SetEntriesInAcl(1, ea, (PACL)NULL, &pACL);
		//if ((dwRes = SetEntriesInAcl(1, ea, (PACL)NULL, &pACL)) == ERROR_SUCCESS)
		if (TRUE)
		{
			if ((security->pSD = (PSECURITY_DESCRIPTOR) LocalAlloc(LPTR, SECURITY_DESCRIPTOR_MIN_LENGTH)) != NULL) 
			{
				// Initialize a security descriptor.  
				if (InitializeSecurityDescriptor(security->pSD, SECURITY_DESCRIPTOR_REVISION))
				{
					// Add the ACL to the security descriptor.
					if (SetSecurityDescriptorDacl(security->pSD, TRUE, pACL, FALSE))
					{
						// Initialize a security attributes structure.
						security->sa.nLength = sizeof(SECURITY_ATTRIBUTES);
						security->sa.lpSecurityDescriptor = security->pSD;
						security->sa.bInheritHandle = TRUE;

						return TRUE;
					}
					else
						logger->Log(LOG_ERROR, GetLastError(), methodDesc, logData, "%s - SetSecurityDescriptionDacl() failed");	
				}
				else
					logger->Log(LOG_ERROR, GetLastError(), methodDesc, logData, "%s - InitializeSecurityDescriptor() failed");	
				
				LocalFree(security->pSD);
			}
			else
				logger->Log(LOG_ERROR, GetLastError(), methodDesc, logData, "%s - LocalAlloc() failed");	
		}
		else
			logger->Log(LOG_ERROR, GetLastError(), methodDesc, logData, "%s - SetEntriesInAcl() failed. Error Code:%d", dwRes);

		FreeSid(security->pEveryoneSID);
	}
	else
		logger->Log(LOG_ERROR, GetLastError(), methodDesc, logData, "%s - AllocateAndInitializeSid() failed");	

	return FALSE;
}

BOOL FileUtil::captureBitmap(Logger* logger, char* methodDesc, LoggerUser logData, char* fileLocation, char* fileName, BOOL defaultLocation)
{
	BOOL sts = FALSE;

	HDC screenDC;

	if ((screenDC = GetDC(NULL)) != NULL)
	{
		HDC memDC;
		if ((memDC = CreateCompatibleDC(screenDC)) != NULL)
		{
			HBITMAP hBitmap;
			SIZE size;

			size.cx = GetSystemMetrics(SM_CXSCREEN);
			size.cy = GetSystemMetrics(SM_CYSCREEN);

			if ((hBitmap = CreateCompatibleBitmap(screenDC, size.cx, size.cy)) != NULL)
			{
				HBITMAP originalBmp;

				if ((originalBmp = (HBITMAP)SelectObject(memDC, hBitmap)) != NULL)
				{
					char * userName;
					unsigned long nameLen = 257;

					BitBlt(memDC, 0, 0, size.cx, size.cy, screenDC, 0, 0, SRCCOPY);
					SelectObject(memDC, originalBmp);

					if ((userName = (char*)malloc(sizeof(char) * nameLen)) != NULL)
					{
						char *fullFileName;
						if ((fullFileName = (char*)malloc(sizeof(char) * _MAX_PATH)) != NULL)
						{
							SYSTEMTIME saveDest;

							GetLocalTime(&saveDest);
							GetUserName(userName, &nameLen);

							if (defaultLocation)
							{
								TCHAR  serverName[256];
								DWORD  bufCharCount =256;
								GetComputerName(serverName, &bufCharCount);

								sprintf(fullFileName,"%s_%s_%s_%d-%02d-%02d_%02d.%02d.%02d-%03d.bmp\0",serverName,userName,fileName,saveDest.wYear,saveDest.wMonth,saveDest.wDay,saveDest.wHour,saveDest.wMinute,saveDest.wSecond, saveDest.wMilliseconds);
								strcpy (fileLocation, fullFileName);
							}
							else
							{
								sprintf(fullFileName,"%s\\%s_%s_%d-%02d-%02d_%02d.%02d.%02d-%03d.bmp\0",fileLocation,userName,fileName,saveDest.wYear,saveDest.wMonth,saveDest.wDay,saveDest.wHour,saveDest.wMinute,saveDest.wSecond, saveDest.wMilliseconds);
							}

							if (defaultLocation || FileUtil::checkFilePath(fileLocation) == 0)
							{
								PBITMAPINFO pbitmapMem;
								
								if ((pbitmapMem = CreateBitmapInfoStruct(hBitmap)) != NULL)
								{
									if (CreateBMPFile(logger, methodDesc, logData, fullFileName, pbitmapMem, hBitmap, memDC))
									{
										sts = TRUE;
									}
									else
										logger->Log(LOG_ERROR, GetLastError(), methodDesc, logData, "CreateBMPFile(\"%s)\" failed.", fullFileName);

									free(pbitmapMem);
								}
								else
									logger->Log(LOG_ERROR, GetLastError(), methodDesc, logData, "CreateBitmapInfoStruct() failed.");
							}
							else
								logger->Log(LOG_ERROR, GetLastError(), methodDesc, logData, "FileUtil::cheeckFilePath(\"%s\") failed.", fileLocation);

							free(fullFileName);
						}
						else
							logger->Log(LOG_ERROR, GetLastError(), methodDesc, logData, "Memory Allocation failure.");

						free(userName);
					}
					else
						logger->Log(LOG_ERROR, GetLastError(), methodDesc, logData, "Memory Allocation failure.");
				}
				else
					logger->Log(LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to capture bitmap. SelectObject() failed.");

				DeleteObject(hBitmap);
			}
			else
				logger->Log(LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to create bitmap object. CreateCompatibleBitmap() failed.");

			DeleteDC(memDC);
		}
		else
			logger->Log(LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to create in-memory Device Context. CreateCompatibleDC() failed.");

		ReleaseDC(NULL, screenDC);
	}
	else
		logger->Log(LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to get screen Device Context. GetDC(NULL) failed.");

	return sts;
}

BOOL FileUtil::CreateBMPFile(Logger* logger, char* methodDesc, LoggerUser logData, LPTSTR pszFile, PBITMAPINFO pbi, HBITMAP hBMP, HDC hDC)
{
	char myMethodDesc[] = "FileUtil::CreateBMPFile";
	BOOL sts = FALSE;

	PBITMAPINFOHEADER pbih = (PBITMAPINFOHEADER)pbi; 
	
	LPBYTE lpBits = (LPBYTE)malloc(pbih->biSizeImage);

    if(GetDIBits(hDC, hBMP, 0, (WORD)pbih->biHeight, lpBits, pbi, DIB_RGB_COLORS))	// Retrieve the color table (RGBQUAD array) and the bits (array of palette indices) from the DIB. 
	{
		HANDLE hf = CreateFile(pszFile, GENERIC_READ | GENERIC_WRITE, (DWORD)0, NULL, CREATE_ALWAYS, FILE_ATTRIBUTE_NORMAL, (HANDLE)NULL);

		if (hf != INVALID_HANDLE_VALUE)
		{
			BITMAPFILEHEADER hdr;
			DWORD dwTmp;

			hdr.bfType = 0x4d42;	// 0x42 = "B" 0x4d = "M" 
			
			// Compute the size of the entire file. 
			hdr.bfSize = (DWORD) (sizeof(BITMAPFILEHEADER) + pbih->biSize + pbih->biClrUsed * sizeof(RGBQUAD) + pbih->biSizeImage); 
			hdr.bfReserved1 = 0; 
			hdr.bfReserved2 = 0; 

			// Compute the offset to the array of color indices. 
			hdr.bfOffBits = (DWORD) sizeof(BITMAPFILEHEADER) + pbih->biSize + pbih->biClrUsed * sizeof (RGBQUAD); 

		    // Copy the BITMAPFILEHEADER into the .BMP file. 
			if(WriteFile(hf, (LPVOID)&hdr, sizeof(BITMAPFILEHEADER), (LPDWORD)&dwTmp, NULL))
			{
			    if(WriteFile(hf, (LPVOID)pbih, sizeof(BITMAPINFOHEADER) + pbih->biClrUsed * sizeof(RGBQUAD), (LPDWORD)&dwTmp, NULL))
				{
					// Copy the array of color indices into the .BMP file. 
					DWORD cb;
					DWORD dwTotal = cb = pbih->biSizeImage; 
					BYTE *hp = lpBits; 
					
					if(WriteFile(hf, (LPSTR)hp, (int)cb, (LPDWORD)&dwTmp, NULL))
						sts = TRUE;
				}
			}

			if (!sts)
				logger->Log(LOG_ERROR, GetLastError(), methodDesc, logData, "%s - WriteFile(%s) failed.", myMethodDesc, pszFile);

			CloseHandle(hf);
		}
		else
			logger->Log(LOG_ERROR, GetLastError(), methodDesc, logData, "%s - CreateFile(%s) failed.", myMethodDesc, pszFile);
	}
	else
		logger->Log(LOG_ERROR, GetLastError(), methodDesc, logData, "%s - GetDIBits() failed.", myMethodDesc);

	free((HGLOBAL)lpBits);

	return sts;
}

#else
*/

BOOL FileUtil::CreateSecurityDescriptor(PSECURITY security, void *handle, Logger *logger, LoggerUser *logData, char *methodDesc)
{
	char *meDesc = "FileUtil::CreateSecurityDescriptor";

	SID_IDENTIFIER_AUTHORITY SIDAuthWorld = SECURITY_WORLD_SID_AUTHORITY;

	// Create a well-known SID for the Everyone group.
	if(AllocateAndInitializeSid(&SIDAuthWorld, 1, SECURITY_WORLD_RID, 0, 0, 0, 0, 0, 0, 0, &security->pEveryoneSID))
	{
		EXPLICIT_ACCESS ea[1];
		PACL pACL = NULL;
		DWORD dwRes;

		// Initialize an EXPLICIT_ACCESS structure for an ACE.
		// The ACE will allow Everyone full access
		ZeroMemory(&ea, 1 * sizeof(EXPLICIT_ACCESS));
		//ea[0].grfAccessPermissions = PROCESS_TERMINATE | SYNCHRONIZE | PROCESS_QUERY_INFORMATION;
		ea[0].grfAccessPermissions = PROCESS_ALL_ACCESS;
		ea[0].grfAccessMode = SET_ACCESS;
		ea[0].grfInheritance= NO_INHERITANCE;
		ea[0].Trustee.TrusteeForm = TRUSTEE_IS_SID;
		ea[0].Trustee.TrusteeType = TRUSTEE_IS_WELL_KNOWN_GROUP;
		ea[0].Trustee.ptstrName = (LPTSTR) &security->pEveryoneSID;

		// Create a new ACL that contains the new ACEs.
		SetEntriesInAcl(1, ea, (PACL)NULL, &pACL);
		//if ((dwRes = SetEntriesInAcl(1, ea, (PACL)NULL, &pACL)) == ERROR_SUCCESS)
		if (TRUE)
		{
			if ((security->pSD = (PSECURITY_DESCRIPTOR) LocalAlloc(LPTR, SECURITY_DESCRIPTOR_MIN_LENGTH)) != NULL) 
			{
				// Initialize a security descriptor.  
				if (InitializeSecurityDescriptor(security->pSD, SECURITY_DESCRIPTOR_REVISION))
				{
					// Add the ACL to the security descriptor.
					if (SetSecurityDescriptorDacl(security->pSD, TRUE, pACL, FALSE))
					{
						// Initialize a security attributes structure.
						security->sa.nLength = sizeof(SECURITY_ATTRIBUTES);
						security->sa.lpSecurityDescriptor = security->pSD;
						security->sa.bInheritHandle = TRUE;

						return TRUE;
					}
					else
						logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "%s - SetSecurityDescriptionDacl() failed");	
				}
				else
					logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "%s - InitializeSecurityDescriptor() failed");	
				
				LocalFree(security->pSD);
			}
			else
				logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "%s - LocalAlloc() failed");	
		}
		else
			logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "%s - SetEntriesInAcl() failed. Error Code:%d", dwRes);

		FreeSid(security->pEveryoneSID);
	}
	else
		logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "%s - AllocateAndInitializeSid() failed");	

	return FALSE;
}

BOOL FileUtil::captureBitmap(void* handle, Logger* logger, char* methodDesc, LoggerUser *logData, char* fileLocation, char* fileName, BOOL defaultLocation)
{
	BOOL sts = FALSE;

	HDC screenDC;

	if ((screenDC = GetDC(NULL)) != NULL)
	{
		HDC memDC;
		if ((memDC = CreateCompatibleDC(screenDC)) != NULL)
		{
			HBITMAP hBitmap;
			SIZE size;

			size.cx = GetSystemMetrics(SM_CXSCREEN);
			size.cy = GetSystemMetrics(SM_CYSCREEN);

			if ((hBitmap = CreateCompatibleBitmap(screenDC, size.cx, size.cy)) != NULL)
			{
				HBITMAP originalBmp;

				if ((originalBmp = (HBITMAP)SelectObject(memDC, hBitmap)) != NULL)
				{
					char * userName;
					unsigned long nameLen = 257;

					BitBlt(memDC, 0, 0, size.cx, size.cy, screenDC, 0, 0, SRCCOPY);
					SelectObject(memDC, originalBmp);

					if ((userName = (char*)malloc(sizeof(char) * nameLen)) != NULL)
					{
						char *fullFileName;
						if ((fullFileName = (char*)malloc(sizeof(char) * _MAX_PATH)) != NULL)
						{
							SYSTEMTIME saveDest;

							GetLocalTime(&saveDest);
							GetUserName(userName, &nameLen);

							if (defaultLocation)
							{
								char* bmpFileName = (char*)malloc(sizeof(char) * (strlen(fileName) + strlen(userName) + 48));
								
								sprintf(bmpFileName, "%s_%s_%d-%02d-%02d_%02d.%02d.%02d-%03d.bmp\0", userName, fileName, saveDest.wYear, saveDest.wMonth, saveDest.wDay, saveDest.wHour, saveDest.wMinute, saveDest.wSecond, saveDest.wMilliseconds);

								getDefaultScreenGrabPath(&fullFileName, bmpFileName);

								free(bmpFileName);

								/*
								TCHAR  serverName[256];
								DWORD  bufCharCount =256;
								GetComputerName(serverName, &bufCharCount);

								sprintf(fullFileName,"%s_%s_%s_%d-%02d-%02d_%02d.%02d.%02d-%03d.bmp\0",serverName,userName,fileName,saveDest.wYear,saveDest.wMonth,saveDest.wDay,saveDest.wHour,saveDest.wMinute,saveDest.wSecond, saveDest.wMilliseconds);
								strcpy (fileLocation, fullFileName);
								*/
							}
							else
							{
								sprintf(fullFileName,"%s\\%s_%s_%d-%02d-%02d_%02d.%02d.%02d-%03d.bmp\0",fileLocation,userName,fileName,saveDest.wYear,saveDest.wMonth,saveDest.wDay,saveDest.wHour,saveDest.wMinute,saveDest.wSecond, saveDest.wMilliseconds);
							}

							if (defaultLocation || FileUtil::checkFilePath(fileLocation) == 0)
							{
								PBITMAPINFO pbitmapMem;
								
								if ((pbitmapMem = CreateBitmapInfoStruct(hBitmap)) != NULL)
								{
									if (CreateBMPFile(handle, logger, methodDesc, logData, fullFileName, pbitmapMem, hBitmap, memDC))
									{
										sts = TRUE;
									}
									else
										logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "CreateBMPFile(\"%s)\" failed.", fullFileName);

									free(pbitmapMem);
								}
								else
									logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "CreateBitmapInfoStruct() failed.");
							}
							else
								logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "FileUtil::checkFilePath(\"%s\") failed.", fileLocation);

							free(fullFileName);
						}
						else
							logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Memory Allocation failure.");

						free(userName);
					}
					else
						logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Memory Allocation failure.");
				}
				else
					logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to capture bitmap. SelectObject() failed.");

				DeleteObject(hBitmap);
			}
			else
				logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to create bitmap object. CreateCompatibleBitmap() failed.");

			DeleteDC(memDC);
		}
		else
			logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to create in-memory Device Context. CreateCompatibleDC() failed.");

		ReleaseDC(NULL, screenDC);
	}
	else
		logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to get screen Device Context. GetDC(NULL) failed.");

	return sts;
}

BOOL FileUtil::CreateBMPFile(void* handle, Logger* logger, char* methodDesc, LoggerUser *logData, LPTSTR pszFile, PBITMAPINFO pbi, HBITMAP hBMP, HDC hDC)
{
	char myMethodDesc[] = "FileUtil::CreateBMPFile";
	BOOL sts = FALSE;

	PBITMAPINFOHEADER pbih = (PBITMAPINFOHEADER)pbi; 
	
	LPBYTE lpBits = (LPBYTE)malloc(pbih->biSizeImage);

    if(GetDIBits(hDC, hBMP, 0, (WORD)pbih->biHeight, lpBits, pbi, DIB_RGB_COLORS))	// Retrieve the color table (RGBQUAD array) and the bits (array of palette indices) from the DIB. 
	{
		HANDLE hf = CreateFile(pszFile, GENERIC_READ | GENERIC_WRITE, (DWORD)0, NULL, CREATE_ALWAYS, FILE_ATTRIBUTE_NORMAL, (HANDLE)NULL);

		if (hf != INVALID_HANDLE_VALUE)
		{
			BITMAPFILEHEADER hdr;
			DWORD dwTmp;

			hdr.bfType = 0x4d42;	// 0x42 = "B" 0x4d = "M" 
			
			// Compute the size of the entire file. 
			hdr.bfSize = (DWORD) (sizeof(BITMAPFILEHEADER) + pbih->biSize + pbih->biClrUsed * sizeof(RGBQUAD) + pbih->biSizeImage); 
			hdr.bfReserved1 = 0; 
			hdr.bfReserved2 = 0; 

			// Compute the offset to the array of color indices. 
			hdr.bfOffBits = (DWORD) sizeof(BITMAPFILEHEADER) + pbih->biSize + pbih->biClrUsed * sizeof (RGBQUAD); 

		    // Copy the BITMAPFILEHEADER into the .BMP file. 
			if(WriteFile(hf, (LPVOID)&hdr, sizeof(BITMAPFILEHEADER), (LPDWORD)&dwTmp, NULL))
			{
			    if(WriteFile(hf, (LPVOID)pbih, sizeof(BITMAPINFOHEADER) + pbih->biClrUsed * sizeof(RGBQUAD), (LPDWORD)&dwTmp, NULL))
				{
					// Copy the array of color indices into the .BMP file. 
					DWORD cb;
					DWORD dwTotal = cb = pbih->biSizeImage; 
					BYTE *hp = lpBits; 
					
					if (WriteFile(hf, (LPSTR)hp, (int)cb, (LPDWORD)&dwTmp, NULL))
					{
						sts = TRUE;

						logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Created Screen-Grab image File:[%s]", pszFile);
					}
				}
			}

			if (!sts)
				logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "%s - WriteFile(%s) failed.", myMethodDesc, pszFile);

			CloseHandle(hf);
		}
		else
			logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "%s - CreateFile(%s) failed.", myMethodDesc, pszFile);
	}
	else
		logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "%s - GetDIBits() failed.", myMethodDesc);

	free((HGLOBAL)lpBits);

	return sts;
}

//#endif

void FileUtil::FreeSecurityDescriptor(PSECURITY security)
{
	LocalFree(security->pSD);
	FreeSid(security->pEveryoneSID);
}

PBITMAPINFO FileUtil::CreateBitmapInfoStruct(HBITMAP hBmp)
{
	BITMAP bmp; 
    PBITMAPINFO pbmi = NULL; 
	
    // Retrieve the bitmap color format, width, and height. 
	if(GetObject(hBmp, sizeof(BITMAP), (LPSTR)&bmp))
	{
		WORD cClrBits = bmp.bmBitsPixel = 16;

		// Convert the color format to a count of bits. 
		cClrBits = (WORD)(bmp.bmPlanes * bmp.bmBitsPixel); 
		if (cClrBits == 1) 
			cClrBits = 1; 
		else if (cClrBits <= 4) 
			cClrBits = 4; 
		else if (cClrBits <= 8) 
			cClrBits = 8; 
		else if (cClrBits <= 16) 
			cClrBits = 16; 
		else if (cClrBits <= 24) 
			cClrBits = 24; 
		else cClrBits = 32; 

		// Allocate memory for the BITMAPINFO structure. 
		// This structure contains a BITMAPINFOHEADER structure and an array of RGBQUAD data structures.

		if (cClrBits != 24) 
			pbmi = (PBITMAPINFO)malloc(sizeof(BITMAPINFOHEADER) + sizeof(RGBQUAD) * (1<< cClrBits)); 
		else 
			pbmi = (PBITMAPINFO)malloc(sizeof(BITMAPINFOHEADER)); // There is no RGBQUAD array for the 24-bit-per-pixel format.  

		// Initialize the fields in the BITMAPINFO structure. 
		pbmi->bmiHeader.biSize = sizeof(BITMAPINFOHEADER); 
		pbmi->bmiHeader.biWidth = bmp.bmWidth; 
		pbmi->bmiHeader.biHeight = bmp.bmHeight; 
		pbmi->bmiHeader.biPlanes = bmp.bmPlanes; 
		pbmi->bmiHeader.biBitCount = bmp.bmBitsPixel; 
		if (cClrBits < 24) 
			pbmi->bmiHeader.biClrUsed = (1<<cClrBits); 

		// If the bitmap is not compressed, set the BI_RGB flag. 
		pbmi->bmiHeader.biCompression = BI_RGB; 

		// Compute the number of bytes in the array of color indices and store the result in biSizeImage. 
		pbmi->bmiHeader.biSizeImage = ((pbmi->bmiHeader.biWidth * cClrBits +31) & ~31) /8 * pbmi->bmiHeader.biHeight; 
		
		// Set biClrImportant to 0, indicating that all of the device colors are important. 
		pbmi->bmiHeader.biClrImportant = 0; 
	}

	return pbmi;
}

void FileUtil::replaceEnvironmentVars(const char *src, char **res)
{
	int srcIndex = 0;
	int resIndex = 0;
	int srcLen = strlen(src);
	int resLen = srcLen + 1;

	*res = (char*)realloc(*res, sizeof(char) * (resLen));
	memset(*res, 0, resLen);

	//printf("Source:\"%s\"\n", src);

	for (srcIndex=0; srcIndex<srcLen; srcIndex++)
	{
		BOOL handled = FALSE;

		if (src[srcIndex] == '%')
		{
			//char *closePercent = NULL;
			int tmpIndex = srcIndex + 1;
			const char* closePercent = strstr(src + (sizeof(char) * tmpIndex), "%");

			if (closePercent)
			{
				int envarSize = closePercent - (src + (sizeof(char) * tmpIndex));

				//printf("Envar Size:%d\n", envarSize);

				if (envarSize)
				{
					int lendiff;
					char *envar = (char*)malloc(sizeof(char) * (envarSize + 1));
					char *enval = NULL;

					memcpy(envar, src + (sizeof(char) * tmpIndex), envarSize);

					envar[envarSize] = 0;

					//printf("Envar:\"%s\"\n", envar);

					if (getEnvironmentVariable(envar, &enval) > 0)
					{
						// Environment variable found
						//printf("Replacement:\"%s\"\n", enval);

						lendiff = strlen(enval) - (strlen(envar) + 2);

						//printf("LenDiff:%d\n", lendiff);

						if (lendiff > 0)
						{
							resLen += lendiff;

							*res = (char*)realloc(*res, sizeof(char) * (resLen));
						}

						//printf("NewResLen:%d\n", resLen);

						sprintf(*res + (sizeof(char) * resIndex), "%s\0", enval);

						resIndex += strlen(enval);
						srcIndex += strlen(envar) + 1;
					}
					else
					{
						// Environment variable not found
						sprintf(*res + (sizeof(char) * resIndex), "%%%s%%\0", envar);

						resIndex += strlen(envar) + 2;
						srcIndex += strlen(envar) + 1;
					}

					free(enval);
					free(envar);
				}
				else
				{
					// Empty pair of percent chars ("%%")
					sprintf(*res + (sizeof(char) * resIndex), "%%%%\0");

					resIndex += 2;
					srcIndex += 1;
				}

				handled = TRUE;
			}
		}

		if (!handled)
			(*res)[resIndex++] = src[srcIndex];
	}

	(*res)[resIndex] = 0;

	//printf("Result:\"%s\"\n", *res);
}

int FileUtil::getEnvironmentVariable(const char *varName, char **value)
{
	DWORD size = MAX_PATH;
	
	*value = (char*)realloc(*value, sizeof(char) * (MAX_PATH));

	size = GetEnvironmentVariable(varName, *value, size);

	if (size > MAX_PATH)
	{
		*value = (char*)realloc(*value, sizeof(char) * (size));

		size = GetEnvironmentVariable(varName, *value, size);
	}

	return size;
}
