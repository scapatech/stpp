package com.scapatech.utils.type;


import org.w3c.dom.*;

import com.scapatech.utils.document.AppXmlTags;
import com.scapatech.utils.document.DocumentHelper;

import java.util.List;
import java.util.ArrayList;


/**
 * <code>TypeHelper</code> is a convenience class which allows to retrieve and 
 * compare type information in a given application document.
 * 
 * 	@author Stefan Daume, Steven McGovern, Scapa Technologies Limited 
 *	@version	2.0, 05/20/03
 */
public class TypeHelper {
	private Document appDoc = null;
	private Element[] complexElements;
	private Element[] primitiveElements;
	private String[] primitiveTypesArray;
	private String[] complexTypesArray;
	private List primitiveTypesList;
	private List complexTypesList;	
	private TypeFactory tf;
	
	private ArrayList allComplexElementsList = null;
	private java.util.Hashtable cmplxTable = null;

	/**
	 * Creates an instance of <code>TypeHelper</code>. A TypeHelper is always 
	 * based on a application document providing the applicable type information.
	 * 
	 * @param doc the application document which will be the source for the
	 * 			   type information accessible through this instance of TypeHelper
	 * @throws com.scapatech.utils.type.TypeHelperException if the provided Document
	 * 			is not a valid application document or the type information contained
	 * 			in this document is invalid or insufficient
	 */
	public TypeHelper(Document doc) throws TypeHelperException {
		try {
			appDoc = doc;
			Element app = appDoc.getDocumentElement();
			if (!app.getTagName().equals(AppXmlTags.APPLICATION)) {
				throw new TypeHelperException("TypeHelper error: expected application document, \n"
												  +"but received "+app.getTagName()+" document.");
			}
			initHelper();			
		} catch(NullPointerException ex) {
		 	throw new TypeHelperException("TypeHelper error: application document was null.");	
		}	
	}	
	
	
	/**
	 * Initialises the TypeHelper information. I.e. the type information contained
	 * in the provided application document will be retrieved and processed.
	 * 
	 * @throws com.scapatech.utils.type.TypeHelperException if the type information 
	 * 			contained in the provided application document is invalid or insufficient
	 */
	private void initHelper() throws TypeHelperException {
	    // PRIMITIVE TYPES
	    primitiveTypesList = new ArrayList();
	    // add builtin types first
	    primitiveTypesList.add(TypeFactory.BOOLEAN);
	    primitiveTypesList.add(TypeFactory.BYTE);
	    primitiveTypesList.add(TypeFactory.CHAR);
	    primitiveTypesList.add(TypeFactory.CHAR16);
	    primitiveTypesList.add(TypeFactory.DOUBLE);
	    primitiveTypesList.add(TypeFactory.FLOAT);
	    primitiveTypesList.add(TypeFactory.INT);
	    primitiveTypesList.add(TypeFactory.LONG);
	    primitiveTypesList.add(TypeFactory.SHORT);
	    
	    // now get and add other primitive types
	    NodeList primitives = appDoc.getElementsByTagName(AppXmlTags.PRIMITIVE);
	    
	    //
	    //how many of the built-in primitive types are defined in the application.xml.
	    //
	    int definedBuiltInPrimitiveCount = getBuiltInPrimitiveCount(primitives);
	    
	    int peSize = primitives.getLength() - definedBuiltInPrimitiveCount + 9;
	    if(peSize < 9 )
	    {
	    	//will need to hold minimum 9 built-in primitive elements.
	    	peSize = 9;
	    }//if.
	    
	    primitiveElements = new Element[peSize];
	    
	    String alias;
	    String name;
	    Element next;
	    
	    
	    int startIndex = 0;	    	    	    	    
	    
	    for (int i = 0; i < primitives.getLength(); i++) 
	    {
	    	next = (Element)primitives.item(i);	    	
	    	alias = next.getAttribute("alias");	    	

	    	//	    	
	    	//don't add the built-in primitive types.
	    	//
	    	if(!isBuiltInPrimitiveType(alias))
	    	{	    	    				    		
		    	//store the element.
		    	primitiveElements[startIndex] = next;		    
		    	++startIndex;
		    	
		    	if ((alias != null) && !(alias.equals(""))) 
		    	{		    				    	   
		    	   	  primitiveTypesList.add(alias);		    	   
		    	}//if.	
		    }//if.
	    }	    
	    ((ArrayList)primitiveTypesList).trimToSize();
	    primitiveTypesArray = (String[])(primitiveTypesList.toArray(new String[0]));
	    
	    
	    //
	    //add the built-in primitive type elements.
	    //
	    initBuiltInPrimitiveTypeElements(startIndex,primitiveElements);
	    
	    
	    
	    
	    
	    
	    // COMPLEX TYPES
	    complexTypesList = new ArrayList();
	    // add builtin types first
	    complexTypesList.add(TypeFactory.OBJECT);
	    complexTypesList.add(TypeFactory.OPAQUE);
	    complexTypesList.add(TypeFactory.STRING);
	    complexTypesList.add(TypeFactory.BLOCK);
	    
	    // now get and add other complex types
	    NodeList complex = appDoc.getElementsByTagName(AppXmlTags.COMPLEX);
	    //String alias;
	    //Element next;
	    
	    
	    //
	    //how many of the built-in primitive types are defined in the application.xml.
	    //
	    int definedBuiltInComplexCount = getBuiltInComplexCount(complex);
	    
	    int ceSize = complex.getLength() - definedBuiltInComplexCount + 4;
	    if(ceSize <4)
	    {
	    	//will need to hold minimum 4 built-in complex elements.
	    	ceSize = 4;
	    }//if.
	    
	    complexElements = new Element[ceSize];
	    
	    allComplexElementsList = new ArrayList();
	    
	    
	    int startIndex2 = 0;	    	    
	    
	    for (int i = 0; i < complex.getLength(); i++) 
	    {
	    	next = (Element)complex.item(i);
	    	alias = next.getAttribute("alias");
	    	name = next.getAttribute("name");	    	
	    	
	    	//	    	
	    	//don't add the built-in complex types.
	    	//
	    	if (!isBuiltInComplexType(alias)) 
	    	{	    			    			    		    	
		    	complexElements[startIndex2] = next;
		    	++startIndex2;
		    	
		    	if(!allComplexElementsList.contains(next))
		    	{
		    		allComplexElementsList.add(next);
		    	}//if.
		    	
		    	if ((alias != null) && !(alias.equals(""))) 
		    	{	
					if(!name.equals(""))
					{
						complexTypesList.add(name);
					}
					else
					{
						complexTypesList.add(alias);
					}//if/else.		    	   	
		    	}	
		    }//if.
	    }
	    ((ArrayList)complexTypesList).trimToSize();
	    complexTypesArray = (String[])(complexTypesList.toArray(new String[0]));
	    
	    
	    //
	    //add the built-in complex type elements.
	    //
	    initBuiltComplexTypeElements(startIndex2,complexElements);
	    	    
	    this.initCmplxTable();
	}
	
	
	/**
	 *	@param startIndex		The index to start adding elements from.
	 *	@param cmplxArray		The array of complex elements.
	 */
	private void initBuiltComplexTypeElements(int startIndex, Element[] cmplxArray)throws TypeHelperException
	{
		try
		{						
			Element opaqueEle = appDoc.createElement("complex");
			opaqueEle.setAttribute("alias","opaque");
			opaqueEle.setAttribute("name","");
			opaqueEle.setAttribute("base","");			
			cmplxArray[startIndex] = opaqueEle;
			++startIndex;
			
			Element objectEle = appDoc.createElement("complex");
			objectEle.setAttribute("alias","object");
			objectEle.setAttribute("name","");
			objectEle.setAttribute("base","");			
			cmplxArray[startIndex] = objectEle;
			++startIndex;
			
			Element stringEle = appDoc.createElement("complex");
			stringEle.setAttribute("alias","string");
			stringEle.setAttribute("name","");
			stringEle.setAttribute("base","");			
			cmplxArray[startIndex] = stringEle;
			++startIndex;
			
			Element blockEle = appDoc.createElement("complex");
			blockEle.setAttribute("alias","block");
			blockEle.setAttribute("name","");
			blockEle.setAttribute("base","string");			
			cmplxArray[startIndex] = blockEle;
			++startIndex;
		}
		catch(Throwable thr)
		{
			String err_msg = "Error creating built-in complex type elements:\n" 
							+ thr.getMessage();			
							
			System.err.println("\n"+err_msg+"\n");
			
			throw (new TypeHelperException(err_msg));
		}//try/catch.
	}//end 'initBuiltInComplexTypeElements'.
	
	
	/**
	 *	@param nl		The list to containing the complex elements.
	 *	@return rtn		The number of elements in the list that are built-in complex types.
	 */
	private int getBuiltInComplexCount(NodeList nl)
	{
		int rtn = 0;
		
		if(nl==null)
		{
			rtn = 0;
			return (rtn);
		}//if.
		
		if(nl.getLength()==0)
		{
			rtn = 0;
			return (rtn);
		}//if.
		
		for(int a=0; a<nl.getLength(); ++a)
		{
			Element tEle = (Element)nl.item(a);
			String alias = tEle.getAttribute("alias");
			
			if(alias.equals("opaque") || alias.equals("object")
				|| alias.equals("string") || alias.equals("block"))
			{
				//defined built-in complex type.
				++rtn;
			}//if.
		}//for.
		
		return (rtn);
		
	}//end 'getBuiltInComplexCount'.
	 
	
	/**
	 *	@param nl		The list to containing the primitive elements.
	 *	@return rtn		The number of elements in the list that are built-in primitive types.
	 */
	private int getBuiltInPrimitiveCount(NodeList nl)
	{
		int rtn = 0;
		
		if(nl==null)
		{
			rtn = 0;
			return (rtn);
		}//if.	
		
		if(nl.getLength()==0)
		{
			rtn = 0;
			return (rtn);
		}//if.
		
		for(int a=0; a<nl.getLength(); ++a)
		{
			Element tEle = (Element)nl.item(a);
			String alias = tEle.getAttribute("alias");						
			
			if(alias.equals("byte") || alias.equals("boolean") || alias.equals("short")
				|| alias.equals("int") || alias.equals("long") || alias.equals("char")
				|| alias.equals("char16") || alias.equals("float") || alias.equals("double"))
			{
				//defined built-in primitive type.
				++rtn;
			}//if.
			
		}//for.
		
		return (rtn);
		
	}//end 'getBuiltInPrimitiveCount'.
	
	
	/**
	 *	@param startIndex		The index to start adding elements from.
	 *	@param primArray		The array of primitive elements.
	 */
	private void initBuiltInPrimitiveTypeElements(int startIndex, Element[] primArray)throws TypeHelperException
	{
		try
		{
			Element byteEle = appDoc.createElement("primitive");
			byteEle.setAttribute("alias","byte");
			byteEle.setAttribute("base","");
			primArray[startIndex] = byteEle;
			++startIndex;
			
			Element shortEle = appDoc.createElement("primitive");
			shortEle.setAttribute("alias","short");
			shortEle.setAttribute("base","");
			primArray[startIndex] = shortEle;
			++startIndex;
			
			Element intEle = appDoc.createElement("primitive");
			intEle.setAttribute("alias","int");
			intEle.setAttribute("base","");
			primArray[startIndex] = intEle;
			++startIndex;
			
			Element longEle = appDoc.createElement("primitive");
			longEle.setAttribute("alias","long");
			longEle.setAttribute("base","");
			primArray[startIndex] = longEle;
			++startIndex;
			
			Element floatEle = appDoc.createElement("primitive");
			floatEle.setAttribute("alias","float");
			floatEle.setAttribute("base","");
			primArray[startIndex] = floatEle;
			++startIndex;
			
			Element doubleEle = appDoc.createElement("primitive");
			doubleEle.setAttribute("alias","double");
			doubleEle.setAttribute("base","");
			primArray[startIndex] = doubleEle;
			++startIndex;
			
			Element booleanEle = appDoc.createElement("primitive");
			booleanEle.setAttribute("alias","boolean");
			booleanEle.setAttribute("base","");
			primArray[startIndex] = booleanEle;
			++startIndex;
			
			Element charEle = appDoc.createElement("primitive");
			charEle.setAttribute("alias","char");
			charEle.setAttribute("base","");
			primArray[startIndex] = charEle;
			++startIndex;
			
			Element char16Ele = appDoc.createElement("primitive");
			char16Ele.setAttribute("alias","char16");			
			char16Ele.setAttribute("base","");
			primArray[startIndex] = char16Ele;
			++startIndex;
		}
		catch(Throwable thr)
		{
			String err_msg = "Error creating built-in primitive type elements:\n" 
							+ thr.getMessage();			
							
			System.err.println("\n"+err_msg+"\n");
			
			throw (new TypeHelperException(err_msg));
		}//try/catch.
	}//end 'initBuiltInPrimitiveTypeElements'.
	
	
	/**	 
	 *	@return allComplexElementsList		An <code>ArrayList</code> containing all the
	 *										"<complex>" elements.
	 */
	public ArrayList getAllComplexElements()
	{				
		return (allComplexElementsList);
	}//end 'getAllComplexElements()'.
	
	
	/**
	 *	This function will store all the "<field>" elements in the 'cmplxTable'.
	 *	The key will be made up using the path to that field in the definition.
	 *	For example:
	 *
	 *	From the "application.xml".
	 *		<complex .....>
	 *			<field name="firstField" type="anotherComplex" ...>
	 *		
	 *
	 *		<complex alias="anotherComplex">
	 *			<field name="aField" ...>
	 *
	 *	The key would be "firstField aField" which would return the "<field>" element
	 *	for the "aField" field.
	 */
	private void initCmplxTable()
	{				
		//
		//create the table.
		//
		cmplxTable = new java.util.Hashtable();
		
		if(complexElements==null)
		{
			return;
		}//if.
		
		if(complexElements.length==0)
		{
			return;
		}//if.
		
		//
		//iterate across all "<complex>" elements.
		//
		for(int a=0; a<complexElements.length; ++a)
		{						
			Element cmplxEle = complexElements[a];
			String key = "";				
			
			this.addCmplxToTable(key,cmplxEle);
			
		}//for.
		
	}//end 'initCmplxTable' function.
	
	
	/**
	 *	@param initKey		The start of the key.
	 *	@param cmplxEle		The "<complex>" element.
	 */
	private void addCmplxToTable(String initKey, Element cmplxEle)
	{
		if(initKey==null || cmplxEle==null)
		{
			return;
		}//if.									
						
		NodeList fields = cmplxEle.getElementsByTagName("field");					
		
		if(!initKey.equals("") && fields.getLength()>0)
		{
			initKey += " ";
		}//if.
						
		//
		//iterate across all "<field>" elements.
		//
		for(int a=0; a<fields.getLength(); ++a)
		{											
			Element fldEle = (Element)fields.item(a);			
			
			String fldName = fldEle.getAttribute("name");
			String fldType = fldEle.getAttribute("type");									
			
			if(fldType.equals("object") || fldType.equals("opaque") || fldType.equals("string") || fldType.equals("block"))
			{
				//
				//field is one of the 4 standard types.
				//
				
				//
				//build the key.
				//
				String key = initKey + fldName;				
				
				//
				//add to table.
				//
				cmplxTable.put(key,fldEle);
			}
			else if(complexTypesList.contains(fldType))
			{
				//
				//field is of a complex type.
				//
				
				//
				//build the key.
				//
				String key = initKey + fldName;				

				//
				//add to table.
				//
				cmplxTable.put(key,fldEle);
				
				//
				//get the complex element.
				//
				Element innerCmplxEle = this.getComplexTypeElement(fldType);
				
				//
				//call this function.
				//
				addCmplxToTable(key,innerCmplxEle);
				
			}
			else
			{
				//
				//default.
				//
				
				//
				//build the key.
				//
				String key = initKey + fldName;
								
				//
				//add to table.
				//
				cmplxTable.put(key,fldEle);
			}//if/else.
		}//for.
		
	}//end 'addCmplxToTable' function.
	
	
	/**
	 *	Get the "<field>" element using a key.
	 *
	 *	@param key		The string key.	 
	 *	@return rtn		The "<field>" element.
	 */
	public Element getComplexFieldElementUsingKey(String key)
	{
		Element rtn = null;
		
		if(key==null)
		{
			rtn = null;
			return (rtn);
		}//if.						
		
		if(!cmplxTable.containsKey(key))
		{
			//
			//nothing in the table for the given key.
			//
			rtn = null;
			return (rtn);
		}//if.
		
		rtn = (Element)cmplxTable.get(key);				
		return (rtn);
		
	}//end 'getComplexFieldElementUsingKey' function.
	 
		
	/**
	 *	Get the "<field>" element.
	 *
	 *	@param cmplxName		The name of the complex type.
	 *	@param fldName			The name of the field in the complex type.
	 *	@return rtn				The field Element.
	 */	 
	public Element getComplexFieldElement(String cmplxName, String fldName)
	{				
		Element rtn = null;
		
		//
		//null check.
		//
		if(cmplxName==null || fldName==null)
		{
			rtn = null;
			return (rtn);
		}//if.
		
		//
		//empty string check.
		//
		if(cmplxName.equals("") || fldName.equals(""))
		{
			rtn = null;
			return (rtn);
		}//if.
		
		
		Element cmplxEle = getComplexTypeElement(cmplxName);		
		
		if(cmplxEle==null)
		{
			rtn = null;
			return (rtn);
		}//if.
		
		//
		//search the child nodes for the field.
		//
		rtn = searchFields(cmplxEle,fldName);									
		return (rtn);
		
	}//end 'getComplexFieldElement' function.
	
	
	/**
	 *	@param parent		The parent with child field nodes.
	 *	@param reqFldName	The name of the field to find.
	 *	@return rtn 		The field element.
	 */
	private Element searchFields(Element parent, String reqFldName)
	{				
		Element rtn = null;
		
		if(parent==null)
		{
			rtn = null;
			return (rtn);
		}//if.
		
		
		NodeList kids = parent.getElementsByTagName("field");
				
		for(int a=0; a<kids.getLength(); ++a)
		{	
			Node noody = kids.item(a);
				
			if(noody.hasChildNodes())
			{
				Element tempEle = searchFields((Element)noody, reqFldName);
				if(tempEle != null)
				{
					//
					//found the required "<field>".
					//
					rtn = tempEle;
					return (rtn);
				}//if
			}
			else
			{
				String noodyName = ((Element)noody).getAttribute("name");
				if(noodyName.equals(reqFldName))
				{
					//
					//found the required "<field>".
					//
					rtn = (Element)noody;
					return (rtn);
				}//if.
			}//if/else.		
		}//for.
		
		
		rtn = null;
		return (rtn);
		
	}//end 'searchFields' function.
		
			
	/**
	 * This is one of the core methods of <code>TypeHelper</code>. Based on the type
	 * information contained in the provided application document, this method may
	 * be used to validate, whether a given value is a valid instance of the 
	 * referenced type.
	 * 
	 * @param type a String representing the alias of the type against which the 
	 * 		   given value should be validate
	 * @param value the value to be validated
	 * @return true if <code>value</code> is of <code>type</code>, false 
	 * 			otherwise
	 * @throws com.scapatech.utils.type.TypeHelperException if the validation 
	 * 			couldnot be performed
	 */
	public boolean isOfType(String type, Object value) throws TypeHelperException 
	{				
		Element typeElement = getTypeElement(type);
		
		try 
		{
			//if (typeElement.equals("complex")) 
			if(typeElement.getNodeName().equals("complex"))//"<complex>".
			{
				String validator = typeElement.getAttribute("validator");
				
				if (!validator.equals("")) 
				{
					ComplexType ct = TypeFactory.getCustomComplexType(type, validator);
					return ct.isOfType(value);	
				} 
				else 
				{
					ComplexType ct = TypeFactory.getComplexType(type);
					return ct.isOfType(value);
				}
			} 
			//else if (typeElement.equals("primitive")) 
			else if(typeElement.getNodeName().equals("primitive"))//"<primitive>".
			{
				String validator = typeElement.getAttribute("validator");
				if (!validator.equals("")) 
				{
					PrimitiveType ct = TypeFactory.getCustomPrimitiveType(type, validator);
					return ct.isOfType(value);	
				} 
				else 
				{
					PrimitiveType ct = TypeFactory.getPrimitiveType(type);
					return ct.isOfType(value);
				}
			} 
			else 
			{
				// this should be impossible, but handle it anyway
				throw new TypeHelperException("Type's must be declared with primitive or complex tags. Found "+typeElement.getTagName());	
			}
		} catch(NullPointerException ex) 
		{
			throw new TypeHelperException("Type definition for "+type+" is missing.");	
		}	
	}
	
	
	/**
	 * Returns true if the given <code>type</code> name represents one of the
	 * 9 built-in primitive types (byte, char, char16, double, float, int, 
	 * short, long, boolean), false otherwise.
	 */
	public boolean isBuiltInPrimitiveType(String type) {
		try {
		   	if (type.equals(tf.BOOLEAN)) {
				return true;	
		   	} else if (type.equals(tf.BYTE)) {
		   		return true;	
		   	} else if (type.equals(tf.CHAR)) {
		   		return true;	
		   	} else if (type.equals(tf.CHAR16)) {
		   		return true;			   		
		   	} else if (type.equals(tf.DOUBLE)) {
		   		return true;	
		   	} else if (type.equals(tf.FLOAT)) {
		   		return true;	
		   	} else if (type.equals(tf.INT)) {
		   		return true;	
		   	} else if (type.equals(tf.LONG)) {
		   		return true;	
		   	} else if (type.equals(tf.SHORT)) {
		   		return true;	
		   	} else {
		   		return false;	
		   	}
		} catch(NullPointerException ex) {
		   	return false;	
		}
	}


