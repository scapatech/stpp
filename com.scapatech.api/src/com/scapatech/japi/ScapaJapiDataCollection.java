package com.scapatech.japi;

public class ScapaJapiDataCollection
{
	public String browseCountersPDH() throws ScapaJapiException
	{
		return jniBrowseCountersPDH();
	}
	private native String jniBrowseCountersPDH() throws ScapaJapiException;
}
