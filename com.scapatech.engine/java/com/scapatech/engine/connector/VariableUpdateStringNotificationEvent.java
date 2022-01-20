/*
 * @(#)VariableUpdateStringNotificationEvent.java	01/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */
package com.scapatech.engine.connector;

public class VariableUpdateStringNotificationEvent extends NotificationEvent
{
    String value;

    public VariableUpdateStringNotificationEvent(Object source, long timeStamp, int ident, String value)
    {
        super(source, timeStamp, ident);
        this.value = value;
    }

    public String getValue()
    {
        return value;
    }
}