/***********************************************************************
 * Copyright (C) Scapa Technologies Limited 1998, 1999
 *
 * File: Mutex.c
 * Component: ScaPA Engine Mutex interface SOURCE FILE
 * Overview: The following code provides a wrapper to the Win32 
 *                                API routines for mutex operations. Implicit in the 
 *                               routines is that the Mutex struct has been allocated.
 *                               This is to ensure data is thread specific, and not
 *                               simply local to functions.
 * Author: Ian Johns, Lyndon J. Clarke
 * Revisions: Initial version 17th July 1998
 *            1999/11/08 Namespace overhaul 
 ***********************************************************************/

#include "system.h"

/***********************************************************************
 * Function: SE_XMutexCreate
 * Purpose: Creates a mutex variable. The user sees the mutex
 *                               as a pointer to a Mutex structure. The function calls 
 *                               the O/S and initialises the Mutex structure.
 * Parameters: Mutex *, a pointer to Mutex struct. Defined in 
 *                                        Mutex.h.
 * Returns: int, MUTEX_SUCCESS on successful creation, 
 *                              MUTEX_FAILURE otherwise.
 ***********************************************************************/
int SE_XMutexCreate(SE_XMutex *mutex)
{
#ifdef WIN32
#ifdef MUTEX_HANDLE
    mutex->handle = CreateMutex(NULL, FALSE, NULL); /* default security, not claimed, no name */

    if (! mutex->handle) 
    {
      return SE_XMUTEX_ERROR_CREATE;
    }
#else
	InitializeCriticalSection(&mutex->cs);
#endif
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  if (pthread_mutex_init(&mutex->mutex, NULL) != 0)
  {
    return FAILURE;
  }
#endif

    return SUCCESS;
}
                

/***********************************************************************
 * Function: SE_XMutexClaim
 * Purpose: This function attempts to exclusively claim the mutex
 *                               if it is not sucessful it will block the calling thread. Once
 *                               the mutex is available again this thread may be scheduled
 *                               and hence allowed to claim it.
 * Parameters: Mutex *, a pointer to a Mutex struct.
 * Returns: int, MUTEX_SUCCESS on successful claim,
 *                              MUTEX_FAILURE on otherwise.
 ***********************************************************************/
int SE_XMutexClaim(SE_XMutex *mutex)
{
#ifdef WIN32
#ifdef MUTEX_HANDLE
    DWORD result;

    result = WaitForSingleObject(mutex->handle, INFINITE); /* no timed wait */

    if (result != WAIT_OBJECT_0) 
    {
      return SE_XMUTEX_ERROR_CLAIM;
    }
#else
	EnterCriticalSection(&mutex->cs);
#endif
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  if (pthread_mutex_lock(&mutex->mutex) != 0)
  {
    return FAILURE;
  }
#endif

    return SUCCESS;
}

/***********************************************************************
 * Function: SE_XMutexRelease
 * Purpose: Allows the thread that has claimed a mutex to release
 *                               it. The thread must have successfully called MutexClaim
 *                              before calling this function.
 * Parameters: Mutex *, pointer to a Mutex struct.
 * Returns: int, MUTEX_SUCCESS is successful release,
 *                              MUTEX_FAILURE otherwise.
 ***********************************************************************/
int SE_XMutexRelease(SE_XMutex *mutex)
{
#ifdef WIN32
#ifdef MUTEX_HANDLE
  BOOL released;
    
  released = ReleaseMutex(mutex->handle);  /* release the mutex */

  if (released != TRUE) 
  {
    return SE_XMUTEX_ERROR_RELEASE;
  }
#else
  LeaveCriticalSection(&mutex->cs);
#endif
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  if (pthread_mutex_unlock(&mutex->mutex) != 0)
  {
    return FAILURE;
  }
#endif
  return SUCCESS;
}

/***********************************************************************
 * Function: SE_XMutexDelete
 * Purpose: Notifies the O/S that the thread is no longer using 
 *                               the mutex. Note that all threads using this mutex 
 *                               must call this routine before the O/S deallocates
 *                               the associated resources. Once called this routine
 *                               will set event.deleted to TRUE.
 * Parameters: Mutex *, pointer to a Mutex struct.
 * Returns: int, MUTEX_SUCCESS if successful deletion,
 *                              MUTEX_FAILURE otherwise.
 ***********************************************************************/
int SE_XMutexDelete(SE_XMutex *mutex)
{
#ifdef WIN32
#ifdef MUTEX_HANDLE
    BOOL closed;
   
    /* decrement the number of references to kernel object, 
    *  and free mutex struct, setting mutex to NULL */
    
    closed = CloseHandle(mutex->handle); 

    if (! closed)
    {
      return SE_XMUTEX_ERROR_DELETE;
    } 
#else
	DeleteCriticalSection(&mutex->cs);
#endif
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  if (pthread_mutex_destroy(&mutex->mutex) != 0)
  {
    return FAILURE;
  }
#endif

    return SUCCESS;
}

/***********************************************************************
 * EOF
 ***********************************************************************/
