/***********************************************************************
 * Copyright (C) ScaPA Technologies Limited 1998, 1999
 *
 * File: Channel.c
 * Component: ScaPA Engine Channel interface 
 * Overview: 
 * Author: Ian Johns (IRJ), Lyndon J. Clarke
 * Revisions: IRJ 18/08/98
 *            1999/11/08 Namespace overhaul
 ***********************************************************************/

#include "system.h"

static int sock_startup(void);
static int sock_cleanup(void);
static int sock_create(SE_XSOCK *sock, char *host, char *port);
static int sock_connect(SE_XSOCK *sock);
static int sock_disconnect(SE_XSOCK *sock);
static int sock_delete(SE_XSOCK *sock);
static int sock_send(SE_XSOCK *sock, void *buf, int nob);
static int sock_recv(SE_XSOCK *sock, void *buf, int nob);

#ifdef WIN32
static int pipe_startup(void);
static int pipe_cleanup(void);
static int pipe_create(SE_XPIPE *pipe, char *host, char *port);
static int pipe_connect(SE_XPIPE *pipe);
static int pipe_disconnect(SE_XPIPE *pipe);
static int pipe_delete(SE_XPIPE *pipe);
static int pipe_send(SE_XPIPE *pipe, void *buf, int nob);
static int pipe_recv(SE_XPIPE *pipe, void *buf, int nob);
#endif

/*----------------------------------------------------------------------
 * channel abstraction
 *----------------------------------------------------------------------*/

int SE_XChannelStartup(void)
{
  int okay;

  if ((okay = sock_startup()) != SUCCESS)
  {
    return okay;
  }

#ifdef WIN32
  if ((okay = pipe_startup()) != SUCCESS)
  {
    return okay;
  }
#endif

  return SUCCESS;
}

int SE_XChannelCleanup(void)
{
  int okay;

  if ((okay = sock_cleanup()) != SUCCESS)
  {
    return okay;
  }

#ifdef WIN32
  if ((okay = pipe_cleanup()) != SUCCESS)
  {
    return okay;
  }
#endif

  return SUCCESS;
}

int SE_XChannelCreate(char *host, char *port, char *kind, SE_XChannel *channel)
{
  int okay;
  BOOL islocal = FALSE;
#if defined(AIX) 
  int lowerc;
#endif

  if (kind == NULL)
  {
#ifdef WIN32
    kind = "pipe";
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
    kind = "sock";
#endif
    islocal = TRUE;
  }

//#if defined(AIX)
#if FALSE
  lowerc = 0;

  //
  // Home grown tolower() function
  //
  while (kind[lowerc] != '\0') {
    if (kind[lowerc] > 64 &&
        kind[lowerc] < 91) {
      kind[lowerc] = kind[lowerc] + 32;
    }//end if
    lowerc++;
  }//end if

  if (strcmp(kind,"sock") == 0)
#else 
  if (strcasecmp(kind, "sock") == 0)
#endif
  {
    channel->kind = SE_XCHANNEL_SOCK;
  }
#ifdef WIN32
  else
  if (strcasecmp(kind, "pipe") == 0)
  {
    channel->kind = SE_XCHANNEL_PIPE;
  }
#endif
  else
  {
    channel->kind = SE_XCHANNEL_NONE;
  }

  switch (channel->kind)
  {
    case SE_XCHANNEL_SOCK:
      channel->impl.sock.islocal = islocal;
      okay = sock_create(&channel->impl.sock, host, port);
      break;
#ifdef WIN32
    case SE_XCHANNEL_PIPE:
      channel->impl.pipe.islocal = islocal;
      okay = pipe_create(&channel->impl.pipe, host, port);
      break;
#endif
    default:
      return SE_XCHANNEL_ERROR_BADKIND;
  }

  return okay;
}

