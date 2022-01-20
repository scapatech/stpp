/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1999
 * File: Synchronise.c
 * Component: 
 *
 * Author: Lyndon J. Clarke
 * Revisions: Initial version February 2, 1998
 *            
 *
 ***********************************************************************/

#include "engine.h"

/***********************************************************************
 * Function: SynchroniseClient
 * Purpose:
 * Parameters:
 * Returns: 
 ***********************************************************************/

int SynchroniseClient(SE_XClock *clock, SE_XChannel *channel)
{
  SE_XINT64 temp, temp2, tclient, tserver, adjust;
  int i, okay;

  for (i = 0; i < 2; i++)
  {
    (void) SE_XClockRead(clock, &temp);

    SE_XDTLongToNeutral(&temp);

    if ((okay = SE_XChannelSend(channel, &temp, sizeof(SE_XINT64))) != SUCCESS)
    {
      return okay;
    }

    SE_XDTLongToNative(&temp);

    if ((okay = SE_XChannelRecv(channel, &tserver, sizeof(SE_XINT64))) != SUCCESS)
    {
      return okay;
    }

    SE_XDTLongToNative(&tserver);
    
    (void) SE_XClockRead(clock, &temp2);

    tclient = temp + (temp2 - temp) / 2;
    adjust  = tclient - tserver;

  }

  (void) SE_XClockAdjust(clock, adjust);

  return SUCCESS;
}

/***********************************************************************
 * Function: SynchroniseServer
 * Purpose:
 * Parameters:
 * Returns: 
 ***********************************************************************/

int SynchroniseServer(SE_XClock *clock, SE_XChannel *channel)
{
  SE_XINT64 temp, tserver;
  int i, okay;

  for (i = 0; i < 2; i++)
  {
    if ((okay = SE_XChannelRecv(channel, &temp, sizeof(SE_XINT64))) != SUCCESS)
    {
      return okay;
    }
    
    SE_XDTLongToNative(&temp);

    (void) SE_XClockRead(clock, &tserver);

    SE_XDTLongToNeutral(&tserver);

    if ((okay = SE_XChannelSend(channel, &tserver, sizeof(SE_XINT64))) != SUCCESS)
    {
      return okay;
    }
    
    SE_XDTLongToNative(&tserver);
  }

  return SUCCESS;
}
