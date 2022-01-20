package com.scapatech.web.collator.proxy;

import java.util.StringTokenizer;

import com.scapatech.web.collator.WebCollatorException;

public final class WebResponseLine
{
	private String version	= "";
	private String status	= "";
	private String message	= "";
	
	public WebResponseLine(String responseLine) throws WebCollatorException
	{
	    if(responseLine != null)
	    {
		    if(!responseLine.equals(""))
		    {
				try
				{						
					int firstSpaceIndex = responseLine.indexOf(' ');
					
					version = responseLine.substring(0, firstSpaceIndex).trim();						// Version is everything up to first space
					
					// Need to check if there is a message after the code.
					int tokensCount = new StringTokenizer(responseLine).countTokens();
					
					if(tokensCount > 2)	// There IS a message in the response line.
					{								
						int secondSpaceIndex = responseLine.indexOf(' ', firstSpaceIndex + 1);
						
						status = responseLine.substring(firstSpaceIndex + 1, secondSpaceIndex).trim();	// Status is everything between first and second spaces
						message = responseLine.substring(secondSpaceIndex + 1).trim();					// Message is everything after second space
					}
					else if(tokensCount == 2)	// There ISN'T a message in the response line.
					{
						status = responseLine.substring(firstSpaceIndex + 1).trim();					// Status is everything after first space
					}
					else
						throw new WebCollatorException(WebProxyPresentationStrings.get("HTTP_RESPONSE_LN_INVL_LINE"));
				}
				catch(IndexOutOfBoundsException e)
				{	
					throw new WebCollatorException("Failed to parse version/status/message from 1st line of Response - " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
				}
		    }
		    else
		        throw new WebCollatorException(WebProxyPresentationStrings.get("HTTP_RESPONSE_LN_EMPTY_ERR"));
	    }
	    else
	        throw new WebCollatorException(WebProxyPresentationStrings.get("HTTP_RESPONSE_LN_NULL_ERR"));
	}

	public final String getHttpVersion()
	{
		return version;
	}

	public final String getStatus()
	{
		return status;
	}
	
	public final void setStatus(String new_status)
	{
		status = new_status;
	}
	
	public final String getMessage()
	{
		return message;
	}
	
	public final void setMessage(String msg)
	{
		message = msg;
	}
	
	public String getLine()
	{
		return version + " " + status + (message.equals("") ? "" : (" " + message)) + "\r\n";
	}
}