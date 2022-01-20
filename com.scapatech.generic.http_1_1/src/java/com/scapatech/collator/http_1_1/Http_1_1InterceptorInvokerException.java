package com.scapatech.collator.http_1_1;


import com.scapatech.controller.mediator.collator.SocketInterceptorException;


/**
 *	This object is used as part of the logging process.
 *
 *	@author		Steven McGovern.
 *	@version	3.0, 10/28/03
 */
public final class Http_1_1InterceptorInvokerException
									extends SocketInterceptorException
{
	private String error_message = "";//$NON-NLS-1$		
	
	
	/**
	 *	Construct the object.
	 *
	 *	@param err_msg		The error message.
	 */
	public Http_1_1InterceptorInvokerException(String err_msg)
	{	
		super(err_msg);
				
		if(err_msg != null)
		{
			this.error_message = err_msg;
		}//if.
		
	}//constructor.		
	
	
	/**
	 *	Returns the error message.
	 *
	 *	@return error_message		The error message.
	 */
	public final String getMessage()
	{
		return (this.error_message);
	}//function.
	
	
}//class.