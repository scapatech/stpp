/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of simulater entity
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1998/08/04 LJC Outline Implementation
 *
 ***********************************************************************/

#include "engine.h"

/***********************************************************************
 * Function: SimulaterFunction
 * Purpose:  Function entry of simulater process
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterFunction(XContainee *containee)
{
  Simulater self;
  int      okay;

  /*----------------------------------------
   * initialise the simulater
   *----------------------------------------*/

  if ((okay = SimulaterInitialise(&self, containee)) != SUCCESS)
  {
    DEBUGF(("SimulaterInitialise failed [%X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * simulater agent loop
   * start  is to request exit of null agent
   * finish is if respond exit is null agent
   *----------------------------------------*/

  /* init null agent */
  self.agent.ident    = IDENT_NULL;
  self.agent.exitcode = SUCCESS;

  for (;;)
  {
    /* exit agent */
    if ((okay = SimulaterExitsAgent(&self)) != SUCCESS)
    {
      DEBUGF(("SimulaterExitsAgent failed [%X]\n", okay));
      return okay;
    }

    /* finish if null agent */
    if (self.agent.ident == IDENT_NULL)
    {
      break;
    }
 
    /* execute agent */
    if ((okay = SimulaterSpawnAgent(&self)) != SUCCESS)
    {
      DEBUGF(("SimulaterSpawnAgent failed [%X]\n", okay));
      return okay;
    }
  }

  /*----------------------------------------
   * finalise the simulater
   *----------------------------------------*/
  if ((okay = SimulaterFinalise(&self)) != SUCCESS)
  {
    DEBUGF(("SimulaterFinalise failed [%X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * simulater completed
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterInitialise
 * Purpose:  Initialise this instance of simulater
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterInitialise(Simulater *self, XContainee *containee)
{
  int okay;

  /*----------------------------------------
   * copy from containee
   * warning here that copying the container
   * pointer means we will later violate the
   * message model for simulater <-> container
   * interactions
   *----------------------------------------*/

  self->ident     = containee->ident;
  self->container = containee->container;

  /*----------------------------------------
   * first raw container communication
   * - of which there is none
   *----------------------------------------*/  

  /*----------------------------------------
   * init random
   *----------------------------------------*/

  if ((okay = SimulaterRandomInitialise(self)) != SUCCESS)
  {
    DEBUGF(("SimulaterRandomInitialise failed [%X]\n", okay));
    return okay;
  }

  /*----------------------------------------
   * init interface
   *----------------------------------------*/

   InterfaceSetup(&self->xif, self);

  /*----------------------------------------
   * init virtual thread
   *----------------------------------------*/

   if (self->container->nvc)
   {
       if ((okay = VirtualThreadInitialise(&self->jvt, &self->container->jvp)) != SUCCESS)
       {
         DEBUGF(("VirtualThreadInitialise failed [%X]\n", okay));
         return okay;
       }
   }

  /*----------------------------------------
   * initialise complete
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterFinalise
 * Purpose:  Finalise this instance of simulater
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterFinalise(Simulater *self)
{
  int okay;

  /*----------------------------------------
   * fini virtual thread
   *----------------------------------------*/
   
   if (self->container->nvc)
   {
     if ((okay = VirtualThreadFinalise(&self->jvt)) != SUCCESS)
     {
        DEBUGF(("VirtualThreadFinalise failed [%X]\n", okay));
        return okay;
     }
   }

  /*----------------------------------------
   * final raw container communication
   * - of which there is none
   *----------------------------------------*/

  /*----------------------------------------
   * finalise completed
   *----------------------------------------*/

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterSpawnAgent
 * Purpose:  Executes one agent
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterSpawnAgent(Simulater *self)
{
    SE_REFER parameters[PARAMETER_LIMIT];
    int okay, i;
	unsigned procedure, nparameter, dummy;

	if ((okay = UnpkProcedure(&procedure, &nparameter, self->agent.buff, self->agent.size, &dummy)) != SUCCESS)
	{
      DEBUGF(("SimulaterSpawnAgent: UnpkProcedure failed [%X]\n", okay));
      return okay;
	}

    if ((int)nparameter > PARAMETER_LIMIT)
    {
      return SE_ERROR_SIMULATER_EXITS_ARGUMENT_OVERFLOW;
    }

    for (i = 0; i < (int)nparameter; i++)
    {
		if ((okay = UnpkParameter(&parameters[i].type, &parameters[i].pvalue,
			                      self->agent.buff, self->agent.size, &dummy)) != SUCCESS)
		{
			DEBUGF(("SimulaterSpawnAgent: UnpkParameter failed [%X]\n", okay));
			return okay;
		}
    }

    if ((okay = SimulaterProcedure(self, procedure, nparameter, parameters, &self->agent.exitcode)) != SUCCESS)
    {
      DEBUGF(("SimulaterSpawnAgent: SimulaterProcedure failed [%X]\n", okay));
      return okay;
    }

    return SUCCESS;
}


/***********************************************************************
 * Function: SimulaterExitsAgent
 * Purpose:  Notifies that agent has completed
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterExitsAgent(Simulater *self)
{
  RequestAgentExit request;
  RespondAgentExit respond;
  int okay;

  /* issue request */
  request.ident  = self->agent.ident;
  request.code   = self->agent.exitcode;

  if ((okay = SimulaterIssueRequestAgentExit(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestAgentExit failed [%X]\n", okay));
    return okay;
  }

  /* accept respond */
  if ((okay = SimulaterAcceptRespondAgentExit(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondAgentExit failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    return respond.status;
  }

  /* unpack agent ident*/
  self->agent.ident = respond.ident;

  /* unpack index, procedure, parameters */
  if (self->agent.ident != IDENT_NULL)
  {
    self->agent.index = respond.index;
	self->agent.size  = respond.size;

	if (respond.size > 0)
	{
		memcpy(self->agent.buff, respond.tail, respond.size);
	}
  }

  /* init agent code to success */
  self->agent.exitcode  = SUCCESS;

  /* completed */
  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAcceptMessage
 * Purpose:  Accept one message from container
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptMessage(Simulater *self, Message *message)
{
  int okay;

  if ((okay = SE_XEventWait(&self->container->containees[self->ident].kick)) != SUCCESS)
  {
    DEBUGF(("EventWait failed [%X]\n", okay));
    return okay;
  }

MessageTailToNative(&self->container->containees[self->ident].buff);
  if ((okay = MessageCopy(message, &self->container->containees[self->ident].buff)) != SUCCESS)
  {
    DEBUGF(("MessageCopy failed [%X]\n", okay));
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterIssueMessage
 * Purpose:  Issues one message to the container
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueMessage(Simulater *self, Message *message)
{
  int okay;

  if ((okay = ContainerHandleMessage(self->container, message)) != SUCCESS)
  {
    DEBUGF(("ContainerHandleMessage failed [%X]\n", okay));
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAcceptRespondAgentExit
 * Purpose:  Accepts one message from container and handles message as
 *           RespondAgentExit or fails if other type of message, unless
 *           finish message which generates null agent respond
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondAgentExit(Simulater *self, RespondAgentExit *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_AGENT_EXIT)
  {
	  if (message->head.type == MESSAGE_CONTROL_FINISH)
	  {
		  respond->status = SUCCESS;
		  respond->ident  = IDENT_NULL;
		  respond->size   = 0;

		  return SUCCESS;
	  }

    DEBUGF(("[%X] Unexpected message [%X]\n", self->ident, respond->head.type));
    return SE_ERROR_SIMULATER_EXITS_UNEXPECTED_RESPOND;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAcceptRespondAgentSpawn
 * Purpose:  Accepts one message from container and handles message as
 *           RespondAgentSpawn or fails if other type of message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondAgentSpawn(Simulater *self, RespondAgentSpawn *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_AGENT_SPAWN)
  {
    DEBUGF(("Unexpected message [%X]\n", respond->head.type));
    return SE_ERROR_SIMULATER_CREATE_UNEXPECTED_RESPOND;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAcceptRespondAgentAwait
 * Purpose:  Accepts one message from container and handles message as
 *           RespondAgentAwait or fails if other type of message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondAgentAwait(Simulater *self, RespondAgentAwait *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_AGENT_AWAIT)
  {
    DEBUGF(("Unexpected message [%X]\n", respond->head.type));
    return SE_ERROR_SIMULATER_DELETE_UNEXPECTED_RESPOND;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAcceptRespondSemaphoreCreate
 * Purpose:  Accepts one message from container and handles message as
 *           RespondSemaphoreCreate or fails if other type of message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondSemaphoreCreate(Simulater *self, RespondSemaphoreCreate *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_SEMAPHORE_CREATE)
  {
    DEBUGF(("Unexpected message [%X]\n", respond->head.type));
    return SE_ERROR_SIMULATER_CREATE_UNEXPECTED_RESPOND;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAcceptRespondSemaphoreAttach
 * Purpose:  Accepts one message from container and handles message as
 *           RespondSemaphoreAttach or fails if other type of message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondSemaphoreAttach(Simulater *self, RespondSemaphoreAttach *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_SEMAPHORE_ATTACH)
  {
    DEBUGF(("Unexpected message [%X]\n", respond->head.type));
    return SE_ERROR_SIMULATER_ATTACH_UNEXPECTED_RESPOND;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAcceptRespondSemaphoreDetach
 * Purpose:  Accepts one message from container and handles message as
 *           RespondSemaphoreDetach or fails if other type of message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondSemaphoreDetach(Simulater *self, RespondSemaphoreDetach *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_SEMAPHORE_DETACH)
  {
    DEBUGF(("Unexpected message [%X]\n", respond->head.type));
    return SE_ERROR_SIMULATER_DETACH_UNEXPECTED_RESPOND;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAcceptRespondSemaphoreDelete
 * Purpose:  Accepts one message from container and handles message as
 *           RespondSemaphoreDelete or fails if other type of message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondSemaphoreDelete(Simulater *self, RespondSemaphoreDelete *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_SEMAPHORE_DELETE)
  {
    DEBUGF(("Unexpected message [%X]\n", respond->head.type));
    return SE_ERROR_SIMULATER_DELETE_UNEXPECTED_RESPOND;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAcceptRespondSemaphoreSignal
 * Purpose:  Accepts one message from container and handles message as
 *           RespondSemaphoreSignal or fails if other type of message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondSemaphoreSignal(Simulater *self, RespondSemaphoreSignal *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_SEMAPHORE_SIGNAL)
  {
    DEBUGF(("Unexpected message [%X]\n", respond->head.type));
    return SE_ERROR_SIMULATER_SIGNAL_UNEXPECTED_RESPOND;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAcceptRespondSemaphoreWait
 * Purpose:  Accepts one message from container and handles message as
 *           RespondSemaphoreWait or fails if other type of message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondSemaphoreWait(Simulater *self, RespondSemaphoreWait *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_SEMAPHORE_WAIT)
  {
    DEBUGF(("Unexpected message [%X]\n", respond->head.type));
    return SE_ERROR_SIMULATER_WAIT_UNEXPECTED_RESPOND;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAcceptRespondVariableCreate
 * Purpose:  Accepts one message from container and handles message as
 *           RespondVariableCreate or fails if other type of message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondVariableCreate(Simulater *self, RespondVariableCreate *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_VARIABLE_CREATE)
  {
    DEBUGF(("Unexpected message [%X]\n", respond->head.type));
    return SE_ERROR_SIMULATER_CREATE_UNEXPECTED_RESPOND;
  }
 
  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAcceptRespondVariableDelete
 * Purpose:  Accepts one message from container and handles message as
 *           RespondVariableDelete or fails if other type of message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondVariableDelete(Simulater *self, RespondVariableDelete *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_VARIABLE_DELETE)
  {
    DEBUGF(("Unexpected message [%X]\n", respond->head.type));
    return SE_ERROR_SIMULATER_DELETE_UNEXPECTED_RESPOND;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAcceptRespondVariableAttach
 * Purpose:  Accepts one message from container and handles message as
 *           RespondVariableAttach or fails if other type of message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondVariableAttach(Simulater *self, RespondVariableAttach *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_VARIABLE_ATTACH)
  {
    DEBUGF(("Unexpected message [%X]\n", respond->head.type));
    return SE_ERROR_SIMULATER_ATTACH_UNEXPECTED_RESPOND;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAcceptRespondVariableDetach
 * Purpose:  Accepts one message from container and handles message as
 *           RespondVariableDetach or fails if other type of message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondVariableDetach(Simulater *self, RespondVariableDetach *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_VARIABLE_DETACH)
  {
    DEBUGF(("Unexpected message [%X]\n", respond->head.type));
    return SE_ERROR_SIMULATER_DETACH_UNEXPECTED_RESPOND;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAcceptRespondTrace
 * Purpose:  Accepts one message from container and handles message as
 *           RespondVariableStore or fails if other type of message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondTrace(Simulater *self, RespondTrace *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_TRACE)
  {
    DEBUGF(("Unexpected message [%X]\n", respond->head.type));
    return SE_ERROR_SIMULATER_TRACE_UNEXPECTED_RESPOND;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAcceptRespondTraceh
 * Purpose:  Accepts one message from container and handles message as
 *           RespondVariableStore or fails if other type of message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondTraceh(Simulater *self, RespondTraceh *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_TRACEH)
  {
    DEBUGF(("Unexpected message [%X]\n", respond->head.type));
    return SE_ERROR_SIMULATER_TRACEH_UNEXPECTED_RESPOND;
  }

  return SUCCESS;
}
/***********************************************************************
 * Function: SimulaterAcceptRespondPrint
 * Purpose:  Accepts one message from container and handles message as
 *           RespondPrint or fails if other type of message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondPrint(Simulater *self, RespondPrint *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_PRINT)
  {
    DEBUGF(("Unexpected message [%X]\n", respond->head.type));
    return SE_ERROR_SIMULATER_PRINT_UNEXPECTED_RESPOND;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAcceptRespondVariableStore
 * Purpose:  Accepts one message from container and handles message as
 *           RespondVariableStore or fails if other type of message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondVariableStore(Simulater *self, RespondVariableStore *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_VARIABLE_STORE)
  {
    DEBUGF(("Unexpected message [%X]\n", respond->head.type));
    return SE_ERROR_SIMULATER_STORE_UNEXPECTED_RESPOND;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAcceptRespondSemaphoreStore
 * Purpose:  Accepts one message from container and handles message as
 *           RespondVariableStore or fails if other type of message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondSemaphoreStore(Simulater *self, RespondSemaphoreStore *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_SEMAPHORE_STORE)
  {
    DEBUGF(("Unexpected message [%X]\n", respond->head.type));
    return SE_ERROR_SIMULATER_STORE_UNEXPECTED_RESPOND;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAcceptRespondVariableFetch
 * Purpose:  Accepts one message from container and handles message as
 *           RespondVariableFetch or fails if other type of message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondVariableFetch(Simulater *self, RespondVariableFetch *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_VARIABLE_FETCH)
  {
    DEBUGF(("Unexpected message [%X]\n", respond->head.type));
#ifdef DEBUG
    printf("Unexpected message[%08X]\n",respond->head.type);
#endif
    return SE_ERROR_SIMULATER_FETCH_UNEXPECTED_RESPOND;
  }

  return SUCCESS;
}


/***********************************************************************
 * Function: SimulaterAcceptRespondVariableFetchAdd
 * Purpose:  Accepts one message from container and handles message as
 *           RespondVariableFetch or fails if other type of message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondVariableFetchAdd(Simulater *self, RespondVariableFetchAdd *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_VARIABLE_FETCHADD)
  {
    DEBUGF(("Unexpected message [%X]\n", respond->head.type));
#ifdef DEBUG
    printf("Unexpected message[%08X]\n",respond->head.type);
#endif
    return SE_ERROR_SIMULATER_FETCH_UNEXPECTED_RESPOND;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAcceptRespondSemaphoreFetch
 * Purpose:  Accepts one message from container and handles message as
 *           RespondVariableFetch or fails if other type of message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAcceptRespondSemaphoreFetch(Simulater *self, RespondSemaphoreFetch *respond)
{
  int okay;
  Message *message = (Message *)respond;

  if ((okay = SimulaterAcceptMessage(self, message)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptMessage failed [%X]\n", okay));
    return okay;
  }

  if (message->head.type != MESSAGE_RESPOND_SEMAPHORE_FETCH)
  {
    DEBUGF(("Unexpected message [%X]\n", respond->head.type));
#ifdef DEBUG
    printf("Unexpected message[%08X]\n",respond->head.type);
#endif
    return SE_ERROR_SIMULATER_FETCH_UNEXPECTED_RESPOND;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterIssueRequestAgentExit
 * Purpose:  Issues one AgentExit request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestAgentExit(Simulater *self, RequestAgentExit *request)
{
  Message *message = (Message *)request;

  if (request->ident == IDENT_NULL)
  {
    return SUCCESS;
  }

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_AGENT_EXIT;
  message->head.len   = sizeof(RequestAgentExit);

  return SimulaterIssueMessage(self, message);
}

/***********************************************************************
 * Function: SimulaterIssueRequestAgentSpawn
 * Purpose:  Issues one AgentSpawn request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestAgentSpawn(Simulater *self, RequestAgentSpawn *request)
{
  Message *message = (Message *)request;

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_AGENT_SPAWN;
  message->head.len  = (unsigned)(((RequestAgentSpawn *)(NULL))->tail) + request->size; /* <= sizeof(RequestAgentSpawn) */
 
  return SimulaterIssueMessage(self, message);
}

/***********************************************************************
 * Function: SimulaterIssueRequestAgentAwait
 * Purpose:  Issues one AgentAwait request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestAgentAwait(Simulater *self, RequestAgentAwait *request)
{
  Message *message = (Message *)request;

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_AGENT_AWAIT;
  message->head.len   = sizeof(RequestAgentAwait);

  return SimulaterIssueMessage(self, message);
}

/***********************************************************************
 * Function: SimulaterIssueRequestVariableCreate
 * Purpose:  Issues one VariableCreate request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestVariableCreate(Simulater *self, RequestVariableCreate *request)
{
  Message *message = (Message *)request;

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_VARIABLE_CREATE;
  message->head.len   = sizeof(RequestVariableCreate);

  /* completed */
  return SimulaterIssueMessage(self, message);
}

/***********************************************************************
 * Function: SimulaterIssueRequestVariableDelete
 * Purpose:  Issues one VariableDelete request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestVariableDelete(Simulater *self, RequestVariableDelete *request)
{
  Message *message = (Message *)request;

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_VARIABLE_DELETE;
  message->head.len   = sizeof(RequestVariableDelete);

  return SimulaterIssueMessage(self, message);
}

/***********************************************************************
 * Function: SimulaterIssueRequestVariableAttach
 * Purpose:  Issues one VariableAttach request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestVariableAttach(Simulater *self, RequestVariableAttach *request)
{
  Message *message = (Message *)request;

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_VARIABLE_ATTACH;
  message->head.len   = sizeof(RequestVariableAttach);

  return SimulaterIssueMessage(self, message);
}

/***********************************************************************
 * Function: SimulaterIssueRequestVariableDetach
 * Purpose:  Issues one VariableAttach request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestVariableDetach(Simulater *self, RequestVariableDetach *request)
{
  Message *message = (Message *)request;

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_VARIABLE_DETACH;
  message->head.len   = sizeof(RequestVariableDetach);

  return SimulaterIssueMessage(self, message);
}

/***********************************************************************
 * Function: SimulaterIssueRequestVariableFetch
 * Purpose:  Issues one VariableFetch request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestVariableFetch(Simulater *self, RequestVariableFetch *request)
{
  Message *message = (Message *)request;

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_VARIABLE_FETCH;
  message->head.len   = sizeof(RequestVariableFetch);

  return SimulaterIssueMessage(self, message);
}

/***********************************************************************
 * Function: SimulaterIssueRequestVariableFetchAdd
 * Purpose:  Issues one VariableFetch request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestVariableFetchAdd(Simulater *self, RequestVariableFetchAdd *request)
{
  Message *message = (Message *)request;

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_VARIABLE_FETCHADD;
  message->head.len   = (unsigned)(((RequestVariableFetchAdd *)(NULL))->tail) + request->size; /* <= sizeof(RequestVariableStore) */

  return SimulaterIssueMessage(self, message);
}

/***********************************************************************
 * Function: SimulaterIssueRequestSemaphoreFetch
 * Purpose:  Issues one SemaphoreFetch request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestSemaphoreFetch(Simulater *self, RequestSemaphoreFetch *request)
{
  Message *message = (Message *)request;

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_SEMAPHORE_FETCH;
  message->head.len   = sizeof(RequestSemaphoreFetch);

  return SimulaterIssueMessage(self, message);
}

/***********************************************************************
 * Function: SimulaterIssueRequestVariableStore
 * Purpose:  Issues one VariableStore request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestVariableStore(Simulater *self, RequestVariableStore *request)
{
  Message *message = (Message *)request;

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_VARIABLE_STORE;
  message->head.len   = (unsigned)(((RequestVariableStore *)(NULL))->tail) + request->size; /* <= sizeof(RequestVariableStore) */

  return SimulaterIssueMessage(self, message);
}

/***********************************************************************
 * Function: SimulaterIssueRequestSemaphoreStore
 * Purpose:  Issues one SemaphoreStore request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestSemaphoreStore(Simulater *self, RequestSemaphoreStore *request)
{
  Message *message = (Message *)request;

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_SEMAPHORE_STORE;
  message->head.len   = (unsigned)(((RequestSemaphoreStore *)(NULL))->tail) + request->size; /* <= sizeof(RequestVariableStore) */

  return SimulaterIssueMessage(self, message);
}


/***********************************************************************
 * Function: SimulaterIssueRequestSemaphoreCreate
 * Purpose:  Issues one SemaphoreCreate request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestSemaphoreCreate(Simulater *self, RequestSemaphoreCreate *request)
{
  Message *message = (Message *)request;

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_SEMAPHORE_CREATE;
  message->head.len   = sizeof(RequestSemaphoreCreate);

  return SimulaterIssueMessage(self, message);
}

/***********************************************************************
 * Function: SimulaterIssueRequestSemaphoreAttach
 * Purpose:  Issues one SemaphoreAttach request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestSemaphoreAttach(Simulater *self, RequestSemaphoreAttach *request)
{
  Message *message = (Message *)request;

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_SEMAPHORE_ATTACH;
  message->head.len   = sizeof(RequestSemaphoreAttach);

  return SimulaterIssueMessage(self, message);
}

/***********************************************************************
 * Function: SimulaterIssueRequestSemaphoreDetach
 * Purpose:  Issues one SemaphoreAttach request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestSemaphoreDetach(Simulater *self, RequestSemaphoreDetach *request)
{
  Message *message = (Message *)request;

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_SEMAPHORE_DETACH;
  message->head.len   = sizeof(RequestSemaphoreDetach);

  return SimulaterIssueMessage(self, message);
}

/***********************************************************************
 * Function: SimulaterIssueRequestSemaphoreDelete
 * Purpose:  Issues one SemaphoreDelete request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestSemaphoreDelete(Simulater *self, RequestSemaphoreDelete *request)
{
  Message *message = (Message *)request;

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_SEMAPHORE_DELETE;
  message->head.len   = sizeof(RequestSemaphoreDelete);

  return SimulaterIssueMessage(self, message);
}

/***********************************************************************
 * Function: SimulaterIssueRequestSemaphoreSignal
 * Purpose:  Issues one SemaphoreSignal request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestSemaphoreSignal(Simulater *self, RequestSemaphoreSignal *request)
{
  Message *message = (Message *)request;

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_SEMAPHORE_SIGNAL;
  message->head.len   = sizeof(RequestSemaphoreSignal);

  return SimulaterIssueMessage(self, message);
}

/***********************************************************************
 * Function: SimulaterIssueRequestSemaphoreWait
 * Purpose:  Issues one SemaphoreWait request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestSemaphoreWait(Simulater *self, RequestSemaphoreWait *request)
{
  Message *message = (Message *)request;

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_SEMAPHORE_WAIT;
  message->head.len   = sizeof(RequestSemaphoreWait);

  return SimulaterIssueMessage(self, message);
}

/***********************************************************************
 * Function: SimulaterIssueRequestTrace
 * Purpose:  Issues one VariableStore request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestTrace(Simulater *self, RequestTrace *request)
{
  Message *message = (Message *)request;

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_TRACE;
  message->head.len   = (unsigned)(((RequestTrace *)(NULL))->tail) + request->size; /* <= sizeof(RequestTrace) */

  return SimulaterIssueMessage(self, message);
}

/***********************************************************************
 * Function: SimulaterIssueRequestTraceh
 * Purpose:  Issues one VariableStore request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestTraceh(Simulater *self, RequestTraceh *request)
{
  Message *message = (Message *)request;

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_TRACEH;
  message->head.len   = (unsigned)(((RequestTraceh *)(NULL))->tail) + request->size; /* <= sizeof(RequestTraceh) */

  return SimulaterIssueMessage(self, message);
}

/***********************************************************************
 * Function: SimulaterIssueRequestPrint
 * Purpose:  Issues one Print request as a message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterIssueRequestPrint(Simulater *self, RequestPrint *request)
{
  Message *message = (Message *)request;

  IDENT_CLR(message->head.ident);
  IDENT_SET_SIMULATER(message->head.ident, self->ident);

  message->head.type  = MESSAGE_REQUEST_PRINT;
  message->head.len   = (unsigned)(((RequestPrint *)(NULL))->tail) + request->size; /* <= sizeof(RequestPrint) */

  return SimulaterIssueMessage(self, message);
}

/***********************************************************************
 * Function: SimulaterSpawn
 * Purpose:  Creates a spawn object, starts agents
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterSpawn(Simulater *self, SE_INT symbol, SE_INT flags, SE_INT cluster_count, SE_REFERENCE *clusters, SE_INT procedure, SE_INT nargument, SE_REFERENCE *arguments, SE_SPAWN *spawn)
{
  RequestAgentSpawn request;
  RespondAgentSpawn respond;
  int i, okay;

  /* prepare request */
  request.agent  = self->agent.ident;
  request.symbol = symbol;
  request.flags  = flags;
  request.count  = cluster_count;

  if ((okay = PackProcedure(procedure, nargument,
			    request.tail, MESSAGE_TAIL_LIMIT, &request.size)) != SUCCESS)
  {
    DEBUGF(("PackProcedure failed [%X]\n", okay));
    return okay;
  }

  for (i = 0; i < nargument; i++)
  {
    if ((okay = PackParameter(arguments[i].type, arguments[i].pvalue,
			     request.tail, MESSAGE_TAIL_LIMIT, &request.size)) != SUCCESS)
    {
      DEBUGF(("PackArgument failed [%X]\n", okay));
      return okay;
    }
  }

  for (i = 0; i < (cluster_count*2); i++)
  {
    if ((okay = PackParameter(clusters[i].type, clusters[i].pvalue,
			     request.tail, MESSAGE_TAIL_LIMIT, &request.size)) != SUCCESS)
    {
      DEBUGF(("PackArgument failed while packing clusters [%X]\n", okay));
      return okay;
    }
  }

  
  if ((okay = SimulaterIssueRequestAgentSpawn(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestAgentSpawn failed [%X]\n", okay));
    return okay;
  }

  if ((okay = SimulaterAcceptRespondAgentSpawn(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondAgentSpawn failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    return respond.status;
  }

  *spawn = respond.ident;  

  /* completed */
  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterAwait
 * Purpose:  Deletes a spawn object, awaits agents
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterAwait(Simulater *self, SE_SPAWN spawn)
{
  RequestAgentAwait request;
  RespondAgentAwait respond;
  int okay;

  /* prepare request */
  request.agent  = self->agent.ident;
  request.ident  = spawn;

  if ((okay = SimulaterIssueRequestAgentAwait(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestAgentAwait failed [%X]\n", okay));
    return okay;
  }

  if ((okay = SimulaterAcceptRespondAgentAwait(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondAgentAwait failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    return respond.status;
  }

  /* completed */
  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterSemaphoreCreate
 * Purpose:  Creates a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterSemaphoreCreate(Simulater *self, SE_INT symbol, SE_INT flags, SE_SEMAPHORE *semaphore)
{
  RequestSemaphoreCreate request;
  RespondSemaphoreCreate respond;
  int okay;

  /* prepare request */
  request.agent  = self->agent.ident;
  request.symbol = symbol;
  request.flags  = flags;

  if ((okay = SimulaterIssueRequestSemaphoreCreate(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestSemaphoreCreate failed [%X]\n", okay));
    return okay;
  }

  if ((okay = SimulaterAcceptRespondSemaphoreCreate(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondSemaphoreCreate failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    return respond.status;
  }

  *semaphore = respond.ident;
  
  /* completed */
  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterSemaphoreAttach
 * Purpose:  Attaches a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterSemaphoreAttach(Simulater *self, SE_SEMAPHORE semaphore)
{
  RequestSemaphoreAttach request;
  RespondSemaphoreAttach respond;
  int okay;

  /* prepare request */
  request.agent  = self->agent.ident;
  request.ident  = semaphore;

  if ((okay = SimulaterIssueRequestSemaphoreAttach(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestSemaphoreAttach failed [%X]\n", okay));
    return okay;
  }

  if ((okay = SimulaterAcceptRespondSemaphoreAttach(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondSemaphoreAttach failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    return respond.status;
  }

  /* completed */
  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterSemaphoreDetach
 * Purpose:  Detaches a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterSemaphoreDetach(Simulater *self, SE_SEMAPHORE semaphore)
{
  RequestSemaphoreDetach request;
  RespondSemaphoreDetach respond;
  int okay;

  /* prepare request */
  request.agent  = self->agent.ident;
  request.ident  = semaphore;

  if ((okay = SimulaterIssueRequestSemaphoreDetach(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestSemaphoreDetach failed [%X]\n", okay));
    return okay;
  }

  if ((okay = SimulaterAcceptRespondSemaphoreDetach(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondSemaphoreDetach failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    return respond.status;
  }

  /* completed */
  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterSemaphoreDelete
 * Purpose:  Deletes a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterSemaphoreDelete(Simulater *self, SE_SEMAPHORE semaphore)
{
  RequestSemaphoreDelete request;
  RespondSemaphoreDelete respond;
  int okay;

  /* prepare request */
  request.agent  = self->agent.ident;
  request.ident  = semaphore;

  if ((okay = SimulaterIssueRequestSemaphoreDelete(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestSemaphoreDelete failed [%X]\n", okay));
    return okay;
  }

  if ((okay = SimulaterAcceptRespondSemaphoreDelete(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondSemaphoreDelete failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    return respond.status;
  }

  /* completed */
  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterSemaphoreSignal
 * Purpose:  Signals a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterSemaphoreSignal(Simulater *self, SE_SEMAPHORE semaphore, SE_INT count)
{
  RequestSemaphoreSignal request;
  RespondSemaphoreSignal respond;
  int okay;

  /* prepare request */
  request.agent  = self->agent.ident;
  request.ident  = semaphore;
  request.count  = count;

  if ((okay = SimulaterIssueRequestSemaphoreSignal(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestSemaphoreSignal failed [%X]\n", okay));
    return okay;
  }

  if ((okay = SimulaterAcceptRespondSemaphoreSignal(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondSemaphoreSignal failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    return respond.status;
  }

  /* completed */
  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterSemaphoreWait
 * Purpose:  Waits a semaphore
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterSemaphoreWait(Simulater *self, SE_SEMAPHORE semaphore, SE_INT count)
{
  RequestSemaphoreWait request;
  RespondSemaphoreWait respond;
  int okay;

  /* prepare request */
  request.agent  = self->agent.ident;
  request.ident  = semaphore;
  request.count  = count;

  if ((okay = SimulaterIssueRequestSemaphoreWait(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestSemaphoreWait failed [%X]\n", okay));
    return okay;
  }

  if ((okay = SimulaterAcceptRespondSemaphoreWait(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondSemaphoreWait failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    return respond.status;
  }

  /* completed */
  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterVariableCreate
 * Purpose:  Creates a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterVariableCreate(Simulater *self, SE_INT symbol, SE_INT flags, SE_VARIABLE *variable)
{
  RequestVariableCreate request;
  RespondVariableCreate respond;
  int okay;

  /* prepare request */
  request.agent  = self->agent.ident;
  request.symbol = symbol;
  request.flags  = flags;

  if ((okay = SimulaterIssueRequestVariableCreate(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestVariableCreate failed [%X]\n", okay));
    return okay;
  }

  if ((okay = SimulaterAcceptRespondVariableCreate(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondVariableCreate failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    return respond.status;
  }

  *variable = respond.ident;

  /* completed */
  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterVariableAttach
 * Purpose:  Attaches a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterVariableAttach(Simulater *self, SE_VARIABLE variable)
{
  RequestVariableAttach request;
  RespondVariableAttach respond;
  int okay;

  /* prepare request */
  request.agent  = self->agent.ident;
  request.ident  = variable;

  if ((okay = SimulaterIssueRequestVariableAttach(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestVariableAttach failed [%X]\n", okay));
    return okay;
  }

  if ((okay = SimulaterAcceptRespondVariableAttach(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondVariableAttach failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    return respond.status;
  }

  /* completed */
  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterVariableDetach
 * Purpose:  Detaches a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterVariableDetach(Simulater *self, SE_VARIABLE variable)
{
  RequestVariableDetach request;
  RespondVariableDetach respond;
  int okay;

  /* prepare request */
  request.agent  = self->agent.ident;
  request.ident  = variable;

  if ((okay = SimulaterIssueRequestVariableDetach(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestVariableDetach failed [%X]\n", okay));
    return okay;
  }

  if ((okay = SimulaterAcceptRespondVariableDetach(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondVariableDetach failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    return respond.status;
  }

  /* completed */
  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterVariableDelete
 * Purpose:  Deletes a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterVariableDelete(Simulater *self, SE_VARIABLE variable)
{
  RequestVariableDelete request;
  RespondVariableDelete respond;
  int okay;

  /* prepare request */
  request.agent = self->agent.ident;
  request.ident = variable;

  if ((okay = SimulaterIssueRequestVariableDelete(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestVariableDelete failed [%X]\n", okay));
    return okay;
  }

  if ((okay = SimulaterAcceptRespondVariableDelete(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondVariableDelete failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    return respond.status;
  }

  /* completed */
  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterVariableStore
 * Purpose:  Stores a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterVariableStore(Simulater *self, SE_VARIABLE variable, SE_REFERENCE *value)
{
  RequestVariableStore request;
  RespondVariableStore respond;
  int okay;

  if ((value->type == SE_OPAQUE_T) ||
      (value->type == SE_BLOCK_T))
  {
	  DEBUGF(("STORE type %d\n", value->type));
	  return SE_ERROR_SIMULATER_STORE_ILLEGAL_TYPE;
  }

  /* prepare request */
  request.agent = self->agent.ident;
  request.ident = variable;
  request.type  = value->type;

  switch (value->type)
  {
  case SE_BYTE_T:
    request.size = sizeof(SE_BYTE);
    memcpy(request.tail, value->pvalue, request.size);
    break;
  case SE_SHORT_T:
    request.size = sizeof(SE_SHORT);
    memcpy(request.tail, value->pvalue, request.size);
    break;
  case SE_INT_T:
    request.size = sizeof(SE_INT);
    memcpy(request.tail, value->pvalue, request.size);
    break;
  case SE_LONG_T:
    request.size = sizeof(SE_INT);
    memcpy(request.tail, value->pvalue, request.size);
    break;
  case SE_FLOAT_T:
    request.size = sizeof(SE_FLOAT);
    memcpy(request.tail, value->pvalue, request.size);
    break;
  case SE_DOUBLE_T:
    request.size = sizeof(SE_DOUBLE);
    memcpy(request.tail, value->pvalue, request.size);
    break;
  case SE_STRING_T:
    request.size = strlen(((SE_STRING *)value->pvalue)->data) + 1;
    if (request.size > SE_XSTRING_ALLOC)
    {
      return SE_ERROR_SIMULATER_STORE_STRING_OVERFLOW;
    }
    memcpy(request.tail, ((SE_STRING *)value->pvalue)->data, request.size);
    break;
  default:
    DEBUGF(("Unknown variable type 0x%x\n", value->type));
    return SE_ERROR_SIMULATER_STORE_NOSUCH_TYPE;
  }

  if ((okay = SimulaterIssueRequestVariableStore(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestVariableStore failed [%X]\n", okay));
    return okay;
  }

  if ((okay = SimulaterAcceptRespondVariableStore(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondVariableStore failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    return respond.status;
  }

  /* completed */
  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterSemaphoreStore
 * Purpose:  Stores a semaphore count
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterSemaphoreStore(Simulater *self, SE_SEMAPHORE semaphore, SE_REFERENCE *value)
{
  RequestSemaphoreStore request;
  RespondSemaphoreStore respond;
  int okay;

  if ((value->type == SE_OPAQUE_T) ||
      (value->type == SE_BLOCK_T))
  {
	  DEBUGF(("STORE type %d\n", value->type));
	  return SE_ERROR_SIMULATER_STORE_ILLEGAL_TYPE;
  }

  /* prepare request */
  request.agent = self->agent.ident;
  request.ident = semaphore;
  request.type  = value->type;

  switch (value->type)
  {
  case SE_BYTE_T:
    request.size = sizeof(SE_BYTE);
    memcpy(request.tail, value->pvalue, request.size);
    break;
  case SE_SHORT_T:
    request.size = sizeof(SE_SHORT);
    memcpy(request.tail, value->pvalue, request.size);
    break;
  case SE_INT_T:
    request.size = sizeof(SE_INT);
    memcpy(request.tail, value->pvalue, request.size);
    break;
  case SE_LONG_T:
    request.size = sizeof(SE_INT);
    memcpy(request.tail, value->pvalue, request.size);
    break;
  case SE_FLOAT_T:
    request.size = sizeof(SE_FLOAT);
    memcpy(request.tail, value->pvalue, request.size);
    break;
  case SE_DOUBLE_T:
    request.size = sizeof(SE_DOUBLE);
    memcpy(request.tail, value->pvalue, request.size);
    break;
  case SE_STRING_T:
    request.size = strlen(((SE_STRING *)value->pvalue)->data) + 1;
    if (request.size > SE_XSTRING_ALLOC)
    {
      return SE_ERROR_SIMULATER_STORE_STRING_OVERFLOW;
    }
    memcpy(request.tail, ((SE_STRING *)value->pvalue)->data, request.size);
    break;
  default:
    DEBUGF(("Unknown variable type 0x%x\n", value->type));
    return SE_ERROR_SIMULATER_STORE_NOSUCH_TYPE;
  }

  if ((okay = SimulaterIssueRequestSemaphoreStore(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestSemaphoreStore failed [%X]\n", okay));
    return okay;
  }

  if ((okay = SimulaterAcceptRespondSemaphoreStore(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondSemaphoreStore failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    return respond.status;
  }

  /* completed */
  return SUCCESS;
}


/***********************************************************************
 * Function: SimulaterVariableFetchAdd
 * Purpose:  Fetches and increments a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterVariableFetchAdd(Simulater *self, SE_VARIABLE variable, SE_REFERENCE *retvalue, SE_REFERENCE *addvalue)
{
  RequestVariableFetchAdd request;
  RespondVariableFetchAdd respond;
  int okay;

  if ((addvalue->type == SE_OPAQUE_T) ||
      (addvalue->type == SE_BLOCK_T))
  {
	  DEBUGF(("STORE type %d\n", addvalue->type));
	  return SE_ERROR_SIMULATER_STORE_ILLEGAL_TYPE;
  }

  /* prepare request */
  request.agent = self->agent.ident;
  request.ident = variable;
  request.type  = addvalue->type;

  switch (addvalue->type)
  {
  case SE_BYTE_T:
    request.size = sizeof(SE_BYTE);
    memcpy(request.tail, addvalue->pvalue, request.size);
    break;
  case SE_SHORT_T:
    request.size = sizeof(SE_SHORT);
    memcpy(request.tail, addvalue->pvalue, request.size);
    break;
  case SE_INT_T:
    request.size = sizeof(SE_INT);
    memcpy(request.tail, addvalue->pvalue, request.size);
    break;
  case SE_LONG_T:
    request.size = sizeof(SE_INT);
    memcpy(request.tail, addvalue->pvalue, request.size);
    break;
  case SE_FLOAT_T:
    request.size = sizeof(SE_FLOAT);
    memcpy(request.tail, addvalue->pvalue, request.size);
    break;
  case SE_DOUBLE_T:
    request.size = sizeof(SE_DOUBLE);
    memcpy(request.tail, addvalue->pvalue, request.size);
    break;
  case SE_STRING_T:
    request.size = strlen(((SE_STRING *)addvalue->pvalue)->data) + 1;
    if (request.size > SE_XSTRING_ALLOC)
    {
      return SE_ERROR_SIMULATER_STORE_STRING_OVERFLOW;
    }
    memcpy(request.tail, ((SE_STRING *)addvalue->pvalue)->data, request.size);
    break;
  default:
    DEBUGF(("Unknown variable type 0x%x\n", addvalue->type));
    return SE_ERROR_SIMULATER_STORE_NOSUCH_TYPE;
  }

  if ((okay = SimulaterIssueRequestVariableFetchAdd(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestVariableFetchAdd failed [%X]\n", okay));
    return okay;
  }

  if ((okay = SimulaterAcceptRespondVariableFetchAdd(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondVariableFetchAdd failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    return respond.status;
  }

  switch (retvalue->type)
  {
  case SE_BYTE_T:
    memcpy(retvalue->pvalue, respond.tail, respond.size);
    break;
  case SE_SHORT_T:
    memcpy(retvalue->pvalue, respond.tail, respond.size);
    break;
  case SE_INT_T:
    memcpy(retvalue->pvalue, respond.tail, respond.size);
    break;
  case SE_LONG_T:
    memcpy(retvalue->pvalue, respond.tail, respond.size);
    break;
  case SE_FLOAT_T:
    memcpy(retvalue->pvalue, respond.tail, respond.size);
    break;
  case SE_DOUBLE_T:
    memcpy(retvalue->pvalue, respond.tail, respond.size);
    break;
  case SE_STRING_T:
    if (respond.size > (unsigned)((SE_STRING *)retvalue->pvalue)->size)
    {
      return SE_ERROR_SIMULATER_FETCH_STRING_OVERFLOW;
    }
    memcpy(((SE_STRING *)retvalue->pvalue)->data, respond.tail, respond.size);
    break;
  default:
    DEBUGF(("Unknown variable type 0x%x\n", retvalue->type));
    return SE_ERROR_SIMULATER_FETCH_NOSUCH_TYPE;
  }


  /* completed */
  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterVariableFetch
 * Purpose:  Fetches a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterVariableFetch(Simulater *self, SE_VARIABLE variable, SE_REFERENCE *value)
{
  RequestVariableFetch request;
  RespondVariableFetch respond;
  int okay;

  if (value->type == SE_OPAQUE_T)
  {
	  DEBUGF(("FETCH type %d\n", value->type));
	  return SE_ERROR_SIMULATER_FETCH_ILLEGAL_TYPE;
  }

  /* prepare request */
  request.agent = self->agent.ident;
  request.ident = variable;
  request.type  = value->type;

  if ((okay = SimulaterIssueRequestVariableFetch(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestVariableFetch failed [%X]\n", okay));
    return okay;
  }

  if ((okay = SimulaterAcceptRespondVariableFetch(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondVariableFetch failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    return respond.status;
  }

  switch (value->type)
  {
  case SE_BYTE_T:
    memcpy(value->pvalue, respond.tail, respond.size);
    break;
  case SE_SHORT_T:
    memcpy(value->pvalue, respond.tail, respond.size);
    break;
  case SE_INT_T:
    memcpy(value->pvalue, respond.tail, respond.size);
    break;
  case SE_LONG_T:
    memcpy(value->pvalue, respond.tail, respond.size);
    break;
  case SE_FLOAT_T:
    memcpy(value->pvalue, respond.tail, respond.size);
    break;
  case SE_DOUBLE_T:
    memcpy(value->pvalue, respond.tail, respond.size);
    break;
  case SE_STRING_T:
    if (respond.size > (unsigned)((SE_STRING *)value->pvalue)->size)
    {
      return SE_ERROR_SIMULATER_FETCH_STRING_OVERFLOW;
    }
    memcpy(((SE_STRING *)value->pvalue)->data, respond.tail, respond.size);
    break;
  default:
    DEBUGF(("Unknown variable type 0x%x\n", value->type));
    return SE_ERROR_SIMULATER_FETCH_NOSUCH_TYPE;
  }

  /* completed */
  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterSemaphoreFetch
 * Purpose:  Fetches a variable
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterSemaphoreFetch(Simulater *self, SE_SEMAPHORE semaphore, SE_REFERENCE *value)
{
  RequestSemaphoreFetch request;
  RespondSemaphoreFetch respond;
  int okay;

  if (value->type == SE_OPAQUE_T)
  {
	  DEBUGF(("FETCH type %d\n", value->type));
	  return SE_ERROR_SIMULATER_FETCH_ILLEGAL_TYPE;
  }

  /* prepare request */
  request.agent = self->agent.ident;
  request.ident = semaphore;
  request.type  = value->type;

  if ((okay = SimulaterIssueRequestSemaphoreFetch(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestSemaphoreFetch failed [%X]\n", okay));
    return okay;
  }


  if ((okay = SimulaterAcceptRespondSemaphoreFetch(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondSemaphoreFetch failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    return respond.status;
  }

  //
  // Semaphore can only be an SE_INT
  //
  memcpy(value->pvalue, respond.tail, respond.size);

  /* completed */
  return SUCCESS;
}

/***********************************************************************
 * Procedure: SimulaterTrace
 * Purpose:  writes a trace record
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterTrace(Simulater *self, SE_INT nargument, SE_REFERENCE *arguments)
{
  RequestTrace request;
  RespondTrace respond;
#if FALSE
  SE_XINT64 stamp;
#endif
  SE_XINT32 i, okay;

  /* prepare request */
  request.agent  = self->agent.ident;

#if FALSE
  if ((okay = SE_XClockRead(&self->container->timer, &stamp)) != SUCCESS)
  {
    DEBUGF(("SimulaterTimerRead failed [%X]\n", okay));
    return okay;
  }

  request.lo32 = (SE_XUINT32)((stamp      ) & 0XFFFFFFFF);
  request.hi32 = (SE_XUINT32)((stamp >> 32) & 0XFFFFFFFF);
#endif

  if (nargument > 0)
  {
      if ((okay = PackParameters(nargument, request.tail, MESSAGE_TAIL_LIMIT, &request.size)) != SUCCESS)
      {
        DEBUGF(("PackParameters failed [%X]\n", okay));
        return okay;
      }

      for (i = 0; i < nargument; i++)
      {
        if ((okay = PackParameter(arguments[i].type, arguments[i].pvalue, request.tail, MESSAGE_TAIL_LIMIT, &request.size)) != SUCCESS)
        {
			switch (okay)
			{
			case SE_ERROR_MESSAGE_PACK_OVERFLOW:
				DEBUGF(("PackParameter failed - Overflow\n"));
				break;

			case SE_ERROR_MESSAGE_NOSUCH_TYPE:
				DEBUGF(("PackParameter failed - No such type\n"));
				break;

			default:
				DEBUGF(("PackParameter failed [%X]\n", okay));
			}
			
          return okay;
        }
      }
  }
  else
  {
      request.size = 0;
  }
  
  if ((okay = SimulaterIssueRequestTrace(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestTrace failed [%X]\n", okay));
    return okay;
  }

  if ((okay = SimulaterAcceptRespondTrace(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondTrace failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    DEBUGF(("SimulaterTrace respond not success [%X]\n", respond.status));
    return respond.status;
  }

  /* completed */
  return SUCCESS;
}

/***********************************************************************
 * Procedure: SimulaterTraceh
 * Purpose:  writes a trace record
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterTraceh(Simulater *self, SE_INT nargument, SE_REFERENCE *arguments)
{
  RequestTraceh request;
  RespondTraceh respond;
#if FALSE
  SE_XINT64 stamp;
#endif
  SE_XINT32 i, okay;

  /* prepare request */
  request.agent  = self->agent.ident;

#if FALSE
  if ((okay = SE_XClockRead(&self->container->timer, &stamp)) != SUCCESS)
  {
    DEBUGF(("SimulaterTimerRead failed [%X]\n", okay));
    return okay;
  }

  request.lo32 = (SE_XUINT32)((stamp      ) & 0XFFFFFFFF);
  request.hi32 = (SE_XUINT32)((stamp >> 32) & 0XFFFFFFFF);
#endif

  if (nargument > 0)
  {
      if ((okay = PackParameters(nargument, request.tail, MESSAGE_TAIL_LIMIT, &request.size)) != SUCCESS)
      {
        DEBUGF(("PackParameters failed [%X]\n", okay));
        return okay;
      }

      for (i = 0; i < nargument; i++)
      {
        if ((okay = PackParameter(arguments[i].type, arguments[i].pvalue,
  	         request.tail, MESSAGE_TAIL_LIMIT, &request.size)) != SUCCESS)
        {
          DEBUGF(("PackParameter failed [%X]\n", okay));
          return okay;
        }
      }
  }
  else
  {
      request.size = 0;
  }

  if ((okay = SimulaterIssueRequestTraceh(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestTraceh failed [%X]\n", okay));
    return okay;
  }

  if ((okay = SimulaterAcceptRespondTraceh(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondTraceh failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    DEBUGF(("SimulaterTraceh respond not success [%X]\n", respond.status));
    return respond.status;
  }

  /* completed */
  return SUCCESS;
}

/***********************************************************************
 * Procedure: SimulaterPrintf
 * Purpose:  sends a user message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterPrintf(Simulater *self, char *format, ...)
{
  va_list ap;
  int okay;

  va_start(ap, format);
  okay = SimulaterVPrintf(self, format, ap);
  va_end(ap);

  return okay;
}

/***********************************************************************
 * Procedure: SimulaterVPrintf
 * Purpose:  sends a user message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterVPrintf(Simulater *self, char *format, va_list ap)
{
  RequestPrint request;
  RespondPrint respond;
#if FALSE
  SE_XINT64 stamp;
#endif
  SE_XINT32 i, okay;

  /* prepare request */
  request.agent  = self->agent.ident;

#if FALSE
  if ((okay = SE_XClockRead(&self->container->timer, &stamp)) != SUCCESS)
  {
    DEBUGF(("SimulaterTimerRead failed [%X]\n", okay));
    return okay;
  }

  request.lo32 = (SE_XUINT32)((stamp      ) & 0XFFFFFFFF);
  request.hi32 = (SE_XUINT32)((stamp >> 32) & 0XFFFFFFFF);
#endif

  memset(request.tail, 0, MESSAGE_TAIL_LIMIT);
#ifdef WIN32
  (void) _vsnprintf(request.tail, MESSAGE_TAIL_LIMIT - 1, format, ap);
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(HPUX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  (void) vsnprintf(request.tail, MESSAGE_TAIL_LIMIT - 1, format, ap);
#endif
#if defined(AIX)
  if ( vsprintf(request.tail, format, ap) > (MESSAGE_TAIL_LIMIT-1)) {
    DEBUGF(("ERROR - BUFFER OVERFLOW IN SIMULATER VPrintf()\n"));
  }//end if
#endif
    
  i = strlen(request.tail);

  if (i > 0)
  {
      request.size = i + 1;
  }
  else
  {
      request.size = 0;
  }

  if ((okay = SimulaterIssueRequestPrint(self, &request)) != SUCCESS)
  {
    DEBUGF(("SimulaterIssueRequestPrint failed [%X]\n", okay));
    return okay;
  }

  if ((okay = SimulaterAcceptRespondPrint(self, &respond)) != SUCCESS)
  {
    DEBUGF(("SimulaterAcceptRespondPrint failed [%X]\n", okay));
    return okay;
  }

  /* handle response */
  if (respond.status != SUCCESS)
  {
    DEBUGF(("SimulaterPrint respond not success [%X]\n", respond.status));
    return respond.status;
  }

  /* completed */
  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterSymbol
 * Purpose:  Returns type (string) and value of symbol
 *           WARNING: breaks message interaction model
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterSymbol(Simulater *self, SE_INT identifier, SE_REFERENCE *value)
{
  int okay;

  if ((okay = ProgramSymbolsSymbolString(&self->container->program, identifier, value)) != SUCCESS)
  {
    DEBUGF(("ProgramSymbolsSymbolString failed [%X]\n", okay));
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterConstant
 * Purpose:  Returns type and value of constant
 *           WARNING: breaks message interaction model
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterConstant(Simulater *self, SE_INT identifier, SE_REFERENCE *value)
{
  int okay;

  if ((okay = ProgramConstantsConstantValue(&self->container->program, identifier, value)) != SUCCESS)
  {
    DEBUGF(("ProgramConstantsConstantValue failed [%X]\n", okay));
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterManifest
 * Purpose:  Returns type and value of manifest
 *           WARNING: breaks message interaction model
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterManifest(Simulater *self, SE_INT identifier, SE_REFERENCE *value)
{
  if ((identifier < 0) || (! (identifier < self->container->n_manifest)))
  {
    return SE_ERROR_SIMULATER_NOSUCH_MANIFEST;
  }

  value->type = self->container->manifests[identifier].type;
  value->pvalue = &self->container->manifests[identifier].ident;

  return SUCCESS;
}


/***********************************************************************
 * Function: SimulaterProcedure
 * Purpose:  call an (external) program procedure
 *           WARNING: breaks message interaction model
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterProcedure(Simulater *self, SE_INT procedure, SE_INT nargument, SE_REFERENCE *arguments, SE_INT *returns)
{

  /* check procedure number */
  if ((! (procedure < 0)) && (procedure < self->container->n_procedure))
  {
    /* valid procedure number, lookup component number */
    int component = self->container->procedures[procedure].component;

    switch (self->container->components[component].flags & PROGRAM_COMPONENT_TYPE_BITS)
    {
      case PROGRAM_COMPONENT_NATIVE:
      {
        /* native component */
	    *returns = NativeProcedureExecute(&self->xif, &self->container->procedures[procedure].data.native, nargument, arguments);
	  }
	  break;
      case PROGRAM_COMPONENT_VIRTUAL:
      {
        /* native component */
	    *returns = VirtualProcedureExecute(&self->jvt, &self->xif, &self->container->procedures[procedure].data.virtual, nargument, arguments);
      }
      break;
      default:
	  {
	    *returns = SE_ERROR_SIMULATER_INVALID_PROCEDURE;
	  }
    }

    if (*returns != SUCCESS)
    {
      if ((*returns & 0X80000000) != 0X80000000)
      {
	    *returns = *returns | ((0X80000000) | ((self->container->procedures[procedure].component & 0X7F) << 24));
      }
    }
  }
  else
  {
    *returns = SE_ERROR_SIMULATER_INVALID_PROCEDURE;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterTimerRead
 * Purpose:  read simulater timer, ie container timer
 *           WARNING: breaks message interaction model
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterTimerRead(Simulater *self, SE_LONG *ticks)
{
  return SE_XClockRead(&self->container->timer, ticks);
}

/***********************************************************************
 * Function: SimulaterTimerWait
 * Purpose:  wait simulater timer, ie container timer
 *           WARNING: breaks message interaction model
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterTimerWait(Simulater *self, SE_LONG until)
{
  return SE_XClockWait(&self->container->timer, until);
}

/***********************************************************************
 * Function: SimulaterIPAddrFromPool
 * Purpose:  fetch ipaddr for this simulater from the ipaddr pool
 *           WARNING: breaks message interaction model, big time
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

extern int SimulaterIPAddrFromPool(Simulater *self, SE_INT *ipaddr)
{
    SE_XIPAddrPool *ipaddrs = &self->container->ipaddrs;

    if (SE_XIPADDRPOOL_NADDR(ipaddrs) > 0)
    {
        int index;
    
        /* compute index among all simulater on the local machine */
        index = self->ident + (self->container->ident * self->container->running);

        /* remaindered by the number of ipaddr in the local pool */
        index = index % SE_XIPADDRPOOL_NADDR(ipaddrs);

        *ipaddr = SE_XIPADDRPOOL_ADDRI(ipaddrs, index);
    }
    else
    {
        *ipaddr = 0;
    }

    return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterRandomInitialise
 * Purpose:  initialise random number generator
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterRandomInitialise(Simulater *self)
{
  int okay, tid, seed;

  if ((okay = SE_XThreadGetIdentifier(&tid)) != SUCCESS)
  {
    DEBUGF(("ThreadGetIdentifier failed [%X]\n", okay));
    return okay;
  }

  seed = tid;

  SE_XRandomSeed(seed);

  return SUCCESS;

}

/***********************************************************************
 * Function: SimulaterRandomUniform
 * Purpose:  generate random number from standard uniform
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterRandomUniform(Simulater *self, double *x)
{
  *x = SE_XRandomUniform();

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterRandomNormal
 * Purpose:  generate random number from standard normal
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterRandomNormal(Simulater *self, double *x)
{
  *x = SE_XRandomNormal();

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterRandomFinalise
 * Purpose:  finalise random number generator
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterRandomFinalise(Simulater *self)
{
  return SUCCESS;
}


/***********************************************************************
 * Function: SimulaterMemoryAlloc
 * Purpose:  could be thread safe memory allocator
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterMemoryAlloc(Simulater *self, SE_INT n, SE_OPAQUE *p)
{
  int okay;

  if ((okay = SE_XMemoryAlloc(n, p)) != SUCCESS)
  {
    return SE_ERROR_SIMULATER_EXHAUSTED_MEMORY;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterMemoryFree
 * Purpose:  could be thread safe memory deallocator
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterMemoryFree(Simulater *self, SE_OPAQUE *p)
{ 
  int okay;

  if ((okay = SE_XMemoryFree(p)) != SUCCESS)
  {
      return SE_ERROR_SIMULATER_MEMORY_CORRUPT;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: SimulaterFinder
 * Purpose:  find identifier of program object by type and name
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int SimulaterFinder(Simulater *self, SE_INT type, char *name, SE_INT *identifier)
{
    switch (type)
    {
    case SE_FINDER_SYMBOL:
        return ProgramFindSymbol(&self->container->program, name, identifier);
    case SE_FINDER_CONSTANT:
        return ProgramFindConstant(&self->container->program, name, identifier);
    case SE_FINDER_MANIFEST:
        return ProgramFindManifest(&self->container->program, name, identifier);
    case SE_FINDER_COMPONENT:
        return ProgramFindComponent(&self->container->program, name, identifier);
    case SE_FINDER_PROCEDURE:
        return ProgramFindProcedure(&self->container->program, name, identifier);
    }

    return SE_ERROR_SIMULATER_INVALID_OBJECT_TYPE;
}

/***********************************************************************
 * EOF
 ***********************************************************************/

