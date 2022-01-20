/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of controller entity
 * Authors:   Lyndon J. Clarke (LJC), Ian R. Johns (IRJ)
 * Revisions: 1998/08/04 LJC, 1998/09/03 IRJ
 *
 ***********************************************************************/

#ifndef __CONTROLLER_H__
#define __CONTROLLER_H__

#include "engine.h"

#define CONTROLLER_CONTROLLERS_DEFAULT (SE_XTHREADSPERPROCESS)
#define CONTROLLER_CONTAINERS_DEFAULT  (SE_XTHREADSPERPROCESS)

#define OBJECT_SPAWN     (0)
#define OBJECT_AGENT     (1)
#define OBJECT_SEMAPHORE (2)
#define OBJECT_VARIABLE  (3)

#define PROTO_NONE (-1)
#define PROTO_RAW  (0)
#define PROTO_MSG  (1)

#define DELEGATE_ENABLE (0X8000)

typedef struct _ObjectItem
{
  unsigned index; /* index - null when free or dead */
  unsigned table; /* table indicator                */
} ObjectItem;

typedef struct _SpawnItem
{
  unsigned object;  /* object identifier            */

  unsigned agent;
  unsigned symbol;  /* symbol identifier            */
  SE_XBOOL  visible;
  unsigned enables; /* object reference count       */
  unsigned controller;
  
  unsigned flags;   /* spawn flags */
  unsigned count;   /* total user count */

  unsigned cluster_count;   /* cluster count */
  SE_XINT *users;    /* list of ints (size = count) which denote how many users on each cluster */
  SE_XINT *clusters; /* list of ints (size = count) which denote which clusters are used */

  SE_XUINT32 size;                     /* number of bytes in buff      */
  SE_XBYTE   buff[MESSAGE_TAIL_LIMIT]; /* packed procedure, parameters */

  unsigned spawn;   /* number of agent spawn */
  unsigned exits;   /* number of agent exits */
  unsigned await;   /* boolean is awaited    */

  unsigned link;    /* free list linkage */
} SpawnItem;

typedef struct _AgentItem
{
  unsigned object;

  unsigned spawn;          /* spawn identifier         */
  unsigned index;          /* spawn index               */
  unsigned symbol;         /* symbol identifier         */
  SE_XBOOL  visible;
  unsigned enables;        /* object reference count       */
  unsigned controller;

  unsigned simulater;      /* simulater running agent   */
  unsigned waitingfor;     /* when waiting on semaphore */

  unsigned link; /* free list linkage, also semaphore wait list linkage */
} AgentItem;

typedef struct _VariableItem
{
  unsigned object;

  unsigned agent;
  unsigned symbol;
  SE_XBOOL  visible;
  int      enables; /* object reference count         */

  unsigned flags;   /* variable flags */
  
  unsigned controller; /* controller which manages this */
  unsigned n_attacher; /* number of possible attacher   */
  unsigned *attachers; /* counter of number of attacher */
 
  unsigned type;    /* variable type */

  union
  {
    SE_XBYTE as_byte;
    short  as_short;
    int    as_int;
    long   as_long;
    float  as_float;
    double as_double;
    int    as_string;
  } value;

  unsigned link; /* free list linkage */
} VariableItem;

typedef struct _StringItem
{
  unsigned variable;

  unsigned size;
  char     data[SE_XSTRING_ALLOC];
  
  unsigned link; /* free list linkage */
} StringItem;

typedef struct _Queue
{
    unsigned frnt; /* agent list front */
    unsigned back; /* agent list back  */
    unsigned nmbr; /* agent list count */
} Queue;

typedef struct _SemaphoreItem
{
  unsigned object;

  unsigned agent;
  unsigned symbol;
  SE_XBOOL  visible;
  unsigned enables; /* flags when interface enables    */

  unsigned flags;  /* semaphore flags  */

  unsigned controller; /* controller which manages this */
  unsigned n_attacher; /* number of possible attacher   */
  unsigned *attachers; /* counter of number of attacher */
  
  unsigned count;  /* semaphore count; pending */
  unsigned await;  /* semaphore count; waiting */
  Queue    queue;  /* non-distribute waiting agent queue */
  unsigned n_dist; /* distribute waiting agent queue     */
  Queue    *dists;  
  
  unsigned link; /* free list linkage */
} SemaphoreItem;

typedef struct _ObjectList
{
  unsigned     size;     /* number of allocated objects */
  unsigned     used;     /* count of used objects       */
  ObjectItem *object;    /* allocated array of objects  */
} ObjectList;

typedef struct _SpawnList
{
  unsigned   size;   /* number of allocated spawns    */
  unsigned   used;   /* count of used spawns          */
  unsigned   free;   /* list of free spawns           */
  SpawnItem *spawn;  /* allocated array of spawns     */
} SpawnList;

typedef struct _AgentList
{
  unsigned   size;   /* number of allocated agents  */
  unsigned   used;   /* count of used agents        */
  unsigned   free;   /* list of free agents         */
  AgentItem *agent;  /* allocated array of agents   */
} AgentList;

typedef struct _SemaphoreList
{
  unsigned       size;       /* number of allocated semaphores */
  unsigned       used;       /* count of used semaphores       */
  unsigned       free;       /* list of free semaphores        */
  SemaphoreItem *semaphore;  /* allocated array of semaphores  */
} SemaphoreList;

