package com.scapatech.controller.dataservice.telegraf.inputs;

public class TelegrafInfluxDbV2Listener extends TelegrafServiceInputPlugin
{
	public static final String NAME = "influxdb_v2_listener";
	
	public String getName()
	{
		return NAME;
	}
	
	public void close()
	{
	}
}