package com.scapatech.controller.testeditmodel.testcomponent.declare;

import java.util.ArrayList;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearchProperty;
import com.scapatech.controller.testeditmodel.search.TEMSearcher;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMGroup extends TEMTestComponentElement
{
	public static final int NONE 		= 0;
	public static final int FIXED 		= 1;
	public static final int INDEX 		= 2;
	public static final int UNIFORM 	= 3;
	public static final int TASK_SEQ 	= 4;
	public static final int TEST_SEQ 	= 5;
	
	public static final String [] pickerNames = new String[]{"none", "fixed", "index", "uniform", "task_sequential", "test_sequential"};
	
	String name = "";
	int picker = NONE;
	boolean pickerWraps = false;
	int pickerValue = 0;
	
	ArrayList parameters = new ArrayList();
	
	public TEMGroup(TEMElement parent, String name) throws TEMInvalidTestException
	{
		super(parent);
		setName(name);
	}
	
	public TEMGroup(TEMElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		super(parent);
		setDomElement(element);
	}
	
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		setName(element.getAttribute("name"));
		
		NodeList pickerElements = element.getElementsByTagName("picker");
		int pickersCount = pickerElements.getLength();
		
		if (pickersCount > 0)
		{
			NodeList possiblePickerElements = pickerElements.item(0).getChildNodes();
			int possiblePickersCount = possiblePickerElements.getLength();
			for (int i=0; i<possiblePickersCount; i++)
			{
				String possibleNodeName = possiblePickerElements.item(i).getNodeName();
				
				for (int j=0; j<pickerNames.length; j++)
				{
					if (possibleNodeName.equals(pickerNames[j]))
					{
						setPicker(j);
						
						switch (picker)
						{
							case NONE:
								break;
							case FIXED:
								setPickerValue(getDomNumericAttribute((Element)possiblePickerElements.item(i), "value", pickerValue));
								break;
							case INDEX:
							case TASK_SEQ:
							case TEST_SEQ:
								setPickerWraps(getDomBooleanAttribute((Element)possiblePickerElements.item(i), "wraps", false));
								break;
						}
						
						break;
					}
				}
			}
		}
	}
	
	public Element getDomElement(Document document) throws DocumentHelperException
	{
		Element element = document.createElement(getDomNodeName());
		
		element.setAttribute("name", name);
		
		Element mainPickerElement = document.createElement("picker");
		Element pickerElement = null;
		
		if (picker != NONE)
		{
			pickerElement = document.createElement(pickerNames[picker]);

			switch (picker)
			{
				case FIXED:
					pickerElement.setAttribute("value", (new Integer(pickerValue)).toString());
					break;
		
				case INDEX:
				case TASK_SEQ:
				case TEST_SEQ:
					pickerElement.setAttribute("wraps", pickerWraps ? "yes" : "no");
					break;
			}
		}
		
		if (pickerElement != null)
		{
			mainPickerElement.appendChild(pickerElement);
			element.appendChild(mainPickerElement);
		}
		
		return element;
	}
	
	public String getDomNodeName()
	{
		return DOM_GROUP_NAME;
	}
	
	public String getName()
	{
		return name;
	}
	
	public int getPicker()
	{
		return picker;
	}

	public boolean getPickerWraps()
	{
		return pickerWraps;
	}

	public int getPickerValue()
	{
		return pickerValue;
	}

	public void setName(String name) throws TEMInvalidTestException
	{
		validateProperty("Name", name);
		//TODO Group name validation is not looking for valid sea tokens - in order to let the Remedy connector through
		//if (!Utilities.isValidSeaToken(name)) throw new InvalidTestSuiteException("Group name '" + name + "' is not a valid token.\nOnly alphanumeric, underscore, and dash characters allowed");
		//if (getDeclare().isGroupNameUsed(name, this)) throw new InvalidTestSuiteException(TestEditorPlugin.getString("GROUP_INVL_TEST_EXCP_GROUP_NAME")+" "+ name + TestEditorPlugin.getString("GENERIC_INVL_TEST_EXCP_ALREADY_USED"));
		if (getDeclare().isGroupNameUsed(name, this))
			throw new TEMInvalidTestException(getNameUsedMessage(name));
		
		this.name = name;
	}
	
	public void setPicker(int picker) throws TEMInvalidTestException
	{
		if (picker < 0 || picker >= pickerNames.length)
			throw new TEMInvalidTestException("Invalid Picker value");		
		
		this.picker = picker;
	}
	
	public void setPickerWraps(boolean pickerWraps)
	{
		this.pickerWraps = pickerWraps;
	}

	public void setPickerValue(int pickerValue) throws TEMInvalidTestException
	{
		if (pickerValue < 0)
			throw new TEMInvalidTestException("Picker value cannot be negative");
		
		this.pickerValue = pickerValue;
	}

	public void addParameter(TEMParameter parameter)
	{
		parameters.add(parameter);
	}
	
	public void insertParameter(TEMParameter newParameter, TEMParameter beforeParameter)
	{
		parameters.add(parameters.indexOf(beforeParameter), newParameter);
	}
	
	public ArrayList getParameters()
	{
		return parameters;
	}
	
	public boolean hasChildren()
	{
		return (parameters.size() > 0);
	}
	
	public Object [] getChildren()
	{
		return parameters.toArray();
	}
	
	public TEMParameter getParameter(String name)
	{
		if (name == null) return null;
		
		for (int i=0; i<parameters.size(); i++)
			if (((TEMParameter)parameters.get(i)).getName().equals(name))
				return (TEMParameter)parameters.get(i);
		
		return null;
	}
	
	public TEMParameter getParameter(String type, String value)
	{
		if (name == null) return null;
		
		for (int i=0; i<parameters.size(); i++)
		{
			TEMParameter parameter = (TEMParameter)parameters.get(i); 
			if (parameter.getType().equals(type) && ((TEMSampled)parameter.getVariants().get(0)).getValue().equals(value))
				return parameter;
		}
		
		return null;
	}
	
	public String describePicker()
	{
		StringBuffer description = new StringBuffer("Picker: " + pickerNames[getPicker()]);
		
		switch (picker)
		{
			case NONE:
				break;
			case FIXED:
				description.append(", value: " + getPickerValue());
				break;
			case INDEX:
			case TASK_SEQ:
			case TEST_SEQ:
				description.append(", wraps: " + getPickerWraps());
				break;
		}

		return description.toString();
	}
	
	
	public void removeChildButLeaveDANGLINGParameterReferences(TEMElement child)
	{
		parameters.remove(child);
	}
	
	public void removeChild(TEMElement child)
	{
		try
		{
			getExecute().removeParameterReferences((TEMParameter)child);
		}
		catch (TEMInvalidTestException e){}
		
		parameters.remove(child);
	}
	
	public boolean canpaste()
	{
		return true;
	}	
	
	public void paste(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		if (element.getNodeName().equals(DOM_GROUP_NAME))
		{
			element.setAttribute("name", getDeclare().getUniqueGroupName(element.getAttribute("name")));
			getDeclare().insertGroup(new TEMGroup(this.getParent(), element), this);				
		}
		else if (element.getNodeName().equals(DOM_PARAMETER_NAME))
		{
			element.setAttribute("name", getDeclare().getUniqueParameterName(element.getAttribute("name")));
			addParameter(new TEMParameter(this, element));
		}
		else
			throw new TEMInvalidTestException(getInvalidContainmentMessage(element));
	}
	
	public void paste(Element element, ArrayList children) throws DocumentHelperException, TEMInvalidTestException
	{
		if (element.getNodeName().equals(DOM_GROUP_NAME))
		{
			element.setAttribute("name", getDeclare().getUniqueGroupName(element.getAttribute("name")));
			TEMGroup g = new TEMGroup(this.getParent(), element);
			getDeclare().insertGroup(g,this);

			for (int i=0; i<children.size(); i++)
			{
				TEMParameter p = (TEMParameter) (children.get(i));
				
				Element e = p.getDomElement();
				e.setAttribute("name", getDeclare().getUniqueParameterName(e.getAttribute("name")));
				g.addParameter(new TEMParameter(g, e));
			}
		}
		else if (element.getNodeName().equals(DOM_PARAMETER_NAME))
		{
			element.setAttribute("name", getDeclare().getUniqueGroupName(element.getAttribute("name")));
			this.addParameter(new TEMParameter(this, element));
		}
		else
			throw new TEMInvalidTestException(getInvalidContainmentMessage(element));
	}
	
	public void search(TEMSearcher searcher) throws TEMInvalidTestException
	{
		Object [] searchArray = new Object[1 + parameters.size()];
		
		searchArray[0] = new TEMSearchProperty(this, "name", getName()); 

		for (int i=0; i<parameters.size(); i++)
			searchArray[i + 1] = parameters.get(i);
		
		searcher.search(searchArray);
	}
	
	public void replace(TEMSearcher searcher, int startIndex, int endIndex) throws TEMInvalidTestException
	{
		try
		{
			this.name = this.name.substring(0,startIndex) + searcher.getReplacement() + this.name.substring(endIndex);
			
			searcher.startingElement = this;
		}
		catch (Exception e)
		{
			throw new TEMInvalidTestException(getReplaceFailMessage(startIndex, endIndex, e));
		}
	}
}
