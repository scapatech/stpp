package com.scapatech.testeditor.widgets.controllers.actions;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.model.results.CtmStppdb;
import com.scapatech.utils.logger.LogStack;

public class ClearCacheAction extends ControllersTreeAction
{
	public boolean applies(CtmElement element)
	{
		CtmRun run = null;
		try
		{
			run = element instanceof CtmRun ? (CtmRun)element : (element instanceof CtmStppdb ? ((CtmStppdb)element).getCtmRun() : null);
		}
		catch (ScapaJapiException ignore){}
		
		return run != null;
	}
	
	public boolean supportsMultiple()
	{
		return false;
	}
	
	public boolean pauseAutoRefresh()
	{
		return true;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception 
	{
		controllersTree.clearCache();
	}
}