typedef struct _VariableList
{
  unsigned      size;      /* number of allocated variables */
  unsigned      used;      /* count of used variables       */
  unsigned      free;      /* list of free variables        */
  VariableItem *variable;  /* allocated array of variables  */

} VariableList;

typedef struct _StringList
{
  unsigned    size;    /* number of allocated strings */
  unsigned    used;    /* count of used strings       */
  unsigned    free;    /* list of free strings        */
  StringItem *string;  /* allocated array of strings  */

} StringList;

typedef struct _SimulaterItem
{
  unsigned container;   /* index into containers of container  */
  unsigned index;       /* index of simulater in container     */
  unsigned running;     /* how many agent running, one or zero */
  unsigned agent;       /* index of running agent              */
  unsigned link;        /* idle list linkage                   */
} SimulaterItem;

typedef struct _ContainerItem
{
  unsigned controller;    /* index into controllers of controller */
  unsigned index;         /* index of container in controller     */
  unsigned running;       /* how many simulater running           */
  unsigned n_simulater;   /* how many simulater possible          */
  unsigned *simulaters;   /* indices of simulaters                */
} ContainerItem;

typedef struct _ControllerItem
{
  unsigned index;         /* index of xseconder or host   */
  unsigned running;       /* how many container running   */
  unsigned n_container;   /* how many container possible  */
  unsigned *containers;   /* indices of containers        */
  unsigned idle;          /* list of idle simulaters      */
  unsigned foreground;    /* index foreground simulater   */
} ControllerItem;

typedef struct _ClusterItem
{
  unsigned n_host;         /* number of hosts contained within          */
  unsigned next_host;	   /* the next host to spawn on in this cluster */
  unsigned *hosts;         /* indices of containers                     */
} ClusterItem;

typedef struct _SimulaterList
{
  unsigned      size;         /* number of allocated simulaters */
  unsigned      used;         /* count of used simulaters       */
  SimulaterItem *simulater;   /* allocated array of simulaters  */
} SimulaterList;

typedef struct _ContainerList
{
  unsigned       size;       /* number of allocated containers */
  unsigned       used;       /* count of used containers       */
  ContainerItem *container;  /* allocated array of containers  */
} ContainerList;

typedef struct _ControllerList
{
  unsigned        size;        /* number of allocated controllers */
  unsigned        used;        /* count of used controllers       */
  ControllerItem *controller;  /* allocated array of controllers  */
} ControllerList;

typedef struct _ClusterList
{
  unsigned        size;        /* number of allocated clusters */
  ClusterItem *cluster;        /* allocated array of clusters  */
} ClusterList;

typedef struct _Buffer
{
  unsigned n_message;
  Message  *messages;

  SE_XMutex lock;
  SE_XEvent kick;
  SE_XBOOL  busy;

  unsigned frnt;
  unsigned back;
  unsigned free;
  unsigned *next;

  SE_XThread thrd;
} Buffer;

typedef struct _GrowableBuffer
{
  unsigned n_message;
  Message  *messages;

  SE_XMutex lock;
  SE_XEvent kick;
  SE_XBOOL  busy;

  unsigned frnt;
  unsigned back;
  unsigned free;
  unsigned *next;

  SE_XThread thrd;
} GrowableBuffer;


#define AGGREGATE_DISABLE (0 - 1)
#define AGGREGATE_ENABLE  (0 + 1)

#define AGGREGATE_LIMIT (0XFFFF)
#define AGGREGATE_ALLOC (AGGREGATE_LIMIT)

typedef struct _Aggregate
{
    Header   hdr; /* type 0XFFFF */
    SE_XBYTE buf[AGGREGATE_ALLOC];

    SE_XLONG tik;
    SE_XINT  pos; /* -1 means dont */
} Aggregate;

typedef struct _XControllee XControllee;
typedef struct _Controller  Controller;

struct _XControllee
{
  unsigned   ident;
  int        error;
  unsigned   children;
  unsigned   host;
  Aggregate  a;
  Message    m;
  SE_XChannel channel;
  SE_XThread  thread;
  Controller *controller;
  SE_XProcess process;
};

#define RANK_MAJOR (0)
#define RANK_MINOR (1)

struct _Controller
{
  Engine  *engine;

  unsigned rank;     /* major or minor */
  unsigned ident;    /* identifier     */

  Program  program;  /* simulation program */
  Program  clone;    /* simulation program clone */
  
  int      per0;     /* machines per instance     */
  int      per1;     /* containers per controller */
  int      per2;     /* simulaters per container  */

  int      cntrl;    /* control bits       */
  int      state;    /* program state      */
  int      error;    /* program error      */

  Aggregate   aggr;
  SE_XChannel channel;  /* channel with major or user  */
  SE_XThread  handler;  /* channel handler thread      */
  int         proto;    /* protocol for major or user  */
  char        *kind;    /* kind for channel mapping     */
  char        *port;    /* port for channel naming      */

  Buffer  buffer;   /* transact message buffer     */
  GrowableBuffer gbuffer;  /* growable transact message buffer */

  unsigned    running;      /* number controllees running   */
  unsigned    n_controllee; /* number controllees allocated */
  XControllee *controllees; /* the xcontrollees */

