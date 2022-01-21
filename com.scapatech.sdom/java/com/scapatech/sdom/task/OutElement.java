package com.scapatech.sdom.task;


import com.scapatech.sdom.*;
import com.scapatech.sdom.validate.SyntacticValidator;
import com.scapatech.sdom.validate.SyntaxException;
import com.scapatech.sdom.validate.ValidatorException;

import com.scapatech.sdom.type.TypeFactory;


/**
 * 
 */
public class OutElement extends TaskElement {
   private static QName impliedName;
   static {
       try {
          impliedName = new QName(TaskElementNames.OUT); 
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
   public OutElement() throws SDOMException {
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
   public OutElement(Element parent) throws SDOMException {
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
    private OutElement(QName name, Element parent) throws SDOMException {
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
            SyntacticValidator ev = TaskValidatorFactory.getSyntacticValidator(this, getVersionNumber());
            ev.validate(this, attr);
        } catch(ValidatorException ex) {
            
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
    
    
    //////////////////////////////////////////CONVENIENCE METHODS
    
    public boolean isOfStringType() {
        // determine the type first
        String type;
        Attribute dataTypeAttr = getParent().getAttributeByName(TaskAttributeNames.DATA_TYPE);
        Attribute outTypeAttr = getAttributeByName(TaskAttributeNames.OUT_TYPE);
        // we won't bother whether they are the same, but they should be
        
        if ((dataTypeAttr == null) && (outTypeAttr == null)) {
           return true;    
        } else {
           if (dataTypeAttr == null) {
              type = outTypeAttr.getValue();
           } else {
              type = dataTypeAttr.getValue();
           }
           
           if (type.equals(TypeFactory.STRING)) {
              return true;
           } else {
              return false;
           }
        }
    }
    
    public boolean isOfPrimitiveType() {
        // determine the type first
        String type;
        Attribute dataTypeAttr = getParent().getAttributeByName(TaskAttributeNames.DATA_TYPE);
        Attribute outTypeAttr = getAttributeByName(TaskAttributeNames.OUT_TYPE);
        // we won't bother whether they are the same, but they should be
        
        if ((dataTypeAttr == null) && (outTypeAttr == null)) {
           return true;    
        } else {
           if (dataTypeAttr == null) {
              type = outTypeAttr.getValue();
           } else {
              type = dataTypeAttr.getValue();
           }
           
           if (type.equals(TypeFactory.BYTE)) {
              return true;
           } else if (type.equals(TypeFactory.SHORT)) {
              return true;
           } else if (type.equals(TypeFactory.INT)) {
              return true;
           } else if (type.equals(TypeFactory.LONG)) {
              return true;
           } else if (type.equals(TypeFactory.FLOAT)) {
              return true;
           } else if (type.equals(TypeFactory.DOUBLE)) {
              return true;
           } else if (type.equals(TypeFactory.BOOLEAN)) {
              return true;
           } else if (type.equals(TypeFactory.CHAR)) {
              return true;
           } else {
              return false;
           } 
        }
    }
    
    public boolean isOfComplexType() {
        return !isOfPrimitiveType();   
    }
    
    public boolean removeNestedStringElements() throws SDOMException {
        if (!hasChildren()) {
           return false;
        } else if (!isOfStringType()) {
           return false;
        } else {
           java.util.List ls = getElementsByTagName(TaskElementNames.STRING);
           if (ls.size() != getChildCount()) {
              // there is either nesting here or tags other than <string>, in 
              // the latter case we might have a complex type, in the former
              // we actually have a syntax error, but this is not our concern 
              // here
              return false; 
           } else if (ls.size() == 0) {
              return false;
           } else {
              StringBuffer val = new StringBuffer();
              ElmtVal nextVal;
              for (int i = 0; i < ls.size(); i++) {
                 val.append( ((Element)ls.get(i)).getElmtVal().getValueString() ); 
              }
              
              removeAllChildren();
              ElmtVal newVal = new ElmtVal();
              newVal.setValue(val);
              setElmtVal( newVal );
              
              return true;
           }
        }
    }
}
