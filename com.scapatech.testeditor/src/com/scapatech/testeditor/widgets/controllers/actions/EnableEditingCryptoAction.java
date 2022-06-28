package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.Map;

import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.ui.handlers.HandlerUtil;
import org.eclipse.ui.menus.UIElement;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.EditingCryptoDialog;

public class EnableEditingCryptoAction extends ControllersTreeAction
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
				//boolean locked = controller.getScapaJapiController().getSecurityStatus(false) != 2;
				//element.setIcon(TestEditorPlugin.img.getImageDescriptor(locked?TestEditorImageManager.IMG_LOCK_CLOSED:TestEditorImageManager.IMG_LOCK_OPEN));
				//element.setText("Crypto for Editing - " + (locked?"L":"Unl") + "ocked");

				element.setChecked(controller.getScapaJapiController().getSecurityStatus(false) == 2);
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
			String title = "Editor-Cryptography";

			try
			{
				ScapaJapiController cntrlr= controller.getScapaJapiController();
				
				EditingCryptoDialog dialog = new EditingCryptoDialog(controllersTree.getShell(), cntrlr.getSecurityStatus(false) == 2, title);
				dialog.open();
				
				if (dialog.getReturnCode() == Dialog.OK)
				{
					if (dialog.getUnlockForEditing())
						TestEditorPlugin.unlockController(controllersTree.getShell(), getControllersView(), cntrlr, false);
					else
					{
						cntrlr.lock(false);
						MessageDialog.openInformation(controllersTree.getShell(), title, "Cryptography is now DISABLED for Component-Editing by this Scapa Console.");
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
