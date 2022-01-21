/**
 * @(#)ClockListener.java	05/01/2000
 *
 * Copyright (c) 2000 Scapa Technologies Ltd.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.utils.slider;

public interface ClockListener extends java.util.EventListener
{
    public void tick(long value);
}
