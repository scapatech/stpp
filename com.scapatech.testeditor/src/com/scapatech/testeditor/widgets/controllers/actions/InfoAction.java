package com.scapatech.testeditor.widgets.controllers.actions;

import org.eclipse.jface.dialogs.Dialog;

import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.ui.widgets.dialogs.TextMessageDialog;
import com.scapatech.utils.logger.LogStack;

public class InfoAction extends ControllersTreeAction
{
	public boolean supportsMultiple()
	{
		return false;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		CtmElement selected = getSingleSelected(controllersTree);
		if (selected != null)
			new TextMessageDialog(controllersTree.getShell(), 1, selected.getTypeLabel() + " - Information", selected.getInformation(), null, getClass().getSimpleName() + Dialog.class.getSimpleName()).open();
	}
}
