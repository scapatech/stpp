/*
 * Created on 07-Oct-2011
 */
package com.scapatech.testeditor.scapa3.model;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import org.eclipse.swt.graphics.Image;

/**
 * @author Neil
 */
public abstract class ControllerElement 
{
	public static final SimpleDateFormat timeFormat = new SimpleDateFormat("h:mm a");
	public static final SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, d MMM yyyy");
	
	protected ControllerElement parent;
	protected ArrayList children = new ArrayList();
	
	public ControllerElement(ControllerElement parent)
	{
		this.parent = parent;
	}
	
	public ControllerElement getParent()
	{
		return parent;
	}
	
	public boolean hasChildren()
	{
		return children.size() > 0;
	}
	
	public ControllerElement[] getChildren()
	{
		return (ControllerElement[])children.toArray(new ControllerElement[]{});
	}
	
	public Image getImage()
	{
		return null;
	}
	
	public String getText()
	{
		return getClass().getSimpleName() + ":" + hashCode();
	}
	
	public String getInformation()
	{
		return getText();
	}
	
	public static String getClassName()
	{
		return ControllerElement.class.getSimpleName();
	}
	
	public static String getClassName(ControllerElement ce)
	{
		if (ce instanceof Results)
			return Results.getClassName();
		if (ce instanceof Result)
			return Result.getClassName();
		if (ce instanceof RunningTests)
			return RunningTests.getClassName();
		if (ce instanceof RunningTest)
			return RunningTest.getClassName();
		if (ce instanceof RunnableTests)
			return RunnableTests.getClassName();
		if (ce instanceof Controller)
			return Controller.getClassName();
		
		return ce.getClass().getSimpleName();
	}
	
	public DataInputStream in()
	{
		return getParent().in();
	}
	
	public DataOutputStream out()
	{
		return getParent().out();
	}
	
	public Controller getController()
	{
		try
		{
			return getParent().getController();
		}
		catch (Exception e)
		{
			e.printStackTrace();
			return null;
		}
	}
	
	public static String formatTime(long t)
	{
		Date startTimeDate = new Date(t);
		
		String result = timeFormat.format(startTimeDate);
		
        Calendar startTimeCal = Calendar.getInstance();
        startTimeCal.setTime(startTimeDate);
        
        Calendar nowCal = Calendar.getInstance();
        nowCal.setTime(new Date(System.currentTimeMillis()));
        
        if (startTimeCal.get(Calendar.DAY_OF_YEAR) != nowCal.get(Calendar.DAY_OF_YEAR) || startTimeCal.get(Calendar.YEAR) != nowCal.get(Calendar.YEAR) || startTimeCal.get(Calendar.ERA) != nowCal.get(Calendar.ERA))
        	result += ", " + dateFormat.format(startTimeDate);
        else
        	result += ", Today";
        
        return result;
	}
	
	public static String [] parseFileName(String fileName)
	{
		String [] result = new String[2];
		result[0] = fileName;
		result[1] = "0";
		
		String tmp = fileName;
		
		int index = tmp.lastIndexOf(".");
		if (index > 0)
			tmp = tmp.substring(0, index);
		
		index = tmp.lastIndexOf("_");
		if (index > 0 && index < tmp.length() - 1)
		{
			try
			{
				Long.parseLong(tmp.substring(index + 1));
				
				result[0] = tmp.substring(0, index);
				result[1] = tmp.substring(index + 1);
			}
			catch (NumberFormatException e){}
		}
		
		return result;
	}
}
