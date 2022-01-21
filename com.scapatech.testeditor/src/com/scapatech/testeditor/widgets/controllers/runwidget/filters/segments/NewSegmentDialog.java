package com.scapatech.testeditor.widgets.controllers.runwidget.filters.segments;

import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;

public 	class NewSegmentDialog extends PersistedBoundsDialog
{
	String uniqueSettingsId;
	
	public NewSegmentDialog(Shell shell, String uniqueSettingsId)
	{
		super(shell, uniqueSettingsId);
		
		this.uniqueSettingsId = uniqueSettingsId;
	}

	public Control createDialogArea(Composite parent)
	{
		getShell().setText("Edit Variants");
		
		Composite composite = (Composite) super.createDialogArea(parent);
		
		composite.setLayout(new GridLayout());
		
		/*
		Control mainControl = new NewSegmentWidget(composite, uniqueSettingsId == null ? null : (uniqueSettingsId + "__" + NewSegmentWidget.class.getSimpleName()));
		
		mainControl.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridData)mainControl.getLayoutData()).widthHint = 800;
		((GridData)mainControl.getLayoutData()).heightHint = 350;
		*/
		
		return composite;
	}
	
	public void createButtonsForButtonBar(Composite parent)
	{
		super.createButtonsForButtonBar(parent);
		
		Button okButton = null;

		if ((okButton = getButton(IDialogConstants.OK_ID)) != null)
			okButton.setEnabled(false);
	}
	
	protected String getDialogSettingsRootName()
	{
		return uniqueSettingsId;
	}
}
