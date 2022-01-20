/***********************************************************************
 * Copyright (C) Scapa Technologies Limited 1998, 1999
 *
 * File: Process.c
 * Component: ScaPA Engine Process interface SOURCE FILE
 * Overview: The following code provides a wrapper to the Win32 
 *                                API routines for processes.Here we have Process 
 *                                struct, defined in process.h, allocated and partially
 *                                initialised by the caller.
 * Author: Ian Johns, Lyndon J. Clarke
 * Revisions: Initial version 17th July 1998
 *            1999/11/08 Namespace overhaul
 ***********************************************************************/

#include "system.h"

/***********************************************************************
 * Function: SE_XProcessCreate
 * Purpose: Creates a process with a primary thread of execution.
 *               Aguments to the call specify the 'program' (=agruments)
 *                              and 'process attributes' (=process).
 * Parameters: char *, a pointer to the 'program' e.g. "notepad.exe"
 *                                        and Process *, a pointer to a Process struct. The 
 *                                        Process struct is allocated and initialised by the 
 *                                        caller and is defined in Process.h.
 * Returns: int, PROCESS_SUCCESS if successful creation,
 *                              PROCESS_FAILURE otherwise.
 ***********************************************************************/

int SE_XProcessCreate(int argc, char *argv[], char *username, char *password, SE_XProcess *process)
{
#ifdef WIN32
  int i;
  char buff[SE_XCOMMAND_ALLOC];

  if (((username != NULL) && (strcmp(username, "null") != 0)) &&
      ((password != NULL) && (strcmp(password, "null") != 0)))
  {
    return SE_XPROCESS_ERROR_SETUSER;
  }

  memset(&(process->startupinfo), 0, sizeof(STARTUPINFO));
  memset(&(process->info), 0, sizeof(PROCESS_INFORMATION));
  memset(buff, 0, SE_XCOMMAND_ALLOC);

  strcpy(buff, "");

  for (i = 0; i < argc; i++)
  {

    if (i != 0)
	{
		strcat(buff, " ");
	}

	if (i == 0)
	{
		strcat(buff, "\"");
	}

    if (argv[i] == (char *)NULL)
    {
      break;
    }

    strcat(buff, argv[i]);

	if (i == 0)
	{
		strcat(buff, "\"");
	}
  }

  if (CreateProcess(NULL, buff, NULL, NULL, TRUE, 0, NULL, NULL, &(process->startupinfo), &(process->info)) != TRUE)
  {
#ifdef DEBUG
    SE_XLoggerPrintf("ProcessCreate failed : CreateProcess failed [%d]\n", GetLastError());
#endif
    return SE_XPROCESS_ERROR_CREATE;
  }

  process->handle = process->info.hProcess;
#endif
#if defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(SOLARIS_I386) 
  pid_t pid, i;

  if ((pid = fork()) != 0)
  {
    if (pid > 0)
    {
      process->pid = pid;
    }
    else
    {
      return FAILURE;
    }
  }
  else
  {
    if (execvp(argv[0], argv) < 0)
    {
      SE_XLoggerPrintf("Cannot execvp(%s, ...)\n", argv[0]);
      exit(EXIT_FAILURE);
    }

  }

#endif
#if defined(LINUX) || defined(LINUX_S390) 
  pid_t pid;

  int i;
  char buff[SE_XCOMMAND_ALLOC];

#ifdef DEBUG
	printf("****LINUX CREATE PROCESS CALLED****\n");
#endif

  memset(buff, 0, SE_XCOMMAND_ALLOC);

  strcpy(buff, "");

  for (i = 0; i < argc; i++)
  {

    if (i != 0)
	{
		strcat(buff, " ");
	}

	if (i == 0)
	{
		strcat(buff, "\"");
	}

    if (argv[i] == (char *)NULL)
    {
      break;
    }

    strcat(buff, argv[i]);

	if (i == 0)
	{
		strcat(buff, "\"");
	}
  }

strcat(buff, " &");

#ifdef DEBUG
printf("RUNNING COMMAND %s\n",buff);
#endif

system(buff);
#endif
  return SUCCESS;
}

/***********************************************************************
 * Function: SE_XProcessGetIdentifier
 * Purpose: gets the process identifier of the calling process
 * Parameters: 
 * Returns: int, PROCESS_SUCCESS if set is successful,
 *                              PROCESS_FAILURE otherwise.
 ***********************************************************************/

int SE_XProcessGetIdentifier(int *pid)
{
#ifdef WIN32
  *pid = GetCurrentProcessId();
#endif
#if defined(SOLARIS) || defined(LINUX) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  *pid = (int)getpid();
#endif

  return SUCCESS;
}

/***********************************************************************
 * Function: SE_XProcessSetUser
 * Purpose: Changes the process the user which the process is
 *                               running under. The routine uses a password and
 *                               a username to get an access token. It then uses this
 *                               token to impersonate the user.
 *                               The caller of the routine must have SeTcbPrivilege.
 * Parameters: char *, pointer to username; char *, pointer to 
 *                                        password; Process *, a pointer to Process struct.
 * Returns: int, PROCESS_SUCCESS if set is successful,
 *                              PROCESS_FAILURE otherwise.
 ***********************************************************************/

