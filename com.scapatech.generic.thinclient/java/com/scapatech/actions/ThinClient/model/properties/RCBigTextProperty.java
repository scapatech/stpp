package com.scapatech.actions.ThinClient.model.properties;

import org.eclipse.jface.viewers.CellEditor;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.testeditor.models.testcomponent.taskproperties.TaskProperty;
import com.scapatech.testeditor.widgets.testcomponent.taskproperties.BigTextCellEditor;
import com.scapatech.ui.widgets.treeble.Treeble;

public class RCBigTextProperty extends RCTextProperty
{
	public RCBigTextProperty(String name, String value, String defaultValue, String description, String attributeName, TaskProperty taskProperty) throws TEMInvalidTestException 
	{
		super(name, value, defaultValue, description, attributeName, taskProperty);
	}
	
	public int getTreebleColumnType()
	{
		return Treeble.CUSTOM;
	}
	
	public CellEditor getTreebleCellEditor(Composite parent)
	{
		return new BigTextCellEditor(parent, getName());
	}
	
	public Object getCustomValue()
	{
		return getValue();
	}
	
	public void setCustomValue(Object object)
	{
		setValue(object.toString());
	}
}
