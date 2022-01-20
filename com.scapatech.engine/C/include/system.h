/***********************************************************************
 * Copyright (C) Scapa Technologies Limited 1998, 1999, 2000
 *      
 * File: system.h
 * Component: ScaPA Engine
 * Overview:  system abstraction header file
 * Author: Ian Johns, Lyndon Clarke
 * Revisions: Initial version 21st July 1998
 *            Namespace overhaul: November 8, 1999
 *            Service interface: February 14, 2000
 *
 ***********************************************************************/

#ifndef __SE_XSYSTEM_H__
#define __SE_XSYSTEM_H__

#include <stdio.h>
#include <stdlib.h>
#include <stdarg.h>
#include <memory.h>
#include <string.h>
#include <limits.h>
#include <float.h>

#ifdef _DEBUG
#ifndef DEBUG
#define DEBUG
#endif
#endif

#ifdef WIN32
#include <winsock2.h>
//#define _WIN32_WINNT 0x502
#include <ws2tcpip.h>
//#include <windows.h>
#include <winbase.h>
#include <process.h>
#include <signal.h>
#endif

#if defined(SOLARIS) || defined(LINUX) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
#include <unistd.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <sys/socket.h>
#include <pthread.h>
#include <netdb.h>
#include <netinet/in.h>
#include <pwd.h>
#include <signal.h>
#include <time.h>
#include <sys/time.h>
#include <dlfcn.h>
#include <errno.h>
#include <fcntl.h>
#include <syslog.h>

#ifdef AIX
#include <sys/ldr.h>
#endif

#endif

/*----------------------------------------
 * Usefuls section
 *----------------------------------------*/

#ifndef TRUE
#define TRUE (1)
#endif
#ifndef FALSE
#define FALSE (0)
#endif
#ifndef NONE
#define NONE (-1)
#endif
#ifndef BOOL
#define BOOL int
#endif

#define SUCCESS (FALSE)
#define FAILURE (NONE)

/*----------------------------------------
 * Limits section
 *----------------------------------------*/

#define SE_XFILE_NAME_LIMIT (1023)
#define SE_XFILE_NAME_ALLOC ((SE_XFILE_NAME_LIMIT) + 1)

#define SE_XARGUMENT_LIMIT (511)
#define SE_XARGUMENT_ALLOC ((SE_XARGUMENT_LIMIT) + 1)

#define SE_XCOMMAND_LIMIT (1023)
#define SE_XCOMMAND_ALLOC ((SE_XCOMMAND_LIMIT) + 1)

#define SE_XHOST_NAME_LIMIT (255)
#define SE_XHOST_NAME_ALLOC ((SE_XHOST_NAME_LIMIT) + 1)

#define SE_XPORT_NAME_LIMIT (7)
#define SE_XPORT_NAME_ALLOC ((SE_XPORT_NAME_LIMIT) + 1)

#define SE_XKIND_NAME_LIMIT (7)
#define SE_XKIND_NAME_ALLOC ((SE_XKIND_NAME_LIMIT) + 1)

#define SE_XUSER_NAME_LIMIT (31)
#define SE_XUSER_NAME_ALLOC ((SE_XUSER_NAME_LIMIT) + 1)

#define SE_XPASS_WORD_LIMIT (31)
#define SE_XPASS_WORD_ALLOC ((SE_XPASS_WORD_LIMIT) + 1)

#define SE_XSTRING_LIMIT (2047)
#define SE_XSTRING_ALLOC ((SE_XSTRING_LIMIT) + 1)

/*----------------------------------------
 * Datatypes section
 *----------------------------------------*/

typedef signed   char  SE_XINT8;
typedef unsigned char  SE_XUINT8;
typedef unsigned short SE_XUINT16;
typedef signed   short SE_XINT16;
typedef unsigned int   SE_XUINT32;
typedef signed   int   SE_XINT32;
#ifdef WIN32
typedef ULONGLONG      SE_XUINT64;
typedef  LONGLONG      SE_XINT64;
#else
typedef unsigned long long  SE_XUINT64;
typedef signed   long long  SE_XINT64;
#endif
typedef float   SE_XFLOAT;
typedef double  SE_XDOUBLE;

