/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of controller entity
 * Authors:   Lyndon J. Clarke (LJC), Ian R. Johns (IRJ)
 * Revisions: 1998/08/04 LJC initial implementation,
 *            1998/09/03 IRJ
 *            1998/11/24 LJC
 *
 ***********************************************************************/

#include "engine.h"

/*======================================================================
 * developer program
 *======================================================================*/

int ProgramPrint(Program *self);

/***********************************************************************
 * Function: DeveloperFunction
 * Purpose:  Proxy program entry of developer process
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int DeveloperFunction(Engine *engine, int argc, char *argv[])
{
  int okay;
  char *file;
  Program program;


  if (argc != (1 + 1))
  {
    SE_XLoggerPrintf("Invalid arguments to Developer\n");
    return FAILURE;
  }

  file = argv[1];

  if ((okay = ProgramFromFile(&program, file)) != SUCCESS)
  {
    SE_XLoggerPrintf("ProgramFromFile failed [%d]\n", okay);
    return okay;
  }

  if ((okay = ProgramConvert(&program)) != SUCCESS)
  {
    SE_XLoggerPrintf("ProgramConvert failed [%d]\n", okay);
    return okay;
  }

  if ((okay = ProgramPrint(&program)) != SUCCESS)
  {
    SE_XLoggerPrintf("ProgramToFile failed [%d]\n", okay);
    return okay;
  }

  return SUCCESS;
}


int ProgramPrint(Program *self)
{
  SE_REFERENCE v;
  int i, okay, n;

  /*----------------------------------------
   * identification section
   *----------------------------------------*/

  printf("IDENTIFICATION\n");

  /* NAME */

  if ((okay = ProgramIdentificationTestname(self, &v)) != SUCCESS)
  {
    SE_XLoggerPrintf("ProgramIdentificationTestname failed [%d]\n", okay);
    return okay;
  }

  printf("\tNAME: %s\n", ((SE_STRING *)v.pvalue)->data);

  /*----------------------------------------
   * controlbits section
   *----------------------------------------*/

  printf("CONTROLBITS\n");

  /* NAME */

  if ((okay = ProgramControlBits(self, &v)) != SUCCESS)
  {
    SE_XLoggerPrintf("ProgramControlBits failed [%d]\n", okay);
    return okay;
  }

  printf("\tBITS: %08X\n", *(SE_INT *)v.pvalue);

  /*----------------------------------------
   * configuration section
   *----------------------------------------*/

  printf("CONFIGURATION\n");

  /* OBJECT */

  if ((okay = ProgramConfigurationObjects(self, &v)) != SUCCESS)
  {
    SE_XLoggerPrintf("ProgramConfigurationObjects failed [%d]\n", okay);
    return okay;
  }

  printf("\tOBJECTS: %d\n", (*(SE_INT *)v.pvalue));

  /* SPAWN */

  if ((okay = ProgramConfigurationSpawns(self, &v)) != SUCCESS)
  {
    SE_XLoggerPrintf("ProgramConfigurationSpawns failed [%d]\n", okay);
    return okay;
  }

  printf("\tSPAWNS: %d\n", (*(SE_INT *)v.pvalue));

  /* AGENT */

  if ((okay = ProgramConfigurationAgents(self, &v)) != SUCCESS)
  {
    SE_XLoggerPrintf("ProgramConfigurationAgents failed [%d]\n", okay);
    return okay;
  }

  printf("\tAGENTS: %d\n", (*(SE_INT *)v.pvalue));

  /* SEMAPHORE */

  if ((okay = ProgramConfigurationSemaphores(self, &v)) != SUCCESS)
  {
    SE_XLoggerPrintf("ProgramConfigurationSemaphores failed [%d]\n", okay);
    return okay;
  }

  printf("\tSEMAPHORES: %d\n", (*(SE_INT *)v.pvalue));

  /* VARIABLE */

  if ((okay = ProgramConfigurationVariables(self, &v)) != SUCCESS)
  {
    SE_XLoggerPrintf("ProgramConfigurationVariables failed [%d]\n", okay);
    return okay;
  }

  printf("\tVARIABLES: %d\n", (*(SE_INT *)v.pvalue));

  /* STRING */

  if ((okay = ProgramConfigurationStrings(self, &v)) != SUCCESS)
  {
    SE_XLoggerPrintf("ProgramConfigurationStrings failed [%d]\n", okay);
    return okay;
  }

