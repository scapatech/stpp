package com.scapatech.controller.testeditmodel.testcomponent.execute;

import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMMark extends TEMPairedMarker
{
	public TEMMark(TEMElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		super(parent);
		setDomElement(element);
	}
	
	public String getDomNodeName()
	{
		return DOM_MARK_NAME;
	}
}