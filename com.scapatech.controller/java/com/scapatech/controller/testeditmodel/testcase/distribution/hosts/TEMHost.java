package com.scapatech.controller.testeditmodel.testcase.distribution.hosts;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCaseElement;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMHost extends TEMTestCaseElement
{
	public static final String ENGINE_CONTROL_ROLE = "Engine Control";
	public static final String AGENT_HOSTING_ROLE = "Agent Hosting";
	public static final String DUAL_ROLE = ENGINE_CONTROL_ROLE + " and " + AGENT_HOSTING_ROLE;
	
	public static final String TCPIP_SOCKETS = "TCP/IP Sockets";
	public static final String NAMED_PIPES = "Named Pipes";
	
	public static final int SOCK = 0;
	public static final int PIPE = 1;
	public static final String [] protocols = new String[]{"sock", "pipe"};
	public static final String [] protocolDescriptions = new String[]{TCPIP_SOCKETS, NAMED_PIPES};
	
	public static final int DEFAULT_PORT = 10000;
	
	protected String name = "localhost";
	protected int protocol = SOCK;
	protected int port = DEFAULT_PORT;
	
	public transient boolean tested = false;
	public transient boolean connected = false;
	public transient String connectionErrorMsg = "";

	public TEMHost(TEMTestCaseElement parent)
	{
		super(parent);
	}
	
	public TEMHost(TEMTestCaseElement parent, String name) throws TEMInvalidTestException
	{
		this(parent);
		setName(name);
	}
	
	public TEMHost(TEMTestCaseElement parent, String name, int protocol, int port) throws TEMInvalidTestException
	{
		this(parent);
	
		this.protocol = protocol;
		this.port = port;
		this.name = name;
		
		setProtocol(protocol);
		setPort(port);
		setName(name);
	}
	
	public TEMHost(TEMTestCaseElement parent, String name, int port) throws TEMInvalidTestException
	{
		this(parent);

		this.port = port;
		this.name = name;
		
		setPort(port);
		setName(name);
	}

	public TEMHost(TEMTestCaseElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		this(parent);
		
		setDomElement(element);
	}
	
	public TEMHost(TEMTestCaseElement parent, com.scapatech.controller.testruntimemodel.Host host) throws TEMInvalidTestException
	{
		this(parent);
		
		setName(host.getName());
		setProtocol((host.getProtocol().equals("sock"))? SOCK : PIPE);
		if (!(host.getPort().equals("") || host.getPort().equals("null")))
		{
			try
			{
				setPort((new Integer(host.getPort())).intValue());
			}
			catch (NumberFormatException e){}
		}
	}

	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		name = element.getAttribute("name");
		protocol = getDomCodedAttribute(element, "protocol", protocols, protocol);
		port = getDomNumericAttribute(element, "port", port);
		
		setName(name);	
		setProtocol(protocol);
		setPort(port);
	}
	
	public Element getDomElement(Document document) throws DocumentHelperException
	{
		Element element = document.createElement(getDomNodeName());
		
		element.setAttribute("name", name);
		element.setAttribute("protocol", protocols[protocol]);
		element.setAttribute("port", (new Integer(port)).toString());
		
		return element;
	}
	
	public Element getValidationDomElement(Document document) throws DocumentHelperException
	{
		Element element = getDomElement(document);
		
		element.setAttribute("connected", String.valueOf(connected));
		
		return element;
	}

	public String getDomNodeName()
	{
		return DOM_HOST_NAME;
	}	
	
	public String getRole()
	{
		return AGENT_HOSTING_ROLE;
	}
	
	public int getProtocol()
	{
		return protocol;
	}

	public int getPort()
	{
		return port;
	}
	
	public void setName(String name) throws TEMInvalidTestException
	{
		validateProperty("Name", name);
		
		if (getHosts().isHostNameUsed(name, getPort(), this))
			throw new TEMInvalidTestException(getNameUsedMessage(name + ":" + getPort()));

		String oldName = getNamePortString();
		this.name = name;
		try
		{
			getDistribution().getClusters().renameHost(oldName, getNamePortString());
		}
		catch (NullPointerException e){}
	}
	
	public String getName()
	{
		return name;
	}

	public void setProtocol(int protocol) throws TEMInvalidTestException
	{
		if (protocol < 0 || protocol >= protocols.length)
			throw new TEMInvalidTestException("Invalid Protocol");

		this.protocol = protocol;
	}
	
	public void setPort(int port) throws TEMInvalidTestException
	{
		if (port < 0) port = 0; 
		
		if (getHosts().isHostNameUsed(getName(), port, this))
			throw new TEMInvalidTestException(getNameUsedMessage(getName() + ":" + getPort()));

		String oldName = getNamePortString();
		this.port = port;
		try
		{
			getDistribution().getClusters().renameHost(oldName, getNamePortString());
		}
		catch (NullPointerException e){}
	}
	
	public static String getHostFromValue(String value)
	{
		try
		{
			return value.substring(0, value.indexOf(':'));
		}
		catch (Exception x)
		{
			return value;
		}
	}

	public static int getPortFromValue(String value)
	{
		try
		{
			return Integer.parseInt(value.substring(value.indexOf(':') + 1));
		}
		catch (Exception x)
		{
			return TEMHost.DEFAULT_PORT;
		}
	}
	
	public String getNamePortString()
	{
		return getName() + (getPort() == TEMHost.DEFAULT_PORT ? "" : (":" + getPort()));
	}
		
	/*
	public void paste(Element element) throws DocumentHelperException, InvalidTestSuiteException
	{		
		if (element.getNodeName().equals(DOM_ACTION_NAME))
		{	  
			boolean found = false;
			ArrayList states = this.getSequence().getConfiguration().states;
			TestCaseState state;

			for (int i=0;i < states.size(); i++)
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
		
			element.setAttribute("name", getDomNodeName());
			getSequence().insertAction(new MacroAction((Sequence)parent, element),this);				
		}
		else
		{
			throw new InvalidTestSuiteException("'Control Sequence' cannot contain '" + element.getNodeName() + "' element");
		}
	}
	*/
}
