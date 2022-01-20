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

#define PROGRAM_LIMIT (64 * 1024)

int UserfaceFunction(Engine *engine, int argc, char *argv[])
{
  Userface self;
  int okay;

  if ((okay = UserfaceInitialise(&self, argc, argv)) != SUCCESS)
  {
    SE_XLoggerPrintf("UserfaceInitialise failed [%d]", okay);
    return EXIT_FAILURE;
  }

  if ((okay = UserfaceExecute(&self)) != SUCCESS)
  {
    SE_XLoggerPrintf("UserfaceExecute failed [%d]", okay);
    return EXIT_FAILURE;
  }

  if ((okay = UserfaceFinalise(&self)) != SUCCESS)
  {
    SE_XLoggerPrintf("UserfaceFinalise failed [%d]", okay);
    return EXIT_FAILURE;
  }

  return EXIT_SUCCESS;
}

int UserfaceInitialise(Userface *self, int argc, char *argv[])
{
  int okay;

  /*----------------------------------------
   * arguments
   *----------------------------------------*/

  if (argc < (1 + 3))
  {
    SE_XLoggerPrintf("Incorrect number of arguments to userface [%d]", argc);
    return FAILURE;
  }

  self->host = argv[1];
  self->kind = argv[2];
  self->port = argv[3];

  /*----------------------------------------
   * initialise
   *----------------------------------------*/

  if ((okay = SE_XChannelStartup()) != SUCCESS)
  {
    SE_XLoggerPrintf("ChannelStartup failed [%d]", okay);
    return okay;
  }


  if ((okay = ListenerCreate(self->kind, self->port, self->host, "controller major", "null", "null", &self->channel)) != SUCCESS)
  {
    SE_XLoggerPrintf("ListenerCreate failed [%d]", okay);
    return okay;
  }

  return SUCCESS;
}

int UserfaceExecute(Userface *self)
{
  char text[SE_XSTRING_ALLOC];
  int okay;

  for (;;)
  {
    memset(text, 0, SE_XSTRING_ALLOC);
    fprintf(stdout, "$"); fflush(stdout);
    fscanf(stdin, "%s", text);

    if (strcmp(text, "null") == 0)
    {
      break;
    }

    if ((okay = UserfaceInitialiseProgram(self, text)) != SUCCESS)
    {
      SE_XLoggerPrintf("UserfaceInitialiseProgram failed [%d]", okay);
      return okay;
    }

    if ((okay = UserfaceExecuteProgram(self)) != SUCCESS)
    {
      SE_XLoggerPrintf("UserfaceExecuteProgram failed [%d]", okay);
      return okay;
    }

    if ((okay = UserfaceFinaliseProgram(self, text)) != SUCCESS)
    {
      SE_XLoggerPrintf("UserfaceFinaliseProgram failed [%d]", okay);
      return okay;
    }
  }

  return SUCCESS;
}

int UserfaceFinalise(Userface *self)
{
  int okay;
  SE_INT tag;

  SE_XLoggerPrintf("Send (null) Request");

  tag = 0;

  SE_XLoggerPrintf("Request tag %08X", tag);

  if ((okay = SE_XChannelSend(&self->channel, &tag, sizeof(SE_INT))) != SUCCESS)
  {
    SE_XLoggerPrintf("ChannelSend failed [%d]", okay);
    return okay;
  }

  SE_XLoggerPrintf("Recv (null) Response");

  if ((okay = SE_XChannelRecv(&self->channel, &tag, sizeof(SE_INT))) != SUCCESS)
  {
    SE_XLoggerPrintf("ChannelRecv failed [%d]", okay);
    return okay;
  }

  if (tag != SUCCESS)
  {
    SE_XLoggerPrintf("Error (null) Response [%d]", tag);
    return tag;
  }

  /*----------------------------------------
   * finalise
   *----------------------------------------*/

  if ((okay = SE_XChannelDisconnect(&self->channel)) != SUCCESS)
  {
    SE_XLoggerPrintf("ChannelDisconnect failed [%d]", okay);
    return okay;
  }

  if ((okay = SE_XChannelDelete(&self->channel)) != SUCCESS)
  {
    SE_XLoggerPrintf("ChannelDelete failed [%d]", okay);
    return okay;
  }

  if ((okay = SE_XChannelCleanup()) != SUCCESS)
  {
    SE_XLoggerPrintf("ChannelCleanup failed [%d]", okay);
    return okay;
  }

  return SUCCESS;
}


