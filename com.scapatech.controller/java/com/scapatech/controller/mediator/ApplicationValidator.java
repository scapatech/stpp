package com.scapatech.controller.mediator;

import java.util.ArrayList;

import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.utils.type.TypeHelper;

/**
 * The Document Type Definition (DTD) file application.dtd defines how the syntax of
 * all application.xml files should look.  However, it is possible for an application
 * document to be valid in the DTD sense but still be invalid for use by TaskBench
 * and TestBench.  This class catches those differences.  It therefore provides
 * a level of checking beyond that supplied by the DTD.
 *
 * @see UsecaseValidator
 *
 * @author Ian Hunter, Steven McGovern. Scapa Technologies.
 * @version	2.0, 01/30/03
 */
public class ApplicationValidator
{
    private String error = "";
    private DomCentral domCentral = null;
    private ArrayList<String> badFieldNames = null;
    
    /**
     * Constructor.  Takes the application document as input
     *
     * @param app The application document to be checked
     */
    public ApplicationValidator(DomCentral dc)
    {
    	domCentral = dc;
        error = "";
        
        badFieldNames = new ArrayList<String>();
        
        //this is a list of all the elements defined in the "etc/system/usecase.dtd".
        //'special' is not allowed either.
        String[] badNames = {"describe","usecase","declare","execute",
        					 "group","picker","fixed","index",
        					 "uniform", "task_sequential", "test_sequential",
        					 "parameter","sampled","variant",
        					 "call","data","in","out",
        					 "wait","mark","timer","embed",
        					 "string","unique","calculation","operator",
        					 "item","information","identifier","special"};
        
        for(int a=0; a<badNames.length; ++a)
        {
        	if(!badFieldNames.contains(badNames[a]))
        	{
        		badFieldNames.add(badNames[a]);
        	}//if.
        }//for.
        
    }//end constructor.
    
    
    /**
     *	@return rtn		Boolean indicating if the complex types defined in the
     *					application.xml are valid.
     */
	public boolean checkComplexTypes()
	{
		boolean rtn = true;
		
		TypeHelper th = domCentral.getTypeHelper();
		
		ArrayList<?> cmplxList = th.getAllComplexElements();
		
		//iterate across all "<complex>" elements.
		for(int a=0; a<cmplxList.size(); ++a)
		{
			Element cmplxEle = (Element)cmplxList.get(a);
			String cmplxName = cmplxEle.getAttribute("name");
			if(cmplxName.equals(""))
			{
				cmplxName = cmplxEle.getAttribute("alias");
			}//if.
			
			NodeList fldList = cmplxEle.getElementsByTagName("field");
			int fldListCount = fldList.getLength();
			
			//this will store all the field names. used to check for uniqueness.
			ArrayList<String> fieldNames = new ArrayList<String>();
			
			//iterate across all "<field>" elements.
			for(int b=0; b<fldListCount; ++b)
			{
				Element fldEle = (Element)fldList.item(b);
				String fldName = fldEle.getAttribute("name");
				String fldType = fldEle.getAttribute("type");
				
				//
				//	(a): check that the name is not empty.
				//
				if(fldName.equals(""))
				{					
					//error = "The application.xml contains a <complex> type\n" 
						  //+ "\"" + cmplxName + "\" that has an empty\n"
						  //+ "<field> name.";
					error = MediatorStrings.getString("APP_VALIDATOR_ERROR_APP_CONT_TYPE")+"\n" 
						  + "\"" + cmplxName + MediatorStrings.getString("APP_VALIDATOR_ERROR_APP_CONT_TYPE1")+"\n"
						  + MediatorStrings.getString("APP_VALIDATOR_ERROR_APP_CONT_TYPE2");
					
					rtn = false;
					return (rtn);
				}//if.
				
				//
				//	(b): is the field name valid?
				//
				if(badFieldNames.contains(fldName))
				{
					//no.
					error = MediatorStrings.getString("APP_VALIDATOR_ERROR_APP_CONT_TYPE")+"\n" 
						  + "\"" + cmplxName + MediatorStrings.getString("APP_VALIDATOR_ERROR_INVL")+"\n"
						  + MediatorStrings.getString("APP_VALIDATOR_ERROR_INVL1") + fldName + "\".";
					
					rtn = false;
					return (rtn);
				}//if.
				
				//
				//	(c): is the field type valid? ("object" is not valid)
				//
				if(fldType.equals("object"))
				{
					//no.
					error = MediatorStrings.getString("APP_VALIDATOR_ERROR_APP_CONT_TYPE")+"\n" 
						  + "\"" + cmplxName + MediatorStrings.getString("APP_VALIDATOR_ERROR_INVL")+"\n"
						  + MediatorStrings.getString("APP_VALIDATOR_ERROR_FIELD") + fldName + MediatorStrings.getString("APP_VALIDATOR_ERROR_OF_TYPE") + fldType + "\".";
					
					rtn = false;
					return (rtn);
				}//if.
				
				//
				//	(d): check that the field name is unique with respect to this complex type.
				//
				if(fieldNames.contains(fldName))
				{
					//not unique.
					error = MediatorStrings.getString("APP_VALIDATOR_ERROR_APP_CONT_TYPE")+"\n" 
						  + "\"" + cmplxName + MediatorStrings.getString("APP_VALIDATOR_ERROR_THAT_HAS")+"\n"
						  + MediatorStrings.getString("APP_VALIDATOR_ERROR_INVL1") + fldName + MediatorStrings.getString("APP_VALIDATOR_ERROR_NOT_UNIQUE");
					
					rtn = false;
					return (rtn);
				}
				else
				{
					//unique. add to list.
					fieldNames.add(fldName);
				}//if/else.
				
			}//for.
		}//for.
		
		rtn = true;
		return (rtn);
	}//end 'checkComplexTypes()'.
    
    
    /**
     * Checks that the name of any context defined in any &lt;argument&gt; element 
     * in the procedures are also declared as &lt;context&gt; elements in the
     * application document
     *
     * @return If all the context attributes have been properly declared
     */
	/*
    private boolean checkFormals()
    {
        Element base = application.getDocumentElement();

        Hashtable contexts = new Hashtable();

        NodeList contextList = base.getElementsByTagName( "context" );

        for (int i=0; i<contextList.getLength(); i++)
        {
	    	Element context = (Element) contextList.item(i);
            contexts.put( context.getAttribute("name"), context );
        }

        NodeList procedureList = base.getElementsByTagName( "procedure" );

        for (int i=0; i<procedureList.getLength(); i++)
        {
            Element procedure = (Element) procedureList.item( i );
            NodeList formalList = procedure.getElementsByTagName( "argument" );

            for (int j=0; j<formalList.getLength(); j++)
            {
                Element formal = (Element) formalList.item(j);

				String typeName = formal.getAttribute("type");

				if (typeName.equals("context"))
				{
		    		String contextName = formal.getAttribute("context");

		    		if (contexts.get(contextName) == null)
		    		{
						error.append("Could not find context " + contextName);
						return false;                                     
		    		}
				}
				else
				{
		    		error.append("Missing argument context");
		    		return false;                                     
				}
            }
        }

        return true;
    }
    */
    
    
    /**
     *	@return error		The <code>String</code> containing the error message.
     */
    public String getError()
    {
        return (error);
    }//end 'getError()'.
    
    
    /**
     *	@return rtn		Boolean value indicating if the application.xml is valid for TaskBench.
     */
    public boolean validate()
    {
    	boolean rtn = false;
    	
    	/*
        if (! checkFormals())
        {
        	rtn = false;
            return (rtn);
        }
        */
        
        if(!checkComplexTypes())
        {
        	rtn = false;
        	return (rtn);
        }//if.
        
        rtn = true;
        return (rtn);
    }//end 'validate()'.
    
    
}//class.