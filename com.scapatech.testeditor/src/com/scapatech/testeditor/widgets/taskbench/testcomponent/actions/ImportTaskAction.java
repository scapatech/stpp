package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;

import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;
import com.scapatech.utils.document.DocumentHelper;

import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.jface.dialogs.MessageDialog;

public class ImportTaskAction extends TestSuiteElementAction
{
	public ImportTaskAction(TEMTestComponent usecase, ScapaTreeSection section)
	{
		super(usecase, TestEditorPlugin.getString("IMPORT_TASK_ACTION_IMPORT_TESTCOMP"), TestEditorPlugin.getString("IMPORT_TASK_ACTION_IMPORT_TESTCOMP"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_IMPORT), section);
	}
		
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Importing a Scapa Task");
		
		section.setWaitCursor(true);
		
		FileDialog fileDialog = new FileDialog(getShell(), SWT.OPEN);
		fileDialog.setText(TestEditorPlugin.getString("IMPORT_TASK_ACTION_IMPORT_TASK"));
			
		String file = fileDialog.open();

		if ( file != null )
		{
			try
			{				
				((TEMTestComponent)testSuiteElement).setDomElement((new DocumentHelper()).fetchScapaDocFromXMLContainer(file, true).getDocumentElement());
				
				section.getViewer().refresh(testSuiteElement);
				section.markDirty();
			}
			catch(Exception e)
			{
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("IMPORT_TASK_ACTION_CANT_IMPORT_TEST"), TestEditorPlugin.getString("IMPORT_TASK_ACTION_CANT_IMPORT_TEST1")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
			}
		}
		
		section.setWaitCursor(false);
	}
}
