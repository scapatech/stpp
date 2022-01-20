/*
 * @(#)RequestStoreEvent.java	01/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */
 
package com.scapatech.engine.connector;

public class RequestStoreEvent extends RequestEvent
{
    int value;

    public RequestStoreEvent(Object source, int id, int value)
    {
        super(source, VARIABLE_STORE, id);
        this.value = value;
    }

    public int getValue()
    {
        return value;
    }
}
