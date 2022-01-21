package com.scapatech.testeditor.widgets.controllers.actions;

import org.eclipse.jface.dialogs.Dialog;

import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;

public class DebugAction extends ControllersTreeAction
{
	public boolean applies(CtmElement element)
	{
		return element instanceof CtmController; 
	}

	public boolean supportsMultiple()
	{
		return false;
	}
	
	public void run(String commandName, ControllersTree controllersTree) throws Exception
	{
		CtmController selected = (CtmController)getSingleSelected(controllersTree);
		if (selected != null)
		{
			int logLevel = selected.getScapaJapiController().getLogLevel();
			DebugDialog dd = new DebugDialog(controllersTree.getShell(), commandName, "Controller", logLevel);
			
			dd.open();
			
			if (dd.getReturnCode() == Dialog.OK && logLevel != dd.getLogLevel())
				selected.getScapaJapiController().setLogLevel(dd.getLogLevel());
		}
	}
}
