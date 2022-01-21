package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import org.eclipse.jface.viewers.StructuredSelection;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;

public class SetTimersTreeViewAction extends TestSuiteElementAction
{
	public SetTimersTreeViewAction(TEMElement testSuiteElement, ScapaTreeSection section)
	{
		super(testSuiteElement, TestEditorPlugin.getString("TIMERS_PRESENTATION_PREFERENCE_TREE"), TestEditorPlugin.getString("TIMERS_PRESENTATION_PREFERENCE_TREE_DESC"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_SUBSEQUENCE), section);
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Set Timers Tree View");
		
		section.setWaitCursor(true);

		if (testSuiteElement instanceof TEMExecuteSection)
		{
			((TEMExecuteSection)testSuiteElement).setTimerPresentationPreference(true);
		}
		else if (testSuiteElement instanceof TEMExecute)
		{
			((TEMExecute)testSuiteElement).setTimerPresentationPreference(true);
		}
		
		section.getViewer().refresh(testSuiteElement);
		section.getViewer().setSelection(new StructuredSelection(testSuiteElement), true);
		section.markDirty();			
		
		section.setWaitCursor(false);
	}
}
