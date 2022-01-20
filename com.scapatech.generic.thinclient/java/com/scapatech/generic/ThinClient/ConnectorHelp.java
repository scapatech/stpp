package com.scapatech.generic.ThinClient;

import com.scapatech.generic.ThinClient.gui.ThinClientHelpGUI;
import com.scapatech.generic.ThinClient.scripting.ThinClientHelpScripting;
import com.scapatech.generic.ThinClient.vdi.ThinClientHelpVDI;
import com.scapatech.testeditor.help.connectors.ConnectorsHelpApplication;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.IHelp;
import com.scapatech.utils.application.Application;

public class ConnectorHelp extends ConnectorsHelpApplication
{
	ThinClientHelpVDI vdiHelp;
	ThinClientHelpScripting scriptingHelp;
	ThinClientHelpGUI guiHelp;
	
	public ConnectorHelp(Help parent, Application application, boolean showC)
	{
		super(parent, application, showC);
		
		vdiHelp = new ThinClientHelpVDI(this);
		scriptingHelp = new ThinClientHelpScripting(this);
		guiHelp = new ThinClientHelpGUI(this);
		
		subTopicProviders.add(0, vdiHelp);
		subTopicProviders.add(1, scriptingHelp);
		subTopicProviders.add(2, guiHelp);
	}
	
	public String getConnectorName()
	{
		return application.getApplicationName();
	}
	
	public ThinClientHelpVDI getVDISHelp()
	{
		return vdiHelp;
	}
	
	public ThinClientHelpScripting getScriptingHelp()
	{
		return scriptingHelp;
	}
	
	public ThinClientHelpGUI getGUIHelp()
	{
		return guiHelp;
	}
	
	public IHelp getHelp(String [] id)
	{
		IHelp result = null;
		
		if (id.length == 1)
		{
			if (id[0].equalsIgnoreCase("vdi"))
				result = vdiHelp;
			else if (id[0].equalsIgnoreCase("gui"))
				result = guiHelp;
		}
		else if (id.length == 2)
		{
			if (id[0].equalsIgnoreCase("vdi"))
				result = vdiHelp.getHelp(id[1]);
			//else if (id[0].equalsIgnoreCase("gui"))
			//	result = guiHelp.getVDIHelp(id[1]);
		}

		return result;
	}
}
