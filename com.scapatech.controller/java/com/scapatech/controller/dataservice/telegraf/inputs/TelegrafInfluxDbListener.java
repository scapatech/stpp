package com.scapatech.controller.dataservice.telegraf.inputs;

public class TelegrafInfluxDbListener extends TelegrafServiceInputPlugin
{
	public static final String NAME =  "influxdb_listener";
	
	public String getName()
	{
		return NAME;
	}
	
	public void close()
	{
	}
}