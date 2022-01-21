package com.scapatech.utils.iui.properties;

import org.w3c.dom.Element;

import com.scapatech.utils.document.DocumentHelper;

public class UILongProperty extends UIProperty
{
	public UILongProperty(String name, int value, String description)
	{
		setName(name);
		setValue(value);
		setDescription(description);
	}
	
	public UILongProperty(String name, long value, long defaultValue, String description, String attributeName)
	{
		setName(name);
		setValue(value);
		setDefaultValue(defaultValue);
		setDescription(description);
		setAttributeName(attributeName);
	}

	public long getValue()
	{
		return ((Long)getValueObject()).longValue();
	}
	
	public void setValue(long value)
	{
		setValueObject(new Long(value));
	}
	
	public void setValueFromString(String newValue)
	{
		setValue(Long.parseLong(newValue));
	}
	
	public String getValueAsString()
	{
		return Long.toString(getValue());
	}
	
	public String getDefaultValueAsString()
	{
		return Long.toString(getDefaultValue());
	}

	public long getDefaultValue()
	{
		return ((Long)getDefaultValueObject()).longValue();
	}
	
	public void setDefaultValue(long value)
	{
		setDefaultValueObject(new Long(value));
	}
	
	public void persistTo(Element element)
	{
		if (!getTransient())
			element.setAttribute(getAttributeName(), "" + getValue());
	}
	
	public void retrieveFrom(Element element)
	{
		if (!getTransient())
			setValue(DocumentHelper.getDomLongAttribute(element, getAttributeName(), getDefaultValue()));
	}
	
	public UILongProperty clone()
	{
		UILongProperty clone = new UILongProperty(getName(), getValue(), getDefaultValue(), getDescription(), getAttributeName());
		cloneGenericProperties(clone);
		return clone;
	}
	
	public String getTypeDescription()
	{
		return "Long";
	}

}