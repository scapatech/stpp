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

public class CollapseWaitsAction extends TestSuiteElementAction
{
	public CollapseWaitsAction(TEMElement testSuiteElement, ScapaTreeSection section)
	{
		super(testSuiteElement, TestEditorPlugin.getString("COLLAPSE_WAITS_ACTION_COLLAPS"), TestEditorPlugin.getString("COLLAPSE_WAITS_ACTION_COLLAPS_SEQU"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_SLEEP_MERGE), section);
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Collapsing Waits");
		
		section.setWaitCursor(true);

		try
		{
			if (testSuiteElement instanceof TEMExecuteSection)
			{
				((TEMExecuteSection)testSuiteElement).collapseWaits();
			}
			else if (testSuiteElement instanceof TEMExecute)
			{
				((TEMExecute)testSuiteElement).collapseWaits();
			}
			
			section.getViewer().refresh(testSuiteElement);
			section.getViewer().setSelection(new StructuredSelection(testSuiteElement), true);
			section.markDirty();			
		}
		catch (TEMInvalidTestException e)
		{
			//MessageDialog.openError(getShell(), "Error Collapsing Waits", "Could not open Collapse Waits\n\n" + e.getMessage());
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("COLLAPSE_WAITS_OPEN_ERROR_COLLAPSING"), TestEditorPlugin.getString("COLLAPSE_WAITS_OPEN_ERROR_CANT_COLLAPSE")+ "\n\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
}
