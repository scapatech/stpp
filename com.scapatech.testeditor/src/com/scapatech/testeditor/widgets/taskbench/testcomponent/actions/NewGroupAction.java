package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import org.eclipse.jface.dialogs.IInputValidator;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.StructuredSelection;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;

public class NewGroupAction extends TestSuiteElementAction
{
	public NewGroupAction(TEMTestComponentElement usecaseElement, ScapaTreeSection section)
	{
		super(usecaseElement, TestEditorPlugin.getString("NEW_GROUP_ACTION_ADD"), TestEditorPlugin.getString("NEW_GROUP_ACTION_CREATE"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_ADD_GROUP), section);
		
		if (usecaseElement instanceof TEMGroup)
		{
			setText(TestEditorPlugin.getString("NEW_GROUP_ACTION_INSERT_NEW"));
			setToolTipText(TestEditorPlugin.getString("NEW_GROUP_ACTION_CREATE_NEW"));
		}
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Creating a new Group element");
		section.setWaitCursor(true);
		
		try
		{
			InputDialog dialog = new InputDialog(getShell(), TestEditorPlugin.getString("NEW_GROUP_ACTION_SPECIFY_GROUP"), TestEditorPlugin.getString("NEW_GROUP_ACTION_GROUP_NAME"), "", new GroupNameValidator());
			
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				TEMGroup newGroup = new TEMGroup((TEMTestComponentElement)testSuiteElement, dialog.getValue());
				
				if (testSuiteElement instanceof TEMDeclareSection)
				{
					((TEMTestComponentElement)testSuiteElement).getDeclare().addGroup(newGroup);
				}
				else if (testSuiteElement instanceof TEMGroup)
				{
					((TEMTestComponentElement)testSuiteElement).getDeclare().insertGroup(newGroup, (TEMGroup)testSuiteElement);
				}
	
				section.markDirty();			
				section.getViewer().refresh(((TEMTestComponentElement)testSuiteElement).getDeclare());
				section.getViewer().setSelection(new StructuredSelection(newGroup), true);
			}
		}
		catch (TEMInvalidTestException e)
		{
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("NEW_GROUP_ACTION_CANT_CREATE"), TestEditorPlugin.getString("NEW_GROUP_ACTION_CANT_CREATE1")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
	
	class GroupNameValidator implements IInputValidator
	{
		TEMDeclareSection declare;
		
		public GroupNameValidator() throws TEMInvalidTestException
		{
			declare = ((TEMTestComponentElement)testSuiteElement).getDeclare();
		}
		
		public String isValid(String name)
		{
			if (name.equals(""))
			{
				return TestEditorPlugin.getString("NEW_GROUP_ACTION_RETURN_CANT_BE_EMPTY");
			}
			else if (declare.isGroupNameUsed(name, null))
			{
				return TestEditorPlugin.getString("NEW_GROUP_ACTION_RETURN_GROUP_NAME", name);
			}
			//TODO Group name validation is not looking for valid sea tokens - in order to let the Remedy connector through
			/*
			else if (!Utilities.isValidSeaToken(name))
			{
				return "Only alphanumeric, dash and underscore characters are valid";
			}
			*/
			else
			{
				return null;
			}
		}
	}
}
