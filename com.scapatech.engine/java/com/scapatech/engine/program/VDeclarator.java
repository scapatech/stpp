/*
 * @(#)VDeclarator.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.program;

/** VDeclarator is the abstract superclass of all virtual declarations. This class should not be
 * used by the consumer but is used within the program package.
 */

public abstract class VDeclarator extends VDirective
{
    protected String name;
    private int vaddr;
    private int symbol;

    protected void setVaddr(int vaddr)
    {
	this.vaddr = vaddr;
    }

    protected int getVaddr()
    {
	return vaddr;
    }

    protected int getSymbol() throws ProgramException
    {
      return symbol;
    }

    protected void setSymbol(int symbol) throws ProgramException
    {
      this.symbol = symbol;
    }

    /** Returns the name of the vdeclarator as a string
     */

    public String getName()
    {
	return name;
    }
}





