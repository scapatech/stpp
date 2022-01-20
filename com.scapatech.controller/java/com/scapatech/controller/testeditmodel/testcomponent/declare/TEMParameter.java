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

public class TEMParameter extends TEMTestComponentElement
{
	String name = "";
	boolean variable = false;
	String type = "string";
	int length;
	
	ArrayList children = new ArrayList();
	
	public TEMParameter(TEMElement parent, String name) throws TEMInvalidTestException
	{
		super(parent);
		setName(name);
		children.add(new TEMSampled(this, ""));
	}
	
	public TEMParameter(TEMElement parent, String name, String type, String value) throws TEMInvalidTestException
	{
		super(parent);
		setName(name);
		setType(type);
		children.add(new TEMSampled(this, value));
	}
	
	public TEMParameter(TEMElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		super(parent);
		setDomElement(element);
	}
	
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		setName(element.getAttribute("name"));
		setVariable(getDomBooleanAttribute(element, "variable", variable));
		setType(element.getAttribute("type"));
		if (getConnector().areTypesEquivalent("string", type))
			setLength(getDomNumericAttribute(element, "length", length));
		
		NodeList sampledNodes = element.getElementsByTagName("sampled");
		if (sampledNodes.getLength() > 0)
			children.add(new TEMSampled(this, (Element)sampledNodes.item(0)));
		else
			children.add(new TEMSampled(this, ""));

		NodeList variantNodes = element.getElementsByTagName("variant");
		int variantsCount = variantNodes.getLength();	// NB - NodeList.getLength() is not inexpensive (don't use it in loop controls)
		
		for (int i=0; i<variantsCount; i++)
			children.add(new TEMVariant(this, (Element)variantNodes.item(i)));
		
