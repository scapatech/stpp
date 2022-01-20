/*
 * @(#)Procedure.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.program;

import com.scapatech.engine.utils.*;

/** Procedure is the class used to describe an engine program procedure.
 * The consumer should construct one or more Procedure objects as needed
 * by the program and add the procedures to the program. There are three
 * kinds of procedures.
 */

public class Procedure extends Declarator
{
    private int        component = (-1);
    private int        method    = (-1);
    private VProcessor vp        = null;
    
    /** Constructs a standard procedure identifed by name.
     * The procedure is an instance of the standard <I>nil</I> method,
     * which accepts any arguments, performs no actions, and succeeds.
     * @param name the name of the procedure 
     */

    public Procedure(String name) throws ProgramException
    {
	    this.name = name;
	    this.component = -1; // defer standard component index
	    this.method = 0; // nil method number zero
    }

    /** Constructs a standard procedure identifed by name.
     * The procedure is an instance of the standard <I>vp</I> method,
     * which is executed by the virtual processor bytecode interpreter.
     * @param name the name of the procedure 
     * @param vp   th virtual processor description
     */

    public Procedure(String name, VProcessor vp) throws ProgramException
    {
	    this.name = name;
	    this.component = -1; // defer standard component index
	    this.method = 1; // vp method number
	    this.vp = vp;
    }

    /** Constructs an external procedure identifed by name.
     * The procedure is an instance of a numbered method of a component.
     * <b>Note:</b> the component <i>must</i> have been added to the program,
     * else things could get pretty wierd around here, really.
     * @param name the name of the procedure 
     * @param component the component which provides the numbered method
     * @param method the method number of the method in the component
     */

    public Procedure(String name, Component component, int method) throws ProgramException
    {
	    this.name = name;
	    this.component = component.getIndex(); // assume component added to program
	    this.method = method;
    }

    /** Test whether this procedure equals that procedure in terms of attributes.
     * @param that the procedure to test with
     */

    public boolean equals(Procedure that) throws ProgramException
    {
	return ((this.component == that.component) && (this.method == that.method) && (this.vp == that.vp));
    }

    /**
     * Returns the component attribute of the procedure as an index.
     */

    public int getComponent() throws ProgramException
    {
	    return component;
    }

    /**
     * Returns the method attribute of the procedure as a number.
     */

    public int getMethod() throws ProgramException
    {
	    return method;
    }
    
    /**
     * Returns the vprocessor attribute of the the procedure.
     */

    public VProcessor getVP() throws ProgramException
    {
	    return vp;
    }
    
    protected void export(Program program) throws ProgramException
    {
	    if (component < 0)
	    {
		Component standard = program.lookupComponent("standard");

		if (standard == null)
		{
		    throw new ProgramException("Component \"standard\" not found in program");
		}
		
		component = standard.getIndex();
	    }

	    // vp needs to export

	    if (vp != null)
            {
	        vp.export(program);
	    }
    }

    protected void encode(Program p, Bytevec bv) throws BytevecException, ProgramException
    {
        int p_base = bv.getPointer();
        
	    // initialise procedure header

	    bv.encodeInt(getSymbol());
	    bv.encodeInt(component);
	    bv.encodeInt(method);

	    int p_special = bv.getPointer();
	    bv.encodeInt(-1);

	    // vp needs to encode

	    if (vp != null)
	    {
	        BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_special);
	        vp.encode(p, bv);
	    }

	    // finished
    }
}
