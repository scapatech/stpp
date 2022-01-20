/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of simulater entity
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1998/08/04 LJC Outline Implementation
 *
 ***********************************************************************/

#ifndef __SIMULATER_H__
#define __SIMULATER_H__

#include "engine.h"

#define PARAMETER_LIMIT (32)
#define PARAMETER_ALLOC (PARAMETER_LIMIT)

typedef struct
{
  int      ident;
  int      index;

  SE_XUINT32   size;
  SE_XBYTE     buff[MESSAGE_TAIL_LIMIT];

  int      exitcode;
} XSimulatee;

typedef struct
{
  int        ident;
  Interface xif;
  XSimulatee agent;
  Container  *container;

  ThreadVirtual jvt;
} Simulater;

extern int SimulaterFunction(XContainee *containee);

extern int SimulaterInitialise(Simulater *self, XContainee *containee);
extern int SimulaterFinalise(Simulater *self);

extern int SimulaterSpawnAgent(Simulater *self);
extern int SimulaterExitsAgent(Simulater *self);

extern int SimulaterIssueRequestAgentExit(Simulater *self, RequestAgentExit *request);
extern int SimulaterIssueRequestAgentSpawn(Simulater *self, RequestAgentSpawn *request);
extern int SimulaterIssueRequestAgentAwait(Simulater *self, RequestAgentAwait *request);
extern int SimulaterIssueRequestVariableCreate(Simulater *self, RequestVariableCreate *request);
extern int SimulaterIssueRequestVariableDelete(Simulater *self, RequestVariableDelete *request);
extern int SimulaterIssueRequestVariableAttach(Simulater *self, RequestVariableAttach *request);
extern int SimulaterIssueRequestVariableDetach(Simulater *self, RequestVariableDetach *request);
extern int SimulaterIssueRequestVariableFetch(Simulater *self, RequestVariableFetch *request);
extern int SimulaterIssueRequestVariableFetchAdd(Simulater *self, RequestVariableFetchAdd *request);
extern int SimulaterIssueRequestVariableStore(Simulater *self, RequestVariableStore *request);
extern int SimulaterIssueRequestSemaphoreCreate(Simulater *self, RequestSemaphoreCreate *request);
extern int SimulaterIssueRequestSemaphoreAttach(Simulater *self, RequestSemaphoreAttach *request);
extern int SimulaterIssueRequestSemaphoreDetach(Simulater *self, RequestSemaphoreDetach *request);
extern int SimulaterIssueRequestSemaphoreDelete(Simulater *self, RequestSemaphoreDelete *request);
extern int SimulaterIssueRequestSemaphoreSignal(Simulater *self, RequestSemaphoreSignal *request);
extern int SimulaterIssueRequestSemaphoreWait(Simulater *self, RequestSemaphoreWait *request);
extern int SimulaterIssueRequestSemaphoreFetch(Simulater *self, RequestSemaphoreFetch *request);
extern int SimulaterIssueRequestSemaphoreStore(Simulater *self, RequestSemaphoreStore *request);
extern int SimulaterIssueRequestTrace(Simulater *self, RequestTrace *request);
extern int SimulaterIssueRequestTraceh(Simulater *self, RequestTraceh *request);

extern int SimulaterAcceptRespondAgentExit(Simulater *self, RespondAgentExit *respond);
extern int SimulaterAcceptRespondAgentSpawn(Simulater *self, RespondAgentSpawn *respond);
extern int SimulaterAcceptRespondAgentAwait(Simulater *self, RespondAgentAwait *respond);
extern int SimulaterAcceptRespondSemaphoreCreate(Simulater *self, RespondSemaphoreCreate *respond);
extern int SimulaterAcceptRespondSemaphoreAttach(Simulater *self, RespondSemaphoreAttach *Respond);
extern int SimulaterAcceptRespondSemaphoreDetach(Simulater *self, RespondSemaphoreDetach *Respond);
extern int SimulaterAcceptRespondSemaphoreDelete(Simulater *self, RespondSemaphoreDelete *respond);
extern int SimulaterAcceptRespondSemaphoreSignal(Simulater *self, RespondSemaphoreSignal *respond);
extern int SimulaterAcceptRespondSemaphoreWait(Simulater *self, RespondSemaphoreWait *respond);
extern int SimulaterAcceptRespondSemaphoreFetch(Simulater *self, RespondSemaphoreFetch *respond);
extern int SimulaterAcceptRespondSemaphoreStore(Simulater *self, RespondSemaphoreStore *respond);
extern int SimulaterAcceptRespondVariableCreate(Simulater *self, RespondVariableCreate *respond);
extern int SimulaterAcceptRespondVariableAttach(Simulater *self, RespondVariableAttach *Respond);
extern int SimulaterAcceptRespondVariableDetach(Simulater *self, RespondVariableDetach *Respond);
extern int SimulaterAcceptRespondVariableDelete(Simulater *self, RespondVariableDelete *respond);
extern int SimulaterAcceptRespondVariableStore(Simulater *self, RespondVariableStore *respond);
extern int SimulaterAcceptRespondVariableFetch(Simulater *self, RespondVariableFetch *respond);
extern int SimulaterAcceptRespondVariableFetchAdd(Simulater *self, RespondVariableFetchAdd *respond);
extern int SimulaterAcceptRespondTrace(Simulater *self, RespondTrace *respond);
extern int SimulaterAcceptRespondTraceh(Simulater *self, RespondTraceh *respond);

