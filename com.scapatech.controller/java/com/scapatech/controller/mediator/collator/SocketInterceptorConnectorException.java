package com.scapatech.controller.mediator.collator;



/** The InterceptorSocketConnectorException is an accompaniment to the InterceptorSocketConnector.
 *  It is the exception thrown by the socket connector.
 */

public class SocketInterceptorConnectorException extends InterceptorConnectorException
{
	private static final long serialVersionUID = -3641137758068856495L;

	public SocketInterceptorConnectorException(String message)
    {
       super(message);
    }    
}
