package com.scapatech.utils;

public class WinErrorAccessor
{
    int code;
    String value;
    String error = "JNI callback failure";
        
    public WinErrorAccessor(int code, String value)
    {
        this.code = code;
        this.value = value;
    }
    
    public int getCode()
    {
    	return code;
    }
    
    public void setValue(String value)
    {
    	this.value = value;
    }
    
    public String getValue()
    {
    	return value;
    }
    
    public String getError()
    {
        return error;
    }    
        
    public void setError(String error)
    {
        this.error = error;
    }    
}
