package com.scapatech.testeditor.widgets.controllers.actions;

import java.net.InetAddress;
import java.util.Map;

import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.ui.menus.UIElement;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.ui.widgets.dialogs.PwdDialog;

public class PwdFileStatusAction extends ControllersTreeAction
{
	CtmController controller = null;
	
	public boolean enabled(ControllersTree controllersTree)
	{
		try
		{
			return (controller = getParentControllerFromSelection(controllersTree)) != null && controller.getScapaJapiController().getSecurityStatus() > 0;
		}
		catch (Throwable t)
		{
			t.printStackTrace();
			return false;
		}
	}

	@SuppressWarnings("rawtypes")
	public void updateElement(UIElement element, Map map)
	{
		super.updateElement(element, map);
		
		if (controller != null)
			try
			{
				boolean fileExists = controller.getScapaJapiController().getPwdFileStatus() != 0;
				element.setIcon(TestEditorPlugin.img.getImageDescriptor(fileExists?TestEditorImageManager.IMG_PWDFILE_CLOSED:TestEditorImageManager.IMG_PWDFILE_OPEN));
				element.setText((fileExists?"Delete":"Create") + " Password File");
			}
			catch (ScapaJapiException ignore)
			{
				ignore.printStackTrace();
			}
	}

	public void run(String commandName, ControllersTree controllersTree) throws Exception
	{
		if (controller != null || ((controller = getParentControllerFromSelection(controllersTree)) != null ))
		{
			String title = commandName;

			try
			{
				ScapaJapiController cntrlr= controller.getScapaJapiController();
				boolean pwdFileExists = cntrlr.getPwdFileStatus() != 0;
				
				InetAddress ia = InetAddress.getLocalHost();
				
				if (pwdFileExists)
				{
					title = "Delete Password-File";
					
					String info = "Delete Password-File for Controller at " + controller.getHost() + ":" + controller.getPort() + "\n\nWithout a Password-File the Controller will be unable to 'Auto-Unlock', meaning that\nTestControllers that require compile-time access to cryptographic functionality will\nrequire the Controller to be manually unlocked before they can be run.\n\nAre you sure you want to delete the Controller's Password-File?";
					
					if (MessageDialog.openConfirm(controllersTree.getShell(), title, info))
					{
						cntrlr.setPwdFileStatus("");
						
						getControllersView().refreshActions();
						
						MessageDialog.openInformation(controllersTree.getShell(), title, "Controller's Password-File has been deleted - Controller can no longer Auto-Unlock.");
					}
				}
				else
				{
					title = "Create Password-File";
					
					while (!pwdFileExists)
					{
						String info = "Create Password-File for Controller - " + controller.getHost() + ":" + controller.getPort() + "\n\nThe Controller's password will be stored in a restricted and encrypted file on the Controller host.\nThe Password-File allows the Controller to 'Auto-Unlock', meaning that TestControllers will be able\nto access cryptographic functionality during test-compilation, even if the Controller is locked.";
						
						PwdDialog pwdDialog = new PwdDialog(controllersTree.getShell(), title, info, "Controller Password", false);
						pwdDialog.open();
						
						if (pwdDialog.getReturnCode() == InputDialog.OK)
						{
							try
							{
								cntrlr.setPwdFileStatus(pwdDialog.getPwd());
								
								getControllersView().refreshActions();
								
								MessageDialog.openInformation(controllersTree.getShell(), title, "Controller's Password-File has been created - Controller can now Auto-Unlock");
								
								pwdFileExists = true;
							}
							catch (ScapaJapiException ex)
							{
								MessageDialog.openError(controllersTree.getShell(), title, "Failed to create Controller Password-File.\n\n" + ex.getMessage());
							}
						}
						else
							break;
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
