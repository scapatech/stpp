package com.scapatech.ui.iui.properties;

import org.eclipse.jface.viewers.ICellEditorValidator;

class DoubleCellEditorValidator implements ICellEditorValidator
{
	public String isValid(Object value) 
	{
		double doubleValue = -1;
		try
		{
			doubleValue = Double.parseDouble((String)value);
		}
		catch (NumberFormatException exc) 
		{
			return "Not a number";
		}
		return (doubleValue >= 0) ? null : "Value must be >= 0";
	}
}
