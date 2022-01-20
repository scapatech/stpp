package com.scapatech.web.collator;


import com.scapatech.controller.mediator.collator.SocketInterceptorException;


/**
 *	This object is used as part of the logging process.
 *
 *	@author		Steven McGovern.
 *	@version	3.0, 10/28/03
 */
public final class WebInterceptorInvokerException extends SocketInterceptorException
{
	private static final long serialVersionUID = 792037045262292289L;

	private String error_message = "";		
	
	/**
	 *	Construct the object.
	 *
	 *	@param err_msg		The error message.
	 */
	public WebInterceptorInvokerException(String err_msg)
	{	
		super(err_msg);
				
		if(err_msg != null)
			this.error_message = err_msg;
	}		
	
	/**
	 *	Returns the error message.
	 *
	 *	@return error_message		The error message.
	 */
	public final String getMessage()
	{
		return (this.error_message);
	}
}