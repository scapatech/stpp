package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class DeleteSearch extends RemedyCall 
{	
	private String mServer = null;
	private String mSchema = null;
	private String[] mNames = null;
	
	public DeleteSearch(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{		
		//	DeleteSearch : NDXRequest 
	    //	{
		//		string server;
		//		string schema;
		//		string[] names;
		//	}
	    
	    mServer = readString();
	    mSchema = readString();
	    mNames = readStringArray();
	}
}