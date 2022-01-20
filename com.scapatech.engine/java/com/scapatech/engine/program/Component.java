/*
 * @(#)Component.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.program;

import com.scapatech.engine.utils.*;

/** Component is the class used to describe an engine program component. The consumer
 * should construct a Component for each external component needed by the program and
 * add the constructed components to the program. Note that the standard component is
 * added to the program by default and need never be added by the consumer.
 */

public class Component extends Declarator
{
    private String library = null;

    /** Constructs a component identifed by name to the components table of the program
     * @param name the name of the component 
     * @param library the name of the library file which implements the component
     */

    public Component(String name, String library) throws ProgramException
    {
	    this.name = name;
	    this.library = library;
    }

    /** Test whether this component equals that component in terms of attributes.
     * @param that the component to test with
     */

    public boolean equals(Component that) throws ProgramException
    {
	    return (this.getLibrary().equals(that.getLibrary()));
    }

    /** Return the library attribute of the component as a string.
     */

    public String getLibrary() throws ProgramException
    {
	    return library;
    }

    protected void encode(Program p, Bytevec bv) throws BytevecException, ProgramException
    {
        int p_base = bv.getPointer();
        
	    // initialise component header

	    bv.encodeInt(getSymbol());
	    bv.encodeInt(0);

	    int p_file = bv.getPointer();
	    bv.encodeInt(-1);

	    // pack component file
	    BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_file);
	    bv.encodeString(library);

	    // finished
    }

}