typedef SE_XINT8   SE_XBYTE;  /* alias for INT8   */
typedef SE_XINT16  SE_XSHORT; /* alias for INT16  */
typedef SE_XINT32  SE_XINT;   /* alias for INT16  */
typedef SE_XINT64  SE_XLONG;  /* alias for INT64  */
typedef SE_XUINT32 SE_XBOOL;  /* alias for UINT32 */

#define SE_XBYTE_MIN ((SE_XBYTE)(SCHAR_MIN))
#define SE_XBYTE_MAX ((SE_XBYTE)(SCHAR_MAX))

#define SE_XSHORT_MIN ((SE_XSHORT)(SHRT_MIN))
#define SE_XSHORT_MAX ((SE_XSHORT)(SHRT_MAX))

#define SE_XINT_MIN ((SE_XINT)(INT_MIN))
#define SE_XINT_MAX ((SE_XINT)(INT_MAX))

#ifdef WIN32
#define SE_XLONG_MIN ((SE_XLONG)(0X8000000000000000I64))
#define SE_XLONG_MAX ((SE_XLONG)(0X7FFFFFFFFFFFFFFFI64))
#else
#define SE_XLONG_MIN ((SE_XLONG)(LLONG_MIN))
#define SE_XLONG_MAX ((SE_XLONG)(LLONG_MAX))
#endif

#define SE_XFLOAT_MIN (FLT_MIN)
#define SE_XFLOAT_MAX (FLT_MAX)

#define SE_XDOUBLE_MIN (DBL_MIN)
#define SE_XDOUBLE_MAX (DBL_MAX)

#define SE_XDT_ENDIAN_LITTLE (0)
#define SE_XDT_ENDIAN_BIG    (1)

#define SE_XDT_FLOATING_IEEE    (0)
#define SE_XDT_FLOATING_VAX     (1)
#define SE_XDT_FLOATING_CRAY    (2)
#define SE_XDT_FLOATING_IBM     (3)

#define SE_XDT_CHARACTER_ASCII  (0)
#define SE_XDT_CHARACTER_EBCDIC (1)

#define SE_XDT_NO_MEMORY_ALIGNMENT        (0)
#define SE_XDT_SPECIAL_MEMORY_ALIGNMENT   (1)

#ifdef WIN32
#define SE_XDT_ENDIAN_LOCAL    (SE_XDT_ENDIAN_LITTLE)
#define SE_XDT_MEMORY_ALIGNMENT (SE_XDT_NO_MEMORY_ALIGNMENT)
#endif
#ifdef LINUX
#define SE_XDT_ENDIAN_LOCAL    (SE_XDT_ENDIAN_LITTLE)
#define SE_XDT_MEMORY_ALIGNMENT (SE_XDT_NO_MEMORY_ALIGNMENT)
#endif
#ifdef LINUX_S390
#define SE_XDT_ENDIAN_LOCAL    (SE_XDT_ENDIAN_BIG)
#define SE_XDT_MEMORY_ALIGNMENT (SE_XDT_NO_MEMORY_ALIGNMENT)
#endif
#ifdef SOLARIS_I386
#define SE_XDT_ENDIAN_LOCAL    (SE_XDT_ENDIAN_LITTLE)
#define SE_XDT_MEMORY_ALIGNMENT (SE_XDT_SPECIAL_MEMORY_ALIGNMENT)
#define SE_XDT_ALIGNMENT_16   (2)
#define SE_XDT_ALIGNMENT_32   (4)
#define SE_XDT_ALIGNMENT_64   (8)
#endif
#ifdef SOLARIS
#define SE_XDT_ENDIAN_LOCAL    (SE_XDT_ENDIAN_BIG)
#define SE_XDT_MEMORY_ALIGNMENT (SE_XDT_SPECIAL_MEMORY_ALIGNMENT)
#define SE_XDT_ALIGNMENT_16   (2)
#define SE_XDT_ALIGNMENT_32   (4)
#define SE_XDT_ALIGNMENT_64   (8)
#endif
#ifdef AIX
#define SE_XDT_ENDIAN_LOCAL    (SE_XDT_ENDIAN_BIG)
#define SE_XDT_MEMORY_ALIGNMENT (SE_XDT_NO_MEMORY_ALIGNMENT)
#define PTHREAD_INIT_NEEDED
#define SE_XDT_THREAD_SAFE_MALLOC
#endif
#if defined(USS) || defined(HPUX)
#error Byte endianness not defined for this platform, please define in system.h
#endif

