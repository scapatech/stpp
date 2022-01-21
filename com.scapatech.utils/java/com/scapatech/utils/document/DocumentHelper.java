/*
 * Copyright (C) Scapa Technologies Limited 1999, 2000
*/

package com.scapatech.utils.document;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMResult;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;

import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import com.scapatech.sdom.parser.ParseException;
import com.scapatech.sdom.parser.XMLCharacterHandler;
import com.scapatech.sdom.parser.XMLCharacterHandlerFactory;
import com.scapatech.sdom.utils.version.tasklang.Versions;
import com.scapatech.utils.HexData;
import com.scapatech.utils.Utilities;
import com.sun.xml.tree.XmlDocument;

/** The DocumentHelper provides various methods to help out with use of DOM. The three key
 * functions of this class, and the reasons why we should use the class in Scapa 1.x, are:
 * (a) hiding the details of the underlying DOM provider; (b) managing the existence of 
 * document type definitions in the scapa system directory; (c) implementing  encoding
 * and decoding of text nodes from standard java form to standard scapa persisted form when
 * DOM is stored to XML and when DOM is fetched from XML respectively.
 * <P>
 * The standard scapa persisted form need only be known to persons who need to manipulate the
 * persisted XML document. The definition of this persisted form is expected to grow or change
 * over time but, at the moment, runs as follows.
 * <P>
 * On store, from DOM to XML, the contents of each text node are enclosed in double quote characcters and escaped
 * using a subset of the java string literal escape syntax. The following characters are mapped
 * from their character value to the escaped literal representation \b, \t, \r, \n, \", \' and
 * of course \\ at the moment.
 * <P>
 * On fetch, from XML to DOM, the contents of each text node before, after, and including the double quote
 * character delimters are discarded. These characters <i>should</i> be only whitespace characters. The contents of the text node between the double quote character delimters are unescaped in a manner consistent with the escaped characters, such that physical round tripping of strings is provided.
 * <P>
 * This class does not, at least at the moment, implement all of the java string literal escape
 * syntax. In particular unicode and octal escapes are not implemented.
 *
 * 	@author Stefan Daume, Steven McGovern, Scapa Technologies Limited 
 *	@version	2.0, 04/08/03
 */

public class DocumentHelper
{
	private static final String [] dtds = new String[]{"usecase", "application"};

	private static String systemDirectory = null;
   
	private List ignorableWhitespaceNodes = new ArrayList();

	private static com.scapatech.utils.type.TypeHelper typeHelper = null;

	private static InvalidXMLCharacterHandler invalidXMLCharacterHandler = new DefaultInvalidXMLCharacterHandler();
								
	private ArrayList convertedTasksList = new ArrayList();	// If an old ".task" is converted then a reference to it will be stored in this list (using the file URI of the ".task" file).
	
    /**
    * Creates a new DocumentHelper.
    */
    public DocumentHelper()
    {
        DocumentHelper.systemDirectory = Utilities.stdPath("etc/System");
    }
        
    
    /**
     *	@param th		A handle to "TypeHelper".
     */
	public void setTypeHelper(com.scapatech.utils.type.TypeHelper th)
	{
		typeHelper = th;
	}
     

    /**
    * Creates a blank document. The document element exists but has not contents and
    * not attributes.
    */
    public Document blankDocumentNoDTD(String type) throws DocumentHelperException
    {
      XmlDocument xmlDocument = new XmlDocument();
		
      Document document = (Document) xmlDocument;

      Element element = document.createElement(type);

      document.appendChild(element);

      return document;
    }
    
    
    /**
    * Creates a blank document. The document element exists but has not contents and
    * not attributes.
    * @param type the name of the document type which must be described by a file
    * '<type>.dtd' in the system directory, e.g. 'usecase'. This name will be used
    * to set the system identifier of the document type and also to create a
    * document element.
    */
    
    public Document blankDocument(String type) throws DocumentHelperException
    {
      XmlDocument xmlDocument = new XmlDocument();

      setDocumentSystype(xmlDocument, type);

      Document document = (Document) xmlDocument;

      Element element = document.createElement(type);
      document.appendChild(element);

      return document;
    }

    /**
    * Validate, in the XML sense, a document. The method throws DocumentHelperException
    * when the document cannot be validated for some reason.
    * @param document the document to be validated.
    */
    
    public void validDocument(Document document) throws DocumentHelperException
    {
        try
        {
	        XmlDocument xmlDocument = (XmlDocument) document;
        	  
	        StringWriter sw = new StringWriter();
	        xmlDocument.write(sw);
	        XmlDocument xd = XmlDocument.createXmlDocument(new InputSource(new StringReader(sw.toString())), true);
        }
        catch (SAXException e)
        {
            throw new DocumentHelperException("SAXException: " + e.getMessage());
        }
        catch (IOException e)
        {
            throw new DocumentHelperException("IOException: " + e.getMessage());
        }
        catch (Exception e)
        {
            throw new DocumentHelperException("Exception: " + e.getMessage());
        }
    }
    
    /**
     * Displays a given document on the black screen.  Useful for debugging only
     *
     * @param doc A document to be displayed
     */
    public static void displayDocument( Document doc )
    {
    	if ( !( doc instanceof XmlDocument ) )
    	{
    		System.out.println( "Could not print document as it was not an XmlDocument" );
    		return;
    	}
    	
    	XmlDocument xd = (XmlDocument) doc;
    	try
    	{
    		java.io.StringWriter sw = new java.io.StringWriter();
	    	
    		xd.write( sw );
	    	
    		System.out.println( sw );
    	}
    	catch ( java.io.IOException e )
    	{
    		System.out.println( "Unable to display document " + e );
    	}
    }

	public String convertDocumentToString(Document doc)
	{
		
		Hashtable map = new Hashtable();
		
		if ( !( doc instanceof XmlDocument ) )
		{
			System.out.println( "Could not print document as it was not an XmlDocument" );
		}
		else
		{
			try
			{
				XmlDocument xd = (XmlDocument) doc;
				
				// the external DTD; only need the name
				String externalSubset = xd.getDocumentElement().getTagName();
				String internalSubset = getInternalSubset(xd);
				setDocumentSystype(xd, externalSubset, internalSubset); 
	          
				encodeDocument(xd, map);
          
				java.io.StringWriter sw = new java.io.StringWriter();

				sw.write(toXMLString(xd));		    	
	
				mapDocument(xd, map);
	
				return sw.toString();
			}
			catch (DocumentHelperException e){}
		}
		
		return "";
	}

	public String convertDocumentToStringNoDTD(Document doc)
	{
		
		Hashtable map = new Hashtable();
		
		if ( !( doc instanceof XmlDocument ) )
		{
			System.out.println( "Could not print document as it was not an XmlDocument" );
		}
		else
		{
			try
			{
				XmlDocument xd = (XmlDocument) doc;
				
				// the external DTD; only need the name
				String externalSubset = xd.getDocumentElement().getTagName();
				String internalSubset = getInternalSubset(xd);
				setDocumentSystype(xd, externalSubset, internalSubset); 
	          
				encodeDocument(xd, map);
          
				java.io.StringWriter sw = new java.io.StringWriter();

				sw.write(toXMLStringNoDTD(xd));		    	
	
				mapDocument(xd, map);
	
				String s = sw.toString();
				
				return s;
			}
			catch (DocumentHelperException e){}
		}
		
		return "";
	}

