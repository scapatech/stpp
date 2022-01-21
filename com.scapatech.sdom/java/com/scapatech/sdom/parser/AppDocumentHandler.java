package com.scapatech.sdom.parser;

import java.util.ArrayList;
import java.util.List;

import org.xml.sax.SAXException;

import com.scapatech.sdom.*;
import com.scapatech.sdom.app.*;
import com.scapatech.sdom.utils.version.UnsupportedVersionException;


class AppDocumentHandler extends XMLDocumentHandler {
    
    public void startDocument() throws SAXException {
        // create a new document instance and set the current validation made (ON/OFF)
        //System.out.println("GOT TO HANDLER!!!!!!!!!!!!!!!!!!!!!");
        openTags = new ArrayList();
        try {
           doc = new AppDoc(validation_On); 
           characterBuffer = new StringBuffer();
        } catch(SDOMException ex) {
        	  ex.printStackTrace();
           throw new SAXException(ex.getMessage());   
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
        
        //System.out.print("   >>> ln: "+localName+"; ns: "+ns+"; qn: "+qn);
                
        try {
            if (localName.equals( AppElementNames.ARGUMENT )) {
                parent = (Element)openTags.get(0);
                nextElement = new ArgumentElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.PROCEDURE )) {
                parent = (Element)openTags.get(0);
                nextElement = new ProcedureElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.DESCRIBE )) {
                parent = (Element)openTags.get(0);
                nextElement = new DescribeElement(parent);  
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.INVOKE )) {
                parent = (Element)openTags.get(0);
                nextElement = new InvokeElement(parent);  
                parent.addChild(nextElement);               
            } else if (localName.equals( AppElementNames.COLLATOR )) {
                parent = (Element)openTags.get(0);
                nextElement = new CollatorElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.MEDIATOR )) {
                parent = (Element)openTags.get(0);
                nextElement = new MediatorElement(parent);
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.COLLATOR_REF )) {
                parent = (Element)openTags.get(0);
                nextElement = new CollatorRefElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.MEDIATOR_REF )) {
                parent = (Element)openTags.get(0);
                nextElement = new MediatorRefElement(parent);
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.INVOKE2 )) {
                parent = (Element)openTags.get(0);
                nextElement = new Invoke2Element(parent);  
                parent.addChild(nextElement);               
            } else if (localName.equals( AppElementNames.CATEGORY )) {
                parent = (Element)openTags.get(0);
                nextElement = new CategoryElement(parent);  
                parent.addChild(nextElement);               
            } else if (localName.equals( AppElementNames.MEMBER )) {
                parent = (Element)openTags.get(0);
                nextElement = new MemberElement(parent);  
                parent.addChild(nextElement);               
            } else if (localName.equals( AppElementNames.UI_NODE )) {
                parent = (Element)openTags.get(0);
                nextElement = new UINodeElement(parent);  
                parent.addChild(nextElement);               
            } else if (localName.equals( AppElementNames.PARAMETER )) {
                parent = (Element)openTags.get(0);
                nextElement = new ParameterElement(parent);  
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.CONTEXT )) {
                parent = (Element)openTags.get(0);
                nextElement = new ContextElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.MESSAGE )) {
                parent = (Element)openTags.get(0);
                nextElement = new MessageElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.CONVERTER )) {
                parent = (Element)openTags.get(0);
                nextElement = new ConverterElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.INFORMATION )) {
                parent = (Element)openTags.get(0);
                nextElement = new InformationElement(parent);  
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.IDENTIFIER )) {
                parent = (Element)openTags.get(0);
                nextElement = new IdentifierElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.PRIMITIVE )) {
                parent = (Element)openTags.get(0);
                nextElement = new PrimitiveElement(parent);  
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.MINVALUE )) {
                parent = (Element)openTags.get(0);
                nextElement = new MinValueElement(parent);  
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.MAXVALUE )) {
                parent = (Element)openTags.get(0);
                nextElement = new MaxValueElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.ENUM )) {
                parent = (Element)openTags.get(0);
                nextElement = new EnumElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.FIXED )) {
                parent = (Element)openTags.get(0);
                nextElement = new FixedElement(parent);
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.COMPLEX )) {
                parent = (Element)openTags.get(0);
                nextElement = new ComplexElement(parent);
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.FIELD )) {
                parent = (Element)openTags.get(0);
                nextElement = new FieldElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.DEPRECATED )) {
                parent = (Element)openTags.get(0);
                nextElement = new DeprecatedElement(parent); 
                parent.addChild(nextElement);
            } else if (localName.equals( AppElementNames.APPLICATION )) {
                parent = null; //!!!!!!!!!!!!!!!!!!!!!!!!
                nextElement = new ApplicationElement(parent);  
                doc.setDocumentElement(nextElement);
            } else {
                // unrecognized Element
                throw new ParseException("");
            } 
        } catch(ArrayIndexOutOfBoundsException ex) {
           ex.printStackTrace();
           throw new ParseException(ex.getMessage());   
        } catch(SDOMException ex) {
           ex.printStackTrace();
           throw new ParseException(ex.getMessage());   
        }
        
        if (nextElement != null) {
           nextElement.setSyntacticValidation(validation_On);   
        }
        
        //System.out.println(" ... DONE");
        
        return nextElement;
    }
    
}
