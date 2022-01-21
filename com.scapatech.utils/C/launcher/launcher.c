#include <stdio.h>
#include <windows.h>

int main(int argc, char *argv[]);

int APIENTRY WinMain(HINSTANCE hInstance,
                     HINSTANCE hPrevInstance,
                     LPSTR     lpCmdLine,
                     int       nCmdShow)
{
    return main(__argc, __argv);
}

#define VERBOSE
#define MAXSZ 16384

#define PROGRAM "Scapa"

#define JRE_1_4	 "jre\\1.4\\bin\\java.exe"
#define JREW_1_4 "jre\\1.4\\bin\\javaw.exe"
#define JRE_1_3	 "jre\\1.3\\bin\\java.exe"
#define JREW_1_3 "jre\\1.3\\bin\\javaw.exe"
#define JRE_1_2	 "jre\\1.2\\bin\\java.exe"
#define JREW_1_2 "jre\\1.2\\bin\\javaw.exe"
#define JRE_1_1  "jre\\1.1\\bin\\jre.exe"
#define JREW_1_1 "jre\\1.1\\bin\\jrew.exe"

#define VER "1.4"

char szRootDir[MAXSZ];
char szTimeZone[MAXSZ];
char szListJar[MAXSZ];
char szCommand[MAXSZ];

static void findRootDir(void);
static void findTimeZone(void);
static void findListJar(char *szPath);
static int runProcess(char *buff);

int main(int argc, char *argv[])
{
  char *jre = NULL;
  char ext[1024];
  char ver[32];
  int win = FALSE;
  char *dir = NULL;
  int pos = 1;
  int i;
  int java = 0;

  /*----------------------
   * Extract ext and ver
   *---------------------*/

  strcpy(ext, "applications");
  strcpy(ver, VER);

  if (argc > 1)
  {
      for (i = 1; i < argc; i++)
      {
          if (strncmp(argv[i], "--", 2) == 0)
          {
              if (strcmp(argv[i], "--console") == 0)
              {
				  win = FALSE;
              }
              else
              if (strcmp(argv[i], "--windows") == 0)
              {
				  win = TRUE;
              }
              else
              if (strcmp(argv[i], "--path") == 0)
              {
                if (argc > (i + 1))
                {
                    strcpy(ext, argv[i + 1]);
                    pos = i + 2;
                    break;
                }
                else
                {
                    fprintf(stderr, "Usage: %s [--windows][--console][--path path][--java vesion] jre_args\n", argv[0]);
                    MessageBox(NULL, "Usage Error (missing class)", PROGRAM, MB_ICONEXCLAMATION | MB_OK);
                    exit(1);
                }
              }
              else
              if (strcmp(argv[i], "--java") == 0)
              {
                if (argc > (i + 1))
                {
                    strcpy(ver, argv[i + 1]);
                    pos = i + 2;
                    break;
                }
                else
                {
                    fprintf(stderr, "Usage: %s [--windows][--console][--path path][--java vesion] jre_args\n", argv[0]);
                    MessageBox(NULL, "Usage Error (missing class)", PROGRAM, MB_ICONEXCLAMATION | MB_OK);
                    exit(1);
                }
              }
              else
              {
                fprintf(stderr, "Usage: %s [-- windows][--console][--path path][--java version] jre_args\n", argv[0]);
                MessageBox(NULL, "Usage Error (unknown switch)", PROGRAM, MB_ICONEXCLAMATION | MB_OK);
                exit(1);
              }
          }
          else
          {
              pos = i;
              break;
          }
      }
  }

  if (strncmp(ver, "1.1", 3) == 0)
  {
      java = 1;

      if (win)
      {
          jre = JREW_1_1;
      }
      else
      {
          jre = JRE_1_1;
      }
  }
  else
  if (strncmp(ver, "1.2", 3) == 0)
  {
      java = 2;

      if (win)
      {
          jre = JREW_1_2;
      }
      else
      {
          jre = JRE_1_2;
      }
  }
  else
  if (strncmp(ver, "1.3", 3) == 0)
  {
      java = 2;

      if (win)
      {
          jre = JREW_1_3;
      }
      else
      {
          jre = JRE_1_3;
      }
  }
  else
  if (strncmp(ver, "1.4", 3) == 0)
  {
      java = 2;

      if (win)
      {
          jre = JREW_1_4;
      }
      else
      {
          jre = JRE_1_4;
      }
  }
  else
  {
    fprintf(stderr, "Unknown java version %s\n", ver);
    MessageBox(NULL, "Error (unkown java version)", PROGRAM, MB_ICONEXCLAMATION | MB_OK);
    exit(1);
  }

  /*---------------------
   * Find the time zone
   *---------------------*/
#ifdef VERBOSE
  fprintf(stderr, "Finding time zone ...\n");
#endif

  memset(szTimeZone, 0, MAXSZ);

  findTimeZone();

  /*---------------------
   * Find the root dir
   *---------------------*/
#ifdef VERBOSE
  fprintf(stderr, "Finding root dir ...\n");
#endif

  memset(szRootDir, 0, MAXSZ);

  findRootDir();

  /*---------------------
   * set the directory
   *---------------------*/

  if (! SetCurrentDirectory(szRootDir))
  {
    MessageBox(NULL, "Cannot set current directory!", PROGRAM, MB_ICONEXCLAMATION | MB_OK | MB_OK);
  }

  /*---------------------
   * Find the list of
   * jar files to load
   *---------------------*/

#ifdef VERBOSE
  fprintf(stderr, "Finding standard jar list ...\n");
#endif

  memset(szListJar, 0, MAXSZ);
  
  findListJar("lib");

#ifdef VERBOSE
  fprintf(stderr, "Finding extensions jar list from %s ...\n", ext);
#endif
  
   dir = strtok(ext, ";");

   while (dir != (char *)NULL)
   {
      findListJar(dir);
      dir = strtok(NULL, ";");
   }

  /*---------------------
   * invoke the usual jre
   *---------------------*/

#ifdef VERBOSE
  fprintf(stderr, "Launching java runtime ...\n");
#endif

  if (java == 1)
  {
    sprintf(szCommand, "%s \"-Dscapa.root=%s\" -Dscapa.timezone=%s -cp %s",
                      jre,
                      szRootDir,
                      szTimeZone,
                      szListJar);
  }
  else 
  {
    sprintf(szCommand, "%s \"-Dscapa.root=%s\" -Dscapa.timezone=%s -classpath %s",
                      jre,
                      szRootDir,
                      szTimeZone,
                      szListJar);
  }

  for (i = pos; i < argc; i++)
  {
      strcat(szCommand, " \"");
      strcat(szCommand, argv[i]);
	  strcat(szCommand, "\"");
  }

  printf("Command %s\n", szCommand);

  if (runProcess(szCommand) != 0)
  {
    MessageBox(NULL, "Java runtime failure", PROGRAM, MB_ICONEXCLAMATION | MB_OK);
    exit(1);
  }

  return 0;
}

