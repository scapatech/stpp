package com.scapatech.testeditor.help.controller.workspace.project;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.platform.STPPHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ProjectHelp extends TestEditorHelp
{
	ProjectHelpTests testsHelp;
	ProjectHelpComponents componentsHelp;
	ProjectHelpResultsDbs resultsDbsHelp;
	
	public ProjectHelp(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "project", TestEditorImageManager.IMG_PROJECT);
		
		testsHelp = new ProjectHelpTests(this);
		componentsHelp = new ProjectHelpComponents(this);
		resultsDbsHelp = new ProjectHelpResultsDbs(this);
		
		subTopicProviders.add(testsHelp);
		subTopicProviders.add(componentsHelp);
		subTopicProviders.add(resultsDbsHelp);
	}
	
	public ProjectHelpTests getTestHelp()
	{
		return testsHelp;
	}
	
	public ProjectHelpComponents getComponentsHelp()
	{
		return componentsHelp;
	}
	
	public ProjectHelpResultsDbs getResultsDbsHelp()
	{
		return resultsDbsHelp;
	}

	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getControllerHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getControllerHelp().getWorkspaceHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getScapaApiHelp()));
		}
		
		return relatedTopicProviders;
	}
}
