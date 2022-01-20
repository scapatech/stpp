package com.scapatech.controller.testruntimemodel.timers;

import java.awt.Color;
import java.util.Vector;

public class Preference
{
    public String name;
    public boolean graph, indicate, showWait, persisted;
    public Color color;
    public int averagePeriod;
    
    ColorMonitor colorMonitor;

    public Preference(String name, ColorMonitor colorMonitor)
    {
        this.name = name;

        graph = true;
        indicate = true;
        showWait = false;
        averagePeriod = -1;
        
        this.colorMonitor = colorMonitor;
                
        color = colorMonitor.getColor();
    }

    public void setColor(Color color)
    {
        if (!color.equals(this.color))
        {
            colorMonitor.deregister(this.color);
            this.color = new Color(color.getRed(), color.getGreen(), color.getBlue());
            colorMonitor.register(this.color);
        }
    }

    public Vector getConfiguration()
    {
        Vector config = new Vector();
                    
        config.add(name);
        config.add(new Boolean(graph));
        config.add(new Boolean(indicate));
        config.add(new Boolean(showWait));
        config.add(new Color(color.getRed(), color.getGreen(), color.getBlue()));
        config.add(new Integer(averagePeriod));
    
        return config;
    }

    public void setConfiguration(Vector values)
    {
        boolean graph = ((Boolean)values.elementAt(1)).booleanValue();
        boolean indicate = ((Boolean)values.elementAt(2)).booleanValue();
        boolean showWait = ((Boolean)values.elementAt(3)).booleanValue();
        Color tmp = (Color)values.elementAt(4);
        Color color = new Color(tmp.getRed(), tmp.getGreen(), tmp.getBlue());
        int averagePeriod = ((Integer)values.elementAt(5)).intValue();
                    
        if (this.graph != graph)
        {
            this.graph = graph;
            //recreateHistories = true;
        }
                                
        if (this.showWait != showWait)
        {
            this.showWait = showWait;
            //recreateHistories = true;
        }
                                
        if (!this.color.equals(color))
        {
            setColor(color);
            //recreateHistories = true;
        }    

        if (this.indicate != indicate)
        {
            this.indicate = indicate;
        }

        if (this.averagePeriod != averagePeriod)
        {
            this.averagePeriod = averagePeriod;
            //recreateHistories = true;
        }
    }

    public boolean equals(Preference p)
    {
        if (!name.equals(p.name))
            return false;

        if (graph != p.graph)
            return false;

        if (indicate != p.indicate)
            return false;

        if (showWait != p.showWait)
            return false;

        if (!color.equals(p.color))
            return false;

        if (averagePeriod != p.averagePeriod)
            return false;

        return true;
    }
}