int SE_XChannelConnect(SE_XChannel *channel)
{
  int okay;

  switch (channel->kind)
  {
    case SE_XCHANNEL_SOCK:
      okay = sock_connect(&channel->impl.sock);
      break;
#ifdef WIN32
    case SE_XCHANNEL_PIPE:
      okay = pipe_connect(&channel->impl.pipe);
      break;
#endif
    default:
      return SE_XCHANNEL_ERROR_BADKIND;
  }

  return okay;
}

int SE_XChannelDisconnect(SE_XChannel *channel)
{
  int okay;

  switch (channel->kind)
  {
    case SE_XCHANNEL_SOCK:
      okay = sock_disconnect(&channel->impl.sock);
      break;
#ifdef WIN32
    case SE_XCHANNEL_PIPE:
      okay = pipe_disconnect(&channel->impl.pipe);
      break;
#endif
    default:
      return SE_XCHANNEL_ERROR_BADKIND;
  }

  return okay;
}

int SE_XChannelDelete(SE_XChannel *channel)
{
  int okay;

  switch (channel->kind)
  {
    case SE_XCHANNEL_SOCK:
      okay = sock_delete(&channel->impl.sock);
      break;
#ifdef WIN32
    case SE_XCHANNEL_PIPE:
      okay = pipe_delete(&channel->impl.pipe);
      break;
#endif
    default:
      return SE_XCHANNEL_ERROR_BADKIND;
  }

  return okay;
}

int SE_XChannelSend(SE_XChannel *channel, void *buf, int nob)
{
  int okay;

  switch (channel->kind)
  {
    case SE_XCHANNEL_SOCK:
      okay = sock_send(&channel->impl.sock, buf, nob);
      break;
#ifdef WIN32
    case SE_XCHANNEL_PIPE:
      okay = pipe_send(&channel->impl.pipe, buf, nob);
      break;
#endif
    default:      
      return SE_XCHANNEL_ERROR_BADKIND;
  }

  return okay;
}

int SE_XChannelRecv(SE_XChannel *channel, void *buf, int nob)
{
  int okay;

  switch (channel->kind)
  {
    case SE_XCHANNEL_SOCK:
      okay = sock_recv(&channel->impl.sock, buf, nob);
      break;
#ifdef WIN32
    case SE_XCHANNEL_PIPE:
      okay = pipe_recv(&channel->impl.pipe, buf, nob);
      break;
#endif
    default:
      return SE_XCHANNEL_ERROR_BADKIND;
  }
  
  return okay;
}

/*----------------------------------------------------------------------
 * sock implementation
 *----------------------------------------------------------------------*/

