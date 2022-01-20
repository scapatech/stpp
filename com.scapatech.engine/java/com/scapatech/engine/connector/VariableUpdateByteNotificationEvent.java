/*
 * @(#)VariableUpdateByteNotificationEvent.java	01/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.engine.connector;

public class VariableUpdateByteNotificationEvent extends NotificationEvent
{
    byte value;

    public VariableUpdateByteNotificationEvent(Object source, long timeStamp, int ident, byte value)
    {
        super(source, timeStamp, ident);
        this.value = value;
    }

    public byte getValue()
    {
        return value;
    }
}