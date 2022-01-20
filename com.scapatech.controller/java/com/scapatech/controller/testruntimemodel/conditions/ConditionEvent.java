package com.scapatech.controller.testruntimemodel.conditions;

import java.util.GregorianCalendar;
import java.util.Calendar;

/**
 * A <code>ConditionEvent</code> carries information about a Condition being triggered or recovered.
 * It is simply a carrier for a reference to a Condition, whether that condition was triggered or 
 * recovered, and a timestamp at which the trigger/recover event happened.
 * 
 * It extends <code>java.util.EventObject</code> so that objects of this type may be managed by an
 * <code>EventQueue</code> which provides a buffer between an event source which may generate events
 * at any rate and an event sink which may be limited in the rate at which it can handle events. In
 * this case the event source is the complete set of LoadMonitors (aka Conditions) across all
 * Modalities and the event sink is the log file which is dynamically updated at runtime keeping a 
 * persistant record of all Load Monitor breaches and recoveries.
 */

public class ConditionEvent extends java.util.EventObject
{
    // The Condition associated with this ConditionEvent
    Condition condition;
    
    // The timestamp created during construction of this ConditionEvent
    GregorianCalendar timeStamp;
    
    // True if this ConditionEvent is associated with Condition triggering, false if with Condition recovery 
    boolean triggered;
    
    /**
     * Empty Constructor
     */
    public ConditionEvent()
    {
        super(new Object());
    }
    
    /**
     * Constructor
     * @param source the source <code>Condition</code> for this ConditionEvent
     * @param triggered whether this ConditionEvent represents its Condition being triggered, or recovered
     */
    public ConditionEvent(Condition source, boolean triggered)
    {
        super(source);
        
        condition = source;
        
        this.triggered = triggered;
        
        timeStamp = new GregorianCalendar();
    }
    
    /**
     * @return the Condition referenced by this ConditionEvent
     */
    public Condition getCondition()
    {
        return condition;
    }
    
    /**
     * @return true if this ConditionEvent is associated with its Condition being triggered, false if
     * associated with it being recovered
     */
    public boolean isTriggered()
    {
        return triggered;
    }
    
    /**
     * @return the timestamp from when this ConditionEvent was constructed
     */
    public GregorianCalendar getTimeStamp()
    {
        return timeStamp;
    }
    
    /**
     * @return a textual description of this ConditionEvent consisting of a tab-delimited
     * set of substrings each describing some aspect of it.
     */
    public String getLogString()
    {
        if (condition == null)
        {
            return "";
        }
        
        StringBuffer buffy = new StringBuffer();
        
        String separator = "\t";
        
        // Date
        buffy.append(timeStamp.get(Calendar.YEAR));
        buffy.append("/");
        buffy.append(pad((timeStamp.get(Calendar.MONTH)+1), 2));
        buffy.append("/");
        buffy.append(pad(timeStamp.get(Calendar.DATE), 2));
        buffy.append(separator);
        
        // Time
        buffy.append(pad(timeStamp.get(Calendar.HOUR_OF_DAY), 2));
        buffy.append(":");
        buffy.append(pad(timeStamp.get(Calendar.MINUTE), 2));
        buffy.append(":");
        buffy.append(pad(timeStamp.get(Calendar.SECOND), 2));
        buffy.append(separator);
        
        // Condition Name
        buffy.append(condition.getModality().getName());
        buffy.append(separator);
        
        // Condition description
        buffy.append(condition.getDescription(triggered));
        buffy.append(separator);
        
        // Triggered or recovered
        if (triggered)
        {
            buffy.append("TRIGGERED");
        }
        else
        {
            buffy.append("RECOVERED");
        }

        return buffy.toString();
    }
    
    /**
     * Accepts an integer value and a integer length and returns a string of that length
     * which is the string representation of the value padded with leading zeros
     */
    private String pad(int i, int len)
    {
        String padded = String.valueOf(i);
        
        while (padded.length() < len)
        {
            padded = "0" + padded;
        }
        
        return padded;
    }    
}