package com.scapatech.ui.iui.element;

import java.util.ArrayList;

import org.eclipse.swt.graphics.Image;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.utils.iui.element.IUIElement;
import com.scapatech.utils.iui.element.UIElementAdapter;

public abstract class UITreeElementAdapter extends UIElementAdapter implements IUITreeElement
{
	protected IUITreeElement parent;
	protected ArrayList <IUITreeElement> children = new ArrayList <IUITreeElement> ();
	
	public UITreeElementAdapter(IUITreeElement parent)
	{
		this.parent = parent;
	}
	
	public String getName() 
	{
		return getDomNodeName();
	}

	public String getDescription() 
	{
		return getName() + " " + getClass().getName() + " [" + hashCode() + "]";
	}

	public Image getImage()
	{
		return ScapaUIPlugin.imageManager.getImage(ScapaUIImageManager.IMG_DEFAULT);
	}
	
	public void setParent(IUITreeElement parent)
	{
		this.parent = parent;
	}
	
	public IUITreeElement getParent()
	{
		return parent;
	}
	
	public IUITreeElement [] getChildren()
	{
		return children.toArray(new IUITreeElement[children.size()]);
	}
	
	public boolean hasChildren()
	{
		return children.size() > 0;
	}

	public boolean canHaveChildren()
	{
		return true;
	}
	
	public boolean canHaveGrandchildren()
	{
		return true;
	}

	private IUITreeElement getChildByDomNodeName(String dnn)
	{
		for (int i=0; i<children.size(); i++)
			if (children.get(i).getDomNodeName().equals(dnn))
				return children.get(i);
		
		return null;
	}
	
	public void setDomElement(Element element) throws Exception
	{
		for (int i=0; i<properties.size(); i++)
			getUIProperty(i).retrieveFrom(element);
		
		NodeList childNodes = element.getChildNodes();
		
		for (int i=0; i<childNodes.getLength(); i++)
		{
			if (childNodes.item(i) instanceof Element)
			{
				Element child = (Element)childNodes.item(i);
				
				IUIElement modelChild = getChildByDomNodeName(child.getNodeName());
				
				if (modelChild != null)
					modelChild.setDomElement(child);
			}
		}
	}
	
	public Element getDomElement(Document document) throws Exception
	{
		Element element = document.createElement(getDomNodeName());
		
		for (int i=0; i<properties.size(); i++)
			getUIProperty(i).persistTo(element);
		
		for (int i=0; i<children.size(); i++)
			element.appendChild(children.get(i).getDomElement(document));
		
		return element;
	}
}