printf("\tSTRINGS: %d\n", (*(SE_INT *)v.pvalue));

  /* simulaters */

  if ((okay = ProgramConfigurationSimulaters(self, &v)) != SUCCESS)
  {
    SE_XLoggerPrintf("ProgramConfigurationSimulaters failed [%d]\n", okay);
    return okay;
  }

  printf("\tSIMULATERS: %d\n", (*(SE_INT *)v.pvalue));

  /* containers */

  if ((okay = ProgramConfigurationContainers(self, &v)) != SUCCESS)
  {
    SE_XLoggerPrintf("ProgramConfigurationContainers failed [%d]\n", okay);
    return okay;
  }

  printf("\tCONTAINERS: %d\n", (*(SE_INT *)v.pvalue));

  /* controllners */

  if ((okay = ProgramConfigurationControllers(self, &v)) != SUCCESS)
  {
    SE_XLoggerPrintf("ProgramConfigurationControllers failed [%d]\n", okay);
    return okay;
  }

  printf("\tCONTROLLERS: %d\n", (*(SE_INT *)v.pvalue));

  /* machines */

  if ((okay = ProgramConfigurationMachines(self, &v)) != SUCCESS)
  {
    SE_XLoggerPrintf("ProgramConfigurationMachines failed [%d]\n", okay);
    return okay;
  }

  printf("\tMACHINES: %d\n", (*(SE_INT *)v.pvalue));

  n = (*(SE_INT *)v.pvalue);

  for (i = 0; i < n; i++)
  {
    printf("\tMACHINE[%d]\n", i);

    /* hostname */

    if ((okay = ProgramConfigurationMachineHostname(self, i, &v)) != SUCCESS)
    {
      SE_XLoggerPrintf("ProgramConfigurationMachineHostname failed [%d]\n", okay);
      return okay;
    }

    printf("\t\tHOSTNAME(%d): %s\n", ((SE_STRING *)v.pvalue)->size, ((SE_STRING *)v.pvalue)->data);

    /* transport */

    if ((okay = ProgramConfigurationMachineTransport(self, i, &v)) != SUCCESS)
    {
      SE_XLoggerPrintf("ProgramConfigurationMachineTransport failed [%d]\n", okay);
      return okay;
    }


    switch (*(SE_INT *)v.pvalue)
    {
    case PROGRAM_TRANSPORT_SOCK:
      printf("\t\tTRANSPORT: SOCK\n");
      break;
    case PROGRAM_TRANSPORT_PIPE:
      printf("\t\tTRANSPORT: PIPE\n");
      break;
    default:
      printf("\t\tTRANSPORT: UNKNOWN\n");
    }

    /* hostname */

    if ((okay = ProgramConfigurationMachinePortname(self, i, &v)) != SUCCESS)
    {
      SE_XLoggerPrintf("ProgramConfigurationMachinePortname failed [%d]\n", okay);
      return okay;
    }

    printf("\t\tPORTNAME(%d): %s\n", ((SE_STRING *)v.pvalue)->size, ((SE_STRING *)v.pvalue)->data);

    /*  encoding */

    if ((okay = ProgramConfigurationMachineEncoding(self, i, &v)) != SUCCESS)
    {
      SE_XLoggerPrintf("ProgramConfigurationMachineEncoding failed [%d]\n", okay);
      return okay;
    }


    switch ((*(SE_INT *)v.pvalue))
    {
    case PROGRAM_ENCODING_CLEAR:
      printf("\t\tENCODING: CLEAR\n");
      break;
    case PROGRAM_ENCODING_BASE64:
      printf("\t\tENCODING: BASE64\n"); 
      break;
    default:
      printf("\t\tENCODING: UNKNOWN\n");
    }

    /*  username */

    if ((okay = ProgramConfigurationMachineUsername(self, i, &v)) != SUCCESS)
    {
      SE_XLoggerPrintf("ProgramConfigurationMachineUsername failed [%d]\n", okay);
      return okay;
    }

    printf("\t\tUSERNAME(%d): %s\n", ((SE_STRING *)v.pvalue)->size, ((SE_STRING *)v.pvalue)->data);

    /*  password */

    if ((okay = ProgramConfigurationMachinePassword(self, i, &v)) != SUCCESS)
    {
      SE_XLoggerPrintf("ProgramConfigurationMachinePassword failed [%d]\n", okay);
      return okay;
    }

    printf("\t\tPASSWORD(%d): %s\n", ((SE_STRING *)v.pvalue)->size, ((SE_STRING *)v.pvalue)->data);
  }

  /*----------------------------------------
   * symbols section
   *----------------------------------------*/

  printf("SYMBOLS\n");

  /* symbols */

  if ((okay = ProgramSymbolsSymbols(self, &v)) != SUCCESS)
  {
    SE_XLoggerPrintf("ProgramSymbolsSymbols failed [%d]\n", okay);
    return okay;
  }

  printf("\tSYMBOLS: %d\n", (*(SE_INT *)v.pvalue));

  n = SE_XDTIntToAligned((SE_INT*)&alignfix,v.pvalue);
  n = (*(SE_INT *)v.pvalue);

  for (i = 0; i < n; i++)
  {
    printf("\tSYMBOL[%d]\n", i);

    /* string */

    if ((okay = ProgramSymbolsSymbolString(self, i, &v)) != SUCCESS)
    {
      SE_XLoggerPrintf("ProgramSymbolsSymbolString failed [%d]\n", okay);
      return okay;
    }

    printf("\t\tSTRING: %s\n", ((SE_STRING *)v.pvalue)->data);
  }

  /*----------------------------------------
   * constants section
   *----------------------------------------*/

  printf("CONSTANTS\n");

  /* constants */

  if ((okay = ProgramConstantsConstants(self, &v)) != SUCCESS)
  {
    SE_XLoggerPrintf("ProgramConstantsConstants failed [%d]\n", okay);
    return okay;
  }

  printf("\tCONSTANTS: %d\n", (*(SE_INT *)v.pvalue));

  n = (*(SE_INT *)v.pvalue);

  for (i = 0; i < n; i++)
  {
    printf("\tCONSTANT[%d]\n", i);

    /* symbol */

    if ((okay = ProgramConstantsConstantSymbol(self, i, &v)) != SUCCESS)
    {
      SE_XLoggerPrintf("ProgramConstantsConstantSymbol failed [%d]\n", okay);
      return okay;
    }

    printf("\t\tSYMBOL: %d\n", (*(SE_INT *)v.pvalue));

    /* value */

    if ((okay = ProgramConstantsConstantValue(self, i, &v)) != SUCCESS)
    {
      SE_XLoggerPrintf("ProgramConstantsConstantValue failed [%d]\n", okay);
      return okay;
    }

    switch (v.type)
    {
    case SE_BYTE_T:
      printf("\t\tVALUE: BYTE %d\n", (*(SE_BYTE *)v.pvalue));
      break;
    case SE_SHORT_T:
      printf("\t\tVALUE: SHORT %d\n", (*(SE_SHORT *)v.pvalue));
      break;
    case SE_INT_T:
      printf("\t\tVALUE: INT %d\n", (*(SE_INT *)v.pvalue));
      break;
    case SE_LONG_T:
      printf("\t\tVALUE: LONG %"SE_XLONG_FMT"d\n", (*(SE_LONG *)v.pvalue));
      break;
    case SE_FLOAT_T:
      printf("\t\tVALUE: FLOAT %f\n", (*(SE_FLOAT *)v.pvalue));
      break;
    case SE_DOUBLE_T:
      printf("\t\tVALUE: DOUBLE %f\n", (*(SE_DOUBLE *)v.pvalue));
      break;
    case SE_STRING_T:
      printf("\t\tVALUE: STRING(%d) %s\n", (*(SE_STRING *)v.pvalue).size, (*(SE_STRING *)v.pvalue).data);
      break;
    default:
      SE_XLoggerPrintf("Unknown type %08X\n", v.type);
      return FAILURE;
    }
  }

  /*----------------------------------------
   * manifests section
   *----------------------------------------*/

  printf("MANIFESTS\n");

  /* variables */

  if ((okay = ProgramManifestsManifests(self, &v)) != SUCCESS)
  {
    SE_XLoggerPrintf("ProgramManifestsManifests failed [%d]\n", okay);
    return okay;
  }

  printf("\tMANIFESTS: %d\n", (*(SE_INT *)v.pvalue));

  n = (*(SE_INT *)v.pvalue);

  for (i = 0; i < n; i++)
  {
    printf("\tMANIFEST[%d]\n", i);

    /* symbol */

    if ((okay = ProgramManifestsManifestSymbol(self, i, &v)) != SUCCESS)
    {
      SE_XLoggerPrintf("ProgramManifestsManifestSymbol failed [%d]\n", okay);
      return okay;
    }

    printf("\t\tSYMBOL: %d\n", (*(SE_INT *)v.pvalue));

    /* flags */

    if ((okay = ProgramManifestsManifestFlags(self, i, &v)) != SUCCESS)
    {
      SE_XLoggerPrintf("ProgramManifestsManifestFlags failed [%d]\n", okay);
      return okay;
    }

    printf("\t\tFLAGS: %X\n", (*(SE_INT *)v.pvalue));

    /* type */

    if ((okay = ProgramManifestsManifestType(self, i, &v)) != SUCCESS)
    {
      SE_XLoggerPrintf("ProgramManifestsManifestType failed [%d]\n", okay);
      return okay;
    }

    printf("\t\tTYPE: %X\n", (*(SE_INT *)v.pvalue));

    /* initial */

    if ((okay = ProgramManifestsManifestInitial(self, i, &v)) != SUCCESS)
    {
      SE_XLoggerPrintf("ProgramManifestsManifestInitial failed [%d]\n", okay);
      return okay;
    }

    printf("\t\tINITIAL: %d\n", (*(SE_INT *)v.pvalue));
  }

  /*----------------------------------------
   * components section
   *----------------------------------------*/

  printf("COMPONENTS\n");

  /* components */

  if ((okay = ProgramComponentsComponents(self, &v)) != SUCCESS)
  {
    SE_XLoggerPrintf("ProgramComponentsComponents failed [%d]\n", okay);
    return okay;
  }

  printf("\tCOMPONENTS: %d\n", (*(SE_INT *)v.pvalue));

  n = (*(SE_INT *)v.pvalue);

  for (i = 0; i < n; i++)
  {
    printf("\tCOMPONENT[%d]\n", i);

    /* symbol */

    if ((okay = ProgramComponentsComponentSymbol(self, i, &v)) != SUCCESS)
    {
      SE_XLoggerPrintf("ProgramComponentsComponentSymbol failed [%d]\n", okay);
      return okay;
    }

    printf("\t\tSYMBOL: %d\n", *((SE_INT *)v.pvalue));

    /* file */

    if ((okay = ProgramComponentsComponentFile(self, i, &v)) != SUCCESS)
    {
      SE_XLoggerPrintf("ProgramComponentsComponentFile failed [%d]\n", okay);
      return okay;
    }

    printf("\t\tFILE: %s\n", ((SE_STRING *)v.pvalue)->data);

  }

  /*----------------------------------------
   * procedures section
   *----------------------------------------*/

  printf("PROCEDURES\n");

  /* procedures */

  if ((okay = ProgramProceduresProcedures(self, &v)) != SUCCESS)
  {
    SE_XLoggerPrintf("ProgramProceduresProcedures failed [%d]\n", okay);
    return okay;
  }

  printf("\tPROCEDURES: %d\n", (*(SE_INT *)v.pvalue));

  n = (*(SE_INT *)v.pvalue);

  for (i = 0; i < n; i++)
  {
    printf("\tPROCEDURE[%d]\n", i);

    /* symbol */

    if ((okay = ProgramProceduresProcedureSymbol(self, i, &v)) != SUCCESS)
    {
      SE_XLoggerPrintf("ProgramProceduresProcedureSymbol failed [%d]\n", okay);
      return okay;
    }

    printf("\t\tSYMBOL: %d\n", (*(SE_INT *)v.pvalue));

    /* component */

    if ((okay = ProgramProceduresProcedureComponent(self, i, &v)) != SUCCESS)
    {
      SE_XLoggerPrintf("ProgramProceduresProcedureComponent failed [%d]\n", okay);
      return okay;
    }

    printf("\t\tCOMPONENT: %d\n", (*(SE_INT *)v.pvalue));

    /* method */

    if ((okay = ProgramProceduresProcedureMethod(self, i, &v)) != SUCCESS)
    {
      SE_XLoggerPrintf("ProgramProceduresProcedureMethod failed [%d]\n", okay);
      return okay;
    }

    printf("\t\tMETHOD: %d\n", (*(SE_INT *)v.pvalue));

    if ((okay = ProgramProceduresProcedureSpecial(self, i, &v)) != SUCCESS)
    {
      SE_XLoggerPrintf("ProgramProceduresProcedureSpecial failed [%d]\n", okay);
      return okay;
    }

    if (v.pvalue != NULL)
    {
        char *vp = v.pvalue;
        
        int  instruction_count = *(int *)vp;
        int *instruction_table = (int *)vp + 1;
        int  instruction;

        printf("\t\tVP %d INSTRUCTIONS %d\n", (char*)vp - (char*)self->bytes, instruction_count);

        for (instruction = 0; instruction < instruction_count; instruction++)
        {
            char *ip = vp + instruction_table[instruction];
            
            int indicator = *(int *)ip;

            if ((indicator &0X7F00) == 0X1000)
            {
                /* operation */
               int  operand_count = *((int *)ip + 1);
               int *operand_table = (int *)ip + 2;
               int operand;

               printf("\t\t\t[%d]OPERATION OPCODE %08X OPERANDS %d\n", instruction, indicator, operand_count);

               for (operand = 0; operand < operand_count; operand++)
               {
                   char *op = (ip + 4) + operand_table[operand];

                   int operand_indicator = *(int *)op;
                   int operand_qualifier = *((int *)op + 1);
    
                   printf("\t\t\t\t[%d]OPERAND INDICATOR %08X QUALIFIER %08X\n", instruction, operand_indicator, operand_qualifier);
               }

            }
            else
            if ((indicator &0X7F00) == 0X2000)
            {
                /* directive */
                if ((indicator &0XFF) == 0X00)
                {
                    /* register */
                    int register_indicator = *((int *)ip + 1);
                    int register_qualifier = *((int *)ip + 2);

                    printf("\t\t\t$[%d]REGISTER INDICATOR %08X QUALIFIER %08X\n", instruction, register_indicator, register_qualifier);

                }
                else
                if ((indicator &0XFF) == 0X01)
                {
                    /* label*/
                    int identifier = *((int *)ip + 1);

                    printf("\t\t\t[%d]LABEL IDENTIFIER %d\n", instruction, identifier);
                }
                else
                if ((indicator &0XFF) == 0X02)
                {
                    /* end */
                    printf("\t\t\t[%d]END\n", instruction);
                }
                else
                {
                    /* unexpected */
                    printf("\t\t\t$[%d]DIRECTIVE ?! %08X\n", instruction, indicator);
                }
            }
            else
            {
                /* unexpected */
                printf("\t\t\t$[%d]INSTRUCTION ?! %08X\n", instruction, indicator);
            }

        }
    }

  }

  /*----------------------------------------
   * complete with success
   *----------------------------------------*/

  return SUCCESS;
}


/*======================================================================
 * developer component
 *======================================================================*/

SE_INT DeveloperInitialiseProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *data, SE_INT nargument, SE_REFERENCE *arguments)
{
  return 0;
}

SE_INT DeveloperFinaliseProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *data, SE_INT nargument, SE_REFERENCE *arguments)
{
  return 0;
}

