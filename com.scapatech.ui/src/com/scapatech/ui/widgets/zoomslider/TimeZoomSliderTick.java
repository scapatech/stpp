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

import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;

public class TimeZoomSliderTick extends ZoomSliderTick
{
    int hrs, mins, secs;
    
    String hrs$, mins$, secs$;
    
    private static Object df_LOCK = new Object();
    private static DateFormat df = DateFormat.getDateInstance();
    private static DateFormat dtf = DateFormat.getDateTimeInstance();
    private static DateFormat tf = DateFormat.getTimeInstance(DateFormat.MEDIUM);    
    
    public String getWallTitle()
    {
        String title = "";
        double endTime = slider.getMaxVisible();
        double startTime = slider.getMinVisible();
        Date d = new Date((long) value);
        
        synchronized(df_LOCK) {
	        if (endTime - startTime < 24 * 60 * 60 * 1000)
	        {
	            return tf.format(d);
	        }
	        else if (endTime - startTime < 24 * 60 * 60 * 1000 * 5)	// If there are less that 5 days on the slider show date and time
	        {
	            return dtf.format(d);
	        }
	        else
	        {
	            return df.format(d);
	        }
        }

    }
    
	public TimeZoomSliderTick(ZoomSlider slider, double d)
	{
		this.slider = slider;
        
        value = d;
        
        calculateComponents();
        
        if (((TimeZoomSlider)slider).isWallTime())
        {
            representation = getWallTitle();
//            representation = hrs$ + ":" + mins$ + ":" + secs$;
        }
        else
        {
            representation = "";
            
            if (hrs != 0)
            {
                representation += hrs$ + ":";
            }
            if (mins != 0 || hrs != 0)
            {
                representation += mins$ + ":";
            }
            
            representation += secs$;
        }    
        
        pixel = (int)slider.value2Pixel(value);
        
        textVisible = isTextVisible();
    }
	
    public void calculateComponents()
    {
        long millis = (long)value;
        
        if (!((TimeZoomSlider)slider).isWallTime())
        {
            millis = (long)value - slider.rawOffset;
        }    
        
        ((TimeZoomSlider)slider).calendar.setTime(new Date(millis));
        
        hrs = ((TimeZoomSlider)slider).calendar.get(Calendar.HOUR_OF_DAY);
        hrs$ = String.valueOf(hrs);
        if (hrs$.length() == 1) hrs$ = "0" + hrs$;

        mins = ((TimeZoomSlider)slider).calendar.get(Calendar.MINUTE);
        mins$ = String.valueOf(mins);
        if (mins$.length() == 1) mins$ = "0" + mins$;

        secs = ((TimeZoomSlider)slider).calendar.get(Calendar.SECOND);
        secs$ = String.valueOf(secs);
        if (secs$.length() == 1) secs$ = "0" + secs$;
    }    

    protected boolean isTextVisible()
    {
        int inc = (int)((long)(slider.getIncrement())/1000);
        switch (inc)
        {
            case 1:     return (secs%5 == 0);
                    
            case 2:     return (secs%10 == 0);
        
            case 5:     return (secs%15 == 0);
            
            case 10:    return (secs%30 == 0);

            case 20:    return (secs%60 == 0);
            
            case 30:    return (secs%60 == 0 && mins%2 == 0);
            
            case 60:    return (mins%5 == 0);
            
            case 120:   return (mins%10 == 0);

            case 300:   return (mins%20 == 0);

            case 600:   return (mins%60 == 0);
            
            case 1200:  return (mins%60 == 0 && hrs%2 == 0);

            case 1800:  return (mins%60 == 0 && hrs%2 == 0);
            
            case 3600:  return (hrs%3 == 0);

            case 7200:  return ((hrs+1)%6 == 0);
            
            default:    return true;
        }    
    }
    
    protected String getPaintedValue()
    {
    	return representation;
    }
}
