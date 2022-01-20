/*
 * @(#)SemaphoreDeleteNotificationEvent.java	01/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.engine.connector;

public class SemaphoreDeleteNotificationEvent extends NotificationEvent
{
    public SemaphoreDeleteNotificationEvent(Object source, long timeStamp, int ident)
    {
        super(source, timeStamp, ident);
    }
}