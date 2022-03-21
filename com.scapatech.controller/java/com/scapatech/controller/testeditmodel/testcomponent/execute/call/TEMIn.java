package com.scapatech.controller.testeditmodel.testcomponent.execute.call;

import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMIn extends TEMIntent
{
	int presentationIntent = TEMData.IN;	// This is most definitely an 'In' Intent, however, we may wish to present it as an 'Out' in the UI 
	boolean isPassword = false;
	
	public TEMIn(TEMElement parent)
	{
		this(parent, TEMData.IN, false);
	}
	
	public TEMIn(TEMElement parent, int presentationIntent, boolean isPassword)
	{
		super(parent);
		this.presentationIntent = presentationIntent;
		this.isPassword = isPassword;
	}

	public TEMIn(TEMElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		this(parent, element, TEMData.IN);
	}
	
	public TEMIn(TEMElement parent, Element element, int presentationIntent) throws DocumentHelperException, TEMInvalidTestException
	{
		super(parent);
		this.presentationIntent = presentationIntent;
		setDomElement(element);
	}
	
	public int getPresentationIntent()
	{
		return presentationIntent;
	}
	
	public boolean getIsPassword()
	{
		return isPassword;
	}
	
	public String getDomNodeName()
	{
		return DOM_IN_NAME;
	}
	
	public String getDescription()
	{
		return TEMData.getIntentDescription(presentationIntent);
	}
}
