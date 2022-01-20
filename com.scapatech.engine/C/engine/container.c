/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of container entity
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1998/07/29 LJC Outline Implementation
 *
 ***********************************************************************/

#include "engine.h"

/***********************************************************************
 * Function: ContainerFunction
 * Purpose:  Proxy program entry of container process
 * Parameters: 
 *          int   argc   - program argument count
 *          char *argv[] - program argument vector
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ContainerFunction(Engine *engine, int argc, char *argv[])
{
  Container self;
  int       okay;

  /*----------------------------------------
   * initialise the container
   *----------------------------------------*/

  self.engine = engine;

  if ((okay = ContainerInitialise(&self, argc, argv)) != SUCCESS)
  {
    DEBUGF(("ContainerInitialise failed [%X]", okay));
    return ContainerFailure(&self, okay);
  }

  /*----------------------------------------
   * execute the program
   *----------------------------------------*/

  if ((okay = ContainerExecute(&self)) != SUCCESS)
  {
    DEBUGF(("ContainerExecute failed [%X]", okay));
    return ContainerFailure(&self, okay);
  }

  /*----------------------------------------
   * finalise the container
   *----------------------------------------*/

  if ((okay = ContainerFinalise(&self)) != SUCCESS)
  {
    DEBUGF(("ContainerFinalise failed [%X]", okay));
    return ContainerFailure(&self, okay);
  }

  /*----------------------------------------
   * container completed
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: ContainerInitialise
 * Purpose:  Initialise this instance of container
 * Parameters: 
 *          Container  *self    - container object pointer
 *          int         argc    - program argument count
 *          char       *argv[]  - program argument vector
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ContainerInitialise(Container *self, int argc, char *argv[])
{
  SE_REFERENCE refer, val;
  int  i, j, k, l, m, n, okay, temp, alignfix;

  self->proto = PROTO_NONE;

  /*----------------------------------------
   * collect arguments
   *----------------------------------------*/

  if (argc != (1 + 1))
  {
    DEBUGF(("Incorrect number of arguments for container [%X]", argc));
    return SE_ERROR_CONTAINER_ARGUMENTS;
  }

  self->kind = NULL;
  self->port = argv[1];

  /*----------------------------------------
   * init ident
   *----------------------------------------*/

  self->ident = IDENT_NULL;

  /*----------------------------------------
   * init running
   *----------------------------------------*/

  self->running = 0;

  /*----------------------------------------
   * create timer
   *----------------------------------------*/

  if ((okay = SE_XClockCreate(&self->timer)) != SUCCESS)
  {
    DEBUGF(("ClockCreate failed [%X]", okay));
    return okay;
  }
  
  /*----------------------------------------
   * create lock
   *----------------------------------------*/

  if ((okay = SE_XMutexCreate(&self->lock)) != SUCCESS)
  {
    DEBUGF(("MutexCreate failed [%X]", okay));
    return okay;
  }

  /*----------------------------------------
   * init program
   *----------------------------------------*/

  self->program.bytes = (char *)NULL;
  self->program.n_byte = 0;

  /*----------------------------------------
   * connect to controller
   *----------------------------------------*/

  if ((okay = SE_XChannelStartup()) != SUCCESS)
  {
    DEBUGF(("ChannelStartup failed [%X]", okay));
    return okay;
  }

  if ((okay = SE_XChannelCreate("localhost", self->port, self->kind, &self->channel)) != SUCCESS)
  {
    DEBUGF(("ChannelCreate failed [%X]", okay));
    return okay;
  }

  if ((okay = SE_XChannelConnect(&self->channel)) != SUCCESS)
  { 
    DEBUGF(("ChannelConnect failed [%X]", okay));
    return okay;
  }

  /*----------------------------------------
   * first raw controller communication
   * clock synchronise
   * -> ident of container
   * -> native program
   *----------------------------------------*/

  if ((okay = SynchroniseClient(&self->timer, &self->channel)) != SUCCESS)
  {
    DEBUGF(("SynchroniseClient failed [%X]", okay));
    return okay;
  }
      
  if ((okay = SE_XChannelRecv(&self->channel, &self->ident, sizeof(unsigned))) != SUCCESS)
  {
    DEBUGF(("ChannelRecv failed [%X]", okay));
    return okay;
  }
  SE_XDTIntToNative(&self->ident);

//@PLACEMENT
  if ((okay = SE_XChannelRecv(&self->channel, &self->n_containee, sizeof(unsigned))) != SUCCESS)
  {
    DEBUGF(("ChannelRecv failed [%X]", okay));
   return okay;
  }
  SE_XDTIntToNative(&self->n_containee);

#ifdef _DEBUG
printf("container received remaining users as : %d %08X\n",self->n_containee,self->n_containee);
#endif

  if ((okay = ProgramAcceptScratch(&self->program, &self->channel)) != SUCCESS)
  {
    DEBUGF(("ProgramAcceptScratch failed [%X]", okay));
    return okay;
  }

  self->proto = PROTO_RAW;

  /*----------------------------------------
   * compute per0..2
   *----------------------------------------*/

  
  /* find how many simulaters are needed */
  if ((okay = ProgramConfigurationAgents(&self->program, &val)) != SUCCESS)
  {
    DEBUGF(("ProgramConfigurationAgents failed [%X]\n", okay));
    return okay;
  }

  l = SE_XDTIntToAligned(&alignfix,val.pvalue); /* l now number simulaters needed */