	/**
	 * Returns true if the given <code>type</code> name represents one of the
	 * 4 built-in complex types (object, opaque, string, block), false otherwise.
	 */
	public boolean isBuiltInComplexType(String type) {
		try {
		   	if (type.equals(tf.OBJECT)) {
				return true;	
		   	} else if (type.equals(tf.OPAQUE)) {
		   		return true;	
		   	} else if (type.equals(tf.STRING)) {
		   		return true;	
		   	} else if (type.equals(tf.BLOCK)) {
		   		return true;	
		   	} else {
		   		return false;	
		   	}
		} catch(NullPointerException ex) {
		   	return false;	
		}
	}
	

	/**
	 * Returns true if the given <code>type</code> name represents one of the
	 * 9 built-in primitive types (byte, char, char16, double, float, int, 
	 * short, long, boolean) or one of the 4 built-in complex types (object, 
	 * opaque, string, block), false otherwise.
	 */	
	public boolean isBuiltInType(String type) {
		return (isBuiltInPrimitiveType(type) || isBuiltInComplexType(type));	
	}
	
	
	/**
	 * Returns true if the given <code>type</code> represents any primitive type
	 * valid in the context of this TypeHelper's application document, false
	 * otherwise.
	 */
	public boolean isValidPrimitiveType(String type) {
		try {
			for (int i = 0; i < primitiveTypesArray.length; i++) {
				if (primitiveTypesArray[i].equals(type)) {
					return true;	
				}	
			}
			return false;
		} catch(NullPointerException ex) {
			return false;	
		}	
	}
	

