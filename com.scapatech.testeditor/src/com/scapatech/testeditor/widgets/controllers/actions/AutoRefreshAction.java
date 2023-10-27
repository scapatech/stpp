package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.Map;

import org.eclipse.ui.menus.UIElement;

import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.utils.logger.LogStack;

public class AutoRefreshAction extends ControllersTreeAction
{
	public boolean enabled(ControllersTree controllersTree)
	{
		return true;
	}

	@SuppressWarnings("rawtypes")
	public void updateElement(UIElement element, Map map)
	{
		super.updateElement(element, map);
		
		CtmControllers controllers = getCtmControllers();
		if (controllers != null)
			element.setChecked(controllers.getAutoRefresh());
	}

	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		CtmControllers ctmControllers = controllersTree.getCtmControllers();
		
		boolean autoRefresh = !ctmControllers.getAutoRefresh();
		
		if (autoRefresh)
			ctmControllers.setAutoRefreshPeriod(200, true); // If turning-on, cause a refresh almost immediately
		
		ctmControllers.setAutoRefresh(autoRefresh);
		
		controllersTree.getSettings().save();
	}
}
