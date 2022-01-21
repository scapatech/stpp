package com.scapatech.testeditor.help.controller.workspace.project;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.platform.STPPHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ProjectHelpResultsDbs extends TestEditorHelp
{
	ProjectHelpSnapshot snapshotHelp;
	ProjectHelpRun runHelp;
	
	public ProjectHelpResultsDbs(ProjectHelp parent)
	{
		super(parent, Help.CONCEPT_TYPE, "project_resultsdb", TestEditorImageManager.IMG_RESULTSDB);
		
		subTopicProviders.add(snapshotHelp = new ProjectHelpSnapshot(this));
		subTopicProviders.add(runHelp = new ProjectHelpRun(this));

	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			//relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((ProjectHelp)getHelpParent()).getComponentsHelp().getScenarioHelp()));
			//relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((ProjectHelp)getHelpParent()).getComponentsHelp().getWorkflowHelp()));
			//relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((ProjectHelp)getHelpParent()).getComponentsHelp().getWorkflowHelp().getPlaceholderHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getSTPPDBHelp()));
			//relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getOverviewHelp().getTestDefinitionHelp()));
		}
		
		return relatedTopicProviders;
	}
	
	public ProjectHelpSnapshot getSnapshotHelp()
	{
		return snapshotHelp;
	}

	public ProjectHelpRun getRunHelp()
	{
		return runHelp;
	}
}
