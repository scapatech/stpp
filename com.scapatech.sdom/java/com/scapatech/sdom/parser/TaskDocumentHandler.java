package com.scapatech.sdom.parser;

import java.util.ArrayList;
import java.util.List;

import org.xml.sax.SAXException;

import com.scapatech.sdom.*;
import com.scapatech.sdom.task.*;
import com.scapatech.sdom.utils.version.UnsupportedVersionException;


/**
 *	@author		Stefan Daume, Steven McGovern etc..
 *	@version	2.0, 04/11/03
 **/
class TaskDocumentHandler extends XMLDocumentHandler {
    
    public void startDocument() throws SAXException {
        // create a new document instance and set the current validation made (ON/OFF)
        openTags = new ArrayList();
        try {
           doc = new TaskDoc(validation_On); 
           characterBuffer = new StringBuffer();
        } catch(SDOMException ex) {
           throw new SAXException("");   
        }
    }
    
    
    public XMLDoc getParsedDoc() throws ParseException {
    	// do the decoding here
    	Element docElement = doc.getDocumentElement();
    	String baseVersion = docElement.getAttributeValue("baseVersion");
    	try {
    		XMLCharacterHandler xch = 
    			XMLCharacterHandlerFactory.getXMLCharacterHandler(baseVersion);
    		decodeElement(docElement, xch);	
    	} catch(UnsupportedVersionException ex) {
    		throw new ParseException(ex.getMessage());	
    	}
    	
        return doc;   
    }
    
    
    private void decodeElement(Element e, XMLCharacterHandler xch) throws ParseException {
    	if (e.hasChildren()) {
    		List children = e.getChildren();
    		for (int i = 0; i < children.size(); i++) {
    			decodeElement((Element)children.get(i), xch);	
    		}
    	} else if (e.hasValue()) {
    		ElmtVal elementVal = e.getElmtVal();
    		String decodedElementVal = xch.decodeElementValue(elementVal.getValueString());
    		elementVal.setValue(decodedElementVal);
    	}
    }
    
    
    
    protected Element createElementForTag(String localName, Namespace ns, QName qn) throws SDOMException {
        Element nextElement = null;
        Element parent = null;
                
        try {
            if (localName.equals( TaskElementNames.DATA )) {
                parent = (Element)openTags.get(0);
                nextElement = new DataElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.IN )) {
                parent = (Element)openTags.get(0);
                nextElement = new InElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.OUT )) {
                parent = (Element)openTags.get(0);
                nextElement = new OutElement(parent);  
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.CALL )) {
                parent = (Element)openTags.get(0);
                nextElement = new CallElement(parent);  
                parent.addChild(nextElement);               
            } else if (localName.equals( TaskElementNames.VARIANT )) {
                parent = (Element)openTags.get(0);
                nextElement = new VariantElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.SAMPLED )) {
                parent = (Element)openTags.get(0);
                nextElement = new SampledElement(parent);
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.PARAMETER )) {
                parent = (Element)openTags.get(0);
                nextElement = new ParameterElement(parent);  
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.DESCRIBE )) {
                parent = (Element)openTags.get(0);
                nextElement = new DescribeElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.WAIT )) {
                parent = (Element)openTags.get(0);
                nextElement = new WaitElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.TIMER )) {
                parent = (Element)openTags.get(0);
                nextElement = new TimerElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.STRING )) {
                parent = (Element)openTags.get(0);
                nextElement = new StringElement(parent);  
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.PICKER )) {
                parent = (Element)openTags.get(0);
                nextElement = new PickerElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.FIXED )) {
                parent = (Element)openTags.get(0);
                nextElement = new FixedElement(parent);  
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.INDEX )) {
                parent = (Element)openTags.get(0);
                nextElement = new IndexElement(parent);  
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.UNIFORM )) {
                parent = (Element)openTags.get(0);
                nextElement = new UniformElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.GROUP )) {
                parent = (Element)openTags.get(0);
                nextElement = new GroupElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.ITEM )) {
                parent = (Element)openTags.get(0);
                nextElement = new ItemElement(parent);
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.CALCULATION )) {
                parent = (Element)openTags.get(0);
                nextElement = new CalculationElement(parent);
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.OPERATOR )) {
                parent = (Element)openTags.get(0);
                nextElement = new OperatorElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.UNIQUE )) {
                parent = (Element)openTags.get(0);
                nextElement = new UniqueElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.MARK )) {
                parent = (Element)openTags.get(0);
                nextElement = new MarkElement(parent);  
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.DECLARE )) {
                parent = (Element)openTags.get(0);
                nextElement = new DeclareElement(parent);  
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.EXECUTE )) {
                parent = (Element)openTags.get(0);
                nextElement = new ExecuteElement(parent);  
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.EMBED )) {
                parent = (Element)openTags.get(0);
                nextElement = new EmbedElement(parent);  
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.TASK_SEQUENTIAL )) {
                parent = (Element)openTags.get(0);
                nextElement = new Task_SequentialElement(parent);  
                parent.addChild(nextElement);
            } else if (localName.equals( TaskElementNames.TEST_SEQUENTIAL )) {
                parent = (Element)openTags.get(0);
                nextElement = new Test_SequentialElement(parent);  
                parent.addChild(nextElement); 
            } else if (localName.equals( TaskElementNames.USECASE )) {
                parent = null; //!!!!!!!!!!!!!!!!!!!!!!!!
                nextElement = new UsecaseElement(parent);  
                doc.setDocumentElement(nextElement);
            } else if (   ((parent = (Element)openTags.get(0)) != null)
                       && (   (parent instanceof InElement)
                           || (parent instanceof OutElement)
                           || (parent instanceof SampledElement)
                           || (parent instanceof VariantElement)                           
                           || (parent instanceof ComplexFieldElement)
                          )
                       ) {
                nextElement = new ComplexFieldElement(new QName(localName, ns), parent);
                parent.addChild(nextElement);
            } else {
                // unrecognized Element
                System.out.println("Tried to create element for >>"+localName+"<<");
                throw new ParseException("");
            } 
        } catch(ArrayIndexOutOfBoundsException ex) {
           System.out.println("Tried to create element for >>"+localName+"<<");
           ex.printStackTrace();
            
           throw new ParseException("");   
        } catch(SDOMException ex) 
        {
           ex.printStackTrace();
           throw new ParseException(ex.getMessage());
        }
        
        if (nextElement != null) {
           nextElement.setSyntacticValidation(validation_On);   
        }
        
        return nextElement;
    }
    
}
