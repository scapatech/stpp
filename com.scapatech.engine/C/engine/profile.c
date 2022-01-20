/***********************************************************************
 * Copyright (C) ScaPA Technologies Limited 2001
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of profile
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 2001/08/24 LJC Outline Implementation
 *
 ***********************************************************************/

#include "engine.h"

/***********************************************************************
 * Function: ProfileStartup
 * Purpose: startup the profile, call before other profile functions
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProfileStartup(Profile *self)
{
  if ((self->profile = tmpfile()) == (FILE *)NULL)
  {
    DEBUGF(("Cannot open temp file\n"));
	
    return SE_ERROR_PROFILE_TMPFILE_CANNOT_OPEN;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ProfileCleanup
 * Purpose: cleanup profile, call after other profile functions
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProfileCleanup(Profile *self)
{
  fclose(self->profile);

  return SUCCESS;
}

/***********************************************************************
 * Function: ProfileRecord
 * Purpose: internal profile function to write profile record header
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProfileRecord(Profile *self, SE_INT tag, SE_INT len, SE_LONG tik)
{
  Trace trace;

  trace.len = len;
  trace.tag = tag;
  trace.tik = tik;

  SE_XDTIntToNeutral(&trace.len);
  SE_XDTIntToNeutral(&trace.tag);
  SE_XDTLongToNeutral(&trace.tik);

  fwrite((void *)&trace, sizeof(Trace), 1, self->profile); 

  return SUCCESS;
}

/***********************************************************************
 * Function: ProfileInitialise
 * Purpose: write initialise profile record
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProfileInitialise(Profile *self, SE_LONG stamp, SE_INT ident)
{
  int okay;
  SE_INT n_ident;

  if ((okay = ProfileRecord(self, TRACE_INITIALISE, sizeof(SE_INT), stamp)) != SUCCESS)
  {
    DEBUGF(("ProfileRecord failed [%X]\n", okay));
    return okay;
  }

  n_ident = ident;
  SE_XDTIntToNeutral(&n_ident);

  fwrite((void *)&n_ident, sizeof(unsigned), 1, self->profile);

  return SUCCESS;
}

/***********************************************************************
 * Function: ProfileFinalise
 * Purpose: write finalise profile record
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProfileFinalise(Profile *self, SE_LONG stamp)
{
  int okay;

  if ((okay = ProfileRecord(self, TRACE_FINALISE, 0, stamp)) != SUCCESS)
  {
    DEBUGF(("ProfileRecord failed [%X]\n", okay));
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ProfileSpawn
 * Purpose: write spawn (group create) profile record
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProfileSpawn(Profile *self, SE_LONG stamp, SE_INT ident, SE_INT owner, SE_INT symbol)
{
  int okay;
  SE_INT n_ident,n_owner,n_symbol;

  if ((okay = ProfileRecord(self, TRACE_SPAWN, 3 * sizeof(SE_INT), stamp)) != SUCCESS)
  {
    DEBUGF(("ProfileRecord failed [%X]\n", okay));
    return okay;
  }
  
  n_ident = ident;
  n_owner = owner;
  n_symbol = symbol;
  
  SE_XDTIntToNeutral(&n_ident);
  SE_XDTIntToNeutral(&n_owner);
  SE_XDTIntToNeutral(&n_symbol);

  fwrite((void *)&n_ident, sizeof(SE_INT), 1, self->profile);
  fwrite((void *)&n_owner, sizeof(SE_INT), 1, self->profile);
  fwrite((void *)&n_symbol, sizeof(SE_INT), 1, self->profile);

  return SUCCESS;
}

/***********************************************************************
 * Function: ProfileAwait
 * Purpose: write await (group delete) profile record
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProfileAwait(Profile *self, SE_LONG stamp, SE_INT ident)
{
  int okay;
  SE_INT n_ident;

  if ((okay = ProfileRecord(self, TRACE_AWAIT, sizeof(SE_INT), stamp)) != SUCCESS)
  {
    DEBUGF(("ProfileRecord failed [%X]\n", okay));
    return okay;
  }

  n_ident = ident;
  SE_XDTIntToNeutral(&n_ident);

  fwrite((void *)&n_ident, sizeof(SE_INT), 1, self->profile);

  return SUCCESS;
}

/***********************************************************************
 * Function: ProfileStart
 * Purpose: write start (agent create) profile record
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProfileStart(Profile *self, SE_LONG stamp, SE_INT ident, SE_INT owner, SE_INT symbol)
{
  int okay;
  SE_INT n_ident, n_owner, n_symbol;

  if ((okay = ProfileRecord(self, TRACE_START, 3 * sizeof(SE_INT), stamp)) != SUCCESS)
  {
    DEBUGF(("ProfileRecord failed [%X]\n", okay));
    return okay;
  }

  n_ident = ident;
  n_owner = owner;
  n_symbol = symbol;
  
  SE_XDTIntToNeutral(&n_ident);
  SE_XDTIntToNeutral(&n_owner);
  SE_XDTIntToNeutral(&n_symbol);
  
  fwrite((void *)&n_ident, sizeof(SE_INT), 1, self->profile);
  fwrite((void *)&n_owner, sizeof(SE_INT), 1, self->profile);
  fwrite((void *)&n_symbol, sizeof(SE_INT), 1, self->profile);

  return SUCCESS;
}

/***********************************************************************
 * Function: ProfileExits
 * Purpose: write exits (agent delete) profile record
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProfileExits(Profile *self, SE_LONG stamp, SE_INT ident)
{
  int okay;
  SE_INT n_ident;

  if ((okay = ProfileRecord(self, TRACE_EXITS, sizeof(SE_INT), stamp)) != SUCCESS)
  {
    DEBUGF(("ProfileRecord failed [%X]\n", okay));
    return okay;
  }

  n_ident = ident;
  
  SE_XDTIntToNeutral(&n_ident);

  fwrite((void *)&n_ident, sizeof(SE_INT), 1, self->profile);

  return SUCCESS;
}

/***********************************************************************
 * Function: ProfileCreateVariable
 * Purpose: write variable create profile record
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProfileCreateVariable(Profile *self, SE_LONG stamp, SE_INT ident, SE_INT owner, SE_INT symbol)
{
  int okay;
  SE_INT n_ident, n_owner, n_symbol;

  if ((okay = ProfileRecord(self, TRACE_CREATE_VARIABLE, 3 * sizeof(SE_INT), stamp)) != SUCCESS)
  {
    DEBUGF(("ProfileRecord failed [%X]\n", okay));
    return okay;
  }

  n_ident = ident;
  n_owner = owner;
  n_symbol = symbol;

  SE_XDTIntToNeutral(&n_ident);
  SE_XDTIntToNeutral(&n_owner);
  SE_XDTIntToNeutral(&n_symbol);
    
  fwrite((void *)&n_ident, sizeof(SE_INT), 1, self->profile);
  fwrite((void *)&n_owner, sizeof(SE_INT), 1, self->profile);
  fwrite((void *)&n_symbol, sizeof(SE_INT), 1, self->profile);

  return SUCCESS;
}

/***********************************************************************
 * Function: ProfileDeleteVariable
 * Purpose: write variable delete profile record
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProfileDeleteVariable(Profile *self, SE_LONG stamp, SE_INT ident)
{
  int okay;
  SE_INT n_ident;

  if ((okay = ProfileRecord(self, TRACE_DELETE_VARIABLE, sizeof(SE_INT), stamp)) != SUCCESS)
  {
    DEBUGF(("ProfileRecord failed [%X]\n", okay));
    return okay;
  }

  n_ident = ident;

  SE_XDTIntToNeutral(&n_ident);

  fwrite((void *)&n_ident, sizeof(SE_INT), 1, self->profile);

  return SUCCESS;
}

/***********************************************************************
 * Function: ProfileCreateSemaphore
 * Purpose: write semaphore create profile record
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProfileCreateSemaphore(Profile *self, SE_LONG stamp, SE_INT ident, SE_INT owner, SE_INT symbol)
{
  int okay;
  SE_INT n_ident, n_owner, n_symbol;

  if ((okay = ProfileRecord(self, TRACE_CREATE_SEMAPHORE, 3 * sizeof(SE_INT), stamp)) != SUCCESS)
  {
    DEBUGF(("ProfileRecord failed [%X]\n", okay));
    return okay;
  }

  n_ident = ident;
  n_owner = owner;
  n_symbol = symbol;

  SE_XDTIntToNeutral(&n_ident);
  SE_XDTIntToNeutral(&n_owner);
  SE_XDTIntToNeutral(&n_symbol);

  fwrite((void *)&n_ident, sizeof(SE_INT), 1, self->profile);
  fwrite((void *)&n_owner, sizeof(SE_INT), 1, self->profile);
  fwrite((void *)&n_symbol, sizeof(SE_INT), 1, self->profile);

  return SUCCESS;
}

/***********************************************************************
 * Function: ProfileDeleteSemaphore
 * Purpose: write semaphore delete profile record
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProfileDeleteSemaphore(Profile *self, SE_LONG stamp, SE_INT ident)
{
  int okay;
  SE_INT n_ident;

  if ((okay = ProfileRecord(self, TRACE_DELETE_SEMAPHORE, sizeof(SE_INT), stamp)) != SUCCESS)
  {
    DEBUGF(("ProfileRecord failed [%X]\n", okay));
    return okay;
  }

  n_ident = ident;

  SE_XDTIntToNeutral(&n_ident);

  fwrite((void *)&n_ident, sizeof(SE_INT), 1, self->profile);

  return SUCCESS;
}

/***********************************************************************
 * Function: ProfileUserdefined
 * Purpose: write user defined profile record
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProfileUserdefined(Profile *self, SE_LONG stamp, SE_INT agent, SE_INT size, SE_XBYTE *data)
{
  int okay;
  SE_INT n_agent, n_size;

  if ((okay = ProfileRecord(self, TRACE_USERDEFINED, (SE_XUINT32)(2 * sizeof(SE_INT) + size * sizeof(SE_BYTE)), stamp)) != SUCCESS)
  {
    DEBUGF(("ProfileRecord failed [%X]\n", okay));
    return okay;
  }

  n_agent = agent;
  n_size = size;

  SE_XDTIntToNeutral(&n_agent);
  SE_XDTIntToNeutral(&n_size);

  fwrite((void *)&n_agent, sizeof(unsigned), 1, self->profile);
  fwrite((void *)&n_size, sizeof(unsigned), 1, self->profile);
  fwrite((void *)data, sizeof(SE_XBYTE), size, self->profile); 

  return SUCCESS;
}

/***********************************************************************
 * Function: ProfileUsermessage
 * Purpose: write user message profile record
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProfileUsermessage(Profile *self, SE_LONG stamp, SE_INT agent, SE_INT size, SE_XBYTE *data)
{
  int okay;
  SE_INT n_agent, n_size;

  if ((okay = ProfileRecord(self, TRACE_USERMESSAGE, (SE_XUINT32)(2 * sizeof(SE_INT) + size * sizeof(SE_BYTE)), stamp)) != SUCCESS)
  {
    DEBUGF(("ProfileRecord failed [%X]\n", okay));
    return okay;
  }

  n_agent = agent;
  n_size = size;
  
  SE_XDTIntToNeutral(&n_agent);
  SE_XDTIntToNeutral(&n_size);

  fwrite((void *)&n_agent, sizeof(unsigned), 1, self->profile);
  fwrite((void *)&n_size, sizeof(unsigned), 1, self->profile);

  if (size > 0)
  {
    fwrite((void *)data, sizeof(SE_XBYTE), size, self->profile); 
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ProfileMerge
 * Purpose: merge together parts of profile
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProfileMerge(Profile *self, SE_XChannel *parent, SE_INT n_children, SE_XChannel **children)
{
  int okay;
  SE_XBYTE buffer[TRACE_BUFFER_LIMIT];
  SE_XINT tmpint;
  SE_XLONG tmplong, tmplong2;

  if (n_children != 0)
  {
    int i, j, n;
    Trace *trace;

    if ((okay = SE_XMemoryAlloc(sizeof(Trace) * n_children, (void*)(&trace))) != SUCCESS)
    {
      DEBUGF(("Out of memory\n"));
      return okay;
    }

    for (n = 0, i = 0; i < (int) n_children; i++)
    {
      if (children[i])
      {
        if ((okay = SE_XChannelRecv(children[i], &trace[i], sizeof(Trace))) != SUCCESS)
        {
          DEBUGF(("ChannelRecv failed [%X]\n", okay));
          return okay;
        }

        n++;
      }
    }

    while (n > 0)
    {
      for (j = NONE, i = 0; i < (int) n_children; i++)
      {
        if (children[i])
        {
          tmplong = trace[i].tik;
          tmplong2 = trace[j].tik;
          SE_XDTLongToNative(&tmplong);
          SE_XDTLongToNative(&tmplong2);
          if ((j == NONE) || ((tmplong != NONE) && (tmplong < tmplong2)))
//          if ((j == NONE) || ((trace[i].tik != NONE) && (trace[i].tik < trace[j].tik)))
          {
            j = i;
          }
        }
      }

      if (fwrite(&trace[j], sizeof(Trace), 1, self->profile) != 1)
      {
        DEBUGF(("Error writing trace record head\n"));
        return SE_ERROR_PROFILE_TMPFILE_CANNOT_WRITE;
      }

tmpint = trace[j].len;
SE_XDTIntToNative(&tmpint);

      if (tmpint > 0)
//      if (trace[j].len > 0)
      {
        if ((okay = SE_XChannelRecv(children[j], buffer, tmpint)) != SUCCESS)
//        if ((okay = SE_XChannelRecv(children[j], buffer, trace[j].len)) != SUCCESS)
        {
          DEBUGF(("ChannelRecv failed [%X]\n", okay));
          return okay;
        }

        if (fwrite(buffer, sizeof(SE_XBYTE), tmpint, self->profile) != (unsigned)tmpint)
//        if (fwrite(buffer, sizeof(SE_XBYTE), trace[j].len, self->profile) != trace[j].len)
        {
          DEBUGF(("Error writing trace record data\n"));
          return SE_ERROR_PROFILE_TMPFILE_CANNOT_WRITE;
        }
      }

tmpint = trace[j].tag;
SE_XDTIntToNative(&tmpint);
      if (tmpint != TRACE_FINALISE)
//      if (trace[j].tag != TRACE_FINALISE)
      {
        if ((okay = SE_XChannelRecv(children[j], &trace[j], sizeof(Trace))) != SUCCESS)
        {
          DEBUGF(("ChannelRecv failed [%X]\n", okay));
          return okay;
        }
      }
      else
      {
        trace[j].tik = NONE;
SE_XDTLongToNeutral(&trace[j].tik);
        n--;
      }
    }

    (void) SE_XMemoryFree((void*)(&trace));
  }
  else
  {
    Trace trace;

    fseek(self->profile, 0, SEEK_SET);

    for (;;)
    {
      if (fread(&trace, sizeof(Trace), 1, self->profile) != 1)
      {
        DEBUGF(("Error reading trace record head\n"));
        return SE_ERROR_PROFILE_TMPFILE_CANNOT_WRITE;
      }

      if ((okay = SE_XChannelSend(parent, &trace, sizeof(Trace))) != SUCCESS)
      {
        DEBUGF(("ChannelSend failed [%X]\n", okay));
        return okay;
      }

tmpint = trace.len;
SE_XDTIntToNative(&tmpint);
      if (tmpint > 0)
//      if (trace.len > 0)
      {
        if (fread(buffer, sizeof(SE_XBYTE), tmpint, self->profile) != (unsigned)tmpint)
//        if (fread(buffer, sizeof(SE_XBYTE), trace.len, self->profile) != trace.len)
        {
          DEBUGF(("Error reading trace record data\n"));
          return SE_ERROR_PROFILE_TMPFILE_CANNOT_READ;
        }

        if ((okay = SE_XChannelSend(parent, buffer, tmpint)) != SUCCESS)
//        if ((okay = SE_XChannelSend(parent, buffer, trace.len)) != SUCCESS)
        {
          DEBUGF(("ChannelSend failed [%X]\n", okay));
          return okay;
        }
      }

tmpint = trace.tag;
SE_XDTIntToNative(&tmpint);

      if (tmpint == TRACE_FINALISE)
//      if (trace.tag == TRACE_FINALISE)
      {
        break;
      }
    }
  }

  if (n_children != 0)
  {
    int nob, now, neutral_nob;

    if ((nob = ftell(self->profile)) < 0)
    {
      DEBUGF(("Error reading trace record data\n"));
      return SE_ERROR_PROFILE_TMPFILE_CANNOT_READ;
    }

    fseek(self->profile, 0, SEEK_SET);

    neutral_nob = nob;
    SE_XDTIntToNeutral(&neutral_nob);

    if ((okay = SE_XChannelSend(parent, &neutral_nob, sizeof(int))) != SUCCESS)
    {
      DEBUGF(("ChannelSend failed [%X]\n", okay));
      return okay;
    }   

    while (nob > 0)
    {
      now = nob;

      if (now > TRACE_BUFFER_LIMIT)
      {
        now = TRACE_BUFFER_LIMIT;
      }

      if (fread(buffer, sizeof(SE_XBYTE), now, self->profile) != (size_t)now)
      {
          DEBUGF(("Error reading trace record data\n"));
          return SE_ERROR_PROFILE_TMPFILE_CANNOT_READ;
      }

      if ((okay = SE_XChannelSend(parent, buffer, now)) != SUCCESS)
      {
        DEBUGF(("ChannelSend failed [%X]\n", okay));
        return okay;
      }   

      nob = nob - now;
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * EOF
 ***********************************************************************/
