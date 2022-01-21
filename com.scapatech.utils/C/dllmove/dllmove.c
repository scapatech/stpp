/***********************************************************************
 * Copyright (C) Scapa Technology Limited 2000
 *
 * File: 
 * Component: sets sniffer
 * Overview: 
 * Author: A. Rankin
 * Revisions: 
 *
 ***********************************************************************/
#include <sys/stat.h>
#include <stdio.h>
#include <fcntl.h>
#include <stdlib.h>

#include <winsock.h>
#include <io.h>
#include <errno.h>


#define MOV_SUCCESS					(0X00)
#define MOV_ERROR_USAGE				(0X01)
#define MOV_ERROR_FILE_OPEN			(0X02)
#define MOV_ERROR_FILE_UNEXPECTED	(0X03)
#define MOV_ERROR_MEMORY			(0X04)
#define MOV_ERROR_REGISTRY			(0X05)
#define MOV_ERROR_EVAR				(0X06)
#define MOV_ERROR_LOCKSCAPADLL		(0X07)
#define MOV_ERROR_CANCEL			(0X08)
#define MOV_ERROR_COPY				(0X09)
#define MOV_ERROR_FILE_NOT_EXIST	(0X0A)
#define MOV_ERROR_MOVE				(0X0B)
#define MOV_ERROR_UNKNOWN			(0X0C)
#define MOV_ERROR_WRONGDIR			(0X0D)
#define MOV_ERROR_DLL_INUSE			(0X0E)
#define MOV_ERROR_DLL_READONLY		(0X0F)
#define MOV_ERROR_SHIM_READONLY		(0X10)

#define SNIFFER_DISABLED	(0)
#define SNIFFER_ENABLED		(1)

#define SCAPA_REG_LOCATION "SOFTWARE\\SCAPA EXPRESS"

#define PRINTF(x)(printf##x)
#ifdef _DEBUG
#define DEBUGF(x) PRINTF(x)
#else
#define DEBUGF(x)
#endif

#define isnorm(ch) (isalnum(ch) || (ch == '.') || (ch == '_') || (ch == '-') || (ch == ':') || (ch == '\\'))
#define isquote(ch) (ch == '\"')

//_MAX_PATH Maximum length of full path 
typedef struct  /* anon */
{
	char dllName[_MAX_PATH];
	char dllNewName[_MAX_PATH];
	char shimName[_MAX_PATH];
	char tempName[_MAX_PATH];
	char required[1];
	BOOL shim;
	BOOL pack;
	int  fh;
} MOVEINFO;

DWORD errorcode = (0X00);

int main(int argc, char **argv);
static void usage(char *s);
static void setSniffer(char *package, char *path,  DWORD dwEnable, BOOL query);

static void enable(HKEY hkWrapper, MOVEINFO *moveinfo, int noFiles, BOOL query, char *package);
static void rollforward(int step, int i, HKEY hkWrapper, MOVEINFO *moveinfo, int noFiles, BOOL query, char *package, BOOL error);

static void disable(HKEY hkWrapper, MOVEINFO *moveinfo, int noFiles);
static void rollback(int step, int i, HKEY hkWrapper, MOVEINFO *moveinfo, int noFiles, BOOL error);

int ReadQuote(FILE *f, char *s);



int APIENTRY WinMain(HINSTANCE hInstance,
                     HINSTANCE hPrevInstance,
                     LPSTR     lpCmdLine,
                     int       nCmdShow)
{
    return main(__argc, __argv);
}



int main(int argc, char **argv)
{   
	//1)package, 2)enable|disable|query, 3)path
	boolean blEnable, blQuery;

	if (argc >= (1 + 2))
    {
	    if (_stricmp(argv[2], "enable") == 0)
		{
			blEnable = TRUE;
			blQuery = FALSE;
	    }
	    else
	    if (_stricmp(argv[2], "disable") == 0)
	    {
			blEnable = FALSE;
			blQuery = FALSE;
	    }
		else
		if (_stricmp(argv[2], "query") == 0)
		{
			blEnable = TRUE;
			blQuery = TRUE;
		}
		else
		{
			usage(argv[0]);
		}

		if (argc == (1 + 3))
		{
			char *pdest;
			DEBUGF(("Usage: 1[%s] 2[%s] 3[%s]\n", argv[1], argv[2], argv[3]));
			pdest = strstr(argv[3], "\"");
			if( pdest != NULL )
			{
				int result = pdest - argv[3];
				char *str1 = malloc(strlen(argv[3]));

				strncpy(str1, argv[3], result);
				strcpy(str1+result , "\0");

				setSniffer(argv[1], str1, blEnable, blQuery);
				free(str1);
			}
			else
			{
				setSniffer(argv[1], argv[3], blEnable, blQuery);
			}
		}
		else
		{
			setSniffer(argv[1], NULL, blEnable, blQuery);
		}
	}	
	else
	{
		usage(argv[0]);
	}

	return 0;
}



static void usage(char *s)
{
	//old	DEBUGF(("Usage: %s <package name> (<package path>) ( enable | disable | query )\n", s));
	DEBUGF(("Usage: %s <package name> enable|disable|query (<package path>) \n", s));
	exit(MOV_ERROR_USAGE);
}



