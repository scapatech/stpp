package com.scapatech.testeditor.widgets.controllers.actions;

import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.utils.logger.LogStack;

public class SaveAllAction extends ControllersTreeAction
{
	public boolean enabled(ControllersTree controllersTree)
	{
		return controllersTree.getAllDirtyCtmElements(true).size() > 0;
	}
	
	public boolean pauseAutoRefresh()
	{
		return true;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree)throws Exception
	{
		controllersTree.saveElements(controllersTree.getAllDirtyCtmElements(false));
	}
}
