package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class RefreshARUserPreferences extends RemedyCall 
{
	private int mFlag = -1;
	
	public RefreshARUserPreferences(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{
		//	RefreshARUserPreferences : NDXRequest 
	    //	{
    	//		int flag;                   
		//	}
	    
	    mFlag = readInt();
	}
}