package com.scapatech.ui.widgets.action;

import org.eclipse.jface.viewers.ISelectionProvider;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.ui.IWorkbenchPart;

import com.scapatech.ui.widgets.treeble.Treeble;

public abstract class ActionTreeble extends ActionControlWithToolbar
{
	public ActionTreeble(Composite parent, IWorkbenchPart part)
	{
		super(parent, part);
	}
	
	public abstract void createTreeble(Composite parent);
	
	public abstract Treeble getTreeble();	

	public Control getControlForPopupMenu()
	{
		return getTreeble().getViewer().getControl();
	}

	public void createControl(Composite parent)
	{
		createTreeble(parent);
	}
	
	public Control getControl()
	{
		return getTreeble();
	}
	
 	public ISelectionProvider getSelectionProvider()
	{
		return getTreeble().getViewer();
	}
}