package com.scapatech.utils.application;

import com.scapatech.sdom.Element;
import com.scapatech.sdom.QName;
import com.scapatech.sdom.ElmtVal;
import java.util.List;
import java.util.Vector;

public class SubInvoker
{
	boolean isMediator;
		
	String name;
	String id;
	String invokeClass;
	String [] parameters;
	
	String description;
	
	public SubInvoker(){}
	
	public SubInvoker(String name, String id, String invokeClass, String description, boolean isMediator, String [] params)
	{
		this.name = name;
		this.id = id;
		this.invokeClass = invokeClass;
		this.isMediator = isMediator;
		this.description = description;
		this.setParameters(params);
	}
    	
	public SubInvoker(com.scapatech.sdom.Element element)
	{
		isMediator = element.getQName().getLocalName().equals("mediator");

		invokeClass = Application.getAttributeValue(element, "class");
		
		name = Application.getAttributeValue(element, "name");
		if (name == null)
			name = "";
		
		id = Application.getAttributeValue(element, "id");
		if (id == null)
			id = "";

		List kids = element.getChildren();
		
		Vector temp = new Vector();
			
		if (kids != null)
		{
			for (int i=0; i<kids.size(); i++)
			{
				Element kid = (Element)kids.get(i);
					
				QName kidQ = kid.getQName();
				String kidStr = kidQ.getLocalName();
	
				if (kidStr.equals("parameter"))
				{
					ElmtVal descVal = kid.getElmtVal();
					if(descVal != null)
					{
						temp.add(descVal.getValueString());
					}
				}
				else if (kidStr.equals("describe"))
				{
					ElmtVal descVal = kid.getElmtVal();
					if(descVal != null)
					{
						description = descVal.getValueString();
					}
				}

			}
		}
		
		parameters = new String[temp.size()];
		for (int i=0; i<parameters.length; i++)
		{
			parameters[i] = (String)temp.get(i);
		}
	}

	public boolean isMediator()
	{
		return isMediator;
	}
	
	public String [] getParameters()
	{
		return parameters;
	}
	
	public void setParameters(String [] params)
	{
		parameters = new String[params.length];
		for (int i=0; i<parameters.length; i++)
			parameters[i] = params[i];
	}
	
	public String getInvokeClass()
	{
		return invokeClass;
	}

	public String getName()
	{
		return name;
	}
	
	public String getId()
	{
		return id;
	}
	
	public String toString()
	{
		return (isMediator() ? "Mediator" : "Collator") + " = " + getInvokeClass(); 
	}
	
	public SubInvoker clone()
	{
		return new SubInvoker(getName(), getId(), getInvokeClass(), getDescription(), isMediator(), getParameters());
	}
	
	public String getDescription()
	{
		return description;
	}
}
