/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of controller entity
 * Authors:   Lyndon J. Clarke (LJC), Ian R. Johns (IRJ) * Revisions: 1998/08/04 LJC initial implementation,
 *            1998/09/03 IRJ
 *            1998/11/24 LJC
 *
 ***********************************************************************/

#include "engine.h"

#define AGGREGATE_RESTRICTED_USERDEFINED

/***********************************************************************
 * Function: ControllerFunction
 * Purpose:  Proxy program entry of primary controller process
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerFunction(Engine *engine, int argc, char *argv[])
{
  Controller self;
  int        okay;

  /*----------------------------------------
   * initialise the controller
   *----------------------------------------*/
  
  self.engine = engine;

  if ((okay = ControllerInitialise(&self, argc, argv)) != SUCCESS)
  {
    DEBUGF(("ControllerInitialise failed [0X%08X]", okay));
    return ControllerFailure(&self, okay);
  }

  /*----------------------------------------
   * execute the controller
   *----------------------------------------*/

  if ((okay = ControllerExecute(&self)) != SUCCESS)
  {
    DEBUGF(("ControllerExecute failed [0X%08X]", okay));
    return ControllerFailure(&self, okay);
  }

  /*----------------------------------------
   * finalise the controller
   *----------------------------------------*/

  if ((okay = ControllerFinalise(&self)) != SUCCESS)
  {
    DEBUGF(("ControllerFinalise failed [0X%08X]", okay));
    return ControllerFailure(&self, okay);
  }

  /*----------------------------------------
   * controller completed
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerInitialise
 * Purpose:  Initialise this instance of controller
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerInitialise(Controller *self, int argc, char *argv[])
{
  int okay;

  /*----------------------------------------
   * set proto none since we cannot send
   * raw or msg protocol on unconnected
   *----------------------------------------*/

   self->proto = PROTO_NONE;
 
  /*----------------------------------------
   * collect arguments
   *----------------------------------------*/

  if (argc != (1 + 3))
  {
    DEBUGF(("Incorrect number of arguments for controller [0X%08X]", argc));
    return SE_ERROR_CONTROLLER_ARGUMENTS;
  }

  if (strcmp(argv[1], "major") == 0)
  {
    self->rank = RANK_MAJOR;
  }
  else
  if (strcmp(argv[1], "minor") == 0)
  {
    self->rank = RANK_MINOR;
  }
  else
  {
    DEBUGF(("Invalid controller rank \"%s\"", argv[1]));
    return SE_ERROR_CONTROLLER_UNKNOWN_RANK;
  }

  self->kind = argv[2];
  self->port = argv[3];

  /*----------------------------------------
  * init ident
   *----------------------------------------*/

  self->ident = IDENT_NULL;

  /*----------------------------------------
   * init running
   *----------------------------------------*/
  
  self->running = 0;

  /*----------------------------------------
   * init program
   *----------------------------------------*/

  self->program.bytes  = (char *)NULL;
  self->program.n_byte = 0;

  self->clone.bytes  = (char *)NULL;
  self->clone.n_byte = 0;

  /*----------------------------------------
   * create lock
   *----------------------------------------*/

  if ((okay = SE_XMutexCreate(&self->lock)) != SUCCESS)
  {
    DEBUGF(("MutexCreate failed [0X%08X]", okay));
    return okay;
  }
  
  /*----------------------------------------
   * create timer
   *----------------------------------------*/

  if ((okay = SE_XClockCreate(&self->timer)) != SUCCESS)
  {
    DEBUGF(("ClockCreate failed [0X%08X]", okay));
    return okay;
  }

  /*----------------------------------------
   * initialise channels
   *----------------------------------------*/
    
  if ((okay = SE_XChannelStartup()) != SUCCESS)
  {
    DEBUGF(("ChannelStartup failed [0X%08X]", okay));
    return okay;
  }


  /*----------------------------------------
   * initialise RAC (only if Major)
   *----------------------------------------*/
#ifdef ENGINE_SPEAK_TO_RAC
  if (self->rank == RANK_MAJOR) {
	  if (SE_RACStartup() != 0) {
		printf("RAC Startup FAILED\n");
	  } else {
		printf("RAC Startup OK\n");
	  }
  }
#endif

  /*----------------------------------------
   * become remote to userface (if major) or
   * to controller (if minor)
   *----------------------------------------*/

  if ((okay = ListenerBecome(self->kind, self->port, &self->channel)) != SUCCESS)
  {
    DEBUGF(("ListenerBecome failed [0X%08X]", okay));
    return okay;
  }

  /*----------------------------------------
   * initialise complete
   *----------------------------------------*/


  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerExecute
 * Purpose:  Execute this instance of controller
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerExecute(Controller *self)
{
  int okay, dokay, neutral_tag;

  if (self->rank == RANK_MAJOR)
  {
    for (;;)
    {
      /*----------------------------------------
       * instance loops on commands from userface
       *----------------------------------------*/

      SE_INT tag;

      /*----------------------------------------
       * receive the tag, which is the command
       *----------------------------------------*/

      if ((okay = SE_XChannelRecv(&self->channel, &tag, sizeof(SE_INT))) != SUCCESS)
      {
        DEBUGF(("ControllerExecute: ChannelRecv failed [0X%08X]", okay));
        return okay;
      }
      
      SE_XDTIntToNative(&tag);

      /*----------------------------------------
       * tag value zero means ack then terminate
       *----------------------------------------*/

      if (tag == 0)
      {
        self->proto = PROTO_NONE;
      
        SE_XDTIntToNeutral(&tag);
      
        if ((okay = SE_XChannelSend(&self->channel, &tag, sizeof(SE_INT))) != SUCCESS)
        {
          DEBUGF(("ControllerExecute: ChannelSend failed [0X%08X]", okay));
          return okay;
        }

        SE_XDTIntToNative(&tag);
      
        break;
      }

      /*----------------------------------------
       * else initialise the program then ack
       *----------------------------------------*/

      if ((okay = ControllerInitialiseProgram(self)) != SUCCESS)
      {
        DEBUGF(("ControllerInitialiseProgram failed [0X%08X]", okay));

        self->proto = PROTO_NONE;
      
        SE_XDTIntToNeutral(&okay);
      
        if ((dokay = SE_XChannelSend(&self->channel, &okay, sizeof(SE_INT))) != SUCCESS)
        {
          DEBUGF(("ControllerExecute: ChannelSend failed [0X%08X]", dokay));
          return dokay;
        }

        SE_XDTIntToNative(&okay);

        continue;
      }

      tag = 0;
      
      self->proto = PROTO_NONE;

	  neutral_tag = tag;
	  SE_XDTIntToNeutral(&neutral_tag);
	  
      if ((okay = SE_XChannelSend(&self->channel, &neutral_tag, sizeof(SE_INT))) != SUCCESS)
      {
        DEBUGF(("ControllerExecute: ChannelSend failed [0X%08X]\n", okay));
        return okay;
      }

      //SE_XDTIntToNative(&neutral_tag); // unnecessary

      self->proto = PROTO_MSG;

      /*----------------------------------------
       * execute the program
       *----------------------------------------*/

      if ((okay = ControllerExecuteProgram(self)) != SUCCESS)
      {
         DEBUGF(("ControllerExecuteProgram failed [0X%08X]\n", okay));
         return okay;
      }

      /*----------------------------------------
       * finalise the program
       *----------------------------------------*/

      if ((okay = ControllerFinaliseProgram(self)) != SUCCESS)
      {
        DEBUGF(("ControllerFinaliseProgram failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }

  if (self->rank == RANK_MINOR)
  {
    /*----------------------------------------
     * first raw controller communication
     * <-> clock synchronise
     * --> ident of controller
     * --> program
     *----------------------------------------*/

    if ((okay = SynchroniseClient(&self->timer, &self->channel)) != SUCCESS)
    {
      DEBUGF(("SynchroniseClient failed [0X%08X]\n", okay));
      return okay;
    }

    if ((okay = SE_XChannelRecv(&self->channel, &self->ident, sizeof(unsigned))) != SUCCESS)
    {
      DEBUGF(("ChannelRecv failed [0X%08X]\n", okay));
      return okay;
    }
	SE_XDTIntToNative(&self->ident);

    /*----------------------------------------
     * initialise the program
     *----------------------------------------*/

    if ((okay = ControllerInitialiseProgram(self)) != SUCCESS)
    {
      DEBUGF(("ControllerInitialiseProgram failed [0X%08X]\n", okay));
      return okay;
    }

    /*----------------------------------------
     * execute the program
     *----------------------------------------*/

    if ((okay = ControllerExecuteProgram(self)) != SUCCESS)
    {
      DEBUGF(("ControllerExecuteProgram failed [0X%08X]\n", okay));
      return okay;
    }

    /*----------------------------------------
     * finalise the program
     *----------------------------------------*/

    if ((okay = ControllerFinaliseProgram(self)) != SUCCESS)
    {
      DEBUGF(("ControllerFinaliseProgram failed [0X%08X]\n", okay));
      return okay;
    }

    /*----------------------------------------
     * final raw controller communication
     * - of which there is none
     *----------------------------------------*/
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerFinalise
 * Purpose:  Finalise this instance of controller
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerFinalise(Controller *self)
{
  int okay;

  /*----------------------------------------
   * disconnect from userface (if major) or
   * from controller (if minor)
   *----------------------------------------*/

  if ((okay = SE_XChannelDisconnect(&self->channel)) != SUCCESS)
  {
    DEBUGF(("ChannelDisconnect failed [0X%08X]\n", okay));
    return okay;
  }

  if ((okay = SE_XChannelDelete(&self->channel)) != SUCCESS)
  {
    DEBUGF(("ChannelDelete failed [0X%08X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * finalise channels
   *----------------------------------------*/

  if ((okay = SE_XChannelCleanup()) != SUCCESS)
  {
    DEBUGF(("ChannelCleanup failed [0X%08X]\n", okay));
    return okay;
  }

  /*------------------------------
   * delete timer
   *------------------------------*/

  if ((okay = SE_XClockDelete(&self->timer)) != SUCCESS)
  {
    DEBUGF(("ClockDelete failed [0X%08X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * delete lock
   *----------------------------------------*/

  if ((okay = SE_XMutexDelete(&self->lock)) != SUCCESS)
  {
    DEBUGF(("MutexDelete failed [0X%08X]\n", okay));
    return okay;
  }
  
  /*----------------------------------------
   * finalise running
   *----------------------------------------*/

  self->running = 0;

  /*----------------------------------------
   * finalise program
   *----------------------------------------*/

  if (self->program.n_byte > 0)
  {
    (void) SE_XMemoryFree((void*)(&self->program.bytes));
  }

  self->program.n_byte = 0;

  if (self->clone.n_byte > 0)
  {
    (void) SE_XMemoryFree((void*)(&self->clone.bytes));
  }

  self->clone.n_byte = 0;

  /*----------------------------------------
   * finalise complete
   *----------------------------------------*/
  
  return SUCCESS;

}

/***********************************************************************
 * Function: ControllerFailure
 * Purpose:  forceful termination of controller
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerFailure(Controller *self, int code)
{
  PRINTF(("CONTROLLER FAILURE CODE 0X%08X (PROTOCOL %d)", code, self->proto));

  switch (self->proto)
  {
    case PROTO_NONE:
      break;
    case PROTO_RAW:
    {
      SE_XDTIntToNeutral(&code);
      (void) SE_XChannelSend(&self->channel, &code, sizeof(int));
      SE_XDTIntToNative(&code);
      break;
    }
    case PROTO_MSG:
    {
      Message message;

      /*----------------------------------------
       * issue failed message to userface
       *----------------------------------------*/

      IDENT_CLR(message.head.ident);
      IDENT_SET_SIMULATER(message.head.ident, IDENT_NULL);
      IDENT_SET_CONTAINER(message.head.ident, IDENT_NULL);
      IDENT_SET_CONTROLLER(message.head.ident, IDENT_NULL);
        
      message.head.len  = MESSAGE_HEAD_LIMIT + MESSAGE_BODY_LIMIT;
      message.head.type = MESSAGE_CONTROL_FAILED;

      message.pad1 = code;

      /*
       * sprintf(message.tail, "Program Error 0X%08X", code);
       * message.pad4 = 1 + strlen(message.tail);
       */

      message.pad4 = 0;

      message.head.len += message.pad4;

      (void) SE_XMutexClaim(&self->lock); //POOP HERE   
      (void) ControllerIssueMessage(self, &message, INDEX_NULL);
      (void) SE_XMutexRelease(&self->lock); //POOP HERE
 
      break;
    } 
  }

  return code;
}

/***********************************************************************
 * Function: ControllerCreateController
 * Purpose: create one minor controller
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerCreateController(Controller *self, unsigned index)
{

  /*----------------------------------------
   * major controller
   *----------------------------------------*/

  if (self->rank == RANK_MAJOR)
  {
    int      okay;
    unsigned host = self->controllees[index].host;
    char *transport, *portname, *hostname, *username, *password;
    SE_REFERENCE val;

    /*----------------------------------------
     * build engine arguments
     *----------------------------------------*/

    if ((okay = ProgramConfigurationMachineTransport(&self->program, host, &val)) != SUCCESS)
    {
      DEBUGF(("ControllerCreateController: ProgramConfigurationTransport failed [0X%08X]\n", okay));
      return okay;
    }

#ifdef WIN32
    if (*((SE_INT *)val.pvalue) == PROGRAM_TRANSPORT_SOCK)
    {
      transport = "sock";
    }
    else
    if (*((SE_INT *)val.pvalue) == PROGRAM_TRANSPORT_PIPE)
    {
      transport = "pipe";
    }
    else
    {
//      DEBUGF(("ControllerCreateController: Unknown transport [0X%08X]\n", SE_XDTIntToAligned(&alignfix,val.pvalue)));
      DEBUGF(("ControllerCreateController: Unknown transport [0X%08X]\n", *(SE_INT *)val.pvalue));
      return okay;
    }
#endif
#if defined(SOLARIS) || defined(LINUX) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
    transport = "sock";
    memcpy(val.pvalue,transport,4);
#endif      
      
    /*----------------------------------------
     * create remote process
     *----------------------------------------*/

    if ((okay = ProgramConfigurationMachinePortname(&self->program, host, &val)) != SUCCESS)
    {
      DEBUGF(("ControllerCreateController: ProgramConfigurationPortname failed [0X%08X]\n", okay));
      return okay;
    }

    portname = ((SE_STRING *)val.pvalue)->data;

    if ((okay = ProgramConfigurationMachineHostname(&self->program, host, &val)) != SUCCESS)
    {
      DEBUGF(("ControllerCreateController: ProgramConfigurationHostname failed [0X%08X]\n", okay));
      return okay;
    }

    hostname = ((SE_STRING *)val.pvalue)->data;

    if ((okay = ProgramConfigurationMachineUsername(&self->program, host, &val)) != SUCCESS)
    {
      DEBUGF(("ControllerCreateController: ProgramConfigurationUsername failed [0X%08X]\n", okay));
      return okay;
    }

    username = ((SE_STRING *)val.pvalue)->data;

    if ((okay = ProgramConfigurationMachinePassword(&self->program, host, &val)) != SUCCESS)
    {
      DEBUGF(("ControllerCreateController: ProgramConfigurationPassword failed [0X%08X]\n", okay));
      return okay;
    }

    password = ((SE_STRING *)val.pvalue)->data;

    if ((okay = ListenerCreate(transport, portname, hostname,
                               "controller minor", username, password,
                               &self->controllees[index].channel)) != SUCCESS)
    {
      DEBUGF(("ListenerCreate failed [0X%08X]\n", okay));
      return okay;
    }
  }

  /*----------------------------------------
   * minor controller
   *----------------------------------------*/

  if (self->rank == RANK_MINOR)
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }

  /*----------------------------------------
   * create complete
   *----------------------------------------*/
  
  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerInitialiseController
 * Purpose: initialise one minor controller
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerInitialiseController(Controller *self, unsigned index)
{

  /*----------------------------------------
   * major controller
   *----------------------------------------*/

  if (self->rank == RANK_MAJOR)
  {
    int okay, temp;
    unsigned n_index;

    /*----------------------------------------
     * first raw communication
     * clock synchronise
     * <- identifier
     * <- program
     * -> status
     * -> number of children
     *----------------------------------------*/

    if ((okay = SynchroniseServer(&self->timer, &self->controllees[index].channel)) != SUCCESS)
    {
      DEBUGF(("SynchroniseServer failed [0X%08X]\n", okay));
      return okay;
    }
   
    n_index = index;
    SE_XDTIntToNeutral(&n_index);
    if ((okay = SE_XChannelSend(&self->controllees[index].channel, &n_index, sizeof(unsigned))) != SUCCESS)
    {
      DEBUGF(("ChannelSend failed [0X%08X]\n", okay));
      return okay;
    }
    //SE_XDTIntToNative(&n_index);  //unnecessary

    if ((okay = ProgramIssue(&self->clone, &self->controllees[index].channel)) != SUCCESS)
    {
      DEBUGF(("ProgramIssue failed [0X%08X]\n", okay));
      return okay;
    }

    if ((okay = SE_XChannelRecv(&self->controllees[index].channel, &temp, sizeof(int))) != SUCCESS)
    {
      DEBUGF(("ChannelRecv failed [0X%08X]\n", okay));
      return okay;
    }
    //@@
    SE_XDTIntToNative(&temp);

    if (temp != SUCCESS)
    {
      return temp;
    }

    if ((okay = SE_XChannelRecv(&self->controllees[index].channel, 
                            &self->controllees[index].children,
                            sizeof(unsigned))) != SUCCESS)
    {
      DEBUGF(("ChannelRecv failed [0X%08X]\n", okay));
      return okay;
    }
    //@@
    SE_XDTIntToNative(&self->controllees[index].children);
    
  }

  /*----------------------------------------
   * minor controller
   *----------------------------------------*/

  if (self->rank == RANK_MINOR)
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }

  /*----------------------------------------
   * initialise complete
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerFinaliseController
 * Purpose: finalise one minor controller
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerFinaliseController(Controller *self, unsigned index)
{

  /*----------------------------------------
   * major controller
   *----------------------------------------*/

  if (self->rank == RANK_MAJOR)
  {
    /*----------------------------------------
     * final raw communication
     * of which there is none
     *----------------------------------------*/
  }
      
  /*----------------------------------------
   * minor controller
   *----------------------------------------*/

  if (self->rank == RANK_MINOR)
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }

  /*----------------------------------------
   * finalise complete
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerDeleteController
 * Purpose: delete one minor controller
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerDeleteController(Controller *self, unsigned index)
{

  /*----------------------------------------
   * major controller
   *----------------------------------------*/

  if (self->rank == RANK_MAJOR)
  {
    int okay;

    /*----------------------------------------
     * disconnect channel
     *----------------------------------------*/

    if ((okay = SE_XChannelDisconnect(&self->controllees[index].channel)) != SUCCESS)
    {
      DEBUGF(("ChannelDisconnect failed [0X%08X]\n", okay));
      return okay;
    }

    /*----------------------------------------
     * delete channel
     *----------------------------------------*/

    if ((okay = SE_XChannelDelete(&self->controllees[index].channel)) != SUCCESS)
    {
      DEBUGF(("ChannelDelete failed [0X%08X]\n", okay));
      return okay;
    }

    /*----------------------------------------
     * clr controllee controller
     *----------------------------------------*/

    self->controllees[index].controller = (Controller *)NULL;

  }

  /*----------------------------------------
   * minor controller
   *----------------------------------------*/

  if (self->rank == RANK_MINOR)
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }

  /*----------------------------------------
   * delete complete
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerInitialiseProgram
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerInitialiseProgram(Controller *self)
{
  int i, j, k, l, m, okay, n_buffer, temp, alignfix;
  SE_INT n_host;
  SE_REFERENCE val;
  
  /*----------------------------------------
   * init state, error
   *----------------------------------------*/
  
  self->state = 0;
  self->error = 0;

  /*----------------------------------------
   * accept program
   *----------------------------------------*/

  if ((okay = ProgramAccept(&self->program, &self->channel)) != SUCCESS)
  {
    DEBUGF(("ProgramAccept failed [0X%08X]\n", okay));
    return okay;
  }

  self->proto = PROTO_RAW;

  if (self->rank == RANK_MAJOR)
  {
    /*----------------------------------------
     * clone program
     *----------------------------------------*/

    if ((okay = ProgramClone(&self->program, &self->clone)) != SUCCESS)
    {
      DEBUGF(("ProgramClone failed [0X%08X]\n", okay));
      return okay;
    }
  }

  /*----------------------------------------
   * convert program
   *----------------------------------------*/

  if ((okay = ProgramConvert(&self->program,self->engine)) != SUCCESS)
  {
    DEBUGF(("ProgramConvert failed [0X%08X]\n", okay));
    return okay;
  }

  if (self->rank == RANK_MINOR)
  {
    /*----------------------------------------
     * scratch program
     *----------------------------------------*/

    if ((okay = ProgramScratch(&self->program, &self->clone)) != SUCCESS)
    {
      DEBUGF(("ProgramScratch failed [0X%08X]\n", okay));
      return okay;
    }
  }

  /*----------------------------------------
   * compute per0..2
   *----------------------------------------*/

  /* find how many simulaters are needed */
  if ((okay = ProgramConfigurationAgents(&self->program, &val)) != SUCCESS)
  {
    DEBUGF(("ProgramConfigurationAgents failed [0X%08X]\n", okay));
    return okay;
  }

  l = SE_XDTIntToAligned(&alignfix,val.pvalue); /* l now number simulaters needed */
//  l = *((SE_INT *)val.pvalue); /* l now number simulaters needed */

  /* find simulaters per container maximum */
  if ((okay = ProgramConfigurationSimulaters(&self->program, &val)) != SUCCESS)
  {
    DEBUGF(("ProgramConfigurationSimulaters failed [0X%08X]\n", okay));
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
    DEBUGF(("ProgramConfigurationMachines failed [0X%08X]\n", okay));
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
    DEBUGF(("ProgramControlBits failed [0X%08X]\n", okay));
    return okay;
  }

  self->cntrl = SE_XDTIntToAligned(&alignfix,val.pvalue);
//  self->cntrl = *(SE_INT *)val.pvalue;

  /*----------------------------------------
   * alloc, init controllees
   *----------------------------------------*/

  if (self->rank == RANK_MAJOR)
  {
    self->n_controllee = self->per0; /* number of machine contoller */
  }
  else /* (self->rank == RANK_MINOR) */
  {
	SE_REFERENCE sref;
	SE_XLONG alignfix;
	int users, containers, remainder;
	//
	// @@PLACEMENT
	// per stuff no longer has any meaning since users are placed
	//

	ProgramConfigurationMachineUserlimit(&self->program,self->ident,&sref);
	users = SE_XDTIntToAligned((SE_XINT*)&alignfix,sref.pvalue);
	containers = users / m;
	remainder = users % m;

	if (remainder > 0) 
	{
		containers++;
	}

	self->per1 = containers;
#ifdef _DEBUG
    printf("Changing per1 to mean number of containers %d for this machine %d\n",self->per1,self->ident);
#endif

    self->n_controllee = self->per1; /* number of local container */
  }

  if ((okay = SE_XMemoryAlloc(sizeof(XControllee) * self->n_controllee, (void*)(&self->controllees))) != SUCCESS)
  {
    DEBUGF(("Out of memory, failed to alloc for controllees\n"));
    return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
  }
    
  for (i = 0; i < (int) self->n_controllee; i++)
  {
    self->controllees[i].controller = (Controller *)NULL; /* why doing this ... */
  }

  if (self->rank == RANK_MAJOR)
  {
    /*----------------------------------------
     * create, initialise minor controllers
     *----------------------------------------*/

    n_host = self->per0;

    for (i = 0; i < (int)n_host; i++)
    { 
      /*----------------------------------------
       * allocate controllee to host
       *----------------------------------------*/
     
      self->controllees[i].host = i;
      
      if ((okay = ControllerCreateController(self, i)) != SUCCESS)
      {
        DEBUGF(("ControllerCreateController failed [0X%08X]\n", okay));
        return okay;
      }

      if ((okay = ControllerInitialiseController(self, i)) != SUCCESS)
      {
        DEBUGF(("ControllerInitialiseController failed [0X%08X]\n", okay));
        return okay;
      }

     /*----------------------------------------
      * set controllee controller
      *----------------------------------------*/

      self->controllees[i].controller = self;
      self->controllees[i].error = SUCCESS;

    }

#ifdef _DEBUG
printf("Controller %d about to allocate and sort out clusters\n",self->rank);
#endif

    if ((okay = ProgramConfigurationClusters(&self->program, &val)) != SUCCESS)
    {
      DEBUGF(("ProgramConfigurationClusters failed [0X%08X]\n", okay));
      return okay;
	}
	self->clusters.size = SE_XDTIntToAligned(&alignfix,val.pvalue);

#ifdef _DEBUG
printf("allocating memory for %d clusters\n",self->clusters.size);
#endif
    if ((okay = SE_XMemoryAlloc(sizeof(ClusterItem) * self->clusters.size, (void*)(&self->clusters.cluster))) != SUCCESS)
	{
      DEBUGF(("Out of memory, failed to alloc for clusters\n"));
      return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
	}

	for (i = 0; (unsigned)i < self->clusters.size; i++) 
	{
#ifdef _DEBUG
printf("setting up cluster %d\n",i);
#endif
        if ((okay = ProgramConfigurationClustersHosts(&self->program, i, &val)) != SUCCESS)
		{
          DEBUGF(("ProgramConfigurationClusters failed [0X%08X]\n", okay));
          return okay;
		}
	    self->clusters.cluster[i].n_host = SE_XDTIntToAligned(&alignfix,val.pvalue);

#ifdef _DEBUG
printf("\tallocating memory for %d hosts\n",self->clusters.cluster[i].n_host);
#endif
        if ((okay = SE_XMemoryAlloc(sizeof(SE_INT) * self->clusters.cluster[i].n_host, (void*)(&self->clusters.cluster[i].hosts))) != SUCCESS)
		{
          DEBUGF(("Out of memory, failed to alloc for cluster hosts\n"));
          return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
		}

		for (j = 0; (unsigned)j < self->clusters.cluster[i].n_host; j++)
		{
          if ((okay = ProgramConfigurationClustersHost(&self->program, i, j, &val)) != SUCCESS)
		  {
            DEBUGF(("ProgramConfigurationClusters failed [0X%08X]\n", okay));
            return okay;
		  }
	      self->clusters.cluster[i].hosts[j] = SE_XDTIntToAligned(&alignfix,val.pvalue);
#ifdef _DEBUG
printf("\tsetting up host %d, set to %d\n",j,self->clusters.cluster[i].hosts[j]);
#endif
		}
	}



  }
  else /* (self->rank == RANK_MINOR) */
  {
    /*----------------------------------------
     * next raw controller communication
	 * <- success (status)
     * <- number of containers can create (number of children)
     *----------------------------------------*/

    temp = SUCCESS;

    SE_XDTIntToNeutral(&temp);

    if ((okay = SE_XChannelSend(&self->channel, &temp, sizeof(int))) != SUCCESS)
    {
      DEBUGF(("ChannelSend failed [0X%08X]\n", okay));
      return okay;
    }
    
    SE_XDTIntToNative(&temp);

    SE_XDTIntToNeutral(&self->n_controllee);
    if ((okay = SE_XChannelSend(&self->channel, &self->n_controllee, sizeof(unsigned))) != SUCCESS)
    {
      DEBUGF(("ChannelSend failed [0X%08X]\n", okay));
      return okay;
    }
    SE_XDTIntToNative(&self->n_controllee);
  }

  /*----------------------------------------
   * alloc, init object table
   *----------------------------------------*/

  if ((okay = ProgramConfigurationObjects(&self->program, &val)) != SUCCESS)
  {
    DEBUGF(("ProgramResourceObject failed [0X%08X]\n", okay));
    return okay;
  }

  self->objects.size = SE_XDTIntToAligned(&alignfix,val.pvalue);
//  self->objects.size = *((SE_INT *)val.pvalue);

  if ((okay = SE_XMemoryAlloc(self->objects.size * sizeof(ObjectItem), (void*)(&self->objects.object))) != SUCCESS)
  {
    DEBUGF(("Out of memory, failed to alloc for objects\n"));
    return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
  }

  self->objects.used = 0;

  for (i = 0; i < (int) self->objects.size; i++)
  {
    self->objects.object[i].index = INDEX_NULL;
  }

  /*----------------------------------------
   * alloc, init spawn table
   *----------------------------------------*/
  if ((okay = ProgramConfigurationSpawns(&self->program, &val)) != SUCCESS)
  {
    DEBUGF(("ProgramResourceSpawn failed [0X%08X]\n", okay));
    return okay;
  }

  self->spawns.size = SE_XDTIntToAligned(&alignfix,val.pvalue);
//  self->spawns.size = *((SE_INT *)val.pvalue);

  if ((okay = SE_XMemoryAlloc(self->spawns.size * sizeof(SpawnItem), (void*)(&self->spawns.spawn))) != SUCCESS)
  {
    DEBUGF(("Out of memory, failed to alloc for spawns\n"));
    return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
  }

  self->spawns.free = INDEX_NULL;
  self->spawns.used = 0;
    
  for (i = 0; i < (int) self->spawns.size; i++)
  {
    self->spawns.spawn[i].object = INDEX_NULL;
    self->spawns.spawn[i].link  = self->spawns.free;
    self->spawns.free              = i;
  }

  /*----------------------------------------
   * alloc, init agent table
   *----------------------------------------*/

  if ((okay = ProgramConfigurationAgents(&self->program, &val)) != SUCCESS)
  {
    DEBUGF(("ProgramConfigurationAgents failed [0X%08X]\n", okay));
    return okay;
  }

  self->agents.size = SE_XDTIntToAligned(&alignfix,val.pvalue);
//  self->agents.size = *(SE_INT *)val.pvalue;

  if ((okay = SE_XMemoryAlloc(self->agents.size * sizeof(AgentItem), (void*)(&self->agents.agent))) != SUCCESS)
  {
    DEBUGF(("Out of memory, failed to alloc for agents\n"));
    return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
  }

  self->agents.free = INDEX_NULL;
  
  for (i = 0; i < (int) self->agents.size; i++)
  {
    self->agents.agent[i].object = INDEX_NULL;
    self->agents.agent[i].link  = self->agents.free;
    self->agents.free           = i;
  }

  /*----------------------------------------
   * alloc, init semaphore table
   *----------------------------------------*/

  if ((okay = ProgramConfigurationSemaphores(&self->program, &val)) != SUCCESS)
  {
    DEBUGF(("ProgramResourceSemaphore failed [0X%08X]\n", okay));
    return okay;
  }

  self->semaphores.size = SE_XDTIntToAligned(&alignfix,val.pvalue);
//  self->semaphores.size = *((SE_INT *)val.pvalue);

  self->semaphores.free = INDEX_NULL;
  self->semaphores.used = 0;
  
  self->semaphores.semaphore = (SemaphoreItem *)NULL;

  if (self->semaphores.size > 0)
  {
    if ((okay = SE_XMemoryAlloc(self->semaphores.size * sizeof(SemaphoreItem), (void*)(&self->semaphores.semaphore))) != SUCCESS)
    {
      DEBUGF(("Out of memory, failed to alloc for semaphores\n"));
      return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
    }

    for (i = 0; i < (int) self->semaphores.size; i++)
    {
      self->semaphores.semaphore[i].object = INDEX_NULL;

      self->semaphores.semaphore[i].n_attacher = 0;
      self->semaphores.semaphore[i].attachers  = (unsigned *)NULL; 

      if (self->rank == RANK_MAJOR)
      {
	self->semaphores.semaphore[i].n_attacher = self->n_controllee;

        if ((okay = SE_XMemoryAlloc(self->semaphores.semaphore[i].n_attacher * sizeof(unsigned), (void*)(&self->semaphores.semaphore[i].attachers))) != SUCCESS)
	{
          DEBUGF(("Out of memory, failed to alloc for semaphore attachers\n"));
          return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
        }
      }

      self->semaphores.semaphore[i].n_dist = 0;
      self->semaphores.semaphore[i].dists = (Queue *)NULL;

      if (self->rank == RANK_MAJOR)
      {
	if ((self->cntrl & PROGRAM_SEMAPHORE_DISTRIBUTE) == PROGRAM_SEMAPHORE_DISTRIBUTE)
	{
	  if (self->per0 > 1)
	  {
	    self->semaphores.semaphore[i].n_dist = self->n_controllee;

	    if ((okay = SE_XMemoryAlloc(self->semaphores.semaphore[i].n_dist * sizeof(Queue), (void*)(&self->semaphores.semaphore[i].dists))) != SUCCESS)
	    {
	      DEBUGF(("Out of memory, failed to alloc for semaphore dist\n"));
	      return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
	    }
	  }
	}
      }

      self->semaphores.semaphore[i].link  = self->semaphores.free;
      self->semaphores.free               = i;
    }
  }
    
  /*----------------------------------------
   * alloc, init variable table
   *----------------------------------------*/

  if ((okay = ProgramConfigurationVariables(&self->program, &val)) != SUCCESS)
  {
    DEBUGF(("ProgramResourceVariable failed [0X%08X]\n", okay));
    return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
  }

  self->variables.size = SE_XDTIntToAligned(&alignfix,val.pvalue);
//  self->variables.size = *((SE_INT *)val.pvalue);

  self->variables.free = INDEX_NULL;
  self->variables.used = 0;

  self->variables.variable = (VariableItem *)NULL;
    
  if (self->variables.size > 0)
  {
    if ((okay = SE_XMemoryAlloc(self->variables.size * sizeof(VariableItem), (void*)(&self->variables.variable))) != SUCCESS)
    {
      DEBUGF(("Out of memory, failed to alloc for variables\n"));
      return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
    }
    
    for (i = 0; i < (int) self->variables.size; i++)
    {
      self->variables.variable[i].object = INDEX_NULL;

      self->variables.variable[i].n_attacher = 0;
      self->variables.variable[i].attachers  = (unsigned *)NULL;

      if (self->rank == RANK_MAJOR)
      {
        self->variables.variable[i].n_attacher = self->n_controllee;
        
        if ((okay = SE_XMemoryAlloc(self->variables.variable[i].n_attacher * sizeof(unsigned), (void*)(&self->variables.variable[i].attachers))) != SUCCESS)
        {
          DEBUGF(("Out of memory, failed to alloc for variable attachers\n"));
          return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
        }
      }

      self->variables.variable[i].link  = self->variables.free;
      self->variables.free              = i;
    }
  }

  /*----------------------------------------
   * alloc, init string table
   *----------------------------------------*/

  if ((okay = ProgramConfigurationStrings(&self->program, &val)) != SUCCESS)
  {
    DEBUGF(("ProgramResourceString failed [0X%08X]\n", okay));
    return okay;
  }

  self->strings.size = SE_XDTIntToAligned(&alignfix,val.pvalue);
//  self->strings.size = *((SE_INT *)val.pvalue);


  self->strings.free = INDEX_NULL;
  self->strings.used = 0;

  self->strings.string = (StringItem *)NULL;
  
  if (self->strings.size > 0)
  {
    if ((okay = SE_XMemoryAlloc(self->strings.size * sizeof(StringItem), (void*)(&self->strings.string))) != SUCCESS)
    {
      DEBUGF(("Out of memory, failed to alloc for strings\n"));
      return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
    }
    
    for (i = 0; i < (int) self->strings.size; i++)
    {
      self->strings.string[i].variable = INDEX_NULL;
      self->strings.string[i].link     = self->strings.free;
      self->strings.free               = i;
    }
  }


  if (self->rank == RANK_MAJOR)
  {
	int tmp;

    /*----------------------------------------
     * alloc controller table
     *----------------------------------------*/

    self->controllers.size = self->n_controllee;

    if ((okay = SE_XMemoryAlloc(self->controllers.size * sizeof(ControllerItem), (void*)(&self->controllers.controller))) != SUCCESS)    
    {
      DEBUGF(("Out of memory, failed to alloc for controllers\n"));
      return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
    }

    /*----------------------------------------
     * init controller table
     *----------------------------------------*/

    self->controllers.used = 0;
    
    for (i = 0; i < (int) self->controllers.size; i++)
    {
      self->controllers.controller[i].index       = INDEX_NULL;
      self->controllers.controller[i].n_container = 0;
      self->controllers.controller[i].containers  = (unsigned *)NULL;
      self->controllers.controller[i].idle        = INDEX_NULL;
      self->controllers.controller[i].foreground  = INDEX_NULL;
    }

    /*----------------------------------------
     * place controllers
     *----------------------------------------*/

    for (i = 0; i < (int) self->controllers.size; i++)
    {
      if (self->controllees[i].controller)
      {
		self->controllers.controller[i].index       = i;
        self->controllers.controller[i].n_container = self->controllees[i].children;

#ifdef _DEBUG
printf("Controller %d allocated %d containers\n",i,self->controllers.controller[i].n_container);
#endif

        self->controllers.used++;

        if ((okay = SE_XMemoryAlloc(self->controllers.controller[i].n_container * sizeof(int), (void*)(&self->controllers.controller[i].containers))) != SUCCESS)
        {
          DEBUGF(("Out of memory, failed to alloc for containers\n"));
          return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
        }//end if
      }//end if

      self->controllers.controller[i].running = 0;
    }//end for

    /*----------------------------------------
     * alloc container table
     *----------------------------------------*/

    self->containers.size = 0;
    
    for (i = 0; i < (int) self->controllers.size; i++)
    {
      if (self->controllers.controller[i].index != INDEX_NULL)
      {
        self->containers.size += self->controllers.controller[i].n_container;
      }
    }

    if ((okay = SE_XMemoryAlloc(self->containers.size * sizeof(ContainerItem), (void*)(&self->containers.container))) != SUCCESS)
    {
      DEBUGF(("Out of memory, failed to alloc actual containers\n"));
      return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
    }

    /*----------------------------------------
     * init container table
     *----------------------------------------*/
    
    self->containers.used = 0;
    
    for (i = 0; i < (int) self->containers.size; i++)
    {
      self->containers.container[i].index       = INDEX_NULL;
      self->containers.container[i].n_simulater = 0;
      self->containers.container[i].simulaters  = (int *)NULL;
    }

    /*----------------------------------------
     * place, create, initialise containers
     *----------------------------------------*/

	//
	// We're going to use this to keep track of which container we're using.
	//
	// Each controller should have the right amount of containers allocated by now...
	//
	tmp = 0;

    for (k = 0; k < (int) self->controllers.size; k++)
	{
		SE_REFERENCE sref;
		SE_XLONG alignfix;
		int a_users = 0;// allocated users
		int ulimit = 0; // users to be allocated for this controller / host
						// tmp == container index

		ProgramConfigurationMachineUserlimit(&self->program,k,&sref);
		ulimit = SE_XDTIntToAligned((SE_XINT*)&alignfix,sref.pvalue);		

		while (a_users < ulimit)
		{
		  int usermax = 0;

          self->containers.container[tmp].controller = k;
          self->containers.container[tmp].index      = self->controllers.controller[k].running++;
          self->containers.container[tmp].running    = 0;

		  // tell the container how many users are still needed
          usermax = ulimit - a_users;

          self->containers.used++;

          self->controllers.controller[k].containers[self->containers.container[tmp].index] = tmp;

#ifdef _DEBUG
printf("creating container...\n");          
#endif
          if ((okay = ControllerCreateContainer(self, tmp)) != SUCCESS)
          {
            DEBUGF(("ControllerCreateContainer failed [0X%08X]\n", okay));
            return okay;
          }       

#ifdef _DEBUG
printf("initialising container...\n");          
#endif
		  
          if ((okay = ControllerInitialiseContainer(self, tmp)) != SUCCESS)
          {
            DEBUGF(("ControllerInitialiseContainer failed [0X%08X]\n", okay));
            return okay;
          }       
    
#ifdef _DEBUG
printf("Container said it allocated %d users\n",self->containers.container[tmp].n_simulater);
#endif

          if ((okay = SE_XMemoryAlloc(self->containers.container[tmp].n_simulater * sizeof(unsigned), (void*)(&self->containers.container[tmp].simulaters))) != SUCCESS)
          {
            DEBUGF(("Out of memory, failed to alloc for container simulaters\n"));
            return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
          }

		  // add number of simulaters this container can hold to the allocated user count
		  a_users += self->containers.container[tmp].n_simulater;

		  // next container index
		  tmp++;

#ifdef _DEBUG
printf("controller %d: allocated users %d, req users %d, container index %d\n",k,a_users,ulimit,tmp);
#endif

		}//end while
	}//end for

	
//    for (k = self->controllers.size, j = 0, i = 0; /**/; i++)
/*    {
      if (j < (int) self->agents.size)
      {
        // we need more simulaters 
        if (i < (int) self->containers.size)
        {
          do
          {
            k = (k + 1) % self->controllers.size;
          }
          while ((self->controllers.controller[k].index == INDEX_NULL) || (! (self->controllers.controller[k].running < self->controllers.controller[k].n_container)));

          self->containers.container[i].controller = k;
          self->containers.container[i].index      = self->controllers.controller[k].running++;
          self->containers.container[i].running    = 0;

          self->containers.used++;

          self->controllers.controller[k].containers[self->containers.container[i].index] = i;

		 printf("in the beginning the value was %d\n",self->containers.container[i].n_simulater);
          
          if ((okay = ControllerCreateContainer(self, i)) != SUCCESS)
          {
            DEBUGF(("ControllerCreateContainer failed [0X%08X]\n", okay));
            return okay;
          }       
    
          if ((okay = ControllerInitialiseContainer(self, i)) != SUCCESS)
          {
            DEBUGF(("ControllerInitialiseContainer failed [0X%08X]\n", okay));
            return okay;
          }       
    
          if ((okay = SE_XMemoryAlloc(self->containers.container[i].n_simulater * sizeof(unsigned), (void*)(&self->containers.container[i].simulaters))) != SUCCESS)
          {
            DEBUGF(("Out of memory, failed to alloc for container simulaters\n"));
            return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
          }

printf("j had %d added to it, this is probably the number of simulaters in a container\n",self->containers.container[i].n_simulater);
          j += self->containers.container[i].n_simulater;
        }
        else
        {
          // we dont have enuf containers
          DEBUGF(("Out of containers (%d)\n", self->containers.size));
          return SE_ERROR_CONTROLLER_EXHAUSTED_CONTAINERS;
        }
      }
      else
      {
        // we have enuf simulaters 
        break;
      }
    }//end for
*/

    /*----------------------------------------
     * alloc simulater table     
     *----------------------------------------*/
        
    self->simulaters.size = 0;

    for (i = 0; i < (int) self->containers.size; i++)
    {
      if (self->containers.container[i].index != INDEX_NULL)
      {
        self->simulaters.size += self->containers.container[i].n_simulater;
      }
    }
        
    if ((okay = SE_XMemoryAlloc(self->simulaters.size * sizeof(SimulaterItem), (void*)(&self->simulaters.simulater))) != SUCCESS)
    {
      DEBUGF(("Out of memory, failed to alloc for simulaters size\n"));
      return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
    }

    /*----------------------------------------
     * init simulater table
     *----------------------------------------*/

    self->simulaters.used = 0;

    for (i = 0; i < (int) self->simulaters.size; i++)
    {
      self->simulaters.simulater[i].index = INDEX_NULL;
    }

    /*----------------------------------------
     * place simulaters
     *----------------------------------------*/

    for (k = self->containers.size, j = 0, i = 0; i < (int) self->simulaters.size; i++)
    {
      do
      {
        k = (k + 1) % self->containers.size;
      }
      while ((self->containers.container[k].index == INDEX_NULL) || (! (self->containers.container[k].running < self->containers.container[k].n_simulater)));
    
      self->simulaters.simulater[i].container = k;
      self->simulaters.simulater[i].index     = self->containers.container[k].running++;

      self->simulaters.used++;
      
      self->containers.container[k].simulaters[self->simulaters.simulater[i].index] = i;
      
    }
   
    /*----------------------------------------
     * set up all simulater idle lists
     *----------------------------------------*/

    for (i = 0; i < (int) self->simulaters.size; i++)
    {  
      int host = self->containers.container[self->simulaters.simulater[i].container].controller;
    
      self->simulaters.simulater[i].link = self->controllers.controller[host].idle;
      self->controllers.controller[host].idle = i;
#ifdef _DEBUG
 printf("host %d allocated %d idle simulaters,  ssize=%d\n",host,i,self->simulaters.size);
#endif
    }

    /*----------------------------------------
     * initialise next, queue, ...
     *----------------------------------------*/

    self->next  = 0;
    self->frnt  = INDEX_NULL;
    self->back  = INDEX_NULL;
    self->root  = INDEX_NULL;

    /*----------------------------------------
     * release minor controllers, hacky stuff
     *----------------------------------------*/
    
    for (i = 0; i < (int) self->n_controllee; i++)
    {
      int temp = INDEX_NULL;
      
      if (self->controllees[i].controller)
      {
        SE_XDTIntToNeutral(&temp);
        if ((okay = SE_XChannelSend(&self->controllees[i].channel, &temp, sizeof(int))) != SUCCESS)
        {
          DEBUGF(("ChannelSend failed [0X%08X]\n", okay));
          return okay;
        }
        SE_XDTIntToNative(&temp);
      }
    }
  }
  else /* (self->rank == RANK_MINOR) */
  {

    /*----------------------------------------
     * init empty controller table, for now
     *----------------------------------------*/

    self->controllers.size       = 0;
    self->controllers.controller = (ControllerItem *)NULL;

    /*----------------------------------------
     * alloc, init container table
     *----------------------------------------*/

    self->containers.size = self->per1;

    self->containers.used = 0;

    self->containers.container = (ContainerItem *)NULL;

    if ((okay = SE_XMemoryAlloc(self->containers.size * sizeof(ContainerItem), (void*)(&self->containers.container))) != SUCCESS)
    {
      DEBUGF(("Out of memory, minor failed to alloc for containers\n"));
      return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
    }

    for (i = 0; i < (int) self->containers.size; i++)
    {
      self->containers.container[i].index       = INDEX_NULL;
      self->containers.container[i].n_simulater = 0;
      self->containers.container[i].simulaters  = (int *)NULL;
    }

    /*----------------------------------------
     * containers as instructed by controller
     *----------------------------------------*/

    for (;;)
    {
      unsigned index;
	  //unsigned usermax;
      
      /*----------------------------------------
       * recv container create
       *----------------------------------------*/

      if ((okay = SE_XChannelRecv(&self->channel, &index, sizeof(unsigned))) != SUCCESS)
      {
        DEBUGF(("ChannelRecv failed [0X%08X]\n", okay));
        return okay;
      }

	  SE_XDTIntToNative(&index);

//@PLACEMENT
//printf("Minor controller receiving number of simulaters left\n");
//      if ((okay = SE_XChannelRecv(&self->channel, &usermax, sizeof(unsigned))) != SUCCESS)
//      {
//        DEBUGF(("ChannelRecv failed [0X%08X]\n", okay));
//        return okay;
//      }
//
//      SE_XDTIntToNative(&usermax);
//
//	  printf("Minor controller just received %d %08X\n",usermax,usermax);
      
      self->proto = PROTO_RAW;

      /*----------------------------------------
       * finish if index NULL
       *----------------------------------------*/

      if (index == INDEX_NULL)
      {
        break;
      }

      /*----------------------------------------
       * create, initialise container
       *----------------------------------------*/

      if ((okay = ControllerCreateContainer(self, index)) != SUCCESS)
      {
        DEBUGF(("ControllerCreateContainer failed [0X%08X]\n", okay));
        return okay;
      }

      if ((okay = ControllerInitialiseContainer(self, index)) != SUCCESS)
      {
        DEBUGF(("ControllerInitialiseContainer failed [0X%08X]\n", okay));
        return okay;
      }

#ifdef _DEBUG
	  printf("Minor controller finished initialising container\n");
#endif

      self->controllees[index].controller = self;
      self->controllees[index].error = SUCCESS;
      
      /*----------------------------------------
       * send number of simulaters
       *----------------------------------------*/

      self->proto = PROTO_NONE;

      temp = SUCCESS;

      SE_XDTIntToNeutral(&temp);
    
      if ((okay = SE_XChannelSend(&self->channel, &temp, sizeof(int))) != SUCCESS)
      {
        DEBUGF(("ChannelSend failed [0X%08X]\n", okay));
        return okay;
      }
      
      SE_XDTIntToNative(&temp);

#ifdef _DEBUG
	  printf("Minor controller sending back %d\n",self->controllees[index].children);
#endif

      SE_XDTIntToNeutral(&self->controllees[index].children);

      if ((okay = SE_XChannelSend(&self->channel, &self->controllees[index].children, sizeof(unsigned))) != SUCCESS)
      {
        DEBUGF(("ChannelSend failed [0X%08X]\n", okay));
        return okay;
      }
      
      SE_XDTIntToNative(&self->controllees[index].children);

      /*----------------------------------------
       * set container table item
       *----------------------------------------*/

      self->containers.container[index].index       = index;
      self->containers.container[index].running     = 0;
      self->containers.container[index].n_simulater = self->controllees[index].children;

      if ((okay = SE_XMemoryAlloc(self->containers.container[index].n_simulater * sizeof(unsigned), (void*)(&self->containers.container[index].simulaters))) != SUCCESS)
      {
        DEBUGF(("Out of memory, minor failed to alloc for container\n"));
        return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
      }

      self->containers.used++;
    }
                
    self->proto = PROTO_MSG;

    /*----------------------------------------
     * alloc, init simulater table       
     *----------------------------------------*/
        
    self->simulaters.size = 0;

    for (i = 0; i < (int) self->containers.size; i++)
    {
      if (self->containers.container[i].index != INDEX_NULL)
      {
        self->simulaters.size += self->containers.container[i].n_simulater;
      }
    }
        
    self->simulaters.used = 0;

    if ((okay = SE_XMemoryAlloc(self->simulaters.size * sizeof(SimulaterItem), (void*)(&self->simulaters.simulater))) != SUCCESS)
    {
      DEBUGF(("Out of memory, minor failed to alloc for simulaters\n"));
      return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
    }

    /*----------------------------------------
     * place simulaters
     *----------------------------------------*/

#ifdef _DEBUG
    printf("Minor controller placing simulaters\n");
#endif

    for (k = self->containers.size, j = 0, i = 0; i < (int) self->simulaters.size; i++)
    {
      do
      {
        k = (k + 1) % self->containers.size;
      }
      while ((self->containers.container[k].index == INDEX_NULL) || (! (self->containers.container[k].running < self->containers.container[k].n_simulater)));
    
      self->simulaters.simulater[i].container = k;
      self->simulaters.simulater[i].index     = self->containers.container[k].running++;

      self->simulaters.used++;
      
      self->containers.container[k].simulaters[self->simulaters.simulater[i].index] = i;
    }
  }/* end MAJOR / MINOR split */


  /*----------------------------------------
   * initialise trace
   *----------------------------------------*/

  if ((okay = ControllerProfileInitialise(self)) != SUCCESS)
  {
    DEBUGF(("ControllerProfileInitialise failed [0X%08X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * calculate number of controller buffers
   *----------------------------------------*/

  n_buffer = 1;

  for (i = 0; i < (int) self->controllers.size; i++)
  {
    if (self->controllers.controller[i].index != INDEX_NULL)
    {
      n_buffer += 1;
    }
  }
  
  for (i = 0; i < (int) self->containers.size; i++)
  {
    if (self->containers.container[i].index != INDEX_NULL)
    {
      n_buffer += 1;
    }
  }

  for (i = 0; i < (int) self->simulaters.size; i++)
  {
    if (self->simulaters.simulater[i].index != INDEX_NULL)
    {
      n_buffer += 1;
    }
  }

  /*----------------------------------------
   * init aggregate
   *----------------------------------------*/

  self->aggr.hdr.len = 0;

  if (self->rank == RANK_MAJOR)
  {
    if ((self->cntrl & PROGRAM_AGGREGATE_INSTANCE) == PROGRAM_AGGREGATE_INSTANCE)
    {
      self->aggr.pos = AGGREGATE_ENABLE;
    }
    else
    {
      self->aggr.pos = AGGREGATE_DISABLE;
    }
  }
  else /* (self->rank == RANK_MINOR) */
  {
    if ((self->cntrl & PROGRAM_AGGREGATE_MACHINE) == PROGRAM_AGGREGATE_MACHINE)
    {
        self->aggr.pos = AGGREGATE_ENABLE;
    }
    else
    {
        self->aggr.pos = AGGREGATE_DISABLE;
    }
  }


  /*----------------------------------------
   * start buffer
   *----------------------------------------*/

  if ((okay = ControllerBufferCreate(self, n_buffer)) != SUCCESS)
  {
    DEBUGF(("ControllerBufferCreate failed [0X%08X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * start growable buffer
   *----------------------------------------*/

  if ((okay = ControllerGrowableBufferCreate(self, n_buffer)) != SUCCESS)
  {
    DEBUGF(("ControllerGrowableBufferCreate failed [0X%08X]\n", okay));
    return okay;
  }
  
  /*----------------------------------------
   * start xcontrollees
   *----------------------------------------*/

  for (i = 0; i < (int) self->n_controllee; i++)
  {
    if (self->controllees[i].controller)
    {
      if ((okay = SE_XThreadCreate(ControllerXControllee, (void *)&self->controllees[i], &self->controllees[i].thread)) != SUCCESS)
      {
	DEBUGF(("ThreadCreate failed [0X%08X]\n", okay));
	return okay;
      }

      self->running++;
    }
  }

  /*----------------------------------------
   * start xcontroller
   *----------------------------------------*/

  if ((okay = SE_XThreadCreate(ControllerXController, (void *)self, &self->handler)) != SUCCESS)
  {
    DEBUGF(("ThreadCreate failed [0X%08X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * add started into state
   *----------------------------------------*/
  
  self->state |= PROGRAM_STARTED;

  /*----------------------------------------
   * initialise program complete
   *----------------------------------------*/
  
   return SUCCESS;
}

/***********************************************************************
 * Function: ControllerExecuteProgram
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerExecuteProgram(Controller *self)
{
  int k;

  for (k = 0; /**/; /**/)
  {
    int i;
    SE_LONG t;

    (void) SE_XClockRead(&self->timer, &t);
    (void) SE_XClockWait(&self->timer, t + 250);

    if (! (self->aggr.pos < 0))
    {
        (void) SE_XMutexClaim(&self->lock);

        if (self->aggr.hdr.len > 0)
        {
            if (! ((t - self->aggr.tik) < 500))
            {
                (void) ControllerAggregateFlush(self);
            }
        }

        (void) SE_XMutexRelease(&self->lock);
    }

    k = k + 1;

    if (k < 10)
    {
        continue;
    }

    k = 0;

    if ((self->state & PROGRAM_FINISH) == PROGRAM_FINISH)
    {
      /* xcontroller finish */
      break;
    }

    if ((self->state & PROGRAM_FAILED) == PROGRAM_FAILED)
    {
      /* xcontroller failed */
      return self->error;
    }

    for (i = 0; i < (int) self->n_controllee; i++)
    {
      if (self->controllees[i].controller != (Controller *)NULL)
      {
        if (self->controllees[i].error != SUCCESS)
        {
          /* xcontrollee failed */
          return self->controllees[i].error;
        }
      }
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerFinaliseProgram
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerFinaliseProgram(Controller *self)
{

  Message message;
  unsigned code;
  int i, okay;

  /*----------------------------------------
   * await xcontroller
   *----------------------------------------*/

  if ((okay = SE_XThreadWait(&self->handler, &code)) != SUCCESS)
  {
    DEBUGF(("XController ThreadWait failed [0X%08X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * issue finish messages to controllees
   *----------------------------------------*/
    
  for (i = 0; i < (int) self->n_controllee; i++)
  {
    if (self->controllees[i].controller)
    {
      IDENT_CLR(message.head.ident);
      IDENT_SET_SIMULATER(message.head.ident, IDENT_NULL);
      IDENT_SET_CONTAINER(message.head.ident, IDENT_NULL);

      if (self->rank == RANK_MAJOR)
      {
	IDENT_SET_CONTROLLER(message.head.ident, IDENT_NULL);
      }
      else /* (self->rank == RANK_MINOR) */
      {
        IDENT_SET_CONTROLLER(message.head.ident, self->ident);
      }
        
      message.head.len  = MESSAGE_HEAD_LIMIT + MESSAGE_BODY_LIMIT;
      message.head.type = MESSAGE_CONTROL_FINISH;

      if ((okay = ControllerIssueMessage(self, &message, i)) != SUCCESS)
      {
	DEBUGF(("ControllerIssueMessage failed [0X%08X]\n", okay));
	return okay;
      }
    }
  }
    
  /*----------------------------------------
   * await xcontrollees
   *----------------------------------------*/

  for (i = 0; i < (int) self->n_controllee; i++)
  {
    unsigned code;
      
    if (self->controllees[i].controller)
    {
      if ((okay = SE_XThreadWait(&self->controllees[i].thread, &code)) != SUCCESS)
      {
	DEBUGF(("XControllee ThreadWait failed [0X%08X]\n", okay));
	return okay;
      }
  
      self->running--;
    }  
  }

  /*----------------------------------------
   * delete buffer
   *----------------------------------------*/
    
  if ((okay = ControllerBufferDelete(self)) != SUCCESS)
  {
    DEBUGF(("ControllerBufferDelete failed [0X%08X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * delete growable buffer
   *----------------------------------------*/
    
  if ((okay = ControllerGrowableBufferDelete(self)) != SUCCESS)
  {
    DEBUGF(("ControllerGrowableBufferDelete failed [0X%08X]\n", okay));
    return okay;
  }

  self->proto = PROTO_NONE;

  /*----------------------------------------
   * issue finish message to controller if
   * major else to userface if minor
   *----------------------------------------*/

  IDENT_CLR(message.head.ident);
  IDENT_SET_SIMULATER(message.head.ident, IDENT_NULL);
  IDENT_SET_CONTAINER(message.head.ident, IDENT_NULL);

  if (self->rank == RANK_MAJOR)
  {
    IDENT_SET_CONTROLLER(message.head.ident, IDENT_NULL);
  }
  else
  {
    IDENT_SET_CONTROLLER(message.head.ident, self->ident);
  }
        
  message.head.len  = MESSAGE_HEAD_LIMIT + MESSAGE_BODY_LIMIT;
  message.head.type = MESSAGE_CONTROL_FINISH;

  if ((okay = ControllerIssueMessage(self, &message, INDEX_NULL)) != SUCCESS)
  {
    DEBUGF(("ControllerIssueMessage failed [0X%08X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * finalise trace
   *----------------------------------------*/

  if ((okay = ControllerProfileFinalise(self)) != SUCCESS)
  {
    DEBUGF(("ControllerProfileFinalise failed [0X%08X]\n", okay));
    return okay;
  }

  if (self->rank == RANK_MAJOR)
  {
    /*----------------------------------------
     * finalise, await containers
     * back to raw mode communication
     *----------------------------------------*/

    for (i = 0; i < (int) self->containers.size; i++)
    {
      if (self->containers.container[i].index != INDEX_NULL)
      {
        if ((okay = ControllerFinaliseContainer(self, i)) != SUCCESS)
        {
          DEBUGF(("ControllerFinaliseContainer failed [0X%08X]\n", okay));
          return okay;
        }       
    
        if ((okay = ControllerAwaitContainer(self, i)) != SUCCESS)
        {
          DEBUGF(("ControllerAwaitContainer failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
  }
  else /* (self->rank == RANK_MINOR) */
  {
    /*----------------------------------------
     * await containers instructed by controller
     * note this is raw communication again
     *----------------------------------------*/

    for (;;)
    {
      int index, tempo;

      /*----------------------------------------
       * recv container await index
       *----------------------------------------*/

      if ((okay = SE_XChannelRecv(&self->channel, &index, sizeof(int))) != SUCCESS)
      {
        DEBUGF(("ChannelRecv failed [0X%08X]\n", okay));
        return okay;
      }

      SE_XDTIntToNative(&index);

      /*----------------------------------------
       * finish if index NULL
       *----------------------------------------*/

      if (index == INDEX_NULL)
      {
        break;
      }

      self->proto = PROTO_RAW;

      /*----------------------------------------
       * finalise, await container
       *----------------------------------------*/

      if ((okay = ControllerFinaliseContainer(self, index)) != SUCCESS)
      {
        DEBUGF(("ControllerFinaliseContainer failed [0X%08X]\n", okay));
        return okay;
      }

      if ((okay = ControllerAwaitContainer(self, index)) != SUCCESS)
      {
        DEBUGF(("ControllerAwaitContainer failed [0X%08X]\n", okay));
        return okay;
      }

      self->controllees[index].controller = (Controller *)NULL;

      /*----------------------------------------
       * send container await status
       *----------------------------------------*/

      tempo = SUCCESS;

      self->proto = PROTO_NONE;

      SE_XDTIntToNeutral(&tempo);

      if ((okay = SE_XChannelSend(&self->channel, &tempo, sizeof(int))) != SUCCESS)
      {
        DEBUGF(("ChannelSend failed [0X%08X]\n", okay));
        return okay;
      }

      SE_XDTIntToNative(&tempo);

    }
  }

  /*----------------------------------------
   * dealloc simulater table
   *----------------------------------------*/

  (void) SE_XMemoryFree((void*)(&self->simulaters.simulater));
  self->simulaters.simulater  = (SimulaterItem *)NULL;
  self->simulaters.size = 0;
  
  /*----------------------------------------
   * dealloc container table
   *----------------------------------------*/

  for (i = 0; i < (int) self->containers.size; i++)
  {
    if (self->containers.container[i].index != INDEX_NULL)
    {
      (void) SE_XMemoryFree((void*)(&self->containers.container[i].simulaters));
    }
  }

  (void) SE_XMemoryFree((void*)(&self->containers.container));
  self->containers.container  = (ContainerItem *)NULL;
  self->containers.size = 0;

  if (self->rank == RANK_MAJOR)
  {
    /*----------------------------------------
     * dealloc controller table
     *----------------------------------------*/

    for (i = 0; i < (int) self->controllers.size; i++)
    {
      if (self->controllers.controller[i].index != INDEX_NULL)
      {
        (void) SE_XMemoryFree((void*)(&self->controllers.controller[i].containers));
      }
    }
    
    (void) SE_XMemoryFree((void*)(&self->controllers.controller));
    self->controllers.controller = (ControllerItem *)NULL;
    self->controllers.size       = 0;
  }

  /*----------------------------------------
   * dealloc string table
   *----------------------------------------*/

  (void) SE_XMemoryFree((void*)(&self->strings.string));
  self->strings.string = (StringItem *)NULL;
  self->strings.size  = 0;

  /*----------------------------------------
   * dealloc variable table
   *----------------------------------------*/

  for (i = 0; i < (int) self->variables.size; i++)
  {
    if (self->variables.variable[i].attachers > 0)
    {
      (void) SE_XMemoryFree((void*)(&self->variables.variable[i].attachers));
    }
  }

  (void) SE_XMemoryFree((void*)(&self->variables.variable));
  self->variables.variable = (VariableItem *)NULL;
  self->variables.size     = 0;

  /*----------------------------------------
   * dealloc semaphore table
   *----------------------------------------*/

  for (i = 0; i < (int) self->semaphores.size; i++)
  {
    if (self->semaphores.semaphore[i].n_attacher > 0)
    {
      (void) SE_XMemoryFree((void*)(&self->semaphores.semaphore[i].attachers));
    }

    if (self->semaphores.semaphore[i].n_dist > 0)
    {
      (void) SE_XMemoryFree((void*)(&self->semaphores.semaphore[i].dists));
    }
  }

  (void) SE_XMemoryFree((void*)(&self->semaphores.semaphore));
  self->semaphores.semaphore = (SemaphoreItem *)NULL;
  self->semaphores.size      = 0;

  /*----------------------------------------
   * dealloc agent table
   *----------------------------------------*/

  (void) SE_XMemoryFree((void*)(&self->agents.agent));
  self->agents.agent = (AgentItem *)NULL;
  self->agents.size  = 0;

  /*----------------------------------------
   * dealloc spawn table
   *----------------------------------------*/

  (void) SE_XMemoryFree((void*)(&self->spawns.spawn));
  self->spawns.spawn = (SpawnItem *)NULL;
  self->spawns.size  = 0;

  /*----------------------------------------
   * dealloc object table
   *----------------------------------------*/

  (void) SE_XMemoryFree((void*)(&self->objects.object));
  self->objects.object = (ObjectItem *)NULL;
  self->objects.size    = 0;

  if (self->rank == RANK_MAJOR)
  {
    /*----------------------------------------
     * release controllees, hacky stuff
     *----------------------------------------*/
 
    for (i = 0; i < (int) self->n_controllee; i++)
    {
      if (self->controllees[i].controller)
      {
        int temp = INDEX_NULL;

        SE_XDTIntToNeutral(&temp);      
        if ((okay = SE_XChannelSend(&self->controllees[i].channel, &temp, sizeof(int))) != SUCCESS)
        {
          DEBUGF(("ChannelSend failed [0X%08X]\n", okay));
          return okay;
        }
        SE_XDTIntToNative(&temp);      
      }
    }

    /*----------------------------------------
     * finalise, delete minors
     *----------------------------------------*/
    
    for (i = 0; i < (int) self->n_controllee; i++)
    {
      if (self->controllees[i].controller)
      {
        if ((okay = ControllerFinaliseController(self, i)) != SUCCESS)
        {
          DEBUGF(("ControllerFinaliseController failed [0X%08X]\n", okay));
          return okay;
        }
        
        if ((okay = ControllerDeleteController(self, i)) != SUCCESS)
        {
          DEBUGF(("ControllerDeleteController failed [0X%08X]\n", okay));
          return okay;
        }

        self->controllees[i].controller = (Controller *)NULL;
      }
    }
  }

  /*----------------------------------------
   * finalise, dealloc controllees
   *----------------------------------------*/
    
  for (i = 0; i < (int) self->n_controllee; i++)
  {
    self->controllees[i].controller = (Controller *)NULL; /* why doing this ... */
  }

  if (self->n_controllee > 0)
  {
    (void) SE_XMemoryFree((void*)(&self->controllees));
  }

  self->n_controllee = 0;

  /*----------------------------------------
   * dealloc program
   *----------------------------------------*/

  if ((okay = ProgramClearup(&self->program, &self->clone)) != SUCCESS)
  {
    DEBUGF(("ProgramClearup failed [%X]\n", okay));
    return okay;
  }

  if (self->program.n_byte > 0)
  {
    (void) SE_XMemoryFree((void*)(&self->program.bytes));
    self->program.bytes = (char *)NULL;
    self->program.n_byte = 0;
  }

  if (self->clone.n_byte > 0)
  {
    (void) SE_XMemoryFree((void*)(&self->clone.bytes));
    self->clone.bytes = (char *)NULL;
    self->clone.n_byte = 0;
  }

  /*----------------------------------------
   * finalise program completed
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerCreateContainer
 * Purpose: create one controlled container on a host
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerCreateContainer(Controller *self, unsigned index)
{

  /*----------------------------------------
   * major controller
   *----------------------------------------*/

  if (self->rank == RANK_MAJOR)
  {
    int okay, temp;
    int neutral_ident;
    int i = self->containers.container[index].controller;
    int j = self->controllers.controller[i].index;

    neutral_ident = self->containers.container[index].index;
    SE_XDTIntToNeutral(&neutral_ident);
    if ((okay = SE_XChannelSend(&self->controllees[j].channel, &neutral_ident, sizeof(int))) != SUCCESS)
    {
      DEBUGF(("ChannelSend failed [0X%08X]\n", okay));
      return okay;
    }

//@PLACEMENT
//    neutral_users = 6789;
//printf("Major controller sending 6789 %08X to minor as number of required users\n",neutral_users);
//    SE_XDTIntToNeutral(&neutral_users);
//    if ((okay = SE_XChannelSend(&self->controllees[j].channel, &neutral_users, sizeof(int))) != SUCCESS)
//    {
//      DEBUGF(("ChannelSend failed [0X%08X]\n", okay));
//      return okay;
//    }

    if ((okay = SE_XChannelRecv(&self->controllees[j].channel, &temp, sizeof(int))) != SUCCESS)
    {
      DEBUGF(("ChannelRecv failed [0X%08X]\n", okay));
      return okay;
    }

    SE_XDTIntToNative(&temp);

    if (temp != SUCCESS)
    {
      return temp;
    }
 
    if ((okay = SE_XChannelRecv(&self->controllees[j].channel, &self->containers.container[index].n_simulater, sizeof(unsigned))) != SUCCESS)
    {
      DEBUGF(("ChannelRecv failed [0X%08X]\n", okay));
      return okay;
    }
    //@@
    SE_XDTIntToNative(&self->containers.container[index].n_simulater);
  }

  /*----------------------------------------
   * minor controller
   *----------------------------------------*/

  if (self->rank == RANK_MINOR)
  {
    int okay = -1;
    int i;
    char port[SE_XPORT_NAME_ALLOC];
    char *pargv[4];

    /*----------------------------------------
     * create container channel
     *----------------------------------------*/

    for (i = 10002; i < 0X0000FFFE; i++)
    {
      (void) sprintf(port, "%d", i);

      if ((okay = SE_XChannelCreate(NULL, port, NULL, &self->controllees[index].channel)) == SUCCESS)
      {
        break;
      }
    }

    if (okay != SUCCESS)
    {
      DEBUGF(("Cannot allocate port for channel\n"));
      return SE_ERROR_CONTROLLER_EXHAUSTED_PORTS;
    }

    /*----------------------------------------
     * create container process
     *----------------------------------------*/

    pargv[0] = self->engine->program;
    pargv[1] = "container";
    pargv[2] = port;
    pargv[3] = NULL;

    if ((okay = SE_XProcessCreate(4, pargv, NULL, NULL, &self->controllees[index].process)) != SUCCESS)
    {
      DEBUGF(("ProcessCreate failed [0X%08X]\n", okay));
      return okay;
    }

    /*----------------------------------------
     * connect container channel
     *----------------------------------------*/

    if ((okay = SE_XChannelConnect(&self->controllees[index].channel)) != SUCCESS)
    {
      DEBUGF(("ChannelConnect failed [0X%08X]\n", okay));
      return okay;
    }

  }

  /*----------------------------------------
   * create complete
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerInitialiseContainer
 * Purpose: initialise one controlled container
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerInitialiseContainer(Controller *self, unsigned index)
{

  /*----------------------------------------
   * major controller
   *----------------------------------------*/

  if (self->rank == RANK_MAJOR)
  {
    /* nothing to do */
  }

  /*----------------------------------------
   * minor controller
   *----------------------------------------*/

  if (self->rank == RANK_MINOR)
  {
    int okay, temp, neutral_index;
	unsigned neutral_users;
	SE_REFERENCE sref;
	SE_XLONG alignfix;

    /*----------------------------------------
     * first raw container communication
     * clock synchronise
     * <- index
     * <- max simulaters needed
     * <- native program
     * -> status
     * -> number of simulaters will create
     *----------------------------------------*/

    if ((okay = SynchroniseServer(&self->timer, &self->controllees[index].channel)) != SUCCESS)
    {
      DEBUGF(("SynchroniseServer failed [0X%08X]\n", okay));
      return okay;
    }
    
    neutral_index = index;
    SE_XDTIntToNeutral(&neutral_index);
    if ((okay = SE_XChannelSend(&self->controllees[index].channel, &neutral_index, sizeof(unsigned))) != SUCCESS)
    {
      DEBUGF(("ChannelSend failed [0X%08X]\n", okay));
      return okay;
    }

	//
	// @@PLACEMENT
	// per stuff no longer has any meaning since users are placed
	//

	ProgramConfigurationMachineUserlimit(&self->program,self->ident,&sref);
	neutral_users = SE_XDTIntToAligned((SE_XINT*)&alignfix,sref.pvalue);

#ifdef _DEBUG
	printf("Minor controller sending %d as number of required users\n",neutral_users);
#endif

    SE_XDTIntToNeutral(&neutral_users);
    if ((okay = SE_XChannelSend(&self->controllees[index].channel, &neutral_users, sizeof(unsigned))) != SUCCESS)
    { 
      DEBUGF(("ChannelSend failed [0X%08X]\n", okay));
      return okay;
    }

    if ((okay = ProgramIssueScratch(&self->clone, &self->controllees[index].channel)) != SUCCESS)
    {
      DEBUGF(("ProgramIssueScratch failed [0X%08X]\n", okay));
      return okay;
    }

    if ((okay = SE_XChannelRecv(&self->controllees[index].channel, &temp, sizeof(int))) != SUCCESS)
    {
      DEBUGF(("ChannelRecv failed [0X%08X]\n", okay));
      return okay;
    }

    //@@
    SE_XDTIntToNative(&temp);

    if (temp != SUCCESS)
    {
      return temp;
    }

    if ((okay = SE_XChannelRecv(&self->controllees[index].channel, &self->controllees[index].children, sizeof(unsigned))) != SUCCESS)
    {
      DEBUGF(("ChannelRecv failed [0X%08X]\n", okay));
      return okay;
    }

    //@@
    SE_XDTIntToNative(&self->controllees[index].children);
  }

  /*----------------------------------------
   * initialise complete
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerFinaliseContainer
 * Purpose: finalise one controlled container
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerFinaliseContainer(Controller *self, unsigned index)
{

  /*----------------------------------------
   * major controller
   *----------------------------------------*/

  if (self->rank == RANK_MAJOR)
  {
    /* nothing to do */
  }

  /*----------------------------------------
   * minor controller
   *----------------------------------------*/

  if (self->rank == RANK_MINOR)
  {
    unsigned temp;
    int okay;

    /*----------------------------------------
     * final raw container communication
     *----------------------------------------*/
  
    temp = INDEX_NULL;
    
    SE_XDTIntToNeutral(&temp);
    
    if ((okay = SE_XChannelSend(&self->controllees[index].channel, &temp, sizeof(unsigned))) != SUCCESS)
    {
      DEBUGF(("ChannelSend failed [0X%08X]\n", okay));
      return okay;
    }
    
    SE_XDTIntToNative(&temp);
    
  }
 
  /*----------------------------------------
   * finalise complete
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerAwaitContainer
 * Purpose: await one controlled container
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerAwaitContainer(Controller *self, unsigned index)
{

  /*----------------------------------------
   * major controller
   *----------------------------------------*/

  if (self->rank == RANK_MAJOR)
  {
    int okay, temp;
    int i = self->containers.container[index].controller;
    int j = self->controllers.controller[i].index;
    
    SE_XDTIntToNeutral(&self->containers.container[index].index);
    
    if ((okay = SE_XChannelSend(&self->controllees[j].channel, &self->containers.container[index].index, sizeof(int))) != SUCCESS)
    {
      DEBUGF(("ChannelSend failed [0X%08X]\n", okay));
      return okay;
    }

    SE_XDTIntToNative(&self->containers.container[index].index);

    if ((okay = SE_XChannelRecv(&self->controllees[j].channel, &temp, sizeof(unsigned))) != SUCCESS)
    {
      DEBUGF(("ChannelRecv failed [0X%08X]\n", okay));
      return okay;
    }
    SE_XDTIntToNative(&temp);
  }

  /*----------------------------------------
   * minor controller
   *----------------------------------------*/

  if (self->rank == RANK_MINOR)
  {
    int okay;
    unsigned code;

    /*----------------------------------------
     * disconnect container channel
     *----------------------------------------*/

    if ((okay = SE_XChannelDisconnect(&self->controllees[index].channel)) != SUCCESS)
    {
      DEBUGF(("ChannelDisconnect failed [0X%08X]\n", okay));
      return okay;
    }
 
    /*----------------------------------------
     * await container process
     *----------------------------------------*/

    if ((okay = SE_XProcessWait(&self->controllees[index].process, &code)) != SUCCESS)
    {
      DEBUGF(("ProcessWait failed [0X%08X]\n", okay));
      return okay;
    }

    /*----------------------------------------
     * delete container channel
     *----------------------------------------*/

    if ((okay = SE_XChannelDelete(&self->controllees[index].channel)) != SUCCESS)
    {
      DEBUGF(("ChannelDelete failed [0X%08X]\n", okay));
      return okay;
    }
  }

  
  /*----------------------------------------
   * await complete
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerIssueRequestAgentExit
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestAgentExit(Controller *self, RequestAgentExit *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_AGENT_EXIT;
  request->head.len  = sizeof(RequestAgentExit);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondAgentExit
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondAgentExit(Controller *self, RespondAgentExit *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_AGENT_EXIT;
  respond->head.len  = (unsigned)(((RespondAgentExit *)(NULL))->tail) + respond->size;

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestAgentSpawn
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestAgentSpawn(Controller *self, RequestAgentSpawn *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_AGENT_SPAWN;
  request->head.len  = (unsigned)(((RequestAgentSpawn *)(NULL))->tail) + request->size;

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondAgentSpawn
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondAgentSpawn(Controller *self, RespondAgentSpawn *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_AGENT_SPAWN;
  respond->head.len  = sizeof(RespondAgentSpawn);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestAgentAwait
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestAgentAwait(Controller *self, RequestAgentAwait *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_AGENT_AWAIT;
  request->head.len  = sizeof(RequestAgentAwait);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondAgentAwait
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondAgentAwait(Controller *self, RespondAgentAwait *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_AGENT_AWAIT;
  respond->head.len  = sizeof(RespondAgentAwait);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestVariableCreate
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestVariableCreate(Controller *self, RequestVariableCreate *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_VARIABLE_CREATE;
  request->head.len  = sizeof(RequestVariableCreate);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondVariableCreate
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondVariableCreate(Controller *self, RespondVariableCreate *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_VARIABLE_CREATE;
  respond->head.len = sizeof(RespondVariableCreate);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestVariableAttach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestVariableAttach(Controller *self, RequestVariableAttach *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_VARIABLE_ATTACH;
  request->head.len = sizeof(RequestVariableAttach);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondVariableAttach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondVariableAttach(Controller *self, RespondVariableAttach *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_VARIABLE_ATTACH;
  respond->head.len = sizeof(RespondVariableAttach);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestVariableDetach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestVariableDetach(Controller *self, RequestVariableDetach *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_VARIABLE_DETACH;
  request->head.len = sizeof(RequestVariableDetach);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondVariableDetach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondVariableDetach(Controller *self, RespondVariableDetach *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_VARIABLE_DETACH;
  respond->head.len = sizeof(RespondVariableDetach);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestVariableDelete
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestVariableDelete(Controller *self, RequestVariableDelete *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_VARIABLE_DELETE;
  request->head.len = sizeof(RequestVariableDelete);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondVariableDelete
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondVariableDelete(Controller *self, RespondVariableDelete *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_VARIABLE_DELETE;
  respond->head.len = sizeof(RespondVariableDelete);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestVariableFetch
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestVariableFetch(Controller *self, RequestVariableFetch *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_VARIABLE_FETCH;
  request->head.len = sizeof(RequestVariableFetch);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestVariableFetchAdd
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestVariableFetchAdd(Controller *self, RequestVariableFetchAdd *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_VARIABLE_FETCHADD;
  request->head.len = (unsigned)(((RequestVariableFetchAdd *)(NULL))->tail) + request->size;

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestSemaphoreFetch
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestSemaphoreFetch(Controller *self, RequestSemaphoreFetch *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_SEMAPHORE_FETCH;
  request->head.len = sizeof(RequestSemaphoreFetch);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondVariableFetch
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondVariableFetch(Controller *self, RespondVariableFetch *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_VARIABLE_FETCH;
  respond->head.len = (unsigned)(((RespondVariableFetch *)(NULL))->tail) + respond->size;

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondVariableFetchAdd
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondVariableFetchAdd(Controller *self, RespondVariableFetchAdd *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_VARIABLE_FETCHADD;
  respond->head.len = (unsigned)(((RespondVariableFetchAdd *)(NULL))->tail) + respond->size;

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}
/***********************************************************************
 * Function: ControllerIssueRespondSemaphoreFetch
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondSemaphoreFetch(Controller *self, RespondSemaphoreFetch *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_SEMAPHORE_FETCH;
  respond->head.len = (unsigned)(((RespondSemaphoreFetch *)(NULL))->tail) + respond->size;

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestVariableStore
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestVariableStore(Controller *self, RequestVariableStore *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_VARIABLE_STORE;
  request->head.len = (unsigned)(((RequestVariableStore *)(NULL))->tail) + request->size;

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestSemaphoreStore
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestSemaphoreStore(Controller *self, RequestSemaphoreStore *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_SEMAPHORE_STORE;
  request->head.len = (unsigned)(((RequestSemaphoreStore *)(NULL))->tail) + request->size;

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondVariableStore
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondVariableStore(Controller *self, RespondVariableStore *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_VARIABLE_STORE;
  respond->head.len = sizeof(RespondVariableStore);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondSemaphoreStore
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondSemaphoreStore(Controller *self, RespondSemaphoreStore *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_SEMAPHORE_STORE;
  respond->head.len = sizeof(RespondSemaphoreStore);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestSemaphoreCreate
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestSemaphoreCreate(Controller *self, RequestSemaphoreCreate *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_SEMAPHORE_CREATE;
  request->head.len = sizeof(RequestSemaphoreCreate);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondSemaphoreCreate
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondSemaphoreCreate(Controller *self, RespondSemaphoreCreate *respond, unsigned ident)
{ 
  respond->head.type = MESSAGE_RESPOND_SEMAPHORE_CREATE;
  respond->head.len = sizeof(RespondSemaphoreCreate);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestSemaphoreAttach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestSemaphoreAttach(Controller *self, RequestSemaphoreAttach *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_SEMAPHORE_ATTACH;
  request->head.len = sizeof(RequestSemaphoreAttach);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondSemaphoreAttach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondSemaphoreAttach(Controller *self, RespondSemaphoreAttach *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_SEMAPHORE_ATTACH;
  respond->head.len = sizeof(RespondSemaphoreAttach);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestSemaphoreDetach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestSemaphoreDetach(Controller *self, RequestSemaphoreDetach *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_SEMAPHORE_DETACH;
  request->head.len = sizeof(RequestSemaphoreDetach);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondSemaphoreDetach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondSemaphoreDetach(Controller *self, RespondSemaphoreDetach *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_SEMAPHORE_DETACH;
  respond->head.len = sizeof(RespondSemaphoreDetach);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestSemaphoreDelete
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestSemaphoreDelete(Controller *self, RequestSemaphoreDelete *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_SEMAPHORE_DELETE;
  request->head.len = sizeof(RequestSemaphoreDelete);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondSemaphoreDelete
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondSemaphoreDelete(Controller *self, RespondSemaphoreDelete *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_SEMAPHORE_DELETE;
  respond->head.len = sizeof(RespondSemaphoreDelete);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestSemaphoreSignal
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestSemaphoreSignal(Controller *self, RequestSemaphoreSignal *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_SEMAPHORE_SIGNAL;
  request->head.len = sizeof(RequestSemaphoreSignal);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondSemaphoreSignal
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondSemaphoreSignal(Controller *self, RespondSemaphoreSignal *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_SEMAPHORE_SIGNAL;
  respond->head.len = sizeof(RespondSemaphoreSignal);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestSemaphoreWait
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestSemaphoreWait(Controller *self, RequestSemaphoreWait *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_SEMAPHORE_WAIT;
  request->head.len = sizeof(RequestSemaphoreWait);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondSemaphoreWait
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondSemaphoreWait(Controller *self, RespondSemaphoreWait *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_SEMAPHORE_WAIT;
  respond->head.len = sizeof(RespondSemaphoreWait);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueControlVariableCreate
 * Purpose: issues a control variable create to one controller
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueControlVariableCreate(Controller *self, ControlVariableCreate *control, unsigned ident)
{
  control->head.type = MESSAGE_CONTROL_VARIABLE_CREATE;
  control->head.len = sizeof(ControlVariableCreate);

  return ControllerIssueControl(self, (Control *)control, ident);
}

/***********************************************************************
 * Function: ControllerIssueControlVariableUpdate
 * Purpose: issues a control variable update to one controller
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueControlVariableUpdate(Controller *self, ControlVariableUpdate *control, unsigned ident)
{
  control->head.type = MESSAGE_CONTROL_VARIABLE_UPDATE;
  control->head.len = (unsigned)(((ControlVariableUpdate *)(NULL))->tail) + control->size;

  return ControllerIssueControl(self, (Control *)control, ident);
}

/***********************************************************************
 * Function: ControllerIssueControlAbort
 * Purpose: issues a control variable create to one controller
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueControlAbort(Controller *self, ControlAbort *control, unsigned ident)
{
  int okay;
  
  control->head.type = MESSAGE_CONTROL_ABORT;
  control->head.len = sizeof(ControlAbort);

  okay = ControllerIssueControl(self, (Control *)control, ident);

  return okay;
}

/***********************************************************************
 * Function: ControllerIssueRequestSpawnAttach
 * Purpose: issues a RequestSpawnAttach
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestSpawnAttach(Controller *self, RequestSpawnAttach *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_SPAWN_ATTACH;
  request->head.len = sizeof(RequestSpawnAttach);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondSpawnAttach
 * Purpose: issues a RespondSpawnAttach
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondSpawnAttach(Controller *self, RespondSpawnAttach *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_SPAWN_ATTACH;
  respond->head.len = sizeof(RespondSpawnAttach);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestSpawnDetach
 * Purpose: issues a RequestSpawnDetach
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestSpawnDetach(Controller *self, RequestSpawnDetach *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_SPAWN_DETACH;
  request->head.len = sizeof(RequestSpawnDetach);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondSpawnDetach
 * Purpose: issues a RespondSpawnDetach
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondSpawnDetach(Controller *self, RespondSpawnDetach *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_SPAWN_DETACH;
  respond->head.len = sizeof(RespondSpawnDetach);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestAgentAttach
 * Purpose: issues a RequestAgentAttach
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestAgentAttach(Controller *self, RequestAgentAttach *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_AGENT_ATTACH;
  request->head.len = sizeof(RequestAgentAttach);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondAgentAttach
 * Purpose: issues a RespondAgentAttach
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondAgentAttach(Controller *self, RespondAgentAttach *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_AGENT_ATTACH;
  respond->head.len = sizeof(RespondAgentAttach);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestAgentDetach
 * Purpose: issues a RequestAgentDetach
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestAgentDetach(Controller *self, RequestAgentDetach *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_AGENT_DETACH;
  request->head.len = sizeof(RequestAgentDetach);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondAgentDetach
 * Purpose: issues a RespondAgentDetach
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondAgentDetach(Controller *self, RespondAgentDetach *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_AGENT_DETACH;
  respond->head.len = sizeof(RespondAgentDetach);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestProgramStart
 * Purpose: issues a RequestProgramStart
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestProgramStart(Controller *self, RequestProgramStart *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_PROGRAM_START;
  request->head.len = sizeof(RequestProgramStart);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondProgramStart
 * Purpose: issues a RespondProgramStart
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondProgramStart(Controller *self, RespondProgramStart *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_PROGRAM_START;
  respond->head.len = sizeof(RespondProgramStart);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestProgramAbort
 * Purpose: issues a RequestProgramAbort
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestProgramAbort(Controller *self, RequestProgramAbort *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_PROGRAM_ABORT;
  request->head.len = sizeof(RequestProgramAbort);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondProgramAbort
 * Purpose: issues a RespondProgramAbort
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondProgramAbort(Controller *self, RespondProgramAbort *respond, unsigned ident)
{
  int okay;

  respond->head.type = MESSAGE_RESPOND_PROGRAM_ABORT;
  respond->head.len = sizeof(RespondProgramAbort);

  okay = ControllerIssueRespond(self, (Respond *)respond, ident);

  return okay;
}

/***********************************************************************
 * Function: ControllerIssueRequestProgramSuspend
 * Purpose: issues a RequestProgramSuspend
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestProgramSuspend(Controller *self, RequestProgramSuspend *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_PROGRAM_SUSPEND;
  request->head.len = sizeof(RequestProgramSuspend);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondProgramSuspend
 * Purpose: issues a RespondProgramSuspend
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondProgramSuspend(Controller *self, RespondProgramSuspend *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_PROGRAM_SUSPEND;
  respond->head.len = sizeof(RespondProgramSuspend);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestProgramContinue
 * Purpose: issues a RequestProgramContinue
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestProgramContinue(Controller *self, RequestProgramContinue *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_PROGRAM_CONTINUE;
  request->head.len = sizeof(RequestProgramContinue);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondProgramContinue
 * Purpose: issues a RespondProgramContinue
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondProgramContinue(Controller *self, RespondProgramContinue *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_PROGRAM_CONTINUE;
  respond->head.len = sizeof(RespondProgramContinue);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestProgramExits
 * Purpose: issues a RequestProgramExits
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestProgramExits(Controller *self, RequestProgramExits *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_PROGRAM_EXITS;
  request->head.len = sizeof(RequestProgramExits);

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondProgramExits
 * Purpose: issues a RespondProgramExits
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondProgramExits(Controller *self, RespondProgramExits *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_PROGRAM_EXITS;
  respond->head.len = sizeof(RespondProgramExits);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestTrace
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestTrace(Controller *self, RequestTrace *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_TRACE;
  request->head.len  = (unsigned)(((RequestTrace *)(NULL))->tail) + request->size;

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondTrace
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondTrace(Controller *self, RespondTrace *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_TRACE;
  respond->head.len = sizeof(RespondTrace);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestPrint
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestPrint(Controller *self, RequestPrint *request, unsigned ident)
{
  request->head.type = MESSAGE_REQUEST_PRINT;
  request->head.len  = (unsigned)(((RequestPrint *)(NULL))->tail) + request->size;

  return ControllerIssueRequest(self, (Request *)request, ident);
}


/***********************************************************************
 * Function: ControllerIssueRespondPrint
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondPrint(Controller *self, RespondPrint *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_PRINT;
  respond->head.len = sizeof(RespondPrint);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueRequestTraceh
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequestTraceh(Controller *self, RequestTraceh *request, unsigned ident)
{
printf("CONTROLLER ISSUE REQUEST TRACEH\n");

  request->head.type = MESSAGE_REQUEST_TRACEH;
  request->head.len  = (unsigned)(((RequestTraceh *)(NULL))->tail) + request->size;

  return ControllerIssueRequest(self, (Request *)request, ident);
}

/***********************************************************************
 * Function: ControllerIssueRespondTraceh
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespondTraceh(Controller *self, RespondTraceh *respond, unsigned ident)
{
  respond->head.type = MESSAGE_RESPOND_TRACEH;
  respond->head.len = sizeof(RespondTraceh);

  return ControllerIssueRespond(self, (Respond *)respond, ident);
}

/***********************************************************************
 * Function: ControllerIssueControlVariableDelete
 * Purpose: issues a control variable delete to one controller
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueControlVariableDelete(Controller *self, ControlVariableDelete *control, unsigned ident)
{
  control->head.type = MESSAGE_CONTROL_VARIABLE_DELETE;
  control->head.len = sizeof(ControlVariableDelete);

  return ControllerIssueControl(self, (Control *)control, ident);
}

/***********************************************************************
 * Function: ControllerIssueNotifySpawnCreate
 * Purpose: issues a notify spawn create
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueNotifySpawnCreate(Controller *self, NotifySpawnCreate *notify, unsigned ident)
{
  notify->head.type = MESSAGE_NOTIFY_SPAWN_CREATE;
  notify->head.len = sizeof(NotifySpawnCreate);

  return ControllerIssueNotify(self, (Notify *)notify, ident);
}

/***********************************************************************
 * Function: ControllerIssueNotifySpawnDelete
 * Purpose: issues a notify spawn delete
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueNotifySpawnDelete(Controller *self, NotifySpawnDelete *notify, unsigned ident)
{
  notify->head.type = MESSAGE_NOTIFY_SPAWN_DELETE;
  notify->head.len = sizeof(NotifySpawnDelete);

  return ControllerIssueNotify(self, (Notify *)notify, ident);
}

/***********************************************************************
 * Function: ControllerIssueNotifyUserdefined
 * Purpose: issues a notify userdefined
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueNotifyUserdefined(Controller *self, NotifyUserdefined *notify, unsigned ident)
{
  notify->head.type = MESSAGE_NOTIFY_USERDEFINED;
  notify->head.len = (unsigned)(((NotifyUserdefined *)(NULL))->tail) + notify->size;

  return ControllerIssueNotify(self, (Notify *)notify, ident);
}

/***********************************************************************
 * Function: ControllerIssueNotifyTraceh
 * Purpose: issues a notify traceh
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueNotifyTraceh(Controller *self, NotifyTraceh *notify, unsigned ident)
{
  notify->head.type = MESSAGE_NOTIFY_TRACEH;
  notify->head.len = (unsigned)(((NotifyTraceh *)(NULL))->tail) + notify->size;

  return ControllerIssueNotify(self, (Notify *)notify, ident);
}

/***********************************************************************
 * Function: ControllerIssueNotifyUsermessage
 * Purpose: issues a notify userdefined
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueNotifyUsermessage(Controller *self, NotifyUsermessage *notify, unsigned ident)
{
  notify->head.type = MESSAGE_NOTIFY_USERMESSAGE;
  notify->head.len = (unsigned)(((NotifyUsermessage *)(NULL))->tail) + notify->size;

  return ControllerIssueNotify(self, (Notify *)notify, ident);
}

/***********************************************************************
 * Function: ControllerIssueNotifyAgentStart
 * Purpose: issues a notify agent start
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueNotifyAgentStart(Controller *self, NotifyAgentStart *notify, unsigned ident)
{
  notify->head.type = MESSAGE_NOTIFY_AGENT_START;
  notify->head.len = sizeof(NotifyAgentStart);

  return ControllerIssueNotify(self, (Notify *)notify, ident);
}

/***********************************************************************
 * Function: ControllerIssueNotifyAgentExits
 * Purpose: issues a notify agent exits
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueNotifyAgentExits(Controller *self, NotifyAgentExits *notify, unsigned ident)
{
  notify->head.type = MESSAGE_NOTIFY_AGENT_EXITS;
  notify->head.len = sizeof(NotifyAgentExits);

  return ControllerIssueNotify(self, (Notify *)notify, ident);
}

/***********************************************************************
 * Function: ControllerIssueNotifyVariableCreate
 * Purpose: issues a notify variable create
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueNotifyVariableCreate(Controller *self, NotifyVariableCreate *notify, unsigned ident)
{
  notify->head.type = MESSAGE_NOTIFY_VARIABLE_CREATE;
  notify->head.len = sizeof(NotifyVariableCreate);

  return ControllerIssueNotify(self, (Notify *)notify, ident);
}

/***********************************************************************
 * Function: ControllerIssueNotifyVariableDelete
 * Purpose: issues a notify variable delete
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueNotifyVariableDelete(Controller *self, NotifyVariableDelete *notify, unsigned ident)
{
  notify->head.type = MESSAGE_NOTIFY_VARIABLE_DELETE;
  notify->head.len = sizeof(NotifyVariableDelete);

  return ControllerIssueNotify(self, (Notify *)notify, ident);
}

/***********************************************************************
 * Function: ControllerIssueNotifyVariableUpdate
 * Purpose: issues a notify variable update
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueNotifyVariableUpdate(Controller *self, NotifyVariableUpdate *notify, unsigned ident)
{
  notify->head.type = MESSAGE_NOTIFY_VARIABLE_UPDATE;
  notify->head.len  = (unsigned)(((NotifyVariableUpdate *)(NULL))->tail) + notify->size;

  return ControllerIssueNotify(self, (Notify *)notify, ident);
}

/***********************************************************************
 * Function: ControllerIssueNotifySemaphoreCreate
 * Purpose: issues a notify semaphore create
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueNotifySemaphoreCreate(Controller *self, NotifySemaphoreCreate *notify, unsigned ident)
{
  notify->head.type = MESSAGE_NOTIFY_SEMAPHORE_CREATE;
  notify->head.len = sizeof(NotifySemaphoreCreate);

  return ControllerIssueNotify(self, (Notify *)notify, ident);
}

/***********************************************************************
 * Function: ControllerIssueNotifySemaphoreDelete
 * Purpose: issues a notify semaphore delete
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueNotifySemaphoreDelete(Controller *self, NotifySemaphoreDelete *notify, unsigned ident)
{
  notify->head.type = MESSAGE_NOTIFY_SEMAPHORE_DELETE;
  notify->head.len = sizeof(NotifySemaphoreDelete);

  return ControllerIssueNotify(self, (Notify *)notify, ident);
}


/***********************************************************************
 * Function: ControllerIssueNotifySemaphoreUpdate
 * Purpose: issues a notify semaphore delete
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueNotifySemaphoreUpdate(Controller *self, NotifySemaphoreUpdate *notify, unsigned ident)
{
  notify->head.type = MESSAGE_NOTIFY_SEMAPHORE_UPDATE;
  notify->head.len = sizeof(NotifySemaphoreUpdate);

  return ControllerIssueNotify(self, (Notify *)notify, ident);
}

/***********************************************************************
 * Function: ControllerHandleRequestAgentExit
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestAgentExit(Controller *self, RequestAgentExit *request, unsigned ident)
{

  if (self->rank == RANK_MAJOR)
  {
    
    if ((! (request->ident < 0)) &&
        (request->ident < self->objects.size) &&
        (self->objects.object[request->ident].table == OBJECT_AGENT) &&
        (self->objects.object[request->ident].index != INDEX_NULL))
    {
      unsigned agent = self->objects.object[request->ident].index;
      unsigned spawn = self->agents.agent[agent].spawn;
      int okay;

      if (request->code != SUCCESS)
      {
        DEBUGF(("AGENT FAILS: ident %d cause 0X%08X\n", request->ident, request->code));
        self->state |= PROGRAM_FAILED;
        self->error = request->code;
      }

      /* exits the agent */
      if ((okay = ControllerExitsAgent(self, agent)) != SUCCESS)
      {
        DEBUGF(("ControllerExitsAgent failed [0X%08X]\n", okay));
        return okay;
      }
    
      /* process the agent, errm, well, the spawn queue */
      if ((okay = ControllerProcessAgent(self)) != SUCCESS)
      {
        DEBUGF(("ControllerProcessAgent failed [0X%08X]\n", okay));
        return okay;
      }

      /* process the spawn */
      if ((okay = ControllerProcessSpawn(self, spawn)) != SUCCESS)
      {
        DEBUGF(("ControllerProcessSpawn failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      RespondAgentExit respond;
      int okay;

      respond.status = SE_ERROR_CONTROLLER_NOSUCH_AGENT;
      respond.ident  = request->ident;
      respond.size   = 0;

      if ((okay = ControllerIssueRespondAgentExit(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondAgentExit failed [0X%08X]\n", okay));
        return okay;
      }
    }

    return SUCCESS;
  }
  else
  {
    if ((! (request->ident < 0)) &&
        (request->ident < self->objects.size) &&
        (self->objects.object[request->ident].table == OBJECT_AGENT) &&
        (self->objects.object[request->ident].index != INDEX_NULL))
    {
      unsigned agent = self->objects.object[request->ident].index;
      int okay;

      self->simulaters.simulater[self->agents.agent[agent].simulater].agent = INDEX_NULL;

      if ((okay = ControllerDeleteAgent(self, agent)) != SUCCESS)
      {
        DEBUGF(("ControllerDeleteAgent failed [0X%08X]\n", okay));
        return okay;
      }
    }

    return ControllerIssueRequestAgentExit(self, request, ident);
  }
}

/***********************************************************************
 * Function: ControllerHandleRespondAgentExit
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondAgentExit(Controller *self, RespondAgentExit *respond, unsigned ident)
{
  if (self->rank == RANK_MINOR)
  {
    if (respond->status == SUCCESS)
    {
      unsigned container = IDENT_GET_CONTAINER(ident);
      unsigned simulater = self->containers.container[container].simulaters[IDENT_GET_SIMULATER(ident)];
      unsigned agent;
      int okay;

      if ((okay = ControllerCreateAgent(self, respond->ident, INDEX_NULL, INDEX_NULL, &agent)) != SUCCESS)
      {
        DEBUGF(("ControllerCreateAgent failed [0X%08X]\n", okay));
        return okay;
      }

      /*----------------------------------------
       * bind simulater
       *----------------------------------------*/

      self->agents.agent[agent].simulater           = simulater;
      self->simulaters.simulater[simulater].agent   = agent;
      self->simulaters.simulater[simulater].running = 1;
    }
  }

  return ControllerIssueRespondAgentExit(self, respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRequestAgentSpawn
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestAgentSpawn(Controller *self, RequestAgentSpawn *request, unsigned ident)
{
  if (self->rank == RANK_MAJOR)
  {
    if ((! (request->agent < 0)) &&
        (request->agent < self->objects.size) &&
        (self->objects.object[request->agent].table == OBJECT_AGENT) &&
        (self->objects.object[request->agent].index != INDEX_NULL))
    {
      RespondAgentSpawn respond;
      unsigned agent = self->objects.object[request->agent].index;
      unsigned spawn;
      int okay;

      /*----------------------------------------
       * spawn the agent, err, the spawn
       *----------------------------------------*/

      if ((okay = ControllerCreateSpawn(self, INDEX_NULL, agent, request->symbol, request->flags, request->count, request->tail, request->size, &spawn)) != SUCCESS)
      {
        DEBUGF(("ControllerCreateSpawn failed [0X%08X]\n", okay));
        return okay;
      }

      /*----------------------------------------
       * trace if visible
       *----------------------------------------*/
      if (self->spawns.spawn[spawn].visible &&
          (self->spawns.spawn[spawn].agent == INDEX_NULL || self->agents.agent[self->spawns.spawn[spawn].agent].visible))
      {
        if ((okay = ControllerProfileSpawn(self, spawn)) != SUCCESS)
        {
          DEBUGF(("ControllerProfileCreateSpawn failed [0X%08X]\n", okay));
          return okay;
        }
      }

      /*----------------------------------------
       * notify if visible
       *----------------------------------------*/

      if (self->spawns.spawn[spawn].visible &&
          ((self->spawns.spawn[spawn].agent == INDEX_NULL) ||
           (self->agents.agent[self->spawns.spawn[spawn].agent].enables > 0)))
      {
        if ((okay = ControllerNotifyCreateSpawn(self, spawn)) != SUCCESS)
        {
          DEBUGF(("ControllerNotifyCreateSpawn failed [0X%08X]\n", okay));
          return okay;
        }
      }

      /*----------------------------------------
       * process the agent, err, the spawn ...
       *----------------------------------------*/

      if ((okay = ControllerProcessAgent(self)) != SUCCESS)
      {
        DEBUGF(("ControllerProcessAgent failed [0X%08X]\n", okay));
        return okay;
      }

      /*----------------------------------------
       * issue respond agent spawn
       *----------------------------------------*/

      respond.status = SUCCESS;
      respond.ident  = self->spawns.spawn[spawn].object;
      
      if ((okay = ControllerIssueRespondAgentSpawn(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondAgentSpawn failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      RespondAgentSpawn respond;
      int okay;

      respond.status = SE_ERROR_CONTROLLER_NOSUCH_SPAWN;

      if ((okay = ControllerIssueRespondAgentSpawn(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondAgentSpawn failed [0X%08X]\n", okay));
        return okay;
      }
    }

    return SUCCESS;
  }

  return ControllerIssueRequestAgentSpawn(self, request, ident);
}

/***********************************************************************
 * Function: ControllerHandleRespondAgentSpawn
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondAgentSpawn(Controller *self, RespondAgentSpawn *respond, unsigned ident)
{
  return ControllerIssueRespondAgentSpawn(self, respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRequestAgentAwait
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestAgentAwait(Controller *self, RequestAgentAwait *request, unsigned ident)
{
  if (self->rank == RANK_MAJOR)
  {
    if ((! (request->ident < 0)) &&
        (request->ident < self->objects.size) &&
        (self->objects.object[request->ident].table == OBJECT_SPAWN) &&
        (self->objects.object[request->ident].index != INDEX_NULL) &&
        (! (request->agent < 0)) &&
        (request->agent < self->objects.size) &&
        (self->objects.object[request->agent].table == OBJECT_AGENT) &&
        (self->objects.object[request->agent].index != INDEX_NULL))
    {
      unsigned spawn = self->objects.object[request->ident].index;
      int okay;

      if ((okay = ControllerDeleteSpawn(self, spawn)) != SUCCESS)
      {
        DEBUGF(("ControllerDeleteSpawn failed [0X%08X]\n", okay));
        return okay;
      }

      if ((okay = ControllerProcessSpawn(self, spawn)) != SUCCESS)
      {
        DEBUGF(("ControllerProcessSpawn failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      RespondAgentAwait respond;
      int okay;

      respond.status = SE_ERROR_CONTROLLER_NOSUCH_SPAWN;
      
      if ((okay = ControllerIssueRespondAgentAwait(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondAgentAwait failed [0X%08X]\n", okay));
        return okay;
      }
    }

    return SUCCESS;
  }

  return ControllerIssueRequestAgentAwait(self, request, ident);
}

/***********************************************************************
 * Function: ControllerHandleRespondAgentAwait
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondAgentAwait(Controller *self, RespondAgentAwait *respond, unsigned ident)
{
  return ControllerIssueRespondAgentAwait(self, respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRequestVariableCreate
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestVariableCreate(Controller *self, RequestVariableCreate *request, unsigned ident)
{
  int okay;

  if (self->rank == RANK_MAJOR)
  { 
    if ((! (request->agent < 0)) &&
        (request->agent < self->objects.size) &&
        (self->objects.object[request->agent].table == OBJECT_AGENT) &&
        (self->objects.object[request->agent].index != INDEX_NULL))
    {
      RespondVariableCreate respond;
      unsigned agent = self->objects.object[request->agent].index;
      unsigned controller = IDENT_GET_CONTROLLER(ident);
      unsigned variable;

      /*----------------------------------------
       * create variable object
       *----------------------------------------*/

      if ((okay = ControllerCreateVariable(self, INDEX_NULL, agent, request->symbol, request->flags, &variable)) != SUCCESS)
      {
        DEBUGF(("ControllerCreateVariable failed [0X%08X]\n", okay));
        return okay;
      }

      /*----------------------------------------
       * set variable controller
       *----------------------------------------*/

      if ((self->variables.variable[variable].flags & SE_VARIABLE_SHARE) == SE_VARIABLE_LOCAL)
      {
        self->variables.variable[variable].controller = controller;
      }

      /*----------------------------------------
       * implicit attach unless local
       *----------------------------------------*/
    
      if (self->variables.variable[variable].controller == self->ident)
      {
        if ((self->variables.variable[variable].flags & SE_VARIABLE_SHARE) != SE_VARIABLE_SHARE)
        {
          ControlVariableCreate control;
          unsigned identc;

          IDENT_CLR(identc);
          IDENT_SET_CONTROLLER(identc, controller);
              
          control.ident = self->variables.variable[variable].object;

          if ((okay = ControllerIssueControlVariableCreate(self, &control, identc)) != SUCCESS)
          {
            DEBUGF(("ControllerIssueControlVariableCreate failed [0X%08X]\n", okay));
            return okay;
          }
        }

        self->variables.variable[variable].attachers[controller]++;
      }

      /*----------------------------------------
       * trace if visible
       *----------------------------------------*/

      if (self->variables.variable[variable].visible &&    
          (self->variables.variable[variable].agent == INDEX_NULL || self->agents.agent[self->variables.variable[variable].agent].visible))
      {
        if ((okay = ControllerProfileCreateVariable(self, variable)) != SUCCESS)
        {
          DEBUGF(("ControllerProfileCreateVariable failed [0X%08X]\n", okay));
          return okay;
        }
      }

      /*----------------------------------------
       * notify if visible enabled
       *----------------------------------------*/

      if (self->variables.variable[variable].visible &&    
          (self->variables.variable[variable].agent == INDEX_NULL || self->agents.agent[self->variables.variable[variable].agent].enables > 0))
      {
        if ((okay = ControllerNotifyCreateVariable(self, variable)) != SUCCESS)
        {
          DEBUGF(("ControllerNotifyCreateVariable failed [0X%08X]\n", okay));
          return okay;
        }
      }

      /*----------------------------------------
       * issue respond
       *----------------------------------------*/

      respond.status = SUCCESS;
      respond.ident  = self->variables.variable[variable].object;
      respond.agent  = self->variables.variable[variable].agent;
      respond.flags  = request->flags;

      if (self->variables.variable[variable].enables > 0)
      {
        respond.flags |= DELEGATE_ENABLE;
      }

      if ((okay = ControllerIssueRespondVariableCreate(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondVariableCreate failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      RespondVariableCreate respond;
      int okay;

      respond.status = SE_ERROR_CONTROLLER_NOSUCH_VARIABLE;
      respond.agent  = request->agent;
  
      if ((okay = ControllerIssueRespondVariableCreate(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondVariableCreate failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }
  else
  {
    if ((okay = ControllerIssueRequestVariableCreate(self, request, ident)) != SUCCESS)
    {
      DEBUGF(("ControllerIssueRequestVariableCreate failed [0X%08X]\n", okay));
      return okay;
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerHandleRespondVariableCreate
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondVariableCreate(Controller *self, RespondVariableCreate *respond, unsigned ident)
{
  int okay;

  if (respond->status == SUCCESS)
  {
    if ((respond->flags & SE_VARIABLE_SHARE) == SE_VARIABLE_LOCAL)
    {
      unsigned variable;

      if ((okay = ControllerCreateVariable(self, respond->ident, respond->agent, INDEX_NULL, respond->flags, &variable)) != SUCCESS)
      {
        DEBUGF(("ControllerCreateVariable failed [0X%08X]\n", okay));
        return okay;
      }

      self->variables.variable[variable].controller = self->ident;
    }
  }

  okay = ControllerIssueRespondVariableCreate(self, respond, ident);

  return okay;
}

/***********************************************************************
 * Function: ControllerHandleRequestVariableAttach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestVariableAttach(Controller *self, RequestVariableAttach *request, unsigned ident)
{
  int okay;

  if (((request->agent == INDEX_NULL) ||
       ((! (request->agent < 0)) &&
        (request->agent < self->objects.size) &&
        (self->objects.object[request->agent].table == OBJECT_AGENT) &&
        (self->objects.object[request->agent].index != INDEX_NULL))) &&
      ((! (request->ident < 0)) &&
       (request->ident < self->objects.size) &&
       (self->objects.object[request->ident].table == OBJECT_VARIABLE) &&
       (self->objects.object[request->ident].index != INDEX_NULL)))
  {
    unsigned variable = self->objects.object[request->ident].index;

    if (self->variables.variable[variable].controller == self->ident)
    {
      if (ident == IDENT_NULL)
      {
        /* user enable
         * increment enable count
         * notify update if non-zero
         * send request respond
         */
        RespondVariableAttach respond;
        
        self->variables.variable[variable].enables++;

        if (self->variables.variable[variable].enables > 0)
        {
                  if ((okay = ControllerNotifyUpdateVariable(self, variable)) != SUCCESS)
          {
            DEBUGF(("ControllerNotifyUpdateVariable failed [0X%08X]\n", okay));
            return okay;
          }
        }

        respond.status = SUCCESS;

       if ((okay = ControllerIssueRespondVariableAttach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondVariableAttach failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /* agent attach
         * unless minor
         *     if attach count zero 
         *        send control create and update
         *     increment attach count
         * send request respond
         */
        RespondVariableAttach respond;
        unsigned controller = IDENT_GET_CONTROLLER(ident);

        if (self->rank == RANK_MAJOR)
        {
          if (self->variables.variable[variable].attachers[controller] == 0)
          {
            if ((self->variables.variable[variable].flags & SE_VARIABLE_SHARE) != SE_VARIABLE_SHARE)
            {
              ControlVariableCreate control;
              unsigned identc = ident;

              IDENT_CLR_SIMULATER(identc);
              IDENT_CLR_CONTAINER(identc);
              
              control.ident = self->variables.variable[variable].object;

              if ((okay = ControllerIssueControlVariableCreate(self, &control, identc)) != SUCCESS)
              {
                DEBUGF(("ControllerIssueControlVariableCreate failed [0X%08X]\n", okay));
                return okay;
              }
            }
          }

          if (self->variables.variable[variable].attachers[controller] == 0)
          {
            if ((self->variables.variable[variable].flags & SE_VARIABLE_SHARE) != SE_VARIABLE_SHARE)
            {
              ControlVariableUpdate control;
              unsigned identc = ident;

              IDENT_CLR_SIMULATER(identc);
              IDENT_CLR_CONTAINER(identc);
              
              control.ident = self->variables.variable[variable].object;
              control.type  = self->variables.variable[variable].type;

              if ((okay = ControllerFetchVariable(self, variable, control.type, &control.size, control.tail)) != SUCCESS)
              {
                DEBUGF(("ControllerFetchVariable failed [0X%08X]\n", okay));
                return okay;
              }

              if ((okay = ControllerIssueControlVariableUpdate(self, &control, identc)) != SUCCESS)
              {
                DEBUGF(("ControllerIssueControlVariableUpdate failed [0X%08X]\n", okay));
                return okay;
              }
            }
          }

          self->variables.variable[variable].attachers[controller]++;
        }
          
        respond.status = SUCCESS;

        if ((okay = ControllerIssueRespondVariableAttach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondVariableAttach failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
    else
    {
      if (self->rank == RANK_MAJOR)
      {
        /* forward request to minor */
        int forwarder;
      
        IDENT_CLR(forwarder);
        IDENT_SET_CONTROLLER(forwarder, self->variables.variable[variable].controller);
      
        if ((okay = ControllerIssueRequestVariableAttach(self, request, forwarder)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRequestVariableAttach failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /* attach cache - forward to major */

        if ((okay = ControllerIssueRequestVariableAttach(self, request, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRequestVariableAttach failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
  }
  else
  {
    if (self->rank == RANK_MAJOR)
    {
      /* fail frustrated request */
      RespondVariableAttach respond;
      
      respond.status = SE_ERROR_CONTROLLER_NOSUCH_VARIABLE;
    
      if ((okay = ControllerIssueRespondVariableAttach(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondVariableAttach failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      /* forward request to major */
      if ((okay = ControllerIssueRequestVariableAttach(self, request, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRequestVariableAttach failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerHandleRespondVariableAttach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondVariableAttach(Controller *self, RespondVariableAttach *respond, unsigned ident)
{
  return ControllerIssueRespondVariableAttach(self, respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRequestVariableDetach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestVariableDetach(Controller *self, RequestVariableDetach *request, unsigned ident)
{
  int okay;

  if (((request->agent == INDEX_NULL) ||
       ((! (request->agent < 0)) &&
        (request->agent < self->objects.size) &&
        (self->objects.object[request->agent].table == OBJECT_AGENT) &&
        (self->objects.object[request->agent].index != INDEX_NULL))) &&
      ((! (request->ident < 0)) &&
       (request->ident < self->objects.size) &&
       (self->objects.object[request->ident].table == OBJECT_VARIABLE) &&
       (self->objects.object[request->ident].index != INDEX_NULL)))
  {
    unsigned variable = self->objects.object[request->ident].index;
    if (self->variables.variable[variable].controller == self->ident)
    {
      if (ident == IDENT_NULL)
      {
        /* user disable
         * decrement enable count
         * send request respond
         */
        RespondVariableDetach respond;
        
        self->variables.variable[variable].enables--;

        respond.status = SUCCESS;

        if ((okay = ControllerIssueRespondVariableDetach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondVariableDetach failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /* agent detach
         * unless minor
         *     decrement attach count
         *     if attach count zero 
         *        send control delete
         * send request respond
         */
        RespondVariableDetach respond;
        unsigned controller = IDENT_GET_CONTROLLER(ident);

        if (self->rank == RANK_MAJOR)
        {
          self->variables.variable[variable].attachers[controller]--;

          if (self->variables.variable[variable].attachers[controller] == 0)
          {
            if ((self->variables.variable[variable].flags & SE_VARIABLE_SHARE) != SE_VARIABLE_SHARE)
            {
              ControlVariableDelete control;
              unsigned identc = ident;
              
              IDENT_CLR_SIMULATER(identc);
              IDENT_CLR_CONTAINER(identc);
              
              control.ident = self->variables.variable[variable].object;

              if ((okay = ControllerIssueControlVariableDelete(self, &control, identc)) != SUCCESS)
              {
                DEBUGF(("ControllerIssueControlVariableDelete failed [0X%08X]\n", okay));
                return okay;
              }
            }
          }
        }
          
        respond.status = SUCCESS;

        if ((okay = ControllerIssueRespondVariableDetach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondVariableDetach failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
    else
    {
      if (self->rank == RANK_MAJOR)
      {
        /* forward request to minor */
        int forwarder;
      
        IDENT_CLR(forwarder);
        IDENT_SET_CONTROLLER(forwarder, self->variables.variable[variable].controller);
      
        if ((okay = ControllerIssueRequestVariableDetach(self, request, forwarder)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRequestVariableDetach failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /* detach cache - forward to major */

        if ((okay = ControllerIssueRequestVariableDetach(self, request, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRequestVariableDetach failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
  }
  else
  {
    if (self->rank == RANK_MAJOR)
    {
      /* fail frustrated request */
      RespondVariableDetach respond;
      
      respond.status = SE_ERROR_CONTROLLER_NOSUCH_VARIABLE;
    
      if ((okay = ControllerIssueRespondVariableDetach(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondVariableDetach failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      /* forward request to major */
      if ((okay = ControllerIssueRequestVariableDetach(self, request, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRequestVariableDetach failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerHandleRespondVariableDetach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondVariableDetach(Controller *self, RespondVariableDetach *respond, unsigned ident)
{
  return ControllerIssueRespondVariableDetach(self, respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRequestVariableDelete
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestVariableDelete(Controller *self, RequestVariableDelete *request, unsigned ident)
{
  int okay;

  if (self->rank == RANK_MAJOR)
  {
    if ((! (request->agent < 0)) &&
        (request->agent < self->objects.size) &&
        (self->objects.object[request->agent].table == OBJECT_AGENT) &&
        (self->objects.object[request->agent].index != INDEX_NULL) &&
        (! (request->ident < 0)) &&
        (request->ident < self->objects.size) &&
        (self->objects.object[request->ident].table == OBJECT_VARIABLE) &&
        (self->objects.object[request->ident].index != INDEX_NULL))
    {
      RespondVariableDelete respond;
      unsigned variable = self->objects.object[request->ident].index;
    
      /*----------------------------------------
       * trace if visible
       *----------------------------------------*/
    
      if (self->variables.variable[variable].visible &&
          (self->variables.variable[variable].agent == INDEX_NULL || self->agents.agent[self->variables.variable[variable].agent].visible))
      {
        if ((okay = ControllerProfileDeleteVariable(self, variable)) != SUCCESS)
        {
          DEBUGF(("ControllerProfileDeleteVariable failed [0X%08X]\n", okay));
          return okay;
        }
      }

      /*----------------------------------------
       * notify if visible enabled
       *----------------------------------------*/

      if (self->variables.variable[variable].visible &&
          (self->variables.variable[variable].agent == INDEX_NULL || self->agents.agent[self->variables.variable[variable].agent].enables > 0))
      {
        if ((okay = ControllerNotifyDeleteVariable(self, variable)) != SUCCESS)
        {
          DEBUGF(("ControllerNotifyDeleteVariable failed [0X%08X]\n", okay));
          return okay;
        }
      }

      /*----------------------------------------
       * delete variable
       *----------------------------------------*/

      if ((okay = ControllerDeleteVariable(self, variable)) != SUCCESS)
      {
        DEBUGF(("ControllerDeleteVariable failed [0X%08X]\n", okay));
        return okay;
      }

      /*----------------------------------------
       * issue respond
       *----------------------------------------*/

      respond.status = SUCCESS;
      respond.ident  = request->ident;

      if ((okay = ControllerIssueRespondVariableDelete(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondVariableDelete failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      RespondVariableDelete respond;

      respond.status = SE_ERROR_CONTROLLER_NOSUCH_VARIABLE;
      respond.ident  = request->ident;

      if ((okay = ControllerIssueRespondVariableDelete(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondVariableDelete failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }
  else
  {
    if ((okay = ControllerIssueRequestVariableDelete(self, request, ident)) != SUCCESS)
    {
      DEBUGF(("ControllerIssueRequestVariableDelete failed [0X%08X]\n", okay));
      return okay;
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerHandleRespondVariableDelete
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondVariableDelete(Controller *self, RespondVariableDelete *respond, unsigned ident)
{
  if (respond->status == SUCCESS)
  {
    unsigned variable;
    int okay;

    if ((variable = self->objects.object[respond->ident].index) != INDEX_NULL)
    {
      if ((okay = ControllerDeleteVariable(self, variable)) != SUCCESS)
      {
        DEBUGF(("ControllerDeleteVariable failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }
  
  return ControllerIssueRespondVariableDelete(self, respond, ident);
}


/***********************************************************************
 * Function: ControllerHandleRequestVariableFetchAdd
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestVariableFetchAdd(Controller *self, RequestVariableFetchAdd *request, unsigned ident)
{
  int i, okay;

  if (((request->agent == INDEX_NULL) ||
       ((! (request->agent < 0)) &&
        (request->agent < self->objects.size) &&
        (self->objects.object[request->agent].table == OBJECT_AGENT) &&
        (self->objects.object[request->agent].index != INDEX_NULL))) &&
      ((! (request->ident < 0)) &&
       (request->ident < self->objects.size) &&
       (self->objects.object[request->ident].table == OBJECT_VARIABLE) &&
       (self->objects.object[request->ident].index != INDEX_NULL)))
  {
    unsigned variable = self->objects.object[request->ident].index;


    /*----------------------------------------
     * request accepted by this controller
     *----------------------------------------*/
    
    if (self->variables.variable[variable].controller == self->ident)
    {
      /*----------------------------------------
       * request handled by this controller
       *----------------------------------------*/
      RespondVariableFetchAdd respond;

      /*----------------------------------------
       * add + store variable value
       *----------------------------------------*/
      okay = ControllerAddVariable(self, variable, request->type, request->size, (void *)request->tail);

      /*----------------------------------------
       * fetch variable value
       *----------------------------------------*/
      okay = ControllerFetchVariable(self, variable, request->type, &respond.size, (void *)respond.tail);



      /*----------------------------------------
       * notify if visible enabled
       *----------------------------------------*/

      if (okay == SUCCESS)
      {
        if (self->variables.variable[variable].enables > 0)
        {
          if (request->agent != IDENT_NULL)
          {
            if ((okay = ControllerNotifyUpdateVariable(self, variable)) != SUCCESS)
            {
                DEBUGF(("ControllerNotifyUpdateVariable failed [0X%08X]\n", okay));
                return okay;
            }
          }
        }
      }

      /*----------------------------------------
       * update cache copies
       *----------------------------------------*/
       
      if (okay == SUCCESS)
      {
        for (i = 0; i < (int) self->variables.variable[variable].n_attacher; i++)
        {
          if (self->variables.variable[variable].attachers[i] != 0)
          {
            if ((self->variables.variable[variable].flags & SE_VARIABLE_SHARE) != SE_VARIABLE_SHARE)
            {
              ControlVariableUpdate control;
              unsigned identc;
            
              IDENT_CLR(identc);
              IDENT_SET_CONTROLLER(identc, self->controllers.controller[i].index);
            
              control.ident = self->variables.variable[variable].object;
              control.type = self->variables.variable[variable].type;

              if ((okay = ControllerFetchVariable(self, variable, control.type, &control.size, control.tail)) != SUCCESS)
              {
                DEBUGF(("ControllerFetchVariable failed [0X%08X]\n", okay));
                return okay;
              }

       
              if ((okay = ControllerIssueControlVariableUpdate(self, &control, identc)) != SUCCESS)
              {
                DEBUGF(("ControllerIssueControlVariableUpdate failed [0X%08X]\n", okay));
                return okay;
              }
            }
          }
        }
      }

      respond.status = okay;
      respond.type = request->type;
    
      if ((okay = ControllerIssueRespondVariableFetchAdd(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondVariableFetchAdd failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      if (self->rank == RANK_MAJOR)
      {
        /*----------------------------------------
         * forward request to minor
         *----------------------------------------*/
        int forwarder;

        IDENT_CLR(forwarder);
        IDENT_SET_CONTROLLER(forwarder, self->variables.variable[variable].controller);

        if ((okay = ControllerIssueRequestVariableFetchAdd(self, request, forwarder)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRequestVariableFetchAdd failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /*----------------------------------------
         * store to cache - invalidate ...
         *----------------------------------------*/

        self->variables.variable[variable].flags = FALSE;

        /*----------------------------------------
         * ... and forward to major
         *----------------------------------------*/

        if ((okay = ControllerIssueRequestVariableFetchAdd(self, request, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRequestVariableFetchAdd failed [0X%08X]\n", okay));
          return okay;
        }
      }

    }
  }
  else
  {
    if (self->rank == RANK_MAJOR)
    {
      /*----------------------------------------
       * fail frustrated request
       *----------------------------------------*/

      RespondVariableFetchAdd respond;

      respond.status = SE_ERROR_CONTROLLER_NOSUCH_VARIABLE;
      respond.type = request->type;
        
      if ((okay = ControllerIssueRespondVariableFetchAdd(self, &respond, ident)) != SUCCESS)
      {
          DEBUGF(("ControllerIssueRespondVariableFetchAdd failed [0X%08X]\n", okay));
          return okay;
      }
    }
    else
    {
      /*----------------------------------------
       * forward request to major
       *----------------------------------------*/

      if ((okay = ControllerIssueRequestVariableFetchAdd(self, request, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRequestVariableFetchAdd failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }

  return SUCCESS;
}


/***********************************************************************
 * Function: ControllerHandleRequestVariableFetch
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestVariableFetch(Controller *self, RequestVariableFetch *request, unsigned ident)
{
  int okay;

  if (((request->agent == INDEX_NULL) ||
       ((! (request->agent < 0)) &&
        (request->agent < self->objects.size) &&
        (self->objects.object[request->agent].table == OBJECT_AGENT) &&
        (self->objects.object[request->agent].index != INDEX_NULL))) &&
      ((! (request->ident < 0)) &&
       (request->ident < self->objects.size) &&
       (self->objects.object[request->ident].table == OBJECT_VARIABLE) &&
       (self->objects.object[request->ident].index != INDEX_NULL)))
  {
    unsigned variable = self->objects.object[request->ident].index;

    /*----------------------------------------
     * request accepted by this controller
     *----------------------------------------*/
    
    if (self->variables.variable[variable].controller == self->ident)
    {
      /*----------------------------------------
       * request handled by this controller
       *----------------------------------------*/
      RespondVariableFetch respond;

      okay = ControllerFetchVariable(self, variable, request->type, &respond.size, (void *)respond.tail);

      respond.status = okay;
      respond.type = request->type;
    
      if ((okay = ControllerIssueRespondVariableFetch(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondVariableFetch failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      if (self->rank == RANK_MAJOR)
      {
        /*----------------------------------------
         * forward request to minor
         *----------------------------------------*/
        int forwarder;

        IDENT_CLR(forwarder);
        IDENT_SET_CONTROLLER(forwarder, self->variables.variable[variable].controller);

        if ((okay = ControllerIssueRequestVariableFetch(self, request, forwarder)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRequestVariableFetch failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {

        if (self->variables.variable[variable].flags == TRUE)
        {

          /*----------------------------------------
           * fetch from cache, respond
           *----------------------------------------*/

          RespondVariableFetch respond;

          okay = ControllerFetchVariable(self, variable, request->type, &respond.size, (void *)respond.tail);

          respond.status = okay;
          respond.type = request->type;

          if ((okay = ControllerIssueRespondVariableFetch(self, &respond, ident)) != SUCCESS)
          {
            DEBUGF(("ControllerIssueRespondVariableFetch failed [0X%08X]\n", okay));
            return okay;
          }
        }
        else
        {
          /*----------------------------------------
           * forward request to major
           *----------------------------------------*/

          if ((okay = ControllerIssueRequestVariableFetch(self, request, ident)) != SUCCESS)
          {
            DEBUGF(("ControllerIssueRequestVariableFetch failed [0X%08X]\n", okay));
            return okay;
          }
        }
      }
    }
  }
  else
  {
    if (self->rank == RANK_MAJOR)
    {
      /*----------------------------------------
       * fail frustrated request
       *----------------------------------------*/

      RespondVariableFetch respond;

      respond.status = SE_ERROR_CONTROLLER_NOSUCH_VARIABLE;
      respond.type = request->type;
        
      if ((okay = ControllerIssueRespondVariableFetch(self, &respond, ident)) != SUCCESS)
      {
          DEBUGF(("ControllerIssueRespondVariableFetch failed [0X%08X]\n", okay));
          return okay;
      }
    }
    else
    {
      /*----------------------------------------
       * forward request to major
       *----------------------------------------*/

      if ((okay = ControllerIssueRequestVariableFetch(self, request, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRequestVariableFetch failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerHandleRequestSemaphoreFetch
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestSemaphoreFetch(Controller *self, RequestSemaphoreFetch *request, unsigned ident)
{
  int okay;

  if (((request->agent == INDEX_NULL) ||
       ((! (request->agent < 0)) &&
        (request->agent < self->objects.size) &&
        (self->objects.object[request->agent].table == OBJECT_AGENT) &&
        (self->objects.object[request->agent].index != INDEX_NULL))) &&
      ((! (request->ident < 0)) &&
       (request->ident < self->objects.size) &&
       (self->objects.object[request->ident].table == OBJECT_SEMAPHORE) &&
       (self->objects.object[request->ident].index != INDEX_NULL)))
  {
    unsigned semaphore = self->objects.object[request->ident].index;

    /*----------------------------------------
     * request accepted by this controller
     *----------------------------------------*/
    
    if (self->semaphores.semaphore[semaphore].controller == self ->ident)
    {
      /*----------------------------------------
       * request handled by this controller
       *----------------------------------------*/
      RespondSemaphoreFetch respond;

      okay = ControllerFetchSemaphore(self, semaphore, request->type, &respond.size, (void *)respond.tail);

      respond.status = okay;
      respond.type = request->type;
    
      if ((okay = ControllerIssueRespondSemaphoreFetch(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondSemaphoreFetch failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      if (self->rank == RANK_MAJOR)
      {
        /*----------------------------------------
         * forward request to minor
         *----------------------------------------*/
        int forwarder;

        IDENT_CLR(forwarder);
        IDENT_SET_CONTROLLER(forwarder, self->semaphores.semaphore[semaphore].controller);

        if ((okay = ControllerIssueRequestSemaphoreFetch(self, request, forwarder)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRequestSemaphoreFetch failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {

        if (self->semaphores.semaphore[semaphore].flags == TRUE)
        {

          /*----------------------------------------
           * fetch from cache, respond
           *----------------------------------------*/

          RespondSemaphoreFetch respond;

          okay = ControllerFetchSemaphore(self, semaphore, request->type, &respond.size, (void *)respond.tail);
          
          respond.status = okay;
          respond.type = request->type;

          if ((okay = ControllerIssueRespondSemaphoreFetch(self, &respond, ident)) != SUCCESS)
          {
            DEBUGF(("ControllerIssueRespondSemaphoreFetch failed [0X%08X]\n", okay));
            return okay;
          }
        }
        else
        {
          /*----------------------------------------
           * forward request to major
           *----------------------------------------*/

          if ((okay = ControllerIssueRequestSemaphoreFetch(self, request, ident)) != SUCCESS)
          {
            DEBUGF(("ControllerIssueRequestSemaphoreFetch failed [0X%08X]\n", okay));
            return okay;
          }
        }
      }
    }
  }
  else
  {
    if (self->rank == RANK_MAJOR)
    {
      /*----------------------------------------
       * fail frustrated request
       *----------------------------------------*/

      RespondSemaphoreFetch respond;
	  unsigned semaphore = self->objects.object[request->ident].index;

      respond.status = SE_ERROR_CONTROLLER_NOSUCH_VARIABLE;

      okay = ControllerFetchSemaphore(self, semaphore, request->type, &respond.size, (void *)respond.tail);

      respond.status = okay;
      respond.type = request->type;
    
      if ((okay = ControllerIssueRespondSemaphoreFetch(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondSemaphoreFetch failed [0X%08X]\n", okay));
        return okay;
      }

//      if ((okay = ControllerIssueRespondSemaphoreFetch(self, &respond, ident)) != SUCCESS)
//      {
//          DEBUGF(("ControllerIssueRespondSemaphoreFetch failed [0X%08X]\n", okay));
//          return okay;
//      }
    }
    else
    {
      /*----------------------------------------
       * forward request to major
       *----------------------------------------*/

      if ((okay = ControllerIssueRequestSemaphoreFetch(self, request, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRequestSemaphoreFetch failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerHandleRespondVariableFetch
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondVariableFetch(Controller *self, RespondVariableFetch *respond, unsigned ident)
{
  return ControllerIssueRespondVariableFetch(self, respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRespondSemaphoreFetch
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondSemaphoreFetch(Controller *self, RespondSemaphoreFetch *respond, unsigned ident)
{
  return ControllerIssueRespondSemaphoreFetch(self, respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRequestVariableStore
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestVariableStore(Controller *self, RequestVariableStore *request, unsigned ident)
{
  int i, okay;

  if (((request->agent == INDEX_NULL) ||
       ((! (request->agent < 0)) &&
        (request->agent < self->objects.size) &&
        (self->objects.object[request->agent].table == OBJECT_AGENT) &&
        (self->objects.object[request->agent].index != INDEX_NULL))) &&
      ((! (request->ident < 0)) &&
       (request->ident < self->objects.size) &&
       (self->objects.object[request->ident].table == OBJECT_VARIABLE) &&
       (self->objects.object[request->ident].index != INDEX_NULL)))
  {
    unsigned variable = self->objects.object[request->ident].index;

    /*----------------------------------------
     * request accepted by this controller
     *----------------------------------------*/
    
    if (self->variables.variable[variable].controller == self->ident)
    {
      RespondVariableStore respond;

      /*----------------------------------------
       * store variable value
       *----------------------------------------*/

      okay = ControllerStoreVariable(self, variable, request->type, request->size, (void *)request->tail);

      /*----------------------------------------
       * notify if visible enabled
       *----------------------------------------*/

      if (okay == SUCCESS)
      {
        if (self->variables.variable[variable].enables > 0)
        {
          if (request->agent != IDENT_NULL)
          {
            if ((okay = ControllerNotifyUpdateVariable(self, variable)) != SUCCESS)
            {
                DEBUGF(("ControllerNotifyUpdateVariable failed [0X%08X]\n", okay));
                return okay;
            }
          }
        }
      }

      /*----------------------------------------
       * update cache copies
       *----------------------------------------*/
       
      if (okay == SUCCESS)
      {
        for (i = 0; i < (int) self->variables.variable[variable].n_attacher; i++)
        {
          if (self->variables.variable[variable].attachers[i] != 0)
          {
            if ((self->variables.variable[variable].flags & SE_VARIABLE_SHARE) != SE_VARIABLE_SHARE)
            {
              ControlVariableUpdate control;
              unsigned identc;
            
              IDENT_CLR(identc);
              IDENT_SET_CONTROLLER(identc, self->controllers.controller[i].index);
            
              control.ident = self->variables.variable[variable].object;
              control.type = self->variables.variable[variable].type;

              if ((okay = ControllerFetchVariable(self, variable, control.type, &control.size, control.tail)) != SUCCESS)
              {
                DEBUGF(("ControllerFetchVariable failed [0X%08X]\n", okay));
                return okay;
              }

       
                     if ((okay = ControllerIssueControlVariableUpdate(self, &control, identc)) != SUCCESS)
              {
                DEBUGF(("ControllerIssueControlVariableUpdate failed [0X%08X]\n", okay));
                return okay;
              }
            }
          }
        }
      }

      /*----------------------------------------
       * issue respond
       *----------------------------------------*/

      respond.status = okay;

      if ((okay = ControllerIssueRespondVariableStore(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondVariableStore failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      if (self->rank == RANK_MAJOR)
      {
        /*----------------------------------------
         * forward request to minor
         *----------------------------------------*/
        int forwarder;

        IDENT_CLR(forwarder);
        IDENT_SET_CONTROLLER(forwarder, self->variables.variable[variable].controller);

        if ((okay = ControllerIssueRequestVariableStore(self, request, forwarder)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRequestVariableStore failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /*----------------------------------------
         * store to cache - invalidate ...
         *----------------------------------------*/

        self->variables.variable[variable].flags = FALSE;

        /*----------------------------------------
         * ... and forward to major
         *----------------------------------------*/

        if ((okay = ControllerIssueRequestVariableStore(self, request, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRequestVariableStore failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
  }
  else
  {
    if (self->rank == RANK_MAJOR)
    {
      /*----------------------------------------
       * fail frustrated request
       *----------------------------------------*/
       
      RespondVariableStore respond;

      respond.status = SE_ERROR_CONTROLLER_NOSUCH_VARIABLE;
        
      if ((okay = ControllerIssueRespondVariableStore(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondVariableStore failed [0X%08X]\n", okay));
        return okay;
        }
    }
    else
    {
      /*----------------------------------------
       * forward request to major
       *----------------------------------------*/
      
      if ((okay = ControllerIssueRequestVariableStore(self, request, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRequestVariableStore failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerHandleRequestSemaphoreStore
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestSemaphoreStore(Controller *self, RequestSemaphoreStore *request, unsigned ident)
{
  int okay;

  if (((request->agent == INDEX_NULL) ||
       ((! (request->agent < 0)) &&
        (request->agent < self->objects.size) &&
        (self->objects.object[request->agent].table == OBJECT_AGENT) &&
        (self->objects.object[request->agent].index != INDEX_NULL))) &&
      ((! (request->ident < 0)) &&
       (request->ident < self->objects.size) &&
       (self->objects.object[request->ident].table == OBJECT_SEMAPHORE) &&
       (self->objects.object[request->ident].index != INDEX_NULL)))
  {
    unsigned semaphore = self->objects.object[request->ident].index;

    /*----------------------------------------
     * request accepted by this controller
     *----------------------------------------*/
    
    if (self->semaphores.semaphore[semaphore].controller == self->ident)
    {
      RespondSemaphoreStore respond;

      /*----------------------------------------
       * store variable value
       *----------------------------------------*/

      okay = ControllerStoreSemaphore(self, semaphore, request->type, request->size, (void *)request->tail);

      /*----------------------------------------
       * issue respond
       *----------------------------------------*/

      respond.status = okay;

      if ((okay = ControllerIssueRespondSemaphoreStore(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondSemaphoreStore failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      if (self->rank == RANK_MAJOR)
      {
        /*----------------------------------------
         * forward request to minor
         *----------------------------------------*/
        int forwarder;

        IDENT_CLR(forwarder);
        IDENT_SET_CONTROLLER(forwarder, self->semaphores.semaphore[semaphore].controller);

        if ((okay = ControllerIssueRequestSemaphoreStore(self, request, forwarder)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRequestSemaphoreStore failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /*----------------------------------------
         * store to cache - invalidate ...
         *----------------------------------------*/

        self->semaphores.semaphore[semaphore].flags = FALSE;

        /*----------------------------------------
         * ... and forward to major
         *----------------------------------------*/

        if ((okay = ControllerIssueRequestSemaphoreStore(self, request, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRequestSemaphoreStore failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
  }
  else
  {
    if (self->rank == RANK_MAJOR)
    {
      /*----------------------------------------
       * fail frustrated request
       *----------------------------------------*/
       
      RespondSemaphoreStore respond;

      respond.status = SE_ERROR_CONTROLLER_NOSUCH_VARIABLE;
        
      if ((okay = ControllerIssueRespondSemaphoreStore(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondSemaphoreStore failed [0X%08X]\n", okay));
        return okay;
        }
    }
    else
    {
      /*----------------------------------------
       * forward request to major
       *----------------------------------------*/
      
      if ((okay = ControllerIssueRequestSemaphoreStore(self, request, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRequestSemaphoreStore failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }

  return SUCCESS;
}


/***********************************************************************
 * Function: ControllerHandleRespondVariableFetchAdd
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondVariableFetchAdd(Controller *self, RespondVariableFetchAdd *respond, unsigned ident)
{
  return ControllerIssueRespondVariableFetchAdd(self, respond, ident);
}


/***********************************************************************
 * Function: ControllerHandleRespondVariableStore
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondVariableStore(Controller *self, RespondVariableStore *respond, unsigned ident)
{
  return ControllerIssueRespondVariableStore(self, respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRespondSemaphoreStore
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondSemaphoreStore(Controller *self, RespondSemaphoreStore *respond, unsigned ident)
{
  return ControllerIssueRespondSemaphoreStore(self, respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRequestSemaphoreCreate
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestSemaphoreCreate(Controller *self, RequestSemaphoreCreate *request, unsigned ident)
{
  int okay;

  if (self->rank == RANK_MAJOR)
  {
    if ((! (request->agent < 0)) &&
        (request->agent < self->objects.size) &&
        (self->objects.object[request->agent].table == OBJECT_AGENT) &&
        (self->objects.object[request->agent].index != INDEX_NULL))
    {
      RespondSemaphoreCreate respond;
      unsigned agent = self->objects.object[request->agent].index;
      unsigned controller = IDENT_GET_CONTROLLER(ident);
      unsigned semaphore;

      /*----------------------------------------
       * create semaphore object
       *----------------------------------------*/

      if ((okay = ControllerCreateSemaphore(self, INDEX_NULL, agent, request->symbol, request->flags, &semaphore)) != SUCCESS)
      {
        DEBUGF(("ControllerCreateSemaphore failed [0X%08X]\n", okay));
        return okay;
      }

      /*----------------------------------------
       * set semaphore controller
       *----------------------------------------*/
    
      if ((self->semaphores.semaphore[semaphore].flags & SE_SEMAPHORE_SHARE) == SE_SEMAPHORE_LOCAL)
      {
        self->semaphores.semaphore[semaphore].controller = controller;
      }

      /*----------------------------------------
       * implicit attach if this is controller
       *----------------------------------------*/

      if (self->semaphores.semaphore[semaphore].controller == self->ident)
      {
        self->semaphores.semaphore[semaphore].attachers[controller]++;
      }

      /*----------------------------------------
       * trace if visible
       *----------------------------------------*/

      if (self->semaphores.semaphore[semaphore].visible &&
          (self->semaphores.semaphore[semaphore].agent == INDEX_NULL || self->agents.agent[self->semaphores.semaphore[semaphore].agent].visible))
      {
        if ((okay = ControllerProfileCreateSemaphore(self, semaphore)) != SUCCESS)
        {
          DEBUGF(("ControllerProfileCreateSemaphore failed [0X%08X]\n", okay));
          return okay;
        }
      }

      /*----------------------------------------
       * notify if visible
       *----------------------------------------*/

      if (self->semaphores.semaphore[semaphore].visible &&
          (self->semaphores.semaphore[semaphore].agent == INDEX_NULL || self->agents.agent[self->semaphores.semaphore[semaphore].agent].enables > 0))
      {
        if ((okay = ControllerNotifyCreateSemaphore(self, semaphore)) != SUCCESS)
        {
          DEBUGF(("ControllerNotifyCreateSemaphore failed [0X%08X]\n", okay));
          return okay;
        }
      }

      /*----------------------------------------
       * issue respond
       *----------------------------------------*/

      respond.status = SUCCESS;
      respond.ident  = self->semaphores.semaphore[semaphore].object;
      respond.agent  = self->semaphores.semaphore[semaphore].agent;
      respond.flags  = request->flags;

      if (self->semaphores.semaphore[semaphore].enables > 0)
      {
        respond.flags |= DELEGATE_ENABLE;
      }

      if ((okay = ControllerIssueRespondSemaphoreCreate(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondSemaphoreCreate failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      RespondSemaphoreCreate respond;

      respond.status = SUCCESS;

      if ((okay = ControllerIssueRespondSemaphoreCreate(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondSemaphoreCreate failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }
  else
  {
    if ((okay = ControllerIssueRequestSemaphoreCreate(self, request, ident)) != SUCCESS)
    {
      DEBUGF(("ControllerIssueRequestSemaphoreCreate failed [0X%08X]\n", okay));
      return okay;
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerHandleRespondSemaphoreCreate
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondSemaphoreCreate(Controller *self, RespondSemaphoreCreate *respond, unsigned ident)
{
  if (respond->status == SUCCESS)
  {
    if ((respond->flags & SE_SEMAPHORE_SHARE) == SE_SEMAPHORE_LOCAL)
    {
      unsigned semaphore;
      int okay;

      if ((okay = ControllerCreateSemaphore(self, respond->ident, respond->agent, INDEX_NULL, respond->flags, &semaphore)) != SUCCESS)
      {
        DEBUGF(("ControllerCreateSemaphore failed [0X%08X]\n", okay));
        return okay;
      }
    
      self->semaphores.semaphore[semaphore].controller = self->ident;
    }
  }
  
  return ControllerIssueRespondSemaphoreCreate(self, respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRequestSemaphoreAttach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestSemaphoreAttach(Controller *self, RequestSemaphoreAttach *request, unsigned ident)
{
  int okay;

  if (((request->agent == INDEX_NULL) ||
       ((! (request->agent < 0)) &&
        (request->agent < self->objects.size) &&
        (self->objects.object[request->agent].table == OBJECT_AGENT) &&
        (self->objects.object[request->agent].index != INDEX_NULL))) &&
      ((! (request->ident < 0)) &&
       (request->ident < self->objects.size) &&
       (self->objects.object[request->ident].table == OBJECT_SEMAPHORE) &&
       (self->objects.object[request->ident].index != INDEX_NULL)))
  {
    unsigned semaphore = self->objects.object[request->ident].index;

    if (self->semaphores.semaphore[semaphore].controller == self->ident)
    {
      if (ident == IDENT_NULL)
      {
        /* user enable
         * increment enable count
         * send request respond
         */
        RespondSemaphoreAttach respond;

        if (self->semaphores.semaphore[semaphore].enables == 0)
        {
          if ((okay = ControllerNotifyUpdateSemaphore(self, semaphore)) != SUCCESS)
          {
           DEBUGF(("ControllerNotifyUpdateSemaphore failed [0X%08X]\n", okay));
            return okay;
          }
        }
       
        self->semaphores.semaphore[semaphore].enables++;

        respond.status = SUCCESS;

        if ((okay = ControllerIssueRespondSemaphoreAttach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondSemaphoreAttach failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /* agent attach
         * increment attach count unless minor
         * send request respond
         */
        RespondSemaphoreAttach respond;
        unsigned controller = IDENT_GET_CONTROLLER(ident);

        if (self->rank == RANK_MAJOR)
        {
          self->semaphores.semaphore[semaphore].attachers[controller]++;
        }
          
        respond.status = SUCCESS;

        if ((okay = ControllerIssueRespondSemaphoreAttach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondSemaphoreAttach failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
    else
    {
      if (self->rank == RANK_MAJOR)
      {
        /* forward request to minor */
        int forwarder;
      
        IDENT_CLR(forwarder);
        IDENT_SET_CONTROLLER(forwarder, self->semaphores.semaphore[semaphore].controller);
      
        if ((okay = ControllerIssueRequestSemaphoreAttach(self, request, forwarder)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRequestSemaphoreAttach failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /* fail frustrated request */
        RespondSemaphoreAttach respond;
      
        respond.status = SE_ERROR_CONTROLLER_NOSUCH_SEMAPHORE;
    
        if ((okay = ControllerIssueRespondSemaphoreAttach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondSemaphoreAttach failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
  }
  else
  {
    if (self->rank == RANK_MAJOR)
    {
      /* fail frustrated request */
      RespondSemaphoreAttach respond;
      
      respond.status = SE_ERROR_CONTROLLER_NOSUCH_SEMAPHORE;
    
      if ((okay = ControllerIssueRespondSemaphoreAttach(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondSemaphoreAttach failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      /* forward request to major */
      if ((okay = ControllerIssueRequestSemaphoreAttach(self, request, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRequestSemaphoreAttach failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerHandleRespondSemaphoreAttach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondSemaphoreAttach(Controller *self, RespondSemaphoreAttach *respond, unsigned ident)
{
  return ControllerIssueRespondSemaphoreAttach(self, respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRequestSemaphoreDetach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestSemaphoreDetach(Controller *self, RequestSemaphoreDetach *request, unsigned ident)
{
  int okay;

  if (((request->agent == INDEX_NULL) ||
       ((! (request->agent < 0)) &&
        (request->agent < self->objects.size) &&
        (self->objects.object[request->agent].table == OBJECT_AGENT) &&
        (self->objects.object[request->agent].index != INDEX_NULL))) &&
      ((! (request->ident < 0)) &&
       (request->ident < self->objects.size) &&
       (self->objects.object[request->ident].table == OBJECT_SEMAPHORE) &&
       (self->objects.object[request->ident].index != INDEX_NULL)))
  {
    unsigned semaphore = self->objects.object[request->ident].index;

    if (self->semaphores.semaphore[semaphore].controller == self->ident)
    {
      if (ident == IDENT_NULL)
      {
        /* user disable
         * decrement enable count
         * send request respond
         */
        RespondSemaphoreDetach respond;
        
        self->semaphores.semaphore[semaphore].enables--;

        respond.status = SUCCESS;

        if ((okay = ControllerIssueRespondSemaphoreDetach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondSemaphoreDetach failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /* agent detach
         * decrement attach count unless minor
         * send request respond
         */
        RespondSemaphoreDetach respond;
        unsigned controller = IDENT_GET_CONTROLLER(ident);

        if (self->rank == RANK_MAJOR)
        {
          self->semaphores.semaphore[semaphore].attachers[controller]--;
        }
          
        respond.status = SUCCESS;

        if ((okay = ControllerIssueRespondSemaphoreDetach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondSemaphoreDetach failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
    else
    {
      if (self->rank == RANK_MAJOR)
      {
        /* forward request to minor */
        int forwarder;
      
        IDENT_CLR(forwarder);
        IDENT_SET_CONTROLLER(forwarder, self->semaphores.semaphore[semaphore].controller);
      
        if ((okay = ControllerIssueRequestSemaphoreDetach(self, request, forwarder)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRequestSemaphoreDetach failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /* fail frustrated request */
        RespondSemaphoreDetach respond;
      
        respond.status = SE_ERROR_CONTROLLER_NOSUCH_SEMAPHORE;
    
        if ((okay = ControllerIssueRespondSemaphoreDetach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondSemaphoreDetach failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
  }
  else
  {
    if (self->rank == RANK_MAJOR)
    {
      /* fail frustrated request */
      RespondSemaphoreDetach respond;
      
      respond.status = SE_ERROR_CONTROLLER_NOSUCH_SEMAPHORE;
    
      if ((okay = ControllerIssueRespondSemaphoreDetach(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondSemaphoreDetach failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      /* forward request to major */
      if ((okay = ControllerIssueRequestSemaphoreDetach(self, request, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRequestSemaphoreDetach failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerHandleRespondSemaphoreDetach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondSemaphoreDetach(Controller *self, RespondSemaphoreDetach *respond, unsigned ident)
{
  return ControllerIssueRespondSemaphoreDetach(self, respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRequestSemaphoreDelete
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestSemaphoreDelete(Controller *self, RequestSemaphoreDelete *request, unsigned ident)
{
  int okay;

  if (self->rank == RANK_MAJOR)
  {
    if ((! (request->agent < 0)) &&
        (request->agent < self->objects.size) &&
        (self->objects.object[request->agent].table == OBJECT_AGENT) &&
        (self->objects.object[request->agent].index != INDEX_NULL) &&
        (! (request->ident < 0)) &&
        (request->ident < self->objects.size) &&
        (self->objects.object[request->ident].table == OBJECT_SEMAPHORE) &&
        (self->objects.object[request->ident].index != INDEX_NULL))
    {
      RespondSemaphoreDelete respond;
      unsigned semaphore = self->objects.object[request->ident].index;
      
      /*----------------------------------------
       * trace if visible
       *----------------------------------------*/
      
      if (self->semaphores.semaphore[semaphore].visible &&
          (self->semaphores.semaphore[semaphore].agent == INDEX_NULL || self->agents.agent[self->semaphores.semaphore[semaphore].agent].visible))
      {
        if ((okay = ControllerProfileDeleteSemaphore(self, semaphore)) != SUCCESS)
        {
          DEBUGF(("ControllerProfileDeleteSemaphore failed [0X%08X]\n", okay));
          return okay;
        }
      }
      
      /*----------------------------------------
       * notify if visible enabled
       *----------------------------------------*/
      
      if (self->semaphores.semaphore[semaphore].visible &&
          (self->semaphores.semaphore[semaphore].agent == INDEX_NULL || self->agents.agent[self->semaphores.semaphore[semaphore].agent].enables > 0))
      {
        if ((okay = ControllerNotifyDeleteSemaphore(self, semaphore)) != SUCCESS)
        {
          DEBUGF(("ControllerNotifyDeleteSemaphore failed [0X%08X]\n", okay));
          return okay;
        }
      }

      /*----------------------------------------
       * delete semaphore object
       *----------------------------------------*/

      if ((okay = ControllerDeleteSemaphore(self, semaphore)) != SUCCESS)
      {
        DEBUGF(("ControllerDeleteSemaphore failed [0X%08X]\n", okay));
        return okay;
      }

      /*----------------------------------------
       * issue respond
       *----------------------------------------*/

      respond.status = SUCCESS;
      respond.ident  = request->ident;

      if ((okay = ControllerIssueRespondSemaphoreDelete(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondSemaphoreDelete failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      RespondSemaphoreDelete respond;

      respond.status = SE_ERROR_CONTROLLER_NOSUCH_SEMAPHORE;
      respond.ident  = request->ident;

      if ((okay = ControllerIssueRespondSemaphoreDelete(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondSemaphoreDelete failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }
  else
  {
    if ((okay = ControllerIssueRequestSemaphoreDelete(self, request, ident)) != SUCCESS)
    {
      DEBUGF(("ControllerIssueRequestSemaphoreDelete failed [0X%08X]\n", okay));
      return okay;
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerHandleRespondSemaphoreDelete
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondSemaphoreDelete(Controller *self, RespondSemaphoreDelete *respond, unsigned ident)
{
  if (respond->status == SUCCESS)
  {
    unsigned semaphore;
    int okay;

    if ((semaphore = self->objects.object[respond->ident].index) != INDEX_NULL)
    {
      if ((okay = ControllerDeleteSemaphore(self, semaphore)) != SUCCESS)
      {
        DEBUGF(("ControllerDeleteSemaphore failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }
  
  return ControllerIssueRespondSemaphoreDelete(self, respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRequestSemaphoreSignal
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestSemaphoreSignal(Controller *self, RequestSemaphoreSignal *request, unsigned ident)
{
  int okay;
  unsigned count, await;

  if (((request->agent == INDEX_NULL) ||
       ((! (request->agent < 0)) &&
        (request->agent < self->objects.size) &&
        (self->objects.object[request->agent].table == OBJECT_AGENT) &&
        (self->objects.object[request->agent].index != INDEX_NULL))) &&
      ((! (request->ident < 0)) &&
       (request->ident < self->objects.size) &&
       (self->objects.object[request->ident].table == OBJECT_SEMAPHORE) &&
       (self->objects.object[request->ident].index != INDEX_NULL)))
  {
    unsigned semaphore = self->objects.object[request->ident].index;

    /*----------------------------------------
     * request accepted by this controller
     *----------------------------------------*/

    if (self->semaphores.semaphore[semaphore].controller == self->ident)
    {
      /*----------------------------------------
       * request handled by this controller
       *----------------------------------------*/
      RespondSemaphoreSignal respond;

      if (! (request->count < 0))
      {
	/*----------------------------------------
	 * signal semaphore
	 *----------------------------------------*/

	count = self->semaphores.semaphore[semaphore].count;
    await = self->semaphores.semaphore[semaphore].await;
      
	if ((okay = ControllerSignalSemaphore(self, semaphore, request->count)) != SUCCESS)
	{
	  DEBUGF(("ControllerSignalSemaphore failed [0X%08X]\n", okay));
	  return okay;
	}
  
	/*----------------------------------------
	 * process semaphore queue
	 *----------------------------------------*/

	if ((okay = ControllerProcessSemaphore(self, semaphore)) != SUCCESS)
	{
	  DEBUGF(("ControllerProcessSemaphore failed [0X%08X]\n", okay));
	  return okay;
	}

	/*----------------------------------------
	 * notify if visible enabled
	 *----------------------------------------*/

	if ((count != self->semaphores.semaphore[semaphore].count) ||
        (await != self->semaphores.semaphore[semaphore].await))
	{
	  if (self->semaphores.semaphore[semaphore].enables > 0)
	  {
        if (request->agent != INDEX_NULL)
        {
	        if ((okay = ControllerNotifyUpdateSemaphore(self, semaphore)) != SUCCESS)
	        {
	            DEBUGF(("ControllerNotifyUpdateSemaphore failed [0X%08X]\n", okay));
	            return okay;
            }
	    }
	  }
	}
	
	/*----------------------------------------
	 * issue respond
	 *----------------------------------------*/
	
	respond.status = SUCCESS;
	
	if ((okay = ControllerIssueRespondSemaphoreSignal(self, &respond, ident)) != SUCCESS)
	{
	  DEBUGF(("ControllerIssueRespondSemaphoreSignal failed [0X%08X]\n", okay));
	  return okay;
	}
      }
      else
      {
	respond.status = SE_ERROR_CONTROLLER_NOSUCH_SEMAPHORE;
	
	if ((okay = ControllerIssueRespondSemaphoreSignal(self, &respond, ident)) != SUCCESS)
	{
	  DEBUGF(("ControllerIssueRespondSemaphoreSignal failed [0X%08X]\n", okay));
	  return okay;
	}
      }
    }
    else
    {
      if (self->rank == RANK_MAJOR)
      {
        /*----------------------------------------
         * forward request to minor
         *----------------------------------------*/
        int forwarder;

        IDENT_CLR(forwarder);
        IDENT_SET_CONTROLLER(forwarder, self->semaphores.semaphore[semaphore].controller);

        if ((okay = ControllerIssueRequestSemaphoreSignal(self, request, forwarder)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRequestSemaphoreSignal failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /*----------------------------------------
         * fail frustrated request
         *----------------------------------------*/
        RespondSemaphoreSignal respond;
        
        respond.status = SE_ERROR_CONTROLLER_NOSUCH_SEMAPHORE;
    
        if ((okay = ControllerIssueRespondSemaphoreSignal(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondSemaphoreSignal failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
  }
  else
  {
    if (self->rank == RANK_MAJOR)
    {
      /*----------------------------------------
       * reject frustrated request
       *----------------------------------------*/
      RespondSemaphoreSignal respond;

      respond.status = SE_ERROR_CONTROLLER_NOSUCH_SEMAPHORE;
    
      if ((okay = ControllerIssueRespondSemaphoreSignal(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondSemaphoreSignal failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      /*----------------------------------------
       * forward request to major
       *----------------------------------------*/

      if ((okay = ControllerIssueRequestSemaphoreSignal(self, request, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRequestSemaphoreSignal failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerHandleRespondSemaphoreSignal
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondSemaphoreSignal(Controller *self, RespondSemaphoreSignal *respond, unsigned ident)
{
  return ControllerIssueRespondSemaphoreSignal(self, respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRequestSemaphoreWait
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestSemaphoreWait(Controller *self, RequestSemaphoreWait *request, unsigned ident)
{
  int okay;
  unsigned count, await;

  if (((! (request->agent < 0)) &&
       (request->agent < self->objects.size) &&
       (self->objects.object[request->agent].table == OBJECT_AGENT) &&
       (self->objects.object[request->agent].index != INDEX_NULL)) &&
      ((! (request->ident < 0)) &&
       (request->ident < self->objects.size) &&
       (self->objects.object[request->ident].table == OBJECT_SEMAPHORE) &&
       (self->objects.object[request->ident].index != INDEX_NULL)))
  {
    unsigned semaphore = self->objects.object[request->ident].index;

    /*----------------------------------------
     * request accepted by this controller
     *----------------------------------------*/

    if (self->semaphores.semaphore[semaphore].controller == self->ident)
    {
      unsigned agent = self->objects.object[request->agent].index;

      if (! (request->count < 0))
      {
      
	/*----------------------------------------
	 * request handled by this controller
	 *----------------------------------------*/

	count = self->semaphores.semaphore[semaphore].count;
    await = self->semaphores.semaphore[semaphore].await;

	if ((okay = ControllerWaitSemaphore(self, agent, semaphore, request->count)) != SUCCESS)
	{
	  DEBUGF(("ControllerWaitSemaphore failed [0X%08X]\n", okay));
	  return okay;
	}

	/*----------------------------------------
	 * process semaphore wait list
	 *----------------------------------------*/
  
	if ((okay = ControllerProcessSemaphore(self, semaphore)) != SUCCESS)
	{
	  DEBUGF(("ControllerProcessSemaphore failed [0X%08X]\n", okay));
	  return okay;
	}

	/*----------------------------------------
	 * notify if visible enabled
	 *----------------------------------------*/

	if ((count != self->semaphores.semaphore[semaphore].count) ||
        (await != self->semaphores.semaphore[semaphore].await))
	{
	  if (self->semaphores.semaphore[semaphore].enables > 0)
	  {
        if (request->agent != INDEX_NULL)
        {
	        if ((okay = ControllerNotifyUpdateSemaphore(self, semaphore)) != SUCCESS)
	        {
		        DEBUGF(("ControllerNotifyUpdateSemaphore failed [0X%08X]\n", okay));
		        return okay;
	        }
        }
	  }
	}
 }
      else
      {
        RespondSemaphoreWait respond;
        
        respond.status = SE_ERROR_CONTROLLER_NOSUCH_SEMAPHORE;
    
        if ((okay = ControllerIssueRespondSemaphoreWait(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondSemaphoreWait failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
    else
    {
      if (self->rank == RANK_MAJOR)
      {
        /*----------------------------------------
         * forward request to minor
         *----------------------------------------*/
        int forwarder;

        IDENT_CLR(forwarder);
        IDENT_SET_CONTROLLER(forwarder, self->semaphores.semaphore[semaphore].controller);

        if ((okay = ControllerIssueRequestSemaphoreWait(self, request, forwarder)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRequestSemaphoreWait failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /*----------------------------------------
         * fail frustrated request
         *----------------------------------------*/
        RespondSemaphoreWait respond;
        
        respond.status = SE_ERROR_CONTROLLER_NOSUCH_SEMAPHORE;
    
        if ((okay = ControllerIssueRespondSemaphoreWait(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondSemaphoreWait failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
  }
  else
  {
    if (self->rank == RANK_MAJOR)
    {
      /*----------------------------------------
       * reject frustrated request
       *----------------------------------------*/
      RespondSemaphoreWait respond;

      respond.status = SE_ERROR_CONTROLLER_NOSUCH_SEMAPHORE;
    
      if ((okay = ControllerIssueRespondSemaphoreWait(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondSemaphoreWait failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      /*----------------------------------------
       * forward request to major
       *----------------------------------------*/

      if ((okay = ControllerIssueRequestSemaphoreWait(self, request, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRequestSemaphoreWait failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerHandleRespondSemaphoreWait
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondSemaphoreWait(Controller *self, RespondSemaphoreWait *respond, unsigned ident)
{
  return ControllerIssueRespondSemaphoreWait(self, respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRequestSpawnAttach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestSpawnAttach(Controller *self, RequestSpawnAttach *request, unsigned ident)
{
  int okay;

  if ((request->agent == INDEX_NULL) && 
      ((! (request->ident < 0)) &&
       (request->ident < self->objects.size) &&
       (self->objects.object[request->ident].table == OBJECT_SPAWN) &&
       (self->objects.object[request->ident].index != INDEX_NULL)))
  {
    unsigned spawn = self->objects.object[request->ident].index;

    if (self->spawns.spawn[spawn].controller == self->ident)
    {
      if (ident == IDENT_NULL)
      {
        /* user enable
         * send agents if not enabled
         * increment enable count
         * send request respond
         */
        RespondSpawnAttach respond;
        
        if (self->spawns.spawn[spawn].enables == 0)
        {
          int i;

          for (i = 0; i < (int) self->agents.size; i++)
          {
            if ((self->agents.agent[i].object != INDEX_NULL) &&
                (self->agents.agent[i].visible == TRUE) && 
                (self->agents.agent[i].spawn == spawn))
            {
              if ((okay = ControllerNotifyStartAgent(self, i)) != SUCCESS)
              {
                DEBUGF(("ControllerNotifyStartAgent failed [0X%08X]\n", okay));
                return okay;
              }
            }
          }
        }

        self->spawns.spawn[spawn].enables++;

        respond.status = SUCCESS;

        if ((okay = ControllerIssueRespondSpawnAttach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondSpawnAttach failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /* agent attach
         * fail request
         */
        RespondSpawnAttach respond;

        respond.status = SE_ERROR_CONTROLLER_NOSUCH_SPAWN;

        if ((okay = ControllerIssueRespondSpawnAttach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondSpawnAttach failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
    else
    {
      if (self->rank == RANK_MAJOR)
      {
        /* forward request to minor */
        int forwarder;
      
        IDENT_CLR(forwarder);
        IDENT_SET_CONTROLLER(forwarder, self->spawns.spawn[spawn].controller);
      
        if ((okay = ControllerIssueRequestSpawnAttach(self, request, forwarder)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRequestSpawnAttach failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /* fail frustrated request */
        RespondSpawnAttach respond;
      
        respond.status = SE_ERROR_CONTROLLER_NOSUCH_SPAWN;
    
        if ((okay = ControllerIssueRespondSpawnAttach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondSpawnAttach failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
  }
  else
  {
    if (self->rank == RANK_MAJOR)
    {
      /* fail frustrated request */
      RespondSpawnAttach respond;
      
      respond.status = SE_ERROR_CONTROLLER_NOSUCH_SPAWN;
    
      if ((okay = ControllerIssueRespondSpawnAttach(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondSpawnAttach failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      /* forward request to major */
      if ((okay = ControllerIssueRequestSpawnAttach(self, request, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRequestSpawnAttach failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerHandleRespondSpawnAttach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondSpawnAttach(Controller *self, RespondSpawnAttach *respond, unsigned ident)
{
  return ControllerIssueRespondSpawnAttach(self, respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRequestSpawnDetach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestSpawnDetach(Controller *self, RequestSpawnDetach *request, unsigned ident)
{
  int okay;

  if ((request->agent == INDEX_NULL) && 
      ((! (request->ident < 0)) &&
       (request->ident < self->objects.size) &&
       (self->objects.object[request->ident].table == OBJECT_SPAWN) &&
       (self->objects.object[request->ident].index != INDEX_NULL)))
  {
    unsigned spawn = self->objects.object[request->ident].index;

    if (self->spawns.spawn[spawn].controller == self->ident)
    {
      if (ident == IDENT_NULL)
      {
        /* user disable
         * decrement enable count
         * send request respond
         */
        RespondSpawnDetach respond;
        
        self->spawns.spawn[spawn].enables--;

        respond.status = SUCCESS;

        if ((okay = ControllerIssueRespondSpawnDetach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondSpawnDetach failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /* agent detach
         * fail request
         */
        RespondSpawnDetach respond;
      
        respond.status = SE_ERROR_CONTROLLER_NOSUCH_SPAWN;
    
        if ((okay = ControllerIssueRespondSpawnDetach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondSpawnDetach failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
    else
    {
      if (self->rank == RANK_MAJOR)
      {
        /* forward request to minor */
        int forwarder;
      
        IDENT_CLR(forwarder);
        IDENT_SET_CONTROLLER(forwarder, self->spawns.spawn[spawn].controller);
      
        if ((okay = ControllerIssueRequestSpawnDetach(self, request, forwarder)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRequestSpawnDetach failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /* fail frustrated request */
        RespondSpawnDetach respond;
      
        respond.status = SE_ERROR_CONTROLLER_NOSUCH_SPAWN;
    
        if ((okay = ControllerIssueRespondSpawnDetach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondSpawnDetach failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
  }
  else
  {
    if (self->rank == RANK_MAJOR)
    {
      /* fail frustrated request */
      RespondSpawnDetach respond;
      
      respond.status = SE_ERROR_CONTROLLER_NOSUCH_SPAWN;
    
      if ((okay = ControllerIssueRespondSpawnDetach(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondSpawnDetach failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      /* forward request to major */
      if ((okay = ControllerIssueRequestSpawnDetach(self, request, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRequestSpawnDetach failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerHandleRespondSpawnDetach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondSpawnDetach(Controller *self, RespondSpawnDetach *respond, unsigned ident)
{
  return ControllerIssueRespondSpawnDetach(self, respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRequestAgentAttach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestAgentAttach(Controller *self, RequestAgentAttach *request, unsigned ident)
{
  int okay;

  if ((request->agent == INDEX_NULL) && 
      ((! (request->ident < 0)) &&
       (request->ident < self->objects.size) &&
       (self->objects.object[request->ident].table == OBJECT_AGENT) &&
       (self->objects.object[request->ident].index != INDEX_NULL)))
  {
    unsigned agent = self->objects.object[request->ident].index;

    if (self->agents.agent[agent].controller == self->ident)
    {
      if (ident == IDENT_NULL)
      {
        /* user enable
         * send children if not enabled
         * increment enable count
         * send request respond
         */
        RespondAgentAttach respond;
        
        if (self->agents.agent[agent].enables == 0)
        {
          int i;

          for (i = 0; i < (int) self->spawns.size; i++)
          {
            if ((self->spawns.spawn[i].object != INDEX_NULL) &&
                (self->spawns.spawn[i].visible == TRUE) &&
                (self->spawns.spawn[i].agent == (int)agent))
            {
              if ((okay = ControllerNotifyCreateSpawn(self, i)) != SUCCESS)
              {
                DEBUGF(("ControllerNotifyCreateSpawn failed [0X%08X]\n", okay));
                return okay;
              }
            }
          }

          for (i = 0; i < (int) self->semaphores.size; i++)
          {
            if ((self->semaphores.semaphore[i].object != INDEX_NULL) &&
                (self->semaphores.semaphore[i].visible == TRUE) &&
                (self->semaphores.semaphore[i].agent == (int)agent))
            {
              if ((okay = ControllerNotifyCreateSemaphore(self, i)) != SUCCESS)
              {
                DEBUGF(("ControllerNotifyCreateSemaphore failed [0X%08X]\n", okay));
                return okay;
              }
            }
          }

          for (i = 0; i < (int) self->variables.size; i++)
          {
            if ((self->variables.variable[i].object != INDEX_NULL) &&
                (self->variables.variable[i].visible == TRUE) &&
                (self->variables.variable[i].agent == (int)agent))
            {
              if ((okay = ControllerNotifyCreateVariable(self, i)) != SUCCESS)
              {
                DEBUGF(("ControllerNotifyCreateVariable failed [0X%08X]\n", okay));
                return okay;
              }

              if (self->variables.variable[i].type != SE_UNDEF_T)
              {
                if ((okay = ControllerNotifyUpdateVariable(self, i)) != SUCCESS)
                {
                  DEBUGF(("ControllerNotifyUpdateVariable failed [0X%08X]\n", okay));
                  return okay;
                }
              }
            }
          }
        }

        self->agents.agent[agent].enables++;

        respond.status = SUCCESS;

        if ((okay = ControllerIssueRespondAgentAttach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondAgentAttach failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /* agent attach
         * fail request
         */
        RespondAgentAttach respond;

        respond.status = SE_ERROR_CONTROLLER_NOSUCH_AGENT;

        if ((okay = ControllerIssueRespondAgentAttach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondAgentAttach failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
    else
    {
      if (self->rank == RANK_MAJOR)
      {
        /* forward request to minor */
        int forwarder;
      
        IDENT_CLR(forwarder);
        IDENT_SET_CONTROLLER(forwarder, self->agents.agent[agent].controller);
      
        if ((okay = ControllerIssueRequestAgentAttach(self, request, forwarder)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRequestAgentAttach failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /* fail frustrated request */
        RespondAgentAttach respond;
      
        respond.status = SE_ERROR_CONTROLLER_NOSUCH_AGENT;
    
        if ((okay = ControllerIssueRespondAgentAttach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondAgentAttach failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
  }
  else
  {
    if (self->rank == RANK_MAJOR)
    {
      /* fail frustrated request */
      RespondAgentAttach respond;
      
      respond.status = SE_ERROR_CONTROLLER_NOSUCH_AGENT;
    
      if ((okay = ControllerIssueRespondAgentAttach(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondAgentAttach failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      /* forward request to major */
      if ((okay = ControllerIssueRequestAgentAttach(self, request, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRequestAgentAttach failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerHandleRespondAgentAttach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondAgentAttach(Controller *self, RespondAgentAttach *respond, unsigned ident)
{
  return ControllerIssueRespondAgentAttach(self, respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRequestAgentDetach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestAgentDetach(Controller *self, RequestAgentDetach *request, unsigned ident)
{
  int okay;

  if ((request->agent == INDEX_NULL) && 
      ((! (request->ident < 0)) &&
       (request->ident < self->objects.size) &&
       (self->objects.object[request->ident].table == OBJECT_AGENT) &&
       (self->objects.object[request->ident].index != INDEX_NULL)))
  {
    unsigned agent = self->objects.object[request->ident].index;

    if (self->agents.agent[agent].controller == self->ident)
    {
      if (ident == IDENT_NULL)
      {
        /* user disable
         * decrement enable count
         * send request respond
         */
        RespondAgentDetach respond;
        
        self->agents.agent[agent].enables--;

        respond.status = SUCCESS;

        if ((okay = ControllerIssueRespondAgentDetach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondAgentDetach failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /* agent detach
         * fail request
         */
        RespondAgentDetach respond;
      
        respond.status = SE_ERROR_CONTROLLER_NOSUCH_AGENT;
    
        if ((okay = ControllerIssueRespondAgentDetach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondAgentDetach failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
    else
    {
      if (self->rank == RANK_MAJOR)
      {
        /* forward request to minor */
        int forwarder;
      
        IDENT_CLR(forwarder);
        IDENT_SET_CONTROLLER(forwarder, self->agents.agent[agent].controller);
      
        if ((okay = ControllerIssueRequestAgentDetach(self, request, forwarder)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRequestAgentDetach failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        /* fail frustrated request */
        RespondAgentDetach respond;
      
        respond.status = SE_ERROR_CONTROLLER_NOSUCH_AGENT;
    
        if ((okay = ControllerIssueRespondAgentDetach(self, &respond, ident)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueRespondAgentDetach failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
  }
  else
  {
    if (self->rank == RANK_MAJOR)
    {
      /* fail frustrated request */
      RespondAgentDetach respond;
      
      respond.status = SE_ERROR_CONTROLLER_NOSUCH_AGENT;
    
      if ((okay = ControllerIssueRespondAgentDetach(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondAgentDetach failed [0X%08X]\n", okay));
        return okay;
      }
    }
    else
    {
      /* forward request to major */
      if ((okay = ControllerIssueRequestAgentDetach(self, request, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRequestAgentDetach failed [0X%08X]\n", okay));
        return okay;
      }
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerHandleRespondAgentDetach
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondAgentDetach(Controller *self, RespondAgentDetach *respond, unsigned ident)
{
  return ControllerIssueRespondAgentDetach(self, respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRequestProgramStart
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestProgramStart(Controller *self, RequestProgramStart *request, unsigned ident)
{
  RespondProgramStart respond;
  int okay;

  if ((request->agent == INDEX_NULL) &&
      (self->root == INDEX_NULL))
  {
    if ((okay = ControllerStartProgram(self)) != SUCCESS)
    {
      DEBUGF(("ControllerStartProgram failed [0X%08X]\n", okay));
      return okay;
    }

    respond.status = SUCCESS;
  }
  else
  {
    DEBUGF(("Failing RequestProgramStart from %d root %d\n", request->agent, self->root));
    respond.status = SE_ERROR_CONTROLLER_CANNOT_START;
  }

  return ControllerIssueRespondProgramStart(self, &respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRespondProgramStart
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondProgramStart(Controller *self, RespondProgramStart *respond, unsigned ident)
{
  return SE_ERROR_CONTROLLER_ILLEGAL_RESPOND;
}

/***********************************************************************
 * Function: ControllerHandleRequestProgramAbort
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestProgramAbort(Controller *self, RequestProgramAbort *request, unsigned ident)
{
  int okay;

  if (self->rank == RANK_MAJOR)
  {
    RespondProgramAbort respond;

    if ((request->agent == INDEX_NULL) && (self->root != INDEX_NULL))
    {
      /* request agent is external and root spawn exists */
      if ((self->spawns.spawn[self->root].spawn == self->spawns.spawn[self->root].count) &&
	  (self->spawns.spawn[self->root].exits != self->spawns.spawn[self->root].count))
      {
	    /* program has started and not finished */
	    if ((okay = ControllerAbortProgram(self)) != SUCCESS)
	    {
	      DEBUGF(("ControllerAbortProgram failed [0X%08X]\n", okay));
	      return okay;
	    }

	    respond.status = SUCCESS;
      }
      else
      {
	    respond.status = SE_ERROR_CONTROLLER_CANNOT_ABORT;
      }
    }
    else
    {
      respond.status = SE_ERROR_CONTROLLER_ILLEGAL_REQUEST;
    }

    okay = ControllerIssueRespondProgramAbort(self, &respond, ident);

    return okay;
  }
  else
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }

}

/***********************************************************************
 * Function: ControllerHandleRespondProgramAbort
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondProgramAbort(Controller *self, RespondProgramAbort *respond, unsigned ident)
{
  return SE_ERROR_CONTROLLER_ILLEGAL_RESPOND;
}

/***********************************************************************
 * Function: ControllerHandleRequestProgramSuspend
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestProgramSuspend(Controller *self, RequestProgramSuspend *request, unsigned ident)
{
  RespondProgramSuspend respond;

  if (request->agent != INDEX_NULL)
  {
    respond.status = SE_ERROR_CONTROLLER_ILLEGAL_REQUEST;
  }
  else
  {
    respond.status = SE_ERROR_CONTROLLER_CANNOT_SUSPEND;
  }

  return ControllerIssueRespondProgramSuspend(self, &respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRespondProgramSuspend
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondProgramSuspend(Controller *self, RespondProgramSuspend *respond, unsigned ident)
{
  return SE_ERROR_CONTROLLER_ILLEGAL_RESPOND;
}

/***********************************************************************
 * Function: ControllerHandleRequestProgramContinue
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestProgramContinue(Controller *self, RequestProgramContinue *request, unsigned ident)
{
  RespondProgramContinue respond;

  if (request->agent != INDEX_NULL)
  {
    respond.status = SE_ERROR_CONTROLLER_ILLEGAL_REQUEST;
  }
  else
  {
    respond.status = SE_ERROR_CONTROLLER_CANNOT_CONTINUE;
  }

  return ControllerIssueRespondProgramContinue(self, &respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRespondProgramContinue
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondProgramContinue(Controller *self, RespondProgramContinue *respond, unsigned ident)
{
  return SE_ERROR_CONTROLLER_ILLEGAL_RESPOND;
}

/***********************************************************************
 * Function: ControllerHandleRequestProgramExits
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestProgramExits(Controller *self, RequestProgramExits *request, unsigned ident)
{
  RespondProgramExits respond;
  int okay;

  if ((request->agent == INDEX_NULL) &&
      (self->root != INDEX_NULL))
  {
    /* request agent is external and root spawn exists */
    if ((self->spawns.spawn[self->root].spawn == self->spawns.spawn[self->root].count) &&
        (self->spawns.spawn[self->root].exits == self->spawns.spawn[self->root].count))
    {
      /* program has started and finished */
      if ((okay = ControllerExitsProgram(self)) != SUCCESS)
      {
        DEBUGF(("ControllerExitsProgram failed [0X%08X]\n", okay));
        return okay;
      }

      respond.status = SUCCESS;
    }
    else
    {
      respond.status = SE_ERROR_CONTROLLER_CANNOT_EXITS;
    }
  }
  else
  {
    respond.status = SE_ERROR_CONTROLLER_ILLEGAL_REQUEST;
  }

  return ControllerIssueRespondProgramExits(self, &respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRespondProgramExits
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondProgramExits(Controller *self, RespondProgramExits *respond, unsigned ident)
{
  return SE_ERROR_CONTROLLER_ILLEGAL_RESPOND;
}

/***********************************************************************
 * Function: ControllerHandleRequestTrace
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestTrace(Controller *self, RequestTrace *request, unsigned ident)
{
  RespondTrace respond;
  int okay;

  if ((request->agent == INDEX_NULL) || 
      ((! (request->agent < 0)) &&
      (request->agent < self->objects.size) &&
      (self->objects.object[request->agent].table == OBJECT_AGENT) &&
      (self->objects.object[request->agent].index != INDEX_NULL)))
  {
    SE_XINT64 stamp;

    if ((okay = SE_XClockRead(&self->timer, &stamp)) != SUCCESS)
    {
        DEBUGF(("SE_XClockRead failed [0X%08X]\n", okay));
        return okay;
    }

    if ((okay = ControllerProfileUserdefined(self, request->agent, stamp, request->size, request->tail)) != SUCCESS)
    {
      DEBUGF(("ControllerProfileUndefined failed [0X%08X]\n", okay));
      return okay;
    }

    if ((okay = ControllerNotifyUserdefined(self, request->agent, stamp, request->size, request->tail)) != SUCCESS)
    {
      DEBUGF(("ControllerNotifyUserdefined failed [0X%08X]\n", okay));
      return okay;
    }
       
    respond.status = SUCCESS;
  }
  else
  {
    respond.status = SE_ERROR_CONTROLLER_ILLEGAL_REQUEST;
  }

  return ControllerIssueRespondTrace(self, &respond, ident);
}


/***********************************************************************
 * Function: ControllerHandleRespondTrace
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondTrace(Controller *self, RespondTrace *respond, unsigned ident)
{
  return ControllerIssueRespondTrace(self, respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRequestPrint
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestPrint(Controller *self, RequestPrint *request, unsigned ident)
{
  RespondPrint respond;
  int okay;

  if ((request->agent == INDEX_NULL) || 
      ((! (request->agent < 0)) &&
      (request->agent < self->objects.size) &&
      (self->objects.object[request->agent].table == OBJECT_AGENT) &&
      (self->objects.object[request->agent].index != INDEX_NULL)))
  {
    SE_XINT64 stamp;

    if ((okay = SE_XClockRead(&self->timer, &stamp)) != SUCCESS)
    {
        DEBUGF(("SE_XClockRead failed [0X%08X]\n", okay));
        return okay;
    }

    if ((okay = ControllerProfileUsermessage(self, request->agent, stamp, request->size, request->tail)) != SUCCESS)
    {
      DEBUGF(("ControllerProfileUsermessage failed [0X%08X]\n", okay));
      return okay;
    }

    if ((okay = ControllerNotifyUsermessage(self, request->agent, stamp, request->size, request->tail)) != SUCCESS)
    {
      DEBUGF(("ControllerNotifyUsermessage failed [0X%08X]\n", okay));
      return okay;
    }
       
    respond.status = SUCCESS;
  }
  else
  {
    respond.status = SE_ERROR_CONTROLLER_ILLEGAL_REQUEST;
  }

  return ControllerIssueRespondPrint(self, &respond, ident);
}

/***********************************************************************
 * Function: ControllerHandleRespondPrint
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondPrint(Controller *self, RespondPrint *respond, unsigned ident)
{
  return ControllerIssueRespondPrint(self, respond, ident);
}


/***********************************************************************
 * Function: ControllerHandleRequestTraceh
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequestTraceh(Controller *self, RequestTraceh *request, unsigned ident)
{
  RespondTraceh respond;
  int okay;

  if ((request->agent == INDEX_NULL) || 
      ((! (request->agent < 0)) &&
      (request->agent < self->objects.size) &&
      (self->objects.object[request->agent].table == OBJECT_AGENT) &&
      (self->objects.object[request->agent].index != INDEX_NULL)))
  {
    SE_XINT64 stamp;

    if ((okay = SE_XClockRead(&self->timer, &stamp)) != SUCCESS)
    {
        DEBUGF(("SE_XClockRead failed [0X%08X]\n", okay));
        return okay;
    }

//	printf("CONTROLLER TRACEH - RANK = %d, MAJOR = %d,\n",self->rank,RANK_MAJOR);

    if ((okay = ControllerNotifyTraceh(self, request->agent, stamp, request->size, request->tail)) != SUCCESS)
	{
      DEBUGF(("ControllerNotifyTraceh failed [0X%08X]\n", okay));
      return okay;
	}
       
    respond.status = SUCCESS;
  }
  else
  {
    respond.status = SE_ERROR_CONTROLLER_ILLEGAL_REQUEST;
  }

  return ControllerIssueRespondTraceh(self, &respond, ident);
}


/***********************************************************************
 * Function: ControllerHandleRespondTraceh
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespondTraceh(Controller *self, RespondTraceh *respond, unsigned ident)
{
  return ControllerIssueRespondTraceh(self, respond, ident);
}


/***********************************************************************
 * Function: ControllerHandleControlVariableCreate
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleControlVariableCreate(Controller *self, ControlVariableCreate *control, unsigned ident)
{
  unsigned variable;
  int okay;

  if ((okay = ControllerCreateVariable(self, control->ident, INDEX_NULL, INDEX_NULL, 0, &variable)) != SUCCESS)
  {
    DEBUGF(("ControllerCreateVariable failed [0X%08X]\n", okay));
    return okay;
  }

  self->variables.variable[variable].flags = FALSE;
  
  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerHandleControlVariableUpdate
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleControlVariableUpdate(Controller *self, ControlVariableUpdate *control, unsigned ident)
{
  unsigned variable = self->objects.object[control->ident].index;
  int okay;

  if ((okay = ControllerStoreVariable(self, variable, control->type, control->size, (void *)control->tail)) != SUCCESS)
  {
    DEBUGF(("ControllerStoreVariable failed [0X%08X]\n", okay));
    return okay;
  }

  self->variables.variable[variable].flags = TRUE;

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerHandleControlVariableDelete
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleControlVariableDelete(Controller *self, ControlVariableDelete *control, unsigned ident)
{
  unsigned variable = self->objects.object[control->ident].index;
  int okay;

  if ((okay = ControllerDeleteVariable(self, variable)) != SUCCESS)
  {
    DEBUGF(("ControllerDeleteVariable failed [0X%08X]\n", okay));
    return okay;
  }


  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerHandleControlAbort
 * Purpose: handle the control abort message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleControlAbort(Controller *self, ControlAbort *control, unsigned ident)
{
  int okay;

  if (self->rank == RANK_MINOR)
  {
    if ((okay = ControllerAbortProgram(self)) != SUCCESS)
    {
      DEBUGF(("ControllerHandleControlAbort: ControllerAbortProgram failed [%d]\n"));
      return okay;
    }

    return SUCCESS;
  }
  else
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }
}

/***********************************************************************
 * Function: ControllerHandleNotifySpawnCreate
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleNotifySpawnCreate(Controller *self, NotifySpawnCreate *notify, unsigned ident)
{
  if (self->rank == RANK_MAJOR)
  {
    return ControllerIssueNotifySpawnCreate(self, notify, INDEX_NULL);
  }
  else
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }
}

/***********************************************************************
 * Function: ControllerHandleNotifySpawnDelete
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleNotifySpawnDelete(Controller *self, NotifySpawnDelete *notify, unsigned ident)
{
  if (self->rank == RANK_MAJOR)
  {
    return ControllerIssueNotifySpawnDelete(self, notify, INDEX_NULL);
  }
  else
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }
}

/***********************************************************************
 * Function: ControllerHandleNotifyAgentStart
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleNotifyAgentStart(Controller *self, NotifyAgentStart *notify, unsigned ident)
{
  if (self->rank == RANK_MAJOR)
  {
    return ControllerIssueNotifyAgentStart(self, notify, INDEX_NULL);
  }
  else
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }
}

/***********************************************************************
 * Function: ControllerHandleNotifyAgentExits
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleNotifyAgentExits(Controller *self, NotifyAgentExits *notify, unsigned ident)
{
  if (self->rank == RANK_MAJOR)
  {
    return ControllerIssueNotifyAgentExits(self, notify, INDEX_NULL);
  }
  else
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }
}

/***********************************************************************
 * Function: ControllerHandleNotifyVariableCreate
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleNotifyVariableCreate(Controller *self, NotifyVariableCreate *notify, unsigned ident)
{
  if (self->rank == RANK_MAJOR)
  {
    return ControllerIssueNotifyVariableCreate(self, notify, INDEX_NULL);
  }
  else
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }
}

/***********************************************************************
 * Function: ControllerHandleNotifyVariableDelete
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleNotifyVariableDelete(Controller *self, NotifyVariableDelete *notify, unsigned ident)
{
  if (self->rank == RANK_MAJOR)
  {
    return ControllerIssueNotifyVariableDelete(self, notify, INDEX_NULL);
  }
  else
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }
}

/***********************************************************************
 * Function: ControllerHandleNotifyVariableUpdate
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleNotifyVariableUpdate(Controller *self, NotifyVariableUpdate *notify, unsigned ident)
{
  if (self->rank == RANK_MAJOR)
  {
    return ControllerIssueNotifyVariableUpdate(self, notify, INDEX_NULL);
  }
  else
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }
}

/***********************************************************************
 * Function: ControllerHandleNotifySemaphoreCreate
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleNotifySemaphoreCreate(Controller *self, NotifySemaphoreCreate *notify, unsigned ident)
{
  if (self->rank == RANK_MAJOR)
  {
    return ControllerIssueNotifySemaphoreCreate(self, notify, INDEX_NULL);
  }
  else
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }
}

/***********************************************************************
 * Function: ControllerHandleNotifySemaphoreDelete
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleNotifySemaphoreDelete(Controller *self, NotifySemaphoreDelete *notify, unsigned ident)
{
  if (self->rank == RANK_MAJOR)
  {
    return ControllerIssueNotifySemaphoreDelete(self, notify, INDEX_NULL);
  }
  else
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }
}


/***********************************************************************
 * Function: ControllerHandleNotifyUserdefined
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleNotifyUserdefined(Controller *self, NotifyUserdefined *notify, unsigned ident)
{
  if (self->rank == RANK_MAJOR)
  {
    return ControllerIssueNotifyUserdefined(self, notify, INDEX_NULL);
  }
  else
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }
}

/***********************************************************************
 * Function: ControllerHandleNotifyTraceh
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleNotifyTraceh(Controller *self, NotifyTraceh *notify, unsigned ident)
{
  if (self->rank == RANK_MAJOR)
  {
		int packed, i, okay;
		int argc;
		SE_REFER* args;
		int bufsiz = 1024;
		char* buf;

		SE_XLONG timestamp;

		//build an array of arguments which correspond to the arguments in the tail

		packed = 0;

		if ((okay = UnpkParameters(&argc, notify->tail, MESSAGE_TAIL_LIMIT, &packed)) != SUCCESS) {
		    DEBUGF(("UnpkParameters failed [%X]\n", okay));
	        return okay;
		}

//		printf("NOTIFY TRACEH - %d arguments\n",argc);

		//allocate enough space for the arguments
		args = (SE_REFER*) malloc(sizeof(SE_REFER) * argc);

		for (i = 0; i < argc; i++) {

			if ((okay = UnpkParameter(&args[i].type,&args[i].pvalue,notify->tail,MESSAGE_TAIL_LIMIT,&packed)) != SUCCESS) {
			    DEBUGF(("UnpkParameter failed [%X]\n", okay));
				free(args);
		        return okay;
			}
		}

		buf = (char*)malloc(bufsiz);
		memset(buf,'\0',bufsiz);

		timestamp = notify->hi32;
		timestamp = timestamp << 32;
		timestamp |= notify->lo32;

#ifdef ENGINE_SPEAK_TO_RAC
		//use a function to convert the arguments into a hyades trace
		if ((okay = SE_RACArgsToTrace(buf,bufsiz-1,argc,args,timestamp)) != SUCCESS) {
		    DEBUGF(("SE_RACArgsToTrace failed [%X]\n", okay));
			free(args);
			free(buf);
			return okay;
		}
//printf("HYADES TRACE - %s\n",buf);

		//send the trace
		SE_RACSendMessage(buf,0,bufsiz);
#endif

		free(buf);
		free(args);
		return SUCCESS;
  }
  else
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }
}
/***********************************************************************
 * Function: ControllerHandleNotifyUsermessage
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleNotifyUsermessage(Controller *self, NotifyUsermessage *notify, unsigned ident)
{
  if (self->rank == RANK_MAJOR)
  {
    return ControllerIssueNotifyUsermessage(self, notify, INDEX_NULL);
  }
  else
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }
}

/***********************************************************************
 * Function: ControllerHandleNotifySemaphoreUpdate
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleNotifySemaphoreUpdate(Controller *self, NotifySemaphoreUpdate *notify, unsigned ident)
{
  if (self->rank == RANK_MAJOR)
  {
    return ControllerIssueNotifySemaphoreUpdate(self, notify, INDEX_NULL);
  }
  else
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }
}


/***********************************************************************
 * Function: ControllerStartProgram
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerStartProgram(Controller *self)
{

  /*----------------------------------------
   * MAJOR CONTROLLER
   *----------------------------------------*/
  
  if (self->rank == RANK_MAJOR)
  {
    SE_REFERENCE v;
    int i, j, n, okay;
    int alignfix;

    /*----------------------------------------
     * create manifests
     *----------------------------------------*/


    if ((okay = ProgramManifestsManifests(&self->program, &v)) != SUCCESS)
    {
      DEBUGF(("ProgramManifestsManifests failed [0X%08X]\n", okay));
      return okay;
    }

    n = SE_XDTIntToAligned(&alignfix,v.pvalue);
//    n = *(SE_INT *)v.pvalue;

    for (i = 0; i < n; i++)
    {
      unsigned symbol, flags, type, manifest;

      /*----------------------------------------
       * lookup type, flags and symbol
       *----------------------------------------*/

      if ((okay = ProgramManifestsManifestType(&self->program, i, &v)) != SUCCESS)
      {
        DEBUGF(("ProgramManifestsManifestType failed [0X%08X]\n", okay));
        return okay;
      }

      type = SE_XDTIntToAligned(&alignfix,v.pvalue);
//      type = *(SE_INT *)v.pvalue;

      if ((okay = ProgramManifestsManifestFlags(&self->program, i, &v)) != SUCCESS)
      {
        DEBUGF(("ProgramManifestsManifestFlags failed [0X%08X]\n", okay));
        return okay;
      }

      flags = SE_XDTIntToAligned(&alignfix,v.pvalue);
//      flags = *(SE_INT *)v.pvalue;

      if ((okay = ProgramManifestsManifestSymbol(&self->program, i, &v)) != SUCCESS)
      {
        DEBUGF(("ProgramManifestsManifestSymbol failed [0X%08X]\n", okay));
        return okay;
      }

      symbol = SE_XDTIntToAligned(&alignfix,v.pvalue);
//      symbol = *(SE_INT *)v.pvalue;

      /*----------------------------------------
       * create manifest
       *----------------------------------------*/

      if (type == SE_VARIABLE_T)
      {

       /*----------------------------------------
        * create variable
        *----------------------------------------*/

        if ((okay = ControllerCreateVariable(self, INDEX_NULL, IDENT_NULL, symbol, flags, &manifest)) != SUCCESS)
        {
          DEBUGF(("ControllerCreateVariable failed [0X%08X]\n", okay));
          return okay;
        }

        /*----------------------------------------
         * trace if visible
         *----------------------------------------*/

        if (self->variables.variable[manifest].visible &&    
            (self->variables.variable[manifest].agent == INDEX_NULL || self->agents.agent[self->variables.variable[manifest].agent].visible))
        {
          if ((okay = ControllerProfileCreateVariable(self, manifest)) != SUCCESS)
          {
            DEBUGF(("ControllerProfileCreateVariable failed [0X%08X]\n", okay));
            return okay;
          }
        }

        /*----------------------------------------
         * notify if visible enabled
         *----------------------------------------*/

        if (self->variables.variable[manifest].visible &&    
            (self->variables.variable[manifest].agent == INDEX_NULL || self->agents.agent[self->variables.variable[manifest].agent].enables > 0))
        {
          if ((okay = ControllerNotifyCreateVariable(self, manifest)) != SUCCESS)
          {
            DEBUGF(("ControllerNotifyCreateVariable failed [0X%08X]\n", okay));
            return okay;
          }
        }

        /*----------------------------------------
         * lookup constant and store value
         *----------------------------------------*/

        if ((okay = ProgramManifestsManifestInitial(&self->program, i, &v)) != SUCCESS)
        {
          DEBUGF(("ProgramManifestsManifestInitial failed [0X%08X]\n", okay));
          return okay;
        }

        j = SE_XDTIntToAligned(&alignfix,v.pvalue);
//        j = *(SE_INT *)v.pvalue;

        if (! (j < 0))
        {
          unsigned type, size;
          void *value;

          if ((okay = ProgramConstantsConstantValue(&self->program, j, &v)) != SUCCESS)
          {
            DEBUGF(("ProgramConstantsConstantValue failed [0X%08X]\n", okay));
            return okay;
          }

          type  = v.type;
          size  = 0;
          value = v.pvalue;
        
          if (type == SE_STRING_T)
          {
            size = SE_XDTIntToAligned(&alignfix,value); //first 4 bytes of struct is size
//            size = ((SE_STRING *)value)->size;
            value = ((SE_STRING *)value)->data;
          }

          if ((okay = ControllerStoreVariable(self, manifest, type, size, value)) != SUCCESS)
          {
            DEBUGF(("ControllerStoreVariable failed [0X%08X]\n", okay));
            return okay;
          }

          /*----------------------------------------
           * notify if visible enabled
           *----------------------------------------*/

          if (self->variables.variable[manifest].enables > 0)
          {
            if ((okay = ControllerNotifyUpdateVariable(self, manifest)) != SUCCESS)
            {
              DEBUGF(("ControllerNotifyUpdateVariable failed [0X%08X]\n", okay));
              return okay;
            }
          }
        }
      }
      else
      if (type == SE_SEMAPHORE_T)
      {
       /*----------------------------------------
        * create semaphore
        *----------------------------------------*/

        if ((okay = ControllerCreateSemaphore(self, INDEX_NULL, IDENT_NULL, symbol, flags, &manifest)) != SUCCESS)
        {
          DEBUGF(("ControllerCreateSemaphore failed [0X%08X]\n", okay));
          return okay;
        }

        /*----------------------------------------
         * trace if visible
         *----------------------------------------*/

        if (self->semaphores.semaphore[manifest].visible &&    
            (self->semaphores.semaphore[manifest].agent == INDEX_NULL || self->agents.agent[self->semaphores.semaphore[manifest].agent].visible))
        {
          if ((okay = ControllerProfileCreateSemaphore(self, manifest)) != SUCCESS)
          {
            DEBUGF(("ControllerProfileCreateSemaphore failed [0X%08X]\n", okay));
            return okay;
          }
        }

        /*----------------------------------------
         * notify if visible enabled
         *----------------------------------------*/

        if (self->semaphores.semaphore[manifest].visible &&    
            (self->semaphores.semaphore[manifest].agent == INDEX_NULL || self->agents.agent[self->semaphores.semaphore[manifest].agent].enables > 0))
        {
          if ((okay = ControllerNotifyCreateSemaphore(self, manifest)) != SUCCESS)
          {
            DEBUGF(("ControllerNotifyCreateSemaphore failed [0X%08X]\n", okay));
            return okay;
          }
        }
      }
      else
      {
        DEBUGF(("Unknown manifest type %d\n", type));
        return SE_ERROR_CONTROLLER_UNKNOWN_MANIFEST;
      }
    }

    /*----------------------------------------
     * create root spawn
     *----------------------------------------*/

    if ((okay = ControllerCreateSpawn(self, INDEX_NULL, IDENT_NULL, INDEX_NULL, SE_SPAWN_GLOBAL | SE_SPAWN_VISIBLE, 1, (SE_XBYTE *)NULL, 0, &self->root)) != SUCCESS)
    {
      DEBUGF(("ControllerCreateSpawn failed [0X%08X]\n", okay));
      return okay;
    }

    /*----------------------------------------
     * trace if visible
     *----------------------------------------*/
    
    if (self->spawns.spawn[self->root].visible &&
        (self->spawns.spawn[self->root].agent == INDEX_NULL || self->agents.agent[self->spawns.spawn[self->root].agent].visible))
    {
      if ((okay = ControllerProfileSpawn(self, self->root)) != SUCCESS)
      {
        DEBUGF(("ControllerProfileCreateSpawn failed [0X%08X]\n", okay));
        return okay;
      }
    }

    /*----------------------------------------
     * notify if visible enabled
     *----------------------------------------*/
    
    if (self->spawns.spawn[self->root].visible &&
        (self->spawns.spawn[self->root].agent == INDEX_NULL || self->agents.agent[self->spawns.spawn[self->root].agent].enables > 0))
    {
      if ((okay = ControllerNotifyCreateSpawn(self, self->root)) != SUCCESS)
      {
        DEBUGF(("ControllerNotifyCreateSpawn failed [0X%08X]\n", okay));
        return okay;
      }
    }

    /*----------------------------------------
     * process the agent, errm, well spawn ...
     *----------------------------------------*/

    if ((okay = ControllerProcessAgent(self)) != SUCCESS)
    {
      DEBUGF(("ControllerProcessAgent failed [0X%08X]\n", okay));
      return okay;
    }

    /*----------------------------------------
     * delete root spawn (mark as so, in fact)
     *----------------------------------------*/

    if ((okay = ControllerDeleteSpawn(self, self->root)) != SUCCESS)
    {
      DEBUGF(("ControllerDeleteSpawn failed [0X%08X]\n", okay));
      return okay;
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerExitsProgram
 * Purpose: exits the program which has started and finished
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerExitsProgram(Controller *self)
{
  if (self->rank == RANK_MAJOR)
  {
    SE_REFERENCE v;
    int i, n, okay;
    int alignfix;

    /*----------------------------------------
     * delete root variables
     *----------------------------------------*/

    if ((okay = ProgramManifestsManifests(&self->program, &v)) != SUCCESS)
    {
      DEBUGF(("ProgramManifestsManifests failed [0X%08X]\n", okay));
      return okay;
    }

    n = SE_XDTIntToAligned(&alignfix,v.pvalue);
//    n = *(SE_INT *)v.pvalue;

    for (i = 0; i < n; i++)
    {
      int t;

      if ((okay = ProgramManifestsManifestType(&self->program, i, &v)) != SUCCESS)
      {
        DEBUGF(("ProgramManifestsManifestType failed [0X%08X]\n", okay));
        return okay;
      }

      t = SE_XDTIntToAligned(&alignfix,v.pvalue);
//      t = *(SE_INT *)v.pvalue;

      if (t == SE_VARIABLE_T)
      {
        int variable = self->objects.object[i].index;

        /*----------------------------------------
         * trace if visible
         *----------------------------------------*/
    
         if (self->variables.variable[variable].visible &&
            (self->variables.variable[variable].agent == INDEX_NULL || self->agents.agent[self->variables.variable[variable].agent].visible))
         {
            if ((okay = ControllerProfileDeleteVariable(self, variable)) != SUCCESS)
            {
              DEBUGF(("ControllerProfileDeleteVariable failed [0X%08X]\n", okay));
              return okay;
            }
         }

         /*----------------------------------------
          * notify if visible enabled
          *----------------------------------------*/

         if (self->variables.variable[variable].visible &&
            (self->variables.variable[variable].agent == INDEX_NULL || self->agents.agent[self->variables.variable[variable].agent].enables > 0))
         {
            if ((okay = ControllerNotifyDeleteVariable(self, variable)) != SUCCESS)
            {
               DEBUGF(("ControllerNotifyDeleteVariable failed [0X%08X]\n", okay));
              return okay;
            }
         }

        if ((okay = ControllerDeleteVariable(self, variable)) != SUCCESS)
        {
          DEBUGF(("ControllerDeleteVariable failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      if (t == SE_SEMAPHORE_T)
      {
        int semaphore = self->objects.object[i].index;

    /*----------------------------------------
     * trace if visible
     *----------------------------------------*/

    if (self->semaphores.semaphore[semaphore].visible &&
        (self->semaphores.semaphore[semaphore].agent == INDEX_NULL || self->agents.agent[self->semaphores.semaphore[semaphore].agent].visible))
    {
      if ((okay = ControllerProfileDeleteSemaphore(self, semaphore)) != SUCCESS)
      {
        DEBUGF(("ControllerProfileDeleteSemaphore failed [0X%08X]\n", okay));
        return okay;
      }
    }

    /*----------------------------------------
     * notify if visible enabled
     *----------------------------------------*/

    if (self->semaphores.semaphore[semaphore].visible &&
        (self->semaphores.semaphore[semaphore].agent == INDEX_NULL || self->agents.agent[self->semaphores.semaphore[semaphore].agent].enables > 0))
    {
      if ((okay = ControllerNotifyDeleteSemaphore(self, semaphore)) != SUCCESS)
      {
        DEBUGF(("ControllerNotifyDeleteSemaphore failed [0X%08X]\n", okay));
        return okay;
      }
    }

        if ((okay = ControllerDeleteVariable(self, semaphore)) != SUCCESS)
        {
          DEBUGF(("ControllerDeleteVariable failed [0X%08X]\n", okay));
          return okay;
        }
      }
      else
      {
        DEBUGF(("Unknown manifest type %d\n", t));
        return SE_ERROR_CONTROLLER_UNKNOWN_MANIFEST;
      }
    }

    /*----------------------------------------
     * mark root spawn null
     *----------------------------------------*/

    self->root = INDEX_NULL;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerAbortProgram
 * Purpose: aborts the program which started and not finished
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerAbortProgram(Controller *self)
{
  ControlAbort control;
  int i, okay;

  for (i = 0; i < (int) self->n_controllee; i++)
  {
    if (self->controllees[i].controller)
    {
      unsigned identc;
      
      IDENT_CLR(identc);
            
      if (self->rank == RANK_MAJOR)
      {
	    IDENT_SET_CONTROLLER(identc, self->controllers.controller[i].index);
      }
      else /* (self->rank == RANK_MINOR) */
      {
	    IDENT_SET_CONTAINER(identc, self->containers.container[i].index);
      }
        
      if ((okay = ControllerIssueControlAbort(self, &control, identc)) != SUCCESS)
      {
	    DEBUGF(("ControllerIssueControlAbort failed [0X%08X]\n", okay));
	    return okay;
      }
    }
  }

  self->state |= PROGRAM_ABORTED;

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerExitsAgent
 * Purpose:  append agent and simulater to free lists
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerExitsAgent(Controller *self, unsigned agent)
{
  unsigned simulater, controller;
  int okay;

  
  if (self->rank == RANK_MINOR)
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }
  
  /*----------------------------------------
   * trace if visible
   *----------------------------------------*/
 
  if (self->agents.agent[agent].visible && 
      (self->agents.agent[agent].spawn == INDEX_NULL || self->spawns.spawn[self->agents.agent[agent].spawn].visible))
  {
    if ((okay = ControllerProfileExits(self, agent)) != SUCCESS)
    {
      DEBUGF(("ControllerProfileExits failed [0X%08X]\n", okay));
      return okay;
    }
  }

  /*----------------------------------------
   * notify if visible enabled
   *----------------------------------------*/

  if (self->agents.agent[agent].visible &&
      (self->agents.agent[agent].spawn == INDEX_NULL || self->spawns.spawn[self->agents.agent[agent].spawn].enables > 0))
  {
    if ((okay = ControllerNotifyExitsAgent(self, agent)) != SUCCESS)
    {
      DEBUGF(("ControllerNotifyExitsAgent failed [0X%08X]\n", okay));
      return okay;
    }
  }

  /*----------------------------------------
   * idle the simulater
   *----------------------------------------*/
 
  simulater  = self->agents.agent[agent].simulater;
  controller = self->containers.container[self->simulaters.simulater[simulater].container].controller;
      
  self->simulaters.simulater[simulater].link = self->controllers.controller[controller].idle;
  self->controllers.controller[controller].idle = simulater;

  if (self->controllers.controller[controller].foreground == simulater)
  {
    self->controllers.controller[controller].foreground = INDEX_NULL;
  }

  self->simulaters.simulater[simulater].running = 0;

  /*----------------------------------------
   * delete the agent
   *----------------------------------------*/

  if ((okay = ControllerDeleteAgent(self, agent)) != SUCCESS)
  {
    DEBUGF(("ControllerDeleteAgent failed [0X%08X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * completed with success
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerCreateAgent
 * Purpose:  create (i.e., alloc) an agent
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerCreateAgent(Controller *self, unsigned object, unsigned spawn, unsigned symbol, unsigned *agent_p)
{
  unsigned agent;

  /*----------------------------------------
   * alloc agent
   *----------------------------------------*/

  if ((agent = self->agents.free) == INDEX_NULL)
  {
    DEBUGF(("Out of agents\n"));
    return SE_ERROR_CONTROLLER_EXHAUSTED_AGENTS;
  }
  else
  {
    self->agents.free              = self->agents.agent[agent].link;
    self->agents.agent[agent].link = INDEX_NULL;
    self->agents.used++;
  }

  /*----------------------------------------
   * alloc object maybe
   *----------------------------------------*/

  if (object == INDEX_NULL)
  {
    if (self->objects.used < self->objects.size)
    {
      object = self->objects.used++;
    }
    else
    {               
      DEBUGF(("Out of objects\n"));
      return SE_ERROR_CONTROLLER_EXHAUSTED_OBJECTS;
    }
  }

  /*----------------------------------------
   * initialise agent
   *----------------------------------------*/

  self->agents.agent[agent].symbol        = symbol;
  self->agents.agent[agent].object        = INDEX_NULL;
  self->agents.agent[agent].waitingfor    = COUNT_NULL;
  self->agents.agent[agent].enables       = 0;
  self->agents.agent[agent].controller    = INDEX_NULL;

  /*----------------------------------------
   * with spawn
   *----------------------------------------*/

  self->agents.agent[agent].index  = INDEX_NULL;
  self->agents.agent[agent].spawn  = spawn;

  if (self->agents.agent[agent].spawn != INDEX_NULL)
  {
    self->agents.agent[agent].index  = self->spawns.spawn[self->agents.agent[agent].spawn].spawn++;
  }
  
  /*----------------------------------------
   * bind object
   *----------------------------------------*/

  self->objects.object[object].table = OBJECT_AGENT;
  self->objects.object[object].index = agent;
  self->agents.agent[agent].object = object;

  /*----------------------------------------
   * agent is visible ...
   *----------------------------------------*/

  self->agents.agent[agent].visible = TRUE;

  /*----------------------------------------
   * inherit one enable from owner spawn ..
   *----------------------------------------*/

  if (self->agents.agent[agent].visible)
  {
		if (self->agents.agent[agent].spawn != INDEX_NULL)
		{
			if (self->spawns.spawn[self->agents.agent[agent].spawn].flags & SE_SPAWN_VISIBLE)
			{
				  if (self->spawns.spawn[self->agents.agent[agent].spawn].enables > 0)
					{
						  self->agents.agent[agent].enables++;
					}
			}
    }
  }

  /*----------------------------------------
   * completed with success
   *----------------------------------------*/

  *agent_p = agent;

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerDeleteAgent
 * Purpose:  delete (i.e., dealloc) an agent
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerDeleteAgent(Controller *self, unsigned agent)
{

  /*----------------------------------------
   * finalise agent
   *----------------------------------------*/

  /*----------------------------------------
   * free agent
   *----------------------------------------*/

  self->agents.agent[agent].link     = self->agents.free;
  self->agents.free                  = agent;
  self->agents.used--;

  /*----------------------------------------
   * with spawn
   *----------------------------------------*/

  if (self->agents.agent[agent].spawn != INDEX_NULL)
  {
    self->spawns.spawn[self->agents.agent[agent].spawn].exits++;
  }

  /*----------------------------------------
   * unbind object
   *----------------------------------------*/

  self->objects.object[self->agents.agent[agent].object].index = INDEX_NULL;
  self->agents.agent[agent].object = INDEX_NULL;

  /*----------------------------------------
   * completed with success
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerProcessAgent
 * Purpose:  process the agent, errm, well, the spawn queue
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerProcessAgent(Controller *self)
{
  int spawn;
  int alignfix;

  if (self->rank == RANK_MINOR)
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }
  

  while ((spawn = self->frnt) != INDEX_NULL)
  {
//    int spawned_sofar = 0; // agents spawned so far
	int spawning_users = 0;
	int spawning_cindex = 0;

#ifdef _DEBUG
printf("dealing with spawn\n");
#endif
    /*----------------------------------------
     * dequeue spawn
     *----------------------------------------*/

    self->frnt = self->spawns.spawn[spawn].link;
      
    if (self->frnt == INDEX_NULL)
    {        
       self->back = INDEX_NULL;
    }

	//
	// Set up the cluster host values
	//

	// This spawn has a list of clusters.
	// Each of those clusters has a number of users associated with it (through another list
	// which maps directly onto the cluster list)
	// We want to spawn them as scattered as possible

	//  unsigned count;   /* total user count */
	//  unsigned cluster_count;   /* cluster count */
	//  SE_XINT *users;    /* list of ints (size = count) which denote how many users on each cluster */
	//  SE_XINT *clusters; /* list of ints (size = count) which denote which clusters are used */

	// we're going to do it the crap way for now, and spawn everything on cluster 1 first etc.

    /*----------------------------------------
     * start agents
     *----------------------------------------*/

    while (self->spawns.spawn[spawn].spawn < self->spawns.spawn[spawn].count)
    {
    
      RespondAgentExit  respond;
      unsigned agent, simulater, container, controller, host, ident;
      SE_REFERENCE r;
      int okay;
	  unsigned p, n, dummy, symbol, foreground;

      /*----------------------------------------
       * create agent
       *----------------------------------------*/

	  if ((okay = UnpkProcedure(&p, &n, self->spawns.spawn[spawn].buff, self->spawns.spawn[spawn].size, &dummy)) != SUCCESS)
	  {
        DEBUGF(("UnpkProcedure failed [0X%08X]\n", okay));
        return okay;
	  }

      if ((okay = ProgramProceduresProcedureSymbol(&self->program, p, &r)) != SUCCESS)
      {
        DEBUGF(("ProgramProcedureSymbol failed [0X%08X]\n", okay));
        return okay;
      }

      symbol = SE_XDTIntToAligned(&alignfix,r.pvalue);
//      symbol = *(SE_INT *)r.pvalue;

      if ((okay = ControllerCreateAgent(self, INDEX_NULL, spawn, symbol, &agent)) != SUCCESS)
      {
        DEBUGF(("ControllerCreateAgent failed [0X%08X]\n", okay));
        return okay;
      }

      /*----------------------------------------
       * decide wheter or not foreground
       *----------------------------------------*/

      if ((self->spawns.spawn[spawn].flags & SE_SPAWN_FOREGROUND) == SE_SPAWN_FOREGROUND)
      {
          if ((self->cntrl & PROGRAM_SPAWN_FOREGROUND) == PROGRAM_SPAWN_FOREGROUND)
          {
              foreground = TRUE;
          }
          else
          {
              foreground = FALSE;
          }
      }
      else
      {
          foreground = FALSE;
      }

      /*----------------------------------------
       * choose host on which to place agent
       * placement algorithm is temporary
       * and really quite utterly numpty
       *----------------------------------------*/

      host = NONE;

      if ((self->spawns.spawn[spawn].flags & SE_SPAWN_SHARE) == SE_SPAWN_LOCAL)
      {
#ifdef _DEBUG
printf("spawning locally!\n");
#endif
        self->next = self->containers.container[self->simulaters.simulater[self->agents.agent[self->spawns.spawn[spawn].agent].simulater].container].controller;

        if (self->controllers.controller[self->next].idle != INDEX_NULL)
        {
            if (foreground == TRUE)
            {
                if (self->controllers.controller[self->next].foreground == INDEX_NULL)
                {
                    host = self->next;
                }
                else
                {
                    /**/
                }
            }
            else
            {
                host = self->next;
            }
        }
        else
        {
            /**/
        }
      }
      else /* use the new fangled algorithm */
      {

		int cluster = 0;

#ifdef _DEBUG
printf("Spawning using new algorithm\n");
#endif

		//
		// If we've spawned all the users we need to on this cluster, shift to the next cluster
		//
		while ( spawning_users == self->spawns.spawn[spawn].users[spawning_cindex] ) {
			// old cluster full so; next cluster
			spawning_cindex++;
			// we have spawned no users on this cluster
			spawning_users = 0;
		}//end if

		spawning_users++;

#ifdef _DEBUG
printf("about to get cluster based on index\n");
#endif
		// get the cluster based on the cluster index
		cluster = self->spawns.spawn[spawn].clusters[spawning_cindex];

#ifdef _DEBUG
printf("cluster = %d %08X\n",cluster,cluster);
#endif
		// move this cluster's next host index along
		self->clusters.cluster[cluster].next_host = self->clusters.cluster[cluster].next_host + 1;
#ifdef _DEBUG
printf("indexed by cluster ok\n");
#endif

		// wrap the index around if necessary
		if (self->clusters.cluster[cluster].next_host >= self->clusters.cluster[cluster].n_host)
		{
			self->clusters.cluster[cluster].next_host = 0;
		}

#ifdef _DEBUG
printf("cluster next host = %d, hostmax = %d\n",self->clusters.cluster[cluster].next_host,self->clusters.cluster[cluster].n_host);
printf("cluster next host = %08X, hostmax = %08X\n",self->clusters.cluster[cluster].next_host,self->clusters.cluster[cluster].n_host);
#endif

		// get the host according to the moved index
		host = self->clusters.cluster[cluster].hosts[self->clusters.cluster[cluster].next_host];

#ifdef _DEBUG
printf("spawning simulater %d: cluster=%d, host=%d, nexthost=%d\n",self->spawns.spawn[spawn].spawn,cluster,host,self->clusters.cluster[cluster].next_host);
#endif

         if (self->controllers.controller[host].idle == INDEX_NULL)
		 {
#ifdef _DEBUG
			printf("Host %d appears to have no idle simulaters!\n",host);
#endif
			host = NONE;
		 }

		 if (self->controllers.controller[self->next].foreground != INDEX_NULL)
		 {  
#ifdef _DEBUG
			printf("Host %d already has a foreground agent on it!\n",host);
#endif
			host = NONE;
         }

/*
		for (i = 0; i < (int) self->running; i++)
        {
            if (self->controllers.controller[self->next].idle != INDEX_NULL)
            {
                if (foreground == TRUE)
                {
                    if (self->controllers.controller[self->next].foreground == INDEX_NULL)
                    {  
                        host = self->next;
                        break;
                    }
                    else
                    {
                        //
                    }
                }
                else
                {
                    host = self->next;
                    break;
                }
            }
            else
            {
                //
            }

            self->next = (self->next + 1) % self->running;
        }
*/
      }

      if (host == NONE)
      {
        DEBUGF(("Out of simulaters\n"));
        return SE_ERROR_CONTROLLER_EXHAUSTED_SIMULATERS;
      }

#ifdef _DEBUG
printf("HOST = %d\n",host);
#endif
      /*----------------------------------------
       * allocate simulater from chosen host
       *----------------------------------------*/

      simulater = self->controllers.controller[host].idle;

      self->controllers.controller[host].idle    = self->simulaters.simulater[simulater].link;
      self->simulaters.simulater[simulater].link = INDEX_NULL;

      if (foreground == TRUE)
      {
          self->controllers.controller[host].foreground = simulater;
      }

      self->next = (host + 1) % self->running;

      /*----------------------------------------
       * bind simulater
       *----------------------------------------*/

      self->agents.agent[agent].simulater = simulater;
      self->simulaters.simulater[simulater].agent   = agent;
      self->simulaters.simulater[simulater].running = 1;

      /*----------------------------------------
       * send agent exit respond
       *----------------------------------------*/

      container  = self->simulaters.simulater[simulater].container;
      controller = self->containers.container[container].controller;
                
      IDENT_CLR(ident);
      IDENT_SET_SIMULATER(ident, self->simulaters.simulater[simulater].index);
      IDENT_SET_CONTAINER(ident, self->containers.container[container].index);
      IDENT_SET_CONTROLLER(ident, self->controllers.controller[controller].index);

      respond.status = SUCCESS;
      respond.index  = self->agents.agent[agent].index;
      respond.ident  = self->agents.agent[agent].object;

	  respond.size = self->spawns.spawn[spawn].size;
	  memcpy(respond.tail, self->spawns.spawn[spawn].buff, self->spawns.spawn[spawn].size);

      if ((okay = ControllerIssueRespondAgentExit(self, &respond, ident)) != SUCCESS)
      {
        DEBUGF(("ControllerIssueRespondAgentExit failed [0X%08X]\n", okay));
        return okay;
      }

      /*----------------------------------------
       * trace start if visible
       *----------------------------------------*/

      if (self->agents.agent[agent].visible &&
          (self->agents.agent[agent].spawn == INDEX_NULL || self->spawns.spawn[self->agents.agent[agent].spawn].visible))
      {
        if ((okay = ControllerProfileStart(self, agent)) != SUCCESS)
        {
          DEBUGF(("ControlleTraceStart failed [0X%08X]\n", okay));
          return okay;
        }
      }

      /*----------------------------------------
       * notify start if visible enabled
       *----------------------------------------*/

      if (self->agents.agent[agent].visible &&
          (self->agents.agent[agent].spawn == INDEX_NULL || self->spawns.spawn[self->agents.agent[agent].spawn].enables > 0))
      {
        if ((okay = ControllerNotifyStartAgent(self, agent)) != SUCCESS)
        {
          DEBUGF(("ControllerNotifyStartAgent failed [0X%08X]\n", okay));
          return okay;
        }
      }
    }
  }

  /*----------------------------------------
   * finished 
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerCreateSpawn
 * Purpose:  spawn agent in the spawn buffer self->agent
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerCreateSpawn(Controller *self, unsigned object, unsigned agent, unsigned symbol, unsigned flags, unsigned count, SE_XBYTE *buff, unsigned size, unsigned *spawn_p)
{
  unsigned spawn;
  int okay;
  int alignfix;
  unsigned proc, nparam, cindex, pak;
  int i;

  if (self->rank == RANK_MINOR)
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }

  /*----------------------------------------
   * alloc spawn
   *----------------------------------------*/

  if ((spawn = self->spawns.free) == INDEX_NULL)
  {
    DEBUGF(("Out of spawns\n"));
    return SE_ERROR_CONTROLLER_EXHAUSTED_SPAWNS;
  }
  else
  {
    self->spawns.free                    = self->spawns.spawn[spawn].link;
    self->spawns.spawn[spawn].link = INDEX_NULL;
    self->spawns.used++;
  }

#ifdef _DEBUG
  printf("alllocating spawn %d\n",spawn);
#endif

  /*----------------------------------------
   * init spawn
   *----------------------------------------*/

  self->spawns.spawn[spawn].agent  = agent;
  self->spawns.spawn[spawn].symbol = symbol;
  self->spawns.spawn[spawn].flags  = flags;
//  self->spawns.spawn[spawn].count = count;
  self->spawns.spawn[spawn].count  = 0;
  self->spawns.spawn[spawn].cluster_count = count;

  self->spawns.spawn[spawn].spawn = 0;
  self->spawns.spawn[spawn].exits = 0;
  self->spawns.spawn[spawn].await = FALSE;

  self->spawns.spawn[spawn].object = INDEX_NULL;
  self->spawns.spawn[spawn].enables = 0;
  self->spawns.spawn[spawn].controller = INDEX_NULL;

#ifdef _DEBUG
printf("About to create spawn, going to unpack procedure and arguments to get right index\n");
#endif

  if (buff != NULL) {

	  pak = 0;
	  if ((okay = UnpkProcedure(&proc, &nparam, buff, size, &pak)) != SUCCESS) 
	  {
		DEBUGF(("Failed to unpack procedure (while getting clusters)\n"));
		return okay;
	  }

	  cindex = pak;
#ifdef _DEBUG
printf("UNPACKING %d PARAMETERS\n",nparam);
#endif
	  for (i = 0; (unsigned)i < nparam; i++) 
	  {
		int ptype, *pval;
		if ((okay = UnpkParameter(&ptype, &pval, buff, size, &pak)) != SUCCESS)
		{
			DEBUGF(("Failed to unpack parameter (while getting clusters)\n"));
			return okay;
		}
		cindex += pak;

		//
		// We have to convert the endian back for when we unpack it
		// later
		//
		switch (ptype) {
			case SE_BYTE_T:
				//do nothing
				break;
			case SE_SHORT_T:
				SE_XDTShortToNative(pval);
				break;
			case SE_INT_T:
				SE_XDTIntToNative(pval);
				break;
			case SE_LONG_T:
				SE_XDTLongToNative(pval);
				break;
			case SE_FLOAT_T:
				SE_XDTFloatToNative(pval);
				break;
			case SE_DOUBLE_T:
				SE_XDTDoubleToNative(pval);
				break;
			case SE_STRING_T:
				//do nothing
				break;
			case SE_SPAWN_T:
				SE_XDTIntToNative(pval);
				break;
			case SE_SEMAPHORE_T:
				SE_XDTIntToNative(pval);
				break;
			case SE_VARIABLE_T:
				SE_XDTIntToNative(pval);
				break;
			default:
#ifdef _DEBUG
				printf("NO SUCH TYPE %d\n",ptype);
#endif
				break;
		}
	  }
#ifdef _DEBUG
printf("PAK NOW EQUALS %d\n",pak);
printf("CINDEX NOW EQUALS %d\n",cindex);
#endif

	  /*----------------------------------------
	   * alloc spawn cluster list
	   *----------------------------------------*/

#ifdef _DEBUG
	  printf("allocating %d bytes for spawn cluster list\n",(count*sizeof(SE_INT)));
#endif

	  if ((okay = SE_XMemoryAlloc(count*sizeof(SE_INT),&self->spawns.spawn[spawn].users)) != SUCCESS)
	  {
		DEBUGF(("Out of memory while allocating spawn user list\n"));
		return okay;
	  }
	  if ((okay = SE_XMemoryAlloc(count*sizeof(SE_INT),&self->spawns.spawn[spawn].clusters)) != SUCCESS)
	  {
		DEBUGF(("Out of memory while allocating spawn cluster list\n"));
		return okay;
	  }

#ifdef _DEBUG
	  printf("allocation successful\n");
#endif

	  /*----------------------------------------
	   * copy cluster information into list
	   *----------------------------------------*/

	  for (i = 0; (unsigned)i < count; i++) 
	  {
		SE_XLONG alignfix;
		int ptype, *pval, intval;

		if ((okay = UnpkParameter(&ptype, &pval, buff, size, &pak)) != SUCCESS)
		{
		  DEBUGF(("Failed to unpack cluster parameter\n"));
		//      return okay;
		}
		cindex += pak;

		switch (ptype)
		{
			case SE_BYTE_T:
				intval = (SE_INT)*(SE_BYTE *)pval;
				break;
			case SE_SHORT_T:
				intval = (SE_INT)SE_XDTShortToAligned((SE_XSHORT*)&alignfix,pval);
				break;
			case SE_INT_T:
				intval = (SE_INT)SE_XDTIntToAligned((SE_XINT*)&alignfix,pval);
				break;
			case SE_LONG_T:
				intval = (SE_INT)SE_XDTLongToAligned((SE_XLONG*)&alignfix,pval);
				break;
			default:
				return SE_ERROR_CONTROLLER_ILLEGAL_CLUSTER_TYPE;
		}

		memcpy(&self->spawns.spawn[spawn].users[i],&intval,sizeof(SE_INT));
#ifdef _DEBUG
		printf("unpacked cluster usercount %d\n",intval);
#endif

		// set the spawn count value to the total number of users
        self->spawns.spawn[spawn].count += self->spawns.spawn[spawn].users[i];

		if ((okay = UnpkParameter(&ptype, &pval, buff, size, &pak)) != SUCCESS)
		{
		  DEBUGF(("Failed to unpack cluster parameter\n"));
	//	  return okay;
		}
		cindex += pak;

		switch (ptype)
		{
			case SE_BYTE_T:
				intval = (SE_INT)*(SE_BYTE *)pval;
				break;
			case SE_SHORT_T:
				intval = (SE_INT)SE_XDTShortToAligned((SE_XSHORT*)&alignfix,pval);
				break;
			case SE_INT_T:
				intval = (SE_INT)SE_XDTIntToAligned((SE_XINT*)&alignfix,pval);
				break;
			case SE_LONG_T:
				intval = (SE_INT)SE_XDTLongToAligned((SE_XLONG*)&alignfix,pval);
				break;
			default:
				return SE_ERROR_CONTROLLER_ILLEGAL_CLUSTER_TYPE;
		}

		memcpy(&self->spawns.spawn[spawn].clusters[i],&intval,sizeof(SE_INT));
#ifdef _DEBUG
		printf("unpacked cluster id %d\n",intval);
#endif
	  }

  } 
  else 
  {
	int rootcount = 1;
	int rootcluster = 0;

#ifdef _DEBUG
    printf("Creating root spawn (on first cluster) - no placement necessary\n");

	printf("allocating %d bytes for spawn cluster list\n",sizeof(SE_INT));
#endif

	if ((okay = SE_XMemoryAlloc(sizeof(SE_INT),&self->spawns.spawn[spawn].users)) != SUCCESS)
	{
	  DEBUGF(("Out of memory while allocating spawn user list\n"));
	  return okay;
	}
	if ((okay = SE_XMemoryAlloc(sizeof(SE_INT),&self->spawns.spawn[spawn].clusters)) != SUCCESS)
	{
	  DEBUGF(("Out of memory while allocating spawn cluster list\n"));
	  return okay;
	}

	//
	// Set root count to be 1 always, and root cluster to be cluster 0
	//
	memcpy(&self->spawns.spawn[spawn].users[0],&rootcount,sizeof(SE_INT));
	memcpy(&self->spawns.spawn[spawn].clusters[0],&rootcluster,sizeof(SE_INT));

	memcpy(&self->spawns.spawn[spawn].count,&rootcount,sizeof(SE_INT));
	memcpy(&self->spawns.spawn[spawn].cluster_count,&rootcount,sizeof(SE_INT));

  }


  /*----------------------------------------
   * alloc object maybe
   *----------------------------------------*/

  if (object == INDEX_NULL)
  {
    if (self->objects.used < self->objects.size)
    {
      object = self->objects.used;
      self->objects.used++;
    }
    else
    {
      DEBUGF(("Out of objects\n"));
      return SE_ERROR_CONTROLLER_EXHAUSTED_OBJECTS;
    }
  }

  /*----------------------------------------
   * bind object
   *----------------------------------------*/

  self->objects.object[object].table = OBJECT_SPAWN;
  self->objects.object[object].index = spawn;
  self->spawns.spawn[spawn].object   = object;

  /*----------------------------------------
   * spawn is visible ...
   *----------------------------------------*/

  self->spawns.spawn[spawn].visible = TRUE;
  
  /*----------------------------------------
   * inherit one enable from owner agent ...
   *----------------------------------------*/

  if (self->spawns.spawn[spawn].visible)
  {
    if (flags & SE_SPAWN_VISIBLE)
    {
        if (agent != IDENT_NULL)
        {
            if (self->agents.agent[agent].enables > 0)
            {
                self->spawns.spawn[spawn].enables++;
            }
        }
        else
        {
            self->spawns.spawn[spawn].enables++;
        }
    }
  }

  /*----------------------------------------
   * process procedure, parameters
   *----------------------------------------*/

  if (size == 0)
  {
    SE_REFERENCE v;
	SE_INT p;

    if ((okay = ProgramProceduresProcedures(&self->program, &v)) != SUCCESS)
    {
      DEBUGF(("ProgramProceduresProcedures failed [0X%08X]\n", okay));
      return okay;
    }

	p = SE_XDTIntToAligned(&alignfix,v.pvalue) - 1;
//	p = *(SE_INT *)v.pvalue - 1;

    if ((okay = PackProcedure(p, 0, self->spawns.spawn[spawn].buff, MESSAGE_TAIL_LIMIT,
                              &self->spawns.spawn[spawn].size)) != SUCCESS)
    {
      DEBUGF(("PackProcedure failed [0X%08X]\n", okay));
      return okay;
    }
  }
  else
  {
	  self->spawns.spawn[spawn].size = size;
	  memcpy(self->spawns.spawn[spawn].buff, buff, size);
  }

  /*----------------------------------------
   * queue spawn
   *----------------------------------------*/

  self->spawns.spawn[spawn].link = INDEX_NULL;

  if (self->back != INDEX_NULL)
  {
    self->spawns.spawn[self->back].link = spawn;
  }

  self->back = spawn;

  if (self->frnt == INDEX_NULL)
  {
    self->frnt = self->back;
  }

  /*----------------------------------------
   * complete with success
   *----------------------------------------*/


  *spawn_p = spawn;
  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerDeleteSpawn
 * Purpose:  start an agent deleting (awaiting) one spawn
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerDeleteSpawn(Controller *self, unsigned spawn)
{
  if (self->rank == RANK_MINOR)
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }
  
#ifdef _DEBUG
  printf("deallocating spawn %d\n",spawn);
#endif
  if (self->spawns.spawn[spawn].users != NULL)
  {
	(void) SE_XMemoryFree((void*)&self->spawns.spawn[spawn].users);
  }
  if (self->spawns.spawn[spawn].clusters != NULL)
  {
	(void) SE_XMemoryFree((void*)&self->spawns.spawn[spawn].clusters);
  }

  /*----------------------------------------
   * record the spawn is deleting (awaiting)
   *----------------------------------------*/

  self->spawns.spawn[spawn].await = TRUE;

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerExitSpawn
 * Purpose:  one agent exits a spawn
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerExitSpawn(Controller *self, unsigned agent, unsigned spawn)
{
  if (self->rank == RANK_MINOR)
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }
  
  /*----------------------------------------
   * increment the spawn exits count
   *----------------------------------------*/

  self->spawns.spawn[spawn].exits++;

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerProcessSpawn
 * Purpose:  process one spawn
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerProcessSpawn(Controller *self, unsigned spawn)
{
  RespondAgentAwait respond;
  unsigned simulater, container, controller, ident, agent;
  int okay;

  if (self->rank == RANK_MINOR)
  {
    return SE_ERROR_CONTROLLER_RANK_SNAFU;
  }

  /*----------------------------------------
   * if the spawn is all spawned and all
   * exited and is also now awaited ...
   *----------------------------------------*/

  if ((self->spawns.spawn[spawn].await == TRUE) &&
      (self->spawns.spawn[spawn].spawn == self->spawns.spawn[spawn].count) &&
      (self->spawns.spawn[spawn].exits == self->spawns.spawn[spawn].count))
  {
    /*----------------------------------------
     * trace if visible
     *----------------------------------------*/

    if (self->spawns.spawn[spawn].visible &&
         (self->spawns.spawn[spawn].agent == INDEX_NULL || self->agents.agent[self->spawns.spawn[spawn].agent].visible))
    {
      if ((okay = ControllerProfileAwait(self, spawn)) != SUCCESS)
      {
        DEBUGF(("ControllerProfileDeleteSpawn failed [0X%08X]\n", okay));
        return okay;
      }
    }

    /*----------------------------------------
     * notify if visible enabled
     *----------------------------------------*/

    if (self->spawns.spawn[spawn].visible &&
        (self->spawns.spawn[spawn].agent == INDEX_NULL ||  self->agents.agent[self->spawns.spawn[spawn].agent].enables > 0))
    {
      if ((okay = ControllerNotifyDeleteSpawn(self, spawn)) != SUCCESS)
      {
        DEBUGF(("ControllerNotifyDeleteSpawn failed [0X%08X]\n", okay));
        return okay;
      }

      self->objects.object[self->spawns.spawn[spawn].object].index = INDEX_NULL;
    }

    /*----------------------------------------
     * is the spawn awaited by an agent ...
     *----------------------------------------*/

    if ((agent = self->spawns.spawn[spawn].agent) != INDEX_NULL)
    {
      /*----------------------------------------
       * send respond spawn delete
       *----------------------------------------*/

      simulater  = self->agents.agent[agent].simulater;
      container  = self->simulaters.simulater[simulater].container;
      controller = self->containers.container[container].controller;
  
      IDENT_CLR(ident);
      IDENT_SET_SIMULATER(ident, self->simulaters.simulater[simulater].index);
      IDENT_SET_CONTAINER(ident, self->containers.container[container].index);
      IDENT_SET_CONTROLLER(ident,  self->controllers.controller[controller].index);
      
      respond.status = SUCCESS;
      
      return ControllerIssueRespondAgentAwait(self, &respond, ident);
    }

    /*----------------------------------------
     * free the spawn
     *----------------------------------------*/

    self->spawns.spawn[spawn].link = self->spawns.free;
    self->spawns.free = self->spawns.spawn[spawn].link;
    self->spawns.used--;

  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerSignalSempahore
 * Purpose:  increment a semaphore count by some amount
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerSignalSemaphore(Controller *self, unsigned semaphore, unsigned count)
{

  /* increment count */
  self->semaphores.semaphore[semaphore].count += count;

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerWaitSemaphore
 * Purpose:  append an agent to a semaphore queue
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerWaitSemaphore(Controller *self, unsigned agent, unsigned semaphore, unsigned count)
{
  Queue *pq = NULL;

  /* increment await */
  self->semaphores.semaphore[semaphore].await += count;

  /* add to wait list */
  self->agents.agent[agent].link  = INDEX_NULL;

  pq = &self->semaphores.semaphore[semaphore].queue;

  if (self->semaphores.semaphore[semaphore].n_dist > 0)
  {
      int k = self->agents.agent[agent].simulater;
      int j = self->simulaters.simulater[k].container;
      int i = self->containers.container[j].controller;

      pq = &self->semaphores.semaphore[semaphore].dists[i];
  }

  if (pq->back != INDEX_NULL)
  {
    self->agents.agent[pq->back].link = agent;
  }

  pq->back = agent;

  if (pq->frnt == INDEX_NULL)
  {
    pq->frnt = pq->back;
  }

  pq->nmbr++;

  /* set waiting count */
  self->agents.agent[agent].waitingfor = count;

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerProcessSemaphore
 * Purpose: process the count and queue of a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerProcessSemaphore(Controller *self, unsigned semaphore)
{
  RespondSemaphoreWait respond;
  unsigned ident, agent, simulater, container, controller;
  int okay;

  for (;;)
  {
    Queue *pq = NULL;

    pq = &self->semaphores.semaphore[semaphore].queue;

    if (self->semaphores.semaphore[semaphore].n_dist > 0)
    {
        int i, j;

        for (j = 0, i = 1; i < (int) self->semaphores.semaphore[semaphore].n_dist; i++)
        {
            if (self->semaphores.semaphore[semaphore].dists[i].nmbr > self->semaphores.semaphore[semaphore].dists[j].nmbr)
            {
                j = i;
            }
        }

        pq = &self->semaphores.semaphore[semaphore].dists[j];
    }

    if ((agent = pq->frnt) == INDEX_NULL)
    {
      break;
    }

    if (self->semaphores.semaphore[semaphore].count < self->agents.agent[agent].waitingfor)
    {
      break;
    }

    self->semaphores.semaphore[semaphore].count -= self->agents.agent[agent].waitingfor;
    self->semaphores.semaphore[semaphore].await -= self->agents.agent[agent].waitingfor;
    
    pq->frnt = self->agents.agent[agent].link;

    if (pq->frnt == INDEX_NULL)
    {
      pq->back = INDEX_NULL;
    }

    pq->nmbr--;

    self->agents.agent[agent].link       = INDEX_NULL;
    self->agents.agent[agent].waitingfor = COUNT_NULL;
    
    /*----------------------------------------
     * issue respond
     *----------------------------------------*/

    IDENT_CLR(ident);

    simulater = self->agents.agent[agent].simulater;
    IDENT_SET_SIMULATER(ident, self->simulaters.simulater[simulater].index);

    container = self->simulaters.simulater[simulater].container;
    IDENT_SET_CONTAINER(ident, self->containers.container[container].index);

    if (self->rank == RANK_MAJOR)
    {
      controller = self->containers.container[container].controller;
      IDENT_SET_CONTROLLER(ident, self->controllers.controller[controller].index);
    }

    respond.status = SUCCESS;
    
    if ((okay = ControllerIssueRespondSemaphoreWait(self, &respond, ident)) != SUCCESS)
    {
      DEBUGF(("ControllerIssueRespondSemaphoreWait failed [0X%08X]\n", okay));
      return okay;
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerCreateSemaphore
 * Purpose: allocates and initialises a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerCreateSemaphore(Controller *self, unsigned object, unsigned agent, unsigned symbol, unsigned flags, unsigned *semaphore_p)
{
  unsigned semaphore;
  int i;

  /*----------------------------------------
   * alloc semaphore
   *----------------------------------------*/

  if ((semaphore = self->semaphores.free) == INDEX_NULL)
  {
    DEBUGF(("Out of semaphores\n"));
    return SE_ERROR_CONTROLLER_EXHAUSTED_SEMAPHORES;
  }
  else
  {
    self->semaphores.free                      = self->semaphores.semaphore[semaphore].link;
    self->semaphores.semaphore[semaphore].link = INDEX_NULL;
    self->semaphores.used++;
  }

  /*----------------------------------------
   * alloc object maybe
   *----------------------------------------*/

  if (object == INDEX_NULL)
  {
    if (self->objects.used < self->objects.size)
    {
      object = self->objects.used;
      self->objects.used++;
    }
    else
    {
      DEBUGF(("Out of objects\n"));
      return SE_ERROR_CONTROLLER_EXHAUSTED_OBJECTS;
    }
  }

  /*----------------------------------------
   * initialise semaphore
   *----------------------------------------*/

  self->semaphores.semaphore[semaphore].agent  = agent;
  self->semaphores.semaphore[semaphore].symbol = symbol;

  self->semaphores.semaphore[semaphore].object = INDEX_NULL;
  self->semaphores.semaphore[semaphore].visible = FALSE;
  self->semaphores.semaphore[semaphore].enables = 0;
    
  self->semaphores.semaphore[semaphore].flags  = flags;

  self->semaphores.semaphore[semaphore].controller = INDEX_NULL;

  for (i = 0; i < (int) self->semaphores.semaphore[semaphore].n_attacher; i++)
  {
    self->semaphores.semaphore[semaphore].attachers[i] = 0;
  }

  self->semaphores.semaphore[semaphore].count  = 0;
  self->semaphores.semaphore[semaphore].await  = 0;

  self->semaphores.semaphore[semaphore].queue.frnt = INDEX_NULL;
  self->semaphores.semaphore[semaphore].queue.back = INDEX_NULL;
  self->semaphores.semaphore[semaphore].queue.nmbr = 0;

  for (i = 0; i < (int) self->semaphores.semaphore[semaphore].n_dist; i++)
  {
    self->semaphores.semaphore[semaphore].dists[i].frnt = INDEX_NULL;
    self->semaphores.semaphore[semaphore].dists[i].back = INDEX_NULL;
    self->semaphores.semaphore[semaphore].dists[i].nmbr = 0;
  }

  /*----------------------------------------
   * bind object
   *----------------------------------------*/

  self->objects.object[object].table = OBJECT_SEMAPHORE;
  self->objects.object[object].index = semaphore;
  
  self->semaphores.semaphore[semaphore].object = object;

  /*----------------------------------------
   * is semaphore visible ...
   *----------------------------------------*/

  self->semaphores.semaphore[semaphore].visible = (flags & SE_SEMAPHORE_VISIBLE);

  /*----------------------------------------
   * inherit one enable from owner agent ...
   *----------------------------------------*/

  if (self->semaphores.semaphore[semaphore].visible)
  {
    if (self->rank == RANK_MAJOR)
    {
        if (agent != IDENT_NULL)
        {
            if (self->agents.agent[agent].enables > 0)
            {
                self->semaphores.semaphore[semaphore].enables++;
            }
        }
        else
        {
            self->semaphores.semaphore[semaphore].enables++;
        }
    }
    else
    {
        if (flags & DELEGATE_ENABLE)
        {
            self->semaphores.semaphore[semaphore].enables++;
        }
    }
  }

  /*----------------------------------------
   * completed with success
   *----------------------------------------*/

  *semaphore_p = semaphore;

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerInitialiseSemaphore
 * Purpose: allocates and initialises a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerInitialiseSemaphore(Controller *self, unsigned agent, unsigned symbol, unsigned flags, unsigned semaphore)
{
  int i;

  /*----------------------------------------
   * initialise semaphore
   *----------------------------------------*/

  self->semaphores.semaphore[semaphore].agent  = agent;
  self->semaphores.semaphore[semaphore].symbol = symbol;

  self->semaphores.semaphore[semaphore].object = INDEX_NULL;
  self->semaphores.semaphore[semaphore].visible = FALSE;
  self->semaphores.semaphore[semaphore].enables = 0;
    
  self->semaphores.semaphore[semaphore].flags  = flags;

  self->semaphores.semaphore[semaphore].controller = INDEX_NULL;

  for (i = 0; i < (int) self->semaphores.semaphore[semaphore].n_attacher; i++)
  {
    self->semaphores.semaphore[semaphore].attachers[i] = 0;
  }

  self->semaphores.semaphore[semaphore].count  = 0;

  self->semaphores.semaphore[semaphore].queue.frnt = INDEX_NULL;
  self->semaphores.semaphore[semaphore].queue.back = INDEX_NULL;
  self->semaphores.semaphore[semaphore].queue.nmbr = 0;

  for (i = 0; i < (int) self->semaphores.semaphore[semaphore].n_dist; i++)
  {
    self->semaphores.semaphore[semaphore].dists[i].frnt = INDEX_NULL;
    self->semaphores.semaphore[semaphore].dists[i].back = INDEX_NULL;
    self->semaphores.semaphore[semaphore].dists[i].nmbr = 0;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerDeleteSemaphore
 * Purpose: deallocates a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerDeleteSemaphore(Controller *self, unsigned semaphore)
{
  /*----------------------------------------
   * finalise semaphore
   *----------------------------------------*/

  /*----------------------------------------
   * free semaphore
   *----------------------------------------*/

  self->semaphores.semaphore[semaphore].link  = self->semaphores.free;
  self->semaphores.free                       = semaphore;
  self->semaphores.used--;

  /*----------------------------------------
   * unbind object
   *----------------------------------------*/

  self->objects.object[self->semaphores.semaphore[semaphore].object].index = INDEX_NULL;
  self->semaphores.semaphore[semaphore].object = INDEX_NULL;

  /*----------------------------------------
   * completed with success
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerCreateVariable
 * Purpose: allocates and initialises a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerCreateVariable(Controller *self, unsigned object, unsigned agent, unsigned symbol, unsigned flags, unsigned *variable_p)
{
  unsigned variable;
  int i;
  
  /*----------------------------------------
   * alloc variable
   *----------------------------------------*/

  if ((variable = self->variables.free) == INDEX_NULL)
  {
    DEBUGF(("Out of variables\n"));
    return SE_ERROR_CONTROLLER_EXHAUSTED_VARIABLES;
  }
  else
  {
    self->variables.free                    = self->variables.variable[variable].link;
    self->variables.variable[variable].link = INDEX_NULL;
    self->variables.used++;
  }

  /*----------------------------------------
   * initialise variable
   *----------------------------------------*/

  self->variables.variable[variable].agent = agent;
  self->variables.variable[variable].symbol = symbol;
   

  self->variables.variable[variable].object = INDEX_NULL;
  self->variables.variable[variable].visible = FALSE;
  self->variables.variable[variable].enables = 0;
    
  self->variables.variable[variable].flags  = flags;

  self->variables.variable[variable].controller = INDEX_NULL;

  for (i = 0; i < (int) self->variables.variable[variable].n_attacher; i++)
  {
    self->variables.variable[variable].attachers[i] = 0;
  }

  self->variables.variable[variable].type = SE_UNDEF_T;

 /*----------------------------------------
   * alloc object maybe
   *----------------------------------------*/

  if (object == INDEX_NULL)
  {
    if (self->objects.used < self->objects.size)
    {
      object = self->objects.used;
      self->objects.used++;
    }
    else
    {
      DEBUGF(("Out of objects\n"));
      return SE_ERROR_CONTROLLER_EXHAUSTED_OBJECTS;
    }
  }

  /*----------------------------------------
   * bind object
   *----------------------------------------*/

  self->objects.object[object].table = OBJECT_VARIABLE;
  self->objects.object[object].index = variable;
  
  self->variables.variable[variable].object = object;

  /*----------------------------------------
   * is variable visible ...
   *----------------------------------------*/

  self->variables.variable[variable].visible = (flags & SE_VARIABLE_VISIBLE);

  /*----------------------------------------
   * inherit one enable from owner agent ...
   *----------------------------------------*/

  if (self->variables.variable[variable].visible)
  {
    if (self->rank == RANK_MAJOR)
    {
        if (agent != IDENT_NULL)
        {
            if (self->agents.agent[agent].enables > 0)
            {
                self->variables.variable[variable].enables++;
            }
        }
        else
        {
            self->variables.variable[variable].enables++;
        }
    }
    else
    {
        if (flags & DELEGATE_ENABLE)
        {
            self->variables.variable[variable].enables++;
        }
    }
  }

  /*----------------------------------------
   * completed with success
   *----------------------------------------*/

  *variable_p = variable;

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerStoreVariable
 * Purpose: stores a value into a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerStoreVariable(Controller *self, unsigned variable, unsigned type, unsigned size, void *value)
{
  unsigned string;

  if (self->variables.variable[variable].type != type)
  {
    if (self->variables.variable[variable].type == SE_UNDEF_T)
    {
      /* define variable type */
      self->variables.variable[variable].type = type;

      /* alloc string if necessary */
      if (self->variables.variable[variable].type == SE_STRING_T)
      {
        /* alloc string */
    
        if ((string = self->strings.free) == INDEX_NULL)
        {
          DEBUGF(("Out of strings\n"));
          return SE_ERROR_CONTROLLER_EXHAUSTED_STRINGS;
        }
        else
        {
          self->strings.free                = self->strings.string[string].link;
          self->strings.string[string].link = INDEX_NULL;
          self->strings.used++;
        }

        self->strings.string[string].variable    = variable;
        self->variables.variable[variable].value.as_string = string;

	self->strings.string[string].size = 0;
	memset(self->strings.string[string].data, 0, SE_XSTRING_ALLOC);
      }
    }
    else
    if (type == SE_UNDEF_T)
    {
      /* dealloc string if necessary */
      if (self->variables.variable[variable].type == SE_STRING_T)
      {
        /* dealloc string */

        string = self->variables.variable[variable].value.as_string;
        
        self->strings.string[string].link = self->strings.free;
        self->strings.free                = string;
        self->strings.used--;
      }

      /* undefine variable type */
      self->variables.variable[variable].type = type;

    }
    else
    {
      return SE_ERROR_CONTROLLER_STORE_TYPE_ERROR;
    }
  }

  /*----------------------------------------
   * store value
   *----------------------------------------*/

  switch (type)
  {
  case SE_UNDEF_T:
    break;
  case SE_BYTE_T:
    self->variables.variable[variable].value.as_byte = *((SE_XBYTE *)value);
    break;
  case SE_SHORT_T:
    self->variables.variable[variable].value.as_short = *((short *)value);
    break;
  case SE_INT_T:
    self->variables.variable[variable].value.as_int = *((int *)value);
    break;
  case SE_LONG_T:
    self->variables.variable[variable].value.as_long = *((long *)value);
    break;
  case SE_FLOAT_T:
    self->variables.variable[variable].value.as_float = *((float *)value);
    break;
  case SE_DOUBLE_T:
    self->variables.variable[variable].value.as_double = *((double *)value);
    break;
  case SE_STRING_T:
    string = self->variables.variable[variable].value.as_string;
    if (size > SE_XSTRING_ALLOC)
    {
      return SE_ERROR_CONTROLLER_STORE_STRING_OVERFLOW;
    }
    self->strings.string[string].size = size;
    memcpy(self->strings.string[string].data, value, size);
    break;
  default:
    DEBUGF(("Unknown store type %d\n", type));
    return SE_ERROR_CONTROLLER_STORE_UNKNOWN_TYPE;
  }

  /*----------------------------------------
   * complete with success
   *----------------------------------------*/

  return SUCCESS;
}


/***********************************************************************
 * Function: ControllerAddVariable
 * Purpose: adds a value to a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerAddVariable(Controller *self, unsigned variable, unsigned type, unsigned size, void *value)
{
  long integer_val;
  double floating_val;

  /* error if the value is a string */
  if (type == SE_STRING_T)
  {
     return SE_ERROR_CONTROLLER_STORE_TYPE_ERROR;
  }

  /* error if its a string */
  if (self->variables.variable[variable].type == SE_STRING_T)
  {
     return SE_ERROR_CONTROLLER_STORE_TYPE_ERROR;
  }

  /* error if the value is undefined */
  if (type == SE_UNDEF_T)
  {
     return SE_ERROR_CONTROLLER_STORE_TYPE_ERROR;
  }

  /* error if the variable is undefined */
  if (self->variables.variable[variable].type == SE_UNDEF_T)
  {
     return SE_ERROR_CONTROLLER_STORE_TYPE_ERROR;
  }

  /*----------------------------------------
   * add + store value
   *----------------------------------------*/

  switch (type)
  {

  case SE_BYTE_T:
	integer_val = *((SE_XBYTE *)value);
//    self->variables.variable[variable].value.as_byte = *((SE_XBYTE *)value);
    break;
  case SE_SHORT_T:
	integer_val = *((short *)value);
//    self->variables.variable[variable].value.as_short = *((short *)value);
    break;
  case SE_INT_T:
	integer_val = *((int *)value);
//    self->variables.variable[variable].value.as_int = *((int *)value);
    break;
  case SE_LONG_T:
	integer_val = *((long *)value);
//    self->variables.variable[variable].value.as_long = *((long *)value);
    break;
  case SE_FLOAT_T:
    floating_val = *((float *)value);
//    self->variables.variable[variable].value.as_float = *((float *)value);
    break;
  case SE_DOUBLE_T:
    floating_val = *((double *)value);
//    self->variables.variable[variable].value.as_double = *((double *)value);
    break;
  default:
    DEBUGF(("Unknown store type %d\n", type));
    return SE_ERROR_CONTROLLER_STORE_UNKNOWN_TYPE;
  }


  switch (self->variables.variable[variable].type)
  {

  case SE_BYTE_T:
    self->variables.variable[variable].value.as_byte = self->variables.variable[variable].value.as_byte + (SE_XBYTE)integer_val;
    break;
  case SE_SHORT_T:
    self->variables.variable[variable].value.as_short = self->variables.variable[variable].value.as_short + (short)integer_val;
    break;
  case SE_INT_T:
    self->variables.variable[variable].value.as_int = self->variables.variable[variable].value.as_int + (int)integer_val;
    break;
  case SE_LONG_T:
    self->variables.variable[variable].value.as_long = self->variables.variable[variable].value.as_long + integer_val;
    break;
  case SE_FLOAT_T:
    self->variables.variable[variable].value.as_float = self->variables.variable[variable].value.as_float + (float)floating_val;
    break;
  case SE_DOUBLE_T:
    self->variables.variable[variable].value.as_double = self->variables.variable[variable].value.as_double + floating_val;
    break;
  default:
    DEBUGF(("Unknown store type %d\n", type));
    return SE_ERROR_CONTROLLER_STORE_UNKNOWN_TYPE;
  }

  /*----------------------------------------
   * complete with success
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerStoreSemaphore
 * Purpose: stores a value into a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerStoreSemaphore(Controller *self, unsigned semaphore, unsigned type, unsigned size, void *value)
{
  int alignfix;
  self->semaphores.semaphore[semaphore].count = SE_XDTIntToAligned(&alignfix,value);
//  self->semaphores.semaphore[semaphore].count = *((int *)value);
  /*----------------------------------------
   * complete with success
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerFetchVariable
 * Purpose: fetches a value from a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerFetchVariable(Controller *self, unsigned variable, unsigned type, unsigned *size_p, void *value)
{
  unsigned string, size;
  int alignfix;

  if (self->variables.variable[variable].type != type)
  {
    *size_p = 0;

    return SE_ERROR_CONTROLLER_FETCH_TYPE_ERROR;
  }

  /*----------------------------------------
   * fetch value
   *----------------------------------------*/

  switch (type)
  {
  case SE_UNDEF_T:
  {
    size = 0;

    break;
  }
  case SE_BYTE_T:
  {
    size = sizeof(SE_BYTE);
    memcpy(value, &(self->variables.variable[variable].value.as_byte),sizeof(SE_BYTE));
//    *((SE_BYTE *)value) = (SE_BYTE) self->variables.variable[variable].value.as_byte;
    break;
  }
  case SE_SHORT_T:
  {
    size = sizeof(SE_SHORT);
    memcpy(value, &(self->variables.variable[variable].value.as_short),sizeof(SE_SHORT));
//    *((SE_SHORT *)value) = (SE_SHORT) self->variables.variable[variable].value.as_short;
    break;
  }
  case SE_INT_T:
  {
    size = sizeof(SE_INT);
    memcpy(value, &(self->variables.variable[variable].value.as_int),sizeof(SE_INT));
//    *((SE_INT *)value) = (SE_INT) self->variables.variable[variable].value.as_int;
    break;
  }
  case SE_LONG_T:
  {
    size = sizeof(SE_LONG);
    memcpy(value, &(self->variables.variable[variable].value.as_long),sizeof(SE_LONG));
//    *((SE_LONG *)value) = (SE_LONG) self->variables.variable[variable].value.as_long;
    break;
  }
  case SE_FLOAT_T:
  {
    size = sizeof(SE_FLOAT);
    memcpy(value, &(self->variables.variable[variable].value.as_float),sizeof(SE_FLOAT));
//    *((SE_FLOAT *)value) = (SE_FLOAT) self->variables.variable[variable].value.as_float;
    break;
  }
  case SE_DOUBLE_T:
  {
    size = sizeof(SE_DOUBLE);
    memcpy(value, &(self->variables.variable[variable].value.as_double),sizeof(SE_DOUBLE));
//    *((SE_DOUBLE *)value) = (SE_DOUBLE) self->variables.variable[variable].value.as_double;
    break;
  }
  case SE_STRING_T:
  {
    size = (-1);
    string = self->variables.variable[variable].value.as_string;
    size = SE_XDTIntToAligned(&alignfix,&self->strings.string[string].size);
//    size = self->strings.string[string].size;
    memcpy(value, self->strings.string[string].data, size);
    size = strlen(value);
    break;
  }
  default:
    DEBUGF(("Unknown fetch type %d\n", type));
    return SE_ERROR_CONTROLLER_FETCH_UNKNOWN_TYPE;
  }

  /*----------------------------------------
   * complete with success
   *----------------------------------------*/

  *size_p = size;

  return SUCCESS;
}


/***********************************************************************
 * Function: ControllerFetchSemaphore
 * Purpose: fetches a value from a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerFetchSemaphore(Controller *self, unsigned semaphore, unsigned type, unsigned *size_p, void *value)
{

  memcpy(value,&(self->semaphores.semaphore[semaphore].await),sizeof(SE_INT));
//  *((SE_INT *)value) = (SE_INT) self->semaphores.semaphore[semaphore].await;

  /*----------------------------------------
   * complete with success
   *----------------------------------------*/

  *size_p = sizeof(SE_INT);

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerDeleteVariable
 * Purpose: deallocates a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerDeleteVariable(Controller *self, unsigned variable)
{
  /*----------------------------------------
   * dealloc string if necessary
   *----------------------------------------*/

  if (self->variables.variable[variable].type == SE_STRING_T)
  {
    /* dealloc string */
    unsigned string;

    string = self->variables.variable[variable].value.as_string;

    self->strings.string[string].link = self->strings.free;
    self->strings.free                = string;
    self->strings.used--;
  }

  /*----------------------------------------
   * undef variable
   *----------------------------------------*/
  self->variables.variable[variable].type = SE_UNDEF_T;

  /*----------------------------------------
   * free variable
   *----------------------------------------*/

  self->variables.variable[variable].link  = self->variables.free;
  self->variables.free                     = variable;
  self->variables.used--;

  /*----------------------------------------
   * unbind object
   *----------------------------------------*/

  self->objects.object[self->variables.variable[variable].object].index = INDEX_NULL;
  self->variables.variable[variable].object = INDEX_NULL;

  /*----------------------------------------
   * completed with success
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerNotifyCreateSpawn
 * Purpose: notifies creation of spawn
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerNotifyCreateSpawn(Controller *self, unsigned ident)
{
    NotifySpawnCreate notify;
    int okay;

    notify.ident  = self->spawns.spawn[ident].object;
    notify.symbol = self->spawns.spawn[ident].symbol;
    notify.agent  = self->spawns.spawn[ident].agent;
    if (notify.agent != IDENT_NULL)
    {
      notify.agent = self->agents.agent[notify.agent].object;
    }

    if ((okay = ControllerIssueNotifySpawnCreate(self, &notify, IDENT_NULL)) != SUCCESS)
    {
      DEBUGF(("ControllerIssueNotifySpawnCreate failed [0X%08X]\n", okay));
      return okay;
    }
 
    return SUCCESS;
}

/***********************************************************************
 * Function: ControllerNotifyDeleteSpawn
 * Purpose: notifies deletion of spawn
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerNotifyDeleteSpawn(Controller *self, unsigned ident)
{
    NotifySpawnDelete notify;
    int okay;

    notify.ident = self->spawns.spawn[ident].object;

    if ((okay = ControllerIssueNotifySpawnDelete(self, &notify, IDENT_NULL)) != SUCCESS)
    {
      DEBUGF(("ControllerIssueNotifySpawnDelete failed [0X%08X]\n", okay));
      return okay;
    }
  
    return SUCCESS;
}

/***********************************************************************
 * Function: ControllerNotifyStartAgent
 * Purpose: notifies spawn of an agent
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerNotifyStartAgent(Controller *self, unsigned ident)
{
    NotifyAgentStart notify;
    int okay;

    notify.ident  = self->agents.agent[ident].object;
    notify.symbol = self->agents.agent[ident].symbol;
    notify.spawn  = self->agents.agent[ident].spawn;
    if (notify.spawn != INDEX_NULL)
    {
      notify.spawn  = self->spawns.spawn[notify.spawn].object;
    }

    if ((okay = ControllerIssueNotifyAgentStart(self, &notify, IDENT_NULL)) != SUCCESS)
    {
      DEBUGF(("ControllerIssueNotifyAgentStart failed [0X%08X]\n", okay));
      return okay;
    }
  
    return SUCCESS;
}

/***********************************************************************
 * Function: ControllerNotifyExitsAgent
 * Purpose: notifies exits of an agent
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerNotifyExitsAgent(Controller *self, unsigned ident)
{
    NotifyAgentExits notify;
    int okay;

    notify.ident  = self->agents.agent[ident].object;

    if ((okay = ControllerIssueNotifyAgentExits(self, &notify, IDENT_NULL)) != SUCCESS)
    {
      DEBUGF(("ControllerIssueNotifyAgentExits failed [0X%08X]\n", okay));
      return okay;
    }

    return SUCCESS;
}

/***********************************************************************
 * Function: ControllerNotifyCreateVariable
 * Purpose: notifies creation of a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerNotifyCreateVariable(Controller *self, unsigned ident)
{
    NotifyVariableCreate notify;
    int okay;

     
    notify.ident  = self->variables.variable[ident].object;
    notify.symbol = self->variables.variable[ident].symbol;
    notify.agent  = self->variables.variable[ident].agent;
    if (notify.agent != IDENT_NULL)
    {
      notify.agent = self->agents.agent[notify.agent].object;
    }

    if ((okay = ControllerIssueNotifyVariableCreate(self, &notify, IDENT_NULL)) != SUCCESS)
    {
      DEBUGF(("ControllerIssueNotifyVariableCreate failed [0X%08X]\n", okay));
      return okay;
    }
  
    return SUCCESS;
}

/***********************************************************************
 * Function: ControllerNotifyUpdateVariable
 * Purpose: notifies update of a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerNotifyUpdateVariable(Controller *self, unsigned ident)
{
  NotifyVariableUpdate notify;
  int okay;

  notify.ident  = self->variables.variable[ident].object;
  notify.type   = self->variables.variable[ident].type;

  if ((okay = ControllerFetchVariable(self, ident, notify.type, &notify.size, notify.tail)) != SUCCESS)
  {
    DEBUGF(("ControllerFetchVariable failed [0X%08X]\n", okay));
    return okay;
  }
              
  if ((okay = ControllerIssueNotifyVariableUpdate(self, &notify, IDENT_NULL)) != SUCCESS)
  {
    DEBUGF(("ControllerIssueNotifyVariableUpdate failed [0X%08X]\n", okay));
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerNotifyDeleteVariable
 * Purpose: notifies deletion of a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerNotifyDeleteVariable(Controller *self, unsigned ident)
{
    NotifyVariableDelete notify;
    int okay;

    notify.ident  = self->variables.variable[ident].object;

    if ((okay = ControllerIssueNotifyVariableDelete(self, &notify, IDENT_NULL)) != SUCCESS)
    {
      DEBUGF(("ControllerIssueNotifyVariableDelete failed [0X%08X]\n", okay));
      return okay;
    }

    return SUCCESS;
}

/***********************************************************************
 * Function: ControllerNotifyCreateSemaphore
 * Purpose: notifies creation of a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerNotifyCreateSemaphore(Controller *self, unsigned ident)
{
    NotifySemaphoreCreate notify;
    int okay;

    notify.ident  = self->semaphores.semaphore[ident].object;
    notify.symbol = self->semaphores.semaphore[ident].symbol;
    notify.agent  = self->semaphores.semaphore[ident].agent;
    if (notify.agent != IDENT_NULL)
    {
      notify.agent = self->agents.agent[notify.agent].object;
    }

    if ((okay = ControllerIssueNotifySemaphoreCreate(self, &notify, IDENT_NULL)) != SUCCESS)
    {
      DEBUGF(("ControllerIssueNotifySemaphoreCreate failed [0X%08X]\n", okay));
      return okay;
    }

    return SUCCESS;
}

/***********************************************************************
 * Function: ControllerNotifyUpdateSemaphore
 * Purpose: notifies creation of a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerNotifyUpdateSemaphore(Controller *self, unsigned ident)
{
  NotifySemaphoreUpdate notify;
  int okay;

  notify.ident  = self->semaphores.semaphore[ident].object;
  notify.count  = self->semaphores.semaphore[ident].count;
  notify.await  = self->semaphores.semaphore[ident].await;

  if ((okay = ControllerIssueNotifySemaphoreUpdate(self, &notify, IDENT_NULL)) != SUCCESS)
  {
    DEBUGF(("ControllerIssueNotifySemaphoreUpdate failed [0X%08X]\n", okay));
    return okay;
  }
  
  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerNotifyDeleteSemaphore
 * Purpose: notifies deletion of a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerNotifyDeleteSemaphore(Controller *self, unsigned ident)
{
    NotifySemaphoreDelete notify;
    int okay;

    notify.ident  = self->semaphores.semaphore[ident].object;

    if ((okay = ControllerIssueNotifySemaphoreDelete(self, &notify, IDENT_NULL)) != SUCCESS)
    {
      DEBUGF(("ControllerIssueNotifySemaphoreDelete failed [0X%08X]\n", okay));
      return okay;
    }
  

    return SUCCESS;
}

/***********************************************************************
 * Function: ControllerNotifyUserdefined
 * Purpose: notifies a user defined (component interface Trace method?)
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerNotifyUserdefined(Controller *self, SE_XUINT32 agent, SE_XINT64 stamp, SE_XUINT32 size, SE_XBYTE *data)
{
    if ((self->cntrl & PROGRAM_TRACE_NOTIFY) == PROGRAM_TRACE_NOTIFY)
    {
        NotifyUserdefined notify;
        int okay;

        notify.ident = agent;

        notify.lo32 = (SE_XUINT32)((stamp      ) & 0XFFFFFFFF);
        notify.hi32 = (SE_XUINT32)((stamp >> 32) & 0XFFFFFFFF);
        
        notify.size = size;

        if (size > 0)
        {
            memcpy(notify.tail, data, size);
        }

        if ((okay = ControllerIssueNotifyUserdefined(self, &notify, IDENT_NULL)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueNotifyUserdefined failed [0X%08X]\n", okay));
          return okay;
        }
    }  

    return SUCCESS;
}

/***********************************************************************
 * Function: ControllerNotifyTraceh
 * Purpose: notifies a traceh 
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerNotifyTraceh(Controller *self, SE_XUINT32 agent, SE_XINT64 stamp, SE_XUINT32 size, SE_XBYTE *data)
{
    if ((self->cntrl & PROGRAM_TRACE_NOTIFY) == PROGRAM_TRACE_NOTIFY)
    {
        NotifyTraceh notify;
        int okay;

        notify.ident = agent;

        notify.lo32 = (SE_XUINT32)((stamp      ) & 0XFFFFFFFF);
        notify.hi32 = (SE_XUINT32)((stamp >> 32) & 0XFFFFFFFF);
        
        notify.size = size;

        if (size > 0)
        {
            memcpy(notify.tail, data, size);
        }

        if ((okay = ControllerIssueNotifyTraceh(self, &notify, IDENT_NULL)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueNotifyTraceh failed [0X%08X]\n", okay));
          return okay;
        }
    }  

    return SUCCESS;
}
/***********************************************************************
 * Function: ControllerNotifyUsermessage
 * Purpose: notifies a user message (component interface Print method?)
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerNotifyUsermessage(Controller *self, SE_XUINT32 agent, SE_XINT64 stamp, SE_XUINT32 size, SE_XBYTE *data)
{
    if ((self->cntrl & PROGRAM_TRACE_NOTIFY) == PROGRAM_TRACE_NOTIFY)
    {
        NotifyUsermessage notify;
        int okay;

        notify.ident = agent;

        notify.lo32 = (SE_XUINT32)((stamp      ) & 0XFFFFFFFF);
        notify.hi32 = (SE_XUINT32)((stamp >> 32) & 0XFFFFFFFF);
        
        notify.size = size;

        if (size > 0)
        {
            memcpy(notify.tail, data, size);
        }

        if ((okay = ControllerIssueNotifyUsermessage(self, &notify, IDENT_NULL)) != SUCCESS)
        {
          DEBUGF(("ControllerIssueNotifyUsermessage failed [0X%08X]\n", okay));
          return okay;
        }
    }  

    return SUCCESS;
}

/***********************************************************************
 * Function: ControllerXControllee
 * Purpose:  receive and handle messages from controllee
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

void ControllerXControllee(void *parameter)
{
  XControllee *x = (XControllee *)parameter;
  int okay;

  for (;;)
  {
    if ((okay = SE_XChannelRecv(&x->channel, &x->m, MESSAGE_BYTE_MINIM)) != SUCCESS)
    {
        DEBUGF(("ControllerXControllee: SE_XChannelRecv failed [%08X]\n", okay));
        break;
    }

    MessageToNative(&x->m);

    if (x->m.head.type != 0XFFFF)
    {
        if (x->m.head.len > MESSAGE_BYTE_MINIM)
        {
            if ((okay = SE_XChannelRecv(&x->channel, x->m.tail, (x->m.head.len - MESSAGE_BYTE_MINIM))) != SUCCESS)
            {
                DEBUGF(("ControllerXControllee: SE_XChannelRecv failed [%08X]\n", okay));
                break;
            }
MessageTailToNative(&x->m);
        }

        if (x->m.head.type == MESSAGE_CONTROL_FINISH)
        {
          break;
        }

//
// Initialisation bug
//
// doing ControllerHandleMessage directly seems to lock the engine during init
// thus we now buffer all messages
//
// should look into this more
//
        if (((x->m.head.type & MESSAGE_CLASS) == MESSAGE_REQUEST) ||
            ((x->m.head.type & MESSAGE_CLASS) == MESSAGE_RESPOND))
        {
          if ((okay = ControllerBufferMessage(x->controller, &x->m)) != SUCCESS)
          {
            DEBUGF(("ControllerXControllee: ControllerBufferMessage failed [0X%08X]\n", okay));
            break;
          }
        }
        else
        {
//          if ((okay = ControllerHandleMessage(x->controller, &x->m)) != SUCCESS)
//          {
//            DEBUGF(("ControllerXControllee: ControllerHandleMessage failed [0X%08X]\n", okay));
//            break;
//          }
          if ((okay = ControllerGrowableBufferMessage(x->controller, &x->m)) != SUCCESS)
          {
            DEBUGF(("ControllerXControllee: ControllerGrowableBufferMessage failed [0X%08X]\n", okay));
            break;
          }
        }
    }
    else
    {
        memcpy(&x->a, &x->m, MESSAGE_BYTE_MINIM);
        MessageToNeutral((Message*)&x->a);

        if (x->a.hdr.len > MESSAGE_BODY_LIMIT)
        {
            if ((okay = SE_XChannelRecv(&x->channel, &x->a.buf[MESSAGE_BODY_LIMIT], (x->a.hdr.len - MESSAGE_BODY_LIMIT))) != SUCCESS)
            {
                DEBUGF(("ControllerXControllee: SE_XChannelRecv failed [%08X]\n", okay));
                break;
            }
        }

        if ((okay = SE_XMutexClaim(&x->controller->lock)) != SUCCESS)
        {
            DEBUGF(("ControllerXControllee: SE_XMutexClaim failed [%d]\n", okay));
            break;
        }

        if ((okay = SE_XChannelSend(&x->controller->channel, &x->a, MESSAGE_BYTE_MINIM)) != SUCCESS)
        {
            DEBUGF(("ControllerXControllee: SE_XChannelSend failed [%d]\n", okay));
            break;
        }

        if (x->a.hdr.len > MESSAGE_BODY_LIMIT)
        {
            if ((okay = SE_XChannelSend(&x->controller->channel, &x->a.buf[MESSAGE_BODY_LIMIT], (x->a.hdr.len - MESSAGE_BODY_LIMIT))) != SUCCESS)
            {
                DEBUGF(("ControllerXControllee: SE_XChannelSend failed [%d]\n", okay));
                break;
            }
        }

        if ((okay = SE_XMutexRelease(&x->controller->lock)) != SUCCESS)
        {
            DEBUGF(("ControllerXControllee: SE_XMutexClaim failed [%d]\n", okay));
            break;
        }
    }
  }

  if (okay != SUCCESS)
  {
    x->error = okay;
  }
}

/***********************************************************************
 * Function: ControllerXController
 * Purpose:  receive and handle messages from user or major
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

void ControllerXController(void *parameter)
{
  Controller *self = (Controller *)parameter;
  Message message;
  int okay;

  for (;;)
  {
    if ((okay = ControllerAcceptMessage(self, &message)) != SUCCESS)
    {
      DEBUGF(("ControllerXController: AcceptMessage failed [0X%08X]\n", okay));
      break;
    }

    if (message.head.type == MESSAGE_CONTROL_FINISH)
    {
      self->state |= PROGRAM_FINISH;
      break;
    }

    if (((message.head.type & MESSAGE_CLASS) == MESSAGE_REQUEST) ||
        ((message.head.type & MESSAGE_CLASS) == MESSAGE_RESPOND))
    {
//	MessageToNeutral(&message);    

//       if (self->rank != RANK_MAJOR) 
//       {
MessageTailToNative(&message);
//       }

       if ((okay = ControllerBufferMessage(self, &message)) != SUCCESS)
       {
         DEBUGF(("ControllerXController: BufferMessage failed [0X%08X]\n", okay));
         break;
       }
    }
    else
    {
MessageTailToNative(&message);
      if ((okay = ControllerHandleMessage(self, &message)) != SUCCESS)
      {
        DEBUGF(("ControllerXController: HandleMessage failed [0X%08X]\n", okay));
        break;
      }
    }
  }

  if (okay != SUCCESS)
  {
    self->state |= PROGRAM_FAILED;
    self->error = okay;
  }
}

/***********************************************************************
 * Function: ControllerHandleMessage
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleMessage(Controller *self, Message *message /*, unsigned index */)
{
  int okay, dokay;

  /*---------------------------------------- 
   * invoke message handler or failure
   *----------------------------------------*/

  if ((okay = SE_XMutexClaim(&self->lock)) != SUCCESS)
  {
    DEBUGF(("ControllerHandleMessage: MutexClaim failed [0X%08X]\n", okay));
    return okay;
  }
  
  switch (message->head.type & MESSAGE_CLASS)
  {
  case MESSAGE_CONTROL:
    okay = ControllerHandleControl(self, (Control *)message, message->head.ident);
    break;
  case MESSAGE_REQUEST:
    okay = ControllerHandleRequest(self, (Request *)message, message->head.ident);
    break;
  case MESSAGE_RESPOND:
    okay = ControllerHandleRespond(self, (Respond *)message, message->head.ident);
    break;
  case MESSAGE_NOTIFY:
    okay = ControllerHandleNotify(self, (Notify *)message, message->head.ident);
    break;
  default:
    DEBUGF(("ControllerHandleMessage: Unhandled message in controller [0X%08X]\n", message->head.type));
    okay = SE_ERROR_CONTROLLER_UNHANDLED_MESSAGE;
  }

  if ((dokay = SE_XMutexRelease(&self->lock)) != SUCCESS)
  {
    DEBUGF(("ControllerHandleMessage: MutexRelease failed [0X%08X]\n", dokay));
    return dokay;
  }

  return okay;
}

/***********************************************************************
 * Function: ControllerHandleControl
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleControl(Controller *self, Control *control, unsigned ident)
{
  int okay;

  switch (control->head.type)
  {
    case MESSAGE_CONTROL_FINISH:
    {
      okay = SUCCESS;
      break;
    }
    case MESSAGE_CONTROL_FAILED:
    {
      okay = ((ControlFailed *)control)->code;
      break;
    }
    case MESSAGE_CONTROL_VARIABLE_CREATE:
    {
      okay = ControllerHandleControlVariableCreate(self, (ControlVariableCreate *)control, ident);
      break;
    }
    case MESSAGE_CONTROL_VARIABLE_UPDATE:
    {
      okay = ControllerHandleControlVariableUpdate(self, (ControlVariableUpdate *)control, ident);
      break;
    }
    case MESSAGE_CONTROL_VARIABLE_DELETE:
    {
      okay = ControllerHandleControlVariableDelete(self, (ControlVariableDelete *)control, ident);
      break;
    }
    case MESSAGE_CONTROL_ABORT:
    {
      okay = ControllerHandleControlAbort(self, (ControlAbort *)control, ident);
      break;
    }
    default:
    {
      DEBUGF(("ControllerHandleControl: Unhandled control in controller [0X%08X]\n", control->head.type));
      okay = SE_ERROR_CONTROLLER_UNHANDLED_MESSAGE;
    }
  }

  return okay;
}

/***********************************************************************
 * Function: ControllerHandleRequest
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRequest(Controller *self, Request *request, unsigned ident)
{
  int okay;

  switch (request->head.type)
  {
    case MESSAGE_REQUEST_AGENT_EXIT:
    {
      okay = ControllerHandleRequestAgentExit(self, (RequestAgentExit *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_AGENT_SPAWN:
    {
      okay = ControllerHandleRequestAgentSpawn(self, (RequestAgentSpawn *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_AGENT_AWAIT:
    {
      okay = ControllerHandleRequestAgentAwait(self, (RequestAgentAwait *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_VARIABLE_CREATE:
    {
      okay = ControllerHandleRequestVariableCreate(self, (RequestVariableCreate *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_VARIABLE_ATTACH:
    {
      okay = ControllerHandleRequestVariableAttach(self, (RequestVariableAttach *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_VARIABLE_DETACH:
    {
      okay = ControllerHandleRequestVariableDetach(self, (RequestVariableDetach *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_VARIABLE_DELETE:
    {
      okay = ControllerHandleRequestVariableDelete(self, (RequestVariableDelete *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_VARIABLE_FETCH:
    {
      okay = ControllerHandleRequestVariableFetch(self, (RequestVariableFetch *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_VARIABLE_FETCHADD:
    {
      okay = ControllerHandleRequestVariableFetchAdd(self, (RequestVariableFetchAdd *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_SEMAPHORE_FETCH:
    {
      okay = ControllerHandleRequestSemaphoreFetch(self, (RequestSemaphoreFetch *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_VARIABLE_STORE:
    {
      okay = ControllerHandleRequestVariableStore(self, (RequestVariableStore *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_SEMAPHORE_STORE:
    {
      okay = ControllerHandleRequestSemaphoreStore(self, (RequestSemaphoreStore *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_SEMAPHORE_CREATE:
    {
      okay = ControllerHandleRequestSemaphoreCreate(self, (RequestSemaphoreCreate *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_SEMAPHORE_ATTACH:
    {
      okay = ControllerHandleRequestSemaphoreAttach(self, (RequestSemaphoreAttach *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_SEMAPHORE_DETACH:
    {
      okay = ControllerHandleRequestSemaphoreDetach(self, (RequestSemaphoreDetach *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_SEMAPHORE_DELETE:
    {
      okay = ControllerHandleRequestSemaphoreDelete(self, (RequestSemaphoreDelete *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_SEMAPHORE_SIGNAL:
    {
      okay = ControllerHandleRequestSemaphoreSignal(self, (RequestSemaphoreSignal *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_SEMAPHORE_WAIT:
    {
      okay = ControllerHandleRequestSemaphoreWait(self, (RequestSemaphoreWait *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_SPAWN_ATTACH:
    {
      okay = ControllerHandleRequestSpawnAttach(self, (RequestSpawnAttach *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_SPAWN_DETACH:
    {
      okay = ControllerHandleRequestSpawnDetach(self, (RequestSpawnDetach *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_AGENT_ATTACH:
    {
      okay = ControllerHandleRequestAgentAttach(self, (RequestAgentAttach *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_AGENT_DETACH:
    {
      okay = ControllerHandleRequestAgentDetach(self, (RequestAgentDetach *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_PROGRAM_START:
    {
      okay = ControllerHandleRequestProgramStart(self, (RequestProgramStart *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_PROGRAM_ABORT:
    {
      okay = ControllerHandleRequestProgramAbort(self, (RequestProgramAbort *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_PROGRAM_SUSPEND:
    {
      okay = ControllerHandleRequestProgramSuspend(self, (RequestProgramSuspend *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_PROGRAM_CONTINUE:
    {
      okay = ControllerHandleRequestProgramContinue(self, (RequestProgramContinue *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_PROGRAM_EXITS:
    {
      okay = ControllerHandleRequestProgramExits(self, (RequestProgramExits *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_TRACE:
    {
      okay = ControllerHandleRequestTrace(self, (RequestTrace *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_TRACEH:
    {
      okay = ControllerHandleRequestTraceh(self, (RequestTraceh *)request, ident);
      break;
    }
    case MESSAGE_REQUEST_PRINT:
    {
      okay = ControllerHandleRequestPrint(self, (RequestPrint *)request, ident);
      break;
    }
    default:
    {
      DEBUGF(("ControllerHandleRequest: Unhandled request in controller [0X%08X]\n", request->head.type));
      okay = SE_ERROR_CONTROLLER_UNHANDLED_MESSAGE;
    }
  }

  return okay;
}

/***********************************************************************
 * Function: ControllerHandleRespond
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleRespond(Controller *self, Respond *respond, unsigned ident)
{
  int okay;

  switch (respond->head.type)
  {
    case MESSAGE_RESPOND_AGENT_EXIT:
    {
      okay = ControllerHandleRespondAgentExit(self, (RespondAgentExit *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_AGENT_SPAWN:
    {
      okay = ControllerHandleRespondAgentSpawn(self, (RespondAgentSpawn *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_AGENT_AWAIT:
    {
      okay = ControllerHandleRespondAgentAwait(self, (RespondAgentAwait *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_VARIABLE_CREATE:
    {
      okay = ControllerHandleRespondVariableCreate(self, (RespondVariableCreate *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_VARIABLE_ATTACH:
    {
      okay = ControllerHandleRespondVariableAttach(self, (RespondVariableAttach *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_VARIABLE_DETACH:
    {
      okay = ControllerHandleRespondVariableDetach(self, (RespondVariableDetach *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_VARIABLE_DELETE:
    {
      okay = ControllerHandleRespondVariableDelete(self, (RespondVariableDelete *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_VARIABLE_FETCH:
    {
      okay = ControllerHandleRespondVariableFetch(self, (RespondVariableFetch *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_VARIABLE_FETCHADD:
    {
      okay = ControllerHandleRespondVariableFetchAdd(self, (RespondVariableFetchAdd *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_SEMAPHORE_FETCH:
    {
      okay = ControllerHandleRespondSemaphoreFetch(self, (RespondSemaphoreFetch *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_VARIABLE_STORE:
    {
      okay = ControllerHandleRespondVariableStore(self, (RespondVariableStore *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_SEMAPHORE_STORE:
    {
      okay = ControllerHandleRespondSemaphoreStore(self, (RespondSemaphoreStore *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_SEMAPHORE_CREATE:
    {
      okay = ControllerHandleRespondSemaphoreCreate(self, (RespondSemaphoreCreate *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_SEMAPHORE_ATTACH:
    {
      okay = ControllerHandleRespondSemaphoreAttach(self, (RespondSemaphoreAttach *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_SEMAPHORE_DETACH:
    {
      okay = ControllerHandleRespondSemaphoreDetach(self, (RespondSemaphoreDetach *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_SEMAPHORE_DELETE:
    {
      okay = ControllerHandleRespondSemaphoreDelete(self, (RespondSemaphoreDelete *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_SEMAPHORE_SIGNAL:
    {
      okay = ControllerHandleRespondSemaphoreSignal(self, (RespondSemaphoreSignal *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_SEMAPHORE_WAIT:
    {
      okay = ControllerHandleRespondSemaphoreWait(self, (RespondSemaphoreWait *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_SPAWN_ATTACH:
    {
      okay = ControllerHandleRespondSpawnAttach(self, (RespondSpawnAttach *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_SPAWN_DETACH:
    {
      okay = ControllerHandleRespondSpawnDetach(self, (RespondSpawnDetach *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_AGENT_ATTACH:
    {
      okay = ControllerHandleRespondAgentAttach(self, (RespondAgentAttach *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_AGENT_DETACH:
    {
      okay = ControllerHandleRespondAgentDetach(self, (RespondAgentDetach *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_PROGRAM_START:
    {
      okay = ControllerHandleRespondProgramStart(self, (RespondProgramStart *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_PROGRAM_ABORT:
    {
      okay = ControllerHandleRespondProgramAbort(self, (RespondProgramAbort *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_PROGRAM_SUSPEND:
    {
      okay = ControllerHandleRespondProgramSuspend(self, (RespondProgramSuspend *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_PROGRAM_CONTINUE:
    {
      okay = ControllerHandleRespondProgramContinue(self, (RespondProgramContinue *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_PROGRAM_EXITS:
    {
      okay = ControllerHandleRespondProgramExits(self, (RespondProgramExits *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_TRACEH:
    {
      okay = ControllerHandleRespondTraceh(self, (RespondTraceh *)respond, ident);
      break;
    }
    case MESSAGE_RESPOND_PRINT:
    {
      okay = ControllerHandleRespondPrint(self, (RespondPrint *)respond, ident);
      break;
    }
    default:
    {
      DEBUGF(("ControllerHandleRespond: Unhandled respond in controller [0X%08X]\n", respond->head.type));
      okay = SE_ERROR_CONTROLLER_UNHANDLED_MESSAGE;
    }
  }

  return okay;
}

/***********************************************************************
 * Function: ControllerHandleNotify
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerHandleNotify(Controller *self, Notify *notify, unsigned ident)
{
  int okay;

  switch (notify->head.type)
  {
    case MESSAGE_NOTIFY_SPAWN_CREATE:
    {
      okay = ControllerHandleNotifySpawnCreate(self, (NotifySpawnCreate *)notify, ident);
      break;
    }
    case MESSAGE_NOTIFY_SPAWN_DELETE:
    {
      okay = ControllerHandleNotifySpawnDelete(self, (NotifySpawnDelete *)notify, ident);
      break;
    }
    case MESSAGE_NOTIFY_AGENT_START:
    {
      okay = ControllerHandleNotifyAgentStart(self, ( NotifyAgentStart *)notify, ident);
      break;
    }
    case MESSAGE_NOTIFY_AGENT_EXITS:
    {
      okay = ControllerHandleNotifyAgentExits(self, ( NotifyAgentExits *)notify, ident);
      break;
    }
    case MESSAGE_NOTIFY_VARIABLE_CREATE:
    {
      okay = ControllerHandleNotifyVariableCreate(self, (NotifyVariableCreate *)notify, ident);
      break;
    }
   case MESSAGE_NOTIFY_VARIABLE_DELETE:
   {
     okay = ControllerHandleNotifyVariableDelete(self, (NotifyVariableDelete *)notify, ident);
     break;
   }
   case MESSAGE_NOTIFY_VARIABLE_UPDATE:
   {
     okay = ControllerHandleNotifyVariableUpdate(self, (NotifyVariableUpdate *)notify, ident);
     break;
   }
   case MESSAGE_NOTIFY_SEMAPHORE_CREATE:
   {
     okay = ControllerHandleNotifySemaphoreCreate(self, (NotifySemaphoreCreate *)notify, ident);
     break;
   }
   case MESSAGE_NOTIFY_SEMAPHORE_UPDATE:
   {
     okay = ControllerHandleNotifySemaphoreUpdate(self, (NotifySemaphoreUpdate *)notify, ident);
     break;
   }
   case MESSAGE_NOTIFY_SEMAPHORE_DELETE:
   {
     okay = ControllerHandleNotifySemaphoreDelete(self, (NotifySemaphoreDelete *)notify, ident);
     break;
   }
   case MESSAGE_NOTIFY_USERDEFINED:
   {
     okay = ControllerHandleNotifyUserdefined(self, (NotifyUserdefined *)notify, ident);
     break;
   }
   case MESSAGE_NOTIFY_TRACEH:
   {
     okay = ControllerHandleNotifyTraceh(self, (NotifyTraceh *)notify, ident);
     break;
   }
   case MESSAGE_NOTIFY_USERMESSAGE:
   {
     okay = ControllerHandleNotifyUsermessage(self, (NotifyUsermessage *)notify, ident);
     break;
   }
    default:
    {
      DEBUGF(("ControllerHandleNotify: Unhandled notify in controller [0X%08X]\n", notify->head.type));
      okay = SE_ERROR_CONTROLLER_UNHANDLED_MESSAGE;
    }
  }

  return okay;
}

/***********************************************************************
 * Function: ControllerIssueMessage
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueMessage(Controller *self, Message *message, unsigned index)
{
  int okay;

  if (index != INDEX_NULL)
  {
    
    if ((okay = MessageSend(&self->controllees[index].channel, message)) != SUCCESS)
    {
      DEBUGF(("MessageSend failed [0X%08X]\n", okay));
      return okay;
    }
  }
  else
  {

    if ((okay = MessageSend(&self->channel, message)) != SUCCESS)
    {
      DEBUGF(("MessageSend failed [0X%08X]\n", okay));
      return okay;
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerIssueControl
 * Purpose: issues a control message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueControl(Controller *self, Control *control, unsigned ident)
{
  unsigned index;

  if (self->rank == RANK_MAJOR)
  {
    if (ident == INDEX_NULL)
    {
      return SE_ERROR_CONTROLLER_CONTROL_IDENT_SNAFU;
    }
    else
    {
      index = IDENT_GET_CONTROLLER(ident);
    }
  }
  else
  {
    if (ident == INDEX_NULL)
    {
      index = INDEX_NULL;
    }
    else
    {
      index = IDENT_GET_CONTAINER(ident);
    }
  }

  control->head.ident = ident;

  return ControllerIssueMessage(self, (Message *)control, index);
}

/***********************************************************************
 * Function: ControllerIssueRequest
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRequest(Controller *self, Request *request, unsigned ident)
{
  unsigned index;

  if (self->rank == RANK_MAJOR)
  {
    if (ident == IDENT_NULL)
    {
DEBUGF(("ControllerIssueRequest (Major) failed, ident=0X%08X\n",ident));
      return SE_ERROR_CONTROLLER_REQUEST_IDENT_SNAFU;
    }
    else
    {
      index = IDENT_GET_CONTROLLER(ident);
      ident = IDENT_NULL;
    }
  }
  else
  {
    if (ident == IDENT_NULL)
    {
DEBUGF(("ControllerIssueRequest (Minor) failed, ident=0X%08X\n",ident));
      return SE_ERROR_CONTROLLER_REQUEST_IDENT_SNAFU;
    }
    else
    {
      index = INDEX_NULL;
      IDENT_SET_CONTROLLER(ident, self->ident);
    }
  }

  request->head.ident = ident;

  return ControllerIssueMessage(self, (Message *)request, index);
}

/***********************************************************************
 * Function: ControllerIssueRespond
 * Purpose: <blah blah>
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueRespond(Controller *self, Respond *respond, unsigned ident)
{
  unsigned index;
  int okay;

  if (self->rank == RANK_MAJOR)
  {
    if (ident == IDENT_NULL)
    {
      index = INDEX_NULL;
    }
    else
    {
      index = IDENT_GET_CONTROLLER(ident);
    }
  }
  else
  {
    if (ident == IDENT_NULL)
    {
      index = INDEX_NULL;
    }
    else
    {
      index = IDENT_GET_CONTAINER(ident);
      IDENT_CLR_CONTROLLER(ident);
    }
  }

  respond->head.ident = ident;

  if ((okay = ControllerIssueMessage(self, (Message *)respond, index)) != SUCCESS)
  {
     DEBUGF(("ControllerIssueMessage failed [0X%08X]\n", okay));
     return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerIssueNotify
 * Purpose: issues a notify message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerIssueNotify(Controller *self, Notify *notify, unsigned ident)
{
  unsigned index;

  if (self->rank == RANK_MAJOR)
  {
    if (ident == INDEX_NULL)
    {
      index = INDEX_NULL;
    }
    else
    {
      return SE_ERROR_CONTROLLER_NOTIFY_IDENT_SNAFU;
    }
  }
  else
  {
    if (ident == INDEX_NULL)
    {
      index = INDEX_NULL;
    }
    else
    {
      return SE_ERROR_CONTROLLER_NOTIFY_IDENT_SNAFU;
    }
  }

  notify->head.ident = ident;

  if (! (self->aggr.pos < 0))
  {
#ifdef AGGREGATE_RESTRICTED_USERDEFINED
      if (notify->head.type == MESSAGE_NOTIFY_USERDEFINED)
      {
#endif
        return ControllerAggregateMessage(self, (Message *)notify);
#ifdef AGGREGATE_RESTRICTED_USERDEFINED
      }
      else
      {
        return ControllerIssueMessage(self, (Message *)notify, index);
      }
#endif
  }
  else
  {
    return ControllerIssueMessage(self, (Message *)notify, index);
  }
}

/***********************************************************************
 * Function: ControllerAcceptMessage
 * Purpose: accept one message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerAcceptMessage(Controller *self, Message *message /*, unsigned *index */)
{
  int okay;

  if ((okay = MessageRecv(&self->channel, message)) != SUCCESS)
  {
    DEBUGF(("ControllerAcceptMessage: MessageRecv failed [0X%08X]\n", okay));
    return okay;
  }
    
  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerBufferCreate
 * Purpose:  Creates an instance of a controller message buffer
 * Parameters: 
 *          Controller *self     - buffer object pointer
 *          unsigned   n_message - number of messages to buffer
 * Returns: int
 *          SUCCESS - on success
 *          FAILURE - on failure
 *          -ve     - on failure
 ***********************************************************************/

int ControllerBufferCreate(Controller *self, unsigned n_message)
{
  /* non re-entrant */
  Buffer *buff = &self->buffer;
  int i, okay;

  /*----------------------------------------
   * allocate messages
   *----------------------------------------*/

  buff->n_message = n_message;

  if ((okay = SE_XMemoryAlloc(buff->n_message * sizeof(Message), (void*)(&buff->messages))) != SUCCESS)
  {
    DEBUGF(("Out of memory\n"));
    return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
  }

  /*----------------------------------------
   * allocate, initialise stack
   *----------------------------------------*/
  
  if ((okay = SE_XMemoryAlloc(buff->n_message * sizeof(int), (void*)(&buff->next))) != SUCCESS)
  {
    DEBUGF(("Out of memory\n"));
    return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
  }

  buff->next[0] = INDEX_NULL;
  for (i = 1; i < (int) buff->n_message; i++)
  {
    buff->next[i] = i - 1;
  }

  buff->free = buff->n_message - 1;

  /*----------------------------------------
   * initialise queue
   *----------------------------------------*/
  
  buff->frnt = INDEX_NULL;
  buff->back = INDEX_NULL;

  /*----------------------------------------
   * initialise lock, kick, busy
   *----------------------------------------*/

  if ((okay = SE_XMutexCreate(&buff->lock)) != SUCCESS)
  {
    DEBUGF(("MutexCreate failed [0X%08X]\n", okay));
    return okay;
  }

  if ((okay = SE_XEventCreate(&buff->kick)) != SUCCESS)
  {
    DEBUGF(("EventCreate failed [0X%08X]\n", okay));
    return okay;
  }

  buff->busy = TRUE;

  /*----------------------------------------
   * instantiate buffer thread
   *----------------------------------------*/

  if ((okay = SE_XThreadCreate((SE_XThreadFunction *)ControllerBufferThread, (void *)self, &buff->thrd)) != SUCCESS)
  {
    DEBUGF(("ThreadStart failed [0X%08X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * buffer created
   *----------------------------------------*/
  
  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerGrowableBufferCreate
 * Purpose:  Creates an instance of a growable controller message buffer
 * Parameters: 
 *          Controller *self     - buffer object pointer
 *          unsigned   n_message - number of messages to buffer
 * Returns: int
 *          SUCCESS - on success
 *          FAILURE - on failure
 *          -ve     - on failure
 ***********************************************************************/

int ControllerGrowableBufferCreate(Controller *self, unsigned n_message)
{
  /* non re-entrant */
  GrowableBuffer *buff = &self->gbuffer;
  int i, okay;

  /*----------------------------------------
   * allocate messages
   *----------------------------------------*/

  buff->n_message = n_message;

  if ((okay = SE_XMemoryAlloc(buff->n_message * sizeof(Message), (void*)(&buff->messages))) != SUCCESS)
  {
    DEBUGF(("Out of memory\n"));
    return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
  }

  /*----------------------------------------
   * allocate, initialise stack
   *----------------------------------------*/
  
  if ((okay = SE_XMemoryAlloc(buff->n_message * sizeof(int), (void*)(&buff->next))) != SUCCESS)
  {
    DEBUGF(("Out of memory\n"));
    return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
  }

  buff->next[0] = INDEX_NULL;
  for (i = 1; i < (int) buff->n_message; i++)
  {
    buff->next[i] = i - 1;
  }

  buff->free = buff->n_message - 1;

  /*----------------------------------------
   * initialise queue
   *----------------------------------------*/
  
  buff->frnt = INDEX_NULL;
  buff->back = INDEX_NULL;

  /*----------------------------------------
   * initialise lock, kick, busy
   *----------------------------------------*/

  if ((okay = SE_XMutexCreate(&buff->lock)) != SUCCESS)
  {
    DEBUGF(("MutexCreate failed [0X%08X]\n", okay));
    return okay;
  }

  if ((okay = SE_XEventCreate(&buff->kick)) != SUCCESS)
  {
    DEBUGF(("EventCreate failed [0X%08X]\n", okay));
    return okay;
  }

  buff->busy = TRUE;

  /*----------------------------------------
   * instantiate buffer thread
   *----------------------------------------*/

  if ((okay = SE_XThreadCreate((SE_XThreadFunction *)ControllerGrowableBufferThread, (void *)self, &buff->thrd)) != SUCCESS)
  {
    DEBUGF(("ThreadStart failed [0X%08X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * buffer created
   *----------------------------------------*/
  
  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerBufferMessage
 * Purpose:  Copies message into buffer and enqueues handler
 * Parameters:
 *          Controller *self     - buffer object pointer
 *          Message    *message  - message to send
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ControllerBufferMessage(Controller *self, Message *message)
{
  /* re-entrant */
  Buffer *buff = &self->buffer;
  Message *p;
  int i, okay, dokay;

  /*----------------------------------------
   * allocate message buffer
   *----------------------------------------*/

  if ((okay = SE_XMutexClaim(&buff->lock)) != SUCCESS)
  {
    DEBUGF(("MutexClaim failed [0X%08X]\n", okay));
    return okay;
  }

  if (buff->free == INDEX_NULL)
  {
	DEBUGF(("Out of buffers\n"));

	if ((okay = SE_XMutexRelease(&buff->lock)) != SUCCESS)
	{
	  DEBUGF(("MutexRelease failed [0X%08X]\n", okay));
	  return okay;
	}

	return SE_ERROR_CONTROLLER_EXHAUSTED_BUFFERS;

  }

  i          = buff->free;
  buff->free = buff->next[i];

  if ((okay = SE_XMutexRelease(&buff->lock)) != SUCCESS)
  {
    DEBUGF(("MutexRelease failed [0X%08X]\n", okay));
    return okay;
  }

  p = buff->messages + i;

  /*----------------------------------------
   * copy message into buffer
   *----------------------------------------*/

  if ((okay = MessageCopy(p, message)) != SUCCESS)
  {
    DEBUGF(("MessageCopy failed [0X%08X]\n", okay));
    return okay;
  }
  
  /*----------------------------------------
   * enqueue buffer
   *----------------------------------------*/

  if ((okay = SE_XMutexClaim(&buff->lock)) != SUCCESS)
  {
    DEBUGF(("MutexClaim failed [0X%08X]\n", okay));
    return okay;
  }

  buff->next[i] = INDEX_NULL;

  if (buff->back != INDEX_NULL)
  {
    buff->next[buff->back] = i;
  }

  buff->back = i;

  if (buff->frnt == INDEX_NULL)
  {
    buff->frnt = buff->back;

        if (buff->busy == FALSE)
        {
                buff->busy = TRUE;
    
                if ((okay = SE_XEventSignal(&buff->kick)) != SUCCESS)
                {
                        DEBUGF(("EventSignal failed [0X%08X]\n", okay));
                }
        }
  }

  if ((dokay = SE_XMutexRelease(&buff->lock)) != SUCCESS)
  {
    DEBUGF(("MutexRelease failed [0X%08X]\n", dokay));
    return dokay;
  }

  /*----------------------------------------
   * completed
   *----------------------------------------*/

  return okay;
}

/***********************************************************************
 * Function: ControllerGrowableBufferMessage
 * Purpose:  Copies message into buffer and enqueues handler
 * Parameters:
 *          Controller *self     - buffer object pointer
 *          Message    *message  - message to send
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ControllerGrowableBufferMessage(Controller *self, Message *message)
{
  /* re-entrant */
  GrowableBuffer *buff = &self->gbuffer;
  Message *p;
  int i, okay, dokay, bfree;

  /*----------------------------------------
   * allocate message buffer
   *----------------------------------------*/

  bfree = 0;
  while (bfree == 0) {

	  if ((okay = SE_XMutexClaim(&buff->lock)) != SUCCESS)
	  {
		DEBUGF(("MutexClaim failed [0X%08X]\n", okay));
		return okay;
	  }

	  if (buff->free == INDEX_NULL)
	  {
/*
		Message* old_messages;
		unsigned* old_next;
		unsigned old_n_message;
		unsigned x;

		old_n_message = buff->n_message;
		old_messages = buff->messages;
		old_next = buff->next;

		//
		// double buffer size
		//

		for (x = 0; x < old_n_message; x++) {
			printf("[%d]",buff->next[x]);
		}
printf("\n");

		buff->n_message = buff->n_message * 2;

		printf("Growing size of buffer to %d (%dk)\n",buff->n_message,buff->n_message * sizeof(Message));

        if ((okay = SE_XMemoryAlloc(buff->n_message * sizeof(Message), (void*)(&buff->messages))) != SUCCESS)
		{
          DEBUGF(("Out of memory\n"));
          return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
		} 

        if ((okay = SE_XMemoryAlloc(buff->n_message * sizeof(int), (void*)(&buff->next))) != SUCCESS)
		{
          DEBUGF(("Out of memory\n"));
          return SE_ERROR_CONTROLLER_EXHAUSTED_MEMORY;
		}

		buff->next[0] = INDEX_NULL;
		for (i = 1; i < (int) buff->n_message; i++)
		{
	      buff->next[i] = i - 1;
		}

		memcpy(buff->messages,old_messages,old_n_message * sizeof(Message));
		memcpy(buff->next,old_next,old_n_message * sizeof(int));
//		memcpy(&buff->messages[old_n_message],old_messages,old_n_message * sizeof(Message));
//		memcpy(&buff->next[old_n_message],old_next,old_n_message * sizeof(int));

//        buff->free = buff->free + old_n_message;
		buff->free = old_n_message;

  
//		buff->frnt = buff->frnt + old_n_message;
//		buff->back = buff->back + old_n_message;
printf("front %d, back %d, free %d -> front %d, back %d, free %d\n",buff->frnt-=old_n_message,buff->back-=old_n_message,buff->free-=old_n_message,buff->frnt,buff->back,buff->free);

		if ((okay = SE_XMemoryFree(&old_messages)) != SUCCESS)
		{
		  DEBUGF(("Failed to free buffer messages memory\n"));
		  return okay;
		}

		if ((okay = SE_XMemoryFree(&old_next)) != SUCCESS)
		{
		  DEBUGF(("Failed to free buffer next memory\n"));
		  return okay;
		}
*/
		if ((okay = SE_XMutexRelease(&buff->lock)) != SUCCESS)
		{
		  DEBUGF(("MutexRelease failed [0X%08X]\n", okay));
		  return okay;
		}

	  }
	  else 
	  {
		  bfree = 1;
	  }
  }

  i          = buff->free;
  buff->free = buff->next[i];

  if ((okay = SE_XMutexRelease(&buff->lock)) != SUCCESS)
  {
    DEBUGF(("MutexRelease failed [0X%08X]\n", okay));
    return okay;
  }

  p = buff->messages + i;

  /*----------------------------------------
   * copy message into buffer
   *----------------------------------------*/

  if ((okay = MessageCopy(p, message)) != SUCCESS)
  {
    DEBUGF(("MessageCopy failed [0X%08X]\n", okay));
    return okay;
  }
  
  /*----------------------------------------
   * enqueue buffer
   *----------------------------------------*/

  if ((okay = SE_XMutexClaim(&buff->lock)) != SUCCESS)
  {
    DEBUGF(("MutexClaim failed [0X%08X]\n", okay));
    return okay;
  }

  buff->next[i] = INDEX_NULL;

  if (buff->back != INDEX_NULL)
  {
    buff->next[buff->back] = i;
  }

  buff->back = i;

  if (buff->frnt == INDEX_NULL)
  {
    buff->frnt = buff->back;

        if (buff->busy == FALSE)
        {
                buff->busy = TRUE;
    
                if ((okay = SE_XEventSignal(&buff->kick)) != SUCCESS)
                {
                        DEBUGF(("EventSignal failed [0X%08X]\n", okay));
                }
        }
  }

  if ((dokay = SE_XMutexRelease(&buff->lock)) != SUCCESS)
  {
    DEBUGF(("MutexRelease failed [0X%08X]\n", dokay));
    return dokay;
  }

  /*----------------------------------------
   * completed
   *----------------------------------------*/

  return okay;
}

/***********************************************************************
 * Function: ControllerBufferDelete
 * Purpose:  Deletes an instance of a controller message buffer
 * Parameters: 
 *          Controller *self - buffer object pointer
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ControllerBufferDelete(Controller *self)
{
  /* non re-entrant */
  Message message;
  Buffer *buff = &self->buffer;
  unsigned code;
  int okay;

  /*----------------------------------------
   * issue finish message to buffer
   *----------------------------------------*/
    
  IDENT_CLR(message.head.ident);
  IDENT_SET_SIMULATER(message.head.ident, IDENT_NULL);
  IDENT_SET_CONTAINER(message.head.ident, IDENT_NULL);
  IDENT_SET_CONTROLLER(message.head.ident, IDENT_NULL);
      
  message.head.len  = MESSAGE_HEAD_LIMIT + MESSAGE_BODY_LIMIT;
  message.head.type = MESSAGE_CONTROL_FINISH;

  if ((okay = ControllerBufferMessage(self, &message)) != SUCCESS)
  {
    DEBUGF(("ControllerBufferMessage failed [0X%08X]\n", okay));
    return okay;
  }
    
  /*----------------------------------------
   * await buffer thread
   *----------------------------------------*/

  if ((okay = SE_XThreadWait(&buff->thrd, &code)) != SUCCESS)
  {
    DEBUGF(("ThreadAwait failed [0X%08X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * finalise lock, kick, busy
   *----------------------------------------*/

  buff->busy = FALSE;

  if ((okay = SE_XEventDelete(&buff->kick)) != SUCCESS)
  {
    DEBUGF(("EventDelete failed [0X%08X]\n", okay));
    return okay;
  }

  if ((okay = SE_XMutexDelete(&buff->lock)) != SUCCESS)
  {
    DEBUGF(("MutexDelete failed [0X%08X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * free messages
   *----------------------------------------*/
  
  SE_XMemoryFree((void*)(&buff->messages));

  /*----------------------------------------
   * delete completed
   *----------------------------------------*/
  
  return SUCCESS;

}

/***********************************************************************
 * Function: ControllerGrowableBufferDelete
 * Purpose:  Deletes an instance of a controller message buffer
 * Parameters: 
 *          Controller *self - buffer object pointer
 * Returns: int
 *          SUCCESS on success
 *          FAILURE on failure
 *          -ve     on failure
 ***********************************************************************/

int ControllerGrowableBufferDelete(Controller *self)
{
  /* non re-entrant */
  Message message;
  GrowableBuffer *buff = &self->gbuffer;
  unsigned code;
  int okay;

  /*----------------------------------------
   * issue finish message to buffer
   *----------------------------------------*/
    
  IDENT_CLR(message.head.ident);
  IDENT_SET_SIMULATER(message.head.ident, IDENT_NULL);
  IDENT_SET_CONTAINER(message.head.ident, IDENT_NULL);
  IDENT_SET_CONTROLLER(message.head.ident, IDENT_NULL);
      
  message.head.len  = MESSAGE_HEAD_LIMIT + MESSAGE_BODY_LIMIT;
  message.head.type = MESSAGE_CONTROL_FINISH;

  if ((okay = ControllerGrowableBufferMessage(self, &message)) != SUCCESS)
  {
    DEBUGF(("ControllerGrowableBufferMessage failed [0X%08X]\n", okay));
    return okay;
  }
    
  /*----------------------------------------
   * await buffer thread
   *----------------------------------------*/

  if ((okay = SE_XThreadWait(&buff->thrd, &code)) != SUCCESS)
  {
    DEBUGF(("ThreadAwait failed [0X%08X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * finalise lock, kick, busy
   *----------------------------------------*/

  buff->busy = FALSE;

  if ((okay = SE_XEventDelete(&buff->kick)) != SUCCESS)
  {
    DEBUGF(("EventDelete failed [0X%08X]\n", okay));
    return okay;
  }

  if ((okay = SE_XMutexDelete(&buff->lock)) != SUCCESS)
  {
    DEBUGF(("MutexDelete failed [0X%08X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * free messages
   *----------------------------------------*/
  
  SE_XMemoryFree((void*)(&buff->messages));

  /*----------------------------------------
   * delete completed
   *----------------------------------------*/
  
  return SUCCESS;

}

/***********************************************************************
 * Function: ControllerBufferThread
 * Purpose:  handles buffered messages
 * Parameters: 
 *           Controller *self - buffer object pointer
 * Returns: void
 ***********************************************************************/

void ControllerGrowableBufferThread(Controller *self)
{
  GrowableBuffer *buff = &self->gbuffer;
  Message *p;
  int      i, okay;

  for (;;)
  {
    if ((okay = SE_XMutexClaim(&buff->lock)) != SUCCESS)
    {
      DEBUGF(("ControllerBufferThread: MutexClaim failed [0X%08X]\n", okay));
      break;
    }

    if (buff->frnt == INDEX_NULL)
    {
      buff->busy = FALSE;

      if ((okay = SE_XMutexRelease(&buff->lock)) != SUCCESS)
      {
        DEBUGF(("ControllerBufferThread: MutexRelease failed [0X%08X]\n", okay));
        break;
      }

      if ((okay = SE_XEventWait(&buff->kick)) != SUCCESS)
      {
        DEBUGF(("ControllerBufferThread: EventWait failed [0X%08X]\n", okay));
        break;
      }

      if ((okay = SE_XMutexClaim(&buff->lock)) != SUCCESS)
      {
        DEBUGF(("ControllerBufferThread: MutexClaim failed [0X%08X]\n", okay));
        break;
      }
    }

    i          = buff->frnt;
    buff->frnt = buff->next[i];

    if (buff->frnt == INDEX_NULL)
    {
      buff->back = INDEX_NULL;
    }

    if ((okay = SE_XMutexRelease(&buff->lock)) != SUCCESS)
    {
      DEBUGF(("ControllerBufferThread: MutexRelease failed [0X%08X]\n", okay));
      break;
    }

    p = buff->messages + i;

    if ((okay = ControllerHandleMessage(self, p)) != SUCCESS)
    {
      DEBUGF(("ControllerBufferThread: ControllerHandleMessage failed [0X%08X]\n", okay));
      break;
    }

    if (p->head.type == MESSAGE_CONTROL_FINISH)
    {
      self->state |= PROGRAM_FINISH;
      break;
    }

    if ((okay = SE_XMutexClaim(&buff->lock)) != SUCCESS)
    {
      DEBUGF(("ControllerBufferThread: MutexClaim failed [0X%08X]\n", okay));
      break;
    }

    buff->next[i] = buff->free;
    buff->free    = i;
    
    if ((okay = SE_XMutexRelease(&buff->lock)) != SUCCESS)
    {
      DEBUGF(("ControllerBufferThread: MutexRelease failed [0X%08X]\n", okay));
      break;
    }
  }

  if (okay != SUCCESS)
  {
    self->state |= PROGRAM_FAILED;
    self->error = okay;
  }

  return;
}

/***********************************************************************
 * Function: ControllerBufferThread
 * Purpose:  handles buffered messages
 * Parameters: 
 *           Controller *self - buffer object pointer
 * Returns: void
 ***********************************************************************/

void ControllerBufferThread(Controller *self)
{
  Buffer *buff = &self->buffer;
  Message *p;
  int      i, okay;

  for (;;)
  {
    if ((okay = SE_XMutexClaim(&buff->lock)) != SUCCESS)
    {
      DEBUGF(("ControllerBufferThread: MutexClaim failed [0X%08X]\n", okay));
      break;
    }

    if (buff->frnt == INDEX_NULL)
    {
      buff->busy = FALSE;

      if ((okay = SE_XMutexRelease(&buff->lock)) != SUCCESS)
      {
        DEBUGF(("ControllerBufferThread: MutexRelease failed [0X%08X]\n", okay));
        break;
      }

      if ((okay = SE_XEventWait(&buff->kick)) != SUCCESS)
      {
        DEBUGF(("ControllerBufferThread: EventWait failed [0X%08X]\n", okay));
        break;
      }

      if ((okay = SE_XMutexClaim(&buff->lock)) != SUCCESS)
      {
        DEBUGF(("ControllerBufferThread: MutexClaim failed [0X%08X]\n", okay));
        break;
      }
    }

    i          = buff->frnt;
    buff->frnt = buff->next[i];

    if (buff->frnt == INDEX_NULL)
    {
      buff->back = INDEX_NULL;
    }

    if ((okay = SE_XMutexRelease(&buff->lock)) != SUCCESS)
    {
      DEBUGF(("ControllerBufferThread: MutexRelease failed [0X%08X]\n", okay));
      break;
    }

    p = buff->messages + i;

    if ((okay = ControllerHandleMessage(self, p)) != SUCCESS)
    {
      DEBUGF(("ControllerBufferThread: ControllerHandleMessage failed [0X%08X]\n", okay));
      break;
    }

    if (p->head.type == MESSAGE_CONTROL_FINISH)
    {
      self->state |= PROGRAM_FINISH;
      break;
    }

    if ((okay = SE_XMutexClaim(&buff->lock)) != SUCCESS)
    {
      DEBUGF(("ControllerBufferThread: MutexClaim failed [0X%08X]\n", okay));
      break;
    }

    buff->next[i] = buff->free;
    buff->free    = i;
    
    if ((okay = SE_XMutexRelease(&buff->lock)) != SUCCESS)
    {
      DEBUGF(("ControllerBufferThread: MutexRelease failed [0X%08X]\n", okay));
      break;
    }
  }

  if (okay != SUCCESS)
  {
    self->state |= PROGRAM_FAILED;
    self->error = okay;
  }

  return;
}

/***********************************************************************
 * Function: ControllerProfileInitialise
 * Purpose: initialise the profile at the controller
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerProfileInitialise(Controller *self)
{
  int okay;
  SE_LONG tik;

  if ((okay = ProfileStartup(&self->profile)) != SUCCESS)
  {
    DEBUGF(("ProfileStartup failed [0X%08X]\n", okay));
    return okay;
  }

  (void) SE_XClockRead(&self->timer, &tik);

  if ((okay = ProfileInitialise(&self->profile, tik, self->ident)) != SUCCESS)
  {
    DEBUGF(("ProfileFinalise failed [0X%08X]\n", okay));
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerProfileFinalise
 * Purpose: finalise the profile at the controller
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerProfileFinalise(Controller *self)
{
  int okay;
  SE_XINT64 tik;

  /*------------------------------
   * write finalise record
   *------------------------------*/

  (void) SE_XClockRead(&self->timer, &tik);

  if ((okay = ProfileFinalise(&self->profile, tik)) != SUCCESS)
  {
    DEBUGF(("ProfileFinalise failed [0X%08X]\n", okay));
    return okay;
  }

  /*------------------------------
   * merge distributed profile
   *------------------------------*/

  if (self->rank == RANK_MAJOR)
  {
    int i;
    int n_children = 0;
    SE_XChannel **children = (SE_XChannel **)NULL;

    n_children = self->n_controllee;

    if ((okay = SE_XMemoryAlloc(sizeof(SE_XChannel *) * n_children, (void **)&children)) != SUCCESS)
    {
        return okay;
    }

    for (i = 0; i < n_children; i++)
    {
      children[i] = (SE_XChannel *)NULL;

      if (self->controllees[i].controller)
      {
          children[i] = &self->controllees[i].channel;
      }
    }

    if ((okay = ProfileMerge(&self->profile, &self->channel, n_children, children)) != SUCCESS)
    {
        return okay;
    }

    if ((okay = SE_XMemoryFree((void **)&children)) != SUCCESS)
    {
        return okay;
    }

  }
  else
  {
      if ((okay = ProfileMerge(&self->profile, &self->channel, 0, NULL)) != SUCCESS)
      {
        return okay;
      }
  }

  /*------------------------------
   * cleanup profile storage
   *------------------------------*/

  if ((okay = ProfileCleanup(&self->profile)) != SUCCESS)
  {
    DEBUGF(("ProfileCleanup failed [0X%08X]\n", okay));
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerProfileSpawn
 * Purpose: conveniene function for controller to profile spawn
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerProfileSpawn(Controller *self, unsigned spawn)
{
  int okay;
  unsigned agent;
  SE_XINT64 tik;

  (void) SE_XClockRead(&self->timer, &tik);

  if ((agent = self->spawns.spawn[spawn].agent) != INDEX_NULL)
  {
    agent = self->agents.agent[agent].object;
  }

  if ((okay = ProfileSpawn(&self->profile, tik, self->spawns.spawn[spawn].object, agent, self->spawns.spawn[spawn].symbol)) != SUCCESS)
  {
    DEBUGF(("ProfileSpawn failed [0X%08X]\n", okay));
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerProfileAwait
 * Purpose: conveniene function for controller to profile await
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerProfileAwait(Controller *self, unsigned spawn)
{
  int okay;
  SE_XINT64 tik;

  (void) SE_XClockRead(&self->timer, &tik);

  if ((okay = ProfileAwait(&self->profile, tik, self->spawns.spawn[spawn].object)) != SUCCESS)
  {
    DEBUGF(("ProfileAwait failed [0X%08X]\n", okay));
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerProfileStart
 * Purpose: conveniene function for controller to profile start
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerProfileStart(Controller *self, unsigned agent)
{
  int okay;
  unsigned spawn;
  SE_XINT64 tik;

  (void) SE_XClockRead(&self->timer, &tik);

  if ((spawn = self->agents.agent[agent].spawn) != INDEX_NULL)
  {
    spawn = self->spawns.spawn[spawn].object;
  }

  if ((okay = ProfileStart(&self->profile, tik, self->agents.agent[agent].object, spawn, self->agents.agent[agent].symbol)) != SUCCESS)
  {
    DEBUGF(("ProfileStart failed [0X%08X]\n", okay));
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerProfileExits
 * Purpose: conveniene function for controller to profile exits
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerProfileExits(Controller *self, unsigned agent)
{
  int okay;
  SE_XINT64 tik;

  (void) SE_XClockRead(&self->timer, &tik);

  if ((okay = ProfileExits(&self->profile, tik, self->agents.agent[agent].object)) != SUCCESS)
  {
    DEBUGF(("ProfileExits failed [0X%08X]\n", okay));
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerProfileCreateVariable
 * Purpose: conveniene function for controller to profile variable create
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerProfileCreateVariable(Controller *self, unsigned variable)
{
  int okay;
  unsigned agent;
  SE_XINT64 tik;

  (void) SE_XClockRead(&self->timer, &tik);

  if ((agent = self->variables.variable[variable].agent) != INDEX_NULL)
  {
    agent = self->agents.agent[agent].object;
  }

  if ((okay = ProfileCreateVariable(&self->profile, tik, self->variables.variable[variable].object, agent, self->variables.variable[variable].symbol)) != SUCCESS)
  {
    DEBUGF(("ProfileCreateVariable failed [0X%08X]\n", okay));
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerProfileDeleteVariable
 * Purpose: conveniene function for controller to profile variable delete
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerProfileDeleteVariable(Controller *self, unsigned variable)
{
  int okay;
  SE_XINT64 tik;

  (void) SE_XClockRead(&self->timer, &tik);

  if ((okay = ProfileDeleteVariable(&self->profile, tik, self->variables.variable[variable].object)) != SUCCESS)
  {
    DEBUGF(("ProfileDeleteVariable failed [0X%08X]\n", okay));
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerProfileCreateSemaphore
 * Purpose: conveniene function for controller to profile semaphore create
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerProfileCreateSemaphore(Controller *self, unsigned semaphore)
{
  int okay;
  unsigned agent;
  SE_XINT64 tik;

  (void) SE_XClockRead(&self->timer, &tik);

  if ((agent = self->semaphores.semaphore[semaphore].agent) != INDEX_NULL)
  {
    agent = self->agents.agent[agent].object;
  }

  if ((okay = ProfileCreateSemaphore(&self->profile, tik, self->semaphores.semaphore[semaphore].object, agent, self->semaphores.semaphore[semaphore].symbol)) != SUCCESS)
  {
    DEBUGF(("ProfileCreateSemaphore failed [0X%08X]\n", okay));
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerProfileDeleteSemaphore
 * Purpose: conveniene function for controller to profile semaphore delete
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerProfileDeleteSemaphore(Controller *self, unsigned semaphore)
{
  int okay;
  SE_XINT64 tik;

  (void) SE_XClockRead(&self->timer, &tik);

  if ((okay = ProfileDeleteSemaphore(&self->profile, tik, self->semaphores.semaphore[semaphore].object)) != SUCCESS)
  {
    DEBUGF(("ProfileDeleteSemaphore failed [0X%08X]\n", okay));
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerProfileUserdefined
 * Purpose: conveniene function for controller to profile user defined
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerProfileUserdefined(Controller *self, SE_XUINT32 agent, SE_XINT64 stamp, SE_XUINT32 size, SE_XBYTE *data)
{
  if ((self->cntrl & PROGRAM_TRACE_PROFILE) == PROGRAM_TRACE_PROFILE)
  {
      int okay;

      if ((okay = ProfileUserdefined(&self->profile, stamp, agent, size, data)) != SUCCESS)
      {
        DEBUGF(("ProfileUserdefined failed [0X%08X]\n", okay));
        return okay;
      }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerProfileUsermessage
 * Purpose: conveniene function for controller to profile user message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerProfileUsermessage(Controller *self, SE_XUINT32 agent, SE_XINT64 stamp, SE_XUINT32 size, SE_XBYTE *data)
{
  if ((self->cntrl & PROGRAM_TRACE_PROFILE) == PROGRAM_TRACE_PROFILE)
  {
      int okay;

      if ((okay = ProfileUsermessage(&self->profile, stamp, agent, size, data)) != SUCCESS)
      {
        DEBUGF(("ProfileUsermessage failed [0X%08X]\n", okay));
        return okay;
      }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ControllerAggregateMessage
 * Purpose: aggregate a message into the message aggregate store
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerAggregateMessage(Controller *self, Message *message)
{
    int okay;

    if (((AGGREGATE_LIMIT) - self->aggr.hdr.len) < message->head.len)
    {
        if ((okay = ControllerAggregateFlush(self)) != SUCCESS)
        {
            DEBUGF(("ControllerAggregateFlush failed [%d]\n", okay));
            return okay;
        }
    }

    memcpy(&self->aggr.buf[self->aggr.hdr.len], (void *)message, message->head.len);

    if (self->aggr.hdr.len == 0)
    {
        if ((okay = SE_XClockRead(&self->timer, &self->aggr.tik)) != SUCCESS)
        {
            DEBUGF(("ClockRead failed [%d]\n", okay));
            return okay;
        }
    }
    
    self->aggr.hdr.len = self->aggr.hdr.len + message->head.len;

    return SUCCESS;
}

/***********************************************************************
 * Function: ControllerAggregateFlush
 * Purpose: flush upwards the message aggregate store
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ControllerAggregateFlush(Controller *self)
{
    int okay;

    if (self->aggr.hdr.len != 0)
    {
        /*
         * SE_XLoggerPrintf("Controller %d flushing agg buf len %d\n", self->ident, self->aggr.hdr.len);
         */

        self->aggr.hdr.type = 0XFFFF;
        self->aggr.hdr.ident = self->ident;

        if ((okay = SE_XChannelSend(&self->channel, &self->aggr, MESSAGE_BYTE_MINIM)) != SUCCESS)
        {
            DEBUGF(("ChannelSend failed [%d]\n", okay));
            return okay;
        }

        if (self->aggr.hdr.len > MESSAGE_BODY_LIMIT)
        {
            if ((okay = SE_XChannelSend(&self->channel, &self->aggr.buf[MESSAGE_BODY_LIMIT], (self->aggr.hdr.len - MESSAGE_BODY_LIMIT))) != SUCCESS)
            {
                DEBUGF(("ChannelSend failed [%d]\n", okay));
                return okay;
            }
        }

        self->aggr.hdr.len = 0;

    }

    return SUCCESS;
}

/***********************************************************************
 * EOF
 ***********************************************************************/


