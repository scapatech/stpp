package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class ExpandMenu extends RemedyCall 
{
	private String mName = null;
	private String mServer = null;
    private String mSchema = null;
	private String mRServer = null;
    private String mRSchema = null;
	private String mQual = null;
    private int[] mQualFieldIDs = null;
    private String[] mQualFieldVals= null;
    private int[] mQualFieldTypes = null;
    private int[] mFieldIDs = null;
    private String[] mFieldVals = null;
    private int[] mFieldTypes = null;
    private int[] mKeyIDs = null;
	private String[] mKeyVals = null;
	private int[] mKeyTypes = null;
	
	public ExpandMenu(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{
		//	ExpandMenu : EntryListBase 
	    //	{
    	//		string name;
    	//		string server;
    	//		string schema;
    	//		string rServer;
    	//		string rSchema;
    	//		string qualification;
    	//		int[] qual_field_ids;			
    	//		string[] qual_field_values;	        	
    	//		int[] qual_field_types;			
    	//		int[] field_ids;				
    	//		string[] field_values;			
    	//		int[] field_types;				
    	//		int[] keyword_ids; 			
    	//		string[] keyword_vals; 			
    	//		int[] keyword_types; 			
		//	}
	    
	    mName = readString();
		mServer = readString();
	    mSchema = readString();
		mRServer = readString();
	    mRSchema = readString();
		mQual = readString();
	    mQualFieldIDs = readIntArray();
	    mQualFieldVals= readStringArray();
	    mQualFieldTypes = readIntArray();
	    mFieldIDs = readIntArray();
	    mFieldVals = readStringArray();
	    mFieldTypes = readIntArray();
	    mKeyIDs = readIntArray();
		mKeyVals = readStringArray();
		mKeyTypes = readIntArray();
	}
}