static int sock_error(void)
{
#ifdef WIN32
  int error = WSAGetLastError();

#ifdef DEBUG
  if (error != WSAEISCONN && error != WSAEADDRINUSE) {
    SE_XLoggerPrintf("*** SOCK ERROR %s %d\n", "???", error);
  }//end if
#endif

  switch (error)
  {
  case (WSANOTINITIALISED):
    /* WSAStartup not called */
    return SE_XCHANNEL_ERROR_NOTINIT;
    break;
  case (WSAECONNABORTED):
  case (WSAECONNRESET):
    /* virtual circuit aborted or reset */
    return SE_XCHANNEL_ERROR_UNCONNECTED;
    break;
  case (WSAEISCONN):
  case (WSAEADDRINUSE):
    /* socket already connected */
    return SE_XCHANNEL_ERROR_CONNECTED;
    break;
  case (WSAENOTCONN):
    /* socket not connected */
    return SE_XCHANNEL_ERROR_DISCONNECTED;
    break;
  case (WSAEMFILE):
    /* too many files open */
    return SE_XCHANNEL_ERROR_FILES;
    break;
  default:
    return SE_XCHANNEL_ERROR_UNKNOWN;
  }
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  extern int errno;

#ifdef DEBUG
  if (errno != EISCONN && errno != EADDRINUSE) {
    SE_XLoggerPrintf("*** SOCK ERROR %s %d %s\n", "???", errno, strerror(errno));
  }//end if
#endif

  switch (errno)
  {
  case (ECONNABORTED):
#if DEBUG
printf("SE_Channel - connection aborted %d %08X\n",errno,errno);
#endif
    return SE_XCHANNEL_ERROR_UNCONNECTED;
    break;
  case (ECONNRESET):
    /* virtual circuit aborted or reset */
#if DEBUG
printf("SE_Channel - connection reset %d %08X\n",errno,errno);
#endif
    return SE_XCHANNEL_ERROR_UNCONNECTED;
    break;
  case (EISCONN):
#if DEBUG
printf("SE_Channel - connection exists %d %08X\n",errno,errno);
#endif
    return SE_XCHANNEL_ERROR_CONNECTED;
    break;
  case (EADDRINUSE):
    /* socket already connected */
#if DEBUG
printf("SE_Channel - connection address in use %d %08X\n",errno,errno);
#endif
    return SE_XCHANNEL_ERROR_CONNECTED;
    break;
  case (ENOTCONN):
    /* socket not connected */
#if DEBUG
printf("SE_Channel - not connected %d %08X\n",errno,errno);
#endif
    return SE_XCHANNEL_ERROR_DISCONNECTED;
    break;
  case (EMFILE):
    /* too many files open */
#if DEBUG
printf("SE_Channel - too many files open %d %08X\n",errno,errno);
#endif
    return SE_XCHANNEL_ERROR_FILES;
    break;
  default:
#if DEBUG
printf("SE_Channel - unknown socket error code %d %08X\n",errno,errno);
#endif
    return SE_XCHANNEL_ERROR_UNKNOWN;
  }
#endif
}

static int sock_startup(void)
{
#ifdef WIN32
  WSADATA sock_data;
  WORD version = MAKEWORD(1, 1);

  if (WSAStartup(version, &sock_data) != 0)
  {
    return SE_XCHANNEL_ERROR_STARTUP;
  }
#endif

#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  /**/
#endif

  return SUCCESS;
}

static int sock_cleanup(void)
{
#ifdef WIN32
  if (WSACleanup() == SOCKET_ERROR)
  {
    return SE_XCHANNEL_ERROR_CLEANUP;
  }
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  /**/
#endif

  return SUCCESS;
}

static int sock_create(SE_XSOCK *sock, char *host, char *port)
{
#ifdef WIN32
  SOCKADDR_IN sin;
  
  if (host == NULL) /* server */
  {
    int ip;

    sock->server = TRUE;
    strcpy(sock->host, "localhost");
    strcpy(sock->port, port);

    ip = atoi(sock->port);

    if ((sock->s = socket(PF_INET, SOCK_STREAM, 0)) == INVALID_SOCKET)
    {
      return sock_error();
    }

    memset(&sin, 0, sizeof(SOCKADDR_IN));
    sin.sin_port = htons((u_short) ip);
    sin.sin_family = PF_INET;

    if (bind(sock->s, (PSOCKADDR)&sin, sizeof(SOCKADDR_IN)) == SOCKET_ERROR)
    {
      return sock_error();
    }

    if (listen(sock->s, 1) == SOCKET_ERROR)
    {
      return sock_error();
    }

  }
  else /* client */
  {
    sock->server = FALSE;

    strcpy(sock->host, host);
    strcpy(sock->port, port);

    if (strcmp(sock->host, ".") == 0)
    {
      strcpy(sock->host, "localhost");
    }

    if ((sock->a = socket(PF_INET, SOCK_STREAM, 0)) == INVALID_SOCKET)
    {
      return sock_error();
    }
  }
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  struct sockaddr_in sin;
  
  if (host == NULL) /* server */
  {
    int ip;
    int enable = 1;

    sock->server = TRUE;
    strcpy(sock->host, "localhost");
    strcpy(sock->port, port);

    ip = atoi(sock->port);

    if ((sock->s = socket(AF_INET, SOCK_STREAM, 0)) < 0)
    {
      return sock_error();
    }

    (void) setsockopt(sock->s, SOL_SOCKET, SO_REUSEADDR, (void*)&enable, sizeof(enable));

    memset(&sin, 0, sizeof(struct sockaddr_in));
    sin.sin_port = htons((u_short) ip);
    sin.sin_family = PF_INET;

    if (bind(sock->s, (struct sockaddr *)&sin, sizeof(struct sockaddr_in)) < 0)
    {
      return sock_error();
    }

    if (listen(sock->s, 1) < 0)
    {
      return sock_error();
    }

  }
  else /* client */
  {
    sock->server = FALSE;

    strcpy(sock->host, host);
    strcpy(sock->port, port);

    if (strcmp(sock->host, ".") == 0)
    {
      strcpy(sock->host, "localhost");
    }

    if ((sock->a = socket(AF_INET, SOCK_STREAM, 0)) < 0)
    {
      return sock_error();
    }
  }
#endif

  return SUCCESS;
}

