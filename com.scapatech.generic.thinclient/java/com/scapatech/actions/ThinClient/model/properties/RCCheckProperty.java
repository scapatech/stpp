package com.scapatech.actions.ThinClient.model.properties;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataCheckProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.TaskProperty;

public class RCCheckProperty extends DataCheckProperty
{
	public RCCheckProperty(String name,  boolean value, boolean defaultValue, String description, String attributeName, TaskProperty taskProperty) throws TEMInvalidTestException 
	{
		super(name, value, defaultValue, description, attributeName, taskProperty);
	}
}
