package com.scapatech.actions.ThinClient.model.properties;

public interface Maskable
{
	public void unmask();
	
	public void mask(String vdiName, String defaultValue, boolean initial);
}
