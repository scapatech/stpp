package com.scapatech.testeditor.help.connectors;

import java.util.ArrayList;

import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ConnectorsHelp extends TestEditorHelp
{
	ConnectorsHelpStructure structureHelp;
	ConnectorsHelpAvailable availableHelp;
	
	public ConnectorsHelp(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "connectors");
	
		structureHelp = new ConnectorsHelpStructure(this);
		availableHelp = new ConnectorsHelpAvailable(this);
		
		subTopicProviders.add(structureHelp);
		subTopicProviders.add(availableHelp);
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
		
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TestEditorHelp(this, Help.CONCEPT_TYPE, "connectors_pseudoapi")));
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TestEditorHelp(this, Help.CONCEPT_TYPE, "connectors_tasks")));
		}
		
		return helpObjects;
	}
	
	public ConnectorsHelpAvailable getAvailableConnectorsHelp()
	{
		return availableHelp;
	}
	
	public ConnectorsHelpApplication getConnectorHelp(String connectorId)
	{
		return availableHelp.getConnectorHelp(connectorId);
	}
}
