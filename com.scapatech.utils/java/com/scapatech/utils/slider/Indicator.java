/**
 * @(#)Indicator.java	05/01/2000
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
import java.awt.SystemColor;

public class Indicator extends Object
{
    Slider slider = null;
    SwingSlider sslider = null;
    
    double value;

    double oldValue;
    
    Color color = SystemColor.control;
    
    public Indicator(Slider slider)
    {
        this.slider = slider;
        
        setValue(slider.getMinLimit());
        
        slider.addIndicator(this);
    }
    
    public Indicator(Slider slider, double value)
    {
        this(slider);
        
        setValue(value);
        
        slider.repaint();
    }    
    
     
    public Indicator(Slider slider, Color color)
    {
        this(slider);
        
        setColor(color);
        
        slider.repaint();
    }    
    
    public Indicator(Slider slider, double value, Color color)
    {
        this(slider, value);
        
        setColor(color);
        
        slider.repaint();
    }

    public Indicator(SwingSlider slider)
    {
        this.sslider = slider;
        
        setValue(slider.getMinLimit());
        
        slider.addIndicator(this);
    }
    
    public Indicator(SwingSlider slider, double value)
    {
        this(slider);
        
        setValue(value);
        
        slider.repaint();
    }    
    
     
    public Indicator(SwingSlider slider, Color color)
    {
        this(slider);
        
        setColor(color);
        
        slider.repaint();
    }    
    
    public Indicator(SwingSlider slider, double value, Color color)
    {
        this(slider, value);
        
        setColor(color);
        
        slider.repaint();
    }
    
    public void setSlider(Slider slider)
    {
        sslider = null;
        this.slider = slider;
    }

    public void setSlider(SwingSlider slider)
    {
        slider = null;
        this.sslider = slider;
    }
    
    public Slider getSlider()
    {
        return slider;
    }    
    
    public SwingSlider getSwingSlider()
    {
        return sslider;
    }

    public void setValue(double value)
    {
        oldValue = this.value;
        
        if (sslider == null) {
            if (value > slider.getMaxLimit()) value = slider.getMaxLimit();
    		if (value < slider.getMinLimit()) value = slider.getMinLimit();
		} else {
            if (value > sslider.getMaxLimit()) value = sslider.getMaxLimit();
    		if (value < sslider.getMinLimit()) value = sslider.getMinLimit();
		}//end if

        this.value = value;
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

    public void paint(Graphics g, Image backBuffer, int pos, int w)
    {
        int pix = 0;
        int oldPix = 0;
        if (sslider == null) {
            pix = (int)slider.value2Pixel(value);
            oldPix = (int)slider.value2Pixel(0);
        } else {
            pix = (int)sslider.value2Pixel(value);
            oldPix = (int)sslider.value2Pixel(0);
        }//end if

        Color bg = null;
        int orientation = 0;
        int direction = 0;
        int size_height = 0;
        int size_width = 0;
                
        if (sslider == null) {
            bg = slider.getBackground();    
            orientation = slider.getOrientation();
            direction = slider.getDirection();
            size_height = slider.getSize().height;
            size_width = slider.getSize().width;
        } else {
            bg = sslider.getBackground();    
            orientation = sslider.getOrientation();
            direction = sslider.getDirection();
            size_height = sslider.getSize().height;
            size_width = sslider.getSize().width;
        }//end if

        if (backBuffer == null)
        {
            if (g == null) {
                System.out.println("***Indicator: graphics null");
            }//end if

            g.setColor(bg);
                                    
            g.setXORMode(color);
                             
            if (orientation == Slider.VERTICAL)
            {
                if (direction == Slider.INCREASING)
                {
                    g.fillRect(pos, pix, w, Math.abs(pix-oldPix));
                }
                else
                {
                    g.fillRect(pos, oldPix, w, Math.abs(pix-oldPix));
                }    
            }
            else
            {
                if (direction == Slider.INCREASING)
                {
                    g.fillRect(pix, pos, Math.abs(pix-oldPix), w);
                }
                else
                {
                    g.fillRect(oldPix, pos, Math.abs(pix-oldPix), w);
                }
            }    
            g.setPaintMode();
        }    
        else
        {
            if (value != oldValue)
            {
                if (orientation == Slider.VERTICAL)
                {
                    g.setClip(pos, 0, w, size_height);
                }
                else
                {
                    g.setClip(0, pos, size_width, w);
                }
                    
                if (sslider == null) {
                    g.drawImage(backBuffer, 0, 0, slider);
                } else {
                    g.drawImage(backBuffer, 0, 0, sslider);
                }//end if
        
                g.setClip(0, 0, size_width, size_height);

                if (sslider == null) {
                    g.setColor(slider.getBackground());
                } else {
                    g.setColor(sslider.getBackground());
                }//end if

                g.setXORMode(color);
                    
                if (orientation == Slider.VERTICAL)
                {
                    if (direction == Slider.INCREASING)
                    {
                        g.fillRect(pos, pix, w, Math.abs(pix-oldPix));
                    }
                    else
                    {
                        g.fillRect(pos, oldPix, w, Math.abs(pix-oldPix));
                    }    
                }
                else
                {
                    if (direction == Slider.INCREASING)
                    {
                        g.fillRect(pix, pos, Math.abs(pix-oldPix), w);
                    }
                    else
                    {
                        g.fillRect(oldPix, pos, Math.abs(pix-oldPix), w);
                    }
                }
                g.setPaintMode();
            }    
        }    
    }    
    
}    
    
