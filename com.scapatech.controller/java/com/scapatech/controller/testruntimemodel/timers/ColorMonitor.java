package com.scapatech.controller.testruntimemodel.timers;

import java.awt.Color;
import java.util.Vector;

public class ColorMonitor
{
    Vector colors = new Vector();
    Vector registers = new Vector();
    
    public ColorMonitor()
    {
        colors.addElement(Color.magenta);
        colors.addElement(Color.yellow);
        colors.addElement(Color.white);
        colors.addElement(Color.cyan);
        colors.addElement(Color.pink);
        colors.addElement(Color.orange);            
        colors.addElement(new Color(255,128,0));
        colors.addElement(new Color(128,128,0));
        colors.addElement(new Color(210,166,166));          
        colors.addElement(new Color(128,0,255));
        colors.addElement(new Color(128,0,0));
        colors.addElement(new Color(0,128,192));
        colors.addElement(new Color(0,187,187));
        colors.addElement(new Color(128,128,192));
                    
        for (int i=0; i<colors.size(); i++)
        {
            registers.addElement(new Integer(0));
        }    
    }
    
    public Vector getColors()
    {
        return colors;
    }    
    
    public void register(Color color)
    {
        int index = colors.indexOf(color);
        
        if (index == -1)
        {
            colors.addElement(new Color(color.getRed(), color.getGreen(), color.getBlue()));
            registers.addElement(new Integer(1));
        }
        else
        {
            int registersCount = ((Integer)registers.elementAt(index)).intValue() + 1;
            registers.setElementAt(new Integer(registersCount), index);
        }
    }
    
    public void deregister(Color color)
    {
        int index = colors.indexOf(color);
        
        if (index == -1)
        {
            colors.addElement(color);
            registers.addElement(new Integer(0));
        }
        else
        {
            int registersCount = ((Integer)registers.elementAt(index)).intValue() - 1;
            
            if (registersCount < 0) registersCount = 0;
            
            registers.setElementAt(new Integer(registersCount), index);
        }
    }       
    
    public void deregisterAll()
    {
        for (int i=0; i<registers.size(); i++)
        {
            registers.setElementAt(new Integer(0), i);
        }
    }    
    
    public Color getColor()
    {
        int index = registers.indexOf(new Integer(0));
        {
            if (index == -1)
            {
                Color randomColor = randomColor();
                
                while (colors.indexOf(randomColor) != -1)
                {
                    randomColor = randomColor();
                }
                
                register(randomColor);
                
                return randomColor;
            }
            else
            {
                Color color = (Color)colors.elementAt(index);
                
                register(color);
                
                return color;
            }
        }
    }    
    
    Color randomColor()
    {
        return new Color(   (int)(Math.random() * 255),
                            (int)(Math.random() * 255),
                            (int)(Math.random() * 255));
    }                        
}
