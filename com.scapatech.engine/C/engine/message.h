/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of messages
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1998/08/04 LJC Outline Implementation
 *
 ***********************************************************************/

#ifndef __MESSAGE_H__
#define __MESSAGE_H__

#include "engine.h"

#define COUNT_NULL             ((unsigned) (NONE))
#define INDEX_NULL             ((unsigned) (NONE))
#define IDENT_NULL             (INDEX_NULL)

#define IDENT_BITS_SIMULATER   (0X000000FF)
#define IDENT_MASK_SIMULATER   (~ (IDENT_BITS_SIMULATER))
#define IDENT_SHFT_SIMULATER   (0)
#define IDENT_BITS_CONTAINER   (0X0000FF00)
#define IDENT_MASK_CONTAINER   (~ (IDENT_BITS_CONTAINER))
#define IDENT_SHFT_CONTAINER   (8)
#define IDENT_BITS_CONTROLLER  (0X00FF0000)
#define IDENT_MASK_CONTROLLER  (~ (IDENT_BITS_CONTROLLER))
#define IDENT_SHFT_CONTROLLER  (16)

#define IDENT_CLR(IDENT_i)((IDENT_i) = 0)
#define IDENT_CLR_SIMULATER(IDENT_i) ((IDENT_i) = ((IDENT_i) & (IDENT_MASK_SIMULATER)))
#define IDENT_SET_SIMULATER(IDENT_i, IDENT_j) ((IDENT_i) = ((IDENT_i) & (IDENT_MASK_SIMULATER)) | ((IDENT_j) & (IDENT_BITS_SIMULATER)))
#define IDENT_GET_SIMULATER(IDENT_i) (((IDENT_i) & (IDENT_BITS_SIMULATER)))

#define IDENT_CLR_CONTAINER(IDENT_i) ((IDENT_i) = ((IDENT_i) & (IDENT_MASK_CONTAINER)))
#define IDENT_SET_CONTAINER(IDENT_i, IDENT_j) ((IDENT_i) = ((IDENT_i) & (IDENT_MASK_CONTAINER)) | (((IDENT_j) << (IDENT_SHFT_CONTAINER)) & (IDENT_BITS_CONTAINER)))
#define IDENT_GET_CONTAINER(IDENT_i) (((IDENT_i) & (IDENT_BITS_CONTAINER)) >> (IDENT_SHFT_CONTAINER))

#define IDENT_CLR_CONTROLLER(IDENT_i) ((IDENT_i) = ((IDENT_i) & (IDENT_MASK_CONTROLLER)))
#define IDENT_SET_CONTROLLER(IDENT_i, IDENT_j) ((IDENT_i) = ((IDENT_i) & (IDENT_MASK_CONTROLLER)) | (((IDENT_j) << (IDENT_SHFT_CONTROLLER)) & (IDENT_BITS_CONTROLLER)))
#define IDENT_GET_CONTROLLER(IDENT_i) (((IDENT_i) & (IDENT_BITS_CONTROLLER)) >> (IDENT_SHFT_CONTROLLER))

#define MESSAGE_CLASS (0XF000)

#define MESSAGE_CONTROL (0X0000)
#define MESSAGE_REQUEST (0X1000)
#define MESSAGE_RESPOND (0X2000)
#define MESSAGE_NOTIFY  (0X4000)

#define MESSAGE_REQUEST_REFLECT (MESSAGE_REQUEST | (0X00))
#define MESSAGE_RESPOND_REFLECT (MESSAGE_RESPOND | (0X00))

#define MESSAGE_REQUEST_EXITS  (MESSAGE_REQUEST | (0X01))
#define MESSAGE_RESPOND_EXITS  (MESSAGE_RESPOND | (0X01))
#define MESSAGE_REQUEST_SPAWN  (MESSAGE_REQUEST | (0X02))
#define MESSAGE_RESPOND_SPAWN  (MESSAGE_RESPOND | (0X02))
#define MESSAGE_REQUEST_AWAIT  (MESSAGE_REQUEST | (0X03))
#define MESSAGE_RESPOND_AWAIT  (MESSAGE_RESPOND | (0X03))