extern int SimulaterIssueMessage(Simulater *self, Message *message);
extern int SimulaterAcceptMessage(Simulater *self, Message *message);

extern int SimulaterFinder(Simulater *self, SE_INT type, char *name, SE_INT *identifier);
extern int SimulaterProcedure(Simulater *self, SE_INT procedure, SE_INT nargument, SE_REFERENCE *arguments, SE_INT *result);
extern int SimulaterSpawn(Simulater *self, SE_INT symbol, SE_INT flags, SE_INT cluster_count, SE_REFERENCE *clusters, SE_INT procedure, SE_INT nargument, SE_REFERENCE *arguments, SE_SPAWN *spawn);
extern int SimulaterAwait(Simulater *self, SE_SPAWN spawn);
extern int SimulaterSemaphoreCreate(Simulater *self, SE_INT symbol, SE_INT flags, SE_SEMAPHORE *semaphore);
extern int SimulaterSemaphoreAttach(Simulater *self, SE_SEMAPHORE semaphore);
extern int SimulaterSemaphoreDetach(Simulater *self, SE_SEMAPHORE semaphore);
extern int SimulaterSemaphoreDelete(Simulater *self, SE_SEMAPHORE semaphore);
extern int SimulaterSemaphoreSignal(Simulater *self, SE_SEMAPHORE semaphore, SE_INT count);
extern int SimulaterSemaphoreWait(Simulater *self, SE_SEMAPHORE semaphore, SE_INT count);
extern int SimulaterSemaphoreFetch(Simulater *self, SE_SEMAPHORE semaphore, SE_REFERENCE *value);
extern int SimulaterSemaphoreStore(Simulater *self, SE_SEMAPHORE semaphore, SE_REFERENCE *value);
extern int SimulaterVariableCreate(Simulater *self, SE_INT symbol, SE_INT flags, SE_VARIABLE *variable);
extern int SimulaterVariableAttach(Simulater *self, SE_VARIABLE variable);
extern int SimulaterVariableDetach(Simulater *self, SE_VARIABLE variable);
extern int SimulaterVariableDelete(Simulater *self, SE_VARIABLE variable);
extern int SimulaterVariableStore(Simulater *self, SE_VARIABLE variable, SE_REFERENCE *value);
extern int SimulaterVariableFetch(Simulater *self, SE_VARIABLE variable, SE_REFERENCE *value);
extern int SimulaterVariableFetchAdd(Simulater *self, SE_VARIABLE variable, SE_REFERENCE *value, SE_REFERENCE *addvalue);
extern int SimulaterSymbol(Simulater *self, SE_INT identifier, SE_REFERENCE *value);
extern int SimulaterConstant(Simulater *self, SE_INT identifier, SE_REFERENCE *value);
extern int SimulaterManifest(Simulater *self, SE_INT identifier, SE_REFERENCE *value);
extern int SimulaterTimerRead(Simulater *self, SE_LONG *ticks);
extern int SimulaterTimerWait(Simulater *self, SE_LONG ticks);
extern int SimulaterMemoryAlloc(Simulater *self, SE_INT n, SE_OPAQUE *p);
extern int SimulaterMemoryFree(Simulater *self, SE_OPAQUE *p);
extern int SimulaterRandomInitialise(Simulater *self);
extern int SimulaterRandomUniform(Simulater *self, double *x);
extern int SimulaterRandomNormal(Simulater *self, double *x);
extern int SimulaterRandomFinalise(Simulater *self);
extern int SimulaterTrace(Simulater *self, SE_INT nargument, SE_REFERENCE *arguments);
extern int SimulaterTraceh(Simulater *self, SE_INT nargument, SE_REFERENCE *arguments);
extern int SimulaterVPrintf(Simulater *self, char *format, va_list ap);
extern int SimulaterPrintf(Simulater *self, char *format, ...);

