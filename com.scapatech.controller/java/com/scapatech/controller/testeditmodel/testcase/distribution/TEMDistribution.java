package com.scapatech.controller.testeditmodel.testcase.distribution;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCaseElement;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMClusters;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHosts;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMDistribution extends TEMTestCaseElement
{
	TEMScapaController scapaController = new TEMScapaController(this);
	TEMHosts hosts = new TEMHosts(this);
	TEMClusters clusters = new TEMClusters(this);
	
	public TEMDistribution(TEMTestCaseElement parent) throws TEMInvalidTestException
	{
		super(parent);
	}
	
	public TEMDistribution(TEMTestCaseElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		super(parent);
		
		setDomElement(element);
	}
	
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		scapaController.setController(element.getAttribute("controller"));
		scapaController.setControllerPort(getDomNumericAttribute(element, "controllerPort", scapaController.getControllerPort()));
		scapaController.setConnectBackPort(getDomNumericAttribute(element, "connectBackPort", scapaController.getConnectBackPort()));
		
		NodeList hostsNodes = element.getElementsByTagName(DOM_HOSTS_NAME);
		if (hostsNodes.getLength() > 0)
		{
			hosts = new TEMHosts(this, (Element)hostsNodes.item(0));
		}
		
		NodeList clustersNodes = element.getElementsByTagName(DOM_CLUSTERS_NAME);
		if (clustersNodes.getLength() > 0)
		{
			clusters = new TEMClusters(this, (Element)clustersNodes.item(0));
		}
	}
	
	public Element getDomElement(Document document) throws DocumentHelperException
	{
		Element element = document.createElement(getDomNodeName());
		
		element.setAttribute("controller", scapaController.getController());
		element.setAttribute("controllerPort", new Integer(scapaController.getControllerPort()).toString());
		element.setAttribute("connectBackPort", new Integer(scapaController.getConnectBackPort()).toString());

		element.appendChild(hosts.getDomElement(document));
		
		element.appendChild(clusters.getDomElement(document));
		
		return element;
	}
	
	public String getDomNodeName()
	{
		return DOM_DISTRIBUTION_NAME;
	}
	
	public TEMDistribution getDistribution()
	{
		return this;
	}
	
	public TEMScapaController getScapaController()
	{
		return scapaController;
	}

	public TEMHosts getHosts()
	{
		return hosts;
	}
	
	public void setHosts(TEMHosts hosts)
	{
		this.hosts = hosts;
	}

	public TEMClusters getClusters()
	{
		return clusters;
	}

	public boolean hasChildren()
	{
		return true;
	}
	
	public Object [] getChildren()
	{
		return new Object[]{scapaController, hosts, clusters};
	}
	
	public void clear()
	{
		hosts.clear();
		clusters.clear();
	}
	
	/*
    public Element validateDistribution(Controller controller) throws ListenerException, EngineException, IOException, DocumentHelperException
    {
        DocumentHelper helper = new DocumentHelper();
        Document doc = helper.blankDocument("validate_distribution");
    
        Element d = getHosts().getValidationDomElement(doc, null);
        doc.getDocumentElement().appendChild(d);
        
        String distributionString = helper.convertDocumentToStringNoDTD(doc);

    	controller.out().writeShort(ScapaControllerInterface.VALIDATE_DISTRIBUTION);
		
		try
		{
			int len = distributionString.length();
			
	      	controller.out().writeInt(len);
			
	      	controller.out().write(distributionString.getBytes(), 0, len);
	      	
	      	controller.out().flush();
	      	
	    	int resultLen = controller.in().readInt();
	    	
	    	if (resultLen > 0)
	    	{
				byte [] resultBytes = new byte[resultLen];
				
				controller.in().readFully(resultBytes, 0, resultLen);
				
				String result = new String(resultBytes);
				
				Document resultDoc = new DocumentHelper().fetchDocumentFromString(result, false);
				
				return resultDoc.getDocumentElement();
	    	}
		}
		catch (Exception e)
		{
			throw new EngineException(e.getMessage());
		}
		
		return null;
    }
    */
}
