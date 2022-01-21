package com.scapatech.testeditor.help.stppdb;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class STPPDBHelp extends TestEditorHelp
{
	public STPPDBHelp(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "stppdb");
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
		
			helpObjects.add(new HelpObject(HelpObject.IMAGE_TYPE, TestEditorImageManager.INSTANCE.getHelpProviderIconPath(TestEditorImageManager.FOLDER_DIAGRAMS, "ResultsDatabaseSchema.png"), getHelpNameOfImplementingPlugin()));
			
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TestEditorHelp(this, Help.CONCEPT_TYPE, "stppdb_runscomponentssections")));
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TestEditorHelp(this, Help.CONCEPT_TYPE, "stppdb_agents")));
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TestEditorHelp(this, Help.CONCEPT_TYPE, "stppdb_timers")));
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TestEditorHelp(this, Help.CONCEPT_TYPE, "stppdb_logs")));
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TestEditorHelp(this, Help.CONCEPT_TYPE, "stppdb_system")));
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TestEditorHelp(this, Help.CONCEPT_TYPE, "stppdb_segments")));
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TestEditorHelp(this, Help.CONCEPT_TYPE, "stppdb_snapshots")));
		}
		
		return helpObjects;
	}

}
