package com.scapatech.ui.views.control;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.eclipse.gef.ui.actions.ActionRegistry;
import org.eclipse.gef.ui.actions.SelectionAction;
import org.eclipse.gef.ui.actions.UpdateAction;
import org.eclipse.jface.action.IAction;
import org.eclipse.jface.action.IContributionItem;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.action.Separator;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.ISelectionProvider;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.swt.events.DisposeEvent;
import org.eclipse.swt.events.DisposeListener;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Menu;
import org.eclipse.ui.IWorkbenchPart;
import org.eclipse.ui.part.ViewPart;

import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.help.HelpObject;
import com.scapatech.ui.help.IHelp;
import com.scapatech.ui.help.deprecated.HelpProviderUtils;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.utils.logger.LogStack;

public abstract class ControlView extends ViewPart implements IActionPlatform, ISelectionChangedListener, IHelp, DisposeListener, IDialogSettingsProvider
{
	private ActionRegistry actionRegistry = new ActionRegistry();
	private MenuManager popupMenuManager;
	
	protected ScapaDialogSettings settings;
	
	public void createPartControl(Composite parent)
	{
		getSettings().open();
		
		parent.setLayout(new FillLayout());

		createWidget(parent);
		
		ISelectionProvider provider = getSelectionProvider();
		if (provider != null)
			getSite().setSelectionProvider(provider);
	}
	
	public void refreshActions(LogStack logStack)
	{
		if (popupMenuManager != null)
		{
			Menu menu = popupMenuManager.getMenu();
			
			if (menu != null && !menu.isDisposed() && menu.getVisible())
				return;	// Pop-up menu is currently showing, so don't refresh it.
			else
				popupMenuManager.dispose();
		}
		
		popupMenuManager = new MenuManager();
		
		for (int i=0; i<IActionPlatform.groups.length; i++)
			popupMenuManager.add(new Separator(IActionPlatform.groups[i]));
		
		getViewSite().getActionBars().getToolBarManager().removeAll();

		for (int i=0; i<popupMenuManager.getItems().length; i++)
			getViewSite().getActionBars().getToolBarManager().add(popupMenuManager.getItems()[i]);
		
		createActions(logStack);

		Control control = getControlForPopupMenu();
		if (control != null)
			control.setMenu(popupMenuManager.createContextMenu(control));

		ISelectionProvider provider = getSelectionProvider();
		if (provider != null)
		{
			provider.removeSelectionChangedListener(this);
			provider.addSelectionChangedListener(this);
		}
		
		getViewSite().getActionBars().getToolBarManager().update(true);
		
		updateActions();
		
		getSite().registerContextMenu(getSite().getId() + "#PopupMenu", popupMenuManager, getSelectionProvider());
		
		popupMenuManager.update(true);
	}
	
	public IWorkbenchPart getWorkbenchPart()
	{
		return this;
	}
	
	public abstract void createWidget(Composite parent);
	
	public abstract Control getControlForPopupMenu();
	
	public abstract Control getControl();
	
	public abstract ISelectionProvider getSelectionProvider();
	
	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = new NullDialogSettings()) : settings;
	}
	
	public void putDialogSettings(IDialogSettings settings){}

	public void getDialogSettings(IDialogSettings settings){}
	
	public void createActions(LogStack logStack){}
	
	public void setFocus()
	{
		if (getControl() != null)
			getControl().setFocus();
	}
	
	public void widgetDisposed(DisposeEvent e)
	{
		getSettings().save();
	}
	
	public void dispose()
	{
		getSettings().save();
		
		if (getControl() != null)
			getControl().dispose();
		
		super.dispose();
	}
	
	/*
	public void init(IViewSite site) throws PartInitException
	{
		super.init(site);
		
		
		try
		{
			dialogSettings = new DialogSettings(site.getId());
			dialogSettings.load(getDialogSettingsFileName(site));
		}
		catch (Exception e)
		{
			ITSAUIPlugin.DBG.logVisibleWarning(e, "Unable to read " + site.getRegisteredName() + " View settings on initialisation", false);
		}
	}
	*/
	
	/*
	private final String getDialogSettingsFileName(IViewSite site)
	{
		return Platform.getStateLocation(Platform.getBundle(site.getPluginId())).append(site.getId() + ".xml").toOSString();
	}
	*/
	
	public void createAction(IAction action, boolean isToolbar, boolean isMenu, String group)
	{
		actionRegistry.registerAction(action);
		
		if (isToolbar)
			getViewSite().getActionBars().getToolBarManager().appendToGroup(group, action);
		
		if (isMenu)
			popupMenuManager.appendToGroup(group, action);
		
		if (action instanceof SelectionAction && getSelectionProvider() != null)
			((SelectionAction)action).setSelectionProvider(getSelectionProvider());
	}
	
	public void createItem(IContributionItem item, boolean isToolbar, boolean isMenu, String group)
	{
		if (isToolbar)
			getViewSite().getActionBars().getToolBarManager().appendToGroup(group, item);
		
		if (isMenu)
			popupMenuManager.appendToGroup(group, item);
	}

	void updateActions() 
	{
		Iterator<?> iter = actionRegistry.getActions();
		while (iter.hasNext()) 
		{
			IAction action = (IAction)iter.next();		//actionRegistry.getAction(iter.next());
			if (action instanceof UpdateAction)
				((UpdateAction)action).update();
		}
	}
	
	public void selectionChanged(SelectionChangedEvent event)
	{
		LogStack logStack = new LogStack(getPartName(), "SelectionChanged");
		
		refreshActions(logStack);
		
		//updateActions();
	}
	
	public abstract String getViewKey();
	
	public abstract String getViewIconFileName();
	
	public abstract String getSmallViewIconFileName();
	
	public String getHelpNameOfImplementingPlugin()
	{
		return HelpProviderUtils.getHelpProviderPluginId();
	}
	
	public IHelp getHelpParent()
	{
		return null;
	}
	
	public String getHelpCategory()
	{
		return "";
	}
	
	public String getHelpTitle()
	{
		return HelpProviderUtils.getHelpProviderTitle(HelpProviderUtils.VIEW_TYPE, getViewKey());
	}
	
	public String getHelpIcon()
	{
		return HelpProviderUtils.getHelpProviderIcon(ScapaUIImageManager.FOLDER_SCREENSHOTS, getViewIconFileName());
	}
	
	// TODO
	public String getHelpSmallIcon()
	{
		return HelpProviderUtils.getHelpProviderSmallIcon(getSmallViewIconFileName());
	}

	public String getHelpIntro()
	{
		return HelpProviderUtils.getHelpProviderIntro(HelpProviderUtils.VIEW_TYPE, getViewKey());
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		return HelpProviderUtils.getHelpDescriptions(HelpProviderUtils.VIEW_TYPE, getViewKey());
	}

	public String getHelpRelatedTopicsTitle()
	{
		return HelpProviderUtils.getHelpProviderRelatedTopicsTitle();
	}

	public ArrayList <HelpObject> getHelpRelatedTopics()
	{
		return null;
	}
	
	public String getHelpSubTopicsTitle()
	{
		return HelpProviderUtils.getHelpProviderSubTopicsTitle();
	}

	public ArrayList <String> getHelpSubTopics()
	{
		return null;
	}
	
	public ArrayList <IHelp> getHelpSubTopicHelpProviders()
	{
		ArrayList <IHelp> subs = new ArrayList <IHelp> ();
		createActionSubTopicHelpProviders(subs);
		return subs;
	}
	
	public void createActionSubTopicHelpProviders(List<IHelp> topics){}
	
	public boolean isWebsiteVisibleContent()
	{
		return true;
	}
}
