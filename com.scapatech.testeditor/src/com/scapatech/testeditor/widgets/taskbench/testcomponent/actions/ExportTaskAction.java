package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.FileDialog;
import java.io.FileWriter;
import java.io.IOException;

import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;
import org.eclipse.jface.dialogs.MessageDialog;

public class ExportTaskAction extends TestSuiteElementAction
{
	public ExportTaskAction(TEMTestComponent usecase, ScapaTreeSection section)
	{
		super(usecase, TestEditorPlugin.getString("EXPORT_TASK_ACTION_EXPORT_TEST_COMP"), TestEditorPlugin.getString("EXPORT_TASK_ACTION_CREATE_TASK_FILE"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_EXPORT), section);
	}
		
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Exporting a TestComponent to Scapa Task");
		section.setWaitCursor(true);
		
		FileDialog fileDialog = new FileDialog(getShell(), SWT.SAVE);
		fileDialog.setText(TestEditorPlugin.getString("EXPORT_TASK_ACTION_EXPORT_SCAPA_TASK"));
			
		String file = fileDialog.open();

		if ( file != null )
		{
			try
			{
				(new DocumentHelper()).storeDocument(testSuiteElement.getDomElement().getOwnerDocument(), new FileWriter(file));
			}
			catch (DocumentHelperException e)
			{
				//MessageDialog.openError(getShell(), "Cannot Export TestComponent", "Could not export selected TestComponent\n\n" + e.getClass().getName() + "\n" + e.getMessage());
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("EXPORT_TASK_ACTION_OPEN_ERROR_CANT_EXPORT"), TestEditorPlugin.getString("EXPORT_TASK_ACTION_OPEN_ERROR_CANT_EXPORT1")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
			}
			catch (IOException e)
			{
				//MessageDialog.openError(getShell(), "Cannot Export TestComponent", "Could not export selected TestComponent\n\n" + e.getClass().getName() + "\n" + e.getMessage());
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("EXPORT_TASK_ACTION_OPEN_ERROR_CANT_EXPORT"), TestEditorPlugin.getString("EXPORT_TASK_ACTION_OPEN_ERROR_CANT_EXPORT1")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
			}
		}
		
		section.setWaitCursor(false);
	}
}
