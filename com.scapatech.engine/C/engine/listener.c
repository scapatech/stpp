/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of listener entity
 * Authors:   Ian Johns, Lyndon Clarke
 * Revisions: 1998/08/04 Ian Johns Implementation
 *            2000/02/14 Lyndon Clarke Rewrite service
 *
 ***********************************************************************/

#include "engine.h"

static void ListenerMain(int argc, char *argv[], void *state);
static void ListenerStop(void *state);
static void XListenerMain(void *p);

/***********************************************************************
 * Function: ListenerFunction
 * Purpose:  Proxy program entry of listener process
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ListenerFunction(Engine *engine, int argc, char **argv)
{
  Listener self;
  int okay;

  self.engine = engine;

  if (argc > 1)
  {
    okay = ListenerConsole(&self, argc, argv);
  }
  else
  {
    okay = ListenerService(&self, argv[0]);
  }

  return okay;
}

/***********************************************************************
 * Function: InstallerFunction
 * Purpose:  Proxy program entry of (listener) installer process
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int InstallerFunction(Engine *engine, int argc, char **argv)
{
  Listener self;
  int      okay;

  char *lsnr;
  char *username;
  char *password;

  self.state  = LISTENER_CONSOLE;
  self.engine = engine;

  if (argc != (1 + 3))
  {
    SE_XLoggerPrintf("Usage: %s lsnr username password\n", argv[0]);
    return SE_ERROR_LISTENER_UNKNOWN;
  }

  lsnr = argv[1];

  username = argv[2];
  password = argv[3];

  if ((okay = SE_XServiceInstall("ScapaListener", "Scapa Listener", username, password, lsnr)) != SUCCESS)
  {
    SE_XLoggerPrintf("SE_XServiceInstall failed [%X]\n", okay);
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: RemoverFunction
 * Purpose:  Proxy program entry of (listener) remover process
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int RemoverFunction(Engine *engine, int argc, char **argv)
{
  Listener self;
  int      okay;

  self.state  = LISTENER_CONSOLE;
  self.engine = engine;

  if (argc != (1 + 0))
  {
    SE_XLoggerPrintf("Usage: %s\n", argv[0]);
    return SE_ERROR_LISTENER_UNKNOWN;
  }

  if ((okay = SE_XServiceRemove("ScapaListener")) != SUCCESS)
  {
    SE_XLoggerPrintf("SE_XServiceRemove failed [%X]\n", okay);
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ListenerConsole
 * Purpose:  listener as console
 * Parameters: <list of types, names, and short semantics>
 * Returns: void
 ***********************************************************************/

extern int ListenerConsole(Listener *self, int argc, char *argv[])
{
    char  *lsnr;
    int   p_argc;
    char *p_argv[3];

    self->state = LISTENER_CONSOLE;

    if (argc != (1 + 1))
    {
      SE_XLoggerPrintf("Usage: %s lsnr\n", argv[0]);
      return SE_ERROR_LISTENER_UNKNOWN;
    }

    lsnr = argv[1];

    p_argv[0] = "ScapaListener";
    p_argv[1] = lsnr;
    p_argv[2] = NULL;

    p_argc = 1 + 1;

    ListenerMain(p_argc, p_argv, (void *)self);

    return SUCCESS;
}

/***********************************************************************
 * Function: ListenerService
 * Purpose:  listener as service
 * Parameters: <list of types, names, and short semantics>
 * Returns: void
 ***********************************************************************/

