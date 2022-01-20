package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class SaveSearch extends RemedyCall 
{
	private String mName = null;
	private String mServer = null;
	private String mSchema = null;
	private int[] mFieldIDs = null;
	private String[] mFieldVals = null;
	private int mNewRec = -1;
	private int mChange = -1;
	private int mDisable = -1;
	private int mType = -1;
	
	public SaveSearch(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{		
		//	SaveSearch : NDXRequest 
	    //	{
		//		string name;
		//		string server;
		//		string schema;
		//		int[] field_ids;
		//		string[] field_values;
		//		bool newrecord; 
		//		bool changeState; 
		//		int disable; 
		//		int type; 
		//	}
	    
	    mName = readString();
	    mServer = readString();
	    mSchema = readString();
	    mFieldIDs = readIntArray();
	    mFieldVals = readStringArray();
	    mNewRec = readInt();
	    mChange = readInt();
	    mDisable = readInt();
	    mType = readInt();
	}
}