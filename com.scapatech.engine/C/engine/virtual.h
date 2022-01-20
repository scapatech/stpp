/***********************************************************************
 * Copyright (C) ScaPA Technologies Limited 2001
 *
 * Component: Scapa Engine
 * Overview:  Definition of virtual module for procedures
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 2001-08-12 LJC Initial Implementation
 *
 ***********************************************************************/

#ifndef __VIRTUAL_H__
#define __VIRTUAL_H__

#include <jni.h>

/*----------------------------------------
 * public types and constants
 *----------------------------------------*/

typedef struct /* anon */
{
  JavaVM *jvm;
  JNIEnv *jni;
} ProcessVirtual;

typedef struct /* anon */
{
  ProcessVirtual *jvp;
  JNIEnv *jni;
} ThreadVirtual;

typedef struct /* anon */
{
  ProcessVirtual *jvp;
} ComponentVirtual;

typedef struct /* anon */
{
  ComponentVirtual *component;
  SE_INT method;
  SE_STRING *special;
} ProcedureVirtual;

/*----------------------------------------
 * public functions
 *----------------------------------------*/

extern SE_INT VirtualProcessInitialise(ProcessVirtual *jvp);
extern SE_INT VirtualProcessCreateVM(ProcessVirtual *jvp);
extern SE_INT VirtualProcessDeleteVM(ProcessVirtual *jvp);
extern SE_INT VirtualProcessFinalise(ProcessVirtual *jvt);
extern SE_INT VirtualThreadInitialise(ThreadVirtual *jvt, ProcessVirtual *jvp);
extern SE_INT VirtualThreadAttachVM(ThreadVirtual *jvt);
extern SE_INT VirtualThreadDetachVM(ThreadVirtual *jvt);
extern SE_INT VirtualThreadFinalise(ThreadVirtual *jvt);

extern SE_INT VirtualComponentInitialise(ProcessVirtual *jvp, Engine *engine, ComponentVirtual *virtualComponent, SE_STRING *module, SE_INT flags, SE_INT index);
extern SE_INT VirtualComponentFinalise(ComponentVirtual *virtualComponent);

extern SE_INT VirtualProcedureInitialise(ComponentVirtual *virtualComponent, ProcedureVirtual *virtualProcedure, SE_INT method, SE_STRING *special);
extern SE_INT VirtualProcedureFinalise(ProcedureVirtual *virtualProcedure);
extern SE_INT VirtualProcedureExecute(ThreadVirtual *jvt, Interface *xif, ProcedureVirtual *virtualProcedure, SE_INT n_argument, SE_REFER *arguments);

/*----------------------------------------
 * errors
 *----------------------------------------*/

#define SE_ERROR_VIRTUAL_NOT_IMPLEMENTED ((SE_ERROR_VIRTUAL) + (0X0000))
#define SE_ERROR_VIRTUAL_UNKNOWN         ((SE_ERROR_VIRTUAL) + (0X0001))

#endif



