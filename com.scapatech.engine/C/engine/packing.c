/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of packer
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1998/08/04 LJC Outline Implementation
 *
 ***********************************************************************/

#include "engine.h"

#define PACKER_SCALAR (0)
#define PACKER_STRING (1)
#define PACKER_BLOCK  (2)

/***********************************************************************
 * Function: PackProcedure
 * Purpose:  packs procedure into byte buffer
 * Parameters: 
 *          unsigned procedure  - the procedure
 *          unsigned nparameter - the number of parameters
 *          BYTE     *buffer    - pointer to buffer
 *          unsigned size       - size of buffer in bytes
 *          unsigned *packed    -  number of bytes packed     
 * Returns: int
 *          SUCCESS - on success
 *          FAILURE - on failure
 *          -ve     - on failure
 ***********************************************************************/

int PackProcedure(unsigned procedure, unsigned nparameter, SE_XBYTE *buffer, unsigned size, unsigned *packed)
{
	unsigned index = 0;

    unsigned tmppak;

	if ((index + sizeof(SE_INT) + sizeof(SE_INT)) > size)
	{
	  return SE_ERROR_MESSAGE_PACK_OVERFLOW;
	}

    tmppak = procedure;
    SE_XDTIntToNeutral(&tmppak);
    memcpy(&buffer[0],&tmppak,sizeof(SE_INT));
//	*((unsigned *)&buffer[0]) = procedure;
    tmppak = nparameter;
    SE_XDTIntToNeutral(&tmppak);
    memcpy(&buffer[4],&tmppak,sizeof(SE_INT));
//	*((unsigned *)&buffer[4]) = nparameter; /*!!!*/
	index += sizeof(SE_INT) + sizeof(SE_INT);

	*packed = index;
  
	return SUCCESS;
}

/***********************************************************************
 * Function: PackParameters
 * Purpose:  packs parameters into byte buffer
 * Parameters: 
 *          unsigned nparameter - the number of parameters
 *          BYTE     *buffer    - pointer to buffer
 *          unsigned size       - size of buffer in bytes
 *          unsigned *packed    -  number of bytes packed     
 * Returns: int
 *          SUCCESS - on success
 *          FAILURE - on failure
 *          -ve     - on failure
 ***********************************************************************/

int PackParameters(unsigned nparameter, SE_XBYTE *buffer, unsigned size, unsigned *packed)
{
	unsigned index = 0;

	if ((index + sizeof(SE_INT)) > size)
	{
	  return SE_ERROR_MESSAGE_PACK_OVERFLOW;
	}

	//
	// This is part of a message and thus must be converted to neutral format
	//
	memcpy(&buffer[0],&nparameter,sizeof(unsigned));
    SE_XDTIntToNeutral(&buffer[0]);
//	*((unsigned *)&buffer[0]) = nparameter;
	index += sizeof(SE_INT);

	*packed = index;
  
	return SUCCESS;
}

/***********************************************************************
 * Function: PackParameter
 * Purpose:  packs parameters into byte buffer
 * Parameters: 
 *          int      type      - parameter type
 *          void     *value    - parameter value
 *          unsigned size      - size of buffer in bytes
 *          unsigned *packed   - number of bytes packed     
 * Returns: int
 *          SUCCESS - on success
 *          FAILURE - on failure
 *          -ve     - on failure
 ***********************************************************************/

