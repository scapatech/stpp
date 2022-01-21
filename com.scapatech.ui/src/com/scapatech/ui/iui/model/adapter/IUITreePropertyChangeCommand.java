/*******************************************************************************
 * Copyright (c) 2005 Scapa Technologies Limited.
 *
 * Contributors:
 *     Neil Sanderson - initial API and implementation
 *******************************************************************************/
package com.scapatech.ui.iui.model.adapter;

import org.eclipse.gef.commands.Command;

import com.scapatech.ui.iui.element.UIElementIPropertySource;
import com.scapatech.ui.iui.element.UITreeElementIPropertySource;

public class IUITreePropertyChangeCommand extends Command 
{
	private UITreeElementIPropertySource source;
	private String propertyName;
	private Object newValue, oldValue;

	public void execute() 
	{
		redo();
	}

	public void setNewValue(Object value) 
	{
		newValue = value;
	}

	public void setOldValue(Object value) 
	{
		oldValue = value;
	}

	public void setSource(UITreeElementIPropertySource uiElement) 
	{
		source = uiElement;
	}
	
	public void setPropertyName(String propertyName)
	{
		this.propertyName = propertyName;
	}

	public void undo() 
	{
		doIt(newValue, oldValue);
	}
	
	public void redo()
	{
		doIt(oldValue, newValue);
	}
	
	private void doIt(Object oldValue, Object newValue)
	{
		source.getUIProperty(propertyName).setValueObject(newValue);
		
		String otherProp = null;

		/*
		if (source instanceof EditableBPELFileElement)
		{
			if (propertyName.equals(BPELFileElement.NAME_PROP))
				otherProp = EditableBPELFileElement.COMPONENT_NAME_STANDARD_PROPERTY;
			
			if (otherProp != null)
			{
				try
				{
					source.getUIProperty(otherProp).setValueObject(newValue);
				}
				catch (Exception e){}
			}
		}
		*/
		
		/*
		if (source instanceof ChoreographableModelElementExtensibilityAdapter)
		{
			((ChoreographableModelElementExtensibilityAdapter)source).getChoreographableModelElement().getPropertyChangeSupport().firePropertyChange(propertyName, oldValue, newValue);
		}
		else if (source instanceof ChoreographableModelElement)
		{
			((ChoreographableModelElement)source).getPropertyChangeSupport().firePropertyChange(propertyName, oldValue, newValue);
			
			if (otherProp != null)
			{
				try
				{
					((ChoreographableModelElement)source).getPropertyChangeSupport().firePropertyChange(otherProp, oldValue, newValue);
				}
				catch (Exception e){}
			}
		}
		*/
	}
}
