/***********************************************************************
 * Copyright (C) Scapa Technologies Limited 1998, 1999
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of extension component interface
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1998/11/09 LJC
 *
 ***********************************************************************/

#include "engine.h"

/***********************************************************************
 * Function: SE_Native
 * Purpose:  Convert data type from neutral to native
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

void SE_Native(SE_HANDLE *handle, SE_REFERENCE *data)
{
  Interface *xif = (Interface *)handle;

  xif->Native(xif, data->pvalue, data->type);
}

/***********************************************************************
 * Function: SE_Neutral
 * Purpose:  Convert data type from nnative to neutral
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

void SE_Neutral(SE_HANDLE *handle, SE_REFERENCE *data)
{
  Interface *xif = (Interface *)handle;

  xif->Neutral(xif, data->pvalue, data->type);
}

/***********************************************************************
 * Function: SE_Printf
 * Purpose:  printf like print message to engine console
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

void SE_Printf(SE_HANDLE *handle, char *format, ...)
{
  Interface *xif = (Interface *)handle;
  va_list ap;

  if (handle == NULL) return;

  va_start(ap, format);

  xif->VPrintf(xif, format, ap);

  va_end(ap);
}

/***********************************************************************
 * Function: SE_VPrintf
 * Purpose:  printf like print message to engine console
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

void SE_VPrintf(SE_HANDLE *handle, char *format, va_list ap)
{
  Interface *xif = (Interface *)handle;

  xif->VPrintf(xif, format, ap);
}

/***********************************************************************
 * Function: SE_Identifier
 * Purpose:  Provides identifier (spawn index) of agent
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

void SE_Identifier(SE_HANDLE *handle, SE_INT *identifier)
{
  Interface *xif = (Interface *)handle;

  xif->Identifier(xif, identifier);
}


/***********************************************************************
 * Function: SE_TimerRead
 * Purpose:  Reads the agent timer
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_TimerRead(SE_HANDLE *handle, SE_LONG *value)
{
  Interface *xif = (Interface *)handle;

  return xif->TimerRead(xif, value);
}

/***********************************************************************
 * Function: SE_TimerWait
 * Purpose:  Waits for the agent timer
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_TimerWait(SE_HANDLE *handle, SE_LONG value)
{
  Interface *xif = (Interface *)handle;

  return xif->TimerWait(xif, value);
}

/***********************************************************************
 * Function: SE_Procedure
 * Purpose:  Calls an instance of a procedure
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_Procedure(SE_HANDLE *handle, SE_INT procedure, SE_INT nargument, SE_REFERENCE *arguments)
{
  Interface *xif = (Interface *)handle;
  SE_INT error, result;

  if ((error = xif->Procedure(xif, procedure, nargument, arguments, &result)) != 0)
  {
    return error;
  }

  return result;
}

/***********************************************************************
 * Function: SE_Finder
 * Purpose:  finds program object identifier by name
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_Finder(SE_HANDLE *handle, SE_INT type, char *name, SE_INT *identifier)
{
  Interface *xif = (Interface *)handle;

  return xif->Finder(xif, type, name, identifier);
}

/***********************************************************************
 * Function: SE_Symbol
 * Purpose:  Returns type (string) and value of symbol
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_Symbol(SE_HANDLE *handle, SE_INT identifier, SE_REFERENCE *value)
{
  Interface *xif = (Interface *)handle;

  return xif->Symbol(xif, identifier, value);
}

/***********************************************************************
 * Function: SE_Constant
 * Purpose:  Returns type and value of constant
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_Constant(SE_HANDLE *handle, SE_INT identifier, SE_REFERENCE *value)
{
  Interface *xif = (Interface *)handle;

  return xif->Constant(xif, identifier, value);
}

/***********************************************************************
 * Function: SE_Spawn
 * Purpose:  Creates a spawn object, starts agents
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_Spawn(SE_HANDLE *handle, SE_INT symbol, SE_INT flags, SE_INT cluster_count, SE_REFERENCE *clusters, SE_INT procedure, SE_INT nargument, SE_REFERENCE *arguments, SE_SPAWN *spawn)
{
  Interface *xif = (Interface *)handle;

  return xif->Spawn(xif, symbol, flags, cluster_count, clusters, procedure, nargument, arguments, spawn);
}

/***********************************************************************
 * Function: SE_Await
 * Purpose:  Deletes a spawn object, awaits agents
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_Await(SE_HANDLE *handle, SE_SPAWN spawn)
{
  Interface *xif = (Interface *)handle;

  return xif->Await(xif, spawn);
}

/***********************************************************************
 * Function: SE_SemaphoreCreate
 * Purpose:  Creates a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_SemaphoreCreate(SE_HANDLE *handle, SE_INT symbol, SE_INT flags, SE_SEMAPHORE *semaphore)
{
  Interface *xif = (Interface *)handle;

  return xif->SemaphoreCreate(xif, symbol, flags, semaphore);
}

/***********************************************************************
 * Function: SE_SemaphoreAttach
 * Purpose:  Attaches a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_SemaphoreAttach(SE_HANDLE *handle, SE_SEMAPHORE semaphore)
{
  Interface *xif = (Interface *)handle;

  return xif->SemaphoreAttach(xif, semaphore);
}

/***********************************************************************
 * Function: SE_SemaphoreDetach
 * Purpose:  Detaches a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_SemaphoreDetach(SE_HANDLE *handle, SE_SEMAPHORE semaphore)
{
  Interface *xif = (Interface *)handle;

  return xif->SemaphoreDetach(xif, semaphore);
}

/***********************************************************************
 * Function: SE_SemaphoreDelete
 * Purpose:  Deletes a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_SemaphoreDelete(SE_HANDLE *handle, SE_SEMAPHORE semaphore)
{
  Interface *xif = (Interface *)handle;

  return xif->SemaphoreDelete(xif, semaphore);
}

/***********************************************************************
 * Function: SE_SemaphoreSignal
 * Purpose:  Signals a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_SemaphoreSignal(SE_HANDLE *handle, SE_SEMAPHORE semaphore, SE_INT count)
{
  Interface *xif = (Interface *)handle;

  return xif->SemaphoreSignal(xif, semaphore, count);
}

/***********************************************************************
 * Function: SE_SemaphoreWait
 * Purpose:  Waits a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_SemaphoreWait(SE_HANDLE *handle, SE_SEMAPHORE semaphore, SE_INT count)
{
  Interface *xif = (Interface *)handle;

  return xif->SemaphoreWait(xif, semaphore, count);
}

/***********************************************************************
 * Function: SE_VariableCreate
 * Purpose:  Creates a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_VariableCreate(SE_HANDLE *handle, SE_INT symbol, SE_INT flags, SE_VARIABLE *variable)
{
  Interface *xif = (Interface *)handle;

  return xif->VariableCreate(xif, symbol, flags, variable);
}

/***********************************************************************
 * Function: SE_VariableAttach
 * Purpose:  Attaches a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_VariableAttach(SE_HANDLE *handle, SE_VARIABLE variable)
{
  Interface *xif = (Interface *)handle;

  return xif->VariableAttach(xif, variable);
}

/***********************************************************************
 * Function: SE_VariableDetach
 * Purpose:  Detaches a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_VariableDetach(SE_HANDLE *handle, SE_VARIABLE variable)
{
  Interface *xif = (Interface *)handle;

  return xif->VariableDetach(xif, variable);
}

/***********************************************************************
 * Function: SE_VariableDelete
 * Purpose:  Deletes a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_VariableDelete(SE_HANDLE *handle, SE_VARIABLE variable)
{
  Interface *xif = (Interface *)handle;

  return xif->VariableDelete(xif, variable);
}

/***********************************************************************
 * Function: SE_VariableStore
 * Purpose:  Stores a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_VariableStore(SE_HANDLE *handle, SE_VARIABLE variable, SE_REFERENCE *value)
{
  Interface *xif = (Interface *)handle;

  return xif->VariableStore(xif, variable, value);
}

/***********************************************************************
 * Function: SE_SemaphoreStore
 * Purpose:  Stores a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_SemaphoreStore(SE_HANDLE *handle, SE_SEMAPHORE semaphore, SE_REFERENCE *value)
{
  Interface *xif = (Interface *)handle;

  return xif->SemaphoreStore(xif, semaphore, value);
}

/***********************************************************************
 * Function: SE_VariableFetch
 * Purpose:  Fetches a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_VariableFetch(SE_HANDLE *handle, SE_VARIABLE variable, SE_REFERENCE *value)
{
  Interface *xif = (Interface *)handle;

  return xif->VariableFetch(xif, variable, value);
}

/***********************************************************************
 * Function: SE_VariableFetchAdd
 * Purpose:  Fetches a variable and adds a value to that variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_VariableFetchAdd(SE_HANDLE *handle, SE_VARIABLE variable, SE_REFERENCE *value, SE_REFERENCE *addvalue)
{
  Interface *xif = (Interface *)handle;

  return xif->VariableFetchAdd(xif, variable, value, addvalue);
}

/***********************************************************************
 * Function: SE_SemaphoreFetch
 * Purpose:  Fetches a semaphore count
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_SemaphoreFetch(SE_HANDLE *handle, SE_SEMAPHORE semaphore, SE_REFERENCE *value)
{
  Interface *xif = (Interface *)handle;

  return xif->SemaphoreFetch(xif, semaphore, value);
}

/***********************************************************************
 * Function: SE_MemoryAlloc
 * Purpose:  (will be) thread safe malloc
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_MemoryAlloc(SE_HANDLE *handle, SE_INT n, SE_OPAQUE *p)
{
  Interface *xif = (Interface *)handle;

  return xif->MemoryAlloc(xif, n, p);
}

/***********************************************************************
 * Function: SE_MemoryFree
 * Purpose:  (will be) thread safe free
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_MemoryFree(SE_HANDLE *handle, SE_OPAQUE *p)
{
  Interface *xif = (Interface *)handle;

  return xif->MemoryFree(xif, p);
}

/***********************************************************************
 * Function: SE_Random
 * Purpose:  (will be) thread safe random generator
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_Random(SE_HANDLE *handle, SE_INT flags, SE_DOUBLE *x)
{
  Interface *xif = (Interface *)handle;

  return xif->Random(xif, flags, x);
}

/***********************************************************************
 * Function: SE_Trace
 * Purpose:  trace or profile record
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_Trace(SE_HANDLE *handle, SE_INT nvalue, SE_REFER *values)
{
  Interface *xif = (Interface *)handle;

  return xif->Trace(xif, nvalue, values);
}

/***********************************************************************
 * Function: SE_Traceh
 * Purpose:  trace or profile record
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_Traceh(SE_HANDLE *handle, SE_INT nvalue, SE_REFER *values)
{
  Interface *xif = (Interface *)handle;

  return xif->Traceh(xif, nvalue, values);
}

/***********************************************************************
 * Function: SE_Manifest
 * Purpose:  lookup manifest
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_Manifest(SE_HANDLE *handle, SE_INT identifier, SE_REFERENCE *value)
{
  Interface *xif = (Interface *)handle;

  return xif->Manifest(xif, identifier, value);
}

/***********************************************************************
 * Function: SE_IPAddrFromPool
 * Purpose:  lookup ipaddr from pool
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT SE_IPAddrFromPool(SE_HANDLE *handle, SE_INT *ipaddr)
{
  Interface *xif = (Interface *)handle;

  return xif->IPAddrFromPool(xif, ipaddr);
}

/***********************************************************************
 * EOF
 ***********************************************************************/
