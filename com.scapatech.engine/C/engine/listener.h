/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of listener
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1998/08/04 LJC Outline Implementation
 *            2000/02/14 LJC Rewrite service
 *
 ***********************************************************************/

#ifndef __LISTENER_H__
#define __LISTENER_H__

#include "engine.h"

#define LISTENER_PORT_DEFAULT (10000)

typedef struct _Listener Listener;
typedef struct _XListener XListener;

#define XLISTENER_ABORTED (-1)
#define XLISTENER_STARTED  (0)
#define XLISTENER_STOPPED  (1)

struct _XListener
{
  Listener   *listener;

  SE_XINT     state;

  char        *kind;
  SE_XBOOL    enabled;
  SE_XChannel remote;
  SE_XThread  thread;
};

#define LISTENER_CONSOLE  (0)
#define LISTENER_SERVICE  (1)

#define LISTENER_SERVICE_STARTING (0X01)
#define LISTENER_SERVICE_STARTED  (0X11)
#define LISTENER_SERVICE_STOPPING (0X21)
#define LISTENER_SERVICE_STOPPED  (0X31)

struct _Listener
{
  Engine           *engine;

  char             portname_remote[SE_XPORT_NAME_ALLOC];
  char             portname_local[SE_XPORT_NAME_ALLOC];

  SE_XINT          state;
  SE_XEvent        kick;

  XListener        pipe;
  XListener        sock;

  SE_XChannel      local;
  SE_XMutex        lock;
};

#define SE_ERROR_LISTENER_SERVICE_CANNOT_CREATE     ((SE_ERROR_LISTENER) + 0X0001)
#define SE_ERROR_LISTENER_SERVICE_CANNOT_CONNECT    ((SE_ERROR_LISTENER) + 0X0002)
#define SE_ERROR_LISTENER_SERVICE_CANNOT_EXCHANGE   ((SE_ERROR_LISTENER) + 0X0003)
#define SE_ERROR_LISTENER_SERVICE_CANNOT_DISCONNECT ((SE_ERROR_LISTENER) + 0X0005)
#define SE_ERROR_LISTENER_SERVICE_CANNOT_DELETE     ((SE_ERROR_LISTENER) + 0X0006)
#define SE_ERROR_LISTENER_SERVICE_CREATE_FAILURE    ((SE_ERROR_LISTENER) + 0X0007)
#define SE_ERROR_LISTENER_CANNOT_CREATE_CHANNEL     ((SE_ERROR_LISTENER) + 0X0008)
#define SE_ERROR_LISTENER_CANNOT_CONNECT_CHANNEL    ((SE_ERROR_LISTENER) + 0X0009)
#define SE_ERROR_LISTENER_ILLEGAL_MESSAGE           ((SE_ERROR_LISTENER) + 0X000A)
#define SE_ERROR_LISTENER_UNKNOWN                   ((SE_ERROR_LISTENER) + 0X000B)

extern int ListenerFunction(Engine *engine, int argc, char *argv[]);
extern int InstallerFunction(Engine *engine, int argc, char *argv[]);
extern int RemoverFunction(Engine *engine, int argc, char *argv[]);
extern int ListenerCreate(char *kind, char *port, char *host, char *role, char *user, char *pass, SE_XChannel *channel);
extern int ListenerBecome(char *kind, char *port, SE_XChannel *channel);

extern int ListenerConsole(Listener *listener, int argc, char *argv[]);
extern int ListenerService(Listener *listener, char *name);

#endif

/***********************************************************************
 * EOF
 ***********************************************************************/

