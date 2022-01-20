/***********************************************************************
 * Copyright (C) Scapa Technologies Limited 1999
 *
 * Component: ScaPA Engine
 * Overview:  Definition of extension component interface
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1999/07/15 LJC
 *            2001/06/25 LJC Added block type definitions
 *
 ***********************************************************************/

#ifndef __SE_COMPONENT_H__
#define __SE_COMPONENT_H__

#include <system.h>

/*----------------------------------------
 * Primitive type definitions
 *----------------------------------------*/

#define SE_UNDEF_T  (0)
#define SE_BYTE_T   (1)
#define SE_SHORT_T  (2)
#define SE_INT_T    (3)
#define SE_LONG_T   (4)
#define SE_FLOAT_T  (5)
#define SE_DOUBLE_T (6)
#define SE_OPAQUE_T (7)

typedef SE_XBYTE   SE_BYTE;
typedef SE_XINT16  SE_SHORT;
typedef SE_XINT32  SE_INT;
typedef SE_XINT64  SE_LONG;
typedef SE_XFLOAT  SE_FLOAT;
typedef SE_XDOUBLE SE_DOUBLE;
typedef void      *SE_POINTER;

typedef SE_POINTER    SE_OPAQUE; /* alias for pointer */

/*----------------------------------------
 * Composite type definitions
 *----------------------------------------*/

#define SE_STRING_T      (8)
#define SE_VARIABLE_T    (9)
#define SE_SEMAPHORE_T  (10)
#define SE_SPAWN_T      (11)
#define SE_AGENT_T      (12)
#define SE_BLOCK_T      (13)

typedef struct
{
  SE_INT  size;
  SE_BYTE data[1];
} SE_STRING;

typedef SE_INT SE_VARIABLE;
typedef SE_INT SE_SEMAPHORE;
typedef SE_INT SE_SPAWN;
typedef SE_INT SE_AGENT;

typedef struct
{
  SE_INT  size;
  SE_BYTE data[1];
} SE_BLOCK;

/*----------------------------------------
 * generic value as type, union - note that
 * string needs special allocation and also
 * initialisation
 * block needs special allocation and also
 * initialisation
 *----------------------------------------*/

typedef struct
{
  SE_INT type;
  union
  {
    SE_BYTE as_byte;
    SE_SHORT as_short;
    SE_INT as_int;
    SE_LONG as_long;
    SE_FLOAT as_float;
    SE_DOUBLE as_double;
    SE_POINTER as_opaque;
    SE_STRING as_string;
    SE_VARIABLE as_variable;
    SE_SEMAPHORE as_semaphore;
    SE_SPAWN as_spawn;
    SE_AGENT as_agent;
    SE_BLOCK as_block;
  } value;
} SE_VALUE;

/*----------------------------------------
 * generic reference as type, pointer
 *----------------------------------------*/

typedef struct
{
  SE_INT type;
  SE_POINTER pvalue;
} SE_REFER;

typedef SE_REFER SE_REFERENCE; /* alias for refer */

/*----------------------------------------
 * engine constants
 *----------------------------------------*/

#define SE_SPAWN_VISIBLE    (0X01)
#define SE_SPAWN_LOCAL      (0X02)
#define SE_SPAWN_GLOBAL     (0X04)
#define SE_SPAWN_SHARE      (0X06)
#define SE_SPAWN_FOREGROUND (0X08)
#define SE_SPAWN_DEFAULT (SE_SPAWN_GLOBAL)

#define SE_VARIABLE_VISIBLE (0X01)
#define SE_VARIABLE_LOCAL   (0X02)
#define SE_VARIABLE_GLOBAL  (0X04)
#define SE_VARIABLE_SHARE   (0X06)
#define SE_VARIABLE_DEFAULT (SE_VARIABLE_GLOBAL)

#define SE_SEMAPHORE_VISIBLE (0X01)
#define SE_SEMAPHORE_LOCAL   (0X02)
#define SE_SEMAPHORE_GLOBAL  (0X04)
#define SE_SEMAPHORE_SHARE   (0X06)
#define SE_SEMAPHORE_DEFAULT (SE_SEMAPHORE_GLOBAL)

#define SE_SYMBOL_NULL (-1)
#define SE_CONSTANT_NULL (-1)
#define SE_MANIFEST_NULL (-1)

/*----------------------------------------
 * finder flags
 *----------------------------------------*/

#define SE_FINDER_SYMBOL    (0)
#define SE_FINDER_CONSTANT  (1)
#define SE_FINDER_MANIFEST  (2)
#define SE_FINDER_COMPONENT (3)
#define SE_FINDER_PROCEDURE (4)

/*----------------------------------------
 * random flags
 *----------------------------------------*/

#define SE_RANDOM_UNIFORM (0)
#define SE_RANDOM_NORMAL  (1)

/*----------------------------------------
 * engine handle
 *----------------------------------------*/