/***********************************************************************
 * Develop: Develop
 * Purpose: developised develop call, perhaps temporary
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT DeveloperExecuteProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *data, SE_INT nargument, SE_REFERENCE *arguments)
{
  switch (method)
  {
    /*------------------------------
     * Protocol
     *------------------------------*/

    /*------------------------------
     * Behaviour
     *------------------------------*/
    case DEVELOPER_EMPTY:
      return empty(handle, nargument, arguments);
      break;
    case DEVELOPER_SIMPLE:
      return simple(handle, nargument, arguments);
      break;
    case DEVELOPER_TRIAL:
      return trial(handle, nargument, arguments);
      break;
    case DEVELOPER_CACHE:
      return cache(handle, nargument, arguments);
      break;
    case DEVELOPER_TRACE:
      return trace(handle, nargument, arguments);
      break;
    case DEVELOPER_TRACES:
      return traces(handle, nargument, arguments);
      break;
    case DEVELOPER_HEAVY:
      return heavy(handle, nargument, arguments);
      break;
    case DEVELOPER_HEAVY_WORKER:
      return heavy_worker(handle, nargument, arguments);
      break;
    case DEVELOPER_BOSS:
      return boss(handle, nargument, arguments);
      break;
    case DEVELOPER_BOSS_WORKER:
      return boss_worker(handle, nargument, arguments);
      break;
    case DEVELOPER_SIMPLE_STORM:
      return simple_storm(handle, nargument, arguments);
      break;
    case DEVELOPER_SIMPLE_PULSE:
      return simple_pulse(handle, nargument, arguments);
      break;
    case DEVELOPER_SIMPLE_DRIVER:
      return simple_driver(handle, nargument, arguments);
      break;
    case DEVELOPER_SIMPLE_WORKER:
      return simple_worker(handle, nargument, arguments);
      break;
    case DEVELOPER_GROUP_STORM:
      return group_storm(handle, nargument, arguments);
      break;
    case DEVELOPER_GROUP_PULSE:
      return group_pulse(handle, nargument, arguments);
      break;
    case DEVELOPER_GROUP_DRIVER_GLOBAL:
      return group_driver_global(handle, nargument, arguments);
      break;
    case DEVELOPER_GROUP_DRIVER_LOCAL:
      return group_driver_local(handle, nargument, arguments);
      break;

    /*------------------------------
     * Unknown
     *------------------------------*/
    default:
      SE_XLoggerPrintf("Unknown developer method %d\n", method);
      return (-1);
  }
  
  return (0);
}