static int sock_connect(SE_XSOCK *sock)
{
#ifdef WIN32
	int enable = 1;
  
	if (sock->server)
	{
		if ((sock->a = accept(sock->s, NULL, NULL)) == INVALID_SOCKET)
			return sock_error();
	}
	else
	{
		LPHOSTENT hostent;
		SOCKADDR_IN sin;

		unsigned long address = inet_addr(sock->host);

		memset(&sin, 0, sizeof(SOCKADDR_IN));
		sin.sin_family = PF_INET;
		sin.sin_port = htons((u_short)atoi(sock->port));

		if (address == INADDR_NONE)
		{
			//printf("sock_connect calling gethostbyname(%s)\n", sock->host);

			if ((hostent = gethostbyname(sock->host)))
				memcpy(&sin.sin_addr, hostent->h_addr, hostent->h_length);
			else
				return sock_error();
		}
		else if (FALSE)	// this branch is switched-off
		{
			//unsigned long addr;

			//printf("sock_connect calling gethostbyaddr()\n");

			if ((hostent = gethostbyaddr((const char *)&address, sizeof(address), AF_INET)) != NULL)
				memcpy(&sin.sin_addr, hostent->h_addr, hostent->h_length);
			else
				return sock_error();
		}
		else
			sin.sin_addr.s_addr = address;


		//printf("sock_connect calling connect()\n");

		if (connect(sock->a, (PSOCKADDR)&sin, sizeof(SOCKADDR_IN)) == SOCKET_ERROR)
			return sock_error();
	}
  
	if (setsockopt(sock->a, IPPROTO_TCP, TCP_NODELAY, (char *)&enable, sizeof(int)) == SOCKET_ERROR)	// disable Nagle algorithm
		return sock_error();

#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  struct hostent *hostent;
  struct sockaddr_in sin;

#if defined(AIX)
  unsigned long len = sizeof(sin);
#else 
  int len = sizeof(sin);
#endif  

  int enable = 1;

  if (sock->server)
  {
    if ((sock->a = accept(sock->s, (void*)&sin, &len)) < 0)
    {
      return sock_error();
    }
  }
  else
  {
    int ip;

    ip = atoi(sock->port);
    
    if ((hostent = gethostbyname(sock->host)) == NULL)
    {
      return sock_error();
    }

    memset(&sin, 0, sizeof(struct sockaddr_in));
    memcpy(&sin.sin_addr, hostent->h_addr, hostent->h_length);
    sin.sin_port = htons((u_short) ip);
    sin.sin_family = PF_INET;

    if (connect(sock->a, (struct sockaddr *)&sin, sizeof(struct sockaddr_in)) < 0)
    {
      return sock_error();
    }
  }

  /* disable Nagle algorithm */
  if (setsockopt(sock->a, IPPROTO_TCP, 0x1, (char *)&enable, sizeof(int)) < 0)
  {
    return sock_error();
  }

#endif

  return SUCCESS;
}

static int sock_disconnect(SE_XSOCK *sock)
{
#ifdef WIN32
  if (closesocket(sock->a) == SOCKET_ERROR)
  {
    return sock_error();
  }
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)

  if (close(sock->a) < 0)
  {
    return sock_error();
  }
