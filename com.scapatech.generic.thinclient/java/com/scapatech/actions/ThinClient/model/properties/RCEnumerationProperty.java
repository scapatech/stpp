package com.scapatech.actions.ThinClient.model.properties;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataEnumerationProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.TaskProperty;
import com.scapatech.utils.iui.properties.UIEnumerationItem;

public class RCEnumerationProperty extends DataEnumerationProperty
{
	public RCEnumerationProperty(String name, int value, int defaultValue, String description, String attributeName, UIEnumerationItem [] options, TaskProperty taskProperty) throws TEMInvalidTestException 
	{
		super(name, value, defaultValue, description, attributeName, options, taskProperty);
	}
}
