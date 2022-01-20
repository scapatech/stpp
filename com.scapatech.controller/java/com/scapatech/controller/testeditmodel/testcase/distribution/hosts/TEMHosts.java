package com.scapatech.controller.testeditmodel.testcase.distribution.hosts;

import java.util.ArrayList;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCaseElement;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMHostName;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMHosts extends TEMTestCaseElement
{
	boolean multiThreaded = true;
	ArrayList<TEMHost> allHosts = new ArrayList<TEMHost>();
	
	public TEMHosts(TEMTestCaseElement parent) throws TEMInvalidTestException
	{
		super(parent);
		allHosts.add(new TEMInstanceHost(this));
	}
	
	public TEMHosts(TEMTestCaseElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		this(parent);
		setDomElement(element);
	}
	
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		multiThreaded = getDomBooleanAttribute(element, "multiThreaded", multiThreaded);
		
		NodeList machineNodes = element.getElementsByTagName(DOM_HOST_NAME);
		int machinesCount = machineNodes.getLength();
		for (int i=0; i<machinesCount; i++)
		{
			if (i==0)
				allHosts.set(i, new TEMInstanceHost(this, (Element)machineNodes.item(i)));
			else
				allHosts.add(new TEMMachineHost(this, (Element)machineNodes.item(i)));
		}
	}
	
	public Element getDomElement(Document document) throws DocumentHelperException
	{
		Element element = document.createElement(getDomNodeName());
		
		element.setAttribute("multiThreaded", multiThreaded ? "yes" : "no");
		
		for (int i=0; i<allHosts.size(); i++)
		{
			element.appendChild(((TEMHost)allHosts.get(i)).getDomElement(document));
		}

		return element;
	}
	
	public Element getValidationDomElement(Document document, TEMHost onlyHost) throws DocumentHelperException
	{
		Element element = document.createElement(getDomNodeName());
		
		for (int i=0; i<allHosts.size(); i++)
		{
			TEMHost h = (TEMHost)allHosts.get(i);
			
			if (i == 0 || onlyHost == null || onlyHost == h)
				element.appendChild(h.getValidationDomElement(document));
		}

		return element;
	}
	
	public boolean setValidationDomElement(Element distribution, TEMHost onlyHost)
	{
		boolean changed = false;
		
		Element hostsNode = (Element)distribution.getFirstChild();
		
		NodeList hosts = hostsNode.getElementsByTagName("host");
		int hostsCount = hosts.getLength();
		
		for (int i=0; i<hostsCount; i++)
		{
			Element host = (Element)hosts.item(i);
			
			String name = host.getAttribute("name");
			int port = DocumentHelper.getDomNumericAttribute(host, "port", 10000);
			
			TEMHost h = i==0 ? getInstanceHost() : getMachineHost(name, port);
			
			if (i==0 || onlyHost == null || onlyHost == h)
			{
				boolean tested = DocumentHelper.getDomBooleanAttribute(host, "tested", h.tested);
				boolean connected = DocumentHelper.getDomBooleanAttribute(host, "connected", h.connected);
				String msg = host.getAttribute("msg");
				
				if (!changed)
					changed = tested != h.tested;
				
				if (!changed)
					changed = connected != h.connected;
				
				try
				{
					if (!changed)
						changed = !msg.equals(h.connectionErrorMsg);
				}
				catch (Exception e)
				{
					changed = true;
				}
				
				h.tested = tested;
				h.connected = connected;
				h.connectionErrorMsg = msg;
			}
		}
		
		return changed;
	}
	
	/*
	public String getReadableValidationReport(Element report)
	{
		StringBuffer result = new StringBuffer();
		
		Element hostsNode = (Element)report.getFirstChild();
		
		NodeList hosts = hostsNode.getElementsByTagName("host");
		
		for (int i=0; i<hosts.getLength(); i++)
		{
			Element host = (Element)hosts.item(i);
			
			String name = host.getAttribute("name");
			int port = DocumentHelper.getDomNumericAttribute(host, "port", 10000);
			
			Host h = i==0 ? getInstanceHost() : getMachineHost(name, port);
			
			boolean connected = DocumentHelper.getDomBooleanAttribute(host, "connected", h.connected);
			String msg = host.getAttribute("msg");
			
			if (!connected)
			{
				String userMsg = null;
				
				try
				{
					int errorCode = Integer.parseInt(msg);
					
					if (errorCode == 0)
						userMsg = "Error Code = 0";
					else if (errorCode > 0)
						userMsg = Utilities.getWindowsErrorMessage(errorCode).trim();
					else
						userMsg = DistributionPoller.getMessage(errorCode).trim();
				}
				catch (Exception e)
				{
					userMsg = msg;
				}

				result.append((result.length() == 0 ? "" : "\n") + h.getName() + ":" + h.getPort() + " - " + userMsg);
				
				if (i==0)
					break;
			}
		}
		
		if (result.length() == 0)
			return null;
		else
		{
			result.insert(0, "The following Scapa Client hosts are not available...\n\n");
			return result.toString();
		}
	}
	*/
	
	public void resetAllHosts(boolean tested, boolean connected, String msg)
	{
		for (int i=0; i<allHosts.size(); i++)
		{
			TEMHost h = allHosts.get(i);
			
			h.tested = tested;
			h.connected = connected;
			h.connectionErrorMsg = msg;
		}
	}
	
	public void resetAllMachineHosts(boolean tested, boolean connected, String msg)
	{
		for (int i=1; i<allHosts.size(); i++)
		{
			TEMHost h = allHosts.get(i);
			
			h.tested = tested;
			h.connected = connected;
			h.connectionErrorMsg = msg;
		}
	}

	public String getDomNodeName()
	{
		return DOM_HOSTS_NAME;
	}
	
	public void clear()
	{
		while (allHosts.size() > 1) allHosts.remove(allHosts.size() - 1);
	}
	
	public boolean isMultiThreaded()
	{
		return multiThreaded;
	}
		
	public void setMultiThreaded(boolean multiThreaded)
	{
		this.multiThreaded = multiThreaded;
	}

	public void addHost(TEMHost host) throws TEMInvalidTestException
	{
		allHosts.add(host);
		
		getDistribution().getClusters().reset();
	}
	
	public void insertHost(TEMHost newHost, TEMHost beforeHost) throws TEMInvalidTestException
	{
		allHosts.add(allHosts.indexOf(beforeHost), newHost);
		
		getDistribution().getClusters().reset();
	}
	
	public void removeChild(TEMElement child)
	{
		allHosts.remove(child);
		
		try
		{
			getDistribution().getClusters().reset();
		}
		catch (TEMInvalidTestException e){}
	}
	
	public ArrayList<TEMHost> getAllHosts()
	{
		return allHosts;
	}
	
	public TEMHosts getHosts()
	{
		return this;
	}

	public TEMHost getHost(String name, int port)
	{
		for (int i=0; i<allHosts.size(); i++)
			if (allHosts.get(i).getName().equals(name) && allHosts.get(i).getPort() == port)
				return allHosts.get(i);

		return null;
	}
	
	public TEMHost getInstanceHost()
	{
		return (TEMHost)allHosts.get(0);
	}
	
	public TEMHost getMachineHost(String name, int port)
	{
		for (int i=1; i<allHosts.size(); i++)
		{
			if (((TEMHost)allHosts.get(i)).getName().equals(name) && ((TEMHost)allHosts.get(i)).getPort() == port)
				return (TEMHost)allHosts.get(i);
		}
		return null;
	}

	public TEMHost getHost(TEMHostName hostName)
	{
		return getHost(TEMHost.getHostFromValue(hostName.getName()), TEMHost.getPortFromValue(hostName.getName()));
	}

	public ArrayList<TEMHost> getMachineHosts()
	{
		if (allHosts.size() == 1)
		{
			return allHosts;
		}
		else
		{
			ArrayList<TEMHost> machineHosts = new ArrayList<TEMHost>();
			for (int i=1; i<allHosts.size(); i++)
			{
				machineHosts.add(allHosts.get(i));
			}
			return machineHosts;
		}
	}
	
	public TEMHost getFirstMachineHost()
	{
		return getMachineHosts().get(0);
	}
	
	public boolean isMachineHost(String hostname, int port)
	{
		return getMachineHosts().indexOf(getHost(hostname, port)) != -1;
	}
	
	public boolean hasChildren()
	{
		return (allHosts.size() > 0);
	}
	
	public Object [] getChildren()
	{
		return allHosts.toArray();
	}
	
	public boolean isHostNameUsed(String name, int port, TEMHost excluded)
	{
		for (int i=1; i<allHosts.size(); i++)
			if (name.equals(((TEMHost)allHosts.get(i)).getName()) && port == ((TEMHost)allHosts.get(i)).getPort())
				return true;

		return false;
	}
	
	/*
	public void paste(Element element) throws DocumentHelperException, InvalidTestSuiteException
	{
		TestEditorPlugin.DBG.info("Attemping to paste into Sequence element");
		if (element.getNodeName().equals(DOM_ACTION_NAME))
		{	  
			boolean found = false;
			ArrayList states = this.getConfiguration().states;
			TestCaseState state;

			for (int i=0;i < states.size();i++)
			{
				state = (TestCaseState)states.get(i);
				if (state.getName().equals(element.getAttribute("testCaseName")))
				{
					found = true;						
					break;
				}	
			}
			
			if (found == false)
				throw new InvalidTestSuiteException(TestEditorPlugin.getString("SEQUENCE_PASTE_ERROR"));
			
			element.setAttribute("name", getSequence().getDomNodeName());
			addAction(new MacroAction(this, element));				
		}
		else
		{
			throw new InvalidTestSuiteException("'Control Sequence' cannot contain '" + element.getNodeName() + "' element");
		}
	}
	*/
}
