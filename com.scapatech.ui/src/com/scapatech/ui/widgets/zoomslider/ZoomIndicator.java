/**********************************************************************
 * Copyright (c) 2003,2004 Scapa Technologies Limited and others
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Common Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/cpl-v10.html
 * 
 * Contributors: 
 * Scapa Technologies Limited - Initial API and implementation
 **********************************************************************/

package com.scapatech.ui.widgets.zoomslider;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.RGB;

import com.scapatech.ui.ScapaUIPlugin;

public class ZoomIndicator extends Object
{
    ZoomSlider slider = null;
    
    double value;

    double oldValue;
    
    double baseValue = 0;
    
    Color color;
    Color xorColor;
    
    public ZoomIndicator(ZoomSlider slider)
    {
        this.slider = slider;
        
        setColor(slider.getDisplay().getSystemColor(SWT.COLOR_WIDGET_BACKGROUND).getRGB());
        
        setValue(slider.getMinLimit());
        
        slider.addZoomIndicator(this);
    }
    
    public ZoomIndicator(ZoomSlider slider, double value)
    {
        this(slider);
        
        setValue(value);
        
        slider.redraw();
    }    
    
     
    public ZoomIndicator(ZoomSlider slider, RGB rgb)
    {
        this(slider);
        
        setColor(rgb);
        
        slider.redraw();
    }    
    
    public ZoomIndicator(ZoomSlider slider, double value, RGB rgb)
    {
        this(slider, value);
        
        setColor(rgb);
        
        slider.redraw();
    }
    
    public void setZoomSlider(ZoomSlider slider)
    {
        this.slider = slider;
    }

    public ZoomSlider getZoomSlider()
    {
        return slider;
    }    
    
    public void setBaseValue(double value)
    {
        if (value > slider.getMaxLimit()) value = slider.getMaxLimit();
		if (value < slider.getMinLimit()) value = slider.getMinLimit();

    	baseValue = value;
    }
    
    public void setValue(double value)
    {
        oldValue = this.value;
        
        if (value > slider.getMaxLimit()) value = slider.getMaxLimit();
		if (value < slider.getMinLimit()) value = slider.getMinLimit();

        this.value = value;
    }
    
    public double getValue()
    {
        return value;
    }    
    
    public RGB getColor()
    {
        return color.getRGB();
    }    

    public void setColor(RGB rgb)
    {
    	if (color != null && !color.isDisposed())
    	{
    		color.dispose();
    		color = null;
    	}
    	
        color = new Color(getZoomSlider().getDisplay(), rgb);
        
        setXORColor();
    }
    
    public void setXORColor()
    {
    	if (xorColor != null && !xorColor.isDisposed())
    	{
    		xorColor.dispose();
    		xorColor = null;
    	}
    	
    	RGB rgb1 = color.getRGB();
        RGB rgb2 = slider.getBackground().getRGB();
        
        String [] color1BinaryString = {Integer.toBinaryString(rgb1.red), Integer.toBinaryString(rgb1.green), Integer.toBinaryString(rgb1.blue)};
        String [] color2BinaryString = {Integer.toBinaryString(rgb2.red), Integer.toBinaryString(rgb2.green), Integer.toBinaryString(rgb2.blue)};
        
       	for (int i=0; i<3; i++)
       	{
       		while (color1BinaryString[i].length() < 8)
       		{
       			color1BinaryString[i] = "0" + color1BinaryString[i];
       		}
       	}
       	
       	for (int i=0; i<3; i++)
       	{
       		while (color2BinaryString[i].length() < 8)
       		{
       			color2BinaryString[i] = "0" + color2BinaryString[i];
       		}
       	}

		StringBuffer [] color3BinaryStringBuffer = new StringBuffer[3];
		
		for (int i=0; i<3; i++)
		{
			color3BinaryStringBuffer[i] = new StringBuffer();
			
			char [] color1CharArray = color1BinaryString[i].toCharArray();
			char [] color2CharArray = color2BinaryString[i].toCharArray();
			
			for (int j=0; j<color1BinaryString[i].length(); j++)
			{
				int color3BitValue = 0;
				
				if (color1CharArray[j] != color2CharArray[j]) color3BitValue = 1;
				
				color3BinaryStringBuffer[i].append(String.valueOf(color3BitValue));
			}
		}
	
        xorColor = new Color(slider.getDisplay(), new RGB(Integer.parseInt(color3BinaryStringBuffer[0].toString(), 2), Integer.parseInt(color3BinaryStringBuffer[1].toString(), 2), Integer.parseInt(color3BinaryStringBuffer[2].toString(), 2)));
    }

    public void paint(GC g, Image backBuffer, int pos, int w)
    {
        int pix = 0;
        int oldPix = 0;

        pix = (int)slider.value2Pixel(value);
//        oldPix = (int)slider.value2Pixel(0);

        oldPix = (int)slider.value2Pixel(baseValue);
        
		int orientation = slider.getSliderOrientation();
		int direction = slider.getDirection();
		int size_height = slider.getBounds().height;
		int size_width = slider.getBounds().width;
        
        if (backBuffer == null)
        {
            if (g == null) 
            {
            	ScapaUIPlugin.DBG.warning("indicator - graphics null");
            }

            g.setBackground(xorColor);                                    

            g.setXORMode(true);
            
            if (orientation == ZoomSlider.VERTICAL)
            {
                if (direction == ZoomSlider.INCREASING)
                {
                    g.fillRectangle(pos, pix, w, Math.abs(pix-oldPix));
                }
                else
                {
                    g.fillRectangle(pos, oldPix, w, Math.abs(pix-oldPix));
                }    
            }
            else
            {
                if (direction == ZoomSlider.INCREASING)
                {
                    g.fillRectangle(pix, pos, Math.abs(pix-oldPix), w);
                }
                else
                {
                    g.fillRectangle(oldPix, pos, Math.abs(pix-oldPix), w);
                }
            }    
            g.setXORMode(false);
        }    
        else
        {
// needs to change if other stuff has changed too like colour or base value
//            if (value != oldValue)
//            {

        	if (orientation == ZoomSlider.VERTICAL)
                {
                    g.setClipping(pos, 0, w, size_height);
                }
                else
                {
                    g.setClipping(0, pos, size_width, w);
                }
                    
                g.drawImage(backBuffer, 0, 0);
        
                g.setClipping(0, 0, size_width, size_height);

                g.setBackground(xorColor);

                g.setXORMode(true);

                if (orientation == ZoomSlider.VERTICAL)
                {
                    if (direction == ZoomSlider.INCREASING)
                    {
                        g.fillRectangle(pos, pix, w, Math.abs(pix-oldPix));
                    }
                    else
                    {
                        g.fillRectangle(pos, oldPix, w, Math.abs(pix-oldPix));
                    }    
                }
                else
                {
                    if (direction == ZoomSlider.INCREASING)
                    {
                        g.fillRectangle(pix, pos, Math.abs(pix-oldPix), w);
                    }
                    else
                    {
                        g.fillRectangle(oldPix, pos, Math.abs(pix-oldPix), w);
                    }
                }
                g.setXORMode(false);
//            }    
        }    
    }    
    
    public void dispose()
    {
    	if (color != null && !color.isDisposed())
    	{
    		color.dispose();
    		color = null;
    	}
    	
    	if (xorColor != null && !xorColor.isDisposed())
    	{
    		xorColor.dispose();
    		xorColor = null;
    	}
    }
}    
    
