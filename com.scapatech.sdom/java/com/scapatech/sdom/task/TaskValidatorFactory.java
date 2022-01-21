package com.scapatech.sdom.task;


import com.scapatech.sdom.*;
import java.util.List;
import java.util.ArrayList;
import com.scapatech.sdom.validate.ElementValidationTemplate;
import com.scapatech.sdom.validate.SyntacticValidator;
import com.scapatech.sdom.validate.ValidatorException;
import com.scapatech.sdom.validate.SyntaxException;
import com.scapatech.sdom.validate.ValidatorFactory;
import com.scapatech.sdom.utils.version.tasklang.VersionTable;
import com.scapatech.sdom.utils.version.UnsupportedVersionException;


/**
 *	@author		Stefan Daume, Steven McGovern etc..
 *	@version	2.0, 04/11/03
 **/
class TaskValidatorFactory implements ValidatorFactory {
    //private static final VersionTable vt;
    private static final GenericTaskElementValidator validator =
                                    new GenericTaskElementValidator();
    private static TaskValidatorFactory privateFactory = 
                                    new TaskValidatorFactory();
                                    
   
    private TaskValidatorFactory() {}
   
    public ValidatorFactory getFactoryInstance() throws ValidatorException {
        return privateFactory;   
    }
   
    public SyntacticValidator getSyntacticValidatorInstance(
                                                Element e,
                                                String version       ) 
                                                    throws ValidatorException {
        try {
           return privateFactory.getSyntacticValidator((TaskElement)e, version); 
        } catch(ClassCastException ex) {
           ex.printStackTrace();
           throw new ValidatorException("Expected request for TaskElement validator.");
        }
    }
    
   
    private static boolean isConsistentVersion( short requestedVersion, 
                                                short currentVersion,
                                                boolean defaultUsed    ) {
        if (currentVersion == -1) { // maybe this should be null rather than -1
           validator.isAssumingDefault(defaultUsed);
           return true;  
        } else if (requestedVersion == currentVersion) {
           return true;   
        } else {
           if (!validator.isAssumingDefault()) {
              return false;
           } else {
              validator.isAssumingDefault(false);
              return true;
           }
        }
    }
    
    
   
    /**
     * Returns an instance of SyntacticValidator which in this case is a 
     * GenericAppElementValidator. This provides a generic validation mechanism 
     * for Elements, Attributes and Values. Validation requires a validation 
     * template to be set before this validator is returned. Which template
     * depends on the specific element to be validated.
     */
    protected static SyntacticValidator getSyntacticValidator(
                                                TaskElement e,
                                                String version       ) 
                                                    throws ValidatorException {
        short requestedVersion, currentVersion;
        boolean defaultUsed = false;
        
        try {
           if (version.length() == 0) {
              requestedVersion = VersionTable.getDefaultVersion();
              defaultUsed = true;
           } else {
              requestedVersion = VersionTable.getVersion(version);
           }
        } catch(UnsupportedVersionException ex) {
           throw new ValidatorException("Validation against version "+version+"requested. This is an unsupported version.");   
        }
        
        if (isConsistentVersion(requestedVersion, validator.getVersion(), defaultUsed)) {
           validator.setVersion(requestedVersion);
           //if (requestedVersion == Versions.V1_0) {
              validator.setValidationTemplate(
                            TaskValidationTemplate.getValidationTemplate(e, requestedVersion));
           //} else {
           //   throw new ValidatorException("Validation against version "+version+" failed. No validation information is available");    
           //}
        } else {
           throw new ValidatorException("Inconsistent version validation requested for "+e.getClass().getName());    
        }
        
        return validator;   
    }
     
}


class GenericTaskElementValidator implements SyntacticValidator {
    private ElementValidationTemplate t;
    private boolean assumedDefault = false;
    private short v = -1;
            
    public void setValidationTemplate(ElementValidationTemplate template) {
        t = template;
    }
    
