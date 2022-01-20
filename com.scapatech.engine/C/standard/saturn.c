#include "saturn.h"

/*----------------------------------------------------------------------
 * saturn
 *----------------------------------------------------------------------*/

SE_INT SE_ComponentInitialiseProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{
  switch (method)
  {
    case SATURN_NIL:
      return SATURN_SUCCESS;
    case SATURN_VP:
      return VPInitialiseProcedure(handle, special, n_argument, arguments);
    default:
      return SATURN_ERROR_METHOD;
  }
}

SE_INT SE_ComponentExecuteProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{
//int kak;
  switch (method)
  {
    case SATURN_NIL:
      return SATURN_SUCCESS;
    case SATURN_VP:
      return VPExecuteProcedure(handle, special, n_argument, arguments);
    default:
      return SATURN_ERROR_METHOD;
  }
}

SE_INT SE_ComponentFinaliseProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{
  switch (method)
  {
    case SATURN_NIL:
      return SATURN_SUCCESS;
    case SATURN_VP:
      return VPFinaliseProcedure(handle, special, n_argument, arguments);
    default:
      return SATURN_ERROR_METHOD;
  }
}

/*----------------------------------------------------------------------
 * VP
 *----------------------------------------------------------------------*/

SE_INT VPInitialiseProcedure(SE_HANDLE *handle, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{
  return VP_SUCCESS;
}

SE_INT VPFinaliseProcedure(SE_HANDLE *handle, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{
  return VP_SUCCESS;
}

SE_INT VPExecuteProcedure(SE_HANDLE *handle, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{
  SE_INT err;
  VP vp;

#ifdef WIN32
  char* os = "win";
#endif
#ifdef SOLARIS
  char* os = "sol_sparc";
#endif
#ifdef SOLARIS_I386
  char* os = "sol_i386";
#endif
#ifdef LINUX
  char* os = "lin_i386";
#endif
#ifdef LINUX_S390
  char* os = "lin_s390";
#endif
#ifdef AIX
  char* os = "aix_rs6000";
#endif
#ifdef USS
  char* os = "uss";
#endif
#ifdef HPUX
  char* os = "hpux";
#endif


  vp.engine = handle;
  vp.vector = special;

  vp.n_vargument = n_argument;
  vp.varguments  = arguments;

  if ((err = VPInitialise(&vp)) != 0)
  {
    SE_Printf(vp.engine, "VPInitialise failed [%d (0x%08X) (vip %d)] %s\n", err, err, vp.vip, os);
    return err;
  }

  if ((err = VPExecute(&vp)) != 0)
  {
    SE_Printf(vp.engine, "VPExecute failed [%d (0x%08X) (vip %d)] %s\n", err, err, vp.vip, os);
    return err;
  }

  if ((err = VPFinalise(&vp)) != 0)
  {
    SE_Printf(vp.engine, "VPFinalise failed [%d (0x%08X) (vip %d)] %s\n", err, err, vp.vip, os);
    return err;
  }

  return vp.vrc;
}

SE_INT VPInitialiseOperands(SE_BYTE *voperands)
{
  SE_BYTE *voperand;
  SE_INT err;
  SE_INT i, n, indicator, qualifier;

  if ((err = VPVectorCount(voperands, &n)) != 0)
  {
    return err;
  }

  SE_XDTIntToNative(&n);

  for (i = 0; i < n; i++)
  {

    if ((err = VPVectorElement(voperands, i, &voperand)) != 0)
    {
      return err;
    }
 
    if ((err = VPVoperandIndicator(voperand, &indicator)) != 0)
    {
      return err;
    }

    SE_XDTIntToNative(&indicator);
    
    if ((err = VPVoperandQualifier(voperand, &qualifier)) != 0)
    {
      return err;
    }

    SE_XDTIntToNative(&qualifier);


    switch (indicator)
    {
    case VP_VOPERAND_SHORT:
      SE_XDTShortToNative(&voperand[VP_VOPERAND_QUALIFIER_OFFSET]);
      break;
    case VP_VOPERAND_INT:
      SE_XDTIntToNative(&voperand[VP_VOPERAND_QUALIFIER_OFFSET]);
      break;
    case VP_VOPERAND_FLOAT:
      SE_XDTFloatToNative(&voperand[VP_VOPERAND_QUALIFIER_OFFSET]);
      break;
    default:
		{
		}
    }
  }

  return VP_SUCCESS;
}

/*----------------------------
 * Convert a block of native code
 * (Scapa Engine Assembler) into
 * native SEA that can run on this machine
 * i.e. reorder necessary bytes in SEA
 *---------------------------*/
SE_INT SE_ConvertNativeBlock(SE_XBYTE* special) 
{
  SE_BYTE *element, *voperands;
  SE_INT err;
  SE_INT n, i, j, indicator;
  
  if ((err = VPVectorCount(special, &n)) != 0)
  {
    return err;
  }
  SE_XDTIntToNative(&n);

  for (i = 0, j = 0; i < n; i++) 
  {

    if ((err = VPVectorElement(special, i, &element)) != 0)
    {
      return err;
    }

    if ((err = VPElementIndicator(element, &indicator)) != 0)
    {
      return err;
    }

    SE_XDTIntToNative(&indicator);

    if ((indicator & VP_VOPERATION) == VP_VOPERATION)
    {
      if ((err = VPVoperationVoperands(element, &voperands)) != 0)
      {
        return err;
      }

      //
      // This was added to convert constants written into the program
      // the must only be converted once and so cannot be converted at runtime
      //
      VPInitialiseOperands(voperands);
    }
  }          


  return SUCCESS;
}


SE_INT VPInitialise(VP *vp)
{
  SE_BYTE *element, *voperands;
  SE_INT err;
  SE_INT i, j, n, count, indicator, qualifier, argument;
  SE_BYTE flag = FALSE;

  vp->vrc = VP_SUCCESS;

  vp->n_vregister = 0;
  vp->vregisters  = (SE_REFER *)NULL;

  vp->n_voperand  = 0;
  vp->voperands   = (SE_REFER *)NULL;

  if ((err = VPVectorCount(vp->vector, &n)) != 0)
  {
    SE_Printf(vp->engine, "VPVectorCount failed [%d]\n", err);
    return err;
  }
  SE_XDTIntToNative(&n);

  /*----------------------------------------
   * count arguments, registers and operands
   * check directives, verify operations ...
   *----------------------------------------*/

  for (i = 0, j = 0; i < n; i++)
  {
    if ((err = VPVectorElement(vp->vector, i, &element)) != 0)
    {
      SE_Printf(vp->engine, "VPVectorElement failed [%d]\n", err);
      return err;
    }

    if ((err = VPElementIndicator(element, &indicator)) != 0)
    {
      SE_Printf(vp->engine, "VPElementIndicator failed [%d]\n", err);
      return err;
    }

    SE_XDTIntToNative(&indicator);

    if ((indicator & VP_VOPERATION) == VP_VOPERATION)
    {
      if (flag == FALSE)
      {
	vp->vip = i;
	flag = TRUE;
      }

      if ((err = VPVoperationVoperands(element, &voperands)) != 0)
      {
	return err;
      }

      if ((err = VPVectorCount(voperands, &count)) != 0)
      {
	return err;
      }

SE_XDTIntToNative(&count);
      if (count > vp->n_voperand)
      {
	vp->n_voperand = count;
      }
    }
    else
    if (indicator == VP_VDIRECTIVE_VREGISTER)
    {
      if (flag == TRUE)
      {
        SE_Printf(vp->engine, "REGISTER after OPERATION\n");
      	return VP_ERROR_PROCEDURE;
      }

      if ((err = VPVregisterIndicator(element, &indicator)) != 0)
      {
	SE_Printf(vp->engine, "VPRegisterIndicator failed [%d]\n", err);
	return err;
      }

SE_XDTIntToNative(&indicator);

      argument  = indicator & VP_VREGISTER_VARGUMENT;
      indicator = indicator & ~ VP_VREGISTER_VARGUMENT;

      vp->n_vregister++;

      if (argument != FALSE)
      {
	j++;
      }
    }
    else
    if (indicator == VP_VDIRECTIVE_VLABEL)
    {
      if (flag == FALSE)
      {
        SE_Printf(vp->engine, "LABEL before OPERATION\n");
	return VP_ERROR_PROCEDURE;
      }
      
    }
    else
    if (indicator == VP_VDIRECTIVE_VEND)
    {
      /**/
    }
    else
    {
      SE_Printf(vp->engine, "Unknown element indicator %d at %d\n", indicator, i);
      return VP_ERROR_PROCEDURE;
    }
  }

  if (indicator != VP_VDIRECTIVE_VEND)
  {
    SE_Printf(vp->engine, "Missing END\n");
    return VP_ERROR_PROCEDURE;
  }

  if (vp->n_vregister > VP_VREGISTER_LIMIT)
  {
    return VP_ERROR_VREGISTER;
  }

  if (j != vp->n_vargument)
  {
    SE_Printf(vp->engine, "Formal arguments %d but actual arguments %d\n", j, vp->n_vargument);
    return VP_ERROR_VARGUMENT;
  }

  if (vp->n_voperand > VP_VOPERAND_LIMIT)
  {
    return VP_ERROR_VOPERAND_LIMIT_EXCEEDED;
  }

  /*----------------------------------------
   * allocate, initialise register array
   *----------------------------------------*/

  if ((err = SE_MemoryAlloc(vp->engine, sizeof(SE_REFER) * vp->n_vregister, (void **)&vp->vregisters)) != 0)
  {
    return err;
  }

  if ((err = SE_MemoryAlloc(vp->engine, sizeof(SE_INT) * vp->n_vregister, (void **)&vp->vregisters_vx)) != 0)
  {
    return err;
  }

  for (i = 0, j = 0; i < vp->n_vregister; i++)
  {
    if ((err = VPVectorElement(vp->vector, i, &element)) != 0)
    {
      SE_Printf(vp->engine, "VPVectorElement failed [%d]\n", err);
      return err;
    }

    if ((err = VPElementIndicator(element, &indicator)) != 0)
    {
      SE_Printf(vp->engine, "VPElementIndicator failed [%d]\n", err);
      return err;
    }

    SE_XDTIntToNative(&indicator);

    if (indicator != VP_VDIRECTIVE_VREGISTER)
    {
      SE_Printf(vp->engine, "Expected REGISTER but found %d\n", indicator);
      return VP_ERROR_PROCEDURE;
    }

    if ((err = VPVregisterIndicator(element, &indicator)) != 0)
    {
      SE_Printf(vp->engine, "VPRegisterIndicator failed [%d]\n", err);
      return err;
    }

    SE_XDTIntToNative(&indicator);
    
    argument  = indicator & VP_VREGISTER_VARGUMENT;
    indicator = indicator & ~ VP_VREGISTER_VARGUMENT;

    switch (indicator)
    {
      case SE_BYTE_T:
      {
        vp->vregisters[i].type = SE_BYTE_T;

        if (argument == FALSE)
        {
          if ((err = SE_MemoryAlloc(vp->engine, sizeof(SE_BYTE), &vp->vregisters[i].pvalue)) != 0)
          {
            return err;
          }

          *(SE_BYTE *)vp->vregisters[i].pvalue = (SE_BYTE)0;
        }
        else 
        {
          if (vp->varguments[j].type != vp->vregisters[i].type)
          {
            SE_Printf(vp->engine, "Formal %d type %d but actual %d type %d\n", i,vp->vregisters[i].type, j, vp->varguments[j].type);
            return VP_ERROR_VARGUMENT;
          }

          vp->vregisters[i].pvalue = vp->varguments[j++].pvalue;
        }

        vp->vregisters_vx[i] = VP_VREGISTER_VX_UNKNOWN;
        break;
      }
      case SE_SHORT_T:
      {
	vp->vregisters[i].type = SE_SHORT_T;

	if (argument == FALSE)
	{
	  if ((err = SE_MemoryAlloc(vp->engine, sizeof(SE_SHORT), &vp->vregisters[i].pvalue)) != 0)
	  {
	    return err;
	  }

	  *(SE_SHORT *)vp->vregisters[i].pvalue = (SE_SHORT)0;
	}
	else
	{
	  if (vp->varguments[j].type != vp->vregisters[i].type)
	  {
	    SE_Printf(vp->engine, "Formal %d type %d but actual %d type %d\n", i, vp->vregisters[i].type, j, vp->varguments[j].type);
	    return VP_ERROR_VARGUMENT;
	  }

	  vp->vregisters[i].pvalue = vp->varguments[j++].pvalue;
	}

	vp->vregisters_vx[i] = VP_VREGISTER_VX_UNKNOWN;
	break;
      }
      case SE_INT_T:
      {
	vp->vregisters[i].type = SE_INT_T;

	if (argument == FALSE)
	{
	  if ((err = SE_MemoryAlloc(vp->engine, sizeof(SE_INT), &vp->vregisters[i].pvalue)) != 0)
	  {
	    return err;
	  }

	  *(SE_INT *)vp->vregisters[i].pvalue = (SE_INT)0;
	}
	else
	{
	  if (vp->varguments[j].type != vp->vregisters[i].type)
	  {
	    SE_Printf(vp->engine, "Formal %d type %d but actual %d type %d\n", i, vp->vregisters[i].type, j, vp->varguments[j].type);
	    return VP_ERROR_VARGUMENT;
	  }

	  vp->vregisters[i].pvalue = vp->varguments[j++].pvalue;
	}
	
	vp->vregisters_vx[i] = VP_VREGISTER_VX_UNKNOWN;
	break;
      }
      case SE_LONG_T:
      {
	vp->vregisters[i].type = SE_LONG_T;

	if (argument == FALSE)
	{
	  if ((err = SE_MemoryAlloc(vp->engine, sizeof(SE_LONG), &vp->vregisters[i].pvalue)) != 0)
	  {
	    return err;
	  }

	  *(SE_LONG *)vp->vregisters[i].pvalue = (SE_LONG)0;
	}
	else
	{
	  if (vp->varguments[j].type != vp->vregisters[i].type)
	  {
	    SE_Printf(vp->engine, "Formal %d type %d but actual %d type %d\n", i, vp->vregisters[i].type, j, vp->varguments[j].type);
	    return VP_ERROR_VARGUMENT;
	  }

	  vp->vregisters[i].pvalue = vp->varguments[j++].pvalue;
	}
	  
	vp->vregisters_vx[i] = VP_VREGISTER_VX_UNKNOWN;
	break;
      }
      case SE_FLOAT_T:
      {
	vp->vregisters[i].type = SE_FLOAT_T;
	  
	if (argument == FALSE)
	{
	  if ((err = SE_MemoryAlloc(vp->engine, sizeof(SE_FLOAT), &vp->vregisters[i].pvalue)) != 0)
	  {
	    return err;
	  }

	  *(SE_FLOAT *)vp->vregisters[i].pvalue = (SE_FLOAT)0;
	}
	else
	{
	  if (vp->varguments[j].type != vp->vregisters[i].type)
	  {
	    SE_Printf(vp->engine, "Formal %d type %d but actual %d type %d\n", i, vp->vregisters[i].type, j, vp->varguments[j].type);
	    return VP_ERROR_VARGUMENT;
	  }

	  vp->vregisters[i].pvalue = vp->varguments[j++].pvalue;
	}
	
	vp->vregisters_vx[i] = VP_VREGISTER_VX_UNKNOWN;
	break;
      }
      case SE_DOUBLE_T:
      {
	vp->vregisters[i].type = SE_DOUBLE_T;

	if (argument == FALSE)
	{
	  if ((err = SE_MemoryAlloc(vp->engine, sizeof(SE_DOUBLE), &vp->vregisters[i].pvalue)) != 0)
	  {
	    return err;
	  }

	  *(SE_DOUBLE *)vp->vregisters[i].pvalue = (SE_DOUBLE)0;
	}
	else
	{
	  if (vp->varguments[j].type != vp->vregisters[i].type)
	  {
	    SE_Printf(vp->engine, "Formal %d type %d but actual %d type %d\n", i, vp->vregisters[i].type, j, vp->varguments[j].type);
	    return VP_ERROR_VARGUMENT;
	  }

	  vp->vregisters[i].pvalue = vp->varguments[j++].pvalue;
	}

	vp->vregisters_vx[i] = VP_VREGISTER_VX_UNKNOWN;
	break;
      }
      case SE_OPAQUE_T:
      {
	vp->vregisters[i].type = SE_OPAQUE_T;

	if (argument == FALSE)
	{
	  if ((err = SE_MemoryAlloc(vp->engine, sizeof(SE_OPAQUE), &vp->vregisters[i].pvalue)) != 0)
	  {
	    return err;
	  }

	  *(SE_OPAQUE *)vp->vregisters[i].pvalue = (SE_OPAQUE)NULL;
	}
	else
	{
	  if (vp->varguments[j].type != vp->vregisters[i].type)
	  {
	    SE_Printf(vp->engine, "Formal %d type %d but actual %d type %d\n", i, vp->vregisters[i].type, j, vp->varguments[j].type);
	    return VP_ERROR_VARGUMENT;
	  }

	  vp->vregisters[i].pvalue = vp->varguments[j++].pvalue;
	}
	  
	vp->vregisters_vx[i] = VP_VREGISTER_VX_UNKNOWN;
	break;
      }
      case SE_STRING_T:
      {
	    SE_STRING *s;

	    vp->vregisters[i].type = SE_STRING_T;

	    if ((err = VPVregisterQualifier(element, &qualifier)) != 0)
	    {
	      SE_Printf(vp->engine, "VPRegisterQualifier failed [%d]\n", err);
	      return err;
	    }

	    if (argument == FALSE)
	    {
	      if ((err = SE_MemoryAlloc(vp->engine, sizeof(SE_STRING) + qualifier, (void **)&s)) != 0)
	      {
	        return err;
	      }

	      s->size = 1 + qualifier;
	      memset(s->data, 0, s->size);
	    
	      vp->vregisters[i].pvalue = s;

	    }
	    else
	    {
	      if (vp->varguments[j].type != vp->vregisters[i].type)
	      {
	        SE_Printf(vp->engine, "Formal %d type %d but actual %d type %d\n", i, vp->vregisters[i].type, j, vp->varguments[j].type);
	        return VP_ERROR_VARGUMENT;
	      }

	      s = (SE_STRING *)vp->varguments[j++].pvalue;

	      if (s->size < qualifier)
	      {
	        return VP_ERROR_VARGUMENT;
	      }

	      vp->vregisters[i].pvalue = s;
	    }

	    vp->vregisters_vx[i] = strlen(s->data);

	    break;
      }
      case SE_SPAWN_T:
      {
	vp->vregisters[i].type = SE_SPAWN_T;

	if (argument == FALSE)
	{
	  if ((err = SE_MemoryAlloc(vp->engine, sizeof(SE_SPAWN), &vp->vregisters[i].pvalue)) != 0)
	  {
	    return err;
	  }

	  *(SE_SPAWN *)vp->vregisters[i].pvalue = (SE_SPAWN)(-1);
	}
	else
	{
	  if (vp->varguments[j].type != vp->vregisters[i].type)
	  {
	    SE_Printf(vp->engine, "Formal %d type %d but actual %d type %d\n", i, vp->vregisters[i].type, j, vp->varguments[j].type);
	    return VP_ERROR_VARGUMENT;
	  }

	  vp->vregisters[i].pvalue = vp->varguments[j++].pvalue;
	}

	vp->vregisters_vx[i] = VP_VREGISTER_VX_UNKNOWN;
	break;
      }
      case SE_SEMAPHORE_T:
      {
	vp->vregisters[i].type = SE_SEMAPHORE_T;
	
	if (argument == FALSE)
	{
	  if ((err = SE_MemoryAlloc(vp->engine, sizeof(SE_SEMAPHORE), &vp->vregisters[i].pvalue)) != 0)
	  {
	    return err;
	  }

	  *(SE_SEMAPHORE *)vp->vregisters[i].pvalue = (SE_SEMAPHORE)(-1);
	}
	else
	{
	  if (vp->varguments[j].type != vp->vregisters[i].type)
	  {
	    SE_Printf(vp->engine, "Formal %d type %d but actual %d type %d\n", i, vp->vregisters[i].type, j, vp->varguments[j].type);
	    return VP_ERROR_VARGUMENT;
	  }
	  vp->vregisters[i].pvalue = vp->varguments[j++].pvalue;
	}
	
	vp->vregisters_vx[i] = VP_VREGISTER_VX_UNKNOWN;
	break;
      }
      case SE_VARIABLE_T:
      {
	vp->vregisters[i].type = SE_VARIABLE_T;

	if (argument == FALSE)
	{
	  if ((err = SE_MemoryAlloc(vp->engine, sizeof(SE_VARIABLE), &vp->vregisters[i].pvalue)) != 0)
	  {
	    return err;
	  }

	  *(SE_VARIABLE *)vp->vregisters[i].pvalue = (SE_VARIABLE)(-1);
	}
	else
	{
	  if (vp->varguments[j].type != vp->vregisters[i].type)
	  {
	    SE_Printf(vp->engine, "Formal %d type %d but actual %d type %d\n", i, vp->vregisters[i].type, j, vp->varguments[j].type);
	    return VP_ERROR_VARGUMENT;
	  }

	  vp->vregisters[i].pvalue = vp->varguments[j++].pvalue;
	}
	
	vp->vregisters_vx[i] = VP_VREGISTER_VX_UNKNOWN;
	break;
      }
      case SE_BLOCK_T:
      {
	    vp->vregisters[i].type = SE_BLOCK_T;

	    if (argument == FALSE)
	    {
          vp->vregisters[i].pvalue = (SE_BLOCK *)NULL;
	    }
	    else
	    {
	      if (vp->varguments[j].type != vp->vregisters[i].type)
	      {
	        SE_Printf(vp->engine, "Formal %d type %d but actual %d type %d\n", i, vp->vregisters[i].type, j, vp->varguments[j].type);
	        return VP_ERROR_VARGUMENT;
	      }

          vp->vregisters[i].pvalue = (SE_BLOCK *)vp->varguments[j++].pvalue;
	    }

	    vp->vregisters_vx[i] = VP_VREGISTER_VX_UNKNOWN;
	    break;
      }
      default:
      {
       SE_Printf(vp->engine, "Invalid REGISTER indicator %d\n", indicator);
       return VP_ERROR_VREGISTER;
      }
    }
  }

  /*----------------------------------------
   * allocate, initialise operand array
   *----------------------------------------*/

  if ((err = SE_MemoryAlloc(vp->engine, sizeof(SE_REFER) * vp->n_voperand, (void **)&vp->voperands)) != 0)
  {
    return err;
  }

  if ((err = SE_MemoryAlloc(vp->engine, sizeof(SE_INT *) * vp->n_voperand, (void **)&vp->voperands_ix)) != 0)
  {
    return err;
  }

  vp->count = 0;

  for (i = 0; i < vp->n_voperand; i++)
  {
    vp->voperands_ix[i]     = NONE;
    vp->voperands[i].type   = SE_UNDEF_T;
    vp->voperands[i].pvalue = (SE_OPAQUE)(NULL);
  }

  /*----------------------------------------
   * complete with success
   *----------------------------------------*/


  return VP_SUCCESS;
}

SE_INT VPFinalise(VP *vp)
{
  SE_BYTE *element;
  SE_INT err;
  SE_INT i, indicator, argument;

  /*----------------------------------------
   * deallocate register array
   *----------------------------------------*/

  for (i = 0; i < vp->n_vregister; i++)
  {
    if ((err = VPVectorElement(vp->vector, i, &element)) != 0)
    {
      return err;
    }

    if ((err = VPVregisterIndicator(element, &indicator)) != 0)
    {
      return err;
    }

    SE_XDTIntToNative(&indicator);

    argument  = indicator & VP_VREGISTER_VARGUMENT;
    indicator = indicator & ~ VP_VREGISTER_VARGUMENT;

    if (argument == FALSE)
    {
      if (vp->vregisters[i].type == SE_UNDEF_T)
      {
          /* nonce value type */
      }
      else
      if (vp->vregisters[i].type == SE_UNDEF_T)
      {
          /* pure reference type */
      }
      else
      {
          /* assume value type */

	      if ((err = SE_MemoryFree(vp->engine, &vp->vregisters[i].pvalue)) != 0)
	      {
	          return err;
	      }
      }
    }
  }

  if (vp->n_vregister != 0)
  {
    if ((err = SE_MemoryFree(vp->engine, (void **)&vp->vregisters)) != 0)
    {
      return err;
    }

    if ((err = SE_MemoryFree(vp->engine, (void **)&vp->vregisters_vx)) != 0)
    {
      return err;
    }
  }

  /*----------------------------------------
   * deallocate operand array
   *----------------------------------------*/

  if (vp->n_voperand != 0)
  {
    if ((err = SE_MemoryFree(vp->engine, (void **)&vp->voperands)) != 0)
    {
      return err;
    }

    if ((err = SE_MemoryFree(vp->engine, (void **)&vp->voperands_ix)) != 0)
    {
      return err;
    }
  }

  /*----------------------------------------
   * complete with success
   *----------------------------------------*/

  return VP_SUCCESS;
}

SE_INT VPExecute(VP *vp)
{
  SE_BYTE *element;
  SE_INT err;
  SE_INT indicator;

  for (;;)
  {
    if ((err = VPVectorElement(vp->vector, vp->vip, &element)) != 0)
    {
      return err;
    }

    if ((err = VPElementIndicator(element, &indicator)) != 0)
    {
      return err;
    }

    SE_XDTIntToNative(&indicator);

    /*SE_Printf(vp->engine, "VP %d %08X", vp->vip, indicator);*/

    if ((indicator & VP_VOPERATION) == VP_VOPERATION)
    {
      if ((err = VPVoperation(vp, element)) != 0)
      {
    	return err;
      }

      if (vp->vip == (SE_SHORT)(-1))
      {
	    break;
      }
    }
    else
    if ((indicator & VP_VDIRECTIVE) == VP_VDIRECTIVE)
    {
      switch (indicator)
      {
      case VP_VDIRECTIVE_VLABEL:
	    break;
      case VP_VDIRECTIVE_VREGISTER:
	    return VP_ERROR_PROCEDURE;
	    break;
      case VP_VDIRECTIVE_VEND:
	    return VP_SUCCESS;
	    break;
      default:
	    return VP_ERROR_PROCEDURE;
      }
    }
    else
    {
      return VP_ERROR_PROCEDURE;
    }

    vp->vip++;
  }
  return VP_SUCCESS;
}

SE_INT VPVectorCount(SE_BYTE *vector, SE_INT *count)
{
  *count = SE_XDTIntToAligned(count,&vector[VP_VECTOR_NELEMENT_OFFSET]);
//  *count = *(SE_INT *)&vector[VP_VECTOR_NELEMENT_OFFSET];

  return VP_SUCCESS;
}

SE_INT VPVectorElement(SE_BYTE *vector, SE_INT index, SE_BYTE **element)
{
  int offset;

  offset = SE_XDTIntToAligned(&offset,&vector[VP_VECTOR_ELEMENTS_OFFSET + (index * sizeof(SE_INT))]);
  SE_XDTIntToNative(&offset);
//  offset = *(SE_INT *)&vector[VP_VECTOR_ELEMENTS_OFFSET + (index * sizeof(SE_INT))];
  *element = &vector[offset];

  return VP_SUCCESS;
}

SE_INT VPElementIndicator(SE_BYTE *element, SE_INT *indicator)
{
  *indicator = SE_XDTIntToAligned(indicator,&element[VP_ELEMENT_INDICATOR_OFFSET]);
//  *indicator = *(SE_INT *)&element[VP_ELEMENT_INDICATOR_OFFSET];
  
  return VP_SUCCESS;
}

SE_INT VPVregisterIndicator(SE_BYTE *element, SE_INT *indicator)
{
  *indicator = SE_XDTIntToAligned(indicator,&element[VP_VREGISTER_INDICATOR_OFFSET]);
//  *indicator = *(SE_INT *)&element[VP_VREGISTER_INDICATOR_OFFSET];
  return VP_SUCCESS;
}

SE_INT VPVregisterQualifier(SE_BYTE *element, SE_INT *qualifier)
{
  *qualifier = SE_XDTIntToAligned(qualifier,&element[VP_VREGISTER_QUALIFIER_OFFSET]);
//  *qualifier = *(SE_INT *)&element[VP_VREGISTER_QUALIFIER_OFFSET];
  
  return VP_SUCCESS;
}

SE_INT VPVoperationVopcode(SE_BYTE *element, SE_INT *vopcode)
{
  *vopcode = SE_XDTIntToAligned(vopcode,&element[VP_VOPERATION_VOPCODE_OFFSET]);
//  *vopcode = *(SE_INT *)&element[VP_VOPERATION_VOPCODE_OFFSET];
  
  return VP_SUCCESS;
}

SE_INT VPVoperationVoperands(SE_BYTE *element, SE_BYTE **voperands)
{
  *voperands = &element[VP_VOPERATION_VOPERANDS_OFFSET];
  return VP_SUCCESS;
}

SE_INT VPVoperandIndicator(SE_BYTE *element, SE_INT *indicator)
{
  *indicator = SE_XDTIntToAligned(indicator,&element[VP_VOPERAND_INDICATOR_OFFSET]);
//  *indicator = *(SE_INT *)&element[VP_VOPERAND_INDICATOR_OFFSET];
  
  return VP_SUCCESS;
}

SE_INT VPVoperandQualifier(SE_BYTE *element, SE_INT *qualifier)
{
  *qualifier = SE_XDTIntToAligned(qualifier,&element[VP_VOPERAND_QUALIFIER_OFFSET]);
//  *qualifier = *(SE_INT *)&element[VP_VOPERAND_QUALIFIER_OFFSET];
  
  return VP_SUCCESS;
}

SE_INT VPVoperation(VP *vp, SE_BYTE *voperation)
{
  SE_INT err;
  SE_INT opcode;
  SE_BYTE *operands;

  if ((err = VPVoperationVopcode(voperation, &opcode)) != 0)
  {
    return err;
  }

  SE_XDTIntToNative(&opcode);

  if ((err = VPVoperationVoperands(voperation, &operands)) != 0)
  {
    return err;
  }

  if ((err = VPVoperands(vp, operands)) != 0)
  {
    return err;
  }

  switch (opcode)
  {
  case VP_VOPERATION_NOOP:
    err = VPnoop(vp);
    break;
  case VP_VOPERATION_NULL:
    err = VPnull(vp);
    break;
  case VP_VOPERATION_COPY:
    err = VPcopy(vp);
    break;
  case VP_VOPERATION_CAST:
    err = VPcast(vp);
    break;
  case VP_VOPERATION_ADD:
    err = VPadd(vp);
    break;
  case VP_VOPERATION_SUB:
    err = VPsub(vp);
    break;
  case VP_VOPERATION_MUL:
    err = VPmul(vp);
    break;
  case VP_VOPERATION_DIV:
    err = VPdiv(vp);
    break;
  case VP_VOPERATION_REM:
    err = VPrem(vp);
    break;
  case VP_VOPERATION_NEG:
    err = VPneg(vp);
    break;
  case VP_VOPERATION_SHIFT:
    err = VPshift(vp);
    break;
  case VP_VOPERATION_AND:
    err = VPand(vp);
    break;
  case VP_VOPERATION_OR:
    err = VPor(vp);
    break;
  case VP_VOPERATION_XOR:
    err = VPxor(vp);
    break;
  case VP_VOPERATION_NOT:
    err = VPnot(vp);
    break;
  case VP_VOPERATION_CAT:
    err = VPcat(vp);
    break;
  case VP_VOPERATION_EQ:
    err = VPeq(vp);
    break;
  case VP_VOPERATION_GT:
    err = VPgt(vp);
    break;
  case VP_VOPERATION_LT:
    err = VPlt(vp);
    break;
  case VP_VOPERATION_GE:
    err = VPge(vp);
    break;
  case VP_VOPERATION_LE:
    err = VPle(vp);
    break;
  case VP_VOPERATION_NEQ:
    err = VPneq(vp);
    break;
  case VP_VOPERATION_JUMP:
    err = VPjump(vp);
    break;
  case VP_VOPERATION_SKIP:
    err = VPskip(vp);
    break;
  case VP_VOPERATION_UNIFORM:
    err = VPuniform(vp);
    break;
  case VP_VOPERATION_NORMAL:
    err = VPnormal(vp);
    break;
  case VP_VOPERATION_DEBUG:
    err = VPdebug(vp);
    break;
  case VP_VOPERATION_PRINT:
    err = VPprint(vp);
    break;
  case VP_VOPERATION_CALL:
    err = VPcall(vp);
    break;
  case VP_VOPERATION_RET:
    err = VPret(vp);
    break;
  case VP_VOPERATION_INDEX:
    err = VPindex(vp);
    break;
  case VP_VOPERATION_TRACE:
    err = VPtrace(vp);
    break;
  case VP_VOPERATION_TRACEH:
    err = VPtraceh(vp);
    break;
  case VP_VOPERATION_READTIMER:
    err = VPreadtimer(vp);
    break;
  case VP_VOPERATION_WAITTIMER:
    err = VPwaittimer(vp);
    break;
  case VP_VOPERATION_FETCH:
    err = VPfetch(vp);
    break;
  case VP_VOPERATION_STORE:
    err = VPstore(vp);
    break;
  case VP_VOPERATION_SIGNAL:
    err = VPsignal(vp);
    break;
  case VP_VOPERATION_WAIT:
    err = VPwait(vp);
    break;
  case VP_VOPERATION_ATTACH:
    err = VPattach(vp);
    break;
  case VP_VOPERATION_DETACH:
    err = VPdetach(vp);
    break;
  case VP_VOPERATION_CREATE:
    err = VPcreate(vp);
    break;
  case VP_VOPERATION_DELETE:
    err = VPdelete(vp);
    break;
    
  default:
    SE_Printf(vp->engine,"Unrecognised Opcode:%08X\n",opcode);
    return VP_ERROR_VOPERATION;
  }

  if (err != 0)
  {
    return err;
  }

  return VP_SUCCESS;
}

SE_INT VPVoperands(VP *vp, SE_BYTE *voperands)
{
  SE_BYTE *voperand;
  SE_INT err;
  SE_INT i, n, indicator, qualifier;
  SE_XLONG alignfix;

  if ((err = VPVectorCount(voperands, &n)) != 0)
  {
    return err;
  }

  SE_XDTIntToNative(&n);
  
  vp->count = n;

  for (i = 0; i < n; i++)
  {

    if ((err = VPVectorElement(voperands, i, &voperand)) != 0)
    {
      return err;
    }
 
    if ((err = VPVoperandIndicator(voperand, &indicator)) != 0)
    {
      return err;
    }

    SE_XDTIntToNative(&indicator);
    
    if ((err = VPVoperandQualifier(voperand, &qualifier)) != 0)
    {
      return err;
    }

    SE_XDTIntToNative(&qualifier);

    switch (indicator)
    {
    case VP_VOPERAND_BYTE:
      vp->voperands[i].type = SE_BYTE_T;
      vp->voperands[i].pvalue = &voperand[VP_VOPERAND_QUALIFIER_OFFSET];
      vp->voperands_ix[i] = NONE;
      break;
    case VP_VOPERAND_SHORT:
      vp->voperands[i].type = SE_SHORT_T;
      vp->voperands[i].pvalue = &voperand[VP_VOPERAND_QUALIFIER_OFFSET];
//      SE_XDTShortToNative(&voperand[VP_VOPERAND_QUALIFIER_OFFSET]);
      vp->voperands_ix[i] = NONE;
      break;
    case VP_VOPERAND_INT:
      vp->voperands[i].type = SE_INT_T;
      vp->voperands[i].pvalue = &voperand[VP_VOPERAND_QUALIFIER_OFFSET];
//      SE_XDTIntToNative(&voperand[VP_VOPERAND_QUALIFIER_OFFSET]);
      vp->voperands_ix[i] = NONE;
      break;
    case VP_VOPERAND_FLOAT:
      vp->voperands[i].type = SE_FLOAT_T;
      vp->voperands[i].pvalue = &voperand[VP_VOPERAND_QUALIFIER_OFFSET];
//      SE_XDTFloatToNative(&voperand[VP_VOPERAND_QUALIFIER_OFFSET]);
      vp->voperands_ix[i] = NONE;
      break;
    case VP_VOPERAND_VREGISTER_VREGISTER:
      switch (vp->vregisters[qualifier].type)
      {
      case SE_BYTE_T:
	    qualifier = (SE_INT)*(SE_BYTE *)vp->vregisters[qualifier].pvalue;
	    break;
      case SE_SHORT_T:
	    qualifier = (SE_INT)SE_XDTShortToAligned((SE_XSHORT*)&alignfix,vp->vregisters[qualifier].pvalue);
//	    qualifier = (SE_INT)*(SE_SHORT *)vp->vregisters[qualifier].pvalue;
	    break;
      case SE_INT_T:
	    qualifier = (SE_INT)SE_XDTIntToAligned((SE_XINT*)&alignfix,vp->vregisters[qualifier].pvalue);
//	    qualifier = (SE_INT)*(SE_INT *)vp->vregisters[qualifier].pvalue;
	    break;
      case SE_LONG_T:
	    qualifier = (SE_INT)SE_XDTLongToAligned((SE_XLONG*)&alignfix,vp->vregisters[qualifier].pvalue);
//	    qualifier = (SE_INT)*(SE_LONG *)vp->vregisters[qualifier].pvalue;
	    break;
      default:
	    return VP_ERROR_VOPERAND_UNRECOGNISED_TYPE;
      }
      /* fall thru */
    case VP_VOPERAND_VREGISTER:
      vp->voperands[i] = vp->vregisters[qualifier];
      vp->voperands_ix[i] = qualifier;
      break;
    case VP_VOPERAND_CONSTANT_VREGISTER:
      switch (vp->vregisters[qualifier].type)
      {
      case SE_BYTE_T:
	    qualifier = (SE_INT)*(SE_BYTE *)vp->vregisters[qualifier].pvalue;
	    break;
      case SE_SHORT_T:
	    qualifier = (SE_INT)SE_XDTShortToAligned((SE_XSHORT*)&alignfix,vp->vregisters[qualifier].pvalue);
//	    qualifier = (SE_INT)*(SE_SHORT *)vp->vregisters[qualifier].pvalue;
	    break;
      case SE_INT_T:
	    qualifier = (SE_INT)SE_XDTIntToAligned((SE_XINT*)&alignfix,vp->vregisters[qualifier].pvalue);
//	    qualifier = (SE_INT)*(SE_INT *)vp->vregisters[qualifier].pvalue;
	    break;
      case SE_LONG_T:
	    qualifier = (SE_INT)SE_XDTLongToAligned((SE_XLONG*)&alignfix,vp->vregisters[qualifier].pvalue);
//	    qualifier = (SE_INT)*(SE_LONG *)vp->vregisters[qualifier].pvalue;
	    break;
      default:
	    return VP_ERROR_VOPERAND_UNRECOGNISED_TYPE;
      }
      /* fall thru */
    case VP_VOPERAND_CONSTANT:
      if ((err = SE_Constant(vp->engine, qualifier, &vp->voperands[i])) != 0)
      {
	    return err;
      }
      vp->voperands_ix[i] = NONE;
      break;
    case VP_VOPERAND_MANIFEST_VREGISTER:
      switch (vp->vregisters[qualifier].type)
      {
      case SE_BYTE_T:
	    qualifier = (SE_INT)*(SE_BYTE *)vp->vregisters[qualifier].pvalue;
	    break;
      case SE_SHORT_T:
	    qualifier = (SE_INT)SE_XDTShortToAligned((SE_XSHORT*)&alignfix,vp->vregisters[qualifier].pvalue);
//	    qualifier = (SE_INT)*(SE_SHORT *)vp->vregisters[qualifier].pvalue;
	    break;
      case SE_INT_T:
	    qualifier = (SE_INT)SE_XDTIntToAligned((SE_XINT*)&alignfix,vp->vregisters[qualifier].pvalue);
//	    qualifier = (SE_INT)*(SE_INT *)vp->vregisters[qualifier].pvalue;
	    break;
      case SE_LONG_T:
	    qualifier = (SE_INT)SE_XDTLongToAligned((SE_XLONG*)&alignfix,vp->vregisters[qualifier].pvalue);
//	    qualifier = (SE_INT)*(SE_LONG *)vp->vregisters[qualifier].pvalue;
	    break;
      default:
	    return VP_ERROR_VOPERAND_UNRECOGNISED_TYPE;
      }
      /* fall thru */
    case VP_VOPERAND_MANIFEST:
      if ((err = SE_Manifest(vp->engine, qualifier, &vp->voperands[i])) != 0)
      {
	    return err;
      }
      vp->voperands_ix[i] = NONE;
      break;
    default:
      return VP_ERROR_VOPERAND_UNRECOGNISED_OPERAND_TYPE;
    }
  }

  return VP_SUCCESS;
}

SE_INT VPnoop(VP *vp)
{

  if (vp->count != 0)
  {
    return VP_ERROR_VOPERAND_VPNOOP;
  }

  return VP_SUCCESS;
}

SE_INT VPnull(VP *vp)
{
  SE_XLONG nullfix = 0;

  if (vp->count != 1)
  {
    return VP_ERROR_VOPERAND_VPNULL;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPNULL;
  }

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)0;
      break;
    case SE_SHORT_T:
      memcpy(vp->voperands[0].pvalue,&nullfix,sizeof(SE_SHORT));
//      *(SE_SHORT *)vp->voperands[0].pvalue = (SE_SHORT)0;
      break;
    case SE_INT_T:
      memcpy(vp->voperands[0].pvalue,&nullfix,sizeof(SE_INT));
//      *(SE_INT *)vp->voperands[0].pvalue = (SE_INT)0;
      break;
    case SE_LONG_T:
      memcpy(vp->voperands[0].pvalue,&nullfix,sizeof(SE_LONG));
//      *(SE_LONG *)vp->voperands[0].pvalue = (SE_LONG)0;
      break;
    case SE_FLOAT_T:
      memcpy(vp->voperands[0].pvalue,&nullfix,sizeof(SE_FLOAT));
//      *(SE_FLOAT *)vp->voperands[0].pvalue = (SE_FLOAT)0;
      break;
    case SE_DOUBLE_T:
      memcpy(vp->voperands[0].pvalue,&nullfix,sizeof(SE_DOUBLE));
//      *(SE_DOUBLE *)vp->voperands[0].pvalue = (SE_DOUBLE)0;
      break;
    case SE_OPAQUE_T:
      *(SE_OPAQUE *)vp->voperands[0].pvalue = (SE_OPAQUE)0;
      break;
    case SE_STRING_T:
      {
	      SE_STRING *s0 = (SE_STRING *)vp->voperands[0].pvalue;

	      *(char *)s0->data = (char )0;

	      if (vp->voperands_ix[0] != NONE)
	      {
	          vp->vregisters_vx[vp->voperands_ix[0]] = 0;
	      }
      }
      break;
    case SE_SPAWN_T:
      *(SE_SPAWN *)vp->voperands[0].pvalue = (SE_SPAWN)(-1);
      break;
    case SE_SEMAPHORE_T:
      *(SE_SEMAPHORE *)vp->voperands[0].pvalue = (SE_SEMAPHORE)(-1);
      break;
    case SE_VARIABLE_T:
      *(SE_VARIABLE *)vp->voperands[0].pvalue = (SE_VARIABLE)(-1);
      break;
    case SE_BLOCK_T:
      {
          if (vp->voperands_ix[0] != NONE)
          {
              vp->vregisters[vp->voperands_ix[0]].pvalue = (SE_BLOCK *)NULL;
          }
      }
      break;
    default:
      return VP_ERROR_VOPERAND_VPNULL; 
  }

  return VP_SUCCESS;
}

SE_INT VPcopy(VP *vp)
{
  if (vp->count != 2)
  {
    return VP_ERROR_VOPERAND_VPCOPY;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPCOPY;
  }

  if (vp->voperands[1].type != vp->voperands[0].type)
  {
    return VP_ERROR_VOPERAND_VPCOPY;
  }

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      memcpy(vp->voperands[0].pvalue,vp->voperands[1].pvalue,sizeof(SE_BYTE));
//      *(SE_BYTE *)vp->voperands[0].pvalue = *(SE_BYTE *)vp->voperands[1].pvalue;
      break;
    case SE_SHORT_T:
      memcpy(vp->voperands[0].pvalue,vp->voperands[1].pvalue,sizeof(SE_SHORT));
//      *(SE_SHORT *)vp->voperands[0].pvalue = *(SE_SHORT *)vp->voperands[1].pvalue;
      break;
    case SE_INT_T:
      memcpy(vp->voperands[0].pvalue,vp->voperands[1].pvalue,sizeof(SE_INT));
//      *(SE_INT *)vp->voperands[0].pvalue = *(SE_INT *)vp->voperands[1].pvalue;
      break;
    case SE_LONG_T:
      memcpy(vp->voperands[0].pvalue,vp->voperands[1].pvalue,sizeof(SE_LONG));
//      *(SE_LONG *)vp->voperands[0].pvalue = *(SE_LONG *)vp->voperands[1].pvalue;
      break;
    case SE_FLOAT_T:
      memcpy(vp->voperands[0].pvalue,vp->voperands[1].pvalue,sizeof(SE_FLOAT));
//      *(SE_FLOAT *)vp->voperands[0].pvalue = *(SE_FLOAT *)vp->voperands[1].pvalue;
      break;
    case SE_DOUBLE_T:
      memcpy(vp->voperands[0].pvalue,vp->voperands[1].pvalue,sizeof(SE_DOUBLE));
//      *(SE_DOUBLE *)vp->voperands[0].pvalue = *(SE_DOUBLE *)vp->voperands[1].pvalue;
      break;
    case SE_OPAQUE_T:
      *(SE_OPAQUE *)vp->voperands[0].pvalue = *(SE_OPAQUE *)vp->voperands[1].pvalue;
      break;
    case SE_STRING_T:
      {
	    SE_STRING *s0 = (SE_STRING *)vp->voperands[0].pvalue;
	    SE_STRING *s1 = (SE_STRING *)vp->voperands[1].pvalue;
        int l1 = VP_VREGISTER_VX_UNKNOWN;

	    if (vp->voperands_ix[1] != NONE)
	    {
	        l1 = vp->vregisters_vx[vp->voperands_ix[1]];
	    }

	    if (l1 < 0)
	    {
	        l1 = strlen(s1->data);
	    }

        if (! ((l1 + 1) < s0->size))
        {
            SE_Printf(vp->engine, "VPcopy: String overflow ! ((%d + 1) < %d)", l1, s0->size);
            return VP_ERROR_VOPERAND_VPCOPY;
        }

        memcpy(s0->data, s1->data, l1 + 1);

	    if (vp->voperands_ix[0] != NONE)
	    {
	        vp->vregisters_vx[vp->voperands_ix[0]] = l1;
	    }
      }
      break;
    case SE_SPAWN_T:
      *(SE_SPAWN *)vp->voperands[0].pvalue = *(SE_SPAWN *)vp->voperands[1].pvalue ;
      break;
    case SE_SEMAPHORE_T:
      *(SE_SEMAPHORE *)vp->voperands[0].pvalue = *(SE_SEMAPHORE *)vp->voperands[1].pvalue;
      break;
    case SE_VARIABLE_T:
      *(SE_VARIABLE *)vp->voperands[0].pvalue = *(SE_VARIABLE *)vp->voperands[1].pvalue;
      break;
    case SE_BLOCK_T:
      {
          if (vp->voperands_ix[0] != NONE)
          {
            (SE_BLOCK *)vp->vregisters[vp->voperands_ix[0]].pvalue = (SE_BLOCK *)vp->voperands[1].pvalue;
          }
      }
      break;
    default:
      return VP_ERROR_VOPERAND_VPCOPY; 
  }

  return VP_SUCCESS;
}

