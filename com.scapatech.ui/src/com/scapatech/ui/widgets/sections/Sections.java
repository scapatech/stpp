package com.scapatech.ui.widgets.sections;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.SashForm;
import org.eclipse.swt.custom.ScrolledComposite;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;

public class Sections extends Composite
{
	String id = Sections.class.getName();
	
	ScrolledComposite scrolledComposite;
	SectionedForm sectionedForm;
	
	private Sections(Composite parent)
	{
		super(parent, SWT.NONE);

		setLayout(new GridLayout());
		((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).marginLeft = 3;
		
		scrolledComposite = new ScrolledComposite(this, SWT.H_SCROLL | SWT.V_SCROLL);
	    scrolledComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
	    scrolledComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_RED));
	    
	    scrolledComposite.setMinWidth(250);
	    scrolledComposite.setMinHeight(400);
	    scrolledComposite.setExpandHorizontal(true);
	    scrolledComposite.setExpandVertical(true);
	}

	public Sections(Composite parent, String uniqueSettingsId)
	{
		this(parent);
		
		sectionedForm = new SectionedForm(scrolledComposite, uniqueSettingsId, new boolean[]{true, false, false, true, false});
		
		scrolledComposite.setContent(sectionedForm);
	}
	
	public SectionedForm getSectionedForm()
	{
		return sectionedForm;
	}
	
	public void itemsAdded()
	{
		getSectionedForm().sashesAdded();
	}
	
	public SashForm getSashForm()
	{
		return getSectionedForm().getSashForm();
	}
}