int PackParameter(int type, void *value, SE_XBYTE *buffer, unsigned size, unsigned *packed)
{
	unsigned  index = *packed;
	unsigned  l, m, lcopy;

	if ((index + sizeof(SE_INT)) > size)
	{
		return SE_ERROR_MESSAGE_PACK_OVERFLOW;
	}

	memcpy(&buffer[index], &type, sizeof(SE_INT));
    SE_XDTIntToNeutral(&buffer[index]);
	index += sizeof(SE_INT);

	switch (type)
	{
	case SE_BYTE_T:
	  m = PACKER_SCALAR;
	  l = sizeof(SE_BYTE);
	  break;
	case SE_SHORT_T:
	  m = PACKER_SCALAR;
	  l = sizeof(SE_SHORT);
	  break;
	case SE_INT_T:
	  m = PACKER_SCALAR;
	  l = sizeof(SE_INT);
	  break;
	case SE_LONG_T:
	  m = PACKER_SCALAR;
	  l = sizeof(SE_LONG);
	  break;
	case SE_FLOAT_T:
	  m = PACKER_SCALAR;
	  l = sizeof(SE_FLOAT);
	  break;
	case SE_DOUBLE_T:
	  m = PACKER_SCALAR;
	  l = sizeof(SE_DOUBLE);
	  break;
	case SE_STRING_T:
	  m = PACKER_STRING;
	  l = 1 + strlen(((SE_STRING *)value)->data);
	  break;
	case SE_BLOCK_T:
		m = PACKER_BLOCK;
		l = (((SE_BLOCK *)value)->size);
		break;
	case SE_SPAWN_T:
	  m = PACKER_SCALAR;
	  l = sizeof(SE_SPAWN);
	  break;
	case SE_SEMAPHORE_T:
	  m = PACKER_SCALAR;
	  l = sizeof(SE_SEMAPHORE);
	  break;
	case SE_VARIABLE_T:
	  m = PACKER_SCALAR;
	  l = sizeof(SE_VARIABLE);
	  break;
	default:
	  return SE_ERROR_MESSAGE_NOSUCH_TYPE;
	}

	if ((index + l) > size)
	{
		return SE_ERROR_MESSAGE_PACK_OVERFLOW;
	}

    lcopy = l;

	switch (m)
	{
	case PACKER_SCALAR:
	  memcpy(&buffer[index], value, l);
	  break;
	case PACKER_STRING:
	  SE_XDTIntToNeutral(&lcopy);
	  memcpy(&buffer[index], &lcopy, sizeof(SE_INT));
	  index += sizeof(SE_INT);
	  memcpy(&buffer[index], ((SE_STRING *)value)->data, l);
	  break;
	case PACKER_BLOCK:
		SE_XDTIntToNeutral(&lcopy);
		memcpy(&buffer[index], &lcopy, sizeof(SE_INT));
		index += sizeof(SE_INT);
		memcpy(&buffer[index], ((SE_BLOCK *)value)->data, l);
		break;
	default:
	  break;
	}

	switch (type)
	{
	case SE_BYTE_T:
	  //SE_XDTByteToNeutral(&buffer[index]);
	  break;
	case SE_SHORT_T:
	  SE_XDTShortToNeutral(&buffer[index]);
	  break;
	case SE_INT_T:
	  SE_XDTIntToNeutral(&buffer[index]);
	  break;
	case SE_LONG_T:
	  SE_XDTLongToNeutral(&buffer[index]);
	  break;
	case SE_FLOAT_T:
	  SE_XDTFloatToNeutral(&buffer[index]);
	  break;
	case SE_DOUBLE_T:
	  SE_XDTDoubleToNeutral(&buffer[index]);
	  break;
	case SE_STRING_T:
	case SE_BLOCK_T:
	  break;
	case SE_SPAWN_T:
	  SE_XDTIntToNeutral(&buffer[index]);
	  break;
	case SE_SEMAPHORE_T:
	  SE_XDTIntToNeutral(&buffer[index]);
	  break;
	case SE_VARIABLE_T:
	  SE_XDTIntToNeutral(&buffer[index]);
	  break;
	default:
	  return SE_ERROR_MESSAGE_NOSUCH_TYPE;
	}

	index += l;

	*packed = index;
 
	return SUCCESS;
}

/***********************************************************************
 * Function: UnpkProcedure
 * Purpose:  unpacks procedure from byte buffer
 * Parameters: 
 *          unsigned *procedure
 *          unsigned *nparameter
 *          BYTE     *buffer   - pointer to buffer
 *          unsigned size      - size of buffer in bytes
 *          unsigned *unpacked - number of bytes unpacked     
 * Returns: int
 *          SUCCESS - on success
 *          FAILURE - on failure
 *          -ve     - on failure
 ***********************************************************************/

int UnpkProcedure(unsigned *procedure, unsigned *nparameter, SE_XBYTE *buffer, unsigned size, unsigned *packed)
{
	unsigned index = 0;

    unsigned alignfix;

	if ((index + sizeof(SE_INT) + sizeof(SE_INT)) > size)
	{
	  return SE_ERROR_MESSAGE_UNPK_OVERFLOW;
	}

    memcpy(&alignfix,&buffer[0],sizeof(SE_INT));
    SE_XDTIntToNative(&alignfix);
    *procedure = alignfix;
//	*procedure  = *((unsigned *)&buffer[0]);
    memcpy(&alignfix,&buffer[4],sizeof(SE_INT));
    SE_XDTIntToNative(&alignfix);
    *nparameter = alignfix;
//	*nparameter = *((unsigned *)&buffer[4]); /*!!!*/
	index += sizeof(SE_INT) + sizeof(SE_INT);

	*packed = index;
 
	return SUCCESS;
}

/***********************************************************************
 * Function: UnpkParameters
 * Purpose:  unpacks parameters from byte buffer
 * Parameters: 
 *          unsigned *nparameter
 *          BYTE     *buffer   - pointer to buffer
 *          unsigned size      - size of buffer in bytes
 *          unsigned *unpacked - number of bytes unpacked     
 * Returns: int
 *          SUCCESS - on success
 *          FAILURE - on failure
 *          -ve     - on failure
 ***********************************************************************/

int UnpkParameters(unsigned *nparameter, SE_XBYTE *buffer, unsigned size, unsigned *packed)
{
	unsigned index = 0;

	if ((index + sizeof(SE_INT)) > size)
	{
	  return SE_ERROR_MESSAGE_UNPK_OVERFLOW;
	}

	memcpy(nparameter,&buffer[0],sizeof(unsigned));
	SE_XDTIntToNative(nparameter);
//	*nparameter = *((unsigned *)&buffer[0]);
	index += sizeof(SE_INT);

	*packed = index;
 
	return SUCCESS;
}

