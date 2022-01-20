/*
 * @(#)NotificationEvent.java	30/11/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.engine.connector;

public class NotificationEvent extends java.util.EventObject
{
    long timeStamp;
    int ident;
    
    public NotificationEvent(Object source, long timeStamp, int ident)
    {
        super(source);
        this.timeStamp = timeStamp;
        this.ident = ident;
    }
    
    public long getTimeStamp()
    {
        return timeStamp;
    }    
    
    public int getIdent()
    {
        return ident;
    }  
    
    public String describe()
    {
    	return getClass().getSimpleName() + "(ID:" + getIdent() + ", TS:" + getTimeStamp() + ")";
    }
}
