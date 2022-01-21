package com.scapatech.testeditor.help.task;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.platform.STPPHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class TaskLangHelpAPICallArgs extends TestEditorHelp
{
	public TaskLangHelpAPICallArgs(TaskLangHelpApiCall parent)
	{
		super(parent, Help.CONCEPT_TYPE, "tasklang_api_call_args");
		
		subTopicProviders.add(new TestEditorHelp(this, Help.CONCEPT_TYPE, "tasklang_api_call_args_fragments", TestEditorImageManager.IMG_COMPLEX));
	}

	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
			
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TestEditorHelp(this, Help.CONCEPT_TYPE, "tasklang_api_call_args_intent")));
			
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TaskLangHelpAPICallArgsParameterMappings(this)));
		}		
		return helpObjects;
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
		
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((TaskLangHelpApiCall)getHelpParent()).getExecuteHelp().getDeclareHelp().getParametersHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((TaskLangHelpApiCall)getHelpParent()).getExecuteHelp().getDeclareHelp().getGroupsHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((TaskLangHelpApiCall)getHelpParent()).getExecuteHelp().getDeclareHelp()));
		}

		return relatedTopicProviders;
	}
}
