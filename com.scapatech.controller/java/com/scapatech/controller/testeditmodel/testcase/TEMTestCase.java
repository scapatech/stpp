package com.scapatech.controller.testeditmodel.testcase;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.distribution.TEMDistribution;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHosts;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMTestCase extends TEMTestCaseElement
{
	protected String name = "";
	protected String description = "";
	
	protected TEMDistribution distribution;
	
	public TEMTestCase(TEMTestCaseElement parent) throws TEMInvalidTestException
	{
		super(parent);
		
		distribution = new TEMDistribution(this);
	}
	
	public TEMTestCase(TEMTestCaseElement parent, String name) throws TEMInvalidTestException
	{
		super(parent);
	
		setName(name);
		
		distribution = new TEMDistribution(this);
	}
	
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		setName(element.getAttribute("name"));
		
		NodeList distribNodeList = element.getElementsByTagName(DOM_DISTRIBUTION_NAME);
		NodeList hostsNodeList = element.getElementsByTagName(DOM_HOSTS_NAME);
		
		// Engine Distribution
		if (distribNodeList.getLength() > 0)
			distribution = new TEMDistribution(this, (Element)distribNodeList.item(0));
		else
		{
			// This branch handles the situation where a testsuite created with Thistle M1
			// would have contained a 'Hosts' element directly under the 'Macro' element
			distribution = new TEMDistribution(this);

			if (hostsNodeList.getLength() > 0)
				distribution.setHosts(new TEMHosts(distribution, (Element)hostsNodeList.item(0)));
		}
	}
	
	public Element getDomElement(Document document) throws DocumentHelperException
	{
		Element element = document.createElement(getDomNodeName());
		
		element.setAttribute("name", name);
		
		element.appendChild(distribution.getDomElement(element.getOwnerDocument()));

		return element;
	}
	
	public String getDomNodeName()
	{
		return DOM_MACRO_NAME;
	}
	
	public String getName()
	{
		return name;
	}
	
	public String getDescription()
	{
		return description;
	}

	public TEMTestCase getMacro()
	{
		return this;
	}
	
	public void setName(String name) throws TEMInvalidTestException
	{
		validateProperty("Name", name);
		
		if (getTest().isMacroNameUsed(name, this))
			throw new TEMInvalidTestException(getNameUsedMessage(name));
		
		this.name = name;
	}
	
	public void setDescription(String description)
	{
		if (description == null)
			this.description = "";
		else 
			this.description = description;
	}
	
	public void clear()
	{
		distribution.clear();
	}
	
	public TEMDistribution getDistribution()
	{
		return distribution;
	}
	
	/*
	public Alerts getAlerts()
	{
		return alerts;
	}
	*/

	public boolean hasChildren()
	{
		return true;
	}
	
	public Object [] getChildren()
	{
		return new Object[]{distribution};
	}
	
	public void paste(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		throw new TEMInvalidTestException(getInvalidContainmentMessage(element));
	}
	
	public boolean isMacroNameUsed(String macroName, TEMTestCase exempt)
	{
		for (int i=0; i<((TEMTestCasesContainerTest)parent).macros.size(); i++)
			if (((TEMTestCasesContainerTest)parent).macros.get(i) != exempt)
				if (((TEMTestCase)((TEMTestCasesContainerTest)parent).macros.get(i)).getName().equals(macroName))
					return true;

		return false;
	}
	
	public String getUniqueMacroName(String name)
	{
		while (isMacroNameUsed(name, null))
			name = UNIQUENESS_PREFIX + name;
		
		return name;
	}
	
	public void clusterRemoved(String clusterName)
	{
		// Do nothing
	}
}
