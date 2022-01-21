package com.scapatech.ui.widgets.action;

import java.util.Iterator;

import org.eclipse.gef.ui.actions.ActionRegistry;
import org.eclipse.gef.ui.actions.SelectionAction;
import org.eclipse.gef.ui.actions.UpdateAction;
import org.eclipse.jface.action.IAction;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.action.Separator;
import org.eclipse.jface.action.ToolBarManager;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.ISelectionProvider;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.ui.IWorkbenchPart;

import com.scapatech.ui.views.control.IActionPlatform;

public abstract class ActionControlWithToolbar extends Composite implements IActionPlatform, ISelectionChangedListener
{
	private ActionRegistry actionRegistry = new ActionRegistry();
	private MenuManager popupMenuManager;
	ToolBarManager manager;
	IWorkbenchPart part;
	
	Composite titleComposite;
	Label iconLabel, titleLabel;
	
	public ActionControlWithToolbar(Composite parent, IWorkbenchPart part)
	{
		super(parent, SWT.NONE);
		
		this.part = part;
		
		setLayout(new GridLayout());
		((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).verticalSpacing = 0;
		
		titleComposite = new Composite(this, SWT.NONE);
		titleComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		titleComposite.setLayout(new GridLayout(3, false));
		((GridLayout)titleComposite.getLayout()).marginWidth = 3;
		((GridLayout)titleComposite.getLayout()).marginHeight = 0;
		((GridLayout)titleComposite.getLayout()).verticalSpacing = 0;
		
		iconLabel = new Label(titleComposite, SWT.NONE);
		titleLabel = new Label(titleComposite, SWT.NONE);
		titleLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));

		manager = new ToolBarManager(SWT.FLAT);
		manager.createControl(titleComposite);
		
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

		manager.removeAll();

		for (int i=0; i<popupMenuManager.getItems().length; i++)
			manager.add(popupMenuManager.getItems()[i]);
		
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
		
		iconLabel.setImage(getTitleImage());
		titleLabel.setText(getTitle());
		
		manager.update(true);
		titleComposite.layout(true);
		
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
		
		if (isToolbar)
			manager.appendToGroup(group, action);
		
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