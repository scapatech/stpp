/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of program
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1998/08/04 LJC Outline Implementation
 *            2001/07/25 LJC Added block type constant
 *
 ***********************************************************************/

#ifndef __PROGRAM_H__
#define __PROGRAM_H__

#include "engine.h"

/*----------------------------------------
 * Program cntrl bits
 *----------------------------------------*/

#define PROGRAM_TRACE_PROFILE (0X00000001)
#define PROGRAM_TRACE_NOTIFY  (0X00000002)

#define PROGRAM_SEMAPHORE_DISTRIBUTE  (0X00000010)
#define PROGRAM_IPADDR_POOLING        (0X00000020)
#define PROGRAM_SPAWN_FOREGROUND      (0X00000040)

#define PROGRAM_AGGREGATE_INSTANCE (0X00000100)
#define PROGRAM_AGGREGATE_MACHINE  (0X00000200)

/*----------------------------------------
 * Program state bits
 *----------------------------------------*/

#define PROGRAM_STARTED  (0X00000001)
#define PROGRAM_FINISH   (0X00000002)
#define PROGRAM_FAILED   (0X00000004)
#define PROGRAM_ABORTED  (0X00000008)

/*----------------------------------------
 * Component types and flags
 *----------------------------------------*/

#define PROGRAM_COMPONENT_NONE   (-1)

#define PROGRAM_COMPONENT_TYPE_BITS (0X0000FFFF)
#define PROGRAM_COMPONENT_NATIVE  ( 0)
#define PROGRAM_COMPONENT_VIRTUAL ( 1)

#define PROGRAM_COMPONENT_FLAG_BITS (0XFFFF0000)
#define PROGRAM_COMPONENT_EMBEDDED  (0X00010000)

/*----------------------------------------
 * Program constants
 *----------------------------------------*/

/*----------------------------------------
 * Authentication indicators
 *----------------------------------------*/

#define PROGRAM_ENCODING_CLEAR  (0)
#define PROGRAM_ENCODING_BASE64 (1)

/*----------------------------------------
 * Transport indicators
 *----------------------------------------*/

#define PROGRAM_TRANSPORT_SOCK (0)
#define PROGRAM_TRANSPORT_PIPE (1)

/*----------------------------------------
 * Program block
 *----------------------------------------*/

#define PROGRAM_MAGIC_INDEX           ( 0)
#define PROGRAM_IDENTIFICATION_INDEX  ( 4)
#define PROGRAM_CONTROLBITS_INDEX     ( 8)
#define PROGRAM_CONFIGURATION_INDEX   (12)
#define PROGRAM_SYMBOLS_INDEX         (16)
#define PROGRAM_CONSTANTS_INDEX       (20)
#define PROGRAM_MANIFESTS_INDEX       (24)
#define PROGRAM_RESERVED              (28)
#define PROGRAM_COMPONENTS_INDEX      (32)
#define PROGRAM_PROCEDURES_INDEX      (36)

/*----------------------------------------
 * Identification block
 *----------------------------------------*/

#define PROGRAM_IDENTIFICATION_NAME_INDEX  ( 0)

/*----------------------------------------
 * Configuration block
 *----------------------------------------*/

#define PROGRAM_CONFIGURATION_OBJECTS_INDEX     ( 0)
#define PROGRAM_CONFIGURATION_SPAWNS_INDEX      ( 4)
#define PROGRAM_CONFIGURATION_AGENTS_INDEX      ( 8)
#define PROGRAM_CONFIGURATION_SEMAPHORES_INDEX  (12)
#define PROGRAM_CONFIGURATION_VARIABLES_INDEX   (16)
#define PROGRAM_CONFIGURATION_STRINGS_INDEX     (20)
#define PROGRAM_CONFIGURATION_SIMULATERS_INDEX  (24)
#define PROGRAM_CONFIGURATION_CONTAINERS_INDEX  (28)
#define PROGRAM_CONFIGURATION_CONTROLLERS_INDEX (32)
#define PROGRAM_CONFIGURATION_NMACHINE_INDEX    (32)
#define PROGRAM_CONFIGURATION_NCLUSTER_INDEX    (36)
#define PROGRAM_CONFIGURATION_CLUSTERS_INDEX    (40)
#define PROGRAM_CONFIGURATION_MACHINES_INDEX    (44)

/*----------------------------------------
 * Machine block
 *----------------------------------------*/

