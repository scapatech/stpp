package com.scapatech.utils.document;


import org.w3c.dom.*;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.converter.*;

import com.sun.xml.tree.XmlDocument;




/**
 * <code>TL1TL2Converter</code>
 * 
 *	@author Stefan Daume, Steven McGovern, Neil, Scapa Technologies Limited 
 *	@version	2.0, 04/07/03
 */
public class TL1TL2Converter {
	
	public static UsecaseTags uc;
	public static AppXmlTags ax;

	public static void main(String args[]) {
		String task = "C:\\LOCAL\\Scapa\\Users\\stefan\\WORKING\\BUILD_2_0\\projects\\ars_tl1_ref.task";
		String app = "C:\\LOCAL\\Scapa\\Users\\stefan\\WORKING\\BUILD_2_0\\applications\\com.eu.panacea.peregrine.arsystem\\application.xml";
		
		Utilities.setStdPath("C:\\LOCAL\\Scapa\\Users\\stefan\\WORKING\\BUILD_2_0");
		String outPath = Utilities.getStdPath()+"\\projects\\tl2test.task";
		DocumentHelper dh = new DocumentHelper();
		try {
			Document doc = dh.fetchScapaDocFromXMLContainer(task, true);
			Document tl2Doc = getTL2Document(doc);
			dh.displayDocument(tl2Doc);
			dh.storeDocument(tl2Doc, outPath);
		} catch(Exception ex) {
			ex.printStackTrace();	
		}			
	}

	
	public static Document getTL2Document(Document  doc) throws DocumentHelperException {
	    if (doc.getDocumentElement().getTagName().equals(uc.USECASE)) {
	    	return convertUsecase(doc);
	    //} else if (doc.getDocumentElement().getTagName().equals(ax.APPLICATION)) {	
		//	return convertAppXML(doc);
	    } else {
	    	throw new DocumentHelperException("TL2 conversion error: can only convert usecase documents.");	
	    }
	}
	
	
	//private static Document convertAppXML(Document tl1Doc) throws DocumentHelperException {
	//	Document doc = (Document)tl1Doc.cloneNode(true);
	//	
	//	return doc;
	//}
	
	
	private static Document convertUsecase(Document tl1Doc) throws DocumentHelperException 
	{
		System.out.println("Converting Task Language 1.0 usecase.");
		
		//Document tl2Doc = null;
		DocumentHelper dh = new DocumentHelper(); 
		
		decodeDocument(tl1Doc, null);
		
		Document doc = (Document)tl1Doc.cloneNode(true);
		
		String dtd = "file://localhost//"+Utilities.getStdPath()+"/etc/system/2.0/usecase.dtd";
		String internalSubset = "<!ELEMENT list (#PCDATA) >	<!ATTLIST list parameter CDATA #IMPLIED type NMTOKEN #FIXED \"ENTRYID_LIST\" >";
		((XmlDocument)doc).setDoctype(null,dtd,internalSubset);
		
		Element usecase = (Element)doc.getDocumentElement();//.cloneNode(true);
		//doc.replaceChild(usecase, doc.getDocumentElement());
		String application = usecase.getAttribute("application");
		
		//System.out.println("Found: "+application+"\nin \n"+usecase);
		
		// fetch the application document
		Document app = null;
		try
		{
			app = dh.fetchScapaDocFromXMLContainer(Utilities.getStdPath()+"\\applications\\"+application+"\\application.xml", false);
		}
		catch (DocumentHelperException e)
		{
			application = convertConnectorName(application);
			
			app = dh.fetchScapaDocFromXMLContainer(Utilities.getStdPath()+"\\applications\\"+application+"\\application.xml", false);
		}
			
		String connectorVersion = getConnectorVersion(app);
		connectorVersion = (connectorVersion.equals("") ? null : connectorVersion);
		// create some hashmaps to look up app info
		HashMap procArgCountMap = new HashMap();
		HashMap procArgTypeMap = new HashMap();
		
		/*
		 * Before we do the base language changes we have to make connector specific
		 * conversions. Otherwise there may be a mismatch between the current and
		 * previous task format.
		 * 
		 * STILL TO BE ADDED !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
		 */
		//System.out.println("Got to connector-specific convertor");
		
		
		//
		//check if there is a "<converter>" node in the application.xml.
		//
		NodeList listy = app.getElementsByTagName(ax.CONVERTER);				
		
		if(listy.getLength() > 0)
		{
			//
			//yes there is a "<converter>" node in the application.xml.
			//
			//convert the usecase.
			//
			
			Element converterElement = (Element)(listy.item(0));
			String converterClassName = converterElement.getAttribute("name");
			
			System.out.println("UsecaseConverter class name = \"" + converterClassName + "\"");
			
			UsecaseConverter converter = createUsecaseConverter(converterClassName);
			
			try
			{
				doc = converter.convertUsecase(doc);
			}
			catch (UsecaseConverterException e)
			{
				throw new DocumentHelperException("TaskLanguage2 conversion error: " + e.getMessage());		
			}
		}//if.						
		
		usecase = (Element)doc.getDocumentElement();
		
		//System.out.println("new application = " + usecase.getAttribute("application") + "  new base version = " + usecase.getAttribute("baseversion"));
		
				
		 
		NodeList procs = app.getElementsByTagName(ax.PROCEDURE);
		NodeList arguments;
		Element proc;
		Element arg;
		String procName;
		String argType;
		int argCount;
		for (int i = 0; i < procs.getLength(); i++) {
			proc = (Element)procs.item(i);			
			arguments = proc.getElementsByTagName(ax.ARGUMENT);
			argCount = arguments.getLength();
						
			procName = (((proc != null) && (proc.getAttribute("name") != null)) ? proc.getAttribute("name") : null);
			
			if (proc.getAttribute("argLength").equals("variable")) {
				procArgCountMap.put(procName, new Integer(Integer.MAX_VALUE));
			} else {
				procArgCountMap.put(procName, new Integer(argCount));
			}
			
			for (int ii = 0; ii < argCount; ii++) {
				arg = (Element)arguments.item(ii);
				argType = arg.getAttribute("type");
				procArgTypeMap.put(procName+"_"+ii, argType);
			}
		}
				
		
		// VERSION (<usecase>)
		// set the version attributes
		String bv;
		if (!(bv = usecase.getAttribute("baseVersion")).equals("")) {
			if (!bv.equals("1.0")) {
				throw new DocumentHelperException("TL2 conversion error: expected usecase format TL 1.0 found TL "+bv);		
			}
		} else {
			usecase.setAttribute("baseVersion", "2.0");
			String cv = (connectorVersion == null ? "1.0" : connectorVersion);
			usecase.setAttribute("connectorVersion", cv);	
		}
		
		
		// TIMESTAMPS (<call>)
		// since they are optional and we cannot possibly provide sensible values here
		// we have to ignore them during conversion
		
		
		// ARGUMENT NAME (<data>)
		// this is optional anyway, so we can safely ignore it
		
		
		// DATA TYPE (<data>)
		// the type attribute is new, type info can be retrieved from the 
		// application document
		NodeList calls = usecase.getElementsByTagName(uc.CALL);
		int callCount = calls.getLength();
		Element call;
		NodeList datas;
		int dataCount;
		Element data;
		String callName;
		String dataType;
		for (int i = 0; i < callCount; i++) {
			call = (Element)calls.item(i);
			callName = call.getAttribute("procedure");
			datas = call.getElementsByTagName(uc.DATA);
			dataCount = datas.getLength();
			
			// check if usecase and app xml are consistent
			int expectedArgs = 0;
			if (procArgCountMap.get(callName) != null) {
				expectedArgs = ((Integer)procArgCountMap.get(callName)).intValue();
			} else {
			   throw new DocumentHelperException( "Conversion error: API call \n"
			   									  +callName
			   									  +"was not found in application document.");	
			}
			if ((dataCount != expectedArgs) && (expectedArgs != Integer.MAX_VALUE)) {		
				throw new DocumentHelperException("Conversion error: Expected "+expectedArgs+" arguments in "
												   +"\n"+callName+" and found "+dataCount+".");
			}
			
			// if they are continue with type retrieval and setting
			for (int ii = 0; ii < dataCount; ii++) {
				data = (Element)datas.item(ii);
				dataType = (String)procArgTypeMap.get(callName+"_"+ii);	
				if (dataType.equals("")) {
					throw new DocumentHelperException("Conversion error: missing type information for "+ii+". argument of "+callName);	
				} else {
					data.setAttribute("type", dataType);
				}
			}
		}
		
		
		// CONTEXT/TYPE (<in>, <out>, <parameter>)
		// equivalently named complex types now replace context type; context
		// attributes have to be removed and the type aatribute set to the 
		// context name
		String[] contextAttrTags = {uc.PARAMETER, uc.IN, uc.OUT};
		NodeList tags;
		Element next;
		String newType;
		for (int i = 0; i < contextAttrTags.length; i++) {
			tags = usecase.getElementsByTagName(contextAttrTags[i]);
			for (int ii = 0; ii < tags.getLength(); ii++) 
			{
				next = (Element)tags.item(ii);
				
				if (next.getAttribute("type").equals("context")) {
					newType = next.getAttribute("context");
					next.setAttribute("type", newType);
				}
				
				// Sometimes old tasks have a context attribute set, even though the type attribute
				// does not equal "context". These old tasks should not have been created like this
				// but the fact is they were, so we have to get rid of the context attribute for all
				// parameter, in, out and inout elements.
				try
				{
					next.removeAttribute("context");
				}
				catch (Throwable t){}
			}	
		}
		
		
		// NESTED STRING (<in>);
		// nested ins are replaced by string tags with no further nesting
		NodeList allDatas = usecase.getElementsByTagName(uc.DATA);
		NodeList ins;
		NodeList nestedIns;
		Element nextData;
		Element newIn;
		Element string;
		String value;
		for (int i = 0; i < allDatas.getLength(); i++) {
			nextData = (Element)allDatas.item(i);
			ins = nextData.getElementsByTagName(uc.IN);
			if (ins.getLength() > 1) {
				newIn = doc.createElement(uc.IN);
				if (!((Element)ins.item(0)).getAttribute("parameter").equals("")) {
					newIn.setAttribute("parameter", ((Element)ins.item(0)).getAttribute("parameter"));	
				}	
				if (!((Element)ins.item(0)).getAttribute("type").equals("")) {
					newIn.setAttribute("type", ((Element)ins.item(0)).getAttribute("type"));	
				}
				
				List nodes = flattenNestedIns(ins.item(0).getChildNodes());
				for (int ii = 0; ii < nodes.size(); ii++) {
					if (nodes.get(ii) instanceof Text) {
						string = doc.createElement(uc.STRING);
						string.appendChild(((Node)nodes.get(ii)).cloneNode(true));
						newIn.appendChild(string);
					} else if (nodes.get(ii) instanceof Element) {
						string = doc.createElement(uc.STRING);
						if (!((Element)nodes.get(ii)).getAttribute("parameter").equals("")) {
							string.setAttribute("parameter", ((Element)nodes.get(ii)).getAttribute("parameter"));	
						}	
						if (!((Element)nodes.get(ii)).getAttribute("type").equals("")) {
							string.setAttribute("type", ((Element)nodes.get(ii)).getAttribute("type"));	
						}
						value = getElementValue((Element)nodes.get(ii));
						if (value != null) {
							string.appendChild(doc.createTextNode(value));	
						}
						newIn.appendChild(string);	
					} else {
						// do nothing; shouldn't happen though 	
					} 	
				}
				// now replace old in with new one
				nextData.replaceChild(newIn, ins.item(0));	
			}
		}
		
		System.out.println("Converted Task Language 1.0 usecase OK.");
		
		return doc;
	}
	
	
	private static List flattenNestedIns(NodeList inChildNodes) {
	 	List flat = new ArrayList();
	 	
	 	Node next;
	 	for (int i = 0; i < inChildNodes.getLength(); i++) {
	 		next = inChildNodes.item(i);
	 		if (hasElementChildren(next)) {
	 		 	flat.addAll(flattenNestedIns(next.getChildNodes()));	
	 		} else {
	 			flat.add(next);	
	 		}
	 	}
	 	
	 	return flat;
	}
	
	
	private static boolean hasElementChildren(Node node) {
		if (node instanceof Element) {
			NodeList nl = node.getChildNodes();
			for (int i = 0; i < nl.getLength(); i++) {
				if (nl.item(i) instanceof Element) {
					return true;	
				}
			}
		} else {
			return false;	
		}	
		
		return false;
	}
	
	
	private static String getConnectorVersion(Document app) {
		Element appElement = app.getDocumentElement();
		return appElement.getAttribute("connectorVersion");	
	}
	
	
	
