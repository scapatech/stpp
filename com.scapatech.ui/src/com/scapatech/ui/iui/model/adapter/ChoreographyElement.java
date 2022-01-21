package com.scapatech.ui.iui.model.adapter;

import java.util.ArrayList;
import java.util.List;

import org.w3c.dom.Element;

import com.scapatech.utils.vi.VariableInterface;

public class ChoreographyElement extends ChoreographableModelElement
{
	List children = new ArrayList();
	
	public ChoreographyElement getChoreography()
	{
		return this;
	}
	
	public boolean isNameUsed(String name, ChoreographableModelElement exempt)
	{
		return false;
	}
	
	public void setChoreographyProvider(IOrchestrationProvider provider)
	{
		/*
		for (int i=0; i<children.size(); i++)
			if (getChild(i) instanceof BPELFileElement)
				((BPELFileElement)getChild(i)).setChoreographyProvider(provider);
		*/
	}
	
	public VariableInterface getVariableInterface(IOrchestrationProvider provider) throws Exception
	{
		return new ChoreographyVariableInterface(provider, this);
	}
	
	public ChoreographableModelElement getConnectableElement(Element element)
	{
		for (int i=0; i<children.size(); i++)
		{
			if (children.get(i) instanceof ChoreographableModelElement)
			{
				ChoreographableModelElement child = ((ChoreographableModelElement)children.get(i)).referencesConnectionDom(element);
				
				if (child != null) return child;
			}
		}
		return null;
	}
	
	public List getChildren() 
	{
		return children;
	}
}
