package com.scapatech.testeditor.help.scapaapi;

import java.util.ArrayList;

import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ScapaApiHelpFunctionality extends TestEditorHelp
{
	public ScapaApiHelpFunctionality(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "scapaapi_overview_functionality");
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
			
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TestEditorHelp(this, Help.CONCEPT_TYPE, "scapaapi_overview_controller_connection")));
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TestEditorHelp(this, Help.CONCEPT_TYPE, "scapaapi_overview_functionality")));
		}
		return helpObjects;
	}
}
