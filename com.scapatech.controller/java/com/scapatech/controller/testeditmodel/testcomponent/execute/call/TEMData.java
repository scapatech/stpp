package com.scapatech.controller.testeditmodel.testcomponent.execute.call;

import java.util.ArrayList;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearcher;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMData extends TEMTestComponentElement
{
	public static final String DEFAULT_DATA_DESCRIPTION = "extra_arg";
	
	public static final int IN = 0;
	public static final int OUT = 1;
	public static final int INOUT = 2;
	
	public static final String [] intentPresentations = new String[]{"In", "Out", "In/Out"};
	public static final String [] intentDescriptions = new String[]{"in", "out", "inout"};
	
	String name			= "";
	String type			= "";
	String argument		= "";
	String description	= DEFAULT_DATA_DESCRIPTION;
	
	String typeApp			= "";	
	int	intentApp			= IN;
	String nameApp			= "";
	boolean isPasswordApp	= false;
	
	TEMIn in;
	TEMOut out;
	
	boolean isExtra = true;
	
	int presentationIntentApp = intentApp;
	
	public TEMData(TEMElement parent)
	{
		super(parent);
		type = "string";
		in = new TEMIn(this);
	}
	
	public TEMData(TEMElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		super(parent);
		setDomElement(element);
	}
	
	public TEMData(TEMElement parent, String typeApp, String intentApp, String description, String presentationIntentApp, String nameApp, String isPasswordApp)
	{
		super(parent);
		
		isExtra = false;

		this.typeApp = typeApp;
		this.intentApp = getIntentCode(intentApp);
		this.presentationIntentApp = getIntentCode(presentationIntentApp);
		this.nameApp = nameApp;
		this.isPasswordApp = isPasswordApp.equalsIgnoreCase("yes") || isPasswordApp.equalsIgnoreCase("true");
		
		switch (this.intentApp)
		{
			case IN:
				in = new TEMIn(this, this.presentationIntentApp, this.isPasswordApp);
				break;
			case OUT:
				out = new TEMOut(this);
				break;
			case INOUT:
				in = new TEMIn(this);
				out = new TEMOut(this);
				break;
		}
		
		this.description = description;
	}

	public TEMData(TEMElement parent, Element element, String typeApp, String intentApp, String description, String presentationIntentApp, String nameApp, String isPasswordApp) throws DocumentHelperException, TEMInvalidTestException
	{
		this(parent, typeApp, intentApp, description, presentationIntentApp, nameApp, isPasswordApp);
		setDomElement(element);
	}
	
	public void refreshFromConnector(String typeApp, String intentApp, String description)
	{
		isExtra = (typeApp == null || intentApp == null);
	}
	
	public static int getIntentCode(String intent)
	{
		if (intent.equals(intentDescriptions[INOUT]))
			return INOUT;
		else if (intent.equals(intentDescriptions[OUT]))
			return OUT;
		else
			return IN;
	}
	
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		setName(element.getAttribute("name"));
		
		setType(element.getAttribute("type"));
		
		NodeList children = element.getChildNodes();
		int kidCount = children.getLength();
		
		for (int i=0; i<kidCount; i++)
		{
			if (isExtra && ((Element)children.item(i)).getNodeName().equals("describe"))
				description = getDomNodeValue((Element)children.item(i), description);

			if (((Element)children.item(i)).getNodeName().equals("in"))
				in = new TEMIn(this, (Element)children.item(i), presentationIntentApp);

			if (((Element)children.item(i)).getNodeName().equals("out"))
				out = new TEMOut(this, (Element)children.item(i));
		}
	}
	
	public Element getDomElement(Document document) throws DocumentHelperException
	{
		Element element = document.createElement(getDomNodeName());
		
		if (!name.equals(""))
			element.setAttribute("name", name);
		
		if (!type.equals(""))
			if (!type.equals(typeApp))
				element.setAttribute("type", type);
		
		if (isExtra && !description.equals("..."))
		{
			Element describe = document.createElement("describe");
		
			setDomNodeValue(describe, description);
			
			element.appendChild(describe);
		}
		
		if (in != null)
			element.appendChild(in.getDomElement(document));
		
		if (out != null)
			element.appendChild(out.getDomElement(document));
		
		return element;
	}
	
	public String getDomNodeName()
	{
		return DOM_DATA_NAME;
	}
	
	public String getIntentDescription()
	{
		if (in != null && out != null)
		{
			return getIntentDescription(INOUT);
		}
		else
		{
			if (in != null)
				return in.getDescription();
			else if (out != null)
				return out.getDescription();
			else
				return null;
		}
	}
	
	public static String getIntentDescription(int intentCode)
	{
		switch (intentCode)
		{
			case IN:
			case OUT:
			case INOUT:
				return intentPresentations[intentCode];
			default:
				return intentPresentations[IN];
		}
	}

	public boolean hasChildren()
	{
		if (in == null)
			return super.hasChildren();
		else
			return in.hasChildren();
	}
	
	public Object[] getChildren()
	{
		if (in == null)
			return super.getChildren();
		else
			return in.getChildren();
	}
	
	public TEMIn getIn()
	{
		return in;
	}
	
	public TEMOut getOut()
	{
		return out;
	}
	
	public String getName()
	{
		return name;
	}
	
	public String getNameApp()
	{
		return nameApp;
	}
	
	public String getDescription()
	{
		return description;
	}
	
	public void setDescription(String description)
	{
		this.description = description;
	}
	
	public String getType()
	{
		String tempType = type;
		
		if (tempType == null)
			tempType = typeApp;
		else if (tempType.equals(""))
			tempType = typeApp;
		
		if (tempType == null)
			tempType = NONENESS;
		else if (tempType.equals(""))
			tempType = NONENESS;
		
		return tempType;
	}
	
	public boolean isExtra()
	{
		return isExtra;
	}
	
	public boolean isPassword()
	{
		return this.isPasswordApp;
	}
	
	public void setName(String name)
	{
		if (name == null)
			name = "";
		
		this.name = name;
	}
	
	public void setType(String type) throws TEMInvalidTestException
	{
		if (isExtra)
		{
			if (type == null)
				type = "";
			else
			{
				if (type != "" && !getConnector().isValidDataType(type))
					throw new TEMInvalidTestException("Data Type '" + type + " is not valid for Application Connector '" + getConnector().getApplicationName() + "'");
				
				this.type = type;
				
				if (getParameter() != null)
					if (!getConnector().areTypesEquivalent(type, getParameter().getType()))
						setParameter(null);
			}
		}
	}
	
	public TEMParameter getParameter()
	{
		if (in != null)
			return in.getParameter();
		if (out != null)
			return out.getParameter();
		return null;
	}
	
	public void setParameter(TEMParameter parameter)
	{
		if (in != null)
			in.setParameter(parameter);
		if (out != null)
			out.setParameter(parameter);
	}
	
	public void fragment()
	{
		if (in != null)
			in.fragment();
	}
	
	public void addNewFragment()
	{
		if (in != null)
			in.addNewFragment();
	}
	
	public boolean isValidDataTypeChange(TEMParameter parameter, String type)
	{
		if (in != null)
			if (!in.isValidDataTypeChange(parameter, type))
				return false;

		if (out != null)
			if (!out.isValidDataTypeChange(parameter, type))
				return false;

		return true;
	}
	
	public void removeParameterReferences(TEMParameter parameter)
	{
		if (in != null)
			in.removeParameterReferences(parameter);
		
		if (out != null)
			out.removeParameterReferences(parameter);
	}
	
	public void copyParameters(TEMTestComponent testComponent) throws TEMInvalidTestException
	{
		if (in != null)
			in.copyParameters(testComponent);
		else if (out != null)
			out.copyParameters(testComponent);
	}
	
	
	public void search(TEMSearcher searcher) throws TEMInvalidTestException
	{
		if (!(in == null && out == null))
		{
			Object [] searchArray = new Object[(in != null && out != null) ? 2 : 1];
			
			if (in != null)
			{
				searchArray[0] = in;
				if (out != null)
					searchArray[1] = out;
			}
			else
				searchArray[0] = out;
			
			searcher.search(searchArray);
		}
	}
	
	public void equivalenceProcess(ArrayList types) throws TEMInvalidTestException
	{
		if (types.contains(getType()))
		{
			if (in != null)
			{
				in.equivalenceProcess(getType(), description);
				if (out != null)
					out.setParameter(in.getParameter());
			}
			else
				out.equivalenceProcess(getType(), description);
		}
	}
	
	public void getUniqueValues(String type, ArrayList uniqueValues)
	{
		if (type.equals(getType()))
			if (in != null)
				in.getUniqueValues(type, uniqueValues);
	}
	
	public void parameterise(String value) throws TEMInvalidTestException
	{
		if (in != null)
		{
			in.parameterise(value);
			if (out != null)
				out.setParameter(in.getParameter());
		}
		else
			out.parameterise(value);
	}
}