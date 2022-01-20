/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of program
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1998/08/04 LJC Outline Implementation
 *            2001/07/25 LJC Added block type constant
 *            2001/09/23 LJC Merged in scratch program implementation
 *
 ***********************************************************************/

#include "engine.h"

/***********************************************************************
 * Function: ProgramAcceptScratch
 * Purpose:  accept scratch program on channel
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramAcceptScratch(Program *self, SE_XChannel *channel)
{
  int okay;

  /*----------------------------------------
   * receive file name
   *----------------------------------------*/

  if ((okay = SE_XChannelRecv(channel, self->filename, SE_XFILE_NAME_ALLOC)) != SUCCESS)
  {
    DEBUGF(("ProgramAcceptScratch: ChannelRecv failed [%X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * read program from file
   *----------------------------------------*/

  if ((okay = ProgramFromFile(self)) != SUCCESS)
  {
    DEBUGF(("ProgramAcceptScratch: ProgramFromFile failed [%X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * completed with success
   *----------------------------------------*/

   return SUCCESS;
}

/***********************************************************************
 * Function: ProgramAccept
 * Purpose:  accept program on channel
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramAccept(Program *self, SE_XChannel *channel)
{
  int okay;

  /*----------------------------------------
   * clear file name
   *----------------------------------------*/

  memset(self->filename, 0, SE_XFILE_NAME_ALLOC);

  /*----------------------------------------
   * receive number of bytes
   *----------------------------------------*/

  if ((okay = SE_XChannelRecv(channel, &self->n_byte, sizeof(SE_INT))) != SUCCESS)
  {
    DEBUGF(("ProgramAccept: ChannelRecv failed [%X]\n", okay));
    return okay;
  }


SE_XDTIntToNative(&self->n_byte);
  /*----------------------------------------
   * check count
   *----------------------------------------*/

  if (! (self->n_byte > 0))
  {
    DEBUGF(("ProgramAccept: Bad count %d\n", self->n_byte));
    return SE_ERROR_PROGRAM_ILLEGAL_COUNT;
  }

  /*----------------------------------------
   * alloc bytes
   *----------------------------------------*/

   if ((okay = SE_XMemoryAlloc(self->n_byte, (void*)(&self->bytes))) != SUCCESS)
   {
     DEBUGF(("ProgramAccept: Out of memory\n"));
     return SE_ERROR_PROGRAM_EXHAUSTED_MEMORY;
   }

  /*----------------------------------------
   * read bytes
   *----------------------------------------*/

  if ((okay = SE_XChannelRecv(channel, self->bytes, self->n_byte)) != SUCCESS)
  {
    DEBUGF(("ProgramAccept: ChannelRecv failed [%X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * completed with success
   *----------------------------------------*/

   return SUCCESS;

}

/***********************************************************************
 * Function: ProgramFromFile
 * Purpose:  read program from file
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramFromFile(Program *self)
{
  FILE *f;
  int okay;

  /*----------------------------------------
   * open file
   *----------------------------------------*/

  if ((f = fopen(self->filename, "rb")) == (FILE *)NULL)
  {
    DEBUGF(("ProgramFromFile: Cannot open file \"%s\"\n", self->filename));
    return SE_ERROR_PROGRAM_FILE_CANNOT_OPEN;
  }

  /*----------------------------------------
   * determine number of bytes
   *----------------------------------------*/

   fseek(f, 0L, SEEK_END);
   self->n_byte = ftell(f);
   fseek(f, 0L, SEEK_SET);

  /*----------------------------------------
   * check count
   *----------------------------------------*/

   if (self->n_byte < 4)
   {
     DEBUGF(("ProgramFromFile: Bad count %d\n", self->n_byte));
     return SE_ERROR_PROGRAM_ILLEGAL_COUNT;
   }

  /*----------------------------------------
   * alloc bytes
   *----------------------------------------*/

   if ((okay = SE_XMemoryAlloc(self->n_byte, (void*)(&self->bytes))) != SUCCESS)
   {
     DEBUGF(("ProgramFromFile: Out of memory\n"));
     return SE_ERROR_PROGRAM_EXHAUSTED_MEMORY;
   }

  /*----------------------------------------
   * read bytes
   *----------------------------------------*/

  if (fread(self->bytes, 1, self->n_byte, f) != (unsigned) self->n_byte)
  {
    DEBUGF(("ProgramFromFile: Cannot read file\n"));
    return SE_ERROR_PROGRAM_FILE_CANNOT_READ;
  }

  /*----------------------------------------
   * close file
   *----------------------------------------*/
  
  (void) fclose(f);

  /*----------------------------------------
   * completed with success
   *----------------------------------------*/
  
   return SUCCESS;

}

/***********************************************************************
 * Function: ProgramIssue
 * Purpose:  issue program on channel
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramIssue(Program *self, SE_XChannel *channel)
{
  int okay;
  int neutral_bytes;

  /*----------------------------------------
   * send number of bytes
   *----------------------------------------*/
  neutral_bytes = self->n_byte;
  SE_XDTIntToNeutral(&neutral_bytes);

  if ((okay = SE_XChannelSend(channel, &neutral_bytes, sizeof(SE_INT))) != SUCCESS)
  {
    DEBUGF(("ProgramIssue: ChannelSend failed [%X]\n", okay));
    return okay;
  }

  //SE_XDTIntToNative(&neutral_bytes); //unnecessary

  /*----------------------------------------
   * check count
   *----------------------------------------*/

  if (! (self->n_byte > 0))
  {
    DEBUGF(("ProgramIssue: Bad count %d\n", self->n_byte));
    return SE_ERROR_PROGRAM_ILLEGAL_COUNT;
  }

  /*----------------------------------------
   * send bytes
   *----------------------------------------*/

  if ((okay = SE_XChannelSend(channel, self->bytes, self->n_byte)) != SUCCESS)
  {
    DEBUGF(("ProgramIssue: ChannelSend failed [%X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * completed with success
   *----------------------------------------*/

   return SUCCESS;

}

/***********************************************************************
 * Function: ProgramIssueScratch
 * Purpose:  issue scratch program on channel
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramIssueScratch(Program *self, SE_XChannel *channel)
{
  int okay;

  /*----------------------------------------
   * send file name
   *----------------------------------------*/

  if ((okay = SE_XChannelSend(channel, self->filename, SE_XFILE_NAME_ALLOC)) != SUCCESS)
  {
    DEBUGF(("ProgramIssueScratch: ChannelSend failed [%X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * completed with success
   *----------------------------------------*/

   return SUCCESS;

}

/***********************************************************************
 * Function: ProgramToFile
 * Purpose:  write program to file
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramToFile(Program *self)
{
  FILE *f;

  /*----------------------------------------
   * open file
   *----------------------------------------*/

  if ((f = fopen(self->filename, "wb")) == (FILE *)NULL)
  {
    DEBUGF(("ProgramToFile: Cannot open file \"%s\"\n", self->filename));
    return SE_ERROR_PROGRAM_FILE_CANNOT_OPEN;
  }

  /*----------------------------------------
   * write bytes
   *----------------------------------------*/

  if (fwrite(self->bytes, 1, self->n_byte, f) != (unsigned) self->n_byte)
  {
    DEBUGF(("ProgramToFile: Cannot write file\n"));
    return SE_ERROR_PROGRAM_CANNOT_WRITE;
  }

  /*----------------------------------------
   * close file
   *----------------------------------------*/
  
  (void) fclose(f);

  /*----------------------------------------
   * completed with success
   *----------------------------------------*/
  
   return SUCCESS;

}

/***********************************************************************
 * Function: ProgramClone
 * Purpose:  create a copy (clone) of a program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramClone(Program *self, Program *clone)
{
  int okay;

  /*----------------------------------------
   * clear file name
   *----------------------------------------*/

  memset(self->filename, 0, SE_XFILE_NAME_ALLOC);

  /*----------------------------------------
   * copy count
   *----------------------------------------*/

  clone->n_byte = self->n_byte;

  /*----------------------------------------
   * check count
   *----------------------------------------*/

  if (! (self->n_byte > 0))
  {
    DEBUGF(("ProgramClone: Bad count %d\n", self->n_byte));
    return SE_ERROR_PROGRAM_ILLEGAL_COUNT;
  }

  /*----------------------------------------
   * alloc bytes
   *----------------------------------------*/

   if ((okay = SE_XMemoryAlloc(clone->n_byte, (void*)(&clone->bytes))) != SUCCESS)
   {
     DEBUGF(("ProgramClone: Out of memory\n"));
     return SE_ERROR_PROGRAM_EXHAUSTED_MEMORY;
   }

  /*----------------------------------------
   * copy bytes
   *----------------------------------------*/

   memcpy(clone->bytes, self->bytes, self->n_byte);

  /*----------------------------------------
   * completed with success
   *----------------------------------------*/

   return SUCCESS;

}

/***********************************************************************
 * Function: ProgramConvert
 * Purpose:  convert program from neutral to native
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConvert(Program *self, Engine *engine)
{
  int okay, magic, start, xstart, index, i, n, type, nc, cp, ci;
  int alignfix;	//temporary variables to fix alignment problems

  // These variables are used when converting the engine's native procedure's constants
  SE_REFERENCE refer;
  int components, procedures, procedure_component;
  int* component_flags;

  /*----------------------------------------
   * magic
   *----------------------------------------*/

  if ((okay = ProgramConvertInt(self, PROGRAM_MAGIC_INDEX)) != SUCCESS)
  {
    return okay;
  }

  magic = SE_XDTIntToAligned(&alignfix,&self->bytes[PROGRAM_MAGIC_INDEX]);
//  magic = *(SE_INT *)&self->bytes[PROGRAM_MAGIC_INDEX];

  if (magic != 0XBEEFFEED)
  {
    return SE_ERROR_PROGRAM_ILLEGAL_MAGIC;
  }
  
  /*----------------------------------------
   * identification
   *----------------------------------------*/

  if ((okay = ProgramConvertInt(self, PROGRAM_IDENTIFICATION_INDEX)) != SUCCESS)
  {
    return okay;
  }

  start = SE_XDTIntToAligned(&alignfix,&self->bytes[PROGRAM_IDENTIFICATION_INDEX]);
//  start = *(SE_INT *)&self->bytes[PROGRAM_IDENTIFICATION_INDEX];

  if ((start < 0) || (! (start < self->n_byte)))
  {
    DEBUGF(("Bad index %d for identification section", start));
    return SE_ERROR_PROGRAM_ILLEGAL_INDEX;
  }

  if ((okay = ProgramConvertString(self, start + PROGRAM_IDENTIFICATION_NAME_INDEX)) != SUCCESS)
  {
    return okay;
  }


  /*----------------------------------------
   * controlbits
   *----------------------------------------*/

  if ((okay = ProgramConvertInt(self, PROGRAM_CONTROLBITS_INDEX)) != SUCCESS)
  {
    return okay;
  }

  /*----------------------------------------
   * configuration
   *----------------------------------------*/

  if ((okay = ProgramConvertInt(self, PROGRAM_CONFIGURATION_INDEX)) != SUCCESS)
  {
    return okay;
  }

  start = SE_XDTIntToAligned(&alignfix,&self->bytes[PROGRAM_CONFIGURATION_INDEX]);
//  start = *(SE_INT *)&self->bytes[PROGRAM_CONFIGURATION_INDEX];

  if ((start < 0) || (! (start < self->n_byte)))
  {
    DEBUGF(("Bad index %d for configuration section", start));
    return SE_ERROR_PROGRAM_ILLEGAL_INDEX;
  }

  if ((okay = ProgramConvertInt(self, start + PROGRAM_CONFIGURATION_OBJECTS_INDEX)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramConvertInt(self, start + PROGRAM_CONFIGURATION_SPAWNS_INDEX)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramConvertInt(self, start + PROGRAM_CONFIGURATION_AGENTS_INDEX)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramConvertInt(self, start + PROGRAM_CONFIGURATION_SEMAPHORES_INDEX)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramConvertInt(self, start + PROGRAM_CONFIGURATION_VARIABLES_INDEX)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramConvertInt(self, start + PROGRAM_CONFIGURATION_STRINGS_INDEX)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramConvertInt(self, start + PROGRAM_CONFIGURATION_CONTAINERS_INDEX)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramConvertInt(self, start + PROGRAM_CONFIGURATION_SIMULATERS_INDEX)) != SUCCESS)
  {
    return okay;
  }


  if ((okay = ProgramConvertInt(self, start + PROGRAM_CONFIGURATION_NMACHINE_INDEX)) != SUCCESS)
  {
    return okay;
  }	

#ifdef DEBUG
printf("got to NMACHINE ok\n");
#endif
  n = SE_XDTIntToAligned(&alignfix,&self->bytes[start + PROGRAM_CONFIGURATION_NMACHINE_INDEX]);
//   n = *(SE_INT *)&self->bytes[start + PROGRAM_CONFIGURATION_NMACHINE_INDEX];

  if (n < 0)
  {
    DEBUGF(("Bad count %d for configuration machines", n));
    return SE_ERROR_PROGRAM_ILLEGAL_INDEX;
  }

#ifdef DEBUG
printf("about to convert %d machines\n",n);
#endif

  for (i = 0; i < n; i++)
  {
    if ((okay = ProgramConvertInt(self, start + PROGRAM_CONFIGURATION_MACHINES_INDEX + i * sizeof(SE_INT))) != SUCCESS)
    {
      return okay;
    }
   
    xstart = start + SE_XDTIntToAligned(&alignfix,&self->bytes[start + PROGRAM_CONFIGURATION_MACHINES_INDEX + i * sizeof(SE_INT)]);
//    xstart = start + *(SE_INT *)&self->bytes[start + PROGRAM_CONFIGURATION_MACHINES_INDEX + i * sizeof(SE_INT)];

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_CONFIGURATION_MACHINE_HOSTNAME_INDEX)) != SUCCESS)
    {
      return okay;
    }

    index = SE_XDTIntToAligned(&alignfix,&self->bytes[xstart + PROGRAM_CONFIGURATION_MACHINE_HOSTNAME_INDEX]);
//    index = *(SE_INT *)&self->bytes[xstart + PROGRAM_CONFIGURATION_MACHINE_HOSTNAME_INDEX];

    if ((okay = ProgramConvertString(self, xstart + index)) != SUCCESS)
    {
     return okay;
    }

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_CONFIGURATION_MACHINE_TRANSPORT_INDEX)) != SUCCESS)
    {
      return okay;
    }

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_CONFIGURATION_MACHINE_PORTNAME_INDEX)) != SUCCESS)
    {
      return okay;
    }

    if ((okay = ProgramConvertString(self, xstart + SE_XDTIntToAligned(&alignfix,&self->bytes[xstart + PROGRAM_CONFIGURATION_MACHINE_PORTNAME_INDEX]))) != SUCCESS)
    {
      return okay;
    }

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_CONFIGURATION_MACHINE_ENCODING_INDEX)) != SUCCESS)
    {
      return okay;
    }

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_CONFIGURATION_MACHINE_USERNAME_INDEX)) != SUCCESS)
    {
      return okay;
    }

    index = SE_XDTIntToAligned(&alignfix,&self->bytes[xstart + PROGRAM_CONFIGURATION_MACHINE_USERNAME_INDEX]);
