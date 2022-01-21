/**
 * @(#)IndicatorsCollection.java	05/01/2000
 *
 * Copyright (c) 2000 Scapa Technologies Ltd.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.utils.slider;

import java.awt.*;
import java.util.Vector;


public class SwingIndicatorsCollection
{
	//{{DECLARE_CONTROLS
	//}}
    static final int IDEAL_WIDTH = 7;
    static final int INDENT = 6;
    
    SwingSlider slider;
    
    Vector indicators = new Vector();
    
    int width = IDEAL_WIDTH;
    int startPoint;
    
    public SwingIndicatorsCollection(SwingSlider slider)
    {
        this.slider = slider;
    }
    
    public void add(Indicator indicator)
	{
	    if (indicator != null)
	    {
	        if (!indicators.contains(indicator))
	        {
	            indicators.addElement(indicator);
	            
	            calculatePositions();
	        }
	    }    
	}
	    
	public void remove(Indicator indicator)
	{
	    if (indicator != null)
	    {
	        if (indicators.contains(indicator))
	        {
	            indicators.removeElement(indicator);
	    
	            calculatePositions();
    	    }
	    }    
	}
	
	public void calculatePositions()
	{
        if (indicators.size() > 0)
        {
            int base = slider.getSize().width;
            
            if (slider.getOrientation() == Slider.HORIZONTAL)
            {
                base = slider.getSize().height;
            }
            
	        width = (base - (INDENT * 2))/indicators.size();
    	        
	        if (width > IDEAL_WIDTH) width = IDEAL_WIDTH;
    	        
	        startPoint = base/2 - ((width/2) * indicators.size());
        }	    
	}    
	    
	public void paint(Graphics g, Image backBuffer)
	{
	    for (int i=0; i<indicators.size(); i++)
	    {
	        ((Indicator)(indicators.elementAt(i))).paint(g, backBuffer, startPoint + (i * width), width);
	    }
	}
	
	public Vector getIndicators()
	{
	    return indicators;
	}    
}    
    