    /**
     * Accepts a string, which might already be xml. However, it could also be hex-encoded xml, or,
     * it could be a path to a local file that contains either xml, or hex-encoded xml. We just don't know.
     * 
     * As long as one of the above is true, we'll return the xml (or whatever text we've found)
     *
     * @param container
     * @param validate
     * @return xml/text string resolved from container argument
     * @throws DocumentHelperException
     */
    public static String getXmlFromContainer(String container) throws DocumentHelperException
    {
    	String xml = container != null ? container.trim() : null;

		if (xml != null && !xml.startsWith("<"))
		{
			// Doesn't look like xml - Could it be a file path ?
			
			File file = new File(xml);
			
			if (file.isFile())
			{
				try
				{
					InputStream input = new BufferedInputStream(new FileInputStream(file));
					
					int x = -1;
					StringBuilder fileContents = new StringBuilder();
					
					while((x = input.read()) != -1)
						fileContents.append((char)x);
					
					input.close();
					
					xml = fileContents.toString().trim();
				}
				catch(Throwable t)
				{
					throw new DocumentHelperException(t.getClass().getSimpleName() + " (" + t.getMessage() + ")");
				}
			}
			
			if (!xml.startsWith("<"))
			{
				// Still doesn't look like xml - Could it be hex-encoded ?
				
				try
				{
					String decoded = HexData.hexStringToString(xml);
					xml = decoded;
				}
				catch (Throwable t)
				{
					// The container string doesn't seem to match any expected format - we'll let it go for now.
					// If its not valid and appropriate xml then an exception will be thrown later anyway.
				}
			}
		}
    	
    	return xml;
    }
    
    
    /**
     * Ensures that the task xml has a valid DTD path (i.e. matches current Scapa installation). 
     * @param xml
     * @return
     */
    public static String repairDTD(String xml)
    {
    	int TRUNC = 2056;
    	String xmlTop = xml;
    	String xmlTail = null;
    	int len = xml.length();
    	boolean modified = false;
    	
    	if (len > TRUNC)
    	{
    		xmlTop = xml.substring(0, TRUNC);
    		xmlTail = xml.substring(TRUNC);
    	}

    	/*
		 * If its a Scapa <usecase> or <application> xml string, force a valid DOCTYPE element into the xmlSource string
		 */
		String installedDTDPath = null;
		
		// Look for the current DOCTYPE element
		for (int i=0; i<dtds.length && installedDTDPath == null; i++)
		{
			String regex = "\\<\\!DOCTYPE\\s" + dtds[i] + "\\sSYSTEM\\s['\"](.*?)['\"]";

			Matcher matcher = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.MULTILINE).matcher(xmlTop);
			
			if (matcher.find() && matcher.group(1) != null)
			{
				// We've found the DOCTYPE element in the xml, so we just need to replace its dtd file path with the currently installed equivalent one.
				
				installedDTDPath = "file://localhost/" + Utilities.enginePath(Utilities.stdPath("etc/System/" + dtds[i] + ".dtd"));
				
				StringBuffer tmp = new StringBuffer();
				tmp.append(xmlTop.substring(0, matcher.start(1)));
				tmp.append(installedDTDPath);
				tmp.append(xmlTop.substring(matcher.end(1)));
				
				xmlTop = tmp.toString();
				modified = true;
			}
		}
		
