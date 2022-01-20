package com.scapatech.controller.mediator.collator;


/** The exception class InterceptorSockectConnectionException is thrown by methods of
 *  the InterceptorSockectConnection class.  In the current code this division of the
 *  InterceptorSocketConnector seems to be superfluous.
 */

public class SocketInterceptorConnectionException extends InterceptorConnectionException
{
	private static final long serialVersionUID = -4271718574174534154L;

	public SocketInterceptorConnectionException(String message)
    {
       super(message);
    }    
}
