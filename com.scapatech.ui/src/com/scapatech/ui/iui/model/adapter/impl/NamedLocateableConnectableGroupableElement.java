package com.scapatech.ui.iui.model.adapter.impl;

import com.scapatech.ui.iui.model.adapter.GroupableAdapter;

public abstract class NamedLocateableConnectableGroupableElement extends NamedLocateableConnectableElement
{
	private GroupableAdapter groupable;
	
	public Object getAdapter(Class key)
	{
		if (key == GroupableAdapter.class)
		{
			if (groupable == null)
				groupable = new GroupableAdapter(this);

			return groupable;
		}
		
		return super.getAdapter(key);
	}
}