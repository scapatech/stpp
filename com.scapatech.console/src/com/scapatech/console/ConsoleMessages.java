package com.scapatech.console;

import org.eclipse.osgi.util.NLS;

public class ConsoleMessages extends NLS 
{
	private static final String BUNDLE_NAME = "com.scapatech.console.messages"; //$NON-NLS-1$
	public static String Product_Name;
	
	static 
	{
		NLS.initializeMessages(BUNDLE_NAME, ConsoleMessages.class);
	}

	private ConsoleMessages() 
	{
	}
}