SE_INT VPcast(VP *vp)
{
  SE_XLONG alignfix;
  SE_XSHORT sfix;
  SE_XINT ifix;
  SE_XLONG lfix;
  SE_XFLOAT ffix;
  SE_XDOUBLE dfix;
  
  if (vp->count != 2)
  {
    return VP_ERROR_VOPERAND_VPCAST;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPCAST;
  }

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      switch (vp->voperands[1].type)
      {
        case SE_BYTE_T:
	  *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)*(SE_BYTE *)vp->voperands[1].pvalue;
	  break;
        case SE_SHORT_T:
	  *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue);
//	  *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)*(SE_SHORT *)vp->voperands[1].pvalue;
	  break;
        case SE_INT_T:
	  *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue);
//	  *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)*(SE_INT *)vp->voperands[1].pvalue;
	  break;
        case SE_LONG_T:
	  *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue);
//	  *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)*(SE_LONG *)vp->voperands[1].pvalue;
	  break;
        case SE_FLOAT_T:
	  *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[1].pvalue);
//	  *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)*(SE_FLOAT *)vp->voperands[1].pvalue;
	  break;
        case SE_DOUBLE_T:
	  *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[1].pvalue);
//	  *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)*(SE_DOUBLE *)vp->voperands[1].pvalue;
	  break;
        case SE_STRING_T:
	  *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)atoi((*(SE_STRING *)vp->voperands[1].pvalue).data);
	  break;
      default:
	return VP_ERROR_VOPERAND_VPCAST; 
      }
      break;
    case SE_SHORT_T:
      switch (vp->voperands[1].type)
      {
        case SE_BYTE_T:
	  sfix = (SE_SHORT)*(SE_BYTE *)vp->voperands[1].pvalue;
	  memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
	  break;
        case SE_SHORT_T:
	  sfix = (SE_SHORT)SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//	  *(SE_SHORT *)vp->voperands[0].pvalue = (SE_SHORT)*(SE_SHORT *)vp->voperands[1].pvalue;
	  break;
        case SE_INT_T:
	  sfix = (SE_SHORT)SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//	  *(SE_SHORT *)vp->voperands[0].pvalue = (SE_SHORT)*(SE_INT *)vp->voperands[1].pvalue;
	  break;
        case SE_LONG_T:
	  sfix = (SE_SHORT)SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//	  *(SE_SHORT *)vp->voperands[0].pvalue = (SE_SHORT)*(SE_LONG *)vp->voperands[1].pvalue;
	  break;
        case SE_FLOAT_T:
	  sfix = (SE_SHORT)SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//	  *(SE_SHORT *)vp->voperands[0].pvalue = (SE_SHORT)*(SE_FLOAT *)vp->voperands[1].pvalue;
	  break;
        case SE_DOUBLE_T:
	  sfix = (SE_SHORT)SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//	  *(SE_SHORT *)vp->voperands[0].pvalue = (SE_SHORT)*(SE_DOUBLE *)vp->voperands[1].pvalue;
	  break;
        case SE_STRING_T:
	  *(SE_SHORT *)vp->voperands[0].pvalue = (SE_SHORT)atoi((*(SE_STRING *)vp->voperands[1].pvalue).data);
	  break;
      default:
	return VP_ERROR_VOPERAND_VPCAST; 
      }
      break;
    case SE_INT_T:
      switch (vp->voperands[1].type)
      {
        case SE_BYTE_T:
	  *(SE_INT *)vp->voperands[0].pvalue = (SE_INT)*(SE_BYTE *)vp->voperands[1].pvalue;
	  break;
        case SE_SHORT_T:
	  ifix = (SE_INT)SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//	  *(SE_INT *)vp->voperands[0].pvalue = (SE_INT)*(SE_SHORT *)vp->voperands[1].pvalue;
	  break;
        case SE_INT_T:
	  ifix = (SE_INT)SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//	  *(SE_INT *)vp->voperands[0].pvalue = (SE_INT)*(SE_INT *)vp->voperands[1].pvalue;
	  break;
        case SE_LONG_T:
	  ifix = (SE_INT)SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//	  *(SE_INT *)vp->voperands[0].pvalue = (SE_INT)*(SE_LONG *)vp->voperands[1].pvalue;
	  break;
        case SE_FLOAT_T:
	  ifix = (SE_INT)SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//	  *(SE_INT *)vp->voperands[0].pvalue = (SE_INT)*(SE_FLOAT *)vp->voperands[1].pvalue;
	  break;
        case SE_DOUBLE_T:
	  ifix = (SE_INT)SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//	  *(SE_INT *)vp->voperands[0].pvalue = (SE_INT)*(SE_DOUBLE *)vp->voperands[1].pvalue;
	  break;
        case SE_STRING_T:
	  *(SE_INT *)vp->voperands[0].pvalue = (SE_INT)atoi((*(SE_STRING *)vp->voperands[1].pvalue).data);
	  break;
      default:
	return VP_ERROR_VOPERAND_VPCAST; 
      }
      break;
    case SE_LONG_T:
      switch (vp->voperands[1].type)
      {
        case SE_BYTE_T:
	  *(SE_LONG *)vp->voperands[0].pvalue = (SE_LONG)*(SE_BYTE *)vp->voperands[1].pvalue;
	  break;
        case SE_SHORT_T:
	  lfix = (SE_LONG)SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&lfix,sizeof(SE_LONG));
