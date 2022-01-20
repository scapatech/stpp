package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class SetOverride extends RemedyCall 
{
	private int mOverride = -1;
	
	public SetOverride(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{		
		//	SetOverride : NDXRequest 
	    //	{
    	//		bool override;		
		//	}
	    
	    mOverride = readInt();
	}
}