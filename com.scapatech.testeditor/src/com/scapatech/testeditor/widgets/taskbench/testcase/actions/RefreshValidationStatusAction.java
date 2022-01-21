package com.scapatech.testeditor.widgets.taskbench.testcase.actions;

import com.scapatech.controller.testeditmodel.testcase.TEMTestCaseElement;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;

public class RefreshValidationStatusAction extends TestSuiteElementAction
{
	public RefreshValidationStatusAction(TEMTestCaseElement macroElement, ScapaTreeSection section)
	{
		super(macroElement, TestEditorPlugin.getString("REFRESH_VALIDATION_ACTION"), TestEditorPlugin.getString("REFRESH_VALIDATION_ACTION_DESCRIPTION"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_RELOAD), section);
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Creating distribution validation refresh");
		
		section.resetDistributionPollee();
	}
}
