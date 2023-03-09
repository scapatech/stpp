package com.scapatech.utils.xentool;

public class XenToolFailure
{
	Throwable throwable;
	String sub;
	String url;
	String interfaceName;
	
	public XenToolFailure(Throwable t, String sub, String url, String interfaceName)
	{
		this.throwable = t;
		this.sub = sub;
		this.url = url;
		this.interfaceName = interfaceName;
	}
}