static void findRootDir(void)
{
  HKEY hkScapa;
  DWORD sz;

  if (RegOpenKeyEx(HKEY_LOCAL_MACHINE, "SOFTWARE\\Scapa", 0, KEY_READ, &hkScapa) != ERROR_SUCCESS)
  {
    MessageBox(NULL, "Cannot find Scapa directory", PROGRAM, MB_ICONEXCLAMATION | MB_OK);
    exit(1);
  }
            
  sz = sizeof(szRootDir);

  if (RegQueryValueEx(hkScapa, "RootDir", NULL, NULL, (LPBYTE) szRootDir, &sz) != ERROR_SUCCESS)
  {
    MessageBox(NULL, "Cannot find Scapa directory", PROGRAM, MB_ICONEXCLAMATION | MB_OK);
    exit(1);
  }

#ifdef VERBOSE
  fprintf(stderr,"Returned Scapa Root Dir = %s\n",szRootDir);
#endif

  (void) RegCloseKey(hkScapa);
}

static void findTimeZone(void)
{
    TIME_ZONE_INFORMATION tz;
    char tmp[256];

    if (GetTimeZoneInformation(&tz) == TIME_ZONE_ID_INVALID)
    {
        MessageBox(NULL, "Cannot find timezone information", PROGRAM, MB_ICONEXCLAMATION | MB_OK);
        exit(1);
    }

    sprintf(tmp, "%d", (0 - (tz.Bias * 60 * 1000)));
    strcat(szTimeZone, tmp);

    sprintf(tmp, ",localtime");
    strcat(szTimeZone, tmp);

    if (tz.StandardDate.wMonth != 0)
    {
        sprintf(tmp, ",%d", tz.DaylightDate.wMonth - 1);
        strcat(szTimeZone,tmp);

        if (tz.DaylightDate.wYear != 0)
        {
            sprintf(tmp, ",%d", tz.DaylightDate.wDay);
            strcat(szTimeZone, tmp);

            sprintf(tmp, ",0");
            strcat(szTimeZone, tmp);

        }
        else
        {
            sprintf(tmp, ",%d", tz.DaylightDate.wDay == 5 ? -1 : tz.DaylightDate.wDay);
            strcat(szTimeZone, tmp);

            sprintf(tmp, ",%d", tz.DaylightDate.wDayOfWeek + 1);
            strcat(szTimeZone, tmp);
        }

        sprintf(tmp, ",%d", tz.DaylightDate.wMilliseconds + 1000 * (tz.DaylightDate.wSecond + 60 * tz.DaylightDate.wMinute + (60 * tz.DaylightDate.wHour)));
        strcat(szTimeZone, tmp);
        
        sprintf(tmp, ",%d", tz.StandardDate.wMonth - 1);
        strcat(szTimeZone,tmp);

        if (tz.StandardDate.wYear != 0)
        {
            sprintf(tmp, ",%d", tz.StandardDate.wDay);
            strcat(szTimeZone, tmp);

            sprintf(tmp, ",0");
            strcat(szTimeZone, tmp);

        }
        else
        {
            sprintf(tmp, ",%d", tz.StandardDate.wDay == 5 ? -1 : tz.StandardDate.wDay);
            strcat(szTimeZone, tmp);

            sprintf(tmp, ",%d", tz.StandardDate.wDayOfWeek + 1);
            strcat(szTimeZone, tmp);
        }

        sprintf(tmp, ",%d", tz.DaylightDate.wMilliseconds + 1000 * (tz.StandardDate.wSecond + 60 * tz.StandardDate.wMinute + (60 * tz.StandardDate.wHour)));
        strcat(szTimeZone, tmp);
    }

}

