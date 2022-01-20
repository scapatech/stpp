/*
 * @(#)ProgramException.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.program;

/** ProgramException is the exception class thrown by public methods of the program package.
 */

public class ProgramException extends Exception
{
    public ProgramException(String s)
    {
	super(s);
    }
}