	private static String getElementValue(Element e) {
		NodeList nl = e.getChildNodes();
		String value = null;
		
		if (nl.getLength() > 0 && nl.item(0) instanceof Text) {
			value = ((Text)nl.item(0)).getNodeValue();	
		}
				
		return value;
	}
	
    /**
     * Instantiates an object which implements the UsecaseConverter interface,
     * given the full package name of the class
     *
     * @param input The full package name of the class
     * @return An object which implements the UsecaseConverter interface
     * @exception DocumentHelperException If unable to instantiate the 
     * object, because the class does not exist, or cannot be instantiated 
     * as a UsecaseConverter or throws an IllegalAccessException
     */
    public static UsecaseConverter createUsecaseConverter(String input) throws DocumentHelperException
    {
        UsecaseConverter ucObject = null;
        Class ucClass = null;
        String msg = input + " usecase converter could not be instantiated.";

        try
        {
            ucClass = Class.forName( input );
        }
        catch (java.lang.ClassNotFoundException e)
        {
            throw new DocumentHelperException("ClassNotFoundException " + msg + " (" + e.getMessage() + ")");
        }

        try
        {
            ucObject = (UsecaseConverter) ucClass.newInstance();
        }
        catch (java.lang.InstantiationException e)
        {
            throw new DocumentHelperException("InstantiationException " + msg + " (" + e.getMessage() + ")");
        }
        catch (java.lang.IllegalAccessException e)
        {
            throw new DocumentHelperException("IllegalAccessException " + msg + " (" + e.getMessage() + ")");
        }
        return ucObject;
    }
	
