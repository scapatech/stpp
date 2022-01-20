package com.scapatech.controller.mediator;

/**
 * Trivial extension of Exception, this gets thrown when something goes wrong
 * during the manipulation and checking of the usecase document
 *
 * @author Ian Hunter
 * @version 1.0
 * @since 18 October 2000
 */
public class MediatorDomException extends Exception
{
	/**
	 * Constructor.  Just calls super(input)
	 *
	 * @param An error message
	 */
    public MediatorDomException( String input )
    {
        super( input );    
    }
}
