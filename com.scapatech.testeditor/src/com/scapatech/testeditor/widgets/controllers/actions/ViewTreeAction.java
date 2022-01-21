package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.Map;

import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.ui.IPartListener2;
import org.eclipse.ui.IViewReference;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.IWorkbenchPartReference;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.handlers.HandlerUtil;
import org.eclipse.ui.menus.UIElement;

import com.scapatech.testeditor.views.ConsoleView;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;

public class ViewTreeAction extends ControllersTreeAction implements IPartListener2
{
	IWorkbenchPage activePage;
	IViewReference viewRef;
	
	public ViewTreeAction()
	{
		activePage = PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage();
		viewRef = activePage.findViewReference(ConsoleView.VIEW_ID);
		
		//IViewPart view = activePage.findView(ConsoleView.VIEW_ID);
		
		activePage.addPartListener(this);
	}
	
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
		element.setChecked(activePage.getPartState(viewRef) != IWorkbenchPage.STATE_MAXIMIZED);
	}

	public void run(String commandName, ControllersTree controllersTree) throws Exception
	{
		activePage.toggleZoom(viewRef);
	}

	public void partActivated(IWorkbenchPartReference partRef) {}

	public void partBroughtToTop(IWorkbenchPartReference partRef) {} 

	public void partClosed(IWorkbenchPartReference partRef) {}

	public void partDeactivated(IWorkbenchPartReference partRef) {}

	public void partOpened(IWorkbenchPartReference partRef) {}

	public void partHidden(IWorkbenchPartReference partRef) {}

	public void partVisible(IWorkbenchPartReference partRef)
	{
		getControllersView().updateFrame();
	}

	public void partInputChanged(IWorkbenchPartReference partRef) {}
}
