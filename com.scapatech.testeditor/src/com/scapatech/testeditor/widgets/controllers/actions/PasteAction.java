package com.scapatech.testeditor.widgets.controllers.actions;

import com.scapatech.testeditor.models.dirtiable.IEdit;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectUserFolder;
import com.scapatech.utils.logger.LogStack;

public class PasteAction extends EditorAction
{
	public boolean blocks(IEdit editor)
	{
		return !editor.enablePaste();
	}
	
	public boolean supportsMultiple()
	{
		return false;
	}
	
	public boolean applies(CtmElement element)
	{
		return element instanceof CtmProjectUserFolder;
	}

	public boolean pauseAutoRefresh()
	{
		return true;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		if (activeEditor != null)
		{
			activeEditor.doPaste();
		}
	}
}
