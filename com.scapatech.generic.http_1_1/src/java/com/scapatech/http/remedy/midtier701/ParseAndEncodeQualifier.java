package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class ParseAndEncodeQualifier extends RemedyCall 
{
	private String mServer = null;	
	private String mForm = null;
	private String mView = null;
	private String mQual = null;
	
	public ParseAndEncodeQualifier(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{		
		//	ParseAndEncodeQualifier : NDXRequest 
	    //	{
    	//		string  server;
    	//		string  form;
    	//		string  view;
    	//		string  qualifier;
		//	}
	    
	    mServer = readString();
	    mForm = readString();
	    mView = readString();
	    mQual = readString();
	}
}