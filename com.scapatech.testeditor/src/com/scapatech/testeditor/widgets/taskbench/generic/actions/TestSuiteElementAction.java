package com.scapatech.testeditor.widgets.taskbench.generic.actions;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.resource.ImageDescriptor;

import org.eclipse.swt.widgets.Shell;
import java.util.ArrayList;
import java.util.HashMap;

public abstract class TestSuiteElementAction extends Action
{
	protected TEMElement testSuiteElement;
	protected ScapaTreeSection section;
	protected static ArrayList names = new ArrayList();
	protected static ArrayList descriptions = new ArrayList();
	protected static HashMap additionalData = new HashMap();
		
	protected TestSuiteElementAction()
	{
		super();
	}
	
	protected TestSuiteElementAction(TEMElement testSuiteElement, String text, String tooltip, ImageDescriptor imageDescriptor, ScapaTreeSection section)
	{
		super(text);
				
		this.section = section;
		this.testSuiteElement = testSuiteElement;
		
		setToolTipText(tooltip);
		setImageDescriptor(imageDescriptor);			
	}
	
	public TEMElement getTestSuiteElement()
	{
		return testSuiteElement;
	}
	
	public Shell getShell()
	{
		return section.getViewer().getControl().getShell();
	}
}
