package com.scapatech.controller.mediator.collator;

/** The exception classs InterceptorConnectionException is thrown by methods of the notional class InterceptorConnection.
 *  The interceptor connection objects may be invoked by the interceptor connector objects to handle concrete connections
 *  between interceptor connectors and interceptors. The interceptor connection objects are subclasses of the notional class
 *  InterceptorConnection. Each such class has a corresponding exception class which subclasses InterceptorConnectionException.
 *  In the current code this division of the InterceptorConnector seems to be superfluous.
 */

public class InterceptorConnectionException extends Exception
{
	private static final long serialVersionUID = 3794451874232864150L;

	public InterceptorConnectionException(String message)
    {
       super(message);
    }    
}