static void findListJar(char *szPath)
{
    HANDLE findHandle;
    WIN32_FIND_DATA findData;
    char szFindPath[MAXSZ];
    int i;

    sprintf(szFindPath, "%s\\*", szPath);

    for (i = 0; /**/; i++)
    {
        if (! (i > 0))
        {
            if ((findHandle = FindFirstFile(szFindPath, &findData)) == INVALID_HANDLE_VALUE)
            {
                DWORD error = GetLastError();
                fprintf(stderr, "Error: FindFirstFile(%s, ...): %d", szFindPath, error);
                return;
            }
        }
        else
        {
            if (! FindNextFile(findHandle, &findData))
            {
                DWORD error = GetLastError();

                if (error == ERROR_NO_MORE_FILES)
                {
                    break;
                }

                (void) FindClose(findHandle);
                fprintf(stderr, "Error: FindNextFile(...): %d", error);
            }
        }

        if ((findData.dwFileAttributes & FILE_ATTRIBUTE_DIRECTORY) == FILE_ATTRIBUTE_DIRECTORY)
        {
            if (findData.cFileName[0] != '.')
            {
                char szChildPath[MAXSZ];

                sprintf(szChildPath, "%s\\%s", szPath, findData.cFileName);
                findListJar(szChildPath);
            }
        }
        else
        {
            int l;

            if (! ((l = strlen(findData.cFileName)) < 4))
            {
                if (_stricmp(&findData.cFileName[l - 4], ".jar") == 0)
                {
                    char szChildPath[MAXSZ];
         
                    sprintf(szChildPath, "%s\\%s", szPath, findData.cFileName);

                    if (strlen(szListJar) != 0)
                    {
                        strcat(szListJar, ";");
                    }

                    strcat(szListJar, szChildPath);
                }
            }
        }
    }

    (void) FindClose(findHandle);
}

static int runProcess(char *buff)
{
  STARTUPINFO startupinfo;
  PROCESS_INFORMATION processinfo;
  DWORD result, code;
  HANDLE handle;

  memset(&startupinfo, 0, sizeof(STARTUPINFO));
  memset(&processinfo, 0, sizeof(PROCESS_INFORMATION));

  if (CreateProcess(NULL, buff, NULL, NULL, TRUE, 0, NULL, NULL, &startupinfo, &processinfo) != TRUE)
  {
    return (-1);
  }

  handle = processinfo.hProcess;

  result = WaitForSingleObject(handle, INFINITE);
        
  if (result != WAIT_OBJECT_0)
  {
      return (-1);
  }

  if (! GetExitCodeProcess(handle, &code)) /* get the exit code */
  {
    return (-1);
  }

  return code;
}
