package com.scapatech.testeditor.help.platform;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class STPPHelpOverviewResults extends TestEditorHelp
{
	public STPPHelpOverviewResults(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "overview_test_results", TestEditorImageManager.IMG_LEGACY_SNAPSHOT);
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getSTPPDBHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getEngineHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getControllerHelp().getTestControllerHelp()));

		}
		
		return relatedTopicProviders;
	}
}