  unsigned  next;  /* major - next host for default spawn (temporary)  */
  unsigned  frnt;  /* major - front of spawn queue - minor unused      */
  unsigned  back;  /* major - back of spawn queue - minor unused       */
  unsigned  root;  /* major - identifier of root spawn; minor - unused */

  /* engine resources */
  ControllerList  controllers;
  ContainerList   containers;
  SimulaterList   simulaters;

  /* program resources */
  ObjectList    objects;
  SpawnList     spawns;
  AgentList     agents;
  SemaphoreList semaphores;
  VariableList  variables;
  StringList    strings;

  /* not sure where this falls really */
  ClusterList     clusters;

  /* profile, aka trace */
  Profile  profile;

  /* lock,timer */
  SE_XMutex lock;
  SE_XClock timer;
};

extern int ControllerFunction(Engine *engine, int argc, char *argv[]);
extern int ControllerInitialise(Controller *self, int argc, char *argv[]);
extern int ControllerExecute(Controller *self);
extern int ControllerFinalise(Controller *self);
extern int ControllerFailure(Controller *self, int code);

extern void ControllerXControllee(void *parameter);
extern void ControllerXController(void *parameter);

extern int ControllerCreateController(Controller *self, unsigned index);
extern int ControllerInitialiseController(Controller *self, unsigned index);
extern int ControllerFinaliseController(Controller *self, unsigned index);
extern int ControllerDeleteController(Controller *self, unsigned index);

extern int ControllerInitialiseProgram(Controller *self);
extern int ControllerExecuteProgram(Controller *self);
extern int ControllerFinaliseProgram(Controller *self);

extern int ControllerCreateContainer(Controller *self, unsigned index);
extern int ControllerInitialiseContainer(Controller *self, unsigned index);
extern int ControllerFinaliseContainer(Controller *self, unsigned index);
extern int ControllerAwaitContainer(Controller *self, unsigned index);

extern int  ControllerBufferCreate(Controller *self, unsigned n_message);
extern int  ControllerBufferMessage(Controller *self, Message *message);
extern int  ControllerBufferDelete(Controller *self);
extern void ControllerBufferThread(Controller *self);

extern int  ControllerGrowableBufferCreate(Controller *self, unsigned n_message);
extern int  ControllerGrowableBufferMessage(Controller *self, Message *message);
extern int  ControllerGrowableBufferDelete(Controller *self);
extern void ControllerGrowableBufferThread(Controller *self);


extern int ControllerIssueRequestAgentExit(Controller *self, RequestAgentExit *request, unsigned ident);
extern int ControllerIssueRespondAgentExit(Controller *self, RespondAgentExit *respond, unsigned ident);

extern int ControllerIssueRequestAgentSpawn(Controller *self, RequestAgentSpawn *request, unsigned ident);
extern int ControllerIssueRespondAgentSpawn(Controller *self, RespondAgentSpawn *respond, unsigned ident);

extern int ControllerIssueRequestAgentAwait(Controller *self, RequestAgentAwait *request, unsigned ident);
extern int ControllerIssueRespondAgentAwait(Controller *self, RespondAgentAwait *respond, unsigned ident);

extern int ControllerIssueRequestVariableCreate(Controller *self, RequestVariableCreate *request, unsigned ident);
extern int ControllerIssueRespondVariableCreate(Controller *self, RespondVariableCreate *respond, unsigned ident);

extern int ControllerIssueRequestVariableAttach(Controller *self, RequestVariableAttach *request, unsigned ident);
extern int ControllerIssueRespondVariableAttach(Controller *self, RespondVariableAttach *respond, unsigned ident);

extern int ControllerIssueRequestVariableDetach(Controller *self, RequestVariableDetach *request, unsigned ident);
extern int ControllerIssueRespondVariableDetach(Controller *self, RespondVariableDetach *respond, unsigned ident);

extern int ControllerIssueRequestVariableDelete(Controller *self, RequestVariableDelete *request, unsigned ident);
extern int ControllerIssueRespondVariableDelete(Controller *self, RespondVariableDelete *respond, unsigned ident);

extern int ControllerIssueRequestVariableFetch(Controller *self, RequestVariableFetch *request, unsigned ident);
extern int ControllerIssueRespondVariableFetch(Controller *self, RespondVariableFetch *respond, unsigned ident);

extern int ControllerIssueRequestVariableFetchAdd(Controller *self, RequestVariableFetchAdd *request, unsigned ident);
extern int ControllerIssueRespondVariableFetchAdd(Controller *self, RespondVariableFetchAdd *respond, unsigned ident);

extern int ControllerIssueRequestVariableStore(Controller *self, RequestVariableStore *request, unsigned ident);
extern int ControllerIssueRespondVariableStore(Controller *self, RespondVariableStore *respond, unsigned ident);

extern int ControllerIssueRequestSemaphoreStore(Controller *self, RequestSemaphoreStore *request, unsigned ident);
extern int ControllerIssueRespondSemaphoreStore(Controller *self, RespondSemaphoreStore *respond, unsigned ident);

extern int ControllerIssueRequestSemaphoreCreate(Controller *self, RequestSemaphoreCreate *request, unsigned ident);
extern int ControllerIssueRespondSemaphoreCreate(Controller *self, RespondSemaphoreCreate *respond, unsigned ident);

