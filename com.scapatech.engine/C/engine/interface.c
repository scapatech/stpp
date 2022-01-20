/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of component interface
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1998/11/09 LJC
 *
 ***********************************************************************/

#include "engine.h"

/***********************************************************************
 * Function: InterfaceNative
 * Purpose:  Convert data type from neutral to native
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static void InterfaceNative(Interface *xif, SE_BYTE *data, SE_INT type)
{
  switch (type)
  {
  case SE_BYTE_T:
    break;
  case SE_SHORT_T:
    SE_XDTShortToNative(data);
    break;
  case SE_INT_T:
    SE_XDTIntToNative(data);
    break;
  case SE_LONG_T:
    SE_XDTLongToNative(data);
    break;
  case SE_FLOAT_T:
    SE_XDTFloatToNative(data);
    break;
  case SE_DOUBLE_T:
    SE_XDTDoubleToNative(data);
    break;
  case SE_STRING_T:
    SE_XDTStringToNative(data);
    break;
  default:
    break;
  }
}

/***********************************************************************
 * Function: InterfaceNeutral
 * Purpose:  Convert data type from native to neutral
 * Parameters: <list of SE_XDT, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static void InterfaceNeutral(Interface *xif, SE_BYTE *data, SE_INT type)
{
  switch (type)
  {
  case SE_BYTE_T:
    break;
  case SE_SHORT_T:
    SE_XDTShortToNeutral(data);
    break;
  case SE_INT_T:
    SE_XDTIntToNeutral(data);
    break;
  case SE_LONG_T:
    SE_XDTLongToNeutral(data);
    break;
  case SE_FLOAT_T:
    SE_XDTFloatToNeutral(data);
    break;
  case SE_DOUBLE_T:
    SE_XDTDoubleToNeutral(data);
    break;
  case SE_STRING_T:
    SE_XDTStringToNeutral(data);
    break;
  default:
    break;
  }
}

/***********************************************************************
 * Function: InterfacePrintf
 * Purpose:  printf like print message to engine console
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static void InterfacePrintf(Interface *xif, char *format, ...)
{
  va_list ap;
  va_start(ap, format);

  if (xif->xpt)
  {
      int okay = SimulaterVPrintf(xif->xpt, format, ap);

      if (okay != SUCCESS)
      {
        SE_XLoggerVPrintf(format, ap);
      }
  }
  else
  {
    SE_XLoggerVPrintf(format, ap);
  }

  va_end(ap);
}

/***********************************************************************
 * Function: InterfaceVPrintf
 * Purpose:  printf like print message to engine console
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static void InterfaceVPrintf(Interface *xif, char *format, va_list ap)
{
  if (xif->xpt)
  {
      int okay = SimulaterVPrintf(xif->xpt, format, ap);

      if (okay != SUCCESS)
      {
        SE_XLoggerVPrintf(format, ap);
      }
  }
  else
  {
    SE_XLoggerVPrintf(format, ap);
  }
}

/***********************************************************************
 * Function: InterfaceFinder
 * Purpose:  find identifier of program object by type and name
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT InterfaceFinder(Interface *xif, SE_INT type, char *name, SE_INT *identifier)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterFinder(xif->xpt, type, name, identifier);
}

/***********************************************************************
 * Function: InterfaceIdentifier
 * Purpose:  Provides identifier (spawn index) of agent
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static void InterfaceIdentifier(Interface *xif, SE_INT *identifier)
{
  *identifier = (SE_INT)(-1);

  if (xif->xpt)
  {
    *identifier = (SE_INT)((Simulater *)xif->xpt)->agent.index;
  }
}


/***********************************************************************
 * Function: InterfaceTimerRead
 * Purpose:  Reads the agent timer
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceTimerRead(Interface *xif, SE_LONG *value)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterTimerRead(xif->xpt, value);
}

/***********************************************************************
 * Function: InterfaceTimerWait
 * Purpose:  Waits for the agent timer
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceTimerWait(Interface *xif, SE_LONG value)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterTimerWait(xif->xpt, value);
}

/***********************************************************************
 * Function: InterfaceProcedure
 * Purpose:  Calls an instance of a procedure
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceProcedure(Interface *xif, SE_INT procedure, SE_INT nargument, SE_REFERENCE *arguments, SE_INT *result)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterProcedure(xif->xpt, procedure, nargument, arguments, result);
}

/***********************************************************************
 * Function: InterfaceSymbol
 * Purpose:  Returns type (string) and value of symbol
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceSymbol(Interface *xif, SE_INT identifier, SE_REFERENCE *value)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterSymbol(xif->xpt, identifier, value);
}

/***********************************************************************
 * Function: InterfaceConstant
 * Purpose:  Returns type and value of constant
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceConstant(Interface *xif, SE_INT identifier, SE_REFERENCE *value)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterConstant(xif->xpt, identifier, value);
}

/***********************************************************************
 * Function: InterfaceSpawn
 * Purpose:  Creates a spawn object, starts agents
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceSpawn(Interface *xif, SE_INT symbol, SE_INT flags, SE_INT cluster_count, SE_REFERENCE *clusters, SE_INT procedure, SE_INT nargument, SE_REFERENCE *arguments, SE_SPAWN *spawn)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterSpawn(xif->xpt, symbol, flags, cluster_count, clusters, procedure, nargument, arguments, spawn);
}

/***********************************************************************
 * Function: InterfaceAwait
 * Purpose:  Deletes a spawn object, awaits agents
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceAwait(Interface *xif, SE_SPAWN spawn)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterAwait(xif->xpt, spawn);
}

/***********************************************************************
 * Function: InterfaceSemaphoreCreate
 * Purpose:  Creates a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceSemaphoreCreate(Interface *xif, SE_INT symbol, SE_INT flags, SE_SEMAPHORE *semaphore)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterSemaphoreCreate(xif->xpt, symbol, flags, semaphore);
}

/***********************************************************************
 * Function: InterfaceSemaphoreAttach
 * Purpose:  Attaches a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceSemaphoreAttach(Interface *xif, SE_SEMAPHORE semaphore)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterSemaphoreAttach(xif->xpt, semaphore);
}

/***********************************************************************
 * Function: InterfaceSemaphoreDetach
 * Purpose:  Detaches a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceSemaphoreDetach(Interface *xif, SE_SEMAPHORE semaphore)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterSemaphoreDetach(xif->xpt, semaphore);
}

/***********************************************************************
 * Function: InterfaceSemaphoreDelete
 * Purpose:  Deletes a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceSemaphoreDelete(Interface *xif, SE_SEMAPHORE semaphore)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterSemaphoreDelete(xif->xpt, semaphore);
}

/***********************************************************************
 * Function: InterfaceSemaphoreSignal
 * Purpose:  Signals a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceSemaphoreSignal(Interface *xif, SE_SEMAPHORE semaphore, SE_INT count)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterSemaphoreSignal(xif->xpt, semaphore, count);
}

/***********************************************************************
 * Function: InterfaceSemaphoreWait
 * Purpose:  Waits a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceSemaphoreWait(Interface *xif, SE_SEMAPHORE semaphore, SE_INT count)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterSemaphoreWait(xif->xpt, semaphore, count);
}

/***********************************************************************
 * Function: InterfaceVariableCreate
 * Purpose:  Creates a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceVariableCreate(Interface *xif, SE_INT symbol, SE_INT flags, SE_VARIABLE *variable)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterVariableCreate(xif->xpt, symbol, flags, variable);
}

/***********************************************************************
 * Function: InterfaceVariableAttach
 * Purpose:  Attaches a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceVariableAttach(Interface *xif, SE_VARIABLE variable)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterVariableAttach(xif->xpt, variable);
}

/***********************************************************************
 * Function: InterfaceVariableDetach
 * Purpose:  Detaches a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceVariableDetach(Interface *xif, SE_VARIABLE variable)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterVariableDetach(xif->xpt, variable);
}

/***********************************************************************
 * Function: InterfaceVariableDelete
 * Purpose:  Deletes a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceVariableDelete(Interface *xif, SE_VARIABLE variable)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterVariableDelete(xif->xpt, variable);
}

/***********************************************************************
 * Function: InterfaceVariableStore
 * Purpose:  Stores a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceVariableStore(Interface *xif, SE_VARIABLE variable, SE_REFERENCE *value)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterVariableStore(xif->xpt, variable, value);
}

/***********************************************************************
 * Function: InterfaceSemaphoreStore
 * Purpose:  Stores a semaphore count
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceSemaphoreStore(Interface *xif, SE_SEMAPHORE semaphore, SE_REFERENCE *value)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterSemaphoreStore(xif->xpt, semaphore, value);
}

/***********************************************************************
 * Function: InterfaceVariableFetch
 * Purpose:  Fetches a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceVariableFetch(Interface *xif, SE_VARIABLE variable, SE_REFERENCE *value)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterVariableFetch(xif->xpt, variable, value);
}

/***********************************************************************
 * Function: InterfaceVariableFetchAdd
 * Purpose:  Fetches a variable and adds a value to it
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceVariableFetchAdd(Interface *xif, SE_VARIABLE variable, SE_REFERENCE *value, SE_REFERENCE *addvalue)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterVariableFetchAdd(xif->xpt, variable, value, addvalue);
}

/***********************************************************************
 * Function: InterfaceSemaphoreFetch
 * Purpose:  Fetches a semaphore count
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceSemaphoreFetch(Interface *xif, SE_SEMAPHORE semaphore, SE_REFERENCE *value)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterSemaphoreFetch(xif->xpt, semaphore, value);
}

/***********************************************************************
 * Function: InterfaceMemoryAlloc
 * Purpose:  (will be) thread safe malloc
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceMemoryAlloc(Interface *xif, SE_INT n, SE_OPAQUE *p)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterMemoryAlloc(xif->xpt, n, p);
}

/***********************************************************************
 * Function: InterfaceMemoryFree
 * Purpose:  (will be) thread safe free
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceMemoryFree(Interface *xif, SE_OPAQUE *p)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterMemoryFree(xif->xpt, p);
}

/***********************************************************************
 * Function: InterfaceMemoryFree
 * Purpose:  (will be) thread safe random generator(s)
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceRandom(Interface *xif, SE_INT flags, SE_DOUBLE *x)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  switch (flags)
  {
  case SE_RANDOM_UNIFORM:
    return SimulaterRandomUniform(xif->xpt, x);
  case SE_RANDOM_NORMAL:
    return SimulaterRandomNormal(xif->xpt, x);
  default:
    return SE_ERROR_INTERFACE_INVALID_RANDOM;
  }
}

/***********************************************************************
 * Function: InterfaceTrace
 * Purpose:  trace or profile record
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceTrace(Interface *xif, SE_INT nvalue, SE_REFERENCE *values)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterTrace(xif->xpt, nvalue, values);
}

/***********************************************************************
 * Function: InterfaceTraceh
 * Purpose:  trace or profile record
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceTraceh(Interface *xif, SE_INT nvalue, SE_REFERENCE *values)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterTraceh(xif->xpt, nvalue, values);
}

/***********************************************************************
 * Function: InterfaceManifest
 * Purpose:  lookup program manifest
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceManifest(Interface *xif, SE_INT identifier, SE_REFERENCE *value)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterManifest(xif->xpt, identifier, value);
}

/***********************************************************************
 * Function: InterfaceManifest
 * Purpose:  lookup program manifest
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

static SE_INT InterfaceIPAddrFromPool(Interface *xif, SE_INT *ipaddr)
{
  if (xif->xpt == NULL)
  {
    return SE_ERROR_INTERFACE_INVALID_HANDLE;
  }

  return SimulaterIPAddrFromPool(xif->xpt, ipaddr);
}

/***********************************************************************
 * Function: InterfaceSetup
 * Purpose:  setup an xhandle
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

void InterfaceSetup(Interface *xif, SE_POINTER xpt)
{
  xif->xpt = xpt;

  xif->Native = InterfaceNative;
  xif->Neutral = InterfaceNeutral;
  xif->Printf = InterfacePrintf;
  xif->VPrintf = InterfaceVPrintf;
  xif->Identifier = InterfaceIdentifier;
  xif->Finder = InterfaceFinder;

  xif->Symbol = InterfaceSymbol;
  xif->Constant = InterfaceConstant;
  xif->Manifest = InterfaceManifest;
  xif->Procedure = InterfaceProcedure;
  xif->Spawn = InterfaceSpawn;
  xif->Await = InterfaceAwait;
  xif->SemaphoreCreate = InterfaceSemaphoreCreate;
  xif->SemaphoreAttach = InterfaceSemaphoreAttach;
  xif->SemaphoreDetach = InterfaceSemaphoreDetach;
  xif->SemaphoreDelete = InterfaceSemaphoreDelete;
  xif->SemaphoreSignal = InterfaceSemaphoreSignal;
  xif->SemaphoreWait = InterfaceSemaphoreWait;
  xif->SemaphoreFetch = InterfaceSemaphoreFetch;
  xif->SemaphoreStore = InterfaceSemaphoreStore;
  xif->VariableCreate = InterfaceVariableCreate;
  xif->VariableAttach = InterfaceVariableAttach;
  xif->VariableDetach = InterfaceVariableDetach;
  xif->VariableDelete = InterfaceVariableDelete;
  xif->VariableStore = InterfaceVariableStore;
  xif->VariableFetch = InterfaceVariableFetch;
  xif->VariableFetchAdd = InterfaceVariableFetchAdd;
  xif->TimerRead = InterfaceTimerRead;
  xif->TimerWait = InterfaceTimerWait;
  xif->MemoryAlloc = InterfaceMemoryAlloc;
  xif->MemoryFree = InterfaceMemoryFree;
  xif->Trace = InterfaceTrace;
  xif->Traceh = InterfaceTraceh;
  xif->Random = InterfaceRandom;

  xif->IPAddrFromPool = InterfaceIPAddrFromPool;
}

/***********************************************************************
 * EOF
 ***********************************************************************/
