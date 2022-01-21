package com.scapatech.ui.views.treeble;

import org.eclipse.jface.viewers.ISelectionProvider;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;

import com.scapatech.ui.views.control.ControlView;
import com.scapatech.ui.widgets.treeble.Treeble;

public abstract class TreebleView extends ControlView
{
	public void createWidget(Composite parent)
	{
		createTreeble(parent);
	}
	
	public Control getControlForPopupMenu()
	{
		return getTreeble().getViewer().getControl();
	}

	public Control getControl()
	{
		return getTreeble();
	}
	
	public ISelectionProvider getSelectionProvider()
	{
		return getTreeble().getViewer();
	}

	public abstract void createTreeble(Composite parent);
	
	public abstract Treeble getTreeble();
	
	public void refresh()
	{
		getTreeble().refresh();
	}
	
	public void refresh(Object element, boolean updateStructure)
	{
		getTreeble().refresh(element, updateStructure);
	}
}
