package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.japi.ScapaJapiTestController;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.model.results.CtmStppdb;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmTestController;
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
					
					if (run != null)
					{
						try
						{
							int testControllerPort = run.getLatestTestControllerPort(logStack);
							ScapaJapiTestController scapaJapiTestController = null;
							
							if (testControllerPort > 0)
							{
								CtmTestController ctmTestController = run.getCtmController().getCtmTestControllers().getCtmTestController(testControllerPort, false, false);
								
								if (ctmTestController != null)
									scapaJapiTestController = ctmTestController.getScapaJapiTestController();
								else
								{
									try
									{
										scapaJapiTestController = run.getScapaJapiController().testControllerConnect(testControllerPort);
									}
									catch (Exception e){}
								}
							}
							
							if (scapaJapiTestController != null)
								scapaJapiTestController.abortTest();
							else
								Debugger.showWarningDialog(controllersTree.getShell(), commandName + " Failed", run.getTypeLabel() + " '" + run.getTreeLabel() + "' is not running, or not connectable.", null);							
						}
						catch (Exception e)
						{
							Debugger.showErrorDialog(controllersTree.getShell(), commandName + " Failed", "Abort " + run.getTypeLabel() + " '" + run.getTreeLabel() + "' Failed", e);
						}
					}
				}
			}
		}
	}
}
