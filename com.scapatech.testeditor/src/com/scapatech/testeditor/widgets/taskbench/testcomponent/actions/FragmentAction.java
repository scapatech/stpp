package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMStringFragment;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;

import org.eclipse.jface.viewers.StructuredSelection;

public class FragmentAction extends TestSuiteElementAction
{
	public FragmentAction(TEMTestComponentElement usecaseElement, ScapaTreeSection section)
	{
		super(usecaseElement, TestEditorPlugin.getString("FRAGMENT_ACTION_FRAGMENT"), TestEditorPlugin.getString("FRAGMENT_ACTION_FRAGMENT"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_COMPLEX), section);
		
		if (usecaseElement instanceof TEMData)
		{
			if (((TEMData)usecaseElement).hasChildren())
			{
				//setText("De-Fragment");
				setText(TestEditorPlugin.getString("FRAGMENT_ACTION_DE_FRAGMENT"));
				//setToolTipText("De-Fragment");
				setToolTipText(TestEditorPlugin.getString("FRAGMENT_ACTION_DE_FRAGMENT"));
			}
		}
		else if (usecaseElement instanceof TEMStringFragment)
		{
			//setText("Insert New Fragment");
			setText(TestEditorPlugin.getString("GENERIC_TEXT_INSERT_FRAGMENT"));
			//setToolTipText("Insert New Fragment");
			setToolTipText(TestEditorPlugin.getString("GENERIC_TEXT_INSERT_FRAGMENT"));
		}
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Inserting a new Fragmet");
		section.setWaitCursor(true);
		
		if (testSuiteElement instanceof TEMData)
		{
			((TEMData)testSuiteElement).fragment();
			section.getViewer().refresh(testSuiteElement);
		}
		else if (testSuiteElement instanceof TEMStringFragment)
		{
			((TEMStringFragment)testSuiteElement).fragment();
			section.getViewer().refresh(((TEMStringFragment)testSuiteElement).getData());
		}
		section.markDirty();
		section.getViewer().setSelection(new StructuredSelection(testSuiteElement));
		
		section.setWaitCursor(false);
	}
}
