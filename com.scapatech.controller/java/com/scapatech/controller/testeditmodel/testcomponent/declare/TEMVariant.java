package com.scapatech.controller.testeditmodel.testcomponent.declare;

import java.util.ArrayList;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMVariant extends TEMParameterChild
{
	int index;
	
	public TEMVariant(TEMElement parent)
	{
		super(parent);
	}
	
	public TEMVariant(TEMElement parent, String value) throws TEMInvalidTestException
	{
		this(parent);
		setValue(value);
	}
	
	public TEMVariant(TEMElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		this(parent);
		setDomElement(element);
	}
	
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{	
		setValue(getDomNodeValue(element, ""));
	}
	
	public Element getDomElement(Document document) throws DocumentHelperException
	{
		Element element = document.createElement(getDomNodeName());
		
		element.appendChild(document.createTextNode(value));		

		return element;
	}
	
	public String getDomNodeName()
	{
		return DOM_VARIANT_NAME;
	}	
	
	public void setIndex(int index)
	{
		this.index = index;
	}
	
	public int getIndex()
	{
		return index;
	}
	
	public void getUniqueValues(ArrayList uniqueValues)
	{
		if (!uniqueValues.contains(getValue()))
			uniqueValues.add(getValue());
	}
}