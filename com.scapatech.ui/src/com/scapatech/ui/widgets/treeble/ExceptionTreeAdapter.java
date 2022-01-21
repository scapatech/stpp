package com.scapatech.ui.widgets.treeble;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.StackLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.PlatformUI;

public abstract class ExceptionTreeAdapter extends TreeAdapter
{
	Composite composite;
	StackLayout stackLayout;
	Composite problemComposite; 
	Label problemImageLabel, problemMessageLabel;

	public ExceptionTreeAdapter(Composite parent)
	{
		super(parent);
	}

	public ExceptionTreeAdapter(Composite parent, int style)
	{
		super(parent, style);
	}

	protected void constructViewer(Composite parent, int style)
	{
		composite = new Composite(parent, SWT.NONE);
		stackLayout = new StackLayout();
		composite.setLayout(stackLayout);
		
		problemComposite = new Composite(composite, SWT.NONE);
		problemComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_DARK_SHADOW));
		problemComposite.setLayout(new GridLayout(2,false));

		problemImageLabel = new Label(problemComposite, SWT.NONE);
		problemImageLabel.setBackground(problemComposite.getBackground());
		problemImageLabel.setImage(PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJS_ERROR_TSK));
		problemImageLabel.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));
		
		problemMessageLabel = new Label(problemComposite, SWT.WRAP);
		problemMessageLabel.setLayoutData(new GridData(GridData.FILL_BOTH));
		problemMessageLabel.setBackground(problemComposite.getBackground());
		problemMessageLabel.setForeground(Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_DARK_SHADOW));
		
		super.constructViewer(composite, style);
	}
	
	public void configure()
	{
		TreebleModelException e = getException();
		
		if (e == null)
		{
			stackLayout.topControl = getTreeViewer().getTree();
		
			composite.layout(true);
		
			super.configure();
		}
		else
		{
			stackLayout.topControl = problemComposite;
			composite.layout();
			
			switch (e.getNature())
			{
				case TreebleModelException.ERROR:
					problemComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_DARK_SHADOW));
					problemMessageLabel.setForeground(Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_LIGHT_SHADOW));
					problemImageLabel.setImage(PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJS_ERROR_TSK));
					break;
				case TreebleModelException.WARNING:
					problemComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_BACKGROUND));
					problemMessageLabel.setForeground(Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_FOREGROUND));
					problemImageLabel.setImage(PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJS_WARN_TSK));
					break;
				case TreebleModelException.INFO:
					problemComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_INFO_BACKGROUND));
					problemMessageLabel.setForeground(Display.getDefault().getSystemColor(SWT.COLOR_INFO_FOREGROUND));
					problemImageLabel.setImage(PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJS_INFO_TSK));
					break;
			}
			
			problemMessageLabel.setBackground(problemComposite.getBackground());
			problemImageLabel.setBackground(problemComposite.getBackground());
			
			problemMessageLabel.setText(e.getMessage());
		}
	}
	
	protected TreebleModelException getException()
	{
		return null;
	}
}
