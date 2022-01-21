package com.scapatech.testeditor.help.controller.workspace;

import java.util.ArrayList;

import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.controller.workspace.project.ProjectHelp;
import com.scapatech.testeditor.help.platform.STPPHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class WorkspaceHelp extends TestEditorHelp
{
	ProjectHelp projectHelp;
	
	public WorkspaceHelp(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "controller_workspace");
		
		projectHelp = new ProjectHelp(this);
		
		subTopicProviders.add(projectHelp);
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
			
			//helpObjects.add(new HelpObject(HelpObject.IMAGE_TYPE, TestEditorImageManager.INSTANCE.getHelpProviderIconPath(TestEditorImageManager.FOLDER_DIAGRAMS, "Workspace.png"), getHelpNameOfImplementingPlugin()));
		}
		
		return helpObjects;
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getControllerHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getScapaApiHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getSTPPDBHelp()));
		}
		
		return relatedTopicProviders;
	}
	
	public ProjectHelp getProjectHelp()
	{
		return projectHelp;
	}
}