int UserfaceInitialiseProgram(Userface *self, char *program)
{
  FILE *f;
  SE_INT tag;
  SE_INT size;
  SE_BYTE data[PROGRAM_LIMIT];
  char file[1024];
  int okay;

  /*----------------------------------------
   * read program
   *----------------------------------------*/

  sprintf(file, "%s.sep", program);

  if ((f = fopen(file, "rb")) == (FILE *)NULL)
  {
    SE_XLoggerPrintf("Cannot open %s", file);
    return FAILURE;
  }

  fseek(f, 0L, SEEK_END);
  size = ftell(f);
  fseek(f, 0L, SEEK_SET);

  if (size > PROGRAM_LIMIT)
  {
    SE_XLoggerPrintf("Program overflow");
    return FAILURE;
  }

  if (fread(data, 1, size, f) != (unsigned) size)
  {
    SE_XLoggerPrintf("Cannot read %s", file);
    return FAILURE;
  }

  fclose(f);

  /*----------------------------------------
   * send request
   *----------------------------------------*/

  SE_XLoggerPrintf("Send Request");

  tag = 1;

  SE_XLoggerPrintf("Request tag %08X", tag);

  if ((okay = SE_XChannelSend(&self->channel, &tag, sizeof(SE_INT))) != SUCCESS)
  {
    SE_XLoggerPrintf("ChannelSend failed [%d]", okay);
    return okay;
  }

  SE_XLoggerPrintf("Request size %d", size);

  if ((okay = SE_XChannelSend(&self->channel, &size, sizeof(SE_INT))) != SUCCESS)
  {
    SE_XLoggerPrintf("ChannelSend failed [%d]", okay);
    return okay;
  }

  if ((okay = SE_XChannelSend(&self->channel, data, size)) != SUCCESS)
  {
    SE_XLoggerPrintf("ChannelSend failed [%d]", okay);
    return okay;
  }

  /*----------------------------------------
   * recv respond
   *----------------------------------------*/

  SE_XLoggerPrintf("Recv Respond");

  if ((okay = SE_XChannelRecv(&self->channel, &tag, sizeof(SE_INT))) != SUCCESS)
  {
    SE_XLoggerPrintf("ChannelRecv failed [%d]", okay);
    return okay;
  }
    
  SE_XLoggerPrintf("Respond tag 0X%08X", tag);

  if (tag != SUCCESS)
  {
    return tag;
  }


  /*----------------------------------------
   * init aggr
   *----------------------------------------*/

  self->aggr.hdr.len = 0;

  return SUCCESS;
}

