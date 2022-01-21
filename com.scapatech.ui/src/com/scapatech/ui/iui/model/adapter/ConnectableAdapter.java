package com.scapatech.ui.iui.model.adapter;

import java.util.ArrayList;
import java.util.List;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.ui.ScapaUIPlugin;

public class ConnectableAdapter extends ChoreographableModelElementExtensibilityAdapter
{
	public static final String SOURCE_CONNECTIONS_PROP = "SourceConn";
	public static final String TARGET_CONNECTIONS_PROP = "TargetConn";

	/** List of outgoing Connections. */
	protected List sourceConnections = new ArrayList();
	
	/** List of incoming Connections. */
	protected List targetConnections = new ArrayList();
	
	public ConnectableAdapter(ChoreographableModelElement choreographable)
	{
		super(choreographable);
	}
	
	/**
	 * Return a List of outgoing Connections.
	 */
	public List getSourceConnections() 
	{
		return new ArrayList(sourceConnections);
	}
	
	/**
	 * Return a List of incoming Connections.
	 */
	public List getTargetConnections() 
	{
		return new ArrayList(targetConnections);
	}
	
	/**
	 * Add an incoming or outgoing connection to this shape.
	 * @param conn a non-null connection instance
	 * @throws IllegalArgumentException if the connection is null or has not distinct endpoints
	 */
	public void addConnection(ConnectionElement conn) 
	{
		if (conn == null || conn.getSource() == conn.getTarget()) 
		{
			throw new IllegalArgumentException();
		}
		if (conn.getSource() == choreographable) 
		{
			sourceConnections.add(conn);
			ScapaUIPlugin.fireModelChangeEvent(choreographable.getPropertyChangeSupport(), SOURCE_CONNECTIONS_PROP, null, conn);
		}
		else if (conn.getTarget() == choreographable) 
		{
			targetConnections.add(conn);
			ScapaUIPlugin.fireModelChangeEvent(choreographable.getPropertyChangeSupport(), TARGET_CONNECTIONS_PROP, null, conn);
		}
	}

	/**
	 * Remove an incoming or outgoing connection from this shape.
	 * @param conn a non-null connection instance
	 * @throws IllegalArgumentException if the parameter is null
	 */
	public void removeConnection(ConnectionElement conn) 
	{
		if (conn == null) 
		{
			throw new IllegalArgumentException();
		}
		if (conn.getSource() == choreographable) 
		{
			sourceConnections.remove(conn);
			ScapaUIPlugin.fireModelChangeEvent(choreographable.getPropertyChangeSupport(), SOURCE_CONNECTIONS_PROP, null, conn);
		}
		else if (conn.getTarget() == choreographable) 
		{
			targetConnections.remove(conn);
			ScapaUIPlugin.fireModelChangeEvent(choreographable.getPropertyChangeSupport(), TARGET_CONNECTIONS_PROP, null, conn);
		}
	}
	
	public void removeAllConnections()
	{
		for (int i=0; i<sourceConnections.size(); i++)
		{
			ConnectionElement element = ((ConnectionElement)sourceConnections.get(i));
			
			((ConnectableAdapter)element.getTarget().getAdapter(ConnectableAdapter.class)).removeConnection(element);
			removeConnection(element);
		}
		
		for (int i=0; i<targetConnections.size(); i++)
		{
			ConnectionElement element = ((ConnectionElement)targetConnections.get(i));
			
			((ConnectableAdapter)element.getSource().getAdapter(ConnectableAdapter.class)).removeConnection(element);
			removeConnection(element);
		}
	}
	
	public void setAsFirstSource(ConnectionElement conn)
	{
		if (sourceConnections.indexOf(conn) > 0)
		{
			sourceConnections.remove(conn);
			sourceConnections.add(0, conn);
			
			ScapaUIPlugin.fireModelChangeEvent(choreographable.getPropertyChangeSupport(), SOURCE_CONNECTIONS_PROP, null, conn);
		}
	}

	public Element getReferenceDomElement(Document document)
	{
		return ((ReferenceableAdapter)choreographable.getAdapter(ReferenceableAdapter.class)).getReferenceDomElement(document);
	}
	
	public boolean references(Element element)
	{
		return ((ReferenceableAdapter)choreographable.getAdapter(ReferenceableAdapter.class)).references(element);
	}
}