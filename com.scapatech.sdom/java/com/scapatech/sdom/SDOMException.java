package com.scapatech.sdom;

/**
 * Custom Exception thrown when creating or processing <code>SDOM</code>
 * objects.
 *
 */
public abstract class SDOMException extends Exception {
   protected int    errorCode       = 0;
   protected String errorMessage    = "";
   
   /** Error code for unspecified errors. */
   public static final int UNSPECIFIED_ERROR     =  0;
   /** Error code for exceptions thrown when dealing with invalid Qnames of attributes. */
   public static final int INVALID_QNAME         = -1;
   /** Error code for exceptions thrown when dealing with an invalid parent element of an attribute. */
   public static final int INVALID_ELEMENT       = -2;
   /** Error code for exceptions thrown when dealing with attributes invalid 
    * in the context of a TaskElement. */
   public static final int INVALID_ATTRIBUTE     = -3;
   /** Error code for exceptions thrown when trying to create mixed content for
    *  a TaskElement. */
   public static final int MIXED_CONTENT     = -4;
   /** Error code for exceptions thrown when dealing with an invalid URI of a Namespace. */
   public static final int INVALID_URI = -5;
   /** Error code for exceptions thrown when dealing with an invalid prefix of a Namespace. */
   public static final int INVALID_PREFIX = -6;
   /** Error code for exceptions thrown when dealing with invalid local parts of a QName. */
   public static final int INVALID_LOCALNAME = -7;
   /** Error code for exceptions thrown when dealing with invalid namespaces of a QName. */
   public static final int INVALID_NAMESPACE = -8;
   
   
   /**
    * Creates an instance of <code>SDOMException</code> for an 
    * unspecified error.
    */
   public SDOMException() {
      this(UNSPECIFIED_ERROR);
   }
   
   
   /**
    * Creates an instance of <code>SDOMException</code> for an 
    * unspecified error with the provided message.
    *
    * @param message an error message
    */
   public SDOMException(String message) {
      this(message, UNSPECIFIED_ERROR);
   }
   
   
   /**
    * Creates an instance of <code>SDOMException</code> for an 
    * error specified by its second argument and with the provided message.
    *
    * @param message an error message
    * @param err error code
    */
   public SDOMException(String message, int err) {
      this(err);
      setErrorMessage(message);
   }
   
   
   /**
    * Creates an instance of <code>SDOMException</code> for an 
    * error specified by its argument.
    *
    * @param err error code
    */
   public SDOMException(int err) {
      super();
      setErrorCode(err);
   }
   
   
   /**
    * Returns an int value specifying the error.
    */
   public int getErrorCode() {
      return errorCode;
   }
   
   protected final void setErrorMessage(String e) {
       errorMessage = e;
   }
   
   protected final void setErrorCode(int e) {
       errorCode = e;
   }
   
   public final String getMessage() {
       return errorMessage;
   }
}