#endif

  return SUCCESS;
}

static int sock_delete(SE_XSOCK *sock)
{
#ifdef WIN32
  if (sock->server)
  {
    if (closesocket(sock->s) == SOCKET_ERROR)
    {
      return sock_error();
    }
  }
  else
  {
    /**/
  }
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  if (sock->server)
  {
    if (close(sock->s) < 0)
    {
      return sock_error();
    }
  }
  else
  {
    /**/
  }
#endif

  return SUCCESS;
}

static int sock_send(SE_XSOCK *sock, void *buf, int nob)
{
#ifdef WIN32
  int total, sent;

  for (total = 0, sent = 0; total < nob; )
  {
    if ((sent = send(sock->a, (const char *)buf, (nob - total), 0)) == SOCKET_ERROR)
    {
      return sock_error();
    }
    if (sent > 0)
    {
      total += sent;
      ((char *)buf) += sent;
    }
  }
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  int total, sent;

  for (total = 0, sent = 0; total < nob; )
  {
    if ((sent = send(sock->a, (const char *)buf, (nob - total), 0)) < 0)
    {
      return sock_error();
    }
    if (sent > 0)
    {
      total += sent;
      ((char *)buf) += sent;
    }
  }
#endif

  return SUCCESS;
}

static int sock_recv(SE_XSOCK *sock, void *buf, int nob)
{
#ifdef WIN32
  int total, read;

  for (total = 0, read = 0; total < nob; )
  {
    if ((read = recv(sock->a, (char *)buf, (nob - total), 0)) == SOCKET_ERROR)
    {
      return sock_error();
    }

    if (read > 0)
    {
      total += read;
      ((char *)buf) += read;
    }
    else
    {
      return SE_XCHANNEL_ERROR_DISCONNECTED;
    }
  }       
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  int total, read;

  for (total = 0, read = 0; total < nob; )
  {
    if ((read = recv(sock->a, (char *)buf, (nob - total), 0)) < 0)
    {
      return sock_error();
    }

    if (read > 0)
    {
      total += read;
      ((char *)buf) += read;
    }
    else
    {
      return SE_XCHANNEL_ERROR_DISCONNECTED;
    }
  }       
#endif

  return SUCCESS;
}

#ifdef WIN32
/*----------------------------------------------------------------------
 * pipe implementation
 *----------------------------------------------------------------------*/

static int pipe_error(char *func)
{
        int error = GetLastError();

#ifdef DEBUG
        SE_XLoggerPrintf("*** PIPE ERROR %s %d\n", func, error);
#endif

        switch(error)
        {
        case (ERROR_INVALID_NAME):
        case (ERROR_BAD_PIPE):
                /* no such pipe or pipe is invalid */
                return SE_XCHANNEL_ERROR_UNCONNECTED;
                break;
        case (ERROR_PIPE_BUSY):
        case (ERROR_PIPE_CONNECTED):
                /* pipe is connected */
                return SE_XCHANNEL_ERROR_CONNECTED;
                break;
        case (ERROR_BROKEN_PIPE):
        case (ERROR_PIPE_NOT_CONNECTED):
        case (ERROR_NO_DATA):
                /* channel is disconnected  */
                return SE_XCHANNEL_ERROR_DISCONNECTED;
                break;
        default:
                return SE_XCHANNEL_ERROR_UNKNOWN;
        }
}

static int pipe_startup(void)
{
  return SUCCESS;
}

static int pipe_cleanup(void)
{
  return SUCCESS;
}

