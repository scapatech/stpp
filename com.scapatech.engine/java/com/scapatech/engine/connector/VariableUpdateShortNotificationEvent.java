/*
 * @(#)VariableUpdateShortNotificationEvent.java	01/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */
 
package com.scapatech.engine.connector;

public class VariableUpdateShortNotificationEvent extends NotificationEvent
{
    short value;

    public VariableUpdateShortNotificationEvent(Object source, long timeStamp, int ident, short value)
    {
        super(source, timeStamp, ident);
        this.value = value;
    }

    public short getValue()
    {
        return value;
    }
}