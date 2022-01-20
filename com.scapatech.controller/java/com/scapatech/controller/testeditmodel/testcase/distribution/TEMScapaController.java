package com.scapatech.controller.testeditmodel.testcase.distribution;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCaseElement;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMScapaController extends TEMTestCaseElement
{
	protected String controller = "localhost";
	protected int controllerPort = SCProtocol.SC_DEFAULT_PORT;
	protected int connectBackPort = SCProtocol.SC_DEFAULT_RECONNECTION_PORT;
	
	public transient boolean tested = false;
	public transient String connectionErrorMsg;
	
	public TEMScapaController(TEMTestCaseElement parent)
	{
		super(parent);
	}
	
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException{}

	public Element getDomElement(Document document) throws DocumentHelperException{return null;}

	public String getDomNodeName(){return null;}
	
	public void setController(String controller)
	{
		this.controller = (controller != null && controller.trim().length() > 0) ? controller : "localhost";
	}
	
	public String getController()
	{
		return controller;
	}
	
	public void setControllerPort(int port)
	{
		this.controllerPort = port;
	}
	
	public int getControllerPort()
	{
		return controllerPort;
	}
	
	public void setConnectBackPort(int port)
	{
		this.connectBackPort = port;
	}
	
	public int getConnectBackPort()
	{
		return connectBackPort;
	}
}