#define SE_XDT_FLOATING_LOCAL  (SE_XDT_FLOATING_IEEE)
#define SE_XDT_CHARACTER_LOCAL (SE_XDT_CHARACTER_ASCII)

#ifdef SE_XDT_ENDIAN_LOCAL
#if (SE_XDT_ENDIAN_LOCAL != SE_XDT_ENDIAN_LITTLE)
#define SE_XDT_REVERSE_BYTE_ORDER
#endif
#endif

#ifdef SE_XDT_FLOATING_LOCAL
#if (SE_XDT_FLOATING_LOCAL != SE_XDT_FLOATING_IEEE)
#error "UNSUPPORTED FLOATING FORMAT (NOT IEEE)"
#endif
#endif

#if (SE_XDT_CHARACTER_LOCAL != SE_XDT_CHARACTER_ASCII)
#error "UNSUPPORTED CHARACTER FORMAT (NOT ASCII)"
#endif

extern void SE_XDTByteToNative(void *data);
extern void SE_XDTShortToNative(void *data);
extern void SE_XDTIntToNative(void *data);
extern void SE_XDTLongToNative(void *data);
extern void SE_XDTFloatToNative(void *data);
extern void SE_XDTDoubleToNative(void *data);
extern void SE_XDTStringToNative(void *data);

extern void SE_XDTByteToNeutral(void *data);
extern void SE_XDTShortToNeutral(void *data);
extern void SE_XDTIntToNeutral(void *data);
extern void SE_XDTLongToNeutral(void *data);
extern void SE_XDTFloatToNeutral(void *data);
extern void SE_XDTDoubleToNeutral(void *data);
extern void SE_XDTStringToNeutral(void *data);

extern SE_XSHORT  SE_XDTShortToAligned(SE_XSHORT*, void* data);
extern SE_XINT    SE_XDTIntToAligned(SE_XINT*, void* data);
extern SE_XFLOAT  SE_XDTFloatToAligned(SE_XFLOAT*, void* data);
extern SE_XLONG   SE_XDTLongToAligned(SE_XLONG*, void* data);
extern SE_XDOUBLE SE_XDTDoubleToAligned(SE_XDOUBLE*, void* data);

/*----------------------------------------
 * System section
 *----------------------------------------*/

#define SE_XSYSTEM_ERROR ((0XFF000000) + (0XF00000))

#ifdef WIN32
#define SE_XPATH_SEPARATOR "\\"
#define SE_XPATH_SEPARATOR_CHAR '\\'
#define SE_XDISK_SEPARATOR ":"
#define SE_XLINE_SEPARATOR "\r\n"
#define SE_XLIBRARY_PREFIX ""
#define SE_XLIBRARY_EXTENSION "dll"
#define SE_XLONG_FMT "I64"
#define SE_XTHREADSPERPROCESS (128)

#define strcasecmp _stricmp
#define atoll atoi64

#endif

#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
#define SE_XPATH_SEPARATOR "/"
#define SE_XPATH_SEPARATOR_CHAR '/'
#define SE_XDISK_SEPARATOR ""
#define SE_XLINE_SEPARATOR "\n"
#define SE_XLIBRARY_PREFIX "lib"
#define SE_XLIBRARY_EXTENSION "so"
#define SE_XLONG_FMT "ll"
#define SE_XTHREADSPERPROCESS (128)

#endif


/*----------------------------------------
 * Process section
 *----------------------------------------*/

#define SE_XPROCESS_ERROR         ((SE_XSYSTEM_ERROR)  + (0X00000))
#define SE_XPROCESS_ERROR_CREATE  ((SE_XPROCESS_ERROR) + (0X00000))
#define SE_XPROCESS_ERROR_EXIT    ((SE_XPROCESS_ERROR) + (0X00001))
#define SE_XPROCESS_ERROR_SETUSER ((SE_XPROCESS_ERROR) + (0X00002))
#define SE_XPROCESS_ERROR_WAIT    ((SE_XPROCESS_ERROR) + (0X00003))
#define SE_XPROCESS_ERROR_ABORT   ((SE_XPROCESS_ERROR) + (0X00004))
#define SE_XPROCESS_ERROR_UNKNOWN ((SE_XPROCESS_ERROR) + (0X00005))

