/**
 * @(#)TimeSlider.java	05/01/2000
 *
 * Copyright (c) 2000 Scapa Technologies Ltd.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.utils.slider;

import java.awt.Dimension;
import java.awt.Image;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Vector;

public class SwingTimeSlider extends SwingSlider
{
    private static final double [] LINEAR_PROGRESSION = {1, 2, 5};
    private static final double [] OOM4 = {1, 2, 3, 6}; // 10 secs > 1 min
    private static final double [] OOM5 = {1.2, 3, 6}; // 2 mins > 10 mins
    private static final double [] OOM6 = {1.2, 1.8, 3.6, 7.2}; // 20 mins > 2 hrs
    private static final double [] OOM7 = {1.8, 3.6, 7.2, 8.64}; // 5 hrs > 24 hrs
    
    //Clock clock;
    
    SwingBar bar;
    
    double start;
    
    double reconfigurePeriod = 10;
    
    double length;
    
    public GregorianCalendar calendar = new GregorianCalendar();
    
    boolean wallTime = true;

    long offset;
    
    public SwingTimeSlider() {
        super();
    }//end method
    
    public SwingTimeSlider(Image markOn, Image markOff, Vector v) {
        super(markOn, markOff, v);
    }//end method
    
    public void setOffset(long t) {
        offset = t;
    }//end method
    
    public long getOffset() {
        return offset;   
    }//end method

    
    // CREATE TICKS
    /** Create the vector of ticks */
    protected void createTicks()
    {
        calculateIncrement();
        
        // Empty the tick vector
        tickVector.removeAllElements();
        
        // Refill the tick vector
        double tickValue = SliderUtilities.round(visible[MIN] - increment, increment);
        
        //System.out.println(tickValue + " + " + increment + " = " + (tickValue + increment));
        
        while (tickValue <= visible[MAX] + increment)
        {
            //System.out.println((long)tickValue);
            
            tickVector.addElement(new SwingTimeTick(this, tickValue));

            tickValue += increment;
            
            tickValue = SliderUtilities.round(tickValue, increment);
        }
        
        // Depending on the pixel spacing between ticks find a reasonable number of 
        // intermediate selecteable points (5 or 10)
		int selectablePoints = 10;
    	int tickSpacing = (int)(getPixelRange()/(getVisibleValueRange()/increment));
		if (tickSpacing < 20)
		{
		    selectablePoints = 5;
		}
		
        // Set the unit increment based on the intermediate selectable points
		unitIncrement = increment/selectablePoints;
		if (unitIncrement < resolution)
		{
		    unitIncrement = resolution;
		}
    }


    public void setWallTime(boolean wall)
    {
        wallTime = wall;
    }
    
    public boolean isWallTime()
    {
        return wallTime;
    }
    
    public long startTime = System.currentTimeMillis()/1000;

    public void findDecimalPointPosition()
    {
        int tail = getToolkit().getFontMetrics(getFont()).stringWidth(".000");
                
        decimalPointPosition = getSize().width - 10;
    }
    

   	public java.awt.Dimension getPreferredSize()
	{
   	    if (orientation == VERTICAL)
	    {
	        return new Dimension(getToolkit().getFontMetrics(getFont()).stringWidth("99:99:99") + 20, 0);
	    }
        else
	    {
	        return new Dimension(0, getToolkit().getFontMetrics(getFont()).getAscent() + 20);
	    }
	}
	
	// CALCULATE INCREMENT
    /** Calculate the value spacing between consecutive ticks */
    protected void calculateIncrement()
    {
        TickValueRange tvr = new TickValueRange();
        
        if (tvr.outside())
        {
            int maxTickCount = getPixelRange() / MIN_TICKWIDTH;

            increment = getVisibleValueRange() / maxTickCount;

            int orderOfMagnitude = SliderUtilities.calculateOOM(increment);
            
            double [] progression = getProgression(orderOfMagnitude);
            
            increment = progression[0] * Math.pow(10, orderOfMagnitude);
            
            while (increment < tvr.min)
            {
                for (int i=0; i<progression.length; i++)
                {
                    increment = progression[i] * Math.pow(10, orderOfMagnitude);
                    
                    if (increment >= tvr.min)
                    {
                        increment = (double)((long)increment);
                        
                        break;
                    }
                }
                orderOfMagnitude++;
                
                progression = getProgression(orderOfMagnitude);
            }
            
            incrementOOM = SliderUtilities.calculateOOM(increment);
        }        
    }   
    
    public double [] getProgression(int oom)
    {
        switch (oom)
        {
            case 4:
                return OOM4;
            case 5:
                return OOM5;
            case 6:
                return OOM6;
            case 7:
                return OOM7;
            default:
                return LINEAR_PROGRESSION;
        }
    }    
    

    public double getZero()
    {
        GregorianCalendar calendar = new GregorianCalendar();
        
        calendar.setTime(new Date());
        
        double hrs = 1 + (double)calendar.get(GregorianCalendar.HOUR_OF_DAY);
        
        double mins = calendar.get(GregorianCalendar.MINUTE);
        
        double secs = calendar.get(GregorianCalendar.SECOND);
        
        return (hrs * 60 * 60) + (mins * 60) + secs;
    }    
}        
        