static int pipe_create(SE_XPIPE *pipe, char *host, char *port)
{
  char name[257];

  SECURITY_ATTRIBUTES SecurityAttributes_in, SecurityAttributes_out;
  SECURITY_DESCRIPTOR SecurityDescriptor_in, SecurityDescriptor_out;

  InitializeSecurityDescriptor(&SecurityDescriptor_in, SECURITY_DESCRIPTOR_REVISION);
  InitializeSecurityDescriptor(&SecurityDescriptor_out, SECURITY_DESCRIPTOR_REVISION);
  SetSecurityDescriptorDacl(&SecurityDescriptor_out, TRUE, NULL, FALSE);
  SetSecurityDescriptorDacl(&SecurityDescriptor_in, TRUE, NULL, FALSE);

  SecurityAttributes_in.nLength = SecurityAttributes_out.nLength = sizeof (SECURITY_ATTRIBUTES);
  SecurityAttributes_in.bInheritHandle = SecurityAttributes_out.bInheritHandle = FALSE;
  SecurityAttributes_in.lpSecurityDescriptor = &SecurityDescriptor_in;
  SecurityAttributes_out.lpSecurityDescriptor = &SecurityDescriptor_out;
                
  if (host == NULL)
  {
    pipe->server = TRUE;
    strcpy(pipe->host, ".");
    strcpy(pipe->port, port);

    sprintf(name, "\\\\%s\\PIPE\\SCAPA\\%sSI", pipe->host, pipe->port);

    pipe->in = CreateNamedPipe(name, PIPE_ACCESS_INBOUND | FILE_FLAG_WRITE_THROUGH, PIPE_TYPE_BYTE, 1, 4096, 0, 0, &SecurityAttributes_in); /* read/write byte blocking connect overlapped */

    if (pipe->in == INVALID_HANDLE_VALUE)
    {
      return pipe_error("CreateNamedPipe");
    }

    sprintf(name, "\\\\%s\\PIPE\\SCAPA\\%sSO", pipe->host, pipe->port);

    pipe->out = CreateNamedPipe(name, PIPE_ACCESS_OUTBOUND | FILE_FLAG_WRITE_THROUGH, PIPE_TYPE_BYTE, 1, 0, 4096, 0, &SecurityAttributes_out); /* read/write byte blocking connect non-overlapped */

    if (pipe->out == INVALID_HANDLE_VALUE)
    {
      return pipe_error("CreateNamedPipe");
    }
  }
  else
  {
    pipe->server = FALSE;
    strcpy(pipe->host, host);
    strcpy(pipe->port, port);

    if (_stricmp(pipe->host, "localhost") == 0)
    {
      strcpy(pipe->host, ".");
    }
  }

  return SUCCESS;
}

static int pipe_connect(SE_XPIPE *pipe)
{
  char name[257];

  if (pipe->server)
  {
    if (ConnectNamedPipe(pipe->in, NULL) != TRUE)
    {
	  if (GetLastError() != ERROR_PIPE_CONNECTED)
	  {
	    return pipe_error("ConnectNamedPipe");
	  }
    }
    
    if (ConnectNamedPipe(pipe->out, NULL) != TRUE)
    {
	  if (GetLastError() != ERROR_PIPE_CONNECTED)
	  {
	    return pipe_error("ConnectNamedPipe");
	  }
    }
  }
  else
  {
    int i;

    sprintf(name, "\\\\%s\\PIPE\\SCAPA\\%sSI", pipe->host, pipe->port);

    for (i = 0; i < 30; i++)
    {
      if ((pipe->out = CreateFile(name, GENERIC_WRITE, 0, NULL, OPEN_EXISTING, FILE_ATTRIBUTE_HIDDEN | FILE_FLAG_WRITE_THROUGH, NULL)) != INVALID_HANDLE_VALUE)
      {
		break;
      }

      Sleep(1000);
    }

    if (pipe->out == INVALID_HANDLE_VALUE)
    {
      return pipe_error("CreateFile");
    }

    if (SetNamedPipeHandleState(pipe->out, PIPE_WAIT, NULL, NULL) != TRUE)
    {
      return pipe_error("SetNamedPipeHandleState");
    }

    sprintf(name, "\\\\%s\\PIPE\\SCAPA\\%sSO", pipe->host, pipe->port);

    for (i = 0; i < 30; i++)
    {
      if ((pipe->in = CreateFile(name, GENERIC_READ, 0, NULL, OPEN_EXISTING, FILE_ATTRIBUTE_HIDDEN, NULL)) != INVALID_HANDLE_VALUE)
      {
		break;
      }
	
	  Sleep(1000);
    }

    if (pipe->in == INVALID_HANDLE_VALUE)
    {
      return pipe_error("CreateFile");
    }

    if (SetNamedPipeHandleState(pipe->in, PIPE_WAIT, NULL, NULL) != TRUE)
    {
      return pipe_error("SetNamedPipeHandleState");
    }
  }

  return SUCCESS;
}

