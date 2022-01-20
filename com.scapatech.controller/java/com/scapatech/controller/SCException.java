package com.scapatech.controller;

public class SCException extends Exception
{
	private static final long serialVersionUID = -7567505516860404413L;
	
	int type = 0;
	
	public SCException(int type)
	{
		super();
		this.type = type;
	}
	
	public SCException(int type, String msg)
	{
		super(msg);
		this.type = type;
	}
	
	public SCException(int type, String msg, Throwable t)
	{
		super(msg, t);
		this.type = type;
	}
	
	public SCException(int type, Throwable t)
	{
		super(t);
		this.type = type;
	}
	
	public int getType()
	{
		return type;
	}
	
	public String getMessage()
	{
		String msg = super.getMessage();
		
		Throwable cause = getCause();
		
		if (cause != null)
		{
			String causeMsg = cause.getMessage();
			
			msg += " - Caused by " + cause.getClass().getSimpleName();
			
			if (causeMsg != null && !causeMsg.equals(""))
				msg += "(" + causeMsg + ")";
		}
		
		return msg;
	}
}
