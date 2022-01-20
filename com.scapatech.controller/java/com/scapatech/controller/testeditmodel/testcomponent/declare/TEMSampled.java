package com.scapatech.controller.testeditmodel.testcomponent.declare;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMSampled extends TEMParameterChild
{
	public static final int IN = 0;
	public static final int OUT = 1;

	public static final String IN_DESC = "in";
	public static final String OUT_DESC = "out";

	public static final String [] intentDescriptions = new String[]{IN_DESC, OUT_DESC};
	public static final String [] intentXMLIntentAttributes = new String[]{"in", "out"};
	
	int intent;
	
	public TEMSampled(TEMElement parent)
	{
		super(parent);
	}
	
	public TEMSampled(TEMElement parent, String value) throws TEMInvalidTestException
	{
		this(parent);
		setValue(value);
	}
	
	public TEMSampled(TEMElement parent, String value, int intent) throws TEMInvalidTestException
	{
		this(parent);
		setValue(value);
		setIntent(intent);
	}
	
	public TEMSampled(TEMElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		this(parent);
		setDomElement(element);
	}
	
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		setIntent(getDomCodedAttribute(element, "intent", intentXMLIntentAttributes, IN));
		setValue(getDomNodeValue(element, ""));
	}
	
	public Element getDomElement(Document document) throws DocumentHelperException
	{
		Element element = document.createElement(getDomNodeName());
		
		element.appendChild(document.createTextNode(value));
		
		element.setAttribute("intent", intentXMLIntentAttributes[intent]);
		
		return element;
	}
	
	public String getDomNodeName()
	{
		return DOM_SAMPLED_NAME;
	}	
	
	public void setIntent(int intent) throws TEMInvalidTestException
	{
		this.intent = intent;
	}
	
	public int getIntent()
	{
		return intent;
	}
}
