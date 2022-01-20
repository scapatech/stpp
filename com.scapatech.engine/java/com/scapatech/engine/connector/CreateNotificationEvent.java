/*
 * @(#)CreateNotificationEvent.java	01/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.engine.connector;

public class CreateNotificationEvent extends NotificationEvent
{
    String symbol;
    int parentIdent;

    public CreateNotificationEvent(Object source, long timeStamp, int ident, String symbol, int parentIdent)
    {
        super(source, timeStamp, ident);
        this.symbol = symbol;
        this.parentIdent = parentIdent;
    }

    public String getSymbol()
    {
        return symbol;
    }

    public int getParentIdent()
    {
        return parentIdent;
    }
}