package com.scapatech.testeditor.widgets.controllers.actions;

import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.ui.widgets.dialogs.PwdDialog;
import com.scapatech.utils.logger.LogStack;

public class ChangePwdAction extends ControllersTreeAction
{
	CtmController controller = null;
	
	public boolean enabled(ControllersTree controllersTree)
	{
		try
		{
			return (controller = getParentControllerFromSelection(controllersTree)) != null && controller.getScapaJapiController().getSecurityStatus(false) > 0;
		}
		catch (Throwable t)
		{
			t.printStackTrace();
			return false;
		}
	}

	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		if (controller != null || ((controller = getParentControllerFromSelection(controllersTree)) != null ))
		{
			String title = commandName;

			try
			{
				PwdDialog pwdDialog = new PwdDialog(controllersTree.getShell(), title, null, "Current Controller Password", false);
				pwdDialog.open();
				
				if (pwdDialog.getReturnCode() == InputDialog.OK)
				{
					String pwd = pwdDialog.getPwd();
					
					pwdDialog = new PwdDialog(controllersTree.getShell(), title, null, "New Controller Password", true);
					pwdDialog.open();
					
					if (pwdDialog.getReturnCode() == InputDialog.OK)
					{
						try
						{
							controller.getScapaJapiController().changePwd(pwd, pwdDialog.getPwd());
							
							MessageDialog.openInformation(controllersTree.getShell(), title, "Controller password successfully changed!");
						}
						catch (ScapaJapiException e)
						{
							MessageDialog.openError(controllersTree.getShell(), title, "Controller password change failed.\n\n" + e.getMessage());
						}
					}
				}
			}
			catch (Exception e)
			{
				MessageDialog.openError(controllersTree.getShell(), title, "Unexpected " + e.getClass().getSimpleName() + "\n\n" + e.getMessage());
			}
		}
	}
}
