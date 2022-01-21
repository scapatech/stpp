package com.scapatech.testeditor.help.task;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class TaskLangHelpExecute extends TestEditorHelp
{
	TaskLangHelpApiCall apiCallHelp;
	TaskLangHelpWait waitHelp;
	TaskLangHelpTimer timerHelp;
	
	public TaskLangHelpExecute(TaskLangHelpStructure parent)
	{
		super(parent, Help.CONCEPT_TYPE, "tasklang_execute", TestEditorImageManager.IMG_EXECUTE);
		
		apiCallHelp = new TaskLangHelpApiCall(this);
		waitHelp = new TaskLangHelpWait(this);
		timerHelp = new TaskLangHelpTimer(this);
		
		subTopicProviders.add(apiCallHelp);
		subTopicProviders.add(waitHelp);
		subTopicProviders.add(timerHelp);
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
			
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TestEditorHelp(this, Help.CONCEPT_TYPE, "tasklang_sections_initialisation", TestEditorImageManager.IMG_INITIALISE)));
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TestEditorHelp(this, Help.CONCEPT_TYPE, "tasklang_sections_mainloop", TestEditorImageManager.IMG_LOOP)));
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TestEditorHelp(this, Help.CONCEPT_TYPE, "tasklang_sections_finalisation", TestEditorImageManager.IMG_FINALISE)));
		}

		return helpObjects;
	}
	
	public TaskLangHelpApiCall getApiCallHelp()
	{
		return apiCallHelp;
	}
	
	public TaskLangHelpWait getWaitHelp()
	{
		return waitHelp;
	}

	public TaskLangHelpTimer getTimerHelp()
	{
		return timerHelp;
	}
	
	public TaskLangHelpDeclare getDeclareHelp()
	{
		return ((TaskLangHelpStructure)getHelpParent()).getDeclareSectionHelp();
	}

 }
