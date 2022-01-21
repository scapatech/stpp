package com.scapatech.sdom.validate;


import com.scapatech.sdom.SDOMException;


/**
 * Custom Exception thrown when creating or processing <code>QName</code>
 * objects.
 *
 */
public class ValidatorException extends SDOMException {
   
   /**
    * Creates an instance of <code>SyntaxException</code> for an 
    * unspecified error.
    */
   public ValidatorException() {
      this(UNSPECIFIED_ERROR);   
   }
   
   
   /**
    * Creates an instance of <code>SyntaxException</code> for an 
    * unspecified error with the provided message.
    *
    * @param message an error message
    */
   public ValidatorException(String message) {
      this(message, UNSPECIFIED_ERROR);
   }
   
   
   /**
    * Creates an instance of <code>SyntaxException</code> for an 
    * error specified by its second argument and with the provided message.
    *
    * @param message an error message
    * @param err error code
    */
   public ValidatorException(String message, int err) {
      super(message);
      errorCode = err;
   }
   
   
   /**
    * Creates an instance of <code>SyntaxException</code> for an 
    * error specified by its argument.
    *
    * @param err error code
    */
   public ValidatorException(int err) {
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