static void setSniffer(char *pack, char *path, DWORD dwEnable, BOOL query)
{
	char filename[_MAX_PATH];
	FILE *stream;
	FILE *pathStream;
	char id[1024] = "";

	char package[64] = "";
	char dllEnviroVar[_MAX_FNAME] = "";
	char dllRegPath[_MAX_PATH] = "";
	char dllRegEntry[_MAX_FNAME] = "";
	char dllLocation[_MAX_PATH] = "";
	char shimRegPath[_MAX_PATH] = "";
	char shimRegEntry[_MAX_FNAME] = "";
	char shimLocation[_MAX_PATH] = "";
	
	int  i;
	int  noFiles = 0;

	MOVEINFO *moveinfo = (MOVEINFO *)NULL;

    HKEY hkScapa,hkWrapper, hkPackage;
    DWORD sz, err;

	char cfgFilePath[_MAX_PATH];
    char scapaPath[_MAX_PATH], packagePath[_MAX_PATH];
    char scapaLocation[_MAX_PATH], packLocation[_MAX_PATH];

	BOOL dllEV = FALSE;
	BOOL dllReg = FALSE;
	BOOL pathFromFile = FALSE;
	
    struct _finddata_t;


	/* open registry Scapa */
	if ((err = RegOpenKeyEx(HKEY_LOCAL_MACHINE, SCAPA_REG_LOCATION, 0, KEY_READ, &hkScapa)) != ERROR_SUCCESS)
	{
		DEBUGF(("Cannot open registry key HKEY_LOCAL_MACHINE\\%s\n", SCAPA_REG_LOCATION));
		exit (MOV_ERROR_REGISTRY);
	}

	/* get scapaPath from registry */
	sz = sizeof(cfgFilePath);
	if (RegQueryValueEx(hkScapa, "RootDir", NULL, NULL, (LPBYTE) cfgFilePath, &sz) != ERROR_SUCCESS)
	{
		DEBUGF(("Cannot query registry value HKEY_LOCAL_MACHINE\\%s\\RootDir\n", SCAPA_REG_LOCATION));
		exit (MOV_ERROR_REGISTRY);
	}

	/* set path to initial scapa dir */
    if (cfgFilePath[strlen(cfgFilePath)-1] != '\\')
	    strcat(cfgFilePath, "\\");

	sprintf(filename, "%sapplications\\%s\\dllmove.cfg", cfgFilePath, pack);

	DEBUGF(( "filename = %s\n", filename ));
	(void) RegCloseKey(hkScapa);

	/* open dllmove config file */
	if ((stream = fopen(filename, "r")) == NULL)
		exit(MOV_ERROR_FILE_OPEN);

	/* Get number of files to move */
	for (;;)
	{
		if (ReadQuote(stream, id) != 1)
		{
			DEBUGF(("Number of Files = %d\n", noFiles));
			break;
		}

		if (_stricmp(id, "dllName:") == 0)
		{
			noFiles++;
		}
	}	

	if (noFiles == 0)
	{
		exit(MOV_ERROR_FILE_UNEXPECTED);
	}

	if ((moveinfo = (MOVEINFO *)malloc(sizeof(MOVEINFO) * noFiles)) == (MOVEINFO *)NULL)
	{
		DEBUGF(("Memory allocation failure, %s ", moveinfo));
		exit(MOV_ERROR_MEMORY);
	}

	for(i=0; i<noFiles; i++)
	{
		strcpy(moveinfo[i].dllName, "");
		strcpy(moveinfo[i].dllNewName, "");
		strcpy(moveinfo[i].required, "y");
		moveinfo[i].shim = FALSE;
		moveinfo[i].pack = FALSE;
		strcpy(moveinfo[i].shimName, "");
		strcpy(moveinfo[i].tempName, "");
	}

	/* reset pointer to start of file */
    fseek(stream, 0, SEEK_SET);

	/* get location information	*/
	for (;;)
	{
		if (ReadQuote(stream, id) == -1)	/* get next string */
		{
			DEBUGF(("Unexpected End of File"));
			exit(MOV_ERROR_FILE_UNEXPECTED);
		}

		if (_stricmp(id, "package:") == 0) /* package name */
		{
			if (!ReadQuote(stream, package))
				exit(MOV_ERROR_FILE_UNEXPECTED);

			DEBUGF(("package = %s\n", package));
		}
		else
		if (_stricmp(id, "dllEnviroVar:") == 0)	/* Environment Variable */
		{
			if (!ReadQuote(stream, dllEnviroVar))
				exit(MOV_ERROR_FILE_UNEXPECTED);

			DEBUGF(("dllEnviroVar = %s\n", dllEnviroVar));
			dllEV = TRUE;
	    }
		else
		if (_stricmp(id, "dllRegPath:") == 0)	/* package Registry */
		{
			if (!ReadQuote(stream, dllRegPath))
				exit(MOV_ERROR_FILE_UNEXPECTED);

			DEBUGF(("dllRegPath = %s\n", dllRegPath));
			if (!ReadQuote(stream, id))
				exit(MOV_ERROR_FILE_UNEXPECTED);

            if (_stricmp(id, "dllRegEntry:") == 0)
			{				
			    if (!ReadQuote(stream, dllRegEntry))
			        exit(MOV_ERROR_FILE_UNEXPECTED);					
            }
			else
			{
				DEBUGF(("Unexpected ID %s\n", id));
                exit(MOV_ERROR_FILE_UNEXPECTED);
			}
				
			DEBUGF(("dllRegEntry = %s\n", dllRegEntry));
			dllReg = TRUE;
	    }
		else
		if (_stricmp(id, "dllLocation:") == 0)	/* package location */
		{
			if (!ReadQuote(stream, dllLocation))
				exit(MOV_ERROR_FILE_UNEXPECTED);

			DEBUGF(("dllLocation = %s\n", dllLocation));
	    }
		else
		if (_stricmp(id, "shimRegPath:") == 0)	/* scapa registry */
		{
			if (!ReadQuote(stream, shimRegPath))
				exit(MOV_ERROR_FILE_UNEXPECTED);

			DEBUGF(("shimRegPath = %s\n", shimRegPath));
			if (!ReadQuote(stream, id)) 
				exit(MOV_ERROR_FILE_UNEXPECTED);
                
            if (_stricmp(id, "shimRegEntry:") == 0)
			{
				if (!ReadQuote(stream, shimRegEntry))
					exit(MOV_ERROR_FILE_UNEXPECTED);
				
				DEBUGF(("shimRegEntry = %s\n", shimRegEntry));
			}		
			else
			{
				DEBUGF(("Unexpected ID %s\n", id));
                exit(MOV_ERROR_FILE_UNEXPECTED);
			}
		}
		else
		if (_stricmp(id, "shimLocation:") == 0)	/* scapa location */
		{
			if (!ReadQuote(stream, shimLocation))
				exit(MOV_ERROR_FILE_UNEXPECTED);

			DEBUGF(("shimLocation = %s\n", shimLocation));
	    }
		else
		{
			DEBUGF(("End of location information\n\n"));
			break;
		}
	}

	/* open registry Scapa */
	if ((err = RegOpenKeyEx(HKEY_LOCAL_MACHINE, shimRegPath, 0, KEY_READ, &hkScapa)) != ERROR_SUCCESS)
	{
		DEBUGF(("Cannot open registry key HKEY_LOCAL_MACHINE\\%s\n", shimRegPath));
		exit (MOV_ERROR_REGISTRY);
	}

	/* get scapaPath from registry */
	sz = sizeof(scapaPath);
	if (RegQueryValueEx(hkScapa, shimRegEntry, NULL, NULL, (LPBYTE) scapaPath, &sz) != ERROR_SUCCESS)
	{
		DEBUGF(("Cannot query registry value HKEY_LOCAL_MACHINE%s\n", shimRegEntry));
		exit (MOV_ERROR_REGISTRY);
	}

	/* set path to initial scapa dir */
	strcpy(scapaLocation, scapaPath);
    if (scapaLocation[strlen(scapaLocation)-1] != '\\')
	    strcat(scapaLocation, "\\");
	strcat(scapaLocation, shimLocation);
    if (scapaLocation[strlen(scapaLocation)-1] != '\\')
	    strcat(scapaLocation, "\\");

	/* open registry Scapa\<package> */
	if ((err = RegOpenKeyEx(hkScapa, pack, 0, KEY_READ | KEY_WRITE, &hkWrapper)) != ERROR_SUCCESS)
	{
		DEBUGF(("Cannot open registry key HKLM\\%s\\%s\n", SCAPA_REG_LOCATION,pack));
		exit (MOV_ERROR_REGISTRY);
	}
	(void) RegCloseKey(hkScapa);


 	/* Set Package Path */
    if (path != NULL)
    /* Package path from passed in parameter */
    {
		DEBUGF(("Package path from passed in parameter\n"));
        strcpy(packLocation, path);
        if (packLocation[strlen(scapaLocation)-1] != '\\')
            strcat(packLocation, "\\");

		/* write path to temp file */
		if ((pathStream = fopen("tmpPackPath.tmp", "w")) == NULL)
			exit(MOV_ERROR_FILE_OPEN);

		fputs(packLocation, pathStream);
		fclose(pathStream);
    }

	if (dllEV == TRUE)
	/* Package path from environment variable */
	{
		DEBUGF(("Package path from environment variable\n"));
		sz = sizeof(packagePath);
   		if (! GetEnvironmentVariable(dllEnviroVar, packagePath, sz))
		{
			(void) RegCloseKey(hkWrapper);
			DEBUGF(("Cannot get environment variable %s\n", packagePath));
			exit (MOV_ERROR_EVAR);
		}

		/* set path to initial package directory using environment variable*/
		strcpy(packLocation, packagePath);
        if (packLocation[strlen(scapaLocation)-1] != '\\')
    		strcat(packLocation, "\\");
		strcat(packLocation, dllLocation);
        if (packLocation[strlen(scapaLocation)-1] != '\\')
    		strcat(packLocation, "\\");
	}
	else 
	if (dllReg == TRUE)
	/* Package path from registry */
	{
		DEBUGF(("Package path from registry\n"));
		/* open registry package */
		if ((err = RegOpenKeyEx(HKEY_LOCAL_MACHINE, dllRegPath, 0, KEY_READ, &hkPackage)) != ERROR_SUCCESS)
		{
			DEBUGF(("Cannot open registry key HKEY_LOCAL_MACHINE\\%s\n", shimRegEntry));
			exit (MOV_ERROR_REGISTRY);
		}

		/* get packagePath from registry */
		sz = sizeof(packagePath);
		if (RegQueryValueEx(hkPackage, dllRegEntry, NULL, NULL, (LPBYTE) packagePath, &sz) != ERROR_SUCCESS)
		{
			DEBUGF(("Cannot query registry value HKEY_LOCAL_MACHINE%sRootDir\n", dllRegEntry));
			exit (MOV_ERROR_REGISTRY);
		}

		/* set path to initial package directory using registry*/
		strcpy(packLocation, packagePath);
        if (packLocation[strlen(packLocation)-1] != '\\')
		    strcat(packLocation, "\\");
		strcat(packLocation, dllLocation);
		if (packLocation[strlen(packLocation)-1] != '\\')
            strcat(packLocation, "\\");
	}
	else
	if (_stricmp(packLocation, "") == 0) //if not already set by path
	{
		DEBUGF(("Package path from file"));
		/* set path to initial package directory using path as entered in file */
		strcpy(packLocation, dllLocation);
        if (packLocation[strlen(packLocation)-1] != '\\')
		    strcat(packLocation, "\\");
	}

	DEBUGF(("Package location = %s\n", packLocation));
	DEBUGF(("Scapa Location = %s\n\n", scapaLocation));



	i = -1;
	for (;;)
	{
		/* DO NOT read first time round as already read */
		if (i != -1)
		{
			if (ReadQuote(stream, id) == -1)
			{
				DEBUGF(("End of File\n\n"));
				break;
			}
		}

		if (_stricmp(id, "dllName:") == 0)
		{
			i++;
			if (!ReadQuote(stream, id))
				exit(MOV_ERROR_FILE_UNEXPECTED);

			strcpy (moveinfo[i].dllName, packLocation);
			strcat (moveinfo[i].dllName, id);

			DEBUGF(("dllName = %s\n", moveinfo[i].dllName));			
		}
		else
		if (_stricmp(id, "dllNewName:") == 0)
		{
			if (!ReadQuote(stream, id))
				exit(MOV_ERROR_FILE_UNEXPECTED);

			strcpy (moveinfo[i].dllNewName, packLocation);
			strcat (moveinfo[i].dllNewName, id);

			DEBUGF(("dllNewName = %s\n", moveinfo[i].dllNewName));
		}
		else
		if (_stricmp(id, "dllLocation:") == 0)
		{
			if (!ReadQuote(stream, dllLocation))
				exit(MOV_ERROR_FILE_UNEXPECTED);

            if (path != NULL)
            {
				strcpy(packLocation, path);
                if (packLocation[strlen(scapaLocation)-1] != '\\')
                    strcat(packLocation, "\\");
				strcat(packLocation, dllLocation);
				if (packLocation[strlen(scapaLocation)-1] != '\\')
                    strcat(packLocation, "\\");
            }
            else
			if (dllEV || dllReg)
			{
				strcpy(packLocation, packagePath);
				if (packLocation[strlen(scapaLocation)-1] != '\\')
                    strcat(packLocation, "\\");
				strcat(packLocation, dllLocation);
				if (packLocation[strlen(scapaLocation)-1] != '\\')
                    strcat(packLocation, "\\");
			}
			else
			{
				strcpy(packLocation, dllLocation);
				if (packLocation[strlen(scapaLocation)-1] != '\\')
                    strcat(packLocation, "\\");
			}

			DEBUGF(("packLocation = %s\n", packLocation));
	    }
		else
		if (_stricmp(id, "shimLocation:") == 0)
		{
			if (!ReadQuote(stream, shimLocation))
				exit(MOV_ERROR_FILE_UNEXPECTED);

			strcpy(scapaLocation, scapaPath);
			if (scapaLocation[strlen(scapaLocation)-1] != '\\')
                strcat(scapaLocation, "\\");
			strcat(scapaLocation, shimLocation);
			if (scapaLocation[strlen(scapaLocation)-1] != '\\')
                strcat(scapaLocation, "\\");

			DEBUGF(("shimLocation = %s\n", scapaLocation));
	    }
		else
		if (_stricmp(id, "shimName:") == 0)
		{
			if (!ReadQuote(stream, id))
				exit(MOV_ERROR_FILE_UNEXPECTED);

			strcpy (moveinfo[i].shimName, scapaLocation);
			strcat (moveinfo[i].shimName, id);

			DEBUGF(("shimName = %s\n", moveinfo[i].shimName));
		}
		else
		if (_stricmp(id, "tempName:") == 0)
		{
			if (!ReadQuote(stream, id))
				exit(MOV_ERROR_FILE_UNEXPECTED);

			strcpy (moveinfo[i].tempName, packLocation);
			strcat (moveinfo[i].tempName, id);

			DEBUGF(("tempName = %s\n", moveinfo[i].tempName));
		}
		else
		if (_stricmp(id, "required:") == 0)
		{
			if (!ReadQuote(stream, moveinfo[i].required))
				exit(MOV_ERROR_FILE_UNEXPECTED);

			DEBUGF(("required = %s\n", moveinfo[i].required));
		}
		else
		{
			DEBUGF(("Unexpected ID %s\n", id));
			exit(MOV_ERROR_FILE_UNEXPECTED);
		}
	}
	fclose(stream);


    if (dwEnable)
    {
		/* enable or query */
		enable(hkWrapper, moveinfo, noFiles, query, package);
	}
	else
	{
		disable(hkWrapper, moveinfo, noFiles);
	}

	free(moveinfo);
}
	