extern int ControllerIssueRequestSemaphoreAttach(Controller *self, RequestSemaphoreAttach *request, unsigned ident);
extern int ControllerIssueRespondSemaphoreAttach(Controller *self, RespondSemaphoreAttach *respond, unsigned ident);

extern int ControllerIssueRequestSemaphoreDetach(Controller *self, RequestSemaphoreDetach *request, unsigned ident);
extern int ControllerIssueRespondSemaphoreDetach(Controller *self, RespondSemaphoreDetach *respond, unsigned ident);

extern int ControllerIssueRequestSemaphoreDelete(Controller *self, RequestSemaphoreDelete *request, unsigned ident);
extern int ControllerIssueRespondSemaphoreDelete(Controller *self, RespondSemaphoreDelete *respond, unsigned ident);

extern int ControllerIssueRequestSemaphoreSignal(Controller *self, RequestSemaphoreSignal *request, unsigned ident);
extern int ControllerIssueRespondSemaphoreSignal(Controller *self, RespondSemaphoreSignal *respond, unsigned ident);

extern int ControllerIssueRequestSemaphoreWait(Controller *self, RequestSemaphoreWait *request, unsigned ident);
extern int ControllerIssueRespondSemaphoreWait(Controller *self, RespondSemaphoreWait *respond, unsigned ident);

extern int ControllerIssueRequestSemaphoreFetch(Controller *self, RequestSemaphoreFetch *request, unsigned ident);
extern int ControllerIssueRespondSemaphoreFetch(Controller *self, RespondSemaphoreFetch *respond, unsigned ident);

extern int ControllerIssueControlVariableCreate(Controller *self, ControlVariableCreate *control, unsigned ident);
extern int ControllerIssueControlVariableDelete(Controller *self, ControlVariableDelete *control, unsigned ident);
extern int ControllerIssueControlAbort(Controller *self, ControlAbort *control, unsigned ident);

extern int ControllerIssueRequestSpawnAttach(Controller *self, RequestSpawnAttach *request, unsigned ident);
extern int ControllerIssueRespondSpawnAttach(Controller *self, RespondSpawnAttach *respond, unsigned ident);

extern int ControllerIssueRequestSpawnDetach(Controller *self, RequestSpawnDetach *request, unsigned ident);
extern int ControllerIssueRespondSpawnDetach(Controller *self, RespondSpawnDetach *respond, unsigned ident);

extern int ControllerIssueRequestAgentAttach(Controller *self, RequestAgentAttach *request, unsigned ident);
extern int ControllerIssueRespondAgentAttach(Controller *self, RespondAgentAttach *respond, unsigned ident);

extern int ControllerIssueRequestAgentDetach(Controller *self, RequestAgentDetach *request, unsigned ident);
extern int ControllerIssueRespondAgentDetach(Controller *self, RespondAgentDetach *respond, unsigned ident);

extern int ControllerIssueRequestProgramStart(Controller *self, RequestProgramStart *request, unsigned ident);
extern int ControllerIssueRespondProgramStart(Controller *self, RespondProgramStart *respond, unsigned ident);

extern int ControllerIssueRequestProgramAbort(Controller *self, RequestProgramAbort *request, unsigned ident);
extern int ControllerIssueRespondProgramAbort(Controller *self, RespondProgramAbort *respond, unsigned ident);

extern int ControllerIssueRequestProgramSuspend(Controller *self, RequestProgramSuspend *request, unsigned ident);
extern int ControllerIssueRespondProgramSuspend(Controller *self, RespondProgramSuspend *respond, unsigned ident);

extern int ControllerIssueRequestProgramContinue(Controller *self, RequestProgramContinue *request, unsigned ident);
extern int ControllerIssueRespondProgramContinue(Controller *self, RespondProgramContinue *respond, unsigned ident);

extern int ControllerIssueRequestProgramExits(Controller *self, RequestProgramExits *request, unsigned ident);
extern int ControllerIssueRespondProgramExits(Controller *self, RespondProgramExits *respond, unsigned ident);

extern int ControllerIssueRequestTrace(Controller *self, RequestTrace *request, unsigned ident);
extern int ControllerIssueRespondTrace(Controller *self, RespondTrace *respond, unsigned ident);

extern int ControllerIssueRequestTraceh(Controller *self, RequestTraceh *request, unsigned ident);
extern int ControllerIssueRespondTraceh(Controller *self, RespondTraceh *respond, unsigned ident);

extern int ControllerIssueRequestPrint(Controller *self, RequestPrint *request, unsigned ident);
extern int ControllerIssueRespondPrint(Controller *self, RespondPrint *respond, unsigned ident);