int SE_XProcessSetUser(char *username, char *password)
{ 
#ifdef WIN32
  HANDLE token;

  if (LogonUser(username, NULL, password, LOGON32_LOGON_NETWORK,  LOGON32_PROVIDER_DEFAULT, &token) != TRUE)
  {
#ifdef DEBUG
    SE_XLoggerPrintf("ProcessSetUser: LogonUser failed [%d]\n", GetLastError());
#endif
    return SE_XPROCESS_ERROR_SETUSER;
  }

  if (ImpersonateLoggedOnUser(token) != TRUE)
  {
#ifdef DEBUG
    SE_XLoggerPrintf("ProcessSetUser: ImpersonateLoggedOnUser failed [%d]\n", GetLastError());
#endif
    return SE_XPROCESS_ERROR_SETUSER;
  }
#endif
#if defined(SOLARIS) || defined(LINUX) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  struct passwd *pw;

  if ((pw = getpwnam(username)) == NULL)
  {
#ifdef DEBUG
    SE_XLoggerPrintf("Cannot getpwnam(%s, ...)\n", username);
#endif
    return FAILURE;
  }

  if (setuid(pw->pw_uid) != 0)
  {
    return FAILURE;
  }
#endif

  return SUCCESS;
}

/***********************************************************************
 * Function: SE_XProcessExit
 * Purpose: Gracefully exits from a process. This must be called
 *                               by a thread in the process that is exiting. i.e. the kernel
 *                               object has no references - no threads have openhandles.
 * Parameters: unsigned int (=UINT) code, is the process exit code
 *                                        and is used to test the success of the call. It can be
 *                                        obtained to parent process from ProcessWait.
 * Returns: void, procedure does not return.
 ***********************************************************************/

void SE_XProcessExit(unsigned int code)
{
#ifdef WIN32
  /* notion of 'normal' exit of a process. In this case graceful exit of a
   * process. Implicit notion of 'finished' before calling required */
  ExitProcess(code);        /* ExitProcess is clean, set return code */
#endif
#if defined(SOLARIS) || defined(LINUX) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)

#ifdef DEBUG
printf("SE_XProcessExit: Process Exiting with code %d\n",code);
#endif

  exit(code);
#endif
}

/***********************************************************************
 * Function: SE_XProcessWait
 * Purpose: Issues an O/S call that blocks the calling thread
 *                               until the child process (=process) has terminated.
 *                               Code gives the caller access to the process's
 *                               exit code.
 * Parameters: Process *, pointer to a Process struct. unsigned
 *                                        int (=UINT) *, pointer to exit code.
 * Returns: int, PROCESS_SUCCESS if successful,
 *                              PROCESS_FAILURE otherwise.
 ***********************************************************************/

int SE_XProcessWait(SE_XProcess *process, unsigned int *code)
{
#ifdef WIN32
  DWORD result;

  /* will block until signaled, in this case a process is signalled
   * on termination - i.e. no longer contains active threads or,
   * thread in process calls ExitProcess(). */

  result = WaitForSingleObject(process->handle, INFINITE); /* unbounded wait */
        
  if (result == WAIT_OBJECT_0) /* signalled (=process terminated) */
  {
    if (GetExitCodeProcess(process->handle, code) != TRUE) /* get the exit code */
    {
#ifdef DEBUG
      SE_XLoggerPrintf("ProcessWait failed : could not set the exit code [%d]\n", GetLastError());
#endif
      return SE_XPROCESS_ERROR_WAIT;
    }
  }
  else
  {
    return SE_XPROCESS_ERROR_WAIT;
  }

  memset(process, 0, sizeof(SE_XProcess));
#endif
#if defined(LINUX) || defined(LINUX_S390) 
  if (waitpid(process->pid, (int *)code, 0) != process->pid)
  {
    return SUCCESS;
  }
#endif
#if defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(SOLARIS_I386)
  if (waitpid(process->pid, (int *)code, 0) != process->pid)
  {
    return FAILURE;
  }
#endif
  
  return SUCCESS;
}

/***********************************************************************
 * Function: SE_XProcessAbort
 * Purpose: Forcefully aborts a specified process (=process). The
 *                               Thread struct is invalidated.
 * Parameters: Process *, pointer to a Process struct.
 * Returns: int, PROCESS_SUCCESS if successfully aborted,
 *                              PROCESS_FAILURE otherwise.
 ***********************************************************************/
int SE_XProcessAbort(SE_XProcess *process)
{
#ifdef WIN32
  DWORD returncode = 0;        

  if (TerminateProcess(process->handle, returncode) != TRUE)
  {
#ifdef DEBUG
    SE_XLoggerPrintf("ProcessAbort failed : unable to terminate process [%d]\n", GetLastError());
#endif
    return SE_XPROCESS_ERROR_ABORT;
  }

  memset(process, 0, sizeof(SE_XProcess)); /* invalidate process struct */
#endif
#if defined(SOLARIS) || defined(LINUX) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  if (kill(process->pid, SIGKILL) < 0)
  {
    return FAILURE;
  }
#endif
  
  return SUCCESS;
}

/***********************************************************************
 * EOF
 ***********************************************************************/

