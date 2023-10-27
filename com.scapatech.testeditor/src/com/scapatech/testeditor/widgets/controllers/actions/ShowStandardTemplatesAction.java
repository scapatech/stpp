package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.Map;

import org.eclipse.ui.menus.UIElement;

import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllerSpecialFolder;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.utils.logger.LogStack;

public class ShowStandardTemplatesAction extends ControllersTreeAction
{
	public boolean enabled(ControllersTree controllersTree)
	{
		return controllersTree.getCtmControllers().getZoomee().equals(""); // Enabled if not zoomed-in
	}

	@SuppressWarnings("rawtypes")
	public void updateElement(UIElement element, Map map)
	{
		super.updateElement(element, map);

		CtmControllers controllers = getCtmControllers();
		if (controllers != null)
			element.setChecked(controllers.getShowSpecialFolder(CtmControllerSpecialFolder.STANDARD_TEMPLATES));
	}

	public boolean pauseAutoRefresh()
	{
		return true;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		CtmControllers ctmControllers = controllersTree.getCtmControllers();
		
		ctmControllers.setShowSpecialFolder(!ctmControllers.getShowSpecialFolder(CtmControllerSpecialFolder.STANDARD_TEMPLATES), CtmControllerSpecialFolder.STANDARD_TEMPLATES);
		
		controllersTree.getSettings().save();
		
		postActionFullRefresh = true;
	}
}
