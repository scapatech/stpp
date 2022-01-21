package com.scapatech.testeditor.help.scapaapi;

import java.util.ArrayList;

import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ScapaApiHelpScapaJapi extends TestEditorHelp
{
	public ScapaApiHelpScapaJapi(ScapaApiHelp parent)
	{
		super(parent, Help.CONCEPT_TYPE, "scapaapi_scapajapi");
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, (ScapaApiHelp)getHelpParent()));
		}
		
		return relatedTopicProviders;
	}
}
