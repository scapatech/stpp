package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.List;
import java.util.Map;

import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.ui.handlers.HandlerUtil;
import org.eclipse.ui.menus.UIElement;

import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.model.results.CtmStppdb;

public class UseAdvancedRunViewAction extends ControllersTreeAction
{
	public boolean enabled(ControllersTree controllersTree)
	{
		return true;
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
			element.setChecked(controllers.getUseAdvancedRunView());

		//ControllersView cv = getControllersView();
		//if (cv != null)
		//	element.setChecked(cv.getControllersTree().getCtmControllers().getUseAdvancedRunView());
	}

	public void run(String commandName, ControllersTree controllersTree) throws Exception
	{
		List selectionList = controllersTree.getSelectedObjects();
		Object selected;
		if (selectionList.size() == 1 && ((selected = selectionList.get(0)) instanceof CtmRun || selected instanceof CtmStppdb))
			postActionSelection = controllersTree.getViewer().getSelection();
		else
			postActionSelection = null;
		
		CtmControllers ctmControllers = controllersTree.getCtmControllers();
		
		ctmControllers.setUseAdvancedRunView(!ctmControllers.getUseAdvancedRunView());
		
		controllersTree.getSettings().save();
	}
}
