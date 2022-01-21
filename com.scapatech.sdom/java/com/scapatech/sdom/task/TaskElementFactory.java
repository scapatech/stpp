package com.scapatech.sdom.task;


import com.scapatech.sdom.Attribute;
import com.scapatech.sdom.ElmtVal;
import com.scapatech.sdom.Namespace;
import com.scapatech.sdom.QName;
import com.scapatech.sdom.SDOMException;
import com.scapatech.sdom.Value;
import com.scapatech.sdom.utils.version.tasklang.VersionTable;
import com.scapatech.sdom.validate.ElementValidationTemplate;
import com.scapatech.sdom.validate.SyntaxException;


public class TaskElementFactory implements TaskElementNames {
    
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
    
    public static TaskElement createElement(String localName, Namespace ns, String version, boolean validating) 
                                                                        throws SDOMException {
        TaskElement nextElement = null;
        TaskElement parent = null;
        
        try {
            if (localName.equals( TaskElementNames.DATA )) {
                nextElement = new DataElement();
            } else if (localName.equals( TaskElementNames.IN )) {
                nextElement = new InElement(); 
            } else if (localName.equals( TaskElementNames.OUT )) {
                nextElement = new OutElement();  
            } else if (localName.equals( TaskElementNames.CALL )) {
                nextElement = new CallElement();  
            } else if (localName.equals( TaskElementNames.VARIANT )) {
                nextElement = new VariantElement(); 
            } else if (localName.equals( TaskElementNames.SAMPLED )) {
                nextElement = new SampledElement();
            } else if (localName.equals( TaskElementNames.PARAMETER )) {
                nextElement = new ParameterElement();  
            } else if (localName.equals( TaskElementNames.DESCRIBE )) {
                nextElement = new DescribeElement(); 
            } else if (localName.equals( TaskElementNames.WAIT )) {
                nextElement = new WaitElement(); 
            } else if (localName.equals( TaskElementNames.TIMER )) {
                nextElement = new TimerElement(); 
            } else if (localName.equals( TaskElementNames.STRING )) {
                nextElement = new StringElement();  
            } else if (localName.equals( TaskElementNames.PICKER )) {
                nextElement = new PickerElement(); 
            } else if (localName.equals( TaskElementNames.FIXED )) {
                nextElement = new FixedElement();  
            } else if (localName.equals( TaskElementNames.INDEX )) {
                nextElement = new IndexElement();  
            } else if (localName.equals( TaskElementNames.UNIFORM )) {
                nextElement = new UniformElement(); 
            } else if (localName.equals( TaskElementNames.GROUP )) {
                nextElement = new GroupElement(); 
            } else if (localName.equals( TaskElementNames.ITEM )) {
                nextElement = new ItemElement();
            } else if (localName.equals( TaskElementNames.CALCULATION )) {
                nextElement = new CalculationElement();
            } else if (localName.equals( TaskElementNames.OPERATOR )) {
                nextElement = new OperatorElement(); 
            } else if (localName.equals( TaskElementNames.UNIQUE )) {
                nextElement = new UniqueElement(); 
            } else if (localName.equals( TaskElementNames.MARK )) {
                nextElement = new MarkElement();  
            } else if (localName.equals( TaskElementNames.DECLARE )) {
                nextElement = new DeclareElement();  
            } else if (localName.equals( TaskElementNames.EXECUTE )) {
                nextElement = new ExecuteElement();  
            } else if (localName.equals( TaskElementNames.USECASE )) {
                nextElement = new UsecaseElement();  
            } else if (localName.equals( TaskElementNames.EMBED )) {
                nextElement = new EmbedElement(); 
            } else if (localName.equals( TaskElementNames.TASK_SEQUENTIAL )) {
                nextElement = new Task_SequentialElement(); 
            } else if (localName.equals( TaskElementNames.TEST_SEQUENTIAL )) {
                nextElement = new Test_SequentialElement();                  
            } else {
                // we will assume that this is an complexFieldElement;
                // no guarantee  though that this is true
                //throw new SyntaxException("");
                nextElement = new ComplexFieldElement(new QName(localName, ns)); 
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
                TaskValidationTemplate.getValidationTemplate(nextElement, VersionTable.getVersion(version));
        String[] validAttributes = t.getValidAttributes();
        String[] defaultAttributeValues = t.getDefaultAttributeValues();
        Attribute attr;
        
        if (defaultAttributeValues != null) {
        	for (int i = 0; i < defaultAttributeValues.length; i++) {
           		if (defaultAttributeValues[i] != null) {
              		attr = createAttribute(validAttributes[i], ns, defaultAttributeValues[i]);
              		nextElement.addAttribute(attr);
           		}
        	}
        }
        
        return nextElement;
    } 
}