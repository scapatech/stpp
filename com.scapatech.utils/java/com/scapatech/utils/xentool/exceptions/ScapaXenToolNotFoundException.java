package com.scapatech.utils.xentool.exceptions;

@SuppressWarnings("serial")

public class ScapaXenToolNotFoundException extends ScapaXenToolException
{
	public ScapaXenToolNotFoundException(String msg)
	{
		super(msg);
	}
	
	public ScapaXenToolNotFoundException(String msg, Throwable t)
	{
		super(msg, t);
	}
}
