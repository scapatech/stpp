package com.scapatech.ui.widgets.iui;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;

import com.scapatech.utils.iui.properties.IUIProperty;

public abstract class UIPropertyEditor extends Composite
{
	IUIProperty property;
	Label label;
	
	public UIPropertyEditor(Composite parent)
	{
		super(parent, SWT.NONE);
		setLayout(new GridLayout(2, false));
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).marginWidth = 0;
		
		label = new Label(this, SWT.NONE);
		
		Composite main = new Composite(this, SWT.NONE);
		main.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		main.setLayout(new FillLayout());
		
		createWidget(main);
	}
	
	public void setUIProperty(IUIProperty property)
	{
		this.property = property;
		refresh();
	}
	
	public IUIProperty getUIProperty()
	{
		return property;
	}
	
	public void setText(String text)
	{
		label.setText(text);
	}
	
	public void setToolTipText(String tooltip)
	{
		label.setToolTipText(tooltip);
		Control widget = getWidget();
		if (widget != null)
			widget.setToolTipText(tooltip);
	}
	
	public void refresh()
	{
		setText(getUIProperty().getName());
		
		refreshWidget();
		
		layout(true);
	}
	
	public void setEnabled(boolean enabled)
	{
		//super.setEnabled(enabled);
		
		//label.setEnabled(enabled);
		label.setForeground(getDisplay().getSystemColor(enabled ? SWT.COLOR_WIDGET_FOREGROUND : SWT.COLOR_WIDGET_NORMAL_SHADOW));
		
		setWidgetEnabled(enabled);
	}
	
	public abstract void createWidget(Composite parent);
	
	public abstract void refreshWidget();
	
	public abstract Control getWidget();
	
	public abstract void setWidgetEnabled(boolean enabled);
}
