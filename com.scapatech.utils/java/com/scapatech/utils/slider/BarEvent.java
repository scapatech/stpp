/**
 * @(#)BarEvent.java	05/01/2000
 *
 * Copyright (c) 2000 Scapa Technologies Ltd.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.utils.slider;

public class BarEvent extends java.util.EventObject
{
    public static final int START = 0;
    public static final int MOVE = 1;
    public static final int FINISH = 2;
    public static final int CLICK = 3;
    public static final int DOUBLE_CLICK = 4;
    
    public static final int LEFT = 0;
    public static final int RIGHT = 1;
    
    double value;
    
    int type;
    
    int button;
    
    public BarEvent(Object source, double value, int type, int button)
    {
        super(source);
        
        this.value = value;
        
        this.type = type;
        
        this.button = button;
    }
    
    public double getValue()
    {
        return value;
    }
    
    public int getType()
    {
        return type;
    }    
    
    public int getButton()
    {
        return button;
    }    
}
