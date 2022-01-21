package com.scapatech.sdom.task;


import com.scapatech.sdom.*;
import com.scapatech.sdom.validate.SyntacticValidator;
import com.scapatech.sdom.validate.SyntaxException;
import com.scapatech.sdom.validate.ValidatorException;



/**
 * 
 */
public class UsecaseElement extends TaskElement {
   private static QName impliedName;
   static {
       try {
          impliedName = new QName(TaskElementNames.USECASE); 
       } catch(SDOMException ex) {
          impliedName = null;
       }
   }
   
   /**
    * Creates an instance of <code>ProcedureElement</code>. The QName is implied
    * and is set internally. The parent eleemnt will be set to null thus this 
    * constructor creates an orphaned element. 
    *
    * @exception com.scapatech.SDOMException if an error occurs during initialisation
    */
   public UsecaseElement() throws SDOMException {
       this(impliedName, null);
   }
   
   /**
    * Creates an instance of <code>ProcedureElement</code>. The QName is implied
    * and is set internally. The parent eleemnt will be set to null thus this 
    * constructor creates an orphaned element. 
    *
    * @param parent a <code>Element</code> object which represents the parent
    *        element of the element represented by this object; null if the 
    *        represented element does not have a parent element (the document
    *        element in an XML file).
    * @exception com.scapatech.SDOMException if an error occurs during initialisation
    */
   public UsecaseElement(Element parent) throws SDOMException {
       this(impliedName, parent);
   }

   /**
    * Creates an instance of <code>ApplicationElement</code>.
    *
    * @param name a <code>QName</code> object representing the fully qualified 
    *        name of the XML element represented by this object.
    * @param parent a <code>Element</code> object which represents the parent
    *        element of the element represented by this object; null if the 
    *        represented element does not have a parent element (the document
    *        element in an XML file).
    * @exception com.scapatech.SDOMException if the QName is null; inheriting
    *            classes may throw this exception if the supplied QName is not 
    *            correct in the context of the implementing class
    */
    private UsecaseElement(QName name, Element parent) throws SDOMException {
        super(name, parent);   
    }
    
    
    /**
     *
     *
     * @param child the Element representing the new child that needs to be processed.
     */
    public void validateSyntax(Element child) throws SyntaxException {
        try {
            SyntacticValidator ev = TaskValidatorFactory.getSyntacticValidator(this, getVersionNumber());
            ev.validate(this, child);
        } catch(ValidatorException ex) {
            
        }
    }
    
    
    /**
     *
     */
    public void validateSyntax(Attribute attr) throws SyntaxException {
        try {
            if (attr.getQName().getLocalName().equals(TaskAttributeNames.USECASE_BASEVERSION)) {
               //System.out.println("changing version info to "+attr.getValue());
               this.setVersionNumber(attr.getValue());
            }
            
            SyntacticValidator ev = TaskValidatorFactory.getSyntacticValidator(this, getVersionNumber());
            ev.validate(this, attr);
        } catch(ValidatorException ex) {
            ex.printStackTrace();
        } catch(NullPointerException ex) {
            ex.printStackTrace();
        }
    }

    
    /**
     *
     */
    public void validateSyntax(Value val) throws SyntaxException {
        try {
            SyntacticValidator ev = TaskValidatorFactory.getSyntacticValidator(this, getVersionNumber());
            ev.validate(this, val);
        } catch(ValidatorException ex) {
            
        }
    }
    
    
}
