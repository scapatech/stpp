package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class ParseAndEvaluateQualifier extends RemedyCall 
{
	private String mServer = null;	
	private String mForm = null;
	private String mView = null;
	private String mQual = null;
	private int[] mQualFieldIDs = null;
    private String[] mQualFieldVals= null;
    private int[] mQualFieldTypes = null;
	
	public ParseAndEvaluateQualifier(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{		
		//	ParseAndEvaluateQualifier : EntryListBase 
	    //	{
    	//		string  server;
    	//		string  form;
    	//		string  view;
    	//		string  qualification;
    	//		int[] qual_field_ids;	
    	//		string[] qual_field_values;	
    	//		int[] qual_field_types;	
		//	}
	    
	    mServer = readString();
	    mForm = readString();
	    mView = readString();
	    mQual = readString();
	    mQualFieldIDs = readIntArray();
	    mQualFieldVals = readStringArray();
	    mQualFieldTypes = readIntArray();
	}
}