extern int ControllerIssueNotifySpawnCreate(Controller *self, NotifySpawnCreate *notify, unsigned ident);
extern int ControllerIssueNotifySpawnDelete(Controller *self, NotifySpawnDelete *notify, unsigned ident);
extern int ControllerIssueNotifyAgentStart(Controller *self, NotifyAgentStart *notify, unsigned ident);
extern int ControllerIssueNotifyAgentExits(Controller *self, NotifyAgentExits *notify, unsigned ident);
extern int ControllerIssueNotifyVariableCreate(Controller *self, NotifyVariableCreate *notify, unsigned ident);
extern int ControllerIssueNotifyVariableDelete(Controller *self, NotifyVariableDelete *notify, unsigned ident);
extern int ControllerIssueNotifyVariableUpdate(Controller *self, NotifyVariableUpdate *notify, unsigned ident);
extern int ControllerIssueNotifySemaphoreCreate(Controller *self, NotifySemaphoreCreate *notify, unsigned ident);
extern int ControllerIssueNotifySemaphoreDelete(Controller *self, NotifySemaphoreDelete *notify, unsigned ident);
extern int ControllerIssueNotifySemaphoreUpdate(Controller *self, NotifySemaphoreUpdate *notify, unsigned ident);
extern int ControllerIssueNotifyUserdefined(Controller *self, NotifyUserdefined *notify, unsigned ident);
extern int ControllerIssueNotifyTraceh(Controller *self, NotifyTraceh *notify, unsigned ident);
extern int ControllerIssueNotifyUsermessage(Controller *self, NotifyUsermessage *notify, unsigned ident);

extern int ControllerHandleRequestAgentExit(Controller *self, RequestAgentExit *request, unsigned ident);
extern int ControllerHandleRespondAgentExit(Controller *self, RespondAgentExit *respond, unsigned ident);

extern int ControllerHandleRequestAgentSpawn(Controller *self, RequestAgentSpawn *request, unsigned ident);
extern int ControllerHandleRespondAgentSpawn(Controller *self, RespondAgentSpawn *respond, unsigned ident);

extern int ControllerHandleRequestAgentAwait(Controller *self, RequestAgentAwait *request, unsigned ident);
extern int ControllerHandleRespondAgentAwait(Controller *self, RespondAgentAwait *respond, unsigned ident);

extern int ControllerHandleRequestVariableCreate(Controller *self, RequestVariableCreate *request, unsigned ident);
extern int ControllerHandleRespondVariableCreate(Controller *self, RespondVariableCreate *respond, unsigned ident);

extern int ControllerHandleRequestVariableAttach(Controller *self, RequestVariableAttach *request, unsigned ident);
extern int ControllerHandleRespondVariableDetach(Controller *self, RespondVariableDetach *respond, unsigned ident);

extern int ControllerHandleRequestVariableDelete(Controller *self, RequestVariableDelete *request, unsigned ident);
extern int ControllerHandleRespondVariableDelete(Controller *self, RespondVariableDelete *respond, unsigned ident);

extern int ControllerHandleRequestVariableFetch(Controller *self, RequestVariableFetch *request, unsigned ident);
extern int ControllerHandleRespondVariableFetch(Controller *self, RespondVariableFetch *respond, unsigned ident);

extern int ControllerHandleRequestVariableFetchAdd(Controller *self, RequestVariableFetchAdd *request, unsigned ident);
extern int ControllerHandleRespondVariableFetchAdd(Controller *self, RespondVariableFetchAdd *respond, unsigned ident);

extern int ControllerHandleRequestVariableStore(Controller *self, RequestVariableStore *request, unsigned ident);
extern int ControllerHandleRespondVariableStore(Controller *self, RespondVariableStore *respond, unsigned ident);

extern int ControllerHandleRequestSemaphoreStore(Controller *self, RequestSemaphoreStore *request, unsigned ident);
extern int ControllerHandleRespondSemaphoreStore(Controller *self, RespondSemaphoreStore *respond, unsigned ident);

extern int ControllerHandleRequestSemaphoreCreate(Controller *self, RequestSemaphoreCreate *request, unsigned ident);
extern int ControllerHandleRespondSemaphoreCreate(Controller *self, RespondSemaphoreCreate *respond, unsigned ident);

extern int ControllerHandleRequestSemaphoreAttach(Controller *self, RequestSemaphoreAttach *request, unsigned ident);
extern int ControllerHandleRespondSemaphoreDetach(Controller *self, RespondSemaphoreDetach *respond, unsigned ident);

extern int ControllerHandleRequestSemaphoreDelete(Controller *self, RequestSemaphoreDelete *request, unsigned ident);
extern int ControllerHandleRespondSemaphoreDelete(Controller *self, RespondSemaphoreDelete *respond, unsigned ident);

extern int ControllerHandleRequestSemaphoreSignal(Controller *self, RequestSemaphoreSignal *request, unsigned ident);
extern int ControllerHandleRespondSemaphoreSignal(Controller *self, RespondSemaphoreSignal *respond, unsigned ident);

extern int ControllerHandleRequestSemaphoreWait(Controller *self, RequestSemaphoreWait *request, unsigned ident);
extern int ControllerHandleRespondSemaphoreWait(Controller *self, RespondSemaphoreWait *respond, unsigned ident);

extern int ControllerHandleRequestSemaphoreFetch(Controller *self, RequestSemaphoreFetch *request, unsigned ident);
extern int ControllerHandleRespondSemaphoreFetch(Controller *self, RespondSemaphoreFetch *respond, unsigned ident);

extern int ControllerHandleControlVariableCreate(Controller *self, ControlVariableCreate *control, unsigned ident);
extern int ControllerHandleControlVariableDelete(Controller *self, ControlVariableDelete *control, unsigned ident);
extern int ControllerHandleControlAbort(Controller *self, ControlAbort *control, unsigned ident);

extern int ControllerHandleRequestAgentAttach(Controller *self, RequestAgentAttach *request, unsigned ident);
extern int ControllerHandleRespondAgentAttach(Controller *self, RespondAgentAttach *respond, unsigned ident);

