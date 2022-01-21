package com.scapatech.testeditor.widgets.testcomponent.scapapapitask.wizard;

import java.io.File;

import org.eclipse.jface.wizard.IWizardPage;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

import com.scapatech.ui.widgets.file.FileSelection;

public class FileSelectionPage extends WizardPage
{
	Button button;
	Text text;
	
	protected FileSelectionPage(String pageName) 
	{
		super(pageName);
	}

	public void createControl(Composite parent) 
	{
		Composite composite = new Composite(parent, SWT.NONE);
		composite.setLayout(new GridLayout(3,false));
		
		Label label = new Label(composite, SWT.NONE);
		label.setText("Select Task File:");
		
		text = new Text(composite, SWT.BORDER);
		text.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		button = new Button(composite, SWT.PUSH);
		button.setText("...");
		button.addSelectionListener(new NewFilePageSelectionListener());
		
		setControl(composite);
	}
	
	class NewFilePageSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			if (e.getSource() == button)
			{
				File f = FileSelection.chooseLocalFile(getShell(), null, "Task File", new String[]{"task"}, null);
				
				if (f != null)
					text.setText(f.getPath());
			}
		}
	}
	
	public IWizardPage getNextPage()
	{
		return getWizard().getNextPage(this);
	}

	public String getTaskFilePath()
	{
		return text.getText();
	}
}
