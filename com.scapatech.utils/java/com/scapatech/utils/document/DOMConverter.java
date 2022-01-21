package com.scapatech.utils.document;

import java.io.FileWriter;

import org.w3c.dom.Document;

import com.scapatech.sdom.SDOMException;
import com.scapatech.sdom.XMLDoc;
import com.scapatech.sdom.parser.SDOMParser;
import com.scapatech.sdom.parser.XMLCharacterHandlerFactory;

/*
 * Created on 02-Oct-2003
 *
 * Provides the functionality to convert a task or application given
 * as a DOM instance into an SDOM instance and vice versa.
 * 
 * @author Stefan Daume
 */
public class DOMConverter
{
	private static DOMConverter converter = new DOMConverter();
	private DocumentHelper docHelper = null;
	private SDOMParser sdomParser = null;
	
	private DOMConverter()
	{
		try
		{
			docHelper = new DocumentHelper();
			sdomParser = new SDOMParser();
		}
		catch(SDOMException ex)
		{
			ex.printStackTrace();
			docHelper = null;
			sdomParser = null;
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
			docHelper = null;
			sdomParser = null;			
		}
	}
	
	public static XMLDoc convert_From_DOM_To_SDOM(Document document) throws DOMConverterException
	{
		return converter.convertDOM_To_SDOM(document);	
	} 
	
	public static Document convert_From_SDOM_To_DOM(XMLDoc xmlDoc) throws DOMConverterException
	{
		return converter.convertSDOM_To_DOM(xmlDoc);	
	} 
	
	private XMLDoc convertDOM_To_SDOM(Document document) throws DOMConverterException
	{
		XMLDoc xmlDoc = null;
    	
		try
		{
			String xmlString = docHelper.convertDocumentToStringNoDTD(document);
			xmlDoc = sdomParser.parseTaskFromString(xmlString, false);
		}
		catch(SDOMException ex)
		{
			ex.printStackTrace();
			throw new DOMConverterException("Unable to convert DOM to SDOM due to SDOMParser failure.");
		}
		catch(NullPointerException ex)
		{
			ex.printStackTrace();
			throw new DOMConverterException("Unable to initialize DOMConverter");
		}
    	
		return xmlDoc;
	}

	private Document convertSDOM_To_DOM(XMLDoc xmlDoc) throws DOMConverterException
	{
		boolean createDodgyDocument = false;
		Document document = null;
		
		try
		{
			String version = xmlDoc.getVersionNumber();
			String xml = xmlDoc.toXMLString( XMLCharacterHandlerFactory.getXMLCharacterHandler(version) );
			
			if (createDodgyDocument)
			{
				try
				{
					FileWriter fw = new FileWriter("c:\\working\\runtime\\Web\\Issue2\\dodgy\\dodgy1.xml");
					fw.write(xml);
					fw.close();
				}
				catch (Exception e){}
			}
			
			document = docHelper.fetchDocumentFromXMLContainer(xml, false);
		}
		catch(SDOMException ex)
		{
			ex.printStackTrace();
			throw new DOMConverterException("Unable to convert DOM to SDOM due to SDOM serialisation failure.");		
		}
		catch(DocumentHelperException ex)
		{
			ex.printStackTrace();
			throw new DOMConverterException("Unable to convert SDOM to DOM due to DocumentHelper parse failure.");			
		}
		catch(NullPointerException ex)
		{
			ex.printStackTrace();
			throw new DOMConverterException("Unable to initialize DOMConverter");
		}
		
		return document;
	}
}
