package com.scapatech.testeditor.help.controller.workspace.project;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.platform.STPPHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ProjectHelpComponents extends TestEditorHelp
{
	//ProjectHelpScenario scenarioHelp;
	ProjectHelpWorkflow workflowHelp;
	
	public ProjectHelpComponents(ProjectHelp parent)
	{
		super(parent, Help.CONCEPT_TYPE, "project_components", TestEditorImageManager.IMG_COMPONENT);
	
		//scenarioHelp = new ProjectHelpScenario(this);
		workflowHelp = new ProjectHelpWorkflow(this);
		
		//subTopicProviders.add(scenarioHelp);
		subTopicProviders.add(workflowHelp);
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((ProjectHelp)getHelpParent()).getTestHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getTaskHelp()));
		}
		
		return relatedTopicProviders;
	}
	
	/*
	public ProjectHelpScenario getScenarioHelp()
	{
		return scenarioHelp;
	}
	*/
	
	public ProjectHelpWorkflow getWorkflowHelp()
	{
		return workflowHelp;
	}
}