    public void validate(Element e, Element c) throws SyntaxException {
        Class[] validChildren;
        byte[] childCardinality; 
        
        //System.out.print("Validating "+c.getQName().getQualifiedName()+" for "+e.getQName().getQualifiedName());
        
        /////////////////////////////////
        completeAttributes(e, t);
        try {
        	if (c != null) {
        		completeAttributes(c, TaskValidationTemplate.getValidationTemplate((TaskElement)c, v));
        	}
        } catch(ValidatorException ex) {
        	ex.printStackTrace();
        	throw new SyntaxException(ex.getMessage());	
        }
        /////////////////////////////////
        
        
        if (((validChildren = t.getValidChildElements()) == null) || (validChildren.length == 0)){
           throw new SyntaxException(e, c, SyntaxException.INVALID_ELEMENT_VALUE_ONLY);   
        } else {
           for (int i = 0; i < validChildren.length; i++) {
                if (validChildren[i].isInstance(c)) {
                    if ((childCardinality = t.getChildCardinality()) == null) {
                        return; 
                    } else {
                        switch (childCardinality[i]) {
                            case ElementValidationTemplate.ZERO_OR_MORE : 
                                return;
                            case  ElementValidationTemplate.ONCE_OR_MORE :
                                return;
                            case  ElementValidationTemplate.ONCE_OR_NOT :
                                if (((TaskElement)e).getChildCountOfClassType(c.getClass()) == 0) {
                                    return;   
                                } else {
                                    throw new SyntaxException(e, c, SyntaxException.INVALID_ELEMENT_TOO_MANY);   
                                }
                            case  ElementValidationTemplate.ONCE_ONLY :
                                if (((TaskElement)e).getChildCountOfClassType(c.getClass()) == 0) {
                                    return;   
                                } else {
                                    throw new SyntaxException(e, c, SyntaxException.INVALID_ELEMENT_TOO_MANY);   
                                }
                            default :
                                return; // which should not happen
                        }
                    }
                }
            }
        }
        
        
        if(e.getQName().getLocalName().equals("in")
        	&&
           c.getQName().getLocalName().equals("in"))
        {
        	//
        	//add to the error message. this will make sure that
        	//old style tasks containing nested "<in>" elements
        	//can be detected in old ".tests". the user can then
        	//be promted to convert the old ".task" using TaskBench.
        	//
			SyntaxException se_ex = new SyntaxException(e, c, SyntaxException.INVALID_ELEMENT);			
			String err_msg = com.scapatech.sdom.utils.version.tasklang.VersionTable.OLD_TASK_WITH_NESTED_IN_MSG 
							 + "\n" + se_ex.getMessage();
			throw (new SyntaxException(err_msg));
        }
        else
        {
	        // when we got here none of the defined valid child elements matched the
	        // added one, so we have to throw an excpetion
	        throw new SyntaxException(e, c, SyntaxException.INVALID_ELEMENT);
	    }//if/else.
    }
        
  
    /*
     * This should be done in each of the elements, move this later on.
     */    
    private void completeAttributes(Element e, ElementValidationTemplate temp) throws SyntaxException {
    	String[] attrs = temp.getValidAttributes();
    	String[] defVals = temp.getDefaultAttributeValues();
    	boolean[] mand = temp.getAttributePolicy();
    	//System.out.println("Considering "+e.getQName().getQualifiedName()+"@("+e.getAttributeCount()+")");
    	List requiredAttributes = new ArrayList();
    	
    	if ((e == null) || (attrs == null) || (defVals == null)) {
    		return;	
    	}
    	
    	e.setSyntacticValidation(false);
    	

    	if (e.getAttributeCount() != attrs.length) {
    		String nextAttr = null,
    			   nextVal = null;
    		Attribute attr = null;
    		for (int i = 0; i < attrs.length; i++) {
    			nextAttr = attrs[i];
    			nextVal = defVals[i];
    			
    			//System.out.println("Considering "+e.getQName().getQualifiedName()+"@"+nextAttr);
    			
    			//System.out.print("  --> on query for "+nextAttr+" => ");
    			if (e.getAttributeByName(nextAttr) == null) {
    				//System.out.println(e.getAttributeByName(nextAttr));
    			} else {
    				//System.out.println(e.getAttributeByName(nextAttr).toString());
    			}
    			
    			if (e.getAttributeByName(nextAttr) == null) {
    				try {
    					
    					if (nextVal == null) {
    						if (mand[i]) {
    							requiredAttributes.add(new Attribute(nextAttr, ""));
    							//attr = new Attribute(nextAttr, "");
    							//e.addAttribute(attr);
    						}	
    					} else {
    						requiredAttributes.add(new Attribute(nextAttr, nextVal));
    						//attr = new Attribute(nextAttr, nextVal);
    						//e.addAttribute(attr);	
    					}
    				} catch(SDOMException ex) {
    					ex.printStackTrace();
    					e.setSyntacticValidation(true);
    					throw new SyntaxException(ex.getMessage());
    				}
    			} else {
    				//System.out.println(" --> found value: "+e.getAttributeByName(nextAttr).getValue());
    				// already added do nothing	
    			}	
    			nextAttr = null;
    			nextVal = null;
    		}
    		
    		try {
    			//System.out.println("required: "+requiredAttributes);
    			for (int i = 0; i < requiredAttributes.size(); i++) {
    				e.addAttribute((Attribute)requiredAttributes.get(i));	
    			}
    		} catch(SDOMException ex) {
    			e.setSyntacticValidation(true);
    			throw new SyntaxException(ex.getMessage());
    		}

    	} else {
    		// do nothing; all attributes have been added	
    	}	

    	e.setSyntacticValidation(true);
    }   
        