/***********************************************************************
 * Function: empty
 * Purpose: the empty agent
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT empty(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters)
{
  return 0;
}

/***********************************************************************
 * Function: simple
 * Purpose: simple agent, spawns the empty agent
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT simple(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters)
{
        int fail;
        float t;  
        SE_LONG t0, t1;
        SE_SPAWN s;
                        
        SE_XLoggerPrintf("Begin simple agent developer\n");
                        
        SE_XLoggerPrintf("simple: spawn empty agent\n");;
                        
        (void) SE_TimerRead(handle, &t0);
        (void) SE_TimerWait(handle, t0 + 1000);
        
        (void) SE_TimerRead(handle, &t0);

        if ((fail = SE_Spawn(handle, 1, SE_SPAWN_DEFAULT, 30, 1, 0, (SE_REFERENCE *)NULL, &s)))
        {
          SE_XLoggerPrintf("simple: SE_Spawn failed [%d]\n", fail);
          return fail;
        }                                     
        
        (void) SE_TimerRead(handle, &t1);
                        
        t = (float)(t1 - t0);
                        
        SE_XLoggerPrintf("simple: spawn time was %f\n", t);
                        
        SE_XLoggerPrintf("simple: await %d\n", s);
        
	(void) SE_TimerRead(handle, &t0);
	(void) SE_TimerWait(handle, t0 + 1000);
        
        (void) SE_TimerRead(handle, &t0);

        if ((fail = SE_Await(handle, s)))
        {
                SE_XLoggerPrintf("simple: SE_Await failed [%d]\n", fail);
                return fail;
        }
        
	(void) SE_TimerRead(handle, &t1);
                        
        t = (float)(t1 - t0);
                        
        SE_XLoggerPrintf("simple: await time was %f\n", t);
                        
        SE_XLoggerPrintf("End simple agent developer\n");

  return 0;
}


/***********************************************************************
 * Function: trial
 * Purpose: spawns 30 empty agents, performs semaphore and variable ops
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT trial(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters)
{
  int fail;
  SE_SEMAPHORE s_ident;
  SE_VARIABLE  v_ident;
  int value;
  int n;
  float t;
  SE_LONG t0, t1;
  SE_SPAWN s;
  SE_REFERENCE v;
  
  n = 30;
        
  SE_XLoggerPrintf("Begin trial agent developer\n");
        
  SE_XLoggerPrintf("trial: spawn %d empty agents\n", n);
  (void) SE_TimerRead(handle, &t0);
  (void) SE_TimerWait(handle, t0 + 1000);
  
  (void) SE_TimerRead(handle, &t0);
  
  if ((fail = SE_Spawn(handle, 1, SE_SPAWN_DEFAULT, n, 1, 0, (SE_REFERENCE *)NULL, &s)))
  {
    SE_XLoggerPrintf("simple: SE_Spawn failed [%d]\n", fail);
    return fail;                              
  }
  
  (void) SE_TimerRead(handle, &t1);
  
  t = (float)(t1 - t0);
  
  SE_XLoggerPrintf("trial: spawn time was %f\n", t);
  
  SE_XLoggerPrintf("trial: await %d\n", s);
  (void) SE_TimerRead(handle, &t0);
  (void) SE_TimerWait(handle, t0 + 1000);
  
  (void) SE_TimerRead(handle, &t0);
  
  if ((fail = SE_Await(handle, s)))
  {
    SE_XLoggerPrintf("trial: SE_Await failed [%d]\n", fail);
    return fail;
  }

  (void) SE_TimerRead(handle, &t1);
  
  t = (float)(t1 - t0);
  
  SE_XLoggerPrintf("trial: await time was %f\n", t);
  
  SE_XLoggerPrintf("trial: create semaphore\n");
  (void) SE_TimerRead(handle, &t0);
  (void) SE_TimerWait(handle, t0 + 1000);
  
  if ((fail = SE_SemaphoreCreate(handle, 2, SE_SEMAPHORE_VISIBLE, &s_ident)))
  {
    SE_XLoggerPrintf("SE_SemaphoreCreate failed [%d]\n", fail);
    return fail;
  }
        
  SE_XLoggerPrintf("trial: signal semaphore\n");
  (void) SE_TimerRead(handle, &t0);
  (void) SE_TimerWait(handle, t0 + 1000);
  
  if ((fail = SE_SemaphoreSignal(handle, s_ident, 1)))
  {
    SE_XLoggerPrintf("SE_SemaphoreSignal failed [%d]\n", fail);
    return fail;
  }
        
  SE_XLoggerPrintf("trial: wait semaphore\n");
  (void) SE_TimerRead(handle, &t0);
  (void) SE_TimerWait(handle, t0 + 1000);
        
  if ((fail = SE_SemaphoreWait(handle, s_ident, 1)))
  {
    SE_XLoggerPrintf("SE_SemaphoreWait failed [%d]\n", fail);
    return fail;
  }
        
  SE_XLoggerPrintf("trial: delete semaphore\n");
  (void) SE_TimerRead(handle, &t0);
  (void) SE_TimerWait(handle, t0 + 1000);
        
  if ((fail = SE_SemaphoreDelete(handle, s_ident)))
  {
    SE_XLoggerPrintf("SE_SemaphoreDelete failed [%d]\n", fail);
    return fail;
  }
        
  SE_XLoggerPrintf("trial: create variable\n");
  (void) SE_TimerRead(handle, &t0);
  (void) SE_TimerWait(handle, t0 + 1000);
        
  if ((fail = SE_VariableCreate(handle, 3, SE_VARIABLE_VISIBLE | SE_VARIABLE_LOCAL, &v_ident)))
  {
    SE_XLoggerPrintf("SE_VariableCreate failed [%d]\n", fail);
    return fail;
  }
        
  SE_XLoggerPrintf("trial: store variable\n");
  (void) SE_TimerRead(handle, &t0);
  (void) SE_TimerWait(handle, t0 + 1000);
        
  value = 999;
  v.type = SE_INT_T;
  v.pvalue = (void *)&value;
        
  if ((fail = SE_VariableStore(handle, v_ident, &v)))
  {
    SE_XLoggerPrintf("SE_VariableStore failed [%d]\n", fail);
    return fail;
  }
        
  SE_XLoggerPrintf("trial: stored value was %d\n", value);
        
  SE_XLoggerPrintf("trial: fetch variable\n");
  (void) SE_TimerRead(handle, &t0);
  (void) SE_TimerWait(handle, t0 + 1000);
        
  value = 666;
  v.type = SE_INT_T;
  v.pvalue = &value;
        
  if ((fail = SE_VariableFetch(handle, v_ident, &v)))
  {
    SE_XLoggerPrintf("SE_VariableFetch failed [%d]\n", fail);
    return fail;
  }
        
  SE_XLoggerPrintf("trial: fetched value was %d\n", value);
        
  SE_XLoggerPrintf("trial: delete variable\n");
  (void) SE_TimerRead(handle, &t0);
  (void) SE_TimerWait(handle, t0 + 1000);
  
  if ((fail = SE_VariableDelete(handle, v_ident)))
  {
    SE_XLoggerPrintf("SE_VariableDelete failed [%d]\n", fail);
    return fail;
  }

  SE_XLoggerPrintf("End trial agent developer\n");

  return 0;
}

/***********************************************************************
 * Function: cache 
 * Purpose: cache agent that tests distibutive caching
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT cache(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters)
{
  int fail;
  int i, iterations = 10;
  unsigned vlocal, vglobal, vweird;
  SE_REFERENCE value;
  SE_VARIABLE local, global, weird;
  SE_LONG t;

  vlocal = vglobal = vweird = 666;
  
  SE_XLoggerPrintf("Begin cache agent developer\n");
  SE_XLoggerPrintf("---------------------------\n");

  if ((fail = SE_VariableCreate(handle, 0XFEEDBEEF, SE_VARIABLE_LOCAL, &local)))
  {
    SE_XLoggerPrintf("cache: SE_VariableCreate failed [%d]\n", fail);
    return fail;
  }
        
  SE_XLoggerPrintf("cache: create local  %08X\n", local);
        
  if ((fail = SE_VariableCreate(handle, 0XDEFACED, SE_VARIABLE_LOCAL | SE_VARIABLE_VISIBLE, &weird)))
  {
    SE_XLoggerPrintf("cache: SE_VariableCreate failed [%d]\n", fail);
    return fail;
  }
        
  SE_XLoggerPrintf("cache: create weird %08X\n", weird);
        
  if ((fail = SE_VariableCreate(handle, 0XBEEFFEED, SE_VARIABLE_VISIBLE, &global)))
  {
    SE_XLoggerPrintf("cache: SE_VariableCreate failed [%d]\n", fail);
    return fail;
  }

  SE_XLoggerPrintf("cache: create global %08X\n", global);
        
  SE_XLoggerPrintf("-----------------------------------\n");
  for (i = 0; i < iterations; i++)
  {
    vlocal = rand();
    vweird = rand();
    vglobal = rand();
                
    value.type = SE_INT_T;
    value.pvalue = &vlocal;

    if ((fail = SE_VariableStore(handle, local, &value)))
    {
      SE_XLoggerPrintf("cache: SE_VariableStore failed [%d]\n", fail);
      return fail;
    }

    SE_XLoggerPrintf("cache: stored local  %08X = %d\n", local, vlocal);
                
    value.type = SE_INT_T;
    value.pvalue = &vweird;

    if ((fail = SE_VariableStore(handle, weird, &value)))
    {
      SE_XLoggerPrintf("cache: SE_VariableStore failed [%d]\n", fail);
      return fail;
    }

    SE_XLoggerPrintf("cache: stored weird %08X = %d\n", weird, vweird);
                
    value.type = SE_INT_T;
    value.pvalue = &vglobal;

    if ((fail = SE_VariableStore(handle, global, &value)))
    {
      SE_XLoggerPrintf("cache: SE_VariableStore failed [%d]\n", fail);
      return fail;
    }

    SE_XLoggerPrintf("cache: stored global %08X = %d\n", global, vglobal);
                
    vlocal = vweird = vglobal = 0;
  
    (void) SE_TimerRead(handle, &t);
    (void) SE_TimerWait(handle, t + 1000);
                
    value.type = SE_INT_T;
    value.pvalue = &vlocal;

    if ((fail = SE_VariableFetch(handle, local, &value)))
    {
      SE_XLoggerPrintf("cache: SE_VariableFetch failed [%d]\n", fail);
      return fail;
    }
    
    SE_XLoggerPrintf("cache: fetched local %08X = %d\n", local, vlocal);
                
    value.type = SE_INT_T;
    value.pvalue = &vweird;

    if ((fail = SE_VariableFetch(handle, weird, &value)))
    {
      SE_XLoggerPrintf("cache: SE_VariableFetch failed [%d]\n", fail);
      return fail;
    }
    
    SE_XLoggerPrintf("cache agent: fetched weird %08X = %d\n", weird, vweird);

    value.type = SE_INT_T;
    value.pvalue = &vglobal;

    if ((fail = SE_VariableFetch(handle, global, &value)))
    {
      SE_XLoggerPrintf("cache: SE_VariableFetch failed [%d]\n", fail);
      return fail;
    }
    
    SE_XLoggerPrintf("cache agent: fetched global %08X = %d\n", global, vglobal);
                
    SE_XLoggerPrintf("--------------------------------------\n");
    (void) SE_TimerRead(handle, &t);
    (void) SE_TimerWait(handle, t + 5000);
  }
        
  if ((fail = SE_VariableDelete(handle, local)))
  {
    SE_XLoggerPrintf("SE_VariableDelete failed [%d]", fail);
    return fail;
  }
        
  SE_XLoggerPrintf("cache: deleted local  %08X\n", local);

  if ((fail = SE_VariableDelete(handle, global)))
  {
    SE_XLoggerPrintf("CACHE_AGENT: ExecuterVariableDelete failed [%d]", fail);
    return fail;
  }

  SE_XLoggerPrintf("cache: deleted global %08X\n", global);
  
  SE_XLoggerPrintf("End cache agent developer\n");
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 5000);
 
  return 0;
}

/***********************************************************************
 * Function: trace
 * Purpose: trace agent that tests traces
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT trace(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters)
{
  SE_BYTE   as_byte;
  SE_SHORT  as_short;
  SE_INT    as_int;
  SE_LONG   as_long;
  SE_FLOAT  as_float;
  SE_DOUBLE as_double;
  SE_INT    thing[17];
  SE_STRING *as_string = (SE_STRING *)NULL;
  SE_REFERENCE  t_params[1 + 7];
  SE_INT    t_nparam;
  SE_LONG t;
  SE_INT s;

  int fail;

  SE_XLoggerPrintf("Begin trace agent developer\n");
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 1000);

  as_byte = 101;
  as_short = 333;
  as_int = 666;
  as_long = 999;
  as_float = (float)1.141;
  as_double = (double)3.142;

  as_string = (SE_STRING *)&thing[0];
  as_string->size = 64;
  strcpy(as_string->data, "HELLO WORLD");

  SE_XLoggerPrintf("SE_BYTE\n");
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 500);

  s = 1;
  t_nparam = 2;
  t_params[0].type = SE_INT_T;
  t_params[0].pvalue = &s;
  t_params[1].type = SE_BYTE_T;
  t_params[1].pvalue = &as_byte;

  if ((fail = SE_Trace(handle, t_nparam, t_params)))
  {
    SE_XLoggerPrintf("SE_Trace failed [%d]\n", fail);
    return fail;
  }

  SE_XLoggerPrintf("SE_SHORT\n");
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 500);

  s = 2;
  t_nparam = 2;
  t_params[0].type = SE_INT_T;
  t_params[0].pvalue = &s;
  t_params[1].type = SE_SHORT_T;
  t_params[1].pvalue = &as_short;

  if ((fail = SE_Trace(handle, t_nparam, t_params)))
  {
    SE_XLoggerPrintf("SE_Develop failed [%d]\n", fail);
    return fail;
  }

  SE_XLoggerPrintf("SE_INT\n");
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 500);

  s = 3;
  t_nparam = 2;
  t_params[0].type = SE_INT_T;
  t_params[0].pvalue = &s;
  t_params[1].type = SE_INT_T;
  t_params[1].pvalue = &as_int;

  if ((fail = SE_Trace(handle, t_nparam, t_params)))
  {
    SE_XLoggerPrintf("SE_Develop failed [%d]\n", fail);
    return fail;
  }

  SE_XLoggerPrintf("SE_LONG\n");
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 500);

  s = 4;
  t_nparam = 2;
  t_params[0].type = SE_INT_T;
  t_params[0].pvalue = &s;
  t_params[1].type = SE_LONG_T;
  t_params[1].pvalue = &as_long;

  if ((fail = SE_Trace(handle, t_nparam, t_params)))
  {
    SE_XLoggerPrintf("SE_Develop failed [%d]\n", fail);
    return fail;
  }

  SE_XLoggerPrintf("SE_FLOAT\n");
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 500);

  s = 5;
  t_nparam = 2;
  t_params[0].type = SE_INT_T;
  t_params[0].pvalue = &s;
  t_params[1].type = SE_FLOAT_T;
  t_params[1].pvalue = &as_float;

  if ((fail = SE_Trace(handle, t_nparam, t_params)))
  {
    SE_XLoggerPrintf("SE_Develop failed [%d]\n", fail);
    return fail;
  }

  SE_XLoggerPrintf("SE_DOUBLE\n");
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 500);

  s = 6;
  t_nparam = 2;
  t_params[0].type = SE_INT_T;
  t_params[0].pvalue = &s;
  t_params[1].type = SE_DOUBLE_T;
  t_params[1].pvalue = &as_double;

  if ((fail = SE_Trace(handle, t_nparam, t_params)))
  {
    SE_XLoggerPrintf("SE_Develop failed [%d]\n", fail);
    return fail;
  }

  SE_XLoggerPrintf("SE_STRING\n");
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 500);

  s = 7;
  t_nparam = 2;
  t_params[0].type = SE_INT_T;
  t_params[0].pvalue = &s;
  t_params[1].type = SE_STRING_T;
  t_params[1].pvalue = as_string;

  if ((fail = SE_Trace(handle, t_nparam, t_params)))
  {
    SE_XLoggerPrintf("SE_Develop failed [%d]\n", fail);
    return fail;
  }

  SE_XLoggerPrintf("EVERYTHING\n");
  (void) SE_TimerRead(handle, &t);

  s = 10;
  t_nparam = 8;
  t_params[0].type = SE_INT_T;
  t_params[0].pvalue = &s;
  t_params[1].type = SE_BYTE_T;
  t_params[1].pvalue = &as_byte;
  t_params[2].type = SE_SHORT_T;
  t_params[2].pvalue = &as_short;
  t_params[3].type = SE_INT_T;
  t_params[3].pvalue = &as_int;
  t_params[4].type = SE_LONG_T;
  t_params[4].pvalue = &as_long;
  t_params[5].type = SE_FLOAT_T;
  t_params[5].pvalue = &as_float;
  t_params[6].type = SE_DOUBLE_T;
  t_params[6].pvalue = &as_double;
  t_params[7].type = SE_STRING_T;
  t_params[7].pvalue = as_string;

  if ((fail = SE_Trace(handle, t_nparam, t_params)))
  {
    SE_XLoggerPrintf("SE_Develop failed [%d]\n", fail);
    return fail;
  }

  SE_XLoggerPrintf("End trace agent developer\n");
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 1000);
 
  return 0;
}

/***********************************************************************
 * Function: traces
 * Purpose: start some traces
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT traces(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters)
{
  int fail;
  SE_SPAWN s;


  if ((fail = SE_Spawn(handle, 12, SE_SPAWN_DEFAULT, 2, 1, 0, NULL, &s)))
  {
    SE_XLoggerPrintf("traces: SE_Spawn failed [%d]\n", fail);
    return fail;
  }

  if ((fail = SE_Await(handle, s)))
  {
    SE_XLoggerPrintf("traces: SE_Await failed [%d]\n", fail);
    return fail;
  }

  return 0;
}

/***********************************************************************
 * Function: boss 
 * Purpose: boss agent, spawns workers for gated busrt - do not use!!!!
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT boss(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters)
{
  int fail, i;
  unsigned count;
  SE_VARIABLE tg_T, tg_U, tg_R, tg_S;
  SE_SEMAPHORE tg_semaphore;
  SE_SPAWN s;
  int val_R, val_S, val_T, val_U; /* values */
  SE_LONG t;
  SE_REFERENCE v, p[2];
        
  SE_XLoggerPrintf("Begin boss agent developer\n");
        
  count = 10; /* semaphore count */
  val_R = 1;
  val_S = 1;
  val_T = 1000; /* sleep time in milliseconds */
  val_U = 20; /* minions per boss */
        
  /*-------------------------------------
   * local {....}
   *-------------------------------------*/

  SE_XLoggerPrintf("boss: begin local block\n");
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 1000);

  if ((fail = SE_VariableCreate(handle, 2, SE_VARIABLE_VISIBLE, &tg_R)))
  {
    SE_XLoggerPrintf("SE_VariableCreate failed in SE_ExecuteAgent [%d]\n", fail);
    return fail;
  }

  v.type = SE_INT_T;
  v.pvalue = &val_R;
        
  if ((fail = SE_VariableStore(handle, tg_R, &v)))
  {
    SE_XLoggerPrintf("SE_VariableStore failed in SE_ExecuteAgent [%d]\n", fail);
    return fail;
  }
        
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 1000);

  if ((fail = SE_VariableCreate(handle, 3, SE_VARIABLE_DEFAULT, &tg_S)))
  {
    SE_XLoggerPrintf("ExecuterVariableCreate failed in ExecuterExecuteAgent [%d]\n", fail);
    return fail;
  }
        
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 1000);

  if ((fail = SE_VariableCreate(handle, 4, SE_VARIABLE_VISIBLE, &tg_T)))
  {
    SE_XLoggerPrintf("SE_VariableCreate failed in ExecuterExecuteAgent [%d]\n", fail);
    return fail;
  }
        
  v.type = SE_INT_T;
  v.pvalue = &val_T;
        
  if ((fail = SE_VariableStore(handle, tg_T, &v)))
  {
    SE_XLoggerPrintf("SE_VariableStore failed in SE_ExecuteAgent [%d]\n", fail);
    return fail;
  }
        
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 1000);

  if ((fail = SE_VariableCreate(handle, 5, SE_VARIABLE_VISIBLE, &tg_U)))
  {
    SE_XLoggerPrintf("SE_VariableCreate failed in ExecuterExecuteAgent [%d]\n", fail);
    return fail;
  }
        
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 1000);
  
  if ((fail = SE_SemaphoreCreate(handle, 6, SE_SEMAPHORE_DEFAULT, &tg_semaphore)))
  {
    SE_XLoggerPrintf("SE_SemaphoreCreate failed in ExecuterExecuteAgent [%d]\n", fail);
    return fail;
  }
        
  SE_XLoggerPrintf("boss: end local block\n");
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 1000);

  /*-------------------------------------
   * connect {....}
   * bash {....}
   *-------------------------------------*/
  SE_XLoggerPrintf("boss: begin create minions\n");
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 1000);

  /* spawn minions */         
  p[0].type = SE_SEMAPHORE_T;
  p[0].pvalue = &tg_semaphore;
  p[1].type = SE_VARIABLE_T;
  p[1].pvalue = &tg_S;

  if ((fail = SE_Spawn(handle, 7, SE_SPAWN_DEFAULT, count, 2, 2, p, &s)))
  {
    SE_XLoggerPrintf("boss: SE_Spawn failed [%d]\n", fail);
    return fail;
  }

  SE_XLoggerPrintf("boss: end create minions\n");
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 1000);
        
  SE_XLoggerPrintf("boss: bashing ...\n");
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 1000);

  i = 0;
        
  for (;;)
  {
    v.type = SE_INT_T;
    v.pvalue = &val_R;

    if ((fail = SE_VariableFetch(handle, tg_R, &v)))
    {
      SE_XLoggerPrintf("boss: SE_VariableFetch failed [%d]\n", fail);
      return fail;
    }

    if (++i == 10)
    {
      val_R = 0;
    }

    if (val_R == 0)
    {
      break;
    }

    v.type = SE_INT_T;
    v.pvalue = &val_T;

    if ((fail = SE_VariableFetch(handle, tg_T, &v)))
    {
      SE_XLoggerPrintf("boss: SE_VariableFetch failed [%d]\n", fail);
      return fail;
    }
                
    /* zzzzzzz ..... */
    (void) SE_TimerRead(handle, &t);
    (void) SE_TimerWait(handle, t + val_T);
                        
    SE_XLoggerPrintf("boss: signal minions ...\n");
                                                
    /* signal minions */
    if ((fail = SE_SemaphoreSignal(handle, tg_semaphore, count)))
    {
      SE_XLoggerPrintf("boss: SE_SemaphoreSignal failed [%d]\n", fail);
      return fail;
    }                      
  }
  
  SE_XLoggerPrintf("boss: end bashing ...\n");
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 1000);

  val_S = 0;

  SE_XLoggerPrintf("boss: signal termination ...\n");

  v.type = SE_INT_T;
  v.pvalue = &val_S;
        
  if ((fail = SE_VariableStore(handle, tg_S, &v)))
  {
    SE_XLoggerPrintf("boss: SE_VariableStore failed [%d]\n");
    return fail;
  }
        
  if ((fail = SE_SemaphoreSignal(handle, tg_semaphore, count)))
  {
    SE_XLoggerPrintf("boss: SE_SemaphoreSignal failed [%d]\n", fail);
    return fail;
  }
                                
  /*-------------------------------------
   * disconnect {....}
   * end of agent block
   *-------------------------------------*/
        
  SE_XLoggerPrintf("boss: await minions ...\n");

  if ((fail = SE_Await(handle, s)))
  {
    SE_XLoggerPrintf("boss: SE_Await failed [%d]\n", fail);
    return fail;
  }
        
  SE_XLoggerPrintf("boss: delete objects ...\n");

  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 1000);

  if ((fail = SE_SemaphoreDelete(handle, tg_semaphore)))
  {
    SE_XLoggerPrintf("boss: SE_VariableDelete failed [%d]\n", fail);
    return fail;
  }
        
  if ((fail = SE_VariableDelete(handle, tg_R)))
  {
    SE_XLoggerPrintf("boss: SE_VariableDelete failed [%d]\n", fail);
    return fail;
  }
        
  if ((fail = SE_VariableDelete(handle, tg_S)))
  {
    SE_XLoggerPrintf("boss: SE_VariableDelete failed [%d]\n", fail);
    return fail;
  }
        
  if ((fail = SE_VariableDelete(handle, tg_T)))
  {
    SE_XLoggerPrintf("boss: SE_VariableDelete failed [%d]\n", fail);
    return fail;
  }
        
  if ((fail = SE_VariableDelete(handle, tg_U)))
  {
    SE_XLoggerPrintf("SE_VariableDelete failed [%d]\n", fail);
    return fail;
  }

  SE_XLoggerPrintf("End boss agent developer\n");
               
  return 0;
}

