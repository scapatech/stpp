package com.scapatech.actions.ThinClient.taskui.variance;

import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.testeditor.models.testcomponent.taskproperties.ITaskProperty;
import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;

public 	class ChooseVariedDialog extends PersistedBoundsDialog implements ISelectionChangedListener
{
	ThinClientTask myTask;
	ChooseVariedUI mainControl;
	
	ITaskProperty result = null;
	
	String uniqueSettingsId;
	
	public ChooseVariedDialog(Shell shell, ThinClientTask task, String uniqueSettingsId)
	{
		super(shell, uniqueSettingsId);
		
		myTask = task;
		this.uniqueSettingsId = uniqueSettingsId;
	}

	public Control createDialogArea(Composite parent)
	{
		getShell().setText("Choose ThinClient Properties");
		
		Composite composite = (Composite) super.createDialogArea(parent);
		
		composite.setLayout(new GridLayout());
		
		mainControl = new ChooseVariedUI(composite, myTask, uniqueSettingsId == null ? null : (uniqueSettingsId + "__" + ChooseVariedUI.class.getSimpleName()));
		
		mainControl.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridData)mainControl.getLayoutData()).widthHint = 700;
		((GridData)mainControl.getLayoutData()).heightHint = 550;
		
		mainControl.getPropertiesTree().getTreeViewer().addSelectionChangedListener(this);
		
		return composite;
	}
	
	protected void createButtonsForButtonBar(Composite parent)
	{
		super.createButtonsForButtonBar(parent);
		enableOKButton();
	}
	
	private void enableOKButton()
	{
		result = mainControl.getResult();
		getButton(IDialogConstants.OK_ID).setEnabled(result != null);
	}
	
	public void selectionChanged(SelectionChangedEvent event)
	{
		enableOKButton();
	}
	
	public ITaskProperty getResult()
	{
		return result;
	}
}
