/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of packer
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1998/08/04 LJC Outline Implementation
 *
 ***********************************************************************/

#ifndef __PACKER_H__
#define __PACKER_H__

#include "engine.h"

extern int PackProcedure(unsigned procedure, unsigned nparameter, SE_XBYTE *buffer, unsigned size, unsigned *packed);
extern int PackParameters(unsigned nparameter, SE_XBYTE *buffer, unsigned size, unsigned *packed);
extern int PackParameter(int type, void *value, SE_XBYTE *buffer, unsigned size, unsigned *packed);

extern int UnpkProcedure(unsigned *procedure, unsigned *nparameter, SE_XBYTE *buffer, unsigned size, unsigned *packed);
extern int UnpkParameters(unsigned *nparameter, SE_XBYTE *buffer, unsigned size, unsigned *packed);
extern int UnpkParameter(int *type, void **value, SE_XBYTE *buffer, unsigned size, unsigned *packed);

#define SE_ERROR_MESSAGE_PACK_OVERFLOW ((SE_ERROR_MESSAGE) + (0X0001))
#define SE_ERROR_MESSAGE_NOSUCH_TYPE   ((SE_ERROR_MESSAGE) + (0X0002))
#define SE_ERROR_MESSAGE_UNPK_OVERFLOW ((SE_ERROR_MESSAGE) + (0X0003))
#define SE_ERROR_MESSAGE_UNKNOWN       ((SE_ERROR_MESSAGE) + (0X0004))

#endif

/***********************************************************************
 * EOF
 ***********************************************************************/
