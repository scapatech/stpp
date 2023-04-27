package com.scapatech.generic.ThinClient;

import java.io.File;

import com.scapatech.generic.ThinClient.gui.ThinClientHelpGUI;
import com.scapatech.generic.ThinClient.scripting.ThinClientHelpBBExternal;
import com.scapatech.generic.ThinClient.vdi.ThinClientHelpVDI;
import com.scapatech.testeditor.help.connectors.ConnectorsHelpApplication;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.IHelp;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.application.Application;
import com.scapatech.utils.logger.FileLogger;
import com.scapatech.utils.logger.Logger;

public class ConnectorHelp extends ConnectorsHelpApplication
{
	ThinClientHelpVDI vdiHelp;
	ThinClientHelpBBExternal bbexternalHelp;
	ThinClientHelpGUI guiHelp;
	
	public ConnectorHelp(Help parent, Application application, boolean showC)
	{
		super(parent, application, showC);
		
		vdiHelp = new ThinClientHelpVDI(this);
		subTopicProviders.add(vdiHelp);
		
		try
		{
			File bbexternalXml = new File(Utilities.stdPath("applications\\com.scapatech.generic.thinclient\\bbexternal.xml"));
			bbexternalHelp = new ThinClientHelpBBExternal(this, new Application(bbexternalXml, "com.scapatech.bbexternal", false));
		
			subTopicProviders.add(bbexternalHelp);
		}
		catch (Exception e)
		{
			FileLogger logger = new FileLogger("ThinClientConnectorHelp");
			logger.error(getClass().getSimpleName(), "Failed to create Scripting Help", e);
			logger.close();
		}

		guiHelp = new ThinClientHelpGUI(this);
		subTopicProviders.add(guiHelp);
	}
	
	public String getConnectorName()
	{
		return application.getApplicationName();
	}
	
	public ThinClientHelpVDI getVDISHelp()
	{
		return vdiHelp;
	}
	
	public ThinClientHelpBBExternal getScriptingHelp()
	{
		return bbexternalHelp;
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
