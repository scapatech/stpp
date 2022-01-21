package com.scapatech.utils.iui.element;

import java.util.ArrayList;

import com.scapatech.utils.iui.dom.IDomElement;
import com.scapatech.utils.iui.properties.IUIProperty;

public interface IUIElement extends IDomElement
{
	public ArrayList<IUIProperty> getUIProperties();
	
	public IUIProperty getUIProperty(int i);
	
	public IUIProperty getUIProperty(String id);
}