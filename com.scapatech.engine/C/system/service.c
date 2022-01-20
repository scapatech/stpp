/***********************************************************************
 * Copyright (C) Scapa Technologies Limited 1999, 2000
 *
 * File: Service.c
 * Component: ScaPA Engine Service interface SOURCE FILE
 * Overview: Lyndon Clarke
 * Revisions: Initial version May 21, 1999
 *            1999/11/08 Namespace overhaul
 *            2000/02/14 Service interface extensions
 ***********************************************************************/

#include "system.h"

int SE_XServiceInstall(char *name, char *display, char *username, char *password, char *attribs)
{
#ifdef WIN32
    SC_HANDLE   manager;
    SC_HANDLE   service;
    char        filename[SE_XFILE_NAME_ALLOC];
    HKEY        hkScapa;
    DWORD       err, sz;

    if (strcasecmp(username, "null") == 0)
    {
        username = NULL;
    }

    if (strcasecmp(password, "null") == 0)
    {
        password = NULL;
    }

    if ((err = RegOpenKeyEx(HKEY_LOCAL_MACHINE, "SOFTWARE\\Scapa", 0, KEY_ALL_ACCESS, &hkScapa)) != ERROR_SUCCESS)
    {
         SE_XLoggerPrintf("Cannot open registry key HKLM\\SOFTWARE\\Scapa [%d]", err);
         return SE_XSERVICE_ERROR_UNKNOWN;
    }

    sz = 1 + strlen(attribs);

    if ((err = RegSetValueEx(hkScapa, name, 0, REG_SZ, (CONST BYTE *) attribs, sz)) != ERROR_SUCCESS)
    {
        SE_XLoggerPrintf("Cannot set registry value under HKLM\\SOFTWARE\\Scapa [%d]", err);
        return SE_XSERVICE_ERROR_UNKNOWN;
    }

    (void) RegCloseKey(hkScapa);

    if (! GetModuleFileName(NULL, filename, SE_XFILE_NAME_LIMIT))
    {
        SE_XLoggerPrintf("Cannot get module file name", GetLastError());
        return SE_XSERVICE_ERROR_UNKNOWN;
    }

    manager = OpenSCManager(NULL, NULL, SC_MANAGER_ALL_ACCESS);

    if (manager)
    {
        service = CreateService(manager,
				name,
				display,
				SERVICE_ALL_ACCESS,
				SERVICE_WIN32_OWN_PROCESS,
				SERVICE_AUTO_START,
				SERVICE_ERROR_NORMAL,
				filename,
				NULL,
				NULL,
				NULL,
				username,
				password);


        if (service)
        {
			CloseServiceHandle(service);
        }
        else
        {
          SE_XLoggerPrintf("Cannot create service [%d]", GetLastError());
          CloseServiceHandle(manager);
			return SE_XSERVICE_ERROR_UNKNOWN;
        }

        CloseServiceHandle(manager);
    }
    else
    {
      SE_XLoggerPrintf("Cannot access service manager [%d]", GetLastError());
      return SE_XSERVICE_ERROR_UNKNOWN;
    }

    return SUCCESS;
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386) 
    return SE_XSERVICE_ERROR_UNKNOWN;
#endif
}

int SE_XServiceRemove(char *name)
{
#ifdef WIN32
    HKEY      hkScapa;
    DWORD     err;
    SC_HANDLE manager;
    SC_HANDLE service;

    manager = OpenSCManager(NULL, NULL, SC_MANAGER_ALL_ACCESS);

    if (manager)
    {
        service = OpenService(manager, name, SERVICE_ALL_ACCESS);

        if (service)
        {
            if (! DeleteService(service))
            {
	      SE_XLoggerPrintf("Cannot delete service [%d]", GetLastError());

              CloseServiceHandle(service);
              CloseServiceHandle(manager);
              return SE_XSERVICE_ERROR_UNKNOWN;
	    }

            CloseServiceHandle(service);

            if ((err = RegOpenKeyEx(HKEY_LOCAL_MACHINE, "SOFTWARE\\Scapa", 0, KEY_ALL_ACCESS, &hkScapa)) != ERROR_SUCCESS)
            {
                 SE_XLoggerPrintf("Cannot open registry key HKLM\\SOFTWARE\\Scapa [%d]", err);
                 return SE_XSERVICE_ERROR_UNKNOWN;
            }

            if ((err = RegDeleteValue(hkScapa, name)) != ERROR_SUCCESS)
            {
                SE_XLoggerPrintf("Cannot delete registry value under HKLM\\SOFTWARE\\Scapa [%d]", err);
                return SE_XSERVICE_ERROR_UNKNOWN;
            }

            (void) RegCloseKey(hkScapa);


        }
        else
	{
            SE_XLoggerPrintf("Cannot open service [%d]", GetLastError());

            CloseServiceHandle(manager);
            return SE_XSERVICE_ERROR_UNKNOWN;
	}

        CloseServiceHandle(manager);
    }
    else
    {
        SE_XLoggerPrintf("Cannot access service manager [%d]\n", GetLastError());

        return SE_XSERVICE_ERROR_UNKNOWN;
    }

    return SUCCESS;
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
    return SE_XSERVICE_ERROR_UNKNOWN;
#endif
}

static SE_XService here;

