package com.scapatech.controller.dataservice.telegraf.inputs;

public class TelegrafHttpListenerV2 extends TelegrafServiceInputPlugin
{
	public static String NAME = "http_listener_v2";
	
	protected String path = "/telegraf";
	protected String [] paths = new String[]{"/telegraf"};
	protected String [] methods = new String[]{"POST"};
	protected String dataSource = "body";
	protected String maxBodySize = "5OOMB";
	
	public String getName()
	{
		return NAME;
	}
	
	public void addProperty(String key, String val)
	{
		super.addProperty(key, val);
	    	
		if (key.equalsIgnoreCase("path"))
			path = val;
		else if (key.equalsIgnoreCase("paths"))
			paths = parseStringArray(val);
		else if (key.equalsIgnoreCase("methods"))
			methods = parseStringArray(val);
		else if (key.equalsIgnoreCase("data_source"))
			dataSource = val;
		else if (key.equalsIgnoreCase("max_body_size"))
			maxBodySize = val;
    }

	public void close()
	{
	}
}
