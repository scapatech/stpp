package com.scapatech.sdom.parser;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StringReader;
import java.io.Writer;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.InputSource;

import com.scapatech.sdom.SDOMException;
import com.scapatech.sdom.XMLDoc;
 
/**
 * <code>SDOMParser</code> provides the functionality to create SDOM representations
 * of XML documents in the context of the Scapa StressTest software (task and application.xml
 * documents). <code>SDOMParser</code> is based on a SAX2 parser and appropriate handlers
 * for the specific XML document types. Use the appropriate methods to parse XML 
 * documents.
 * 
 * @see com.scapatech.sdom.parser.TaskDocumentHandler
 * @see com.scapatech.sdom.parser.AppDocumentHandler
 */
public class SDOMParser
{
    private SAXParser saxParser;
    private InputSource inputSource;
    private TaskDocumentHandler taskHandler;
    private AppDocumentHandler appXmlHandler;  
    
    static Object sink = null; 
    
    /**
     * Creates an instance of <code>SDOMParser</code> which is based on a 
     * namespace-aware SAX2 parser which is non-validating with regard to 
     * DTDs.
     *
     * @exception com.scapatech.SDOMException if creation of a SAXParser fails
     */
    public SDOMParser() throws SDOMException
    {
        SAXParserFactory factory = SAXParserFactory.newInstance();
        factory.setValidating(false);
        factory.setNamespaceAware(true);
        try
        {
           saxParser = factory.newSAXParser();
           taskHandler = new TaskDocumentHandler();
           appXmlHandler = new AppDocumentHandler();
           
           if (sink == null)
        	   sink = new Object(); // We synch on this object to serialise parsing
        }
        catch(Exception ex)
        {
        	throwParseException("Failed to construct " + getClass().getSimpleName(), ex);
        }
    }
    
    /**
     * Parses a task file.
     *
     * @param file String representing the path/file name of a task file
     * @param validateSyntax true if the task file should be validated, false
     *        otherwise; NOTE that well-formedness will be checked by the 
     *        SAXParser in any case
     * @return an instance of <code>XMLDoc</code> which in this case is also an 
     *         instance of <code>TaskDoc</code>
     * @exception com.scapatech.SDOMException if parsing fails which may be
     *            due to invalidity of the document (not well-formed or 
     *            not syntactically valid with regard to the document structure
     *            or types)
     */
    public XMLDoc parseTask(String file, boolean validateSyntax) throws SDOMException
    {
    	synchronized(sink)
    	{
	         try
	         {
	            inputSource = new InputSource(new BufferedReader(new FileReader(file)));
	            taskHandler.setValidation(validateSyntax);
	            saxParser.parse(inputSource, taskHandler);
	         }
	         catch(Exception ex)
	         {
	        	 throwParseException(getClass().getSimpleName() + ".parseTask(" + file + ") failed", ex);
	         }
	         
	         return taskHandler.getParsedDoc();
    	}
    }
    
	/**
	 * Parses a task file.
	 *
	 * @param file String representing the path/file name of a task file
	 * @param validateSyntax true if the task file should be validated, false
	 *        otherwise; NOTE that well-formedness will be checked by the 
	 *        SAXParser in any case
	 * @return an instance of <code>XMLDoc</code> which in this case is also an 
	 *         instance of <code>TaskDoc</code>
	 * @exception com.scapatech.SDOMException if parsing fails which may be
	 *            due to invalidity of the document (not well-formed or 
	 *            not syntactically valid with regard to the document structure
	 *            or types)
	 */
	public XMLDoc parseTaskFromString(String str, boolean validateSyntax) throws SDOMException 
	{
		synchronized(sink)
		{
			 try
			 {
				inputSource = new InputSource(new BufferedReader(new StringReader (str)));
				taskHandler.setValidation(validateSyntax);
				saxParser.parse(inputSource, taskHandler);
			 }
			 catch(Exception ex)
			 {
				 throwParseException(getClass().getSimpleName() + ".parseTaskFromString failed", ex);
			 }
			 
			 return taskHandler.getParsedDoc();
		}
	}

