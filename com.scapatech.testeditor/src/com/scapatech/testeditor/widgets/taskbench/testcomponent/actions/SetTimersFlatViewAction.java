package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import org.eclipse.jface.viewers.StructuredSelection;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;

public class SetTimersFlatViewAction extends TestSuiteElementAction
{
	public SetTimersFlatViewAction(TEMElement testSuiteElement, ScapaTreeSection section)
	{
		super(testSuiteElement, TestEditorPlugin.getString("TIMERS_PRESENTATION_PREFERENCE_FLAT"), TestEditorPlugin.getString("TIMERS_PRESENTATION_PREFERENCE_FLAT_DESC"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_TIMER), section);
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Set Timers Flat View");
		
		section.setWaitCursor(true);

		if (testSuiteElement instanceof TEMExecuteSection)
		{
			((TEMExecuteSection)testSuiteElement).setTimerPresentationPreference(false);
		}
		else if (testSuiteElement instanceof TEMExecute)
		{
			((TEMExecute)testSuiteElement).setTimerPresentationPreference(false);
		}
		
		section.getViewer().refresh(testSuiteElement);
		section.getViewer().setSelection(new StructuredSelection(testSuiteElement), true);
		section.markDirty();			
		
		section.setWaitCursor(false);
	}
}
