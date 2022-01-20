package com.scapatech.controller.testeditmodel.testcomponent.execute.call;

import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMOut extends TEMIntent
{
	public TEMOut(TEMElement parent)
	{
		super(parent);
	}

	public TEMOut(TEMElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		super(parent);
		setDomElement(element);
	}
	
	public String getDescription()
	{
		return TEMData.getIntentDescription(TEMData.OUT);
	}
	
	public String getDomNodeName()
	{
		return DOM_OUT_NAME;
	}	
}