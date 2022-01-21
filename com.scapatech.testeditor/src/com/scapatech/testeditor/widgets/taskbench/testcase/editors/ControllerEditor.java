package com.scapatech.testeditor.widgets.taskbench.testcase.editors;

import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.distribution.TEMScapaController;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;

public class ControllerEditor extends ElementEditor implements DistributionPollee
{
	ControllerComposite cc;
	
    public ControllerEditor(Composite parent, TEMScapaController scapaController, ScapaTreeSection section) throws TEMInvalidTestException
    {
        super(parent, scapaController, section);

        cc = new ControllerComposite(centerPanel, scapaController, false, this);
        
		setMinHeight(175);
		setContent(content);
    }
    
    public void refreshUI()
    {
    	cc.refreshUI();
    }
    
    public void reset()
    {
    	cc.reset();
    }
}
