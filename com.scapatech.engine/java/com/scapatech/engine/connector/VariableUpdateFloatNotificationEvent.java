/*
 * @(#)VariableUpdateFloatNotificationEvent.java	01/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.engine.connector;

public class VariableUpdateFloatNotificationEvent extends NotificationEvent
{
    float value;

    public VariableUpdateFloatNotificationEvent(Object source, long timeStamp, int ident, float value)
    {
        super(source, timeStamp, ident);
        this.value = value;
    }

    public float getValue()
    {
        return value;
    }
}