//######################################################################################

static void enable(HKEY hkWrapper, MOVEINFO *moveinfo, int noFiles, BOOL query, char *package)
{
	int	fhShim, i, j;

	/* enable - check if non required files exist */
	for (i=0; i<noFiles; i++)
	{
		if (_strnicmp(moveinfo[i].required, "n", 1)== 0)
		{
			if (((moveinfo[i].fh = _open(moveinfo[i].dllName, _O_RDONLY)) != -1 ) ||
				((fhShim = _open(moveinfo[i].dllNewName, _O_RDONLY)) != -1 ))
			{	
				/* file exists */
				strcpy( moveinfo[i].required, "y" );
			}
			else
			{
				/* file does not exists */
				strcpy( moveinfo[i].required, "x" );
			}
			_close(fhShim);
			_close(moveinfo[i].fh);
		}	
	}


	/* enable - check pack is not shim */
	for (i=0; i<noFiles; i++)
	{
		/* enable - check not move only */
		if (_strnicmp(moveinfo[i].required, "m", 1) != 0)
		{
			moveinfo[i].fh = _open(moveinfo[i].dllName, _O_RDONLY);
			if (moveinfo[i].fh != -1)
			{
				moveinfo[i].pack = TRUE;
				/* package dll open */
				if ((fhShim = _open( moveinfo[i].shimName, _O_RDONLY)) != -1 )
				{
					/* scapa dll open  */
					if (_filelength(fhShim) != _filelength(moveinfo[i].fh))
					{
						/* current dll is package dll*/
						DEBUGF(("Enable, dll is package dll\n"));
						_close(fhShim);
						if ((fhShim = _open(moveinfo[i].tempName, _O_RDONLY)) == -1 )
						{	
							/* temp does not exist (if exists step2) */
							DEBUGF(("Enable, shim does not exist \n"));
							_close(fhShim);
							for (j=0; j<noFiles; j++)
								_close(moveinfo[j].fh);
							rollforward(1, i, hkWrapper, moveinfo, noFiles, query, package, FALSE); 
 						}
						else
						{
							/* temp exists */
							moveinfo[i].shim = TRUE;
						}
					}
				}
				else
				{
					DEBUGF(("Enable Error, Unable to open scapa shim %s\n", moveinfo[i].shimName));
					_close(fhShim);
					for (j=0; j<noFiles; j++)
						_close(moveinfo[j].fh);

					(void) RegCloseKey(hkWrapper);
					exit (MOV_ERROR_LOCKSCAPADLL);
				}
			}
			else
			{
				/* enable - failed to open package dll */
				if(errno != ENOENT)
				{
					/* enable - package dll does exist */
					moveinfo[i].pack = TRUE;
				}
				
			}
			_close(fhShim);
			_close(moveinfo[i].fh);
		}
	}


	for (i=0; i<noFiles; i++)
	{
		if (moveinfo[i].shim == TRUE)
		{
			/* enable - dll is package dll and temp does exist */
			DEBUGF(("Enable - dll is package dll and shim exists\n"));
			rollforward(2, i, hkWrapper, moveinfo, noFiles, query, package, FALSE); 
		}

		if (_strnicmp(moveinfo[i].required, "m", 1)==0)
		{
			if ((moveinfo[i].fh = _open(moveinfo[i].dllName, _O_RDONLY)) != -1 )
			{	
				/* enable - dll is package dll */
				DEBUGF(("Enable - MoveOnly file does exist\n"));
				_close(moveinfo[i].fh);
				rollforward(2, i, hkWrapper, moveinfo, noFiles, query, package, FALSE); 
			}
			_close(moveinfo[i].fh);
		}
	}


	/* enable - check shim exists */
	for (i=0; i<noFiles; i++)
	{
		if ((moveinfo[i].fh = _open(moveinfo[i].tempName, _O_RDONLY)) != -1)
		{
			DEBUGF(("Enable, %s exists\n", moveinfo[i].tempName));
			_close(moveinfo[i].fh);
			rollforward(3, i, hkWrapper, moveinfo, noFiles, query, package, FALSE); 
		}
		_close(moveinfo[i].fh);
	}


	j=0;
	for (i=0; i<noFiles; i++)
	{
		if (moveinfo[i].pack == FALSE && moveinfo[i].shim == FALSE)
		{
			j++;
		}

		if(j == noFiles)
		{
			DEBUGF(("\nWARNING - Incorrect dll location\n"));
			exit(MOV_ERROR_WRONGDIR);
		}
	}

	
	rollforward(4, i, hkWrapper, moveinfo, noFiles, query, package, FALSE); 

}/* END ENABLE */

