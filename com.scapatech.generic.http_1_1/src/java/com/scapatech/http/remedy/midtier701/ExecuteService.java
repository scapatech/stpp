package com.scapatech.http.remedy.midtier701;

import com.scapatech.http.remedy.RemedyCall;

public class ExecuteService extends RemedyCall 
{	
	private String mServer = null;
	private String mForm = null;
	private String mReqID = null;
	private int[] mInIDs = null;
	private String[] mInVals = null;
	private int[] mInTypes = null;
	private int[] mOutRefs = null;
	private String mArrName = null;
	
	public ExecuteService(String remedyString)throws Throwable
	{
	    super(remedyString);
	    
	    process();
	}
	
	public void process()throws Throwable
	{		
		//	ExecuteService : NDXRequest 
	    //	{
    	//		string server;
    	//		string form;
    	//		string requestidStr;
    	//		int[] InIds;
    	//		string[] InValues;
    	//		int[] InTypes;
    	//		int[] OutRefs;
    	//		string ArrName;
		//	}
	    
	    mServer = readString();
	    mForm = readString();
	    mReqID = readString();
	    mInIDs = readIntArray();
	    mInVals = readStringArray();
	    mInTypes = readIntArray();
	    mOutRefs = readIntArray();
	    mArrName = readString();
	}
}