#define MESSAGE_REQUEST_AGENT_EXIT   (MESSAGE_REQUEST_EXITS)
#define MESSAGE_RESPOND_AGENT_EXIT   (MESSAGE_RESPOND_EXITS)
#define MESSAGE_REQUEST_AGENT_SPAWN  (MESSAGE_REQUEST_SPAWN)
#define MESSAGE_RESPOND_AGENT_SPAWN  (MESSAGE_RESPOND_SPAWN)
#define MESSAGE_REQUEST_AGENT_AWAIT  (MESSAGE_REQUEST_AWAIT)
#define MESSAGE_RESPOND_AGENT_AWAIT  (MESSAGE_RESPOND_AWAIT)

#define MESSAGE_REQUEST_AGENT_ATTACH (MESSAGE_REQUEST | (0X04)) /* exported */
#define MESSAGE_RESPOND_AGENT_ATTACH (MESSAGE_RESPOND | (0X04)) /* exported */
#define MESSAGE_REQUEST_AGENT_DETACH (MESSAGE_REQUEST | (0X05)) /* exported */
#define MESSAGE_RESPOND_AGENT_DETACH (MESSAGE_RESPOND | (0X05)) /* exported */

#define MESSAGE_REQUEST_VARIABLE_CREATE (MESSAGE_REQUEST | (0X06)) 
#define MESSAGE_RESPOND_VARIABLE_CREATE (MESSAGE_RESPOND | (0X06))
#define MESSAGE_REQUEST_VARIABLE_ATTACH (MESSAGE_REQUEST | (0X07)) /* exported */
#define MESSAGE_RESPOND_VARIABLE_ATTACH (MESSAGE_RESPOND | (0X07)) /* exported */
#define MESSAGE_REQUEST_VARIABLE_DELETE (MESSAGE_REQUEST | (0X08))
#define MESSAGE_RESPOND_VARIABLE_DELETE (MESSAGE_RESPOND | (0X08))
#define MESSAGE_REQUEST_VARIABLE_DETACH (MESSAGE_REQUEST | (0X09)) /* exported */
#define MESSAGE_RESPOND_VARIABLE_DETACH (MESSAGE_RESPOND | (0X09)) /* exported */
#define MESSAGE_REQUEST_VARIABLE_FETCH  (MESSAGE_REQUEST | (0X0A)) /* exported */
#define MESSAGE_RESPOND_VARIABLE_FETCH  (MESSAGE_RESPOND | (0X0A)) /* exported */
#define MESSAGE_REQUEST_VARIABLE_STORE  (MESSAGE_REQUEST | (0X0B)) /* exported */
#define MESSAGE_RESPOND_VARIABLE_STORE  (MESSAGE_RESPOND | (0X0B)) /* exported */

#define MESSAGE_REQUEST_SEMAPHORE_CREATE (MESSAGE_REQUEST | (0X0C))
#define MESSAGE_RESPOND_SEMAPHORE_CREATE (MESSAGE_RESPOND | (0X0C))
#define MESSAGE_REQUEST_SEMAPHORE_ATTACH (MESSAGE_REQUEST | (0X0D)) /* exported */
#define MESSAGE_RESPOND_SEMAPHORE_ATTACH (MESSAGE_RESPOND | (0X0D)) /* exported */
#define MESSAGE_REQUEST_SEMAPHORE_DELETE (MESSAGE_REQUEST | (0X0E)) /* exported */
#define MESSAGE_RESPOND_SEMAPHORE_DELETE (MESSAGE_RESPOND | (0X0E)) /* exported */
#define MESSAGE_REQUEST_SEMAPHORE_DETACH (MESSAGE_REQUEST | (0X0F)) /* exported */
#define MESSAGE_RESPOND_SEMAPHORE_DETACH (MESSAGE_RESPOND | (0X0F)) /* exported */
#define MESSAGE_REQUEST_SEMAPHORE_SIGNAL (MESSAGE_REQUEST | (0X10)) /* exported */
#define MESSAGE_RESPOND_SEMAPHORE_SIGNAL (MESSAGE_RESPOND | (0X10)) /* exported */
#define MESSAGE_REQUEST_SEMAPHORE_WAIT   (MESSAGE_REQUEST | (0X11)) /* exported */
#define MESSAGE_RESPOND_SEMAPHORE_WAIT   (MESSAGE_RESPOND | (0X11)) /* exported */

