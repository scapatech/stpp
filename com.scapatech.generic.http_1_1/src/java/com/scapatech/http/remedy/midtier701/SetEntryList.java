package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class SetEntryList extends RemedyCall
{
    private String mServerCurrent = null;
    private String mSchemaCurrent = null;        
    private String mServerRemote = null;
    private String mSchemaRemote = null;
    private String mEntryIDCurrent = null;
    private String mQualPush = null;
    private int[] mQualFieldIDs = null;
    private String[] mQualFieldVals= null;
    private int[] mQualFieldTypes = null;
    private int mNoMatchOpt = -1;
    private int mMultiMatchOpt = -1;
    private int mIDLike = -1;
    private int[] mFieldIDs = null;
    private String[] mFieldValues = null;
    private int[] mFieldTypes = null;
    private int mReqIDField = -1;
    
	public SetEntryList(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{
		//	SetEntryList : EntryListBase 
	    //	{
		//		string current_server;
		//		string current_schema;
		//		string server;  
		//		string schema;  
		//		string cur_entry_id; 
		//		string qualification;	
		//		int[] qual_field_ids;	
		//		string[] qual_field_values;	
		//		int[] qual_field_types;	
		//		int no_match_opt;		
		//		int multi_match_opt;	
		//		bool like_id;		    
		//		int[] fields;		    
		//		string[] field_values;	
		//		int[] field_types;		
		//		int reqIdfield;			
	    //	}
	    
		mServerCurrent = readString();
		mSchemaCurrent = readString();        
		mServerRemote = readString();
		mSchemaRemote = readString();
		mEntryIDCurrent = readString();
		mQualPush = readString();
		mQualFieldIDs = readIntArray();
		mQualFieldVals= readStringArray();
		mQualFieldTypes = readIntArray();
		mNoMatchOpt = readInt();
		mMultiMatchOpt = readInt();
		mIDLike = readInt();
		mFieldIDs = readIntArray();
		mFieldValues = readStringArray();
		mFieldTypes = readIntArray();
		mReqIDField = readInt();
	}
}