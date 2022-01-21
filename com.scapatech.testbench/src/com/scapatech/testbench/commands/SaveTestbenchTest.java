package com.scapatech.testbench.commands;

import java.util.Map;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.commands.IElementUpdater;
import org.eclipse.ui.menus.UIElement;

import com.scapatech.testbench.Testbench;
import com.scapatech.testbench.TestbenchPlugin;
import com.scapatech.testbench.model.ITestbenchProvider;
import com.scapatech.testbench.model.TestbenchFileProvider;
import com.scapatech.testbench.views.testbench.TestbenchView;

public class SaveTestbenchTest extends AbstractHandler implements IElementUpdater
{
	public Object execute(ExecutionEvent event) throws ExecutionException 
	{
		Testbench.getTestbenchView(event).saveTest();

		return null;
	}
	
	public void updateElement(UIElement element, Map map)
	{
		boolean enabled = false;
		
		ITestbenchProvider provider = TestbenchPlugin.getDefault().getProvider();
		
		if (provider != null && provider instanceof TestbenchFileProvider)
			enabled = ((TestbenchFileProvider)provider).isDirty();
		
		setBaseEnabled(enabled);
	}
}
