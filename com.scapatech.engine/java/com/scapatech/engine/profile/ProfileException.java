/*
 * @(#)ProfileException.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.profile;

/** ProfileException is thrown on failure within the profile package and the profile handler.
 */

public class ProfileException extends Exception
{
    public ProfileException(String s)
    {
	super(s);
    }
}
