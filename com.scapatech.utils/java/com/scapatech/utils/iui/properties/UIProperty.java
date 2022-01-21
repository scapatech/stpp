package com.scapatech.utils.iui.properties;


public abstract class UIProperty implements IUIProperty
{
	protected Object value;
	protected Object defaultValue;
	
	String name = "property";
	String description = "a property";
	String attributeName = "ui_property";
	
	boolean readOnly;
	boolean visible = true;
	boolean trans;
	
	public void setName(String name)
	{
		this.name = name;
	}
	
	public String getName()
	{
		return name;
	}

	public void setDescription(String description)
	{
		this.description = description;
	}
	
	public String getDescription()
	{
		return description;
	}
	
	public void setAttributeName(String name)
	{
		attributeName = name;
	}
	
	public String getAttributeName()
	{
		return attributeName;
	}
	
	public Object getValueObject()
	{
		return value;
	}
	
	public void setValueObject(Object object)
	{
		this.value = object; 
	}

	public Object getDefaultValueObject()
	{
		return defaultValue;
	}
	
	public void setDefaultValueObject(Object object)
	{
		this.defaultValue = object; 
	}
	
	public boolean isDefault()
	{
		return getValueObject().equals(getDefaultValueObject());
	}
	
	public void reset()
	{
		setValueObject(getDefaultValueObject());
	}
	
	public void setReadOnly(boolean readOnly)
	{
		this.readOnly = readOnly;
	}
	
	public boolean getReadOnly()
	{
		return readOnly;
	}
	
	public void setVisible(boolean visible)
	{
		this.visible = visible;
	}
	
	public boolean getVisible()
	{
		return visible;
	}

	public void setTransient(boolean trans)
	{
		this.trans = trans;
	}
	
	public boolean getTransient()
	{
		return trans;
	}

	public abstract IUIProperty clone();
	
	protected void cloneGenericProperties(IUIProperty p)
	{
		p.setVisible(getVisible());
		p.setReadOnly(getReadOnly());
		p.setTransient(getTransient());
	}
}