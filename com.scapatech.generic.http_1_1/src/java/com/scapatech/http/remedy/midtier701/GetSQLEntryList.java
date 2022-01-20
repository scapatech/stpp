package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class GetSQLEntryList extends RemedyCall
{
    private String mServer = null;
    private String mAction = null;
    private int mActionIDX = -1;
    private int mNoMatchOpt = -1;
    private int mMultiMatchOpt = -1;
    private int[] mKeyIDs = null;
    private String[] mKeyVals = null;
    private int[] mKeyTypes = null;
    private int[] mFieldIDs = null;
    private String[] mFieldVals = null;
    private int[] mFieldTypes = null;
    private int mIsAction = -1;
    
	public GetSQLEntryList(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{
		//	GetSQLEntryList : EntryListBase 
	    //	{
    	//		string server;		
    	//		string action_name;		
    	//		int action_idx;		
    	//		int no_match_opt;		
    	//		int multi_match_opt;	
    	//		int[] keyword_ids;	
    	//		string[] keyword_values;	
    	//		int[] keyword_types;	
    	//		int[] field_ids;		
    	//		string[] field_values;	
    	//		int[] field_types;		
    	//		bool is_action;         
		//	}
	    
	    mServer = readString();
    	mAction = readString();
    	mActionIDX = readInt();
    	mNoMatchOpt = readInt();
    	mMultiMatchOpt = readInt();
    	mKeyIDs = readIntArray();
    	mKeyVals = readStringArray();
    	mKeyTypes = readIntArray();
    	mFieldIDs = readIntArray();
    	mFieldVals = readStringArray();
    	mFieldTypes = readIntArray();
    	mIsAction = readInt();
	}
}