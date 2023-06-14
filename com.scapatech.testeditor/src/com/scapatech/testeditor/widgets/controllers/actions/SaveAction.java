package com.scapatech.testeditor.widgets.controllers.actions;

import com.scapatech.testeditor.models.dirtiable.IDirtiable;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.utils.logger.LogStack;

public class SaveAction extends ControllersTreeAction
{
	public boolean applies(CtmElement element)
	{
		return element instanceof IDirtiable && ((IDirtiable)element).isDirty();
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		controllersTree.saveElements(getApplicableSelection(controllersTree));
		
		postActionSelection = controllersTree.getViewer().getSelection();	
	}
}
