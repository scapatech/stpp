package com.scapatech.collator.http_1_1;

import com.scapatech.testeditor.TestEditorPlugin;

/**
 *	This object represents the HTTP method line in a request.
 */
public final class HttpMethod
{
	private String m_method = "";//$NON-NLS-1$
	private String m_name = "";//$NON-NLS-1$
	private String m_resource = "";//$NON-NLS-1$
	private String m_version = "";//$NON-NLS-1$
	
	private String m_original_resource = "";//$NON-NLS-1$
	
	
	/**
	 *	Empty constructor.
	 */
	private HttpMethod()
	{
	}//constructor.
	
	
	/**
	 *	Construct the object.
	 *
	 *	@param mtd							Http method line.
	 *	@throws HttpCollatorException		Error!
	 */
	public HttpMethod(String mtd)throws HttpCollatorException
	{
	    if(mtd == null)
	    {
	        String err_msg = TestEditorPlugin.getString("HTTP_METHOD_ERR_MSG_NULL_ERR");
	        throw (new HttpCollatorException(err_msg));
	    }
	    
	    if(mtd.equals(""))
	    {
	        String err_msg = TestEditorPlugin.getString("HTTP_METHOD_ERR_MSG_EMPTY_STRING_ERR");
	        throw (new HttpCollatorException(err_msg));
	    }
	    
		this.m_method = mtd;
		parseMethod();
	}//constructor.
	
	
	/**
	 *	Parse the HTTP method line.
	 *
	 *	@throws HttpCollatorException		Error!
	 */
	private final void parseMethod()throws HttpCollatorException
	{
		try
		{
			//get the method name.
			this.m_name = this.m_method.substring(0, this.m_method.indexOf(' '));//$NON-NLS-1$
			
			//get the resource name.
			int a = this.m_method.indexOf(' ');//$NON-NLS-1$
			while( ((char)this.m_method.charAt(a)) == ((char)' ') )//$NON-NLS-1$
			{	
				++a;
			}//while.
			int b = this.m_method.lastIndexOf(' ');//$NON-NLS-1$
			while( ((char)this.m_method.charAt(b)) == ((char)' ') )//$NON-NLS-1$
			{
				--b;
			}//while.
			this.m_resource = this.m_method.substring(a, (b+1));			
			this.m_original_resource = this.m_resource;
			
			//get the HTTP version.
			this.m_version = this.m_method.substring((this.m_method.lastIndexOf(' ')+1), this.m_method.length());//$NON-NLS-1$
			if(this.m_version.endsWith("\n"))//$NON-NLS-1$
			{
				//drop the "\n".
				this.m_version = this.m_version.substring(0, (this.m_version.length()-1));
			}//if.
			if(this.m_version.endsWith("\r"))//$NON-NLS-1$
			{
				//drop the "\r".
				this.m_version = this.m_version.substring(0, (this.m_version.length()-1));
			}//if.
		}
		catch(IndexOutOfBoundsException ioobe)
		{
			throw (new HttpCollatorException(ioobe));
		}//try/catch.
		
	}//function.
	
	
	/**
	 *	Returns the method name.
	 *
	 *	@return m_name		Method name.
	 */
	public final String getMethod()
	{
		return (this.m_name);
	}//function.
	
	
	/**
	 *	Returns the resource name.
	 *
	 *	@return m_resource		Resource name.
	 */
	public final String getResource()
	{
		return (this.m_resource);
	}//function.
	
	
	/**
	 *	Returns the original resource name.
	 *
	 *	@return m_original_resource			Original resource name.
	 */
	public final String getOriginalResource()
	{
		return (this.m_original_resource);
	}//function.
	
	
	/**
	 *	Set the resource.
	 *
	 *	@param res		The resource string.
	 */
	public final void setResource(String res)
	{
		this.m_resource = res;
	}//function.
	
	
	/**
	 *	Returns the HTTP verison.
	 *
	 *	@return m_version		HTTP version.
	 */
	public final String getHttpVersion()
	{
		return (this.m_version);
	}//function.
	
		
}//class.