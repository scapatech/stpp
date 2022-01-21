package com.scapatech.sdom.app;


import com.scapatech.sdom.Attribute;
import com.scapatech.sdom.ElmtVal;
import com.scapatech.sdom.Namespace;
import com.scapatech.sdom.QName;
import com.scapatech.sdom.SDOMException;
import com.scapatech.sdom.Value;
import com.scapatech.sdom.utils.version.tasklang.VersionTable;
import com.scapatech.sdom.validate.ElementValidationTemplate;
import com.scapatech.sdom.validate.SyntaxException;


class AppElementFactory implements AppElementNames {
    
    public static Attribute createAttribute(String localName, Namespace ns, String value)
                                                                throws SDOMException {
        Attribute a = new Attribute(new QName(localName, ns), value);
        return a;
    }
    
    public static Value createElementValue(String value) throws SDOMException {
        ElmtVal ev = new ElmtVal();
        ev.setValue(value);
        return ev;
    }
    
    public static AppElement createElement(String localName, Namespace ns, String version, boolean validating) 
                                                                        throws SDOMException {
        AppElement nextElement = null;
        AppElement parent = null;
        
        try {
            if (localName.equals( AppElementNames.APPLICATION )) {
                nextElement = new ApplicationElement();
            } else if (localName.equals( AppElementNames.DESCRIBE )) {
                nextElement = new DescribeElement(); 
            } else if (localName.equals( AppElementNames.DEPRECATED )) {
                nextElement = new DeprecatedElement(); 
            } else if (localName.equals( AppElementNames.INVOKE )) {
                nextElement = new InvokeElement();  
            } else if (localName.equals( AppElementNames.COLLATOR )) {
                nextElement = new CollatorElement();  
            } else if (localName.equals( AppElementNames.MEDIATOR )) {
                nextElement = new MediatorElement(); 
            } else if (localName.equals( AppElementNames.COLLATOR_REF )) {
                nextElement = new CollatorRefElement();  
            } else if (localName.equals( AppElementNames.MEDIATOR_REF )) {
                nextElement = new MediatorRefElement(); 
            } else if (localName.equals( AppElementNames.CONTEXT )) {
                nextElement = new ContextElement();
            } else if (localName.equals( AppElementNames.PARAMETER )) {
                nextElement = new ParameterElement();  
            } else if (localName.equals( AppElementNames.PROCEDURE )) {
                nextElement = new ProcedureElement(); 
            } else if (localName.equals( AppElementNames.ARGUMENT )) {
                nextElement = new ArgumentElement(); 
            } else if (localName.equals( AppElementNames.MESSAGE )) {
                nextElement = new MessageElement(); 
            } else if (localName.equals( AppElementNames.CONVERTER )) {
                nextElement = new ConverterElement();  
            } else if (localName.equals( AppElementNames.INFORMATION )) {
                nextElement = new InformationElement(); 
            } else if (localName.equals( AppElementNames.IDENTIFIER )) {
                nextElement = new IdentifierElement();  
            } else if (localName.equals( AppElementNames.PRIMITIVE )) {
                nextElement = new PrimitiveElement();  
            } else if (localName.equals( AppElementNames.MINVALUE )) {
                nextElement = new MinValueElement(); 
            } else if (localName.equals( AppElementNames.MAXVALUE )) {
                nextElement = new MaxValueElement(); 
            } else if (localName.equals( AppElementNames.ENUM )) {
                nextElement = new EnumElement();
            } else if (localName.equals( AppElementNames.FIXED )) {
                nextElement = new FixedElement();
            } else if (localName.equals( AppElementNames.COMPLEX )) {
                nextElement = new ComplexElement(); 
            } else if (localName.equals( AppElementNames.FIELD )) {
                nextElement = new FieldElement(); 
            } else {
                // unrecognized element
                throw new SyntaxException("");
            } 
        } catch(ArrayIndexOutOfBoundsException ex) {
           throw new SyntaxException("");   
        } catch(SDOMException ex) {
           ex.printStackTrace();
           throw ex;   
        }
        
        // set the validation policy and the namespace
        if (nextElement != null) {
           nextElement.setSyntacticValidation(validating);
           nextElement.setNamespace(ns);
        }
        
        // now create attributes that have default values defined in the template
        // get the validation template and create attributes with default values
        ElementValidationTemplate t = 
                AppValidationTemplate.getValidationTemplate(nextElement, VersionTable.getVersion(version));
        String[] validAttributes = t.getValidAttributes();
        String[] defaultAttributeValues = t.getDefaultAttributeValues();
        Attribute attr;
        for (int i = 0; i < defaultAttributeValues.length; i++) {
           if (defaultAttributeValues[i] != null) {
              attr = createAttribute(validAttributes[i], ns, defaultAttributeValues[i]);
              nextElement.addAttribute(attr);
           }
        }
        
        return nextElement;
    } 
}
