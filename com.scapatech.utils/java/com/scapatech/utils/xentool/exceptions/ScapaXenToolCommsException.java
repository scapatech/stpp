package com.scapatech.utils.xentool.exceptions;

@SuppressWarnings("serial")

public class ScapaXenToolCommsException extends ScapaXenToolException
{
	public ScapaXenToolCommsException(String msg)
	{
		super(msg);
	}
	
	public ScapaXenToolCommsException(String msg, Throwable t)
	{
		super(msg, t);
	}
}
