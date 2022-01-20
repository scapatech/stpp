package com.scapatech.web.collator.proxy;

import com.scapatech.web.collator.WebCollatorException;

/**
 *	This object represents a trailer in a HTTP request/response.
 */
public final class WebTrailer
{
	private String m_trailer = "";//$NON-NLS-1$
	private String m_name = "";//$NON-NLS-1$
	private String m_value = "";//$NON-NLS-1$
	
	/**
	 *	Construct the object.
	 *
	 *	@param trailer					Http trailer line.
	 *	@throws WebCollatorException	Error!
	 */
	public WebTrailer(String trailer)throws WebCollatorException
	{
	    if(trailer == null)
	    {
	        String err_msg = WebProxyPresentationStrings.get("HTTP_TRAILER_ERR_MSG_NULL_ERR");
	        throw (new WebCollatorException(err_msg));
	    }
	    
	    if(trailer.equals(""))//$NON-NLS-1$
	    {
	        String err_msg = WebProxyPresentationStrings.get("HTTP_TRAILER_ERR_MSG_EMPTY_ERR");
	        throw (new WebCollatorException(err_msg));
	    }
	    
		this.m_trailer = trailer;
		parseTrailer();
	}//constructor.
	
	
	/**
	 *	Parse the trailer line.
	 *
	 *	@throws WebCollatorException	Error!
	 */
	private final void parseTrailer()throws WebCollatorException
	{
		try
		{
			//get the name.
			this.m_name = this.m_trailer.substring(0, this.m_trailer.indexOf(':'));//$NON-NLS-1$
			
			//get the value.
			int a = this.m_trailer.indexOf(':')+1;//$NON-NLS-1$
			while( ((char)this.m_trailer.charAt(a)) == ((char)' ') )//$NON-NLS-1$
			{
				++a;
			}//while.			
			this.m_value = this.m_trailer.substring(a, this.m_trailer.length());			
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
		}
		catch(IndexOutOfBoundsException ioobe)
		{
			throw (new WebCollatorException(ioobe));
		}//try/catch.
	}//function.		
	
	
	/**
	 *	Get the name of this trailer.
	 *
	 *	@return m_name		The trailer name.
	 */
	public final String getName()
	{
		return (this.m_name);
	}//function.

	
	/**
	 *	Get the value of this trailer.
	 *
	 *	@return m_value		The trailer value.
	 */
	public final String getValue()
	{
		return (this.m_value);
	}//function.
	
	
}//class.