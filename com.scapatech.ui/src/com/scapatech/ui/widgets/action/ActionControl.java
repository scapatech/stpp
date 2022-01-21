package com.scapatech.ui.widgets.action;

import java.util.Iterator;

import org.eclipse.gef.ui.actions.ActionRegistry;
import org.eclipse.gef.ui.actions.SelectionAction;
import org.eclipse.gef.ui.actions.UpdateAction;
import org.eclipse.jface.action.IAction;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.action.Separator;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.ISelectionProvider;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.ui.IWorkbenchPart;

import com.scapatech.ui.views.control.IActionPlatform;

public abstract class ActionControl extends Composite implements IActionPlatform, ISelectionChangedListener
{
	private ActionRegistry actionRegistry = new ActionRegistry();
	private MenuManager popupMenuManager;
	IWorkbenchPart part;
	
	public ActionControl(Composite parent, IWorkbenchPart part)
	{
		super(parent, SWT.NONE);
		
		this.part = part;
		
		setLayout(new GridLayout());
		((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).verticalSpacing = 0;
		
		createControl(this);
		
		getControl().setLayoutData(new GridData(GridData.FILL_BOTH));
		
		refreshActions();
	}
	
	public abstract void createControl(Composite parent);
	
	public abstract Control getControl();
	
	public abstract void createActions();
	
	public abstract Control getControlForPopupMenu();

 	public abstract ISelectionProvider getSelectionProvider();

	public IWorkbenchPart getWorkbenchPart()
	{
		return part;
	}
	
	public void refreshActions()
	{
		popupMenuManager = new MenuManager();

		for (int i=0; i<IActionPlatform.groups.length; i++)
			popupMenuManager.add(new Separator(IActionPlatform.groups[i]));

		createActions();
		
		Control control = getControlForPopupMenu();
		
		if (control != null)
			control.setMenu(popupMenuManager.createContextMenu(control));
		
		ISelectionProvider provider = getSelectionProvider();
		
		if (provider != null)
		{
			provider.removeSelectionChangedListener(this);
			provider.addSelectionChangedListener(this);
		}
		
		updateActions();
	}
	
	void updateActions() 
	{
		Iterator iter = actionRegistry.getActions();
		while (iter.hasNext()) 
		{
			IAction action = (IAction)iter.next();		//actionRegistry.getAction(iter.next());
			if (action instanceof UpdateAction)
				((UpdateAction)action).update();
		}
	}
	
	
	public void createAction(IAction action, boolean isToolbar, boolean isMenu, String group)
	{
		actionRegistry.registerAction(action);
		
		if (isMenu)
			popupMenuManager.appendToGroup(group, action);
		
		if (action instanceof SelectionAction && getSelectionProvider() != null)
			((SelectionAction)action).setSelectionProvider(getSelectionProvider());
	}
	
	public void selectionChanged(SelectionChangedEvent event)
	{
		refreshActions();
	}
	
	protected Image getTitleImage()
	{
		return null;
	}
	
	protected String getTitle()
	{
		return "";
	}
}