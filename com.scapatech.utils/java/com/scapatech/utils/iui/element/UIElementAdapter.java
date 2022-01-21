package com.scapatech.utils.iui.element;

import java.util.ArrayList;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.iui.properties.IUIProperty;

public abstract class UIElementAdapter implements IUIElement
{
	protected static final DocumentHelper documentHelper = new DocumentHelper();
	
	protected ArrayList<IUIProperty> properties = new ArrayList<IUIProperty>();
	
	public ArrayList<IUIProperty> getUIProperties()
	{
		return properties;
	}
	
	public IUIProperty getUIProperty(int i)
	{
		return properties.get(i);
	}
	
	public IUIProperty getUIProperty(String id)
	{
		for (int i=0; i<properties.size(); i++)
		{
			if (getUIProperty(i).getAttributeName().equals(id))
				return getUIProperty(i);
		}
		return null;
	}
	
	protected void refreshProperty(IUIProperty property)
	{
		IUIProperty existing = getUIProperty(property.getAttributeName()); 
		if (existing != null)
		{
			properties.set(properties.indexOf(existing), property);
		}
		else
		{
			properties.add(property);
		}
	}

	public void setDomElement(Element element) throws Exception
	{
		for (int i=0; i<properties.size(); i++)
		{
			getUIProperty(i).retrieveFrom(element);
		}
	}
	
	public Element getDomElement(Document document) throws Exception
	{
		Element element = document.createElement(getDomNodeName());
		
		for (int i=0; i<properties.size(); i++)
		{
			getUIProperty(i).persistTo(element);
		}
		
		return element;
	}
	
	public Element getDomElement() throws Exception
	{
		Document document = documentHelper.blankDocumentNoDTD(getDomNodeName());
		Element element = getDomElement(document);
		document.replaceChild(element, document.getDocumentElement());
		
		return element;
	}
	
	public void cloneProperties(IUIElement iuielement)
	{
		properties.clear();
		
		for (int i=0; i<iuielement.getUIProperties().size(); i++)
		{
			properties.add(iuielement.getUIProperty(i).clone());
		}
	}
	
	public String getDomNodeName()
	{
		return getClass().getName();
	}
}