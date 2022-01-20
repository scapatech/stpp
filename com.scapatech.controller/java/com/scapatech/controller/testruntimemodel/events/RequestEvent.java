/*
 * @(#)RequestEvent.java	01/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */
package com.scapatech.controller.testruntimemodel.events;

/**
 * <code>RequestEvent</code>s are used to embody the user's runtime engine update
 * requests so that they can be buffered in a a FIFO queue by the
 * <code>EventCoordinator</code> and handled serially within the context of the 
 * transaction model for communication between the TestBench and the runtime 
 * engine.
 */

@SuppressWarnings("serial")
public class RequestEvent extends java.util.EventObject
{
    /*  The various types of request which can be made of the runtime engine. Note
        that the 'ATTACH' and 'DETACH' type events are no longer used. It used to 
        be the case that the TestBench had to explicitly register interest in specific
        runtime engine objects (SPAWNs, AGENTs, VARIABLEs, and SEMAPHOREs) in order to
        receive notification events from the engine about those objects. These
        notification events were needed by the TestBench in order to monitor the progress
        of engine object creation and thereby have its own model of the runtime engine
        structure, and also because it was the values of certain VARIABLEs and SEMAPHOREs
        which directly represented the metric values displayed by the TestBench. This
        scenario was later replaced by one wherein registration with the engine objects
        necessary to understand engine structure was implicit, and the introduction of
        a new type of notification event from the engine; the 
        UserDefinedNotificationEvent which descibes the real time activities of 
        individual agents (virtual users) within the runtime engine. */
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
    public static final int PROGRAM_FAILED = 12;
    public static final int PROGRAM_ABORT = 13;
    
    public static final String [] typeNames = new String[]{"SPAWN_ATTACH", "SPAWN_DETACH", "AGENT_ATTACH", "AGENT_DETACH", "VARIABLE_ATTACH", "VARIABLE_DETACH", "SEMAPHORE_ATTACH", "SEMAPHORE_DETACH", "VARIABLE_STORE", "PROGRAM_EXITS", "PROGRAM_FINISH", "ENGINE_DESTROY", "PROGRAM_FAILED", "PROGRAM_ABORT"};

    // The type of the RequestEvent
    int type;
    
    /*  The identifier of the runtime engine object to which the request pertains.
        A value of -1 means the engine itself. */
    int id;

    /**
     * Constructor
     * @param source the Object which initiated the request
     * @param type the type identifier of the request
     * @param id the identifier of the runtime engine object to which the request pertains
     */
    public RequestEvent(Object source, int type, int id)
    {
        super(source);
        this.type = type;
        this.id = id;
    }

    /**
     * @return the type identifier of this <code>RequestEvent</code>
     */
    public int getType()
    {
        return type;
    }

    /**
     * @return the identifier of the runtime engine object to which this
     * <code>RequestEvent</code> pertains
     */
    public int getID()
    {
        return id;
    }
}
