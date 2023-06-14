package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.Map;

import org.eclipse.ui.IPartListener2;
import org.eclipse.ui.IViewReference;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.IWorkbenchPartReference;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.menus.UIElement;

import com.scapatech.testeditor.views.ConsoleView;
import com.scapatech.testeditor.views.ControllersView;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.utils.logger.LogStack;

public class ViewTreeAction extends ControllersTreeAction implements IPartListener2
{
	IWorkbenchPage activePage;
	IViewReference consoleViewRef;
	IViewReference controllersViewRef;
	
	public ViewTreeAction()
	{
		activePage = PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage();
		consoleViewRef = activePage.findViewReference(ConsoleView.VIEW_ID);
		controllersViewRef = activePage.findViewReference(ControllersView.VIEW_ID);
		activePage.addPartListener(this);
	}
	
	public boolean enabled(ControllersTree controllersTree)
	{
		return true;
	}

	@SuppressWarnings("rawtypes")
	public void updateElement(UIElement element, Map map)
	{
		element.setChecked(activePage.getPartState(consoleViewRef) != IWorkbenchPage.STATE_MAXIMIZED);
	}

	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		//getConsoleView().toggleViewState();
		activePage.toggleZoom(consoleViewRef);	// Why is this not working? - In the Eclipse code, WorkbenchPage calls getActiveElement which returns null for some reason???
		//activePage.toggleZoom(controllersViewRef);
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
