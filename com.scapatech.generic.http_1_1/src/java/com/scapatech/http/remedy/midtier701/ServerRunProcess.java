package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class ServerRunProcess extends RemedyCall
{
	private String mServer = null;
	private String mALName = null;
	private int mActIDX = -1;
	private long mTS = -1;
	private int mFID = -1;
	private int[] mKeyIDs = null;
	private String[] mKeyVals = null;
	private int[] mKeyTypes = null;
	private int[] mFieldIDs = null;
    private String[] mFieldVals = null;
    private int[] mFieldTypes = null;
    
	public ServerRunProcess(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{
		//	ServerRunProcess : EntryListBase 
	    //	{
    	//		string server;
    	//		string al_name;
    	//		int act_idx;
    	//		long ts;
    	//		int fid; 
    	//		int[] keyword_ids; 
    	//		string[] keyword_vals; 
    	//		int[] keyword_types; 
    	//		int[] field_ids; 
    	//		string[] field_vals;  
    	//		int[] field_types; 
		//	}
	    
		mServer = readString();
		mALName = readString();
		mActIDX = readInt();
		mTS = readLong();
		mFID = readInt();
		mKeyIDs = readIntArray();
		mKeyVals = readStringArray();
		mKeyTypes = readIntArray();
		mFieldIDs = readIntArray();
		mFieldVals = readStringArray();
		mFieldTypes = readIntArray();
	}
}