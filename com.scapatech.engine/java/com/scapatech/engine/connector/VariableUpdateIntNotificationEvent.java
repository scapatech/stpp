/*
 * @(#)VariableUpdateIntNotificationEvent.java	01/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.engine.connector;

public class VariableUpdateIntNotificationEvent extends NotificationEvent
{
    int value;

    public VariableUpdateIntNotificationEvent(Object source, long timeStamp, int ident, int value)
    {
        super(source, timeStamp, ident);
        this.value = value;
    }

    public int getValue()
    {
        return value;
    }
}