//	  *(SE_LONG *)vp->voperands[0].pvalue = (SE_LONG)*(SE_SHORT *)vp->voperands[1].pvalue;
	  break;
        case SE_INT_T:
	  lfix = (SE_LONG)SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&lfix,sizeof(SE_LONG));
//	  *(SE_LONG *)vp->voperands[0].pvalue = (SE_LONG)*(SE_INT *)vp->voperands[1].pvalue;
	  break;
        case SE_LONG_T:
	  lfix = (SE_LONG)SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&lfix,sizeof(SE_LONG));
//	  *(SE_LONG *)vp->voperands[0].pvalue = (SE_LONG)*(SE_LONG *)vp->voperands[1].pvalue;
	  break;
        case SE_FLOAT_T:
	  lfix = (SE_LONG)SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&lfix,sizeof(SE_LONG));
//	  *(SE_LONG *)vp->voperands[0].pvalue = (SE_LONG)*(SE_FLOAT *)vp->voperands[1].pvalue;
	  break;
        case SE_DOUBLE_T:
	  lfix = (SE_LONG)SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&lfix,sizeof(SE_LONG));
//	  *(SE_LONG *)vp->voperands[0].pvalue = (SE_LONG)*(SE_DOUBLE *)vp->voperands[1].pvalue;
	  break;
        case SE_STRING_T:
	  *(SE_LONG *)vp->voperands[0].pvalue = (SE_LONG)atoi((*(SE_STRING *)vp->voperands[1].pvalue).data);
	  break;
      default:
	return VP_ERROR_VOPERAND_VPCAST; 
      }
      break;
    case SE_FLOAT_T:
      switch (vp->voperands[1].type)
      {
        case SE_BYTE_T:
	  *(SE_FLOAT *)vp->voperands[0].pvalue = (SE_FLOAT)*(SE_BYTE *)vp->voperands[1].pvalue;
	  break;
        case SE_SHORT_T:
	  ffix = (SE_FLOAT)SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue);
//	  *(SE_FLOAT *)vp->voperands[0].pvalue = (SE_FLOAT)*(SE_SHORT *)vp->voperands[1].pvalue;
	  break;
        case SE_INT_T:
	  ffix = (SE_FLOAT)SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&ffix,sizeof(SE_FLOAT));
//	  *(SE_FLOAT *)vp->voperands[0].pvalue = (SE_FLOAT)*(SE_INT *)vp->voperands[1].pvalue;
	  break;
        case SE_LONG_T:
	  ffix = (SE_FLOAT)SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&ffix,sizeof(SE_FLOAT));
//	  *(SE_FLOAT *)vp->voperands[0].pvalue = (SE_FLOAT)*(SE_LONG *)vp->voperands[1].pvalue;
	  break;
        case SE_FLOAT_T:
	  ffix = (SE_FLOAT)SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&ffix,sizeof(SE_FLOAT));
//	  *(SE_FLOAT *)vp->voperands[0].pvalue = (SE_FLOAT)*(SE_FLOAT *)vp->voperands[1].pvalue;
	  break;
        case SE_DOUBLE_T:
	  ffix = (SE_FLOAT)SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&ffix,sizeof(SE_FLOAT));
//	  *(SE_FLOAT *)vp->voperands[0].pvalue = (SE_FLOAT)*(SE_DOUBLE *)vp->voperands[1].pvalue;
	  break;
        case SE_STRING_T:
	  *(SE_FLOAT *)vp->voperands[0].pvalue = (SE_FLOAT)atof((*(SE_STRING *)vp->voperands[1].pvalue).data);
	  break;
      default:
	return VP_ERROR_VOPERAND_VPCAST; 
      }
      break;
    case SE_DOUBLE_T:
      switch (vp->voperands[1].type)
      {
        case SE_BYTE_T:
	  *(SE_DOUBLE *)vp->voperands[0].pvalue = (SE_DOUBLE)*(SE_BYTE *)vp->voperands[1].pvalue;
        case SE_SHORT_T:
	  dfix = (SE_DOUBLE)SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&dfix,sizeof(SE_DOUBLE));
//	  *(SE_DOUBLE *)vp->voperands[0].pvalue = (SE_DOUBLE)*(SE_SHORT *)vp->voperands[1].pvalue;
	  break;
        case SE_INT_T:
	  dfix = (SE_DOUBLE)SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&dfix,sizeof(SE_DOUBLE));
//	  *(SE_DOUBLE *)vp->voperands[0].pvalue = (SE_DOUBLE)*(SE_INT *)vp->voperands[1].pvalue;
	  break;
        case SE_LONG_T:
	  dfix = (SE_DOUBLE)SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&dfix,sizeof(SE_DOUBLE));
//	  *(SE_DOUBLE *)vp->voperands[0].pvalue = (SE_DOUBLE)*(SE_LONG *)vp->voperands[1].pvalue;
	  break;
        case SE_FLOAT_T:
	  dfix = (SE_DOUBLE)SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&dfix,sizeof(SE_DOUBLE));
//	  *(SE_DOUBLE *)vp->voperands[0].pvalue = (SE_DOUBLE)*(SE_FLOAT *)vp->voperands[1].pvalue;
	  break;
        case SE_DOUBLE_T:
	  dfix = (SE_DOUBLE)SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[1].pvalue);
	  memcpy(vp->voperands[0].pvalue,&dfix,sizeof(SE_DOUBLE));
