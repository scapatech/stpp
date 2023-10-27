package com.scapatech.testeditor.widgets.controllers.actions;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.utils.logger.LogStack;

public class UpgradeAction extends ControllersTreeAction
{
	public boolean enabled(ControllersTree controllersTree)
	{
		boolean enabled = false;

		CtmController c = getCtmControllerFromSelection(controllersTree);
		
		if (c != null)
			try{enabled = c.getScapaJapiController().needsUpgrade();}catch (Exception ignore){}
		
		return enabled;
	}
	
	public boolean supportsMultiple()
	{
		return false;
	}
	
	public boolean pauseAutoRefresh()
	{
		return true;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		CtmController controller = getCtmControllerFromSelection(controllersTree);
		
		if (controller != null)
		{
			ScapaJapiController controllerApi = controller.getScapaJapiController();
			
			if (controllerApi.needsUpgrade())
			{
				Exception exc = null;
			
				try
				{
					controllerApi.upgrade();
					
					controller.scan(controllerApi, null, true, controllersTree, null, null);
					
					postActionFullRefresh = true;
				}
				catch (Exception e)
				{
					exc = e;
				}
			
				if (exc != null)
					throw exc;
			}
			else
				throw new SCException(SCProtocol.USEAGE_ERR, "The Controller's workspace is already upgraded.");
		}
	}
	
	private CtmController getCtmControllerFromSelection(ControllersTree controllersTree)
	{
		CtmController ctmController = null;
		CtmElement visibleRoot = controllersTree.getVisibleRoot();

		if (visibleRoot != null)
		{
			// We're zoomed-in. We don't want to allow a controller upgrade when we're zoomed-into a Project or deeper.
			
			// Special case - the visible root is, specifically, a CtmController
			if (visibleRoot instanceof CtmController)
				ctmController = (CtmController)visibleRoot;
		}
		else
		{
			CtmElement sel = getSingleSelected(controllersTree);
			
			if (sel != null)
				ctmController = sel.getCtmController();
			
			if (ctmController == null && controllersTree.getCtmControllers().getControllersCount() == 1)
				ctmController = controllersTree.getCtmControllers().getControllers().get(0);
		}
		
		return ctmController;
	}
}
