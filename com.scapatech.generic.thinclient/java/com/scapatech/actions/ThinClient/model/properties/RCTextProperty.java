package com.scapatech.actions.ThinClient.model.properties;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testruntimemodel.XMLHolder;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataTextProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.TaskProperty;
import com.scapatech.ui.widgets.treeble.Treeble;

public class RCTextProperty extends DataTextProperty
{
	public RCTextProperty(String name, String value, String defaultValue, String description, String attributeName, TaskProperty taskProperty) throws TEMInvalidTestException 
	{
		super(name, value, defaultValue, description, attributeName, taskProperty);
	}
	
	public int getTreebleColumnType()
	{
		TEMParameter p = getTaskProperty().getData().getParameter();
		
		if (p != null && p.getType().equals(XMLHolder.SCAPA_ENC_TYPE))
			return Treeble.ENC;
		else
			return isSecure() ? Treeble.SECURE_TEXT : Treeble.TEXT;
	}
}