//	  *(SE_DOUBLE *)vp->voperands[0].pvalue = (SE_DOUBLE)*(SE_DOUBLE *)vp->voperands[1].pvalue;
	  break;
        case SE_STRING_T:
	  *(SE_DOUBLE *)vp->voperands[0].pvalue = (SE_DOUBLE)atof((*(SE_STRING *)vp->voperands[1].pvalue).data);
	  break;
      default:
	return VP_ERROR_VOPERAND_VPCAST; 
      }
      break;
    case SE_STRING_T:
      switch (vp->voperands[1].type)
      {
        case SE_BYTE_T:
	  sprintf((*(SE_STRING *)vp->voperands[0].pvalue).data, "%d", *(SE_BYTE *)vp->voperands[1].pvalue);
	  break;
        case SE_SHORT_T:
	  sprintf((*(SE_STRING *)vp->voperands[0].pvalue).data, "%d", SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue));
//	  sprintf((*(SE_STRING *)vp->voperands[0].pvalue).data, "%d", *(SE_SHORT *)vp->voperands[1].pvalue);
	  break;
        case SE_INT_T:
	  sprintf((*(SE_STRING *)vp->voperands[0].pvalue).data, "%d", SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue));
//	  sprintf((*(SE_STRING *)vp->voperands[0].pvalue).data, "%d", *(SE_INT *)vp->voperands[1].pvalue);
	  break;
        case SE_LONG_T:
	  sprintf((*(SE_STRING *)vp->voperands[0].pvalue).data, "%"SE_XLONG_FMT"d", SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue));
//	  sprintf((*(SE_STRING *)vp->voperands[0].pvalue).data, "%"SE_XLONG_FMT"d", *(SE_LONG *)vp->voperands[1].pvalue);
	  break;
        case SE_FLOAT_T:
	  sprintf((*(SE_STRING *)vp->voperands[0].pvalue).data, "%f", SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[1].pvalue));
//	  sprintf((*(SE_STRING *)vp->voperands[0].pvalue).data, "%f", *(SE_FLOAT *)vp->voperands[1].pvalue);
	  break;
        case SE_DOUBLE_T:
	  sprintf((*(SE_STRING *)vp->voperands[0].pvalue).data, "%f", SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[1].pvalue));
//	  sprintf((*(SE_STRING *)vp->voperands[0].pvalue).data, "%f", *(SE_DOUBLE *)vp->voperands[1].pvalue);
	  break;
        case SE_STRING_T:
	  sprintf((*(SE_STRING *)vp->voperands[0].pvalue).data, "%s", (*(SE_STRING *)vp->voperands[1].pvalue).data);
	  break;
        default:
	  return VP_ERROR_VOPERAND_VPCAST; 
      }

      if (vp->voperands_ix[0] != NONE)
      {
	      vp->vregisters_vx[vp->voperands_ix[0]] = strlen((*(SE_STRING *)vp->voperands[0].pvalue).data);
      }

      break;
    default:
      return VP_ERROR_VOPERAND_VPCAST; 
  }

  return VP_SUCCESS;
}

SE_INT VPadd(VP *vp)
{
  SE_XSHORT sa,sfix;
  SE_XINT ia,ifix;
  SE_XLONG la,lfix;
  SE_XFLOAT fa,ffix;
  SE_XDOUBLE da,dfix;
  
  if (vp->count != 3)
  {
    return VP_ERROR_VOPERAND_VPADD;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPADD;
  }

  if (vp->voperands[1].type != vp->voperands[0].type)
  {
    return VP_ERROR_VOPERAND_VPADD;
  }

  if (vp->voperands[2].type != vp->voperands[1].type)
  {
    return VP_ERROR_VOPERAND_VPADD;
  }

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      *(SE_BYTE *)vp->voperands[0].pvalue = *(SE_BYTE *)vp->voperands[1].pvalue + *(SE_BYTE *)vp->voperands[2].pvalue;
      break;
    case SE_SHORT_T:
      sa = SE_XDTShortToAligned(&sfix,vp->voperands[1].pvalue);
      sa += SE_XDTShortToAligned(&sfix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&sa,sizeof(SE_XSHORT));
//      *(SE_SHORT *)vp->voperands[0].pvalue = *(SE_SHORT *)vp->voperands[1].pvalue + *(SE_SHORT *)vp->voperands[2].pvalue;
      break;
    case SE_INT_T:
      ia = SE_XDTIntToAligned(&ifix,vp->voperands[1].pvalue);
      ia += SE_XDTIntToAligned(&ifix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&ia,sizeof(SE_XINT));
//      *(SE_INT *)vp->voperands[0].pvalue = *(SE_INT *)vp->voperands[1].pvalue + *(SE_INT *)vp->voperands[2].pvalue;
      break;
    case SE_LONG_T:
      la = SE_XDTLongToAligned(&lfix,vp->voperands[1].pvalue);
      la += SE_XDTLongToAligned(&lfix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&la,sizeof(SE_XLONG));
//      *(SE_LONG *)vp->voperands[0].pvalue = *(SE_LONG *)vp->voperands[1].pvalue + *(SE_LONG *)vp->voperands[2].pvalue;
      break;
    case SE_FLOAT_T:
      fa = SE_XDTFloatToAligned(&ffix,vp->voperands[1].pvalue);
      fa += SE_XDTFloatToAligned(&ffix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&fa,sizeof(SE_XFLOAT));
//      *(SE_FLOAT *)vp->voperands[0].pvalue = *(SE_FLOAT *)vp->voperands[1].pvalue + *(SE_FLOAT *)vp->voperands[2].pvalue;
      break;
    case SE_DOUBLE_T:
      da = SE_XDTDoubleToAligned(&dfix,vp->voperands[1].pvalue);
      da += SE_XDTDoubleToAligned(&dfix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&da,sizeof(SE_XDOUBLE));
//      *(SE_DOUBLE *)vp->voperands[0].pvalue = *(SE_DOUBLE *)vp->voperands[1].pvalue + *(SE_DOUBLE *)vp->voperands[2].pvalue;
      break;
    default:
      return VP_ERROR_VOPERAND_VPADD; 
  }

  return VP_SUCCESS;
}

SE_INT VPsub(VP *vp)
{
  SE_XLONG alignfix;
  SE_XSHORT sfix;
  SE_XINT ifix;
  SE_XLONG lfix;
  SE_XFLOAT ffix;
  SE_XDOUBLE dfix;

  if (vp->count != 3)
  {
    return VP_ERROR_VOPERAND_VPSUB;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPSUB;
  }

  if (vp->voperands[1].type != vp->voperands[0].type)
  {
    return VP_ERROR_VOPERAND_VPSUB;
  }

  if (vp->voperands[2].type != vp->voperands[1].type)
  {
    return VP_ERROR_VOPERAND_VPSUB;
  }

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      *(SE_BYTE *)vp->voperands[0].pvalue = *(SE_BYTE *)vp->voperands[1].pvalue - *(SE_BYTE *)vp->voperands[2].pvalue;
      break;
    case SE_SHORT_T:
      sfix = SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue) - SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//      *(SE_SHORT *)vp->voperands[0].pvalue = *(SE_SHORT *)vp->voperands[1].pvalue - *(SE_SHORT *)vp->voperands[2].pvalue;
      break;
    case SE_INT_T:
      ifix = SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue) - SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//      *(SE_INT *)vp->voperands[0].pvalue = *(SE_INT *)vp->voperands[1].pvalue - *(SE_INT *)vp->voperands[2].pvalue;
      break;
    case SE_LONG_T:
      lfix = SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue) - SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&lfix,sizeof(SE_LONG));
//      *(SE_LONG *)vp->voperands[0].pvalue = *(SE_LONG *)vp->voperands[1].pvalue - *(SE_LONG *)vp->voperands[2].pvalue;
      break;
    case SE_FLOAT_T:
      ffix = SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[1].pvalue) - SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&ffix,sizeof(SE_FLOAT));
//      *(SE_FLOAT *)vp->voperands[0].pvalue = *(SE_FLOAT *)vp->voperands[1].pvalue - *(SE_FLOAT *)vp->voperands[2].pvalue;
      break;
    case SE_DOUBLE_T:
      dfix = SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[1].pvalue) - SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&dfix,sizeof(SE_DOUBLE));
//      *(SE_DOUBLE *)vp->voperands[0].pvalue = *(SE_DOUBLE *)vp->voperands[1].pvalue - *(SE_DOUBLE *)vp->voperands[2].pvalue;
      break;
    default:
      return VP_ERROR_VOPERAND_VPSUB; 
  }

  return VP_SUCCESS;
}

SE_INT VPmul(VP *vp)
{
  SE_XLONG alignfix;
  SE_XSHORT sfix;
  SE_XINT ifix;
  SE_XLONG lfix;
  SE_XFLOAT ffix;
  SE_XDOUBLE dfix;

  if (vp->count != 3)
  {
    return VP_ERROR_VOPERAND_VPMUL;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPMUL;
  }

  if (vp->voperands[1].type != vp->voperands[0].type)
  {
    return VP_ERROR_VOPERAND_VPMUL;
  }

  if (vp->voperands[2].type != vp->voperands[1].type)
  {
    return VP_ERROR_VOPERAND_VPMUL;
  }

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      *(SE_BYTE *)vp->voperands[0].pvalue = *(SE_BYTE *)vp->voperands[1].pvalue * *(SE_BYTE *)vp->voperands[2].pvalue;
      break;
    case SE_SHORT_T:
      sfix = SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue) * SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//      *(SE_SHORT *)vp->voperands[0].pvalue = *(SE_SHORT *)vp->voperands[1].pvalue * *(SE_SHORT *)vp->voperands[2].pvalue;
      break;
    case SE_INT_T:
      ifix = SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue) * SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//      *(SE_INT *)vp->voperands[0].pvalue = *(SE_INT *)vp->voperands[1].pvalue * *(SE_INT *)vp->voperands[2].pvalue;
      break;
    case SE_LONG_T:
      lfix = SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue) * SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&lfix,sizeof(SE_LONG));
//      *(SE_LONG *)vp->voperands[0].pvalue = *(SE_LONG *)vp->voperands[1].pvalue * *(SE_LONG *)vp->voperands[2].pvalue;
      break;
    case SE_FLOAT_T:
      ffix = SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[1].pvalue) * SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&ffix,sizeof(SE_FLOAT));
//      *(SE_FLOAT *)vp->voperands[0].pvalue = *(SE_FLOAT *)vp->voperands[1].pvalue * *(SE_FLOAT *)vp->voperands[2].pvalue;
      break;
    case SE_DOUBLE_T:
      dfix = SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[1].pvalue) * SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&dfix,sizeof(SE_DOUBLE));
//      *(SE_DOUBLE *)vp->voperands[0].pvalue = *(SE_DOUBLE *)vp->voperands[1].pvalue * *(SE_DOUBLE *)vp->voperands[2].pvalue;
      break;
    default:
      return VP_ERROR_VOPERAND_VPMUL; 
  }

  return VP_SUCCESS;
}

SE_INT VPdiv(VP *vp)
{
  SE_XLONG alignfix;
  SE_XSHORT sfix;
  SE_XINT ifix;
  SE_XLONG lfix;
  SE_XFLOAT ffix;
  SE_XDOUBLE dfix;

  if (vp->count != 3)
  {
    return VP_ERROR_VOPERAND_VPDIV;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPDIV;
  }

  if (vp->voperands[1].type != vp->voperands[0].type)
  {
    return VP_ERROR_VOPERAND_VPDIV;
  }

  if (vp->voperands[2].type != vp->voperands[1].type)
  {
    return VP_ERROR_VOPERAND_VPDIV;
  }

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      *(SE_BYTE *)vp->voperands[0].pvalue = *(SE_BYTE *)vp->voperands[1].pvalue / *(SE_BYTE *)vp->voperands[2].pvalue;
      break;
    case SE_SHORT_T:
      sfix = SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue) / SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//      *(SE_SHORT *)vp->voperands[0].pvalue = *(SE_SHORT *)vp->voperands[1].pvalue / *(SE_SHORT *)vp->voperands[2].pvalue;
      break;
    case SE_INT_T:
      ifix = SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue) / SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//      *(SE_INT *)vp->voperands[0].pvalue = *(SE_INT *)vp->voperands[1].pvalue / *(SE_INT *)vp->voperands[2].pvalue;
      break;
    case SE_LONG_T:
      lfix = SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue) / SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&lfix,sizeof(SE_LONG));
//      *(SE_LONG *)vp->voperands[0].pvalue = *(SE_LONG *)vp->voperands[1].pvalue / *(SE_LONG *)vp->voperands[2].pvalue;
      break;
    case SE_FLOAT_T:
      ffix = SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[1].pvalue) / SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&ffix,sizeof(SE_FLOAT));
//      *(SE_FLOAT *)vp->voperands[0].pvalue = *(SE_FLOAT *)vp->voperands[1].pvalue / *(SE_FLOAT *)vp->voperands[2].pvalue;
      break;
    case SE_DOUBLE_T:
      dfix = SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[1].pvalue) / SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&dfix,sizeof(SE_DOUBLE));
//      *(SE_DOUBLE *)vp->voperands[0].pvalue = *(SE_DOUBLE *)vp->voperands[1].pvalue / *(SE_DOUBLE *)vp->voperands[2].pvalue;
      break;
    default:
      return VP_ERROR_VOPERAND_VPDIV; 
  }

  return VP_SUCCESS;
}

SE_INT VPrem(VP *vp)
{
  SE_XLONG alignfix;
  SE_XSHORT sfix;
  SE_XINT ifix;
  SE_XLONG lfix;

  if (vp->count != 3)
  {
    return VP_ERROR_VOPERAND_VPREM;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPREM;
  }

  if (vp->voperands[1].type != vp->voperands[0].type)
  {
    return VP_ERROR_VOPERAND_VPREM;
  }

  if (vp->voperands[2].type != vp->voperands[1].type)
  {
    return VP_ERROR_VOPERAND_VPREM;
  }

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      *(SE_BYTE *)vp->voperands[0].pvalue = *(SE_BYTE *)vp->voperands[1].pvalue % *(SE_BYTE *)vp->voperands[2].pvalue;
      break;
    case SE_SHORT_T:
      sfix = SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue) % SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//      *(SE_SHORT *)vp->voperands[0].pvalue = *(SE_SHORT *)vp->voperands[1].pvalue % *(SE_SHORT *)vp->voperands[2].pvalue;
      break;
    case SE_INT_T:
      ifix = SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue) % SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[2].pvalue);
      memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//      *(SE_INT *)vp->voperands[0].pvalue = *(SE_INT *)vp->voperands[1].pvalue % *(SE_INT *)vp->voperands[2].pvalue;
      break;
    case SE_LONG_T:
      lfix = SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue) % SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[2].pvalue);
//      *(SE_LONG *)vp->voperands[0].pvalue = *(SE_LONG *)vp->voperands[1].pvalue % *(SE_LONG *)vp->voperands[2].pvalue;
      break;
    default:
      return VP_ERROR_VOPERAND_VPREM; 
  }

  return VP_SUCCESS;
}

SE_INT VPneg(VP *vp)
{
  SE_XLONG alignfix;
  SE_XSHORT sfix;
  SE_XINT ifix;
  SE_XLONG lfix;
  SE_XFLOAT ffix;
  SE_XDOUBLE dfix;

  if (vp->count != 2)
  {
    return VP_ERROR_VOPERAND_VPNEG;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPNEG;
  }

  if (vp->voperands[1].type != vp->voperands[0].type)
  {
    return VP_ERROR_VOPERAND_VPNEG;
  }

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      *(SE_BYTE *)vp->voperands[0].pvalue = - *(SE_BYTE *)vp->voperands[1].pvalue ;
      break;
    case SE_SHORT_T:
      sfix = - SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue);
      memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//      *(SE_SHORT *)vp->voperands[0].pvalue = - *(SE_SHORT *)vp->voperands[1].pvalue;
      break;
    case SE_INT_T:
      ifix = - SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue);
      memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//      *(SE_INT *)vp->voperands[0].pvalue = - *(SE_INT *)vp->voperands[1].pvalue;
      break;
    case SE_LONG_T:
      lfix = - SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue);
      memcpy(vp->voperands[0].pvalue,&lfix,sizeof(SE_LONG));
//      *(SE_LONG *)vp->voperands[0].pvalue = - *(SE_LONG *)vp->voperands[1].pvalue;
      break;
    case SE_FLOAT_T:
      ffix = - SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[1].pvalue);
      memcpy(vp->voperands[0].pvalue,&ffix,sizeof(SE_FLOAT));
//      *(SE_FLOAT *)vp->voperands[0].pvalue = - *(SE_FLOAT *)vp->voperands[1].pvalue;
      break;
    case SE_DOUBLE_T:
      dfix = - SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[1].pvalue);
      memcpy(vp->voperands[0].pvalue,&dfix,sizeof(SE_DOUBLE));
//      *(SE_DOUBLE *)vp->voperands[0].pvalue = - *(SE_DOUBLE *)vp->voperands[1].pvalue;
      break;
    default:
      return VP_ERROR_VOPERAND_VPNEG; 
  }

  return VP_SUCCESS;
}

SE_INT VPeq(VP *vp)
{
  SE_INT compare;
  SE_XLONG alignfix;

  if (vp->count != 3)
  {
    return VP_ERROR_VOPERAND_VPEQ;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPEQ;
  }

  if (vp->voperands[2].type != vp->voperands[1].type)
  {
    return VP_ERROR_VOPERAND_VPEQ;
  }

  switch (vp->voperands[1].type)
  {
    case SE_BYTE_T:
      compare = *(SE_BYTE *)vp->voperands[1].pvalue == *(SE_BYTE *)vp->voperands[2].pvalue;
      break;
    case SE_SHORT_T:
      compare = SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue) == SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_SHORT *)vp->voperands[1].pvalue == *(SE_SHORT *)vp->voperands[2].pvalue;
      break;
    case SE_INT_T:
      compare = SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue) == SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_INT *)vp->voperands[1].pvalue == *(SE_INT *)vp->voperands[2].pvalue;
      break;
    case SE_LONG_T:
      compare = SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue) == SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_LONG *)vp->voperands[1].pvalue == *(SE_LONG *)vp->voperands[2].pvalue;
      break;
    case SE_FLOAT_T:
      compare = SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[1].pvalue) == SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_FLOAT *)vp->voperands[1].pvalue == *(SE_FLOAT *)vp->voperands[2].pvalue;
      break;
    case SE_DOUBLE_T:
      compare = SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[1].pvalue) == SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_DOUBLE *)vp->voperands[1].pvalue == *(SE_DOUBLE *)vp->voperands[2].pvalue;
      break;
    case SE_OPAQUE_T:
      compare = *(SE_OPAQUE *)vp->voperands[1].pvalue == *(SE_OPAQUE *)vp->voperands[2].pvalue;
      break;
    case SE_STRING_T:
      compare = strcmp((*(SE_STRING *)vp->voperands[1].pvalue).data, (*(SE_STRING *)vp->voperands[2].pvalue).data) == 0;
      break;
    case SE_SPAWN_T:
      compare = *(SE_SPAWN *)vp->voperands[1].pvalue == *(SE_SPAWN *)vp->voperands[2].pvalue;
      break;
    case SE_SEMAPHORE_T: 
      compare = *(SE_SEMAPHORE *)vp->voperands[1].pvalue == *(SE_SEMAPHORE *)vp->voperands[2].pvalue;
      break;
    case SE_VARIABLE_T:
      compare = *(SE_VARIABLE *)vp->voperands[1].pvalue == *(SE_VARIABLE *)vp->voperands[2].pvalue;
      break;
    case SE_BLOCK_T:
      compare = (SE_BLOCK *)vp->voperands[1].pvalue == (SE_BLOCK *)vp->voperands[2].pvalue;
      break;
    default:
      return VP_ERROR_VOPERAND_VPEQ; 
  }

  switch (vp->voperands[0].type)
  {
  case SE_BYTE_T:
    *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)compare;
    break;
  case SE_SHORT_T:
    memcpy(vp->voperands[0].pvalue,&compare,sizeof(SE_SHORT));
