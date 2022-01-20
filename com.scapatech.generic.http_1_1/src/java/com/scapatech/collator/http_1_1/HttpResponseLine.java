package com.scapatech.collator.http_1_1;

import java.util.StringTokenizer;

import com.scapatech.testeditor.TestEditorPlugin;

/** 
 *	This object represents the first line in a HTTP response.
 */
public final class HttpResponseLine
{
	private String m_response = "";//$NON-NLS-1$
	private String m_version = "";//$NON-NLS-1$
	private String m_status = "";//$NON-NLS-1$
	private String m_message = "";//$NON-NLS-1$
	
	
	/**
	 *	Empty constructor.
	 */
	private HttpResponseLine()
	{
	}//constructor.
	
	
	/**
	 *	Construct the object.
	 *
	 *	@param response						The HTTP response.
	 *	@throws HttpCollatorException		Error!
	 */
	public HttpResponseLine(String response)throws HttpCollatorException
	{
	    if(response == null)
	    {
	        String err_msg = TestEditorPlugin.getString("HTTP_RESPONSE_LN_NULL_ERR");
	        throw (new HttpCollatorException(err_msg));
	    }
	    
	    if(response.equals(""))
	    {
	        String err_msg = TestEditorPlugin.getString("HTTP_RESPONSE_LN_EMPTY_ERR");
	        throw (new HttpCollatorException(err_msg));
	    }
	    
		this.m_response = response;
		parseResponse();
	}//constructor.
	
	
	/**
	 *	Parse the response line.
	 *
	 *	@throws HttpCollatorException		Error!
	 */
	private final void parseResponse()throws HttpCollatorException
	{
		try
		{						
			//get the HTTP version.
			this.m_version = this.m_response.substring(0, this.m_response.indexOf(' '));//$NON-NLS-1$
			
			//get the status code.			
			
			//need to check if there is a message after the code.
			StringTokenizer toky = new StringTokenizer(this.m_response);			
			
			if(((int)toky.countTokens()) >= ((int)3))
			{								
				//there IS a message in the response line. 
				int a = this.m_response.indexOf(' ');//$NON-NLS-1$
				while( ((char)this.m_response.charAt(a)) == ((char)' ') )//$NON-NLS-1$
				{	
					++a;
				}//while.
				
				int b = a;
				while( ((char)this.m_response.charAt(b)) != ((char)' ') )//$NON-NLS-1$
				{
					++b;
				}//while.
				
				this.m_status = this.m_response.substring(a, b);
				
				//get the message.
				while( ((char)this.m_response.charAt(b)) == ((char)' ') )//$NON-NLS-1$
				{
					++b;
				}//while.
				
				this.m_message = this.m_response.substring(b, this.m_response.length());//$NON-NLS-1$
				if(this.m_message.endsWith("\n"))//$NON-NLS-1$
				{
					//drop the "\n".
					this.m_message = this.m_message.substring(0, (this.m_message.length()-1));
				}//if.
				if(this.m_message.endsWith("\r"))//$NON-NLS-1$
				{
					//drop the "\r".
					this.m_message = this.m_message.substring(0, (this.m_message.length()-1));
				}//if.
			}
			else if(((int)toky.countTokens()) == ((int)2))
			{								
				//there ISN'T a message in the response line.
				int a = this.m_response.indexOf(" ")+1;//$NON-NLS-1$				
				int b = this.m_response.indexOf("\r");//$NON-NLS-1$
				
				if(((int)b) == ((int)-1))
				{
					b = this.m_response.indexOf("\n");//$NON-NLS-1$
				}//if.
				
				while( ((char)this.m_response.charAt(a)) == ((char)' ') )//$NON-NLS-1$
				{	
					++a;
				}//while.
				
				this.m_status = this.m_response.substring(a, b);
			}
			else
			{								
				String err_msg = TestEditorPlugin.getString("HTTP_RESPONSE_LN_INVL_LINE");
				throw (new HttpCollatorException(err_msg));
			}//if/else.														
		}
		catch(IndexOutOfBoundsException ioobe)
		{						
			throw (new HttpCollatorException(ioobe));
		}//try/catch.
		
	}//function.
	
	
	/**
	 *	Returns the HTTP version.
	 *
	 *	@return m_version		The HTTP verison.
	 */
	public final String getHttpVersion()
	{
		return (this.m_version);
	}//function.
	
	
	/**
	 *	Returns the HTTP status.
	 *
	 *	@return m_status		The HTTP status.
	 */
	public final String getStatus()
	{
		return (this.m_status);
	}//function.
	
	public final void setStatus(String new_status)
	{
		m_status = new_status;
	}
	
	/**
	 *	Returns the HTTP message.
	 *
	 *	@return m_message		The HTTP message.
	 */
	public final String getMessage()
	{
		return (this.m_message);
	}//function.
	
	public final void setMessage(String msg)
	{
		m_message = msg;
	}
	
	
}//class.