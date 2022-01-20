package com.scapatech.controller.mediator.collator;

/** The exception class CollatorSocketConnectionException is thrown by methods of the
 *  class CollatorSocketConnection. This exception class is a notional subclass of the
 *  notional superclass of collator connection exception classes CollatorConnectionExcpetion.
 *  <P>
 *  <STRONG>This class is work in progress</STRONG>
 */

public class CollatorSocketConnectionException extends Exception
{
	private static final long serialVersionUID = -6008029155630658962L;

	public CollatorSocketConnectionException(String message)
    {
       super(message);
    }    
}
