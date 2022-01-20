package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class DeleteEntry extends RemedyCall
{
	private String mServer = null;
	private String mForm = null;
	private String[] mEntryIDs = null;
    
	public DeleteEntry(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{
		//	DeleteEntry : NDXRequest 
	    //	{
    	//		string server;              
    	//		string form;                
    	//		string[] entries;           
		//	}
	    
	    mServer = readString();
	    mForm = readString();
	    mEntryIDs = readStringArray();
	}
}