extern int ControllerHandleRequestAgentDetach(Controller *self, RequestAgentDetach *request, unsigned ident);
extern int ControllerHandleRespondAgentDetach(Controller *self, RespondAgentDetach *respond, unsigned ident);

extern int ControllerHandleRequestSpawnAttach(Controller *self, RequestSpawnAttach *request, unsigned ident);
extern int ControllerHandleRespondSpawnAttach(Controller *self, RespondSpawnAttach *respond, unsigned ident);

extern int ControllerHandleRequestSpawnDetach(Controller *self, RequestSpawnDetach *request, unsigned ident);
extern int ControllerHandleRespondSpawnDetach(Controller *self, RespondSpawnDetach *respond, unsigned ident);

extern int ControllerHandleRequestProgramStart(Controller *self, RequestProgramStart *request, unsigned ident);
extern int ControllerHandleRespondProgramStart(Controller *self, RespondProgramStart *respond, unsigned ident);

extern int ControllerHandleRequestProgramAbort(Controller *self, RequestProgramAbort *request, unsigned ident);
extern int ControllerHandleRespondProgramAbort(Controller *self, RespondProgramAbort *respond, unsigned ident);

extern int ControllerHandleRequestProgramSuspend(Controller *self, RequestProgramSuspend *request, unsigned ident);
extern int ControllerHandleRespondProgramSuspend(Controller *self, RespondProgramSuspend *respond, unsigned ident);

extern int ControllerHandleRequestProgramContinue(Controller *self, RequestProgramContinue *request, unsigned ident);
extern int ControllerHandleRespondProgramContinue(Controller *self, RespondProgramContinue *respond, unsigned ident);

extern int ControllerHandleRequestProgramExits(Controller *self, RequestProgramExits *request, unsigned ident);
extern int ControllerHandleRespondProgramExits(Controller *self, RespondProgramExits *respond, unsigned ident);

extern int ControllerHandleRequestTrace(Controller *self, RequestTrace *request, unsigned ident);
extern int ControllerHandleRespondTrace(Controller *self, RespondTrace *respond, unsigned ident);

extern int ControllerHandleRequestTraceh(Controller *self, RequestTraceh *request, unsigned ident);
extern int ControllerHandleRespondTraceh(Controller *self, RespondTraceh *respond, unsigned ident);

extern int ControllerHandleRequestPrint(Controller *self, RequestPrint *request, unsigned ident);
extern int ControllerHandleRespondPrint(Controller *self, RespondPrint *respond, unsigned ident);

extern int ControllerHandleNotifySpawnCreate(Controller *self, NotifySpawnCreate *notify, unsigned ident);
extern int ControllerHandleNotifySpawnDelete(Controller *self, NotifySpawnDelete *notify, unsigned ident);
extern int ControllerHandleNotifyAgentStart(Controller *self, NotifyAgentStart *notify, unsigned ident);
extern int ControllerHandleNotifyAgentExits(Controller *self, NotifyAgentExits *notify, unsigned ident);
extern int ControllerHandleNotifyVariableCreate(Controller *self, NotifyVariableCreate *notify, unsigned ident);
extern int ControllerHandleNotifyVariableDelete(Controller *self, NotifyVariableDelete *notify, unsigned ident);
extern int ControllerHandleNotifyVariableUpdate(Controller *self, NotifyVariableUpdate *notify, unsigned ident);
extern int ControllerHandleNotifySemaphoreCreate(Controller *self, NotifySemaphoreCreate *notify, unsigned ident);
extern int ControllerHandleNotifySemaphoreDelete(Controller *self, NotifySemaphoreDelete *notify, unsigned ident);
extern int ControllerHandleNotifySemaphoreUpdate(Controller *self, NotifySemaphoreUpdate *notify, unsigned ident);
extern int ControllerHandleNotifyUserdefined(Controller *self, NotifyUserdefined *notify, unsigned ident);
extern int ControllerHandleNotifyTraceh(Controller *self, NotifyTraceh *notify, unsigned ident);
extern int ControllerHandleNotifyUsermessage(Controller *self, NotifyUsermessage *notify, unsigned ident);

extern int ControllerHandleControl(Controller *self, Control *control, unsigned ident);
extern int ControllerHandleRequest(Controller *self, Request *request, unsigned ident);
extern int ControllerHandleRespond(Controller *self, Respond *respond, unsigned ident);
extern int ControllerHandleNotify(Controller *self, Notify *notify, unsigned ident);

extern int ControllerIssueControl(Controller *self, Control *control, unsigned ident);
extern int ControllerIssueRequest(Controller *self, Request *request, unsigned ident);
extern int ControllerIssueRespond(Controller *self, Respond *respond, unsigned ident);
extern int ControllerIssueNotify(Controller *self, Notify *notify, unsigned ident);

extern int ControllerHandleMessage(Controller *self, Message *message /*, unsigned index */);
extern int ControllerIssueMessage(Controller *self, Message *message, unsigned index);
extern int ControllerAcceptMessage(Controller *self, Message *message /*, unsigned *index */);

extern int ControllerStartProgram(Controller *self);
extern int ControllerExitsProgram(Controller *self);
extern int ControllerAbortProgram(Controller *self);

