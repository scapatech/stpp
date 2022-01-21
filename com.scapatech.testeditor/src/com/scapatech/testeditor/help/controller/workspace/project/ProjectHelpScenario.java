package com.scapatech.testeditor.help.controller.workspace.project;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.platform.STPPHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ProjectHelpScenario extends TestEditorHelp
{
	public ProjectHelpScenario(ProjectHelpComponents parent)
	{
		super(parent, Help.CONCEPT_TYPE, "project_scenario", TestEditorImageManager.IMG_SCENARIO);
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, (ProjectHelp)((ProjectHelpComponents)getHelpParent()).getHelpParent()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((ProjectHelp)((ProjectHelpComponents)getHelpParent()).getHelpParent()).getTestHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getTaskHelp()));
		}
		
		return relatedTopicProviders;
	}
}
