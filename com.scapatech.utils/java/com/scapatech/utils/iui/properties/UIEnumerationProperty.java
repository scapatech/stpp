package com.scapatech.utils.iui.properties;

import org.w3c.dom.Element;

import com.scapatech.utils.document.DocumentHelper;

public class UIEnumerationProperty extends UIProperty
{
	protected UIEnumerationItem [] options;
	
	public UIEnumerationProperty(String name, int value, int defaultValue, String description, String attributeName, UIEnumerationItem [] options)
	{
		setName(name);
		setValue(value);
		setDefaultValue(defaultValue);
		setDescription(description);
		setAttributeName(attributeName);
		setOptions(options);
	}
	
	public int getValue()
	{
		return ((Integer)getValueObject()).intValue();
	}
	
	public void setValue(int value)
	{
		setValueObject(new Integer(value));
	}
	
	public void setValue(String value)
	{
		for (int i=0; i<options.length; i++)
		{
			if (((UIEnumerationItem)options[i]).getAttributeValue().equals(value))
			{
				setValue(i);
			}
		}
	}
	
	public void setValueFromString(String newValue)
	{
		setValue(newValue);
	}
	
	public String getValueAsString()
	{
		return options[getValue()].getName();
	}
	
	public String getDefaultValueAsString()
	{
		return options[getDefaultValue()].getName();
	}
	
	public int getDefaultValue()
	{
		return ((Integer)getDefaultValueObject()).intValue();
	}
	
	public void setDefaultValue(int value)
	{
		setDefaultValueObject(new Integer(value));
	}

	public UIEnumerationItem [] getOptions()
	{
		return options;
	}
	
	public int getOptionIndex(String attributeName)
	{
		for (int i=0; i<getOptions().length; i++)
			if (getOptions()[i].getAttributeValue().equals(attributeName))
				return i;
		
		return -1;
	}
	
	public void setOptions(UIEnumerationItem [] options)
	{
		this.options = new UIEnumerationItem [options.length];
		for (int i=0; i<options.length; i++)
		{
			this.options[i] = (UIEnumerationItem)options[i].clone();
		}
	}
	
	public String [] getOptionStrings()
	{
		String [] optionStrings = new String[options.length];
		for (int i=0; i<options.length; i++)
		{
			optionStrings[i] = options[i].getName();
		}
		return optionStrings;
	}
	
	public void persistTo(Element element)
	{
		if (!getTransient())
			element.setAttribute(getAttributeName(), options[getValue()].getAttributeValue());
	}

	public void retrieveFrom(Element element)
	{
		if (!getTransient())
		{
			String key = DocumentHelper.getDomAttribute(element, getAttributeName(), options[getDefaultValue()].getAttributeValue());
			
			for (int i=0; i<options.length; i++)
			{
				if (key.equals(options[i].getAttributeValue()))
				{
					setValue(i);
					break;
				}
			}
		}
	}
	
	public UIEnumerationProperty clone()
	{
		UIEnumerationProperty clone = new UIEnumerationProperty(getName(), getValue(), getDefaultValue(), getDescription(), getAttributeName(), getOptions());
		cloneGenericProperties(clone);
		return clone;
	}
	
	public String getTypeDescription()
	{
		return "Multiple-Choice";
	}

}