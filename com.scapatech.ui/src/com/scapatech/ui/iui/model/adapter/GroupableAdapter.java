package com.scapatech.ui.iui.model.adapter;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

public class GroupableAdapter extends ReferenceableAdapter
{
	public GroupableAdapter(ChoreographableModelElement choreographable)
	{
		super(choreographable);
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