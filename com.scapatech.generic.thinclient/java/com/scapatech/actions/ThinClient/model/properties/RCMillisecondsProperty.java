package com.scapatech.actions.ThinClient.model.properties;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.testeditor.models.testcomponent.taskproperties.TaskProperty;

public class RCMillisecondsProperty extends RCIntegerProperty
{
	public RCMillisecondsProperty(String name, int value, int defaultValue, String description, String attributeName, TaskProperty taskProperty) throws TEMInvalidTestException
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
