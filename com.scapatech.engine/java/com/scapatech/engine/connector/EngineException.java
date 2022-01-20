/*
 * @(#)EngineException.java      11/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.engine.connector;
 
 public class EngineException extends Exception
 {
    boolean fatal = false;

    public EngineException()
    {
        super();
    }

    public EngineException(String s)
    {
        super(s);
    }

    public EngineException(String s, boolean fatal)
    {
        this(s);
        this.fatal = fatal;
    }

    public boolean isFatal()
    {
        return fatal;
    }
 }
