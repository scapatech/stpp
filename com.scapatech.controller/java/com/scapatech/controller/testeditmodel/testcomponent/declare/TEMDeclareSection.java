package com.scapatech.controller.testeditmodel.testcomponent.declare;

import java.util.ArrayList;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearcher;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMDeclareSection extends TEMTestComponentElement
{
	ArrayList groups = new ArrayList();
	ArrayList parameters = new ArrayList();
	
	public TEMDeclareSection(TEMElement parent)
	{
		super(parent);	
	}
	
	public TEMDeclareSection(TEMElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		super(parent);		
		setDomElement(element);
	}

	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		NodeList groupNodes = element.getElementsByTagName("group");
		int groupsCount = groupNodes.getLength();
		
		for (int i=0; i<groupsCount; i++)
		{
			groups.add(new TEMGroup(this, (Element)groupNodes.item(i)));
		}
		
		NodeList parameterNodes = element.getElementsByTagName("parameter");
		int paramsCount = parameterNodes.getLength();
		
		for (int i=0; i<paramsCount; i++)
		{
			Element parameterElement = (Element)parameterNodes.item(i);
			String groupName = parameterElement.getAttribute("group");
			
			if (parameterElement.getAttribute("group").equals(""))
			{
				parameters.add(new TEMParameter(this, parameterElement));
			}
			else
			{
				TEMGroup group = getGroup(groupName);
				
				if (group != null)
				{
					group.addParameter(new TEMParameter(group, parameterElement));
				}
			}
		}
	}
	
	public Element getDomElement(Document document) throws DocumentHelperException
	{
		Element element = document.createElement(getDomNodeName());
		
		for (int i=0; i<groups.size(); i++)
		{
			element.appendChild(((TEMGroup)groups.get(i)).getDomElement(document));
		}
		
		for (int i=0; i<groups.size(); i++)
		{
			TEMGroup group = (TEMGroup)groups.get(i);
			
			Object [] parameters = group.getChildren();
			
			for (int j=0; j<parameters.length; j++)
			{
				element.appendChild(((TEMParameter)parameters[j]).getDomElement(document));
			}
		}
		
		for (int i=0; i<parameters.size(); i++)
		{
			element.appendChild(((TEMParameter)parameters.get(i)).getDomElement(document));
		}

		return element;
	}
	
	public String getDomNodeName()
	{
		return DOM_DECLARE_NAME;
	}
	
	public boolean hasChildren()
	{
		return !(groups.isEmpty() && parameters.isEmpty());
	}
	
	public Object [] getChildren()
	{
		ArrayList children = new ArrayList();
		children.addAll(parameters);
		children.addAll(groups);
		return children.toArray();
	}
	
	public TEMParameter getParameter(String name)
	{
		if (name == null) return null;
		
		for (int i=0; i<parameters.size(); i++)
		{
			if (((TEMParameter)parameters.get(i)).getName().equals(name))
			{
				return (TEMParameter)parameters.get(i);
			}
		}
		
		for (int i=0; i<groups.size(); i++)
		{
			TEMParameter p = ((TEMGroup)groups.get(i)).getParameter(name);
			
			if (p != null) return p;
		}
		
		return null;
	}
	
	public TEMParameter getParameterByPartialName(String name){
		for(int a=0;a<parameters.size();a++){
			TEMParameter p = (TEMParameter)parameters.get(a);
			
			if(p.getName().indexOf(name) != -1){
				return p;
			}
		}
		
		return null;
	}
	
	public TEMParameter getParameter(String type, String value)
	{
		for (int i=0; i<parameters.size(); i++)
		{
			TEMParameter parameter = (TEMParameter)parameters.get(i);
			
			if (parameter.getType().equals(type) && ((TEMSampled)parameter.getVariants().get(0)).getValue().equals(value))
			{
				return parameter;
			}
		}
		
		for (int i=0; i<groups.size(); i++)
		{
			TEMParameter parameter = ((TEMGroup)groups.get(i)).getParameter(type, value);
			
			if (parameter != null) return parameter;
		}
		
		return null;
	}
	
	public void addParameter(TEMParameter parameter)
	{
		parameters.add(parameter);
	}
	
	public void insertParameter(TEMParameter newParameter, TEMParameter beforeParameter)
	{
		parameters.add(parameters.indexOf(beforeParameter), newParameter);
	}

	public void addGroup(TEMGroup group)
	{
		groups.add(group);
	}
	
	public void insertGroup(TEMGroup newGroup, TEMGroup beforeGroup)
	{
		groups.add(groups.indexOf(beforeGroup), newGroup);
	}
	
	public TEMGroup getGroup(String name)
	{
		if (name == null) return null;
		
		for (int i=0; i<groups.size(); i++)
		{
			if (((TEMGroup)groups.get(i)).getName().equals(name))
			{
				return (TEMGroup)groups.get(i);
			}
		}
		
		return null;
	}
	
	public String [] getGroupNames()
	{
		String [] names = new String[groups.size()];
		for (int i=0; i<groups.size(); i++)
		{
			names[i] = ((TEMGroup)groups.get(i)).getName();
		}
		return names;
	}
	
	public boolean isGroupNameUsed(String name, TEMGroup exempt)
	{
		for (int i=0; i<groups.size(); i++)
		{
			if (groups.get(i) != exempt)
			{
				if (name.equals(((TEMGroup)groups.get(i)).getName())) return true;
			}
		}
		return false;
	}
	
	public String getUniqueGroupName(String name)
	{
		while (isGroupNameUsed(name, null))
			name = UNIQUENESS_PREFIX + name;
		
		return name;
	}
	
	public boolean isParameterNameUsed(String name, TEMParameter exempt)
	{
		for (int i=0; i<groups.size(); i++)
		{
			Object [] parameters = ((TEMGroup)groups.get(i)).getChildren();
			
			for (int j=0; j<parameters.length; j++)
			{
				if (parameters[j] != exempt)
				{
					if (((TEMParameter)parameters[j]).getName().equals(name)) return true;
				}
			}
		}
		
		for (int i=0; i<parameters.size(); i++)
		{
			if (parameters.get(i) != exempt)
			{
				if (name.equals(((TEMParameter)parameters.get(i)).getName())) return true;
			}
		}
		
		return false;
	}

	public String getUniqueParameterName(String name)
	{
		while (isParameterNameUsed(name, null))
			name = UNIQUENESS_PREFIX + name;
		return name;
	}

	public String getUniquelyIndexedParameterName(String name)
	{
		int i = 1;
		
		while (isParameterNameUsed(name + i, null)) i++;
		return name + i;
	}

	public ArrayList getParameters()
	{
		return parameters;
	}
	
	public ArrayList getAllParameters()
	{
		ArrayList allParameters = new ArrayList();
		
		allParameters.addAll(parameters);
		
		for (int i=0; i<groups.size(); i++)
		{
			allParameters.addAll(((TEMGroup)groups.get(i)).getParameters());
		}
	
		return allParameters;
	}
	
	public ArrayList getAllParameters(String type) throws TEMInvalidTestException
	{
		ArrayList allParameters = getAllParameters();
		
		if (type == null) return allParameters;
		
		ArrayList typedParameters = new ArrayList();
		
		for (int i=0; i<allParameters.size(); i++)
		{
			TEMParameter parameter = (TEMParameter)allParameters.get(i);
			
			if (getConnector().areTypesEquivalent(type, parameter.getType()))
			{
				typedParameters.add(parameter);
			}
		}
		
		return typedParameters;
	}
	
	public ArrayList getGroups()
	{
		return groups;
	}
	
	public int getMaxVariantCount()
	{
		int max = 0;
		int tmp = 0;
		
		ArrayList allParameters = getAllParameters();
		
		for (int i=0; i<allParameters.size(); i++)
		{
			TEMParameter parameter = (TEMParameter)allParameters.get(i);
			
			if (parameter.getGroup() != null)
			{
				tmp = parameter.getVariants().size();
				
				if (tmp > max)
					max = tmp;
			}
		}
		
		return max;
	}
	
	public String [] getSortedParameterNamesPlusNone(String type) throws TEMInvalidTestException
	{
		ArrayList<String> parameterNames = new ArrayList<String>();
		ArrayList allParameters = getAllParameters();

		for (int i=0; i<allParameters.size(); i++)
		{
			TEMParameter parameter = (TEMParameter)allParameters.get(i);
			
			if (type == null)
			{
				parameterNames.add(parameter.getName());
			}
			else
			{
				if (getConnector().areTypesEquivalent(type, parameter.getType()))
				{
					parameterNames.add(parameter.getName());
				}
			}
		}
		
		parameterNames = Utilities.sortAlphabetically(parameterNames);
		
		parameterNames.add(0, NONENESS);
		
		String [] namesArray = new String[parameterNames.size()];
		
		for (int i=0; i<parameterNames.size(); i++)
		{
			namesArray[i] = (String)parameterNames.get(i);
		}
		
		return namesArray; 
	}

	public TEMDeclareSection getDeclare()
	{
		return this;
	}
	
	public void clear()
	{
		groups.clear();
		parameters.clear();
	}
	
	public void removeChildButLeaveDANGLINGParameterReferences(TEMElement child)
	{
		if (child instanceof TEMParameter)
		{
			parameters.remove(child);
		}
		else if (child instanceof TEMGroup)
		{
			groups.remove(child);
		}
	}

	public void removeChild(TEMElement child)
	{
		if (child instanceof TEMParameter)
		{
			try
			{
				getExecute().removeParameterReferences((TEMParameter)child);
			}
			catch (TEMInvalidTestException e){}
			
			parameters.remove(child);
		}
		else if (child instanceof TEMGroup)
		{
			for (int i=0; i<((TEMGroup)child).getParameters().size(); i++)
			{
				try
				{
					getExecute().removeParameterReferences((TEMParameter)((TEMGroup)child).getParameters().get(i));
				}
				catch (TEMInvalidTestException e){}
			}
			groups.remove(child);
		}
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
			addGroup(new TEMGroup(this, element));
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
			TEMGroup g = new TEMGroup(this, element);
			addGroup(g);

			for (int i=0; i<children.size(); i++)
			{
				TEMParameter p = (TEMParameter) (children.get(i));
				
				Element e = p.getDomElement();
				e.setAttribute("name", getUniqueParameterName(e.getAttribute("name")));
				g.addParameter(new TEMParameter(g, e));
			}
		}
		else
			throw new TEMInvalidTestException(getInvalidContainmentMessage(element));
	}
	
	public void search(TEMSearcher searcher) throws TEMInvalidTestException
	{
		Object [] searchArray = getChildren();
		
		searcher.search(searchArray);
	}
}
