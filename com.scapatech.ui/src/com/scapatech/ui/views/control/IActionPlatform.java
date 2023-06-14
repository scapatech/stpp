package com.scapatech.ui.views.control;

import org.eclipse.jface.action.IAction;
import org.eclipse.jface.action.IContributionItem;
import org.eclipse.jface.viewers.ISelectionProvider;
import org.eclipse.ui.IWorkbenchPart;

import com.scapatech.utils.logger.LogStack;

public interface IActionPlatform 
{
	public static final String GROUP_NEW = "com.scapatech.itsa.control.group.new"; //$NON-NLS-1$
	public static final String GROUP_COPY = "com.scapatech.itsa.control.group.copy"; //$NON-NLS-1$
	public static final String GROUP_EDIT = "com.scapatech.itsa.control.group.edit"; //$NON-NLS-1$
	public static final String GROUP_TOOLS = "com.scapatech.itsa.control.group.tools"; //$NON-NLS-1$
	public static final String GROUP_UNDO = "com.scapatech.itsa.control.group.undo"; //$NON-NLS-1$
	public static final String GROUP_VIEW = "com.scapatech.itsa.control.group.view"; //$NON-NLS-1$
	public static final String GROUP_MISC = "com.scapatech.itsa.control.group.misc"; //$NON-NLS-1$
	
	public static final String [] groups = new String[]{GROUP_NEW, GROUP_COPY, GROUP_EDIT, GROUP_TOOLS, GROUP_UNDO, GROUP_VIEW, GROUP_MISC};

	public void createAction(IAction action, boolean isToolbar, boolean isMenu, String group);
	
	public void createItem(IContributionItem item, boolean isToolbar, boolean isMenu, String group);
	
	public void refreshActions(LogStack logStack);
	
	public IWorkbenchPart getWorkbenchPart();
	
	public ISelectionProvider getSelectionProvider();
	
	public void refresh();
	
	public void refresh(Object element, boolean refreshStructure);
}