//    *(SE_SHORT *)vp->voperands[0].pvalue = (SE_SHORT)compare;
    break;
  case SE_INT_T:
    memcpy(vp->voperands[0].pvalue,&compare,sizeof(SE_INT));
//    *(SE_INT *)vp->voperands[0].pvalue = (SE_INT)compare;
    break;
  case SE_LONG_T:
    memcpy(vp->voperands[0].pvalue,&compare,sizeof(SE_LONG));
//    *(SE_LONG *)vp->voperands[0].pvalue = (SE_LONG)compare;
    break;
  default:
    return VP_ERROR_VOPERAND_VPEQ;
  }

  return VP_SUCCESS;
}

SE_INT VPneq(VP *vp)
{
  SE_INT compare;
  SE_XLONG alignfix;

  if (vp->count != 3)
  {
    return VP_ERROR_VOPERAND_VPNEQ;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPNEQ;
  }

  if (vp->voperands[2].type != vp->voperands[1].type)
  {
    return VP_ERROR_VOPERAND_VPNEQ;
  }

  switch (vp->voperands[1].type)
  {
    case SE_BYTE_T:
      compare = *(SE_BYTE *)vp->voperands[1].pvalue != *(SE_BYTE *)vp->voperands[2].pvalue;
      break;
    case SE_SHORT_T:
      compare = SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue) != SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_SHORT *)vp->voperands[1].pvalue != *(SE_SHORT *)vp->voperands[2].pvalue;
      break;
    case SE_INT_T:
      compare = SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue) != SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_INT *)vp->voperands[1].pvalue != *(SE_INT *)vp->voperands[2].pvalue;
      break;
    case SE_LONG_T:
      compare = SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue) != SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_LONG *)vp->voperands[1].pvalue != *(SE_LONG *)vp->voperands[2].pvalue;
      break;
    case SE_FLOAT_T:
      compare = SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[1].pvalue) != SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_FLOAT *)vp->voperands[1].pvalue != *(SE_FLOAT *)vp->voperands[2].pvalue;
      break;
    case SE_DOUBLE_T:
      compare = SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[1].pvalue) != SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_DOUBLE *)vp->voperands[1].pvalue != *(SE_DOUBLE *)vp->voperands[2].pvalue;
      break;
    case SE_OPAQUE_T:
      compare = *(SE_OPAQUE *)vp->voperands[1].pvalue != *(SE_OPAQUE *)vp->voperands[2].pvalue;
      break;
    case SE_STRING_T:
      compare = strcmp((*(SE_STRING *)vp->voperands[1].pvalue).data, (*(SE_STRING *)vp->voperands[2].pvalue).data) != 0;
      break;
    case SE_SPAWN_T:
      compare = *(SE_SPAWN *)vp->voperands[1].pvalue != *(SE_SPAWN *)vp->voperands[2].pvalue;
      break;
    case SE_SEMAPHORE_T: 
      compare = *(SE_SEMAPHORE *)vp->voperands[1].pvalue != *(SE_SEMAPHORE *)vp->voperands[2].pvalue;
      break;
    case SE_VARIABLE_T:
      compare = *(SE_VARIABLE *)vp->voperands[1].pvalue != *(SE_VARIABLE *)vp->voperands[2].pvalue;
      break;
    case SE_BLOCK_T:
      compare = (SE_BLOCK *)vp->voperands[1].pvalue != (SE_BLOCK *)vp->voperands[2].pvalue;
      break;
    default:
      return VP_ERROR_VOPERAND_VPNEQ; 
  }

  switch (vp->voperands[0].type)
  {
  case SE_BYTE_T:
    *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)compare;
    break;
  case SE_SHORT_T:
    memcpy(vp->voperands[0].pvalue,&compare,sizeof(SE_SHORT));
//    *(SE_SHORT *)vp->voperands[0].pvalue = (SE_SHORT)compare;
    break;
  case SE_INT_T:
    memcpy(vp->voperands[0].pvalue,&compare,sizeof(SE_INT));
//    *(SE_INT *)vp->voperands[0].pvalue = (SE_INT)compare;
    break;
  case SE_LONG_T:
    memcpy(vp->voperands[0].pvalue,&compare,sizeof(SE_LONG));
//    *(SE_LONG *)vp->voperands[0].pvalue = (SE_LONG)compare;
    break;
  default:
    return VP_ERROR_VOPERAND_VPNEQ;
  }

  return VP_SUCCESS;
}

SE_INT VPgt(VP *vp)
{
  SE_INT compare;
  SE_XLONG alignfix;

  if (vp->count != 3)
  {
    return VP_ERROR_VOPERAND_VPGT;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPGT;
  }

  if (vp->voperands[2].type != vp->voperands[1].type)
  {
    return VP_ERROR_VOPERAND_VPGT;
  }

  switch (vp->voperands[1].type)
  {
    case SE_BYTE_T:
      compare = *(SE_BYTE *)vp->voperands[1].pvalue > *(SE_BYTE *)vp->voperands[2].pvalue;
      break;
    case SE_SHORT_T:
      compare = SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue) > SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_SHORT *)vp->voperands[1].pvalue > *(SE_SHORT *)vp->voperands[2].pvalue;
      break;
    case SE_INT_T:
      compare = SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue) > SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_INT *)vp->voperands[1].pvalue > *(SE_INT *)vp->voperands[2].pvalue;
      break;
    case SE_LONG_T:
      compare = SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue) > SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_LONG *)vp->voperands[1].pvalue > *(SE_LONG *)vp->voperands[2].pvalue;
      break;
    case SE_FLOAT_T:
      compare = SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[1].pvalue) > SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_FLOAT *)vp->voperands[1].pvalue > *(SE_FLOAT *)vp->voperands[2].pvalue;
      break;
    case SE_DOUBLE_T:
      compare = SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[1].pvalue) > SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_DOUBLE *)vp->voperands[1].pvalue > *(SE_DOUBLE *)vp->voperands[2].pvalue;
      break;
    case SE_OPAQUE_T:
      compare = *(SE_OPAQUE *)vp->voperands[1].pvalue > *(SE_OPAQUE *)vp->voperands[2].pvalue;
      break;
    case SE_STRING_T:
      compare = strcmp((*(SE_STRING *)vp->voperands[1].pvalue).data, (*(SE_STRING *)vp->voperands[2].pvalue).data) > 0;
      break;
    default:
      return VP_ERROR_VOPERAND_VPGT; 
  }

  switch (vp->voperands[0].type)
  {
  case SE_BYTE_T:
    *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)compare;
    break;
  case SE_SHORT_T:
    memcpy(vp->voperands[0].pvalue,&compare,sizeof(SE_SHORT));
//    *(SE_SHORT *)vp->voperands[0].pvalue = (SE_SHORT)compare;
    break;
  case SE_INT_T:
    memcpy(vp->voperands[0].pvalue,&compare,sizeof(SE_INT));
//    *(SE_INT *)vp->voperands[0].pvalue = (SE_INT)compare;
    break;
  case SE_LONG_T:
    memcpy(vp->voperands[0].pvalue,&compare,sizeof(SE_LONG));
//    *(SE_LONG *)vp->voperands[0].pvalue = (SE_LONG)compare;
    break;
  default:
    return VP_ERROR_VOPERAND_VPGT;
  }

  return VP_SUCCESS;
}

SE_INT VPlt(VP *vp)
{
  SE_INT compare;
  SE_XLONG alignfix;

  if (vp->count != 3)
  {
    return VP_ERROR_VOPERAND_VPLT;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPLT;
  }

  if (vp->voperands[2].type != vp->voperands[1].type)
  {
    return VP_ERROR_VOPERAND_VPLT;
  }

  switch (vp->voperands[1].type)
  {
    case SE_BYTE_T:
      compare = *(SE_BYTE *)vp->voperands[1].pvalue < *(SE_BYTE *)vp->voperands[2].pvalue;
      break;
    case SE_SHORT_T:
      compare = SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue) < SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_SHORT *)vp->voperands[1].pvalue < *(SE_SHORT *)vp->voperands[2].pvalue;
      break;
    case SE_INT_T:
      compare = SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue) < SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_INT *)vp->voperands[1].pvalue < *(SE_INT *)vp->voperands[2].pvalue;
      break;
    case SE_LONG_T:
      compare = SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue) < SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_LONG *)vp->voperands[1].pvalue < *(SE_LONG *)vp->voperands[2].pvalue;
      break;
    case SE_FLOAT_T:
      compare = SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[1].pvalue) < SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_FLOAT *)vp->voperands[1].pvalue < *(SE_FLOAT *)vp->voperands[2].pvalue;
      break;
    case SE_DOUBLE_T:
      compare = SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[1].pvalue) < SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_DOUBLE *)vp->voperands[1].pvalue < *(SE_DOUBLE *)vp->voperands[2].pvalue;
      break;
    case SE_OPAQUE_T:
      compare = *(SE_OPAQUE *)vp->voperands[1].pvalue < *(SE_OPAQUE *)vp->voperands[2].pvalue;
      break;
    case SE_STRING_T:
      compare = strcmp((*(SE_STRING *)vp->voperands[1].pvalue).data, (*(SE_STRING *)vp->voperands[2].pvalue).data) < 0;
      break;
    default:
      return VP_ERROR_VOPERAND_VPLT; 
  }

  switch (vp->voperands[0].type)
  {
  case SE_BYTE_T:
    *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)compare;
    break;
  case SE_SHORT_T:
    memcpy(vp->voperands[0].pvalue,&compare,sizeof(SE_SHORT));
//    *(SE_SHORT *)vp->voperands[0].pvalue = (SE_SHORT)compare;
    break;
  case SE_INT_T:
    memcpy(vp->voperands[0].pvalue,&compare,sizeof(SE_INT));
//    *(SE_INT *)vp->voperands[0].pvalue = (SE_INT)compare;
    break;
  case SE_LONG_T:
    memcpy(vp->voperands[0].pvalue,&compare,sizeof(SE_LONG));
//    *(SE_LONG *)vp->voperands[0].pvalue = (SE_LONG)compare;
    break;
  default:
    return VP_ERROR_VOPERAND_VPLT;
  }

  return VP_SUCCESS;
}

SE_INT VPge(VP *vp)
{
  SE_INT compare;
  SE_XLONG alignfix;

  if (vp->count != 3)
  {
    return VP_ERROR_VOPERAND_VPGE;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPGE;
  }

  if (vp->voperands[2].type != vp->voperands[1].type)
  {
    return VP_ERROR_VOPERAND_VPGE;
  }

  switch (vp->voperands[1].type)
  {
    case SE_BYTE_T:
      compare = *(SE_BYTE *)vp->voperands[1].pvalue >= *(SE_BYTE *)vp->voperands[2].pvalue;
      break;
    case SE_SHORT_T:
      compare = SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue) >= SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_SHORT *)vp->voperands[1].pvalue >= *(SE_SHORT *)vp->voperands[2].pvalue;
      break;
    case SE_INT_T:
      compare = SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue) >= SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_INT *)vp->voperands[1].pvalue >= *(SE_INT *)vp->voperands[2].pvalue;
      break;
    case SE_LONG_T:
      compare = SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue) >= SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_LONG *)vp->voperands[1].pvalue >= *(SE_LONG *)vp->voperands[2].pvalue;
      break;
    case SE_FLOAT_T:
      compare = SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[1].pvalue) >= SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_FLOAT *)vp->voperands[1].pvalue >= *(SE_FLOAT *)vp->voperands[2].pvalue;
      break;
    case SE_DOUBLE_T:
      compare = SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[1].pvalue) >= SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_DOUBLE *)vp->voperands[1].pvalue >= *(SE_DOUBLE *)vp->voperands[2].pvalue;
      break;
    case SE_OPAQUE_T:
      compare = *(SE_OPAQUE *)vp->voperands[1].pvalue >= *(SE_OPAQUE *)vp->voperands[2].pvalue;
      break;
    case SE_STRING_T:
      compare = strcmp((*(SE_STRING *)vp->voperands[1].pvalue).data, (*(SE_STRING *)vp->voperands[2].pvalue).data) >= 0;
      break;
    default:
      return VP_ERROR_VOPERAND_VPGE; 
  }

  switch (vp->voperands[0].type)
  {
  case SE_BYTE_T:
    *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)compare;
    break;
  case SE_SHORT_T:
    memcpy(vp->voperands[0].pvalue,&compare,sizeof(SE_SHORT));
//    *(SE_SHORT *)vp->voperands[0].pvalue = (SE_SHORT)compare;
    break;
  case SE_INT_T:
    memcpy(vp->voperands[0].pvalue,&compare,sizeof(SE_INT));
//    *(SE_INT *)vp->voperands[0].pvalue = (SE_INT)compare;
    break;
  case SE_LONG_T:
    memcpy(vp->voperands[0].pvalue,&compare,sizeof(SE_LONG));
//    *(SE_LONG *)vp->voperands[0].pvalue = (SE_LONG)compare;
    break;
  default:
    return VP_ERROR_VOPERAND_VPGE;
  }

  return VP_SUCCESS;
}

SE_INT VPle(VP *vp)
{
  SE_INT compare;
  SE_XLONG alignfix;

  if (vp->count != 3)
  {
    return VP_ERROR_VOPERAND_VPLE;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPLE;
  }

  if (vp->voperands[2].type != vp->voperands[1].type)
  {
    return VP_ERROR_VOPERAND_VPLE;
  }

  switch (vp->voperands[1].type)
  {
    case SE_BYTE_T:
      compare = *(SE_BYTE *)vp->voperands[1].pvalue <= *(SE_BYTE *)vp->voperands[2].pvalue;
      break;
    case SE_SHORT_T:
      compare = SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue) <= SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_SHORT *)vp->voperands[1].pvalue <= *(SE_SHORT *)vp->voperands[2].pvalue;
      break;
    case SE_INT_T:
      compare = SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue) <= SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_INT *)vp->voperands[1].pvalue <= *(SE_INT *)vp->voperands[2].pvalue;
      break;
    case SE_LONG_T:
      compare = SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue) <= SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_LONG *)vp->voperands[1].pvalue <= *(SE_LONG *)vp->voperands[2].pvalue;
      break;
    case SE_FLOAT_T:
      compare = SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[1].pvalue) <= SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_FLOAT *)vp->voperands[1].pvalue <= *(SE_FLOAT *)vp->voperands[2].pvalue;
      break;
    case SE_DOUBLE_T:
      compare = SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[1].pvalue) <= SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[2].pvalue);
//      compare = *(SE_DOUBLE *)vp->voperands[1].pvalue <= *(SE_DOUBLE *)vp->voperands[2].pvalue;
      break;
    case SE_OPAQUE_T:
      compare = *(SE_OPAQUE *)vp->voperands[1].pvalue <= *(SE_OPAQUE *)vp->voperands[2].pvalue;
      break;
    case SE_STRING_T:
      compare = strcmp((*(SE_STRING *)vp->voperands[1].pvalue).data, (*(SE_STRING *)vp->voperands[2].pvalue).data) <= 0;
      break;
    default:
      return VP_ERROR_VOPERAND_VPLE; 
  }

  switch (vp->voperands[0].type)
  {
  case SE_BYTE_T:
    *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)compare;
    break;
  case SE_SHORT_T:
    memcpy(vp->voperands[0].pvalue,&compare,sizeof(SE_SHORT));
//    *(SE_SHORT *)vp->voperands[0].pvalue = (SE_SHORT)compare;
    break;
  case SE_INT_T:
    memcpy(vp->voperands[0].pvalue,&compare,sizeof(SE_INT));
//    *(SE_INT *)vp->voperands[0].pvalue = (SE_INT)compare;
    break;
  case SE_LONG_T:
    memcpy(vp->voperands[0].pvalue,&compare,sizeof(SE_LONG));
//    *(SE_LONG *)vp->voperands[0].pvalue = (SE_LONG)compare;
    break;
  default:
    return VP_ERROR_VOPERAND_VPLE;
  }

  return VP_SUCCESS;
}

SE_INT VPshift(VP *vp)
{
  SE_INT shift;
  SE_XLONG alignfix;
  SE_SHORT sfix;
  SE_INT ifix;
  SE_LONG lfix;

  if (vp->count != 3)
  {
    return VP_ERROR_VOPERAND_VPSHIFT;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPSHIFT;
  }

  if (vp->voperands[1].type != vp->voperands[0].type)
  {
    return VP_ERROR_VOPERAND_VPSHIFT;
  }

  switch (vp->voperands[2].type)
  {
    case SE_BYTE_T:
      shift = (SE_INT)*(SE_BYTE *)vp->voperands[2].pvalue;
      break;
    case SE_SHORT_T:
      shift = (SE_INT)SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[2].pvalue);
//      shift = (SE_INT)*(SE_SHORT *)vp->voperands[2].pvalue;
      break;
    case SE_INT_T:
      shift = (SE_INT)SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[2].pvalue);
//      shift = (SE_INT)*(SE_INT *)vp->voperands[2].pvalue;
      break;
    case SE_LONG_T:
      shift = (SE_INT)SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[2].pvalue);
//      shift = (SE_INT)*(SE_LONG *)vp->voperands[2].pvalue;
      break;
    default:
      return VP_ERROR_VOPERAND_VPSHIFT;
  }

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      if (shift > 0)
      {
	*(SE_BYTE *)vp->voperands[0].pvalue = *(SE_BYTE *)vp->voperands[1].pvalue >> shift;
      }
      else
      if (shift < 0)
      {
	*(SE_BYTE *)vp->voperands[0].pvalue = *(SE_BYTE *)vp->voperands[1].pvalue << -shift;
      }
      else
      {
	*(SE_BYTE *)vp->voperands[0].pvalue = *(SE_BYTE *)vp->voperands[1].pvalue;
      }
      break;
    case SE_SHORT_T:
      if (shift > 0)
      {
          sfix = SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue) >> shift;
	  memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//	*(SE_SHORT *)vp->voperands[0].pvalue = *(SE_SHORT *)vp->voperands[1].pvalue >> shift;
      }
      else
      if (shift < 0)
      {
          sfix = SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue) << -shift;
	  memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//	*(SE_SHORT *)vp->voperands[0].pvalue = *(SE_SHORT *)vp->voperands[1].pvalue << -shift;
      }
      else
      {
	  memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//	*(SE_SHORT *)vp->voperands[0].pvalue = *(SE_SHORT *)vp->voperands[1].pvalue;
      }
      break;
    case SE_INT_T:
      if (shift > 0)
      {
          ifix = SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue) >> shift;
	  memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//	*(SE_INT *)vp->voperands[0].pvalue = *(SE_INT *)vp->voperands[1].pvalue >> shift;
      }
      else
      if (shift < 0)
      {
          ifix = SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue) << -shift;
	  memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//	*(SE_INT *)vp->voperands[0].pvalue = *(SE_INT *)vp->voperands[1].pvalue << -shift;
      }
      else
      {
	  memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//	*(SE_INT *)vp->voperands[0].pvalue = *(SE_INT *)vp->voperands[1].pvalue;
      }
      break;
    case SE_LONG_T:
      if (shift > 0)
      {
          lfix = SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue) >> shift;
	  memcpy(vp->voperands[0].pvalue,&lfix,sizeof(SE_LONG));
