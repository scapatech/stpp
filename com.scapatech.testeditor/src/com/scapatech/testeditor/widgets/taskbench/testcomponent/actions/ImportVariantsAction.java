package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementCollectiveAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.wizard.ImportVariantsWizard;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.wizard.ImportVariantsWizardDialog;

import java.util.ArrayList;

public class ImportVariantsAction extends TestSuiteElementCollectiveAction
{
	public ImportVariantsAction(TEMTestComponentElement usecaseElement, ScapaTreeSection section)
	{
		super(usecaseElement, TestEditorPlugin.getString("IMPORT_VARIANTS_ACTION_IMPORT"), TestEditorPlugin.getString("IMPORT_VARIANTS_ACTION_IMPORT"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_IMPORT_VARIANT), section);
	}
		
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Importing Variants");

		section.setWaitCursor(true);
		
		ImportVariantsWizard wiz = new ImportVariantsWizard(resolveParameters(), section);
		ImportVariantsWizardDialog wizDialog = new ImportVariantsWizardDialog(getShell(), wiz);
		wizDialog.open();
		
		wizDialog.disposeCursor();
		
		section.setWaitCursor(false);
		
	}
	
	ArrayList resolveParameters()
	{
		ArrayList parameters = new ArrayList();
		
		for (int i=0; i<testSuiteElements.size(); i++)
		{
			TEMTestComponentElement element = (TEMTestComponentElement)testSuiteElements.get(i);
			
			if (element instanceof TEMParameter)
			{
				if (!parameters.contains(element)) parameters.add(element);
			}
			else if (element instanceof TEMGroup)
			{
				ArrayList groupParameters = ((TEMGroup)element).getParameters();
				
				for (int j=0; j<groupParameters.size(); j++)
				{
					if (!parameters.contains(groupParameters.get(j))) parameters.add(groupParameters.get(j));
				}
			}
			else if (element instanceof TEMDeclareSection)
			{
				ArrayList declareParameters = ((TEMDeclareSection)element).getAllParameters();
				
				for (int j=0; j<declareParameters.size(); j++)
				{
					if (!parameters.contains(declareParameters.get(j))) parameters.add(declareParameters.get(j));
				}
			}
		}
		
		return parameters;
	}
}
