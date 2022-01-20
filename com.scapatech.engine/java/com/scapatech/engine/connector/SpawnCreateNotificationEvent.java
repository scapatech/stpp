/*
 * @(#)SpawnCreateNotificationEvent.java	01/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.engine.connector;

public class SpawnCreateNotificationEvent extends CreateNotificationEvent
{
    public SpawnCreateNotificationEvent(Object source, long timeStamp, int ident, String symbol, int parentIdent)
    {
        super(source, timeStamp, ident, symbol, parentIdent);
    }
}