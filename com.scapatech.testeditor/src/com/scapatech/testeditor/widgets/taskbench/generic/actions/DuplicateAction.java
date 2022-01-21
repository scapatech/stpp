package com.scapatech.testeditor.widgets.taskbench.generic.actions;


import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;

public class DuplicateAction extends TestSuiteElementAction
{
	public DuplicateAction(TEMElement testSuiteElement, ScapaTreeSection section)
	{
		super(testSuiteElement, TestEditorPlugin.getString("DUPLICATE_ACTION_DUPL_NOT_IMPLEMT"), TestEditorPlugin.getString("DUPLICATE_ACTION_DUPLICATE"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_DUPLICATE), section);
		setEnabled(false);
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Duplicate Action");		
		testSuiteElement.getParent().duplicateChild(testSuiteElement);
	}
}
