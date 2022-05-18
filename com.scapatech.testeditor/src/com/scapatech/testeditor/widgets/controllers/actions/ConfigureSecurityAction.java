package com.scapatech.testeditor.widgets.controllers.actions;

import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.EncryptorsDialog;
import com.scapatech.ui.widgets.dialogs.PwdDialog;

public class ConfigureSecurityAction extends ControllersTreeAction
{
	CtmController controller = null;
	
	public boolean enabled(ControllersTree controllersTree)
	{
		return (controller = getParentControllerFromSelection(controllersTree)) != null;
	}

	public void run(String commandName, ControllersTree controllersTree) throws Exception
	{
		if (controller != null || ((controller = getParentControllerFromSelection(controllersTree)) != null ))
		{
			String title = commandName;

			try
			{
				ScapaJapiController cntrlr= controller.getScapaJapiController();
				int secSts = cntrlr.getSecurityStatus();
				
				//InetAddress ia = InetAddress.getLocalHost();
				
				title = "Unlock Controller";
				
				while ((secSts = cntrlr.getSecurityStatus()) != 2)
				{
					String info = "Unlock Controller - " + controller.getHost() + ":" + controller.getPort() + (secSts == 0 ? "\n\nPlease create a secure password to initialise and protect\nthe Controller's cryptographic functionality." : "");
					
					PwdDialog pwdDialog = new PwdDialog(controllersTree.getShell(), title, info, "Controller Password", secSts == 0);
					pwdDialog.open();
					
					if (pwdDialog.getReturnCode() == InputDialog.OK)
					{
						try
						{
							cntrlr.unlock(pwdDialog.getPwd());
							
							getControllersView().refreshActions();
							
							//MessageDialog.openInformation(controllersTree.getShell(), title, "Controller is now 'unlocked' (Cryptography is ENABLED)\nfor this host: '" + ia.getHostName() + "' (" + ia.getHostAddress() + ")");
						}
						catch (ScapaJapiException ex)
						{
							MessageDialog.openError(controllersTree.getShell(), title, "Controller unlock failed.\n\n" + ex.getMessage());
						}
					}
					else
						break;
				}
				
				if (secSts == 2)
				{
					EncryptorsDialog dialog = new EncryptorsDialog(controllersTree.getShell(), cntrlr, null, false);
					dialog.open();
				}
			}
			catch (Exception e)
			{
				MessageDialog.openError(controllersTree.getShell(), title, "Unexpected " + e.getClass().getSimpleName() + "\n\n" + e.getMessage());
			}
		}
	}
}
