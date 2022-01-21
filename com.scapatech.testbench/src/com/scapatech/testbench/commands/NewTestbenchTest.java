package com.scapatech.testbench.commands;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;

import com.scapatech.testbench.Testbench;

public class NewTestbenchTest extends AbstractHandler
{
	public Object execute(ExecutionEvent event) throws ExecutionException 
	{
		Testbench.getTestbenchView(event).newTest();
		
		return null;
	}
}
