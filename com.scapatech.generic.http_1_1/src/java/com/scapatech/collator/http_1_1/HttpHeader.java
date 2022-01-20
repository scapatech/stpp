package com.scapatech.collator.http_1_1;

import com.scapatech.testeditor.TestEditorPlugin;

/**
 *	This object represents a HTTP header in a request/response.
 */
public final class HttpHeader
{
	private String m_header = "";//$NON-NLS-1$	
	private String m_name = "";//$NON-NLS-1$
	private String m_value = "";//$NON-NLS-1$	
	
	private String m_original_name = "";//$NON-NLS-1$
	private String m_original_value = "";//$NON-NLS-1$
	
	public HttpHeader(String name,
					  String value)
	{
		m_name = name;
		m_value = value;
		
		m_original_name = name;
		m_original_value = value;
		
		StringBuffer temp_str_buff = new StringBuffer();
		temp_str_buff.append(name);
		temp_str_buff.append(": ");//$NON-NLS-1$
		temp_str_buff.append(value);
		temp_str_buff.append("\r\n");//$NON-NLS-1$
		m_header = temp_str_buff.toString();
	}
	
	/**
	 *	Empty constructor.
	 */
	private HttpHeader()
	{
	}//constructor.
	
	
	/**
	 *	Construct the object.
	 *
	 *	@param header					Http header line.
	 *	@throws HttpCollatorException	Error!
	 */
	public HttpHeader(String header)throws HttpCollatorException
	{
	    if(header == null)
	    {
	        String err_msg = TestEditorPlugin.getString("HTTP_HEADER_ERR_MSG_NULL_ERR");
	        throw (new HttpCollatorException(err_msg));
	    }
	    
	    if(header.equals(""))
	    {
	        String err_msg = TestEditorPlugin.getString("HTTP_HEADER_ERR_MSG_EMPTY_STR");
	        throw (new HttpCollatorException(err_msg));
	    }
	    
		this.m_header = header;				
		parseHeader();
		
	}//constructor.
	
	
	/**
	 *	Parse the header line.
	 *
	 *	@throws HttpCollatorException	Error!
	 */
	private final void parseHeader()throws HttpCollatorException
	{
		try
		{
			//get the name.
			this.m_name = this.m_header.substring(0, this.m_header.indexOf(':'));//$NON-NLS-1$
			this.m_original_name = this.m_name;
			
			//get the value.
			int a = this.m_header.indexOf(':')+1;//$NON-NLS-1$
			while( ((char)this.m_header.charAt(a)) == ((char)' ') )//$NON-NLS-1$
			{
				++a;
			}//while.			
			this.m_value = this.m_header.substring(a, this.m_header.length());
			if(this.m_value.endsWith("\n"))//$NON-NLS-1$
			{
				//drop the "\n".
				this.m_value = this.m_value.substring(0, (this.m_value.length()-1));
			}//if.
			if(this.m_value.endsWith("\r"))//$NON-NLS-1$
			{
				//drop the "\r".
				this.m_value = this.m_value.substring(0, (this.m_value.length()-1));
			}//if.
			
			this.m_original_value = this.m_value;
		}
		catch(IndexOutOfBoundsException ioobe)
		{
			ioobe.printStackTrace();		    
			throw (new HttpCollatorException(ioobe));
		}//try/catch.
		
	}//function.
	
	
	/**
	 *	Change the name of this header.
	 *
	 *	@param new_name		The new name for the header.
	 */
	public final void setName(String new_name)
	{
		this.m_name = new_name;
	}//function.
	
	
	/**
	 *	Change the value of this header.
	 *
	 *	@param new_value		The new value for the header.
	 */
	public final void setValue(String new_value)
	{
		this.m_value = new_value;
	}//function.
	
	
	/**
	 *	Returns the original name of this header.
	 *
	 *	@return m_original_name		The original header name.
	 */
	public final String getOriginalName()
	{
		return (this.m_original_name);
	}//function.
	
	
	/**
	 *	Returns the current name of this header.
	 *
	 *	@return m_name		The header name.
	 */
	public final String getName()
	{
		return (this.m_name);
	}//function.

	
	/**
	 *	Returns the value of this header.
	 *
	 *	@return m_value		The header value.
	 */
	public final String getValue()
	{
		return (this.m_value);
	}//function.
	
	
	/**
	 *	Returns the original value of this header.
	 *
	 *	@return m_original value		The original header value.
	 */
	public final String getOriginalValue()
	{
		return (this.m_original_value);
	}//function.
	
	
}//class.