package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class GetEntryList extends RemedyCall 
{
    private String mServerToQuery = null;
    private String mSchemaToQuery = null;
    private String mServerRemote = null;
    private String mSchemaRemote = null;
    private String mAppName = null;
    private String mQual = null;
    private int[] mQualFieldIDs = null;
    private String[] mQualFieldVals= null;
    private int[] mQualFieldTypes = null;
    private int mNoMatchOpt = -1;
    private int mMultiMatchOpt = -1;
    private int[] mReqFieldIDs = null;
    
	public GetEntryList(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{
		//	GetEntryList : EntryListBase
	    //	{
		//		string current_server;		
		//		string current_schema;		
		//		string server;  
		//		string schema;  
		//		string app_name;		
		//		string qualification;	
		//		int[] qual_field_ids;	
		//		string[] qual_field_values;	
		//		int[] qual_field_types;	
		//		int no_match_opt;		
		//		int multi_match_opt;	
		//		int[] fields;		
		//	}
	    
	    mServerToQuery = readString();
	    mSchemaToQuery = readString();
	    mServerRemote = readString();
	    mSchemaRemote = readString();
	    mAppName = readString();
	    mQual = readString();
	    mQualFieldIDs = readIntArray();
	    mQualFieldVals = readStringArray();
	    mQualFieldTypes = readIntArray();
	    mNoMatchOpt = readInt();
	    mMultiMatchOpt = readInt();
	    mReqFieldIDs = readIntArray();
	}
}