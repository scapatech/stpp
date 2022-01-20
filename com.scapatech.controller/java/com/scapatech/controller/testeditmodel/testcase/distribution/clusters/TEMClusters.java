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

public class TEMClusters extends TEMTestCaseElement
{
	ArrayList<TEMCluster> clusters = new ArrayList<TEMCluster>();
	
	public TEMClusters(TEMTestCaseElement parent) throws TEMInvalidTestException
	{
		super(parent);
		
		clusters.add(new TEMAllHostsCluster(this));
		resetAllHostsCluster();
	}
	
	public TEMClusters(TEMTestCaseElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		this(parent);
		
		setDomElement(element);
	}
	
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		NodeList clusterNodes = element.getElementsByTagName(DOM_CLUSTER_NAME);
		int clustersCount = clusterNodes.getLength();

		for (int i=0; i<clustersCount; i++)
			clusters.add(new TEMCluster(this, (Element)clusterNodes.item(i)));
	}
	
	public Element getDomElement(Document document) throws DocumentHelperException
	{
		Element element = document.createElement(getDomNodeName());
		
		for (int i=1; i<clusters.size(); i++)
			element.appendChild(((TEMCluster)clusters.get(i)).getDomElement(document));

		return element;
	}
	
	public String getDomNodeName()
	{
		return DOM_CLUSTERS_NAME;
	}
	
	public void clear()
	{
		try
		{
			resetAllHostsCluster();
		}
		catch(TEMInvalidTestException e){}
		
		while (clusters.size() > 1)
			clusters.remove(clusters.size() - 1);
	}
		
	public void resetAllHostsCluster() throws TEMInvalidTestException
	{
		((TEMCluster)clusters.get(0)).getHostNames().clear();
		ArrayList<TEMHost> allHosts = getDistribution().getHosts().getMachineHosts();
		for (int i=0; i<allHosts.size(); i++)
			clusters.get(0).addHostName(new TEMHostName(clusters.get(0), allHosts.get(i).getNamePortString()));
	}
	
	public void addCluster(TEMCluster cluster)
	{
		clusters.add(cluster);
	}
	
	public void insertCluster(TEMCluster newCluster, TEMCluster beforeCluster)
	{
		clusters.add(clusters.indexOf(beforeCluster), newCluster);
	}
	
	public void removeChild(TEMElement child)
	{
		clusters.remove(child);
		if (child instanceof TEMCluster)
		{
			try
			{
				getMacro().clusterRemoved(((TEMCluster)child).getName());
			}
			catch (TEMInvalidTestException e){}
		}
	}
	
	public ArrayList<TEMCluster> getClusters()
	{
		return clusters;
	}
	
	public boolean hasChildren()
	{
		return (clusters.size() > 0);
	}
	
	public Object [] getChildren()
	{
		return clusters.toArray();
	}
	
	public boolean isClusterNameUsed(String name, TEMCluster excluded)
	{
		for (int i=0; i<clusters.size(); i++)
			if (name.equals(((TEMCluster)clusters.get(i)).getName())) return true;

		return false;
	}
	
	public void reset() throws TEMInvalidTestException
	{
		resetAllHostsCluster();
		for (int i=0; i<clusters.size(); i++)
			((TEMCluster)clusters.get(i)).reset();
	}
	
	public void renameHost(String oldName, String newName)
	{
		for (int i=0; i<clusters.size(); i++)
			((TEMCluster)clusters.get(i)).renameHost(oldName, newName);
	}
	
	/*
	public void hostAdded() throws InvalidTestSuiteException
	{
		resetAllHostsCluster();
		for (int i=0; i<clusters.size(); i++)
		{
			((Cluster)clusters.get(i)).hostAdded();
		}
	}
	
	public void hostRemoved(Host host) throws InvalidTestSuiteException
	{
		for (int i=0; i<clusters.size(); i++)
		{
			((Cluster)clusters.get(i)).hostRemoved(host);
		}
		
		resetAllHostsCluster();
	}
	*/
	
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
