/***********************************************************************
 * Copyright (C) ScaPA Technologies Limited 2001
 *
 * Component: Scapa Engine
 * Overview:  Definition of native module for components and procedures
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 2001-08-12 LJC Initial Implementation
 *
 ***********************************************************************/

#ifndef __NATIVE_H__
#define __NATIVE_H__

#include "component.h"

/*----------------------------------------
 * public types and constants
 *----------------------------------------*/

typedef struct /* anon */
{
  SE_XLibrary library;
  SE_COMPONENT_FUNCTION function;
  SE_COMPONENT_FUNCTION init_function;
  SE_COMPONENT_FUNCTION fini_function;
} ComponentNative;

typedef struct /* anon */
{
  ComponentNative *component;
  SE_INT method;
  SE_BLOCK *special;
} ProcedureNative;

/*----------------------------------------
 * public functions
 *----------------------------------------*/

extern SE_INT NativeComponentInitialise(Engine *engine, ComponentNative *nativeComponent, SE_STRING *module, SE_INT flags, SE_INT index);
extern SE_INT NativeComponentFinalise(ComponentNative *nativeComponent);

extern SE_INT NativeProcedureInitialise(ComponentNative *nativeComponent, ProcedureNative *nativeProcedure, SE_INT method, SE_BLOCK *special);
extern SE_INT NativeProcedureFinalise(ProcedureNative *nativeProcedure);
extern SE_INT NativeProcedureExecute(Interface *xif, ProcedureNative *nativeProcedure, SE_INT n_argument, SE_REFER *arguments);

/*----------------------------------------
 * errors
 *----------------------------------------*/

#define SE_ERROR_NATIVE_NOT_IMPLEMENTED ((SE_ERROR_NATIVE) + (0X0000))
#define SE_ERROR_NATIVE_UNKNOWN         ((SE_ERROR_NATIVE) + (0X0001))

#endif



