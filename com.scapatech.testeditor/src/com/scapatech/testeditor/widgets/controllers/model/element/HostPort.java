package com.scapatech.testeditor.widgets.controllers.model.element;

public class HostPort
{
	public String host = null;
	public int port = 0;
	public int defaultPort = 0;
	
	public HostPort(String config, int defaultPort)
	{
		this.defaultPort = defaultPort;
		
		if (config != null && config.trim().length() > 0)
		{
			String [] components = config.split(":");
			
			if (components.length == 2)
			{
				if (components[0] != null && components[0].trim().length() > 0)
					host = components[0];
				
				try
				{
					port = Integer.parseInt(components[1]);
				}
				catch (Exception e){}
			}
			else
			{
				host = config;
				port = defaultPort;
			}
		}
	}
	
	public String validate()
	{
		if (host == null)
			return "No host name specified";
		
		if (port == 0)
			return "Port number must be numeric";
		
		return null;
	}
	
	public String getID()
	{
		return host + ":" + port;
	}
}
