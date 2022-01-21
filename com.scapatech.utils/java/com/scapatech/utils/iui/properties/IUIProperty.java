package com.scapatech.utils.iui.properties;

import org.w3c.dom.Element;

public interface IUIProperty
{
	public void setName(String name);
	
	public String getName();

	public void setDescription(String description);
	
	public String getDescription();
	
	public Object getValueObject();

	public void setValueObject(Object object);

	public Object getDefaultValueObject();
	
	public void setDefaultValueObject(Object object);
	
	public void setValueFromString(String value);
	
	public String getValueAsString();
	
	public String getDefaultValueAsString();
	
	public boolean isDefault();
	
	public void reset();
	
	public void setAttributeName(String name);
	
	public String  getAttributeName();
	
	public void persistTo(Element element);
	
	public void retrieveFrom(Element element);
	
	public void setReadOnly(boolean readOnly);
	
	public boolean getReadOnly();
	
	public void setVisible(boolean visible);
	
	public boolean getVisible();
	
	public void setTransient(boolean trans);
	
	public boolean getTransient();

	public IUIProperty clone();
	
	public String getTypeDescription();
}