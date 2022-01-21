package com.scapatech.testeditor.widgets.testcomponent.taskproperties.fragments;

import org.eclipse.jface.viewers.DialogCellEditor;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataTextProperty;
import com.scapatech.utils.document.DocumentHelperException;

public 	class FragmentedCellEditor extends DialogCellEditor
{
	public FragmentedCellEditor(Composite parent) 
	{
		super(parent, SWT.NONE);
	}
	
	protected Object openDialogBox(Control cellEditorWindow)
	{
		DataTextProperty clone = ((DataTextProperty)getValue()).clone();
		
		FragmentsDialog dialog = new FragmentsDialog(getControl().getShell(), clone);
		dialog.open();
		
		if (dialog.getReturnCode() == FragmentsDialog.OK)
		{
			try
			{
				((DataTextProperty)getValue()).getTaskProperty().getData().setDomElement(clone.getTaskProperty().getData().getDomElement());
			}
			catch (DocumentHelperException e){e.printStackTrace();}
			catch (TEMInvalidTestException e){e.printStackTrace();}
		}
		
		return getValue();
	}
}
