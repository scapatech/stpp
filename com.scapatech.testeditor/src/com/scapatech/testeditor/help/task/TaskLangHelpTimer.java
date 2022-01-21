package com.scapatech.testeditor.help.task;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;

public class TaskLangHelpTimer extends TestEditorHelp
{
	public TaskLangHelpTimer(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "tasklang_timer", TestEditorImageManager.IMG_TIMER);
	}
}
