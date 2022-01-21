package com.scapatech.sdom;

/**
 * Custom Exception thrown when creating or processing <code>Element</code>
 * objects.
 *
 */
public class ElementException extends SDOMException {

   /**
    * Creates an instance of <code>SDOMException</code> for an 
    * unspecified error.
    */
   public ElementException() {
      super();
   }


   /**
    * Creates an instance of <code>SDOMException</code> for an 
    * unspecified error with the provided message.
    *
    * @param message an error message
    */
   public ElementException(String message) {
      super(message, UNSPECIFIED_ERROR);
   }
   
   
   /**
    * Creates an instance of <code>SDOMException</code> for an 
    * error specified by its second argument and with the provided message.
    *
    * @param message an error message
    * @param err error code
    */
   public ElementException(String message, int err) {
      super(message);
      errorCode = err;
   }
   
   
   /**
    * Creates an instance of <code>SDOMException</code> for an 
    * error specified by its argument.
    *
    * @param err error code
    */
   public ElementException(int err) {
      super();
      errorCode = err;
   }

}