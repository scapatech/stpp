package com.scapatech.testeditor.widgets.testcomponent.taskproperties;

import org.eclipse.jface.viewers.DialogCellEditor;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;

public 	class BigTextCellEditor extends DialogCellEditor
{
	String name;
	
	public BigTextCellEditor(Composite parent, String name) 
	{
		super(parent, SWT.NONE);
		
		this.name = name;
	}
	
	protected Object openDialogBox(Control cellEditorWindow)
	{
		BigTextDialog dialog = new BigTextDialog(getControl().getShell(), name, (String)getValue());
		
		dialog.open();
		
		return dialog.getResult();
	}
}
