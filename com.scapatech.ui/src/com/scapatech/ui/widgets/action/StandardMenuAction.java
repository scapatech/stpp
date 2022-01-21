/*******************************************************************************
 * Copyright (c) 2005 Scapa Technologies Limited
 *
 * Contributors:
 *     Neil Sanderson - initial API and implementation
 *******************************************************************************/
package com.scapatech.ui.widgets.action;

import java.util.ArrayList;

import org.eclipse.gef.ui.actions.SelectionAction;
import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.ActionContributionItem;
import org.eclipse.jface.action.IAction;
import org.eclipse.jface.action.IMenuCreator;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Menu;

import com.scapatech.ui.help.IHelp;
import com.scapatech.ui.views.control.IActionPlatform;

public abstract class StandardMenuAction extends StandardSelectionAction implements IMenuCreator
{
	Menu subMenu, controlMenu;
	
	public StandardMenuAction(IActionPlatform platform, String id, String imageId)
	{
		super(platform, id, imageId, IAction.AS_DROP_DOWN_MENU);
		
		setLazyEnablementCalculation(false);
	}

	protected abstract StandardAction [] getActions();
	
	protected void init() 
	{
		super.init();
		
		setMenuCreator(this);
	}
	
	public Menu getMenu(Menu parent) 
	{
		if (subMenu != null)
			subMenu.dispose();
		
		subMenu= new Menu(parent);
		
		addActions(subMenu);
		
		return subMenu;
	}


	public Menu getMenu(Control parent) 
	{
		if (controlMenu != null)
			controlMenu.dispose();
		
		controlMenu= new Menu(parent);
		
		addActions(controlMenu);

		return controlMenu;
	}
	
	protected void addActions(Menu menu)
	{
		for (int i=0; i<getActions().length; i++)
		{
			try
			{
				addActionToMenu(menu, getActions()[i]);
			}
			catch (Exception e){}
		}
	}

	protected void addActionToMenu(Menu parent, Action action) 
	{
		ActionContributionItem item= new ActionContributionItem(action);
		item.fill(parent, -1);		
	}
	
	public void dispose() 
	{
		if (subMenu != null)  
		{
			subMenu.dispose();
			subMenu= null;
		}
		
		if (controlMenu != null)  
		{
			controlMenu.dispose();
			controlMenu= null;
		}
		
	}
	
	public void update()
	{
		super.update();
		
		for (int i=0; i<getActions().length; i++)
		{
			try
			{
				((SelectionAction)getActions()[i]).update();
			}
			catch (Exception e){}
		}
	}
	
	public ArrayList <IHelp> getHelpSubTopicHelpProviders()
	{
		ArrayList<IHelp> subTopicProviders = new ArrayList<IHelp>(); 

		StandardAction [] actions = getActions();
		for (int i=0; i<actions.length; i++)
			subTopicProviders.add(actions[i]);
		
		return subTopicProviders;
	}
	
}
