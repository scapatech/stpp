package com.scapatech.testeditor.widgets.controllers.actions;

import org.eclipse.jface.viewers.StructuredSelection;

import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;

public class NewControllerAction extends ControllersTreeAction
{
	public boolean enabled(ControllersTree controllersTree)
	{
		return controllersTree.getCtmControllers().getZoomee().equals(""); // Enabled if not zoomed-in
	}
	
	public void run(String commandName, ControllersTree controllersTree) throws Exception
	{
		//String methodDesc = getClass().getSimpleName() + "(" + commandName + ").run";
		
		CtmController newController = controllersTree.getCtmControllers().createAddController(controllersTree.getShell());
	
		if (newController != null)
		{
			controllersTree.getSettings().save();
			
			controllersTree.getViewer().refresh();
			
			controllersTree.addToExpanded(newController, true);
			
			//newController.startPolling(methodDesc, controllersTree, false);
			
			if (!controllersTree.getCtmControllers().getMinimalTree() || newController.isVisibleInMinimalTree())
				postActionSelection = new StructuredSelection(newController);
		}
	}
}
