package com.scapatech.utils.iui.properties;

import java.util.ArrayList;
import java.util.List;


public class UIListProperty extends UITextProperty
{
	public static final String delimiter = "ITSA_LIST_DELIM";
	
	public UIListProperty(String name, String value, String defaultValue, String description, String attributeName)
	{
		super(name, value, defaultValue, description, attributeName);
	}
	
	public UIListProperty clone()
	{
		UIListProperty clone = new UIListProperty(getName(), getValue(), getDefaultValue(), getDescription(), getAttributeName());
		cloneGenericProperties(clone);
		clone.setSecure(isSecure());
		return clone;
	}
	
	public List getListItems()
	{
		List items = new ArrayList();
		
		String [] itemStrings = getValue().indexOf(delimiter) >= 0 ? getValue().split(delimiter) : new String[]{getValue()};
		
		for (int i=0; i<itemStrings.length; i++)
		{
			items.add(new UIListItem(this, itemStrings[i], i));
		}
		
		return items;
	}
	
	public String getAlteredValue(int index, String newValue)
	{
		String result = getValue();
		
		try
		{
			String [] itemStrings = getValue().indexOf(delimiter) >= 0 ? getValue().split(delimiter) : new String[0];
			
			itemStrings[index] = newValue;
		
			result = "";
			
			for (int i=0; i<itemStrings.length; i++)
				result += (i!=0) ? delimiter + itemStrings[i] : itemStrings[i];
		}
		catch (Exception e){}
		
		return result;
	}
	
	public String getTypeDescription()
	{
		return "List (" + super.getTypeDescription() + ")";
	}

}