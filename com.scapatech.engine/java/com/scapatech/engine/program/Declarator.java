/*
 * @(#)Declarator.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.program;

import com.scapatech.engine.utils.*;

/** Declarator is the abstract superclass of all program classes which descirbe declarations. This
 * class should not be used by the consumer but is for use within the program package.
 */

public abstract class Declarator
{
    private int    index  = (-1);
    private int    symbol = (-1);
    protected String name = null;

    /** Returns the name of the declarator as a string.
     */

    public String getName() throws ProgramException
    {
	return name;
    }

    protected int getIndex() throws ProgramException
    {
      return index;
    }

    protected void setIndex(int index) throws ProgramException
    {
      this.index = index;
    }

    protected int getSymbol() throws ProgramException
    {
      return symbol;
    }

    protected void setSymbol(int symbol) throws ProgramException
    {
      this.symbol = symbol;
    }

    protected abstract void encode(Program program, Bytevec bytevec) throws BytevecException, ProgramException;

}
