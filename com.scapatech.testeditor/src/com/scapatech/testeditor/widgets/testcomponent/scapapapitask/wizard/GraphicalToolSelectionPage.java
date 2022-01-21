package com.scapatech.testeditor.widgets.testcomponent.scapapapitask.wizard;

import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;

public class GraphicalToolSelectionPage extends WizardPage
{
	protected GraphicalToolSelectionPage(String pageName)
	{
		super(pageName);
	}

	public void createControl(Composite parent) 
	{
		Label label = new Label(parent, SWT.NONE);
		label.setText("Not yet available");
		
		setControl(label);
	}
}
