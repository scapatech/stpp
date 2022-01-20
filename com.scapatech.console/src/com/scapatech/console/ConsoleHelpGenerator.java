package com.scapatech.console;

import org.eclipse.equinox.app.IApplication;
import org.eclipse.equinox.app.IApplicationContext;

import com.scapatech.testeditor.help.platform.STPPHelp;
import com.scapatech.ui.help.HelpGenerator;
import com.scapatech.utils.Utilities;

/**
 * ConsoleHelpGenerator is an Eclipse Application whose only job is to generate the Console help (.html) files
 * 
 * @author NeilS_000
 *
 */
public class ConsoleHelpGenerator implements IApplication
{
	public Object start(IApplicationContext context) throws Exception 
	{
		Utilities.setStdPath(Utilities.getEnvironmentVariable(Utilities.SCAPA_ROOT_ENVAR, null));
		
		try
		{
			new HelpGenerator(false).generate(new STPPHelp(), ConsolePlugin.PLUGIN_ID);
		}
		catch (Throwable t)
		{
			t.printStackTrace();
		}

		return new Integer(0);
	}

	public void stop(){}
}
