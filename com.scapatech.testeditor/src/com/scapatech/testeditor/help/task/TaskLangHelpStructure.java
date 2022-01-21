package com.scapatech.testeditor.help.task;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;

public class TaskLangHelpStructure extends TestEditorHelp
{
	TaskLangHelpDeclare declareHelp;
	TaskLangHelpExecute executeHelp;
	
	public TaskLangHelpStructure(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "tasklang_structure", TestEditorImageManager.IMG_COMPONENT);
		
		declareHelp = new TaskLangHelpDeclare(this);
		executeHelp = new TaskLangHelpExecute(this);
		
		subTopicProviders.add(declareHelp);
		subTopicProviders.add(executeHelp);
	}
	
	public TaskLangHelpDeclare getDeclareSectionHelp()
	{
		return declareHelp;
	}
	
	public TaskLangHelpExecute getExecuteSectionHelp()
	{
		return executeHelp;
	}
}
