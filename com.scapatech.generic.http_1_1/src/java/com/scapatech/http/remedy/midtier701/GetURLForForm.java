package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class GetURLForForm extends RemedyCall 
{
	private String mServer = null;
	private String mApp = null;
	private String mForm = null;
	private String mView = null;
	private int mFetch = -1;
	private String mWinName = null;
	private String mWinArg = null;
	
	public GetURLForForm(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{
		//	GetURLForForm : NDXRequest 
	    //	{
    	//		string server;              
    	//		string app_name;            
    	//		string form;                
    	//		string view;                
    	//		bool fetch_dimensions;      
    	//		string win_name;            
    	//		string win_arg;             
		//	}
	    
	    mServer = readString();
		mApp = readString();
		mForm = readString();
		mView = readString();
		mFetch = readInt();
		mWinName = readString();
		mWinArg = readString();
	}
}