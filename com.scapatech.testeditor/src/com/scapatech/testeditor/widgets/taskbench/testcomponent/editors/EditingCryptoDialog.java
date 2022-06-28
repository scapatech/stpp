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

public class EditingCryptoDialog extends Dialog implements SelectionListener
{
	String title;
	
	Button editingButton;
	
	boolean unlockForEditingAtStart = true;
	boolean unlockForEditing = true;
	
	public EditingCryptoDialog(Shell shell, boolean unlockForEditing, String title) throws ScapaJapiException
	{
		super(shell);
		this.title = title;
		
		this.unlockForEditingAtStart = this.unlockForEditing = unlockForEditing;
	}
	
	public Control createDialogArea(Composite parent)
	{
		getShell().setText(title);
		
		Composite composite = (Composite)super.createDialogArea(parent);
		composite.setLayout(new GridLayout());
		
		editingButton = new Button(composite, SWT.CHECK);
		editingButton.setText("Enable " + title);
		editingButton.setToolTipText("An active connection to the Controllers's security database is maintained for exclusive use by this Scapa Console.");
		editingButton.setSelection(unlockForEditing);
		editingButton.addSelectionListener(this);

		Label label = new Label(composite, SWT.NONE);
		label.setText("Give this Scapa Console access to the Controller's cryptography services.");
		
		label = new Label(composite, SWT.NONE);
		label.setText("This is required in order to edit 'SCAPA_ENCRYPTED' data values within Components.");

		label = new Label(composite, SWT.NONE);
		label.setText("Current status: " + (unlockForEditing ? "ENABLED" : "DISABLED"));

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
		if (e.getSource() == editingButton)
			unlockForEditing = editingButton.getSelection();
		
		changeHappened();
	}
	
	void changeHappened()
	{
		if (getButton(IDialogConstants.OK_ID) != null)
			getButton(IDialogConstants.OK_ID).setEnabled(unlockForEditingAtStart != unlockForEditing);
	}
	
	public boolean getUnlockForEditing()
	{
		return unlockForEditing;
	}
}
