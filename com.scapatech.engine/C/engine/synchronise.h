/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of synchronise
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1998/08/04 LJC Outline Implementation
 *
 ***********************************************************************/

#ifndef __SYNCHRONISE_H__
#define __SYNCHRONISE_H__

#include "engine.h"

extern int SynchroniseClient(SE_XClock *clock, SE_XChannel *channel);
extern int SynchroniseServer(SE_XClock *clock, SE_XChannel *channel);

#endif

/***********************************************************************
 * EOF
 ***********************************************************************/

