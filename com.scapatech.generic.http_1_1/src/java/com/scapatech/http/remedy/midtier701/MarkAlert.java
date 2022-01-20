package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class MarkAlert extends RemedyCall 
{
	private String mServer = null;	
	private String mSchema = null;
	private String[] mIDs = null;
	private int mRead = -1;
	
	public MarkAlert(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{		
		//	MarkAlert: EntryListBase 
	    //	{
    	//		string server;		
    	//		string schema;		
    	//		string[] ids;		
    	//		bool read;			
		//	}
	    
	    mServer = readString();
	    mSchema = readString();
	    mIDs = readStringArray();
	    mRead = readInt();
	}
}