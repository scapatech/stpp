/*
 * @(#)VOperation.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.program;

import java.util.*;

/** VOperation is the class used to describe a virtual operation in a virtual processor.
 * The consumer should construct VOperation objects for the virtual operations needed
 * by the virtual procedure and add the virtual operations to the virtual processor. Note
 * that the virtual operation does not check whether the virtual operands are valid until
 * runtime checks are made within the engine; take care here.
 */

public class VOperation extends VInstruction
{
    private boolean committed = false;
    private int     vopcode   = 0;
    private Vector  voperands = null;

    /** Constructor of a new VOperation.
     * @param vopcode a virtual opcode of the VProcessor which must be
     * one of the VOPERATION_XXX codes defined in the VProcessor class.
     */

    public VOperation(int vopcode) throws ProgramException
    {
    	this.vopcode = vopcode;
	voperands = new Vector();
    }

    /** Adds a VOperand to the voperand vector of the voperation. Note that
     * there is a limit (31) on the number of virtual operands to a virtual
     * operation.
     * @param voperand the voperand added to the voperand list.
     */

    public void addVOperand(VOperand voperand) throws ProgramException
    {
    	if (committed)
        {
    	    throw new ProgramException("Commited VOperation cannot accept another VOperand");
	}

	if (! (voperands.size() < VProcessor.VOPERAND_LIMIT))
        {
	  throw new ProgramException("VOperand overflow");
	}

	voperands.addElement(voperand);
    }

    /** Commits the VOperation after which add methods must not be invoked.
     * This method is intended for use in VProcessor.
     */

    protected void commit() throws ProgramException
    {
	committed = true;
    }

    /** Returns the vopcode of the voperation.  This method is
     * intended for use in VProcessor.
     */

    protected int getVOpcode() throws ProgramException
    {
	return vopcode;
    }

    /** Returns the voperand vector of the voperation. This method is
     * intended for use in VProcessor.
     */

    protected Vector getVOperands() throws ProgramException
    {
      return voperands;
    }

}