	/**
	 * Returns true if the given <code>type</code> represents any complex type
	 * valid in the context of this TypeHelper's application document, false
	 * otherwise.
	 */	
	public boolean isValidComplexType(String type) 
	{
		try 
		{
			for (int i = 0; i < complexTypesArray.length; i++) 
			{
				if (complexTypesArray[i].equals(type)) 
				{
					return true;	
				}	
			}
			return false;
		} catch(NullPointerException ex) 
		{
			return false;	
		}	
	}


	/**
	 * Returns true if the given <code>type</code> represents any complex or type
	 * primitive type valid in the context of this TypeHelper's application 
	 * document, false otherwise.
	 */	
	public boolean isValidType(String type) {
		return (isValidPrimitiveType(type) || isValidComplexType(type));	
	}
	
	
	/**
	 * <code>TypeFactory</code> may define a default type which can be used 
	 * as a fallback if no validation for the given type is available.
	 * Returns true if the given type is the default type, false otherwise.
	 */
	public boolean isDefaultType(String type) {
		try {
			if (type.equals(TypeFactory.DEFAULT)) {
				return true;	
			}
			return false;
		} catch(NullPointerException ex) {
			return false;	
		}	
	}
	
	
	/**
	 * Returns true if the given type's definition declares fields, false
	 * otherwise. Only complex type can have fields.
	 */
	public boolean hasFields(String type) 
	{
		if (isValidPrimitiveType(type)) 
		{
			return false;
		} 
		else if (isValidComplexType(type)) 
		{
			for (int i = 0; i < complexElements.length; i++) 
			{
				String name_alias = complexElements[i].getAttribute("name");
				
				if(name_alias.equals(""))
				{
					name_alias = complexElements[i].getAttribute("alias");
				}//if.
				
				if (type.equals(name_alias)) 
				{
					if (DocumentHelper.hasElementChildren(complexElements[i])) 
					{
						NodeList describes = complexElements[i].getElementsByTagName(AppXmlTags.DESCRIBE);
						
						if (describes.getLength() < DocumentHelper.getElementChildCount(complexElements[i])) 
						{
							return true;	
						}	
					}	
				}
			}
		} else {
			return false;
		}
		
		return false;	
	}
	
	
	/**
	 * Returns the primitive <code>Element</code> contained in the application document
	 * which declares the given type, null if no such type exists in the
	 * context of the given application document.
	 */
	public Element getComplexTypeElement(String typeName) {
		return getTypeElement(complexElements, typeName);
	}
	
	
	/**
	 * Returns the complex <code>Element</code> contained in the application document
	 * which declares the given type, null if no such type exists in the
	 * context of the given application document.
	 */
	public Element getPrimitiveTypeElement(String typeName) {
		return getTypeElement(primitiveElements, typeName);
	}
	
	
	/**
	 * Returns the <code>Element</code> contained in the application document
	 * which declares the given type, null if no such type exists in the
	 * context of the given application document.
	 */
	public Element getTypeElement(String typeName) 
	{
		Element typeElement = null;
		typeElement = getPrimitiveTypeElement(typeName);
		
		if (typeElement == null) 
		{
			typeElement = getComplexTypeElement(typeName);	
		}	
		
		return typeElement;
	}
	
	
	/**
	 * Returns the <code>Element</code> contained in the Element array,
	 * null if no such type exists in the
	 * context of the given application document.
	 * 
	 */	
	private Element getTypeElement(Element[] typeArray, String typeName) 
	{
		Element next;
		String alias;
		String name;
				
		for (int i = 0; i < typeArray.length; i++) 
		{
			next = typeArray[i];
			alias = next.getAttribute("alias");
			name = next.getAttribute("name");		
			
			if(!name.equals(""))
			{
				if (name.equals(typeName)) 
				{
					return next;	
				}
			}
			else
			{
				if (alias.equals(typeName)) 
				{
					return next;	
				}
				
			}//if/else.
		}
		
		return null;
		
	}
	
	
	/**
	 * Returns a String representing the default type. The default type
	 * has been defined as: <code>string</code>
	 */
	public String getDefaultType() {
		return TypeFactory.DEFAULT;	
	}
	
	
	/**
	 * Returns a String array referencing all primitive types defined by 
	 * the application document provide for this TypeHelper.
	 */
	public String[] getPrimitiveTypesArray() {
		return this.primitiveTypesArray;	
	}
	
	
	/**
	 * Returns a String array referencing all complex types defined by 
	 * the application document provide for this TypeHelper.
	 */
	public String[] getComplexTypesArray() {
		return this.complexTypesArray;	
	}
	
	
	/**
	 * Returns a String array referencing all primitive and complex types defined by 
	 * the application document provide for this TypeHelper.
	 */
	public String[] getTypesArray() {
		String[] allTypes = new String[primitiveTypesArray.length + complexTypesArray.length];
		System.arraycopy(primitiveTypesArray, 0, allTypes, 0, primitiveTypesArray.length);
		System.arraycopy(complexTypesArray, 0, allTypes, primitiveTypesArray.length, complexTypesArray.length);
	
		return allTypes;
	}
	
	
	/**
	 * Returns a List of Strings referencing all primitive types defined by 
	 * the application document provide for this TypeHelper.
	 */
	public List getPrimitiveTypesList() {
		return this.primitiveTypesList;	
	}
	
	
	/**
	 * Returns a List of Strings referencing all complex types defined by 
	 * the application document provide for this TypeHelper.
	 */
	public List getComplexTypesList() {
		return this.complexTypesList;	
	}


