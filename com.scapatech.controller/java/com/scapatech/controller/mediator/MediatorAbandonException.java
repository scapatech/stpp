package com.scapatech.controller.mediator;

/**
 * Trivial extension of Exception, this type of Exception is expected
 * to be thrown when an invoker has been requested to abandon.  If it
 * decides it wants to abandon (and not terminate prematurely but properly, 
 * or run to completion), it should throw this exception
 *
 * @author Ian Hunter
 * @version 1.0
 * @since 18 October 2000
 */
public class MediatorAbandonException extends Exception
{
	private static final long serialVersionUID = -8765692164114846948L;

    public MediatorAbandonException( String input )
    {
        super( input );
    }
}
