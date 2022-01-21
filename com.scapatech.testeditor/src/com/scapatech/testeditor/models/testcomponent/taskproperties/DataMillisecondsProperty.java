package com.scapatech.testeditor.models.testcomponent.taskproperties;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;

public class DataMillisecondsProperty extends DataIntegerProperty
{
	public DataMillisecondsProperty(String name, int value, int defaultValue, String description, String attributeName, TaskProperty taskProperty) throws TEMInvalidTestException
	{
		super(name, value, defaultValue, description, attributeName, taskProperty);
	}
	
	public String getPresentationValue()
	{
		String s = super.getPresentationValue();
		
		try
		{
			s = "" + Integer.parseInt(s) + " ms";
		}
		catch (Exception e){}

		return s;
	}
}