extern int ControllerCreateAgent(Controller *self, unsigned object, unsigned spawn, unsigned symbol, unsigned *agent);
extern int ControllerDeleteAgent(Controller *self, unsigned agent);

extern int ControllerExitsAgent(Controller *self, unsigned agent);
extern int ControllerStartAgent(Controller *self, unsigned agent);
extern int ControllerProcessAgent(Controller *self);

extern int ControllerCreateSpawn(Controller *self, unsigned object, unsigned agent, unsigned symbol, unsigned flags, unsigned count, SE_XBYTE *buff, unsigned size, unsigned *spawn_p);
extern int ControllerDeleteSpawn(Controller *self, unsigned spawn);
extern int ControllerProcessSpawn(Controller *self, unsigned spawn);

extern int ControllerCreateSemaphore(Controller *self, unsigned object, unsigned symbol, unsigned agent, unsigned flags, unsigned *semaphore_p);
extern int ControllerDeleteSemaphore(Controller *self, unsigned semaphore);
extern int ControllerSignalSemaphore(Controller *self, unsigned semaphore, unsigned count);
extern int ControllerWaitSemaphore(Controller *self, unsigned agent, unsigned semaphore, unsigned count);
extern int ControllerFetchSemaphore(Controller *self, unsigned semaphore, unsigned type, unsigned *size, void *value);
extern int ControllerStoreSemaphore(Controller *self, unsigned semaphore, unsigned type, unsigned size, void *value);
extern int ControllerProcessSemaphore(Controller *self, unsigned semaphore);

extern int ControllerCreateVariable(Controller *self, unsigned object, unsigned agent, unsigned symbol, unsigned flags, unsigned *variable);
extern int ControllerInitialiseVariable(Controller *self, unsigned agent, unsigned symbol, unsigned flags, unsigned variable);
extern int ControllerFinaliseVariable(Controller *self, unsigned variable);
extern int ControllerDeleteVariable(Controller *self, unsigned variable);
extern int ControllerStoreVariable(Controller *self, unsigned variable, unsigned type, unsigned size, void *value);
extern int ControllerAddVariable(Controller *self, unsigned variable, unsigned type, unsigned size, void *value);
extern int ControllerFetchVariable(Controller *self, unsigned variable, unsigned type, unsigned *size, void *value);

extern int ControllerNotifyCreateSpawn(Controller *self, unsigned ident);
extern int ControllerNotifyStartAgent(Controller *self, unsigned ident);
extern int ControllerNotifyExitsAgent(Controller *self, unsigned ident);
extern int ControllerNotifyDeleteSpawn(Controller *self, unsigned ident);
extern int ControllerNotifyCreateVariable(Controller *self, unsigned variable);
extern int ControllerNotifyUpdateVariable(Controller *self, unsigned variable);
extern int ControllerNotifyDeleteVariable(Controller *self, unsigned variable);
extern int ControllerNotifyCreateSemaphore(Controller *self, unsigned semaphore);
extern int ControllerNotifyUpdateSemaphore(Controller *self, unsigned ident);
extern int ControllerNotifyDeleteSemaphore(Controller *self, unsigned semaphore);
extern int ControllerNotifyUserdefined(Controller *self, SE_XUINT32 agent, SE_XINT64 stamp, SE_XUINT32 size, SE_XBYTE *data);
extern int ControllerNotifyUsermessage(Controller *self, SE_XUINT32 agent, SE_XINT64 stamp, SE_XUINT32 size, SE_XBYTE *data);
extern int ControllerNotifyTraceh(Controller *self, SE_XUINT32 agent, SE_XINT64 stamp, SE_XUINT32 size, SE_XBYTE *data);

extern int ControllerProfileInitialise(Controller *self);
extern int ControllerProfileFinalise(Controller *self);
extern int ControllerProfileRecord(Controller *self, SE_XUINT32 tag, SE_XUINT32 len, SE_XINT64 tik);
extern int ControllerProfileSpawn(Controller *self, unsigned spawn);
extern int ControllerProfileAwait(Controller *self, unsigned spawn);
extern int ControllerProfileStart(Controller *self, unsigned agent);
extern int ControllerProfileExits(Controller *self, unsigned agent);
extern int ControllerProfileCreateVariable(Controller *self, unsigned variable);
extern int ControllerProfileDeleteVariable(Controller *self, unsigned variable);
extern int ControllerProfileCreateSemaphore(Controller *self, unsigned semaphore);
extern int ControllerProfileDeleteSemaphore(Controller *self, unsigned semaphore);
extern int ControllerProfileUserdefined(Controller *self, SE_XUINT32 agent, SE_XINT64 stamp, SE_XUINT32 size, SE_XBYTE *data); 
extern int ControllerProfileUsermessage(Controller *self, SE_XUINT32 agent, SE_XINT64 stamp, SE_XUINT32 size, SE_XBYTE *data); 

extern int ControllerAggregateMessage(Controller *self, Message *message);
extern int ControllerAggregateFlush(Controller *self);

