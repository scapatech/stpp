package com.scapatech.sgi.matcher;


/**
 * Custom exception. Thrown in <code>Matcher</code> if the an invalid
 * label property List is passed.
 *
 * @see com.scapatech.sgi.matcher.Matcher
 */
public class InvalidPropertyClassException extends Exception {
   /**
    * Creates an instance of <code>InvalidPropertyClassException</code>.
    */
   public InvalidPropertyClassException() {
      super();
   }
   
   
   /**
    * Creates an instance of <code>InvalidPropertyClassException</code> with the
    * specified message.
    *
    * @param message a String describing the exception
    */
   public InvalidPropertyClassException(String message) {
      super(message);
   }
}