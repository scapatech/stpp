package com.scapatech.controller.mediator.collator;




/** This exception SocketInterceptorInvokerException is thrown by the SocketInterceptorInvoker.
 *  The concrete in interceptor invokers which make use of the socket connector are subclasses
 *  of SocketInterceptorInvoker. Each such class has a corresponding exception class which itself
 *  is a subclass of SocketInterceptorInvokerException.
 */

public class SocketInterceptorException extends InterceptException
{
	private static final long serialVersionUID = 1591641364546308865L;

	public SocketInterceptorException(String message)
    {
       super(message);
    }    
}
