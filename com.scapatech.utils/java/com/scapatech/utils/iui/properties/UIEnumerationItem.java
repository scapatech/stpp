package com.scapatech.utils.iui.properties;

public class UIEnumerationItem
{
	String name;
	String description = "";
	String attributeValue;
	
	public UIEnumerationItem(String name, String attributeValue)
	{
		setName(name);
		setAttributeValue(attributeValue);
	}

	public UIEnumerationItem(String name, String description, String attributeValue)
	{
		setName(name);
		setDescription(description);
		setAttributeValue(attributeValue);
	}
	
	public String getName()
	{
		return name;
	}

	public void setName(String name)
	{
		this.name = name;
	}

	public String getDescription()
	{
		return description;
	}

	public void setDescription(String description)
	{
		this.description = description;
	}
	
	public String getAttributeValue()
	{
		return attributeValue;
	}
	
	public void setAttributeValue(String attributeValue)
	{
		this.attributeValue = attributeValue;
	}

	public Object clone()
	{
		return new UIEnumerationItem(getName(), getDescription(), getAttributeValue());
	}
}