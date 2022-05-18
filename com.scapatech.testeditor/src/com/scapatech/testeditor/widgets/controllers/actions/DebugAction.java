package com.scapatech.testeditor.widgets.controllers.actions;

import org.eclipse.jface.dialogs.Dialog;

import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;

public class DebugAction extends ControllersTreeAction
{
	CtmController controller = null;
	
	public boolean enabled(ControllersTree controllersTree)
	{
		return (controller = getParentControllerFromSelection(controllersTree)) != null;
	}

	public boolean supportsMultiple()
	{
		return false;
	}
	
	public void run(String commandName, ControllersTree controllersTree) throws Exception
	{
		if (controller != null)
		{
			int logLevel = controller.getScapaJapiController().getLogLevel();
			DebugDialog dd = new DebugDialog(controllersTree.getShell(), commandName, "Controller", logLevel);
			
			dd.open();
			
			if (dd.getReturnCode() == Dialog.OK && logLevel != dd.getLogLevel())
				controller.getScapaJapiController().setLogLevel(dd.getLogLevel());
		}
	}
}
