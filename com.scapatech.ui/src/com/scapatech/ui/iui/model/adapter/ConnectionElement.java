/*******************************************************************************
 * Copyright (c) 2005 Scapa Technologies Limited
 *
 * Contributors:
 *    Neil Sanderson - initial API and implementation
 *******************************************************************************/
package com.scapatech.ui.iui.model.adapter;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.iui.properties.UIEnumerationItem;
import com.scapatech.utils.iui.properties.UIEnumerationProperty;
import com.scapatech.utils.vi.VariableInterface;

public class ConnectionElement extends ChoreographableModelElement
{
	public static final String LINESTYLE_PROP = "style";
	public static final String LINESTYLE_SOLID = "Solid";
	public static final String LINESTYLE_DASHED = "Dashed";
	
	public static final UIEnumerationItem [] lineStyles;
	
	static
	{
		lineStyles = new UIEnumerationItem[]{
				new UIEnumerationItem(LINESTYLE_SOLID, "solid"),
				new UIEnumerationItem(LINESTYLE_DASHED, "dashed")
		};
	}

	ChoreographyElement choreography;
	private boolean isConnected;
	private ChoreographableModelElement source;
	private ChoreographableModelElement target;

	public ConnectionElement()
	{
		super();
		
		properties.add(new UIEnumerationProperty("Style", 0, 0, "The style of this connection", LINESTYLE_PROP, lineStyles));
	}
	
	public ConnectionElement(ChoreographableModelElement source, ChoreographableModelElement target, String linestyle) 
	{
		this();
		setLineStyle(linestyle);
		reconnect(source, target);
	}

	public ConnectionElement(ChoreographyElement choreography, Element element) throws Exception
	{
		this();
		this.choreography = choreography;
		setDomElement(element);
	}
	
	public ChoreographyElement getChoreography()
	{
		return getSource().getChoreography();
	}
	
	public void setLineStyle(String style)
	{
		((UIEnumerationProperty)getUIProperty(LINESTYLE_PROP)).setValue(style);
	}
	
	public String getLineStyle()
	{
		return lineStyles[((UIEnumerationProperty)getUIProperty(LINESTYLE_PROP)).getValue()].getName();
	}
	
	public ChoreographableModelElement getSource() 
	{
		return source;
	}

	public ChoreographableModelElement getTarget() 
	{
		return target;
	}

	public void disconnect() 
	{
		if (isConnected) 
		{
			((ConnectableAdapter)source.getAdapter(ConnectableAdapter.class)).removeConnection(this);
			((ConnectableAdapter)target.getAdapter(ConnectableAdapter.class)).removeConnection(this);
			isConnected = false;
		}
	}
	
	public void reconnect() 
	{
		if (!isConnected) 
		{
			((ConnectableAdapter)source.getAdapter(ConnectableAdapter.class)).addConnection(this);
			((ConnectableAdapter)target.getAdapter(ConnectableAdapter.class)).addConnection(this);
			isConnected = true;
		}
	}

	public void reconnect(ChoreographableModelElement newSource, ChoreographableModelElement newTarget) 
	{
		if (newSource == null || newTarget == null || newSource == newTarget) 
		{
			throw new IllegalArgumentException();
		}
		disconnect();
		this.source = newSource;
		this.target = newTarget;
		reconnect();
	}

	public void setDomElement(Element element) throws Exception
	{
		super.setDomElement(element);
		
		Element sourceElement = DocumentHelper.getFirstNamedChildElement(element, "source");
		Element targetElement = DocumentHelper.getFirstNamedChildElement(element, "target");
		
		ChoreographableModelElement sourceShape = choreography.getConnectableElement((Element)sourceElement.getFirstChild());
		ChoreographableModelElement targetShape = choreography.getConnectableElement((Element)targetElement.getFirstChild());
		
		reconnect(sourceShape, targetShape);
	}
	
	public Element getDomElement(Document document) throws Exception
	{
		Element element = super.getDomElement(document);
		
		Element sourceElement = document.createElement("source");
		sourceElement.appendChild(((ConnectableAdapter)getSource().getAdapter(ConnectableAdapter.class)).getReferenceDomElement(document));
		element.appendChild(sourceElement);

		Element targetElement = document.createElement("target");
		targetElement.appendChild(((ConnectableAdapter)getTarget().getAdapter(ConnectableAdapter.class)).getReferenceDomElement(document));
		//targetElement.appendChild(getTarget().getReferenceDomElement(document));
		element.appendChild(targetElement);
		
		return element;
	}
	
	public String getDomNodeName()
	{
		return DomNodeNames.CONNECTION_DOM_NODE_NAME;
	}
	
	public VariableInterface getVariableInterface(IOrchestrationProvider provider)
	{
		return null;
	}

}