/**
 * @(#)Tick.java	05/01/2000
 *
 * Copyright (c) 2000 Scapa Technologies Ltd.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.utils.slider;

import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.SystemColor;

public class Tick extends java.lang.Object
{
    Slider slider;
    
    public double value;

    int pixel;
    
    public String representation;
    
    public boolean textVisible;
    
    public Tick()
    {
        //
    }    
    
    public Tick(Slider slider, double d)
    {
        this.slider = slider;
        
        value = d;
        
        pixel = (int)slider.value2Pixel(value);
        
        representation = SliderUtilities.double2String(value);
        
        textVisible = isTextVisible();
    }
    
    public int getPixel(){return pixel;}
    
    private String throughput(double value)
    {
        if (value == 0) return "";
        return String.valueOf(SliderUtilities.round(60000/value, 0.0001));
    }

    public void paintLine(Graphics g)
    {
        g.setColor(slider.getForeground());
        
        if (slider.getOrientation() == Slider.VERTICAL)
        {
            if (textVisible)
            {
                g.drawLine(0, pixel, slider.getSize().width, pixel);
            }
            else
            {
                g.drawLine(0, pixel, 5, pixel);
                g.drawLine(slider.getSize().width - 5, pixel, slider.getSize().width - 1, pixel);
            }    
        }
        else
        {
            if (textVisible)
            {
                g.drawLine(pixel, 0, pixel, slider.getSize().height);
            }
            else
            {
                g.drawLine(pixel, 0, pixel, 5);
                g.drawLine(pixel, slider.getSize().height - 5, pixel, slider.getSize().height - 1);
            }    
        }
    }
    
    public void paintText(Graphics g)
    {
        if (textVisible)
        {
            FontMetrics fm = g.getFontMetrics();
                    
            int ascent = fm.getAscent();
            
            int width = fm.stringWidth(representation);
            
            int head = width;            
            
            int dotIndex = representation.indexOf(".");

            if (dotIndex != -1)
            {
                head = fm.stringWidth(representation.substring(0, dotIndex));
            }
            
            g.setColor(slider.getBackground());
            
            int xPos = 0;
            int yPos = 0;
            
            if (slider.getOrientation() == Slider.VERTICAL)
            {
                xPos = slider.getDecimalPointPosition() - head;
                
                yPos = pixel + ascent/2;
                
                g.fillRect(xPos - 2, pixel - ascent/2 + 1, width + 4, ascent);
                
            }
            else
            {
                xPos = pixel - width/2;
                
                if (this.overlaps(slider.getLastVisible()))
                {
                    return;
                }    
                slider.setLastVisible(this);

                yPos = slider.getSize().height/2 + slider.getFont().getSize()/2 - 1;

                g.fillRect(xPos, yPos - slider.getFont().getSize(), width, slider.getFont().getSize() + 2);
            }                
            
            if (slider.getForeground() == null)
            {
                g.setColor(SystemColor.controlDkShadow);
            }
            else
            {
                g.setColor(slider.getForeground());                
            }    
            
            g.setColor(slider.getForeground());                
            
            g.drawString(representation, xPos, yPos);
        }    
    }
    
    protected boolean isTextVisible()
    {
        int startPoint = representation.indexOf('.');

        if (startPoint == -1)
        {
            startPoint = representation.length();
        }    
        
        int oom = slider.getIncrementOOM();
        
        if (oom >= 0) oom++;
        
        try
        {
            char significantChar = representation.charAt(startPoint - oom);
        
            if (significantChar == '0')
            {
                return true;
            }
            else if (significantChar == '5')
            {
                if (slider.getIncrement() != 5 * Math.pow(10, slider.getIncrementOOM()))
                {
                    return true;
                }
                else
                {
                    return false;
                }    
            }
            else if (significantChar == '2')
            {
                return false;
            }    
            else
            {
                return false;
            }
        }
        catch (StringIndexOutOfBoundsException e)
        {
            return true;
        }
    }
    
	public boolean overlaps(Tick tick)
	{
        if (tick == null)
        {
            return false;
        }
        
        if (tick.pixel > pixel)
        {
            if (tick.pixel < pixel + slider.getToolkit().getFontMetrics(slider.getFont()).stringWidth(representation) + 5)
            {
                return true;
            }    
        }
        else
        {
            if (tick.pixel > pixel - slider.getToolkit().getFontMetrics(slider.getFont()).stringWidth(representation) - 5)
            {
                return true;
            }
        }    

        return false;
	}
}
