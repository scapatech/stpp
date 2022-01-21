package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMVariant;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;

import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.StructuredSelection;

public class NewVariantAction extends TestSuiteElementAction
{
	public NewVariantAction(TEMTestComponentElement usecaseElement, ScapaTreeSection section)
	{
		super(usecaseElement, TestEditorPlugin.getString("NEW_VARIANT_ACTION_ADD"), TestEditorPlugin.getString("NEW_VARIANT_ACTION_CREATE"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_ADD_VARIANT), section);
		
		if (usecaseElement instanceof TEMVariant)
		{
			setText(TestEditorPlugin.getString("NEW_VARIANT_ACTION_INSERT_NEW"));
			setToolTipText(TestEditorPlugin.getString("NEW_VARIANT_ACTION_CREATE_NEW"));
		}
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Creating a new Variant element");
		section.setWaitCursor(true);
		
		try
		{
			InputDialog dialog = new InputDialog(getShell(), TestEditorPlugin.getString("NEW_VARIANT_ACTION_SPECIFY_VAR_VALUE"), TestEditorPlugin.getString("NEW_VARIANT_ACTION_SPECIFY_VAR_VALUE1"), "", null);
			
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				TEMVariant newVariant = null;
				if (testSuiteElement instanceof TEMParameter)
				{
					newVariant = new TEMVariant((TEMTestComponentElement)testSuiteElement, dialog.getValue());
					((TEMParameter)testSuiteElement).addVariant(newVariant);
				}
				else if (testSuiteElement instanceof TEMVariant)
				{
					newVariant = new TEMVariant((TEMTestComponentElement)testSuiteElement.getParent(), dialog.getValue());
					((TEMParameter)testSuiteElement.getParent()).insertChild(newVariant, (TEMVariant)testSuiteElement);
				}
	
				section.markDirty();			
				section.getViewer().refresh(newVariant.getParent());
				section.getViewer().setSelection(new StructuredSelection(newVariant), true);
			}
		}
		catch (TEMInvalidTestException e)
		{
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("NEW_VARIANT_ACTION_OPEN_ERROR_CANT_CREATE"), TestEditorPlugin.getString("NEW_VARIANT_ACTION_OPEN_ERROR_CANT_CREATE")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
}