#define PROGRAM_CONFIGURATION_MACHINE_HOSTNAME_INDEX  ( 0)
#define PROGRAM_CONFIGURATION_MACHINE_TRANSPORT_INDEX ( 4)
#define PROGRAM_CONFIGURATION_MACHINE_PORTNAME_INDEX  ( 8)
#define PROGRAM_CONFIGURATION_MACHINE_ENCODING_INDEX  (12)
#define PROGRAM_CONFIGURATION_MACHINE_USERNAME_INDEX  (16)
#define PROGRAM_CONFIGURATION_MACHINE_PASSWORD_INDEX  (20)
#define PROGRAM_CONFIGURATION_MACHINE_USERLIMIT_INDEX  (24)

/*----------------------------------------
 * Symbols block
 *----------------------------------------*/

#define PROGRAM_SYMBOLS_NSYMBOL_INDEX (0)
#define PROGRAM_SYMBOLS_SYMBOLS_INDEX (4)

/*----------------------------------------
 * Symbol block
 *----------------------------------------*/

#define PROGRAM_SYMBOLS_SYMBOL_STRING_INDEX (0)

/*----------------------------------------
 * Constants block
 *----------------------------------------*/

#define PROGRAM_CONSTANTS_NCONSTANT_INDEX (0)
#define PROGRAM_CONSTANTS_CONSTANTS_INDEX (4)

/*----------------------------------------
 * Constant block
 *----------------------------------------*/

#define PROGRAM_CONSTANTS_CONSTANT_SYMBOL_INDEX (0)
#define PROGRAM_CONSTANTS_CONSTANT_TYPE_INDEX   (4)
#define PROGRAM_CONSTANTS_CONSTANT_VALUE_INDEX  (8)

/*----------------------------------------
 * Manifests block
 *----------------------------------------*/

#define PROGRAM_MANIFESTS_NMANIFEST_INDEX (0)
#define PROGRAM_MANIFESTS_MANIFESTS_INDEX (4)

/*----------------------------------------
 * Variable block
 *----------------------------------------*/

#define PROGRAM_MANIFESTS_MANIFEST_SYMBOL_INDEX   ( 0)
#define PROGRAM_MANIFESTS_MANIFEST_FLAGS_INDEX    ( 4)
#define PROGRAM_MANIFESTS_MANIFEST_TYPE_INDEX     ( 8)
#define PROGRAM_MANIFESTS_MANIFEST_INITIAL_INDEX  (12)

/*----------------------------------------
 * Components block
 *----------------------------------------*/

#define PROGRAM_COMPONENTS_NCOMPONENT_INDEX (0)
#define PROGRAM_COMPONENTS_COMPONENTS_INDEX (4)

/*----------------------------------------
 * Component block
 *----------------------------------------*/

#define PROGRAM_COMPONENTS_COMPONENT_SYMBOL_INDEX (0)
#define PROGRAM_COMPONENTS_COMPONENT_FLAGS_INDEX  (4)
#define PROGRAM_COMPONENTS_COMPONENT_MODULE_INDEX (8)

/*----------------------------------------
 * Procedures block
 *----------------------------------------*/

#define PROGRAM_PROCEDURES_NPROCEDURE_INDEX (0)
#define PROGRAM_PROCEDURES_PROCEDURES_INDEX (4)

/*----------------------------------------
 * Procedure block
 *----------------------------------------*/

#define PROGRAM_PROCEDURES_PROCEDURE_SYMBOL_INDEX    ( 0)
#define PROGRAM_PROCEDURES_PROCEDURE_COMPONENT_INDEX ( 4)
#define PROGRAM_PROCEDURES_PROCEDURE_METHOD_INDEX    ( 8)
#define PROGRAM_PROCEDURES_PROCEDURE_SPECIAL_INDEX   (12)

/*----------------------------------------
 * Program data
 *----------------------------------------*/

typedef struct
{
  /*--------------------
   * the file name
   *--------------------*/
  char filename[SE_XFILE_NAME_ALLOC];

  /*--------------------
   * the byte vector
   *--------------------*/
  SE_INT  n_byte;
  SE_BYTE *bytes;

} Program;

/*----------------------------------------
 * Program functions
 *----------------------------------------*/

extern int ProgramAccept(Program *self, SE_XChannel *channel);
extern int ProgramAcceptScratch(Program *self, SE_XChannel *channel);
extern int ProgramIssue(Program *self, SE_XChannel *channel);
extern int ProgramIssueScratch(Program *self, SE_XChannel *channel);
extern int ProgramClone(Program *self, Program *clone);
extern int ProgramScratch(Program *self, Program *scratch);
extern int ProgramClearup(Program *self, Program *copy);
extern int ProgramConvert(Program *self, Engine *engine);
extern int ProgramFromFile(Program *self);
extern int ProgramToFile(Program *self);