	/**
	 * Returns a List of Strings referencing all primitive and complex types defined by 
	 * the application document provide for this TypeHelper.
	 */
	public List getTypesList() {
		ArrayList ls = new ArrayList();
		ls.addAll(primitiveTypesList);
		ls.addAll(complexTypesList);
		ls.trimToSize();
		
		return ls;
	}
	
	
	/**
	 * Creates a default serialised field for the given named field of field type
	 * which can be added to the given task document.
	 * 
	 * @param taskDoc the usecase Document to which the created Element should be
	 * 			adde
	 * @param fieldName the name of the field as given in the type definition
	 * @param fieldType the type of this field
	 * @throws com.scapatech.utils.type.TypeHelperException if the provided 
	 * 			Document is null or the provided type information 
	 * 			is invalid or insufficient
	 */
	public Element createDefaultField(Document taskDoc, String fieldName, String fieldType) throws TypeHelperException {
		Element field = null;
		
		if ((taskDoc != null) && (fieldName != null) && (fieldType != null)) {
			field = taskDoc.createElement(fieldName);
			//System.out.println("Field: "+field);
			field.setAttribute("type", fieldType);
			
			Element type = getComplexTypeElement(fieldType);
			if (type != null) {
				NodeList fields = type.getElementsByTagName("field");			
				if ((fields.getLength() > 0)) {		
					Element next, subField = null;
					for (int i = 0; i < fields.getLength(); i++) {
						next = (Element)fields.item(i);
						subField = createDefaultField(
										taskDoc, 
										next.getAttribute("name"), 
										next.getAttribute("type")	);
						if (subField != null) {
							field.appendChild(subField);	
						}	
					}	
				} else {
					PrimitiveType pt = TypeFactory.getPrimitiveType(fieldType);
					// String fieldValue = "NULL";
					String fieldValue = ""+pt.getDefaultValue(); // in case this is null
					//System.out.println("Val is: "+fieldValue);
					Text defaultFieldValue = taskDoc.createTextNode(fieldValue);
					field.appendChild(defaultFieldValue); 
				}
			} else {
				PrimitiveType pt = TypeFactory.getPrimitiveType(fieldType);
				// String fieldValue = "NULL";
				String fieldValue = ""+pt.getDefaultValue(); // in case this is null
				//System.out.println("Val is: "+fieldValue);
				Text defaultFieldValue = taskDoc.createTextNode(fieldValue);
				field.appendChild(defaultFieldValue); 				
			}
		}
		
		return field;
	}
	
	
	/**
	 * Creates a List of default serialised field for the given type
	 * which can be added to the given task document.
	 * 
	 * @param taskDoc the usecase Document to which the created Element should be
	 * 			adde
	 * @param type the type of this field
	 * @throws com.scapatech.utils.type.TypeHelperException if the provided 
	 * 			Document is null or the provided type information 
	 * 			is invalid or insufficient
	 */
	public List createDefaultFieldsForType(Document taskDoc, String type) throws TypeHelperException 
	{
		//check the type is valid.
		if(!isValidType(type))
		{
			String err_msg = "Cannot create default values for invalid type \""+type+"\".";
			System.err.println("\n"+err_msg+"\n");
			throw (new TypeHelperException(err_msg));
		}//if.
		
		
		List fields = new ArrayList();
		
		Element complexType = getComplexTypeElement(type);
				
		
		//
		//if the built-in complex types are not defined in the application.xml
		//then the above 'complexType' element will be null. therefore a check
		//for this needs to be done in order to get the correct default values.
		//
		
		if ( (complexType==null) && !(isBuiltInComplexType(type)) ) 
		{
			//
			//
			//
			//"<primitive>"
			//
			//
			//
			
			// this should be a primitive type otherwise the complex type 
			// definition is missing; let's check that.
									
			if (isValidPrimitiveType(type)) 
			{												
				Element primEle = getPrimitiveTypeElement(type);
				
				if(primEle != null)
				{
					String primVali = primEle.getAttribute("validator");
					
					if(!primVali.equals(""))
					{
						//use the validator.
						PrimitiveType pt = TypeFactory.getCustomPrimitiveType(type,primVali);
						String defaultValue = pt.getDefaultValue();
						defaultValue = ""+defaultValue; // in case this was null
						Text leafNode = taskDoc.createTextNode(defaultValue);
						fields.add(leafNode);
					}
					else
					{
						//no validator. use the 'base' type default value.
						String baseType = primEle.getAttribute("base");
						
						if(!baseType.equals(""))
						{
							PrimitiveType pt = TypeFactory.getPrimitiveType(baseType);
							String defaultValue = pt.getDefaultValue();
							defaultValue = ""+defaultValue; // in case this was null
							Text leafNode = taskDoc.createTextNode(defaultValue);
							fields.add(leafNode);
						}//if.
					}//if/else.
				}//if.				
			} else 
			{
				throw new TypeHelperException("Type error: '"+type+"' is not a primitive type.");
			}
			
		} else 
		{
			//
			//
			//
			//"<complex>".
			//
			//
			//
			
			//
			//the complex type may not be defined in the application.xml.
			//if this is the case then 'complexType' will be null.
			//
			if(complexType != null)
			{
				//
				//complex type is defined in application.xml.
				//
				
				NodeList nl = complexType.getElementsByTagName("field");
				
				if (nl.getLength() > 0) 
				{
					//
					//complex with fields (must be custom).
					//
					
					String nextFieldName, nextFieldType;
					Element nextField;
				
					for (int i = 0; i < nl.getLength(); i++) 
					{
						nextField = (Element)nl.item(i);
						nextFieldName = nextField.getAttribute("name");
						nextFieldType = nextField.getAttribute("type");	
					
						fields.add( createDefaultField(taskDoc, nextFieldName, nextFieldType) );
					}					
				}
				else
				{
					//
					//complex without fields.
					//
					if(isBuiltInComplexType(type))
					{
						//
						//built-in complex type.
						//						
						ComplexType ct = TypeFactory.getComplexType(type);						
						String fieldValue = ""+ct.getDefaultValue(taskDoc);
						Text defaultFieldValue = taskDoc.createTextNode(fieldValue);						
						fields.add( defaultFieldValue );
					}
					else
					{
						//
						//custom complex type. 
						//
						String validatorName = complexType.getAttribute("validator");
						
						if(!validatorName.equals(""))
						{
							//use the validator.
							ComplexType ct = TypeFactory.getCustomComplexType(type,validatorName);
							String fieldValue = ""+ct.getDefaultValue(taskDoc);
							Text defaultFieldValue = taskDoc.createTextNode(fieldValue);						
							fields.add( defaultFieldValue );
						}
						else
						{
							//no validator. use the 'base' type default value.
							String baseType = complexType.getAttribute("base");							
							if(!baseType.equals(""))
							{
								ComplexType ct = TypeFactory.getComplexType(baseType);						
								String fieldValue = ""+ct.getDefaultValue(taskDoc);
								Text defaultFieldValue = taskDoc.createTextNode(fieldValue);						
								fields.add( defaultFieldValue );
							}//if.
						}//if/else.
					}//if/else.
				}
			}
			else 
			{
				//
				//complex type not defined in application.xml.
				//must be one of the 4 built-in types.
				//								
				ComplexType ct = TypeFactory.getComplexType(type);
				// String fieldValue = "NULL";
				String fieldValue = ""+ct.getDefaultValue(null); // in case this is null
				//System.out.println("Val is: "+fieldValue);
				Text defaultFieldValue = taskDoc.createTextNode(fieldValue);				
				fields.add( defaultFieldValue );
			}
		}		
		
		return fields;	
	}
	
	
	/**
	 * Returns true if the provide type represents sensitive information which
	 * should be hidden from the user. This is the case if the password attribute 
	 * of a primitive or complex type has the value yes.
	 */
	public boolean isSecureType(String type) {
		Element e = getTypeElement(type);
		if (e == null) {
			return false;	
		} else {
			String password = e.getAttribute("password");
			if (password.equals("yes")) {
				return true;
			} else {
				return false;	
			}	
		}
	}
	
	
	/**
	 *	Determines if the parameter is based on "string" type.
	 *
	 *	@param parameter			The parameter element.
	 *	@return string_based		Is the parameter string based.
	 */
	public final boolean isParameterStringBased(Element parameter)
	{
		boolean string_based = false;
		
		if(parameter == null)
		{
			string_based = false;
			return (string_based);
		}//if.
		
		String p_type = parameter.getAttribute("type");
		
		string_based = isTypeStringBased(p_type);
		
		return (string_based);
		
	}//function.
	
	
	/**
	 *	Determines if the type is based on "string" type.
	 *
	 *	@param p_type				The type.
	 *	@return string_based		Is the type string based.
	 */
	public final boolean isTypeStringBased(String p_type)
	{
		boolean string_based = false;
		
		if(p_type == null)
		{
			string_based = false;
			return (string_based);
		}//if.
		
		if(p_type.equalsIgnoreCase("string"))
		{
			//parameter is of type "string".
			string_based = true;
		}
		else
		{
			//maybe it the parameter is based on a "string" type.			
			if(isValidComplexType(p_type))
			{
				Element cmplx = getComplexTypeElement(p_type);
				if(cmplx != null)
				{
					String base_type = cmplx.getAttribute("base");
					if(base_type != null)
					{
						if(base_type.equalsIgnoreCase("string"))
						{
							//parameter is based on type "string".
							string_based = true;
						}//if.
					}//if.
				}//if.
			}//if/else.
		}//if/else.
		
		return (string_based);
		
	}//function.
	
	
}
