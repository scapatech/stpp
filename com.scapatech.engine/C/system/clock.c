/***********************************************************************
 * Copyright (C) Scapa Technologies Limited 1998, 1999
 *
 * File: Event.c
 * Component: ScaPA Engine, Event interface SOURCE FILE
 * Overview: The following code provides a simple clock interface,
 *                               refer to Clock.h for definitions of Clock struct and return
 *                               types. Note that the Clock struct is explicitly allocated
 *                               by user.
 * Author: Ian Johns, Lyndon J. Clarke
 * Revisions: Initial version 17th July 1998
 *            19th August 1998 LJC Change to use GetTickCount() as 
 *            recommened by on-line help
 *            1999/11/08 Namespace overhaul
 *
 ***********************************************************************/

#include "system.h"

/***********************************************************************
 * Function: ClockMillis
 * Purpose: return milliseconds since arbitrary start point
 * Parameters: 
 * Returns:
 ***********************************************************************/



static int ClockMillis(SE_XINT64 *d)
{
#ifdef WIN32

  GetSystemTimeAsFileTime((LPFILETIME)d);

  (*d) = (((*d) + 5000) / 10000);
#endif
#if defined(SOLARIS) || defined(LINUX) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386) 
  struct timeval tv;

  if (gettimeofday(&tv, NULL) < 0)
  {
    return SE_XCLOCK_ERROR_UNKNOWN;
  }

  *d = (tv.tv_sec * 1000) + ((tv.tv_usec + 500) / 1000);
//  (*d) = ((((SE_XINT64)(tv.tv_sec) * 1000) + (((SE_XINT64)(tv.tv_usec) + 500) / 1000)));
  
#endif

  return SUCCESS;
}

int SE_XClockMillis(SE_XINT64 *d) {

#ifdef WIN32
  LARGE_INTEGER time;
  FILETIME ftime;
  LPFILETIME fileTime = &ftime;

  GetSystemTimeAsFileTime(fileTime);

//  (*d) = (((*d) + 5000) / 10000);

  time.LowPart = fileTime->dwLowDateTime; time.HighPart = fileTime->dwHighDateTime;
  *d = (time.QuadPart / 10000L) - 11644473600000L;

#else

  struct timeb t;
  ftime(&t);
  *d = (SE_XINT64(t.time))*1000 + t.millitm;

#endif

  return SUCCESS;
}

/***********************************************************************
 * Function: SC_ClockCreate
 * Purpose: Initialises Clock struct with the time of the call. This
 *                               is when the clock was created.
 * Parameters: Clock *, a pointer to a Clock struct.
 * Returns: int, CLOCK_SUCCESS as the routine cannot fail.
 ***********************************************************************/

int SE_XClockCreate(SE_XClock *clock)
{
  int okay;

  if ((okay = ClockMillis(&clock->initial)) != SUCCESS)
  {
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SE_XClockDelete
 * Purpose: Invalidates the clock struct.
 * Parameters: Clock *, a pointer to a Clock struct.
 * Returns: int, CLOCK_SUCCESS as the routine cannot fail.
 ***********************************************************************/

int SE_XClockDelete(SE_XClock *clock)
{
  return SUCCESS;
}

/***********************************************************************
 * Function: ClockAdjust
 * Purpose: Adjusts clock initial
 * Parameters: Clock *, a pointer to a Clock struct.
 * Returns: int, CLOCK_SUCCESS as the routine cannot fail.
 ***********************************************************************/

int SE_XClockAdjust(SE_XClock *clock, SE_XINT64 adj)
{
  clock->initial = clock->initial + adj;

  return SUCCESS;
}

/***********************************************************************
 * Function: ClockRead
 * Purpose: Returns the number of clock ticks in ticks that have 
 *          passed since creation (modulo adjustment).
 * Parameters: Clock *, a pointer to a Clock struct.
 * Returns: int, CLOCK_SUCCESS, function cannot fail.
 ***********************************************************************/

int SE_XClockRead(SE_XClock *clock, SE_XINT64 *ticks)
{
  int okay;
  SE_XINT64 current;

  if ((okay = ClockMillis(&current)) != SUCCESS)
  {
    return okay;
  }

  *ticks = current - clock->initial;
  
  return SUCCESS;
}

/***********************************************************************
 * Function: SE_XClockWait
 * Purpose: suspend calling thread until (at least) until on the clock
 * Parameters: Clock *, a pointer to a Clock struct.
 * Returns: int, CLOCK_SUCCESS, function cannot fail.
 ***********************************************************************/

int SE_XClockWait(SE_XClock *clock, SE_XINT64 until)
{
  int okay;
  SE_XINT64 current;

  if ((okay = ClockMillis(&current)) != SUCCESS)
  {
    return okay;
  }

  current = current - clock->initial;

  if (until > current)
  {
      long period = (long) (until - current);

#ifdef SE_XCLOCK_PRECISION
      long doirep = period % (SE_XCLOCK_PRECISION);

      period = period - doirep;

      if ((long)(SE_XRandomUniform() * (SE_XCLOCK_PRECISION)) < doirep)
      {
          period = period + (SE_XCLOCK_PRECISION);
      }
#endif

#ifdef WIN32
    (void)Sleep(period * 1);
#endif
#if defined(SOLARIS) || defined(LINUX) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
    (void)usleep(period * 1000);
#endif
  }

  return SUCCESS;
}

/***********************************************************************
 * EOF
 ***********************************************************************/
