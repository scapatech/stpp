package com.scapatech.testeditor.widgets.testcomponent.scapapapitask.properties;

import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.testeditor.widgets.testcomponent.scapapapitask.model.SptTestComponent;
import com.scapatech.testeditor.widgets.testcomponent.scapapapitask.model.SptTest;
import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;

public class SptTestComponentPropertiesDialog extends PersistedBoundsDialog
{
	String id = "TestbenchTestComponentPropertiesDialog";
	
	SptTest test;
	SptTestComponent modality;
	
	SptTestComponentPropertiesTabFolder propertiesWidget;
	
	public SptTestComponentPropertiesDialog(Shell shell, SptTest test, SptTestComponent modality)
	{
		super(shell);
		this.test = test;
		this.modality = modality;
	}

	public Control createDialogArea(Composite parent)
	{
		getShell().setText(modality.getName());
		
		Composite composite = (Composite)super.createDialogArea(parent);
		composite.setLayout(new FillLayout());
		
		propertiesWidget = new SptTestComponentPropertiesTabFolder(composite, test, modality, id);
		
		return composite;
	}
	
	public void okPressed()
	{
		propertiesWidget.apply();
		
		super.okPressed();
	}
}
