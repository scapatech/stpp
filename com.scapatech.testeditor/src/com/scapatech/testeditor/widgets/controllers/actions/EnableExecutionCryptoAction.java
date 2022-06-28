package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.Map;

import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.ui.handlers.HandlerUtil;
import org.eclipse.ui.menus.UIElement;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.ExecutionCryptoDialog;
import com.scapatech.ui.widgets.dialogs.PwdDialog;

public class EnableExecutionCryptoAction extends ControllersTreeAction
{
	CtmController controller = null;
	
	public boolean enabled(ControllersTree controllersTree)
	{
		return (controller = getParentControllerFromSelection(controllersTree)) != null;
	}

	public Object execute(ExecutionEvent event) throws ExecutionException 
	{
		super.execute(event);

		HandlerUtil.toggleCommandState(event.getCommand());
		
		return null;
	}
	
	@SuppressWarnings("rawtypes")
	public void updateElement(UIElement element, Map map)
	{
		super.updateElement(element, map);
		
		if (controller != null)
			try
			{
				ScapaJapiController cntrlr = controller.getScapaJapiController();
				
				//boolean locked = cntrlr.getSecurityStatus(true) != 2;
				//element.setIcon(TestEditorPlugin.img.getImageDescriptor(locked?TestEditorImageManager.IMG_LOCK_CLOSED_EX:TestEditorImageManager.IMG_LOCK_OPEN_EX));
				//element.setText("Crypto for Runtime - " + (locked?"L":"Unl") + "ocked");

				element.setChecked(cntrlr.getSecurityStatus(true) == 2 || cntrlr.getPwdFileStatus() != 0);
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
			String title = "Runtime-Cryptography";

			try
			{
				ScapaJapiController cntrlr= controller.getScapaJapiController();
				
				boolean unlockForExecution = cntrlr.getSecurityStatus(true) == 2;
				boolean persistent = cntrlr.getPwdFileStatus() != 0;
				
				ExecutionCryptoDialog dialog = new ExecutionCryptoDialog(controllersTree.getShell(), unlockForExecution, persistent, title);
				dialog.open();
				
				if (dialog.getReturnCode() == Dialog.OK)
				{
					String pwd = null;
					boolean cancelled = false;
					
					boolean unlockForExecutionChanged = unlockForExecution != dialog.getUnlockForEditing();
					boolean persistentChanged = persistent != dialog.getPersistent();
					
					unlockForExecution = dialog.getUnlockForEditing();
					persistent = dialog.getPersistent();
					
					if ((unlockForExecution && unlockForExecutionChanged) || (persistent && persistentChanged))
					{
						int secSts = cntrlr.getSecurityStatus(true);
					
						String info = "Unlock Controller - " + controller.getHost() + ":" + controller.getPort() + (secSts == 0 ? "\n\n" + TestEditorPlugin.getString("SECSTS_INIT_DESC") : "");
						
						PwdDialog pwdDialog = new PwdDialog(controllersTree.getShell(), title, info, "Controller Password", secSts == 0);
						pwdDialog.open();
						
						if (pwdDialog.getReturnCode() == InputDialog.OK)
							cancelled = (pwd = pwdDialog.getPwd()) == null;
						else
							cancelled = true;
					}
					
					if (!cancelled)
					{
						if (unlockForExecutionChanged)
						{
							if (unlockForExecution)
								cntrlr.unlock(true, pwd);
							else
								cntrlr.lock(true);
						}
						
						if (persistentChanged)
							cntrlr.setPwdFileStatus(persistent?pwd:"");
						
						//getControllersView().refreshActions();

						MessageDialog.openInformation(controllersTree.getShell(), title, "Cryptography is now " + ExecutionCryptoDialog.descState(cntrlr.getPwdFileStatus() != 0, cntrlr.getSecurityStatus(true) == 2) + " for runtime-decryption by Test-Controllers.");
					}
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
