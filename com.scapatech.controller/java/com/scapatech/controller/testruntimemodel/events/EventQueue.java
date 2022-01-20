package com.scapatech.controller.testruntimemodel.events;

/*
 * @(#)EventQueue.java	4/1/99
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */
import java.util.Vector;
import java.util.EventObject;

/**
 * The <code>EventQueue</code> extends <code>Vector</code> to provide
 * a FIFO queue buffer which allows an event provider to be decoupled
 * from an event consumer.
 * The provider may add events to the queue at any rate it wants
 * without having to wait for the consumer to process those events.
 */

@SuppressWarnings("serial")
public class EventQueue extends Vector<EventObject>
{	
    /**
     * Constructor
     */		
	
    public EventQueue()
    {
        super();
    }

    /**
     * Add a new <code>EventObject</code> to the end of
     * the queue (Provider interface).
     * @param e the </code>EventObject</code>
     */
    public synchronized void queue(EventObject e)
    {
    	addElement(e);
        
        notify();
    }

    /**
     * Get the next (oldest) <code>EventObject</code> from the queue
     * (Consumer interface).
     * @return the next </code>EventObject</code> in the queue
     */
    public synchronized EventObject next()
    {
        while (isEmpty())
        {
            try
            {
                wait();
            }
            catch (InterruptedException e){}
        }
        EventObject e = firstElement();
        removeElementAt(0);        
        return e;
    }
}







