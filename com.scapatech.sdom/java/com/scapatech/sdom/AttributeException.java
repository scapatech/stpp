package com.scapatech.sdom;


/**
 * Custom Exception thrown when creating or processing <code>Attribute</code>
 * objects.
 *
 * @see com.scapatech.sdom.Attribute
 */
public class AttributeException extends SDOMException {
   
   /**
    * Creates an instance of <code>AttributeException</code> for an 
    * unspecified error.
    */
   public AttributeException() {
      this(UNSPECIFIED_ERROR);
   }
   
   
   /**
    * Creates an instance of <code>AttributeException</code> for an 
    * unspecified error with the provided message.
    *
    * @param message an error message
    */
   public AttributeException(String message) {
      this(message, UNSPECIFIED_ERROR);
   }
   
   
   /**
    * Creates an instance of <code>AttributeException</code> for an 
    * error specified by its second argument and with the provided message.
    *
    * @param message an error message
    * @param err error code
    */
   public AttributeException(String message, int err) {
      super(message);
      errorCode = err;
   }
   
   
   /**
    * Creates an instance of <code>AttributeException</code> for an 
    * error specified by its argument.
    *
    * @param err error code
    */
   public AttributeException(int err) {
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
