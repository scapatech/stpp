package com.scapatech.testeditor.help.platform;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class STPPHelpOverview extends TestEditorHelp
{
	STPPHelpOverviewDefinition	testDefinitionHelp;
	STPPHelpOverviewExecution	testExecutionHelp;
	STPPHelpOverviewResults		testResultsHelp;
	
	public STPPHelpOverview(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "overview", TestEditorImageManager.IMG_SCAPA_RED);
		
		testDefinitionHelp = new STPPHelpOverviewDefinition(this);
		testExecutionHelp = new STPPHelpOverviewExecution(this);
		testResultsHelp = new STPPHelpOverviewResults(this);
		
		subTopicProviders.add(testDefinitionHelp);
		subTopicProviders.add(testExecutionHelp);
		subTopicProviders.add(testResultsHelp);

	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp()));
		}
		
		return relatedTopicProviders;
	}

	public STPPHelpOverviewDefinition getTestDefinitionHelp()
	{
		return testDefinitionHelp;
	}
	
	public STPPHelpOverviewExecution getTestExecutionHelp()
	{
		return testExecutionHelp;
	}
	
	public STPPHelpOverviewResults getTestResultsHelp()
	{
		return testResultsHelp;
	}
}
