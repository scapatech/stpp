package com.scapatech.utils.iui.properties;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.utils.HexData;
import com.scapatech.utils.document.DocumentHelper;

public class UIDocumentProperty extends UIProperty
{
	DocumentHelper documentHelper = new DocumentHelper();
	
	public UIDocumentProperty(String name, Document value, Document defaultValue, String description, String attributeName)
	{
		setName(name);
		setValue(value);
		setDefaultValue(defaultValue);
		setDescription(description);
		setAttributeName(attributeName);
	}
	
	public Document getValue()
	{
		return (Document)getValueObject();
	}
	
	public void setValue(Document value)
	{
		setValueObject(value);
	}
	
	public void setValueFromString(String newValue)
	{
		try
		{
			setValue(documentHelper.fetchDocumentFromXMLContainer(newValue, false));
		}
		catch (Exception e)
		{
			//TODO logging
		}
	}
	
	public String getValueAsString()
	{
		try
		{
			return documentHelper.convertDocumentToStringNoDTD(getValue());	
		}
		catch (Exception e)
		{
			//TODO logging
			return "";
		}
	}
	
	public String getDefaultValueAsString()
	{
		try
		{
			return documentHelper.convertDocumentToStringNoDTD(getDefaultValue());	
		}
		catch (Exception e)
		{
			//TODO logging
			return "";
		}
	}

	public Document getDefaultValue()
	{
		return (Document)getDefaultValueObject();
	}
	
	public void setDefaultValue(Document value)
	{
		setDefaultValueObject(value);
	}
	
	public void persistTo(Element element)
	{
		if (!getTransient())
		{
			try
			{
				element.setAttribute(getAttributeName(), "");
				
				if (getValue() != null)
				{
					String xmlstring = documentHelper.convertDocumentToStringNoDTD(getValue());
					String hexstring = HexData.stringToHexString(xmlstring);
					element.setAttribute(getAttributeName(), hexstring);
				}
			}
			catch (Exception e)
			{
				//TODO logging
			}
		}
	}
	
	public void retrieveFrom(Element element)
	{
		if (!getTransient())
		{
			String xmlstring = HexData.hexStringToString(element.getAttribute(getAttributeName()));
			try
			{
				if (xmlstring.length() > 0)
					setValue(documentHelper.fetchDocumentFromXMLContainer(xmlstring, false));
			}
			catch (Exception e)
			{
				//TODO logging
			}
		}
	}
	
	public UIDocumentProperty clone()
	{
		UIDocumentProperty clone = new UIDocumentProperty(getName(), getValue(), getDefaultValue(), getDescription(), getAttributeName());
		cloneGenericProperties(clone);
		return clone;
	}
	
	public String getTypeDescription()
	{
		return "XML Document";
	}

}