//	*(SE_LONG *)vp->voperands[0].pvalue = *(SE_LONG *)vp->voperands[1].pvalue >> shift;
      }
      else
      if (shift < 0)
      {
          lfix = SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue) << -shift;
	  memcpy(vp->voperands[0].pvalue,&lfix,sizeof(SE_LONG));
//	*(SE_LONG *)vp->voperands[0].pvalue = *(SE_LONG *)vp->voperands[1].pvalue << -shift;
      }
      else
      {
	  memcpy(vp->voperands[0].pvalue,&lfix,sizeof(SE_LONG));
//	*(SE_LONG *)vp->voperands[0].pvalue = *(SE_LONG *)vp->voperands[1].pvalue;
      }
      break;
    default:
      return VP_ERROR_VOPERAND_VPSHIFT; 
  }

  return VP_SUCCESS;
}

SE_INT VPand(VP *vp)
{
  SE_XLONG alignfix;
  SE_SHORT sfix;
  SE_INT ifix;
  SE_LONG lfix;

  if (vp->count != 3)
  {
    return VP_ERROR_VOPERAND_VPAND;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPAND;
  }

  if (vp->voperands[1].type != vp->voperands[0].type)
  {
    return VP_ERROR_VOPERAND_VPAND;
  }

  if (vp->voperands[2].type != vp->voperands[1].type)
  {
    return VP_ERROR_VOPERAND_VPAND;
  }

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      *(SE_BYTE *)vp->voperands[0].pvalue = *(SE_BYTE *)vp->voperands[1].pvalue & *(SE_BYTE *)vp->voperands[2].pvalue;
      break;
    case SE_SHORT_T:
      sfix = SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[2].pvalue);
      sfix = sfix & SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue);
      memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//      *(SE_SHORT *)vp->voperands[0].pvalue = *(SE_SHORT *)vp->voperands[1].pvalue & *(SE_SHORT *)vp->voperands[2].pvalue;
      break;
    case SE_INT_T:
      ifix = SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[2].pvalue);
      ifix = ifix & SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue);
      memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//      *(SE_INT *)vp->voperands[0].pvalue = *(SE_INT *)vp->voperands[1].pvalue & *(SE_INT *)vp->voperands[2].pvalue;
      break;
    case SE_LONG_T:
      lfix = SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[2].pvalue);
      lfix = lfix & SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue);
      memcpy(vp->voperands[0].pvalue,&lfix,sizeof(SE_LONG));
//      *(SE_LONG *)vp->voperands[0].pvalue = *(SE_LONG *)vp->voperands[1].pvalue & *(SE_LONG *)vp->voperands[2].pvalue;
      break;
    default:
      return VP_ERROR_VOPERAND_VPAND; 
  }

  return VP_SUCCESS;
}

SE_INT VPor(VP *vp)
{
  SE_XLONG alignfix;
  SE_SHORT sfix;
  SE_INT ifix;
  SE_LONG lfix;

  if (vp->count != 3)
  {
    return VP_ERROR_VOPERAND_VPOR;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPOR;
  }

  if (vp->voperands[1].type != vp->voperands[0].type)
  {
    return VP_ERROR_VOPERAND_VPOR;
  }

  if (vp->voperands[2].type != vp->voperands[1].type)
  {
    return VP_ERROR_VOPERAND_VPOR;
  }

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      *(SE_BYTE *)vp->voperands[0].pvalue = *(SE_BYTE *)vp->voperands[1].pvalue | *(SE_BYTE *)vp->voperands[2].pvalue;
      break;
    case SE_SHORT_T:
      sfix = SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[2].pvalue);
      sfix = sfix | SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue);
      memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//      *(SE_SHORT *)vp->voperands[0].pvalue = *(SE_SHORT *)vp->voperands[1].pvalue | *(SE_SHORT *)vp->voperands[2].pvalue;
      break;
    case SE_INT_T:
      ifix = SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[2].pvalue);
      ifix = ifix | SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue);
      memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//      *(SE_INT *)vp->voperands[0].pvalue = *(SE_INT *)vp->voperands[1].pvalue | *(SE_INT *)vp->voperands[2].pvalue;
      break;
    case SE_LONG_T:
      lfix = SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[2].pvalue);
      lfix = lfix | SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue);
      memcpy(vp->voperands[0].pvalue,&lfix,sizeof(SE_LONG));
//      *(SE_LONG *)vp->voperands[0].pvalue = *(SE_LONG *)vp->voperands[1].pvalue | *(SE_LONG *)vp->voperands[2].pvalue;
      break;
    default:
      return VP_ERROR_VOPERAND_VPOR; 
  }

  return VP_SUCCESS;
}

SE_INT VPxor(VP *vp)
{
  SE_XLONG alignfix;
  SE_SHORT sfix;
  SE_INT ifix;
  SE_LONG lfix;

  if (vp->count != 3)
  {
    return VP_ERROR_VOPERAND_VPXOR;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPXOR;
  }

  if (vp->voperands[1].type != vp->voperands[0].type)
  {
    return VP_ERROR_VOPERAND_VPXOR;
  }

  if (vp->voperands[2].type != vp->voperands[1].type)
  {
    return VP_ERROR_VOPERAND_VPXOR;
  }

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      *(SE_BYTE *)vp->voperands[0].pvalue = *(SE_BYTE *)vp->voperands[1].pvalue ^ *(SE_BYTE *)vp->voperands[2].pvalue;
      break;
    case SE_SHORT_T:
      sfix = SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[2].pvalue);
      sfix = sfix ^ SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue);
      memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//      *(SE_SHORT *)vp->voperands[0].pvalue = *(SE_SHORT *)vp->voperands[1].pvalue ^ *(SE_SHORT *)vp->voperands[2].pvalue;
      break;
    case SE_INT_T:
      ifix = SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[2].pvalue);
      ifix = ifix ^ SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue);
      memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//      *(SE_INT *)vp->voperands[0].pvalue = *(SE_INT *)vp->voperands[1].pvalue ^ *(SE_INT *)vp->voperands[2].pvalue;
      break;
    case SE_LONG_T:
      lfix = SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[2].pvalue);
      lfix = lfix ^ SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue);
      memcpy(vp->voperands[0].pvalue,&lfix,sizeof(SE_LONG));
//      *(SE_LONG *)vp->voperands[0].pvalue = *(SE_LONG *)vp->voperands[1].pvalue ^ *(SE_LONG *)vp->voperands[2].pvalue;
      break;
    default:
      return VP_ERROR_VOPERAND_VPXOR; 
  }

  return VP_SUCCESS;
}

SE_INT VPnot(VP *vp)
{
  SE_XLONG alignfix;
  SE_SHORT sfix;
  SE_INT ifix;
  SE_LONG lfix;

  if (vp->count != 2)
  {
    return VP_ERROR_VOPERAND_VPNOT;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPNOT;
  }

  if (vp->voperands[1].type != vp->voperands[0].type)
  {
    return VP_ERROR_VOPERAND_VPNOT;
  }

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      *(SE_BYTE *)vp->voperands[0].pvalue = ~ *(SE_BYTE *)vp->voperands[1].pvalue;
      break;
    case SE_SHORT_T:
      sfix = ~ SE_XDTShortToAligned((SE_SHORT*)&alignfix,vp->voperands[1].pvalue);
      memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//      *(SE_SHORT *)vp->voperands[0].pvalue = ~ *(SE_SHORT *)vp->voperands[1].pvalue;
      break;
    case SE_INT_T:
      ifix = ~ SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue);
      memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//      *(SE_INT *)vp->voperands[0].pvalue = ~ *(SE_INT *)vp->voperands[1].pvalue;
      break;
    case SE_LONG_T:
      lfix = ~ SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue);
      memcpy(vp->voperands[0].pvalue,&lfix,sizeof(SE_LONG));
//      *(SE_LONG *)vp->voperands[0].pvalue = ~ *(SE_LONG *)vp->voperands[1].pvalue;
      break;
    default:
      return VP_ERROR_VOPERAND_VPNOT; 
  }

  return VP_SUCCESS;
}

SE_INT VPjump(VP *vp)
{
  SE_INT jump;
  SE_XLONG alignfix;

  if (vp->count != 2)
  {
    return VP_ERROR_VOPERAND_VPJUMP;
  }

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      jump = (SE_INT)*(SE_BYTE *)vp->voperands[0].pvalue;
      break;
    case SE_SHORT_T:
      jump = (SE_INT)SE_XDTShortToAligned((SE_XSHORT*)&alignfix,vp->voperands[0].pvalue);
//      jump = (SE_INT)*(SE_SHORT *)vp->voperands[0].pvalue;
      break;
    case SE_INT_T:
      jump = (SE_INT)SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[0].pvalue);
//      jump = (SE_INT)*(SE_INT *)vp->voperands[0].pvalue;
      break;
    case SE_LONG_T:
      jump = (SE_INT)SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[0].pvalue);
//      jump = (SE_INT)*(SE_LONG *)vp->voperands[0].pvalue;
      break;
    default:
      return VP_ERROR_VOPERAND_VPJUMP;
  }

  switch (vp->voperands[1].type)
  {
    case SE_BYTE_T:
      if (*(SE_BYTE *)vp->voperands[1].pvalue == 0)
      {
	vp->vip = jump;
      }
      break;
    case SE_SHORT_T:
      if (SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue) == 0)
//      if (*(SE_SHORT *)vp->voperands[1].pvalue == 0)
      {
	vp->vip = jump;
      }
      break;
    case SE_INT_T:
      if (SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue) == 0)
//      if (*(SE_INT *)vp->voperands[1].pvalue == 0)
      {
	vp->vip = jump;
      }
      break;
    case SE_LONG_T:
      if (SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue) == 0)
//      if (*(SE_LONG *)vp->voperands[1].pvalue == 0)
      {
        vp->vip = jump;
      }
      break;
    case SE_FLOAT_T:
      if (SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[1].pvalue) == 0)
//      if (*(SE_FLOAT *)vp->voperands[1].pvalue == 0)
      {
	vp->vip = jump;
      }
      break;
    case SE_DOUBLE_T:
      if (SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[1].pvalue) == 0)
//      if (*(SE_DOUBLE *)vp->voperands[1].pvalue == 0)
      {
	vp->vip = jump;
      }
      break;
    case SE_OPAQUE_T:
      if (*(SE_OPAQUE *)vp->voperands[1].pvalue == 0)
      {
	vp->vip = jump;
      }
      break;
    case SE_STRING_T:
      if (strcmp((*(SE_STRING *)vp->voperands[1].pvalue).data, "") == 0)
      {
	vp->vip = jump;
      }
      break;
    case SE_SPAWN_T:
      if (*(SE_SPAWN *)vp->voperands[1].pvalue == -1)
      {
	vp->vip = jump;
      }
      break;
    case SE_SEMAPHORE_T:
      if (*(SE_SEMAPHORE *)vp->voperands[1].pvalue == -1)
      {
	vp->vip = jump;
      }
      break;
    case SE_VARIABLE_T:
      if (*(SE_VARIABLE *)vp->voperands[1].pvalue == -1)
      {
	vp->vip = jump;
      }
      break;
    case SE_BLOCK_T:
      if ((SE_BLOCK *)vp->voperands[1].pvalue == (SE_BLOCK *)NULL)
      {
	vp->vip = jump;
      }
      break;
    default:
      return VP_ERROR_VOPERAND_VPJUMP; 
  }

  return VP_SUCCESS;
}

SE_INT VPskip(VP *vp)
{
  SE_XLONG alignfix;

  if (vp->count != 1)
  {
    return VP_ERROR_VOPERAND_VPSKIP;
  }

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      if (*(SE_BYTE *)vp->voperands[0].pvalue == 0)
      {
	vp->vip++;
      }
      break;
    case SE_SHORT_T:
      if (SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[0].pvalue) == 0)
//      if (*(SE_SHORT *)vp->voperands[0].pvalue == 0)
      {
	vp->vip++;
      }
      break;
    case SE_INT_T:
      if (SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[0].pvalue) == 0)
//      if (*(SE_INT *)vp->voperands[0].pvalue == 0)
      {
	vp->vip++;
      }
      break;
    case SE_LONG_T:
      if (SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[0].pvalue) == 0)
//      if (*(SE_LONG *)vp->voperands[0].pvalue == 0)
      {
        vp->vip++;
      }
      break;
    case SE_FLOAT_T:
      if (SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[0].pvalue) == 0)
//      if (*(SE_FLOAT *)vp->voperands[0].pvalue == 0)
      {
	vp->vip++;
      }
      break;
    case SE_DOUBLE_T:
      if (SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[0].pvalue) == 0)
//      if (*(SE_DOUBLE *)vp->voperands[0].pvalue == 0)
      {
	vp->vip++;
      }
      break;
    case SE_OPAQUE_T:
      if (*(SE_OPAQUE *)vp->voperands[0].pvalue == 0)
      {
	vp->vip++;
      }
      break;
    case SE_STRING_T:
      if (strcmp((*(SE_STRING *)vp->voperands[0].pvalue).data, "") == 0)
      {
	vp->vip++;
      }
      break;
    case SE_SPAWN_T:
      if (*(SE_SPAWN *)vp->voperands[0].pvalue == -1)
      {
	vp->vip++;
      }
      break;
    case SE_SEMAPHORE_T:
      if (*(SE_SEMAPHORE *)vp->voperands[0].pvalue == -1)
      {
	vp->vip++;
      }
      break;
    case SE_VARIABLE_T:
      if (*(SE_VARIABLE *)vp->voperands[0].pvalue == -1)
      {
	vp->vip++;
      }
      break;
    case SE_BLOCK_T:
      if ((SE_BLOCK *)vp->voperands[0].pvalue == (SE_BLOCK *)NULL)
      {
	vp->vip++;
      }
      break;
    default:
      return VP_ERROR_VOPERAND_VPSKIP; 
  }

  return VP_SUCCESS;
}

SE_INT VPtrace(VP *vp)
{
  SE_INT err;

  if ((err = SE_Trace(vp->engine, vp->count, vp->voperands)) != 0)
  {
    return err;
  }

  return VP_SUCCESS;
}

SE_INT VPtraceh(VP *vp)
{
  SE_INT err;

  if ((err = SE_Traceh(vp->engine, vp->count, vp->voperands)) != 0)
  {
    return err;
  }

  return VP_SUCCESS;
}

SE_INT VPreadtimer(VP *vp)
{
  SE_INT err;
  SE_LONG timer;
  SE_SHORT sfix;
  SE_INT ifix;
  SE_LONG lfix;
  SE_FLOAT ffix;
  SE_DOUBLE dfix;

  if (vp->count != 1)
  {
    return VP_ERROR_VOPERAND_VPRT;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPRT;
  }

  if ((err = SE_TimerRead(vp->engine, &timer)) != 0)
  {
    return err;
  }

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)timer;
      break;
    case SE_SHORT_T:
      sfix = (SE_SHORT)timer;
      memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//      *(SE_SHORT *)vp->voperands[0].pvalue = (SE_SHORT)timer;
      break;
    case SE_INT_T:
      ifix = (SE_INT)timer;
      memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//      *(SE_INT *)vp->voperands[0].pvalue = (SE_INT)timer;
      break;
    case SE_LONG_T:
      lfix = (SE_LONG)timer;
      memcpy(vp->voperands[0].pvalue,&lfix,sizeof(SE_LONG));
//      *(SE_LONG *)vp->voperands[0].pvalue = (SE_LONG)timer;
      break;
    case SE_FLOAT_T:
      ffix = (SE_FLOAT)timer;
      memcpy(vp->voperands[0].pvalue,&ffix,sizeof(SE_FLOAT));
//      *(SE_FLOAT *)vp->voperands[0].pvalue = (SE_FLOAT)timer;
      break;
    case SE_DOUBLE_T:
      dfix = (SE_DOUBLE)timer;
      memcpy(vp->voperands[0].pvalue,&dfix,sizeof(SE_DOUBLE));
//      *(SE_DOUBLE *)vp->voperands[0].pvalue = (SE_DOUBLE)timer;
      break;
    default:
      return VP_ERROR_VOPERAND_VPRT; 
  }

  return VP_SUCCESS;
}

SE_INT VPwaittimer(VP *vp)
{
  SE_INT err;
  SE_LONG timer;
  SE_XLONG alignfix;

  if (vp->count != 1)
  {
    return VP_ERROR_VOPERAND_VPWT;
  }

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      timer = (SE_LONG)*(SE_BYTE *)vp->voperands[0].pvalue;
      break;
    case SE_SHORT_T:
      timer = (SE_LONG)SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[0].pvalue);
//      timer = (SE_LONG)*(SE_SHORT *)vp->voperands[0].pvalue;
      break;
    case SE_INT_T:
      timer = (SE_LONG)SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[0].pvalue);
//      timer = (SE_LONG)*(SE_INT *)vp->voperands[0].pvalue;
      break;
    case SE_LONG_T:
      timer = (SE_LONG)SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[0].pvalue);
//      timer = (SE_LONG)*(SE_LONG *)vp->voperands[0].pvalue;
      break;
    case SE_FLOAT_T:
      timer = (SE_LONG)SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[0].pvalue);
//      timer = (SE_LONG)*(SE_FLOAT *)vp->voperands[0].pvalue;
      break;
    case SE_DOUBLE_T:
      timer = (SE_LONG)SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[0].pvalue);
//      timer = (SE_LONG)*(SE_DOUBLE *)vp->voperands[0].pvalue;
      break;
    default:
      return VP_ERROR_VOPERAND_VPWT; 
  }

  if ((err = SE_TimerWait(vp->engine, timer)) != 0)
  {
    return err;
  }

  return VP_SUCCESS;
}

SE_INT VPindex(VP *vp)
{
  SE_INT index;
  SE_SHORT sfix;
  SE_INT ifix;
  SE_LONG lfix;

  if (vp->count != 1)
  {
    return VP_ERROR_VOPERAND_VPINDEX;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPINDEX;
  }

  SE_Identifier(vp->engine, &index);

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)index;
      break;
    case SE_SHORT_T:
      sfix = (SE_SHORT)index;
      memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//      *(SE_SHORT *)vp->voperands[0].pvalue = (SE_SHORT)index;
      break;
    case SE_INT_T:
      ifix = (SE_INT)index;
      memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//      *(SE_INT *)vp->voperands[0].pvalue = (SE_INT)index;
      break;
    case SE_LONG_T:
      lfix = (SE_LONG)index;
      memcpy(vp->voperands[0].pvalue,&lfix,sizeof(SE_LONG));
//      *(SE_LONG *)vp->voperands[0].pvalue = (SE_LONG)index;
      break;
    default:
      return VP_ERROR_VOPERAND_VPINDEX; 
  }

  return VP_SUCCESS;
}

