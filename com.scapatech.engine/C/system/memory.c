/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 2000
 *
 * File: memory.c
 * Component: ScaPA Engine Memory interface SOURCE FILE
 * Overview:
 * Author: Lyndon Clarke
 * Revisions: Initial version July 23, 2000
 *
 ***********************************************************************/

#include "system.h"

#ifdef SE_XDT_THREAD_SAFE_MALLOC
static pthread_mutex_t memlock;
#endif

void SE_XMemoryStartup()
{
#ifdef SE_XDT_THREAD_SAFE_MALLOC
  pthread_mutex_init( &memlock, NULL );
#endif
}

SE_XINT SE_XMemoryAlloc(int nob, void **ptr)
{
  char *p;
  int   magic;

#ifdef SE_XDT_THREAD_SAFE_MALLOC
  pthread_mutex_lock(&memlock);
#endif

  p = (char *)malloc(8 + nob + 4);

  if (p == (char *)(NULL))
  {
    SE_XGenerateStackTrace("Out of memory");
    SE_XLoggerPrintf("SE_XMemoryAlloc: out of memory (%dbytes)\n",nob); 
    return SE_XMEMORY_ERROR_ALLOC;
  }

  p = p + 8;

  memcpy(p - 8, &nob, 4);

  magic = 0XFEEDBEEF; /* head magic */
  memcpy(p - 4, &magic, 4);

  magic = 0XBEEFFEED; /* tail magic  */
  memcpy(p + nob, &magic, 4);

  (*ptr) = (void *) p;

#ifdef SE_XDT_THREAD_SAFE_MALLOC
  pthread_mutex_unlock(&memlock);
#endif

  return SUCCESS;
}

SE_XINT SE_XMemoryFree(void **ptr)
{
  char *p;
  int   nob;
  int   magic;

#ifdef SE_XDT_THREAD_SAFE_MALLOC
  pthread_mutex_lock(&memlock);
#endif

  p = (char *)(*ptr);

  if (p == (char *)NULL)
  {
      return SUCCESS;
  }

  memcpy(&magic, p - 4, 4);
  
  if (magic != 0XFEEDBEEF)
  {
      SE_XLoggerPrintf("SE_XMemoryFree: invalid head magic %08X\n", magic); 
      return SE_XMEMORY_ERROR_FREE;
  }

  memcpy(&nob, p - 8, 4);

  if (! (nob > 0))
  {
      SE_XLoggerPrintf("SE_XMemoryFree: invalid head count %d\n", nob); 
      return SE_XMEMORY_ERROR_FREE;
  }

  memcpy(&magic, p + nob, 4);
  
  if (magic != 0XBEEFFEED)
  {
      SE_XLoggerPrintf("SE_XMemoryFree: invalid tail magic %08X\n", magic); 
      return SE_XMEMORY_ERROR_FREE;
  }

  magic = 0X00000000;
  memcpy(p - 8, &magic, 4);
  memcpy(p - 4, &magic, 4);
  memcpy(p + nob, &magic, 4);

  p = p - 8;

  (void) free(p);
  
  *ptr = (void *)(NULL);

#ifdef SE_XDT_THREAD_SAFE_MALLOC
  pthread_mutex_unlock(&memlock);
#endif

  return SUCCESS;
}


/***********************************************************************
 * EOF
 ***********************************************************************/
