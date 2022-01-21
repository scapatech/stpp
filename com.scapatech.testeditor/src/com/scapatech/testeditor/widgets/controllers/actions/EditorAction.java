package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.ArrayList;

import com.scapatech.testeditor.models.dirtiable.IEdit;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;

public abstract class EditorAction extends ControllersTreeAction
{
 	protected IEdit activeEditor;
 	
 	public boolean enabled(ControllersTree controllersTree)
 	{
 		boolean enabled = false;
 		
 		activeEditor = null;
 		
 		ArrayList<CtmElement> appsel = getApplicableSelection(controllersTree);
 		
		enabled = supportsMultiple() ? appsel.size() > 0 : appsel.size() == 1;
		
		/*
		// Even if no applicable elements are selected, we might still need to enable the command, but it will be applied not to the element itself, but to some sub-element within its editor (e.g. an API call within the Task Editor)
		IStructuredSelection selection = (IStructuredSelection)controllersTree.getViewer().getSelection();
		if (selection != null && selection.size() == 1)
		{
			if (!getControllersView().getControllersTree().getTreeViewer().getTree().isFocusControl())
			{
	 			activeEditor = getConsoleView().getConsoleWidget().getIEditor();
	 		
	 			if (activeEditor != null)
	 				enabled = !blocks(activeEditor);
			}
 		}
 		*/
 		
 		return enabled;
 	}
 	
 	public abstract boolean blocks(IEdit editor);
}
