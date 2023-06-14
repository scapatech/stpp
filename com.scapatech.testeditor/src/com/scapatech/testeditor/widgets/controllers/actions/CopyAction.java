package com.scapatech.testeditor.widgets.controllers.actions;

import com.scapatech.testeditor.models.dirtiable.IEdit;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmComponent;
import com.scapatech.utils.logger.LogStack;

public class CopyAction extends EditorAction
{
	public boolean blocks(IEdit editor)
	{
		return !editor.enableCopy();
	}
	
	public boolean applies(CtmElement element)
	{
		return element instanceof CtmComponent;
	}

	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		if (activeEditor != null)
		{
			activeEditor.doCopy();
		}
	}
}
