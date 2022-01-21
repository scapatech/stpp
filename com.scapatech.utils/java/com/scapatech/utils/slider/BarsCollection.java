/**
 * @(#)BarsCollection.java	05/01/2000
 *
 * Copyright (c) 2000 Scapa Technologies Ltd.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.utils.slider;

import java.util.Vector;
import java.awt.*;

public class BarsCollection
{
	//{{DECLARE_CONTROLS
	//}}
	Slider slider;
	
	double max, min;
	    
	Vector bars = new Vector();
	    
	boolean selected;
	
	boolean primed;
	
	boolean slid;
	    
    public BarsCollection(Slider slider)
    {
        this.slider = slider;
    }    
        
	public void add(Bar bar)
	{
        if (bar != null)
        {
            if (!bars.contains(bar))
            {
	            bars.addElement(bar);
	        }
	    }    
	}
	    
	public void remove(Bar bar)
	{
	    if (bar != null)
	    {
	        if (bars.contains(bar))
	        {
	            bars.removeElement(bar);
	        }
	    }    
	    selected = false;
	}
	
	public boolean hasBars()
	{
	    return !(bars.isEmpty());
	}
	
	public boolean isSelected()
	{
	    return selected;
	}
	
	public boolean isPrimed()
	{
	    return primed;
	}
	    
	public void paint(Image buffer, Graphics gBuffer, Graphics g, boolean indicatorsChanged)
	{
	    if (!selected)
	    {
	        for (int i=0; i<bars.size(); i++)
	        {
	            ((Bar)(bars.elementAt(i))).paint(gBuffer);
	        }
	        
	        g.drawImage(buffer, 0, 0, slider);
	    }
	    else
	    {
	        if (!primed || indicatorsChanged)
	        {
	            for (int i=0; i<bars.size() - 1; i++)
	            {
	                ((Bar)(bars.elementAt(i))).paint(gBuffer);
	            }
	            
	            primed = true;
            }
	        
	        ((Bar)(bars.elementAt(bars.size() - 1))).hide(buffer, gBuffer);
	            
	        g.drawImage(buffer, 0, 0, slider);
	        
	        ((Bar)(bars.elementAt(bars.size() - 1))).paint(g);
	    }
	}    

    public boolean mousePressed(java.awt.event.MouseEvent event)
    {
        selected = false;
        primed = false;
        slid = false;
        
   	    Bar bar = getBarContaining(event.getX(), event.getY());
  	        
  	    if (bar != null)
  	    {
            selected = true;
            
  	        bar.mousePressed(event);
  	        
  	        bars.removeElement(bar);
              	        
  	        bars.addElement(bar);
  	            
            if (!event.isMetaDown())
            {
                slider.updateScale();
                
                //primed = false;
                
  	            slider.repaint();
  	            
  	            primed = false;
  	        }

  	        return true;
  	    }
  	    return false;
  	}
  	    
  	public boolean mouseReleased(java.awt.event.MouseEvent event)
  	{
  	    if (selected)
  	    {
  	        Bar last = (Bar)(bars.elementAt(bars.size() - 1));
  	        
  	        last.mouseReleased(event);
  	        
  	        selected = false;
  	        
  	        primed = false;

            if (!slid)
            {
                int pix = (int)(slider.value2Pixel(last.getValue()));
                
                for (int i=bars.size() - 2; i >=0; i--)
                {
                    Bar previous = (Bar)(bars.elementAt(i));
                    
                    int prevPix = (int)(slider.value2Pixel(previous.getValue()));
                    
                    if (prevPix > pix - 3 && prevPix < pix + 3)
                    {
                        bars.removeElement(last);
                        
                        bars.insertElementAt(last, 0);
                        
                        bars.removeElement(previous);
                        
                        bars.addElement(previous);
                        
                        break;
                    }
                }
            }    

            slid = false;
            
  	        slider.repaint();
  	        
  	        return true;
  	    }
  	    
  	    return false;
  	}
  	
  	public boolean mouseDragged(java.awt.event.MouseEvent event)
  	{
  	    if (primed)
  	    {
  	        slid = true;
  	        
  	        ((Bar)(bars.elementAt(bars.size() - 1))).mouseDragged(event);
  	        
  	        if (slider.getOrientation() == Slider.VERTICAL)
  	        {
  	            ((Bar)(bars.elementAt(bars.size() - 1))).setValue(SliderUtilities.round(slider.pixel2Value(event.getY()), slider.getUnitIncrement()));
  	        }    
  	        else
  	        {
  	            ((Bar)(bars.elementAt(bars.size() - 1))).setValue(SliderUtilities.round(slider.pixel2Value(event.getX()), slider.getUnitIncrement()));
  	        }
  	        
  	        slider.repaint();
  	    }
  	    
  	    return false;
  	}
  	
  	public boolean mouseClicked(java.awt.event.MouseEvent event)
  	{
   	    Bar bar = getBarContaining(event.getX(), event.getY());
  	        
  	    if (bar != null && bar.isEnabled())
  	    {
  	        bar.mouseClicked(event);

  	        return true;
  	    }

  	    return false;
  	}
  	    

    public Bar getBarContaining(int x, int y)
	{
	    if (bars.size() > 0)
	    {
	        int i = bars.size() - 1;
    	        
	        while (i >= 0 && !((Bar)(bars.elementAt(i))).inside(x, y))
	        {
	            i--;
	        }
    	        
	        if (i >= 0)
	        {
	            return (Bar)(bars.elementAt(i));
	        }
	    }    
	        
	    return null;
	}
	
	public Vector getBars()
	{
	    return bars;
	}    
} 
