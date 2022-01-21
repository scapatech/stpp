package com.scapatech.testeditor.help.engine;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.platform.STPPHelp;
import com.scapatech.testeditor.help.platform.STPPHelpArchitecture;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class EngineHelp extends TestEditorHelp
{
	public EngineHelp(STPPHelpArchitecture parent)
	{
		super(parent, Help.CONCEPT_TYPE, "engine");
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
		
			helpObjects.add(2, new HelpObject(HelpObject.IMAGE_TYPE, TestEditorImageManager.INSTANCE.getHelpProviderIconPath(TestEditorImageManager.FOLDER_DIAGRAMS, "EngineRuntime.png"), getHelpNameOfImplementingPlugin()));
		}
		
		return helpObjects;
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelpArchitecture)getHelpParent()).getSUTHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelpArchitecture)getHelpParent()).getControllerHelp().getTestControllerHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getOverviewHelp().getTestDefinitionHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelpArchitecture)getHelpParent()).getTaskHelp()));
		}
		
		return relatedTopicProviders;
	}
}