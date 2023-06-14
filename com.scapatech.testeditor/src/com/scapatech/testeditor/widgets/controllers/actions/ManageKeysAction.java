package com.scapatech.testeditor.widgets.controllers.actions;

import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.EncryptorsDialog;
import com.scapatech.utils.logger.LogStack;

public class ManageKeysAction extends ControllersTreeAction
{
	CtmController controller = null;
	
	public boolean enabled(ControllersTree controllersTree)
	{
		return (controller = getParentControllerFromSelection(controllersTree)) != null;
	}

	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		if (controller != null || ((controller = getParentControllerFromSelection(controllersTree)) != null ))
		{
			String title = commandName;

			try
			{
				if (TestEditorPlugin.unlockController(controllersTree.getShell(), getControllersView(), controller.getScapaJapiController(), false))
				{
					EncryptorsDialog dialog = new EncryptorsDialog(controllersTree.getShell(), controller.getScapaJapiController(), null, false);
					dialog.open();
				}
			}
			catch (ScapaJapiException e)
			{
				MessageDialog.openError(controllersTree.getShell(), title, e.getMessage());
			}
			catch (Exception e)
			{
				MessageDialog.openError(controllersTree.getShell(), title, "Unexpected " + e.getClass().getSimpleName() + "\n\n" + e.getMessage());
			}
		}
	}
}
