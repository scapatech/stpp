package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.StructuredSelection;

import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMVariant;
import com.scapatech.controller.testruntimemodel.XMLHolder;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;
import com.scapatech.ui.widgets.dialogs.PwdDialog;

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
			TEMParameter p = testSuiteElement instanceof TEMParameter ? (TEMParameter)testSuiteElement : (TEMParameter)testSuiteElement.getParent();
			
			Dialog dialog;
			
			if (p.getType().equals(XMLHolder.SCAPA_ENC_TYPE))
				dialog = new PwdDialog(getShell(), TestEditorPlugin.getString("NEW_VARIANT_ACTION_SPECIFY_VAR_VALUE"), null, TestEditorPlugin.getString("NEW_VARIANT_ACTION_SPECIFY_VAR_VALUE1"), false);
			else
				dialog = new InputDialog(getShell(), TestEditorPlugin.getString("NEW_VARIANT_ACTION_SPECIFY_VAR_VALUE"), TestEditorPlugin.getString("NEW_VARIANT_ACTION_SPECIFY_VAR_VALUE1"), "", null);
			
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				TEMVariant newVariant = null;
				String value = dialog instanceof PwdDialog ? ((PwdDialog)dialog).getPwd() : ((InputDialog)dialog).getValue();
				
				if (p.getType().equals(XMLHolder.SCAPA_ENC_TYPE))
					value = TestEditorPlugin.crypt(value, section.getController(), p.getUsecase(), true);
				
				if (testSuiteElement instanceof TEMParameter)
				{
					newVariant = new TEMVariant((TEMTestComponentElement)testSuiteElement, value);
					((TEMParameter)testSuiteElement).addVariant(newVariant);
				}
				else if (testSuiteElement instanceof TEMVariant)
				{
					newVariant = new TEMVariant((TEMTestComponentElement)testSuiteElement.getParent(), value);
					((TEMParameter)testSuiteElement.getParent()).insertChild(newVariant, (TEMVariant)testSuiteElement);
				}
	
				section.markDirty();			
				section.getViewer().refresh(newVariant.getParent());
				section.getViewer().setSelection(new StructuredSelection(newVariant), true);
			}
		}
		catch (Exception e)
		{
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("NEW_VARIANT_ACTION_OPEN_ERROR_CANT_CREATE"), TestEditorPlugin.getString("NEW_VARIANT_ACTION_OPEN_ERROR_CANT_CREATE")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
}
