package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class GetServerTimestamp extends RemedyCall 
{
	private String mServer = null;	
	
	public GetServerTimestamp(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{		
		//	GetServerTimestamp : NDXRequest 
	    //	{
    	//		string server;
		//	}
	    
	    mServer = readString();	    
	}
}