	/**
	 * Parses a task string.
	 *
	 * @param taskString String containing the actual xml of the task.
	 * @param validateSyntax true if the task file should be validated, false
	 *        otherwise; NOTE that well-formedness will be checked by the 
	 *        SAXParser in any case
	 * @return an instance of <code>XMLDoc</code> which in this case is also an 
	 *         instance of <code>TaskDoc</code>
	 * @exception com.scapatech.SDOMException if parsing fails which may be
	 *            due to invalidity of the document (not well-formed or 
	 *            not syntactically valid with regard to the document structure
	 *            or types)
	 */
	public XMLDoc parseTaskString(String taskString, boolean validateSyntax) throws SDOMException
	{
		synchronized(sink)
		{
			 try
			 {
				inputSource = new InputSource(new StringReader(taskString));
				taskHandler.setValidation(validateSyntax);
				saxParser.parse(inputSource, taskHandler);
			 }
			 catch(Exception ex)
			 {
				 throwParseException(getClass().getSimpleName() + ".parseTaskString failed", ex);
			 }
			 
			 return taskHandler.getParsedDoc();
		}
	}
    
    /**
     * Parses an application.xml file.
     *
     * @param file String representing the path/file name of an application.xml file
     * @param validateSyntax true if the application.xml file should be validated, false
     *        otherwise; NOTE that well-formedness will be checked by the 
     *        SAXParser in any case
     * @return an instance of <code>XMLDoc</code> which in this case is also an 
     *         instance of <code>AppDoc</code>
     * @exception com.scapatech.SDOMException if parsing fails which may be
     *            due to invalidity of the document (not well-formed or 
     *            not syntactically valid with regard to the document structure
     *            or types)
     */
    public XMLDoc parseAppXml(String file, boolean validateSyntax) throws SDOMException 
    {
    	synchronized(sink)
    	{
	         try
	         {
	            inputSource = new InputSource(new BufferedReader(new FileReader(file)));
	            appXmlHandler.setValidation(validateSyntax);
	            saxParser.parse(inputSource, appXmlHandler);
	         }
	         catch(Exception ex)
	         {
	        	 throwParseException(getClass().getSimpleName() + ".parseAppXml('" + file + "', Validate:" + String.valueOf(validateSyntax).toUpperCase() + ") failed", ex);
	         } 
	         
	         return appXmlHandler.getParsedDoc();
    	}
    }
    
	/**
	 * Parses an application.xml file.
	 *
	 * @param file String representing the path/file name of an application.xml file
	 * @param validateSyntax true if the application.xml file should be validated, false
	 *        otherwise; NOTE that well-formedness will be checked by the 
	 *        SAXParser in any case
	 * @return an instance of <code>XMLDoc</code> which in this case is also an 
	 *         instance of <code>AppDoc</code>
	 * @exception com.scapatech.SDOMException if parsing fails which may be
	 *            due to invalidity of the document (not well-formed or 
	 *            not syntactically valid with regard to the document structure
	 *            or types)
	 */
	public XMLDoc parseAppXmlFromString(String str, boolean validateSyntax) throws SDOMException
	{
		synchronized(sink)
		{
			 try
			 {
				inputSource = new InputSource(new BufferedReader(new StringReader(str)));
				appXmlHandler.setValidation(validateSyntax);
				saxParser.parse(inputSource, appXmlHandler);
			 }
			 catch(Exception ex)
			 {
				 throwParseException(getClass().getSimpleName() + ".parseAppXmlFromString(Validate:" + String.valueOf(validateSyntax).toUpperCase() + ") failed", ex);
			 } 
	         
			 return appXmlHandler.getParsedDoc();
		}
	}
    
    public void writeXMLFile(Writer writer, XMLDoc doc) throws SDOMException
    {
        try
        {
            XMLCharacterHandler xch = XMLCharacterHandlerFactory.getXMLCharacterHandler(doc.getVersionNumber());            
            String content = doc.toXMLString(xch);
            writer.write(content);
            writer.close();
        }
        catch(IOException ex)
        {
        	throwParseException(getClass().getSimpleName() + ".writeXMLFile() failed", ex);
        }
    }
    
    public void writeXMLFile(String path, XMLDoc doc) throws SDOMException
    {
        try
        {
            BufferedWriter writer = new BufferedWriter(new FileWriter(path));
            XMLCharacterHandler xch = XMLCharacterHandlerFactory.getXMLCharacterHandler(doc.getVersionNumber() );            
            String content = doc.toXMLString(xch);
            writer.write(content);
            writer.close();
        }
        catch(IOException ex)
        {
        	throwParseException(getClass().getSimpleName() + ".writeXMLFile('" + path + "') failed", ex);
        }
    }
    
    private void throwParseException(String msg, Exception exc) throws ParseException
    {
    	if (exc != null)
    	{
    		msg += " - Caused by " + exc.getClass().getSimpleName();
    		
    		String eMsg = exc.getMessage();
    	
	    	if (eMsg != null)
	    		eMsg = eMsg.trim();
	    	
	    	if (eMsg != null && !eMsg.equals(""))
	    		msg += ": " + eMsg;
    	}
    	
    	throw new ParseException(msg);
    }
}