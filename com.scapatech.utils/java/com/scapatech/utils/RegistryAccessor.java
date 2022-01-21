package com.scapatech.utils;

public class RegistryAccessor
{
    String key;
    String name;
    String value;
    String error = "JNI callback failure";
        
    public RegistryAccessor(String key, String name, String value)
    {
        this.key = key;
        this.name = name;
        this.value = value;
    }
        
    public String getKey()
    {
        return key;
    }
        
    public String getName()
    {
        return name;
    }
        
    public String getValue()
    {
        return value;
    }
        
    public String getError()
    {
        return error;
    }    
        
    public void setValue(String value)
    {
        this.value = value;
    }
        
    public void setError(String error)
    {
        this.error = error;
    }    
}    
