package com.scapatech.ui.iui.model.adapter;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.utils.document.DocumentHelper;

public class ReferenceableAdapter extends ChoreographableModelElementExtensibilityAdapter
{
	int hash;
	
	public ReferenceableAdapter(ChoreographableModelElement choreographable)
	{
		super(choreographable);
	}
	
	public int getHashCode()
	{
		return hash;
	}
	
	public void setDomElement(Element element) throws Exception
	{
		super.setDomElement(element);
		
		hash = DocumentHelper.getDomNumericAttribute(element, "hash", 0);
	}
	
	public Element getDomElement(Document document) throws Exception
	{
		Element element = super.getDomElement(document);
		
		element.setAttribute("hash", "" + hashCode());
		
		return element;
	}
	
	public String getDomNodeName()
	{
		return DomNodeNames.REFERENCEABLE_DOM_NODE_NAME;
	}
	
	public Element getReferenceDomElement(Document document)
	{
		Element element = document.createElement(choreographable.getDomNodeName());
		element.setAttribute("hash", "" + hashCode());

		return element;
	}
	
	public boolean references(Element element)
	{
		return element.getNodeName().equals(choreographable.getDomNodeName()) && DocumentHelper.getDomNumericAttribute(element, "hash", 0) == getHashCode();
	}
}