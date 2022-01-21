package com.scapatech.testeditor.widgets.taskbench.generic.widgets;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;

public class TitlePanel extends Composite 
{
	protected Label label;
	Control titleControl;
	
	public TitlePanel(Composite parent, String title)
	{
		this(parent, title, null);
	}
	
	public TitlePanel(Composite parent, String title, Image image)
	{
		super(parent, SWT.NONE);
		
		setBackground(parent.getBackground());
		//setBackground(new Color(getShell().getDisplay(), new RGB(202, 172, 218)));
		setLayout(new GridLayout(2, false));
		((GridLayout)getLayout()).marginHeight = 0;
		//((GridLayout)getLayout()).marginWidth = 0;

		if (image != null)
		{
			titleControl = new Composite(this, SWT.NONE);
			((Composite)titleControl).setLayout(new GridLayout(2,false));
			((GridLayout)((Composite)titleControl).getLayout()).marginHeight = 0;
			((GridLayout)((Composite)titleControl).getLayout()).marginWidth = 0;
			
			Label imageLabel = new Label((Composite)titleControl, SWT.NONE);
			imageLabel.setImage(image);
			imageLabel.setLayoutData(new GridData());
			imageLabel.setBackground(getBackground());
			
			label = new Label((Composite)titleControl, SWT.NONE);
			label.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		}
		else
		{
			label = new Label(this, SWT.NONE);			
			//label.setLayoutData(new GridData());
			
			titleControl = label;
		}
		
		titleControl.setLayoutData(new GridData());
		
		label.setText(title);
		label.setBackground(getBackground());
		
		Control [] controls = getParent().getChildren();
		
		int width = 20;
		for (int pass=0; pass<2; pass++)
		{
			for (int i=0; i<controls.length; i++)
			{
				if (controls[i] instanceof TitlePanel)
				{
					Control c = ((TitlePanel)controls[i]).getTitleControl();
					
					if (c != null && !c.isDisposed())
					{
						if (pass == 0)
						{
							int w = c.computeSize(SWT.DEFAULT, SWT.DEFAULT).x;
							
							if (w>width)
								width = w;
						}
						else
						{
							((GridData)c.getLayoutData()).widthHint = width;
						}
					}
				}
			}
		}
	}
	
	public Label getLabel()
	{
		return label;
	}
	
	public Control getTitleControl()
	{
		return titleControl;
	}
}