package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.ArrayList;

import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmRunningTestsTreeNode;
import com.scapatech.utils.logger.LogStack;

public class RefreshAction extends ControllersTreeAction
{
	public boolean enabled(ControllersTree controllersTree)
	{
		return true;
	}

	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		postActionSelection = controllersTree.getViewer().getSelection();
		
		CtmControllers controllersElement = controllersTree.getCtmControllers();
		
		CtmRunningTestsTreeNode runningTests = controllersElement.getCtmTestControllers().createTreeModel(null);
		
		ArrayList<CtmController> controllers = controllersElement.getControllers();
		
		for (int i=0; i<controllers.size(); i++)
		{
			CtmController controller = controllers.get(i);
			
			controller.scan(controller.getScapaJapiController(), null, true, controllersTree, runningTests, null);
		}
		
		// This one would be be bad here, because it would utlimately invoke configure() on ControllersTree
		// which would cause popup menu actions to be refreshed and thus cause a deadlocked conch.
		// controllersTree.refresh(); 
		
		// This one is safe here
		controllersTree.getViewer().refresh();
	}
}
