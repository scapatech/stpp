package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class CompileExternalQualification extends RemedyCall
{
	private String mServerCurrent = null;
	private String mSchemaCurrent = null;
	private String mVUICurrent = null;
	private String mServerRemote = null;
    private String mSchemaRemote = null;
    private String mQual = null;
    private int[] mFieldIDs = null;
    private String[] mFieldVals = null;
    private int[] mFieldTypes = null;
    
	public CompileExternalQualification(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{
		//	CompileExternalQualification : EntryListBase 
	    //	{
    	//		string current_server;
    	//		string current_schema;
    	//		string current_vui;
    	//		string remote_server;
    	//		string remote_schema;
    	//		string qualification;
    	//		int[] qual_field_ids;	
    	//		string[] qual_field_values;	
    	//		int[] qual_field_types;	
		//	}
	    
	    mServerCurrent = readString();
	    mSchemaCurrent = readString();
	    mVUICurrent = readString();
	    mServerRemote = readString();
	    mSchemaRemote = readString();
	    mQual = readString();
	    mFieldIDs = readIntArray();
	    mFieldVals = readStringArray();
	    mFieldTypes = readIntArray();
	}
}