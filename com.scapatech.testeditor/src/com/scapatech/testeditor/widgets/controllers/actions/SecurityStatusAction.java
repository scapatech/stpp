package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.Map;

import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.ui.handlers.HandlerUtil;
import org.eclipse.ui.menus.UIElement;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.ui.widgets.dialogs.PwdDialog;

public class SecurityStatusAction extends ControllersTreeAction
{
	CtmController controller = null;
	
	public boolean enabled(ControllersTree controllersTree)
	{
		return (controller = getParentControllerFromSelection(controllersTree)) != null;
	}

	/*
	public Object execute(ExecutionEvent event) throws ExecutionException 
	{
		super.execute(event);

		HandlerUtil.toggleCommandState(event.getCommand());
		
		return null;
	}
	*/
	
	@SuppressWarnings("rawtypes")
	public void updateElement(UIElement element, Map map)
	{
		super.updateElement(element, map);
		
		if (controller != null)
			try
			{
				boolean locked = controller.getScapaJapiController().getSecurityStatus() != 2;
				//element.setChecked(!locked);
				element.setIcon(TestEditorPlugin.img.getImageDescriptor(locked?TestEditorImageManager.IMG_LOCK_OPEN:TestEditorImageManager.IMG_LOCK_CLOSED));
				element.setText((locked?"Unl":"L") + "ock Controller");
			}
			catch (ScapaJapiException ignore)
			{
				ignore.printStackTrace();
			}

		
		//CtmControllers controllers = getCtmControllers();
		//if (controllers != null)
		//	element.setChecked(controllers.getShowSpecialFolder(CtmControllerSpecialFolder.TASKS));

		//ControllersView cv = getControllersView();
		//if (cv != null)
		//	element.setChecked(cv.getControllersTree().getCtmControllers().getShowSpecialFolder(CtmControllerSpecialFolder.TASKS));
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
				
				if (secSts == 2)
				{
					title = "Lock Controller";
					
					String info = "Lock Controller - " + controller.getHost() + ":" + controller.getPort() + "\n\nLocking a controller means disabling its cryptographic capabilities.\nTo re-enable them, the Controller will have to be unlocked with the Controller Password.\n\nAre you sure you want to lock the Controller?";
					
					if (MessageDialog.openConfirm(controllersTree.getShell(), title, info))
					{
						cntrlr.lock();
						
						getControllersView().refreshActions();
						
						MessageDialog.openInformation(controllersTree.getShell(), title, "Controller is now 'locked' - Cryptography is DISABLED.");
					}
				}
				else
				{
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
								
								MessageDialog.openInformation(controllersTree.getShell(), title, "Controller is now 'unlocked' - Cryptography is ENABLED.");
							}
							catch (ScapaJapiException ex)
							{
								MessageDialog.openError(controllersTree.getShell(), title, "Controller unlock failed.\n\n" + ex.getMessage());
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
