/***********************************************************************
 * Copyright (C) ScaPA Technologies Limited 2001
 *
 * Component: Scapa Engine
 * Overview:  Implementation of virtual module for procedures
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 2001-08-12 LJC Initial Implementation
 *
 ***********************************************************************/

#include "engine.h"

/***********************************************************************
 * Function: VirtualProcessInitialise
 * Purpose:  Initialise a Virtual process. Call this fn before you
 *           initialise any Virtual components which use the process,
 *           and before you initialsie any virtual threads also.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT VirtualProcessInitialise(ProcessVirtual *jvp)
{
    return SE_ERROR_VIRTUAL_NOT_IMPLEMENTED;
}

/***********************************************************************
 * Function: VirtualProcessCreateVM
 * Purpose:  Cerate the VM in a Virtual process. Call this fn from main
 *           thread before you execute any virtual procedures.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT VirtualProcessCreateVM(ProcessVirtual *jvp)
{
    return SE_ERROR_VIRTUAL_NOT_IMPLEMENTED;
}

/***********************************************************************
 * Function: VirtualProcessDeleteVM
 * Purpose:  Delete the VM in a Virtual process. Call this fn after you
 *           have finished with execution of virtual procedures.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT VirtualProcessDeleteVM(ProcessVirtual *jvp)
{
    return SE_ERROR_VIRTUAL_NOT_IMPLEMENTED;
}

/***********************************************************************
 * Function: VirtualProcessFinalise
 * Purpose:  Finalise the virtual process. Call this after your have
 *           done with finalisation of other virtual things.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT VirtualProcessFinalise(ProcessVirtual *jvt)
{
    return SE_ERROR_VIRTUAL_NOT_IMPLEMENTED;
}

/***********************************************************************
 * Function: VirtualThreadInitialise
 * Purpose:  Initialise the virtual thread. Should do this after the
 *           virtual process is initialised and vm created, and before
 *           first attempt to execute virtual procedure in the thread.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT VirtualThreadInitialise(ThreadVirtual *jvt, ProcessVirtual *jvp)
{
    return SE_ERROR_VIRTUAL_NOT_IMPLEMENTED;
}

/***********************************************************************
 * Function: VirtualThreadAttachVM
 * Purpose:  Attach the virtual thread to the VM. Should do this before
 *           first attempt to execute virtual procedure in the thread.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT VirtualThreadAttachVM(ThreadVirtual *jvt)
{
    return SE_ERROR_VIRTUAL_NOT_IMPLEMENTED;
}

/***********************************************************************
 * Function: VirtualThreadDetachVM
 * Purpose:  Detach the virtual thread from the VM. Should do this after
 *           last attempt to execute virtual procedure in the thread.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT VirtualThreadDetachVM(ThreadVirtual *jvt)
{
    return SE_ERROR_VIRTUAL_NOT_IMPLEMENTED;
}

/***********************************************************************
 * Function: VirtualThreadFinalise
 * Purpose:  Finalise the virtual thread. Should do this after the
 *           last attempt to execute virtual procedure in the thread,
 *           and before deleting the vm and finalising the process.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT VirtualThreadFinalise(ThreadVirtual *jvt)
{
    return SE_ERROR_VIRTUAL_NOT_IMPLEMENTED;
}

/***********************************************************************
 * Function: VirtualComponentInitialise
 * Purpose:  Initialise a Virtual component. Call this fn before you
 *           initialise any Virtual procedures which use the component.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT VirtualComponentInitialise(ProcessVirtual *jvp, Engine *engine, ComponentVirtual *virtualComponent, SE_STRING *file, SE_INT flags, SE_INT index)
{
  
    return SE_ERROR_VIRTUAL_NOT_IMPLEMENTED;
}

/***********************************************************************
 * Function: VirtualComponentFinalise
 * Purpose:  Finalise a Virtual component. Call this fn after you
 *           finalise all Virtual procedures which use the component.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT VirtualComponentFinalise(ComponentVirtual *virtualComponent)
{
    return SE_ERROR_VIRTUAL_NOT_IMPLEMENTED;
}

/***********************************************************************
 * Function: VirtualProcedureInitialise
 * Purpose:  Initialise a Virtual procedure. Call this before you
 *           perform any executions the Virtual procedure.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT VirtualProcedureInitialise(ComponentVirtual *virtualComponent, ProcedureVirtual *virtualProcedure, SE_INT method, SE_STRING *special)
{
    return SE_ERROR_VIRTUAL_NOT_IMPLEMENTED;
}

/***********************************************************************
 * Function: VirtualProcedureFinalise
 * Purpose:  Finalise a Virtual procedure. Call this after
 *           you have performed all executions of the Virtual procedure.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT VirtualProcedureFinalise(ProcedureVirtual *virtualProcedure)
{
    return SE_ERROR_VIRTUAL_NOT_IMPLEMENTED;
}

/***********************************************************************
 * Function: VirtualProcedureExecute
 * Purpose:  Execute a Virtual procedure.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

SE_INT VirtualProcedureExecute(ThreadVirtual *jvt, Interface *xif, ProcedureVirtual *virtualProcedure, SE_INT n_argument, SE_REFER *arguments)
{
    return SE_ERROR_VIRTUAL_NOT_IMPLEMENTED;
}

/***********************************************************************
 * EOF
 ***********************************************************************/
