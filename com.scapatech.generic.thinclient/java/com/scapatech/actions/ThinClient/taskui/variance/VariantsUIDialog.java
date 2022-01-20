package com.scapatech.actions.ThinClient.taskui.variance;

import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;

public 	class VariantsUIDialog extends PersistedBoundsDialog
{
	ThinClientTask task;
	String uniqueSettingsId;
	
	public VariantsUIDialog(Shell shell, ThinClientTask task, String uniqueSettingsId)
	{
		super(shell, uniqueSettingsId);
		
		this.task = task;
		this.uniqueSettingsId = uniqueSettingsId;
	}

	public Control createDialogArea(Composite parent)
	{
		getShell().setText("Edit Variants");
		
		Composite composite = (Composite) super.createDialogArea(parent);
		
		composite.setLayout(new GridLayout());
		
		Control mainControl = new VariantsUI(composite, task, uniqueSettingsId == null ? null : (uniqueSettingsId + "__" + VariantsUI.class.getSimpleName()));
		
		mainControl.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridData)mainControl.getLayoutData()).widthHint = 800;
		((GridData)mainControl.getLayoutData()).heightHint = 350;
		
		return composite;
	}
	
	public void createButtonsForButtonBar(Composite parent)
	{
		super.createButtonsForButtonBar(parent);
		
		Button okButton = null;
		if (task.isReadOnly())
			if ((okButton = getButton(IDialogConstants.OK_ID)) != null)
				okButton.setEnabled(false);
	}
	
	protected String getDialogSettingsRootName()
	{
		return uniqueSettingsId;
	}
}
