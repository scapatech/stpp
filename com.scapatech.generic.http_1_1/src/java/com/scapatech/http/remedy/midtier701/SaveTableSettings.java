package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class SaveTableSettings extends RemedyCall 
{	
	private String mServer = null;
	private String mSchema = null;   
	private String mVUI = null;
	private int mTableID = -1;
	private int[] mColIDs = null;
	private long[] mColVals = null;
	private String mSortOrd = null;
	private int mInterval = -1;
	
	public SaveTableSettings(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{		
		//	SaveTableSettings : NDXRequest 
	    //	{
		//		string server;
    	//		string schema;
    	//		string vui;
		//		int table_id;
		//		int[] col_ids;
		//		long[] col_values;
		//		string sortOrder;
		//		int interval;
		//	}
	    
	    mServer = readString();
	    mSchema = readString();
	    mVUI = readString();
	    mTableID = readInt();
	    mColIDs = readIntArray();
	    mColVals = readLongArray();
	    mSortOrd = readString();
	    mInterval = readInt();
	}
}