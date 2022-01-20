/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of profile trace
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1998/11/09 LJC
 *
 ***********************************************************************/

#ifndef __PROFILE_H__
#define __PROFILE_H__

#define TRACE_INITIALISE       ( 0)
#define TRACE_FINALISE         ( 1)
#define TRACE_SPAWN            ( 2)
#define TRACE_AWAIT            ( 3)
#define TRACE_START            ( 4)
#define TRACE_EXITS            ( 5)
#define TRACE_CREATE_VARIABLE  ( 6)
#define TRACE_DELETE_VARIABLE  ( 7)
#define TRACE_CREATE_SEMAPHORE ( 8)
#define TRACE_DELETE_SEMAPHORE ( 9)
#define TRACE_USERDEFINED      (10)
#define TRACE_USERMESSAGE      (11)

#define TRACE_BUFFER_LIMIT (4 * 1024)
#define TRACE_BUFFER_ALLOC (TRACE_BUFFER_LIMIT)

typedef struct
{
  SE_XUINT32 len;
  SE_XUINT32 tag;
  SE_XINT64  tik;
} Trace;

/*----------------------------------------
 * Profile object
 *----------------------------------------*/

typedef struct
{
    FILE *profile;
} Profile;

/*----------------------------------------
 * Profile methods
 *----------------------------------------*/

extern int ProfileStartup(Profile *self);
extern int ProfileCleanup(Profile *self);
extern int ProfileInitialise(Profile *self, SE_LONG stamp, SE_INT ident);
extern int ProfileFinalise(Profile *self, SE_LONG stamp);
extern int ProfileSpawn(Profile *self, SE_LONG stamp, SE_INT ident, SE_INT owner, SE_INT symbol);
extern int ProfileAwait(Profile *self, SE_LONG stamp, SE_INT ident);
extern int ProfileStart(Profile *self, SE_LONG stamp, SE_INT ident, SE_INT owner, SE_INT symbol);
extern int ProfileExits(Profile *self, SE_LONG stamp, SE_INT ident);
extern int ProfileCreateVariable(Profile *self, SE_LONG stamp, SE_INT ident, SE_INT owner, SE_INT symbol);
extern int ProfileDeleteVariable(Profile *self, SE_LONG stamp, SE_INT ident);
extern int ProfileCreateSemaphore(Profile *self, SE_LONG stamp, SE_INT ident, SE_INT owner, SE_INT symbol);
extern int ProfileDeleteSemaphore(Profile *self, SE_LONG stamp, SE_INT ident);
extern int ProfileUserdefined(Profile *self, SE_LONG stamp, SE_INT agent, SE_INT size, SE_XBYTE *data);
extern int ProfileUsermessage(Profile *self, SE_LONG stamp, SE_INT agent, SE_INT size, SE_XBYTE *data);
extern int ProfileMerge(Profile *self, SE_XChannel *parent, SE_INT n_children, SE_XChannel **children);

/*----------------------------------------
 * Profile errors
 *----------------------------------------*/

#define SE_ERROR_PROFILE_TMPFILE_CANNOT_OPEN  ((SE_ERROR_PROFILE) + 0X0001)
#define SE_ERROR_PROFILE_TMPFILE_CANNOT_WRITE ((SE_ERROR_PROFILE) + 0X0002)
#define SE_ERROR_PROFILE_TMPFILE_CANNOT_READ  ((SE_ERROR_PROFILE) + 0X0003)
#define SE_ERROR_PROFILE_UNKNOWN              ((SE_ERROR_PROFILE) + 0X0004)

#endif

/***********************************************************************
 * EOF
 ***********************************************************************/

