package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.Iterator;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.IStructuredSelection;

import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDb;
import com.scapatech.utils.logger.LogStack;

public class VacuumAction extends ControllersTreeAction
{
	public boolean enabled(ControllersTree controllersTree)
	{
		CtmElement selected = getSingleSelected(controllersTree);
		CtmElement visibleRoot = controllersTree.getVisibleRoot();
		
		if (selected != null && visibleRoot != null && selected == visibleRoot)
			return false;
		else
			return super.enabled(controllersTree);
	}

	public boolean applies(CtmElement element)
	{
		return 	element instanceof CtmResultsDb || element instanceof CtmProject;
	}
	
	public boolean supportsMultiple()
	{
		return true;
	}
	
	public boolean pauseAutoRefresh()
	{
		return true;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		CtmElement element = null;
		Iterator<?> selection = ((IStructuredSelection)controllersTree.getViewer().getSelection()).iterator();
		
		String errMsg = null;
		
		while (selection.hasNext() && errMsg == null)
		{
			try
			{
				element = (CtmElement)selection.next();
				
				if (element instanceof CtmProject)
					((CtmProject)element).getScapaJapiController().projectVacuum(((CtmProject)element).getName());
				else if (element instanceof CtmResultsDb)
					((CtmResultsDb)element).getScapaJapiController().projectVacuumResultsDb(((CtmResultsDb)element).getCtmProject().getName(), ((CtmResultsDb)element).getName());
			}
			catch (Exception e)
			{
				errMsg = e.getMessage();
			}
		}
		
		if (errMsg != null)
			MessageDialog.openError(controllersTree.getShell(), commandName + " Failed", "Unable to vacuum all selected items.\n\n" + errMsg);
	}
}
