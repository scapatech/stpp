package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class SetARUserPreference extends RemedyCall 
{
	private int mFieldID = -1;
	private String mKey = null;
	private String mVal = null;
	
	public SetARUserPreference(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{
		//	SetARUserPreference : NDXRequest 
	    //	{
    	//		int fieldID;
    	//		string prefKey;             
    	//		string value;               
		//	}
	    
	    mFieldID = readInt();
	    mKey = readString();
	    mVal = readString();
	}
}