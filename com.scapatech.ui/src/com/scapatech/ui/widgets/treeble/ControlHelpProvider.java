package com.scapatech.ui.widgets.treeble;

import java.util.ArrayList;

import org.eclipse.jface.action.IAction;
import org.eclipse.jface.action.IContributionItem;
import org.eclipse.jface.viewers.ISelectionProvider;
import org.eclipse.ui.IWorkbenchPart;

import com.scapatech.ui.help.IHelp;
import com.scapatech.ui.help.deprecated.HelpProviderUtils;
import com.scapatech.ui.help.deprecated.TypedHelpProvider;
import com.scapatech.ui.views.control.IActionPlatform;
import com.scapatech.utils.logger.LogStack;

public class ControlHelpProvider extends TypedHelpProvider implements IActionPlatform
{
	protected ArrayList<IHelp> actionHelpProviders = new ArrayList<IHelp>();
	
	public ControlHelpProvider(String id, String iconId)
	{
		super(HelpProviderUtils.CONTROL_TYPE, id, iconId);
	}
	
	public ArrayList <IHelp> getHelpSubTopicHelpProviders()
	{
		return actionHelpProviders;
	}
	
	public void createAction(IAction action, boolean isToolbar, boolean isMenu, String group)
	{
		actionHelpProviders.add((IHelp)action);
	}
	
	public void createItem(IContributionItem item, boolean isToolbar, boolean isMenu, String group)
	{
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
	
	public void refresh(){}
	
	public void refresh(Object element, boolean refreshStructure){}
}
