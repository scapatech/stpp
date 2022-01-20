package com.scapatech.mediator.ThinClient.converter;

import org.w3c.dom.*;
import com.scapatech.utils.converter.*;

/**
 * @author neil
 *
 * To change this generated comment edit the template variable "typecomment":
 * Window>Preferences>Java>Templates.
 * To enable and disable the creation of type comments go to
 * Window>Preferences>Java>Code Generation.
 */
public class ThinClientUsecaseConverter implements UsecaseConverter
{
	Document document;
	StringBuffer report = new StringBuffer();
	
	static final char SPACE = 32;
	static final char QUOTE = 34;
	static final char NEWLINE = 10;
	static final char RETURN = 13; 
	
	/**
	 * Converts any usecase conforming to versions prior to that returned by
	 * <code>getTargetVersion()</code> into a format conforming to the target 
	 * version and returns.
	 * 
	 * @param outdatedUsecase the usecase to be converted
	 * @return the converted instance of the given usecase
	 * @throws com.scapatech.utils.converter.UsecaseConverterException if the
	 * 			given usecase can not be converted into a format conforming to
	 * 			the target version
	 */
	public Document convertUsecase(Document document) throws UsecaseConverterException
	{
		this.document = document;
		
		Element usecase = (Element)document.getDocumentElement();
		
		// CONVERT APPLICATION ATTRIBUTE
		usecase.setAttribute("application", "com.scapatech.generic.ThinClient");
		
		// CONVERT CONTEXTS
		Element declare = (Element)usecase.getElementsByTagName("declare").item(0);
		NodeList parameters = declare.getElementsByTagName("parameter");
		
		for (int i=0; i<parameters.getLength(); i++)
		{
			Element parameter = (Element)parameters.item(i);
			String context = parameter.getAttribute("context");
			
			if (context.equalsIgnoreCase("CITRIX_CLIENT"))
				parameter.setAttribute("context", "ThinClient_CLIENT");
			else if (context.equalsIgnoreCase("CITRIX_USER"))
				parameter.setAttribute("context", "ThinClient_USER");
			else if (context.equalsIgnoreCase("CITRIX_PASSWORD"))
				parameter.setAttribute("context", "ThinClient_PASSWORD");
			else if (context.equalsIgnoreCase("CITRIX_KEYSTROKES"))
				parameter.setAttribute("context", "ThinClient_KEYSTROKES");
		}
		
		
		// CONVERT CALLS
		Element execute = (Element)usecase.getElementsByTagName("execute").item(0);
		NodeList calls = execute.getElementsByTagName("call");
		
		for (int i=0; i<calls.getLength(); i++)
		{
			Element call = (Element)calls.item(i);
			
			String procedure = call.getAttribute("procedure");
			
			if (procedure.equals("CitrixStartup"))
				convertStartup(call);
			else if (procedure.equals("CitrixStartupEx"))
				convertStartupEx(call);
			else if (procedure.equals("CitrixSetScript"))
				convertSetScript(call);
			else if (procedure.equals("CitrixStart"))
				convertStart(call);
			else if (procedure.equals("CitrixFinish"))
				convertFinish(call);
			else if (procedure.equals("CitrixInitialize"))
				convertInitialize(call);
			else if (procedure.equals("CitrixBeginLoop"))
				convertBeginLoop(call);
			else if (procedure.equals("CitrixEndLoop"))
				convertEndLoop(call);
			else if (procedure.equals("CitrixStopLoop"))
				convertStopLoop(call);
			else if (procedure.equals("CitrixRendezvous"))
				convertRendezvous(call);
			else if (procedure.equals("CitrixSendString"))
				convertSendString(call);
			else if (procedure.equals("CitrixCleanup"))
				convertCleanup(call);
		}
		
		return document;
	}

	/**
	 * Returns a String specifying the connector target version for this 
	 * usecase converter. 
	 */
	public String getTargetVersion()
	{
		return "2.0";
	}
	
