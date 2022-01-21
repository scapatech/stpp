package com.scapatech.sdom.validate;


import java.util.ResourceBundle;
import java.util.Locale;

import com.scapatech.sdom.Element;
import com.scapatech.sdom.Attribute;
import com.scapatech.sdom.Value;
import com.scapatech.sdom.SDOMException;

/**
 * Custom Exception thrown when creating or processing <code>QName</code>
 * objects.
 *
 */
public class SyntaxException extends SDOMException {
   /** Error code for unspecified errors. */
   public static final int UNSPECIFIED_ERROR            =  0;
   public static final int INVALID_VALUE_UNDEFINED      = 101;
   /** Error code for exceptions thrown when dealing with an invalid parent element of an attribute. */
   public static final int INVALID_ELEMENT              = 102;
   /** Error code for exceptions thrown when dealing with attributes invalid in the context of a TaskElement. */
   public static final int INVALID_ATTRIBUTE            = 103;
   public static final int INVALID_VALUE_MIXED_CONTENT  = 104;
   public static final int INVALID_ELEMENT_VALUE_ONLY   = 105;
   public static final int INVALID_ELEMENT_TOO_MANY     = 106;
   /** Error code for exceptions thrown when dealing with invalid local parts of a QName. */
   public static final int INVALID_LOCALNAME        = 107;
   /** Error code for exceptions thrown when dealing with invalid namespaces of a QName. */
   public static final int INVALID_NAMESPACE        = 108;
   /** Error code for exceptions thrown when dealing with an invalid URI of a Namespace. */
   public static final int INVALID_URI              = 109;
   /** Error code for exceptions thrown when dealing with an invalid prefix of a Namespace. */
   public static final int INVALID_PREFIX           = 110;
   
   /** Error code for exceptions thrown when trying to create mixed content for a TaskElement. */
   public static final int MIXED_CONTENT  = 111;
   /** Error code for exceptions thrown when dealing with invalid Qnames of attributes. */
   public static final int INVALID_QNAME            = 112;
    
   private static String startText  = "Syntax validation exception in:\n",
                         error      = "ERROR ",
                         occText1   = "Occurred while adding ",
                         occText2   = " to element ";    
   
   /**
    * Creates an instance of <code>SyntaxException</code> for the 
    * specified error, element.
    */
   public SyntaxException(Element parent, Element child, int errorCode) {
       this(errorCode);
       setErrorMessage( 
                createMessageString(parent, 
                                    "element", 
                                    child.getQName().getQualifiedName(),
                                    errorCode) 
       );
   }
   
   /**
    * Creates an instance of <code>SyntaxException</code> for the 
    * specified error, element.
    */
   public SyntaxException(Element parent, Value value, int errorCode) {
       this(errorCode);
       setErrorMessage( 
                createMessageString(parent, 
                                    "value", 
                                    value.getValueString(),
                                    errorCode) 
       );
   }
   
   /**
    * Creates an instance of <code>SyntaxException</code> for the 
    * specified error, element.
    */
   public SyntaxException(Element parent, Attribute attr, int errorCode) {
       this(errorCode);
       setErrorMessage( 
                createMessageString(parent, 
                                    "attribute", 
                                    attr.getQName().getQualifiedName(),
                                    errorCode) 
       );
   }
   
   
   private String createMessageString(Element parent, String addedEntityType, 
                                      String entityName, int errCode) {
       StringBuffer e = new StringBuffer();
       
       ResourceBundle bundle = ResourceBundle.getBundle("com.scapatech.sdom.SyntaxErrorCodeMessages", new Locale("en", "uk"));
       String errType, errText;
       if ((errType = bundle.getString(""+errCode+"_description")) == null) {
          errType = "";
       } 
       if ((errText = bundle.getString(""+errCode+"_usertext")) == null) {
          errText = "";
       } 
       
       e.append(startText);
       e.append(parent.getClass().getName());
       e.append(". \n\n");
       e.append(error);
       e.append(errorCode);
       e.append(": ");
       e.append(errType);
       e.append("\n\n");
       e.append(occText1);
       e.append(" ");
       e.append(addedEntityType);
       e.append(" \"");
       e.append(entityName);
       e.append("\" to\n");
       e.append("element \"");
       e.append(parent.getQName().getQualifiedName());
       e.append("\".\n\n");
       e.append(errText);
       
       return e.toString();
   }
   

   /**
    * Creates an instance of <code>SyntaxException</code> for an 
    * unspecified error.
    */
   public SyntaxException() {
      this(UNSPECIFIED_ERROR);   
   }
   
   
   /**
    * Creates an instance of <code>SyntaxException</code> for an 
    * unspecified error with the provided message.
    *
    * @param message an error message
    */
   public SyntaxException(String message) {
      this(message, UNSPECIFIED_ERROR);
   }
   
   
   /**
    * Creates an instance of <code>SyntaxException</code> for an 
    * error specified by its second argument and with the provided message.
    *
    * @param message an error message
    * @param err error code
    */
   public SyntaxException(String message, int err) {
      super(message, err);
   }
   
   
   /**
    * Creates an instance of <code>SyntaxException</code> for an 
    * error specified by its argument.
    *
    * @param err error code
    */
   public SyntaxException(int err) {
      super(err);
   }
   
   
   /**
    * Returns an int value specifying the error.
    */
   public int getErrorCode() {
      return errorCode;
   }
}
