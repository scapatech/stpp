package com.scapatech.ui.widgets.dialogs;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;

public class BooleanDialog extends Dialog implements SelectionListener
{
	String title;
	boolean valueIn = true;
	boolean valueOut = valueIn;
	String trueDesc, falseDesc;
	Button trueButton, falseButton;
	
	public BooleanDialog(Shell parentShell, String title, String trueDesc, String falseDesc, boolean initialValue)
	{
		super(parentShell);
		this.title = title;
		this.trueDesc = trueDesc;
		this.falseDesc = falseDesc;
		this.valueIn = initialValue;
	}
	
	public Control createDialogArea(Composite parent)
	{
		getShell().setText(title);
		
		Composite composite = (Composite) super.createDialogArea(parent);
		
		composite.setLayout(new GridLayout());
		
		trueButton = new Button(composite, SWT.RADIO);
		trueButton.setText(trueDesc);
		
		falseButton = new Button(composite, SWT.RADIO);
		falseButton.setText(falseDesc);
		
		if (valueIn)
			trueButton.setSelection(true);
		else
			falseButton.setSelection(true);
		
		trueButton.addSelectionListener(this);
		falseButton.addSelectionListener(this);

		return composite;
	}
	
	protected void createButtonsForButtonBar(Composite parent)
	{
		super.createButtonsForButtonBar(parent);
		
		configure(valueIn);
	}
	
	public void widgetSelected(SelectionEvent e)
	{
		configure(e.getSource() == trueButton);
	}

	public void widgetDefaultSelected(SelectionEvent e)
	{
		widgetSelected(e);
	}
	
	private void configure(boolean value)
	{
		getButton(IDialogConstants.OK_ID).setEnabled(value != this.valueIn);
	}
	
	public void okPressed()
	{
		valueOut = trueButton.getSelection();
		
		super.okPressed();
	}
	
	public boolean getResult()
	{
		return valueOut;
	}
}


