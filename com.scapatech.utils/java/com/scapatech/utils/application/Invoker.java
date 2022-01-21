package com.scapatech.utils.application;

import com.scapatech.sdom.Element;
import com.scapatech.sdom.QName;
import com.scapatech.sdom.ElmtVal;
import com.scapatech.utils.Utilities;

import java.util.List;
import java.util.ArrayList;

public class Invoker
{
	Application application;
	String name;
	String describe;
	String image;
	boolean visible;
    	
	ArrayList subInvokers = new ArrayList();
	
	public Invoker(Application application, String name, String describe, String image, boolean visible)
	{
		this.application = application;
		
		this.name = name;
		this.describe = describe;
		this.image = image;
		this.visible = visible;
	}
    	    	
	public Invoker(Application application, Element element)
	{
		this.application = application;
		
		name = Application.getAttributeValue(element, "name");
		image = Application.getAttributeValue(element, "image");
		visible = !Application.getAttributeValue(element, "public").equalsIgnoreCase("false");
			
		List kids = element.getChildren();
			
		for (int i=0; i<kids.size(); i++)
		{
			Element kid = (Element)kids.get(i);
				
			QName kidQ = kid.getQName();
			String kidStr = kidQ.getLocalName();

			if (kidStr.equals("describe"))
			{
				ElmtVal descVal = kid.getElmtVal();
				if(descVal != null)
				{
					describe = descVal.getValueString();
				}
			}
			else if (kidStr.equals("mediator") || kidStr.equals("collator"))
			{
				subInvokers.add(new SubInvoker(kid));
			}
			else if (kidStr.equals("mediator_ref"))
			{
				subInvokers.add(new SubInvokerRef(application, kid, true));
			}
			else if (kidStr.equals("collator_ref"))
			{
				subInvokers.add(new SubInvokerRef(application, kid, false));
			}
		}
	}
	
	public String getName()
	{
		return name;
	}
	
	public String getImage()
	{
		return image;
	}
	
	public String getDescription()
	{
		return describe;
	}
	
	public boolean isVisible()
	{
		return visible;
	}
	
	public ArrayList getSubInvokers()
	{
		return subInvokers; 
	}
	
	public String toString()
	{
		StringBuffer buffy = new StringBuffer();
    		
		buffy.append("Name = " + name + " Image = " + image + " Describe = " + describe);
    		
		for (int i=0; i<subInvokers.size(); i++)
		{
			buffy.append("\n" + ((SubInvoker)subInvokers.get(i)).toString());
		}
    		
		return buffy.toString();
	}
	
    public void externaliseStrings(StringBuffer buffer, String connectorName)
    {
    	buffer.append("\n" + connectorName + ".invoker." + Utilities.removeSpaces(name) + " = " + name);
    	buffer.append("\n" + connectorName + ".invoker." + Utilities.removeSpaces(name) + ".describe = " + describe);
    }
    
    public Invoker clone()
    {
    	Invoker clone = new Invoker(application, getName(), getDescription(), getImage(), isVisible());
    	
    	for (int i=0; i<subInvokers.size(); i++)
    		clone.getSubInvokers().add(((SubInvoker)subInvokers.get(i)).clone());
    	
    	return clone;
    }
}
    
