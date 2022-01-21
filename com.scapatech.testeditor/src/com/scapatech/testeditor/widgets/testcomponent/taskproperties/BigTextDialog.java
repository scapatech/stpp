package com.scapatech.testeditor.widgets.testcomponent.taskproperties;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.KeyEvent;
import org.eclipse.swt.events.KeyListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;

import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;

public 	class BigTextDialog extends PersistedBoundsDialog implements KeyListener
{
	String name;
	Text text;
	String result;
	boolean freeText = true;
	
	public BigTextDialog(Shell shell, String name, String value)
	{
		super(shell);
		
		this.name = name;
		this.result = value;
	}

	public BigTextDialog(Shell shell, String name, String value, String uniqueSettingsId)
	{
		super(shell, uniqueSettingsId);
		
		this.name = name;
		this.result = value;
	}

	public Control createDialogArea(Composite parent)
	{
		getShell().setText(name);
		
		Composite composite = (Composite) super.createDialogArea(parent);
		
		composite.setLayout(new GridLayout());
		
		text = new Text(composite, SWT.BORDER | SWT.WRAP | SWT.V_SCROLL);
		text.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridData)text.getLayoutData()).widthHint = 450;
		((GridData)text.getLayoutData()).heightHint = 250;
		
		text.setText(result);
		
		text.addKeyListener(this);
		
		return composite;
	}
	
	public void okPressed()
	{
		result = text.getText();
		
		super.okPressed();
	}
	
	public String getResult()
	{
		return result;
	}
	
	public void setFreeText(boolean freeText)
	{
		this.freeText = freeText;
	}
	
	public boolean getFreeText()
	{
		return freeText;
	}
	
    public void keyPressed(KeyEvent event)
    {
    	if (!getFreeText())
    		if (event.keyCode == SWT.CR || event.keyCode == SWT.TAB)
    			event.doit = false;
    }

	public void keyReleased(KeyEvent e){}
}

