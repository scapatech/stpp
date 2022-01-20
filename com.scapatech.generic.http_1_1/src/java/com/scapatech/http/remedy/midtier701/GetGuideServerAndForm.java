package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class GetGuideServerAndForm extends RemedyCall 
{
	private String mServer = null;
	private String mName = null;
	
	public GetGuideServerAndForm(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{		
		//	GetGuideServerAndForm : NDXRequest 
	    //	{
    	//		string guide_server;  
    	//		string guide_name;    
		//	}
	    
	    mServer = readString();
	    mName = readString();
	}
}