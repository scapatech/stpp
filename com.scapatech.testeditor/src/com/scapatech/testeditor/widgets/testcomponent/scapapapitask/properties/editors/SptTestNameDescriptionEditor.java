package com.scapatech.testeditor.widgets.testcomponent.scapapapitask.properties.editors;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.testeditor.widgets.testcomponent.scapapapitask.model.SptTestComponent;

public class SptTestNameDescriptionEditor extends Composite
{
	Text nameText, descText;
	
	SptTestComponent modality;
	
	public SptTestNameDescriptionEditor(Composite parent, SptTestComponent modality)
	{
		super(parent, SWT.NONE);

		setLayout(new GridLayout(2, false));
		
		Label label = new Label(this, SWT.NONE);
		label.setText("Name");
		
		nameText = new Text(this, SWT.BORDER);
		nameText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		Composite descComposite = new Composite(this, SWT.NONE);
		descComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridData)descComposite.getLayoutData()).horizontalSpan = 2;
		descComposite.setLayout(new GridLayout());
		
		label = new Label(descComposite, SWT.NONE);
		label.setText("Description");
		
		descText = new Text(descComposite, SWT.BORDER | SWT.MULTI | SWT.WRAP);
		descText.setLayoutData(new GridData(GridData.FILL_BOTH));

		if (modality != null)
		{
			nameText.setText(modality.getName());
			//descText.setText(modality.getUIProperty(TestbenchModality.DESCRIPTION_STDPROP).getValueAsString());
		}
		
		this.modality = modality;
	}
	
	public String getEditName()
	{
		return nameText.getText();
	}
	
	public String getEditDescription()
	{
		return descText.getText();
	}
	
	public void apply()
	{
		try
		{
			modality.setName(getEditName());
			//modality.getUIProperty(TestbenchModality.DESCRIPTION_STDPROP).setValueFromString(getEditDescription());
		}
		catch (TEMInvalidTestException e)
		{
			e.printStackTrace();
		}
	}
}