//==========================================================================================

static void rollforward(int step, int i, HKEY hkWrapper, MOVEINFO *moveinfo, int noFiles, BOOL query, char *package, BOOL error)
{
    DWORD sz, err, snifferValue;
    long hFile;
    struct _finddata_t dll_file;
	int j;


	DEBUGF(("enable rollforward, step = %d, i = %d\n\n", step, i));
	if (error)
	{
		i++;
		if (i>=noFiles)
		{
			i = 0;
			step ++;
		}
		DEBUGF(("enable rollforward (disable failed), step = %d, i = %d\n\n", step, i));

	}

	if (query)
	{
		if (step != 4 && i != noFiles)
		{
			step = 5;	//set to disabled state
		}
	}

	switch(step)
	{
		case 1:/* rollforward - copy shim to release location */
			for (; i<noFiles; i++)
			{
				if ((_strnicmp(moveinfo[i].required, "y", 1)==0) ||
					(_strnicmp(moveinfo[i].required, "n", 1)==0)) //not move only or non required
				{
					/* check shim for read only */
					if ((hFile = _findfirst( moveinfo[i].shimName, &dll_file )) != -1L)
					{
						if (dll_file.attrib & _A_RDONLY)
						{
							if (_chmod( moveinfo[i].shimName, _S_IWRITE ) == -1)
							{
								/* At least one of Scapa's dll is 'Read Only */
								for (j=0; j<noFiles; j++)
									_close(moveinfo[j].fh);

								DEBUGF(("\nWARNING - Scapa dll's read only\n"));

								errorcode = MOV_ERROR_SHIM_READONLY;
								rollback(1, i, hkWrapper, moveinfo, noFiles, TRUE);
							}
   						}
						else
						{
							/* enable - lock failed and not read only */
						}
					}
					_findclose( hFile );

					DEBUGF(("Copy %s to %s\n", moveinfo[i].shimName, moveinfo[i].tempName));

					if (CopyFile(moveinfo[i].shimName, moveinfo[i].tempName, FALSE) == 0)
					{
						if (_strnicmp(moveinfo[i].required, "y", 1)==0) 
						{
							/* copy failed */
							DEBUGF(("Enable error, Cannot Copy %s to %s (shim)\n", moveinfo[i].shimName, moveinfo[i].tempName));
							
							if(error)
							{
								(void) RegCloseKey(hkWrapper);
								exit(MOV_ERROR_COPY);
							}
							else
							{
								errorcode = MOV_ERROR_COPY;
								rollback(1, i, hkWrapper, moveinfo, noFiles, TRUE); 
							}

						}else
						{
							// must be non required file therefore don't attempt to move
							strcpy(moveinfo[i].required, "x");
						}
					}
				}
			}
			i = 0;

		case 2:/* rollforward - rename package dll to new name */
			for (; i<noFiles; i++)
			{
				if (_strnicmp(moveinfo[i].required, "x", 1)!=0)
				{
					/* enable - lock packages dll's */
					DEBUGF(("Locking %s\n", moveinfo[i].dllName));

					/* enable - open write access to lock files */
					while ((moveinfo[i].fh = _open(moveinfo[i].dllName, _O_WRONLY)) == -1) 
					{
						/* enable - lock failed */
						if (errno == ENOENT)
						{
							/* enable - file does not exist */
							if (_strnicmp(moveinfo[i].required, "y", 1)!=0)
							{
								/* file is not required or move only */
   								strcpy( moveinfo[i].required, "x" );
								break;
							}
												
							DEBUGF(("Enable - %s not found\n", moveinfo[i].dllName));
							for (j=0; j<noFiles; j++)
								_close(moveinfo[j].fh);

							if(error)
							{
								(void) RegCloseKey(hkWrapper);
								exit (MOV_ERROR_FILE_NOT_EXIST);
							}
							else
							{
								errorcode = MOV_ERROR_FILE_NOT_EXIST;
								rollback(2, i, hkWrapper, moveinfo, noFiles, TRUE); 
							}
						}

						if ((hFile = _findfirst( moveinfo[i].dllName, &dll_file )) != -1L)
						{
							/* enable - file is in use or read only */
							if (dll_file.attrib & _A_RDONLY)
							{
								/* enable - file is read only */
								DEBUGF(("\nWARNING - Package dll's read only\n"));
								errorcode = MOV_ERROR_DLL_READONLY;
							}
							else
							{
								/* enable - file is in use */
								DEBUGF(("\nWARNING - Package dll's in use\n"));
								errorcode = MOV_ERROR_DLL_INUSE;
							}

							for (j=0; j<noFiles; j++)
								_close(moveinfo[j].fh);

							rollback(2, i, hkWrapper, moveinfo, noFiles, TRUE); 
						}
					}/* enable - locks successful */

					DEBUGF(("Move %s to %s (package)\n", moveinfo[i].dllName, moveinfo[i].dllNewName));
					/* rename package dll to new name */

					_close(moveinfo[i].fh);
					if (MoveFile(moveinfo[i].dllName, moveinfo[i].dllNewName) == 0)
					{ 
						if ((_strnicmp(moveinfo[i].required, "y", 1)==0))
						{
							DEBUGF(("Enable error, Cannot move %s to %s (package)\n", moveinfo[i].dllName, moveinfo[i].dllNewName));

							if(error)
							{
								(void) RegCloseKey(hkWrapper);
								exit (MOV_ERROR_MOVE);
							}
							else
							{
								errorcode = MOV_ERROR_MOVE;
								rollback(2, i, hkWrapper, moveinfo, noFiles, TRUE); 
							}
						}
					}
				}
			}
			i = 0;

		case 3:/* rollforward - Move shim */ 
			for (; i<noFiles; i++)
			{
				if ((_strnicmp(moveinfo[i].required, "x", 1)!=0) && (_strnicmp(moveinfo[i].required, "m", 1)!=0))
				{
					DEBUGF(("Move %s to %s (shim)\n", moveinfo[i].tempName, moveinfo[i].dllName));

					if (MoveFile(moveinfo[i].tempName, moveinfo[i].dllName) == 0)
					{ 
						if ((_strnicmp(moveinfo[i].required, "y", 1)==0))
						{
							DEBUGF(("Enable error, Cannot move %s to %s (shim)\n", moveinfo[i].tempName, moveinfo[i].dllName));

							if(error)
							{
								(void) RegCloseKey(hkWrapper);
								exit (MOV_ERROR_MOVE);
							}
							else
							{
								errorcode = MOV_ERROR_MOVE;
								rollback(3, i, hkWrapper, moveinfo, noFiles, TRUE); 
							}
						}
					}
				}
			}

		case 4:/* rollforward - Set registry */
			snifferValue = SNIFFER_ENABLED;
			sz = sizeof(snifferValue);

			if ((err = RegSetValueEx(hkWrapper, "SnifferEnabled", 0, REG_DWORD, (CONST BYTE *) &snifferValue, sz)) != ERROR_SUCCESS)
			{
				DEBUGF(("Enable Finished - Cannot set registry value SnifferEnabled to %d (enabled)\n", snifferValue));				
				exit (MOV_ERROR_REGISTRY);
			}

			(void) RegCloseKey(hkWrapper);

			if (query)
			{
				DEBUGF(("\n** ENABLED **\n"));
			}
			else
			{
				DEBUGF(("\nENABLE SUCCESS\n"));
			}

			break;

		case 5:
			snifferValue = SNIFFER_DISABLED;
			sz = sizeof(snifferValue);

			if ((err = RegSetValueEx(hkWrapper, "SnifferEnabled", 0, REG_DWORD, (CONST BYTE *) &snifferValue, sz)) != ERROR_SUCCESS)
			{
				DEBUGF(("Rollforward Finished - Cannot set registry value SnifferEnabled to %d (enabled)\n", snifferValue));				
				exit (MOV_ERROR_REGISTRY);
			}

			(void) RegCloseKey(hkWrapper);

			DEBUGF(("\n** DISABLED **\n"));

			break;


		default:
			(void) RegCloseKey(hkWrapper);
			exit (MOV_ERROR_UNKNOWN);
	}

	if (error)
	{
		DEBUGF(("errorcode: %d", errorcode));
		exit(errorcode);
	}
	else
	{
		exit(MOV_SUCCESS);
	}
}

