package com.scapatech.utils.xentool.exceptions;

@SuppressWarnings("serial")

public class ScapaXenToolAuthenticationException extends ScapaXenToolException
{
	public ScapaXenToolAuthenticationException(String msg)
	{
		super(msg);
	}
	
	public ScapaXenToolAuthenticationException(String msg, Throwable t)
	{
		super(msg, t);
	}
}