//    index = *(SE_INT *)&self->bytes[xstart + PROGRAM_CONFIGURATION_MACHINE_USERNAME_INDEX];

    if ((okay = ProgramConvertString(self, xstart + index)) != SUCCESS)
    {
      return okay;
    }

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_CONFIGURATION_MACHINE_PASSWORD_INDEX)) != SUCCESS)
    {
      return okay;
    }

    index = SE_XDTIntToAligned(&alignfix,&self->bytes[xstart + PROGRAM_CONFIGURATION_MACHINE_PASSWORD_INDEX]);
//    index = *(SE_INT *)&self->bytes[xstart + PROGRAM_CONFIGURATION_MACHINE_PASSWORD_INDEX];

    if ((okay = ProgramConvertString(self, xstart + index)) != SUCCESS)
    {
      return okay;
    }

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_CONFIGURATION_MACHINE_USERLIMIT_INDEX)) != SUCCESS)
    {
      return okay;
    }

  }

  if ((okay = ProgramConvertInt(self, start + PROGRAM_CONFIGURATION_NCLUSTER_INDEX)) != SUCCESS)
  {
    return okay;
  }	

  nc = SE_XDTIntToAligned(&alignfix,&self->bytes[start + PROGRAM_CONFIGURATION_NCLUSTER_INDEX]);

#ifdef DEBUG
printf("Cluster count = %d\n",nc);
#endif

  if (nc < 0)
  {
    DEBUGF(("Bad count %d for configuration clusters", n));
    return SE_ERROR_PROGRAM_ILLEGAL_INDEX;
  }

  if ((okay = ProgramConvertInt(self, start + PROGRAM_CONFIGURATION_CLUSTERS_INDEX)) != SUCCESS)
  {
    return okay;
  }	

  cp = SE_XDTIntToAligned(&alignfix,&self->bytes[start + PROGRAM_CONFIGURATION_CLUSTERS_INDEX]);

#ifdef DEBUG
printf("Cluster pointer = %d, start = %d\n",cp,start);
#endif


  // for every cluster
  for (i = 0; i < nc; i++)
  {
    int hosts;

#ifdef DEBUG
printf("decoding %d\n",i);
#endif
    if ((okay = ProgramConvertInt(self, start + cp)) != SUCCESS)
    {
      return okay;
    }

	// the number of hosts in this cluster
    hosts = SE_XDTIntToAligned(&alignfix,&self->bytes[start + cp]);

#ifdef DEBUG
printf("read hosts from %d, hosts = %d\n",(start+cp),hosts);
#endif

	// skip the pointer to the hosts
	cp = cp + sizeof(SE_INT);

	for (ci = 0; ci < hosts; ci++) 
	{
      if ((okay = ProgramConvertInt(self, start + cp + ci * sizeof(SE_INT))) != SUCCESS)
	  {
        return okay;
	  }
	}

	// change the pointer to point to the next cluster
    cp = cp + (hosts * sizeof(SE_INT));

  }


  /*----------------------------------------
   * symbols
   *----------------------------------------*/

  if ((okay = ProgramConvertInt(self, PROGRAM_SYMBOLS_INDEX)) != SUCCESS)
  {
    return okay;
  }

  start = SE_XDTIntToAligned(&alignfix,&self->bytes[PROGRAM_SYMBOLS_INDEX]);
//  start = *(SE_INT *)&self->bytes[PROGRAM_SYMBOLS_INDEX];

  if ((start < 0) || (! (start < self->n_byte)))
  {
    DEBUGF(("Bad index %d for symbols section", start));
    return SE_ERROR_PROGRAM_ILLEGAL_INDEX;
  }

  if ((okay = ProgramConvertInt(self, start + PROGRAM_SYMBOLS_NSYMBOL_INDEX)) != SUCCESS)
  {
    return okay;
  }

  n = SE_XDTIntToAligned(&alignfix,&self->bytes[start + PROGRAM_SYMBOLS_NSYMBOL_INDEX]);
//  n = *(SE_INT *)&self->bytes[start + PROGRAM_SYMBOLS_NSYMBOL_INDEX];

  if (n < 0)
  {
    DEBUGF(("Bad count %d for symbols", n));
    return SE_ERROR_PROGRAM_ILLEGAL_INDEX;
  }

  for (i = 0; i < n; i++)
  {
    if ((okay = ProgramConvertInt(self, start + PROGRAM_SYMBOLS_SYMBOLS_INDEX + i * sizeof(SE_INT))) != SUCCESS)
    {
      return okay;
    }
    
    xstart = start + SE_XDTIntToAligned(&alignfix,&self->bytes[start + PROGRAM_SYMBOLS_SYMBOLS_INDEX + i * sizeof(SE_INT)]);
//    xstart = start + *(SE_INT *)&self->bytes[start + PROGRAM_SYMBOLS_SYMBOLS_INDEX + i * sizeof(SE_INT)];

    if ((okay = ProgramConvertString(self, xstart + PROGRAM_SYMBOLS_SYMBOL_STRING_INDEX)) != SUCCESS)
    {
      return okay;
    }
  }

  /*----------------------------------------
   * constants
   *----------------------------------------*/

  if ((okay = ProgramConvertInt(self, PROGRAM_CONSTANTS_INDEX)) != SUCCESS)
  {
    return okay;
  }

  start = SE_XDTIntToAligned(&alignfix,&self->bytes[PROGRAM_CONSTANTS_INDEX]);
//  start = *(SE_INT *)&self->bytes[PROGRAM_CONSTANTS_INDEX];

  if ((start < 0) || (! (start < self->n_byte)))
  {
    DEBUGF(("Bad index %d for constants section", start));
    return SE_ERROR_PROGRAM_ILLEGAL_INDEX;
  }

  if ((okay = ProgramConvertInt(self, start + PROGRAM_CONSTANTS_NCONSTANT_INDEX)) != SUCCESS)
  {
    return okay;
  }

  n = SE_XDTIntToAligned(&alignfix,&self->bytes[start + PROGRAM_CONSTANTS_NCONSTANT_INDEX]);
//  n = *(SE_INT *)&self->bytes[start + PROGRAM_CONSTANTS_NCONSTANT_INDEX];

  if (n < 0)
  {
    DEBUGF(("Bad count %d for constants", n));
    return SE_ERROR_PROGRAM_ILLEGAL_INDEX;
  }

  for (i = 0; i < n; i++)
  {
    if ((okay = ProgramConvertInt(self, start + PROGRAM_CONSTANTS_CONSTANTS_INDEX + i * sizeof(SE_INT))) != SUCCESS)
    {
      return okay;
    }
    
    xstart = start + SE_XDTIntToAligned(&alignfix,&self->bytes[start + PROGRAM_CONSTANTS_CONSTANTS_INDEX + i * sizeof(SE_INT)]);
//    xstart = start + *(SE_INT *)&self->bytes[start + PROGRAM_CONSTANTS_CONSTANTS_INDEX + i * sizeof(SE_INT)];

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_CONSTANTS_CONSTANT_SYMBOL_INDEX)) != SUCCESS)
    {
      return okay;
    }

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_CONSTANTS_CONSTANT_TYPE_INDEX)) != SUCCESS)
    {
      return okay;
    }

    type = SE_XDTIntToAligned(&alignfix,&self->bytes[xstart + PROGRAM_CONSTANTS_CONSTANT_TYPE_INDEX]);
//    type = *(SE_INT *)&self->bytes[xstart + PROGRAM_CONSTANTS_CONSTANT_TYPE_INDEX];

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_CONSTANTS_CONSTANT_VALUE_INDEX)) != SUCCESS)
    {
      return okay;
    }

    index = SE_XDTIntToAligned(&alignfix,&self->bytes[xstart + PROGRAM_CONSTANTS_CONSTANT_VALUE_INDEX]);
//    index = *(SE_INT *)&self->bytes[xstart + PROGRAM_CONSTANTS_CONSTANT_VALUE_INDEX];

    switch (type)
    {
    case SE_BYTE_T:
      if ((okay = ProgramConvertByte(self, xstart + index)) != SUCCESS)
      {
	return okay;
      }
      break;
    case SE_SHORT_T:
      if ((okay = ProgramConvertShort(self, xstart + index)) != SUCCESS)
      {
	return okay;
      }
      break;
    case SE_INT_T:
      if ((okay = ProgramConvertInt(self, xstart + index)) != SUCCESS)
      {
	return okay;
      }
      break;
    case SE_LONG_T:
      if ((okay = ProgramConvertLong(self, xstart + index)) != SUCCESS)
      {
	return okay;
      }
      break;
    case SE_FLOAT_T:
      if ((okay = ProgramConvertFloat(self, xstart + index)) != SUCCESS)
      {
	return okay;
      }
      break;
    case SE_DOUBLE_T:
      if ((okay = ProgramConvertDouble(self, xstart + index)) != SUCCESS)
      {
	return okay;
      }
      break;
    case SE_STRING_T:
      if ((okay = ProgramConvertString(self, xstart + index)) != SUCCESS)
      {
	return okay;
      }
      break;
    case SE_BLOCK_T:
      if ((okay = ProgramConvertBlock(self, xstart + index)) != SUCCESS)
      {
	return okay;
      }
      break;
    default:
      return SE_ERROR_PROGRAM_ILLEGAL_CONSTANT;
    }
  }

  /*----------------------------------------
   * manifests
   *----------------------------------------*/

  if ((okay = ProgramConvertInt(self, PROGRAM_MANIFESTS_INDEX)) != SUCCESS)
  {
    return okay;
  }

  start = SE_XDTIntToAligned(&alignfix,&self->bytes[PROGRAM_MANIFESTS_INDEX]);