//###########################################################################################

static void disable(HKEY hkWrapper, MOVEINFO *moveinfo, int noFiles)
{
	int	fhShim, i;
		//mb_response,

	/* quicky check for not required and 'move only' */
	for (i=0; i<noFiles; i++)
	{
		if (_strnicmp(moveinfo[i].required, "n", 1)==0)
		{
			if (((moveinfo[i].fh = _open(moveinfo[i].dllName, _O_RDONLY)) != -1 ) || ((fhShim = _open(moveinfo[i].dllNewName, _O_RDONLY)) != -1 ))
			{	
				/* file exists so treated as required */
				strcpy( moveinfo[i].required, "y" );
			}
			else
			{
				/* file does not exists so treated */
				strcpy( moveinfo[i].required, "x" );
			}
		}
		if (_strnicmp(moveinfo[i].required, "m", 1)==0)
		{
			/* if move only file does not exist */
			if (((moveinfo[i].fh = _open(moveinfo[i].dllName, _O_RDONLY)) == -1 ) && ((fhShim = _open(moveinfo[i].dllNewName, _O_RDONLY)) == -1 ))
			{	
				strcpy( moveinfo[i].required, "x" );
			}
		}
		_close(fhShim);
		_close(moveinfo[i].fh);
	}


	/* disable - check package files = scapa shim */
	for (i=noFiles-1; i>-1; i--)
	{
		if (_strnicmp(moveinfo[i].required, "x", 1)!=0)
		{
			if ((moveinfo[i].fh = _open(moveinfo[i].dllName, _O_WRONLY)) == -1)
			{
				if (errno != ENOENT)
				{
					/* exists */
					while (moveinfo[i].fh == -1)
					{
						/* disable - lock failed */
						for (i=0; i<noFiles; i++)
							_close(moveinfo[i].fh);

						DEBUGF(("\nWARNING - Dll's in use\n"));
						(void) RegCloseKey(hkWrapper);
						exit (MOV_ERROR_DLL_READONLY);
					}
				}
			}
			
			if ((moveinfo[i].fh != -1) && ((_strnicmp(moveinfo[i].required, "m", 1)!=0) && (_strnicmp(moveinfo[i].required, "x", 1)!=0)))
			{
				/* lock successful */
				if ((fhShim = _open(moveinfo[i].shimName, _O_RDONLY)) != -1 )
				{	
					if (_filelength(fhShim)==_filelength(moveinfo[i].fh))
					{
						DEBUGF(("Disable, %s = scapa shim\n", moveinfo[i].shimName));
						
						_close(fhShim);
						_close(moveinfo[i].fh);
						rollback(3, i, hkWrapper, moveinfo, noFiles, FALSE); 
					}
				}
				else
				{
					DEBUGF(("Disable Error, Unable to open scapa shim %s\n", moveinfo[i].shimName));
					_close(fhShim);
					for (i=0; i<noFiles; i++)
						_close(moveinfo[i].fh);
					(void) RegCloseKey(hkWrapper);
					exit (MOV_ERROR_LOCKSCAPADLL);
				}
			}
			_close(fhShim);
			_close(moveinfo[i].fh);
		}
	}


	/* disable - check renamed package dll exists */
	for (i=noFiles-1; i>-1; i--)
	{
		if ((moveinfo[i].fh = _open(moveinfo[i].dllNewName, _O_RDONLY)) != -1)
		{
			DEBUGF(("Disable, %s is package dll\n", moveinfo[i].dllNewName));
			
			_close(moveinfo[i].fh);
			rollback(2, i, hkWrapper, moveinfo, noFiles, FALSE); 
		}
		_close(moveinfo[i].fh);
	}

	
	/* disable - check shims exists */
	for (i=noFiles-1; i>-1; i--)
	{
		if ((moveinfo[i].fh = _open(moveinfo[i].tempName, _O_RDONLY)) != -1)
		{
			DEBUGF(("Disable, remove %s\n", moveinfo[i].tempName));
			
			_close(moveinfo[i].fh);
			rollback(1, i, hkWrapper, moveinfo, noFiles, FALSE); 
		}
		_close(moveinfo[i].fh);
	}

	/* disable - registry not set */
	rollback(0, i, hkWrapper, moveinfo, noFiles, FALSE); 
}/* END DISABLE  */

