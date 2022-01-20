package com.scapatech.collator.http_1_1;




/**
 *	This object represents the body of an HTTP request/response.
 *
 *	@author		Steven McGovern.
 *	@version	3.0, 10/28/03
 */
public final class HttpBody
{
	private String m_http_body = "";//$NON-NLS-1$
	
	
	/**
	 *	Empty constructor.
	 */
	private HttpBody()
	{
	}//constructor.
	
	
	/**
	 *	Construct the object.
	 *
	 *	@param body		The HTTP entity body.
	 */
	public HttpBody(String body)
	{
		this.m_http_body = body;
	}//constructor.
	
	
	/**
	 *	Returns the HTTP body.
	 *
	 *	@return m_http_body		The http request body.
	 */
	public final String getBody()
	{
		return (this.m_http_body);
	}//function.
	
	
}//class.