typedef struct
{
#ifdef WIN32
  HANDLE handle;
  HANDLE token;
  char *domain;
  STARTUPINFO startupinfo;
  PROCESS_INFORMATION info;
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  pid_t pid;
#endif
}       
SE_XProcess;

extern int SE_XProcessCreate(SE_XINT32 argc, char *argv[], char *username, char *password, SE_XProcess *process);
extern int SE_XProcessGetIdentifier(SE_XINT32 *pid);
extern void SE_XProcessExit(SE_XUINT32 code);
extern int SE_XProcessWait(SE_XProcess *process, SE_XUINT32 *code);
extern int SE_XProcessAbort(SE_XProcess *process);

/*----------------------------------------
 * Channel section
 *----------------------------------------*/

typedef struct
{
  SE_XBOOL   server;
  BOOL   islocal;
  char   host[SE_XHOST_NAME_ALLOC];
  char   port[SE_XPORT_NAME_ALLOC];
#ifdef WIN32
  SOCKET s;
  SOCKET a;
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  int s;
  int a;
#endif
} SE_XSOCK;

#ifdef WIN32
typedef struct
{
  BOOL   server;
  BOOL   islocal;
  char   host[SE_XHOST_NAME_ALLOC];
  char   port[SE_XPORT_NAME_ALLOC];
  HANDLE in;
  HANDLE out;
} SE_XPIPE;
#endif

#define SE_XCHANNEL_NONE (-1)
#define SE_XCHANNEL_SOCK ( 0)
#ifdef WIN32
#define SE_XCHANNEL_PIPE ( 1)
#endif

typedef struct
{
  int kind;
  union
  {
#ifdef WIN32
    SE_XPIPE pipe;
#endif
    SE_XSOCK sock;
  } impl;
} SE_XChannel;

extern int SE_XChannelStartup(void);
extern int SE_XChannelCleanup(void);
extern int SE_XChannelCreate(char *host, char *port, char *kind, SE_XChannel *channel);
extern int SE_XChannelConnect(SE_XChannel *channel);
extern int SE_XChannelDisconnect(SE_XChannel *channel);
extern int SE_XChannelDelete(SE_XChannel *channel);
extern int SE_XChannelSend(SE_XChannel *channel, void *buf, int nob);
extern int SE_XChannelRecv(SE_XChannel *channel, void *buf, int nob);

#define SE_XCHANNEL_ERROR               ((SE_XSYSTEM_ERROR)  + (0X10000))
#define SE_XCHANNEL_ERROR_CONNECTED     ((SE_XCHANNEL_ERROR) + (0X00000))
#define SE_XCHANNEL_ERROR_UNCONNECTED   ((SE_XCHANNEL_ERROR) + (0X00001))
#define SE_XCHANNEL_ERROR_DISCONNECTED  ((SE_XCHANNEL_ERROR) + (0X00002))
#define SE_XCHANNEL_ERROR_BADKIND       ((SE_XCHANNEL_ERROR) + (0X00003))
#define SE_XCHANNEL_ERROR_BADPORT       ((SE_XCHANNEL_ERROR) + (0X00004))
#define SE_XCHANNEL_ERROR_NOTINIT       ((SE_XCHANNEL_ERROR) + (0X00005))
#define SE_XCHANNEL_ERROR_STARTUP       ((SE_XCHANNEL_ERROR) + (0X00006))
#define SE_XCHANNEL_ERROR_CLEANUP       ((SE_XCHANNEL_ERROR) + (0X00007))
#define SE_XCHANNEL_ERROR_SHORT_WRITE   ((SE_XCHANNEL_ERROR) + (0X00008))
#define SE_XCHANNEL_ERROR_SHORT_READ    ((SE_XCHANNEL_ERROR) + (0X00009))
#define SE_XCHANNEL_ERROR_FILES         ((SE_XCHANNEL_ERROR) + (0X0000A))
#define SE_XCHANNEL_ERROR_UNKNOWN       ((SE_XCHANNEL_ERROR) + (0X0000B))

/*----------------------------------------
 * Clock section
 *----------------------------------------*/

#define SE_XCLOCK_ERROR         ((SE_XSYSTEM_ERROR) + (0X20000))
#define SE_XCLOCK_ERROR_UNKNOWN ((SE_XCLOCK_ERROR)  + (0X00000))

#define SE_XCLOCK_PRECISION (10)

typedef struct 
{
  SE_XINT64 initial;
} SE_XClock;

