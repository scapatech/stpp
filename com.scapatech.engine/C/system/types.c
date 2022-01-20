/***********************************************************************
 * Copyright (C) ScaPA Technologies Limited 1998, 1999
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of data types
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1998/11/09 LJC
 *            1999/11/08 Namespace overhaul
 ***********************************************************************/

#include "system.h"

static void R2(SE_XBYTE *data);
static void R4(SE_XBYTE *data);
static void R8(SE_XBYTE *data);


SE_XSHORT SE_XDTShortToAligned(SE_XSHORT* destination, void* srcbytes)
{
  memcpy(destination,srcbytes,sizeof(SE_XSHORT));
  return *destination;
}

SE_XINT SE_XDTIntToAligned(SE_XINT* destination, void* srcbytes)
{
  memcpy(destination,srcbytes,sizeof(SE_XINT));
  return *destination;
}

SE_XFLOAT SE_XDTFloatToAligned(SE_XFLOAT* destination, void* srcbytes)
{
  memcpy(destination,srcbytes,sizeof(SE_XFLOAT));
  return *destination;
}

SE_XLONG SE_XDTLongToAligned(SE_XLONG* destination, void* srcbytes)
{
  memcpy(destination,srcbytes,sizeof(SE_XLONG));
  return *destination;
}

SE_XDOUBLE SE_XDTDoubleToAligned(SE_XDOUBLE* destination, void* srcbytes)
{
  memcpy(destination,srcbytes,sizeof(SE_XDOUBLE));
  return *destination;
}

void SE_XDTByteToNative(void *data)
{
  /**/
}

void SE_XDTShortToNative(void *data)
{
  R2(data);
}

void SE_XDTIntToNative(void *data)
{
  R4(data);
}

void SE_XDTLongToNative(void *data)
{
  R8(data);
}

void SE_XDTFloatToNative(void *data)
{
  R4(data);
}

void SE_XDTDoubleToNative(void *data)
{
  R8(data);
}

void SE_XDTStringToNative(void *data)
{
  R4(data);
}

void SE_XDTByteToNeutral(void *data)
{
  /**/
}

void SE_XDTShortToNeutral(void *data)
{
  R2(data);
}

void SE_XDTIntToNeutral(void *data)
{
  R4(data);
}

void SE_XDTLongToNeutral(void *data)
{
  R8(data);
}

void SE_XDTFloatToNeutral(void *data)
{
  R4(data);
}

void SE_XDTDoubleToNeutral(void *data)
{
  R8(data);
}

void SE_XDTStringToNeutral(void *data)
{
  R4(data);
}

static void R2(SE_XBYTE *data)
{
#ifdef SE_XDT_REVERSE_BYTE_ORDER
  SE_XBYTE temp[2];
  SE_XBYTE sdata[2];
    
  memcpy(sdata,data,2);
//  fprintf(stderr,"converting %02X%02X (%d) to ",data[0],data[1],(SE_XSHORT)*sdata);
  
  temp[1] = data[0];
  temp[0] = data[1];

  data[0] = temp[0];
  data[1] = temp[1];
  
  memcpy(sdata,data,2);
//  fprintf(stderr,"%02X%02X (%d)\n",data[0],data[1], (SE_XSHORT)*sdata);
#endif
}

static void R4(SE_XBYTE *data)
{
#ifdef SE_XDT_REVERSE_BYTE_ORDER
  SE_XBYTE temp[4];
  SE_XBYTE sdata[4];

  memcpy(sdata,data,4);
//  fprintf(stderr,"converting %02X%02X%02X%02X (%d) to ",data[0],data[1],data[2],data[3], *(SE_XINT*)sdata);

  temp[3] = data[0];
  temp[2] = data[1];
  temp[1] = data[2];
  temp[0] = data[3];

  data[0] = temp[0];
  data[1] = temp[1];
  data[2] = temp[2];
  data[3] = temp[3];

  memcpy(sdata,data,4);
//  fprintf(stderr,"%02X%02X%02X%02X (%d)\n",data[0],data[1],data[2],data[3],*(SE_XINT*)sdata);
#endif
}

static void R8(SE_XBYTE *data)
{
#ifdef SE_XDT_REVERSE_BYTE_ORDER
  SE_XBYTE temp[8];
  SE_XBYTE sdata[8];
  
  memcpy(sdata,data,8);
//  fprintf(stderr,"converting %02X%02X%02X%02X%02X%02X%02X%02X (%lld) to ",data[0],data[1],data[2],data[3],data[4],data[5],data[6],data[7], *(SE_XLONG*)sdata);
  
  temp[7] = data[0];
  temp[6] = data[1];
  temp[5] = data[2];
  temp[4] = data[3];
  temp[3] = data[4];
  temp[2] = data[5];
  temp[1] = data[6];
  temp[0] = data[7];

  data[0] = temp[0];
  data[1] = temp[1];
  data[2] = temp[2];
  data[3] = temp[3];
  data[4] = temp[4];
  data[5] = temp[5];
  data[6] = temp[6];
  data[7] = temp[7];
  
  memcpy(sdata,data,8);
//  fprintf(stderr,"%01X%01X%01X%01X%01X%01X%01X%01X (%lld)\n",data[0],data[1],data[2],data[3],data[4],data[5],data[6],data[7], *(SE_XLONG*)sdata);
#endif
}

/***********************************************************************
 * EOF
 ***********************************************************************/