#define MESSAGE_REQUEST_SPAWN_ATTACH (MESSAGE_REQUEST | (0X12)) /* exported */
#define MESSAGE_RESPOND_SPAWN_ATTACH (MESSAGE_RESPOND | (0X12)) /* exported */
#define MESSAGE_REQUEST_SPAWN_DETACH (MESSAGE_REQUEST | (0X13)) /* exported */
#define MESSAGE_RESPOND_SPAWN_DETACH (MESSAGE_RESPOND | (0X13)) /* exported */

#define MESSAGE_REQUEST_PROGRAM_START    (MESSAGE_REQUEST | (0X14)) /* exported */
#define MESSAGE_RESPOND_PROGRAM_START    (MESSAGE_RESPOND | (0X14)) /* exported */
#define MESSAGE_REQUEST_PROGRAM_ABORT    (MESSAGE_REQUEST | (0X15)) /* exported */
#define MESSAGE_RESPOND_PROGRAM_ABORT    (MESSAGE_RESPOND | (0X15)) /* exported */
#define MESSAGE_REQUEST_PROGRAM_SUSPEND  (MESSAGE_REQUEST | (0X16)) /* exported */
#define MESSAGE_RESPOND_PROGRAM_SUSPEND  (MESSAGE_RESPOND | (0X16)) /* exported */
#define MESSAGE_REQUEST_PROGRAM_CONTINUE (MESSAGE_REQUEST | (0X17)) /* exported */
#define MESSAGE_RESPOND_PROGRAM_CONTINUE (MESSAGE_RESPOND | (0X17)) /* exported */
#define MESSAGE_REQUEST_PROGRAM_EXITS    (MESSAGE_REQUEST | (0X18)) /* exported */
#define MESSAGE_RESPOND_PROGRAM_EXITS    (MESSAGE_RESPOND | (0X18)) /* exported */

#define MESSAGE_REQUEST_TRACE            (MESSAGE_REQUEST | (0X19))
#define MESSAGE_RESPOND_TRACE            (MESSAGE_RESPOND | (0X19))
#define MESSAGE_REQUEST_PRINT            (MESSAGE_REQUEST | (0X20))
#define MESSAGE_RESPOND_PRINT            (MESSAGE_RESPOND | (0X20))

#define MESSAGE_REQUEST_SEMAPHORE_FETCH  (MESSAGE_REQUEST | (0X21)) /* exported */
#define MESSAGE_RESPOND_SEMAPHORE_FETCH  (MESSAGE_RESPOND | (0X21)) /* exported */

#define MESSAGE_REQUEST_SEMAPHORE_STORE  (MESSAGE_REQUEST | (0X22)) /* exported */
#define MESSAGE_RESPOND_SEMAPHORE_STORE  (MESSAGE_RESPOND | (0X22)) /* exported */

#define MESSAGE_REQUEST_VARIABLE_FETCHADD  (MESSAGE_REQUEST | (0X23)) /* exported */
#define MESSAGE_RESPOND_VARIABLE_FETCHADD  (MESSAGE_RESPOND | (0X23)) /* exported */

#define MESSAGE_REQUEST_TRACEH            (MESSAGE_REQUEST | (0X24))
#define MESSAGE_RESPOND_TRACEH            (MESSAGE_RESPOND | (0X24))

/* MAXIMUM VALUES - FOR CHECKING BYTE ORDERING */
#define MESSAGE_REQUEST_MAX		0X24
#define MESSAGE_RESPOND_MAX		0X24

