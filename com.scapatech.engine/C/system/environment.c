/***********************************************************************
 * Copyright (C) Scapa Technologies Limited 1998, 1999
 *
 * File: Environment.c
 * Component: ScaPA Engine, Environment interface SOURCE FILE
 * Overview: 
 * Author: Lyndon J. Clarke
 * Revisions: Initial version May 26, 1999
 *            1999/10/18 Namespace overhaul
 *
 ***********************************************************************/

#include "system.h"

/***********************************************************************
 * Function: SE_XEnvironmentExe
 * Purpose: Fetch name of executable
 * Parameters: Environment *, pointer to environment
 * Returns: int, success or environment error
 ***********************************************************************/

int SE_XEnvironmentExe(SE_XEnvironment *exe)
{
#ifdef WIN32
  if (GetModuleFileName(NULL, exe->string, SE_XSTRING_LIMIT) == 0)
  {
      return SE_XENVIRONMENT_ERROR_EXE;
  }

  exe->exists = TRUE;
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  exe->exists = FALSE;
#endif

  return SUCCESS;
}

/***********************************************************************
 * Function: SE_XEnvironmentDir
 * Purpose: Fetch name of directory
 * Parameters: Environment *, pointer to environment
 * Returns: int, success or environment error
 ***********************************************************************/

int SE_XEnvironmentDir(SE_XEnvironment *dir)
{
#ifdef WIN32
  HKEY hkScapa;
  DWORD sz;

  dir->exists = FALSE;

  /* first try the registry */
  if (RegOpenKeyEx(HKEY_LOCAL_MACHINE, "SOFTWARE\\Scapa Express", 0, KEY_READ, &hkScapa) == ERROR_SUCCESS)
  {
      sz = SE_XSTRING_LIMIT;

      if (RegQueryValueEx(hkScapa, "RootDir", NULL, NULL, (LPBYTE) dir->string, &sz) == ERROR_SUCCESS)
      {
        dir->exists = TRUE;
      }

    (void) RegCloseKey(hkScapa);
  }

  /* else try the current directory */
  if (dir->exists == FALSE)
  {
      if (GetCurrentDirectory(SE_XSTRING_ALLOC, (LPTSTR)dir->string) != 0)
      {
        dir->exists = TRUE;        
      }
  }

  /* else hope "." will suffice */
  if (dir->exists == FALSE)
  {
      strcpy(dir->string, ".");
      dir->exists = TRUE;
  }
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
      strcpy(dir->string, ".");
      dir->exists = TRUE;
#endif

  return SUCCESS;
}

/***********************************************************************
 * Function: SE_XEnvironmentTmp
 * Purpose: Fetch name of temporary directory
 * Parameters: Environment *, pointer to environment
 * Returns: int, success or environment error
 ***********************************************************************/

int SE_XEnvironmentTmp(SE_XEnvironment *tmp)
{
  tmp->exists = FALSE;

#ifdef WIN32
  if (! GetTempPath(SE_XSTRING_ALLOC, tmp->string))
  {
      return SE_XENVIRONMENT_ERROR_TMP;
  }
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
      strcpy(tmp->string, "/tmp/");
#endif

  tmp->exists = TRUE;

  return SUCCESS;
}
/***********************************************************************
 * Function: SE_XEnvironmentGet
 * Purpose: Fetch value of named variable from environment of process
 * Parameters: Environment *, pointer to environment
 * Returns: int, success or environment error
 ***********************************************************************/

int SE_XEnvironmentGet(const char *name, SE_XEnvironment *var)
{
#ifdef WIN32
  int l;

  if ((l = GetEnvironmentVariable(name, var->string, SE_XSTRING_LIMIT)) < 0)
  {
    return SE_XENVIRONMENT_ERROR_GET;
  }

  var->exists = (l > 0) ? TRUE : FALSE;
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  char *p;

  if ((p = getenv(name)) != (char *)NULL)
  {
    var->exists = TRUE;
    strcpy(var->string, p);
  }
  else
  {
    var->exists = FALSE;
  }
#endif

  return SUCCESS;
}

/***********************************************************************
 * Function: SE_XEnvironmentPut
 * Purpose: Store value of named variable into environment of process
 * Parameters: Environment *, pointer to environment
 * Returns: int, success or environment error
 ***********************************************************************/

int SE_XEnvironmentPut(const char *name, SE_XEnvironment *var)
{
#ifdef WIN32
  char *p;

  p = (var->exists == TRUE) ? var->string : NULL;

  if (! SetEnvironmentVariable(name, p))
  {
    return SE_XENVIRONMENT_ERROR_PUT;
  }
#endif
#if defined(LINUX) || defined(LINUX_S390)
  if (var->exists == TRUE)
  {
    if (setenv(name, var->string, TRUE) < 0)
    {
      return SE_XENVIRONMENT_ERROR_PUT;
    }
  }
  else
  {
    unsetenv(var->string);
  }
#endif
#if defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(SOLARIS_I386)
  if (var->exists == TRUE)
  {
    char *e;

    if((e = malloc(strlen(name) + 1 +strlen(var->string) + 1 + 1)) == NULL)
    {
      return SE_XENVIRONMENT_ERROR_PUT;
    }

    sprintf(e,"%s=%s",name,var->string);

    if (putenv(e))
    {
      return SE_XENVIRONMENT_ERROR_PUT;
    }

    free(e);
  }
  //  else
  //{
  //  unsetenv(var->string);
  //}
#endif

  return SUCCESS;
}

