/**
 * @(#)SliderRMBEvent.java	05/01/2000
 *
 * Copyright (c) 2000 Scapa Technologies Ltd.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.utils.slider;

public class SliderRMBEvent extends SliderEvent
{
    double value;
    
    public SliderRMBEvent(Object source, double value, int x, int y)
    {
        super(source, x, y);
        
        this.value = value;
    }
    
    public double getValue()
    {
        return value;
    }    
    
}


