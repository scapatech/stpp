package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class GetEntry extends RemedyCall 
{
    private String mServer = null;
    private String mSchema = null;
    private String mApp = null;
    private String mScreen = null;
    private String mEntryID = null;
    private int[] mFieldIDs = null;
    private int mDefer = -1;
    
	public GetEntry(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{
		//	GetEntry : EntryListBase 
		//	{
		//		string server;		
		//		string schema;		
		//		string app_name;		
		//		string screen_name; 
		//		string entry_id;    
		//		int[] fields;		
		//		bool   deferLargeDiary;  
		//	}
	    
	    mServer = readString();
	    mSchema = readString();
	    mApp = readString();
	    mScreen = readString();
	    mEntryID = readString();
	    mFieldIDs = readIntArray();
	    mDefer = readInt();
	}
}