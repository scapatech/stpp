package com.scapatech.utils.application;

import com.scapatech.sdom.Element;
import com.scapatech.sdom.QName;
import com.scapatech.sdom.ElmtVal;
import com.scapatech.utils.Utilities;

import java.util.List;
import java.util.ArrayList;

public class Invoker2
{
	String name;
	String describe = "No description is provided for this invoker";
	String image;
	boolean visible;
	String className;
    	
	//ArrayList subInvokers = new ArrayList();
	
	ArrayList uiNodes = new ArrayList();
    	    	
	public Invoker2(Element element)
	{
		name = Application.getAttributeValue(element, "name");
		image = Application.getAttributeValue(element, "image");
		visible = !Application.getAttributeValue(element, "public").equalsIgnoreCase("false");
		className = Application.getAttributeValue(element, "class");
			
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
			else if (kidStr.equals("ui_node"))
			{
				ElmtVal nodeVal = kid.getElmtVal();
				if(nodeVal != null)
				{
					uiNodes.add(nodeVal.getValueString());
				}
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
	
	public String getClassName()
	{
		return className; 
	}
	
	public ArrayList getUINodes()
	{
		return uiNodes;
	}
	
	public String toString()
	{
		StringBuffer buffy = new StringBuffer();
    		
		buffy.append("Name = " + name + " Image = " + image + " Describe = " + describe + " Class = " + className + " UI_Nodes (");
		
		for (int i=0; i<uiNodes.size(); i++)
		{
			buffy.append(i==0?"":", " + (String)uiNodes.get(i));
		}
    		
		return buffy.toString();
	}
	
    public void externaliseStrings(StringBuffer buffer, String connectorName)
    {
    	buffer.append("\n" + connectorName + ".invoker2." + Utilities.removeSpaces(name) + " = " + name);
    	buffer.append("\n" + connectorName + ".invoker2." + Utilities.removeSpaces(name) + ".describe = " + describe);
    }
}
    
