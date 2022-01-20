package com.scapatech.mediator.ThinClient;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;

public class ThreePanelTitleComposite extends Composite
{
	static final int LABEL_WIDTH = 130;
	static final int LEFT_WIDTH = 15;
	static final int RIGHT_WIDTH = 20;
	
	public static final int LEFT = 0;
	public static final int MIDDLE = 1;
	public static final int RIGHT = 2;
	
	Composite [] composites = new Composite[3];
	
	public ThreePanelTitleComposite(Composite parent, String title)
	{
		super(parent, SWT.NONE);
		
		setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		setLayout(new GridLayout(4, false));
		((GridLayout)getLayout()).marginHeight = 0;			
		((GridLayout)getLayout()).marginWidth = 0;
		
		//setBackground(Display.getDefault().getSystemColor(SWT.COLOR_YELLOW));			
		
		Label label = new Label(this, SWT.NONE);
		label.setText(title);
		label.setAlignment(SWT.RIGHT);
		label.setLayoutData(new GridData());
		((GridData)label.getLayoutData()).widthHint = LABEL_WIDTH;
		
		for (int i=0; i<composites.length; i++)
		{
			composites[i] = new Composite(this, SWT.NONE);
			
			//composites[i].setBackground(Display.getDefault().getSystemColor(SWT.COLOR_BLUE));
			
			composites[i].setLayout(new GridLayout());
			((GridLayout)composites[i].getLayout()).marginHeight = 0;
			((GridLayout)composites[i].getLayout()).marginWidth = 0;
			((GridLayout)composites[i].getLayout()).verticalSpacing = 0;
			
			composites[i].setLayoutData(new GridData());
			
			// This thin little sliver of a composite forces the LEFT and RIGHT
			// composites to always have particular minimum widths 
			Composite layoutForcer = new Composite(composites[i], SWT.NONE);
			layoutForcer.setLayoutData(new GridData());
			((GridData)layoutForcer.getLayoutData()).heightHint = 1;
			if (i == LEFT) ((GridData)layoutForcer.getLayoutData()).widthHint = LEFT_WIDTH;
			if (i == RIGHT) ((GridData)layoutForcer.getLayoutData()).widthHint = RIGHT_WIDTH;
			
			// The MIDDLE composite is configured to use all remaining available horizontal space
			if (i == MIDDLE)
			{
				((GridData)composites[MIDDLE].getLayoutData()).horizontalAlignment = GridData.FILL;				
				((GridData)composites[MIDDLE].getLayoutData()).grabExcessHorizontalSpace = true;
			}
		}
	}
	
	public Composite getComposite(int i)
	{
		return composites[i];
	}
}