		if (installedDTDPath == null)
		{
			// No DOCTYPE element found in xmlSource, so create one (if its the right type of document, i.e. a Scapa <usecase> or <application> document)
			
			for (int i=0; i<dtds.length && installedDTDPath == null; i++)
			{
				// Look for the document element (i.e. the first element after the main <?xml> element)
				
				String regex = "\\<\\?xml\\sversion=\"\\d\\.\\d\"\\?\\>\\s*(\\<" + dtds[i] + "\\s)";

				Matcher matcher = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.MULTILINE).matcher(xmlTop);
				
				if (matcher.find() && matcher.group(1) != null)
				{
					// Insert a new DOCTYPE element just before the document element
					
					installedDTDPath = "file://localhost/" + Utilities.enginePath(Utilities.stdPath("etc/System/" + dtds[i] + ".dtd"));
					
					StringBuffer tmp = new StringBuffer();
					tmp.append(xmlTop.substring(0, matcher.start(1)));
					tmp.append("<!DOCTYPE " + dtds[i] + " SYSTEM '" + installedDTDPath + "' [\n]>\n\n");
					tmp.append(xmlTop.substring(matcher.start(1)));
					
					xmlTop = tmp.toString();
					modified = true;
				}
			}
		}
		
		return modified ? xmlTop + (xmlTail != null ? xmlTail : "") : xml;
    }
    
    /**
     * Returns a Scapa-specific XML Document object created from the provided container string. Basically this means
     * a task or an application, i.e. one of the Scapa-specific objects, which has an associated, validating DTD file.
     * 
     * The container string may itself be xml, or it could be hex-encoded xml, or it could be a path to a file containing xml
     * or hex-encoded xml.
     * 
     * The task, or application, xml will have its DTD reference 'repaired', i.e. amended to match the current installation
     * before being parsed.
     *  
     * @param container
     * @param validate
     * @return
     * @throws DocumentHelperException
     */
    public Document fetchScapaDocFromXMLContainer(String container, boolean validate) throws DocumentHelperException
    {
    	Document document = null;
    	
    	if (container != null && !container.equals(""))
    	{
	    	String xml = getXmlFromContainer(container);
	    	
	    	if (xml != null)
	    	{
	    		xml = repairDTD(xml);
	    		
				try
				{
		    		try
					{
						document = XmlDocument.createXmlDocument(new InputSource(new StringReader(xml)), validate);
						decodeDocument(document, null);
					}
					catch (SAXException saxe)
					{
						// Catching a SAXException may mean that the task (if it is a task) may simply be of
						// an older version, in which case we try again to create the XmlDocument but this time
						// without validation and then apply the TL1TL2Converter to it.
			        	
						document = XmlDocument.createXmlDocument(new InputSource(new StringReader(xml)), false);
						document = TL1TL2Converter.getTL2Document(document);
		        		
						// this shouldn't really yield anything since we wouldn't expect 
						// TL2 encoding in TL>2 tasks; won't cause any problems though
						// NOTE that this only works because we leave the quotes used as 
						// delimiters in the document, that is the only difference between the
						// decoding applied in the TL1TL2Converter and the decoding formerly used
						// in the DocumentHelper
						decodeDocument(document, null);
		        		
						convertedTasksList.add(xml);	// add a reference to this converted ".task" to the list.
					}
				}
				catch (Throwable t)
				{
					throw new DocumentHelperException(t.getClass().getSimpleName() + " (" + t.getMessage() + ")");
				}
	    	}
    	}
    	
    	return document;
    }

    /**
     * Returns a general XML Document object created from the provided container string.
     * 
     * The container string may itself be xml, or it could be hex-encoded xml, or it could be a path to a file containing xml,
     * or hex-encoded xml.
     * 
     * @param container
     * @param validate
     * @return
     * @throws DocumentHelperException
     */
    public Document fetchDocumentFromXMLContainer(String container, boolean validate) throws DocumentHelperException
    {
    	Document document = null;
    	
    	if (container != null && !container.equals(""))
    	{
	    	String xml = getXmlFromContainer(container);
	    	
	    	if (xml != null)
	    	{
				try
				{
					document = XmlDocument.createXmlDocument(new InputSource(new StringReader(xml)), validate);
					decodeDocument(document, null);
				}
				catch (Throwable t)
				{
					throw new DocumentHelperException(t.getClass().getSimpleName() + " (" + t.getMessage() + ")");
				}
	    	}
    	}
    	
    	return document;
    }

    public Document fetchDocumentFromStringOld(String xmlSource, boolean validate) throws DocumentHelperException
	{
		Document document = null;
		
		/*
		 * xmlSource argument could be either raw xml, or hex-encoded xml, or it could be a path to a file containing either raw or hex-encoded xml. 
		 */
		
		try
		{
			if (xmlSource != null && xmlSource.length() > 0)
			{
				/*
				 *  First, try to determine what type of string it is (xml, file-path, hex-encoded)
				 */
				
				xmlSource = xmlSource.trim();
				
				if (!xmlSource.startsWith("<"))
				{
					// Could be a file path ???

					File file = new File(xmlSource);
					
					if (file.isFile())
					{
						InputStream input = new BufferedInputStream(new FileInputStream(file));
						
						int x = -1;
						StringBuilder readme = new StringBuilder();
						
						while((x = input.read()) != -1)
							readme.append((char)x);
						
						input.close();
						
						xmlSource = readme.toString().trim();
					}
					
					if (!xmlSource.startsWith("<"))
					{
						// Could be hex-encoded ???
						
						try
						{
							String decoded = HexData.hexStringToString(xmlSource);
							
							xmlSource = decoded;
						}
						catch (Throwable t)
						{
							// xmlSource string doesn't seem to match any expected format - we'll let it go for now.
							// If its not valid and appropriate xml then an exception will be thrown later anyway.
						}
					}
				}
				
				/*
				 * If its a Scapa <usecase> or <application> xml string, force a valid DOCTYPE element into the xmlSource string
				 */
				String installedDTDPath = null;
				
				// Look for the current DOCTYPE element
				for (int i=0; i<dtds.length && installedDTDPath == null; i++)
				{
					String regex = "\\<\\!DOCTYPE\\s" + dtds[i] + "\\sSYSTEM\\s['\"](.*?)['\"]";

					Matcher matcher = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.MULTILINE).matcher(xmlSource);
					
					if (matcher.find() && matcher.group(1) != null)
					{
						// We've found the DOCTYPE element in the xml, so we just need to replace its dtd file path with the currently installed equivalent one.
						
						installedDTDPath = "file://localhost/" + Utilities.enginePath(Utilities.stdPath("etc/System/" + dtds[i] + ".dtd"));
						
						StringBuffer tmp = new StringBuffer();
						tmp.append(xmlSource.substring(0, matcher.start(1)));
						tmp.append(installedDTDPath);
						tmp.append(xmlSource.substring(matcher.end(1)));
						
						xmlSource = tmp.toString();
					}
				}
				
				if (installedDTDPath == null)
				{
					// No DOCTYPE element found in xmlSource, so create one (if its the right type of document, i.e. a Scapa <usecase> or <application> document)
					
					for (int i=0; i<dtds.length && installedDTDPath == null; i++)
					{
						// Look for the document element (i.e. the first element after the main <?xml> element)
						
						String regex = "\\<\\?xml\\sversion=\"\\d\\.\\d\"\\?\\>\\s*(\\<" + dtds[i] + "\\s)";

						Matcher matcher = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.MULTILINE).matcher(xmlSource);
						
						if (matcher.find() && matcher.group(1) != null)
						{
							// Insert a new DOCTYPE element just before the document element
							
							installedDTDPath = "file://localhost/" + Utilities.enginePath(Utilities.stdPath("etc/System/" + dtds[i] + ".dtd"));
							
							StringBuffer tmp = new StringBuffer();
							tmp.append(xmlSource.substring(0, matcher.start(1)));
							tmp.append("<!DOCTYPE " + dtds[i] + " SYSTEM '" + installedDTDPath + "' [\n]>\n\n");
							tmp.append(xmlSource.substring(matcher.start(1)));
							
							xmlSource = tmp.toString();
						}
					}
				}
				
				try
				{
					document = XmlDocument.createXmlDocument(new InputSource(new StringReader(xmlSource)), validate);
					decodeDocument(document, null);
				}
				catch (SAXException saxe)
				{
					// Catching a SAXException may mean that the task (if it is a task) may simply be of
					// an older version, in which case we try again to create the XmlDocument but this time
					// without validation and then apply the TL1TL2Converter to it.
		        	
					document = XmlDocument.createXmlDocument(new InputSource(new StringReader(xmlSource)), false);
					document = TL1TL2Converter.getTL2Document(document);
	        		
					// this shouldn't really yield anything since we wouldn't expect 
					// TL2 encoding in TL>2 tasks; won't cause any problems though
					// NOTE that this only works because we leave the quotes used as 
					// delimiters in the document, that is the only difference between the
					// decoding applied in the TL1TL2Converter and the decoding formerly used
					// in the DocumentHelper
					decodeDocument(document, null);
	        		
					convertedTasksList.add(xmlSource);	// add a reference to this converted ".task" to the list.
				}
			}
		}
		catch(DocumentHelperException e)
		{
			throw e;
		}
		catch(Throwable t)
		{
			throw new DocumentHelperException(t.getClass().getSimpleName() + " (" + t.getMessage() + ")");
		}

		return document;
	}
	
	public static Element getFirstNamedChildElement(Element element, String name)
	{
		NodeList nodes = element.getChildNodes();
		
		for (int i=0; i<nodes.getLength(); i++)
		{
			try
			{
				if (((Element)nodes.item(i)).getNodeName().equals(name))
					return (Element)nodes.item(i);
			}
			catch (ClassCastException e){}
		}
		
		return null;
	}


    /**
     * Strips a path of its directory and returns just a file name.  Used for display
     * purposes when an error is thrown
     *
     * @param fullPath A full path name
     * @return The name of the file, without directories
     */
    private String getFileName( String fullPath )
    {
    	int lastDirectoryMarker = -1;
    	for ( int i=fullPath.length()-1; i>=0; i-- )
    	{
    		if ( ( fullPath.charAt( i ) == '\\' ) || ( fullPath.charAt( i ) == '/' ) )
    		{
    			lastDirectoryMarker = i;
    			break;
    		}
    	}
    	
    	if ( lastDirectoryMarker == -1 )
    	{
    		return fullPath;
    	}
    	else if ( lastDirectoryMarker + 1 < fullPath.length() )
    	{
    		String truncated = fullPath.substring( lastDirectoryMarker + 1, fullPath.length() );
    		System.out.println( truncated );
    		return truncated;
    	}
    	else
    	{
    		return fullPath;
    	}
    }

    private void decodeDocument(Document document, Hashtable map) throws DocumentHelperException
    {
    	//System.out.println("Decoding ...");
    	// make a new list to collect ignorable whitespace nodes which have to be removed at the end
    	ignorableWhitespaceNodes = new ArrayList();
    	
    	Element documentElement = document.getDocumentElement();
    	String baseVersion = documentElement.getAttribute("baseVersion");
    	
        if (baseVersion.equals("")) {
        	baseVersion = Versions.vn_Default;	
        } 
    	
    	
    	try {
    		XMLCharacterHandler xch =
    				XMLCharacterHandlerFactory.getXMLCharacterHandler(baseVersion);
        	decodeNode(documentElement, xch, map);
        
        	// and finally remove those annoying whitespace nodes
        	Node[] p;
        	for (int i = 0; i < ignorableWhitespaceNodes.size(); i++) {
        		p = (Node[])ignorableWhitespaceNodes.get(i);	
        		p[0].removeChild(p[1]);
        	}
    	} catch(com.scapatech.sdom.utils.version.UnsupportedVersionException ex) {
    		throw new DocumentHelperException(ex.getMessage());	
    	}
    }
    
    private void decodeNode(Node node, XMLCharacterHandler xch, Hashtable map) throws DocumentHelperException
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
        decodeNode(kids.item(i), xch, map);
      }
      /*
      String spec = "UNKNOWN";
      
      switch (node.getNodeType()) {
      	case Node.ATTRIBUTE_NODE 			: spec = "ATTRIBUTE_NODE" 	; break;
      	case Node.CDATA_SECTION_NODE 		: spec = "CDATA_SECTION_NODE" ; break;
      	case Node.COMMENT_NODE 			: spec = "COMMENT_NODE" ; break;  
      	case Node.DOCUMENT_FRAGMENT_NODE 	: spec = "DOCUMENT_FRAGMENT_NODE" ; break;
      	case Node.DOCUMENT_NODE 			: spec = "DOCUMENT_NODE" ; break; 
      	case Node.DOCUMENT_TYPE_NODE 		: spec = "DOCUMENT_TYPE_NODE" ; break; 
      	case Node.ELEMENT_NODE 			: spec = "ELEMENT_NODE" ; break; 
      	case Node.TEXT_NODE 				: spec = "TEXT_NODE" ; break; 
      	default : spec = "UNKNOWN";    		
      }
      
      if (isIgnorableWhitespace(node)) {
         spec = spec+"^";	
      }
      
      System.out.print("\nDECODING("+spec+"): >"+(node.cloneNode(false))+"<");
      if (node.getNodeType() == Node.TEXT_NODE) {
         System.out.print(" BECOMES >"+decodeString(node.getNodeValue())+"<");
      }
      System.out.println("");
	  Node sibs = node.getPreviousSibling();
	  String sibout = null;
	  if (sibs != null) {
	  	if (sibs instanceof Element) {
	  	   sibout = ((Element)sibs).getTagName();
	  	} else {
	  	   sibout = sibs.getNodeValue();
	  	}
	  }
	  
	  System.out.print("   --> just after: >"+sibs+"<");
	  if(sibs != null && sibs.getNodeType() == Node.TEXT_NODE) {
	      System.out.print(" BECOMES >"+decodeString(sibs.getNodeValue())+"<");
      }
	  System.out.println("");
      */
      if (node.getNodeType() == Node.TEXT_NODE)
      {
      	if (isIgnorableWhitespace(node)) {
      	   Node[] pair = new Node[2];
      	   pair[0] = node.getParentNode();
      	   pair[1] = node;
           ignorableWhitespaceNodes.add(pair);	
        } else {
           String before = node.getNodeValue();
           String after = decodeString(before, xch);
           if (map != null)
           {
              map.put(after, before);
           }
        
           node.setNodeValue(after);
      	}
      }
    }
    
    
    /**
     * Determines whether a given node consists of ignorable whitespace. 
     */
    private boolean isIgnorableWhitespace(Node ws) throws DocumentHelperException {
    	// if it is a Text node ...
    	if (ws.getNodeType() != Node.TEXT_NODE) {
    		return false;	
    	}
    	
    	// ... and only whitespace characters ...
    	char[] c = ws.getNodeValue().toCharArray();
    	for (int i = 0; i < c.length; i++) {
    	   if (!Character.isWhitespace(c[i])) {
    	   	  return false;
    	   }	
    	}

    	// ...and if it has in, out as an ancestor ...
    	//if (!isInOutContent(ws)) {
    	//   return false;	
    	//}
    	
    	// ... and has no element siblings (which it should not have if it is a TEXT node
    	Node parent = ws.getParentNode();
    	if (!hasElementChildren(parent)) {
    	  	return false;
    	}
    	
    	return true;
    }
    
    
    /**
     * True if this node is a descendant of in or out.
     */
    private boolean isInOutContent(Node node) throws DocumentHelperException {
    	boolean abort = false;
    	Node parent, child;
    	String name;
    	
    	child = node;
    	
    	while (!abort) {
    		parent = child.getParentNode();
    		if (parent == null) {
    		    return false;	
    		}
    		if (parent instanceof Element) {
    			name = ((Element)parent).getTagName();
    			if (name.equals("in") || name.equals("out")) {
    				return true;
    			} else if (name.equals("data")) {
    				return false;
    			} else {
    				// continue
    			}
    		}
    		child = parent;
    	}
    	
    	return false;
    }

    private String decodeString(String s, XMLCharacterHandler xch) throws DocumentHelperException
    {
    	try {
    		String decodedString = xch.decodeElementValue(s);
    		return decodedString;    	
    	} catch(ParseException ex) {
    		throw new DocumentHelperException(ex.getMessage());	
    	}
    	
    	/// this is the old decoding stuff
        /*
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
                }
                else
                {
                    // ignore characters outside string delimiters
                }
            }
        }
        
        return b.toString();   
        */    
    }

    /**
    * Store a document with the to the given writer. The text nodes
    * are encoded to the standard scapa persisted from the standard java form.
    * @param document the document to store.
    * @param writer the writer to which we write text.
    */
    
    public void storeDocument(Document document, Writer writer) throws DocumentHelperException
    {
      Hashtable map = new Hashtable();
      
      //encodeDocument(document, map);

      try
      {           
          XmlDocument xmlDocument = (XmlDocument) document;
          
          // the external DTD; only need the name
          String externalSubset = xmlDocument.getDocumentElement().getTagName();
          String internalSubset = getInternalSubset(xmlDocument);
          setDocumentSystype(xmlDocument, externalSubset, internalSubset);
          
          encodeDocument(document, map);
          
          writer.write(toXMLString(xmlDocument));

		  writer.close();
		  
          //xmlDocument.write(writer);            
      }
      catch(IOException e)
      {
          throw new DocumentHelperException("IOException: " + e);
      }       
      catch (Exception e)
      {
          throw new DocumentHelperException("Exception: " + e.getMessage());
      }
      
      mapDocument(document, map);
    }
   
   
    private static String getInternalSubset(XmlDocument doc) throws DocumentHelperException 
    {    	
    	StringBuffer dtd = new StringBuffer();
    	HashMap tagMap = new HashMap();
    	HashMap tagTypeMap = new HashMap();
    	
    	NodeList ins = doc.getElementsByTagName("in");
    	NodeList outs = doc.getElementsByTagName("out");    	
    	
    	int inCount = ins.getLength();
    	int outCount = outs.getLength();
    	int inOutCount = inCount + outCount;
    	
        NodeList ls = ins;
    	int diff = 0;
    	Node inOut;
   	
    	for (int i = 0; i < inOutCount; i++) 
    	{
    	   if (i >= inCount) 
    	   {    	   	
    	   	  ls = outs;
    	   	  diff = inCount;
    	   } 	
    	   
    	   inOut = ls.item(i - diff);
    	       	   
    	   discoverInternalSubset(inOut, inOut.getChildNodes(), tagMap, tagTypeMap);    	   
    	}	
    	
    	/*
    	Iterator it1 = tagMap.keySet().iterator();
    	Iterator it2 = tagMap.values().iterator();    	    	
    	while (it1.hasNext()) 
    	{
    		System.out.println("| "+it1.next()+" | "+it2.next()+" |");    	    
    	}
    	*/
    	
    	Iterator keys = tagMap.keySet().iterator();
    	String nextKey, nextType;
    	List vC;
    	while (keys.hasNext()) 
    	{
    	  nextKey = (String)keys.next();
    	  if (!((nextKey.equals("in") || nextKey.equals("out")))) 
    	  {
    	  	    
			//
			//this block of code is needed because if a "field" is of type "string"
			//or a complex type of base "string" then the extra DTD data stored in
			//the ".task" should allow "<string>" elements and "#PCDATA". without this
			//it is possible to have 2 instances of a "field" in which one has "#PCDATA"
			//and the other has "<string>" and this can cause an error because the extra
			//DTD data only has "#PCDATA" as valid for that "field".
			//
		/****************/
			//
			//this will be 'true' if the field type is "string" or based on a string complex type.
			//
			boolean isStringField = false;
			
			//
			//get the type for the current "field".
			//
			String tType = (String)tagTypeMap.get(nextKey);
			
			if(tType != null)
			{
				//
				//is the "field" type "string" ?
				//
				if(tType.equals("string"))
				{			
					//
					//yes.
					//
					isStringField = true;
				}
				else
				{	
					//
					//if not try to get the complex element and check if the base type is "string".
					//
					if(typeHelper != null) //check "TypeHelper" has been set.
					{						
						Element tEle = typeHelper.getComplexTypeElement(tType);
						if(tEle != null)
						{
							//
							//does the complex type have a "string" base?
							//
							String tBaseType = tEle.getAttribute("base");
							if(tBaseType.equals("string"))
							{
								//
								//yes.
								//
								isStringField = true;
							}//if.
						}//if.	
					}//if.
				}//if/else.
			}//if.
		/****************/

    		vC = (List)tagMap.get(nextKey);
    		dtd.append("\n<!ELEMENT ");
    		dtd.append(nextKey);    		
    		
    		//
    		//if:
    		//		1. there are no valid child elements.
    		//	OR	
    		//		2. the field is of (or based on) type "string".
    		//
    		if( (vC.size()==0) || (isStringField) )
    		{        		
    		   dtd.append(" (#PCDATA | string)* ");	    		   
    		} 
    		else 
    		{
    		   dtd.append(" ( ");
    		   for (int i = 0; i < vC.size(); i++) 
    		   {
    		   	  dtd.append((String)vC.get(i));
    		   	  if (!((String)vC.get(i)).equals("#PCDATA")) 
    		   	  {
    		   	    dtd.append("*");
    		   	  }
    		   	  
    		   	  if (i != vC.size()-1) {
    		   	     dtd.append(",");	
    		   	  }
    		   }
    		   dtd.append(" ) ");	
    		}
    		dtd.append(">");
    		dtd.append("\n<!ATTLIST ");
    		dtd.append(nextKey);
    		dtd.append(" parameter CDATA #IMPLIED ");
    		nextType = (String)tagTypeMap.get(nextKey);
    		
    		if (nextType != null && !nextType.equals("")) 
    		{
    		   dtd.append(" type NMTOKEN #FIXED \"");
    		   dtd.append(nextType);
    		   dtd.append("\"");
    		} 
    		else 
    		{
    		   dtd.append(" type NMTOKEN #FIXED \"string\"");     			
    		}
    		
    		dtd.append(">");
    	  }
    	}
    	dtd.append("\n");
    	
    	return dtd.toString(); 
    }
    
    
    private void discoverInternalSubset2(Node node, HashMap tagMap, HashMap tagTypeMap) throws DocumentHelperException {
     	NodeList childNodes, nextChildren;
    	Element next;
    	String nextName, nextType;
    	List validChildren;
	   
	    //System.out.println("current node "+node);
    	if (hasElementChildren( node ) ) {
    	   	  childNodes = node.getChildNodes();
    	      for (int i = 0; i < childNodes.getLength(); i++) {
    	          try {
    	             next = (Element)childNodes.item(i);
    	             if (!next.getTagName().equals("string")) {
    	             	nextName = next.getTagName();
    	             	nextType = next.getAttribute("type");
    	             	validChildren = (List)tagMap.get(nextName);
    	             	if (validChildren == null) {
    	             	   validChildren = new ArrayList();
    	             	   tagMap.put(nextName, validChildren);
    	             	}
    	             	
    	             	
    	             	if (!nextType.equals("")) {
    	             	   tagTypeMap.put(nextName, nextType);
    	             	}
    	             	
    	             	if (hasElementChildren(next)) {
    	             	   nextChildren = next.getChildNodes();
    	             	   //System.out.println("Getting desc of "+next);
    	             	   for (int ii = 0; ii < nextChildren.getLength(); ii++) {
    	             	   	  //System.out.println("NEXT one here: "+(Element)nextChildren);
    	             	   	  validChildren.add(((Element)nextChildren.item(ii)).getTagName());
    	             	   	  discoverInternalSubset2((Element)nextChildren.item(ii), tagMap, tagTypeMap);
    	             	   }
    	             	} //else {
    	             	  // validChildren.add(((Element)nextChildren.item(ii)).getTagName());
    	             	  // discoverInternalSubset((Element)nextChildren.item(ii), tagMap, tagTypeMap);	
    	             	//}	
    	             } else {
    	             	// do nothing	
    	             }	
    	          }	catch(ClassCastException ex) {
    	          	 ex.printStackTrace();
    	          	 //throw new DocumentHelperException("Mixed content in in/out not allowed.\n"+ex.getMessage());
    	          }
    	      } 	   	  
    	} else {
    	   if (node instanceof Element) {
    	   	 Element leaf = (Element)node;
 			 String leafName = leaf.getTagName();
 			 if (!(leafName.equals("in") || leafName.equals("out"))) {
    	      String leafType = leaf.getAttribute("type");
    	      validChildren = (List)tagMap.get(leafName);
    	      if (validChildren == null) {
    	         validChildren = new ArrayList();
    	         tagMap.put(leafName, validChildren);
    	      } else {
    	         validChildren.add("#PCDATA");	
    	      }
    	             	
    	      if (!leafType.equals("")) {
    	         tagTypeMap.put(leafName, leafType);
    	      } 
 			 }   	   	  
    	   }	
    	}
    }
    
    private String getInternalSubset2(XmlDocument doc) throws DocumentHelperException {
    	StringBuffer dtd = new StringBuffer();
    	HashMap tagMap = new HashMap();
    	HashMap tagTypeMap = new HashMap();
    	
    	NodeList ins = doc.getElementsByTagName("in");
    	NodeList outs = doc.getElementsByTagName("out");
    	
    	int inCount = ins.getLength();
    	int outCount = outs.getLength();
    	int inOutCount = inCount + outCount;
    	
        NodeList ls = ins;
    	int diff = 0;
   	
    	for (int i = 0; i < inOutCount; i++) {
    	   if (i >= inCount) {
    	   	  ls = outs;
    	   	  diff = inCount;
    	   } 	
    	   
    	   discoverInternalSubset2(ls.item(i - diff), tagMap, tagTypeMap);
    	   
    	}
    		
    	/*
    	Iterator it1 = tagMap.keySet().iterator();
    	Iterator it2 = tagMap.values().iterator();
    	while (it1.hasNext()) {
    		System.out.println("| "+it1.next()+" | "+it2.next()+" |");
    	    
    	}
    	*/
    	
    	Iterator keys = tagMap.keySet().iterator();
    	String nextKey, nextType;
    	List vC;
    	while (keys.hasNext()) {
    		nextKey = (String)keys.next();
    		vC = (List)tagMap.get(nextKey);
    		dtd.append("\n<!ELEMENT ");
    		dtd.append(nextKey);
    		if (vC.size() == 0) {
    		   dtd.append(" (#PCDATA) ");	
    		} else {
    		   dtd.append(" ( ");
    		   for (int i = 0; i < vC.size(); i++) {
    		   	  dtd.append((String)vC.get(i));
    		   	  if (i != vC.size()-1) {
    		   	     dtd.append(",");	
    		   	  }
    		   }
    		   dtd.append(" ) ");	
    		}
    		dtd.append(">");
    		dtd.append("\n<!ATTLIST ");
    		dtd.append(nextKey);
    		dtd.append(" parameter CDATA #IMPLIED ");
    		nextType = (String)tagTypeMap.get(nextKey);
    		if (!nextType.equals("")) {
    		   dtd.append(" type NMTOKEN #FIXED \"");
    		   dtd.append(nextType);
    		   dtd.append("\"");
    		} else {
    		   dtd.append(" type NMTOKEN #FIXED \"string\"");
     			
    		}
    		dtd.append(">");
    	}
    	dtd.append("\n");
    	
    	return dtd.toString(); 
    }
    
    
    private static void discoverInternalSubset(Node parent, NodeList children, HashMap tagMap, HashMap tagTypeMap) throws DocumentHelperException {
     	NodeList childNodes, nextChildren;
    	Element next;
    	String nextName, nextType;
    	List validChildren;
	   
	    if (parent instanceof Element) {
	       String parentName = ((Element)parent).getTagName();
	       String parentType = ((Element)parent).getAttribute("type");	       
	       
	       childNodes = children;
	       
	       validChildren = (List)tagMap.get(parentName);
	       if (validChildren == null) 
	       {	       	
	       	  validChildren = new ArrayList();
	       	  tagMap.put(parentName, validChildren);
	       }
	       
	       if (!parentType.equals("")) 
	       {	       	
    	      tagTypeMap.put(parentName, parentType);
    	   }
	       
    	   for (int i = 0; i < childNodes.getLength(); i++) 
    	   {
    	          if (childNodes.item(i) instanceof Element) 
    	          {
    	             next = (Element)childNodes.item(i);
    	                 	                 	     	                 	                 	 				    	                 	                 	                 	             
    	             if (!next.getTagName().equals("string"))     	                 	             
    	             {
    	             	nextName = next.getTagName();
    	             	validChildren.add(nextName);
    	             	
    	             	nextChildren = next.getChildNodes();
    	             	
    	             	if (nextChildren.getLength() > 0) 
    	             	{
    	             	   discoverInternalSubset(next, nextChildren, tagMap, tagTypeMap);	
    	             	}
    	             	
    	             } 
    	             else 
    	             {
    	             	// do nothing	
    	             }
    	             	
    	          }	
    	          else 
    	          {
    	          	 if (!validChildren.contains("#PCDATA")) 
    	          	 {
    	          	    validChildren.add(0, "#PCDATA");
    	          	 }
    	          	 //ex.printStackTrace();
    	          	 //throw new DocumentHelperException("Mixed content in in/out not allowed.\n"+ex.getMessage());
    	          }
    	      } 	   	  	       
	    }
    }

    
    public static boolean hasElementChildren(Node node) {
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

    public static int getElementChildCount(Node node) {
		int elementCount = 0;
		
		if (node instanceof Element) {
			NodeList nl = node.getChildNodes();
			for (int i = 0; i < nl.getLength(); i++) {
				if (nl.item(i) instanceof Element) {
					elementCount++;	
				}
			}
		} 	
		
		return elementCount;
	}
	

    public static List getElementChildren(Element node) {
		ArrayList ls = new ArrayList();
		
		NodeList nl = node.getChildNodes();
		for (int i = 0; i < nl.getLength(); i++) {
			if (nl.item(i) instanceof Element) {
				ls.add(nl.item(i));	
			}
		} 	
		
		return ls;
	}

   
    /**
    * Store a document with the given name to the local windows file system. The text nodes
    * are encoded to the standard scapa persisted from the standard java form.
    * @param document the document to store.
    * @param name the name of the file into which to store the document.
    */
    
    public void storeDocument(Document document, String destination) throws DocumentHelperException
    {
      Hashtable map = new Hashtable();
      
      //encodeDocument(document, map);

      try
      {           
          FileWriter fw = new FileWriter(destination);
          
          XmlDocument xmlDocument = (XmlDocument) document;
          
          // the external DTD; only need the name
          String externalSubset = xmlDocument.getDocumentElement().getTagName();
          String internalSubset = getInternalSubset(xmlDocument);
          setDocumentSystype(xmlDocument, externalSubset, internalSubset);
          
          // do the encoding after the DTD check or we might end up with nasty
          // whitespace nodes ... shouldn't happen though
          encodeDocument(xmlDocument, map);
          
          fw.write(toXMLString(xmlDocument));
          
          //xmlDocument.write(fw);            

          fw.close();
      }
      catch(IOException e)
      {
          throw new DocumentHelperException("IOException: " + e);
      }       
      catch (Exception e)
      {
          throw new DocumentHelperException("Exception: " + e.getMessage());
      }
      
      mapDocument(document, map);
    }
   

    /**
    * Store a document with the given name to the local windows file system. The text nodes
    * are encoded to the standard scapa persisted from the standard java form.
    * @param document the document to store.
    * @param name the name of the file into which to store the document.
    */
    
    public void storeDocumentNoDTD(Document document, String destination) throws DocumentHelperException
    {
      Hashtable map = new Hashtable();
      
      //encodeDocument(document, map);

      try
      {           
          FileWriter fw = new FileWriter(destination);
          
          XmlDocument xmlDocument = (XmlDocument) document;
          
          // the external DTD; only need the name
          String externalSubset = xmlDocument.getDocumentElement().getTagName();
          String internalSubset = getInternalSubset(xmlDocument);
          setDocumentSystype(xmlDocument, externalSubset, internalSubset);
          
          // do the encoding after the DTD check or we might end up with nasty
          // whitespace nodes ... shouldn't happen though
          encodeDocument(xmlDocument, map);
          
          fw.write(toXMLStringNoDTD(xmlDocument));
          
          //xmlDocument.write(fw);            

          fw.close();
      }
      catch(IOException e)
      {
          throw new DocumentHelperException("IOException: " + e);
      }       
      catch (Exception e)
      {
          throw new DocumentHelperException("Exception: " + e.getMessage());
      }
      
      mapDocument(document, map);
    }
    
    
    private void encodeDocument(Document document, Hashtable map) throws DocumentHelperException
    {
    	//System.out.println("Encoding ...");
    	
    	Element documentElement = document.getDocumentElement();
    	String baseVersion = documentElement.getAttribute("baseVersion");
    	
        if (baseVersion.equals("")) {
        	baseVersion = Versions.vn_Default;	
        } 
    	
    	try {
    		XMLCharacterHandler xch =
    				XMLCharacterHandlerFactory.getXMLCharacterHandler(baseVersion);
        	encodeNode(documentElement, xch, map);
    	} catch(com.scapatech.sdom.utils.version.UnsupportedVersionException ex) {
    		throw new DocumentHelperException(ex.getMessage());	
    	}
    }
    
    private void encodeNode(Node node, XMLCharacterHandler xch, Hashtable map) throws DocumentHelperException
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
        encodeNode(kids.item(i), xch, map);
      }

      if (node.getNodeType() == Node.TEXT_NODE)
      {
        String before = node.getNodeValue();
        String after = encodeString(before, xch);
        
        if (map != null)
        {
            map.put(after, before);
        }
        
                
        node.setNodeValue(after);
      }
    }
    
    private String encodeString(String s, XMLCharacterHandler xch) throws DocumentHelperException
    {
    	//System.out.println("enc: "+ s);
    	
    	String encodedString = xch.encodeElementValue(s);
    	
    	return encodedString;
    	
    	
    	/// old ecncoding
    	/*
        char a [] = s.toCharArray();

        StringBuffer b = new StringBuffer();
        
        b.append('\"');
        
        for (int i = 0; i < a.length; i++)
        {
            switch (a[i])
            {
            case '\b':
              b.append("\\b");
              break;
                        
            case '\t':
              b.append("\\t");
              break;
                        
            case '\r':
              b.append("\\r");
              break;
                        
            case '\n':
              b.append("\\n");
              break;
                        
            case '\'':
              b.append("\\\'");
              break;
                        
            case '\"':
              b.append("\\\"");
              break;
                        
            case '\\':
              b.append("\\\\");
              break;

            default:
              b.append(a[i]);
              break;
            }
        }
        
        b.append('\"');
        
        return b.toString();  
        */     
    }

    private void mapDocument(Document document, Hashtable map) throws DocumentHelperException
    {
        mapNode((Node) document.getDocumentElement(), map);
    }
    
    private void mapNode(Node node, Hashtable map) throws DocumentHelperException
    {    
      NodeList kids = node.getChildNodes();

      for (int i = 0; i < kids.getLength(); i++)
      {
        mapNode(kids.item(i), map);
      }

      if (node.getNodeType() == Node.TEXT_NODE)
      {        
        String after = node.getNodeValue();
        String before = (String) map.get(after);
            
        if (before != null)
        {
            node.setNodeValue(before);
        }
      }
    }
    
    /**
    * Clears a document. Remove the contents, but not the attributes, of the document element.
    * @param document the document to be cleared.
    */
    
    public void clearDocument(Document document) throws DocumentHelperException
    {
        clearNode((Node) document.getDocumentElement());
    }
    
    private void clearNode(Node node) throws DocumentHelperException
    {    
        NodeList kids = node.getChildNodes();

        for (int i = 0; i < kids.getLength(); i++)
        {
            clearNode(kids.item(i));
            node.removeChild(kids.item(i));
        }
    }  

    /**
    * Clones a document.
    * @param document the document to be cloned.
    */
    
    public Document cloneDocument(Document document) throws DocumentHelperException
    {
      // deep clone the document then patch the document type
      XmlDocument xmlDocument = (XmlDocument) (((Node) document).cloneNode(true));

      // setDocumentSystype(xmlDocument, document.getDoctype().getName());
      setDocumentSystype(xmlDocument, document.getDocumentElement().getTagName());

      // return the deep clone document
      return (Document) xmlDocument;
    }

  private void setDocumentSystype(Document document, String type) throws DocumentHelperException
  {
  	 setDocumentSystype(document, type, null);
  }


  private static String getDTDURI(Document doc) throws DocumentHelperException {
  	  String type = getDocumentTypeName(doc);
  	  if (type == null) {
  	  	throw new DocumentHelperException("DocumentHelperException: invalid document type.");
  	  } 
  	  
      char [] a = systemDirectory.toCharArray();
      StringBuffer sb = new StringBuffer();

      sb.append("file://localhost");

      for (int i = 0; i < a.length; i++)
      {
        char c = a[i];

        if (c == '\\')
        {
          c = '/';
        }

		if (i == 0)
		{
	    	if (c != '/')
	    	{
			sb.append('/');
	    	}
		}

        sb.append(c);
      }

      sb.append("/" + type + ".dtd");
  	  
  	  return sb.toString();	
  }
  
  
  private static String getDocumentTypeName(Document doc) {
  	  if (doc == null) {
  	  		return null;
  	  } else {
  	  		return doc.getDocumentElement().getTagName();	
  	  }
  }

  private void setDocumentSystype(Document document, String type, String internal) throws DocumentHelperException
  {
      char [] a = systemDirectory.toCharArray();
      StringBuffer sb = new StringBuffer();

      sb.append("file://localhost");

      for (int i = 0; i < a.length; i++)
      {
        char c = a[i];

        if (c == '\\')
        {
          c = '/';
        }

	if (i == 0)
	{
	    if (c != '/')
	    {
		sb.append('/');
	    }
	}

        sb.append(c);
      }

      sb.append("/" + type + ".dtd");

      ((XmlDocument) document).setDoctype(null, sb.toString(), internal);
  }

	public static void removeTextFromNode(Node n) {
		
		NodeList nl = n.getChildNodes();
		
	 	for (int i = 0; i < nl.getLength(); i++) {
	 		Node tmpn = nl.item(i);
	 		if (tmpn.getNodeType() == Node.TEXT_NODE) {
	 			n.removeChild(tmpn);
	 			i--;
	 		} else {
	 			removeTextFromNode(tmpn);
	 		}//end if
	 	}//end for
		
	}//end method

		    /**
		     * Utility function which returns the first child text node of a given element node
		     *
		     * @param Node The element
		     * @return The first text node.  Returns null if there are none child text nodes
		     */    
	  public static org.w3c.dom.Text getFirstText( org.w3c.dom.Element node )
		    {
		    	NodeList children = node.getChildNodes();
		    	for (int i=0; i<children.getLength(); i++)
		    	{
		    	    Node child = children.item(0);
		    	    if ( child instanceof Text )
		    	    {
		    	    	return (Text) child;
		    	    }
		    	}
		    	return null;
	 }

    /**
     * Utility function which returns the first child text node of a given element node
     *
     * @param Node The element
     * @return The first text node.  Returns null if there are none child text nodes
     */    
    public static String getFirstTextValue( org.w3c.dom.Element node )
    {
    	try {
    		return getFirstText(node).getNodeValue();
    	} catch(NullPointerException ex) {
    		return null;	
    	}
    }



    public static Element createStringElement(Document parentDoc, String text) {
    	return createStringElement(parentDoc, text, null, null);
    }

    public static Element createStringElement(Document parentDoc, String text, String parameter) {
    	return createStringElement(parentDoc, text, parameter, null);
    }

    public static Element createStringElement(Document parentDoc, String text, String parameter, String type) {
    	Element stringElement = parentDoc.createElement("string");
    		
    	if (parameter != null) {
    		stringElement.setAttribute("parameter", parameter);	
    	}

    	if (type != null) {
    		stringElement.setAttribute("type", type);	
    	}
    		
    	if (text != null) {
    		Text content = parentDoc.createTextNode(text);
    		stringElement.appendChild(content);
    	}
    		
    	return stringElement;
    }
    
    public static Element createDataElement(Document parentDoc, String describe, String text, String parameter, String type) {
    	Element dataElement = parentDoc.createElement(UsecaseTags.DATA);
    	if (type != null) {
    		dataElement.setAttribute("type", type);
    	}

    	if (describe != null && describe.trim().length() > 0)
    	{
    		Element describeElement = parentDoc.createElement(UsecaseTags.DESCRIBE);
    	
    		Text content = parentDoc.createTextNode(describe);
    		describeElement.appendChild(content);
    		dataElement.appendChild(describeElement);
    	}

    	Element in = parentDoc.createElement(UsecaseTags.IN);
    	if (parameter != null) {
    		in.setAttribute("parameter", parameter);
    	}
    	
    	if (text != null) {
    		Text content = parentDoc.createTextNode(text);
    		in.appendChild(content);
    	}
    	
    	dataElement.appendChild(in);
    	
    	return dataElement;
    }


    public static void main(String[] args) {
    	int test = 4;
    	
    	try {
    	   if (test == 1) {
    	   	  testDTDDiscovery(); 
    	   } else if (test == 2) {
    	   	  testReadWrite(); 
    	   } else if (test == 3) {
    	   	  testWhitespaceRemoval();
    	   } else if (test == 4) {
    	   	  testDocumentHelper();
    	   }
    	} catch(Exception ex) {
    	   ex.printStackTrace();	
    	}
    	
    }
    
    
    public static void testDocumentHelper() throws DocumentHelperException {
    	Utilities.setStdPath("C:\\LOCAL\\Scapa\\users\\stefan\\WORKING\\BUILD_2_0");    	
    	DocumentHelper dh = new DocumentHelper();
    	String file = "test\\tl2_test_dtd+";
    	String inPath1 = "C:\\LOCAL\\Scapa\\users\\stefan\\WORKING\\BUILD_2_0\\projects\\"+file+".task";
    	String outPath1 = "C:\\LOCAL\\Scapa\\users\\stefan\\WORKING\\BUILD_2_0\\projects\\"+file+"_out_1.task";
    	String outPath2 = "C:\\LOCAL\\Scapa\\users\\stefan\\WORKING\\BUILD_2_0\\projects\\"+file+"_out_2.task";
    	String outPath3 = "C:\\LOCAL\\Scapa\\users\\stefan\\WORKING\\BUILD_2_0\\projects\\"+file+"_out_3.task";
    	String outPath4 = "C:\\LOCAL\\Scapa\\users\\stefan\\WORKING\\BUILD_2_0\\projects\\"+file+"_out_4.task";

    	Document doc1 = dh.fetchScapaDocFromXMLContainer(inPath1, true);
    	dh.storeDocument(doc1, outPath1);
    	Document doc2 = dh.fetchScapaDocFromXMLContainer(outPath1, true);
    	dh.storeDocument(doc2, outPath2);
    	Document doc3 = dh.fetchScapaDocFromXMLContainer(outPath2, true);
    	
    	NodeList ins = doc3.getElementsByTagName("in");
    	NodeList outs = doc3.getElementsByTagName("out");
    	
    	Node in = ins.item(2);
    	Node out = outs.item(4);
    	
        NodeList inLs = in.getChildNodes();
        while (inLs.getLength() > 0) {
           in.removeChild(inLs.item(0));	
        }
        Element e1 = doc3.createElement("enterprise");
        Text t1 = doc3.createTextNode("USS-E");
        Element e2 = doc3.createElement("captain");
        e2.setAttribute("type", "long");
        Text t2 = doc3.createTextNode("Picard");
        //e1.appendChild(t1);
        in.appendChild(e1);
        e1.appendChild(e2);
        e2.appendChild(t2);
    	
    	dh.storeDocument(doc3, outPath3);
    	Document doc4 = dh.fetchScapaDocFromXMLContainer(outPath3, true);
    	dh.storeDocument(doc4, outPath4);
    	
    }
    
    public static void testDTDDiscovery() throws DocumentHelperException {
    	DocumentHelper dh = new DocumentHelper();
    	String file = "test\\tl2_test_dtd+";
    	String inPath = "C:\\LOCAL\\Scapa\\users\\stefan\\WORKING\\BUILD_2_0\\projects\\"+file+".task";
    	String outPath = "C:\\LOCAL\\Scapa\\users\\stefan\\WORKING\\BUILD_2_0\\projects\\"+file+"_out.task";
    	//Document doc = dh.fetchDocument(inPath, true);
    	XmlDocument doc = null;
    	
    	try {
    		doc = XmlDocument.createXmlDocument(new FileInputStream(inPath), false);
    		
    		FileWriter fw = new FileWriter(outPath);

          	XmlDocument xmlDocument = (XmlDocument) doc;
          
          	String externalSubset = xmlDocument.getDocumentElement().getTagName();
          	String internalSubset = DocumentHelper.getInternalSubset(xmlDocument);
          	System.out.println("Here is what I have to offer for a DTD: \n"+internalSubset);
          	//setDocumentSystype(xmlDocument, externalSubset, internalSubset);
          	xmlDocument.write(fw);            
          	fw.close();
    	} catch(Exception ex) {
    	   ex.printStackTrace();
    	}

    }
    
    
    public static void testWhitespaceRemoval() throws DocumentHelperException {
    	DocumentHelper dh = new DocumentHelper();
    	String file = "test\\tl2_test_dtd+";
    	String inPath = "C:\\LOCAL\\Scapa\\users\\stefan\\WORKING\\BUILD_2_0\\projects\\"+file+".task";
    	String outPath = "C:\\LOCAL\\Scapa\\users\\stefan\\WORKING\\BUILD_2_0\\projects\\"+file+"_out.task";
    	Document doc = dh.fetchScapaDocFromXMLContainer(inPath, true);
    	
    	DocumentHelper.displayDocument(doc);
    	
    	NodeList nl = doc.getElementsByTagName("in");
    	Node next, n;
    	for (int i = 0; i < nl.getLength(); i++) {
    		next = nl.item(i);
    		if (next instanceof Element) {
    		   NodeList nl2 = ((Element)next).getChildNodes();
    		   System.out.println("<in> had "+nl2.getLength()+" children.");
    		   for (int ii = 0; ii < nl2.getLength(); ii++) {
    		   	  n = nl2.item(ii);
    		   	  if (n instanceof Element) {
    		   	  	 System.out.println("<"+((Element)n).getTagName()+">");
    		   	  } else {
    		   	     System.out.println(">>"+n.getNodeValue()+"<<");	
    		   	  } 
    		   }
    		}	
    	}
    	
    	dh.storeDocument(doc, outPath);
    }
    
    
    public static void testReadWrite() throws DocumentHelperException {
    	DocumentHelper dh = new DocumentHelper();
    	String file = "ars_tl1_ref";
    	String inPath = "C:\\LOCAL\\Scapa\\users\\stefan\\WORKING\\BUILD_2_0\\projects\\"+file+".task";
    	String outPath = "C:\\LOCAL\\Scapa\\users\\stefan\\WORKING\\BUILD_2_0\\projects\\"+file+"_out.task";
    	Document doc = dh.fetchScapaDocFromXMLContainer(inPath, false);
    	dh.storeDocument(doc, outPath);
    }


    public static String escapeUnicode(String s, boolean xmlSafe)
    {
    	StringBuffer sb = new StringBuffer();
    	
    	if (s != null)
    	{
	    	char[] chars = s.toCharArray();
	    	String urlUnsafe = "&<>\"'";
	    	
	    	for (int i = 0; i < chars.length; i++)
	    	{
	    		if (chars[i] > 127 || chars[i] < 0 || (xmlSafe && urlUnsafe.indexOf(chars[i]) >= 0)) 
	           		sb.append("&#x"+Integer.toHexString(0xFFFF & ((int)chars[i]))+";");
	    		else
	    			sb.append(chars[i]);
	    	}
    	}
    	return sb.toString();
    }
    
	private static String toXMLStringNoDTD(XmlDocument doc) throws DocumentHelperException {
        StringBuffer docBuffer = new StringBuffer();
        
        Element documentElement = doc.getDocumentElement();
        
        docBuffer.append("<?xml version=\"1.0\"?>");
        docBuffer.append("\n\n");
        
        docBuffer.append(toXMLString(documentElement, 0));
        
        return docBuffer.toString();  
	}

	public static String toXMLString(XmlDocument doc) throws DocumentHelperException {
        StringBuffer docBuffer = new StringBuffer();
        
        Element documentElement = doc.getDocumentElement();
        
        docBuffer.append("<?xml version=\"1.0\"?>");
        docBuffer.append("\n\n");
        
        docBuffer.append("<!DOCTYPE ");
        docBuffer.append(getDocumentTypeName(doc));
        docBuffer.append(" SYSTEM '");
        docBuffer.append(getDTDURI(doc));
        docBuffer.append("' [");
        docBuffer.append(getInternalSubset(doc));
        docBuffer.append("]>");
        
        docBuffer.append("\n\n");
        
        docBuffer.append(toXMLString(documentElement, 0));
        
        return docBuffer.toString();  
	}
	
	
	public static String toXMLString(Node e, int depth) throws DocumentHelperException {
	  StringBuffer s = new StringBuffer();
	  String space = "  ";

	  if (e instanceof Element) {
	  	s.append("\n");
	  	for (int i = 0; i < depth; i++) {
	  		s.append(space);
	  	}
      	s.append("<");
      	s.append(((Element)e).getTagName());
      	
      	NamedNodeMap attrs = e.getAttributes();
        Node nextAttribute = null;
        for (int i = 0; i < attrs.getLength(); i++) {
      	   nextAttribute = attrs.item(i);
      	   if (nextAttribute instanceof Attr) {
           	  s.append(" ");
           	  s.append(((Attr)nextAttribute).getName());
           	  s.append("=");
           	  s.append("\"");
           	  s.append(escapeUnicode(((Attr)nextAttribute).getValue(), false));
           	  s.append("\"");
      	   }
        }
      
        NodeList children = e.getChildNodes();
      
      	if (		(children.getLength() == 0)
      			||	((children.getLength() == 1) && (children.item(0) instanceof Text) && toXMLString(children.item(0), 0).equals(""))) {
           s.append("/>");
        } else {
           s.append(">");
           for (int i = 0; i < children.getLength(); i++) {
              s.append(toXMLString(children.item(i), depth+1));
           }
           
           if ((children.getLength() == 1) && (children.item(0) instanceof Text)) {
             // do nothing
           } else {
           	 s.append("\n");
	  	     for (int i = 0; i < depth; i++) {
	  			s.append(space);
	  	     } 
           }
           
           s.append("</");
           s.append(((Element)e).getTagName());
           s.append(">");
      	}
      } else if (e instanceof Text) {
      	  s.append(escapeUnicode(e.getNodeValue(), false));
      } else {
		  System.out.println("IGNORING NODE OF TYPE \"" + e.getNodeName() + "\" WITH VALUE \"" + e.getNodeValue() + "\".");
		  //throw new DocumentHelperException("DocumentHelperException: writer could not handle node type"+e.getNodeType());      	
      }
		
	  return s.toString();
	}
	

	public static String getValidXMLString(
										String xmlString) throws NullPointerException {
		return getValidXMLString(
							xmlString,
							invalidXMLCharacterHandler);	
	}										

	
	public static String getValidXMLString(
										String xmlString,
										InvalidXMLCharacterHandler handler) throws NullPointerException {
		
		StringBuffer sb = new StringBuffer();
		
		if (xmlString == null) {
			return null;
		} else {
			char[] c_inv = xmlString.toCharArray();
			for (int i = 0; i < c_inv.length; i++) {
				sb.append(getInvalidXMLCharacterReplacement(c_inv[i]));		
			}
		}
		return sb.toString();
	}										
	
	
	public static char getInvalidXMLCharacterReplacement(
										char invalidXMLCharacter) throws NullPointerException {
		return getInvalidXMLCharacterReplacement(
							invalidXMLCharacter,
							invalidXMLCharacterHandler);										
	}

	
	public static char getInvalidXMLCharacterReplacement(
										char invalidXMLCharacter,
										InvalidXMLCharacterHandler handler) throws NullPointerException {
		return handler.getCharacterReplacement(invalidXMLCharacter);										
	}
	
	public static void normalizeNestedStrings(Element e) {
		String tagName = e.getTagName();
		List ls = DocumentHelper.getElementChildren(e);
		Document parentDoc = e.getOwnerDocument();
		
		if (tagName.equals(UsecaseTags.IN) || tagName.equals(UsecaseTags.OUT)) {
			if ((ls.size() > 0) && ( ((Element)ls.get(0)).getTagName().equals(UsecaseTags.STRING) )) {
				List currLs = new ArrayList();
				List currSubLs = new ArrayList();
				Element el;
				
				// break up into sequences with and without parameterisation
				for (int i = 0; i < ls.size(); i++) {
					el = (Element)ls.get(i);
					if ( ! el.getAttribute("parameter").equals("")) {
						if (currSubLs.size() > 0) {
							currLs.add(currSubLs);
							currSubLs = new ArrayList();	
						}
						currSubLs.add(el);
						currLs.add(currSubLs);
						currSubLs  = new ArrayList();
					} else {
						currSubLs.add(el);	
					}
				}
				
				if (currSubLs.size() > 0) {
				    currLs.add(currSubLs);
				}
				
				List nextLs;
				Element nextString, normalizedString = null;
				StringBuffer sb = new StringBuffer();
				
				for (int i = 0; i < currLs.size(); i++) {
					nextLs = (List)currLs.get(i);
					// a size of one indicates that we have a parameterised string element
					// which will remain untouched, everything with a size greater one must
					// be a collection of unparameterised string elements that have to be
					// normalised
					if (nextLs.size() == 1) {
						if (normalizedString != null) {
							nextString = (Element)nextLs.get(0);
							e.insertBefore(normalizedString, nextString);
							normalizedString = null;	
						} 
						// if the normalizedString is null we have not yet come across
						// a sequence of string elements to be normalized and so all
						// string elements seen so far are left untouched; hence, in this
						// case we don't have to do anything
					} else {
					    // clear the buffer from the previously normalized strings 
					    sb.delete(0, sb.length());
						for (int ii = 0; ii < nextLs.size(); ii++) {
							nextString = (Element)nextLs.get(ii);
							sb.append( getFirstTextValue(nextString) );	
							e.removeChild(nextString);
						}
						normalizedString = createStringElement(parentDoc, sb.toString());
						
						if (i == currLs.size()-1) {
							e.appendChild(normalizedString);	
						}
					}
				}
			}
		} else {
			for (int i = 0; i < ls.size(); i++) {
				normalizeNestedStrings((Element)ls.get(i));	
			}	
		}
			
	}
	
	public static String getNormalizedStringElementsTextValue(Element elt) {
	    String textValue = null;
	    if (elt != null) {
	        StringBuffer sb = new StringBuffer();
	        NodeList nl = elt.getChildNodes();
	        if (nl != null) {
	            for (int i = 0; i < nl.getLength(); i++) {
	                if (nl.item(i) instanceof Element) {
	                    if (((Element)nl.item(i)).getTagName().equals("string")) {
	                        sb.append(DocumentHelper.getFirstTextValue((Element)nl.item(i)));
	                    } else {
	                        return null;
	                    }
	                } else if (nl.item(i) instanceof Text) {
	                    sb.append( ((Text)nl.item(i)).getNodeValue() );
	                }
	            }
	        }
	        textValue = sb.toString();
	    }
	    return textValue;
	}
	
	private static Element normalizeStringElements(List ls) {
		StringBuffer sb = new StringBuffer();
		
		if (ls.size() == 0) {
			return null;	
		}
		
		for (int i = 0; i < ls.size(); i++) {
			sb.append( getFirstTextValue( (Element)ls.get(i) ) );	
		}
		
		return createStringElement( ((Element)ls.get(0)).getOwnerDocument(), sb.toString());
	}
	
	
	/**
	 *	This function will determine if the named ".task" file was converted from
	 *	TL1.0 to TL2.0 by this instance of "DocumentHelper".
	 *
	 *	@param key		The URI of the ".task" file.
	 *	@return rtn		"true" if the ".task" file was converted to TL2.0 from TL1.0.
	 */
	public boolean taskConverted(String key)
	{
		boolean rtn = false;
		
		//null check.
		if(key==null)
		{
			rtn = false;
			return (rtn);
		}//if.
		
		//empty string check.
		if(key.equals(""))
		{
			rtn = false;
			return (rtn);
		}//if.
		
		if(this.convertedTasksList != null)
		{
			if(this.convertedTasksList.size() > 0)
			{
				if(this.convertedTasksList.contains(key))
				{
					rtn = true;
					return (rtn);
				}//if.
			}//if.
		}//if.
				
		rtn = false;
		return (rtn);
	}//function.
	

	public static String getDomAttribute(Element element, String attributeName, String defaultValue)
	{
		String value = element.getAttribute(attributeName);
		
		return value == null ? defaultValue : value;
	}

	public static int getDomNumericAttribute(Element element, String attributeName, int defaultValue)
	{
		try
		{
			return (new Integer(element.getAttribute(attributeName))).intValue();
		}
		catch (NumberFormatException e)
		{
			return defaultValue;
		}
	}
	
	public static long getDomLongAttribute(Element element, String attributeName, long defaultValue)
	{
		try
		{
			return (new Long(element.getAttribute(attributeName))).longValue();
		}
		catch (NumberFormatException e)
		{
			return defaultValue;
		}
	}
	
	
	public static float getDomFloatAttribute(Element element, String attributeName, float defaultValue)
	{
		try
		{
			return (new Float(element.getAttribute(attributeName))).floatValue();
		}
		catch (NumberFormatException e)
		{
			return defaultValue;
		}
	}
	
	public static double getDomDoubleAttribute(Element element, String attributeName, double defaultValue)
	{
		try
		{
			return (new Double(element.getAttribute(attributeName))).doubleValue();
		}
		catch (NumberFormatException e)
		{
			return defaultValue;
		}
	}
	
	public static int getDomCodedAttribute(Element element, String attributeName, String [] values, int defaultValue)
	{
		for (int i=0; i<values.length; i++)
		{
			if (element.getAttribute(attributeName).equals(values[i])) return i;
		}
		
		return defaultValue;
	}
	
	public static boolean getDomBooleanAttribute(Element element, String attributeName, boolean defaultValue)
	{
		String temp = element.getAttribute(attributeName);
		
		if (temp.equals("yes") || temp.equals("true")) return true;
		if (temp.equals("no") || temp.equals("false")) return false;
	
		return defaultValue;
	}
	
	public static String getDomNodeValue(Element element, String defaultValue)
	{
		Node node = element.getFirstChild();
		if (node != null)
			if (node instanceof Text)			
				return ((Text)node).getNodeValue();
		return defaultValue;
	}
	
	public static Element setDomNodeValue(Element element, String value)
	{
		Text text = element.getOwnerDocument().createTextNode(value);
		element.appendChild(text);
		return element;
	}
	
	public static String node2String(Node n) throws Exception 
	{
		return new String(node2Stream(n).toString());
	}
	
	public static Document string2Node(String string) throws Exception 
	{
		DocumentBuilderFactory fac = DocumentBuilderFactory.newInstance();
		DocumentBuilder builder = fac.newDocumentBuilder();
		return builder.parse(new InputSource(new StringReader(string)));
	}
	

	public static OutputStream node2Stream(Node node) throws Exception 
	{
		Transformer tf = TransformerFactory.newInstance().newTransformer();
		tf.setOutputProperty("indent", "yes");
		tf.setOutputProperty("{http://xml.apache.org/xalan}indent-amount", "4");
		
		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		
		tf.transform(new DOMSource(node), new StreamResult(outputStream));
		
		return outputStream;
	}

	public static Node stream2Node(InputStream stream) throws Exception 
	{
		Transformer tf = TransformerFactory.newInstance().newTransformer();

		DOMResult result = new DOMResult();
		
		tf.transform(new StreamSource(stream), result);

		return result.getNode();
	}
}