#define MESSAGE_CONTROL_FAILED           (MESSAGE_CONTROL | (0X00)) /* exported */
#define MESSAGE_CONTROL_FINISH           (MESSAGE_CONTROL | (0X01)) /* exported */
#define MESSAGE_CONTROL_VARIABLE_CREATE  (MESSAGE_CONTROL | (0X02))
#define MESSAGE_CONTROL_VARIABLE_UPDATE  (MESSAGE_CONTROL | (0X03))
#define MESSAGE_CONTROL_VARIABLE_DELETE  (MESSAGE_CONTROL | (0X04))
#define MESSAGE_CONTROL_ABORT            (MESSAGE_CONTROL | (0X05))

#define MESSAGE_NOTIFY_SPAWN_CREATE      (MESSAGE_NOTIFY |  (0X00))
#define MESSAGE_NOTIFY_SPAWN_DELETE      (MESSAGE_NOTIFY |  (0X01))
#define MESSAGE_NOTIFY_AGENT_START       (MESSAGE_NOTIFY |  (0X02))
#define MESSAGE_NOTIFY_AGENT_EXITS       (MESSAGE_NOTIFY |  (0X03))
#define MESSAGE_NOTIFY_VARIABLE_CREATE   (MESSAGE_NOTIFY |  (0X04))
#define MESSAGE_NOTIFY_VARIABLE_DELETE   (MESSAGE_NOTIFY |  (0X05))
#define MESSAGE_NOTIFY_VARIABLE_UPDATE   (MESSAGE_NOTIFY |  (0X06))
#define MESSAGE_NOTIFY_SEMAPHORE_CREATE  (MESSAGE_NOTIFY |  (0X07))
#define MESSAGE_NOTIFY_SEMAPHORE_DELETE  (MESSAGE_NOTIFY |  (0X08))
#define MESSAGE_NOTIFY_SEMAPHORE_UPDATE  (MESSAGE_NOTIFY |  (0X09))
#define MESSAGE_NOTIFY_USERDEFINED       (MESSAGE_NOTIFY |  (0X10))
#define MESSAGE_NOTIFY_USERMESSAGE       (MESSAGE_NOTIFY |  (0X11))
#define MESSAGE_NOTIFY_TRACEH       (MESSAGE_NOTIFY |  (0X12))

/* MAXIMUM VALUE - FOR CHECKING BYTE ORDERING */
#define MESSAGE_NOTIFY_MAX		0X12

#define MESSAGE_SIZE_LIMIT (4 * 1024)
#define MESSAGE_HEAD_LIMIT (4 * 2)
#define MESSAGE_BODY_LIMIT (4 * 4)
#define MESSAGE_TAIL_LIMIT ((MESSAGE_SIZE_LIMIT) - ((MESSAGE_HEAD_LIMIT) + (MESSAGE_BODY_LIMIT)))
#define MESSAGE_BYTE_MINIM ((MESSAGE_HEAD_LIMIT) + (MESSAGE_BODY_LIMIT))
#define MESSAGE_BYTE_MAXIM ((MESSAGE_HEAD_LIMIT) + (MESSAGE_BODY_LIMIT) + (MESSAGE_TAIL_LIMIT))

typedef struct _Header
{
  SE_XUINT16 len;
  SE_XUINT16 type;
  SE_XUINT32 ident;
} Header;

typedef struct _Message
{
  Header head;

  SE_XUINT32 pad1;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;

  SE_XBYTE   tail[MESSAGE_TAIL_LIMIT];
} Message;

typedef Message Control;
typedef Message Request;
typedef Message Respond;
typedef Message Notify;

typedef struct _RequestAgentExit
{
  Header head;

  SE_XUINT32 ident;
  SE_XINT32  code;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RequestAgentExit;

typedef struct _RespondAgentExit
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 ident;
  SE_XUINT32 index;
  SE_XUINT32 size;

  SE_XBYTE   tail[MESSAGE_TAIL_LIMIT]; /* agent */
} RespondAgentExit;

typedef struct _RequestAgentSpawn
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 symbol;
  SE_XUINT16 flags;
  SE_XUINT16 count;
  SE_XUINT32 size;

  SE_XBYTE   tail[MESSAGE_TAIL_LIMIT]; /* agent */
} RequestAgentSpawn;

typedef struct _RespondAgentSpawn
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 ident;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondAgentSpawn;