	private static String convertConnectorName(String oldName)
	{
		if (oldName.equalsIgnoreCase("com.scapatech.citrix.metaframe"))
		{
			return "com.scapatech.generic.ThinClient";
		}
		else
		{
			return oldName;
		}
	}
	
	
	// this section is dealing with the "old" decoding issues in task (i.e. \n has to be
	// changed into a new line reference
 	 private static void decodeDocument(Document document, HashMap map) throws DocumentHelperException
    {
        decodeNode((Node) document.getDocumentElement(), map);
    }
    
    private static void decodeNode(Node node, HashMap map) throws DocumentHelperException
    {
      if (node instanceof Element)
      {
        Element element = (Element) node;
        
        if (element.getAttribute("verbatim").equals("yes"))
        {
            return;
        }
      }
      
      NodeList kids = node.getChildNodes();

      for (int i = 0; i < kids.getLength(); i++)
      {
        decodeNode(kids.item(i), map);
      }

      if (node.getNodeType() == Node.TEXT_NODE)
      {
           String before = node.getNodeValue();
           String after = decodeString(before);
           if (map != null)
           {
              map.put(after, before);
           }
        
           node.setNodeValue(after);
      }
    }
    

    private static String decodeString(String s) throws DocumentHelperException
    {
        char a [] = s.toCharArray();
        boolean escape = false;
        boolean ignore = true;

        StringBuffer b = new StringBuffer();

        for (int i = 0; i < a.length; i++) // note here skipped delimiters
        {
            if (! ignore)
            {
                    if (! escape)
                    {
                        if (a[i] == '\"')
                        {
                            // ignore string delimiter and set ignore true
                            ignore = true;
                            b.append(a[i]);
                        }
                        else
                        if (a[i] == '\\')
                        {
                            // ignore escape marker and set escape true
                            escape = true;
                        }
                        else
                        {
                            b.append(a[i]);
                        }
                    }
                    else
                    {
                        // handle escape character and set escape false
                        switch (a[i])
                        {
                        case 't':
                            b.append('\t');
                            break;
                        
                        case 'r':
                            b.append('\r');
                            break;
                                
                        case 'n':
                            b.append('\n');
                            break;
                                        
                        case '\'':
                            b.append('\'');
                            break;
                                
                        case '\"':
                            b.append('\"');
                            break;
                                
                        case '\\':
                            b.append('\\');
                            break;

                        default:
                            throw new DocumentHelperException("Illegal string escape sequence \"\\" + a[i] + "\"");
                        }
                    
                        escape = false;
                    }
                }
            else
            {
                if (a[i] == '\"')
                {
                    // ignore string delimiter and set ignore false
                    ignore = false;
                    b.append(a[i]);
                }
                else
                {
                    // ignore characters outside string delimiters
                }
            }
        }
        
        return b.toString();       
    }

}