extern int SE_XClockMillis(SE_XINT64 *d);
extern int SE_XClockCreate(SE_XClock *clock);
extern int SE_XClockDelete(SE_XClock *clock);
extern int SE_XClockAdjust(SE_XClock *clock, SE_XINT64 adj);
extern int SE_XClockRead(SE_XClock *clock, SE_XINT64 *ticks);
extern int SE_XClockWait(SE_XClock *clock, SE_XINT64 until);

/*----------------------------------------
 * Event section
 *----------------------------------------*/

#define SE_XEVENT_ERROR         ((SE_XSYSTEM_ERROR) + (0X30000))
#define SE_XEVENT_ERROR_CREATE  ((SE_XEVENT_ERROR)  + (0X00000))
#define SE_XEVENT_ERROR_WAIT    ((SE_XEVENT_ERROR)  + (0X00001))
#define SE_XEVENT_ERROR_SIGNAL  ((SE_XEVENT_ERROR)  + (0X00002))
#define SE_XEVENT_ERROR_DELETE  ((SE_XEVENT_ERROR)  + (0X00003))
#define SE_XEVENT_ERROR_UNKNOWN ((SE_XEVENT_ERROR)  + (0X00004))

typedef struct
{
#ifdef WIN32
  HANDLE handle;
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  pthread_mutex_t mutex;
  pthread_cond_t  cond;
  int             state;
#endif
} SE_XEvent;

extern int SE_XEventCreate(SE_XEvent *event);
extern int SE_XEventWait(SE_XEvent *event);
extern int SE_XEventDelete(SE_XEvent *event);
extern int SE_XEventSignal(SE_XEvent *event);
extern int SE_XEventDelete(SE_XEvent *event); 

/*----------------------------------------
 * Mutex section
 *----------------------------------------*/

#define SE_XMUTEX_ERROR         ((SE_XSYSTEM_ERROR) + (0X40000))
#define SE_XMUTEX_ERROR_CREATE  ((SE_XMUTEX_ERROR)  + (0X00000))
#define SE_XMUTEX_ERROR_CLAIM   ((SE_XMUTEX_ERROR)  + (0X00001))
#define SE_XMUTEX_ERROR_RELEASE ((SE_XMUTEX_ERROR)  + (0X00002))
#define SE_XMUTEX_ERROR_DELETE  ((SE_XMUTEX_ERROR)  + (0X00003))
#define SE_XMUTEX_ERROR_UNKNOWN ((SE_XMUTEX_ERROR)  + (0X00004))

typedef struct
{
#ifdef WIN32
#undef MUTEX_HANDLE
#ifdef MUTEX_HANDLE
  HANDLE handle;
#else
  CRITICAL_SECTION cs;
#endif
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  pthread_mutex_t mutex;
#endif
} SE_XMutex;

extern int SE_XMutexCreate(SE_XMutex *mutex);
extern int SE_XMutexClaim(SE_XMutex *mutex);
extern int SE_XMutexRelease(SE_XMutex *mutex);
extern int SE_XMutexDelete(SE_XMutex *mutex);

/*----------------------------------------
 * Thread section
 *----------------------------------------*/

#define SE_XTHREAD_ERROR         ((SE_XSYSTEM_ERROR) + (0X50000))
#define SE_XTHREAD_ERROR_CREATE  ((SE_XTHREAD_ERROR) + (0X00000))
#define SE_XTHREAD_ERROR_EXIT    ((SE_XTHREAD_ERROR) + (0X00001))
#define SE_XTHREAD_ERROR_WAIT    ((SE_XTHREAD_ERROR) + (0X00002))
#define SE_XTHREAD_ERROR_ABORT   ((SE_XTHREAD_ERROR) + (0X00003))
#define SE_XTHREAD_ERROR_UNKNOWN ((SE_XTHREAD_ERROR) + (0X00004))

#define SE_XTHREAD_STACKSZ (4 * 1024)

typedef void (SE_XThreadFunction)(void *);

typedef struct
{
#ifdef WIN32
  HANDLE handle;
  DWORD id;
  SE_XThreadFunction *function;
  void           *argument;
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  SE_XThreadFunction *function;
  void           *argument;
  pthread_t      pthread;
#endif
} SE_XThread;

