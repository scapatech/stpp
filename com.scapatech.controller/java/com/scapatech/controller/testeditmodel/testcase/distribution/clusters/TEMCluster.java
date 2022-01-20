package com.scapatech.controller.testeditmodel.testcase.distribution.clusters;

import java.util.ArrayList;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCaseElement;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHost;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMCluster extends TEMTestCaseElement
{
	protected String name = "";
	
	protected ArrayList hostnames = new ArrayList();
	
	public TEMCluster(TEMTestCaseElement parent) throws TEMInvalidTestException
	{
		super(parent);
	}
	
	public TEMCluster(TEMTestCaseElement parent, String name) throws TEMInvalidTestException
	{
		this(parent);
		setName(name);
	}

	public TEMCluster(TEMTestCaseElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		this(parent);
		setDomElement(element);
	}
	
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		setName(element.getAttribute("name"));
		
		NodeList hostNameNodes = element.getElementsByTagName(DOM_HOSTNAME_NAME);
		int hostsCount = hostNameNodes.getLength();
		
		if (hostsCount > 0)
			hostnames.clear();
		
		for (int i=0; i<hostsCount; i++)
			hostnames.add(new TEMHostName(this, (Element)hostNameNodes.item(i)));
	}
	
	public Element getDomElement(Document document) throws DocumentHelperException
	{
		Element element = document.createElement(getDomNodeName());
		
		element.setAttribute("name", name);
		
		for (int i=0; i<hostnames.size(); i++)
		{
			element.appendChild(((TEMHostName)hostnames.get(i)).getDomElement(document));
		}
		
		return element;
	}
	
	public String getDomNodeName()
	{
		return DOM_CLUSTER_NAME;
	}	
	
	public boolean hasChildren()
	{
		return (hostnames.size() > 0);
	}
	
	public Object [] getChildren()
	{
		return hostnames.toArray();
	}
	
	public void removeChild(TEMElement child)
	{
		if (hostnames.size() > 1)
			hostnames.remove(child);
	}
	
	public void clear()
	{
		hostnames.clear();
	}
	
	public String getName()
	{
		return name;
	}
	
	public void setName(String name) throws TEMInvalidTestException
	{
		if (((TEMClusters)parent).isClusterNameUsed(name, this))
			throw new TEMInvalidTestException(getNameUsedMessage(name));
		
		this.name = name;
	}
	
	public ArrayList getHostNames()
	{
		return hostnames;
	}
	
	public void addHostName(TEMHostName hostName)
	{
		hostnames.add(hostName);
	}
	
	public void reset() throws TEMInvalidTestException
	{
		ArrayList removals = new ArrayList();
		
		for (int i=0; i<hostnames.size(); i++)
		{
			String value = ((TEMHostName)hostnames.get(i)).getName();
			
			if (!getDistribution().getHosts().isMachineHost(TEMHost.getHostFromValue(value), TEMHost.getPortFromValue(value)))
				removals.add(hostnames.get(i));
		}
		
		for (int i=0; i<removals.size(); i++)
			hostnames.remove(removals.get(i));
		
		if (hostnames.size() == 0)
			hostnames.add(new TEMHostName(this, getDistribution().getHosts().getFirstMachineHost().getNamePortString()));
	}
	
	public void renameHost(String oldName, String newName)
	{
		for (int i=0; i<hostnames.size(); i++)
			if (((TEMHostName)hostnames.get(i)).getName().equals(oldName))
				((TEMHostName)hostnames.get(i)).setName(newName);
	}
	
	public boolean referencesHost(TEMHostName hostName)
	{
		for (int i=0; i<hostnames.size(); i++)
			if (((TEMHostName)hostnames.get(i)).getName().equals(hostName.getName()))
				return true;

		return false;
	}
	
	public String [] getAlternativeHostNames(TEMHostName hostName)
	{
		try
		{
			ArrayList machineHosts = getDistribution().getHosts().getMachineHosts();
			
			ArrayList altNames = new ArrayList();
			
			for (int i=0; i<machineHosts.size(); i++)
			{
				TEMHost machineHost = (TEMHost)machineHosts.get(i);
				TEMHostName machineHostName = new TEMHostName(null, machineHost.getNamePortString());
				
				if (!(hostName != null && !hostName.getName().equals(machineHostName.getName())))
				{
					altNames.add(machineHostName.getName());
				}
				else
				{
					if (!referencesHost(machineHostName)) altNames.add(machineHostName.getName());
				}
			}
			
			String [] altsArray = new String[altNames.size()];
			for (int i=0; i<altsArray.length; i++) altsArray[i] = (String)altNames.get(i);
				
			return altsArray;
		}
		catch (TEMInvalidTestException e){}

		if (hostName == null) return new String[0];
		return new String[]{hostName.getName()};
	}
	
	public String [] getAlternativeHostNames_old(TEMHostName hostName)
	{
		try
		{
			ArrayList machineHosts = getDistribution().getHosts().getMachineHosts();
			
			ArrayList altNames = new ArrayList();
			
			for (int i=0; i<machineHosts.size(); i++)
			{
				String machineHostName = ((TEMHost)machineHosts.get(i)).getName();
				
				if (!(hostName != null && !hostName.getName().equals(machineHostName)))
				{
					altNames.add(machineHostName);
				}
				else
				{
					//if (!referencesHost(machineHostName)) altNames.add(machineHostName);
				}
			}
			
			String [] altsArray = new String[altNames.size()];
			for (int i=0; i<altsArray.length; i++) altsArray[i] = (String)altNames.get(i);
				
			return altsArray;
		}
		catch (TEMInvalidTestException e)
		{
			if (hostName == null) return new String[0];
			return new String[]{hostName.getName()};
		}
	}

}

