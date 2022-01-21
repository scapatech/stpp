package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteChild;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMTimer;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMWait;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;

import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.IInputValidator;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.StructuredSelection;

public class NewWaitAction extends TestSuiteElementAction
{
	boolean add = true;
	
	public NewWaitAction(TEMTestComponentElement usecaseElement, ScapaTreeSection section, boolean add)
	{
		super(usecaseElement, TestEditorPlugin.getString(add?"NEW_WAIT_ACTION_ADD":"NEW_WAIT_ACTION_INSERT"), TestEditorPlugin.getString(add?"NEW_WAIT_ACTION_CREATE":"NEW_WAIT_ACTION_CREATE_NEW"), TestEditorImageManager.INSTANCE.getImageDescriptor(add?TestEditorImageManager.IMG_SLEEP_ADD:TestEditorImageManager.IMG_SLEEP_INSERT), section);
		
		this.add = add;
		
		if (usecaseElement instanceof TEMTimer && add)
		{
			setToolTipText(TestEditorPlugin.getString("NEW_WAIT_ACTION_CREATE_SS"));
		}
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Creating a new Wait element");
		section.setWaitCursor(true);
		
		try
		{
			InputDialog dialog = new InputDialog(getShell(), TestEditorPlugin.getString("NEW_WAIT_ACTION_SPECIFY_WAIT"), TestEditorPlugin.getString("NEW_WAIT_ACTION_SPECIFY_WAIT1"), TestEditorPlugin.getString("NEW_WAIT_ACTION_SPECIFY_WAIT2"), new WaitDurationValidator());
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				TEMExecuteSection parent = null;
				TEMWait newWait = null;
				
				if (testSuiteElement instanceof TEMExecuteSection)
				{
					parent = (TEMExecuteSection)testSuiteElement;
					newWait = new TEMWait(parent, Integer.parseInt(dialog.getValue()), TEMWait.HUMAN);
					parent.addChild(newWait);
				}
				else if (testSuiteElement instanceof TEMExecuteChild)
				{
					parent = (TEMExecuteSection)testSuiteElement.getParent();
					newWait = new TEMWait(parent, Integer.parseInt(dialog.getValue()), TEMWait.HUMAN);

					if (testSuiteElement instanceof TEMTimer && add)
						parent.insertChild(newWait, (TEMTestComponentElement)parent.getPair((TEMTimer)testSuiteElement));
					else
						parent.insertChild(newWait, (TEMTestComponentElement)testSuiteElement);
				}
				
				section.markDirty();			
				section.getViewer().refresh(parent);
				section.getViewer().setSelection(new StructuredSelection(newWait), true);
			}
			
		}
		catch (TEMInvalidTestException e)
		{
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("NEW_WAIT_ACTION_OPEN_ERROR_CANT_CREATE"), TestEditorPlugin.getString("NEW_WAIT_ACTION_OPEN_ERROR_CANT_CREATE1")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
	
	class WaitDurationValidator implements IInputValidator
	{
		public String isValid(String duration)
		{
			try
			{
				int durationValue = Integer.parseInt(duration);
				
				if (durationValue <= 0)
				{
					return TestEditorPlugin.getString("NEW_WAIT_ACTION_RETURN_POSITIVE_NUM");
				}
			}
			catch (NumberFormatException e)
			{
				return TestEditorPlugin.getString("NEW_WAIT_ACTION_RETURN_NUM_VALUE");
			}
			
			return null;
		}
	}
}
