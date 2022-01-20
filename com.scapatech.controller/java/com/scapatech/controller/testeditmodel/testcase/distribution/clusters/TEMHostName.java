package com.scapatech.controller.testeditmodel.testcase.distribution.clusters;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCaseElement;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMHostName extends TEMTestCaseElement
{
	String name = "";
	
	public TEMHostName(TEMTestCaseElement parent)
	{
		super(parent);
	}
	
	public TEMHostName(TEMTestCaseElement parent, String name)
	{
		this(parent);
		setName(name);
	}

	public TEMHostName(TEMTestCaseElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		this(parent);
		setDomElement(element);
	}
	
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		setName(getDomNodeValue(element, name));
	}
	
	public Element getDomElement(Document document) throws DocumentHelperException
	{
		Element element = document.createElement(getDomNodeName());
		
		element = setDomNodeValue(element, name);

		return element;
	}
	
	public String getDomNodeName()
	{
		return DOM_HOSTNAME_NAME;
	}	
	
	public String getName()
	{
		return name;
	}
	
	public void setName(String name)
	{
		this.name = name;
	}
}

