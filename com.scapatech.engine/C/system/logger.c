/***********************************************************************
 * Copyright (C) Scapa Technologies Limited 1999
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of logger
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1999-06-24 LJC Initial Implementation
 *            1999/11/08 Namespace overhaul
 ***********************************************************************/

#include "system.h"

static SE_XLOGGER logger = { SE_XLOGGER_MODEL_IGNORE };

/***********************************************************************
 * Function: SE_XLoggerInitialise
 * Purpose:  initialise the logger
 ***********************************************************************/

void SE_XLoggerInitialise(char *model)
{
  if (strcmp(model, "console") == 0)
  {
    logger.model = SE_XLOGGER_MODEL_CONSOLE;
  }
  else
  if (strcmp(model, "daemon") == 0)
  {
    logger.model = SE_XLOGGER_MODEL_DAEMON;
  }
  else /* ignore */
  {
    logger.model = SE_XLOGGER_MODEL_IGNORE;
  }
}

/***********************************************************************
 * Function: LoggerVPrintf
 * Purpose:  print formatted message to logger a la vprintf
 ***********************************************************************/

void SE_XLoggerVTracePrintf(char *format, va_list ap)
{
  char header[SE_XLOGGER_HEADER_ALLOC];
  char content[SE_XLOGGER_CONTENT_ALLOC];
  int tid;

  (void) SE_XThreadGetIdentifier(&tid);

  sprintf(header, "%08X", tid);
  vsprintf(content, format, ap);

  SE_XLoggerMessage(header, content);
}

/***********************************************************************
 * Function: LoggerPrintf
 * Purpose:  print formatted message to logger a la printf
 ***********************************************************************/

void SE_XLoggerPrintf(char *format, ...)
{
  va_list ap;

  va_start(ap, format);
  SE_XLoggerVPrintf(format, ap);
}

/***********************************************************************
 * Function: LoggerVPrintf
 * Purpose:  print formatted message to logger a la vprintf
 ***********************************************************************/

void SE_XLoggerVPrintf(char *format, va_list ap)
{
  char header[SE_XLOGGER_HEADER_ALLOC];
  char content[SE_XLOGGER_CONTENT_ALLOC];
  int tid;

  (void) SE_XThreadGetIdentifier(&tid);

  sprintf(header, "%08X", tid);
  vsprintf(content, format, ap);

  SE_XLoggerMessage(header, content);
}

/***********************************************************************
 * Function: SE_XLoggerMessage
 * Purpose:  print message header and content to log
 ***********************************************************************/

void SE_XLoggerMessage(char *header, char *content)
{
  switch (logger.model)
  {
    case SE_XLOGGER_MODEL_CONSOLE:
    {
      fprintf(stderr, "%s: %s\n", header, content);
      break;
    }
    case SE_XLOGGER_MODEL_DAEMON:
    {
#ifdef WIN32
      HANDLE  hEventSource;

      hEventSource = RegisterEventSource(NULL, "Scapa Logger");

      if (hEventSource)
      {
	BOOL    success;
	char   *strings[2];

	strings[0] = header;
	strings[1] = content;

	success = ReportEvent(hEventSource,
			      EVENTLOG_ERROR_TYPE,
			      0,
			      0,
			      NULL,
			      2,
			      0,
			      strings,
			      NULL);

	if (! success)
	{
	  /* err, bill, what todo here */
	}

	(void) DeregisterEventSource(hEventSource);
      }
      else
      {
	/* err, bill, what todo here */
      }
#endif
#if defined(SOLARIS) || defined(LINUX) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
      openlog("Scapa Logger", (LOG_NDELAY | LOG_CONS | LOG_PID), LOG_DAEMON);
      syslog(LOG_ERR, "%s: %s", header, content);
      closelog();
#endif

      break;
    }
    case SE_XLOGGER_MODEL_IGNORE:
      /* fallthru */
    default:
      break;
  }
}

/***********************************************************************
 * Function: SE_XLoggerFinalise
 * Purpose:  finalise the logger
 ***********************************************************************/

void SE_XLoggerFinalise(void)
{
}

/***********************************************************************
 * EOF
 ***********************************************************************/