		resetVariantIndices(1);
	}
	
	public Element getDomElement(Document document) throws DocumentHelperException
	{		
		Element element = document.createElement(getDomNodeName());
		
		element.setAttribute("name", name);
		element.setAttribute("variable", variable ? "yes" : "no");
		element.setAttribute("type", type);
		try
		{
			if (getConnector().areTypesEquivalent("string", type) && length > 0)
				element.setAttribute("length", "" + length);
		}
		catch (TEMInvalidTestException e){}
		
		if (getGroup() != null)
			element.setAttribute("group", getGroup().getName());
		
		element.appendChild(((TEMSampled)children.get(0)).getDomElement(document));

		for (int i=1; i<children.size(); i++)
		{
			element.appendChild(((TEMVariant)children.get(i)).getDomElement(document));
		}
		
		return element;
	}
	
	public String getDomNodeName()
	{
		return DOM_PARAMETER_NAME;
	}	

	public boolean hasChildren()
	{
		return true;
	}
	
	public Object [] getChildren()
	{
		return children.toArray();
	}
	
	public String getName()
	{
		return name;
	}
	
	public int getSampledIntent()
	{
		return ((TEMSampled)children.get(0)).getIntent();
	}
	
	public String getType()
	{
		return type;
	}

	public boolean getVariable()
	{
		return variable;
	}
	
	public int getLength()
	{
		return length;
	}
	
	public void setName(String name) throws TEMInvalidTestException
	{
		validateProperty("Name", name, true);
		
		if (getDeclare().isParameterNameUsed(name, this))
			throw new TEMInvalidTestException(getNameUsedMessage(name));
		
		this.name = name;
	}
	
	public void setSampledIntent(int intent) throws TEMInvalidTestException
	{
		((TEMSampled)children.get(0)).setIntent(intent);
	}

	public void setType(String type) throws TEMInvalidTestException
	{
		type = type.trim();
		
		if (type.equals(""))
			throw new TEMInvalidTestException("Parameter Type cannot be empty");
		
		if (!getConnector().isValidDataType(type))
			throw new TEMInvalidTestException("Parameter Type '" + type + "' is not valid for a " + getUsecase().getApplicationName() + " TestComponent");
		
		if (getExecute() != null)
			if (!getExecute().isValidDataTypeChange(this, type))
				throw new TEMInvalidTestException("Parameter Type conflicts with data types of existing API call arguments, in the Execute Section, which reference this Parameter");
		
		this.type = type;
	}

	public void setVariable(boolean variable)
	{
		this.variable = variable;
	}
	
	public void setLength(int length)
	{
		this.length = length;
	}
	
	public TEMGroup getGroup()
	{
		if (parent instanceof TEMGroup) return (TEMGroup)parent;
		return null;
	}
	
	public void setGroup(TEMGroup group) throws TEMInvalidTestException
	{
		if (parent instanceof TEMGroup)
		{
			if (group != null)
				if (group == (TEMGroup)parent) return;
			
			((TEMGroup)parent).removeChildButLeaveDANGLINGParameterReferences(this);
		}
		else if (parent instanceof TEMDeclareSection)
		{
			if (group == null) return;
			getDeclare().removeChildButLeaveDANGLINGParameterReferences(this);
		}
		
		if (group == null)
		{
			getDeclare().addParameter(this);
			parent = getDeclare();
		}
		else
		{
			group.addParameter(this);
			parent = group;
		}
	}
	
	public ArrayList getVariants()
	{
		return children;
	}
	
	public void setVariant(int index, String value) throws TEMInvalidTestException
	{
		if (value == null) value = "";
		
		//if (value.equals("")) throw new InvalidTaskException("Variant Value cannot be empty");
		
		if (index == 0)
		{
			((TEMSampled)children.get(index)).setValue(value);
		}
		else if (index < children.size())
		{
			((TEMVariant)children.get(index)).setValue(value);
		}
		else
		{
			int oldSize = children.size();
			for (int i=children.size(); i<index; i++)
			{
				children.add(new TEMVariant(this, ""));
			}
			children.add(new TEMVariant(this, value));
			
			resetVariantIndices(oldSize);
		}
	}
	
	public void addVariant(TEMVariant variant)
	{
		children.add(variant);
		variant.setIndex(children.size() - 2);
	}
	
	public void addEmptyVariants(int count)
	{
		try
		{
			for (int i=0; i<count; i++)
				addVariant(new TEMVariant(this, ((TEMSampled)getVariants().get(0)).getValue()));
		}
		catch (TEMInvalidTestException e){e.printStackTrace();}
	}
	
	public void insertEmptyVariant(int index)
	{
		try
		{
			if (index < getVariants().size())
				insertChild(new TEMVariant(this, ((TEMSampled)getVariants().get(0)).getValue()), (TEMParameterChild)getVariants().get(index));
			else
				addEmptyVariants((index - getVariants().size()) + 1);
		}
		catch (TEMInvalidTestException e){e.printStackTrace();}
	}
	
	public void insertChild(TEMParameterChild newChild, TEMParameterChild beforeChild)
	{
		children.add(children.indexOf(beforeChild), newChild);
		resetVariantIndices(children.indexOf(newChild));
	}
	
	public void resetVariantIndices(int startingIndex)
	{
		for (int i=startingIndex; i<children.size(); i++)
		{
			if (i != 0) ((TEMVariant)children.get(i)).setIndex(i-1);
		}
	}
	
	public String getLongestVariantValue()
	{
		String longest = ((TEMSampled)children.get(0)).getValue();
		for (int i=1; i<children.size(); i++)
		{
			if (((TEMVariant)children.get(i)).getValue().length() > longest.length())
			{
				longest = ((TEMVariant)children.get(i)).getValue();
			}
		}
		return longest;
	}
	
	public void removeChild(TEMElement child)
	{
		int index = children.indexOf(child);
		
		if (index != -1)
		{
			children.remove(child);
			resetVariantIndices(index);
		}
	}
	
	public void clearVariants()
	{
		TEMSampled sampled = (TEMSampled)children.get(0);
		children.clear();
		children.add(sampled);
	}
	
	public void paste(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		if (element.getNodeName().equals(DOM_VARIANT_NAME))
		{
			addVariant(new TEMVariant(this, element));
		}
		else if (element.getNodeName().equals(DOM_PARAMETER_NAME))
		{
			if (parent instanceof TEMGroup)
			{
				element.setAttribute("name", getDeclare().getUniqueParameterName(element.getAttribute("name")));
				((TEMGroup)getParent()).insertParameter(new TEMParameter((TEMTestComponentElement)parent, element), this);
			}
			else if (parent instanceof TEMDeclareSection)
			{
				element.setAttribute("name", getDeclare().getUniqueParameterName(element.getAttribute("name")));
				((TEMDeclareSection)getParent()).insertParameter(new TEMParameter((TEMTestComponentElement)parent, element), this);
			}
		}
		else
			throw new TEMInvalidTestException(getInvalidContainmentMessage(element));			
	}
	
	public boolean canpaste()
	{
		return true;
	}
	
	public void search(TEMSearcher searcher) throws TEMInvalidTestException
	{
		Object [] searchArray = new Object[1 + children.size()];
		
		searchArray[0] = new TEMSearchProperty(this, "name", getName()); 

		for (int i=0; i<children.size(); i++)
		{
			searchArray[i + 1] = children.get(i);
		}
		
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
	
	public void getUniqueValues(ArrayList uniqueValues)
	{
		if (getGroup() == null)
		{
			if (!uniqueValues.contains(((TEMSampled)children.get(0)).getValue()))
			{
				uniqueValues.add(((TEMSampled)children.get(0)).getValue());
			}
		}
		else
		{
			switch (getGroup().getPicker())
			{
				case TEMGroup.NONE:
					if (!uniqueValues.contains(((TEMParameterChild)children.get(children.size()>1?1:0)).getValue()))
					{
						uniqueValues.add(((TEMParameterChild)children.get(children.size()>1?1:0)).getValue());
					}
					break;
				case TEMGroup.FIXED:
					if (!uniqueValues.contains(((TEMVariant)children.get(getGroup().getPickerValue())).getValue()))
					{
						uniqueValues.add(((TEMVariant)children.get(getGroup().getPickerValue())).getValue());
					}
					break;
				case TEMGroup.INDEX:
				case TEMGroup.UNIFORM:
				case TEMGroup.TASK_SEQ:
				case TEMGroup.TEST_SEQ:
					for (int i=1; i<children.size(); i++)
					{
						((TEMVariant)children.get(i)).getUniqueValues(uniqueValues);
					}
					break;
			}
		}
	}
	
	public boolean isVariedAtRuntime()
	{
		if (getGroup() == null)
			return false;
		else if (getGroup().getPicker() == TEMGroup.NONE)
			return false;
		//else if (getGroup().getPicker() == Group.FIXED)
		//	return false;
		else if (getVariants().size() < 2)
			return false;
		else
			return true;
	}
}