typedef void SE_HANDLE;

/*----------------------------------------
 * engine methods
 *----------------------------------------*/

extern void SE_Native(SE_HANDLE *handle, SE_REFERENCE *data);
extern void SE_Neutral(SE_HANDLE *handle, SE_REFERENCE *data);
extern void SE_Identifier(SE_HANDLE *handle, SE_INT *identifier);
extern void SE_Printf(SE_HANDLE *handle, char *format, ...);

extern void SE_VPrintf(SE_HANDLE *handle, char *format, va_list ap);
extern SE_INT SE_Finder(SE_HANDLE *handle, SE_INT type, char *name, SE_INT *identifier);

extern SE_INT SE_Symbol(SE_HANDLE *handle, SE_INT identifier, SE_REFERENCE *value);
extern SE_INT SE_Constant(SE_HANDLE *handle, SE_INT identifier, SE_REFERENCE *value);
extern SE_INT SE_Manifest(SE_HANDLE *handle, SE_INT identifier, SE_REFERENCE *value);
extern SE_INT SE_Procedure(SE_HANDLE *handle, SE_INT procedure, SE_INT nargument, SE_REFERENCE *arguments);
extern SE_INT SE_Trace(SE_HANDLE *handle, SE_INT nvalue, SE_REFERENCE *values);
extern SE_INT SE_Traceh(SE_HANDLE *handle, SE_INT nvalue, SE_REFERENCE *values);
extern SE_INT SE_Spawn(SE_HANDLE *handle, SE_INT symbol, SE_INT flags, SE_INT cluster_count, SE_REFERENCE *clusters, SE_INT procedure, SE_INT nargument, SE_REFERENCE *arguments, SE_SPAWN *spawn_p);
extern SE_INT SE_Await(SE_HANDLE *handle, SE_SPAWN spawn);
extern SE_INT SE_SemaphoreCreate(SE_HANDLE *handle, SE_INT symbol, SE_INT flags, SE_SEMAPHORE *semaphore);
extern SE_INT SE_SemaphoreAttach(SE_HANDLE *handle, SE_SEMAPHORE semaphore);
extern SE_INT SE_SemaphoreDetach(SE_HANDLE *handle, SE_SEMAPHORE semaphore);
extern SE_INT SE_SemaphoreDelete(SE_HANDLE *handle, SE_SEMAPHORE semaphore);
extern SE_INT SE_SemaphoreSignal(SE_HANDLE *handle, SE_SEMAPHORE semaphore, SE_INT count);
extern SE_INT SE_SemaphoreWait(SE_HANDLE *handle, SE_SEMAPHORE semaphore, SE_INT count);
extern SE_INT SE_SemaphoreFetch(SE_HANDLE *handle, SE_SEMAPHORE semaphore, SE_REFERENCE *value);
extern SE_INT SE_SemaphoreStore(SE_HANDLE *handle, SE_SEMAPHORE semaphore, SE_REFERENCE *value);
extern SE_INT SE_VariableCreate(SE_HANDLE *handle, SE_INT symbol, SE_INT flags, SE_VARIABLE *variable);
extern SE_INT SE_VariableAttach(SE_HANDLE *handle, SE_VARIABLE variable);
extern SE_INT SE_VariableDetach(SE_HANDLE *handle, SE_VARIABLE variable);
extern SE_INT SE_VariableDelete(SE_HANDLE *handle, SE_VARIABLE variable);
extern SE_INT SE_VariableStore(SE_HANDLE *handle, SE_VARIABLE variable, SE_REFERENCE *value);
extern SE_INT SE_VariableFetch(SE_HANDLE *handle, SE_VARIABLE variable, SE_REFERENCE *value);
extern SE_INT SE_VariableFetchAdd(SE_HANDLE *handle, SE_VARIABLE variable, SE_REFERENCE *value, SE_REFERENCE *addvalue);
extern SE_INT SE_TimerRead(SE_HANDLE *handle, SE_LONG *value);
extern SE_INT SE_TimerWait(SE_HANDLE *handle, SE_LONG value);
extern SE_INT SE_MemoryAlloc(SE_HANDLE *handle, SE_INT n, SE_POINTER *p);
extern SE_INT SE_MemoryFree(SE_HANDLE *handle, SE_POINTER *p);
extern SE_INT SE_Random(SE_HANDLE *handle, SE_INT flags, SE_DOUBLE *x);
extern SE_INT SE_IPAddrFromPool(SE_HANDLE *handle, SE_INT *ipaddr);

/*----------------------------------------
 * component function type
 *----------------------------------------*/

typedef SE_INT (* SE_COMPONENT_FUNCTION)(SE_HANDLE *handle, SE_INT method, SE_BYTE *data, SE_INT nargument, SE_REFERENCE *arguments);

#endif

/***********************************************************************
 * EOF
 ***********************************************************************/
