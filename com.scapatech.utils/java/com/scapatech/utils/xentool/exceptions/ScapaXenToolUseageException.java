package com.scapatech.utils.xentool.exceptions;

@SuppressWarnings("serial")

public class ScapaXenToolUseageException extends ScapaXenToolException
{
	public ScapaXenToolUseageException(String msg)
	{
		super(msg);
	}
	
	public ScapaXenToolUseageException(String msg, Throwable t)
	{
		super(msg, t);
	}
}
