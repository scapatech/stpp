package com.scapatech.testeditor.widgets.controllers;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;

import com.scapatech.testeditor.models.dirtiable.IEditorFrame;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;

public class ChildrenWidget extends Composite
{
	ChildrenTable table;
	
	public ChildrenWidget(Composite parent, IEditorFrame parentEditorFrame)
	{
		super(parent, SWT.NONE);
		
		setLayout(new GridLayout());
		//((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).verticalSpacing = 0;
		
		Label containsLabel = new Label(this, SWT.NONE);
		containsLabel.setText("Contains");
		containsLabel.setForeground(getShell().getDisplay().getSystemColor(SWT.COLOR_DARK_GRAY));
		containsLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		table = new ChildrenTable(this, parentEditorFrame);
		table.setLayoutData(new GridData(GridData.FILL_BOTH));
	}
	
	public void setElement(CtmElement element)
	{
		table.setElement(element);
	}
}