/***********************************************************************
 * Function: boss_worker
 * Purpose: worker agent for boss agent above
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT boss_worker(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters)
{
  int fail;
  SE_SEMAPHORE tg_semaphore;
  SE_VARIABLE tg_S;
  int val_S;
  SE_LONG t;
  SE_REFERENCE v;
        
  SE_XLoggerPrintf("Begin minion agent developer\n");
  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 1000);
        
  tg_semaphore = *(SE_SEMAPHORE *)(parameters[0].pvalue);
  tg_S         = *(SE_VARIABLE *)(parameters[1].pvalue);

  if ((fail = SE_SemaphoreAttach(handle, tg_semaphore)))
  {
    SE_XLoggerPrintf("minion: SE_SemaphoreAttach failed [%d]\n", fail);
    return fail;
  }
        
  if ((fail = SE_VariableAttach(handle, tg_S)))
  {
    SE_XLoggerPrintf("minion: SE_VariableAttach failed [%d]\n", fail);
    return fail;
  }
        
  /*-------------------------------------
   * local {...}
   * connect {....}
   * bash {....}
   *-------------------------------------*/
        
  for (;;)
  {
    if ((fail = SE_SemaphoreWait(handle, tg_semaphore, 1)))
    {
      SE_XLoggerPrintf("minion: SE_SemaphoreWait failed [%d]\n", fail);
      return fail;
    }
                                
    v.type = SE_INT_T;
    v.pvalue = &val_S;
                                
    if ((fail = SE_VariableFetch(handle, tg_S, &v)))
    {
      SE_XLoggerPrintf("minion: SE_VariableFetch failed [%d]\n", fail);
      return fail;
    }

    if (val_S == 0)
    {
      break;
    }

    /* do some api calls */
    SE_XLoggerPrintf("minion: do some api calls ...\n");

  }

  /*-------------------------------------
   * diconnnect {...}
   * end of agent block
   *-------------------------------------*/

  SE_XLoggerPrintf("minion: received termintion ...\n");

  (void) SE_TimerRead(handle, &t);
  (void) SE_TimerWait(handle, t + 1000);

  if ((fail = SE_VariableDetach(handle, tg_S)))
  {
    SE_XLoggerPrintf("minion: SE_VariableDetach failed [%d]\n", fail);
    return fail;
  }
        
  if ((fail = SE_SemaphoreDetach(handle, tg_semaphore)))
  {
    SE_XLoggerPrintf("minion: SE_SemaphoreDetach failed [%d]\n", fail);
    return fail;
  }
        
  SE_XLoggerPrintf("End minion agent developer\n");

  return 0;
}

