package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMIntent;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMStringFragment;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;

public class EquivalenceProcessAction extends TestSuiteElementAction
{
	public EquivalenceProcessAction(TEMTestComponentElement usecaseElement, ScapaTreeSection section)
	{
		//super(usecaseElement, "Equivalence-Match And Parameterise...", "", TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_EQUIVALENCE), section);
		super(usecaseElement, TestEditorPlugin.getString("EQUIVALENCE_PROCESS_ACTION_EQUI_MATCH"), "", TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_EQUIVALENCE), section);
		
		String type = "";
		if (testSuiteElement instanceof TEMStringFragment)
			type = "API-Argument-Fragment";
		else if (testSuiteElement instanceof TEMIntent)
			type = "API-Argument";
		else if (testSuiteElement instanceof TEMApiCall)
			type = "API-Call";
		else if (testSuiteElement instanceof TEMTestComponent)
			type = "Usecase";
		else 
			type = "Element";

		//setToolTipText("Finds every occurence of a specified data-value within this " + type + " and makes them all refer to the same Parameter");
		setToolTipText(TestEditorPlugin.getString("EQUIVALENCE_PROCESS_ACTION_FIND_DTA_VALUE")+" " + type + TestEditorPlugin.getString("EQUIVALENCE_PROCESS_ACTION_FIND_DTA_VALUE1"));
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Generic EquivalenceProcessor");
		section.setWaitCursor(true);
		
		try
		{
			//InputDialog dialog = new InputDialog(getShell(), "Specify Target Data-Value", "DataValue", "", null);
			InputDialog dialog = new InputDialog(getShell(), TestEditorPlugin.getString("EQUIVALENCE_PROCESS_ACTION_SPECIFY_TARGET"), TestEditorPlugin.getString("EQUIVALENCE_PROCESS_ACTION_DTA_VALUE"), "", null);
			
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				if (testSuiteElement instanceof TEMTestComponent)
					((TEMTestComponent)testSuiteElement).parameterise(dialog.getValue());
				else if (testSuiteElement instanceof TEMApiCall)
					((TEMApiCall)testSuiteElement).parameterise(dialog.getValue());
				else if (testSuiteElement instanceof TEMData)
					((TEMData)testSuiteElement).parameterise(dialog.getValue());
				else if (testSuiteElement instanceof TEMIntent)
					((TEMIntent)testSuiteElement).parameterise(dialog.getValue());
				
				section.markDirty();			
				section.getViewer().refresh(((TEMTestComponentElement)testSuiteElement).getDeclare());
			}
		}
		catch (TEMInvalidTestException e)
		{
			//MessageDialog.openError(getShell(), "Equivalence/Parameterisation Failure", "Could not complete the Equivalence-Matching/Parameterisation.\n\n" + e.getClass().getName() + "\n" + e.getMessage());
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("EQUIVALENCE_PROCESS_ACTION_OPEN_ERROR_FAIL"), TestEditorPlugin.getString("EQUIVALENCE_PROCESS_ACTION_OPEN_ERROR_FAIL1")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
}
