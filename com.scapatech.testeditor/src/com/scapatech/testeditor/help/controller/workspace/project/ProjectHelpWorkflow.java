package com.scapatech.testeditor.help.controller.workspace.project;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.platform.STPPHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ProjectHelpWorkflow extends TestEditorHelp
{
	ProjectHelpPlaceholder placeholderHelp;
	
	public ProjectHelpWorkflow(ProjectHelpComponents parent)
	{
		super(parent, Help.CONCEPT_TYPE, "project_workflow", TestEditorImageManager.IMG_WORKFLOW);
	
		placeholderHelp = new ProjectHelpPlaceholder(this);
		
		subTopicProviders.add(placeholderHelp);
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, (ProjectHelpComponents)getHelpParent()));
			//relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, (ProjectHelp)((ProjectHelpComponents)getHelpParent()).getHelpParent()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((ProjectHelp)((ProjectHelpComponents)getHelpParent()).getHelpParent()).getTestHelp()));
			//relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getTaskHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getConnectorsHelp().getConnectorHelp(TestEditorPlugin.SCAPAAPI_CONNECTOR)));
		}
		
		return relatedTopicProviders;
	}
	
	
	public ProjectHelpPlaceholder getPlaceholderHelp()
	{
		return placeholderHelp;
	}
}