//  l = *((SE_INT *)val.pvalue); /* l now number simulaters needed */

  /* find simulaters per container maximum */
  if ((okay = ProgramConfigurationSimulaters(&self->program, &val)) != SUCCESS)
  {
    DEBUGF(("ProgramConfigurationSimulaters failed [%X]\n", okay));
    return okay;
  }

  m = SE_XDTIntToAligned(&alignfix,val.pvalue);
  k = SE_XDTIntToAligned(&alignfix,val.pvalue);
//  k = *((SE_INT *)val.pvalue);

  if (k == 0)
  {
    m = CONTAINER_SIMULATERS_DEFAULT;
    k = CONTAINER_SIMULATERS_DEFAULT;
  }

  /* figure how many containers are needed */
  i = l / k;
  j = l % k;

  if (j > 0)
  {
    i++;
  }

  k = i; /* k now number containers needed */

  /* find how many machines to play with */    
  if ((okay = ProgramConfigurationMachines(&self->program, &val)) != SUCCESS)
  {
    DEBUGF(("ProgramConfigurationMachines failed [%X]\n", okay));
    return okay;
  }

  self->per0 = SE_XDTIntToAligned(&alignfix,val.pvalue); /* per0 is now set to machines per instance */
//  self->per0 = *((SE_INT *)val.pvalue); /* per0 is now set to machines per instance */

  /* figure number of containers per machine */
  i = k / self->per0;
  j = k % self->per0;

  if (j > 0)
  {
      i++;
  }

  self->per1 = i; /* per1 is now set to containers per machine */

  /* figure number of simulaters per container */
  i = l / (self->per1 * self->per0);
  j = l % (self->per1 * self->per0);

  if (j > 0)
  {
      i++;
  }

  self->per2 = i; /* per2 is now set to simulaters per container */

  /*----------------------------------------
   * copy control bits
   *----------------------------------------*/

  if ((okay = ProgramControlBits(&self->program, &val)) != SUCCESS)
  {
    DEBUGF(("ProgramControlBits failed [%X]\n", okay));
    return okay;
  }

  self->cntrl = SE_XDTIntToAligned(&alignfix,val.pvalue);
//  self->cntrl = *(SE_INT *)val.pvalue;

  /*----------------------------------------
   * alloc, init containees
   *----------------------------------------*/

  //
  // Simulaters per container means nothing since user placement has changed.
  // They will be told how many to allocate (at most)
  // They either allocate how many they were told to, or the maximum, whichever
  // is smaller
  //
  self->per2 = m; // maximum users to allocate

  self->per2 = self->ident * m;	// users allocated for this controller so far
  self->per2 = self->n_containee - self->per2; // users left to allocate

  // if more users are required than the maximum
  if (self->per2 > m)
  {
	self->per2 = m;	//allocate the maximum
  }

#ifdef _DEBUG
  printf("Container allocating %d users\n",self->per2);
