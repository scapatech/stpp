package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.Map;

import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.ui.handlers.HandlerUtil;
import org.eclipse.ui.menus.UIElement;

import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllerSpecialFolder;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;

public class ShowStandardTemplatesAction extends ControllersTreeAction
{
	public boolean enabled(ControllersTree controllersTree)
	{
		return controllersTree.getCtmControllers().getZoomee().equals(""); // Enabled if not zoomed-in
	}

	public Object execute(ExecutionEvent event) throws ExecutionException 
	{
		super.execute(event);

		HandlerUtil.toggleCommandState(event.getCommand());
		
		return null;
	}
	
	@SuppressWarnings("rawtypes")
	public void updateElement(UIElement element, Map map)
	{
		super.updateElement(element, map);

		CtmControllers controllers = getCtmControllers();
		if (controllers != null)
			element.setChecked(controllers.getShowSpecialFolder(CtmControllerSpecialFolder.STANDARD_TEMPLATES));

		//ControllersView cv = getControllersView();
		//if (cv != null)
		//	element.setChecked(cv.getControllersTree().getCtmControllers().getShowSpecialFolder(CtmControllerSpecialFolder.SYSTEM_TEMPLATES));
	}

	public void run(String commandName, ControllersTree controllersTree) throws Exception
	{
		CtmControllers ctmControllers = controllersTree.getCtmControllers();
		
		ctmControllers.setShowSpecialFolder(!ctmControllers.getShowSpecialFolder(CtmControllerSpecialFolder.STANDARD_TEMPLATES), CtmControllerSpecialFolder.STANDARD_TEMPLATES);
		
		controllersTree.getSettings().save();
		
		postActionFullRefresh = true;
	}
}
