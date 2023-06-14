package com.scapatech.utils.logger;

public class LogStackClass
{
	public Object obj;
	public String method;
	public long startTime = 0;
	
	public LogStackClass(Object obj, String method, boolean time)
	{
		this.obj = obj;
		this.method = method;
		if (time)
			startTime = System.currentTimeMillis();
	}
}
