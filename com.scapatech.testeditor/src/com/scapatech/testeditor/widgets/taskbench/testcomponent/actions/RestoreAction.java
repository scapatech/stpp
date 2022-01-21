package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.testcomponent.ResourceBasedTestComponent;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;

public class RestoreAction extends TestSuiteElementAction
{
	public RestoreAction(TEMElement testSuiteElement, ScapaTreeSection section)
	{
		super(testSuiteElement, TestEditorPlugin.getString("RESTORE_ACTION_NAME"), TestEditorPlugin.getString("RESTORE_ACTION_DESCRIBE"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_RESTORE), section);
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Restore Action");		
		section.setWaitCursor(true);
		
		if (MessageDialog.openQuestion(getShell(), TestEditorPlugin.getString("RESTORE_ACTION_CONFIRM_DIALOG_TITLE"), TestEditorPlugin.getString("RESTORE_ACTION_CONFIRM_DIALOG_MSG")))
		{
			try
			{
				((ResourceBasedTestComponent)testSuiteElement).restore();
				
				section.getViewer().refresh();
				section.markDirty();
			}
			catch (TEMInvalidTestException e)
			{
				MessageDialog.openInformation(getShell(), TestEditorPlugin.getString("RESTORE_ACTION_ERROR"), e.getMessage());
			}
			catch (Exception e)
			{
				e.printStackTrace();
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("RESTORE_ACTION_UNEX_ERROR"), e.getClass().getName() + " : " + e.getMessage());
			}
		}
		
		section.setWaitCursor(false);
	}
}