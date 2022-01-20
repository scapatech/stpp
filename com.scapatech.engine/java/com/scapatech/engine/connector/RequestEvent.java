/*
 * @(#)RequestEvent.java	01/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.engine.connector;

public class RequestEvent extends java.util.EventObject
{
    public static final int SPAWN_ATTACH = 0;
    public static final int SPAWN_DETACH = 1;
    public static final int AGENT_ATTACH = 2;
    public static final int AGENT_DETACH = 3;
    public static final int VARIABLE_ATTACH = 4;
    public static final int VARIABLE_DETACH = 5;
    public static final int SEMAPHORE_ATTACH = 6;
    public static final int SEMAPHORE_DETACH = 7;
    public static final int VARIABLE_STORE = 8;
    public static final int PROGRAM_EXITS = 9;
    public static final int PROGRAM_FINISH = 10;
    public static final int ENGINE_DESTROY = 11;

    int type;
    int id;

    public RequestEvent(Object source, int type, int id)
    {
        super(source);
        this.type = type;
        this.id = id;
    }

    public int getType()
    {
        return type;
    }

    public int getID()
    {
        return id;
    }
}
