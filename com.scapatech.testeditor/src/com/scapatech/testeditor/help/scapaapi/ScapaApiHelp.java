package com.scapatech.testeditor.help.scapaapi;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.platform.STPPHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ScapaApiHelp extends TestEditorHelp
{
	ScapaApiHelpScapaJapi scapaJapiHelp;
	ScapaApiHelpScapaPapi scapaPapiHelp;
	
	public ScapaApiHelp(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "scapaapi");
		
		scapaJapiHelp = new ScapaApiHelpScapaJapi(this);
		scapaPapiHelp = new ScapaApiHelpScapaPapi(this);
		
		subTopicProviders.add(scapaJapiHelp);
		subTopicProviders.add(scapaPapiHelp);
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
			
			helpObjects.add(new HelpObject(HelpObject.IMAGE_TYPE, TestEditorImageManager.INSTANCE.getHelpProviderIconPath(TestEditorImageManager.FOLDER_DIAGRAMS, "ScapaApi.png"), getHelpNameOfImplementingPlugin()));
		}
		
		return helpObjects;
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getControllerHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getConsoleHelp()));
		}
		
		return relatedTopicProviders;
	}

	public ScapaApiHelpScapaJapi getScapaJapiHelp()
	{
		return scapaJapiHelp;
	}
	
	public ScapaApiHelpScapaPapi getScapaPapiHelp()
	{
		return scapaPapiHelp;
	}

}
