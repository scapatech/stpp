package com.scapatech.testeditor.views;

import org.eclipse.gef.ui.actions.ActionRegistry;
import org.eclipse.jface.action.GroupMarker;
import org.eclipse.jface.action.IAction;
import org.eclipse.jface.action.IContributionItem;
import org.eclipse.jface.action.ICoolBarManager;
import org.eclipse.jface.action.IToolBarManager;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.action.ToolBarContributionItem;
import org.eclipse.jface.viewers.ISelectionProvider;
import org.eclipse.ui.IWorkbenchPart;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.commands.ICommandService;
import org.eclipse.ui.handlers.IHandlerService;
import org.eclipse.ui.internal.WorkbenchWindow;

import com.scapatech.ui.views.control.IActionPlatform;
import com.scapatech.utils.logger.LogStack;

/**
 * This class presents the Frame (main window) as an IActionPlatform
 * 
 * @author NeilS
 *
 */
public class FrameActionPlatform implements IActionPlatform
{
	ActionRegistry actionRegistry;
	IWorkbenchWindow window;
	MenuManager menu;
	MenuManager componentMenu;
	
	ICoolBarManager coolbar;
	IToolBarManager componentToolbar;

	ICommandService commandService;
	IHandlerService handlerService;
	
	public FrameActionPlatform()
	{
		actionRegistry = new ActionRegistry();
		window = PlatformUI.getWorkbench().getActiveWorkbenchWindow();
		
		commandService = (ICommandService)window.getService( ICommandService.class );
		handlerService = (IHandlerService)window.getService( IHandlerService.class );
		
		/* 
		 * For now, we're creating dynamic (programmed) actions on the Eclipse main window menus and toolbar
		 * by using these discouraged/deprecated techniques to get the actual MenuManager and ToolBarManager directly.
		 * 
		 * This will probably break when we update our Eclipse version.
		 * 
		 * There must be a more correct (more future-proof) way of doing this, presumably by using the
		 * ICommandService and IHandlerService.
		 * 
		 * Something like this maybe...
		 * 
		 *
				String newCommandId = "com.scapatech.wibble.wobble";
				
				Command command = commandService.getCommand(newCommandId);
				
		        command.define( "Wobble", "Wibble", commandService.getCategory("com.scapatech.component.commands"));
		        
		        handlerService.activateHandler( command.getId(), new AbstractHandler()
		        {
		            public Object execute( ExecutionEvent event ) throws ExecutionException
		            {
		                System.out.println( "Command executed !" );
		                return null;
		            }
		        } );
		 */
		
		if (window instanceof WorkbenchWindow)
		{
			menu = ((WorkbenchWindow)window).getMenuManager();
			
			if (menu !=  null)
			{
				componentMenu = (MenuManager)menu.find("com.scapatech.console.menu.component");
				
				if (componentMenu == null)
					new Exception(getClass().getSimpleName() + " can't find frame's 'Component' MenuManager.").printStackTrace();
			}
			else
				new Exception(getClass().getSimpleName() + " can't get frame's main MenuManager.").printStackTrace();
			
			coolbar = ((WorkbenchWindow)window).getCoolBarManager2();
			
			if (coolbar != null)
			{
				IContributionItem ci = coolbar.find("com.scapatech.console.toolbar.component");
				
				if (ci instanceof ToolBarContributionItem)
					componentToolbar = ((ToolBarContributionItem)ci).getToolBarManager();
				
				if (componentToolbar == null)
					new Exception(getClass().getSimpleName() + " can't find frame's 'Component' ToolBarManager.").printStackTrace();
			}
			else
				new Exception(getClass().getSimpleName() + " can't get frame's main CoolBarManager.").printStackTrace();
		}
	}
	
	public void createAction(IAction action, boolean isToolbar, boolean isMenu,	String group)
	{
	}

	public void createItem(IContributionItem item, boolean isToolbar, boolean isMenu, String group)
	{
		if (isMenu && componentMenu != null)
			componentMenu.add(item);
		
		if (isToolbar && componentToolbar != null)
			componentToolbar.add(item);
	}
	
	public void clear()
	{
		if (componentMenu != null)
		{
			IContributionItem [] items = componentMenu.getItems();
			
			for (int i=0; i<items.length; i++)
				if (!(items[i] instanceof GroupMarker))
					componentMenu.remove(items[i]);
		}

		if (componentToolbar != null)
		{
			IContributionItem [] items = componentToolbar.getItems();
			
			for (int i=0; i<items.length; i++)
				//if (!(items[i] instanceof GroupMarker))
					componentToolbar.remove(items[i]);
		}
	}

	public void refreshActions(LogStack logStack)
	{
	}

	public IWorkbenchPart getWorkbenchPart() 
	{
		return null;
	}

	public ISelectionProvider getSelectionProvider()
	{
		return null;
	}

	public void refresh()
	{
		if (componentMenu != null)
			componentMenu.updateAll(true);
		
		if (menu != null)
			menu.updateAll(true);
		
		commandService.refreshElements("com.scapatech.console.menu.component", null);
		
		if (componentToolbar != null)
			componentToolbar.update(true);
		
		if (coolbar != null)
			coolbar.update(true);
		
		commandService.refreshElements("com.scapatech.console.toolbar.component", null);
	}

	public void refresh(Object element, boolean refreshStructure)
	{
	}
}
