/*
 * @(#)SeaException.java	2000/02/26
 *
 * Copyright (c) 2000 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.sea;

/** SeaException is the exception class thrown by public methods of the sea package.
 */

public class SeaException extends Exception
{
    public SeaException(String s)
    {
	super(s);
    }
}