/***********************************************************************
 * Function: heavy
 * Purpose: heavy agent, spawns max_agent heavy_worker agents (storm scenario)
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT heavy(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters)
{
  int fail;
  SE_SEMAPHORE sa_ident, sb_ident;
  int i, num_agents;
  float t;
  SE_LONG t0, t1;
  SE_REFERENCE p[3];
  SE_SPAWN s;
        
  int max_agent = 32;
  int num_loops = 1000;
        
  SE_XLoggerPrintf("Begin heavy agent developer\n");
        
  SE_XLoggerPrintf("heavy: create semaphore A\n");
  
  if ((fail = SE_SemaphoreCreate(handle, 1, SE_SEMAPHORE_LOCAL, &sa_ident)))
  {
    SE_XLoggerPrintf("SE_SemaphoreCreate failed [%d]\n", fail);
    return fail;
  }
        
  SE_XLoggerPrintf("heavy: create semaphore B\n");

  if ((fail = SE_SemaphoreCreate(handle, 2, SE_SEMAPHORE_LOCAL, &sb_ident)))
  {
    SE_XLoggerPrintf("SE_SemaphoreCreate failed [%d]\n", fail);
    return fail;
  }
        
  for (num_agents = 1; num_agents <= max_agent; num_agents *= 2)
  {
    SE_XLoggerPrintf("heavy: spawn lights %d\n", num_agents);
    (void) SE_TimerRead(handle, &t0);
    (void) SE_TimerWait(handle, t0 + 1000);

    (void) SE_TimerRead(handle, &t0);

    p[0].type = SE_SEMAPHORE_T;
    p[0].pvalue = &sa_ident;
    p[1].type = SE_SEMAPHORE_T;
    p[1].pvalue = &sb_ident;
    p[2].type = SE_INT_T;
    p[2].pvalue = &num_loops;

    if ((fail = SE_Spawn(handle, 3, SE_SPAWN_LOCAL, num_agents, DEVELOPER_HEAVY_WORKER, 3, p, &s)))
    {
      SE_XLoggerPrintf("SE_Spawn failed [%d]\n", fail);
      return fail;
    }
                                
    (void) SE_TimerRead(handle, &t1);

    t = (float)(t1 - t0) / (float)num_agents;
                                
    SE_XLoggerPrintf("heavy: spawn time %d\n", t);
    (void) SE_TimerRead(handle, &t0);
    (void) SE_TimerWait(handle, t0 + 1000);
                                
    SE_XLoggerPrintf("heavy: loop tries %d\n", num_loops);
    (void) SE_TimerRead(handle, &t0);
    (void) SE_TimerWait(handle, t0 + 1000);
                                
    if ((fail = SE_SemaphoreWait(handle, sb_ident, num_agents)))
    {
      SE_XLoggerPrintf("SE_SemaphoreWait failed [%d]\n", fail);
      return fail;
    }
                                
    (void) SE_TimerRead(handle, &t0);

    for (i = 0; i < num_loops; i++)
    {
      if ((fail = SE_SemaphoreSignal(handle, sa_ident, num_agents)))
      {
        SE_XLoggerPrintf("SE_SemaphoreSignal failed [%d]\n", fail);
        return fail;
      }
                                        
      /* zzzz ... */

      if ((fail = SE_SemaphoreWait(handle, sb_ident, num_agents)))
      {
        SE_XLoggerPrintf("SE_SemaphoreWait failed [%d]\n", fail);
        return fail;
      }
    }

    (void) SE_TimerRead(handle, &t1);

    t = (float)(t1 - t0) / (float)num_loops;
                                
    SE_XLoggerPrintf("heavy: loop time %f\n", t);
    (void) SE_TimerRead(handle, &t0);
    (void) SE_TimerWait(handle, t0 + 1000);
                                
    SE_XLoggerPrintf("heavy: await\n");
    (void) SE_TimerRead(handle, &t0);
    (void) SE_TimerWait(handle, t0 + 1000);
                                
    (void) SE_TimerRead(handle, &t0);

    if ((fail = SE_Await(handle, s)))
    {
      SE_XLoggerPrintf("heavy: SE_Await failed [%d]\n", fail);
      return fail;
    }

    (void) SE_TimerRead(handle, &t1);

    
    t = (float)(t1 - t0);
    
    SE_XLoggerPrintf("heavy: await time %f\n", t);
  }
        
  SE_XLoggerPrintf("heavy: delete local semaphore A\n");
  if ((fail = SE_SemaphoreDelete(handle, sa_ident)))
  {
    SE_XLoggerPrintf("SE_SemaphoreDelete failed [%d]\n", fail);
    return fail;
  }
        
  SE_XLoggerPrintf("heavy: delete local semaphore B\n");
  if ((fail = SE_SemaphoreDelete(handle, sb_ident)))
  {
    SE_XLoggerPrintf("SE_SemaphoreDelete failed [%d]\n", fail);
    return fail;
  }
        
  SE_XLoggerPrintf("End heavy agent developer\n");
  
  return 0;
}

/***********************************************************************
 * Function: heavy_worker
 * Purpose: worker agent for heavy agent
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT heavy_worker(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters)
{ 
  int fail;
  SE_SEMAPHORE sa_ident, sb_ident;
  int i, num_loops;
        
  SE_XLoggerPrintf("Begin light agent developer\n");
        
  sa_ident  = *(SE_SEMAPHORE *)(parameters[0].pvalue);
  sb_ident  = *(SE_SEMAPHORE *)(parameters[1].pvalue);
  num_loops = *(SE_INT *)(parameters[2].pvalue);
        
  if ((fail = SE_SemaphoreAttach(handle, sa_ident)))
  {
    SE_XLoggerPrintf("light: SE_SemaphoreAttach failed [%d]\n", fail);
    return fail;
  }
        
  if ((fail = SE_SemaphoreAttach(handle, sb_ident)))
  {
    SE_XLoggerPrintf("light: SE_SemaphoreAttach failed [%d]\n", fail);
    return fail;
  }

  if ((fail = SE_SemaphoreSignal(handle, sb_ident, 1)))
  {
    SE_XLoggerPrintf("light: SE_SemaphoreSignal failed [%d]\n", fail);
    return fail;
  }
        
  for (i = 0; i < num_loops; i++)
  {
    if ((fail = SE_SemaphoreWait(handle, sa_ident, 1)))
    {
      SE_XLoggerPrintf("light: SE_SemaphoreWait failed [%d]\n", fail);
      return fail;
    }
                
    /* call ... */
                
    if ((fail = SE_SemaphoreSignal(handle, sb_ident, 1)))
    {
      SE_XLoggerPrintf("light: SE_SemaphoreSignal failed [%d]\n", fail);
      return fail;
    }
  }
        
  if ((fail = SE_SemaphoreDetach(handle, sa_ident)))
  {
    SE_XLoggerPrintf("light: SE_SemaphoreDetach failed [%d]\n", fail);
    return fail;
  }
        
  if ((fail = SE_SemaphoreDetach(handle, sb_ident)))
  {
    SE_XLoggerPrintf("light: SE_SemaphoreDetach failed [%d]\n", fail);
    return fail;
  }

  SE_XLoggerPrintf("End light agent developer\n");

  return 0;
}

#define PRECISION   (100)
#define SIMPLE_SIZE (256)
#define SIMPLE_REPS (PRECISION)

/***********************************************************************
 * Function: storm
 * Purpose: storm agent for storm scenario. size = STORM_SIZE.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT simple_storm(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters)
{
  int fail;
  int maximum  = 16 * 1024;
  int interval = 0;
  SE_REFERENCE p[2];
  SE_SPAWN s;

  p[0].type = SE_INT_T;
  p[0].pvalue = &interval;
  p[1].type = SE_INT_T;
  p[1].pvalue = &maximum;

  if ((fail = SE_Spawn(handle, 7, SE_SPAWN_DEFAULT, 1, 1, 2, p, &s)))
  {
    SE_XLoggerPrintf("simple_storm: SE_Spawn failed [%d]\n", fail);
    return fail;
  }

  if ((fail = SE_Await(handle, s)))
  {
    SE_XLoggerPrintf("simple_storm: SE_Await failed [%d]\n", fail);
    return fail;
  }

  return 0;
}

/***********************************************************************
 * Function: pulse
 * Purpose: pulse agent, pulse/gated burst scenario. size = PULSE_SIZE,
 *                                      rate = PULSE_SIZE / PULSE_INTERVAL.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT simple_pulse(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters)
{
  int fail;
  SE_INT maximum  = 1;
  SE_INT interval = 0;
  SE_REFERENCE p[2];
  SE_SPAWN s;

  p[0].type = SE_INT_T;
  p[0].pvalue = &interval;
  p[1].type = SE_INT_T;
  p[1].pvalue = &maximum;

  if ((fail = SE_Spawn(handle, 0, SE_SPAWN_DEFAULT, 1, DEVELOPER_SIMPLE_DRIVER, 2, p, &s)))
  {
    SE_XLoggerPrintf("simple_pulse: SE_Spawn failed [%d]\n", fail);
    return fail;
  }

  if ((fail = SE_Await(handle, s)))
  {
    SE_XLoggerPrintf("simple_pulse: SE_Await failed [%d]\n", fail);
    return fail;
  }

  return 0;
}

/***********************************************************************
 * Function: storm
 * Purpose: storm agent for storm scenario. size = STORM_SIZE.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT group_storm(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters)
{
  int fail;
  int maximum  = 1024;
  int interval = 0;
  SE_REFERENCE p[2];
  SE_SPAWN s;

  p[0].type = SE_INT_T;
  p[0].pvalue = &interval;
  p[1].type = SE_INT_T;
  p[1].pvalue = &maximum;

  if ((fail = SE_Spawn(handle, 11, SE_SPAWN_DEFAULT, 1, 1, 2, p, &s)))
  {
    SE_XLoggerPrintf("group_storm: SE_Spawn failed [%d]\n", fail);
    return fail;
  }

  if ((fail = SE_Await(handle, s)))
  {
    SE_XLoggerPrintf("group_storm: SE_Await failed [%d]\n", fail);
    return fail;
  }

  return 0;
}

/***********************************************************************
 * Function: pulse
 * Purpose: pulse agent, pulse/gated burst scenario. size = PULSE_SIZE,
 *                                      rate = PULSE_SIZE / PULSE_INTERVAL.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT group_pulse(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters)
{
  int fail;
  int maximum  = 1;
  int interval = 0;
  SE_REFERENCE p[2];
  SE_SPAWN s;

  p[0].type = SE_INT_T;
  p[0].pvalue = &interval;
  p[1].type = SE_INT_T;
  p[1].pvalue = &maximum;

  if ((fail = SE_Spawn(handle, 11, SE_SPAWN_DEFAULT, 1, 1, 2, p, &s)))
  {
    SE_XLoggerPrintf("group_pulse: SE_Spawn failed [%d]\n", fail);
    return fail;
  }

  if ((fail = SE_Await(handle, s)))
  {
    SE_XLoggerPrintf("group_pulse: SE_Await failed [%d]\n", fail);
    return fail;
  }

  return 0;
}

/***********************************************************************
 * Function: group_driver_global
 * Purpose: 
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT group_driver_global(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters)
{

  int fail;
  SE_SEMAPHORE g_semaphore_s, g_semaphore_w;
  SE_REFERENCE p[4];
  SE_SPAWN s;
  unsigned interval, maximum, troopers, agents, i;
  SE_LONG t0, t1;
  float t;
  int max_local = 4;
  int max_agent = SIMPLE_SIZE;
  int loops     = SIMPLE_REPS;

  FILE *output  = fopen("group.stat", "w");

  SE_XLoggerPrintf("Begin group driver global agent developer\n");
  
  interval = *(SE_INT *)(parameters[0].pvalue);
  maximum  = *(SE_INT *)(parameters[1].pvalue);

  /*--------------------
   * create globals
   *--------------------*/

  if ((fail = SE_SemaphoreCreate(handle, 7, SE_SEMAPHORE_DEFAULT, &g_semaphore_s)))
  {
    SE_XLoggerPrintf("group driver global: SE_SemaphoreCreate failed [%d]\n", fail);
    return fail;
  }

  if ((fail = SE_SemaphoreCreate(handle, 8, SE_SEMAPHORE_DEFAULT, &g_semaphore_w)))
  {
    SE_XLoggerPrintf("group driver global: SE_SemaphoreCreate failed [%d]\n", fail);
    return fail;
  }

  /*--------------------
   * launch locals
   *--------------------*/

  p[0].type = SE_SEMAPHORE_T;
  p[0].pvalue = &g_semaphore_s;
  p[1].type = SE_SEMAPHORE_T;
  p[1].pvalue = &g_semaphore_w;
  p[2].type = SE_INT_T;
  p[2].pvalue = &interval;
  p[3].type = SE_INT_T;
  p[3].pvalue = &maximum;

  if ((fail = SE_Spawn(handle, 9, SE_SPAWN_DEFAULT, max_local, 2, 4, p, &s)))
  {
    SE_XLoggerPrintf("group driver global: SE_CreateSpawn failed [%d]\n", fail);
    return fail;
  }

  /*--------------------
   * test loops
   *--------------------*/

  for (agents = 1; agents <= (unsigned) max_agent; agents *= 2)
  {
    SE_XLoggerPrintf("global driver signalling local drivers\n");

    if ((fail = SE_SemaphoreSignal(handle, g_semaphore_s, max_local)))
    {  
      SE_XLoggerPrintf("simple driver: SE_SempahoreSignal failed [%d]\n", fail);
      return fail;
    }

    SE_XLoggerPrintf("global driver signaled local drivers\n");
    
    SE_XLoggerPrintf("global driver waiting for local drivers\n");

    if ((fail = SE_SemaphoreWait(handle, g_semaphore_w, max_local)))
    {
      SE_XLoggerPrintf("simple driver: SE_SempahoreWait failed [%d]\n", fail);
      return fail;
    }

    SE_XLoggerPrintf("global driver waited for local drivers\n");

    if ((troopers = maximum) > agents)
    {
      troopers = agents;
    }

    fprintf(output, "group driver global: interval %d ms agents %d storm %d\n", interval, agents, troopers);
   
    (void) SE_TimerRead(handle, &t0);
    (void) SE_TimerWait(handle, t0 + 1000);

    (void) SE_TimerRead(handle, &t0);
    for (i = 0; i < (unsigned) loops; i++)
    {
      if (interval > 0)
      {
        SE_LONG temp;
        (void) SE_TimerRead(handle, &temp);
        (void) SE_TimerWait(handle, temp + max_local * interval);
      }

      if ((fail = SE_SemaphoreSignal(handle, g_semaphore_s, max_local)))
      {
          SE_XLoggerPrintf("group driver global: SE_SempahoreSignal failed [%d]\n", fail);
          return fail;
      }

      if ((fail = SE_SemaphoreWait(handle, g_semaphore_w, max_local)))
      {
         SE_XLoggerPrintf("group driver global;: SE_SempahoreWait failed [%d]\n", fail);
         return fail;
       }
     }
     (void) SE_TimerRead(handle, &t1);
                
     t = (float)(t1 - t0) / (float)(loops * max_local);
     fprintf(output, "group driver global: loop time %fms\n", t);            
                
   }
        
   if ((fail = SE_Await(handle, s)))
   {
     SE_XLoggerPrintf("group driver global: SE_Await failed [%d]\n", fail);
     return fail;
   }

   if ((fail = SE_SemaphoreDelete(handle, g_semaphore_w)))
   {
     SE_XLoggerPrintf("group driver global: SE_SemaphoreDelete failed [%d]\n", fail);
     return fail;
   }

   if ((fail = SE_SemaphoreDelete(handle, g_semaphore_s)))
   {
     SE_XLoggerPrintf("group driver local: SE_SemaphoreDelete failed [%d]\n", fail);
     return fail;
   }

    SE_XLoggerPrintf("End group driver global agent developer\n");

    fclose(output);

    return 0;
}

