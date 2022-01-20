package com.scapatech.controller.testruntimemodel;

import java.util.ArrayList;

import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.testruntimemodel.exceptions.CompileException;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectFileParseException;

public class Cluster
{
	static final String NEW_LINE = "\r\n";
	
	public static final String ALL_HOSTS_NAME = "All Hosts";

	String name;
	ArrayList<Host> hosts = new ArrayList<Host>();
	
	public Cluster(String name)
	{
		this.name = name;
	}

	public Cluster(String name, ArrayList<Host> al)
	{
		this.name = name;
		this.hosts = al;
	}

	public Cluster(Element element) throws ProjectFileParseException
	{
		this.name = element.getAttribute("name");

		if (name == null)
			throw new ProjectFileParseException("invalid cluster name");
		
		if (name.length() < 1)
			throw new ProjectFileParseException("invalid cluster name");
		
		NodeList nodeList = element.getChildNodes();
		int nodesCount = nodeList.getLength();
		
		for (int i=0; i<nodesCount; i++) 
		{
			Element he = (Element)(nodeList.item(i));
        
        	Host h = new Host(he);

			hosts.add(h);
		}
	}
	
	public void removeHost(Host h) {
		hosts.remove(h);
	}//end method

	public boolean containsHost(Host h) {
		return hosts.contains(h);	
	}//end method

	public boolean isValid() {
		return hosts.size() > 0;
	}//end method

	public ArrayList<Host> getHosts() {
		return hosts;	
	}//end method
	
	public String getName() {
		return name;	
	}//end method

	public void addHost(Host h) {
		hosts.add(h);	
	}//end method
	
	public void setHosts(ArrayList<Host> al) {
		this.hosts = al;	
	}//end method
	
	public void setName(String s) {
		this.name = s;	
	}//end method
	
	public String toString() {
		return getName();	
	}//end method

	//
	// Cluster compilation
	//
	boolean startLine = true;
	StringBuffer compilationBuffer = new StringBuffer();
	
    public void clearCompilationBuffer()
    {
        compilationBuffer = new StringBuffer();
    }    

	public void bufferHostCount() 
	{
		compilationBuffer.append(" ");
		compilationBuffer.append(hosts.size());
		compilationBuffer.append(" ");
	}

	public void bufferHosts() 
	{
		for (int i = 0; i < hosts.size(); i++) {
			compilationBuffer.append(" \"");
			Host h = (Host)hosts.get(i);
			//compilationBuffer.append(h.getName());
			compilationBuffer.append(h.getName() + (h.getPort().equals("null")?"":(":"+h.getPort())));
			compilationBuffer.append("\" ");
		}//end for
	}

	public void buffer(String string)
	{
		if (!startLine)
		{
			compilationBuffer.append(" ");
		}
		
		compilationBuffer.append(string);

		startLine = false;
	}

	public void bufferNewLine()
	{
		compilationBuffer.append(NEW_LINE);
		
		startLine = true;
	}

	public void flushCompilationBuffer(java.io.BufferedWriter sea) throws CompileException
	{
		try
		{
			sea.write(compilationBuffer.toString());
		}
		catch (java.io.IOException e)
		{
			throw new CompileException(e.getMessage());
		}
		
		compilationBuffer = new StringBuffer();
	}

	public boolean equals(Cluster c) {
		//
		// Check name
		//
		if (!getName().equals(c.getName())) {
			return false;
		}//end if
		
		//
		// Check hosts (names only)
		//
		ArrayList<Host> other_hosts = c.getHosts();
		if (other_hosts.size() != hosts.size()) return false;
		try {
			for (int i = 0; i < hosts.size(); i++) {
				Host h = hosts.get(i);
				Host oh = other_hosts.get(i);
				if (!h.getName().equals(oh.getName())) {
					return false;
				}//endif
			}//end for
		} catch (Exception e) {
			return false;
		}//end try catch
		
		return true;
	}//end method
	
}