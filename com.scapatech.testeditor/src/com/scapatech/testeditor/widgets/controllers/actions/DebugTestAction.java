package com.scapatech.testeditor.widgets.controllers.actions;

import org.eclipse.jface.dialogs.Dialog;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.japi.ScapaJapiTestController;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.model.results.CtmStppdb;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmTestController;
import com.scapatech.ui.widgets.Debugger;
import com.scapatech.utils.logger.LogStack;

public class DebugTestAction extends ControllersTreeAction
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
	
	public boolean supportsMultiple()
	{
		return false;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception 
	{
		CtmElement element = getSingleSelected(controllersTree);
		CtmRun run = null;
		
		try
		{
			if (element != null)
				run = element instanceof CtmRun ? (CtmRun)element : ((CtmStppdb)element).getCtmRun();
		}
		catch (ScapaJapiException ignore){}
		
		if (run != null)
		{
			CtmTestController ctmTestController = run.getCtmController().getCtmTestControllers().getCtmTestController(run.getLatestTestControllerPort(logStack), false, false);
			
			if (ctmTestController != null)
			{
				ScapaJapiTestController scapaJapiTestController = ctmTestController.getScapaJapiTestController();
				
				int logLevel = scapaJapiTestController.getLogLevel();
				
				DebugDialog dd = new DebugDialog(controllersTree.getShell(), commandName, "TestController", logLevel);
				dd.open();
				
				if (dd.getReturnCode() == Dialog.OK && logLevel != dd.getLogLevel())
					scapaJapiTestController.setLogLevel(dd.getLogLevel());
			}
			else
				Debugger.showWarningDialog(controllersTree.getShell(), commandName + " Failed", run.getTypeLabel() + " '" + run.getTreeLabel() + "' is not running, or not connectable.", null);
		}
	}
}