/***********************************************************************
 * Function: group_driver_local
 * Purpose: 
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT group_driver_local(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters)
{
  int fail;
  SE_SEMAPHORE g_semaphore_s, semaphore_s;
  SE_SEMAPHORE g_semaphore_w, semaphore_w;
  int agents, locals, interval, maximum, troopers, i,index;
  SE_VARIABLE flag_handle;
  SE_REFERENCE v, p[3];
  SE_SPAWN s;
  int flag_value;
  int max_local = 4;
  int max_agent = SIMPLE_SIZE;
  int loops     = SIMPLE_REPS;

  SE_XLoggerPrintf("Begin group driver local agent developer\n");

  SE_Identifier(handle, &index);
                                  
  g_semaphore_w = *(SE_SEMAPHORE *)(parameters[0].pvalue);
  g_semaphore_s = *(SE_SEMAPHORE *)(parameters[1].pvalue);
  interval      = *(SE_INT *)(parameters[2].pvalue);
  maximum       = *(SE_INT *)(parameters[3].pvalue);

  if ((fail = SE_SemaphoreAttach(handle, g_semaphore_s)))
  {
    SE_XLoggerPrintf("group driver local: SE_SemaphoreAttach failed [%d]\n", fail);
    return fail;
  }
                                
  if ((fail = SE_SemaphoreAttach(handle, g_semaphore_w)))
  {
    SE_XLoggerPrintf("group driver local: SE_SemaphoreAttach failed [%d]\n", fail);
    return fail;
  }
                                
  if ((fail = SE_SemaphoreCreate(handle, 2, SE_SEMAPHORE_LOCAL, &semaphore_s)))
  {
    SE_XLoggerPrintf("group driver local: SE_SemaphoreCreate failed [%d]\n", fail);
    return fail;
  }
        
  if ((fail = SE_SemaphoreCreate(handle, 3, SE_SEMAPHORE_LOCAL, &semaphore_w)))
  {
    SE_XLoggerPrintf("group driver local: SE_SemaphoreCreate failed [%d]\n", fail);
    return fail;
  }

  if ((fail = SE_VariableCreate(handle, 4, SE_VARIABLE_LOCAL, &flag_handle)))
  {
    SE_XLoggerPrintf("group driver local: ExecuterVariableCreate failed [%d]\n", fail);
    return fail;
  }
                    
  for (agents = 1; agents <= max_agent; agents *= 2)
  {

    SE_XLoggerPrintf("local driver waiting for global driver\n");

    if ((fail = SE_SemaphoreWait(handle, g_semaphore_w, 1)))
    {
      SE_XLoggerPrintf("group driver local: SE_SempahoreWait failed [%d]\n", fail);
      return fail;
    }

    SE_XLoggerPrintf("local driver waited for global driver\n");

    locals = agents / max_local;
    if (index < (agents % max_local))
    {
      locals++;
    }

    SE_XLoggerPrintf("spawn %d local workers\n", locals);

    p[0].type = SE_SEMAPHORE_T;
    p[0].pvalue = &semaphore_s;
    p[1].type = SE_SEMAPHORE_T;
    p[1].pvalue = &semaphore_w;
    p[2].type = SE_INT_T;
    p[2].pvalue = &flag_handle;

    if ((fail = SE_Spawn(handle, 5, SE_SPAWN_LOCAL, locals, 3, 3, p, &s)))
    {
      SE_XLoggerPrintf("group driver local: SE_CreateSpawn failed [%d]\n", fail);
      return fail;
    }

    SE_XLoggerPrintf("waiting for %d local workers\n", locals);

    if ((fail = SE_SemaphoreWait(handle, semaphore_w, locals)))
    {
      SE_XLoggerPrintf("group driver local: SE_SempahoreWait failed [%d]\n", fail);
      return fail;
    }

    SE_XLoggerPrintf("waited for local workers\n");

    SE_XLoggerPrintf("local driver signalling global driver\n");
    
    if ((fail = SE_SemaphoreSignal(handle, g_semaphore_s, 1)))
    {
      SE_XLoggerPrintf("group driver local: SE_SempahoreSignal failed [%d]\n", fail);
      return fail;
    }

    SE_XLoggerPrintf("local driver signaled global driver\n");

#if TRUE  
    flag_value = 1;
    v.type = SE_INT_T;
    v.pvalue = &flag_value;

    if ((fail = SE_VariableStore(handle, flag_handle, &v)))
    {
        SE_XLoggerPrintf("group driver local: SE_VariableStore failed [%d]\n", fail);
        return fail;
    }
#endif

    if ((troopers = maximum) > locals)
    {
       troopers = locals;
    }

    for (i = 0; i < loops; i++)
    {
      if ((fail = SE_SemaphoreWait(handle, g_semaphore_w, 1)))
      {
        SE_XLoggerPrintf("group driver local: SE_SempahoreWait failed [%d]\n", fail);
        return fail;
      }

#if TRUE
      if ((fail = SE_SemaphoreSignal(handle, semaphore_s, troopers)))
      {
         SE_XLoggerPrintf("group driver local: SE_SempahoreSignal failed [%d]\n", fail);
         return fail;
      }

      if ((fail = SE_SemaphoreWait(handle, semaphore_w, troopers)))
      {
        SE_XLoggerPrintf("group driver local: SE_SempahoreWait failed [%d]\n", fail);
        return fail;
      }
#endif
      
      if ((fail = SE_SemaphoreSignal(handle, g_semaphore_s, 1)))
      {
        SE_XLoggerPrintf("group driver local: SE_SempahoreSignal failed [%d]\n", fail);
        return fail;
      }

    }

    flag_value = 0;
    v.type = SE_INT_T;
    v.pvalue = &flag_value;

    if ((fail = SE_VariableStore(handle, flag_handle, &v)))
    {
        SE_XLoggerPrintf("group driver local: SE_VariableStore failed [%d]\n", fail);
        return fail;
    }
                
    if ((fail = SE_SemaphoreSignal(handle, semaphore_s, locals)))
    {
      SE_XLoggerPrintf("group driver local: SE_SempahoreSignal failed [%d]\n", fail);
      return fail;
    }

    if ((fail = SE_Await(handle, s)))
    {
      SE_XLoggerPrintf("group driver local: SE_Await failed [%d]\n", fail);
      return fail;
    }

  }

  if ((fail = SE_VariableDelete(handle, flag_handle)))
  {
     SE_XLoggerPrintf("group driver local: SE_VariableDelete failed [%d]\n", fail);
     return fail;
  }

  if ((fail = SE_SemaphoreDelete(handle, semaphore_w)))
  {
    SE_XLoggerPrintf("group driver local: SE_SemaphoreDelete failed [%d]\n", fail);
    return fail;
  }
        
  if ((fail = SE_SemaphoreDelete(handle, semaphore_s)))
  {
    SE_XLoggerPrintf("group driver local: SE_SemaphoreDelete failed [%d]\n", fail);
    return fail;
  }
  
  if ((fail = SE_SemaphoreDetach(handle, g_semaphore_s)))
  {
    SE_XLoggerPrintf("group driver local: SE_SemaphoreDetach failed [%d]\n",  fail);
    return fail;
  }
                                
  if ((fail = SE_SemaphoreDetach(handle, g_semaphore_w)))
  {
    SE_XLoggerPrintf("group driver local: SE_SemaphoreDetach failed [%d]\n", fail);
    return fail;
  }
                                
  SE_XLoggerPrintf("End group driver local agent developer\n");

  return 0;
}

/***********************************************************************
 * Function: driver
 * Purpose: simple driver agent for storm or pulse scenario
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT simple_driver(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters)
{
  SE_INT fail;
  SE_SEMAPHORE semaphore_s;
  SE_SEMAPHORE semaphore_w;
  SE_VARIABLE flag_handle;
  SE_INT      flag_value, maximum, interval;
  SE_SPAWN spawn;
  SE_REFERENCE    v, p[3];
  int i, agents, troopers;
  float t;
  SE_LONG t0, t1;
  int max_agent = SIMPLE_SIZE;
  int loops     = SIMPLE_REPS;
        
  FILE *output  = fopen("simple.stat", "w");
        
  interval = *(SE_INT *)(parameters[0].pvalue);
  maximum  = *(SE_INT *)(parameters[1].pvalue);

  if ((fail = SE_SemaphoreCreate(handle, 2, SE_SEMAPHORE_DEFAULT, &semaphore_w)))
  {
    SE_XLoggerPrintf("simple driver: SE_SemaphoreCreate failed [%d]\n", fail);
    return fail;
  }

  if ((fail = SE_SemaphoreCreate(handle, 3, SE_SEMAPHORE_DEFAULT, &semaphore_s)))
  {
    SE_XLoggerPrintf("simple driver: SE_SemaphoreCreate failed [%d]\n", fail);
    return fail;
  }
        
  if ((fail = SE_VariableCreate(handle, 4, SE_VARIABLE_DEFAULT, &flag_handle)))
  {
    SE_XLoggerPrintf("simple driver: SE_VariableCreate failed [%d]\n", fail);
    return fail;
  }
                
  for (agents = 1; agents <= max_agent; agents *= 2)
  {
    fprintf(output, "simple driver: spawn %d agents ...\n", agents);
    SE_XLoggerPrintf("simple driver: spawn %d agents ...\n", agents);

    (void) SE_TimerRead(handle, &t0);
    (void) SE_TimerWait(handle, t0 + 1000);

    (void) SE_TimerRead(handle, &t0);

    p[0].type = SE_SEMAPHORE_T;
    p[0].pvalue = &semaphore_s;
    p[1].type = SE_SEMAPHORE_T;
    p[1].pvalue = &semaphore_w;
    p[2].type = SE_VARIABLE_T;
    p[2].pvalue = &flag_handle;

    if ((fail = SE_Spawn(handle, 5, SE_SPAWN_DEFAULT, agents, 2, 3, p, &spawn)))
    {
      SE_XLoggerPrintf("simple driver: SE_Spawn failed [%d]\n", fail);
      return fail;
    }

    (void) SE_TimerRead(handle, &t1);
                
    t = (float)(t1 - t0) / (float)agents;               
    fprintf(output, "simple driver: spawned %d agents in %fms\n", agents, t);
    SE_XLoggerPrintf("simple driver: spawned %d agents in %fms\n", agents, t);

    if ((fail = SE_SemaphoreWait(handle, semaphore_w, agents)))
    {
      SE_XLoggerPrintf("simple driver: SE_SempahoreWait failed [%d]\n", fail);
      return fail;
    }

    flag_value = 1;
    v.type     = SE_INT_T;
    v.pvalue   = &flag_value;

    if ((fail = SE_VariableStore(handle, flag_handle, &v)))
    {
      SE_XLoggerPrintf("simple driver: SE_VariableStore failed [%d]\n", fail);
        return fail;
    }

    if ((troopers = maximum) > agents)
    {
       troopers = agents;
    }

    fprintf(output, "simple driver: interval %d ms agents %d storm %d\n", interval, agents, troopers);
    SE_XLoggerPrintf("simple driver: interval %d ms agents %d storm %d\n", interval, agents, troopers);
   
    (void) SE_TimerRead(handle, &t0);
    (void) SE_TimerWait(handle, t0 + 1000);

    (void) SE_TimerRead(handle, &t0);

    for (i = 0; i < loops; i++)
    {
      if (interval > 0)
      {
        SE_LONG temp;
        (void) SE_TimerRead(handle, &temp);
        (void) SE_TimerWait(handle, temp + interval);
      }

      if ((fail = SE_SemaphoreSignal(handle, semaphore_s, troopers)))
      {
        SE_XLoggerPrintf("simple driver: SE_SempahoreSignal failed [%d]\n", fail);
        return fail;
      }

      if ((fail = SE_SemaphoreWait(handle, semaphore_w, troopers)))
      {
        SE_XLoggerPrintf("simple driver: SE_SempahoreWait failed [%d]\n", fail);
        return fail;
      }
    }
    (void) SE_TimerRead(handle, &t1);
                
    t = (float)(t1 - t0) / (float)loops;
    fprintf(output, "simple driver: loop time %fms\n", t);              
    SE_XLoggerPrintf("simple driver: loop time %fms\n", t);               
                
    flag_value = 0;
    v.type     = SE_INT_T;
    v.pvalue   = &flag_value;

    if ((fail = SE_VariableStore(handle, flag_handle, &v)))
    {
        SE_XLoggerPrintf("simple driver: SE_VariableStore failed [%d]\n", fail);
        return fail;
    }
                
    if ((fail = SE_SemaphoreSignal(handle, semaphore_s, agents)))
    {
      SE_XLoggerPrintf("simple driver: SE_SempahoreSignal failed [%d]\n", fail);
      return fail;
    }

    fprintf(output, "simple driver: await agents ...\n");
    SE_XLoggerPrintf("simple driver: await agents ...\n");

    (void) SE_TimerRead(handle, &t0);
    (void) SE_TimerWait(handle, t0 + interval);

    (void) SE_TimerRead(handle, &t0);

    if ((fail = SE_Await(handle, spawn)))
    {
      SE_XLoggerPrintf("simple driver: SE_Await failed [%d]\n", fail);
      return fail;
    }

    (void) SE_TimerRead(handle, &t1);
                
    t = (float)(t1 - t0);
    fprintf(output, "simple driver: await time %fms\n", t);
    SE_XLoggerPrintf("simple driver: await time %fms\n", t);
  }

  if ((fail = SE_VariableDelete(handle, flag_handle)))
  {
    SE_XLoggerPrintf("simple driver: SE_VariableDelete failed [%d]\n", fail);
    return fail;
  }

  if ((fail = SE_SemaphoreDelete(handle, semaphore_w)))
  {
    SE_XLoggerPrintf("simple driver: SE_SemaphoreDelete failed [%d]\n", fail);
    return fail;
  }
        
  if ((fail = SE_SemaphoreDelete(handle, semaphore_s)))
  {
    SE_XLoggerPrintf("simple driver: SE_SemaphoreDelete failed [%d]\n", fail);
    return fail;
  }
        
  fprintf(output, "End simple driver agent developer\n");
  SE_XLoggerPrintf("End simple driver agent developer\n");
  fclose(output);

  return 0;
}

/***********************************************************************
 * Function: simple_worker
 * Purpose: worker agent for simple driver
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT simple_worker(SE_HANDLE *handle, SE_INT nparameter, SE_REFERENCE *parameters)
{
  int fail, count = 0;
  SE_SEMAPHORE semaphore_s, semaphore_w;
  SE_VARIABLE flag_handle;
  SE_INT      flag_value;
  SE_REFERENCE    v;

  /* SE_XLoggerPrintf("Begin simple_worker agent developer\n"); */

  /* access parameters (checking omitted) */
  
  semaphore_w = *(SE_SEMAPHORE *)(parameters[0].pvalue);
  semaphore_s = *(SE_SEMAPHORE *)(parameters[1].pvalue);
  flag_handle = *(SE_VARIABLE  *)(parameters[2].pvalue);
                                
  /* attach to shared objects */
  
  if ((fail = SE_SemaphoreAttach(handle, semaphore_w)))
  {
    SE_XLoggerPrintf("simple_worker: SE_SemaphoreAttach failed [%d]\n", fail);
    return fail;
  }

  if ((fail = SE_SemaphoreAttach(handle, semaphore_s)))
  {
    SE_XLoggerPrintf("simple_worker: SE_SemaphoreAttach failed [%d]\n", fail);
    return fail;
  }

  if ((fail = SE_VariableAttach(handle, flag_handle)))
  {
    SE_XLoggerPrintf("simple_worker: SE_VariableAttach failed [%d]\n", fail);
    return fail;
  }

  /* connect here */

  /* signal ready */
  
  if ((fail = SE_SemaphoreSignal(handle, semaphore_s, 1)))
  {
    SE_XLoggerPrintf("simple_worker: SE_SemaphoreSignal failed [%d]\n", fail);
    return fail;
  }

  for (;;)
  {
    /* await event signal */
  
    if ((fail = SE_SemaphoreWait(handle, semaphore_w, 1)))
    {
      SE_XLoggerPrintf("simple_worker: SE_SemaphoreWait failed [%d]\n", fail);
      return fail;
    }

    /* fetch event status */
  
    v.type = SE_INT_T;
    v.pvalue = &flag_value;

    if ((fail = SE_VariableFetch(handle, flag_handle, &v)))
    {
      SE_XLoggerPrintf("simple_worker: SE_VariableFetch failed [%d]\n", fail);
      return fail;
    }

    /* finish if terminate event */
  
    if (flag_value == 0)
    {
      break;
    }

    /* call here */
    /* SE_XLoggerPrintf("BASH[%d:%d]!\n", flag_value, count); */
    count++;

    /* signal ready */

    if ((fail = SE_SemaphoreSignal(handle, semaphore_s, 1)))
    {
      SE_XLoggerPrintf("simple_worker: SE_SemaphoreSignal failed [%d]\n", fail);
      return fail;
    }
  }

  /* detach from shared objects */
  /* SE_XLoggerPrintf("GOING!\n"); */
  
  if ((fail = SE_SemaphoreDetach(handle, semaphore_w)))
  {
    SE_XLoggerPrintf("simple_worker: SE_SemaphoreDetach failed [%d]\n", fail);
    return fail;
  }

  if ((fail = SE_SemaphoreDetach(handle, semaphore_s)))
  {
    SE_XLoggerPrintf("simple_worker: SE_SemaphoreDetach failed [%d]\n", fail);
    return fail;
  }

  if ((fail = SE_VariableDetach(handle, flag_handle)))
  {
    SE_XLoggerPrintf("simple_worker: SE_VariableDetach failed [%d]\n", fail);
    return fail;
  }

  /* disconnect here */
  /* SE_XLoggerPrintf("GONE!\n"); */
  
  /* completed */

  /* SE_XLoggerPrintf("End simple worker agent developer\n"); */
  return 0;
}



/***********************************************************************
 * EOF
 ***********************************************************************/
