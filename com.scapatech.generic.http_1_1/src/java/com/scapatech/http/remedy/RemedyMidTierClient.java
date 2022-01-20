package com.scapatech.http.remedy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.scapatech.utils.Utilities;

public class RemedyMidTierClient 
{    
    private List mHTTPCallList = null;
    private Map mEntryIDMap = null;
	private Map mFieldIDMap = null;
    
	// This is used to keep track of the index of the Remedy Mid-Tier HTTP request
	// we are currently handling during replay mode. It will be reset at the end of
	// 1 iteration of the main loop.
	private int mCallIndex = -1;
	
	public RemedyMidTierClient()
	{	    
	    mHTTPCallList = Collections.synchronizedList(new ArrayList());
	    mEntryIDMap = Collections.synchronizedMap(new HashMap());
		mFieldIDMap = Collections.synchronizedMap(new HashMap());
	}	
	
	// This will be called before each HTTP call during replay mode.
	public synchronized String getRemedyString(String oldRequest)
	{
	    try
	    {	        
	    	String newRequest = oldRequest;
	    		    	
	    	if(isRemedyMidTier(oldRequest))
	    	{
	    	    mCallIndex++;
	    	    
	    	    // TODO
	    	    
	    	    // Here we need to modify any entry IDs used.
	    	}
	    	
	    	// TODO
	    	// If the Remedy command string is in an HTTP GET we will need
	    	// to URL encode it.
	    	
	    	return newRequest;
	    }
	    catch(Throwable t)
	    {
	        t.printStackTrace();
	        return oldRequest;
	    }	    	   
	}	
	
	// This will modify the cookie set via JavaScript to reflect any changes made.
	// The 'GKW' cookie contains entry IDs and possibly field values.
	public synchronized String getCookies(String oldCookies)throws Throwable
	{
	    // TODO
	    return oldCookies;
	}
	
	// Store each HTTP call's request and response string.
	// This will be called after each HTTP call during replay mode.
	public synchronized void addHTTPCall(String request,
	        							 String response)
	{
	    try
	    {		    			  
		    if(isRemedyMidTier(request))
		    {
		        synchronized(mHTTPCallList)
		        {
	    			mHTTPCallList.add(new HTTPCall(request,response));
		        }
		    }		    
	    }
	    catch(Throwable t)
	    {
	        t.printStackTrace();
	    }
	}	
	
	private boolean isRemedyMidTier(String request)throws Throwable
	{
	    String regExp1 = Constants.HTTP_REQUEST_REG_EXP;
		Pattern p1 = Pattern.compile(regExp1, 
		        					 Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
		Matcher m1 = p1.matcher(request);
	    
		if(m1.find())
	    {
		    String resource = Utilities.getRelativeResource(m1.group(2));
		    
		    if(resource != null && resource.startsWith("/arsys/BackChannel")) 
		    {
		        return true;
		    }
	    }
		
		return false;
	}
	
	// Clear the list.
	// Reset the call index.
	public synchronized void cleanup()
	{
	    try
	    {
	        if(mHTTPCallList != null)
	        {
	            synchronized(mHTTPCallList)
	            {
	            	mHTTPCallList.clear();
	            }
	        }
	        
	        mCallIndex = -1;
	    }
	    catch(Throwable t)
	    {
	        t.printStackTrace();
	    }
	}
}