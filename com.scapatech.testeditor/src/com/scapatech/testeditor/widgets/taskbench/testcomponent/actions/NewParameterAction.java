package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;

import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;
import com.scapatech.utils.Utilities;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.IInputValidator;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.StructuredSelection;

public class NewParameterAction extends TestSuiteElementAction
{
	public NewParameterAction(TEMTestComponentElement usecaseElement, ScapaTreeSection section)
	{
		super(usecaseElement, TestEditorPlugin.getString("NEW_PARAMETER_ACTION_ADD"), TestEditorPlugin.getString("NEW_PARAMETER_ACTION_CREATE"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_ADD_PARAMETER), section);
		
		if (usecaseElement instanceof TEMGroup)
		{
			setToolTipText(TestEditorPlugin.getString("NEW_PARAMETER_ACTION_CREATE_NEW"));
		}
		else if (usecaseElement instanceof TEMParameter)
		{
			setText(TestEditorPlugin.getString("NEW_PARAMETER_ACTION_INSERT"));
			setToolTipText(TestEditorPlugin.getString("NEW_PARAMETER_ACTION_TTT_CREATE"));
		}
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Creating a new Parameter element");
		section.setWaitCursor(true);
		
		try
		{
			InputDialog dialog = new InputDialog(getShell(), TestEditorPlugin.getString("NEW_PARAMETER_ACTION_PAR_NAME"), TestEditorPlugin.getString("NEW_PARAMETER_ACTION_PAR_NAME1"), "", new ParameterNameValidator());
			
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				TEMParameter newParameter = null;
				if (testSuiteElement instanceof TEMDeclareSection)
				{
					newParameter = new TEMParameter((TEMTestComponentElement)testSuiteElement, dialog.getValue());
					((TEMDeclareSection)testSuiteElement).addParameter(newParameter);
				}
				else if (testSuiteElement instanceof TEMGroup)
				{
					newParameter = new TEMParameter((TEMTestComponentElement)testSuiteElement, dialog.getValue());
					((TEMGroup)testSuiteElement).addParameter(newParameter);
				}
				else if (testSuiteElement instanceof TEMParameter)
				{
					newParameter = new TEMParameter((TEMTestComponentElement)testSuiteElement.getParent(), dialog.getValue());
					if (testSuiteElement.getParent() instanceof TEMDeclareSection)
					{
						((TEMDeclareSection)testSuiteElement.getParent()).insertParameter(newParameter, (TEMParameter)testSuiteElement);
					}
					else if (testSuiteElement.getParent() instanceof TEMGroup)
					{
						((TEMGroup)testSuiteElement.getParent()).insertParameter(newParameter, (TEMParameter)testSuiteElement);
					}
				}
	
				section.markDirty();			
				section.getViewer().refresh(((TEMTestComponentElement)testSuiteElement).getDeclare());
				section.getViewer().setSelection(new StructuredSelection(newParameter), true);
			}
		}
		catch (TEMInvalidTestException e)
		{
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("NEW_PARAMETER_ACTION_OPEN_ERROR_CANT_CREATE"), TestEditorPlugin.getString("NEW_PARAMETER_ACTION_OPEN_ERROR_CANT_CREATE1")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
	
	class ParameterNameValidator implements IInputValidator
	{
		TEMDeclareSection declare;
		
		public ParameterNameValidator() throws TEMInvalidTestException
		{
			declare = ((TEMTestComponentElement)testSuiteElement).getDeclare();
		}
		
		public String isValid(String name)
		{
			if (name.equals(""))
			{
				return TestEditorPlugin.getString("NEW_PARAMETER_ACTION_RETURN_NOT_EMPTY");
			}
			else if (declare.isParameterNameUsed(name, null))
			{
				return TestEditorPlugin.getString("NEW_PARAMETER_ACTION_RETURN_PAR_NAME", name);
			}
			else if (!Utilities.isValidSeaToken(name))
			{
				return TestEditorPlugin.getString("NEW_PARAMETER_ACTION_RETURN_VALID_CHAR");
			}
			else
			{
				return null;
			}
		}
	}
}
