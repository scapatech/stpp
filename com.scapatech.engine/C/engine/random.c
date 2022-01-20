/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * File: Random.c
 * Component: ScaPA Engine Random interface SOURCE FILE
 * Overview:
 * Author: Lyndon Clarke
 * Revisions: Initial version December 15, 1998
 *
 ***********************************************************************/

#include "engine.h"

void sdrand(int s)
{
  SE_XRandomSeed(s);
}

double drand(void)
{
    return SE_XRandomUniform();
}

double drandn(void)
{
    return SE_XRandomNormal();
}

/***********************************************************************
 * EOF
 ***********************************************************************/
