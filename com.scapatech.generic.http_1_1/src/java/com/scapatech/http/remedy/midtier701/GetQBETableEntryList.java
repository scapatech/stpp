package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class GetQBETableEntryList extends RemedyCall 
{
	private String mServerTable = null;
	private String mSchemaTable = null;
	private String mVUITable = null;
	private int mFieldIDTable = -1;
	private String mServer = null;
	private String mSchema = null;
	private String mApp = null;
	private long mStartRow = -1;
	private long mNumRows = -1;
	private long[] mSortOrder = null;
	private int[] mQualFieldIDs = null;
	private String[] mQualFieldVals = null;
	private int[] mQualFieldTypes = null;
	private String mQual = null;	
	private int mVUIID = -1;
	
	public GetQBETableEntryList(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{		
		//	GetQBETableEntryList : TableEntryListBase 
	    //	{
    	//		string table_server;	
    	//		string table_schema;	
    	//		string table_vui_name;	
    	//		int table_field_id;	
    	//		string server;		
    	//		string schema;		
    	//		string app_name;		
    	//		long start_row;		
    	//		long num_rows;		
    	//		long[] sort_order;		
    	//		int[] field_ids;		
    	//		string[] field_values;	
    	//		int[] field_types;		
    	//		string  encodedQual;    
    	//		int     vuiId;          
		//	}
	    
	    mServerTable = readString();
		mSchemaTable = readString();
		mVUITable = readString();
		mFieldIDTable = readInt();
		mServer = readString();
		mSchema = readString();
		mApp = readString();
		mStartRow = readLong();
		mNumRows = readLong();
		mSortOrder = readLongArray();		
		mQualFieldIDs = readIntArray();
		mQualFieldVals = readStringArray();
		mQualFieldTypes = readIntArray();
		mQual = readString();
		mVUIID = readInt();
	}
}