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

public class SwingBarsCollection
{
	//{{DECLARE_CONTROLS
	//}}
	SwingSlider slider;
	
	double max, min;
	    
	Vector bars = new Vector();
	    
	boolean selected;
	
	boolean primed;
	
	boolean slid;
	    
    public SwingBarsCollection(SwingSlider slider)
    {
        this.slider = slider;
    }    
        
	public void add(SwingBar bar)
	{
        if (bar != null)
        {
            if (!bars.contains(bar))
            {
	            bars.addElement(bar);
	        }
	    }    
	}
	    
	public void remove(SwingBar bar)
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

	public void removeAll()
	{
	    //bars.removeAllElements();
	    bars = new Vector();
	    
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
	    
	public void paintComponent(Image buffer, Graphics gBuffer, Graphics g, boolean indicatorsChanged)
	{
/*	    if (!selected)
	    {
	        for (int i=0; i<bars.size(); i++)
	        {
	            ((SwingBar)(bars.elementAt(i))).paintComponent(gBuffer);
	        }
	        
	        g.drawImage(buffer, 0, 0, slider);
	    }
	    else
	    {
*/

        for (int i=0; i<bars.size(); i++)
        {
            ((SwingBar)(bars.elementAt(i))).paintComponent(gBuffer);
	    }
	        
	    g.drawImage(buffer, 0, 0, slider);

        if (selected) {
	        if (!primed || indicatorsChanged)
	        {
//	            for (int i=0; i<bars.size() - 1; i++)
//	            {
//	                ((SwingBar)(bars.elementAt(i))).paintComponent(gBuffer);
//	            }
	            
	            primed = true;
            }
	        
	        ((SwingBar)(bars.elementAt(bars.size() - 1))).hide(buffer, gBuffer);
	            
	        g.drawImage(buffer, 0, 0, slider);
	        
	        ((SwingBar)(bars.elementAt(bars.size() - 1))).paintComponent(g);

	    }

	}    

    public boolean mousePressed(java.awt.event.MouseEvent event)
    {
        selected = false;
        primed = false;
        slid = false;
        
   	    SwingBar bar = getBarContaining(event.getX(), event.getY());
  	        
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
  	        SwingBar last = (SwingBar)(bars.elementAt(bars.size() - 1));
  	        
  	        last.mouseReleased(event);
  	        
  	        selected = false;
  	        
  	        primed = false;

            if (!slid)
            {
                int pix = (int)(slider.value2Pixel(last.getValue()));
                
                for (int i=bars.size() - 2; i >=0; i--)
                {
                    SwingBar previous = (SwingBar)(bars.elementAt(i));
                    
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
  	        
  	        ((SwingBar)(bars.elementAt(bars.size() - 1))).mouseDragged(event);
  	        
  	        if (slider.getOrientation() == SwingSlider.VERTICAL)
  	        {
  	            ((SwingBar)(bars.elementAt(bars.size() - 1))).setValue(SliderUtilities.round(slider.pixel2Value(event.getY()), slider.getUnitIncrement()));
  	        }    
  	        else
  	        {
  	            ((SwingBar)(bars.elementAt(bars.size() - 1))).setValue(SliderUtilities.round(slider.pixel2Value(event.getX()), slider.getUnitIncrement()));
  	        }
  	        
  	        slider.repaint();
  	    }
  	    
  	    return false;
  	}
  	
  	public boolean mouseClicked(java.awt.event.MouseEvent event)
  	{
   	    SwingBar bar = getBarContaining(event.getX(), event.getY());
  	        
  	    if (bar != null && bar.isEnabled())
  	    {
  	        bar.mouseClicked(event);

  	        return true;
  	    }

  	    return false;
  	}
  	    

    public SwingBar getBarContaining(int x, int y)
	{
	    if (bars.size() > 0)
	    {
	        int i = bars.size() - 1;
    	        
	        while (i >= 0 && !((SwingBar)(bars.elementAt(i))).inside(x, y))
	        {
	            i--;
	        }
    	        
	        if (i >= 0)
	        {
	            return (SwingBar)(bars.elementAt(i));
	        }
	    }    
	        
	    return null;
	}
	
	public Vector getBars()
	{
	    return bars;
	}    
} 
