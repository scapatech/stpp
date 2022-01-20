package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class GetFieldDefaults extends RemedyCall 
{
	private String mServer = null;
	private String mForm = null;
	private int[] mFieldIDs = null;
	
	public GetFieldDefaults(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{		
		//	GetFieldDefaults : NDXRequest 
	    //	{
    	//		string server;
    	//		string form;
    	//		int[] field_ids;
		//	}
	    
	    mServer = readString();
	    mForm = readString();
	    mFieldIDs = readIntArray();
	}
}