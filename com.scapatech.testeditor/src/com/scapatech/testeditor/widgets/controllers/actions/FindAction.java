package com.scapatech.testeditor.widgets.controllers.actions;

import com.scapatech.testeditor.models.dirtiable.IEdit;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmComponent;

public class FindAction extends EditorAction
{
	public boolean blocks(IEdit editor)
	{
		return !editor.enableFind();
	}
	
	public boolean supportsMultiple()
	{
		return false;
	}
	
	public boolean applies(CtmElement element)
	{
		return element instanceof CtmComponent;
	}

	public void run(String commandName, ControllersTree controllersTree) throws Exception
	{
		if (activeEditor != null)
		{
			activeEditor.doFind();
		}
	}
}
