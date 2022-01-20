/*
 * @(#)UserdefinedNotification.java	01/12/98
 *
 * Copyright (c) 2000 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J. Clarke, after Neil Sanderson.
 *
 */

package com.scapatech.engine.connector;


public class UserdefinedNotificationEvent extends NotificationEvent
{
    Object [] values = null;
    
    public UserdefinedNotificationEvent(Object source, long timeStamp, int ident, Object [] values)
    {
        super(source, timeStamp, ident);
        this.values = values;
    }
    
    public Object [] getValues()
    {
        return values;
    }
    
    public String describe()
    {
    	StringBuffer buffy = new StringBuffer();
    	
    	if (values != null && values.length > 0)
    	{
        	for (int i=0; i<values.length; i++)
        	{
        		if (i > 0)
        			buffy.append(", ");
        		
        		buffy.append("Value" + (i+1) + "-" + values[i].getClass().getSimpleName() + ":[" + values[i].toString() + "]");
        	}

    		return super.describe() + " - " + buffy.toString();
    	}
    	else
    		return super.describe() + " - Empty (no values)";

    	/*
    	for (int i=0; i<values.length; i++)
    	{
    		if (i > 0)
    			buffy.append(", ");
    		
    		buffy.append(values[i].getClass().getSimpleName() + ":[" + values[i].toString() + "]");
    	}
    	
    	return super.describe() + " - Values(" + buffy.toString() + ")";
    	*/
    	
    	//return super.describe() + " - wobble";
    }
}
