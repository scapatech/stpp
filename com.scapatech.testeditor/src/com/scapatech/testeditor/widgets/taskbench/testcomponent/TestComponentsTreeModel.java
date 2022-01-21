package com.scapatech.testeditor.widgets.taskbench.testcomponent;

import org.eclipse.jface.viewers.ITreeContentProvider;
import org.eclipse.jface.viewers.LabelProvider;
import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.testeditmodel.testcase.TEMTestCaseElement;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.testeditor.TestSuiteLabels;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;

public abstract class TestComponentsTreeModel extends LabelProvider implements ITreeContentProvider
{
	protected TEMTestComponentsContainerTest test;
	
	protected ScapaTreeSection section;
	
	public TestComponentsTreeModel(ScapaTreeSection section)
	{
		if (TestEditorPlugin.DBG.check("testsuite_constructors"))
			TestEditorPlugin.DBG.info("Test Components Tree Model constructor");
		
		this.section = section;
	}
	
	
	public ScapaTreeSection getSection()
	{
		return section;	
	}
	
	protected void initialisePresentationModel(TEMTestComponentElement element)
	{
		TEMTestComponentElement tmp = element;
		
		if (tmp.hasPresentationChildren())
		{
			Object [] kids = tmp.getPresentationChildren();

			for(int i=0; i<kids.length; i++)
				initialisePresentationModel((TEMTestComponentElement)kids[i]);
		}
	}
	
	public TEMTestComponentsContainerTest getTest()
	{
		return test;
	}

	public Object[] getElements(Object inputElement)
	{
		return new Object[]{test};
	}

	public Object getParent(Object element)
	{
		return ((TEMTestComponentElement)element).getPresentationParent();
	}
	
	public boolean hasChildren(Object element)
	{
		return ((TEMTestComponentElement)element).hasPresentationChildren();
	}
	
	public Object[] getChildren(Object element)
	{
		return ((TEMTestComponentElement)element).getPresentationChildren();
	}
	
	public Image getImage(Object element)
	{
		return TestSuiteImages.getImage((TEMTestComponentElement)element);
	}
	
	public String getText(Object element)
	{
		return TestSuiteLabels.getLabel((TEMTestComponentElement)element, false);
	}
	
	public String getElementPath(Object element)
	{
		String path = "";
		
		if (!(element instanceof TEMTestComponent))
		{
			path = getText(element);
			
			TEMTestComponentElement parent = (TEMTestComponentElement)((TEMTestComponentElement)element).getPresentationParent();
			
			while (parent != null && !(parent instanceof TEMTestComponent))
			{
				path = getText(parent) + "\\" + path;
				parent = (TEMTestComponentElement)((TEMTestComponentElement)parent).getPresentationParent();
			}
		}
				
		return path;
	}
	
	public boolean isLabelProperty(Object element, String property)
	{
		return true;
	}
	
	public void dispose()
	{
		if (TestEditorPlugin.DBG.check("testsuite_constructors"))
			TestEditorPlugin.DBG.info("Test Cases Tree Model dispose");
	}
}
