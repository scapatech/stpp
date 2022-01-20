#/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of engine
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1998/08/04 LJC Outline Implementation
 *
 ***********************************************************************/

#ifndef __ENGINE_H__
#define __ENGINE_H__

#include "system.h"

typedef struct
{
  char *executable;
  char *directory;
  char *program;
  char *model;
} Engine;

#define PRINTF(x)(SE_XLoggerPrintf##x)

#ifdef DEBUG
#ifndef _DEBUG
#define _DEBUG
#endif
#endif

#ifdef _DEBUG
#define DEBUGF(x) PRINTF(x)
#else
#define DEBUGF(x)
#endif

#define SE_ERROR            (0XFF000000)
#define SE_ERROR_SIMULATER  (SE_ERROR + (0X010000))
#define SE_ERROR_PROGRAM    (SE_ERROR + (0X020000))
#define SE_ERROR_MESSAGE    (SE_ERROR + (0X030000))
#define SE_ERROR_INTERFACE  (SE_ERROR + (0X040000))
#define SE_ERROR_CONTAINER  (SE_ERROR + (0X050000))
#define SE_ERROR_CONTROLLER (SE_ERROR + (0X060000))
#define SE_ERROR_LISTENER   (SE_ERROR + (0X070000))
#define SE_ERROR_PROFILE    (SE_ERROR + (0X080000))
#define SE_ERROR_NATIVE     (SE_ERROR + (0X090000))
#define SE_ERROR_VIRTUAL    (SE_ERROR + (0X0A0000))
#define SE_ERROR_VALIDATOR	(SE_ERROR + (0X0B0000))

#include "component.h"
#include "interface.h"
#include "native.h"
#include "virtual.h"
#include "synchronise.h"
#include "message.h"
#include "packing.h"
#include "program.h"
#include "profile.h"
#include "listener.h"
#include "controller.h"
#include "container.h"
#include "userface.h"
#include "simulater.h"
#include "rac.h"
#include "validator.h"

#endif

/***********************************************************************
 * EOF
 ***********************************************************************/

