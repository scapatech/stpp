package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.ArrayList;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.model.results.CtmStppdb;
import com.scapatech.ui.widgets.Debugger;
import com.scapatech.utils.logger.LogStack;

public class CompleteTestAction extends ControllersTreeAction
{
	public boolean applies(CtmElement element)
	{
		CtmRun run = null;
		try
		{
			run = element instanceof CtmRun ? (CtmRun)element : (element instanceof CtmStppdb ? ((CtmStppdb)element).getCtmRun() : null);
		}
		catch (ScapaJapiException ignore){}
		
		return run != null && run.isCompletable();
	}
	
	public boolean pauseAutoRefresh()
	{
		return true;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception 
	{
		ArrayList<CtmElement> completeableRuns = getApplicableSelection(controllersTree);
		
		for (int i=0; i<completeableRuns.size(); i++)
		{
			CtmElement element = completeableRuns.get(i);
			
			CtmRun run = element instanceof CtmRun ? (CtmRun)element : ((CtmStppdb)element).getCtmRun();
			
			try
			{
				run.markAsCompleted(logStack);
			}
			catch (Exception e)
			{
				Debugger.showErrorDialog(controllersTree.getShell(), commandName + " Failed", "Mark " + run.getTypeLabel() + " '" + run.getTreeLabel() + "' as completed Failed", e); //MessageDialog.openError(controllersTree.getShell(), commandName, "Abort " + run.getTypeLabel() + " '" + run.getTreeLabel() + "' Failed + \n\n" + e.getClass().getName() + " - " + e.getMessage());
			}
		}

		if (completeableRuns.size() == 1)
			controllersTree.clearCache();
	}
}
