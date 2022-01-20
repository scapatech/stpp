/*
 * @(#)RequestException.java      11/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.engine.connector;

 public class RequestException extends Exception
 {
    public RequestException()
    {
        super();
    }

    public RequestException(String s)
    {
        super(s);
    }
 }