	void convertStartup(Element call)
	{
		// CHANGE PROCEDURE ATTRIBUTE
		call.setAttribute("procedure", "ThinClientStartup");
		
		// GET THE DATA ELEMENTS (ARGUMENTS)
		NodeList arguments = call.getChildNodes();
		
		// REMOVE "Adapter Name" DATA ELEMENT
		call.removeChild(arguments.item(10));
		
		// CREATE "Type" DATA ELEMENT
		Element typeElement = document.createElement("data");
		Element typeInElement = document.createElement("in");
		Text typeData = document.createTextNode("ICA");
		typeInElement.appendChild(typeData);
		typeElement.appendChild(typeInElement);
		
		// INSERT "Type" DATA ELEMENT AS THE 2ND CHILD
		call.insertBefore(typeElement, arguments.item(1));
	}

	void convertStartupEx(Element call)
	{
		// CHANGE PROCEDURE ATTRIBUTE
		call.setAttribute("procedure", "ThinClientStartupEx");
		
		// GET THE DATA ELEMENTS (ARGUMENTS)
		NodeList arguments = call.getChildNodes();

		// REMOVE "Adapter Name" DATA ELEMENT
		call.removeChild(arguments.item(10));
		
		// CREATE "Type" DATA ELEMENT
		Element typeElement = document.createElement("data");
		Element typeInElement = document.createElement("in");
		Text typeData = document.createTextNode("ICA");
		typeInElement.appendChild(typeData);
		typeElement.appendChild(typeInElement);
		
		// INSERT "Type" DATA ELEMENT AS THE 2ND CHILD
		call.insertBefore(arguments.item(1), typeElement);
	}

	void convertSetScript(Element call)
	{
		// CHANGE PROCEDURE ATTRIBUTE
		call.setAttribute("procedure", "ThinClientSetScript");
		
		// GET THE DATA ELEMENTS (ARGUMENTS)
		NodeList arguments = call.getChildNodes();
		
		String [] files = new String[3];
		files[0] = "";
		files[1] = "";
		files[2] = "";
		
		// CONVERT THE "Script" ARGUMENT FORMAT
		Element scriptElement = (Element)arguments.item(1);
		Element scriptInElement = (Element)scriptElement.getFirstChild();
		Text scriptData = (Text)scriptInElement.getFirstChild();
		if (scriptInElement.getChildNodes().getLength() != 1)
		{
			report.append("Call: ThinClientSetScript\nProblem : The 'Script' argument was too complex to convert. This will have to done manually");
		}
		else
		{
			files = parseScript(scriptData.getNodeValue());
		}
		scriptData.setNodeValue(files[1]);		
		
		// Create "Executable" DATA ELEMENT
		Element exeElement = document.createElement("data");
		Element exeInElement = document.createElement("in");
		Text exeData = document.createTextNode(files[0]);
		exeInElement.appendChild(exeData);
		exeElement.appendChild(exeInElement);

		// INSERT "Executable" DATA ELEMENT AS THE 2ND CHILD
		call.insertBefore(exeElement, arguments.item(1));

		// CREATE "Initialization File" DATA ELEMENT
		Element iniElement = document.createElement("data");
		Element iniInElement = document.createElement("in");
		Text iniData = document.createTextNode(files[2]);
		iniInElement.appendChild(iniData);
		iniElement.appendChild(iniInElement);

		// ADD "Initialization File" DATA ELEMENT
		call.appendChild(iniElement);
		
		// CREATE "Generalization Files" DATA ELEMENT
		Element genElement = document.createElement("data");
		Element genInElement = document.createElement("in");
		Text genData = document.createTextNode("");
		genInElement.appendChild(genData);
		genElement.appendChild(genInElement);

		// ADD "Generalization Files" DATA ELEMENT
		call.appendChild(genElement);

		// CREATE "Unmodified" DATA ELEMENT
		Element unmodifiedElement = document.createElement("data");
		Element unmodifiedInElement = document.createElement("in");
		Text unmodifiedData = document.createTextNode("0");
		unmodifiedInElement.appendChild(unmodifiedData);
		unmodifiedElement.appendChild(unmodifiedInElement);

		// ADD "Unmodified" DATA ELEMENT
		call.appendChild(unmodifiedElement);
	}

	void convertStart(Element call)
	{
		call.setAttribute("procedure", "ThinClientStart");
	}

	void convertFinish(Element call)
	{
		call.setAttribute("procedure", "ThinClientFinish");
	}