//  start = *(SE_INT *)&self->bytes[PROGRAM_MANIFESTS_INDEX];

  if ((start < 0) || (! (start < self->n_byte)))
  {
    DEBUGF(("Bad index %d for manifests section", start));
    return SE_ERROR_PROGRAM_ILLEGAL_INDEX;
  }

  if ((okay = ProgramConvertInt(self, start + PROGRAM_MANIFESTS_NMANIFEST_INDEX)) != SUCCESS)
  {
    return okay;
  }

  n = SE_XDTIntToAligned(&alignfix,&self->bytes[start + PROGRAM_MANIFESTS_NMANIFEST_INDEX]);
//  n = *(SE_INT *)&self->bytes[start + PROGRAM_MANIFESTS_NMANIFEST_INDEX];

  if (n < 0)
  {
    DEBUGF(("Bad count %d for manifests", n));
    return SE_ERROR_PROGRAM_ILLEGAL_INDEX;
  }

  for (i = 0; i < n; i++)
  {
    if ((okay = ProgramConvertInt(self, start + PROGRAM_MANIFESTS_MANIFESTS_INDEX + i * sizeof(SE_INT))) != SUCCESS)
    {
      return okay;
    }
    
    xstart = start + SE_XDTIntToAligned(&alignfix,&self->bytes[start + PROGRAM_MANIFESTS_MANIFESTS_INDEX + i * sizeof(SE_INT)]);
//    xstart = start + *(SE_INT *)&self->bytes[start + PROGRAM_MANIFESTS_MANIFESTS_INDEX + i * sizeof(SE_INT)];

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_MANIFESTS_MANIFEST_SYMBOL_INDEX)) != SUCCESS)
    {
      return okay;
    }

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_MANIFESTS_MANIFEST_FLAGS_INDEX)) != SUCCESS)
    {
      return okay;
    }

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_MANIFESTS_MANIFEST_TYPE_INDEX)) != SUCCESS)
    {
      return okay;
    }

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_MANIFESTS_MANIFEST_INITIAL_INDEX)) != SUCCESS)
    {
      return okay;
    }
  }

  /*----------------------------------------
   * reserved2
   *----------------------------------------*/

  /*----------------------------------------
   * components
   *----------------------------------------*/

  if ((okay = ProgramConvertInt(self, PROGRAM_COMPONENTS_INDEX)) != SUCCESS)
  {
    return okay;
  }

  start = SE_XDTIntToAligned(&alignfix,&self->bytes[PROGRAM_COMPONENTS_INDEX]);
//  start = *(SE_INT *)&self->bytes[PROGRAM_COMPONENTS_INDEX];

  if ((start < 0) || (! (start < self->n_byte)))
  {
    DEBUGF(("Bad index %d for components section", start));
    return SE_ERROR_PROGRAM_ILLEGAL_INDEX;
  }

  if ((okay = ProgramConvertInt(self, start + PROGRAM_COMPONENTS_NCOMPONENT_INDEX)) != SUCCESS)
  {
    return okay;
  }

  n = SE_XDTIntToAligned(&alignfix,&self->bytes[start + PROGRAM_COMPONENTS_NCOMPONENT_INDEX]);
//  n = *(SE_INT *)&self->bytes[start + PROGRAM_COMPONENTS_NCOMPONENT_INDEX];

  if (n < 0)
  {
    DEBUGF(("Bad count %d for components", n));
    return SE_ERROR_PROGRAM_ILLEGAL_INDEX;
  }

  for (i = 0; i < n; i++)
  {
    int flags;

    if ((okay = ProgramConvertInt(self, start + PROGRAM_COMPONENTS_COMPONENTS_INDEX + i * sizeof(SE_INT))) != SUCCESS)
    {
      return okay;
    }
    
    xstart = start + SE_XDTIntToAligned(&alignfix,&self->bytes[start + PROGRAM_COMPONENTS_COMPONENTS_INDEX + i * sizeof(SE_INT)]);
//    xstart = start + *(SE_INT *)&self->bytes[start + PROGRAM_COMPONENTS_COMPONENTS_INDEX + i * sizeof(SE_INT)];

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_COMPONENTS_COMPONENT_SYMBOL_INDEX)) != SUCCESS)
    {
      return okay;
    }

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_COMPONENTS_COMPONENT_FLAGS_INDEX)) != SUCCESS)
    {
      return okay;
    }

    flags = SE_XDTIntToAligned(&alignfix,&self->bytes[xstart + PROGRAM_COMPONENTS_COMPONENT_FLAGS_INDEX]);
//    flags = *(SE_INT *)&self->bytes[xstart + PROGRAM_COMPONENTS_COMPONENT_FLAGS_INDEX];

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_COMPONENTS_COMPONENT_MODULE_INDEX)) != SUCCESS)
    {
      return okay;
    }

    index = SE_XDTIntToAligned(&alignfix,&self->bytes[xstart + PROGRAM_COMPONENTS_COMPONENT_MODULE_INDEX]);
//    index = *(SE_INT *)&self->bytes[xstart + PROGRAM_COMPONENTS_COMPONENT_MODULE_INDEX];

    if ((flags & PROGRAM_COMPONENT_EMBEDDED) == PROGRAM_COMPONENT_EMBEDDED)
    {
      if ((okay = ProgramConvertBlock(self, xstart + index)) != SUCCESS)
      {
	    return okay;
      }
    }
    else
    {
      if ((okay = ProgramConvertString(self, xstart + index)) != SUCCESS)
      {
	    return okay;
      }
    }
  }

  /*----------------------------------------
   * procedures
   *----------------------------------------*/

  if ((okay = ProgramConvertInt(self, PROGRAM_PROCEDURES_INDEX)) != SUCCESS)
  {
    return okay;
  }

  start = SE_XDTIntToAligned(&alignfix,&self->bytes[PROGRAM_PROCEDURES_INDEX]);
//  start = *(SE_INT *)&self->bytes[PROGRAM_PROCEDURES_INDEX];

  if ((start < 0) || (! (start < self->n_byte)))
  {
    DEBUGF(("Bad index %d for procedures section", start));
    return SE_ERROR_PROGRAM_ILLEGAL_INDEX;
  }

  if ((okay = ProgramConvertInt(self, start + PROGRAM_PROCEDURES_NPROCEDURE_INDEX)) != SUCCESS)
  {
    return okay;
  }

  n = SE_XDTIntToAligned(&alignfix,&self->bytes[start + PROGRAM_PROCEDURES_NPROCEDURE_INDEX]);
//  n = *(SE_INT *)&self->bytes[start + PROGRAM_PROCEDURES_NPROCEDURE_INDEX];

  if (n < 0)
  {
    DEBUGF(("Bad count %d for procedures", n));
    return SE_ERROR_PROGRAM_ILLEGAL_INDEX;
  }

  for (i = 0; i < n; i++)
  {
    int component;
    SE_REFER temp;
    int flags;

    if ((okay = ProgramConvertInt(self, start + PROGRAM_PROCEDURES_PROCEDURES_INDEX + i * sizeof(SE_INT))) != SUCCESS)
    {
      return okay;
    }
    
    xstart = start + SE_XDTIntToAligned(&alignfix,&self->bytes[start + PROGRAM_PROCEDURES_PROCEDURES_INDEX + i * sizeof(SE_INT)]);
//    xstart = start + *(SE_INT *)&self->bytes[start + PROGRAM_PROCEDURES_PROCEDURES_INDEX + i * sizeof(SE_INT)];

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_PROCEDURES_PROCEDURE_SYMBOL_INDEX)) != SUCCESS)
    {
      return okay;
    }

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_PROCEDURES_PROCEDURE_COMPONENT_INDEX)) != SUCCESS)
    {
      return okay;
    }

    component = SE_XDTIntToAligned(&alignfix,&self->bytes[xstart + PROGRAM_PROCEDURES_PROCEDURE_COMPONENT_INDEX]);
//    component = *(SE_INT *)&self->bytes[xstart + PROGRAM_PROCEDURES_PROCEDURE_COMPONENT_INDEX];

    if ((okay = ProgramComponentsComponentFlags(self, component, &temp)) != SUCCESS)
    {
  	  return okay;
    }

    flags = SE_XDTIntToAligned(&alignfix,temp.pvalue);
//    flags = *(SE_INT *)(temp.pvalue);

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_PROCEDURES_PROCEDURE_METHOD_INDEX)) != SUCCESS)
    {
      return okay;
    }

    if ((okay = ProgramConvertInt(self, xstart + PROGRAM_PROCEDURES_PROCEDURE_SPECIAL_INDEX)) != SUCCESS)
    {
      return okay;
    }

    index = SE_XDTIntToAligned(&alignfix,&self->bytes[xstart + PROGRAM_PROCEDURES_PROCEDURE_SPECIAL_INDEX]);