static int pipe_disconnect(SE_XPIPE *pipe)
{
  if (pipe->server)
  {
    if (DisconnectNamedPipe(pipe->in) != TRUE)
    { 
      return pipe_error("DisconnectNamedPipe");
    }

    if (DisconnectNamedPipe(pipe->out) != TRUE)
    { 
      return pipe_error("DisconnectNamedPipe");
    }
  }
  else
  {
    if (CloseHandle(pipe->in) != TRUE)
    {
      return pipe_error("CloseHandle");
    }
    
    if (CloseHandle(pipe->out) != TRUE)
    {
      return pipe_error("CloseHandle");
    }
  }

  return SUCCESS;
}

static int pipe_delete(SE_XPIPE *pipe)
{
  if (pipe->server)
  {
    if (CloseHandle(pipe->in) != TRUE)
    {
      return pipe_error("CloseHandle");
    }

    if (CloseHandle(pipe->out) != TRUE)
    {
      return pipe_error("CloseHandle");
    }
  }
  else
  {
    /**/
  }

  return SUCCESS;
}

#define SE_XPIPE_SEGMENT (4096)

static int pipe_send(SE_XPIPE *pipe, void *buf, int nob)
{
  DWORD w_bytes;

  if (pipe->islocal)
  {
      if (WriteFile(pipe->out, buf, nob, &w_bytes, NULL) != TRUE)
      {
          return pipe_error("WriteFile");
      }

      if (w_bytes != (DWORD)nob)
      {
          return SE_XCHANNEL_ERROR_SHORT_WRITE;
      }
  }
  else
  {
      int total, write;

      for (total = 0; total < nob; )
      {
        write = nob - total;
        
        if (write > SE_XPIPE_SEGMENT)
        {
            write = SE_XPIPE_SEGMENT;
        }

        if (WriteFile(pipe->out, (char *)buf + total, write, &w_bytes, NULL) != TRUE)
        {
          return pipe_error("WriteFile");
        }

        if (w_bytes != (DWORD)write)
        {
          return SE_XCHANNEL_ERROR_SHORT_WRITE;
        }

        total += write;
      }       
  }

  return SUCCESS;
}

static int pipe_recv(SE_XPIPE *pipe, void *buf, int nob)
{
  DWORD r_bytes;

  if (pipe->islocal)
  {
      if (ReadFile(pipe->in, buf, nob, &r_bytes, NULL) != TRUE)
      {
          return pipe_error("ReadFile");
      }

      if (r_bytes != (DWORD)nob)
      {
          return SE_XCHANNEL_ERROR_SHORT_READ;
      }
  }
  else
  {
      int total, read;

      for (total = 0; total < nob; )
      {
        read = nob - total;
        
        if (read > SE_XPIPE_SEGMENT)
        {
            read = SE_XPIPE_SEGMENT;
        }

        if (ReadFile(pipe->in, (char *)buf + total, read, &r_bytes, NULL) != TRUE)
        {
          return pipe_error("ReadFile");
        }

        if (r_bytes != (DWORD)read)
        {
          return SE_XCHANNEL_ERROR_SHORT_READ;
        }

        total += read;
      }       
  }

  return SUCCESS;
}
#endif

/*----------------------------------------------------------------------
 * EOF
 *----------------------------------------------------------------------*/
