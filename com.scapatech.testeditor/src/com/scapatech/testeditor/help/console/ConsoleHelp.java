package com.scapatech.testeditor.help.console;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.platform.STPPHelp;
import com.scapatech.testeditor.help.platform.STPPHelpArchitecture;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ConsoleHelp extends TestEditorHelp
{
	public ConsoleHelp(STPPHelpArchitecture parent)
	{
		super(parent, Help.CONCEPT_TYPE, "console");
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
		
			helpObjects.add(0, new HelpObject(HelpObject.IMAGE_TYPE, TestEditorImageManager.INSTANCE.getHelpProviderIconPath(TestEditorImageManager.FOLDER_DIAGRAMS, "ScapaConsoleArchitectureDiagram.png"), getHelpNameOfImplementingPlugin()));
		}
		
		return helpObjects;
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
		
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelpArchitecture)getHelpParent()).getScapaApiHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelpArchitecture)getHelpParent()).getControllerHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getConsoleUserGuideHelp()));
		}

		return relatedTopicProviders;
	}
}
