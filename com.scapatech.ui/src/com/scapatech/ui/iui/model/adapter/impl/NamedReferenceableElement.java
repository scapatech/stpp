package com.scapatech.ui.iui.model.adapter.impl;

import com.scapatech.ui.iui.model.adapter.ReferenceableAdapter;

public abstract class NamedReferenceableElement extends NamedElement
{
	private ReferenceableAdapter referenceable;
	
	public Object getAdapter(Class key)
	{
		if (key == ReferenceableAdapter.class)
		{
			if (referenceable == null)
				referenceable = new ReferenceableAdapter(this);

			return referenceable;
		}
		
		return super.getAdapter(key);
	}
}