extern int ListenerService(Listener *self, char *name)
{
  int okay;

  self->state = LISTENER_SERVICE;

  if ((okay = SE_XServiceInitialise(ListenerMain, ListenerStop, (void *)self)) != SUCCESS)
  {
    SE_XServiceLogger("ServiceInitialise failed", okay);
    return okay;
  }

  if ((okay = SE_XServiceExecute()) != SUCCESS)
  {
    SE_XServiceLogger("ServiceExecute failed", okay);
    return okay;
  }

  if ((okay = SE_XServiceFinalise()) != SUCCESS)
  {
    SE_XServiceLogger("ServiceFinalise failed", okay);
    return okay;
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: ListenerMain
 * Purpose:  main function of listener as either service or console
 * Parameters: <list of types, names, and short semantics>
 * Returns: void
 ***********************************************************************/

static void ListenerMain(int argc, char **argv, void *state)
{
  Listener *self = (Listener *)state;
  char *lsnr;
  int   okay;

  /*----------------------------------------
   * starting
   *----------------------------------------*/

 /* starting: */

  if (self->state & LISTENER_SERVICE)
  {
    if ((okay = SE_XServiceReporter(SE_XSERVICE_STARTING, 0, 5000)) != SUCCESS)
    {
      SE_XServiceLogger("Listener: Cannot report service starting", okay);
    }

    self->state = LISTENER_SERVICE_STARTING;
  }

  /*----------------------------------------
   * scan args
   *----------------------------------------*/

 /* scan_args: */

  if (self->state & LISTENER_SERVICE)
  {
    if ((okay = SE_XServiceReporter(SE_XSERVICE_STARTING, 0, 5000)) != SUCCESS)
    {
      SE_XServiceLogger("Listener: Cannot report service starting", okay);
    }
  }

  if (argc != (1 + 1))
  {
    DEBUGF(("Invalid arguments %for listener\n"));

    if (self->state & LISTENER_SERVICE)
    {
      SE_XServiceLogger("Listener: Invalid arguments for listener service\n", 0);
    }

    goto stopped;
  }

  lsnr = argv[1];

  /*----------------------------------------
   * scan lsnr specification
   *----------------------------------------*/

 /* scan_lsnr: */

  if (self->state & LISTENER_SERVICE)
  {
    if ((okay = SE_XServiceReporter(SE_XSERVICE_STARTING, 0, 5000)) != SUCCESS)
    {
      SE_XServiceLogger("Listener: Cannot report service starting", okay);
    }
  }

  /* defaults are sock enabled, pipe disabled, default port */

  sprintf(self->portname_remote, "%d", LISTENER_PORT_DEFAULT);
  sprintf(self->portname_local, "%d",  atoi(self->portname_remote) + 1);
  self->sock.enabled = TRUE;
  self->pipe.enabled = FALSE;

  /* literal "null" means defaults else scan string */

  if (strcasecmp(lsnr, "null") != 0)
  {
    char     *token = NULL;
    SE_XBOOL pipe = FALSE;
    SE_XBOOL sock = FALSE;
    SE_XBOOL port = FALSE;

    for (token = strtok(lsnr, ","); token != (char *)NULL; token = strtok(NULL, ","))
    {
      if ((strcasecmp(token, "sock") == 0) || (strcasecmp(token, "nosock") == 0))
      {
	/* sock enable or disable */

	if (sock)
	{
	  DEBUGF(("Listener: Repeated element (sock) in specification"));

	  if (self->state & LISTENER_SERVICE)
	  {
	    SE_XServiceLogger("Listener: Repeated element (sock) in specification", 0);
	  }

	  goto stopped;
	}

	if (strcasecmp(token, "sock") == 0)
	{
	  self->sock.enabled = TRUE;
	}
	else
	{
	  self->sock.enabled = FALSE;
	}

	sock = TRUE;
      }
      else
      if ((strcasecmp(token, "pipe") == 0) || (strcasecmp(token, "nopipe") == 0))
      {
	/* pipe enable or disable */

	if (pipe)
	{
	  DEBUGF(("Listener: Repeated element (pipe) in specification"));

	  if (self->state & LISTENER_SERVICE)
	  {
	    SE_XServiceLogger("Listener: Repeated element (pipe) in specification", 0);
	  }

	  goto stopped;
	}

	if (strcasecmp(token, "pipe") == 0)
	{
	  self->pipe.enabled = TRUE;
	}
	else
	{
	  self->pipe.enabled = FALSE;
	}

	pipe = TRUE;
      }
      else
      if ((strcasecmp(token, "null") == 0) || (atoi(token) > 0))
      {
	/* literal "null" means default else positive definite */

	if (port)
	{
	  DEBUGF(("Listener: Repeated element (port) in specification"));

	  if (self->state & LISTENER_SERVICE)
	  {
	    SE_XServiceLogger("Listener: Repeated element (port) in specification", 0);
	  }

	  goto stopped;
	}

	if (strcasecmp(token, "null") == 0)
	{
	  sprintf(self->portname_remote, "%d", LISTENER_PORT_DEFAULT);
	}
	else
	{
	  sprintf(self->portname_remote, "%d", atoi(token));
	}

	sprintf(self->portname_local, "%d",  atoi(self->portname_remote) + 1);

	port = TRUE;
      }
      else
      {
	DEBUGF(("Listener: Unrecognised element in specification"));

	if (self->state & LISTENER_SERVICE)
	{
	  SE_XServiceLogger("Listener: Unrecognised element in specification", 0);
	}

	goto stopped;
      }
    }
  }


  DEBUGF(("Listener: sock %d pipe %d port %s", self->sock.enabled, self->pipe.enabled, self->portname_remote));

  /*----------------------------------------
   * startup channels
   *----------------------------------------*/

 /* startup_channels: */

  if (self->state & LISTENER_SERVICE)
  {
    if ((okay = SE_XServiceReporter(SE_XSERVICE_STARTING, 0, 5000)) != SUCCESS)
    {
      SE_XServiceLogger("Listener: Cannot report service starting", okay);
    }
  }

  if ((okay = SE_XChannelStartup()) != SUCCESS)
  {
    DEBUGF(("ChannelStartup failed [%X]\n", okay));

    if (self->state & LISTENER_SERVICE)
    {
      SE_XServiceLogger("Listener: Cannot startup channel interface\n", okay);
    }

    goto stopped;
  }

  /*----------------------------------------
   * perhaps create pipe remote 
   *----------------------------------------*/

  if (self->pipe.enabled)
  {
    if (self->state & LISTENER_SERVICE)
    {
      if ((okay = SE_XServiceReporter(SE_XSERVICE_STARTING, 0, 5000)) != SUCCESS)
      {
	SE_XServiceLogger("Listener: Cannot report service starting", okay);
      }
    }

    self->pipe.kind = "pipe";

    if ((okay = SE_XChannelCreate(NULL, self->portname_remote, self->pipe.kind, &self->pipe.remote)) != SUCCESS)
    {
      DEBUGF(("ChannelCreate (pipe) failed [%X]\n", okay));

      if (self->state & LISTENER_SERVICE)
      {
	    SE_XServiceLogger("Listener: Cannot create listener channel (pipe)\n", okay);
      }

      goto cleanup_channels;
    }
  }

  /*----------------------------------------
   * perhaps create sock remote 
   *----------------------------------------*/

  if (self->sock.enabled)
  {
    if (self->state & LISTENER_SERVICE)
    {
      if ((okay = SE_XServiceReporter(SE_XSERVICE_STARTING, 0, 5000)) != SUCCESS)
      {
    	SE_XServiceLogger("Listener: Cannot report service starting", okay);
      }
    }

    self->sock.kind = "sock";

    if ((okay = SE_XChannelCreate(NULL, self->portname_remote, self->sock.kind, &self->sock.remote)) != SUCCESS)
    {
      DEBUGF(("ChannelCreate (sock) failed [%X]\n", okay));

      if (self->state & LISTENER_SERVICE)
      {
	SE_XServiceLogger("Listener: Cannot create listener channel (sock)\n", okay);
      }

      goto delete_pipe;
    }
  }

  /*----------------------------------------
   * create local
   *----------------------------------------*/

  if (self->state & LISTENER_SERVICE)
  {
    if ((okay = SE_XServiceReporter(SE_XSERVICE_STARTING, 0, 5000)) != SUCCESS)
    {
      SE_XServiceLogger("Listener: Cannot report service starting", okay);
    }
  }

  if ((okay = SE_XChannelCreate(NULL, self->portname_local, NULL, &self->local)) != SUCCESS)
  {
    DEBUGF(("listener: ChannelCreate (local) failed [%X]\n", okay));
    
    if (self->state & LISTENER_SERVICE)
    {
      SE_XServiceLogger("Listener: Cannot create channel (local)", okay);
    }

    goto delete_sock;
  }
      
  /*----------------------------------------
   * create kick
   *----------------------------------------*/

  if (self->state & LISTENER_SERVICE)
  {
    if ((okay = SE_XServiceReporter(SE_XSERVICE_STARTING, 0, 5000)) != SUCCESS)
    {
      SE_XServiceLogger("Listener: Cannot report service starting", okay);
    }
  }

  if ((okay = SE_XEventCreate(&self->kick)) != SUCCESS)
  {
    DEBUGF(("listener: EventCreate failed [%X]\n", okay));
    
    if (self->state & LISTENER_SERVICE)
    {
      SE_XServiceLogger("Listener: Cannot create kick event", okay);
    }

    goto delete_local;
  }

  /*----------------------------------------
   * create lock
   *----------------------------------------*/

  if (self->state & LISTENER_SERVICE)
  {
    if ((okay = SE_XServiceReporter(SE_XSERVICE_STARTING, 0, 5000)) != SUCCESS)
    {
      SE_XServiceLogger("Listener: Cannot report service starting", okay);
    }
  }

  if ((okay = SE_XMutexCreate(&self->lock)) != SUCCESS)
  {
    DEBUGF(("listener: MutexCreate failed [%X]\n", okay));
    
    if (self->state & LISTENER_SERVICE)
    {
      SE_XServiceLogger("Listener: Cannot create lock mutex", okay);
    }

    goto delete_kick;
  }

  /*----------------------------------------
   * perhaps create pipe thread
   *----------------------------------------*/

  if (self->pipe.enabled)
  {
    if (self->state & LISTENER_SERVICE)
    {
      if ((okay = SE_XServiceReporter(SE_XSERVICE_STARTING, 0, 5000)) != SUCCESS)
      {
	    SE_XServiceLogger("Listener: Cannot report service starting", okay);
      }
    }

    self->pipe.listener = self;
    self->pipe.state    = XLISTENER_STARTED;

    if ((okay = SE_XThreadCreate(XListenerMain, (void *)&self->pipe, &self->pipe.thread)) != SUCCESS)
    {
      DEBUGF(("ThreadCreate (pipe) failed [%X]\n", okay));

      if (self->state & LISTENER_SERVICE)
      {
	    SE_XServiceLogger("Listener: Cannot create thread (pipe)\n", okay);
      }

      goto delete_lock;
    }
  }

  /*----------------------------------------
   * perhaps create sock thread
   *----------------------------------------*/

  if (self->sock.enabled)
  {
    if (self->state & LISTENER_SERVICE)
    {
      if ((okay = SE_XServiceReporter(SE_XSERVICE_STARTING, 0, 5000)) != SUCCESS)
      {
	SE_XServiceLogger("Listener: Cannot report service starting", okay);
      }
    }

    self->sock.listener = self;
    self->sock.state    = XLISTENER_STARTED;

    if ((okay = SE_XThreadCreate(XListenerMain, (void *)&self->sock, &self->sock.thread)) != SUCCESS)
    {
      DEBUGF(("ThreadCreate (sock) failed [%X]\n", okay));

      if (self->state & LISTENER_SERVICE)
      {
	SE_XServiceLogger("Listener: Cannot create thread (sock)\n", okay);
      }

      goto delete_pipe_thread;
    }
  }

  /*----------------------------------------
   * started
   *----------------------------------------*/

 /* started: */

  SE_XServiceLogger("Listener: Started", 0);

  if (self->state & LISTENER_SERVICE)
  {
    if ((okay = SE_XServiceReporter(SE_XSERVICE_STARTED, 0, 0)) != SUCCESS)
    {
      SE_XServiceLogger("Listener: Cannot report service started", okay);
    }

    self->state = LISTENER_SERVICE_STARTED;
  }

  /*----------------------------------------
   * wait for kick
   *----------------------------------------*/

  if ((okay = SE_XEventWait(&self->kick)) != SUCCESS)
  {
      DEBUGF(("EventWait (kick) failed [%X]\n", okay));

      if (self->state & LISTENER_SERVICE)
      {
	SE_XServiceLogger("Listener: Cannot await kick event\n", okay);
      }

      goto delete_sock_thread;
  }

  /*----------------------------------------
   * stopping
   *----------------------------------------*/

 /* stopping: */

  if (self->state & LISTENER_SERVICE)
  {
    if ((okay = SE_XServiceReporter(SE_XSERVICE_STOPPING, 0, 5000)) != SUCCESS)
    {
      SE_XServiceLogger("Listener: Cannot report service stopping", okay);
    }

    self->state = LISTENER_SERVICE_STOPPING;
  }

  /*----------------------------------------
   * perhaps abort pipe thread
   *----------------------------------------*/

 delete_pipe_thread:

  if (self->pipe.enabled)
  {
    if (self->pipe.state == XLISTENER_STARTED)
    {
      if (self->state & LISTENER_SERVICE)
      {
	if ((okay = SE_XServiceReporter(SE_XSERVICE_STOPPING, 0, 5000)) != SUCCESS)
	{
	  SE_XServiceLogger("Listener: Cannot report service stopping", okay);
	}
      }

      if ((okay = SE_XThreadAbort(&self->pipe.thread)) != SUCCESS)
      {
	DEBUGF(("ThreadAbort (pipe) failed [%X]\n", okay));

	if (self->state & LISTENER_SERVICE)
	{
	  SE_XServiceLogger("Listener: Cannot abort thread (pipe)\n", okay);
	}

      }

      self->pipe.state = XLISTENER_ABORTED;
    }
  }

  /*----------------------------------------
   * perhaps await pipe thread
   *----------------------------------------*/

  if (self->pipe.enabled)
  {
    if (self->pipe.state == XLISTENER_STOPPED)
    {
      unsigned temp = 0;

      if (self->state & LISTENER_SERVICE)
      {
	if ((okay = SE_XServiceReporter(SE_XSERVICE_STOPPING, 0, 5000)) != SUCCESS)
	{
	  SE_XServiceLogger("Listener: Cannot report service stopping", okay);
	}
      }

      if ((okay = SE_XThreadWait(&self->pipe.thread, &temp)) != SUCCESS)
      {
	DEBUGF(("ThreadWait (pipe) failed [%X]\n", okay));

	if (self->state & LISTENER_SERVICE)
	{
	  SE_XServiceLogger("Listener: Cannot await thread (pipe)\n", okay);
	}
      }
    }
  }

  /*----------------------------------------
   * perhaps abort sock thread
   *----------------------------------------*/

 delete_sock_thread:

  if (self->sock.enabled)
  {
    if (self->sock.state == XLISTENER_STARTED)
    {
      if (self->state & LISTENER_SERVICE)
      {
	if ((okay = SE_XServiceReporter(SE_XSERVICE_STOPPING, 0, 5000)) != SUCCESS)
	{
	  SE_XServiceLogger("Listener: Cannot report service stopping", okay);
	}
      }

      if ((okay = SE_XThreadAbort(&self->sock.thread)) != SUCCESS)
      {
	DEBUGF(("ThreadAbort (sock) failed [%X]\n", okay));

	if (self->state & LISTENER_SERVICE)
	{
	  SE_XServiceLogger("Listener: Cannot abort thread (sock)\n", 0);
	}

      }

      self->sock.state = XLISTENER_ABORTED;
    }
  }

  /*----------------------------------------
   * perhaps await sock thread
   *----------------------------------------*/

  if (self->sock.enabled)
  {
    if (self->sock.state == XLISTENER_STOPPED)
    {
      unsigned temp = 0;

      if (self->state & LISTENER_SERVICE)
      {
	if ((okay = SE_XServiceReporter(SE_XSERVICE_STOPPING, 0, 5000)) != SUCCESS)
	{
	  SE_XServiceLogger("Listener: Cannot report service stopping", okay);
	}
      }

      if ((okay = SE_XThreadWait(&self->sock.thread, &temp)) != SUCCESS)
      {
	DEBUGF(("ThreadWait (sock) failed [%X]\n", okay));

	if (self->state & LISTENER_SERVICE)
	{
	  SE_XServiceLogger("Listener: Cannot await thread (sock)\n", okay);
	}
      }
    }
  }

  /*----------------------------------------
   * delete kick
   *----------------------------------------*/

 delete_kick:

  if (self->state & LISTENER_SERVICE)
  {
    if ((okay = SE_XServiceReporter(SE_XSERVICE_STOPPING, 0, 5000)) != SUCCESS)
    {
      SE_XServiceLogger("Listener: Cannot report service stopping", okay);
    }
  }

  if ((okay = SE_XEventDelete(&self->kick)) != SUCCESS)
  {
    DEBUGF(("listener: EventDelete failed [%X]\n", okay));
    
    if (self->state & LISTENER_SERVICE)
    {
      SE_XServiceLogger("Listener: Cannot delete kick event", okay);
    }
  }

  /*----------------------------------------
   * delete lock
   *----------------------------------------*/

 delete_lock:

  if (self->state & LISTENER_SERVICE)
  {
    if ((okay = SE_XServiceReporter(SE_XSERVICE_STOPPING, 0, 5000)) != SUCCESS)
    {
      SE_XServiceLogger("Listener: Cannot report service stopping", okay);
    }
  }

  if ((okay = SE_XMutexDelete(&self->lock)) != SUCCESS)
  {
    DEBUGF(("listener: MutexDelete failed [%X]\n", okay));
    
    if (self->state & LISTENER_SERVICE)
    {
      SE_XServiceLogger("Listener: Cannot delete lock mutex", okay);
    }
  }

  /*----------------------------------------
   * delete local
   *----------------------------------------*/

 delete_local:

  if (self->state & LISTENER_SERVICE)
  {
    if ((okay = SE_XServiceReporter(SE_XSERVICE_STOPPING, 0, 5000)) != SUCCESS)
    {
      SE_XServiceLogger("Listener: Cannot report service stopping", okay);
    }
  }

  if ((okay = SE_XChannelDelete(&self->local)) != SUCCESS)
  {
    DEBUGF(("listener: ChannelDelete (local) failed [%X]\n", okay));
    
    if (self->state & LISTENER_SERVICE)
    {
      SE_XServiceLogger("Listener: Cannot delete local channel", okay);
    }
  }
      
  /*----------------------------------------
   * perhaps delete pipe remote 
   *----------------------------------------*/

 delete_pipe:

  if (self->pipe.enabled)
  {
    if (self->state & LISTENER_SERVICE)
    {
      if ((okay = SE_XServiceReporter(SE_XSERVICE_STOPPING, 0, 5000)) != SUCCESS)
      {
	SE_XServiceLogger("Listener: Cannot report service stopping", okay);
      }
    }

    if ((okay = SE_XChannelDelete(&self->pipe.remote)) != SUCCESS)
    {
      DEBUGF(("ChannelDelete (pipe) failed [%X]\n", okay));

      if (self->state & LISTENER_SERVICE)
      {
	SE_XServiceLogger("Listener: Cannot delete remote channel (pipe)\n", okay);
      }
    }
  }

  /*----------------------------------------
   * perhaps delete sock remote 
   *----------------------------------------*/

 delete_sock:

  if (self->sock.enabled)
  {
    if (self->state & LISTENER_SERVICE)
    {
      if ((okay = SE_XServiceReporter(SE_XSERVICE_STOPPING, 0, 5000)) != SUCCESS)
      {
	SE_XServiceLogger("Listener: Cannot report service stopping", okay);
      }
    }

    if ((okay = SE_XChannelDelete(&self->sock.remote)) != SUCCESS)
    {
      DEBUGF(("ChannelDelete (sock) failed [%X]\n", okay));

      if (self->state & LISTENER_SERVICE_STARTING)
      {
	SE_XServiceLogger("Listener: Cannot delete remote channel (sock)\n", okay);
      }
    }
  }

  /*----------------------------------------
   * cleanup channels
   *----------------------------------------*/

 cleanup_channels:

  if (self->state & LISTENER_SERVICE)
  {
    if ((okay = SE_XServiceReporter(SE_XSERVICE_STOPPING, 0, 5000)) != SUCCESS)
    {
      SE_XServiceLogger("Listener: Cannot report service stopping", okay);
    }
  }

  if ((okay = SE_XChannelCleanup()) != SUCCESS)
  {
    DEBUGF(("ChannelCleanup failed [%X]\n", okay));

    if (self->state & LISTENER_SERVICE)
    {
      SE_XServiceLogger("Listener: Cannot cleanup channel interface\n", okay);
    }
  }

  /*----------------------------------------
   * stopped
   *----------------------------------------*/

 stopped:

  if (self->state & LISTENER_SERVICE)
  {
    if ((okay = SE_XServiceReporter(SE_XSERVICE_STOPPED, 0, 0)) != SUCCESS)
    {
      SE_XServiceLogger("Listener: Cannot report service stopped", okay);
    }

    self->state = LISTENER_SERVICE_STOPPED;
  }

  SE_XServiceLogger("Listener: Stopped", 0);

  /*----------------------------------------
   * finished
   *----------------------------------------*/

  return;
}

/**********************************************************************
 * Function: XListenerMain
 * Purpose:  function of thread that serves listener remote channel
 * Parameters: <list of types, names, and short semantics>
 * Returns: void
 ***********************************************************************/

static void XListenerMain(void *p)
{
	XListener *self = (XListener *)p;
	char message_in[SE_XARGUMENT_ALLOC];
	char message_out[SE_XARGUMENT_ALLOC];
	SE_XProcess process;
	int     okay;
	char   *pargv[6];
	int     pargc;

	for (;;)
	{
		/*----------------------------------------
		 * wait for remote channel connection
		 *----------------------------------------*/

		DEBUGF(("xlistener: ready\n"));

		if ((okay = SE_XChannelConnect(&self->remote)) != SUCCESS)
		{
			DEBUGF(("xlistener: ChannelConnect [remote] failed [%X]\n", okay));

			if (self->listener->state & LISTENER_SERVICE)
			{
				SE_XServiceLogger("Cannot connect remote channel\n", okay);
			}

			break; /* fatal cannot connect remote */
		}

		DEBUGF(("xlistener: listener channel connected\n"));
                                        
		/*----------------------------------------
		* receive request on remote connection
		*----------------------------------------*/

		if ((okay = SE_XChannelRecv(&self->remote, (void *)message_in, SE_XARGUMENT_LIMIT)) != SUCCESS)
		{
			DEBUGF(("xlistener: ChannelRecv [remote] failed [%X]\n", okay));

			if (self->listener->state & LISTENER_SERVICE)
			{
				SE_XServiceLogger("Cannot recv on remote channel\n", okay);
			}

			goto disconnect_remote; /* immediate disconnection of remote channel */
		}

		DEBUGF(("xlistener: received %s\n", message_in));

		/*----------------------------------------
		* acquire listener lock
		*----------------------------------------*/

		if ((okay = SE_XMutexClaim(&self->listener->lock)) != SUCCESS)
		{
			DEBUGF(("xlistener: MutexClaim failed [%X]\n", okay));

			if (self->listener->state & LISTENER_SERVICE)
			{
				SE_XServiceLogger("Cannot claim listener lock\n", okay);
			}

			break; /* fatal cannot claim mutex */
		}

		/*----------------------------------------
		 * scan request contents
		 *----------------------------------------*/

		if (strcasecmp(message_in, "SE_PING") == 0)
		{
			sprintf(message_out, "SUCCESS");
			
			if ((okay = SE_XChannelSend(&self->remote, (void *)message_out, SE_XARGUMENT_LIMIT)) != SUCCESS)
			{
				DEBUGF(("xlistener: ChannelSend [listener] failed [%X]\n", okay));

				if (self->listener->state & LISTENER_SERVICE)
				{
					SE_XServiceLogger("Cannot send on remote channel", okay);
				}

				goto lock_release;
			}

			DEBUGF(("xlistener: sent respond\n"));

		}
		else if (strcasecmp(strtok(message_in, "\t"), "CREATE") == 0)
		{
			/*----------------------------------------
			* process create request
			*----------------------------------------*/

			char *code = strtok(NULL, "\t");
			char *user = strtok(NULL, "\t");
			char *pass = strtok(NULL, "\t");
			char *what = strtok(NULL, " ");
			char *opts = strtok(NULL, " ");

			DEBUGF(("xlistener: process \"%s\" \"%s\" \"%s\" \"%s\" \"%s\"", self->listener->engine->program, what, opts, self->kind, self->listener->portname_local));

			/*----------------------------------------
			* decode user and pass
			*----------------------------------------*/

			if (strcasecmp(code, "NONE") != 0)
			{
				DEBUGF(("xlistener: Unknown authentication encoding\n"));

				if (self->listener->state & LISTENER_SERVICE)
				{
					SE_XServiceLogger("Unknown authentication encoding", 0);
				}

				sprintf(message_out, "FAILURE\tUnknown authentication encoding");
				goto respond_remote;
			}

			/*----------------------------------------
			* create process
			*----------------------------------------*/

			pargv[0] = self->listener->engine->program;
			pargv[1] = what;
			pargv[2] = opts;
			pargv[3] = self->kind;
			pargv[4] = self->listener->portname_local;
			pargv[5] = NULL;

			pargc = 5;
                
			DEBUGF(("xlistener: creating process\n"));

			if ((okay = SE_XProcessCreate(pargc, pargv, user, pass, &process)) != SUCCESS)
			{
				DEBUGF(("xlistener: ProcessCreate failed [%X]\n", okay));

				if (self->listener->state & LISTENER_SERVICE)
				{
					SE_XServiceLogger("Cannot create process", okay);
				}

				sprintf(message_out, "FAILURE\tCannot create process");
				goto respond_remote;
			}

			DEBUGF(("xlistener: process created\n"));
      
			/*----------------------------------------
			* connect local channel
			*----------------------------------------*/

			DEBUGF(("xlistener: connecting local channel\n"));

			if ((okay = SE_XChannelConnect(&self->listener->local)) != SUCCESS)
			{
				DEBUGF(("xlistener: ChannelConnect [local] failed [%X]\n", okay));

				if (self->listener->state & LISTENER_SERVICE)
				{
					SE_XServiceLogger("Cannot connect local channel", okay);
				}

				sprintf(message_out, "FAILURE\tCannot connect local channel");
				goto respond_remote;
			}

			DEBUGF(("xlistener: local channel connected\n"));
      
			/*----------------------------------------
			* receive process status
			*----------------------------------------*/

			DEBUGF(("xlistener: receiving process status\n"));

			if ((okay = SE_XChannelRecv(&self->listener->local, (void *)message_in, SE_XARGUMENT_LIMIT)) != SUCCESS)
			{
				DEBUGF(("xlistener: ChannelRecv [local] failed [%X]\n", okay));

				if (self->listener->state & LISTENER_SERVICE)
				{
					SE_XServiceLogger("Cannot recv on local channel", okay);
				}

				sprintf(message_out, "FAILURE\tCannot recv on local channel");
				goto disconnect_local;
			}

			DEBUGF(("xlistener: received process status %s\n", message_in));

			/*----------------------------------------
			* reflect process status
			*----------------------------------------*/

			memcpy(message_out, message_in, SE_XARGUMENT_ALLOC);

			DEBUGF(("xlistener: sending local reflect %s\n", message_out));

			if ((okay = SE_XChannelSend(&self->listener->local, (void *)message_out, SE_XARGUMENT_LIMIT)) != SUCCESS)
			{
				DEBUGF(("xlistener: ChannelSend [local] failed [%X]\n", okay));

				if (self->listener->state & LISTENER_SERVICE)
				{
					SE_XServiceLogger("Cannot send on local channel", okay);
				}

				sprintf(message_out, "FAILURE\tCannot send on local channel");
				goto disconnect_local;
			}
                        
			DEBUGF(("xlistener: sent local reflect\n"));

			/*----------------------------------------
			* disconnect local channel
			*----------------------------------------*/

			disconnect_local:
      
			DEBUGF(("xlistener: disconnecting local channel\n"));
      
			if ((okay = SE_XChannelDisconnect(&self->listener->local)) != SUCCESS)
			{
				DEBUGF(("xlistener: ChannelDisconnectfailed [%X]\n", okay));

				if (self->listener->state & LISTENER_SERVICE)
				{
					SE_XServiceLogger("Cannot disconnect local channel", okay);
				}

				sprintf(message_out, "FAILURE\tCannot disconnect local channel");
				goto respond_remote;
			}

			DEBUGF(("xlistener: becomer channel disconnected\n"));
      
			/*----------------------------------------
			* send respond on remote connection
			*----------------------------------------*/

			respond_remote:
                        
			DEBUGF(("xlistener: sending respond %s\n", message_out));
                        
			if ((okay = SE_XChannelSend(&self->remote, (void *)message_out, SE_XARGUMENT_LIMIT)) != SUCCESS)
			{
				DEBUGF(("xlistener: ChannelSend [listener] failed [%X]\n", okay));

				if (self->listener->state & LISTENER_SERVICE)
				{
					SE_XServiceLogger("Cannot send on remote channel", okay);
				}

				goto lock_release;
			}

			DEBUGF(("xlistener: sent respond\n"));
		}

		/*----------------------------------------
		* release listener lock
		*----------------------------------------*/

		lock_release:

		if ((okay = SE_XMutexRelease(&self->listener->lock)) != SUCCESS)
		{
			DEBUGF(("xlistener: MutexRelease failed [%X]\n", okay));

			if (self->listener->state & LISTENER_SERVICE)
			{
				SE_XServiceLogger("Cannot release listener lock\n", okay);
			}

			break; /* fatal cannot release lock */
		}

		/*----------------------------------------
		 * disconnect remote channel
		 *----------------------------------------*/

		disconnect_remote:

		DEBUGF(("xlistener: disconnecting remote channel\n"));

		if ((okay = SE_XChannelDisconnect(&self->remote)) != SUCCESS)
		{
			DEBUGF(("xlistener: ChannelDisconnect [remote] failed [%X]\n", okay));

			if (self->listener->state & LISTENER_SERVICE)
			{
				SE_XServiceLogger("Cannnot disconnect renmote channel", okay);
			}

			break; /* fatal cannot disconnect remote */
		}

		DEBUGF(("xlistener: remote channel disconnected\n"));
	}

	/*----------------------------------------
	* xlistener loop failure, stop and kick
	*----------------------------------------*/

	self->state = XLISTENER_STOPPED;
  
	if ((okay = SE_XEventSignal(&self->listener->kick)) != SUCCESS)
	{
		DEBUGF(("xlistener: Cannot signal listener kick [%X]\n", okay));

		if (self->listener->state & LISTENER_SERVICE)
		{
			SE_XServiceLogger("Cannot signal listener kick", okay);
		}
	}
}

/***********************************************************************
 * Function: ListenerStop
 * Purpose:  stop function of listener as service
 * Parameters: <list of types, names, and short semantics>
 * Returns: void
 ***********************************************************************/

static void ListenerStop(void *state)
{
  Listener *self = (Listener *)state;
  int okay;

  if (self->state == LISTENER_SERVICE_STARTED)
  {
    if ((okay = SE_XEventSignal(&self->kick)) != SUCCESS)
    {
        SE_XServiceLogger("Cannot signal listener kick event", okay);
    }
  }
}

/***********************************************************************
 * Function: ListenerCreate
 * Purpose:  create remote through listener
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ListenerCreate(char *kind, char *port, char *host, char *role, char *user, char *pass, SE_XChannel *remote)
{
        int okay; 
        char portname[SE_XPORT_NAME_ALLOC];
        char message_in[SE_XARGUMENT_ALLOC];
        char message_out[SE_XARGUMENT_ALLOC];
        SE_XChannel listener;

        if (strcasecmp(port, "null") == 0)
        {
            sprintf(portname, "%d", LISTENER_PORT_DEFAULT);
        }
        else
        {
            strcpy(portname, port);
        }

        if ((okay = SE_XChannelCreate(host, portname, kind, &listener)) != SUCCESS)
        {
#ifdef DEBUG
        printf("CREATE FAILED %s %s %s\n",host,portname,kind);
#endif
                DEBUGF(("ListenerCreate: ChannelCreate failed [%X]\n", okay));
                return SE_ERROR_LISTENER_SERVICE_CANNOT_CREATE;
        }

        if ((okay = SE_XChannelConnect(&listener)) != SUCCESS)
        {
                DEBUGF(("ListenerCreate: ChannelConnect failed [%X]\n", okay));

                (void) SE_XChannelDelete(&listener);

#ifdef DEBUG
printf("***** - error on Line %d, host=%s, port=%s, role=%s, kind=%s\n",__LINE__,host,port,role,kind);
#endif 
               return SE_ERROR_LISTENER_SERVICE_CANNOT_CONNECT;
        }

        sprintf(message_out, "CREATE\tNONE\t%s\t%s\t%s", user, pass, role);

        if ((okay = SE_XChannelSend(&listener, (void *)message_out, SE_XARGUMENT_LIMIT)) != SUCCESS)
        {
                DEBUGF(("ListenerCreate: ChannelSend failed [%X]\n", okay));
                return SE_ERROR_LISTENER_SERVICE_CANNOT_EXCHANGE;
        }

        if ((okay = SE_XChannelRecv(&listener, (void *)message_in, SE_XARGUMENT_LIMIT)) != SUCCESS)
        {
                DEBUGF(("RemoteRecv: ChannelRecv failed [%X]\n", okay));
                return SE_ERROR_LISTENER_SERVICE_CANNOT_EXCHANGE;
        }

        if ((okay = SE_XChannelDisconnect(&listener)) != SUCCESS)
        {
                DEBUGF(("ListenerCreate: ChannelDisconnect failed [%X]\n", okay));

                (void) SE_XChannelDelete(&listener);

                return SE_ERROR_LISTENER_SERVICE_CANNOT_DISCONNECT;
        }

        if ((okay = SE_XChannelDelete(&listener)) != SUCCESS)
        {
                DEBUGF(("ListenerCreate: ChannelDelete failed [%X]\n", okay));
                return SE_ERROR_LISTENER_SERVICE_CANNOT_DELETE;
        } 

        if (strcmp(strtok(message_in, "\t"), "SUCCESS") != 0)
        {
                DEBUGF(("ListenerCreate: respond contains failure\n"));
                return SE_ERROR_LISTENER_SERVICE_CREATE_FAILURE;
        }

        port = strtok(NULL, "\t");

        if ((okay = SE_XChannelCreate(host, port, kind, remote)) != SUCCESS)
        {
                DEBUGF(("ListenerCreate: ChannelCreate failed [%X]\n", okay));
                return SE_ERROR_LISTENER_CANNOT_CREATE_CHANNEL;
        }

        if ((okay = SE_XChannelConnect(remote)) != SUCCESS)
        {
                DEBUGF(("ListenerCreate: ChannelConnect failed [%X]\n", okay));
                return SE_ERROR_LISTENER_CANNOT_CONNECT_CHANNEL;
        }
                
        return SUCCESS;
}

/***********************************************************************
 * Function: ListenerBecome
 * Purpose:  become remote through listener
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int ListenerBecome(char *kind, char *port, SE_XChannel *remote)
{
	char methodDesc[] = "ListenerBecome";
	int  okay, i, j;
	char message_in[SE_XARGUMENT_ALLOC];
	char message_out[SE_XARGUMENT_ALLOC];
	char myport[SE_XPORT_NAME_ALLOC];

	SE_XChannel listener;

	memset(message_out, 0, SE_XARGUMENT_ALLOC);
	memset(message_in,  0, SE_XARGUMENT_ALLOC);

	if ((okay = SE_XChannelCreate("localhost", port, NULL, &listener)) != SUCCESS)
	{
		DEBUGF(("%s - ChannelCreate failed [%X]\n", methodDesc, okay));
		return SE_ERROR_LISTENER_SERVICE_CANNOT_CREATE;
	}

	if ((okay = SE_XChannelConnect(&listener)) != SUCCESS)
	{
		DEBUGF(("%s - ChannelConnect failed [%X]\n", methodDesc, okay));

		(void) SE_XChannelDelete(&listener);

		#ifdef DEBUG
		printf("***** %s - error on Line %d, port=%s, kind=%s\n",methodDesc,__LINE__,port,kind);
		#endif

		return SE_ERROR_LISTENER_SERVICE_CANNOT_CONNECT;
	}

	if (okay == SUCCESS)
	{
		j = atoi(port);

		DEBUGF(("%s - Starting port: %d [%X]\n", methodDesc, j, okay));

		for (i = j + 1; i < 0X0000FFFE; i++)
		{
			sprintf(myport, "%d", i);

			if ((okay = SE_XChannelCreate(NULL, myport, kind, remote)) == SUCCESS)
			{
				DEBUGF(("%s - ChannelCreate succeeded on port: %s [%X]\n", methodDesc, myport, okay));
				break;
			}
		}

		if (okay != SUCCESS)
		{
			DEBUGF(("%s - ChannelCreate failed [%X]\n", methodDesc, okay));
			return SE_ERROR_LISTENER_CANNOT_CREATE_CHANNEL;
		}

		sprintf(message_out, "SUCCESS\t%s", myport);

		/* slop */ SE_XChannelSend(&listener, (void *)message_out, SE_XARGUMENT_LIMIT);
		/* slop */ SE_XChannelRecv(&listener, (void *)message_in, SE_XARGUMENT_LIMIT);

		if ((okay = SE_XChannelDisconnect(&listener)) != SUCCESS)
		{
			DEBUGF(("ChannelDisonnect failed [%X]\n", okay));
			(void) SE_XChannelDelete(&listener);

			return SE_ERROR_LISTENER_SERVICE_CANNOT_DISCONNECT;
		}
                
		if ((okay = SE_XChannelDelete(&listener)) != SUCCESS)
		{
			DEBUGF(("ChannelDelete failed [%X]\n", okay));
			return SE_ERROR_LISTENER_SERVICE_CANNOT_DELETE;
		}

		/* slop */ SE_XChannelConnect(remote);

	}
	else
    {
		DEBUGF(("%s - ChannelCreate failed [%X]\n", methodDesc, okay));

		/* slop */ SE_XChannelSend(&listener, (void *)message_out, SE_XARGUMENT_LIMIT);
		/* slop */ SE_XChannelRecv(&listener, (void *)message_in, SE_XARGUMENT_LIMIT);

		if ((okay = SE_XChannelDisconnect(&listener)) != SUCCESS)
		{
			DEBUGF(("ChannelDisonnect failed [%X]\n", okay));
			(void) SE_XChannelDelete(&listener);

			return SE_ERROR_LISTENER_SERVICE_CANNOT_DISCONNECT;
		}
    
		if ((okay = SE_XChannelDelete(&listener)) != SUCCESS)
		{
			DEBUGF(("ChannelDelete failed [%X]\n", okay));

			return SE_ERROR_LISTENER_SERVICE_CANNOT_DELETE;
		}
	}

	return SUCCESS;
}


/************************************************************************
 * EOF
 ************************************************************************/
