package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.model.results.CtmStppdb;
import com.scapatech.ui.widgets.Debugger;
import com.scapatech.utils.logger.LogStack;

public class AbortTestAction extends ControllersTreeAction
{
	public boolean applies(CtmElement element)
	{
		CtmRun run = null;
		try
		{
			run = element instanceof CtmRun ? (CtmRun)element : (element instanceof CtmStppdb ? ((CtmStppdb)element).getCtmRun() : null);
		}
		catch (ScapaJapiException ignore){}
		
		return run != null && run.isAbortable();
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception 
	{
		ArrayList<CtmElement> abortableRuns = getApplicableSelection(controllersTree);
		
		if (abortableRuns.size() > 0)
		{
			if (MessageDialog.openConfirm(controllersTree.getShell(), commandName, "Abort the selected, running Test" + (abortableRuns.size()>1?"s":"") + "?\n\nAre you sure?"))
			{
				for (int i=0; i<abortableRuns.size(); i++)
				{
					CtmElement element = abortableRuns.get(i);
					
					CtmRun run = element instanceof CtmRun ? (CtmRun)element : ((CtmStppdb)element).getCtmRun();
					
					try
					{
						run.getScapaJapiController().testControllerConnect(run.getLatestTestControllerPort(logStack)).abortTest();
					}
					catch (Exception e)
					{
						Debugger.showErrorDialog(controllersTree.getShell(), commandName + " Failed", "Abort " + run.getTypeLabel() + " '" + run.getTreeLabel() + "' Failed", e); //MessageDialog.openError(controllersTree.getShell(), commandName, "Abort " + run.getTypeLabel() + " '" + run.getTreeLabel() + "' Failed + \n\n" + e.getClass().getName() + " - " + e.getMessage());
					}
				}
			}
		}
	}
}
