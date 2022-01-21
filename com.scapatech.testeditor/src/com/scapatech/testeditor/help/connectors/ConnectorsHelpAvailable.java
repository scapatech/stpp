package com.scapatech.testeditor.help.connectors;

import java.util.Hashtable;

import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.utils.application.Application;
import com.scapatech.utils.document.DocumentHelperException;

public class ConnectorsHelpAvailable extends TestEditorHelp
{
	Hashtable<String, ConnectorsHelpApplication> availableConnectors = new Hashtable<String, ConnectorsHelpApplication>();
	
	public ConnectorsHelpAvailable(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "connectors_available");
		
		try
		{
			Application[] connectors = Application.getAllApplications();

			for (int i=0; i<connectors.length; i++)
			{
				ConnectorsHelpApplication connectorHelp = ConnectorsHelpApplication.getConnectorHelp(this, connectors[i], false);
				
				if (connectorHelp == null)
					connectorHelp = new ConnectorsHelpApplication(this, connectors[i], false);
				
				availableConnectors.put(connectors[i].getApplicationName(), connectorHelp);
				
				subTopicProviders.add(connectorHelp);
			}
		}
		catch (DocumentHelperException e){}
	}
	
	public ConnectorsHelpApplication getConnectorHelp(String connectorId)
	{
		return availableConnectors.get(connectorId);
	}
}
