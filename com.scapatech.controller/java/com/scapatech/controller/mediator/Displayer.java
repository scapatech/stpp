package com.scapatech.controller.mediator;

public class Displayer
{
	static String DEFAULT_TESTCOMPONENT_NAME = "test_component";
	
	public void setError(String msg)
    {
    	System.out.println(getClass().getSimpleName() + " setError(" + msg + ")");
    }
    
    public void setStatus(String msg)
    {
		System.out.println(getClass().getSimpleName() + " setStatus(" + msg + ")");
	}
    
    public void setWarning(String msg)
    {
		System.out.println(getClass().getSimpleName() + " setWarning(" + msg + ")");    	
    }
    
    public String getTestComponentName()
    {
    	return DEFAULT_TESTCOMPONENT_NAME;
    }
}