/***********************************************************************
 * Function: SE_XIPAddrPoolCreate
 * Purpose: Load internet protocol address pool
 * Parameters: XIPAddrPool *pool, SE_XINT naddr
 * Returns: int, success or environment error
 ***********************************************************************/

int SE_XIPAddrPoolCreate(SE_XIPAddrPool *pool)
{
#ifdef WIN32
  HKEY hk1, hk2;
  char szServiceName[256];
  char szKeyName[256];
  DWORD dw;
  int i, j, k, okay;
  int maddr;

  pool->naddr = 0;
  pool->addrs = (SE_XINT *)NULL;

  maddr = 1;

  if ((okay = SE_XMemoryAlloc(maddr * sizeof(SE_XINT), &pool->addrs)) != SUCCESS)
  {
      return okay;
  }

  for (k = 0; k < SE_XIPIFS_MAX; k++)
  {
    sprintf(szKeyName, "SOFTWARE\\Microsoft\\Windows NT\\CurrentVersion\\NetworkCards\\%d", (1 + k));

    if (RegOpenKeyEx(HKEY_LOCAL_MACHINE, szKeyName, 0, KEY_QUERY_VALUE, &hk1) == ERROR_SUCCESS)
    {
      dw = 256;

      if (RegQueryValueEx(hk1, "ServiceName", NULL, NULL, (LPBYTE) szServiceName, &dw) == ERROR_SUCCESS)
      {
        sprintf(szKeyName, "SYSTEM\\CurrentControlSet\\Services\\%s\\Parameters\\Tcpip", szServiceName);

        if (RegOpenKeyEx(HKEY_LOCAL_MACHINE, szKeyName, 0, KEY_READ, &hk2) == ERROR_SUCCESS)
        {
          dw = 0;

          if (RegQueryValueEx(hk2, "IPAddress", NULL, NULL, NULL, &dw) == ERROR_SUCCESS)
          {
            char *buf = (char *)NULL;

            if ((okay = SE_XMemoryAlloc(dw, &buf)) != SUCCESS)
            {
                return okay;
            }
                      
            if (RegQueryValueEx(hk2, "IPAddress", NULL, NULL, (LPBYTE) buf, &dw) == ERROR_SUCCESS)
            {
              for (i = 0, j = 0; /**/; /**/)
              {
                int ij = i + j;

                if (buf[ij] == 0)
                {
                  if (j == 0)
                  {
                    break;
                  }

                  i = ij;
                  j = 0;

                  i++;
                }
                else
                {
                  if (j == 0)
                  {
                    while (! (pool->naddr < maddr))
                    {
                      int tmaddr = maddr * 2;
                      SE_XINT *taddrs;

                      if ((okay = SE_XMemoryAlloc(tmaddr * sizeof(SE_XINT), &taddrs)) != SUCCESS)
                      {
                          return okay;
                      }

                      memcpy(taddrs, pool->addrs, maddr * sizeof(SE_XINT));

                      maddr = tmaddr;
                      
                      if ((okay = SE_XMemoryFree(&pool->addrs)) != SUCCESS)
                      {
                          return okay;
                      }

                      pool->addrs = taddrs;
                    }
                    
                    pool->addrs[pool->naddr++] = inet_addr(&buf[ij]);
                  }
                  
                  j++;
                }
              }
            }

            if ((okay == SE_XMemoryFree(&buf)) != SUCCESS)
            {
                return okay;
            }

          }
        }
              
        (void) RegCloseKey(hk2);
      }
    }

    (void) RegCloseKey(hk1);
  }

  return SUCCESS;
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  pool->naddr = 0;
  pool->addrs = (SE_XINT *)NULL;

  return SUCCESS;
#endif
}

/***********************************************************************
 * Function: SE_XIPAddrPoolDelete
 * Purpose: Free internet protocol address pool
 * Parameters: XIPAddrPool *pool
 * Returns: int, success or environment error
 ***********************************************************************/

int SE_XIPAddrPoolDelete(SE_XIPAddrPool *pool)
{
    int okay;

    if (pool->addrs != (SE_XINT *)NULL)
    {
#ifdef WIN32
		if ((okay = SE_XMemoryFree(&pool->addrs)) != SUCCESS)
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
		if ((okay = SE_XMemoryFree((void**)(&pool->addrs))) != SUCCESS)
#endif
        {
            return okay;
        }
    }

    pool->naddr = 0;

  return SUCCESS;
}

/***********************************************************************
 * EOF
 ***********************************************************************/
