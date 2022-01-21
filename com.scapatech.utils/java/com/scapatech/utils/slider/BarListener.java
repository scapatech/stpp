/**
 * @(#)BarListener.java	05/01/2000
 *
 * Copyright (c) 2000 Scapa Technologies Ltd.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.utils.slider;

public interface BarListener extends java.util.EventListener
{
    public void barChanged(BarEvent event);
}
