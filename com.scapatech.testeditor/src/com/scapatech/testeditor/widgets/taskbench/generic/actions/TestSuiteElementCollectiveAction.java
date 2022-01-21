package com.scapatech.testeditor.widgets.taskbench.generic.actions;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;

import org.eclipse.jface.resource.ImageDescriptor;
import java.util.ArrayList;

public abstract class TestSuiteElementCollectiveAction extends TestSuiteElementAction
{
	protected ArrayList testSuiteElements = new ArrayList();
	
	public TestSuiteElementCollectiveAction()
	{
		super();
	}
	
	public TestSuiteElementCollectiveAction(TEMElement testSuiteElement, String text, String tooltip, ImageDescriptor imageDescriptor, ScapaTreeSection section)
	{
		super(testSuiteElement, text, tooltip, imageDescriptor, section);
		
		testSuiteElements.add(testSuiteElement);
	}
	
	public void addTestSuiteElement(TEMElement testSuiteElement)
	{
		testSuiteElements.add(testSuiteElement);
	}
}