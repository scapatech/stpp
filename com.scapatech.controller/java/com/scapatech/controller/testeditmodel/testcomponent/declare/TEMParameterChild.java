package com.scapatech.controller.testeditmodel.testcomponent.declare;

import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearchProperty;
import com.scapatech.controller.testeditmodel.search.TEMSearcher;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.utils.document.DocumentHelperException;

public abstract class TEMParameterChild extends TEMTestComponentElement
{
	protected String value;
	
	public TEMParameterChild(TEMElement parent)
	{
		super(parent);
	}
	
	public void setValue(String value) throws TEMInvalidTestException
	{
		this.value = value;
	}
	
	public String getValue()
	{
		return value;
	}
	
	public void paste(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		if (element.getNodeName().equals(DOM_VARIANT_NAME))
			((TEMParameter)getParent()).insertChild(new TEMVariant((TEMTestComponentElement)getParent(), element), this);
		else if (element.getNodeName().equals(DOM_SAMPLED_NAME))
			((TEMParameter)getParent()).insertChild(new TEMSampled((TEMTestComponentElement)getParent(), element), this);
		else
			throw new TEMInvalidTestException(getInvalidContainmentMessage(element));
	}
	
	public boolean canpaste()
	{
		return true;
	}
	
	public void search(TEMSearcher searcher) throws TEMInvalidTestException
	{
		Object [] searchArray = new Object[]{new TEMSearchProperty(this, "value", getValue())};
		
		searcher.search(searchArray);
	}
	
	public void replace(TEMSearcher searcher, int startIndex, int endIndex) throws TEMInvalidTestException
	{
		try
		{
			this.value = this.value.substring(0,startIndex) + searcher.getReplacement() + this.value.substring(endIndex);
			
			searcher.startingElement = this;
		}
		catch (Exception e)
		{
			throw new TEMInvalidTestException(getReplaceFailMessage(startIndex, endIndex, e));
		}
	}
}