package com.scapatech.testeditor.help.controller;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.platform.STPPHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ControllerHelpSnapshotQuery extends TestEditorHelp
{
	public ControllerHelpSnapshotQuery(ControllerHelp parent)
	{
		super(parent, Help.CONCEPT_TYPE, "controller_query");
	}

	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
			
			helpObjects.add(new HelpObject(HelpObject.IMAGE_TYPE, TestEditorImageManager.INSTANCE.getHelpProviderIconPath(TestEditorImageManager.FOLDER_DIAGRAMS, "ControllerSnapshotQuery.png"), getHelpNameOfImplementingPlugin()));
		}
		
		return helpObjects;
	}

	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, (ControllerHelp)getHelpParent()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getSTPPDBHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getScapaApiHelp()));
			//relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((ControllerHelp)getHelpParent()).getTestControllerHelp().getQueryHelp()));
		}
		
		return relatedTopicProviders;
	}
}
