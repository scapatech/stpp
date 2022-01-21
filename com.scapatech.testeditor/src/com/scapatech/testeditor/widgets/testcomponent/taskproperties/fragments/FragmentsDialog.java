package com.scapatech.testeditor.widgets.testcomponent.taskproperties.fragments;

import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.testeditor.models.testcomponent.taskproperties.DataTextProperty;
import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;

public class FragmentsDialog extends PersistedBoundsDialog
{
	FragmentsUI fragmentsUI;
	DataTextProperty property;
	
	public FragmentsDialog(Shell shell, DataTextProperty property)
	{
		super(shell);
		
		this.property = property;
	}

	public Control createDialogArea(Composite parent)
	{
		getShell().setText(property.getName() + " (Fragmented)");
		
		Composite composite = (Composite) super.createDialogArea(parent);
		
		composite.setLayout(new GridLayout());
		
		fragmentsUI = new FragmentsUI(composite, property);
		fragmentsUI.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridData)fragmentsUI.getLayoutData()).widthHint = 450;
		((GridData)fragmentsUI.getLayoutData()).heightHint = 250;

		return composite;
	}
	
	public void createButtonsForButtonBar(Composite parent)
	{
		super.createButtonsForButtonBar(parent);
		
		createButton(parent, IDialogConstants.STOP_ID, "Defragment", false);
	}
	
	public void buttonPressed(int buttonId)
	{
		if (buttonId == IDialogConstants.STOP_ID)
		{
			property.getTaskProperty().getData().fragment();
			
			okPressed();
		}
		else
			super.buttonPressed(buttonId);
	}
}