int UserfaceExecuteProgram(Userface *self)
{
  Message m;
  int okay;
  int start, exits, root;

  start = -2;
  exits = -2;
  root = -1;
  
  for (;;)
  {
    /*----------------------------------------
     * issue start program if needed
     *----------------------------------------*/

    if (start == -2)
    {
      SE_XLoggerPrintf("SEND REQUEST PROGRAM START");
      m.head.type  = MESSAGE_REQUEST_PROGRAM_START;
      m.head.len   = sizeof(RequestProgramStart);
      m.head.ident = IDENT_NULL;

      m.pad1 = IDENT_NULL;

      if ((okay = MessageSend(&self->channel, &m)) != SUCCESS)
      {
	      SE_XLoggerPrintf("MessageSend failed [%d]", okay);
	      return okay;
      }

      start++;
      goto finish;
    }

    /*----------------------------------------
     * issue exits program if needed
     *----------------------------------------*/

    if (exits == -1)
    {
      SE_XLoggerPrintf("SEND REQUEST PROGRAM EXITS");

      m.head.type  = MESSAGE_REQUEST_PROGRAM_EXITS;
      m.head.len   = sizeof(RequestProgramExits);
      m.head.ident = IDENT_NULL;

      m.pad1 = IDENT_NULL;

      if ((okay = MessageSend(&self->channel, &m)) != SUCCESS)
      {
	      SE_XLoggerPrintf("MessageSend failed [%d]", okay);
	      return okay;
      }

      exits++;
      goto finish;
    }

    /*----------------------------------------
     * accept message
     *----------------------------------------*/


    if (self->aggr.hdr.len == 0)
    {
        if ((okay = SE_XChannelRecv(&self->channel, &m, MESSAGE_BYTE_MINIM)) != SUCCESS)
        {
            DEBUGF(("ChannelRecv failed [%d]\n", okay));
            return okay;
        }

        MessageToNative(&m);

        if (m.head.type != 0XFFFF)
        {
            if ((okay = SE_XChannelRecv(&self->channel, m.tail, (m.head.len - MESSAGE_BYTE_MINIM))) != SUCCESS)
            {
                DEBUGF(("ChannelRecv failed [%d]\n", okay));
                return okay;
            }
        }
        else
        {
            memcpy(&self->aggr, &m, MESSAGE_BYTE_MINIM);

            if (self->aggr.hdr.len > MESSAGE_BODY_LIMIT)
            {
                if ((okay = SE_XChannelRecv(&self->channel, &self->aggr.buf[MESSAGE_BODY_LIMIT], (self->aggr.hdr.len - MESSAGE_BODY_LIMIT))) != SUCCESS)
                {
                    DEBUGF(("ChannelRecv failed [%d]\n", okay));
                    return okay;
                }
            }

            self->aggr.pos = 0;
        }
    }

    if (self->aggr.hdr.len != 0)
    {
        (void) MessageCopy(&m, (Message *)&self->aggr.buf[self->aggr.pos]);

        self->aggr.pos = self->aggr.pos + m.head.len;
        
        if (! (self->aggr.pos < self->aggr.hdr.len))
        {
            self->aggr.hdr.len = 0;
        }
    }

    /*----------------------------------------
     * handle message
     *----------------------------------------*/

    switch (m.head.type)
    {
    case MESSAGE_CONTROL_FAILED:
    {
      SE_XLoggerPrintf("FAILED cause %08X \"%s\"", m.pad1, m.tail);
      return FAILURE;
      break;
    }
    case MESSAGE_CONTROL_FINISH:
    {
      SE_XLoggerPrintf("FINISH");
      break;
    }
    case MESSAGE_REQUEST:
    {
      SE_XLoggerPrintf("REQUEST");
      break;
    }
    case MESSAGE_RESPOND:
    {
      SE_XLoggerPrintf("RESPOND");
      break;
    }
    case MESSAGE_REQUEST_AGENT_EXIT:
    {
      SE_XLoggerPrintf("AGENT EXIT");
      break;
    }
    case MESSAGE_RESPOND_AGENT_EXIT:
    {
      SE_XLoggerPrintf("RESPOND AGENT EXIT");
      break;
    }
    case MESSAGE_REQUEST_AGENT_SPAWN:
    {
      SE_XLoggerPrintf("REQUEST AGENT SPAWN");
      break;
    }
    case MESSAGE_RESPOND_AGENT_SPAWN:
    {
      SE_XLoggerPrintf("RESPOND AGENT SPAWN");
      break;
    }
    case MESSAGE_REQUEST_AGENT_AWAIT:
    {
      SE_XLoggerPrintf("REQUEST AGENT AWAIT");
      break;
    }
    case MESSAGE_RESPOND_AGENT_AWAIT:
    {
      SE_XLoggerPrintf("RESPOND AGENT AWAIT");
      break;
    }
    case MESSAGE_REQUEST_VARIABLE_CREATE:
    {
      SE_XLoggerPrintf("REQUEST VARIABLE CREATE");
      break;
    }
    case MESSAGE_RESPOND_VARIABLE_CREATE:
    {
      SE_XLoggerPrintf("RESPOND VARIABLE CREATE");
      break;
    }
    case MESSAGE_REQUEST_VARIABLE_ATTACH:
    {
      SE_XLoggerPrintf("REQUEST VARIABLE ATTACH");
      break;
    }
    case MESSAGE_RESPOND_VARIABLE_ATTACH:
    {
      RespondVariableAttach *p = (RespondVariableAttach *)&m;

      SE_XLoggerPrintf("RESPOND VARIABLE ATTACH");
      SE_XLoggerPrintf("STATUS %d", p->status);
      break;
    }
    case MESSAGE_REQUEST_VARIABLE_DETACH:
    {
      SE_XLoggerPrintf("REQUEST VARIABLE DETACH");
      break;
    }
    case MESSAGE_RESPOND_VARIABLE_DETACH:
    {
      SE_XLoggerPrintf("RESPOND VARIABLE DETACH");
      break;
    }
    case MESSAGE_REQUEST_VARIABLE_DELETE:
    {
      SE_XLoggerPrintf("REQUEST VARIABLE DELETE");
      break;
    }
    case MESSAGE_RESPOND_VARIABLE_DELETE:
    {
      SE_XLoggerPrintf("RESPOND VARIABLE DELETE");
      break;
    }
    case MESSAGE_REQUEST_VARIABLE_FETCH:
    {
      SE_XLoggerPrintf("REQUEST VARIABLE FETCH");
      break;
    }
    case MESSAGE_REQUEST_SEMAPHORE_FETCH:
    {
      SE_XLoggerPrintf("REQUEST SEMAPHORE FETCH");
      break;
    }
    case MESSAGE_RESPOND_VARIABLE_FETCH:
    {
      SE_XLoggerPrintf("RESPOND VARIABLE FETCH");
      break;
    }
    case MESSAGE_RESPOND_SEMAPHORE_FETCH:
    {
      SE_XLoggerPrintf("RESPOND SEMAPHORE FETCH");
      break;
    }
    case MESSAGE_REQUEST_VARIABLE_STORE:
    {
      SE_XLoggerPrintf("REQUEST VARIABLE STORE");
      break;
    }
    case MESSAGE_REQUEST_SEMAPHORE_STORE:
    {
      SE_XLoggerPrintf("REQUEST SEMAPHORE STORE");
      break;
    }
    case MESSAGE_RESPOND_VARIABLE_STORE:
    {
      SE_XLoggerPrintf("RESPOND VARIABLE STORE");
      break;
    }
    case MESSAGE_REQUEST_SEMAPHORE_CREATE:
    {
      SE_XLoggerPrintf("REQUEST SEMAPHORE CREATE");
      break;
    }
    case MESSAGE_RESPOND_SEMAPHORE_CREATE:
    {
      SE_XLoggerPrintf("RESPOND SEMAPHORE CREATE");
      break;
    }
    case MESSAGE_REQUEST_SEMAPHORE_ATTACH:
    {
      SE_XLoggerPrintf("REQUEST SEMAPHORE ATTACH");
      break;
    }
    case MESSAGE_RESPOND_SEMAPHORE_ATTACH:
    {
      RespondSemaphoreAttach *p = (RespondSemaphoreAttach *)&m;
      SE_XLoggerPrintf("RESPOND SEMAPHORE ATTACH");
      SE_XLoggerPrintf("STATUS %d", p->status);
      break;
    }
    case MESSAGE_REQUEST_SEMAPHORE_DETACH:
    {
      SE_XLoggerPrintf("REQUEST SEMAPHORE DETACH");
      break;
    }
    case MESSAGE_RESPOND_SEMAPHORE_DETACH:
    {
      SE_XLoggerPrintf("RESPOND SEMAPHORE DETACH");
      break;
    }
    case MESSAGE_REQUEST_SEMAPHORE_DELETE:
    {
      SE_XLoggerPrintf("REQUEST SEMAPHORE DELETE");
      break;
    }
    case MESSAGE_RESPOND_SEMAPHORE_DELETE:
    {
      SE_XLoggerPrintf("RESPOND SEMAPHORE DELETE");
      break;
    }
    case MESSAGE_REQUEST_SEMAPHORE_SIGNAL:
    {
      SE_XLoggerPrintf("REQUEST SEMAPHORE SIGNAL");
      break;
    }
    case MESSAGE_RESPOND_SEMAPHORE_SIGNAL:
    {
      SE_XLoggerPrintf("RESPOND SEMAPHORE SIGNAL");
      break;
    }
    case MESSAGE_REQUEST_SEMAPHORE_WAIT:
    {
      SE_XLoggerPrintf("REQUEST SEMAPHORE WAIT");
      break;
    }
    case MESSAGE_RESPOND_SEMAPHORE_WAIT:
    {
      SE_XLoggerPrintf("RESPOND SEMAPHORE WAIT");
      break;
    }
    case MESSAGE_REQUEST_SPAWN_ATTACH:
    {
      SE_XLoggerPrintf("REQUEST SPAWN ATTACH");
      break;
    }
    case MESSAGE_RESPOND_SPAWN_ATTACH:
    {
      RespondSpawnAttach *p = (RespondSpawnAttach *)&m;
      SE_XLoggerPrintf("RESPOND SPAWN ATTACH");
      SE_XLoggerPrintf("STATUS %d", p->status);
      break;
    }
    case MESSAGE_REQUEST_SPAWN_DETACH:
    {
      SE_XLoggerPrintf("REQUEST SPAWN DETACH");
      break;
    }
    case MESSAGE_RESPOND_SPAWN_DETACH:
    {
      SE_XLoggerPrintf("RESPOND SPAWN DETACH");
      break;
    }
    case MESSAGE_REQUEST_AGENT_ATTACH:
    {
      RespondAgentAttach *p = (RespondAgentAttach *)&m;
      SE_XLoggerPrintf("REQUEST AGENT ATTACH");
      SE_XLoggerPrintf("STATUS %d", p->status);
      break;
    }
    case MESSAGE_RESPOND_AGENT_ATTACH:
    {
      SE_XLoggerPrintf("RESPOND AGENT ATTACH");
      break;
    }
    case MESSAGE_REQUEST_AGENT_DETACH:
    {
      SE_XLoggerPrintf("REQUEST AGENT DETACH");
      break;
    }
    case MESSAGE_RESPOND_AGENT_DETACH:
    {
      SE_XLoggerPrintf("RESPOND AGENT DETACH");
      break;
    }
    case MESSAGE_REQUEST_PROGRAM_START:
    {
      RespondProgramStart *p = (RespondProgramStart *)&m;

      SE_XLoggerPrintf("RESPOND PROGRAM START");

      if (p->status != SUCCESS)
      {
	SE_XLoggerPrintf("STATUS = FAILURE [%d]", p->status);
	return p->status;
      }

      start++;
      break;
    }
    case MESSAGE_RESPOND_PROGRAM_START:
    {
      RespondProgramStart *p = (RespondProgramStart *)&m;
      SE_XLoggerPrintf("RESPOND PROGRAM START");
      SE_XLoggerPrintf("STATUS %d", p->status);
      start++;
      break;
    }
    case MESSAGE_REQUEST_PROGRAM_ABORT:
    {
      SE_XLoggerPrintf("REQUEST PROGRAM ABORT");
      break;
    }
    case MESSAGE_RESPOND_PROGRAM_ABORT:
    {
      SE_XLoggerPrintf("RESPOND PROGRAM ABORT");
      break;
    }
    case MESSAGE_REQUEST_PROGRAM_SUSPEND:
    {
      SE_XLoggerPrintf("REQUEST PROGRAM SUSPEND");
      break;
    }
    case MESSAGE_RESPOND_PROGRAM_SUSPEND:
    {
      SE_XLoggerPrintf("RESPOND PROGRAM SUSPEND");
      break;
    }
    case MESSAGE_REQUEST_PROGRAM_CONTINUE:
    {
      SE_XLoggerPrintf("REQUEST PROGRAM CONTINUE");
      break;
    }
    case MESSAGE_RESPOND_PROGRAM_CONTINUE:
    {
      SE_XLoggerPrintf("RESPOND PROGRAM CONTINUE");
      break;
    }
    case MESSAGE_REQUEST_PROGRAM_EXITS:
    {
      SE_XLoggerPrintf("REQUEST PROGRAM EXITS");
      break;
    }
    case MESSAGE_RESPOND_PROGRAM_EXITS:
    {
      RespondProgramExits *p = (RespondProgramExits *)&m;

      SE_XLoggerPrintf("RESPOND PROGRAM EXITS");

      if (p->status != SUCCESS)
      {
	      SE_XLoggerPrintf("STATUS = FAILURE [%d]", p->status);
	      return p->status;
      }

      exits++;
      break;
    }
    case MESSAGE_CONTROL_VARIABLE_CREATE:
    {
      SE_XLoggerPrintf("CONTROL VARIABLE CREATE");
      break;
    }
    case MESSAGE_CONTROL_VARIABLE_DELETE:
    {
      SE_XLoggerPrintf("CONTROL VARIABLE DELETE");
      break;
    }
    case MESSAGE_NOTIFY_SPAWN_CREATE:
    {
      NotifySpawnCreate *p = (NotifySpawnCreate *)&m;

      SE_XLoggerPrintf("NOTIFY SPAWN CREATE");
      SE_XLoggerPrintf("IDENT  0X%08X", p->ident);
      SE_XLoggerPrintf("SYMBOL 0X%08X", p->symbol);
      SE_XLoggerPrintf("AGENT  0X%08X", p->agent);

      if (p->agent == IDENT_NULL)
      {
	      root = p->ident;
        start++;
      }

      break;
    }
    case MESSAGE_NOTIFY_SPAWN_DELETE:
    {
      NotifySpawnDelete *p = (NotifySpawnDelete *)&m;

      SE_XLoggerPrintf("NOTIFY SPAWN DELETE");
      SE_XLoggerPrintf("IDENT  0X%08X", p->ident);

      if (p->ident == (unsigned) root)
      {
	      /* root spawn */
	      exits++;
      }

      break;
    }
    case MESSAGE_NOTIFY_AGENT_START:
    {
      NotifyAgentStart *p = (NotifyAgentStart *)&m;

      SE_XLoggerPrintf("NOTIFY AGENT START");
      SE_XLoggerPrintf("IDENT  0X%08X", p->ident);
      SE_XLoggerPrintf("SYMBOL 0X%08X", p->symbol);
      SE_XLoggerPrintf("SPAWN  0X%08X", p->spawn);

      break;
    }
    case MESSAGE_NOTIFY_AGENT_EXITS:
    {
      NotifyAgentExits *p = (NotifyAgentExits *)&m;

      SE_XLoggerPrintf("NOTIFY AGENT EXITS");
      SE_XLoggerPrintf("IDENT  0X%08X", p->ident);

      break;
    }
    case MESSAGE_NOTIFY_VARIABLE_CREATE:
    {
      NotifyVariableCreate *p = (NotifyVariableCreate *)&m;
      SE_XLoggerPrintf("NOTIFY VARIABLE CREATE");
      SE_XLoggerPrintf("IDENT  0X%08X", p->ident);
      SE_XLoggerPrintf("SYMBOL 0X%08X", p->symbol);
      SE_XLoggerPrintf("AGENT  0X%08X", p->agent);

      break;
    }
    case MESSAGE_NOTIFY_VARIABLE_DELETE:
    {
      NotifyVariableDelete *p = (NotifyVariableDelete *)&m;
      SE_XLoggerPrintf("NOTIFY VARIABLE DELETE");
      SE_XLoggerPrintf("IDENT  0X%08X", p->ident);
      break;
    }
    case MESSAGE_NOTIFY_VARIABLE_UPDATE:
    {
      NotifyVariableUpdate *p = (NotifyVariableUpdate *)&m;
      SE_XLoggerPrintf("NOTIFY VARIABLE UPDATE");
      SE_XLoggerPrintf("IDENT  0X%08X", p->ident);

      switch (p->type)
      {
      case SE_UNDEF_T:
	SE_XLoggerPrintf("VALUE undef");
	break;
      case SE_BYTE_T:
	SE_XLoggerPrintf("VALUE byte %d", *((SE_BYTE *)p->tail));
	break;
      case SE_SHORT_T:
	SE_XLoggerPrintf("VALUE short %d", *((SE_SHORT *)p->tail));
	break;
      case SE_INT_T:
	SE_XLoggerPrintf("VALUE int %d", *((SE_INT *)p->tail));
	break;
      case SE_LONG_T:
	SE_XLoggerPrintf("VALUE long %"SE_XLONG_FMT"d", *((SE_LONG *)p->tail));
	break;
      case SE_FLOAT_T:
	SE_XLoggerPrintf("VALUE float %f", *((SE_FLOAT *)p->tail));
	break;
      case SE_DOUBLE_T:
	SE_XLoggerPrintf("VALUE double %lf", *((SE_DOUBLE *)p->tail));
	break;
      case SE_STRING_T:
	SE_XLoggerPrintf("VALUE string `%s`", ((char *)p->tail));
	break;
      default:
	SE_XLoggerPrintf("VALUE unknown");
	break;
      }
      break;
    }
    case MESSAGE_NOTIFY_SEMAPHORE_CREATE:
    {
      NotifySemaphoreCreate *p = (NotifySemaphoreCreate *)&m;
      SE_XLoggerPrintf("NOTIFY SEMAPHORE CREATE");
      SE_XLoggerPrintf("IDENT  0X%08X", p->ident);
      SE_XLoggerPrintf("SYMBOL 0X%08X", p->symbol);
      SE_XLoggerPrintf("AGENT  0X%08X", p->agent);

      break;
    }
    case MESSAGE_NOTIFY_SEMAPHORE_DELETE:
    {
      NotifySemaphoreDelete *p = (NotifySemaphoreDelete *)&m;
      SE_XLoggerPrintf("NOTIFY SEMAPHORE DELETE");
      SE_XLoggerPrintf("IDENT  0X%08X", p->ident);
      break;
    }
    case MESSAGE_NOTIFY_SEMAPHORE_UPDATE:
    {
      NotifySemaphoreUpdate *p = (NotifySemaphoreUpdate *)&m;
      SE_XLoggerPrintf("NOTIFY SEMAPHORE UDPATE");
      SE_XLoggerPrintf("IDENT  0X%08X", p->ident);
      break;
    }
    case MESSAGE_NOTIFY_USERDEFINED:
    {
#if TRUE
      NotifyUserdefined *p = (NotifyUserdefined *)&m;
      SE_XLoggerPrintf("NOTIFY USERDEFINED");
      SE_XLoggerPrintf("IDENT  0X%08X", p->ident);
      SE_XLoggerPrintf("STAMP  0X%016"SE_XLONG_FMT"X", p->ident);
      if (p->size > 0)
      {
          unsigned i, n, l = 0;
          char buf[SE_XSTRING_ALLOC], tmp[SE_XSTRING_ALLOC];

          memset(buf, 0, SE_XSTRING_ALLOC);
        
          (void) UnpkParameters(&n, p->tail, MESSAGE_TAIL_LIMIT, &l);

          for (i = 0; i < n; i++)
          {
              int type;
              void *data;

              (void) UnpkParameter(&type, &data, p->tail, MESSAGE_TAIL_LIMIT, &l);

            if (i > 0)
            {
                strcat(buf, ", ");
            }

            memset(tmp, 0, SE_XSTRING_ALLOC);

            switch (type)
            {
            case SE_BYTE_T:
                sprintf(tmp, "BYTE %d", *(SE_BYTE *)data);
                break;
            case SE_SHORT_T:
                sprintf(tmp, "SHORT %d", *(SE_SHORT *)data);
                break;
            case SE_INT_T:
                sprintf(tmp, "INT %d", *(SE_INT *)data);
                break;
            case SE_LONG_T:
                sprintf(tmp, "LONG %"SE_XLONG_FMT"d", *(SE_LONG *)data);
                break;
            case SE_FLOAT_T:
                sprintf(tmp, "FLOAT %f", *(SE_FLOAT *)data);
                break;
            case SE_DOUBLE_T:
                sprintf(tmp, "DOUBLE %f", *(SE_DOUBLE *)data);
                break;
            case SE_OPAQUE_T:
                sprintf(tmp, "OPAQUE %p", *(SE_POINTER *)data);
                break;
            case SE_STRING_T:
                sprintf(tmp, "STRING(%d) %s", (*(SE_STRING *)data).size, (*(SE_STRING *)data).data);
                break;
            case SE_AGENT_T:
                sprintf(tmp, "AGENT %08X", *(SE_AGENT *)data);
                break;
            case SE_SPAWN_T:
                sprintf(tmp, "SPAWN %08X", *(SE_SPAWN *)data);
                break;
            case SE_SEMAPHORE_T:
                sprintf(tmp, "SEMAPHORE %08X", *(SE_SEMAPHORE *)data);
                break;
            case SE_VARIABLE_T:
                sprintf(tmp, "VARIABLE %08X", *(SE_VARIABLE *)data);
                break;
            case SE_BLOCK_T:
                sprintf(tmp, "BLOCK(%d) ...", (*(SE_BLOCK *)data).size);
                break;
            default:
                sprintf(tmp, "UNKNOWN");
            }

            strcat(buf, tmp);
          }

          SE_XLoggerPrintf("[%s]", buf);
      }
#endif
      break;
    }
    default:
    {
      SE_XLoggerPrintf("UNKNOWN");
      SE_XLoggerPrintf("TYPE 0X%8X", m.head.type);
      SE_XLoggerPrintf("LEN    %d", m.head.len);
      SE_XLoggerPrintf("IDENT  %d", m.head.ident);
    }
    }

    /*----------------------------------------
     * finish ...
     *----------------------------------------*/
finish:

     if (start == 1)
     {
       if (exits == 1)
       {
         break;
       }
     }
  }

  /*----------------------------------------
   * issue finish
   *----------------------------------------*/
   SE_XLoggerPrintf("SEND FINISH");

  m.head.type  = MESSAGE_CONTROL_FINISH;
  m.head.len   = (MESSAGE_HEAD_LIMIT + MESSAGE_BODY_LIMIT);
  m.head.ident = IDENT_NULL;

  if ((okay = MessageSend(&self->channel, &m)) != SUCCESS)
  {
    SE_XLoggerPrintf("MessageSend failed [%d]", okay);
    return okay;
  }

  /*----------------------------------------
   * accept finish
   *----------------------------------------*/

  if ((okay = MessageRecv(&self->channel, &m)) != SUCCESS)
  {
    SE_XLoggerPrintf("MessageSend failed [%d]", okay);
    return okay;
  }

  if (m.head.type != MESSAGE_CONTROL_FINISH)
  {
    SE_XLoggerPrintf("Unexpected message at exits %d", m.head.type);
    return FAILURE;
  }

  return SUCCESS;
}

