package com.scapatech.web.collator.proxy;

import com.scapatech.web.collator.WebCollatorException;

public final class WebMethod
{
	private String method			= "";
	private String resource 		= "";
	private String version			= "";
	private String originalResource	= "";
	
	public WebMethod(String methodLine) throws WebCollatorException
	{
	    if(methodLine != null)
	    {
		    if(!methodLine.equals(""))
		    {
			    try
				{
					int firstSpaceIndex = methodLine.indexOf(' ');
					int lastSpaceIndex = methodLine.lastIndexOf(' ');
					
					method = methodLine.substring(0, firstSpaceIndex).trim();											// Method is everything up to first space
					resource = (originalResource = methodLine.substring(firstSpaceIndex + 1, lastSpaceIndex).trim());	// Resource is everything between first and last spaces
					version = methodLine.substring(lastSpaceIndex + 1).trim();											// Version is everything after last space
				}
				catch(IndexOutOfBoundsException e)
				{
					throw new WebCollatorException("Failed to parse method/resource/version from 1st line of Request - " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
				}
		    }
		    else
		        throw new WebCollatorException(WebProxyPresentationStrings.get("HTTP_METHOD_ERR_MSG_EMPTY_STRING_ERR"));
	    }
	    else
	        throw new WebCollatorException(WebProxyPresentationStrings.get("HTTP_METHOD_ERR_MSG_NULL_ERR"));
	}
	
	public final String getMethod()
	{
		return method;
	}
	
	public final String getResource()
	{
		return resource;
	}
	
	public final String getOriginalResource()
	{
		return originalResource;
	}
	
	public final void setResource(String res)
	{
		this.resource = res;
	}
	
	public final String getHttpVersion()
	{
		return version;
	}
	
	public String getLine()
	{
		return method + " " + resource + " " + version + "\r\n";
	}
}