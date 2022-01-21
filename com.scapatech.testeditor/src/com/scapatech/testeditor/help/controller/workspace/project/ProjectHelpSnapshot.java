package com.scapatech.testeditor.help.controller.workspace.project;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.platform.STPPHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ProjectHelpSnapshot extends TestEditorHelp
{
	//ProjectHelpSnapshotRun runHelp;
	
	public ProjectHelpSnapshot(ProjectHelpResultsDbs parent)
	{
		super(parent, Help.CONCEPT_TYPE, "project_snapshot", TestEditorImageManager.IMG_SNAPSHOT);
		
		//runHelp = new ProjectHelpSnapshotRun(this);
		
		//subTopicProviders.add(runHelp);
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
			
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TestEditorHelp(this, Help.CONCEPT_TYPE, "project_snapshotIsTest")));
		}
		
		return helpObjects;
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			//relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getControllerHelp().getWorkspaceHelp().getProjectHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((ProjectHelpResultsDbs)getHelpParent())));
			//relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getControllerHelp().getWorkspaceHelp().getProjectHelp().getComponentsHelp()));
			//relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getSTPPDBHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getOverviewHelp().getTestDefinitionHelp()));
		}
		
		return relatedTopicProviders;
	}
}
