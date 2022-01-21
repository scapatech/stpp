package com.scapatech.testbench;

import org.eclipse.osgi.util.NLS;

public class TestbenchMessages extends NLS 
{
	private static final String BUNDLE_NAME = "com.scapatech.testbench.messages"; //$NON-NLS-1$
	public static String Product_Name;
	
	static 
	{
		NLS.initializeMessages(BUNDLE_NAME, TestbenchMessages.class);
	}

	private TestbenchMessages() 
	{
	}
}
