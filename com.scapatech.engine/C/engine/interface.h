/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Definition of interface module
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1998/11/09 LJC
 *
 ***********************************************************************/

#ifndef __INTERFACE_H__
#define __INTERFACE_H__

#include "engine.h"

/*----------------------------------------
 * interface handle
 *----------------------------------------*/

typedef struct _Interface Interface;

struct _Interface
{
  SE_POINTER xpt;

  void (* Native)(Interface *xif, SE_BYTE *data, SE_INT type);
  void (* Neutral)(Interface *xif, SE_BYTE *data, SE_INT type);
  void (* Printf)(Interface *xif, char *format, ...);
  void (* VPrintf)(Interface *xif, char *format, va_list ap);
  void (* Identifier)(Interface *xif, SE_INT *identifier);
  SE_INT (* Finder)(Interface *xif, SE_INT type, char *name, SE_INT *identifier);
  SE_INT (* Symbol)(Interface *xif, SE_INT identifier, SE_REFERENCE *value);
  SE_INT (* Constant)(Interface *xif, SE_INT identifier, SE_REFERENCE *value);
  SE_INT (* Manifest)(Interface *xif, SE_INT identifier, SE_REFERENCE *value);
  SE_INT (* Procedure)(Interface *xif, SE_INT procedure, SE_INT nargument, SE_REFERENCE *arguments, SE_INT *result);
  SE_INT (* Spawn)(Interface *xif, SE_INT symbol, SE_INT flags, SE_INT cluster_count, SE_REFERENCE *clusters, SE_INT procedure, SE_INT nargument, SE_REFERENCE *arguments, SE_SPAWN *spawn_p);
  SE_INT (* Await)(Interface *xif, SE_SPAWN spawn);
  SE_INT (* SemaphoreCreate)(Interface *xif, SE_INT symbol, SE_INT flags, SE_SEMAPHORE *semaphore);
  SE_INT (* SemaphoreAttach)(Interface *xif, SE_SEMAPHORE semaphore);
  SE_INT (* SemaphoreDetach)(Interface *xif, SE_SEMAPHORE semaphore);
  SE_INT (* SemaphoreDelete)(Interface *xif, SE_SEMAPHORE semaphore);
  SE_INT (* SemaphoreSignal)(Interface *xif, SE_SEMAPHORE semaphore, SE_INT count);
  SE_INT (* SemaphoreWait)(Interface *xif, SE_SEMAPHORE semaphore, SE_INT count);
  SE_INT (* SemaphoreFetch)(Interface *xif, SE_SEMAPHORE semaphore, SE_REFERENCE *value);
  SE_INT (* SemaphoreStore)(Interface *xif, SE_SEMAPHORE semaphore, SE_REFERENCE *value);
  SE_INT (* VariableCreate)(Interface *xif, SE_INT symbol, SE_INT flags, SE_VARIABLE *variable);
  SE_INT (* VariableAttach)(Interface *xif, SE_VARIABLE variable);
  SE_INT (* VariableDetach)(Interface *xif, SE_VARIABLE variable);
  SE_INT (* VariableDelete)(Interface *xif, SE_VARIABLE variable);
  SE_INT (* VariableStore)(Interface *xif, SE_VARIABLE variable, SE_REFERENCE *value);
  SE_INT (* VariableFetch)(Interface *xif, SE_VARIABLE variable, SE_REFERENCE *value);
  SE_INT (* VariableFetchAdd)(Interface *xif, SE_VARIABLE variable, SE_REFERENCE *value, SE_REFERENCE *addvalue);
  SE_INT (* Trace)(Interface *xif, SE_INT nvalue, SE_REFERENCE *values);
  SE_INT (* Traceh)(Interface *xif, SE_INT nvalue, SE_REFERENCE *values);
  SE_INT (* TimerRead)(Interface *xif, SE_LONG *value);
  SE_INT (* TimerWait)(Interface *xif, SE_LONG value);
  SE_INT (* MemoryAlloc)(Interface *xif, SE_INT n, SE_OPAQUE *p);
  SE_INT (* MemoryFree)(Interface *xif, SE_OPAQUE *p);
  SE_INT (* Random)(Interface *xif, SE_INT flags, SE_DOUBLE *x);
  SE_INT (* IPAddrFromPool)(Interface *xif, SE_INT *ipaddr);
};

/*----------------------------------------
 * interface methods
 *----------------------------------------*/

extern void InterfaceSetup(Interface *xif, SE_POINTER xpt);

/*----------------------------------------
 * xcomponent errors
 *----------------------------------------*/

#define SE_ERROR_INTERFACE_INVALID_HANDLE ((SE_ERROR_INTERFACE) + 0X0001)
#define SE_ERROR_INTERFACE_INVALID_RANDOM ((SE_ERROR_INTERFACE) + 0X0002)
#define SE_ERROR_INTERFACE_UNKNOWN        ((SE_ERROR_INTERFACE) + 0X0003)

#endif

/***********************************************************************
 * EOF
 ***********************************************************************/
