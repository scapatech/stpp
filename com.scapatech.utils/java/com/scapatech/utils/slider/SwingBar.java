/**
 * @(#)Bar.java	05/01/2000
 *
 * Copyright (c) 2000 Scapa Technologies Ltd.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.utils.slider;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.SystemColor;
import java.awt.image.FilteredImageSource;
import java.awt.image.RGBImageFilter;
import java.util.Vector;

public class SwingBar extends Object
{
    protected SwingSlider slider;
    
    protected double value;

    double oldValue;
    
    protected Rectangle area;
    
    Vector listeners = new Vector();
    
    protected Color color = SystemColor.control;
    
    protected int size = 11;
    
    protected boolean enabled = true;
    
    protected Image image;
    protected Graphics gImage;
    
    int indent = 3;
    
    public SwingBar(SwingSlider slider)
    {
        this.slider = slider;
        
        value = slider.getMinVisible();
        
        slider.addBar(this);
    }
    
    public SwingBar(SwingSlider slider, double value)
    {
        this(slider);
        
        setValue(value);
        
        slider.updateScale();
    }
    
    public SwingBar(SwingSlider slider, Color color)
    {
        this(slider);
        
        setColor(color);
        
        slider.updateScale();
    }
    
    public SwingBar(SwingSlider slider, double value, Color color)
    {
        this(slider, value);
        
        setColor(color);
        
        slider.updateScale();
    }
    
    public SwingBar(SwingSlider slider, int size)
    {
        this(slider);
        
        setSize(size);
        
        slider.updateScale();
    }
    
    public SwingBar(SwingSlider slider, double value, int size)
    {
        this(slider, value);
        
        setSize(size);
        
        slider.updateScale();
    }    
    
    public SwingBar(SwingSlider slider, Color color, int size)
    {
        this(slider, color);
        
        setSize(size);
        
        slider.updateScale();
    }
    
    public SwingBar(SwingSlider slider, double value, Color color, int size)
    {
        this(slider, value, color);
        
        setSize(size);
        
        slider.updateScale();
    }    

    public void setSlider(SwingSlider slider)
    {
        this.slider = slider;
    }
    
    public SwingSlider getSlider()
    {
        return slider;
    }    
    
    public void setValue(double d)
    {
        oldValue = value;
        
        if (d > slider.getMaxLimit()) d = slider.getMaxLimit();
		if (d < slider.getMinLimit()) d = slider.getMinLimit();
        
        value = d;
    }
    
    public double getValue()
    {
        return value;
    }
    
    public void setColor(Color color)
    {
        this.color = color;
    }    
    
    public Color getColor()
    {
        return color;
    }        
        
    public void setEnabled(boolean b)
    {
        enabled = b;
    }
    
    public boolean isEnabled()
    {
        return enabled;
    }    

    public void setSize(int size)
    {
        this.size = size;
    }
    
    public int getSize()
    {
        return size;
    }    
        
    public void hide(Image backBuffer, Graphics g)
    {
        g.setClip(getDrawingArea(oldValue));
        
        g.drawImage(backBuffer, 0, 0, slider);
        
        g.setClip(0, 0, slider.getSize().width, slider.getSize().height);
    }    
    
    public void paintComponent(Graphics g)
    {
        area = getDrawingArea(value);
        
//        System.out.println("Value = " + value + " Pixel = " + slider.value2Pixel(value));
        
//        System.out.println("Area = " + area);
        
        if (image == null)
        {
            image = slider.createImage(area.width, area.height);
            gImage = image.getGraphics();

            draw3DBox(gImage, 0, 0, area.width, area.height, color);
            
            image = slider.createImage(new FilteredImageSource(image.getSource(), new ColorFilter())); 
        }
        
        g.drawImage(image, area.x, area.y, slider);
        
        g.setColor(color);
            
        if (slider.getOrientation() == Slider.HORIZONTAL)
        {
            g.drawLine(area.x + area.width/2, 1, area.x + area.width/2, indent);
            g.drawLine(area.x + area.width/2, slider.getSize().height - indent, area.x + area.width/2, slider.getSize().height - 1);
        }
        else
        {
            g.drawLine(1, area.y + area.height/2, indent, area.y + area.height/2);
            g.drawLine(slider.getSize().width - indent, area.y + area.height/2, slider.getSize().width - 1, area.y + area.height/2);
        }            
    }
    
    protected Rectangle getDrawingArea(double d)
    {
        if (slider.getOrientation() == Slider.VERTICAL)
        {
            return new Rectangle(indent, (int)(slider.value2Pixel(d)) - size/2, slider.getSize().width - indent * 2, size);
        }
        else
        {
            return new Rectangle((int)(slider.value2Pixel(d)) - size/2, indent, size, slider.getSize().height - indent * 2);
        }    
    }
    
    public boolean inside(int x, int y)
    {
        if (area == null)
        {
            return false;
        }
        
        if (area.contains(x,y) && enabled)
        {
            return true;
        }
        return false;
    }
    
	public void mouseReleased(java.awt.event.MouseEvent event)
	{
        sprayBarEvent(event, BarEvent.FINISH);        
	}
		
	public void mousePressed(java.awt.event.MouseEvent event)
	{
        sprayBarEvent(event, BarEvent.START);
	}
	
	public void mouseDragged(java.awt.event.MouseEvent event)
	{
	    sprayBarEvent(event, BarEvent.MOVE);
	}
	
	public void mouseClicked(java.awt.event.MouseEvent event)
	{
	    if (event.getClickCount() == 1)
	    {
	        sprayBarEvent(event, BarEvent.CLICK);
	    }
	    else
	    {
	        sprayBarEvent(event, BarEvent.DOUBLE_CLICK);
	    }    
	}    
	
    private void sprayBarEvent(java.awt.event.MouseEvent event, int type)
    {
        int button = BarEvent.LEFT;
        
        if (event.isMetaDown())
        {
            button = BarEvent.RIGHT;
        }
        
        for (int i=0; i<listeners.size(); i++)
        {
            ((BarListener)(listeners.elementAt(i))).barChanged(new BarEvent(this, value, type, button));
        }
    }
        
    public void addBarListener(BarListener listener)
    {
        listeners.addElement(listener);
    }

    public void removeBarListener(BarListener listener)
    {
        listeners.removeElement(listener);
    }

    protected void draw3DBox(Graphics g, int x, int y, int w, int h, Color color)
    {
        //if (!enabled) color = slider.getBackground();
        
        g.setColor(color.darker().darker());
        g.fillRect(x, y, w, h);
        
        g.setColor(color);
        g.fillRect(x, y, w-1, h-1);
        
        g.setColor(color.darker());
        g.fillRect(x+1, y+1, w-2, h-2);
        
        g.setColor(color.brighter());
        g.fillRect(x+1, y+1, w-3, h-3);
        
        g.setColor(color);
        g.fillRect(x+2, y+2, w-4, h-4);
    }
    
    private final class ColorFilter extends RGBImageFilter 
    { 
        public int filterRGB(int x, int y, int rgb) 
        { 
            return rgb & 0x80ffffff; 
        } 
    } 
}


            
            
