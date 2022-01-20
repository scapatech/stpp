package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class SetEntry extends RemedyCall
{
    private String mServer = null;
    private String mSchema = null;
    private String mScreen = null;
    private String[] mEntryIDs = null;
    private long mTimestamp = -1;
    private int[] mFieldIDs = null;
    private String[] mFieldVals = null;
    private int[] mFieldTypes = null;
    
	public SetEntry(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{
		//	SetEntry : EntryListBase 
		//	{
		//		string server;		
		//		string schema;		
		//		string screen_name; 
		//		string[] entry_ids;		
		//		long timestamp;		
		//		int[] fields;		
		//		string[] field_values;	
		//		int[] field_types;		
		//	}
	    
	    mServer = readString();
	    mSchema = readString();
	    mScreen = readString();
	    mEntryIDs = readStringArray();
	    mTimestamp = readLong();
	    mFieldIDs = readIntArray();
	    mFieldVals = readStringArray();
	    mFieldTypes = readIntArray();
	}
}