package com.scapatech.testeditor.widgets.controllers.runwidget.actions.wizard;

import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

import com.scapatech.utils.Utilities;

public class BigTextWizardPage extends WizardPage
{
	String miniTitle;
	String content;
	
	public BigTextWizardPage(String pageName, String title, String description, String miniTitle, String content)
	{
		super(pageName);
		
		setTitle(title);
		setDescription(description);
		
		this.miniTitle = miniTitle;
		this.content = content;
	}

	public void createControl(Composite parent)
	{
		Composite composite = new Composite(parent, SWT.NONE);
		composite.setLayout(new GridLayout());
		((GridLayout)composite.getLayout()).marginWidth = 0;
		((GridLayout)composite.getLayout()).marginHeight = 0;
		
		if (!Utilities.isBlank(miniTitle))
		{
			Label label = new Label(composite, SWT.NONE);
			label.setText(miniTitle);
		}

		Text text = new Text(composite, SWT.BORDER | SWT.MULTI | SWT.V_SCROLL | SWT.H_SCROLL);
		text.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridData)text.getLayoutData()).widthHint = 500;
		((GridData)text.getLayoutData()).heightHint = 500;
		
		text.setText(content);
		
		setControl(composite);
	}
}
