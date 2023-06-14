package com.scapatech.testeditor.widgets.controllers.actions;

import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.license.LicenseDialog;
import com.scapatech.utils.logger.LogStack;

public class LicensingAction extends ControllersTreeAction
{
	public boolean enabled(ControllersTree controllersTree)
	{
		return true;
	}
	
	public boolean supportsMultiple()
	{
		return false;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		new LicenseDialog(controllersTree.getShell()).open();
	}
}
