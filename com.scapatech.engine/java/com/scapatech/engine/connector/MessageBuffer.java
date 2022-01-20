/*
 * @(#)MessageBuffer.java      30/11/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.engine.connector;

 public class MessageBuffer extends Object
 {
    Message message;    
    boolean waiting;
    
    public MessageBuffer()
    {
        message = null;
        waiting = false;
    }

    public synchronized void set(Message m)
    {
        message = m;
        
        if (waiting)
        {    
            waiting = false;
            notify();
        }    
    }

    public synchronized Message get(long timeout)
    {
        if (message == null)
        {
            waiting = true;
            try
            {
                wait(timeout);
            }
            catch (java.lang.InterruptedException e)
            {
                System.out.println("wait interrutped");
            }
        }
        
        if (message == null)
        	System.out.println(getClass().getName() + "::get() - timed-out after " + timeout + " ms");
        
       Message temp = message;

       message = null;
        
       return temp; 
    }
}