SE_INT VPuniform(VP *vp)
{
  SE_INT err;
  SE_DOUBLE value;
  SE_XLONG alignfix;
  SE_DOUBLE tmpval;

  SE_FLOAT ffix;
  SE_DOUBLE dfix;
  SE_SHORT sfix;
  SE_INT ifix;
  SE_LONG lfix;

  if (vp->count == 1)
  {
    if (vp->voperands_ix[0] == NONE)
    {
      return VP_ERROR_VOPERAND_VPUNIFORM;
    }

    if ((err = SE_Random(vp->engine, SE_RANDOM_UNIFORM, &value)) != 0)
    {
      return err;
    }

    switch (vp->voperands[0].type)
    {
      case SE_FLOAT_T:
        ffix = (SE_FLOAT)value;
        memcpy(vp->voperands[0].pvalue,&ffix,sizeof(SE_FLOAT));
//        *(SE_FLOAT *)vp->voperands[0].pvalue = (SE_FLOAT)value;
        break;
      case SE_DOUBLE_T:
        dfix = (SE_DOUBLE)value;
        memcpy(vp->voperands[0].pvalue,&dfix,sizeof(SE_DOUBLE));
//        *(SE_DOUBLE *)vp->voperands[0].pvalue = (SE_DOUBLE)value;
        break;
      default:
        return VP_ERROR_VOPERAND_VPUNIFORM; 
    }
  }
  else
  if (vp->count == 2)
  {
    if (vp->voperands_ix[0]  == NONE)
    {
      return VP_ERROR_VOPERAND_VPUNIFORM;
    }

    if (vp->voperands[1].type != vp->voperands[0].type)
    {
      return VP_ERROR_VOPERAND_VPUNIFORM;
    }

    if ((err = SE_Random(vp->engine, SE_RANDOM_UNIFORM, &value)) != 0)
    {
      return err;
    }

    switch (vp->voperands[0].type)
    {
      case SE_BYTE_T:
        *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)(value * (SE_DOUBLE)(*(SE_BYTE *)vp->voperands[1].pvalue - 1) + 0.5);
        break;
      case SE_SHORT_T:
        tmpval = value * (SE_DOUBLE)(SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue) - 1) + 0.5;
        sfix = (SE_SHORT)tmpval;
        memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//        *(SE_SHORT *)vp->voperands[0].pvalue = (SE_SHORT)(value * (SE_DOUBLE)(*(SE_SHORT *)vp->voperands[1].pvalue - 1) + 0.5);
        break;
      case SE_INT_T:
        tmpval = value * (SE_DOUBLE)(SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue) - 1) + 0.5;
        ifix = (SE_INT)tmpval;
        memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//        *(SE_INT *)vp->voperands[0].pvalue = (SE_INT)(value * (SE_DOUBLE)(SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue) - 1) + 0.5);
        break;
      case SE_LONG_T:
        tmpval = value * (SE_DOUBLE)(SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue) - 1) + 0.5;
        lfix = (SE_LONG)tmpval;
        memcpy(vp->voperands[0].pvalue,&lfix,sizeof(SE_LONG));
//        *(SE_LONG *)vp->voperands[0].pvalue = (SE_LONG)(value * (SE_DOUBLE)(SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue) - 1) + 0.5);
        break;
      default:
        return VP_ERROR_VOPERAND_VPUNIFORM; 
    }
  }
  else
  {
    return VP_ERROR_VOPERAND_VPUNIFORM;
  }


  return VP_SUCCESS;
}

SE_INT VPnormal(VP *vp)
{
  SE_INT err;
  SE_DOUBLE value;

  SE_FLOAT ffix;
  SE_DOUBLE dfix;

  if (vp->count != 1)
  {
    return VP_ERROR_VOPERAND_VPNORMAL;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPNORMAL;
  }

  if ((err = SE_Random(vp->engine, SE_RANDOM_NORMAL, &value)) != 0)
  {
    return err;
  }

  switch (vp->voperands[0].type)
  {
    case SE_FLOAT_T:
      ffix = (SE_FLOAT)value;
      memcpy(vp->voperands[0].pvalue,&ffix,sizeof(SE_FLOAT));
//      *(SE_FLOAT *)vp->voperands[0].pvalue = (SE_FLOAT)value;
      break;
    case SE_DOUBLE_T:
      dfix = (SE_DOUBLE)value;
      memcpy(vp->voperands[0].pvalue,&dfix,sizeof(SE_DOUBLE));
//      *(SE_DOUBLE *)vp->voperands[0].pvalue = (SE_DOUBLE)value;
      break;
    default:
      return VP_ERROR_VOPERAND_VPNORMAL; 
  }

  return VP_SUCCESS;
}

SE_INT VPdebug(VP *vp)
{
  char buf[SE_XSTRING_ALLOC], tmp[SE_XSTRING_ALLOC];
  int i;
  SE_XLONG alignfix;

  memset(buf, 0, SE_XSTRING_ALLOC);

  for (i = 0; i < vp->count; i++)
  {
    if (i > 0)
    {
        strcat(buf, ", ");
    }

    memset(tmp, 0, SE_XSTRING_ALLOC);

    switch (vp->voperands[i].type)
    {
    case SE_BYTE_T:
        sprintf(tmp, "BYTE %d", *(SE_BYTE *)vp->voperands[i].pvalue);
        break;
    case SE_SHORT_T:
        sprintf(tmp, "SHORT %d", SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[i].pvalue));
//        sprintf(tmp, "SHORT %d", *(SE_SHORT *)vp->voperands[i].pvalue);
        break;
    case SE_INT_T:
        sprintf(tmp, "INT %d", SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[i].pvalue));
//        sprintf(tmp, "INT %d", *(SE_INT *)vp->voperands[i].pvalue);
        break;
    case SE_LONG_T:
        sprintf(tmp, "LONG %"SE_XLONG_FMT"d", SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[i].pvalue));
//        sprintf(tmp, "LONG %"SE_XLONG_FMT"d", *(SE_LONG *)vp->voperands[i].pvalue);
        break;
    case SE_FLOAT_T:
        sprintf(tmp, "FLOAT %f", SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[i].pvalue));
//        sprintf(tmp, "FLOAT %f", *(SE_FLOAT *)vp->voperands[i].pvalue);
        break;
    case SE_DOUBLE_T:
        sprintf(tmp, "DOUBLE %f", SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[i].pvalue));
//        sprintf(tmp, "DOUBLE %f", *(SE_DOUBLE *)vp->voperands[i].pvalue);
        break;
    case SE_OPAQUE_T:
        sprintf(tmp, "OPAQUE %p", *(SE_POINTER *)vp->voperands[i].pvalue);
        break;
    case SE_STRING_T:
        sprintf(tmp, "STRING(%d) %s", SE_XDTIntToAligned((SE_XINT*)&alignfix,vp->voperands[i].pvalue), (*(SE_STRING *)vp->voperands[i].pvalue).data);
//        sprintf(tmp, "STRING(%d) %s", (*(SE_STRING *)vp->voperands[i].pvalue).size, (*(SE_STRING *)vp->voperands[i].pvalue).data);
        break;
    case SE_AGENT_T:
        sprintf(tmp, "AGENT %08X", SE_XDTIntToAligned((SE_AGENT *)&alignfix,vp->voperands[i].pvalue));
//        sprintf(tmp, "AGENT %08X", *(SE_AGENT *)vp->voperands[i].pvalue);
        break;
    case SE_SPAWN_T:
        sprintf(tmp, "SPAWN %08X", SE_XDTIntToAligned((SE_SPAWN *)&alignfix,vp->voperands[i].pvalue));
//        sprintf(tmp, "SPAWN %08X", *(SE_SPAWN *)vp->voperands[i].pvalue);
        break;
    case SE_SEMAPHORE_T:
        sprintf(tmp, "SEMAPHORE %08X", SE_XDTIntToAligned((SE_SEMAPHORE *)&alignfix,vp->voperands[i].pvalue));
//        sprintf(tmp, "SEMAPHORE %08X", *(SE_SEMAPHORE *)vp->voperands[i].pvalue);
        break;
    case SE_VARIABLE_T:
        sprintf(tmp, "VARIABLE %08X", SE_XDTIntToAligned((SE_VARIABLE *)&alignfix,vp->voperands[i].pvalue));
//        sprintf(tmp, "VARIABLE %08X", *(SE_VARIABLE *)vp->voperands[i].pvalue);
        break;
    default:
        sprintf(tmp, "UNKNOWN");
    }

    strcat(buf, tmp);
  }

#ifdef WIN32
  SE_Printf(vp->engine, "DEBUG [%s] win", buf);
#endif
#ifdef SOLARIS_I386
  SE_Printf(vp->engine, "DEBUG [%s] sol_i386", buf);
#endif
#ifdef SOLARIS
  SE_Printf(vp->engine, "DEBUG [%s] sol_sparc", buf);
#endif
#ifdef LINUX
  SE_Printf(vp->engine, "DEBUG [%s] lin_i386", buf);
#endif
#ifdef LINUX_S390
  SE_Printf(vp->engine, "DEBUG [%s] lin_s390", buf);
#endif
#ifdef AIX
  SE_Printf(vp->engine, "DEBUG [%s] aix_rs6000", buf);
#endif
#ifdef USS
  SE_Printf(vp->engine, "DEBUG [%s] uss", buf);
#endif
#ifdef HPUX
  SE_Printf(vp->engine, "DEBUG [%s] hpux", buf);
#endif

  return VP_SUCCESS;
}


SE_INT VPprint(VP *vp)
{
  char buf[SE_XSTRING_ALLOC], tmp[SE_XSTRING_ALLOC];
  int i;
  SE_XLONG alignfix;

  memset(buf, 0, SE_XSTRING_ALLOC);

  for (i = 0; i < vp->count; i++)
  {
    memset(tmp, 0, SE_XSTRING_ALLOC);

    switch (vp->voperands[i].type)
    {
    case SE_BYTE_T:
        sprintf(tmp, "%d", *(SE_BYTE *)vp->voperands[i].pvalue);
        break;
    case SE_SHORT_T:
        sprintf(tmp, "%d", SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[i].pvalue));
//        sprintf(tmp, "SHORT %d", *(SE_SHORT *)vp->voperands[i].pvalue);
        break;
    case SE_INT_T:
        sprintf(tmp, "%d", SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[i].pvalue));
//        sprintf(tmp, "INT %d", *(SE_INT *)vp->voperands[i].pvalue);
        break;
    case SE_LONG_T:
        sprintf(tmp, "%"SE_XLONG_FMT"d", SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[i].pvalue));
//        sprintf(tmp, "LONG %"SE_XLONG_FMT"d", *(SE_LONG *)vp->voperands[i].pvalue);
        break;
    case SE_FLOAT_T:
        sprintf(tmp, "%f", SE_XDTFloatToAligned((SE_FLOAT *)&alignfix,vp->voperands[i].pvalue));
//        sprintf(tmp, "FLOAT %f", *(SE_FLOAT *)vp->voperands[i].pvalue);
        break;
    case SE_DOUBLE_T:
        sprintf(tmp, "%f", SE_XDTDoubleToAligned((SE_DOUBLE *)&alignfix,vp->voperands[i].pvalue));
//        sprintf(tmp, "DOUBLE %f", *(SE_DOUBLE *)vp->voperands[i].pvalue);
        break;
    case SE_OPAQUE_T:
        sprintf(tmp, "%p", *(SE_POINTER *)vp->voperands[i].pvalue);
        break;
    case SE_STRING_T:
        sprintf(tmp, "%s", (*(SE_STRING *)vp->voperands[i].pvalue).data);
//        sprintf(tmp, "STRING(%d) %s", (*(SE_STRING *)vp->voperands[i].pvalue).size, (*(SE_STRING *)vp->voperands[i].pvalue).data);
        break;
    case SE_AGENT_T:
        sprintf(tmp, "AGENT %08X", SE_XDTIntToAligned((SE_AGENT *)&alignfix,vp->voperands[i].pvalue));
//        sprintf(tmp, "AGENT %08X", *(SE_AGENT *)vp->voperands[i].pvalue);
        break;
    case SE_SPAWN_T:
        sprintf(tmp, "SPAWN %08X", SE_XDTIntToAligned((SE_SPAWN *)&alignfix,vp->voperands[i].pvalue));
//        sprintf(tmp, "SPAWN %08X", *(SE_SPAWN *)vp->voperands[i].pvalue);
        break;
    case SE_SEMAPHORE_T:
        sprintf(tmp, "SEMAPHORE %08X", SE_XDTIntToAligned((SE_SEMAPHORE *)&alignfix,vp->voperands[i].pvalue));
//        sprintf(tmp, "SEMAPHORE %08X", *(SE_SEMAPHORE *)vp->voperands[i].pvalue);
        break;
    case SE_VARIABLE_T:
        sprintf(tmp, "VARIABLE %08X", SE_XDTIntToAligned((SE_VARIABLE *)&alignfix,vp->voperands[i].pvalue));
//        sprintf(tmp, "VARIABLE %08X", *(SE_VARIABLE *)vp->voperands[i].pvalue);
        break;
    default:
        sprintf(tmp, "UNKNOWN");
    }

    strcat(buf, tmp);
  }

  SE_Printf(vp->engine, "%s", buf);
  return VP_SUCCESS;
}

SE_INT VPcall(VP *vp)
{
  SE_INT err, procedure, i;
  SE_XLONG alignfix;

  SE_SHORT sfix;
  SE_INT ifix;
  SE_LONG lfix;

  if (vp->count < 2)
  {
    return VP_ERROR_VOPERAND_VPCALL;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPCALL;
  }

  switch (vp->voperands[1].type)
  {
    case SE_BYTE_T:
      procedure = (SE_INT)*(SE_BYTE *)vp->voperands[1].pvalue;
      break;
    case SE_SHORT_T:
      procedure = (SE_INT)SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue);
//      procedure = (SE_INT)*(SE_SHORT *)vp->voperands[1].pvalue;
      break;
    case SE_INT_T:
      procedure = (SE_INT)SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue);
//      procedure = (SE_INT)*(SE_INT *)vp->voperands[1].pvalue;
      break;
    case SE_LONG_T:
      procedure = (SE_INT)SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue);
//      procedure = (SE_INT)*(SE_LONG *)vp->voperands[1].pvalue;
      break;
    default:
      return VP_ERROR_VOPERAND_VPCALL;
  }

  err = SE_Procedure(vp->engine, procedure, vp->count - 2, vp->voperands + 2);

  for (i = 2; i < vp->count; i++)
  {
      if (vp->voperands_ix[i] != NONE)
      {
	      vp->vregisters_vx[vp->voperands_ix[i]] = VP_VREGISTER_VX_UNKNOWN;
      }
  }

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      *(SE_BYTE *)vp->voperands[0].pvalue = (SE_BYTE)err;
      break;
    case SE_SHORT_T:
      sfix = (SE_SHORT)err;
      memcpy(vp->voperands[0].pvalue,&sfix,sizeof(SE_SHORT));
//      *(SE_SHORT *)vp->voperands[0].pvalue = (SE_SHORT)err;
      break;
    case SE_INT_T:
      ifix = (SE_INT)err;
      memcpy(vp->voperands[0].pvalue,&ifix,sizeof(SE_INT));
//      *(SE_INT *)vp->voperands[0].pvalue = (SE_INT)err;
      break;
    case SE_LONG_T:
      lfix = (SE_LONG)err;
      memcpy(vp->voperands[0].pvalue,&lfix,sizeof(SE_LONG));
//      *(SE_LONG *)vp->voperands[0].pvalue = (SE_LONG)err;
      break;
    default:
      return VP_ERROR_VOPERAND_VPCALL; 
  }

  return VP_SUCCESS;
}

SE_INT VPret(VP *vp)
{
  SE_XLONG alignfix;

  if (vp->count != 1)
  {
    return VP_ERROR_VOPERAND_VPRET;
  }

  switch (vp->voperands[0].type)
  {
    case SE_BYTE_T:
      vp->vrc = (SE_INT)*(SE_BYTE *)vp->voperands[0].pvalue;
      vp->vip = (SE_SHORT)(-1);
      break;
    case SE_SHORT_T:
      vp->vrc = (SE_INT)SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[0].pvalue);
//      vp->vrc = (SE_INT)*(SE_SHORT *)vp->voperands[0].pvalue;
      vp->vip = (SE_SHORT)(-1);
      break;
    case SE_INT_T:
      vp->vrc = (SE_INT)SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[0].pvalue);
//      vp->vrc = (SE_INT)*(SE_INT *)vp->voperands[0].pvalue;
      vp->vip = (SE_SHORT)(-1);
      break;
    case SE_LONG_T:
      vp->vrc = (SE_INT)SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[0].pvalue);
//      vp->vrc = (SE_INT)*(SE_LONG *)vp->voperands[0].pvalue;
      vp->vip = (SE_SHORT)(-1);
      break;
    default:
      return VP_ERROR_VOPERAND_VPRET; 
  }

  return VP_SUCCESS;
}

SE_INT VPcat(VP *vp)
{

  if (vp->count != 2)
  {
    return VP_ERROR_VOPERAND_VPCAT;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPCAT;
  }

  if (vp->voperands[1].type != vp->voperands[0].type)
  {
    return VP_ERROR_VOPERAND_VPCAT;
  }

  switch (vp->voperands[0].type)
  {
    case SE_STRING_T:
      {
	    SE_STRING *s0 = (SE_STRING *)vp->voperands[0].pvalue;
	    int l0 = VP_VREGISTER_VX_UNKNOWN;
	    SE_STRING *s1 = (SE_STRING *)vp->voperands[1].pvalue;
            int l1 = VP_VREGISTER_VX_UNKNOWN;

	    if (vp->voperands_ix[0] != NONE)
	    {
	        l0 = vp->vregisters_vx[vp->voperands_ix[0]];
	    }

	    if (l0 < 0)
	    {
	        l0 = strlen(s0->data);
	    }

	    if (vp->voperands_ix[1] != NONE)
	    {
	        l1 = vp->vregisters_vx[vp->voperands_ix[1]];
	    }

	    if (l1 < 0)
	    {
	        l1 = strlen(s1->data);
	    }

        if (! ((l0 + l1 + 1) < s0->size))
        {
            SE_Printf(vp->engine, "VPcat: String overflow ! ((%d + %d + 1) < %d)",  l0, l1, s0->size);
            return VP_ERROR_VOPERAND_VPCAT;
        }

        memcpy(s0->data + l0, s1->data, l1 + 1);

	    if (vp->voperands_ix[0] != NONE)
	    {
	        vp->vregisters_vx[vp->voperands_ix[0]] = l0 + l1;
	    }
      }
      break;
    default:
      return VP_ERROR_VOPERAND_VPCAT;
  }

  return VP_SUCCESS;
}

