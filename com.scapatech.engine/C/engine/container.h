/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of container entity
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1998/08/04 LJC Outline Implementation
 *
 ***********************************************************************/

#ifndef __CONTAINER_H__
#define __CONTAINER_H__

#include "engine.h"

#define CONTAINER_SIMULATERS_DEFAULT (SE_XTHREADSPERPROCESS)

typedef struct /* anon */
{
  SE_INT flags;
  SE_STRING *module;
  union
  {
    ComponentNative native;
    ComponentVirtual virtual;
  } data;
} Component;

typedef struct /* anon */
{
  int component;
  union
  {
    ProcedureNative native;
    ProcedureVirtual virtual;
  } data;
} Procedure;

typedef struct /* anon */
{
  int type;
  int ident;
} Manifest;

typedef struct _XContainee XContainee;
typedef struct _Container Container;

struct _XContainee
{
  unsigned   ident;
  int        error;
  SE_XEvent   kick;
  Program   *program;
  Message    buff;
  Container *container;
  SE_XThread  thread;
};

struct _Container
{
  Engine   *engine;
  unsigned ident;  /* identifier of container   */

  Program program; /* engine program */

  int      per0;     /* machines per instance     */
  int      per1;     /* containers per controller */
  int      per2;     /* simulaters per container  */

  int      cntrl;  /* control bits       */
  SE_INT  state;   /* program state  */
  SE_INT  error;   /* program error  */

  SE_XChannel channel; /* channel with local controller */
  SE_XThread  handler; /* handler from local controller */
  int        proto;   /* protocol for local controller */
  char        *kind;   /* kind for channel mapping      */
  char        *port;   /* port for channel naming       */

  unsigned  running;      /* number of xcontainee running */
  unsigned  n_containee;  /* number of xcontainee alloced */
  XContainee *containees; /* the xcontainees */

  int        n_component; /* number of components     */
  Component  *components; /* the extension components */
  
  int        n_procedure; /* number of procedures */
  Procedure  *procedures; /* the procedures       */
  
  int        n_manifest;  /* number of manifests  */
  Manifest   *manifests;  /* the manifests        */

  SE_XIPAddrPool ipaddrs; /* ip address pool */

  SE_XMutex lock;  /* container mutex */
  SE_XClock timer; /* container timer */

  int            nvc; /* number of virtual components */
  ProcessVirtual jvp; /* virtual process iff nvc > 0  */
};

extern int ContainerFunction(Engine *engine, int argc, char *argv[]);
extern int ContainerInitialise(Container *self, int argc, char *argv[]);
extern int ContainerExecute(Container *self);
extern int ContainerFinalise(Container *self);

extern void ContainerXContainee(void *parameter);
extern void ContainerXContainer(void *parameter);

extern int ContainerFailure(Container *self, int code);

extern int ContainerCreateSimulater(Container *self, unsigned index);
extern int ContainerInitialiseSimulater(Container *self, unsigned index);
extern int ContainerFinaliseSimulater(Container *self, unsigned index);
extern int ContainerAwaitSimulater(Container *self, unsigned index);
extern int ContainerAbortSimulater(Container *self, unsigned index);

extern int ContainerHandleRequest(Container *self, Request *request, unsigned ident);
extern int ContainerHandleRespond(Container *self, Respond *respond, unsigned ident);
extern int ContainerHandleControl(Container *self, Control *control, unsigned ident);
extern int ContainerHandleControlAbort(Container *self, ControlAbort *control, unsigned ident);

extern int ContainerIssueRequest(Container *self, Request *request, unsigned ident);
extern int ContainerIssueRespond(Container *self, Respond *respond, unsigned ident);
extern int ContainerIssueControl(Container *self, Control *control, unsigned ident);

extern int ContainerIssueMessage(Container *self, Message *message, unsigned index);
extern int ContainerAcceptMessage(Container *self, Message *message /*, unsigned *index */);
extern int ContainerHandleMessage(Container *self, Message *message /*, unsigned index */);

extern int ContainerIssueControlFinish(Container *self, ControlFinish *control, unsigned ident);
extern int ContainerIssueControlFailed(Container *self, ControlFailed *control, unsigned ident);

extern int ContainerAbortProgram(Container *self);

#define SE_ERROR_CONTAINER_ARGUMENTS         ((SE_ERROR_CONTAINER) + (0X0001))
#define SE_ERROR_CONTAINER_EXHAUSTED_MEMORY  ((SE_ERROR_CONTAINER) + (0X0002))
#define SE_ERROR_CONTAINER_NOT_IMPLEMENTED   ((SE_ERROR_CONTAINER) + (0X0003))
#define SE_ERROR_CONTAINER_UNHANDLED_MESSAGE ((SE_ERROR_CONTAINER) + (0X0004))
#define SE_ERROR_CONTAINER_INVALID_COMPONENT ((SE_ERROR_CONTAINER) + (0X0005))
#define SE_ERROR_CONTAINER_INVALID_PROCEDURE ((SE_ERROR_CONTAINER) + (0X0006))
#define SE_ERROR_CONTAINER_UNKNOWN           ((SE_ERROR_CONTAINER) + (0X0007))

#endif

/***********************************************************************
 * EOF
 ***********************************************************************/
