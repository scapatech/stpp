package com.scapatech.testeditor.widgets.testcomponent.taskproperties.variance;

import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.ParameterEditor;
import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;

public 	class EditParameterDialog extends PersistedBoundsDialog
{
	ScapaJapiController cntrlr;
	TEMParameter parameter;
	
	public EditParameterDialog(Shell shell, TEMParameter parameter, ScapaJapiController cntrlr)
	{
		super(shell);
		
		this.parameter = parameter;
		
		this.cntrlr = cntrlr;
	}

	public Control createDialogArea(Composite parent)
	{
		Composite composite = (Composite) super.createDialogArea(parent);
		composite.setLayout(new GridLayout());
		
		getShell().setText("Edit Parameter");
		
		try
		{
			ParameterEditor ui = new ParameterEditor(composite, parameter, cntrlr, false);
			ui.setLayoutData(new GridData(GridData.FILL_BOTH));
		}
		catch (Exception x){x.printStackTrace();}
		
		return composite;
	}
}
