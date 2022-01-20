package com.scapatech.controller.testeditmodel.testcase.distribution.hosts;

import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCaseElement;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMInstanceHost extends TEMHost
{
	public TEMInstanceHost(TEMTestCaseElement parent)
	{
		super(parent);
	}
	
	public TEMInstanceHost(TEMTestCaseElement parent, String name) throws TEMInvalidTestException
	{
		super(parent, name);
	}
	
	public TEMInstanceHost(TEMTestCaseElement parent, String name, int protocol, int port) throws TEMInvalidTestException
	{
		super(parent, name, protocol, port);
	}
	
	public TEMInstanceHost(TEMTestCaseElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		super(parent, element);
	}
	
	public TEMInstanceHost(TEMTestCaseElement parent, com.scapatech.controller.testruntimemodel.Host host) throws TEMInvalidTestException
	{
		super(parent, host);
	}

	public String getRole()
	{
		return (((TEMHosts)parent).getAllHosts().size() == 1) ? DUAL_ROLE : ENGINE_CONTROL_ROLE;
	}
	
	public void setName(String name) throws TEMInvalidTestException
	{
		validateProperty("Name", name);

		String oldName = this.name;
		
		this.name = name;
		
		if (((TEMHosts)parent).getAllHosts().size() == 1)
		{
			try
			{
				getDistribution().getClusters().renameHost(oldName, name);
			}
			catch (NullPointerException e){}
		}
	}
	
	public void setPort(int port) throws TEMInvalidTestException
	{
		if (port < 0) port = 0; 
		
		String oldName = getNamePortString();
		this.port = port;
		try
		{
			getDistribution().getClusters().renameHost(oldName, getNamePortString());
		}
		catch (NullPointerException e){}
	}
}