#endif
  self->n_containee = self->per2;

  if ((okay = SE_XMemoryAlloc(sizeof(XContainee) * self->n_containee, (void*)(&self->containees))) != SUCCESS)
  {
    DEBUGF(("Out of memory"));
    return SE_ERROR_CONTAINER_EXHAUSTED_MEMORY;
  }

  for (i = 0; i < (int) self->n_containee; i++)
  {
    self->containees[i].container = (Container *)NULL; /* why doing this ... */
  }

  /*----------------------------------------
   * alloc, init manifests
   *----------------------------------------*/

  if ((okay = ProgramManifestsManifests(&self->program, &refer)) != SUCCESS)
  {
    DEBUGF(("ProgramManifestsManifests failed [%X]", okay));
    return okay;
  }

  self->n_manifest = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//  self->n_manifest = *(SE_INT *)refer.pvalue;

  if ((okay = SE_XMemoryAlloc(sizeof(Manifest) * self->n_manifest, (void*)(&self->manifests))) != SUCCESS)
  {
    DEBUGF(("Out of memory"));
    return SE_ERROR_CONTAINER_EXHAUSTED_MEMORY;
  }

  for (i = 0; i < self->n_manifest; i++)
  {
    if ((okay = ProgramManifestsManifestType(&self->program, i, &refer)) != SUCCESS)
    {
      DEBUGF(("ProgramManifestsManifestType failed [%X]", okay));
      return okay;
    }

    self->manifests[i].type  = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//    self->manifests[i].type  = *(SE_INT *)refer.pvalue;
    self->manifests[i].ident = i; /* hack */
  }

  /*----------------------------------------
   * count virtual components
   *----------------------------------------*/

  self->nvc = 0;

  if ((okay = ProgramComponentsComponents(&self->program, &refer)) != SUCCESS)
  {
    DEBUGF(("ProgramComponentsComponents failed [%X]", okay));
    return okay;
  }

  n = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//  n = *(SE_INT *)refer.pvalue;

  for (i = 0; i < n; i++)
  {
    int f;

    /* lookup flags */
    if ((okay = ProgramComponentsComponentFlags(&self->program, i, &refer)) != SUCCESS)
    {
      DEBUGF(("ProgramComponentsComponentFlags failed [%X]", okay));
      return okay;
    }

    f = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//    f = *(SE_INT *)(refer.pvalue);

    if ((f & PROGRAM_COMPONENT_TYPE_BITS) == PROGRAM_COMPONENT_VIRTUAL)
    {
        self->nvc++;
    }
  }

  /*----------------------------------------
   * init virtual process
   *----------------------------------------*/

  if (self->nvc)
  {
    if ((okay = VirtualProcessInitialise(&self->jvp)) != SUCCESS)
    {
        DEBUGF(("VirtualProcessInitialise failed [%X]", okay));
        return okay;
    }
  }

  /*----------------------------------------
   * alloc, init components
   *----------------------------------------*/

  if ((okay = ProgramComponentsComponents(&self->program, &refer)) != SUCCESS)
  {
    DEBUGF(("ProgramComponentsComponents failed [%X]", okay));
    return okay;
  }

  self->n_component = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//  self->n_component = *(SE_INT *)refer.pvalue;

  if ((okay = SE_XMemoryAlloc(sizeof(Component) * self->n_component, (void*)(&self->components))) != SUCCESS)
  {
    DEBUGF(("Out of memory"));
    return SE_ERROR_CONTAINER_EXHAUSTED_MEMORY;
  }

  for (i = 0; i < self->n_component; i++)
  {
    /* lookup symbol */
    if ((okay = ProgramComponentsComponentSymbol(&self->program, i, &refer)) != SUCCESS)
    {
      DEBUGF(("ProgramComponentsComponentSymbol failed [%X]", okay));
      return okay;
    }

    /* lookup flags */
    if ((okay = ProgramComponentsComponentFlags(&self->program, i, &refer)) != SUCCESS)
    {
      DEBUGF(("ProgramComponentsComponentFlags failed [%X]", okay));
      return okay;
    }

    self->components[i].flags = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//    self->components[i].flags = *(SE_INT *)(refer.pvalue);

    if ((okay = ProgramComponentsComponentModule(&self->program, i, &refer)) != SUCCESS)
    {
      DEBUGF(("%s:%d - ProgramComponentsComponentModule failed [%X]", __FILE__, __LINE__, okay));
      return okay;
    }

    self->components[i].module = (SE_STRING *)(refer.pvalue);

    switch (self->components[i].flags & PROGRAM_COMPONENT_TYPE_BITS)
    {
      case PROGRAM_COMPONENT_NATIVE:
      {
        if ((okay = NativeComponentInitialise(self->engine, &self->components[i].data.native, self->components[i].module, self->components[i].flags, i)) != SUCCESS)
        {
            DEBUGF(("NativeComponentInitialise failed [%X]", okay));
            return okay;
        }
      }
      break;
      case PROGRAM_COMPONENT_VIRTUAL:
      {
        if ((okay = VirtualComponentInitialise(&self->jvp, self->engine, &self->components[i].data.virtual, self->components[i].module, self->components[i].flags, i)) != SUCCESS)
        {
            DEBUGF(("VirtualComponentInitialise failed [%X]", okay));
            return okay;
        }
      }
      break;
      default:
      {
	    return SE_ERROR_CONTAINER_INVALID_COMPONENT;
      }
    }
  }

  /*----------------------------------------
   * init procedures
   *----------------------------------------*/

  if ((okay = ProgramProceduresProcedures(&self->program, &refer)) != SUCCESS)
  {
    DEBUGF(("ProgramProceduresProcedures failed [%X]", okay));
    return okay;
  }

  self->n_procedure = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//  self->n_procedure = *(SE_INT *)refer.pvalue;

  if ((okay = SE_XMemoryAlloc(sizeof(Procedure) * self->n_procedure, (void*)(&self->procedures))) != SUCCESS)
  {
    DEBUGF(("Out of memory"));
    return SE_ERROR_CONTAINER_EXHAUSTED_MEMORY;
  }

  for (i = 0; i < self->n_procedure; i++)
  {
    int method;

    if ((okay = ProgramProceduresProcedureSymbol(&self->program, i, &refer)) != SUCCESS)
    {
      DEBUGF(("ProgramProceduresProcedureSymbol failed [%X]", okay));
      return okay;
    }

    if ((okay = ProgramProceduresProcedureComponent(&self->program, i, &refer)) != SUCCESS)
    {
      DEBUGF(("ProgramProceduresProcedureComponent failed [%X]", okay));
      return okay;
    }
    
    self->procedures[i].component = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//    self->procedures[i].component = *(SE_INT *)(refer.pvalue);

    if ((okay = ProgramProceduresProcedureMethod(&self->program, i, &refer)) != SUCCESS)
    {
      DEBUGF(("ProgramProceduresProcedureMethod failed [%X]", okay));
      return okay;
    }

    method = SE_XDTIntToAligned(&alignfix,refer.pvalue);
//    method = *(SE_INT *)(refer.pvalue);
    
    switch (self->components[self->procedures[i].component].flags & PROGRAM_COMPONENT_TYPE_BITS)
    {
        case PROGRAM_COMPONENT_NATIVE:
        {
          SE_BLOCK *special;

          if ((okay = ProgramProceduresProcedureSpecial(&self->program, i, &refer)) != SUCCESS)
          {
            DEBUGF(("ProgramProceduresProcedureSpecial failed [%X]", okay));
            return okay;
          }

          special = (SE_BLOCK *)(refer.pvalue);

#ifdef _DEBUG
		  printf("Procedure %d Method %d component %d (native) special (%d,0X%08X}\n",
			     i, method, self->procedures[i].component, SE_XDTIntToAligned(&alignfix,&refer.type), SE_XDTIntToAligned(&alignfix,&refer.pvalue));

		  if (special)
		  {
			  printf("    block {%d, 0X%08X}\n", SE_XDTIntToAligned((SE_XINT*)&alignfix,&special->size), (unsigned int)special->data);
		  }
#endif

          if ((okay = NativeProcedureInitialise(&self->components[self->procedures[i].component].data.native, &self->procedures[i].data.native, method, special)) != SUCCESS)
          {
            DEBUGF(("NativeProcedureInitialise failed [%X]", okay));
  	        return okay;
          }
        }  
        break;
        case PROGRAM_COMPONENT_VIRTUAL:
	{
          SE_STRING *special;

          if ((okay = ProgramProceduresProcedureSpecial(&self->program, i, &refer)) != SUCCESS)
          {
            DEBUGF(("ProgramProceduresProcedureSpecial failed [%X]", okay));
            return okay;
          }

          special = (SE_STRING *)(refer.pvalue);

          if ((okay = VirtualProcedureInitialise(&self->components[self->procedures[i].component].data.virtual, &self->procedures[i].data.virtual, method, special)) != SUCCESS)
          {
            DEBUGF(("VirtualProcedureInitialise failed [%X]", okay));
  	        return okay;
          }
	}
	break;
        default:
	    {
              return SE_ERROR_CONTAINER_INVALID_PROCEDURE;
	    }
    }
  }

  /*----------------------------------------
   * create jvm
   *----------------------------------------*/

  if (self->nvc)
  {
    if ((okay = VirtualProcessCreateVM(&self->jvp)) != SUCCESS)
    {
        DEBUGF(("VirtualProcessCreateVM failed [%X]", okay));
        return okay;
    }
  }

  /*----------------------------------------
   * create ipaddrpool
   *----------------------------------------*/

  if ((self->cntrl & PROGRAM_IPADDR_POOLING) == PROGRAM_IPADDR_POOLING)
  {
      if ((okay = SE_XIPAddrPoolCreate(&self->ipaddrs)) != SUCCESS)
      {
          DEBUGF(("SE_XIPAddrPoolCreate failed [%X]", okay));
          return okay;
      }
  }
  else
  {
      self->ipaddrs.naddr = 0;
      self->ipaddrs.addrs = (SE_XINT *)NULL;
  }

  /*----------------------------------------
   * second raw controller communication
   * <- status
   * <- number of xcontainee
   *----------------------------------------*/

  self->proto = PROTO_NONE;

  temp = SUCCESS;
  
  SE_XDTIntToNeutral(&temp);
  
  if ((okay = SE_XChannelSend(&self->channel, &temp, sizeof(int))) != SUCCESS)
  {
    DEBUGF(("ChannelSend failed [%X]", okay));
    return okay;
  }

  SE_XDTIntToNative(&temp);

  SE_XDTIntToNeutral(&self->n_containee);
  
  if ((okay = SE_XChannelSend(&self->channel, &self->n_containee, sizeof(unsigned))) != SUCCESS)
  {
    DEBUGF(("ChannelSend failed [%X]", okay));
    return okay;
  }

  SE_XDTIntToNative(&self->n_containee);
  
  self->proto = PROTO_MSG;

  /*----------------------------------------
   * initialise state, error
   *----------------------------------------*/

  self->state = PROGRAM_STARTED;
  self->error = SUCCESS;

  /*----------------------------------------
   * create, initialise xcontainees
   *----------------------------------------*/

  for (i = 0; i < (int) self->n_containee; i++)
  {
    if ((okay = ContainerCreateSimulater(self, i)) != SUCCESS)
    {
      DEBUGF(("ContainerCreateSimulater failed [%X]", okay));
      return okay;
    }

    if ((okay = ContainerInitialiseSimulater(self, i)) != SUCCESS)
    {
      DEBUGF(("ContainerInitialiseSimulater failed [%X]", okay));
      return okay;
    }

    self->running++;
  }

  /*----------------------------------------
   * create xcontainer
   *----------------------------------------*/

  if ((okay = SE_XThreadCreate(ContainerXContainer, (void *)self, &self->handler)) != SUCCESS)
  {
    DEBUGF(("ThreadCreate failed [%X]", okay));
    return okay;
  }

  /*----------------------------------------
   * initialise completed
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: ContainerFinalise
 * Purpose:  Finalise this instance of container
 * Parameters: 
 *          Container *self - container object pointer
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ContainerFinalise(Container *self)
{
  ControlFinish control;
  int i, okay, temp;
  unsigned code, ident;

  /*----------------------------------------
   * await xcontainer
   *----------------------------------------*/

  if ((okay = SE_XThreadWait(&self->handler, &code)) != SUCCESS)
  {
    DEBUGF(("ThreadWait failed [%X]", okay));
    return okay;
  }

  /*----------------------------------------
   * issue finish message to containees
   *----------------------------------------*/

  for (i = 0; i < (int) self->n_containee; i++)
  {
    if ((self->state & PROGRAM_ABORTED) != PROGRAM_ABORTED)
    {
        IDENT_CLR(ident);
        IDENT_SET_SIMULATER(ident, i);
        IDENT_SET_CONTAINER(ident, self->ident);

        if ((okay = ContainerIssueControlFinish(self, &control, ident)) != SUCCESS)
        {
          DEBUGF(("ContainerIssueControlFinish failed [%X]", okay));
          return okay;
        }
    }
  }

  /*----------------------------------------
   * finalise, await containees
   *----------------------------------------*/

  for (i = 0; i < (int) self->n_containee; i++)
  {
    if ((self->state & PROGRAM_ABORTED) != PROGRAM_ABORTED)
    {
      if ((okay = ContainerFinaliseSimulater(self, i)) != SUCCESS)
      {
	    DEBUGF(("ContainerFinaliseSimulater failed [%X]", okay));
	    return okay;
      }

      if ((okay = ContainerAwaitSimulater(self, i)) != SUCCESS)
      {
	    DEBUGF(("ContainerAwaitSimulater failed [%X]", okay));
	    return okay;
      }

      self->running--;
    }
  }

  /*----------------------------------------
   * delete ipaddrpool
   *----------------------------------------*/

  if ((self->cntrl & PROGRAM_IPADDR_POOLING) == PROGRAM_IPADDR_POOLING)
  {
    if ((okay = SE_XIPAddrPoolDelete(&self->ipaddrs)) != SUCCESS)
    {
      DEBUGF(("SE_XIPAddrPoolDelete failed [%X]", okay));
      return okay;
    }
  }

  /*----------------------------------------
   * delete jvm
   *----------------------------------------*/

  if (self->nvc)
  {
    if ((okay = VirtualProcessDeleteVM(&self->jvp)) != SUCCESS)
    {
        DEBUGF(("VirtualProcessDeleteVM failed [%d]\n", okay));
        return okay;
    }
  }

  /*----------------------------------------
   * finalise procedures
   *----------------------------------------*/

  for (i = 0; i < self->n_procedure; i++)
  {
    int component = self->procedures[i].component;

    switch (self->components[component].flags & PROGRAM_COMPONENT_TYPE_BITS)
    {
        case PROGRAM_COMPONENT_NATIVE:
        {
            if ((okay = NativeProcedureFinalise(&self->procedures[i].data.native)) != SUCCESS)
            {
	          DEBUGF(("NativeProcedureFinalise failed [%X]", okay));
	          return okay;
            }
        }  
        break;
        case PROGRAM_COMPONENT_VIRTUAL:
	{
            if ((okay = VirtualProcedureFinalise(&self->procedures[i].data.virtual)) != SUCCESS)
            {
	          DEBUGF(("VirtualProcedureFinalise failed [%X]", okay));
	          return okay;
            }
	}
	break;
        default:
        {
              return SE_ERROR_CONTAINER_INVALID_PROCEDURE;
	    }
    }
  }

  if (self->n_procedure > 0)
  {
    (void) SE_XMemoryFree((void*)(&self->procedures));
  }

  self->procedures = (Procedure *)NULL;
  self->n_procedure = 0;

  /*----------------------------------------
   * finalise components
   *----------------------------------------*/

  for (i = 0; i < self->n_component; i++)
  {
    switch (self->components[i].flags & PROGRAM_COMPONENT_TYPE_BITS)
    {
      case PROGRAM_COMPONENT_NONE:
      break;
      case PROGRAM_COMPONENT_NATIVE:
      {
        if ((okay = NativeComponentFinalise(&self->components[i].data.native)) != SUCCESS)
        {
          DEBUGF(("NativeComponentFinalise failed [%X]", okay));
          return okay;
        }
      }
      break;
      case PROGRAM_COMPONENT_VIRTUAL:
      {
        if ((okay = VirtualComponentFinalise(&self->components[i].data.virtual)) != SUCCESS)
        {
          DEBUGF(("VirtualComponentFinalise failed [%X]", okay));
          return okay;
        }
      }
      break;
      default:
      {
	    return SE_ERROR_CONTAINER_INVALID_COMPONENT;
      }
    }
  }

  if (self->n_component > 0)
  {
    (void) SE_XMemoryFree((void*)(&self->components));
  }

  self->components = (Component *)NULL;
  self->n_component = 0;

  /*----------------------------------------
   * fini virtual process
   *----------------------------------------*/

  if (self->nvc)
  {
    if ((okay = VirtualProcessFinalise(&self->jvp)) != SUCCESS)
    {
      DEBUGF(("VirtualProcessFinalise failed [%d]\n", okay));
      return okay;
    }
  }

  /*----------------------------------------
   * finalise manifests
   *----------------------------------------*/

  if (self->n_manifest > 0)
  {
    (void) SE_XMemoryFree((void*)(&self->manifests));
  }

  self->manifests = (Manifest *)NULL;
  self->n_manifest = 0;

  /*----------------------------------------
   * issue finish message to controller
   *----------------------------------------*/

  if ((okay = ContainerIssueControlFinish(self, &control, IDENT_NULL)) != SUCCESS)
  {
    DEBUGF(("ContainerIssueControlFinish failed [%X]", okay));
    return okay;
  }

  self->proto = PROTO_NONE;

  /*----------------------------------------
   * final raw controller communication
   * -> temp
   *----------------------------------------*/

  if ((okay = SE_XChannelRecv(&self->channel, &temp, sizeof(int))) != SUCCESS)
  {
    DEBUGF(("ChannelRecv failed [%X]", okay));
    return okay;
  }

  SE_XDTIntToNative(&temp);

  /*----------------------------------------
   * disconnect from controller
   *----------------------------------------*/

  if ((okay = SE_XChannelDisconnect(&self->channel)) != SUCCESS)
  {
    DEBUGF(("ChannelDisconnect failed [%X]", okay));
    return okay;
  }

  if ((okay = SE_XChannelDelete(&self->channel)) != SUCCESS)
  {
    DEBUGF(("ChannelDelete failed [%X]", okay));
    return okay;
  }

  /*----------------------------------------
   * finalise containees
   *----------------------------------------*/

  for (i = 0; i < (int) self->n_containee; i++)
  {
    self->containees[i].container = (Container *)NULL; /* why doing this ... */
  }

  if (self->n_containee > 0)
  {
    (void) SE_XMemoryFree((void*)(&self->containees));
  }

  self->n_containee = 0;

  /*----------------------------------------
   * finalise channels
   *----------------------------------------*/

  if ((okay = SE_XChannelCleanup()) != SUCCESS)
  {
    DEBUGF(("ChannelCleanup failed [%X]", okay));
    return okay;
  }

  /*----------------------------------------
   * delete lock
   *----------------------------------------*/

  if ((okay = SE_XMutexDelete(&self->lock)) != SUCCESS)
  {
    DEBUGF(("MutexDelete failed [%X]", okay));
    return okay;
  }
  
  /*----------------------------------------
   * delete timer
   *----------------------------------------*/

  if ((okay = SE_XClockDelete(&self->timer)) != SUCCESS)
  {
    DEBUGF(("ClockDelete failed [%X]", okay));
    return okay;
  }
  
  /*----------------------------------------
   * finalise running
   *----------------------------------------*/

  self->running = 0;

  /*----------------------------------------
   * finalise program
   *----------------------------------------*/

  if (self->program.bytes != (SE_XBYTE *)NULL)
  {
    (void) SE_XMemoryFree((void*)(&self->program.bytes));
  }

  self->program.bytes = (char *)NULL;
  self->program.n_byte = 0;

  /*----------------------------------------
   * finalise complete
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: ContainerExecute
 * Purpose: executes the program
 * Parameters:
 *          Container *self  - container object pointer
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ContainerExecute(Container *self)
{
  for (;;)
  {
    int i;
    SE_LONG t;

    (void) SE_XClockRead(&self->timer, &t);
    (void) SE_XClockWait(&self->timer, t + 3000);

    if ((self->state & PROGRAM_FINISH) == PROGRAM_FINISH)
    {
      /* xcontainer finish */
      break;
    }

    if ((self->state & PROGRAM_FAILED) == PROGRAM_FAILED)
    {
      /* xcontainer failed */
      return self->error;
    }

    for (i = 0; i < (int) self->n_containee; i++)
    {
      if (self->containees[i].container != (Container *)NULL)
      {
        if (self->containees[i].error != SUCCESS)
        {
          /* xcontainee failed */
          return self->containees[i].error;
        }
      }
    }

  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ContainerFailure
 * Purpose: failure handler
 * Parameters:
 *          Container *self  - container object pointer
 *          int        code  - failure code
 * Returns: int FAILURE
 ***********************************************************************/

