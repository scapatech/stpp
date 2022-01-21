/*
 * Copyright Scapa Technologies Limited 1998-2005
 *
 * Created on 05.08.2005 by Stefan Daume
 *
 */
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

/**
 * <code>DeleteTimersAction</code>
 *
 * @author Stefan Daume
 */
public class DeleteTimersAction extends TestSuiteElementAction {
    
	public DeleteTimersAction(TEMElement testSuiteElement, ScapaTreeSection section) {
		super(	testSuiteElement, 
		        TestEditorPlugin.getString("ACTION_DELETE_TIMERS"), 
		        TestEditorPlugin.getString("DELETE_ALL_TIMERS_LABEL"), 
		        TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_TIMER_DELETE), section);
	}
			
	public void run() {
		TestEditorPlugin.DBG.info("(Action Running) Deleting Timers");
		
		section.setWaitCursor(true);

		try	{
			if (testSuiteElement instanceof TEMExecuteSection)	{
				((TEMExecuteSection)testSuiteElement).removeTimers();
			} else if (testSuiteElement instanceof TEMExecute) {
				((TEMExecute)testSuiteElement).removeTimers();
			}
			
			section.getViewer().refresh(testSuiteElement);
			section.getViewer().setSelection(new StructuredSelection(testSuiteElement), true);
			section.markDirty();			
		} catch (TEMInvalidTestException e) {
			//MessageDialog.openError(getShell(), "Error Deleting Timers", "Could not open Delete Timers\n\n" + e.getMessage());
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("DELETE_TIMERS_ACTION_OPEN_ERROR_DELETING"), TestEditorPlugin.getString("DELETE_TIMERS_ACTION_OPEN_ERROR_CANT_OPEN") +"\n\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
}
