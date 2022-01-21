package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMStringFragment;
import com.scapatech.testeditor.TestEditorImageManager;
import org.eclipse.jface.viewers.StructuredSelection;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;

public class NewFragmentAction extends TestSuiteElementAction
{
	public NewFragmentAction(TEMTestComponentElement usecaseElement, ScapaTreeSection section)
	{
		super(usecaseElement, TestEditorPlugin.getString("NEW_FRAGMENT_ACTION_ADD"), TestEditorPlugin.getString("NEW_FRAGMENT_ACTION_ADD"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_INSTRING), section);
		
		if (usecaseElement instanceof TEMStringFragment)
		{	
			setText(TestEditorPlugin.getString("GENERIC_TEXT_INSERT_FRAGMENT"));
			setToolTipText(TestEditorPlugin.getString("GENERIC_TEXT_INSERT_FRAGMENT"));
		}
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Creating a new Fragmet element");
		section.setWaitCursor(true);
		
		if (testSuiteElement instanceof TEMData)
		{
			((TEMData)testSuiteElement).addNewFragment();
			section.getViewer().refresh(testSuiteElement);
		}
		else if (testSuiteElement instanceof TEMStringFragment)
		{
			((TEMStringFragment)testSuiteElement).insertNewFragment();
			section.getViewer().refresh(((TEMStringFragment)testSuiteElement).getData());
		}
		section.markDirty();
		section.getViewer().setSelection(new StructuredSelection(testSuiteElement));
		
		section.setWaitCursor(false);
	}
}
