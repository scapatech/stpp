package com.scapatech.testeditor.widgets.taskbench.generic.widgets;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;

public class GrabbingTitlePanel extends TitlePanel 
{
	public GrabbingTitlePanel(Composite parent, String title)
	{
		super(parent, title);
		
		if (label != null && !label.isDisposed())
			label.dispose();
		
		setBackground(parent.getBackground());

		setLayout(new GridLayout());
		
		label = new Label(this, SWT.NONE);
		label.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		label.setText(title);
		label.setForeground(getShell().getDisplay().getSystemColor(SWT.COLOR_DARK_GRAY));
		label.setBackground(getBackground());
	}
}