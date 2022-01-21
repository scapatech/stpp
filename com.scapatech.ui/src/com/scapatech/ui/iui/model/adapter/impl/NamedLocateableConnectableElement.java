package com.scapatech.ui.iui.model.adapter.impl;

import com.scapatech.ui.iui.model.adapter.LocateableAdapter;

public abstract class NamedLocateableConnectableElement extends NamedConnectableElement
{
	private LocateableAdapter locateable;
	
	public Object getAdapter(Class key)
	{
		if (key == LocateableAdapter.class)
		{
			if (locateable == null)
				locateable = new LocateableAdapter(this);

			return locateable;
		}
		
		return super.getAdapter(key);
	}
}