    public void validate(Element e, Attribute a) throws SyntaxException {
        String[] validAttributes;
        boolean[] mandatory;
        String[] defaultValues;
        String[] attributeTypes;
        String[][] enumAttrValues;
        
        if (((validAttributes = t.getValidAttributes()) == null) || (validAttributes.length == 0)) {
           throw new SyntaxException(e, a, SyntaxException.INVALID_ATTRIBUTE);   
        } else {
           for (int i = 0; i < validAttributes.length; i++) {
              if (validAttributes[i].equals(a.getQName().getLocalName())) {
                 // test whether this has a predefined value set
                 if ((enumAttrValues = t.getValidAttributeValues()) == null) {
                    return; // we are done any value is fine  
                 } else {
                    if (enumAttrValues[i][0] == null) {
                       // if the first potential value in this array is null we expect 
                       // no others, thus none are defined for this attribute
                       return;                     
                    } else {
                       for (int ii = 0; ii < enumAttrValues[i].length; ii++) {
                          if (enumAttrValues[i][ii] != null) {
                             //System.out.println("TEST "+enumAttrValues[i][ii]+" MAYBE "+a.getValue());
                             if (enumAttrValues[i][ii].equals(a.getValue())) {
                                // if we type checking this would have to happen here
                                // before we return
                                return; 
                             }
                          }
                       } // END OF FOR
                    } // END OF (enumAttrValues[i][0] == null) IF
                 } // END OF (enumAttrValues == null) IF
              } // END OF 
           } // END OF FOR (validAttributes[i].equals(a.getQName().getLocalName())) IF
        } // END OF FIRST IF
        
        // when we got here none of the defined valid attributes matched the
        // added one, so we have to throw an excpetion
        throw new SyntaxException(e, a, SyntaxException.INVALID_ATTRIBUTE);
    }
        
    public void validate(Element e, Value v) throws SyntaxException {
        Boolean mixedContent;
        String valueType;
        String defaultValue;
        String[] enumValues;
        
        mixedContent = t.getMixedContentPolicy();
        
        if ((mixedContent == null) || (!mixedContent.booleanValue())) {
           // there shouldn't be a value here, so throw an exception 
           // (mixed content is not allowed)
           throw new SyntaxException(e, v, SyntaxException.INVALID_VALUE_MIXED_CONTENT);
        } else {
           if ((enumValues = t.getValidElementValues()) == null) {
              // WE HAVE TO DO TYPE TEST BEFORE WE RETURN
              return;
           } else {
              for (int i = 0; i < enumValues.length; i++) {
                 if (enumValues[i] != null) {
                    if (enumValues[i].equals(v.getValueString())) {
                       // WE HAVE TO DO TYPE TEST BEFORE WE RETURN
                       // EVEN SO WE SHOULDN'T HAVE TO SINCE THE TEMPLATE SHOULD
                       // BE CONSISTENT
                       return;   
                    }
                 }
              }
           }
        }
        
        // when we got here none of the defined valid values matched the
        // added one, so we have to throw an excpetion
        throw new SyntaxException(e, v, SyntaxException.INVALID_VALUE_UNDEFINED);
    }
       
    public void setVersion(short versionIdentifier) {
        v = versionIdentifier;       
    }
    
    public short getVersion() {
        return v;   
    }
    
    public void isAssumingDefault(boolean def) {
        assumedDefault = def;   
    }
    
    public boolean isAssumingDefault() {
        return assumedDefault;   
    }
}