extern int ProgramIdentificationName(Program *self, SE_REFERENCE *value);
extern int ProgramControlBits(Program *self, SE_REFERENCE *value);

extern int ProgramFindSymbol(Program *self, char *name, SE_INT *identifier);
extern int ProgramFindConstant(Program *self, char *name, SE_INT *identifier);
extern int ProgramFindManifest(Program *self, char *name, SE_INT *identifier);
extern int ProgramFindComponent(Program *self, char *name, SE_INT *identifier);
extern int ProgramFindProcedure(Program *self, char *name, SE_INT *identifier);

extern int ProgramConfigurationObjects(Program *self, SE_REFERENCE *value);
extern int ProgramConfigurationSpawns(Program *self, SE_REFERENCE *value);
extern int ProgramConfigurationAgents(Program *self, SE_REFERENCE *value);
extern int ProgramConfigurationSemaphores(Program *self, SE_REFERENCE *value);
extern int ProgramConfigurationVariables(Program *self, SE_REFERENCE *value);
extern int ProgramConfigurationStrings(Program *self, SE_REFERENCE *value);
extern int ProgramConfigurationControllers(Program *self, SE_REFERENCE *value);
extern int ProgramConfigurationContainers(Program *self, SE_REFERENCE *value);
extern int ProgramConfigurationSimulaters(Program *self, SE_REFERENCE *value);
extern int ProgramConfigurationMachines(Program *self, SE_REFERENCE *value);
extern int ProgramConfigurationMachineHostname(Program *self, SE_INT machine, SE_REFERENCE *value);
extern int ProgramConfigurationMachineTransport(Program *self, SE_INT machine, SE_REFERENCE *value);
extern int ProgramConfigurationMachinePortname(Program *self, SE_INT machine, SE_REFERENCE *value);
extern int ProgramConfigurationMachineEncoding(Program *self, SE_INT machine, SE_REFERENCE *value);
extern int ProgramConfigurationMachineUsername(Program *self, SE_INT machine, SE_REFERENCE *value);
extern int ProgramConfigurationMachinePassword(Program *self, SE_INT machine, SE_REFERENCE *value);
extern int ProgramConfigurationMachineUserlimit(Program *self, SE_INT machine, SE_REFERENCE *value);
extern int ProgramConfigurationClusters(Program *self, SE_REFERENCE *value);
extern int ProgramConfigurationClustersHosts(Program *self, SE_INT cluster, SE_REFERENCE *value);
extern int ProgramConfigurationClustersHost(Program *self, SE_INT cluster, SE_INT host, SE_REFERENCE *value);

extern int ProgramSymbolsSymbols(Program *self, SE_REFERENCE *value);
extern int ProgramSymbolsSymbolString(Program *self, SE_INT symbol, SE_REFERENCE *value);

extern int ProgramConstantsConstants(Program *self, SE_REFERENCE *value);
extern int ProgramConstantsConstantSymbol(Program *self, SE_INT constant, SE_REFERENCE *value);
extern int ProgramConstantsConstantValue(Program *self, SE_INT constant, SE_REFERENCE *value);

extern int ProgramManifestsManifests(Program *self, SE_REFERENCE *value);
extern int ProgramManifestsManifestSymbol(Program *self, SE_INT manifest, SE_REFERENCE *value);
extern int ProgramManifestsManifestFlags(Program *self, SE_INT manifest, SE_REFERENCE *value);
extern int ProgramManifestsManifestType(Program *self, SE_INT manifest, SE_REFERENCE *value);
extern int ProgramManifestsManifestInitial(Program *self, SE_INT manifest, SE_REFERENCE *value);

extern int ProgramComponentsComponents(Program *self, SE_REFERENCE *value);
extern int ProgramComponentsComponentSymbol(Program *self, SE_INT component, SE_REFERENCE *value);
extern int ProgramComponentsComponentFlags(Program *self, SE_INT component, SE_REFERENCE *value);
extern int ProgramComponentsComponentModule(Program *self, SE_INT component, SE_REFERENCE *value);

