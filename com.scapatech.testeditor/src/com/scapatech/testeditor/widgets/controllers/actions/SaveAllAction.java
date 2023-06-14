package com.scapatech.testeditor.widgets.controllers.actions;

import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.utils.logger.LogStack;

public class SaveAllAction extends ControllersTreeAction
{
	public boolean enabled(ControllersTree controllersTree)
	{
		return controllersTree.getAllDirtyCtmElements(true).size() > 0;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree)throws Exception
	{
		postActionSelection = controllersTree.getViewer().getSelection();
		
		controllersTree.saveElements(controllersTree.getAllDirtyCtmElements(false));
	}
}
