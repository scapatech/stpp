/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of developer entity
 *
 ***********************************************************************/

#ifndef __DEVELOPER_H__
#define __DEVELOPER_H__

#include "engine.h"

/*======================================================================
 * developer program
 *======================================================================*/

extern int DeveloperFunction(Engine *engine, int argc, char *argv[]);

/*======================================================================
 * developer component
 *======================================================================*/

#define DEVELOPER_EMPTY (0)
#define DEVELOPER_NONE (1)
#define DEVELOPER_SIMPLE (2)
#define DEVELOPER_TRIAL (3)
#define DEVELOPER_CACHE (4)
#define DEVELOPER_TRACE (5)
#define DEVELOPER_TRACES (6)
#define DEVELOPER_HEAVY (7)
#define DEVELOPER_HEAVY_WORKER (8)
#define DEVELOPER_BOSS (9)
#define DEVELOPER_BOSS_WORKER (10)
#define DEVELOPER_SIMPLE_STORM (11)
#define DEVELOPER_SIMPLE_PULSE (12)
#define DEVELOPER_SIMPLE_DRIVER (13)
#define DEVELOPER_SIMPLE_WORKER (14)
#define DEVELOPER_GROUP_STORM (15)
#define DEVELOPER_GROUP_PULSE (16)
#define DEVELOPER_GROUP_DRIVER_GLOBAL (17)
#define DEVELOPER_GROUP_DRIVER_LOCAL (18)

extern SE_INT DeveloperInitialiseProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *data, SE_INT nargument, SE_REFERENCE *arguments);
extern SE_INT DeveloperFinaliseProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *data, SE_INT nargument, SE_REFERENCE *arguments);
extern SE_INT DeveloperExecuteProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *data, SE_INT nargument, SE_REFERENCE *arguments);

SE_INT empty(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters);
SE_INT simple(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters);
SE_INT trial(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters);
SE_INT cache(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters);
SE_INT trace(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters);
SE_INT traces(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters);
SE_INT boss(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters);
SE_INT boss_worker(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters);
SE_INT heavy(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters);
SE_INT heavy_worker(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters);
SE_INT simple_storm(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters);
SE_INT simple_pulse(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters);
SE_INT group_storm(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters);
SE_INT group_pulse(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters);
SE_INT group_driver_global(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters);
SE_INT group_driver_local(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters);
SE_INT simple_driver(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters);
SE_INT simple_worker(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters);

#endif

/***********************************************************************
 * EOF
 ***********************************************************************/
