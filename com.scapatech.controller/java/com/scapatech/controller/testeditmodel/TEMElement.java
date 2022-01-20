package com.scapatech.controller.testeditmodel;

import java.util.ArrayList;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.Text;

import com.scapatech.controller.testeditmodel.search.TEMSearcher;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;

public abstract class TEMElement
{
	public static final String NONENESS = "<none>";
	public static final String NO_MORE_VARIANTS = "<no more variants>";

	protected static final String UNIQUENESS_PREFIX = "Copy_of_";
	protected static final String AUTOCREATED = "AutoCreated";
	
	boolean lastSelected;
	
	protected TEMElement parent;
	protected TEMElement presentationParent;
	
	protected String uniqueName;
	
	public TEMElement()
	{
		super();
	}
	
	public TEMElement(TEMElement parent)
	{
		this.parent = parent;
	}
	
	public TEMElement getParent()
	{
		return parent;
	}
	
	public void setParent(TEMElement parent)
	{
		this.parent = parent;
	}
	
	public TEMElement getPresentationParent()
	{
		return presentationParent == null ? getParent() : presentationParent;
	}
	
	public void setPresentationParent(TEMElement parent)
	{
		presentationParent = parent;
	}
	
	public void setLastSelected(boolean lastSelected, boolean recursive)
	{
		this.lastSelected = lastSelected;
		
		if (recursive)
		{
			Object [] children = getChildren();
			
			for (int i=0; i<children.length; i++)
			{
				try
				{
					((TEMElement)children[i]).setLastSelected(lastSelected, recursive);
				}
				catch (Exception e) {}
			}
		}
	}
	
	public TEMElement getLastSelected(int hashcode)
	{
		TEMElement element = null;
		
		if  (hashCode() == hashcode)
		{
			element = this;
		}
		else
		{
			Object [] children = getChildren();
			
			for (int i=0; i<children.length; i++)
			{
				try
				{
					element = ((TEMElement)children[i]).getLastSelected(hashcode);
					
					if (element != null)
						break;
				}
				catch (Exception e) {}
			}
		}
		return element;
	}
	
	public boolean hasChildren()
	{
		return false;
	}
	
	public Object [] getChildren()
	{
		return new Object[0];
	}
	
	public TEMElement getRoot()
	{
		if (parent == null) return this;
		return parent.getRoot();
	}
	
	public String getUniqueID()
	{
		StringBuffer modelPath = new StringBuffer();
		
		getUniquePath(modelPath);
		
		return modelPath.toString();
	}
	
	private void getUniquePath(StringBuffer path)
	{
		path.insert(0, getUniqueName() + (path.length() > 0 ? "_" : ""));
		
		if (parent != null)
			parent.getUniquePath(path);
	}
	
	protected String getUniqueName()
	{
		return uniqueName == null ? getDomNodeName() : uniqueName;
	}
	
	public void setUniqueName(String uniqueName)
	{
		this.uniqueName = uniqueName;
	}

	public abstract void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException;
	
	public abstract Element getDomElement(Document document) throws DocumentHelperException;
	
	public Element getDomElement() throws DocumentHelperException
	{
		Document document = (new DocumentHelper()).blankDocumentNoDTD(getDomNodeName());
		Element element = getDomElement(document);
		document.replaceChild(element, document.getDocumentElement());
		
		return element;
	}
	
	public abstract String getDomNodeName();
	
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

	public void cut(){}
	
	public void copy(){}
	
	// Normal Paste
	public void paste(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		throw new TEMInvalidTestException(getPasteFailMessage(element));
	}
	
	// End-of-SSTimer paste
	public void pasteAdd(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		throw new TEMInvalidTestException(getPasteFailMessage(element));
	}
	
	// To paste a node and it's children nodes...
	public void paste(Element element, ArrayList children) throws DocumentHelperException, TEMInvalidTestException
	{
		throw new TEMInvalidTestException(getPasteFailMessage(element));
	}
	
	// Macro Paste
	public void paste(Element element,String name,String description) throws DocumentHelperException, TEMInvalidTestException
	{
		throw new TEMInvalidTestException(getPasteFailMessage(element));
	}
		
	// Usecase Paste	
	public void paste_usecase(Element element,String name, String descriptions) throws DocumentHelperException, TEMInvalidTestException
	{
		throw new TEMInvalidTestException(getPasteFailMessage(element));
	}
	
	public abstract void search(TEMSearcher searcher) throws TEMInvalidTestException;
	
	public boolean canpaste()
	{
		return false;
	}
		
	public void duplicateChild(TEMElement child){}
	
	public void removeChild(TEMElement child){}
	
	public TEMElement getPostDeletionSelected(TEMElement deleted)
	{
		Object [] children = getChildren();
		if (children.length == 1) return this;
		
		int selected = -1;
		for (int i=0; i<children.length; i++)
		{
			if (children[i] == deleted)
			{
				selected = i;
				break;
			}
		}
		if (selected == -1) return this;
		
		if (selected == children.length - 1) return (TEMElement)children[selected - 1];
		return (TEMElement)children[selected + 1];
	}
	
	public String removeUniqueness(String name)
	{
		int nameStartIndex = name.lastIndexOf(UNIQUENESS_PREFIX);
		
		if (nameStartIndex != -1)
			nameStartIndex += UNIQUENESS_PREFIX.length();
		else
			nameStartIndex = 0;
		
		return name.substring(nameStartIndex);
	}
	
	protected String getPasteFailMessage(Element element)
	{
		return "Unable to paste " + element.getNodeName() + " element here";
	}
	
	protected String getInvalidContainmentMessage(Element element)
	{
		return getClass().getSimpleName() + " cannot contain " + element.getNodeName() + " element"; 
	}
	
	protected String getElementNotFoundMessage(String elementName)
	{
		return "No " + elementName + " element found";
	}
	
	protected String getReplaceFailMessage(int startIndex, int endIndex, Exception e)
	{
		return getClass().getSimpleName() + " - Cannot replace from " + startIndex + " to " + endIndex + "\n" + e.getClass().getName() + "\n" + e.getMessage();
	}
	
	protected void validateProperty(String desc, String value) throws TEMInvalidTestException
	{
		validateProperty(desc, value, false);
	}
	
	protected void validateProperty(String desc, String value, boolean validateForSea) throws TEMInvalidTestException
	{
		if (value == null)
			throw new TEMInvalidTestException(getClass().getSimpleName() + " " + desc + " cannot be null");
		else if (value.equals(""))
			throw new TEMInvalidTestException(getClass().getSimpleName() + " " + desc + " cannot be empty");
		else if (validateForSea && !Utilities.isValidSeaToken(value))
			throw new TEMInvalidTestException(getClass().getSimpleName() + " " + desc + " '" + value + "' is not a valid token.\nOnly alphanumeric, underscore, and hyphen characters are allowed");
	}
	
	protected String getNameUsedMessage(String name)
	{
		return getClass().getSimpleName() + " name '" + name + "' is already used.";
	}
}
