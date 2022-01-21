package com.scapatech.testeditor.help.connectors;

import java.util.ArrayList;

import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ConnectorsHelpStructure extends TestEditorHelp
{
	public ConnectorsHelpStructure(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "connectors_structure");
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
			
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TestEditorHelp(this, Help.CONCEPT_TYPE, "connectors_structure_api")));
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TestEditorHelp(this, Help.CONCEPT_TYPE, "connectors_structure_wrapper")));
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TestEditorHelp(this, Help.CONCEPT_TYPE, "connectors_structure_tools")));
		}
	
		return helpObjects;
	}
}
