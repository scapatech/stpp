package com.scapatech.controller.testeditmodel.testcase;

import java.util.ArrayList;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMTestCasesContainerTest extends TEMTestCaseElement
{
	protected ArrayList<TEMTestCase> macros = new ArrayList<TEMTestCase>();
	
	protected String name;
	protected String description;
	
	public ArrayList<TEMTestCase> getMacros() 
	{
		return macros;
	}
		
	public Element getDomElement(Document document) throws DocumentHelperException
	{
		Element element = document.createElement(getDomNodeName());
		
		element.setAttribute("name", name);
		element.setAttribute("description", description);
		
		for (int i=0; i<macros.size(); i++)
			element.appendChild(((TEMTestCase)macros.get(i)).getDomElement(document));
		
		return element;
	}
	
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		/*
		setName(element.getAttribute("name"));
		setDescription(element.getAttribute("description"));
		
		NodeList macroNodes = element.getElementsByTagName("macro");

		for (int i=0; i<macroNodes.getLength(); i++)
			macros.add(new TestCase(this, (Element)macroNodes.item(i)));
		*/		
	}

	
	public String getDomNodeName()
	{
		return DOM_TEST_NAME;
	}	

	public String toString()
	{
		return name;
	}
	
	public boolean hasChildren()
	{
		return macros.size() > 0;
	}
	
	public Object [] getChildren()
	{
		return macros.toArray();
	}
	
	public TEMTestCasesContainerTest getTest()
	{
		return this;
	}

	public String getName()
	{
		return name;
	}
	
	public void setName(String name)
	{
		this.name = name;
	}

	public String getDescription()
	{
		return description;
	}
	
	public void setDescription(String description)
	{
		this.description = description;
	}
	
	public void clear()
	{
		macros.clear();
	}
	
	public boolean isMacroNameUsed(String macroName, TEMTestCase exempt)
	{
		for (int i=0; i<macros.size(); i++)
		{
			if (macros.get(i) != exempt)
			{
				if (((TEMTestCase)macros.get(i)).getName().equals(macroName)) return true;
			}
		}
		return false;
	}
	
	public void addMacro(TEMTestCase macro)
	{
		macros.add(macro);
	}
		
	public String getUniqueMacroName(String name)
	{
		while (isMacroNameUsed(name, null)) 
			name = UNIQUENESS_PREFIX + name;
		return name;
	}
	
	public void paste(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		throw new TEMInvalidTestException(getInvalidContainmentMessage(element));
	}

	public TEMTestCase getMacro(String name)
	{
		for (int i=0; i<macros.size(); i++)
			if (((TEMTestCase)macros.get(i)).getName().equals(name))
				return (TEMTestCase)macros.get(i); 

		return null;
	}
}