extern int ProgramProceduresProcedures(Program *self, SE_REFERENCE *value);
extern int ProgramProceduresProcedureSymbol(Program *self, SE_INT procedure, SE_REFERENCE *value);
extern int ProgramProceduresProcedureComponent(Program *self, SE_INT procedure, SE_REFERENCE *value);
extern int ProgramProceduresProcedureMethod(Program *self, SE_INT procedure, SE_REFERENCE *value);
extern int ProgramProceduresProcedureSpecial(Program *self, SE_INT procedure, SE_REFERENCE *value);

extern int ProgramConvertByte(Program *self, SE_INT offset);
extern int ProgramConvertShort(Program *self, SE_INT offset);
extern int ProgramConvertInt(Program *self, SE_INT offset);
extern int ProgramConvertLong(Program *self, SE_INT offset);
extern int ProgramConvertFloat(Program *self, SE_INT offset);
extern int ProgramConvertDouble(Program *self, SE_INT offset);
extern int ProgramConvertString(Program *self, SE_INT offset);
extern int ProgramConvertBlock(Program *self, SE_INT offset);

extern int ProgramLookupByte(Program *self, SE_INT offset, SE_BYTE **p);
extern int ProgramLookupShort(Program *self, SE_INT offset, SE_SHORT **p);
extern int ProgramLookupInt(Program *self, SE_INT offset, SE_INT **p);
extern int ProgramLookupLong(Program *self, SE_INT offset, SE_LONG **p);
extern int ProgramLookupFloat(Program *self, SE_INT offset, SE_FLOAT **p);
extern int ProgramLookupDouble(Program *self, SE_INT offset, SE_DOUBLE **p);
extern int ProgramLookupString(Program *self, SE_INT offset, SE_STRING **p);
extern int ProgramLookupBlock(Program *self, SE_INT offset, SE_BLOCK **p);

#define SE_ERROR_PROGRAM_ILLEGAL_COUNT        ((SE_ERROR_PROGRAM) + 0X0001)
#define SE_ERROR_PROGRAM_EXHAUSTED_MEMORY     ((SE_ERROR_PROGRAM) + 0X0002)
#define SE_ERROR_PROGRAM_ILLEGAL_MAGIC        ((SE_ERROR_PROGRAM) + 0X0003)
#define SE_ERROR_PROGRAM_ILLEGAL_INDEX        ((SE_ERROR_PROGRAM) + 0X0004)
#define SE_ERROR_PROGRAM_ILLEGAL_CONSTANT     ((SE_ERROR_PROGRAM) + 0X0005)
#define SE_ERROR_PROGRAM_FILE_CANNOT_OPEN     ((SE_ERROR_PROGRAM) + 0X0006)
#define SE_ERROR_PROGRAM_FILE_CANNOT_READ     ((SE_ERROR_PROGRAM) + 0X0007)
#define SE_ERROR_PROGRAM_NOSUCH_MACHINE       ((SE_ERROR_PROGRAM) + 0X0008)
#define SE_ERROR_PROGRAM_NOSUCH_SYMBOL        ((SE_ERROR_PROGRAM) + 0X0009)
#define SE_ERROR_PROGRAM_NOSUCH_CONSTANT      ((SE_ERROR_PROGRAM) + 0X000A)
#define SE_ERROR_PROGRAM_NOSUCH_MANIFEST      ((SE_ERROR_PROGRAM) + 0X000B)
#define SE_ERROR_PROGRAM_NOSUCH_COMPONENT     ((SE_ERROR_PROGRAM) + 0X000C)
#define SE_ERROR_PROGRAM_NOSUCH_PROCEDURE     ((SE_ERROR_PROGRAM) + 0X000D)
#define SE_ERROR_PROGRAM_ILLEGAL_OFFSET       ((SE_ERROR_PROGRAM) + 0X000E)
#define SE_ERROR_PROGRAM_CANNOT_WRITE         ((SE_ERROR_PROGRAM) + 0X000F)
#define SE_ERROR_PROGRAM_UNKNOWN              ((SE_ERROR_PROGRAM) + 0X0010)
#define SE_ERROR_PROGRAM_NOSUCH_CLUSTER       ((SE_ERROR_PROGRAM) + 0X0011)
#define SE_ERROR_PROGRAM_NOSUCH_CLUSTER_HOST  ((SE_ERROR_PROGRAM) + 0X0012)

/*-------------------------------
 * Prototype for convert native block function
 *------------------------------*/

typedef SE_INT (* SE_CONVERT_NATIVE_BLOCK)(SE_XBYTE* special);

#endif

/***********************************************************************
 * EOF
 ***********************************************************************/

