/***********************************************************************
 * Copyright (C) ScaPA Technologies Limited 2001
 *
 * Component: Scapa Engine
 * Overview:  Implementation of native module for components and procedures
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 2001-08-12 LJC Initial Implementation
 *
 ***********************************************************************/

#include "engine.h"

/***********************************************************************
 * Function: NativeComponentInitialise
 * Purpose:  Initialise a native component. Call this fn before you
 *           initialise any native procedures which use the component.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT NativeComponentInitialise(Engine *engine, ComponentNative *nativeComponent, SE_STRING *file, SE_INT flags, SE_INT index)
{
    char filename[SE_XSTRING_ALLOC];
    int i, okay;

    /* fixup absolute or relative */
    if ((file->data[0] != '/') && (file->data[0] != '\\'))
    {
      sprintf(filename, "%s/%s.%s", engine->directory, file->data, SE_XLIBRARY_EXTENSION);
    }
    else
    {
      sprintf(filename, "%s.%s", file->data, SE_XLIBRARY_EXTENSION);
    }

    /* fixup file path separators */

    for (i = 0; filename[i] != (char)(0); i++)
    {
      if ((filename[i] == '/') || (filename[i] == '\\'))
      {
        if (filename[i] != SE_XPATH_SEPARATOR_CHAR)
        {
          filename[i] = SE_XPATH_SEPARATOR_CHAR;
        }
      }
    }

    /* load library */

    if ((okay = SE_XLibraryCreate(&nativeComponent->library, filename)) != SUCCESS)
    {
	  printf("Failed to load library [%s]\n",filename);
      DEBUGF(("Native SE_XLibraryCreate failed [%X] (%s)", okay,filename));
      return okay;
    }

	/* lookup initialise function */
    if ((okay = SE_XLibrarySymbol(&nativeComponent->library, "SE_ComponentInitialiseProcedure", (void **)(&nativeComponent->init_function))) != SUCCESS)
	{
	  DEBUGF(("SE_XLibrarySymbol failed [%X]", okay));
//implementation of initialiseProcedure is not necessary
//	  return okay;
	}

	/* lookup execute function */
    if ((okay = SE_XLibrarySymbol(&nativeComponent->library, "SE_ComponentExecuteProcedure", (void **)(&nativeComponent->function))) != SUCCESS)
	{
	  DEBUGF(("SE_XLibrarySymbol failed [%X]", okay));
	  return okay;
	}

	/* lookup finalise function */
    if ((okay = SE_XLibrarySymbol(&nativeComponent->library, "SE_ComponentFinaliseProcedure", (void **)(&nativeComponent->fini_function))) != SUCCESS)
	{
	  DEBUGF(("SE_XLibrarySymbol failed [%X]", okay));
//implementation of finaliseProcedure is not necessary
//	  return okay;
	}

	if (nativeComponent->init_function != NULL)		
	{
		if ((okay = (nativeComponent->init_function)(NULL, 0, NULL, 0, NULL)) != SUCCESS)
		{
			printf("Failed to initialise library [%s]\n",filename);
			DEBUGF(("ComponentInitialise failed [%X]", okay));
			return okay;
		}
	}

    return SUCCESS;
}

/***********************************************************************
 * Function: NativeComponentFinalise
 * Purpose:  Finalise a native component. Call this fn after you
 *           finalise all native procedures which use the component.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT NativeComponentFinalise(ComponentNative *nativeComponent)
{
    int okay;

	if (nativeComponent->fini_function != NULL)		
	{
		if ((okay = (nativeComponent->fini_function)(NULL, 0, NULL, 0, NULL)) != SUCCESS)
		{
			DEBUGF(("ComponentFinalise failed [%X]", okay));
//			return okay;
		}
	}

    if ((okay = SE_XLibraryDelete(&nativeComponent->library)) != SUCCESS)
    {
      DEBUGF(("LibraryDelete failed [%X]", okay));
      return okay;
    }

    return SUCCESS;
}

/***********************************************************************
 * Function: NativeProcedureInitialise
 * Purpose:  Initialise a native procedure. Call this before you
 *           perform any executions the native procedure.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT NativeProcedureInitialise(ComponentNative *nativeComponent, ProcedureNative *nativeProcedure, SE_INT method, SE_BLOCK *special)
{
    nativeProcedure->component = nativeComponent;
    nativeProcedure->method = method;
    nativeProcedure->special = special;
    
    return SUCCESS;
}

/***********************************************************************
 * Function: NativeProcedureFinalise
 * Purpose:  Finalise a native procedure. Call this after
 *           you have performed all executions of the native procedure.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT NativeProcedureFinalise(ProcedureNative *nativeProcedure)
{
    nativeProcedure->component = NULL;
    nativeProcedure->method = -1;
    nativeProcedure->special = NULL;
    return SUCCESS;
}

/***********************************************************************
 * Function: NativeProcedureExecute
 * Purpose:  Execute a native procedure.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT NativeProcedureExecute(Interface *xif, ProcedureNative *nativeProcedure, SE_INT n_argument, SE_REFER *arguments)
{
  SE_BYTE *data;
//int kak;

  if (nativeProcedure->special)
  {
      data = nativeProcedure->special->data;
//we have real data
//printf("NPE, 1=%X 2=%X 3=%X 4=%X 5=%X 6=%X 7=%X 8=%X\n",
//SE_XDTIntToAligned(&kak,arguments[0].pvalue),
//SE_XDTIntToAligned(&kak,arguments[1].pvalue),
//SE_XDTIntToAligned(&kak,arguments[2].pvalue),
//SE_XDTIntToAligned(&kak,arguments[3].pvalue),
//SE_XDTIntToAligned(&kak,arguments[4].pvalue),
//SE_XDTIntToAligned(&kak,arguments[5].pvalue),
//SE_XDTIntToAligned(&kak,arguments[6].pvalue),
//SE_XDTIntToAligned(&kak,arguments[7].pvalue)
//);

  }
  else
  {
      data = NULL;
  }

  return (* nativeProcedure->component->function)((SE_HANDLE *)(xif), nativeProcedure->method, data, n_argument, arguments);
}

/***********************************************************************
 * EOF
 ***********************************************************************/
