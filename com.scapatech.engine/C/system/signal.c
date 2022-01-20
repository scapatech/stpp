/***********************************************************************
* Copyright (C) ScaPA Technology Limited 2002
*
* File: signal.c
* Component: ScaPA Engine, signal handling SOURCE FILE
*
*
*
***********************************************************************/

#include "system.h"

#define COMMAND_MAX_LENGTH 512
#define SE_XERR_STREAM_COUNT 2

void printProcessTree(long int pid) {
#ifdef SOLARIS
  char command[COMMAND_MAX_LENGTH];
  memset(command,'\0',COMMAND_MAX_LENGTH);
  sprintf(command,"echo \"\n\tPROCESS %ld FORK TREE\" >> signals.log",pid);
  system(command);
  memset(command,'\0',COMMAND_MAX_LENGTH);
  sprintf(command,"/usr/proc/bin/ptree %ld | awk '{ print \"\\t   \", $_ }' >> signals.log",pid);
  system(command);
#endif
#ifdef AIX
  char command[COMMAND_MAX_LENGTH];
  memset(command,'\0',COMMAND_MAX_LENGTH);
  sprintf(command,"echo \"\n\tPROCESS %ld FORK TREE\" >> signals.log",pid);
  system(command);
  memset(command,'\0',COMMAND_MAX_LENGTH);
  sprintf(command,"pstree %ld | awk -F'\\n' '{ print \"\\t   \", $1 }' >> signals.log",pid);
  system(command);
  sprintf(command,"pstree >> signals2.log");
  system(command);
#endif
}//end func


void printProcessStack(long int pid) {
#ifdef SOLARIS
  char command[COMMAND_MAX_LENGTH];
  memset(command,'\0',COMMAND_MAX_LENGTH);
  sprintf(command,"echo \"\n\tPROCESS %ld STACK TRACES\" >> signals.log",pid);
  system(command);
  memset(command,'\0',COMMAND_MAX_LENGTH);
  sprintf(command,"/usr/proc/bin/pstack %ld | awk '{ print \"\\t   \", $_ }' >> signals.log",pid);
  system(command);
#endif
#ifdef AIX
  char command[COMMAND_MAX_LENGTH];
  memset(command,'\0',COMMAND_MAX_LENGTH);
  sprintf(command,"echo \"\n\tPROCESS %ld STACK TRACES\" >> signals.log",pid);
  system(command);
  memset(command,'\0',COMMAND_MAX_LENGTH);
  sprintf(command,"/home/antony/bin/showProcInfo.pl %ld >> signals.log",pid);
  system(command);
#endif
}//end func

void SE_XGenerateStackTrace(char* message) 
{
  FILE* err_out;
  long pid;

#ifdef WIN32
  pid = GetCurrentProcessId();
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  pid = (long)getpid();
#endif

  err_out = fopen("signals.log","a");
  if (err_out == NULL) {
    return;
  }//end if

  fprintf(err_out,"INTERNAL STACK TRACE (%s)\n",message);  
  
  if (fclose(err_out) == EOF) {
    //problem closing file
  }//end if
  
  printProcessTree(pid);
  printProcessStack(pid);
  
}//end func


void SE_XSignalHandlerPlain(int signo)
{
  FILE* err_streams[SE_XERR_STREAM_COUNT];
  FILE* err_out;
  long pid;
  int i, term;

#ifndef DEBUG
  return;
#endif
    
  err_out = fopen("signals.log","a");
  if (err_out == NULL) {
    return;
  }

  err_streams[0] = err_out;
  err_streams[1] = stderr;
    
#ifdef WIN32
  pid = GetCurrentProcessId();
#endif
#if defined(LINUX) || defined(SOLARIS) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  pid = (long)getpid();
#endif

  term = 0;

  for (i = 0; i < SE_XERR_STREAM_COUNT; i++) {
    if (signo == SIGABRT) {
      fprintf(err_streams[i],"pid(%ld):abnormal termination signal\n",pid);
    } else if (signo == SIGFPE) {
      fprintf(err_streams[i],"pid(%ld):arithmetic error signal\n",pid);
    } else if (signo == SIGILL) {
      fprintf(err_streams[i],"pid(%ld):illegal hardware instruction signal\n",pid);
      term = -1;
    } else if (signo == SIGINT) {
      fprintf(err_streams[i],"pid(%ld):terminal interrupt signal\n",pid);
    } else if (signo == SIGSEGV) {
      fprintf(err_streams[i],"pid(%ld):segmentation violation signal\n",pid);
    } else if (signo == SIGTERM) {
      fprintf(err_streams[i],"pid(%ld):termination signal\n",pid);
#if defined(SOLARIS) || defined(LINUX) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
    } else if (signo == SIGBUS) {
      fprintf(err_streams[i],"pid(%ld):bus hardware fault signal\n",pid);
    } else if (signo == SIGQUIT) {
      fprintf(err_streams[i],"pid(%ld):terminal quit signal\n",pid);
    } else if (signo == SIGSYS) {
      fprintf(err_streams[i],"pid(%ld):invalid system call signal\n",pid);
    } else if (signo == SIGTRAP) {
      fprintf(err_streams[i],"pid(%ld):trap hardware fault signal\n",pid);
#endif
#ifdef SOLARIS
    } else if (signo == SIGEMT) {
      fprintf(err_streams[i],"pid(%ld):emt hardware fault signal\n",pid);
#endif
    } else {
      fprintf(err_streams[i],"pid(%ld):received signal %d (unable to handle)\n",pid,signo);
    }//end if

    if (term != 0) {
      fprintf(err_streams[i],"pid(%ld):signal too bad, exiting process with %d\n",pid,term);
    }//end if

  }//end for

  if (fclose(err_out) == EOF) {
    //problem closing file
  }//end if

  printProcessTree(pid);
  printProcessStack(pid);

  if (term != 0) {
    printf("terminating on signal\n");
    exit(term);
  }//end if
}


void SE_XSetSignalHandler( void* sig_handler )
{
#ifdef AIX
  struct sigaction act;
#endif

#ifdef WIN32
  signal(SIGABRT,sig_handler);
  signal(SIGFPE,sig_handler);
  signal(SIGILL,sig_handler);
  signal(SIGSEGV,sig_handler);
  signal(SIGTERM,sig_handler);
#endif
#if defined(SOLARIS) || defined(LINUX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  signal(SIGABRT,sig_handler);
  signal(SIGFPE,sig_handler);
  signal(SIGILL,sig_handler);
  signal(SIGSEGV,sig_handler);
  signal(SIGTERM,sig_handler);

  signal(SIGBUS,sig_handler);
  signal(SIGQUIT,sig_handler);
  signal(SIGSYS,sig_handler);
  signal(SIGTRAP,sig_handler);
#endif
#ifdef SOLARIS
  signal(SIGEMT,sig_handler);
#endif
#ifdef AIX
  act.sa_handler = sig_handler;
  act.sa_flags = SA_FULLDUMP;
  sigaction(SIGABRT,&act,0);
  sigaction(SIGFPE,&act,0);
  sigaction(SIGILL,&act,0);
  sigaction(SIGSEGV,&act,0);
  sigaction(SIGTERM,&act,0);

  sigaction(SIGBUS,&act,0);
  sigaction(SIGQUIT,&act,0);
  sigaction(SIGSYS,&act,0);
  sigaction(SIGTRAP,&act,0);
#endif

}
