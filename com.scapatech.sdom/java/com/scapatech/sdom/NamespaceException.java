package com.scapatech.sdom;



/**
 * Custom Exception thrown when creating or processing <code>Namespace</code>
 * objects.
 *
 */
public class NamespaceException extends SDOMException {
   
   /**
    * Creates an instance of <code>NamespaceException</code> for an 
    * unspecified error.
    */
   public NamespaceException() {
      this(UNSPECIFIED_ERROR);   
   }
   
   
   /**
    * Creates an instance of <code>NamespaceException</code> for an 
    * unspecified error with the provided message.
    *
    * @param message an error message
    */
   public NamespaceException(String message) {
      this(message, UNSPECIFIED_ERROR);
   }
   
   
   /**
    * Creates an instance of <code>NamespaceException</code> for an 
    * error specified by its second argument and with the provided message.
    *
    * @param message an error message
    * @param err error code
    */
   public NamespaceException(String message, int err) {
      super(message);
      errorCode = err;
   }
   
   
   /**
    * Creates an instance of <code>NamespaceException</code> for an 
    * error specified by its argument.
    *
    * @param err error code
    */
   public NamespaceException(int err) {
      super();
      errorCode = err;
   }
   
   
   /**
    * Returns an int value specifying the error.
    */
   public int getErrorCode() {
      return errorCode;
   }
}
