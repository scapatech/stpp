package com.scapatech.actions.ThinClient.model.properties;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataIntegerProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.TaskProperty;

public class RCIntegerProperty extends DataIntegerProperty
{
	public RCIntegerProperty(String name, int value, int defaultValue, String description, String attributeName, TaskProperty taskProperty) throws TEMInvalidTestException 
	{
		super(name, value, defaultValue, description, attributeName, taskProperty);
	}
}
