package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteLoopSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMPairedMarker;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMTimer;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementCollectiveAction;

import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.IInputValidator;
import org.eclipse.jface.dialogs.MessageDialog;


public class NewTimerAction extends TestSuiteElementCollectiveAction
{
	public NewTimerAction(TEMTestComponentElement usecaseElement, ScapaTreeSection section)
	{
		super(usecaseElement, TestEditorPlugin.getString("NEW_TIMER_ACTION_ADD"), TestEditorPlugin.getString("NEW_TIMER_ACTION_WRAP_TIMER"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_TIMER_ADD), section);
		
		TEMExecuteSection executeSection = (TEMExecuteSection)((TEMTestComponentElement)testSuiteElements.get(0)).getParent();
		
		if (!(executeSection instanceof TEMExecuteLoopSection))
		{
			setText(TestEditorPlugin.getString("NEW_TIMER_ACTION_ADD_SS"));
			setToolTipText(TestEditorPlugin.getString("NEW_TIMER_ACTION_WRAP_TIMER_SS"));
			setImageDescriptor(TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_SUBSEQUENCE_ADD));
		}
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Creating a new Timer element");
		section.setWaitCursor(true);
		
		try
		{
			TEMExecuteSection executeSection = (TEMExecuteSection)((TEMTestComponentElement)testSuiteElements.get(0)).getParent();
			
			InputDialog dialog = new InputDialog(getShell(), TestEditorPlugin.getString("NEW_TIMER_ACTION_TIMER_NAME"), TestEditorPlugin.getString("NEW_TIMER_ACTION_TIMER_NAME1"), "", new TimerNameValidator(executeSection));
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				TEMTimer t1, t2;
				
				t1 = new TEMTimer(executeSection, dialog.getValue(), TEMPairedMarker.START);
				t1.setTimed(executeSection instanceof TEMExecuteLoopSection);
				
				t2 = new TEMTimer(executeSection, dialog.getValue(), TEMPairedMarker.FINISH);
				t2.setTimed(t1.isTimed());
				
				executeSection.insertChild(t1, (TEMTestComponentElement)testSuiteElements.get(0));
				executeSection.insertChildAfter(t2, (TEMTestComponentElement)testSuiteElements.get(1));
		
				section.markDirty();			
				section.getViewer().refresh(executeSection);
			}
		}
		catch (TEMInvalidTestException e)
		{
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("NEW_TIMER_ACTION_OPEN_ERROR_CANT_CREATE"), TestEditorPlugin.getString("NEW_TIMER_ACTION_OPEN_ERROR_CANT_CREATE1")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
	
	class TimerNameValidator implements IInputValidator
	{
		TEMExecuteSection executeSection;
		
		public TimerNameValidator(TEMExecuteSection executeSection)
		{
			this.executeSection = executeSection;
		}
		
		public String isValid(String name)
		{
			if (name.equals(""))
			{
				return TestEditorPlugin.getString("NEW_TIMER_ACTION_RETURN_NOT_EMPTY");
			}
			else if (executeSection.isTimerNameUsed(null,name))
			{
				return TestEditorPlugin.getString("NEW_TIMER_ACTION_RETURN_TIMER_NAME", name);
			}
			else
			{
				return null;
			}
		}
	}
	
}
