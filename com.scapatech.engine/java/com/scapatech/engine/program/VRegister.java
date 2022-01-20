/*
 * @(#)VRegister.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.program;

/** VRegister is the class used to describe a virtual register of a virtual procedure. The
 * consumer should construct VRegister objects for the virtual registers needed by the virtual
 * procedure and add the virtual registers to the virtual processor.
 * Note that all virtual registers must be added to the virtual processor <i>before</i> any
 * virtual operations are added to the virtual processor.
 */

public class VRegister extends VDeclarator
{
    private int    indicator = (-1);
    private int    qualifier = 0;

    /** Constructor of a new VRegister.
     * @param name the name of the register
     * @param argument true if the register is a procedure argument
     * @param indicator the type indicator of the register which must be an SE_ type defined in Program
     * @param qualifier the type qualifier which is the number of characters to allocate for a string type and otherwise ignored
     */

    public VRegister(String name, boolean argument, int indicator, int qualifier) throws ProgramException
    {
	    this.name = name;
	    this.indicator = indicator;
	    this.qualifier = qualifier;

	    if (argument)
	    {
	      this.indicator |= VProcessor.VREGISTER_VARGUMENT;
	    }
    }

    protected int getIndicator() throws ProgramException
    {
    	return indicator;
    }

    protected int getQualifier() throws ProgramException
    {
    	return qualifier;
    }

}


