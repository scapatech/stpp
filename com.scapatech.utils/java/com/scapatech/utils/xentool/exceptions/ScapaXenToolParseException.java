package com.scapatech.utils.xentool.exceptions;

@SuppressWarnings("serial")

public class ScapaXenToolParseException extends ScapaXenToolException
{
	public ScapaXenToolParseException(String msg)
	{
		super(msg);
	}
	
	public ScapaXenToolParseException(String msg, Throwable t)
	{
		super(msg, t);
	}
}
