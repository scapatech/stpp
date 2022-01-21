package com.scapatech.testeditor.help.task;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class TaskLangHelpSections extends TestEditorHelp
{
	public TaskLangHelpSections(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "tasklang_sections", TestEditorImageManager.IMG_EXECUTE);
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
}
