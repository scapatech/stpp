/*
 * @(#)SemaphoreUpdateNotificationEvent.java	01/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.engine.connector;

public class SemaphoreUpdateNotificationEvent extends NotificationEvent
{
    int count;
    int wait;
    
    public SemaphoreUpdateNotificationEvent(Object source, long timeStamp, int ident, int count, int wait)
    {
        super(source, timeStamp, ident);
        this.count = count;
        this.wait = wait;
    }
    
    public int getCount()
    {
        return count;
    }    
    
    public int getWait()
    {
        return wait;
    }    
}
