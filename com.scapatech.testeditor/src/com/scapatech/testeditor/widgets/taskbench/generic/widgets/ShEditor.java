package com.scapatech.testeditor.widgets.taskbench.generic.widgets;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;

public class ShEditor extends Composite implements ModifyListener
{
	String text;
	boolean encrypted;
	boolean readOnly;
	
	IShEdit ishedit;
	Text valueText;
	
	public ShEditor(Composite parent, IShEdit ishedit)
	{
		super(parent, SWT.NONE);
		
		this.ishedit = ishedit;
		
		setLayout(new FillLayout());
		
		valueText = new Text(this, SWT.BORDER);
	}
	
	public void refresh()
	{
		if (valueText != null && !valueText.isDisposed())
		{
			int style = SWT.BORDER;
	    	
			if (encrypted)
				style = style | SWT.PASSWORD;
			else
				style = style | (text.length() > 5120 ? SWT.H_SCROLL : SWT.WRAP) | SWT.V_SCROLL |  SWT.MULTI;

			if (readOnly || encrypted)
				style = style | SWT.READ_ONLY;

			if (valueText.getStyle() != style)
			{
				valueText.removeModifyListener(this);
				valueText.dispose();
				
				valueText = new Text(this, style);
			}
			
			if (text != null)
				valueText.setText(text);
			
			if (!readOnly && !encrypted)
				valueText.addModifyListener(this);
			
			layout();
		}
	}
	
	public Text getTextControl()
	{
		return valueText;
	}
	
	public void setText(String text, boolean encrypted, boolean readOnly)
	{
		this.text = text;
		this.encrypted = encrypted;
		this.readOnly = readOnly;
		
		refresh();
	}
	
	public void modifyText(ModifyEvent e)
	{
		Object source = e.getSource();
		
		if (source == valueText)
			if (ishedit != null)
				ishedit.shEdited(valueText.getText(), this);
	}
}
