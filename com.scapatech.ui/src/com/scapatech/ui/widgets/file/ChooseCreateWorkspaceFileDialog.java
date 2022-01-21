package com.scapatech.ui.widgets.file;

import org.eclipse.core.resources.IFile;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;

public class ChooseCreateWorkspaceFileDialog extends PersistedBoundsDialog implements FileValidatee
{
	ChooseCreateWorkspaceFileUI ui;
	
	String extension = null;
	String extensionDescription = null;
	
	String title;
	String description;
	
	IFile selection;
	
	public ChooseCreateWorkspaceFileDialog(Shell shell, String title, String description, String extension, String extensionDescription, IFile initialSelection)
	{
		super(shell);

		this.extension = extension;
		this.extensionDescription = extensionDescription;
		this.title = title;
		this.description = description;
		this.selection = initialSelection;
	}

	public Control createDialogArea(Composite parent)
	{
		getShell().setText(title);
		
		Composite composite = (Composite) super.createDialogArea(parent);
		
		composite.setLayout(new GridLayout());
		
		ui = new ChooseCreateWorkspaceFileUI(composite, this, description, extension, extensionDescription, selection);
		ui.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridData)ui.getLayoutData()).widthHint = 450;
		((GridData)ui.getLayoutData()).heightHint = 250;

		return composite;
	}
	
	public void setValid(boolean valid)
	{
		Button okButton = getButton(IDialogConstants.OK_ID);
		
		if (okButton != null && !okButton.isDisposed())
			okButton.setEnabled(valid);
	}
	
	public void okPressed()
	{
		selection = ui.getFile();
		
		super.okPressed();
	}
	
	public IFile getResult()
	{
		return selection;
	}
}

