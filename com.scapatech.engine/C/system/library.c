/***********************************************************************
 * Copyright (C) Scapa Technologies Limited 1999
 *
 * File: Library.c
 * Component: ScaPA Engine, Library interface implementation
 *
 * Author: Lyndon Clarke
 * Revisions: 1999-02-12, Initial version,
 *            1999/11/08 Namespace overhaul
 *
 ***********************************************************************/

#include "system.h"

/***********************************************************************
 * Function: SE_XLibraryCreate
 * Purpose: 
 * Parameters: 
 * Returns: 
 ***********************************************************************/

int SE_XLibraryCreate(SE_XLibrary *library, char *filename)
{
  //fprintf(stderr,"SE_XLibraryCreate called for %s\n",filename);
#ifdef WIN32
  if ((library->instance = LoadLibrary(filename)) == NULL)
  {
#ifdef DEBUG
    SE_XLoggerPrintf("LoadLibrary(\"%s\") failed [%d]\n", filename, GetLastError());
#endif
    return SE_XLIBRARY_ERROR_CREATE;
  }
#endif
#if defined(SOLARIS) || defined(LINUX) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  if ((library->handle = dlopen(filename, RTLD_LAZY)) == NULL)
  {
#ifdef DEBUG
//    const char *e;
//    while ((e = dlerror())) SE_XLoggerPrintf("dlerror: %s\n", e);
#endif
fprintf(stderr,"SE_XLibraryCreate FAILED! (%s - %d)\n",filename,(int)library->handle);
    return FAILURE;
  }
#endif

  return SUCCESS;
}

/***********************************************************************
 * Function: SE_XLibrarySymbol
 * Purpose: 
 * Parameters: 
 ***********************************************************************/

int SE_XLibrarySymbol(SE_XLibrary *library, char *symbol, void **address)
{
#ifdef WIN32
  if ((*address = GetProcAddress(library->instance, symbol)) == NULL)
  {
#ifdef DEBUG
    SE_XLoggerPrintf("GetProcAddress(..., \"%s\") failed [%d]\n", symbol, GetLastError());
#endif
    return SE_XLIBRARY_ERROR_SYMBOL;
  }
#endif
#if defined(SOLARIS) || defined(LINUX) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  if ((*address = dlsym(library->handle, symbol)) == NULL)
  {
#ifdef DEBUG
    const char *e;
    while ((e = dlerror())) SE_XLoggerPrintf("dlerror: %s\n", e);
    SE_XLoggerPrintf("dlsym(..., %s\n", symbol);
#endif    
    return FAILURE;
  }
#endif

  return SUCCESS;
}

/***********************************************************************
 * Function: SE_XLibraryDelete
 * Purpose: 
 * Parameters: 
 ***********************************************************************/

int SE_XLibraryDelete(SE_XLibrary *library)
{
#ifdef WIN32
  if (FreeLibrary(library->instance) == FALSE)
  {
#ifdef DEBUG
    SE_XLoggerPrintf("FreeLibrary failed [%d]\n", GetLastError());
#endif
    return SE_XLIBRARY_ERROR_DELETE;
  }
#endif
#if defined(SOLARIS) || defined(LINUX) || defined(AIX) || defined(USS) || defined(HPUX) || defined(LINUX_S390) || defined(SOLARIS_I386)
  (void)dlclose(library->handle);
#endif

  return SUCCESS;
}

/***********************************************************************
 * EOF
 ***********************************************************************/
