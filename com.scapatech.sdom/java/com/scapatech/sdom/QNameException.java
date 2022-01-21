package com.scapatech.sdom;



/**
 * Custom Exception thrown when creating or processing <code>QName</code>
 * objects.
 *
 */
public class QNameException extends SDOMException {
   
   /**
    * Creates an instance of <code>QNameException</code> for an 
    * unspecified error.
    */
   public QNameException() {
      this(UNSPECIFIED_ERROR);   
   }
   
   
   /**
    * Creates an instance of <code>QNameException</code> for an 
    * unspecified error with the provided message.
    *
    * @param message an error message
    */
   public QNameException(String message) {
      this(message, UNSPECIFIED_ERROR);
   }
   
   
   /**
    * Creates an instance of <code>QNameException</code> for an 
    * error specified by its second argument and with the provided message.
    *
    * @param message an error message
    * @param err error code
    */
   public QNameException(String message, int err) {
      super(message);
      errorCode = err;
   }
   
   
   /**
    * Creates an instance of <code>QNameException</code> for an 
    * error specified by its argument.
    *
    * @param err error code
    */
   public QNameException(int err) {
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
