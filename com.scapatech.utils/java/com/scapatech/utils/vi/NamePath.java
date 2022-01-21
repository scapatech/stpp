package com.scapatech.utils.vi;

public class NamePath 
{
	String [] segment;
	
	public NamePath()
	{
	}
	
	public NamePath(String [] segment)
	{
		this.segment = segment;
	}

	public void setSegment(String [] segment)
	{
		this.segment = segment;
	}
	
	public String [] getSegment()
	{
		return segment;
	}
}
