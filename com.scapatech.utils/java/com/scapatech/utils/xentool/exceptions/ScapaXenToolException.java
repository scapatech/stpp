package com.scapatech.utils.xentool.exceptions;

@SuppressWarnings("serial")

public class ScapaXenToolException extends Exception
{
	public ScapaXenToolException(String msg)
	{
		super(msg);
	}
	
	public ScapaXenToolException(String msg, Throwable t)
	{
		super(msg, t);
	}
}