int ContainerFailure(Container *self, int code)
{
  PRINTF(("CONTAINER FAILURE CODE 0X%08X (PROTOCOL %d)",code,self->proto));

  switch (self->proto)
  {
    case PROTO_RAW:
    {
      /* raw mode send code */
  
      SE_XDTIntToNeutral(&code);
          
      (void) SE_XChannelSend(&self->channel, &code, sizeof(int));

      SE_XDTIntToNative(&code);

      break;
    }
    case PROTO_MSG:
    {
      /* msg mode send message failed */
      ControlFailed control;

      control.code = code;
      control.size = 0;

      (void) ContainerIssueControlFailed(self, &control, IDENT_NULL);

      break;
    }
  }

  return code;
}

/***********************************************************************
 * Function: ContainerCreateSimulater
 * Purpose: creates one contained simulater
 * Parameters:
 *          Container *self  - container object pointer
 *          unsigned  index - index of contained simulater
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ContainerCreateSimulater(Container *self, unsigned index)
{
  int okay;

  self->containees[index].ident = index;
  self->containees[index].error = SUCCESS;

  if ((okay = SE_XEventCreate(&self->containees[index].kick)) != SUCCESS)
  {
    DEBUGF(("EventCreate failed [%X]", okay));
    return okay;
  }

  self->containees[index].program   = &self->program;
  self->containees[index].container = self;

  if ((okay = SE_XThreadCreate(ContainerXContainee, (void *)&self->containees[index], &self->containees[index].thread)) != SUCCESS)
  {
    DEBUGF(("ThreadCreate failed [%X]", okay));
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ContainerInitialiseSimulater
 * Purpose: initialises one contained simulater
 * Parameters:
 *          Container *self  - container object pointer
 *          unsigned  index - index of contained simulater
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ContainerInitialiseSimulater(Container *self, unsigned index)
{
  /*----------------------------------------
   * first raw simulater communication
   * - of which there is none
   *----------------------------------------*/

  /*----------------------------------------
   * initialise complete
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: ContainerFinaliseSimulater
 * Purpose: finalises one contained simulater
 * Parameters: 
 *          Container *self  - container object pointer
 *          unsigned index  - index of contained simulater
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ContainerFinaliseSimulater(Container *self, unsigned index)
{
  /*----------------------------------------
   * final raw simulater communication
   * - of which there is none
   *----------------------------------------*/

  /*----------------------------------------
   * finalise complete
   *----------------------------------------*/

  return SUCCESS;  
}

