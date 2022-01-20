package com.scapatech.controller.testeditmodel.testcomponent.execute;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.utils.document.DocumentHelperException;

public abstract class TEMPairedMarker extends TEMExecuteChild
{
	public static final int START = 0;
	public static final int FINISH = 1;
	public static final String [] types = new String[]{"start", "finish"};
	
	protected String name = "";
	protected int type = START;
	
	public TEMPairedMarker(TEMElement parent)
	{
		super(parent);
	}
	
	public TEMPairedMarker(TEMElement parent, String name, int type) throws TEMInvalidTestException
	{
		this(parent);
		setName(name);
		setType(type);
	}
	
	public TEMPairedMarker(TEMElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		super(parent);
		setDomElement(element);
	}
	
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{ 
		setName(element.getAttribute("name"));
		setType(getDomCodedAttribute(element, "type", types, type));
	}
	
	public Element getDomElement(Document document) throws DocumentHelperException
	{
		Element element = document.createElement(getDomNodeName());		
		
		element.setAttribute("name", name);
		element.setAttribute("type", types[type]);
		
		return element;
	}
	
	public boolean hasChildren()
	{
		return false;
	}
	
	public Object [] getChildren()
	{
		return new Object[0];
	}
	
	public String getName()
	{
		return name;
	}
	
	public int getType()
	{
		return type;
	}

	public void setName(String name) throws TEMInvalidTestException
	{
		if (name != null)
			name = name.trim();

		validateProperty("Name", name);
		
		this.name = name;
	}
	
	public void setType(int type) throws TEMInvalidTestException
	{
		if (type < 0 || type >= types.length)
			throw new TEMInvalidTestException("Invalid " + getClass().getSimpleName() + " mark type (valid values are " + TEMPairedMarker.START + " (start) or " + TEMPairedMarker.FINISH + " (finish)");
		
		this.type = type;
	}
}