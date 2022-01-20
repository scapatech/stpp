package com.scapatech.web.collator.proxy;

public interface IConnectionPeeker
{
	public int getPeekSize();
	
	public String validate(byte [] peek);
}
