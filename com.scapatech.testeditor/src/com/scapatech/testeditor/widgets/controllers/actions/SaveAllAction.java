package com.scapatech.testeditor.widgets.controllers.actions;

import com.scapatech.testeditor.widgets.controllers.ControllersTree;

public class SaveAllAction extends ControllersTreeAction
{
	public boolean enabled(ControllersTree controllersTree)
	{
		return controllersTree.getAllDirtyCtmElements(true).size() > 0;
	}
	
	public void run(String commandName, ControllersTree controllersTree)throws Exception
	{
		postActionSelection = controllersTree.getViewer().getSelection();
		
		controllersTree.saveElements(controllersTree.getAllDirtyCtmElements(false));
	}
}