int UserfaceFinaliseProgram(Userface *self, char *profile)
{
  FILE *f;
  char file[1024];
  int okay;
  SE_XINT32 n, m;
  SE_XBYTE b[4096];

  sprintf(file, "%s.set", profile);

  if ((f = fopen(file, "wb")) == (FILE *)NULL)
  {
	  fprintf(stderr, "Cannot open %s\n", profile);
	  exit(1);
  }

  /*----------------------------------------
   * recv profile size
   *----------------------------------------*/

  if ((okay = SE_XChannelRecv(&self->channel, &n, sizeof(SE_XINT32))) != SUCCESS)
  {
    SE_XLoggerPrintf("ChannelRecv failed [%d]", okay);
    return FAILURE;
  }
  
  /*----------------------------------------
   * recv profile data
   *----------------------------------------*/

  while (n > 0)
  {
    m = n;

    if (m > 4096)
    {
      m = 4096;
    }

    if ((okay = SE_XChannelRecv(&self->channel, b, m)) != SUCCESS)
    {
      SE_XLoggerPrintf("ChannelRecv failed [%d]", okay);
      return FAILURE;
    }
  
	(void) fwrite(b, 1, m, f);

    n = n - m;
  }

  (void) fclose(f);

  return SUCCESS;
}


/***********************************************************************
 * EOF
 ***********************************************************************/
