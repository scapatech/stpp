/**
 * @(#)TimeTick.java	05/01/2000
 *
 * Copyright (c) 2000 Scapa Technologies Ltd.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.utils.slider;

import java.util.GregorianCalendar;
import java.util.Calendar;
import java.util.Date;

public class SwingTimeTick extends SwingTick
{
    int hrs, mins, secs;
    
    String hrs$, mins$, secs$;
    
	public SwingTimeTick(SwingSlider slider, double d)
	{
		this.slider = slider;
        
        value = d;
        
        calculateComponents();
        
        if (((SwingTimeSlider)slider).isWallTime())
        {
            representation = hrs$ + ":" + mins$ + ":" + secs$;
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
        //System.out.print("CalculateComponents(" + value + ")");
    
        long millis = (long)value;
        
        if (!((SwingTimeSlider)slider).isWallTime())
        {
			// Bug-fix - No longer any need to subtract the rawOffset since we're calculating
			// the hrs, mins, and secs purely from the 'value' of the time tick, rather than 
			// using the calendar
        	
			//millis = (long)value - slider.rawOffset;

			//divide to get the number of hours
			hrs = (int)(millis / 3600000l);
			
			//subtract the time for the hours and divide to get the minutes
			millis = (int)(millis % 3600000l);
			mins = (int)(millis / 60000l);

			//subtract the time for the minutes and divide to get the secs
			millis = (int)(millis % 60000l);
			secs = (int)(millis / 1000l);

	        hrs$ = String.valueOf(hrs);
	        mins$ = String.valueOf(mins);
	        secs$ = String.valueOf(secs);

        } else {    
        
	        ((SwingTimeSlider)slider).calendar.setTime(new Date(millis));

	        hrs = ((SwingTimeSlider)slider).calendar.get(Calendar.HOUR_OF_DAY);
        	mins = ((SwingTimeSlider)slider).calendar.get(Calendar.MINUTE);
    	    secs = ((SwingTimeSlider)slider).calendar.get(Calendar.SECOND);


	        long offsetmillis = millis + ((SwingTimeSlider)slider).getOffset();
	        int ohrs, omins, osecs;
	        GregorianCalendar ocalendar = (GregorianCalendar) ((SwingTimeSlider)slider).calendar.clone();
	        ocalendar.setTime(new Date(offsetmillis));
	        ohrs = ocalendar.get(Calendar.HOUR_OF_DAY);
	        omins = ocalendar.get(Calendar.MINUTE);
	        osecs = ocalendar.get(Calendar.SECOND);
	        
	        hrs$ = String.valueOf(ohrs);
	        mins$ = String.valueOf(omins);
	        secs$ = String.valueOf(osecs);

	    }
        
        if (hrs$.length() == 1) hrs$ = "0" + hrs$;
        if (mins$.length() == 1) mins$ = "0" + mins$;
        if (secs$.length() == 1) secs$ = "0" + secs$;
        
        //System.out.println(" = " + hrs$ + ":" + mins$ + ":" + secs$);
    }    
/*
    public void calculateComponents()
    {
        //System.out.print("CalculateComponents(" + value + ")");
    
        long millis = (long)value;
        
        if (!((SwingTimeSlider)slider).isWallTime())
        {
            millis = (long)value - slider.rawOffset;
        }    
        
        //
        // calculate the time according to the offset
        //
        long offsetmillis = millis + ((SwingTimeSlider)slider).getOffset();
        int ohrs, omins, osecs;
        GregorianCalendar ocalendar = (GregorianCalendar) ((SwingTimeSlider)slider).calendar.clone();
        ocalendar.setTime(new Date(offsetmillis));
        ohrs = ocalendar.get(Calendar.HOUR_OF_DAY);
        omins = ocalendar.get(Calendar.MINUTE);
        osecs = ocalendar.get(Calendar.SECOND);
        
        ((SwingTimeSlider)slider).calendar.setTime(new Date(millis));
        
        hrs = ((SwingTimeSlider)slider).calendar.get(Calendar.HOUR_OF_DAY);
        hrs$ = String.valueOf(ohrs);
        if (hrs$.length() == 1) hrs$ = "0" + hrs$;

        mins = ((SwingTimeSlider)slider).calendar.get(Calendar.MINUTE);
        mins$ = String.valueOf(omins);
        if (mins$.length() == 1) mins$ = "0" + mins$;

        secs = ((SwingTimeSlider)slider).calendar.get(Calendar.SECOND);
        secs$ = String.valueOf(osecs);
        if (secs$.length() == 1) secs$ = "0" + secs$;
        
        //System.out.println(" = " + hrs$ + ":" + mins$ + ":" + secs$);
    }    
*/
    protected boolean isTextVisible()
    {
        //System.out.println(slider.getIncrement());
        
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

            case 7200:  return (hrs%6 == 0);
            
            default:    return true;
        }    
    }
}
