package com.scapatech.controller.testeditmodel.testcomponent.execute.call;

import java.util.ArrayList;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearchProperty;
import com.scapatech.controller.testeditmodel.search.TEMSearcher;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;
import com.scapatech.utils.document.DocumentHelperException;

public abstract class TEMIntent extends TEMTestComponentElement
{
	protected String type = "";
	protected TEMParameter parameter;
	protected String value = "";
	protected ArrayList stringFragments = new ArrayList();
		
	public TEMIntent(TEMElement parent)
	{
		super(parent);
	}
	
	public TEMIntent(TEMElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		super(parent);
		setDomElement(element);
	}
	
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		setType(element.getAttribute("type"));
		setParameter(getDeclare().getParameter(element.getAttribute("parameter")));
			
		NodeList stringNodes = element.getElementsByTagName("string");
		int stringNodesCount = stringNodes.getLength();
		
		if (stringNodesCount > 0)
		{
			for (int i=0; i<stringNodesCount; i++)
			{
				stringFragments.add(new TEMStringFragment(this, (Element)stringNodes.item(i), i));
			}
		}
		else
		{
			setValue(getDomNodeValue(element, value));
		}
	}
	
	public Element getDomElement(Document document) throws DocumentHelperException
	{
		Element element = document.createElement(getDomNodeName());
		
		if (!type.equals("")) element.setAttribute("type", type);
		
		if (parameter != null) element.setAttribute("parameter", parameter.getName());
		
		if(!(stringFragments.size() > 0))
		{
			element.appendChild(document.createTextNode(value));
		}
		else
		{
			for(int i=0; i<stringFragments.size(); i++)
			{
				element.appendChild(((TEMStringFragment)stringFragments.get(i)).getDomElement(document));
			}
		}
		
		return element;
	}
	
	public boolean hasChildren()
	{
		return stringFragments.size() > 0;
	}
		
	public Object [] getChildren()
	{
		return stringFragments.toArray();
	}
	
	public void removeChild(TEMElement element)
	{
		if (element instanceof TEMStringFragment)
		{
			int index = stringFragments.indexOf(element);
			
			if (index >= 0)
			{
				if (stringFragments.size() == 2)
				{
					fragment();
				}
				else
				{
					String removedValue = ((TEMStringFragment)element).getValue();
					
					try
					{
						removedValue = ((TEMStringFragment)element).getVariantValue(getTest().getDeclareNavigationIndex(getUsecase()));
					}
					catch (TEMInvalidTestException e){e.printStackTrace();}
					
					boolean removedIsLast = (index == stringFragments.size() - 1);
					
					boolean prepend = !removedIsLast;
					
					stringFragments.remove(index);

					while (index >= stringFragments.size())
						index--;

					TEMStringFragment remaining = (TEMStringFragment)stringFragments.get(index);
					
					if (remaining.getParameter() != null)
					{
						if (!removedIsLast)
						{
							index--;
							
							remaining = (TEMStringFragment)stringFragments.get(index);
							
							if (remaining.getParameter() != null)
								remaining = null;
							else
								prepend = false;
						}
					}
					
					if (remaining != null)
					{
						String remainingValue = remaining.getValue();
						String newValue = prepend ? (removedValue + remainingValue) : (remainingValue + removedValue);
						remaining.setValue(newValue);
					}
					
					reindex();
				}
			}
		}
	}
	
	public void insertChild(TEMStringFragment newChild, TEMStringFragment beforeChild)
	{
		stringFragments.add(stringFragments.indexOf(beforeChild), newChild);
		reindex();
	}
	
	public void reindex()
	{
		for (int i=0; i<stringFragments.size(); i++)
		{
			((TEMStringFragment)stringFragments.get(i)).setIndex(i);
		}
	}
	
	public ArrayList getStringFragments()
	{
		return stringFragments;
	}
	
	public TEMStringFragment getStringFragment(int index)
	{
		return (TEMStringFragment)getStringFragments().get(index);
	}

	public abstract String getDescription();
	
	public String getType()
	{
		if (type.equals(""))
		{
			return getData().getType();
		}
		return type;
	}

	public TEMParameter getParameter()
	{
		return parameter;
	}
	
	public String getValue()
	{
		return value;
	}
	
	public void setType(String type) throws TEMInvalidTestException
	{
		if (type == null)
			type = "";
		
		type = type.trim();
		
		if (type != "" && !getConnector().isValidDataType(type))
			throw new TEMInvalidTestException("Data Type '" + type + "is not valid for Application Connector '" + getConnector().getApplicationName() + "'");
		
		this.type = type;
	}
	
	public void setParameter(TEMParameter parameter)
	{
		this.parameter = parameter;
		
		if (this == getData().getIn())
		{
			if (getData().getOut() != null)
				if (getData().getOut().getParameter() != parameter)
					getData().getOut().setParameter(parameter);
		}
		else if (this == getData().getOut())
		{
			if (getData().getIn() != null)
				if (getData().getIn().getParameter() != parameter)
					getData().getIn().setParameter(parameter);
		}
	}
	
	public void setValue(String value)
	{
		if (value == null)
			value = "";
		this.value = value;
	}
	
	public String getVariantValue()
	{
		if (parameter == null)
			return getValue();
		else if (parameter.getVariants().size() > 1)
			return ((TEMParameterChild)parameter.getVariants().get(1)).getValue();
		else if (parameter.getVariants().size() > 0)
			return ((TEMParameterChild)parameter.getVariants().get(0)).getValue();
		else
			return null;
	}

	public String getVariantValue(int index)
	{
		if (parameter == null)
			return getValue();
		else
		{
			int effectiveIndex = parameter.getVariants().size() > 1 ? index + 1 : 0;

			if (effectiveIndex < parameter.getVariants().size())
				return ((TEMParameterChild)parameter.getVariants().get(effectiveIndex)).getValue();
			else
				return null;
		}
	}
	
	public void setVariantValue(int index, String value) throws TEMInvalidTestException
	{
		if (parameter == null)
		{
			setValue(value);
		}
		else
		{
			int effectiveIndex = parameter.getVariants().size() > 1 ? index + 1 : 0;
			
			if (effectiveIndex < parameter.getVariants().size())
				parameter.setVariant(effectiveIndex, value);
		}
	}
	
	public TEMData getData()
	{
		if (parent instanceof TEMData)
			return (TEMData)parent;
		else
			return ((TEMIntent)getParent()).getData();
	}
	
	public boolean isValidDataTypeChange(TEMParameter parameter, String type)
	{
		if (hasChildren())
		{
			for (int i=0; i<stringFragments.size(); i++)
				if (!((TEMIntent)stringFragments.get(i)).isValidDataTypeChange(parameter, type))
					return false;
		}
		else
		{
			if (parameter == this.parameter)
			{
				try
				{
					if (!getConnector().areTypesEquivalent(getType(), type))
						return false;
				}
				catch (TEMInvalidTestException e){}
			}
		}
		return true;
	}
	
	public void fragment()
	{
		if (hasChildren())
		{
			for (int i=0; i<stringFragments.size(); i++)
				value += ((TEMStringFragment)stringFragments.get(i)).getValue();
			
			stringFragments.clear();
		}
		else
		{
			TEMStringFragment firstFragment = new TEMStringFragment(this, value, 0);
			stringFragments.add(firstFragment);
			firstFragment.setParameter(getParameter());
			stringFragments.add(new TEMStringFragment(this, "", 1));
			setValue("");
			setParameter(null);
		}
	}
	
	public void addNewFragment()
	{
		stringFragments.add(new TEMStringFragment(this, "", stringFragments.size()));
	}

	public String getUnfragmentedValue()
	{
		if (!hasChildren())
			return getValue();
		else
		{
			StringBuffer value = new StringBuffer();
			for (int i=0; i<stringFragments.size(); i++)
				value.append(((TEMStringFragment)stringFragments.get(i)).getValue());

			return value.toString();
		}
	}
	
	public String getUnfragmentedVariantValue(int index)
	{
		if (!hasChildren())
			return getVariantValue(index);
		else
		{
			StringBuffer value = new StringBuffer();
			for (int i=0; i<stringFragments.size(); i++)
			{
				String fragVal = ((TEMStringFragment)stringFragments.get(i)).getVariantValue(index);
				
				value.append(fragVal == null ? NO_MORE_VARIANTS : fragVal);
			}
			return value.toString();
		}
	}

	public void removeParameterReferences(TEMParameter parameter)
	{
		if (this.parameter != null)
			if (this.parameter == parameter || parameter == null)
				this.parameter = null;
		
		if (hasChildren())
			for (int i=0; i<stringFragments.size(); i++)
				((TEMIntent)stringFragments.get(i)).removeParameterReferences(parameter);
	}
	
	public void copyParameters(TEMTestComponent usecase) throws TEMInvalidTestException
	{
		if (parameter != null)
		{
			TEMParameter p = usecase.getDeclare().getParameter(parameter.getName());
			
			if (p == null)
			{
				try
				{
					p = new TEMParameter(usecase.getDeclare(), parameter.getDomElement());
					usecase.getDeclare().addParameter(p);

					if (parameter.getGroup() != null)
					{
						TEMGroup g = usecase.getDeclare().getGroup(parameter.getGroup().getName());
						
						if (g == null)
						{
							g = new TEMGroup(usecase.getDeclare(), parameter.getGroup().getDomElement());
							usecase.getDeclare().addGroup(g);
						}
						
						p.setGroup(g);
					}
				}
				catch (DocumentHelperException e)
				{
					throw new TEMInvalidTestException(e.getMessage());
				}
			}
		}
		
		if (hasChildren())
			for (int i=0; i<stringFragments.size(); i++)
				((TEMIntent)stringFragments.get(i)).copyParameters(usecase);
	}

	public void search(TEMSearcher searcher) throws TEMInvalidTestException
	{
		if (hasChildren())
		{
			Object [] searchArray = new Object[stringFragments.size()];
			
			for (int i=0; i<stringFragments.size(); i++) searchArray[i] = stringFragments.get(i);
			
			searcher.search(searchArray);
		}
		else
		{
			if (parameter == null || parameter.getVariants().size() > getTest().getDeclareNavigationIndex(getUsecase()))
				searcher.search(new Object[]{constructSearchProperty()});
		}
	}
	
	public TEMSearchProperty constructSearchProperty() throws TEMInvalidTestException
	{
		return new TEMSearchProperty(this.getData(), (this == getData().getIn()) ? "value_in" : "value_out", getVariantValue(getTest().getDeclareNavigationIndex(getUsecase())));
	}
	
	public boolean equivalenceProcess(String type, String description) throws TEMInvalidTestException
	{
		boolean newlyCreatedParameter = false;
		if (parameter == null)
		{
			TEMParameter p = getDeclare().getParameter(type, value);
			
			if (p == null)
			{
				p = new TEMParameter(getDeclare(), getDeclare().getUniquelyIndexedParameterName("P_" + description), type, value);
				
				getDeclare().addParameter(p);
				
				newlyCreatedParameter = true;
			}
			
			setParameter(p);
		}
		
		return newlyCreatedParameter;
	}
	
	public void getUniqueValues(String type, ArrayList uniqueValues)
	{
		if (!hasChildren())
		{
			if (parameter == null)
			{
				if (!getValue().trim().equals(""))
				{
					if (!uniqueValues.contains(getValue().trim()))
					{
						uniqueValues.add(getValue().trim());
					}
				}
			}
			else
			{
				parameter.getUniqueValues(uniqueValues);
			}
		}
	}	
	
	public void replace(TEMSearcher searcher, int startIndex, int endIndex) throws TEMInvalidTestException
	{
		try
		{
			int declareNavigationIndex = getTest().getDeclareNavigationIndex(getUsecase());
			String value = getVariantValue(declareNavigationIndex);
			value = value.substring(0,startIndex) + searcher.getReplacement() + value.substring(endIndex);
			setVariantValue(declareNavigationIndex, value);
			
			//this.value = this.value.substring(0,startIndex) + searcher.getReplacement() + this.value.substring(endIndex);
			
			searcher.startingElement = this;
		}
		catch (Exception e)
		{
			throw new TEMInvalidTestException(this.getReplaceFailMessage(startIndex, endIndex, e));
		}
	}
	
	public void parameterise(TEMSearcher searcher, int startIndex, int endIndex) throws TEMInvalidTestException
	{
		if (!hasChildren())
		{
			if (!parameteriseWholeThing(searcher, startIndex, endIndex))
			{
				int splitIndex = (startIndex == 0) ? endIndex : startIndex;
				
				String [] fragmentValues = new String[] {this.value.substring(0, splitIndex), this.value.substring(splitIndex)};

				fragment();
				
				((TEMStringFragment)stringFragments.get(0)).setValue(fragmentValues[0]);
				((TEMStringFragment)stringFragments.get(1)).setValue(fragmentValues[1]);

				int fragmentIndex = (startIndex == 0) ? 0 : 1;
				
				endIndex = (startIndex == 0) ? fragmentValues[fragmentIndex].length() : endIndex - startIndex; 
			
				((TEMStringFragment)stringFragments.get(fragmentIndex)).parameterise(searcher, 0, endIndex);
			}
		}
	}
	
	protected boolean parameteriseWholeThing(TEMSearcher searcher, int startIndex, int endIndex) throws TEMInvalidTestException
	{
		if (startIndex == 0 && endIndex == this.value.length())
		{
			if (getParameter() == null)
			{
				boolean newParameterCreated = equivalenceProcess(getType(), AUTOCREATED);
				
				if (!searcher.declareModified)
					searcher.declareModified = newParameterCreated;
				
				searcher.startingElement = this;
			}
			return true;
		}
		return false;
	}
	
	public void parameterise(String value) throws TEMInvalidTestException
	{
		int index = getUnfragmentedValue().indexOf(value);
		
		if (index != -1)
		{
			if (hasChildren())
			{
				for (int i=0; i<stringFragments.size(); i++)
				{
					((TEMStringFragment)stringFragments.get(i)).parameterise(value);
				}
			}
			else
			{
				if (this.value.equals(value))
				{
					//equivalenceProcess("string", "AutoCreated");
					equivalenceProcess("string", AUTOCREATED);
				}
				else
				{
					String [] fragmentValues = splitString(this.value, value);
					
					fragment();
					
					((TEMStringFragment)stringFragments.get(0)).setValue(fragmentValues[0]);
					((TEMStringFragment)stringFragments.get(1)).setValue(fragmentValues[1]);

					for (int i=0; i<stringFragments.size(); i++)
					{
						((TEMStringFragment)stringFragments.get(i)).parameterise(value);
					}
				}
			}
		}
	}
	
	public String [] splitString(String value, String splitter)
	{
		int i = value.indexOf(splitter);
		
		switch (i)
		{
			case -1:
				return new String[]{value};
			case 0:
				if (value.equals(splitter))
					return new String[]{value};
				return new String[]{value.substring(0, splitter.length()), value.substring(splitter.length())};
			default :
				return new String[]{value.substring(0, i), value.substring(i)};
		}		
	}
}
