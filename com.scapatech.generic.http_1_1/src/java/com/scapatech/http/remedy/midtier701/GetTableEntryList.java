package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class GetTableEntryList extends RemedyCall 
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
	private String mQual = null;
	private int[] mQualFieldIDs = null;
	private String[] mQualFieldVals = null;
	private int[] mQualFieldTypes = null;
	
	public GetTableEntryList(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{
		//	GetTableEntryList : TableEntryListBase 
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
    	//		string qualification;	
    	//		int[] qual_field_ids;	
    	//		string[] qual_field_values;	
    	//		int[] qual_field_types;	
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
		mQual = readString();
		mQualFieldIDs = readIntArray();
		mQualFieldVals = readStringArray();
		mQualFieldTypes = readIntArray();
	}
}