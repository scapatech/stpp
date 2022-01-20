/***********************************************************************
 * Copyright (C) Scapa Technologies Limited 1998, 1999
 *
 * File: Event.c
 * Component: ScaPA Engine, Event interface SOURCE FILE
 * Overview: The following code provides a wrapper to the Win32 
 *                                API routines for events. Implicit in the routines is that
 *                               the caller has allocated the Event struct pointed to by
 *                               Event *, the argument to each  routines. This is again to 
 *                               ensure that variables are thread specific.
 * Author: Ian Johns, Lyndon J. Clarke
 * Revisions: Initial version 17th July 1998
 *            1999/11/08 Namespace overhaul
 ***********************************************************************/

#include "system.h"

/***********************************************************************
 * Function: SE_XCreateEvent
 * Purpose: Creates an Event. The routine , if successful, 
 *                               initialises the Event structure after a call to the O/S
 *                               that actually creates the Event.
 * Parameters: Event *, a pointer to Event struct. Defined in 
 *                                       Event.h. 
 * Returns: The function returns either EVENT_SUCCESS or 
 *                              EVENT_FAILURE both of type int, defined in Event.h
 ***********************************************************************/
int SE_XEventCreate(SE_XEvent *event)
{
#ifdef WIN32
  /* default security, autol reset to non-signal, init to non-signalled, no name */
  event->handle = CreateEvent(NULL, FALSE, FALSE, NULL);
  
  if (! event->handle)      
  {
    return SE_XEVENT_ERROR_CREATE;
  }
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  int okay;

  if ((okay = pthread_mutex_init(&event->mutex, NULL)) != 0)
  {
    if (okay == EAGAIN) {
      printf("mutex init failure due to insufficient resources (not memory)\n");
    } else if (okay == ENOMEM) {
      printf("mutex init failure due to insufficient memory\n");
    } else if (okay == EPERM) {
      printf("mutex init failure due to insufficient privileges\n");
    } else if (okay == EBUSY) {
      printf("mutex init failure due to old mutex not destroyed\n");
    } else if (okay == EINVAL) {
      printf("mutex init failure due to attr arg (2) invalid\n");
    } else {
      printf("unrecognised mutex init failure\n");
    }//end if
    return FAILURE;
  }

  if (pthread_cond_init(&event->cond, NULL) != 0)
  {
    printf("cond init failure\n");
    return FAILURE;
  }

  event->state = NONE;
#endif
#if defined(AIX)
  int okay;

  if ((okay = pthread_mutex_init(&event->mutex, &pthread_attr_default)) != 0)
  {
    if (okay == EAGAIN) {
      printf("mutex init failure due to insufficient resources (not memory)\n");
    } else if (okay == ENOMEM) {
      printf("mutex init failure due to insufficient memory\n");
    } else if (okay == EPERM) {
      printf("mutex init failure due to insufficient privileges\n");
    } else if (okay == EBUSY) {
      printf("mutex init failure due to old mutex not destroyed\n");
    } else if (okay == EINVAL) {
      printf("mutex init failure due to attr arg (2) invalid\n");
    } else {
      printf("unrecognised mutex init failure\n");
    }//end if
    return FAILURE;
  }

  if (pthread_cond_init(&event->cond, NULL) != 0)
  {
    printf("cond init failure\n");
    return FAILURE;
  }

  event->state = NONE;
#endif

  return SUCCESS;
}


 /***********************************************************************
 * Function: SE_XEventWait
 * Purpose: Issues a wait operation on the given event. If this 
 *                               event has not been signalled the caller will block. If
 *                               the event has been signalled the event will be reset to
 *                               non-signalled.
 * Parameters: Event *, a pointer to Event struct. Defined in 
 *                                       Event.h. 
 * Returns: The function returns either EVENT_SUCCESS or 
 *                              EVENT_FAILURE both of type int, defined in Event.h
 ***********************************************************************/
int SE_XEventWait(SE_XEvent *event)
{
#ifdef WIN32
  DWORD result;

  result = WaitForSingleObject(event->handle, INFINITE);
  
  if (result != WAIT_OBJECT_0)
  {
    return SE_XEVENT_ERROR_WAIT;
  }
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  if (pthread_mutex_lock(&event->mutex) != 0)
  {
    return FAILURE;
  }

  if (event->state == NONE)
  {
    event->state = FALSE;

    if (pthread_cond_wait(&event->cond, &event->mutex) != 0)
    {
      return FAILURE;
    }
  }
  else
  if (event->state == FALSE)
  {
    return FAILURE;
  }
  else
  {
    event->state = NONE;
  }
  
  if (pthread_mutex_unlock(&event->mutex) != 0)
  {
    return FAILURE;
  }
#endif

  return SUCCESS;
}

/***********************************************************************
 * Function: SE_XEventSignal
 * Purpose: Sets an event to signalled. A thread waiting on this event
 *                               will be unblocked and run. If more than one thread is 
 *                               waiting the O/S chooses one.
 * Parameters: Event *, a pointer to Event struct. Defined in 
 *                                       Event.h. 
 * Returns: int, EVENT_SUCCESS for successful signal, 
 *                               EVENT_FAILURE otherwise.
 ***********************************************************************/
int SE_XEventSignal(SE_XEvent *event)
{
#ifdef WIN32
  BOOL signalled;
        
  signalled = SetEvent(event->handle);
  
  if (signalled == FALSE) 
  {
    return SE_XEVENT_ERROR_SIGNAL;
  }
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  if (pthread_mutex_lock(&event->mutex) != 0)
  {
    return FAILURE;
  }

  if (event->state == NONE)
  {
    event->state = TRUE;
  }
  else
  if (event->state == FALSE)
  {
    event->state = NONE;

    if (pthread_cond_signal(&event->cond) != 0)
    {
      return FAILURE;
    }
  }
  else
  {
    return FAILURE;
  }
  
  if (pthread_mutex_unlock(&event->mutex) != 0)
  {
    return FAILURE;
  }
#endif

  return SUCCESS;
}

/***********************************************************************
 * Function: SE_XEventDelete
 * Purpose: Notifies the O/S that one less thread is using the 
 *                               event. Once the event has no more referencing threads
 *                               the O/S will deallocate resources for the event.
 * Parameters: Event *, a pointer to Event struct. Defined in 
 *                                       Event.h. 
 * Returns: int, EVENT_SUCCESS for successful delete, 
 *                               EVENT_FAILURE otherwise.
 ***********************************************************************/
int SE_XEventDelete(SE_XEvent *event)
{
#ifdef WIN32
    BOOL closed;
   
    /* decrement the number of references to kernel object, 
    *  if this is zero the Event kernel object is deleted. */
    
    closed = CloseHandle(event->handle); 

    if (! closed)
    {
        return SE_XEVENT_ERROR_DELETE;
    } 
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  int okay;

  if ((okay = pthread_cond_destroy(&event->cond)) != 0)
  {
    return FAILURE;
  }

  if ((okay = pthread_mutex_destroy(&event->mutex)) != 0)
  {
    return FAILURE;
  }
#endif

    return SUCCESS;
}

/***********************************************************************
 * EOF
 ***********************************************************************/
