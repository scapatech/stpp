package com.scapatech.http.remedy;

import java.io.StringReader;

public abstract class RemedyCall
{
    private String mRemedyString = null;
    private StringReader mReader = null;    
	
	private RemedyCall()
	{
	}
	
	public RemedyCall(String remedyString)
	{
	    mRemedyString = remedyString;
	    mReader = new StringReader(mRemedyString);
	}
	
	// Read a value like '8/sunblock' from the reader.
	public String readString()throws Throwable
	{
	    StringBuffer sizeBuffy = new StringBuffer();
	    char c  = 'X';
	    
	    while( (c = (char)mReader.read()) != '/')
	    {
	        sizeBuffy.append(c);
	    }
	    
	    int size = Integer.parseInt(sizeBuffy.toString());
	    StringBuffer rtn = new StringBuffer();
	    
	    for(int a=0; a<size; a++)
	    {
	        rtn.append((char)mReader.read());
	    }
	    
	    return rtn.toString();
	}
	
	public int readInt()throws Throwable
	{
	    return Integer.parseInt(readString());
	}
	
	public String[] readStringArray()throws Throwable
	{
	    String wholeArrayString = readString();
	    
	    StringBuffer arraySizeBuffer = new StringBuffer();
	    char c = 'X';
	    
	    while( (c = (char)mReader.read()) != '/')
	    {
	        arraySizeBuffer.append(c);
	    }
	    
	    int arraySize = Integer.parseInt(arraySizeBuffer.toString());	    
	    String[] rtn = new String[arraySize];
	    
	    for(int a=0; a<arraySize; a++)
	    {
	        rtn[a] = readString();
	    }
	    
	    return rtn;
	}
	
	public int[] readIntArray()throws Throwable
	{
	    String[] s = readStringArray();
	    int[] rtn = new int[s.length];
	    
	    for(int a=0; a<rtn.length; a++)
	    {
	        rtn[a] = Integer.parseInt(s[a]);
	    }
	        	   
	    return rtn;
	}
	
	public long readLong()throws Throwable
	{
	    return Long.parseLong(readString());
	}
	
	public long[] readLongArray()throws Throwable
	{
	    String[] s = readStringArray();
	    long[] rtn = new long[s.length];
	    
	    for(int a=0; a<rtn.length; a++)
	    {
	        rtn[a] = Long.parseLong(s[a]);
	    }
	        	   
	    return rtn;
	}
}