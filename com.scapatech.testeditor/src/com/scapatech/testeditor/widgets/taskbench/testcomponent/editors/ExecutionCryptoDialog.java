package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.japi.ScapaJapiException;

public class ExecutionCryptoDialog extends Dialog implements SelectionListener
{
	String title;
	
	Button unlockForExecutionButton, persistButton;
	
	boolean unlockForExecutionAtStart = true;
	boolean unlockForExecution = true;
	
	boolean persistentAtStart = true;
	boolean persistent = true;

	public ExecutionCryptoDialog(Shell shell, boolean unlockForExecution, boolean persistent, String title) throws ScapaJapiException
	{
		super(shell);
		this.title = title;
		
		this.unlockForExecutionAtStart = this.unlockForExecution = unlockForExecution;
		this.persistentAtStart = this.persistent = persistent;
	}
	
	public Control createDialogArea(Composite parent)
	{
		getShell().setText(title);
		
		Composite composite = (Composite)super.createDialogArea(parent);
		composite.setLayout(new GridLayout());
		
		unlockForExecutionButton = new Button(composite, SWT.CHECK);
		unlockForExecutionButton.setText("Enable " + title);
		unlockForExecutionButton.setToolTipText("An active connection to the Controllers's security database is maintained for exclusive use by securely-identified Test-Controllers.");
		unlockForExecutionButton.setSelection(unlockForExecution);
		unlockForExecutionButton.addSelectionListener(this);

		persistButton = new Button(composite, SWT.CHECK);
		persistButton.setText("Persist Password");
		persistButton.setToolTipText("The Controller's password is securely stored for exclusive use by securely-identified Test-Controllers, providing continuity after an unattended Controller restart.");
		persistButton.setSelection(persistent);
		persistButton.addSelectionListener(this);

		Label label = new Label(composite, SWT.NONE);
		label.setText("Give Test-Controllers access to the Controller's cryptography services at runtime.");
		
		label = new Label(composite, SWT.NONE);
		label.setText("This is required in order to run Tests whose Components or Scripts contain 'SCAPA_ENCRYPTED' data.");
		
		label = new Label(composite, SWT.NONE);
		label.setText("Current status: " + descState(persistent, unlockForExecution));

		return composite;
	}
	
	protected void createButtonsForButtonBar(Composite parent)
	{
		super.createButtonsForButtonBar(parent);
		changeHappened();
	}

	public void widgetDefaultSelected(SelectionEvent e){widgetSelected(e);}
	public void widgetSelected(SelectionEvent e)
	{
		if (e.getSource() == unlockForExecutionButton)
			unlockForExecution = unlockForExecutionButton.getSelection();

		if (e.getSource() == persistButton)
			persistent = persistButton.getSelection();

		changeHappened();
	}
	
	void changeHappened()
	{
		if (getButton(IDialogConstants.OK_ID) != null)
			getButton(IDialogConstants.OK_ID).setEnabled(unlockForExecutionAtStart != unlockForExecution || persistentAtStart != persistent);
	}
	
	public boolean getUnlockForEditing()
	{
		return unlockForExecution;
	}

	public boolean getPersistent()
	{
		return persistent;
	}
	
	public static String descState(boolean pwdFileExists, boolean enabled)
	{
		return pwdFileExists ? "ENABLED " + (enabled ? "and PERSISTED":"(via PERSISTED)") : (enabled ? "ENABLED" : "DISABLED");
	}
}

