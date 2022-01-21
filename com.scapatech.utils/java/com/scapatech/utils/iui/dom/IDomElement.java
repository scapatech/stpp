package com.scapatech.utils.iui.dom;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

public interface IDomElement
{
	public void setDomElement(Element element) throws Exception;
	
	public Element getDomElement(Document document) throws Exception;
	
	public Element getDomElement() throws Exception;
	
	public String getDomNodeName();
}