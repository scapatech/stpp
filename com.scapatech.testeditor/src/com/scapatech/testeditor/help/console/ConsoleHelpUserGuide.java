package com.scapatech.testeditor.help.console;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.platform.STPPHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ConsoleHelpUserGuide extends TestEditorHelp
{
	public ConsoleHelpUserGuide(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "console_user_guide");
		
		/*
		subTopicProviders.add(new TestEditorHelp(this, Help.CONCEPT_TYPE, "console_overview"));
		subTopicProviders.add(new TestEditorHelp(this, Help.CONCEPT_TYPE, "console_getting_started"));
		subTopicProviders.add(new TestEditorHelp(this, Help.CONCEPT_TYPE, "console_concepts"));
		subTopicProviders.add(new TestEditorHelp(this, Help.CONCEPT_TYPE, "console_common_tasks"));
		subTopicProviders.add(new TestEditorHelp(this, Help.CONCEPT_TYPE, "console_tips_and_tricks"));
		*/
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
		
			helpObjects.add(1, new HelpObject(HelpObject.IMAGE_TYPE, TestEditorImageManager.INSTANCE.getHelpProviderIconPath(TestEditorImageManager.FOLDER_DIAGRAMS, "ScreenShotConsole.png"), getHelpNameOfImplementingPlugin()));
		}
		
		return helpObjects;
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getScapaApiHelp().getScapaJapiHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getControllerHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getControllerHelp().getWorkspaceHelp().getProjectHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getTaskEditorUserGuideHelp()));
		}
		
		return relatedTopicProviders;
	}
	
}
