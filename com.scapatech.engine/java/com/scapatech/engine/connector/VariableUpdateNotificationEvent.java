/*
 * @(#)VariableUpdateNotificationEvent.java	01/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */
 
package com.scapatech.engine.connector; 

import com.scapatech.engine.utils.*; 

public class VariableUpdateNotificationEvent extends NotificationEvent
{
    int type;
    byte [] value;

    public VariableUpdateNotificationEvent(Object source, long timeStamp, int ident, int type, byte [] value)
    {
        super(source, timeStamp, ident);
        this.type = type;
        this.value = value;
    }

    public int getType()
    {
        return type;
    }

    public byte getValueByte()
    {
        return BytePacker.unpackByte(value, 0);
    }

    public short getValueShort()
    {
        return BytePacker.unpackShort(value, 0);
    }

    public int getValueInt()
    {
        return BytePacker.unpackInt(value, 0);
    }

    public long getValueLong()
    {
        return BytePacker.unpackLong(value, 0);
    }

    public float getValueFloat()
    {
        return BytePacker.unpackFloat(value, 0);
    }

    public double getValueDouble()
    {
        return BytePacker.unpackDouble(value, 0);
    }

    public String getValueString()
    {
        return BytePacker.unpackString(value, 0);
    }
}