//    index = *(SE_INT *)&self->bytes[xstart + PROGRAM_PROCEDURES_PROCEDURE_SPECIAL_INDEX];

    if ((flags & PROGRAM_COMPONENT_TYPE_BITS) == PROGRAM_COMPONENT_NATIVE)
    {
      /* special is block offset or -ve */
      if (! (index < 0))
      {
	    if ((okay = ProgramConvertBlock(self, xstart + index)) != SUCCESS)
	    {
	      return okay;
	    }
      }
    }
    else
    {
	  /* special is string offset or -ve */
      if (! (index < 0))
      {
	    if ((okay = ProgramConvertString(self, xstart + index)) != SUCCESS)
	    {
	        return okay;
	    }
      }
    }
  }

  /*----------------------------------------
   * procedure bodies
   *----------------------------------------*/

  //
  // Get the number of components
  //
  if ((okay = ProgramComponentsComponents(self, &refer)) != SUCCESS)
  {
    DEBUGF(("ProgramComponentsComponents failed [%X]", okay));
    return okay;
  }
  components = SE_XDTIntToAligned((SE_XINT*)&alignfix,refer.pvalue);

  //
  // Get the flags for all the components and store them in an array
  //  
  component_flags = (int*) malloc(components * sizeof(SE_XINT));
  
  for (i = 0; i < components; i++) {
    if ((okay = ProgramComponentsComponentFlags(self,i,&refer)) != SUCCESS)
    {
      DEBUGF(("PogramComponentsComponentFlags failed [%X]",okay));
      return okay;
    }
    
    component_flags[i] = SE_XDTIntToAligned((SE_XINT*)&alignfix,refer.pvalue);
    
  }//end for

  //
  // Get the number of procedures
  //
  if ((okay = ProgramProceduresProcedures(self,&refer)) != SUCCESS)
  {
    free(component_flags);
    DEBUGF(("ProgramProceduresProcedures failed [%x]",okay));
    return okay;
  }
  procedures = SE_XDTIntToAligned((SE_XINT*)&alignfix,refer.pvalue);

  //
  // For each procedure, get its component
  //  
  for (i = 0; i < procedures; i++) {

    if ((okay = ProgramProceduresProcedureComponent(self,i,&refer)) != SUCCESS)
    {
      free(component_flags);
      DEBUGF(("ProgramProceduresProcedureComponent failed [%x]",okay));
      return okay;
    }
    procedure_component = SE_XDTIntToAligned((SE_XINT*)&alignfix,refer.pvalue);
    
    //
    // Check the components flags to see if the component & procedure are native
    //
    switch (component_flags[procedure_component] & PROGRAM_COMPONENT_TYPE_BITS)
    {
      case PROGRAM_COMPONENT_NATIVE:
      {
        SE_BLOCK* special;
        SE_STRING* component_module;
        SE_XLibrary component_lib;
        char filename[SE_XSTRING_ALLOC];
        SE_CONVERT_NATIVE_BLOCK convert_func = NULL;
        SE_INT k = 0;
        
        //
        // If the procedure is native then get its "special" data which is the code
        // that the engine will run
        //
        if ((okay = ProgramProceduresProcedureSpecial(self,i,&refer)) != SUCCESS)
        {
          free(component_flags);
          DEBUGF(("ProgramProceduresProcedureSpecial failed [%X]",okay));
          return okay;
        }
        special = (SE_BLOCK*)(refer.pvalue);
        
        if (refer.type == SE_BLOCK_T) {
          
          if ((okay = ProgramComponentsComponentModule(self,procedure_component,&refer)) != SUCCESS)
          {
            free(component_flags);
            DEBUGF(("ProgramComponentsComponentModule failed [%X]",okay));
            return okay;
          }
          component_module = (SE_STRING*)(refer.pvalue);
         
         
          if ((component_module->data[0] != '/') && (component_module->data[0] != '\\'))
          {
            sprintf(filename,"%s/%s.%s",engine->directory,component_module->data,SE_XLIBRARY_EXTENSION);
          }
          else
          {
            sprintf(filename,"%s.%s",component_module->data,SE_XLIBRARY_EXTENSION);
          }

          
          for (k = 0; filename[k] != (char)(0); k++) {
            if ((filename[k] == '/') || (filename[k] == '\\')) {
              if (filename[k] != SE_XPATH_SEPARATOR_CHAR) {
                filename[k] = SE_XPATH_SEPARATOR_CHAR;
              }
            }
          } 

          if ((okay = SE_XLibraryCreate(&component_lib,filename)) != SUCCESS)
          {
            free(component_flags);
            DEBUGF(("Program SE_XLibraryCreate failed [%X]"));
            return okay;
          }
          
          if ((okay = SE_XLibrarySymbol(&component_lib,"SE_ConvertNativeBlock",(void**)&convert_func)) != SUCCESS)
          {
            free(component_flags);
            DEBUGF(("SE_XLibrarySymbol failed [%X]"));
            return okay;
          }
                    
          if ((okay = convert_func((SE_XBYTE*)&special->data)) != SUCCESS) 
          {
            free(component_flags);
            DEBUGF(("SE_ConvertNativeBlock failed [%X]"));
            return okay;
          }
          
          (void)SE_XLibraryDelete(&component_lib);
              
        }
        
        break;
      }
      default:
      {
        //fprintf(stderr,"ProgramConvert Non native procedure found\n");
      }
    }
    
  }//end for
    

  free(component_flags);

  /*----------------------------------------
   * completed with success
   *----------------------------------------*/
  
  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramScratch
 * Purpose:  create scratch of native program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramScratch(Program *self, Program *scratch)
{
  SE_XEnvironment tmp;
  char key[32];
  SE_REFER refer;
  SE_INT alignfix;
  SE_INT i, okay, count, point;

  /*----------------------------------------
   * get the environment tmp path
   *----------------------------------------*/

  if ((okay = SE_XEnvironmentTmp(&tmp)) != SUCCESS)
  {
    DEBUGF(("ProgramScratch: SE_XEnvironmentTmp failed [%d]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * set the key which will be used to make
   * up scratch filenames for program and the
   * embedded component blocks ...
   *----------------------------------------*/

#ifdef WIN32
  sprintf(key, "_X%08X_X%04X", GetTickCount(), GetCurrentProcessId());
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  sprintf(key, "_X%08X_X%08X", (unsigned int) clock(), (unsigned int) getpid());
#endif

  /*----------------------------------------
   * generate the scratch filename
   *----------------------------------------*/

  sprintf(scratch->filename, "%s%s.TMP", tmp.string, key);

  /*----------------------------------------
   * lookup number of components
   *----------------------------------------*/

  if ((okay = ProgramComponentsComponents(self, &refer)) != SUCCESS)
  {
      return okay;
  }

  count = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//  count = *(SE_INT *)refer.pvalue;

  /*----------------------------------------
   * check byte count
   *----------------------------------------*/

  if (! (self->n_byte > 0))
  {
    DEBUGF(("ProgramScratch: Bad count %d\n", self->n_byte));
    return SE_ERROR_PROGRAM_ILLEGAL_COUNT;
  }

  /*----------------------------------------
   * compute scratch byte count
   *----------------------------------------*/

  scratch->n_byte = 1 + self->n_byte + sizeof(SE_INT) + (count * sizeof(SE_INT)) + (count * (12 + 4 + SE_XFILE_NAME_ALLOC));

  /*----------------------------------------
   * alloc scratch bytes
   *----------------------------------------*/

   if ((okay = SE_XMemoryAlloc(scratch->n_byte, (void*)(&scratch->bytes))) != SUCCESS)
   {
     DEBUGF(("ProgramScratch: Out of memory\n"));
     return SE_ERROR_PROGRAM_EXHAUSTED_MEMORY;
   }

  /*----------------------------------------
   * copy bytes to scratch
   *----------------------------------------*/

   memcpy(scratch->bytes, self->bytes, self->n_byte);
   point = self->n_byte;

  /*----------------------------------------
   * redo index block elements of scratch
   *----------------------------------------*/

  memcpy(&scratch->bytes[PROGRAM_RESERVED],&scratch->bytes[PROGRAM_COMPONENTS_INDEX],sizeof(SE_INT));
  memcpy(&scratch->bytes[PROGRAM_COMPONENTS_INDEX],&point,sizeof(SE_INT));
//  *(SE_INT *)&scratch->bytes[PROGRAM_RESERVED] = *(SE_INT *)&scratch->bytes[PROGRAM_COMPONENTS_INDEX];
//  *(SE_INT *)&scratch->bytes[PROGRAM_COMPONENTS_INDEX] = point;

  /*----------------------------------------
   * write new components block at the point
   *----------------------------------------*/

  /* write component count */
  memcpy(&scratch->bytes[point],&count,sizeof(SE_INT));
//  *(SE_INT *)&scratch->bytes[point] = count;
  point = point + sizeof(SE_INT);

  /* write fixed component block offsets */
  for (i = 0; i < count; i++)
  {
      alignfix = 4 + (count * sizeof(SE_INT)) + (i * (12 + 4 + SE_XFILE_NAME_ALLOC));
      memcpy(&scratch->bytes[point],&alignfix,sizeof(SE_INT));
//      *(SE_INT *)&scratch->bytes[point] = 4 + (count * sizeof(SE_INT)) + (i * (12 + 4 + SE_XFILE_NAME_ALLOC));
      point = point + sizeof(SE_INT);
  }

  /* write component blocks */
  for (i = 0; i < count; i++)
  {
      char filename[SE_XFILE_NAME_ALLOC];
      SE_INT symbol;
      SE_INT flags;

      if ((okay = ProgramComponentsComponentSymbol(self, i, &refer)) != SUCCESS)
      {
          return okay;
      }

      symbol = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//      symbol = *(SE_INT *)(refer.pvalue);

      if ((okay = ProgramComponentsComponentFlags(self, i, &refer)) != SUCCESS)
      {
          return okay;
      }

      flags = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//      flags = *(SE_INT *)(refer.pvalue);

      if ((okay = ProgramComponentsComponentModule(self, i, &refer)) != SUCCESS)
      {
          return okay;
      }

      if ((flags & PROGRAM_COMPONENT_EMBEDDED) == PROGRAM_COMPONENT_EMBEDDED)
      {
	      SE_BLOCK *block = (SE_BLOCK *)(refer.pvalue);
          FILE *f = NULL;
          char *ext = NULL;

          if ((flags & PROGRAM_COMPONENT_VIRTUAL) == PROGRAM_COMPONENT_VIRTUAL)
          {
              ext = "jar";
          }
          else
          {
              ext = SE_XLIBRARY_EXTENSION;
          }

          sprintf(filename, "%s%s_X%04X.%s", tmp.string, key, i, ext);

          if ((f = fopen(filename, "wb")) == (FILE *)NULL)
          {
            DEBUGF(("ProgramScratch: Cannot open file \"%s\"\n", filename));
            return SE_ERROR_PROGRAM_FILE_CANNOT_OPEN;
          }

          if (fwrite(block->data, 1, block->size, f) != (unsigned) block->size)
          {
            DEBUGF(("ProgramScratch: Cannot write file\n"));
            return SE_ERROR_PROGRAM_CANNOT_WRITE;
          }

          (void) fclose(f);

    	  flags = flags & ~PROGRAM_COMPONENT_EMBEDDED;
      }
      else
      {
 	      SE_STRING *string = (SE_STRING *)(refer.pvalue);

	      strcpy(filename, string->data);
      }

      memcpy(&scratch->bytes[point],&symbol,sizeof(SE_INT));
//      *(SE_INT *)&scratch->bytes[point] = symbol;
      point = point + sizeof(SE_INT);

      memcpy(&scratch->bytes[point],&flags,sizeof(SE_INT));
//      *(SE_INT *)&scratch->bytes[point] = flags;
      point = point + sizeof(SE_INT);

      alignfix = 12;
      memcpy(&scratch->bytes[point],&alignfix,sizeof(SE_INT));
//      *(SE_INT *)&scratch->bytes[point] = 12;
      point = point + sizeof(SE_INT);

      alignfix = SE_XFILE_NAME_ALLOC;
      memcpy(&scratch->bytes[point],&alignfix,sizeof(SE_INT));
//      *(SE_INT *)&scratch->bytes[point] = SE_XFILE_NAME_ALLOC;
      point = point + sizeof(SE_INT);

      memcpy(&scratch->bytes[point], filename, SE_XFILE_NAME_ALLOC);
      point = point + SE_XFILE_NAME_ALLOC;
  }

  /*----------------------------------------
   * write the scratch file
   *----------------------------------------*/

  if ((okay = ProgramToFile(scratch)) != SUCCESS)
  {
      return okay;
  }

  /*----------------------------------------
   * completed with success
   *----------------------------------------*/
  
  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramClearup
 * Purpose:  clearup clone or scratch copy of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramClearup(Program *self, Program *copy)
{
    int alignfix;
    if (strlen(copy->filename) > 0)
    {
        int i, okay, count;
        SE_REFER refer;

        /* delete ripped components */

        if ((okay = ProgramComponentsComponents(self, &refer)) != SUCCESS)
        {
            return okay;
        }

        count = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//        count = *(SE_INT *)refer.pvalue;

        for (i = 0; i < count; i++)
        {
            SE_INT flags;
            SE_STRING *file;

            if ((okay = ProgramComponentsComponentFlags(self, i, &refer)) != SUCCESS)
            {
                return okay;
            }

            flags = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//            flags = *(SE_INT *)(refer.pvalue);

            if ((okay = ProgramComponentsComponentModule(copy, i, &refer)) != SUCCESS)
            {
                return okay;
            }

            file = (SE_STRING *)(refer.pvalue);

	        if ((flags & PROGRAM_COMPONENT_EMBEDDED) == PROGRAM_COMPONENT_EMBEDDED)
	        {

#ifdef WIN32
                if (! DeleteFile(file->data))
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
				if (! remove(file->data))
#endif
                {
                    /**/
                }
	        }
        }

        /* delete scratch program */
#ifdef WIN32
        if (! DeleteFile(copy->filename))
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
				if (! remove(copy->filename))
#endif
        {
            /**/
        }
    }

    return SUCCESS;
}

/***********************************************************************
 * Function: ProgramIdentificationName
 * Purpose:  return value of name from identification section
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramIdentificationName(Program *self, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index;

  if ((okay = ProgramLookupInt(self, PROGRAM_IDENTIFICATION_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupString(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_IDENTIFICATION_NAME_INDEX, (SE_STRING **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupString(self, *index + PROGRAM_IDENTIFICATION_NAME_INDEX, (SE_STRING **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }
 
  value->type = SE_STRING_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramControlBits
 * Purpose:  return value of control bits
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

extern int ProgramControlBits(Program *self, SE_REFERENCE *value)
{
  int okay;

  value->type = SE_INT_T;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONTROLBITS_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConfigurationObjects
 * Purpose:  return number of visible to alloc for program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConfigurationObjects(Program *self, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONFIGURATION_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_OBJECTS_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_OBJECTS_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConfigurationSpawns
 * Purpose:  return number of spawn to alloc for program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConfigurationSpawns(Program *self, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONFIGURATION_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_SPAWNS_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_SPAWNS_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConfigurationAgents
 * Purpose:  return number of agent to alloc for program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConfigurationAgents(Program *self, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONFIGURATION_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_AGENTS_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_AGENTS_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConfigurationSemaphores
 * Purpose:  return number of semaphore to alloc for program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConfigurationSemaphores(Program *self, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONFIGURATION_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_SEMAPHORES_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_SEMAPHORES_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConfigurationVariables
 * Purpose:  return number of variable (anything) to alloc for program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConfigurationVariables(Program *self, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONFIGURATION_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_VARIABLES_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_VARIABLES_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConfigurationStrings
 * Purpose:  return number of (variable) string to alloc for program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConfigurationStrings(Program *self, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONFIGURATION_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_STRINGS_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_STRINGS_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}


/***********************************************************************
 * Function: ProgramConfigurationSimulaters
 * Purpose:  return number of container per (minor) controller
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConfigurationSimulaters(Program *self, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONFIGURATION_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_SIMULATERS_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_SIMULATERS_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}


/***********************************************************************
 * Function: ProgramConfigurationContainers
 * Purpose:  return number of container per (minor) controller
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConfigurationContainers(Program *self, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONFIGURATION_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_CONTAINERS_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_CONTAINERS_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}


/***********************************************************************
 * Function: ProgramConfigurationControllers
 * Purpose:  return number of minor controllers per major controller
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConfigurationControllers(Program *self, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONFIGURATION_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_CONTROLLERS_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_CONTROLLERS_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConfigurationMachines
 * Purpose:  return number of machines from configuration section
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConfigurationMachines(Program *self, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONFIGURATION_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_NMACHINE_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_NMACHINE_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConfigurationMachineHostname
 * Purpose:  return hostname from machine descriptor from configuration
 *           section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConfigurationMachineHostname(Program *self, SE_INT machine, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex, *xxindex;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONFIGURATION_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_NMACHINE_INDEX, &count)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_NMACHINE_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((machine < 0) || (! (machine < SE_XDTIntToAligned(&alignfix,count))))
//  if ((machine < 0) || (! (machine < *count)))
  {
    return SE_ERROR_PROGRAM_NOSUCH_MACHINE;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_MACHINES_INDEX + machine * sizeof(SE_INT), &xindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_MACHINES_INDEX + machine * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_CONFIGURATION_MACHINE_HOSTNAME_INDEX, &xxindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_CONFIGURATION_MACHINE_HOSTNAME_INDEX, &xxindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupString(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + SE_XDTIntToAligned(&alignfix,xxindex), (SE_STRING **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupString(self, *index + *xindex + *xxindex, (SE_STRING **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_STRING_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConfigurationMachineTransport
 * Purpose:  return transport from machine descriptor from configuration
 *           section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConfigurationMachineTransport(Program *self, SE_INT machine, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONFIGURATION_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_NMACHINE_INDEX, &count)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_NMACHINE_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((machine < 0) || (! (machine < SE_XDTIntToAligned(&alignfix,count))))
//  if ((machine < 0) || (! (machine < *count)))
  {
    return SE_ERROR_PROGRAM_NOSUCH_MACHINE;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_MACHINES_INDEX + machine * sizeof(SE_INT), &xindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_MACHINES_INDEX + machine * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_CONFIGURATION_MACHINE_TRANSPORT_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_CONFIGURATION_MACHINE_TRANSPORT_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConfigurationMachinePortname
 * Purpose:  return portname from machine descriptor from configuration
 *           section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConfigurationMachinePortname(Program *self, SE_INT machine, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex, *xxindex;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONFIGURATION_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_NMACHINE_INDEX, &count)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_NMACHINE_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((machine < 0) || (! (machine < SE_XDTIntToAligned(&alignfix,count))))
//  if ((machine < 0) || (! (machine < *count)))
  {
    return SE_ERROR_PROGRAM_NOSUCH_MACHINE;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_MACHINES_INDEX + machine * sizeof(SE_INT), &xindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_MACHINES_INDEX + machine * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_CONFIGURATION_MACHINE_PORTNAME_INDEX, &xxindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_CONFIGURATION_MACHINE_PORTNAME_INDEX, &xxindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupString(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + SE_XDTIntToAligned(&alignfix,xxindex), (SE_STRING **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupString(self, *index + *xindex + *xxindex, (SE_STRING **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_STRING_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConfigurationMachineEncoding
 * Purpose:  return  encoding from machine descriptor
 *           from configuration section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConfigurationMachineEncoding(Program *self, SE_INT machine, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONFIGURATION_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_NMACHINE_INDEX, &count)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_NMACHINE_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((machine < 0) || (! (machine < SE_XDTIntToAligned(&alignfix,count))))
//  if ((machine < 0) || (! (machine < *count)))
  {
    return SE_ERROR_PROGRAM_NOSUCH_MACHINE;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_MACHINES_INDEX + machine * sizeof(SE_INT), &xindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_MACHINES_INDEX + machine * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_CONFIGURATION_MACHINE_ENCODING_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_CONFIGURATION_MACHINE_ENCODING_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConfigurationMachineUsername
 * Purpose:  return  encoding from machine descriptor
 *           from configuration section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConfigurationMachineUsername(Program *self, SE_INT machine, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex, *xxindex;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONFIGURATION_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_NMACHINE_INDEX, &count)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_NMACHINE_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((machine < 0) || (! (machine < SE_XDTIntToAligned(&alignfix,count))))
//  if ((machine < 0) || (! (machine < *count)))
  {
    return SE_ERROR_PROGRAM_NOSUCH_MACHINE;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_MACHINES_INDEX + machine * sizeof(SE_INT), &xindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_MACHINES_INDEX + machine * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_CONFIGURATION_MACHINE_USERNAME_INDEX, &xxindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_CONFIGURATION_MACHINE_USERNAME_INDEX, &xxindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupString(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + SE_XDTIntToAligned(&alignfix,xxindex), (SE_STRING **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupString(self, *index + *xindex + *xxindex, (SE_STRING **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_STRING_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConfigurationMachinePassword
 * Purpose:  return  password from machine descriptor
 *           from configuration section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConfigurationMachinePassword(Program *self, SE_INT machine, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex, *xxindex;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONFIGURATION_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_NMACHINE_INDEX, &count)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_NMACHINE_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((machine < 0) || (! (machine < SE_XDTIntToAligned(&alignfix,count))))
//  if ((machine < 0) || (! (machine < *count)))
  {
    return SE_ERROR_PROGRAM_NOSUCH_MACHINE;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_MACHINES_INDEX + machine * sizeof(SE_INT), &xindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONFIGURATION_MACHINES_INDEX + machine * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_CONFIGURATION_MACHINE_PASSWORD_INDEX, &xxindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_CONFIGURATION_MACHINE_PASSWORD_INDEX, &xxindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupString(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + SE_XDTIntToAligned(&alignfix,xxindex), (SE_STRING **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupString(self, *index + *xindex + *xxindex, (SE_STRING **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_STRING_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConfigurationMachineUserlimit
 * Purpose:  return max users to run on a specific host
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConfigurationMachineUserlimit(Program *self, SE_INT machine, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONFIGURATION_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_NMACHINE_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((machine < 0) || (! (machine < SE_XDTIntToAligned(&alignfix,count))))
  {
    return SE_ERROR_PROGRAM_NOSUCH_MACHINE;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_MACHINES_INDEX + machine * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_CONFIGURATION_MACHINE_USERLIMIT_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConfigurationClusters
 * Purpose:  find number of clusters
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/
int ProgramConfigurationClusters(Program *self, SE_REFERENCE *value)
{
    int okay;
    int alignfix;
    int *index;
    int *csize;

	// Get the Program Configuration Offset
    if ((okay = ProgramLookupInt(self, PROGRAM_CONFIGURATION_INDEX, &index)) != SUCCESS)
	{
      return okay;
	}

    ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_NCLUSTER_INDEX, &csize);
#ifdef DEBUG
	printf("value = %d\n",SE_XDTIntToAligned(&alignfix,csize));
#endif

	// use the Program Configuration offset + Nclusters offset to return the value (cluster count)
    if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_NCLUSTER_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
	{
      return okay;
	}

	csize = value->pvalue;
#ifdef DEBUG
	printf("ProgramConfigurationClusters final offset = %d, val = %d\n",SE_XDTIntToAligned(&alignfix,index)+PROGRAM_CONFIGURATION_NCLUSTER_INDEX,SE_XDTIntToAligned(&alignfix,csize));
#endif

    value->type = SE_INT_T;

	return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConfigurationClustersHosts
 * Purpose:  find number of hosts in a cluster
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/
int ProgramConfigurationClustersHosts(Program *self, SE_INT cluster, SE_REFERENCE *value)
{
    int okay;
    int alignfix;
    int *index, *xindex, *sanity;
	int i;
	int *csize;
	int cindex;

	// Get the Program Configuration Offset
    if ((okay = ProgramLookupInt(self, PROGRAM_CONFIGURATION_INDEX, &index)) != SUCCESS)
	{
      return okay;
	}

	// use the Program Configuration offset + Nclusters offset to return the value (cluster count)
    if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_NCLUSTER_INDEX, &sanity)) != SUCCESS)
	{
      return okay;
	}

	if (cluster >= SE_XDTIntToAligned(&alignfix,sanity))
	{
#ifdef DEBUG
printf("cluster requested outside range");
#endif
      return SE_ERROR_PROGRAM_NOSUCH_CLUSTER;
	}

	// find the index of the cluster encodings
    if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_CLUSTERS_INDEX, &xindex)) != SUCCESS)
	{
      return okay;
	}

	cindex = SE_XDTIntToAligned(&alignfix,xindex);

#ifdef DEBUG
printf("cluster 0 index = %d\n",cindex);
#endif
	// cycle through the clusters
	for (i=0; i < cluster; i++)
	{
      // get the clusters size
      if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + cindex, &csize)) != SUCCESS)
	  {
        return okay;
	  }
	  cindex += (SE_XDTIntToAligned(&alignfix,csize) * sizeof(SE_INT)) + sizeof(SE_INT); // jump past this cluster
#ifdef DEBUG
printf("cluster %d index = %d (%d)\n",i+1,cindex,SE_XDTIntToAligned(&alignfix,index) + cindex);
#endif
	}

	// we are now at the index of the correct cluster
    if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + cindex, (SE_INT **)&value->pvalue)) != SUCCESS)
	{
      return okay;
	}

    value->type = SE_INT_T;

	return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConfigurationClustersHost
 * Purpose:  find a specific host in a cluster
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/
int ProgramConfigurationClustersHost(Program *self, SE_INT cluster, SE_INT host, SE_REFERENCE *value)
{
    int okay;
    int alignfix;
    int *index, *xindex, *sanity;
	int i;
	int *csize;
	int cindex;

	// Get the Program Configuration Offset
    if ((okay = ProgramLookupInt(self, PROGRAM_CONFIGURATION_INDEX, &index)) != SUCCESS)
	{
      return okay;
	}

	// use the Program Configuration offset + Nclusters offset to return the value (cluster count)
    if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_NCLUSTER_INDEX, &sanity)) != SUCCESS)
	{
      return okay;
	}

	if (cluster >= SE_XDTIntToAligned(&alignfix,sanity))
	{
#ifdef DEBUG
printf("cluster (& host) requested outside range");
#endif
      return SE_ERROR_PROGRAM_NOSUCH_CLUSTER;
	}

	// find the index of the cluster encodings
    if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONFIGURATION_CLUSTERS_INDEX, &xindex)) != SUCCESS)
	{
      return okay;
	}

	cindex = SE_XDTIntToAligned(&alignfix,xindex);

	// cycle through the clusters
	for (i=0; i < cluster; i++)
	{
      // get the cluster's size
      if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + cindex, &csize)) != SUCCESS)
	  {
        return okay;
	  }
	  cindex += (SE_XDTIntToAligned(&alignfix,csize) * sizeof(SE_INT)) + sizeof(SE_INT); // jump past this cluster
	}

    // get the cluster's size
    if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + cindex, &csize)) != SUCCESS)
	{
      return okay;
	}

	if (host > SE_XDTIntToAligned(&alignfix,csize)) 
	{
#ifdef DEBUG
printf("cluster host requested outside range");
#endif
      return SE_ERROR_PROGRAM_NOSUCH_CLUSTER_HOST;
	}

	// skip the size int
	cindex += sizeof(SE_INT);

	// we are now at the index of the correct cluster, so we can index it's host directly
    if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + cindex + (host * sizeof(SE_INT)), (SE_INT **)&value->pvalue)) != SUCCESS)
	{
      return okay;
	}

    value->type = SE_INT_T;

	return SUCCESS;
}


/***********************************************************************
 * Function: ProgramFindSymbol
 * Purpose:  find identifier of symbol by name
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramFindSymbol(Program *self, char *name, SE_INT *identifier)
{
    SE_REFER refer;
    int alignfix;
    int i, n, okay;

    if ((okay = ProgramSymbolsSymbols(self, &refer)) != SUCCESS)
    {
        return okay;
    }

    n = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//    n = *(SE_INT *)(refer.pvalue);

    for (i = 0; i < n; i++)
    {
        SE_STRING *str;

        if ((okay = ProgramSymbolsSymbolString(self, i, &refer)) != SUCCESS)
        {
            return okay;
        }
    
        str = (SE_STRING *)(refer.pvalue);

        if (strcmp(name, str->data) == 0)
        {
        	memcpy(identifier,&i,sizeof(SE_INT));
//            *identifier = i;
            return SUCCESS;
        }
    }

    return SE_ERROR_PROGRAM_NOSUCH_SYMBOL;
}

/***********************************************************************
 * Function: ProgramSymbolsSymbols
 * Purpose:  returns number of symbols from symbol section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramSymbolsSymbols(Program *self, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index;

  if ((okay = ProgramLookupInt(self, PROGRAM_SYMBOLS_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_SYMBOLS_NSYMBOL_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_SYMBOLS_NSYMBOL_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramSymbolsSymbolString
 * Purpose:  returns string of symbol from symbol section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramSymbolsSymbolString(Program *self, SE_INT symbol, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex;

  if ((okay = ProgramLookupInt(self, PROGRAM_SYMBOLS_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_SYMBOLS_NSYMBOL_INDEX, &count)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_SYMBOLS_NSYMBOL_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((symbol < 0) || (! (symbol < SE_XDTIntToAligned(&alignfix,count))))
//  if ((symbol < 0) || (! (symbol < *count)))
  {
    return SE_ERROR_PROGRAM_NOSUCH_SYMBOL;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_SYMBOLS_SYMBOLS_INDEX + symbol * sizeof(SE_INT), &xindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_SYMBOLS_SYMBOLS_INDEX + symbol * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupString(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_SYMBOLS_SYMBOL_STRING_INDEX, (SE_STRING **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupString(self, *index + *xindex + PROGRAM_SYMBOLS_SYMBOL_STRING_INDEX, (SE_STRING **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_STRING_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramFindConstant
 * Purpose:  find identifier of constant by name
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramFindConstant(Program *self, char *name, SE_INT *identifier)
{
    SE_REFER refer;
    int alignfix;
    int i, j, n, okay;

    if ((okay = ProgramConstantsConstants(self, &refer)) != SUCCESS)
    {
        return okay;
    }

    n = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//    n = *(SE_INT *)(refer.pvalue);

    for (i = 0; i < n; i++)
    {
        SE_STRING *str;

        if ((okay = ProgramConstantsConstantSymbol(self, i, &refer)) != SUCCESS)
        {
            return okay;
        }

        j = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//        j = *(SE_INT *)(refer.pvalue);

        if (j < 0)
        {
            continue;
        }

        if ((okay = ProgramSymbolsSymbolString(self, j, &refer)) != SUCCESS)
        {
            return okay;
        }
    
        str = (SE_STRING *)(refer.pvalue);

        if (strcmp(name, str->data) == 0)
        {
        	memcpy(identifier,&i,sizeof(SE_INT));
//            *identifier = i;
            return SUCCESS;
        }
    }

    return SE_ERROR_PROGRAM_NOSUCH_CONSTANT;
}

/***********************************************************************
 * Function: ProgramConstantsConstants
 * Purpose:  returns number of constants from constant section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConstantsConstants(Program *self, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONSTANTS_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONSTANTS_NCONSTANT_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONSTANTS_NCONSTANT_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConstantsConstantSymbol
 * Purpose:  returns symbol from constant descriptor from constant
 *           section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConstantsConstantSymbol(Program *self, SE_INT constant, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONSTANTS_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONSTANTS_NCONSTANT_INDEX, &count)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONSTANTS_NCONSTANT_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((constant < 0) || (! (constant < SE_XDTIntToAligned(&alignfix,count))))
//  if ((constant < 0) || (! (constant < *count)))
  {
    return SE_ERROR_PROGRAM_NOSUCH_CONSTANT;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONSTANTS_CONSTANTS_INDEX + constant * sizeof(SE_INT), &xindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONSTANTS_CONSTANTS_INDEX + constant * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_CONSTANTS_CONSTANT_SYMBOL_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_CONSTANTS_CONSTANT_SYMBOL_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConstantsConstantValue
 * Purpose:  returns value from constant descriptor from constant table
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConstantsConstantValue(Program *self, SE_INT constant, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex, *type, *xxindex;

  if ((okay = ProgramLookupInt(self, PROGRAM_CONSTANTS_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONSTANTS_NCONSTANT_INDEX, &count)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONSTANTS_NCONSTANT_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((constant < 0) || (! (constant < SE_XDTIntToAligned(&alignfix,count))))
//  if ((constant < 0) || (! (constant < *count)))
  {
    return SE_ERROR_PROGRAM_NOSUCH_CONSTANT;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_CONSTANTS_CONSTANTS_INDEX + constant * sizeof(SE_INT), &xindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_CONSTANTS_CONSTANTS_INDEX + constant * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_CONSTANTS_CONSTANT_TYPE_INDEX, &type)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_CONSTANTS_CONSTANT_TYPE_INDEX, &type)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_CONSTANTS_CONSTANT_VALUE_INDEX, &xxindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_CONSTANTS_CONSTANT_VALUE_INDEX, &xxindex)) != SUCCESS)
  {
    return okay;
  }

  switch (SE_XDTIntToAligned(&alignfix,type))
//  switch (*type)
  {
  case SE_BYTE_T:
    if ((okay = ProgramLookupByte(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + SE_XDTIntToAligned(&alignfix,xxindex), (SE_BYTE **)&value->pvalue)) != SUCCESS)
//    if ((okay = ProgramLookupByte(self, *index + *xindex + *xxindex, (SE_BYTE **)&value->pvalue)) != SUCCESS)
    {
      return okay;
    }
    break;
  case SE_SHORT_T:
    if ((okay = ProgramLookupShort(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + SE_XDTIntToAligned(&alignfix,xxindex), (SE_SHORT **)&value->pvalue)) != SUCCESS)
    if ((okay = ProgramLookupShort(self, *index + *xindex + *xxindex, (SE_SHORT **)&value->pvalue)) != SUCCESS)
    {
      return okay;
    }
  case SE_INT_T:
    if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + SE_XDTIntToAligned(&alignfix,xxindex), (SE_INT **)&value->pvalue)) != SUCCESS)
//    if ((okay = ProgramLookupInt(self, *index + *xindex + *xxindex, (SE_INT **)&value->pvalue)) != SUCCESS)
    {
      return okay;
    }
  case SE_LONG_T:
    if ((okay = ProgramLookupLong(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + SE_XDTIntToAligned(&alignfix,xxindex), (SE_LONG **)&value->pvalue)) != SUCCESS)
//    if ((okay = ProgramLookupLong(self, *index + *xindex + *xxindex, (SE_LONG **)&value->pvalue)) != SUCCESS)
    {
      return okay;
    }
  case SE_FLOAT_T:
    if ((okay = ProgramLookupFloat(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + SE_XDTIntToAligned(&alignfix,xxindex), (SE_FLOAT **)&value->pvalue)) != SUCCESS)
//    if ((okay = ProgramLookupFloat(self, *index + *xindex + *xxindex, (SE_FLOAT **)&value->pvalue)) != SUCCESS)
    {
      return okay;
    }
    break;
  case SE_DOUBLE_T:
    if ((okay = ProgramLookupDouble(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + SE_XDTIntToAligned(&alignfix,xxindex), (SE_DOUBLE **)&value->pvalue)) != SUCCESS)
//    if ((okay = ProgramLookupDouble(self, *index + *xindex + *xxindex, (SE_DOUBLE **)&value->pvalue)) != SUCCESS)
    {
      return okay;
    }
    break;
  case SE_STRING_T:
    if ((okay = ProgramLookupString(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + SE_XDTIntToAligned(&alignfix,xxindex), (SE_STRING **)&value->pvalue)) != SUCCESS)
//    if ((okay = ProgramLookupString(self, *index + *xindex + *xxindex, (SE_STRING **)&value->pvalue)) != SUCCESS)
    {
      return okay;
    }
    break;
  case SE_BLOCK_T:
    if ((okay = ProgramLookupBlock(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + SE_XDTIntToAligned(&alignfix,xxindex), (SE_BLOCK **)&value->pvalue)) != SUCCESS)
//    if ((okay = ProgramLookupBlock(self, *index + *xindex + *xxindex, (SE_BLOCK **)&value->pvalue)) != SUCCESS)
    {
      return okay;
    }
    break;
  default:
    return SE_ERROR_PROGRAM_ILLEGAL_CONSTANT;
  }

  value->type = SE_XDTIntToAligned(&alignfix,type);
//  value->type = *type;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramFindManifest
 * Purpose:  find identifier of manifest by name
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramFindManifest(Program *self, char *name, SE_INT *identifier)
{
    SE_REFER refer;
    int alignfix;
    int i, j, n, okay;

    if ((okay = ProgramManifestsManifests(self, &refer)) != SUCCESS)
    {
        return okay;
    }

    n = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//    n = *(SE_INT *)(refer.pvalue);

    for (i = 0; i < n; i++)
    {
        SE_STRING *str;

        if ((okay = ProgramManifestsManifestSymbol(self, i, &refer)) != SUCCESS)
        {
            return okay;
        }

        j = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//        j = *(SE_INT *)(refer.pvalue);

        if (j < 0)
        {
            continue;
        }

        if ((okay = ProgramSymbolsSymbolString(self, j, &refer)) != SUCCESS)
        {
            return okay;
        }
    
        str = (SE_STRING *)(refer.pvalue);

        if (strcmp(name, str->data) == 0)
        {
        	memcpy(identifier,&i,sizeof(SE_INT));
//            *identifier = i;
            return SUCCESS;
        }
    }

    return SE_ERROR_PROGRAM_NOSUCH_MANIFEST;
}

/***********************************************************************
 * Function: ProgramManifestsManifests
 * Purpose:  returns number of manifests from manifest section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramManifestsManifests(Program *self, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index;

  if ((okay = ProgramLookupInt(self, PROGRAM_MANIFESTS_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_MANIFESTS_NMANIFEST_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_MANIFESTS_NMANIFEST_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramManifestsManifestSymbol
 * Purpose:  returns value of symbol from manifest descriptor from
 *           manifest section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramManifestsManifestSymbol(Program *self, SE_INT manifest, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex;

  if ((okay = ProgramLookupInt(self, PROGRAM_MANIFESTS_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_MANIFESTS_NMANIFEST_INDEX, &count)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_MANIFESTS_NMANIFEST_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((manifest < 0) || (! (manifest < SE_XDTIntToAligned(&alignfix,count))))
//  if ((manifest < 0) || (! (manifest < *count)))
  {
    return SE_ERROR_PROGRAM_NOSUCH_MANIFEST;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_MANIFESTS_MANIFESTS_INDEX + manifest * sizeof(SE_INT), &xindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_MANIFESTS_MANIFESTS_INDEX + manifest * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_MANIFESTS_MANIFEST_SYMBOL_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_MANIFESTS_MANIFEST_SYMBOL_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramManifestsManifestFlags
 * Purpose:  returns value of flags from manifest descriptor from 
 *           manifest section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramManifestsManifestFlags(Program *self, SE_INT manifest, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex;

  if ((okay = ProgramLookupInt(self, PROGRAM_MANIFESTS_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_MANIFESTS_NMANIFEST_INDEX, &count)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_MANIFESTS_NMANIFEST_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((manifest < 0) || (! (manifest < SE_XDTIntToAligned(&alignfix,count))))
//  if ((manifest < 0) || (! (manifest < *count)))
  {
    return SE_ERROR_PROGRAM_NOSUCH_MANIFEST;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_MANIFESTS_MANIFESTS_INDEX + manifest * sizeof(SE_INT), &xindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_MANIFESTS_MANIFESTS_INDEX + manifest * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_MANIFESTS_MANIFEST_FLAGS_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_MANIFESTS_MANIFEST_FLAGS_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramManifestsManifestType
 * Purpose:  returns value of type from manifest descriptor from 
 *           manifest section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramManifestsManifestType(Program *self, SE_INT manifest, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex;

  if ((okay = ProgramLookupInt(self, PROGRAM_MANIFESTS_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_MANIFESTS_NMANIFEST_INDEX, &count)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_MANIFESTS_NMANIFEST_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((manifest < 0) || (! (manifest < SE_XDTIntToAligned(&alignfix,count))))
//  if ((manifest < 0) || (! (manifest < *count)))
  {
    return SE_ERROR_PROGRAM_NOSUCH_MANIFEST;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_MANIFESTS_MANIFESTS_INDEX + manifest * sizeof(SE_INT), &xindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_MANIFESTS_MANIFESTS_INDEX + manifest * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_MANIFESTS_MANIFEST_TYPE_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_MANIFESTS_MANIFEST_TYPE_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramManifestsManifestInitial
 * Purpose:  returns value of constant from manifest descriptor from
 *           manifest section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramManifestsManifestInitial(Program *self, SE_INT manifest, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex;

  if ((okay = ProgramLookupInt(self, PROGRAM_MANIFESTS_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_MANIFESTS_NMANIFEST_INDEX, &count)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_MANIFESTS_NMANIFEST_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((manifest < 0) || (! (manifest < SE_XDTIntToAligned(&alignfix,count))))
//  if ((manifest < 0) || (! (manifest < *count)))
  {
    return SE_ERROR_PROGRAM_NOSUCH_MANIFEST;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_MANIFESTS_MANIFESTS_INDEX + manifest * sizeof(SE_INT), &xindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_MANIFESTS_MANIFESTS_INDEX + manifest * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_MANIFESTS_MANIFEST_INITIAL_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_MANIFESTS_MANIFEST_INITIAL_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramFindComponent
 * Purpose:  find identifier of component by name
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramFindComponent(Program *self, char *name, SE_INT *identifier)
{
    SE_REFER refer;
    int alignfix;
    int i, j, n, okay;

    if ((okay = ProgramComponentsComponents(self, &refer)) != SUCCESS)
    {
        return okay;
    }

    n = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//    n = *(SE_INT *)(refer.pvalue);

    for (i = 0; i < n; i++)
    {
        SE_STRING *str;

        if ((okay = ProgramComponentsComponentSymbol(self, i, &refer)) != SUCCESS)
        {
            return okay;
        }

        j = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//        j = *(SE_INT *)(refer.pvalue);

        if (j < 0)
        {
            continue;
        }

        if ((okay = ProgramSymbolsSymbolString(self, j, &refer)) != SUCCESS)
        {
            return okay;
        }
    
        str = (SE_STRING *)(refer.pvalue);
//        str = (SE_STRING *)(refer.pvalue);

        if (strcmp(name, str->data) == 0)
        {
        	memcpy(identifier,&i,sizeof(SE_INT));
//            *identifier = i;
            return SUCCESS;
        }
    }

    return SE_ERROR_PROGRAM_NOSUCH_COMPONENT;
}

/***********************************************************************
 * Function:  ProgramComponentsComponents
 * Purpose:  return number of components from component section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramComponentsComponents(Program *self, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index;

  if ((okay = ProgramLookupInt(self, PROGRAM_COMPONENTS_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_COMPONENTS_NCOMPONENT_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_COMPONENTS_NCOMPONENT_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramComponentsComponentSymbol
 * Purpose:  return file of component from component descriptor from
 *           component section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramComponentsComponentSymbol(Program *self, SE_INT component, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex;

  if ((okay = ProgramLookupInt(self, PROGRAM_COMPONENTS_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_COMPONENTS_NCOMPONENT_INDEX, &count)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_COMPONENTS_NCOMPONENT_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((component < 0) || (! (component < SE_XDTIntToAligned(&alignfix,count))))
//  if ((component < 0) || (! (component < *count)))
  {
    return SE_ERROR_PROGRAM_NOSUCH_COMPONENT;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_COMPONENTS_COMPONENTS_INDEX + component * sizeof(SE_INT), &xindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_COMPONENTS_COMPONENTS_INDEX + component * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_COMPONENTS_COMPONENT_SYMBOL_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_COMPONENTS_COMPONENT_SYMBOL_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramComponentsComponentFlags
 * Purpose:  return flags of component from component descriptor from
 *           component section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramComponentsComponentFlags(Program *self, SE_INT component, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex;

  if ((okay = ProgramLookupInt(self, PROGRAM_COMPONENTS_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_COMPONENTS_NCOMPONENT_INDEX, &count)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_COMPONENTS_NCOMPONENT_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((component < 0) || (! (component < SE_XDTIntToAligned(&alignfix,count))))
//  if ((component < 0) || (! (component < *count)))
  {
    return SE_ERROR_PROGRAM_NOSUCH_COMPONENT;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_COMPONENTS_COMPONENTS_INDEX + component * sizeof(SE_INT), &xindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_COMPONENTS_COMPONENTS_INDEX + component * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_COMPONENTS_COMPONENT_FLAGS_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_COMPONENTS_COMPONENT_FLAGS_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramComponentsComponentModule
 * Purpose:  return module of component from component descriptor from
 *           component section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramComponentsComponentModule(Program *self, SE_INT component, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex, *xxindex, *flags;

  if ((okay = ProgramLookupInt(self, PROGRAM_COMPONENTS_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_COMPONENTS_NCOMPONENT_INDEX, &count)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_COMPONENTS_NCOMPONENT_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((component < 0) || (! (component < SE_XDTIntToAligned(&alignfix,count))))
//  if ((component < 0) || (! (component < *count)))
  {
    return SE_ERROR_PROGRAM_NOSUCH_COMPONENT;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_COMPONENTS_COMPONENTS_INDEX + component * sizeof(SE_INT), &xindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_COMPONENTS_COMPONENTS_INDEX + component * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_COMPONENTS_COMPONENT_FLAGS_INDEX, &flags)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_COMPONENTS_COMPONENT_FLAGS_INDEX, &flags)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_COMPONENTS_COMPONENT_MODULE_INDEX, &xxindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_COMPONENTS_COMPONENT_MODULE_INDEX, &xxindex)) != SUCCESS)
  {
    return okay;
  }

  if (! (SE_XDTIntToAligned(&alignfix,xxindex) < 0))
//  if (! (*xxindex < 0))
  {
    if ((SE_XDTIntToAligned(&alignfix,flags) & PROGRAM_COMPONENT_EMBEDDED) == PROGRAM_COMPONENT_EMBEDDED)
//    if ((*flags & PROGRAM_COMPONENT_EMBEDDED) == PROGRAM_COMPONENT_EMBEDDED)
    {
      if ((okay = ProgramLookupBlock(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + SE_XDTIntToAligned(&alignfix,xxindex), (SE_BLOCK **)&value->pvalue)) != SUCCESS)
//      if ((okay = ProgramLookupBlock(self, *index + *xindex + *xxindex, (SE_BLOCK **)&value->pvalue)) != SUCCESS)
      {
	    return okay;
      }

      value->type = SE_BLOCK_T;
    }
    else
    {
	  DEBUGF(("%s:%d - Component %d flags %d module (%d, %d, %d) should be string", __FILE__, __LINE__, component, SE_XDTIntToAligned(&alignfix,flags), SE_XDTIntToAligned(&alignfix,index), SE_XDTIntToAligned(&alignfix,xindex), SE_XDTIntToAligned(&alignfix,xxindex)));
//	  DEBUGF(("%s:%d - Component %d flags %d module (%d, %d, %d) should be string", __FILE__, __LINE__, component, *flags, *index, *xindex, *xxindex));

      if ((okay = ProgramLookupString(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + SE_XDTIntToAligned(&alignfix,xxindex), (SE_STRING **)&value->pvalue)) != SUCCESS)
//      if ((okay = ProgramLookupString(self, *index + *xindex + *xxindex, (SE_STRING **)&value->pvalue)) != SUCCESS)
      {
	    return okay;
      }

      value->type = SE_STRING_T;
    }
  }
  else
  {
    value->pvalue = NULL;
    value->type = SE_UNDEF_T;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramFindProcedure
 * Purpose:  find identifier of procedure by name
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramFindProcedure(Program *self, char *name, SE_INT *identifier)
{
    SE_REFER refer;
    int alignfix;
    int i, j, n, okay;

    if ((okay = ProgramProceduresProcedures(self, &refer)) != SUCCESS)
    {
        return okay;
    }

    n = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//    n = *(SE_INT *)(refer.pvalue);

    for (i = 0; i < n; i++)
    {
        SE_STRING *str;

        if ((okay = ProgramProceduresProcedureSymbol(self, i, &refer)) != SUCCESS)
        {
            return okay;
        }

        j = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//        j = *(SE_INT *)(refer.pvalue);

        if (j < 0)
        {
            continue;
        }

        if ((okay = ProgramSymbolsSymbolString(self, j, &refer)) != SUCCESS)
        {
            return okay;
        }
    
        str = (SE_STRING *)(refer.pvalue);

        if (strcmp(name, str->data) == 0)
        {
        	memcpy(identifier,&i,sizeof(SE_INT));
//            *identifier = i;
            return SUCCESS;
        }
    }

    return SE_ERROR_PROGRAM_NOSUCH_PROCEDURE;
}

/***********************************************************************
 * Function: ProgramProceduresProcedures
 * Purpose:  returns value of number of procedures from procedure section
 *           of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramProceduresProcedures(Program *self, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index;

  if ((okay = ProgramLookupInt(self, PROGRAM_PROCEDURES_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_PROCEDURES_NPROCEDURE_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_PROCEDURES_NPROCEDURE_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramProceduresProcedureSymbol
 * Purpose:  returns value of symbol from procedure4 descriptor from
 *           procedure section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramProceduresProcedureSymbol(Program *self, SE_INT procedure, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex;

  if ((okay = ProgramLookupInt(self, PROGRAM_PROCEDURES_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_PROCEDURES_NPROCEDURE_INDEX, &count)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_PROCEDURES_NPROCEDURE_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((procedure < 0) || (! (procedure < SE_XDTIntToAligned(&alignfix,count))))
//  if ((procedure < 0) || (! (procedure < *count)))
  {
    return SE_ERROR_PROGRAM_NOSUCH_PROCEDURE;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_PROCEDURES_PROCEDURES_INDEX + procedure * sizeof(SE_INT), &xindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_PROCEDURES_PROCEDURES_INDEX + procedure * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_PROCEDURES_PROCEDURE_SYMBOL_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_PROCEDURES_PROCEDURE_SYMBOL_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramProceduresProcedureComponent
 * Purpose:  returns value of component from procedure descriptor from
 *           procedure section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramProceduresProcedureComponent(Program *self, SE_INT procedure, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex;

  if ((okay = ProgramLookupInt(self, PROGRAM_PROCEDURES_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_PROCEDURES_NPROCEDURE_INDEX, &count)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_PROCEDURES_NPROCEDURE_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((procedure < 0) || (! (procedure < SE_XDTIntToAligned(&alignfix,count))))
//  if ((procedure < 0) || (! (procedure < *count)))
  {
    return SE_ERROR_PROGRAM_NOSUCH_PROCEDURE;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_PROCEDURES_PROCEDURES_INDEX + procedure * sizeof(SE_INT), &xindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_PROCEDURES_PROCEDURES_INDEX + procedure * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_PROCEDURES_PROCEDURE_COMPONENT_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_PROCEDURES_PROCEDURE_COMPONENT_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramProceduresProcedureMethod
 * Purpose:  returns method from procedure descriptor from procedure
 *           section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramProceduresProcedureMethod(Program *self, SE_INT procedure, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex;

  if ((okay = ProgramLookupInt(self, PROGRAM_PROCEDURES_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_PROCEDURES_NPROCEDURE_INDEX, &count)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_PROCEDURES_NPROCEDURE_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((procedure < 0) || (! (procedure < SE_XDTIntToAligned(&alignfix,count))))
//  if ((procedure < 0) || (! (procedure < *count)))
  {
    return SE_ERROR_PROGRAM_NOSUCH_PROCEDURE;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_PROCEDURES_PROCEDURES_INDEX + procedure * sizeof(SE_INT), &xindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_PROCEDURES_PROCEDURES_INDEX + procedure * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_PROCEDURES_PROCEDURE_METHOD_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_PROCEDURES_PROCEDURE_METHOD_INDEX, (SE_INT **)&value->pvalue)) != SUCCESS)
  {
    return okay;
  }

  value->type = SE_INT_T;

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramProceduresProcedureSpecial
 * Purpose:  returns special from procedure descriptor from procedure
 *           section of program
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramProceduresProcedureSpecial(Program *self, SE_INT procedure, SE_REFERENCE *value)
{
  int okay;
  int alignfix;
  int *index, *count, *xindex, *xxindex, *component;
  SE_REFER temp;
  int flags;

  if ((okay = ProgramLookupInt(self, PROGRAM_PROCEDURES_INDEX, &index)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_PROCEDURES_NPROCEDURE_INDEX, &count)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_PROCEDURES_NPROCEDURE_INDEX, &count)) != SUCCESS)
  {
    return okay;
  }

  if ((procedure < 0) || (! (procedure < SE_XDTIntToAligned(&alignfix,count))))
//  if ((procedure < 0) || (! (procedure < *count)))
  {
    return SE_ERROR_PROGRAM_NOSUCH_PROCEDURE;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + PROGRAM_PROCEDURES_PROCEDURES_INDEX + procedure * sizeof(SE_INT), &xindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + PROGRAM_PROCEDURES_PROCEDURES_INDEX + procedure * sizeof(SE_INT), &xindex)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_PROCEDURES_PROCEDURE_COMPONENT_INDEX, &component)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_PROCEDURES_PROCEDURE_COMPONENT_INDEX, &component)) != SUCCESS)
  {
    return okay;
  }

  if ((okay = ProgramComponentsComponentFlags(self, SE_XDTIntToAligned(&alignfix,component), &temp)) != SUCCESS)
//  if ((okay = ProgramComponentsComponentFlags(self, *component, &temp)) != SUCCESS)
  {
    return okay;
  }

  flags = SE_XDTIntToAligned(&alignfix,temp.pvalue);
//  flags = *(SE_INT *)(temp.pvalue);

  if ((okay = ProgramLookupInt(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + PROGRAM_PROCEDURES_PROCEDURE_SPECIAL_INDEX, &xxindex)) != SUCCESS)
//  if ((okay = ProgramLookupInt(self, *index + *xindex + PROGRAM_PROCEDURES_PROCEDURE_SPECIAL_INDEX, &xxindex)) != SUCCESS)
  {
    return okay;
  }

  if ((flags & PROGRAM_COMPONENT_TYPE_BITS) == PROGRAM_COMPONENT_NATIVE)
  {
    /* special is block offset or -ve meaning null */
    if (! (SE_XDTIntToAligned(&alignfix,xxindex) < 0))
//    if (! (*xxindex < 0))
    {
      if ((okay = ProgramLookupBlock(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + SE_XDTIntToAligned(&alignfix,xxindex), (SE_BLOCK **)&value->pvalue)) != SUCCESS)
//      if ((okay = ProgramLookupBlock(self, *index + *xindex + *xxindex, (SE_BLOCK **)&value->pvalue)) != SUCCESS)
      {
        return okay;
      }

      value->type = SE_BLOCK_T;
    }
    else
    {
       value->pvalue = NULL;
       value->type = SE_UNDEF_T;
    }
  }
  else
  {
    /* special is string offset or -ve meaning null */
    if (! (SE_XDTIntToAligned(&alignfix,xxindex) < 0))
//    if (! (*xxindex < 0))
    {
      if ((okay = ProgramLookupString(self, SE_XDTIntToAligned(&alignfix,index) + SE_XDTIntToAligned(&alignfix,xindex) + SE_XDTIntToAligned(&alignfix,xxindex), (SE_STRING **)&value->pvalue)) != SUCCESS)
//      if ((okay = ProgramLookupString(self, *index + *xindex + *xxindex, (SE_STRING **)&value->pvalue)) != SUCCESS)
      {
          return okay;
      }

      value->type = SE_STRING_T;
    }
    else
    {
       value->pvalue = NULL;
       value->type = SE_UNDEF_T;
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConvertByte
 * Purpose:  
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConvertByte(Program *self, SE_INT offset)
{
  if ((offset < 0) ||
      (! (((SE_INT)(offset + sizeof(SE_BYTE)) < self->n_byte))))
  {
    return SE_ERROR_PROGRAM_ILLEGAL_OFFSET;
  }
  
  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConvertShort
 * Purpose:  
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConvertShort(Program *self, SE_INT offset)
{
  if ((offset < 0) ||
      (! (((SE_INT)(offset + sizeof(SE_SHORT)) < self->n_byte))))
  {
    return SE_ERROR_PROGRAM_ILLEGAL_OFFSET;
  }

  SE_XDTShortToNative(&self->bytes[offset]);

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConvertInt
 * Purpose:  
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConvertInt(Program *self, SE_INT offset)
{
  if ((offset < 0) ||
      (! (((SE_INT)(offset + sizeof(SE_INT)) < self->n_byte))))
  {
    return SE_ERROR_PROGRAM_ILLEGAL_OFFSET;
  }

  SE_XDTIntToNative(&self->bytes[offset]);

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConvertLong
 * Purpose:  
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConvertLong(Program *self, SE_INT offset)
{
  if ((offset < 0) ||
      (! (((SE_INT)(offset + sizeof(SE_LONG)) < self->n_byte))))
  {
    return SE_ERROR_PROGRAM_ILLEGAL_OFFSET;
  }

  SE_XDTLongToNative(&self->bytes[offset]);

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConvertFloat
 * Purpose:  
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConvertFloat(Program *self, SE_INT offset)
{
  if ((offset < 0) ||
      (! (((SE_INT)(offset + sizeof(SE_FLOAT)) < self->n_byte))))
  {
    return SE_ERROR_PROGRAM_ILLEGAL_OFFSET;
  }

  SE_XDTFloatToNative(&self->bytes[offset]);

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConvertDouble
 * Purpose:  
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConvertDouble(Program *self, SE_INT offset)
{
  if ((offset < 0) ||
      (! (((SE_INT)(offset + sizeof(SE_DOUBLE)) < self->n_byte))))
  {
    return SE_ERROR_PROGRAM_ILLEGAL_OFFSET;
  }

  SE_XDTDoubleToNative(&self->bytes[offset]);

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConvertString
 * Purpose:  
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConvertString(Program *self, SE_INT offset)
{
  int alignfix = 0;

  if ((offset < 0) ||
      (! (((SE_INT)(offset + sizeof(SE_INT)) < self->n_byte))))
  {
    return SE_ERROR_PROGRAM_ILLEGAL_OFFSET;
  }

  SE_XDTStringToNative(&self->bytes[offset]);

//  if (((SE_INT)(offset + sizeof(SE_INT)) < 0) ||
//      (! (((SE_INT)(offset + sizeof(SE_INT) + *(SE_INT *)&self->bytes[offset]) < self->n_byte))))
  if (((SE_INT)(offset + sizeof(SE_INT)) < 0) ||
      (! (((SE_INT)(offset + sizeof(SE_INT) + SE_XDTIntToAligned(&alignfix,&self->bytes[offset])) < self->n_byte))))
  {
    return SE_ERROR_PROGRAM_ILLEGAL_OFFSET;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramConvertBlock
 * Purpose:  
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramConvertBlock(Program *self, SE_INT offset)
{
  int alignfix;
  
  if ((offset < 0) ||
      (! (((SE_INT)(offset + sizeof(SE_INT)) < self->n_byte))))
  {
    return SE_ERROR_PROGRAM_ILLEGAL_OFFSET;
  }

  SE_XDTIntToNative(&self->bytes[offset]);

  if (((SE_INT)(offset + sizeof(SE_INT)) < 0) ||
      (! (((SE_INT)(offset + sizeof(SE_INT) + SE_XDTIntToAligned(&alignfix,&self->bytes[offset])) < self->n_byte))))
//  if (((SE_INT)(offset + sizeof(SE_INT)) < 0) ||
//      (! (((SE_INT)(offset + sizeof(SE_INT) + *(SE_INT *)&self->bytes[offset]) < self->n_byte))))
  {
    return SE_ERROR_PROGRAM_ILLEGAL_OFFSET;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramLookupByte
 * Purpose:  
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramLookupByte(Program *self, SE_INT offset, SE_BYTE **p)
{
  if ((offset < 0) ||
      (! (((SE_INT)(offset + sizeof(SE_BYTE)) < self->n_byte))))
  {
    return SE_ERROR_PROGRAM_ILLEGAL_OFFSET;
  }
  
  *p = (SE_BYTE *)&self->bytes[offset];

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramLookupShort
 * Purpose:  
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramLookupShort(Program *self, SE_INT offset, SE_SHORT **p)
{
  if ((offset < 0) ||
      (! (((SE_INT)(offset + sizeof(SE_SHORT)) < self->n_byte))))
  {
    return SE_ERROR_PROGRAM_ILLEGAL_OFFSET;
  }

  *p = (SE_SHORT *)&self->bytes[offset];

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramLookupInt
 * Purpose:  
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramLookupInt(Program *self, SE_INT offset, SE_INT **p)
{
  if ((offset < 0) ||
      (! (((SE_INT)(offset + sizeof(SE_INT)) < self->n_byte))))
  {
    return SE_ERROR_PROGRAM_ILLEGAL_OFFSET;
  }

  *p = (SE_INT *)&self->bytes[offset];

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramLookupLong
 * Purpose:  
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramLookupLong(Program *self, SE_INT offset, SE_LONG **p)
{
  if ((offset < 0) ||
      (! (((SE_INT)(offset + sizeof(SE_LONG)) < self->n_byte))))
  {
    return SE_ERROR_PROGRAM_ILLEGAL_OFFSET;
  }

  *p = (SE_LONG *)&self->bytes[offset];

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramLookupFloat
 * Purpose:  
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramLookupFloat(Program *self, SE_INT offset, SE_FLOAT **p)
{
  if ((offset < 0) ||
      (! (((SE_INT)(offset + sizeof(SE_FLOAT)) < self->n_byte))))
  {
    return SE_ERROR_PROGRAM_ILLEGAL_OFFSET;
  }

  *p = (SE_FLOAT *)&self->bytes[offset];

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramLookupDouble
 * Purpose:  
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramLookupDouble(Program *self, SE_INT offset, SE_DOUBLE **p)
{
  if ((offset < 0) ||
      (! (((SE_INT)(offset + sizeof(SE_DOUBLE)) < self->n_byte))))
  {
    return SE_ERROR_PROGRAM_ILLEGAL_OFFSET;
  }

  SE_XDTDoubleToNative(&self->bytes[offset]);

  *p = (SE_DOUBLE *)&self->bytes[offset];

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramLookupString
 * Purpose:  
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramLookupString(Program *self, SE_INT offset, SE_STRING **p)
{
  int alignfix;
  if ((offset < 0) ||
      (! (((SE_INT)(offset + sizeof(SE_INT)) < self->n_byte))) ||
      (! (((SE_INT)(offset + sizeof(SE_INT) + SE_XDTIntToAligned(&alignfix,&self->bytes[offset])) < self->n_byte))))
//      (! (((SE_INT)(offset + sizeof(SE_INT)) < self->n_byte))) ||
//      (! (((SE_INT)(offset + sizeof(SE_INT) + *(SE_INT *)&self->bytes[offset]) < self->n_byte))))
  {
    return SE_ERROR_PROGRAM_ILLEGAL_OFFSET;
  }

  *p = (SE_STRING *)&self->bytes[offset];

  return SUCCESS;
}

/***********************************************************************
 * Function: ProgramLookupBlock
 * Purpose:  
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ProgramLookupBlock(Program *self, SE_INT offset, SE_BLOCK **p)
{
  int alignfix;
  if ((offset < 0) ||
      (! (((SE_INT)(offset + sizeof(SE_INT)) < self->n_byte))) ||
      (! (((SE_INT)(offset + sizeof(SE_INT) + SE_XDTIntToAligned(&alignfix,&self->bytes[offset])) < self->n_byte))))
//      (! (((SE_INT)(offset + sizeof(SE_INT) + *(SE_INT *)&self->bytes[offset]) < self->n_byte))))
  {
    return SE_ERROR_PROGRAM_ILLEGAL_OFFSET;
  }

  *p = (SE_BLOCK *)&self->bytes[offset];

  return SUCCESS;
}

/***********************************************************************
 * EOF
 ***********************************************************************/
