package com.scapatech.console;

import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.ui.application.IWorkbenchConfigurer;
import org.eclipse.ui.application.IWorkbenchWindowConfigurer;
import org.eclipse.ui.application.WorkbenchAdvisor;
import org.eclipse.ui.application.WorkbenchWindowAdvisor;

import com.scapatech.testeditor.views.ConsoleView;
import com.scapatech.testeditor.views.ControllersView;
import com.scapatech.testeditor.widgets.controllers.ConsoleWidget;
import com.scapatech.testeditor.widgets.controllers.actions.ControllersTreeAction;

public class ConsoleWorkbenchAdvisor extends WorkbenchAdvisor
{
	private static final String PERSPECTIVE_ID = "com.scapatech.console.perspective"; //$NON-NLS-1$

    public WorkbenchWindowAdvisor createWorkbenchWindowAdvisor(IWorkbenchWindowConfigurer configurer)
    {
        return new ConsoleWorkbenchWindowAdvisor(configurer);
    }

	public String getInitialWindowPerspectiveId()
	{
		return PERSPECTIVE_ID;
	}

	public void initialize(IWorkbenchConfigurer configurer) 
	{ 
		super.initialize(configurer); 
		
		configurer.setSaveAndRestore(true);
	} 
	
	public void postStartup()
	{
		super.postStartup();
		
		ControllersView controllersView = ControllersTreeAction.getControllersView();
		//ControllersTree controllersTree = controllersView.getControllersTree();
		ConsoleView consoleView = ControllersTreeAction.getConsoleView();
		ConsoleWidget consoleWidget = consoleView.getConsoleWidget();
		
		// Initialise selection in ControllersTree (forces the model to be fully synched with the back-end, right down the full selection path) 
		//controllersTree.setSelectionDisplayer(consoleWidget);
		//consoleWidget.selectionChanged(controllersView, controllersTree.getTreeViewer().getSelection());
		
		controllersView.upgradeWorkspaces();
		
		controllersView.setSelectionDisplayer(consoleWidget);
		ISelection selection = controllersView.getControllersTree().getTreeViewer().getSelection();
		if (selection == null || selection.isEmpty())
		{
			if (controllersView.getControllersTree().getVisibleRoot() != null)
				selection = new StructuredSelection(controllersView.getControllersTree().getVisibleRoot());
		}
		consoleWidget.selectionChanged(controllersView, selection);
		
		controllersView.updateFrame();	// Update Window title, and forces enablement/disablement re-evaluation of plugin.xml commands, based on current selection.
		
		controllersView.refreshActions(); // Refresh all commands
		
		controllersView.startPolling();	// Start the main UI-auto-refresh polling thread
	}
	
	public boolean preShutdown()
	{
		boolean doShutdown = true;
		
		try
		{
			if ((doShutdown = ControllersTreeAction.getControllersView().getControllersTree().handleShutdownRequested()))
				doShutdown = super.preShutdown();
		}
		catch (Throwable t){}
		
		return doShutdown;
	}
}
