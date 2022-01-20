package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class GetMenuDefinition extends RemedyCall 
{
	private String mName = null;
	private String mServer = null;
	
	public GetMenuDefinition(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{
		//	GetMenuDefinition:NDXRequest 
	    //	{
    	//		string name;
    	//		string server;
		//	}
	    
	    mName = readString();
	    mServer  = readString();
	}
}