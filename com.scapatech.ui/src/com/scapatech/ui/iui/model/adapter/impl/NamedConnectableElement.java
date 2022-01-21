package com.scapatech.ui.iui.model.adapter.impl;

import com.scapatech.ui.iui.model.adapter.NameableAdapter;

public abstract class NamedConnectableElement extends ConnectableElement
{
	private NameableAdapter nameable;
	
	public Object getAdapter(Class key)
	{
		if (key == NameableAdapter.class)
		{
			if (nameable == null)
				nameable = new NameableAdapter(this);
			
			return nameable;
		}
		
		return super.getAdapter(key);
	}
	
	public String getName()
	{
		return ((NameableAdapter)getAdapter(NameableAdapter.class)).getName();
	}
}