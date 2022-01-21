package com.scapatech.utils.iui.properties;

import org.w3c.dom.Element;

import com.scapatech.utils.document.DocumentHelper;

public class UITextProperty extends UIProperty
{
	boolean secure;
	
	public UITextProperty(String name, String value, String defaultValue, String description, String attributeName)
	{
		setName(name);
		setValue(value);
		setDefaultValue(defaultValue);
		setDescription(description);
		setAttributeName(attributeName);
	}
	
	public String getValue()
	{
		return (String)getValueObject();
	}
	
	public void setValue(String value)
	{
		setValueObject(value);
	}
	
	public void setValueFromString(String newValue)
	{
		setValue(newValue);
	}
	
	public String getValueAsString()
	{
		return getValue();
	}

	public String getDefaultValue()
	{
		return (String)getDefaultValueObject();
	}
	
	public String getDefaultValueAsString()
	{
		return getDefaultValue();
	}
	
	public void setDefaultValue(String value)
	{
		setDefaultValueObject(value);
	}
	
	public void persistTo(Element element)
	{
		if (!getTransient())
			element.setAttribute(getAttributeName(), getValue());
	}
	
	public void retrieveFrom(Element element)
	{
		if (!getTransient())
			setValue(DocumentHelper.getDomAttribute(element, getAttributeName(), getDefaultValue()));
	}
	
	public void setSecure(boolean secure)
	{
		this.secure = secure;
	}
	
	public boolean isSecure()
	{
		return secure;
	}
	
	public UITextProperty clone()
	{
		UITextProperty clone = new UITextProperty(getName(), getValue(), getDefaultValue(), getDescription(), getAttributeName());
		cloneGenericProperties(clone);
		clone.setSecure(isSecure());
		return clone;
	}
	
	public String getTypeDescription()
	{
		return "String";
	}
}