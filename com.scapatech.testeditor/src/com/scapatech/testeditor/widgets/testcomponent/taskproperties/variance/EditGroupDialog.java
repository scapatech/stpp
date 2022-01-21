package com.scapatech.testeditor.widgets.testcomponent.taskproperties.variance;

import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.GroupEditor;
import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;

public 	class EditGroupDialog extends PersistedBoundsDialog
{
	TEMGroup group;
	
	public EditGroupDialog(Shell shell, TEMGroup group)
	{
		super(shell);
		
		this.group = group;
	}

	public Control createDialogArea(Composite parent)
	{
		Composite composite = (Composite) super.createDialogArea(parent);
		composite.setLayout(new GridLayout());
		
		getShell().setText("Edit Group");
		
		try
		{
			GroupEditor groupEditor = new GroupEditor(composite, group, null, false);
			groupEditor.setLayoutData(new GridData(GridData.FILL_BOTH));
		}
		catch (TEMInvalidTestException e)
		{
			e.printStackTrace();
		}
		
		return composite;
	}
}