/***********************************************************************
 * Function: UnpkParameter
 * Purpose:  unpacks parameter from byte buffer
 * Parameters: 
 *          int      *type
 *          void     *value
 *          BYTE     *buffer   - pointer to buffer
 *          unsigned size      - size of buffer in bytes
 *          unsigned *unpacked - number of bytes unpacked     
 * Returns: int
 *          SUCCESS - on success
 *          FAILURE - on failure
 *          -ve     - on failure
 ***********************************************************************/

int UnpkParameter(int *type, void **value, SE_XBYTE *buffer, unsigned size, unsigned *packed)
{
	unsigned  index = *packed;
	unsigned  l, m;
	int slength;

	if ((index + sizeof(SE_INT)) > size)
	{
	  return SE_ERROR_MESSAGE_UNPK_OVERFLOW;
	}

	memcpy(type,&buffer[index],sizeof(int)); 	//copy the type over
	SE_XDTIntToNative(type);					//make it native
//	*type = *(SE_INT *)&buffer[index];
	index += sizeof(SE_INT);

	switch (*type)
	{
	case SE_BYTE_T:
	  m = PACKER_SCALAR;
	  l = sizeof(SE_BYTE);
	  break;
	case SE_SHORT_T:
	  m = PACKER_SCALAR;
	  l = sizeof(SE_SHORT);
	  break;
	case SE_INT_T:
	  m = PACKER_SCALAR;
	  l = sizeof(SE_INT);
	  break;
	case SE_LONG_T:
	  m = PACKER_SCALAR;
	  l = sizeof(SE_LONG);
	  break;
	case SE_FLOAT_T:
	  m = PACKER_SCALAR;
	  l = sizeof(SE_FLOAT);
	  break;
	case SE_DOUBLE_T:
	  m = PACKER_SCALAR;
	  l = sizeof(SE_DOUBLE);
	  break;
	case SE_STRING_T:
	case SE_BLOCK_T:
	  m = PACKER_STRING;
	  if ((index + sizeof(SE_INT)) > size)
	  {
		return SE_ERROR_MESSAGE_UNPK_OVERFLOW;
	  }
	  memcpy(&slength,&buffer[index],sizeof(int));
	  SE_XDTIntToNative(&slength);
	  l = sizeof(SE_INT) + slength;
//	  l = sizeof(SE_INT) + *(SE_INT *)&buffer[index];
	  break;
/*
	case SE_BLOCK_T:
		m = PACKER_STRING;
		if (index > size)
		{
			return SE_ERROR_MESSAGE_UNPK_OVERFLOW;
		}
		memcpy(&slength, &buffer[index], sizeof(int));
		SE_XDTIntToNative(&slength);
		l = slength;
		//	  l = sizeof(SE_INT) + *(SE_INT *)&buffer[index];
		break;
*/
	case SE_SPAWN_T:
	  m = PACKER_SCALAR;
	  l = sizeof(SE_SPAWN);
	  break;
	case SE_SEMAPHORE_T:
	  m = PACKER_SCALAR;
	  l = sizeof(SE_SEMAPHORE);
	  break;
	case SE_VARIABLE_T:
	  m = PACKER_SCALAR;
	  l = sizeof(SE_VARIABLE);
	  break;
	default:
	  return SE_ERROR_MESSAGE_NOSUCH_TYPE;
	}

	if ((index + l) > size)
	{
	  return SE_ERROR_MESSAGE_UNPK_OVERFLOW;
	}

	switch (m)
	{
	case PACKER_SCALAR:
	  /* fall thru */
	case PACKER_STRING:
	  *value = (void *)&buffer[index];
	  break;
	default:
	  return SE_ERROR_MESSAGE_UNKNOWN;
	}

	switch (*type)
	{
	case SE_BYTE_T:
	  //SE_XDTByteToNative(*value);
	  break;
	case SE_SHORT_T:
	  SE_XDTShortToNative(*value);
	  break;
	case SE_INT_T:
	  SE_XDTIntToNative(*value);
	  break;
	case SE_LONG_T:
	  SE_XDTLongToNative(*value);
	  break;
	case SE_FLOAT_T:
	  SE_XDTFloatToNative(*value);
	  break;
	case SE_DOUBLE_T:
	  SE_XDTDoubleToNative(*value);
	  break;
	case SE_STRING_T:
	case SE_BLOCK_T:
	  break;
	case SE_SPAWN_T:
	  SE_XDTIntToNative(*value);
	  break;
	case SE_SEMAPHORE_T:
	  SE_XDTIntToNative(*value);
	  break;
	case SE_VARIABLE_T:
	  SE_XDTIntToNative(*value);
	  break;
	default:
	  return SE_ERROR_MESSAGE_NOSUCH_TYPE;
	}

	index += l;

	*packed = index;
 
	return SUCCESS;

}

/***********************************************************************
 * EOF
 ***********************************************************************/