#define SE_ERROR_CONTROLLER_ARGUMENTS              ((SE_ERROR_CONTROLLER) + (0X0001))
#define SE_ERROR_CONTROLLER_UNKNOWN_RANK           ((SE_ERROR_CONTROLLER) + (0X0002))
#define SE_ERROR_CONTROLLER_RANK_SNAFU             ((SE_ERROR_CONTROLLER) + (0X0003))
#define SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY       ((SE_ERROR_CONTROLLER) + (0X0004))
#define SE_ERROR_CONTROLLER_EXHAUSTED_CONTAINERS   ((SE_ERROR_CONTROLLER) + (0X0005)) 
#define SE_ERROR_CONTROLLER_EXHAUSTED_PORTS        ((SE_ERROR_CONTROLLER) + (0X0006))
#define SE_ERROR_CONTROLLER_REQUEST_IDENT_SNAFU    ((SE_ERROR_CONTROLLER) + (0X0007))
#define SE_ERROR_CONTROLLER_CONTROL_IDENT_SNAFU    ((SE_ERROR_CONTROLLER) + (0X0008))
#define SE_ERROR_CONTROLLER_RESPOND_IDENT_SNAFU    ((SE_ERROR_CONTROLLER) + (0X000A))
#define SE_ERROR_CONTROLLER_NOSUCH_AGENT           ((SE_ERROR_CONTROLLER) + (0X000B))
#define SE_ERROR_CONTROLLER_NOSUCH_SPAWN           ((SE_ERROR_CONTROLLER) + (0X000C))
#define SE_ERROR_CONTROLLER_NOSUCH_VARIABLE        ((SE_ERROR_CONTROLLER) + (0X000D))
#define SE_ERROR_CONTROLLER_NOSUCH_SEMAPHORE       ((SE_ERROR_CONTROLLER) + (0X000E))
#define SE_ERROR_CONTROLLER_NOTIFY_IDENT_SNAFU     ((SE_ERROR_CONTROLLER) + (0X000A))
#define SE_ERROR_CONTROLLER_CANNOT_START           ((SE_ERROR_CONTROLLER) + (0X0011))
#define SE_ERROR_CONTROLLER_ILLEGAL_RESPOND        ((SE_ERROR_CONTROLLER) + (0X0012))
#define SE_ERROR_CONTROLLER_ILLEGAL_REQUEST        ((SE_ERROR_CONTROLLER) + (0X0013))
#define SE_ERROR_CONTROLLER_CANNOT_ABORT           ((SE_ERROR_CONTROLLER) + (0X0014))
#define SE_ERROR_CONTROLLER_CANNOT_SUSPEND         ((SE_ERROR_CONTROLLER) + (0X0015))
#define SE_ERROR_CONTROLLER_CANNOT_CONTINUE        ((SE_ERROR_CONTROLLER) + (0X0016))
#define SE_ERROR_CONTROLLER_CANNOT_EXITS           ((SE_ERROR_CONTROLLER) + (0X0017))
#define SE_ERROR_CONTROLLER_UNKNOWN_MANIFEST       ((SE_ERROR_CONTROLLER) + (0X0018))
#define SE_ERROR_CONTROLLER_EXHAUSTED_AGENTS       ((SE_ERROR_CONTROLLER) + (0X0019))
#define SE_ERROR_CONTROLLER_EXHAUSTED_SIMULATERS   ((SE_ERROR_CONTROLLER) + (0X001A))
#define SE_ERROR_CONTROLLER_EXHAUSTED_SPAWNS       ((SE_ERROR_CONTROLLER) + (0X001B))
#define SE_ERROR_CONTROLLER_EXHAUSTED_OBJECTS      ((SE_ERROR_CONTROLLER) + (0X001C))
#define SE_ERROR_CONTROLLER_EXHAUSTED_SEMAPHORES   ((SE_ERROR_CONTROLLER) + (0X001C))
#define SE_ERROR_CONTROLLER_EXHAUSTED_VARIABLES    ((SE_ERROR_CONTROLLER) + (0X001D))
#define SE_ERROR_CONTROLLER_EXHAUSTED_STRINGS      ((SE_ERROR_CONTROLLER) + (0X001E))
#define SE_ERROR_CONTROLLER_STORE_TYPE_ERROR       ((SE_ERROR_CONTROLLER) + (0X001F))
#define SE_ERROR_CONTROLLER_STORE_STRING_OVERFLOW  ((SE_ERROR_CONTROLLER) + (0X0020))
#define SE_ERROR_CONTROLLER_STORE_UNKNOWN_TYPE     ((SE_ERROR_CONTROLLER) + (0X0021))
#define SE_ERROR_CONTROLLER_FETCH_TYPE_ERROR       ((SE_ERROR_CONTROLLER) + (0X0022))
#define SE_ERROR_CONTROLLER_FETCH_UNKNOWN_TYPE     ((SE_ERROR_CONTROLLER) + (0X0023))
#define SE_ERROR_CONTROLLER_UNHANDLED_MESSAGE      ((SE_ERROR_CONTROLLER) + (0X0024))
#define SE_ERROR_CONTROLLER_EXHAUSTED_BUFFERS      ((SE_ERROR_CONTROLLER) + (0X0025))
#define SE_ERROR_CONTROLLER_UNKNOWN                ((SE_ERROR_CONTROLLER) + (0X0026))
#define SE_ERROR_CONTROLLER_ILLEGAL_CLUSTER_TYPE   ((SE_ERROR_CONTROLLER) + (0X0027))

#endif

/***********************************************************************
 * EOF
 ***********************************************************************/