//===========================================================================================

static void rollback(int step, int i, HKEY hkWrapper, MOVEINFO *moveinfo, int noFiles, BOOL error)
{
	DWORD sz, err, snifferValue;

	DEBUGF(("disable rollback, step = %d, i = %d\n\n", step, i));
	if (error)
	{
		i--;
		if (i<0 && step>0)
		{
			i = noFiles-1;
			step --;
		}
		DEBUGF(("disable rollback(enable failed), step = %d, i = %d\n\n", step, i));

	}

	switch(step)
	{
		case 3://1/* rollback - Move shim dll */
			for (; i>-1; i--)
			{
				if ((_strnicmp(moveinfo[i].required, "x", 1)!=0) && (_strnicmp(moveinfo[i].required, "m", 1)!=0))
				{
					DEBUGF(("Move %s to %s (shim)\n", moveinfo[i].dllName, moveinfo[i].tempName));

					if (MoveFile(moveinfo[i].dllName, moveinfo[i].tempName) == 0)
					{ 
						/* if required = problem */
						if ((_strnicmp(moveinfo[i].required, "y", 1)==0))
						{
							DEBUGF(("Disable error, Cannot move %s to %s (shim)\n", moveinfo[i].dllName, moveinfo[i].tempName));

							if (error)
							{
								(void) RegCloseKey(hkWrapper);
								exit(MOV_ERROR_MOVE);
							}
							else
							{
								errorcode = MOV_ERROR_MOVE;
								rollforward(3, i, hkWrapper, moveinfo, noFiles, FALSE, "", TRUE);
							}
							
						}
					}
				}
			}
			i = noFiles-1;

		case 2:/* rollback - Move package dll */
			for (; i>-1; i--)
			{
				if (_strnicmp(moveinfo[i].required, "x", 1)!=0)
				{
					DEBUGF(("Move %s to %s (package)\n", moveinfo[i].dllNewName, moveinfo[i].dllName));

					if (MoveFile(moveinfo[i].dllNewName, moveinfo[i].dllName) == 0)
					{ 
						DEBUGF(("Disable error, Cannot move %s to %s (package)\n", moveinfo[i].dllNewName, moveinfo[i].dllName));

						if (error)
						{
							(void) RegCloseKey(hkWrapper);
							exit(MOV_ERROR_MOVE);
						}
						else
						{
							errorcode = MOV_ERROR_MOVE;
							rollforward(2, i, hkWrapper, moveinfo, noFiles, FALSE, "", TRUE);
						}
					}
				}
			}
			i = noFiles-1;

		case 1://3:/* rollback - Remove shim dll */
			for (; i>-1; i--)
			{
				if ((_strnicmp(moveinfo[i].required, "x", 1)!=0) && (_strnicmp(moveinfo[i].required, "m", 1)!=0))
				{
					DEBUGF(("Remove %s (shim)\n", moveinfo[i].tempName));

					if (DeleteFile(moveinfo[i].tempName) == 0)
					{
						DEBUGF(("Disable error, Cannot remove %s (shim)\n", moveinfo[i].tempName));
					}
				}
			}		

		case 0:/* rollback - set registry */
			snifferValue = SNIFFER_DISABLED;
			sz = sizeof(snifferValue);

			if ((err = RegSetValueEx(hkWrapper, "SnifferEnabled", 0, REG_DWORD, (CONST BYTE *) &snifferValue, sz)) != ERROR_SUCCESS)
			{
				DEBUGF(("Rollback Finished - Cannot set registry value SnifferEnabled to %d (disabled)\n", snifferValue));
				exit (MOV_ERROR_REGISTRY);
			}

			(void) RegCloseKey(hkWrapper);

			DEBUGF(("\nDISABLE SUCCESS \n"));

			break;

		default:
			(void) RegCloseKey(hkWrapper);
			remove( "tmpPackPath.tmp" ) ;
			exit (MOV_ERROR_UNKNOWN);
	}

	if (error)
	{
		DEBUGF(("errorcode: %d", errorcode));
		exit(errorcode);
	}
	else
	{
		exit(MOV_SUCCESS);
	}
}



int ReadQuote(FILE *f, char *s)
{
	int copying, quoted;

	copying = 0;
	quoted  = 0;

	for (;;)
	{
		int ch = getc(f);

		if (ch == EOF)
		{
			return -1;
		}

		if (copying)
		{
			if (quoted)
			{
				if (isquote(ch))
				{
					break;
				}
				else
				{
					*s++ = (char) ch;
				}
			}
			else
			{
				if (isnorm(ch))
				{
					*s++ = (char) ch;
				}
				else
				{
					ungetc(ch, f);
					break;
				}
			}
		}
		else
		{
			if (isspace(ch))
			{
				/**/
			}
			else
			if (isquote(ch) || ch == '\"')
			{
				copying = 1;
				quoted  = 1;
			}
			else
			if (isnorm(ch))
			{
				copying = 1;
				quoted  = 0;
				*s++ = ch;
			}
			else
			{
				copying = 1;
				*s++ = ch;
				break;
			}
		}
	}

	*s++ = (char) 0;
	return copying;
}
