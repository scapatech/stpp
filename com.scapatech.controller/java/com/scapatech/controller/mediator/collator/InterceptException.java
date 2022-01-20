package com.scapatech.controller.mediator.collator;

/** The exception InterceptorInvokerException is an accompaniment to the InterceptorInvoker interface.
 *  In practice interceptor invokers, i.e. classes which implement InterceptorInvoker, have alongside
 *  them an exception class which is a subclass of InterceptorInvokerException.
 */

public class InterceptException extends Exception
{
	private static final long serialVersionUID = 2299317787049810745L;

	public InterceptException(String message)
    {
       super(message);
    }    
}