#ifdef WIN32
static void ServiceMain(int argc, char *argv[]);
static void ServiceControl(DWORD code);
#endif

int SE_XServiceInitialise(SE_XSERVICE_MAIN main, SE_XSERVICE_SIGNAL stop, void *state)
{
  here.main  = main;
  here.stop  = stop;
  here.state = state;
  
  return SUCCESS;
}

int SE_XServiceExecute(void)
{
#ifdef WIN32
  SERVICE_TABLE_ENTRY dispatchTable[] =
  {
    {"Scapa", (LPSERVICE_MAIN_FUNCTION)ServiceMain},
    {NULL, NULL}
  };

  if (! StartServiceCtrlDispatcher(dispatchTable))
  {
    SE_XServiceLogger("StartServiceCtrlDispatcher failed", GetLastError());
    return SE_XSERVICE_ERROR_UNKNOWN;
  }

  return SUCCESS;
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
    return SE_XSERVICE_ERROR_UNKNOWN;
#endif
}

int SE_XServiceFinalise(void)
{
#ifdef WIN32
  return SUCCESS;
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
    return SE_XSERVICE_ERROR_UNKNOWN;
#endif
}

#ifdef WIN32
static void ServiceMain(int argc, char *argv[])
{
    HKEY hkScapa;
    char attribs[SE_XSTRING_ALLOC];
    DWORD err, sz;
    int okay;

    here.statusHandle = RegisterServiceCtrlHandler(argv[0], (LPHANDLER_FUNCTION)ServiceControl);

    if (here.statusHandle)
    {
      here.check = 1;

      here.status.dwServiceType = SERVICE_WIN32_OWN_PROCESS;
      here.status.dwServiceSpecificExitCode = 0;
      here.status.dwCheckPoint = here.check;

      if ((okay = SE_XServiceReporter(SERVICE_START_PENDING, NO_ERROR, 5000)) == SUCCESS)
      {
          char *p_argv[3];
          int   p_argc;

          if ((err = RegOpenKeyEx(HKEY_LOCAL_MACHINE, "SOFTWARE\\Scapa", 0, KEY_QUERY_VALUE, &hkScapa)) != ERROR_SUCCESS)
          {
             SE_XServiceLogger("Cannot open registry key HKLM\\SOFTWARE\\Scapa", err);
            (void) SE_XServiceReporter(SE_XSERVICE_STOPPED, GetLastError(), 0);
             return;
          }

          sz = sizeof(attribs);
            
          if ((err = RegQueryValueEx(hkScapa, argv[0], NULL, NULL, (LPBYTE) attribs, &sz)) != ERROR_SUCCESS)
          {
            SE_XServiceLogger("Cannot query registry value of HKLM\\SOFTWARE\\Scapa\n", err);
            (void) SE_XServiceReporter(SE_XSERVICE_STOPPED, GetLastError(), 0);
            return;
          }

          (void) RegCloseKey(hkScapa);

          p_argc = 1 + 1;
          
          p_argv[0] = argv[0];
          p_argv[1] = attribs;
          p_argv[2] = NULL;

	      (* here.main)(p_argc, p_argv, here.state);
      }
      else
      {
        (void) SE_XServiceReporter(SE_XSERVICE_STOPPED, GetLastError(), 0);
      }
    }
    else
    {
      SE_XServiceLogger("Cannot RegisterServiceCtrlHandler\n", GetLastError());
    }
}
#endif

#ifdef WIN32
static void ServiceControl(DWORD dwCtrlCode)
{
    DWORD dwCurrentState = here.status.dwCurrentState;

    switch(dwCtrlCode)
    {
      case SERVICE_CONTROL_STOP:
      {
            (* here.stop)(here.state);
            return;
      }
      default:
      {
 	        break;
      }
    }

    (void) SE_XServiceReporter(dwCurrentState, NO_ERROR, 0);
}
#endif

int SE_XServiceReporter(int report, int status, int hints)
{
#ifdef WIN32
    BOOL okay = TRUE;

    if (report == SERVICE_START_PENDING)
    {
      here.status.dwControlsAccepted = 0;
    }
    else
    {
      here.status.dwControlsAccepted = SERVICE_ACCEPT_STOP;
    }

    here.status.dwCurrentState = report;
    here.status.dwWin32ExitCode = status;
    here.status.dwWaitHint = hints;

    if ((status == SERVICE_RUNNING) || (status == SERVICE_STOPPED))
    {
      here.status.dwCheckPoint = 0;
    }
    else
    {
      here.status.dwCheckPoint = here.check++;
    }

    if (! (okay = SetServiceStatus( here.statusHandle, &here.status)))
    {
      SE_XServiceLogger("Cannot SetServiceStatus", GetLastError());
      return SE_XSERVICE_ERROR_UNKNOWN;
    }

    return SUCCESS;
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
    return SE_XSERVICE_ERROR_UNKNOWN;
#endif
}

void SE_XServiceLogger(char *content, int error)
{ 
  char header[SE_XLOGGER_HEADER_ALLOC];

  if (error != 0)
  {
    sprintf(header, "%s: Error %08X", "Scapa Service", error);
  }
  else
  {
    sprintf(header, "%s: Information", "Scapa Service");
  }

  SE_XLoggerMessage(header, content);
}

/***********************************************************************
 * EOF
 ***********************************************************************/
