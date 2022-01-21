package com.scapatech.ui.iui.model.adapter.impl;

import java.util.List;

import com.scapatech.ui.iui.model.adapter.ChoreographableModelElement;
import com.scapatech.ui.iui.model.adapter.ConnectableAdapter;
import com.scapatech.ui.iui.model.adapter.ConnectionElement;
import com.scapatech.ui.iui.model.adapter.ReferenceableAdapter;

public abstract class ConnectableElement extends ChoreographableModelElement
{
	private ConnectableAdapter connectable;
	private ReferenceableAdapter referenceable;

	public Object getAdapter(Class key)
	{
		if (key == ConnectableAdapter.class)
		{
			if (connectable == null)
				connectable = new ConnectableAdapter(this);

			return connectable;
		}
		else if (key == ReferenceableAdapter.class)
		{
			if (referenceable == null)
				referenceable = new ReferenceableAdapter(this);

			return referenceable;
		}
		
		return super.getAdapter(key);
	}
	
	public ConnectableAdapter getConnectable()
	{
		return (ConnectableAdapter)getAdapter(ConnectableAdapter.class);
	}
	
	public List getSourceConnections()
	{
		return getConnectable().getSourceConnections();
	}
	
	public ConnectionElement getSourceConnection(int i)
	{
		try
		{
			return (ConnectionElement)getSourceConnections().get(i);
		}
		catch (Throwable t)
		{
			return null;
		}
	}
	
	public List getTargetConnections()
	{
		return getConnectable().getTargetConnections();
	}
	
	public ConnectionElement getTargetConnection(int i)
	{
		try
		{
			return (ConnectionElement)getTargetConnections().get(i);
		}
		catch (Throwable t)
		{
			return null;
		}
	}
}