extern int SimulaterIPAddrFromPool(Simulater *self, SE_INT *ipaddr);

#define SE_ERROR_SIMULATER_EXITS_ARGUMENT_OVERFLOW   ((SE_ERROR_SIMULATER) + 0X0001)
#define SE_ERROR_SIMULATER_EXITS_UNEXPECTED_RESPOND  ((SE_ERROR_SIMULATER) + 0X0002)
#define SE_ERROR_SIMULATER_CREATE_UNEXPECTED_RESPOND ((SE_ERROR_SIMULATER) + 0X0003)
#define SE_ERROR_SIMULATER_DELETE_UNEXPECTED_RESPOND ((SE_ERROR_SIMULATER) + 0X0004)
#define SE_ERROR_SIMULATER_ATTACH_UNEXPECTED_RESPOND ((SE_ERROR_SIMULATER) + 0X0005)
#define SE_ERROR_SIMULATER_DETACH_UNEXPECTED_RESPOND ((SE_ERROR_SIMULATER) + 0X0006)
#define SE_ERROR_SIMULATER_SIGNAL_UNEXPECTED_RESPOND ((SE_ERROR_SIMULATER) + 0X0007)
#define SE_ERROR_SIMULATER_WAIT_UNEXPECTED_RESPOND   ((SE_ERROR_SIMULATER) + 0X0008)
#define SE_ERROR_SIMULATER_TRACE_UNEXPECTED_RESPOND  ((SE_ERROR_SIMULATER) + 0X0009)
#define SE_ERROR_SIMULATER_STORE_UNEXPECTED_RESPOND  ((SE_ERROR_SIMULATER) + 0X000A)
#define SE_ERROR_SIMULATER_FETCH_UNEXPECTED_RESPOND  ((SE_ERROR_SIMULATER) + 0X000B)
#define SE_ERROR_SIMULATER_STORE_ILLEGAL_TYPE        ((SE_ERROR_SIMULATER) + 0X000C)
#define SE_ERROR_SIMULATER_STORE_STRING_OVERFLOW     ((SE_ERROR_SIMULATER) + 0X000D)
#define SE_ERROR_SIMULATER_STORE_NOSUCH_TYPE         ((SE_ERROR_SIMULATER) + 0X000E)
#define SE_ERROR_SIMULATER_FETCH_ILLEGAL_TYPE        ((SE_ERROR_SIMULATER) + 0X000F)
#define SE_ERROR_SIMULATER_FETCH_STRING_OVERFLOW     ((SE_ERROR_SIMULATER) + 0X0010)
#define SE_ERROR_SIMULATER_FETCH_NOSUCH_TYPE         ((SE_ERROR_SIMULATER) + 0X0011)
#define SE_ERROR_SIMULATER_EXHAUSTED_MEMORY          ((SE_ERROR_SIMULATER) + 0X0012)
#define SE_ERROR_SIMULATER_NOSUCH_MANIFEST           ((SE_ERROR_SIMULATER) + 0X0013)
#define SE_ERROR_SIMULATER_MEMORY_CORRUPT            ((SE_ERROR_SIMULATER) + 0X0014)
#define SE_ERROR_SIMULATER_PRINT_UNEXPECTED_RESPOND  ((SE_ERROR_SIMULATER) + 0X0015)
#define SE_ERROR_SIMULATER_INVALID_PROCEDURE         ((SE_ERROR_SIMULATER) + 0X0016)
#define SE_ERROR_SIMULATER_INVALID_COMPONENT         ((SE_ERROR_SIMULATER) + 0X0017)
#define SE_ERROR_SIMULATER_INVALID_OBJECT_TYPE       ((SE_ERROR_SIMULATER) + 0X0018)
#define SE_ERROR_SIMULATER_UNKNOWN                   ((SE_ERROR_SIMULATER) + 0X0019)
#define SE_ERROR_SIMULATER_TRACEH_UNEXPECTED_RESPOND ((SE_ERROR_SIMULATER) + 0X001A)

#endif

/***********************************************************************
 * EOF
 ***********************************************************************/

