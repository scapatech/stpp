/*
 * @(#)VariableUpdateDoubleNotificationEvent.java	01/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.engine.connector;

public class VariableUpdateDoubleNotificationEvent extends NotificationEvent
{
    double value;

    public VariableUpdateDoubleNotificationEvent(Object source, long timeStamp, int ident, double value)
    {
        super(source, timeStamp, ident);
        this.value = value;
    }

    public double getValue()
    {
        return value;
    }
}
