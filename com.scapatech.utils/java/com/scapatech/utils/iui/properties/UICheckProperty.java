package com.scapatech.utils.iui.properties;

import org.w3c.dom.Element;

import com.scapatech.utils.document.DocumentHelper;

public class UICheckProperty extends UIProperty
{
	public UICheckProperty(String name, boolean value, String description)
	{
		setName(name);
		setValue(value);
		setDescription(description);
	}
	
	public UICheckProperty(String name, boolean value, boolean defaultValue, String description, String attributeName)
	{
		setName(name);
		setValue(value);
		setDefaultValue(value);
		setDescription(description);
		setAttributeName(attributeName);
	}

	public boolean getValue()
	{
		return ((Boolean)getValueObject()).booleanValue();
	}
	
	public void setValue(boolean value)
	{
		setValueObject(new Boolean(value));
	}
	
	public void setValueFromString(String newValue)
	{
		setValue(Boolean.parseBoolean(newValue));
	}
	
	public String getValueAsString()
	{
		return Boolean.toString(getValue());
	}

	public String getDefaultValueAsString()
	{
		return Boolean.toString(getDefaultValue());
	}

	public boolean getDefaultValue()
	{
		return ((Boolean)defaultValue).booleanValue();
	}
	
	public void setDefaultValue(boolean value)
	{
		setDefaultValueObject(new Boolean(value));
	}
	
	public void persistTo(Element element)
	{
		if (!getTransient())
			element.setAttribute(getAttributeName(), Boolean.toString(getValue()));
	}
	
	public void retrieveFrom(Element element)
	{
		if (!getTransient())
			setValue(DocumentHelper.getDomBooleanAttribute(element, getAttributeName(), getDefaultValue()));
	}
	
	public UICheckProperty clone()
	{
		UICheckProperty clone = new UICheckProperty(getName(), getValue(), getDefaultValue(), getDescription(), getAttributeName());
		cloneGenericProperties(clone);
		return clone;
	}
	
	public String getTypeDescription()
	{
		return "Boolean";
	}

}