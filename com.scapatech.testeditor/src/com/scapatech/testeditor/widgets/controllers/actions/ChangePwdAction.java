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

public class ChangePwdAction extends ControllersTreeAction
{
	CtmController controller = null;
	
	public boolean enabled(ControllersTree controllersTree)
	{
		return (controller = getParentControllerFromSelection(controllersTree)) != null;
	}

	/*
	@SuppressWarnings("rawtypes")
	public void updateElement(UIElement element, Map map)
	{
		super.updateElement(element, map);
		
		if (controller != null)
			try
			{
				boolean locked = controller.getScapaJapiController().getSecurityStatus() != 2;
				element.setIcon(TestEditorPlugin.img.getImageDescriptor(locked?TestEditorImageManager.IMG_LOCK_OPEN:TestEditorImageManager.IMG_LOCK_CLOSED));
				element.setText((locked?"Unl":"L") + "ock");
			}
			catch (ScapaJapiException ignore)
			{
				ignore.printStackTrace();
			}
	}
	*/

	public void run(String commandName, ControllersTree controllersTree) throws Exception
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
