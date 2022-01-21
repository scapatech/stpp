package com.scapatech.testeditor.help.task;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class TaskLangHelpParameters extends TestEditorHelp
{
	TaskLangHelpSampled sampledHelp;
	TaskLangHelpVariants variantsHelp;
	
	public TaskLangHelpParameters(TaskLangHelpDeclare parent)
	{
		super(parent, Help.CONCEPT_TYPE, "tasklang_parameters", TestEditorImageManager.IMG_PARAMETER);
		
		sampledHelp = new TaskLangHelpSampled(this);
		variantsHelp = new TaskLangHelpVariants(this);
		
		subTopicProviders.add(sampledHelp);
		subTopicProviders.add(variantsHelp);
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
		
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((TaskLangHelpDeclare)getHelpParent()).getExecuteHelp().getApiCallHelp().getArgsHelp()));
		}

		return relatedTopicProviders;
	}
	
	
	public TaskLangHelpVariants getVariantsHelp()
	{
		return variantsHelp;
	}
	
	public TaskLangHelpGroups getGroupsHelp()
	{
		return ((TaskLangHelpDeclare)getHelpParent()).getGroupsHelp();
	}
}
