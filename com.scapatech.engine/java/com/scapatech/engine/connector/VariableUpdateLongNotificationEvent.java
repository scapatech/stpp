/*
 * @(#)VariableUpdateLongNotificationEvent.java	01/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */
 
package com.scapatech.engine.connector;

public class VariableUpdateLongNotificationEvent extends NotificationEvent
{
    long value;

    public VariableUpdateLongNotificationEvent(Object source, long timeStamp, int ident, long value)
    {
        super(source, timeStamp, ident);
        this.value = value;
    }

    public long getValue()
    {
        return value;
    }
}