typedef struct _RequestAgentAwait
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 ident;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RequestAgentAwait;

typedef struct _RespondAgentAwait
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondAgentAwait;

typedef struct _RequestVariableCreate
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 symbol;
  SE_XUINT32 flags;
  SE_XUINT32 pad4;
} RequestVariableCreate;

typedef struct _RespondVariableCreate
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 ident;
  SE_XUINT32 agent; /* restricted significance */
  SE_XUINT32 flags; /* restricted significance */
} RespondVariableCreate;

typedef struct _RequestVariableAttach
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 ident;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RequestVariableAttach;

typedef struct _RespondVariableAttach
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondVariableAttach;

typedef struct _RequestVariableDetach
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 ident;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RequestVariableDetach;

typedef struct _RespondVariableDetach
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondVariableDetach;

typedef struct _RequestVariableDelete
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 ident;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RequestVariableDelete;

typedef struct _RespondVariableDelete
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 ident;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondVariableDelete;

typedef struct _RequestVariableFetch
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 ident;
  SE_XUINT32 type;
  SE_XUINT32 pad4;
} RequestVariableFetch;

typedef struct _RespondVariableFetch
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 type;
  SE_XUINT32 size;

  SE_XBYTE   tail[MESSAGE_TAIL_LIMIT]; /* value */
} RespondVariableFetch;

typedef struct _RequestSemaphoreFetch
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 ident;
  SE_XUINT32 type;
  SE_XUINT32 pad4;
} RequestSemaphoreFetch;

typedef struct _RespondSemaphoreFetch
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 type;
  SE_XUINT32 size;

  SE_XBYTE   tail[MESSAGE_TAIL_LIMIT]; /* value */
} RespondSemaphoreFetch;

typedef struct _RequestVariableStore
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 ident;
  SE_XUINT32 type;
  SE_XUINT32 size;

  SE_XBYTE tail[MESSAGE_TAIL_LIMIT]; /* value */
} RequestVariableStore;

typedef struct _RespondVariableStore
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondVariableStore;

typedef struct _RequestVariableFetchAdd
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 ident;
  SE_XUINT32 type;
  SE_XUINT32 size;

  SE_XBYTE tail[MESSAGE_TAIL_LIMIT]; /* value */
} RequestVariableFetchAdd;

typedef struct _RespondVariableFetchAdd
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 type;
  SE_XUINT32 size;

  SE_XBYTE   tail[MESSAGE_TAIL_LIMIT]; /* value */
} RespondVariableFetchAdd;

typedef struct _RequestSemaphoreStore
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 ident;
  SE_XUINT32 type;
  SE_XUINT32 size;

  SE_XBYTE tail[MESSAGE_TAIL_LIMIT]; /* value */
} RequestSemaphoreStore;

typedef struct _RespondSemaphoreStore
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondSemaphoreStore;

typedef struct _RequestSemaphoreCreate
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 symbol;
  SE_XUINT32 flags;
  SE_XUINT32 pad4;
} RequestSemaphoreCreate;

typedef struct _RespondSemaphoreCreate
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 ident;
  SE_XUINT32 agent;  /* restricted significance */
  SE_XUINT32 flags;  /* restricted significance */
} RespondSemaphoreCreate;

typedef struct _RequestSemaphoreAttach
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 ident;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RequestSemaphoreAttach;

typedef struct _RespondSemaphoreAttach
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondSemaphoreAttach;

typedef struct _RequestSemaphoreDetach
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 ident;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RequestSemaphoreDetach;

typedef struct _RespondSemaphoreDetach
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondSemaphoreDetach;

typedef struct _RequestSemaphoreDelete
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 ident;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RequestSemaphoreDelete;

typedef struct _RespondSemaphoreDelete
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 ident;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondSemaphoreDelete;

typedef struct _RequestSemaphoreSignal
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 ident;
  SE_XUINT32 count;
  SE_XUINT32 pad4;
} RequestSemaphoreSignal;

typedef struct _RespondSemaphoreSignal
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondSemaphoreSignal;

typedef struct _RequestSemaphoreWait
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 ident;
  SE_XUINT32 count;
  SE_XUINT32 pad4;
} RequestSemaphoreWait;

