package com.scapatech.actions.ThinClient.taskui;

import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;

public class ThinClientTaskUIDialog extends PersistedBoundsDialog
{
	String title = "";
	ThinClientTask task;
	
	public ThinClientTaskUIDialog(Shell shell, String title, ThinClientTask task, String uniqueSettingsId)
	{
		super(shell, uniqueSettingsId);
		this.title = title;
		this.task = task;
	}

	public Control createDialogArea(Composite parent)
	{
		getShell().setText(title);
		
		Composite composite = (Composite) super.createDialogArea(parent);
		composite.setLayout(new GridLayout());
		
		try
		{
			ThinClientTaskUI widget = new ThinClientTaskUI(composite, task, null);
			widget.setLayoutData(new GridData(GridData.FILL_BOTH));
			((GridData)widget.getLayoutData()).widthHint = 650;
			((GridData)widget.getLayoutData()).heightHint = 600;
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		
		return composite;
	}
}