	void convertInitialize(Element call)
	{
		call.setAttribute("procedure", "ThinClientInitialize");
	}
	
	void convertBeginLoop(Element call)
	{
		call.setAttribute("procedure", "ThinClientBeginLoop");
	}
	
	void convertEndLoop(Element call)
	{
		call.setAttribute("procedure", "ThinClientEndLoop");
	}
	
	void convertStopLoop(Element call)
	{
		call.setAttribute("procedure", "ThinClientStopLoop");
	}
	
	void convertRendezvous(Element call)
	{
		call.setAttribute("procedure", "ThinClientRendezvous");
	}
	
	void convertSendString(Element call)
	{
		call.setAttribute("procedure", "ThinClientSendString");
	}
	
	void convertCleanup(Element call)
	{
		call.setAttribute("procedure", "ThinClientCleanup");
	}
	
	String [] parseScript(String script)
	{
		String [] files = new String[3];
		files[0] = ""; // execute file
		files[1] = ""; // script file
		files[2] = ""; // initialize file
		
		// CHOP OFF ANY SPACES AT THE ENDS
		script = script.trim();

		// CHOP OFF THE ANY QUOTES AT THE ENDS
		int startIndex = 0;
		int endIndex = script.length() - 1;
		while (script.charAt(startIndex) == QUOTE) startIndex++;
		while (script.charAt(endIndex) == QUOTE) endIndex--;
		script = script.substring(startIndex, endIndex + 1);

		// SPLIT INTO INI AND EXE
		String ini = script;
		String exe = "";
		int executeIndex = script.indexOf("execute:");
		if (executeIndex != -1)
		{
			ini = script.substring(0, executeIndex);
			exe = script.substring(executeIndex);
		}

		// CHOP IRRELEVANT STUFF OFF THE ENDS AND CONVERT DOUBLE BACKSLASHES OF INI AND THE INITIALIZATION FILE IS DONE
		files[2] = truncate(ini, "initialize:");	

		// SPLIT THE EXE INTO EXE AND SCRIPT USING THE COLONS TO FIND THE SPLITTING SPACE
		int firstColonIndex = exe.indexOf(":");
		int secondColonIndex = exe.lastIndexOf(":");
		if (firstColonIndex != -1 && secondColonIndex != -1)
		{
			// WE'LL NOW WORK BACKWARDS FROM THE 2ND COLON to FIND THE INDEX OF THE SPLITTING SPACE
			int spaceIndex = secondColonIndex;
			while (exe.charAt(spaceIndex) != SPACE) spaceIndex--;

			String scr = exe.substring(spaceIndex);
			exe = exe.substring(0, spaceIndex);			
						
			files[0] = truncate(exe, "execute:");
			files[1] = truncate(scr, "wibble");						
			
		}
		else
		{
			files[0] = truncate(exe, "execute:");
		}
		
		return files;			
	}
	
	String truncate(String s, String special)
	{
		System.out.println("truncate (" + s + ", " + special + ")");

		boolean finished = false;
		int end = s.length() - 1;
		while (!finished)
		{
			if (s.startsWith(special)) s = s.substring(special.length());
			else if (s.startsWith(" ")) s = s.substring(1);
			else if (s.charAt(0) == 92 && s.charAt(1) == 34) s = s.substring(2);
			else if (s.charAt(end) == 'n' && s.charAt(end-1) == 92) s = s.substring(0, end-1);
			else if (s.charAt(end) == 'r' && s.charAt(end-1) == 92) s = s.substring(0, end-1);
			else if (s.charAt(end) == 34 && s.charAt(end-1) == 92) s = s.substring(0, end-1);
			else finished = true;
			
			end = s.length() - 1;
		}
		
		StringBuffer sb = new StringBuffer();
		
		finished = false;
		int index = 0;
		while (!finished)
		{
			index = s.indexOf("\\");
			if(index != -1)
			{
				sb.append(s.substring(0, index + 1));
				s = s.substring(index + 1);
			}
			else
			{
				sb.append(s);
				finished = true;
			}
		}
		
		System.out.println("returns - " + sb.toString());
		return sb.toString();		
	}
}
