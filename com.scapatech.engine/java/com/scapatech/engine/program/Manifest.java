/*
 * @(#)Manifest.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.program;

import com.scapatech.engine.utils.*;

/** Manifest is the class used to describe an engine manifest. The consumer should construct
 * Manifest objects for each manifest needed by the program and add the manifests to the program.
 */

public class Manifest extends Declarator
{
    private boolean  visible = true;
    private int      initial = (-1);

    /** Constructs a manifest identifed by name and of type semaphore. The initial count of the
     *  semaphore is zero.
     * @param name the name of the manifest 
     * @param visible true if the manifest is to be visible
     */

    public Manifest(String name, boolean visible) throws ProgramException
    {
	    this.name = name;
	    this.visible = visible;
    }

    /** Constructs a manifest identifed by name and of type variable. The initial type and value of
     * the variable are given by a program constant initialiser.
     * <b>Note:</b> the constant <i>must</i> have been added to the program,
     * else things could get pretty wierd around here, really.
     * @param name the name of the manifest 
     * @param the constant which provides the initial value of the variable
     * @param visible true if the manifest is to be visible
     */

    public Manifest(String name, Constant initial, boolean visible) throws ProgramException
    {
	    this.name = name;
	    this.initial = initial.getIndex(); // assume constant added to program
	    this.visible = visible;
    }

    /** Test whether this manifest equals that manifest in terms of attributes.
     * @param that the manifest to test with
     */

    public boolean equals(Manifest that) throws ProgramException
    {
	return ((this.getVisible() == that.getVisible()) && (this.getInitial() == that.getInitial()));
    }

    /** Return the initial attribute of the manifest as an int.
     */

    public int getInitial() throws ProgramException
    {
	return initial;
    }

    /** Return the visible attribute of the manifest as a boolean.
     */

    public boolean getVisible() throws ProgramException
    {
	return visible;
    }

    protected void encode(Program p, Bytevec bv) throws BytevecException, ProgramException
    {
	// derive attributes

	int flags = (visible) ? 1 : 0;
	int type  = (initial != (-1)) ? Program.SE_VARIABLE_T : Program.SE_SEMAPHORE_T;

	// initialise manifest header
	bv.encodeInt(getSymbol());
	bv.encodeInt(flags);
	bv.encodeInt(type);
	bv.encodeInt(initial);

	// finished
    }
}
