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

public class DeleteWaitsAction extends TestSuiteElementAction
{
	public DeleteWaitsAction(TEMElement testSuiteElement, ScapaTreeSection section)
	{
		super(testSuiteElement, TestEditorPlugin.getString("DELETE_WAITS_ACTION_DELETE"), TestEditorPlugin.getString("DELETE_WAITS_ACTION_DELETE_ALL"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_SLEEP_DELETE), section);
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Deleting Waits");
		
		section.setWaitCursor(true);

		try
		{
			if (testSuiteElement instanceof TEMExecuteSection)
			{
				((TEMExecuteSection)testSuiteElement).removeWaits();
			}
			else if (testSuiteElement instanceof TEMExecute)
			{
				((TEMExecute)testSuiteElement).removeWaits();
			}
			
			section.getViewer().refresh(testSuiteElement);
			section.getViewer().setSelection(new StructuredSelection(testSuiteElement), true);
			section.markDirty();			
		}
		catch (TEMInvalidTestException e)
		{
			//MessageDialog.openError(getShell(), "Error Deleting Waits", "Could not open Delete Waits\n\n" + e.getMessage());
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("DELETE_WAITS_OPEN_ERROR_DELETING"), TestEditorPlugin.getString("DELETE_WAITS_OPEN_ERROR_CANT_OPEN")+"\n\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
}
