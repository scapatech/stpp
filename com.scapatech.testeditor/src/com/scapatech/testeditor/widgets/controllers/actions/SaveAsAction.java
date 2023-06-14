package com.scapatech.testeditor.widgets.controllers.actions;

import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmComponent;
import com.scapatech.testeditor.widgets.controllers.model.projects.tests.CtmTest;
import com.scapatech.utils.logger.LogStack;

public class SaveAsAction extends ControllersTreeAction
{
	public boolean applies(CtmElement element)
	{
		return (element instanceof CtmComponent && ((CtmComponent)element).isDirty()) || (element instanceof CtmTest && ((CtmTest)element).isDirty());
	}
	
	public boolean supportsMultiple()
	{
		return false;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		MessageDialog.openInformation(controllersTree.getShell(), commandName, "Save As... not yet implemented.");
	}
}
