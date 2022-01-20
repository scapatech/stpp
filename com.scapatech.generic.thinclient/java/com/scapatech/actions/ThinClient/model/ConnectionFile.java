package com.scapatech.actions.ThinClient.model;

public class ConnectionFile
{
	public String value = "";
	public boolean used = true;
	
	public ConnectionFile(String value)
	{
		this.value = value;
	}
	
	public ConnectionFile(String value, boolean used)
	{
		this(value);
		this.used = used;
	}
	
	public String toString()
	{
		return used ? value : "";
	}
}
