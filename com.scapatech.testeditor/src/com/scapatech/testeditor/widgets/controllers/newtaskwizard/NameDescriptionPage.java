package com.scapatech.testeditor.widgets.controllers.newtaskwizard;

import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

public class NameDescriptionPage extends WizardPage
{
	Text nameText, descText;
	
	protected NameDescriptionPage(String pageName)
	{
		super(pageName);
	}

	public void createControl(Composite parent) 
	{
		Composite editor = new Composite(parent, SWT.NONE);
		
		editor.setLayout(new GridLayout(2, false));
		
		Label label = new Label(editor, SWT.NONE);
		label.setText("Name");
		
		nameText = new Text(editor, SWT.BORDER);
		nameText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		Composite descComposite = new Composite(editor, SWT.NONE);
		descComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridData)descComposite.getLayoutData()).horizontalSpan = 2;
		descComposite.setLayout(new GridLayout());
		
		label = new Label(descComposite, SWT.NONE);
		label.setText("Description");
		
		descText = new Text(descComposite, SWT.BORDER | SWT.MULTI | SWT.WRAP);
		descText.setLayoutData(new GridData(GridData.FILL_BOTH));

		setControl(editor);
	}
	
	public String getTaskName()
	{
		return nameText.getText();
	}
	
	public String getTaskDescription()
	{
		return descText.getText();
	}
	
	public void setNameAndDescription(String name, String description)
	{
		nameText.setText(name);
		descText.setText(description);
	}
}
