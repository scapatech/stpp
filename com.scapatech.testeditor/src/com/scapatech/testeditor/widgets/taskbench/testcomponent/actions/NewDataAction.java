package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;

import org.eclipse.jface.viewers.StructuredSelection;

public class NewDataAction extends TestSuiteElementAction
{
	public NewDataAction(TEMTestComponentElement usecaseElement, ScapaTreeSection section)
	{
		super(usecaseElement, TestEditorPlugin.getString("NEW_DATA_ACTION_ADD_NEW_ARGUMENT"), TestEditorPlugin.getString("NEW_DATA_ACTION_CREATE_ARGUMENT"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_IN_EXTRA_ADD), section);
		
		if (usecaseElement instanceof TEMData)
		{
			setText(TestEditorPlugin.getString("NEW_DATA_ACTION_INSERT_ARGUMENT"));
			setToolTipText(TestEditorPlugin.getString("NEW_DATA_ACTION_CREATE_NEW_ARGUMENT"));
		}
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Creating a new Data element");
		section.setWaitCursor(true);
		
		/*
		try
		{*/
			/*
			InputDialog dialog = new InputDialog(getShell(), "Specify New Variant Value", "Variant Value", "", null);
			
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{*/
				TEMData newData = null;
				TEMApiCall parent = null;
				if (testSuiteElement instanceof TEMApiCall)
				{
					newData = new TEMData((TEMTestComponentElement)testSuiteElement);
					parent = (TEMApiCall)testSuiteElement;
					parent.addData(newData);
				}
				else if (testSuiteElement instanceof TEMData)
				{
					newData = new TEMData((TEMTestComponentElement)testSuiteElement.getParent());
					parent = (TEMApiCall)testSuiteElement.getParent(); 
					parent.insertChild(newData, (TEMData)testSuiteElement);
				}
	
				section.markDirty();			
				section.getViewer().refresh(parent);
				section.getViewer().setSelection(new StructuredSelection(parent), true);
			//}
		/*
		}
		catch (InvalidTestSuiteException e)
		{
			MessageDialog.openError(getShell(), "Cannot Create Argument", "Could not create the new Argument\n\n" + e.getClass().getName() + "\n" + e.getMessage());
		}
		*/
		
		section.setWaitCursor(false);
	}
}
