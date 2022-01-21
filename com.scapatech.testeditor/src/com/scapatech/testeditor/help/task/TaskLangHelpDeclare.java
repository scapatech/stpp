package com.scapatech.testeditor.help.task;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;

public class TaskLangHelpDeclare extends TestEditorHelp
{
	TaskLangHelpParameters parametersHelp;
	TaskLangHelpGroups groupsHelp;
	
	public TaskLangHelpDeclare(TaskLangHelpStructure parent)
	{
		super(parent, Help.CONCEPT_TYPE, "tasklang_declare", TestEditorImageManager.IMG_DECLARE);
		
		parametersHelp = new TaskLangHelpParameters(this);
		groupsHelp = new TaskLangHelpGroups(this);
		
		subTopicProviders.add(parametersHelp);
		subTopicProviders.add(groupsHelp);
	}
	
	public TaskLangHelpParameters getParametersHelp()
	{
		return parametersHelp;
	}

	public TaskLangHelpGroups getGroupsHelp()
	{
		return groupsHelp;
	}
	
	public TaskLangHelpExecute getExecuteHelp()
	{
		return ((TaskLangHelpStructure)getHelpParent()).getExecuteSectionHelp();
	}
}
