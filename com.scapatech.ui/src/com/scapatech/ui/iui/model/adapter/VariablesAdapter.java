package com.scapatech.ui.iui.model.adapter;

import java.util.ArrayList;
import java.util.List;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.utils.StringCleaner;

public class VariablesAdapter extends ChoreographableModelElementExtensibilityAdapter
{
	public static final String VARIABLE_ADDED = "add_variable";
	public static final String VARIABLE_REMOVED = "remove_variable";
	public static final String VARIABLE_EDITED = "edit_variable";
	
	ArrayList variables = new ArrayList();
	
	public VariablesAdapter(ChoreographableModelElement choreographable)
	{
		super(choreographable);
	}
	
	public String getDomNodeName()
	{
		return DomNodeNames.VARIABLES_DOM_NODE_NAME;
	}
	
	public ArrayList getVariables()
	{
		return variables;
	}
	
	public OrchestrationVariable getVariable(int i)
	{
		return (OrchestrationVariable)variables.get(i);
	}
	
	public OrchestrationVariable getVariable(String name)
	{
		for (int i=0; i<variables.size(); i++)
			if (getVariable(i).getName().equals(name))
				return getVariable(i);
		
		return null;
	}
	
	public void addVariable(String name, String value) throws Exception
	{
		String validationMessage = validateVariableName(name, null);
		
		if (validationMessage != null)
			throw new Exception(validationMessage);
		
		variables.add(new OrchestrationVariable(this, name, value));
		
		if (choreographable != null)
			choreographable.getPropertyChangeSupport().firePropertyChange(VARIABLE_ADDED, null, null);
		
	}
	
	public void removeVariable(String name)
	{
		OrchestrationVariable variable = getVariable(name);
		
		if (variable != null)
		{
			variables.remove(variable);
			
			if (choreographable != null)
				choreographable.getPropertyChangeSupport().firePropertyChange(VARIABLE_REMOVED, null, null);
		}
	}
	
	public void removeVariables(List removees)
	{
		variables.removeAll(removees);

		if (choreographable != null)
			choreographable.getPropertyChangeSupport().firePropertyChange(VARIABLE_REMOVED, null, null);
	}
	
	public void editVariable(OrchestrationVariable variable, boolean name, String newValue) throws Exception
	{
		if (name)
		{
			String validationMessage = validateVariableName(newValue, variable);
			
			if (validationMessage != null)
				throw new Exception(validationMessage);
			
			variable.setName(newValue);
		}
		else
			variable.setValue(newValue);

		if (choreographable != null)
			choreographable.getPropertyChangeSupport().firePropertyChange(VARIABLE_EDITED, null, null);
	}
	
	public boolean isNameUsed(String name, OrchestrationVariable exempt)
	{
		for (int i=0; i<variables.size(); i++)
			if (getVariable(i) != exempt)
				if (getVariable(i).getName().equals(name))
					return true;
		
		return false;
	}
	
	public String validateVariableName(String name, OrchestrationVariable variable)
	{
		if (name.length() == 0)
		{
			return ScapaUIPlugin.getString("VARIABLE") + " " + ScapaUIPlugin.getString("BLANK_NAME");
		}
		else if (!name.equals(StringCleaner.cleanString(name)))
		{
			return ScapaUIPlugin.getString("VARIABLE") + " " + ScapaUIPlugin.getString("NON_TOKEN_NAME");
		}
		else if (isNameUsed(name, variable))
		{
			return ScapaUIPlugin.getString("VARIABLE") + " " + ScapaUIPlugin.getString("NAME_USED", name);
		}
		else
		{
			/*
			BPELFileElement element = (BPELFileElement)getChoreographableModelElement();
			
			while (element != null)
			{
				try
				{
					element = (BPELFileElement)element.getScopeStarter(null)[0];
					
					while (!element.isStartPoint() && !(element instanceof StartScopeBPELFileElement))
						element = (BPELFileElement)element.getScopeStarter(null)[0];
					
					if (((VariablesAdapter)element.getAdapter(VariablesAdapter.class)).isNameUsed(name, variable))
						return ITSAUIPlugin.getString("VARIABLE_NAME_USED_UPSTREAM", new String[]{name, element.getName()});
					
					if (element.isStartPoint())
						element = null;
				}
				catch (Exception e){}
			}
			
			element = (BPELFileElement)getChoreographableModelElement();
			
			List elements = new ArrayList();
			
			element.getElementsInScope(elements, element.getScopeEnder());
			
			for (int i=0; i<elements.size(); i++)
			{
				if (elements.get(i) != (BPELFileElement)getChoreographableModelElement())
				{
					if (elements.get(i) instanceof StartScopeBPELFileElement)
					{
						BPELFileElement child = (BPELFileElement)elements.get(i);
						
						if (((VariablesAdapter)child.getAdapter(VariablesAdapter.class)).isNameUsed(name, null))
							return ITSAUIPlugin.getString("VARIABLE_NAME_USED_DOWNSTREAM", new String[]{name, child.getName()});
					}
				}
			}
			*/
		}
		
		return null;
	}
	
	public Element getDomElement(Document document) throws Exception
	{
		Element element = super.getDomElement(document);
		
		for (int i=0; i<variables.size(); i++)
			element.appendChild(getVariable(i).getDomElement(document));

		return element;
	}

	public void setDomElement(Element element) throws Exception
	{
		if (element != null)
		{
			super.setDomElement(element);
			
			NodeList nodes = element.getChildNodes();
				
			for (int i=0; i<nodes.getLength(); i++)
			{
				OrchestrationVariable ov = new OrchestrationVariable(this);
				
				try
				{
					ov.setDomElement((Element)nodes.item(i));
					variables.add(ov);
				}
				catch (Exception e){}
			}
		}
	}
}