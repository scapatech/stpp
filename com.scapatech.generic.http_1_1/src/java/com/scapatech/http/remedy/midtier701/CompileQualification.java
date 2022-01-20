package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class CompileQualification extends RemedyCall
{
	private String mServer = null;
	private String mSchema = null;
	private String mVUI = null;
	private String mQual = null;
    
	public CompileQualification(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{
		//	CompileQualification : NDXRequest 
	    //	{
    	//		string server;
    	//		string schema;
    	//		string vui;
    	//		string qualification;
		//	}
	    
	    mServer = readString();
	    mSchema = readString();
	    mVUI = readString();
	    mQual = readString();
	}
}