package com.scapatech.utils.iui.properties;

import org.w3c.dom.Element;

import com.scapatech.utils.document.DocumentHelper;

public class UIIntegerProperty extends UIProperty
{
	public UIIntegerProperty(String name, int value, String description)
	{
		setName(name);
		setValue(value);
		setDescription(description);
	}
	
	public UIIntegerProperty(String name, int value, int defaultValue, String description, String attributeName)
	{
		setName(name);
		setValue(value);
		setDefaultValue(defaultValue);
		setDescription(description);
		setAttributeName(attributeName);
	}

	public int getValue()
	{
		return ((Integer)getValueObject()).intValue();
	}
	
	public void setValue(int value)
	{
		setValueObject(new Integer(value));
	}
	
	public void setValueFromString(String newValue)
	{
		setValue(Integer.parseInt(newValue));
	}
	
	public String getValueAsString()
	{
		return Integer.toString(getValue());
	}
	
	public String getDefaultValueAsString()
	{
		return Integer.toString(getDefaultValue());
	}
	
	public int getDefaultValue()
	{
		return ((Integer)getDefaultValueObject()).intValue();
	}
	
	public void setDefaultValue(int value)
	{
		setDefaultValueObject(new Integer(value));
	}
	
	public void persistTo(Element element)
	{
		if (!getTransient())
			element.setAttribute(getAttributeName(), "" + getValue());
	}
	
	public void retrieveFrom(Element element)
	{
		if (!getTransient())
			setValue(DocumentHelper.getDomNumericAttribute(element, getAttributeName(), getDefaultValue()));
	}
	
	public UIIntegerProperty clone()
	{
		UIIntegerProperty clone = new UIIntegerProperty(getName(), getValue(), getDefaultValue(), getDescription(), getAttributeName());
		cloneGenericProperties(clone);
		return clone;
	}
	
	public String getTypeDescription()
	{
		return "Integer";
	}
}