extern int SE_XThreadStartup();
extern int SE_XThreadMakeAbortable();
extern int SE_XThreadCreate(SE_XThreadFunction *function, void *argument, SE_XThread *thread);
extern void SE_XThreadExit(SE_XUINT32 code);
extern int SE_XThreadWait(SE_XThread *thread, SE_XUINT32 *code);
extern int SE_XThreadAbort(SE_XThread *thread);
extern int SE_XThreadGetIdentifier(SE_XINT32 *tid);


/*----------------------------------------
 * Library section
 *----------------------------------------*/

#define SE_XLIBRARY_ERROR         ((SE_XSYSTEM_ERROR)  + (0X60000))
#define SE_XLIBRARY_ERROR_CREATE  ((SE_XLIBRARY_ERROR) + (0X00000))
#define SE_XLIBRARY_ERROR_SYMBOL  ((SE_XLIBRARY_ERROR) + (0X00001))
#define SE_XLIBRARY_ERROR_DELETE  ((SE_XLIBRARY_ERROR) + (0X00002))
#define SE_XLIBRARY_ERROR_UNKNOWN ((SE_XLIBRARY_ERROR) + (0X00003))

typedef struct
{
#ifdef WIN32
  HINSTANCE instance;
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  void *handle;
#endif
} SE_XLibrary;

extern int SE_XLibraryCreate(SE_XLibrary *library, char *filename);
extern int SE_XLibrarySymbol(SE_XLibrary *library, char *symbol, void **address);
extern int SE_XLibraryDelete(SE_XLibrary *library);

/*----------------------------------------
 * Service section
 *----------------------------------------*/

#define SE_XSERVICE_ERROR         ((SE_XSYSTEM_ERROR)  + (0X70000))
#define SE_XSERVICE_ERROR_UNKNOWN ((SE_XSERVICE_ERROR) + (0X00000))

typedef void (* SE_XSERVICE_MAIN)(SE_XINT32 argc, char *argv[], void *state);
typedef void (* SE_XSERVICE_SIGNAL)(void *state);

typedef struct
{
#ifdef WIN32
  SERVICE_STATUS        status;
  SERVICE_STATUS_HANDLE statusHandle;
#endif
  char                  *name;
  SE_XSERVICE_MAIN      main;
  SE_XSERVICE_SIGNAL    stop;
  int                   check;
  void                  *state;
  SE_XThread            thread;
} SE_XService;

#ifdef WIN32
#define SE_XSERVICE_STARTING (SERVICE_START_PENDING)
#define SE_XSERVICE_STARTED  (SERVICE_RUNNING)
#define SE_XSERVICE_STOPPING (SERVICE_STOP_PENDING)
#define SE_XSERVICE_STOPPED  (SERVICE_STOPPED)
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
#define SE_XSERVICE_STARTING (0)
#define SE_XSERVICE_STARTED  (1)
#define SE_XSERVICE_STOPPING (2)
#define SE_XSERVICE_STOPPED  (3)
#endif

extern int SE_XServiceInitialise(SE_XSERVICE_MAIN main, SE_XSERVICE_SIGNAL stop, void *state);
extern int SE_XServiceExecute();
extern int SE_XServiceFinalise();

extern int SE_XServiceReporter(SE_XINT32 report, SE_XINT32 status, SE_XINT32 hints);
extern void SE_XServiceLogger(char *message, SE_XINT32 error);

extern int SE_XServiceInstall(char *name, char *display, char *username, char *password, char *attribs);
extern int SE_XServiceRemove(char *name);

/*----------------------------------------
 * Logger section
 *----------------------------------------*/

#define SE_XLOGGER_ERROR         ((SE_XSYSTEM_ERROR) + (0X80000))
#define SE_XLOGGER_ERROR_UNKNOWN ((SE_XLOGGER_ERROR) + (0X00000))

extern void SE_XLoggerInitialise(char *model);
extern void SE_XLoggerPrintf(char *format, ...);
extern void SE_XLoggerVPrintf(char *format, va_list ap);
extern void SE_XLoggerMessage(char *header, char *content);
extern void SE_XLoggerFinalise(void);

#define SE_XLOGGER_MODEL_IGNORE  (0)
#define SE_XLOGGER_MODEL_CONSOLE (1)
#define SE_XLOGGER_MODEL_DAEMON  (2)

