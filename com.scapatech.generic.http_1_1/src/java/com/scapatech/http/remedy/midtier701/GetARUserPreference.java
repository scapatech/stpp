package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class GetARUserPreference extends RemedyCall 
{
	private int mFieldID = -1;
	private String mKey = null;
	
	public GetARUserPreference(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{
		//	GetARUserPreference : NDXRequest 
	    //	{
    	//		int fieldID;
    	//		string prefKey;            
		//	}
	    
	    mFieldID = readInt();
	    mKey = readString();
	}
}