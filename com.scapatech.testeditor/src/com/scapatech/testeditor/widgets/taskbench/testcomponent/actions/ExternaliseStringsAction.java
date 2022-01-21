package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;

import org.eclipse.jface.dialogs.MessageDialog;

public class ExternaliseStringsAction extends TestSuiteElementAction
{
	public ExternaliseStringsAction(TEMTestComponent usecase, ScapaTreeSection section)
	{
		super(usecase, "Externalise Connector Strings", "Externalise Connector Strings" , TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_JP), section);
	}
		
	public void run()
	{
		try
		{
			StringBuffer buffer = new StringBuffer();
			
			((TEMTestComponent)testSuiteElement).getConnector().externaliseStrings(buffer);
			
			System.out.println(buffer);
		}
		catch (TEMInvalidTestException e)
		{
			MessageDialog.openError(getShell(), "Failed To Externalise Strings", e.getMessage());
		}
	}
}
