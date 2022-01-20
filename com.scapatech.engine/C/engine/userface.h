/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of userface console
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1998/08/04 LJC Outline Implementation
 *
 ***********************************************************************/

/*
$Label: $
$Archive: /Build_3_0/com.scapatech.engine/C/engine/userface.h $
$Author: Neil $
$Date: 11/07/03 10:44 $
$Header: /Build_3_0/com.scapatech.engine/C/engine/userface.h 1     11/07/03 10:44 Neil $
$History: userface.h $
 * 
 * *****************  Version 1  *****************
 * User: Neil         Date: 11/07/03   Time: 10:44
 * Created in $/Build_3_0/com.scapatech.engine/C/engine
 * 
 * *****************  Version 1  *****************
 * User: Antony       Date: 2/09/02    Time: 15:07
 * Created in $/Build_2_0/src/Engine/C/engine
 * transfer to build 2
 * 
 * *****************  Version 2  *****************
 * User: Lyndon       Date: 5/16/00    Time: 4:34p
 * Updated in $/Build_1_1/src/Engine/engine
 * added support for message aggregation
 * 
 * *****************  Version 1  *****************
 * User: Lyndon       Date: 3/07/00    Time: 1:41p
 * Created in $/Build_1_1/src/Engine/engine
 * 
 * *****************  Version 1  *****************
 * User: Lyndon       Date: 11/22/99   Time: 5:08p
 * Created in $/Build_1_1/src/Engine/mercury
 * 
 * *****************  Version 8  *****************
 * User: Lyndon       Date: 7/30/99    Time: 11:32a
 * Updated in $/Build/src/Engine/mercury
 * 
 * *****************  Version 6  *****************
 * User: Lyndon       Date: 7/30/99    Time: 11:29a
 * Updated in $/Build/src/Engine/mercury
 * 
 * *****************  Version 5  *****************
 * User: Lyndon       Date: 7/30/99    Time: 11:26a
 * Updated in $/Build/src/Engine/mercury
 * 
 * *****************  Version 4  *****************
 * User: Lyndon       Date: 7/30/99    Time: 11:23a
 * Updated in $/Build/src/Engine/mercury
$JustDate: 11/07/03 $
$Log: /Build_3_0/com.scapatech.engine/C/engine/userface.h $
 * 
 * 1     11/07/03 10:44 Neil
 * 
 * 1     2/09/02 15:07 Antony
 * transfer to build 2
 * 
 * 2     5/16/00 4:34p Lyndon
 * added support for message aggregation
 * 
 * 1     3/07/00 1:41p Lyndon
 * 
 * 1     11/22/99 5:08p Lyndon
 * 
 * 8     7/30/99 11:32a Lyndon
 * 
 * 6     7/30/99 11:29a Lyndon
 * 
 * 5     7/30/99 11:26a Lyndon
 * 
 * 4     7/30/99 11:23a Lyndon
$Logfile: /Build_3_0/com.scapatech.engine/C/engine/userface.h $
$Modtime: 30/06/03 16:39 $
$Revision: 1 $
$Workfile: userface.h $
$NoKeywords: $ 
*/

#ifndef __USERFACE_H__
#define __USERFACE_H__

#include "engine.h"

typedef struct _Userface
{
  char *host;
  char *kind;
  char *port;

  Aggregate aggr;
  SE_XChannel channel;
  
} Userface;

extern int UserfaceFunction(Engine *engine, int argc, char *argv[]);
extern int UserfaceInitialise(Userface *self, int argc, char *argv[]);
extern int UserfaceExecute(Userface *self);
extern int UserfaceFinalise(Userface *self);
extern int UserfaceInitialiseProgram(Userface *self, char *script);
extern int UserfaceExecuteProgram(Userface *self);
extern int UserfaceFinaliseProgram(Userface *self, char *text);


#endif

/***********************************************************************
 * EOF
 ***********************************************************************/

