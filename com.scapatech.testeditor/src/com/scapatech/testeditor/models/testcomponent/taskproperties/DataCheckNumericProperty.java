package com.scapatech.testeditor.models.testcomponent.taskproperties;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;

public class DataCheckNumericProperty extends DataCheckProperty
{
	boolean inverted;
	
	public DataCheckNumericProperty(String name, boolean value, boolean defaultValue, String description, String attributeName, TaskProperty taskProperty) throws TEMInvalidTestException
	{
		this(name, value, defaultValue, description, attributeName, taskProperty, false);
	}
	
	public DataCheckNumericProperty(String name, boolean value, boolean defaultValue, String description, String attributeName, TaskProperty taskProperty, boolean inverted) throws TEMInvalidTestException 
	{
		super(name, value, defaultValue, description, attributeName, taskProperty);
		
		this.inverted = inverted;
	}
	
	public Object getValueObject()
	{
		Boolean result = (Boolean)super.getValueObject();
		
		try
		{
			if (getTaskProperty() != null)
				result = new Boolean(Integer.parseInt(getTaskProperty().getValue()) > 0);
		}
		catch (Exception e)
		{
			result = new Boolean(getTypedDefaultValue());
			
			setValueObject(result);
		}
		
		if (inverted)
			result = new Boolean(!result.booleanValue());
		
		return result;
	}
	
	public void setValueObject(Object object)
	{
		Boolean newValue = (Boolean)object;
		
		if (inverted)
			newValue = new Boolean(!newValue.booleanValue());

		try
		{
			if (getTaskProperty() == null)
				super.setValueObject(newValue);
			else
				getTaskProperty().setValue(((Boolean)newValue).booleanValue() ? "1" : "0");
		}
		catch (Exception e)
		{
			getTaskProperty().displayException(e);  
		}
	}

	public boolean supportsEngineType(String type)
	{
		return type.equals("int");
	}
}