#define SE_XLOGGER_HEADER_LIMIT  (1023)
#define SE_XLOGGER_HEADER_ALLOC  ((SE_XLOGGER_HEADER_LIMIT) + 1)
#define SE_XLOGGER_CONTENT_LIMIT (4095)
#define SE_XLOGGER_CONTENT_ALLOC ((SE_XLOGGER_CONTENT_LIMIT) + 1)

typedef struct
{
  int model;
} SE_XLOGGER;

/*----------------------------------------
 * Environment section
 *----------------------------------------*/

#define SE_XENVIRONMENT_ERROR         ((SE_XSYSTEM_ERROR)      + (0X90000))
#define SE_XENVIRONMENT_ERROR_GET     ((SE_XENVIRONMENT_ERROR) + (0X00000))
#define SE_XENVIRONMENT_ERROR_PUT     ((SE_XENVIRONMENT_ERROR) + (0X00001))
#define SE_XENVIRONMENT_ERROR_EXE     ((SE_XENVIRONMENT_ERROR) + (0X00002))
#define SE_XENVIRONMENT_ERROR_DIR     ((SE_XENVIRONMENT_ERROR) + (0X00003))
#define SE_XENVIRONMENT_ERROR_TMP     ((SE_XENVIRONMENT_ERROR) + (0X00004))
#define SE_XENVIRONMENT_ERROR_UNKNOWN ((SE_XENVIRONMENT_ERROR) + (0X00005))

typedef struct
{
  char string[SE_XSTRING_ALLOC];
  int  exists;
} SE_XEnvironment;

extern int SE_XEnvironmentExe(SE_XEnvironment *exe);
extern int SE_XEnvironmentDir(SE_XEnvironment *dir);
extern int SE_XEnvironmentTmp(SE_XEnvironment *tmp);
extern int SE_XEnvironmentGet(const char *name, SE_XEnvironment *var);
extern int SE_XEnvironmentPut(const char *name, SE_XEnvironment *var);

#define SE_XIPIFS_MAX (4)

#define SE_XIPADDRPOOL_NADDR(pool)(pool->naddr)
#define SE_XIPADDRPOOL_ADDRI(pool, i)(pool->addrs[i])

typedef struct
{
    SE_XINT *addrs;
    int      naddr;
} SE_XIPAddrPool;

extern int SE_XIPAddrPoolCreate(SE_XIPAddrPool *);
extern int SE_XIPAddrPoolDelete(SE_XIPAddrPool *);

/*----------------------------------------
 * Random section
 *----------------------------------------*/

#define SE_XRANDOM_ERROR         ((SE_XSYSTEM_ERROR)      + (0XA0000))
#define SE_XRANDOM_ERROR_UNKNOWN ((SE_XENVIRONMENT_ERROR) + (0X00001))

extern void SE_XRandomSeed(SE_XINT s);
extern SE_XDOUBLE SE_XRandomUniform(void);
extern SE_XDOUBLE SE_XRandomNormal(void);

/*----------------------------------------
 * Memory section
 *----------------------------------------*/

#define SE_XMEMORY_ERROR         ((SE_XSYSTEM_ERROR)      + (0XB0000))
#define SE_XMEMORY_ERROR_ALLOC   ((SE_XMEMORY_ERROR)      + (0X00001))
#define SE_XMEMORY_ERROR_FREE    ((SE_XMEMORY_ERROR)      + (0X00002))
#define SE_XMEMORY_ERROR_UNKNOWN ((SE_XMEMORY_ERROR)      + (0X00003))

extern void SE_XMemoryStartup();
extern SE_XINT SE_XMemoryAlloc(int nob, void **ptr);
extern SE_XINT SE_XMemoryFree(void **ptr);

/*----------------------------------------
 * Signal handling section
 *----------------------------------------*/

extern void SE_XGenerateStackTrace( char* message );
extern void SE_XSetSignalHandler( void* sig_handler );
extern void SE_XSignalHandlerPlain(int signo);

#define SE_XDEBUG_ONLY_SIGNAL_HANDLER  (SE_XSignalHandlerPlain)


/*----------------------------------------
 * snprintf section
 *----------------------------------------*/

extern int SE_XSNPrintf(char *str, size_t str_m, const char *fmt, /*args*/ ...);
extern int SE_XVSNPrintf(char *str, size_t str_m, const char *fmt, va_list ap);

#endif
/***********************************************************************
 * EOF
 ***********************************************************************/

