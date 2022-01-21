package com.scapatech.testeditor.widgets.taskbench.testcase;

import org.eclipse.jface.viewers.ITreeContentProvider;
import org.eclipse.jface.viewers.LabelProvider;
import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.testeditmodel.testcase.TEMTestCaseElement;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCasesContainerTest;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.testeditor.TestSuiteLabels;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;

public abstract class TestCasesTreeModel extends LabelProvider implements ITreeContentProvider
{
	protected TEMTestCasesContainerTest test;
	
	protected ScapaTreeSection section;
	
	public TestCasesTreeModel()
	{
		super();	
	}
	
	public TestCasesTreeModel(ScapaTreeSection parent)
	{
		section = parent;
	}
	
	public ScapaTreeSection getSection()
	{
		return section;	
	}	
	
	public TEMTestCasesContainerTest getTest()
	{
		return test;
	}

	public Object[] getElements(Object inputElement)
	{
		return new Object[]{test};
		//return test.getChildren();
	}

	public Object getParent(Object element)
	{
		return ((TEMTestCaseElement)element).getParent();
	}
	
	public boolean hasChildren(Object element)
	{
		return ((TEMTestCaseElement)element).hasChildren();
	}
	
	public Object[] getChildren(Object element)
	{
		return ((TEMTestCaseElement)element).getChildren();
	}
	
	public Image getImage(Object element)
	{
		return TestSuiteImages.getImage((TEMTestCaseElement)element);
	}
	
	public String getText(Object element)
	{
		return TestSuiteLabels.getLabel((TEMTestCaseElement)element, false);
	}
	
	public boolean isLabelProperty(Object element, String property)
	{
		return true;
	}

	public void dispose()
	{
		TestEditorPlugin.DBG.info("Disposing of the Macros Tree Model");
	}
}
