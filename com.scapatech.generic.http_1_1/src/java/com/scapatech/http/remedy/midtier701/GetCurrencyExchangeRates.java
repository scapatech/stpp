package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class GetCurrencyExchangeRates extends RemedyCall 
{
	private String mServer = null;
	private long mDate = -1;
	
	public GetCurrencyExchangeRates(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{		
		//	GetCurrencyExchangeRates : NDXRequest 
	    //	{
    	//		string server;
    	//		long   date;
		//	}
	    
	    mServer = readString();
	    mDate = readLong();
	}
}