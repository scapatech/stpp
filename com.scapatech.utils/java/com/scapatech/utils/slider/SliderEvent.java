/**
 * @(#)SliderEvent.java	17/12/99
 *
 * Copyright (c) 2000 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.utils.slider;

public class SliderEvent extends java.util.EventObject
{
    int x;
    int y;
    
    public SliderEvent(Object source, int x, int y)
    {
        super(source);
        this.x = x;
        this.y = y;
    }
    
    public int getX() {
        return x;
    }//end method
    
    public int getY() {
        return y;
    }//end method
}
