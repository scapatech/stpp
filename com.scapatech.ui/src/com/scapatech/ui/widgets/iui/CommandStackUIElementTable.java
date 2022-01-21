package com.scapatech.ui.widgets.iui;

import org.eclipse.gef.commands.CommandStack;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.ui.iui.model.adapter.IUIPropertyChangeCommand;
import com.scapatech.ui.iui.model.adapter.IUITreePropertyChangeCommand;
import com.scapatech.ui.widgets.treeble.InvalidTreeTableValueException;
import com.scapatech.utils.iui.properties.IUIProperty;

public class CommandStackUIElementTable extends UIElementTable
{
	CommandStack commandStack;
	
	public CommandStackUIElementTable(Composite parent) 
	{
		super(parent);
	}
	
	public void setCommandStack(CommandStack commandStack)
	{
		this.commandStack = commandStack;
	}
	
	public void setBooleanValue(Object element, int column, Boolean newValue) throws InvalidTreeTableValueException
	{
		if (!runCommand(element, column, newValue))
			super.setBooleanValue(element, column, newValue);
	}
	
	public void setCustomValue(Object element, int column, Object newValue) throws InvalidTreeTableValueException
	{
		if (!runCommand(element, column, newValue))
			super.setCustomValue(element, column, newValue);
	}

	public void setDoubleValue(Object element, int column, Double newValue) throws InvalidTreeTableValueException
	{
		if (!runCommand(element, column, newValue))
			super.setDoubleValue(element, column, newValue);
	}

	public void setIntegerValue(Object element, int column, Integer newValue) throws InvalidTreeTableValueException
	{
		if (!runCommand(element, column, newValue))
			super.setIntegerValue(element, column, newValue);
	}

	public void setRGBValue(Object element, int column, RGB newValue) throws InvalidTreeTableValueException
	{
		if (!runCommand(element, column, newValue))
			super.setRGBValue(element, column, newValue);
	}
	
	public void setStringValue(Object element, int column, String newValue) throws InvalidTreeTableValueException
	{
		if (!runCommand(element, column, newValue))
			super.setStringValue(element, column, newValue);
	}
	
	private boolean runCommand(Object element, int column, Object newValue)
	{
		boolean result = false;
		
		try
		{
			if (commandStack != null)
			{
				IUIProperty property = (IUIProperty)element;
				
				IUITreePropertyChangeCommand cmd = new IUITreePropertyChangeCommand();
				
				cmd.setSource(this.element);
				cmd.setPropertyName(property.getAttributeName());
				cmd.setNewValue(newValue);
				cmd.setOldValue(property.getValueObject());
				
				commandStack.execute(cmd);
				
				result = true;
			}
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		
		return result;
	}
}