SE_INT VPfetch(VP *vp)
{
  SE_INT err;

  //VPfetch doubles up for VPfetchAdd as well at the moment
  if (vp->count != 2 && vp->count != 3)
  {
    return VP_ERROR_VOPERAND_VPFETCH;
  }

  if (vp->voperands[0].type != SE_VARIABLE_T &&
	  vp->voperands[0].type != SE_SEMAPHORE_T)
  {
    return VP_ERROR_VOPERAND_VPFETCH;
  }

  if (vp->voperands_ix[1] == NONE)
  {
    return VP_ERROR_VOPERAND_VPFETCH;
  }

  if (vp->voperands[0].type == SE_SEMAPHORE_T) {

    if ((err = SE_SemaphoreFetch(vp->engine, *(SE_SEMAPHORE *)vp->voperands[0].pvalue, &vp->voperands[1])) != 0)
	{
	  return err;
	}

  } else {

	// standard variable fetch
    if (vp->count == 2) {

		if (*(SE_VARIABLE *)vp->voperands[0].pvalue == (SE_VARIABLE)(-1))
		{
		  return VP_ERROR_VOPERAND_VPFETCH;
		}

		if ((err = SE_VariableFetch(vp->engine, *(SE_VARIABLE *)vp->voperands[0].pvalue, &vp->voperands[1])) != 0)
		{
		  return err;
		}

	// variable fetchadd
	} else {

		if (*(SE_VARIABLE *)vp->voperands[0].pvalue == (SE_VARIABLE)(-1))
		{
		  return VP_ERROR_VOPERAND_VPFETCH;
		}

		if ((err = SE_VariableFetchAdd(vp->engine, *(SE_VARIABLE *)vp->voperands[0].pvalue, &vp->voperands[1], &vp->voperands[2])) != 0)
		{
		  return err;
		}

	}
  }

/*
  switch (vp->voperands[1].type) 
  {
    case SE_BYTE_T:
      // do nothing
      break;
    case SE_SHORT_T:
      SE_XDTShortToNative(vp->voperands[1].pvalue);
      break;
    case SE_INT_T:
    case SE_FLOAT_T:
      SE_XDTIntToNative(vp->voperands[1].pvalue);
      break;
    case SE_LONG_T:
    case SE_DOUBLE_T:
      SE_XDTLongToNative(vp->voperands[1].pvalue);
      break;
    case SE_STRING_T:
      break;
  }//end switch
*/

  if (vp->voperands_ix[1] != NONE)
  {
      vp->vregisters_vx[vp->voperands_ix[1]] = VP_VREGISTER_VX_UNKNOWN;
  }

  return VP_SUCCESS;
}

SE_INT VPstore(VP *vp)
{
  SE_XINT err;
  //SE_XLONG alignfix;

  if (vp->count != 2)
  {
    return VP_ERROR_VOPERAND_VPSTORE;
  }

  //@@SEM WORK
  //we want to be able to store semaphore count values now too
  //
  if (vp->voperands[0].type != SE_VARIABLE_T &&
	  vp->voperands[0].type != SE_SEMAPHORE_T)
  {
    return VP_ERROR_VOPERAND_VPSTORE;
  }

  if (*(SE_VARIABLE *)vp->voperands[0].pvalue == (SE_VARIABLE)(-1))
  {
    return VP_ERROR_VOPERAND_VPSTORE;
  }

  if (vp->voperands[0].type == SE_SEMAPHORE_T) {
    if ((err = SE_SemaphoreStore(vp->engine, *(SE_SEMAPHORE *)vp->voperands[0].pvalue, &vp->voperands[1])) != 0)
	{
      return err;
	}
  } else {
    if ((err = SE_VariableStore(vp->engine, *(SE_VARIABLE *)vp->voperands[0].pvalue, &vp->voperands[1])) != 0)
    {
      return err;
	}
  }

  return VP_SUCCESS;
}

SE_INT VPsignal(VP *vp)
{
  SE_INT err, count;
  SE_XLONG alignfix;

  if (vp->count != 2)
  {
    return VP_ERROR_VOPERAND_VPSIGNAL;
  }

  if (vp->voperands[0].type != SE_SEMAPHORE_T)
  {
    return VP_ERROR_VOPERAND_VPSIGNAL;
  }

  switch (vp->voperands[1].type)
  {
    case SE_BYTE_T:
      count = (SE_INT)*(SE_BYTE *)vp->voperands[1].pvalue;
      break;
    case SE_SHORT_T:
      count = (SE_INT)SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue);
//      count = (SE_INT)*(SE_SHORT *)vp->voperands[1].pvalue;
      break;
    case SE_INT_T:
      count = (SE_INT)SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue);
//      count = (SE_INT)*(SE_INT *)vp->voperands[1].pvalue;
      break;
    case SE_LONG_T:
      count = (SE_INT)SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue);
//      count = (SE_INT)*(SE_LONG *)vp->voperands[1].pvalue;
      break;
    default:
      return VP_ERROR_VOPERAND_VPSIGNAL;
  }

  if (*(SE_SEMAPHORE *)vp->voperands[0].pvalue == (SE_SEMAPHORE)(-1))
  {
    return VP_ERROR_VOPERAND;
  }

  if ((err = SE_SemaphoreSignal(vp->engine, *(SE_SEMAPHORE *)vp->voperands[0].pvalue, count)) != 0)
  {
    return err;
  }

  return VP_SUCCESS;
}

SE_INT VPwait(VP *vp)
{
  SE_INT err, count;
  SE_XLONG alignfix;

  if (vp->count != 2)
  {
    return VP_ERROR_VOPERAND_VPWAIT;
  }

  if (vp->voperands[0].type != SE_SEMAPHORE_T)
  {
    return VP_ERROR_VOPERAND_VPWAIT;
  }

  switch (vp->voperands[1].type)
  {
    case SE_BYTE_T:
      count = (SE_INT)*(SE_BYTE *)vp->voperands[1].pvalue;
      break;
    case SE_SHORT_T:
      count = (SE_INT)SE_XDTShortToAligned((SE_SHORT *)&alignfix,vp->voperands[1].pvalue);
//      count = (SE_INT)*(SE_SHORT *)vp->voperands[1].pvalue;
      break;
    case SE_INT_T:
      count = (SE_INT)SE_XDTIntToAligned((SE_INT *)&alignfix,vp->voperands[1].pvalue);
//      count = (SE_INT)*(SE_INT *)vp->voperands[1].pvalue;
      break;
    case SE_LONG_T:
      count = (SE_INT)SE_XDTLongToAligned((SE_LONG *)&alignfix,vp->voperands[1].pvalue);
//      count = (SE_INT)*(SE_LONG *)vp->voperands[1].pvalue;
      break;
    default:
      return VP_ERROR_VOPERAND_VPWAIT;
  }
  
  if (*(SE_SEMAPHORE *)vp->voperands[0].pvalue == (SE_SEMAPHORE)(-1))
  {
    return VP_ERROR_VOPERAND_VPWAIT;
  }

  if ((err = SE_SemaphoreWait(vp->engine, *(SE_SEMAPHORE *)vp->voperands[0].pvalue, count)) != 0)
  {
    return err;
  }

  return VP_SUCCESS;
}

SE_INT VPattach(VP *vp)
{
  SE_INT err;
  SE_XLONG alignfix;

  if (vp->count != 1)
  {
    return VP_ERROR_VOPERAND_VPATTACH;
  }

  switch (vp->voperands[0].type)
  {
    case SE_SEMAPHORE_T:
    {
      if (SE_XDTIntToAligned((SE_SEMAPHORE *)&alignfix,vp->voperands[0].pvalue) == (SE_SEMAPHORE)(-1))
//      if (*(SE_SEMAPHORE *)vp->voperands[0].pvalue == (SE_SEMAPHORE)(-1))
      {
	return VP_ERROR_VOPERAND_VPATTACH;
      }

      if ((err = SE_SemaphoreAttach(vp->engine, SE_XDTIntToAligned((SE_SEMAPHORE *)&alignfix,vp->voperands[0].pvalue))) != 0)
//      if ((err = SE_SemaphoreAttach(vp->engine, *(SE_SEMAPHORE *)vp->voperands[0].pvalue)) != 0)
      {
	return err;
      }

      break;
    }
    case SE_VARIABLE_T:
    {
      if (SE_XDTIntToAligned((SE_VARIABLE *)&alignfix,vp->voperands[0].pvalue) == (SE_VARIABLE)(-1))
//      if (*(SE_VARIABLE *)vp->voperands[0].pvalue == (SE_VARIABLE)(-1))
      {
	return VP_ERROR_VOPERAND_VPATTACH;
      }

      if ((err = SE_VariableAttach(vp->engine, SE_XDTIntToAligned((SE_VARIABLE *)&alignfix,vp->voperands[0].pvalue))) != 0)
//      if ((err = SE_VariableAttach(vp->engine, *(SE_VARIABLE *)vp->voperands[0].pvalue)) != 0)
      {
	return err;
      }

      break;
    }
    case SE_SPAWN_T:
      return VP_ERROR_VOPERAND_VPATTACH;
      break;
    default:
      return VP_ERROR_VOPERAND_VPATTACH; 
  }

  return VP_SUCCESS;
}

SE_INT VPdetach(VP *vp)
{
  SE_INT err;

  if (vp->count != 1)
  {
    return VP_ERROR_VOPERAND_VPDETACH;
  }

  switch (vp->voperands[0].type)
  {
    case SE_SEMAPHORE_T:
    {
      if (*(SE_SEMAPHORE *)vp->voperands[0].pvalue == (SE_SEMAPHORE)(-1))
      {
	return VP_ERROR_VOPERAND_VPDETACH;
      }

      if ((err = SE_SemaphoreDetach(vp->engine, *(SE_SEMAPHORE *)vp->voperands[0].pvalue)) != 0)
      {
	return err;
      }

      break;
    }
    case SE_VARIABLE_T:
    {
      if (*(SE_VARIABLE *)vp->voperands[0].pvalue == (SE_VARIABLE)(-1))
      {
	return VP_ERROR_VOPERAND_VPDETACH;
      }

      if ((err = SE_VariableDetach(vp->engine, *(SE_VARIABLE *)vp->voperands[0].pvalue)) != 0)
      {
	return err;
      }

      break;
    }
    case SE_SPAWN_T:
      return VP_ERROR_VOPERAND_VPDETACH;
      break;
    default:
      return VP_ERROR_VOPERAND_VPDETACH; 
  }

  return VP_SUCCESS;
}

SE_INT VPcreate(VP *vp)
{
  SE_INT err, tag, flags;
  SE_XLONG alignfix;

  if (vp->count < 3)
  {
#ifdef DEBUG
printf("count problem\n");
#endif
    return VP_ERROR_VOPERAND_VPCREATE;
  }

  if (vp->voperands_ix[0] == NONE)
  {
#ifdef DEBUG
printf("no operands ?????\n");
#endif
    return VP_ERROR_VOPERAND_VPCREATE;
  }

  switch (vp->voperands[1].type)
  {
    case SE_BYTE_T:
      tag = (SE_INT)*(SE_BYTE *)vp->voperands[1].pvalue;
      break;
    case SE_SHORT_T:
      tag = (SE_INT)SE_XDTShortToAligned((SE_XSHORT*)&alignfix,vp->voperands[1].pvalue);
//      tag = (SE_INT)*(SE_SHORT *)vp->voperands[1].pvalue;
      break;
    case SE_INT_T:
      tag = (SE_INT)SE_XDTIntToAligned((SE_XINT*)&alignfix,vp->voperands[1].pvalue);
//      tag = (SE_INT)*(SE_INT *)vp->voperands[1].pvalue;
      break;
    case SE_LONG_T:
      tag = (SE_INT)SE_XDTLongToAligned((SE_LONG*)&alignfix,vp->voperands[1].pvalue);
//      tag = (SE_INT)*(SE_LONG *)vp->voperands[1].pvalue;
      break;
    default:
#ifdef DEBUG
printf("operand 1 error\n");
#endif
      return VP_ERROR_VOPERAND_VPCREATE;
  }

  switch (vp->voperands[2].type)
  {
    case SE_BYTE_T:
      flags = (SE_INT)*(SE_BYTE *)vp->voperands[2].pvalue;
      break;
    case SE_SHORT_T:
      flags = (SE_INT)SE_XDTShortToAligned((SE_XSHORT*)&alignfix,vp->voperands[2].pvalue);
//      flags = (SE_INT)*(SE_SHORT *)vp->voperands[2].pvalue;
      break;
    case SE_INT_T:
      flags = (SE_INT)SE_XDTIntToAligned((SE_XINT*)&alignfix,vp->voperands[2].pvalue);
//      flags = (SE_INT)*(SE_INT *)vp->voperands[2].pvalue;
      break;
    case SE_LONG_T:
      flags = (SE_INT)SE_XDTLongToAligned((SE_LONG*)&alignfix,vp->voperands[2].pvalue);
//      flags = (SE_INT)*(SE_LONG *)vp->voperands[2].pvalue;
      break;
    default:
#ifdef DEBUG
printf("operand 2 error\n");
#endif
      return VP_ERROR_VOPERAND_VPCREATE;
  }

  switch (vp->voperands[0].type)
  {
    case SE_SEMAPHORE_T:
    {
      if (vp->count != 3)
      {
	return VP_ERROR_VOPERAND_VPCREATE;
      }

      if (*(SE_SEMAPHORE *)vp->voperands[0].pvalue != (SE_SEMAPHORE)(-1))
      {
	return VP_ERROR_VOPERAND_VPCREATE;
      }

      if ((err = SE_SemaphoreCreate(vp->engine, tag, flags, (SE_SEMAPHORE *)vp->voperands[0].pvalue)) != 0)
      {
	return err;
      }

      break;
    }
    case SE_VARIABLE_T:
    {
      if (vp->count != 3)
      {
	return VP_ERROR_VOPERAND_VPCREATE;
      }

      if (*(SE_VARIABLE *)vp->voperands[0].pvalue != (SE_VARIABLE)(-1))
      {
	return VP_ERROR_VOPERAND_VPCREATE;
      }

      if ((err = SE_VariableCreate(vp->engine, tag, flags, (SE_VARIABLE *)vp->voperands[0].pvalue)) != 0)
      {
	return err;
      }

      break;
    }
    case SE_SPAWN_T:
    {
      SE_INT procedure, cluster_count;
#ifdef DEBUG
printf("got to th spawn bit ok\n");
#endif

    if (vp->count < 5)
      {
#ifdef DEBUG
printf("count less than 5 for the spawn\n");
#endif
	return VP_ERROR_VOPERAND;
      }

//      switch (vp->voperands[3].type)
//      {
//      case SE_BYTE_T:
//	count = (SE_INT)*(SE_BYTE *)vp->voperands[3].pvalue;
//	break;
//      case SE_SHORT_T:
//	count = (SE_INT)SE_XDTShortToAligned((SE_XSHORT*)&alignfix,vp->voperands[3].pvalue);
//	break;
//      case SE_INT_T:
//	count = (SE_INT)SE_XDTIntToAligned((SE_XINT*)&alignfix,vp->voperands[3].pvalue);
//	break;
//      case SE_LONG_T:
//	count = (SE_INT)SE_XDTLongToAligned((SE_XLONG*)&alignfix,vp->voperands[3].pvalue);
//	break;
//      default:
//printf("invalid type operand 3\n");
//	return VP_ERROR_VOPERAND_VPCREATE;
//      }

      switch (vp->voperands[3].type)
      {
      case SE_BYTE_T:
		procedure = (SE_INT)*(SE_BYTE *)vp->voperands[3].pvalue;
		break;
      case SE_SHORT_T:
		procedure = (SE_INT)SE_XDTShortToAligned((SE_XSHORT*)&alignfix,vp->voperands[3].pvalue);
		break;
      case SE_INT_T:
		procedure = (SE_INT)SE_XDTIntToAligned((SE_XINT*)&alignfix,vp->voperands[3].pvalue);
		break;
      case SE_LONG_T:
		procedure = (SE_INT)SE_XDTLongToAligned((SE_XLONG*)&alignfix,vp->voperands[3].pvalue);
		break;
      default:
#ifdef DEBUG
printf("invalid type operand 3 (procedure)\n");
#endif
		return VP_ERROR_VOPERAND_VPCREATE;
      }

      switch (vp->voperands[4].type)
      {
      case SE_BYTE_T:
		cluster_count = (SE_INT)*(SE_BYTE *)vp->voperands[4].pvalue;
		break;
      case SE_SHORT_T:
		cluster_count = (SE_INT)SE_XDTShortToAligned((SE_XSHORT*)&alignfix,vp->voperands[4].pvalue);
		break;
      case SE_INT_T:
		cluster_count = (SE_INT)SE_XDTIntToAligned((SE_XINT*)&alignfix,vp->voperands[4].pvalue);
		break;
      case SE_LONG_T:
		cluster_count = (SE_INT)SE_XDTLongToAligned((SE_XLONG*)&alignfix,vp->voperands[4].pvalue);
		break;
      default:
#ifdef DEBUG
printf("invalid type operand 4 (cluster count)\n");
#endif
		return VP_ERROR_VOPERAND_VPCREATE;
      }

      if (*(SE_SPAWN *)vp->voperands[0].pvalue != (SE_SPAWN)(-1))
      {
#ifdef DEBUG
printf("spawn already defined (used)\n");
#endif
		return VP_ERROR_VOPERAND_VPCREATE;
      }

//@@      if ((err = SE_Spawn(vp->engine, tag, flags, count, procedure, vp->count - 5, vp->voperands + 5, (SE_SPAWN *)vp->voperands[0].pvalue)) != 0)
#ifdef DEBUG
printf("vp->count = %d, clustercount = %d\n",vp->count,cluster_count);
#endif
      if ((err = SE_Spawn(vp->engine, tag, flags, cluster_count, vp->voperands + 5, procedure, vp->count - (5 + (2*cluster_count)), vp->voperands + (5 + (2*cluster_count)), (SE_SPAWN *)vp->voperands[0].pvalue)) != 0)
      {
#ifdef DEBUG
printf("Engine spawn error %d\n",err);
#endif
		return err;
      }

      break;
    }
    default:
#ifdef DEBUG
printf("operator not a spawn operation or anything else!?\n");
#endif
      return VP_ERROR_VOPERAND_VPCREATE; 
  }

  return VP_SUCCESS;
}

SE_INT VPdelete(VP *vp)
{
  SE_INT err;

  if (vp->count != 1)
  {
    return VP_ERROR_VOPERAND_VPDELETE;
  }

  if (vp->voperands_ix[0] == NONE)
  {
    return VP_ERROR_VOPERAND_VPDELETE;
  }

  switch (vp->voperands[0].type)
  {
    case SE_SEMAPHORE_T:
    {
      if (*(SE_SEMAPHORE *)vp->voperands[0].pvalue == (SE_SEMAPHORE)(-1))
      {
	return VP_ERROR_VOPERAND_VPDELETE;
      }

      if ((err = SE_SemaphoreDelete(vp->engine, *(SE_SEMAPHORE *)vp->voperands[0].pvalue)) != 0)
      {
	      return err;
      }

      *(SE_SEMAPHORE *)vp->voperands[0].pvalue = (SE_SEMAPHORE)(-1);

      break;
    }
    case SE_VARIABLE_T:
    {
      if (*(SE_VARIABLE *)vp->voperands[0].pvalue == (SE_VARIABLE)(-1))
      {
	return VP_ERROR_VOPERAND_VPDELETE;
      }

      if ((err = SE_VariableDelete(vp->engine, *(SE_VARIABLE *)vp->voperands[0].pvalue)) != 0)
      {
	      return err;
      }

      *(SE_VARIABLE *)vp->voperands[0].pvalue = (SE_VARIABLE)(-1);

      break;
    }
    case SE_SPAWN_T:
    {
      if (*(SE_SPAWN *)vp->voperands[0].pvalue == (SE_SPAWN)(-1))
      {
	return VP_ERROR_VOPERAND_VPDELETE;
      }

      if ((err = SE_Await(vp->engine, *(SE_SPAWN *)vp->voperands[0].pvalue)) != 0)
      {
	      return err;
      }

      *(SE_SPAWN *)vp->voperands[0].pvalue = (SE_SPAWN)(-1);

      break;
    }
    default:
      return VP_ERROR_VOPERAND_VPDELETE; 
  }

  return VP_SUCCESS;
}

/***********************************************************************
 * EOF
 ***********************************************************************/
