package com.scapatech.utils.iui.properties;

import org.w3c.dom.Element;

import com.scapatech.utils.document.DocumentHelper;

public class UIDoubleProperty extends UIProperty
{
	public UIDoubleProperty(String name, double value, String description)
	{
		setName(name);
		setValue(value);
		setDescription(description);
	}
	
	public UIDoubleProperty(String name, double value, double defaultValue, String description, String attributeName)
	{
		setName(name);
		setValue(value);
		setDefaultValue(defaultValue);
		setDescription(description);
		setAttributeName(attributeName);
	}

	public double getValue()
	{
		return ((Double)getValueObject()).doubleValue();
	}
	
	public void setValue(double value)
	{
		setValueObject(new Double(value));
	}
	
	public void setValueFromString(String newValue)
	{
		setValue(Double.parseDouble(newValue));
	}
	
	public String getValueAsString()
	{
		return Double.toString(getValue());
	}
	
	public String getDefaultValueAsString()
	{
		return Double.toString(getDefaultValue());
	}

	public double getDefaultValue()
	{
		return ((Double)getDefaultValueObject()).doubleValue();
	}
	
	public void setDefaultValue(double value)
	{
		setDefaultValueObject(new Double(value));
	}
	
	public void persistTo(Element element)
	{
		if (!getTransient())
			element.setAttribute(getAttributeName(), "" + getValue());
	}
	
	public void retrieveFrom(Element element)
	{
		if (!getTransient())
			setValue(DocumentHelper.getDomDoubleAttribute(element, getAttributeName(), getDefaultValue()));
	}
	
	public UIDoubleProperty clone()
	{
		UIDoubleProperty clone = new UIDoubleProperty(getName(), getValue(), getDefaultValue(), getDescription(), getAttributeName());
		cloneGenericProperties(clone);
		return clone;
	}
	
	public String getTypeDescription()
	{
		return "Double";
	}

}