/***********************************************************************
 * Function: ContainerAwaitSimulater
 * Purpose: awaits one contained simulater and does deletions
 * Parameters:
 *          Container *self  - container object pointer
 *          unsigned  index - index of contained simulater
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ContainerAwaitSimulater(Container *self, unsigned index)
{
  int okay;
  unsigned code;

  if ((okay = SE_XThreadWait(&self->containees[index].thread, &code)) != SUCCESS)
  {
    DEBUGF(("ThreadWait failed [%X]", okay));
    return okay;
  }

  if ((okay = SE_XEventDelete(&self->containees[index].kick)) != SUCCESS)
  {
    DEBUGF(("Await Simulater EventDelete failed [%X]", okay));
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ContainerAbortSimulater
 * Purpose: aborts one contained simulater
 * Parameters:
 *          Container *self  - container object pointer
 *          unsigned  index - index of container simulater
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ContainerAbortSimulater(Container *self, unsigned index)
{
  int okay;

  /******************** 
   *
   * We are aborting here, no sense losing the profile just because
   * a thread won't die, therefore we always return success
   *
   ********************/

  if ((okay = SE_XThreadAbort(&self->containees[index].thread)) != SUCCESS)
  {
    DEBUGF(("ThreadAbort failed [%X]", okay));
//    return okay;
  }
  
  if ((okay = SE_XEventDelete(&self->containees[index].kick)) != SUCCESS)
  {
    DEBUGF(("Abort Simulater EventDelete failed [%X]", okay));
//    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ContainerAcceptMessage
 * Purpose:  accepts one message from simulater or controller
 *           in fact only the controller in this implementation
 * Parameters: 
 *          Container  *self    - container object pointer
 *          Message    *message - buffer to accept message into
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ContainerAcceptMessage(Container *self, Message *message /*, unsigned *index */)
{
    int okay;

    /*------------------------------
     * accept message from controller
     *------------------------------*/

    if ((okay = MessageRecv(&self->channel, message)) != SUCCESS)
    {
      DEBUGF(("MessageRecv failed [%X]", okay));
      return okay;
    }

    return SUCCESS;
}

/***********************************************************************
 * Function: ContainerIssueMessage
 * Purpose:  issues one message to simulater or controller
 * Parameters: 
 *          Container *self    - container object pointer
 *          Message   *message - buffer to issue message from
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ContainerIssueMessage(Container *self, Message *message, unsigned index)
{
  int okay;

  if (index != INDEX_NULL)
  {
    if ((self->state & PROGRAM_ABORTED) != PROGRAM_ABORTED)
    {
        /*------------------------------
         * issue message to simulater
         *------------------------------*/

        if ((okay = MessageCopy(&self->containees[index].buff, message)) != SUCCESS)
        {
          DEBUGF(("MessageCopy failed [%X]", okay));
          return okay;
        }
  
        if ((okay = SE_XEventSignal(&self->containees[index].kick)) != SUCCESS)
        {
          DEBUGF(("EventSignal failed [%X]", okay));
          return okay;
        }
    }
  }
  else
  {
    /*------------------------------
     * issue message to controller
     *------------------------------*/

    if ((okay = MessageSend(&self->channel, message)) != SUCCESS)
    {
      DEBUGF(("MessageSend failed [%X]", okay));
      return okay;
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ContainerHandleMessage
 * Purpose:  handles one message which was accepted from simulater or
 *           controller, called by simulater in this implementation
 * Parameters: 
 *          Container *self    - container object pointer
 *          Message   *message - message to handle
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ContainerHandleMessage(Container *self, Message *message /*, unsigned index */)
{
  int okay, dokay;

  /*---------------------------------------- 
   * invoke message handler or failure
   *----------------------------------------*/

  if ((okay = SE_XMutexClaim(&self->lock)) != SUCCESS)
  {
    DEBUGF(("ContainerHandleMessage: MutexClaim failed [%X]", okay));
    return okay;
  }

  switch (message->head.type & MESSAGE_CLASS)
  {
  case MESSAGE_CONTROL:
    okay = ContainerHandleControl(self, (Control *)message, message->head.ident);
    break;
  case MESSAGE_REQUEST:
    okay = ContainerHandleRequest(self, (Request *)message, message->head.ident);
    break;
  case MESSAGE_RESPOND:
    okay = ContainerHandleRespond(self, (Respond *)message, message->head.ident);
    break;
  default:
    DEBUGF(("ContainerHandleMessage: Unhandled message type [%X]", message->head.type));
    okay = SE_ERROR_CONTAINER_UNHANDLED_MESSAGE;
  }

  if ((dokay = SE_XMutexRelease(&self->lock)) != SUCCESS)
  {
    DEBUGF(("ContainerHandleMessage: MutexRelease failed [%X]", dokay));
    return dokay;
  }

  return okay;
}

/***********************************************************************
 * Function: ContainerHandleRequest
 * Purpose:  handles one request message
 * Parameters: 
 *          Container *self    - container object pointer
 *          Request   *request - request to handle
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ContainerHandleRequest(Container *self, Request *request, unsigned ident)
{
  return ContainerIssueRequest(self, request, ident);
}

/***********************************************************************
 * Function: ContainerHandleRespond
 * Purpose:  handles one respond message
 * Parameters: 
 *          Container *self    - container object pointer
 *          Respond   *respond - respond to handle
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ContainerHandleRespond(Container *self, Respond *respond, unsigned ident)
{
  return ContainerIssueRespond(self, respond, ident);
}

/***********************************************************************
 * Function: ContainerHandleControl
 * Purpose:  handles one control message
 * Parameters: 
 *          Container *self    - container object pointer
 *          Control   *control - control to handle
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ContainerHandleControl(Container *self, Control *control, unsigned ident)
{
  int okay;

  switch (control->head.type)
  {
    case MESSAGE_CONTROL_FINISH:
      okay = SUCCESS;
      break;
    case MESSAGE_CONTROL_ABORT:
      okay = ContainerHandleControlAbort(self, (ControlAbort *)control, ident);
      break;
    default:
      DEBUGF(("Unhandled control in container [%d]", control->head.type));
      okay = SE_ERROR_CONTAINER_UNHANDLED_MESSAGE;
  }

  return okay;
}

/***********************************************************************
 * Function: ContainerHandleControlAbort
 * Purpose:  handles one control abort message
 * Parameters: 
 *          Container *self    - container object pointer
 *          Control   *control - control to handle
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ContainerHandleControlAbort(Container *self, ControlAbort *control, unsigned ident)
{
  int okay;

  if ((okay = ContainerAbortProgram(self)) != SUCCESS)
  {
    DEBUGF(("ContainerHandleControlAbort: ContainerAbortProgram failed [%d]\n", okay));
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ContainerIssueRequest
 * Purpose:  issues one request message
 * Parameters: 
 *          Container *self    - container object pointer
 *          Request   *request - request to issue
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ContainerIssueRequest(Container *self, Request *request, unsigned ident)
{
  Message *message = (Message *)request;

  IDENT_SET_CONTAINER(ident, self->ident);
  message->head.ident = ident;

  return ContainerIssueMessage(self, message, INDEX_NULL);
}

/***********************************************************************
 * Function: ContainerIssueRespond
 * Purpose:  issues one respond message
 * Parameters: 
 *          Container *self    - container object pointer
 *          Respond   *respond - respond to issue
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ContainerIssueRespond(Container *self, Respond *respond, unsigned ident)
{
  Message *message = (Message *)respond;

  IDENT_CLR_CONTAINER(ident);
  message->head.ident = ident;

  return ContainerIssueMessage(self, message, IDENT_GET_SIMULATER(ident));
}

/***********************************************************************
 * Function: ContainerIssueControl
 * Purpose:  issues one control message
 * Parameters: 
 *          Container *self    - container object pointer
 *          Control   *control - control to issue
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ContainerIssueControl(Container *self, Control *control, unsigned ident)
{
  Message *message = (Message *)control;
  unsigned index;

  if (ident != IDENT_NULL)
  {
    index = IDENT_GET_SIMULATER(ident);
    IDENT_CLR_CONTAINER(ident);
  }
  else
  {
    index = INDEX_NULL;
  }

  message->head.ident = ident;

  return ContainerIssueMessage(self, message, index);
}

/***********************************************************************
 * Function: ContainerIssueControlFinish
 * Purpose:  issues one control finish message
 * Parameters: 
 * Returns: int
 ***********************************************************************/

int ContainerIssueControlFinish(Container *self, ControlFinish *control, unsigned ident)
{
  control->head.len = sizeof(ControlFinish);
  control->head.type = MESSAGE_CONTROL_FINISH;

  return ContainerIssueControl(self, (Control *)control, ident);
}

/***********************************************************************
 * Function: ContainerIssueControlFailed
 * Purpose:  issues one control finish message
 * Parameters: 
 * Returns: int
 ***********************************************************************/

int ContainerIssueControlFailed(Container *self, ControlFailed *control, unsigned ident)
{
  control->head.len = sizeof(ControlFinish);
  control->head.type = (unsigned)((ControlFailed *)(NULL))->tail + control->size;

  return ContainerIssueControl(self, (Control *)control, ident);
}

/***********************************************************************
 * Function: ContainerXContainee
 * Purpose:  receive and handle messages from simulater; in this version
 * the simulater is a thread within the process and this function just
 * executes the simulater function.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

void ContainerXContainee(void *parameter)
{
  XContainee *x = (XContainee *)parameter;

  SE_XThreadMakeAbortable();

  if ((x->error = SimulaterFunction(x)) != SUCCESS)
  {
    DEBUGF(("ContainerXContainee: SimulaterFunction failed [%X]", x->error));
    return;
  }

}

/***********************************************************************
 * Function: ContainerXContainer
 * Purpose:  receive and handle messages from controller
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

void ContainerXContainer(void *parameter)
{
  Container *self = (Container *)parameter;
  Message message;
  int okay;

  for (;;)
  {
    if ((okay = ContainerAcceptMessage(self, &message)) != SUCCESS)
    {
      DEBUGF(("ContainerXContainer: AcceptMessage failed [%X]", okay));
      break;
    }

    if (message.head.type == MESSAGE_CONTROL_FINISH)
    {
      self->state |= PROGRAM_FINISH;
      break;
    }

    if ((okay = ContainerHandleMessage(self, &message)) != SUCCESS)
    {
      DEBUGF(("ContainerXContainer: HandleMessage failed [%X]", okay));
      break;
    }
  }

  if (okay != SUCCESS)
  {
    self->state |= PROGRAM_FAILED;
    self->error = okay;
  }
}

/***********************************************************************
 * Function: ContainerAbortProgram
 * Purpose: aborts the program, so to speak
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ContainerAbortProgram(Container *self)
{
  int i, okay;

  for (i = 0; i < (int) self->n_containee; i++)
  {
    if ((okay = ContainerAbortSimulater(self, i)) != SUCCESS)
    {
      DEBUGF(("ContainerAbortSimulater failed [%X]", okay));
      return okay;
    }
    
    self->running--;
  }

  self->state |= PROGRAM_ABORTED;

  return SUCCESS;
}

/***********************************************************************
 * EOF
 ***********************************************************************/


