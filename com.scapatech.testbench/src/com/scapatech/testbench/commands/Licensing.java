package com.scapatech.testbench.commands;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.ui.PlatformUI;

import com.scapatech.testeditor.widgets.license.LicenseDialog;

public class Licensing extends AbstractHandler
{
	public Object execute(ExecutionEvent event) throws ExecutionException 
	{
		new LicenseDialog(PlatformUI.getWorkbench().getDisplay().getActiveShell()).open();

		return null;
	}
}
