package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.StructuredSelection;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;

public class ResetWaitsAction extends TestSuiteElementAction
{
	public ResetWaitsAction(TEMElement testSuiteElement, ScapaTreeSection section)
	{
		super(testSuiteElement, TestEditorPlugin.getString("RESET_WAITS_ACTION_RESET"), TestEditorPlugin.getString("RESET_WAITS_ACTION_RECREATE"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_SLEEPS_RECREATE), section);
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Resetting Waits");
		
		section.setWaitCursor(true);

		try
		{
			if (testSuiteElement instanceof TEMExecuteSection)
			{
				((TEMExecuteSection)testSuiteElement).resetWaits();
			}
			else if (testSuiteElement instanceof TEMExecute)
			{
				((TEMExecute)testSuiteElement).resetWaits();
			}
			
			section.getViewer().refresh(testSuiteElement);
			section.getViewer().setSelection(new StructuredSelection(testSuiteElement), true);
			section.markDirty();			
		}
		catch (TEMInvalidTestException e)
		{
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("RESET_WAITS_ACTION_OPEN_ERROR_RESETING"), TestEditorPlugin.getString("RESET_WAITS_ACTION_OPEN_ERROR_RESETING1")+"\n\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
}
