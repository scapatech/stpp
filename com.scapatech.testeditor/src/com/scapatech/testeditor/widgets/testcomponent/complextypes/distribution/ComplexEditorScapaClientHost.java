package com.scapatech.testeditor.widgets.testcomponent.complextypes.distribution;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

public class ComplexEditorScapaClientHost extends Composite
{
	Text hostText, portText;
	
	public ComplexEditorScapaClientHost(Composite parent)
	{
		super(parent, SWT.NONE);
		
		setLayout(new GridLayout(3, false));
		
		hostText = new Text(this, SWT.BORDER);
		hostText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		Label label = new Label(this, SWT.NONE);
		label.setText("Port:");
		
		portText = new Text(this, SWT.BORDER);
	}
	
	public void setHost(String scapaClientHost)
	{
		hostText.setText(scapaClientHost);
	}
}
