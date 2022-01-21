package com.scapatech.testeditor.widgets.taskbench.generic.editors;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;

import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;

public class DescriptionEditor extends ElementEditor
{
    public DescriptionEditor(Composite parent, TEMElement element, ScapaTreeSection section, String text)
    {
        super(parent, element, section);
        
		Text executeText = new Text(centerPanel, SWT.FULL_SELECTION | SWT.MULTI | SWT.WRAP | SWT.READ_ONLY);
		executeText.setText(text);
		executeText.setBackground(getBackground());
		
		setMinHeight(100);
		
		setContent(content);
    }
}
