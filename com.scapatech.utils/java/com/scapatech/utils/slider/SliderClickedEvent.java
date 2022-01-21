/**
 * @(#)SliderClickedEvent.java	05/01/2000
 *
 * Copyright (c) 2000 Scapa Technologies Ltd.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.utils.slider;

public class SliderClickedEvent extends SliderEvent
{
    int count;
    
    public SliderClickedEvent(Object source, int count, int x, int y)
    {
        super(source, x, y);
        
        this.count = count;
    }
    
    public int getCount()
    {
        return count;
    }    
}
