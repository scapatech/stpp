package com.scapatech.actions.ThinClient.taskui.properties;

import org.eclipse.jface.viewers.DialogCellEditor;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;

public 	class ConnectionFileCellEditor extends DialogCellEditor
{
	public ConnectionFileCellEditor(Composite parent) 
	{
		super(parent, SWT.NONE);
	}
	
	protected Object openDialogBox(Control cellEditorWindow)
	{
		ConnectionFileDialog dialog = new ConnectionFileDialog(getControl().getShell());
		
		dialog.open();
		
		return dialog.getResult();
	}
	
	class ConnectionFileDialog extends PersistedBoundsDialog
	{
		ConnectionFileWidget widget;
		String result = (String)getValue();
		
		public ConnectionFileDialog(Shell shell)
		{
			super(shell, null);
		}

		public Control createDialogArea(Composite parent)
		{
			getShell().setText("Connection File");
			
			Composite composite = (Composite) super.createDialogArea(parent);
			
			composite.setLayout(new GridLayout());
			
			try
			{
				widget = new ConnectionFileWidget(composite);
				widget.setLayoutData(new GridData(GridData.FILL_BOTH));
				((GridData)widget.getLayoutData()).widthHint = 450;
				((GridData)widget.getLayoutData()).heightHint = 250;

				widget.setText(result);
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
			
			return composite;
		}
		
		public void okPressed()
		{
			result = widget.getText();
			
			super.okPressed();
		}

		public String getResult()
		{
			return result;
		}
	}
}
