package com.scapatech.testeditor.widgets.controllers.actions;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Shell;

public class DebugDialog extends Dialog implements SelectionListener
{
	public static String [] levelNames = new String[]{"Error", "Warning", "Info", "Verbose", "Debug"};
	
	String title;
	String subject;
	int logLevelIn;
	int logLevelOut;
	
	public DebugDialog(Shell shell, String title, String subject, int logLevel)
	{
		super(shell);
		this.title = title;
		this.subject = subject;
		this.logLevelIn = logLevel;
		this.logLevelOut = logLevel;
	}
	
	public Control createDialogArea(Composite parent)
	{
		getShell().setText(title);
		
		Composite composite = (Composite)super.createDialogArea(parent);
		
		Group group = new Group(composite, SWT.NONE);
		group.setText(subject + " Logging Level");
		group.setLayoutData(new GridData(GridData.FILL_BOTH));
		group.setLayout(new GridLayout());
		
		for (int i=0; i<levelNames.length; i++)
		{
			Button b = new Button(group, SWT.RADIO);
			b.setText(levelNames[i]);
			
			if (i == logLevelIn)
				b.setSelection(true);
			
			b.addSelectionListener(this);
		}
		
		return composite;
	}
	
	protected void createButtonsForButtonBar(Composite parent)
	{
		super.createButtonsForButtonBar(parent);
		
		configure();
	}
	
	private void configure()
	{
		getButton(IDialogConstants.OK_ID).setEnabled(logLevelOut != logLevelIn);
	}

	public void widgetDefaultSelected(SelectionEvent e)
	{
		widgetSelected(e);
	}

	public void widgetSelected(SelectionEvent e)
	{
		if (e.getSource() instanceof Button)
		{
			for (int i=0; i<levelNames.length; i++)
				if (((Button)e.getSource()).getText().equalsIgnoreCase(levelNames[i]))
				{
					logLevelOut = i;
					break;
				}
			
			configure();
		}
	}
	
	public int getLogLevel()
	{
		return logLevelOut;
	}
}
