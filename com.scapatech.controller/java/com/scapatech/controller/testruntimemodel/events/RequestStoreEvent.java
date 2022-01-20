/*
 * @(#)RequestStoreEvent.java	01/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */
package com.scapatech.controller.testruntimemodel.events;

/**
 * An extended <code>RequestEvent</code> whose purpose is purely to embody a user
 * request to update an engine VARIABLE object. To this end it simply adds a new 
 * property; <code>value</code> which stores the proposed new value for the engine
 * VARIABLE
 */
@SuppressWarnings("serial")
public class RequestStoreEvent extends RequestEvent
{
    // The proposed new value for the runtime engine VARIABLE
    int value;

    /**
     * Constructor
     * @param source the Object which initiated the request
     * @param id the identifier of the runtime engine VARIABLE to which the request
     * pertains
     * @param value the proposed new value for the runtime engine VARIABLE
     */
    public RequestStoreEvent(Object source, int id, int value)
    {
        super(source, VARIABLE_STORE, id);
        this.value = value;
    }

    /**
     * @return the proposed new value for the runtime engine VARIABLE
     */
    public int getValue()
    {
        return value;
    }
}
