package com.scapatech.testeditor.help.task;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;

public class TaskLangHelpApiCall extends TestEditorHelp
{
	TaskLangHelpAPICallArgs argsHelp;
	
	public TaskLangHelpApiCall(TaskLangHelpExecute parent)
	{
		super(parent, Help.CONCEPT_TYPE, "tasklang_api_call", TestEditorImageManager.IMG_API);
		
		argsHelp = new TaskLangHelpAPICallArgs(this);
		
		subTopicProviders.add(argsHelp);
	}
	
	public TaskLangHelpAPICallArgs getArgsHelp()
	{
		return argsHelp;
	}
	
	public TaskLangHelpExecute getExecuteHelp()
	{
		return (TaskLangHelpExecute)getHelpParent();
	}
}
