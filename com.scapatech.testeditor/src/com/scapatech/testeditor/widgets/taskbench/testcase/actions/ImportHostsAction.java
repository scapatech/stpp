package com.scapatech.testeditor.widgets.taskbench.testcase.actions;

import com.scapatech.controller.testeditmodel.testcase.TEMTestCaseElement;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHosts;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementCollectiveAction;
import com.scapatech.testeditor.widgets.taskbench.testcase.wizard.ImportHostsWizard;
import com.scapatech.testeditor.widgets.taskbench.testcase.wizard.ImportHostsWizardDialog;

public class ImportHostsAction extends TestSuiteElementCollectiveAction
{
	public ImportHostsAction(TEMTestCaseElement usecaseElement, ScapaTreeSection section)
	{
		super(usecaseElement, TestEditorPlugin.getString("IMPORT_HOSTS_ACTION_NAME"), TestEditorPlugin.getString("IMPORT_HOSTS_ACTION_DESCRIPTION"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_IMPORT), section);
	}
		
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Importing Hosts");

		section.setWaitCursor(true);
		
		ImportHostsWizard wiz = new ImportHostsWizard((TEMHosts)testSuiteElement, section);
		ImportHostsWizardDialog wizDialog = new ImportHostsWizardDialog(getShell(), wiz);
		wizDialog.open();
		
		wizDialog.disposeCursor();
		
		section.setWaitCursor(false);
		
	}
}
