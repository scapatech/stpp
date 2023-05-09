package com.scapatech.ui.widgets.iui;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;

import com.scapatech.utils.iui.properties.UICheckProperty;

public class UICheckPropertyEditor extends UIPropertyEditor implements SelectionListener
{
	Button checkBox;
	
	public UICheckPropertyEditor(Composite parent)
	{
		super(parent);
	}
	
	public void createWidget(Composite parent)
	{
		checkBox = new Button(parent, SWT.CHECK);
		checkBox.addSelectionListener(this);
	}

	public void refreshWidget() 
	{
		try
		{
			checkBox.setSelection(((UICheckProperty)getUIProperty()).getValue());
		}
		catch (Exception e){e.printStackTrace();}
	}
	
	public void setWidgetEnabled(boolean enabled)
	{
		checkBox.setEnabled(enabled);
	}
	
	public Control getWidget()
	{
		return checkBox;
	}
	
	public void widgetDefaultSelected(SelectionEvent arg0) 
	{
		widgetSelected(arg0);
	}

	public void widgetSelected(SelectionEvent arg0) 
	{
		try
		{
			((UICheckProperty)getUIProperty()).setValue(checkBox.getSelection());
		}
		catch (Exception e){e.printStackTrace();}
	}
	
	public boolean getWidgetSelection()
	{
		return checkBox.getSelection();
	}
}
