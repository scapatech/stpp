package com.scapatech.utils.iui.properties;

import org.eclipse.swt.graphics.RGB;
import org.w3c.dom.Element;

import com.scapatech.utils.document.DocumentHelper;

public class UIRGBProperty extends UIProperty
{
	public UIRGBProperty(String name, RGB value, String description)
	{
		setName(name);
		setValue(value);
		setDescription(description);
	}
	
	public UIRGBProperty(String name, RGB value, RGB defaultValue, String description, String attributeName)
	{
		setName(name);
		setValue(value);
		setDefaultValue(defaultValue);
		setDescription(description);
		setAttributeName(attributeName);
	}

	public RGB getValue()
	{
		return (RGB)getValueObject();
	}
	
	public void setValue(RGB value)
	{
		setValueObject(value);
	}
	
	public void setValueFromString(String newValue)
	{
		setValue(string2RGB(newValue));
	}
	
	public String getValueAsString()
	{
		return rgb2String(getValue());
	}
	
	public String getDefaultValueAsString()
	{
		return rgb2String(getDefaultValue());
	}
	
	public RGB getDefaultValue()
	{
		return (RGB)defaultValue;
	}
	
	public void setDefaultValue(RGB value)
	{
		setDefaultValueObject(value);
	}
	
	public void persistTo(Element element)
	{
		if (!getTransient())
			element.setAttribute(getAttributeName(), rgb2String(getValue()));
	}
	
	public void retrieveFrom(Element element)
	{
		if (!getTransient())
			setValue(string2RGB(DocumentHelper.getDomAttribute(element, getAttributeName(), rgb2String(getDefaultValue()))));
	}
	
	public static RGB string2RGB(String string)
	{
		RGB rgb = new RGB(0, 0, 0);
		
		if (string != null)
		{
			if (string.length() == 9)
			{
				try
				{
					rgb.red = (Integer.parseInt(string.substring(0,3)));
					rgb.green = (Integer.parseInt(string.substring(3,6)));
					rgb.blue = (Integer.parseInt(string.substring(6)));
				}
				catch (Exception e){}
			}
			else if (string.length() == 6)
			{
				try
				{
					rgb.red = (Integer.parseInt(string.substring(0,2), 16));
					rgb.green = (Integer.parseInt(string.substring(2,4), 16));
					rgb.blue = (Integer.parseInt(string.substring(4), 16));
				}
				catch (Exception e){}
			}
		}

		return rgb;
	}
	
	public static String rgb2String(RGB rgb)
	{
		return pad("" + rgb.red) + pad("" + rgb.green) + pad("" + rgb.blue);
	}
	
	private static String pad(String s)
	{
		while (s.length() < 3)
			s = "0" + s;
		return s;
	}
	
	public UIRGBProperty clone()
	{
		UIRGBProperty clone = new UIRGBProperty(getName(), getValue(), getDefaultValue(), getDescription(), getAttributeName());
		cloneGenericProperties(clone);
		return clone;
	}
	
	public String getTypeDescription()
	{
		return "Colour";
	}

}