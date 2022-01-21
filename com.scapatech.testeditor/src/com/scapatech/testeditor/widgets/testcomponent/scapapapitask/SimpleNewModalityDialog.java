package com.scapatech.testeditor.widgets.testcomponent.scapapapitask;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.widgets.ConnectorsList;
import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;
import com.scapatech.utils.HexData;

public class SimpleNewModalityDialog extends PersistedBoundsDialog
{
	String title = TestEditorPlugin.getString("NEW_COMPONENT");
	
	ArrayList<String> existingComponentNames = new ArrayList<String>();
	Text nameText;
	ConnectorsList connectorsList;
	
	String name;
	String task;
	
	public SimpleNewModalityDialog(Shell shell, ArrayList<String> modalityNames)
	{
		this(shell, null, modalityNames);
	}
	
	public SimpleNewModalityDialog(Shell shell, String title, ArrayList<String> modalityNames) 
	{
		super(shell);
		if (title != null)
			this.title = title;
		existingComponentNames = modalityNames;
	}
	
	public Control createDialogArea(Composite parent)
	{
		getShell().setText(title);
		
		Composite composite = (Composite)super.createDialogArea(parent);
		composite.setLayout(new GridLayout(2, false));
		
		Label label = new Label(composite, SWT.NONE);
		label.setText("Name");
		
		nameText = new Text(composite, SWT.BORDER);
		nameText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		connectorsList = new ConnectorsList(composite);
		connectorsList.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridData)connectorsList.getLayoutData()).horizontalSpan = 2;
		
		return composite;
	}
	
	public String getTestComponentName()
	{
		return name;
	}
	
	public String getTestComponent()
	{
		return task;
	}
	
	public void okPressed()
	{
		name = nameText.getText();
		
		if (name.length() > 0)
		{
			if (!existingComponentNames.contains(name))
			{
				task = HexData.stringToHexString(connectorsList.getTask());
				super.okPressed();
			}
			else
				MessageDialog.openError(getShell(), title, "Component name '" + name + "' is already used");
		}
		else
			MessageDialog.openError(getShell(), title, "Component name is empty");
	}
}
