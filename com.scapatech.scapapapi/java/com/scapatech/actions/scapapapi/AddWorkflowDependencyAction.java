package com.scapatech.actions.scapapapi;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.IInputValidator;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.controller.scapa5model.Scapa5Test;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.Invoker2Action;

public class AddWorkflowDependencyAction extends Invoker2Action 
{
	public void run()
	{
		section.setWaitCursor(true);
		
		try
		{
			Scapa5Test s5 = new Scapa5Test((TEMTestComponent)testSuiteElement);
			
			InputDialog dialog = new InputDialog(getShell(), getText(), TestEditorPlugin.getString("NAME"), "", new ScenarioNameValidator(s5.getModalityNames()));
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				s5.componentCreate(dialog.getValue(), "", "", true, null);

				section.markDirty();
				section.getViewer().refresh(testSuiteElement);
			}
		}
		catch (Exception e)
		{
			MessageDialog.openError(getShell(), getText() + "Error", e.getClass().getName() + "\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
	
	class ScenarioNameValidator implements IInputValidator
	{
		ArrayList<String> used;
		public ScenarioNameValidator(ArrayList<String> used)
		{
			this.used = used;
		}
		
		public String isValid(String str)
		{
			return used != null && used.contains(str) ? TestEditorPlugin.getString("SC_PLACEHOLDER_NAME_USED", str) : null;
		}
	}
}