typedef struct _RespondSemaphoreWait
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondSemaphoreWait;

typedef struct _RequestSpawnAttach
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 ident;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RequestSpawnAttach;

typedef struct _RespondSpawnAttach
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondSpawnAttach;

typedef struct _RequestSpawnDetach
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 ident;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RequestSpawnDetach;

typedef struct _RespondSpawnDetach
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondSpawnDetach;

typedef struct _RequestAgentAttach
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 ident;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RequestAgentAttach;

typedef struct _RespondAgentAttach
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondAgentAttach;

typedef struct _RequestAgentDetach
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 ident;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RequestAgentDetach;

typedef struct _RespondAgentDetach
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondAgentDetach;

typedef struct _RequestProgramStart
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RequestProgramStart;

typedef struct _RespondProgramStart
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondProgramStart;

typedef struct _RequestProgramExits
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RequestProgramExits;

typedef struct _RespondProgramExits
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondProgramExits;

typedef struct _RequestProgramAbort
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RequestProgramAbort;

typedef struct _RespondProgramAbort
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondProgramAbort;

typedef struct _RequestProgramSuspend
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RequestProgramSuspend;

typedef struct _RespondProgramSuspend
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondProgramSuspend;

typedef struct _RequestProgramContinue
{
  Header head;

  SE_XUINT32 agent;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RequestProgramContinue;

typedef struct _RespondProgramContinue
{
  Header head;

  SE_XINT32  status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} RespondProgramContinue;

typedef struct _RequestTrace
{
  Header head;

  SE_XUINT32 agent; /* agent which makes request */
  SE_XUINT32 lo32;  /* timestamp lo 32 bits      */
  SE_XUINT32 hi32;  /* timestamp hi 32 bits      */
  SE_XUINT32 size;  /* number of bytes in tail   */

  SE_XBYTE   tail[MESSAGE_TAIL_LIMIT];
} RequestTrace;

typedef struct _RespondTrace
{
  Header head;

  SE_XUINT32 status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;

} RespondTrace;

typedef struct _RequestTraceh
{
  Header head;

  SE_XUINT32 agent; /* agent which makes request */
  SE_XUINT32 lo32;  /* timestamp lo 32 bits      */
  SE_XUINT32 hi32;  /* timestamp hi 32 bits      */
  SE_XUINT32 size;  /* number of bytes in tail   */

  SE_XBYTE   tail[MESSAGE_TAIL_LIMIT];
} RequestTraceh;

typedef struct _RespondTraceh
{
  Header head;

  SE_XUINT32 status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;

} RespondTraceh;

typedef struct _RequestPrint
{
  Header head;

  SE_XUINT32 agent; /* agent which makes request */
  SE_XUINT32 lo32;  /* timestamp lo 32 bits      */
  SE_XUINT32 hi32;  /* timestamp hi 32 bits      */
  SE_XUINT32 size;  /* number of bytes in tail   */

  SE_XBYTE   tail[MESSAGE_TAIL_LIMIT];
} RequestPrint;

typedef struct _RespondPrint
{
  Header head;

  SE_XUINT32 status;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;

} RespondPrint;

typedef struct _ControlFinish
{
  Header head;

  SE_XUINT32 pad1;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} ControlFinish;

typedef struct _ControlFailed
{
  Header head;

  SE_XUINT32 code;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 size;

  SE_XBYTE   tail[MESSAGE_TAIL_LIMIT]; /* text */
} ControlFailed;

typedef struct _ControlVariableCreate
{
  Header head;

  SE_XUINT32 ident;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} ControlVariableCreate;

typedef struct _ControlVariableUpdate
{
  Header head;

  SE_XUINT32 ident;
  SE_XUINT32 type;
  SE_XUINT32 pad3;
  SE_XUINT32 size;

  SE_XBYTE tail[MESSAGE_TAIL_LIMIT]; /* value */
} ControlVariableUpdate;

typedef struct _ControlVariableDelete
{
  Header head;

  SE_XUINT32 ident;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} ControlVariableDelete;

typedef struct _ControlAbort
{
  Header head;

  SE_XUINT32 pad1;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} ControlAbort;

typedef struct _NotifySpawnCreate
{
  Header head;

  SE_XUINT32 ident;
  SE_XUINT32 pad2;
  SE_XUINT32 symbol;
  SE_XUINT32 agent;
} NotifySpawnCreate;

typedef struct _NotifySpawnDelete
{
  Header head;

  SE_XUINT32 ident;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} NotifySpawnDelete;

typedef struct _NotifyAgentStart
{
  Header head;

  SE_XUINT32 ident;
  SE_XUINT32 pad2;
  SE_XUINT32 symbol;
  SE_XUINT32 spawn;
} NotifyAgentStart;

typedef struct _NotifyAgentExits
{
  Header head;

  SE_XUINT32 ident;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} NotifyAgentExits;

typedef struct _NotifyVariableCreate
{
  Header head;

  SE_XUINT32 ident;
  SE_XUINT32 pad2;
  SE_XUINT32 symbol;
  SE_XUINT32 agent;
} NotifyVariableCreate;

typedef struct _NotifyVariableDelete
{
  Header head;

  SE_XUINT32 ident;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} NotifyVariableDelete;

typedef struct _NotifyVariableUpdate
{
  Header head;

  SE_XUINT32 ident;
  SE_XUINT32 pad2;
  SE_XUINT32 type;
  SE_XUINT32 size;

  SE_XBYTE   tail[MESSAGE_TAIL_LIMIT];
} NotifyVariableUpdate;

typedef struct _NotifySemaphoreCreate
{
  Header head;

  SE_XUINT32 ident;
  SE_XUINT32 pad2;
  SE_XUINT32 symbol;
  SE_XUINT32 agent;
} NotifySemaphoreCreate;

typedef struct _NotifySemaphoreDelete
{
  Header head;

  SE_XUINT32 ident;
  SE_XUINT32 pad2;
  SE_XUINT32 pad3;
  SE_XUINT32 pad4;
} NotifySemaphoreDelete;

typedef struct _NotifySemaphoreUpdate
{
  Header head;

  SE_XUINT32 ident;
  SE_XUINT32 pad2;
  SE_XUINT32 count;
  SE_XUINT32 await;
} NotifySemaphoreUpdate;

typedef struct _NotifyUserdefined
{
  Header head;

  SE_XUINT32 ident; /* convention breaker        */
  SE_XUINT32 lo32;  /* timestamp lo 32 bits      */
  SE_XUINT32 hi32;  /* timestamp hi 32 bits      */
  SE_XUINT32 size;  /* number of bytes in tail   */

  SE_XBYTE   tail[MESSAGE_TAIL_LIMIT];
} NotifyUserdefined;

typedef struct _NotifyTraceh
{
  Header head;

  SE_XUINT32 ident; /* convention breaker        */
  SE_XUINT32 lo32;  /* timestamp lo 32 bits      */
  SE_XUINT32 hi32;  /* timestamp hi 32 bits      */
  SE_XUINT32 size;  /* number of bytes in tail   */

  SE_XBYTE   tail[MESSAGE_TAIL_LIMIT];
} NotifyTraceh;

typedef struct _NotifyUsermessage
{
  Header head;

  SE_XUINT32 ident; /* convention breaker        */
  SE_XUINT32 lo32;  /* timestamp lo 32 bits      */
  SE_XUINT32 hi32;  /* timestamp hi 32 bits      */
  SE_XUINT32 size;  /* number of bytes in tail   */

  SE_XBYTE   tail[MESSAGE_TAIL_LIMIT];
} NotifyUsermessage;

extern int MessageSend(SE_XChannel *channel, Message *message);
extern int MessageRecv(SE_XChannel *channel, Message *message);
extern int MessageCopy(Message *dst, Message *src);
extern int MessageToNeutral(Message *message);
extern int MessageToNative(Message *message);
extern int MessageTailToNeutral(Message *message);
extern int MessageTailToNative(Message *message);

#endif

/***********************************************************************
 * EOF
 ***********************************************************************/
