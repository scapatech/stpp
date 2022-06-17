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
		return (controller = getParentControllerFromSelection(controllersTree)) != null;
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
					title = "Delete Password File";
					
					String info = "Delete password file for Controller at " + controller.getHost() + ":" + controller.getPort() + "\n\nWithout a password file the Controller will be unable to auto-unlock for test execution.\n\nAre you sure you want to delete the Controller's password file?";
					
					if (MessageDialog.openConfirm(controllersTree.getShell(), title, info))
					{
						cntrlr.setPwdFileStatus("");
						
						getControllersView().refreshActions();
						
						MessageDialog.openInformation(controllersTree.getShell(), title, "Controller's password file has been deleted - Controller can no longer auto-unlock");
					}
				}
				else
				{
					title = "Create Password File";
					
					while (!pwdFileExists)
					{
						String info = "Create password file for Controller - " + controller.getHost() + ":" + controller.getPort() + "\n\nThe password will be stored in a secure, encrypted file (on the Controller host),\nallowing the Controller to auto-unlock for test execution.";
						
						PwdDialog pwdDialog = new PwdDialog(controllersTree.getShell(), title, info, "Controller Password", false);
						pwdDialog.open();
						
						if (pwdDialog.getReturnCode() == InputDialog.OK)
						{
							try
							{
								cntrlr.setPwdFileStatus(pwdDialog.getPwd());
								
								getControllersView().refreshActions();
								
								MessageDialog.openInformation(controllersTree.getShell(), title, "Controller's password file has been created - Controller can now auto-unlock");
								
								pwdFileExists = true;
							}
							catch (ScapaJapiException ex)
							{
								MessageDialog.openError(controllersTree.getShell(), title, "Failed to create Controller password file.\n\n" + ex.getMessage());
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
