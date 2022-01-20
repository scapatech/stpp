package com.scapatech.controller.testeditmodel.testcase.distribution.hosts;

import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCaseElement;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMMachineHost extends TEMHost
{
	public TEMMachineHost(TEMTestCaseElement parent)
	{
		super(parent);
	}
	
	public TEMMachineHost(TEMTestCaseElement parent, String name) throws TEMInvalidTestException
	{
		super(parent, name);
	}
	
	public TEMMachineHost(TEMTestCaseElement parent, String name, int protocol, int port) throws TEMInvalidTestException
	{
		super(parent, name, protocol, port);
	}
	
	public TEMMachineHost(TEMTestCaseElement parent, String name, int port) throws TEMInvalidTestException
	{
		super(parent, name, port);
	}

	public TEMMachineHost(TEMTestCaseElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		super(parent, element);
	}
	
	public TEMMachineHost(TEMTestCaseElement parent, com.scapatech.controller.testruntimemodel.Host host) throws TEMInvalidTestException
	{
		super(parent, host);
	}
}
