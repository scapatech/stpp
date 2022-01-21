package com.scapatech.testeditor.help.task;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class TaskLangHelpSampled extends TestEditorHelp
{
	public TaskLangHelpSampled(TaskLangHelpParameters parent)
	{
		super(parent, Help.CONCEPT_TYPE, "tasklang_sampled", TestEditorImageManager.IMG_SAMPLED);
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		ArrayList<HelpObject> relatives = super.getHelpRelatedTopics();
		relatives.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((TaskLangHelpParameters)getHelpParent()).getVariantsHelp()));
		return relatives;
	}
}
