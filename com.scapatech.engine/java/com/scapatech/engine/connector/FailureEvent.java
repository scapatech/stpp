/*
 * @(#)FailureEvent.java	3/3/99
 *
 * Copyright (c) 1999 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.engine.connector;

public class FailureEvent extends NotificationEvent
{
    int reasonCode;
    String reasonDescription;

    public FailureEvent(Object source, long timeStamp, int ident, int code, String reason)
    {
        super(source, timeStamp, ident);
        this.reasonCode = code; 
        this.reasonDescription = reason;
    
		//{{INIT_CONTROLS
		//}}
	}

    public int getReasonCode()
    {
        return reasonCode;
    }
    
    public String getReasonDescription()
    {
        return reasonDescription;
    }    

	//{{DECLARE_CONTROLS
	//}}
}
