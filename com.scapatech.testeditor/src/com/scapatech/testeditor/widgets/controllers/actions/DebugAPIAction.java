package com.scapatech.testeditor.widgets.controllers.actions;

import org.eclipse.jface.dialogs.Dialog;

import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.utils.logger.LogStack;

public class DebugAPIAction extends ControllersTreeAction
{
	public boolean enabled(ControllersTree controllersTree)
	{
		return true;
	}

	public boolean supportsMultiple()
	{
		return true;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		int logLevel = controllersTree.getCtmControllers().scapaapi().getLogLevel();
		DebugDialog dd = new DebugDialog(controllersTree.getShell(), commandName, "ScapaAPI", logLevel);
		
		dd.open();
		
		if (dd.getReturnCode() == Dialog.OK && logLevel != dd.getLogLevel())
			controllersTree.getCtmControllers().scapaapi().setLogLevel(dd.getLogLevel());
	}
}
