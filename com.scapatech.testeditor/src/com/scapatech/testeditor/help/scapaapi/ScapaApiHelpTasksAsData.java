package com.scapatech.testeditor.help.scapaapi;

import java.util.ArrayList;

import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.platform.STPPHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ScapaApiHelpTasksAsData extends TestEditorHelp
{
	public ScapaApiHelpTasksAsData(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "scapaapi_datatypes_tasks");
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getTaskHelp()));
		}
		
		return relatedTopicProviders;
	}
}
