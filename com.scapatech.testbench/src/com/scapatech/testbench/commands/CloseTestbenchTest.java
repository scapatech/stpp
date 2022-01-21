package com.scapatech.testbench.commands;

import java.util.Map;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.ui.commands.IElementUpdater;
import org.eclipse.ui.menus.UIElement;

import com.scapatech.testbench.Testbench;
import com.scapatech.testbench.TestbenchPlugin;

public class CloseTestbenchTest extends AbstractHandler implements IElementUpdater
{
	public Object execute(ExecutionEvent event) throws ExecutionException 
	{
		Testbench.getTestbenchView(event).closeTest();

		return null;
	}
	
	public void updateElement(UIElement element, Map map)
	{
		setBaseEnabled(TestbenchPlugin.getDefault().getProvider() != null);
	}
}
